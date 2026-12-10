/**
 * MUZY AURA v2.0.0 — Design System Tokens & Theme Engine
 * Designed by Suhail Butt | Licensed under GPL-3.0
 */

package com.metrolist.music.ui.aura

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.metrolist.music.R
import com.metrolist.music.constants.AuraAnimationMode
import com.metrolist.music.constants.AuraThemePresetId
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.max
import kotlin.math.min

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans, FontWeight.ExtraBold),
)

val ManropeFamily = FontFamily(
    Font(R.font.manrope, FontWeight.Normal),
    Font(R.font.manrope, FontWeight.Medium),
    Font(R.font.manrope, FontWeight.SemiBold),
    Font(R.font.manrope, FontWeight.Bold),
)

val AuraTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.ExtraBold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.8).sp,
    ),
    displaySmall = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.4).sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.2).sp,
    ),
    titleLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
    ),
    titleSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp,
        lineHeight = 19.sp,
    ),
    bodySmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 11.5.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.2.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = ManropeFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 10.sp,
        lineHeight = 13.sp,
        letterSpacing = 0.3.sp,
    ),
)

object AuraSpacing {
    val xxs: Dp = 4.dp
    val xs: Dp = 8.dp
    val sm: Dp = 12.dp
    val md: Dp = 16.dp
    val lg: Dp = 20.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp
}

object AuraRadius {
    val sm: Dp = 10.dp
    val md: Dp = 16.dp
    val lg: Dp = 22.dp
    val xl: Dp = 28.dp
    val pill: Dp = 999.dp
}

object AuraIconSizes {
    val sm: Dp = 16.dp
    val md: Dp = 22.dp
    val lg: Dp = 28.dp
    val xl: Dp = 34.dp
}

object AuraComponentSizes {
    val buttonHeight: Dp = 48.dp
    val iconButtonSize: Dp = 42.dp
    val trackRowHeight: Dp = 64.dp
    val miniPlayerHeight: Dp = 68.dp
    val navDockHeight: Dp = 66.dp
    val albumCardWidth: Dp = 156.dp
}

@Immutable
data class AuraMotionTokens(
    val mode: AuraAnimationMode = AuraAnimationMode.BALANCED,
    val reducedMotion: Boolean = false,
) {
    private val factor: Float
        get() = if (reducedMotion) 0f else mode.durationScale

    val microMs: Int get() = if (reducedMotion) 0 else (140 * factor).toInt().coerceIn(40, 220)
    val normalMs: Int get() = if (reducedMotion) 0 else (240 * factor).toInt().coerceIn(60, 340)
    val playerMs: Int get() = if (reducedMotion) 0 else (360 * factor).toInt().coerceIn(80, 480)
    val easing = CubicBezierEasing(0.22f, 1.0f, 0.36f, 1.0f)

    fun <T> normalTween() = tween<T>(durationMillis = normalMs, easing = easing)
    fun <T> microTween() = tween<T>(durationMillis = microMs, easing = easing)
    fun <T> playerSpring() = spring<T>(
        dampingRatio = if (reducedMotion) Spring.DampingRatioNoBouncy else Spring.DampingRatioLowBouncy,
        stiffness = if (reducedMotion) Spring.StiffnessHigh else Spring.StiffnessMediumLow,
    )
}

