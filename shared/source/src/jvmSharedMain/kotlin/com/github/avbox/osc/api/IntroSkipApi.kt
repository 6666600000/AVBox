package com.github.avbox.osc.api

import com.github.avbox.osc.bean.IntroSkipSegments
import com.github.avbox.osc.bean.SkipSegment
import com.github.avbox.osc.bean.IntroSkipRules
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.MD5
import com.github.avbox.osc.util.net.Http
import com.github.avbox.osc.util.net.HttpException
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import kotlinx.coroutines.CancellationException

object IntroSkipApi {

    private const val THEINTRODB_URL = "https://api.theintrodb.org/v4/media"
    private const val INTROHATER_URL = "https://introhater.com/api/v1/segments/"
    private const val INTRODB_URL = "https://api.introdb.app/segments"
    private const val SKIPDB_URL = "https://api.skipdb.tv/api/segments"
    private const val SOURCE_THEINTRODB = "theintrodb"
    private const val SOURCE_INTROHATER = "introhater"
    private const val SOURCE_INTRODB = "introdb"
    private const val SOURCE_SKIPDB = "skipdb"
    // v2：新增 IntroHater/SkipDB/整季继承后旧缓存（单段 7 天）作废。
    private const val CACHE_PREFIX = "cache_intro_skip2_"
    private const val SEASON_CACHE_PREFIX = "cache_intro_skip_season_"
    private const val FOUND_TTL_MS = 7L * 24 * 60 * 60 * 1000
    private const val EMPTY_TTL_MS = 24L * 60 * 60 * 1000
    private const val SKIPDB_MIN_CONFIDENCE = 0.5
    private const val SEASON_PROBE_BUDGET = 4
    private const val HTTP_NOT_FOUND = 404
    private const val HTTP_ERROR_MIN = 400

    private val gson = Gson()

    internal var fetcher: suspend (String, Map<String, String>) -> String? = { url, params ->
        try {
            val response = Http.getRaw(url) {
                params(params)
            }
            when {
                response.code == HTTP_NOT_FOUND -> null
                response.code >= HTTP_ERROR_MIN -> throw HttpException(response.code)
                else -> String(response.body, Charsets.UTF_8)
            }
        } catch (e: HttpException) {
            if (e.code == HTTP_NOT_FOUND) null else throw e
        }
    }

    private data class CachedSegments(
        val expireAt: Long,
        val segments: IntroSkipSegments?,
    )

    internal data class SeasonProfile(
        val expireAt: Long = 0L,
        val intro: SkipSegment? = null,
        val outroTailMs: Long? = null,
        val probed: List<Int> = emptyList(),
    )

    internal data class FetchResult(
        val segments: IntroSkipSegments?,
        val introEstimateMs: Long? = null,
    )

    private sealed interface Lookup {
        data class Found(val segments: IntroSkipSegments) : Lookup
        data object Empty : Lookup
        data object Failed : Lookup
    }

    suspend fun resolve(
        name: String?,
        altName: String?,
        year: Int,
        episodeCount: Int,
        playIndex: Int,
        episodeNumbers: List<Int>,
        seasonHint: Int?,
    ): IntroSkipSegments? {
        if (name.isNullOrBlank() || episodeCount <= 0) return null
        if (playIndex < 0 || playIndex >= episodeCount) return null
        val key = cacheKey(name, year, episodeCount, playIndex, episodeNumbers, seasonHint)
        readCache(key)?.let { return it.segments }
        val lookup = try {
            lookup(name, altName, year, episodeCount, playIndex, episodeNumbers, seasonHint)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
            Lookup.Failed
        }
        return when (lookup) {
            is Lookup.Found -> {
                writeCache(key, lookup.segments, ttlFor(lookup.segments))
                lookup.segments
            }
            Lookup.Empty -> {
                writeCache(key, null, EMPTY_TTL_MS)
                null
            }
            Lookup.Failed -> null
        }
    }

