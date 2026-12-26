package com.github.avbox.osc.ui.platform

import android.content.Context

/**
 * 名称保留（全站调用点与 expect 声明不动），实现已从原生 Toast
 * 改为 Miuix 官方 Snackbar，见 [AppSnackbar]。install 的 Context
 * 不再需要（Snackbar 宿主在组合树内），保留签名供 platform 层调用。
 */
actual object PlatformToast {

    fun install(context: Context) {
        // Snackbar 无需 Context；保留入参兼容既有安装调用。
    }

    actual fun show(message: CharSequence) {
        AppSnackbar.show(message, long = false)
    }

    actual fun show(message: CharSequence, long: Boolean) {
        AppSnackbar.show(message, long = long)
    }

    actual fun showSuccess(message: CharSequence, long: Boolean) {
        AppSnackbar.showSuccess(message, long = long)
    }

    actual fun showError(message: CharSequence, long: Boolean) {
        AppSnackbar.showError(message, long = long)
    }
}
