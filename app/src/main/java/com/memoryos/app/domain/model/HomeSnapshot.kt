package com.memoryos.app.domain.model

import com.memoryos.app.data.local.entity.ConversationSessionEntity
import com.memoryos.app.data.local.entity.MemoryEntity

data class HomeSnapshot(
    val isRecording: Boolean,
    val memories: List<MemoryEntity>,
    val conversations: List<ConversationSessionEntity>
)
