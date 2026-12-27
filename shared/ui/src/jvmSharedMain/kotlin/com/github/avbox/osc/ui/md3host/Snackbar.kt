package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.rounded.vectors.CheckCircle
import io.github.hlcaptain.symbols.material.rounded.vectors.Close
import io.github.hlcaptain.symbols.material.rounded.vectors.Error
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellableContinuation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

/** Snackbar 时长（对位 rc06 SnackbarDuration：Short 4s / Long 10s）。 */
sealed interface SnackbarDuration {
    data object Short : SnackbarDuration
    data object Long : SnackbarDuration
    data object Indefinite : SnackbarDuration
    data class Custom(val durationMillis: kotlin.Long) : SnackbarDuration
}

enum class SnackbarResult {
    Dismissed,
    ActionPerformed,
}

/**
 * Snackbar 语义（偏差第 35 条）：[Plain] 纯文字（存量调用
 * 默认，不回归）；[Success]/[Error] 文案前带 check_circle/
 * error 实心图标。撤销不单列语义——成功图标 + 动作槽
 * （actionLabel）即撤销形态，回调由通道层接结果。
 */
enum class SnackbarKind {
    Plain,
    Success,
    Error,
}

/** Snackbar 视觉（对位 rc06 SnackbarVisuals）。 */
interface SnackbarVisuals {
    val message: String
    val actionLabel: String?
    val withDismissAction: Boolean
    val duration: SnackbarDuration
    val kind: SnackbarKind get() = SnackbarKind.Plain
}

/** Snackbar 数据（对位 rc06 SnackbarData）。 */
interface SnackbarData {
    val visuals: SnackbarVisuals
    fun performAction()
    fun dismiss()
}

private class SnackbarVisualsImpl(
    override val message: String,
    override val actionLabel: String?,
    override val withDismissAction: Boolean,
    override val duration: SnackbarDuration,
    override val kind: SnackbarKind = SnackbarKind.Plain,
) : SnackbarVisuals

@Stable
internal class SnackbarEntry(
    override val visuals: SnackbarVisuals,
    private val continuation: CancellableContinuation<SnackbarResult>,
) : SnackbarData {
    var visible by mutableStateOf(true)
    private var resolved = false

    override fun performAction() {
        resolve(SnackbarResult.ActionPerformed)
    }

    override fun dismiss() {
        resolve(SnackbarResult.Dismissed)
    }

    private fun resolve(result: SnackbarResult) {
        if (resolved) return
        resolved = true
        visible = false
        if (continuation.isActive) {
            continuation.resumeWith(Result.success(result))
        }
    }
}

/**
 * Snackbar 状态：MD3 单条队列——同一时刻只显示一条，
 * 后来消息排队等待前条关闭/超时后依次显示、各自计时，
 * [showSnackbar] 挂起至该条被关闭/执行动作。
 */
@Stable
class SnackbarHostState {
    internal val entries: SnapshotStateList<SnackbarEntry> = mutableStateListOf()

    suspend fun showSnackbar(
        message: String,
        actionLabel: String? = null,
        withDismissAction: Boolean = false,
        duration: SnackbarDuration = SnackbarDuration.Short,
        kind: SnackbarKind = SnackbarKind.Plain,
    ): SnackbarResult = showSnackbar(
        SnackbarVisualsImpl(
            message = message,
            actionLabel = actionLabel,
            withDismissAction = withDismissAction,
            duration = duration,
            kind = kind,
        ),
    )

    suspend fun showSnackbar(visuals: SnackbarVisuals): SnackbarResult =
        suspendCancellableCoroutine { continuation ->
            val entry = SnackbarEntry(visuals, continuation)
            entries.add(entry)
            continuation.invokeOnCancellation {
                entry.dismiss()
            }
        }

    fun newestSnackbarData(): SnackbarData? = entries.lastOrNull { it.visible }

    fun oldestSnackbarData(): SnackbarData? = entries.firstOrNull { it.visible }

    internal fun remove(entry: SnackbarEntry) {
        entries.remove(entry)
    }
}

