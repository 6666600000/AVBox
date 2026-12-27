package com.github.avbox.osc.bean

interface TmdbPosterCache {

    fun tmdbCachedPoster(name: String?, year: Int, altName: String?): String?

    fun tmdbCachedLogo(name: String?, year: Int, altName: String?): String? = null

    suspend fun tmdbResolveLogo(name: String?, year: Int, altName: String?): String = ""
}
