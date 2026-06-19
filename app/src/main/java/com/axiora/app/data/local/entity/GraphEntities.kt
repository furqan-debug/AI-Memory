package com.axiora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val filePath: String? = null,
    val uri: String? = null,
    val summary: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "companies")
data class CompanyEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val industry: String? = null,
    val website: String? = null
)

@Entity(tableName = "commitments")
data class CommitmentEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val description: String,
    val promisedToId: String? = null, // PersonEntity ID
    val dueDate: Long? = null,
    val isFulfilled: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "reminders")
data class ReminderEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val text: String,
    val triggerTime: Long,
    val isFired: Boolean = false,
    val creationTime: Long = System.currentTimeMillis()
)

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Entity(tableName = "action_records")
data class ActionRecordEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val userCommand: String,
    val normalizedCommand: String,
    val executionPlanJson: String,
    val skillsUsed: String, // CSV
    val toolsUsed: String, // CSV
    val status: String, // "SUCCESS", "FAILED", "RETRY"
    val resultMessage: String,
    val timestamp: Long = System.currentTimeMillis(),
    val latencyMs: Long
)
