package com.github.avbox.osc.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.graphics.drawable.ColorDrawable
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

@Composable
actual fun PlatformThemeBars(isDark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val activity = view.context.findActivity() ?: return@SideEffect
        // 窗口底色随主题同步更新：EdgeToEdgeSetup 只在 Activity
        // 创建时按当时主题设置一次，深→浅切换后 Compose 画布
        // 透明/录制层未重绘的区域会露出旧的纯黑窗口底。数值与
        // MiuixBridge HyperOS background / ThemeConfig.windowSurfaceArgb
        // 一致（浅 #F7F7F7 / 深 #000000）。
        activity.window.setBackgroundDrawable(
            ColorDrawable(if (isDark) 0xFF000000.toInt() else 0xFFF7F7F7.toInt()),
        )
        @Suppress("DEPRECATION")
        activity.window.statusBarColor = android.graphics.Color.TRANSPARENT
        @Suppress("DEPRECATION")
        activity.window.navigationBarColor = android.graphics.Color.TRANSPARENT
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            activity.window.isNavigationBarContrastEnforced = false
            activity.window.isStatusBarContrastEnforced = false
        }
        WindowCompat.getInsetsController(activity.window, view).apply {
            isAppearanceLightStatusBars = !isDark
            isAppearanceLightNavigationBars = !isDark
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
