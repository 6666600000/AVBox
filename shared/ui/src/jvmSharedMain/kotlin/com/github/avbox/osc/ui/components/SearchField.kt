package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import com.github.avbox.osc.ui.md3.TextButton
import com.github.avbox.osc.ui.md3.InputField
import com.github.avbox.osc.ui.md3.SearchBar
import com.github.avbox.osc.ui.md3.SearchClearButton
import com.github.avbox.osc.ui.md3.SearchBarDefaults
import com.github.avbox.osc.ui.md3.Md3Theme

/**
 * 搜索输入体（全规范批 5 G12）：MD3 SearchBar 形态——高 56、
 * 全胶囊、surfaceContainerHigh、leading 24 图标、bodyLarge 16
 * （原生 InputField 原语），无第二实心提交钮（cookie 提交钮
 * 已清除，提交走键盘 IME action）；清除钮 48 触控。
 * 主搜索传 [onCancel] 时展开态右侧标准 TextButton「取消」
 * （48 触控、labelLarge、primary 文字+state layer），展开
 * 内容（历史/热搜/建议）由 content 槽承接、divider 分隔。
 * 不传 [onCancel] 的复用方（抽屉内筛选）保持裸 InputField，
 * 不截获系统返回。trailing 槽（布局切换/订阅菜单）跟在
 * 清除钮之后。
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
        // SearchBar 56 高 + surfaceContainerHigh（原语默认色）。
        color = colors.surfaceContainerHigh,
        modifier = modifier.heightIn(min = SearchBarDefaults.InputFieldMinHeight),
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
