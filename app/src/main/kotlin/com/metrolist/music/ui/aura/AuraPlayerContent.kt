/**
 * MUZY AURA v2.0.0 — 6-Style Aura Player Experience
 * Styles: Aura Immersive, Vinyl Studio, Pure Minimal, Neon Pulse, Lyrics First, Compact Classic
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.Player
import androidx.navigation.NavController
import coil3.compose.AsyncImage
import com.metrolist.music.LocalDownloadUtil
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.AuraPlayerStyle
import com.metrolist.music.constants.AuraPlayerStyleKey
import com.metrolist.music.constants.AuraVinylRotationSpeedKey
import com.metrolist.music.constants.AuraVisualizerBassResponseKey
import com.metrolist.music.constants.AuraVisualizerIntensityKey
import com.metrolist.music.constants.AuraVisualizerSensitivityKey
import com.metrolist.music.constants.AuraVisualizerStyle
import com.metrolist.music.constants.AuraVisualizerStyleKey
import com.metrolist.music.constants.VisualizerEnabledKey
import com.metrolist.music.constants.VisualizerQuality
import com.metrolist.music.constants.VisualizerQualityKey
import com.metrolist.music.extensions.togglePlayPause
import com.metrolist.music.extensions.toggleRepeatMode
import com.metrolist.music.models.MediaMetadata
import com.metrolist.music.playback.audio.AudioVisualizerEngine
import com.metrolist.music.playback.audio.VisualizerFrame
import com.metrolist.music.ui.component.BottomSheetState
import com.metrolist.music.ui.component.LocalBottomSheetPageState
import com.metrolist.music.ui.component.LocalMenuState
import com.metrolist.music.ui.menu.PlayerMenu
import com.metrolist.music.ui.utils.ShowMediaInfo
import com.metrolist.music.utils.makeTimeString
import com.metrolist.music.utils.rememberEnumPreference
import com.metrolist.music.utils.rememberPreference

@Composable
fun AuraPlayerContent(
    mediaMetadata: MediaMetadata,
    sheetState: BottomSheetState,
    navController: NavController,
    isPlaying: Boolean,
    positionMs: Long,
    durationMs: Long,
    canSkipPrev: Boolean,
    canSkipNext: Boolean,
    repeatMode: Int,
    isFavorite: Boolean,
    isCasting: Boolean,
    onToggleFavorite: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onCollapse: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    val context = LocalContext.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val menuState = LocalMenuState.current
    val bottomSheetPageState = LocalBottomSheetPageState.current
    val download by LocalDownloadUtil.current.getDownload(mediaMetadata.id).collectAsStateWithLifecycle(initialValue = null)
    val shuffleEnabled by playerConnection.shuffleModeEnabled.collectAsStateWithLifecycle()

    var playerStyle by rememberEnumPreference(AuraPlayerStyleKey, AuraPlayerStyle.AURA_IMMERSIVE)
    var showStylePicker by remember { mutableStateOf(false) }
    var showLyricsOverlay by remember { mutableStateOf(false) }
    var sliderDragPos by remember { mutableStateOf<Float?>(null) }

    val visualizerEnabled by rememberPreference(VisualizerEnabledKey, true)
    val visualizerStyle by rememberEnumPreference(AuraVisualizerStyleKey, AuraVisualizerStyle.SPECTRUM_BARS)
    val visualizerQuality by rememberEnumPreference(VisualizerQualityKey, VisualizerQuality.BALANCED)
    val sensitivity by rememberPreference(AuraVisualizerSensitivityKey, 1.0f)
    val bassResponse by rememberPreference(AuraVisualizerBassResponseKey, 1.0f)
    val intensity by rememberPreference(AuraVisualizerIntensityKey, 0.85f)
    val vinylSpeed by rememberPreference(AuraVinylRotationSpeedKey, 1.0f)

    val visualizerEngine = remember { AudioVisualizerEngine() }
    val visualizerFrame by visualizerEngine.frame.collectAsStateWithLifecycle()
    DisposableEffect(Unit) { onDispose { visualizerEngine.release() } }

    LaunchedEffect(sheetState.isExpanded, isPlaying, isCasting, visualizerEnabled, visualizerQuality, playerStyle, mediaMetadata.id) {
        visualizerEngine.setQuality(visualizerQuality)
        val sessionId = runCatching { playerConnection.player.audioSessionId }.getOrDefault(0)
        val shouldCapture = sheetState.isExpanded && isPlaying && !isCasting && visualizerEnabled && !aura.motion.reducedMotion
        visualizerEngine.attach(context, sessionId, shouldCapture, !isCasting)
    }

    val bgBrush = when (playerStyle) {
        AuraPlayerStyle.PURE_MINIMAL -> Brush.verticalGradient(listOf(aura.background, aura.background))
        AuraPlayerStyle.NEON_PULSE -> Brush.verticalGradient(listOf(aura.primary.copy(alpha = 0.25f), aura.background, aura.accent.copy(alpha = 0.14f)))
        else -> Brush.verticalGradient(listOf(aura.playerGradientStart, aura.playerGradientEnd, aura.background))
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bgBrush)
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Top + WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)),
    ) {
        // Optional full-bleed subtle ambient pulse behind Immersive / Neon
        if ((playerStyle == AuraPlayerStyle.AURA_IMMERSIVE || playerStyle == AuraPlayerStyle.NEON_PULSE) && visualizerEnabled && !isCasting) {
            AuraPulseVisualizer(
                frame = visualizerFrame,
                style = if (playerStyle == AuraPlayerStyle.NEON_PULSE) visualizerStyle else AuraVisualizerStyle.AMBIENT_ARTWORK_PULSE,
                isPlaying = isPlaying,
                isVisible = sheetState.isExpanded,
                sensitivity = sensitivity,
                bassResponse = bassResponse,
                intensity = if (playerStyle == AuraPlayerStyle.NEON_PULSE) intensity else 0.45f,
                modifier = Modifier.alpha(0.65f),
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Top Bar: Collapse + Style Switcher + Equalizer + More Menu
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuraIconButton(
                    iconRes = R.drawable.expand_more,
                    contentDescription = "Collapse",
                    onClick = onCollapse,
                )

                Surface(
                    onClick = { showStylePicker = !showStylePicker },
                    shape = RoundedCornerShape(AuraRadius.pill),
                    color = aura.surfaceElevated.copy(alpha = 0.85f),
                    border = BorderStroke(0.75.dp, aura.borderSubtle),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = playerStyle.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = aura.primary,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AuraIconButton(
                        iconRes = R.drawable.equalizer,
                        contentDescription = "MUZY Studio",
                        onClick = {
                            onCollapse()
                            navController.navigate("settings/muzy_studio")
                        },
                    )
                    AuraIconButton(
                        iconRes = R.drawable.more_horiz,
                        contentDescription = "More",
                        onClick = {
                            menuState.show {
                                PlayerMenu(
                                    mediaMetadata = mediaMetadata,
                                    playerBottomSheetState = sheetState,
                                    onShowDetailsDialog = {
                                        bottomSheetPageState.show { ShowMediaInfo(mediaMetadata.id) }
                                    },
                                    onDismiss = menuState::dismiss,
                                )
                            }
                        },
                    )
                }
            }

            if (showStylePicker) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    AuraPlayerStyle.entries.forEach { st ->
                        FilterChip(
                            selected = playerStyle == st,
                            onClick = {
                                playerStyle = st
                                showLyricsOverlay = (st == AuraPlayerStyle.LYRICS_FIRST)
                                showStylePicker = false
                            },
                            label = { Text(st.label) },
                        )
                    }
                }
            }

            // Centerpiece Area (Switches smoothly between 6 Player Styles or Lyrics)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                if (showLyricsOverlay || playerStyle == AuraPlayerStyle.LYRICS_FIRST) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (playerStyle == AuraPlayerStyle.LYRICS_FIRST) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                AsyncImage(
                                    model = mediaMetadata.thumbnailUrl,
                                    contentDescription = mediaMetadata.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(AuraRadius.sm)),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(mediaMetadata.title, style = MaterialTheme.typography.titleMedium, color = aura.textPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(mediaMetadata.artists.joinToString { it.name }, style = MaterialTheme.typography.bodySmall, color = aura.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        AuraLyricsView(
                            mediaMetadata = mediaMetadata,
                            showLyrics = true,
                            positionProvider = { positionMs },
                            modifier = Modifier.weight(1f),
                        )
                    }
                } else {
                    AnimatedContent(
                        targetState = playerStyle,
                        transitionSpec = { fadeIn(aura.motion.normalTween()) togetherWith fadeOut(aura.motion.microTween()) },
                        label = "playerStyleSwitch",
                    ) { activeStyle ->
                        when (activeStyle) {
                            AuraPlayerStyle.VINYL_STUDIO -> VinylDiscCenterpiece(
                                thumbnailUrl = mediaMetadata.thumbnailUrl,
                                isPlaying = isPlaying,
                                rotationSpeed = vinylSpeed,
                                reducedMotion = aura.motion.reducedMotion,
                            )
                            AuraPlayerStyle.PURE_MINIMAL -> Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = mediaMetadata.thumbnailUrl,
                                    contentDescription = mediaMetadata.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth(0.74f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(AuraRadius.lg)),
                                )
                            }
                            AuraPlayerStyle.NEON_PULSE -> Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                            ) {
                                AsyncImage(
                                    model = mediaMetadata.thumbnailUrl,
                                    contentDescription = mediaMetadata.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth(0.72f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(AuraRadius.xl))
                                        .border(1.5.dp, aura.primary.copy(alpha = 0.55f), RoundedCornerShape(AuraRadius.xl)),
                                )
                                Spacer(Modifier.height(14.dp))
                                Box(modifier = Modifier.fillMaxWidth().height(64.dp)) {
                                    AuraPulseVisualizer(
                                        frame = visualizerFrame,
                                        style = visualizerStyle,
                                        isPlaying = isPlaying,
                                        isVisible = true,
                                        sensitivity = sensitivity,
                                        bassResponse = bassResponse,
                                        intensity = intensity,
                                    )
                                }
                            }
                            AuraPlayerStyle.COMPACT_CLASSIC -> Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = mediaMetadata.thumbnailUrl,
                                    contentDescription = mediaMetadata.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth(0.84f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(AuraRadius.md)),
                                )
                            }
                            else -> Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center,
                            ) {
                                AsyncImage(
                                    model = mediaMetadata.thumbnailUrl,
                                    contentDescription = mediaMetadata.title,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth(0.90f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(AuraRadius.xl))
                                        .border(1.dp, aura.borderSubtle, RoundedCornerShape(AuraRadius.xl)),
                                )
                            }
                        }
                    }
                }
            }

            // Bottom Controls Section
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (playerStyle != AuraPlayerStyle.LYRICS_FIRST || !showLyricsOverlay) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = mediaMetadata.title,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = aura.textPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.basicMarquee(),
                            )
                            Text(
                                text = mediaMetadata.artists.joinToString { it.name },
                                style = MaterialTheme.typography.bodyLarge,
                                color = aura.textSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        AuraIconButton(
                            iconRes = if (isFavorite) R.drawable.favorite else R.drawable.favorite_border,
                            contentDescription = "Favorite",
                            tint = if (isFavorite) Color(0xFFFF626F) else aura.iconTint,
                            onClick = onToggleFavorite,
                        )
                    }
                }

                // Waveform / Progress Slider + Timestamps
                val effectiveSliderVal = sliderDragPos ?: if (durationMs > 0L) (positionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
                Column {
                    AuraSlider(
                        value = effectiveSliderVal,
                        onValueChange = { sliderDragPos = it },
                        onValueChangeFinished = {
                            sliderDragPos?.let { frac ->
                                onSeekTo((frac * durationMs).toLong())
                            }
                            sliderDragPos = null
                        },
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val shownPos = sliderDragPos?.let { (it * durationMs).toLong() } ?: positionMs
                        Text(makeTimeString(shownPos), style = MaterialTheme.typography.labelSmall, color = aura.textSecondary)
                        Text(
                            text = if (mediaMetadata.id.startsWith("local_")) "Local Audio" else "YouTube Music",
                            style = MaterialTheme.typography.labelSmall,
                            color = aura.accent,
                        )
                        Text(makeTimeString(durationMs), style = MaterialTheme.typography.labelSmall, color = aura.textSecondary)
                    }
                }

                // Main Transport Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AuraIconButton(
                        iconRes = R.drawable.shuffle,
                        contentDescription = "Shuffle",
                        tint = if (shuffleEnabled) aura.primary else aura.textSecondary,
                        size = 40.dp,
                        onClick = { playerConnection.player.shuffleModeEnabled = !shuffleEnabled },
                    )
                    AuraIconButton(
                        iconRes = R.drawable.skip_previous,
                        contentDescription = "Previous",
                        size = 48.dp,
                        onClick = { if (canSkipPrev) playerConnection.seekToPrevious() },
                    )
                    Surface(
                        onClick = { playerConnection.player.togglePlayPause() },
                        shape = CircleShape,
                        color = aura.primary,
                        modifier = Modifier.size(68.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(if (isPlaying) R.drawable.pause else R.drawable.play),
                                contentDescription = if (isPlaying) "Pause" else "Play",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(32.dp),
                            )
                        }
                    }
                    AuraIconButton(
                        iconRes = R.drawable.skip_next,
                        contentDescription = "Next",
                        size = 48.dp,
                        onClick = { if (canSkipNext) playerConnection.seekToNext() },
                    )
                    AuraIconButton(
                        iconRes = if (repeatMode == Player.REPEAT_MODE_ONE) R.drawable.repeat_one else R.drawable.repeat,
                        contentDescription = "Repeat",
                        tint = if (repeatMode == Player.REPEAT_MODE_OFF) aura.textSecondary else aura.primary,
                        size = 40.dp,
                        onClick = { playerConnection.player.toggleRepeatMode() },
                    )
                }

                // Secondary Actions: Lyrics, Queue, Sleep Timer, Share
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AuraIconButton(
                        iconRes = R.drawable.lyrics,
                        contentDescription = "Lyrics",
                        size = 38.dp,
                        tint = if (showLyricsOverlay) aura.primary else aura.iconTint,
                        onClick = { showLyricsOverlay = !showLyricsOverlay },
                    )
                    AuraIconButton(
                        iconRes = R.drawable.queue_music,
                        contentDescription = "Queue",
                        size = 38.dp,
                        onClick = onOpenQueue,
                    )
                    AuraIconButton(
                        iconRes = R.drawable.bedtime,
                        contentDescription = "Sleep Timer",
                        size = 38.dp,
                        onClick = onOpenSleepTimer,
                    )
                    AuraIconButton(
                        iconRes = R.drawable.share,
                        contentDescription = "Share",
                        size = 38.dp,
                        onClick = {
                            val shareText = "${mediaMetadata.title} — ${mediaMetadata.artists.joinToString { it.name }}\nhttps://music.youtube.com/watch?v=${mediaMetadata.id}"
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            context.startActivity(Intent.createChooser(intent, "Share Track"))
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun VinylDiscCenterpiece(
    thumbnailUrl: String?,
    isPlaying: Boolean,
    rotationSpeed: Float,
    reducedMotion: Boolean,
) {
    val aura = LocalAuraTokens.current
    val infinite = rememberInfiniteTransition(label = "vinylSpin")
    val angle = if (isPlaying && !reducedMotion) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween((9000 / rotationSpeed.coerceIn(0.4f, 2f)).toInt(), easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "vinylAngle",
        ).value
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth(0.84f)
            .aspectRatio(1f),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .rotate(angle)
                .clip(CircleShape)
                .background(Color(0xFF0C0C12)),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val maxR = size.minDimension / 2f
                for (ring in 1..7) {
                    drawCircle(
                        color = Color.White.copy(alpha = 0.08f),
                        radius = maxR * (0.48f + ring * 0.07f),
                        style = Stroke(width = 1.5f),
                    )
                }
            }
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize(0.46f)
                    .clip(CircleShape)
                    .border(2.dp, aura.primary.copy(alpha = 0.7f), CircleShape),
            )
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(aura.background)
                    .border(1.5.dp, aura.borderSubtle, CircleShape),
            )
        }
    }
}
