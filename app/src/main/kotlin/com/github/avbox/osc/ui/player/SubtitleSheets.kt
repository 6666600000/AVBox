package com.github.avbox.osc.ui.player

import android.os.Handler
import android.os.Looper
import com.github.avbox.osc.ui.platform.PlatformBackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import com.github.avbox.osc.ui.components.LoadState
import com.github.avbox.osc.ui.components.LoadStateBox
import com.github.avbox.osc.ui.platform.PlatformToast
import com.github.avbox.osc.R
import com.github.avbox.osc.bean.SourceSubtitle
import com.github.avbox.osc.player.state.SubtitleSearchSheetState
import com.github.avbox.osc.player.state.SubtitleSheetState
import com.github.avbox.osc.util.SubtitleHelper
import com.github.avbox.osc.sourcedata.SubtitleViewModel
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SubtitleSheet(sheet: SubtitleSheetState, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val exo = sheet.exoInternal
    val settings = sheet.settings()
    val actions = sheet.actions
    val autoSize = SubtitleHelper.subtitleTextAutoSize(context.findActivityOrNull())
    var sizeText by remember {
        mutableStateOf(if (exo) settings.exoScale.toString() + "%"
        else settings.textSizeOr(autoSize).toString())
    }
    var posText by remember {
        mutableStateOf(if (exo) {
            val p = settings.exoPosition
            if (p == 0.0f) "0" else "$p%"
        } else "")
    }
    var delayText by remember {
        val d = settings.timeDelay
        mutableStateOf(if (d == 0) "0" else (d / 1000.0).toString())
    }

    PlayerDialog(onDismiss = onDismiss, rightInLandscape = true) {
        val dismiss = LocalPlayerSheetDismiss.current
        val dismissThen = LocalPlayerSheetDismissThen.current
        SheetPanel(width = playerDim(PlayerDims.VS_640)) {
                Column(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(playerDim(PlayerDims.VS_480)),
                ) {
                    if (sheet.hasInternal) {
                        SheetButton(stringResource(Res.string.subtitle_builtin), onClick = {
                            dismissThen { sheet.onSelectInternal() }
                        }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                    }
                    SheetButton(stringResource(Res.string.subtitle_local), onClick = {
                        dismissThen { sheet.onSelectLocal() }
                    }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                    SheetButton(stringResource(Res.string.subtitle_online), onClick = {
                        dismissThen { sheet.onSelectRemote() }
                    }, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = playerDim(PlayerDims.VS_60)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SheetButton(stringResource(Res.string.subtitle_size_minus), onClick = {
                            if (exo) {
                                val scale = (sheet.settings().exoScale - 5).coerceAtLeast(50)
                                sizeText = "$scale%"
                                actions.setExoScale(scale)
                            } else {
                                val cur = (sizeText.toIntOrNull() ?: 16) - 2
                                val next = cur.coerceAtLeast(12)
                                sizeText = next.toString()
                                actions.setTextSize(next)
                                sheet.onTextSizeChange()
                            }
                        }, modifier = Modifier.width(playerDim(PlayerDims.VS_140)), contentPadding = playerDim(PlayerDims.VS_10))
                        Text(
                            text = sizeText,
                            color = MiuixTheme.colorScheme.onSurface,
                            style = playerTextStyle(PlayerDims.TS_26),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = playerDim(PlayerDims.VS_10)),
                        )
                        SheetButton(stringResource(Res.string.subtitle_size_plus), onClick = {
                            if (exo) {
                                val scale = (sheet.settings().exoScale + 5).coerceAtMost(200)
                                sizeText = "$scale%"
                                actions.setExoScale(scale)
                            } else {
                                val cur = (sizeText.toIntOrNull() ?: 16) + 2
                                val next = cur.coerceAtMost(60)
                                sizeText = next.toString()
                                actions.setTextSize(next)
                                sheet.onTextSizeChange()
                            }
                        }, modifier = Modifier.width(playerDim(PlayerDims.VS_140)), contentPadding = playerDim(PlayerDims.VS_10))
                    }
                    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = playerDim(PlayerDims.VS_60)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SheetButton(
                            stringResource(if (exo) Res.string.subtitle_move_up else Res.string.subtitle_style_one),
                            onClick = {
                                if (exo) {
                                    val position = (sheet.settings().exoPosition + 0.5f).coerceAtMost(80.0f)
                                    actions.setExoPosition(position)
                                    posText = if (position == 0.0f) "0" else "$position%"
                                } else {
                                    sheet.onSelectStyle(0)
                                    dismiss()
                                    PlatformToast.show(context.getString(R.string.toast_subtitle_style_ok))
                                }
                            },
                            modifier = Modifier.width(playerDim(PlayerDims.VS_140)),
                            // 固定宽窄钮横内距 VS_10 防截断（同 SheetChipRow 登记）。
                            contentPadding = playerDim(PlayerDims.VS_10),
                        )
                        SheetTextAction(
                            text = stringResource(Res.string.theme_reset),
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = playerDim(PlayerDims.VS_10)),
                            onClick = {
                                sheet.onReset()
                                val reset = sheet.settings()
                                sizeText = if (exo) reset.exoScale.toString() + "%"
                                else reset.textSizeOr(autoSize).toString()
                                posText = if (reset.exoPosition == 0.0f) "0" else "${reset.exoPosition}%"
                                delayText = reset.timeDelay.let { if (it == 0) "0" else (it / 1000.0).toString() }
                            },
                        )
                        SheetButton(
                            stringResource(if (exo) Res.string.subtitle_move_down else Res.string.subtitle_style_two),
                            onClick = {
                                if (exo) {
                                    val position = (sheet.settings().exoPosition - 0.5f).coerceAtLeast(-80.0f)
                                    actions.setExoPosition(position)
                                    posText = if (position == 0.0f) "0" else "$position%"
                                } else {
                                    sheet.onSelectStyle(1)
                                    dismiss()
                                    PlatformToast.show(context.getString(R.string.toast_subtitle_style_ok))
                                }
                            },
                            modifier = Modifier.width(playerDim(PlayerDims.VS_140)),
                            // 固定宽窄钮横内距 VS_10 防截断（同 SheetChipRow 登记）。
                            contentPadding = playerDim(PlayerDims.VS_10),
                        )
                    }
                    if (exo) {
                        Text(
                            text = stringResource(Res.string.subtitle_position_value, posText),
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            style = playerTextStyle(PlayerDims.TS_20),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = playerDim(PlayerDims.VS_5)),
                        )
                    }
                    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                    Text(
                        text = stringResource(if (exo) Res.string.subtitle_delay_exo_hint else Res.string.subtitle_delay_hint),
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        style = playerTextStyle(PlayerDims.TS_20),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = playerDim(PlayerDims.VS_60)),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SheetButton(stringResource(Res.string.subtitle_advance), onClick = {
                            var time = (delayText.toDoubleOrNull() ?: 0.0) - 0.5
                            actions.setTimeDelay((time * 1000).toInt())
                            delayText = if (time == 0.0) "0" else time.toString()
                        }, modifier = Modifier.width(playerDim(PlayerDims.VS_140)), contentPadding = playerDim(PlayerDims.VS_10))
                        Text(
                            text = delayText,
                            color = MiuixTheme.colorScheme.onSurface,
                            style = playerTextStyle(PlayerDims.TS_26),
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = playerDim(PlayerDims.VS_10)),
                        )
                        SheetButton(stringResource(Res.string.subtitle_delay), onClick = {
                            var time = (delayText.toDoubleOrNull() ?: 0.0) + 0.5
                            actions.setTimeDelay((time * 1000).toInt())
                            delayText = if (time == 0.0) "0" else time.toString()
                        }, modifier = Modifier.width(playerDim(PlayerDims.VS_140)), contentPadding = playerDim(PlayerDims.VS_10))
                    }
                }
            }
    }
}

