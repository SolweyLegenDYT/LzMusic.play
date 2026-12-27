package com.example.viewmodel

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.DeviceMusicScanner
import com.example.audio.DiscordPresenceManager
import com.example.audio.MediaSessionController
import com.example.audio.MusicAudioEngine
import com.example.data.MusicCatalog
import com.example.data.MusicRepository
import com.example.data.model.Song
import com.example.data.model.AlbumInfo
import com.example.data.model.AppPreferences
import com.example.data.model.ArtistInfo
import com.example.data.model.BackgroundConfig
import com.example.data.model.DiscordActivityMode
import com.example.data.model.DiscordPresenceSnapshot
import com.example.data.model.EqualizerPreset
import com.example.data.model.Genre
import com.example.data.model.LoopMode
import com.example.data.model.NeonLogoStyle
import com.example.data.model.PlaylistUi
import com.example.data.model.SongWithStats
import com.example.data.model.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class LzMusicUiState(
    val preferences: AppPreferences = AppPreferences(),
    val allSongs: List<SongWithStats> = emptyList(),
    val currentSong: SongWithStats? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val queue: List<SongWithStats> = emptyList(),
    val playlists: List<PlaylistUi> = emptyList(),
    val history: List<SongWithStats> = emptyList(),
    val artists: List<ArtistInfo> = emptyList(),
    val albums: List<AlbumInfo> = emptyList(),
    val sleepTimerRemainingSec: Int = 0,
    val downloadingSongIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val selectedGenre: Genre? = null,
    val isFullPlayerOpen: Boolean = false,
    val showLyricsInPlayer: Boolean = false,
    val hasAudioPermission: Boolean = false,
    val isScanningDevice: Boolean = false,
    val discordSnapshot: DiscordPresenceSnapshot = DiscordPresenceManager.buildSnapshot(
        AppPreferences().discordConfig, null, false, 0L
    )
) {
    val localDeviceSongs: List<SongWithStats> get() = allSongs.filter { it.song.isLocalDeviceTrack }
    val likedSongs: List<SongWithStats> get() = allSongs.filter { it.isLiked }
    val topPlayed: List<SongWithStats>
        get() = allSongs.filter { it.playCount > 0 }.sortedByDescending { it.playCount }.take(10)
    val unplayedSongs: List<SongWithStats> get() = allSongs.filter { it.playCount == 0 }
    val downloadedSongs: List<SongWithStats> get() = allSongs.filter { it.isDownloaded }
    val continueListening: List<SongWithStats>
        get() = allSongs.filter { it.lastPlayedAt > 0L }.sortedByDescending { it.lastPlayedAt }.take(8)

    val recommendedSongs: List<SongWithStats>
        get() {
            val topGenres = allSongs.filter { it.playCount > 0 || it.isLiked }
                .groupBy { it.song.genre }
                .entries
                .sortedByDescending { entry -> entry.value.sumOf { it.playCount + if (it.isLiked) 3 else 0 } }
                .map { it.key }
                .toSet()
            val prioritized = if (topGenres.isEmpty()) allSongs else {
                allSongs.sortedByDescending { item ->
                    (if (item.song.genre in topGenres) 5 else 0) +
                        (if (item.playCount == 0) 3 else 0) +
                        (if (item.isLiked) 2 else 0)
                }
            }
            return prioritized.take(8)
        }

    val userProfile: UserProfile
        get() {
            val totalPlays = allSongs.sumOf { it.playCount }
            val topArtist = allSongs.filter { it.playCount > 0 }
                .groupBy { it.song.artist }
                .maxByOrNull { e -> e.value.sumOf { it.playCount } }?.key ?: "Aún sin datos"
            val topSong = allSongs.filter { it.playCount > 0 }
                .maxByOrNull { it.playCount }?.song?.title ?: "Sin reproducir"
            val heardCount = allSongs.count { it.playCount > 0 }
            return UserProfile(
                displayName = preferences.profileName,
                avatarUri = preferences.profileAvatarUri,
                totalMinutesListened = (preferences.totalListenMs / 60_000L).toInt(),
                totalPlays = totalPlays,
                topArtist = topArtist,
                topSong = topSong,
                uniqueSongsHeard = heardCount
            )
        }

    val currentLyricIndex: Int
        get() {
            val lyrics = currentSong?.song?.lyrics ?: return 0
            if (lyrics.isEmpty()) return 0
            val idx = lyrics.indexOfLast { it.timestampMs <= positionMs }
            return if (idx >= 0) idx else 0
        }

    val liveSuggestions: List<String>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty()) return emptyList()
            val songTitles = allSongs.map { it.song.title }.filter { it.lowercase().contains(q) }
            val artistNames = allSongs.map { it.song.artist }.distinct().filter { it.lowercase().contains(q) }
            val albumNames = allSongs.map { it.song.album }.distinct().filter { it.lowercase().contains(q) }
            val playlistNames = playlists.map { it.name }.filter { it.lowercase().contains(q) }
            return (songTitles + artistNames + albumNames + playlistNames).distinct().take(6)
        }

    val filteredSongs: List<SongWithStats>
        get() {
            val q = searchQuery.trim().lowercase()
            return allSongs.filter { item ->
                val matchesGenre = selectedGenre == null || item.song.genre == selectedGenre
                val matchesQuery = q.isEmpty() ||
                    item.song.title.lowercase().contains(q) ||
                    item.song.artist.lowercase().contains(q) ||
                    item.song.album.lowercase().contains(q) ||
                    item.song.genre.label.lowercase().contains(q)
                matchesGenre && matchesQuery
            }
        }

    val filteredPlaylists: List<PlaylistUi>
        get() {
            val q = searchQuery.trim().lowercase()
            if (q.isEmpty() && selectedGenre == null) return emptyList()
            return playlists.filter { p ->
                val matchesQuery = q.isEmpty() || p.name.lowercase().contains(q) || p.description.lowercase().contains(q)
                val matchesGenre = selectedGenre == null || p.songs.any { it.song.genre == selectedGenre }
                matchesQuery && matchesGenre
            }
        }
}

