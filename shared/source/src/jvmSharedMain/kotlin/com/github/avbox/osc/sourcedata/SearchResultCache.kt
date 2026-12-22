package com.github.avbox.osc.sourcedata

import com.github.avbox.osc.bean.SourceBean
import java.util.LinkedHashMap

/**
 * 全源搜索原始响应体的短 TTL 内存缓存（与 [DetailMemoryCache] 同构）。
 *
 * 搜索页与详情页全源搜索各持一个 SourceQueries 实例、此前无任何共享缓存：
 * 同一关键词在搜索页搜完、进详情又全源重搜一遍。缓存原始 body 而非解析后的
 * AbsXml，命中时仍走原解析路径投递，两个消费方拿到互不共享的对象。
 * 只缓存解析出至少一条结果的 body（由 SearchLoader 把关），空/失败不入缓存，
 * 重试语义不变。TTL 内同一源同一关键词返回同一份列表，详情仍实时拉取。
 */
class SearchResultCache(
    private val ttlMs: Long = DEFAULT_TTL_MS,
    private val capacity: Int = DEFAULT_CAPACITY,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {

    private class Entry(val body: String, val at: Long)

    private val entries = object : LinkedHashMap<String, Entry>(capacity, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, Entry>): Boolean =
            size > capacity
    }

    @Synchronized
    fun get(key: String): String? {
        val entry = entries[key] ?: return null
        if (clock() - entry.at > ttlMs) {
            entries.remove(key)
            return null
        }
        return entry.body
    }

    @Synchronized
    fun put(key: String, body: String) {
        if (body.isEmpty() || body.length > MAX_BODY_CHARS) return
        entries[key] = Entry(body, clock())
    }

    @Synchronized
    fun invalidate(key: String) {
        entries.remove(key)
    }

    @Synchronized
    fun clear() {
        entries.clear()
    }

    @Synchronized
    fun size(): Int = entries.size

    companion object {
        const val DEFAULT_TTL_MS = 120_000L

        // 一次全源搜索可达上百源，容量须覆盖单轮全部源并留一轮余量。
        const val DEFAULT_CAPACITY = 256

        private const val MAX_BODY_CHARS = 512 * 1024

        /**
         * 配置切换后同 key 可能指向不同 api/jar/ext，全部纳入键避免串源；
         * header 影响响应内容同样纳入。wd 带长度前缀防分隔符碰撞。
         */
        fun key(bean: SourceBean, wd: String?): String {
            val headers = bean.header.orEmpty().entries
                .sortedBy { it.key }
                .joinToString(",") { it.key + "=" + it.value }
            val word = wd.orEmpty()
            return listOf(
                bean.type.toString(),
                bean.key.orEmpty(),
                bean.api.orEmpty(),
                bean.jar.orEmpty(),
                bean.ext.orEmpty(),
                headers,
            ).joinToString("\u0001") + "\u0001" + word.length + ":" + word
        }
    }
}
