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
) {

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
     * 短 TTL 原始响应缓存：搜索页与详情全源搜索先后搜同一关键词时，
     * 第二轮直接复用第一轮 body（仍重新解析投递）。只缓存解析出结果的
     * body，空/失败/无结果不入缓存，下一次仍会真打源。
     */
    private suspend fun searchCached(sourceBean: SourceBean, wd: String?, result: SourceChannel<AbsXml?>, searchToken: String?) {
        val cacheKey = SearchResultCache.key(sourceBean, wd)
        val cached = searchCache.get(cacheKey)
        if (cached != null) {
            parseBody(sourceBean, cached, result, searchToken)
            return
        }
        val body = fetchBody(sourceBean, wd, result, searchToken) ?: return
        val data = parseBody(sourceBean, body, result, searchToken)
        if (!data?.movie?.videoList.isNullOrEmpty()) {
            searchCache.put(cacheKey, body)
        }
    }

    /** 拉取原始响应体；失败时已投递空结果并返回 null。 */
    private suspend fun fetchBody(sourceBean: SourceBean, wd: String?, result: SourceChannel<AbsXml?>, searchToken: String?): String? {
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
            resultParser.postEmptySearchResult(result, sourceBean.key, searchToken)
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

    private suspend fun parseBody(sourceBean: SourceBean, body: String, result: SourceChannel<AbsXml?>, searchToken: String?): AbsXml? {
        return withContext(Dispatchers.IO) {
            if (sourceBean.type == 0) {
                resultParser.xml(result, body, sourceBean.key, searchToken)
            } else {
                resultParser.json(result, body, sourceBean.key, searchToken)
            }
        }
    }
}
