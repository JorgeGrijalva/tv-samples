package com.google.jetstream.data.repositories

import com.google.jetstream.data.models.*
import com.google.jetstream.data.remote.TmdbApi
import com.google.jetstream.data.remote.XtreamCodesApi
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first

@Singleton
class XtreamRepository @Inject constructor(
    private val sessionManager: SessionManager
) {
    private val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
    private var xtreamApi: XtreamCodesApi? = null
    private var tmdbApi: TmdbApi
    private val tmdbApiKey = "7a270396f1d84fda59e6726d7958fae6" // User provided API Key
    private var tmdbConfig: TmdbImagesConfig? = null

    init {
        // Initialize TMDB API
        val tmdbRetrofit = Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(createOkHttpClient())
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
        tmdbApi = tmdbRetrofit.create(TmdbApi::class.java)
    }

    private fun createOkHttpClient(): OkHttpClient {
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)
        return OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()
    }

    private fun getApiInstance(baseUrl: String): XtreamCodesApi {
        if (xtreamApi == null) {
            val validUrl = if (baseUrl.endsWith("/")) baseUrl else "$baseUrl/"
            val retrofit = Retrofit.Builder()
                .baseUrl(validUrl)
                .client(createOkHttpClient())
                .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
                .build()
            xtreamApi = retrofit.create(XtreamCodesApi::class.java)
        }
        return xtreamApi!!
    }

    suspend fun login(url: String, user: String, pass: String): LoginResponse {
        val api = getApiInstance(url)
        val response = api.login(user, pass)
        // If login successful, save session
        if (response.userInfo.auth == 1) {
            sessionManager.saveCredentials(url, user, pass)
            // Pre-fetch TMDB config
            try {
                val config = tmdbApi.getConfiguration(tmdbApiKey)
                tmdbConfig = config.images
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        return response
    }

    private suspend fun getCredentials(): Triple<String, String, String>? {
        val url = sessionManager.serverUrl.first() ?: return null
        val user = sessionManager.username.first() ?: return null
        val pass = sessionManager.password.first() ?: return null
        getApiInstance(url) // ensure API is init
        return Triple(url, user, pass)
    }

    suspend fun getLiveCategories(): List<LiveCategory> {
        val (_, user, pass) = getCredentials() ?: return emptyList()
        return xtreamApi?.getLiveCategories(user, pass) ?: emptyList()
    }

    suspend fun getLiveStreams(categoryId: String? = null): List<LiveStream> {
        val (_, user, pass) = getCredentials() ?: return emptyList()
        return xtreamApi?.getLiveStreams(user, pass, categoryId = categoryId) ?: emptyList()
    }

    suspend fun getVodCategories(): List<VodCategory> {
        val (_, user, pass) = getCredentials() ?: return emptyList()
        return xtreamApi?.getVodCategories(user, pass) ?: emptyList()
    }

    suspend fun getVodStreams(categoryId: String? = null): List<VodStream> {
        val (_, user, pass) = getCredentials() ?: return emptyList()
        val streams = xtreamApi?.getVodStreams(user, pass, categoryId = categoryId) ?: emptyList()

        // Enhance with TMDB
        // Doing this for all items might be slow, so usually done lazily or in parallel
        // For this demo, let's map it but maybe just return the streams and handle images in UI or suspend
        return streams
    }

    suspend fun getSeriesCategories(): List<SeriesCategory> {
        val (_, user, pass) = getCredentials() ?: return emptyList()
        return xtreamApi?.getSeriesCategories(user, pass) ?: emptyList()
    }

    suspend fun getSeries(categoryId: String? = null): List<SeriesStream> {
        val (_, user, pass) = getCredentials() ?: return emptyList()
        return xtreamApi?.getSeries(user, pass, categoryId = categoryId) ?: emptyList()
    }

    suspend fun getTmdbImage(title: String, isTv: Boolean): String? {
        try {
            if (tmdbConfig == null) {
                val config = tmdbApi.getConfiguration(tmdbApiKey)
                tmdbConfig = config.images
            }
            val search = if (isTv) {
                tmdbApi.searchTv(tmdbApiKey, title)
            } else {
                tmdbApi.searchMovie(tmdbApiKey, title)
            }

            val result = search.results.firstOrNull() ?: return null
            val path = result.posterPath ?: result.backdropPath ?: return null

            // Construct URL: base_url + size + path
            // e.g., http://image.tmdb.org/t/p/ + w500 + /path.jpg
            val baseUrl = tmdbConfig?.secureBaseUrl ?: "https://image.tmdb.org/t/p/"
            return "${baseUrl}w500$path"
        } catch (e: Exception) {
            e.printStackTrace()
            return null
        }
    }

    suspend fun getStreamUrl(streamId: String, extension: String, streamType: String = "live"): String {
        val (url, user, pass) = getCredentials() ?: return ""
        val validUrl = if (url.endsWith("/")) url else "$url/"
        return when(streamType) {
            "movie" -> "${validUrl}movie/$user/$pass/$streamId.$extension"
            "series" -> "${validUrl}series/$user/$pass/$streamId.$extension"
            else -> "${validUrl}live/$user/$pass/$streamId.$extension"
        }
    }

    suspend fun getVodDetails(streamId: Int): VodInfoResponse? {
        val (_, user, pass) = getCredentials() ?: return null
        return try {
            xtreamApi?.getVodInfo(user, pass, vodId = streamId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getSeriesDetails(seriesId: Int): SeriesInfoResponse? {
        val (_, user, pass) = getCredentials() ?: return null
        return try {
            xtreamApi?.getSeriesInfo(user, pass, seriesId = seriesId)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
