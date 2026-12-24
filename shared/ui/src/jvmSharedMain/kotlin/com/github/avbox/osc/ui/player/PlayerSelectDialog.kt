package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.github.avbox.osc.player.state.SelectDialogState

@Composable
fun PlayerSelectDialog(
    dialogState: SelectDialogState,
    onDismiss: () -> Unit,
) {
    PlayerDialog(
        onDismiss = onDismiss,
        title = dialogState.tip,
        panelWidth = PlayerPanelWidth.Compact,
    ) {
        val dismiss = LocalPlayerSheetDismiss.current
        PlayerSheetPanel(width = PlayerPanelWidth.Compact) {
            // 标题走官方 title 槽；横距/边缘纵距由官方
            // insideMargin 24dp 提供，不再自带 VS_30。
            // M2：选项换官方 CheckboxPreference 单选行
            // （勾选圈表选中，不再整行 primary 填充），
            // 行间无分隔/间距（官方分组行口径）。
            LazyColumn(
                Modifier.heightIn(max = playerDim(PlayerDims.VS_410)),
            ) {
                items(dialogState.items.size) { index ->
                    SheetSelectRow(
                        title = dialogState.items[index],
                        selected = index == dialogState.defaultIndex,
                        onClick = {
                            if (index != dialogState.defaultIndex) {
                                dialogState.onSelected(index)
                                dismiss()
                            }
                        },
                    )
                }
            }
        }
    }
}
