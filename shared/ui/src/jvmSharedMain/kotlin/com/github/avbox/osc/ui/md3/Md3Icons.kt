package com.github.avbox.osc.ui.md3

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.hlcaptain.symbols.material.Icons
import io.github.hlcaptain.symbols.material.rounded.vectors.AddCircle
import io.github.hlcaptain.symbols.material.rounded.vectors.Audiotrack
import io.github.hlcaptain.symbols.material.rounded.vectors.Add
import io.github.hlcaptain.symbols.material.rounded.vectors.ArrowBack
import io.github.hlcaptain.symbols.material.rounded.vectors.Article
import io.github.hlcaptain.symbols.material.rounded.vectors.BrightnessAuto
import io.github.hlcaptain.symbols.material.rounded.vectors.Bookmark
import io.github.hlcaptain.symbols.material.rounded.vectors.CalendarClock
import io.github.hlcaptain.symbols.material.rounded.vectors.CalendarMonth
import io.github.hlcaptain.symbols.material.rounded.vectors.NotificationsActive
import io.github.hlcaptain.symbols.material.rounded.vectors.Check
import io.github.hlcaptain.symbols.material.rounded.vectors.CheckCircle
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronLeft
import io.github.hlcaptain.symbols.material.rounded.vectors.ChevronRight
import io.github.hlcaptain.symbols.material.rounded.vectors.Close
import io.github.hlcaptain.symbols.material.rounded.vectors.CloudOff
import io.github.hlcaptain.symbols.material.rounded.vectors.DarkMode
import io.github.hlcaptain.symbols.material.rounded.vectors.Contacts
import io.github.hlcaptain.symbols.material.rounded.vectors.ContentCut
import io.github.hlcaptain.symbols.material.rounded.vectors.Delete
import io.github.hlcaptain.symbols.material.rounded.vectors.Description
import io.github.hlcaptain.symbols.material.rounded.vectors.Dns
import io.github.hlcaptain.symbols.material.rounded.vectors.Edit
import io.github.hlcaptain.symbols.material.rounded.vectors.Error
import io.github.hlcaptain.symbols.material.rounded.vectors.Favorite
import io.github.hlcaptain.symbols.material.rounded.vectors.FilterAlt
import io.github.hlcaptain.symbols.material.rounded.vectors.Folder
import io.github.hlcaptain.symbols.material.rounded.vectors.Forum
import io.github.hlcaptain.symbols.material.rounded.vectors.GraphicEq
import io.github.hlcaptain.symbols.material.rounded.vectors.GridView
import io.github.hlcaptain.symbols.material.rounded.vectors.History
import io.github.hlcaptain.symbols.material.rounded.vectors.Home
import io.github.hlcaptain.symbols.material.rounded.vectors.HorizontalSplit
import io.github.hlcaptain.symbols.material.rounded.vectors.Hub
import io.github.hlcaptain.symbols.material.rounded.vectors.Inbox
import io.github.hlcaptain.symbols.material.rounded.vectors.Info
import io.github.hlcaptain.symbols.material.rounded.vectors.KeyboardArrowDown
import io.github.hlcaptain.symbols.material.rounded.vectors.KeyboardDoubleArrowDown
import io.github.hlcaptain.symbols.material.rounded.vectors.LightMode
import io.github.hlcaptain.symbols.material.rounded.vectors.LiveTv
import io.github.hlcaptain.symbols.material.rounded.vectors.Lock
import io.github.hlcaptain.symbols.material.rounded.vectors.Menu
import io.github.hlcaptain.symbols.material.rounded.vectors.MoreHoriz
import io.github.hlcaptain.symbols.material.rounded.vectors.MoreVert
import io.github.hlcaptain.symbols.material.rounded.vectors.NorthWest
import io.github.hlcaptain.symbols.material.rounded.vectors.Movie
import io.github.hlcaptain.symbols.material.rounded.vectors.Palette
import io.github.hlcaptain.symbols.material.rounded.vectors.Pause
import io.github.hlcaptain.symbols.material.rounded.vectors.Person
import io.github.hlcaptain.symbols.material.rounded.vectors.PlayArrow
import io.github.hlcaptain.symbols.material.rounded.vectors.PlayCircle
import io.github.hlcaptain.symbols.material.rounded.vectors.Refresh
import io.github.hlcaptain.symbols.material.rounded.vectors.PlaylistPlay
import io.github.hlcaptain.symbols.material.rounded.vectors.Schedule
import io.github.hlcaptain.symbols.material.rounded.vectors.Search
import io.github.hlcaptain.symbols.material.rounded.vectors.SearchOff
import io.github.hlcaptain.symbols.material.rounded.vectors.Sell
import io.github.hlcaptain.symbols.material.rounded.vectors.Settings
import io.github.hlcaptain.symbols.material.rounded.vectors.Sort
import io.github.hlcaptain.symbols.material.rounded.vectors.Speed
import io.github.hlcaptain.symbols.material.rounded.vectors.Star
import io.github.hlcaptain.symbols.material.rounded.vectors.SwapHoriz
import io.github.hlcaptain.symbols.material.rounded.vectors.SystemUpdate
import io.github.hlcaptain.symbols.material.rounded.vectors.Tune
import io.github.hlcaptain.symbols.material.rounded.vectors.UnfoldMore
import io.github.hlcaptain.symbols.material.rounded.vectors.VerticalSplit
import io.github.hlcaptain.symbols.material.rounded.vectors.VideoLibrary
import io.github.hlcaptain.symbols.material.rounded.vectors.Visibility
import io.github.hlcaptain.symbols.material.rounded.vectors.Wallpaper
import io.github.hlcaptain.symbols.material.rounded.vectors.VisibilityOff

