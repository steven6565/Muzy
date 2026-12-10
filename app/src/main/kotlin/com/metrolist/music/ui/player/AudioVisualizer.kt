/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.player

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.metrolist.music.constants.VisualizerMode
import com.metrolist.music.playback.audio.VisualizerFrame
import com.metrolist.music.ui.theme.MuzyAqua
import com.metrolist.music.ui.theme.MuzyElectricViolet
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AudioVisualizerCanvas(
    frame: VisualizerFrame,
    mode: VisualizerMode,
    isPlaying: Boolean,
    reducedMotion: Boolean,
    primaryColor: Color = MuzyElectricViolet,
    secondaryColor: Color = MuzyAqua,
    modifier: Modifier = Modifier,
) {
    val infiniteTransition = rememberInfiniteTransition(label = "visualizerIdlePhase")
    val phase = if (isPlaying && !reducedMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2800, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phase",
        ).value
    } else {
        0f
    }

    val effectiveBins = remember(frame, isPlaying, phase, reducedMotion) {
        if (frame.isLiveAudioCapture) {
            frame.bins
        } else if (isPlaying && !reducedMotion) {
            FloatArray(32) { idx ->
                val n = idx / 31f
                (0.18f + 0.38f * abs(sin(phase * 1.5f + idx * 0.42f)) * (1f - 0.35f * n)).coerceIn(0.08f, 0.9f)
            }
        } else {
            FloatArray(32) { 0.08f }
        }
    }

    val effectiveEnergy = if (frame.isLiveAudioCapture) {
        frame.overallEnergy
    } else if (isPlaying && !reducedMotion) {
        0.28f + 0.22f * abs(sin(phase * 2f))
    } else {
        0.05f
    }

    val effectiveBeat = if (frame.isLiveAudioCapture) frame.beatOnset else if (isPlaying && !reducedMotion) abs(sin(phase * 3f)) * 0.4f else 0f

    Canvas(modifier = modifier.fillMaxSize()) {
        val brush = Brush.horizontalGradient(listOf(primaryColor, secondaryColor))
        val verticalBrush = Brush.verticalGradient(listOf(secondaryColor, primaryColor))

        when (mode) {
            VisualizerMode.SPECTRUM_BARS -> {
                val barCount = effectiveBins.size
                val slotWidth = size.width / barCount
                val barWidth = (slotWidth * 0.62f).coerceAtLeast(2f)
                val maxBarHeight = size.height * 0.85f
                for (i in 0 until barCount) {
                    val v = effectiveBins[i].coerceIn(0.05f, 1f)
                    val h = maxBarHeight * v
                    val x = i * slotWidth + (slotWidth - barWidth) / 2f
                    val y = size.height - h
                    drawRoundRect(
                        brush = verticalBrush,
                        topLeft = Offset(x, y),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                        alpha = 0.82f,
                    )
                }
            }

            VisualizerMode.CIRCULAR_WAVEFORM -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseRadius = min(size.width, size.height) * 0.28f * (1f + effectiveBeat * 0.14f)
                val count = effectiveBins.size
                for (i in 0 until count) {
                    val angle = (i.toFloat() / count) * (2f * PI.toFloat()) - (PI.toFloat() / 2f)
                    val amp = effectiveBins[i] * min(size.width, size.height) * 0.18f
                    val start = Offset(
                        x = center.x + cos(angle) * baseRadius,
                        y = center.y + sin(angle) * baseRadius,
                    )
                    val end = Offset(
                        x = center.x + cos(angle) * (baseRadius + amp + 4f),
                        y = center.y + sin(angle) * (baseRadius + amp + 4f),
                    )
                    drawLine(
                        brush = brush,
                        start = start,
                        end = end,
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                        alpha = 0.88f,
                    )
                }
                drawCircle(
                    brush = brush,
                    radius = baseRadius * 0.88f,
                    center = center,
                    style = Stroke(width = 2.5f),
                    alpha = 0.45f,
                )
            }

            VisualizerMode.NEON_PULSE -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = min(size.width, size.height) * 0.45f
                for (ring in 1..4) {
                    val frac = ring / 4f
                    val r = maxRadius * frac * (0.78f + effectiveEnergy * 0.28f + effectiveBeat * 0.18f)
                    drawCircle(
                        color = if (ring % 2 == 0) secondaryColor else primaryColor,
                        radius = r,
                        center = center,
                        style = Stroke(width = (5f - ring) * 1.4f),
                        alpha = (0.75f - frac * 0.45f).coerceIn(0.15f, 0.8f),
                    )
                }
            }

            VisualizerMode.FREQUENCY_WAVES -> {
                val path = Path()
                val midY = size.height * 0.55f
                val step = size.width / (effectiveBins.size - 1).coerceAtLeast(1)
                path.moveTo(0f, midY)
                for (i in effectiveBins.indices) {
                    val x = i * step
                    val sign = if (i % 2 == 0) -1f else 1f
                    val y = midY + sign * effectiveBins[i] * size.height * 0.42f
                    path.lineTo(x, y)
                }
                drawPath(
                    path = path,
                    brush = brush,
                    style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                    alpha = 0.9f,
                )
            }

            VisualizerMode.AMBIENT_GLOW -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = min(size.width, size.height) * (0.42f + effectiveEnergy * 0.25f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.36f + effectiveBeat * 0.24f),
                            secondaryColor.copy(alpha = 0.18f),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
            }

            VisualizerMode.AURORA_PARTICLES -> {
                val count = 24
                for (i in 0 until count) {
                    val binVal = effectiveBins[i % effectiveBins.size]
                    val x = ((i + 0.5f) / count) * size.width
                    val yOffset = sin(phase + i * 0.7f) * size.height * 0.22f
                    val y = size.height * 0.5f + yOffset - binVal * size.height * 0.25f
                    val r = 3.5f + binVal * 9f + effectiveBeat * 4f
                    drawCircle(
                        color = if (i % 2 == 0) primaryColor else secondaryColor,
                        radius = r,
                        center = Offset(x, y.coerceIn(r, size.height - r)),
                        alpha = (0.4f + binVal * 0.55f).coerceIn(0.25f, 0.95f),
                    )
                }
            }
        }
    }
}
