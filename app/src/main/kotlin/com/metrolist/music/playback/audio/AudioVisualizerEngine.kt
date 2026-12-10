/**
 * MUZY Project (C) 2026 Suhail Butt
 * Based on Meld / Metrolist | Licensed under GPL-3.0
 */

package com.metrolist.music.playback.audio

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.audiofx.Visualizer
import androidx.core.content.ContextCompat
import com.metrolist.music.constants.VisualizerQuality
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/**
 * Immutable snapshot of real-time FFT bands and onset detection for the audio visualizer.
 * Deliberately independent from lyric timing clocks.
 */
data class VisualizerFrame(
    val bins: FloatArray = FloatArray(32),
    val bassEnergy: Float = 0f,
    val midEnergy: Float = 0f,
    val trebleEnergy: Float = 0f,
    val overallEnergy: Float = 0f,
    val beatOnset: Float = 0f,
    val isLiveAudioCapture: Boolean = false,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is VisualizerFrame) return false
        return bassEnergy == other.bassEnergy &&
            midEnergy == other.midEnergy &&
            trebleEnergy == other.trebleEnergy &&
            overallEnergy == other.overallEnergy &&
            beatOnset == other.beatOnset &&
            isLiveAudioCapture == other.isLiveAudioCapture &&
            bins.contentEquals(other.bins)
    }

    override fun hashCode(): Int {
        var result = bins.contentHashCode()
        result = 31 * result + bassEnergy.hashCode()
        result = 31 * result + midEnergy.hashCode()
        result = 31 * result + trebleEnergy.hashCode()
        result = 31 * result + overallEnergy.hashCode()
        result = 31 * result + beatOnset.hashCode()
        result = 31 * result + isLiveAudioCapture.hashCode()
        return result
    }
}

/**
 * Safely attaches Android's [Visualizer] to ExoPlayer's audio session when permitted and active.
 * Computes 32 logarithmic-ish FFT bins, Bass/Mid/Treble energy, and spectral-flux beat onsets.
 * Automatically throttles frame updates according to [VisualizerQuality] to preserve battery.
 */
class AudioVisualizerEngine {
    private val _frame = MutableStateFlow(VisualizerFrame())
    val frame: StateFlow<VisualizerFrame> = _frame.asStateFlow()

    private var visualizer: Visualizer? = null
    private var attachedSessionId: Int = -1
    private var previousFluxEnergy: Float = 0f
    private var lastDispatchTimeMs: Long = 0L

    @Volatile
    private var minFrameIntervalMs: Long = 1000L / VisualizerQuality.BALANCED.targetFps

    fun setQuality(quality: VisualizerQuality) {
        minFrameIntervalMs = (1000L / quality.targetFps.coerceAtLeast(10)).coerceAtLeast(16L)
    }

    fun hasAudioPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
            PackageManager.PERMISSION_GRANTED

    @Synchronized
    fun attach(
        context: Context,
        audioSessionId: Int,
        enabled: Boolean,
        analysisAllowed: Boolean,
    ) {
        if (!enabled || !analysisAllowed || audioSessionId <= 0 || !hasAudioPermission(context)) {
            release()
            return
        }
        if (attachedSessionId == audioSessionId && visualizer != null) {
            runCatching { visualizer?.enabled = true }
            return
        }

        release()
        runCatching {
            val captureSize = Visualizer.getCaptureSizeRange()[1].coerceIn(256, 1024)
            val rate = min(Visualizer.getMaxCaptureRate(), 20_000)
            val vis = Visualizer(audioSessionId).apply {
                this.captureSize = captureSize
                setDataCaptureListener(
                    object : Visualizer.OnDataCaptureListener {
                        override fun onWaveFormDataCapture(
                            v: Visualizer?,
                            waveform: ByteArray?,
                            samplingRate: Int,
                        ) = Unit

                        override fun onFftDataCapture(
                            v: Visualizer?,
                            fft: ByteArray?,
                            samplingRate: Int,
                        ) {
                            if (fft != null) {
                                processFft(fft)
                            }
                        }
                    },
                    rate,
                    false,
                    true,
                )
                this.enabled = true
            }
            visualizer = vis
            attachedSessionId = audioSessionId
        }.onFailure {
            release()
        }
    }

    @Synchronized
    fun release() {
        runCatching {
            visualizer?.enabled = false
            visualizer?.release()
        }
        visualizer = null
        attachedSessionId = -1
        previousFluxEnergy = 0f
        _frame.value = VisualizerFrame()
    }

    private fun processFft(fft: ByteArray) {
        val now = System.currentTimeMillis()
        if (now - lastDispatchTimeMs < minFrameIntervalMs) return
        lastDispatchTimeMs = now

        val halfLen = (fft.size / 2).coerceAtLeast(2)
        val outBins = FloatArray(32)
        val maxFreqIdx = min(halfLen - 1, 128)

        var bassSum = 0f
        var bassCount = 0
        var midSum = 0f
        var midCount = 0
        var trebleSum = 0f
        var trebleCount = 0

        for (bin in 0 until 32) {
            val startIdx = max(1, (bin * maxFreqIdx) / 32)
            val endIdx = max(startIdx + 1, ((bin + 1) * maxFreqIdx) / 32)
            var magSum = 0f
            var count = 0
            for (k in startIdx until min(endIdx, halfLen)) {
                val re = fft[2 * k].toFloat()
                val im = fft[2 * k + 1].toFloat()
                val mag = (hypot(re, im) / 128f).coerceIn(0f, 1.5f)
                magSum += mag
                count++
            }
            val value = if (count > 0) (magSum / count).coerceIn(0f, 1f) else 0f
            outBins[bin] = value

            when {
                bin < 6 -> {
                    bassSum += value
                    bassCount++
                }
                bin < 18 -> {
                    midSum += value
                    midCount++
                }
                else -> {
                    trebleSum += value
                    trebleCount++
                }
            }
        }

        val bass = if (bassCount > 0) (bassSum / bassCount).coerceIn(0f, 1f) else 0f
        val mid = if (midCount > 0) (midSum / midCount).coerceIn(0f, 1f) else 0f
        val treble = if (trebleCount > 0) (trebleSum / trebleCount).coerceIn(0f, 1f) else 0f
        val overall = (bass * 0.45f + mid * 0.35f + treble * 0.20f).coerceIn(0f, 1f)

        val flux = (bass * 0.7f + overall * 0.3f) - previousFluxEnergy
        previousFluxEnergy = previousFluxEnergy * 0.78f + (bass * 0.7f + overall * 0.3f) * 0.22f
        val onset = (flux * 3.2f).coerceIn(0f, 1f)

        _frame.value = VisualizerFrame(
            bins = outBins,
            bassEnergy = bass,
            midEnergy = mid,
            trebleEnergy = treble,
            overallEnergy = overall,
            beatOnset = onset,
            isLiveAudioCapture = true,
        )
    }
}
