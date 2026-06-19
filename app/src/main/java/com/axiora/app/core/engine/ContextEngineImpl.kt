package com.axiora.app.core.engine

import com.axiora.app.domain.models.ContextEntity
import com.axiora.app.domain.models.ContextSnapshot
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ContextEngineImpl @Inject constructor() : ContextEngine {

    private val activeEntities = mutableListOf<ContextEntity>()

    override fun getCurrentContext(): ContextSnapshot {
        val now = System.currentTimeMillis()
        
        // Expiration Policy: Remove entities older than 15 minutes (900,000 ms)
        activeEntities.removeAll { now - it.timestamp > 900_000 }

        // Decay Policy: 10% decay per minute
        val validEntities = activeEntities.mapNotNull { entity ->
            val minutesOld = (now - entity.timestamp) / 60_000
            val newDecayScore = maxOf(0f, 1.0f - (minutesOld * 0.10f))
            
            if (newDecayScore < 0.3f) null // Evict if decay drops below 0.3
            else entity.copy(decayScore = newDecayScore)
        }
        
        activeEntities.clear()
        activeEntities.addAll(validEntities)

        return ContextSnapshot(
            timestamp = now,
            activeEntities = activeEntities.toList()
        )
    }

    override fun observeContextChanges(): Flow<ContextSnapshot> = flow {
        emit(getCurrentContext())
    }

    override fun addActiveEntity(entity: ContextEntity) {
        // Remove duplicates of the same value
        activeEntities.removeAll { it.value.equals(entity.value, ignoreCase = true) }
        activeEntities.add(entity)
    }
}
