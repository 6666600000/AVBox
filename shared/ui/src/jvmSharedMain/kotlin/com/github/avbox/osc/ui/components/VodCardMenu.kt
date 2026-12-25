package com.github.avbox.osc.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.github.avbox.osc.bean.Movie
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@Stable
class VodCardMenuState internal constructor(
    private val scope: CoroutineScope,
    private val lookupCollected: suspend (Movie.Video) -> Boolean,
    private val onCollectToggle: (Movie.Video, Boolean) -> Unit,
) {

    var menu by mutableStateOf<Pair<Movie.Video, Boolean>?>(null)

    fun show(video: Movie.Video) {
        scope.launch {
            menu = video to lookupCollected(video)
        }
    }

    fun collect(video: Movie.Video, toCollect: Boolean) {
        onCollectToggle(video, toCollect)
    }
}

@Composable
fun rememberVodCardMenuState(
    lookupCollected: suspend (Movie.Video) -> Boolean,
    onCollectToggle: (Movie.Video, Boolean) -> Unit,
): VodCardMenuState {
    val scope = rememberCoroutineScope()
    return remember(scope) { VodCardMenuState(scope, lookupCollected, onCollectToggle) }
}

/**
 * 海报长按菜单。登记偏离（组件统一批 4）：不走 AnchoredMenu
 * 锚定形态——长按触发点在各宿主的卡片网格内，[VodCardMenuState]
 * 只持有 video/collected、无锚点 bounds，改锚定需把锚点坐标
 * 穿过 Home/Detail/Partition/Search 四宿主的长按回调链；
 * 现居中 dialog 内 menu item 行功能完整，保留登记，后续若
 * 长按回调带坐标再迁移。
 */
@Composable
fun VodCardMenu(state: VodCardMenuState, onSearchSimilar: (String) -> Unit) {
    state.menu?.let { (video, collected) ->
        val collectLabel = stringResource(Res.string.detail_collect)
        val uncollectLabel = stringResource(Res.string.detail_uncollect)
        val searchSimilarLabel = stringResource(Res.string.vodcard_search_similar)
        // 长按两项走 menu 形态（居中 dialog 内的 menu item
        // 行），不再占整张底抽屉。
        AVBoxDialog(
            onDismissRequest = { state.menu = null },
            title = video.name,
        ) {
            val dismissThen = LocalSheetDismissThen.current
            val options = if (collected) {
                listOf(uncollectLabel, searchSimilarLabel)
            } else {
                listOf(collectLabel, searchSimilarLabel)
            }
            options.forEachIndexed { index, option ->
                com.github.avbox.osc.ui.md3host.Md3MenuItem(
                    text = option,
                    position = com.github.avbox.osc.ui.md3host.Md3MenuDefaults
                        .itemPosition(index, options.size),
                    onClick = {
                        dismissThen {
                            when (option) {
                                collectLabel -> state.collect(video, true)
                                uncollectLabel -> state.collect(video, false)
                                searchSimilarLabel ->
                                    onSearchSimilar(video.name ?: "")
                            }
                            state.menu = null
                        }
                    },
                )
            }
        }
    }
}

fun toVodInfo(video: Movie.Video): VodInfo {
    return VodInfo(id = video.id, name = video.name, pic = video.pic, sourceKey = video.sourceKey)
}
