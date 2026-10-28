package com.forma.app.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.forma.app.core.notification.NotificationHelper
import com.forma.app.domain.model.Habit
import com.forma.app.domain.model.HabitStreakInfo
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.repository.HabitRepository
import com.forma.app.domain.usecase.CalculateStreakUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

import com.forma.app.core.util.DateUtils
import com.forma.app.domain.usecase.ToggleHabitCompletionUseCase
import java.time.LocalDate

data class HabitsUiState(
    val activeHabits: List<Habit> = emptyList(),
    val archivedHabits: List<Habit> = emptyList(),
    val streaksMap: Map<String, HabitStreakInfo> = emptyMap(),
    val selectedTimeOfDayFilter: TimeOfDay? = null,
    val searchQuery: String = "",
    val showArchived: Boolean = false,
    val isLoading: Boolean = false
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val toggleHabitCompletionUseCase: ToggleHabitCompletionUseCase,
    private val notificationHelper: NotificationHelper
) : ViewModel() {

    private val _selectedTimeOfDayFilter = MutableStateFlow<TimeOfDay?>(null)
    val selectedTimeOfDayFilter: StateFlow<TimeOfDay?> = _selectedTimeOfDayFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showArchived = MutableStateFlow(false)
    val showArchived: StateFlow<Boolean> = _showArchived.asStateFlow()

    val uiState: StateFlow<HabitsUiState> = combine(
        habitRepository.getAllHabits(includeArchived = true),
        habitRepository.getAllCompletions(),
        _selectedTimeOfDayFilter,
        _searchQuery,
        _showArchived
    ) { allHabits, allCompletions, filter, query, showArchived ->

        val completionsByHabit = allCompletions.groupBy { it.habitId }
        val streaks = allHabits.associate { habit ->
            val completions = completionsByHabit[habit.id] ?: emptyList()
            habit.id to calculateStreakUseCase(habit, completions)
        }

        val q = query.trim()
        val active = allHabits.filter { !it.archived }
            .filter { filter == null || it.timeOfDay == filter }
            .filter {
                q.isBlank() ||
                it.name.contains(q, ignoreCase = true) ||
                (it.stackedCueText?.contains(q, ignoreCase = true) == true) ||
                it.timeOfDay.name.contains(q, ignoreCase = true)
            }

        val archived = allHabits.filter { it.archived }
            .filter {
                q.isBlank() ||
                it.name.contains(q, ignoreCase = true)
            }

        HabitsUiState(
            activeHabits = active,
            archivedHabits = archived,
            streaksMap = streaks,
            selectedTimeOfDayFilter = filter,
            searchQuery = query,
            showArchived = showArchived,
            isLoading = false
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HabitsUiState(isLoading = true))

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setTimeOfDayFilter(filter: TimeOfDay?) {
        _selectedTimeOfDayFilter.value = filter
    }

    fun setShowArchived(show: Boolean) {
        _showArchived.value = show
    }

    fun toggleWintering(habit: Habit) {
        viewModelScope.launch {
            val updated = habit.copy(
                isWintering = !habit.isWintering,
                updatedAt = System.currentTimeMillis()
            )
            habitRepository.insertHabit(updated)
        }
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.insertHabit(habit)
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
    }

    fun completeHabit(habitId: String) {
        viewModelScope.launch {
            val dateIso = DateUtils.formatDateIso(LocalDate.now())
            toggleHabitCompletionUseCase(
                habitId = habitId,
                date = dateIso,
                currentlyCompleted = false
            )
        }
    }

    fun archiveHabit(habit: Habit) {
        viewModelScope.launch {
            val willBeArchived = !habit.archived
            habitRepository.archiveHabit(habit.id, willBeArchived)
            if (willBeArchived) {
                notificationHelper.cancelHabitAlarm(habit.id)
            } else {
                habit.reminderTimeMinutes?.let { minutes ->
                    notificationHelper.scheduleHabitAlarm(
                        habitId = habit.id,
                        habitName = habit.name,
                        habitIcon = habit.icon,
                        minutesFromMidnight = minutes
                    )
                }
            }
        }
    }

    fun quickAddHabitInline(name: String) {
        val trimmed = name.trim()
        if (trimmed.isNotBlank()) {
            viewModelScope.launch {
                val newHabit = Habit(
                    name = trimmed,
                    colorTag = "#4E6542",
                    icon = "target",
                    timeOfDay = _selectedTimeOfDayFilter.value ?: TimeOfDay.ANYTIME
                )
                habitRepository.insertHabit(newHabit)
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            habitRepository.deleteHabit(habit)
            notificationHelper.cancelHabitAlarm(habit.id)
        }
    }
}
