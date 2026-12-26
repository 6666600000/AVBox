package com.github.avbox.osc.ui

import com.github.avbox.osc.player.PlayerKernelView

internal class LivePageActions(
    val onRetryLoad: () -> Unit,
    val onPasswordConfirm: (String) -> Unit,
    val onPasswordDismiss: () -> Unit,
    val onOpenConfigMenu: () -> Unit,
    val onSwitchLiveConfig: (Int) -> Unit,
    val onOpenConfigManage: () -> Unit,
)

internal class LivePlayerActions(
    val videoView: () -> PlayerKernelView?,
    val onExitFullscreen: () -> Unit,
    val onEnterFullscreen: () -> Unit,
    val onEpgSheetOpen: () -> Unit,
    val onSettingsSheetOpen: () -> Unit,
    val onTimeshiftSeek: (Float) -> Unit,
    val onTimeshiftTogglePlay: () -> Unit,
)

internal class LiveEpgActions(
    val onDismiss: () -> Unit,
    val onRowClicked: (Int) -> Boolean,
)

internal class LiveChannelListActions(
    val onSelectGroupFilter: (Int?) -> Unit,
    val onSelectChannel: (Int, Int) -> Unit,
)

internal class LiveSettingsActions(
    val onDismiss: () -> Unit,
    val onItemClick: (Int, Int) -> Unit,
    val onItemLongClick: (Int) -> Unit,
)

internal class LivePlayActions(
    val page: LivePageActions,
    val player: LivePlayerActions,
    val epg: LiveEpgActions,
    val list: LiveChannelListActions,
    val settings: LiveSettingsActions,
)
