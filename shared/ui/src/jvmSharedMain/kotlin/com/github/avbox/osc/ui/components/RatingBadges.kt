package com.github.avbox.osc.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.Text
import kotlin.math.cos
import kotlin.math.sin

/** 评分铭牌平台（豆瓣 / TMDB），徽记形态对照 MarcoMovie 详情页铭牌原生重画。 */
enum class RatingBadgeKind { Douban, Tmdb }

/**
 * 无边框无底色评分铭牌：18dp 品牌徽记 + 粗体 13.5sp 分数（Marco 口径）。
 * 分数颜色由调用方按所在表面传入（海报上白字、浅色晕上 onSurface）。
 */
@Composable
fun RatingEmblemBadge(
    kind: RatingBadgeKind,
    value: String,
    color: Color,
    modifier: Modifier = Modifier,
    iconSize: Dp = 18.dp,
    fontSize: TextUnit = 13.5.sp,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        RatingEmblem(kind = kind, modifier = Modifier.size(iconSize))
        Text(
            text = value,
            color = color,
            fontSize = fontSize,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            modifier = Modifier.padding(start = 5.dp),
        )
    }
}

@Composable
private fun RatingEmblem(kind: RatingBadgeKind, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val cx = size.width / 2f
        val cy = size.height / 2f
        when (kind) {
            RatingBadgeKind.Douban -> {
                // 翡翠卵石体
                drawCircle(Color(0xFF059669), radius = s * 0.44f, center = Offset(cx, cy))
                drawOval(
                    Color(0xFF10B981),
                    topLeft = Offset(cx - s * 0.42f, cy - s * 0.46f),
                    size = Size(s * 0.84f, s * 0.80f),
                )
                // 双芽：上横叶 + 白色豆荚 + 种子点 + 底横
                drawLine(
                    Color(0xFFF0FDF4),
                    Offset(cx - s * 0.24f, cy - s * 0.18f),
                    Offset(cx + s * 0.24f, cy - s * 0.18f),
                    strokeWidth = s * 0.09f,
                )
                drawArc(
                    Color.White,
                    startAngle = 0f,
                    sweepAngle = 180f,
                    useCenter = true,
                    topLeft = Offset(cx - s * 0.20f, cy - s * 0.10f),
                    size = Size(s * 0.40f, s * 0.40f),
                )
                drawCircle(Color(0xFF059669), radius = s * 0.07f, center = Offset(cx, cy + s * 0.09f))
                drawLine(
                    Color(0xFFA7F3D0),
                    Offset(cx - s * 0.20f, cy + s * 0.30f),
                    Offset(cx + s * 0.20f, cy + s * 0.30f),
                    strokeWidth = s * 0.07f,
                )
            }
            RatingBadgeKind.Tmdb -> {
                // 深海切角八边形 + 青色光圈环 + 薄荷播放楔
                val octagon = Path().apply {
                    for (i in 0 until 8) {
                        val a = Math.PI / 8 + i * Math.PI / 4
                        val px = cx + (s / 2f) * cos(a).toFloat()
                        val py = cy + (s / 2f) * sin(a).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(octagon, Color(0xFF0B2545))
                drawCircle(
                    Color(0xFF06B6D4),
                    radius = s * 0.30f,
                    center = Offset(cx, cy),
                    style = Stroke(width = s * 0.10f),
                )
                val wedge = Path().apply {
                    moveTo(cx - s * 0.09f, cy - s * 0.15f)
                    lineTo(cx + s * 0.15f, cy)
                    lineTo(cx - s * 0.09f, cy + s * 0.15f)
                    close()
                }
                drawPath(wedge, Color(0xFF6EE7B7))
            }
        }
    }
}