/** Snackbar 配色（对位 rc06 SnackbarColors）。 */
class SnackbarColors(
    val containerColor: Color,
    val contentColor: Color,
    val actionColor: Color,
    val dismissActionContentColor: Color,
    val errorIconColor: Color,
)

/** Snackbar 默认（tonal：inverseSurface 容器）。 */
object SnackbarDefaults {
    // 设计稿 snackbar 圆角 medium 12。
    val CornerRadius: Dp = 12.dp
    val MinHeight: Dp = 48.dp
    val MaxWidth: Dp = 568.dp

    @Composable
    @ReadOnlyComposable
    fun colors(): SnackbarColors {
        val scheme = MaterialTheme.colorScheme
        return SnackbarColors(
            containerColor = scheme.inverseSurface,
            contentColor = scheme.inverseOnSurface,
            actionColor = scheme.inversePrimary,
            dismissActionContentColor = scheme.inverseOnSurface,
            // MD3 无 inverseError 角色：errorContainer 在浅色
            // （反色深面）为浅红、深色（反色浅面）为深红，
            // 两档都与 inverseSurface 对比成立，token 单源。
            errorIconColor = scheme.errorContainer,
        )
    }
}

/**
 * Snackbar 宿主：堆叠渲染 [SnackbarHostState] 全部条目，
 * 每条独立计时（Short 4s/Long 10s/Custom/Indefinite 不
 * 自动关）、横滑关闭、进出动画后摘除。定位与底部避让由
 * 调用方 modifier 承接（存量 AppSnackbar 口径不变）。
 */
@Composable
fun SnackbarHost(
    state: SnackbarHostState,
    modifier: Modifier = Modifier,
    snackbar: @Composable (SnackbarData) -> Unit = { data ->
        Snackbar(snackbarData = data)
    },
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // 单条队列：只渲染队首，其余等待。
        state.entries.firstOrNull()?.let { entry ->
            key(entry) {
                SnackbarEntryHost(
                    entry = entry,
                    snackbar = snackbar,
                    onRemove = { state.remove(entry) },
                )
            }
        }
    }
}

@Composable
private fun SnackbarEntryHost(
    entry: SnackbarEntry,
    snackbar: @Composable (SnackbarData) -> Unit,
    onRemove: () -> Unit,
) {
    val duration = entry.visuals.duration
    val durationMillis: kotlin.Long? = if (duration is SnackbarDuration.Custom) {
        duration.durationMillis
    } else if (duration == SnackbarDuration.Indefinite) {
        null
    } else if (duration == SnackbarDuration.Long) {
        10000L
    } else {
        4000L
    }
    LaunchedEffect(entry, durationMillis) {
        if (durationMillis != null) {
            delay(durationMillis)
            entry.dismiss()
        }
    }
    // 摘除由退场动画完成驱动，不再 delay(200) 猜时长
    // （fast 弹簧实际时长随行程变，200ms 会截断/拖尾）。
    val visibleState = remember(entry) {
        MutableTransitionState(false)
    }
    visibleState.targetState = entry.visible
    var hasShown by remember(entry) { mutableStateOf(false) }
    // 入场中途被 dismiss 时 currentState 尚未翻 true，
    // hasShown 须按 target 记，否则退场完永不摘除。
    LaunchedEffect(entry.visible) {
        if (entry.visible) hasShown = true
    }
    LaunchedEffect(
        visibleState.currentState,
        visibleState.isIdle,
    ) {
        if (hasShown && !visibleState.currentState &&
            visibleState.isIdle &&
            !entry.visible
        ) {
            onRemove()
        }
    }
    AnimatedVisibility(
        visibleState = visibleState,
        enter = fadeIn(animationSpec = Md3Motion.defaultEffects()) +
            slideInVertically(
                initialOffsetY = { it / 2 },
                animationSpec = Md3Motion.defaultSpatial(),
            ),
        exit = fadeOut(animationSpec = Md3Motion.fastEffects()) +
            slideOutVertically(
                targetOffsetY = { it / 2 },
                animationSpec = Md3Motion.fastSpatial(),
            ),
    ) {
        val dragOffset = remember {
            androidx.compose.animation.core.Animatable(0f)
        }
        val dragScope = androidx.compose.runtime.rememberCoroutineScope()
        var dragOffsetX by remember { mutableFloatStateOf(0f) }
        Box(
            modifier = Modifier
                .offset { IntOffset(dragOffsetX.roundToInt(), 0) }
                .pointerInput(entry) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(dragOffsetX) > size.width * 0.35f) {
                                entry.dismiss()
                            } else {
                                // 未达阈值 spring 回弹（非瞬间回零）。
                                dragScope.launch {
                                    dragOffset.snapTo(dragOffsetX)
                                    dragOffset.animateTo(
                                        0f,
                                        Md3Motion.defaultSpatial(),
                                    ) { dragOffsetX = value }
                                    dragOffsetX = 0f
                                }
                            }
                        },
                        onDragCancel = {
                            dragScope.launch {
                                dragOffset.snapTo(dragOffsetX)
                                dragOffset.animateTo(
                                    0f,
                                    Md3Motion.defaultSpatial(),
                                ) { dragOffsetX = value }
                                dragOffsetX = 0f
                            }
                        },
                    ) { change, dragAmount ->
                        change.consume()
                        dragOffsetX += dragAmount
                    }
                }
                .semantics { liveRegion = LiveRegionMode.Polite },
        ) {
            snackbar(entry)
        }
    }
}

