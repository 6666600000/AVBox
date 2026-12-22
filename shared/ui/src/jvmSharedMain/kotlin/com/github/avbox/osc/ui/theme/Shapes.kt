package com.github.avbox.osc.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * MD3 Expressive 形状梯度（shape scale）。
 *
 * 锁定版本签名核对：androidx material3 1.5.0 与 JetBrains compose material3
 * 1.13.0-beta02 的共同交集为 8 参构造
 * (extraSmall/small/medium/large/extraLarge/largeIncreased/
 * extraLargeIncreased/extraExtraLarge)，CMP 侧无 full/none 参数，
 * 故 full 以独立 token [FullShape] 提供，语义等同规范的 corner-full。
 *
 * 语义锚点：卡片/海报 = medium(12)，chip = small(8)，
 * 分组卡 = large(16)，弹窗 = extraLarge(28)，全圆角按钮 = [FullShape]。
 * 连续曲面（squircle）玻璃形状见 ContinuousShapes，不在此梯度内。
 */
val AVBoxShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    largeIncreased = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
    extraLargeIncreased = RoundedCornerShape(32.dp),
    extraExtraLarge = RoundedCornerShape(48.dp),
)

/** 规范 corner-full：全圆角（pill / 圆形按钮）。CMP Shapes 无 full 槽位，独立 token。 */
val FullShape = RoundedCornerShape(percent = 50)
