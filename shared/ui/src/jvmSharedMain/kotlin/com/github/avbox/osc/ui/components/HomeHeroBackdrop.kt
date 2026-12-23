package com.github.avbox.osc.ui.components

import com.github.avbox.osc.ui.platform.isBlurSupported
import androidx.compose.animation.Crossfade
import com.github.avbox.osc.ui.components.motionEffectsSpec
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import com.github.avbox.osc.ui.platform.screenHeightDp
import androidx.compose.ui.unit.dp

private const val HOME_HERO_BACKDROP_SCALE = 1.3f

private const val HOME_HERO_BACKDROP_TOP_SCRIM = 0.42f

private const val HOME_HERO_BACKDROP_MIN_SCRIM = 0.44f

// 官方默认模糊档 BlurDefaults.BlurRadius（20dp），不再自创 24dp。
private val HomeHeroBackdropBlurRadius = top.yukonga.miuix.kmp.blur.BlurDefaults.BlurRadius.dp

// B 案（2026-12-23 用户选定）+ 延满慢曲线（同日用户
// 实机后定）：种子色晕越过 hero 底边延满剩余屏高淡至
// surface（原 200dp 到分类区已全白、延入感只有一小段），
// 分区不带不透明底，hero 与内容区无硬分界。淡出长度即
// 剩余高度（下方 minOf 以 1-heroFraction 钳制），常量取
// 足够大只作上限保留形态。
private const val HOME_HERO_TINT_FADE_DP = 10000f

// 色晕淡出曲线：(淡出进度, 种子色→surface 混合比)，
// 慢曲线：前段缓收（推荐标题处仍保留约八成种子色）、
// 后段渐入 surface，尾端不现色阶线。
private val HomeHeroTintFadeStops = arrayOf(
    0f to 0f,
    0.35f to 0.18f,
    0.7f to 0.55f,
    1f to 1f,
)

val homeHeroBackdropSupported: Boolean
    get() = isBlurSupported()

@Composable
fun HomeHeroBackdrop(
    pic: String,
    scrimColor: Color,
    surfaceColor: Color,
    modifier: Modifier = Modifier,
    // 列表滚动进度 0..1（hero 滚出比例）：backdrop 固定不随
    // 列表滚，分区去不透明底后滚动态内容会压到固定海报晕
    // 上，故随 hero 滚出把 backdrop 整体淡至 surface，滚过
    // hero 后内容区即纯 surface（防分区标题压海报色对比漂移
    // 回潮）。lambda 在本组合内求值，滚动重组只及 backdrop。
    scrollFade: () -> Float = { 0f },
) {
    val screenHeightDp = screenHeightDp()
    val heroFraction = heroSpotlightHeight(screenHeightDp).value / screenHeightDp
    val colorStops = remember(heroFraction, screenHeightDp, scrimColor, surfaceColor) {
        val tintFadeFraction = minOf(
            HOME_HERO_TINT_FADE_DP / screenHeightDp,
            (1f - heroFraction).coerceAtLeast(0f),
        )
        val heroStops = (arrayOf(0f to HOME_HERO_BACKDROP_TOP_SCRIM) +
            HeroSpotlightFadeStops.map { (position, alpha) ->
                position * heroFraction to alpha.coerceAtLeast(HOME_HERO_BACKDROP_MIN_SCRIM)
            }).map { (position, alpha) -> position to scrimColor.copy(alpha = alpha) }
        val tintStops = HomeHeroTintFadeStops.map { (progress, blend) ->
            heroFraction + tintFadeFraction * progress to lerp(scrimColor, surfaceColor, blend)
        }
        (heroStops + tintStops + (1f to surfaceColor))
            .distinctBy { it.first }
            .toTypedArray()
    }
    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
    ) {
        Crossfade(
            targetState = pic,
            animationSpec = motionEffectsSpec<Float>(),
            label = "homeHeroBackdrop",
        ) { target ->
            if (target.isNotEmpty()) {
                VodPoster(
                    name = null,
                    pic = target,
                    size = PosterSize.LARGE,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = HOME_HERO_BACKDROP_SCALE
                            scaleY = HOME_HERO_BACKDROP_SCALE
                        }
                        .blur(HomeHeroBackdropBlurRadius),
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(*colorStops)),
        )
        val fade = scrollFade().coerceIn(0f, 1f)
        if (fade > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceColor.copy(alpha = fade)),
            )
        }
    }
}
