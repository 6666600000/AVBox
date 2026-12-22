package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.github.avbox.osc.bean.SkipSegmentKind
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
fun SkipSettingSheet(state: PlayerUiState, actions: PlayerActions, onDismiss: () -> Unit) {
    PlayerDialog(onDismiss = onDismiss, alignment = Alignment.CenterEnd) {
        SheetPanel(
            width = playerDim(460f),
            modifier = Modifier.padding(end = playerDim(PlayerDims.VS_24)),
        ) {
            var autoSkip by remember { mutableStateOf(state.introSkip.enabled) }
            var notify by remember { mutableStateOf(state.introSkip.notify) }
            var startText by remember { mutableStateOf(state.timeStartText) }
            var endText by remember { mutableStateOf(state.timeEndText) }
            Spacer(Modifier.height(playerDim(PlayerDims.VS_12)))
            SheetHeaderRow(title = stringResource(Res.string.player_skip_setting))
            Spacer(Modifier.height(playerDim(PlayerDims.VS_5)))
            SkipSwitchRow(stringResource(Res.string.settings_auto_skip), autoSkip) {
                autoSkip = it
                actions.onAutoSkipToggled(it)
            }
            SkipSwitchRow(stringResource(Res.string.player_skip_notify), notify) {
                notify = it
                actions.onSkipNotifyToggled(it)
            }
            Text(
                text = skipDataText(state),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = playerTypeStyle(MaterialTheme.typography.bodyMedium, PlayerDims.TS_18),
                modifier = Modifier.padding(
                    horizontal = playerDim(PlayerDims.VS_30),
                    vertical = playerDim(PlayerDims.VS_5),
                ),
            )
            ParamsGroupDivider()
            Text(
                text = stringResource(Res.string.player_skip_manual),
                color = MaterialTheme.colorScheme.onSurface,
                style = playerTypeStyle(MaterialTheme.typography.bodyLarge, PlayerDims.TS_20),
                modifier = Modifier.padding(horizontal = playerDim(PlayerDims.VS_30)),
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
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = playerTypeStyle(MaterialTheme.typography.bodyMedium, PlayerDims.TS_18),
                modifier = Modifier.padding(
                    horizontal = playerDim(PlayerDims.VS_30),
                    vertical = playerDim(PlayerDims.VS_5),
                ),
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = playerDim(PlayerDims.VS_30)),
            ) {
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
            Spacer(Modifier.height(playerDim(PlayerDims.VS_12)))
        }
    }
}

@Composable
private fun SkipSwitchRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = playerDim(PlayerDims.VS_30)),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = playerTypeStyle(MaterialTheme.typography.bodyLarge, PlayerDims.TS_18),
        )
        Switch(checked = checked, onCheckedChange = onCheckedChange)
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
            .padding(horizontal = playerDim(PlayerDims.VS_30), vertical = playerDim(PlayerDims.VS_5)),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = playerTypeStyle(MaterialTheme.typography.bodyLarge, PlayerDims.TS_20),
            modifier = Modifier.width(playerDim(130f)),
        )
        SheetInput(
            value = value,
            onValueChange = onValueChange,
            hint = "00:00",
            modifier = Modifier.width(playerDim(140f)),
            onSubmit = onSubmit,
        )
        Spacer(Modifier.width(playerDim(PlayerDims.VS_10)))
        SheetTextAction(
            text = stringResource(Res.string.player_skip_set_current),
            fontSizeMm = PlayerDims.TS_18,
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
