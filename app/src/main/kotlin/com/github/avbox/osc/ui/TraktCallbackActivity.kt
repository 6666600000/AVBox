package com.github.avbox.osc.ui

import android.app.Activity
import android.os.Bundle
import com.github.avbox.osc.R
import com.github.avbox.osc.api.TraktApi
import com.github.avbox.osc.ui.platform.PlatformToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Trakt PKCE 深链回调（onebox://trakt/callback?code=&state=）。
 * 校验 state 并换 token 后关闭，回到原设置页（等待态由 Store 状态翻转退出）。
 */
class TraktCallbackActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val data = intent?.data
        val code = data?.getQueryParameter("code").orEmpty()
        val state = data?.getQueryParameter("state").orEmpty()
        if (code.isEmpty()) {
            TraktApi.cancelAuthorization()
            PlatformToast.show(getString(R.string.trakt_auth_failed))
            finish()
            return
        }
        CoroutineScope(Dispatchers.Main).launch {
            val ok = TraktApi.exchangeAuthCode(code, state)
            PlatformToast.show(
                getString(if (ok) R.string.trakt_auth_success else R.string.trakt_auth_failed),
            )
            finish()
        }
    }
}
