/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.music.ui.theme

import android.graphics.Bitmap
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.SaverScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.palette.graphics.Palette
import com.materialkolor.PaletteStyle
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.rememberDynamicColorScheme
import com.materialkolor.score.Score
import com.metrolist.music.constants.MuzyThemePreset

val MuzyObsidian = Color(0xFF0B0B10)
val MuzySurface = Color(0xFF15151F)
val MuzySurfaceElevated = Color(0xFF1D1D2B)
val MuzyElectricViolet = Color(0xFF8B5CF6)
val MuzyDeepViolet = Color(0xFF6D28D9)
val MuzyAqua = Color(0xFF2DE2CE)
val MuzyPearlWhite = Color(0xFFF5F5FA)

val DefaultThemeColor = MuzyElectricViolet

@Composable
fun MetrolistTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    themeColor: Color = DefaultThemeColor,
    themePreset: MuzyThemePreset = MuzyThemePreset.MUZY_SIGNATURE,
    highContrast: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    val effectiveDark = when (themePreset) {
        MuzyThemePreset.LIGHT_MODE -> false
        MuzyThemePreset.PURE_AMOLED,
        MuzyThemePreset.MIDNIGHT_VIOLET,
        MuzyThemePreset.OCEAN_AQUA -> true
        else -> darkTheme
    }

    val effectiveSeedColor = when (themePreset) {
        MuzyThemePreset.MIDNIGHT_VIOLET -> MuzyDeepViolet
        MuzyThemePreset.OCEAN_AQUA -> MuzyAqua
        MuzyThemePreset.MUZY_SIGNATURE -> if (themeColor == DefaultThemeColor) MuzyElectricViolet else themeColor
        else -> themeColor
    }

    val useSystemDynamicColor =
        (themePreset == MuzyThemePreset.MATERIAL_YOU ||
            (themePreset == MuzyThemePreset.FOLLOW_SYSTEM && themeColor == DefaultThemeColor)) &&
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val baseColorScheme = if (useSystemDynamicColor) {
        if (effectiveDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        rememberDynamicColorScheme(
            seedColor = effectiveSeedColor,
            isDark = effectiveDark,
            specVersion = ColorSpec.SpecVersion.SPEC_2025,
            style = if (themePreset == MuzyThemePreset.MUZY_SIGNATURE) PaletteStyle.Vibrant else PaletteStyle.TonalSpot
        )
    }

    val styledColorScheme = remember(baseColorScheme, themePreset, effectiveDark, themeColor) {
        if (!effectiveDark) {
            baseColorScheme
        } else {
            when (themePreset) {
                MuzyThemePreset.MUZY_SIGNATURE -> {
                    if (themeColor == DefaultThemeColor) {
                        baseColorScheme.copy(
                            primary = MuzyElectricViolet,
                            onPrimary = MuzyPearlWhite,
                            primaryContainer = MuzyDeepViolet,
                            onPrimaryContainer = MuzyPearlWhite,
                            secondary = MuzyAqua,
                            onSecondary = MuzyObsidian,
                            tertiary = MuzyAqua,
                            background = MuzyObsidian,
                            onBackground = MuzyPearlWhite,
                            surface = MuzyObsidian,
                            onSurface = MuzyPearlWhite,
                            surfaceVariant = MuzySurface,
                            surfaceContainerLowest = Color(0xFF07070B),
                            surfaceContainerLow = Color(0xFF101018),
                            surfaceContainer = MuzySurface,
                            surfaceContainerHigh = MuzySurfaceElevated,
                            surfaceContainerHighest = Color(0xFF252538),
                        )
                    } else {
                        baseColorScheme
                    }
                }
                MuzyThemePreset.MIDNIGHT_VIOLET -> baseColorScheme.copy(
                    primary = MuzyElectricViolet,
                    primaryContainer = MuzyDeepViolet,
                    background = Color(0xFF0B0816),
                    surface = Color(0xFF0B0816),
                    surfaceContainer = Color(0xFF151026),
                    surfaceContainerHigh = Color(0xFF1E1736),
                )
                MuzyThemePreset.OCEAN_AQUA -> baseColorScheme.copy(
                    primary = MuzyAqua,
                    onPrimary = MuzyObsidian,
                    secondary = MuzyElectricViolet,
                    background = Color(0xFF071216),
                    surface = Color(0xFF071216),
                    surfaceContainer = Color(0xFF0F1E24),
                    surfaceContainerHigh = Color(0xFF162A32),
                )
                else -> baseColorScheme
            }
        }
    }

    val colorScheme = remember(styledColorScheme, pureBlack, effectiveDark, themePreset, highContrast) {
        val blackAdjusted = if (effectiveDark && (pureBlack || themePreset == MuzyThemePreset.PURE_AMOLED)) {
            styledColorScheme.pureBlack(true)
        } else {
            styledColorScheme
        }
        if (highContrast) {
            if (effectiveDark) {
                blackAdjusted.copy(
                    onSurface = Color.White,
                    onBackground = Color.White,
                    onSurfaceVariant = Color(0xFFE2E2EC),
                    outline = Color(0xFFB4B4CC),
                )
            } else {
                blackAdjusted.copy(
                    onSurface = Color.Black,
                    onBackground = Color.Black,
                    onSurfaceVariant = Color(0xFF1E1E28),
                    outline = Color(0xFF444458),
                )
            }
        } else {
            blackAdjusted
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}

fun Bitmap.extractThemeColor(): Color = Color(
    Palette.from(this)
        .maximumColorCount(8)
        .generate()
        .rankedColors(1, DefaultThemeColor.toArgb())
        .first()
)

internal fun Palette.rankedColors(
    desiredColorCount: Int,
    fallbackColor: Int,
): List<Int> = Score.score(
    swatches.associate { it.rgb to it.population },
    desiredColorCount,
    fallbackColor,
    true,
)

fun ColorScheme.pureBlack(apply: Boolean) =
    if (apply) copy(
        surface = Color.Black,
        background = Color.Black
    ) else this

val ColorSaver = object : Saver<Color, Int> {
    override fun restore(value: Int): Color = Color(value)
    override fun SaverScope.save(value: Color): Int = value.toArgb()
}
