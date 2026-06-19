package com.memoryos.app.core.ai.transcription

import com.memoryos.app.core.audio.AudioChunkManager
import com.memoryos.app.core.utils.DispatchersProvider
import com.memoryos.app.data.local.dao.AudioChunkDao
import com.memoryos.app.data.local.dao.TranscriptDao
import com.memoryos.app.data.local.entity.TranscriptEntity
import com.memoryos.app.domain.usecase.ProcessTranscriptUseCase
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineTranscriptionManager @Inject constructor(
    private val audioChunkDao: AudioChunkDao,
    private val transcriptDao: TranscriptDao,
    private val audioChunkManager: AudioChunkManager,
    private val processTranscriptUseCase: ProcessTranscriptUseCase,
    private val dispatchers: DispatchersProvider
) : TranscriptionManager {

    override suspend fun queueChunk(chunkId: String) {
        transcribeChunk(chunkId)
    }

    override suspend fun transcribeChunk(chunkId: String) = withContext(dispatchers.io) {
        val chunk = audioChunkDao.getChunkById(chunkId) ?: return@withContext
        runCatching {
            TranscriptEntity(
                id = chunk.id,
                audioChunkId = chunk.id,
                text = "Transcription pending native model integration for ${chunk.id}",
                language = "en",
                confidence = chunk.speechProbability
            )
        }.onSuccess { transcript ->
            transcriptDao.upsert(transcript)
            processTranscriptUseCase(transcript.text, chunk.timestamp)
            audioChunkManager.markProcessed(chunk.id)
        }.onFailure {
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
