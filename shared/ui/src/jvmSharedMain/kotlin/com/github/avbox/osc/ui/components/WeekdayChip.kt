package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.BadgedBox
import top.yukonga.miuix.kmp.basic.Text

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
    // MiuixChip 紧凑档，防窄屏星期文字截断。
    compact: Boolean = false,
) {
    // 官方 BadgedBox 定位（徽章探出锚点右上），Text 裸传吃
    // Badge 内部合并字阶（example BadgeSection 同款）。
    BadgedBox(
        modifier = modifier,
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
        MiuixChip(
            label = label,
            selected = selected,
            onClick = onClick,
            modifier = Modifier.fillMaxWidth(),
            compact = compact,
        )
    }
}
