package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Procedural 120-BPM retro-futuristic synthwave music loop using AudioTrack MODE_STATIC.
 * Synthesizes an 8-second seamless 4-bar chord progression (A minor -> F -> C -> G)
 * with pulsing driving bass, warm pad harmonics, and sparkling arcade lead arpeggios.
 */
class SynthwaveMusicPlayer {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val lock = Any()

    @Volatile
    private var track: AudioTrack? = null

    @Volatile
    private var cachedPcm: ShortArray? = null

    @Volatile
    private var isPlaying = false

    fun startLoop() {
        scope.launch {
            synchronized(lock) {
                if (isPlaying) return@synchronized
                runCatching {
                    val sampleRate = 22050
                    val pcm = cachedPcm ?: synthesizeLoop(sampleRate).also { cachedPcm = it }
                    val t = track ?: createStaticLoopTrack(pcm, sampleRate).also { track = it }
                    t.play()
                    isPlaying = true
                }
            }
        }
    }

    fun pauseLoop() {
        scope.launch {
            synchronized(lock) {
                if (!isPlaying) return@synchronized
                runCatching {
                    track?.pause()
                }
                isPlaying = false
            }
        }
    }

    fun release() {
        scope.launch {
            synchronized(lock) {
                isPlaying = false
                runCatching {
                    track?.stop()
                    track?.release()
                }
                track = null
            }
        }
    }

    private fun createStaticLoopTrack(pcm: ShortArray, sampleRate: Int): AudioTrack {
        val byteLen = pcm.size * 2
        val t = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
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
            .setBufferSizeInBytes(byteLen)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        t.write(pcm, 0, pcm.size)
        t.setLoopPoints(0, pcm.size, -1)
        return t
    }

    private fun synthesizeLoop(sampleRate: Int): ShortArray {
        // 120 BPM => 0.5s per beat, 16 beats = 8.0 seconds exact seamless loop
        val durationSec = 8.0
        val totalSamples = (sampleRate * durationSec).toInt()
        val samples = ShortArray(totalSamples)

        // 4 bars: Am, F, C, G
        val bassRoots = doubleArrayOf(110.0, 87.31, 130.81, 98.0)
        val arpChords = arrayOf(
            doubleArrayOf(440.0, 523.25, 659.25, 880.0),
            doubleArrayOf(349.23, 440.0, 523.25, 698.46),
            doubleArrayOf(523.25, 659.25, 783.99, 1046.50),
            doubleArrayOf(392.0, 493.88, 587.33, 783.99)
        )

        val stepSec = 0.125 // 16th note at 120 BPM
        for (i in 0 until totalSamples) {
            val t = i.toDouble() / sampleRate
            val barIdx = ((t / 2.0).toInt()).coerceIn(0, 3)
            val stepIdx = (t / stepSec).toInt()
            val stepPos = (t % stepSec) / stepSec
            val beatPos = (t % 0.5) / 0.5

            // 1. Driving 16th-note synthwave bassline (saw-like harmonic blend)
            val bassFreq = bassRoots[barIdx] * (if (stepIdx % 4 == 2) 2.0 else 1.0)
            val bassEnv = exp(-4.2 * stepPos)
            val bassPhase = 2.0 * PI * bassFreq * t
            val bassWave = (sin(bassPhase) + 0.45 * sin(bassPhase * 2.0) + 0.22 * sin(bassPhase * 3.0)) * bassEnv * 0.20

            // 2. Retro punchy four-on-the-floor kick drum
            val kickEnv = exp(-14.0 * beatPos)
            val kickFreq = 55.0 + 95.0 * exp(-22.0 * beatPos)
            val kickWave = sin(2.0 * PI * kickFreq * beatPos * 0.5) * kickEnv * 0.22

            // 3. Sparkling synthwave arpeggio lead
            val chord = arpChords[barIdx]
            val arpFreq = chord[stepIdx % chord.size]
            val arpEnv = exp(-5.5 * stepPos) * (if (stepIdx % 2 == 0) 1.0 else 0.65)
            val arpPhase = 2.0 * PI * arpFreq * t
            val arpWave = (sin(arpPhase) * 0.7 + sin(arpPhase * 2.0) * 0.25) * arpEnv * 0.11

            // 4. Warm twilight synth pad
            val padFreq = bassRoots[barIdx] * 2.0
            val padWave = (sin(2.0 * PI * padFreq * t) + 0.5 * sin(2.0 * PI * padFreq * 1.5 * t)) * 0.055

            val mixed = (bassWave + kickWave + arpWave + padWave).coerceIn(-0.95, 0.95)
            samples[i] = (mixed * Short.MAX_VALUE * 0.72).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return samples
    }
}
