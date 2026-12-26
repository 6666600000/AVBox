package com.github.avbox.osc.ui.platform

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.github.avbox.osc.ui.md3host.SnackbarDuration
import com.github.avbox.osc.ui.md3host.SnackbarKind
import com.github.avbox.osc.ui.md3host.SnackbarResult
import com.github.avbox.osc.ui.md3host.SnackbarHost
import com.github.avbox.osc.ui.md3host.SnackbarHostState

/**
 * 全站唯一消息反馈通道：Miuix 官方 Snackbar（SnackbarHostState +
 * SnackbarHost），替代原生 Toast。调用方仍走 PlatformToast.show，
 * 其 Android actual 转到这里；原生 Toast 调用点也已逐一改走
 * PlatformToast，不再直接 makeText。
 *
 * 宿主接入（官方 example 接法）：[Host] 只挂根 Scaffold 的
 * snackbarHost 槽——AppThemeHost（各 Activity 根、播放器
 * PlayerSurfaceHost、更新弹窗）与 DanmuThemeHost（日志两页）
 * 各一个根 Scaffold 槽位，由 Scaffold 定位官方 Snackbar
 * 小胶囊；禁止再以 Box 覆盖层 align(BottomCenter) 自组贴底
 * （宿主被拉满整宽成大条、且绕开 Scaffold 的槽位层级）。
 * 各页 Scaffold 的 snackbarHost 槽一律留空（全局队列单槽，
 * pager 预载页逐个挂槽会多宿主抢渲染）。多个根宿主同时存在
 * 时（Activity 叠栈、播放器 ComposeView 盖在详情页之上、
 * 弹窗盖在页面之上）只渲染最后注册的最上层宿主，避免同一
 * 条消息在两棵树里重复绘制；最上层注销后下层自动恢复渲染。
 * 队列由 SnackbarHostState 自身管理（同 Toast 顺序排队）；宿主
 * 尚未挂载时发出的消息（如启动期坏库恢复提示）会排队，首个宿主
 * 挂载后显示。
 *
 * 底部避让：官方 Scaffold 靠 bottomBar/floatingToolbar 槽位
 * 高度与 contentWindowInsets 自动把 Snackbar 抬到栏体之上；
 * 本站根 Scaffold insets 清零、悬浮导航栏是内容层覆盖物
 * （不在任何 Scaffold 槽位里），故 [Host] 自带三档避让——
 * 系统导航栏与 IME 取 union（键盘含导航区，不叠加），悬浮
 * 导航栏等覆盖物经 [BottomAvoidance] 按根作用域注册其占位
 * 高度（同官方 bottomBar 槽位语义：Snackbar 底边落在栏体
 * 顶边之上）。未注册的根只避系统导航栏/IME，不被其他根的
 * 导航栏高度串扰。
 */

/** 当前根的 Snackbar 避让作用域 id（AppThemeHost 注入；无注入为 null）。 */
val LocalSnackbarScope = staticCompositionLocalOf<Int?> { null }

object AppSnackbar {

    private val hostState = SnackbarHostState()

