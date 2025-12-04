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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.jetstream.data.mappers.MovieCategory
import com.google.jetstream.data.mappers.toMovie
import com.google.jetstream.data.repositories.SessionManager
import com.google.jetstream.data.repositories.XtreamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class MoviesScreenViewModel @Inject constructor(
    private val xtreamRepository: XtreamRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<MoviesScreenUiState>(MoviesScreenUiState.Loading)
    val uiState: StateFlow<MoviesScreenUiState> = _uiState

    init {
        fetchMovies()
    }

    private fun fetchMovies() {
        viewModelScope.launch {
            try {
                val url = sessionManager.serverUrl.first() ?: return@launch
                val user = sessionManager.username.first() ?: return@launch
                val pass = sessionManager.password.first() ?: return@launch

                val categories = xtreamRepository.getVodCategories()
                val categoryList = mutableListOf<MovieCategory>()

                // For demo purposes, we limit to first 5 categories to avoid too many requests at once
                // In a real app, you might want to load these lazily or with pagination
                categories.take(10).forEach { category ->
                    val streams = xtreamRepository.getVodStreams(category.categoryId)
                    if (streams.isNotEmpty()) {
                        val movieList = streams.map { it.toMovie(url, user, pass) }
                        categoryList.add(
                            MovieCategory(
                                id = category.categoryId,
                                name = category.categoryName,
                                movieList = movieList
                            )
                        )
                    }
                }

                _uiState.value = MoviesScreenUiState.Ready(categoryList)
            } catch (e: Exception) {
                e.printStackTrace()
                // Handle error state if needed
            }
        }
    }
}

sealed interface MoviesScreenUiState {
    data object Loading : MoviesScreenUiState
    data class Ready(
        val categoryList: List<MovieCategory>
    ) : MoviesScreenUiState
}
