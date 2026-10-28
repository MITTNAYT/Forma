package com.forma.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.forma.app.domain.repository.HabitRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootCompletedReceiver : BroadcastReceiver() {

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var notificationHelper: NotificationHelper

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action in listOf(
                Intent.ACTION_BOOT_COMPLETED,
                "android.intent.action.QUICKBOOT_POWERON",
                Intent.ACTION_MY_PACKAGE_REPLACED,
                Intent.ACTION_TIME_CHANGED,
                Intent.ACTION_TIMEZONE_CHANGED
            )
        ) {
            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    val habits = habitRepository.getAllHabits(includeArchived = false).first()
                    habits.forEach { habit ->
                        habit.reminderTimeMinutes?.let { minutes ->
                            notificationHelper.scheduleHabitAlarm(
                                habitId = habit.id,
                                habitName = habit.name,
                                habitIcon = habit.icon,
                                minutesFromMidnight = minutes,
                                isNegative = habit.isNegative
                            )
                        }
                    }
                } catch (e: Exception) {
                    Log.e("BootCompletedReceiver", "Failed to reschedule habit alarms on $action", e)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }
}
