/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.music.R
import com.metrolist.music.ui.theme.MuzyAqua
import com.metrolist.music.ui.theme.MuzyDeepViolet
import com.metrolist.music.ui.theme.MuzyElectricViolet
import com.metrolist.music.ui.theme.MuzyObsidian
import com.metrolist.music.ui.theme.MuzyPearlWhite
import com.metrolist.music.ui.theme.MuzySurface
import kotlinx.coroutines.delay
import java.util.Calendar
import kotlin.math.sin

@Composable
fun MuzySplashOverlay(
    visible: Boolean,
    reducedMotion: Boolean,
    onFinished: () -> Unit,
) {
    LaunchedEffect(visible, reducedMotion) {
        if (visible) {
            delay(if (reducedMotion) 180L else 700L)
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (reducedMotion) 50 else 220)),
        exit = fadeOut(tween(if (reducedMotion) 80 else 320)),
    ) {
        val transition = rememberInfiniteTransition(label = "muzySplash")
        val pulse by transition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.06f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "pulse",
        )
        val wavePhase by transition.animateFloat(
            initialValue = 0f,
            targetValue = (2 * Math.PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "wave",
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            MuzyDeepViolet.copy(alpha = 0.28f),
                            MuzyObsidian,
                        ),
                    ),
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onFinished,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .scale(if (reducedMotion) 1f else pulse)
                        .clip(RoundedCornerShape(30.dp))
                        .background(MuzySurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo),
                        contentDescription = stringResource(R.string.muzy_brand_name),
                        modifier = Modifier.size(84.dp),
                    )
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = "MUZY",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 6.sp,
                    ),
                    color = MuzyPearlWhite,
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    text = stringResource(R.string.muzy_tagline_combined),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MuzyAqua,
                )

                Spacer(Modifier.height(22.dp))

                if (!reducedMotion) {
                    Canvas(
                        modifier = Modifier
                            .width(120.dp)
                            .height(24.dp),
                    ) {
                        val bars = 9
                        val barWidth = size.width / (bars * 1.8f)
                        val gap = (size.width - bars * barWidth) / (bars - 1)
                        val brush = Brush.horizontalGradient(listOf(MuzyElectricViolet, MuzyAqua))
                        for (i in 0 until bars) {
                            val hNorm = 0.35f + 0.65f * kotlin.math.abs(sin(wavePhase + i * 0.65f))
                            val h = size.height * hNorm
                            val x = i * (barWidth + gap)
                            drawRoundRect(
                                brush = brush,
                                topLeft = Offset(x, (size.height - h) / 2f),
                                size = Size(barWidth, h),
                                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f),
                            )
                        }
                    }
                }
            }
        }
    }
}

data class DiscoveryCategory(
    val labelRes: Int,
    val searchQuery: String,
)

private val MuzyDiscoveryCategories = listOf(
    DiscoveryCategory(R.string.category_hindi, "Hindi hit songs"),
    DiscoveryCategory(R.string.category_english, "English top hits"),
    DiscoveryCategory(R.string.category_punjabi, "Punjabi music hits"),
    DiscoveryCategory(R.string.category_urdu, "Urdu songs"),
    DiscoveryCategory(R.string.category_bollywood, "Bollywood trending songs"),
    DiscoveryCategory(R.string.category_lofi, "Lo-fi chill focus beats"),
    DiscoveryCategory(R.string.category_workout, "Workout energy mix"),
    DiscoveryCategory(R.string.category_romantic, "Romantic love songs"),
    DiscoveryCategory(R.string.category_regional, "Regional indie acoustic music"),
)

@Composable
fun MuzyHomeGreetingHeader(
    accountName: String?,
    onSelectCategoryQuery: (String) -> Unit,
    onOpenVisualizerSettings: () -> Unit,
    onOpenProviders: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val greetingRes = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> R.string.greeting_morning
            in 12..16 -> R.string.greeting_afternoon
            in 17..21 -> R.string.greeting_evening
            else -> R.string.greeting_night
        }
    }
    val greetingText = stringResource(greetingRes)
    val displayTitle = if (!accountName.isNullOrBlank()) {
        "$greetingText, $accountName"
    } else {
        greetingText
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 6.dp),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.72f),
            tonalElevation = 2.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                MuzyElectricViolet.copy(alpha = 0.14f),
                                MuzyAqua.copy(alpha = 0.08f),
                                Color.Transparent,
                            ),
                        ),
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MuzyObsidian),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo),
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(R.string.muzy_tagline_combined),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                }

                Icon(
                    painter = painterResource(R.drawable.graphic_eq),
                    contentDescription = stringResource(R.string.visualizer_settings),
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenVisualizerSettings)
                        .padding(7.dp),
                )

                Spacer(Modifier.width(4.dp))

                Icon(
                    painter = painterResource(R.drawable.cloud),
                    contentDescription = stringResource(R.string.music_providers),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onOpenProviders)
                        .padding(7.dp),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MuzyDiscoveryCategories.forEach { category ->
                val label = stringResource(category.labelRes)
                AssistChip(
                    onClick = { onSelectCategoryQuery(category.searchQuery) },
                    label = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        labelColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )
            }
        }
    }
}
