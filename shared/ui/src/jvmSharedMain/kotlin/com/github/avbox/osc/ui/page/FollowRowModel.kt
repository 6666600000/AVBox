package com.github.avbox.osc.ui.page

data class FollowRowModel(
    val id: Int,
    val cid: String?,
    val sourceKey: String?,
    val vodId: String?,
    val name: String?,
    val pic: String?,
    val updateDays: String,
    val updateHour: Int,
    val addedTime: Long,
)

/** Trakt 下一集排期（UI 模型，ViewModel 从 Trakt 日历映射）。 */
data class TraktScheduleUi(
    val season: Int,
    val number: Int,
    val airsAtMillis: Long,
)
