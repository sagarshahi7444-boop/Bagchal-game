package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/**
 * Lightweight procedural acoustic synthesizer producing warm wooden clacks,
 * brass chimes, trapped gongs, and singing-bowl victory chords with zero audio asset bloat.
 */
class SoundEffectsManager(private val context: Context) {

    enum class Effect {
        TAP,
        PLACE_GOAT,
        MOVE_PIECE,
        CAPTURE_GOAT,
        TIGER_TRAPPED,
        UNDO,
        HINT,
        VICTORY_TIGER,
        VICTORY_GOAT,
        DRAW,
    }

    private val sampleRate = 22_050
    private val executor = Executors.newSingleThreadExecutor()
    private val pcmCache = HashMap<Effect, ShortArray>()

    @Volatile
    var soundEnabled: Boolean = true

    @Volatile
    var hapticsEnabled: Boolean = true

    private val vibrator: Vibrator? = runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(VibratorManager::class.java)
            vm?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }.getOrNull()

    init {
        // Pre-bake PCM waveforms off the UI thread so first tap is instantaneous.
        executor.execute {
            Effect.entries.forEach { effect ->
                pcmCache[effect] = synthesize(effect)
            }
        }
    }

    fun play(effect: Effect) {
        if (hapticsEnabled) triggerHaptic(effect)
        if (!soundEnabled) return
        executor.execute {
            val samples = pcmCache[effect] ?: synthesize(effect).also { pcmCache[effect] = it }
            playPcm(samples)
        }
    }

    fun release() {
        executor.shutdownNow()
    }

    private fun triggerHaptic(effect: Effect) {
        val vib = vibrator ?: return
        if (!vib.hasVibrator()) return
        runCatching {
            when (effect) {
                Effect.TAP, Effect.UNDO, Effect.HINT -> {
                    vib.vibrate(VibrationEffect.createOneShot(18L, 70))
                }
                Effect.PLACE_GOAT, Effect.MOVE_PIECE -> {
                    vib.vibrate(VibrationEffect.createOneShot(28L, 120))
                }
                Effect.CAPTURE_GOAT -> {
                    val timings = longArrayOf(0L, 45L, 40L, 70L)
                    val amps = intArrayOf(0, 220, 0, 255)
                    vib.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
                }
                Effect.TIGER_TRAPPED -> {
                    vib.vibrate(VibrationEffect.createOneShot(55L, 180))
                }
                Effect.VICTORY_TIGER, Effect.VICTORY_GOAT, Effect.DRAW -> {
                    val timings = longArrayOf(0L, 50L, 50L, 80L, 60L, 120L)
                    val amps = intArrayOf(0, 160, 0, 210, 0, 255)
                    vib.vibrate(VibrationEffect.createWaveform(timings, amps, -1))
                }
            }
        }
    }

    private fun playPcm(samples: ShortArray) {
        val byteSize = samples.size * 2
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val bufferSize = maxOf(byteSize, minBuf.coerceAtLeast(1024))
        var track: AudioTrack? = null
        try {
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(bufferSize)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val durationMs = (samples.size * 1000L / sampleRate) + 45L
            Thread.sleep(durationMs)
        } catch (_: Throwable) {
            // Gracefully ignore audio errors on headless/muted environments.
        } finally {
            runCatching {
                track?.stop()
                track?.release()
            }
        }
    }

    private fun synthesize(effect: Effect): ShortArray = when (effect) {
        Effect.TAP -> renderWoodClick(durationMs = 55, baseFreq = 620.0, decay = 48.0, volume = 0.25)
        Effect.UNDO -> renderWoodClick(durationMs = 80, baseFreq = 410.0, decay = 32.0, volume = 0.28)
        Effect.PLACE_GOAT -> renderStoneClack(durationMs = 120, baseFreq = 480.0, overtone = 980.0, volume = 0.42)
        Effect.MOVE_PIECE -> renderWoodSlide(durationMs = 140, startFreq = 260.0, endFreq = 350.0, volume = 0.36)
        Effect.CAPTURE_GOAT -> renderCaptureImpact(durationMs = 340)
        Effect.TIGER_TRAPPED -> renderBellChime(durationMs = 380, freqs = doubleArrayOf(523.25, 659.25), volume = 0.30)
        Effect.HINT -> renderBellChime(durationMs = 260, freqs = doubleArrayOf(783.99, 1046.50), volume = 0.22)
        Effect.VICTORY_TIGER -> renderSingingBowlChord(durationMs = 900, freqs = doubleArrayOf(220.0, 277.18, 329.63, 440.0))
        Effect.VICTORY_GOAT -> renderSingingBowlChord(durationMs = 900, freqs = doubleArrayOf(261.63, 329.63, 392.0, 523.25))
        Effect.DRAW -> renderSingingBowlChord(durationMs = 700, freqs = doubleArrayOf(261.63, 349.23, 392.0))
    }

    private fun renderWoodClick(durationMs: Int, baseFreq: Double, decay: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * decay)
            val s = sin(2.0 * PI * baseFreq * t) * 0.7 + sin(2.0 * PI * baseFreq * 2.15 * t) * 0.3
            (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderStoneClack(durationMs: Int, baseFreq: Double, overtone: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val rng = Random(42)
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 34.0)
            val knockEnv = exp(-t * 95.0)
            val tone = sin(2.0 * PI * baseFreq * t) * 0.55 +
                sin(2.0 * PI * overtone * t) * 0.28 +
                (rng.nextDouble() * 2.0 - 1.0) * knockEnv * 0.35
            (tone * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderWoodSlide(durationMs: Int, startFreq: Double, endFreq: Double, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        var phase = 0.0
        return ShortArray(count) { i ->
            val p = i.toDouble() / count
            val t = i.toDouble() / sampleRate
            val freq = startFreq + (endFreq - startFreq) * p
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * p) * exp(-t * 8.0)
            val s = sin(phase) * 0.65 + sin(phase * 1.98) * 0.25
            (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderCaptureImpact(durationMs: Int): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val rng = Random(99)
        var phase = 0.0
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val subFreq = 145.0 * exp(-t * 4.5) + 52.0
            phase += 2.0 * PI * subFreq / sampleRate
            val thump = sin(phase) * exp(-t * 9.0) * 0.65
            val crunch = (rng.nextDouble() * 2.0 - 1.0) * exp(-t * 28.0) * 0.25
            val brass = (sin(2.0 * PI * 392.0 * t) * 0.4 + sin(2.0 * PI * 587.33 * t) * 0.22) * exp(-t * 6.5) * 0.42
            ((thump + crunch + brass) * 0.72 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderBellChime(durationMs: Int, freqs: DoubleArray, volume: Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            val env = exp(-t * 7.5) * (1.0 - exp(-t * 140.0))
            var sum = 0.0
            freqs.forEachIndexed { idx, f ->
                val delay = idx * 0.055
                if (t >= delay) {
                    val lt = t - delay
                    val lEnv = exp(-lt * 8.0) * (1.0 - exp(-lt * 160.0))
                    sum += (sin(2.0 * PI * f * lt) * 0.7 + sin(2.0 * PI * f * 2.0 * lt) * 0.25) * lEnv
                }
            }
            (sum / freqs.size.coerceAtLeast(1) * env.coerceAtLeast(0.25) * volume * 1.45 * Short.MAX_VALUE)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }

    private fun renderSingingBowlChord(durationMs: Int, freqs: DoubleArray): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        return ShortArray(count) { i ->
            val t = i.toDouble() / sampleRate
            var sum = 0.0
            freqs.forEachIndexed { idx, f ->
                val delay = idx * 0.08
                if (t >= delay) {
                    val lt = t - delay
                    val env = exp(-lt * 3.4) * (1.0 - exp(-lt * 85.0))
                    val shimmer = sin(2.0 * PI * f * lt) * 0.68 +
                        sin(2.0 * PI * (f * 2.71) * lt) * 0.14 * exp(-lt * 6.0)
                    sum += shimmer * env
                }
            }
            (sum / freqs.size.coerceAtLeast(1) * 0.62 * Short.MAX_VALUE)
                .toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
    }
}
