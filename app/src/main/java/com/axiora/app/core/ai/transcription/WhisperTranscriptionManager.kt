package com.axiora.app.core.ai.transcription

import android.content.Context
import android.util.Log
import com.axiora.app.core.audio.AudioChunkManager
import com.axiora.app.core.utils.DispatchersProvider
import com.axiora.app.data.local.dao.AudioChunkDao
import com.axiora.app.data.local.dao.TranscriptDao
import com.axiora.app.data.local.entity.TranscriptEntity
import com.axiora.app.domain.usecase.ProcessTranscriptUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WhisperTranscriptionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioChunkDao: AudioChunkDao,
    private val transcriptDao: TranscriptDao,
    private val audioChunkManager: AudioChunkManager,
    private val processTranscriptUseCase: ProcessTranscriptUseCase,
    private val dispatchers: DispatchersProvider
) : TranscriptionManager {

    // API key is securely injected from local.properties via BuildConfig
    private val groqApiKey = com.axiora.app.BuildConfig.GROQ_API_KEY

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun queueChunk(chunkId: String) {
        transcribeChunk(chunkId)
    }

    override suspend fun transcribeChunk(chunkId: String) = withContext(dispatchers.io) {
        val chunk = audioChunkDao.getChunkById(chunkId) ?: return@withContext

        try {
            val pcmFile = File(chunk.filePath)
            if (!pcmFile.exists()) {
                audioChunkManager.markFailed(chunk.id)
                return@withContext
            }

            // Convert PCM to WAV
            val wavFile = File(pcmFile.parent, "${pcmFile.nameWithoutExtension}.wav")
            writeWavHeader(pcmFile, wavFile, 16000, 1, 16)

            // Send to Groq Whisper API
            val requestBody = MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart("model", "whisper-large-v3-turbo")
                .addFormDataPart(
                    "file",
                    wavFile.name,
                    wavFile.asRequestBody("audio/wav".toMediaType())
                )
                .build()

            val request = Request.Builder()
                .url("https://api.groq.com/openai/v1/audio/transcriptions")
                .addHeader("Authorization", "Bearer $groqApiKey")
                .post(requestBody)
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string()
                    Log.e("Whisper", "API failed: ${response.code} $errorBody")
                    audioChunkManager.markFailed(chunk.id)
                    return@use
                }

                val responseBody = response.body?.string()
                if (responseBody != null) {
                    val json = JSONObject(responseBody)
                    val text = json.optString("text", "").trim()

                    if (text.isNotBlank()) {
                        val transcript = TranscriptEntity(
                            id = chunk.id,
                            audioChunkId = chunk.id,
                            text = text,
                            language = "en",
                            confidence = 1.0f // API doesn't provide word-level confidence in basic response
                        )
                        transcriptDao.upsert(transcript)
                        processTranscriptUseCase(transcript.text, chunk.timestamp)
                    }
                    audioChunkManager.markProcessed(chunk.id)
                } else {
                    audioChunkManager.markFailed(chunk.id)
                }
            }

            // Clean up wav file
            if (wavFile.exists()) {
                wavFile.delete()
            }

        } catch (e: Exception) {
            Log.e("Whisper", "Transcription failed for chunk ${chunk.id}", e)
            audioChunkManager.markFailed(chunk.id)
        }
    }

    override suspend fun retryFailedChunks() {
        audioChunkDao.getFailedChunks().forEach { transcribeChunk(it.id) }
    }

    override suspend fun deleteProcessedAudio() {
        audioChunkManager.deleteProcessedAudio()
    }

    @Throws(IOException::class)
    private fun writeWavHeader(pcmFile: File, wavFile: File, sampleRate: Int, channels: Int, bitRate: Int) {
        val pcmData = ByteArray(pcmFile.length().toInt())
        FileInputStream(pcmFile).use { it.read(pcmData) }

        val totalDataLen = pcmData.size.toLong() + 36
        val byteRate = (sampleRate * channels * bitRate / 8).toLong()

        FileOutputStream(wavFile).use { out ->
            val header = ByteArray(44)
            header[0] = 'R'.code.toByte() // RIFF/WAVE header
            header[1] = 'I'.code.toByte()
            header[2] = 'F'.code.toByte()
            header[3] = 'F'.code.toByte()
            header[4] = (totalDataLen and 0xff).toByte()
            header[5] = (totalDataLen shr 8 and 0xff).toByte()
            header[6] = (totalDataLen shr 16 and 0xff).toByte()
            header[7] = (totalDataLen shr 24 and 0xff).toByte()
            header[8] = 'W'.code.toByte()
            header[9] = 'A'.code.toByte()
            header[10] = 'V'.code.toByte()
            header[11] = 'E'.code.toByte()
            header[12] = 'f'.code.toByte() // 'fmt ' chunk
            header[13] = 'm'.code.toByte()
            header[14] = 't'.code.toByte()
            header[15] = ' '.code.toByte()
            header[16] = 16 // 4 bytes: size of 'fmt ' chunk
            header[17] = 0
            header[18] = 0
            header[19] = 0
            header[20] = 1 // format = 1
            header[21] = 0
            header[22] = channels.toByte()
            header[23] = 0
            header[24] = (sampleRate and 0xff).toByte()
            header[25] = (sampleRate shr 8 and 0xff).toByte()
            header[26] = (sampleRate shr 16 and 0xff).toByte()
            header[27] = (sampleRate shr 24 and 0xff).toByte()
            header[28] = (byteRate and 0xff).toByte()
            header[29] = (byteRate shr 8 and 0xff).toByte()
            header[30] = (byteRate shr 16 and 0xff).toByte()
            header[31] = (byteRate shr 24 and 0xff).toByte()
            header[32] = (channels * bitRate / 8).toByte() // block align
            header[33] = 0
            header[34] = bitRate.toByte() // bits per sample
            header[35] = 0
            header[36] = 'd'.code.toByte()
            header[37] = 'a'.code.toByte()
            header[38] = 't'.code.toByte()
            header[39] = 'a'.code.toByte()
            header[40] = (pcmData.size and 0xff).toByte()
            header[41] = (pcmData.size shr 8 and 0xff).toByte()
            header[42] = (pcmData.size shr 16 and 0xff).toByte()
            header[43] = (pcmData.size shr 24 and 0xff).toByte()

            out.write(header, 0, 44)
            out.write(pcmData)
        }
    }
}
