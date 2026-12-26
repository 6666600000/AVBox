package com.github.avbox.osc.data

import com.github.avbox.osc.bean.VodInfo
import kotlinx.coroutines.flow.Flow

interface CollectRepository {

    fun currentCid(): String

    suspend fun isVodCollect(sourceKey: String?, vodId: String?): Boolean

    suspend fun allVodCollect(): List<VodCollect>

    fun observeAll(): Flow<List<VodCollect>>

    suspend fun insertVodCollect(sourceKey: String?, vodInfo: VodInfo)

    suspend fun deleteVodCollect(sourceKey: String?, vodInfo: VodInfo)

    suspend fun deleteVodCollect(id: Int)

    /** 按 id 批量删除并返回删前原始行快照（撤销用，含 cid/updateTime 原值）。 */
    suspend fun deleteVodCollectsWithSnapshot(ids: List<Int>): List<VodCollect>

    /** 写回快照；同 cid/源/片已有行则跳过（防窗口内重加成双份）。 */
    suspend fun restoreVodCollects(records: List<VodCollect>)

    suspend fun deleteVodCollectAll()
}

internal class RoomCollectRepository(
    private val collects: () -> VodCollectDao,
) : CollectRepository {

    override fun currentCid(): String = CurrentSubscription.cid()

    override suspend fun isVodCollect(sourceKey: String?, vodId: String?): Boolean {
        val record = collects().getVodCollect(CurrentSubscription.cid(), sourceKey, vodId)
        return record != null
    }

    override suspend fun allVodCollect(): List<VodCollect> = collects().getAll()

    override fun observeAll(): Flow<List<VodCollect>> = collects().observeAll()

    override suspend fun insertVodCollect(sourceKey: String?, vodInfo: VodInfo) {
        val cid = CurrentSubscription.cid()
        val dao = collects()
        if (dao.getVodCollect(cid, sourceKey, vodInfo.id) != null) {
            return
        }
        val record = VodCollect()
        record.cid = cid
        record.sourceKey = sourceKey
        record.vodId = vodInfo.id
        record.updateTime = System.currentTimeMillis()
        record.name = vodInfo.name
        record.pic = vodInfo.pic
        dao.insert(record)
    }

    override suspend fun deleteVodCollect(id: Int) {
        collects().delete(id)
    }

    override suspend fun deleteVodCollect(sourceKey: String?, vodInfo: VodInfo) {
        val dao = collects()
        val record = dao.getVodCollect(CurrentSubscription.cid(), sourceKey, vodInfo.id)
        if (record != null) {
            dao.delete(record)
        }
    }

    override suspend fun deleteVodCollectsWithSnapshot(ids: List<Int>): List<VodCollect> {
        val dao = collects()
        val snapshot = ArrayList<VodCollect>()
        ids.forEach { id ->
            val record = dao.getVodCollect(id)
            if (record != null) {
                snapshot.add(record)
                dao.delete(record)
            }
        }
        return snapshot
    }

    override suspend fun restoreVodCollects(records: List<VodCollect>) {
        val dao = collects()
        records.forEach { record ->
            if (dao.getVodCollect(record.cid, record.sourceKey, record.vodId) == null) {
                dao.insert(record)
            }
        }
    }

    override suspend fun deleteVodCollectAll() {
        collects().deleteAll()
    }
}
