package com.github.avbox.osc.ui.settings

import com.github.avbox.osc.ui.theme.PaletteStyle

data class ThemeSettingsActions(
    val setSource: (Int) -> Unit = {},
    val setMode: (Int) -> Unit = {},
    val setSeed: (Int) -> Unit = {},
    val setStyle: (PaletteStyle) -> Unit = {},
    val setContrast: (Int) -> Unit = {},
    val setSpecVersion: (Int) -> Unit = {},
    val setSecondarySeed: (Int) -> Unit = {},
)
