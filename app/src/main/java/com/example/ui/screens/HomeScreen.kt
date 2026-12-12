package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.data.model.PosterStyle
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.MediaBackdropArt
import com.example.ui.components.MediaPosterCard
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairFontFamily
import com.example.ui.viewmodel.LayarKitaViewModel
import java.util.Locale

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

    val featuredList = viewModel.featuredItems
    val activeHero = featuredList.getOrNull(featuredIndex) ?: viewModel.allItems.first()
    val isHeroInWatchlist = activeHero.id in watchlistIds

    val continueWatchingPairs = watchHistory.mapNotNull { entry ->
        viewModel.findById(entry.mediaId)?.let { media -> media to entry }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("home_screen_list"),
        contentPadding = PaddingValues(bottom = contentPadding.calculateBottomPadding() + 24.dp)
    ) {
        // 1. Featured Hero Banner with integrated brand header
        item(key = "hero_banner") {
            HeroBannerSection(
                item = activeHero,
                featuredCount = featuredList.size,
                activeIndex = featuredIndex,
                isInWatchlist = isHeroInWatchlist,
                onSelectIndex = viewModel::selectFeaturedIndex,
                onPlayClick = {
                    val savedEp = viewModel.historyFor(activeHero.id)?.episodeNumber ?: 1
                    onPlayMedia(activeHero.id, savedEp)
                },
                onDetailClick = { onMediaClick(activeHero.id) },
                onToggleWatchlist = { viewModel.toggleWatchlist(activeHero.id) },
                onSearchClick = onNavigateToSearch
            )
        }

        // 2. Lanjutkan Menonton
        if (continueWatchingPairs.isNotEmpty()) {
            item(key = "continue_watching_section") {
                Spacer(modifier = Modifier.height(20.dp))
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

        // 3. Sedang Tren (with rank numbers)
        item(key = "trending_section") {
            Spacer(modifier = Modifier.height(26.dp))
            SectionHeader(
                title = stringResource(R.string.section_trending),
                subtitle = "Paling banyak ditonton minggu ini"
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.testTag("trending_row")
            ) {
                itemsIndexed(
                    items = viewModel.trendingItems,
                    key = { _, item -> "trend_${item.id}" }
                ) { index, item ->
                    Box {
                        MediaPosterCard(
                            item = item,
                            onClick = { onMediaClick(item.id) },
                            width = 142.dp
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 8.dp, top = 34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary)
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "#${index + 1}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }

        // 4. Rows per Genre (Drama, Aksi, Komedi, Animasi, Romansa, Dokumenter)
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

        // 5. Rating Tertinggi
        item(key = "top_rated_section") {
            Spacer(modifier = Modifier.height(28.dp))
            SectionHeader(
                title = stringResource(R.string.section_top_rated),
                subtitle = "Pilihan terbaik dengan skor tertinggi"
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("top_rated_row")
            ) {
                items(
                    items = viewModel.topRatedItems,
                    key = { item -> "top_${item.id}" }
                ) { item ->
                    MediaPosterCard(
                        item = item,
                        onClick = { onMediaClick(item.id) },
                        width = 138.dp,
                        subtitleNote = "★ ${String.format(Locale.US, "%.1f", item.rating)} • ${item.year}"
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroBannerSection(
    item: MediaItem,
    featuredCount: Int,
    activeIndex: Int,
    isInWatchlist: Boolean,
    onSelectIndex: (Int) -> Unit,
    onPlayClick: () -> Unit,
    onDetailClick: () -> Unit,
    onToggleWatchlist: () -> Unit,
    onSearchClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(456.dp)
            .testTag("hero_banner")
    ) {
        MediaBackdropArt(
            item = item,
            modifier = Modifier.fillMaxSize()
        )

        // Top app brand header over backdrop
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    MaterialTheme.colorScheme.primary,
                                    MaterialTheme.colorScheme.secondary
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = (-0.4).sp
                )
            }

            IconButton(
                onClick = onSearchClick,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.32f))
                    .testTag("home_quick_search_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = stringResource(R.string.nav_cari),
                    tint = Color.White
                )
            }
        }

        // Bottom hero info & controls
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp)
        ) {
            // Featured badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.22f))
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_featured).uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = item.type.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = item.title,
                fontFamily = if (item.posterStyle == PosterStyle.EDITORIAL_SERIF) {
                    PlayfairFontFamily
                } else {
                    OutfitFontFamily
                },
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                lineHeight = 36.sp,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Metadata line
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = String.format(Locale.US, "%.1f", item.rating),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.tertiary
                )
                Text(
                    text = "• ${item.year} • ${item.durationLabel()} • ${item.genres.joinToString(" / ") { it.label }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = item.synopsis,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Primary CTA buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = onPlayClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("hero_play_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.action_play),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                OutlinedButton(
                    onClick = onDetailClick,
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("hero_detail_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outline
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.72f),
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Info,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = stringResource(R.string.action_detail))
                }

                FilledTonalIconButton(
                    onClick = onToggleWatchlist,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("hero_watchlist_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = IconButtonDefaults.filledTonalIconButtonColors(
                        containerColor = if (isInWatchlist) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        contentColor = if (isInWatchlist) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    )
                ) {
                    Icon(
                        imageVector = if (isInWatchlist) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                        contentDescription = if (isInWatchlist) {
                            stringResource(R.string.action_in_watchlist)
                        } else {
                            stringResource(R.string.action_add_watchlist)
                        }
                    )
                }
            }

            // Carousel selector dots for featured spotlight
            if (featuredCount > 1) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(featuredCount) { idx ->
                        val selected = idx == activeIndex
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 4.dp)
                                .height(6.dp)
                                .width(if (selected) 24.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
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
