package com.github.avbox.osc.platform

import android.content.Context
import com.github.avbox.osc.ui.platform.AppSnackbar
import com.github.avbox.osc.ui.platform.PlatformNavigator
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.util.AppMessage

object AndroidPlatformUi {

    @JvmStatic
    fun install(context: Context) {
        PlatformToast.install(context)
        PlatformNavigator.install(context)
        // 底层包消息端口 -> 官方 Snackbar（与 PlatformToast 同一队列）。
        AppMessage.install(
            show = { message, long -> AppSnackbar.show(message, long) },
            cancel = { AppSnackbar.cancelCurrent() },
        )
    }
}