private data class LocalPlayerState(
    val currentSongId: String? = null,
    val queueIds: List<String> = emptyList(),
    val sleepTimerSec: Int = 0,
    val downloadingIds: Set<String> = emptySet(),
    val searchQuery: String = "",
    val selectedGenre: Genre? = null,
    val isFullPlayerOpen: Boolean = false,
    val showLyricsInPlayer: Boolean = false,
    val hasAudioPermission: Boolean = false,
    val isScanningDevice: Boolean = false
)

class LzMusicViewModel(
    private val appContext: Context,
    private val repository: MusicRepository,
    private val mediaSessionController: MediaSessionController
) : ViewModel() {

    private val audioEngine = MusicAudioEngine(
        context = appContext,
        onTrackCompleted = {
            viewModelScope.launch { handleTrackCompleted() }
        }
    )

    private val localState = MutableStateFlow(
        LocalPlayerState(
            currentSongId = MusicCatalog.songs.first().id,
            queueIds = MusicCatalog.songs.map { it.id }
        )
    )

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val events: SharedFlow<String> = _events.asSharedFlow()

    private var sleepTimerJob: Job? = null
    private var listenAccumulatorMs: Long = 0L

    val uiState: StateFlow<LzMusicUiState> = combine(
        repository.preferences,
        repository.songsWithStats,
        repository.playlists,
        repository.history,
        repository.artists,
        repository.albums,
        audioEngine.isPlaying,
        audioEngine.positionMs,
        localState
    ) { values ->
        val prefs = values[0] as AppPreferences
        @Suppress("UNCHECKED_CAST")
        val allSongs = values[1] as List<SongWithStats>
        @Suppress("UNCHECKED_CAST")
        val playlists = values[2] as List<PlaylistUi>
        @Suppress("UNCHECKED_CAST")
        val history = values[3] as List<SongWithStats>
        @Suppress("UNCHECKED_CAST")
        val artists = values[4] as List<ArtistInfo>
        @Suppress("UNCHECKED_CAST")
        val albums = values[5] as List<AlbumInfo>
        val isPlaying = values[6] as Boolean
        val positionMs = values[7] as Long
        val local = values[8] as LocalPlayerState

        val songMap = allSongs.associateBy { it.song.id }
        val currentSong = local.currentSongId?.let { songMap[it] } ?: allSongs.firstOrNull()
        val queue = local.queueIds.mapNotNull { songMap[it] }.ifEmpty { allSongs }
        val discordSnapshot = DiscordPresenceManager.buildSnapshot(
            config = prefs.discordConfig,
            song = currentSong?.song,
            isPlaying = isPlaying,
            elapsedMs = positionMs
        )

        LzMusicUiState(
            preferences = prefs,
            allSongs = allSongs,
            currentSong = currentSong,
            isPlaying = isPlaying,
            positionMs = positionMs,
            queue = queue,
            playlists = playlists,
            history = history,
            artists = artists,
            albums = albums,
            sleepTimerRemainingSec = local.sleepTimerSec,
            downloadingSongIds = local.downloadingIds,
            searchQuery = local.searchQuery,
            selectedGenre = local.selectedGenre,
            isFullPlayerOpen = local.isFullPlayerOpen,
            showLyricsInPlayer = local.showLyricsInPlayer,
            hasAudioPermission = local.hasAudioPermission,
            isScanningDevice = local.isScanningDevice,
            discordSnapshot = discordSnapshot
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LzMusicUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            val prefs = repository.preferences.first()
            audioEngine.setSpeed(prefs.playbackSpeed)
            audioEngine.setVolume(prefs.volume)
            audioEngine.setEqualizerPreset(prefs.equalizerPreset)
            val initialSong = MusicCatalog.songs.first()
            audioEngine.loadSong(initialSong, startPositionMs = 42_000L, autoPlay = false)
            mediaSessionController.updatePlayback(initialSong, false, 42_000L, prefs.playbackSpeed)
            // Automatically scan device music if audio permission is already granted
            val permitted = DeviceMusicScanner.hasAudioPermission(appContext)
            localState.value = localState.value.copy(hasAudioPermission = permitted)
            if (permitted) {
                scanDeviceMusic(silent = true)
            }
        }

        // Periodic sync: persist listen time, save resume position, update MediaSession
        viewModelScope.launch {
            while (isActive) {
                delay(2000L)
                val state = uiState.value
                val song = state.currentSong?.song
                if (state.isPlaying && song != null) {
                    listenAccumulatorMs += 2000L
                    if (listenAccumulatorMs >= 10_000L) {
                        repository.addListenTime(listenAccumulatorMs)
                        listenAccumulatorMs = 0L
                    }
                    repository.savePlaybackPosition(song.id, state.positionMs)
                    mediaSessionController.updatePlayback(
                        song,
                        true,
                        state.positionMs,
                        state.preferences.playbackSpeed
                    )
                }
            }
        }
    }

    private fun findSongById(songId: String): Song? {
        return uiState.value.allSongs.firstOrNull { it.song.id == songId }?.song
            ?: MusicCatalog.getSongById(songId)
    }

    fun scanDeviceMusic(silent: Boolean = false) {
        val permitted = DeviceMusicScanner.hasAudioPermission(appContext)
        localState.value = localState.value.copy(hasAudioPermission = permitted)
        if (!permitted) {
            if (!silent) _events.tryEmit("Concede permiso de audio para ver tu música")
            return
        }
        viewModelScope.launch {
            localState.value = localState.value.copy(isScanningDevice = true)
            val count = repository.scanDeviceMusic()
            localState.value = localState.value.copy(isScanningDevice = false)
            if (!silent) {
                _events.emit(
                    if (count > 0) "$count canciones encontradas en tu celular"
                    else "No se encontraron archivos de música"
                )
            }
        }
    }

    fun importAudioUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            // Try to persist read permission for SAF-selected audio files across restarts
            uris.forEach { uri ->
                runCatching {
                    appContext.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                }
            }
            val added = repository.importAudioUris(uris)
            _events.emit(
                if (added > 0) "$added canción(es) agregada(s) desde tu celular"
                else "No se pudo leer el archivo de audio"
            )
        }
    }

    fun playSong(songId: String, customQueueIds: List<String>? = null, openPlayer: Boolean = false) {
        val song = findSongById(songId) ?: return
        val newQueue = customQueueIds?.takeIf { it.isNotEmpty() } ?: localState.value.queueIds.ifEmpty {
            uiState.value.allSongs.map { it.song.id }
        }
        localState.value = localState.value.copy(
            currentSongId = songId,
            queueIds = newQueue,
            isFullPlayerOpen = if (openPlayer) true else localState.value.isFullPlayerOpen
        )
        audioEngine.loadSong(song, startPositionMs = 0L, autoPlay = true)
        mediaSessionController.updatePlayback(song, true, 0L, uiState.value.preferences.playbackSpeed)
        viewModelScope.launch {
            repository.recordPlay(songId)
        }
    }

    fun playQueue(songs: List<SongWithStats>, startIndex: Int = 0, openPlayer: Boolean = true) {
        if (songs.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, songs.lastIndex)
        playSong(songs[safeIdx].song.id, songs.map { it.song.id }, openPlayer = openPlayer)
    }

    fun togglePlayPause() {
        val state = uiState.value
        val song = state.currentSong?.song ?: MusicCatalog.songs.first()
        if (audioEngine.isPlaying.value) {
            audioEngine.pause()
            mediaSessionController.updatePlayback(song, false, audioEngine.positionMs.value, state.preferences.playbackSpeed)
        } else {
            audioEngine.play()
            mediaSessionController.updatePlayback(song, true, audioEngine.positionMs.value, state.preferences.playbackSpeed)
        }
    }

    fun seekTo(positionMs: Long) {
        audioEngine.seekTo(positionMs)
        val song = uiState.value.currentSong?.song ?: return
        mediaSessionController.updatePlayback(song, audioEngine.isPlaying.value, positionMs, uiState.value.preferences.playbackSpeed)
    }

    fun skipNext() {
        val state = uiState.value
        val queue = state.queue.map { it.song.id }.ifEmpty { MusicCatalog.songs.map { it.id } }
        val currentId = state.currentSong?.song?.id
        val nextId = if (state.preferences.shuffleEnabled && queue.size > 1) {
            queue.filter { it != currentId }.random()
        } else {
            val idx = queue.indexOf(currentId)
            val nextIdx = (idx + 1) % queue.size
            queue[nextIdx]
        }
        playSong(nextId, queue)
    }

    fun skipPrevious() {
        if (audioEngine.positionMs.value > 5000L) {
            seekTo(0L)
            return
        }
        val state = uiState.value
        val queue = state.queue.map { it.song.id }.ifEmpty { MusicCatalog.songs.map { it.id } }
        val currentId = state.currentSong?.song?.id
        val idx = queue.indexOf(currentId)
        val prevIdx = if (idx <= 0) queue.lastIndex else idx - 1
        playSong(queue[prevIdx], queue)
    }

    private suspend fun handleTrackCompleted() {
        val prefs = uiState.value.preferences
        val queue = uiState.value.queue.map { it.song.id }.ifEmpty { MusicCatalog.songs.map { it.id } }
        val currentId = uiState.value.currentSong?.song?.id
        when (prefs.loopMode) {
            LoopMode.ONE -> currentId?.let { playSong(it, queue) }
            LoopMode.ALL -> skipNext()
            LoopMode.OFF -> {
                val idx = queue.indexOf(currentId)
                if (idx in 0 until queue.lastIndex) {
                    playSong(queue[idx + 1], queue)
                } else {
                    currentId?.let {
                        val song = findSongById(it)
                        if (song != null) mediaSessionController.updatePlayback(song, false, song.durationMs, prefs.playbackSpeed)
                    }
                }
            }
        }
    }

    fun cycleLoopMode() {
        val next = when (uiState.value.preferences.loopMode) {
            LoopMode.OFF -> LoopMode.ALL
            LoopMode.ALL -> LoopMode.ONE
            LoopMode.ONE -> LoopMode.OFF
        }
        viewModelScope.launch {
            repository.setLoopMode(next)
            _events.emit("Modo repetición: ${next.label}")
        }
    }

    fun toggleShuffle() {
        val next = !uiState.value.preferences.shuffleEnabled
        viewModelScope.launch {
            repository.setShuffle(next)
            _events.emit(if (next) "Aleatorio activado" else "Aleatorio desactivado")
        }
    }

    fun setSpeed(speed: Float) {
        audioEngine.setSpeed(speed)
        viewModelScope.launch {
            repository.setSpeed(speed)
            _events.emit("Velocidad ${formatSpeed(speed)}")
        }
    }

    fun setVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        audioEngine.setVolume(clamped)
        viewModelScope.launch { repository.setVolume(clamped) }
    }

    fun setEqualizerPreset(preset: EqualizerPreset) {
        audioEngine.setEqualizerPreset(preset)
        viewModelScope.launch {
            repository.setEqualizerPreset(preset)
            _events.emit("Ecualizador: ${preset.label}")
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            localState.value = localState.value.copy(sleepTimerSec = 0)
            _events.tryEmit("Temporizador cancelado")
            return
        }
        localState.value = localState.value.copy(sleepTimerSec = minutes * 60)
        _events.tryEmit("Temporizador: $minutes min")
        sleepTimerJob = viewModelScope.launch {
            var remaining = minutes * 60
            while (remaining > 0 && isActive) {
                delay(1000L)
                remaining--
                localState.value = localState.value.copy(sleepTimerSec = remaining)
            }
            if (remaining == 0 && isActive) {
                audioEngine.pause()
                uiState.value.currentSong?.song?.let {
                    mediaSessionController.updatePlayback(it, false, audioEngine.positionMs.value, uiState.value.preferences.playbackSpeed)
                }
                _events.emit("Temporizador finalizado · Música pausada")
            }
        }
    }

    fun toggleLike(songId: String) {
        viewModelScope.launch {
            repository.toggleLike(songId)
        }
    }

    fun toggleDownload(songId: String) {
        if (songId in localState.value.downloadingIds) return
        viewModelScope.launch {
            localState.value = localState.value.copy(
                downloadingIds = localState.value.downloadingIds + songId
            )
            delay(650L)
            val isNowDownloaded = repository.toggleDownload(songId)
            localState.value = localState.value.copy(
                downloadingIds = localState.value.downloadingIds - songId
            )
            _events.emit(
                if (isNowDownloaded) "Descargada para escuchar sin internet"
                else "Eliminada de descargas"
            )
        }
    }

    fun shareSong(song: SongWithStats) {
        val shareText = "Escucha \"${song.song.title}\" de ${song.song.artist} en Lz Music\nlzmusic://discord/play/${song.song.id}"
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${song.song.title} — ${song.song.artist}")
            putExtra(Intent.EXTRA_TEXT, shareText)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val chooser = Intent.createChooser(sendIntent, "Compartir canción").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { appContext.startActivity(chooser) }
    }

    // Playlists CRUD
    fun createPlaylist(name: String, description: String, coverUri: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.createPlaylist(name, description, coverUri)
            _events.emit("Playlist \"$name\" creada")
        }
    }

    fun updatePlaylist(id: Long, name: String, description: String, coverUri: String?) {
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.updatePlaylist(id, name, description, coverUri)
            _events.emit("Playlist actualizada")
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            repository.deletePlaylist(id)
            _events.emit("Playlist eliminada")
        }
    }

    fun addSongToPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            repository.addSongToPlaylist(playlistId, songId)
            _events.emit("Canción agregada a la playlist")
        }
    }

    fun removeSongFromPlaylist(playlistId: Long, songId: String) {
        viewModelScope.launch {
            repository.removeSongFromPlaylist(playlistId, songId)
            _events.emit("Canción quitada de la playlist")
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearHistory()
            _events.emit("Historial limpiado")
        }
    }

    fun toggleFavoriteArtist(artistName: String, currentlyFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavoriteArtist(artistName, currentlyFav)
            _events.emit(if (currentlyFav) "Quitado de favoritos" else "$artistName en tus favoritos")
        }
    }

    fun toggleSavedAlbum(albumName: String, currentlySaved: Boolean) {
        viewModelScope.launch {
            repository.toggleSavedAlbum(albumName, currentlySaved)
            _events.emit(if (currentlySaved) "Álbum quitado" else "Álbum guardado")
        }
    }

    // Search & Player UI state
    fun updateSearchQuery(query: String) {
        localState.value = localState.value.copy(searchQuery = query)
    }

    fun selectGenreFilter(genre: Genre?) {
        localState.value = localState.value.copy(
            selectedGenre = if (localState.value.selectedGenre == genre) null else genre
        )
    }

    fun openFullPlayer(showLyrics: Boolean = false) {
        localState.value = localState.value.copy(
            isFullPlayerOpen = true,
            showLyricsInPlayer = showLyrics
        )
    }

    fun closeFullPlayer() {
        localState.value = localState.value.copy(isFullPlayerOpen = false)
    }

    fun toggleLyricsMode() {
        localState.value = localState.value.copy(showLyricsInPlayer = !localState.value.showLyricsInPlayer)
    }

    // Theme, Background, Logo, Profile, Notifications
    fun setDarkMode(dark: Boolean) {
        viewModelScope.launch { repository.setDarkMode(dark) }
    }

    fun setBackgroundConfig(config: BackgroundConfig) {
        viewModelScope.launch { repository.setBackgroundConfig(config) }
    }

    fun setLogoStyle(style: NeonLogoStyle, customUri: String? = null) {
        viewModelScope.launch {
            repository.setLogoStyle(style, customUri)
            _events.emit("Logo actualizado: ${style.label}")
        }
    }

    fun updateProfile(name: String, avatarUri: String? = null, clearAvatar: Boolean = false) {
        viewModelScope.launch {
            repository.setProfile(name, avatarUri, clearAvatar)
            _events.emit("Perfil guardado")
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setNotificationsEnabled(enabled) }
    }

    fun sendSampleNewReleaseNotification() {
        val newest = MusicCatalog.newReleases.randomOrNull()?.song ?: MusicCatalog.songs.first()
        val sent = mediaSessionController.sendNewReleaseNotification(newest)
        _events.tryEmit(
            if (sent) "Notificación enviada: ${newest.title}"
            else "Activa el permiso de notificaciones en tu dispositivo"
        )
    }

    // Discord Rich Presence
    fun toggleDiscordConnection() {
        val current = uiState.value.preferences.discordConfig
        val next = current.copy(isConnected = !current.isConnected)
        viewModelScope.launch {
            repository.setDiscordConfig(next)
            _events.emit(
                if (next.isConnected) "Discord Rich Presence activado"
                else "Desconectado de Discord"
            )
        }
    }

    fun setDiscordShowActivity(show: Boolean) {
        val current = uiState.value.preferences.discordConfig
        viewModelScope.launch {
            repository.setDiscordConfig(current.copy(showActivity = show))
        }
    }

    fun setDiscordActivityMode(mode: DiscordActivityMode) {
        val current = uiState.value.preferences.discordConfig
        viewModelScope.launch {
            repository.setDiscordConfig(current.copy(activityMode = mode))
        }
    }

    fun setDiscordClientId(clientId: String) {
        val current = uiState.value.preferences.discordConfig
        viewModelScope.launch {
            repository.setDiscordConfig(current.copy(clientId = clientId.trim()))
        }
    }

    fun openDiscordForIntegration() {
        val clientId = uiState.value.preferences.discordConfig.clientId
        val opened = DiscordPresenceManager.openDiscordAppOrWeb(appContext, clientId)
        if (!opened) {
            _events.tryEmit("No se encontró Discord en este dispositivo")
        }
    }

    fun handleDeepLink(uri: Uri?) {
        uri ?: return
        if (uri.scheme == "lzmusic" && uri.host == "discord") {
            val segments = uri.pathSegments
            if (segments.size >= 2 && segments[0] == "play") {
                val songId = segments[1]
                if (MusicCatalog.getSongById(songId) != null) {
                    playSong(songId, openPlayer = true)
                    _events.tryEmit("Abierto desde Discord")
                }
            }
        }
    }

    fun onAppBackgrounded() {
        // When app stops/pauses, Discord clears activity if configured to mirror live playback
        val song = uiState.value.currentSong?.song ?: return
        if (!uiState.value.isPlaying) {
            mediaSessionController.clearPlaybackNotification()
        } else {
            mediaSessionController.updatePlayback(song, true, uiState.value.positionMs, uiState.value.preferences.playbackSpeed)
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.release()
        mediaSessionController.release()
    }

    class Factory(
        private val context: Context,
        private val repository: MusicRepository,
        private val mediaSessionController: MediaSessionController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LzMusicViewModel(context.applicationContext, repository, mediaSessionController) as T
        }
    }
}

fun formatTimeMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%d:%02d".format(min, sec)
}

fun formatSpeed(speed: Float): String {
    return if (speed == speed.toInt().toFloat()) "${speed.toInt()}x" else "${speed}x"
}
