package com.example.audio

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.model.Song

class MediaSessionController(private val context: Context) {
    private val mediaSession: MediaSession = MediaSession(context, "LzMusicSession").apply {
        isActive = false
    }

    companion object {
        const val CHANNEL_RELEASES = "lz_music_releases"
        const val CHANNEL_PLAYBACK = "lz_music_playback"
        const val NOTIF_ID_PLAYBACK = 1001
        const val NOTIF_ID_RELEASE = 2001
    }

    init {
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val releases = NotificationChannel(
                CHANNEL_RELEASES,
                context.getString(R.string.notification_channel_releases),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_releases_desc)
            }
            val playback = NotificationChannel(
                CHANNEL_PLAYBACK,
                context.getString(R.string.notification_channel_playback),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = context.getString(R.string.notification_channel_playback_desc)
                setShowBadge(false)
            }
            manager.createNotificationChannel(releases)
            manager.createNotificationChannel(playback)
        }
    }

    fun updatePlayback(song: Song, isPlaying: Boolean, positionMs: Long, speed: Float) {
        val art = runCatching {
            if (!song.customCoverUri.isNullOrBlank()) {
                context.contentResolver.openInputStream(android.net.Uri.parse(song.customCoverUri))?.use {
                    BitmapFactory.decodeStream(it)
                }
            } else null
        }.getOrNull() ?: runCatching {
            BitmapFactory.decodeResource(context.resources, song.coverRes)
        }.getOrNull()

        val metadataBuilder = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, song.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, song.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, song.album)
            .putLong(MediaMetadata.METADATA_KEY_DURATION, song.durationMs)
        if (art != null) {
            metadataBuilder.putBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART, art)
        }
        mediaSession.setMetadata(metadataBuilder.build())

        val state = if (isPlaying) PlaybackState.STATE_PLAYING else PlaybackState.STATE_PAUSED
        mediaSession.setPlaybackState(
            PlaybackState.Builder()
                .setActions(
                    PlaybackState.ACTION_PLAY or
                        PlaybackState.ACTION_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or
                        PlaybackState.ACTION_SKIP_TO_PREVIOUS or
                        PlaybackState.ACTION_SEEK_TO
                )
                .setState(state, positionMs, if (isPlaying) speed else 0f)
                .build()
        )
        mediaSession.isActive = isPlaying

        if (canPostNotifications()) {
            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                0,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val statusText = if (isPlaying) "▶️ Reproduciendo · ${song.artist}" else "⏸️ Pausado · ${song.artist}"
            val notif = NotificationCompat.Builder(context, CHANNEL_PLAYBACK)
                .setSmallIcon(R.drawable.ic_launcher_art)
                .setContentTitle(song.title)
                .setContentText(statusText)
                .setLargeIcon(art)
                .setContentIntent(pending)
                .setOngoing(isPlaying)
                .setOnlyAlertOnce(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .build()
            runCatching { NotificationManagerCompat.from(context).notify(NOTIF_ID_PLAYBACK, notif) }
        }
    }

    fun sendNewReleaseNotification(song: Song): Boolean {
        if (!canPostNotifications()) return false
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra("play_song_id", song.id)
        }
        val pending = PendingIntent.getActivity(
            context,
            song.id.hashCode(),
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notif = NotificationCompat.Builder(context, CHANNEL_RELEASES)
            .setSmallIcon(R.drawable.ic_launcher_art)
            .setContentTitle("Nuevo lanzamiento en Lz Music")
            .setContentText("${song.title} — ${song.artist} (${song.genre.label})")
            .setContentIntent(pending)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(NOTIF_ID_RELEASE, notif) }
        return true
    }

    fun clearPlaybackNotification() {
        mediaSession.isActive = false
        runCatching { NotificationManagerCompat.from(context).cancel(NOTIF_ID_PLAYBACK) }
    }

    fun canPostNotifications(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun release() {
        clearPlaybackNotification()
        mediaSession.release()
    }
}
