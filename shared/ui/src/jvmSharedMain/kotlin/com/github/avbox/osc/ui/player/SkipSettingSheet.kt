package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.bean.SkipSegmentKind
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme

@Composable
fun SkipSettingSheet(state: PlayerUiState, actions: PlayerActions, onDismiss: () -> Unit) {
    PlayerDialog(
        rightInLandscape = true,
        onDismiss = onDismiss,
        title = stringResource(Res.string.player_skip_setting),
        // 横屏总高临界超屏（手动行+键盘避让叠加更甚），
        // 宿主封顶纵滚，防上下行被裁。
        isScrollable = true,
    ) {
        SheetPanel(width = PlayerPanelWidth.Medium) {
            var autoSkip by remember { mutableStateOf(state.introSkip.enabled) }
            var notify by remember { mutableStateOf(state.introSkip.notify) }
            var startText by remember { mutableStateOf(state.timeStartText) }
            var endText by remember { mutableStateOf(state.timeEndText) }
            // M1：开关行换官方 SwitchPreference。
            SheetSwitchRow(
                title = stringResource(Res.string.settings_auto_skip),
                checked = autoSkip,
                onCheckedChange = {
                    autoSkip = it
                    actions.onAutoSkipToggled(it)
                },
            )
            SheetSwitchRow(
                title = stringResource(Res.string.player_skip_notify),
                checked = notify,
                onCheckedChange = {
                    notify = it
                    actions.onSkipNotifyToggled(it)
                },
            )
            Text(
                text = skipDataText(state),
                color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                style = playerTextStyle(PlayerDims.TS_18),
                modifier = Modifier.padding(vertical = playerDim(PlayerDims.VS_5)),
            )
            ParamsGroupDivider()
            Text(
                text = stringResource(Res.string.player_skip_manual),
                color = Md3Theme.colorScheme.onSurface,
                style = playerTextStyle(PlayerDims.TS_20),
                modifier = Modifier,
            )
            Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
            SkipManualRow(
                label = stringResource(Res.string.player_skip_manual_start),
                value = startText,
                onValueChange = { startText = it },
                onSubmit = { actions.onManualSkipInput(parseClock(startText), null) },
                onSetCurrent = {
                    actions.onTimeStartClicked()
                },
            )
            SkipManualRow(
                label = stringResource(Res.string.player_skip_manual_end),
                value = endText,
                onValueChange = { endText = it },
                onSubmit = { actions.onManualSkipInput(null, parseClock(endText)) },
                onSetCurrent = {
                    actions.onTimeEndClicked()
                },
            )
            Text(
                text = stringResource(Res.string.player_skip_manual_hint),
                color = Md3Theme.colorScheme.onSurfaceContainerVariant,
                style = playerTextStyle(PlayerDims.TS_18),
                modifier = Modifier.padding(vertical = playerDim(PlayerDims.VS_5)),
            )
            Row(Modifier.fillMaxWidth()) {
                SheetButton(
                    text = stringResource(Res.string.player_skip_manual_clear),
                    onClick = {
                        startText = ""
                        endText = ""
                        actions.onTimeResetClicked()
                    },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SkipManualRow(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onSetCurrent: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = playerDim(PlayerDims.VS_5)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // 紧凑档同 SheetButton 登记：标签列固定 72dp
        // （五字 13sp 约 65dp）、输入框吃剩余宽、「设为…」
        // 走 SheetTextAction 紧凑档同高 36dp。
        Text(
            text = label,
            color = Md3Theme.colorScheme.onSurface,
            style = Md3Theme.textStyles.footnote1,
            modifier = Modifier.width(72.dp),
        )
        SheetInput(
            value = value,
            onValueChange = onValueChange,
            hint = "00:00",
            modifier = Modifier.weight(1f),
            onSubmit = onSubmit,
            keyboardType = androidx.compose.ui.text.input.KeyboardType.Number,
            imeAction = androidx.compose.ui.text.input.ImeAction.Done,
        )
        Spacer(Modifier.width(8.dp))
        SheetTextAction(
            text = stringResource(Res.string.player_skip_set_current),
            onClick = onSetCurrent,
        )
    }
}

@Composable
private fun skipDataText(state: PlayerUiState): String {
    val parts = mutableListOf<String>()
    state.introSkip.segments.firstOrNull { it.kind == SkipSegmentKind.INTRO }?.let {
        parts += stringResource(
            Res.string.player_skip_data_intro,
            clockText(it.startMs),
            clockText(it.endMs),
        ) + estimatedSuffix(it.estimated)
    }
    state.introSkip.segments.firstOrNull { it.kind == SkipSegmentKind.OUTRO }?.let {
        parts += stringResource(Res.string.player_skip_data_outro, clockText(it.startMs)) +
            estimatedSuffix(it.estimated)
    }
    if (parts.isEmpty()) return stringResource(Res.string.player_skip_data_none)
    return stringResource(Res.string.player_skip_data_got, parts.joinToString(" · "))
}

@Composable
private fun estimatedSuffix(estimated: Boolean): String =
    if (estimated) stringResource(Res.string.player_skip_data_estimated) else ""

private fun clockText(ms: Long): String {
    val total = (ms / 1000).coerceAtLeast(0)
    val minutes = total / 60
    val seconds = total % 60
    return "${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}"
}

private fun parseClock(text: String): Int? {
    val trimmed = text.trim()
    if (trimmed.isEmpty()) return 0
    val parts = trimmed.split(":")
    val numbers = parts.map { it.trim().toIntOrNull() ?: return null }
    return when (numbers.size) {
        1 -> numbers[0]
        2 -> numbers[0] * 60 + numbers[1]
        3 -> numbers[0] * 3600 + numbers[1] * 60 + numbers[2]
        else -> null
    }
}
