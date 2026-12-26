package com.github.avbox.osc.ui.platform

expect object PlatformToast {

    fun show(message: CharSequence)

    fun show(message: CharSequence, long: Boolean)

    /** 成功语义（check_circle 图标）；未标语义的存量调用走 [show] 纯文字。 */
    fun showSuccess(message: CharSequence, long: Boolean = false)

    /** 错误语义（error 图标）。 */
    fun showError(message: CharSequence, long: Boolean = false)
}
