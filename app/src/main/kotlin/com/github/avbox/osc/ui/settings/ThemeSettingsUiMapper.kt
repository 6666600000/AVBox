package com.github.avbox.osc.ui.settings

import com.github.avbox.osc.data.settings.ThemeSettingsSnapshot
import com.github.avbox.osc.data.settings.ThemeSettingsStore
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.ui.theme.paletteStyleByName
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal fun ThemeSettingsSnapshot.toUi(): ThemeConfig = ThemeConfig(
    source = source,
    mode = mode,
    seedArgb = seedArgb,
    style = paletteStyleByName(styleName),
    pureBlack = pureBlack,
)

internal fun themeSettingsActions(): ThemeSettingsActions = ThemeSettingsActions(
    setSource = ThemeSettingsStore::setSource,
    setMode = ThemeSettingsStore::setMode,
    setSeed = ThemeSettingsStore::setSeed,
    setStyle = { ThemeSettingsStore.setStyle(it.name) },
    setPureBlack = ThemeSettingsStore::setPureBlack,
)

internal object ThemeSettingsFlows {

    val currentTheme: ThemeConfig get() = ThemeSettingsStore.current.toUi()

    val theme: Flow<ThemeConfig> = ThemeSettingsStore.state.map { it.toUi() }
}
