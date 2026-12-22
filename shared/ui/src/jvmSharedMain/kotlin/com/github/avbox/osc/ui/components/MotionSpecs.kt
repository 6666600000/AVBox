package com.github.avbox.osc.ui.components

import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.runtime.Composable
import top.yukonga.miuix.kmp.glass.GlassMotion

/**
 * 全站动效规格：Miuix 弹簧物理（miuix-glass 官方 GlassMotion
 * folmeSpring，springOf(damping, responseSeconds)），不再读
 * M3 Expressive MotionScheme。参数由旧 Expressive 刚度换算
 * response = 2π/√stiffness、阻尼不变，手感等价：
 * fastSpatial 0.6/800→0.22s、spatial 0.8/380→0.32s、
 * slowSpatial 0.8/200→0.44s、effects 1.0/1600→0.16s（无过冲）。
 * 非 Composable 依赖，可在任意上下文取用。
 */
@Composable
fun <T> motionFastSpatialSpec(): FiniteAnimationSpec<T> = GlassMotion.springOf(0.6f, 0.22f)

@Composable
fun <T> motionSpatialSpec(): FiniteAnimationSpec<T> = GlassMotion.springOf(0.8f, 0.32f)

@Composable
fun <T> motionSlowSpatialSpec(): FiniteAnimationSpec<T> = GlassMotion.springOf(0.8f, 0.44f)

@Composable
fun <T> motionEffectsSpec(): FiniteAnimationSpec<T> = GlassMotion.springOf(1.0f, 0.16f)
