package com.github.avbox.osc.ui.md3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.PathNode
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 图标垫片：56 个存量字形原生重绘（24 视口、描边 2、圆头圆角，
 * 不搬运任何原字形路径数据），成员名与存量
 * MiuixIcons.Symbol.* 一一对应，对象改名 [Md3Icons]。
 * 字重轴保留：Regular(330) 对应描边 2，Max(700) 对应约 3.2，
 * 供徽章实心档调用点（weight = SymbolWeights.Max）继续工作。
 */

object SymbolWeights {
    val Min: Float = 150f
    val Light: Float = 250f
    val Normal: Float = 305f
    val Regular: Float = 330f
    val Medium: Float = 430f
    val Demibold: Float = 500f
    val Max: Float = 700f
}

@Immutable
enum class SymbolCategory {
    Core,
    Content,
    Layout,
}

/** 字形绘制域：stroke 为描边路径，fill 为填充路径（同色描边收边）。 */
internal class Md3GlyphScope {
    val strokes = mutableListOf<List<PathNode>>()
    val fills = mutableListOf<List<PathNode>>()

    fun stroke(block: PathBuilder.() -> Unit) {
        strokes += PathBuilder().apply(block).nodes
    }

    fun fill(block: PathBuilder.() -> Unit) {
        fills += PathBuilder().apply(block).nodes
    }
}

internal fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
    moveTo(cx - r, cy)
    arcTo(r, r, 0f, false, true, cx + r, cy)
    arcTo(r, r, 0f, false, true, cx - r, cy)
    close()
}

internal fun PathBuilder.roundedRect(x: Float, y: Float, w: Float, h: Float, r: Float) {
    moveTo(x + r, y)
    lineTo(x + w - r, y)
    arcTo(r, r, 0f, false, true, x + w, y + r)
    lineTo(x + w, y + h - r)
    arcTo(r, r, 0f, false, true, x + w - r, y + h)
    lineTo(x + r, y + h)
    arcTo(r, r, 0f, false, true, x, y + h - r)
    lineTo(x, y + r)
    arcTo(r, r, 0f, false, true, x + r, y)
    close()
}

internal fun PathBuilder.polyline(vararg points: Float) {
    moveTo(points[0], points[1])
    var i = 2
    while (i < points.size) {
        lineTo(points[i], points[i + 1])
        i += 2
    }
}

internal fun PathBuilder.segment(x1: Float, y1: Float, x2: Float, y2: Float) {
    moveTo(x1, y1)
    lineTo(x2, y2)
}

@Immutable
class VariableSymbol internal constructor(
    val name: String,
    val category: SymbolCategory = SymbolCategory.Core,
    val defaultColor: Color = Color.Unspecified,
    val minWeight: Float = SymbolWeights.Min,
    val defaultWeight: Float = SymbolWeights.Regular,
    val maxWeight: Float = SymbolWeights.Max,
    internal val draw: Md3GlyphScope.() -> Unit,
) {
    internal val vectorCache = mutableMapOf<Pair<Float, Dp>, ImageVector>()

    override fun equals(other: Any?): Boolean =
        other is VariableSymbol && name == other.name

    override fun hashCode(): Int = name.hashCode()

    override fun toString(): String = "VariableSymbol($name)"
}

/** 字重 -> 描边宽（24 视口）：330 -> 2.0，700 -> 约 3.23，150 -> 1.4。 */
internal fun strokeWidthForWeight(weight: Float): Float =
    (2f + (weight - SymbolWeights.Regular) * 0.00333f).coerceIn(1f, 3.6f)

