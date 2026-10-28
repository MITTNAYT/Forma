package com.forma.app.domain.usecase

import android.content.Context
import com.forma.app.core.widget.WidgetActionReceiver
import com.forma.app.domain.model.HabitCompletion
import com.forma.app.domain.repository.HabitRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.UUID
import javax.inject.Inject

class ToggleHabitCompletionUseCase @Inject constructor(
    private val habitRepository: HabitRepository,
    @ApplicationContext private val context: Context
) {
    suspend operator fun invoke(habitId: String, date: String, currentlyCompleted: Boolean) {
        if (currentlyCompleted) {
            habitRepository.deleteCompletion(habitId, date)
        } else {
            habitRepository.recordCompletion(
                HabitCompletion(
                    id = UUID.randomUUID().toString(),
                    habitId = habitId,
                    date = date,
                    completedAt = System.currentTimeMillis()
                )
            )
        }
        WidgetActionReceiver.refreshAllWidgets(context)
    }

    suspend operator fun invoke(habitId: String, date: String) {
        val completions = habitRepository.getCompletionsForDate(date).first()
        val isCompleted = completions.any { it.habitId == habitId }
        invoke(habitId, date, isCompleted)
    }
}
