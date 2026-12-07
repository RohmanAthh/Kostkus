package id.kostkus.app

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import id.kostkus.app.data.local.SessionManager
import id.kostkus.app.data.remote.AuthAndDynamicUrlInterceptor
import id.kostkus.app.data.remote.KostkusApiService
import okhttp3.Cache
import okhttp3.ConnectionPool
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

// shortcut: AppContainer DI bawaan Android tanpa codegen Hilt agar build tetap ringan dan bebas konflik KSP
class AppContainer(application: Application) {

    val sessionManager = SessionManager(application)

    val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .cache(Cache(File(application.cacheDir, "http_cache"), 15L * 1024L * 1024L))
            .connectionPool(ConnectionPool(8, 2, TimeUnit.MINUTES))
            .addInterceptor(AuthAndDynamicUrlInterceptor(sessionManager))
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(20, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    val api: KostkusApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.DEFAULT_API_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KostkusApiService::class.java)
    }
}

class KostkusApplication : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        id.kostkus.app.worker.BillingReminderScheduler.createChannel(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient { container.okHttpClient }
            .crossfade(120)
            .respectCacheHeaders(false)
            .build()
    }
}
