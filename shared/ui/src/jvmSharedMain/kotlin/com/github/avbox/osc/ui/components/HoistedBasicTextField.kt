package com.github.avbox.osc.ui.components

import androidx.compose.foundation.text.BasicSecureTextField
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldDecorator
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextObfuscationMode
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.flow.distinctUntilChanged

/**
 * 把外层持有的 String 状态桥接到 TextFieldState：供官方
 * Miuix TextField(state) 与 state-based BasicTextField 共用，
 * 外层 String 仍是真源（UDF），内部编辑经 snapshotFlow 回报。
 */
@Composable
fun rememberHoistedTextFieldState(
    value: String,
    onValueChange: (String) -> Unit,
): TextFieldState {
    val state = rememberTextFieldState(value)
    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .distinctUntilChanged()
            .collect(onValueChange)
    }
    LaunchedEffect(value) {
        if (state.text.toString() != value) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }
    return state
}

/**
 * 把外层持有的 String 状态桥接到 TextFieldState，供 state-based BasicTextField 使用。
 */
@Composable
fun HoistedBasicTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    textStyle: TextStyle,
    cursorBrush: Brush,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    onKeyboardAction: (() -> Unit)? = null,
    masked: Boolean = false,
    revealSecret: Boolean = false,
    decorator: TextFieldDecorator? = null,
) {
    val state = rememberHoistedTextFieldState(value, onValueChange)
    val actionHandler = onKeyboardAction?.let { submit -> KeyboardActionHandler { submit() } }
    if (masked) {
        BasicSecureTextField(
            state = state,
            modifier = modifier,
            enabled = enabled,
            textObfuscationMode = if (revealSecret) {
                TextObfuscationMode.Visible
            } else {
                TextObfuscationMode.Hidden
            },
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = actionHandler,
            cursorBrush = cursorBrush,
            decorator = decorator,
        )
    } else {
        BasicTextField(
            state = state,
            modifier = modifier,
            enabled = enabled,
            textStyle = textStyle,
            keyboardOptions = keyboardOptions,
            onKeyboardAction = actionHandler,
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = cursorBrush,
            decorator = decorator,
        )
    }
}
