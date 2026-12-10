/**
 * MUZY AURA v2.0.0 — AuraPulse 9-Mode Real-Time Audio Visualizer
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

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
import com.metrolist.music.constants.AuraVisualizerStyle
import com.metrolist.music.playback.audio.VisualizerFrame
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun AuraPulseVisualizer(
    frame: VisualizerFrame,
    style: AuraVisualizerStyle,
    isPlaying: Boolean,
    isVisible: Boolean,
    sensitivity: Float = 1.0f,
    bassResponse: Float = 1.0f,
    intensity: Float = 0.85f,
    primaryColor: Color = LocalAuraTokens.current.primary,
    accentColor: Color = LocalAuraTokens.current.accent,
    reducedMotion: Boolean = LocalAuraTokens.current.motion.reducedMotion,
    modifier: Modifier = Modifier,
) {
    if (!isVisible) return

    val infiniteTransition = rememberInfiniteTransition(label = "auraPulsePhase")
    val phase = if (isPlaying && !reducedMotion) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "phase",
        ).value
    } else {
        0f
    }

    val bins = remember(frame, isPlaying, phase, sensitivity, reducedMotion) {
        if (frame.isLiveAudioCapture) {
            FloatArray(32) { idx -> (frame.bins[idx] * sensitivity).coerceIn(0.04f, 1f) }
        } else if (isPlaying && !reducedMotion) {
            FloatArray(32) { idx ->
                val n = idx / 31f
                ((0.16f + 0.36f * abs(sin(phase * 1.4f + idx * 0.44f)) * (1f - 0.3f * n)) * sensitivity)
                    .coerceIn(0.06f, 0.92f)
            }
        } else {
            FloatArray(32) { 0.06f }
        }
    }

    val bass = if (frame.isLiveAudioCapture) {
        (frame.bassEnergy * bassResponse).coerceIn(0f, 1f)
    } else if (isPlaying && !reducedMotion) {
        (0.28f + 0.25f * abs(sin(phase * 2f))) * bassResponse.coerceIn(0.5f, 1.4f)
    } else {
        0.06f
    }

    val onset = if (frame.isLiveAudioCapture) {
        (frame.beatOnset * bassResponse).coerceIn(0f, 1f)
    } else if (isPlaying && !reducedMotion) {
        abs(sin(phase * 3f)) * 0.35f
    } else {
        0f
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val hBrush = Brush.horizontalGradient(listOf(primaryColor, accentColor))
        val vBrush = Brush.verticalGradient(listOf(accentColor, primaryColor))
        val alpha = intensity.coerceIn(0.2f, 1f)

        when (style) {
            AuraVisualizerStyle.SPECTRUM_BARS -> {
                val count = bins.size
                val slot = size.width / count
                val barW = (slot * 0.62f).coerceAtLeast(2f)
                for (i in 0 until count) {
                    val h = size.height * 0.88f * bins[i]
                    drawRoundRect(
                        brush = vBrush,
                        topLeft = Offset(i * slot + (slot - barW) / 2f, size.height - h),
                        size = Size(barW, h),
                        cornerRadius = CornerRadius(barW / 2f, barW / 2f),
                        alpha = alpha,
                    )
                }
            }

            AuraVisualizerStyle.AURORA_WAVES -> {
                for (layer in 0..2) {
                    val path = Path()
                    val baseY = size.height * (0.45f + layer * 0.14f)
                    val step = size.width / (bins.size - 1)
                    path.moveTo(0f, baseY)
                    for (i in bins.indices) {
                        val wave = sin(phase + i * 0.35f + layer * 1.1f) * bins[i] * size.height * 0.28f
                        path.lineTo(i * step, baseY + wave)
                    }
                    drawPath(
                        path = path,
                        brush = hBrush,
                        style = Stroke(width = 4.5f - layer, cap = StrokeCap.Round),
                        alpha = alpha * (0.9f - layer * 0.22f),
                    )
                }
            }

            AuraVisualizerStyle.CIRCULAR_SPECTRUM -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val baseR = min(size.width, size.height) * 0.27f * (1f + onset * 0.14f)
                for (i in bins.indices) {
                    val ang = (i.toFloat() / bins.size) * (2f * PI.toFloat()) - (PI.toFloat() / 2f)
                    val len = bins[i] * min(size.width, size.height) * 0.18f
                    drawLine(
                        brush = hBrush,
                        start = Offset(center.x + cos(ang) * baseR, center.y + sin(ang) * baseR),
                        end = Offset(center.x + cos(ang) * (baseR + len + 4f), center.y + sin(ang) * (baseR + len + 4f)),
                        strokeWidth = 4f,
                        cap = StrokeCap.Round,
                        alpha = alpha,
                    )
                }
            }

            AuraVisualizerStyle.LIQUID_FREQUENCY -> {
                val path = Path()
                val midY = size.height * 0.62f
                path.moveTo(0f, size.height)
                path.lineTo(0f, midY)
                val step = size.width / (bins.size - 1)
                for (i in bins.indices) {
                    val y = midY - bins[i] * size.height * 0.45f
                    path.lineTo(i * step, y)
                }
                path.lineTo(size.width, size.height)
                path.close()
                drawPath(
                    path = path,
                    brush = Brush.verticalGradient(listOf(primaryColor.copy(alpha = 0.55f * alpha), accentColor.copy(alpha = 0.12f))),
                )
            }

            AuraVisualizerStyle.NEON_PULSE -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val maxR = min(size.width, size.height) * 0.46f
                for (ring in 1..4) {
                    val r = maxR * (ring / 4f) * (0.76f + bass * 0.28f + onset * 0.16f)
                    drawCircle(
                        color = if (ring % 2 == 0) accentColor else primaryColor,
                        radius = r,
                        center = center,
                        style = Stroke(width = (5f - ring) * 1.4f),
                        alpha = alpha * (0.8f - ring * 0.14f),
                    )
                }
            }

            AuraVisualizerStyle.ORGANIC_PARTICLES -> {
                val count = 24
                for (i in 0 until count) {
                    val v = bins[i % bins.size]
                    val x = ((i + 0.5f) / count) * size.width
                    val y = size.height * 0.55f + sin(phase + i * 0.8f) * size.height * 0.22f - v * size.height * 0.24f
                    val r = 3.5f + v * 9f + onset * 4f
                    drawCircle(
                        color = if (i % 2 == 0) primaryColor else accentColor,
                        radius = r,
                        center = Offset(x, y.coerceIn(r, size.height - r)),
                        alpha = (0.35f + v * 0.6f) * alpha,
                    )
                }
            }

            AuraVisualizerStyle.MINIMAL_WAVEFORM -> {
                val midY = size.height / 2f
                val slot = size.width / bins.size
                for (i in bins.indices) {
                    val halfH = (bins[i] * size.height * 0.38f).coerceAtLeast(3f)
                    val x = i * slot + slot / 2f
                    drawLine(
                        brush = vBrush,
                        start = Offset(x, midY - halfH),
                        end = Offset(x, midY + halfH),
                        strokeWidth = (slot * 0.48f).coerceAtLeast(2f),
                        cap = StrokeCap.Round,
                        alpha = alpha,
                    )
                }
            }

            AuraVisualizerStyle.BASS_GLOW -> {
                val center = Offset(size.width / 2f, size.height / 2f)
                val r = min(size.width, size.height) * (0.36f + bass * 0.34f + onset * 0.16f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            primaryColor.copy(alpha = 0.50f * alpha),
                            accentColor.copy(alpha = 0.20f * alpha),
                            Color.Transparent,
                        ),
                        center = center,
                        radius = r,
                    ),
                    radius = r,
                    center = center,
                )
            }

            AuraVisualizerStyle.AMBIENT_ARTWORK_PULSE -> {
                val r = min(size.width, size.height) * (0.48f + bass * 0.25f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(accentColor.copy(alpha = 0.30f * alpha), Color.Transparent),
                        center = Offset(size.width * 0.3f, size.height * 0.3f),
                        radius = r,
                    ),
                    radius = r,
                    center = Offset(size.width * 0.3f, size.height * 0.3f),
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(primaryColor.copy(alpha = 0.32f * alpha), Color.Transparent),
                        center = Offset(size.width * 0.75f, size.height * 0.7f),
                        radius = r,
                    ),
                    radius = r,
                    center = Offset(size.width * 0.75f, size.height * 0.7f),
                )
            }
        }
    }
}
