package com.forma.app.domain.model

import com.forma.app.core.util.DateUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class MosaikMetricsTest {

    @Test
    fun `empty habits yields zero momentum and 66 tiles starting day 1`() {
        val today = LocalDate.of(2026, 12, 3)
        val result = MosaikMetricsCalculator.compute(
            habits = emptyList(),
            completions = emptyList(),
            today = today
        )

        assertEquals(0, result.momentumScore)
        assertEquals(1, result.dayOf66)
        assertEquals(0, result.remainingToRevealToday)
        assertEquals(66, result.canvasTiles.size)
        assertEquals(14, result.momentumBars.size)
    }

    @Test
    fun `active habits and completions populate 28-day history, remaining count, and canvas tiles`() {
        val today = LocalDate.of(2026, 12, 3)
        val day1Date = today.minusDays(2)
        val createdMillis = day1Date.atStartOfDay(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        val h1 = Habit(id = "h1", name = "Drink water", createdAt = createdMillis)
        val h2 = Habit(id = "h2", name = "Read", createdAt = createdMillis)

        val day1 = DateUtils.formatDateIso(today.minusDays(2))
        val day2 = DateUtils.formatDateIso(today.minusDays(1))
        val day3 = DateUtils.formatDateIso(today)

        val completions = listOf(
            HabitCompletion(habitId = "h1", date = day1),
            HabitCompletion(habitId = "h2", date = day1),
            HabitCompletion(habitId = "h1", date = day2),
            HabitCompletion(habitId = "h1", date = day3)
        )

        val result = MosaikMetricsCalculator.compute(
            habits = listOf(h1, h2),
            completions = completions,
            today = today
        )

        assertEquals(1, result.remainingToRevealToday)
        assertTrue(result.momentumScore > 0)
        assertEquals(3, result.dayOf66)
        assertEquals(66, result.canvasTiles.size)
        assertTrue(result.canvasTiles[0].intensity > 0f)
        assertTrue(result.canvasTiles[2].isToday)
        assertTrue(result.canvasTiles[2].intensity > 0f)

        val h1Hist = result.habitHistory28Map["h1"]!!
        val h2Hist = result.habitHistory28Map["h2"]!!
        assertEquals(28, h1Hist.size)
        assertTrue(h1Hist[27]) // today completed for h1
        assertFalse(h2Hist[27]) // today not yet completed for h2

        val h1Canvas = result.habitCanvas66Map["h1"]!!
        val h2Canvas = result.habitCanvas66Map["h2"]!!
        assertEquals(66, h1Canvas.size)
        assertEquals(66, h2Canvas.size)
        assertEquals(1f, h1Canvas[2].intensity)
        assertEquals(0f, h2Canvas[2].intensity)

        // Month & Year summaries (both aggregate and per-habit scoped)
        assertEquals("December 2026", result.currentMonthLabel)
        assertEquals(31, result.monthCells.size)
        assertTrue(result.monthCells[2].isToday)
        assertTrue(result.monthCells[3].isFuture)
        assertEquals(2, result.monthCells[0].completedCount)
        assertEquals(1f, result.habitMonthCellsMap["h1"]!![2].intensity)
        assertEquals(0f, result.habitMonthCellsMap["h2"]!![2].intensity)

        assertEquals("2026", result.yearLabel)
        assertEquals(12, result.yearMonths.size)
        val decSummary = result.yearMonths[11]
        assertTrue(decSummary.isCurrentMonth)
        assertEquals(3, decSummary.activeDays)
        assertEquals(4, decSummary.totalCompletions)
        assertEquals(3, result.habitYearMonthsMap["h1"]!![11].activeDays)
        assertEquals(1, result.habitYearMonthsMap["h2"]!![11].activeDays)
    }

    @Test
    fun `consistency badge reward unlocks every 21 consistent days`() {
        val today = LocalDate.of(2026, 12, 3)
        val habit = Habit(id = "h1", name = "Meditate")

        // 20 consistent days -> 0 badges unlocked, 1 day left
        val completions20 = (0 until 20).map { offset ->
            HabitCompletion(habitId = "h1", date = DateUtils.formatDateIso(today.minusDays(offset.toLong())))
        }
        val state20 = MosaikMetricsCalculator.compute(listOf(habit), completions20, today)
        assertEquals(20, state20.consistentDaysTotal)
        assertEquals(20, state20.daysIntoCurrent21Cycle)
        assertEquals(1, state20.daysToNextBadge)
        assertTrue(state20.badgeRewards.none { it.unlocked })

        // 42 consistent days -> 21-day & 42-day badges unlocked, 21 days to 63-day badge
        val completions42 = (0 until 42).map { offset ->
            HabitCompletion(habitId = "h1", date = DateUtils.formatDateIso(today.minusDays(offset.toLong())))
        }
        val state42 = MosaikMetricsCalculator.compute(listOf(habit), completions42, today)
        assertEquals(42, state42.consistentDaysTotal)
        assertEquals(0, state42.daysIntoCurrent21Cycle)
        assertEquals(21, state42.daysToNextBadge)
        assertTrue(state42.badgeRewards.first { it.milestoneDays == 21 }.unlocked)
        assertTrue(state42.badgeRewards.first { it.milestoneDays == 42 }.unlocked)
        assertFalse(state42.badgeRewards.first { it.milestoneDays == 63 }.unlocked)
    }
}
