package com.github.avbox.osc.ui.settings

import com.github.avbox.osc.ui.DetailPlayEntryMode

data class UiSettingsUi(
    val navAnimationDisabled: Boolean,
    val navLiveHidden: Boolean,
    val navRecordsHidden: Boolean = false,
    val navFollowingHidden: Boolean = false,
    val defaultLoadLive: Boolean,
    val collectColumns: Int,
    val hideStatusBar: Boolean,
    val gestureControlDisabled: Boolean,
    val incognito: Boolean,
    val longPressSpeed: Int,
    val musicAutoOpenPage: Boolean,
    val detailPlayEntryMode: DetailPlayEntryMode,
    val dohIndex: Int,
    val playerIconSetCode: Int = 0,
)

data class UiSettingsActions(
    val setNavAnimationDisabled: (Boolean) -> Unit,
    val setNavLiveHidden: (Boolean) -> Unit,
    val setNavRecordsHidden: (Boolean) -> Unit = {},
    val setNavFollowingHidden: (Boolean) -> Unit = {},
    val setDefaultLoadLive: (Boolean) -> Unit,
    val setCollectColumns: (Int) -> Unit,
    val setHideStatusBar: (Boolean) -> Unit,
    val setGestureControlDisabled: (Boolean) -> Unit,
    val setIncognito: (Boolean) -> Unit,
    val setLongPressSpeed: (Int) -> Unit,
    val setMusicAutoOpenPage: (Boolean) -> Unit,
    val setDetailPlayEntryMode: (DetailPlayEntryMode) -> Unit,
    val setDohIndex: (Int) -> Unit,
    val setPlayerIconSetCode: (Int) -> Unit = {},
)
