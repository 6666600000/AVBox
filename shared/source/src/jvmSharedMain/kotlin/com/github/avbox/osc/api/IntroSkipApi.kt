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
    private const val INTRODB_URL = "https://api.introdb.app/segments"
    private const val SOURCE_THEINTRODB = "theintrodb"
    private const val SOURCE_INTRODB = "introdb"
    private const val CACHE_PREFIX = "cache_intro_skip_"
    private const val FOUND_TTL_MS = 7L * 24 * 60 * 60 * 1000
    private const val EMPTY_TTL_MS = 24L * 60 * 60 * 1000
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
                writeCache(key, lookup.segments, FOUND_TTL_MS)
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
        var segments = fetchTheIntroDb(hit.id, season, episode)
        val imdbId = match.detail?.imdbId.orEmpty()
        if ((segments == null || segments.intro == null || segments.outro == null) && imdbId.isNotEmpty()) {
            val fallback = fetchIntroDb(imdbId, season, episode, isMovie)
            segments = merge(segments, fallback)
        }
        if (!isMovie && season != null && episode != null &&
            (segments == null || segments.intro == null || segments.outro == null)
        ) {
            segments = borrowFromSiblings(hit.id, imdbId, season, episode, segments)
        }
        if (segments == null || segments.isEmpty) return Lookup.Empty
        AppLog.i(
            "echo-intro-skip found source=${segments.source} intro=${segments.intro} outro=${segments.outro}",
        )
        return Lookup.Found(segments)
    }

    private suspend fun borrowFromSiblings(
        tmdbId: Int,
        imdbId: String,
        season: Int,
        episode: Int,
        current: IntroSkipSegments?,
    ): IntroSkipSegments? {
        var intro = current?.intro
        var outroTailMs: Long? = null
        val candidates = listOf(episode - 1, episode + 1, 1, episode - 2, episode + 2)
            .filter { it >= 1 && it != episode }
            .distinct()
        for (candidate in candidates) {
            if (intro != null && outroTailMs != null) break
            var sibling = fetchTheIntroDb(tmdbId, season, candidate)
            if ((sibling == null || sibling.intro == null || sibling.outro == null) && imdbId.isNotEmpty()) {
                sibling = merge(sibling, fetchIntroDb(imdbId, season, candidate, false))
            }
            // 借用只收合理段：异常片头不占位，继续看下一个邻居；
            // 尾长的相对上限（≤本集时长 25% 且起点 ≥60%）在 publish 时按本集时长判。
            if (intro == null) intro = IntroSkipRules.plausibleIntro(sibling?.intro)
            val siblingOutro = IntroSkipRules.plausibleOutro(sibling?.outro)
            val outroStart = siblingOutro?.startMs
            val outroEnd = siblingOutro?.endMs
            if (outroTailMs == null && outroStart != null && outroEnd != null) {
                val length = outroEnd - outroStart
                if (length in 10_000L..600_000L) outroTailMs = length
            }
        }
        if (intro == null && current?.outro == null && outroTailMs == null) return current
        return IntroSkipSegments(
            intro = intro,
            outro = current?.outro,
            source = (current?.source ?: "sibling") + "+sibling",
            outroTailMs = if (current?.outro == null) outroTailMs else null,
        )
    }

    private fun merge(primary: IntroSkipSegments?, fallback: IntroSkipSegments?): IntroSkipSegments? {
        if (primary == null) return fallback
        if (fallback == null) return primary
        return IntroSkipSegments(
            intro = primary.intro ?: fallback.intro,
            outro = primary.outro ?: fallback.outro,
            source = if (primary.intro != null && primary.outro != null) {
                primary.source
            } else {
                primary.source + "+" + fallback.source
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
