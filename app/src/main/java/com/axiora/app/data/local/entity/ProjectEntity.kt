package com.axiora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val description: String? = null,
    val status: String = "Active", // Active, Completed, Paused
    val creationTimestamp: Long = System.currentTimeMillis()
)
