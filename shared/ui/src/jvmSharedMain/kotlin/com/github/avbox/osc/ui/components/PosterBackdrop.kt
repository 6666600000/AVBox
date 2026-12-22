package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.Image
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter

private const val BackdropScale = 1.3f

// 官方渐进模糊档 GlassTopAppBarDefaults.ProgressiveBlurRadius（32dp），不再自创 40dp。
private val BackdropBlurRadius = top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults.ProgressiveBlurRadius

private val BackdropScrimAlphas = listOf(0.22f, 0.48f, 0.80f)

// 沉浸详情：模糊海报只托顶部，海报底（约六成屏高）前溶入画布色，
// 下方恒为不透明画布。否则 hero 渐变以画布色收尾、其下仍透出
// 模糊海报亮带，播放行下方出现一条背景分层接缝（参考图无此带）。
private val ImmersiveBackdropScrimStops = arrayOf(
    0f to 0.18f,
    0.42f to 0.45f,
    0.58f to 0.92f,
    0.64f to 1f,
    1f to 1f,
)

@Composable
fun PosterBackdrop(
    pic: String?,
    modifier: Modifier = Modifier,
    // 渐隐底色：详情页传海报种子色 surface，其余默认主题 surface。
    scrimColor: Color? = null,
    immersiveFade: Boolean = false,
    onImage: ((Image) -> Unit)? = null,
) {
    val scrim = scrimColor ?: MiuixTheme.colorScheme.surface
    Box(modifier = modifier.fillMaxSize()) {
        if (!pic.isNullOrEmpty()) {
            AsyncImage(
                model = pic,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                onState = { state ->
                    if (state is AsyncImagePainter.State.Success) onImage?.invoke(state.result.image)
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        scaleX = BackdropScale
                        scaleY = BackdropScale
                    }
                    .blur(BackdropBlurRadius),
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (immersiveFade) {
                        Brush.verticalGradient(
                            *ImmersiveBackdropScrimStops
                                .map { (stop, alpha) -> stop to scrim.copy(alpha = alpha) }
                                .toTypedArray(),
                        )
                    } else {
                        Brush.verticalGradient(
                            colors = BackdropScrimAlphas.map {
                                scrim.copy(alpha = it)
                            },
                        )
                    },
                ),
        )
    }
}
