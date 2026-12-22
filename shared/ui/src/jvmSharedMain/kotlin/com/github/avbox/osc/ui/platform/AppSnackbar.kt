package com.github.avbox.osc.ui.platform

import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.SnackbarDuration
import top.yukonga.miuix.kmp.basic.SnackbarHost
import top.yukonga.miuix.kmp.basic.SnackbarHostState

/**
 * 全站唯一消息反馈通道：Miuix 官方 Snackbar（SnackbarHostState +
 * SnackbarHost），替代原生 Toast。调用方仍走 PlatformToast.show，
 * 其 Android actual 转到这里；原生 Toast 调用点也已逐一改走
 * PlatformToast，不再直接 makeText。
 *
 * 宿主接入：AppThemeHost（各 Activity 根、播放器 PlayerSurfaceHost、
 * 更新弹窗）与 DanmuThemeHost（日志两页）各挂一个 [Host]。多个
 * 宿主同时存在时（Activity 叠栈、播放器 ComposeView 盖在详情页
 * 之上、弹窗盖在页面之上）只渲染最后注册的最上层宿主，避免同一
 * 条消息在两棵树里重复绘制；最上层注销后下层自动恢复渲染。
 * 队列由 SnackbarHostState 自身管理（同 Toast 顺序排队）；宿主
 * 尚未挂载时发出的消息（如启动期坏库恢复提示）会排队，首个宿主
 * 挂载后显示。
 */
object AppSnackbar {

    private val hostState = SnackbarHostState()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    /** 已注册宿主 id 栈（末尾为最上层）；仅主线程组合期读写。 */
    private val hostStack = mutableStateListOf<Int>()

    private var nextHostId = 0

    fun show(message: CharSequence, long: Boolean = false) {
        if (message.isEmpty()) return
        val text = message.toString()
        scope.launch {
            hostState.showSnackbar(
                message = text,
                duration = if (long) SnackbarDuration.Long else SnackbarDuration.Short,
            )
        }
    }

    /** 取消当前显示的一条（原 Toast.cancel 语义：预加载就绪提示、PyToast 可取消提示）。 */
    fun cancelCurrent() {
        scope.launch {
            hostState.newestSnackbarData()?.dismiss()
        }
    }

    @Composable
    fun Host(modifier: Modifier = Modifier) {
        val hostId = remember { nextHostId++ }
        DisposableEffect(hostId) {
            hostStack.add(hostId)
            onDispose { hostStack.remove(hostId) }
        }
        if (hostStack.lastOrNull() == hostId) {
            SnackbarHost(
                state = hostState,
                // 官方 Snackbar 自带 OuterPadding，宿主不再叠边距。
                modifier = modifier.navigationBarsPadding(),
            )
        }
    }
}
