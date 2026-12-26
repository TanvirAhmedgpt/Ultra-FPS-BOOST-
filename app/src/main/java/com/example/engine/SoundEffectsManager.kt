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
import kotlin.math.sin

class SoundEffectsManager {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var bgMusicJob: Job? = null
    @Volatile private var uiSoundsEnabled: Boolean = true
    @Volatile private var bgMusicEnabled: Boolean = false
    @Volatile private var isGameActive: Boolean = false
    @Volatile private var isAppInForeground: Boolean = true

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

    fun playClick() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            playToneBurst(freqStart = 880.0, freqEnd = 1320.0, durationMs = 45, volume = 0.14f)
        }
    }

    fun playConfirm() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            playToneBurst(freqStart = 520.0, freqEnd = 980.0, durationMs = 95, volume = 0.18f)
        }
    }

    fun playBoostSweep() {
        if (!uiSoundsEnabled || isGameActive) return
        scope.launch {
            playToneBurst(freqStart = 180.0, freqEnd = 920.0, durationMs = 340, volume = 0.22f)
            playToneBurst(freqStart = 660.0, freqEnd = 1320.0, durationMs = 150, volume = 0.16f)
        }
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
            val sampleRate = 22050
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
            var lfoPhase = 0.0
            try {
                track.play()
                while (isActive && bgMusicEnabled && !isGameActive && isAppInForeground) {
                    for (i in 0 until chunkSamples) {
                        val lfo = 0.65 + 0.35 * sin(lfoPhase)
                        val wave = (
                            0.55 * sin(phase1) +
                                0.30 * sin(phase2) +
                                0.15 * sin(phase1 * 1.5)
                            ) * lfo * 0.06
                        buffer[i] = (wave * Short.MAX_VALUE).toInt().toShort()
                        phase1 += 2.0 * PI * 65.41 / sampleRate // C2 deep cyber drone
                        phase2 += 2.0 * PI * 98.00 / sampleRate // G2 fifth harmony
                        lfoPhase += 2.0 * PI * 0.25 / sampleRate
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

    private fun playToneBurst(freqStart: Double, freqEnd: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val count = (sampleRate * durationMs) / 1000
        if (count <= 0) return
        val samples = ShortArray(count)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toDouble() / count
            val freq = freqStart + (freqEnd - freqStart) * t
            val envelope = when {
                t < 0.08 -> t / 0.08
                t > 0.8 -> (1.0 - t) / 0.2
                else -> 1.0
            }
            samples[i] = (sin(phase) * envelope * volume * Short.MAX_VALUE).toInt().toShort()
            phase += 2.0 * PI * freq / sampleRate
        }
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
            Thread.sleep(durationMs.toLong() + 30L)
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
