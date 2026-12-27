package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.MediaSessionController
import com.example.data.MusicRepository
import com.example.data.local.LzDatabase
import com.example.data.local.PreferencesRepository
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.AmbientBackground
import com.example.ui.components.CreateEditPlaylistDialog
import com.example.ui.components.EqualizerDialog
import com.example.ui.components.MiniPlayerBar
import com.example.ui.components.SleepTimerDialog
import com.example.ui.screens.FullPlayerScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.LocalLzPalette
import com.example.ui.theme.LzMusicTheme
import com.example.ui.theme.NeonLavender
import com.example.viewmodel.LzMusicViewModel

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: LzMusicViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = LzDatabase.getInstance(applicationContext)
        val prefs = PreferencesRepository(applicationContext)
        val repository = MusicRepository(applicationContext, db.lzDao(), prefs)
        val mediaSession = MediaSessionController(applicationContext)

        viewModel = ViewModelProvider(
            this,
            LzMusicViewModel.Factory(applicationContext, repository, mediaSession)
        )[LzMusicViewModel::class.java]

        viewModel.handleDeepLink(intent?.data)
        intent?.getStringExtra("play_song_id")?.let { viewModel.playSong(it, openPlayer = true) }

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()
            LzMusicTheme(darkTheme = state.preferences.darkMode) {
                LzMusicApp(
                    viewModel = viewModel,
                    state = state
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        viewModel.handleDeepLink(intent.data)
        intent.getStringExtra("play_song_id")?.let { viewModel.playSong(it, openPlayer = true) }
    }

    override fun onStop() {
        super.onStop()
        viewModel.onAppBackgrounded()
    }
}

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@Composable
private fun LzMusicApp(
    viewModel: LzMusicViewModel,
    state: com.example.viewmodel.LzMusicUiState
) {
    val palette = LocalLzPalette.current
    val snackbarHostState = remember { SnackbarHostState() }

    val navTabs = remember {
        listOf(
            NavTab("Inicio", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
            NavTab("Buscar", Icons.Filled.Search, Icons.Outlined.Search, "nav_search"),
            NavTab("Biblioteca", Icons.Filled.LibraryMusic, Icons.Outlined.LibraryMusic, "nav_library"),
            NavTab("Perfil", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
        )
    }

    var currentTab by remember { mutableIntStateOf(0) }
    var libraryTab by remember { mutableIntStateOf(0) }
    var profileSection by remember { mutableIntStateOf(0) }

    var showEqualizer by remember { mutableStateOf(false) }
    var showSleepTimer by remember { mutableStateOf(false) }
    var showAddToPlaylist by remember { mutableStateOf(false) }
    var showCreatePlaylistFromPlayer by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    AmbientBackground(
        config = state.preferences.backgroundConfig,
        darkMode = state.preferences.darkMode
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                Column(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    state.currentSong?.let { current ->
                        MiniPlayerBar(
                            song = current,
                            isPlaying = state.isPlaying,
                            positionMs = state.positionMs,
                            onOpenPlayer = { viewModel.openFullPlayer(showLyrics = false) },
                            onTogglePlayPause = viewModel::togglePlayPause,
                            onSkipNext = viewModel::skipNext,
                            onToggleLike = { viewModel.toggleLike(current.song.id) },
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }
                    NavigationBar(
                        containerColor = palette.glassSurfaceStrong,
                        tonalElevation = 0.dp
                    ) {
                        navTabs.forEachIndexed { idx, tab ->
                            val selected = currentTab == idx
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = idx },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFF140D2A),
                                    selectedTextColor = palette.textPrimary,
                                    unselectedIconColor = palette.textSecondary,
                                    unselectedTextColor = palette.textSecondary,
                                    indicatorColor = NeonLavender
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            val topPadding = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val statusAwarePadding = PaddingValues(
                top = topPadding,
                bottom = innerPadding.calculateBottomPadding()
            )

            Box(modifier = Modifier.fillMaxSize()) {
                when (currentTab) {
                    0 -> HomeScreen(
                        state = state,
                        onPlaySongs = { list, idx -> viewModel.playQueue(list, idx, openPlayer = false) },
                        onToggleLike = viewModel::toggleLike,
                        onToggleDarkMode = { viewModel.setDarkMode(!state.preferences.darkMode) },
                        onToggleFavoriteArtist = viewModel::toggleFavoriteArtist,
                        onToggleSavedAlbum = viewModel::toggleSavedAlbum,
                        onQuickLibraryTab = { tabIdx ->
                            libraryTab = tabIdx
                            currentTab = 2
                        },
                        onOpenSettings = {
                            profileSection = 1
                            currentTab = 3
                        },
                        contentPadding = statusAwarePadding
                    )

                    1 -> SearchScreen(
                        state = state,
                        onQueryChange = viewModel::updateSearchQuery,
                        onSelectGenre = viewModel::selectGenreFilter,
                        onPlaySongs = { list, idx -> viewModel.playQueue(list, idx, openPlayer = true) },
                        onToggleLike = viewModel::toggleLike,
                        contentPadding = statusAwarePadding
                    )

                    2 -> LibraryScreen(
                        state = state,
                        selectedTab = libraryTab,
                        onSelectTab = { libraryTab = it },
                        onPlaySongs = { list, idx -> viewModel.playQueue(list, idx, openPlayer = true) },
                        onToggleLike = viewModel::toggleLike,
                        onCreatePlaylist = viewModel::createPlaylist,
                        onUpdatePlaylist = viewModel::updatePlaylist,
                        onDeletePlaylist = viewModel::deletePlaylist,
                        onAddSongToPlaylist = viewModel::addSongToPlaylist,
                        onRemoveSongFromPlaylist = viewModel::removeSongFromPlaylist,
                        onClearHistory = viewModel::clearHistory,
                        onScanDeviceMusic = viewModel::scanDeviceMusic,
                        onImportAudioFiles = viewModel::importAudioUris,
                        contentPadding = statusAwarePadding
                    )

                    3 -> ProfileSettingsScreen(
                        state = state,
                        initialSection = profileSection,
                        onSetDarkMode = viewModel::setDarkMode,
                        onSetBackground = viewModel::setBackgroundConfig,
                        onSetLogo = viewModel::setLogoStyle,
                        onUpdateProfile = { name, uri -> viewModel.updateProfile(name, uri) },
                        onSetNotifications = viewModel::setNotificationsEnabled,
                        onSendTestNotification = viewModel::sendSampleNewReleaseNotification,
                        onToggleDiscordConnection = viewModel::toggleDiscordConnection,
                        onSetDiscordShowActivity = viewModel::setDiscordShowActivity,
                        onSetDiscordActivityMode = viewModel::setDiscordActivityMode,
                        onSetDiscordClientId = viewModel::setDiscordClientId,
                        onOpenDiscordApp = viewModel::openDiscordForIntegration,
                        onOpenEqualizer = { showEqualizer = true },
                        onOpenSleepTimer = { showSleepTimer = true },
                        contentPadding = statusAwarePadding
                    )
                }
            }
        }

        // Full-Screen Player Overlay
        AnimatedVisibility(
            visible = state.isFullPlayerOpen,
            enter = slideInVertically { it },
            exit = slideOutVertically { it }
        ) {
            FullPlayerScreen(
                state = state,
                onClose = viewModel::closeFullPlayer,
                onTogglePlayPause = viewModel::togglePlayPause,
                onSeekTo = viewModel::seekTo,
                onNext = viewModel::skipNext,
                onPrevious = viewModel::skipPrevious,
                onCycleLoop = viewModel::cycleLoopMode,
                onToggleShuffle = viewModel::toggleShuffle,
                onVolumeChange = viewModel::setVolume,
                onSpeedChange = viewModel::setSpeed,
                onToggleLike = viewModel::toggleLike,
                onToggleDownload = viewModel::toggleDownload,
                onShare = { state.currentSong?.let(viewModel::shareSong) },
                onAddToPlaylist = { showAddToPlaylist = true },
                onToggleLyrics = viewModel::toggleLyricsMode,
                onOpenEqualizer = { showEqualizer = true },
                onOpenSleepTimer = { showSleepTimer = true }
            )
        }
    }

    if (showEqualizer) {
        EqualizerDialog(
            selectedPreset = state.preferences.equalizerPreset,
            onSelectPreset = viewModel::setEqualizerPreset,
            onDismiss = { showEqualizer = false }
        )
    }

    if (showSleepTimer) {
        SleepTimerDialog(
            remainingSeconds = state.sleepTimerRemainingSec,
            onStartTimer = viewModel::startSleepTimer,
            onDismiss = { showSleepTimer = false }
        )
    }

    if (showAddToPlaylist) {
        val songId = state.currentSong?.song?.id
        AddToPlaylistDialog(
            playlists = state.playlists,
            onSelectPlaylist = { pid -> songId?.let { viewModel.addSongToPlaylist(pid, it) } },
            onCreateNew = { showCreatePlaylistFromPlayer = true },
            onDismiss = { showAddToPlaylist = false }
        )
    }

    if (showCreatePlaylistFromPlayer) {
        CreateEditPlaylistDialog(
            onDismiss = { showCreatePlaylistFromPlayer = false },
            onSave = viewModel::createPlaylist
        )
    }
}
