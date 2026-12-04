package com.forma.app.core.designsystem.component

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.forma.app.core.designsystem.FormaTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sqrt

/**
 * FormaEmblem – 3-Ribbon Ascending Architectural "F" Emblem.
 *
 * Inspired by layered diagonal ribbons ascending up and right:
 * - Dark obsidian/espresso rounded squircle frame with subtle Matcha Oat rim
 * - Bottom stem leaf + middle crossing ribbon + top ascending wing
 * - Choreographed diagonal rail assembly animation when [animated] is true
 */
@Composable
fun FormaEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 108.dp,
    animated: Boolean = false,
    glyphColor: Color = FormaTheme.colors.accent,
    auraColor: Color = FormaTheme.colors.accentSoft,
    discBaseColor: Color = FormaTheme.colors.surface,
    pearlColor: Color = FormaTheme.colors.onAccent
) {
    val colors = FormaTheme.colors
    val tileSurfaceColor = discBaseColor
    val ribbonBrush = remember(glyphColor, colors.readableAccent, colors.isDark, discBaseColor) {
        val primaryStop = if (!colors.isDark && glyphColor == colors.accent) {
            colors.readableAccent
        } else {
            glyphColor
        }
        val secondaryStop = glyphColor
        Brush.linearGradient(
            colors = listOf(primaryStop, secondaryStop)
        )
    }

    // Continuous serene breathing aura
    val infiniteTransition = rememberInfiniteTransition(label = "forma_aura_breathe")
    val auraBreath by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = CubicBezierEasing(0.4f, 0f, 0.6f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraBreath"
    )
    val auraAlpha by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.56f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = CubicBezierEasing(0.4f, 0f, 0.6f, 1f)),
            repeatMode = RepeatMode.Reverse
        ),
        label = "auraAlpha"
    )

    // Opening assembly sequence animatables
    val frameScale = remember { Animatable(if (animated) 0.86f else 1f) }
    val frameAlpha = remember { Animatable(if (animated) 0f else 1f) }
    val bottomSlide = remember { Animatable(if (animated) 0f else 1f) }
    val midSlide = remember { Animatable(if (animated) 0f else 1f) }
    val topSlide = remember { Animatable(if (animated) 0f else 1f) }
    val sheenAlpha = remember { Animatable(0f) }
    val pulseRadius = remember { Animatable(0f) }
    val pulseAlpha = remember { Animatable(0f) }

    if (animated) {
        LaunchedEffect(Unit) {
            // 1. Dark squircle foundation settles in
            launch { frameAlpha.animateTo(1f, tween(280, easing = FastOutSlowInEasing)) }
            launch {
                frameScale.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.78f,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }

            // 2. Bottom anchor leaf glides up its 30° diagonal rail
            delay(110)
            launch {
                bottomSlide.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.76f,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
            }

            // 3. Middle crossing ribbon glides into alignment
            delay(110)
            launch {
                midSlide.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.74f,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }

            // 4. Top ascending wing snaps cleanly into form
            delay(110)
            launch {
                topSlide.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = 0.72f,
                        stiffness = Spring.StiffnessLow
                    )
                )
            }

            // 5. Crisp Matcha aura pulse & soft specular shimmer once locked
            delay(280)
            launch {
                pulseAlpha.animateTo(0.45f, tween(90))
                launch { pulseRadius.animateTo(1f, tween(560, easing = FastOutSlowInEasing)) }
                delay(150)
                pulseAlpha.animateTo(0f, tween(360))
            }
            launch {
                sheenAlpha.animateTo(1f, tween(220))
                delay(160)
                sheenAlpha.animateTo(0f, tween(340))
            }
        }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val w = this.size.width
            val h = this.size.height
            val cx = w / 2f
            val cy = h / 2f
            val unit = w / 108f

            val globalAlpha = frameAlpha.value

            withTransform({
                scale(frameScale.value, frameScale.value, Offset(cx, cy))
            }) {
                // 1. Soft Matcha Oat Ambient Aura
                val auraR = w * 0.54f * auraBreath
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            auraColor.copy(alpha = auraAlpha * globalAlpha),
                            auraColor.copy(alpha = 0f)
                        ),
                        center = Offset(cx, cy),
                        radius = auraR
                    ),
                    radius = auraR,
                    center = Offset(cx, cy)
                )

                // 2. Expanding Lock-In Ring Pulse
                if (pulseAlpha.value > 0f) {
                    val pr = w * 0.42f + (w * 0.14f * pulseRadius.value)
                    drawCircle(
                        color = glyphColor.copy(alpha = pulseAlpha.value),
                        radius = pr,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6f * unit)
                    )
                }

                // 3. Elevated Rounded Squircle Tile
                val cardPad = 14f * unit
                val cardSize = w - cardPad * 2f
                val cardCorner = 24f * unit

                // Directional Ambient Shadow
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.14f * globalAlpha),
                    topLeft = Offset(cardPad + 1f * unit, cardPad + 4f * unit),
                    size = Size(cardSize, cardSize),
                    cornerRadius = CornerRadius(cardCorner, cardCorner)
                )

                // Theme Surface Squircle Tile (Matches active Light/Dark theme cleanly)
                drawRoundRect(
                    color = tileSurfaceColor.copy(alpha = globalAlpha),
                    topLeft = Offset(cardPad, cardPad),
                    size = Size(cardSize, cardSize),
                    cornerRadius = CornerRadius(cardCorner, cardCorner)
                )

                // Hairline Theme Border Rim
                drawRoundRect(
                    color = colors.border.copy(alpha = 0.72f * globalAlpha),
                    topLeft = Offset(cardPad, cardPad),
                    size = Size(cardSize, cardSize),
                    cornerRadius = CornerRadius(cardCorner, cardCorner),
                    style = Stroke(width = 1.1f * unit)
                )

                // 4. Three Ascending Diagonal "F" Ribbons (scaled crisply inside tile)
                val topPath = buildDiagonalRibbonPath(
                    xLeft = 44.5f,
                    xRight = 72.5f,
                    yLeftTop = 43.0f,
                    thickness = 10.6f,
                    slope = 0.58f,
                    cornerR = 4.6f,
                    unit = unit
                )
                val midPath = buildDiagonalRibbonPath(
                    xLeft = 35.5f,
                    xRight = 64.5f,
                    yLeftTop = 61.8f,
                    thickness = 10.6f,
                    slope = 0.58f,
                    cornerR = 4.6f,
                    unit = unit
                )
                val botPath = buildDiagonalRibbonPath(
                    xLeft = 44.5f,
                    xRight = 54.0f,
                    yLeftTop = 70.2f,
                    thickness = 10.6f,
                    slope = 0.58f,
                    cornerR = 4.2f,
                    unit = unit
                )

                // Scale 0.90 around center inside tile & animate each along its 30° rail
                withTransform({
                    scale(0.90f, 0.90f, Offset(cx, cy))
                }) {
                    val railShift = 18f * unit

                    // Bottom leaf
                    val b = bottomSlide.value.coerceIn(0f, 1f)
                    if (b > 0.01f) {
                        val inv = 1f - b
                        withTransform({
                            translate(-railShift * inv * 0.86f, railShift * inv * 0.50f)
                        }) {
                            drawPath(
                                path = botPath,
                                brush = ribbonBrush,
                                alpha = 0.90f * b * globalAlpha
                            )
                            if (sheenAlpha.value > 0f) {
                                drawPath(
                                    path = botPath,
                                    color = pearlColor.copy(alpha = 0.32f * sheenAlpha.value)
                                )
                            }
                        }
                    }

                    // Middle ribbon
                    val m = midSlide.value.coerceIn(0f, 1f)
                    if (m > 0.01f) {
                        val inv = 1f - m
                        withTransform({
                            translate(-railShift * inv * 0.86f, railShift * inv * 0.50f)
                        }) {
                            drawPath(
                                path = midPath,
                                brush = ribbonBrush,
                                alpha = m * globalAlpha
                            )
                        }
                    }

                    // Top ascending wing
                    val t = topSlide.value.coerceIn(0f, 1f)
                    if (t > 0.01f) {
                        val inv = 1f - t
                        withTransform({
                            translate(-railShift * inv * 0.86f, railShift * inv * 0.50f)
                        }) {
                            drawPath(
                                path = topPath,
                                brush = ribbonBrush,
                                alpha = t * globalAlpha
                            )
                            if (sheenAlpha.value > 0f) {
                                drawPath(
                                    path = topPath,
                                    color = pearlColor.copy(alpha = 0.25f * sheenAlpha.value)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildDiagonalRibbonPath(
    xLeft: Float,
    xRight: Float,
    yLeftTop: Float,
    thickness: Float,
    slope: Float,
    cornerR: Float,
    unit: Float
): Path {
    val norm = sqrt(1f + slope * slope)
    val cosA = 1f / norm
    val sinA = slope / norm

    val dxCurve = cornerR * cosA
    val dyCurve = cornerR * sinA

    val yRightTop = yLeftTop - slope * (xRight - xLeft)
    val yRightBot = yRightTop + thickness
    val yLeftBot = yLeftTop + thickness

    return Path().apply {
        moveTo(xLeft * unit, (yLeftTop + cornerR) * unit)
        quadraticTo(
            xLeft * unit,
            yLeftTop * unit,
            (xLeft + dxCurve) * unit,
            (yLeftTop - dyCurve) * unit
        )
        lineTo(xRight * unit, yRightTop * unit)
        lineTo(xRight * unit, (yRightBot - cornerR) * unit)
        quadraticTo(
            xRight * unit,
            yRightBot * unit,
            (xRight - dxCurve) * unit,
            (yRightBot + dyCurve) * unit
        )
        lineTo(xLeft * unit, yLeftBot * unit)
        close()
    }
}
