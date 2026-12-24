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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.OutputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.TextField as M3TextField
import androidx.compose.material3.TextFieldDefaults as M3TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.rememberHoistedTextFieldState
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Button
import com.github.avbox.osc.ui.md3.ButtonDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.IconButton
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter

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
 * TMDB 输入框（设置27条⑲⑳）：卡面（surfaceContainer 灰）上
 * 白面（surface，浅 #FFFFFF/深 #0C0C0C 凹面）+ 全角圆角
 * 16；清除/显隐 48dp 触控（库实心字形）带无障碍名；代理
 * 地址走 Uri 键盘；错误走原生 isError（指示线/标签/
 * supporting 全 error 色）。共享 SettingsTextFieldRow 的
 * md3 TextField 垫片无 isError/shape 参数，故本页本地实现，
 * 掩码 outputTransformation 同共享行口径。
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
    var focused by remember { mutableStateOf(false) }
    var revealed by remember { mutableStateOf(false) }
    val scheme = Md3Theme.colorScheme
    val supporting = errorText ?: placeholder
    val revealedText = stringResource(Res.string.common_on)
    val hiddenText = stringResource(Res.string.common_off)
    M3TextField(
        state = rememberHoistedTextFieldState(value, onValueChange),
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = CardContentPadding, end = CardContentPadding, top = topPadding)
            .onFocusChanged { focusState ->
                if (focused && !focusState.isFocused) onFocusLost()
                focused = focusState.isFocused
            },
        enabled = enabled,
        isError = errorText != null,
        label = { Text(text = label) },
        supportingText = supporting?.let { text ->
            { Text(text = text, style = Md3Theme.textStyles.bodySmall) }
        },
        shape = RoundedCornerShape(16.dp),
        lineLimits = TextFieldLineLimits.SingleLine,
        keyboardOptions = KeyboardOptions(
            keyboardType = when {
                masked && !revealed -> KeyboardType.Password
                uriKeyboard -> KeyboardType.Uri
                else -> KeyboardType.Text
            },
            autoCorrectEnabled = false,
            imeAction = ImeAction.Done,
        ),
        outputTransformation = if (masked && !revealed) {
            TmdbMaskOutputTransformation
        } else {
            null
        },
        trailingIcon = if ((clearable && value.isNotEmpty()) || masked) {
            {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (clearable && value.isNotEmpty()) {
                        IconButton(
                            onClick = { onValueChange("") },
                            enabled = enabled,
                            modifier = Modifier.size(48.dp),
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(Md3Icons.Symbol.Close1),
                                contentDescription = stringResource(Res.string.common_clear),
                                tint = if (enabled) {
                                    scheme.onSurfaceVariantSummary
                                } else {
                                    scheme.disabledOnSecondaryVariant
                                },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                    if (masked) {
                        // 无现成「显示/隐藏」文案（不改 strings）：
                        // 无障碍名用字段名 + 开/关状态描述。
                        IconButton(
                            onClick = { revealed = !revealed },
                            enabled = enabled,
                            modifier = Modifier
                                .size(48.dp)
                                .semantics {
                                    stateDescription = if (revealed) revealedText else hiddenText
                                },
                        ) {
                            Icon(
                                painter = rememberSymbolPainter(
                                    if (revealed) Md3Icons.Symbol.Hide else Md3Icons.Symbol.Show,
                                ),
                                contentDescription = stringResource(if (revealed) Res.string.common_hide else Res.string.common_show),
                                tint = if (enabled) {
                                    scheme.onSurfaceVariantSummary
                                } else {
                                    scheme.disabledOnSecondaryVariant
                                },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        } else {
            null
        },
        colors = M3TextFieldDefaults.colors(
            focusedContainerColor = scheme.surface,
            unfocusedContainerColor = scheme.surface,
            disabledContainerColor = scheme.surfaceContainerHigh,
            errorContainerColor = scheme.surface,
            focusedIndicatorColor = scheme.primary,
            unfocusedIndicatorColor = scheme.outline,
            disabledIndicatorColor = scheme.outline.copy(alpha = 0.38f),
            errorIndicatorColor = scheme.error,
            focusedLabelColor = scheme.primary,
            unfocusedLabelColor = scheme.onSurfaceVariantSummary,
            disabledLabelColor = scheme.disabledOnSecondaryVariant,
            errorLabelColor = scheme.error,
            cursorColor = scheme.primary,
            errorCursorColor = scheme.error,
            focusedTextColor = scheme.onSurface,
            unfocusedTextColor = scheme.onSurface,
            disabledTextColor = scheme.onSurface.copy(alpha = 0.38f),
            errorTextColor = scheme.onSurface,
            focusedSupportingTextColor = scheme.onSurfaceVariantSummary,
            unfocusedSupportingTextColor = scheme.onSurfaceVariantSummary,
            disabledSupportingTextColor = scheme.disabledOnSecondaryVariant,
            errorSupportingTextColor = scheme.error,
        ),
    )
}

// 掩码 outputTransformation：等长圆点替换显示文本，
// 真值/选区/光标位置映射不变（同 SettingsTextFieldRow）。
private val TmdbMaskOutputTransformation = OutputTransformation {
    if (length > 0) replace(0, length, "\u2022".repeat(length))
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
