package com.github.avbox.osc.ui

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.github.avbox.osc.ui.components.AVBoxOptionMenu
import com.github.avbox.osc.ui.components.glassTopBarSurface
import com.github.avbox.osc.ui.platform.htmlToPlainText
import com.github.avbox.osc.ui.theme.continuousCapsule
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.Card
import com.github.avbox.osc.ui.md3glass.GlassTopAppBarDefaults
import com.github.avbox.osc.ui.md3.CardDefaults
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.md3.squircleBorder
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.Role

@Composable
internal fun SectionTitleIcon(painter: Painter) {
    Icon(
        painter = painter,
        contentDescription = null,
        tint = Md3Theme.colorScheme.onSurface,
            )
}

@Composable
internal fun SectionTitleIcon(imageVector: ImageVector) {
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = Md3Theme.colorScheme.onSurface,
            )
}

@Composable
internal fun detailCardColor(): Color =
    Md3Theme.colorScheme.surfaceContainer

internal val DetailItemHeight = 70.dp
internal val DetailCardHorizontalMargin = 12.dp
internal val DetailCardSpacing = 12.dp
internal val DetailItemMinWidth = 160.dp

/**
 * 详情顶栏玻璃控件的不透明回退色（无 backdrop 注入或 API<31
 * 不支持模糊时）：surfaceContainerHigh（浅 #F2F2F2/深
 * #2C2C2E，与全站玻璃顶栏钮统一），控件
 * 字色恒 onSurface 跟随（见 DetailHeroTopActions 与下方源
 * 胶囊），不再无模糊时强制白字压白底。纯黑模式回退为黑，
 * 白字仍可读，边界靠玻璃描边。
 */
@Composable
internal fun detailTopBarFallbackColor(): Color =
    // 与全站玻璃顶栏钮面色统一 surfaceContainerHigh（官方
    // buttonFill 口径），不再 surfaceContainer 一档。
    Md3Theme.colorScheme.surfaceContainerHigh

/**
 * A 白卡流分段卡：选集/演员/分类各自一张官方 Card（圆角
 * CardDefaults.CornerRadius 16dp、卡面 surfaceContainer 浅白/
 * 深 #1C1C1E），横向边距 12dp、与上一张卡间隔 12dp 灰画布。
 * 纯黑模式卡面与画布同为 #000，靠 1dp dividerLine 官方描边
 * 分界（深浅档同描边，浅色 #EDEDED 不抢眼）。内容为空的
 * 分区不调用本容器，不留空卡（见 DetailTmdbSections）。
 */
@Composable
internal fun DetailWhiteCard(content: @Composable () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = DetailCardHorizontalMargin,
                end = DetailCardHorizontalMargin,
                top = DetailCardSpacing,
            )
            // 纯黑分界：官方分隔档 0.75dp dividerLine squircle 描边。
            .squircleBorder(
                width = 0.75.dp,
                color = Md3Theme.colorScheme.dividerLine,
                cornerRadius = CardDefaults.CornerRadius,
            ),
        cornerRadius = CardDefaults.CornerRadius,
        colors = CardDefaults.defaultColors(
            color = Md3Theme.colorScheme.surfaceContainer,
            contentColor = Md3Theme.colorScheme.onSurface,
        ),
        insideMargin = PaddingValues(0.dp),
    ) {
        Column(modifier = Modifier.padding(bottom = 16.dp)) {
            content()
        }
    }
}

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
    // 字色恒跟随主题 onSurface：有模糊时压玻璃、无模糊时压
    // surfaceContainerHigh 回退底，深浅/纯黑都可读。
    val contentColor = Md3Theme.colorScheme.onSurface
    val label = currentSourceName
        ?: if (sourcesSearching) {
            stringResource(Res.string.detail_finding_source)
        } else {
            stringResource(Res.string.detail_switch_source)
        }
    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                // 高度与玻璃顶栏钮统一官方 ButtonSize 44dp
                // （原 40dp 与返回钮/沉浸动作胶囊错位）。
                .height(GlassTopAppBarDefaults.ButtonSize)
                .widthIn(max = 200.dp)
                .glassTopBarSurface(continuousCapsule(), detailTopBarFallbackColor())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = LocalIndication.current,
                    enabled = entries.isNotEmpty(),
                    role = Role.Button,
                ) {
                    onSourceSheetOpen()
                    expanded = true
                }
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = Md3Theme.textStyles.body2,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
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
                // 锚点已在胶囊底末角，面板须 End 右缘对齐
                // 胶囊右缘（原 Start 从胶囊右缘向右展开越屏）；
                // anchorOffset 0 = 胶囊下 4dp 内部间隙。
                horizontalAlignment = Alignment.End,
                anchorOffset = 0.dp,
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
