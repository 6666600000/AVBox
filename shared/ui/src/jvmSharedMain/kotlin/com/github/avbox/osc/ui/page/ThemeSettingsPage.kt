package com.github.avbox.osc.ui.page

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AppTopBarScaffold
import com.github.avbox.osc.ui.components.CapsuleSegmentedButton
import com.github.avbox.osc.ui.components.PhoneMockupPreview
import com.github.avbox.osc.ui.components.SegmentOption
import com.github.avbox.osc.ui.components.SettingsCard
import com.github.avbox.osc.ui.components.SettingsCardPosition
import com.github.avbox.osc.ui.components.SettingsGroup
import com.github.avbox.osc.ui.components.SettingsSwitchRow
import com.github.avbox.osc.ui.components.TopBarActionBox
import com.github.avbox.osc.ui.settings.ThemeSettingsActions
import com.github.avbox.osc.ui.theme.ThemeConfig
import com.github.avbox.osc.util.ThemeMode
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
fun ThemeSettingsScreen(
    theme: ThemeConfig,
    themeActions: ThemeSettingsActions,
    onNavigateBack: () -> Unit,
) {

    val listState = rememberScrollState()

    AppTopBarScaffold(
        titleContent = {
            Text(
                text = stringResource(Res.string.settings_theme),
                style = MiuixTheme.textStyles.title3,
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
            verticalArrangement = Arrangement.spacedBy(28.dp),
        ) {
            Spacer(Modifier.height(topPad - 20.dp))

            SettingsCard(SettingsCardPosition.SINGLE) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PhoneMockupPreview()
                }
            }

            // 色板固定 HyperOS 原生色，不再提供种子色/主题色设置；
            // 存储层 source/seed/style 字段保留兼容旧数据，不再消费。
            SettingsGroup(title = stringResource(Res.string.theme_color)) {
                SettingsCard(SettingsCardPosition.FIRST) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.theme_pure_black),
                        checked = theme.pureBlack,
                        onCheckedChange = themeActions.setPureBlack,
                    )
                }
                ThemeCard(SettingsCardPosition.LAST) {
                    ThemeModeRow(
                        currentMode = theme.mode,
                        onModeSelected = themeActions.setMode,
                    )
                }
            }

            Spacer(Modifier.height(36.dp))
        }
    }
}

@Composable
private fun ThemeCard(
    position: SettingsCardPosition,
    content: @Composable () -> Unit,
) {
    SettingsCard(position = position) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // 官方 BasicComponent 行几何：最小行高 56dp、InsideMargin 16dp。
                .heightIn(min = 56.dp)
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
        ) {
            content()
        }
    }
}

@Composable
private fun ThemeModeRow(currentMode: Int, onModeSelected: (Int) -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(Res.string.theme_mode),
            style = MiuixTheme.textStyles.headline1,
            color = MiuixTheme.colorScheme.onSurface,
        )
        Spacer(Modifier.height(8.dp))
        CapsuleSegmentedButton(
            options = listOf(
                SegmentOption(
                    label = stringResource(Res.string.theme_mode_auto),
                    value = ThemeMode.FOLLOW_SYSTEM,
                    iconPainter = rememberSymbolPainter(MiuixIcons.Symbol.Theme),
                ),
                SegmentOption(
                    label = stringResource(Res.string.theme_mode_light),
                    value = ThemeMode.LIGHT,
                    iconPainter = rememberSymbolPainter(MiuixIcons.Symbol.DisplayBrightness),
                ),
                SegmentOption(
                    label = stringResource(Res.string.theme_mode_dark),
                    value = ThemeMode.DARK,
                    iconPainter = rememberSymbolPainter(MiuixIcons.Symbol.Sleep),
                ),
            ),
            selectedValue = currentMode,
            onOptionSelected = onModeSelected,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}
