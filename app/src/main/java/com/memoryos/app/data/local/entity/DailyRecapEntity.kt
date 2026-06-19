package com.memoryos.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_recaps")
data class DailyRecapEntity(
    @PrimaryKey val id: String,
    val dateEpochDay: Long,
    val title: String,
    val body: String,
    val createdAt: Long
)
