package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Studio-synthesized multi-harmonic audio cues & optional ambient pad.
 * Automatically silences UI sounds and pauses music whenever a game is active
 * or the app leaves the foreground to guarantee zero gameplay stutter.
 */
class SoundEffectsManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var bgMusicJob: Job? = null
    @Volatile private var uiSoundsEnabled: Boolean = true
    @Volatile private var bgMusicEnabled: Boolean = false
    @Volatile private var isGameActive: Boolean = false
    @Volatile private var isAppInForeground: Boolean = true

    private val sampleRate = 22050

    fun updateSettings(uiSounds: Boolean, bgMusic: Boolean) {
        uiSoundsEnabled = uiSounds
        bgMusicEnabled = bgMusic
        syncMusicPlayback()
    }

    fun setGameActive(active: Boolean) {
        isGameActive = active
        syncMusicPlayback()
    }

    fun setAppForeground(inForeground: Boolean) {
        isAppInForeground = inForeground
        syncMusicPlayback()
    }

    /** Crisp mechanical tactile tick (layered high harmonic + quick exponential decay). */
    fun playClick() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            val pcm = synthesize(durationMs = 34) { t, _ ->
                val env = (t / 0.04).coerceAtMost(1.0) * exp(-t * 9.5)
                val f1 = 1040.0 + 480.0 * (1.0 - t)
                val f2 = 2080.0
                (0.65 * sin(2.0 * PI * f1 * t * 0.034) +
                    0.35 * sin(2.0 * PI * f2 * t * 0.034)) * env * 0.14
            }
            playPcm(pcm)
        }
    }

    /** Warm pro ascending fifth lock-in chime (C5 -> G5 harmonic bloom). */
    fun playConfirm() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            val pcm = synthesize(durationMs = 155) { t, _ ->
                val sec = t * 0.155
                val env1 = (t / 0.05).coerceAtMost(1.0) * exp(-t * 4.2)
                val note2Start = (t - 0.28).coerceAtLeast(0.0) / 0.72
                val env2 = if (t > 0.28) (note2Start / 0.08).coerceAtMost(1.0) * exp(-note2Start * 4.0) else 0.0
                val c5 = sin(2.0 * PI * 523.25 * sec) + 0.25 * sin(2.0 * PI * 1046.5 * sec)
                val g5 = sin(2.0 * PI * 783.99 * sec) + 0.22 * sin(2.0 * PI * 1567.98 * sec)
                (0.55 * c5 * env1 + 0.65 * g5 * env2) * 0.14
            }
            playPcm(pcm)
        }
    }

    /** Flagship turbine ignite sweep + harmonic chord lock for ULTRA BOOST activation. */
    fun playBoostSweep() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            val durationMs = 430
            val count = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(count)
            var subPhase = 0.0
            var shimmerPhase = 0.0
            for (i in 0 until count) {
                val t = i.toDouble() / count
                val sec = i.toDouble() / sampleRate
                val subFreq = 92.0 + 310.0 * (t * t)
                val shimmerFreq = 360.0 + 620.0 * t
                val sweepEnv = when {
                    t < 0.08 -> t / 0.08
                    t < 0.72 -> 1.0
                    else -> ((1.0 - t) / 0.28).coerceAtLeast(0.0)
                }
                val sweep = (0.58 * sin(subPhase) + 0.30 * sin(shimmerPhase)) * sweepEnv
                val lockT = ((t - 0.58) / 0.42).coerceAtLeast(0.0)
                val lockEnv = if (t >= 0.58) (lockT / 0.06).coerceAtMost(1.0) * exp(-lockT * 3.8) else 0.0
                val chord = (
                    0.50 * sin(2.0 * PI * 587.33 * sec) +
                        0.35 * sin(2.0 * PI * 880.00 * sec) +
                        0.25 * sin(2.0 * PI * 1174.66 * sec)
                    ) * lockEnv
                val mixed = (sweep * 0.18 + chord * 0.16).coerceIn(-0.95, 0.95)
                pcm[i] = (mixed * Short.MAX_VALUE).toInt().toShort()
                subPhase += 2.0 * PI * subFreq / sampleRate
                shimmerPhase += 2.0 * PI * shimmerFreq / sampleRate
            }
            playPcm(pcm)
        }
    }

    /** Clean double sonar ping for update/test alerts inside app. */
    fun playAlertChime() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            val pcm = synthesize(durationMs = 240) { t, _ ->
                val sec = t * 0.240
                val p1 = exp(-t * 9.0) * sin(2.0 * PI * 880.0 * sec)
                val t2 = (t - 0.42).coerceAtLeast(0.0) / 0.58
                val p2 = if (t > 0.42) exp(-t2 * 7.5) * sin(2.0 * PI * 1174.66 * sec) else 0.0
                (0.6 * p1 + 0.7 * p2) * 0.16
            }
            playPcm(pcm)
        }
    }

    private fun synthesize(durationMs: Int, generator: (normT: Double, idx: Int) -> Double): ShortArray {
        val count = (sampleRate * durationMs) / 1000
        val out = ShortArray(count.coerceAtLeast(1))
        for (i in out.indices) {
            val t = i.toDouble() / out.size
            val sample = generator(t, i).coerceIn(-0.95, 0.95)
            out[i] = (sample * Short.MAX_VALUE).toInt().toShort()
        }
        return out
    }

    private fun syncMusicPlayback() {
        val shouldPlay = bgMusicEnabled && !isGameActive && isAppInForeground
        if (shouldPlay && bgMusicJob == null) {
            startAmbientPad()
        } else if (!shouldPlay && bgMusicJob != null) {
            stopAmbientPad()
        }
    }

    private fun startAmbientPad() {
        bgMusicJob = scope.launch {
            val chunkSamples = sampleRate / 2
            val buffer = ShortArray(chunkSamples)
            val track = runCatching {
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
                    .setBufferSizeInBytes(chunkSamples * 2)
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()
            }.getOrNull() ?: return@launch

            var phase1 = 0.0
            var phase2 = 0.0
            var phase3 = 0.0
            var lfoPhase = 0.0
            try {
                track.play()
                while (isActive && bgMusicEnabled && !isGameActive && isAppInForeground) {
                    for (i in 0 until chunkSamples) {
                        val lfo = 0.62 + 0.38 * sin(lfoPhase)
                        val wave = (
                            0.50 * sin(phase1) +
                                0.30 * sin(phase2) +
                                0.20 * sin(phase3)
                            ) * lfo * 0.048
                        buffer[i] = (wave * Short.MAX_VALUE).toInt().toShort()
                        phase1 += 2.0 * PI * 65.41 / sampleRate // C2 deep sub pad
                        phase2 += 2.0 * PI * 98.00 / sampleRate // G2 fifth
                        phase3 += 2.0 * PI * 146.83 / sampleRate // D3 airy shimmer
                        lfoPhase += 2.0 * PI * 0.20 / sampleRate
                    }
                    track.write(buffer, 0, buffer.size)
                }
            } catch (_: Exception) {
            } finally {
                runCatching {
                    track.stop()
                    track.release()
                }
            }
        }
    }

    private fun stopAmbientPad() {
        bgMusicJob?.cancel()
        bgMusicJob = null
    }

    private fun playPcm(samples: ShortArray) {
        if (samples.isEmpty()) return
        val track = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
        }.getOrNull() ?: return

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val sleepMs = (samples.size * 1000L / sampleRate) + 25L
            Thread.sleep(sleepMs)
        } catch (_: Exception) {
        } finally {
            runCatching {
                track.stop()
                track.release()
            }
        }
    }

    fun release() {
        stopAmbientPad()
    }
}
