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
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.platform.htmlToPlainText
import com.github.avbox.osc.ui.platform.isBlurSupported
import com.github.avbox.osc.ui.theme.LocalGlassConfig
import com.github.avbox.osc.ui.theme.continuousCapsule
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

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

internal val DetailTopBarFallbackColor: Color = Color.Black.copy(alpha = 0.38f)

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
    val glassActive = LocalGlassConfig.current.controlsEnabled && isBlurSupported()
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
                .glassTopBarSurface(continuousCapsule(), DetailTopBarFallbackColor)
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
                painter = painterResource(Res.drawable.ic_arrow_down),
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
