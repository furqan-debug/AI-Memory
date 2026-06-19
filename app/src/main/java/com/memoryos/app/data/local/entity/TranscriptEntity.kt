package com.memoryos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transcripts")
data class TranscriptEntity(
    @PrimaryKey val id: String,
    val audioChunkId: String,
    val text: String,
    val language: String,
    val confidence: Float
)
