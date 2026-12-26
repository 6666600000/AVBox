package com.github.avbox.osc.ui.page

import android.content.Context
import com.github.avbox.osc.R
import com.github.avbox.osc.api.ApiConfig
import com.github.avbox.osc.boot.AppBootstrap
import com.github.avbox.osc.data.CurrentSubscription
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.util.SubscribeList
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

private const val SWITCH_SUBSCRIBE_TIMEOUT_MS = 20_000L

/**
 * 跨源打开历史/收藏/追更：临时切到目标订阅打开详情，退出详情后恢复原订阅。
 * 切换前先落盘 pending 快照；打开失败（超时/Error/源不存在）、等待被取消都立即
 * 恢复原 cid 再跳搜索；进程被杀残留由冷启恢复。等 Ready 只认本次切换的
 * generation，不吃切换前的旧 Ready；期间被手动切换/更新的临时切换取代时
 * token 不再匹配，直接放弃，不跳详情/搜索也不回滚别人的切换。
 */
internal suspend fun reopenViaSubscription(
    context: Context,
    cid: String,
    sourceKey: String?,
    vodId: String?,
    name: String?,
    pic: String?,
    collect: Boolean = false,
    restoreCid: String? = null,
) {
    val effectiveRestoreCid = restoreCid?.takeIf { it.isNotEmpty() } ?: CurrentSubscription.cid()
    PlatformToast.show(context.getString(R.string.detail_switching_source))
    val temporary = AppBootstrap.beginTemporaryVodSwitch(cid, effectiveRestoreCid)
    if (temporary == null) {
        // pending 快照写盘失败：切过去也恢复不了，不切换直接搜索。
        context.jumpToSearch(name.orEmpty())
        return
    }
    val boot = try {
        awaitBoot(temporary.generation)
    } catch (cancelled: CancellationException) {
        AppBootstrap.restorePendingSubscription(temporary.token)
        throw cancelled
    }
    if (!AppBootstrap.hasPendingRestore(temporary.token)) return
    if (boot is AppBootstrap.Boot.Ready && ApiConfig.get().getSource(sourceKey) != null) {
        context.jumpToDetail(vodId, sourceKey, name, pic, collect, effectiveRestoreCid, temporary.token)
        return
    }
    val restoreGeneration = AppBootstrap.restorePendingSubscription(temporary.token)
    if (restoreGeneration != null) {
        awaitBoot(restoreGeneration)
        // 等恢复期间用户又手动切了订阅：不抢跳搜索。
        if (!AppBootstrap.isLatestGeneration(restoreGeneration)) return
    }
    context.jumpToSearch(name.orEmpty())
}

private suspend fun awaitBoot(generation: Long): AppBootstrap.Boot? =
    withTimeoutOrNull(SWITCH_SUBSCRIBE_TIMEOUT_MS) {
        AppBootstrap.state.first {
            (it is AppBootstrap.Boot.Ready && it.epoch == generation) ||
                (it is AppBootstrap.Boot.Error && it.epoch == generation)
        }
    }

/**
 * 记录类条目打开详情单真源（记录页三段 + 首页继续观看共用）：
 * 同订阅直达详情；跨订阅且目标订阅仍在列表时临时切换打开
 * （退出恢复）；订阅已不在列表则跳搜索找同名。
 */
internal fun openRecordDetail(
    context: Context,
    scope: CoroutineScope,
    cid: String?,
    sourceKey: String?,
    vodId: String?,
    name: String?,
    pic: String?,
    collect: Boolean = false,
) {
    val targetCid = cid.orEmpty()
    val currentCid = CurrentSubscription.cid()
    when {
        targetCid.isEmpty() || targetCid == currentCid ->
            context.jumpToDetail(vodId, sourceKey, name, pic, collect = collect)

        SubscribeList.vodUrls().contains(targetCid) ->
            scope.launch {
                reopenViaSubscription(
                    context = context,
                    cid = targetCid,
                    sourceKey = sourceKey,
                    vodId = vodId,
                    name = name,
                    pic = pic,
                    collect = collect,
                    restoreCid = currentCid,
                )
            }

        else -> context.jumpToSearch(name.orEmpty())
    }
}
