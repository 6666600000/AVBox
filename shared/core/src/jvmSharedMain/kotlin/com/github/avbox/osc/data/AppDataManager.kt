package com.github.avbox.osc.data

import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

import com.github.avbox.osc.util.AppLog

import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

import kotlinx.coroutines.runBlocking

/**
 * Room 数据库的打开与兜底。
 *
 * Room 的 build() 是惰性的：坏库 / 迁移失败要到第一次查询才抛，之前没有任何兜底，
 * 于是每次启动都在首查崩溃，形成崩溃环。这里在 [get] 里同步强制打开并校验一次：
 * - 打开前若文件里记录的 user_version 与当前 schema 版本不一致（即将迁移或降级），
 *   先把原文件备份为 `<db>.bak`，迁移失败也还有原样副本；
 * - 打开/校验失败时把坏库（含 -wal/-shm/-journal 边车文件）改名隔离保留
 *   （`<db>.corrupt-<时间戳>`），再建新库，并通过 [setRecoveryListener] 提示用户，
 *   不再崩溃循环；
 * - [restore] 不再先删后拷：先校验来源、暂存拷贝、替换后实际打开验证，
 *   验证不过就回滚到恢复前的库，任何一步失败都不丢现有数据。
 */
object AppDataManager {
    private const val DB_FILE_VERSION = 4
    private const val DB_NAME = "tvbox"

    /** 必须与 [AppDataBase] 的 @Database version 保持一致。 */
    private const val SCHEMA_VERSION = 2

    private const val SQLITE_HEADER = "SQLite format 3\u0000"

    private var dbDir: File? = null
    private var dbInstance: AppDataBase? = null

    @Volatile
    private var recoveryListener: ((String?) -> Unit)? = null
    private var pendingRecovery = false
    private var pendingQuarantinedName: String? = null

    /**
     * 注册“坏库已隔离重建”的用户提示回调，参数为隔离保留的旧文件名（无则为 null），
     * 提示文案由 UI 层按语言组装。注册前已经发生的恢复会立即补发一次。
     * 回调在触发恢复的线程上执行，UI 层需自行切回主线程。
     */
    @JvmStatic
    fun setRecoveryListener(listener: ((String?) -> Unit)?) {
        var deliver = false
        var quarantinedName: String? = null
        synchronized(AppDataManager::class.java) {
            recoveryListener = listener
            if (listener != null && pendingRecovery) {
                deliver = true
                quarantinedName = pendingQuarantinedName
                pendingRecovery = false
                pendingQuarantinedName = null
            }
        }
        if (listener != null && deliver) notifyQuietly(listener, quarantinedName)
    }

    @JvmStatic
    fun init(directory: File) {
        synchronized(AppDataManager::class.java) {
            dbInstance?.close()
            dbInstance = null
            dbDir = directory
        }
    }

    @JvmStatic
    fun close() {
        synchronized(AppDataManager::class.java) {
            dbInstance?.close()
            dbInstance = null
        }
    }

    @JvmStatic
    fun dbFile(): File {
        val directory = requireNotNull(dbDir) { "app data manager is no init" }
        return File(directory, DB_NAME + ".v" + DB_FILE_VERSION + ".db")
    }

    @JvmStatic
    fun get(): AppDataBase {
        synchronized(AppDataManager::class.java) {
            if (dbDir == null) {
                throw RuntimeException("AppDataManager is no init")
            }
            if (dbInstance == null) {
                dbInstance = openWithRecovery()
            }
            return requireNotNull(dbInstance) { "database instance not created" }
        }
    }

    /** 调用方须持有 AppDataManager 锁。 */
    private fun openWithRecovery(): AppDataBase {
        val file = dbFile()
        file.parentFile?.mkdirs()
        backupBeforeMigration(file)
        try {
            return buildAndValidate(file)
        } catch (e: Exception) {
            AppLog.e("AppDataManager", "database open failed, quarantining ${file.name}", e)
        }
        val quarantined = quarantine(file)
        val fresh = try {
            buildAndValidate(file)
        } catch (e: Exception) {
            // 新库都建不起来（多半是磁盘/权限问题），隔离已完成，下次启动会再试，
            // 这里把真实原因抛出去而不是假装成功。
            AppLog.e("AppDataManager", "fresh database create failed after quarantine", e)
            throw e
        }
        AppLog.e("AppDataManager database quarantined and recreated, quarantined file: ${quarantined?.name}")
        val listener = recoveryListener
        if (listener != null) {
            notifyQuietly(listener, quarantined?.name)
        } else {
            pendingRecovery = true
            pendingQuarantinedName = quarantined?.name
        }
        return fresh
    }

