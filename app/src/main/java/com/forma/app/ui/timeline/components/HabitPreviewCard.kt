package com.forma.app.ui.timeline.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.icon.FormaIcon
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HabitPreviewCard(
    title: String,
    icon: String,
    accentColor: Color,
    isNegative: Boolean,
    isTask: Boolean = false,
    startTime: String? = null,
    endTime: String? = null,
    repeatDays: Set<Int>,
    hasReminder: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    quitTimestamp: Long?,
    triggerNotes: String,
    replacementHabitName: String?,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors

    val animatedBg by animateColorAsState(
        targetValue = accentColor.copy(alpha = 0.08f),
        label = "preview_bg"
    )
    val animatedBorder by animateColorAsState(
        targetValue = accentColor.copy(alpha = 0.35f),
        label = "preview_border"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "LIVE PREVIEW",
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = colors.textTertiary,
                letterSpacing = 1.2.sp,
                fontSize = 10.sp
            )
            Text(
                text = when {
                    isTask -> "Scheduled Task"
                    isNegative -> "Break Habit"
                    else -> "Build Habit"
                },
                style = FormaTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = accentColor,
                fontSize = 11.sp
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colors.surface)
                .border(1.2.dp, animatedBorder, RoundedCornerShape(20.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon squircle
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(animatedBg)
                        .border(1.dp, accentColor.copy(alpha = 0.4f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FormaIcon(
                        iconKey = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Titles & subtitle
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title.ifBlank {
                            when {
                                isTask -> "New Task"
                                isNegative -> "Habit to Break"
                                else -> "New Ritual"
                            }
                        },
                        style = FormaTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (title.isNotBlank()) colors.textPrimary else colors.textTertiary,
                        fontSize = 16.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    val subtitle = when {
                        isTask -> {
                            if (!startTime.isNullOrBlank() && !endTime.isNullOrBlank()) {
                                "Today · $startTime - $endTime"
                            } else {
                                "Today · Focused task"
                            }
                        }
                        isNegative -> {
                            val daysClean = if (quitTimestamp != null) {
                                val diff = System.currentTimeMillis() - quitTimestamp
                                (diff / (1000L * 60 * 60 * 24)).coerceAtLeast(0L)
                            } else 0L
                            val cleanText = if (daysClean == 0L) "Starting clean" else "Clean for $daysClean days"
                            if (triggerNotes.isNotBlank()) {
                                "$cleanText · Trigger: ${triggerNotes.take(24)}"
                            } else if (replacementHabitName != null) {
                                "$cleanText · Instead: $replacementHabitName"
                            } else {
                                cleanText
                            }
                        }
                        else -> {
                            val daysLabel = when {
                                repeatDays.size == 7 -> "Every day"
                                repeatDays.size == 5 && repeatDays.containsAll(listOf(1, 2, 3, 4, 5)) -> "Weekdays"
                                else -> "${repeatDays.size} days/wk"
                            }
                            if (hasReminder) {
                                val timeStr = String.format(Locale.getDefault(), "%02d:%02d", reminderHour, reminderMinute)
                                "$daysLabel · $timeStr"
                            } else {
                                daysLabel
                            }
                        }
                    }

                    Text(
                        text = subtitle,
                        style = FormaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                // Right action badge / indicator
                when {
                    isNegative -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.14f))
                                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = "Clean Status",
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Clean",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    isTask -> {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentColor.copy(alpha = 0.14f))
                                .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Task Indicator",
                                    tint = accentColor,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Task",
                                    style = FormaTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = accentColor,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    else -> {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(colors.surfaceVariant.copy(alpha = 0.7f))
                                .border(1.5.dp, colors.border, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = "Complete Indicator",
                                tint = colors.textTertiary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

