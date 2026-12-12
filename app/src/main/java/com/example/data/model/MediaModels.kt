package com.example.data.model

enum class MediaType(val label: String) {
    FILM("Film"),
    SERIAL("Serial")
}

enum class Genre(val label: String) {
    DRAMA("Drama"),
    AKSI("Aksi"),
    KOMEDI("Komedi"),
    ANIMASI("Animasi"),
    ROMANSA("Romansa"),
    DOKUMENTER("Dokumenter")
}

enum class PosterStyle {
    EDITORIAL_SERIF,
    CINEMATIC_BOLD,
    NOIR_SPLIT,
    GEOMETRIC_WAVE,
    ORBIT_GLOW,
    MINIMAL_FRAME
}

enum class SubtitleLanguage(val label: String) {
    INDONESIA("Indonesia"),
    ENGLISH("English"),
    OFF("Mati")
}

data class SubtitleCue(
    val startMs: Long,
    val endMs: Long,
    val textId: String,
    val textEn: String
)

data class Episode(
    val number: Int,
    val title: String,
    val durationMinutes: Int,
    val synopsis: String,
    val videoUrl: String,
    val subtitleCues: List<SubtitleCue>
)

data class MediaItem(
    val id: String,
    val title: String,
    val tagline: String,
    val type: MediaType,
    val genres: List<Genre>,
    val year: Int,
    val rating: Double,
    val ageRating: String,
    val durationMinutes: Int,
    val synopsis: String,
    val director: String,
    val cast: List<String>,
    val isFeatured: Boolean = false,
    val isTrending: Boolean = false,
    val posterColorStart: Long,
    val posterColorEnd: Long,
    val posterAccent: Long,
    val posterStyle: PosterStyle,
    val videoUrl: String,
    val episodes: List<Episode> = emptyList(),
    val subtitleCues: List<SubtitleCue> = emptyList()
) {
    val isSeries: Boolean
        get() = type == MediaType.SERIAL && episodes.isNotEmpty()

    fun durationLabel(): String {
        return if (isSeries) {
            "${episodes.size} Episode • ${durationMinutes} mnt/ep"
        } else {
            val hours = durationMinutes / 60
            val mins = durationMinutes % 60
            if (hours > 0) "${hours}j ${mins}m" else "${mins} mnt"
        }
    }
}

data class WatchHistoryEntry(
    val mediaId: String,
    val episodeNumber: Int,
    val positionMs: Long,
    val durationMs: Long,
    val updatedAt: Long
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0.02f, 1f)
        } else {
            0.15f
        }
}
