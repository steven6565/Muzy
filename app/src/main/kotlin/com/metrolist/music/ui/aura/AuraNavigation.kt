/**
 * MUZY AURA v2.0.0 — Compact Floating Navigation Dock & Rail
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.metrolist.music.constants.AuraHandedness
import com.metrolist.music.ui.screens.Screens

@Composable
fun AuraNavigationDock(
    items: List<Screens>,
    currentRoute: String?,
    onItemClick: (Screens, Boolean) -> Unit,
    handedness: AuraHandedness = AuraHandedness.CENTER,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    val haptic = LocalHapticFeedback.current

    val startPad = when (handedness) {
        AuraHandedness.LEFT_HANDED -> 8.dp
        AuraHandedness.RIGHT_HANDED -> 44.dp
        AuraHandedness.CENTER -> 16.dp
    }
    val endPad = when (handedness) {
        AuraHandedness.LEFT_HANDED -> 44.dp
        AuraHandedness.RIGHT_HANDED -> 8.dp
        AuraHandedness.CENTER -> 16.dp
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startPad, end = endPad, bottom = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(AuraComponentSizes.navDockHeight),
            shape = RoundedCornerShape(AuraRadius.pill),
            color = aura.surface.copy(alpha = 0.94f),
            border = BorderStroke(1.dp, aura.borderSubtle),
            tonalElevation = 6.dp,
            shadowElevation = 10.dp,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items.forEach { screen ->
                    val isSelected = currentRoute == screen.route ||
                        (screen == Screens.Settings && currentRoute?.startsWith("settings") == true)
                    val tint by animateColorAsState(
                        targetValue = if (isSelected) aura.primary else aura.textSecondary,
                        animationSpec = aura.motion.microTween(),
                        label = "dockTint",
                    )
                    val iconScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.08f else 1.0f,
                        animationSpec = aura.motion.microTween(),
                        label = "dockScale",
                    )
                    val pillBg by animateColorAsState(
                        targetValue = if (isSelected) aura.primary.copy(alpha = 0.16f) else Color.Transparent,
                        animationSpec = aura.motion.microTween(),
                        label = "dockPill",
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(AuraRadius.pill))
                            .background(pillBg)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) {
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onItemClick(screen, isSelected)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (isSelected) screen.iconIdActive else screen.iconIdInactive,
                                ),
                                contentDescription = stringResource(screen.titleId),
                                tint = tint,
                                modifier = Modifier
                                    .size(21.dp)
                                    .scale(iconScale),
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = stringResource(screen.titleId),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                ),
                                color = tint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AuraNavigationRail(
    items: List<Screens>,
    currentRoute: String?,
    onItemClick: (Screens, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    val haptic = LocalHapticFeedback.current

    NavigationRail(
        modifier = modifier.width(80.dp),
        containerColor = aura.surface,
        contentColor = aura.textPrimary,
    ) {
        Spacer(Modifier.weight(1f))
        items.forEach { screen ->
            val isSelected = currentRoute == screen.route ||
                (screen == Screens.Settings && currentRoute?.startsWith("settings") == true)
            NavigationRailItem(
                selected = isSelected,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onItemClick(screen, isSelected)
                },
                icon = {
                    Icon(
                        painter = painterResource(
                            if (isSelected) screen.iconIdActive else screen.iconIdInactive,
                        ),
                        contentDescription = stringResource(screen.titleId),
                    )
                },
                label = {
                    Text(
                        text = stringResource(screen.titleId),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
            )
        }
        Spacer(Modifier.weight(1f))
    }
}
