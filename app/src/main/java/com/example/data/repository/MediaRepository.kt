package com.example.data.repository

import com.example.data.catalog.SampleCatalog
import com.example.data.model.Genre
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.SubtitleLanguage
import com.example.data.model.WatchHistoryEntry
import com.example.data.settings.AccentColor
import com.example.data.settings.AppSettings
import com.example.data.settings.AppSettingsStore
import com.example.data.settings.ThemeMode
import com.example.data.settings.VideoQuality
import com.example.data.storage.UserCollectionStore
import kotlinx.coroutines.flow.Flow

class MediaRepository(
    private val collectionStore: UserCollectionStore,
    private val settingsStore: AppSettingsStore
) {
    val allItems: List<MediaItem> = SampleCatalog.items

    val featuredItems: List<MediaItem> = allItems.filter { it.isFeatured }

    val trendingItems: List<MediaItem> = allItems.filter { it.isTrending }

    val topRatedItems: List<MediaItem> = allItems.sortedByDescending { it.rating }.take(10)

    val watchlistIds: Flow<Set<String>> = collectionStore.watchlistIds

    val watchHistory: Flow<List<WatchHistoryEntry>> = collectionStore.watchHistory

    val preferredSubtitle: Flow<SubtitleLanguage> = collectionStore.preferredSubtitle

    val appSettings: Flow<AppSettings> = settingsStore.settings

    suspend fun initialize() {
        collectionStore.seedDefaultsIfNeeded()
    }

    fun findById(id: String): MediaItem? = allItems.firstOrNull { it.id == id }

    fun itemsByGenre(genre: Genre): List<MediaItem> =
        allItems.filter { genre in it.genres }

    fun filterCatalog(genre: Genre?, type: MediaType?): List<MediaItem> {
        return allItems.filter { item ->
            val matchesGenre = genre == null || genre in item.genres
            val matchesType = type == null || item.type == type
            matchesGenre && matchesType
        }
    }

    fun search(query: String): List<MediaItem> {
        val trimmed = query.trim().lowercase()
        if (trimmed.isEmpty()) return emptyList()
        return allItems.filter { item ->
            item.title.lowercase().contains(trimmed) ||
                item.tagline.lowercase().contains(trimmed) ||
                item.synopsis.lowercase().contains(trimmed) ||
                item.director.lowercase().contains(trimmed) ||
                item.type.label.lowercase().contains(trimmed) ||
                item.genres.any { it.label.lowercase().contains(trimmed) } ||
                item.cast.any { it.lowercase().contains(trimmed) }
        }
    }

    fun similarItems(item: MediaItem): List<MediaItem> {
        return allItems
            .filter { it.id != item.id }
            .sortedByDescending { candidate ->
                val sharedGenres = candidate.genres.count { it in item.genres }
                val sameTypeBonus = if (candidate.type == item.type) 1 else 0
                sharedGenres * 10 + sameTypeBonus * 3 + candidate.rating
            }
            .take(8)
    }

    suspend fun toggleWatchlist(mediaId: String) = collectionStore.toggleWatchlist(mediaId)

    suspend fun recordWatchProgress(
        mediaId: String,
        episodeNumber: Int,
        positionMs: Long,
        durationMs: Long
    ) = collectionStore.recordWatchProgress(mediaId, episodeNumber, positionMs, durationMs)

    suspend fun removeHistoryItem(mediaId: String) = collectionStore.removeHistoryItem(mediaId)

    suspend fun clearHistory() = collectionStore.clearHistory()

    suspend fun setSubtitleLanguage(language: SubtitleLanguage) =
        collectionStore.setSubtitleLanguage(language)

    suspend fun clearWatchlist() = collectionStore.clearWatchlist()

    suspend fun setLiquidGlass(enabled: Boolean) = settingsStore.setLiquidGlass(enabled)
    suspend fun setGlassPerformance(enabled: Boolean) = settingsStore.setGlassPerformance(enabled)
    suspend fun setThemeMode(mode: ThemeMode) = settingsStore.setThemeMode(mode)
    suspend fun setAccent(accent: AccentColor) = settingsStore.setAccent(accent)
    suspend fun setVideoQuality(quality: VideoQuality) = settingsStore.setVideoQuality(quality)
    suspend fun setSubtitleTextScale(scale: Float) = settingsStore.setSubtitleTextScale(scale)
    suspend fun setAutoplayNextEpisode(enabled: Boolean) = settingsStore.setAutoplayNextEpisode(enabled)
    suspend fun setResumePlayback(enabled: Boolean) = settingsStore.setResumePlayback(enabled)
    suspend fun setDataSaver(enabled: Boolean) = settingsStore.setDataSaver(enabled)
    suspend fun setDownloadsWifiOnly(enabled: Boolean) = settingsStore.setDownloadsWifiOnly(enabled)
}
