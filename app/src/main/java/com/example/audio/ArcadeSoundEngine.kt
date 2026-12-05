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
 * Lightweight procedural arcade sound synthesizer using Android AudioTrack.
 */
class ArcadeSoundEngine {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var isEnabled: Boolean = true

    fun playTakeoff() {
        if (!isEnabled) return
        playSweep(startFreq = 240.0, endFreq = 980.0, durationMs = 260, volume = 0.28f)
    }

    fun playLanding() {
        if (!isEnabled) return
        playSweep(startFreq = 640.0, endFreq = 190.0, durationMs = 200, volume = 0.24f)
    }

    fun playMysteryGift(isLegendary: Boolean) {
        if (!isEnabled) return
        val notes = if (isLegendary) {
            listOf(523.25, 659.25, 783.99, 1046.50, 1318.51)
        } else {
            listOf(440.0, 587.33, 880.0)
        }
        playArpeggio(notes = notes, noteDurationMs = 70, volume = 0.26f)
    }

    fun playComboOverdrive() {
        if (!isEnabled) return
        playArpeggio(
            notes = listOf(587.33, 739.99, 880.0, 1174.66, 1479.98),
            noteDurationMs = 60,
            volume = 0.28f
        )
    }

    fun playBossAlert() {
        if (!isEnabled) return
        playArpeggio(
            notes = listOf(220.0, 185.0, 220.0, 185.0),
            noteDurationMs = 110,
            volume = 0.28f
        )
    }

    fun playBossDefeated() {
        if (!isEnabled) return
        playArpeggio(
            notes = listOf(440.0, 554.37, 659.25, 880.0, 1108.73, 1318.51),
            noteDurationMs = 72,
            volume = 0.30f
        )
    }

    fun playTurbulence() {
        if (!isEnabled) return
        playSweep(startFreq = 310.0, endFreq = 120.0, durationMs = 170, volume = 0.24f)
    }

    fun playZoneShift() {
        if (!isEnabled) return
        playArpeggio(notes = listOf(392.0, 523.25, 659.25), noteDurationMs = 75, volume = 0.22f)
    }

    fun playUpgradeOrClaim() {
        if (!isEnabled) return
        playArpeggio(notes = listOf(523.25, 783.99, 1046.50), noteDurationMs = 65, volume = 0.25f)
    }

    fun playStarPickup() {
        if (!isEnabled) return
        playSweep(startFreq = 820.0, endFreq = 1280.0, durationMs = 85, volume = 0.18f)
    }

    fun playSkyRing() {
        if (!isEnabled) return
        playArpeggio(notes = listOf(660.0, 990.0, 1320.0), noteDurationMs = 55, volume = 0.22f)
    }

    fun playNearMiss() {
        if (!isEnabled) return
        playSweep(startFreq = 520.0, endFreq = 780.0, durationMs = 95, volume = 0.18f)
    }

    fun playShieldBounce() {
        if (!isEnabled) return
        playSweep(startFreq = 320.0, endFreq = 110.0, durationMs = 220, volume = 0.30f)
    }

    fun playCrash() {
        if (!isEnabled) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * 0.32).toInt()
                val samples = ShortArray(count)
                var seed = 1337
                for (i in 0 until count) {
                    val t = i.toDouble() / count
                    val env = exp(-4.8 * t)
                    seed = (seed * 1103515245 + 12345) and 0x7fffffff
                    val noise = ((seed.toDouble() / 0x7fffffff) * 2.0 - 1.0)
                    val rumble = sin(2.0 * PI * (110.0 - 60.0 * t) * i / sampleRate)
                    val mixed = (noise * 0.55 + rumble * 0.45) * env * 0.35
                    samples[i] = (mixed * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playPcm(samples, sampleRate)
            }
        }
    }

    private fun playSweep(startFreq: Double, endFreq: Double, durationMs: Int, volume: Float) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val count = (sampleRate * durationMs / 1000.0).toInt().coerceAtLeast(1)
                val samples = ShortArray(count)
                var phase = 0.0
                for (i in 0 until count) {
                    val progress = i.toDouble() / count
                    val freq = startFreq + (endFreq - startFreq) * progress
                    val attack = (progress / 0.08).coerceAtMost(1.0)
                    val decay = ((1.0 - progress) / 0.25).coerceAtMost(1.0)
                    val env = attack * decay
                    phase += 2.0 * PI * freq / sampleRate
                    val wave = sin(phase) * 0.75 + sin(phase * 2.0) * 0.25
                    samples[i] = (wave * env * volume * Short.MAX_VALUE)
                        .toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        .toShort()
                }
                playPcm(samples, sampleRate)
            }
        }
    }

    private fun playArpeggio(notes: List<Double>, noteDurationMs: Int, volume: Float) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val perNote = (sampleRate * noteDurationMs / 1000.0).toInt().coerceAtLeast(1)
                val samples = ShortArray(perNote * notes.size)
                notes.forEachIndexed { idx, freq ->
                    for (i in 0 until perNote) {
                        val p = i.toDouble() / perNote
                        val env = (p / 0.1).coerceAtMost(1.0) * exp(-2.2 * p)
                        val wave = sin(2.0 * PI * freq * i / sampleRate) * 0.8 +
                            sin(2.0 * PI * freq * 1.5 * i / sampleRate) * 0.2
                        samples[idx * perNote + i] = (wave * env * volume * Short.MAX_VALUE)
                            .toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                            .toShort()
                    }
                }
                playPcm(samples, sampleRate)
            }
        }
    }

    private fun playPcm(samples: ShortArray, sampleRate: Int) {
        val byteLen = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(byteLen)

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        val waitMs = (samples.size * 1000L / sampleRate) + 45L
        Thread.sleep(waitMs)
        track.stop()
        track.release()
    }
}
