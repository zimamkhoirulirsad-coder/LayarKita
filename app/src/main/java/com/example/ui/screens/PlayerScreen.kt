package com.example.ui.screens

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ClosedCaption
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem as Media3Item
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.model.SubtitleLanguage
import com.example.ui.viewmodel.LayarKitaViewModel
import kotlinx.coroutines.delay
import java.util.Locale

private val PlaybackSpeedOptions = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(
    mediaId: String,
    initialEpisodeNumber: Int,
    viewModel: LayarKitaViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val item = viewModel.findById(mediaId)
    val preferredSubtitle by viewModel.preferredSubtitle.collectAsStateWithLifecycle()
    val appSettings by viewModel.appSettings.collectAsStateWithLifecycle()

    if (item == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center
        ) {
            Button(onClick = onBack) {
                Text(stringResource(R.string.action_back))
            }
        }
        return
    }

    var currentEpisodeNumber by remember(mediaId) {
        mutableIntStateOf(
            if (item.isSeries) initialEpisodeNumber.coerceIn(1, item.episodes.size) else 1
        )
    }

    val activeEpisode = remember(item, currentEpisodeNumber) {
        if (item.isSeries) item.episodes.getOrNull(currentEpisodeNumber - 1) else null
    }
    val hasNextEpisode = item.isSeries && currentEpisodeNumber < item.episodes.size
    val activeVideoUrl = activeEpisode?.videoUrl ?: item.videoUrl
    val activeSubtitles = activeEpisode?.subtitleCues ?: item.subtitleCues

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var hasPlaybackError by remember { mutableStateOf(false) }
    var currentPositionMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(0L) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubPositionMs by remember { mutableLongStateOf(0L) }
    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var controlsVisible by remember { mutableStateOf(true) }
    var showSpeedPanel by remember { mutableStateOf(false) }
    var showSubtitlePanel by remember { mutableStateOf(false) }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context).build().apply {
            playWhenReady = true
        }
    }

    // Batas kualitas dari Pengaturan; Hemat Data membatasi 480p di jaringan metered.
    LaunchedEffect(appSettings.videoQuality, appSettings.dataSaver) {
        val connectivity = context.getSystemService(android.content.Context.CONNECTIVITY_SERVICE)
            as? android.net.ConnectivityManager
        val metered = connectivity?.isActiveNetworkMetered == true
        val cap = if (appSettings.dataSaver && metered) {
            minOf(appSettings.videoQuality.maxHeight, 480)
        } else {
            appSettings.videoQuality.maxHeight
        }
        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
            .buildUpon()
            .setMaxVideoSize(Int.MAX_VALUE, cap)
            .build()
    }

    // Load video stream whenever mediaId or episode changes
    LaunchedEffect(mediaId, currentEpisodeNumber, activeVideoUrl) {
        hasPlaybackError = false
        isBuffering = true
        val savedEntry = viewModel.historyFor(mediaId)
        val resumePos = if (appSettings.resumePlayback && savedEntry != null && savedEntry.episodeNumber == currentEpisodeNumber) {
            if (savedEntry.durationMs > 0L && savedEntry.positionMs < savedEntry.durationMs - 8_000L) {
                savedEntry.positionMs
            } else 0L
        } else 0L

        exoPlayer.setMediaItem(Media3Item.fromUri(activeVideoUrl))
        exoPlayer.prepare()
        if (resumePos > 0L) {
            exoPlayer.seekTo(resumePos)
        }
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.playWhenReady = true
    }

    // Observe ExoPlayer playback state & errors
    val autoplayNext by androidx.compose.runtime.rememberUpdatedState(
        appSettings.autoplayNextEpisode && hasNextEpisode
    )
    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                }
                if (playbackState == Player.STATE_ENDED) {
                    if (autoplayNext) {
                        currentEpisodeNumber += 1
                    } else {
                        controlsVisible = true
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                hasPlaybackError = true
                isBuffering = false
            }
        }
        exoPlayer.addListener(listener)

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                exoPlayer.pause()
                viewModel.recordWatchProgress(
                    mediaId = item.id,
                    episodeNumber = currentEpisodeNumber,
                    positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                    durationMs = exoPlayer.duration.coerceAtLeast(1L)
                )
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            val finalPos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val finalDur = exoPlayer.duration.coerceAtLeast(1L)
            viewModel.recordWatchProgress(
                mediaId = item.id,
                episodeNumber = currentEpisodeNumber,
                positionMs = finalPos,
                durationMs = finalDur
            )
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    // Poll playback position for seek slider, timed subtitles, and periodic DataStore persistence
    LaunchedEffect(exoPlayer, currentEpisodeNumber) {
        var tick = 0
        while (true) {
            if (!isScrubbing) {
                currentPositionMs = exoPlayer.currentPosition.coerceAtLeast(0L)
            }
            val dur = exoPlayer.duration
            if (dur > 0L) {
                durationMs = dur
            }
            tick++
            if (tick % 10 == 0 && durationMs > 0L) {
                viewModel.recordWatchProgress(
                    mediaId = item.id,
                    episodeNumber = currentEpisodeNumber,
                    positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                    durationMs = durationMs
                )
            }
            delay(400L)
        }
    }

    // Auto-hide overlay controls after inactivity during playback
    LaunchedEffect(controlsVisible, isPlaying, showSpeedPanel, showSubtitlePanel) {
        if (controlsVisible && isPlaying && !showSpeedPanel && !showSubtitlePanel) {
            delay(4_500L)
            controlsVisible = false
        }
    }

    // Resolve active subtitle text synced to current playback position
    val activeSubtitleText = remember(currentPositionMs, preferredSubtitle, activeSubtitles) {
        if (preferredSubtitle == SubtitleLanguage.OFF) {
            null
        } else {
            val cue = activeSubtitles.firstOrNull {
                currentPositionMs in it.startMs..it.endMs
            } ?: activeSubtitles.lastOrNull()?.takeIf { currentPositionMs > 1_000L && (currentPositionMs / 9_000L) % 2L == 0L }
            when (preferredSubtitle) {
                SubtitleLanguage.INDONESIA -> cue?.textId
                SubtitleLanguage.ENGLISH -> cue?.textEn
                SubtitleLanguage.OFF -> null
            }
        }
    }

    val displayedPositionMs = if (isScrubbing) scrubPositionMs else currentPositionMs
    val safeDurationMs = durationMs.coerceAtLeast(1L)

    fun switchToEpisode(nextEp: Int) {
        if (item.isSeries && nextEp in 1..item.episodes.size) {
            viewModel.recordWatchProgress(
                mediaId = item.id,
                episodeNumber = currentEpisodeNumber,
                positionMs = exoPlayer.currentPosition.coerceAtLeast(0L),
                durationMs = exoPlayer.duration.coerceAtLeast(1L)
            )
            currentEpisodeNumber = nextEp
            showSpeedPanel = false
            showSubtitlePanel = false
            controlsVisible = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("player_screen")
    ) {
        // Video Stage (16:9 cinema container with ExoPlayer + custom controls + subtitle overlay)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 10f)
                .background(Color.Black)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    controlsVisible = !controlsVisible
                    if (!controlsVisible) {
                        showSpeedPanel = false
                        showSubtitlePanel = false
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                    }
                },
                update = { view ->
                    if (view.player != exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Timed Subtitle Overlay
            if (!activeSubtitleText.isNullOrBlank() && !hasPlaybackError) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(
                            start = 18.dp,
                            end = 18.dp,
                            bottom = if (controlsVisible) 86.dp else 16.dp
                        )
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color.Black.copy(alpha = 0.74f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                        .testTag("player_subtitle_overlay")
                ) {
                    Text(
                        text = activeSubtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontSize = MaterialTheme.typography.bodyMedium.fontSize *
                            appSettings.subtitleTextScale,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Buffering indicator
            if (isBuffering && !hasPlaybackError) {
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(38.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stringResource(R.string.player_buffering),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White
                    )
                }
            }

            // Playback error view
            if (hasPlaybackError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.82f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = stringResource(R.string.player_error),
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                hasPlaybackError = false
                                isBuffering = true
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            modifier = Modifier.testTag("player_retry_button")
                        ) {
                            Text(stringResource(R.string.player_retry))
                        }
                    }
                }
            }

            // Interactive Overlay Controls
            androidx.compose.animation.AnimatedVisibility(
                visible = controlsVisible && !hasPlaybackError,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Black.copy(alpha = 0.72f),
                                0.35f to Color.Black.copy(alpha = 0.28f),
                                0.65f to Color.Black.copy(alpha = 0.35f),
                                1.0f to Color.Black.copy(alpha = 0.85f)
                            )
                        )
                ) {
                    // Top bar: Back + Title + Speed & Subtitle quick pills
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("player_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.action_back),
                                tint = Color.White
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (activeEpisode != null) {
                                Text(
                                    text = "Ep. ${activeEpisode.number}: ${activeEpisode.title}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        // Speed quick toggle
                        TextButton(
                            onClick = {
                                showSpeedPanel = !showSpeedPanel
                                showSubtitlePanel = false
                            },
                            modifier = Modifier.testTag("player_speed_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Speed,
                                contentDescription = stringResource(R.string.player_speed),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = formatSpeedLabel(playbackSpeed),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                        // Subtitle quick toggle
                        IconButton(
                            onClick = {
                                showSubtitlePanel = !showSubtitlePanel
                                showSpeedPanel = false
                            },
                            modifier = Modifier.testTag("player_subtitle_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ClosedCaption,
                                contentDescription = stringResource(R.string.player_subtitle),
                                tint = if (preferredSubtitle != SubtitleLanguage.OFF) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    Color.White.copy(alpha = 0.7f)
                                }
                            )
                        }
                    }

                    // Center transport controls: -10s | Play/Pause | +10s
                    Row(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalArrangement = Arrangement.spacedBy(26.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                currentPositionMs = target
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .testTag("player_rewind_10_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Replay10,
                                contentDescription = stringResource(R.string.player_rewind_10),
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            },
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary)
                                .testTag("player_play_pause_button")
                        ) {
                            Icon(
                                imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.player_play_pause),
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                val maxDur = exoPlayer.duration.coerceAtLeast(0L)
                                val target = (exoPlayer.currentPosition + 10_000L).let {
                                    if (maxDur > 0L) it.coerceAtMost(maxDur) else it
                                }
                                exoPlayer.seekTo(target)
                                currentPositionMs = target
                            },
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .testTag("player_forward_10_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forward10,
                                contentDescription = stringResource(R.string.player_forward_10),
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }

                    // Bottom bar: Timecodes + Seek Slider + Next Episode button
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${formatTime(displayedPositionMs)} / ${formatTime(durationMs)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                            if (hasNextEpisode) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary,
                                            RoundedCornerShape(10.dp)
                                        )
                                        .clickable { switchToEpisode(currentEpisodeNumber + 1) }
                                        .padding(horizontal = 10.dp, vertical = 5.dp)
                                        .testTag("player_next_episode_button"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.action_next_episode),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.SkipNext,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Slider(
                            value = (displayedPositionMs.toFloat() / safeDurationMs.toFloat()).coerceIn(0f, 1f),
                            onValueChange = { fraction ->
                                isScrubbing = true
                                scrubPositionMs = (fraction * safeDurationMs).toLong()
                            },
                            onValueChangeFinished = {
                                exoPlayer.seekTo(scrubPositionMs)
                                currentPositionMs = scrubPositionMs
                                isScrubbing = false
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = Color.White.copy(alpha = 0.30f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .testTag("player_seek_slider")
                        )
                    }

                    // Inline Speed Selector Overlay if toggled
                    if (showSpeedPanel) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 48.dp, end = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            PlaybackSpeedOptions.forEach { speed ->
                                val selected = speed == playbackSpeed
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .clickable {
                                            playbackSpeed = speed
                                            exoPlayer.setPlaybackSpeed(speed)
                                            showSpeedPanel = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("speed_option_${speed}")
                                ) {
                                    Text(
                                        text = formatSpeedLabel(speed),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    // Inline Subtitle Selector Overlay if toggled
                    if (showSubtitlePanel) {
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 48.dp, end = 12.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.96f))
                                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(14.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SubtitleLanguage.entries.forEach { lang ->
                                val selected = lang == preferredSubtitle
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.surfaceContainer
                                        )
                                        .clickable {
                                            viewModel.setSubtitleLanguage(lang)
                                            showSubtitlePanel = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                        .testTag("subtitle_option_${lang.name.lowercase()}")
                                ) {
                                    Text(
                                        text = lang.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) MaterialTheme.colorScheme.onPrimary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cinema Companion Panel below the video stage
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "now_playing_info") {
                Column {
                    Text(
                        text = stringResource(R.string.player_now_playing).uppercase(Locale.getDefault()),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (activeEpisode != null) {
                            "${item.title} — Ep. ${activeEpisode.number}: ${activeEpisode.title}"
                        } else {
                            item.title
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = activeEpisode?.synopsis ?: item.synopsis,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Quick controls bar for Speed (0.75x - 2x) and Subtitles (Indonesia / English / Mati)
            item(key = "quick_playback_settings") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(R.string.player_speed),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PlaybackSpeedOptions.forEach { speed ->
                            val selected = speed == playbackSpeed
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    playbackSpeed = speed
                                    exoPlayer.setPlaybackSpeed(speed)
                                },
                                label = {
                                    Text(
                                        text = formatSpeedLabel(speed),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.player_subtitle),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SubtitleLanguage.entries.forEach { lang ->
                            val selected = lang == preferredSubtitle
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setSubtitleLanguage(lang) },
                                label = {
                                    Text(
                                        text = lang.label,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }

                    if (hasNextEpisode) {
                        Button(
                            onClick = { switchToEpisode(currentEpisodeNumber + 1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("player_panel_next_episode_button"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = null
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            val nextEp = item.episodes[currentEpisodeNumber]
                            Text(
                                text = "${stringResource(R.string.action_next_episode)}: Ep. ${nextEp.number} — ${nextEp.title}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Series Episode Switcher inside Player Screen
            if (item.isSeries) {
                item(key = "player_episodes_header") {
                    Text(
                        text = stringResource(R.string.section_episodes),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                items(items = item.episodes, key = { "pl_ep_${it.number}" }) { ep ->
                    val isCurrent = ep.number == currentEpisodeNumber
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                else MaterialTheme.colorScheme.surfaceContainerLow
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCurrent) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { switchToEpisode(ep.number) }
                            .padding(12.dp)
                            .testTag("player_episode_item_${ep.number}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = String.format(Locale.US, "%02d", ep.number),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isCurrent) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ep.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${ep.durationMinutes} mnt • ${ep.synopsis}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (isCurrent) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Diputar",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatTime(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

private fun formatSpeedLabel(speed: Float): String {
    return when (speed) {
        0.75f -> "0,75x"
        1.0f -> "1x"
        1.25f -> "1,25x"
        1.5f -> "1,5x"
        2.0f -> "2x"
        else -> String.format(Locale.forLanguageTag("id-ID"), "%.2fx", speed)
    }
}
