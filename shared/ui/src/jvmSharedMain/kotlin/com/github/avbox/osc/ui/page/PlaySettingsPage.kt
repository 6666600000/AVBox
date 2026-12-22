package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.player.core.PlayerScale
import com.github.avbox.osc.player.effect.anime4k.Anime4kTier
import com.github.avbox.osc.ui.components.AVBoxAlertDialog
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.components.LocalSheetDismissThen
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsOptionMenuRow
import com.github.avbox.osc.ui.components.SettingsSliderRow
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.platform.PlaySettingsPort
import com.github.avbox.osc.ui.settings.PlaybackSettingsActions
import com.github.avbox.osc.ui.settings.PlaybackSettingsUi
import com.github.avbox.shared.ui.resources.*
import kotlin.math.roundToInt
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*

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
        titleContent = {
            Text(
                text = stringResource(Res.string.settings_play),
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurface,
            )
        },
        navigationIcon = {
            TopBarActionBox(MiuixIcons.Symbol.Back, stringResource(Res.string.common_back), onClick = onNavigateBack)
        },
    ) { topPad, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(listState)
                .padding(horizontal = 16.dp)
                .padding(bottom = 8.dp),
        ) {
            Spacer(Modifier.height(topPad + 8.dp))

            val playerTypes = PlaySettingsPort.playerTypes().sortedDescending()
            val currentPlayType = if (playerTypes.contains(config.playType)) config.playType else 2
            SettingsGroup(title = stringResource(Res.string.settings_group_play_picture)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_kernel),
                        leadingIcon = MiuixIcons.Symbol.Tune,
                        valueText = PlaySettingsPort.playerName(currentPlayType),
                        options = playerTypes.map { PlaySettingsPort.playerName(it) },
                        selectedIndex = playerTypes.indexOf(currentPlayType).coerceAtLeast(0),
                        onSelect = { idx -> actions.setPlayType(playerTypes[idx]) },
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsOptionMenuRow(
                        title = stringResource(Res.string.settings_play_render),
                        leadingIcon = MiuixIcons.Symbol.Layers,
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
                        leadingIcon = MiuixIcons.Symbol.FitToScreen,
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
                        leadingIcon = MiuixIcons.Symbol.Processor,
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
                        leadingIcon = MiuixIcons.Symbol.Ai,
                        valueText = labels[selected],
                        enabled = currentPlayType == 2,
                        options = labels,
                        selectedIndex = selected,
                        onSelect = { idx -> actions.setAnime4kTier(tiers[idx].name) },
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_play_behavior)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_play_kernel_prewarm),
                        leadingIcon = MiuixIcons.Symbol.Rocket,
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
                        leadingIcon = MiuixIcons.Symbol.GlobalVpn,
                        checked = config.playTunnel,
                        onCheckedChange = actions.setPlayTunnel,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.settings_play_prefer_aac),
                        leadingIcon = MiuixIcons.Symbol.Audio,
                        checked = config.preferAac,
                        onCheckedChange = actions.setPreferAac,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            SettingsGroup(title = stringResource(Res.string.settings_group_preload_cache)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.preload_next_episode),
                        leadingIcon = MiuixIcons.Symbol.Next,
                        subtitle = stringResource(Res.string.preload_next_episode_subtitle),
                        checked = config.preloadNextEpisode,
                        onCheckedChange = actions.setPreloadNextEpisode,
                    )
                }
                SettingsCard(SettingsCardPosition.MIDDLE) {
                    SettingsSliderRow(
                        title = stringResource(Res.string.preload_duration),
                        leadingIcon = MiuixIcons.Symbol.TimeLapse,
                        value = sliderPreloadDuration.toFloat(),
                        valueText = "${sliderPreloadDuration}s",
                        valueRange = 20f..120f,
                        steps = 9,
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
                        leadingIcon = MiuixIcons.Symbol.Save,
                        subtitle = stringResource(Res.string.preload_play_cache_subtitle),
                        checked = config.playCache,
                        onCheckedChange = actions.setPlayCache,
                    )
                }
                SettingsCard(SettingsCardPosition.LAST) {
                    SettingsSliderRow(
                        title = stringResource(Res.string.preload_cache_size),
                        leadingIcon = MiuixIcons.Symbol.AppData,
                        value = sliderCacheSize.toFloat(),
                        valueText = if (sliderCacheSize >= 1024) {
                            "%.3f".format(sliderCacheSize / 1024f).trimEnd('0').trimEnd('.') + "GB"
                        } else {
                            "${sliderCacheSize}MB"
                        },
                        valueRange = 128f..4096f,
                        steps = 30,
                        onValueChange = { sliderCacheSize = ((it - 128) / 128).roundToInt() * 128 + 128 },
                        onValueChangeFinished = {
                            if (sliderCacheSize != config.exoCacheSizeMb) {
                                actions.setExoCacheSizeMb(sliderCacheSize)
                            }
                        },
                    )
                }
            }

            Spacer(Modifier.height(64.dp))
        }
    }

    if (showPrewarmWarning) {
        AVBoxAlertDialog(
            onDismissRequest = { showPrewarmWarning = false },
            title = { Text(stringResource(Res.string.dialog_kernel_prewarm_title)) },
            text = { Text(stringResource(Res.string.dialog_kernel_prewarm_message)) },
            dismissButton = {
                val dismiss = LocalSheetDismiss.current
                TextButton(
                    text = stringResource(Res.string.dialog_kernel_prewarm_cancel),
                    onClick = { dismiss() },
                )
            },
            confirmButton = {
                val dismissThen = LocalSheetDismissThen.current
                TextButton(
                    text = stringResource(Res.string.dialog_kernel_prewarm_confirm),
                    onClick = {
                        dismissThen {
                            actions.setKernelPrewarm(true)
                            showPrewarmWarning = false
                        }
                    },
                )
            },
        )
    }
}
