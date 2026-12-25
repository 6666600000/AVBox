package com.github.avbox.osc.ui.md3host

import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/** 输入框配色（对位 rc06 TextFieldColors 三槽）。 */
class TextFieldColors(
    val backgroundColor: Color,
    val labelColor: Color,
    val borderColor: Color,
)

/** 输入框默认（容器 tonal 实色 surfaceContainerHigh）。 */
object TonalTextFieldDefaults {
    val CornerRadius: Dp = 16.dp
    val InsideMargin: DpSize = DpSize(16.dp, 8.dp)

    @Composable
    @ReadOnlyComposable
    fun colors(
        backgroundColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
        labelColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        borderColor: Color = MaterialTheme.colorScheme.primary,
    ): TextFieldColors = TextFieldColors(
        backgroundColor = backgroundColor,
        labelColor = labelColor,
        borderColor = borderColor,
    )
}

/**
 * 输入框垫片：签名对位 rc06 `TonalTextField`（state 版），
 * material3 TextField 承接——tonal 实色容器、指示线透明、
 * 聚焦边框 primary、[useLabelAsPlaceholder] 时 label 作
 * placeholder 否则浮动 label。键盘选项/动作、输入/输出
 * 变换（含密码掩码）、行数限制直传 material3，IME 语义
 * 与宿主抽屉的键盘避让一致。
 */
@Composable
fun TonalTextField(
    state: TextFieldState,
    modifier: Modifier = Modifier,
    insideMargin: DpSize = TonalTextFieldDefaults.InsideMargin,
    colors: TextFieldColors = TonalTextFieldDefaults.colors(),
    cornerRadius: Dp = TonalTextFieldDefaults.CornerRadius,
    label: String = "",
    useLabelAsPlaceholder: Boolean = false,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    isError: Boolean = false,
    inputTransformation: InputTransformation? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: KeyboardActionHandler? = null,
    lineLimits: TextFieldLineLimits = TextFieldLineLimits.Default,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    onTextLayout: (Density.(getResult: () -> TextLayoutResult?) -> Unit)? = null,
    interactionSource: MutableInteractionSource? = null,
    cursorBrush: Brush = SolidColor(MaterialTheme.colorScheme.primary),
    outputTransformation: OutputTransformation? = null,
    scrollState: androidx.compose.foundation.ScrollState? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val resolvedScrollState = scrollState
        ?: androidx.compose.foundation.rememberScrollState()
    val source = interactionSource ?: remember { MutableInteractionSource() }
    val focused by source.collectIsFocusedAsState()
    TextField(
        state = state,
        modifier = modifier.border(
            width = if (focused || isError) 2.dp else 1.dp,
            color = when {
                isError -> scheme.error
                focused -> colors.borderColor
                else -> scheme.outlineVariant
            },
            shape = RoundedCornerShape(cornerRadius),
        ),
        isError = isError,
        enabled = enabled,
        readOnly = readOnly,
        textStyle = textStyle.copy(
            color = if (textStyle.color == Color.Unspecified) {
                scheme.onSurface
            } else {
                textStyle.color
            },
        ),
        label = if (label.isNotEmpty() && !useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        placeholder = if (label.isNotEmpty() && useLabelAsPlaceholder) {
            { Text(text = label) }
        } else {
            null
        },
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        keyboardOptions = keyboardOptions,
        onKeyboardAction = onKeyboardAction,
        lineLimits = lineLimits,
        onTextLayout = onTextLayout,
        scrollState = resolvedScrollState,
        shape = RoundedCornerShape(cornerRadius),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.backgroundColor,
            unfocusedContainerColor = colors.backgroundColor,
            disabledContainerColor = colors.backgroundColor,
            // 去指示线同 md3 TextField 真源，聚焦靠外描边。
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
            errorIndicatorColor = Color.Transparent,
            errorContainerColor = colors.backgroundColor,
            errorLabelColor = scheme.error,
            focusedLabelColor = colors.borderColor,
            unfocusedLabelColor = colors.labelColor,
            focusedPlaceholderColor = colors.labelColor,
            unfocusedPlaceholderColor = colors.labelColor,
            cursorColor = (cursorBrush as? SolidColor)?.value ?: scheme.primary,
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            disabledTextColor = scheme.onSurface.copy(alpha = 0.38f),
        ),
        contentPadding = PaddingValues(
            horizontal = insideMargin.width,
            vertical = insideMargin.height,
        ),
        interactionSource = source,
    )
}
