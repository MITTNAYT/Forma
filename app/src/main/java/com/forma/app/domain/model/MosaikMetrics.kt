package com.forma.app.domain.model

import androidx.compose.runtime.Immutable
import com.forma.app.core.util.DateUtils
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

@Immutable
data class MosaikTileState(
    val dayNumber: Int, // 1..66
    val dateIso: String,
    val completedCount: Int,
    val intensity: Float, // 0f = empty, >0f..1f = filled sea glass
    val isToday: Boolean,
    val isFuture: Boolean,
    val toneSlot: Int // 0..4 artwork color slot for painting the mosaic picture
)

@Immutable
data class MonthCalendarCell(
    val dayOfMonth: Int,
    val dateIso: String,
    val completedCount: Int,
    val scheduledCount: Int,
    val intensity: Float,
    val isToday: Boolean,
    val isFuture: Boolean
)

@Immutable
data class YearMonthSummary(
    val monthNumber: Int, // 1..12
    val shortName: String,
    val activeDays: Int,
    val totalCompletions: Int,
    val elapsedDaysInMonth: Int,
    val isCurrentMonth: Boolean,
    val isFutureMonth: Boolean
)

@Immutable
data class ConsistencyBadgeReward(
    val milestoneDays: Int, // 21, 42, 63, 84, ...
    val title: String,
    val subtitle: String,
    val iconKey: String,
    val unlocked: Boolean,
    val unlockedDateIso: String? = null
)

@Immutable
data class MosaikDashboardState(
    val momentumScore: Int = 0,
    val momentumDeltaPercent: Int = 0,
    val momentumBars: List<Float> = List(14) { 0.16f },
    val dayOf66: Int = 1,
    val remainingToRevealToday: Int = 0,
    val canvasTiles: List<MosaikTileState> = emptyList(),
    val habitHistory28Map: Map<String, List<Boolean>> = emptyMap(),
    val habitCanvas66Map: Map<String, List<MosaikTileState>> = emptyMap(),
    val currentMonthLabel: String = "",
    val monthStartOffset: Int = 0,
    val monthCells: List<MonthCalendarCell> = emptyList(),
    val habitMonthCellsMap: Map<String, List<MonthCalendarCell>> = emptyMap(),
    val yearLabel: String = "",
    val yearMonths: List<YearMonthSummary> = emptyList(),
    val habitYearMonthsMap: Map<String, List<YearMonthSummary>> = emptyMap(),
    val consistentDaysTotal: Int = 0,
    val daysIntoCurrent21Cycle: Int = 0,
    val daysToNextBadge: Int = 21,
    val badgeRewards: List<ConsistencyBadgeReward> = emptyList()
)

/**
 * Pure domain calculator backing Mosaik's 66-day sea-glass canvas, soft 0-100 momentum
 * score, 14-day rhythm equalizer, and 28-day per-habit mini consistency matrices.
 */
object MosaikMetricsCalculator {

    private const val CANVAS_TOTAL_DAYS = 66
    private const val HISTORY_DAYS = 28

    // Deterministic 6x11 landscape horizon color-slot artwork pattern (coastal sea-glass bands)
    // 0 = deep sea teal, 1 = sage glass, 2 = warm amber glass, 3 = misty slate, 4 = seafoam highlight
    private val MOSAIC_ART_PATTERN = intArrayOf(
        3, 3, 4, 4, 1, 1, 3, 4, 2, 2, 3,
        3, 0, 4, 1, 1, 4, 3, 2, 2, 4, 1,
        0, 0, 1, 1, 4, 0, 0, 4, 2, 1, 1,
        0, 3, 1, 4, 0, 0, 3, 1, 4, 2, 0,
        1, 1, 4, 0, 3, 1, 1, 4, 0, 3, 2,
        1, 2, 2, 4, 1, 0, 3, 2, 4, 1, 0
    )