    private suspend fun lookup(
        name: String,
        altName: String?,
        year: Int,
        episodeCount: Int,
        playIndex: Int,
        episodeNumbers: List<Int>,
        seasonHint: Int?,
    ): Lookup {
        val match = when (val lookup = TmdbPoster.resolveMatchLookup(name, year, altName)) {
            is TmdbPoster.MatchLookup.Found -> lookup.match
            TmdbPoster.MatchLookup.NoMatch -> return Lookup.Empty
            TmdbPoster.MatchLookup.Unavailable -> return Lookup.Failed
        }
        val hit = match.hit
        val isMovie = hit.mediaType != TmdbApi.MEDIA_TV
        var season: Int? = null
        var episode: Int? = null
        if (!isMovie) {
            val detail = match.detail ?: return Lookup.Failed
            val byNumber = TmdbApi.mapEpisodesByNumber(detail.seasons, episodeCount, seasonHint, episodeNumbers)
            val refs = byNumber ?: TmdbApi.mapEpisodes(detail.seasons, episodeCount, seasonHint)
                ?: return Lookup.Empty
            val ref = refs.getOrNull(playIndex) ?: return Lookup.Empty
            season = ref.seasonNumber
            episode = ref.episodeNumber
        }
        AppLog.i(
            "echo-intro-skip match name=$name tmdb=${hit.id} media=${hit.mediaType}" +
                " season=$season episode=$episode",
        )
        val imdbId = match.detail?.imdbId.orEmpty()
        val fetched = fetchEpisode(hit.id, imdbId, season, episode, isMovie)
        var segments = fetched.segments
        if (!isMovie && season != null && episode != null) {
            val seasonEpisodeCount = match.detail?.seasons
                ?.firstOrNull { it.seasonNumber == season }?.episodeCount ?: 0
            segments = inheritFromSeason(
                hit.id, imdbId, season, episode, seasonEpisodeCount, segments,
                fetched.introEstimateMs,
            )
        } else if (segments?.intro == null && fetched.introEstimateMs != null) {
            segments = applyIntroEstimate(segments, fetched.introEstimateMs)
        }
        if (segments == null || segments.isEmpty) return Lookup.Empty
        AppLog.i(
            "echo-intro-skip found source=${segments.source} intro=${segments.intro} outro=${segments.outro}",
        )
        return Lookup.Found(segments)
    }

    /**
     * 单集四源链，缺段才查下一源。优先级 TheIntroDB > IntroHater > IntroDB > SkipDB：
     * TheIntroDB 以 TMDB id 精确索引且毫秒精度；IntroHater 存量最大、有 verified/votes
     * 但只有秒精度；IntroDB 毫秒精度但存量小；SkipDB 最新、存量最小且带 confidence。
     */
    private suspend fun fetchEpisode(
        tmdbId: Int,
        imdbId: String,
        season: Int?,
        episode: Int?,
        isMovie: Boolean,
    ): FetchResult {
        var segments = fetchTheIntroDb(tmdbId, season, episode)
        if (isIncomplete(segments) && imdbId.isNotEmpty()) {
            segments = merge(segments, fetchIntroHater(imdbId, season, episode, isMovie))
        }
        if (isIncomplete(segments) && imdbId.isNotEmpty()) {
            segments = merge(segments, fetchIntroDb(imdbId, season, episode, isMovie))
        }
        var introEstimateMs: Long? = null
        if (isIncomplete(segments) && imdbId.isNotEmpty()) {
            val skipDb = fetchSkipDb(imdbId, season, episode, isMovie)
            segments = merge(segments, skipDb.segments)
            introEstimateMs = skipDb.introEstimateMs
        }
        return FetchResult(segments, introEstimateMs)
    }

    private fun isIncomplete(segments: IntroSkipSegments?): Boolean =
        segments == null || segments.intro == null ||
            (segments.outro == null && segments.outroTailMs == null)

