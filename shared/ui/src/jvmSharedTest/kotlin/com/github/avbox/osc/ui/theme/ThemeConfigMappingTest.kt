package com.github.avbox.osc.ui.theme

import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.util.DefaultThemeSeedArgb
import com.github.avbox.osc.util.ThemeContrast
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.github.avbox.osc.util.ThemeSpecVersion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeConfigMappingTest {

    @Test
    fun storedStyleNameResolvesToPaletteStyle() {
        assertEquals(PaletteStyle.Vibrant, paletteStyleByName("Vibrant"))
        assertEquals(PaletteStyle.FruitSalad, paletteStyleByName("FruitSalad"))
    }

    @Test
    fun blankStyleNameFallsBackToDefault() {
        assertEquals(DefaultPaletteStyle, paletteStyleByName(""))
    }

    @Test
    fun unknownStyleNameFallsBackToDefault() {
        assertEquals(DefaultPaletteStyle, paletteStyleByName("NoSuchStyle"))
    }

    @Test
    fun defaultConfigFollowsSystemTheme() {
        assertEquals(ThemeSource.SYSTEM, DefaultThemeConfig.source)
        assertEquals(ThemeMode.FOLLOW_SYSTEM, DefaultThemeConfig.mode)
        assertEquals(0, DefaultThemeConfig.contrast)
        assertEquals(PaletteStyle.Fidelity, DefaultThemeConfig.style)
        assertEquals(ThemeSpecVersion.SPEC_2021, DefaultThemeConfig.specVersion)
        assertTrue(DefaultThemeConfig.isDark(true))
        assertFalse(DefaultThemeConfig.isDark(false))
    }

    @Test
    fun defaultSeedIsPureSpecBlue() {
        assertEquals(0xFF0F6FD8.toInt(), DefaultThemeSeedArgb)
    }

    @Test
    fun defaultGenerationMatchesFidelitySpec2021Output() {
        // material-color-utilities 6.1.0 SchemeFidelity +
        // SPEC_2021 实测值（jar 直跑核过）：保真容器即种子色。
        val light = md3PureColorScheme(DefaultThemeSeedArgb, dark = false)
        assertEquals(Color(0xFF0057AE), light.primary)
        assertEquals(Color(0xFF0F6FD8), light.primaryContainer)
        assertEquals(Color(0xFFF9F9FF), light.surface)
        val dark = md3PureColorScheme(DefaultThemeSeedArgb, dark = true)
        assertEquals(Color(0xFFAAC7FF), dark.primary)
        assertEquals(Color(0xFF0F6FD8), dark.primaryContainer)
        assertEquals(Color(0xFF10131A), dark.surface)
    }

    @Test
    fun styleAndSpecVersionChangeGeneratedScheme() {
        // 色调点 + SPEC_2021 实测值，与默认保真不同。
        val tonal2021 = md3PureColorScheme(
            DefaultThemeSeedArgb,
            dark = false,
            style = PaletteStyle.TonalSpot,
            specVersion = ThemeSpecVersion.SPEC_2021,
        )
        assertEquals(Color(0xFF415F91), tonal2021.primary)
        assertEquals(Color(0xFFD6E3FF), tonal2021.primaryContainer)
        // 脏规范值回落默认 SPEC_2021（保真生成值不变）。
        val fallback = md3PureColorScheme(DefaultThemeSeedArgb, dark = false, specVersion = 1999)
        assertEquals(Color(0xFF0057AE), fallback.primary)
    }

    @Test
    fun paletteStylesFilteredBySpecVersion() {
        // 支持表 6.1.0 jar 实证：2021 原九种，2025 只
        // TonalSpot/Vibrant/Expressive/Neutral 四种，2026 只 CMF。
        val spec2021 = paletteStylesForSpec(ThemeSpecVersion.SPEC_2021)
        assertEquals(9, spec2021.size)
        assertFalse(PaletteStyle.Cmf in spec2021)
        assertEquals(
            setOf(
                PaletteStyle.TonalSpot,
                PaletteStyle.Vibrant,
                PaletteStyle.Expressive,
                PaletteStyle.Neutral,
            ),
            paletteStylesForSpec(ThemeSpecVersion.SPEC_2025).toSet(),
        )
        assertEquals(
            listOf(PaletteStyle.Cmf),
            paletteStylesForSpec(ThemeSpecVersion.SPEC_2026),
        )
    }

    @Test
    fun cmfGenerationIsTrueSpec2026DualSeed() {
        // SchemeCmf 双种子 SPEC_2026 实测（jar 直跑）：种子
        // #0F6FD8 + 次种子 #0B7E9C，次种子即 tertiaryContainer。
        val light = md3PureColorScheme(
            DefaultThemeSeedArgb,
            dark = false,
            style = PaletteStyle.Cmf,
            specVersion = ThemeSpecVersion.SPEC_2026,
        )
        assertEquals(Color(0xFF005DBA), light.primary)
        assertEquals(Color(0xFF0F6FD8), light.primaryContainer)
        assertEquals(Color(0xFF0B7E9C), light.tertiaryContainer)
        assertEquals(Color(0xFFF9F9FF), light.surface)
        val dark = md3PureColorScheme(
            DefaultThemeSeedArgb,
            dark = true,
            style = PaletteStyle.Cmf,
            specVersion = ThemeSpecVersion.SPEC_2026,
        )
        assertEquals(Color(0xFF609EFF), dark.primary)
        assertEquals(Color(0xFF0F6FD8), dark.primaryContainer)
        assertEquals(Color(0xFF080E19), dark.surface)
        // 与默认保真 2021 生成值不同，证明真 2026 生成。
        val fidelity = md3PureColorScheme(DefaultThemeSeedArgb, dark = false)
        assertTrue(light.primary != fidelity.primary)
    }

    @Test
    fun contrastLevelsChangeGeneratedScheme() {
        val standard = md3PureColorScheme(DefaultThemeSeedArgb, dark = false, ThemeContrast.STANDARD)
        val high = md3PureColorScheme(DefaultThemeSeedArgb, dark = false, ThemeContrast.HIGH)
        assertTrue(standard.primary != high.primary)
        assertEquals(Color(0xFF002B5C), high.primary)
    }

    @Test
    fun explicitModeOverridesSystemTheme() {
        assertFalse(DefaultThemeConfig.copy(mode = ThemeMode.LIGHT).isDark(true))
        assertTrue(DefaultThemeConfig.copy(mode = ThemeMode.DARK).isDark(false))
    }
}
