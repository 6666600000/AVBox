package com.github.avbox.osc.ui.md3host

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.UnfoldMore

/** 基础行配色（标题/摘要色）。 */
class BasicComponentColors(
    val titleColor: Color,
    val summaryColor: Color,
)

/** 基础行默认（insideMargin 16/8 同 md3 BasicComponent）。 */
object BasicComponentDefaults {
    // 同 md3 BasicComponent InsideMargin（16,8）：下拉行与
    // 普通设置行同几何（设置27条①，旧纵 12 使行高 +8）。
    val InsideMargin: PaddingValues =
        PaddingValues(horizontal = 16.dp, vertical = 8.dp)

    @Composable
    @ReadOnlyComposable
    fun titleColor(): BasicComponentColors = BasicComponentColors(
        titleColor = MaterialTheme.colorScheme.onSurface,
        summaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )

    @Composable
    @ReadOnlyComposable
    fun summaryColor(): BasicComponentColors = BasicComponentColors(
        titleColor = MaterialTheme.colorScheme.onSurface,
        summaryColor = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

/**
 * 下拉选择行：行形态自组，菜单官方分组版。
 * 行形态同 md3 BasicComponent 几何（最小高无摘要 56/
 * 有摘要 64、insideMargin 16/8、start/end 间距 16、标题
 * bodyLarge Medium、摘要 13/18 最多 2 行、徽章行标题 x72）：
 * 标题/摘要 + 当前值（值→箭头 8）+ 上下箭头，Role.DropdownList；
 * 点击展开官方 Expressive 分组菜单（锚点行右端）；
 * 打开期间行不可再点（只开不 toggle）；空选项自动
 * 禁用；选中回调并关闭。
 */
@Composable
fun Md3DropdownPreference(
    onSelectedIndexChange: (Int) -> Unit,
    items: List<String>,
    selectedIndex: Int,
    title: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    showValue: Boolean = true,
    titleColor: BasicComponentColors = BasicComponentDefaults.titleColor(),
    summary: String? = null,
    summaryColor: BasicComponentColors = BasicComponentDefaults.summaryColor(),
    startAction: @Composable (() -> Unit)? = null,
    bottomAction: @Composable (() -> Unit)? = null,
    insideMargin: PaddingValues = BasicComponentDefaults.InsideMargin,
    onExpandedChange: ((Boolean) -> Unit)? = null,
) {
    val expandedState = remember { mutableStateOf(false) }
    val currentOnSelected by rememberUpdatedState(onSelectedIndexChange)
    val currentOnExpandedChange by rememberUpdatedState(onExpandedChange)
    val rowEnabled = enabled && items.isNotEmpty()
    val valueText = items.getOrNull(selectedIndex).orEmpty()

    LaunchedEffect(expandedState.value) {
        currentOnExpandedChange?.invoke(expandedState.value)
    }

    val rowSource = remember { MutableInteractionSource() }
    // 展开箭头旋转：UnfoldMore 上下对称，旋转 180°
    // 视觉等价但给展开/收起一个 spatial 过渡读数；
    // 值区文字随选中变化走 animateContentSize 防跳宽
    // 在 BasicComponent 行内不适用（weight 布局），此处
    // 仅箭头。
    val arrowRotation by animateFloatAsState(
        targetValue = if (expandedState.value) 180f else 0f,
        animationSpec = Md3Motion.defaultSpatial(),
        label = "dropdownArrow",
    )
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .pressMorph(rowSource, rowEnabled)
                // 同 BasicComponent 最小高：无摘要 56/有摘要 64（①）。
                .heightIn(min = if (summary != null) 64.dp else 56.dp)
                .clickable(
                    interactionSource = rowSource,
                    indication = ripple(),
                    enabled = rowEnabled,
                    onClick = { expandedState.value = true },
                )
                .semantics { role = Role.DropdownList }
                .padding(insideMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (startAction != null) {
                startAction()
                // 同 BasicComponent start 间距 16：徽章行标题
                // 左缘 16+40+16=72 与普通行对列（①，旧 12 为 68）。
                Spacer(modifier = Modifier.width(16.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    // 同 BasicComponent 标题 bodyLarge Medium（①）。
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                    ),
                    // 空选项亦置灰（⑭）：色档读 rowEnabled 非 enabled。
                    color = if (rowEnabled) {
                        titleColor.titleColor
                    } else {
                        titleColor.titleColor.copy(alpha = 0.38f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (summary != null) {
                    Text(
                        text = summary,
                        // 同 BasicComponent 摘要 13/18、最多 2 行（①②）。
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                        ),
                        color = if (rowEnabled) {
                            summaryColor.summaryColor
                        } else {
                            summaryColor.summaryColor.copy(alpha = 0.38f)
                        },
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            // 同 BasicComponent end 间距 16（正文→值区），
            // 值→箭头 8 同回退行（①，旧 0/4）。
            Spacer(modifier = Modifier.width(16.dp))
            if (showValue && valueText.isNotEmpty()) {
                Text(
                    text = valueText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (rowEnabled) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f)
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            // 上下箭头：Material Symbols 库 UnfoldMore 24dp，
            // 与跳转 chevron 同盒宽同色档、右缘对齐。
            Icon(
                imageVector = Icons.Rounded.Filled.UnfoldMore,
                contentDescription = null,
                // 次级灰收敛（⑳⑥）：箭头同值区 onSurfaceVariant，
                // 禁用/空选项 38%（旧标题色 60%/30% 两档灰）。
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                    alpha = if (rowEnabled) 1f else 0.38f,
                ),
                modifier = Modifier
                    .size(24.dp)
                    .graphicsLayer { rotationZ = arrowRotation },
            )
        }
        // 官方分组菜单锚点：行右端零尺寸 Box，
        // 菜单在行下方靠右展开。
        Box(modifier = Modifier.align(Alignment.End)) {
            OfficialMenuPopup(
                expanded = expandedState.value,
                onDismissRequest = { expandedState.value = false },
            ) {
                OfficialMenuGroup {
                    items.forEachIndexed { index, item ->
                        OfficialSelectableMenuItem(
                            text = item,
                            selected = index == selectedIndex,
                            index = index,
                            count = items.size,
                            onClick = {
                                expandedState.value = false
                                currentOnSelected(index)
                            },
                        )
                    }
                }
            }
        }
        bottomAction?.invoke()
    }
}
