package com.github.avbox.osc.ui.theme

import android.content.Context
import androidx.compose.ui.graphics.toArgb

fun ThemeConfig.windowSurfaceArgb(context: Context): Int {
    val dark = isDark(SystemDarkState.isDark)
    return resolveThemeScheme(this, dark).surface.toArgb()
}
