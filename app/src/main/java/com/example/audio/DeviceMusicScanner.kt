package com.example.audio

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.LocalTrackEntity
import com.example.data.model.Genre
import com.example.data.model.GrooveStyle
import com.example.data.model.LyricLine
import com.example.data.model.Song
import com.example.data.model.SynthRecipe
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.abs

object DeviceMusicScanner {

    private val neonTints = listOf(
        Color(0xFFFF7EB6),
        Color(0xFFB794FF),
        Color(0xFF69C0FF),
        Color(0xFF6EF2BE),
        Color(0xFFFFE28A),
        Color(0xFFFFAB76)
    )

    private val fallbackCovers = listOf(
        R.drawable.img_cover_neon_pulse,
        R.drawable.img_cover_lunar_drift,
        R.drawable.img_cover_solar_bloom
    )

    fun requiredAudioPermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun hasAudioPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            requiredAudioPermission()
        ) == PackageManager.PERMISSION_GRANTED
    }

    suspend fun scanDeviceMusic(context: Context): List<Song> = withContext(Dispatchers.IO) {
        if (!hasAudioPermission(context)) return@withContext emptyList()

        val results = mutableListOf<Song>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.YEAR
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 5000"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(collection, projection, selection, null, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val yearCol = cursor.getColumnIndex(MediaStore.Audio.Media.YEAR)

                var index = 0
                while (cursor.moveToNext()) {
                    val mediaId = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol)?.takeIf { it.isNotBlank() } ?: "Audio sin título"
                    val rawArtist = cursor.getString(artistCol)
                    val artist = if (rawArtist.isNullOrBlank() || rawArtist == "<unknown>") {
                        "Artista desconocido"
                    } else rawArtist
                    val rawAlbum = cursor.getString(albumCol)
                    val album = if (rawAlbum.isNullOrBlank() || rawAlbum == "<unknown>") {
                        "Música del celular"
                    } else rawAlbum
                    val durationMs = cursor.getLong(durationCol).coerceAtLeast(1_000L)
                    val albumId = cursor.getLong(albumIdCol)
                    val year = if (yearCol >= 0) cursor.getInt(yearCol).takeIf { it > 1900 } ?: 2026 else 2026

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        mediaId
                    )
                    val albumArtUri = if (albumId > 0L) {
                        ContentUris.withAppendedId(
                            Uri.parse("content://media/external/audio/albumart"),
                            albumId
                        ).toString()
                    } else null

                    val tint = neonTints[index % neonTints.size]
                    val secondTint = neonTints[(index + 2) % neonTints.size]
                    val coverRes = fallbackCovers[index % fallbackCovers.size]
                    index++

                    results.add(
                        Song(
                            id = "device_$mediaId",
                            title = title,
                            artist = artist,
                            album = album,
                            genre = Genre.POP,
                            durationMs = durationMs,
                            coverRes = coverRes,
                            tintColor = tint,
                            secondaryTintColor = secondTint,
                            releaseYear = year,
                            lyrics = listOf(
                                LyricLine(0L, "Archivo local de tu celular"),
                                LyricLine(durationMs / 2, "$title — $artist")
                            ),
                            synthRecipe = defaultRecipe(),
                            audioUri = contentUri.toString(),
                            customCoverUri = albumArtUri
                        )
                    )
                }
            }
        }
        results
    }

    suspend fun importAudioUri(context: Context, uri: Uri): LocalTrackEntity? = withContext(Dispatchers.IO) {
        runCatching {
            val id = "import_${abs(uri.toString().hashCode())}"
            var title: String? = null
            var artist: String? = null
            var album: String? = null
            var durationMs = 180_000L
            var coverPath: String? = null

            val retriever = MediaMetadataRetriever()
            try {
                retriever.setDataSource(context, uri)
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    ?.toLongOrNull()?.let { if (it > 0L) durationMs = it }

                val picBytes = retriever.embeddedPicture
                if (picBytes != null && picBytes.isNotEmpty()) {
                    val dir = File(context.filesDir, "local_covers").apply { mkdirs() }
                    val file = File(dir, "$id.jpg")
                    file.writeBytes(picBytes)
                    coverPath = Uri.fromFile(file).toString()
                }
            } finally {
                runCatching { retriever.release() }
            }

            if (title.isNullOrBlank()) {
                context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val name = cursor.getString(0)
                        title = name?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
                    }
                }
            }

            LocalTrackEntity(
                id = id,
                title = title?.takeIf { it.isNotBlank() } ?: "Audio importado",
                artist = artist?.takeIf { it.isNotBlank() } ?: "Archivo local",
                album = album?.takeIf { it.isNotBlank() } ?: "Importados",
                durationMs = durationMs,
                audioUri = uri.toString(),
                coverUri = coverPath
            )
        }.getOrNull()
    }

    fun LocalTrackEntity.toSong(): Song {
        val hash = abs(id.hashCode())
        return Song(
            id = id,
            title = title,
            artist = artist,
            album = album,
            genre = Genre.POP,
            durationMs = durationMs.coerceAtLeast(1_000L),
            coverRes = fallbackCovers[hash % fallbackCovers.size],
            tintColor = neonTints[hash % neonTints.size],
            secondaryTintColor = neonTints[(hash + 2) % neonTints.size],
            releaseYear = 2026,
            lyrics = listOf(
                LyricLine(0L, "Archivo importado de tu celular"),
                LyricLine((durationMs / 2).coerceAtLeast(1_000L), "$title — $artist")
            ),
            synthRecipe = defaultRecipe(),
            audioUri = audioUri,
            customCoverUri = coverUri
        )
    }

    private fun defaultRecipe(): SynthRecipe = SynthRecipe(
        bpm = 110,
        rootMidi = 60,
        chordOffsets = listOf(listOf(0, 4, 7, 11)),
        style = GrooveStyle.POP_SHIMMER
    )
}
