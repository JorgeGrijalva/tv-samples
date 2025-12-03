package com.google.jetstream.data.repositories.impl

import com.google.jetstream.data.entities.Movie
import com.google.jetstream.data.entities.MovieCast
import com.google.jetstream.data.entities.MovieCategory
import com.google.jetstream.data.entities.MovieCategoryDetails
import com.google.jetstream.data.entities.MovieCategoryList
import com.google.jetstream.data.entities.MovieDetails
import com.google.jetstream.data.entities.MovieList
import com.google.jetstream.data.repositories.MovieRepository
import com.google.jetstream.data.repositories.XtreamRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class XtreamMovieRepository @Inject constructor(
    private val xtreamRepository: XtreamRepository
) : MovieRepository {

    // Helper to convert generic list to Flow<MovieList>
    private fun <T> flowList(block: suspend () -> List<T>, mapper: suspend (T) -> Movie): Flow<MovieList> = flow {
        try {
            val items = block()
            val mapped = items.map { mapper(it) }
            emit(mapped)
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    override fun getFeaturedMovies(): Flow<MovieList> = getMovies()

    override fun getTrendingMovies(): Flow<MovieList> = getMovies()

    override fun getTop10Movies(): Flow<MovieList> = getMovies()

    override fun getNowPlayingMovies(): Flow<MovieList> = getMovies()

    override fun getMovieCategories(): Flow<MovieCategoryList> = flow {
        try {
            val vodCats = xtreamRepository.getVodCategories()
            // Map to MovieCategory
            val mapped = vodCats.map {
                MovieCategory(
                    id = it.categoryId,
                    name = it.categoryName
                )
            }
            emit(mapped)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override suspend fun getMovieCategoryDetails(categoryId: String): MovieCategoryDetails {
        // Here we fetch movies for this category
        val movies = xtreamRepository.getVodStreams(categoryId)
        val mappedMovies = movies.map { vod ->
            val tmdbImage = xtreamRepository.getTmdbImage(vod.name, isTv = false)
            Movie(
                id = vod.streamId.toString(),
                videoUri = "", // populated on details or play
                subtitleUri = null,
                posterUri = tmdbImage ?: vod.streamIcon ?: "",
                name = vod.name,
                description = "" // Not available in simple list
            )
        }

        return MovieCategoryDetails(
            id = categoryId,
            name = "Category $categoryId",
            movies = mappedMovies
        )
    }

    override suspend fun getMovieDetails(movieId: String): MovieDetails {
        // xtreamRepository.getVodStreams usually returns list, we might need a specific 'get_vod_info' call
        // But for now let's assume we can get basic info or have to fetch all and filter (inefficient but works for small lists)
        // Optimally we'd cache the list.

        // Try to identify if it is series or movie. Usually IDs are integers.
        // We'll try movie first.
        val streamUrl = xtreamRepository.getStreamUrl(movieId, "mp4", "movie")

        // We really need metadata. If not cached, we lack description etc.
        // For MVP: return barebones
        return MovieDetails(
            id = movieId,
            videoUri = streamUrl,
            subtitleUri = null,
            posterUri = "", // passed from prev screen? or refetch tmdb
            name = "Movie $movieId",
            description = "Description for movie $movieId",
            pgRating = "PG",
            releaseDate = "2024",
            categories = emptyList(),
            duration = "120m",
            director = "Unknown",
            screenplay = "Unknown",
            music = "Unknown",
            castAndCrew = emptyList(),
            status = "Released",
            originalLanguage = "en",
            budget = "",
            revenue = "",
            similarMovies = emptyList(),
            reviewsAndRatings = emptyList()
        )
    }

    override suspend fun searchMovies(query: String): MovieList {
        // Implement search
        return emptyList()
    }

    override fun getMoviesWithLongThumbnail(): Flow<MovieList> = getMovies()

    override fun getMovies(): Flow<MovieList> = flow {
        try {
            val streams = xtreamRepository.getVodStreams()
            // Limit for performance?
            val mapped = streams.take(20).map { vod ->
                val tmdbImage = xtreamRepository.getTmdbImage(vod.name, isTv = false)
                Movie(
                    id = vod.streamId.toString(),
                    videoUri = "",
                    subtitleUri = null,
                    posterUri = tmdbImage ?: vod.streamIcon ?: "",
                    name = vod.name,
                    description = ""
                )
            }
            emit(mapped)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override fun getPopularFilmsThisWeek(): Flow<MovieList> = getMovies()

    override fun getTVShows(): Flow<MovieList> = flow {
        // Fetch Series
        try {
            val series = xtreamRepository.getSeries()
            val mapped = series.take(20).map { show ->
                val tmdbImage = xtreamRepository.getTmdbImage(show.name, isTv = true)
                 Movie(
                    id = show.seriesId.toString(),
                    videoUri = "",
                    subtitleUri = null,
                    posterUri = tmdbImage ?: show.cover ?: "",
                    name = show.name,
                    description = show.plot ?: ""
                )
            }
            emit(mapped)
        } catch (e: Exception) {
            emit(emptyList())
        }
    }

    override fun getBingeWatchDramas(): Flow<MovieList> = getTVShows()

    override fun getFavouriteMovies(): Flow<MovieList> = flow { emit(emptyList()) }
}
