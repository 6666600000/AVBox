package com.github.avbox.osc.net

import com.github.avbox.osc.util.AppLog
import java.io.IOException
import java.net.URI
import java.util.concurrent.ConcurrentHashMap
import okhttp3.Call
import okhttp3.Callback
import okhttp3.Request
import okhttp3.Response

object Preconnect {
    private const val MAX_TRACKED_HOSTS = 64

    // OkHttp 连接池默认保活 5 分钟；超过该窗口的预热连接大概率已被回收，
    // 旧写法按 host 永久去重，同一 CDN 之后再也不预热。改为带时间戳过期重温。
    private const val WARM_TTL_MS = 4 * 60 * 1000L

    private val warmedHosts = ConcurrentHashMap<String, Long>()

    @JvmStatic
    fun warm(url: String?, headers: Map<String, String>?) {
        val link = url?.takeIf { it.isNotBlank() } ?: return
        val host = hostOf(link) ?: return
        val now = System.currentTimeMillis()
        val last = warmedHosts[host]
        if (last != null && now - last < WARM_TTL_MS) return
        if (warmedHosts.size >= MAX_TRACKED_HOSTS) {
            warmedHosts.entries.removeIf { now - it.value >= WARM_TTL_MS }
            if (warmedHosts.size >= MAX_TRACKED_HOSTS) warmedHosts.clear()
        }
        // 先占位再发请求，避免并发同 host 重复 HEAD；失败也等 TTL 后再试，不刷屏重试。
        warmedHosts[host] = now
        val client = HttpClients.itvClient() ?: return
        try {
            val builder = Request.Builder().url(link).head()
            headers?.forEach { (name, value) ->
                if (!name.isNullOrBlank() && !value.isNullOrBlank()) builder.header(name, value)
            }
            client.newCall(builder.build()).enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                }

                override fun onResponse(call: Call, response: Response) {
                    response.close()
                }
            })
            AppLog.i("echo-preconnect: $host")
        } catch (t: Throwable) {
            AppLog.e("echo-preconnect failed: " + t.message)
        }
    }

    private fun hostOf(url: String): String? {
        if (!url.startsWith("http://") && !url.startsWith("https://")) return null
        return try {
            val host = URI(url).host ?: return null
            if (host == "127.0.0.1" || host == "localhost" || host == "::1") null else host
        } catch (t: Throwable) {
            null
        }
    }
}
