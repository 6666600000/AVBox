package com.github.avbox.osc.ui.player

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.player.state.PlayerActions
import com.github.avbox.osc.player.state.PlayerUiState
import com.github.avbox.osc.ui.platform.screenOrientationLandscape
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.glass.GlassDialogDefaults
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.semantics.semantics

private const val OSD_LABEL_ALPHA = 0.6f
private const val OSD_VALUE_MAX_LINES = 3
private val OSD_SAFE_INSET = 40.dp

@Composable
fun BoxScope.PlayerInfoOsd(state: PlayerUiState, actions: PlayerActions, maxWidth: Dp) {
    val visible = state.infoOsdVisible
    val edge = playerEdgePadding()
    val corner = playerDim(PlayerDims.VS_8)
    val padH = playerDim(PlayerDims.VS_12)
    val padV = playerDim(PlayerDims.VS_10)
    val gap = playerDim(PlayerDims.VS_5)
    val columnGap = playerDim(PlayerDims.VS_30)
    val labelGap = playerDim(PlayerDims.VS_15)
    val lineSize = playerTextSize(PlayerDims.TS_18)
    val landscape = screenOrientationLandscape()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val baseStyle = MiuixTheme.textStyles.footnote1
    val leftLabels = state.infoOsdLeft.map { it.first }
    val rightLabels = state.infoOsdRight.map { it.first }
    val leftLabelWidth = remember(measurer, density, lineSize, baseStyle, leftLabels) {
        with(density) { labelWidthPx(leftLabels, measurer, baseStyle, lineSize).toDp() }
    }
    val rightLabelWidth = remember(measurer, density, lineSize, baseStyle, rightLabels) {
        with(density) { labelWidthPx(rightLabels, measurer, baseStyle, lineSize).toDp() }
    }
    val safeStart = if (landscape) OSD_SAFE_INSET else 0.dp
    val safeTop = if (landscape) 0.dp else OSD_SAFE_INSET
    val contentLimit = (maxWidth - edge - safeStart - padH).coerceAtLeast(0.dp)
    val groupLimit = if (landscape) {
        ((contentLimit - columnGap).coerceAtLeast(0.dp) / 2f)
    } else {
        contentLimit
    }
    val tapModifier = if (visible) {
        Modifier.pointerInput(Unit) { detectTapGestures(onTap = { actions.onInfoOsdClicked() }) }
    } else {
        Modifier
    }
    // OSD 玻璃：官方 dialog 档——material/stroke 经
    // GlassDialogDefaults dynamic 染色/Small 描边、style 固定
    // GlassDefaults.Style；整面包 PlayerDarkTheme 使 material
    // 恒深色保白字可读，backdrop 恒 null 不采样视频。
    Box(Modifier.align(Alignment.TopStart)) {
    PlayerDarkTheme {
    Column(
        modifier = Modifier
            .padding(end = edge)
            .widthIn(max = maxWidth - edge)
            .glassPanel(
                backdrop = null,
                shape = GlassShape(
                    topStart = 0.dp,
                    topEnd = 0.dp,
                    bottomEnd = corner,
                    bottomStart = corner,
                ),
                style = GlassDefaults.Style,
                alpha = 1f,
                material = GlassDialogDefaults.material(),
                stroke = GlassDialogDefaults.stroke(),
                shading = false,
                fallback = Modifier
                    .clip(
                        GlassShape(
                            topStart = 0.dp,
                            topEnd = 0.dp,
                            bottomEnd = corner,
                            bottomStart = corner,
                        )
                    )
                    .background(rememberPlayerDarkColors().surfaceContainer),
            )
            .then(tapModifier)
            .padding(start = safeStart, end = padH, top = safeTop, bottom = padV),
        verticalArrangement = Arrangement.spacedBy(gap),
    ) {
        if (landscape) {
            Row(horizontalArrangement = Arrangement.spacedBy(columnGap)) {
                OsdGroup(state.infoOsdLeft, leftLabelWidth, labelGap, gap, lineSize, groupLimit)
                OsdGroup(state.infoOsdRight, rightLabelWidth, labelGap, gap, lineSize, groupLimit)
            }
        } else {
            OsdGroup(state.infoOsdLeft, leftLabelWidth, labelGap, gap, lineSize, groupLimit)
            OsdGroup(state.infoOsdRight, rightLabelWidth, labelGap, gap, lineSize, groupLimit)
        }
        state.infoOsdFooter?.let { OsdFooterLine(it, leftLabelWidth, labelGap, lineSize, contentLimit) }
    }
    }
    }
}

private fun labelWidthPx(
    labels: List<String>,
    measurer: TextMeasurer,
    baseStyle: TextStyle,
    size: TextUnit,
): Int {
    if (labels.isEmpty()) return 0
    val style = baseStyle.copy(fontSize = size)
    return labels.maxOfOrNull { measurer.measure(it, style, softWrap = false).size.width } ?: 0
}

@Composable
private fun OsdGroup(
    lines: List<Pair<String, String>>,
    labelWidth: Dp,
    labelGap: Dp,
    gap: Dp,
    size: TextUnit,
    groupLimit: Dp,
) {
    if (lines.isEmpty()) return
    val valueLimit = (groupLimit - labelWidth - labelGap).coerceAtLeast(0.dp)
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        lines.forEach { line ->
            // 官方 BasicComponent 行高档 56dp + 合并语义（标签+值一读）。
            Row(
                modifier = Modifier
                    .heightIn(min = 56.dp)
                    .semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OsdLabel(line.first, size, Modifier.width(labelWidth))
                Spacer(Modifier.width(labelGap))
                OsdValue(line.second, size, Modifier.widthIn(max = valueLimit), OSD_VALUE_MAX_LINES)
            }
        }
    }
}

@Composable
private fun OsdFooterLine(
    line: Pair<String, String>,
    labelWidth: Dp,
    labelGap: Dp,
    size: TextUnit,
    contentLimit: Dp,
) {
    val valueLimit = (contentLimit - labelWidth - labelGap).coerceAtLeast(0.dp)
    Row(
        modifier = Modifier
            .heightIn(min = 56.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        OsdLabel(line.first, size, Modifier.width(labelWidth))
        Spacer(Modifier.width(labelGap))
        OsdValue(line.second, size, Modifier.widthIn(max = valueLimit), OSD_VALUE_MAX_LINES)
    }
}

@Composable
private fun OsdLabel(text: String, size: TextUnit, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier,
        color = Color.White.copy(alpha = OSD_LABEL_ALPHA),
        style = MiuixTheme.textStyles.footnote1,
        fontSize = size,
        maxLines = 1,
    )
}

@Composable
private fun OsdValue(text: String, size: TextUnit, modifier: Modifier = Modifier, maxLines: Int) {
    Text(
        text = text,
        modifier = modifier,
        color = Color.White,
        style = MiuixTheme.textStyles.footnote1,
        fontSize = size,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
