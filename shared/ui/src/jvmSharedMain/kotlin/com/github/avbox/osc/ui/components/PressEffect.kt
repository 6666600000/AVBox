package com.github.avbox.osc.ui.components

import androidx.compose.ui.unit.dp

val PressMorphCornerRadius = 8.dp

// 按压反馈已统一走 Miuix indication 按压洗色（MiuixIndication /
// Miuix 组件自带 pressable），旧 pressScale 缩放已删；仅播放
// 界面保留等价缩放手感（player/PlayerPressScale，GlassMotion
// pressDown/pressUp 弹簧，无 M3 依赖）。
