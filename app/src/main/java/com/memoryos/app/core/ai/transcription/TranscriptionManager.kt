package com.memoryos.app.core.ai.transcription

interface TranscriptionManager {
    suspend fun queueChunk(chunkId: String)
    suspend fun transcribeChunk(chunkId: String)
    suspend fun retryFailedChunks()
    suspend fun deleteProcessedAudio()
}
