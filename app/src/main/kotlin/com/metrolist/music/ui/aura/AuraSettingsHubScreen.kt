/**
 * MUZY AURA v2.0.0 — Categorized Settings Hub
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.navigation.NavController
import com.metrolist.music.BuildConfig
import com.metrolist.music.LocalChangelogState
import com.metrolist.music.R

@Composable
fun AuraSettingsHubScreen(
    navController: NavController,
    latestVersionName: String,
) {
    val aura = LocalAuraTokens.current
    val context = LocalContext.current
    val showChangelog = LocalChangelogState.current
    val topBarInsets = WindowInsets.systemBars.asPaddingValues()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(aura.background),
        contentPadding = PaddingValues(
            top = topBarInsets.calculateTopPadding() + 12.dp,
            bottom = topBarInsets.calculateBottomPadding() + 152.dp,
            start = AuraSpacing.md,
            end = AuraSpacing.md,
        ),
        verticalArrangement = Arrangement.spacedBy(AuraSpacing.md),
    ) {
        item(key = "settings_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("Settings", style = MaterialTheme.typography.displaySmall, color = aura.textPrimary)
                    Text("MUZY AURA v${BuildConfig.VERSION_NAME}", style = MaterialTheme.typography.labelMedium, color = aura.accent)
                }
                AuraWordmark()
            }
        }

        item(key = "cat_personalization") {
            AuraSettingsGroupCard(
                title = "Personalization & Visuals",
                items = listOf(
                    AuraSettingRowData("Theme Studio", "15 Aura presets, custom HEX/RGB editor & export", R.drawable.palette) {
                        navController.navigate("settings/theme_studio")
                    },
                    AuraSettingRowData("Appearance & Motion", "Layouts, AuraMotion speed, reduced motion & contrast", R.drawable.discover_tune) {
                        navController.navigate("settings/appearance")
                    },
                    AuraSettingRowData("AuraPulse Visualizer", "9 FFT visual styles, sensitivity & battery FPS", R.drawable.graphic_eq) {
                        navController.navigate("settings/visualizer")
                    },
                ),
            )
        }

        item(key = "cat_audio") {
            AuraSettingsGroupCard(
                title = "Audio & Lyrics",
                items = listOf(
                    AuraSettingRowData("MUZY Studio", "Interactive frequency curve, 10 EQ presets & DSP", R.drawable.equalizer) {
                        navController.navigate("settings/muzy_studio")
                    },
                    AuraSettingRowData("Player & Audio", "Player style, crossfade, playback & gestures", R.drawable.play) {
                        navController.navigate("settings/player")
                    },
                    AuraSettingRowData("Lyrics & AI Translation", "6 AuraLyrics styles, providers & LRC sync", R.drawable.lyrics) {
                        navController.navigate("settings/ai")
                    },
                ),
            )
        }

        item(key = "cat_sources") {
            AuraSettingsGroupCard(
                title = "Sources, Storage & Offline",
                items = listOf(
                    AuraSettingRowData("Music Sources", "YouTube Music, Spotify, Local Audio & Jamendo", R.drawable.cloud) {
                        navController.navigate("settings/providers")
                    },
                    AuraSettingRowData("Content & Accounts", "Language, country & linked accounts", R.drawable.account) {
                        navController.navigate("settings/content")
                    },
                    AuraSettingRowData("Integrations", "Spotify, Discord Rich Presence & Last.fm", R.drawable.link) {
                        navController.navigate("settings/integrations")
                    },
                    AuraSettingRowData("Storage & Offline", "Downloads, cache size & media cleanup", R.drawable.storage) {
                        navController.navigate("settings/storage")
                    },
                    AuraSettingRowData("Backup & Restore", "Preserve playlists, settings & database", R.drawable.restore) {
                        navController.navigate("settings/backup_restore")
                    },
                ),
            )
        }

        item(key = "cat_system") {
            AuraSettingsGroupCard(
                title = "Privacy, Updates & System",
                items = buildList {
                    add(
                        AuraSettingRowData("Privacy & Security", "History pause, diagnostics redaction & permissions", R.drawable.security) {
                            navController.navigate("settings/privacy")
                        },
                    )
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        add(
                            AuraSettingRowData("Default Links", "Open YouTube & Spotify links in MUZY", R.drawable.link) {
                                runCatching {
                                    context.startActivity(
                                        Intent(
                                            Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                                            "package:${context.packageName}".toUri(),
                                        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                                    )
                                }.onFailure {
                                    Toast.makeText(context, R.string.open_app_settings_error, Toast.LENGTH_SHORT).show()
                                }
                            },
                        )
                    }
                    if (BuildConfig.UPDATER_AVAILABLE) {
                        val badge = if (latestVersionName != BuildConfig.BASE_VERSION_NAME) "Update ready: $latestVersionName" else "Stable & Beta GitHub OTA"
                        add(
                            AuraSettingRowData("Software Updates", badge, R.drawable.update) {
                                navController.navigate("settings/updater")
                            },
                        )
                    }
                    add(
                        AuraSettingRowData("Diagnostics & Health", "Engine state, provider health & report", R.drawable.bug_report) {
                            navController.navigate("settings/diagnostics")
                        },
                    )
                    add(
                        AuraSettingRowData("Changelog", "What's new in MUZY AURA", R.drawable.newspaper) {
                            showChangelog.value = true
                        },
                    )
                    add(
                        AuraSettingRowData("About MUZY", "Suhail Butt • GPL-3.0 & upstream credits", R.drawable.info) {
                            navController.navigate("settings/about")
                        },
                    )
                },
            )
        }
    }
}

private data class AuraSettingRowData(
    val title: String,
    val subtitle: String,
    val iconRes: Int,
    val onClick: () -> Unit,
)

@Composable
private fun AuraSettingsGroupCard(
    title: String,
    items: List<AuraSettingRowData>,
) {
    val aura = LocalAuraTokens.current
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = aura.primary,
            modifier = Modifier.padding(start = 4.dp),
        )
        AuraCard {
            items.forEachIndexed { idx, row ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = row.onClick)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = painterResource(row.iconRes),
                        contentDescription = null,
                        tint = aura.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(row.title, style = MaterialTheme.typography.titleSmall, color = aura.textPrimary)
                        Text(row.subtitle, style = MaterialTheme.typography.bodySmall, color = aura.textSecondary)
                    }
                    Icon(
                        painter = painterResource(R.drawable.arrow_forward),
                        contentDescription = null,
                        tint = aura.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                }
                if (idx < items.lastIndex) {
                    Spacer(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(0.75.dp)
                            .padding(horizontal = 16.dp)
                            .background(aura.borderSubtle),
                    )
                }
            }
        }
    }
}
