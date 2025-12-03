package com.google.jetstream.presentation.screens.livetv

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.tv.material3.Card
import androidx.tv.material3.Text
import coil.compose.AsyncImage
import com.google.jetstream.data.models.LiveCategory
import com.google.jetstream.data.models.LiveStream
import com.google.jetstream.data.repositories.XtreamRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LiveTvViewModel @Inject constructor(
    private val repository: XtreamRepository
) : ViewModel() {
    private val _categories = MutableStateFlow<List<LiveCategory>>(emptyList())
    val categories = _categories.asStateFlow()

    private val _channels = MutableStateFlow<List<LiveStream>>(emptyList())
    val channels = _channels.asStateFlow()

    private val _selectedCategory = MutableStateFlow<LiveCategory?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    init {
        loadCategories()
    }

    private fun loadCategories() {
        viewModelScope.launch {
            try {
                _categories.value = repository.getLiveCategories()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun selectCategory(category: LiveCategory) {
        _selectedCategory.value = category
        loadChannels(category.categoryId)
    }

    fun clearCategorySelection() {
        _selectedCategory.value = null
        _channels.value = emptyList()
    }

    private fun loadChannels(categoryId: String) {
        viewModelScope.launch {
            try {
                _channels.value = repository.getLiveStreams(categoryId)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    suspend fun getStreamUrl(streamId: Int, extension: String = "ts"): String {
        return repository.getStreamUrl(streamId.toString(), extension)
    }
}

@Composable
fun LiveTvScreen(
    onChannelSelected: (String, String) -> Unit, // Url, Title
    viewModel: LiveTvViewModel = hiltViewModel()
) {
    val categories by viewModel.categories.collectAsState()
    val channels by viewModel.channels.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val scope = rememberCoroutineScope()

    if (selectedCategory != null) {
        BackHandler {
            viewModel.clearCategorySelection()
        }

        // Show Channels
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier.fillMaxSize().padding(16.dp),
            content = {
                items(channels) { channel ->
                    ChannelCard(channel = channel, onClick = {
                        scope.launch {
                            val url = viewModel.getStreamUrl(channel.streamId)
                            onChannelSelected(url, channel.name)
                        }
                    })
                }
            }
        )
    } else {
        // Show Categories
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize().padding(16.dp),
            content = {
                items(categories) { category ->
                    CategoryCard(category = category, onClick = { viewModel.selectCategory(category) })
                }
            }
        )
    }
}

@Composable
fun CategoryCard(
    category: LiveCategory,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.padding(8.dp)
    ) {
        Box(modifier = Modifier.padding(16.dp)) {
            Text(text = category.categoryName)
        }
    }
}

@Composable
fun ChannelCard(
    channel: LiveStream,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.padding(8.dp)
    ) {
        Box {
            if (!channel.streamIcon.isNullOrBlank()) {
                AsyncImage(
                    model = channel.streamIcon,
                    contentDescription = channel.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                 Box(modifier = Modifier.padding(16.dp)) {
                     Text(text = channel.name)
                 }
            }
            // Overlay text if needed
            // Text(text = channel.name, modifier = Modifier.align(Alignment.BottomStart).padding(4.dp))
        }
    }
}
