package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.MusicCatalog
import com.example.data.model.AlbumInfo
import com.example.data.model.ArtistInfo
import com.example.data.model.SongWithStats
import com.example.ui.components.ArtworkView
import com.example.ui.components.GlassCard
import com.example.ui.components.LzLogoBadge
import com.example.ui.components.RainbowGradientText
import com.example.ui.theme.DiscordBlurple
import com.example.ui.theme.DiscordGreen
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.NeonGold
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.NeonMint
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.viewmodel.LzMusicUiState

@Composable
fun HomeScreen(
    state: LzMusicUiState,
    onPlaySongs: (List<SongWithStats>, Int) -> Unit,
    onToggleLike: (String) -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleFavoriteArtist: (String, Boolean) -> Unit,
    onToggleSavedAlbum: (String, Boolean) -> Unit,
    onQuickLibraryTab: (Int) -> Unit,
    onOpenSettings: () -> Unit,
    contentPadding: PaddingValues
) {
    val palette = LocalLzPalette.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Header with customizable Lz Music logo & rainbow gradient title
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LzLogoBadge(
                    style = state.preferences.logoStyle,
                    customUri = state.preferences.customLogoUri,
                    size = 44.dp
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    RainbowGradientText(
                        text = "Lz Music",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 26.sp)
                    )
                    Text(
                        text = "Hola, ${state.preferences.profileName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Live Discord badge pill
                if (state.discordSnapshot.isActive) {
                    Surface(
                        shape = CircleShape,
                        color = DiscordBlurple.copy(alpha = 0.25f),
                        modifier = Modifier
                            .clickable(onClick = onOpenSettings)
                            .padding(end = 4.dp)
                            .testTag("home_discord_pill")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(DiscordGreen)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Discord",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textPrimary
                            )
                        }
                    }
                }

                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("home_theme_toggle")
                ) {
                    Icon(
                        imageVector = if (state.preferences.darkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                        contentDescription = "Cambiar modo claro/oscuro",
                        tint = palette.textPrimary
                    )
                }
            }
        }

        // Banner to scan/import local phone music
        if (state.localDeviceSongs.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onQuickLibraryTab(0) }
                        .testTag("home_scan_device_banner"),
                    cornerRadius = 20.dp,
                    borderColor = NeonMint.copy(alpha = 0.55f)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Brush.linearGradient(listOf(NeonSky, NeonMint))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PhoneAndroid,
                                contentDescription = null,
                                tint = Color(0xFF0A1B1A),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Carga la música de tu celular",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary
                            )
                            Text(
                                "Toca para escanear o elegir tus archivos MP3",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Quick Access 2x2 Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile(
                        title = "Mis Me Gusta",
                        subtitle = "${state.likedSongs.size} canciones",
                        icon = Icons.Filled.Favorite,
                        accent = NeonPink,
                        modifier = Modifier.weight(1f).testTag("quick_liked_tile"),
                        onClick = { onQuickLibraryTab(2) }
                    )
                    QuickTile(
                        title = "Más Reproducidos",
                        subtitle = "Top ${state.topPlayed.size}",
                        icon = Icons.Filled.TrendingUp,
                        accent = NeonLavender,
                        modifier = Modifier.weight(1f).testTag("quick_top_tile"),
                        onClick = { onQuickLibraryTab(3) }
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    QuickTile(
                        title = "No Reproducidos",
                        subtitle = "${state.unplayedSongs.size} por descubrir",
                        icon = Icons.Filled.Explore,
                        accent = NeonSky,
                        modifier = Modifier.weight(1f).testTag("quick_unplayed_tile"),
                        onClick = { onQuickLibraryTab(4) }
                    )
                    QuickTile(
                        title = "Sin Internet",
                        subtitle = "${state.downloadedSongs.size} guardadas",
                        icon = Icons.Filled.CloudDone,
                        accent = NeonMint,
                        modifier = Modifier.weight(1f).testTag("quick_downloads_tile"),
                        onClick = { onQuickLibraryTab(5) }
                    )
                }
            }
        }

        // Seguir escuchando
        if (state.continueListening.isNotEmpty()) {
            item {
                SectionHeader(title = "Seguir escuchando", subtitle = "Tus sesiones recientes")
                Spacer(Modifier.height(10.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(state.continueListening, key = { _, s -> "cont_${s.song.id}" }) { idx, item ->
                        SquareSongCard(
                            item = item,
                            onClick = { onPlaySongs(state.continueListening, idx) }
                        )
                    }
                }
            }
        }

        // Recomendados para ti
        item {
            SectionHeader(title = "Recomendados para ti", subtitle = "Según tus géneros favoritos")
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                itemsIndexed(state.recommendedSongs, key = { _, s -> "rec_${s.song.id}" }) { idx, item ->
                    SquareSongCard(
                        item = item,
                        showGenreBadge = true,
                        onClick = { onPlaySongs(state.recommendedSongs, idx) }
                    )
                }
            }
        }

        // Nuevos lanzamientos hero banner
        item {
            SectionHeader(title = "Nuevos lanzamientos", subtitle = "Estrenos destacados")
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(MusicCatalog.newReleases, key = { it.id }) { release ->
                    val stats = state.allSongs.firstOrNull { it.song.id == release.song.id }
                        ?: SongWithStats(release.song)
                    GlassCard(
                        modifier = Modifier
                            .width(268.dp)
                            .clickable { onPlaySongs(listOf(stats) + state.allSongs, 0) },
                        cornerRadius = 22.dp,
                        borderColor = release.song.tintColor.copy(alpha = 0.5f)
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ArtworkView(
                                coverRes = release.song.coverRes,
                                tintColor = release.song.tintColor,
                                cornerRadius = 14.dp,
                                modifier = Modifier.size(68.dp),
                                showNeonBorder = true
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "ESTRENO",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = release.song.tintColor,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = release.song.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = palette.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = release.song.artist,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary,
                                    maxLines = 1
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(release.song.tintColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = "Reproducir estreno",
                                    tint = Color(0xFF0E0B1D),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Top 10 Más Reproducidos preview
        if (state.topPlayed.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Más Reproducidos",
                    subtitle = "Top ${state.topPlayed.size} personal",
                    actionLabel = "Ver todo",
                    onAction = { onQuickLibraryTab(2) }
                )
                Spacer(Modifier.height(10.dp))
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.topPlayed.take(5).forEachIndexed { idx, item ->
                        SongRowCard(
                            item = item,
                            rank = idx + 1,
                            isCurrent = state.currentSong?.song?.id == item.song.id,
                            onPlay = { onPlaySongs(state.topPlayed, idx) },
                            onToggleLike = { onToggleLike(item.song.id) }
                        )
                    }
                }
            }
        }

        // Artistas favoritos
        item {
            SectionHeader(title = "Artistas favoritos", subtitle = "Toca para destacar")
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(state.artists, key = { it.name }) { artist ->
                    ArtistChipCard(
                        artist = artist,
                        onClick = { onToggleFavoriteArtist(artist.name, artist.isFavorite) }
                    )
                }
            }
        }

        // Álbumes guardados
        item {
            SectionHeader(title = "Álbumes", subtitle = "Guarda tus colecciones")
            Spacer(Modifier.height(10.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.albums, key = { it.name }) { album ->
                    AlbumCard(
                        album = album,
                        onPlay = { onPlaySongs(album.songs, 0) },
                        onToggleSave = { onToggleSavedAlbum(album.name, album.isSaved) }
                    )
                }
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    val palette = LocalLzPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = palette.textPrimary
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary
                )
            }
        }
        if (actionLabel != null && onAction != null) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelLarge,
                color = NeonLavender,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun QuickTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalLzPalette.current
    GlassCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 18.dp,
        borderColor = accent.copy(alpha = 0.35f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(accent.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun SquareSongCard(
    item: SongWithStats,
    showGenreBadge: Boolean = false,
    onClick: () -> Unit
) {
    val palette = LocalLzPalette.current
    Column(
        modifier = Modifier
            .width(136.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(2.dp)
    ) {
        Box {
            ArtworkView(
                coverRes = item.song.coverRes,
                tintColor = item.song.tintColor,
                customUri = item.song.customCoverUri,
                cornerRadius = 18.dp,
                modifier = Modifier.size(132.dp),
                showNeonBorder = true
            )
            if (showGenreBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.6f))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        item.song.genre.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = item.song.genre.accent
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = item.song.title,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = item.song.artist,
            style = MaterialTheme.typography.bodySmall,
            color = palette.textSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SongRowCard(
    item: SongWithStats,
    isCurrent: Boolean = false,
    rank: Int? = null,
    onPlay: () -> Unit,
    onToggleLike: () -> Unit,
    trailingExtra: (@Composable () -> Unit)? = null
) {
    val palette = LocalLzPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlay),
        cornerRadius = 16.dp,
        borderColor = if (isCurrent) item.song.tintColor.copy(alpha = 0.75f) else palette.glassBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (rank != null) {
                Text(
                    text = "$rank",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = if (rank <= 3) NeonGold else palette.textSecondary,
                    modifier = Modifier.width(24.dp)
                )
            }
            ArtworkView(
                coverRes = item.song.coverRes,
                tintColor = item.song.tintColor,
                customUri = item.song.customCoverUri,
                cornerRadius = 12.dp,
                modifier = Modifier.size(48.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.song.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isCurrent) item.song.tintColor else palette.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(item.song.artist)
                        if (item.playCount > 0) append(" · ${item.playCount} reprod.")
                        if (item.isDownloaded) append(" · Offline")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            IconButton(onClick = onToggleLike) {
                Icon(
                    imageVector = if (item.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "Me gusta",
                    tint = if (item.isLiked) NeonPink else palette.textSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            trailingExtra?.invoke()
        }
    }
}

@Composable
private fun ArtistChipCard(artist: ArtistInfo, onClick: () -> Unit) {
    val palette = LocalLzPalette.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(84.dp)
            .clickable(onClick = onClick)
    ) {
        Box {
            ArtworkView(
                coverRes = artist.coverRes,
                tintColor = artist.accentColor,
                cornerRadius = 40.dp,
                modifier = Modifier.size(72.dp),
                showNeonBorder = artist.isFavorite
            )
            if (artist.isFavorite) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(NeonPink),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Favorite,
                        contentDescription = "Artista favorito",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            text = artist.name,
            style = MaterialTheme.typography.labelMedium,
            color = palette.textPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun AlbumCard(
    album: AlbumInfo,
    onPlay: () -> Unit,
    onToggleSave: () -> Unit
) {
    val palette = LocalLzPalette.current
    GlassCard(
        modifier = Modifier
            .width(156.dp)
            .clickable(onClick = onPlay),
        cornerRadius = 18.dp,
        borderColor = if (album.isSaved) album.tintColor.copy(alpha = 0.65f) else palette.glassBorder
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box {
                ArtworkView(
                    coverRes = album.coverRes,
                    tintColor = album.tintColor,
                    cornerRadius = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                )
                IconButton(
                    onClick = onToggleSave,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Icon(
                        imageVector = if (album.isSaved) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Guardar álbum",
                        tint = if (album.isSaved) NeonPink else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = album.name,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${album.artist} · ${album.songs.size} temas",
                style = MaterialTheme.typography.labelSmall,
                color = palette.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
