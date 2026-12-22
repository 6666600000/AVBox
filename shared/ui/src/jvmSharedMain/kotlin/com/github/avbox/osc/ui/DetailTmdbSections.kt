package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.github.avbox.osc.bean.TmdbCastMember
import com.github.avbox.osc.bean.TmdbDetail
import com.github.avbox.osc.bean.TmdbPerson
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.MiuixChip
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.ui.components.mouseDragScroll
import top.yukonga.miuix.kmp.basic.CircularProgressIndicator
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.*
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

private val CastAvatarSize = 80.dp

private val CastItemWidth = 92.dp

private val ImmersiveCastAvatarSize = 57.dp

private val ImmersiveCastItemWidth = 72.dp

private val CastSheetAvatarSize = 96.dp


@Composable
internal fun TmdbCastSection(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
    // A 白卡流：有演员数据才成卡，无数据不留空卡。
    card: Boolean = false,
    // 沉浸式（深色海报底）：无白卡、无分区图标，白字标题 + 角色名；优先于 card。
    immersive: Boolean = false,
) {
    val detail = rememberTmdbDetail(state, host, name, altName, year) ?: return
    if (detail.cast.isEmpty()) return
    if (immersive) {
        TmdbCastBlock(state, host, detail.cast, immersive = true)
    } else if (card) {
        DetailWhiteCard { TmdbCastBlock(state, host, detail.cast, card = true) }
    } else {
        TmdbCastBlock(state, host, detail.cast)
    }
}

/**
 * 沉浸式简介区：TMDB overview 优先，源站 description 回退，两者皆空不渲染。
 * 默认全显（参考图全显），点击正文折叠为 4 行 / 再点展开。
 */
@Composable
internal fun DetailSynopsisSection(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
    description: String?,
) {
    val detail = rememberTmdbDetail(state, host, name, altName, year)
    val text = detail?.overview?.takeIf { it.isNotBlank() }
        ?: description?.takeIf { it.isNotBlank() }
        ?: return
    var expanded by remember(text) { mutableStateOf(true) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            // 与上方演职员区拉开。
            .padding(top = 28.dp),
    ) {
        Text(
            text = stringResource(Res.string.detail_synopsis),
            style = MiuixTheme.textStyles.title4,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp),
        )
        Text(
            text = text,
            style = MiuixTheme.textStyles.body1,
            fontSize = 15.sp,
            // 行高 1.6 倍字号。
            lineHeight = 24.sp,
            color = Color.White.copy(alpha = 0.85f),
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(start = 16.dp, end = 16.dp, top = 12.dp),
        )
    }
}

@Composable
internal fun TmdbGenreSection(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
    card: Boolean = false,
) {
    val detail = rememberTmdbDetail(state, host, name, altName, year) ?: return
    if (detail.genres.isEmpty()) return
    if (card) {
        DetailWhiteCard { TmdbGenreBlock(detail.genres, card = true) }
    } else {
        TmdbGenreBlock(detail.genres)
    }
}

@Composable
private fun TmdbGenreBlock(genres: List<String>, card: Boolean = false) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 8.dp),
        ) {
            if (!card) {
                SectionTitleIcon(rememberSymbolPainter(MiuixIcons.Symbol.Tags))
            }
            Text(
                text = stringResource(Res.string.detail_genres),
                style = MiuixTheme.textStyles.title4,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = if (card) 0.dp else 8.dp),
            )
        }
        val genreState = rememberLazyListState()
        val genreKeys = remember(genres) { genres.uniqueLazyKeys { it } }
        LazyRow(
            state = genreState,
            modifier = Modifier.mouseDragScroll(genreState),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(
                genres,
                key = { index, _ -> genreKeys.getOrElse(index) { "__idx_$index" } },
            ) { _, genre -> TmdbGenreChip(genre, card = card) }
        }
    }
}

@Composable
private fun TmdbGenreChip(label: String, card: Boolean = false) {
    // 题材 chip 复用 MiuixChip 展示形态（官方 Card 非点击，
    // 无点击/无选中语义，buttonColors 默认面）。
    MiuixChip(label = label, selected = false, selectable = false, onClick = null)
}

@Composable
internal fun rememberTmdbDetail(
    state: DetailUiState,
    host: DetailHost,
    name: String?,
    altName: String?,
    year: Int,
): TmdbDetail? {
    if (name.isNullOrBlank()) return null
    val epoch by TmdbImages.configEpoch.collectAsState()
    LaunchedEffect(host, name, altName, year, epoch) {
        host.ensureTmdbDetail(name, altName, year)
    }
    return state.tmdbDetail
}

