package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MediaItem
import com.example.data.model.PosterStyle
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlayfairFontFamily
import java.util.Locale

@Composable
fun MediaPosterCard(
    item: MediaItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = 136.dp,
    aspectRatio: Float = 0.68f,
    showRatingBadge: Boolean = true,
    progressFraction: Float? = null,
    subtitleNote: String? = null
) {
    val sizeModifier = if (width != null) modifier.width(width) else modifier.fillMaxWidth()
    Column(
        modifier = sizeModifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("poster_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(aspectRatio)
                .clip(RoundedCornerShape(16.dp))
                .border(
                    width = 1.dp,
                    color = Color(item.posterAccent).copy(alpha = 0.25f),
                    shape = RoundedCornerShape(16.dp)
                )
        ) {
            TwoTonePosterCanvas(
                item = item,
                modifier = Modifier.fillMaxSize()
            )

            // Top row: type badge + rating pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color.Black.copy(alpha = 0.45f))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = item.type.label.uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(item.posterAccent)
                    )
                }
                if (showRatingBadge) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color.Black.copy(alpha = 0.50f))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", item.rating),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                }
            }

            // Bottom typographic title lockup directly on poster
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.85f)
                            )
                        )
                    )
                    .padding(horizontal = 10.dp, vertical = 10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(20.dp)
                        .height(2.dp)
                        .background(Color(item.posterAccent), RoundedCornerShape(1.dp))
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    fontFamily = if (item.posterStyle == PosterStyle.EDITORIAL_SERIF) {
                        PlayfairFontFamily
                    } else {
                        OutfitFontFamily
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = subtitleNote ?: "${item.year} • ${item.genres.firstOrNull()?.label.orEmpty()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.76f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (progressFraction != null) {
                    Spacer(modifier = Modifier.height(7.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.White.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction.coerceIn(0.05f, 1f))
                                .height(3.5.dp)
                                .background(MaterialTheme.colorScheme.primary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ContinueWatchingCard(
    item: MediaItem,
    episodeNumber: Int,
    progressFraction: Float,
    onPlayClick: () -> Unit,
    onDetailClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .width(228.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onPlayClick)
            .testTag("continue_card_${item.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(126.dp)
        ) {
            TwoTonePosterCanvas(
                item = item,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.15f),
                                Color.Black.copy(alpha = 0.65f)
                            )
                        )
                    )
            )
            // Center play orb
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.92f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = "Putar ${item.title}",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }
            // Episode or type label top-left
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Text(
                    text = if (item.isSeries) "Ep. $episodeNumber" else item.durationLabel(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            // Progress bar along bottom edge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color.White.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progressFraction.coerceIn(0.05f, 1f))
                        .height(4.dp)
                        .background(MaterialTheme.colorScheme.primary)
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val percent = (progressFraction * 100).toInt().coerceIn(1, 99)
                val subtitleText = if (item.isSeries) {
                    val epTitle = item.episodes.getOrNull(episodeNumber - 1)?.title
                    epTitle ?: "Episode $episodeNumber • $percent%"
                } else {
                    "$percent% selesai • ${item.genres.firstOrNull()?.label.orEmpty()}"
                }
                Text(
                    text = subtitleText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Info",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onDetailClick)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
fun MediaBackdropArt(
    item: MediaItem,
    modifier: Modifier = Modifier
) {
    val surfaceBg = MaterialTheme.colorScheme.background
    Box(modifier = modifier) {
        TwoTonePosterCanvas(
            item = item,
            modifier = Modifier.fillMaxSize(),
            isBackdrop = true
        )
        // Atmospheric gradient vignette dissolving into night background
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to surfaceBg.copy(alpha = 0.35f),
                        0.38f to Color.Transparent,
                        0.72f to surfaceBg.copy(alpha = 0.78f),
                        1.0f to surfaceBg
                    )
                )
        )
    }
}

@Composable
fun TwoTonePosterCanvas(
    item: MediaItem,
    modifier: Modifier = Modifier,
    isBackdrop: Boolean = false
) {
    val startColor = Color(item.posterColorStart)
    val endColor = Color(item.posterColorEnd)
    val accentColor = Color(item.posterAccent)

    Box(
        modifier = modifier.background(
            Brush.linearGradient(
                colors = listOf(startColor, endColor)
            )
        )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawPosterMotif(
                style = item.posterStyle,
                accent = accentColor,
                secondary = startColor,
                isBackdrop = isBackdrop
            )
        }
        // Subtle giant monogram letter watermark for bespoke editorial poster identity
        val monogram = item.title.firstOrNull()?.uppercaseChar()?.toString().orEmpty()
        Text(
            text = monogram,
            fontFamily = if (item.posterStyle == PosterStyle.EDITORIAL_SERIF) {
                PlayfairFontFamily
            } else {
                OutfitFontFamily
            },
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (isBackdrop) 160.sp else 86.sp,
            color = accentColor.copy(alpha = if (isBackdrop) 0.11f else 0.14f),
            modifier = Modifier
                .align(if (isBackdrop) Alignment.CenterEnd else Alignment.Center)
                .padding(end = if (isBackdrop) 24.dp else 0.dp)
        )
    }
}

