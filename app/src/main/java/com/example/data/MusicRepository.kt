package com.example.data

import android.content.Context
import android.net.Uri
import com.example.audio.DeviceMusicScanner
import com.example.audio.DeviceMusicScanner.toSong
import com.example.data.local.FavoriteArtistEntity
import com.example.data.local.LzDao
import com.example.data.local.PlayHistoryEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistSongCrossRef
import com.example.data.local.PreferencesRepository
import com.example.data.local.SavedAlbumEntity
import com.example.data.local.SongStatsEntity
import com.example.data.model.AlbumInfo
import com.example.data.model.AppPreferences
import com.example.data.model.ArtistInfo
import com.example.data.model.BackgroundConfig
import com.example.data.model.DiscordConfig
import com.example.data.model.EqualizerPreset
import com.example.data.model.LoopMode
import com.example.data.model.NeonLogoStyle
import com.example.data.model.PlaylistUi
import com.example.data.model.Song
import com.example.data.model.SongWithStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.withContext
import java.io.File

class MusicRepository(
    private val context: Context,
    private val dao: LzDao,
    private val prefs: PreferencesRepository
) {
    private val scannedDeviceSongs = MutableStateFlow<List<Song>>(emptyList())

    val preferences: Flow<AppPreferences> = prefs.preferencesFlow

    private val allCatalogSongs: Flow<List<Song>> = combine(
        scannedDeviceSongs,
        dao.observeLocalTracks()
    ) { scanned, imported ->
        val importedSongs = imported.map { it.toSong() }
        // Show user's real phone music first, followed by imported tracks and Lz Music demos
        (importedSongs + scanned + MusicCatalog.songs).distinctBy { it.id }
    }

    val songsWithStats: Flow<List<SongWithStats>> = dao.observeAllSongStats().mapToSongs()

    val playlists: Flow<List<PlaylistUi>> = combine(
        dao.observeAllPlaylists(),
        dao.observeAllPlaylistSongs(),
        songsWithStats
    ) { playlistEntities, crossRefs, allSongs ->
        val songMap = allSongs.associateBy { it.song.id }
        playlistEntities.map { entity ->
            val items = crossRefs
                .filter { it.playlistId == entity.id }
                .mapNotNull { songMap[it.songId] }
            PlaylistUi(
                id = entity.id,
                name = entity.name,
                description = entity.description,
                coverUri = entity.coverUri,
                defaultCoverRes = items.firstOrNull()?.song?.coverRes,
                songs = items,
                createdAt = entity.createdAt
            )
        }
    }

    val history: Flow<List<SongWithStats>> = combine(
        dao.observeRecentHistory(),
        songsWithStats
    ) { entries, allSongs ->
        val songMap = allSongs.associateBy { it.song.id }
        entries.mapNotNull { songMap[it.songId] }
    }

    val favoriteArtists: Flow<Set<String>> = dao.observeFavoriteArtists()
        .combine(preferences) { list, _ -> list.toSet() }

    val savedAlbums: Flow<Set<String>> = dao.observeSavedAlbums()
        .combine(preferences) { list, _ -> list.toSet() }

    val artists: Flow<List<ArtistInfo>> = combine(songsWithStats, dao.observeFavoriteArtists()) { songs, favs ->
        val favSet = favs.toSet()
        songs.groupBy { it.song.artist }.entries.mapIndexed { idx, (name, items) ->
            val first = items.first().song
            val listeners = listOf("2.4M", "1.8M", "980K", "3.1M", "1.2M", "760K", "1.5M", "890K")[idx % 8]
            ArtistInfo(
                name = name,
                primaryGenre = first.genre,
                coverRes = first.coverRes,
                accentColor = first.tintColor,
                monthlyListeners = "$listeners oyentes",
                songCount = items.size,
                isFavorite = favSet.contains(name)
            )
        }
    }

    val albums: Flow<List<AlbumInfo>> = combine(songsWithStats, dao.observeSavedAlbums()) { songs, saved ->
        val savedSet = saved.toSet()
        songs.groupBy { it.song.album }.map { (albumName, items) ->
            val first = items.first().song
            AlbumInfo(
                name = albumName,
                artist = first.artist,
                genre = first.genre,
                coverRes = first.coverRes,
                tintColor = first.tintColor,
                year = first.releaseYear,
                songs = items,
                isSaved = savedSet.contains(albumName)
            )
        }
    }

    private fun Flow<List<SongStatsEntity>>.mapToSongs(): Flow<List<SongWithStats>> =
        combine(this, allCatalogSongs) { entities, catalog ->
            val map = entities.associateBy { it.songId }
            catalog.map { song ->
                val stats = map[song.id]
                SongWithStats(
                    song = song,
                    isLiked = stats?.isLiked ?: false,
                    playCount = stats?.playCount ?: 0,
                    isDownloaded = stats?.isDownloaded ?: song.isLocalDeviceTrack,
                    lastPlayedAt = stats?.lastPlayedAt ?: 0L,
                    lastPositionMs = stats?.lastPositionMs ?: 0L
                )
            }
        }

    suspend fun scanDeviceMusic(): Int {
        val found = DeviceMusicScanner.scanDeviceMusic(context)
        scannedDeviceSongs.value = found
        return found.size
    }

    suspend fun importAudioUris(uris: List<Uri>): Int {
        var added = 0
        for (uri in uris) {
            val entity = DeviceMusicScanner.importAudioUri(context, uri)
            if (entity != null) {
                dao.upsertLocalTrack(entity)
                added++
            }
        }
        return added
    }

    suspend fun deleteImportedTrack(id: String) {
        dao.deleteLocalTrackById(id)
    }

    suspend fun ensureSeeded() {
        val current = dao.getSongStats("neon_corazon")
        if (current == null) {
            // Seed a rich first-launch experience while keeping several songs unplayed for "No Reproducidos"
            val now = System.currentTimeMillis()
            val seeds = listOf(
                SongStatsEntity("neon_corazon", isLiked = true, playCount = 14, isDownloaded = true, lastPlayedAt = now - 300_000L, lastPositionMs = 42_000L),
                SongStatsEntity("starlight_crush", isLiked = true, playCount = 11, isDownloaded = false, lastPlayedAt = now - 900_000L, lastPositionMs = 15_000L),
                SongStatsEntity("bajo_la_luna_rx", isLiked = true, playCount = 9, isDownloaded = true, lastPlayedAt = now - 1_800_000L),
                SongStatsEntity("lluvia_en_tokyo", isLiked = false, playCount = 7, isDownloaded = true, lastPlayedAt = now - 3_600_000L),
                SongStatsEntity("pulso_arcoiris", isLiked = true, playCount = 6, isDownloaded = false, lastPlayedAt = now - 5_400_000L),
                SongStatsEntity("cielo_pastel", isLiked = false, playCount = 4, isDownloaded = false, lastPlayedAt = now - 8_200_000L),
                SongStatsEntity("ecos_de_ciudad", isLiked = false, playCount = 3, isDownloaded = false, lastPlayedAt = now - 12_000_000L),
                SongStatsEntity("cartas_sin_enviar", isLiked = true, playCount = 2, isDownloaded = false, lastPlayedAt = now - 18_000_000L)
            )
            seeds.forEach { dao.upsertSongStats(it) }
            seeds.take(5).reversed().forEach {
                dao.insertPlayHistory(PlayHistoryEntity(songId = it.songId, playedAt = it.lastPlayedAt))
            }

            val p1 = dao.insertPlaylist(
                PlaylistEntity(name = "Noches Neon", description = "Vibras suaves para escuchar con audífonos")
            )
            listOf("neon_corazon", "starlight_crush", "pulso_arcoiris", "lluvia_en_tokyo").forEach {
                dao.addSongToPlaylist(PlaylistSongCrossRef(p1, it))
            }

            val p2 = dao.insertPlaylist(
                PlaylistEntity(name = "Para Relajar", description = "Lo-Fi, baladas y melodías tranquilas")
            )
            listOf("lluvia_en_tokyo", "taza_de_nubes", "cartas_sin_enviar", "silencio_dorado").forEach {
                dao.addSongToPlaylist(PlaylistSongCrossRef(p2, it))
            }

            dao.addFavoriteArtist(FavoriteArtistEntity("Luna Velaz"))
            dao.addFavoriteArtist(FavoriteArtistEntity("NOVA 5"))
            dao.addSavedAlbum(SavedAlbumEntity("Prisma Nocturno"))
            dao.addSavedAlbum(SavedAlbumEntity("Hologram Heart"))
            prefs.addListenTime(42L * 60_000L)
        }
    }

    suspend fun toggleLike(songId: String) {
        val current = dao.getSongStats(songId) ?: SongStatsEntity(songId = songId)
        dao.upsertSongStats(current.copy(isLiked = !current.isLiked))
    }

    suspend fun recordPlay(songId: String) {
        val now = System.currentTimeMillis()
        val current = dao.getSongStats(songId) ?: SongStatsEntity(songId = songId)
        dao.upsertSongStats(current.copy(playCount = current.playCount + 1, lastPlayedAt = now))
        dao.insertPlayHistory(PlayHistoryEntity(songId = songId, playedAt = now))
    }

    suspend fun savePlaybackPosition(songId: String, positionMs: Long) {
        val current = dao.getSongStats(songId) ?: SongStatsEntity(songId = songId)
        dao.upsertSongStats(current.copy(lastPositionMs = positionMs.coerceAtLeast(0L)))
    }

    suspend fun toggleDownload(songId: String): Boolean {
        val current = dao.getSongStats(songId) ?: SongStatsEntity(songId = songId)
        val newDownloaded = !current.isDownloaded
        val path = withContext(Dispatchers.IO) {
            val dir = File(context.filesDir, "offline_audio").apply { mkdirs() }
            val file = File(dir, "$songId.lzpack")
            if (newDownloaded) {
                val song = MusicCatalog.getSongById(songId)
                file.writeText("LZPACK|${songId}|${song?.title}|${song?.artist}|${song?.durationMs}|${System.currentTimeMillis()}")
                file.absolutePath
            } else {
                if (file.exists()) file.delete()
                null
            }
        }
        dao.upsertSongStats(current.copy(isDownloaded = newDownloaded, downloadedFilePath = path))
        return newDownloaded
    }

    suspend fun createPlaylist(name: String, description: String, coverUri: String?): Long {
        return dao.insertPlaylist(
            PlaylistEntity(name = name.trim(), description = description.trim(), coverUri = coverUri)
        )
    }

    suspend fun updatePlaylist(id: Long, name: String, description: String, coverUri: String?) {
        dao.updatePlaylist(
            PlaylistEntity(id = id, name = name.trim(), description = description.trim(), coverUri = coverUri)
        )
    }

    suspend fun deletePlaylist(id: Long) = dao.deletePlaylistById(id)

    suspend fun addSongToPlaylist(playlistId: Long, songId: String) {
        dao.addSongToPlaylist(PlaylistSongCrossRef(playlistId = playlistId, songId = songId))
    }

    suspend fun removeSongFromPlaylist(playlistId: Long, songId: String) {
        dao.removeSongFromPlaylist(playlistId, songId)
    }

    suspend fun clearHistory() = dao.clearHistory()

    suspend fun toggleFavoriteArtist(artistName: String, currentlyFav: Boolean) {
        if (currentlyFav) dao.removeFavoriteArtist(artistName)
        else dao.addFavoriteArtist(FavoriteArtistEntity(artistName))
    }

    suspend fun toggleSavedAlbum(albumName: String, currentlySaved: Boolean) {
        if (currentlySaved) dao.removeSavedAlbum(albumName)
        else dao.addSavedAlbum(SavedAlbumEntity(albumName))
    }

    // Preferences delegates
    suspend fun setDarkMode(dark: Boolean) = prefs.setDarkMode(dark)
    suspend fun setBackgroundConfig(config: BackgroundConfig) = prefs.setBackgroundConfig(config)
    suspend fun setLogoStyle(style: NeonLogoStyle, customUri: String? = null) = prefs.setLogoStyle(style, customUri)
    suspend fun setEqualizerPreset(preset: EqualizerPreset) = prefs.setEqualizerPreset(preset)
    suspend fun setSpeed(speed: Float) = prefs.setSpeed(speed)
    suspend fun setVolume(volume: Float) = prefs.setVolume(volume)
    suspend fun setLoopMode(mode: LoopMode) = prefs.setLoopMode(mode)
    suspend fun setShuffle(enabled: Boolean) = prefs.setShuffle(enabled)
    suspend fun setNotificationsEnabled(enabled: Boolean) = prefs.setNotificationsEnabled(enabled)
    suspend fun setProfile(name: String, avatarUri: String? = null, clearAvatar: Boolean = false) =
        prefs.setProfile(name, avatarUri, clearAvatar)
    suspend fun addListenTime(deltaMs: Long) = prefs.addListenTime(deltaMs)
    suspend fun setDiscordConfig(config: DiscordConfig) = prefs.setDiscordConfig(config)
}
