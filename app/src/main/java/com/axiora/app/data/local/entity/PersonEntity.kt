package com.axiora.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "persons")
data class PersonEntity(
    @PrimaryKey val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val relationship: String? = null,
    val contactInfo: String? = null,
    val firstMetTimestamp: Long = System.currentTimeMillis(),
    val lastInteractionTimestamp: Long = System.currentTimeMillis()
)