    /**
     * 整季继承：任一集的真实片头段/片尾尾长存入季档案（按剧+季缓存），
     * 本集缺段时套用并标估算。档案未覆盖时探邻集与前几集补档案，
     * 每轮最多探 [SEASON_PROBE_BUDGET] 集、已探集号记入档案逐轮推进，
     * 避免国产剧无片尾时每集全季扫描打爆各源限流。
     */
    private suspend fun inheritFromSeason(
        tmdbId: Int,
        imdbId: String,
        season: Int,
        episode: Int,
        seasonEpisodeCount: Int,
        current: IntroSkipSegments?,
        introEstimateMs: Long?,
    ): IntroSkipSegments? {
        var profile = readSeasonProfile(tmdbId, season) ?: SeasonProfile()
        profile = updateSeasonProfile(profile, current, episode)
        var segments = applySeasonProfile(current, profile)
        if (isIncomplete(segments)) {
            val candidates = listOf(
                episode - 1, episode + 1, 1, 2, 3, episode - 2, episode + 2, 4, 5,
            ).filter {
                it >= 1 && it != episode && it !in profile.probed &&
                    (seasonEpisodeCount <= 0 || it <= seasonEpisodeCount)
            }.distinct()
            var probedCount = 0
            for (candidate in candidates) {
                if (!isIncomplete(segments) || probedCount >= SEASON_PROBE_BUDGET) break
                probedCount++
                val sibling = fetchEpisode(tmdbId, imdbId, season, candidate, false)
                profile = updateSeasonProfile(profile, sibling.segments, candidate)
                segments = applySeasonProfile(segments, profile)
            }
        }
        writeSeasonProfile(tmdbId, season, profile)
        if (segments?.intro == null && introEstimateMs != null) {
            segments = applyIntroEstimate(segments, introEstimateMs)
        }
        return segments
    }

    internal fun applySeasonProfile(
        current: IntroSkipSegments?,
        profile: SeasonProfile,
    ): IntroSkipSegments? {
        var intro = current?.intro
        var introEstimated = current?.introEstimated ?: false
        var outroTailMs = current?.outroTailMs
        var outroEstimated = current?.outroEstimated ?: false
        var inherited = false
        if (intro == null && profile.intro != null) {
            intro = profile.intro
            introEstimated = true
            inherited = true
        }
        if (current?.outro == null && outroTailMs == null && profile.outroTailMs != null) {
            outroTailMs = profile.outroTailMs
            outroEstimated = true
            inherited = true
        }
        if (!inherited) return current
        return IntroSkipSegments(
            intro = intro,
            outro = current?.outro,
            source = (current?.source ?: "season") + "+season",
            outroTailMs = outroTailMs,
            introEstimated = introEstimated,
            outroEstimated = outroEstimated,
        )
    }

    internal fun updateSeasonProfile(
        profile: SeasonProfile,
        segments: IntroSkipSegments?,
        episode: Int,
    ): SeasonProfile {
        var intro = profile.intro
        var outroTailMs = profile.outroTailMs
        if (segments != null) {
            // 只收真实段进档案：估算段再继承会把误差滚雪球。
            if (intro == null && !segments.introEstimated) {
                intro = IntroSkipRules.plausibleIntro(segments.intro)
            }
            val outro = IntroSkipRules.plausibleOutro(segments.outro)
            val outroStart = outro?.startMs
            val outroEnd = outro?.endMs
            if (outroTailMs == null && !segments.outroEstimated &&
                outroStart != null && outroEnd != null
            ) {
                val length = outroEnd - outroStart
                if (length in 10_000L..600_000L) outroTailMs = length
            }
        }
        return profile.copy(
            intro = intro,
            outroTailMs = outroTailMs,
            probed = (profile.probed + episode).distinct(),
        )
    }

    private fun applyIntroEstimate(
        current: IntroSkipSegments?,
        introEstimateMs: Long,
    ): IntroSkipSegments? {
        // SkipDB 整季中位数估算：只给长度，按片头从 0 起套，标估算。
        val intro = IntroSkipRules.plausibleIntro(SkipSegment(0L, introEstimateMs))
            ?: return current
        return IntroSkipSegments(
            intro = intro,
            outro = current?.outro,
            source = (current?.source ?: SOURCE_SKIPDB) + "+skipdb-estimate",
            outroTailMs = current?.outroTailMs,
            introEstimated = true,
            outroEstimated = current?.outroEstimated ?: false,
        )
    }

