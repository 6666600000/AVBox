package com.github.avbox.osc.ui.md3

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * MD3 间距 token 真源（纯规范版批 1，合同
 * docs/md3ex-pure-checklist.md）：4/8/12/16/24/32 阶梯 +
 * 页面边距 16 / 卡间距 12 / 组间距 24。本批只建真源，
 * 页面批量改读随各屏批次进行，不在本批扩散。
 */
object Md3Spacing {
    val xs: Dp = 4.dp
    val sm: Dp = 8.dp
    val md: Dp = 12.dp
    val lg: Dp = 16.dp
    val xl: Dp = 24.dp
    val xxl: Dp = 32.dp

    /** 页面水平边距。 */
    val pageMargin: Dp = 16.dp

    /** 卡片之间间距。 */
    val cardGap: Dp = 12.dp

    /** 分组之间间距。 */
    val groupGap: Dp = 24.dp
}
