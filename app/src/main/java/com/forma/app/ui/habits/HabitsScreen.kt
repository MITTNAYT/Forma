package com.forma.app.ui.habits

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaButton
import com.forma.app.core.designsystem.component.FormaButtonStyle
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.core.designsystem.motion.formaStaggeredEntrance
import com.forma.app.domain.model.Habit
import com.forma.app.domain.model.TimeOfDay
import com.forma.app.domain.model.TodayScheduleItem
import com.forma.app.ui.timeline.CreationType
import com.forma.app.ui.timeline.components.AddEditTimelineSheet
import com.forma.app.ui.today.components.HabitTaskDetailBottomSheet
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsScreen(
    onNavigateBack: (() -> Unit)? = null,
    onNavigateToFocusTimer: (itemId: String, title: String, durationMinutes: Int, isHabit: Boolean) -> Unit = { _, _, _, _ -> },
    viewModel: HabitsViewModel = hiltViewModel()
) {
    val colors = FormaTheme.colors
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val uiState by viewModel.uiState.collectAsState()

    var showAddEditDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var inspectingHabit by remember { mutableStateOf<Habit?>(null) }
    var showSearchBar by remember { mutableStateOf(false) }

    val habitList = if (uiState.showArchived) uiState.archivedHabits else uiState.activeHabits

    // Group active habits simply by Morning -> Afternoon -> Evening -> Anytime when showing All
    val groupedHabits = remember(habitList, uiState.showArchived, uiState.selectedTimeOfDayFilter) {
        if (uiState.showArchived || uiState.selectedTimeOfDayFilter != null) {
            mapOf<TimeOfDay?, List<Habit>>(null to habitList)
        } else {
            linkedMapOf<TimeOfDay?, List<Habit>>().apply {
                listOf(TimeOfDay.MORNING, TimeOfDay.AFTERNOON, TimeOfDay.EVENING, TimeOfDay.ANYTIME).forEach { tod ->
                    val list = habitList.filter { it.timeOfDay == tod }
                    if (list.isNotEmpty()) put(tod, list)
                }
            }
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        containerColor = colors.background
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .statusBarsPadding()
                .imePadding()
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { focusManager.clearFocus() })
                },
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ── 1. EDITORIAL HEADER (Zero Templates Clutter) ───────────────
            item(key = "habits_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (onNavigateBack != null) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(colors.surface)
                                    .border(0.75.dp, colors.border.copy(alpha = 0.55f), CircleShape)
                                    .formaPressEffect(targetScale = 0.90f) { onNavigateBack() },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Habits",
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 32.sp,
                                letterSpacing = (-1.1).sp
                            )
                            Box(
                                modifier = Modifier
                                    .padding(bottom = 5.dp)
                                    .clip(CircleShape)
                                    .background(colors.accentSoft)
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${uiState.activeHabits.size} active",
                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.Bold,
                                    color = colors.readableAccent,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (showSearchBar || uiState.searchQuery.isNotEmpty()) colors.accentSoft else colors.surface)
                            .border(0.75.dp, colors.border.copy(alpha = 0.55f), CircleShape)
                            .formaPressEffect(targetScale = 0.90f) {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showSearchBar = !showSearchBar
                                if (!showSearchBar) viewModel.setSearchQuery("")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (showSearchBar) Icons.Default.Close else Icons.Default.Search,
                            contentDescription = "Search Habits",
                            tint = if (showSearchBar) colors.readableAccent else colors.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            // ── 2. COLLAPSIBLE INLINE SEARCH BAR ───────────────────────────
            item(key = "habits_search_collapse") {
                AnimatedVisibility(
                    visible = showSearchBar || uiState.searchQuery.isNotEmpty(),
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .background(colors.surface)
                            .border(0.75.dp, colors.border.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = colors.textTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            BasicTextField(
                                value = uiState.searchQuery,
                                onValueChange = { viewModel.setSearchQuery(it) },
                                modifier = Modifier.weight(1f),
                                textStyle = FormaTheme.typography.bodyMedium.copy(
                                    color = colors.textPrimary,
                                    fontSize = 14.sp,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                singleLine = true,
                                cursorBrush = SolidColor(colors.accent),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                                decorationBox = { innerTextField ->
                                    Box(contentAlignment = Alignment.CenterStart) {
                                        if (uiState.searchQuery.isEmpty()) {
                                            Text(
                                                text = "Find a habit...",
                                                color = colors.textTertiary,
                                                fontSize = 14.sp
                                            )
                                        }
                                        innerTextField()
                                    }
                                }
                            )
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(
                                    onClick = { viewModel.setSearchQuery("") },
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear",
                                        tint = colors.textSecondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // ── 3. WEEKLY RHYTHM BAR + VIEW FILTER ─────────────────────────
            item(key = "habits_controls") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceVariant.copy(alpha = 0.65f))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(
                            false to "Active (${uiState.activeHabits.size})",
                            true to "Archived (${uiState.archivedHabits.size})"
                        ).forEach { (isArch, label) ->
                            val selected = uiState.showArchived == isArch
                            val bg by animateColorAsState(if (selected) colors.surface else Color.Transparent, label = "tab_bg")
                            val fg by animateColorAsState(if (selected) colors.textPrimary else colors.textSecondary, label = "tab_fg")
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(35.dp)
                                    .clip(RoundedCornerShape(13.dp))
                                    .background(bg)
                                    .formaPressEffect(targetScale = 0.96f) {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        viewModel.setShowArchived(isArch)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    color = fg,
                                    fontSize = 12.5.sp
                                )
                            }
                        }
                    }

                    if (!uiState.showArchived) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterPill(
                                text = "All",
                                isSelected = uiState.selectedTimeOfDayFilter == null,
                                onClick = { viewModel.setTimeOfDayFilter(null) }
                            )
                            TimeOfDay.entries.forEach { tod ->
                                FilterPill(
                                    text = tod.displayName,
                                    isSelected = uiState.selectedTimeOfDayFilter == tod,
                                    onClick = { viewModel.setTimeOfDayFilter(tod) }
                                )
                            }
                        }
                    }
                }
            }

            // ── 4. ARCHITECTURAL MOSAIK HABIT LIBRARY CARDS ────────────────
            if (habitList.isEmpty()) {
                item(key = "empty_habits") {
                    EmptyHabitsState(
                        isArchivedView = uiState.showArchived,
                        onCreateHabit = {
                            editingHabit = null
                            showAddEditDialog = true
                        }
                    )
                }
            } else {
                groupedHabits.forEach { (groupTod, itemsInGroup) ->
                    if (groupTod != null) {
                        item(key = "group_hdr_${groupTod.name}") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp, start = 2.dp, end = 2.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = groupTod.displayName.uppercase(),
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = colors.textTertiary,
                                    letterSpacing = 1.2.sp,
                                    fontSize = 10.5.sp
                                )
                                Text(
                                    text = "${itemsInGroup.size}",
                                    style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textTertiary,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }

                    itemsIndexed(
                        items = itemsInGroup,
                        key = { _, habit -> habit.id },
                        contentType = { _, _ -> "MosaikHabitLibraryCard" }
                    ) { index, habit ->
                        val isDoneToday = habit.id in uiState.completedTodayIds
                        val weekDots = uiState.weeklyDotsMap[habit.id] ?: List(7) { false }
                        MosaikHabitLibraryCard(
                            habit = habit,
                            streakCount = uiState.streaksMap[habit.id]?.currentStreak ?: 0,
                            isDoneToday = isDoneToday,
                            weeklyDots = weekDots,
                            modifier = Modifier
                                .animateItem()
                                .formaStaggeredEntrance(index),
                            onInspect = { inspectingHabit = habit }
                        )
                    }
                }
            }
        }
    }

    if (showAddEditDialog) {
        AddEditTimelineSheet(
            itemId = editingHabit?.id,
            initialCreationType = CreationType.HABIT,
            onDismiss = {
                showAddEditDialog = false
                editingHabit = null
            }
        )
    }

    inspectingHabit?.let { targetHabit ->
        val isDoneToday = targetHabit.id in uiState.completedTodayIds
        val streakCount = uiState.streaksMap[targetHabit.id]?.currentStreak ?: 0
        val history28 = uiState.mosaikState.habitHistory28Map[targetHabit.id] ?: emptyList()
        HabitTaskDetailBottomSheet(
            item = TodayScheduleItem.HabitItem(
                habit = targetHabit,
                isDoneToday = isDoneToday,
                currentStreak = streakCount
            ),
            history28 = history28,
            isArchived = targetHabit.archived,
            onArchiveToggle = { viewModel.archiveHabit(targetHabit) },
            onDismiss = { inspectingHabit = null },
            onToggleComplete = {
                viewModel.toggleHabitToday(targetHabit.id, isDoneToday)
                inspectingHabit = null
            },
            onEdit = {
                inspectingHabit = null
                editingHabit = targetHabit
                showAddEditDialog = true
            },
            onStartFocus = {
                inspectingHabit = null
                val duration = when (targetHabit.timeOfDay) {
                    TimeOfDay.MORNING -> 15
                    TimeOfDay.AFTERNOON -> 25
                    TimeOfDay.EVENING -> 20
                    TimeOfDay.ANYTIME -> 20
                }
                onNavigateToFocusTimer(targetHabit.id, targetHabit.name, duration, true)
            }
        )
    }
}

