package com.forma.app.ui.today.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoGraph
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.FormaMotion

@Composable
fun BehanceHeroBanner(
    completedCount: Int,
    totalCount: Int,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
    val isAllDone = completedCount == totalCount && totalCount > 0

    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = spring(
            dampingRatio = 0.82f,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "banner_progress"
    )

    val iconScale by animateFloatAsState(
        targetValue = if (isAllDone) 1.15f else 1f,
        animationSpec = FormaMotion.bouncyFloat,
        label = "banner_icon_scale"
    )

    val percentInt = (progress * 100).toInt()

    val subtitle = when {
        completedCount == 0 && totalCount > 0 -> "Begin gently • $totalCount mindful intentions ahead"
        isAllDone -> "All rituals fulfilled • Pure momentum & equilibrium"
        else -> "${totalCount - completedCount} rituals remaining • Keep the momentum"
    }

    val bannerBrush = if (isAllDone) {
        Brush.horizontalGradient(
            colors = listOf(
                colors.surface,
                colors.accentSoft.copy(alpha = 0.55f),
                colors.surface
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                colors.surface,
                colors.surface
            )
        )
    }

    val bannerBorderColor by animateColorAsState(
        targetValue = if (isAllDone) colors.accent.copy(alpha = 0.65f) else colors.border.copy(alpha = 0.7f),
        animationSpec = tween(durationMillis = 350),
        label = "banner_border"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .shadow(
                elevation = 4.dp,
                shape = RoundedCornerShape(24.dp),
                ambientColor = colors.textPrimary.copy(alpha = 0.04f),
                spotColor = colors.textPrimary.copy(alpha = 0.07f)
            )
            .clip(RoundedCornerShape(24.dp))
            .background(bannerBrush)
            .border(1.2.dp, bannerBorderColor, RoundedCornerShape(24.dp))
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left Header Kicker
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isAllDone) Color(0xFFE5B842) else colors.accent)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isAllDone) "SANCTUARY EQUILIBRIUM" else "DAILY FLOW VELOCITY",
                        style = FormaTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (isAllDone) Color(0xFFE5B842) else colors.accent,
                        letterSpacing = 1.2.sp,
                        fontSize = 10.sp
                    )
                }

                // Completion Pill Tag
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isAllDone) Color(0xFFE5B842).copy(alpha = 0.16f) else colors.accentSoft)
                        .border(
                            1.dp,
                            if (isAllDone) Color(0xFFE5B842).copy(alpha = 0.4f) else colors.accent.copy(alpha = 0.25f),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isAllDone) "100% Fulfilled" else "$percentInt% Done",
                        style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = if (isAllDone) Color(0xFFE5B842) else colors.accent,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAllDone) "All $totalCount Rituals Flowed" else "$completedCount of $totalCount Rituals Flowed",
                        style = FormaTheme.typography.titleLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 18.sp,
                        letterSpacing = (-0.3).sp
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = FormaTheme.typography.bodySmall,
                        color = colors.textSecondary,
                        fontSize = 12.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                // Concentric Radial Progress Indicator with Glowing Halo
                val emptyTrackColor = colors.accent.copy(alpha = 0.12f)
                val ringColor = if (isAllDone) Color(0xFFE5B842) else colors.accent

                Box(
                    modifier = Modifier.size(54.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        progress = { 1f },
                        modifier = Modifier.size(54.dp),
                        color = emptyTrackColor,
                        strokeWidth = 5.dp
                    )
                    CircularProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier.size(54.dp),
                        color = ringColor,
                        strokeWidth = 5.dp,
                        strokeCap = StrokeCap.Round
                    )
                    Icon(
                        imageVector = if (isAllDone) Icons.Rounded.Spa else Icons.Rounded.AutoGraph,
                        contentDescription = null,
                        tint = ringColor,
                        modifier = Modifier
                            .size(19.dp)
                            .scale(iconScale)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Segmented Fuel Track Bars (one pill per item)
            val barCount = totalCount.coerceIn(1, 10)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (i in 0 until barCount) {
                    val isDoneBar = i < completedCount
                    val targetBarColor = when {
                        isAllDone -> Color(0xFFE5B842)
                        isDoneBar -> colors.accent
                        else -> colors.accent.copy(alpha = 0.12f)
                    }
                    val barColor by animateColorAsState(
                        targetValue = targetBarColor,
                        animationSpec = tween(durationMillis = 280),
                        label = "fuel_bar_$i"
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(3.dp))
                            .background(barColor)
                    )
                }
            }
        }
    }
}
