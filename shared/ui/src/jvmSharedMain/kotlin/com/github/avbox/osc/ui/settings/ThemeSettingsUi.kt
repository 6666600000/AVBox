package com.github.avbox.osc.ui.settings

data class ThemeSettingsActions(
    val setMode: (Int) -> Unit = {},
    val setSeed: (Int) -> Unit = {},
    val setPureBlack: (Boolean) -> Unit = {},
)

data class GlassSettingsActions(
    val setNavbarEnabled: (Boolean) -> Unit = {},
    val setControlsEnabled: (Boolean) -> Unit = {},
    val setBlurDp: (Float) -> Unit = {},
    val setDistortionDp: (Float) -> Unit = {},
    val setTranslucency: (Float) -> Unit = {},
    val setDispersion: (Boolean) -> Unit = {},
    val restoreDefaults: () -> Unit = {},
)
