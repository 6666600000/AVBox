package com.github.avbox.osc.ui.page

import androidx.compose.runtime.Immutable
import com.github.avbox.shared.ui.resources.Res
import com.github.avbox.shared.ui.resources.tmdb_poster_style_fixed
import com.github.avbox.shared.ui.resources.tmdb_poster_style_random
import com.github.avbox.shared.ui.resources.tmdb_poster_style_roll
import com.github.avbox.shared.ui.resources.detail_style_one
import com.github.avbox.shared.ui.resources.detail_style_two
import org.jetbrains.compose.resources.StringResource

enum class TmdbPosterStyle {
    Fixed, Random, Roll;

    fun labelRes(): StringResource = when (this) {
        Fixed -> Res.string.tmdb_poster_style_fixed
        Random -> Res.string.tmdb_poster_style_random
        Roll -> Res.string.tmdb_poster_style_roll
    }

    companion object {
        fun of(value: Int): TmdbPosterStyle = entries.getOrElse(value) { Fixed }
    }
}

enum class DetailStyleOption {
    One, Two;

    fun labelRes(): StringResource = when (this) {
        One -> Res.string.detail_style_one
        Two -> Res.string.detail_style_two
    }

    companion object {
        fun of(value: Int): DetailStyleOption = entries.getOrElse(value) { One }
    }
}

@Immutable
data class ConfigTmdbState(
    val enabled: Boolean,
    val posterStyle: TmdbPosterStyle,
    val apiKey: String,
    val apiBase: String,
    val imageBase: String,
    val apiBaseError: Boolean = false,
    val imageBaseError: Boolean = false,
    val autoSkip: Boolean = true,
    val skipNotify: Boolean = true,
    val hlsAdblock: Boolean = true,
    val hlsAdblockBlocked: Long = 0,
    val detailStyle: DetailStyleOption = DetailStyleOption.One,
)

@Immutable
data class ConfigTmdbActions(
    val setEnabled: (Boolean) -> Unit,
    val setPosterStyle: (TmdbPosterStyle) -> Unit,
    val setApiKey: (String) -> Unit,
    val setApiBase: (String) -> Unit,
    val setImageBase: (String) -> Unit,
    val commitApiBase: () -> Unit,
    val commitImageBase: () -> Unit,
    val testApi: () -> Unit,
    val testImage: () -> Unit,
    val setAutoSkip: (Boolean) -> Unit = {},
    val setSkipNotify: (Boolean) -> Unit = {},
    val setHlsAdblock: (Boolean) -> Unit = {},
    val setDetailStyle: (DetailStyleOption) -> Unit = {},
)

enum class TmdbTest { None, Api, Image }
