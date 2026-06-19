package com.axiora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "meetings")
data class MeetingEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String,
    val dateTimestamp: Long,
    val durationMinutes: Int? = null,
    val locationOrLink: String? = null,
    val summary: String? = null
)
