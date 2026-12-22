package com.github.avbox.osc.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.InputField
import top.yukonga.miuix.kmp.basic.SearchClearButton
import top.yukonga.miuix.kmp.glass.GlassNavigationBarDefaults
import top.yukonga.miuix.kmp.glass.GlassPopupDefaults
import top.yukonga.miuix.kmp.glass.glassSurface
import top.yukonga.miuix.kmp.material.GlassEdgeStrokes
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 主搜索框：官方 miuix [InputField]（SearchBar 的输入体，45dp
 * 最小高、17sp、leading/trailing 16/8dp 内边距均为官方默认），
 * 不再自组 BasicTextField。玻璃面仍垫在底下（顶栏槽位采样
 * LocalGlassBackdrop 真模糊、无宿主时不透明回退，宿主接线属
 * 玻璃宿主范围未动），故 InputField 底色传透明让玻璃透出；
 * expanded 由本地状态承接官方 tap-to-expand 聚焦流程（点按
 * 未展开态回调 onExpandedChange(true)，官方随即请求焦点），
 * 但不展开为 SearchBar 全屏态，提交走 onSearch。清除钮用官方 [SearchClearButton]，trailing 槽位
 * （布局切换/订阅菜单）跟在其后。玻璃口径同官方：material 经
 * GlassNavigationBarDefaults.material dynamic 染色、style 固定
 * GlassDefaults.Style（visuals 默认）、Small 描边（官方
 * GlassNavigationBarDefaults.stroke 为 Middle 档，按深浅直取
 * SmallDark/SmallLight）。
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
    val isDark = colors.background.luminance() < 0.5f
    var expanded by remember { mutableStateOf(false) }
    val glass = glassSurface(
        backdrop = LocalGlassBackdrop.current,
        visuals = GlassPopupDefaults.visuals(
            alpha = 1f,
            stroke = if (isDark) GlassEdgeStrokes.SmallDark else GlassEdgeStrokes.SmallLight,
            material = GlassNavigationBarDefaults.material(),
            containerColor = colors.surfaceContainer,
        ),
    )(RoundedCornerShape(percent = 50))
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
            leadingIcon = {
                Icon(
                    painter = rememberSymbolPainter(MiuixIcons.Symbol.Search),
                    contentDescription = null,
                    tint = colors.onSurfaceVariantActions,
                    modifier = Modifier.size(20.dp),
                )
            },
            trailingIcon = if (query.isNotEmpty() || trailing != null) {
                {
                    Row(verticalAlignment = Alignment.CenterVertically) {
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