@Serializable
data class AuraCustomThemeConfig(
    val name: String = "My Aura",
    val primaryHex: Long = 0xFFC4A6FF,
    val accentHex: Long = 0xFF2DE2CE,
    val secondaryHex: Long = 0xFF8B5CF6,
    val backgroundHex: Long = 0xFF0A0A0F,
    val surfaceHex: Long = 0xFF141420,
    val textHex: Long = 0xFFF5F5FA,
    val iconHex: Long = 0xFFD8D8E8,
    val playerGradientStartHex: Long = 0xFF1E1338,
    val playerGradientEndHex: Long = 0xFF0A0A0F,
    val lyricsHighlightHex: Long = 0xFFC4A6FF,
    val cardAlpha: Float = 0.86f,
    val cornerRadiusDp: Float = 20f,
    val blurIntensityDp: Float = 24f,
    val animationIntensity: Float = 1.0f,
) {
    fun toJson(): String = auraJson.encodeToString(this)

    fun contrastRatio(): Float {
        val l1 = Color(textHex.toInt()).luminance()
        val l2 = Color(backgroundHex.toInt()).luminance()
        val lighter = max(l1, l2)
        val darker = min(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    companion object {
        private val auraJson = Json { ignoreUnknownKeys = true; isLenient = true; encodeDefaults = true }

        fun fromJson(raw: String?): AuraCustomThemeConfig? =
            if (raw.isNullOrBlank()) null else runCatching { auraJson.decodeFromString<AuraCustomThemeConfig>(raw) }.getOrNull()

        fun decodeList(raw: String?): List<AuraCustomThemeConfig> =
            if (raw.isNullOrBlank()) emptyList() else runCatching { auraJson.decodeFromString<List<AuraCustomThemeConfig>>(raw) }.getOrDefault(emptyList())

        fun encodeList(list: List<AuraCustomThemeConfig>): String = auraJson.encodeToString(list)
    }
}

@Immutable
data class AuraTokens(
    val presetId: AuraThemePresetId = AuraThemePresetId.AURA_VIOLET,
    val isDark: Boolean = true,
    val primary: Color = Color(0xFFC4A6FF),
    val accent: Color = Color(0xFF2DE2CE),
    val secondary: Color = Color(0xFF8B5CF6),
    val background: Color = Color(0xFF0A0A0F),
    val surface: Color = Color(0xFF141420),
    val surfaceElevated: Color = Color(0xFF1C1C2C),
    val textPrimary: Color = Color(0xFFF5F5FA),
    val textSecondary: Color = Color(0xFFA6A6C2),
    val iconTint: Color = Color(0xFFE0E0F0),
    val borderSubtle: Color = Color(0x26FFFFFF),
    val playerGradientStart: Color = Color(0xFF20163A),
    val playerGradientEnd: Color = Color(0xFF0A0A0F),
    val lyricsHighlight: Color = Color(0xFFC4A6FF),
    val cardAlpha: Float = 0.86f,
    val cornerRadius: Dp = 20.dp,
    val blurIntensity: Dp = 24.dp,
    val motion: AuraMotionTokens = AuraMotionTokens(),
)

val LocalAuraTokens = staticCompositionLocalOf { AuraTokens() }

object AuraThemePresets {
    fun tokensFor(
        preset: AuraThemePresetId,
        artworkSeed: Color?,
        systemDark: Boolean,
        customConfig: AuraCustomThemeConfig?,
        useCustom: Boolean,
        motion: AuraMotionTokens,
    ): AuraTokens {
        if (useCustom && customConfig != null) {
            val bg = Color(customConfig.backgroundHex.toInt())
            val isDark = bg.luminance() < 0.5f
            val txt = Color(customConfig.textHex.toInt())
            val safeTxt = if (customConfig.contrastRatio() < 3.0f) {
                if (isDark) Color(0xFFF5F5FA) else Color(0xFF101018)
            } else {
                txt
            }
            return AuraTokens(
                presetId = preset,
                isDark = isDark,
                primary = Color(customConfig.primaryHex.toInt()),
                accent = Color(customConfig.accentHex.toInt()),
                secondary = Color(customConfig.secondaryHex.toInt()),
                background = bg,
                surface = Color(customConfig.surfaceHex.toInt()),
                surfaceElevated = if (isDark) Color(customConfig.surfaceHex.toInt()).copy(alpha = 0.95f) else Color.White,
                textPrimary = safeTxt,
                textSecondary = safeTxt.copy(alpha = 0.68f),
                iconTint = Color(customConfig.iconHex.toInt()),
                borderSubtle = if (isDark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.10f),
                playerGradientStart = Color(customConfig.playerGradientStartHex.toInt()),
                playerGradientEnd = Color(customConfig.playerGradientEndHex.toInt()),
                lyricsHighlight = Color(customConfig.lyricsHighlightHex.toInt()),
                cardAlpha = customConfig.cardAlpha.coerceIn(0.4f, 1f),
                cornerRadius = customConfig.cornerRadiusDp.dp,
                blurIntensity = customConfig.blurIntensityDp.dp,
                motion = motion,
            )
        }

        return when (preset) {
            AuraThemePresetId.AURA_VIOLET -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFC4A6FF),
                accent = Color(0xFF2DE2CE),
                secondary = Color(0xFF8B5CF6),
                background = Color(0xFF0A0A10),
                surface = Color(0xFF141421),
                surfaceElevated = Color(0xFF1D1D2E),
                textPrimary = Color(0xFFF5F5FA),
                textSecondary = Color(0xFFA2A2BE),
                playerGradientStart = Color(0xFF241640),
                playerGradientEnd = Color(0xFF0A0A10),
                lyricsHighlight = Color(0xFFC4A6FF),
                motion = motion,
            )
            AuraThemePresetId.OBSIDIAN_AMOLED -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFC4A6FF),
                accent = Color(0xFF2DE2CE),
                secondary = Color(0xFF7C3AED),
                background = Color(0xFF000000),
                surface = Color(0xFF0B0B10),
                surfaceElevated = Color(0xFF14141D),
                textPrimary = Color(0xFFFFFFFF),
                textSecondary = Color(0xFF9C9CB5),
                playerGradientStart = Color(0xFF161026),
                playerGradientEnd = Color(0xFF000000),
                lyricsHighlight = Color(0xFF2DE2CE),
                motion = motion,
            )
            AuraThemePresetId.OCEAN_BLUE -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFF72C9FF),
                accent = Color(0xFF38BDF8),
                secondary = Color(0xFF0284C7),
                background = Color(0xFF061018),
                surface = Color(0xFF0E1B26),
                surfaceElevated = Color(0xFF152636),
                playerGradientStart = Color(0xFF0C2D48),
                playerGradientEnd = Color(0xFF061018),
                lyricsHighlight = Color(0xFF72C9FF),
                motion = motion,
            )
            AuraThemePresetId.ROSE_GOLD -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFF2B4AF),
                accent = Color(0xFFFDA4AF),
                secondary = Color(0xFFBE7C76),
                background = Color(0xFF120C0D),
                surface = Color(0xFF1D1416),
                surfaceElevated = Color(0xFF281C1F),
                playerGradientStart = Color(0xFF361F23),
                playerGradientEnd = Color(0xFF120C0D),
                lyricsHighlight = Color(0xFFF2B4AF),
                motion = motion,
            )
            AuraThemePresetId.EMERALD -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFF6EE7B7),
                accent = Color(0xFF34D399),
                secondary = Color(0xFF059669),
                background = Color(0xFF06120E),
                surface = Color(0xFF0D1E18),
                surfaceElevated = Color(0xFF132A22),
                playerGradientStart = Color(0xFF0E3326),
                playerGradientEnd = Color(0xFF06120E),
                lyricsHighlight = Color(0xFF6EE7B7),
                motion = motion,
            )
            AuraThemePresetId.CRIMSON -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFFF626F),
                accent = Color(0xFFFB7185),
                secondary = Color(0xFFE11D48),
                background = Color(0xFF12070A),
                surface = Color(0xFF1D0D11),
                surfaceElevated = Color(0xFF2A141A),
                playerGradientStart = Color(0xFF3C111B),
                playerGradientEnd = Color(0xFF12070A),
                lyricsHighlight = Color(0xFFFF626F),
                motion = motion,
            )
            AuraThemePresetId.SUNSET -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFFFBC78),
                accent = Color(0xFFF97316),
                secondary = Color(0xFFFB923C),
                background = Color(0xFF130D08),
                surface = Color(0xFF1F160E),
                surfaceElevated = Color(0xFF2B1F15),
                playerGradientStart = Color(0xFF3D2412),
                playerGradientEnd = Color(0xFF130D08),
                lyricsHighlight = Color(0xFFFFBC78),
                motion = motion,
            )
            AuraThemePresetId.ARCTIC -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFACE7EB),
                accent = Color(0xFF67E8F9),
                secondary = Color(0xFF06B6D4),
                background = Color(0xFF081214),
                surface = Color(0xFF101F23),
                surfaceElevated = Color(0xFF172C31),
                playerGradientStart = Color(0xFF12333B),
                playerGradientEnd = Color(0xFF081214),
                lyricsHighlight = Color(0xFFACE7EB),
                motion = motion,
            )
            AuraThemePresetId.MIDNIGHT_PURPLE -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFA78BFA),
                accent = Color(0xFFC084FC),
                secondary = Color(0xFF6D28D9),
                background = Color(0xFF0B0716),
                surface = Color(0xFF150E29),
                surfaceElevated = Color(0xFF20153D),
                playerGradientStart = Color(0xFF2B1858),
                playerGradientEnd = Color(0xFF0B0716),
                lyricsHighlight = Color(0xFFA78BFA),
                motion = motion,
            )
            AuraThemePresetId.SAKURA_PINK -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFF9A8D4),
                accent = Color(0xFFF472B6),
                secondary = Color(0xFFDB2777),
                background = Color(0xFF140A10),
                surface = Color(0xFF21111B),
                surfaceElevated = Color(0xFF2E1826),
                playerGradientStart = Color(0xFF3E1830),
                playerGradientEnd = Color(0xFF140A10),
                lyricsHighlight = Color(0xFFF9A8D4),
                motion = motion,
            )
            AuraThemePresetId.CYBER_NEON -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFF2DE2CE),
                accent = Color(0xFFE879F9),
                secondary = Color(0xFF8B5CF6),
                background = Color(0xFF060711),
                surface = Color(0xFF101326),
                surfaceElevated = Color(0xFF191E3A),
                playerGradientStart = Color(0xFF1E1342),
                playerGradientEnd = Color(0xFF060711),
                lyricsHighlight = Color(0xFF2DE2CE),
                motion = motion,
            )
            AuraThemePresetId.CHAMPAGNE_GOLD -> AuraTokens(
                presetId = preset,
                isDark = true,
                primary = Color(0xFFE6C77A),
                accent = Color(0xFFFDE68A),
                secondary = Color(0xFFB48C3E),
                background = Color(0xFF110F0A),
                surface = Color(0xFF1C1911),
                surfaceElevated = Color(0xFF282319),
                playerGradientStart = Color(0xFF362D18),
                playerGradientEnd = Color(0xFF110F0A),
                lyricsHighlight = Color(0xFFE6C77A),
                motion = motion,
            )
            AuraThemePresetId.PEARL_WHITE -> AuraTokens(
                presetId = preset,
                isDark = false,
                primary = Color(0xFF6D28D9),
                accent = Color(0xFF0D9488),
                secondary = Color(0xFF8B5CF6),
                background = Color(0xFFF7F7FC),
                surface = Color(0xFFFFFFFF),
                surfaceElevated = Color(0xFFEEEEF8),
                textPrimary = Color(0xFF11111C),
                textSecondary = Color(0xFF565670),
                iconTint = Color(0xFF1E1E2E),
                borderSubtle = Color.Black.copy(alpha = 0.08f),
                playerGradientStart = Color(0xFFE8E2FA),
                playerGradientEnd = Color(0xFFF7F7FC),
                lyricsHighlight = Color(0xFF6D28D9),
                motion = motion,
            )
            AuraThemePresetId.MATERIAL_YOU,
            AuraThemePresetId.DYNAMIC_ARTWORK -> {
                val seed = artworkSeed ?: Color(0xFFC4A6FF)
                val dark = systemDark
                val safePrimary = if (dark && seed.luminance() < 0.3f) {
                    Color(0xFFC4A6FF)
                } else {
                    seed
                }
                AuraTokens(
                    presetId = preset,
                    isDark = dark,
                    primary = safePrimary,
                    accent = Color(0xFF2DE2CE),
                    secondary = safePrimary.copy(alpha = 0.85f),
                    background = if (dark) Color(0xFF0B0B11) else Color(0xFFF7F7FC),
                    surface = if (dark) Color(0xFF151521) else Color(0xFFFFFFFF),
                    surfaceElevated = if (dark) Color(0xFF1F1F30) else Color(0xFFEEEEF7),
                    textPrimary = if (dark) Color(0xFFF5F5FA) else Color(0xFF11111C),
                    textSecondary = if (dark) Color(0xFFA2A2BE) else Color(0xFF565670),
                    iconTint = if (dark) Color(0xFFE5E5F5) else Color(0xFF1E1E2E),
                    borderSubtle = if (dark) Color.White.copy(alpha = 0.12f) else Color.Black.copy(alpha = 0.08f),
                    playerGradientStart = safePrimary.copy(alpha = if (dark) 0.34f else 0.24f),
                    playerGradientEnd = if (dark) Color(0xFF0B0B11) else Color(0xFFF7F7FC),
                    lyricsHighlight = safePrimary,
                    motion = motion,
                )
            }
        }
    }
}