@Composable
private fun TmdbCastBlock(
    state: DetailUiState,
    host: DetailHost,
    cast: List<TmdbCastMember>,
    card: Boolean = false,
    immersive: Boolean = false,
) {
    var selected by remember { mutableStateOf<TmdbCastMember?>(null) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = if (immersive) 26.dp else 16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = if (immersive) 14.dp else 8.dp),
        ) {
            if (!card && !immersive) {
                SectionTitleIcon(rememberSymbolPainter(MiuixIcons.Symbol.Contacts))
            }
            if (immersive) {
                Text(
                    text = stringResource(Res.string.detail_cast_crew),
                    style = MiuixTheme.textStyles.title4,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            } else {
                Text(
                    text = stringResource(Res.string.detail_cast),
                    style = MiuixTheme.textStyles.title4,
                    color = MiuixTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = if (card) 0.dp else 8.dp),
                )
            }
        }
        val castState = rememberLazyListState()
        val castKeys = remember(cast) { cast.uniqueLazyKeys { it.id.toString() } }
        LazyRow(
            state = castState,
            modifier = Modifier.mouseDragScroll(castState),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(if (immersive) 4.dp else 12.dp),
        ) {
            itemsIndexed(cast, key = { index, _ -> castKeys.getOrElse(index) { "__idx_$index" } }) { _, member ->
                TmdbCastItem(member, onClick = { selected = member }, card = card, immersive = immersive)
            }
        }
    }
    selected?.let { member ->
        TmdbCastSheet(state = state, host = host, member = member, onDismiss = { selected = null })
    }
}

@Composable
private fun TmdbCastItem(
    member: TmdbCastMember,
    onClick: () -> Unit,
    card: Boolean = false,
    immersive: Boolean = false,
) {
    val avatarSize = if (immersive) ImmersiveCastAvatarSize else CastAvatarSize
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(if (immersive) ImmersiveCastItemWidth else CastItemWidth),
    ) {
        // 演员头像官方圆形。
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = when {
                immersive -> Color.White.copy(alpha = 0.08f)
                card -> MiuixTheme.colorScheme.surfaceContainerHigh
                else -> detailCardColor()
            },
            modifier = Modifier.size(avatarSize),
        ) {
            AsyncImage(
                model = TmdbImages.profileUrl(member.profilePath),
                contentDescription = member.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(avatarSize)
                    .clip(CircleShape),
            )
        }
        if (immersive) {
            Text(
                text = member.name,
                style = MiuixTheme.textStyles.footnote1,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
            )
            if (member.character.isNotBlank()) {
                Text(
                    text = member.character,
                    style = MiuixTheme.textStyles.footnote2,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = Color.White.copy(alpha = 0.55f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                )
            } else {
                // 角色名为空占位保高（2dp 间距 + 16sp 行高），与有角色名项等高。
                Spacer(Modifier.height(18.dp))
            }
        } else {
            Text(
                text = member.name,
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
            )
        }
    }
}

private sealed interface CastPersonState {
    object Loading : CastPersonState

    data class Ready(val person: TmdbPerson?) : CastPersonState
}

@Composable
private fun rememberCastPerson(state: DetailUiState, host: DetailHost, id: Int): CastPersonState {
    if (id <= 0) return CastPersonState.Ready(null)
    val epoch by TmdbImages.configEpoch.collectAsState()
    LaunchedEffect(host, id, epoch) {
        host.ensureTmdbPerson(id)
    }
    val current = state.tmdbPerson?.takeIf { it.id == id && it.epoch == epoch }
    return if (current == null || current.loading) {
        CastPersonState.Loading
    } else {
        CastPersonState.Ready(current.person)
    }
}

@Composable
private fun TmdbCastSheet(
    state: DetailUiState,
    host: DetailHost,
    member: TmdbCastMember,
    onDismiss: () -> Unit,
) {
    val personState = rememberCastPerson(state, host, member.id)
    val person = (personState as? CastPersonState.Ready)?.person
    // 头像/姓名行走官方 headerBottomContent 槽（经宿主
    // headerContent 转发）：固定在标题区之下、不随简介
    // 滚动。容器色不覆写走宿主官方画布/玻璃；高度内容
    // 自适应（上限 0.9 屏高），简介短时收拢、不再固定 0.6。
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        isScrollable = false,
        modifier = Modifier.heightIn(max = (screenHeightDp() * 0.9f).dp),
        headerContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                // 文字列统一 28：宿主 insideMargin 12 + 内容 16，
                // 与选集/线路抽屉同几何（原 12+12=24 退役）。
                modifier = Modifier.padding(horizontal = 16.dp),
            ) {
                AsyncImage(
                    model = TmdbImages.profileUrl(
                        person?.profilePath?.takeIf { it.isNotEmpty() } ?: member.profilePath,
                    ),
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(CastSheetAvatarSize)
                        .clip(CircleShape)
                        .background(detailCardColor()),
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person?.name?.takeIf { it.isNotBlank() } ?: member.name,
                        style = MiuixTheme.textStyles.title4,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    val meta = listOfNotNull(
                        person?.birthday?.takeIf { it.isNotBlank() },
                        person?.placeOfBirth?.takeIf { it.isNotBlank() },
                    ).joinToString(" · ")
                    if (meta.isNotEmpty()) {
                        Text(
                            text = meta,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
            }
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                // 同上文字列 28；底距 16 内容档，导航 inset 宿主承担不双叠。
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            if (personState is CastPersonState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            } else {
                val biography = person?.biography.orEmpty()
                if (biography.isNotBlank()) {
                    Text(
                        text = biography,
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            // fill=false：短简介按内容收拢，长简介
                            // 吃满上限滚动。
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState())
                            .padding(top = 16.dp),
                    )
                }
            }
        }
    }
}
