package com.axiora.app.core.engine

import com.axiora.app.domain.models.ContextEntity
import com.axiora.app.domain.models.ContextSnapshot
import kotlinx.coroutines.flow.Flow

interface ContextEngine {
    fun getCurrentContext(): ContextSnapshot
    fun observeContextChanges(): Flow<ContextSnapshot>
    fun addActiveEntity(entity: ContextEntity)
}
