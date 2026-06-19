package com.memoryos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.memoryos.app.domain.model.ProcessingStatus

@Entity(tableName = "audio_chunks")
data class AudioChunkEntity(
    @PrimaryKey val id: String,
    val filePath: String,
    val timestamp: Long,
    val duration: Long,
    val status: ProcessingStatus,
    val startTimestamp: Long,
    val endTimestamp: Long,
    val processed: Boolean,
    val speechProbability: Float
)
