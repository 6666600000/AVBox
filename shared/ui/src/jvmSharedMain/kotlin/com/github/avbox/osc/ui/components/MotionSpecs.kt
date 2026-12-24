package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import com.github.avbox.osc.ui.md3glass.GlassMotion

/**
 * 全站动效规格：只取 Miuix 官方 GlassMotion folme 预设
 * （miuix-glass 0.9.5-rc06 公开 API），不再自创 springOf 参数：
 * fastSpatial = popupEnter（0.8/0.28s，入场空间）、
 * spatial = default（0.95/0.35s，官方通用）、
 * slowSpatial = navIndicatorTrail（0.75/0.5s，官方最慢通用档）、
 * effects = pressDown（0.99/0.15s，无过冲的官方最快档，
 * 供 alpha/颜色等非空间属性）。
 */
@Composable
fun <T> motionFastSpatialSpec(): FiniteAnimationSpec<T> = GlassMotion.popupEnter()

@Composable
fun <T> motionSpatialSpec(): FiniteAnimationSpec<T> = GlassMotion.default()

@Composable
fun <T> motionSlowSpatialSpec(): FiniteAnimationSpec<T> = GlassMotion.navIndicatorTrail()

@Composable
fun <T> motionEffectsSpec(): FiniteAnimationSpec<T> = GlassMotion.pressDown()
