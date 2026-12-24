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
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3glass.GlassDialogDefaults
import com.github.avbox.osc.ui.md3glass.glassPanel
import com.github.avbox.osc.ui.md3glass.GlassDefaults
import com.github.avbox.osc.ui.md3glass.GlassShape
import com.github.avbox.osc.ui.md3.Md3Theme
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.semantics

private const val OSD_VALUE_MAX_LINES = 3
private val OSD_SAFE_INSET = 40.dp

@Composable
fun BoxScope.PlayerInfoOsd(state: PlayerUiState, actions: PlayerActions, maxWidth: Dp) {
    val visible = state.infoOsdVisible
    val edge = playerEdgePadding()
    // 圆角取播放器面板档 VS_12，四角一致（原顶角直角贴边退役）。
    val corner = playerDim(PlayerDims.VS_12)
    val padH = playerDim(PlayerDims.VS_12)
    val padV = playerDim(PlayerDims.VS_10)
    val gap = playerDim(PlayerDims.VS_5)
    val columnGap = playerDim(PlayerDims.VS_30)
    val labelGap = playerDim(PlayerDims.VS_15)
    val lineSize = playerTextSize(PlayerDims.TS_18)
    val landscape = screenOrientationLandscape()
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val baseStyle = Md3Theme.textStyles.footnote1
    val leftLabels = state.infoOsdLeft.map { it.first }
    val rightLabels = state.infoOsdRight.map { it.first }
    val leftLabelWidth = remember(measurer, density, lineSize, baseStyle, leftLabels) {
        with(density) { labelWidthPx(leftLabels, measurer, baseStyle, lineSize).toDp() }
    }
    val rightLabelWidth = remember(measurer, density, lineSize, baseStyle, rightLabels) {
        with(density) { labelWidthPx(rightLabels, measurer, baseStyle, lineSize).toDp() }
    }
    // 外边距 padH/padV 使四角圆角完整露出；安全内缩相应扣减，
    // 文字列总位移与旧贴边形态一致。
    val safeStart = if (landscape) (OSD_SAFE_INSET - padH).coerceAtLeast(0.dp) else 0.dp
    val safeTop = if (landscape) 0.dp else (OSD_SAFE_INSET - padV).coerceAtLeast(0.dp)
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
            .padding(start = padH, top = padV, end = edge)
            .widthIn(max = maxWidth - edge - padH)
            .glassPanel(
                backdrop = null,
                shape = GlassShape(corner),
                style = GlassDefaults.Style,
                alpha = 1f,
                material = GlassDialogDefaults.material(),
                stroke = GlassDialogDefaults.stroke(),
                shading = false,
                fallback = Modifier
                    .clip(GlassShape(corner))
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
            // OSD 为只读信息面非可点行：不套 BasicComponent 56dp
            // 行高，行高随字阶、行距 gap 收密度；合并语义保留。
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {},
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
        modifier = Modifier.semantics(mergeDescendants = true) {},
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
        // 标签色走官方摘要色（PlayerDarkTheme 内恒深色档），不再自定 alpha。
        color = Md3Theme.colorScheme.onSurfaceVariantSummary,
        style = Md3Theme.textStyles.footnote1,
        fontSize = size,
        maxLines = 1,
    )
}

@Composable
private fun OsdValue(text: String, size: TextUnit, modifier: Modifier = Modifier, maxLines: Int) {
    Text(
        text = text,
        modifier = modifier,
        color = Md3Theme.colorScheme.onBackground,
        style = Md3Theme.textStyles.footnote1,
        fontSize = size,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
    )
}
