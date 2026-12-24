package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.SettingsTextFieldRow
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.LoadingButton

private val SectionSpacing = 16.dp

private val CardContentPadding = 16.dp

private val TestButtonSpacing = 12.dp

@Composable
fun ConfigTmdbScreen(
    state: ConfigTmdbState,
    actions: ConfigTmdbActions,
    testing: TmdbTest,
    modifier: Modifier = Modifier,
) {
    val listState = rememberScrollState()
    // TMDB 总关的下游（海报样式/API 三字段/测试钮）一并禁用
    // （设置27条⑤）；播放组与详情页样式不依赖 TMDB 开关，
    // 总关时仍可调。
    val tmdbEnabled = state.enabled
    Column(
        modifier = modifier
            .fillMaxSize()
            .settingsPageScroll(listState, PaddingValues(top = 16.dp, bottom = 16.dp))
            .padding(top = 16.dp, bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        // 播放/TMDB 两组带标题拆分（设置27条⑱）：片头片尾/
        // 去广告属播放行为，不再与 TMDB 开关混在一组无标题卡。
        SettingsGroup(title = stringResource(Res.string.settings_group_play_behavior)) {
            SettingsCard(SettingsCardPosition.FIRST) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.settings_auto_skip),
                    subtitle = stringResource(Res.string.settings_auto_skip_subtitle),
                    checked = state.autoSkip,
                    onCheckedChange = actions.setAutoSkip,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.player_skip_notify),
                    checked = state.skipNotify,
                    onCheckedChange = actions.setSkipNotify,
                )
            }
            SettingsCard(SettingsCardPosition.LAST) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.settings_hls_adblock),
                    subtitle = if (state.hlsAdblockBlocked > 0) {
                        stringResource(
                            Res.string.settings_hls_adblock_subtitle_blocked,
                            state.hlsAdblockBlocked,
                        )
                    } else {
                        stringResource(Res.string.settings_hls_adblock_subtitle)
                    },
                    checked = state.hlsAdblock,
                    onCheckedChange = actions.setHlsAdblock,
                )
            }
        }
        SettingsGroup(title = stringResource(Res.string.common_tmdb)) {
            SettingsCard(SettingsCardPosition.FIRST) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.tmdb_enable),
                    // 原 on/off 两张 drawable 无对应 Symbol 开关态，统一 Movie，状态由开关本身表达。
                    checked = state.enabled,
                    onCheckedChange = actions.setEnabled,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsOptionMenuRow(
                    title = stringResource(Res.string.tmdb_poster_style),
                    valueText = stringResource(state.posterStyle.labelRes()),
                    options = TmdbPosterStyle.entries.map { stringResource(it.labelRes()) },
                    selectedIndex = state.posterStyle.ordinal,
                    onSelect = { index -> actions.setPosterStyle(TmdbPosterStyle.of(index)) },
                    enabled = tmdbEnabled,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                // 详情页样式是界面偏好、非 TMDB 下游，总关不禁用。
                SettingsOptionMenuRow(
                    title = stringResource(Res.string.detail_style),
                    valueText = stringResource(state.detailStyle.labelRes()),
                    options = DetailStyleOption.entries.map { stringResource(it.labelRes()) },
                    selectedIndex = state.detailStyle.ordinal,
                    onSelect = { index -> actions.setDetailStyle(DetailStyleOption.of(index)) },
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                // 卡面灰上白面凹面（设置27条⑲⑳）：容器色
                // surface，其余走统一输入框封装。
                SettingsTextFieldRow(
                    modifier = Modifier.padding(
                        start = CardContentPadding,
                        end = CardContentPadding,
                        top = CardContentPadding,
                    ),
                    containerColor = Md3Theme.colorScheme.surface,
                    label = stringResource(Res.string.tmdb_api_key),
                    value = state.apiKey,
                    onValueChange = actions.setApiKey,
                    placeholder = stringResource(Res.string.tmdb_api_key_public_hint),
                    masked = true,
                    clearable = true,
                    enabled = tmdbEnabled,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsTextFieldRow(
                    modifier = Modifier.padding(
                        start = CardContentPadding,
                        end = CardContentPadding,
                        top = TestButtonSpacing,
                    ),
                    containerColor = Md3Theme.colorScheme.surface,
                    label = stringResource(Res.string.tmdb_api_base),
                    value = state.apiBase,
                    onValueChange = actions.setApiBase,
                    placeholder = stringResource(Res.string.tmdb_field_optional),
                    errorText = if (state.apiBaseError) {
                        stringResource(Res.string.tmdb_api_base_invalid)
                    } else {
                        null
                    },
                    clearable = true,
                    uriKeyboard = true,
                    enabled = tmdbEnabled,
                    onFocusLost = actions.commitApiBase,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsTextFieldRow(
                    modifier = Modifier.padding(
                        start = CardContentPadding,
                        end = CardContentPadding,
                        top = TestButtonSpacing,
                    ),
                    containerColor = Md3Theme.colorScheme.surface,
                    label = stringResource(Res.string.tmdb_image_base),
                    value = state.imageBase,
                    onValueChange = actions.setImageBase,
                    placeholder = stringResource(Res.string.tmdb_field_optional),
                    errorText = if (state.imageBaseError) {
                        stringResource(Res.string.tmdb_api_base_invalid)
                    } else {
                        null
                    },
                    clearable = true,
                    uriKeyboard = true,
                    enabled = tmdbEnabled,
                    onFocusLost = actions.commitImageBase,
                )
            }
            SettingsCard(SettingsCardPosition.LAST) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = CardContentPadding,
                            end = CardContentPadding,
                            top = TestButtonSpacing,
                            bottom = CardContentPadding,
                        ),
                    horizontalArrangement = Arrangement.spacedBy(TestButtonSpacing),
                ) {
                    LoadingButton(
                        text = stringResource(
                            if (testing == TmdbTest.Api) Res.string.tmdb_test_running else Res.string.tmdb_test_api,
                        ),
                        onClick = actions.testApi,
                        loading = testing == TmdbTest.Api,
                        enabled = tmdbEnabled && testing == TmdbTest.None,
                        modifier = Modifier.weight(1f),
                    )
                    LoadingButton(
                        text = stringResource(
                            if (testing == TmdbTest.Image) Res.string.tmdb_test_running else Res.string.tmdb_test_image,
                        ),
                        onClick = actions.testImage,
                        loading = testing == TmdbTest.Image,
                        enabled = tmdbEnabled && testing == TmdbTest.None,
                        primary = false,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}
@Composable
fun TmdbSettingsScreen(
    state: ConfigTmdbState,
    actions: ConfigTmdbActions,
    testing: TmdbTest,
    onNavigateBack: () -> Unit,
) {
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_tmdb_title),
        navigationIcon = {
            TopBarActionBox(
                Md3Icons.Symbol.Back,
                stringResource(Res.string.common_back),
                onClick = onNavigateBack,
            )
        },
    ) { topPad, _ ->
        ConfigTmdbScreen(
            state = state,
            actions = actions,
            testing = testing,
            modifier = Modifier.padding(top = topPad),
        )
    }
}
