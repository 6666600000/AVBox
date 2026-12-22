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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.components.SettingsTextFieldRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import top.yukonga.miuix.kmp.basic.ProgressIndicatorDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

private val SectionSpacing = 12.dp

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
    Column(
        modifier = modifier
            .fillMaxSize()
            .settingsPageScroll(listState, PaddingValues(top = 12.dp, bottom = 12.dp))
            .padding(top = 12.dp, bottom = 12.dp),
        verticalArrangement = Arrangement.spacedBy(SectionSpacing),
    ) {
        SettingsGroup(title = null) {
            SettingsCard(SettingsCardPosition.FIRST) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.tmdb_enable),
                    // 原 on/off 两张 drawable 无对应 Symbol 开关态，统一 Movie，状态由开关本身表达。
                    leadingIcon = MiuixIcons.Symbol.Movie,
                    checked = state.enabled,
                    onCheckedChange = actions.setEnabled,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.settings_auto_skip),
                    subtitle = stringResource(Res.string.settings_auto_skip_subtitle),
                    leadingIcon = MiuixIcons.Symbol.JumpNext,
                    checked = state.autoSkip,
                    onCheckedChange = actions.setAutoSkip,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsSwitchRow(
                    title = stringResource(Res.string.player_skip_notify),
                    leadingIcon = MiuixIcons.Symbol.JumpNext,
                    checked = state.skipNotify,
                    onCheckedChange = actions.setSkipNotify,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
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
                    leadingIcon = MiuixIcons.Symbol.JumpNext,
                    checked = state.hlsAdblock,
                    onCheckedChange = actions.setHlsAdblock,
                )
            }
            SettingsCard(SettingsCardPosition.MIDDLE) {
                SettingsOptionMenuRow(
                    title = stringResource(Res.string.tmdb_poster_style),
                    leadingIcon = MiuixIcons.Symbol.Image,
                    valueText = stringResource(state.posterStyle.labelRes()),
                    options = TmdbPosterStyle.entries.map { stringResource(it.labelRes()) },
                    selectedIndex = state.posterStyle.ordinal,
                    onSelect = { index -> actions.setPosterStyle(TmdbPosterStyle.of(index)) },
                )
            }
            SettingsCard(SettingsCardPosition.LAST) {
                SettingsOptionMenuRow(
                    title = stringResource(Res.string.detail_style),
                    leadingIcon = MiuixIcons.Symbol.Image,
                    valueText = stringResource(state.detailStyle.labelRes()),
                    options = DetailStyleOption.entries.map { stringResource(it.labelRes()) },
                    selectedIndex = state.detailStyle.ordinal,
                    onSelect = { index -> actions.setDetailStyle(DetailStyleOption.of(index)) },
                )
            }
        }
        SettingsGroup(title = null) {
            SettingsCard(SettingsCardPosition.FIRST) {
                TmdbTextField(
                    topPadding = CardContentPadding,
                    label = stringResource(Res.string.tmdb_api_key),
                    value = state.apiKey,
                    onValueChange = actions.setApiKey,
                    placeholder = stringResource(Res.string.tmdb_api_key_public_hint),
                    masked = true,
                    clearable = true,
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
                        enabled = testing == TmdbTest.None,
                        modifier = Modifier.weight(1f),
                    )
                    TmdbTestButton(
                        text = stringResource(
                            if (testing == TmdbTest.Image) Res.string.tmdb_test_running else Res.string.tmdb_test_image,
                        ),
                        onClick = actions.testImage,
                        loading = testing == TmdbTest.Image,
                        enabled = testing == TmdbTest.None,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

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
    onFocusLost: () -> Unit = {},
) {
    var focused by remember { mutableStateOf(false) }
    SettingsTextFieldRow(
        label = label,
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier
            .padding(start = CardContentPadding, end = CardContentPadding, top = topPadding)
            .onFocusChanged { focusState ->
                if (focused && !focusState.isFocused) onFocusLost()
                focused = focusState.isFocused
            },
        placeholder = placeholder,
        masked = masked,
        clearable = clearable,
        errorText = errorText,
    )
}

/**
 * 测试钮官方规格：Miuix Button 默认 InsideMargin(16,13)/
 * MinHeight 40/CornerRadius 16 + button 字阶（旧自绘
 * SettingsTestButton 自定义 12/10 内距、无字阶）；任一测试
 * 进行中两钮全禁用（宿主 beginTmdbTest 本就互斥，UI 同步），
 * 运行钮带 16dp/2dp 进度环。
 */
@Composable
private fun TmdbTestButton(
    text: String,
    onClick: () -> Unit,
    loading: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.buttonColorsPrimary(),
    ) {
        if (loading) {
            CircularProgressIndicator(
                size = 16.dp,
                strokeWidth = 2.dp,
                colors = ProgressIndicatorDefaults.progressIndicatorColors(
                    foregroundColor = MiuixTheme.colorScheme.onPrimary,
                    backgroundColor = androidx.compose.ui.graphics.Color.Transparent,
                ),
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(text = text, style = MiuixTheme.textStyles.button)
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
                MiuixIcons.Symbol.Back,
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
