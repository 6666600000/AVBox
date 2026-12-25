package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex


/**
 * Scaffold 宿主弹窗注册表（对位 miuix Md3PopupHost 的
 * dialogStates/popupStates 两栈）：Md3BottomSheet/
 * Md3Dialog/DialogLayout 注册 dialog 栈，Md3MenuPopup 菜单/
 * PopupLayout/Md3DropdownPreference 注册 popup 栈，宿主
 * 先渲染 dialog 栈、后渲染 popup 栈——菜单恒在抽屉/对话框
 * 之上（抽屉内菜单、嵌套菜单同理），同栈按注册序叠放。
 * 全部同窗渲染（非独立 Dialog/Popup 窗口），避免菜单被
 * 抽屉窗口 scrim 盖住的层序问题；material3
 * ModalBottomSheet/AlertDialog/DropdownMenu 的语义
 * （scrim、外点/返回关闭、拖拽、IME 避让、退场动画后回调）
 * 在各组件内承接。
 *
 * 内容 lambda 在宿主位组合：注册点的 CompositionLocal 不
 * 随行（同 miuix），存量宿主已以 themeWrapper 双包 +
 * SheetRequestLocals 显式带入，垫片不另作假设。容器色/
 * 标题色等参数在注册点求值，恒深包装在注册位即生效。
 */
@Stable
internal class OverlayHostState {
    val dialogEntries: SnapshotStateList<OverlayEntry> = mutableStateListOf()
    val popupEntries: SnapshotStateList<OverlayEntry> = mutableStateListOf()
}

@Stable
internal class OverlayEntry(
    private val showStateHolder: MutableState<Boolean>,
    val zIndex: Float,
) {
    internal val showState get() = showStateHolder

    var enterTransition by mutableStateOf<EnterTransition?>(null)
    var exitTransition by mutableStateOf<ExitTransition?>(null)
    var enableWindowDim by mutableStateOf(true)
    var enableBackHandler by mutableStateOf(true)
    var dimColor by mutableStateOf<Color?>(null)
    var dimAlpha by mutableStateOf<MutableState<Float>?>(null)
    var onDismissFinished by mutableStateOf<(() -> Unit)?>(null)
    var content by mutableStateOf<@Composable () -> Unit>({})
    var pendingOpen by mutableStateOf(false)

    // 注册点是否已卸载：退场播完只回调、不摘除（entry 常驻，
    // 二次打开仍在宿主栈内）；仅注册点卸载后才允许摘除，
    // 否则同行二次点开 expanded=true 但宿主无条目、永不弹。
    var detached by mutableStateOf(false)

    // 退场动画已播完（AnimatedVisibility 内容已卸载）：
    // 注册点后卸载时据此立即摘除，不等下一次退场。
    var exitFinished by mutableStateOf(true)
}

internal val LocalOverlayHost = staticCompositionLocalOf<OverlayHostState?> { null }
internal val LocalRootOverlayHost = staticCompositionLocalOf<OverlayHostState?> { null }

private var nextOverlayZIndex = 1f

/** 大屏判定（对位 DialogDefaults.isLargeScreen：宽>=840dp 且高>=480dp）。 */
@Composable
internal fun isLargeScreen(): Boolean {
    val windowInfo = LocalWindowInfo.current
    return windowInfo.containerDpSize.height >= 480.dp &&
        windowInfo.containerDpSize.width >= 840.dp
}

/**
 * 注册一条 overlay 到宿主栈。无宿主（预览/独立窗口）时
 * 就地渲染同一内容（AnimatedVisibility 承接入/退场），
 * 保证组件在任何上下文可用。
 */
