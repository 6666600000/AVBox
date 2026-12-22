package com.github.avbox.osc.util

/**
 * 底层包（base/boot/io/player.controller/pyramid 等）发用户消息的端口：
 * 实现是 Miuix 官方 Snackbar（shared/ui 的 AppSnackbar），但底层包
 * 不得直引 ui.platform（架构不变量：base 不依赖 ui、不新增包循环），
 * 故由 platform 层 AndroidPlatformUi.install 注册实现，这里只留端口。
 * UI 层调用方仍走 PlatformToast，两条路汇入同一 Snackbar 队列。
 */
object AppMessage {

    @Volatile
    private var showHandler: ((CharSequence, Boolean) -> Unit)? = null

    @Volatile
    private var cancelHandler: (() -> Unit)? = null

    fun install(
        show: (CharSequence, Boolean) -> Unit,
        cancel: () -> Unit,
    ) {
        showHandler = show
        cancelHandler = cancel
    }

    fun show(message: CharSequence, long: Boolean = false) {
        val handler = showHandler
        if (handler == null) {
            // 安装前（极早期启动/子进程）无宿主可显示，只留日志不崩。
            AppLog.i("echo-message dropped before install: $message")
            return
        }
        handler(message, long)
    }

    fun cancelCurrent() {
        cancelHandler?.invoke()
    }
}
