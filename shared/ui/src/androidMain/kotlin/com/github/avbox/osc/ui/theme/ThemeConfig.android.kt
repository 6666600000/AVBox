package com.github.avbox.osc.ui.theme

import android.content.Context
import android.os.Build
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.ui.graphics.toArgb
import com.github.avbox.osc.util.ThemeSource

/**
 * 窗口底色 = 当前主题 surface 角色（MD3 纯规范版批 1）：
 * source=SYSTEM 且 Android 12+ 取动态色 surface，否则按
 * 配置种子/对比度/风格/规范生成。Activity 创建时 EdgeToEdgeSetup
 * 调用一次，组合期由 PlatformThemeBars 同步同一值。
 */
fun ThemeConfig.windowSurfaceArgb(context: Context): Int {
    val dark = isDark(SystemDarkState.isDark)
    val scheme = if (source == ThemeSource.SYSTEM && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else {
        md3PureColorScheme(seedArgb, dark, contrast, style, specVersion, secondarySeedArgb)
    }
    return scheme.surface.toArgb()
}
