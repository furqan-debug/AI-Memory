package com.memoryos.app.core.audio

import android.content.Context
import com.memoryos.app.core.utils.DispatchersProvider
import com.memoryos.app.data.local.dao.AudioChunkDao
import com.memoryos.app.data.local.entity.AudioChunkEntity
import com.memoryos.app.domain.model.ProcessingStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AudioChunkManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val audioChunkDao: AudioChunkDao,
    private val dispatchers: DispatchersProvider
) {
    private val audioDir: File by lazy {
        File(context.filesDir, "audio_chunks").apply { mkdirs() }
    }

    suspend fun saveChunk(
        pcm: ByteArray,
        startTimestamp: Long,
        endTimestamp: Long,
        speechProbability: Float
    ): AudioChunkEntity = withContext(dispatchers.io) {
        val id = UUID.randomUUID().toString()
        val file = File(audioDir, "$id.pcm")
        file.writeBytes(pcm)

        val entity = AudioChunkEntity(
            id = id,
            filePath = file.absolutePath,
            timestamp = startTimestamp,
            duration = endTimestamp - startTimestamp,
            status = ProcessingStatus.PENDING,
            startTimestamp = startTimestamp,
            endTimestamp = endTimestamp,
            processed = false,
            speechProbability = speechProbability
        )
        audioChunkDao.upsert(entity)
        entity
    }

    suspend fun markProcessed(id: String) {
        audioChunkDao.updateStatus(id, ProcessingStatus.PROCESSED, true)
    }

    suspend fun markFailed(id: String) {
        audioChunkDao.updateStatus(id, ProcessingStatus.FAILED, false)
    }

    suspend fun deleteProcessedAudio() = withContext(dispatchers.io) {
        audioChunkDao.getProcessedChunks().forEach { chunk ->
            File(chunk.filePath).takeIf { it.exists() }?.delete()
        }
    }
}