/**
 * 图标垫片：薄封装转发官方 Material Symbols 库
 * （io.github.hlcaptain:symbols-material-vectors-rounded 2.2.0，
 * Rounded / FILL=1 / wght400 / opsz24，Apache-2.0，
 * 图形源自 Google Material Symbols）。
 *
 * 2026-12-24 用户定规矩：本项目所有图标用实心、不用线性，
 * 且走库直接引用，不手抄 path、不自画图标。纯规范版批 2
 * 按设计稿补 Add/CheckCircle/History/NorthWest/Refresh/
 * SearchOff/Tune 七个同库字形（jar 内 getX 扩展已核）。
 * 未选中描边为同 jar Icons.Rounded.*（FILL=0，批 6 核
 * jar 定案 D-图标族关闭），导航四目的地描边/实心配对。
 * 存量成员名
 * 与调用点不变，逐个映射到库图标（见下方 Symbol 表）；
 * 选中/未选中靠颜色与指示器区分。播放器 Lucide/Tabler/
 * Hugeicons 图标集为用户自选例外，不在此文件。
 * 字重轴已失效：weight/defaultSize 参数保留签名兼容调用点，
 * 库图标为固定 24dp 视口，尺寸由调用点 Modifier 决定。
 *
 * 线条形态字形换实心同义（2026-12-25 设置审计）：Link/
 * Tune/DeleteSweep/Wifi 的 Filled 别名在库中指向非 Filled
 * 缓存（填充轴对链环/滑杆/扫帚/弧线无变化），与 Palette/
 * Forum/Home 等实心块混排墨量不一。映射改同义实心字形：
 * Link→Hub（订阅源节点）、AppSettings→Settings（齿轮）、
 * DeletedApps→Delete（垃圾桶）、Wlan→Dns（DOH 服务器栈）；
 * 成员名不变，调色板按名取色与调用点均不受影响。箭头类
 * （Chevron/UnfoldMore/SwapHoriz）填充轴本无变化且为方向
 * 符号，不在此列。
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

@Immutable
class VariableSymbol internal constructor(
    val name: String,
    val category: SymbolCategory = SymbolCategory.Core,
    val defaultColor: Color = Color.Unspecified,
    val minWeight: Float = SymbolWeights.Min,
    val defaultWeight: Float = SymbolWeights.Regular,
    val maxWeight: Float = SymbolWeights.Max,
    internal val vector: () -> ImageVector,
) {
    override fun equals(other: Any?): Boolean =
        other is VariableSymbol && name == other.name

    override fun hashCode(): Int = name.hashCode()

    override fun toString(): String = "VariableSymbol($name)"
}

fun VariableSymbol.toImageVector(
    weight: Float = defaultWeight,
    defaultSize: Dp = 24.dp,
): ImageVector {
    @Suppress("UNUSED_VARIABLE") val ignored = weight to defaultSize
    return vector()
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
        val AddCircle = VariableSymbol("AddCircle") { Icons.Rounded.Filled.AddCircle }
        val Add = VariableSymbol("Add") { Icons.Rounded.Filled.Add }
        val CheckCircle = VariableSymbol("CheckCircle", SymbolCategory.Content) { Icons.Rounded.Filled.CheckCircle }
        val History = VariableSymbol("History", SymbolCategory.Content) { Icons.Rounded.Filled.History }
        val NorthWest = VariableSymbol("NorthWest") { Icons.Rounded.Filled.NorthWest }
        val Refresh = VariableSymbol("Refresh") { Icons.Rounded.Filled.Refresh }
        val SearchOff = VariableSymbol("SearchOff", SymbolCategory.Content) { Icons.Rounded.Filled.SearchOff }
        val Tune = VariableSymbol("Tune", SymbolCategory.Content) { Icons.Rounded.Filled.Tune }
        val AppSettings = VariableSymbol("AppSettings", SymbolCategory.Content) { Icons.Rounded.Filled.Settings }
        val Back = VariableSymbol("Back") { Icons.Rounded.Filled.ArrowBack }
        val BrightnessAuto = VariableSymbol("BrightnessAuto", SymbolCategory.Content) { Icons.Rounded.Filled.BrightnessAuto }
        val Bookmark = VariableSymbol("Bookmark", SymbolCategory.Content) { Icons.Rounded.Filled.Bookmark }
        val BookmarkSelected = VariableSymbol("BookmarkSelected", SymbolCategory.Content) { Icons.Rounded.Filled.Bookmark }
        val Check = VariableSymbol("Check") { Icons.Rounded.Filled.Check }
        val ChevronBackward = VariableSymbol("ChevronBackward") { Icons.Rounded.Filled.ChevronLeft }
        val ChevronForward = VariableSymbol("ChevronForward") { Icons.Rounded.Filled.ChevronRight }
        val Close1 = VariableSymbol("Close1") { Icons.Rounded.Filled.Close }
        val CloudOff = VariableSymbol("CloudOff", SymbolCategory.Content) { Icons.Rounded.Filled.CloudOff }
        val ConnectionSpeed = VariableSymbol("ConnectionSpeed", SymbolCategory.Content) { Icons.Rounded.Filled.Speed }
        val Contacts = VariableSymbol("Contacts", SymbolCategory.Content) { Icons.Rounded.Filled.Contacts }
        val Cut = VariableSymbol("Cut") { Icons.Rounded.Filled.ContentCut }
        val Delete = VariableSymbol("Delete") { Icons.Rounded.Filled.Delete }
        val DarkMode = VariableSymbol("DarkMode", SymbolCategory.Content) { Icons.Rounded.Filled.DarkMode }
        val DeletedApps = VariableSymbol("DeletedApps", SymbolCategory.Content) { Icons.Rounded.Filled.Delete }
        val Edit = VariableSymbol("Edit") { Icons.Rounded.Filled.Edit }
        val Error1 = VariableSymbol("Error1") { Icons.Rounded.Filled.Error }
        val ExpandMore = VariableSymbol("ExpandMore") { Icons.Rounded.Filled.KeyboardArrowDown }
        val ExpandMore2 = VariableSymbol("ExpandMore2") { Icons.Rounded.Filled.KeyboardDoubleArrowDown }
        val Favorites = VariableSymbol("Favorites", SymbolCategory.Content) { Icons.Rounded.Filled.Favorite }
        val FavoritesFill = VariableSymbol("FavoritesFill", SymbolCategory.Content) { Icons.Rounded.Filled.Favorite }
        val Filter = VariableSymbol("Filter") { Icons.Rounded.Filled.FilterAlt }
        val Folder = VariableSymbol("Folder", SymbolCategory.Content) { Icons.Rounded.Filled.Folder }
        val Equalizer = VariableSymbol("Equalizer", SymbolCategory.Content) { Icons.Rounded.Filled.GraphicEq }
        val GridView = VariableSymbol("GridView", SymbolCategory.Layout) { Icons.Rounded.Filled.GridView }
        val Hide = VariableSymbol("Hide") { Icons.Rounded.Filled.VisibilityOff }
        val HomeScreen = VariableSymbol("HomeScreen", SymbolCategory.Layout) { Icons.Rounded.Filled.Home }
        val HorizontalSplit = VariableSymbol("HorizontalSplit", SymbolCategory.Layout) { Icons.Rounded.Filled.HorizontalSplit }
        val Info = VariableSymbol("Info") { Icons.Rounded.Filled.Info }
        val LightMode = VariableSymbol("LightMode", SymbolCategory.Content) { Icons.Rounded.Filled.LightMode }
        val Link = VariableSymbol("Link") { Icons.Rounded.Filled.Hub }
        val Lock = VariableSymbol("Lock") { Icons.Rounded.Filled.Lock }
        val Log1 = VariableSymbol("Log1", SymbolCategory.Content) { Icons.Rounded.Filled.Article }
        val Messages = VariableSymbol("Messages", SymbolCategory.Content) { Icons.Rounded.Filled.Forum }
        val Menu = VariableSymbol("Menu") { Icons.Rounded.Filled.Menu }
        val More = VariableSymbol("More") { Icons.Rounded.Filled.MoreHoriz }
        val MoreVert = VariableSymbol("MoreVert") { Icons.Rounded.Filled.MoreVert }
        val Movie = VariableSymbol("Movie", SymbolCategory.Content) { Icons.Rounded.Filled.Movie }
        // 播放器修复批：音轨换 audiotrack 与视频轨 movie 同族
        // 功能字形（jar 内 getAudiotrack 已核），替文档式图标。
        val Audiotrack = VariableSymbol("Audiotrack", SymbolCategory.Content) { Icons.Rounded.Filled.Audiotrack }
        val NoContent = VariableSymbol("NoContent", SymbolCategory.Content) { Icons.Rounded.Filled.Inbox }
        val NotesFill = VariableSymbol("NotesFill", SymbolCategory.Content) { Icons.Rounded.Filled.Description }
        val Ok = VariableSymbol("Ok") { Icons.Rounded.Filled.Check }
        val Pause = VariableSymbol("Pause", SymbolCategory.Content) { Icons.Rounded.Filled.Pause }
        val Play = VariableSymbol("Play", SymbolCategory.Content) { Icons.Rounded.Filled.PlayArrow }
        val PlayCircle = VariableSymbol("PlayCircle", SymbolCategory.Content) { Icons.Rounded.Filled.PlayCircle }
        val Playlist = VariableSymbol("Playlist", SymbolCategory.Content) { Icons.Rounded.Filled.PlaylistPlay }
        val Profile = VariableSymbol("Profile", SymbolCategory.Content) { Icons.Rounded.Filled.Person }
        // 批 6 纠错：库内有 NotificationsActive（jar 已核），
        // 追更提醒图标换回设计稿字形，Campaign 替位删除。
        val NotificationsActive = VariableSymbol("NotificationsActive", SymbolCategory.Content) { Icons.Rounded.Filled.NotificationsActive }
        // 未选中描边（FILL=0）：同 jar Icons.Rounded.* 即
        // Rounded 未填充字形（批 6 核 jar 实证，D-图标族定案），
        // 与上方 Filled 同名配对，不需 outlined 家族包。
        val HomeScreenOutline = VariableSymbol("HomeScreenOutline", SymbolCategory.Layout) { Icons.Rounded.Home }
        val ShortVideoOutline = VariableSymbol("ShortVideoOutline", SymbolCategory.Content) { Icons.Rounded.LiveTv }
        val RecentTasksOutline = VariableSymbol("RecentTasksOutline", SymbolCategory.Layout) { Icons.Rounded.VideoLibrary }
        val SettingsOutline = VariableSymbol("SettingsOutline", SymbolCategory.Content) { Icons.Rounded.Settings }
        val Recent = VariableSymbol("Recent") { Icons.Rounded.Filled.Schedule }
        val RecentTasks = VariableSymbol("RecentTasks", SymbolCategory.Layout) { Icons.Rounded.Filled.VideoLibrary }
        val Replace = VariableSymbol("Replace") { Icons.Rounded.Filled.SwapHoriz }
        val Schedule = VariableSymbol("Schedule", SymbolCategory.Content) { Icons.Rounded.Filled.CalendarClock }
        val Search = VariableSymbol("Search") { Icons.Rounded.Filled.Search }
        val Settings = VariableSymbol("Settings", SymbolCategory.Content) { Icons.Rounded.Filled.Settings }
        val ShortVideo = VariableSymbol("ShortVideo", SymbolCategory.Content) { Icons.Rounded.Filled.LiveTv }
        val Show = VariableSymbol("Show") { Icons.Rounded.Filled.Visibility }
        val Sort1 = VariableSymbol("Sort1") { Icons.Rounded.Filled.Sort }
        val Sort2 = VariableSymbol("Sort2") { Icons.Rounded.Filled.Sort }
        val Starred = VariableSymbol("Starred", SymbolCategory.Content) { Icons.Rounded.Filled.Star }
        val SystemPersonalization = VariableSymbol("SystemPersonalization", SymbolCategory.Content) { Icons.Rounded.Filled.Palette }
        val SystemUpdate = VariableSymbol("SystemUpdate", SymbolCategory.Content) { Icons.Rounded.Filled.SystemUpdate }
        val Tags = VariableSymbol("Tags", SymbolCategory.Content) { Icons.Rounded.Filled.Sell }
        val UnfoldMore = VariableSymbol("UnfoldMore") { Icons.Rounded.Filled.UnfoldMore }
        val VerticalSplit = VariableSymbol("VerticalSplit", SymbolCategory.Layout) { Icons.Rounded.Filled.VerticalSplit }
        val Weeks = VariableSymbol("Weeks", SymbolCategory.Content) { Icons.Rounded.Filled.CalendarMonth }
        val Wallpaper = VariableSymbol("Wallpaper", SymbolCategory.Content) { Icons.Rounded.Filled.Wallpaper }
        val Wlan = VariableSymbol("Wlan", SymbolCategory.Content) { Icons.Rounded.Filled.Dns }
    }
}