    private fun notifyQuietly(listener: (String?) -> Unit, quarantinedName: String?) {
        try {
            listener(quarantinedName)
        } catch (e: Exception) {
            AppLog.e("AppDataManager", "recovery listener failed", e)
        }
    }

    /** build + 强制打开校验：每张表做一次廉价查询，触发迁移与 identity 校验。 */
    private fun buildAndValidate(file: File): AppDataBase {
        val db = Room.databaseBuilder<AppDataBase>(file.absolutePath)
            .setDriver(BundledSQLiteDriver())
            .setJournalMode(RoomDatabase.JournalMode.TRUNCATE)
            .addMigrations(MIGRATION_1_2)
            .build()
        try {
            runBlocking {
                db.getVodRecordDao().getCount(null)
                db.getVodCollectDao().getVodCollect(-1)
                db.getVodFollowDao().getVodFollow(null, null, null)
                db.getCacheDao().getCache(null)
            }
        } catch (e: Exception) {
            try {
                db.close()
            } catch (ignored: Exception) {
                // 关闭失败不掩盖原始打开失败
            }
            throw e
        }
        return db
    }

    /**
     * 迁移前备份：文件存在、是 SQLite 格式、且 user_version 与当前 schema 不一致时，
     * 拷一份 `<db>.bak`（滚动覆盖上一份）。备份失败只记日志，不阻断打开。
     */
    private fun backupBeforeMigration(file: File) {
        try {
            if (!file.isFile || file.length() == 0L) return
            val userVersion = readUserVersion(file) ?: return
            if (userVersion == SCHEMA_VERSION) return
            val backup = File(file.parentFile, file.name + ".bak")
            copyFileAtomically(file, backup)
            AppLog.i(
                "AppDataManager database user_version=$userVersion schema=$SCHEMA_VERSION," +
                    " pre-migration backup written to ${backup.name}"
            )
        } catch (e: Exception) {
            AppLog.e("AppDataManager", "pre-migration backup failed", e)
        }
    }

    /** 读 SQLite 文件头里的 user_version（偏移 60，大端 int）；不是 SQLite 文件返回 null。 */
    private fun readUserVersion(file: File): Int? {
        val header = ByteArray(100)
        val read = FileInputStream(file).use { input ->
            var offset = 0
            while (offset < header.size) {
                val n = input.read(header, offset, header.size - offset)
                if (n <= 0) break
                offset += n
            }
            offset
        }
        if (read < 64) return null
        if (String(header, 0, SQLITE_HEADER.length, Charsets.US_ASCII) != SQLITE_HEADER) return null
        return ((header[60].toInt() and 0xFF) shl 24) or
            ((header[61].toInt() and 0xFF) shl 16) or
            ((header[62].toInt() and 0xFF) shl 8) or
            (header[63].toInt() and 0xFF)
    }

    private fun isSqliteFile(file: File): Boolean =
        file.isFile && file.length() > 0 && readUserVersion(file) != null

    /**
     * 把坏库改名隔离保留（含边车文件），返回隔离后的主文件；主文件不存在返回 null。
     * 改名失败时退化为拷贝后删除；再失败则抛错——此时连新库也无从建起，
     * 静默删掉用户数据不是可接受的兜底。
     */
    private fun quarantine(file: File): File? {
        if (!file.exists()) {
            deleteSidecars(file)
            return null
        }
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
        var target = File(file.parentFile, file.name + ".corrupt-" + stamp)
        var suffix = 1
        while (target.exists()) {
            target = File(file.parentFile, file.name + ".corrupt-" + stamp + "-" + suffix)
            suffix++
        }
        if (!file.renameTo(target)) {
            copyFile(file, target)
            if (!file.delete()) {
                throw IOException("cannot move corrupt database aside: ${file.absolutePath}")
            }
        }
        for (sidecar in sidecarsOf(file)) {
            if (sidecar.exists()) {
                val sidecarTarget = File(target.parentFile, target.name + sidecar.name.removePrefix(file.name))
                if (!sidecar.renameTo(sidecarTarget)) {
                    sidecar.delete()
                }
            }
        }
        return target
    }