/**
 * Snackbar 本体（数据版）：tonal 胶囊 + 消息 + 动作/关闭槽。
 */
@Composable
fun Snackbar(
    snackbarData: SnackbarData,
    modifier: Modifier = Modifier,
    colors: SnackbarColors = SnackbarDefaults.colors(),
    shape: RoundedCornerShape = RoundedCornerShape(SnackbarDefaults.CornerRadius),
) {
    Snackbar(
        modifier = modifier,
        colors = colors,
        shape = shape,
        leadingIcon = when (snackbarData.visuals.kind) {
            SnackbarKind.Plain -> null
            SnackbarKind.Success -> {
                {
                    androidx.compose.material3.Icon(
                        imageVector = io.github.hlcaptain.symbols.material.Icons
                            .Rounded.Filled.CheckCircle,
                        contentDescription = null,
                        tint = colors.actionColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            SnackbarKind.Error -> {
                {
                    androidx.compose.material3.Icon(
                        imageVector = io.github.hlcaptain.symbols.material.Icons
                            .Rounded.Filled.Error,
                        contentDescription = null,
                        tint = colors.errorIconColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        },
        action = snackbarData.visuals.actionLabel?.let { label ->
            {
                TextButton(onClick = { snackbarData.performAction() }) {
                    Text(text = label, color = colors.actionColor)
                }
            }
        },
        dismissAction = if (snackbarData.visuals.withDismissAction) {
            {
                androidx.compose.material3.IconButton(
                    onClick = { snackbarData.dismiss() },
                    modifier = Modifier.size(48.dp),
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = io.github.hlcaptain.symbols.material.Icons
                            .Rounded.Filled.Close,
                        contentDescription = null,
                        tint = colors.dismissActionContentColor,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        } else {
            null
        },
    ) {
        Text(
            text = snackbarData.visuals.message,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.contentColor,
        )
    }
}

/** Snackbar 本体（自定义内容版）。 */
@Composable
fun Snackbar(
    modifier: Modifier = Modifier,
    colors: SnackbarColors = SnackbarDefaults.colors(),
    shape: RoundedCornerShape = RoundedCornerShape(SnackbarDefaults.CornerRadius),
    leadingIcon: @Composable (() -> Unit)? = null,
    action: @Composable (() -> Unit)? = null,
    dismissAction: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .widthIn(max = SnackbarDefaults.MaxWidth)
            .heightIn(min = SnackbarDefaults.MinHeight)
            .shadow(elevation = 6.dp, shape = shape, clip = false)
            .clip(shape)
            .background(colors.containerColor)
            .padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
            if (leadingIcon != null) {
                leadingIcon()
                androidx.compose.foundation.layout.Spacer(
                    modifier = Modifier.size(12.dp),
                )
            }
            Box(modifier = Modifier.weight(1f)) {
                content()
            }
            if (action != null) action()
            if (dismissAction != null) dismissAction()
        }
    }
}
