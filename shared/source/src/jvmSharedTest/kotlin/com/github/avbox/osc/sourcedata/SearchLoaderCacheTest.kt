package com.github.avbox.osc.sourcedata

import com.github.avbox.osc.bean.AbsXml
import com.github.avbox.osc.bean.SourceBean
import com.google.gson.Gson
import java.nio.file.Files
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.yield
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class SearchLoaderCacheTest {

    private val body = """
        {"list":[{"vod_id":"v1","vod_name":"测试片","vod_play_from":"线路一","vod_play_url":"第1集${'$'}http://x/1"}]}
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

        override fun detail(ids: List<String>): String? = ""

        override fun search(key: String?, quick: Boolean): String? {
            calls += 1
            return json
        }

        override fun play(flag: String?, id: String, vipFlags: List<String>?): String? = null
    }

    private lateinit var spider: CountingSpider
    private lateinit var bean: SourceBean
    private lateinit var search: SourceChannel<AbsXml?>

    @Before
    fun setUp() {
        spider = CountingSpider(body)
        bean = SourceBean()
        bean.key = "demo"
        bean.name = "demo"
        bean.type = 3
        search = SourceChannel<AbsXml?>()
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
        cache: SearchResultCache,
        channel: SourceChannel<AbsXml?> = search,
        snapshot: PersistentBodyCache = PersistentBodyCache({ null }),
    ): SearchLoader {
        val gson = Gson()
        return SearchLoader(
            gson,
            ConcurrentHashMap(),
            channel,
            SourceResultParser(gson, channel, SourceChannel(), null),
            cache,
            snapshot,
        )
    }

    @Test
    fun secondSearchSameKeywordIsServedFromCacheWithoutCallingSpider() = runBlocking {
        val loader = loader(SearchResultCache())

        loader.getSearch("demo", "测试片", "1")
        assertEquals(1, spider.calls)
        val first = withTimeout(1000) { search.flow.first() }
        assertEquals(1, first?.movie?.videoList?.size)

        loader.getSearch("demo", "测试片", "2")
        assertEquals("缓存命中不得再打源", 1, spider.calls)
        val second = withTimeout(1000) { search.flow.first() }
        assertEquals("命中仍须按新 token 投递", "2", second?.searchToken)
        assertEquals(1, second?.movie?.videoList?.size)
    }

    @Test
    fun differentKeywordMissesCache() = runBlocking {
        val loader = loader(SearchResultCache())

        loader.getSearch("demo", "测试片", "1")
        loader.getSearch("demo", "另一部", "2")

        assertEquals(2, spider.calls)
    }

    @Test
    fun emptyResultIsNotCached() = runBlocking {
        spider.json = ""
        val loader = loader(SearchResultCache())

        loader.getSearch("demo", "测试片", "1")
        loader.getSearch("demo", "测试片", "2")

        assertEquals("空结果不得入缓存", 2, spider.calls)
    }

    @Test
    fun noVideoResultIsNotCached() = runBlocking {
        spider.json = """{"list":[]}"""
        val loader = loader(SearchResultCache())

        loader.getSearch("demo", "测试片", "1")
        loader.getSearch("demo", "测试片", "2")

        assertEquals("无结果不得入缓存", 2, spider.calls)
    }

    @Test
    fun cacheIsSharedAcrossLoaderInstances() = runBlocking {
        val cache = SearchResultCache()
        val otherChannel = SourceChannel<AbsXml?>()

        loader(cache).getSearch("demo", "测试片", "search-page")
        // 详情页全源搜索是另一个 SearchLoader 实例，共享同一缓存。
        loader(cache, otherChannel).getSearch("demo", "测试片", "detail")

        assertEquals("跨实例应命中同一缓存", 1, spider.calls)
        val delivered = withTimeout(1000) { otherChannel.flow.first() }
        assertEquals("detail", delivered?.searchToken)
        assertEquals(1, delivered?.movie?.videoList?.size)
    }

    @Test
    fun expiredEntryIsRefetched() = runBlocking {
        var now = 1_000L
        val cache = SearchResultCache(ttlMs = 100, clock = { now })
        val loader = loader(cache)

        loader.getSearch("demo", "测试片", "1")
        now += 101
        loader.getSearch("demo", "测试片", "2")

        assertEquals("过期必须重打源", 2, spider.calls)
    }

    @Test
    fun cacheKeySeparatesSourceConfigAndKeyword() {
        val a = SourceBean().apply { key = "demo"; type = 1; api = "http://a.example/api" }
        val b = SourceBean().apply { key = "demo"; type = 1; api = "http://b.example/api" }

        assertEquals(SearchResultCache.key(a, "片"), SearchResultCache.key(a, "片"))
        assertNotEquals("同 key 不同 api 不得串源", SearchResultCache.key(a, "片"), SearchResultCache.key(b, "片"))
        assertNotEquals(SearchResultCache.key(a, "片"), SearchResultCache.key(a, "片2"))
    }

    @Test
    fun oversizedBodyIsNotCached() {
        val cache = SearchResultCache()
        cache.put("k", "x".repeat(512 * 1024 + 1))
        assertNull(cache.get("k"))
        assertEquals(0, cache.size())
    }

    @Test
    fun snapshotPostedFirstThenFreshReplaces() = runBlocking {
        val dir = Files.createTempDirectory("snap-search").toFile()
        val snapshot = PersistentBodyCache({ dir })
        snapshot.put(SnapshotKeys.search(bean, "测试片"), body, ttlMs = 60_000)
        spider.json = body.replace("测试片", "新鲜片")
        val loader = loader(SearchResultCache(), snapshot = snapshot)
        val collected = async { search.flow.take(2).toList() }
        yield()
        loader.getSearch("demo", "测试片", "1")
        val results = collected.await()
        assertEquals(2, results.size)
        assertEquals(true, results[0]?.fromSnapshot)
        assertEquals(false, results[1]?.fromSnapshot)
    }
}