    internal fun ttlFor(segments: IntroSkipSegments): Long {
        // 双段真实数据缓存 7 天；单段/估算 1 天，社区补齐后尽快重试。
        val complete = segments.intro != null && !segments.introEstimated &&
            segments.outro != null && !segments.outroEstimated
        return if (complete) FOUND_TTL_MS else EMPTY_TTL_MS
    }

    internal fun merge(
        primary: IntroSkipSegments?,
        fallback: IntroSkipSegments?,
    ): IntroSkipSegments? {
        if (primary == null) return fallback
        if (fallback == null) return primary
        val introFromPrimary = primary.intro != null
        val outroFromPrimary = primary.outro != null
        val outroTailMs = if (primary.outro == null && fallback.outro == null) {
            primary.outroTailMs ?: fallback.outroTailMs
        } else {
            null
        }
        return IntroSkipSegments(
            intro = if (introFromPrimary) primary.intro else fallback.intro,
            outro = if (outroFromPrimary) primary.outro else fallback.outro,
            source = if (introFromPrimary && outroFromPrimary) {
                primary.source
            } else {
                primary.source + "+" + fallback.source
            },
            outroTailMs = outroTailMs,
            introEstimated = if (introFromPrimary) {
                primary.introEstimated
            } else {
                fallback.introEstimated
            },
            outroEstimated = when {
                outroFromPrimary -> primary.outroEstimated
                fallback.outro != null -> fallback.outroEstimated
                outroTailMs != null && outroTailMs == primary.outroTailMs ->
                    primary.outroEstimated
                else -> fallback.outroEstimated
            },
        )
    }

    private suspend fun fetchTheIntroDb(tmdbId: Int, season: Int?, episode: Int?): IntroSkipSegments? {
        val params = LinkedHashMap<String, String>()
        params["tmdb_id"] = tmdbId.toString()
        if (season != null && episode != null) {
            params["season"] = season.toString()
            params["episode"] = episode.toString()
        }
        val body = fetcher(THEINTRODB_URL, params) ?: return null
        return parseTheIntroDb(body)
    }

    private suspend fun fetchIntroDb(
        imdbId: String,
        season: Int?,
        episode: Int?,
        isMovie: Boolean,
    ): IntroSkipSegments? {
        val params = LinkedHashMap<String, String>()
        params["imdb_id"] = imdbId
        if (isMovie) {
            params["is_movie"] = "true"
        } else if (season != null && episode != null) {
            params["season"] = season.toString()
            params["episode"] = episode.toString()
        }
        val body = fetcher(INTRODB_URL, params) ?: return null
        return parseIntroDb(body)
    }

    private suspend fun fetchIntroHater(
        imdbId: String,
        season: Int?,
        episode: Int?,
        isMovie: Boolean,
    ): IntroSkipSegments? {
        val videoId = if (isMovie || season == null || episode == null) {
            imdbId
        } else {
            "$imdbId:$season:$episode"
        }
        val body = fetcher(INTROHATER_URL + videoId, emptyMap()) ?: return null
        return parseIntroHater(body, videoId)
    }

    private suspend fun fetchSkipDb(
        imdbId: String,
        season: Int?,
        episode: Int?,
        isMovie: Boolean,
    ): FetchResult {
        val params = LinkedHashMap<String, String>()
        params["imdb_id"] = imdbId
        if (!isMovie && season != null && episode != null) {
            params["season"] = season.toString()
            params["episode"] = episode.toString()
        }
        // 本集时长在 resolve 时未知，不传 duration 做偏移匹配（match=agnostic）。
        val body = fetcher(SKIPDB_URL, params) ?: return FetchResult(null)
        return parseSkipDb(body)
    }

    internal fun parseTheIntroDb(json: String): IntroSkipSegments? {
        val root = parseJsonObject(json) ?: return null
        val segments = IntroSkipSegments(
            intro = firstSegment(root, "intro", isIntro = true),
            outro = firstSegment(root, "credits", isIntro = false),
            source = SOURCE_THEINTRODB,
        )
        return if (segments.isEmpty) null else segments
    }

    internal fun parseIntroDb(json: String): IntroSkipSegments? {
        val root = parseJsonObject(json) ?: return null
        val segments = IntroSkipSegments(
            intro = segmentObject(root, "intro", isIntro = true),
            outro = segmentObject(root, "outro", isIntro = false),
            source = SOURCE_INTRODB,
        )
        return if (segments.isEmpty) null else segments
    }

