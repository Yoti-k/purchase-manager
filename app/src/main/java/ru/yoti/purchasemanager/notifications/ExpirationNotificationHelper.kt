package ru.yoti.purchasemanager.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import ru.yoti.purchasemanager.MainActivity
import ru.yoti.purchasemanager.R
import ru.yoti.purchasemanager.data.local.entity.Product
import java.util.concurrent.TimeUnit

object ExpirationNotificationHelper {

    const val CHANNEL_ID = "expiration_notifications"
    
    private const val PERIODIC_WORK_NAME = "expiration_check_daily"
    private const val ONE_TIME_WORK_NAME = "expiration_check_on_start"
    private const val PRODUCT_CHANGE_WORK_NAME = "expiration_check_after_product_change"

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.expiration_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.expiration_channel_description)
            }

            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    private fun noNetworkConstraints() = Constraints.Builder()
        .setRequiredNetworkType(androidx.work.NetworkType.NOT_REQUIRED)
        .build()

    fun scheduleExpirationChecks(context: Context) {
        val periodicRequest = PeriodicWorkRequestBuilder<ExpirationCheckWorker>(
            24, TimeUnit.HOURS
        ).setConstraints(noNetworkConstraints()).build()

        val immediateRequest = OneTimeWorkRequestBuilder<ExpirationCheckWorker>()
            .setConstraints(noNetworkConstraints())
            .build()

        val workManager = WorkManager.getInstance(context)
        workManager.enqueueUniquePeriodicWork(
            PERIODIC_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            periodicRequest
        )
        workManager.enqueueUniqueWork(
            ONE_TIME_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            immediateRequest
        )
    }

    /**
     * Запускает проверку сразу после добавления или изменения товара.
     * Это важно: не нужно ждать следующего ежедневного запуска.
     */
    fun scheduleExpirationCheckNow(context: Context) {
        val request = OneTimeWorkRequestBuilder<ExpirationCheckWorker>()
            .setConstraints(noNetworkConstraints())
            .build()

        WorkManager.getInstance(context).enqueueUniqueWork(
            PRODUCT_CHANGE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun showExpirationNotification(context: Context, product: Product, daysLeft: Long) {
        val openAppIntent = Intent(context, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            context,
            product.id,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val message = when (daysLeft) {
            0L -> context.getString(R.string.expiration_today)
            1L -> context.getString(R.string.expiration_one_day)
            else -> context.getString(R.string.expiration_days, daysLeft)
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(product.name)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(context.getString(R.string.expiration_body, message)))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(product.id, notification)
    }
}
