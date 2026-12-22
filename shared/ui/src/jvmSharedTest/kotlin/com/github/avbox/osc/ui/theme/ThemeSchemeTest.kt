package com.github.avbox.osc.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

class ThemeSchemeTest {

    @Test
    fun lightSchemeUsesFixedNeutralsAndAccentOnly() {
        val scheme = pureColorScheme(0xFF1B6EF3.toInt(), dark = false)

        assertEquals(Color(0xFFF7F7F8), scheme.background)
        assertEquals(Color(0xFFF7F7F8), scheme.surface)
        assertEquals(Color.White, scheme.surfaceBright)
        assertEquals(Color(0xFFEFEFF1), scheme.surfaceContainer)
        assertEquals(Color(0xFF1A1A1C), scheme.onSurface)
        assertEquals(Color(0xFF6B6B70), scheme.onSurfaceVariant)
        assertEquals(Color(0xFFE2E2E6), scheme.outlineVariant)
        assertEquals(Color.Transparent, scheme.surfaceTint)
        assertTrue(scheme.secondary.red == scheme.secondary.green)
        assertTrue(scheme.tertiary.green == scheme.tertiary.blue)
        assertTrue(contrast(scheme.primary, scheme.onPrimary) >= 4.5f)
        assertTrue(contrast(scheme.onPrimaryContainer, scheme.primaryContainer) >= 4.5f)
    }

    @Test
    fun darkAndPureBlackSchemesUseFixedNeutrals() {
        val dark = pureColorScheme(0xFF1B6EF3.toInt(), dark = true)
        val pureBlack = pureColorScheme(0xFF1B6EF3.toInt(), dark = true, pureBlack = true)

        assertEquals(Color(0xFF101012), dark.background)
        assertEquals(Color(0xFF1C1C1F), dark.surfaceBright)
        assertEquals(Color(0xFF2A2A2E), dark.surfaceContainer)
        assertEquals(Color(0xFFF2F2F4), dark.onSurface)
        assertEquals(Color(0xFF9A9AA0), dark.onSurfaceVariant)
        assertEquals(Color(0xFF2E2E33), dark.outlineVariant)
        assertEquals(Color.Black, pureBlack.background)
        assertEquals(Color.Black, pureBlack.surface)
        assertEquals(Color.Transparent, dark.surfaceTint)
        assertTrue(contrast(dark.primary, dark.background) >= 4.5f)
        assertTrue(contrast(dark.primary, dark.onPrimary) >= 4.5f)
    }

    @Test
    fun paleAccentIsClampedForContrast() {
        val light = pureColorScheme(0xFFFFFF00.toInt(), dark = false)
        val dark = pureColorScheme(0xFF000080.toInt(), dark = true)

        assertTrue(contrast(light.primary, Color.White) >= 4.5f)
        assertTrue(contrast(dark.primary, dark.background) >= 4.5f)
    }

    private fun contrast(first: Color, second: Color): Float {
        fun luminance(color: Color): Float {
            fun linear(channel: Float): Float =
                if (channel <= 0.04045f) channel / 12.92f
                else ((channel + 0.055f) / 1.055f).pow(2.4f)
            return 0.2126f * linear(color.red) +
                0.7152f * linear(color.green) +
                0.0722f * linear(color.blue)
        }
        val firstLuminance = luminance(first)
        val secondLuminance = luminance(second)
        return (max(firstLuminance, secondLuminance) + 0.05f) /
            (min(firstLuminance, secondLuminance) + 0.05f)
    }
}
