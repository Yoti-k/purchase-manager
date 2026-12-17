package ru.yoti.purchasemanager.notifications

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import ru.yoti.purchasemanager.data.local.database.AppDatabase
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ExpirationCheckWorker(
    appContext: android.content.Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            ExpirationNotificationHelper.createNotificationChannel(applicationContext)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return Result.success()
            }

            val products = AppDatabase.getDatabase(applicationContext)
                .productDao()
                .getAllProducts()

            // Используем локальный часовой пояс устройства, чтобы дата 19.12.2026
            // не смещалась относительно текущего календарного дня.
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            products.forEach { product ->
                val expirationDate = parseDate(product.expirationDate) ?: return@forEach
                val expiration = Calendar.getInstance().apply {
                    time = expirationDate
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }

                val daysLeft = (expiration.timeInMillis - today.timeInMillis) / 86_400_000L
                if (daysLeft in 0L..7L) {
                    ExpirationNotificationHelper.showExpirationNotification(
                        applicationContext,
                        product,
                        daysLeft
                    )
                }
            }

            Result.success()
        } catch (exception: Exception) {
            Result.retry()
        }
    }

    private fun parseDate(value: String): java.util.Date? {
        if (value.isBlank()) return null

        val formats = listOf("dd.MM.yyyy", "yyyy-MM-dd")
        for (pattern in formats) {
            try {
                val formatter = SimpleDateFormat(pattern, Locale.getDefault()).apply {
                    isLenient = false
                }
                return formatter.parse(value)
            } catch (_: Exception) {
                // Пробуем следующий формат даты.
            }
        }
        return null
    }
}
