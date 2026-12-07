package id.kostkus.app.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import id.kostkus.app.MainActivity
import id.kostkus.app.R
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.util.concurrent.TimeUnit

class BillingReminderWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        BillingReminderScheduler.createChannel(applicationContext)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        val paymentId = inputData.getLong(KEY_PAYMENT_ID, 1L).toInt()
        val title = inputData.getString(KEY_TITLE) ?: "Pengingat Tagihan Kostkus"
        val message = inputData.getString(KEY_MESSAGE)
            ?: "Tagihan sewa kamar Anda segera jatuh tempo. Ketuk untuk melihat rincian."

        val openIntent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_tab", "payments")
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            paymentId,
            openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_kostkus)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(applicationContext).notify(paymentId, notification)
        return Result.success()
    }

    companion object {
        private const val LEGACY_CHANNEL_ID = "kostkus_billing_reminders"
        const val CHANNEL_ID = "kostkus_billing_reminders_high"
        const val WORK_TAG = "kostkus_billing_reminder_tag"
        const val KEY_PAYMENT_ID = "payment_id"
        const val KEY_TITLE = "title"
        const val KEY_MESSAGE = "message"

        internal fun legacyChannelId(): String = LEGACY_CHANNEL_ID
    }
}

object BillingReminderScheduler {

    fun areNotificationsEnabled(context: Context): Boolean {
        val permGranted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        return permGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.deleteNotificationChannel(BillingReminderWorker.legacyChannelId())
            val channel = NotificationChannel(
                BillingReminderWorker.CHANNEL_ID,
                "Pengingat Tagihan Kost",
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = "Notifikasi pop-up pengingat jatuh tempo sewa kamar Kostkus"
                enableVibration(true)
            }
            manager.createNotificationChannel(channel)
        }
    }

    /**
     * Menghitung jeda ke H-1 pukul 08:00 WIB dari dueDate (yyyy-MM-dd).
     * Mengembalikan minimal 5 detik jika tanggal sudah dekat/terlewat.
     */
    fun calculateHMinus1DelaySeconds(dueDateIso: String?): Long {
        val zone = ZoneId.of("Asia/Jakarta")
        val now = LocalDateTime.now(zone)
        val parsedDate = runCatching {
            dueDateIso?.take(10)?.let { LocalDate.parse(it) }
        }.getOrNull() ?: now.toLocalDate().plusDays(1)

        val target = parsedDate.minusDays(1).atTime(LocalTime.of(8, 0))
        val seconds = ChronoUnit.SECONDS.between(now, target)
        return if (seconds > 5L) seconds else 5L
    }

    fun scheduleReminder(
        context: Context,
        paymentId: Long,
        title: String,
        message: String,
        delaySeconds: Long,
    ) {
        createChannel(context)
        val request = OneTimeWorkRequestBuilder<BillingReminderWorker>()
            .setInitialDelay(delaySeconds.coerceAtLeast(1L), TimeUnit.SECONDS)
            .addTag(BillingReminderWorker.WORK_TAG)
            .setInputData(
                workDataOf(
                    BillingReminderWorker.KEY_PAYMENT_ID to paymentId,
                    BillingReminderWorker.KEY_TITLE to title,
                    BillingReminderWorker.KEY_MESSAGE to message,
                ),
            )
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            "kostkus_billing_reminder_$paymentId",
            ExistingWorkPolicy.REPLACE,
            request,
        )
    }

    fun cancelReminder(context: Context, paymentId: Long) {
        WorkManager.getInstance(context).cancelUniqueWork("kostkus_billing_reminder_$paymentId")
    }

    fun cancelAllReminders(context: Context) {
        WorkManager.getInstance(context).cancelAllWorkByTag(BillingReminderWorker.WORK_TAG)
    }
}