@Composable
internal fun RegisterOverlay(
    showState: MutableState<Boolean>,
    isPopup: Boolean,
    renderInRootScaffold: Boolean,
    enableWindowDim: Boolean,
    enableBackHandler: Boolean,
    enterTransition: EnterTransition?,
    exitTransition: ExitTransition?,
    dimColor: Color?,
    dimAlpha: MutableState<Float>?,
    onDismissFinished: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val host = if (renderInRootScaffold) {
        LocalRootOverlayHost.current ?: LocalOverlayHost.current
    } else {
        LocalOverlayHost.current
    }
    if (host == null) {
        InlineOverlay(
            showState = showState,
            isPopup = isPopup,
            enableWindowDim = enableWindowDim,
            enableBackHandler = enableBackHandler,
            enterTransition = enterTransition,
            exitTransition = exitTransition,
            dimColor = dimColor,
            dimAlpha = dimAlpha,
            onDismissFinished = onDismissFinished,
            content = content,
        )
        return
    }
    val entries = if (isPopup) host.popupEntries else host.dialogEntries
    val entry = remember(showState) {
        OverlayEntry(showStateHolder = showState, zIndex = nextOverlayZIndex++)
    }
    val latestContent by rememberUpdatedState(content)
    val latestFinished by rememberUpdatedState(onDismissFinished)
    SideEffect {
        entry.enterTransition = enterTransition
        entry.exitTransition = exitTransition
        entry.enableWindowDim = enableWindowDim
        entry.enableBackHandler = enableBackHandler
        entry.dimColor = dimColor
        entry.dimAlpha = dimAlpha
        entry.onDismissFinished = latestFinished
        entry.content = latestContent
        // 重注册兜底：条目若被宿主摘除而注册点仍在，下一次
        // 重组即加回，不靠滚出屏/进出页面重组恢复。
        if (entries.none { it === entry }) entries.add(entry)
    }
    DisposableEffect(entry) {
        entry.detached = false
        if (entries.none { it === entry }) entries.add(entry)
        onDispose {
            // 注册点卸载（外部移除）：置 show=false 播退场，
            // 宿主在退场完成后摘除条目并回调 onDismissFinished；
            // 内容 lambda 保留最后一份供退场渲染。已退场完毕
            // （exitFinished）则立即摘除，不留常驻条目。
            entry.detached = true
            if (entry.showState.value) {
                entry.showState.value = false
            } else if (entry.exitFinished) {
                entries.remove(entry)
            }
        }
    }
}

@Composable
private fun InlineOverlay(
    showState: MutableState<Boolean>,
    isPopup: Boolean,
    enableWindowDim: Boolean,
    enableBackHandler: Boolean,
    enterTransition: EnterTransition?,
    exitTransition: ExitTransition?,
    dimColor: Color?,
    dimAlpha: MutableState<Float>?,
    onDismissFinished: (() -> Unit)?,
    content: @Composable () -> Unit,
) {
    val entry = remember(showState) {
        OverlayEntry(showStateHolder = showState, zIndex = 1f)
    }
    val latestContent by rememberUpdatedState(content)
    val latestFinished by rememberUpdatedState(onDismissFinished)
    SideEffect {
        entry.enterTransition = enterTransition
        entry.exitTransition = exitTransition
        entry.enableWindowDim = enableWindowDim
        entry.enableBackHandler = enableBackHandler
        entry.dimColor = dimColor
        entry.dimAlpha = dimAlpha
        entry.onDismissFinished = latestFinished
        entry.content = latestContent
    }
    Box(modifier = Modifier.fillMaxSize()) {
        OverlayEntryContent(
            entry = entry,
            isPopup = isPopup,
            onRemove = {},
        )
    }
}

/** 宿主渲染：dialog 栈在下、popup 栈在上（菜单恒最上）。 */
@Composable
internal fun Md3PopupHost(host: OverlayHostState) {
    val largeScreen = isLargeScreen()
    Box(modifier = Modifier.fillMaxSize()) {
        for (entry in host.dialogEntries) {
            key(entry) {
                OverlayEntryContent(
                    entry = entry,
                    isPopup = false,
                    largeScreen = largeScreen,
                    onRemove = { host.dialogEntries.remove(entry) },
                )
            }
        }
        for (entry in host.popupEntries) {
            key(entry) {
                OverlayEntryContent(
                    entry = entry,
                    isPopup = true,
                    largeScreen = largeScreen,
                    onRemove = { host.popupEntries.remove(entry) },
                )
            }
        }
    }
    LaunchedEffect(host.dialogEntries.size, host.popupEntries.size) {
        if (host.dialogEntries.isEmpty() && host.popupEntries.isEmpty()) {
            nextOverlayZIndex = 1f
        }
    }
}

