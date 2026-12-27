package com.github.avbox.osc.data

import java.io.File
import java.nio.file.Files

import kotlinx.coroutines.runBlocking

import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AppDataManagerRecoveryTest {

    private lateinit var dir: File
    private val notices = mutableListOf<String?>()

    @Before
    fun setUp() {
        dir = Files.createTempDirectory("app-data-manager-test").toFile()
        notices.clear()
        AppDataManager.setRecoveryListener { notices.add(it) }
        AppDataManager.init(dir)
    }

    @After
    fun tearDown() {
        AppDataManager.close()
        AppDataManager.setRecoveryListener(null)
        dir.deleteRecursively()
    }

    private fun dbFile() = AppDataManager.dbFile()

    private fun saveCache(key: String, value: String) = runBlocking {
        AppDataManager.get().getCacheDao().save(CacheEntry().apply {
            this.key = key
            data = value.toByteArray()
        })
    }

    private fun readCache(key: String): String? = runBlocking {
        AppDataManager.get().getCacheDao().getCache(key)?.data?.let { String(it) }
    }

    @Test
    fun corruptDatabaseIsQuarantinedAndRecreatedWithNotice() {
        dbFile().writeBytes(ByteArray(512) { 0x55 })

        // 不抛异常、新库可用
        saveCache("k", "v")
        assertEquals("v", readCache("k"))

        // 坏库改名保留、用户收到提示
        val quarantined = dir.listFiles { f -> f.name.contains(".corrupt-") }
        assertEquals(1, quarantined?.size)
        assertEquals(512L, quarantined!![0].length())
        assertEquals(1, notices.size)
    }

    @Test
    fun versionMismatchWritesPreMigrationBackup() {
        // 伪造一个 user_version=1 的“旧库”：文件头合法、其余损坏，
        // 打开必然失败走隔离，但迁移前备份应先落盘。
        val bytes = ByteArray(512)
        "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII).copyInto(bytes)
        bytes[63] = 1 // user_version 大端 int 的最低字节
        dbFile().writeBytes(bytes)

        saveCache("k", "v")
        assertEquals("v", readCache("k"))

        val backup = File(dir, dbFile().name + ".bak")
        assertTrue(backup.isFile)
        assertTrue(bytes.contentEquals(backup.readBytes()))
    }

}
