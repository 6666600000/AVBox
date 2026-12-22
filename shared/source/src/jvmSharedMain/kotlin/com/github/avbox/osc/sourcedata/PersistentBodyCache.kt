package com.github.avbox.osc.sourcedata

import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.util.AppLog
import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys
import com.github.avbox.shared.core.PlatformEnv
import java.io.File
import java.security.MessageDigest

/**
 * 详情/全源搜索原始响应体的持久快照缓存（文件目录，不进 KV）。
 *
 * 与内存缓存分工：内存层（DetailMemoryCache/SearchResultCache）TTL 内直接复用、
 * 不回源；本层只作冷启动首屏占位——命中先投递快照渲染，调用方仍后台回源
 * 静默刷新。总量上限 [MAX_TOTAL_BYTES]、单条上限 [MAX_ENTRY_BYTES]，超限按
 * 最后访问时间 LRU 清理。目录在 cacheDir 下，设置页「清理缓存」一并清掉。
 */
class PersistentBodyCache(
    private val dirProvider: () -> File?,
    private val maxTotalBytes: Long = MAX_TOTAL_BYTES,
    private val maxEntryBytes: Long = MAX_ENTRY_BYTES,
    private val clock: () -> Long = { System.currentTimeMillis() },
) {

    class Entry(val body: String, val storedAt: Long, val ttlMs: Long)

    @Synchronized
    fun get(key: String): Entry? {
        val file = fileFor(key) ?: return null
        if (!file.isFile) return null
        val entry = try {
            decode(file.readText(Charsets.UTF_8))
        } catch (e: Exception) {
            AppLog.e("PersistentBodyCache", e)
            null
        }
        if (entry == null || clock() - entry.storedAt > entry.ttlMs) {
            file.delete()
            return null
        }
        file.setLastModified(clock())
        return entry
    }

    @Synchronized
    fun put(key: String, body: String, ttlMs: Long) {
        if (body.isEmpty() || ttlMs <= 0) return
        val bytes = body.toByteArray(Charsets.UTF_8)
        if (bytes.size > maxEntryBytes) return
        val file = fileFor(key) ?: return
        try {
            val dir = file.parentFile ?: return
            if (!dir.exists()) dir.mkdirs()
            val tmp = File(dir, file.name + ".tmp")
            tmp.writeText(encode(body, clock(), ttlMs), Charsets.UTF_8)
            if (!tmp.renameTo(file)) {
                tmp.copyTo(file, overwrite = true)
                tmp.delete()
            }
            file.setLastModified(clock())
            trim(dir)
        } catch (e: Exception) {
            AppLog.e("PersistentBodyCache", e)
        }
    }

    @Synchronized
    fun invalidate(key: String) {
        fileFor(key)?.delete()
    }

    @Synchronized
    fun clear() {
        val dir = dirProvider() ?: return
        dir.listFiles()?.forEach { it.delete() }
    }

    private fun trim(dir: File) {
        val files = dir.listFiles()?.filter { it.isFile && !it.name.endsWith(".tmp") } ?: return
        var total = files.sumOf { it.length() }
        if (total <= maxTotalBytes) return
        for (file in files.sortedBy { it.lastModified() }) {
            if (total <= maxTotalBytes) break
            total -= file.length()
            file.delete()
        }
    }

    private fun fileFor(key: String): File? {
        val dir = dirProvider() ?: return null
        return File(dir, sha256(key) + ".body")
    }

    companion object {
        const val MAX_TOTAL_BYTES = 32L * 1024 * 1024
        const val MAX_ENTRY_BYTES = 2L * 1024 * 1024
        const val DIR_NAME = "detail-snapshot"

        private const val HEADER_PREFIX = "v1 "

        fun encode(body: String, storedAt: Long, ttlMs: Long): String =
            HEADER_PREFIX + storedAt + " " + ttlMs + "\n" + body

        fun decode(raw: String): Entry? {
            val nl = raw.indexOf('\n')
            if (nl <= 0) return null
            val parts = raw.substring(0, nl).split(" ")
            if (parts.size != 3 || parts[0] != "v1") return null
            val storedAt = parts[1].toLongOrNull() ?: return null
            val ttlMs = parts[2].toLongOrNull() ?: return null
            val body = raw.substring(nl + 1)
            if (body.isEmpty()) return null
            return Entry(body, storedAt, ttlMs)
        }

        fun sha256(text: String): String =
            MessageDigest.getInstance("SHA-256")
                .digest(text.toByteArray(Charsets.UTF_8))
                .joinToString("") { "%02x".format(it) }

        /** 生产实例：cacheDir/detail-snapshot，平台环境未装时为 no-op。 */
        fun platform(): PersistentBodyCache = PersistentBodyCache(
            dirProvider = {
                if (PlatformEnv.isInstalled()) {
                    File(PlatformEnv.current().files.cacheDir, DIR_NAME)
                } else {
                    null
                }
            },
        )
    }
}

/** 快照 TTL 分级：连载中短、完结长。note/remark 含更新字样视为连载中。 */
object SnapshotTtl {
    const val DETAIL_SERIAL_MS = 60L * 60 * 1000
    const val DETAIL_FINISHED_MS = 7L * 24 * 60 * 60 * 1000
    const val SEARCH_SERIAL_MS = 60L * 60 * 1000
    const val SEARCH_FINISHED_MS = 6L * 60 * 60 * 1000

    fun isSerial(note: String?): Boolean {
        val text = note.orEmpty()
        if (text.isEmpty()) return true
        // i18n: keep —— 以下为源备注判据值,只比较不展示
        val finished = text.contains("完结") || text.contains("全集") || // i18n: keep
            text.contains("已完") || Regex("全\\d+集|共\\d+集").containsMatchIn(text) // i18n: keep
        if (finished && !text.contains("更新")) return false // i18n: keep
        return text.contains("更新") || text.contains("连载") || text.contains("第") || // i18n: keep
            !finished
    }

    fun detailMs(note: String?): Long = if (isSerial(note)) DETAIL_SERIAL_MS else DETAIL_FINISHED_MS

    fun searchMs(notes: List<String?>): Long =
        if (notes.any { isSerial(it) }) SEARCH_SERIAL_MS else SEARCH_FINISHED_MS
}

/**
 * 快照键：订阅 cid + 源配置指纹（type/key/api/jar/ext/header，复用
 * [SearchResultCache.key]）+ 目标。订阅或源配置变更后旧快照自然失配。
 */
object SnapshotKeys {
    fun detail(bean: SourceBean, vodId: String): String =
        "detail\u0001" + cid() + "\u0001" + SearchResultCache.key(bean, "detail:" + vodId)

    fun search(bean: SourceBean, wd: String?): String =
        "search\u0001" + cid() + "\u0001" + SearchResultCache.key(bean, wd)

    private fun cid(): String = try {
        val apiUrl = KV.get(KVKeys.API_URL, "")
        val lineSource = KV.get(KVKeys.API_LINE_SOURCE, "")
        if (!lineSource.isNullOrEmpty()) lineSource + "|" + apiUrl else apiUrl.orEmpty()
    } catch (e: Exception) {
        ""
    }
}
