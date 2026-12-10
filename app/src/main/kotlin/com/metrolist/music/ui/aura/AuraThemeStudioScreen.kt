/**
 * MUZY AURA v2.0.0 — Custom Theme Studio & 15-Preset Engine
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.metrolist.music.LocalPlayerAwareWindowInsets
import com.metrolist.music.R
import com.metrolist.music.constants.AuraAutoDayNightKey
import com.metrolist.music.constants.AuraCustomThemeJsonKey
import com.metrolist.music.constants.AuraSavedThemesJsonKey
import com.metrolist.music.constants.AuraThemeIdKey
import com.metrolist.music.constants.AuraThemePresetId
import com.metrolist.music.constants.AuraUseCustomThemeKey
import com.metrolist.music.constants.DynamicThemeKey
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference
import java.util.Locale

private enum class StudioColorSlot(val label: String) {
    PRIMARY("Primary"),
    ACCENT("Accent"),
    SECONDARY("Secondary"),
    BACKGROUND("Background"),
    SURFACE("Surface"),
    TEXT("Text"),
    ICON("Icons"),
    PLAYER_START("Player Start"),
    PLAYER_END("Player End"),
    LYRICS("Lyrics Highlight"),
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AuraThemeStudioScreen(
    navController: NavController,
) {
    val context = LocalContext.current
    val aura = LocalAuraTokens.current

    var selectedPreset by rememberEnumPreference(AuraThemeIdKey, AuraThemePresetId.AURA_VIOLET)
    var useCustom by rememberPreference(AuraUseCustomThemeKey, false)
    var customJson by rememberPreference(AuraCustomThemeJsonKey, AuraCustomThemeConfig().toJson())
    var savedThemesJson by rememberPreference(AuraSavedThemesJsonKey, "")
    var autoDayNight by rememberPreference(AuraAutoDayNightKey, false)
    var dynamicArtwork by rememberPreference(DynamicThemeKey, false)

    var draft by remember(customJson) {
        mutableStateOf(AuraCustomThemeConfig.fromJson(customJson) ?: AuraCustomThemeConfig())
    }
    var savedList by remember(savedThemesJson) {
        mutableStateOf(AuraCustomThemeConfig.decodeList(savedThemesJson))
    }
    var activeSlot by remember { mutableStateOf(StudioColorSlot.PRIMARY) }
    var importJsonInput by remember { mutableStateOf("") }
    var showImportDialog by remember { mutableStateOf(false) }

    fun persistDraft(next: AuraCustomThemeConfig) {
        draft = next
        customJson = next.toJson()
        useCustom = true
    }

    fun getSlotColor(cfg: AuraCustomThemeConfig, slot: StudioColorSlot): Long = when (slot) {
        StudioColorSlot.PRIMARY -> cfg.primaryHex
        StudioColorSlot.ACCENT -> cfg.accentHex
        StudioColorSlot.SECONDARY -> cfg.secondaryHex
        StudioColorSlot.BACKGROUND -> cfg.backgroundHex
        StudioColorSlot.SURFACE -> cfg.surfaceHex
        StudioColorSlot.TEXT -> cfg.textHex
        StudioColorSlot.ICON -> cfg.iconHex
        StudioColorSlot.PLAYER_START -> cfg.playerGradientStartHex
        StudioColorSlot.PLAYER_END -> cfg.playerGradientEndHex
        StudioColorSlot.LYRICS -> cfg.lyricsHighlightHex
    }

    fun setSlotColor(cfg: AuraCustomThemeConfig, slot: StudioColorSlot, hex: Long): AuraCustomThemeConfig = when (slot) {
        StudioColorSlot.PRIMARY -> cfg.copy(primaryHex = hex)
        StudioColorSlot.ACCENT -> cfg.copy(accentHex = hex)
        StudioColorSlot.SECONDARY -> cfg.copy(secondaryHex = hex)
        StudioColorSlot.BACKGROUND -> cfg.copy(backgroundHex = hex)
        StudioColorSlot.SURFACE -> cfg.copy(surfaceHex = hex)
        StudioColorSlot.TEXT -> cfg.copy(textHex = hex)
        StudioColorSlot.ICON -> cfg.copy(iconHex = hex)
        StudioColorSlot.PLAYER_START -> cfg.copy(playerGradientStartHex = hex)
        StudioColorSlot.PLAYER_END -> cfg.copy(playerGradientEndHex = hex)
        StudioColorSlot.LYRICS -> cfg.copy(lyricsHighlightHex = hex)
    }

    val currentColorLong = getSlotColor(draft, activeSlot)
    var hexInput by remember(activeSlot, currentColorLong) {
        mutableStateOf(String.format(Locale.US, "#%06X", currentColorLong.toInt() and 0xFFFFFF))
    }
    val curColor = Color(currentColorLong.toInt())
    var red by remember(activeSlot, currentColorLong) { mutableIntStateOf((curColor.red * 255).toInt()) }
    var green by remember(activeSlot, currentColorLong) { mutableIntStateOf((curColor.green * 255).toInt()) }
    var blue by remember(activeSlot, currentColorLong) { mutableIntStateOf((curColor.blue * 255).toInt()) }

    if (showImportDialog) {
        AuraDialog(
            title = "Import Theme JSON",
            onDismiss = { showImportDialog = false },
            confirmLabel = "Import",
            dismissLabel = "Cancel",
            onConfirm = {
                val parsed = AuraCustomThemeConfig.fromJson(importJsonInput)
                if (parsed != null) {
                    persistDraft(parsed)
                    showImportDialog = false
                    Toast.makeText(context, "Imported '${parsed.name}'", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "Invalid Aura Theme JSON", Toast.LENGTH_SHORT).show()
                }
            },
        ) {
            OutlinedTextField(
                value = importJsonInput,
                onValueChange = { importJsonInput = it },
                label = { Text("Paste exported JSON") },
                minLines = 3,
                maxLines = 6,
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(aura.background)
            .windowInsetsPadding(
                LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = AuraSpacing.md),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.md),
    ) {
        Spacer(Modifier.windowInsetsPadding(LocalPlayerAwareWindowInsets.current.only(WindowInsetsSides.Top)))

        // Live Preview Card
        AuraCard(
            containerColor = Color(draft.surfaceHex.toInt()).copy(alpha = draft.cardAlpha),
            cornerRadius = draft.cornerRadiusDp.dp,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                Color(draft.playerGradientStartHex.toInt()),
                                Color(draft.playerGradientEndHex.toInt()),
                            ),
                        ),
                    )
                    .padding(AuraSpacing.md),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (useCustom) "Custom: ${draft.name}" else "Preset: ${selectedPreset.displayName}",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color(draft.textHex.toInt()),
                            fontWeight = FontWeight.Bold,
                        )
                        val ratio = draft.contrastRatio()
                        Text(
                            text = String.format(Locale.US, "Contrast %.1f:1", ratio),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (ratio >= 4.5f) Color(draft.accentHex.toInt()) else Color(0xFFFF626F),
                        )
                    }
                    Text(
                        text = "Feel Every Beat • Live Aura Preview",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(draft.lyricsHighlightHex.toInt()),
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(AuraRadius.pill))
                                .background(Color(draft.primaryHex.toInt()))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text("Primary", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0A0A10))
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(AuraRadius.pill))
                                .background(Color(draft.accentHex.toInt()))
                                .padding(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Text("Accent", style = MaterialTheme.typography.labelMedium, color = Color(0xFF0A0A10))
                        }
                    }
                }
            }
        }

        // 15 Built-in Presets
        Text("15 Aura Presets", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
        AuraThemePicker(
            selectedPreset = selectedPreset,
            onSelectPreset = { preset ->
                selectedPreset = preset
                useCustom = false
                dynamicArtwork = (preset == AuraThemePresetId.DYNAMIC_ARTWORK)
            },
        )

        // Auto Day/Night toggle
        AuraCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { autoDayNight = !autoDayNight }
                    .padding(AuraSpacing.md),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Automatic Day & Night", style = MaterialTheme.typography.titleSmall, color = aura.textPrimary)
                    Text("Follow system light/dark schedule cleanly", style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                }
                Switch(checked = autoDayNight, onCheckedChange = { autoDayNight = it })
            }
        }

        // Custom Theme Editor
        Text("Custom Theme Editor", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)

        AuraCard {
            Column(
                modifier = Modifier.padding(AuraSpacing.md),
                verticalArrangement = Arrangement.spacedBy(AuraSpacing.sm),
            ) {
                OutlinedTextField(
                    value = draft.name,
                    onValueChange = { persistDraft(draft.copy(name = it)) },
                    label = { Text("Theme Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StudioColorSlot.entries.forEach { slot ->
                        val slotHex = getSlotColor(draft, slot)
                        FilterChip(
                            selected = activeSlot == slot,
                            onClick = { activeSlot = slot },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(Color(slotHex.toInt()))
                                        .border(1.dp, aura.borderSubtle, CircleShape),
                                )
                            },
                            label = { Text(slot.label) },
                        )
                    }
                }

                // HEX input
                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw
                        val clean = raw.removePrefix("#")
                        if (clean.length == 6 || clean.length == 8) {
                            clean.toLongOrNull(16)?.let { parsed ->
                                val argb = if (clean.length == 6) (0xFF000000L or parsed) else parsed
                                persistDraft(setSlotColor(draft, activeSlot, argb))
                            }
                        }
                    },
                    label = { Text("${activeSlot.label} HEX (#RRGGBB)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                // RGB Sliders
                Text("R: $red  G: $green  B: $blue", style = MaterialTheme.typography.labelMedium, color = aura.textSecondary)
                Slider(
                    value = red.toFloat(),
                    onValueChange = {
                        red = it.toInt()
                        val c = Color(red, green, blue).toArgb().toLong() and 0xFFFFFFFFL
                        persistDraft(setSlotColor(draft, activeSlot, c))
                    },
                    valueRange = 0f..255f,
                )
                Slider(
                    value = green.toFloat(),
                    onValueChange = {
                        green = it.toInt()
                        val c = Color(red, green, blue).toArgb().toLong() and 0xFFFFFFFFL
                        persistDraft(setSlotColor(draft, activeSlot, c))
                    },
                    valueRange = 0f..255f,
                )
                Slider(
                    value = blue.toFloat(),
                    onValueChange = {
                        blue = it.toInt()
                        val c = Color(red, green, blue).toArgb().toLong() and 0xFFFFFFFFL
                        persistDraft(setSlotColor(draft, activeSlot, c))
                    },
                    valueRange = 0f..255f,
                )

                // Surface Shape / Transparency / Blur / Animation Controls
                Text("Card Opacity: ${(draft.cardAlpha * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = aura.textSecondary)
                Slider(
                    value = draft.cardAlpha,
                    onValueChange = { persistDraft(draft.copy(cardAlpha = it)) },
                    valueRange = 0.45f..1.0f,
                )

                Text("Corner Radius: ${draft.cornerRadiusDp.toInt()}dp", style = MaterialTheme.typography.labelMedium, color = aura.textSecondary)
                Slider(
                    value = draft.cornerRadiusDp,
                    onValueChange = { persistDraft(draft.copy(cornerRadiusDp = it)) },
                    valueRange = 8f..32f,
                )

                Text("Blur Intensity: ${draft.blurIntensityDp.toInt()}dp", style = MaterialTheme.typography.labelMedium, color = aura.textSecondary)
                Slider(
                    value = draft.blurIntensityDp,
                    onValueChange = { persistDraft(draft.copy(blurIntensityDp = it)) },
                    valueRange = 0f..48f,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AuraButton(
                        text = "Save Theme",
                        onClick = {
                            val updated = (savedList.filterNot { it.name == draft.name } + draft).takeLast(12)
                            savedList = updated
                            savedThemesJson = AuraCustomThemeConfig.encodeList(updated)
                            Toast.makeText(context, "Saved '${draft.name}'", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    AuraButton(
                        text = "Duplicate",
                        outlined = true,
                        onClick = {
                            val copy = draft.copy(name = "${draft.name} Copy")
                            val updated = (savedList + copy).takeLast(12)
                            savedList = updated
                            savedThemesJson = AuraCustomThemeConfig.encodeList(updated)
                            persistDraft(copy)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AuraButton(
                        text = "Export JSON",
                        outlined = true,
                        onClick = {
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("MUZY Aura Theme", draft.toJson()))
                            Toast.makeText(context, "Theme JSON copied", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.weight(1f),
                    )
                    AuraButton(
                        text = "Import",
                        outlined = true,
                        onClick = { showImportDialog = true },
                        modifier = Modifier.weight(1f),
                    )
                }

                AuraButton(
                    text = "Restore Aura Defaults",
                    outlined = true,
                    onClick = {
                        useCustom = false
                        selectedPreset = AuraThemePresetId.AURA_VIOLET
                        draft = AuraCustomThemeConfig()
                        customJson = draft.toJson()
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        if (savedList.isNotEmpty()) {
            Text("Saved Custom Themes", style = MaterialTheme.typography.titleMedium, color = aura.textPrimary)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                savedList.forEach { saved ->
                    FilterChip(
                        selected = useCustom && draft.name == saved.name,
                        onClick = { persistDraft(saved) },
                        label = { Text(saved.name) },
                    )
                }
            }
        }

        Spacer(Modifier.height(32.dp))
    }

    TopAppBar(
        title = { Text("Theme Studio") },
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
