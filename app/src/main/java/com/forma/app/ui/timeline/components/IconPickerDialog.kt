package com.forma.app.ui.timeline.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.icon.FormaIcons
import com.forma.app.core.designsystem.motion.formaPressEffect

/**
 * Zen Color Palette for tasks, rituals, and icons.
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
    Pair("#E07A5F", "Desert Sunset"),
    Pair("#4A6B82", "Slate Blue"),
    Pair("#2B5366", "Ocean Teal"),
    Pair("#3B5270", "Dusk Indigo"),
    Pair("#8377D1", "Lavender Mist"),
    Pair("#6B4B6E", "Wild Plum"),
    Pair("#495057", "Minimal Charcoal")
)

private val Categories = listOf(
    "All",
    "Break Habits",
    "Mindfulness",
    "Productivity",
    "Active",
    "Learning",
    "Lifestyle"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    val focusManager = LocalFocusManager.current

    var activeColorHex by remember { mutableStateOf(selectedColor) }
    var searchQuery by remember { mutableStateOf("") }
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

    // Filter icons based on category and search query
    val filteredIcons = remember(searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        FormaIcons.allIcons.filter { icon ->
            val matchesCategory = selectedCategory == "All" || icon.category.equals(selectedCategory, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                icon.label.lowercase().contains(q) ||
                icon.key.lowercase().contains(q) ||
                icon.keywords.lowercase().contains(q) ||
                icon.category.lowercase().contains(q)
            matchesCategory && matchesQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "ICON & AESTHETIC",
                        style = FormaTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.textTertiary,
                        letterSpacing = 1.2.sp,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Personalize Ritual",
                        style = FormaTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 20.sp
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.surfaceVariant.copy(alpha = 0.7f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close icon picker",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 1. Color Palette Selector Row
            Text(
                text = "CHOOSE COLOR TONE",
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textTertiary,
                letterSpacing = 1.2.sp,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Theme Default Accent Swatch
                val isThemePicked = activeColorHex.isNullOrBlank()
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                        .border(
                            width = if (isThemePicked) 2.5.dp else 1.dp,
                            color = if (isThemePicked) colors.textPrimary else colors.accent.copy(alpha = 0.5f),
                            shape = CircleShape
                        )
                        .formaPressEffect(targetScale = 0.88f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            activeColorHex = null
                            onColorSelected?.invoke(null)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (isThemePicked) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Theme Accent",
                            tint = colors.onAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                ZenColorPalette.forEach { (hex, name) ->
                    val c = try {
                        Color(android.graphics.Color.parseColor(hex))
                    } catch (_: Exception) {
                        colors.accent
                    }
                    val isPicked = hex.equals(activeColorHex, ignoreCase = true)

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(c)
                            .border(
                                width = if (isPicked) 2.5.dp else 1.dp,
                                color = if (isPicked) colors.textPrimary else c.copy(alpha = 0.5f),
                                shape = CircleShape
                            )
                            .formaPressEffect(targetScale = 0.88f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                activeColorHex = hex
                                onColorSelected?.invoke(hex)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        if (isPicked) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = name,
                                tint = if (c.luminance() > 0.55f) Color(0xFF111111) else Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Search Field
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(colors.surfaceVariant.copy(alpha = 0.6f))
                    .border(1.dp, colors.border.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "Search icon",
                        tint = colors.textTertiary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Box(modifier = Modifier.weight(1f)) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = "Search icons (e.g. smoke, water, focus)...",
                                style = FormaTheme.typography.bodyMedium,
                                color = colors.textTertiary,
                                fontSize = 14.sp
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            textStyle = FormaTheme.typography.bodyMedium.copy(
                                color = colors.textPrimary,
                                fontSize = 14.sp
                            ),
                            cursorBrush = SolidColor(activeColor),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { searchQuery = "" },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear search",
                                tint = colors.textSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Categories.forEach { category ->
                    val isSelected = selectedCategory == category
                    val chipBg by animateColorAsState(
                        targetValue = if (isSelected) activeColor else colors.surfaceVariant.copy(alpha = 0.5f),
                        label = "category_chip_bg"
                    )
                    val chipText = if (isSelected) {
                        if (activeColor.luminance() > 0.55f) Color(0xFF111111) else Color.White
                    } else colors.textSecondary

                    Box(
                        modifier = Modifier
                            .height(34.dp)
                            .clip(RoundedCornerShape(17.dp))
                            .background(chipBg)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) activeColor else colors.border.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(17.dp)
                            )
                            .formaPressEffect(targetScale = 0.94f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedCategory = category
                            }
                            .padding(horizontal = 14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category,
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = chipText,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 4. Icon Grid
            Text(
                text = "AVAILABLE EMBLEMS (${filteredIcons.size})",
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textTertiary,
                letterSpacing = 1.2.sp,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (filteredIcons.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No matching emblems found",
                        style = FormaTheme.typography.bodyMedium,
                        color = colors.textTertiary
                    )
                }
            } else {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val itemWidth = ((maxWidth - 24.dp) / 4).coerceAtLeast(64.dp)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        filteredIcons.forEach { iconMeta ->
                            val isSelected = selectedIcon.equals(iconMeta.key, ignoreCase = true)

                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier
                                    .width(itemWidth)
                                    .height(86.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (isSelected) activeColor.copy(alpha = 0.18f)
                                        else colors.surfaceVariant.copy(alpha = 0.45f)
                                    )
                                    .border(
                                        width = if (isSelected) 1.8.dp else 1.dp,
                                        color = if (isSelected) activeColor else colors.border.copy(alpha = 0.35f),
                                        shape = RoundedCornerShape(14.dp)
                                    )
                                    .formaPressEffect(targetScale = 0.92f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onIconSelected(iconMeta.key)
                                        onColorSelected?.invoke(activeColorHex)
                                        onDismiss()
                                    }
                                    .padding(horizontal = 4.dp, vertical = 6.dp)
                            ) {
                                Box(
                                    modifier = Modifier.size(38.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    FormaIcon(
                                        iconKey = iconMeta.key,
                                        contentDescription = iconMeta.label,
                                        tint = if (isSelected) activeColor else colors.textPrimary.copy(alpha = 0.85f),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = iconMeta.label,
                                    style = FormaTheme.typography.labelSmall,
                                    color = if (isSelected) activeColor else colors.textSecondary,
                                    fontSize = 10.sp,
                                    lineHeight = 12.sp,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
