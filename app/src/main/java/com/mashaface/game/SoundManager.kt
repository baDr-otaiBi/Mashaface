package com.mashaface.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.SoundPool
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import kotlin.math.sin
import kotlin.random.Random

class SoundManager(private val context: Context) {

    private val soundPool: SoundPool = SoundPool.Builder()
        .setMaxStreams(3)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()

    private val sounds = mutableMapOf<String, Int>()
    private var currentStreamId: Int = 0
    private var isReady = false

    fun initialize() {
        try {
            sounds["brush"] = loadGenerated(generatePinkNoise(400))
            sounds["lipstick"] = loadGenerated(generateGlide(350))
            sounds["pencil"] = loadGenerated(generateScratch(250))
            sounds["pop"] = loadGenerated(generateChirp(120))
            sounds["erase"] = loadGenerated(generateWhoosh(300))
            isReady = true
        } catch (_: Exception) {
            // Sound generation failed - continue without sound
        }
    }

    fun playForTool(tool: MakeupTool) {
        if (!isReady) return
        stopPlaying()
        val key = when (tool) {
            MakeupTool.BLUSH, MakeupTool.EYESHADOW -> "brush"
            MakeupTool.LIPSTICK -> "lipstick"
            MakeupTool.EYELINER -> "pencil"
            MakeupTool.STICKERS -> "pop"
            MakeupTool.ERASER -> "erase"
        }
        val soundId = sounds[key] ?: return
        val loop = if (tool == MakeupTool.STICKERS) 0 else -1
        currentStreamId = soundPool.play(soundId, 0.5f, 0.5f, 1, loop, 1.0f)
    }

    fun stopPlaying() {
        if (currentStreamId != 0) {
            soundPool.stop(currentStreamId)
            currentStreamId = 0
        }
    }

    fun release() {
        soundPool.release()
    }

    private fun loadGenerated(pcmData: ShortArray): Int {
        val file = File(context.cacheDir, "snd_${System.nanoTime()}.wav")
        writeWav(file, pcmData, SAMPLE_RATE)
        return soundPool.load(file.absolutePath, 1)
    }

    private fun generatePinkNoise(durationMs: Int): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val samples = ShortArray(n)
        var b0 = 0.0; var b1 = 0.0; var b2 = 0.0
        var b3 = 0.0; var b4 = 0.0; var b5 = 0.0; var b6 = 0.0
        for (i in 0 until n) {
            val white = Random.nextDouble(-1.0, 1.0)
            b0 = 0.99886 * b0 + white * 0.0555179
            b1 = 0.99332 * b1 + white * 0.0750759
            b2 = 0.96900 * b2 + white * 0.1538520
            b3 = 0.86650 * b3 + white * 0.3104856
            b4 = 0.55000 * b4 + white * 0.5329522
            b5 = -0.7616 * b5 - white * 0.0168980
            val pink = b0 + b1 + b2 + b3 + b4 + b5 + b6 + white * 0.5362
            b6 = white * 0.115926
            val env = fadeEnvelope(i, n)
            samples[i] = (pink * 1500 * env).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun generateGlide(durationMs: Int): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val samples = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 120.0 + 80.0 * sin(2.0 * Math.PI * 2.0 * t)
            val env = fadeEnvelope(i, n)
            val noise = Random.nextDouble(-0.1, 0.1)
            samples[i] = ((sin(2 * Math.PI * freq * t) * 0.5 + noise) * 8000 * env)
                .toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun generateScratch(durationMs: Int): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val samples = ShortArray(n)
        for (i in 0 until n) {
            val env = fadeEnvelope(i, n)
            val noise = Random.nextDouble(-1.0, 1.0)
            val burst = if (Random.nextInt(5) == 0) 1.0 else 0.3
            samples[i] = (noise * 3000 * burst * env).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun generateChirp(durationMs: Int): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val samples = ShortArray(n)
        for (i in 0 until n) {
            val t = i.toDouble() / SAMPLE_RATE
            val freq = 400.0 + 1200.0 * (i.toDouble() / n)
            val env = fadeEnvelope(i, n)
            samples[i] = (sin(2 * Math.PI * freq * t) * 12000 * env)
                .toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun generateWhoosh(durationMs: Int): ShortArray {
        val n = SAMPLE_RATE * durationMs / 1000
        val samples = ShortArray(n)
        for (i in 0 until n) {
            val noise = Random.nextDouble(-1.0, 1.0)
            val progress = i.toDouble() / n
            val env = sin(Math.PI * progress)
            samples[i] = (noise * 4000 * env).toInt().coerceIn(-32767, 32767).toShort()
        }
        return samples
    }

    private fun fadeEnvelope(i: Int, total: Int): Double {
        val fadeLen = total / 8
        return when {
            i < fadeLen -> i.toDouble() / fadeLen
            i > total - fadeLen -> (total - i).toDouble() / fadeLen
            else -> 1.0
        }
    }

    private fun writeWav(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val fos = FileOutputStream(file)
        fos.write(byteArrayOf('R'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), 'F'.code.toByte()))
        fos.write(intToByteArray(36 + dataSize))
        fos.write(byteArrayOf('W'.code.toByte(), 'A'.code.toByte(), 'V'.code.toByte(), 'E'.code.toByte()))
        fos.write(byteArrayOf('f'.code.toByte(), 'm'.code.toByte(), 't'.code.toByte(), ' '.code.toByte()))
        fos.write(intToByteArray(16))          // chunk size
        fos.write(shortToByteArray(1))         // PCM format
        fos.write(shortToByteArray(1))         // mono
        fos.write(intToByteArray(sampleRate))  // sample rate
        fos.write(intToByteArray(sampleRate * 2)) // byte rate
        fos.write(shortToByteArray(2))         // block align
        fos.write(shortToByteArray(16))        // bits per sample
        fos.write(byteArrayOf('d'.code.toByte(), 'a'.code.toByte(), 't'.code.toByte(), 'a'.code.toByte()))
        fos.write(intToByteArray(dataSize))
        for (sample in pcm) {
            fos.write(byteArrayOf((sample.toInt() and 0xFF).toByte(), (sample.toInt() shr 8 and 0xFF).toByte()))
        }
        fos.close()
    }

    private fun intToByteArray(value: Int): ByteArray {
        return byteArrayOf(
            (value and 0xFF).toByte(),
            (value shr 8 and 0xFF).toByte(),
            (value shr 16 and 0xFF).toByte(),
            (value shr 24 and 0xFF).toByte()
        )
    }

    private fun shortToByteArray(value: Int): ByteArray {
        return byteArrayOf(
            (value and 0xFF).toByte(),
            (value shr 8 and 0xFF).toByte()
        )
    }

    companion object {
        private const val SAMPLE_RATE = 22050
    }
}
