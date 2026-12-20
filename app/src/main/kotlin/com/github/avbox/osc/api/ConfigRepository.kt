package com.github.avbox.osc.api

import com.github.avbox.osc.util.ApiLineSignal
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.osc.util.KV
import java.util.UUID

object ConfigRepository {

    fun vodUrl(): String = KV.get(KVKeys.API_URL, "")

    fun liveUrl(): String = KV.get(KVKeys.LIVE_API_URL, "")

    fun switchVodSource(url: String): Boolean {
        val followLive = ApiConfig.isLiveFollowVod()
        val oldApi = vodUrl()
        val oldFollowTarget = liveUrl().ifEmpty { oldApi }
        HistoryHelper.setApiHistory(url)
        KV.put(KVKeys.API_URL, url)
        if (followLive) {
            KV.put(KVKeys.LIVE_API_URL, "")
            if (url != oldFollowTarget) HistoryHelper.clearLiveApiLineList()
        }
        if (!HistoryHelper.isApiLineHistory(url)) HistoryHelper.clearApiLineList()
        return oldApi == url
    }

    fun switchLiveSource(url: String) {
        KV.put(KVKeys.LIVE_API_URL, url)
        if (url.isEmpty()) {
            HistoryHelper.clearLiveApiLineList()
        } else {
            HistoryHelper.setLiveApiHistory(url)
            if (!HistoryHelper.isLiveApiLineHistory(url)) HistoryHelper.clearLiveApiLineList()
        }
        ApiConfig.get().clearLiveHosts()
        ApiConfig.get().invalidateLiveConfig()
    }

    fun pendingRestore(): PendingSubscriptionRestore? =
        PendingSubscriptionRestore.decode(KV.get(KVKeys.PENDING_SUBSCRIPTION_RESTORE, ArrayList<String>()))

    /**
     * 跨源临时切换前落盘待恢复快照，必须在 switchVodSource 之前调用。
     * 已有待恢复记录时（嵌套临时切换）沿用最初的快照与 restoreCid，
     * 只换 token/target，避免原订阅被中间目标覆盖丢失。
     * 写盘失败返回 null，调用方应放弃切换（切了也恢复不了）。
     */
    fun beginPendingRestore(targetCid: String, restoreCid: String): PendingSubscriptionRestore? {
        val existing = pendingRestore()
        val pending = if (existing != null) {
            existing.copy(token = UUID.randomUUID().toString(), targetCid = targetCid)
        } else {
            PendingSubscriptionRestore(
                token = UUID.randomUUID().toString(),
                targetCid = targetCid,
                restoreCid = restoreCid,
                apiUrl = vodUrl(),
                apiLineSource = KV.get(KVKeys.API_LINE_SOURCE, ""),
                apiLineList = KV.get(KVKeys.API_LINE_LIST, ArrayList<String>()).toList(),
                liveFollowed = ApiConfig.isLiveFollowVod(),
                liveApiUrl = liveUrl(),
                liveApiLineSource = KV.get(KVKeys.LIVE_API_LINE_SOURCE, ""),
                liveApiLineList = KV.get(KVKeys.LIVE_API_LINE_LIST, ArrayList<String>()).toList(),
            )
        }
        if (!KV.put(KVKeys.PENDING_SUBSCRIPTION_RESTORE, pending.encode())) return null
        return pending
    }

    /** 手动（永久）切换时作废待恢复记录；token 非空时只清匹配的那条。 */
    fun clearPendingRestore(token: String? = null) {
        if (token != null && pendingRestore()?.token != token) return
        KV.delete(KVKeys.PENDING_SUBSCRIPTION_RESTORE)
    }

    /**
     * 按快照恢复原订阅键并清待恢复记录。token 非空且不匹配时不恢复
     * （已被手动切换作废或被更新的临时切换取代）。先写快照键、最后清记录，
     * 中途进程被杀时冷启还能按残留记录再恢复一次。
     */
    fun restorePendingSnapshot(token: String? = null): PendingSubscriptionRestore? {
        val pending = pendingRestore() ?: return null
        if (token != null && pending.token != token) return null
        KV.put(KVKeys.API_URL, pending.apiUrl)
        KV.put(KVKeys.API_LINE_SOURCE, pending.apiLineSource)
        KV.put(KVKeys.API_LINE_LIST, ArrayList(pending.apiLineList))
        if (pending.liveFollowed) {
            KV.put(KVKeys.LIVE_API_URL, pending.liveApiUrl)
            KV.put(KVKeys.LIVE_API_LINE_SOURCE, pending.liveApiLineSource)
            KV.put(KVKeys.LIVE_API_LINE_LIST, ArrayList(pending.liveApiLineList))
        }
        ApiLineSignal.notifyChanged()
        KV.delete(KVKeys.PENDING_SUBSCRIPTION_RESTORE)
        return pending
    }
}
