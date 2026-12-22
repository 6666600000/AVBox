package com.github.avbox.osc.bean

const val TMDB_SOURCE_KEY = "tmdb"

data class TmdbSearchHit(
    val id: Int,
    val mediaType: String,
    val title: String,
    val originalTitle: String,
    val year: Int,
    val posterPath: String,
    val originalLanguage: String? = null,
    val rating: Double = 0.0,
)

data class TmdbCastMember(
    val id: Int,
    val name: String,
    val character: String,
    val profilePath: String,
)

data class TmdbDetail(
    val overview: String,
    val rating: Double,
    val genres: List<String>,
    val cast: List<TmdbCastMember>,
    val seasons: List<TmdbSeason>,
    val imdbId: String = "",
    val status: String = "",
    val episodeCount: Int = 0,
)

data class TmdbMatch(
    val hit: TmdbSearchHit,
    val detail: TmdbDetail?,
)

data class TmdbSeason(
    val seasonNumber: Int,
    val episodeCount: Int,
)

data class TmdbEpisode(
    val name: String,
    val stillPath: String,
    val airDate: String = "",
    val runtime: Int = 0,
)

data class TmdbEpisodeRef(
    val seasonNumber: Int,
    val episodeNumber: Int,
)

data class TmdbPerson(
    val name: String,
    val biography: String,
    val birthday: String,
    val placeOfBirth: String,
    val profilePath: String,
)
