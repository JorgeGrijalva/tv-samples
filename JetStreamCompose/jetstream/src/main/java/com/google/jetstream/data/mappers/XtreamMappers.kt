package com.google.jetstream.data.mappers

import com.google.jetstream.data.entities.Movie
import com.google.jetstream.data.entities.MovieList
import com.google.jetstream.data.models.SeriesStream
import com.google.jetstream.data.models.VodStream

data class MovieCategory(
    val id: String,
    val name: String,
    val movieList: MovieList
)

fun VodStream.toMovie(serverUrl: String, user: String, pass: String): Movie {
    val validUrl = if (serverUrl.endsWith("/")) serverUrl else "$serverUrl/"
    val extension = containerExtension ?: "mp4" // Default to mp4 if null
    val videoUrl = "${validUrl}movie/$user/$pass/$streamId.$extension"
    
    return Movie(
        id = streamId.toString(),
        videoUri = videoUrl,
        subtitleUri = null, // Subtitles handling to be added later
        posterUri = streamIcon ?: "",
        name = name,
        description = rating?.let { "Rating: $it" } ?: "" // Use rating as description for now
    )
}

fun SeriesStream.toMovie(serverUrl: String, user: String, pass: String): Movie {
    // Series don't have a single video URL, but we map them to Movie entity for listing
    // The details screen will handle fetching episodes
    return Movie(
        id = seriesId.toString(),
        videoUri = "", // No direct video URL for a series object
        subtitleUri = null,
        posterUri = cover ?: "",
        name = name,
        description = plot ?: ""
    )
}
