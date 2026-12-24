package com.github.avbox.osc.ui.md3glass

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable

@Composable
actual fun Md3BackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
