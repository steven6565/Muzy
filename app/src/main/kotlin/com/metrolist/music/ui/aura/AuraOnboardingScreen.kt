/**
 * MUZY AURA v2.0.0 — First-Launch Onboarding Experience
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.metrolist.music.constants.AuraPlayerStyle
import com.metrolist.music.constants.AuraPlayerStyleKey
import com.metrolist.music.constants.AuraSelectedLanguagesKey
import com.metrolist.music.constants.AuraThemeIdKey
import com.metrolist.music.constants.AuraThemePresetId
import com.metrolist.music.constants.AuraUseCustomThemeKey
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AuraOnboardingScreen(
    onFinish: () -> Unit,
    onConnectAccounts: () -> Unit,
) {
    val aura = LocalAuraTokens.current
    var selectedPreset by rememberEnumPreference(AuraThemeIdKey, AuraThemePresetId.AURA_VIOLET)
    var useCustom by rememberPreference(AuraUseCustomThemeKey, false)
    var playerStyle by rememberEnumPreference(AuraPlayerStyleKey, AuraPlayerStyle.AURA_IMMERSIVE)
    var selectedLangsCsv by rememberPreference(AuraSelectedLanguagesKey, "English,Hindi")
    val selectedLangs = remember(selectedLangsCsv) {
        selectedLangsCsv.split(",").filter { it.isNotBlank() }.toSet()
    }
    var localGranted by remember { mutableStateOf(false) }

    val audioPerm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        localGranted = it
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(aura.playerGradientStart, aura.background, aura.background),
                ),
            )
            .systemBarsPadding(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AuraSpacing.lg, vertical = AuraSpacing.md),
            verticalArrangement = Arrangement.spacedBy(AuraSpacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuraWordmark(showTagline = true)
                TextButton(onClick = onFinish) {
                    Text("Skip", color = aura.textSecondary)
                }
            }

            Text(
                text = "Welcome to MUZY AURA",
                style = MaterialTheme.typography.displaySmall,
                color = aura.textPrimary,
            )
            Text(
                text = "Crafted for quiet luxury, effortless discovery, and pure sound. Personalize your experience below or jump right in.",
                style = MaterialTheme.typography.bodyLarge,
                color = aura.textSecondary,
            )

            Text("1. Choose your Aura", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
            AuraThemePicker(
                selectedPreset = selectedPreset,
                onSelectPreset = {
                    selectedPreset = it
                    useCustom = false
                },
            )

            Text("2. Select Player Style", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AuraPlayerStyle.entries.forEach { style ->
                    FilterChip(
                        selected = playerStyle == style,
                        onClick = { playerStyle = style },
                        label = { Text(style.label) },
                    )
                }
            }

            Text("3. Preferred Music Languages (Optional)", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
            val languages = listOf("English", "Hindi", "Punjabi", "Urdu", "Bollywood", "Regional")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                languages.forEach { lang ->
                    val isSel = lang in selectedLangs
                    FilterChip(
                        selected = isSel,
                        onClick = {
                            val next = if (isSel) selectedLangs - lang else selectedLangs + lang
                            selectedLangsCsv = next.joinToString(",")
                        },
                        label = { Text(lang) },
                    )
                }
            }

            Text("4. Optional Imports & Sources", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                AuraButton(
                    text = if (localGranted) "Local Ready" else "Import Local Music",
                    outlined = true,
                    onClick = { permLauncher.launch(audioPerm) },
                    modifier = Modifier.weight(1f),
                )
                AuraButton(
                    text = "Connect Sources",
                    outlined = true,
                    onClick = {
                        onFinish()
                        onConnectAccounts()
                    },
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(Modifier.height(12.dp))
            AuraButton(
                text = "Start Listening",
                onClick = onFinish,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
