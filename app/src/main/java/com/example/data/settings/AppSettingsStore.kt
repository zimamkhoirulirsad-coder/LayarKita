package com.example.data.settings

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Terang"),
    DARK("Gelap")
}

enum class AccentColor(val label: String, val argb: Long) {
    TEAL("Teal", 0xFF14C8B8),
    PURPLE("Ungu", 0xFF9B7EDE),
    BLUE("Biru", 0xFF4DA3FF),
    PINK("Merah Muda", 0xFFFF7EB6),
    GOLD("Emas", 0xFFF4B860),
    GREEN("Hijau", 0xFF5FD68B)
}

enum class VideoQuality(val label: String, val maxHeight: Int) {
    AUTO("Otomatis", Int.MAX_VALUE),
    P1080("1080p", 1080),
    P720("720p", 720),
    P480("480p", 480),
    P360("360p", 360)
}

data class AppSettings(
    val liquidGlass: Boolean = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
    val glassPerformance: Boolean = false,
    val themeMode: ThemeMode = ThemeMode.DARK,
    val accent: AccentColor = AccentColor.TEAL,
    val videoQuality: VideoQuality = VideoQuality.AUTO,
    val subtitleTextScale: Float = 1f,
    val autoplayNextEpisode: Boolean = true,
    val resumePlayback: Boolean = true,
    val dataSaver: Boolean = false,
    val downloadsWifiOnly: Boolean = true
) {
    val liquidGlassSupported: Boolean
        get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
}

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "layarkita_app_settings"
)

class AppSettingsStore(private val context: Context) {

    private object Keys {
        val LIQUID_GLASS = booleanPreferencesKey("liquid_glass")
        val GLASS_PERFORMANCE = booleanPreferencesKey("glass_performance")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ACCENT = stringPreferencesKey("accent_color")
        val VIDEO_QUALITY = stringPreferencesKey("video_quality")
        val SUBTITLE_TEXT_SCALE = floatPreferencesKey("subtitle_text_scale")
        val AUTOPLAY_NEXT = booleanPreferencesKey("autoplay_next_episode")
        val RESUME_PLAYBACK = booleanPreferencesKey("resume_playback")
        val DATA_SAVER = booleanPreferencesKey("data_saver")
        val DOWNLOADS_WIFI_ONLY = booleanPreferencesKey("downloads_wifi_only")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        val defaults = AppSettings()
        AppSettings(
            liquidGlass = prefs[Keys.LIQUID_GLASS] ?: defaults.liquidGlass,
            glassPerformance = prefs[Keys.GLASS_PERFORMANCE] ?: defaults.glassPerformance,
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], defaults.themeMode),
            accent = enumOrDefault(prefs[Keys.ACCENT], defaults.accent),
            videoQuality = enumOrDefault(prefs[Keys.VIDEO_QUALITY], defaults.videoQuality),
            subtitleTextScale = (prefs[Keys.SUBTITLE_TEXT_SCALE] ?: defaults.subtitleTextScale)
                .coerceIn(0.8f, 1.6f),
            autoplayNextEpisode = prefs[Keys.AUTOPLAY_NEXT] ?: defaults.autoplayNextEpisode,
            resumePlayback = prefs[Keys.RESUME_PLAYBACK] ?: defaults.resumePlayback,
            dataSaver = prefs[Keys.DATA_SAVER] ?: defaults.dataSaver,
            downloadsWifiOnly = prefs[Keys.DOWNLOADS_WIFI_ONLY] ?: defaults.downloadsWifiOnly
        )
    }

    suspend fun setLiquidGlass(enabled: Boolean) = edit { it[Keys.LIQUID_GLASS] = enabled }
    suspend fun setGlassPerformance(enabled: Boolean) = edit { it[Keys.GLASS_PERFORMANCE] = enabled }
    suspend fun setThemeMode(mode: ThemeMode) = edit { it[Keys.THEME_MODE] = mode.name }
    suspend fun setAccent(accent: AccentColor) = edit { it[Keys.ACCENT] = accent.name }
    suspend fun setVideoQuality(quality: VideoQuality) = edit { it[Keys.VIDEO_QUALITY] = quality.name }
    suspend fun setSubtitleTextScale(scale: Float) =
        edit { it[Keys.SUBTITLE_TEXT_SCALE] = scale.coerceIn(0.8f, 1.6f) }
    suspend fun setAutoplayNextEpisode(enabled: Boolean) = edit { it[Keys.AUTOPLAY_NEXT] = enabled }
    suspend fun setResumePlayback(enabled: Boolean) = edit { it[Keys.RESUME_PLAYBACK] = enabled }
    suspend fun setDataSaver(enabled: Boolean) = edit { it[Keys.DATA_SAVER] = enabled }
    suspend fun setDownloadsWifiOnly(enabled: Boolean) = edit { it[Keys.DOWNLOADS_WIFI_ONLY] = enabled }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.settingsDataStore.edit(block)
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T =
        enumValues<T>().firstOrNull { it.name == raw } ?: default
}
