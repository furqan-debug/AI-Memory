package com.axiora.app.core.engine

import com.axiora.app.domain.models.CanonicalCommand
import com.axiora.app.domain.models.IntentResult

interface IntentEngine {
    suspend fun detectIntent(command: CanonicalCommand): IntentResult
}
