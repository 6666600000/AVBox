package com.github.avbox.osc.ui.md3

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CheckboxDefaults as M3CheckboxDefaults
import androidx.compose.material3.CircularWavyProgressIndicator as M3CircularWavyProgressIndicator
import androidx.compose.material3.ContainedLoadingIndicator as M3ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.LinearWavyProgressIndicator as M3LinearWavyProgressIndicator
import androidx.compose.material3.LoadingIndicator as M3LoadingIndicator
import androidx.compose.material3.RadioButton as M3RadioButton
import androidx.compose.material3.RadioButtonDefaults as M3RadioButtonDefaults
import androidx.compose.material3.TriStateCheckbox as M3TriStateCheckbox
import androidx.compose.material3.Slider as M3Slider
import androidx.compose.material3.SliderDefaults as M3SliderDefaults
import androidx.compose.material3.Switch as M3Switch
import androidx.compose.material3.SwitchDefaults as M3SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.github.avbox.osc.ui.md3host.Md3Motion
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

/**
 * Switch / Checkbox / Slider / 进度指示垫片。
 * Switch 走 material3 本体（52×32 轨道与效果图定版一致）；
 * Checkbox 自组 24dp 盒（material3 本体 48dp 触控盒会撑大行布局），
 * 形态按 MD3：选中 primary 填充 + 对勾、未选中 2dp 边框；
 * Slider 走 material3 本体（值重载在 material3 1.5 已标弃用
 * 但仍可用，弃用警告不影响编译，后续可迁 SliderState）。
 */

@Composable
fun Switch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    colors: SwitchColors = SwitchDefaults.switchColors(),
    enabled: Boolean = true,
) {
    M3Switch(
        checked = checked,
        onCheckedChange = onCheckedChange,
        modifier = modifier,
        // MD3 thumb icon：开 check / 关 close，16dp。
        thumbContent = {
            // thumb 图标 check/close 交叉淡入（effects，
            // 与官方 thumb 位移 spatial 分工），不硬切。
            Crossfade(
                targetState = checked,
                animationSpec = Md3Motion.defaultEffects(),
                label = "switchThumbIcon",
            ) { isChecked ->
                Icon(
                    painter = rememberSymbolPainter(
                        if (isChecked) {
                            Md3Icons.Symbol.Ok
                        } else {
                            Md3Icons.Symbol.Close1
                        },
                    ),
                    contentDescription = null,
                    tint = if (isChecked) {
                        colors.checkedTrackColor
                    } else {
                        colors.uncheckedTrackColor
                    },
                    modifier = Modifier.size(M3SwitchDefaults.IconSize),
                )
            }
        },
        enabled = enabled,
        colors = M3SwitchDefaults.colors(
            checkedThumbColor = colors.checkedThumbColor,
            checkedTrackColor = colors.checkedTrackColor,
            checkedBorderColor = Color.Transparent,
            disabledCheckedThumbColor = colors.disabledCheckedThumbColor,
            disabledCheckedTrackColor = colors.disabledCheckedTrackColor,
            disabledCheckedBorderColor = Color.Transparent,
            uncheckedThumbColor = colors.uncheckedThumbColor,
            uncheckedTrackColor = colors.uncheckedTrackColor,
            // MD3 关闭态轨道带边框：边框色取关闭态拇指色
            // （默认档即 outline，与规格 #CCCCCC 轨道同族）。
            uncheckedBorderColor = colors.uncheckedThumbColor,
            disabledUncheckedThumbColor = colors.disabledUncheckedThumbColor,
            disabledUncheckedTrackColor = colors.disabledUncheckedTrackColor,
            disabledUncheckedBorderColor = colors.disabledUncheckedThumbColor,
        ),
    )
}

object SwitchDefaults {
    /**
     * MD3 默认档：开 primary 轨道 + onPrimary 拇指；
     * 关 surfaceContainerHighest 轨道 + outline 拇指/边框；
     * 禁用走状态层派生色。
     */
    @Composable
    fun switchColors(
        checkedThumbColor: Color = Md3Theme.colorScheme.onPrimary,
        uncheckedThumbColor: Color = Md3Theme.colorScheme.outline,
        disabledCheckedThumbColor: Color = Md3Theme.colorScheme.disabledOnSecondary,
        disabledUncheckedThumbColor: Color = Md3Theme.colorScheme.disabledOnSecondary,
        checkedTrackColor: Color = Md3Theme.colorScheme.primary,
        uncheckedTrackColor: Color = Md3Theme.colorScheme.surfaceContainerHighest,
        disabledCheckedTrackColor: Color = Md3Theme.colorScheme.disabledSecondary,
        disabledUncheckedTrackColor: Color = Md3Theme.colorScheme.disabledSecondary,
    ): SwitchColors = remember(
        checkedThumbColor,
        uncheckedThumbColor,
        disabledCheckedThumbColor,
        disabledUncheckedThumbColor,
        checkedTrackColor,
        uncheckedTrackColor,
        disabledCheckedTrackColor,
        disabledUncheckedTrackColor,
    ) {
        SwitchColors(
            checkedThumbColor = checkedThumbColor,
            uncheckedThumbColor = uncheckedThumbColor,
            disabledCheckedThumbColor = disabledCheckedThumbColor,
            disabledUncheckedThumbColor = disabledUncheckedThumbColor,
            checkedTrackColor = checkedTrackColor,
            uncheckedTrackColor = uncheckedTrackColor,
            disabledCheckedTrackColor = disabledCheckedTrackColor,
            disabledUncheckedTrackColor = disabledUncheckedTrackColor,
        )
    }
}

