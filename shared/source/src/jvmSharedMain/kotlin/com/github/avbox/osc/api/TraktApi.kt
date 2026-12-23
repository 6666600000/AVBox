package com.github.avbox.osc.api

import com.github.avbox.osc.net.HttpClients
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.data.settings.TraktSettingsStore
import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Trakt 接入（追更在线排期 + Watchlist 同步），设备码连接。
 *
 * 端点出处（developer.trakt.tv/docs/authentication-oauth，2026-12-23 核实）：
 * - OAuth 走 https://auth.trakt.tv：POST /oauth/device/code 取设备码，
 *   POST /oauth/device/token 按 interval 轮询，POST /oauth/token 刷新
 *   （refresh_token 单次使用），POST /oauth/revoke 撤销；access_token 有效期 7 天。
 * - device/token、refresh、revoke 带内置 client_id；新开发者门户不发
 *   Client Secret（PKCE 型 app），client_secret 仅在非空时发送（兼容旧 app）。
 * - 其余 API 走 https://api.trakt.tv，必填头 trakt-api-version: 2、
 *   trakt-api-key: Client ID，用户端点加 Authorization: Bearer access_token。
 *
 * CLIENT_ID 为注册 OneBox API app 后内置；CLIENT_SECRET 新门户不发放、保持空。
 * CLIENT_ID 为空时 UI 明示尚未配置、连接禁用，不编造或借用他人凭据。
 * token 只存本地 KV，不进日志。traktId 存 KV 映射，不加 DB 列/迁移。
 */
/** Trakt 下一集排期（个人日历一条，first_aired 已转本地毫秒）。 */
data class TraktNextEpisode(
    val traktId: Long,
    val season: Int,
    val number: Int,
    val airsAtMillis: Long,
)

object TraktApi {

    private const val AUTH_BASE = "https://auth.trakt.tv"
    private const val API_BASE = "https://api.trakt.tv"
    private const val JSON_MEDIA = "application/json"
    private const val SCHEDULE_DAYS = 33
    private const val SCHEDULE_CACHE_MS = 6L * 60L * 60L * 1000L
    private const val TOKEN_REFRESH_AHEAD_MS = 24L * 60L * 60L * 1000L

    // OneBox API app（Trakt Developer 门户注册）；新门户不发 Secret，保持空。
    const val CLIENT_ID = "u4ZFIL23hY1f4UexlIMFFkudkM-jdEJBhv4sBGeRK8g"
    const val CLIENT_SECRET = ""

    val configured: Boolean get() = CLIENT_ID.isNotEmpty()

    /** Secret 为空（新门户 PKCE 型 app）时不发送该字段，非空才发兼容旧 app。 */
    private fun JsonObject.addClientSecretIfPresent() {
        if (CLIENT_SECRET.isNotEmpty()) addProperty("client_secret", CLIENT_SECRET)
    }

    data class DeviceCode(
        val deviceCode: String,
        val userCode: String,
        val verificationUrl: String,
        val expiresInSeconds: Long,
        val intervalSeconds: Long,
    )

    sealed interface PollResult {
        data object Pending : PollResult
        data object Connected : PollResult
        data object Expired : PollResult
        data object Denied : PollResult
        data class Failed(val code: Int) : PollResult
    }

    private data class RawResponse(val code: Int, val body: String)

    // ---- 设备码授权 ----

    suspend fun requestDeviceCode(): DeviceCode? {
        if (!configured) return null
        val body = JsonObject().apply { addProperty("client_id", CLIENT_ID) }
        val resp = post("$AUTH_BASE/oauth/device/code", body, authorized = false) ?: return null
        if (resp.code !in 200..299) return null
        val json = parseObject(resp.body) ?: return null
        val deviceCode = json.str("device_code")
        val userCode = json.str("user_code")
        if (deviceCode.isEmpty() || userCode.isEmpty()) return null
        return DeviceCode(
            deviceCode = deviceCode,
            userCode = userCode,
            verificationUrl = json.str("verification_url").ifEmpty { "https://auth.trakt.tv/activate" },
            expiresInSeconds = json.long("expires_in").takeIf { it > 0 } ?: 600L,
            intervalSeconds = json.long("interval").takeIf { it > 0 } ?: 5L,
        )
    }

