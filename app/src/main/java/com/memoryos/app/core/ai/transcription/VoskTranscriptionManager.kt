package com.memoryos.app.core.ai.transcription

import android.content.Context
import android.util.Log
import com.memoryos.app.core.audio.AudioChunkManager
import com.memoryos.app.core.utils.DispatchersProvider
import com.memoryos.app.data.local.dao.AudioChunkDao
import com.memoryos.app.data.local.dao.TranscriptDao
import com.memoryos.app.data.local.entity.TranscriptEntity
import com.memoryos.app.domain.usecase.ProcessTranscriptUseCase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withContext
import org.json.JSONObject
import org.vosk.Model
import org.vosk.Recognizer
import java.io.File
import java.io.FileInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VoskTranscriptionManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioChunkDao: AudioChunkDao,
    private val transcriptDao: TranscriptDao,
    private val audioChunkManager: AudioChunkManager,
    private val processTranscriptUseCase: ProcessTranscriptUseCase,
    private val dispatchers: DispatchersProvider
) : TranscriptionManager {

    private var voskModel: Model? = null

    // In a production app, the model would be downloaded and extracted first.
    // For this MVP, we assume the model exists in the app's filesDir/model folder.
    private fun ensureModelLoaded(): Boolean {
        if (voskModel != null) return true
        val modelPath = File(context.filesDir, "model").absolutePath
        if (!File(modelPath).exists()) {
            Log.e("Vosk", "Model not found at $modelPath")
            return false
        }
        return try {
            voskModel = Model(modelPath)
            true
        } catch (e: Exception) {
            Log.e("Vosk", "Failed to load model", e)
            false
        }
    }

    override suspend fun queueChunk(chunkId: String) {
        transcribeChunk(chunkId)
    }

    override suspend fun transcribeChunk(chunkId: String) = withContext(dispatchers.io) {
        val chunk = audioChunkDao.getChunkById(chunkId) ?: return@withContext

        if (!ensureModelLoaded()) {
            audioChunkManager.markFailed(chunk.id)
            return@withContext
        }

        try {
            val recognizer = Recognizer(voskModel, 16000f)
            val pcmFile = File(chunk.filePath)
            val inputStream = FileInputStream(pcmFile)

            val buffer = ByteArray(4096)
            var bytesRead: Int
            while (inputStream.read(buffer).also { bytesRead = it } != -1) {
                recognizer.acceptWaveForm(buffer, bytesRead)
            }
            
            val result = recognizer.finalResult
            val jsonResult = JSONObject(result)
            val text = jsonResult.optString("text", "")
            
            recognizer.close()
            inputStream.close()

            if (text.isNotBlank()) {
                val transcript = TranscriptEntity(
                    id = chunk.id,
                    audioChunkId = chunk.id,
                    text = text,
                    language = "en",
                    confidence = 1.0f // Vosk provides confidence per word, simplified here
                )
                transcriptDao.upsert(transcript)
                processTranscriptUseCase(transcript.text, chunk.timestamp)
            }
            
            audioChunkManager.markProcessed(chunk.id)

        } catch (e: Exception) {
            Log.e("Vosk", "Transcription failed for chunk ${chunk.id}", e)
            audioChunkManager.markFailed(chunk.id)
        }
    }

    override suspend fun retryFailedChunks() {
        audioChunkDao.getFailedChunks().forEach { transcribeChunk(it.id) }
    }

    override suspend fun deleteProcessedAudio() {
        audioChunkManager.deleteProcessedAudio()
    }
}
