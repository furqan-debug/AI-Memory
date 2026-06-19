package com.axiora.app.domain.models

import com.axiora.app.data.local.entity.MemoryEntity

data class ContextSnapshot(
    val timestamp: Long = System.currentTimeMillis(),
    val currentApp: String? = null,
    val location: LocationData? = null,
    val activeMeeting: MeetingData? = null,
    val currentContacts: List<String> = emptyList(),
    val recentMemories: List<MemoryEntity> = emptyList(),
    val clipboard: String? = null,
    val bluetoothDevices: List<String> = emptyList(),
    val deviceState: DeviceState = DeviceState(),
    val activeEntities: List<ContextEntity> = emptyList() // For Multi-Turn tracking
)

enum class EntityType {
    PERSON, DOCUMENT, MEETING, LEAD, TASK, UNKNOWN
}

data class ContextEntity(
    val value: String,
    val type: EntityType,
    val timestamp: Long = System.currentTimeMillis(),
    val confidence: Float = 1.0f,
    val decayScore: Float = 1.0f,
    val conversationId: String = java.util.UUID.randomUUID().toString()
)

data class LocationData(val latitude: Double, val longitude: Double, val name: String? = null)
data class MeetingData(val title: String, val participants: List<String>)
data class DeviceState(val isScreenOn: Boolean = true, val batteryLevel: Int = 100, val isCharging: Boolean = false)
