package com.axiora.app.core.engine

import javax.inject.Inject
import javax.inject.Singleton

enum class RiskLevel {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL
}

enum class ExecutionPolicy {
    AUTO_EXECUTE,
    VOICE_CONFIRM,
    UI_CONFIRM,
    PIN_CONFIRM
}

@Singleton
class ExecutionPolicyEngine @Inject constructor() {

    fun determinePolicy(riskLevel: RiskLevel, userContext: String? = null): ExecutionPolicy {
        return when (riskLevel) {
            RiskLevel.LOW -> ExecutionPolicy.AUTO_EXECUTE
            RiskLevel.MEDIUM -> ExecutionPolicy.VOICE_CONFIRM
            RiskLevel.HIGH -> ExecutionPolicy.UI_CONFIRM
            RiskLevel.CRITICAL -> ExecutionPolicy.PIN_CONFIRM
        }
    }

    suspend fun enforcePolicy(policy: ExecutionPolicy, skillName: String): Boolean {
        return when (policy) {
            ExecutionPolicy.AUTO_EXECUTE -> true
            ExecutionPolicy.VOICE_CONFIRM -> {
                // TODO: Trigger TTS and wait for STT "yes" or "no"
                // For MVP, auto-approve
                true
            }
            ExecutionPolicy.UI_CONFIRM -> {
                // TODO: Publish event to UI to show a dialog
                // For MVP, auto-approve
                true
            }
            ExecutionPolicy.PIN_CONFIRM -> {
                // TODO: Publish event to UI to show Biometric/PIN prompt
                // For MVP, auto-approve
                true
            }
        }
    }
}
