package com.github.avbox.osc.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.osc.bean.SourceBean
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.HomeLayout
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val SourceCardShapeLeft = RoundedCornerShape(
    topStart = 16.dp,
    bottomStart = 16.dp,
    topEnd = 4.dp,
    bottomEnd = 4.dp,
)

private val SourceCardShapeRight = RoundedCornerShape(
    topStart = 4.dp,
    bottomStart = 4.dp,
    topEnd = 16.dp,
    bottomEnd = 16.dp,
)

private val ExactCardShape = RoundedCornerShape(16.dp)

@Composable
fun SearchSettingsSheet(
    sources: List<SourceBean>,
    selected: Set<String>,
    onApplySelection: (Set<String>) -> Unit,
    exactMatch: Boolean,
    onExactMatchChange: (Boolean) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    showPosterStyle: Boolean = true,
    homeLayout: HomeLayout = HomeLayout.Horizontal,
    onHomeLayoutChange: (HomeLayout) -> Unit = {},
) {
    val allKeys = remember(sources) { sources.map { it.key.orEmpty() }.toSet() }

    val maxSheetHeight = (screenHeightDp() * 0.7f).dp

    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.search_settings),
        containerColor = MiuixTheme.colorScheme.surfaceContainer,
        modifier = modifier.heightIn(max = maxSheetHeight),
        headerContent = if (showPosterStyle) {
            {
                Text(
                    text = stringResource(Res.string.search_home_poster),
                    style = MiuixTheme.textStyles.headline1,
                    color = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp),
                )
                CapsuleSegmentedButton(
                    options = listOf(
                        SegmentOption(
                            label = stringResource(Res.string.search_layout_horizontal),
                            value = HomeLayout.Horizontal,
                            iconPainter = rememberSymbolPainter(MiuixIcons.Symbol.HorizontalSplit),
                        ),
                        SegmentOption(
                            label = stringResource(Res.string.search_layout_vertical),
                            value = HomeLayout.Vertical,
                            iconPainter = rememberSymbolPainter(MiuixIcons.Symbol.VerticalSplit),
                        ),
                    ),
                    selectedValue = homeLayout,
                    onOptionSelected = onHomeLayoutChange,
                    style = SegmentStyle.Separated,
                    containerColor = MiuixTheme.colorScheme.surfaceContainerHigh,
                    pressMorph = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
                )
            }
        } else {
            null
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            SettingsGroup(title = null) {
                SettingsCard(
                    position = SettingsCardPosition.SINGLE,
                    color = MiuixTheme.colorScheme.surfaceContainerHigh,
                    shape = ExactCardShape,
                ) {
                    SettingsSwitchRow(
                        title = stringResource(Res.string.search_exact),
                        checked = exactMatch,
                        onCheckedChange = onExactMatchChange,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(Res.string.search_sites),
                        style = MiuixTheme.textStyles.headline1,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (selected.isEmpty()) {
                            stringResource(Res.string.search_sites_none_hint)
                        } else {
                            stringResource(Res.string.search_sites_selected_hint, selected.size, allKeys.size)
                        },
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                TextButton(text = stringResource(Res.string.common_select_all), onClick = { onApplySelection(allKeys) })
                TextButton(text = stringResource(Res.string.common_invert_selection), onClick = { onApplySelection(allKeys - selected) })
            }
            if (sources.isEmpty()) {
                Text(
                    text = stringResource(Res.string.search_sites_empty),
                    style = MiuixTheme.textStyles.body1,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    sources.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            val left = pair[0]
                            val leftKey = left.key.orEmpty()
                            SourceCard(
                                name = left.name?.takeIf { it.isNotEmpty() } ?: leftKey,
                                selected = leftKey in selected,
                                dotOnLeft = true,
                                shape = SourceCardShapeLeft,
                                onClick = {
                                    onApplySelection(
                                        if (leftKey in selected) selected - leftKey else selected + leftKey,
                                    )
                                },
                                modifier = Modifier.weight(1f),
                            )
                            val right = pair.getOrNull(1)
                            if (right != null) {
                                val rightKey = right.key.orEmpty()
                                SourceCard(
                                    name = right.name?.takeIf { it.isNotEmpty() } ?: rightKey,
                                    selected = rightKey in selected,
                                    dotOnLeft = false,
                                    shape = SourceCardShapeRight,
                                    onClick = {
                                        onApplySelection(
                                            if (rightKey in selected) selected - rightKey else selected + rightKey,
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SourceCard(
    name: String,
    selected: Boolean,
    dotOnLeft: Boolean,
    shape: Shape,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = shape,
        color = MiuixTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = name,
                style = MiuixTheme.textStyles.body2.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                ),
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp),
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(if (dotOnLeft) Alignment.CenterStart else Alignment.CenterEnd)
                        .padding(horizontal = 12.dp)
                        .size(14.dp)
                        .border(2.dp, MiuixTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MiuixTheme.colorScheme.primary, CircleShape),
                    )
                }
            }
        }
    }
}
