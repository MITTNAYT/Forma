package com.forma.app.ui.today

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.shadow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Nature
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.forma.app.core.designsystem.motion.FormaMotion
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.core.designsystem.motion.formaStaggeredEntrance
import com.forma.app.domain.repository.AiPlanPreset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.util.DateUtils
import com.forma.app.domain.model.TodayScheduleItem
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.ui.settings.components.ProPaywallBottomSheet
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.imePadding
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import com.forma.app.ui.today.components.DynamicStreakIsland
import com.forma.app.ui.today.components.HabitContextMenuSheet
import com.forma.app.ui.today.components.HabitTaskDetailBottomSheet
import com.forma.app.ui.today.components.MosaikTimeSection
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.util.Locale
import com.forma.app.ui.today.components.EmptyPeacefulState
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    onNavigateToAddTask: (selectedDate: String) -> Unit,
    onNavigateToEditTask: (itemId: String) -> Unit,
    onNavigateToHabits: () -> Unit,
    onNavigateToFocusTimer: (itemId: String, title: String, durationMinutes: Int, isHabit: Boolean) -> Unit,
    onNavigateToSettings: (() -> Unit)? = null,
    onNavigateToAnalysis: (() -> Unit)? = null,
    viewModel: TodayViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val colors = FormaTheme.colors

    val selectedDate by viewModel.selectedDate.collectAsState()
    val daySchedule by viewModel.daySchedule.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val isPro by viewModel.isPro.collectAsState()
    val completedDates by viewModel.completedDates.collectAsState()
    val mosaikState by viewModel.mosaikState.collectAsState()

    var showPaywall by remember { mutableStateOf(false) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showAiPresetSheet by remember { mutableStateOf(false) }
    var showBreathingSheet by remember { mutableStateOf(false) }
    var showGuidedRoutineSheet by remember { mutableStateOf(false) }
    var showJournalSheet by remember { mutableStateOf(false) }
    var selectedDetailItem by remember { mutableStateOf<TodayScheduleItem?>(null) }
    var selectedContextMenuHabit by remember { mutableStateOf<TodayScheduleItem?>(null) }
    var editingHabitId by remember { mutableStateOf<String?>(null) }
    var selectedTimeFilter by remember { mutableStateOf<TimeOfDay?>(null) }
    var urgeSurferTargetHabit by remember { mutableStateOf<com.forma.app.domain.model.Habit?>(null) }
    var celebrationInfo by remember { mutableStateOf<Pair<String, Int>?>(null) }
    var showBreakHabitSheet by remember { mutableStateOf(false) }
    var showSoundscapeSheet by remember { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val today = remember { LocalDate.now() }
    val isFuture = remember(selectedDate, today) { selectedDate.isAfter(today) }
    val isLockedPast = remember(selectedDate, today) { selectedDate.isBefore(today) }
    val isDateLocked = isFuture || isLockedPast
    val isPast = isLockedPast

    val notifyDateLocked = {
        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        if (isFuture) {
            Toast.makeText(context, "Future rituals are view-only to maintain habit integrity.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Past records are view-only to maintain honest momentum.", Toast.LENGTH_SHORT).show()
        }
    }
    val notifyPastLocked = notifyDateLocked

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is TodayUiEvent.ShowProPaywall -> showPaywall = true
                is TodayUiEvent.ShowToast -> Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
            }
        }
    }

    val greeting = when (LocalTime.now().hour) {
        in 5..11 -> "Good morning,"
        in 12..16 -> "Good afternoon,"
        in 17..21 -> "Peaceful evening,"
        else -> "Good night,"
    }

    val dateFormatted = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    // Calculate 7-day week strip (Monday to Sunday)
    val startOfWeek = selectedDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val weekDays = (0..6).map { startOfWeek.plusDays(it.toLong()) }

    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = {
                        focusManager.clearFocus()
                    })
                },
            containerColor = colors.background,
            floatingActionButton = {
                // Primary creation action is hosted in the floating bottom dock
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .imePadding()
            ) {
                val scheduleItems = daySchedule?.items ?: emptyList()
                val groupedByTime = remember(scheduleItems) {
                    val map = linkedMapOf<TimeOfDay, MutableList<TodayScheduleItem>>(
                        TimeOfDay.MORNING to mutableListOf(),
                        TimeOfDay.AFTERNOON to mutableListOf(),
                        TimeOfDay.EVENING to mutableListOf(),
                        TimeOfDay.ANYTIME to mutableListOf()
                    )
                    scheduleItems.forEach { item ->
                        val bucket = when (item) {
                            is TodayScheduleItem.HabitItem -> item.habit.timeOfDay
                            is TodayScheduleItem.TimelineBlock -> {
                                val hour = try {
                                    item.item.startTime?.let { LocalTime.parse(it).hour }
                                } catch (_: Exception) { null }
                                when (hour) {
                                    in 4..11 -> TimeOfDay.MORNING
                                    in 12..16 -> TimeOfDay.AFTERNOON
                                    in 17..23 -> TimeOfDay.EVENING
                                    else -> TimeOfDay.ANYTIME
                                }
                            }
                        }
                        map[bucket]?.add(item)
                    }
                    map
                }

                val nextUpItem = remember(scheduleItems) {
                    scheduleItems.firstOrNull { !it.isCompleted && (it as? TodayScheduleItem.HabitItem)?.isSkippedToday != true }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    // 1. Mosaik Editorial Header + Slim "3 of 5 done" Progress Line
                    item {
                        val completedCount = scheduleItems.count { it.isCompleted }
                        val targetProgress = if (scheduleItems.isEmpty()) 0f else completedCount.toFloat() / scheduleItems.size.toFloat()
                        val animatedProgress by animateFloatAsState(
                            targetValue = targetProgress,
                            animationSpec = spring(dampingRatio = 0.85f, stiffness = 240f),
                            label = "today_mosaik_progress"
                        )

                        val headlineTitle = when {
                            selectedDate == today -> "Today"
                            selectedDate == today.plusDays(1) -> "Tomorrow"
                            selectedDate == today.minusDays(1) -> "Yesterday"
                            else -> selectedDate.format(DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault()))
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp)
                        ) {
                            // Top Row: Date Eyebrow + Clean Mosaik Utility Pill [ Stack | Breathe | Calendar ]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val dateShort = selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())).uppercase()
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = dateShort,
                                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.textTertiary,
                                        letterSpacing = 1.1.sp,
                                        fontSize = 11.sp
                                    )
                                    if (isPast) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(colors.surfaceVariant)
                                                .padding(horizontal = 6.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = "ARCHIVED",
                                                fontWeight = FontWeight.Bold,
                                                color = colors.textTertiary,
                                                fontSize = 9.sp
                                            )
                                        }
                                    }
                                }

                                // Unified pill dock: Breathe + Calendar
                                Row(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(colors.surface)
                                        .border(1.dp, colors.border.copy(alpha = 0.65f), CircleShape)
                                        .padding(horizontal = 4.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .formaPressEffect(targetScale = 0.88f) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                showBreathingSheet = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Air,
                                            contentDescription = "1m Breathe",
                                            tint = colors.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .formaPressEffect(targetScale = 0.88f) {
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                showDatePickerDialog = true
                                            },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CalendarMonth,
                                            contentDescription = "Pick Date",
                                            tint = colors.textSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = headlineTitle,
                                style = FormaTheme.typography.displayLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    letterSpacing = (-1.0).sp
                                ),
                                color = colors.textPrimary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            // Slim "3 of 5 done" progress line matching Mosaik reference
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (scheduleItems.isEmpty()) "No rituals scheduled"
                                    else "$completedCount of ${scheduleItems.size} done",
                                    style = FormaTheme.typography.bodySmall.copy(fontFeatureSettings = "tnum"),
                                    color = colors.textSecondary,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.5.sp
                                )

                                if (scheduleItems.isNotEmpty()) {
                                    Box(
                                        modifier = Modifier
                                            .width(96.dp)
                                            .height(4.dp)
                                            .clip(CircleShape)
                                            .background(colors.border.copy(alpha = 0.65f))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(animatedProgress.coerceIn(0f, 1f))
                                                .height(4.dp)
                                                .clip(CircleShape)
                                                .background(colors.accent)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Inline Streak Flow Banner (between Header & Week Strip — never bottom, never overlapping Today)
                    item(key = "today_streak_flow") {
                        DynamicStreakIsland(
                            visible = celebrationInfo != null,
                            habitTitle = celebrationInfo?.first ?: "",
                            streakCount = celebrationInfo?.second ?: 1,
                            onDismiss = { celebrationInfo = null }
                        )
                    }

                    // 2. Slim Borderless 7-Day Week Selector
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            weekDays.forEach { date ->
                                val isSelected = date == selectedDate
                                val isToday = date == LocalDate.now()
                                val dateIso = DateUtils.formatDateIso(date)
                                val hasCompletions = completedDates.contains(dateIso)

                                val dayName = date.format(DateTimeFormatter.ofPattern("EEEEE", Locale.getDefault())).uppercase()
                                val dayNum = date.dayOfMonth.toString()

                                val circleBg by animateColorAsState(
                                    targetValue = if (isSelected) colors.accent else Color.Transparent,
                                    animationSpec = tween(200),
                                    label = "week_circle_bg"
                                )
                                val numColor by animateColorAsState(
                                    targetValue = if (isSelected) colors.onAccent else if (isToday) colors.accent else colors.textPrimary,
                                    animationSpec = tween(200),
                                    label = "week_num_color"
                                )
                                val pillScale by animateFloatAsState(
                                    targetValue = if (isSelected) 1.06f else 1f,
                                    animationSpec = FormaMotion.bouncyFloat,
                                    label = "week_scale"
                                )

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .formaPressEffect(targetScale = 0.90f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            viewModel.selectDate(date)
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = dayName,
                                        style = FormaTheme.typography.labelSmall,
                                        fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected || isToday) colors.accent else colors.textTertiary,
                                        fontSize = 10.sp
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .graphicsLayer {
                                                scaleX = pillScale
                                                scaleY = pillScale
                                            }
                                            .clip(CircleShape)
                                            .background(circleBg)
                                            .then(
                                                if (isToday && !isSelected) {
                                                    Modifier.border(1.2.dp, colors.accent.copy(alpha = 0.6f), CircleShape)
                                                } else Modifier
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = dayNum,
                                            style = FormaTheme.typography.titleMedium.copy(fontFeatureSettings = "tnum"),
                                            fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Medium,
                                            color = numColor,
                                            fontSize = 13.sp
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(3.5.dp)
                                            .clip(CircleShape)
                                            .background(if (hasCompletions) colors.accent else Color.Transparent)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Structured x Mosaik "Up Next" Focus Card (replaces Canvas & Momentum on Today)
                    if (scheduleItems.isNotEmpty()) {
                        item(key = "today_up_next_card") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 12.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.surface)
                                    .border(1.dp, colors.border.copy(alpha = 0.65f), RoundedCornerShape(20.dp))
                                    .formaPressEffect(targetScale = 0.985f) {
                                        if (nextUpItem != null) {
                                            selectedDetailItem = nextUpItem
                                        } else {
                                            showBreathingSheet = true
                                        }
                                    }
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            ) {
                                if (nextUpItem != null) {
                                    val upTitle = when (nextUpItem) {
                                        is TodayScheduleItem.HabitItem -> nextUpItem.habit.name
                                        is TodayScheduleItem.TimelineBlock -> nextUpItem.item.title
                                    }
                                    val upIcon = when (nextUpItem) {
                                        is TodayScheduleItem.HabitItem -> nextUpItem.habit.icon
                                        is TodayScheduleItem.TimelineBlock -> nextUpItem.item.icon ?: "target"
                                    }
                                    val upTime = when (nextUpItem) {
                                        is TodayScheduleItem.HabitItem -> nextUpItem.habit.reminderTimeMinutes?.let {
                                            String.format(Locale.getDefault(), "%02d:%02d", it / 60, it % 60)
                                        } ?: nextUpItem.habit.timeOfDay.displayName
                                        is TodayScheduleItem.TimelineBlock -> nextUpItem.item.startTime?.take(5) ?: "Today"
                                    }
                                    val upDuration = when (nextUpItem) {
                                        is TodayScheduleItem.HabitItem -> when (nextUpItem.habit.timeOfDay) {
                                            TimeOfDay.MORNING -> 15
                                            TimeOfDay.AFTERNOON -> 25
                                            TimeOfDay.EVENING -> 20
                                            TimeOfDay.ANYTIME -> 20
                                        }
                                        is TodayScheduleItem.TimelineBlock -> 25
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .background(colors.accentSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                FormaIcon(
                                                    iconKey = upIcon,
                                                    contentDescription = upTitle,
                                                    tint = colors.accent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "UP NEXT · ${upTime.uppercase()}",
                                                    color = colors.accent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    letterSpacing = 1.0.sp
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = upTitle,
                                                    color = colors.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.width(10.dp))

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.accent)
                                                .formaPressEffect(targetScale = 0.92f) {
                                                    if (isDateLocked) {
                                                        notifyDateLocked()
                                                    } else {
                                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        when (nextUpItem) {
                                                            is TodayScheduleItem.HabitItem -> onNavigateToFocusTimer(nextUpItem.habit.id, nextUpItem.habit.name, upDuration, true)
                                                            is TodayScheduleItem.TimelineBlock -> onNavigateToFocusTimer(nextUpItem.item.id, nextUpItem.item.title, upDuration, false)
                                                        }
                                                    }
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.PlayArrow,
                                                    contentDescription = "Focus",
                                                    tint = colors.onAccent,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "Focus",
                                                    color = colors.onAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    // All items complete for the day: calm sanctuary reflection prompt
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(RoundedCornerShape(13.dp))
                                                    .background(colors.accentSoft),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = "Complete",
                                                    tint = colors.readableAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Column {
                                                Text(
                                                    text = "DAY COMPLETE",
                                                    color = colors.readableAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 10.sp,
                                                    letterSpacing = 1.0.sp
                                                )
                                                Spacer(modifier = Modifier.height(2.dp))
                                                Text(
                                                    text = "All ${scheduleItems.size} rituals complete",
                                                    color = colors.textPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 15.sp
                                                )
                                            }
                                        }

                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(colors.accentSoft)
                                                .formaPressEffect(targetScale = 0.92f) {
                                                    showBreathingSheet = true
                                                }
                                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                        ) {
                                            Text(
                                                text = "Breathe",
                                                color = colors.readableAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Collapsible Time-of-Day Habit Groups (Mosaik x Structured)
                    if (daySchedule != null) {
                        if (scheduleItems.isEmpty()) {
                            item {
                                EmptyPeacefulState(
                                    onBuildHabit = { onNavigateToAddTask(DateUtils.formatDateIso(selectedDate)) },
                                    onBreakHabit = { showBreakHabitSheet = true },
                                    isReadOnly = isDateLocked
                                )
                            }
                        } else {
                            listOf(
                                TimeOfDay.MORNING,
                                TimeOfDay.AFTERNOON,
                                TimeOfDay.EVENING,
                                TimeOfDay.ANYTIME
                            ).forEach { timeBucket ->
                                val bucketItems = groupedByTime[timeBucket].orEmpty()
                                if (bucketItems.isNotEmpty()) {
                                    item(key = "section_${timeBucket.name}") {
                                        MosaikTimeSection(
                                            timeOfDay = timeBucket,
                                            items = bucketItems,
                                            habitHistory28Map = mosaikState.habitHistory28Map,
                                            nextUpId = nextUpItem?.id,
                                            isReadOnly = isDateLocked,
                                            onReadOnlyAttempt = notifyDateLocked,
                                            onToggleItem = { scheduleItem ->
                                                when (scheduleItem) {
                                                    is TodayScheduleItem.HabitItem -> {
                                                        if (!scheduleItem.isDoneToday) {
                                                            celebrationInfo = Pair(scheduleItem.habit.name, scheduleItem.currentStreak + 1)
                                                        }
                                                        viewModel.toggleHabit(scheduleItem)
                                                    }
                                                    is TodayScheduleItem.TimelineBlock -> {
                                                        if (!scheduleItem.item.completed) {
                                                            celebrationInfo = Pair(scheduleItem.item.title, 1)
                                                        }
                                                        viewModel.toggleTask(scheduleItem)
                                                    }
                                                }
                                            },
                                            onClickItem = { selectedDetailItem = it },
                                            onLongClickItem = { selectedContextMenuHabit = it },
                                            onStartFocus = { scheduleItem ->
                                                when (scheduleItem) {
                                                    is TodayScheduleItem.HabitItem -> {
                                                        val habit = scheduleItem.habit
                                                        val duration = when (habit.timeOfDay) {
                                                            TimeOfDay.MORNING -> 15
                                                            TimeOfDay.AFTERNOON -> 25
                                                            TimeOfDay.EVENING -> 20
                                                            TimeOfDay.ANYTIME -> 20
                                                        }
                                                        onNavigateToFocusTimer(habit.id, habit.name, duration, true)
                                                    }
                                                    is TodayScheduleItem.TimelineBlock -> {
                                                        val task = scheduleItem.item
                                                        val startParsed = try { task.startTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
                                                        val endParsed = try { task.endTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
                                                        val duration = if (startParsed != null && endParsed != null) {
                                                            ChronoUnit.MINUTES.between(startParsed, endParsed).toInt().coerceAtLeast(5)
                                                        } else 25
                                                        onNavigateToFocusTimer(task.id, task.title, duration, false)
                                                    }
                                                }
                                            },
                                            onRideUrge = { scheduleItem ->
                                                if (scheduleItem is TodayScheduleItem.HabitItem) {
                                                    urgeSurferTargetHabit = scheduleItem.habit
                                                }
                                            },
                                            onToggleSubtask = { scheduleItem, subtaskId ->
                                                when (scheduleItem) {
                                                    is TodayScheduleItem.HabitItem -> viewModel.toggleHabitSubtask(scheduleItem.habit, subtaskId)
                                                    is TodayScheduleItem.TimelineBlock -> viewModel.toggleSubtask(scheduleItem.item, subtaskId)
                                                }
                                            },
                                            modifier = Modifier.animateItem()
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

    // Detail Bottom Sheet Modal
    selectedDetailItem?.let { item ->
        val history28 = (item as? TodayScheduleItem.HabitItem)?.let {
            mosaikState.habitHistory28Map[it.habit.id]
        } ?: emptyList()
        HabitTaskDetailBottomSheet(
            item = item,
            history28 = history28,
            isReadOnly = isPast,
            isArchived = (item as? TodayScheduleItem.HabitItem)?.habit?.archived == true,
            onArchiveToggle = if (item is TodayScheduleItem.HabitItem) ({
                viewModel.archiveHabit(item.habit)
            }) else null,
            onDismiss = { selectedDetailItem = null },
            onToggleComplete = {
                when (item) {
                    is TodayScheduleItem.HabitItem -> {
                        if (!item.isDoneToday) {
                            celebrationInfo = Pair(item.habit.name, item.currentStreak + 1)
                        }
                        viewModel.toggleHabit(item)
                    }
                    is TodayScheduleItem.TimelineBlock -> {
                        if (!item.item.completed) {
                            celebrationInfo = Pair(item.item.title, 1)
                        }
                        viewModel.toggleTask(item)
                    }
                }
                selectedDetailItem = null
            },
            onEdit = {
                val currentItem = item
                selectedDetailItem = null
                when (currentItem) {
                    is TodayScheduleItem.HabitItem -> {
                        editingHabitId = currentItem.habit.id
                    }
                    is TodayScheduleItem.TimelineBlock -> onNavigateToEditTask(currentItem.item.id)
                }
            },
            onStartFocus = {
                selectedDetailItem = null
                when (item) {
                    is TodayScheduleItem.HabitItem -> {
                        val habit = item.habit
                        val duration = when (habit.timeOfDay) {
                            com.forma.app.domain.model.TimeOfDay.MORNING -> 15
                            com.forma.app.domain.model.TimeOfDay.AFTERNOON -> 25
                            com.forma.app.domain.model.TimeOfDay.EVENING -> 20
                            com.forma.app.domain.model.TimeOfDay.ANYTIME -> 20
                        }
                        onNavigateToFocusTimer(habit.id, habit.name, duration, true)
                    }
                    is TodayScheduleItem.TimelineBlock -> {
                        val task = item.item
                        val startParsed = try { task.startTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
                        val endParsed = try { task.endTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
                        val duration = if (startParsed != null && endParsed != null) {
                            ChronoUnit.MINUTES.between(startParsed, endParsed).toInt().coerceAtLeast(5)
                        } else 25
                        onNavigateToFocusTimer(task.id, task.title, duration, false)
                    }
                }
            },
            onToggleSubtask = { subtaskId ->
                when (item) {
                    is TodayScheduleItem.TimelineBlock -> viewModel.toggleSubtask(item.item, subtaskId)
                    is TodayScheduleItem.HabitItem -> viewModel.toggleHabitSubtask(item.habit, subtaskId)
                }
            },
            onRideUrge = {
                if (item is TodayScheduleItem.HabitItem) {
                    selectedDetailItem = null
                    urgeSurferTargetHabit = item.habit
                }
            },
            onResetCleanStreak = {
                if (item is TodayScheduleItem.HabitItem) {
                    viewModel.resetCleanStreak(item.habit.id)
                }
            }
        )
    }

    // Apple HIG Context Action / Haptic Touch Menu
    selectedContextMenuHabit?.let { item ->
        HabitContextMenuSheet(
            item = item,
            isReadOnly = isPast,
            onDismiss = { selectedContextMenuHabit = null },
            onStartFocus = { targetItem ->
                selectedContextMenuHabit = null
                when (targetItem) {
                    is TodayScheduleItem.HabitItem -> {
                        val habit = targetItem.habit
                        val duration = when (habit.timeOfDay) {
                            TimeOfDay.MORNING -> 15
                            TimeOfDay.AFTERNOON -> 25
                            TimeOfDay.EVENING -> 20
                            TimeOfDay.ANYTIME -> 20
                        }
                        onNavigateToFocusTimer(habit.id, habit.name, duration, true)
                    }
                    is TodayScheduleItem.TimelineBlock -> {
                        val task = targetItem.item
                        val startParsed = try { task.startTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
                        val endParsed = try { task.endTime?.let { LocalTime.parse(it) } } catch (_: Exception) { null }
                        val duration = if (startParsed != null && endParsed != null) {
                            ChronoUnit.MINUTES.between(startParsed, endParsed).toInt().coerceAtLeast(5)
                        } else 25
                        onNavigateToFocusTimer(task.id, task.title, duration, false)
                    }
                }
            },
            onToggleCompletion = { targetItem ->
                selectedContextMenuHabit = null
                when (targetItem) {
                    is TodayScheduleItem.HabitItem -> {
                        if (!targetItem.isDoneToday) {
                            celebrationInfo = Pair(targetItem.habit.name, targetItem.currentStreak + 1)
                        }
                        viewModel.toggleHabit(targetItem)
                    }
                    is TodayScheduleItem.TimelineBlock -> {
                        if (!targetItem.item.completed) {
                            celebrationInfo = Pair(targetItem.item.title, 1)
                        }
                        viewModel.toggleTask(targetItem)
                    }
                }
            },
            onToggleSkip = { targetItem ->
                selectedContextMenuHabit = null
                if (targetItem is TodayScheduleItem.HabitItem) {
                    if (targetItem.isSkippedToday) {
                        viewModel.unskipHabit(targetItem.habit.id)
                    } else {
                        viewModel.skipHabit(targetItem.habit.id, targetItem.habit.name)
                    }
                }
            },
            onArchiveHabit = { targetItem ->
                selectedContextMenuHabit = null
                if (targetItem is TodayScheduleItem.HabitItem) {
                    viewModel.archiveHabit(targetItem.habit)
                }
            },
            onEditHabit = { targetItem ->
                selectedContextMenuHabit = null
                selectedDetailItem = targetItem
            }
        )
    }

    // Bespoke Forma Sanctuary Calendar Modal Sheet
    if (showDatePickerDialog) {
        com.forma.app.ui.today.components.FormaCalendarSheet(
            selectedDate = selectedDate,
            onDateSelected = { pickedDate ->
                viewModel.selectDate(pickedDate)
            },
            onDismiss = { showDatePickerDialog = false }
        )
    }

    if (showPaywall) {
        ProPaywallBottomSheet(onDismiss = { showPaywall = false })
    }

    if (showAiPresetSheet) {
        com.forma.app.ui.today.components.AiPlanPresetBottomSheet(
            onSelectPreset = { preset -> viewModel.requestAiDayPlan(preset) },
            onDismiss = { showAiPresetSheet = false }
        )
    }

    if (showBreathingSheet) {
        com.forma.app.ui.mindfulness.BreathingExerciseSheet(
            onDismiss = { showBreathingSheet = false }
        )
    }

    if (showGuidedRoutineSheet) {
        val habitItems = daySchedule?.items?.filterIsInstance<TodayScheduleItem.HabitItem>() ?: emptyList()
        com.forma.app.ui.mindfulness.GuidedRoutineSheet(
            habits = habitItems,
            onCompleteHabit = { habitId ->
                viewModel.completeHabitById(habitId)
            },
            onDismiss = { showGuidedRoutineSheet = false }
        )
    }

    if (showJournalSheet) {
        val reflectionViewModel: com.forma.app.ui.reflection.DailyReflectionViewModel = hiltViewModel()
        com.forma.app.ui.reflection.ReflectionJournalSheet(
            viewModel = reflectionViewModel,
            onDismiss = { showJournalSheet = false }
        )
    }


    if (showBreakHabitSheet) {
        com.forma.app.ui.timeline.components.AddEditTimelineSheet(
            selectedDate = DateUtils.formatDateIso(selectedDate),
            initialCreationType = com.forma.app.ui.timeline.CreationType.HABIT,
            initialNegative = true,
            onDismiss = { showBreakHabitSheet = false }
        )
    }

    editingHabitId?.let { habitId ->
        com.forma.app.ui.timeline.components.AddEditTimelineSheet(
            itemId = habitId,
            initialCreationType = com.forma.app.ui.timeline.CreationType.HABIT,
            onDismiss = { editingHabitId = null }
        )
    }

    if (showSoundscapeSheet) {
        val soundscapeViewModel: com.forma.app.ui.soundscape.SoundscapeViewModel = hiltViewModel()
        com.forma.app.ui.soundscape.SoundscapePlayerSheet(
            viewModel = soundscapeViewModel,
            onDismiss = { showSoundscapeSheet = false }
        )
    }

    urgeSurferTargetHabit?.let { targetHabit ->
        com.forma.app.ui.today.components.UrgeSurferSheet(
            habitName = targetHabit.name,
            onDeflect = {
                viewModel.rideUrge(targetHabit.id)
                urgeSurferTargetHabit = null
            },
            onDismiss = {
                urgeSurferTargetHabit = null
            }
        )
    }
}

