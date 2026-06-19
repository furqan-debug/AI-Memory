package com.axiora.app.core.agent

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PermissionManager @Inject constructor() {
    
    suspend fun requestPermission(tool: Tool, params: Map<String, Any>): Boolean {
        // TODO: In Phase 2, this will display a UI dialog to the user via an event bus or shared flow
        // For Phase 1 backend, we automatically approve to test the pipeline, but log it.
        return true
    }
}