    private fun sidecarsOf(file: File): List<File> =
        listOf("-wal", "-shm", "-journal").map { File(file.parentFile, file.name + it) }

    private fun deleteSidecars(file: File) {
        for (sidecar in sidecarsOf(file)) {
            if (sidecar.exists()) sidecar.delete()
        }
    }

    @JvmStatic
    @Throws(IOException::class)
    fun backup(path: File): Boolean {
        synchronized(AppDataManager::class.java) {
            dbInstance?.close()
            dbInstance = null
            val db = dbFile()
            if (!db.isFile) return false
            path.parentFile?.mkdirs()
            copyFileAtomically(db, path)
            return true
        }
    }

    /**
     * 安全恢复：来源不是有效 SQLite 文件直接拒绝、现有库原样不动；
     * 来源先完整暂存到同目录临时文件，再与现有库交换（现有库改名为
     * `<db>.pre-restore` 保留），最后实际打开验证；验证失败则隔离恢复进来的
     * 文件并回滚到恢复前的库，返回 false。
     */
    @JvmStatic
    @Throws(IOException::class)
    fun restore(path: File): Boolean {
        synchronized(AppDataManager::class.java) {
            if (!isSqliteFile(path)) {
                AppLog.e("AppDataManager restore rejected, not a sqlite file: ${path.absolutePath}")
                return false
            }
            dbInstance?.close()
            dbInstance = null
            val db = dbFile()
            val parent = requireNotNull(db.parentFile) { "database parent directory missing" }
            if (!parent.exists()) {
                parent.mkdirs()
            }
            val staged = File(parent, db.name + ".restore-tmp")
            copyFile(path, staged)
            val previous = File(parent, db.name + ".pre-restore")
            deleteSidecars(db)
            if (previous.exists()) previous.delete()
            val hadPrevious = db.isFile && db.renameTo(previous)
            if (db.exists() && !hadPrevious) {
                staged.delete()
                throw IOException("cannot set current database aside for restore: ${db.absolutePath}")
            }
            if (!staged.renameTo(db)) {
                // 暂存与目标同目录，改名失败基本只剩权限问题；把原库挪回来再抛。
                if (hadPrevious) previous.renameTo(db)
                staged.delete()
                throw IOException("cannot move restored database into place: ${db.absolutePath}")
            }
            return try {
                dbInstance = buildAndValidate(db)
                true
            } catch (e: Exception) {
                AppLog.e("AppDataManager", "restored database failed validation, rolling back", e)
                quarantine(db)
                if (hadPrevious && previous.renameTo(db)) {
                    // 回滚后的库下次 get() 时再打开（含其自身的兜底流程）
                } else if (hadPrevious) {
                    AppLog.e("AppDataManager rollback rename failed, previous database kept at ${previous.name}")
                }
                false
            }
        }
    }

    /** 先写同目录临时文件并落盘，再改名覆盖目标，避免半截文件冒充完整备份。 */
    private fun copyFileAtomically(source: File, dest: File) {
        val parent = dest.parentFile
        val tmp = if (parent != null) File(parent, dest.name + ".tmp") else File(dest.name + ".tmp")
        copyFile(source, tmp)
        if (dest.exists() && !dest.delete()) {
            tmp.delete()
            throw IOException("cannot replace ${dest.absolutePath}")
        }
        if (!tmp.renameTo(dest)) {
            tmp.delete()
            throw IOException("cannot move ${tmp.absolutePath} to ${dest.absolutePath}")
        }
    }

    private fun copyFile(source: File, dest: File) {
        FileInputStream(source).use { ins ->
            FileOutputStream(dest).use { os ->
                ins.copyTo(os, 64 * 1024)
                os.flush()
                os.channel.force(true)
            }
        }
    }
}