@Immutable
data class SwitchColors(
    val checkedThumbColor: Color,
    val uncheckedThumbColor: Color,
    val disabledCheckedThumbColor: Color,
    val disabledUncheckedThumbColor: Color,
    val checkedTrackColor: Color,
    val uncheckedTrackColor: Color,
    val disabledCheckedTrackColor: Color,
    val disabledUncheckedTrackColor: Color,
)

/**
 * Checkbox：原生 TriStateCheckbox（视觉盒 18dp/圆角 2、
 * 触控 48dp、state layer 40dp、勾选动画走 Expressive
 * motion）。onClick 为空时只呈现（行级点击由宿主承担，
 * 不挂第二交互节点）。
 */
@Composable
fun Checkbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    colors: CheckboxColors = CheckboxDefaults.checkboxColors(),
    enabled: Boolean = true,
) {
    M3TriStateCheckbox(
        state = state,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = M3CheckboxDefaults.colors(
            checkedColor = colors.checkedBackgroundColor,
            uncheckedColor = colors.uncheckedBackgroundColor,
            checkmarkColor = colors.checkedForegroundColor,
            disabledCheckedColor = colors.disabledCheckedBackgroundColor,
            disabledUncheckedColor = colors.disabledUncheckedBackgroundColor,
            disabledIndeterminateColor = colors.disabledCheckedBackgroundColor,
        ),
    )
}

/**
 * RadioButton（全规范批 2 新增原语）：原生 material3
 * （20dp 圆/触控 48dp/state layer），单选列表与
 * OptionMenu 批次接入，替代误用的 Checkbox。
 */
@Composable
fun RadioButton(
    selected: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: RadioButtonColors = RadioButtonDefaults.radioButtonColors(),
) {
    M3RadioButton(
        selected = selected,
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = M3RadioButtonDefaults.colors(
            selectedColor = colors.selectedColor,
            unselectedColor = colors.unselectedColor,
            disabledSelectedColor = colors.disabledSelectedColor,
            disabledUnselectedColor = colors.disabledUnselectedColor,
        ),
    )
}

object RadioButtonDefaults {
    @Composable
    fun radioButtonColors(
        selectedColor: Color = Md3Theme.colorScheme.primary,
        unselectedColor: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        disabledSelectedColor: Color = Md3Theme.colorScheme.disabledOnSecondary,
        disabledUnselectedColor: Color = Md3Theme.colorScheme.disabledOnSecondary,
    ): RadioButtonColors = remember(
        selectedColor,
        unselectedColor,
        disabledSelectedColor,
        disabledUnselectedColor,
    ) {
        RadioButtonColors(
            selectedColor = selectedColor,
            unselectedColor = unselectedColor,
            disabledSelectedColor = disabledSelectedColor,
            disabledUnselectedColor = disabledUnselectedColor,
        )
    }
}

@Immutable
data class RadioButtonColors(
    val selectedColor: Color,
    val unselectedColor: Color,
    val disabledSelectedColor: Color,
    val disabledUnselectedColor: Color,
)

