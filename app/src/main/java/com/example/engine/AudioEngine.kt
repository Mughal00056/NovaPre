package com.example.engine

import android.content.Context
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

data class BuiltInSfx(
    val id: String,
    val name: String,
    val category: String,
    val durationMs: Long
)

class VoiceRecorderController(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var currentFile: File? = null

    fun startRecording(): File {
        stopRecording()
        val dir = File(context.filesDir, "voiceovers").apply { mkdirs() }
        val outFile = File(dir, "vo_${System.currentTimeMillis()}.m4a")
        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }
        mediaRecorder.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setAudioEncodingBitRate(128_000)
            setAudioSamplingRate(44_100)
            setOutputFile(outFile.absolutePath)
            prepare()
            start()
        }
        recorder = mediaRecorder
        currentFile = outFile
        return outFile
    }

    fun readNormalizedAmplitude(): Float {
        val amp = runCatching { recorder?.maxAmplitude ?: 0 }.getOrDefault(0)
        return (amp / 32767f).coerceIn(0.05f, 1f)
    }

    fun stopRecording(): Uri? {
        val file = currentFile
        runCatching {
            recorder?.stop()
        }
        runCatching {
            recorder?.release()
        }
        recorder = null
        currentFile = null
        return if (file != null && file.exists() && file.length() > 0L) {
            Uri.fromFile(file)
        } else {
            null
        }
    }
}

object SoundEffectLibrary {
    val items = listOf(
        BuiltInSfx("sfx_whoosh", "Cinematic Whoosh", "Transition SFX", 900L),
        BuiltInSfx("sfx_pop", "Clean UI Pop", "Pop & Click", 350L),
        BuiltInSfx("sfx_bass", "Sub Bass Drop", "Impact", 1200L),
        BuiltInSfx("sfx_chime", "Nova Chime", "Accent", 1000L),
        BuiltInSfx("sfx_glitch", "Cyber Glitch Zap", "Glitch", 700L),
        BuiltInSfx("sfx_riser", "Neon Riser", "Build Up", 1800L)
    )

    suspend fun ensureSfxUri(context: Context, sfx: BuiltInSfx): Uri = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "sfx").apply { mkdirs() }
        val file = File(dir, "${sfx.id}.wav")
        if (!file.exists() || file.length() < 100) {
            val pcm = synthesizeSfxPcm(sfx.id, sfx.durationMs)
            writeWav(file, pcm, sampleRate = 44100)
        }
        Uri.fromFile(file)
    }

    private fun synthesizeSfxPcm(id: String, durationMs: Long): ShortArray {
        val sampleRate = 44100
        val count = ((sampleRate * durationMs) / 1000L).toInt().coerceAtLeast(1000)
        val samples = ShortArray(count)
        for (i in 0 until count) {
            val t = i.toDouble() / sampleRate
            val progress = i.toDouble() / count
            val value = when (id) {
                "sfx_whoosh" -> {
                    val env = sin(PI * progress)
                    val noise = ((sin(t * 2400) + sin(t * 3700) + sin(t * 5300)) / 3.0)
                    val sweep = sin(2 * PI * (120 + 600 * progress) * t)
                    (0.55 * noise + 0.45 * sweep) * env
                }
                "sfx_pop" -> {
                    val env = exp(-progress * 14.0)
                    val freq = 900.0 - 650.0 * progress
                    sin(2 * PI * freq * t) * env
                }
                "sfx_bass" -> {
                    val env = exp(-progress * 3.5)
                    val freq = 130.0 * exp(-progress * 1.4) + 38.0
                    sin(2 * PI * freq * t) * env
                }
                "sfx_chime" -> {
                    val env = exp(-progress * 4.0)
                    (sin(2 * PI * 880.0 * t) * 0.6 + sin(2 * PI * 1318.5 * t) * 0.4) * env
                }
                "sfx_glitch" -> {
                    val gate = if (((i / 1100) % 2) == 0) 1.0 else 0.25
                    val freq = if (((i / 800) % 3) == 0) 1250.0 else 320.0
                    sin(2 * PI * freq * t) * gate * (1.0 - progress)
                }
                else -> {
                    // riser
                    val freq = 140.0 + 1100.0 * progress * progress
                    sin(2 * PI * freq * t) * progress
                }
            }
            samples[i] = (value.coerceIn(-1.0, 1.0) * 26000.0).toInt().toShort()
        }
        return samples
    }

    private fun writeWav(file: File, pcm: ShortArray, sampleRate: Int) {
        val dataSize = pcm.size * 2
        val byteStream = ByteArrayOutputStream(44 + dataSize)
        fun writeStr(s: String) = byteStream.write(s.toByteArray(Charsets.US_ASCII))
        fun writeIntLE(v: Int) {
            byteStream.write(v and 0xFF)
            byteStream.write((v shr 8) and 0xFF)
            byteStream.write((v shr 16) and 0xFF)
            byteStream.write((v shr 24) and 0xFF)
        }
        fun writeShortLE(v: Int) {
            byteStream.write(v and 0xFF)
            byteStream.write((v shr 8) and 0xFF)
        }

        writeStr("RIFF")
        writeIntLE(36 + dataSize)
        writeStr("WAVE")
        writeStr("fmt ")
        writeIntLE(16)
        writeShortLE(1) // PCM
        writeShortLE(1) // Mono
        writeIntLE(sampleRate)
        writeIntLE(sampleRate * 2)
        writeShortLE(2)
        writeShortLE(16)
        writeStr("data")
        writeIntLE(dataSize)
        for (sample in pcm) {
            writeShortLE(sample.toInt())
        }
        FileOutputStream(file).use { it.write(byteStream.toByteArray()) }
    }
}
