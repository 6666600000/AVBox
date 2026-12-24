package com.github.avbox.osc.ui.page

// 记录页 B 深化后历史行改两列大卡（RecordsCards），旧横卡
// HistoryRow 已移除；本文件保留集数解析工具（追更卡共用）。

// i18n: keep —— 匹配源数据(片名/备注)里的"第N集/期",不能翻
private val EpisodeTotalRegex = Regex("(\\d+)\\s*[集期]")

fun parseEpisodeTotal(note: String?): Int? {
    val total = note?.let { EpisodeTotalRegex.find(it)?.groupValues?.get(1)?.toIntOrNull() } ?: return null
    return total.takeIf { it in 2..1000 }
}
