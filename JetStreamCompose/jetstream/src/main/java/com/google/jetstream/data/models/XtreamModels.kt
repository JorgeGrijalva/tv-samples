package com.google.jetstream.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginResponse(
    @SerialName("user_info") val userInfo: UserInfo,
    @SerialName("server_info") val serverInfo: ServerInfo
)

@Serializable
data class UserInfo(
    @SerialName("username") val username: String,
    @SerialName("password") val password: String,
    @SerialName("message") val message: String,
    @SerialName("auth") val auth: Int,
    @SerialName("status") val status: String,
    @SerialName("exp_date") val expDate: String? = null,
    @SerialName("is_trial") val isTrial: String? = null,
    @SerialName("active_cons") val activeCons: Int? = null,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("max_connections") val maxConnections: String? = null,
    @SerialName("allowed_output_formats") val allowedOutputFormats: List<String> = emptyList()
)

@Serializable
data class ServerInfo(
    @SerialName("url") val url: String,
    @SerialName("port") val port: String,
    @SerialName("https_port") val httpsPort: String,
    @SerialName("server_protocol") val serverProtocol: String,
    @SerialName("rtmp_port") val rtmpPort: String,
    @SerialName("timezone") val timezone: String,
    @SerialName("timestamp_now") val timestampNow: Int,
    @SerialName("time_now") val timeNow: String
)

@Serializable
data class LiveCategory(
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("parent_id") val parentId: Int
)

@Serializable
data class LiveStream(
    @SerialName("num") val num: Int,
    @SerialName("name") val name: String,
    @SerialName("stream_type") val streamType: String,
    @SerialName("stream_id") val streamId: Int,
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("epg_channel_id") val epgChannelId: String? = null,
    @SerialName("added") val added: String? = null,
    @SerialName("category_id") val categoryId: String,
    @SerialName("custom_sid") val customSid: String? = null,
    @SerialName("tv_archive") val tvArchive: Int,
    @SerialName("direct_source") val directSource: String? = null,
    @SerialName("tv_archive_duration") val tvArchiveDuration: Int
)

@Serializable
data class VodCategory(
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("parent_id") val parentId: Int
)

@Serializable
data class VodStream(
    @SerialName("num") val num: Int,
    @SerialName("name") val name: String,
    @SerialName("stream_type") val streamType: String,
    @SerialName("stream_id") val streamId: Int,
    @SerialName("stream_icon") val streamIcon: String? = null,
    @SerialName("rating") val rating: String? = null,
    @SerialName("rating_5based") val rating5Based: Double? = null,
    @SerialName("added") val added: String? = null,
    @SerialName("category_id") val categoryId: String,
    @SerialName("container_extension") val containerExtension: String? = null,
    @SerialName("custom_sid") val customSid: String? = null,
    @SerialName("direct_source") val directSource: String? = null
)

@Serializable
data class SeriesCategory(
    @SerialName("category_id") val categoryId: String,
    @SerialName("category_name") val categoryName: String,
    @SerialName("parent_id") val parentId: Int
)

@Serializable
data class SeriesStream(
    @SerialName("num") val num: Int,
    @SerialName("name") val name: String,
    @SerialName("series_id") val seriesId: Int,
    @SerialName("cover") val cover: String? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("cast") val cast: String? = null,
    @SerialName("director") val director: String? = null,
    @SerialName("genre") val genre: String? = null,
    @SerialName("releaseDate") val releaseDate: String? = null,
    @SerialName("last_modified") val lastModified: String? = null,
    @SerialName("rating") val rating: String? = null,
    @SerialName("rating_5based") val rating5Based: Double? = null,
    @SerialName("backdrop_path") val backdropPath: List<String>? = null,
    @SerialName("youtube_trailer") val youtubeTrailer: String? = null,
    @SerialName("episode_run_time") val episodeRunTime: String? = null,
    @SerialName("category_id") val categoryId: String
)

@Serializable
data class VodInfoResponse(
    @SerialName("info") val info: VodInfo,
    @SerialName("movie_data") val movieData: VodStream
)

@Serializable
data class VodInfo(
    @SerialName("movie_image") val movieImage: String? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("cast") val cast: String? = null,
    @SerialName("director") val director: String? = null,
    @SerialName("genre") val genre: String? = null,
    @SerialName("releasedate") val releaseDate: String? = null,
    @SerialName("rating") val rating: String? = null,
    @SerialName("duration") val duration: String? = null,
    @SerialName("tmdb_id") val tmdbId: String? = null
)

@Serializable
data class SeriesInfoResponse(
    @SerialName("info") val info: SeriesInfo,
    @SerialName("episodes") val episodes: Map<String, List<Episode>> = emptyMap()
)

@Serializable
data class SeriesInfo(
    @SerialName("name") val name: String? = null,
    @SerialName("cover") val cover: String? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("cast") val cast: String? = null,
    @SerialName("director") val director: String? = null,
    @SerialName("genre") val genre: String? = null,
    @SerialName("releaseDate") val releaseDate: String? = null,
    @SerialName("rating") val rating: String? = null,
    @SerialName("backdrop_path") val backdropPath: List<String>? = null,
    @SerialName("youtube_trailer") val youtubeTrailer: String? = null
)

@Serializable
data class Episode(
    @SerialName("id") val id: String,
    @SerialName("episode_num") val episodeNum: Int, // Sometimes String in bad APIs, but usually Int
    @SerialName("title") val title: String,
    @SerialName("container_extension") val containerExtension: String,
    @SerialName("info") val info: EpisodeInfo? = null,
    @SerialName("custom_sid") val customSid: String? = null,
    @SerialName("added") val added: String? = null,
    @SerialName("season") val season: Int,
    @SerialName("direct_source") val directSource: String? = null
)

@Serializable
data class EpisodeInfo(
    @SerialName("movie_image") val movieImage: String? = null,
    @SerialName("plot") val plot: String? = null,
    @SerialName("releasedate") val releaseDate: String? = null,
    @SerialName("rating") val rating: String? = null,
    @SerialName("duration") val duration: String? = null,
    @SerialName("tmdb_id") val tmdbId: String? = null
)
