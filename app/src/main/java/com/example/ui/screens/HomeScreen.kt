package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.model.Genre
import com.example.data.model.MediaItem
import com.example.data.model.MediaType
import com.example.data.model.PosterStyle
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.MediaBackdropArt
import com.example.ui.components.MediaPosterCard
import com.example.ui.components.TwoTonePosterCanvas
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.viewmodel.LayarKitaViewModel
import java.util.Locale
import kotlin.math.abs

/**
 * Beranda pola aplikasi streaming: tab kategori atas yang bisa digeser,
 * bar pencarian membulat, hero pratinjau besar + judul + indikator titik,
 * chip kategori, tab peringkat, poster peringkat bernomor dengan label
 * episode dan angka popularitas, lalu Rilisan Baru.
 * Gaya/warna/identitas tetap LayarKita (palet netral + aksen tema).
 */
@Composable
fun HomeScreen(
    viewModel: LayarKitaViewModel,
    onMediaClick: (String) -> Unit,
    onPlayMedia: (mediaId: String, episodeNumber: Int) -> Unit,
    onNavigateToGenre: (Genre) -> Unit,
    onNavigateToSearch: () -> Unit,
    contentPadding: PaddingValues
) {
    val watchlistIds by viewModel.watchlistIds.collectAsStateWithLifecycle()
    val watchHistory by viewModel.watchHistory.collectAsStateWithLifecycle()
    val featuredIndex by viewModel.featuredIndex.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    var selectedTopTab by remember { mutableStateOf(0) }
    var selectedChip by remember { mutableStateOf(0) }
    var selectedRankTab by remember { mutableStateOf(0) }

    val featuredList = viewModel.featuredItems.ifEmpty { viewModel.allItems.take(5) }
    val activeHero = featuredList.getOrNull(featuredIndex) ?: viewModel.allItems.first()

    val continueWatchingPairs = watchHistory.mapNotNull { entry ->
        viewModel.findById(entry.mediaId)?.let { media -> media to entry }
    }

    fun applyTopTabAndChip(items: List<MediaItem>): List<MediaItem> {
        val byTab = when (selectedTopTab) {
            1 -> items.filter { Genre.DRAMA in it.genres }
            2 -> items.filter { it.type == MediaType.FILM }
            3 -> items.filter { Genre.ANIMASI in it.genres }
            4 -> items.filter { Genre.KOMEDI in it.genres }
            5 -> items.filter { Genre.DOKUMENTER in it.genres }
            else -> items
        }
        return when (selectedChip) {
            1 -> byTab.filter { it.type == MediaType.SERIAL }
            2 -> byTab.sortedByDescending { it.year }
            3 -> byTab.filter { it.isTrending }.ifEmpty { byTab }
            else -> byTab
        }
    }

    val rankBase = when (selectedRankTab) {
        1 -> viewModel.allItems.filter { Genre.DRAMA in it.genres }
        2 -> viewModel.allItems.filter { Genre.AKSI in it.genres }
        3 -> viewModel.allItems.filter { Genre.ANIMASI in it.genres }
        4 -> viewModel.allItems.filter { Genre.ROMANSA in it.genres }
        else -> viewModel.allItems
    }
    val rankedItems = applyTopTabAndChip(rankBase)
        .sortedByDescending { it.rating }
        .take(10)
        .ifEmpty { viewModel.trendingItems }
    val newReleases = applyTopTabAndChip(viewModel.allItems)
        .sortedByDescending { it.year }
        .take(12)
        .ifEmpty { viewModel.allItems.take(12) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp)
    ) {
        // 1. Tab kategori atas (geser) + bar pencarian
        item(key = "top_tabs_search") {
            Column(modifier = Modifier.statusBarsPadding()) {
                TopCategoryTabs(
                    selectedIndex = selectedTopTab,
                    onSelect = { selectedTopTab = it }
                )
                Spacer(modifier = Modifier.height(10.dp))
                SearchBarRow(
                    query = searchQuery,
                    placeholderTitle = activeHero.title,
                    onQueryChange = viewModel::updateSearchQuery,
                    onClear = { viewModel.updateSearchQuery("") }
                )
            }
        }

        // Hasil pencarian langsung di Beranda
        if (searchQuery.isNotBlank()) {
            item(key = "search_results_header") {
                Spacer(modifier = Modifier.height(18.dp))
                SectionHeader(
                    title = "Hasil Pencarian",
                    subtitle = "${searchResults.size} tayangan ditemukan"
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            if (searchResults.isEmpty()) {
                item(key = "search_empty") {
                    Text(
                        text = stringResource(R.string.search_empty_hint),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            } else {
                items(
                    items = searchResults.chunked(3),
                    key = { row -> "search_row_" + row.joinToString("_") { it.id } }
                ) { row ->
                    PosterGridRow(row = row, onMediaClick = onMediaClick)
                }
            }
        } else {
            // 2. Hero pratinjau besar + judul + indikator titik
            item(key = "hero_preview") {
                Spacer(modifier = Modifier.height(14.dp))
                HeroPreview(
                    item = activeHero,
                    featuredCount = featuredList.size,
                    activeIndex = featuredIndex,
                    isInWatchlist = activeHero.id in watchlistIds,
                    onSelectIndex = viewModel::selectFeaturedIndex,
                    onSwipe = { delta ->
                        val next = (featuredIndex + delta)
                            .coerceIn(0, featuredList.lastIndex)
                        viewModel.selectFeaturedIndex(next)
                    },
                    onPlayClick = {
                        val savedEp = viewModel.historyFor(activeHero.id)?.episodeNumber ?: 1
                        onPlayMedia(activeHero.id, savedEp)
                    },
                    onDetailClick = { onMediaClick(activeHero.id) },
                    onToggleWatchlist = { viewModel.toggleWatchlist(activeHero.id) }
                )
            }

            // 3. Chip kategori berwarna
            item(key = "category_chips") {
                Spacer(modifier = Modifier.height(18.dp))
                CategoryChips(
                    selectedIndex = selectedChip,
                    onSelect = { selectedChip = it }
                )
            }

            // 4. Lanjutkan Menonton
            if (continueWatchingPairs.isNotEmpty()) {
                item(key = "continue_watching_section") {
                    Spacer(modifier = Modifier.height(22.dp))
                    SectionHeader(
                        title = stringResource(R.string.section_continue_watching),
                        accentDot = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier.testTag("continue_watching_row")
                    ) {
                        items(
                            items = continueWatchingPairs,
                            key = { (media, _) -> "continue_${media.id}" }
                        ) { (media, entry) ->
                            ContinueWatchingCard(
                                item = media,
                                episodeNumber = entry.episodeNumber,
                                progressFraction = entry.progressFraction,
                                onPlayClick = { onPlayMedia(media.id, entry.episodeNumber) },
                                onDetailClick = { onMediaClick(media.id) }
                            )
                        }
                    }
                }
            }

            // 5. Tab peringkat + poster bernomor
            item(key = "ranking_section") {
                Spacer(modifier = Modifier.height(24.dp))
                RankTabs(
                    selectedIndex = selectedRankTab,
                    onSelect = { selectedRankTab = it }
                )
                Spacer(modifier = Modifier.height(14.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.testTag("ranking_row")
                ) {
                    itemsIndexed(
                        items = rankedItems,
                        key = { _, item -> "rank_${item.id}" }
                    ) { index, item ->
                        RankedPosterCard(
                            item = item,
                            rank = index + 1,
                            onClick = { onMediaClick(item.id) }
                        )
                    }
                }
            }

            // 6. Rilisan Baru (grid poster)
            item(key = "new_releases_header") {
                Spacer(modifier = Modifier.height(28.dp))
                SectionHeader(
                    title = "Rilisan Baru",
                    subtitle = "Tayangan terbaru di katalog kita",
                    accentDot = true
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            items(
                items = newReleases.chunked(3),
                key = { row -> "new_row_" + row.joinToString("_") { it.id } }
            ) { row ->
                PosterGridRow(row = row, onMediaClick = onMediaClick)
            }

            // 7. Baris per genre
            Genre.entries.forEach { genre ->
                val genreItems = viewModel.itemsByGenre(genre)
                if (genreItems.isNotEmpty()) {
                    item(key = "genre_${genre.name}") {
                        Spacer(modifier = Modifier.height(26.dp))
                        SectionHeader(
                            title = genre.label,
                            actionLabel = "Lihat Semua",
                            onActionClick = { onNavigateToGenre(genre) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.testTag("genre_row_${genre.name.lowercase()}")
                        ) {
                            items(
                                items = genreItems,
                                key = { item -> "${genre.name}_${item.id}" }
                            ) { item ->
                                MediaPosterCard(
                                    item = item,
                                    onClick = { onMediaClick(item.id) },
                                    width = 132.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopCategoryTabs(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf("Beranda", "Drama", "Film", "Anime", "Komedi", "Dokumenter")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(26.dp),
        modifier = Modifier.testTag("home_top_tabs")
    ) {
        itemsIndexed(tabs) { index, label ->
            val selected = index == selectedIndex
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(index) }
                    .padding(vertical = 2.dp)
                    .testTag("home_top_tab_$index")
            ) {
                Text(
                    text = label,
                    fontSize = 19.sp,
                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                    color = if (selected) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .width(26.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary
                            else Color.Transparent
                        )
                )
            }
        }
    }
}

@Composable
private fun SearchBarRow(
    query: String,
    placeholderTitle: String,
    onQueryChange: (String) -> Unit,
    onClear: () -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        singleLine = true,
        placeholder = {
            Text(
                text = placeholderTitle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = stringResource(R.string.nav_cari),
                tint = MaterialTheme.colorScheme.onSurface
            )
        },
        trailingIcon = if (query.isNotEmpty()) {
            {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_clear_search),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable(onClick = onClear)
                        .padding(4.dp)
                )
            }
        } else {
            null
        },
        shape = RoundedCornerShape(percent = 50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
            focusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
            unfocusedBorderColor = Color.Transparent,
            focusedTextColor = MaterialTheme.colorScheme.onSurface,
            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .testTag("home_search_bar")
    )
}

@Composable
private fun HeroPreview(
    item: MediaItem,
    featuredCount: Int,
    activeIndex: Int,
    isInWatchlist: Boolean,
    onSelectIndex: (Int) -> Unit,
    onSwipe: (Int) -> Unit,
    onPlayClick: () -> Unit,
    onDetailClick: () -> Unit,
    onToggleWatchlist: () -> Unit
) {
    var dragTotal by remember(item.id) { mutableStateOf(0f) }
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(18.dp))
                .pointerInput(item.id) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (abs(dragTotal) > 70f) {
                                onSwipe(if (dragTotal < 0) 1 else -1)
                            }
                            dragTotal = 0f
                        },
                        onDragCancel = { dragTotal = 0f }
                    ) { _, dragAmount -> dragTotal += dragAmount }
                }
                .clickable(onClick = onDetailClick)
                .testTag("hero_preview")
        ) {
            MediaBackdropArt(item = item, modifier = Modifier.fillMaxSize())
            // Lencana jenis di kiri atas, rating di kanan atas
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = item.type.label.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text(
                        text = String.format(Locale.US, "%.1f", item.rating),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            // Tombol putar tengah
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.94f))
                    .clickable(onClick = onPlayClick)
                    .testTag("hero_play_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.action_play),
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }
            // Aksi kecil kanan bawah: detail + koleksi
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeroRoundButton(
                    icon = Icons.Rounded.Info,
                    description = stringResource(R.string.action_detail),
                    onClick = onDetailClick,
                    testTag = "hero_detail_button"
                )
                HeroRoundButton(
                    icon = if (isInWatchlist) {
                        Icons.Rounded.Bookmark
                    } else {
                        Icons.Rounded.BookmarkBorder
                    },
                    description = if (isInWatchlist) {
                        stringResource(R.string.action_in_watchlist)
                    } else {
                        stringResource(R.string.action_add_watchlist)
                    },
                    onClick = onToggleWatchlist,
                    testTag = "hero_watchlist_button"
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Judul besar di bawah pratinjau + indikator titik carousel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    fontFamily = if (item.posterStyle == PosterStyle.EDITORIAL_SERIF) {
                        PlayfairFontFamily
                    } else {
                        OutfitFontFamily
                    },
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 27.sp,
                    lineHeight = 31.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${item.year} • ${item.durationLabel()} • " +
                        item.genres.joinToString(" / ") { it.label },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (featuredCount > 1) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    repeat(featuredCount) { idx ->
                        val selected = idx == activeIndex
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 3.dp)
                                .height(5.dp)
                                .width(if (selected) 18.dp else 5.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.onBackground
                                    else MaterialTheme.colorScheme.outline
                                )
                                .clickable { onSelectIndex(idx) }
                                .testTag("hero_indicator_$idx")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroRoundButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    onClick: () -> Unit,
    testTag: String
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.45f))
            .border(0.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = description,
            tint = Color.White,
            modifier = Modifier.size(19.dp)
        )
    }
}

@Composable
private fun CategoryChips(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val chips = listOf("SEMUA", "Serial", "Segera Tayang", "Sedang Tayang")
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val tertiary = MaterialTheme.colorScheme.tertiary
    val gradients = listOf(
        listOf(primary, secondary),
        listOf(secondary, primary),
        listOf(tertiary, primary),
        listOf(primary, tertiary)
    )
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.testTag("home_category_chips")
    ) {
        itemsIndexed(chips) { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            gradients[index].map {
                                it.copy(alpha = if (selected) 0.95f else 0.45f)
                            }
                        )
                    )
                    .border(
                        width = if (selected) 1.5.dp else 0.5.dp,
                        color = Color.White.copy(alpha = if (selected) 0.55f else 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { onSelect(index) }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("home_chip_$index"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
private fun RankTabs(selectedIndex: Int, onSelect: (Int) -> Unit) {
    val tabs = listOf("Global", "Drama", "Aksi", "Animasi", "Romansa")
    LazyRow(
        contentPadding = PaddingValues(horizontal = 20.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp),
        modifier = Modifier.testTag("home_rank_tabs")
    ) {
        itemsIndexed(tabs) { index, label ->
            val selected = index == selectedIndex
            Text(
                text = label,
                fontSize = 17.sp,
                fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                color = if (selected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelect(index) }
                    .padding(vertical = 2.dp)
                    .testTag("home_rank_tab_$index")
            )
        }
    }
}

@Composable
private fun RankedPosterCard(item: MediaItem, rank: Int, onClick: () -> Unit) {
    val rankColors = listOf(
        Color(0xFFF5C518),
        Color(0xFFB8C4CE),
        Color(0xFFE08A4C)
    )
    val rankColor = rankColors.getOrElse(rank - 1) {
        MaterialTheme.colorScheme.primary
    }
    Column(
        modifier = Modifier
            .width(128.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag("ranked_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(0.70f)
                .clip(RoundedCornerShape(14.dp))
        ) {
            TwoTonePosterCanvas(item = item, modifier = Modifier.fillMaxSize())
            // Lencana nomor peringkat di pojok kiri atas
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .clip(
                        RoundedCornerShape(
                            topStart = 14.dp,
                            bottomEnd = 12.dp
                        )
                    )
                    .background(rankColor)
                    .padding(horizontal = 9.dp, vertical = 3.dp)
            ) {
                Text(
                    text = rank.toString(),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    color = Color.Black.copy(alpha = 0.85f)
                )
            }
            // Label episode/durasi di bawah poster
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.78f))
                        )
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (item.isSeries) {
                        "${item.episodes.size} Episode"
                    } else {
                        item.durationLabel()
                    },
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.LocalFireDepartment,
                contentDescription = null,
                tint = Color(0xFFFF3B5C),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = popularityLabel(item),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFF3B5C)
            )
        }
    }
}

/** Angka popularitas dummy yang stabil dari data katalog kita sendiri. */
private fun popularityLabel(item: MediaItem): String {
    val base = (item.rating * 21000).toInt()
    val jitter = abs(item.id.hashCode()) % 90000
    return String.format(Locale.US, "%,d", base + jitter).replace(",", "")
}

@Composable
private fun PosterGridRow(row: List<MediaItem>, onMediaClick: (String) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        row.forEach { item ->
            Box(modifier = Modifier.weight(1f)) {
                MediaPosterCard(
                    item = item,
                    onClick = { onMediaClick(item.id) },
                    width = null
                )
            }
        }
        repeat(3 - row.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    accentDot: Boolean = false,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (accentDot) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onActionClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
