package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppBackgroundType
import com.example.data.model.AppPreferences
import com.example.data.model.BackgroundConfig
import com.example.data.model.DiscordActivityMode
import com.example.data.model.DiscordConfig
import com.example.data.model.EqualizerPreset
import com.example.data.model.LoopMode
import com.example.data.model.NeonLogoStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lzDataStore: DataStore<Preferences> by preferencesDataStore(name = "lz_music_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val BG_TYPE = stringPreferencesKey("bg_type")
        val BG_SOLID_COLOR = longPreferencesKey("bg_solid_color")
        val BG_GRADIENT_INDEX = intPreferencesKey("bg_gradient_index")
        val BG_MEDIA_URI = stringPreferencesKey("bg_media_uri")
        val LOGO_STYLE = stringPreferencesKey("logo_style")
        val CUSTOM_LOGO_URI = stringPreferencesKey("custom_logo_uri")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val SPEED = floatPreferencesKey("playback_speed")
        val VOLUME = floatPreferencesKey("volume")
        val LOOP_MODE = stringPreferencesKey("loop_mode")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val NOTIFICATIONS = booleanPreferencesKey("release_notifications")
        val PROFILE_NAME = stringPreferencesKey("profile_name")
        val PROFILE_AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
        val TOTAL_LISTEN_MS = longPreferencesKey("total_listen_ms")
        val DISCORD_CONNECTED = booleanPreferencesKey("discord_connected")
        val DISCORD_SHOW_ACTIVITY = booleanPreferencesKey("discord_show_activity")
        val DISCORD_MODE = stringPreferencesKey("discord_mode")
        val DISCORD_CLIENT_ID = stringPreferencesKey("discord_client_id")
        val DISCORD_USERNAME = stringPreferencesKey("discord_username")
    }

    val preferencesFlow: Flow<AppPreferences> = context.lzDataStore.data.map { p ->
        val bgType = runCatching {
            AppBackgroundType.valueOf(p[Keys.BG_TYPE] ?: AppBackgroundType.GALAXY.name)
        }.getOrDefault(AppBackgroundType.GALAXY)
        val logoStyle = runCatching {
            NeonLogoStyle.valueOf(p[Keys.LOGO_STYLE] ?: NeonLogoStyle.PRISM.name)
        }.getOrDefault(NeonLogoStyle.PRISM)
        val eqPreset = runCatching {
            EqualizerPreset.valueOf(p[Keys.EQ_PRESET] ?: EqualizerPreset.NEON.name)
        }.getOrDefault(EqualizerPreset.NEON)
        val loopMode = runCatching {
            LoopMode.valueOf(p[Keys.LOOP_MODE] ?: LoopMode.ALL.name)
        }.getOrDefault(LoopMode.ALL)
        val discordMode = runCatching {
            DiscordActivityMode.valueOf(p[Keys.DISCORD_MODE] ?: DiscordActivityMode.LISTENING.name)
        }.getOrDefault(DiscordActivityMode.LISTENING)

        AppPreferences(
            darkMode = p[Keys.DARK_MODE] ?: true,
            backgroundConfig = BackgroundConfig(
                type = bgType,
                solidColorHex = p[Keys.BG_SOLID_COLOR] ?: 0xFF0D0B18,
                gradientIndex = p[Keys.BG_GRADIENT_INDEX] ?: 0,
                mediaUri = p[Keys.BG_MEDIA_URI]
            ),
            logoStyle = logoStyle,
            customLogoUri = p[Keys.CUSTOM_LOGO_URI],
            equalizerPreset = eqPreset,
            playbackSpeed = p[Keys.SPEED] ?: 1.0f,
            volume = p[Keys.VOLUME] ?: 0.85f,
            loopMode = loopMode,
            shuffleEnabled = p[Keys.SHUFFLE] ?: false,
            releaseNotificationsEnabled = p[Keys.NOTIFICATIONS] ?: true,
            profileName = p[Keys.PROFILE_NAME] ?: "Oyente Lz",
            profileAvatarUri = p[Keys.PROFILE_AVATAR_URI],
            totalListenMs = p[Keys.TOTAL_LISTEN_MS] ?: 0L,
            discordConfig = DiscordConfig(
                isConnected = p[Keys.DISCORD_CONNECTED] ?: false,
                showActivity = p[Keys.DISCORD_SHOW_ACTIVITY] ?: true,
                activityMode = discordMode,
                clientId = p[Keys.DISCORD_CLIENT_ID] ?: "",
                discordUsername = p[Keys.DISCORD_USERNAME] ?: ""
            )
        )
    }

    suspend fun setDarkMode(dark: Boolean) = context.lzDataStore.edit { it[Keys.DARK_MODE] = dark }

    suspend fun setBackgroundConfig(config: BackgroundConfig) = context.lzDataStore.edit {
        it[Keys.BG_TYPE] = config.type.name
        it[Keys.BG_SOLID_COLOR] = config.solidColorHex
        it[Keys.BG_GRADIENT_INDEX] = config.gradientIndex
        if (config.mediaUri != null) {
            it[Keys.BG_MEDIA_URI] = config.mediaUri
        } else {
            it.remove(Keys.BG_MEDIA_URI)
        }
    }

    suspend fun setLogoStyle(style: NeonLogoStyle, customUri: String? = null) = context.lzDataStore.edit {
        it[Keys.LOGO_STYLE] = style.name
        if (customUri != null) {
            it[Keys.CUSTOM_LOGO_URI] = customUri
        }
    }

    suspend fun setEqualizerPreset(preset: EqualizerPreset) = context.lzDataStore.edit {
        it[Keys.EQ_PRESET] = preset.name
    }

    suspend fun setSpeed(speed: Float) = context.lzDataStore.edit {
        it[Keys.SPEED] = speed
    }

    suspend fun setVolume(volume: Float) = context.lzDataStore.edit {
        it[Keys.VOLUME] = volume.coerceIn(0f, 1f)
    }

    suspend fun setLoopMode(mode: LoopMode) = context.lzDataStore.edit {
        it[Keys.LOOP_MODE] = mode.name
    }

    suspend fun setShuffle(enabled: Boolean) = context.lzDataStore.edit {
        it[Keys.SHUFFLE] = enabled
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) = context.lzDataStore.edit {
        it[Keys.NOTIFICATIONS] = enabled
    }

    suspend fun setProfile(name: String, avatarUri: String? = null, clearAvatar: Boolean = false) =
        context.lzDataStore.edit {
            it[Keys.PROFILE_NAME] = name.trim().ifEmpty { "Oyente Lz" }
            if (clearAvatar) {
                it.remove(Keys.PROFILE_AVATAR_URI)
            } else if (avatarUri != null) {
                it[Keys.PROFILE_AVATAR_URI] = avatarUri
            }
        }

    suspend fun addListenTime(deltaMs: Long) = context.lzDataStore.edit {
        val current = it[Keys.TOTAL_LISTEN_MS] ?: 0L
        it[Keys.TOTAL_LISTEN_MS] = current + deltaMs.coerceAtLeast(0L)
    }

    suspend fun setDiscordConfig(config: DiscordConfig) = context.lzDataStore.edit {
        it[Keys.DISCORD_CONNECTED] = config.isConnected
        it[Keys.DISCORD_SHOW_ACTIVITY] = config.showActivity
        it[Keys.DISCORD_MODE] = config.activityMode.name
        it[Keys.DISCORD_CLIENT_ID] = config.clientId
        it[Keys.DISCORD_USERNAME] = config.discordUsername
    }
}
