package com.axiora.app.core.engine

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TranscriptNormalizer @Inject constructor() {

    private val userCustomDictionary = mutableMapOf<String, String>()

    // Common STT phonetic errors to correct
    private val sttCorrections = mapOf(
        "tasker id" to "task for Ali",
        "task id" to "task for Ali",
        "ask id" to "task for Ali",
        "kedar" to "create a",
        "friend" to "Friday",
        "front" to "Friday",
        "casual" to "schedule",
        "caller id" to "call Ali"
    )

    fun normalize(rawTranscript: String): String {
        var normalized = rawTranscript.lowercase()

        // 1. Apply User Custom Dictionary first (highest priority)
        userCustomDictionary.forEach { (error, correction) ->
            normalized = normalized.replace(Regex("\\b$error\\b", RegexOption.IGNORE_CASE), correction)
        }

        // 2. Apply common STT phonetic corrections
        sttCorrections.forEach { (error, correction) ->
            normalized = normalized.replace(Regex("\\b$error\\b", RegexOption.IGNORE_CASE), correction)
        }

        return normalized
    }

    fun addCustomReplacement(error: String, correction: String) {
        userCustomDictionary[error.lowercase()] = correction.lowercase()
    }
}
