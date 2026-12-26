package com.github.avbox.osc.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.github.avbox.osc.bean.VodInfo
import com.github.avbox.osc.ui.components.AVBoxBottomSheet
import com.github.avbox.osc.ui.components.LocalSheetDismiss
import com.github.avbox.osc.ui.md3.Md3Icons
import com.github.avbox.osc.ui.md3.Md3Spacing
import com.github.avbox.osc.ui.md3.toImageVector
import com.github.avbox.osc.util.TmdbImages
import com.github.avbox.shared.ui.resources.*
import java.util.Locale
import org.jetbrains.compose.resources.stringResource

/**
 * TMDB 手动匹配抽屉（纯规范版批 3）：存量功能保留，
 * 旧样式二棕金配色删净，改官方 OutlinedTextField +
 * Button + 分组 ListItem 行，跟随浅/深主题。
 * 抽屉宿主统一属批 5，本批只换内容形态。
 */
@Composable
internal fun DetailTmdbMatchSheet(
    state: DetailUiState,
    host: DetailHost,
    info: VodInfo,
    onDismiss: () -> Unit,
) {
    val manual = state.tmdbManual
    var query by rememberSaveable(info.name) { mutableStateOf(info.name.orEmpty()) }
    AVBoxBottomSheet(
        onDismissRequest = onDismiss,
        title = stringResource(Res.string.detail_tmdb_manual_match),
        isScrollable = false,
    ) {
        val dismissAnimated = LocalSheetDismiss.current
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Md3Spacing.sm),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Md3Spacing.pageMargin, vertical = Md3Spacing.md),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                singleLine = true,
                placeholder = { Text(stringResource(Res.string.detail_tmdb_manual_hint)) },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = { host.onTmdbManualSearch(query) },
                ),
                modifier = Modifier.weight(1f),
            )
            Button(onClick = { host.onTmdbManualSearch(query) }) {
                Text(stringResource(Res.string.common_search))
            }
        }
        if (manual.manual) {
            TextButton(
                onClick = {
                    host.onTmdbManualClear()
                    dismissAnimated()
                },
                modifier = Modifier.padding(horizontal = Md3Spacing.sm),
            ) {
                Text(stringResource(Res.string.detail_tmdb_manual_clear))
            }
        }
        val statusText = when {
            !manual.enabled -> stringResource(Res.string.detail_tmdb_manual_disabled)
            manual.searching -> stringResource(Res.string.detail_tmdb_manual_searching)
            manual.failed -> stringResource(Res.string.detail_tmdb_manual_failed)
            manual.searched && manual.results.isEmpty() ->
                stringResource(Res.string.detail_tmdb_manual_empty)
            else -> null
        }
        if (statusText != null) {
            Text(
                text = statusText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = Md3Spacing.pageMargin,
                    vertical = Md3Spacing.sm,
                ),
            )
        }
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            contentPadding = PaddingValues(
                start = Md3Spacing.pageMargin,
                end = Md3Spacing.pageMargin,
                bottom = Md3Spacing.xl,
            ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(
                manual.results,
                key = { index, hit -> hit.mediaType + "|" + hit.id + "|" + index },
            ) { index, hit ->
                val current = hit.id == manual.currentId &&
                    hit.mediaType == manual.currentMediaType
                val shapes = MaterialTheme.shapes
                val count = manual.results.size
                val shape = when {
                    count == 1 -> shapes.extraLarge
                    index == 0 -> androidx.compose.foundation.shape.RoundedCornerShape(
                        topStart = 28.dp, topEnd = 28.dp, bottomStart = 4.dp, bottomEnd = 4.dp,
                    )
                    index == count - 1 -> androidx.compose.foundation.shape.RoundedCornerShape(
                        topStart = 4.dp, topEnd = 4.dp, bottomStart = 28.dp, bottomEnd = 28.dp,
                    )
                    else -> shapes.extraSmall
                }
                val kind = stringResource(
                    if (hit.mediaType == "tv") {
                        Res.string.detail_kind_series
                    } else {
                        Res.string.detail_kind_movie
                    },
                )
                val meta = listOfNotNull(
                    kind,
                    hit.year.takeIf { it > 0 }?.toString(),
                    hit.rating.takeIf { it > 0.0 }
                        ?.let { String.format(Locale.US, "%.1f", it) },
                    if (current) {
                        stringResource(Res.string.detail_tmdb_manual_current)
                    } else {
                        null
                    },
                ).joinToString(" · ")
                ListItem(
                    headlineContent = {
                        Text(
                            text = hit.title,
                            style = MaterialTheme.typography.bodyLargeEmphasized,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    supportingContent = {
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    leadingContent = {
                        if (hit.posterPath.isNotEmpty()) {
                            AsyncImage(
                                model = TmdbImages.imageUrl(hit.posterPath, false),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(54.dp)
                                    .aspectRatio(2f / 3f)
                                    .clip(MaterialTheme.shapes.medium),
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .width(54.dp)
                                    .aspectRatio(2f / 3f)
                                    .clip(MaterialTheme.shapes.medium)
                                    .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            )
                        }
                    },
                    trailingContent = if (current) {
                        {
                            Icon(
                                imageVector = Md3Icons.Symbol.CheckCircle.toImageVector(),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        null
                    },
                    colors = ListItemDefaults.colors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        headlineColor = MaterialTheme.colorScheme.onSurface,
                        supportingColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .clickable {
                            host.onTmdbManualApply(hit)
                            dismissAnimated()
                        },
                )
            }
        }
        Spacer(Modifier.padding(bottom = Md3Spacing.sm))
    }
}
