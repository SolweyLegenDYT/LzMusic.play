package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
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
 * Offline polyphonic music synthesizer backed by Android AudioTrack.
 * Generates lush, genre-tailored chord progressions, warm bass, sparkle arpeggios,
 * and subtle rhythmic grooves with real-time volume, speed (0.5x..2x), seeking,
 * and EQ DSP filtering.
 */
class MusicAudioEngine(
    private val onTrackCompleted: () -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var renderJob: Job? = null
    private var audioTrack: AudioTrack? = null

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

    fun loadSong(song: Song, startPositionMs: Long = 0L, autoPlay: Boolean = true) {
        currentSong = song
        internalPositionMs = startPositionMs.coerceIn(0L, song.durationMs).toDouble()
        _positionMs.value = internalPositionMs.toLong()
        if (autoPlay) {
            play()
        } else {
            pause()
        }
    }

    fun play() {
        if (currentSong == null) return
        if (_isPlaying.value && renderJob?.isActive == true) return
        _isPlaying.value = true
        startRenderLoop()
    }

    fun pause() {
        _isPlaying.value = false
        renderJob?.cancel()
        renderJob = null
        runCatching {
            audioTrack?.pause()
            audioTrack?.flush()
        }
    }

    fun seekTo(positionMs: Long) {
        val song = currentSong ?: return
        val clamped = positionMs.coerceIn(0L, song.durationMs)
        internalPositionMs = clamped.toDouble()
        _positionMs.value = clamped
    }

    fun setSpeed(speed: Float) {
        playbackSpeed = speed.coerceIn(0.5f, 2.0f)
    }

    fun setVolume(volume: Float) {
        volumeLevel = volume.coerceIn(0f, 1f)
    }

    fun setEqualizerPreset(preset: EqualizerPreset) {
        eqPreset = preset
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

            // Simple 1-pole low-pass / high-pass states for EQ shaping
            var lpState = 0.0

            while (isActive && _isPlaying.value) {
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

                    // Warm pad chord
                    var pad = 0.0
                    val chordEnv = 0.55 + 0.45 * sin((beatInBar / 4.0) * PI).coerceAtLeast(0.0)
                    for (offset in chord) {
                        val freq = midiToHz(recipe.rootMidi + offset)
                        pad += sin(2.0 * PI * freq * tSec) * 0.11
                    }
                    pad *= chordEnv

                    // Soft bass
                    val bassFreq = midiToHz(recipe.rootMidi + chord.first() - 12)
                    val bassEnv = when (recipe.style) {
                        GrooveStyle.REGGAETON_DEMBOW -> exp(-((beatInBar % 1.0) * 3.8))
                        GrooveStyle.ELECTRONIC_PULSE, GrooveStyle.KPOP_SPARKLE -> exp(-((beatInBar % 0.5) * 4.5))
                        else -> 0.85
                    }
                    val bass = sin(2.0 * PI * bassFreq * tSec) * 0.28 * bassEnv

                    // Melodic shimmer / arpeggio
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

                    // Gentle soft kick pulse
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

                    // Combine & apply real EQ bass/mid/treble balance
                    val lowPart = (bass + kick) * eq.bassGain
                    val midPart = pad * eq.midGain
                    val highPart = arp * eq.trebleGain

                    val raw = (lowPart + midPart + highPart) * vol * 0.72
                    // Subtle smoothing filter for silky warm sound (no harsh digital edge)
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
        _isPlaying.value = false
        renderJob?.cancel()
        renderJob = null
        runCatching {
            audioTrack?.stop()
            audioTrack?.release()
        }
        audioTrack = null
        scope.cancel()
    }
}
