package com.google.jetstream.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TmdbConfigurationResponse(
    @SerialName("images") val images: TmdbImagesConfig
)

@Serializable
data class TmdbImagesConfig(
    @SerialName("base_url") val baseUrl: String,
    @SerialName("secure_base_url") val secureBaseUrl: String,
    @SerialName("backdrop_sizes") val backdropSizes: List<String>,
    @SerialName("logo_sizes") val logoSizes: List<String>,
    @SerialName("poster_sizes") val posterSizes: List<String>
)

@Serializable
data class TmdbSearchResponse(
    @SerialName("page") val page: Int,
    @SerialName("results") val results: List<TmdbSearchResult>,
    @SerialName("total_pages") val totalPages: Int,
    @SerialName("total_results") val totalResults: Int
)

@Serializable
data class TmdbSearchResult(
    @SerialName("id") val id: Int,
    @SerialName("title") val title: String? = null, // For movies
    @SerialName("name") val name: String? = null,   // For TV shows
    @SerialName("poster_path") val posterPath: String? = null,
    @SerialName("backdrop_path") val backdropPath: String? = null,
    @SerialName("overview") val overview: String? = null,
    @SerialName("release_date") val releaseDate: String? = null,
    @SerialName("first_air_date") val firstAirDate: String? = null
)
