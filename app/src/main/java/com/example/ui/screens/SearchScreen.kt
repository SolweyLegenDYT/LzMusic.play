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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Genre
import com.example.data.model.SongWithStats
import com.example.ui.components.GlassCard
import com.example.ui.components.RainbowGradientText
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.NeonLavender
import com.example.viewmodel.LzMusicUiState

@Composable
fun SearchScreen(
    state: LzMusicUiState,
    onQueryChange: (String) -> Unit,
    onSelectGenre: (Genre?) -> Unit,
    onPlaySongs: (List<SongWithStats>, Int) -> Unit,
    onToggleLike: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val palette = LocalLzPalette.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = contentPadding.calculateTopPadding() + 12.dp,
            bottom = contentPadding.calculateBottomPadding() + 24.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                RainbowGradientText(
                    text = "Buscar",
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 28.sp)
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            "Canción, artista, álbum o playlist",
                            color = palette.textSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null, tint = NeonLavender)
                    },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(Icons.Filled.Close, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(22.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLavender,
                        unfocusedBorderColor = palette.glassBorder,
                        focusedContainerColor = palette.glassSurface,
                        unfocusedContainerColor = palette.glassSurface,
                        focusedTextColor = palette.textPrimary,
                        unfocusedTextColor = palette.textPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_input")
                )
            }
        }

        // Live suggestions dropdown
        if (state.liveSuggestions.isNotEmpty()) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.liveSuggestions, key = { "sug_$it" }) { suggestion ->
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(palette.subtleChip)
                                .border(1.dp, palette.glassBorder, CircleShape)
                                .clickable { onQueryChange(suggestion) }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = suggestion,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Genre filter chips
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(Genre.entries, key = { it.name }) { genre ->
                    val selected = state.selectedGenre == genre
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(
                                if (selected) {
                                    Brush.horizontalGradient(
                                        listOf(genre.accent, genre.accent.copy(alpha = 0.65f))
                                    )
                                } else {
                                    Brush.horizontalGradient(
                                        listOf(palette.glassSurface, palette.glassSurface)
                                    )
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) Color.White.copy(alpha = 0.6f) else genre.accent.copy(alpha = 0.45f),
                                shape = CircleShape
                            )
                            .clickable { onSelectGenre(genre) }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("genre_chip_${genre.name.lowercase()}")
                    ) {
                        Text(
                            text = genre.label,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = if (selected) Color(0xFF0F0C1F) else palette.textPrimary
                        )
                    }
                }
            }
        }

        // Matched Playlists
        if (state.filteredPlaylists.isNotEmpty()) {
            item {
                Text(
                    "Playlists coincidentes",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            items(state.filteredPlaylists, key = { "fp_${it.id}" }) { p ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { if (p.songs.isNotEmpty()) onPlaySongs(p.songs, 0) },
                    cornerRadius = 16.dp
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.QueueMusic, contentDescription = null, tint = NeonLavender)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(p.name, fontWeight = FontWeight.SemiBold, color = palette.textPrimary)
                            Text(
                                "${p.songs.size} canciones",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textSecondary
                            )
                        }
                    }
                }
            }
        }

        // Songs header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = state.selectedGenre?.let { "Explorando ${it.label}" } ?: "Canciones",
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${state.filteredSongs.size} resultados",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.textSecondary
                )
            }
        }

        if (state.filteredSongs.isEmpty()) {
            item {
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
                        Icon(
                            Icons.Filled.Search,
                            contentDescription = null,
                            tint = NeonLavender,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Sin coincidencias",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.textPrimary
                        )
                        Text(
                            "Prueba con otro género, artista o canción.",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textSecondary
                        )
                    }
                }
            }
        } else {
            itemsIndexed(state.filteredSongs, key = { _, s -> "res_${s.song.id}" }) { idx, item ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SongRowCard(
                        item = item,
                        isCurrent = state.currentSong?.song?.id == item.song.id,
                        onPlay = { onPlaySongs(state.filteredSongs, idx) },
                        onToggleLike = { onToggleLike(item.song.id) }
                    )
                }
            }
        }
    }
}
