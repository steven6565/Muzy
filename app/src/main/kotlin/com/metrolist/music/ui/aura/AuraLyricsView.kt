/**
 * MUZY AURA v2.0.0 — Redesigned AuraLyrics Experience (6 Selectable Styles)
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.metrolist.music.LocalDatabase
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.AuraLyricsStyle
import com.metrolist.music.constants.AuraLyricsStyleKey
import com.metrolist.music.constants.LyricsTextSizeKey
import com.metrolist.music.db.entities.LyricsEntity
import com.metrolist.music.models.MediaMetadata
import com.metrolist.music.ui.player.InlineLyricsView
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference

@Composable
fun AuraLyricsView(
    mediaMetadata: MediaMetadata?,
    showLyrics: Boolean,
    positionProvider: () -> Long,
    onToggleFullscreen: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    val context = LocalContext.current
    val database = LocalDatabase.current
    val playerConnection = LocalPlayerConnection.current
    var lyricsStyle by rememberEnumPreference(AuraLyricsStyleKey, AuraLyricsStyle.KARAOKE)
    var lyricsTextSize by rememberPreference(LyricsTextSizeKey, 24f)

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        val id = mediaMetadata?.id ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
        }.getOrNull()?.takeIf { it.isNotBlank() }?.let { text ->
            database.query {
                upsert(LyricsEntity(id = id, lyrics = text, provider = "Imported LRC"))
            }
            Toast.makeText(context, R.string.import_lyrics_success, Toast.LENGTH_SHORT).show()
        } ?: Toast.makeText(context, R.string.import_lyrics_failed, Toast.LENGTH_SHORT).show()
    }

    val containerBg = when (lyricsStyle) {
        AuraLyricsStyle.CINEMATIC -> Brush.verticalGradient(
            listOf(Color.Black.copy(alpha = 0.72f), aura.playerGradientStart.copy(alpha = 0.65f), Color.Black.copy(alpha = 0.85f)),
        )
        AuraLyricsStyle.GRADIENT -> Brush.verticalGradient(
            listOf(aura.primary.copy(alpha = 0.25f), aura.accent.copy(alpha = 0.16f), aura.background.copy(alpha = 0.8f)),
        )
        AuraLyricsStyle.FOCUS -> Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.90f), Color.Black.copy(alpha = 0.95f)))
        else -> Brush.verticalGradient(listOf(aura.surface.copy(alpha = 0.40f), aura.background.copy(alpha = 0.55f)))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(AuraRadius.xl))
            .background(containerBg)
            .padding(top = 10.dp),
    ) {
        // Style Switcher + Font Size + LRC Import Toolbar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AuraLyricsStyle.entries.forEach { style ->
                FilterChip(
                    selected = lyricsStyle == style,
                    onClick = { lyricsStyle = style },
                    label = { Text(style.label, style = MaterialTheme.typography.labelSmall) },
                )
            }
            Surface(
                onClick = { lyricsTextSize = (lyricsTextSize - 2f).coerceAtLeast(16f) },
                shape = RoundedCornerShape(AuraRadius.pill),
                color = aura.surfaceElevated.copy(alpha = 0.75f),
            ) {
                Text("A-", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = aura.textPrimary)
            }
            Surface(
                onClick = { lyricsTextSize = (lyricsTextSize + 2f).coerceAtMost(38f) },
                shape = RoundedCornerShape(AuraRadius.pill),
                color = aura.surfaceElevated.copy(alpha = 0.75f),
            ) {
                Text("A+", modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), style = MaterialTheme.typography.labelMedium, color = aura.textPrimary)
            }
            Surface(
                onClick = { importLauncher.launch(arrayOf("text/*", "application/octet-stream")) },
                shape = RoundedCornerShape(AuraRadius.pill),
                color = aura.primary.copy(alpha = 0.22f),
            ) {
                Text(
                    "Import .LRC",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    style = MaterialTheme.typography.labelMedium,
                    color = aura.primary,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            onToggleFullscreen?.let { toggle ->
                Surface(
                    onClick = toggle,
                    shape = RoundedCornerShape(AuraRadius.pill),
                    color = aura.accent.copy(alpha = 0.20f),
                ) {
                    Text(
                        "Expand",
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = aura.accent,
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            InlineLyricsView(
                mediaMetadata = mediaMetadata,
                showLyrics = showLyrics,
                positionProvider = positionProvider,
            )
        }
    }
}