    fun compute(
        habits: List<Habit>,
        completions: List<HabitCompletion>,
        today: LocalDate = LocalDate.now()
    ): MosaikDashboardState {
        val activeHabits = habits.filter { !it.archived }
        val activeCount = activeHabits.size.coerceAtLeast(1)
        val todayIso = DateUtils.formatDateIso(today)

        val validCompletions = completions.filter { it.date <= todayIso }
        val completionsByDate = validCompletions.groupBy { it.date }
        val completionsByHabit = validCompletions.groupBy { it.habitId }

        // 1. 28-day per-habit completion history (oldest -> today)
        val dates28 = (HISTORY_DAYS - 1 downTo 0).map { offset ->
            DateUtils.formatDateIso(today.minusDays(offset.toLong()))
        }
        val habitHistory28Map = habits.associate { habit ->
            val completedDates = (completionsByHabit[habit.id] ?: emptyList()).map { it.date }.toSet()
            habit.id to dates28.map { it in completedDates }
        }

        // 2. Determine 66-day cycle origin from earliest completion or active habit creation
        val earliestCompletionDate = validCompletions.minOfOrNull { it.date }?.let {
            try { LocalDate.parse(it) } catch (_: Exception) { null }
        }
        val earliestHabitDate = activeHabits
            .map { it.createdAt }
            .filter { it > 0L }
            .minOrNull()
            ?.let { millis ->
                try {
                    java.time.Instant.ofEpochMilli(millis)
                        .atZone(java.time.ZoneId.systemDefault())
                        .toLocalDate()
                } catch (_: Exception) { null }
            }
        val anchorDate = listOfNotNull(earliestCompletionDate, earliestHabitDate, today).minOrNull() ?: today
        val daysSinceAnchor = ChronoUnit.DAYS.between(anchorDate, today).toInt().coerceAtLeast(0)
        val cycleIndex = daysSinceAnchor / CANVAS_TOTAL_DAYS
        val cycleStartDate = anchorDate.plusDays((cycleIndex * CANVAS_TOTAL_DAYS).toLong())
        val dayOf66 = (daysSinceAnchor % CANVAS_TOTAL_DAYS) + 1

        // Build 66 sea-glass tiles
        val canvasTiles = (0 until CANVAS_TOTAL_DAYS).map { idx ->
            val tileDate = cycleStartDate.plusDays(idx.toLong())
            val tileIso = DateUtils.formatDateIso(tileDate)
            val isFuture = tileDate.isAfter(today)
            val isToday = tileDate == today
            val dayCompletedCount = if (isFuture) 0 else (completionsByDate[tileIso]?.size ?: 0)
            val rawIntensity = if (dayCompletedCount == 0 || isFuture) {
                0f
            } else {
                (dayCompletedCount.toFloat() / activeCount.toFloat()).coerceIn(0.35f, 1f)
            }
            MosaikTileState(
                dayNumber = idx + 1,
                dateIso = tileIso,
                completedCount = dayCompletedCount,
                intensity = rawIntensity,
                isToday = isToday,
                isFuture = isFuture,
                toneSlot = MOSAIC_ART_PATTERN[idx % MOSAIC_ART_PATTERN.size]
            )
        }

        // Build per-habit 66-day mosaic tiles across the exact same 66-day window
        val habitCanvas66Map = habits.associate { habit ->
            val habitDates = (completionsByHabit[habit.id] ?: emptyList()).map { it.date }.toSet()
            habit.id to (0 until CANVAS_TOTAL_DAYS).map { idx ->
                val tileDate = cycleStartDate.plusDays(idx.toLong())
                val tileIso = DateUtils.formatDateIso(tileDate)
                val isFuture = tileDate.isAfter(today)
                val done = !isFuture && tileIso in habitDates
                MosaikTileState(
                    dayNumber = idx + 1,
                    dateIso = tileIso,
                    completedCount = if (done) 1 else 0,
                    intensity = if (done) 1f else 0f,
                    isToday = tileDate == today,
                    isFuture = isFuture,
                    toneSlot = MOSAIC_ART_PATTERN[idx % MOSAIC_ART_PATTERN.size]
                )
            }
        }

        // 3. Today's remaining habits to reveal today's tile
        val todayCompletedHabitIds = (completionsByDate[todayIso] ?: emptyList()).map { it.habitId }.toSet()
        val activeHabitIds = activeHabits.map { it.id }.toSet()
        val doneActiveToday = todayCompletedHabitIds.count { it in activeHabitIds }
        val remainingToday = (activeHabits.size - doneActiveToday).coerceAtLeast(0)

        // 4. Rolling 14-day Momentum Score (0..100) + trend vs previous 14 days
        val recent14Rates = (13 downTo 0).map { offset ->
            val dIso = DateUtils.formatDateIso(today.minusDays(offset.toLong()))
            val count = completionsByDate[dIso]?.size ?: 0
            if (activeHabits.isEmpty()) 0f else (count.toFloat() / activeCount.toFloat()).coerceIn(0f, 1f)
        }
        val prev14Rates = (27 downTo 14).map { offset ->
            val dIso = DateUtils.formatDateIso(today.minusDays(offset.toLong()))
            val count = completionsByDate[dIso]?.size ?: 0
            if (activeHabits.isEmpty()) 0f else (count.toFloat() / activeCount.toFloat()).coerceIn(0f, 1f)
        }

        // Gentle forgiveness curve: weight recent 7 days 65%, prior 7 days 35%
        val recent7Avg = recent14Rates.takeLast(7).average().toFloat()
        val prior7Avg = recent14Rates.take(7).average().toFloat()
        val blendedScore = if (activeHabits.isEmpty()) {
            0
        } else {
            val raw = ((recent7Avg * 0.65f + prior7Avg * 0.35f) * 100f).toInt()
            // Bonus soft floor when user has already completed something today or yesterday
            if (raw == 0 && validCompletions.isNotEmpty()) 12 else raw.coerceIn(0, 100)
        }

        val prevAvgScore = (prev14Rates.average().toFloat() * 100f).toInt()
        val deltaPercent = if (prevAvgScore == 0) blendedScore else (blendedScore - prevAvgScore)

        val momentumBars = recent14Rates.map { rate ->
            if (rate <= 0f) 0.16f else (0.24f + rate * 0.76f).coerceIn(0.16f, 1f)
        }

        // 6. Current Month calendar cells + Current Year 12-month progress (shared across All Habits & per-habit)
        val currentYm = YearMonth.from(today)
        val monthLabel = "${currentYm.month.getDisplayName(TextStyle.FULL, Locale.US)} ${currentYm.year}"
        val monthStartOffset = currentYm.atDay(1).dayOfWeek.value - 1 // 0 = Mon .. 6 = Sun
        val allDatesCompletedMap = completionsByDate.mapValues { it.value.size }
        val monthCells = buildMonthCells(
            ym = currentYm,
            scopeDenominator = activeCount,
            today = today,
            completedCountByDate = allDatesCompletedMap
        )
        val yearLabel = today.year.toString()
        val yearMonths = buildYearMonths(
            year = today.year,
            today = today,
            completedCountByDate = allDatesCompletedMap
        )

        val habitMonthCellsMap = habits.associate { habit ->
            val byDate = (completionsByHabit[habit.id] ?: emptyList()).groupBy { it.date }.mapValues { it.value.size }
            habit.id to buildMonthCells(
                ym = currentYm,
                scopeDenominator = 1,
                today = today,
                completedCountByDate = byDate
            )
        }
        val habitYearMonthsMap = habits.associate { habit ->
            val byDate = (completionsByHabit[habit.id] ?: emptyList()).groupBy { it.date }.mapValues { it.value.size }
            habit.id to buildYearMonths(
                year = today.year,
                today = today,
                completedCountByDate = byDate
            )
        }

        // 7. 21-Day Consistency Badge Rewards (unlocks after every 21 consistent active days)
        val consistentDatesSorted = validCompletions
            .filter { activeHabitIds.isEmpty() || it.habitId in activeHabitIds }
            .map { it.date }
            .distinct()
            .sorted()
        val consistentDaysTotal = consistentDatesSorted.size
        val cycleMod = consistentDaysTotal % 21
        val daysToNextBadge = 21 - cycleMod
        val badgeRewards = buildBadgeRewards(consistentDatesSorted)

        return MosaikDashboardState(
            momentumScore = blendedScore,
            momentumDeltaPercent = deltaPercent,
            momentumBars = momentumBars,
            dayOf66 = dayOf66,
            remainingToRevealToday = remainingToday,
            canvasTiles = canvasTiles,
            habitHistory28Map = habitHistory28Map,
            habitCanvas66Map = habitCanvas66Map,
            currentMonthLabel = monthLabel,
            monthStartOffset = monthStartOffset,
            monthCells = monthCells,
            habitMonthCellsMap = habitMonthCellsMap,
            yearLabel = yearLabel,
            yearMonths = yearMonths,
            habitYearMonthsMap = habitYearMonthsMap,
            consistentDaysTotal = consistentDaysTotal,
            daysIntoCurrent21Cycle = cycleMod,
            daysToNextBadge = daysToNextBadge,
            badgeRewards = badgeRewards
        )
    }

