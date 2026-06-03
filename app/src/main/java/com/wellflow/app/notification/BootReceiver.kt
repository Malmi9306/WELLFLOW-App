package com.wellflow.app.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.wellflow.app.data.PreferencesManager

/**
 * Broadcast receiver to reschedule hydration reminders after device reboot
 */
class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            val prefsManager = PreferencesManager(context)
            
            // Reschedule hydration reminders if enabled
            if (prefsManager.isHydrationReminderEnabled) {
                HydrationWorker.scheduleReminder(context)
            }
        }
    }
}

