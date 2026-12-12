package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Genre
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.SubtitleLanguage
import com.example.data.model.WatchHistoryEntry
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LayarKitaViewModel(
    val repository: MediaRepository
) : ViewModel() {

    val allItems: List<MediaItem> = repository.allItems
    val featuredItems: List<MediaItem> = repository.featuredItems
    val trendingItems: List<MediaItem> = repository.trendingItems
    val topRatedItems: List<MediaItem> = repository.topRatedItems

    val watchlistIds: StateFlow<Set<String>> = repository.watchlistIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val watchHistory: StateFlow<List<WatchHistoryEntry>> = repository.watchHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val preferredSubtitle: StateFlow<SubtitleLanguage> = repository.preferredSubtitle
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SubtitleLanguage.INDONESIA)

    private val _selectedGenre = MutableStateFlow<Genre?>(null)
    val selectedGenre: StateFlow<Genre?> = _selectedGenre.asStateFlow()

    private val _selectedType = MutableStateFlow<MediaType?>(null)
    val selectedType: StateFlow<MediaType?> = _selectedType.asStateFlow()

    val exploreItems: StateFlow<List<MediaItem>> = combine(
        _selectedGenre,
        _selectedType
    ) { genre, type ->
        repository.filterCatalog(genre, type)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), repository.allItems)

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val searchResults: StateFlow<List<MediaItem>> = _searchQuery
        .combine(MutableStateFlow(Unit)) { query, _ ->
            repository.search(query)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _featuredIndex = MutableStateFlow(0)
    val featuredIndex: StateFlow<Int> = _featuredIndex.asStateFlow()

    init {
        viewModelScope.launch {
            repository.initialize()
        }
    }

    fun selectFeaturedIndex(index: Int) {
        if (featuredItems.isNotEmpty()) {
            _featuredIndex.value = index.coerceIn(0, featuredItems.lastIndex)
        }
    }

    fun selectExploreGenre(genre: Genre?) {
        _selectedGenre.value = genre
    }

    fun selectExploreType(type: MediaType?) {
        _selectedType.value = type
    }

    fun resetExploreFilters() {
        _selectedGenre.value = null
        _selectedType.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleWatchlist(mediaId: String) {
        viewModelScope.launch {
            repository.toggleWatchlist(mediaId)
        }
    }

    fun recordWatchProgress(
        mediaId: String,
        episodeNumber: Int,
        positionMs: Long,
        durationMs: Long
    ) {
        viewModelScope.launch {
            repository.recordWatchProgress(mediaId, episodeNumber, positionMs, durationMs)
        }
    }

    fun removeHistoryItem(mediaId: String) {
        viewModelScope.launch {
            repository.removeHistoryItem(mediaId)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    fun setSubtitleLanguage(language: SubtitleLanguage) {
        viewModelScope.launch {
            repository.setSubtitleLanguage(language)
        }
    }

    fun findById(id: String): MediaItem? = repository.findById(id)

    fun itemsByGenre(genre: Genre): List<MediaItem> = repository.itemsByGenre(genre)

    fun similarItems(item: MediaItem): List<MediaItem> = repository.similarItems(item)

    fun historyFor(mediaId: String): WatchHistoryEntry? =
        watchHistory.value.firstOrNull { it.mediaId == mediaId }

    class Factory(private val repository: MediaRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LayarKitaViewModel(repository) as T
        }
    }
}