    /** 单次轮询；调用方按 interval 节奏循环，过期/拒绝即停。 */
    suspend fun pollDeviceToken(deviceCode: String): PollResult {
        if (!configured) return PollResult.Failed(-1)
        val body = JsonObject().apply {
            addProperty("code", deviceCode)
            addProperty("client_id", CLIENT_ID)
            addClientSecretIfPresent()
        }
        val resp = post("$AUTH_BASE/oauth/device/token", body, authorized = false)
            ?: return PollResult.Failed(-1)
        return when (resp.code) {
            in 200..299 -> {
                val json = parseObject(resp.body)
                val access = json?.str("access_token").orEmpty()
                if (access.isEmpty()) {
                    PollResult.Failed(resp.code)
                } else {
                    TraktSettingsStore.saveTokens(
                        access = access,
                        refresh = json?.str("refresh_token").orEmpty(),
                        expiresInSeconds = json?.long("expires_in") ?: 0L,
                    )
                    fetchUsername()
                    PollResult.Connected
                }
            }
            400 -> {
                val error = parseObject(resp.body)?.str("error").orEmpty()
                if (error == "authorization_pending" || error.isEmpty()) {
                    PollResult.Pending
                } else {
                    PollResult.Failed(resp.code)
                }
            }
            410 -> PollResult.Expired
            418 -> PollResult.Denied
            429 -> PollResult.Pending
            else -> PollResult.Failed(resp.code)
        }
    }

    suspend fun disconnect() {
        val token = TraktSettingsStore.current.accessToken
        TraktSettingsStore.clearTokens()
        if (token.isEmpty()) return
        val body = JsonObject().apply {
            addProperty("token", token)
            addProperty("client_id", CLIENT_ID)
            addClientSecretIfPresent()
        }
        runCatching { post("$AUTH_BASE/oauth/revoke", body, authorized = false) }
    }

    /** token 临近过期或已过期时刷新；刷新失败标记断开（清 token）。 */
    suspend fun ensureFreshToken(): Boolean {
        if (!TraktSettingsStore.current.connected) return false
        val expiresAt = TraktSettingsStore.current.tokenExpiresAt
        if (expiresAt > System.currentTimeMillis() + TOKEN_REFRESH_AHEAD_MS) return true
        val refresh = TraktSettingsStore.current.refreshToken
        if (refresh.isEmpty()) {
            if (expiresAt in 1..System.currentTimeMillis()) TraktSettingsStore.clearTokens()
            return TraktSettingsStore.current.connected
        }
        val body = JsonObject().apply {
            addProperty("refresh_token", refresh)
            addProperty("client_id", CLIENT_ID)
            addClientSecretIfPresent()
            addProperty("grant_type", "refresh_token")
        }
        val resp = post("$AUTH_BASE/oauth/token", body, authorized = false)
        val json = resp?.takeIf { it.code in 200..299 }?.let { parseObject(it.body) }
        val access = json?.str("access_token").orEmpty()
        if (access.isEmpty()) {
            // 网络失败不误判断开：仅服务端明确拒绝（400 invalid_grant）才清 token。
            if (resp != null && resp.code == 400) TraktSettingsStore.clearTokens()
            return TraktSettingsStore.current.connected &&
                TraktSettingsStore.current.tokenExpiresAt > System.currentTimeMillis()
        }
        TraktSettingsStore.saveTokens(access, json?.str("refresh_token").orEmpty(), json?.long("expires_in") ?: 0L)
        return true
    }

    suspend fun fetchUsername(): String {
        val resp = get("$API_BASE/users/settings") ?: return TraktSettingsStore.current.username
        if (resp.code !in 200..299) return TraktSettingsStore.current.username
        val name = parseObject(resp.body)
            ?.getAsJsonObject("user")?.str("username").orEmpty()
        if (name.isNotEmpty()) TraktSettingsStore.setUsername(name)
        return TraktSettingsStore.current.username
    }

