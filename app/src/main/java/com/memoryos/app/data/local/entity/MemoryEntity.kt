package com.memoryos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.memoryos.app.domain.model.ImportanceLevel

@Entity(tableName = "memories")
data class MemoryEntity(
    @PrimaryKey val id: String,
    val summary: String,
    val timestamp: Long,
    val importance: ImportanceLevel,
    val embedding: String?,
    val conversationId: String?
)
