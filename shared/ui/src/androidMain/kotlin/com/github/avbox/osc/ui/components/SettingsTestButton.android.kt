package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.CircularProgressIndicator
import com.github.avbox.osc.ui.md3.ProgressIndicatorDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme

private val TestButtonContentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)

@Composable
actual fun SettingsTestButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier,
    loading: Boolean,
    enabled: Boolean,
) {
    // 按压反馈由 Miuix Button 自带 indication 洗色承担（旧 pressScale 已删）。
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled && !loading,
        colors = ButtonDefaults.buttonColorsPrimary(),
        insideMargin = TestButtonContentPadding,
    ) {
        if (loading) {
            CircularProgressIndicator(
                size = 16.dp,
                strokeWidth = 2.dp,
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = Md3Theme.colorScheme.onPrimary,
                    backgroundColor = Color.Transparent,
                ),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text)
    }
}
