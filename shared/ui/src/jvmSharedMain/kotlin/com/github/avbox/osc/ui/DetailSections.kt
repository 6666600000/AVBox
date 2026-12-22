package com.github.avbox.osc.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AVBoxOptionMenu
import com.github.avbox.osc.ui.components.glassSurface
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.platform.htmlToPlainText
import com.github.avbox.osc.ui.platform.isBlurSupported
import com.github.avbox.osc.ui.theme.continuousCapsule
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
internal fun SectionTitleIcon(painter: Painter) {
    Icon(
        painter = painter,
        contentDescription = null,
        tint = MiuixTheme.colorScheme.onSurface,
        modifier = Modifier.size(22.dp),
    )
}

@Composable
internal fun SectionTitleIcon(imageVector: ImageVector) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = MiuixTheme.colorScheme.onSurface,
        modifier = Modifier.size(22.dp),
    )
}

@Composable
internal fun detailCardColor(): Color =
    MiuixTheme.colorScheme.surfaceContainer

internal val DetailItemHeight = 70.dp
internal val DetailItemMinWidth = 160.dp

/**
 * 详情顶栏玻璃控件的不透明回退色（无 backdrop 注入或系统不支持
 * 模糊时）：与全站玻璃回退一致取 surfaceContainer。此前是黑色
 * 38%，但 miuixGlassBar 回退会把 alpha 强制为 1，成了纯黑块。
 */
@Composable
internal fun detailTopBarFallbackColor(): Color =
    MiuixTheme.colorScheme.surfaceContainer

/**
 * B2 玻璃信息面板分段：信息区/选集/演员/分类各为一段同材料
 * 玻璃面，采样页级 PosterBackdrop 录制层拼成连续面板。无阴影，
 * 分段间靠 2dp 上拉重叠盖住描边接缝（见 DetailContent）。
 */
@Composable
internal fun Modifier.detailGlassPanel(shape: androidx.compose.ui.graphics.Shape): Modifier =
    glassSurface(
        shape = shape,
        fallbackColor = MiuixTheme.colorScheme.surfaceContainer,
        pressEffect = false,
        shadow = false,
    )

@Composable
internal fun DetailSourceCapsule(
    sourceChips: List<DetailSourceChip>,
    currentSourceName: String?,
    sourcesSearching: Boolean,
    onSourceSwitch: (String, String) -> Unit,
    onSourceSheetOpen: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    val entries = remember(sourceChips, currentSourceName) {
        buildList {
            if (currentSourceName != null && sourceChips.none { it.current }) {
                add(DetailSourceChip("", currentSourceName, current = true))
            }
            addAll(sourceChips)
        }
    }
    val glassActive = isBlurSupported()
    val contentColor = if (glassActive) MiuixTheme.colorScheme.onSurface else Color.White
    val iconColor = if (glassActive) MiuixTheme.colorScheme.onSurfaceContainerVariant else Color.White.copy(alpha = 0.85f)
    val label = currentSourceName
        ?: if (sourcesSearching) {
            stringResource(Res.string.detail_finding_source)
        } else {
            stringResource(Res.string.detail_switch_source)
        }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .height(40.dp)
                .widthIn(max = 200.dp)
                .glassTopBarSurface(continuousCapsule(), detailTopBarFallbackColor())
                .clickable(enabled = entries.isNotEmpty()) {
                    onSourceSheetOpen()
                    expanded = true
                }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MiuixTheme.textStyles.body2,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            Spacer(Modifier.width(2.dp))
            Icon(
                painter = rememberSymbolPainter(MiuixIcons.Symbol.ArrowDown),
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(20.dp),
            )
        }
        Box(modifier = Modifier.align(Alignment.BottomEnd)) {
            AVBoxOptionMenu(
                expanded = expanded,
                options = entries.map { it.name },
                selectedIndex = entries.indexOfFirst { it.current },
                onSelect = { index ->
                    expanded = false
                    entries.getOrNull(index)?.takeIf { !it.current && it.key.isNotEmpty() }?.let {
                        onSourceSwitch(it.key, it.id)
                    }
                },
                onDismissRequest = { expanded = false },
            )
        }
    }
}

private val CR_LINK_REGEX = Regex("\\[a=cr:(?:\\{.*?\\}|\\[.*?\\])/](.*?)\\[/a]")
private val WHITESPACE_REGEX = Regex("\\s")

internal fun removeHtmlTag(info: String?): String {
    if (info.isNullOrEmpty()) return ""
    var text = info.replace(CR_LINK_REGEX, "$1")
    text = htmlToPlainText(text)
    return text.replace(WHITESPACE_REGEX, "")
}