    // ---- 搜索匹配 / Watchlist / 看完标记 ----

    /**
     * 按标题+年份搜索匹配 Trakt show。标题全等优先（忽略大小写/空白），
     * 年份已知时要求年份一致或差 1 年；匹配不到返回 null，如实无排期不误配。
     */
    suspend fun searchShow(title: String, year: Int): Long? {
        val query = title.trim()
        if (query.isEmpty() || !ensureFreshToken()) return null
        val encoded = URLEncoder.encode(query, "UTF-8")
        val resp = get("$API_BASE/search/show?query=$encoded&limit=10") ?: return null
        if (resp.code !in 200..299) return null
        val array = parseArray(resp.body) ?: return null
        var fallback: Long? = null
        for (element in array) {
            val show = element.asJsonObjectOrNull()?.getAsJsonObject("show") ?: continue
            val traktId = show.getAsJsonObject("ids")?.long("trakt") ?: 0L
            if (traktId <= 0L) continue
            val showYear = show.long("year").toInt()
            val yearOk = year <= 0 || showYear <= 0 || kotlin.math.abs(showYear - year) <= 1
            if (!yearOk) continue
            if (normalizeTitle(show.str("title")) == normalizeTitle(query)) return traktId
            if (fallback == null) fallback = traktId
        }
        // 非全等只在年份精确命中时才采信，避免同名/近名误配。
        return if (year > 0) fallback else null
    }

    suspend fun addToWatchlist(traktId: Long): Boolean = postShows("/sync/watchlist", traktId)

    suspend fun removeFromWatchlist(traktId: Long): Boolean = postShows("/sync/watchlist/remove", traktId)

    /** 看完标记：把整剧加入观看历史（开关默认关，用户开启才调用）。 */
    suspend fun markShowWatched(traktId: Long): Boolean = postShows("/sync/history", traktId)

    private suspend fun postShows(path: String, traktId: Long): Boolean {
        if (traktId <= 0L || !ensureFreshToken()) return false
        val ids = JsonObject().apply { addProperty("trakt", traktId) }
        val show = JsonObject().apply { add("ids", ids) }
        val shows = JsonArray().apply { add(show) }
        val body = JsonObject().apply { add("shows", shows) }
        val resp = post("$API_BASE$path", body, authorized = true) ?: return false
        return resp.code in 200..299
    }

    // ---- 个人日历排期 ----

