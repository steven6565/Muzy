/**
 * MUZY AURA v2.0.0 — Reusable Component Library
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.metrolist.music.R
import com.metrolist.music.constants.AuraThemePresetId

@Composable
fun AuraWordmark(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
) {
    val aura = LocalAuraTokens.current
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(modifier = Modifier.size(26.dp)) {
            val w = size.width
            val h = size.height
            val mPath = Path().apply {
                moveTo(w * 0.14f, h * 0.76f)
                cubicTo(w * 0.14f, h * 0.30f, w * 0.32f, h * 0.22f, w * 0.50f, h * 0.56f)
                cubicTo(w * 0.68f, h * 0.22f, w * 0.86f, h * 0.30f, w * 0.86f, h * 0.76f)
            }
            drawPath(
                path = mPath,
                brush = Brush.linearGradient(listOf(aura.primary, aura.accent)),
                style = Stroke(width = w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
            drawLine(
                color = aura.accent,
                start = Offset(w * 0.50f, h * 0.62f),
                end = Offset(w * 0.50f, h * 0.88f),
                strokeWidth = w * 0.11f,
                cap = StrokeCap.Round,
            )
        }
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                text = "muzy",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.6.sp,
                ),
                color = aura.textPrimary,
            )
            if (showTagline) {
                Text(
                    text = "Feel Every Beat.",
                    style = MaterialTheme.typography.labelSmall,
                    color = aura.accent,
                )
            }
        }
    }
}

@Composable
fun AuraButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    outlined: Boolean = false,
    iconRes: Int? = null,
) {
    val aura = LocalAuraTokens.current
    val haptic = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = aura.motion.microTween(),
        label = "auraBtnScale",
    )

    if (outlined) {
        OutlinedButton(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            enabled = enabled,
            interactionSource = interaction,
            shape = RoundedCornerShape(AuraRadius.pill),
            border = BorderStroke(1.dp, aura.borderSubtle),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            modifier = modifier.height(AuraComponentSizes.buttonHeight).scale(scale),
        ) {
            if (iconRes != null) {
                Icon(painterResource(iconRes), null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    } else {
        Button(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onClick()
            },
            enabled = enabled,
            interactionSource = interaction,
            shape = RoundedCornerShape(AuraRadius.pill),
            colors = ButtonDefaults.buttonColors(
                containerColor = aura.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            contentPadding = PaddingValues(horizontal = 22.dp, vertical = 12.dp),
            modifier = modifier.height(AuraComponentSizes.buttonHeight).scale(scale),
        ) {
            if (iconRes != null) {
                Icon(painterResource(iconRes), null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
            }
            Text(text, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun AuraIconButton(
    iconRes: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = AuraComponentSizes.iconButtonSize,
    tint: Color = LocalAuraTokens.current.iconTint,
    containerColor: Color = LocalAuraTokens.current.surfaceElevated.copy(alpha = 0.72f),
) {
    val aura = LocalAuraTokens.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1f,
        animationSpec = aura.motion.microTween(),
        label = "auraIconScale",
    )

    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = CircleShape,
        color = containerColor,
        border = BorderStroke(0.75.dp, aura.borderSubtle),
        modifier = modifier.size(size).scale(scale),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = contentDescription,
                tint = tint,
                modifier = Modifier.size(size * 0.50f),
            )
        }
    }
}

@Composable
fun AuraCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = LocalAuraTokens.current.surface.copy(alpha = LocalAuraTokens.current.cardAlpha),
    cornerRadius: Dp = LocalAuraTokens.current.cornerRadius,
    content: @Composable ColumnScope.() -> Unit,
) {
    val aura = LocalAuraTokens.current
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(0.75.dp, aura.borderSubtle),
    ) {
        Column(content = content)
    }
}

@Composable
fun AuraTrackRow(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    isPlaying: Boolean = false,
    isActive: Boolean = false,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    val aura = LocalAuraTokens.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(AuraRadius.md))
            .background(if (isActive) aura.primary.copy(alpha = 0.14f) else Color.Transparent)
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick,
            )
            .padding(horizontal = AuraSpacing.sm, vertical = AuraSpacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(RoundedCornerShape(AuraRadius.sm))
                .background(aura.surfaceElevated),
            contentAlignment = Alignment.Center,
        ) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            if (isPlaying) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.45f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.graphic_eq),
                        contentDescription = null,
                        tint = aura.accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
        Spacer(Modifier.width(AuraSpacing.sm))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isActive) aura.primary else aura.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = aura.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (trailing != null) {
            Spacer(Modifier.width(AuraSpacing.xs))
            trailing()
        }
    }
}

@Composable
fun AuraAlbumCard(
    title: String,
    subtitle: String,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onLongClick: (() -> Unit)? = null,
    width: Dp = AuraComponentSizes.albumCardWidth,
) {
    val aura = LocalAuraTokens.current
    Column(
        modifier = modifier
            .width(width)
            .clip(RoundedCornerShape(AuraRadius.lg))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(4.dp),
    ) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(width - 8.dp)
                .clip(RoundedCornerShape(AuraRadius.md))
                .background(aura.surfaceElevated),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = aura.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = aura.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun AuraArtistCard(
    name: String,
    subtitle: String?,
    thumbnailUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 112.dp,
) {
    val aura = LocalAuraTokens.current
    Column(
        modifier = modifier
            .width(size + 12.dp)
            .clip(RoundedCornerShape(AuraRadius.lg))
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AsyncImage(
            model = thumbnailUrl,
            contentDescription = name,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .border(1.dp, aura.borderSubtle, CircleShape)
                .background(aura.surfaceElevated),
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall,
            color = aura.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
        )
        if (!subtitle.isNullOrBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = aura.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
fun AuraSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: (String) -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    onBackClick: (() -> Unit)? = null,
) {
    val aura = LocalAuraTokens.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp),
        shape = RoundedCornerShape(AuraRadius.pill),
        color = aura.surfaceElevated.copy(alpha = 0.88f),
        border = BorderStroke(1.dp, aura.borderSubtle),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBackClick != null) {
                Icon(
                    painter = painterResource(R.drawable.arrow_back),
                    contentDescription = null,
                    tint = aura.iconTint,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable(onClick = onBackClick),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.search),
                    contentDescription = null,
                    tint = aura.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(Modifier.width(10.dp))
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge,
                        color = aura.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = aura.textPrimary),
                    cursorBrush = SolidColor(aura.primary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onSearch(query) }),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (query.isNotEmpty()) {
                Icon(
                    painter = painterResource(R.drawable.close),
                    contentDescription = null,
                    tint = aura.textSecondary,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onQueryChange("") },
                )
            }
        }
    }
}

@Composable
fun AuraSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    onValueChangeFinished: (() -> Unit)? = null,
) {
    val aura = LocalAuraTokens.current
    Slider(
        value = value,
        onValueChange = onValueChange,
        valueRange = valueRange,
        onValueChangeFinished = onValueChangeFinished,
        colors = SliderDefaults.colors(
            thumbColor = aura.primary,
            activeTrackColor = aura.primary,
            inactiveTrackColor = aura.textSecondary.copy(alpha = 0.24f),
        ),
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuraBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val aura = LocalAuraTokens.current
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        containerColor = aura.surface,
        contentColor = aura.textPrimary,
        shape = RoundedCornerShape(topStart = AuraRadius.xl, topEnd = AuraRadius.xl),
        modifier = modifier,
        content = content,
    )
}

@Composable
fun AuraDialog(
    title: String,
    onDismiss: () -> Unit,
    confirmLabel: String,
    onConfirm: () -> Unit,
    dismissLabel: String? = null,
    content: @Composable () -> Unit,
) {
    val aura = LocalAuraTokens.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = aura.surface,
        titleContentColor = aura.textPrimary,
        textContentColor = aura.textSecondary,
        shape = RoundedCornerShape(AuraRadius.xl),
        title = { Text(title, style = MaterialTheme.typography.titleLarge) },
        text = content,
        confirmButton = {
            Button(
                onClick = onConfirm,
                shape = RoundedCornerShape(AuraRadius.pill),
                colors = ButtonDefaults.buttonColors(containerColor = aura.primary),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = dismissLabel?.let { label ->
            {
                TextButton(onClick = onDismiss) {
                    Text(label, color = aura.textSecondary)
                }
            }
        },
    )
}

@Composable
fun AuraSkeleton(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = AuraRadius.md,
) {
    val aura = LocalAuraTokens.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(aura.surfaceElevated.copy(alpha = 0.65f)),
    )
}

@Composable
fun AuraEmptyState(
    title: String,
    subtitle: String,
    iconRes: Int = R.drawable.music_note,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(AuraSpacing.xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Surface(
            shape = CircleShape,
            color = aura.primary.copy(alpha = 0.14f),
            modifier = Modifier.size(64.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = aura.primary,
                    modifier = Modifier.size(30.dp),
                )
            }
        }
        Spacer(Modifier.height(AuraSpacing.md))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = aura.textPrimary,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(AuraSpacing.xxs))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = aura.textSecondary,
            textAlign = TextAlign.Center,
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(AuraSpacing.md))
            AuraButton(text = actionLabel, onClick = onAction)
        }
    }
}

@Composable
fun AuraThemePicker(
    selectedPreset: AuraThemePresetId,
    onSelectPreset: (AuraThemePresetId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val aura = LocalAuraTokens.current
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = AuraSpacing.md),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(AuraThemePresetId.entries) { preset ->
            val isSelected = preset == selectedPreset
            val swatchColor = Color(preset.seedHex.toInt())
            AuraCard(
                onClick = { onSelectPreset(preset) },
                containerColor = if (isSelected) aura.primary.copy(alpha = 0.22f) else aura.surfaceElevated,
                cornerRadius = AuraRadius.lg,
                modifier = Modifier.width(116.dp),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.Start,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(swatchColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) aura.accent else aura.borderSubtle,
                                shape = CircleShape,
                            ),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = preset.displayName,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) aura.primary else aura.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
