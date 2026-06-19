package com.axiora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val dueDate: Long? = null,
    val isCompleted: Boolean = false,
    val priority: Int = 0, // 0 = Low, 1 = Medium, 2 = High
    val creationTimestamp: Long = System.currentTimeMillis()
)
