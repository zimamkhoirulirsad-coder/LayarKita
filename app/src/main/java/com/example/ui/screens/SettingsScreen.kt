package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brightness4
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.VideoSettings
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.SubtitleLanguage
import com.example.data.settings.AccentColor
import com.example.data.settings.ThemeMode
import com.example.data.settings.VideoQuality
import com.example.ui.components.IosSwitch
import com.example.ui.components.PillSegmentedControl
import com.example.ui.viewmodel.LayarKitaViewModel
import java.util.Locale

// Gaya grouped-list iOS seperti layar Pengaturan BitChord: judul besar,
// kolom cari, kartu kelompok radius 14 inset 16, header huruf besar kecil,
// baris ikon 22dp + judul/subjudul + kontrol kanan, divider inset ke teks.
private val GroupShape = RoundedCornerShape(14.dp)
private val GROUP_INSET = 16.dp
private val ROW_INSET = 16.dp
private val ICON_SIZE = 22.dp
private val ICON_GAP = 14.dp
private val TEXT_INSET = ROW_INSET + ICON_SIZE + ICON_GAP

@Composable
fun SettingsScreen(
    viewModel: LayarKitaViewModel,
    contentPadding: PaddingValues
) {
    val settings by viewModel.appSettings.collectAsStateWithLifecycle()
    val preferredSubtitle by viewModel.preferredSubtitle.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val watchlistIds by viewModel.watchlistIds.collectAsStateWithLifecycle()
    var search by remember { mutableStateOf("") }
    var expandedChoice by remember { mutableStateOf<String?>(null) }
    var confirmClearHistory by remember { mutableStateOf(false) }
    var confirmClearWatchlist by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val versionName = remember {
        runCatching {
            context.packageManager.getPackageInfo(context.packageName, 0).versionName
        }.getOrNull() ?: "1.0"
    }

    fun matches(vararg keywords: String): Boolean {
        val q = search.trim().lowercase()
        return q.isEmpty() || keywords.any { it.lowercase().contains(q) }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = contentPadding.calculateBottomPadding() + 24.dp)
            .testTag("settings_screen")
    ) {
        Text(
            text = "Pengaturan",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp)
        )
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            placeholder = { Text("Cari pengaturan") },
            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = GROUP_INSET, vertical = 12.dp)
        )

        // ---- Tampilan ----
        SettingsGroup(header = "Tampilan") {
            if (matches("tema", "gelap", "terang", "dark", "light")) {
                SettingsRow(icon = Icons.Rounded.Brightness4, title = "Tema")
                PillSegmentedControl(
                    options = ThemeMode.entries.map { it.label },
                    selectedIndex = ThemeMode.entries.indexOf(settings.themeMode),
                    onSelect = { viewModel.setThemeMode(ThemeMode.entries[it]) },
                    modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET, bottom = 14.dp)
                )
                RowDivider()
            }
            if (matches("warna", "aksen", "accent")) {
                SettingsRow(
                    icon = Icons.Rounded.Palette,
                    title = "Warna Aksen",
                    value = settings.accent.label,
                    onClick = {
                        expandedChoice = if (expandedChoice == "accent") null else "accent"
                    }
                )
                if (expandedChoice == "accent") {
                    AccentColor.entries.forEach { accent ->
                        ChoiceRow(
                            title = accent.label,
                            selected = settings.accent == accent,
                            swatch = Color(accent.argb)
                        ) { viewModel.setAccent(accent) }
                    }
                }
                RowDivider()
            }
            if (matches("liquid glass", "kaca", "glass", "blur")) {
                SettingsRow(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Liquid Glass",
                    subtitle = if (settings.liquidGlassSupported) {
                        "Kaca membias sungguhan di bilah navigasi melayang. " +
                            "Hanya Android 12+; memakai GPU lebih banyak. " +
                            "Matikan bila HP terasa berat, panas, atau boros baterai."
                    } else {
                        "Tidak tersedia di perangkat ini (butuh Android 12+)."
                    },
                    enabled = settings.liquidGlassSupported,
                    trailing = {
                        IosSwitch(
                            checked = settings.liquidGlass && settings.liquidGlassSupported,
                            onCheckedChange = viewModel::setLiquidGlass,
                            enabled = settings.liquidGlassSupported,
                            modifier = Modifier.testTag("settings_liquid_glass_switch")
                        )
                    },
                    onClick = {
                        if (settings.liquidGlassSupported) {
                            viewModel.setLiquidGlass(!settings.liquidGlass)
                        }
                    }
                )
                // Sub-baris hanya saat Liquid Glass menyala, seperti BitChord:
                // ia mengkualifikasi kacanya, bukan berdiri sendiri.
                if (settings.liquidGlass && settings.liquidGlassSupported) {
                    SettingsSubRow(
                        title = "Performa Kaca Lebih Baik",
                        subtitle = "Blur frost lebih kuat tanpa saturasi, lebih ringan di GPU.",
                        checked = settings.glassPerformance,
                        onCheckedChange = viewModel::setGlassPerformance
                    )
                }
            }
        }

        // ---- Pemutaran ----
        SettingsGroup(header = "Pemutaran") {
            if (matches("kualitas", "video", "quality", "resolusi")) {
                SettingsRow(
                    icon = Icons.Rounded.VideoSettings,
                    title = "Kualitas Video",
                    subtitle = "Batas kualitas tertinggi saat streaming.",
                    value = settings.videoQuality.label,
                    onClick = {
                        expandedChoice = if (expandedChoice == "quality") null else "quality"
                    }
                )
                if (expandedChoice == "quality") {
                    VideoQuality.entries.forEach { quality ->
                        ChoiceRow(
                            title = quality.label,
                            selected = settings.videoQuality == quality
                        ) { viewModel.setVideoQuality(quality) }
                    }
                }
                RowDivider()
            }
            if (matches("subtitle", "takarir", "bahasa")) {
                SettingsRow(
                    icon = Icons.Rounded.Subtitles,
                    title = "Subtitle Bawaan",
                    value = when (preferredSubtitle) {
                        SubtitleLanguage.INDONESIA -> "Indonesia"
                        SubtitleLanguage.ENGLISH -> "English"
                        SubtitleLanguage.OFF -> "Mati"
                    },
                    onClick = {
                        expandedChoice = if (expandedChoice == "subtitle") null else "subtitle"
                    }
                )
                if (expandedChoice == "subtitle") {
                    listOf(
                        SubtitleLanguage.INDONESIA to "Indonesia",
                        SubtitleLanguage.ENGLISH to "English",
                        SubtitleLanguage.OFF to "Mati"
                    ).forEach { (language, label) ->
                        ChoiceRow(title = label, selected = preferredSubtitle == language) {
                            viewModel.setSubtitleLanguage(language)
                        }
                    }
                }
                RowDivider()
            }
            if (matches("ukuran teks", "subtitle", "font")) {
                SettingsRow(
                    icon = Icons.Rounded.TextFields,
                    title = "Ukuran Teks Subtitle",
                    value = "${(settings.subtitleTextScale * 100).toInt()}%"
                )
                Slider(
                    value = settings.subtitleTextScale,
                    onValueChange = viewModel::setSubtitleTextScale,
                    valueRange = 0.8f..1.6f,
                    steps = 7,
                    colors = SliderDefaults.colors(
                        thumbColor = MaterialTheme.colorScheme.primary,
                        activeTrackColor = MaterialTheme.colorScheme.primary,
                        inactiveTrackColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.padding(start = ROW_INSET, end = ROW_INSET)
                )
                Text(
                    text = "Contoh teks subtitle",
                    style = MaterialTheme.typography.bodyMedium,
                    fontSize = MaterialTheme.typography.bodyMedium.fontSize *
                        settings.subtitleTextScale,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = TEXT_INSET, end = ROW_INSET, bottom = 12.dp)
                )
                RowDivider()
            }
            if (matches("otomatis", "episode berikutnya", "autoplay")) {
                SettingsRow(
                    icon = Icons.Rounded.SkipNext,
                    title = "Putar Episode Berikutnya Otomatis",
                    trailing = {
                        IosSwitch(
                            checked = settings.autoplayNextEpisode,
                            onCheckedChange = viewModel::setAutoplayNextEpisode
                        )
                    },
                    onClick = { viewModel.setAutoplayNextEpisode(!settings.autoplayNextEpisode) }
                )
                RowDivider()
            }
            if (matches("lanjutkan", "posisi terakhir", "resume")) {
                SettingsRow(
                    icon = Icons.Rounded.PlayCircle,
                    title = "Lanjutkan dari Posisi Terakhir",
                    subtitle = "Video dimulai dari posisi terakhir ditonton.",
                    trailing = {
                        IosSwitch(
                            checked = settings.resumePlayback,
                            onCheckedChange = viewModel::setResumePlayback
                        )
                    },
                    onClick = { viewModel.setResumePlayback(!settings.resumePlayback) }
                )
            }
        }

        // ---- Data & Unduhan ----
        SettingsGroup(header = "Data & Unduhan") {
            if (matches("hemat data", "data saver", "seluler")) {
                SettingsRow(
                    icon = Icons.Rounded.DataSaverOn,
                    title = "Hemat Data",
                    subtitle = "Batasi kualitas ke 480p saat memakai data seluler.",
                    trailing = {
                        IosSwitch(
                            checked = settings.dataSaver,
                            onCheckedChange = viewModel::setDataSaver
                        )
                    },
                    onClick = { viewModel.setDataSaver(!settings.dataSaver) }
                )
                RowDivider()
            }
            if (matches("unduhan", "wifi", "download")) {
                SettingsRow(
                    icon = Icons.Rounded.Wifi,
                    title = "Unduhan Hanya Wi-Fi",
                    subtitle = "Fitur unduh offline belum ada; pengaturan ini " +
                        "tersimpan untuk nanti.",
                    trailing = {
                        IosSwitch(
                            checked = settings.downloadsWifiOnly,
                            onCheckedChange = viewModel::setDownloadsWifiOnly
                        )
                    },
                    onClick = { viewModel.setDownloadsWifiOnly(!settings.downloadsWifiOnly) }
                )
            }
        }

        // ---- Koleksi & Riwayat ----
        SettingsGroup(header = "Koleksi & Riwayat") {
            if (matches("hapus riwayat", "riwayat", "history")) {
                SettingsRow(
                    icon = Icons.Rounded.History,
                    title = "Hapus Riwayat Tontonan",
                    subtitle = "${watchHistory.size} judul di riwayat.",
                    onClick = { confirmClearHistory = true }
                )
                RowDivider()
            }
            if (matches("hapus koleksi", "koleksi", "watchlist")) {
                SettingsRow(
                    icon = Icons.Rounded.DeleteSweep,
                    title = "Hapus Koleksi",
                    subtitle = "${watchlistIds.size} judul tersimpan.",
                    onClick = { confirmClearWatchlist = true }
                )
            }
        }

        // ---- Tentang ----
        SettingsGroup(header = "Tentang") {
            SettingsRow(
                icon = Icons.Rounded.Info,
                title = "LayarKita",
                subtitle = "Aplikasi streaming dengan katalog contoh.",
                value = "Versi $versionName"
            )
        }
        Spacer(Modifier.height(8.dp))
    }

    if (confirmClearHistory) {
        AlertDialog(
            onDismissRequest = { confirmClearHistory = false },
            title = { Text("Hapus riwayat tontonan?") },
            text = { Text("${watchHistory.size} judul akan dihapus dari riwayat.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearHistory()
                    confirmClearHistory = false
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearHistory = false }) { Text("Batal") }
            }
        )
    }
    if (confirmClearWatchlist) {
        AlertDialog(
            onDismissRequest = { confirmClearWatchlist = false },
            title = { Text("Hapus koleksi?") },
            text = { Text("${watchlistIds.size} judul tersimpan akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.clearWatchlist()
                    confirmClearWatchlist = false
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClearWatchlist = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SettingsGroup(
    header: String,
    content: @Composable () -> Unit
) {
    Text(
        text = header.uppercase(Locale.ROOT),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(
            start = GROUP_INSET + 4.dp,
            end = GROUP_INSET,
            top = 26.dp,
            bottom = 8.dp
        )
    )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GROUP_INSET)
            .clip(GroupShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
    ) {
        content()
    }
}

@Composable
private fun RowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = TEXT_INSET),
        thickness = 0.5.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    value: String? = null,
    enabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null && enabled) Modifier.clickable(onClick = onClick) else Modifier)
            .alpha(if (enabled) 1f else 0.45f)
            .heightIn(min = 52.dp)
            .padding(horizontal = ROW_INSET, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.size(ICON_SIZE)
        )
        Spacer(Modifier.width(ICON_GAP))
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        if (trailing != null) {
            trailing()
        } else if (value != null || onClick != null) {
            if (value != null) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.width(4.dp))
            }
            if (onClick != null) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

/** Sakelar yang terbaca sebagai bagian dari opsi di atasnya: tanpa ikon/divider. */
@Composable
private fun SettingsSubRow(
    title: String,
    subtitle: String? = null,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(start = ROW_INSET, end = ROW_INSET, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        IosSwitch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ChoiceRow(
    title: String,
    selected: Boolean,
    swatch: Color? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = TEXT_INSET, end = ROW_INSET, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (swatch != null) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(swatch)
            )
            Spacer(Modifier.width(12.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.weight(1f)
        )
        if (selected) {
            Icon(
                imageVector = Icons.Rounded.Check,
                contentDescription = "Terpilih",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
