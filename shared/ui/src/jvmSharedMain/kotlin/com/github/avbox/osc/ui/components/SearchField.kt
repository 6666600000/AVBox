package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.basic.SearchBarDefaults
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 主搜索框：官方 miuix [InputField]（SearchBar 的输入体，45dp
 * 最小高、17sp、leading/trailing 16/8dp 内边距均为官方默认），
 * 不再自组 BasicTextField。玻璃面仍垫在底下（顶栏槽位采样
 * LocalGlassBackdrop 真模糊、无宿主时不透明回退，宿主接线属
 * 玻璃宿主范围未动），故 InputField 底色传透明让玻璃透出；
 * expanded 由本地状态承接官方 tap-to-expand 聚焦流程（点按
 * 未展开态回调 onExpandedChange(true)，官方随即请求焦点），
 * 但不展开为 SearchBar 全屏态，提交走 onSearch。清除钮用官方
 * [SearchClearButton]，trailing 槽位（布局切换/订阅菜单）跟在其后。
 * 玻璃统一顶栏 bar 档（miuixGlassBar：GlassTopAppBarDefaults
 * buttonMaterial/buttonStroke），不再 NavigationBar material +
 * Popup visuals + Middle 描边三档混搭。leading 不传自定义，
 * 用官方默认搜索图标（start16/end8 内距与 tint 全官方）；
 * trailing 因需挂布局/订阅槽位保留自定义，内距按官方
 * SearchBarDefaults TrailingIconStart/EndPadding。
 */
@Composable
fun SearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    hint: String = stringResource(Res.string.search_field_hint),
    trailing: (@Composable () -> Unit)? = null,
) {
    val colors = MiuixTheme.colorScheme
    var expanded by remember { mutableStateOf(false) }
    // 面色与玻璃顶栏钮统一 surfaceContainerHigh（官方 buttonFill 口径）。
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
            onExpandedChange = { expanded = it },
            label = hint,
            color = Color.Transparent,
            trailingIcon = if (query.isNotEmpty() || trailing != null) {
                {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(
                            start = SearchBarDefaults.TrailingIconStartPadding,
                            end = SearchBarDefaults.TrailingIconEndPadding,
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
                }
            } else {
                null
            },
        )
    }
}
