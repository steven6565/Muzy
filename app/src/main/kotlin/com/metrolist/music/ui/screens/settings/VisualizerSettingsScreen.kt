/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.screens.settings

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.R
import com.metrolist.music.constants.AuraVisualizerBassResponseKey
import com.metrolist.music.constants.AuraVisualizerIntensityKey
import com.metrolist.music.constants.AuraVisualizerSensitivityKey
import com.metrolist.music.constants.AuraVisualizerStyle
import com.metrolist.music.constants.AuraVisualizerStyleKey
import com.metrolist.music.constants.ReducedMotionKey
import com.metrolist.music.constants.VisualizerEnabledKey
import com.metrolist.music.constants.VisualizerMode
import com.metrolist.music.constants.VisualizerQuality
import com.metrolist.music.constants.VisualizerQualityKey
import com.metrolist.music.playback.audio.VisualizerFrame
import com.metrolist.music.ui.aura.AuraPulseVisualizer
import com.metrolist.music.ui.aura.LocalAuraTokens
import com.metrolist.music.ui.component.EnumDialog
import com.metrolist.music.ui.component.IconButton
import com.metrolist.music.ui.component.Material3SettingsGroup
import com.metrolist.music.ui.component.Material3SettingsItem
import com.metrolist.music.ui.utils.backToMain
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisualizerSettingsScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val aura = LocalAuraTokens.current
    val (enabled, onEnabledChange) = rememberPreference(VisualizerEnabledKey, defaultValue = true)
    val (auraStyle, onAuraStyleChange) = rememberEnumPreference(AuraVisualizerStyleKey, AuraVisualizerStyle.SPECTRUM_BARS)
    val (quality, onQualityChange) = rememberEnumPreference(VisualizerQualityKey, VisualizerQuality.BALANCED)
    val (sensitivity, onSensitivityChange) = rememberPreference(AuraVisualizerSensitivityKey, 1.0f)
    val (bassResponse, onBassResponseChange) = rememberPreference(AuraVisualizerBassResponseKey, 1.0f)
    val (intensity, onIntensityChange) = rememberPreference(AuraVisualizerIntensityKey, 0.85f)
    val (reducedMotion) = rememberPreference(ReducedMotionKey, defaultValue = false)

    var showModeDialog by remember { mutableStateOf(false) }
    var showQualityDialog by remember { mutableStateOf(false) }
    var hasMicPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED,
        )
    }
    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasMicPermission = granted
    }

    if (showModeDialog) {
        EnumDialog(
            onDismiss = { showModeDialog = false },
            onSelect = {
                onAuraStyleChange(it)
                showModeDialog = false
            },
            title = stringResource(R.string.visualizer_mode),
            current = auraStyle,
            values = AuraVisualizerStyle.entries,
            valueText = { it.label },
        )
    }

    if (showQualityDialog) {
        EnumDialog(
            onDismiss = { showQualityDialog = false },
            onSelect = {
                onQualityChange(it)
                showQualityDialog = false
            },
            title = stringResource(R.string.visualizer_quality),
            current = quality,
            values = VisualizerQuality.entries,
            valueText = {
                when (it) {
                    VisualizerQuality.LOW_POWER -> "Battery Saver (20 FPS)"
                    VisualizerQuality.BALANCED -> "Balanced (35 FPS)"
                    VisualizerQuality.HIGH_FPS -> "High Refresh (60 FPS)"
                }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(
                    WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom,
                ),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
    ) {
        Spacer(
            Modifier.windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top),
            ),
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(aura.surfaceElevated)
                .padding(16.dp),
        ) {
            AuraPulseVisualizer(
                frame = VisualizerFrame(),
                style = auraStyle,
                isPlaying = enabled,
                isVisible = true,
                sensitivity = sensitivity,
                bassResponse = bassResponse,
                intensity = intensity,
                primaryColor = aura.primary,
                accentColor = aura.accent,
                reducedMotion = reducedMotion,
            )
        }

        Spacer(Modifier.height(16.dp))

        Material3SettingsGroup(
            title = stringResource(R.string.visualizer_settings),
            items = listOf(
                Material3SettingsItem(
                    icon = painterResource(R.drawable.graphic_eq),
                    title = { Text(stringResource(R.string.visualizer_enable)) },
                    description = { Text(stringResource(R.string.visualizer_enable_desc)) },
                    trailingContent = {
                        Switch(checked = enabled, onCheckedChange = onEnabledChange)
                    },
                    onClick = { onEnabledChange(!enabled) },
                ),
                Material3SettingsItem(
                    icon = painterResource(R.drawable.palette),
                    title = { Text(stringResource(R.string.visualizer_mode)) },
                    description = { Text(auraStyle.label) },
                    onClick = { showModeDialog = true },
                ),
                Material3SettingsItem(
                    icon = painterResource(R.drawable.speed),
                    title = { Text(stringResource(R.string.visualizer_quality)) },
                    description = {
                        Text(
                            when (quality) {
                                VisualizerQuality.LOW_POWER -> "Battery Saver (20 FPS)"
                                VisualizerQuality.BALANCED -> "Balanced (35 FPS)"
                                VisualizerQuality.HIGH_FPS -> "High Refresh (60 FPS)"
                            },
                        )
                    },
                    onClick = { showQualityDialog = true },
                ),
                Material3SettingsItem(
                    icon = painterResource(R.drawable.security),
                    title = { Text(stringResource(R.string.visualizer_live_fft_permission)) },
                    description = {
                        Text(
                            if (hasMicPermission) {
                                stringResource(R.string.visualizer_live_fft_granted)
                            } else {
                                stringResource(R.string.visualizer_live_fft_needed)
                            },
                        )
                    },
                    onClick = {
                        if (!hasMicPermission) {
                            permLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                ),
            ),
        )

        Spacer(Modifier.height(16.dp))

        Text("Sensitivity: ${(sensitivity * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = sensitivity, onValueChange = onSensitivityChange, valueRange = 0.4f..2.0f)

        Text("Bass response: ${(bassResponse * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = bassResponse, onValueChange = onBassResponseChange, valueRange = 0.4f..2.0f)

        Text("Intensity: ${(intensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelLarge)
        Slider(value = intensity, onValueChange = onIntensityChange, valueRange = 0.25f..1.25f)

        Spacer(Modifier.height(24.dp))
    }

    TopAppBar(
        title = { Text(stringResource(R.string.visualizer_settings)) },
        navigationIcon = {
            IconButton(
                onClick = navController::navigateUp,
                onLongClick = navController::backToMain,
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = null,
                )
            }
        },
    )
}

fun visualizerModeLabel(mode: VisualizerMode): String = when (mode) {
    VisualizerMode.SPECTRUM_BARS -> "Spectrum Bars"
    VisualizerMode.CIRCULAR_WAVEFORM -> "Circular Waveform"
    VisualizerMode.NEON_PULSE -> "Neon Pulse"
    VisualizerMode.FREQUENCY_WAVES -> "Smooth Frequency Waves"
    VisualizerMode.AMBIENT_GLOW -> "Minimal Ambient Glow"
    VisualizerMode.AURORA_PARTICLES -> "Aurora Particles"
}
