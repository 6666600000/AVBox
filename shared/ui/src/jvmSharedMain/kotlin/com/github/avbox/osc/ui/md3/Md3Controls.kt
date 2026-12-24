package com.github.avbox.osc.ui.md3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator as M3CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator as M3LinearProgressIndicator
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.Role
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
        disabledCheckedThumbColor: Color = Md3Theme.colorScheme.disabledOnPrimary,
        disabledUncheckedThumbColor: Color = Md3Theme.colorScheme.disabledOnSecondary,
        checkedTrackColor: Color = Md3Theme.colorScheme.primary,
        uncheckedTrackColor: Color = Md3Theme.colorScheme.surfaceContainerHighest,
        disabledCheckedTrackColor: Color = Md3Theme.colorScheme.disabledPrimary,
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

@Composable
fun Checkbox(
    state: ToggleableState,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier,
    colors: CheckboxColors = CheckboxDefaults.checkboxColors(),
    enabled: Boolean = true,
) {
    val shape = RoundedCornerShape(6.dp)
    val checked = state == ToggleableState.On
    val indeterminate = state == ToggleableState.Indeterminate
    val backgroundColor = when {
        checked || indeterminate -> if (enabled) {
            colors.checkedBackgroundColor
        } else {
            colors.disabledCheckedBackgroundColor
        }
        else -> Color.Transparent
    }
    val borderColor = when {
        checked || indeterminate -> backgroundColor
        enabled -> colors.uncheckedBackgroundColor
        else -> colors.disabledUncheckedBackgroundColor
    }
    val foregroundColor = when {
        checked || indeterminate -> if (enabled) {
            colors.checkedForegroundColor
        } else {
            colors.disabledCheckedForegroundColor
        }
        else -> Color.Transparent
    }
    val toggleModifier = if (onClick != null) {
        Modifier.triStateToggleable(
            state = state,
            enabled = enabled,
            role = Role.Checkbox,
            onClick = onClick,
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier
            .size(24.dp)
            .clip(shape)
            .background(backgroundColor, shape)
            .border(width = 2.dp, color = borderColor, shape = shape)
            .then(toggleModifier),
        contentAlignment = Alignment.Center,
    ) {
        if (checked) {
            Icon(
                painter = rememberSymbolPainter(Md3Icons.Symbol.Ok),
                contentDescription = null,
                tint = foregroundColor,
                modifier = Modifier.size(16.dp),
            )
        } else if (indeterminate) {
            Canvas(modifier = Modifier.size(12.dp)) {
                drawLine(
                    color = foregroundColor,
                    start = Offset(0f, size.height / 2f),
                    end = Offset(size.width, size.height / 2f),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
        }
    }
}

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
        disabledCheckedBackgroundColor: Color = Md3Theme.colorScheme.disabledPrimary,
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
            modifier = modifier.height(height),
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
    val MinHeight = 28.dp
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

@Composable
fun LinearProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    height: Dp = ProgressIndicatorDefaults.DefaultLinearProgressIndicatorHeight,
) {
    M3LinearProgressIndicator(
        progress = progress,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        color = colors.foregroundColor,
        trackColor = colors.backgroundColor,
        strokeCap = StrokeCap.Round,
    )
}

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
        M3LinearProgressIndicator(
            modifier = modifier
                .fillMaxWidth()
                .height(height),
            color = colors.foregroundColor,
            trackColor = colors.backgroundColor,
            strokeCap = StrokeCap.Round,
        )
    }
}

@Composable
fun CircularProgressIndicator(
    progress: () -> Float,
    modifier: Modifier = Modifier,
    colors: ProgressIndicatorColors = ProgressIndicatorDefaults.progressIndicatorColors(),
    strokeWidth: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorStrokeWidth,
    size: Dp = ProgressIndicatorDefaults.DefaultCircularProgressIndicatorSize,
) {
    M3CircularProgressIndicator(
        progress = progress,
        modifier = modifier.size(size),
        color = colors.foregroundColor,
        strokeWidth = strokeWidth,
        trackColor = colors.backgroundColor,
        strokeCap = StrokeCap.Round,
    )
}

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
        M3CircularProgressIndicator(
            modifier = modifier.size(size),
            color = colors.foregroundColor,
            strokeWidth = strokeWidth,
            trackColor = colors.backgroundColor,
            strokeCap = StrokeCap.Round,
        )
    }
}

object ProgressIndicatorDefaults {
    val DefaultLinearProgressIndicatorHeight = 4.dp
    val DefaultCircularProgressIndicatorStrokeWidth = 4.dp
    val DefaultCircularProgressIndicatorSize = 30.dp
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
