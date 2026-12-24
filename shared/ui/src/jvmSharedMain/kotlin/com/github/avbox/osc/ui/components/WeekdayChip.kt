package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import com.github.avbox.osc.ui.md3.Badge
import com.github.avbox.osc.ui.md3.BadgedBox
import com.github.avbox.osc.ui.md3.Text

val WeekdayRes = listOf(
    Res.string.weekday_mon,
    Res.string.weekday_tue,
    Res.string.weekday_wed,
    Res.string.weekday_thu,
    Res.string.weekday_fri,
    Res.string.weekday_sat,
    Res.string.weekday_sun,
)

fun formatReminderTime(hour: Int): String =
    hour.toString().padStart(2, '0') + ":00"

fun joinedDaysText(labels: List<String>, days: Set<Int>, separator: String): String =
    labels.filterIndexed { index, _ -> index in days }.joinToString(separator)

@Composable
fun WeekdayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int = 0,
    // 等宽窄格（追更 8 格/提醒 7 格）传 true 走
    // Md3Chip 紧凑档，防窄屏星期文字截断。
    compact: Boolean = false,
) {
    // 徽章拥挤修复：等宽窄格（8 格）里 BadgedBox 徽章探出
    // 右上会压邻格/被顶栏裁切。每格统一预留 top/end 8dp
    // 徽章位（无徽章格同高同宽对齐），调用方行距/顶距相应
    // 收 8dp 补偿，总高不变。Text 裸传吃 Badge 内部字阶。
    BadgedBox(
        modifier = modifier.padding(top = 8.dp, end = 8.dp),
        badge = {
            if (badgeCount > 0) {
                Badge {
                    Text(
                        // 计数上限同官方 example BadgeSection 的 99+。
                        text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                        maxLines = 1,
                    )
                }
            }
        },
    ) {
        Md3Chip(
            label = label,
            selected = selected,
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            compact = compact,
        )
    }
}
