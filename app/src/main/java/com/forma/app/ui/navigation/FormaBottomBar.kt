package com.forma.app.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.formaPressEffect

/**
 * Elevated Unified Floating Navigation Dock:
 * Preserves the classic 5-slot centered layout (Today · Habits · [+] · Stats · Settings)
 * with concentric capsule spacing, glowing center action hub, and animated pill indicator.
 */
@Composable
fun FormaBottomBar(
    navController: NavController,
    onAddClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val colors = FormaTheme.colors
    val haptic = LocalHapticFeedback.current
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val navItems = remember { Screen.bottomNavItems }
    val shouldShow = navItems.any { it.route == currentRoute }
    if (!shouldShow) return

    val dockGradient = if (colors.isDark) {
        Brush.verticalGradient(
            listOf(
                colors.surfaceVariant.copy(alpha = 0.92f),
                colors.surface
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                colors.surface,
                colors.surface
            )
        )
    }

    val dockBorderColor = if (colors.isDark) {
        colors.textPrimary.copy(alpha = 0.09f)
    } else {
        colors.border.copy(alpha = 0.72f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.35f to colors.background.copy(alpha = 0.85f),
                    1.0f to colors.background
                )
            )
            .padding(top = 12.dp)
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 416.dp)
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .shadow(
                    elevation = if (colors.isDark) 18.dp else 14.dp,
                    shape = RoundedCornerShape(32.dp),
                    ambientColor = if (colors.isDark) Color.Black.copy(alpha = 0.55f) else colors.textPrimary.copy(alpha = 0.06f),
                    spotColor = if (colors.isDark) Color.Black.copy(alpha = 0.7f) else colors.textPrimary.copy(alpha = 0.12f)
                )
                .clip(RoundedCornerShape(32.dp))
                .background(dockGradient)
                .border(0.85.dp, dockBorderColor, RoundedCornerShape(32.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    val isAddButton = screen == Screen.AddItem

                    if (isAddButton) {
                        // Sculpted concentric '+' center hub nested inside subtle halo
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(colors.accentSoft)
                                .border(0.8.dp, colors.accent.copy(alpha = 0.25f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .shadow(
                                        elevation = 6.dp,
                                        shape = CircleShape,
                                        ambientColor = colors.accent.copy(alpha = 0.35f),
                                        spotColor = colors.accent.copy(alpha = 0.5f)
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                colors.accent,
                                                colors.accent.copy(alpha = 0.88f)
                                            )
                                        )
                                    )
                                    .formaPressEffect(targetScale = 0.88f) {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        if (onAddClick != null) {
                                            onAddClick()
                                        } else {
                                            navController.navigate(Screen.AddEditTimelineItem.createRoute())
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = screen.title,
                                    tint = colors.onAccent,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    } else {
                        val iconScale by animateFloatAsState(
                            targetValue = if (selected) 1.1f else 1f,
                            animationSpec = spring(
                                dampingRatio = 0.76f,
                                stiffness = 460f
                            ),
                            label = "tab_icon_scale_${screen.route}"
                        )
                        val pillWidth by animateDpAsState(
                            targetValue = if (selected) 16.dp else 0.dp,
                            animationSpec = spring(dampingRatio = 0.8f, stiffness = 420f),
                            label = "tab_bar_width_${screen.route}"
                        )
                        val pillBg by animateColorAsState(
                            targetValue = if (selected) colors.accentSoft else Color.Transparent,
                            animationSpec = tween(durationMillis = 180),
                            label = "tab_pill_bg_${screen.route}"
                        )
                        val pillBorder by animateColorAsState(
                            targetValue = if (selected) colors.accent.copy(alpha = 0.28f) else Color.Transparent,
                            animationSpec = tween(durationMillis = 180),
                            label = "tab_pill_border_${screen.route}"
                        )
                        val contentColor by animateColorAsState(
                            targetValue = if (selected) colors.readableAccent else colors.textTertiary,
                            animationSpec = tween(durationMillis = 180),
                            label = "tab_content_color_${screen.route}"
                        )

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(24.dp))
                                .background(pillBg)
                                .border(0.75.dp, pillBorder, RoundedCornerShape(24.dp))
                                .formaPressEffect(targetScale = 0.93f) {
                                    if (currentRoute != screen.route) {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        if (screen.route == Screen.Home.route) {
                                            val popped = navController.popBackStack(Screen.Home.route, inclusive = false)
                                            if (!popped) {
                                                navController.navigate(Screen.Home.route) {
                                                    launchSingleTop = true
                                                }
                                            }
                                        } else {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                screen.icon?.let { icon ->
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = screen.title,
                                        tint = contentColor,
                                        modifier = Modifier
                                            .size(19.dp)
                                            .graphicsLayer {
                                                scaleX = iconScale
                                                scaleY = iconScale
                                            }
                                    )
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = screen.title,
                                    color = contentColor,
                                    fontSize = 10.sp,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    letterSpacing = 0.1.sp
                                )
                                if (pillWidth > 0.dp) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(pillWidth)
                                            .height(2.dp)
                                            .clip(CircleShape)
                                            .background(colors.readableAccent)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
