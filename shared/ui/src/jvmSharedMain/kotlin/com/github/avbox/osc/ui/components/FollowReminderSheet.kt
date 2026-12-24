package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.BasicComponent
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.SmallTitle
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter


@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FollowReminderSheet(
    initialDays: Set<Int>,
    initialHour: Int,
    onDismissRequest: () -> Unit,
    onSave: (days: Set<Int>, hour: Int) -> Unit,
) {
    var selectedDays by rememberSaveable { mutableStateOf(initialDays) }
    var selectedHour by rememberSaveable { mutableStateOf(initialHour) }
    var timePickerOpen by rememberSaveable { mutableStateOf(false) }

    val chevronRotation by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (timePickerOpen) 90f else 0f,
        animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion.defaultSpatial(),
        label = "reminderChevron",
    )
    val separator = stringResource(Res.string.follow_days_separator)
    val timeText = formatReminderTime(selectedHour)
    val dayLabels = WeekdayRes.map { stringResource(it) }
    val daysText = joinedDaysText(dayLabels, selectedDays, separator)

    // 高度内容自适应：不再固定 0.6 屏高，短内容收拢、
    // 长内容由宿主滚动区封顶（官方 Md3BottomSheet 上限）。
    // 容器色不覆写，走宿主官方画布/玻璃材质。
    AVBoxBottomSheet(
        onDismissRequest = onDismissRequest,
        title = stringResource(Res.string.follow_settings_title),
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        ReminderSectionTitle(titleRes = Res.string.follow_update_day)
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 16.dp, end = 0.dp),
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
                    compact = true,
                )
            }
        }

        ReminderSectionTitle(titleRes = Res.string.follow_reminder_time)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
        ) {
            // 玻璃抽屉内分组卡走 Card tonal 档（批 4 合并）
            // （20dp 圆角、半透明填充；不透明回退时宿主经
            // LocalSheetOpaqueCards 给 surfaceContainer），
            // 不再普通 Card + 自压容器色。
            Card(
                modifier = Modifier.fillMaxWidth(),
                insideMargin = CardDefaults.TonalInsideMargin,
                colors = CardDefaults.tonalColors(),
                showIndication = true,
                onClick = { timePickerOpen = !timePickerOpen },
            ) {
                BasicComponent(
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.Schedule),
                            contentDescription = null,
                            tint = Md3Theme.colorScheme.onSurfaceVariantActions,
                        )
                    },
                    endActions = {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.ChevronForward),
                            contentDescription = null,
                            tint = Md3Theme.colorScheme.onSurfaceVariantActions,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(chevronRotation),
                        )
                    },
                    onClick = { timePickerOpen = !timePickerOpen },
                ) {
                    Text(
                        text = timeText,
                        style = Md3Theme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        color = Md3Theme.colorScheme.onSurfaceContainer,
                    )
                }
            }
        }
        // MD3 TimePicker（原生 material3，24 小时制）：
        // 点时间行展开，确定才落草稿小时，取消收起不改。
        androidx.compose.animation.AnimatedVisibility(
            visible = timePickerOpen,
            enter = androidx.compose.animation.expandVertically(
                animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion
                    .defaultSpatial(),
            ) + androidx.compose.animation.fadeIn(
                animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion
                    .defaultEffects(),
            ),
            exit = androidx.compose.animation.shrinkVertically(
                animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion
                    .fastSpatial(),
            ) + androidx.compose.animation.fadeOut(
                animationSpec = com.github.avbox.osc.ui.md3host.Md3Motion
                    .fastEffects(),
            ),
        ) {
            val timePickerState = androidx.compose.material3.rememberTimePickerState(
                initialHour = selectedHour,
                initialMinute = 0,
                is24Hour = true,
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                androidx.compose.material3.TimePicker(state = timePickerState)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    com.github.avbox.osc.ui.md3.TextButton(
                        text = stringResource(Res.string.common_cancel),
                        onClick = { timePickerOpen = false },
                    )
                    com.github.avbox.osc.ui.md3.TextButton(
                        text = stringResource(Res.string.common_confirm),
                        onClick = {
                            selectedHour = timePickerState.hour
                            timePickerOpen = false
                        },
                    )
                }
            }
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
            insideMargin = CardDefaults.TonalInsideMargin,
            colors = CardDefaults.tonalColors(),
        ) {
            BasicComponent(
                startAction = {
                    Icon(
                        painter = rememberSymbolPainter(Md3Icons.Symbol.Weeks),
                        contentDescription = null,
                        tint = Md3Theme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                },
            ) {
                Text(
                    text = stringResource(Res.string.follow_summary, daysText, timeText),
                    style = Md3Theme.textStyles.body1,
                    color = Md3Theme.colorScheme.onSurfaceContainer,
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
                .padding(top = 16.dp, bottom = 24.dp),
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(stringResource(Res.string.follow_save_settings))
        }
    }
}

@Composable
private fun ReminderSectionTitle(titleRes: StringResource) {
    // 文字列对齐官方 28dp：宿主 insideMargin 12 + 标题
    // 内距 16，与 tonal 卡内 BasicComponent 文字列同列。
    SmallTitle(
        text = stringResource(titleRes),
        insideMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
    )
}
