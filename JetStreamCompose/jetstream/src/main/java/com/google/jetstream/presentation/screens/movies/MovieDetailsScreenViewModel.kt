/*
 * Copyright 2023 Google LLC
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 * https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.google.jetstream.presentation.screens.movies

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.jetstream.data.entities.MovieDetails
import com.google.jetstream.data.mappers.toMovieDetails
import com.google.jetstream.data.repositories.SessionManager
import com.google.jetstream.data.repositories.XtreamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.runBlocking

@HiltViewModel
class MovieDetailsScreenViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val xtreamRepository: XtreamRepository,
    private val sessionManager: SessionManager
) : ViewModel() {
    val uiState = savedStateHandle
        .getStateFlow<String?>(MovieDetailsScreen.MovieIdBundleKey, null)
        .map { id ->
            if (id == null) {
                MovieDetailsScreenUiState.Error
            } else {
                // We don't know if it's a movie or series, so we try both
                // In a real app, we should pass the type in navigation arguments
                val url = runBlocking { sessionManager.serverUrl.first() } ?: ""
                val user = runBlocking { sessionManager.username.first() } ?: ""
                val pass = runBlocking { sessionManager.password.first() } ?: ""

                if (url.isEmpty() || user.isEmpty() || pass.isEmpty()) {
                    MovieDetailsScreenUiState.Error
                } else {
                    val intId = id.toIntOrNull()
                    if (intId != null) {
                        val vodDetails = xtreamRepository.getVodDetails(intId)
                        if (vodDetails != null) {
                            MovieDetailsScreenUiState.Done(vodDetails.toMovieDetails(url, user, pass))
                        } else {
                            val seriesDetails = xtreamRepository.getSeriesDetails(intId)
                            if (seriesDetails != null) {
                                MovieDetailsScreenUiState.Done(seriesDetails.toMovieDetails(intId, url, user, pass))
                            } else {
                                MovieDetailsScreenUiState.Error
                            }
                        }
                    } else {
                        MovieDetailsScreenUiState.Error
                    }
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MovieDetailsScreenUiState.Loading
        )
}

sealed class MovieDetailsScreenUiState {
    data object Loading : MovieDetailsScreenUiState()
    data object Error : MovieDetailsScreenUiState()
    data class Done(val movieDetails: MovieDetails) : MovieDetailsScreenUiState()
}
