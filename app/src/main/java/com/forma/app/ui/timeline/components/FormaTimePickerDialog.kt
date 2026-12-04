package com.forma.app.ui.timeline.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.formaPressEffect
import java.util.Locale

private val TimePresets = listOf(
    Triple("07:00", 7, 0),
    Triple("09:00", 9, 0),
    Triple("12:30", 12, 30),
    Triple("18:00", 18, 0),
    Triple("21:00", 21, 0)
)

/**
 * Centered architectural Time Picker unique to Forma:
 * Tactile hour & minute stepper tiles paired with period indicator and quick rhythm presets.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FormaTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    accentColor: Color,
    title: String = "Select Time",
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    var hour by remember { mutableIntStateOf(initialHour.coerceIn(0, 23)) }
    var minute by remember { mutableIntStateOf(initialMinute.coerceIn(0, 59)) }
    var minuteStep by remember { mutableIntStateOf(5) }
    var fineMode by remember { mutableStateOf(false) }

    val onAccentInk = if (accentColor.luminance() > 0.55f) Color(0xFF1A1F18) else Color.White
    val readableAccent = if (!colors.isDark && accentColor.luminance() > 0.44f) Color(0xFF4F6B38) else accentColor

    val periodLabel = when (hour) {
        in 5..11 -> "Morning Anchor"
        in 12..16 -> "Afternoon Flow"
        in 17..20 -> "Evening Ritual"
        else -> "Night Wind-Down"
    }

    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(28.dp))
                .background(colors.surface)
                .border(1.dp, colors.border.copy(alpha = 0.7f), RoundedCornerShape(28.dp))
                .padding(horizontal = 22.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title.uppercase(Locale.getDefault()),
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = readableAccent,
                letterSpacing = 1.4.sp,
                fontSize = 10.5.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.14f))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = periodLabel,
                    fontWeight = FontWeight.SemiBold,
                    color = readableAccent,
                    fontSize = 11.5.sp
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Centered Tactile Hour : Minute Drum Steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TimeDrumColumn(
                    value = hour,
                    label = "HOUR",
                    accentColor = accentColor,
                    readableAccent = readableAccent,
                    onIncrement = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        hour = (hour + 1) % 24
                    },
                    onDecrement = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        hour = (hour + 23) % 24
                    }
                )

                Text(
                    text = ":",
                    style = FormaTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                    fontWeight = FontWeight.Bold,
                    color = readableAccent,
                    fontSize = 36.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )

                TimeDrumColumn(
                    value = minute,
                    label = if (fineMode) "MIN (1m)" else "MIN (5m)",
                    accentColor = accentColor,
                    readableAccent = readableAccent,
                    onTileClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        fineMode = !fineMode
                        minuteStep = if (fineMode) 1 else 5
                    },
                    onIncrement = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        minute = (minute + minuteStep) % 60
                    },
                    onDecrement = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        minute = (minute + 60 - minuteStep) % 60
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Centered Quick Rhythm Presets
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TimePresets.forEach { (label, pHour, pMin) ->
                    val isPresetActive = hour == pHour && minute == pMin
                    val chipBg by animateColorAsState(
                        targetValue = if (isPresetActive) accentColor else colors.surfaceVariant.copy(alpha = 0.65f),
                        label = "preset_bg_$label"
                    )
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(chipBg)
                            .border(
                                0.75.dp,
                                if (isPresetActive) accentColor else colors.border.copy(alpha = 0.45f),
                                CircleShape
                            )
                            .formaPressEffect(targetScale = 0.94f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                hour = pHour
                                minute = pMin
                            }
                            .padding(horizontal = 11.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            fontWeight = if (isPresetActive) FontWeight.Bold else FontWeight.Medium,
                            color = if (isPresetActive) onAccentInk else colors.textSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Centered Confirm / Cancel Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.surfaceVariant.copy(alpha = 0.7f))
                        .formaPressEffect(targetScale = 0.95f) { onDismiss() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Cancel",
                        fontWeight = FontWeight.SemiBold,
                        color = colors.textSecondary,
                        fontSize = 14.sp
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(46.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accentColor)
                        .formaPressEffect(targetScale = 0.95f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onConfirm(hour, minute)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Set Time",
                        fontWeight = FontWeight.Bold,
                        color = onAccentInk,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TimeDrumColumn(
    value: Int,
    label: String,
    accentColor: Color,
    readableAccent: Color,
    onTileClick: (() -> Unit)? = null,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val colors = FormaTheme.colors
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.6f))
                .formaPressEffect(targetScale = 0.92f) { onIncrement() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowUp,
                contentDescription = "Increase",
                tint = readableAccent,
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .width(82.dp)
                .height(74.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(accentColor.copy(alpha = 0.13f))
                .border(1.25.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(20.dp))
                .then(
                    if (onTileClick != null) Modifier.formaPressEffect(targetScale = 0.96f) { onTileClick() }
                    else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = String.format(Locale.getDefault(), "%02d", value),
                style = FormaTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
                fontSize = 36.sp
            )
        }

        Box(
            modifier = Modifier
                .size(width = 76.dp, height = 34.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(colors.surfaceVariant.copy(alpha = 0.6f))
                .formaPressEffect(targetScale = 0.92f) { onDecrement() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.KeyboardArrowDown,
                contentDescription = "Decrease",
                tint = readableAccent,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = label,
            color = colors.textTertiary,
            fontWeight = FontWeight.Bold,
            fontSize = 9.5.sp,
            letterSpacing = 0.8.sp
        )
    }
}
