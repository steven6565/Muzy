/**
 * MUZY AURA v2.0.0 — MUZY Studio (Advanced Audio & Interactive Frequency Curve Dashboard)
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.Virtualizer
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.AudioNormalizationKey
import com.metrolist.music.constants.AudioQuality
import com.metrolist.music.constants.AudioQualityKey
import com.metrolist.music.constants.CrossfadeDurationKey
import com.metrolist.music.constants.CrossfadeEnabledKey
import com.metrolist.music.constants.CrossfadeGaplessKey
import com.metrolist.music.constants.SkipSilenceKey
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import java.util.Locale

private enum class StudioEqPreset(val label: String, val bandsDb: List<Float>) {
    NORMAL("Normal", listOf(0f, 0f, 0f, 0f, 0f)),
    BASS("Bass", listOf(6f, 4f, 0f, 1f, 2f)),
    VOCAL("Vocal", listOf(-2f, 1f, 5f, 4f, 1f)),
    CLASSICAL("Classical", listOf(4f, 2f, -1f, 2f, 4f)),
    POP("Pop", listOf(-1f, 3f, 4f, 2f, -1f)),
    ROCK("Rock", listOf(5f, 3f, -1f, 3f, 5f)),
    ACOUSTIC("Acoustic", listOf(3f, 2f, 1f, 3f, 2f)),
    CINEMATIC("Cinematic", listOf(5f, 2f, 0f, 3f, 5f)),
    HIP_HOP("Hip Hop", listOf(6f, 4f, 1f, 2f, 3f)),
    CUSTOM("Custom", listOf(0f, 0f, 0f, 0f, 0f)),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun MuzyStudioScreen(
    navController: NavController,
) {
    val aura = LocalAuraTokens.current
    val playerConnection = LocalPlayerConnection.current

    var audioQuality by rememberEnumPreference(AudioQualityKey, AudioQuality.AUTO)
    var normalization by rememberPreference(AudioNormalizationKey, true)
    var skipSilence by rememberPreference(SkipSilenceKey, false)
    var crossfadeEnabled by rememberPreference(CrossfadeEnabledKey, false)
    var crossfadeDuration by rememberPreference(CrossfadeDurationKey, 5f)
    var gapless by rememberPreference(CrossfadeGaplessKey, true)

    var selectedPreset by remember { mutableStateOf(StudioEqPreset.NORMAL) }
    val bandLevelsDb = remember { mutableStateListOf(0f, 0f, 0f, 0f, 0f) }
    var bassStrength by remember { mutableFloatStateOf(0f) }
    var virtualizerStrength by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(runCatching { playerConnection?.player?.playbackParameters?.speed ?: 1f }.getOrDefault(1f)) }
    var pitch by remember { mutableFloatStateOf(runCatching { playerConnection?.player?.playbackParameters?.pitch ?: 1f }.getOrDefault(1f)) }

    val sessionId = runCatching { playerConnection?.player?.audioSessionId ?: 0 }.getOrDefault(0)
    var eqEffect by remember { mutableStateOf<Equalizer?>(null) }
    var bassEffect by remember { mutableStateOf<BassBoost?>(null) }
    var virtEffect by remember { mutableStateOf<Virtualizer?>(null) }

    DisposableEffect(sessionId) {
        if (sessionId > 0) {
            runCatching {
                eqEffect = Equalizer(0, sessionId).apply { enabled = true }
                bassEffect = BassBoost(0, sessionId).apply { enabled = true }
                virtEffect = Virtualizer(0, sessionId).apply { enabled = true }
            }
        }
        onDispose {
            runCatching { eqEffect?.release() }
            runCatching { bassEffect?.release() }
            runCatching { virtEffect?.release() }
            eqEffect = null
            bassEffect = null
            virtEffect = null
        }
    }

    LaunchedEffect(bandLevelsDb.toList(), eqEffect) {
        val eq = eqEffect ?: return@LaunchedEffect
        runCatching {
            val bands = eq.numberOfBands.toInt().coerceAtMost(5)
            for (i in 0 until bands) {
                eq.setBandLevel(i.toShort(), (bandLevelsDb[i] * 100f).toInt().coerceIn(-1200, 1200).toShort())
            }
        }
    }

    LaunchedEffect(bassStrength, bassEffect) {
        runCatching { bassEffect?.setStrength((bassStrength * 1000f).toInt().coerceIn(0, 1000).toShort()) }
    }
    LaunchedEffect(virtualizerStrength, virtEffect) {
        runCatching { virtEffect?.setStrength((virtualizerStrength * 1000f).toInt().coerceIn(0, 1000).toShort()) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(aura.background)
            .windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AuraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.md),
    ) {
        Spacer(Modifier.windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top)))

        Text(
            text = if (sessionId > 0) "Active Audio Session #$sessionId" else "Play any track to activate live DSP",
            style = MaterialTheme.typography.labelMedium,
            color = if (sessionId > 0) aura.accent else aura.textSecondary,
        )

        // Interactive Frequency Curve Editor
        AuraCard {
            Column(
                modifier = Modifier.padding(AuraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Frequency Curve Editor", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clip(RoundedCornerShape(AuraRadius.md))
                        .background(aura.background.copy(alpha = 0.6f))
                        .padding(12.dp),
                ) {
                    val midY = size.height / 2f
                    drawLine(
                        color = Color.White.copy(alpha = 0.14f),
                        start = Offset(0f, midY),
                        end = Offset(size.width, midY),
                        strokeWidth = 1.5f,
                    )
                    val path = Path()
                    val step = size.width / (bandLevelsDb.size - 1)
                    bandLevelsDb.forEachIndexed { idx, db ->
                        val x = idx * step
                        val y = midY - (db / 12f) * (size.height * 0.42f)
                        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                        drawCircle(color = aura.accent, radius = 6f, center = Offset(x, y))
                    }
                    drawPath(
                        path = path,
                        brush = Brush.horizontalGradient(listOf(aura.primary, aura.accent)),
                        style = Stroke(width = 4.5f, cap = StrokeCap.Round),
                    )
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StudioEqPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = selectedPreset == preset,
                            onClick = {
                                selectedPreset = preset
                                if (preset != StudioEqPreset.CUSTOM) {
                                    preset.bandsDb.forEachIndexed { i, v -> bandLevelsDb[i] = v }
                                }
                            },
                            label = { Text(preset.label) },
                        )
                    }
                }

                val freqLabels = listOf("60 Hz", "230 Hz", "910 Hz", "3.6 kHz", "14 kHz")
                bandLevelsDb.forEachIndexed { idx, db ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(freqLabels[idx], style = MaterialTheme.typography.labelSmall, color = aura.textSecondary, modifier = Modifier.weight(0.22f))
                        Slider(
                            value = db,
                            onValueChange = {
                                selectedPreset = StudioEqPreset.CUSTOM
                                bandLevelsDb[idx] = it
                            },
                            valueRange = -12f..12f,
                            modifier = Modifier.weight(0.62f),
                        )
                        Text(
                            String.format(Locale.US, "%+.0fdB", db),
                            style = MaterialTheme.typography.labelSmall,
                            color = aura.primary,
                            modifier = Modifier.weight(0.16f),
                        )
                    }
                }

                AuraButton(
                    text = "Open Parametric AutoEQ Profiles",
                    outlined = true,
                    onClick = { navController.navigate("equalizer") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        // Spatial & Bass Enhancements
        AuraCard {
            Column(modifier = Modifier.padding(AuraSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Bass Boost & Virtualizer", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
                Text("Bass Boost: ${(bassStrength * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                Slider(value = bassStrength, onValueChange = { bassStrength = it }, valueRange = 0f..1f)
                Text("Spatial Virtualizer: ${(virtualizerStrength * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                Slider(value = virtualizerStrength, onValueChange = { virtualizerStrength = it }, valueRange = 0f..1f)
            }
        }

        // Speed & Pitch
        AuraCard {
            Column(modifier = Modifier.padding(AuraSpacing.md), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Playback Speed & Pitch", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
                Text(String.format(Locale.US, "Speed: %.2fx", speed), style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                Slider(
                    value = speed,
                    onValueChange = {
                        speed = it
                        runCatching { playerConnection?.player?.setPlaybackParameters(androidx.media3.common.PlaybackParameters(speed, pitch)) }
                    },
                    valueRange = 0.5f..2.0f,
                )
                Text(String.format(Locale.US, "Pitch: %.2fx", pitch), style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                Slider(
                    value = pitch,
                    onValueChange = {
                        pitch = it
                        runCatching { playerConnection?.player?.setPlaybackParameters(androidx.media3.common.PlaybackParameters(speed, pitch)) }
                    },
                    valueRange = 0.5f..1.5f,
                )
            }
        }

        // Audio Processing & Quality
        AuraCard {
            Column(modifier = Modifier.padding(AuraSpacing.md), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Audio Engine & Quality", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AudioQuality.entries.forEach { q ->
                        FilterChip(
                            selected = audioQuality == q,
                            onClick = { audioQuality = q },
                            label = { Text(q.name) },
                        )
                    }
                }
                StudioToggleRow("Audio Normalization", "Balance loudness across tracks", normalization) { normalization = it }
                StudioToggleRow("Skip Silence", "Automatically trim quiet pauses", skipSilence) { skipSilence = it }
                StudioToggleRow("Gapless Playback", "Seamless album track transitions", gapless) { gapless = it }
                StudioToggleRow("Crossfade", "Smooth overlap (${crossfadeDuration.toInt()}s)", crossfadeEnabled) { crossfadeEnabled = it }
                if (crossfadeEnabled) {
                    Slider(value = crossfadeDuration, onValueChange = { crossfadeDuration = it }, valueRange = 1f..12f)
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }

    TopAppBar(
        title = { Text("MUZY Studio") },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = aura.background, titleContentColor = aura.textPrimary),
        navigationIcon = {
            AuraIconButton(
                iconRes = R.drawable.arrow_back,
                contentDescription = "Back",
                onClick = navController::navigateUp,
                modifier = Modifier.padding(start = 8.dp),
            )
        },
    )
}

@Composable
private fun StudioToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val aura = LocalAuraTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = aura.textPrimary)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