@Composable
private fun OverlayEntryContent(
    entry: OverlayEntry,
    isPopup: Boolean,
    largeScreen: Boolean = false,
    onRemove: () -> Unit,
) {
    val visibleState = remember { MutableTransitionState(false) }
    var lastTarget by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime

    LaunchedEffect(entry.showState.value) {
        val newTarget = entry.showState.value
        if (newTarget) {
            entry.exitFinished = false
            if (!visibleState.isIdle && !lastTarget) {
                // 退场未播完又打开：等退场结束再入场，避免半途翻转卡死。
                entry.pendingOpen = true
            } else {
                visibleState.targetState = true
            }
        } else {
            // 关闭时收键盘：IME 不残留压在退场面板/下层页面上。
            if (imeInsets.getBottom(density) > 0) {
                keyboardController?.hide()
            }
            entry.pendingOpen = false
            visibleState.targetState = false
        }
        lastTarget = newTarget
    }
    LaunchedEffect(visibleState.isIdle, entry.pendingOpen) {
        if (entry.pendingOpen && visibleState.isIdle) {
            entry.pendingOpen = false
            visibleState.targetState = true
        }
    }

    // popup 栈返回键：关本层（Md3DropdownPreference 口径）；
    // AnchoredMenu 传 enableBackHandler=false 自行处理
    // onDismissRequest，dialog 栈返回由面板组件自行承接
    // （不可关闭档的回调语义在宿主状态机，不在此吞）。
    if (isPopup) {
        Md3BackHandler(
            enabled = entry.enableBackHandler &&
                (visibleState.currentState || visibleState.targetState),
        ) {
            entry.showState.value = false
        }
    }

    // 全规范批 4：入/退场与 dim 同步走 Expressive
    // spatial/effects；对话框居中缩放 0.92（非旧 0.8），
    // 底抽屉/侧面板滑移走 defaultSpatial，菜单淡入走 effects。
    val defaultEnter = if (isPopup) {
        fadeIn(animationSpec = Md3Motion.defaultEffects())
    } else if (largeScreen) {
        fadeIn(animationSpec = Md3Motion.defaultEffects()) +
            scaleIn(initialScale = 0.92f, animationSpec = Md3Motion.defaultSpatial())
    } else {
        slideInVertically(
            initialOffsetY = { it },
            animationSpec = Md3Motion.defaultSpatial(),
        )
    }
    val defaultExit = if (isPopup) {
        fadeOut(animationSpec = Md3Motion.fastEffects())
    } else if (largeScreen) {
        fadeOut(animationSpec = Md3Motion.fastEffects()) +
            scaleOut(targetScale = 0.92f, animationSpec = Md3Motion.fastSpatial())
    } else {
        slideOutVertically(
            targetOffsetY = { it },
            animationSpec = Md3Motion.fastSpatial(),
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { isTraversalGroup = true },
    ) {
        // dim/消费层：恒垫一层全屏消费，外点不穿透下层
        // （嵌套双可点防线）；enableWindowDim=false 时透明。
        AnimatedVisibility(
            visibleState = visibleState,
            modifier = Modifier.zIndex(entry.zIndex - 0.001f),
            // dim 与面板同 spec 同步（配置管理批）：入 defaultEffects
            // 对齐 dialog fade、退 fastEffects 对齐 dialog 退场，
            // 不再 slow 拖尾造成重影感。
            enter = fadeIn(animationSpec = Md3Motion.defaultEffects()),
            exit = fadeOut(animationSpec = Md3Motion.fastEffects()),
        ) {
            val baseColor = entry.dimColor ?: Color.Black.copy(alpha = 0.32f)
            val alphaState = entry.dimAlpha
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { /* 消费外点，不穿透 */ }
                    }
                    .background(
                        if (entry.enableWindowDim) {
                            val alpha = alphaState?.value?.coerceIn(0f, 1f) ?: 1f
                            baseColor.copy(alpha = baseColor.alpha * alpha)
                        } else {
                            Color.Transparent
                        },
                    ),
            )
        }
        AnimatedVisibility(
            visibleState = visibleState,
            modifier = Modifier.zIndex(entry.zIndex),
            enter = entry.enterTransition ?: defaultEnter,
            exit = entry.exitTransition ?: defaultExit,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                entry.content()
            }
            DisposableEffect(entry) {
                onDispose {
                    if (!entry.showState.value && !entry.pendingOpen) {
                        entry.exitFinished = true
                        entry.onDismissFinished?.invoke()
                        // entry 常驻：注册点仍在时不摘除，二次
                        // 打开直接复用（dialog/sheet/popup 三栈
                        // 同口径）；仅注册点已卸载才摘除。
                        if (entry.detached) {
                            onRemove()
                        }
                    }
                }
            }
        }
    }
}
