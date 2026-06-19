package com.memoryos.app.domain.usecase

import com.memoryos.app.data.local.dao.ConversationSessionDao
import com.memoryos.app.domain.model.HomeSnapshot
import com.memoryos.app.domain.repository.MemoryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetHomeSnapshotUseCase @Inject constructor(
    private val memoryRepository: MemoryRepository,
    private val conversationSessionDao: ConversationSessionDao
) {
    operator fun invoke(isRecording: Flow<Boolean>): Flow<HomeSnapshot> {
        return combine(
            isRecording,
            memoryRepository.observeMemories(),
            conversationSessionDao.observeAll()
        ) { recording, memories, conversations ->
            HomeSnapshot(
                isRecording = recording,
                memories = memories.take(5),
                conversations = conversations.take(5)
            )
        }
    }
}
