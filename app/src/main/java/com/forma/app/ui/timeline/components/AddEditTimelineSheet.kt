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
    // for Build habits, use user-chosen color or colors.accent.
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

    val replacementHabitName = remember(uiState.replacementHabitId, uiState.availableHabits) {
        uiState.availableHabits.find { it.id == uiState.replacementHabitId }?.name
    }

    val taskSuggestions = listOf(
        Pair("Deep Work Block", "code"),
        Pair("Inbox Zero Sprint", "mail"),
        Pair("Weekly Review", "target"),
        Pair("Client Proposal", "edit"),
        Pair("Workout Session", "workout"),
        Pair("Study Session", "book")
    )

    FormaBottomSheet(
        onDismissRequest = onDismiss,
        title = if (uiState.isEditMode) {
            when {
                uiState.creationType == CreationType.TASK -> "Edit Task"
                uiState.isNegative -> "Edit Clean Streak"
                else -> "Edit Ritual"
            }
        } else {
            when {
                uiState.creationType == CreationType.TASK -> "New Task"
                uiState.isNegative -> "Break Bad Habit"
                else -> "New Ritual"
            }
        },
        subtitle = when {
            uiState.creationType == CreationType.TASK -> "Focused single-day block & checklist"
            uiState.isNegative -> "Clean streak tracking & urge deflection"
            else -> "Daily rhythm & mindful consistency"
        },
        trailingAction = null
    ) {
        // 1. Three-option segmented choice: "Build" / "Break" / "Task" with animated sliding indicator
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.55f))
                .border(1.dp, colors.border.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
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

            // Animated sliding indicator pill
            Box(
                modifier = Modifier
                    .offset(x = indicatorOffset)
                    .width(segmentWidth)
                    .height(38.dp)
                    .clip(RoundedCornerShape(19.dp))
                    .background(animatedAccent)
            )

            Row(modifier = Modifier.fillMaxSize()) {
                // Build tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .formaPressEffect(targetScale = 0.96f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setCreationType(CreationType.HABIT)
                            viewModel.setIsNegative(false)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val isSelected = selectedIndex == 0
                    val contentColor = if (isSelected) {
                        if (animatedAccent.luminance() > 0.55f) Color(0xFF111111) else Color.White
                    } else colors.textSecondary
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Spa,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Build",
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            fontSize = 12.sp
                        )
                    }
                }

                // Break tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .formaPressEffect(targetScale = 0.96f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setCreationType(CreationType.HABIT)
                            viewModel.setIsNegative(true)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val isSelected = selectedIndex == 1
                    val contentColor = if (isSelected) {
                        if (animatedAccent.luminance() > 0.55f) Color(0xFF111111) else Color.White
                    } else colors.textSecondary
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Break",
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            fontSize = 12.sp
                        )
                    }
                }

                // Task tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(19.dp))
                        .formaPressEffect(targetScale = 0.96f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            viewModel.setCreationType(CreationType.TASK)
                            viewModel.setIsNegative(false)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    val isSelected = selectedIndex == 2
                    val contentColor = if (isSelected) {
                        if (animatedAccent.luminance() > 0.55f) Color(0xFF111111) else Color.White
                    } else colors.textSecondary
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Task",
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 2. Live Habit / Task Card Preview
        HabitPreviewCard(
            title = uiState.title,
            icon = uiState.icon,
            accentColor = animatedAccent,
            isNegative = uiState.isNegative,
            isTask = uiState.creationType == CreationType.TASK,
            startTime = if (uiState.creationType == CreationType.TASK) uiState.startTime else null,
            endTime = if (uiState.creationType == CreationType.TASK) uiState.endTime else null,
            repeatDays = uiState.repeatDays,
            hasReminder = uiState.hasReminder,
            reminderHour = uiState.reminderHour,
            reminderMinute = uiState.reminderMinute,
            quitTimestamp = uiState.quitTimestamp,
            triggerNotes = uiState.triggerNotes,
            replacementHabitName = replacementHabitName
        )

        Spacer(modifier = Modifier.height(14.dp))

        // 3. Name, Icon & Color Card
        var isTitleFocused by remember { mutableStateOf(false) }
        val cardBorderColor by animateColorAsState(
            targetValue = if (isTitleFocused) animatedAccent.copy(alpha = 0.7f) else colors.border.copy(alpha = 0.55f),
            label = "card_border"
        )
        val cardBorderWidth by animateDpAsState(
            targetValue = if (isTitleFocused) 1.5.dp else 1.dp,
            label = "card_border_w"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(colors.surface)
                .border(cardBorderWidth, cardBorderColor, RoundedCornerShape(22.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Icon selector squircle (touch target >= 48dp)
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(animatedAccent.copy(alpha = 0.16f))
                            .border(1.5.dp, animatedAccent.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
                            .formaPressEffect(targetScale = 0.92f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                showIconPicker = true
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        FormaIcon(
                            iconKey = uiState.icon,
                            contentDescription = "Select Icon",
                            tint = animatedAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Title Input Field Box (52dp height matching icon selector)
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.surfaceVariant.copy(alpha = 0.45f))
                            .border(
                                1.dp,
                                if (isTitleFocused) animatedAccent.copy(alpha = 0.6f) else colors.border.copy(alpha = 0.35f),
                                RoundedCornerShape(16.dp)
                            )
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BasicTextField(
                            value = uiState.title,
                            onValueChange = { viewModel.setTitle(it) },
                            singleLine = true,
                            cursorBrush = SolidColor(animatedAccent),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Next
                            ),
                            textStyle = FormaTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.sp,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                color = colors.textPrimary,
                                lineHeight = 20.sp
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { isTitleFocused = it.isFocused },
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (uiState.title.isEmpty()) {
                                        Text(
                                            text = if (uiState.isNegative) "e.g. Zero Sugar, Quit Vaping..." else "Name your daily habit...",
                                            style = FormaTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Normal,
                                                fontSize = 15.sp,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                                lineHeight = 20.sp
                                            ),
                                            color = colors.textTertiary
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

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
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear text",
                                    tint = colors.textTertiary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Color Swatches
                Text(
                    text = "COLOR ACCENT",
                    style = FormaTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = animatedAccent,
                    letterSpacing = 1.sp,
                    fontSize = 10.sp
                )
                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val isThemePicked = uiState.colorTag.isNullOrBlank()
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(if (uiState.isNegative) colors.accentMuted else colors.accent)
                            .border(
                                width = if (isThemePicked) 2.5.dp else 1.dp,
                                color = if (isThemePicked) colors.textPrimary else colors.accent.copy(alpha = 0.4f),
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
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }

                    ZenColorPalette.forEach { swatch ->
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
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Quick Suggestions Horizontal Row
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
                    tintColor = animatedAccent,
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
                        contentDescription = "Delete ritual",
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
                    "Begin Clean Streak"
                } else {
                    "Commit Ritual"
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

    // Delete Confirmation Dialog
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
                        else -> "Delete Ritual?"
                    },
                    style = FormaTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to remove '${uiState.title}'? This will delete associated history and reminders from your sanctuary.",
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

    // Icon & Color Picker Dialog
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
