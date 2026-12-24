package com.github.avbox.osc.ui.md3host

import androidx.compose.runtime.Composable

@Composable
expect fun Md3BackHandler(enabled: Boolean = true, onBack: () -> Unit)
