package id.kostkus.app.data.remote

import com.google.gson.Gson
import id.kostkus.app.data.local.SessionManager
import id.kostkus.app.data.model.ApiErrorBody
import okhttp3.Interceptor
import okhttp3.Response
import retrofit2.HttpException
import java.io.IOException
import java.net.SocketTimeoutException

class AuthAndDynamicUrlInterceptor(
    private val sessionManager: SessionManager,
    private val gson: Gson = Gson(),
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val original = chain.request()
        val configuredBase = sessionManager.getParsedBaseHttpUrl()
        val path = original.url.encodedPath

        val rewrittenUrl = if (
            configuredBase != null &&
            (path.startsWith("/api/v1/") || path.startsWith("/storage/"))
        ) {
            original.url.newBuilder()
                .scheme(configuredBase.scheme)
                .host(configuredBase.host)
                .port(configuredBase.port)
                .build()
        } else {
            original.url
        }

        val requestBuilder = original.newBuilder()
            .url(rewrittenUrl)

        if (path.startsWith("/api/v1/")) {
            requestBuilder.header("Accept", "application/json")
            val token = sessionManager.getToken()
            if (!token.isNullOrBlank() && !path.endsWith("/login")) {
                requestBuilder.header("Authorization", "Bearer $token")
            }
        }

        val response = chain.proceed(requestBuilder.build())

        if (path.startsWith("/api/v1/") && !path.endsWith("/login")) {
            if (response.code == 401) {
                sessionManager.clearSession("Sesi Anda telah berakhir. Silakan login kembali.")
            } else if (response.code == 403) {
                val peek = response.peekBody(4096).string()
                val parsed = runCatching { gson.fromJson(peek, ApiErrorBody::class.java) }.getOrNull()
                when (parsed?.code) {
                    "ACCOUNT_INACTIVE" -> sessionManager.clearSession("Akun Anda sudah tidak aktif.")
                    "PASSWORD_CHANGE_REQUIRED" -> sessionManager.requirePasswordChange()
                }
            }
        }

        return response
    }
}

data class ApiErrorInfo(
    val statusCode: Int?,
    val badge: String,
    val title: String,
    val message: String,
    val fieldErrors: Map<String, String> = emptyMap(),
)

object ApiErrorParser {
    private val gson = Gson()

    fun classify(throwable: Throwable): ApiErrorInfo {
        return when (throwable) {
            is HttpException -> {
                val code = throwable.code()
                val raw = runCatching { throwable.response()?.errorBody()?.string() }.getOrNull()
                val parsed = runCatching { gson.fromJson(raw, ApiErrorBody::class.java) }.getOrNull()
                val fieldErrors = parsed?.errors
                    ?.mapValues { it.value.firstOrNull().orEmpty() }
                    ?.filterValues { it.isNotBlank() }
                    .orEmpty()
                val firstFieldError = fieldErrors.values.firstOrNull()
                val serverMessage = (firstFieldError ?: parsed?.message)
                    ?.takeIf { it.isNotBlank() && !it.trimStart().startsWith("<") }

                when (code) {
                    404 -> ApiErrorInfo(
                        statusCode = 404,
                        badge = "404",
                        title = "Halaman atau Data Tidak Ditemukan",
                        message = serverMessage ?: "Endpoint atau data yang diminta tidak tersedia di server (404).",
                    )
                    502, 503, 504 -> ApiErrorInfo(
                        statusCode = code,
                        badge = code.toString(),
                        title = "Server Belum Merespons",
                        message = "Koneksi ke server Kostkus sedang terputus atau layanan sedang dimulai ulang ($code).",
                    )
                    500 -> ApiErrorInfo(
                        statusCode = 500,
                        badge = "500",
                        title = "Gangguan Internal Server",
                        message = serverMessage ?: "Terjadi kendala pada server (500). Silakan coba beberapa saat lagi.",
                    )
                    401 -> ApiErrorInfo(
                        statusCode = 401,
                        badge = "401",
                        title = "Sesi Login Berakhir",
                        message = serverMessage ?: "Sesi Anda telah berakhir. Silakan login ulang.",
                    )
                    403 -> ApiErrorInfo(
                        statusCode = 403,
                        badge = "403",
                        title = "Akses Ditolak",
                        message = serverMessage ?: "Anda tidak memiliki izin atau akun sedang dinonaktifkan (403).",
                    )
                    429 -> ApiErrorInfo(
                        statusCode = 429,
                        badge = "429",
                        title = "Terlalu Banyak Permintaan",
                        message = serverMessage ?: "Terlalu banyak percobaan dalam waktu singkat. Tunggu sebentar lalu coba lagi (429).",
                    )
                    else -> ApiErrorInfo(
                        statusCode = code,
                        badge = code.toString(),
                        title = "Permintaan Gagal ($code)",
                        message = serverMessage ?: "Permintaan gagal diproses oleh server (HTTP $code).",
                        fieldErrors = fieldErrors,
                    )
                }
            }
            is SocketTimeoutException -> ApiErrorInfo(
                statusCode = null,
                badge = "TIMEOUT",
                title = "Waktu Koneksi Habis",
                message = "Server Kostkus terlalu lama merespons. Periksa koneksi internet lalu coba lagi.",
            )
            is IOException -> ApiErrorInfo(
                statusCode = null,
                badge = "OFFLINE",
                title = "Koneksi ke Server Terputus",
                message = "Tidak dapat terhubung ke server API. Pastikan internet aktif dan server berjalan.",
            )
            else -> ApiErrorInfo(
                statusCode = null,
                badge = "ERROR",
                title = "Terjadi Kendala",
                message = throwable.message ?: "Terjadi kesalahan yang tidak diketahui.",
            )
        }
    }

    fun extractMessage(throwable: Throwable): String = classify(throwable).message

    fun extractFieldErrors(throwable: Throwable): Map<String, String> = classify(throwable).fieldErrors
}