    /**
     * 拉个人日历（未来 33 天），按 traktId 取最近一集。
     * 缓存 6 小时节流；force=true 绕过缓存（设置页立即同步）。失败静默返回缓存/空。
     */
    suspend fun nextEpisodes(force: Boolean = false): Map<Long, TraktNextEpisode> {
        if (!TraktSettingsStore.current.connected || !TraktSettingsStore.current.showSchedule) return emptyMap()
        val (cachedAt, cachedJson) = TraktSettingsStore.scheduleCache()
        val fresh = System.currentTimeMillis() - cachedAt < SCHEDULE_CACHE_MS
        if (!force && fresh && cachedJson.isNotEmpty()) return parseCalendar(cachedJson)
        if (!ensureFreshToken()) {
            return if (cachedJson.isNotEmpty()) parseCalendar(cachedJson) else emptyMap()
        }
        val start = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }.format(Calendar.getInstance(TimeZone.getTimeZone("UTC")).time)
        val resp = get("$API_BASE/calendars/my/shows/$start/$SCHEDULE_DAYS")
        if (resp == null || resp.code !in 200..299) {
            return if (cachedJson.isNotEmpty()) parseCalendar(cachedJson) else emptyMap()
        }
        TraktSettingsStore.putScheduleCache(resp.body)
        TraktSettingsStore.markSynced()
        return parseCalendar(resp.body)
    }

    private fun parseCalendar(json: String): Map<Long, TraktNextEpisode> {
        val array = parseArray(json) ?: return emptyMap()
        val now = System.currentTimeMillis()
        val result = HashMap<Long, TraktNextEpisode>()
        for (element in array) {
            val item = element.asJsonObjectOrNull() ?: continue
            val traktId = item.getAsJsonObject("show")?.getAsJsonObject("ids")?.long("trakt") ?: 0L
            if (traktId <= 0L) continue
            val episode = item.getAsJsonObject("episode") ?: continue
            val airsAt = parseUtc(item.str("first_aired").ifEmpty { episode.str("first_aired") })
            if (airsAt <= 0L) continue
            val candidate = TraktNextEpisode(
                traktId = traktId,
                season = episode.long("season").toInt(),
                number = episode.long("number").toInt(),
                airsAtMillis = airsAt,
            )
            val existing = result[traktId]
            // 优先未来最近一集；全在过去时保留最近播出的一集。
            val better = when {
                existing == null -> true
                candidate.airsAtMillis >= now && existing.airsAtMillis < now -> true
                candidate.airsAtMillis >= now && existing.airsAtMillis >= now ->
                    candidate.airsAtMillis < existing.airsAtMillis
                candidate.airsAtMillis < now && existing.airsAtMillis < now ->
                    candidate.airsAtMillis > existing.airsAtMillis
                else -> false
            }
            if (better) result[traktId] = candidate
        }
        return result
    }

    // ---- 追更高层动作（详情保存/取消/看完调用，内部自带开关与连接判断） ----

    /** 追更保存后：匹配并加入 Watchlist，存 traktId。失败静默，不影响本地追更。 */
    suspend fun onFollowSaved(sourceKey: String?, vodId: String?, title: String?, year: Int) {
        if (!TraktSettingsStore.current.connected || !TraktSettingsStore.current.syncWatchlist) return
        runCatching {
            val existing = TraktSettingsStore.traktIdOf(sourceKey, vodId)
            val traktId = existing ?: searchShow(title.orEmpty(), year) ?: return
            if (existing == null) TraktSettingsStore.putTraktId(sourceKey, vodId, traktId)
            addToWatchlist(traktId)
            TraktSettingsStore.markSynced()
        }.onFailure { AppLog.e("TraktApi", "follow sync failed: " + it.javaClass.simpleName, it) }
    }

    /** 存量回填入参：一条本地追更（年份/英文名来自观看历史快照，无则 0/空）。 */
    data class FollowRef(
        val sourceKey: String?,
        val vodId: String?,
        val title: String,
        val altTitle: String = "",
        val year: Int = 0,
    )

    data class BackfillResult(val matched: Int, val unmatched: Int)

    /**
     * 存量全量回填（连接成功/立即同步调用）：遍历全部本地追更，
     * 已有 traktId 的补推 Watchlist；没有的按标题+年份匹配（中文名不中
     * 再试英文名），存 traktId 并加入 Watchlist（受 Watchlist 同步开关）。
     * 匹配不到如实计数、保留本地手填，不误配。顺序执行避免触发限流。
     */
    suspend fun backfillFollows(follows: List<FollowRef>): BackfillResult {
        if (!TraktSettingsStore.current.connected) return BackfillResult(0, follows.size)
        var matched = 0
        var unmatched = 0
        for (follow in follows) {
            val traktId = TraktSettingsStore.traktIdOf(follow.sourceKey, follow.vodId)
                ?: searchShow(follow.title, follow.year)
                ?: follow.altTitle.takeIf { it.isNotBlank() }?.let { searchShow(it, follow.year) }
            if (traktId == null) {
                unmatched++
                continue
            }
            TraktSettingsStore.putTraktId(follow.sourceKey, follow.vodId, traktId)
            if (TraktSettingsStore.current.syncWatchlist) addToWatchlist(traktId)
            matched++
        }
        TraktSettingsStore.markSynced()
        return BackfillResult(matched, unmatched)
    }

    /** 取消追更后：同步移除 Watchlist（可关），并清本地 traktId 映射。 */
    suspend fun onFollowRemoved(sourceKey: String?, vodId: String?) {
        val traktId = TraktSettingsStore.traktIdOf(sourceKey, vodId)
        TraktSettingsStore.removeTraktId(sourceKey, vodId)
        if (traktId == null || !TraktSettingsStore.current.connected) return
        if (!TraktSettingsStore.current.syncWatchlist || !TraktSettingsStore.current.removeOnUnfollow) return
        runCatching {
            removeFromWatchlist(traktId)
            TraktSettingsStore.markSynced()
        }.onFailure { AppLog.e("TraktApi", "unfollow sync failed: " + it.javaClass.simpleName, it) }
    }

    /** 追更页标记已看后：开关开启才同步到 Trakt 观看历史。 */
    suspend fun onFollowWatched(sourceKey: String?, vodId: String?) {
        if (!TraktSettingsStore.current.connected || !TraktSettingsStore.current.markWatched) return
        val traktId = TraktSettingsStore.traktIdOf(sourceKey, vodId) ?: return
        runCatching {
            markShowWatched(traktId)
            TraktSettingsStore.markSynced()
        }.onFailure { AppLog.e("TraktApi", "watched sync failed: " + it.javaClass.simpleName, it) }
    }

    // ---- HTTP 基础 ----

    private suspend fun get(url: String): RawResponse? = execute(url, null, authorized = true)

    private suspend fun post(url: String, body: JsonObject, authorized: Boolean): RawResponse? =
        execute(url, body.toString(), authorized)

    private suspend fun execute(url: String, jsonBody: String?, authorized: Boolean): RawResponse? =
        withContext(Dispatchers.IO) {
            val client = HttpClients.defaultClient ?: return@withContext null
            val builder = Request.Builder().url(url)
                .header("Content-Type", JSON_MEDIA)
                .header("trakt-api-version", "2")
                .header("trakt-api-key", CLIENT_ID)
            if (authorized && TraktSettingsStore.current.accessToken.isNotEmpty()) {
                builder.header("Authorization", "Bearer " + TraktSettingsStore.current.accessToken)
            }
            if (jsonBody != null) {
                builder.post(jsonBody.toRequestBody(JSON_MEDIA.toMediaType()))
            }
            runCatching {
                client.newCall(builder.build()).execute().use { response ->
                    RawResponse(response.code, response.body?.string().orEmpty())
                }
            }.getOrNull()
        }

    private fun parseObject(json: String): JsonObject? =
        runCatching { JsonParser.parseString(json).asJsonObject }.getOrNull()

    private fun parseArray(json: String): JsonArray? =
        runCatching { JsonParser.parseString(json).asJsonArray }.getOrNull()

    private fun com.google.gson.JsonElement.asJsonObjectOrNull(): JsonObject? =
        if (isJsonObject) asJsonObject else null

    private fun JsonObject.str(key: String): String =
        runCatching { get(key)?.takeIf { !it.isJsonNull }?.asString }.getOrNull().orEmpty()

    private fun JsonObject.long(key: String): Long =
        runCatching { get(key)?.takeIf { !it.isJsonNull }?.asLong }.getOrNull() ?: 0L

    private fun normalizeTitle(title: String): String =
        title.lowercase(Locale.ROOT).replace(Regex("\\s+"), "")

    private fun parseUtc(value: String): Long {
        if (value.isEmpty()) return 0L
        val patterns = listOf("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", "yyyy-MM-dd'T'HH:mm:ss'Z'")
        for (pattern in patterns) {
            val parsed = runCatching {
                SimpleDateFormat(pattern, Locale.US).apply {
                    timeZone = TimeZone.getTimeZone("UTC")
                }.parse(value)?.time
            }.getOrNull()
            if (parsed != null) return parsed
        }
        return 0L
    }
}

/** 设备码轮询循环：按 interval 轮询至连接/过期/拒绝/超时，返回终态。 */
suspend fun TraktApi.awaitDeviceAuthorization(code: TraktApi.DeviceCode): TraktApi.PollResult {
    val deadline = System.currentTimeMillis() + code.expiresInSeconds * 1000L
    while (System.currentTimeMillis() < deadline) {
        delay(code.intervalSeconds.coerceAtLeast(1L) * 1000L)
        when (val result = pollDeviceToken(code.deviceCode)) {
            is TraktApi.PollResult.Pending -> Unit
            else -> return result
        }
    }
    return TraktApi.PollResult.Expired
}
