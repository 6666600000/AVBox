package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.player.core.PlayerScale
import com.github.avbox.osc.player.effect.anime4k.Anime4kTier
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.rememberExpandedTopPad
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.settingsPageScroll
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.platform.PlaySettingsPort
import com.github.avbox.osc.ui.settings.PlaybackSettingsActions
import com.github.avbox.osc.ui.settings.PlaybackSettingsUi
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.SliderDefaults
import com.github.avbox.osc.ui.md3.SliderPreference
import com.github.avbox.osc.ui.md3.Text

private const val DecodeHard = "硬解码" // i18n: keep
private const val DecodeSoft = "软解码" // i18n: keep

@Composable
fun PlaySettingsScreen(
    settings: PlaybackSettingsUi,
    actions: PlaybackSettingsActions,
    onNavigateBack: () -> Unit,
) {
    val config = settings
    var showPrewarmWarning by remember { mutableStateOf(false) }
    var sliderPreloadDuration by remember(config.preloadDuration) { mutableStateOf(config.preloadDuration) }
    var sliderCacheSize by remember(config.exoCacheSizeMb) { mutableStateOf(config.exoCacheSizeMb) }

    val listState = rememberScrollState()
    AppTopBarScaffold(
        largeTitle = stringResource(Res.string.settings_play),
        inlineTitle = true,
        navigationIcon = {
            TopBarActionBox(Md3Icons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        // 轨道顶与内容垫高同取展开高（非实时 topPad）。
        val expandedTopPad = rememberExpandedTopPad(topPad)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .settingsPageScroll(
                    listState,
                    PaddingValues(top = expandedTopPad, bottom = 16.dp),
                )
                .padding(bottom = 16.dp),
        ) {
            // 首尾距 12（官方 example 首组 outerTop/末 spacer 12）。
            Spacer(Modifier.height(expandedTopPad + 12.dp))

            val playerTypes = PlaySettingsPort.playerTypes().sortedDescending()
            val currentPlayType = if (playerTypes.contains(config.playType)) config.playType else 2
            SettingsGroup(title = stringResource(Res.string.settings_group_play_picture)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_kernel),
                        valueText = PlaySettingsPort.playerName(currentPlayType),
                        options = playerTypes.map { PlaySettingsPort.playerName(it) },
                        selectedIndex = playerTypes.indexOf(currentPlayType).coerceAtLeast(0),
                        onSelect = { idx -> actions.setPlayType(playerTypes[idx]) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_render),
                        valueText = PlaySettingsPort.renderName(config.playRender),
                        options = listOf("SurfaceView", "TextureView"),
                        selectedIndex = 1 - config.playRender,
                        onSelect = { idx -> actions.setPlayRender(1 - idx) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    val scales = listOf(
                        PlayerScale.DEFAULT to stringResource(Res.string.common_default),
                        PlayerScale.RATIO_16_9 to "16:9",
                        PlayerScale.RATIO_4_3 to "4:3",
                        PlayerScale.MATCH_PARENT to stringResource(Res.string.player_scale_fill),
                        PlayerScale.ORIGINAL to stringResource(Res.string.player_scale_origin),
                        PlayerScale.CENTER_CROP to stringResource(Res.string.player_scale_crop),
                    )
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_scale),
                        valueText = PlaySettingsPort.scaleName(config.playScale),
                        options = scales.map { it.second },
                        selectedIndex = scales.indexOfFirst { it.first == config.playScale },
                        onSelect = { idx -> actions.setPlayScale(scales[idx].first) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    val codec = config.exoDecode
                    val decodeLabels = listOf(
                        stringResource(Res.string.player_decode_hard),
                        stringResource(Res.string.player_decode_soft),
                    )
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_decode),
                        valueText = when (codec) {
                            DecodeSoft -> decodeLabels[1]
                            DecodeHard -> decodeLabels[0]
                            else -> codec
                        },
                        enabled = currentPlayType == 2,
                        options = decodeLabels,
                        selectedIndex = if (codec == DecodeSoft) 1 else 0,
                        onSelect = { idx -> actions.setExoDecode(if (idx == 1) DecodeSoft else DecodeHard) },
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    val tiers = Anime4kTier.entries
                    val labels = tiers.map { stringResource(it.labelRes) }
                    val selected = tiers.indexOfFirst { it.name == config.anime4kTier }.coerceAtLeast(0)
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_anime4k),
                        valueText = labels[selected],
                        enabled = currentPlayType == 2,
                        options = labels,
                        selectedIndex = selected,
                        onSelect = { idx -> actions.setAnime4kTier(tiers[idx].name) },
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_play_behavior)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_play_kernel_prewarm),
                        subtitle = stringResource(Res.string.settings_play_kernel_prewarm_subtitle),
                        checked = config.kernelPrewarm,
                        onCheckedChange = { checked ->
                            if (checked) {
                                showPrewarmWarning = true
                            } else {
                                actions.setKernelPrewarm(false)
                            }
                        },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_play_tunnel),
                        checked = config.playTunnel,
                        onCheckedChange = actions.setPlayTunnel,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_play_prefer_aac),
                        checked = config.preferAac,
                        onCheckedChange = actions.setPreferAac,
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_preload_cache)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.preload_next_episode),
                        subtitle = stringResource(Res.string.preload_next_episode_subtitle),
                        checked = config.preloadNextEpisode,
                        onCheckedChange = actions.setPreloadNextEpisode,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    // ⑤⑬ 预载时长随预载开关置灰；单位 s、端点、tnum。
                    PlaySliderRow(
                        title = stringResource(Res.string.preload_duration),
                        value = sliderPreloadDuration.toFloat(),
                        valueText = "${sliderPreloadDuration} s",
                        minText = "20 s",
                        maxText = "120 s",
                        valueRange = 20f..120f,
                        steps = 9,
                        enabled = config.preloadNextEpisode,
                        onValueChange = { sliderPreloadDuration = ((it - 20) / 10).roundToInt() * 10 + 20 },
                        onValueChangeFinished = {
                            if (sliderPreloadDuration != config.preloadDuration) {
                                actions.setPreloadDuration(sliderPreloadDuration)
                            }
                        },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.preload_play_cache),
                        subtitle = stringResource(Res.string.preload_play_cache_subtitle),
                        checked = config.playCache,
                        onCheckedChange = actions.setPlayCache,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    // ⑤⑬ 缓存大小随播放缓存开关置灰；MB/GB 单位
                    // 与值留空格、端点、tnum。
                    PlaySliderRow(
                        title = stringResource(Res.string.preload_cache_size),
                        value = sliderCacheSize.toFloat(),
                        valueText = if (sliderCacheSize >= 1024) {
                            "%.3f".format(sliderCacheSize / 1024f).trimEnd('0').trimEnd('.') + " GB"
                        } else {
                            "${sliderCacheSize} MB"
                        },
                        minText = "128 MB",
                        maxText = "4 GB",
                        valueRange = 128f..4096f,
                        steps = 30,
                        enabled = config.playCache,
                        last = true,
                        onValueChange = { sliderCacheSize = ((it - 128) / 128).roundToInt() * 128 + 128 },
                        onValueChangeFinished = {
                            if (sliderCacheSize != config.exoCacheSizeMb) {
                                actions.setExoCacheSizeMb(sliderCacheSize)
                            }
                        },
                    )
                }
            }

        }
    }

    if (showPrewarmWarning) {
        AVBoxAlertDialog(
            title = stringResource(Res.string.dialog_kernel_prewarm_title),
            summary = stringResource(Res.string.dialog_kernel_prewarm_message),
            confirmText = stringResource(Res.string.dialog_kernel_prewarm_confirm),
            confirmWarning = true,
            onConfirm = {
                actions.setKernelPrewarm(true)
                showPrewarmWarning = false
            },
            dismissText = stringResource(Res.string.dialog_kernel_prewarm_cancel),
            onDismiss = { showPrewarmWarning = false },
            onDismissRequest = { showPrewarmWarning = false },
        )
    }
}

