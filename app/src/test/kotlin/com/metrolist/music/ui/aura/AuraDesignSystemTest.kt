package com.metrolist.music.ui.aura

import androidx.compose.ui.graphics.Color
import com.metrolist.music.constants.AuraAnimationMode
import com.metrolist.music.constants.AuraThemePresetId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuraDesignSystemTest {
    @Test
    fun allFifteenAuraPresetsResolveCleanly() {
        assertEquals(15, AuraThemePresetId.entries.size)
        for (preset in AuraThemePresetId.entries) {
            val tokens = AuraThemePresets.tokensFor(
                preset = preset,
                artworkSeed = Color(0xFF8B5CF6),
                systemDark = true,
                customConfig = null,
                useCustom = false,
                motion = AuraMotionTokens(mode = AuraAnimationMode.BALANCED, reducedMotion = false),
            )
            assertEquals(preset, tokens.presetId)
            assertTrue(tokens.cardAlpha in 0.4f..1.0f)
        }
    }

    @Test
    fun customThemeJsonSerializationAndContrastValidationWork() {
        val config = AuraCustomThemeConfig(
            name = "Test Aura",
            primaryHex = 0xFFC4A6FF,
            accentHex = 0xFF2DE2CE,
            backgroundHex = 0xFF0A0A0F,
            textHex = 0xFFF5F5FA,
            cornerRadiusDp = 18f,
            blurIntensityDp = 22f,
        )
        val decoded = AuraCustomThemeConfig.fromJson(config.toJson())
        assertNotNull(decoded)
        assertEquals("Test Aura", decoded?.name)
        assertEquals(18f, decoded?.cornerRadiusDp ?: 0f, 0.01f)
        assertTrue(config.contrastRatio() > 10f)

        val lowContrast = AuraCustomThemeConfig(
            backgroundHex = 0xFF222222,
            textHex = 0xFF333333,
        )
        assertTrue(lowContrast.contrastRatio() < 3.0f)

        val resolved = AuraThemePresets.tokensFor(
            preset = AuraThemePresetId.AURA_VIOLET,
            artworkSeed = null,
            systemDark = true,
            customConfig = lowContrast,
            useCustom = true,
            motion = AuraMotionTokens(),
        )
        // Automatically guards illegible custom text against dark background
        assertTrue(resolved.textPrimary != Color(0xFF333333))
    }

    @Test
    fun reducedMotionDisablesNonEssentialTiming() {
        val reduced = AuraMotionTokens(mode = AuraAnimationMode.ULTRA_FLUID, reducedMotion = true)
        assertEquals(0, reduced.microMs)
        assertEquals(0, reduced.normalMs)
        assertEquals(0, reduced.playerMs)

        val battery = AuraMotionTokens(mode = AuraAnimationMode.BATTERY_SAVER, reducedMotion = false)
        val ultra = AuraMotionTokens(mode = AuraAnimationMode.ULTRA_FLUID, reducedMotion = false)
        assertTrue(battery.normalMs < ultra.normalMs)
    }
}
