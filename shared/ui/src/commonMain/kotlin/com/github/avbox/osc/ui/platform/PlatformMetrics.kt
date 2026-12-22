package com.github.avbox.osc.ui.platform

import androidx.compose.runtime.Composable
import com.github.avbox.shared.core.PlatformEnv

fun platformSmallestWidthDp(): Int =
    if (PlatformEnv.isInstalled()) PlatformEnv.current().smallestWidthDp else 0

@Composable
expect fun screenOrientationLandscape(): Boolean
