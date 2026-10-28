package com.forma.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class HabitAlarmReceiver : BroadcastReceiver() {

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra("HABIT_ID") ?: return
        val habitName = intent.getStringExtra("HABIT_NAME") ?: "Habit"
        val habitIcon = intent.getStringExtra("HABIT_ICON") ?: "target"
        val isNegative = intent.getBooleanExtra("IS_NEGATIVE", false)
        val minutesFromMidnight = intent.getIntExtra("MINUTES_FROM_MIDNIGHT", -1)

        notificationHelper.showHabitNotification(
            habitId = habitId,
            habitName = habitName,
            habitIcon = habitIcon,
            isNegative = isNegative
        )

        // Re-schedule for the next day so repeating alarms recur automatically
        if (minutesFromMidnight >= 0) {
            notificationHelper.scheduleHabitAlarm(
                habitId = habitId,
                habitName = habitName,
                habitIcon = habitIcon,
                minutesFromMidnight = minutesFromMidnight,
                isNegative = isNegative
            )
        }
    }
}
