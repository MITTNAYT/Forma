package com.forma.app.ui.timeline.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.icon.FormaIcons
import com.forma.app.core.designsystem.motion.formaPressEffect

/**
 * Curated Zen Color Palette for tasks, rituals, and emblems.
 */
val ZenColorPalette = listOf(
    Pair("#4E6542", "Matcha Green"),
    Pair("#637852", "Tea Leaf"),
    Pair("#8A9A86", "Sage"),
    Pair("#2D5A38", "Deep Pine"),
    Pair("#3D5A40", "Forest Emerald"),
    Pair("#556B2F", "Olive Grove"),
    Pair("#D4A373", "Warm Amber"),
    Pair("#C27D60", "Terracotta"),
    Pair("#C06C52", "Burned Clay"),
    Pair("#B5838D", "Dusty Rose"),
    Pair("#DDB892", "Warm Sand"),
    Pair("#E07A5F", "Sunset"),
    Pair("#4A6B82", "Slate Blue"),
    Pair("#2B5366", "Ocean Teal"),
    Pair("#3B5270", "Dusk Indigo"),
    Pair("#8377D1", "Lavender Mist"),
    Pair("#6B4B6E", "Wild Plum"),
    Pair("#495057", "Charcoal")
)

private val Categories = listOf(
    "All",
    "Mindfulness",
    "Productivity",
    "Active",
    "Learning",
    "Lifestyle",
    "Break Habits"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IconPickerDialog(
    selectedIcon: String,
    selectedColor: String? = null,
    onIconSelected: (String) -> Unit,
    onColorSelected: ((String?) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var draftIcon by remember { mutableStateOf(selectedIcon) }
    var activeColorHex by remember { mutableStateOf(selectedColor) }
    var selectedCategory by remember { mutableStateOf("All") }

    val activeColor = if (!activeColorHex.isNullOrBlank()) {
        try {
            Color(android.graphics.Color.parseColor(activeColorHex))
        } catch (_: Exception) {
            colors.accent
        }
    } else {
        colors.accent
    }
    val onAccentInk = if (activeColor.luminance() > 0.55f) Color(0xFF1A1F18) else Color.White
    val activeToneName = ZenColorPalette.firstOrNull { it.first.equals(activeColorHex, ignoreCase = true) }?.second
        ?: "Theme Accent"
    val draftMeta = remember(draftIcon) {
        FormaIcons.allIcons.firstOrNull { it.key.equals(draftIcon, ignoreCase = true) }
    }

    val filteredIcons = remember(selectedCategory) {
        FormaIcons.allIcons.filter { icon ->
            selectedCategory == "All" || icon.category.equals(selectedCategory, ignoreCase = true)
        }
    }

    // Include Theme Accent + 17 palette colors or 6-per-row balanced color grid (19 total -> 6+6+7 or theme + 17 = 18 -> 3 clean rows of 6!)
    val toneEntries = remember(colors.accent) {
        listOf(null to "Theme Accent") + ZenColorPalette.take(17)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Centered Header with Close on Left & Apply on Right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.55f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close emblem picker",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "EMBLEM & TONE",
                        style = FormaTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.readableAccent,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    )
                    Text(
                        text = "Personalize Ritual",
                        style = FormaTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 17.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(activeColor)
                        .formaPressEffect(targetScale = 0.94f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onIconSelected(draftIcon)
                            onColorSelected?.invoke(activeColorHex)
                            onDismiss()
                        }
                        .padding(horizontal = 15.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Apply",
                        fontWeight = FontWeight.Bold,
                        color = onAccentInk,
                        fontSize = 12.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Centered Live Preview Showcase Card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surface)
                    .border(1.dp, activeColor.copy(alpha = 0.38f), RoundedCornerShape(22.dp))
                    .padding(vertical = 14.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    activeColor.copy(alpha = 0.28f),
                                    activeColor.copy(alpha = 0.14f)
                                )
                            )
                        )
                        .border(1.25.dp, activeColor.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FormaIcon(
                        iconKey = draftIcon,
                        contentDescription = draftMeta?.label ?: draftIcon,
                        tint = if (!colors.isDark && activeColor.luminance() > 0.55f) Color(0xFF425932) else activeColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "${draftMeta?.label ?: "Emblem"} · $activeToneName",
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                    fontSize = 13.5.sp,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Symmetrically Centered Body (Color Tones + Categories + 4-Column Emblem Grid)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Balanced 6-per-row Symmetrical Color Palette Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "COLOR TONE",
                        color = colors.textTertiary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp,
                        letterSpacing = 1.2.sp,
                        textAlign = TextAlign.Center
                    )

                    toneEntries.chunked(6).forEach { rowEntries ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowEntries.forEach { (hex, _) ->
                                val c = if (hex == null) {
                                    colors.accent
                                } else {
                                    try {
                                        Color(android.graphics.Color.parseColor(hex))
                                    } catch (_: Exception) {
                                        colors.accent
                                    }
                                }
                                val isSelected = if (hex == null) {
                                    activeColorHex.isNullOrBlank()
                                } else {
                                    hex.equals(activeColorHex, ignoreCase = true)
                                }
                                ToneCircle(
                                    color = c,
                                    selected = isSelected,
                                    size = 34.dp,
                                    ringColor = colors.textPrimary,
                                    checkTint = if (hex == null) colors.onAccent else if (c.luminance() > 0.55f) Color(0xFF141414) else Color.White,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        activeColorHex = hex
                                        onColorSelected?.invoke(hex)
                                    }
                                )
                            }
                        }
                    }
                }

                // Centered Scrollable Category Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    Categories.forEach { category ->
                        val isSelected = selectedCategory == category
                        val chipBg by animateColorAsState(
                            targetValue = if (isSelected) activeColor else colors.surface,
                            label = "cat_$category"
                        )
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(chipBg)
                                .border(
                                    0.75.dp,
                                    if (isSelected) activeColor else colors.border.copy(alpha = 0.45f),
                                    CircleShape
                                )
                                .formaPressEffect(targetScale = 0.94f) {
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    selectedCategory = category
                                }
                                .padding(horizontal = 13.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = category,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) onAccentInk else colors.textSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                    }
                }

                // Symmetrically Balanced 4-Column Emblem Grid (equal weight per column, never left-aligned)
                val rows = filteredIcons.chunked(4)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    rows.forEach { rowIcons ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowIcons.forEach { iconMeta ->
                                val isSelected = draftIcon.equals(iconMeta.key, ignoreCase = true)
                                val iconInk = if (isSelected) {
                                    if (!colors.isDark && activeColor.luminance() > 0.55f) Color(0xFF425932) else activeColor
                                } else {
                                    colors.textPrimary
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(0.95f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .background(if (isSelected) activeColor.copy(alpha = 0.14f) else colors.surface)
                                        .border(
                                            width = if (isSelected) 1.5.dp else 0.75.dp,
                                            color = if (isSelected) activeColor else colors.border.copy(alpha = 0.45f),
                                            shape = RoundedCornerShape(18.dp)
                                        )
                                        .formaPressEffect(targetScale = 0.93f) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            draftIcon = iconMeta.key
                                            onIconSelected(iconMeta.key)
                                        }
                                        .padding(horizontal = 6.dp, vertical = 8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(
                                                if (isSelected) activeColor.copy(alpha = 0.2f)
                                                else colors.surfaceVariant.copy(alpha = 0.7f)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        FormaIcon(
                                            iconKey = iconMeta.key,
                                            contentDescription = iconMeta.label,
                                            tint = iconInk,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = iconMeta.label,
                                        color = if (isSelected) colors.textPrimary else colors.textSecondary,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                            repeat(4 - rowIcons.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ToneCircle(
    color: Color,
    selected: Boolean,
    size: androidx.compose.ui.unit.Dp,
    ringColor: Color,
    checkTint: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .border(
                width = if (selected) 2.dp else 0.75.dp,
                color = if (selected) ringColor else color.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .formaPressEffect(targetScale = 0.88f) { onClick() },
        contentAlignment = Alignment.Center
    ) {
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = null,
                tint = checkTint,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
