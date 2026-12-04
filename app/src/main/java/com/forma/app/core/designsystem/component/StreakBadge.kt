package com.forma.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme

@Composable
fun StreakBadge(
    streakCount: Int,
    modifier: Modifier = Modifier,
    showFireIcon: Boolean = true
) {
    val colors = FormaTheme.colors

    Row(
        modifier = modifier
            .clip(androidx.compose.foundation.shape.CircleShape)
            .background(if (streakCount > 0) colors.accentSoft else colors.surfaceVariant)
            .border(
                0.8.dp,
                if (streakCount > 0) colors.accent.copy(alpha = 0.55f) else colors.border.copy(alpha = 0.6f),
                androidx.compose.foundation.shape.CircleShape
            )
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showFireIcon && streakCount > 0) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = colors.readableAccent,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
            text = "${streakCount}d",
            style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            color = if (streakCount > 0) colors.readableAccent else colors.textSecondary
        )
    }
}
