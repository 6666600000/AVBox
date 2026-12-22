package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val ReminderHours = 0..23

private val HourMenuMaxHeight = 280.dp

@Composable
fun FollowReminderSheet(
    initialDays: Set<Int>,
    initialHour: Int,
    onDismissRequest: () -> Unit,
    onSave: (days: Set<Int>, hour: Int) -> Unit,
) {
    var selectedDays by rememberSaveable { mutableStateOf(initialDays) }
    var selectedHour by rememberSaveable { mutableStateOf(initialHour) }
    var timeMenuOpen by rememberSaveable { mutableStateOf(false) }

    val separator = stringResource(Res.string.follow_days_separator)
    val timeText = formatReminderTime(selectedHour)
    val hourOptions = remember { ReminderHours.map { formatReminderTime(it) } }
    val dayLabels = WeekdayRes.map { stringResource(it) }
    val daysText = joinedDaysText(dayLabels, selectedDays, separator)

    AVBoxBottomSheet(
        onDismissRequest = onDismissRequest,
        title = null,
        modifier = Modifier.fillMaxHeight(SheetHeightFraction),
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        ReminderSectionTitle(titleRes = Res.string.follow_update_day)
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            WeekdayRes.forEachIndexed { index, nameRes ->
                WeekdayChip(
                    label = stringResource(nameRes),
                    selected = index in selectedDays,
                    onClick = {
                        selectedDays = if (index in selectedDays) {
                            if (selectedDays.size > 1) selectedDays - index else selectedDays
                        } else {
                            selectedDays + index
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        ReminderGroupDivider()
        ReminderSectionTitle(titleRes = Res.string.follow_reminder_time)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Surface(
                onClick = { timeMenuOpen = true },
                shape = RoundedCornerShape(16.dp),
                color = MiuixTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp),
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Schedule),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                        modifier = Modifier.size(22.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = timeText,
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.ChevronForward),
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                        modifier = Modifier
                            .size(22.dp)
                            .rotate(if (timeMenuOpen) 90f else 0f),
                    )
                }
            }
            Box(modifier = Modifier.align(Alignment.BottomEnd)) {
                AVBoxOptionMenu(
                    expanded = timeMenuOpen,
                    options = hourOptions,
                    selectedIndex = selectedHour,
                    onSelect = { index ->
                        timeMenuOpen = false
                        selectedHour = index
                    },
                    onDismissRequest = { timeMenuOpen = false },
                    modifier = Modifier.heightIn(max = HourMenuMaxHeight),
                )
            }
        }

        ReminderGroupDivider()
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MiuixTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Weeks),
                    contentDescription = null,
                    tint = MiuixTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(Res.string.follow_summary, daysText, timeText),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurface,
                )
            }
        }

        Button(
            onClick = {
                onSave(selectedDays, selectedHour)
                dismissAnimated()
            },
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 24.dp),
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(stringResource(Res.string.follow_save_settings))
        }
    }
}

@Composable
private fun ReminderSectionTitle(titleRes: StringResource) {
    Text(
        text = stringResource(titleRes),
        style = MiuixTheme.textStyles.headline1,
        color = MiuixTheme.colorScheme.onSurface,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 16.dp),
    )
}

@Composable
private fun ReminderGroupDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
        thickness = 1.dp,
        color = MiuixTheme.colorScheme.dividerLine,
    )
}
