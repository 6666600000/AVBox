package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.InputField
import com.github.avbox.osc.ui.md3.SearchBar
import com.github.avbox.osc.ui.md3.SearchClearButton
import com.github.avbox.osc.ui.md3.SearchBarDefaults
import com.github.avbox.osc.ui.md3.Md3Theme
import com.github.avbox.osc.ui.platform.PlatformBackHandler

/**
 * 搜索输入体（全规范批 5 G12）：MD3 SearchBar 形态——高 48
 * （A48 登记偏离 MD3 56，真源 SearchBarDefaults）、
 * 全胶囊、surfaceContainer（① 与首页栏/底栏同档）、
 * leading 22 图标、占位 15
 * （真 48 自组 InputField，文字居中不裁），无第二实心提交钮（cookie 提交钮
 * 已清除，提交走键盘 IME action）；清除钮 48 触控。
 * 主搜索传 [onCancel] 时展开态右侧标准 TextButton「取消」
 * （48 触控、labelLarge、primary 文字+state layer），展开
 * 内容（历史/热搜/建议）由 content 槽承接、divider 分隔。
 * 不传 [onCancel] 的复用方（抽屉内筛选）保持裸 InputField，
 * 不截获系统返回；传 [onCancel] 的主搜索展开态返回同取消。trailing 槽（布局切换/订阅菜单）跟在
 * 清除钮之后。[leadingIcon] 默认 null 走放大镜；传自定义
 * （如搜索页返回箭头钮）替代放大镜，其余复用方不变。
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String = stringResource(Res.string.search_field_hint),
    leadingIcon: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    expanded: Boolean? = null,
    onExpandedChange: ((Boolean) -> Unit)? = null,
    onCancel: (() -> Unit)? = null,
    showExpandedContent: Boolean = true,
    // 栏外横距：默认官方 16；宿主已自理横距（如搜索页
    // 返回钮同行 Row）时传 0，避免双叠。
    insideMargin: DpSize = SearchBarDefaults.InsideMargin,
    content: @Composable ColumnScope.() -> Unit = {},
) {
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
            leadingIcon = leadingIcon,
            trailing = trailing,
            expanded = isExpanded,
            onExpandedChange = updateExpanded,
            modifier = modifier,
        )
    } else {
        // 展开态系统返回同取消（原原生 InputField 的
        // NavigationBackHandler 语义，自组后在此承接；
        // components↔platform 为存量互导，md3 真源不引平台层）。
        PlatformBackHandler(enabled = isExpanded) {
            updateExpanded(false)
        }
        SearchBar(
            inputField = {
                SearchInputField(
                    query = query,
                    onQueryChange = onQueryChange,
                    onSearch = onSearch,
                    hint = hint,
                    leadingIcon = leadingIcon,
                    trailing = trailing,
                    expanded = isExpanded,
                    onExpandedChange = updateExpanded,
                    modifier = Modifier,
                )
            },
            onExpandedChange = updateExpanded,
            modifier = modifier,
            expanded = isExpanded,
            showExpandedContent = showExpandedContent,
            insideMargin = insideMargin,
            outsideEndAction = {
                TextButton(
                    text = stringResource(Res.string.common_cancel),
                    onClick = onCancel,
                    minHeight = 48.dp,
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
    leadingIcon: (@Composable () -> Unit)?,
    trailing: (@Composable () -> Unit)?,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier,
) {
    val colors = Md3Theme.colorScheme
    InputField(
        query = query,
        onQueryChange = onQueryChange,
        onSearch = { onSearch() },
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        label = hint,
        leadingIcon = leadingIcon,
        // SearchBar A48 高 + surfaceContainer（①⑫ 灰面收口）。
        // InputField 自组真 48 居中，exact height 与内部恒高一致，
        // 不再钳原生 min 56 件（占位/输入文字上下裁切）。
        color = colors.surfaceContainer,
        modifier = modifier.height(SearchBarDefaults.InputFieldMinHeight),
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
                }
                if (trailing != null) {
                    if (query.isNotEmpty()) Spacer(modifier = Modifier.width(4.dp))
                    trailing()
                }
            }
        },
    )
}
