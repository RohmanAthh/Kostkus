package id.kostkus.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import id.kostkus.app.data.local.SessionState
import id.kostkus.app.ui.auth.ForceChangePasswordScreen
import id.kostkus.app.ui.auth.LoginScreen
import id.kostkus.app.ui.pengelola.PengelolaMainScreen
import id.kostkus.app.ui.penghuni.PenghuniMainScreen
import id.kostkus.app.ui.theme.KostkusMotion
import id.kostkus.app.ui.theme.KostkusTheme
import id.kostkus.app.ui.theme.rememberReduceMotion
import id.kostkus.app.worker.BillingReminderScheduler
import id.kostkus.app.worker.FcmTokenRegistrar

class MainActivity : ComponentActivity() {

    private var openTabRequest by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        consumeNavigationIntent(intent)

        val appContainer = (application as KostkusApplication).container
        BillingReminderScheduler.createChannel(applicationContext)

        setContent {
            KostkusTheme {
                val sessionState by appContainer.sessionManager.sessionState.collectAsState()
                val reduceMotion = rememberReduceMotion()

                LaunchedEffect(sessionState) {
                    if (sessionState is SessionState.Authenticated) {
                        FcmTokenRegistrar.syncCurrentToken(appContainer)
                    }
                }

                AnimatedContent(
                    targetState = sessionState,
                    contentKey = { state ->
                        when (state) {
                            is SessionState.LoggedOut -> "logged_out"
                            is SessionState.MustChangePassword -> "must_change_${state.role}"
                            is SessionState.Authenticated -> "auth_${state.role}"
                        }
                    },
                    transitionSpec = {
                        val forward = targetState !is SessionState.LoggedOut
                        KostkusMotion.directionalTabTransform(
                            forward = forward,
                            reduceMotion = reduceMotion,
                        )
                    },
                    label = "sessionRouteSwap",
                ) { state ->
                    when (state) {
                        is SessionState.LoggedOut -> {
                            LoginScreen(container = appContainer)
                        }
                        is SessionState.MustChangePassword -> {
                            ForceChangePasswordScreen(
                                container = appContainer,
                                userName = state.userName,
                            )
                        }
                        is SessionState.Authenticated -> {
                            if (state.role == "pengelola") {
                                PengelolaMainScreen(
                                    container = appContainer,
                                    userName = state.userName,
                                )
                            } else {
                                PenghuniMainScreen(
                                    container = appContainer,
                                    userName = state.userName,
                                    openTabRequest = openTabRequest,
                                    onOpenTabHandled = { openTabRequest = null },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        consumeNavigationIntent(intent)
    }

    private fun consumeNavigationIntent(intent: Intent?) {
        val target = intent?.getStringExtra("open_tab")
        if (!target.isNullOrBlank()) {
            openTabRequest = target
            intent.removeExtra("open_tab")
        }
    }
}
