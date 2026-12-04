package com.forma.app.ui.stats

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NorthEast
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaCard
import com.forma.app.core.designsystem.component.MiniHabitGlassGrid
import com.forma.app.core.designsystem.component.MomentumEqualizerCard
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.ConsistencyBadgeReward
import com.forma.app.domain.model.DayCompletionRate
import com.forma.app.domain.model.HabitStreakInfo
import com.forma.app.domain.model.MonthCalendarCell
import com.forma.app.domain.model.OverallHabitStats
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.model.YearMonthSummary
import com.forma.app.domain.repository.FocusItemSummary
import com.forma.app.ui.settings.components.ProPaywallBottomSheet
import com.forma.app.ui.stats.components.CommitmentDetailSheet
import com.forma.app.ui.stats.components.HabitMomentumDetailSheet
import com.forma.app.ui.stats.components.RhythmDayDetailSheet
import java.util.Locale

enum class FocusTimeTab(val label: String) {
    WEEK("This Week"),
    MONTH("This Month"),
    ALL_TIME("All Time")
}

private enum class RhythmHorizonTab(val label: String) {
    MONTH("Month"),
    YEAR("Year")
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(
    onNavigateBack: (() -> Unit)? = null,
    viewModel: StatsViewModel = hiltViewModel()
) {
    val colors = FormaTheme.colors
    val stats by viewModel.stats.collectAsState()
    val focusStats by viewModel.focusStats.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val weeklyFocusDays by viewModel.weeklyFocusDays.collectAsState()
    val weekOffset by viewModel.weekOffset.collectAsState()
    val selectedFocusDay by viewModel.selectedFocusDay.collectAsState()
    val selectedMatrixDay by viewModel.selectedMatrixDay.collectAsState()
    val selectedCommitment by viewModel.selectedCommitment.collectAsState()
    val selectedHabitStreak by viewModel.selectedHabitStreak.collectAsState()
    val mindfulInsights by viewModel.mindfulInsights.collectAsState()
    val yearlyCompletions by viewModel.yearlyCompletions.collectAsState()
    val mosaikState by viewModel.mosaikState.collectAsState()
    val correlations by viewModel.correlations.collectAsState()
    val weeklyRetro by viewModel.weeklyRetro.collectAsState()
    val breakHabits by viewModel.breakHabits.collectAsState()

    var selectedTimeTab by remember { mutableStateOf(FocusTimeTab.WEEK) }
    var showPaywall by remember { mutableStateOf(false) }

    val currentStats = stats ?: OverallHabitStats(
        totalActiveHabits = 0,
        overallCompletionRate = 0,
        bestCurrentStreak = 0,
        bestAllTimeStreak = 0,
        heatmapDays = emptyList(),
        perHabitStats = emptyList(),
        monthName = java.time.LocalDate.now().month.name.lowercase().replaceFirstChar { it.uppercase() },
        daysInMonth = java.time.LocalDate.now().lengthOfMonth(),
        monthHeatmapDays = emptyList(),
        firstDayOfWeekOffset = 0
    )
    val completionRate = currentStats.overallCompletionRate
    val flowProgress = (completionRate.toFloat() / 100f).coerceIn(0f, 1f)

    // Animated draw-on progress (400-600ms)
    var animationStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        animationStarted = true
    }

    val animatedFlowProgress by animateFloatAsState(
        targetValue = if (animationStarted) flowProgress else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "hero_progress"
    )

    // Plain-language insight calculation
    val plainLanguageInsight = when {
        currentStats.totalActiveHabits == 0 && currentStats.totalNegativeHabits == 0 ->
            "Insights appear after a few days of mindful tracking."
        mindfulInsights?.insightsList?.firstOrNull() != null ->
            mindfulInsights?.insightsList?.first()?.description ?: "Steady momentum on your rituals."
        completionRate >= 80 ->
            "Your rhythm is exceptionally steady. You are consistently making space for what matters."
        completionRate >= 50 ->
            "Good momentum. You are showing up for your daily intentions."
        currentStats.totalCompletedCount > 0 ->
            "Every mindful repetition counts. Steady small steps anchor long-term calm."
        else ->
            "Insights appear after a few days of mindful tracking."
    }

