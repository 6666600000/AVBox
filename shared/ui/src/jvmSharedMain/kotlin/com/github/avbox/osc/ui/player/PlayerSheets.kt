package com.github.avbox.osc.ui.player

import com.github.avbox.osc.ui.platform.PlatformBackHandler
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.OverlayRequest
import com.github.avbox.osc.ui.components.SheetVariant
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
import androidx.compose.foundation.layout.heightIn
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
import top.yukonga.miuix.kmp.glass.GlassDialogButton
import top.yukonga.miuix.kmp.glass.GlassDialogButtonRole
import top.yukonga.miuix.kmp.layout.DialogDefaults
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.preference.CheckboxLocation
import top.yukonga.miuix.kmp.preference.CheckboxPreference
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference

// 弹窗面板：并入统一弹窗宿主（OverlayRequest CENTER/RIGHT，官方
// GlassDialog 全默认形态）——largeScreen 不传（官方按窗口尺寸
// 判定：手机竖/横屏均为底部贴附档，大屏才居中）、maxWidth/
// outsideMargin/containerColor/insideMargin 全官方默认，各面板
// 内容不再自带 VS_30 横距/边缘纵距以免双叠；标题走官方 title
// 槽（title4 Medium 居中 + 底部 12dp）。backdrop 恒 null（视频
// SurfaceView 采样不到，永不采样），走官方不透明回退；恒深色
// 经 themeWrapper 双包（注册位求值容器/材质参数，渲染
// lambda 内再包内容，见 BottomSheet SheetThemed）。
// 挂载首帧 show=false 下一帧 true 的官方时序与 900ms 退场
// 看门狗由统一宿主承担（防 1.4.120 整页模糊/面板不出现复现，
// 勿删），不再自持第二套状态机；多面板同时打开按栈序叠放。
// 键盘避让保留（imePadding + 官方 insets）。

val LocalPlayerSheetDismiss = staticCompositionLocalOf<() -> Unit> { {} }

val LocalPlayerSheetDismissThen = staticCompositionLocalOf<(action: () -> Unit) -> Unit> { { it() } }

@Composable
fun PlayerDialog(
    onDismiss: () -> Unit,
    title: String? = null,
    // 长内容面板（弹幕/跳过设置）传 true：宿主内容区
    // weight(fill=false) 封顶 + 纵滚。官方 GlassDialog
    // 小屏档无高度封顶、无自带滚动（DialogContentLayout
    // 仅大屏档 heightIn 2/3 窗高），横屏总高超屏时
    // 顶部行会被裁且无从滚动；自带定高/内滚的面板
    // （弹幕搜索/选集）保持 false 防嵌套滚动。
    isScrollable: Boolean = false,
    // 横屏大面板靠右 opt-in：弹幕/跳过/字幕等设置类面板传
    // true；短单选/投屏等模态小面板保持官方对话框语义。
    rightInLandscape: Boolean = false,
    content: @Composable () -> Unit,
) {
    OverlayRequest(
        onDismissRequest = onDismiss,
        modifier = Modifier.imePadding(),
        // S4：横屏大面板靠屏幕右侧（自创容器，官方无右侧
        // 抽屉；行内官方组件），竖屏保持官方 GlassDialog。
        variant = if (rightInLandscape && screenOrientationLandscape()) {
            SheetVariant.RIGHT
        } else {
            SheetVariant.CENTER
        },
        // RIGHT 容器标题走 req.title；CENTER 走官方 dialogTitle 槽。
        title = title,
        dialogTitle = title,
        isScrollable = isScrollable,
        // 永不采样视频：不捕获页级 backdrop，官方不透明回退。
        solidContainer = true,
        themeWrapper = { panel -> PlayerDarkTheme { panel() } },
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        val sheetDismissThen = LocalSheetDismissThen.current
        // 返回先关面板（同旧 PlayerDialog 显式 BackHandler；
        // 退场中 requestDismiss 幂等，不重复回调）。
        PlatformBackHandler { dismissAnimated() }
        CompositionLocalProvider(
            LocalPlayerSheetDismiss provides dismissAnimated,
            // 回调顺序同旧宿主：退场动画后先 action 再 onDismiss
            // （统一宿主 dismissThen 本身不回调 onDismissRequest，
            // 此处补上，调用方靠 onDismiss 移除面板状态）。
            LocalPlayerSheetDismissThen provides { action: () -> Unit ->
                sheetDismissThen {
                    action()
                    onDismiss()
                }
            },
            content = content,
        )
    }
}

