package com.github.avbox.osc.sourcedata

import com.github.avbox.osc.bean.AbsXml
import com.github.avbox.osc.bean.SourceBean
import com.google.gson.Gson
import java.util.concurrent.ConcurrentHashMap
import java.nio.file.Files
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DetailLoaderCacheTest {

    private val body = """
        {"list":[{"vod_id":"v1","vod_name":"测试","vod_play_from":"线路一","vod_play_url":"第1集${'$'}http://x/1"}]}
    """.trimIndent()

    private class CountingSpider(var json: String) : SpiderHost {

        var calls = 0

        override val name: String? = "demo"

        override val key: String? = "demo"

        override fun home(filter: Boolean): String? = ""

        override fun homeVideo(): String? = ""

        override fun category(
            tid: String?,
            pg: String,
            filter: Boolean,
            extend: HashMap<String, String>?,
        ): String? = ""

        override fun detail(ids: List<String>): String? {
            calls += 1
            return json
        }

        override fun search(key: String?, quick: Boolean): String? = ""

        override fun play(flag: String?, id: String, vipFlags: List<String>?): String? = null
    }

    private lateinit var spider: CountingSpider
    private lateinit var bean: SourceBean
    private lateinit var detail: SourceChannel<AbsXml?>

    @Before
    fun setUp() {
        spider = CountingSpider(body)
        bean = SourceBean()
        bean.key = "demo"
        bean.name = "demo"
        bean.type = 3
        detail = SourceChannel<AbsXml?>()
        SourceRegistry.install {
            object : SourceRegistry {
                override fun source(key: String?): SourceBean? = if (key == "demo") bean else null

                override fun sourceBeans(): List<SourceBean> = listOf(bean)

                override fun homeSourceBean(): SourceBean? = bean

                override fun spider(bean: SourceBean): SpiderHost = spider

                override fun vipParseFlags(): List<String> = emptyList()

                override fun remoteGateway(): RemoteSourceGateway? = null
            }
        }
        SourceRuntimeState.clearRuntimeCache()
    }

    @After
    fun tearDown() {
        SourceRuntimeState.clearRuntimeCache()
        SourceRegistry.install {
            object : SourceRegistry {
                override fun source(key: String?): SourceBean? = null

                override fun sourceBeans(): List<SourceBean> = emptyList()

                override fun homeSourceBean(): SourceBean? = null

                override fun spider(bean: SourceBean): SpiderHost? = null

                override fun vipParseFlags(): List<String> = emptyList()

                override fun remoteGateway(): RemoteSourceGateway? = null
            }
        }
    }

    private fun loader(
        cache: DetailMemoryCache,
        snapshot: PersistentBodyCache = PersistentBodyCache({ null }),
    ): DetailLoader {
        val gson = Gson()
        return DetailLoader(
            gson,
            ConcurrentHashMap(),
            detail,
            SourceResultParser(gson, SourceChannel(), detail, null),
            cache,
            snapshot,
        )
    }

    @Test
    fun secondRequestIsServedFromCacheWithoutCallingSpider() = runBlocking {
        val loader = loader(DetailMemoryCache())

        loader.getDetail("demo", "v1", false, 1)
        assertEquals(1, spider.calls)

        loader.getDetail("demo", "v1", false, 2)
        assertEquals("缓存命中不得再打源", 1, spider.calls)
    }

    @Test
    fun emptyResultIsNotCached() = runBlocking {
        spider.json = ""
        val loader = loader(DetailMemoryCache())

        loader.getDetail("demo", "v1", false, 1)
        loader.getDetail("demo", "v1", false, 2)

        assertEquals("空结果不得入缓存", 2, spider.calls)
    }

    @Test
    fun invalidateForcesFreshRequest() = runBlocking {
        val loader = loader(DetailMemoryCache())

        loader.getDetail("demo", "v1", false, 1)
        loader.invalidate("demo", "v1")
        loader.getDetail("demo", "v1", false, 2)

        assertEquals(2, spider.calls)
    }

    @Test
    fun differentVodIdIsNotShared() = runBlocking {
        val loader = loader(DetailMemoryCache())

        loader.getDetail("demo", "v1", false, 1)
        loader.getDetail("demo", "v2", false, 2)

        assertEquals(2, spider.calls)
    }

    @Test
    fun snapshotPostedFirstThenFreshReplaces() = runBlocking {
        val dir = Files.createTempDirectory("snap-detail").toFile()
        val snapshot = PersistentBodyCache({ dir })
        snapshot.put(SnapshotKeys.detail(bean, "v1"), body, ttlMs = 60_000)
        spider.json = body.replace("测试", "新鲜")
        val loader = loader(DetailMemoryCache(), snapshot)
        val collected = async { detail.flow.take(2).toList() }
        yield()
        loader.getDetail("demo", "v1", false, 1)
        val results = collected.await()
        assertEquals(2, results.size)
        assertEquals(true, results[0]?.fromSnapshot)
        assertEquals(false, results[1]?.fromSnapshot)
        assertEquals("新鲜", results[1]?.movie?.videoList?.firstOrNull()?.name)
    }

    @Test
    fun refreshEmptyKeepsSnapshotOnly() = runBlocking {
        val dir = Files.createTempDirectory("snap-detail").toFile()
        val snapshot = PersistentBodyCache({ dir })
        snapshot.put(SnapshotKeys.detail(bean, "v1"), body, ttlMs = 60_000)
        spider.json = ""
        val loader = loader(DetailMemoryCache(), snapshot)
        val collected = async { detail.flow.take(1).toList() }
        yield()
        loader.getDetail("demo", "v1", false, 1)
        val results = collected.await()
        assertEquals(true, results[0]?.fromSnapshot)
        assertEquals(1, spider.calls)
    }
}
