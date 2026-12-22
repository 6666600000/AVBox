package com.github.avbox.osc.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.github.avbox.osc.util.DefaultThemeSeedArgb
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.osc.util.ThemeSource
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Preview(name = "浅色", showBackground = true) // i18n: keep(IDE 预览名,不进应用)
@Composable
private fun AVBoxThemeLightPreview() {
    AVBoxTheme(
        config = ThemeConfig(ThemeSource.CUSTOM, ThemeMode.LIGHT, DefaultThemeSeedArgb, PaletteStyle.TonalSpot, pureBlack = false),
    ) {
        Surface(color = MiuixTheme.colorScheme.surfaceContainer) {
            Text("AVBox")
        }
    }
}

@Preview(name = "深色", showBackground = true) // i18n: keep(IDE 预览名,不进应用)
@Composable
private fun AVBoxThemeDarkPreview() {
    AVBoxTheme(
        config = ThemeConfig(ThemeSource.CUSTOM, ThemeMode.DARK, DefaultThemeSeedArgb, PaletteStyle.TonalSpot, pureBlack = false),
    ) {
        Surface(color = MiuixTheme.colorScheme.surfaceContainer) {
            Text("AVBox")
        }
    }
}
