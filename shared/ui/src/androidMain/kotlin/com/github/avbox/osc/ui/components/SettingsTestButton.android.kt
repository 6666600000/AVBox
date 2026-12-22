package com.github.avbox.osc.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

private val TestButtonContentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)

@Composable
actual fun SettingsTestButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    loading: Boolean,
    enabled: Boolean,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.pressScale(interactionSource),
        enabled = enabled && !loading,
        colors = ButtonDefaults.buttonColorsPrimary(),
        insideMargin = TestButtonContentPadding,
        interactionSource = interactionSource,
    ) {
        if (loading) {
            CircularProgressIndicator(
                size = 16.dp,
                strokeWidth = 2.dp,
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = MiuixTheme.colorScheme.onPrimary,
                    backgroundColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text)
    }
}