@Composable
fun AuraTheme(
    preset: AuraThemePresetId = AuraThemePresetId.AURA_VIOLET,
    artworkSeed: Color? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    pureBlack: Boolean = false,
    highContrast: Boolean = false,
    animationMode: AuraAnimationMode = AuraAnimationMode.BALANCED,
    reducedMotion: Boolean = false,
    customThemeJson: String? = null,
    useCustomTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val motion = remember(animationMode, reducedMotion) {
        AuraMotionTokens(mode = animationMode, reducedMotion = reducedMotion)
    }
    val customConfig = remember(customThemeJson) { AuraCustomThemeConfig.fromJson(customThemeJson) }
    val rawTokens = remember(preset, artworkSeed, darkTheme, customConfig, useCustomTheme, motion, pureBlack, highContrast) {
        val base = AuraThemePresets.tokensFor(preset, artworkSeed, darkTheme, customConfig, useCustomTheme, motion)
        val withPureBlack = if (pureBlack && base.isDark) {
            base.copy(background = Color.Black, surface = Color(0xFF08080C), playerGradientEnd = Color.Black)
        } else {
            base
        }
        if (highContrast) {
            withPureBlack.copy(
                textPrimary = if (withPureBlack.isDark) Color.White else Color.Black,
                textSecondary = if (withPureBlack.isDark) Color(0xFFE4E4F0) else Color(0xFF202030),
                borderSubtle = if (withPureBlack.isDark) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.30f),
            )
        } else {
            withPureBlack
        }
    }

    val animSpec = remember(motion) { motion.normalTween<Color>() }
    val primary by animateColorAsState(rawTokens.primary, animSpec, label = "auraPrimary")
    val accent by animateColorAsState(rawTokens.accent, animSpec, label = "auraAccent")
    val background by animateColorAsState(rawTokens.background, animSpec, label = "auraBg")
    val surface by animateColorAsState(rawTokens.surface, animSpec, label = "auraSurface")
    val surfaceElevated by animateColorAsState(rawTokens.surfaceElevated, animSpec, label = "auraSurfaceElev")

    val tokens = rawTokens.copy(
        primary = primary,
        accent = accent,
        background = background,
        surface = surface,
        surfaceElevated = surfaceElevated,
    )

    val colorScheme: ColorScheme = if (preset == AuraThemePresetId.MATERIAL_YOU && !useCustomTheme && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val sys = if (tokens.isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (pureBlack && tokens.isDark) sys.copy(background = Color.Black, surface = Color.Black) else sys
    } else if (tokens.isDark) {
        darkColorScheme(
            primary = tokens.primary,
            onPrimary = if (tokens.primary.luminance() > 0.45f) Color(0xFF0A0A10) else Color.White,
            primaryContainer = tokens.secondary.copy(alpha = 0.32f),
            onPrimaryContainer = tokens.textPrimary,
            secondary = tokens.accent,
            onSecondary = if (tokens.accent.luminance() > 0.45f) Color(0xFF0A0A10) else Color.White,
            tertiary = tokens.secondary,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.background,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surface,
            onSurfaceVariant = tokens.textSecondary,
            surfaceContainerLowest = tokens.background,
            surfaceContainerLow = tokens.surface,
            surfaceContainer = tokens.surface,
            surfaceContainerHigh = tokens.surfaceElevated,
            surfaceContainerHighest = tokens.surfaceElevated,
            outline = tokens.borderSubtle,
        )
    } else {
        lightColorScheme(
            primary = tokens.primary,
            onPrimary = Color.White,
            primaryContainer = tokens.primary.copy(alpha = 0.16f),
            onPrimaryContainer = tokens.textPrimary,
            secondary = tokens.accent,
            onSecondary = Color.White,
            background = tokens.background,
            onBackground = tokens.textPrimary,
            surface = tokens.background,
            onSurface = tokens.textPrimary,
            surfaceVariant = tokens.surfaceElevated,
            onSurfaceVariant = tokens.textSecondary,
            surfaceContainer = tokens.surface,
            surfaceContainerHigh = tokens.surfaceElevated,
            outline = tokens.borderSubtle,
        )
    }

    CompositionLocalProvider(LocalAuraTokens provides tokens) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AuraTypography,
            content = content,
        )
    }
}
