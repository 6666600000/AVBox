package com.github.avbox.osc.ui.player

import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.components.GlassOverlayHost
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.BasicComponent

// 弹窗面板：官方 GlassDialog 居中形态（largeScreen=true 官方
// 居中档、maxWidth=DialogDefaults.MaxWidth 420dp、60dp
// dialogGlass 材质/Small 描边/黑 20% Scrim 全官方默认）；
// backdrop 恒 null（视频 SurfaceView 采样不到，永不采样），
// 走官方不透明回退。原自研宿主（scale 0.90 入场、CenterEnd
// 贴右）已停用；键盘避让保留（imePadding + 官方 insets）。
// 内容自带播放缩放 padding（VS_30 等），insideMargin 置零
// 避免与官方 24dp 双叠；outsideMargin 官方默认。

val LocalPlayerSheetDismiss = staticCompositionLocalOf<() -> Unit> { {} }

val LocalPlayerSheetDismissThen = staticCompositionLocalOf<(action: () -> Unit) -> Unit> { { it() } }

@Composable
fun PlayerDialog(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    var entered by remember { mutableStateOf(false) }
    var closing by remember { mutableStateOf(false) }
    var finished by remember { mutableStateOf(false) }
    var pendingAfter by remember { mutableStateOf<(() -> Unit)?>(null) }

    // 官方 Glass Overlay 挂载首帧 show=false、下一帧 true，
    // 复刻官方示例开关时序（同 SheetHost 防只有 Scrim 无面板）。
    LaunchedEffect(Unit) { entered = true }

    fun finish() {
        if (finished) return
        finished = true
        // 回调顺序同旧宿主：dismissThen 先执行 action 再 onDismiss；
        // 普通关闭只 onDismiss。均在退场动画完成后触发。
        pendingAfter?.invoke()
        pendingAfter = null
        onDismiss()
    }

    // 退场看门狗：onDismissFinished 迟迟不回调时强制收尾，
    // 避免请求残留（同 SheetHost 900ms 口径）。
    LaunchedEffect(closing) {
        if (!closing) return@LaunchedEffect
        delay(900L)
        finish()
    }

    val dismissAnimated: () -> Unit = {
        if (!closing) closing = true
    }
    val dismissThen: (() -> Unit) -> Unit = { action ->
        if (!closing) {
            pendingAfter = action
            closing = true
        }
    }

    PlatformBackHandler(enabled = !closing) { dismissAnimated() }

    PlayerDarkTheme {
        GlassOverlayHost {
            GlassDialog(
                onDismissRequest = { dismissAnimated() },
                show = entered && !closing,
                backdrop = null,
                modifier = Modifier.imePadding(),
                renderInRootScaffold = false,
                largeScreen = true,
                maxWidth = DialogDefaults.MaxWidth,
                outsideMargin = DialogDefaults.outsideMargin,
                insideMargin = DpSize(0.dp, 0.dp),
                containerColor = GlassDialogDefaults.containerColor(),
                onDismissFinished = { finish() },
            ) {
                CompositionLocalProvider(
                    LocalPlayerSheetDismiss provides dismissAnimated,
                    LocalPlayerSheetDismissThen provides dismissThen,
                    content = content,
                )
            }
        }
    }
}

@Composable
fun SheetPanel(
    width: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 面板表面由官方 GlassDialog 提供，不再自绘第二层玻璃面；
    // 宽度钳官方上限 420dp（存量 480/520/640/960 缩放宽
    // 一律钳制，窄于上限时保持原宽）。
    PlayerDarkTheme {
        Column(
            modifier = modifier.width(minOf(width, DialogDefaults.MaxWidth)),
            content = content,
        )
    }
}

@Composable
fun SheetTitle(text: String) {
    Text(
        text = text,
        color = MiuixTheme.colorScheme.onSurface,
        style = playerTextStyle(PlayerDims.TS_26),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.Center,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = playerDim(PlayerDims.VS_30)),
    )
}

