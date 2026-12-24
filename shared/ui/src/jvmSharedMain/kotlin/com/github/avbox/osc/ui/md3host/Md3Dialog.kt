package com.github.avbox.osc.ui.md3host

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp


/** 对话框默认（档位对位 rc06 Md3DialogDefaults，容器 tonal 实色）。 */
object Md3DialogDefaults {
    // MD3 scrim 约 32%、dialog 圆角 extraLarge 28。
    val ScrimColor: Color = Color(0x52000000)
    val CornerRadius: Dp = 28.dp

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainerHigh)

    @Composable
    @ReadOnlyComposable
    fun stroke(): EdgeStroke = EdgeStrokes.forTheme(
        isDark = isDarkTheme(),
        light = EdgeStrokes.MiddleLight,
        dark = EdgeStrokes.MiddleDark,
    )

    @Composable
    @ReadOnlyComposable
    fun containerColor(): Color = DialogDefaults.backgroundColor()
}

/**
 * 对话框垫片：签名对位 rc06 `Md3Dialog`，语义对位
 * material3 AlertDialog——scrim 外点/返回回调
 * [onDismissRequest]（关与不关由宿主状态机决定）、退场
 * 动画播完回调 [onDismissFinished]、IME 避让。注册
 * Scaffold dialog 栈同窗渲染（菜单 popup 栈恒在其上），
 * 容器 tonal 实色不采样 [backdrop]。大屏
 * （宽>=840dp 且高>=480dp，或 [largeScreen] 指定）居中
 * 缩放淡入，小屏底附着上滑（同 rc06 判定）。
 *
 * 返回键 handler 在 content 组合之前注册：内容内后注册的
 * handler（如不可关闭 CENTER 的拦截）优先消费，同 rc06。
 * 标题/摘要色默认值在注册点求值，恒深包装下即深色档。
 */
@Composable
fun Md3Dialog(
    onDismissRequest: () -> Unit,
    show: Boolean,
    modifier: Modifier = Modifier,
    enableWindowDim: Boolean = true,
    defaultWindowInsetsPadding: Boolean = true,
    renderInRootScaffold: Boolean = true,
    largeScreen: Boolean? = null,
    title: String? = null,
    titleColor: Color = DialogDefaults.titleColor(),
    summary: String? = null,
    summaryColor: Color = DialogDefaults.summaryColor(),
    cornerRadius: Dp? = null,
    maxWidth: Dp = DialogDefaults.MaxWidth,
    outsideMargin: DpSize = DialogDefaults.outsideMargin,
    insideMargin: DpSize = DialogDefaults.insideMargin,
    material: TonalMaterial = Md3DialogDefaults.material(),
    stroke: EdgeStroke? = Md3DialogDefaults.stroke(),
    containerColor: Color = Md3DialogDefaults.containerColor(),
    dimColor: Color = Md3DialogDefaults.ScrimColor,
    onDismissFinished: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val showState = remember { mutableStateOf(show) }
    LaunchedEffect(show) { showState.value = show }
    val currentOnDismiss by rememberUpdatedState(onDismissRequest)
    val resolvedLargeScreen = largeScreen ?: isLargeScreen()

    RegisterOverlay(
        showState = showState,
        isPopup = false,
        renderInRootScaffold = renderInRootScaffold,
        enableWindowDim = enableWindowDim,
        enableBackHandler = false,
        enterTransition = androidx.compose.animation.fadeIn(
            animationSpec = Md3Motion.defaultEffects(),
        ) + androidx.compose.animation.scaleIn(
            initialScale = 0.92f,
            animationSpec = Md3Motion.defaultSpatial(),
        ),
        exitTransition = androidx.compose.animation.fadeOut(
            animationSpec = Md3Motion.fastEffects(),
        ) + androidx.compose.animation.scaleOut(
            targetScale = 0.92f,
            animationSpec = Md3Motion.fastSpatial(),
        ),
        dimColor = dimColor,
        dimAlpha = null,
        onDismissFinished = onDismissFinished,
    ) {
        // 先于 content 注册：内容内 handler 后注册优先消费。
        Md3BackHandler(enabled = showState.value) {
            currentOnDismiss()
        }
        DialogPanel(
            modifier = modifier,
            largeScreen = resolvedLargeScreen,
            title = title,
            titleColor = titleColor,
            summary = summary,
            summaryColor = summaryColor,
            cornerRadius = cornerRadius,
            maxWidth = maxWidth,
            outsideMargin = outsideMargin,
            insideMargin = insideMargin,
            stroke = stroke,
            containerColor = containerColor,
            defaultWindowInsetsPadding = defaultWindowInsetsPadding,
            onDismissRequest = { currentOnDismiss() },
            content = content,
        )
    }
}

