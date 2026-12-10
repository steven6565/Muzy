/**
 * MUZY AURA v2.0.0 — Next-Generation Floating & Docked Mini-Player
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableLongState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.metrolist.music.LocalPlayerConnection
import com.metrolist.music.R
import com.metrolist.music.constants.AuraMiniPlayerStyle
import com.metrolist.music.constants.AuraMiniPlayerStyleKey
import com.metrolist.music.utils.rememberEnumPreference
import kotlin.math.roundToInt

@Composable
fun AuraMiniPlayer(
    positionState: MutableLongState,
    durationState: MutableLongState,
    onExpand: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    val playerConnection = LocalPlayerConnection.current ?: return
    val mediaMetadata by playerConnection.mediaMetadata.collectAsState()
    val isPlaying by playerConnection.isEffectivelyPlaying.collectAsStateWithLifecycle()
    val canSkipNext by playerConnection.canSkipNext.collectAsStateWithLifecycle()
    val canSkipPrev by playerConnection.canSkipPrevious.collectAsStateWithLifecycle()
    val miniStyle by rememberEnumPreference(AuraMiniPlayerStyleKey, AuraMiniPlayerStyle.FLOATING)

    val track = mediaMetadata ?: return
    val position = positionState.longValue
    val duration = durationState.longValue
    val progress = if (duration > 0L) (position.toFloat() / duration.toFloat()).coerceIn(0f, 1f) else 0f

    var dragX by remember { mutableFloatStateOf(0f) }
    val pulseTransition = rememberInfiniteTransition(label = "miniArtPulse")
    val artScale = if (isPlaying && !aura.motion.reducedMotion) {
        pulseTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.05f,
            animationSpec = infiniteRepeatable(tween(1400), RepeatMode.Reverse),
            label = "artScale",
        ).value
    } else {
        1.0f
    }

    val isFloating = miniStyle == AuraMiniPlayerStyle.FLOATING
    val horizontalPad = if (isFloating) 12.dp else 0.dp
    val cornerRadius = if (isFloating) AuraRadius.xl else 0.dp

    val config = LocalConfiguration.current
    val maxW = if (config.orientation == Configuration.ORIENTATION_LANDSCAPE) 460.dp else 900.dp

    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal))
            .padding(horizontal = horizontalPad),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(AuraComponentSizes.miniPlayerHeight)
                .offset { IntOffset(dragX.roundToInt(), 0) }
                .pointerInput(canSkipNext, canSkipPrev) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragX < -90f && canSkipNext) {
                                playerConnection.seekToNext()
                            } else if (dragX > 90f && canSkipPrev) {
                                playerConnection.seekToPrevious()
                            }
                            dragX = 0f
                        },
                        onDragCancel = { dragX = 0f },
                        onHorizontalDrag = { _, dragAmount ->
                            dragX = (dragX + dragAmount).coerceIn(-160f, 160f)
                        },
                    )
                }
                .clickable(onClick = onExpand),
            shape = RoundedCornerShape(cornerRadius),
            color = aura.surfaceElevated.copy(alpha = 0.96f),
            border = if (isFloating) BorderStroke(1.dp, aura.borderSubtle) else null,
            tonalElevation = 8.dp,
            shadowElevation = if (isFloating) 12.dp else 2.dp,
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AsyncImage(
                        model = track.thumbnailUrl,
                        contentDescription = track.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .scale(artScale)
                            .clip(RoundedCornerShape(AuraRadius.md))
                            .background(aura.surface),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = aura.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.basicMarquee(),
                        )
                        Text(
                            text = track.artists.joinToString { it.name },
                            style = MaterialTheme.typography.bodySmall,
                            color = aura.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    AuraIconButton(
                        iconRes = if (isPlaying) R.drawable.pause else R.drawable.play,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        size = 40.dp,
                        containerColor = aura.primary,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        onClick = { playerConnection.togglePlayPause() },
                    )
                    Spacer(Modifier.width(6.dp))
                    AuraIconButton(
                        iconRes = R.drawable.skip_next,
                        contentDescription = "Next",
                        size = 36.dp,
                        onClick = { if (canSkipNext) playerConnection.seekToNext() },
                    )
                }

                // Slim live progress bar along bottom edge
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.5.dp)
                        .background(aura.textSecondary.copy(alpha = 0.16f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progress)
                            .background(Brush.horizontalGradient(listOf(aura.primary, aura.accent))),
                    )
                }
            }
        }
    }
}
