package com.github.avbox.osc.api

/**
 * 跨源临时切换的待恢复记录：切换前先落盘，打开失败 / 退出详情 / 冷启残留时
 * 按快照恢复原订阅。快照含线路选择（api_url 可能是线路地址、cid 是线路来源），
 * 只存 restoreCid 恢复会丢掉已选线路，故整组键一起存。
 * liveFollowed 为 false 时切换未动直播键，恢复也不碰直播键。
 */
data class PendingSubscriptionRestore(
    val token: String,
    val targetCid: String,
    val restoreCid: String,
    val apiUrl: String,
    val apiLineSource: String,
    val apiLineList: List<String>,
    val liveFollowed: Boolean,
    val liveApiUrl: String,
    val liveApiLineSource: String,
    val liveApiLineList: List<String>,
) {
    fun encode(): ArrayList<String> {
        val raw = ArrayList<String>()
        raw.add(VERSION)
        raw.add(token)
        raw.add(targetCid)
        raw.add(restoreCid)
        raw.add(apiUrl)
        raw.add(apiLineSource)
        raw.add(liveApiUrl)
        raw.add(liveApiLineSource)
        raw.add(if (liveFollowed) "1" else "0")
        raw.add(apiLineList.size.toString())
        raw.addAll(apiLineList)
        raw.add(liveApiLineList.size.toString())
        raw.addAll(liveApiLineList)
        return raw
    }

    companion object {
        private const val VERSION = "1"
        private const val HEADER_SIZE = 10

        fun decode(raw: List<String>?): PendingSubscriptionRestore? {
            if (raw == null || raw.size < HEADER_SIZE + 1) return null
            if (raw[0] != VERSION || raw[1].isEmpty()) return null
            val apiLineCount = raw[9].toIntOrNull() ?: return null
            if (apiLineCount < 0) return null
            val liveCountIndex = HEADER_SIZE + apiLineCount
            if (liveCountIndex >= raw.size) return null
            val liveLineCount = raw[liveCountIndex].toIntOrNull() ?: return null
            if (liveLineCount < 0) return null
            if (raw.size != liveCountIndex + 1 + liveLineCount) return null
            return PendingSubscriptionRestore(
                token = raw[1],
                targetCid = raw[2],
                restoreCid = raw[3],
                apiUrl = raw[4],
                apiLineSource = raw[5],
                apiLineList = raw.subList(HEADER_SIZE, liveCountIndex).toList(),
                liveFollowed = raw[8] == "1",
                liveApiUrl = raw[6],
                liveApiLineSource = raw[7],
                liveApiLineList = raw.subList(liveCountIndex + 1, raw.size).toList(),
            )
        }
    }
}