@Composable
private fun DialogPanel(
    modifier: Modifier,
    largeScreen: Boolean,
    title: String?,
    titleColor: Color,
    summary: String?,
    summaryColor: Color,
    cornerRadius: Dp?,
    maxWidth: Dp,
    outsideMargin: DpSize,
    insideMargin: DpSize,
    stroke: EdgeStroke?,
    containerColor: Color,
    defaultWindowInsetsPadding: Boolean,
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTapGestures { onDismissRequest() }
                },
        )
        // MD3 dialog 恒居中（小屏不再底附着 sheet 形态）。
        val resolvedCorner = cornerRadius ?: Md3DialogDefaults.CornerRadius
        val shape = RoundedCornerShape(resolvedCorner)
        val alignment = Alignment.Center
        val maxPanelHeight = maxHeight - outsideMargin.height * 2
        Column(
            modifier = modifier
                .align(alignment)
                .padding(
                    start = outsideMargin.width,
                    end = outsideMargin.width,
                    top = outsideMargin.height,
                    bottom = outsideMargin.height,
                )
                .widthIn(min = DialogDefaults.MinWidth, max = maxWidth)
                .fillMaxWidth()
                .heightIn(max = maxPanelHeight)
                .clip(shape)
                .background(containerColor)
                .then(
                    if (stroke != null) {
                        Modifier.border(stroke.width, stroke.color, shape)
                    } else {
                        Modifier
                    },
                )
                .pointerInput(Unit) {
                    detectTapGestures { /* 面板本体消费，不落 scrim */ }
                }
                .semantics { if (title != null) paneTitle = title }
                .then(
                    if (defaultWindowInsetsPadding) {
                        Modifier.windowInsetsPadding(WindowInsets.ime)
                    } else {
                        Modifier
                    },
                )
                .padding(
                    start = insideMargin.width,
                    end = insideMargin.width,
                    top = insideMargin.height,
                    bottom = insideMargin.height,
                ),
            // 面板本体不滚动（双层滚动压扁修复）：外层
            // verticalScroll 给子项无限高，内容区
            // SheetRequestContent 的 weight(1f, fill=false)
            // 滚动列在无限高下压成 0，CENTER 只剩标题/
            // footer。滚动单层归内容区：面板 heightIn
            // 封顶，标题/摘要先量，content 以 weight 吃
            // 剩余有界高（短内容 shrink-wrap），其内滚动
            // 列/footer 固定语义成立。长标题/摘要各自
            // 封顶内滚（见下），不挤占内容区。
        ) {
            CompositionLocalProvider(
                LocalContentColor provides contentColorOn(containerColor),
            ) {
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = titleColor,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxPanelHeight * 0.3f)
                            .verticalScroll(rememberScrollState()),
                    )
                }
                if (summary != null) {
                    if (title != null) Spacer(modifier = Modifier.height(16.dp))
                    // 长摘要（如更新日志）封顶半屏内滚，
                    // 内容区与 footer 恒保留剩余高。
                    Text(
                        text = summary,
                        style = MaterialTheme.typography.bodyMedium,
                        color = summaryColor,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = maxPanelHeight * 0.5f)
                            .verticalScroll(rememberScrollState()),
                    )
                }
                if (title != null || summary != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                }
                Box(modifier = Modifier.weight(1f, fill = false)) {
                    content()
                }
            }
        }
    }
}

