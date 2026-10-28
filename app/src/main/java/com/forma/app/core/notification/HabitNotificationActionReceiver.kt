package com.forma.app.core.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.forma.app.core.util.DateUtils
import com.forma.app.core.widget.WidgetActionReceiver
import com.forma.app.domain.repository.HabitRepository
import com.forma.app.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class HabitNotificationActionReceiver : BroadcastReceiver() {

    @Inject
    lateinit var toggleHabitCompletionUseCase: ToggleHabitCompletionUseCase

    @Inject
    lateinit var habitRepository: HabitRepository

    @Inject
    lateinit var notificationHelper: NotificationHelper

    companion object {
        const val ACTION_COMPLETE = "com.forma.app.ACTION_COMPLETE_HABIT"
        const val ACTION_STAYED_CLEAN = "com.forma.app.ACTION_STAYED_CLEAN"
        const val ACTION_SLIPPED = "com.forma.app.ACTION_SLIPPED"
        const val ACTION_SNOOZE = "com.forma.app.ACTION_SNOOZE_HABIT"

        const val EXTRA_HABIT_ID = "EXTRA_HABIT_ID"
        const val EXTRA_HABIT_NAME = "EXTRA_HABIT_NAME"
        const val EXTRA_HABIT_ICON = "EXTRA_HABIT_ICON"
        const val EXTRA_IS_NEGATIVE = "EXTRA_IS_NEGATIVE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
        val habitName = intent.getStringExtra(EXTRA_HABIT_NAME) ?: "Ritual"
        val habitIcon = intent.getStringExtra(EXTRA_HABIT_ICON) ?: "spa"
        val isNegative = intent.getBooleanExtra(EXTRA_IS_NEGATIVE, false)

        NotificationManagerCompat.from(context).cancel(habitId.hashCode())

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                when (intent.action) {
                    ACTION_COMPLETE, ACTION_STAYED_CLEAN -> {
                        val dateIso = DateUtils.formatDateIso(DateUtils.today())
                        toggleHabitCompletionUseCase(habitId, dateIso)
                        WidgetActionReceiver.refreshAllWidgets(context)
                    }
                    ACTION_SLIPPED -> {
                        val habit = habitRepository.getHabitById(habitId).first()
                        if (habit != null) {
                            habitRepository.updateHabit(habit.copy(quitTimestamp = System.currentTimeMillis()))
                            WidgetActionReceiver.refreshAllWidgets(context)
                        }
                    }
                    ACTION_SNOOZE -> {
                        val triggerMillis = System.currentTimeMillis() + 10 * 60 * 1000L
                        notificationHelper.scheduleHabitAlarmExactMillis(
                            habitId = habitId,
                            habitName = habitName,
                            habitIcon = habitIcon,
                            triggerAtMillis = triggerMillis,
                            isNegative = isNegative
                        )
                    }
                }
            } catch (e: Exception) {
                android.util.Log.e("HabitActionReceiver", "Failed to process notification action: ${intent.action}", e)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
