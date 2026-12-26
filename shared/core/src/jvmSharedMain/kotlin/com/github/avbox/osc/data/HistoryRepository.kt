package com.github.avbox.osc.data

import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.data.settings.SearchSettingsStore
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.util.HistoryHelper
import com.github.avbox.osc.util.HistoryMerge
import com.github.avbox.osc.util.AppLog
import com.google.gson.ExclusionStrategy
import com.google.gson.FieldAttributes
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface HistoryRepository {

    suspend fun getVodInfo(sourceKey: String, vodId: String): VodInfo?

    fun observeVodRecords(cid: String?, limit: Int): Flow<List<VodInfo>>

    fun observeAllVodRecords(limit: Int): Flow<List<VodInfo>>

    suspend fun getVodInfoByTitle(name: String?): VodInfo?

    suspend fun sweepDuplicates()

    suspend fun insertVodRecord(sourceKey: String, vodInfo: VodInfo)

    suspend fun touchVodRecord(sourceKey: String, vodId: String): Boolean

    suspend fun deleteVodRecord(sourceKey: String?, vodInfo: VodInfo)

    /**
     * 批量删除并返回删前原始行快照（撤销用）：快照含
     * cid/updateTime/dataJson 原值，[restoreVodRecords]
     * 写回后排序与日期分组与删前一致，不走 insert 的
     * 当前订阅/当前时间口径。
     */
    suspend fun deleteVodRecordsWithSnapshot(list: List<VodInfo>): List<VodRecord>

    /** 写回 [deleteVodRecordsWithSnapshot] 快照；同 cid/源/片已有行则跳过（防窗口内重加成双份）。 */
    suspend fun restoreVodRecords(records: List<VodRecord>)

    suspend fun deleteVodRecordAll()

    suspend fun bindEmptyCid(cid: String?)
}

internal class RoomHistoryRepository(
    private val records: () -> VodRecordDao,
) : HistoryRepository {

    private val vodInfoStrategy: ExclusionStrategy = object : ExclusionStrategy {
        override fun shouldSkipField(field: FieldAttributes): Boolean {
            if (field.declaringClass == VodInfo::class.java && field.name == "seriesFlags") {
                return true
            }
            if (field.declaringClass == VodInfo::class.java && field.name == "seriesMap") {
                return true
            }
            if (field.declaringClass == VodInfo::class.java && field.name == "updateTime") {
                return true
            }
            return false
        }

        override fun shouldSkipClass(clazz: Class<*>): Boolean = false
    }

    private fun vodInfoGson(): Gson =
        GsonBuilder().addSerializationExclusionStrategy(vodInfoStrategy).create()

    private fun vodInfoType(): Type = object : TypeToken<VodInfo>() {}.type

    override suspend fun getVodInfo(sourceKey: String, vodId: String): VodInfo? {
        val record = records().getVodRecord(CurrentSubscription.cid(), sourceKey, vodId)
        try {
            if (record != null && !record.dataJson.isNullOrEmpty()) {
                val vodInfo = vodInfoGson().fromJson<VodInfo>(record.dataJson, vodInfoType())
                if (vodInfo.name == null) return null
                return vodInfo
            }
        } catch (e: Exception) {
            AppLog.e("RoomHistoryRepository", e)
        }
        return null
    }

    override fun observeVodRecords(cid: String?, limit: Int): Flow<List<VodInfo>> =
        records().observeAll(cid).map { recordList ->
            recordList.take(limit).mapNotNull { parseRecord(it) }
        }

    override fun observeAllVodRecords(limit: Int): Flow<List<VodInfo>> =
        records().observeAllAny().map { recordList ->
            val parsed = recordList.mapNotNull { parseRecord(it) }
            HistoryMerge.dedupe(parsed) { it.name }.first.take(limit)
        }

    override suspend fun getVodInfoByTitle(name: String?): VodInfo? {
        if (name.isNullOrBlank()) return null
        return records().getAllAny(Int.MAX_VALUE)
            .mapNotNull { parseRecord(it) }
            .firstOrNull { HistoryMerge.isSameTitle(it.name, name) }
    }

    private fun parseRecord(record: VodRecord): VodInfo? {
        try {
            if (!record.dataJson.isNullOrEmpty()) {
                val parsed = vodInfoGson().fromJson<VodInfo>(record.dataJson, vodInfoType())
                if (parsed.name != null) {
                    return parsed.copy(sourceKey = record.sourceKey, updateTime = record.updateTime, cid = record.cid)
                }
            }
        } catch (e: Exception) {
            AppLog.e("RoomHistoryRepository", e)
        }
        return null
    }

    override suspend fun sweepDuplicates() {
        if (!SearchSettingsStore.current.historyMerge) return
        val dao = records()
        val all = dao.getAllAny(Int.MAX_VALUE).mapNotNull { parseRecord(it) }
        if (all.isEmpty()) return
        val (_, dropped) = HistoryMerge.dedupe(all) { it.name }
        if (dropped.isEmpty()) return
        dropped.forEach { info ->
            dao.getVodRecord(info.cid, info.sourceKey, info.id)?.let { dao.delete(it) }
        }
    }

    override suspend fun insertVodRecord(sourceKey: String, vodInfo: VodInfo) {
        if (UiSettingsStore.current.incognito) return
        val cid = CurrentSubscription.cid()
        val dao = records()
        val record = dao.getVodRecord(cid, sourceKey, vodInfo.id) ?: VodRecord()
        record.cid = cid
        record.sourceKey = sourceKey
        record.vodId = vodInfo.id
        record.updateTime = System.currentTimeMillis()
        record.dataJson = vodInfoGson().toJson(vodInfo)
        dao.insert(record)
        val hisNum = HistoryHelper.getHisNum(SearchSettingsStore.current.historyNumIndex)
        if (dao.getCount(cid) > hisNum) {
            dao.reserver(cid, hisNum)
        }
    }

    override suspend fun touchVodRecord(sourceKey: String, vodId: String): Boolean {
        if (UiSettingsStore.current.incognito) return false
        return records().touch(CurrentSubscription.cid(), sourceKey, vodId, System.currentTimeMillis()) > 0
    }

    override suspend fun deleteVodRecord(sourceKey: String?, vodInfo: VodInfo) {
        val dao = records()
        val record = dao.getVodRecord(vodInfo.cid ?: CurrentSubscription.cid(), sourceKey, vodInfo.id)
        if (record != null) {
            dao.delete(record)
        }
    }

    override suspend fun deleteVodRecordsWithSnapshot(list: List<VodInfo>): List<VodRecord> {
        val dao = records()
        val snapshot = ArrayList<VodRecord>()
        list.forEach { item ->
            val record = dao.getVodRecord(
                item.cid ?: CurrentSubscription.cid(),
                item.sourceKey,
                item.id,
            )
            if (record != null) {
                snapshot.add(record)
                dao.delete(record)
            }
        }
        return snapshot
    }

    override suspend fun restoreVodRecords(records: List<VodRecord>) {
        val dao = records()
        records.forEach { record ->
            if (dao.getVodRecord(record.cid, record.sourceKey, record.vodId) == null) {
                dao.insert(record)
            }
        }
    }

    override suspend fun deleteVodRecordAll() {
        records().deleteAllAny()
    }

    override suspend fun bindEmptyCid(cid: String?) {
        if (cid.isNullOrEmpty()) return
        records().bindEmptyCid(cid)
    }
}
