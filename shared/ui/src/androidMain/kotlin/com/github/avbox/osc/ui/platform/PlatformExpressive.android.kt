package com.github.avbox.osc.ui.platform

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import com.github.avbox.osc.ui.theme.continuousRoundedRectangle
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.LinearProgressIndicator

@Composable
actual fun PlatformLoadingIndicator(modifier: Modifier) {
    CircularProgressIndicator(modifier = modifier)
}

@Composable
actual fun PlatformLinearProgress(modifier: Modifier) {
    LinearProgressIndicator(modifier = modifier)
}

/** 原 M3 Expressive Cookie7 退役：连续圆角全圆形态。 */
@Composable
actual fun cookieCornerShape(): Shape = continuousRoundedRectangle(CornerSize(50))

/** 原 M3 Expressive Cookie12 退役：HyperOS 式连续圆角（squircle）徽标/头像形态。 */
@Composable
actual fun appBadgeShape(): Shape = continuousRoundedRectangle(CornerSize(28))

@Composable
actual fun PlatformMorphButton(
    onClick: () -> Unit,
    modifier: Modifier,
    contentPadding: PaddingValues,
    interactionSource: MutableInteractionSource?,
    content: @Composable RowScope.() -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        colors = ButtonDefaults.buttonColorsPrimary(),
        insideMargin = contentPadding,
        interactionSource = interactionSource,
        content = content,
    )
}
