package com.forma.app.ui.timeline.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaBottomSheet
import com.forma.app.core.designsystem.component.FormaButton
import com.forma.app.core.designsystem.component.FormaButtonStyle
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.ui.timeline.AddEditTimelineEvent
import com.forma.app.ui.timeline.AddEditTimelineViewModel
import com.forma.app.ui.timeline.CreationType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditTimelineSheet(
    itemId: String? = null,
    selectedDate: String? = null,
    initialCreationType: CreationType? = null,
    initialNegative: Boolean = false,
    onDismiss: () -> Unit,
    viewModel: AddEditTimelineViewModel = hiltViewModel()
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(itemId, selectedDate) {
        viewModel.initialize(itemId, selectedDate)
        if (initialCreationType != null && itemId == null) {
            viewModel.setCreationType(initialCreationType)
        }
        if (initialNegative && itemId == null) {
            viewModel.setIsNegative(true)
        }
    }

    var showIconPicker by remember { mutableStateOf(false) }
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    // Dynamic accent color: for Break habits, use the calm palette muted tone colors.accentMuted;
    // for Build habits, use user-chosen color or colors.accent (#A8C686).
    val customPickedColor = if (!uiState.colorTag.isNullOrBlank()) {
        try {
            Color(android.graphics.Color.parseColor(uiState.colorTag))
        } catch (_: Exception) {
            null
        }
    } else null

    val targetAccent = when {
        uiState.creationType == CreationType.TASK -> customPickedColor ?: colors.accent
        uiState.isNegative -> customPickedColor ?: colors.accentMuted
        else -> customPickedColor ?: colors.accent
    }

    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "sheet_accent"
    )
    val inkAccent = remember(animatedAccent, colors.isDark) {
        if (!colors.isDark && animatedAccent.luminance() > 0.42f) Color(0xFF527038) else animatedAccent
    }
    val onAccentInk = remember(animatedAccent) {
        if (animatedAccent.luminance() > 0.42f) Color(0xFF1A2416) else Color.White
    }

    LaunchedEffect(Unit) {
        viewModel.eventFlow.collect { event ->
            when (event) {
                is AddEditTimelineEvent.Saved, is AddEditTimelineEvent.Deleted -> onDismiss()
                is AddEditTimelineEvent.ShowToast -> {
                    android.widget.Toast.makeText(context, event.message, android.widget.Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    val buildSuggestions = listOf(
        Pair("Daily Hydration", "water"),
        Pair("Read 20 Pages", "book"),
        Pair("Morning Sun & Walk", "sun"),
        Pair("Meditation & Breath", "zen"),
        Pair("Deep Code Sprint", "code"),
        Pair("Evening Reflection", "edit")
    )

    val breakSuggestions = listOf(
        Pair("Smoke & Vape Free", "smoke"),
        Pair("Zero Alcohol", "alcohol"),
        Pair("No Screen Before Bed", "phone"),
        Pair("Zero Added Sugar", "sugar"),
        Pair("No Impulse Spending", "spend"),
        Pair("Stop Nail Biting", "nail")
    )

    val taskSuggestions = listOf(
        Pair("Deep Work Block", "code"),
        Pair("Inbox Zero Sprint", "mail"),
        Pair("Weekly Review", "target"),
        Pair("Client Proposal", "edit"),
        Pair("Workout Session", "workout"),
        Pair("Study Session", "book")
    )

    val liveCadencePreview = remember(
        uiState.creationType,
        uiState.isNegative,
        uiState.startTime,
        uiState.endTime,
        uiState.repeatDays,
        uiState.hasReminder,
        uiState.reminderHour,
        uiState.reminderMinute,
        uiState.timeOfDay
    ) {
        when {
            uiState.creationType == CreationType.TASK ->
                "Today · ${uiState.startTime} – ${uiState.endTime}"
            uiState.isNegative -> "Continuous clean streak"
            else -> {
                val freq = when {
                    uiState.repeatDays.size == 7 || uiState.repeatDays.isEmpty() -> "Every day"
                    uiState.repeatDays.size == 5 && uiState.repeatDays.containsAll(listOf(1, 2, 3, 4, 5)) -> "Weekdays"
                    else -> "${uiState.repeatDays.size}×/week"
                }
                if (uiState.hasReminder) {
                    val timeStr = String.format(java.util.Locale.getDefault(), "%02d:%02d", uiState.reminderHour, uiState.reminderMinute)
                    "$freq · ${uiState.timeOfDay.displayName} · $timeStr"
                } else {
                    "$freq · ${uiState.timeOfDay.displayName}"
                }
            }
        }
    }

    FormaBottomSheet(
        onDismissRequest = onDismiss,
        title = if (uiState.isEditMode) {
            when {
                uiState.creationType == CreationType.TASK -> "Edit Task"
                uiState.isNegative -> "Edit Clean Streak"
                else -> "Edit Habit"
            }
        } else {
            when {
                uiState.creationType == CreationType.TASK -> "New Task"
                uiState.isNegative -> "Break Habit"
                else -> "New Habit"
            }
        },
        subtitle = liveCadencePreview,
        trailingAction = null
    ) {
        // 1. Sleek Frosted Type Switcher: Build / Break / Task
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(CircleShape)
                .background(colors.surfaceVariant.copy(alpha = 0.7f))
                .border(0.75.dp, colors.border.copy(alpha = 0.45f), CircleShape)
                .padding(3.dp)
        ) {
            val segmentWidth = maxWidth / 3
            val selectedIndex = when {
                uiState.creationType == CreationType.TASK -> 2
                uiState.isNegative -> 1
                else -> 0
            }
            val indicatorOffset by animateDpAsState(
                targetValue = segmentWidth * selectedIndex,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                label = "indicator_offset"
            )

            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .height(38.dp)
                    .clip(CircleShape)
                    .background(animatedAccent)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                listOf(
                    Triple(0, "Build", Icons.Rounded.Spa),
                    Triple(1, "Break", Icons.Rounded.Shield),
                    Triple(2, "Task", Icons.Rounded.CheckCircle)
                ).forEach { (idx, label, icon) ->
                    val isSelected = selectedIndex == idx
                    val contentColor = if (isSelected) onAccentInk else colors.textSecondary
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(CircleShape)
                            .formaPressEffect(targetScale = 0.96f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                when (idx) {
                                    0 -> {
                                        viewModel.setCreationType(CreationType.HABIT)
                                        viewModel.setIsNegative(false)
                                    }
                                    1 -> {
                                        viewModel.setCreationType(CreationType.HABIT)
                                        viewModel.setIsNegative(true)
                                    }
                                    else -> {
                                        viewModel.setCreationType(CreationType.TASK)
                                        viewModel.setIsNegative(false)
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(imageVector = icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(15.dp))
                            Text(
                                text = label,
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Unified Mosaik Hero Composer Card (Icon Squircle + Title + Palette Dots)
        var isTitleFocused by remember { mutableStateOf(false) }
        val cardBorderColor by animateColorAsState(
            targetValue = if (isTitleFocused) animatedAccent.copy(alpha = 0.85f) else colors.border.copy(alpha = 0.55f),
            label = "card_border"
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(colors.surface)
                .border(if (isTitleFocused) 1.5.dp else 0.75.dp, cardBorderColor, RoundedCornerShape(24.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Interactive Frosted Sea-Glass Emblem Badge with subtle edit pip
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .formaPressEffect(targetScale = 0.92f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showIconPicker = true
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    listOf(
                                        animatedAccent.copy(alpha = 0.28f),
                                        animatedAccent.copy(alpha = 0.14f)
                                    )
                                )
                            )
                            .border(1.1.dp, animatedAccent.copy(alpha = 0.5f), RoundedCornerShape(18.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaIcon(
                            iconKey = uiState.icon,
                            contentDescription = "Select Icon",
                            tint = inkAccent,
                            modifier = Modifier.size(27.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(animatedAccent)
                            .border(1.5.dp, colors.surface, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = onAccentInk,
                            modifier = Modifier.size(10.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    BasicTextField(
                        value = uiState.title,
                        onValueChange = { viewModel.setTitle(it) },
                        singleLine = true,
                        cursorBrush = SolidColor(inkAccent),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        textStyle = FormaTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                            color = colors.textPrimary,
                            lineHeight = 22.sp
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged { isTitleFocused = it.isFocused },
                        decorationBox = { innerTextField ->
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.CenterStart
                            ) {
                                if (uiState.title.isEmpty()) {
                                    Text(
                                        text = when {
                                            uiState.creationType == CreationType.TASK -> "Name your task..."
                                            uiState.isNegative -> "Habit to release..."
                                            else -> "Name your habit..."
                                        },
                                        style = FormaTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Medium,
                                            fontSize = 18.sp,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false),
                                            lineHeight = 22.sp
                                        ),
                                        color = colors.textTertiary
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Tap emblem to customize",
                        color = colors.textTertiary,
                        fontSize = 11.sp
                    )
                }

                AnimatedVisibility(
                    visible = uiState.title.isNotBlank(),
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    IconButton(
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setTitle("")
                        },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear",
                            tint = colors.textTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Hairline separator + Evenly Balanced Curated Swatches + Studio Trigger (Zero Clipped Edge Dots)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.6.dp)
                    .background(colors.border.copy(alpha = 0.35f))
            )

            val curatedToneIndices = listOf(0, 6, 7, 12, 15, 17)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isThemePicked = uiState.colorTag.isNullOrBlank()
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (uiState.isNegative) colors.accentMuted else colors.accent)
                        .border(
                            width = if (isThemePicked) 2.dp else 0.75.dp,
                            color = if (isThemePicked) colors.textPrimary else colors.border,
                            shape = CircleShape
                        )
                        .formaPressEffect(targetScale = 0.88f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setColorTag(null)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isThemePicked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Theme Accent",
                            tint = colors.onAccent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }

                curatedToneIndices.mapNotNull { ZenColorPalette.getOrNull(it) }.forEach { swatch ->
                    ColorSwatchBubble(
                        hex = swatch.first,
                        name = swatch.second,
                        isSelected = swatch.first.equals(uiState.colorTag, ignoreCase = true),
                        onSelect = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setColorTag(swatch.first)
                        }
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(colors.surfaceVariant.copy(alpha = 0.8f))
                        .border(0.75.dp, colors.border.copy(alpha = 0.55f), CircleShape)
                        .formaPressEffect(targetScale = 0.92f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            showIconPicker = true
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "More",
                        color = colors.textSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // 3. Compact Quick Ideas Strip
        val activeSuggestions = when {
            uiState.creationType == CreationType.TASK -> taskSuggestions
            uiState.isNegative -> breakSuggestions
            else -> buildSuggestions
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            activeSuggestions.forEach { suggestion ->
                SuggestionChipBubble(
                    title = suggestion.first,
                    icon = suggestion.second,
                    tintColor = inkAccent,
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        viewModel.setTitle(suggestion.first)
                        viewModel.setIcon(suggestion.second)
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 4. Mode-Specific Fields
        if (uiState.isNegative) {
            BreakHabitFields(
                accentColor = animatedAccent,
                quitTimestamp = uiState.quitTimestamp,
                onQuitTimestampChange = { viewModel.setQuitTimestamp(it) },
                triggerNotes = uiState.triggerNotes,
                onTriggerNotesChange = { viewModel.setTriggerNotes(it) },
                replacementHabitId = uiState.replacementHabitId,
                onReplacementHabitChange = { viewModel.setReplacementHabitId(it) },
                availableHabits = uiState.availableHabits,
                hasReminder = uiState.hasReminder,
                onHasReminderChange = { viewModel.setHasReminder(it) },
                reminderHour = uiState.reminderHour,
                reminderMinute = uiState.reminderMinute,
                onReminderTimeChange = { h, m -> viewModel.setReminderTime(h, m) },
                copingStrategies = uiState.subtasks,
                onAddCopingStrategy = { viewModel.addSubtask(it) },
                onToggleCopingStrategy = { viewModel.toggleSubtask(it) },
                onRemoveCopingStrategy = { viewModel.removeSubtask(it) }
            )
        } else if (uiState.creationType == CreationType.TASK) {
            TaskFields(
                accentColor = animatedAccent,
                date = uiState.date,
                onDateChange = { viewModel.setDate(it) },
                startTime = uiState.startTime,
                onStartTimeChange = { viewModel.setStartTime(it) },
                endTime = uiState.endTime,
                onEndTimeChange = { viewModel.setEndTime(it) },
                durationMinutes = uiState.durationMinutes,
                onDurationChange = { viewModel.setDuration(it) },
                subtasks = uiState.subtasks,
                onAddSubtask = { viewModel.addSubtask(it) },
                onToggleSubtask = { viewModel.toggleSubtask(it) },
                onRemoveSubtask = { viewModel.removeSubtask(it) }
            )
        } else {
            BuildHabitFields(
                accentColor = animatedAccent,
                timeOfDay = uiState.timeOfDay,
                onTimeOfDayChange = { viewModel.setTimeOfDay(it) },
                energyLevel = uiState.energyLevel,
                onEnergyLevelChange = { viewModel.setEnergyLevel(it) },
                repeatDays = uiState.repeatDays,
                onToggleRepeatDay = { viewModel.toggleRepeatDay(it) },
                onRecurrenceTypeChange = { viewModel.setRecurrenceType(it) },
                hasReminder = uiState.hasReminder,
                onHasReminderChange = { viewModel.setHasReminder(it) },
                reminderHour = uiState.reminderHour,
                reminderMinute = uiState.reminderMinute,
                onReminderTimeChange = { h, m -> viewModel.setReminderTime(h, m) },
                stackedCueText = uiState.stackedCueText,
                onStackedCueTextChange = { viewModel.setStackedCueText(it) },
                isWintering = uiState.isWintering,
                onWinteringChange = { viewModel.setIsWintering(it) },
                subtasks = uiState.subtasks,
                onAddSubtask = { viewModel.addSubtask(it) },
                onToggleSubtask = { viewModel.toggleSubtask(it) },
                onRemoveSubtask = { viewModel.removeSubtask(it) }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // 5. Action Buttons (Save, Delete, Cancel)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.isEditMode) {
                IconButton(
                    onClick = { showDeleteConfirmDialog = true },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete",
                        tint = colors.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            FormaButton(
                text = "Cancel",
                onClick = onDismiss,
                style = FormaButtonStyle.GHOST,
                modifier = Modifier.weight(1f)
            )

            FormaButton(
                text = if (uiState.isEditMode) {
                    "Save Changes"
                } else if (uiState.creationType == CreationType.TASK) {
                    "Create Task"
                } else if (uiState.isNegative) {
                    "Begin Clean"
                } else {
                    "Add Habit"
                },
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    viewModel.save()
                },
                enabled = uiState.title.isNotBlank(),
                style = FormaButtonStyle.PRIMARY,
                modifier = Modifier.weight(2f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }

    if (showDeleteConfirmDialog) {
        val destructiveColor = Color(0xFFB84A39)
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = when {
                        uiState.creationType == CreationType.TASK -> "Delete Task?"
                        uiState.isNegative -> "Delete Clean Streak?"
                        else -> "Delete Habit?"
                    },
                    style = FormaTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove '${uiState.title}'? This deletes associated history and reminders.",
                    style = FormaTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirmDialog = false
                        viewModel.delete()
                    }
                ) {
                    Text(
                        text = "Delete",
                        fontWeight = FontWeight.Bold,
                        color = destructiveColor
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary
                    )
                }
            }
        )
    }

    if (showIconPicker) {
        IconPickerDialog(
            selectedIcon = uiState.icon,
            selectedColor = uiState.colorTag,
            onIconSelected = { newIcon ->
                viewModel.setIcon(newIcon)
            },
            onColorSelected = { newColor ->
                viewModel.setColorTag(newColor)
            },
            onDismiss = { showIconPicker = false }
        )
    }
}

@Composable
private fun ColorSwatchBubble(
    hex: String,
    name: String,
    isSelected: Boolean,
    onSelect: () -> Unit
) {
    val colors = FormaTheme.colors
    val c = try { Color(android.graphics.Color.parseColor(hex)) } catch (_: Exception) { colors.accent }

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(c)
            .border(
                width = if (isSelected) 2.5.dp else 1.dp,
                color = if (isSelected) colors.textPrimary else c.copy(alpha = 0.4f),
                shape = CircleShape
            )
            .formaPressEffect(targetScale = 0.88f) {
                onSelect()
            },
        contentAlignment = Alignment.Center
    ) {
        if (isSelected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = name,
                tint = if (c.luminance() > 0.55f) Color(0xFF111111) else Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun SuggestionChipBubble(
    title: String,
    icon: String,
    tintColor: Color,
    onClick: () -> Unit
) {
    val colors = FormaTheme.colors
    Box(
        modifier = Modifier
            .height(34.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(colors.surface)
            .border(1.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
            .formaPressEffect(targetScale = 0.94f) {
                onClick()
            }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            FormaIcon(
                iconKey = icon,
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = colors.textSecondary,
                fontSize = 11.sp
            )
        }
    }
}
