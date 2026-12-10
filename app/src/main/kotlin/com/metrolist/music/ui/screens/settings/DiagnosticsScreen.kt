/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.screens.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.metrolist.music.BuildConfig
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.VisualizerEnabledKey
import com.metrolist.music.constants.VisualizerMode
import com.metrolist.music.constants.VisualizerModeKey
import com.metrolist.music.providers.MusicProvidersRegistry
import com.metrolist.music.ui.component.IconButton
import com.metrolist.music.ui.component.Material3SettingsGroup
import com.metrolist.music.ui.component.Material3SettingsItem
import com.metrolist.music.ui.utils.backToMain
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiagnosticsScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current
    val isPlaying by playerConnection?.isPlaying?.collectAsState() ?: remember { mutableStateOf(false) }
    val playbackState by playerConnection?.playbackState?.collectAsState() ?: remember { mutableStateOf(-1) }
    val currentSong by playerConnection?.currentSong?.collectAsStateWithLifecycle(initialValue = null)
        ?: remember { mutableStateOf(null) }
    val (visualizerEnabled) = rememberPreference(VisualizerEnabledKey, defaultValue = true)
    val (visualizerMode) = rememberEnumPreference(VisualizerModeKey, VisualizerMode.SPECTRUM_BARS)

    val providers = remember { MusicProvidersRegistry.getAllDescriptors(context) }
    val abis = remember { Build.SUPPORTED_ABIS.joinToString(", ") }
    val audioSessionId = runCatching { playerConnection?.player?.audioSessionId ?: -1 }.getOrDefault(-1)

    val reportText = remember(isPlaying, playbackState, audioSessionId, visualizerEnabled, visualizerMode, currentSong) {
        buildString {
            appendLine("MUZY Diagnostics Report")
            appendLine("App Version: ${BuildConfig.VERSION_NAME} (code ${BuildConfig.VERSION_CODE})")
            appendLine("Package ID: ${context.packageName}")
            appendLine("Build Variant: ${if (BuildConfig.CAST_AVAILABLE) "GMS" else "FOSS"} (${BuildConfig.ARCHITECTURE})")
            appendLine("Android: ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Supported ABIs: $abis")
            appendLine("Playback Bound: ${playerConnection != null}, Playing: $isPlaying, State: $playbackState")
            appendLine("Audio Session ID: $audioSessionId")
            appendLine("Active Track Source: ${if (currentSong?.song?.isLocal == true) "Local Audio" else "Streaming"}")
            appendLine("Visualizer: enabled=$visualizerEnabled, mode=${visualizerMode.name}")
            appendLine("Providers:")
            providers.forEach {
                appendLine("  - ${it.displayName}: ${it.health.name} (${it.statusDetail})")
            }
        }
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

        Material3SettingsGroup(
            title = "Application & Environment",
            items = listOf(
                Material3SettingsItem(
                    title = { Text("MUZY Version") },
                    description = { Text("${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) • ${context.packageName}") },
                ),
                Material3SettingsItem(
                    title = { Text("Android OS & Hardware") },
                    description = { Text("Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT}) • ${Build.MANUFACTURER} ${Build.MODEL}") },
                ),
                Material3SettingsItem(
                    title = { Text("Device ABIs") },
                    description = { Text(abis) },
                ),
            ),
        )

        Spacer(Modifier.height(16.dp))

        Material3SettingsGroup(
            title = "Playback & Audio Engine",
            items = listOf(
                Material3SettingsItem(
                    title = { Text("Media3 Playback Service") },
                    description = {
                        Text(
                            if (playerConnection != null) {
                                "Connected • isPlaying=$isPlaying • sessionId=$audioSessionId"
                            } else {
                                "Service idle"
                            },
                        )
                    },
                ),
                Material3SettingsItem(
                    title = { Text("Beat Visualizer") },
                    description = { Text("Enabled=$visualizerEnabled • Mode=${visualizerModeLabel(visualizerMode)}") },
                ),
            ),
        )

        Spacer(Modifier.height(16.dp))

        Material3SettingsGroup(
            title = "Provider Availability",
            items = providers.map { p ->
                Material3SettingsItem(
                    title = { Text(p.displayName) },
                    description = { Text("${p.health.name}: ${p.statusDetail}") },
                )
            },
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("MUZY Diagnostics", reportText))
                Toast.makeText(context, "Diagnostics copied to clipboard", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.copy_diagnostics))
        }

        Spacer(Modifier.height(24.dp))
    }

    TopAppBar(
        title = { Text(stringResource(R.string.diagnostics_title)) },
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
