package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.graphics.Color
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.Image
import coil3.compose.AsyncImage
import coil3.compose.AsyncImagePainter
import coil3.compose.LocalPlatformContext
import coil3.request.ImageRequest

private const val BackdropScale = 1.3f

// 官方渐进模糊档 Md3TopAppBarDefaults.ProgressiveBlurRadius（32dp），不再自创 40dp。
private val BackdropBlurRadius = 32.dp

private val BackdropScrimAlphas = listOf(0.22f, 0.48f, 0.80f)

// 沉浸详情：模糊海报只托顶部，溶入画布色须在选集区之前完成。
// hero 在列表里滚动、backdrop 固定：上一版 0.64 屏高才不透明，
// 滚动后 hero 底边落在 backdrop 仍透亮带的位置，播放行下方
// 仍是一条亮带接缝（1.4.135 实机）。现 0.48 屏高起恒不透明
// 画布，选集/演职员区恒深色底（照参考图）；hero 海报层底边
// 另有 alpha 渐隐兜任意滚动位置的硬边。
private val ImmersiveBackdropScrimStops = arrayOf(
    0f to 0.18f,
    0.28f to 0.55f,
    0.42f to 0.92f,
    0.48f to 1f,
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
    val scrim = scrimColor ?: Md3Theme.colorScheme.surface
    val context = LocalPlatformContext.current
    // 全屏 32dp 模糊下细节不可见：降采样解码（192x288）
    // 替原图，模糊/录制采样与内存开销同步降；种子色采样
    // 用小图结果不变。
    val request = remember(context, pic) {
        ImageRequest.Builder(context).data(pic).size(192, 288).build()
    }
    Box(modifier = modifier.fillMaxSize()) {
        if (!pic.isNullOrEmpty()) {
            AsyncImage(
                model = request,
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
