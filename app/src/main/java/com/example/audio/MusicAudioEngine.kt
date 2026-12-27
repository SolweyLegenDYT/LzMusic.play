package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.audiofx.Equalizer
import android.net.Uri
import com.example.data.model.EqualizerPreset
import com.example.data.model.GrooveStyle
import com.example.data.model.Song
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

/**
 * Dual-mode audio engine:
 * 1) Plays real audio files from the user's phone via Android MediaPlayer + real hardware Equalizer.
 * 2) Plays built-in demo songs offline via polyphonic AudioTrack synthesizer.
 * Both support play/pause, seek, volume, speed (0.5x..2x), and EQ presets.
 */
class MusicAudioEngine(
    private val context: Context,
    private val onTrackCompleted: () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var renderJob: Job? = null
    private var pollJob: Job? = null
    private var audioTrack: AudioTrack? = null
    private var mediaPlayer: MediaPlayer? = null
    private var mediaEqualizer: Equalizer? = null

    private val sampleRate = 22_050

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _positionMs = MutableStateFlow(0L)
    val positionMs: StateFlow<Long> = _positionMs.asStateFlow()

    @Volatile private var currentSong: Song? = null
    @Volatile private var playbackSpeed: Float = 1.0f
    @Volatile private var volumeLevel: Float = 0.85f
    @Volatile private var eqPreset: EqualizerPreset = EqualizerPreset.NEON
    @Volatile private var internalPositionMs: Double = 0.0
    @Volatile private var usingMediaPlayer: Boolean = false
    @Volatile private var isMediaPrepared: Boolean = false

    fun loadSong(song: Song, startPositionMs: Long = 0L, autoPlay: Boolean = true) {
        stopActivePlayback()
        currentSong = song
        val startMs = startPositionMs.coerceIn(0L, song.durationMs)
        internalPositionMs = startMs.toDouble()
        _positionMs.value = startMs

        if (!song.audioUri.isNullOrBlank()) {
            usingMediaPlayer = true
            isMediaPrepared = false
            prepareAndStartMediaPlayer(song.audioUri, startMs, autoPlay)
        } else {
            usingMediaPlayer = false
            if (autoPlay) {
                play()
            } else {
                _isPlaying.value = false
            }
        }
    }

    private fun prepareAndStartMediaPlayer(uriString: String, startMs: Long, autoPlay: Boolean) {
        releaseMediaPlayer()
        val mp = MediaPlayer()
        mediaPlayer = mp
        runCatching {
            mp.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            mp.setDataSource(context, Uri.parse(uriString))
            mp.setVolume(volumeLevel, volumeLevel)
            mp.setOnPreparedListener { player ->
                isMediaPrepared = true
                attachEqualizer(player.audioSessionId)
                if (startMs > 0L) runCatching { player.seekTo(startMs.toInt()) }
                applyMediaPlayerSpeed(player, playbackSpeed)
                if (autoPlay) {
                    runCatching { player.start() }
                    _isPlaying.value = true
                    startMediaPolling()
                } else {
                    _isPlaying.value = false
                }
            }
            mp.setOnCompletionListener {
                _isPlaying.value = false
                pollJob?.cancel()
                currentSong?.let { _positionMs.value = it.durationMs }
                onTrackCompleted()
            }
            mp.setOnErrorListener { _, _, _ ->
                _isPlaying.value = false
                isMediaPrepared = false
                pollJob?.cancel()
                true
            }
            mp.prepareAsync()
        }.onFailure {
            _isPlaying.value = false
            isMediaPrepared = false
            releaseMediaPlayer()
        }
    }

    private fun attachEqualizer(audioSessionId: Int) {
        runCatching { mediaEqualizer?.release() }
        mediaEqualizer = runCatching {
            Equalizer(0, audioSessionId).apply {
                enabled = true
                applyEqualizerToHardware(this, eqPreset)
            }
        }.getOrNull()
    }

    private fun applyEqualizerToHardware(eq: Equalizer, preset: EqualizerPreset) {
        runCatching {
            val range = eq.bandLevelRange ?: return
            val minLevel = range[0].toInt()
            val maxLevel = range[1].toInt()
            val numBands = eq.numberOfBands.toInt()
            for (b in 0 until numBands) {
                val presetIdx = if (numBands <= 1) 0 else ((b * (preset.bands.size - 1)) / (numBands - 1))
                val norm = preset.bands[presetIdx.coerceIn(0, preset.bands.lastIndex)]
                val level = if (norm >= 0f) (norm * maxLevel).toInt() else (-norm * minLevel).toInt()
                eq.setBandLevel(b.toShort(), level.coerceIn(minLevel, maxLevel).toShort())
            }
        }
    }

    private fun applyMediaPlayerSpeed(player: MediaPlayer, speed: Float) {
        runCatching {
            val params = player.playbackParams
            params.speed = speed.coerceIn(0.5f, 2.0f)
            if (player.isPlaying) {
                player.playbackParams = params
            } else {
                // On some devices setting playbackParams while paused starts playback; guard it.
                player.playbackParams = params.setSpeed(speed.coerceIn(0.5f, 2.0f))
                if (!_isPlaying.value && player.isPlaying) {
                    player.pause()
                }
            }
        }
    }

    fun play() {
        val song = currentSong ?: return
        if (usingMediaPlayer) {
            val mp = mediaPlayer
            if (mp != null && isMediaPrepared) {
                runCatching {
                    mp.setVolume(volumeLevel, volumeLevel)
                    mp.start()
                    applyMediaPlayerSpeed(mp, playbackSpeed)
                    _isPlaying.value = true
                    startMediaPolling()
                }
            } else if (!song.audioUri.isNullOrBlank()) {
                prepareAndStartMediaPlayer(song.audioUri, _positionMs.value, autoPlay = true)
            }
        } else {
            if (_isPlaying.value && renderJob?.isActive == true) return
            _isPlaying.value = true
            startRenderLoop()
        }
    }

    fun pause() {
        _isPlaying.value = false
        if (usingMediaPlayer) {
            pollJob?.cancel()
            pollJob = null
            runCatching {
                if (isMediaPrepared && mediaPlayer?.isPlaying == true) {
                    mediaPlayer?.pause()
                }
            }
        } else {
            renderJob?.cancel()
            renderJob = null
            runCatching {
                audioTrack?.pause()
                audioTrack?.flush()
            }
        }
    }

    private fun stopActivePlayback() {
        _isPlaying.value = false
        renderJob?.cancel()
        renderJob = null
        pollJob?.cancel()
        pollJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
        }
        releaseMediaPlayer()
    }

    private fun releaseMediaPlayer() {
        isMediaPrepared = false
        runCatching { mediaEqualizer?.release() }
        mediaEqualizer = null
        runCatching {
            mediaPlayer?.stop()
            mediaPlayer?.reset()
            mediaPlayer?.release()
        }
        mediaPlayer = null
    }

    fun seekTo(positionMs: Long) {
        val song = currentSong ?: return
        val clamped = positionMs.coerceIn(0L, song.durationMs)
        internalPositionMs = clamped.toDouble()
        _positionMs.value = clamped
        if (usingMediaPlayer && isMediaPrepared) {
            runCatching { mediaPlayer?.seekTo(clamped.toInt()) }
        }
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed.coerceIn(0.5f, 2.0f)
        if (usingMediaPlayer && isMediaPrepared) {
            mediaPlayer?.let { if (_isPlaying.value) applyMediaPlayerSpeed(it, playbackSpeed) }
        }
    }

    fun setVolume(volume: Float) {
        volumeLevel = volume.coerceIn(0f, 1f)
        if (usingMediaPlayer) {
            runCatching { mediaPlayer?.setVolume(volumeLevel, volumeLevel) }
        }
    }

    fun setEqualizerPreset(preset: EqualizerPreset) {
        eqPreset = preset
        mediaEqualizer?.let { applyEqualizerToHardware(it, preset) }
    }

    private fun startMediaPolling() {
        pollJob?.cancel()
        pollJob = scope.launch {
            while (isActive && _isPlaying.value && usingMediaPlayer) {
                val mp = mediaPlayer
                if (mp != null && isMediaPrepared) {
                    runCatching {
                        val pos = mp.currentPosition.toLong()
                        internalPositionMs = pos.toDouble()
                        _positionMs.value = pos
                    }
                }
                delay(200L)
            }
        }
    }

    private fun startRenderLoop() {
        renderJob?.cancel()
        renderJob = scope.launch {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            ).coerceAtLeast(2048)

            val track = audioTrack ?: runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .setBufferSizeInBytes(minBuf * 2)
                    .build()
            }.getOrNull()?.also { audioTrack = it }

            runCatching { track?.play() }

            val chunkSamples = 1024
            val pcm = ShortArray(chunkSamples)
            val chunkDurationMs = (chunkSamples * 1000.0) / sampleRate
            var lpState = 0.0

            while (isActive && _isPlaying.value && !usingMediaPlayer) {
                val song = currentSong ?: break
                val recipe = song.synthRecipe
                val speed = playbackSpeed
                val vol = volumeLevel
                val eq = eqPreset

                val beatDurSec = 60.0 / (recipe.bpm * speed)
                val barDurSec = beatDurSec * 4.0

                for (i in 0 until chunkSamples) {
                    val tSec = (internalPositionMs + (i * 1000.0 / sampleRate)) / 1000.0
                    val barIndex = (tSec / barDurSec).toInt()
                    val beatInBar = (tSec % barDurSec) / beatDurSec
                    val chord = recipe.chordOffsets[barIndex % recipe.chordOffsets.size]

                    var pad = 0.0
                    val chordEnv = 0.55 + 0.45 * sin((beatInBar / 4.0) * PI).coerceAtLeast(0.0)
                    for (offset in chord) {
                        val freq = midiToHz(recipe.rootMidi + offset)
                        pad += sin(2.0 * PI * freq * tSec) * 0.11
                    }
                    pad *= chordEnv

                    val bassFreq = midiToHz(recipe.rootMidi + chord.first() - 12)
                    val bassEnv = when (recipe.style) {
                        GrooveStyle.REGGAETON_DEMBOW -> exp(-((beatInBar % 1.0) * 3.8))
                        GrooveStyle.ELECTRONIC_PULSE, GrooveStyle.KPOP_SPARKLE -> exp(-((beatInBar % 0.5) * 4.5))
                        else -> 0.85
                    }
                    val bass = sin(2.0 * PI * bassFreq * tSec) * 0.28 * bassEnv

                    val arpStep = (beatInBar * 2.0).toInt() % chord.size
                    val arpLocal = (beatInBar * 2.0) % 1.0
                    val arpFreq = midiToHz(recipe.rootMidi + chord[arpStep] + 12)
                    val arpDecay = when (recipe.style) {
                        GrooveStyle.BALLAD_PIANO, GrooveStyle.LOFI_RHODES -> 3.0
                        GrooveStyle.ROCK_DRIVE -> 5.5
                        else -> 4.2
                    }
                    val arpAmp = when (recipe.style) {
                        GrooveStyle.BALLAD_PIANO -> 0.16
                        GrooveStyle.LOFI_RHODES -> 0.11
                        GrooveStyle.KPOP_SPARKLE -> 0.18
                        else -> 0.14
                    }
                    val arp = (sin(2.0 * PI * arpFreq * tSec) + 0.25 * sin(4.0 * PI * arpFreq * tSec)) *
                        exp(-arpLocal * arpDecay) * arpAmp

                    val kickTrigger = when (recipe.style) {
                        GrooveStyle.LOFI_RHODES, GrooveStyle.BALLAD_PIANO -> (beatInBar % 2.0)
                        else -> (beatInBar % 1.0)
                    }
                    val kickFreq = 52.0 + 75.0 * exp(-kickTrigger * 26.0)
                    val kickAmp = when (recipe.style) {
                        GrooveStyle.BALLAD_PIANO -> 0.04
                        GrooveStyle.LOFI_RHODES -> 0.10
                        GrooveStyle.REGGAETON_DEMBOW -> 0.22
                        else -> 0.16
                    }
                    val kick = sin(2.0 * PI * kickFreq * kickTrigger) * exp(-kickTrigger * 11.0) * kickAmp

                    val lowPart = (bass + kick) * eq.bassGain
                    val midPart = pad * eq.midGain
                    val highPart = arp * eq.trebleGain

                    val raw = (lowPart + midPart + highPart) * vol * 0.72
                    val alpha = when (eq) {
                        EqualizerPreset.CHILL -> 0.22
                        EqualizerPreset.NEON -> 0.58
                        else -> 0.40
                    }
                    lpState += alpha * (raw - lpState)
                    val finalSample = (lpState * 0.65 + raw * 0.35).coerceIn(-0.98, 0.98)
                    pcm[i] = (finalSample * Short.MAX_VALUE).toInt().toShort()
                }

                if (track != null) {
                    runCatching { track.write(pcm, 0, chunkSamples) }
                } else {
                    delay(chunkDurationMs.toLong())
                }

                internalPositionMs += chunkDurationMs * speed
                if (internalPositionMs >= song.durationMs) {
                    internalPositionMs = song.durationMs.toDouble()
                    _positionMs.value = song.durationMs
                    _isPlaying.value = false
                    onTrackCompleted()
                    break
                } else {
                    _positionMs.value = internalPositionMs.toLong()
                }
            }
        }
    }

    private fun midiToHz(midi: Int): Double = 440.0 * 2.0.pow((midi - 69) / 12.0)

    fun release() {
        stopActivePlayback()
        runCatching {
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
        scope.cancel()
    }
}