object CheckboxDefaults {
    /**
     * MD3 默认档：选中 primary 填充 + onPrimary 对勾；
     * 未选中以 onSurfaceVariant 作边框色（uncheckedBackgroundColor
     * 在本垫片语义即边框色，存量工厂参数名保留）。
     */
    @Composable
    fun checkboxColors(
        checkedForegroundColor: Color = Md3Theme.colorScheme.onPrimary,
        uncheckedForegroundColor: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        disabledCheckedForegroundColor: Color = Md3Theme.colorScheme.disabledOnPrimary,
        disabledUncheckedForegroundColor: Color = Md3Theme.colorScheme.disabledOnPrimary,
        checkedBackgroundColor: Color = Md3Theme.colorScheme.primary,
        uncheckedBackgroundColor: Color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        disabledCheckedBackgroundColor: Color = Md3Theme.colorScheme.disabledSecondary,
        disabledUncheckedBackgroundColor: Color = Md3Theme.colorScheme.disabledSecondary,
    ): CheckboxColors = remember(
        checkedForegroundColor,
        uncheckedForegroundColor,
        disabledCheckedForegroundColor,
        disabledUncheckedForegroundColor,
        checkedBackgroundColor,
        uncheckedBackgroundColor,
        disabledCheckedBackgroundColor,
        disabledUncheckedBackgroundColor,
    ) {
        CheckboxColors(
            checkedForegroundColor = checkedForegroundColor,
            uncheckedForegroundColor = uncheckedForegroundColor,
            disabledCheckedForegroundColor = disabledCheckedForegroundColor,
            disabledUncheckedForegroundColor = disabledUncheckedForegroundColor,
            checkedBackgroundColor = checkedBackgroundColor,
            uncheckedBackgroundColor = uncheckedBackgroundColor,
            disabledCheckedBackgroundColor = disabledCheckedBackgroundColor,
            disabledUncheckedBackgroundColor = disabledUncheckedBackgroundColor,
        )
    }
}

@Immutable
data class CheckboxColors(
    val checkedForegroundColor: Color,
    val uncheckedForegroundColor: Color,
    val disabledCheckedForegroundColor: Color,
    val disabledUncheckedForegroundColor: Color,
    val checkedBackgroundColor: Color,
    val uncheckedBackgroundColor: Color,
    val disabledCheckedBackgroundColor: Color,
    val disabledUncheckedBackgroundColor: Color,
)

@Suppress("DEPRECATION")
@Composable
fun Slider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    onValueChangeFinished: (() -> Unit)? = null,
    reverseDirection: Boolean = false,
    height: Dp = SliderDefaults.MinHeight,
    colors: SliderColors = SliderDefaults.sliderColors(),
    hapticEffect: SliderDefaults.SliderHapticEffect = SliderDefaults.DefaultHapticEffect,
    // keyPoints/magnetThreshold 为存量磁吸刻度参数，material3
    // 无对应机制：保留签名面，steps 刻度由 material3 本体呈现。
    showKeyPoints: Boolean = false,
    keyPoints: List<Float>? = null,
    magnetThreshold: Float = 0.02f,
) {
    val haptic = LocalHapticFeedback.current
    var lastStepValue by remember { mutableStateOf(value) }
    LaunchedEffect(value, steps, hapticEffect) {
        if (hapticEffect != SliderDefaults.SliderHapticEffect.None && steps > 0) {
            val span = valueRange.endInclusive - valueRange.start
            if (span > 0f) {
                val stepSize = span / (steps + 1)
                val crossed = kotlin.math.abs(value - lastStepValue) >= stepSize * 0.99f
                val atEdge = value <= valueRange.start || value >= valueRange.endInclusive
                if (crossed || (hapticEffect == SliderDefaults.SliderHapticEffect.Edge && atEdge && value != lastStepValue)) {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    lastStepValue = value
                }
            }
        }
    }
    val slider: @Composable () -> Unit = {
        M3Slider(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier.height(maxOf(height, SliderDefaults.MinHeight)),
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            colors = M3SliderDefaults.colors(
                thumbColor = colors.thumbColor,
                activeTrackColor = colors.foregroundColor,
                activeTickColor = colors.keyPointForegroundColor,
                inactiveTrackColor = colors.backgroundColor,
                inactiveTickColor = colors.keyPointColor,
                disabledThumbColor = colors.disabledThumbColor,
                disabledActiveTrackColor = colors.disabledForegroundColor,
                disabledActiveTickColor = colors.disabledForegroundColor,
                disabledInactiveTrackColor = colors.disabledBackgroundColor,
                disabledInactiveTickColor = colors.disabledBackgroundColor,
            ),
        )
    }
    if (reverseDirection) {
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
            slider()
        }
    } else {
        slider()
    }
}

object SliderDefaults {
    /** MD3 Slider 触控高 48（粗轨+竖拇指原生 Expressive 形态）。 */
    val MinHeight = 48.dp
    val KeyPointRadius = 3.855.dp

    enum class SliderHapticEffect {
        None,
        Edge,
        Step,
    }

    val DefaultHapticEffect = SliderHapticEffect.Edge

