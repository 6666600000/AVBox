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
import com.github.avbox.osc.ui.platform.screenHeightDp
import androidx.compose.ui.unit.dp

private const val HOME_HERO_BACKDROP_SCALE = 1.3f

private const val HOME_HERO_BACKDROP_TOP_SCRIM = 0.42f

private const val HOME_HERO_BACKDROP_MIN_SCRIM = 0.44f

// 官方默认模糊档 BlurDefaults.BlurRadius（20dp），不再自创 24dp。
private val HomeHeroBackdropBlurRadius = top.yukonga.miuix.kmp.blur.BlurDefaults.BlurRadius.dp

// Hero 以下收至不透明画布：此前 0.62 透出海报，分区标题/
// 剧名压在海报色上对比度漂移看不清（2026-12-23 实机）。
private val HomeHeroBackdropRevealStops = arrayOf(
    0.33f to 1f,
    1f to 1f,
)

val homeHeroBackdropSupported: Boolean
    get() = isBlurSupported()

@Composable
fun HomeHeroBackdrop(
    pic: String,
    scrimColor: Color,
    modifier: Modifier = Modifier,
) {
    val screenHeightDp = screenHeightDp()
    val heroFraction = heroSpotlightHeight(screenHeightDp).value / screenHeightDp
    val scrimStops = remember(heroFraction) {
        arrayOf(0f to HOME_HERO_BACKDROP_TOP_SCRIM) +
            HeroSpotlightFadeStops.map { (position, alpha) ->
                position * heroFraction to alpha.coerceAtLeast(HOME_HERO_BACKDROP_MIN_SCRIM)
            } +
            HomeHeroBackdropRevealStops.map { (position, alpha) ->
                heroFraction + (1f - heroFraction) * position to alpha
            }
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
                .background(
                    Brush.verticalGradient(
                        *scrimStops
                            .map { (position, alpha) -> position to scrimColor.copy(alpha = alpha) }
                            .toTypedArray(),
                    ),
                ),
        )
    }
}
