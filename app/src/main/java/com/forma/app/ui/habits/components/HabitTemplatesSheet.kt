package com.forma.app.ui.habits.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaButton
import com.forma.app.core.designsystem.component.FormaButtonStyle
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.Habit
import com.forma.app.domain.model.HabitTemplate
import com.forma.app.domain.model.HabitTemplateCategory

enum class TemplateMode {
    BUILD,
    BREAK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitTemplatesSheet(
    onAddHabit: (Habit) -> Unit,
    onDismiss: () -> Unit,
    isPro: Boolean = false,
    onOpenPaywall: (() -> Unit)? = null
) {
    val colors = FormaTheme.colors
    val haptics = LocalHapticFeedback.current
    val focusManager = LocalFocusManager.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var selectedMode by remember { mutableStateOf(TemplateMode.BUILD) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedBuildCategory by remember { mutableStateOf<HabitTemplateCategory?>(null) }
    var selectedBreakTag by remember { mutableStateOf<String?>(null) }
    val addedTemplateIds = remember { mutableStateMapOf<String, Boolean>() }

    // Dynamic mode-driven accent
    val targetAccent = if (selectedMode == TemplateMode.BREAK) {
        Color(0xFFC06C52) // Protective calm terracotta/shielding tone
    } else {
        colors.accent
    }

    val animatedAccent by animateColorAsState(
        targetValue = targetAccent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "template_accent"
    )

    // Filter templates based on mode, category/tag, and search query
    val allTemplates = remember { HabitTemplate.CURATED_TEMPLATES }
    val buildTemplates = remember(allTemplates) { allTemplates.filter { !it.isNegative } }
    val breakTemplates = remember(allTemplates) { allTemplates.filter { it.isNegative } }

    val filteredTemplates = remember(selectedMode, selectedBuildCategory, selectedBreakTag, searchQuery) {
        val baseList = if (selectedMode == TemplateMode.BUILD) {
            if (selectedBuildCategory == null) buildTemplates else buildTemplates.filter { it.category == selectedBuildCategory }
        } else {
            if (selectedBreakTag == null) {
                breakTemplates
            } else {
                breakTemplates.filter { template ->
                    when (selectedBreakTag) {
                        "Substances" -> template.id in listOf("break_smoke_vape", "break_alcohol")
                        "Digital" -> template.id == "break_doomscrolling"
                        "Diet" -> template.id == "break_sugar"
                        "Sleep" -> template.id == "break_snooze"
                        "Financial" -> template.id == "break_impulse_spending"
                        else -> true
                    }
                }
            }
        }

        if (searchQuery.isBlank()) {
            baseList
        } else {
            val query = searchQuery.trim().lowercase()
            baseList.filter { item ->
                item.title.lowercase().contains(query) ||
                        item.description.lowercase().contains(query) ||
                        item.simpleBenefit.lowercase().contains(query) ||
                        (item.triggerContext?.lowercase()?.contains(query) == true) ||
                        (item.stackedCueText?.lowercase()?.contains(query) == true) ||
                        item.subtasks.any { it.title.lowercase().contains(query) }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.surface,
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 10.dp, bottom = 4.dp)
                    .width(44.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(colors.border)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            // ── Top Header ───────────────────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "PRO SANCTUARY LIBRARY",
                            style = FormaTheme.typography.labelSmall.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                letterSpacing = 1.4.sp
                            ),
                            fontWeight = FontWeight.Bold,
                            color = animatedAccent,
                            fontSize = 10.sp
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(animatedAccent.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "PRO",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = FontWeight.Black,
                                color = animatedAccent,
                                fontSize = 9.sp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Curated Rituals & Cessation",
                        style = FormaTheme.typography.titleMedium.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 20.sp,
                        letterSpacing = (-0.4).sp
                    )
                }

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant.copy(alpha = 0.8f))
                        .formaPressEffect(targetScale = 0.92f) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── 1. Fluid Build / Break Segmented Control ──────────────────
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, colors.border.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
                    .padding(3.dp)
            ) {
                val segmentWidth = maxWidth / 2
                val indicatorOffset by animateDpAsState(
                    targetValue = if (selectedMode == TemplateMode.BREAK) segmentWidth else 0.dp,
                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow, dampingRatio = Spring.DampingRatioLowBouncy),
                    label = "template_indicator"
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
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedMode = TemplateMode.BUILD
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val isSelected = selectedMode == TemplateMode.BUILD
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Build Rituals (${buildTemplates.size})",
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
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedMode = TemplateMode.BREAK
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        val isSelected = selectedMode == TemplateMode.BREAK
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Break Habits (${breakTemplates.size})",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentColor,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── 2. Minimalist Search Bar ─────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .height(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.45f))
                    .border(1.dp, colors.border.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = "Search",
                    tint = colors.textTertiary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = FormaTheme.typography.bodyMedium.copy(
                        color = colors.textPrimary,
                        fontSize = 13.sp
                    ),
                    cursorBrush = SolidColor(animatedAccent),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    decorationBox = { innerTextField ->
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = if (selectedMode == TemplateMode.BUILD) "Search rituals, cues, benefits..." else "Search habits, triggers, shields...",
                                style = FormaTheme.typography.bodyMedium,
                                color = colors.textTertiary,
                                fontSize = 13.sp
                            )
                        }
                        innerTextField()
                    },
                    modifier = Modifier.weight(1f)
                )
                if (searchQuery.isNotEmpty()) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(colors.surfaceVariant)
                            .clickable { searchQuery = "" },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Clear search",
                            tint = colors.textSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ── 3. Category Filter Chips ─────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedMode == TemplateMode.BUILD) {
                    // "All" chip
                    val isAllSelected = selectedBuildCategory == null
                    CategoryFilterBubble(
                        label = "All (${buildTemplates.size})",
                        isSelected = isAllSelected,
                        accentColor = animatedAccent,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedBuildCategory = null
                        }
                    )

                    // Categories
                    listOf(
                        HabitTemplateCategory.ESSENTIALS to "Essentials (4)",
                        HabitTemplateCategory.HEALTH_BODY to "Health & Body (4)",
                        HabitTemplateCategory.FOCUS_WORK to "Focus & Work (2)",
                        HabitTemplateCategory.MIND_REST to "Mind & Rest (3)"
                    ).forEach { (cat, label) ->
                        val isSelected = selectedBuildCategory == cat
                        CategoryFilterBubble(
                            label = label,
                            isSelected = isSelected,
                            accentColor = animatedAccent,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedBuildCategory = cat
                            }
                        )
                    }
                } else {
                    // Break categories
                    val isAllSelected = selectedBreakTag == null
                    CategoryFilterBubble(
                        label = "All (${breakTemplates.size})",
                        isSelected = isAllSelected,
                        accentColor = animatedAccent,
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            selectedBreakTag = null
                        }
                    )

                    listOf(
                        "Substances" to "Substances (2)",
                        "Digital" to "Digital Detox (1)",
                        "Diet" to "Diet & Sugar (1)",
                        "Sleep" to "Sleep & Rest (1)",
                        "Financial" to "Financial (1)"
                    ).forEach { (tag, label) ->
                        val isSelected = selectedBreakTag == tag
                        CategoryFilterBubble(
                            label = label,
                            isSelected = isSelected,
                            accentColor = animatedAccent,
                            onClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedBreakTag = tag
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // ── 4. Templates List or Empty State ─────────────────────────
            if (filteredTemplates.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (selectedMode == TemplateMode.BUILD) Icons.Rounded.Spa else Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = colors.textTertiary,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Text(
                            text = "No matching routines found",
                            style = FormaTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Try searching for a different keyword or reset filters to browse the library.",
                            style = FormaTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        FormaButton(
                            text = "Reset Search & Filters",
                            onClick = {
                                searchQuery = ""
                                selectedBuildCategory = null
                                selectedBreakTag = null
                            },
                            style = FormaButtonStyle.OUTLINE
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = filteredTemplates,
                        key = { it.id }
                    ) { template ->
                        val isAdded = addedTemplateIds[template.id] == true
                        val cardAccent = if (template.isNegative) {
                            Color(0xFFC06C52)
                        } else {
                            try {
                                Color(android.graphics.Color.parseColor(template.colorTag))
                            } catch (_: Exception) {
                                colors.accent
                            }
                        }

                        TemplateCard(
                            template = template,
                            accentColor = cardAccent,
                            isAdded = isAdded,
                            isProUser = isPro,
                            onOpenPaywall = onOpenPaywall,
                            onAdd = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                addedTemplateIds[template.id] = true
                                onAddHabit(template.toHabit())
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
private fun CategoryFilterBubble(
    label: String,
    isSelected: Boolean,
    accentColor: Color,
    onClick: () -> Unit
) {
    val colors = FormaTheme.colors
    val bg by animateColorAsState(
        targetValue = if (isSelected) accentColor else colors.surfaceVariant.copy(alpha = 0.6f),
        label = "filter_chip_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (isSelected) {
            if (accentColor.luminance() > 0.55f) Color(0xFF111111) else Color.White
        } else colors.textSecondary,
        label = "filter_chip_fg"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .border(
                1.dp,
                if (isSelected) accentColor else colors.border.copy(alpha = 0.35f),
                RoundedCornerShape(12.dp)
            )
            .formaPressEffect(targetScale = 0.94f, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = FormaTheme.typography.labelSmall.copy(
                platformStyle = PlatformTextStyle(includeFontPadding = false)
            ),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = fg,
            fontSize = 11.5.sp
        )
    }
}

@Composable
private fun TemplateCard(
    template: HabitTemplate,
    accentColor: Color,
    isAdded: Boolean,
    isProUser: Boolean,
    onOpenPaywall: (() -> Unit)?,
    onAdd: () -> Unit
) {
    val colors = FormaTheme.colors
    val isLocked = template.isPro && !isProUser
    val goldPro = Color(0xFFD4AF37)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(colors.surface)
            .border(
                width = if (isAdded || isLocked) 1.5.dp else 1.dp,
                color = when {
                    isAdded -> accentColor.copy(alpha = 0.65f)
                    isLocked -> goldPro.copy(alpha = 0.45f)
                    else -> colors.border.copy(alpha = 0.55f)
                },
                shape = RoundedCornerShape(20.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            // ── Top Header Row ───────────────────────────────────────────
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    // Icon squircle
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isLocked) goldPro.copy(alpha = 0.12f) else accentColor.copy(alpha = 0.14f))
                            .border(1.dp, if (isLocked) goldPro.copy(alpha = 0.35f) else accentColor.copy(alpha = 0.35f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        FormaIcon(
                            iconKey = template.icon,
                            contentDescription = template.title,
                            tint = if (isLocked) goldPro else accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = template.title,
                                style = FormaTheme.typography.titleMedium.copy(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                fontWeight = FontWeight.Bold,
                                color = colors.textPrimary,
                                fontSize = 15.sp,
                                lineHeight = 19.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (template.isPro) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(goldPro.copy(alpha = 0.18f))
                                        .border(0.5.dp, goldPro.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "PRO",
                                        style = FormaTheme.typography.labelSmall.copy(
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        fontWeight = FontWeight.ExtraBold,
                                        color = goldPro,
                                        fontSize = 8.5.sp
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (template.isNegative) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accentColor.copy(alpha = 0.18f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "BREAK HABIT",
                                        style = FormaTheme.typography.labelSmall.copy(
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        fontSize = 9.sp
                                    )
                                }
                            } else {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(accentColor.copy(alpha = 0.14f))
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = template.timeOfDay.displayName.uppercase(),
                                        style = FormaTheme.typography.labelSmall.copy(
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = accentColor,
                                        fontSize = 9.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "${template.durationMinutes} min",
                                    style = FormaTheme.typography.labelSmall.copy(
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    ),
                                    color = colors.textTertiary,
                                    fontSize = 10.5.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Tactile Action Button (touch target >= 48dp)
                val buttonContentColor = when {
                    isLocked -> goldPro
                    isAdded -> if (accentColor.luminance() > 0.55f) Color(0xFF111111) else Color.White
                    else -> accentColor
                }

                Box(
                    modifier = Modifier
                        .height(36.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            when {
                                isLocked -> goldPro.copy(alpha = 0.14f)
                                isAdded -> accentColor
                                else -> accentColor.copy(alpha = 0.14f)
                            }
                        )
                        .border(
                            1.dp,
                            if (isLocked) goldPro.copy(alpha = 0.7f) else accentColor,
                            RoundedCornerShape(12.dp)
                        )
                        .formaPressEffect(targetScale = 0.92f) {
                            if (isLocked) {
                                onOpenPaywall?.invoke()
                            } else if (!isAdded) {
                                onAdd()
                            }
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = when {
                                isLocked -> Icons.Rounded.Lock
                                isAdded -> Icons.Rounded.Check
                                template.isNegative -> Icons.Rounded.Shield
                                else -> Icons.Rounded.Add
                            },
                            contentDescription = null,
                            tint = buttonContentColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = when {
                                isLocked -> "Unlock"
                                isAdded && template.isNegative -> "Protected"
                                isAdded -> "Added"
                                template.isNegative -> "Protect"
                                else -> "Add"
                            },
                            style = FormaTheme.typography.labelMedium.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            fontWeight = FontWeight.Bold,
                            color = buttonContentColor,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // ── Context / Cue Pill ───────────────────────────────────────
            val contextNote = if (template.isNegative) template.triggerContext else template.stackedCueText
            if (!contextNote.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.45f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (template.isNegative) "Trigger: " else "Habit Cue: ",
                            style = FormaTheme.typography.labelSmall.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            fontWeight = FontWeight.Bold,
                            color = if (template.isNegative) accentColor else colors.textPrimary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = contextNote,
                            style = FormaTheme.typography.bodySmall.copy(
                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                            ),
                            color = colors.textSecondary,
                            fontSize = 11.sp,
                            maxLines = 1
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Description
            Text(
                text = template.description,
                style = FormaTheme.typography.bodySmall.copy(
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeight = 16.sp
                ),
                color = colors.textSecondary,
                fontSize = 12.sp
            )

            // ── Micro-steps / Craving Shields Checklist ───────────────────
            if (template.subtasks.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.5f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    template.subtasks.forEach { sub ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = sub.title,
                                style = FormaTheme.typography.bodySmall.copy(
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                ),
                                fontSize = 11.5.sp,
                                color = colors.textSecondary
                            )
                        }
                    }
                }
            }

            // ── Neurobiology & Benefit ("Why It Works") ──────────────────
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(accentColor.copy(alpha = 0.08f))
                    .border(0.5.dp, accentColor.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (template.isNegative) Icons.Rounded.Shield else Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = template.simpleBenefit,
                        style = FormaTheme.typography.labelSmall.copy(
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        color = colors.textSecondary,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}
