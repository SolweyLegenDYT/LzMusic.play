package com.example.audio

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.model.DiscordActivityMode
import com.example.data.model.DiscordConfig
import com.example.data.model.DiscordPresenceSnapshot
import com.example.data.model.Song

/**
 * Builds real-time Discord Rich Presence payloads (`SET_ACTIVITY`) and handles
 * deep-link/OAuth2 launches into Discord on Android.
 *
 * Note: Desktop `discord-rpc` named pipes and "Game Activity" process detection are
 * desktop-only APIs not available to third-party apps on Android OS. This manager
 * pairs real Android MediaSession broadcasting with live RPC JSON generation so a
 * desktop RPC bridge or Discord Developer app can mirror Lz Music in real time.
 */
object DiscordPresenceManager {

    fun buildSnapshot(
        config: DiscordConfig,
        song: Song?,
        isPlaying: Boolean,
        elapsedMs: Long
    ): DiscordPresenceSnapshot {
        val active = config.isConnected && config.showActivity && song != null && isPlaying
        val nowSec = System.currentTimeMillis() / 1000L
        val startTimestamp = nowSec - (elapsedMs / 1000L)
        val endTimestamp = if (song != null) startTimestamp + (song.durationMs / 1000L) else nowSec

        val header = config.activityMode.prefix
        val stateLine = if (song != null) {
            val icon = if (isPlaying) "▶️ Reproduciendo" else "⏸️ Pausado"
            "$icon · ${song.artist}"
        } else {
            "Sin canción activa"
        }

        val largeImageKey = when (song?.id) {
            null -> "lz_cover_default"
            else -> "cover_${song.id.take(24)}"
        }
        val deepLinkUrl = if (song != null) "lzmusic://discord/play/${song.id}" else "lzmusic://discord/home"
        val appId = config.clientId.trim().ifEmpty { "TU_DISCORD_CLIENT_ID" }
        val activityType = if (config.activityMode == DiscordActivityMode.LISTENING) 2 else 0

        val json = if (song != null && config.isConnected && config.showActivity && isPlaying) {
            """
            {
              "cmd": "SET_ACTIVITY",
              "args": {
                "pid": 1,
                "client_id": "$appId",
                "activity": {
                  "type": $activityType,
                  "name": "Lz Music",
                  "details": "${escapeJson(song.title)}",
                  "state": "${escapeJson(stateLine)}",
                  "timestamps": {
                    "start": $startTimestamp,
                    "end": $endTimestamp
                  },
                  "assets": {
                    "large_image": "$largeImageKey",
                    "large_text": "${escapeJson(song.album)}",
                    "small_image": "lz_music_logo",
                    "small_text": "Lz Music"
                  },
                  "buttons": [
                    {
                      "label": "Escuchar en Lz Music",
                      "url": "$deepLinkUrl"
                    }
                  ]
                }
              }
            }
            """.trimIndent()
        } else {
            """
            {
              "cmd": "SET_ACTIVITY",
              "args": {
                "pid": 1,
                "activity": null
              }
            }
            """.trimIndent()
        }

        return DiscordPresenceSnapshot(
            isActive = active,
            headerLabel = header,
            songTitle = song?.title ?: "Lz Music",
            artistName = song?.artist ?: "Sin reproducción",
            albumName = song?.album ?: "",
            isPlaying = isPlaying,
            elapsedMs = elapsedMs,
            totalMs = song?.durationMs ?: 0L,
            coverRes = song?.coverRes ?: com.example.R.drawable.img_cover_neon_pulse,
            buttonLabel = "Escuchar en Lz Music",
            buttonUrl = deepLinkUrl,
            rpcJsonPayload = json
        )
    }

    fun buildOAuthUrl(clientId: String): String {
        val cleanId = clientId.trim()
        val redirect = Uri.encode("lzmusic://discord/callback")
        return "https://discord.com/oauth2/authorize?client_id=$cleanId&redirect_uri=$redirect&response_type=token&scope=identify%20rpc"
    }

    fun openDiscordAppOrWeb(context: Context, clientId: String): Boolean {
        return runCatching {
            val url = if (clientId.trim().isNotEmpty()) {
                buildOAuthUrl(clientId)
            } else {
                "https://discord.com/app"
            }
            val launchIntent = if (clientId.trim().isEmpty()) {
                context.packageManager.getLaunchIntentForPackage("com.discord")
                    ?: Intent(Intent.ACTION_VIEW, Uri.parse(url))
            } else {
                Intent(Intent.ACTION_VIEW, Uri.parse(url))
            }
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(launchIntent)
            true
        }.getOrDefault(false)
    }

    private fun escapeJson(value: String): String =
        value.replace("\\", "\\\\").replace("\"", "\\\"")
}
