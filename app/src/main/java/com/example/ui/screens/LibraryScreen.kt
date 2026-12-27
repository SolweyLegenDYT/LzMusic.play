package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.PlaylistUi
import com.example.data.model.SongWithStats
import com.example.ui.components.ArtworkView
import com.example.ui.components.CreateEditPlaylistDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.RainbowGradientText
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.NeonLavender
import com.example.ui.theme.NeonMint
import com.example.audio.DeviceMusicScanner
import com.example.ui.theme.NeonPink
import com.example.ui.theme.NeonSky
import com.example.viewmodel.LzMusicUiState

@Composable
fun LibraryScreen(
    state: LzMusicUiState,
    selectedTab: Int,
    onSelectTab: (Int) -> Unit,
    onPlaySongs: (List<SongWithStats>, Int) -> Unit,
    onToggleLike: (String) -> Unit,
    onCreatePlaylist: (String, String, String?) -> Unit,
    onUpdatePlaylist: (Long, String, String, String?) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onAddSongToPlaylist: (Long, String) -> Unit,
    onRemoveSongFromPlaylist: (Long, String) -> Unit,
    onClearHistory: () -> Unit,
    onScanDeviceMusic: (Boolean) -> Unit,
    onImportAudioFiles: (List<Uri>) -> Unit,
    contentPadding: PaddingValues
) {
    val palette = LocalLzPalette.current
    val tabs = listOf("Mi celular", "Playlists", "Me Gusta", "Top 10", "No oídos", "Descargas", "Historial")

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onScanDeviceMusic(false)
    }

    val audioFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) onImportAudioFiles(uris)
    }

    var openPlaylistId by remember { mutableStateOf<Long?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingPlaylist by remember { mutableStateOf<PlaylistUi?>(null) }

    val openedPlaylist = openPlaylistId?.let { id -> state.playlists.firstOrNull { it.id == id } }

    if (openedPlaylist != null) {
        BackHandler { openPlaylistId = null }
        PlaylistDetailView(
            playlist = openedPlaylist,
            allSongs = state.allSongs,
            currentSongId = state.currentSong?.song?.id,
            onBack = { openPlaylistId = null },
            onEdit = { editingPlaylist = openedPlaylist },
            onDelete = {
                onDeletePlaylist(openedPlaylist.id)
                openPlaylistId = null
            },
            onPlaySongs = onPlaySongs,
            onToggleLike = onToggleLike,
            onAddSong = { songId -> onAddSongToPlaylist(openedPlaylist.id, songId) },
            onRemoveSong = { songId -> onRemoveSongFromPlaylist(openedPlaylist.id, songId) },
            contentPadding = contentPadding
        )
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RainbowGradientText(
                        text = "Tu Biblioteca",
                        style = MaterialTheme.typography.displayMedium.copy(fontSize = 27.sp),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showCreateDialog = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = NeonLavender,
                            contentColor = Color(0xFF140D2A)
                        ),
                        shape = CircleShape,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        modifier = Modifier.testTag("create_playlist_btn")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Crear", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Tab pills
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(tabs) { idx, label ->
                        val selected = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) Brush.horizontalGradient(listOf(NeonPink, NeonLavender))
                                    else Brush.horizontalGradient(listOf(palette.glassSurface, palette.glassSurface))
                                )
                                .clickable { onSelectTab(idx) }
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .testTag("library_tab_$idx")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selected) Color(0xFF120C22) else palette.textPrimary
                            )
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            cornerRadius = 20.dp,
                            borderColor = NeonMint.copy(alpha = 0.45f)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = NeonMint,
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = if (state.localDeviceSongs.isNotEmpty()) {
                                            "${state.localDeviceSongs.size} canciones en tu celular"
                                        } else {
                                            "Música guardada en tu celular"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (state.isScanningDevice) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = NeonMint
                                        )
                                    }
                                }
                                Text(
                                    text = "Escanea automáticamente tus MP3, M4A, WAV o FLAC, o elige archivos manualmente.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textSecondary
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = {
                                            if (state.hasAudioPermission) {
                                                onScanDeviceMusic(false)
                                            } else {
                                                audioPermissionLauncher.launch(DeviceMusicScanner.requiredAudioPermission())
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonMint,
                                            contentColor = Color(0xFF042619)
                                        ),
                                        modifier = Modifier.weight(1f).testTag("scan_device_music_btn")
                                    ) {
                                        Icon(
                                            imageVector = if (state.hasAudioPermission) Icons.Filled.Refresh else Icons.Filled.PhoneAndroid,
                                            contentDescription = null,
                                            modifier = Modifier.size(17.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            if (state.hasAudioPermission) "Actualizar" else "Escanear",
                                            maxLines = 1
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { audioFilePickerLauncher.launch(arrayOf("audio/*")) },
                                        modifier = Modifier.weight(1f).testTag("import_audio_files_btn")
                                    ) {
                                        Icon(Icons.Filled.FolderOpen, contentDescription = null, modifier = Modifier.size(17.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Elegir audio", maxLines = 1)
                                    }
                                }
                            }
                        }
                    }
                    SongListSection(
                        songs = state.localDeviceSongs,
                        currentId = state.currentSong?.song?.id,
                        emptyTitle = "Aún no hay música cargada",
                        emptySubtitle = "Toca 'Escanear' para permitir acceso a tus audios o 'Elegir audio' para agregar archivos sueltos.",
                        onPlaySongs = onPlaySongs,
                        onToggleLike = onToggleLike
                    )
                }

                1 -> {
                    if (state.playlists.isEmpty()) {
                        item { EmptyLibraryCard("Aún no tienes playlists", "Crea una lista personalizada con portada y canciones favoritas.") }
                    } else {
                        itemsIndexed(state.playlists, key = { _, p -> "pl_${p.id}" }) { _, playlist ->
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .clickable { openPlaylistId = playlist.id }
                                    .testTag("playlist_card_${playlist.id}"),
                                cornerRadius = 18.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ArtworkView(
                                        coverRes = playlist.defaultCoverRes ?: R.drawable.img_cover_neon_pulse,
                                        customUri = playlist.coverUri,
                                        tintColor = NeonLavender,
                                        cornerRadius = 14.dp,
                                        modifier = Modifier.size(58.dp),
                                        showNeonBorder = true
                                    )
                                    Spacer(Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            playlist.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = palette.textPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            "${playlist.songs.size} canciones" +
                                                if (playlist.description.isNotBlank()) " · ${playlist.description}" else "",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    IconButton(onClick = { editingPlaylist = playlist }) {
                                        Icon(Icons.Filled.Edit, contentDescription = "Editar playlist", tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                                    }
                                    IconButton(onClick = { onDeletePlaylist(playlist.id) }) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Eliminar playlist", tint = NeonPink.copy(alpha = 0.85f), modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> SongListSection(
                    songs = state.likedSongs,
                    currentId = state.currentSong?.song?.id,
                    emptyTitle = "Mis Me Gusta vacío",
                    emptySubtitle = "Toca el corazón en cualquier canción para guardarla aquí.",
                    onPlaySongs = onPlaySongs,
                    onToggleLike = onToggleLike
                )

                3 -> SongListSection(
                    songs = state.topPlayed,
                    currentId = state.currentSong?.song?.id,
                    showRank = true,
                    emptyTitle = "Sin reproducciones aún",
                    emptySubtitle = "Escucha tus canciones para armar tu Top 10.",
                    onPlaySongs = onPlaySongs,
                    onToggleLike = onToggleLike
                )

                4 -> SongListSection(
                    songs = state.unplayedSongs,
                    currentId = state.currentSong?.song?.id,
                    emptyTitle = "¡Ya escuchaste todo!",
                    emptySubtitle = "No quedan canciones nuevas por descubrir.",
                    onPlaySongs = onPlaySongs,
                    onToggleLike = onToggleLike
                )

                5 -> SongListSection(
                    songs = state.downloadedSongs,
                    currentId = state.currentSong?.song?.id,
                    emptyTitle = "Sin descargas offline",
                    emptySubtitle = "Usa el botón descargar en el reproductor para oír sin internet.",
                    onPlaySongs = onPlaySongs,
                    onToggleLike = onToggleLike
                )

                6 -> {
                    if (state.history.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = onClearHistory) {
                                    Text("Limpiar historial", color = NeonPink)
                                }
                            }
                        }
                    }
                    SongListSection(
                        songs = state.history,
                        currentId = state.currentSong?.song?.id,
                        emptyTitle = "Historial vacío",
                        emptySubtitle = "Aquí aparecerá lo último que escuches.",
                        onPlaySongs = onPlaySongs,
                        onToggleLike = onToggleLike
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        CreateEditPlaylistDialog(
            onDismiss = { showCreateDialog = false },
            onSave = onCreatePlaylist
        )
    }
    editingPlaylist?.let { target ->
        CreateEditPlaylistDialog(
            existing = target,
            onDismiss = { editingPlaylist = null },
            onSave = { name, desc, cover -> onUpdatePlaylist(target.id, name, desc, cover) }
        )
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.SongListSection(
    songs: List<SongWithStats>,
    currentId: String?,
    showRank: Boolean = false,
    emptyTitle: String,
    emptySubtitle: String,
    onPlaySongs: (List<SongWithStats>, Int) -> Unit,
    onToggleLike: (String) -> Unit
) {
    if (songs.isEmpty()) {
        item { EmptyLibraryCard(emptyTitle, emptySubtitle) }
    } else {
        itemsIndexed(songs, key = { idx, s -> "lib_${s.song.id}_$idx" }) { idx, item ->
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SongRowCard(
                    item = item,
                    rank = if (showRank) idx + 1 else null,
                    isCurrent = currentId == item.song.id,
                    onPlay = { onPlaySongs(songs, idx) },
                    onToggleLike = { onToggleLike(item.song.id) }
                )
            }
        }
    }
}

@Composable
private fun PlaylistDetailView(
    playlist: PlaylistUi,
    allSongs: List<SongWithStats>,
    currentSongId: String?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onPlaySongs: (List<SongWithStats>, Int) -> Unit,
    onToggleLike: (String) -> Unit,
    onAddSong: (String) -> Unit,
    onRemoveSong: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val palette = LocalLzPalette.current
    val existingIds = remember(playlist.songs) { playlist.songs.map { it.song.id }.toSet() }
    val suggestions = remember(allSongs, existingIds) { allSongs.filter { it.song.id !in existingIds }.take(6) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 8.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_back), tint = palette.textPrimary)
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEdit) {
                    Icon(Icons.Filled.Edit, contentDescription = "Editar playlist", tint = palette.textPrimary)
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar playlist", tint = NeonPink)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArtworkView(
                    coverRes = playlist.defaultCoverRes ?: R.drawable.img_cover_neon_pulse,
                    customUri = playlist.coverUri,
                    tintColor = NeonLavender,
                    cornerRadius = 20.dp,
                    modifier = Modifier.size(96.dp),
                    showNeonBorder = true
                )
                Spacer(Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    RainbowGradientText(
                        text = playlist.name,
                        style = MaterialTheme.typography.headlineMedium,
                        maxLines = 2
                    )
                    if (playlist.description.isNotBlank()) {
                        Text(playlist.description, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                    }
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { if (playlist.songs.isNotEmpty()) onPlaySongs(playlist.songs, 0) },
                        enabled = playlist.songs.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = NeonMint, contentColor = Color(0xFF042619)),
                        shape = CircleShape
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reproducir")
                    }
                }
            }
        }

        if (playlist.songs.isEmpty()) {
            item { EmptyLibraryCard("Playlist vacía", "Agrega canciones desde las sugerencias abajo.") }
        } else {
            itemsIndexed(playlist.songs, key = { _, s -> "pd_${s.song.id}" }) { idx, item ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SongRowCard(
                        item = item,
                        isCurrent = currentSongId == item.song.id,
                        onPlay = { onPlaySongs(playlist.songs, idx) },
                        onToggleLike = { onToggleLike(item.song.id) },
                        trailingExtra = {
                            IconButton(onClick = { onRemoveSong(item.song.id) }) {
                                Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Quitar canción", tint = palette.textSecondary, modifier = Modifier.size(20.dp))
                            }
                        }
                    )
                }
            }
        }

        if (suggestions.isNotEmpty()) {
            item {
                Spacer(Modifier.height(6.dp))
                Text(
                    "Agregar canciones",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            itemsIndexed(suggestions, key = { _, s -> "add_${s.song.id}" }) { _, item ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onAddSong(item.song.id) },
                    cornerRadius = 14.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ArtworkView(
                            coverRes = item.song.coverRes,
                            tintColor = item.song.tintColor,
                            cornerRadius = 10.dp,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.song.title, color = palette.textPrimary, fontWeight = FontWeight.Medium)
                            Text(item.song.artist, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
                        }
                        Icon(Icons.Filled.Add, contentDescription = "Agregar", tint = NeonSky)
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryCard(title: String, subtitle: String) {
    val palette = LocalLzPalette.current
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        cornerRadius = 20.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.QueueMusic, contentDescription = null, tint = NeonLavender, modifier = Modifier.size(38.dp))
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = palette.textPrimary)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = palette.textSecondary)
        }
    }
}
