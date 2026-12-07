package id.kostkus.app.data.local

import android.content.Context
import android.content.SharedPreferences
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import id.kostkus.app.BuildConfig
import id.kostkus.app.worker.BillingReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.HttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

sealed interface SessionState {
    data object LoggedOut : SessionState
    data class MustChangePassword(val role: String, val userName: String) : SessionState
    data class Authenticated(val role: String, val userName: String) : SessionState
}

class SessionManager(context: Context) {

    private val appContext = context.applicationContext

    private val prefs: SharedPreferences = run {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "kostkus_secure_session",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    // In-memory volatile cache avoids decrypting EncryptedSharedPreferences on every HTTP request
    @Volatile
    private var cachedToken: String? = prefs.getString(KEY_TOKEN, null)

    @Volatile
    private var cachedRole: String? = prefs.getString(KEY_ROLE, null)

    @Volatile
    private var cachedName: String = prefs.getString(KEY_NAME, "") ?: ""

    @Volatile
    private var cachedBaseUrl: String = resolveInitialBaseUrl()

    @Volatile
    private var cachedHttpUrl: HttpUrl? = cachedBaseUrl.toHttpUrlOrNull()

    private val _sessionState = MutableStateFlow(readInitialState())
    val sessionState: StateFlow<SessionState> = _sessionState.asStateFlow()

    private val _sessionNotice = MutableStateFlow<String?>(null)
    val sessionNotice: StateFlow<String?> = _sessionNotice.asStateFlow()

    private fun resolveInitialBaseUrl(): String {
        val stored = prefs.getString(KEY_BASE_URL, null)?.trim().orEmpty()
        val normalizedDefault = normalizeUrl(BuildConfig.DEFAULT_API_BASE_URL)
        if (stored.isEmpty() || stored.contains("192.168.110.239")) {
            // Auto-heal stale previous LAN IP so existing installs immediately connect to current Wi-Fi server
            prefs.edit().putString(KEY_BASE_URL, normalizedDefault).apply()
            return normalizedDefault
        }
        return normalizeUrl(stored)
    }

    private fun normalizeUrl(raw: String): String {
        val clean = raw.trim().ifEmpty { BuildConfig.DEFAULT_API_BASE_URL }
        return if (clean.endsWith("/")) clean else "$clean/"
    }

    private fun readInitialState(): SessionState {
        val token = cachedToken
        val role = cachedRole
        val name = cachedName
        val mustChange = prefs.getBoolean(KEY_MUST_CHANGE_PASSWORD, false)

        if (token.isNullOrBlank() || role.isNullOrBlank()) {
            return SessionState.LoggedOut
        }
        return if (mustChange) {
            SessionState.MustChangePassword(role, name)
        } else {
            SessionState.Authenticated(role, name)
        }
    }

    fun getToken(): String? = cachedToken

    fun getApiBaseUrl(): String = cachedBaseUrl

    fun getParsedBaseHttpUrl(): HttpUrl? = cachedHttpUrl

    fun setApiBaseUrl(url: String) {
        val normalized = normalizeUrl(url)
        cachedBaseUrl = normalized
        cachedHttpUrl = normalized.toHttpUrlOrNull()
        prefs.edit().putString(KEY_BASE_URL, normalized).apply()
    }

    fun saveLogin(token: String, role: String, userName: String, mustChangePassword: Boolean) {
        cachedToken = token
        cachedRole = role
        cachedName = userName
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_ROLE, role)
            .putString(KEY_NAME, userName)
            .putBoolean(KEY_MUST_CHANGE_PASSWORD, mustChangePassword)
            .apply()

        _sessionState.value = if (mustChangePassword) {
            SessionState.MustChangePassword(role, userName)
        } else {
            SessionState.Authenticated(role, userName)
        }
    }

    fun markPasswordChanged() {
        val role = cachedRole ?: return
        val name = cachedName
        prefs.edit().putBoolean(KEY_MUST_CHANGE_PASSWORD, false).apply()
        _sessionState.value = SessionState.Authenticated(role, name)
    }

    fun requirePasswordChange() {
        val role = cachedRole ?: return
        val name = cachedName
        prefs.edit().putBoolean(KEY_MUST_CHANGE_PASSWORD, true).apply()
        _sessionState.value = SessionState.MustChangePassword(role, name)
    }

    fun clearSession(notice: String? = null) {
        val savedBaseUrl = cachedBaseUrl
        cachedToken = null
        cachedRole = null
        cachedName = ""
        prefs.edit().clear().putString(KEY_BASE_URL, savedBaseUrl).apply()
        runCatching { BillingReminderScheduler.cancelAllReminders(appContext) }
        if (!notice.isNullOrBlank()) {
            _sessionNotice.value = notice
        }
        _sessionState.value = SessionState.LoggedOut
    }

    fun consumeNotice() {
        _sessionNotice.value = null
    }

    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_ROLE = "role"
        private const val KEY_NAME = "user_name"
        private const val KEY_MUST_CHANGE_PASSWORD = "must_change_password"
        private const val KEY_BASE_URL = "api_base_url"
    }
}
