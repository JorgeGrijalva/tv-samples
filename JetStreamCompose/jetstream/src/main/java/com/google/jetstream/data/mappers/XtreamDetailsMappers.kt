package com.google.jetstream.data.mappers

import com.google.jetstream.data.entities.MovieCast
import com.google.jetstream.data.entities.MovieDetails
import com.google.jetstream.data.entities.MovieReviewsAndRatings
import com.google.jetstream.data.models.SeriesInfoResponse
import com.google.jetstream.data.models.VodInfoResponse

fun VodInfoResponse.toMovieDetails(serverUrl: String, user: String, pass: String): MovieDetails {
    val validUrl = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"
    val extension = movieData.containerExtension ?: "mp4"
    val videoUrl = "${validUrl}movie/$user/$pass/${movieData.streamId}.$extension"

    return MovieDetails(
        id = movieData.streamId.toString(),
        videoUri = videoUrl,
        subtitleUri = null,
        posterUri = info.movieImage ?: movieData.streamIcon ?: "",
        name = movieData.name,
        description = info.plot ?: "",
        pgRating = info.rating ?: "",
        releaseDate = info.releaseDate ?: "",
        categories = listOf(info.genre ?: ""),
        duration = info.duration ?: "",
        director = info.director ?: "",
        screenplay = "",
        music = "",
        castAndCrew = parseCast(info.cast),
        status = "",
        originalLanguage = "",
        budget = "",
        revenue = "",
        similarMovies = emptyList(),
        reviewsAndRatings = emptyList()
    )
}

fun SeriesInfoResponse.toMovieDetails(seriesId: Int, serverUrl: String, user: String, pass: String): MovieDetails {
    // For series, we don't have a single video URL. 
    // The UI likely handles episodes separately or we need to pass the first episode?
    // For now, we leave videoUri empty or point to a placeholder.
    
    return MovieDetails(
        id = seriesId.toString(),
        videoUri = "", 
        subtitleUri = null,
        posterUri = info.cover ?: "",
        name = info.name ?: "",
        description = info.plot ?: "",
        pgRating = info.rating ?: "",
        releaseDate = info.releaseDate ?: "",
        categories = listOf(info.genre ?: ""),
        duration = "",
        director = info.director ?: "",
        screenplay = "",
        music = "",
        castAndCrew = parseCast(info.cast),
        status = "",
        originalLanguage = "",
        budget = "",
        revenue = "",
        similarMovies = emptyList(),
        reviewsAndRatings = emptyList()
    )
}

private fun parseCast(castString: String?): List<MovieCast> {
    if (castString.isNullOrBlank()) return emptyList()
    // Xtream cast is often a comma-separated string or just a name
    // We'll split by comma and create dummy MovieCast objects
    return castString.split(",").map { name ->
        MovieCast(
            id = name.hashCode().toString(),
            characterName = "Actor", // We don't have character name
            realName = name.trim(),
            avatarUrl = "" // We don't have avatar URL
        )
    }
}