@Composable
fun SubtitleSearchSheet(sheet: SubtitleSearchSheetState, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val viewModel: SubtitleViewModel = androidx.lifecycle.viewmodel.compose.viewModel()
    var word by remember { mutableStateOf("") }
    var items by remember { mutableStateOf(emptyList<SourceSubtitle>()) }
    var loading by remember { mutableStateOf(false) }
    var searched by remember { mutableStateOf(false) }
    var searchFailed by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf("search") }
    var page by remember { mutableIntStateOf(1) }
    var canLoadMore by remember { mutableStateOf(false) }
    val zipCache = remember { mutableListOf<SourceSubtitle>() }
    var release by remember { mutableStateOf<SourceSubtitle?>(null) }
    val maxPage = 5
    val mainHandler = remember { Handler(Looper.getMainLooper()) }

    val search: (String) -> Unit = { raw ->
        val w = raw.trim()
        if (w.isEmpty()) {
            PlatformToast.show(context.getString(R.string.toast_input_empty))
        } else {
            mode = "search"
            release = null
            items = emptyList()
            loading = true
            searched = true
            searchFailed = false
            word = w
            page = 1
            viewModel.searchResult(w, 1)
        }
    }

    LaunchedEffect(viewModel, lifecycleOwner) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.searchResult.flow.collect { data ->
                mainHandler.post {
                    loading = false
                    val result = data
                    val list = result?.subtitleList
                    if (result == null || list == null) {
                        searchFailed = true
                        return@post
                    }
                    if (list.isNotEmpty()) {
                        if (result.isZip == true) {
                            if (result.isNew == true) {
                                items = list
                                zipCache.clear()
                                zipCache.addAll(list)
                            } else {
                                items = items + list
                                zipCache.addAll(list)
                            }
                            page++
                            if (page > maxPage) {
                                canLoadMore = false
                            } else {
                                canLoadMore = true
                            }
                        } else {
                            items = list
                            canLoadMore = false
                        }
                    } else {
                        canLoadMore = false
                    }
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        var wd = sheet.searchWord
        wd = wd.replace(Regex("(?:（|\\(|\\[|【|\\.mp4|\\.mkv|\\.avi|\\.MP4|\\.MKV|\\.AVI)"), "")
        wd = wd.replace(Regex("(?:：|\\:|）|\\)|\\]|】|\\.)"), " ")
        wd = wd.take(36).trim()
        word = wd
        if (wd.isNotEmpty()) search(wd)
    }

    PlatformBackHandler(enabled = mode == "zipfiles") {
        mode = "search"
        release = null
        items = zipCache.toList()
        canLoadMore = page < maxPage
        loading = false
    }

    val listState = rememberLazyListState()
    LaunchedEffect(listState, canLoadMore, mode, items) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index }
            .collect { last ->
                if (canLoadMore && mode == "search" && items.isNotEmpty() &&
                    items.firstOrNull()?.isZip == true && last != null && last >= items.size - 3
                ) {
                    canLoadMore = false
                    viewModel.searchResult(word, page)
                }
            }
    }

    PlayerDialog(onDismiss = onDismiss, rightInLandscape = true) {
        val dismiss = LocalPlayerSheetDismiss.current
        SheetPanel(
                width = playerDim(PlayerDims.VS_960),
                modifier = Modifier.height(playerDim(PlayerDims.VS_480)),
            ) {
                Row(
                    Modifier.height(playerDim(PlayerDims.VS_50)),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SheetInput(
                        value = word,
                        onValueChange = { word = it },
                        hint = stringResource(Res.string.subtitle_search_hint),
                        modifier = Modifier.weight(1f),
                        onSubmit = { search(word) },
                    )
                    Spacer(Modifier.width(playerDim(PlayerDims.VS_5)))
                    SheetButton(text = stringResource(Res.string.common_search), onClick = { search(word) })
                }
                Spacer(Modifier.height(playerDim(PlayerDims.VS_10)))
                Box(Modifier.weight(1f)) {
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
                    } else if (searched && items.isEmpty()) {
                        LoadStateBox(
                            state = LoadState.Empty,
                            emptyText = stringResource(Res.string.toast_subtitle_not_found),
                            errorText = "",
                            retryText = "",
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        // M2：结果行官方 CheckboxPreference 单选行，
                        // 行间无间距。
                        LazyColumn(state = listState) {
                            itemsIndexed(items) { _, item ->
                                SheetSelectRow(
                                    title = "${item.name}(${if (item.isZip) "压缩包" else "文件"})",
                                    selected = false,
                                    onClick = {
                                        if (item.isZip) {
                                            mode = "zipfiles"
                                            release = item
                                            loading = true
                                            viewModel.searchResultSubtitleUrls(item)
                                        } else {
                                            val releaseUrl = release?.url.orEmpty()
                                            viewModel.getSubtitleUrl(item) { subtitle ->
                                                mainHandler.post {
                                                    if (subtitle.url != null) sheet.onLoadSubtitle(subtitle, releaseUrl)
                                                }
                                            }
                                            dismiss()
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
    }
}
