package com.forma.app.ui.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.forma.app.core.notification.NotificationHelper
import com.forma.app.core.util.DateUtils
import com.forma.app.domain.model.Habit
import com.forma.app.domain.model.HabitStreakInfo
import com.forma.app.domain.model.MosaikDashboardState
import com.forma.app.domain.model.MosaikMetricsCalculator
import com.forma.app.domain.model.SubscriptionTier
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.repository.BillingRepository
import com.forma.app.domain.repository.HabitRepository
import com.forma.app.domain.usecase.CalculateStreakUseCase
import com.forma.app.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HabitsUiState(
    val activeHabits: List<Habit> = emptyList(),
    val archivedHabits: List<Habit> = emptyList(),
    val streaksMap: Map<String, HabitStreakInfo> = emptyMap(),
    val completedTodayIds: Set<String> = emptySet(),
    val weeklyDotsMap: Map<String, List<Boolean>> = emptyMap(),
    val mosaikState: MosaikDashboardState = MosaikDashboardState(),
    val selectedTimeOfDayFilter: TimeOfDay? = null,
    val searchQuery: String = "",
    val showArchived: Boolean = false,
    val isLoading: Boolean = false,
    val isPro: Boolean = true,
    val currentTier: SubscriptionTier = SubscriptionTier.FREE
)

private data class HabitFilterParams(
    val timeOfDay: TimeOfDay?,
    val query: String,
    val showArchived: Boolean
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val habitRepository: HabitRepository,
    private val calculateStreakUseCase: CalculateStreakUseCase,
    private val toggleHabitCompletionUseCase: ToggleHabitCompletionUseCase,
    private val notificationHelper: NotificationHelper,
    private val billingRepository: BillingRepository
) : ViewModel() {

    private val _selectedTimeOfDayFilter = MutableStateFlow<TimeOfDay?>(null)
    val selectedTimeOfDayFilter: StateFlow<TimeOfDay?> = _selectedTimeOfDayFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _showArchived = MutableStateFlow(false)
    val showArchived: StateFlow<Boolean> = _showArchived.asStateFlow()

    private val _filterParams = combine(
        _selectedTimeOfDayFilter,
        _searchQuery,
        _showArchived
    ) { filter, query, showArchived ->
        HabitFilterParams(filter, query, showArchived)
    }

    val uiState: StateFlow<HabitsUiState> = combine(
        habitRepository.getAllHabits(includeArchived = true),
        habitRepository.getAllCompletions(),
        _filterParams,
        billingRepository.currentTier
    ) { allHabits, allCompletions, filterParams, tier ->

        val completionsByHabit = allCompletions.groupBy { it.habitId }
        val today = LocalDate.now()
        val todayIso = DateUtils.formatDateIso(today)
        val monday = today.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
        val weekIsoDates = (0..6).map { DateUtils.formatDateIso(monday.plusDays(it.toLong())) }

        val completedTodayIds = allCompletions
            .filter { it.date == todayIso }
            .map { it.habitId }
            .toSet()

        val weeklyDots = allHabits.associate { habit ->
            val datesSet = (completionsByHabit[habit.id] ?: emptyList()).map { it.date }.toSet()
            habit.id to weekIsoDates.map { it in datesSet }
        }

        val streaks = allHabits.associate { habit ->
            val completions = completionsByHabit[habit.id] ?: emptyList()
            habit.id to calculateStreakUseCase(habit, completions)
        }

        val q = filterParams.query.trim()
        val active = allHabits.filter { !it.archived }
            .filter { filterParams.timeOfDay == null || it.timeOfDay == filterParams.timeOfDay }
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

        val mosaikState = MosaikMetricsCalculator.compute(allHabits, allCompletions, today)

        HabitsUiState(
            activeHabits = active,
            archivedHabits = archived,
            streaksMap = streaks,
            completedTodayIds = completedTodayIds,
            weeklyDotsMap = weeklyDots,
            mosaikState = mosaikState,
            selectedTimeOfDayFilter = filterParams.timeOfDay,
            searchQuery = filterParams.query,
            showArchived = filterParams.showArchived,
            isLoading = false,
            isPro = true,
            currentTier = tier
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

    fun saveHabit(habit: Habit, onProRequired: (() -> Unit)? = null) {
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

    fun toggleHabitToday(habitId: String, currentlyCompleted: Boolean) {
        viewModelScope.launch {
            val dateIso = DateUtils.formatDateIso(LocalDate.now())
            toggleHabitCompletionUseCase(
                habitId = habitId,
                date = dateIso,
                currentlyCompleted = currentlyCompleted
            )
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

    fun quickAddHabitInline(name: String, onProRequired: (() -> Unit)? = null) {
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
