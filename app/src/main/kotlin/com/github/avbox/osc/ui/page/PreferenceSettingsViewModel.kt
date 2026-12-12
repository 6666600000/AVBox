package com.github.avbox.osc.ui.page

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.avbox.osc.bean.LogVarRuntime
import com.github.avbox.osc.danmu.LogVarService
import com.github.avbox.osc.danmu.LogVarState
import com.github.avbox.osc.data.settings.DanmuSettingsStore
import com.github.avbox.osc.ui.settings.LogVarUiState
import com.github.avbox.osc.util.AppContextHolder
import kotlinx.coroutines.flow.combine
import com.github.avbox.osc.data.settings.PlaybackSettingsStore
import com.github.avbox.osc.data.settings.SearchSettingsStore
import com.github.avbox.osc.data.settings.UiSettingsStore
import com.github.avbox.osc.event.UiChange
import com.github.avbox.osc.event.UiEvents
import com.github.avbox.osc.ui.settings.DanmuSettingsActions
import com.github.avbox.osc.ui.settings.DanmuSettingsUi
import com.github.avbox.osc.ui.settings.PlaybackSettingsActions
import com.github.avbox.osc.ui.settings.PlaybackSettingsUi
import com.github.avbox.osc.ui.settings.SearchSettingsUi
import com.github.avbox.osc.ui.settings.UiSettingsActions
import com.github.avbox.osc.ui.settings.UiSettingsUi
import com.github.avbox.osc.ui.settings.danmuSettingsActions
import com.github.avbox.osc.ui.settings.playbackSettingsActions
import com.github.avbox.osc.ui.settings.toUi
import com.github.avbox.osc.ui.settings.uiSettingsActions
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class PreferenceSettingsViewModel : ViewModel() {

    val searchSettings: StateFlow<SearchSettingsUi> = SearchSettingsStore.state
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SearchSettingsStore.current.toUi())

    val uiSettings: StateFlow<UiSettingsUi> = UiSettingsStore.state
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, UiSettingsStore.current.toUi())

    val uiActions: UiSettingsActions = uiSettingsActions()

    val danmuSettings: StateFlow<DanmuSettingsUi> = combine(
        DanmuSettingsStore.state,
        LogVarService.state,
    ) { snapshot, logVarState ->
        snapshot.toUi().copy(
            localState = when (logVarState) {
                LogVarState.STOPPED -> LogVarUiState.STOPPED
                LogVarState.STARTING -> LogVarUiState.STARTING
                LogVarState.RUNNING -> LogVarUiState.RUNNING
                LogVarState.FAILED -> LogVarUiState.FAILED
            },
            localVersion = LogVarRuntime.VERSION,
            localEndpoint = LogVarRuntime.ENDPOINT,
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        DanmuSettingsStore.current.toUi().copy(
            localVersion = LogVarRuntime.VERSION,
            localEndpoint = LogVarRuntime.ENDPOINT,
        ),
    )

    val danmuActions: DanmuSettingsActions = danmuSettingsActions().copy(
        setLocalEnabled = { enabled ->
            DanmuSettingsStore.setLocalEnabled(enabled)
            if (enabled) {
                AppContextHolder.context()?.let { LogVarService.start(it) }
            } else {
                LogVarService.stop()
            }
        },
    )

    val playbackSettings: StateFlow<PlaybackSettingsUi> = PlaybackSettingsStore.state
        .map { it.toUi() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, PlaybackSettingsStore.current.toUi())

    val playbackActions: PlaybackSettingsActions = playbackSettingsActions()

    fun setSearchThreads(value: Int) = SearchSettingsStore.setSearchThreads(value)

    fun setHistoryMerge(value: Boolean) {
        SearchSettingsStore.setHistoryMerge(value)
        UiEvents.post(UiChange.HistoryChanged)
    }
}
