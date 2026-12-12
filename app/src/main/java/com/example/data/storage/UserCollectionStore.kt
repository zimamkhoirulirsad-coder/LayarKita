package com.example.data.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.SubtitleLanguage
import com.example.data.model.WatchHistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.collectionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "layarkita_user_collection"
)

class UserCollectionStore(private val context: Context) {

    private object Keys {
        val WATCHLIST_IDS = stringSetPreferencesKey("watchlist_ids")
        val WATCH_HISTORY_JSON = stringPreferencesKey("watch_history_json")
        val SUBTITLE_LANGUAGE = stringPreferencesKey("subtitle_language")
        val INITIAL_SEEDED = booleanPreferencesKey("initial_seeded_v1")
    }

    val watchlistIds: Flow<Set<String>> = context.collectionDataStore.data.map { prefs ->
        prefs[Keys.WATCHLIST_IDS] ?: emptySet()
    }

    val watchHistory: Flow<List<WatchHistoryEntry>> = context.collectionDataStore.data.map { prefs ->
        parseHistory(prefs[Keys.WATCH_HISTORY_JSON])
    }

    val preferredSubtitle: Flow<SubtitleLanguage> = context.collectionDataStore.data.map { prefs ->
        val raw = prefs[Keys.SUBTITLE_LANGUAGE]
        SubtitleLanguage.entries.firstOrNull { it.name == raw } ?: SubtitleLanguage.INDONESIA
    }

    suspend fun seedDefaultsIfNeeded() {
        context.collectionDataStore.edit { prefs ->
            if (prefs[Keys.INITIAL_SEEDED] == true) return@edit
            val now = System.currentTimeMillis()
            val defaultHistory = listOf(
                WatchHistoryEntry(
                    mediaId = "pelabuhan-kabut",
                    episodeNumber = 1,
                    positionMs = 148_000L,
                    durationMs = 734_000L,
                    updatedAt = now - 3_600_000L
                ),
                WatchHistoryEntry(
                    mediaId = "langit-kertas-nusantara",
                    episodeNumber = 1,
                    positionMs = 225_000L,
                    durationMs = 596_000L,
                    updatedAt = now - 7_200_000L
                ),
                WatchHistoryEntry(
                    mediaId = "jejak-karang-banda",
                    episodeNumber = 1,
                    positionMs = 310_000L,
                    durationMs = 653_000L,
                    updatedAt = now - 14_400_000L
                )
            )
            prefs[Keys.WATCH_HISTORY_JSON] = serializeHistory(defaultHistory)
            prefs[Keys.WATCHLIST_IDS] = setOf(
                "senja-di-stasiun-tugu",
                "penjaga-langit-timau",
                "ruang-redaksi-malam"
            )
            prefs[Keys.SUBTITLE_LANGUAGE] = SubtitleLanguage.INDONESIA.name
            prefs[Keys.INITIAL_SEEDED] = true
        }
    }

    suspend fun toggleWatchlist(mediaId: String) {
        context.collectionDataStore.edit { prefs ->
            val current = prefs[Keys.WATCHLIST_IDS]?.toMutableSet() ?: mutableSetOf()
            if (current.contains(mediaId)) {
                current.remove(mediaId)
            } else {
                current.add(mediaId)
            }
            prefs[Keys.WATCHLIST_IDS] = current
        }
    }

    suspend fun recordWatchProgress(
        mediaId: String,
        episodeNumber: Int,
        positionMs: Long,
        durationMs: Long
    ) {
        context.collectionDataStore.edit { prefs ->
            val existing = parseHistory(prefs[Keys.WATCH_HISTORY_JSON])
                .filterNot { it.mediaId == mediaId }
                .toMutableList()
            val safeDuration = durationMs.coerceAtLeast(1L)
            val safePosition = positionMs.coerceIn(0L, safeDuration)
            existing.add(
                0,
                WatchHistoryEntry(
                    mediaId = mediaId,
                    episodeNumber = episodeNumber.coerceAtLeast(1),
                    positionMs = safePosition,
                    durationMs = safeDuration,
                    updatedAt = System.currentTimeMillis()
                )
            )
            prefs[Keys.WATCH_HISTORY_JSON] = serializeHistory(existing.take(24))
        }
    }

    suspend fun removeHistoryItem(mediaId: String) {
        context.collectionDataStore.edit { prefs ->
            val filtered = parseHistory(prefs[Keys.WATCH_HISTORY_JSON])
                .filterNot { it.mediaId == mediaId }
            prefs[Keys.WATCH_HISTORY_JSON] = serializeHistory(filtered)
        }
    }

    suspend fun clearHistory() {
        context.collectionDataStore.edit { prefs ->
            prefs[Keys.WATCH_HISTORY_JSON] = "[]"
        }
    }

    suspend fun clearWatchlist() {
        context.collectionDataStore.edit { prefs ->
            prefs[Keys.WATCHLIST_IDS] = emptySet()
        }
    }

    suspend fun setSubtitleLanguage(language: SubtitleLanguage) {
        context.collectionDataStore.edit { prefs ->
            prefs[Keys.SUBTITLE_LANGUAGE] = language.name
        }
    }

    private fun parseHistory(json: String?): List<WatchHistoryEntry> {
        if (json.isNullOrBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        WatchHistoryEntry(
                            mediaId = obj.getString("mediaId"),
                            episodeNumber = obj.optInt("episodeNumber", 1),
                            positionMs = obj.optLong("positionMs", 0L),
                            durationMs = obj.optLong("durationMs", 1L),
                            updatedAt = obj.optLong("updatedAt", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.updatedAt }
        }.getOrDefault(emptyList())
    }

    private fun serializeHistory(entries: List<WatchHistoryEntry>): String {
        val array = JSONArray()
        entries.forEach { entry ->
            val obj = JSONObject()
            obj.put("mediaId", entry.mediaId)
            obj.put("episodeNumber", entry.episodeNumber)
            obj.put("positionMs", entry.positionMs)
            obj.put("durationMs", entry.durationMs)
            obj.put("updatedAt", entry.updatedAt)
            array.put(obj)
        }
        return array.toString()
    }
}