    private fun buildBadgeRewards(consistentDatesSorted: List<String>): List<ConsistencyBadgeReward> {
        val total = consistentDatesSorted.size
        val baseTiers = listOf(
            Triple(21, "Spark" to "First 21-day loop", "flame"),
            Triple(42, "Groove" to "42 consistent days", "bolt"),
            Triple(63, "Rhythm" to "63 days of cadence", "spa"),
            Triple(84, "Anchor" to "84 grounded days", "shield"),
            Triple(105, "Beacon" to "105 days strong", "sun"),
            Triple(126, "Zenith" to "126 days mastery", "target")
        )
        val highestMilestoneNeeded = ((total / 21) + 1) * 21
        val dynamicTiers = if (highestMilestoneNeeded > 126) {
            val extra = (147..highestMilestoneNeeded step 21).map { days ->
                val cycleNum = days / 21
                Triple(days, "Tier $cycleNum" to "$days consistent days", "flame")
            }
            baseTiers + extra
        } else {
            baseTiers
        }

        return dynamicTiers.map { (milestoneDays, labelPair, iconKey) ->
            val unlocked = total >= milestoneDays
            ConsistencyBadgeReward(
                milestoneDays = milestoneDays,
                title = labelPair.first,
                subtitle = labelPair.second,
                iconKey = iconKey,
                unlocked = unlocked,
                unlockedDateIso = if (unlocked) consistentDatesSorted.getOrNull(milestoneDays - 1) else null
            )
        }
    }

