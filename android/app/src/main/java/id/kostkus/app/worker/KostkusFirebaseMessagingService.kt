package id.kostkus.app.worker

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessaging
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import id.kostkus.app.AppContainer
import id.kostkus.app.KostkusApplication
import id.kostkus.app.MainActivity
import id.kostkus.app.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class KostkusFirebaseMessagingService : FirebaseMessagingService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        val container = (application as? KostkusApplication)?.container ?: return
        if (container.sessionManager.getToken().isNullOrBlank()) return
        serviceScope.launch {
            runCatching { container.api.updateFcmToken(mapOf("fcm_token" to token)) }
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        if (!BillingReminderScheduler.areNotificationsEnabled(applicationContext)) return

        val title = message.notification?.title
            ?: message.data["title"]
            ?: "Pemberitahuan Kostkus"
        val body = message.notification?.body
            ?: message.data["body"]
            ?: return
        val openTab = message.data["open_tab"] ?: "home"

        BillingReminderScheduler.createChannel(applicationContext)

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("open_tab", openTab)
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            System.currentTimeMillis().toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(applicationContext, BillingReminderWorker.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_kostkus)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext)
            .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }
}

object FcmTokenRegistrar {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun syncCurrentToken(container: AppContainer) {
        if (container.sessionManager.getToken().isNullOrBlank()) return
        runCatching {
            FirebaseMessaging.getInstance().token.addOnSuccessListener { token ->
                if (!token.isNullOrBlank()) {
                    scope.launch {
                        runCatching { container.api.updateFcmToken(mapOf("fcm_token" to token)) }
                    }
                }
            }
        }
    }
}
