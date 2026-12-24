package com.github.avbox.osc.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.CookieBadge
import com.github.avbox.osc.ui.md3.Icon
import com.github.avbox.osc.ui.md3.InputField
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.rememberSymbolPainter
import com.github.avbox.osc.ui.md3.SearchBar
import com.github.avbox.osc.ui.md3.SearchClearButton
import com.github.avbox.osc.ui.md3.SearchBarDefaults
import com.github.avbox.osc.ui.md3.Text
import com.github.avbox.osc.ui.md3.Md3Theme

/**
 * 搜索输入体：官方 miuix [InputField]（45dp 最小高、17sp、
 * leading/trailing 16/8dp 内边距均为官方默认），不再自组
 * BasicTextField。玻璃面仍垫在底下（顶栏槽位采样
 * LocalGlassBackdrop 真模糊、无宿主时不透明回退，宿主接线属
 * 玻璃宿主范围未动），故 InputField 底色传透明让玻璃透出。
 *
 * 主搜索传 [onCancel] 时按官方仓库 example
 * `component/SearchBarSection.kt`（v0.9.5-rc06）组装官方
 * [SearchBar]，且整组位于页面内容区、不入顶栏槽：
 * InputField 聚焦展开、outsideEndAction 显示 primary
 * 「取消」（example 同款 end 12dp）、系统返回先收起展开态
 * （官方 NavigationBackHandler，expanded 时才启用）；
 * 展开内容（历史/热搜/建议空闲页）由 SearchBar 自身
 * [content] 槽承接，收起后结果区在 SearchBar 下方呈现。
 * insideMargin 用官方默认（SearchBarDefaults.InsideMargin
 * 12dp 横向），不再归零迁就顶栏宿主间距。取消字号取
 * example 的 17sp，字重按全站 HyperOS 上限 Medium
 * （example 为 Bold）。内容区内 LocalGlassBackdrop 为
 * null（录制层内不自采样），玻璃面走不透明回退
 * surfaceContainerHigh，同官方 InputField 默认面色。
 *
 * 不传 [onCancel] 的复用方（首页订阅抽屉内筛选）保持裸
 * InputField：抽屉内不应让 SearchBar 的返回处理截获系统
 * 返回、把关抽屉变成收搜索。清除钮用官方
 * [SearchClearButton]，trailing 槽位（布局切换/订阅菜单）
 * 跟在其后，内距按官方 SearchBarDefaults
 * TrailingIconStart/EndPadding；leading 不传自定义，用官方
 * 默认搜索图标。玻璃统一顶栏 bar 档（miuixGlassBar：
 * GlassTopAppBarDefaults buttonMaterial/buttonStroke），
 * 面色 surfaceContainerHigh（官方 buttonFill 口径，保留
 * HyperOS 色板角色）。
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String = stringResource(Res.string.search_field_hint),
    trailing: (@Composable () -> Unit)? = null,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val colors = Md3Theme.colorScheme
    var internalExpanded by remember { mutableStateOf(false) }
    val isExpanded = expanded ?: internalExpanded
    val updateExpanded: (Boolean) -> Unit = { next ->
        if (onExpandedChange != null) {
            onExpandedChange(next)
        } else {
            internalExpanded = next
        }
    }
    if (onCancel == null) {
        SearchInputField(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = onSearch,
            hint = hint,
            trailing = trailing,
            expanded = isExpanded,
            onExpandedChange = updateExpanded,
            modifier = modifier,
        )
    } else {
        SearchBar(
            inputField = {
                SearchInputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    hint = hint,
                    trailing = trailing,
                    expanded = isExpanded,
                    onExpandedChange = updateExpanded,
                    modifier = Modifier,
                )
            },
            onExpandedChange = updateExpanded,
            modifier = modifier,
            expanded = isExpanded,
            outsideEndAction = {
                Text(
                    modifier = Modifier
                        .padding(end = 12.dp)
                        .clickable(
                            interactionSource = null,
                            indication = null,
                            onClick = onCancel,
                        ),
                    text = stringResource(Res.string.common_cancel),
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.primary,
                )
            },
        ) {
            content()
        }
    }
}

@Composable
private fun SearchInputField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    hint: String,
    trailing: (@Composable () -> Unit)?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier,
) {
    val colors = Md3Theme.colorScheme
    val glass = Modifier.miuixGlassBar(cornerRadius = 999.dp, fallbackColor = colors.surfaceContainerHigh)
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(glass),
        )
        InputField(
            query = query,
            onQueryChange = onQueryChange,
            onSearch = { onSearch() },
            expanded = expanded,
            onExpandedChange = onExpandedChange,
            label = hint,
            color = Color.Transparent,
            trailingIcon = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(
                        start = SearchBarDefaults.TrailingIconStartPadding,
                        end = 8.dp,
                    ),
                ) {
                    if (query.isNotEmpty()) {
                        SearchClearButton(
                            onClick = { onQueryChange("") },
                            contentDescription = stringResource(Res.string.common_clear),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    if (trailing != null) {
                        trailing()
                        Spacer(modifier = Modifier.width(4.dp))
                    }
                    // 加强版搜索 cookie 提交钮（38dp，主色实心）。
                    CookieBadge(
                        size = 38.dp,
                        containerColor = colors.primary,
                        onClick = { onSearch() },
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(Md3Icons.Symbol.Search),
                            contentDescription = stringResource(Res.string.common_search),
                            tint = colors.onPrimary,
                            modifier = Modifier.size(19.dp),
                        )
                    }
                }
            },
        )
    }
}