@Composable
fun SheetButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    contentPadding: Dp = 0.dp,
    iconRes: DrawableResource? = null,
    iconSymbol: VariableSymbol? = null,
    onPressChange: ((Boolean) -> Unit)? = null,
) {
    // 官方 Miuix Button：按压洗色/语义由组件承担；选中态全站
    // 统一语言（同 MiuixChip）：白卡 surfaceContainer + primary
    // 字 + 1dp primary 描边，不再 primaryContainer 蓝填充；
    // 未选中 surfaceContainerHighest + onSurface。高度保持
    // 播放面板原尺寸（VS_40 缩放高），圆角引官方
    // ButtonDefaults.CornerRadius。
    val container = if (selected) {
        MiuixTheme.colorScheme.surfaceContainer
    } else {
        MiuixTheme.colorScheme.surfaceContainerHighest
    }
    val contentColor = if (selected) {
        MiuixTheme.colorScheme.primary
    } else {
        MiuixTheme.colorScheme.onSurface
    }
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(pressed) { onPressChange?.invoke(pressed) }
    Button(
        onClick = onClick,
        modifier = modifier
            .semantics { this.selected = selected }
            .then(
                if (selected) {
                    Modifier.border(
                        1.dp,
                        MiuixTheme.colorScheme.primary,
                        RoundedCornerShape(ButtonDefaults.CornerRadius),
                    )
                } else {
                    Modifier
                },
            )
            .height(playerDim(PlayerDims.VS_40)),
        cornerRadius = ButtonDefaults.CornerRadius,
        minWidth = 0.dp,
        minHeight = 0.dp,
        colors = ButtonDefaults.buttonColors(
            color = container,
            contentColor = contentColor,
        ),
        insideMargin = PaddingValues(horizontal = contentPadding, vertical = 0.dp),
        interactionSource = interactionSource,
    ) {
        val iconPainter = when {
            iconSymbol != null -> rememberSymbolPainter(iconSymbol)
            iconRes != null -> painterResource(iconRes)
            else -> null
        }
        if (iconPainter != null) {
            Icon(
                painter = iconPainter,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(playerDim(PlayerDims.VS_24)),
            )
            Spacer(Modifier.width(playerDim(PlayerDims.VS_8)))
        }
        Text(
            text = text,
            color = contentColor,
            style = playerTextStyle(PlayerDims.TS_20),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

private const val ACTION_FLASH_MS = 100L

@Composable
fun SheetTextAction(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    padding: Dp? = null,
    fontSizeMm: Float = PlayerDims.TS_20,
) {
    // 官方 TextButton（primary 文字色），字阶随播放缩放。
    TextButton(
        text = text,
        onClick = onClick,
        modifier = modifier,
        minWidth = 0.dp,
        minHeight = 0.dp,
        colors = ButtonDefaults.textButtonColorsPrimary(),
        insideMargin = PaddingValues(
            horizontal = padding ?: playerDim(PlayerDims.VS_10),
            vertical = playerDim(PlayerDims.VS_10),
        ),
        textStyle = playerTextStyle(fontSizeMm),
    )
}

@Composable
fun SheetHeaderRow(
    title: String,
    modifier: Modifier = Modifier,
    action: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = playerDim(PlayerDims.VS_30)),
        contentAlignment = Alignment.Center,
    ) {
        SheetTitle(title)
        if (action != null) {
            Box(Modifier.align(Alignment.CenterEnd)) { action() }
        }
    }
}

@Composable
fun SheetActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: DrawableResource? = null,
    iconSymbol: VariableSymbol? = null,
) {
    var flashing by remember { mutableStateOf(false) }
    LaunchedEffect(flashing) {
        if (flashing) {
            delay(ACTION_FLASH_MS)
            flashing = false
        }
    }
    SheetButton(
        text = text,
        iconRes = iconRes,
        iconSymbol = iconSymbol,
        selected = flashing,
        onClick = {
            flashing = true
            onClick()
        },
        modifier = modifier,
    )
}

@Composable
fun SheetLabelRow(label: String, content: @Composable RowScope.() -> Unit) {
    // 官方 BasicComponent 本体：标签作 startAction、控件区作
    // 内容槽；面板缩放内距保留（VS 体系），行高由官方
    // BasicComponent 最小高与控件高共同决定。
    BasicComponent(
        modifier = Modifier.fillMaxWidth(),
        insideMargin = PaddingValues(
            vertical = playerDim(PlayerDims.VS_5),
            horizontal = playerDim(PlayerDims.VS_30),
        ),
        startAction = {
            Text(
                text = label,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                style = playerTextStyle(PlayerDims.TS_20),
                textAlign = TextAlign.End,
                modifier = Modifier.width(playerDim(PlayerDims.VS_120)),
            )
        },
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = playerDim(PlayerDims.VS_20))
                .height(playerDim(PlayerDims.VS_50)),
            verticalAlignment = Alignment.CenterVertically,
        ) { content() }
    }
}

@Composable
fun SheetChipRow(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_10))) {
        options.forEachIndexed { idx, label ->
            SheetButton(
                text = label,
                selected = idx == selected,
                onClick = { onSelect(idx) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
fun SheetStepper(
    valueText: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        SheetButton("-", onClick = onMinus, modifier = Modifier.size(playerDim(PlayerDims.VS_50)))
        Text(
            text = valueText,
            color = MiuixTheme.colorScheme.onSurface,
            style = playerTextStyle(PlayerDims.TS_20),
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        SheetButton("+", onClick = onPlus, modifier = Modifier.size(playerDim(PlayerDims.VS_50)))
    }
}

@Composable
fun SheetInput(
    value: String,
    onValueChange: (String) -> Unit,
    hint: String,
    modifier: Modifier = Modifier,
    onSubmit: (() -> Unit)? = null,
) {
    // 官方 Miuix TextField(state) 全默认规格：圆角
    // TextFieldDefaults.CornerRadius、InsideMargin(16,16)、
    // 底 secondaryContainer、聚焦 2dp primary 边框、label
    // 作 placeholder；不再自组底/边框/内边距。唯字号保留
    // 播放面板缩放体系 playerTextStyle(TS_26)：面板控件
    // 尺寸随 1280 设计宽缩放，套固定 sp 字阶会与缩放后的
    // 按钮/面板脱节（同 playerTextStyle 注释口径）。
    TextField(
        state = rememberHoistedTextFieldState(value, onValueChange),
        modifier = modifier,
        label = hint,
        useLabelAsPlaceholder = true,
        textStyle = playerTextStyle(PlayerDims.TS_26)
            .copy(color = MiuixTheme.colorScheme.onSurface),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        onKeyboardAction = onSubmit?.let { submit ->
            KeyboardActionHandler { submit() }
        },
        lineLimits = TextFieldLineLimits.SingleLine,
    )
}

@Composable
fun SheetLoading(modifier: Modifier = Modifier) {
    // 全站统一官方默认 30dp 环（不再随播放面板 VS 缩放）。
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
                .progressIndicatorColors(
                    foregroundColor = MiuixTheme.colorScheme.primary,
                    backgroundColor = Color.Transparent,
                ),
        )
    }
}