    private fun buildMonthCells(
        ym: YearMonth,
        scopeDenominator: Int,
        today: LocalDate,
        completedCountByDate: Map<String, Int>
    ): List<MonthCalendarCell> {
        val denom = scopeDenominator.coerceAtLeast(1)
        return (1..ym.lengthOfMonth()).map { day ->
            val date = ym.atDay(day)
            val iso = DateUtils.formatDateIso(date)
            val isFuture = date.isAfter(today)
            val done = if (isFuture) 0 else (completedCountByDate[iso] ?: 0)
            val intensity = if (isFuture || done == 0) 0f else (done.toFloat() / denom.toFloat()).coerceIn(0.25f, 1f)
            MonthCalendarCell(
                dayOfMonth = day,
                dateIso = iso,
                completedCount = done,
                scheduledCount = denom,
                intensity = intensity,
                isToday = date == today,
                isFuture = isFuture
            )
        }
    }

    private fun buildYearMonths(
        year: Int,
        today: LocalDate,
        completedCountByDate: Map<String, Int>
    ): List<YearMonthSummary> {
        val currentMonthNum = if (today.year == year) today.monthValue else 12
        return (1..12).map { monthNum ->
            val ym = YearMonth.of(year, monthNum)
            val isFutureMonth = today.year == year && monthNum > currentMonthNum
            val isCurrentMonth = today.year == year && monthNum == currentMonthNum
            val elapsed = when {
                isFutureMonth -> 0
                isCurrentMonth -> today.dayOfMonth
                else -> ym.lengthOfMonth()
            }
            var activeDays = 0
            var totalCompletions = 0
            if (elapsed > 0) {
                for (day in 1..elapsed) {
                    val iso = DateUtils.formatDateIso(ym.atDay(day))
                    val c = completedCountByDate[iso] ?: 0
                    if (c > 0) {
                        activeDays++
                        totalCompletions += c
                    }
                }
            }
            YearMonthSummary(
                monthNumber = monthNum,
                shortName = ym.month.getDisplayName(TextStyle.SHORT, Locale.US),
                activeDays = activeDays,
                totalCompletions = totalCompletions,
                elapsedDaysInMonth = elapsed,
                isCurrentMonth = isCurrentMonth,
                isFutureMonth = isFutureMonth
            )
        }
    }
}
