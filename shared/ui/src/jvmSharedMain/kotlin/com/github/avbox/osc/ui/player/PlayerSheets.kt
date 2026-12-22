package com.github.avbox.osc.ui.player

import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.components.HoistedBasicTextField
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldDecorator
import top.yukonga.miuix.kmp.basic.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.DrawableResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.GlassMotion
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme

// 弹窗面板：官方 GlassDialog 档——dialogGlass 60dp 材质
// （GlassDialogDefaults.material 内含 dynamicGlassMaterial
// 染色 α0.72，internal 只能经 Defaults 取）、Small 描边、
// style 固定浅色低光、圆角 DialogDefaults.CornerRadius 32dp、
// 宿主背景色官方 background；backdrop 恒 null 的不透明深色面
// （视频 SurfaceView 采样不到，永不采样）。
private val PanelGlassShape = GlassShape(DialogDefaults.CornerRadius)
private val ItemShape = RoundedCornerShape(16.dp)

private const val PANEL_ENTER_SCALE = 0.90f

val LocalPlayerSheetDismiss = staticCompositionLocalOf<() -> Unit> { {} }

val LocalPlayerSheetDismissThen = staticCompositionLocalOf<(action: () -> Unit) -> Unit> { { it() } }

@Composable
fun PlayerDialog(
    onDismiss: () -> Unit,
    alignment: Alignment = Alignment.Center,
    content: @Composable () -> Unit,
) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    var dismissed by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        progress.animateTo(1f, GlassMotion.dialogEnter())
    }

    DisposableEffect(Unit) {
        onDispose { if (closing && !dismissed) onDismiss() }
    }

    val dismissAnimated: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                progress.animateTo(0f, GlassMotion.dialogExit())
                dismissed = true
                onDismiss()
            }
        }
    }
    val dismissThen: (() -> Unit) -> Unit = { action ->
        if (!closing) {
            closing = true
            scope.launch {
                progress.animateTo(0f, GlassMotion.dialogExit())
                action()
                dismissed = true
                onDismiss()
            }
        }
    }

    PlatformBackHandler { if (!closing) dismissAnimated() }

    PlayerDarkTheme {
    // 尽量官方化（对齐 GlassDialog 宿主数值）：Scrim 黑 20%
    // （GlassDialogDefaults.ScrimColor）、outsideMargin 12dp、
    // maxWidth DialogDefaults.MaxWidth 420dp、IME 避让
    // （imePadding 只作用面板层，Scrim 仍全屏覆盖键盘区外）。
    // 不直接用 GlassDialog：其 Scaffold-hosted 形态无
    // CenterEnd 对齐（跳过设置抽屉式贴右）、内容自带面板会与
    // SheetPanel 双层，且视频之上 backdrop 恒 null 本就走
    // 不透明回退，自研宿主只保留对齐/退场回调语义。
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = progress.value }
                .background(GlassDialogDefaults.ScrimColor)
                .clickable(
                    enabled = !closing,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { dismissAnimated() },
                ),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(
                    horizontal = DialogDefaults.outsideMargin.width,
                    vertical = DialogDefaults.outsideMargin.height,
                ),
            contentAlignment = alignment,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = DialogDefaults.MaxWidth)
                    .graphicsLayer {
                        val p = progress.value
                        val scale = PANEL_ENTER_SCALE + (1f - PANEL_ENTER_SCALE) * p
                        scaleX = scale
                        scaleY = scale
                        alpha = p
                    }
                    .pointerInput(Unit) { detectTapGestures { } },
            ) {
                CompositionLocalProvider(
                    LocalPlayerSheetDismiss provides dismissAnimated,
                    LocalPlayerSheetDismissThen provides dismissThen,
                    content = content,
                )
            }
        }
        if (closing) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {},
                    ),
            )
        }
    }
    }
}

private val FocusStroke = 2.dp

@Composable
fun SheetPanel(
    width: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    PlayerDarkTheme {
        val panelColor = GlassDialogDefaults.containerColor()
        Box(
            modifier = modifier
                .width(width)
                .glassPanel(
                    backdrop = null,
                    shape = PanelGlassShape,
                    style = GlassDefaults.Style,
                    alpha = 1f,
                    material = GlassDialogDefaults.material(),
                    stroke = GlassDialogDefaults.stroke(),
                    shading = false,
                    fallback = Modifier
                        .clip(PanelGlassShape)
                        .background(panelColor),
                ),
        ) {
            Column(content = content)
        }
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
    // 官方 Miuix Button：按压洗色/语义由组件承担；选中态沿用
    // primaryContainer + onPrimaryContainer（与详情可选卡/chip 同语言），
    // 未选中 surfaceContainerHighest + onSurface。高度/圆角保持播放
    // 面板原尺寸（VS_40 缩放高、16dp 圆角），字阶 body2 Normal。
    val container = if (selected) {
        MiuixTheme.colorScheme.primaryContainer
    } else {
        MiuixTheme.colorScheme.surfaceContainerHighest
    }
    val contentColor = if (selected) {
        MiuixTheme.colorScheme.onPrimaryContainer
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
            .height(playerDim(PlayerDims.VS_40)),
        cornerRadius = 16.dp,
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
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = playerDim(PlayerDims.VS_5), horizontal = playerDim(PlayerDims.VS_30)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            style = playerTextStyle(PlayerDims.TS_20),
            textAlign = TextAlign.End,
            modifier = Modifier.width(playerDim(PlayerDims.VS_120)),
        )
        Row(
            Modifier
                .weight(1f)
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
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .background(MiuixTheme.colorScheme.surfaceContainerHighest, ItemShape)
            .border(
                if (focused) FocusStroke else 1.dp,
                if (focused) {
                    MiuixTheme.colorScheme.primary
                } else {
                    MiuixTheme.colorScheme.dividerLine
                },
                ItemShape,
            )
            .padding(horizontal = playerDim(PlayerDims.VS_20), vertical = playerDim(PlayerDims.VS_10)),
        contentAlignment = Alignment.CenterStart,
    ) {
        HoistedBasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = playerTextStyle(PlayerDims.TS_26)
                .copy(color = MiuixTheme.colorScheme.onSurface),
            cursorBrush = SolidColor(MiuixTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            onKeyboardAction = onSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { focused = it.isFocused },
            decorator = TextFieldDecorator { inner ->
                Box {
                    if (value.isEmpty()) {
                        Text(
                            text = hint,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            style = playerTextStyle(PlayerDims.TS_26),
                            maxLines = 1,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
fun SheetLoading(size: Dp, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(
            size = size,
            strokeWidth = playerDim(PlayerDims.VS_2),
            colors = top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
                .progressIndicatorColors(
                    foregroundColor = MiuixTheme.colorScheme.primary,
                    backgroundColor = Color.Transparent,
                ),
        )
    }
}