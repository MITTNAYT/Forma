package com.forma.app.ui.mindfulness

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.forma.app.core.audio.ZenFeedbackManager
import com.forma.app.core.audio.ZenSoundscapeEngine
import com.forma.app.core.designsystem.FormaTheme
import com.forma.app.core.designsystem.motion.formaPressEffect
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class BreathingTechnique(
    val title: String,
    val cadenceLabel: String,
    val inhaleSec: Int,
    val holdInSec: Int,
    val exhaleSec: Int,
    val holdOutSec: Int
) {
    BOX_BREATHING(
        title = "Box Breathing",
        cadenceLabel = "4 · 4 · 4 · 4 Focus",
        inhaleSec = 4,
        holdInSec = 4,
        exhaleSec = 4,
        holdOutSec = 4
    ),
    RELAXING_478(
        title = "4-7-8 Calm",
        cadenceLabel = "4 · 7 · 8 Unwind",
        inhaleSec = 4,
        holdInSec = 7,
        exhaleSec = 8,
        holdOutSec = 0
    )
}

enum class BreathPhase(val shortLabel: String, val instruction: String) {
    INHALE("Inhale", "Breathe in deeply"),
    HOLD_IN("Hold", "Hold gently"),
    EXHALE("Exhale", "Release slowly"),
    HOLD_OUT("Rest", "Be still")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BreathingExerciseSheet(
    onDismiss: () -> Unit,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
) {
    val localContext = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val colors = FormaTheme.colors

    var selectedTechnique by remember { mutableStateOf(BreathingTechnique.BOX_BREATHING) }
    var isRunning by remember { mutableStateOf(true) }
    var currentPhase by remember { mutableStateOf(BreathPhase.INHALE) }
    var secondsRemaining by remember { mutableIntStateOf(4) }
    var completedCycles by remember { mutableIntStateOf(0) }
    var resetNonce by remember { mutableIntStateOf(0) }

    val soundEngine = remember(localContext) { ZenSoundscapeEngine(localContext) }
    val phaseFraction = remember { Animatable(0f) }

    DisposableEffect(Unit) {
        onDispose { soundEngine.stopSoundscape() }
    }

    LaunchedEffect(isRunning, selectedTechnique, resetNonce) {
        if (!isRunning) return@LaunchedEffect
        currentPhase = BreathPhase.INHALE
        phaseFraction.snapTo(0f)

        while (isRunning) {
            val phaseDuration = when (currentPhase) {
                BreathPhase.INHALE -> selectedTechnique.inhaleSec
                BreathPhase.HOLD_IN -> selectedTechnique.holdInSec
                BreathPhase.EXHALE -> selectedTechnique.exhaleSec
                BreathPhase.HOLD_OUT -> selectedTechnique.holdOutSec
            }

            phaseFraction.snapTo(0f)
            val animJob = launch {
                phaseFraction.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = phaseDuration * 1000,
                        easing = LinearEasing
                    )
                )
            }

            for (sec in phaseDuration downTo 1) {
                secondsRemaining = sec
                delay(1000)
                if (!isRunning) break
            }
            animJob.cancel()

            if (!isRunning) break

            ZenFeedbackManager.triggerTactileTick(localContext)
            soundEngine.playSingingBowlChime(1.8f)

            when (currentPhase) {
                BreathPhase.INHALE -> {
                    currentPhase = if (selectedTechnique.holdInSec > 0) BreathPhase.HOLD_IN else BreathPhase.EXHALE
                }
                BreathPhase.HOLD_IN -> currentPhase = BreathPhase.EXHALE
                BreathPhase.EXHALE -> {
                    if (selectedTechnique.holdOutSec > 0) {
                        currentPhase = BreathPhase.HOLD_OUT
                    } else {
                        currentPhase = BreathPhase.INHALE
                        completedCycles++
                    }
                }
                BreathPhase.HOLD_OUT -> {
                    currentPhase = BreathPhase.INHALE
                    completedCycles++
                }
            }
        }
    }

    val auraTargetScale = when (currentPhase) {
        BreathPhase.INHALE -> 1f
        BreathPhase.HOLD_IN -> 1f
        BreathPhase.EXHALE -> 0.56f
        BreathPhase.HOLD_OUT -> 0.56f
    }
    val phaseMs = when (currentPhase) {
        BreathPhase.INHALE -> selectedTechnique.inhaleSec * 1000
        BreathPhase.HOLD_IN -> selectedTechnique.holdInSec * 1000
        BreathPhase.EXHALE -> selectedTechnique.exhaleSec * 1000
        BreathPhase.HOLD_OUT -> selectedTechnique.holdOutSec * 1000
    }.coerceAtLeast(450)

    val auraFraction by animateFloatAsState(
        targetValue = auraTargetScale,
        animationSpec = tween(durationMillis = phaseMs, easing = FastOutSlowInEasing),
        label = "aura_expand"
    )

    val activeStages = remember(selectedTechnique) {
        buildList {
            add(BreathPhase.INHALE to selectedTechnique.inhaleSec)
            if (selectedTechnique.holdInSec > 0) add(BreathPhase.HOLD_IN to selectedTechnique.holdInSec)
            add(BreathPhase.EXHALE to selectedTechnique.exhaleSec)
            if (selectedTechnique.holdOutSec > 0) add(BreathPhase.HOLD_OUT to selectedTechnique.holdOutSec)
        }
    }

    // Cumulative fraction along the 4-edge box or circular arc
    val totalStageCount = activeStages.size.coerceAtLeast(1)
    val currentStageIndex = activeStages.indexOfFirst { it.first == currentPhase }.coerceAtLeast(0)
    val overallCycleProgress = ((currentStageIndex + phaseFraction.value) / totalStageCount.toFloat()).coerceIn(0f, 1f)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.background,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colors.accentSoft)
                            .border(0.75.dp, colors.accent.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Air,
                            contentDescription = null,
                            tint = colors.readableAccent,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "BREATHWORK",
                            style = FormaTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = colors.readableAccent,
                            letterSpacing = 1.2.sp,
                            fontSize = 10.sp
                        )
                        Text(
                            text = selectedTechnique.title,
                            style = FormaTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = colors.textPrimary,
                            fontSize = 18.sp
                        )
                    }
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.6f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Technique Pill Toggle
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(colors.surface)
                    .border(0.75.dp, colors.border.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                BreathingTechnique.entries.forEach { tech ->
                    val isSel = selectedTechnique == tech
                    val bg by animateColorAsState(
                        targetValue = if (isSel) colors.accent else Color.Transparent,
                        label = "tech_bg"
                    )
                    val fg by animateColorAsState(
                        targetValue = if (isSel) colors.onAccent else colors.textSecondary,
                        label = "tech_fg"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(bg)
                            .formaPressEffect(targetScale = 0.96f) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                selectedTechnique = tech
                                secondsRemaining = tech.inhaleSec
                                isRunning = true
                                resetNonce++
                            }
                            .padding(vertical = 9.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = tech.title,
                            fontWeight = FontWeight.Bold,
                            color = fg,
                            fontSize = 12.5.sp
                        )
                        Text(
                            text = tech.cadenceLabel,
                            color = fg.copy(alpha = 0.78f),
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Hero Breathing Pacer: Perimeter Traveling Box (Box Breathing) + Organic Aura Orb
            Box(
                modifier = Modifier.size(236.dp),
                contentAlignment = Alignment.Center
            ) {
                val trackColor = colors.border.copy(alpha = 0.55f)
                val accentColor = colors.accent
                val softAuraColor = colors.accentSoft
                val readableAccent = colors.readableAccent
                val surfaceColor = colors.surface
                val isBox = selectedTechnique == BreathingTechnique.BOX_BREATHING

                Canvas(modifier = Modifier.size(226.dp)) {
                    val pad = 16.dp.toPx()
                    val shapeSize = Size(size.width - pad * 2, size.height - pad * 2)
                    val corner = if (isBox) 44.dp.toPx() else shapeSize.minDimension / 2f

                    // Soft expanding inner aura orb
                    val maxAuraR = (shapeSize.minDimension / 2f) - 18.dp.toPx()
                    val currentAuraR = maxAuraR * auraFraction
                    drawCircle(
                        color = softAuraColor,
                        radius = currentAuraR,
                        center = center
                    )
                    drawCircle(
                        color = accentColor.copy(alpha = 0.14f),
                        radius = currentAuraR * 0.72f,
                        center = center
                    )

                    // Perimeter track path starting top-center moving clockwise
                    val perimeterPath = Path().apply {
                        addRoundRect(
                            RoundRect(
                                left = pad,
                                top = pad,
                                right = pad + shapeSize.width,
                                bottom = pad + shapeSize.height,
                                cornerRadius = CornerRadius(corner, corner)
                            )
                        )
                    }

                    // Draw subtle base perimeter track
                    drawPath(
                        path = perimeterPath,
                        color = trackColor,
                        style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Measure active travel progress along the perimeter
                    val pm = PathMeasure().apply { setPath(perimeterPath, false) }
                    val totalLen = pm.length
                    // Shift start so 0.0 starts at Top-Left corner edge cleanly
                    val activeLen = (totalLen * overallCycleProgress).coerceIn(0f, totalLen)
                    val segmentPath = Path()
                    pm.getSegment(0f, activeLen, segmentPath, true)
                    drawPath(
                        path = segmentPath,
                        color = accentColor,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Traveling Luminous Pacer Orb
                    val pos = pm.getPosition(activeLen.coerceAtMost(totalLen - 0.1f))
                    drawCircle(
                        color = accentColor.copy(alpha = 0.25f),
                        radius = 12.dp.toPx(),
                        center = pos
                    )
                    drawCircle(
                        color = surfaceColor,
                        radius = 7.dp.toPx(),
                        center = pos
                    )
                    drawCircle(
                        color = readableAccent,
                        radius = 4.5.dp.toPx(),
                        center = pos
                    )
                }

                // Centered Countdown + Phase Cue
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "$secondsRemaining",
                        style = FormaTheme.typography.displayLarge.copy(fontFeatureSettings = "tnum"),
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        fontSize = 44.sp
                    )
                    Text(
                        text = currentPhase.instruction,
                        style = FormaTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.readableAccent,
                        fontSize = 13.5.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4-Phase Cadence Step Indicator Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                activeStages.forEach { (stage, sec) ->
                    val isCurrent = stage == currentPhase
                    val pillBg by animateColorAsState(
                        targetValue = if (isCurrent) colors.accentSoft else colors.surface,
                        label = "stage_bg_${stage.name}"
                    )
                    val pillBorder by animateColorAsState(
                        targetValue = if (isCurrent) colors.accent else colors.border.copy(alpha = 0.5f),
                        label = "stage_border_${stage.name}"
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(pillBg)
                            .border(if (isCurrent) 1.25.dp else 0.75.dp, pillBorder, RoundedCornerShape(14.dp))
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stage.shortLabel,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                            color = if (isCurrent) colors.readableAccent else colors.textSecondary,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "${sec}s",
                            style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                            color = if (isCurrent) colors.textPrimary else colors.textTertiary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 10.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Cycles Completed Badge
            Text(
                text = if (completedCycles == 1) "1 cycle completed" else "$completedCycles cycles completed",
                style = FormaTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                color = colors.textTertiary,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Bottom Action Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(colors.surface)
                        .border(0.75.dp, colors.border.copy(alpha = 0.6f), CircleShape)
                        .formaPressEffect(targetScale = 0.90f) {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            isRunning = false
                            completedCycles = 0
                            currentPhase = BreathPhase.INHALE
                            secondsRemaining = selectedTechnique.inhaleSec
                            resetNonce++
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = "Reset",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(colors.accent)
                        .formaPressEffect(targetScale = 0.90f) {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            isRunning = !isRunning
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isRunning) "Pause" else "Start",
                        tint = colors.onAccent,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Spacer(modifier = Modifier.width(18.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(18.dp))
                        .background(colors.accentSoft)
                        .border(0.75.dp, colors.accent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .formaPressEffect(targetScale = 0.94f) {
                            ZenFeedbackManager.playTibetanBowl(localContext)
                            onDismiss()
                        }
                        .padding(horizontal = 20.dp, vertical = 13.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Done",
                        fontWeight = FontWeight.Bold,
                        color = colors.readableAccent,
                        fontSize = 13.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