    internal fun parseIntroHater(json: String, videoId: String): IntroSkipSegments? {
        val array = try {
            val parsed = JsonParser.parseString(json)
            if (parsed.isJsonArray) parsed.asJsonArray else return null
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
            return null
        }
        // 实查：电影只传 imdbId 时接口按前缀返回整季条目，必须按 videoId 精确过滤。
        val entries = array.filter { it.isJsonObject }
            .map { it.asJsonObject }
            .filter { obj ->
                val entryVideoId = obj.get("videoId")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                    ?.asString
                entryVideoId == null || entryVideoId == videoId
            }
        val segments = IntroSkipSegments(
            intro = bestIntroHaterSegment(entries, setOf("intro"), isIntro = true),
            outro = bestIntroHaterSegment(
                entries, setOf("outro", "credits", "ending"), isIntro = false,
            ),
            source = SOURCE_INTROHATER,
        )
        return if (segments.isEmpty) null else segments
    }

    private fun bestIntroHaterSegment(
        entries: List<JsonObject>,
        labels: Set<String>,
        isIntro: Boolean,
    ): SkipSegment? {
        // 同集可有多条候选（如权游 S1E1 三条 Intro）：先过护栏，再 verified 优先、票数高者胜。
        return entries
            .filter { obj ->
                val label = obj.get("label")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
                    ?.asString?.lowercase()
                label in labels
            }
            .mapNotNull { obj ->
                val segment = segmentFields(
                    JsonObject().apply {
                        addProperty("start_ms", secondsFieldToMs(obj, "start"))
                        addProperty("end_ms", secondsFieldToMs(obj, "end"))
                    },
                    isIntro,
                ) ?: return@mapNotNull null
                val verified = obj.get("verified")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }
                    ?.asBoolean ?: false
                val votes = obj.get("votes")
                    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
                    ?.asInt ?: 0
                Triple(segment, verified, votes)
            }
            .sortedWith(
                compareByDescending<Triple<SkipSegment, Boolean, Int>> { it.second }
                    .thenByDescending { it.third },
            )
            .firstOrNull()?.first
    }

    private fun secondsFieldToMs(obj: JsonObject, key: String): Long? {
        val element = obj.get(key) ?: return null
        if (!element.isJsonPrimitive || !element.asJsonPrimitive.isNumber) return null
        return (element.asDouble * 1000).toLong()
    }

    internal fun parseSkipDb(json: String): FetchResult {
        val root = parseJsonObject(json) ?: return FetchResult(null)
        val segmentsObj = root.get("segments")
            ?.takeIf { it.isJsonObject }?.asJsonObject
        val segments = if (segmentsObj == null) {
            null
        } else {
            val parsed = IntroSkipSegments(
                intro = skipDbSegment(segmentsObj, "intro", isIntro = true),
                outro = skipDbSegment(segmentsObj, "outro", isIntro = false),
                source = SOURCE_SKIPDB,
            )
            if (parsed.isEmpty) null else parsed
        }
        val estimate = longOrNull(root, "intro_length_estimate_ms")
            ?.takeIf { it > 0 }
        return FetchResult(segments, estimate)
    }

    private fun skipDbSegment(
        segmentsObj: JsonObject,
        key: String,
        isIntro: Boolean,
    ): SkipSegment? {
        val obj = segmentsObj.get(key)?.takeIf { it.isJsonObject }?.asJsonObject
            ?: return null
        val confidence = obj.get("confidence")
            ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isNumber }
            ?.asDouble
        if (confidence != null && confidence < SKIPDB_MIN_CONFIDENCE) return null
        return segmentFields(obj, isIntro)
    }

    private fun firstSegment(root: JsonObject, key: String, isIntro: Boolean): SkipSegment? {
        val array = root.get(key)?.takeIf { it.isJsonArray }?.asJsonArray ?: return null
        for (element in array) {
            if (!element.isJsonObject) continue
            val segment = segmentFields(element.asJsonObject, isIntro)
            if (segment != null) return segment
        }
        return null
    }

    private fun segmentObject(root: JsonObject, key: String, isIntro: Boolean): SkipSegment? {
        val obj = root.get(key)?.takeIf { it.isJsonObject }?.asJsonObject ?: return null
        return segmentFields(obj, isIntro)
    }

    private fun segmentFields(obj: JsonObject, isIntro: Boolean): SkipSegment? {
        val start = longOrNull(obj, "start_ms") ?: secondsToMs(obj, "start_sec")
        val end = longOrNull(obj, "end_ms") ?: secondsToMs(obj, "end_sec")
        if (start == null && end == null) return null
        if (start != null && start < 0) return null
        if (end != null && end <= 0) return null
        if (start != null && end != null && end <= start) return null
        // 护栏（自查 Top10 #7）：解析期先丢绝对异常段（超长/倒置），
        // 免得占位挡住 fallback/邻集借用、还被缓存 7 天；相对本集时长的
        // 超界与尾长上限在 publish/skipManually 再判。
        val segment = SkipSegment(start, end)
        return if (isIntro) {
            IntroSkipRules.plausibleIntro(segment)
        } else {
            IntroSkipRules.plausibleOutro(segment)
        }
    }

    private fun longOrNull(obj: JsonObject, key: String): Long? {
        val element = obj.get(key) ?: return null
        if (!element.isJsonPrimitive || !element.asJsonPrimitive.isNumber) return null
        return element.asLong
    }

    private fun secondsToMs(obj: JsonObject, key: String): Long? {
        val element = obj.get(key) ?: return null
        if (!element.isJsonPrimitive || !element.asJsonPrimitive.isNumber) return null
        return (element.asDouble * 1000).toLong()
    }

    private fun parseJsonObject(json: String): JsonObject? {
        return try {
            val parsed = JsonParser.parseString(json)
            if (parsed.isJsonObject) parsed.asJsonObject else null
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
            null
        }
    }

    private fun seasonCacheKey(tmdbId: Int, season: Int): String =
        SEASON_CACHE_PREFIX + MD5.encode("$tmdbId|$season")

    private fun readSeasonProfile(tmdbId: Int, season: Int): SeasonProfile? {
        return try {
            val raw: String? = KV.get(seasonCacheKey(tmdbId, season))
            if (raw.isNullOrEmpty()) return null
            val profile = gson.fromJson(raw, SeasonProfile::class.java) ?: return null
            if (profile.expireAt <= System.currentTimeMillis()) null else profile
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
            null
        }
    }

    private fun writeSeasonProfile(tmdbId: Int, season: Int, profile: SeasonProfile) {
        try {
            val complete = profile.intro != null && profile.outroTailMs != null
            val ttl = if (complete) FOUND_TTL_MS else EMPTY_TTL_MS
            val stored = profile.copy(expireAt = System.currentTimeMillis() + ttl)
            KV.put(seasonCacheKey(tmdbId, season), gson.toJson(stored))
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
        }
    }

    private fun cacheKey(
        name: String,
        year: Int,
        episodeCount: Int,
        playIndex: Int,
        episodeNumbers: List<Int>,
        seasonHint: Int?,
    ): String {
        val normalized = TmdbApi.normalizeForMatch(name)
        val raw = normalized + "|" + year + "|" + episodeCount + "|" + playIndex +
            "|" + episodeNumbers.joinToString(",") + "|" + (seasonHint ?: 0)
        return CACHE_PREFIX + MD5.encode(raw)
    }

    private fun readCache(key: String): CachedSegments? {
        return try {
            val raw: String? = KV.get(key)
            if (raw.isNullOrEmpty()) return null
            val cached = gson.fromJson(raw, CachedSegments::class.java) ?: return null
            if (cached.expireAt <= System.currentTimeMillis()) null else cached
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
            null
        }
    }

    private fun writeCache(key: String, segments: IntroSkipSegments?, ttlMs: Long) {
        try {
            val cached = CachedSegments(System.currentTimeMillis() + ttlMs, segments)
            KV.put(key, gson.toJson(cached))
        } catch (e: Exception) {
            AppLog.e("IntroSkipApi", e)
        }
    }
}
