package com.github.avbox.osc.data.settings

import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.osc.util.VodKeys
import kotlinx.coroutines.flow.StateFlow

/**
 * Trakt 连接与同步设置（PKCE 一键连接，Client ID 内置于 TraktApi，无 Secret）。
 * token 与 PKCE 临时态只存本地 KV，不进日志。旧版用户自填的
 * trakt_client_id/trakt_client_secret 键在首次访问时清理（见 init）。
 * traktId 映射存 KV（owner=VodKeys.of(sourceKey, vodId)），不加 DB 列/迁移。
 */
data class TraktSettingsSnapshot(
    val accessToken: String = "",
    val refreshToken: String = "",
    val tokenExpiresAt: Long = 0L,
    val username: String = "",
    val syncWatchlist: Boolean = true,
    val showSchedule: Boolean = true,
    val markWatched: Boolean = false,
    val removeOnUnfollow: Boolean = true,
    val lastSyncAt: Long = 0L,
) {
    val connected: Boolean get() = accessToken.isNotEmpty()
}

object TraktSettingsStore {

    private val slot = SettingsSlot(load())

    val state: StateFlow<TraktSettingsSnapshot> = slot.state

    val current: TraktSettingsSnapshot
        get() = slot.current

    init {
        // 旧键清理：PKCE 后不再存用户自填凭据，残留 Secret 一并删掉。
        KV.delete(KVKeys.TRAKT_CLIENT_ID)
        KV.delete(KVKeys.TRAKT_CLIENT_SECRET)
    }

    // ---- PKCE 临时态（verifier/state，回调换 token 后即清） ----

    fun savePkcePending(verifier: String, state: String) {
        KV.put(KVKeys.TRAKT_PKCE_VERIFIER, verifier)
        KV.put(KVKeys.TRAKT_PKCE_STATE, state)
    }

    fun pkcePending(): Pair<String, String> =
        KV.get(KVKeys.TRAKT_PKCE_VERIFIER, "").orEmpty() to
            KV.get(KVKeys.TRAKT_PKCE_STATE, "").orEmpty()

    fun clearPkcePending() {
        KV.delete(KVKeys.TRAKT_PKCE_VERIFIER)
        KV.delete(KVKeys.TRAKT_PKCE_STATE)
    }

    fun setSyncWatchlist(value: Boolean) =
        slot.set(
            persist = { KV.put(KVKeys.TRAKT_SYNC_WATCHLIST, if (it.syncWatchlist) "1" else "0") },
            transform = { it.copy(syncWatchlist = value) },
        )

    fun setShowSchedule(value: Boolean) =
        slot.set(
            persist = { KV.put(KVKeys.TRAKT_SHOW_SCHEDULE, if (it.showSchedule) "1" else "0") },
            transform = { it.copy(showSchedule = value) },
        )

    fun setMarkWatched(value: Boolean) =
        slot.set(
            persist = { KV.put(KVKeys.TRAKT_MARK_WATCHED, if (it.markWatched) "1" else "0") },
            transform = { it.copy(markWatched = value) },
        )

    fun setRemoveOnUnfollow(value: Boolean) =
        slot.set(
            persist = { KV.put(KVKeys.TRAKT_REMOVE_ON_UNFOLLOW, if (it.removeOnUnfollow) "1" else "0") },
            transform = { it.copy(removeOnUnfollow = value) },
        )

    fun saveTokens(access: String, refresh: String, expiresInSeconds: Long) {
        val expiresAt = System.currentTimeMillis() + expiresInSeconds.coerceAtLeast(0L) * 1000L
        slot.set(
            persist = {
                KV.put(KVKeys.TRAKT_ACCESS_TOKEN, it.accessToken)
                KV.put(KVKeys.TRAKT_REFRESH_TOKEN, it.refreshToken)
                KV.put(KVKeys.TRAKT_TOKEN_EXPIRES_AT, it.tokenExpiresAt.toString())
            },
            transform = {
                it.copy(
                    accessToken = access,
                    refreshToken = refresh.ifEmpty { it.refreshToken },
                    tokenExpiresAt = expiresAt,
                )
            },
        )
    }