/**
 * 滑杆行（⑤⑬）：SettingsSliderRow 未转发 enabled 且值区无
 * tnum 槽，故直用库组件 SliderPreference——触觉/内距与封装
 * 一致，值区自绘 bodyMedium + tnum，轨下加 min/max 端点
 * 标签（labelSmall + tnum，禁用同档置灰）。
 * 理想归宿是 SettingsGroup.kt 封装补 enabled/端点/tnum 后
 * 本页回切（见汇报）。
 */
@Composable
private fun PlaySliderRow(
    title: String,
    value: Float,
    valueText: String,
    minText: String,
    maxText: String,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
    enabled: Boolean,
    last: Boolean = false,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    Column {
        SliderPreference(
            value = value,
            onValueChange = onValueChange,
            title = title,
            endActions = {
                Text(
                    text = valueText,
                    style = Md3Theme.textStyles.bodyMedium.copy(
                        fontFeatureSettings = "tnum",
                    ),
                    color = if (enabled) {
                        Md3Theme.colorScheme.onSurfaceVariantSummary
                    } else {
                        Md3Theme.colorScheme.disabledOnSecondaryVariant
                    },
                )
            },
            enabled = enabled,
            valueRange = valueRange,
            steps = steps,
            onValueChangeFinished = onValueChangeFinished,
            hapticEffect = if (steps > 0) {
                SliderDefaults.SliderHapticEffect.Step
            } else {
                SliderDefaults.DefaultHapticEffect
            },
            insideMargin = PaddingValues(16.dp, 16.dp, 16.dp, 0.dp),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 2.dp,
                    bottom = if (last) 16.dp else 12.dp,
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PlaySliderEndpointText(minText, enabled)
            PlaySliderEndpointText(maxText, enabled)
        }
    }
}

@Composable
private fun PlaySliderEndpointText(text: String, enabled: Boolean) {
    Text(
        text = text,
        style = Md3Theme.textStyles.labelSmall.copy(fontFeatureSettings = "tnum"),
        color = if (enabled) {
            Md3Theme.colorScheme.onSurfaceVariantSummary
        } else {
            Md3Theme.colorScheme.disabledOnSecondaryVariant
        },
    )
}
