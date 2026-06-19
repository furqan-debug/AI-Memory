package com.memoryos.app.workers

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.memoryos.app.core.ai.transcription.TranscriptionManager
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class TranscriptionWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val transcriptionManager: TranscriptionManager,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val chunkId = inputData.getString(KEY_CHUNK_ID)
        if (chunkId != null) {
            transcriptionManager.transcribeChunk(chunkId)
        } else {
            transcriptionManager.retryFailedChunks()
        }
        return Result.success()
    }

    companion object {
        const val KEY_CHUNK_ID = "chunk_id"
    }
}
