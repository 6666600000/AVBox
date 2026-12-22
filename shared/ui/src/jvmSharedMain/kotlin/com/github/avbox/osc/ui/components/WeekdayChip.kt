package com.github.avbox.osc.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import top.yukonga.miuix.kmp.basic.Badge
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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
    todayOutline: Boolean = false,
) {
    val colors = MiuixTheme.colorScheme
    Box(modifier = modifier) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            // 官方 primary 选中语言（DropdownDefaults 选中：容器不变、
            // 文字/指示 primary），不做 primary 蓝填充；选中描边 primary。
            color = if (selected) colors.surfaceContainer else colors.surfaceContainerHigh,
            contentColor = if (selected) colors.primary else colors.onSurface,
            border = if (selected || todayOutline) BorderStroke(1.dp, colors.primary) else null,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = label,
                style = MiuixTheme.textStyles.body2,
                color = if (selected) colors.primary else colors.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
            )
        }
        if (badgeCount > 0) {
            Badge(modifier = Modifier.align(Alignment.TopEnd)) {
                Text(
                    text = if (badgeCount > 9) "9+" else badgeCount.toString(),
                    style = MiuixTheme.textStyles.footnote2,
                    maxLines = 1,
                )
            }
        }
    }
}