    Scaffold(
        containerColor = colors.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ── Clean Header ─────────────────────────────────────────────
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 24.dp, top = 8.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (onNavigateBack != null) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant.copy(alpha = 0.85f))
                                .formaPressEffect(targetScale = 0.90f) {
                                    onNavigateBack()
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "RHYTHM & CONSISTENCY",
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.readableAccent,
                            letterSpacing = 1.4.sp,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Stats",
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 30.sp,
                            letterSpacing = (-0.9).sp
                        )
                    }
                }
            }

            // ── 1. Merged Month & Year Rhythm + Habit Consistency ────────────
            item {
                var horizonTab by remember { mutableStateOf(RhythmHorizonTab.MONTH) }
                var selectedMosaicHabitId by remember { mutableStateOf<String?>(null) }
                val activeHabitFilter = remember(selectedMosaicHabitId, currentStats.perHabitStats) {
                    currentStats.perHabitStats.firstOrNull { it.habitId == selectedMosaicHabitId }
                }
                val displayedMonthCells = remember(selectedMosaicHabitId, mosaikState) {
                    selectedMosaicHabitId?.let { id -> mosaikState.habitMonthCellsMap[id] }
                        ?: mosaikState.monthCells
                }
                val displayedYearMonths = remember(selectedMosaicHabitId, mosaikState) {
                    selectedMosaicHabitId?.let { id -> mosaikState.habitYearMonthsMap[id] }
                        ?: mosaikState.yearMonths
                }

                val activeMonthDays = displayedMonthCells.count { it.intensity > 0f }
                val elapsedMonthDays = displayedMonthCells.count { !it.isFuture }.coerceAtLeast(1)
                val yearActiveDaysTotal = displayedYearMonths.sumOf { it.activeDays }
                val yearElapsedDaysTotal = displayedYearMonths.sumOf { it.elapsedDaysInMonth }.coerceAtLeast(1)

                val cardHeadline = when (horizonTab) {
                    RhythmHorizonTab.MONTH -> activeHabitFilter?.habitName ?: mosaikState.currentMonthLabel.ifBlank { currentStats.monthName }
                    RhythmHorizonTab.YEAR -> activeHabitFilter?.habitName ?: "${mosaikState.yearLabel} Progress"
                }
                val pillCounterText = when (horizonTab) {
                    RhythmHorizonTab.MONTH -> "$activeMonthDays/$elapsedMonthDays days"
                    RhythmHorizonTab.YEAR -> "$yearActiveDaysTotal/${yearElapsedDaysTotal}d"
                }

                FormaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        // Unified Card Header
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "RHYTHM & CONSISTENCY",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textTertiary,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 10.sp
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = cardHeadline,
                                    style = FormaTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textPrimary,
                                    fontSize = 20.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(colors.accentSoft)
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = pillCounterText,
                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.readableAccent,
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 2-Way Horizon Switcher: Month · Year
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(colors.surfaceVariant.copy(alpha = 0.65f))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            RhythmHorizonTab.entries.forEach { tab ->
                                val isSel = horizonTab == tab
                                val tabBg by animateColorAsState(
                                    targetValue = if (isSel) colors.surface else Color.Transparent,
                                    label = "horizon_bg_${tab.name}"
                                )
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(tabBg)
                                        .formaPressEffect(targetScale = 0.96f) { horizonTab = tab }
                                        .padding(vertical = 7.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab.label,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSel) colors.textPrimary else colors.textSecondary,
                                        fontSize = 11.5.sp
                                    )
                                }
                            }
                        }

                        // Habit Filter Chips (Syncs BOTH 66d / Month / Year & Consistency list)
                        if (currentStats.perHabitStats.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                val allSelected = selectedMosaicHabitId == null
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (allSelected) colors.accent else colors.surfaceVariant.copy(alpha = 0.7f))
                                        .formaPressEffect(targetScale = 0.94f) { selectedMosaicHabitId = null }
                                        .padding(horizontal = 11.dp, vertical = 5.dp)
                                ) {
                                    Text(
                                        text = "All Habits",
                                        fontWeight = FontWeight.Bold,
                                        color = if (allSelected) colors.onAccent else colors.textSecondary,
                                        fontSize = 11.sp
                                    )
                                }

                                currentStats.perHabitStats.take(6).forEach { habitStreak ->
                                    val isChosen = selectedMosaicHabitId == habitStreak.habitId
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (isChosen) colors.accent else colors.surfaceVariant.copy(alpha = 0.7f))
                                            .formaPressEffect(targetScale = 0.94f) {
                                                selectedMosaicHabitId = if (isChosen) null else habitStreak.habitId
                                            }
                                            .padding(horizontal = 11.dp, vertical = 5.dp)
                                    ) {
                                        Text(
                                            text = habitStreak.habitName,
                                            modifier = Modifier.widthIn(max = 128.dp),
                                            fontWeight = if (isChosen) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isChosen) colors.onAccent else colors.textSecondary,
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Dynamic Progress View Container (Month | Year)
                        when (horizonTab) {
                            RhythmHorizonTab.MONTH -> {
                                MonthProgressGrid(
                                    monthLabel = mosaikState.currentMonthLabel.ifBlank { currentStats.monthName },
                                    startOffset = mosaikState.monthStartOffset,
                                    cells = displayedMonthCells,
                                    onCellClick = { dateIso -> viewModel.inspectMatrixDay(dateIso) }
                                )
                            }

                            RhythmHorizonTab.YEAR -> {
                                YearProgressBars(
                                    yearLabel = mosaikState.yearLabel,
                                    months = displayedYearMonths
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val footerHint = when (horizonTab) {
                                RhythmHorizonTab.MONTH -> "Tap a day to inspect · $activeMonthDays active this month"
                                RhythmHorizonTab.YEAR -> "$yearActiveDaysTotal active days across ${mosaikState.yearLabel}"
                            }
                            val footerRate = when (horizonTab) {
                                RhythmHorizonTab.MONTH -> "${((activeMonthDays.toFloat() / elapsedMonthDays.toFloat()) * 100f).toInt().coerceIn(0, 100)}% month"
                                RhythmHorizonTab.YEAR -> "${((yearActiveDaysTotal.toFloat() / yearElapsedDaysTotal.toFloat()) * 100f).toInt().coerceIn(0, 100)}% year"
                            }
                            Text(
                                text = footerHint,
                                color = colors.textTertiary,
                                fontSize = 11.sp
                            )
                            Text(
                                text = footerRate,
                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.readableAccent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }

                        // Integrated Per-Habit Consistency Breakdown inside the same card
                        Spacer(modifier = Modifier.height(14.dp))
                        HorizontalDivider(thickness = 0.6.dp, color = colors.border.copy(alpha = 0.55f))
                        Spacer(modifier = Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PER-HABIT CONSISTENCY · 28D",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.textTertiary,
                                letterSpacing = 1.1.sp,
                                fontSize = 10.sp
                            )
                            Text(
                                text = "${currentStats.perHabitStats.size} Active",
                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                color = colors.textTertiary,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        val topHabits = currentStats.perHabitStats.take(6)
                        if (topHabits.isEmpty()) {
                            Text(
                                text = "Complete a habit to see its 28-day, monthly, and yearly breakdown.",
                                style = FormaTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                topHabits.forEachIndexed { idx, habitStreak ->
                                    val history28 = mosaikState.habitHistory28Map[habitStreak.habitId] ?: emptyList()
                                    val isPinnedOnMosaic = selectedMosaicHabitId == habitStreak.habitId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(if (isPinnedOnMosaic) colors.accentSoft.copy(alpha = 0.45f) else Color.Transparent)
                                            .formaPressEffect(targetScale = 0.985f) {
                                                viewModel.openHabitStreakDetail(habitStreak)
                                            }
                                            .padding(horizontal = 6.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(11.dp))
                                                .background(colors.accentSoft),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            FormaIcon(
                                                iconKey = habitStreak.habitIcon,
                                                contentDescription = habitStreak.habitName,
                                                tint = colors.readableAccent,
                                                modifier = Modifier.size(17.dp)
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = habitStreak.habitName,
                                                    style = FormaTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = colors.textPrimary,
                                                    fontSize = 14.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "${habitStreak.currentStreak}d · ${habitStreak.completionRatePercentage}%",
                                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.readableAccent,
                                                    fontSize = 11.sp
                                                )
                                            }

                                            if (history28.isNotEmpty()) {
                                                Spacer(modifier = Modifier.height(6.dp))
                                                MiniHabitGlassGrid(
                                                    history28 = history28,
                                                    accentColor = colors.accent,
                                                    columns = 14,
                                                    cellSize = 7.dp,
                                                    gap = 2.5.dp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(if (isPinnedOnMosaic) colors.accent else colors.surfaceVariant)
                                                .formaPressEffect(targetScale = 0.90f) {
                                                    selectedMosaicHabitId = if (isPinnedOnMosaic) null else habitStreak.habitId
                                                }
                                                .padding(horizontal = 9.dp, vertical = 5.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = if (isPinnedOnMosaic) "Shown" else "Focus",
                                                fontWeight = FontWeight.Bold,
                                                color = if (isPinnedOnMosaic) colors.onAccent else colors.textSecondary,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }

                                    if (idx < topHabits.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(start = 52.dp),
                                            thickness = 0.55.dp,
                                            color = colors.border.copy(alpha = 0.45f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── 2. 21-Day Consistency Badge Rewards ──────────────────────
            item {
                ConsistencyRewardsCard(
                    consistentDaysTotal = mosaikState.consistentDaysTotal,
                    daysIntoCycle = mosaikState.daysIntoCurrent21Cycle,
                    daysToNextBadge = mosaikState.daysToNextBadge,
                    badges = mosaikState.badgeRewards
                )
            }

            // ── 3. Momentum Equalizer + 3 Compact Summary Pills ───────────
            item {
                val weekFocusMinutes = focusStats?.thisWeekMinutes ?: 0
                val focusHoursLabel = String.format(Locale.US, "%.1f", weekFocusMinutes / 60.0)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    // Momentum Equalizer Card
                    MomentumEqualizerCard(
                        score = mosaikState.momentumScore,
                        deltaPercent = mosaikState.momentumDeltaPercent,
                        bars = mosaikState.momentumBars
                    )

                    // 3 Compact Summary Pills: Best Streak · Focus Time · Active Days
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(
                            Triple("STREAK", "${currentStats.bestCurrentStreak}d", "${currentStats.totalActiveHabits} habits"),
                            Triple("FOCUS", "${focusHoursLabel}h", "this week"),
                            Triple("CONSISTENT", "${mosaikState.consistentDaysTotal}d", "total active")
                        ).forEach { (label, value, sub) ->
                            FormaCard(modifier = Modifier.weight(1f)) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = label,
                                        color = colors.textTertiary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.5.sp,
                                        letterSpacing = 1.0.sp
                                    )
                                    Text(
                                        text = value,
                                        style = FormaTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = colors.textPrimary,
                                        fontSize = 21.sp
                                    )
                                    Text(
                                        text = sub,
                                        color = colors.textSecondary,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 5. Clean-Streak Summary for Break Habits (when active) ─────
            if (currentStats.totalNegativeHabits > 0) {
                item {
                    FormaCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(colors.accentMuted.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = colors.accentMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = "CLEAN STREAKS",
                                            style = FormaTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accentMuted,
                                            letterSpacing = 1.2.sp,
                                            fontSize = 10.5.sp
                                        )
                                        Text(
                                            text = "Breaking Unwanted Habits",
                                            style = FormaTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textPrimary,
                                            fontSize = 15.sp
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.accentMuted.copy(alpha = 0.14f))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${currentStats.totalNegativeHabits} Active",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accentMuted,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surfaceVariant.copy(alpha = 0.5f))
                                        .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "BEST CLEAN RUN",
                                            style = FormaTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textTertiary,
                                            fontSize = 9.sp,
                                            letterSpacing = 0.6.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = "${currentStats.bestCleanStreak}",
                                                style = FormaTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary,
                                                fontSize = 24.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "days",
                                                style = FormaTheme.typography.bodySmall,
                                                color = colors.accentMuted,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                modifier = Modifier.padding(bottom = 2.dp)
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(colors.surfaceVariant.copy(alpha = 0.5f))
                                        .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                        .padding(12.dp)
                                ) {
                                    Column {
                                        Text(
                                            text = "URGES SURFED",
                                            style = FormaTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = colors.textTertiary,
                                            fontSize = 9.sp,
                                            letterSpacing = 0.6.sp
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Row(verticalAlignment = Alignment.Bottom) {
                                            Text(
                                                text = "${currentStats.totalUrgesDeflected}",
                                                style = FormaTheme.typography.headlineMedium.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textPrimary,
                                                fontSize = 24.sp
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "deflected",
                                                style = FormaTheme.typography.bodySmall,
                                                color = colors.accent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.5.sp,
                                                modifier = Modifier.padding(bottom = 2.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

        }
    }

    if (showPaywall) {
        ProPaywallBottomSheet(onDismiss = { showPaywall = false })
    }

    // Modal Bottom Sheets for interactive detail inspection
    selectedMatrixDay?.let { dayInfo ->
        RhythmDayDetailSheet(
            dayInfo = dayInfo,
            onDismiss = { viewModel.closeMatrixDayDetail() }
        )
    }

    selectedCommitment?.let { commitment ->
        CommitmentDetailSheet(
            item = commitment,
            onDismiss = { viewModel.closeCommitmentDetail() },
            onStartFocusSession = { /* Timer action */ }
        )
    }

    selectedHabitStreak?.let { habitStreak ->
        HabitMomentumDetailSheet(
            streakInfo = habitStreak,
            onDismiss = { viewModel.closeHabitStreakDetail() }
        )
    }
}

@Composable
private fun ConsistencyRewardsCard(
    consistentDaysTotal: Int,
    daysIntoCycle: Int,
    daysToNextBadge: Int,
    badges: List<ConsistencyBadgeReward>
) {
    val colors = FormaTheme.colors
    val unlockedCount = badges.count { it.unlocked }
    val cycleProgress = (daysIntoCycle.toFloat() / 21f).coerceIn(0f, 1f)

    FormaCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CONSISTENCY REWARDS",
                        style = FormaTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textTertiary,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Every 21 Days",
                        style = FormaTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 17.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "$unlockedCount/${badges.size} Unlocked",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = colors.readableAccent,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 21-Day Cycle Unlock Progress Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.5f))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (consistentDaysTotal > 0 && daysIntoCycle == 0) {
                            "Badge unlocked! Next tier started"
                        } else {
                            "$daysToNextBadge days to next badge"
                        },
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "$daysIntoCycle/21d",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = colors.readableAccent,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(colors.border.copy(alpha = 0.55f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(cycleProgress.coerceAtLeast(if (consistentDaysTotal > 0) 0.05f else 0f))
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(colors.accent)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Symmetrical 3-Column Badge Grid
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                badges.take(6).chunked(3).forEach { rowBadges ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowBadges.forEach { badge ->
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (badge.unlocked) colors.accentSoft
                                        else colors.surfaceVariant.copy(alpha = 0.42f)
                                    )
                                    .border(
                                        if (badge.unlocked) 1.dp else 0.75.dp,
                                        if (badge.unlocked) colors.accent else colors.border.copy(alpha = 0.4f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (badge.unlocked) colors.accent
                                            else colors.surface
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (badge.unlocked) Icons.Rounded.VerifiedUser else Icons.Rounded.Lock,
                                        contentDescription = badge.title,
                                        tint = if (badge.unlocked) colors.onAccent else colors.textTertiary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = badge.title,
                                    fontWeight = FontWeight.Bold,
                                    color = if (badge.unlocked) colors.textPrimary else colors.textSecondary,
                                    fontSize = 11.5.sp,
                                    maxLines = 1
                                )
                                Text(
                                    text = "Day ${badge.milestoneDays}",
                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    color = if (badge.unlocked) colors.readableAccent else colors.textTertiary,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 9.5.sp
                                )
                            }
                        }
                        repeat(3 - rowBadges.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MonthProgressGrid(
    monthLabel: String,
    startOffset: Int,
    cells: List<MonthCalendarCell>,
    onCellClick: (String) -> Unit
) {
    val colors = FormaTheme.colors
    val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
    val totalSlots = startOffset + cells.size
    val rowCount = (totalSlots + 6) / 7

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.5f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = monthLabel,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 13.sp
            )
            Text(
                text = "${cells.count { it.intensity > 0f }} days logged",
                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.readableAccent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            weekdays.forEach { dayLetter ->
                Text(
                    text = dayLetter,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = colors.textTertiary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp
                )
            }
        }

        for (r in 0 until rowCount) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (c in 0 until 7) {
                    val idx = r * 7 + c - startOffset
                    val cell = cells.getOrNull(idx)
                    if (cell == null) {
                        Spacer(modifier = Modifier.weight(1f).height(34.dp))
                    } else {
                        val bgColor = when {
                            cell.isFuture -> colors.surface.copy(alpha = 0.45f)
                            cell.intensity > 0f -> colors.accent.copy(alpha = (0.3f + cell.intensity * 0.7f).coerceIn(0.3f, 1f))
                            else -> colors.surface
                        }
                        val numColor = when {
                            cell.isFuture -> colors.textTertiary.copy(alpha = 0.5f)
                            cell.intensity >= 0.7f -> colors.onAccent
                            cell.intensity > 0f -> colors.textPrimary
                            else -> colors.textSecondary
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(bgColor)
                                .then(
                                    if (cell.isToday) {
                                        Modifier.border(1.5.dp, colors.readableAccent, RoundedCornerShape(10.dp))
                                    } else {
                                        Modifier.border(0.6.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    }
                                )
                                .formaPressEffect(targetScale = 0.92f) {
                                    if (!cell.isFuture) onCellClick(cell.dateIso)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${cell.dayOfMonth}",
                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                fontWeight = if (cell.isToday || cell.intensity > 0f) FontWeight.Bold else FontWeight.Medium,
                                color = numColor,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearProgressBars(
    yearLabel: String,
    months: List<YearMonthSummary>
) {
    val colors = FormaTheme.colors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(colors.surfaceVariant.copy(alpha = 0.5f))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (yearLabel.isNotBlank()) "$yearLabel Overview" else "Annual Overview",
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 13.sp
            )
            Text(
                text = "${months.sumOf { it.totalCompletions }} check-ins",
                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.readableAccent,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(118.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            months.forEach { m ->
                val fillFraction = when {
                    m.isFutureMonth || m.elapsedDaysInMonth <= 0 -> 0.08f
                    m.activeDays == 0 -> 0.12f
                    else -> (m.activeDays.toFloat() / m.elapsedDaysInMonth.toFloat()).coerceIn(0.18f, 1f)
                }
                val barColor = when {
                    m.isFutureMonth -> colors.border.copy(alpha = 0.3f)
                    m.isCurrentMonth && m.activeDays > 0 -> colors.accent
                    m.activeDays > 0 -> colors.accent.copy(alpha = 0.7f)
                    else -> colors.border.copy(alpha = 0.5f)
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom
                ) {
                    if (m.activeDays > 0) {
                        Text(
                            text = "${m.activeDays}",
                            style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = colors.readableAccent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.5.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.78f)
                                .fillMaxHeight(fillFraction)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor)
                                .then(
                                    if (m.isCurrentMonth) {
                                        Modifier.border(1.dp, colors.readableAccent, RoundedCornerShape(6.dp))
                                    } else {
                                        Modifier
                                    }
                                )
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = m.shortName.take(1),
                        fontWeight = if (m.isCurrentMonth) FontWeight.Bold else FontWeight.Medium,
                        color = if (m.isCurrentMonth) colors.readableAccent else colors.textTertiary,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}
