package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.github.avbox.osc.ui.components.Md3Chip
import com.github.avbox.osc.ui.components.mouseDragScroll
import com.github.avbox.osc.ui.md3.LoadingIndicator
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.platform.screenHeightDp
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import org.jetbrains.compose.resources.stringResource

private val CastAvatarSize = 72.dp
private val CastItemWidth = 84.dp
private val CastSheetAvatarSize = 96.dp

/**
 * 演职员/简介/分类（纯规范版批 3，屏 17）：分区标题
 * titleLarge 强调、演职员异形裁切头像横滑（官方
 * MaterialShapes）、简介 bodyLarge 次级色、分类官方
 * chip。跟随浅/深主题，旧沉浸恒白字/白卡形态已删。
 */
@Composable
internal fun TmdbCastSection(state: DetailUiState, host: DetailHost, name: String?, altName: String?, year: Int) {
    val detail = rememberTmdbDetail(state, host, name, altName, year) ?: return
    if (detail.cast.isEmpty()) return
    TmdbCastBlock(state, host, detail.cast)
}

@Composable
internal fun DetailSynopsisSection(state: DetailUiState, host: DetailHost, name: String?, altName: String?, year: Int, description: String?) {
    val detail = rememberTmdbDetail(state, host, name, altName, year)
    val text = detail?.overview?.takeIf { it.isNotBlank() } ?: description?.takeIf { it.isNotBlank() } ?: return
    var expanded by remember(text) { mutableStateOf(true) }
    Column(modifier = Modifier.fillMaxWidth().padding(top = Md3Spacing.xl)) {
        DetailSectionTitle(stringResource(Res.string.detail_synopsis))
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
                .padding(start = Md3Spacing.pageMargin, end = Md3Spacing.pageMargin, top = Md3Spacing.md),
        )
    }
}

@Composable
internal fun TmdbGenreSection(state: DetailUiState, host: DetailHost, name: String?, altName: String?, year: Int) {
    val detail = rememberTmdbDetail(state, host, name, altName, year) ?: return
    if (detail.genres.isEmpty()) return
    Column(modifier = Modifier.fillMaxWidth().padding(top = Md3Spacing.xl)) {
        DetailSectionTitle(stringResource(Res.string.detail_genres))
        val genreState = rememberLazyListState()
        val genreKeys = remember(detail.genres) { detail.genres.uniqueLazyKeys { it } }
        LazyRow(
            state = genreState,
            modifier = Modifier.mouseDragScroll(genreState).padding(top = Md3Spacing.md),
            contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
            horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
        ) {
            itemsIndexed(detail.genres, key = { index, _ -> genreKeys.getOrElse(index) { "__idx_$index" } }) { _, genre ->
                Md3Chip(label = genre, selected = false, selectable = false, onClick = null)
            }
        }
    }
}

@Composable
internal fun DetailSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLargeEmphasized,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(horizontal = Md3Spacing.pageMargin),
    )
}

@Composable
internal fun rememberTmdbDetail(state: DetailUiState, host: DetailHost, name: String?, altName: String?, year: Int): TmdbDetail? {
    if (name.isNullOrBlank()) return null
    val epoch by TmdbImages.configEpoch.collectAsState()
    LaunchedEffect(host, name, altName, year, epoch) { host.ensureTmdbDetail(name, altName, year) }
    return state.tmdbDetail
}

@Composable
private fun TmdbCastBlock(state: DetailUiState, host: DetailHost, cast: List<TmdbCastMember>) {
    var selected by remember { mutableStateOf<TmdbCastMember?>(null) }
    Column(modifier = Modifier.fillMaxWidth().padding(top = Md3Spacing.xl)) {
        DetailSectionTitle(stringResource(Res.string.detail_cast_crew))
        val castState = rememberLazyListState()
        val castKeys = remember(cast) { cast.uniqueLazyKeys { it.id.toString() } }
        LazyRow(
            state = castState,
            modifier = Modifier.mouseDragScroll(castState).padding(top = Md3Spacing.md),
            contentPadding = PaddingValues(horizontal = Md3Spacing.pageMargin),
            horizontalArrangement = Arrangement.spacedBy(Md3Spacing.md),
        ) {
            itemsIndexed(cast, key = { index, _ -> castKeys.getOrElse(index) { "__idx_$index" } }) { index, member ->
                TmdbCastItem(member, index, onClick = { selected = member })
            }
        }
    }
    selected?.let { member -> TmdbCastSheet(state, host, member) { selected = null } }
}

@Composable
private fun TmdbCastItem(member: TmdbCastMember, index: Int, onClick: () -> Unit) {
    val shape = detailCastAvatarShape(index)
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(CastItemWidth)) {
        Surface(onClick = onClick, shape = shape, color = MaterialTheme.colorScheme.surfaceContainerHigh, modifier = Modifier.size(CastAvatarSize)) {
            AsyncImage(
                model = TmdbImages.profileUrl(member.profilePath),
                contentDescription = member.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(CastAvatarSize).clip(shape),
            )
        }
        Text(
            text = member.name,
            style = MaterialTheme.typography.labelLargeEmphasized,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth().padding(top = Md3Spacing.sm),
        )
        if (member.character.isNotBlank()) {
            Text(
                text = member.character,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
            )
        } else {
            Spacer(Modifier.height(18.dp))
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
    LaunchedEffect(host, id, epoch) { host.ensureTmdbPerson(id) }
    val current = state.tmdbPerson?.takeIf { it.id == id && it.epoch == epoch }
    return if (current == null || current.loading) CastPersonState.Loading else CastPersonState.Ready(current.person)
}

@Composable
private fun TmdbCastSheet(state: DetailUiState, host: DetailHost, member: TmdbCastMember, onDismiss: () -> Unit) {
    val personState = rememberCastPerson(state, host, member.id)
    val person = (personState as? CastPersonState.Ready)?.person
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        isScrollable = false,
        modifier = Modifier.heightIn(max = (screenHeightDp() * 0.9f).dp),
        headerContent = {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Md3Spacing.pageMargin)) {
                AsyncImage(
                    model = TmdbImages.profileUrl(person?.profilePath?.takeIf { it.isNotEmpty() } ?: member.profilePath),
                    contentDescription = member.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(CastSheetAvatarSize).clip(detailCastAvatarShape(0))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                )
                Spacer(Modifier.width(Md3Spacing.lg))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = person?.name?.takeIf { it.isNotBlank() } ?: member.name,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    val meta = listOfNotNull(person?.birthday?.takeIf { it.isNotBlank() }, person?.placeOfBirth?.takeIf { it.isNotBlank() }).joinToString(" · ")
                    if (meta.isNotEmpty()) {
                        Text(text = meta, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = Md3Spacing.xs))
                    }
                }
            }
        },
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(start = Md3Spacing.pageMargin, end = Md3Spacing.pageMargin, bottom = Md3Spacing.lg)) {
            if (personState is CastPersonState.Loading) {
                Box(modifier = Modifier.fillMaxWidth().padding(top = Md3Spacing.lg), contentAlignment = Alignment.Center) {
                    LoadingIndicator(contained = true)
                }
            } else {
                val biography = person?.biography.orEmpty()
                if (biography.isNotBlank()) {
                    Text(
                        text = biography,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = Md3Spacing.lg),
                    )
                }
            }
        }
    }
}
