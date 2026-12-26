package com.github.avbox.osc.data

import com.github.avbox.osc.util.KV
import com.github.avbox.osc.util.KVKeys

/** 单条配置的同步元数据（第9/32条）：站点数 + 最近一次
 * 成功拉取并解析配置的时间戳。按配置 URL 键控。 */
data class ConfigSyncMeta(val siteCount: Int, val syncAtMs: Long)

/**
 * 配置同步元数据落盘真源。单键 HashMap<url, "站点数|时间戳">
 * 一次写全表（KV.put 全量编码，禁逐条循环写）。
 * 只在网络拉取成功并解析完成时 record；缓存加载不刷新
 * 时间，避免把「读缓存」冒充「刚同步」。
 */
object ConfigSyncStore {

    fun record(url: String, siteCount: Int, syncAtMs: Long) {
        if (url.isEmpty() || syncAtMs <= 0L) return
        val table = rawTable()
        table[url] = encodeMeta(ConfigSyncMeta(siteCount.coerceAtLeast(0), syncAtMs))
        KV.put(KVKeys.CONFIG_SYNC_META, table)
    }

    fun metaFor(url: String): ConfigSyncMeta? =
        if (url.isEmpty()) null else decodeMeta(rawTable()[url])

    fun all(): Map<String, ConfigSyncMeta> =
        rawTable().mapNotNull { (url, raw) -> decodeMeta(raw)?.let { url to it } }.toMap()

    private fun rawTable(): HashMap<String, String> =
        runCatching { KV.get(KVKeys.CONFIG_SYNC_META, HashMap<String, String>()) }
            .getOrDefault(HashMap())

    internal fun encodeMeta(meta: ConfigSyncMeta): String =
        "${meta.siteCount}|${meta.syncAtMs}"

    internal fun decodeMeta(raw: String?): ConfigSyncMeta? {
        if (raw.isNullOrEmpty()) return null
        val parts = raw.split("|")
        if (parts.size != 2) return null
        val count = parts[0].toIntOrNull() ?: return null
        val at = parts[1].toLongOrNull() ?: return null
        if (count < 0 || at <= 0L) return null
        return ConfigSyncMeta(count, at)
    }
}
