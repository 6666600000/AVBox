package com.github.avbox.osc.ui

import androidx.compose.runtime.Immutable
import com.github.avbox.osc.bean.DetailTmdbImages
import com.github.avbox.osc.bean.DetailTmdbPersonState
import com.github.avbox.osc.bean.DetailTmdbPosterPathState
import com.github.avbox.osc.bean.TmdbDetail
import com.github.avbox.osc.bean.TmdbEpisode
import com.github.avbox.osc.bean.TmdbSearchHit
import com.github.avbox.osc.bean.VodInfo

sealed interface DetailPageState {

    data object Loading : DetailPageState

    data class Empty(val msg: String? = null) : DetailPageState

    data object Ready : DetailPageState
}

@Immutable
data class DetailSourceChip(
    val key: String,
    val name: String,
    val id: String = "",
    val title: String? = null,
    val pic: String? = null,
    val note: String? = null,
    val year: Int = 0,
    val current: Boolean = false,
)

@Immutable
data class TmdbManualUiState(
    val enabled: Boolean = true,
    val searching: Boolean = false,
    val failed: Boolean = false,
    val searched: Boolean = false,
    val results: List<TmdbSearchHit> = emptyList(),
    val currentId: Int = 0,
    val currentMediaType: String = "",
    val manual: Boolean = false,
)

@Immutable
data class DetailUiState(
    val pageState: DetailPageState = DetailPageState.Loading,
    val info: VodInfo? = null,
    val collected: Boolean = false,
    val followed: Boolean = false,
    val followUpdateDays: String? = null,
    val followUpdateHour: Int = 21,
    val currentSourceName: String? = null,
    val sourceChips: List<DetailSourceChip> = emptyList(),
    val sourcesSearching: Boolean = false,
    val qualityOptions: List<String> = emptyList(),
    val qualitySelected: Int = 0,
    val episodeSheetOpen: Boolean = false,
    val fullScreen: Boolean = false,
    val playMode: DetailPlayMode = DetailPlayMode.Detail,
    val posterStyleCode: Int = 0,
    val tmdbDetail: TmdbDetail? = null,
    val tmdbLogoPath: String? = null,
    val tmdbEpisodeMeta: List<TmdbEpisode>? = null,
    val tmdbHeroImages: DetailTmdbImages? = null,
    val tmdbHeroBackdrops: DetailTmdbImages? = null,
    val tmdbPosterPath: DetailTmdbPosterPathState? = null,
    val tmdbPerson: DetailTmdbPersonState? = null,
    val tmdbManual: TmdbManualUiState = TmdbManualUiState(),
)

interface DetailHost {

    fun onBack() = Unit

    fun onRetry() = Unit

    fun onPlay() = Unit


    fun onCast() = Unit

    fun onCollectToggle() = Unit

    fun onFollowSave(days: Set<Int>, hour: Int) = Unit

    fun onEpisodeClick(index: Int) = Unit

    fun onEpisodeSheetOpen() = Unit

    fun onEpisodeSheetDismiss() = Unit

    fun onFlagClick(flag: String) = Unit

    fun onQualitySwitch(index: Int) = Unit

    fun onSourceSwitch(sourceKey: String, vodId: String = "") = Unit

    fun onSourceSheetOpen() = Unit

    /** 第 40 条：播放器内选源面板打开（触发站源搜索，同详情抽屉）。 */
    fun onPlayerSourceSheetOpen() = Unit

    /** 第 40 条：播放器内切线路，原地重播续进度。 */
    fun onPlayerFlagClick(flag: String) = Unit

    /** 第 40 条：播放器内切站源，原地重播续进度。 */
    fun onPlayerSourceSwitch(sourceKey: String, vodId: String = "") = Unit

    fun onToggleReverse() = Unit

    fun onPosterPicture(url: String) = Unit

    fun onSeedColor(argb: Int?) = Unit

    fun seasonHintFor(name: String?, flag: String?): Int? = null

    fun ensureTmdbDetail(name: String?, altName: String?, year: Int) = Unit

    fun ensureTmdbLogo(title: String?, altTitle: String?, year: Int) = Unit

    fun ensureTmdbEpisodeMeta(
        name: String?,
        altName: String?,
        year: Int,
        episodeCount: Int,
        seasonHint: Int?,
        episodeNumbers: List<Int>,
    ) = Unit

    fun ensureTmdbHeroImages(title: String?, altTitle: String?, year: Int) = Unit

    fun ensureTmdbHeroBackdrops(title: String?, altTitle: String?, year: Int) = Unit

    fun ensureTmdbPerson(id: Int) = Unit

    fun ensureTmdbPosterPath(title: String?, altTitle: String?, year: Int) = Unit

    fun onTmdbManualOpen() = Unit

    fun onTmdbManualSearch(query: String) = Unit

    fun onTmdbManualApply(hit: TmdbSearchHit) = Unit

    fun onTmdbManualClear() = Unit
}
