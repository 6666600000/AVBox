package com.github.avbox.osc.ui.md3host

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector

/** 导航项（底栏/竖轨共用）。 */
data class NavigationItem(
    val icon: ImageVector,
    // 未选中描边字形（FILL=0）；null 时未选中同实心靠颜色区分。
    val unselectedIcon: ImageVector? = null,
    val label: String? = null,
    val contentDescription: String? = null,
    val badge: String? = null,
)

/**
 * 导航取材存量读面：窄屏底栏已换官方 NavigationBar
 * （纯规范版批 2），自组栏实现已删；本对象仅供播放器
 * tonal material 取材（surfaceContainer 染色），
 * 其余度量/色档死项已删（残留全清第 2 批）。
 */
object Md3NavigationBarDefaults {

    @Composable
    fun material(): TonalMaterial =
        tonalMaterial(MaterialTheme.colorScheme.surfaceContainer)
}
