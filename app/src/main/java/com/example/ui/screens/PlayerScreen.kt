package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistAdd
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.LoopMode
import com.example.ui.components.ArtworkView
import com.example.ui.components.GlassCard
import com.example.ui.components.RainbowGradientText
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.viewmodel.LzMusicUiState
import com.example.viewmodel.formatSpeed
import com.example.viewmodel.formatTimeMs

@Composable
fun FullPlayerScreen(
    state: LzMusicUiState,
    onClose: () -> Unit,
    onTogglePlayPause: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onCycleLoop: () -> Unit,
    onToggleShuffle: () -> Unit,
    onVolumeChange: (Float) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleDownload: (String) -> Unit,
    onShare: () -> Unit,
    onAddToPlaylist: () -> Unit,
    onToggleLyrics: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit
) {
    BackHandler { onClose() }

    val current = state.currentSong ?: return
    val song = current.song
    val palette = LocalLzPalette.current

    var isDraggingSlider by remember { mutableStateOf(false) }
    var dragFraction by remember { mutableFloatStateOf(0f) }

    val liveFraction = if (song.durationMs > 0L) {
        (state.positionMs.toFloat() / song.durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val artworkScale by animateFloatAsState(
        targetValue = if (state.isPlaying) 1.0f else 0.91f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "art_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        song.tintColor.copy(alpha = if (palette.isDark) 0.42f else 0.25f),
                        if (palette.isDark) Color(0xFF0B0916) else Color(0xFFF7F5FD),
                        song.secondaryTintColor.copy(alpha = if (palette.isDark) 0.30f else 0.20f)
                    )
                )
            )
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("player_close_button")) {
                    Icon(
                        Icons.Filled.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (state.showLyricsInPlayer) "KARAOKE NEON" else "REPRODUCIENDO",
                        style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.5.sp),
                        color = palette.textSecondary
                    )
                    Text(
                        text = song.album,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onToggleLyrics,
                    modifier = Modifier.testTag("player_lyrics_toggle")
                ) {
                    Icon(
                        Icons.Filled.Lyrics,
                        contentDescription = stringResource(R.string.cd_lyrics),
                        tint = if (state.showLyricsInPlayer) NeonMint else palette.textPrimary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Main center area: Album Art OR Synced Karaoke Lyrics
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                AnimatedContent(
                    targetState = state.showLyricsInPlayer,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "player_center_switch"
                ) { showLyrics ->
                    if (showLyrics) {
                        KaraokeLyricsView(
                            state = state,
                            onSeekTo = onSeekTo
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(292.dp)
                                .scale(artworkScale),
                            contentAlignment = Alignment.Center
                        ) {
                            // Soft ambient aura glow
                            Box(
                                modifier = Modifier
                                    .size(286.dp)
                                    .clip(RoundedCornerShape(34.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                song.tintColor.copy(alpha = 0.45f),
                                                song.secondaryTintColor.copy(alpha = 0.45f)
                                            )
                                        )
                                    )
                            )
                            ArtworkView(
                                coverRes = song.coverRes,
                                tintColor = song.tintColor,
                                customUri = song.customCoverUri,
                                cornerRadius = 30.dp,
                                modifier = Modifier.size(278.dp),
                                showNeonBorder = true
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Track info + action row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    RainbowGradientText(
                        text = song.title,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp)
                    )
                    Text(
                        text = "${song.artist} · ${song.genre.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = { onToggleLike(song.id) },
                    modifier = Modifier.testTag("player_like_button")
                ) {
                    Icon(
                        imageVector = if (current.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_like),
                        tint = if (current.isLiked) NeonPink else palette.textPrimary
                    )
                }
            }

            // Progress Slider (draggable)
            val displayedFraction = if (isDraggingSlider) dragFraction else liveFraction
            val displayedMs = (displayedFraction * song.durationMs).toLong()
            Slider(
                value = displayedFraction,
                onValueChange = {
                    isDraggingSlider = true
                    dragFraction = it
                },
                onValueChangeFinished = {
                    isDraggingSlider = false
                    onSeekTo((dragFraction * song.durationMs).toLong())
                },
                colors = SliderDefaults.colors(
                    thumbColor = NeonPink,
                    activeTrackColor = NeonLavender,
                    inactiveTrackColor = palette.subtleChip
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("player_seek_slider")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(formatTimeMs(displayedMs), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
                Text(formatTimeMs(song.durationMs), style = MaterialTheme.typography.labelSmall, color = palette.textSecondary)
            }

            Spacer(Modifier.height(6.dp))

            // Primary Playback Controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onToggleShuffle,
                    modifier = Modifier.testTag("player_shuffle_button")
                ) {
                    Icon(
                        Icons.Filled.Shuffle,
                        contentDescription = stringResource(R.string.cd_shuffle),
                        tint = if (state.preferences.shuffleEnabled) NeonMint else palette.textSecondary
                    )
                }
                IconButton(
                    onClick = onPrevious,
                    modifier = Modifier.testTag("player_prev_button")
                ) {
                    Icon(
                        Icons.Filled.SkipPrevious,
                        contentDescription = stringResource(R.string.cd_previous),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(listOf(NeonPink, NeonLavender, NeonSky, NeonMint))
                        )
                        .clickable(onClick = onTogglePlayPause)
                        .testTag("player_play_pause_button"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                        contentDescription = stringResource(if (state.isPlaying) R.string.cd_pause else R.string.cd_play),
                        tint = Color(0xFF0D0A1B),
                        modifier = Modifier.size(38.dp)
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier.testTag("player_next_button")
                ) {
                    Icon(
                        Icons.Filled.SkipNext,
                        contentDescription = stringResource(R.string.cd_next),
                        tint = palette.textPrimary,
                        modifier = Modifier.size(34.dp)
                    )
                }
                IconButton(
                    onClick = onCycleLoop,
                    modifier = Modifier.testTag("player_loop_button")
                ) {
                    Icon(
                        imageVector = if (state.preferences.loopMode == LoopMode.ONE) {
                            Icons.Filled.RepeatOne
                        } else {
                            Icons.Filled.Repeat
                        },
                        contentDescription = stringResource(R.string.cd_loop),
                        tint = when (state.preferences.loopMode) {
                            LoopMode.OFF -> palette.textSecondary
                            LoopMode.ALL -> NeonSky
                            LoopMode.ONE -> NeonGold
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Volume & Speed Bar
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp
            ) {
                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.VolumeUp,
                            contentDescription = stringResource(R.string.cd_volume),
                            tint = palette.textSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Slider(
                            value = state.preferences.volume,
                            onValueChange = onVolumeChange,
                            colors = SliderDefaults.colors(
                                thumbColor = NeonSky,
                                activeTrackColor = NeonMint,
                                inactiveTrackColor = palette.subtleChip
                            ),
                            modifier = Modifier.weight(1f).height(32.dp)
                        )
                        Text(
                            "${(state.preferences.volume * 100).toInt()}%",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.textSecondary,
                            modifier = Modifier.width(34.dp),
                            textAlign = TextAlign.End
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                    ) {
                        listOf(0.5f, 1.0f, 1.5f, 2.0f).forEach { speed ->
                            val selected = state.preferences.playbackSpeed == speed
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (selected) NeonLavender else palette.subtleChip)
                                    .border(
                                        1.dp,
                                        if (selected) Color.White.copy(alpha = 0.5f) else Color.Transparent,
                                        CircleShape
                                    )
                                    .clickable { onSpeedChange(speed) }
                                    .padding(horizontal = 14.dp, vertical = 6.dp)
                                    .testTag("speed_${speed}x")
                            ) {
                                Text(
                                    formatSpeed(speed),
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (selected) Color(0xFF140D2A) else palette.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            // Secondary tool actions: Playlist, Download, EQ, Sleep Timer, Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(onClick = onAddToPlaylist, modifier = Modifier.testTag("player_add_playlist_btn")) {
                    Icon(Icons.Filled.PlaylistAdd, contentDescription = stringResource(R.string.cd_add_playlist), tint = palette.textPrimary)
                }
                IconButton(onClick = { onToggleDownload(song.id) }, modifier = Modifier.testTag("player_download_btn")) {
                    when {
                        song.id in state.downloadingSongIds -> CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = NeonMint)
                        current.isDownloaded -> Icon(Icons.Filled.CloudDone, contentDescription = "Descargada", tint = NeonMint)
                        else -> Icon(Icons.Filled.CloudDownload, contentDescription = stringResource(R.string.cd_download), tint = palette.textPrimary)
                    }
                }
                IconButton(onClick = onOpenEqualizer, modifier = Modifier.testTag("player_eq_btn")) {
                    Icon(Icons.Filled.GraphicEq, contentDescription = stringResource(R.string.cd_equalizer), tint = NeonSky)
                }
                IconButton(onClick = onOpenSleepTimer, modifier = Modifier.testTag("player_sleep_btn")) {
                    Icon(
                        Icons.Filled.NightlightRound,
                        contentDescription = stringResource(R.string.cd_sleep_timer),
                        tint = if (state.sleepTimerRemainingSec > 0) NeonGold else palette.textPrimary
                    )
                }
                IconButton(onClick = onShare, modifier = Modifier.testTag("player_share_btn")) {
                    Icon(Icons.Filled.Share, contentDescription = stringResource(R.string.cd_share), tint = palette.textPrimary)
                }
            }
        }
    }
}

@Composable
private fun KaraokeLyricsView(
    state: LzMusicUiState,
    onSeekTo: (Long) -> Unit
) {
    val lyrics = state.currentSong?.song?.lyrics ?: emptyList()
    val activeIndex = state.currentLyricIndex
    val listState = rememberLazyListState()
    val palette = LocalLzPalette.current

    LaunchedEffect(activeIndex) {
        if (lyrics.isNotEmpty()) {
            listState.animateScrollToItem((activeIndex - 1).coerceAtLeast(0))
        }
    }

    GlassCard(
        modifier = Modifier.fillMaxSize(),
        cornerRadius = 26.dp,
        borderColor = NeonLavender.copy(alpha = 0.4f)
    ) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            itemsIndexed(lyrics) { idx, line ->
                val isActive = idx == activeIndex
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSeekTo(line.timestampMs) }
                        .padding(vertical = 4.dp, horizontal = 4.dp)
                ) {
                    if (isActive) {
                        RainbowGradientText(
                            text = line.text,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontSize = 23.sp,
                                fontWeight = FontWeight.Bold,
                                lineHeight = 30.sp
                            ),
                            maxLines = 3
                        )
                    } else {
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = 18.sp,
                                lineHeight = 25.sp
                            ),
                            color = palette.textSecondary.copy(alpha = if (idx < activeIndex) 0.45f else 0.72f)
                        )
                    }
                }
            }
        }
    }
}
