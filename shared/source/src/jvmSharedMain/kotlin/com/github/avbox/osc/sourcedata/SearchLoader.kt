package com.github.avbox.osc.sourcedata

import com.github.avbox.osc.bean.AbsXml
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.util.AppLog
import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.URLEncoder
import java.util.concurrent.ConcurrentHashMap

class SearchLoader(
    private val gson: Gson,
    private val extendCache: ConcurrentHashMap<String, String>,
    private val searchResult: SourceChannel<AbsXml?>,
    private val resultParser: SourceResultParser,
    private val searchCache: SearchResultCache = SourceRuntimeState.searchCache,
    private val snapshotCache: PersistentBodyCache = SourceRuntimeState.snapshotCache,
) {

    fun invalidateSnapshot(sourceKey: String?, wd: String?) {
        val bean = SourceRegistry.get().source(sourceKey) ?: return
        snapshotCache.invalidate(SnapshotKeys.search(bean, wd))
        searchCache.invalidate(SearchResultCache.key(bean, wd))
    }

    suspend fun getSearch(sourceKey: String?, wd: String?) {
        getSearch(sourceKey, wd, "")
    }

    suspend fun getSearch(sourceKey: String?, wd: String?, searchToken: String?) {
        getSearch(sourceKey, wd, searchToken, searchResult)
    }

    private suspend fun getSearch(sourceKey: String?, wd: String?, searchToken: String?, result: SourceChannel<AbsXml?>) {
        val sourceBean = SourceRegistry.get().source(sourceKey)
        if (sourceBean == null) {
            resultParser.postEmptySearchResult(result, sourceKey, searchToken)
            return
        }
        when (sourceBean.type) {
            3, 0, 1, 4 -> searchCached(sourceBean, wd, result, searchToken)
            else -> resultParser.postEmptySearchResult(result, sourceBean.key, searchToken)
        }
    }

    /**
     * 内存短 TTL 命中直接复用；内存未命中时持久快照先投递占位（站源秒出），
     * 仍后台回源刷新并投递新鲜结果。只缓存解析出结果的 body，空/失败不入
     * 缓存；快照已投递时刷新失败不投空结果，避免抹掉占位列表。
     */
    private suspend fun searchCached(sourceBean: SourceBean, wd: String?, result: SourceChannel<AbsXml?>, searchToken: String?) {
        val cacheKey = SearchResultCache.key(sourceBean, wd)
        val cached = searchCache.get(cacheKey)
        if (cached != null) {
            parseBody(sourceBean, cached, result, searchToken)
            return
        }
        val snapKey = SnapshotKeys.search(sourceBean, wd)
        var snapshotPosted = false
        val entry = snapshotCache.get(snapKey)
        if (entry != null) {
            val parsed = parseBody(sourceBean, entry.body, result, searchToken, fromSnapshot = true, suppressEmptyPost = true)
            if (parsed?.movie?.videoList.isNullOrEmpty()) {
                snapshotCache.invalidate(snapKey)
            } else {
                snapshotPosted = true
                AppLog.i("echo-search-snapshot-hit key=" + sourceBean.key + " wd=" + wd)
            }
        }
        val body = fetchBody(sourceBean, wd, result, searchToken, postEmptyOnFailure = !snapshotPosted) ?: return
        val data = parseBody(sourceBean, body, result, searchToken, suppressEmptyPost = snapshotPosted)
        val videos = data?.movie?.videoList
        if (!videos.isNullOrEmpty()) {
            searchCache.put(cacheKey, body)
            snapshotCache.put(snapKey, body, SnapshotTtl.searchMs(videos.map { it.note }))
        } else if (snapshotPosted) {
            AppLog.i("echo-search-refresh-empty keep-snapshot key=" + sourceBean.key + " wd=" + wd)
        }
    }

    /** 拉取原始响应体；失败时已投递空结果并返回 null。 */
    private suspend fun fetchBody(
        sourceBean: SourceBean,
        wd: String?,
        result: SourceChannel<AbsXml?>,
        searchToken: String?,
        postEmptyOnFailure: Boolean = true,
    ): String? {
        return try {
            when (sourceBean.type) {
                3 -> withContext(Dispatchers.IO) {
                    SourceRegistry.get().spider(sourceBean)?.search(wd, false)
                }.orEmpty()
                4 -> fetchExtendedBody(sourceBean, wd)
                else -> SourceHelper.siteGet(sourceBean, retry = false) {
                    params("wd", wd)
                    if (sourceBean.type == 1) {
                        params("ac", "detail")
                    }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (th: Throwable) {
            if (sourceBean.type == 3) {
                AppLog.e("SourceViewModel", th)
            } else if (sourceBean.type == 4) {
                AppLog.i("echo-t4 search-onError")
            }
            if (postEmptyOnFailure) {
                resultParser.postEmptySearchResult(result, sourceBean.key, searchToken)
            }
            null
        }
    }

    private suspend fun fetchExtendedBody(sourceBean: SourceBean, wd: String?): String {
        val (extend, queryWd) = withContext(Dispatchers.IO) {
            var queryWd = wd
            try {
                queryWd = URLEncoder.encode(queryWd, "UTF-8")
            } catch (e: Exception) {
                AppLog.e("SourceViewModel", e)
            }
            SourceHelper.fixUrlDirect(extendCache, gson, sourceBean.ext) to queryWd
        }
        return SourceHelper.siteGet(sourceBean, retry = false) {
            params("wd", queryWd)
            params("ac", "detail")
            params("quick", "false")
            if (extend != null && extend.isNotEmpty()) {
                params("extend", extend)
            }
        }
    }

    private suspend fun parseBody(
        sourceBean: SourceBean,
        body: String,
        result: SourceChannel<AbsXml?>,
        searchToken: String?,
        fromSnapshot: Boolean = false,
        suppressEmptyPost: Boolean = false,
    ): AbsXml? {
        return withContext(Dispatchers.IO) {
            if (sourceBean.type == 0) {
                resultParser.xml(result, body, sourceBean.key, searchToken, null, fromSnapshot, suppressEmptyPost)
            } else {
                resultParser.json(result, body, sourceBean.key, searchToken, null, fromSnapshot, suppressEmptyPost)
            }
        }
    }
}
