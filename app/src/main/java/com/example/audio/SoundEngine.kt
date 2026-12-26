package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

class SoundEngine {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var musicJob: Job? = null

    @Volatile var sfxEnabled: Boolean = true
    @Volatile var musicEnabled: Boolean = true

    private val throwPcm = synthSweep(320f, 110f, 0.08f, 0.35f, noise = 0.25f)
    private val hitPcm = synthImpact(170f, 65f, 0.09f, 0.55f)
    private val closeCallPcm = synthTone(1180f, 0.14f, 0.35f, harmonic = 1.5f)
    private val slicePcm = synthChord(floatArrayOf(587.3f, 880f, 1318.5f), 0.18f, 0.30f)
    private val crackPcm = synthImpact(240f, 90f, 0.07f, 0.42f, noise = 0.45f)
    private val shieldPcm = synthSweep(420f, 1080f, 0.22f, 0.42f)
    private val clashPcm = synthImpact(140f, 42f, 0.26f, 0.72f, noise = 0.55f)
    private val stageClearPcm = synthArpeggio(floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f), 0.065f, 0.36f)
    private val bossClearPcm = synthArpeggio(floatArrayOf(392f, 523.25f, 659.25f, 783.99f, 1046.5f), 0.075f, 0.40f)
    private val coinPcm = synthArpeggio(floatArrayOf(1318.5f, 1760f), 0.045f, 0.24f)
    private val clickPcm = synthTone(760f, 0.032f, 0.18f)

    fun playThrow() = play(throwPcm)
    fun playHit() = play(hitPcm)
    fun playCloseCall() = play(closeCallPcm)
    fun playSlice() = play(slicePcm)
    fun playCrack() = play(crackPcm)
    fun playShieldSave() = play(shieldPcm)
    fun playCollision() = play(clashPcm)
    fun playStageClear() = play(stageClearPcm)
    fun playBossClear() = play(bossClearPcm)
    fun playCoin() = play(coinPcm)
    fun playUiClick() = play(clickPcm)

    fun startMusic() {
        if (!musicEnabled || musicJob?.isActive == true) return
        val bassNotes = floatArrayOf(110f, 110f, 130.8f, 98f, 110f, 146.8f, 130.8f, 98f)
        val noteBuffers = bassNotes.map { synthAmbientNote(it, 0.44f, 0.11f) }
        musicJob = scope.launch {
            var idx = 0
            while (isActive) {
                if (musicEnabled) {
                    playRaw(noteBuffers[idx % noteBuffers.size])
                    idx++
                }
                delay(460L)
            }
        }
    }

    fun stopMusic() {
        musicJob?.cancel()
        musicJob = null
    }

    fun release() {
        stopMusic()
        scope.cancel()
    }

    private fun play(pcm: ShortArray) {
        if (!sfxEnabled) return
        scope.launch { playRaw(pcm) }
    }

    private fun playRaw(pcm: ShortArray) {
        try {
            val byteSize = pcm.size * 2
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(byteSize.coerceAtLeast(1024))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            val sleepMs = (pcm.size * 1000L / sampleRate) + 40L
            Thread.sleep(sleepMs)
            track.stop()
            track.release()
        } catch (_: Throwable) {
            // Audio device unavailable in headless/test environments
        }
    }

    private fun synthTone(
        freq: Float,
        durationSec: Float,
        volume: Float,
        harmonic: Float = 0f,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 14f)
            var s = sin(2.0 * PI * freq * t)
            if (harmonic > 0f) {
                s = s * 0.72 + sin(2.0 * PI * freq * harmonic * t) * 0.28
            }
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }

    private fun synthSweep(
        startFreq: Float,
        endFreq: Float,
        durationSec: Float,
        volume: Float,
        noise: Float = 0f,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(42)
        var phase = 0.0
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val f = startFreq + (endFreq - startFreq) * p
            phase += 2.0 * PI * f / sampleRate
            val env = sin(p * PI)
            val n = if (noise > 0f) (rng.nextFloat() * 2f - 1f) * noise else 0f
            val s = sin(phase) * (1f - noise) + n
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }

    private fun synthImpact(
        startFreq: Float,
        endFreq: Float,
        durationSec: Float,
        volume: Float,
        noise: Float = 0.18f,
    ): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        val rng = Random(99)
        var phase = 0.0
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val p = i.toFloat() / count
            val f = startFreq + (endFreq - startFreq) * p
            phase += 2.0 * PI * f / sampleRate
            val env = exp(-t * (16f / durationSec.coerceAtLeast(0.05f)) * 0.25f) * (1f - p)
            val n = (rng.nextFloat() * 2f - 1f) * noise * exp(-t * 32f)
            val s = sin(phase) * 0.85 + n
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }

    private fun synthChord(freqs: FloatArray, durationSec: Float, volume: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toFloat() / sampleRate
            val env = exp(-t * 10f)
            var sum = 0.0
            for (f in freqs) sum += sin(2.0 * PI * f * t)
            val s = sum / freqs.size
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }

    private fun synthArpeggio(freqs: FloatArray, stepSec: Float, volume: Float): ShortArray {
        val stepCount = (sampleRate * stepSec).toInt()
        val total = stepCount * freqs.size + (sampleRate * 0.08f).toInt()
        val out = ShortArray(total)
        for (n in freqs.indices) {
            val start = n * stepCount
            val f = freqs[n]
            val dur = (total - start).coerceAtMost((sampleRate * 0.16f).toInt())
            for (j in 0 until dur) {
                val t = j.toFloat() / sampleRate
                val env = exp(-t * 12f)
                val v = out[start + j] + (sin(2.0 * PI * f * t) * env * volume * Short.MAX_VALUE).toInt()
                out[start + j] = v.coerceIn(-32768, 32767).toShort()
            }
        }
        return out
    }

    private fun synthAmbientNote(freq: Float, durationSec: Float, volume: Float): ShortArray {
        val count = (sampleRate * durationSec).toInt()
        val out = ShortArray(count)
        for (i in 0 until count) {
            val p = i.toFloat() / count
            val t = i.toFloat() / sampleRate
            val env = sin(p * PI) * (1f - p * 0.35f)
            val s = sin(2.0 * PI * freq * t) * 0.72 + sin(2.0 * PI * freq * 2.0 * t) * 0.28
            out[i] = (s * env * volume * Short.MAX_VALUE).toInt().coerceIn(-32768, 32767).toShort()
        }
        return out
    }
}