/** 对话框按钮角色（对位 rc06 Md3DialogButtonRole）。 */
enum class Md3DialogButtonRole {
    Normal,
    Primary,
    Destructive,
}

/** 按钮配色（对位 rc06 basic ButtonColors 四槽）。 */
class ButtonColors(
    val color: Color,
    val disabledColor: Color,
    val contentColor: Color,
    val disabledContentColor: Color,
)

/** 对话框按钮默认（角色配色 tonal 化：Primary=primary、Destructive=errorContainer、Normal=surfaceContainerHigh 灰面）。 */
object Md3DialogButtonDefaults {

    @Composable
    @ReadOnlyComposable
    fun colors(role: Md3DialogButtonRole): ButtonColors {
        val scheme = MaterialTheme.colorScheme
        return when (role) {
            Md3DialogButtonRole.Primary -> ButtonColors(
                color = scheme.primary,
                disabledColor = scheme.onSurface.copy(alpha = 0.12f),
                contentColor = scheme.onPrimary,
                disabledContentColor = scheme.onSurface.copy(alpha = 0.38f),
            )
            Md3DialogButtonRole.Destructive -> ButtonColors(
                color = scheme.errorContainer,
                disabledColor = scheme.onSurface.copy(alpha = 0.12f),
                contentColor = scheme.onErrorContainer,
                disabledContentColor = scheme.onSurface.copy(alpha = 0.38f),
            )
            Md3DialogButtonRole.Normal -> ButtonColors(
                color = scheme.surfaceContainerHigh,
                disabledColor = scheme.onSurface.copy(alpha = 0.12f),
                contentColor = scheme.onSurface,
                disabledContentColor = scheme.onSurface.copy(alpha = 0.38f),
            )
        }
    }

    @Composable
    @ReadOnlyComposable
    fun pressedColor(role: Md3DialogButtonRole): Color {
        // Pressed state layer：容器色叠 onSurface 10%
        // （primary 叠 onPrimary 10%），非降 alpha。
        val scheme = MaterialTheme.colorScheme
        return when (role) {
            Md3DialogButtonRole.Primary -> androidx.compose.ui.graphics.lerp(
                scheme.primary, scheme.onPrimary, 0.10f,
            )
            Md3DialogButtonRole.Destructive -> androidx.compose.ui.graphics.lerp(
                scheme.errorContainer, scheme.onErrorContainer, 0.10f,
            )
            Md3DialogButtonRole.Normal -> androidx.compose.ui.graphics.lerp(
                scheme.surfaceContainerHigh, scheme.onSurface, 0.10f,
            )
        }
    }
}

/**
 * 对话框按钮垫片：签名对位 rc06 `Md3DialogButton`，
 * material3 Button 语义（Role.Button、ripple、禁用置灰），
 * 角色配色 tonal 实色。
 */
@Composable
fun Md3DialogButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    role: Md3DialogButtonRole = Md3DialogButtonRole.Normal,
    cornerRadius: Dp = 999.dp,
    minWidth: Dp = 0.dp,
    minHeight: Dp = 40.dp,
    colors: ButtonColors = Md3DialogButtonDefaults.colors(role),
    pressedColor: Color = Md3DialogButtonDefaults.pressedColor(role),
    insideMargin: PaddingValues = PaddingValues(horizontal = 24.dp),
    interactionSource: MutableInteractionSource? = null,
    content: @Composable RowScope.() -> Unit,
) {
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val shape = RoundedCornerShape(cornerRadius)
    val containerColor = when {
        !enabled -> colors.disabledColor
        pressed -> pressedColor
        else -> colors.color
    }
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor
    Row(
        modifier = modifier
            .sizeIn(minWidth = minWidth, minHeight = minHeight)
            .clip(shape)
            .background(containerColor)
            .clickable(
                interactionSource = source,
                indication = ripple(),
                enabled = enabled,
                onClick = onClick,
            )
            .semantics { this.role = Role.Button }
            .padding(insideMargin),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            content()
        }
    }
}