    /** MD3 默认档：primary 拇指/已走轨道，surfaceContainerHighest 未走轨道。 */
    @Composable
    fun sliderColors(
        foregroundColor: Color = Md3Theme.colorScheme.primary,
        disabledForegroundColor: Color = Md3Theme.colorScheme.disabledPrimarySlider,
        backgroundColor: Color = Md3Theme.colorScheme.sliderBackground,
        disabledBackgroundColor: Color = Md3Theme.colorScheme.disabledSecondary,
        thumbColor: Color = Md3Theme.colorScheme.primary,
        disabledThumbColor: Color = Md3Theme.colorScheme.disabledOnPrimary,
        keyPointColor: Color = Md3Theme.colorScheme.sliderKeyPoint,
        keyPointForegroundColor: Color = Md3Theme.colorScheme.sliderKeyPointForeground,
    ): SliderColors = remember(
        foregroundColor,
        disabledForegroundColor,
        backgroundColor,
        disabledBackgroundColor,
        thumbColor,
        disabledThumbColor,
        keyPointColor,
        keyPointForegroundColor,
    ) {
        SliderColors(
            foregroundColor = foregroundColor,
            disabledForegroundColor = disabledForegroundColor,
            backgroundColor = backgroundColor,
            disabledBackgroundColor = disabledBackgroundColor,
            thumbColor = thumbColor,
            disabledThumbColor = disabledThumbColor,
            keyPointColor = keyPointColor,
            keyPointForegroundColor = keyPointForegroundColor,
        )
    }
}

@Immutable
data class SliderColors(
    val foregroundColor: Color,
    val disabledForegroundColor: Color,
    val backgroundColor: Color,
    val disabledBackgroundColor: Color,
    val thumbColor: Color,
    val disabledThumbColor: Color,
    val keyPointColor: Color,
    val keyPointForegroundColor: Color,
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    // 全规范默认波浪轨（原生 LinearWavyProgressIndicator：
    // 相位动画/端点 flatten/track gap 均原生）。
    M3LinearWavyProgressIndicator(
        progress = progress,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        color = colors.foregroundColor,
        trackColor = colors.backgroundColor,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LinearProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    if (progress != null) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = modifier,
            colors = colors,
            height = height,
        )
    } else {
        M3LinearWavyProgressIndicator(
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            color = colors.foregroundColor,
            trackColor = colors.backgroundColor,
        )
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    M3CircularWavyProgressIndicator(
        progress = progress,
        modifier = modifier.size(size),
        color = colors.foregroundColor,
        trackColor = colors.backgroundColor,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun CircularProgressIndicator(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    if (progress != null) {
        CircularProgressIndicator(
            progress = { progress },
            modifier = modifier,
            colors = colors,
            strokeWidth = strokeWidth,
            size = size,
        )
    } else {
        // 不确定态默认原生 LoadingIndicator（shape morphing），
        // 不再用圆环；size 参数作容器尺寸。
        M3LoadingIndicator(
            modifier = modifier.size(size),
            color = colors.foregroundColor,
        )
    }
}

object ProgressIndicatorDefaults {
    /** 波浪轨高（含振幅）：轨 4dp + 振幅上下。 */
    val DefaultLinearProgressIndicatorHeight = 10.dp
    val DefaultCircularProgressIndicatorStrokeWidth = 4.dp
    val DefaultCircularProgressIndicatorSize = 48.dp
    val DefaultInfiniteProgressIndicatorStrokeWidth = 2.dp
    val DefaultInfiniteProgressIndicatorOrbitingDotSize = 2.dp
    val DefaultInfiniteProgressIndicatorSize = 20.dp

    @Composable
    fun progressIndicatorColors(
        foregroundColor: Color = Md3Theme.colorScheme.primary,
        disabledForegroundColor: Color = Md3Theme.colorScheme.disabledPrimarySlider,
        backgroundColor: Color = Md3Theme.colorScheme.surfaceContainerHighest,
    ): ProgressIndicatorColors = remember(foregroundColor, disabledForegroundColor, backgroundColor) {
        ProgressIndicatorColors(
            foregroundColor = foregroundColor,
            disabledForegroundColor = disabledForegroundColor,
            backgroundColor = backgroundColor,
        )
    }
}

@Immutable
data class ProgressIndicatorColors(
    val foregroundColor: Color,
    val disabledForegroundColor: Color,
    val backgroundColor: Color,
)

/**
 * LoadingIndicator（全规范批 2 新增原语）：原生 shape-morphing
 * 加载指示，[contained] 为带容器档（下拉刷新/空态接入）。
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Md3Theme.colorScheme.primary,
    contained: Boolean = false,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
) {
    if (contained) {
        M3ContainedLoadingIndicator(
            modifier = modifier,
            containerColor = containerColor,
            indicatorColor = color,
        )
    } else {
        M3LoadingIndicator(modifier = modifier, color = color)
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LoadingIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    color: Color = Md3Theme.colorScheme.primary,
    contained: Boolean = false,
    containerColor: Color = Md3Theme.colorScheme.primaryContainer,
) {
    if (contained) {
        M3ContainedLoadingIndicator(
            progress = progress,
            modifier = modifier,
            containerColor = containerColor,
            indicatorColor = color,
        )
    } else {
        M3LoadingIndicator(progress = progress, modifier = modifier, color = color)
    }
}
