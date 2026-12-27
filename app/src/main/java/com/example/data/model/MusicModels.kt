package com.example.data.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import com.example.ui.theme.GenreBalladColor
import com.example.ui.theme.GenreElectronicColor
import com.example.ui.theme.GenreKpopColor
import com.example.ui.theme.GenreLofiColor
import com.example.ui.theme.GenrePopColor
import com.example.ui.theme.GenreReggaetonColor
import com.example.ui.theme.GenreRockColor

enum class Genre(val label: String, val accent: Color) {
    POP("Pop", GenrePopColor),
    REGGAETON("Reggaetón", GenreReggaetonColor),
    ROCK("Rock", GenreRockColor),
    LOFI("Lo-Fi", GenreLofiColor),
    KPOP("K-Pop", GenreKpopColor),
    ELECTRONIC("Electrónica", GenreElectronicColor),
    BALLAD("Baladas", GenreBalladColor)
}

enum class LoopMode(val label: String) {
    OFF("Sin repetir"),
    ALL("Repetir lista"),
    ONE("Repetir canción")
}

enum class EqualizerPreset(
    val label: String,
    val description: String,
    val bands: List<Float>, // 5 bands: 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz (-1..1)
    val bassGain: Float,
    val midGain: Float,
    val trebleGain: Float
) {
    FLAT("Natural", "Balance original de estudio", listOf(0f, 0f, 0f, 0f, 0f), 1.0f, 1.0f, 1.0f),
    BASS("Bass", "Graves profundos y punch", listOf(0.85f, 0.55f, 0.0f, 0.1f, 0.2f), 1.65f, 0.95f, 1.05f),
    NEON("Neon", "Brillo vocal y agudos cristal", listOf(0.25f, -0.1f, 0.35f, 0.7f, 0.85f), 1.15f, 1.25f, 1.55f),
    CHILL("Chill", "Suave, cálido y relajante", listOf(0.35f, 0.25f, -0.05f, -0.25f, -0.35f), 1.25f, 0.95f, 0.72f),
    PARTY("Party", "Energía máxima para bailar", listOf(0.75f, 0.35f, 0.15f, 0.55f, 0.7f), 1.55f, 1.15f, 1.4f)
}

enum class AppBackgroundType(val label: String) {
    GALAXY("Galaxia"),
    GRADIENT("Degradado"),
    SOLID("Sólido"),
    PHOTO("Foto"),
    VIDEO("Video")
}

enum class NeonLogoStyle(val label: String) {
    PRISM("Prisma LZ"),
    WAVE("Onda Neon"),
    VINYL("Vinilo Glow"),
    PULSE("Pulso RGB"),
    ORBIT("Órbita"),
    CROWN("Estrella"),
    CUSTOM("Mi logo")
}

enum class DiscordActivityMode(val prefix: String) {
    LISTENING("Escuchando en Lz Music"),
    PLAYING("Jugando a Lz Music")
}

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

data class SynthRecipe(
    val bpm: Int,
    val rootMidi: Int,
    val chordOffsets: List<List<Int>>, // 4 chord voicings in semitones
    val style: GrooveStyle
)

enum class GrooveStyle {
    POP_SHIMMER,
    REGGAETON_DEMBOW,
    ROCK_DRIVE,
    LOFI_RHODES,
    KPOP_SPARKLE,
    ELECTRONIC_PULSE,
    BALLAD_PIANO
}

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val genre: Genre,
    val durationMs: Long,
    @DrawableRes val coverRes: Int,
    val tintColor: Color,
    val secondaryTintColor: Color,
    val isNewRelease: Boolean = false,
    val releaseYear: Int = 2026,
    val lyrics: List<LyricLine>,
    val synthRecipe: SynthRecipe,
    val audioUri: String? = null,
    val customCoverUri: String? = null
) {
    val isLocalDeviceTrack: Boolean get() = !audioUri.isNullOrBlank()
}

data class SongWithStats(
    val song: Song,
    val isLiked: Boolean = false,
    val playCount: Int = 0,
    val isDownloaded: Boolean = false,
    val lastPlayedAt: Long = 0L,
    val lastPositionMs: Long = 0L
)

data class PlaylistUi(
    val id: Long,
    val name: String,
    val description: String,
    val coverUri: String? = null,
    @DrawableRes val defaultCoverRes: Int? = null,
    val songs: List<SongWithStats> = emptyList(),
    val createdAt: Long = 0L
)

data class AlbumInfo(
    val name: String,
    val artist: String,
    val genre: Genre,
    @DrawableRes val coverRes: Int,
    val tintColor: Color,
    val year: Int,
    val songs: List<SongWithStats>,
    val isSaved: Boolean = false
)

data class ArtistInfo(
    val name: String,
    val primaryGenre: Genre,
    @DrawableRes val coverRes: Int,
    val accentColor: Color,
    val monthlyListeners: String,
    val songCount: Int,
    val isFavorite: Boolean = false
)

data class BackgroundConfig(
    val type: AppBackgroundType = AppBackgroundType.GALAXY,
    val solidColorHex: Long = 0xFF0D0B18,
    val gradientIndex: Int = 0,
    val mediaUri: String? = null
)

data class UserProfile(
    val displayName: String = "Oyente Lz",
    val avatarUri: String? = null,
    val totalMinutesListened: Int = 0,
    val totalPlays: Int = 0,
    val topArtist: String = "Aún sin datos",
    val topSong: String = "Reproduce tu primera canción",
    val uniqueSongsHeard: Int = 0
)

data class DiscordConfig(
    val isConnected: Boolean = false,
    val showActivity: Boolean = true,
    val activityMode: DiscordActivityMode = DiscordActivityMode.LISTENING,
    val clientId: String = "",
    val discordUsername: String = ""
)

data class DiscordPresenceSnapshot(
    val isActive: Boolean,
    val headerLabel: String,
    val songTitle: String,
    val artistName: String,
    val albumName: String,
    val isPlaying: Boolean,
    val elapsedMs: Long,
    val totalMs: Long,
    @DrawableRes val coverRes: Int,
    val buttonLabel: String = "Escuchar en Lz Music",
    val buttonUrl: String = "lzmusic://discord/play",
    val rpcJsonPayload: String = ""
)

data class NewReleaseItem(
    val id: String,
    val song: Song,
    val label: String
)

data class AppPreferences(
    val darkMode: Boolean = true,
    val backgroundConfig: BackgroundConfig = BackgroundConfig(),
    val logoStyle: NeonLogoStyle = NeonLogoStyle.PRISM,
    val customLogoUri: String? = null,
    val equalizerPreset: EqualizerPreset = EqualizerPreset.NEON,
    val playbackSpeed: Float = 1.0f,
    val volume: Float = 0.85f,
    val loopMode: LoopMode = LoopMode.ALL,
    val shuffleEnabled: Boolean = false,
    val releaseNotificationsEnabled: Boolean = true,
    val profileName: String = "Oyente Lz",
    val profileAvatarUri: String? = null,
    val totalListenMs: Long = 0L,
    val discordConfig: DiscordConfig = DiscordConfig()
)
