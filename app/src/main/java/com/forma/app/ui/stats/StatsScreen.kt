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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaCard
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.DayCompletionRate
import com.forma.app.domain.model.HabitStreakInfo
import com.forma.app.domain.model.OverallHabitStats
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.repository.FocusItemSummary
import com.forma.app.ui.settings.components.ProPaywallBottomSheet
import com.forma.app.ui.stats.components.CommitmentDetailSheet
import com.forma.app.ui.stats.components.HabitMomentumDetailSheet
import com.forma.app.ui.stats.components.RhythmDayDetailSheet
import com.forma.app.ui.stats.components.YearlyParchmentHeatmap
import java.util.Locale

enum class FocusTimeTab(val label: String) {
    WEEK("This Week"),
    MONTH("This Month"),
    ALL_TIME("All Time")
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
                            text = "ANALYTICS",
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.textTertiary,
                            letterSpacing = 1.5.sp,
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Rhythm & Focus",
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 28.sp,
                            letterSpacing = (-0.8).sp
                        )
                    }
                }
            }

            // ── 1. Hero Consistency Card ─────────────────────────────────
            item {
                FormaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Circular Zen Consistency Meter
                            Box(
                                modifier = Modifier.size(96.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Canvas(modifier = Modifier.size(96.dp)) {
                                    val strokeWidth = 8.dp.toPx()
                                    // Track
                                    drawArc(
                                        color = colors.accentSoft.copy(alpha = 0.65f),
                                        startAngle = 140f,
                                        sweepAngle = 260f,
                                        useCenter = false,
                                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                    )
                                    // Animated Active Arc
                                    val activeSweep = 260f * animatedFlowProgress
                                    if (activeSweep > 0f) {
                                        drawArc(
                                            color = colors.accent,
                                            startAngle = 140f,
                                            sweepAngle = activeSweep,
                                            useCenter = false,
                                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                                        )
                                    }
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "$completionRate%",
                                        style = FormaTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        fontSize = 22.sp
                                    )
                                    Text(
                                        text = "CONSISTENCY",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent,
                                        fontSize = 8.5.sp,
                                        letterSpacing = 0.8.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            // Key Momentum Numbers
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Daily Momentum", style = FormaTheme.typography.bodySmall, color = colors.textSecondary, fontSize = 12.5.sp)
                                    Text(
                                        text = "${currentStats.bestCurrentStreak} days",
                                        style = FormaTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        fontSize = 13.sp
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Active Rituals", style = FormaTheme.typography.bodySmall, color = colors.textSecondary, fontSize = 12.5.sp)
                                    Text(
                                        text = "${currentStats.totalActiveHabits}",
                                        style = FormaTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        fontSize = 13.sp
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(text = "Total Completed", style = FormaTheme.typography.bodySmall, color = colors.textSecondary, fontSize = 12.5.sp)
                                    Text(
                                        text = "${currentStats.totalCompletedCount}",
                                        style = FormaTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent,
                                        fontSize = 13.sp
                                    )
                                }

                                if (currentStats.totalNegativeHabits > 0) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "Clean Run", style = FormaTheme.typography.bodySmall, color = colors.textSecondary, fontSize = 12.5.sp)
                                        Text(
                                            text = "${currentStats.bestCleanStreak} days",
                                            style = FormaTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = FontWeight.Bold,
                                            color = colors.accentMuted,
                                            fontSize = 13.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Plain-Language Insight Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(colors.accentSoft.copy(alpha = 0.5f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = plainLanguageInsight,
                                style = FormaTheme.typography.bodySmall,
                                color = colors.textPrimary,
                                fontSize = 12.sp,
                                lineHeight = 16.5.sp
                            )
                        }
                    }
                }
            }

            // ── 2. Weekly Rhythm Card ────────────────────────────────────
            item {
                FormaCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        val totalMinutesForPeriod = when (selectedTimeTab) {
                            FocusTimeTab.WEEK -> focusStats?.thisWeekMinutes ?: 0
                            FocusTimeTab.MONTH -> focusStats?.thisMonthMinutes ?: 0
                            FocusTimeTab.ALL_TIME -> focusStats?.allTimeMinutes ?: 0
                        }
                        val decimalHours = String.format(Locale.US, "%.1f", totalMinutesForPeriod / 60.0)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column {
                                Text(
                                    text = "WEEKLY RHYTHM",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textTertiary,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 10.5.sp
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = decimalHours,
                                        style = FormaTheme.typography.headlineLarge.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        fontSize = 32.sp,
                                        letterSpacing = (-0.8).sp
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "HOURS FOCUS",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(bottom = 5.dp)
                                    )
                                }
                            }

                            // Week Selector
                            val weekLabel = when {
                                weekOffset == 0 -> "THIS WEEK"
                                weekOffset == -1 -> "LAST WEEK"
                                else -> "${kotlin.math.abs(weekOffset)}W AGO"
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { viewModel.previousWeek() },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Previous Week",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(colors.accentSoft)
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = weekLabel,
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.accent,
                                        fontSize = 10.sp
                                    )
                                }

                                IconButton(
                                    onClick = { viewModel.nextWeek() },
                                    enabled = weekOffset < 0,
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Next Week",
                                        tint = if (weekOffset < 0) colors.textSecondary else colors.textTertiary.copy(alpha = 0.3f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // 7-Day Animated Velocity Bar Graph
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(90.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            weeklyFocusDays.forEach { dayFocus ->
                                val isSelected = selectedFocusDay?.dateIso == dayFocus.dateIso
                                val animatedBarHeight by animateFloatAsState(
                                    targetValue = if (animationStarted) dayFocus.ratio else 0.12f,
                                    animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
                                    label = "bar_h_${dayFocus.dateIso}"
                                )

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .weight(1f)
                                        .formaPressEffect(targetScale = 0.90f) {
                                            viewModel.selectFocusDay(dayFocus)
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(18.dp)
                                            .height(68.dp),
                                        contentAlignment = Alignment.BottomCenter
                                    ) {
                                        // Track
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(if (isSelected) colors.accentSoft else colors.surfaceVariant)
                                                .border(
                                                    width = if (isSelected) 1.5.dp else 0.dp,
                                                    color = if (isSelected) colors.accent else Color.Transparent,
                                                    shape = RoundedCornerShape(9.dp)
                                                )
                                        )
                                        // Bar Fill
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .fillMaxHeight(animatedBarHeight)
                                                .clip(RoundedCornerShape(9.dp))
                                                .background(if (isSelected || dayFocus.isToday) colors.accent else colors.accent.copy(alpha = 0.45f))
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = dayFocus.dayLetter,
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = if (isSelected || dayFocus.isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) colors.accent else if (dayFocus.isToday) colors.textPrimary else colors.textTertiary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // Selected Focus Day Breakdown or Empty Help Line
                        selectedFocusDay?.let { selDay ->
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selDay.dayLetter} • ${selDay.dateIso}",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textTertiary,
                                    fontSize = 11.5.sp
                                )
                                val hrs = selDay.focusMinutes / 60
                                val mins = selDay.focusMinutes % 60
                                val timeStr = if (hrs > 0) "${hrs}h ${mins}m" else "${mins}m"
                                Text(
                                    text = timeStr,
                                    style = FormaTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accent,
                                    fontSize = 13.sp
                                )
                            }
                        } ?: run {
                            if (totalMinutesForPeriod == 0) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Focus timer sessions will graph your daily rhythm here.",
                                    style = FormaTheme.typography.bodySmall,
                                    color = colors.textTertiary,
                                    fontSize = 11.sp,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            // ── 3. Best Time of Day Card ─────────────────────────────────
            item {
                val peakTime = mindfulInsights?.bestTimeOfDay ?: TimeOfDay.MORNING
                val peakTitle = peakTime.name.lowercase().replaceFirstChar { it.uppercase() }
                val peakIcon = when (peakTime) {
                    TimeOfDay.MORNING -> Icons.Rounded.WbSunny
                    TimeOfDay.AFTERNOON -> Icons.Rounded.Spa
                    TimeOfDay.EVENING -> Icons.Rounded.NightsStay
                    TimeOfDay.ANYTIME -> Icons.Rounded.AutoGraph
                }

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
                                        .background(colors.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = peakIcon,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "PEAK RHYTHM WINDOW",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textTertiary,
                                        letterSpacing = 1.2.sp,
                                        fontSize = 10.5.sp
                                    )
                                    Text(
                                        text = "$peakTitle Hours",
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
                                    .background(colors.accentSoft)
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "Most Effective",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.accent,
                                    fontSize = 10.5.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "You log the most mindful repetitions during ${peakTime.name.lowercase()} hours. Schedule your most important rituals in this window.",
                            style = FormaTheme.typography.bodySmall,
                            color = colors.textSecondary,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        // Visual Proportional Flow Bar
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.55f)
                                    .fillMaxHeight()
                                    .background(colors.accent)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.30f)
                                    .fillMaxHeight()
                                    .background(colors.accentMuted)
                            )
                            Box(
                                modifier = Modifier
                                    .weight(0.15f)
                                    .fillMaxHeight()
                                    .background(colors.accentSoft)
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "• Morning (55%)", style = FormaTheme.typography.labelSmall, color = colors.accent, fontSize = 10.sp)
                            Text(text = "• Afternoon (30%)", style = FormaTheme.typography.labelSmall, color = colors.accentMuted, fontSize = 10.sp)
                            Text(text = "• Evening (15%)", style = FormaTheme.typography.labelSmall, color = colors.textTertiary, fontSize = 10.sp)
                        }
                    }
                }
            }

            // ── 4. Top Habits Card ───────────────────────────────────────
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
                                        .background(colors.accentSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Spa,
                                        contentDescription = null,
                                        tint = colors.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "TOP RITUALS",
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textTertiary,
                                        letterSpacing = 1.2.sp,
                                        fontSize = 10.5.sp
                                    )
                                    Text(
                                        text = "Rhythm Consistency",
                                        style = FormaTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = colors.textPrimary,
                                        fontSize = 15.sp
                                    )
                                }
                            }

                            Text(
                                text = "${currentStats.perHabitStats.size} Total",
                                style = FormaTheme.typography.labelSmall,
                                color = colors.textTertiary,
                                fontSize = 11.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        val topHabits = currentStats.perHabitStats.take(5)
                        if (topHabits.isEmpty()) {
                            Text(
                                text = "Insights appear after a few days of completing rituals.",
                                style = FormaTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.sp,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                topHabits.forEachIndexed { idx, habitStreak ->
                                    val rankStr = "0${idx + 1}"
                                    val rateRatio = (habitStreak.completionRatePercentage.toFloat() / 100f).coerceIn(0.1f, 1f)
                                    val animatedRatio by animateFloatAsState(
                                        targetValue = if (animationStarted) rateRatio else 0.1f,
                                        animationSpec = tween(500, easing = FastOutSlowInEasing),
                                        label = "rate_bar_${habitStreak.habitId}"
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(colors.surfaceVariant.copy(alpha = 0.5f))
                                            .border(1.dp, colors.border.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
                                            .clickable { viewModel.openHabitStreakDetail(habitStreak) }
                                            .padding(12.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text(
                                                        text = rankStr,
                                                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                        fontWeight = FontWeight.Bold,
                                                        color = colors.accent,
                                                        fontSize = 11.sp
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    FormaIcon(
                                                        iconKey = habitStreak.habitIcon,
                                                        contentDescription = null,
                                                        tint = colors.accent,
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = habitStreak.habitName,
                                                        style = FormaTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = colors.textPrimary,
                                                        fontSize = 13.5.sp
                                                    )
                                                }

                                                Text(
                                                    text = "${habitStreak.currentStreak}d streak",
                                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                    fontWeight = FontWeight.Bold,
                                                    color = colors.accent,
                                                    fontSize = 11.5.sp
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(8.dp))

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(colors.surfaceVariant)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth(animatedRatio)
                                                        .fillMaxHeight()
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(colors.accent)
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

            // ── 5. Clean-Streak Summary for Break Habits ──────────────────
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
                                        text = "CLEAN STREAKS & FREEDOM",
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

                            if (currentStats.totalNegativeHabits > 0) {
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
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (currentStats.totalNegativeHabits > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Best Clean Run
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

                                // Urges Surfed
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
                                            text = "URGES SURFED (90s)",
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

                            // Active break habits list
                            if (breakHabits.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    breakHabits.forEach { habit ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.surfaceVariant.copy(alpha = 0.35f))
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                FormaIcon(
                                                    iconKey = habit.icon.ifBlank { "shield" },
                                                    contentDescription = null,
                                                    tint = colors.accentMuted,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = habit.name,
                                                    style = FormaTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = colors.textPrimary,
                                                    fontSize = 12.5.sp
                                                )
                                            }

                                            Text(
                                                text = "${habit.cleanDaysCount}d clean",
                                                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                                fontWeight = FontWeight.Bold,
                                                color = colors.accentMuted,
                                                fontSize = 11.sp
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Air,
                                    contentDescription = null,
                                    tint = colors.accentMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Urges peak within 90 seconds. Mindful breathwork rewires impulse circuits.",
                                    style = FormaTheme.typography.bodySmall,
                                    color = colors.textTertiary,
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            Text(
                                text = "Clean streaks help you let go of unwanted habits without shame. Add a habit to break to start tracking your journey to freedom.",
                                style = FormaTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                fontSize = 12.5.sp,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // ── 6. Yearly Parchment Heatmap ──────────────────────────────
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                ) {
                    YearlyParchmentHeatmap(
                        completionsByDate = yearlyCompletions
                    )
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
