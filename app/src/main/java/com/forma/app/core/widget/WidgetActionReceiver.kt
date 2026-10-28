package com.forma.app.core.widget

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.updateAll
import com.forma.app.core.audio.ZenFeedbackManager
import com.forma.app.core.util.DateUtils
import com.forma.app.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class WidgetActionReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface WidgetActionEntryPoint {
        fun toggleHabitCompletionUseCase(): ToggleHabitCompletionUseCase
    }

    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == ACTION_TOGGLE_HABIT) {
            val habitId = intent.getStringExtra(EXTRA_HABIT_ID) ?: return
            val date = intent.getStringExtra(EXTRA_DATE) ?: DateUtils.formatDateIso(DateUtils.today())

            val entryPoint = EntryPointAccessors.fromApplication(
                context.applicationContext,
                WidgetActionEntryPoint::class.java
            )
            val toggleUseCase = entryPoint.toggleHabitCompletionUseCase()

            ZenFeedbackManager.triggerTactileTick(context)

            val pendingResult = goAsync()
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    toggleUseCase(habitId, date)
                    ZenFeedbackManager.playTibetanBowl(context)

                    // Refresh all widgets
                    refreshAllWidgets(context)
                } finally {
                    pendingResult.finish()
                }
            }
        }
    }

    companion object {
        const val ACTION_TOGGLE_HABIT = "com.forma.app.action.TOGGLE_HABIT_WIDGET"
        const val EXTRA_HABIT_ID = "extra_habit_id"
        const val EXTRA_DATE = "extra_date"

        fun refreshAllWidgets(context: Context) {
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    FormaGlanceWidget().updateAll(context)
                    HabitListGlanceWidget().updateAll(context)
                    EnsoRingGlanceWidget().updateAll(context)
                    HabitMatrixGlanceWidget().updateAll(context)
                } catch (_: Exception) {}
            }
        }

        fun createToggleIntent(context: Context, habitId: String, date: String): Intent {
            return Intent(context, WidgetActionReceiver::class.java).apply {
                action = ACTION_TOGGLE_HABIT
                putExtra(EXTRA_HABIT_ID, habitId)
                putExtra(EXTRA_DATE, date)
            }
        }
    }
}
