package com.wellflow.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.wellflow.app.R
import com.wellflow.app.data.PreferencesManager
import com.wellflow.app.data.model.HabitLog
import com.wellflow.app.ui.main.MainActivity

/**
 * Home Screen Widget Provider
 * Shows today's habit completion percentage
 * Advanced Feature: Widget showing habit progress
 */
class HabitWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        // Update all widgets
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onEnabled(context: Context) {
        // Enter relevant functionality for when the first widget is created
    }

    override fun onDisabled(context: Context) {
        // Enter relevant functionality for when the last widget is disabled
    }

    companion object {
        /**
         * Update a single widget instance
         */
        fun updateAppWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int
        ) {
            val prefsManager = PreferencesManager(context)
            val habits = prefsManager.getHabits()
            val today = HabitLog.getTodayDate()

            // Calculate today's progress
            var totalTarget = 0
            var totalCompleted = 0

            if (habits.isNotEmpty()) {
                habits.forEach { habit ->
                    totalTarget += habit.targetPerDay
                    val log = prefsManager.getHabitLogForHabitAndDate(habit.id, today)
                    totalCompleted += minOf(log?.count ?: 0, habit.targetPerDay)
                }
            }

            val percentage = if (totalTarget > 0) {
                (totalCompleted * 100) / totalTarget
            } else 0

            // Create an Intent to launch MainActivity when clicked
            val intent = Intent(context, MainActivity::class.java)
            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            // Construct the RemoteViews object
            val views = RemoteViews(context.packageName, R.layout.widget_habit_progress)
            
            if (habits.isEmpty()) {
                views.setTextViewText(R.id.tvWidgetTitle, "WellFlow")
                views.setTextViewText(R.id.tvWidgetPercentage, "--")
                views.setTextViewText(R.id.tvWidgetSubtitle, context.getString(R.string.widget_no_data))
            } else {
                views.setTextViewText(R.id.tvWidgetTitle, "Today's Progress")
                views.setTextViewText(R.id.tvWidgetPercentage, "$percentage%")
                views.setTextViewText(
                    R.id.tvWidgetSubtitle,
                    "$totalCompleted of $totalTarget tasks completed"
                )
            }
            
            views.setProgressBar(R.id.progressBarWidget, 100, percentage, false)
            views.setOnClickPendingIntent(R.id.widgetContainer, pendingIntent)

            // Update the widget
            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        /**
         * Update all widget instances
         */
        fun updateAllWidgets(context: Context) {
            val appWidgetManager = AppWidgetManager.getInstance(context)
            val appWidgetIds = appWidgetManager.getAppWidgetIds(
                android.content.ComponentName(context, com.wellflow.app.widget.HabitWidgetProvider::class.java)
            )
            
            for (appWidgetId in appWidgetIds) {
                updateAppWidget(context, appWidgetManager, appWidgetId)
            }
        }
    }
}

