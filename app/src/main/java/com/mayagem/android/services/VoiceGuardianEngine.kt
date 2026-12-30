package com.mayagem.android.services

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sqrt

data class VoiceSampleResult(
    val success: Boolean,
    val signature: String,
    val message: String
)

object VoiceGuardianEngine {
    private const val SAMPLE_RATE = 16000

    @SuppressLint("MissingPermission")
    suspend fun recordVoiceSignature(durationMs: Int = 2500): VoiceSampleResult = withContext(Dispatchers.IO) {
        val minBuf = AudioRecord.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            return@withContext VoiceSampleResult(false, "", "Audio hardware unavailable")
        }

        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                minBuf * 2
            )
        }.getOrNull() ?: return@withContext VoiceSampleResult(false, "", "Mic permission chahiye")

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            return@withContext VoiceSampleResult(false, "", "Mic initialize nahi hua")
        }

        val totalSamples = (SAMPLE_RATE * durationMs) / 1000
        val buffer = ShortArray(totalSamples)
        var offset = 0

        runCatching {
            recorder.startRecording()
            while (offset < totalSamples) {
                val read = recorder.read(buffer, offset, minOf(1024, totalSamples - offset))
                if (read <= 0) break
                offset += read
            }
            recorder.stop()
        }
        recorder.release()

        if (offset < SAMPLE_RATE / 2) {
            return@withContext VoiceSampleResult(false, "", "Awaaz record nahi ho payi")
        }

        var sumSq = 0.0
        var zeroCrossings = 0
        for (i in 1 until offset) {
            val s = buffer[i].toDouble()
            sumSq += s * s
            if ((buffer[i] >= 0 && buffer[i - 1] < 0) || (buffer[i] < 0 && buffer[i - 1] >= 0)) {
                zeroCrossings++
            }
        }
        val rms = sqrt(sumSq / offset)
        val zcr = zeroCrossings.toDouble() / offset

        if (rms < 120.0) {
            return@withContext VoiceSampleResult(false, "", "Awaaz bahut dheemi thi — thoda zor se bolo")
        }

        val sig = "%.2f:%.4f".format(rms, zcr)
        VoiceSampleResult(true, sig, "Owner voice signature capture ho gayi ($sig)")
    }

    fun compareSignatures(enrolled: String, test: String): Boolean {
        val eParts = enrolled.split(":").mapNotNull { it.toDoubleOrNull() }
        val tParts = test.split(":").mapNotNull { it.toDoubleOrNull() }
        if (eParts.size != 2 || tParts.size != 2) return false
        val zcrDiff = abs(eParts[1] - tParts[1])
        return zcrDiff < 0.08
    }
}
