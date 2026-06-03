package com.wellflow.app.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.work.*
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.ui.main.MainActivity
import java.util.concurrent.TimeUnit

/**
 * WorkManager worker for hydration reminders
 * Sends periodic notifications to remind user to drink water
 */
class HydrationWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    companion object {
        private const val WORK_NAME = "hydration_reminder"
        private const val CHANNEL_ID = "hydration_channel"
        private const val NOTIFICATION_ID = 1001

        /**
         * Schedule periodic hydration reminders
         */
        fun scheduleReminder(context: Context) {
            val prefsManager = PreferencesManager(context)
            val intervalMinutes = prefsManager.hydrationIntervalMinutes.toLong()

            val constraints = Constraints.Builder()
                .setRequiresBatteryNotLow(false)
                .build()

            val workRequest = PeriodicWorkRequestBuilder<HydrationWorker>(
                intervalMinutes, TimeUnit.MINUTES
            )
                .setConstraints(constraints)
                .setInitialDelay(intervalMinutes, TimeUnit.MINUTES)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                workRequest
            )
        }

        /**
         * Cancel hydration reminders
         */
        fun cancelReminder(context: Context) {
            WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
        }

        /**
         * Test notification immediately (for debugging)
         */
        fun testNotification(context: Context) {
            // Create notification channel
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "Hydration Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Reminders to drink water throughout the day"
                    enableVibration(true)
                }

                val notificationManager = context.getSystemService(
                    Context.NOTIFICATION_SERVICE
                ) as NotificationManager
                
                notificationManager.createNotificationChannel(channel)
            }

            // Show notification
            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                putExtra("navigate_to", "hydration")
            }

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_hydration)
                .setContentTitle(context.getString(R.string.hydration_reminder_title))
                .setContentText(context.getString(R.string.hydration_reminder_text))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .setDefaults(NotificationCompat.DEFAULT_ALL)
                .setVibrate(longArrayOf(0, 300, 200, 300))
                .setLights(0xFF3B82F6.toInt(), 1000, 1000)
                .setStyle(NotificationCompat.BigTextStyle()
                    .bigText(context.getString(R.string.hydration_reminder_text) + 
                        "\n\nTap to open WellFlow and log your water intake!"))
                .build()

            val notificationManager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            notificationManager.notify(NOTIFICATION_ID, notification)
        }
    }

    override fun doWork(): Result {
        val prefsManager = PreferencesManager(applicationContext)
        
        // Check if reminders are still enabled
        if (!prefsManager.isHydrationReminderEnabled) {
            return Result.success()
        }

        // Create notification channel (required for Android 8.0+)
        createNotificationChannel()

        // Show notification
        showNotification()

        return Result.success()
    }

    /**
     * Create notification channel for hydration reminders
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Hydration Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders to drink water throughout the day"
                enableVibration(true)
            }

            val notificationManager = applicationContext.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager
            
            notificationManager.createNotificationChannel(channel)
        }
    }

    /**
     * Show hydration reminder notification
     */
    private fun showNotification() {
        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("navigate_to", "hydration")
        }

        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_hydration)
            .setContentTitle(applicationContext.getString(R.string.hydration_reminder_title))
            .setContentText(applicationContext.getString(R.string.hydration_reminder_text))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setVibrate(longArrayOf(0, 300, 200, 300))
            .setLights(0xFF3B82F6.toInt(), 1000, 1000)
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText(applicationContext.getString(R.string.hydration_reminder_text) + 
                    "\n\nTap to open WellFlow and log your water intake!"))
            .build()

        val notificationManager = applicationContext.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}

