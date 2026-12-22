package com.github.avbox.osc.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.itemsIndexed
import top.yukonga.miuix.kmp.basic.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.platform.DanmuSource
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.bean.DanmuSearchResult
import com.github.avbox.osc.player.state.DanmuSearchSheetState
import com.github.avbox.osc.player.state.DanmuSettingSheetState
import com.github.avbox.shared.ui.resources.*
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

private val DANMU_SPEEDS = listOf(2.4f, 1.8f, 1.5f, 1.0f)

@Composable
fun DanmuSettingSheet(sheet: DanmuSettingSheetState, onDismiss: () -> Unit) {
    PlayerDialog(onDismiss = onDismiss) {
        val dismissThen = LocalPlayerSheetDismissThen.current
        SheetPanel(width = playerDim(PlayerDims.VS_520)) {
            val settings = sheet.settings()
            var open by remember { mutableStateOf(settings.open) }
            var colorIdx by remember { mutableIntStateOf(if (settings.randomColor) 1 else 0) }
            var speedIdx by remember {
                mutableIntStateOf(DANMU_SPEEDS.indexOf(settings.speed).coerceAtLeast(0))
            }
            var size by remember { mutableIntStateOf(Math.round(settings.sizeScale * 10)) }
            var line by remember { mutableIntStateOf(settings.maxLine) }
            var alpha by remember { mutableIntStateOf(Math.round(settings.alpha * 100)) }
            Spacer(Modifier.height(playerDim(PlayerDims.VS_24)))
            SheetHeaderRow(title = stringResource(Res.string.danmu_settings)) {
                SheetTextAction(
                    text = stringResource(Res.string.theme_reset),
                    padding = 0.dp,
                    fontSizeMm = PlayerDims.TS_22,
                    onClick = {
                        sheet.onReset()
                        val reset = sheet.settings()
                        open = reset.open
                        colorIdx = if (reset.randomColor) 1 else 0
                        speedIdx = DANMU_SPEEDS.indexOf(reset.speed).coerceAtLeast(0)
                        size = Math.round(reset.sizeScale * 10)
                        line = reset.maxLine
                        alpha = Math.round(reset.alpha * 100)
                    },
                )
            }
            Spacer(Modifier.height(playerDim(PlayerDims.VS_12)))
            val postSettings: (Boolean) -> Unit = { forColor ->
                sheet.onSettingsApplied(forColor)
            }

            SheetLabelRow(stringResource(Res.string.settings_danmu_switch)) {
                Switch(
                    checked = open,
                    onCheckedChange = { value ->
                        open = value
                        sheet.actions.setOpen(value)
                        postSettings(false)
                    },
                )
            }
            SheetLabelRow(stringResource(Res.string.danmu_online)) {
                SheetButton(
                    text = stringResource(Res.string.common_search),
                    onClick = {
                        dismissThen { sheet.onOpenSearch() }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
                SheetLabelRow(stringResource(Res.string.danmu_color)) {
                    SheetChipRow(
                        listOf(
                            stringResource(Res.string.common_default),
                            stringResource(Res.string.danmu_color_random),
                        ),
                        colorIdx,
                        onSelect = { idx ->
                        colorIdx = idx
                        sheet.actions.setRandomColor(idx == 1)
                        postSettings(true)
                    })
                }
                SheetLabelRow(stringResource(Res.string.danmu_speed)) {
                    SheetChipRow(
                        listOf(
                            stringResource(Res.string.danmu_speed_very_slow),
                            stringResource(Res.string.danmu_speed_slow),
                            stringResource(Res.string.danmu_speed_normal),
                            stringResource(Res.string.danmu_speed_fast),
                        ),
                        speedIdx,
                        onSelect = { idx ->
                        speedIdx = idx
                        sheet.actions.setSpeed(DANMU_SPEEDS[idx])
                        postSettings(false)
                    })
                }
                SheetLabelRow(stringResource(Res.string.danmu_size)) {
                    SheetStepper(
                        stringResource(Res.string.danmu_size_value, size),
                        onMinus = {
                            if (size > 6) {
                                size--
                                sheet.actions.setSizeScale(size / 10f)
                                postSettings(false)
                            }
                        },
                        onPlus = {
                            if (size < 20) {
                                size++
                                sheet.actions.setSizeScale(size / 10f)
                                postSettings(false)
                            }
                        },
                    )
                }
                SheetLabelRow(stringResource(Res.string.danmu_lines)) {
                    SheetStepper(
                        stringResource(Res.string.danmu_lines_value, line),
                        onMinus = {
                            if (line > 1) {
                                line--
                                sheet.actions.setMaxLine(line)
                                postSettings(false)
                            }
                        },
                        onPlus = {
                            if (line < 15) {
                                line++
                                sheet.actions.setMaxLine(line)
                                postSettings(false)
                            }
                        },
                    )
                }
                SheetLabelRow(stringResource(Res.string.danmu_alpha)) {
                    SheetStepper(
                        "$alpha%",
                        onMinus = {
                            if (alpha > 10) {
                                alpha -= 10
                                sheet.actions.setAlpha(alpha / 100f)
                                postSettings(false)
                            }
                        },
                        onPlus = {
                            if (alpha < 100) {
                                alpha += 10
                                sheet.actions.setAlpha(alpha / 100f)
                                postSettings(false)
                            }
                        },
                    )
                }
                Spacer(Modifier.height(playerDim(PlayerDims.VS_24)))
        }
    }
}

@Composable
fun DanmuSearchSheet(sheet: DanmuSearchSheetState, onDismiss: () -> Unit) {
    val scope = rememberCoroutineScope()
    val emptyTip = stringResource(Res.string.toast_input_empty)
    val notFoundTip = stringResource(Res.string.toast_danmu_not_found)
    var word by remember { mutableStateOf(sheet.searchWord) }
    var results by remember { mutableStateOf(emptyList<DanmuSearchResult>()) }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var searchFailed by remember { mutableStateOf(false) }

    val search: (String) -> Unit = { raw ->
        val w = raw.trim()
        if (w.isEmpty()) {
            PlatformToast.show(emptyTip)
        } else {
            loading = true
            searched = true
            searchFailed = false
            results = emptyList()
            scope.launch {
                val outcome = DanmuSource.search(w, sheet.episode)
                val list = outcome.getOrNull()
                if (list == null) {
                    loading = false
                    results = emptyList()
                    searchFailed = true
                    return@launch
                }
                loading = false
                results = list
            }
        }
    }

    LaunchedEffect(Unit) {
        if (sheet.searchWord.isNotBlank()) search(sheet.searchWord)
    }
    DisposableEffect(Unit) {
        onDispose { DanmuSource.cancel() }
    }

    PlayerDialog(onDismiss = onDismiss) {
        val dismiss = LocalPlayerSheetDismiss.current
        SheetPanel(
                width = playerDim(PlayerDims.VS_960),
                modifier = Modifier.height(playerDim(PlayerDims.VS_480)),
            ) {
                Spacer(Modifier.height(playerDim(PlayerDims.VS_30)))
                Row(
                    Modifier
                        .padding(horizontal = playerDim(PlayerDims.VS_30))
                        // 官方 TextField InsideMargin 高于旧自组
                        // 输入框，行高改最小值防裁切。
                        .heightIn(min = playerDim(PlayerDims.VS_50)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SheetInput(
                        value = word,
                        onValueChange = { word = it },
                        hint = stringResource(Res.string.danmu_search_hint),
                        modifier = Modifier.weight(1f),
                        onSubmit = { search(word) },
                    )
                    Spacer(Modifier.width(playerDim(PlayerDims.VS_5)))
                    SheetButton(text = stringResource(Res.string.common_search), onClick = { search(word) })
                }
                Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                Box(
                    Modifier
                        .weight(1f)
                        .padding(horizontal = playerDim(PlayerDims.VS_30)),
                ) {
                    if (loading) {
                        SheetLoading()
                    } else if (searchFailed) {
                        LoadStateBox(
                            state = LoadState.Error(),
                            emptyText = "",
                            errorText = stringResource(Res.string.common_load_failed_network),
                            retryText = stringResource(Res.string.common_retry),
                            onRetry = { search(word) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else if (searched && results.isEmpty()) {
                        LoadStateBox(
                            state = LoadState.Empty,
                            emptyText = notFoundTip,
                            errorText = "",
                            retryText = "",
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(playerDim(PlayerDims.VS_5))) {
                            itemsIndexed(results) { _, item ->
                                SheetButton(text = item.name, onClick = {
                                    loading = true
                                    scope.launch {
                                        val outcome = DanmuSource.load(item)
                                        val danmu = outcome.getOrNull()
                                        if (danmu == null) {
                                            loading = false
                                            outcome.exceptionOrNull()?.message?.let { PlatformToast.show(it) }
                                            return@launch
                                        }
                                        dismiss()
                                        sheet.onLoad(danmu)
                                    }
                                })
                            }
                        }
                    }
                }
                Spacer(Modifier.height(playerDim(PlayerDims.VS_30)))
            }
    }
}
