package com.axiora.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

/**
 * Junction table to establish many-to-many relationships between memories
 * and any other entity (Person, Project, Task, Meeting).
 */
@Entity(
    tableName = "memory_links",
    primaryKeys = ["memoryId", "linkedEntityId", "entityType"],
    foreignKeys = [
        ForeignKey(
            entity = MemoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["memoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("memoryId"),
        Index("linkedEntityId")
    ]
)
data class MemoryLinkEntity(
    val memoryId: String,
    val linkedEntityId: String,
    val entityType: String // e.g., "PERSON", "PROJECT", "TASK", "MEETING"
)