@Composable
private fun FilterPill(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val colors = FormaTheme.colors
    val bg by animateColorAsState(if (isSelected) colors.accent else colors.surface, label = "fp_bg")
    val fg by animateColorAsState(if (isSelected) colors.onAccent else colors.textSecondary, label = "fp_fg")
    val border by animateColorAsState(if (isSelected) colors.accent else colors.border.copy(alpha = 0.6f), label = "fp_bd")

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .border(0.75.dp, border, CircleShape)
            .formaPressEffect(targetScale = 0.94f) { onClick() }
            .padding(horizontal = 14.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = fg,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 12.sp
        )
    }
}

/**
 * Clean Architectural Mosaik Habit Library Card:
 * - Frosted sea-glass squircle icon + title & concise cadence metadata
 * - Single clean status pill (streak or rest badge) with zero button clutter
 * - Full-width M-T-W-T-F-S-S weekly sea-glass rhythm strip for instant weekly clarity
 */
@Composable
private fun MosaikHabitLibraryCard(
    habit: Habit,
    streakCount: Int,
    isDoneToday: Boolean,
    weeklyDots: List<Boolean>,
    onInspect: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val cardAccent = remember(habit.colorTag, colors.accent) {
        try {
            if (!habit.colorTag.isNullOrBlank()) Color(android.graphics.Color.parseColor(habit.colorTag)) else null
        } catch (_: Exception) { null }
    } ?: colors.accent

    val scheduleSummary = remember(habit) {
        val freq = if (habit.repeatDays.isEmpty() || habit.repeatDays.size == 7) "Every day" else "${habit.repeatDays.size}×/week"
        val rem = habit.reminderTimeMinutes?.let { m ->
            String.format(Locale.getDefault(), "%02d:%02d", m / 60, m % 60)
        }
        if (rem != null) "$freq · $rem" else freq
    }

    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")
    val resolvedWeek = remember(weeklyDots) {
        if (weeklyDots.size >= 7) weeklyDots.take(7) else weeklyDots + List(7 - weeklyDots.size) { false }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(colors.surface)
            .border(
                width = 0.75.dp,
                color = if (isDoneToday) cardAccent.copy(alpha = 0.55f) else colors.border.copy(alpha = 0.55f),
                shape = RoundedCornerShape(22.dp)
            )
            .formaPressEffect(targetScale = 0.985f) { onInspect() }
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Row 1: Frosted Squircle Icon + Title/Schedule + Single Flow Streak Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                cardAccent.copy(alpha = 0.25f),
                                cardAccent.copy(alpha = 0.12f)
                            )
                        )
                    )
                    .border(0.75.dp, cardAccent.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                FormaIcon(
                    iconKey = habit.icon,
                    contentDescription = habit.name,
                    tint = if (cardAccent == colors.accent) colors.readableAccent else cardAccent,
                    modifier = Modifier.size(21.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.name,
                    style = FormaTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary,
                    fontSize = 16.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = scheduleSummary,
                    color = colors.textSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Single clean Streak status pill
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        when {
                            isDoneToday -> cardAccent
                            streakCount > 0 -> colors.accentSoft
                            else -> colors.surfaceVariant.copy(alpha = 0.7f)
                        }
                    )
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isDoneToday) {
                    val donePillInk = if (cardAccent.luminance() > 0.42f) Color(0xFF1A2416) else Color.White
                    Icon(Icons.Rounded.Check, contentDescription = null, tint = donePillInk, modifier = Modifier.size(12.dp))
                    Text(
                        text = if (streakCount > 0) "${streakCount}d" else "Done",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = donePillInk,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                } else {
                    Text(
                        text = if (streakCount > 0) "${streakCount}d streak" else "Ready",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        color = if (streakCount > 0) colors.readableAccent else colors.textTertiary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Row 2: Clean 7-Day Weekly Sea-Glass Strip (M T W T F S S)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            resolvedWeek.forEachIndexed { idx, done ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .then(
                                if (done) {
                                    Modifier
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(cardAccent, cardAccent.copy(alpha = 0.76f))
                                            )
                                        )
                                        .border(
                                            0.5.dp,
                                            Color.White.copy(alpha = if (colors.isDark) 0.18f else 0.45f),
                                            RoundedCornerShape(5.dp)
                                        )
                                } else {
                                    Modifier.background(colors.border.copy(alpha = if (colors.isDark) 0.42f else 0.55f))
                                }
                            )
                    )
                    Text(
                        text = dayLetters[idx],
                        color = if (done) colors.textSecondary else colors.textTertiary,
                        fontWeight = if (done) FontWeight.Bold else FontWeight.Medium,
                        fontSize = 9.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyHabitsState(
    isArchivedView: Boolean,
    onCreateHabit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(colors.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isArchivedView) Icons.Rounded.Archive else Icons.Rounded.Spa,
                contentDescription = null,
                tint = colors.readableAccent,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = if (isArchivedView) "No archived habits" else "A quiet clean slate",
            style = FormaTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = if (isArchivedView) "Archived habits rest peacefully here." else "Create one small daily habit to place your first piece.",
            style = FormaTheme.typography.bodyMedium,
            color = colors.textSecondary,
            textAlign = TextAlign.Center
        )

        if (!isArchivedView) {
            Spacer(modifier = Modifier.height(20.dp))
            FormaButton(
                text = "+ New Habit",
                onClick = onCreateHabit,
                style = FormaButtonStyle.PRIMARY
            )
        }
    }
}
