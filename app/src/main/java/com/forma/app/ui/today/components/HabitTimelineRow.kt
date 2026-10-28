package com.forma.app.ui.today.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.component.FormaCard
import com.forma.app.core.designsystem.component.FormaRingToggle
import com.forma.app.core.designsystem.component.StreakBadge
import com.forma.app.core.designsystem.icon.FormaIcon
import com.forma.app.core.designsystem.motion.formaPressEffect
import com.forma.app.domain.model.EnergyLevel
import com.forma.app.domain.model.TodayScheduleItem

@Composable
fun HabitTimelineRow(
    item: TodayScheduleItem.HabitItem,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val habit = item.habit
    val isNegative = habit.isNegative

    val habitColor = remember(habit.colorTag, isNegative) {
        if (!habit.colorTag.isNullOrBlank()) {
            try { Color(android.graphics.Color.parseColor(habit.colorTag)) } catch (_: Exception) { null }
        } else null
    } ?: if (isNegative) colors.accentMuted else colors.accent

    FormaCard(
        modifier = modifier
            .fillMaxWidth()
            .formaPressEffect(targetScale = 0.98f) { /* Expand or inspect */ },
        shape = FormaTheme.shapes.small,
        backgroundColor = if (item.isDoneToday) colors.surfaceVariant.copy(alpha = 0.4f) else colors.surface,
        borderColor = if (item.isDoneToday) colors.border.copy(alpha = 0.4f) else colors.border
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Icon squircle with FormaIcon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(habitColor.copy(alpha = 0.15f))
                        .border(1.dp, habitColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    FormaIcon(
                        iconKey = habit.icon,
                        contentDescription = habit.name,
                        tint = if (item.isDoneToday) colors.textTertiary else habitColor,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = habit.name,
                        style = FormaTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (item.isDoneToday) colors.textTertiary else colors.textPrimary,
                        textDecoration = if (item.isDoneToday && !isNegative) TextDecoration.LineThrough else TextDecoration.None,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Row(
                        modifier = Modifier.padding(top = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (isNegative) {
                            Text(
                                text = if (habit.cleanDaysCount > 0) "${habit.cleanDaysCount}d clean" else "${habit.cleanHoursCount}h clean",
                                style = FormaTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = habitColor,
                                fontSize = 11.sp
                            )
                        } else {
                            Text(
                                text = habit.timeOfDay.displayName,
                                style = FormaTheme.typography.labelSmall,
                                color = colors.textSecondary,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            EnergyIndicator(energyLevel = habit.energyLevel)

                            if (item.currentStreak > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                StreakBadge(streakCount = item.currentStreak)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            FormaRingToggle(
                checked = item.isDoneToday,
                onToggle = onToggle
            )
        }
    }
}

@Composable
fun EnergyIndicator(energyLevel: EnergyLevel, modifier: Modifier = Modifier) {
    val colors = FormaTheme.colors

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..3) {
            val filled = i <= energyLevel.dotCount
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(if (filled) colors.textSecondary else colors.border)
            )
        }
    }
}