    fun clearTokens() {
        slot.set(
            persist = {
                KV.put(KVKeys.TRAKT_ACCESS_TOKEN, "")
                KV.put(KVKeys.TRAKT_REFRESH_TOKEN, "")
                KV.put(KVKeys.TRAKT_TOKEN_EXPIRES_AT, "0")
                KV.put(KVKeys.TRAKT_USERNAME, "")
            },
            transform = { it.copy(accessToken = "", refreshToken = "", tokenExpiresAt = 0L, username = "") },
        )
    }

    fun setUsername(value: String) =
        slot.set(
            persist = { KV.put(KVKeys.TRAKT_USERNAME, it.username) },
            transform = { it.copy(username = value) },
        )

    fun markSynced() {
        val now = System.currentTimeMillis()
        slot.set(
            persist = { KV.put(KVKeys.TRAKT_LAST_SYNC_AT, it.lastSyncAt.toString()) },
            transform = { it.copy(lastSyncAt = now) },
        )
    }

    // ---- traktId 映射与排期缓存（非设置项，KV 直存） ----

    @Synchronized
    fun traktIdOf(sourceKey: String?, vodId: String?): Long? =
        readShowIds()[VodKeys.of(sourceKey, vodId)]?.toLongOrNull()

    @Synchronized
    fun putTraktId(sourceKey: String?, vodId: String?, traktId: Long) {
        val map = readShowIds()
        map[VodKeys.of(sourceKey, vodId)] = traktId.toString()
        KV.put(KVKeys.TRAKT_SHOW_IDS, map)
    }

    @Synchronized
    fun removeTraktId(sourceKey: String?, vodId: String?) {
        val map = readShowIds()
        if (map.remove(VodKeys.of(sourceKey, vodId)) != null) KV.put(KVKeys.TRAKT_SHOW_IDS, map)
    }

    fun scheduleCache(): Pair<Long, String> =
        (KV.get(KVKeys.TRAKT_SCHEDULE_AT, "").orEmpty().toLongOrNull() ?: 0L) to
            KV.get(KVKeys.TRAKT_SCHEDULE_CACHE, "").orEmpty()

    fun putScheduleCache(json: String) {
        KV.put(KVKeys.TRAKT_SCHEDULE_CACHE, json)
        KV.put(KVKeys.TRAKT_SCHEDULE_AT, System.currentTimeMillis().toString())
    }

    private fun readShowIds(): HashMap<String, String> =
        KV.get(KVKeys.TRAKT_SHOW_IDS, HashMap<String, String>())

    private fun load(): TraktSettingsSnapshot = TraktSettingsSnapshot(
        accessToken = KV.get(KVKeys.TRAKT_ACCESS_TOKEN, "").orEmpty(),
        refreshToken = KV.get(KVKeys.TRAKT_REFRESH_TOKEN, "").orEmpty(),
        tokenExpiresAt = KV.get(KVKeys.TRAKT_TOKEN_EXPIRES_AT, "").orEmpty().toLongOrNull() ?: 0L,
        username = KV.get(KVKeys.TRAKT_USERNAME, "").orEmpty(),
        syncWatchlist = KV.get(KVKeys.TRAKT_SYNC_WATCHLIST, "1") != "0",
        showSchedule = KV.get(KVKeys.TRAKT_SHOW_SCHEDULE, "1") != "0",
        markWatched = KV.get(KVKeys.TRAKT_MARK_WATCHED, "0") == "1",
        removeOnUnfollow = KV.get(KVKeys.TRAKT_REMOVE_ON_UNFOLLOW, "1") != "0",
        lastSyncAt = KV.get(KVKeys.TRAKT_LAST_SYNC_AT, "").orEmpty().toLongOrNull() ?: 0L,
    )
}
