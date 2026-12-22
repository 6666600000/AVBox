package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.avbox.osc.bean.TmdbCastMember
import com.github.avbox.osc.bean.TmdbDetail
import com.github.avbox.osc.bean.TmdbPerson
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.SheetHeightFraction
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.platform.PlatformLoadingIndicator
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
) {
    val detail = rememberTmdbDetail(state, host, name, altName, year) ?: return
    if (detail.cast.isEmpty()) return
    if (card) {
        DetailWhiteCard { TmdbCastBlock(state, host, detail.cast, card = true) }
    } else {
        TmdbCastBlock(state, host, detail.cast)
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
    // 并入统一 chip 几何：圆角 TabRowCornerRadius(12dp)、
    // 内边距 14×8dp（同 MiuixChip）；无点击语义故不走
    // MiuixChip 本体，未选中灰底同语言。
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MiuixTheme.colorScheme.surfaceContainerHigh,
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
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
private fun TmdbCastBlock(state: DetailUiState, host: DetailHost, cast: List<TmdbCastMember>, card: Boolean = false) {
    var selected by remember { mutableStateOf<TmdbCastMember?>(null) }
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
                SectionTitleIcon(rememberSymbolPainter(MiuixIcons.Symbol.Contacts))
            }
            Text(
                text = stringResource(Res.string.detail_cast),
                style = MiuixTheme.textStyles.title4,
                color = MiuixTheme.colorScheme.onSurface,
                modifier = Modifier.padding(start = if (card) 0.dp else 8.dp),
            )
        }
        val castState = rememberLazyListState()
        val castKeys = remember(cast) { cast.uniqueLazyKeys { it.id.toString() } }
        LazyRow(
            state = castState,
            modifier = Modifier.mouseDragScroll(castState),
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(cast, key = { index, _ -> castKeys.getOrElse(index) { "__idx_$index" } }) { _, member ->
                TmdbCastItem(member, onClick = { selected = member }, card = card)
            }
        }
    }
    selected?.let { member ->
        TmdbCastSheet(state = state, host = host, member = member, onDismiss = { selected = null })
    }
}

@Composable
private fun TmdbCastItem(member: TmdbCastMember, onClick: () -> Unit, card: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(CastItemWidth),
    ) {
        // 演员头像官方圆形（不再 squircle appBadgeShape）。
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = if (card) MiuixTheme.colorScheme.surfaceContainerHigh else detailCardColor(),
            modifier = Modifier.size(CastAvatarSize),
        ) {
            AsyncImage(
                model = TmdbImages.profileUrl(member.profilePath),
                contentDescription = member.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(CastAvatarSize)
                    .clip(CircleShape),
            )
        }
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
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        isScrollable = false,
        modifier = Modifier.fillMaxHeight(SheetHeightFraction),
    ) {
        val personState = rememberCastPerson(state, host, member.id)
        val person = (personState as? CastPersonState.Ready)?.person
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, bottom = 24.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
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
            if (personState is CastPersonState.Loading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    PlatformLoadingIndicator()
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
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(top = 16.dp),
                    )
                }
            }
        }
    }
}
