package com.google.jetstream.data.remote

import com.google.jetstream.data.models.TmdbConfigurationResponse
import com.google.jetstream.data.models.TmdbSearchResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TmdbApi {
    @GET("configuration")
    suspend fun getConfiguration(
        @Query("api_key") apiKey: String
    ): TmdbConfigurationResponse

    @GET("search/movie")
    suspend fun searchMovie(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbSearchResponse

    @GET("search/tv")
    suspend fun searchTv(
        @Query("api_key") apiKey: String,
        @Query("query") query: String
    ): TmdbSearchResponse
}
