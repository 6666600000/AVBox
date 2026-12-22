package com.github.avbox.osc.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import com.materialkolor.PaletteStyle
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class ThemeSchemeTest {

    private fun config(source: Int, style: PaletteStyle = PaletteStyle.TonalSpot) = ThemeConfig(
        source = source,
        mode = ThemeMode.FOLLOW_SYSTEM,
        seedArgb = 0xFF1B6EF3.toInt(),
        style = style,
        pureBlack = false,
    )

    @Test
    fun customSourceGeneratesSchemeFromSeedAndStyle() {
        val tonal = resolveThemeScheme(null, config(ThemeSource.CUSTOM), dark = false)
        val vibrant = resolveThemeScheme(
            null,
            config(ThemeSource.CUSTOM, PaletteStyle.Vibrant),
            dark = false,
        )

        assertEquals(customScheme(0xFF1B6EF3.toInt(), false, PaletteStyle.TonalSpot), tonal)
        assertNotEquals(tonal.primary, vibrant.primary)
    }

    @Test
    fun systemSourceUsesPlatformSchemeWhenAvailable() {
        val platform = lightColorScheme()

        assertEquals(platform, resolveThemeScheme(platform, config(ThemeSource.SYSTEM), dark = false))
    }

    @Test
    fun systemSourceFallsBackToDefaultScheme() {
        assertEquals(
            lightColorScheme(),
            resolveThemeScheme(null, config(ThemeSource.SYSTEM), dark = false),
        )
        assertEquals(
            darkColorScheme(),
            resolveThemeScheme(null, config(ThemeSource.SYSTEM), dark = true),
        )
    }
}