@Composable
fun SheetPanel(
    width: Dp,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    // 面板表面由官方宿主提供，不再自绘第二层玻璃面；内容
    // 主题已由宿主 themeWrapper 渲染位双包保证，此处
    // PlayerDarkTheme 为冗余保留（少动，防宿主外预览）。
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
    // M3：尺寸回官方固定 dp——不再以 VS_40 精确高钳制
    // （手机约 27-30dp < 官方 MinHeight 40dp），minWidth/
    // minHeight 走官方默认 58/40dp（rc06 basic/Button.kt
    // ButtonDefaults）；insideMargin 纵向回官方 13dp，
    // 横向官方 16dp（调用方显式 contentPadding 时保留其
    // 缩放横距）。面板内 playerDim 只留叠字层/间距。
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
            .semantics { this.selected = selected },
        colors = colors,
        insideMargin = PaddingValues(
            horizontal = if (contentPadding > 0.dp) contentPadding else 16.dp,
            vertical = 13.dp,
        ),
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


// 面板官方行封装（第二批 M1/M2/M5）：行本体一律官方
// Preference 组件、官方默认色（恒深色下不覆写）；宿主
// insideMargin 已给横距（对话框 24/底抽屉 12/右侧容器
// 16dp），行内横距传 0 防双叠（同 SettingsGroup 抽屉内
// SmallTitle 先例），纵距保留官方 BasicComponent 16dp。

@Composable
fun SheetSwitchRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    startAction: @Composable (() -> Unit)? = null,
) {
    SwitchPreference(
        checked = checked,
        onCheckedChange = onCheckedChange,
        title = title,
        modifier = modifier,
        startAction = startAction,
        insideMargin = PaddingValues(horizontal = 0.dp, vertical = 16.dp),
    )
}

@Composable
fun SheetSelectRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    // M2：官方 CheckboxPreference 单选行，勾选圈在行尾
    // （效果图定版；example CheckboxPreferenceEndDemo 同
    // 形态），选中不再整行 primary 填充。无选中态的动作
    // 列表（弹幕/字幕搜索、投屏设备）selected=false，
    // 点击即执行。
    CheckboxPreference(
        title = title,
        checked = selected,
        onCheckedChange = { onClick() },
        modifier = modifier,
        checkboxLocation = CheckboxLocation.End,
        insideMargin = PaddingValues(horizontal = 0.dp, vertical = 16.dp),
    )
}

@Composable
fun SheetSliderRow(
    title: String,
    value: Float,
    valueText: String?,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    startAction: @Composable (() -> Unit)? = null,
    // 堆叠距（同 SettingsGroup 官方 example SliderSection
    // 口径）：非末行底距 0 防相邻行 16+16 叠成 32dp。
    stackedAboveNext: Boolean = false,
) {
    SliderPreference(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier,
        title = title,
        startAction = startAction,
        valueText = valueText,
        valueRange = valueRange,
        steps = steps,
        onValueChangeFinished = onValueChangeFinished,
        hapticEffect = if (steps > 0) {
            SliderDefaults.SliderHapticEffect.Step
        } else {
            SliderDefaults.DefaultHapticEffect
        },
        insideMargin = PaddingValues(
            start = 0.dp,
            top = 16.dp,
            end = 0.dp,
            bottom = if (stackedAboveNext) 0.dp else 16.dp,
        ),
    )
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
    contentPadding: Dp = 0.dp,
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
        contentPadding = contentPadding,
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
                // M3：内容行高不钳 VS_50（约 35dp），官方
                // Button MinHeight 40dp 为下限，控件自然撑高。
                .heightIn(min = ButtonDefaults.MinHeight),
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
                // 窄钮偏离登记：多钮均分行宽，官方横内距
                // 16dp×2 挤截文字（弹幕速度钮实机），窄钮
                // 横内距收 VS_10；全宽钮保留官方 16dp。
                contentPadding = playerDim(PlayerDims.VS_10),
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
        SheetButton("-", onClick = onMinus, modifier = Modifier.width(ButtonDefaults.MinWidth), contentPadding = playerDim(PlayerDims.VS_10))
        Text(
            text = valueText,
            color = MiuixTheme.colorScheme.onSurface,
            style = playerTextStyle(PlayerDims.TS_20),
            textAlign = TextAlign.Center,
            modifier = Modifier.weight(1f),
        )
        SheetButton("+", onClick = onPlus, modifier = Modifier.width(ButtonDefaults.MinWidth), contentPadding = playerDim(PlayerDims.VS_10))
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