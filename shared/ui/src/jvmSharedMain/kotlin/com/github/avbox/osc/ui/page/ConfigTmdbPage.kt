package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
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
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons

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
                TmdbTextField(
                    topPadding = CardContentPadding,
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
                TmdbTextField(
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
                TmdbTextField(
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
                    TmdbTestButton(
                        text = stringResource(
                            if (testing == TmdbTest.Api) Res.string.tmdb_test_running else Res.string.tmdb_test_api,
                        ),
                        onClick = actions.testApi,
                        loading = testing == TmdbTest.Api,
                        enabled = tmdbEnabled && testing == TmdbTest.None,
                        modifier = Modifier.weight(1f),
                    )
                    TmdbTestButton(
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

/**
 * TMDB 输入框：走共享 SettingsTextFieldRow 真源（去指示线/
 * 聚焦描边/r16），卡面灰上取 surface 白面（深 #0C0C0C 凹面）。
 */
@Composable
private fun TmdbTextField(
    label: String,
    topPadding: androidx.compose.ui.unit.Dp = TestButtonSpacing,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String? = null,
    errorText: String? = null,
    masked: Boolean = false,
    clearable: Boolean = false,
    uriKeyboard: Boolean = false,
    enabled: Boolean = true,
    onFocusLost: () -> Unit = {},
) {
    SettingsTextFieldRow(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.padding(
            start = CardContentPadding,
            end = CardContentPadding,
            top = topPadding,
        ),
        placeholder = placeholder,
        errorText = errorText,
        enabled = enabled,
        masked = masked,
        clearable = clearable,
        containerColor = Md3Theme.colorScheme.surface,
        keyboardType = if (uriKeyboard) KeyboardType.Uri else null,
        onFocusLost = onFocusLost,
    )
}

/**
 * 测试钮（设置27条㉑）：运行中保持本钮容器色（primary/
 * tonal 不因 disabled 变灰）+ 18dp spinner；另一钮与总关
 * 时仍走正常禁用灰。一 filled 一 tonal，不再双 primary。
 */
@Composable
private fun TmdbTestButton(
    text: String,
    onClick: () -> Unit,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
) {
    val scheme = Md3Theme.colorScheme
    val container = if (primary) scheme.primary else scheme.secondaryContainer
    val content = if (primary) scheme.onPrimary else scheme.onSecondaryContainer
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = if (loading) {
            // 运行钮 disabled 槽位回填本色，防变灰误读为不可用。
            ButtonDefaults.buttonColors(
                color = container,
                disabledColor = container,
                contentColor = content,
                disabledContentColor = content,
            )
        } else if (primary) {
            ButtonDefaults.buttonColorsPrimary()
        } else {
            ButtonDefaults.buttonColors(
                color = container,
                contentColor = content,
            )
        },
    ) {
        if (loading) {
            com.github.avbox.osc.ui.md3.LoadingIndicator(
                modifier = Modifier.size(18.dp),
                color = content,
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = Md3Theme.textStyles.labelLarge)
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
        inlineTitle = true,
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