    // lazy：对象初始化不触碰 Dispatchers.Main，JVM 单测可直接
    // 访问避让注册表（Main 调度器在单测环境不可用）。
    private val scope by lazy { CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate) }

    /** 已注册宿主 id 栈（末尾为最上层）；仅主线程组合期读写。 */
    private val hostStack = mutableStateListOf<Int>()

    private var nextHostId = 0

    /** 一条底部避让注册（悬浮导航栏等覆盖物的占位高度）。 */
    internal data class BottomAvoidanceEntry(
        val id: Int,
        val scopeId: Int?,
        val height: Dp,
    )

    private val bottomAvoidances = mutableStateListOf<BottomAvoidanceEntry>()

    private var nextAvoidanceId = 0

    /** 新根作用域 id（AppThemeHost 每根一个，remember 持有）。 */
    fun nextScopeId(): Int = nextHostId++

    fun show(
        message: CharSequence,
        long: Boolean = false,
        kind: SnackbarKind = SnackbarKind.Plain,
    ) {
        if (message.isEmpty()) return
        val text = message.toString()
        scope.launch {
            hostState.showSnackbar(
                message = text,
                duration = if (long) SnackbarDuration.Long else SnackbarDuration.Short,
                kind = kind,
            )
        }
    }

    /** 成功语义：check_circle 图标（inversePrimary）+ 文案。 */
    fun showSuccess(message: CharSequence, long: Boolean = false) {
        show(message, long = long, kind = SnackbarKind.Success)
    }

    /** 错误语义：error 图标（errorContainer 随反色面翻转）+ 文案。 */
    fun showError(message: CharSequence, long: Boolean = false) {
        show(message, long = long, kind = SnackbarKind.Error)
    }

    /**
     * 可撤销消息（偏差第 35 条）：成功图标 + 撤销动作槽，
     * Short 4s。时限内点撤销走 [onUndo]；超时/横滑/被
     * cancelCurrent 关闭走 [onCommit]（真删的附属清理）。
     * 两回调都在主线程、且只走其一。排队时计时从本条
     * 显示起算（宿主只渲染队首），撤销窗口随之顺延。
     */
    fun showUndoable(
        message: CharSequence,
        undoLabel: String,
        onUndo: () -> Unit,
        onCommit: () -> Unit = {},
    ) {
        if (message.isEmpty()) {
            onCommit()
            return
        }
        val text = message.toString()
        scope.launch {
            val result = hostState.showSnackbar(
                message = text,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short,
                kind = SnackbarKind.Success,
            )
            if (result == SnackbarResult.ActionPerformed) onUndo() else onCommit()
        }
    }

    /** 取消当前显示的一条（原 Toast.cancel 语义：预加载就绪提示、PyToast 可取消提示）。 */
    fun cancelCurrent() {
        scope.launch {
            hostState.newestSnackbarData()?.dismiss()
        }
    }

    internal fun registerBottomAvoidance(scopeId: Int?, height: Dp): Int {
        val id = nextAvoidanceId++
        bottomAvoidances.add(BottomAvoidanceEntry(id, scopeId, height))
        return id
    }

    internal fun unregisterBottomAvoidance(id: Int) {
        bottomAvoidances.removeAll { it.id == id }
    }

    /** [scopeId] 根当前应避让的覆盖物高度（同根多条取最大；无注册为 0）。 */
    internal fun bottomAvoidanceFor(scopeId: Int?): Dp =
        bottomAvoidances
            .filter { it.scopeId == scopeId }
            .maxOfOrNull { it.height }
            ?: 0.dp

    /**
     * 声明本根底部有一条高 [height] 的悬浮覆盖物（如底部玻璃
     * 导航栏，高度含其与系统导航栏之间的边距、不含系统导航
     * 栏本身），存续期间本根 Snackbar 抬到其顶边之上。放在
     * 覆盖物所在组合内即可（横栏时注册、竖轨/无栏时不组合），
     * 离场自动注销。
     */
    @Composable
    fun BottomAvoidance(height: Dp) {
        val scopeId = LocalSnackbarScope.current
        DisposableEffect(scopeId, height) {
            val id = registerBottomAvoidance(scopeId, height)
            onDispose { unregisterBottomAvoidance(id) }
        }
    }

    /**
     * Scaffold snackbarHost 槽内容：官方 [SnackbarHost] 默认
     * content 即官方宿主 + 自绘小胶囊 content（见下）。根
     * Scaffold insets 清零（边到边由各页自理），故宿主自带
     * 底部避让：系统导航栏/IME union + 本根 [BottomAvoidance]
     * 注册高度；官方 Snackbar 自带 OuterPadding（底边为 0），
     * 其余边距不再叠。[scopeId] 与同根 BottomAvoidance 的
     * [LocalSnackbarScope] 对应，未注入作用域的根传 null。
     */
    @Composable
    fun Host(scopeId: Int? = null) {
        val hostId = remember { nextHostId++ }
        DisposableEffect(hostId) {
            hostStack.add(hostId)
            onDispose { hostStack.remove(hostId) }
        }
        if (hostStack.lastOrNull() == hostId) {
            val avoidance = bottomAvoidanceFor(scopeId)
            SnackbarHost(
                state = hostState,
                modifier = Modifier
                    .windowInsetsPadding(
                        WindowInsets.navigationBars.union(WindowInsets.ime),
                    )
                    .padding(bottom = avoidance + 12.dp),
            ) { data ->
                // 官方 Snackbar 形态（屏 26）：inverseSurface
                // 反色面、圆角 medium 12、inverseOnSurface
                // 文案、动作 inversePrimary；语义图标
                // check_circle/error + 撤销动作槽已接
                // （偏差第 35 条），未标语义的存量调用
                // 仍纯文字。
                Box(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    com.github.avbox.osc.ui.md3host.Snackbar(snackbarData = data)
                }
            }
        }
    }
}