fun VariableSymbol.toImageVector(
    weight: Float = defaultWeight,
    defaultSize: Dp = 24.dp,
): ImageVector {
    val clamped = weight.coerceIn(minWeight, maxWeight)
    return vectorCache.getOrPut(clamped to defaultSize) {
        val scope = Md3GlyphScope().apply(draw)
        val strokeWidth = strokeWidthForWeight(clamped)
        val builder = ImageVector.Builder(
            name = name,
            defaultWidth = defaultSize,
            defaultHeight = defaultSize,
            viewportWidth = 24f,
            viewportHeight = 24f,
        )
        scope.fills.forEach { pathData ->
            builder.addPath(
                pathData = pathData,
                fill = SolidColor(Color.Black),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        scope.strokes.forEach { pathData ->
            builder.addPath(
                pathData = pathData,
                fill = null,
                stroke = SolidColor(Color.Black),
                strokeLineWidth = strokeWidth,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
            )
        }
        builder.build()
    }
}

@Composable
fun rememberSymbolPainter(
    symbol: VariableSymbol,
    weight: Float = symbol.defaultWeight,
    defaultSize: Dp = 24.dp,
): Painter {
    val vector = remember(symbol, weight, defaultSize) {
        symbol.toImageVector(weight = weight, defaultSize = defaultSize)
    }
    return rememberVectorPainter(vector)
}

@Composable
fun rememberSymbolPainter(
    symbol: VariableSymbol,
    weight: () -> Float,
    defaultSize: Dp = 24.dp,
): Painter = rememberSymbolPainter(
    symbol = symbol,
    weight = weight(),
    defaultSize = defaultSize,
)

@Composable
fun Symbol(
    symbol: VariableSymbol,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    weight: Float = symbol.defaultWeight,
    tint: Color = Color.Unspecified,
) {
    Icon(
        painter = rememberSymbolPainter(symbol, weight = weight),
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint,
    )
}

object Md3Icons {
    object Symbol {
        val AddCircle = VariableSymbol("AddCircle") {
            stroke {
                circle(12f, 12f, 8.5f)
                segment(12f, 8.5f, 12f, 15.5f)
                segment(8.5f, 12f, 15.5f, 12f)
            }
        }
        val AppSettings = VariableSymbol("AppSettings", SymbolCategory.Content) {
            stroke {
                segment(4f, 7f, 7f, 7f)
                segment(11f, 7f, 20f, 7f)
                circle(9f, 7f, 2f)
                segment(4f, 12f, 13f, 12f)
                segment(17f, 12f, 20f, 12f)
                circle(15f, 12f, 2f)
                segment(4f, 17f, 6f, 17f)
                segment(10f, 17f, 20f, 17f)
                circle(8f, 17f, 2f)
            }
        }
        val Back = VariableSymbol("Back") {
            stroke {
                segment(20f, 12f, 5f, 12f)
                polyline(11f, 6f, 5f, 12f, 11f, 18f)
            }
        }
        val Bookmark = VariableSymbol("Bookmark", SymbolCategory.Content) {
            stroke {
                polyline(7f, 20f, 7f, 4f, 17f, 4f, 17f, 20f, 12f, 16f, 7f, 20f)
                close()
            }
        }
        val BookmarkSelected = VariableSymbol("BookmarkSelected", SymbolCategory.Content) {
            fill {
                polyline(7f, 20f, 7f, 4f, 17f, 4f, 17f, 20f, 12f, 16f, 7f, 20f)
                close()
            }
        }
        val Check = VariableSymbol("Check") {
            stroke { polyline(5f, 12.5f, 10f, 17.5f, 19f, 6.5f) }
        }
        val ChevronBackward = VariableSymbol("ChevronBackward") {
            stroke { polyline(15f, 5f, 8f, 12f, 15f, 19f) }
        }
        val ChevronForward = VariableSymbol("ChevronForward") {
            stroke { polyline(9f, 5f, 16f, 12f, 9f, 19f) }
        }
        val Close1 = VariableSymbol("Close1") {
            stroke {
                segment(6f, 6f, 18f, 18f)
                segment(18f, 6f, 6f, 18f)
            }
        }
        val ConnectionSpeed = VariableSymbol("ConnectionSpeed", SymbolCategory.Content) {
            stroke {
                moveTo(4f, 16f)
                arcTo(8f, 8f, 0f, false, true, 20f, 16f)
                segment(12f, 16f, 16f, 10f)
            }
            fill { circle(12f, 16f, 1.2f) }
        }
        val Contacts = VariableSymbol("Contacts", SymbolCategory.Content) {
            stroke {
                roundedRect(6f, 3.5f, 12f, 17f, 2f)
                circle(12f, 10f, 2.6f)
                moveTo(8.5f, 17.5f)
                curveTo(8.5f, 15.3f, 10f, 14.2f, 12f, 14.2f)
                curveTo(14f, 14.2f, 15.5f, 15.3f, 15.5f, 17.5f)
            }
        }
        val Cut = VariableSymbol("Cut") {
            stroke {
                circle(6.5f, 6.5f, 2.5f)
                circle(6.5f, 17.5f, 2.5f)
                segment(8.5f, 8f, 19f, 17.5f)
                segment(8.5f, 16f, 19f, 6.5f)
            }
        }
        val Delete = VariableSymbol("Delete") {
            stroke {
                segment(4f, 7f, 20f, 7f)
                polyline(9.5f, 7f, 9.5f, 4.5f, 14.5f, 4.5f, 14.5f, 7f)
                polyline(6f, 7f, 7f, 20f, 17f, 20f, 18f, 7f)
                segment(10f, 11f, 10.3f, 16.5f)
                segment(14f, 11f, 13.7f, 16.5f)
            }
        }
        val DeletedApps = VariableSymbol("DeletedApps", SymbolCategory.Content) {
            stroke {
                roundedRect(4.5f, 4.5f, 15f, 15f, 3f)
                segment(9.5f, 9.5f, 14.5f, 14.5f)
                segment(14.5f, 9.5f, 9.5f, 14.5f)
            }
        }
        val Edit = VariableSymbol("Edit") {
            stroke {
                polyline(4f, 20f, 5.2f, 15.8f, 16f, 5f, 19f, 8f, 8.2f, 18.8f, 4f, 20f)
                close()
                segment(14f, 7f, 17f, 10f)
            }
        }
        val Error1 = VariableSymbol("Error1") {
            stroke {
                circle(12f, 12f, 8.5f)
                segment(12f, 7.5f, 12f, 13.5f)
            }
            fill { circle(12f, 16.8f, 1.1f) }
        }
        val ExpandMore2 = VariableSymbol("ExpandMore2") {
            stroke {
                polyline(6f, 7f, 12f, 13f, 18f, 7f)
                polyline(6f, 12f, 12f, 18f, 18f, 12f)
            }
        }
        val Favorites = VariableSymbol("Favorites", SymbolCategory.Content) {
            stroke { heartPath() }
        }
        val FavoritesFill = VariableSymbol("FavoritesFill", SymbolCategory.Content) {
            fill { heartPath() }
        }
        val Filter = VariableSymbol("Filter") {
            stroke {
                polyline(4f, 5f, 20f, 5f, 13.8f, 12.2f, 13.8f, 19f, 10.2f, 17f, 10.2f, 12.2f, 4f, 5f)
                close()
            }
        }
        val Folder = VariableSymbol("Folder", SymbolCategory.Content) {
            stroke {
                polyline(
                    3.5f, 19.5f, 3.5f, 6f, 9f, 6f, 11f, 8.5f,
                    20.5f, 8.5f, 20.5f, 19.5f, 3.5f, 19.5f,
                )
                close()
            }
        }
        val GridView = VariableSymbol("GridView", SymbolCategory.Layout) {
            stroke {
                roundedRect(4f, 4f, 7f, 7f, 2f)
                roundedRect(13f, 4f, 7f, 7f, 2f)
                roundedRect(4f, 13f, 7f, 7f, 2f)
                roundedRect(13f, 13f, 7f, 7f, 2f)
            }
        }
        val Hide = VariableSymbol("Hide") {
            stroke {
                eyePath()
                circle(12f, 12f, 3f)
                segment(5f, 19.5f, 19f, 4.5f)
            }
        }
        val HomeScreen = VariableSymbol("HomeScreen", SymbolCategory.Layout) {
            stroke {
                polyline(4.5f, 11f, 12f, 4f, 19.5f, 11f)
                polyline(6.5f, 9.5f, 6.5f, 20f, 17.5f, 20f, 17.5f, 9.5f)
                polyline(10f, 20f, 10f, 15f, 14f, 15f, 14f, 20f)
            }
        }
        val HorizontalSplit = VariableSymbol("HorizontalSplit", SymbolCategory.Layout) {
            stroke {
                roundedRect(4f, 5f, 16f, 14f, 2f)
                segment(4f, 12f, 20f, 12f)
            }
        }
        val Info = VariableSymbol("Info") {
            stroke {
                circle(12f, 12f, 8.5f)
                segment(12f, 11f, 12f, 16.5f)
            }
            fill { circle(12f, 7.8f, 1.1f) }
        }
        val Link = VariableSymbol("Link") {
            stroke {
                moveTo(11f, 13f)
                lineTo(9.2f, 14.8f)
                arcTo(3.6f, 3.6f, 0f, true, true, 4.2f, 9.8f)
                lineTo(6f, 8f)
                moveTo(13f, 11f)
                lineTo(14.8f, 9.2f)
                arcTo(3.6f, 3.6f, 0f, true, true, 19.8f, 14.2f)
                lineTo(18f, 16f)
                segment(9.5f, 14.5f, 14.5f, 9.5f)
            }
        }
        val Lock = VariableSymbol("Lock") {
            stroke {
                roundedRect(5.5f, 10.5f, 13f, 9.5f, 2f)
                moveTo(8.5f, 10.5f)
                lineTo(8.5f, 8f)
                arcTo(3.5f, 3.5f, 0f, false, true, 15.5f, 8f)
                lineTo(15.5f, 10.5f)
            }
            fill { circle(12f, 15f, 1.4f) }
        }
        val Log1 = VariableSymbol("Log1", SymbolCategory.Content) {
            stroke {
                roundedRect(6f, 3.5f, 12f, 17f, 2f)
                segment(9f, 8.5f, 15f, 8.5f)
                segment(9f, 12f, 15f, 12f)
                segment(9f, 15.5f, 13f, 15.5f)
            }
        }
        val Messages = VariableSymbol("Messages", SymbolCategory.Content) {
            stroke {
                roundedRect(4f, 5f, 16f, 11f, 3f)
                polyline(8f, 16f, 8f, 20f, 13f, 16f)
            }
            fill {
                circle(8.5f, 10.5f, 1f)
                circle(12f, 10.5f, 1f)
                circle(15.5f, 10.5f, 1f)
            }
        }
        val More = VariableSymbol("More") {
            fill {
                circle(5.5f, 12f, 1.5f)
                circle(12f, 12f, 1.5f)
                circle(18.5f, 12f, 1.5f)
            }
        }
        val Movie = VariableSymbol("Movie", SymbolCategory.Content) {
            stroke {
                roundedRect(4f, 5f, 16f, 14f, 2f)
                segment(8f, 5f, 8f, 19f)
                segment(16f, 5f, 16f, 19f)
                segment(4f, 9.5f, 8f, 9.5f)
                segment(4f, 14.5f, 8f, 14.5f)
                segment(16f, 9.5f, 20f, 9.5f)
                segment(16f, 14.5f, 20f, 14.5f)
            }
        }
        val NoContent = VariableSymbol("NoContent", SymbolCategory.Content) {
            stroke {
                polyline(
                    4f, 13f, 6.5f, 6f, 17.5f, 6f, 20f, 13f,
                    20f, 18.5f, 4f, 18.5f, 4f, 13f,
                )
                close()
                polyline(4f, 13f, 8.2f, 13f, 9.5f, 15.2f, 14.5f, 15.2f, 15.8f, 13f, 20f, 13f)
            }
        }
        val NotesFill = VariableSymbol("NotesFill", SymbolCategory.Content) {
            stroke {
                polyline(6f, 20.5f, 6f, 3.5f, 14f, 3.5f, 18f, 7.5f, 18f, 20.5f, 6f, 20.5f)
                close()
                polyline(14f, 3.5f, 14f, 7.5f, 18f, 7.5f)
                segment(9f, 12f, 15f, 12f)
                segment(9f, 15.5f, 13f, 15.5f)
            }
            fill {
                polyline(14f, 3.5f, 14f, 7.5f, 18f, 7.5f)
                close()
            }
        }
        val Ok = VariableSymbol("Ok") {
            stroke { polyline(5f, 12.5f, 10f, 17.5f, 19f, 6.5f) }
        }
        val Pause = VariableSymbol("Pause", SymbolCategory.Content) {
            fill {
                roundedRect(7f, 5f, 3.4f, 14f, 1.7f)
                roundedRect(13.6f, 5f, 3.4f, 14f, 1.7f)
            }
        }
        val Play = VariableSymbol("Play", SymbolCategory.Content) {
            fill {
                polyline(8f, 5.5f, 19f, 12f, 8f, 18.5f)
                close()
            }
        }
        val Playlist = VariableSymbol("Playlist", SymbolCategory.Content) {
            stroke {
                segment(4f, 7f, 13f, 7f)
                segment(4f, 12f, 13f, 12f)
                segment(4f, 17f, 10f, 17f)
            }
            fill {
                polyline(15.5f, 14.5f, 20f, 17.5f, 15.5f, 20.5f)
                close()
            }
        }
        val Profile = VariableSymbol("Profile", SymbolCategory.Content) {
            stroke {
                circle(12f, 8f, 3.8f)
                moveTo(5f, 20f)
                curveTo(5f, 15.5f, 8f, 14f, 12f, 14f)
                curveTo(16f, 14f, 19f, 15.5f, 19f, 20f)
            }
        }
        val Promotions = VariableSymbol("Promotions", SymbolCategory.Content) {
            stroke {
                polyline(4f, 10f, 4f, 14f, 7f, 14f, 17f, 19f, 17f, 5f, 7f, 10f, 4f, 10f)
                close()
                moveTo(19.5f, 9.5f)
                arcTo(3.5f, 3.5f, 0f, false, true, 19.5f, 14.5f)
            }
        }
        val Recent = VariableSymbol("Recent") {
            stroke {
                circle(12f, 12f, 8.5f)
                polyline(12f, 7.5f, 12f, 12f, 15.5f, 14f)
            }
        }
        val RecentTasks = VariableSymbol("RecentTasks", SymbolCategory.Layout) {
            stroke {
                circle(12f, 12f, 8.5f)
                polyline(12f, 7.5f, 12f, 12f, 15.5f, 14f)
                polyline(4.5f, 4.5f, 4.5f, 8f, 8f, 8f)
            }
        }
        val Replace = VariableSymbol("Replace") {
            stroke {
                segment(5f, 8f, 17f, 8f)
                polyline(14f, 5f, 17f, 8f, 14f, 11f)
                segment(19f, 16f, 7f, 16f)
                polyline(10f, 13f, 7f, 16f, 10f, 19f)
            }
        }
        val Schedule = VariableSymbol("Schedule", SymbolCategory.Content) {
            stroke {
                roundedRect(4.5f, 5.5f, 15f, 15f, 2f)
                segment(4.5f, 10f, 19.5f, 10f)
                segment(8f, 3.5f, 8f, 7f)
                segment(16f, 3.5f, 16f, 7f)
                circle(15.5f, 16f, 3f)
                polyline(15.5f, 14.2f, 15.5f, 16f, 16.8f, 16.8f)
            }
        }
        val Search = VariableSymbol("Search") {
            stroke {
                circle(10.5f, 10.5f, 6.5f)
                segment(15.5f, 15.5f, 20.5f, 20.5f)
            }
        }
        val Settings = VariableSymbol("Settings", SymbolCategory.Content) {
            stroke {
                circle(12f, 12f, 3.2f)
                segment(12f, 3f, 12f, 5.5f)
                segment(12f, 18.5f, 12f, 21f)
                segment(3f, 12f, 5.5f, 12f)
                segment(18.5f, 12f, 21f, 12f)
                segment(5.6f, 5.6f, 7.4f, 7.4f)
                segment(16.6f, 16.6f, 18.4f, 18.4f)
                segment(18.4f, 5.6f, 16.6f, 7.4f)
                segment(7.4f, 16.6f, 5.6f, 18.4f)
            }
        }
        val ShortVideo = VariableSymbol("ShortVideo", SymbolCategory.Content) {
            stroke { roundedRect(7f, 3.5f, 10f, 17f, 2.5f) }
            fill {
                polyline(10.5f, 9f, 15.5f, 12f, 10.5f, 15f)
                close()
            }
        }
        val Show = VariableSymbol("Show") {
            stroke {
                eyePath()
                circle(12f, 12f, 3f)
            }
        }
        val Sort1 = VariableSymbol("Sort1") {
            stroke {
                segment(4f, 6f, 14f, 6f)
                segment(4f, 11f, 11f, 11f)
                segment(4f, 16f, 8f, 16f)
                segment(17.5f, 5f, 17.5f, 16f)
                polyline(14.5f, 13.5f, 17.5f, 16.5f, 20.5f, 13.5f)
            }
        }
        val Sort2 = VariableSymbol("Sort2") {
            stroke {
                segment(4f, 6f, 8f, 6f)
                segment(4f, 11f, 11f, 11f)
                segment(4f, 16f, 14f, 16f)
                segment(17.5f, 19f, 17.5f, 8f)
                polyline(14.5f, 10.5f, 17.5f, 7.5f, 20.5f, 10.5f)
            }
        }
        val Starred = VariableSymbol("Starred", SymbolCategory.Content) {
            stroke {
                polyline(
                    12f, 4f, 14.4f, 9.2f, 20f, 9.8f, 15.9f, 13.6f,
                    17.2f, 19.2f, 12f, 16.2f, 6.8f, 19.2f, 8.1f, 13.6f,
                    4f, 9.8f, 9.6f, 9.2f, 12f, 4f,
                )
                close()
            }
        }
        val SystemPersonalization = VariableSymbol(
            "SystemPersonalization",
            SymbolCategory.Content,
        ) {
            stroke {
                circle(12f, 12f, 8.5f)
                circle(15f, 15.5f, 2f)
            }
            fill {
                circle(8.5f, 9f, 1.1f)
                circle(12f, 7.5f, 1.1f)
                circle(15.5f, 9.5f, 1.1f)
                circle(9f, 13.5f, 1.1f)
            }
        }
        val SystemUpdate = VariableSymbol("SystemUpdate", SymbolCategory.Content) {
            stroke {
                segment(12f, 4f, 12f, 14f)
                polyline(8.5f, 10.5f, 12f, 14f, 15.5f, 10.5f)
                polyline(5f, 17f, 5f, 20f, 19f, 20f, 19f, 17f)
            }
        }
        val Tags = VariableSymbol("Tags", SymbolCategory.Content) {
            stroke {
                polyline(9f, 4f, 15f, 4f, 22f, 11f, 16f, 17f, 9f, 10f, 9f, 4f)
                close()
                polyline(4f, 9f, 11f, 16f, 13.5f, 18.5f)
            }
            fill { circle(12.5f, 7.5f, 1.2f) }
        }
        val VerticalSplit = VariableSymbol("VerticalSplit", SymbolCategory.Layout) {
            stroke {
                roundedRect(4f, 5f, 16f, 14f, 2f)
                segment(12f, 5f, 12f, 19f)
            }
        }
        val Weeks = VariableSymbol("Weeks", SymbolCategory.Content) {
            stroke {
                roundedRect(4.5f, 5.5f, 15f, 15f, 2f)
                segment(4.5f, 10f, 19.5f, 10f)
                segment(8f, 3.5f, 8f, 7f)
                segment(16f, 3.5f, 16f, 7f)
            }
            fill {
                circle(8.5f, 14f, 1f)
                circle(12f, 14f, 1f)
                circle(15.5f, 14f, 1f)
                circle(8.5f, 17.2f, 1f)
                circle(12f, 17.2f, 1f)
                circle(15.5f, 17.2f, 1f)
            }
        }
        val Wlan = VariableSymbol("Wlan", SymbolCategory.Content) {
            stroke {
                moveTo(9.2f, 15.7f)
                arcTo(4f, 4f, 0f, false, true, 14.8f, 15.7f)
                moveTo(6.7f, 13.2f)
                arcTo(7.5f, 7.5f, 0f, false, true, 17.3f, 13.2f)
                moveTo(4.2f, 10.7f)
                arcTo(11f, 11f, 0f, false, true, 19.8f, 10.7f)
            }
            fill { circle(12f, 18.5f, 1.3f) }
        }
    }
}

internal fun PathBuilder.heartPath() {
    moveTo(12f, 20f)
    curveTo(6f, 16f, 4f, 12.5f, 4f, 9.5f)
    curveTo(4f, 6.5f, 6f, 4.5f, 8.5f, 4.5f)
    curveTo(10f, 4.5f, 11.3f, 5.3f, 12f, 6.5f)
    curveTo(12.7f, 5.3f, 14f, 4.5f, 15.5f, 4.5f)
    curveTo(18f, 4.5f, 20f, 6.5f, 20f, 9.5f)
    curveTo(20f, 12.5f, 18f, 16f, 12f, 20f)
    close()
}

internal fun PathBuilder.eyePath() {
    moveTo(3f, 12f)
    curveTo(6f, 6.5f, 9f, 4.8f, 12f, 4.8f)
    curveTo(15f, 4.8f, 18f, 6.5f, 21f, 12f)
    curveTo(18f, 17.5f, 15f, 19.2f, 12f, 19.2f)
    curveTo(9f, 19.2f, 6f, 17.5f, 3f, 12f)
    close()
}
