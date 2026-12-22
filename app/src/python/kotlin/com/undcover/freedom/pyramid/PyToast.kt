package com.undcover.freedom.pyramid

import android.content.Context
import android.widget.Toast
import com.github.avbox.osc.util.AppMessage

/**
 * Python 爬虫侧消息提示：签名保留（duration 仍收 Toast.LENGTH_*
 * 常量值），实现改走官方 Snackbar（AppMessage 端口），不再
 * 原生 Toast。可取消版先取消当前一条再发新的，同旧语义。
 */
class PyToast {
    companion object {
        private var sInstance: PyToast? = null

        @JvmStatic
        fun init(context: Context) {
            // Snackbar 无需 Context；保留签名兼容 PythonLoader 调用。
        }

        @JvmStatic
        fun getInstance(): PyToast {
            if (sInstance == null) {
                synchronized(PyToast::class.java) {
                    if (sInstance == null) {
                        sInstance = PyToast()
                    }
                }
            }
            return requireNotNull(sInstance)
        }

        @JvmStatic
        fun showCancelableToast(msg: String?) {
            showCancelableToast(msg, Toast.LENGTH_SHORT)
        }

        @JvmStatic
        fun showCancelableToast(msg: String?, duration: Int) {
            AppMessage.cancelCurrent()
            AppMessage.show(msg.orEmpty(), long = duration == Toast.LENGTH_LONG)
        }

        @JvmStatic
        fun showMessage(msg: String?, duration: Int) {
            AppMessage.show(msg.orEmpty(), long = duration == Toast.LENGTH_LONG)
        }
    }
}