private fun DrawScope.drawPosterMotif(
    style: PosterStyle,
    accent: Color,
    secondary: Color,
    isBackdrop: Boolean
) {
    val w = size.width
    val h = size.height
    when (style) {
        PosterStyle.CINEMATIC_BOLD -> {
            val beam = Path().apply {
                moveTo(w * 0.55f, 0f)
                lineTo(w, 0f)
                lineTo(w * 0.45f, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = beam,
                brush = Brush.verticalGradient(
                    colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent)
                )
            )
            drawLine(
                color = accent.copy(alpha = 0.45f),
                start = Offset(w * 0.12f, h * 0.18f),
                end = Offset(w * 0.88f, h * 0.18f),
                strokeWidth = 2f
            )
        }

        PosterStyle.EDITORIAL_SERIF -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.34f), Color.Transparent),
                    center = Offset(w * 0.72f, h * 0.32f),
                    radius = w * 0.65f
                ),
                radius = w * 0.65f,
                center = Offset(w * 0.72f, h * 0.32f)
            )
            val inset = if (isBackdrop) 24f else 14f
            drawRect(
                color = accent.copy(alpha = 0.28f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2, h - inset * 2),
                style = Stroke(width = 1.5f)
            )
        }

        PosterStyle.NOIR_SPLIT -> {
            val slash = Path().apply {
                moveTo(0f, h * 0.62f)
                lineTo(w, h * 0.24f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(slash, color = Color.Black.copy(alpha = 0.32f))
            drawLine(
                color = accent.copy(alpha = 0.75f),
                start = Offset(0f, h * 0.62f),
                end = Offset(w, h * 0.24f),
                strokeWidth = 3f
            )
        }

        PosterStyle.GEOMETRIC_WAVE -> {
            for (i in 1..4) {
                val radius = w * (0.28f + i * 0.18f)
                drawCircle(
                    color = accent.copy(alpha = 0.24f - i * 0.04f),
                    radius = radius,
                    center = Offset(w * 0.85f, h * 0.28f),
                    style = Stroke(width = 2.2f)
                )
            }
            drawCircle(
                color = accent.copy(alpha = 0.6f),
                radius = if (isBackdrop) 12f else 7f,
                center = Offset(w * 0.85f, h * 0.28f)
            )
        }

        PosterStyle.ORBIT_GLOW -> {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.42f), secondary.copy(alpha = 0.1f), Color.Transparent),
                    center = Offset(w * 0.5f, h * 0.36f),
                    radius = w * 0.62f
                ),
                radius = w * 0.62f,
                center = Offset(w * 0.5f, h * 0.36f)
            )
            drawCircle(
                color = accent.copy(alpha = 0.35f),
                radius = w * 0.34f,
                center = Offset(w * 0.5f, h * 0.36f),
                style = Stroke(width = 2f)
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.7f),
                radius = if (isBackdrop) 9f else 5f,
                center = Offset(w * 0.5f + w * 0.24f, h * 0.36f - w * 0.24f)
            )
        }

        PosterStyle.MINIMAL_FRAME -> {
            drawCircle(
                color = accent.copy(alpha = 0.22f),
                radius = w * 0.42f,
                center = Offset(w * 0.2f, h * 0.25f)
            )
            drawRect(
                color = accent.copy(alpha = 0.45f),
                topLeft = Offset(w * 0.64f, h * 0.16f),
                size = Size(w * 0.22f, 5f)
            )
            drawRect(
                color = accent.copy(alpha = 0.25f),
                topLeft = Offset(w * 0.64f, h * 0.22f),
                size = Size(w * 0.14f, 5f)
            )
        }
    }
}
