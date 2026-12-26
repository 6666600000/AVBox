package com.github.avbox.osc.ui

import androidx.compose.runtime.Composable
import com.github.avbox.osc.util.TimeAgoUnit
import com.github.avbox.osc.util.timeAgoValueOf
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

/** 同步时间相对文案（第9/32条共用真源）：刚刚同步 /
 * N 分钟前同步 / …，分档复用 TimeAgo 口径。 */
@Composable
fun configSyncRelativeText(syncAtMs: Long, nowMs: Long): String {
    val ago = timeAgoValueOf(syncAtMs, nowMs)
    return when (ago.unit) {
        TimeAgoUnit.JustNow -> stringResource(Res.string.config_sync_just_now)
        TimeAgoUnit.Minutes -> stringResource(Res.string.config_sync_minutes, ago.value)
        TimeAgoUnit.Hours -> stringResource(Res.string.config_sync_hours, ago.value)
        TimeAgoUnit.Days -> stringResource(Res.string.config_sync_days, ago.value)
        TimeAgoUnit.Months -> stringResource(Res.string.config_sync_months, ago.value)
    }
}
