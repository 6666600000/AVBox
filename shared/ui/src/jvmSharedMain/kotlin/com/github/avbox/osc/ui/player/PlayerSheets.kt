package com.github.avbox.osc.ui.player

import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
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
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialog
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.BasicComponent

// 弹窗面板：官方 GlassDialog 全默认形态——largeScreen 不传
// （官方按窗口尺寸判定：手机竖/横屏均为底部贴附档，大屏才
// 居中）、maxWidth/outsideMargin/containerColor 不传走官方
// 默认，insideMargin 显式取官方 DialogDefaults.insideMargin
// （24dp），各面板内容不再自带 VS_30 横距/边缘纵距以免双叠；
// 标题走官方 title 槽（title4 Medium 居中 + 底部 12dp）。
// backdrop 恒 null（视频 SurfaceView 采样不到，永不采样），
// 走官方不透明回退。键盘避让保留（imePadding + 官方 insets）。

val LocalPlayerSheetDismiss = staticCompositionLocalOf<() -> Unit> { {} }

val LocalPlayerSheetDismissThen = staticCompositionLocalOf<(action: () -> Unit) -> Unit> { { it() } }

@Composable
fun PlayerDialog(
    onDismiss: () -> Unit,
    title: String? = null,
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
        GlassDialog(
                onDismissRequest = { dismissAnimated() },
                show = entered && !closing,
                backdrop = null,
                modifier = Modifier.imePadding(),
                renderInRootScaffold = true,
                title = title,
                insideMargin = DialogDefaults.insideMargin,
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

@Composable
fun SheetPanel(
    width: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 面板表面由官方 GlassDialog 提供，不再自绘第二层玻璃面；
    // 宽度钳官方上限 420dp（存量 480/520/640/960 缩放宽
    // 一律钳制，窄于上限时保持原宽）；官方 maxWidth 含
    // insideMargin，内容实际可用宽上限为 420-48=372dp，
    // 超出部分由宿主约束钳制。
    PlayerDarkTheme {
        Column(
            modifier = modifier.width(minOf(width, DialogDefaults.MaxWidth)),
            content = content,
        )
    }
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
    // 官方 Miuix Button：选中 buttonColorsPrimary（primary
    // 填充 + onPrimary 字）、未选中 buttonColors 默认
    // （secondaryVariant + onSecondaryVariant），无自创描边/色。
    // minWidth/minHeight 不传走官方默认（58/40dp）：宽度不足
    // 58dp 的自适应按钮会被撑到 58dp；高度仍由下方
    // Modifier.height(VS_40) 精确约束（1280 缩放体系保留，
    // 手机上 VS_40 约 27-30dp < 官方 minHeight 40dp，
    // defaultMinSize 被精确高约束钳制，实际高不变）。
    // insideMargin 纵向置零同理：官方 13dp 纵距 ×2 接近
    // VS_40 全高，会把文字挤没；横距保留 contentPadding
    // 缩放口径。
    val colors = if (selected) {
        ButtonDefaults.buttonColorsPrimary()
    } else {
        ButtonDefaults.buttonColors()
    }
    val contentColor = colors.contentColor
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    LaunchedEffect(pressed) { onPressChange?.invoke(pressed) }
    Button(
        onClick = onClick,
        modifier = modifier
            .semantics { this.selected = selected }
            .height(playerDim(PlayerDims.VS_40)),
        colors = colors,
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
    primary: Boolean = false,
    fontSizeMm: Float = PlayerDims.TS_20,
) {
    // 官方 GlassDialogButton：普通动作 Normal（半透明 tonal
    // 底 + onBackground 字）、主动作 Primary（primary 填充）；
    // 圆角/最小高 50dp/横距 24dp 全官方默认。字号保留播放
    // 缩放体系 playerTextStyle，颜色走组件 LocalContentColor。
    GlassDialogButton(
        onClick = onClick,
        modifier = modifier,
        role = if (primary) {
            GlassDialogButtonRole.Primary
        } else {
            GlassDialogButtonRole.Normal
        },
    ) {
        Text(
            text = text,
            style = playerTextStyle(fontSizeMm),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun SheetActionRow(
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit,
) {
    // 标题已走 GlassDialog 官方 title 槽；带 action 的面板
    // 只保留这一行右对齐动作（横距由官方 insideMargin 提供）。
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterEnd,
    ) {
        action()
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
        // 横距由官方 insideMargin 24dp 提供，此处只留纵距。
        insideMargin = PaddingValues(
            vertical = playerDim(PlayerDims.VS_5),
            horizontal = 0.dp,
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