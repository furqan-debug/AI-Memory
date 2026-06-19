package com.axiora.app.domain.model

import com.axiora.app.data.local.entity.ConversationSessionEntity
import com.axiora.app.data.local.entity.MemoryEntity

data class HomeSnapshot(
    val isRecording: Boolean,
    val memories: List<MemoryEntity>,
    val conversations: List<ConversationSessionEntity>
)
