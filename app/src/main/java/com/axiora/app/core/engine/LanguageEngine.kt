package com.axiora.app.core.engine

import com.axiora.app.domain.models.CanonicalCommand

interface LanguageParser {
    fun parse(text: String): CanonicalCommand?
}

interface LanguageEngine {
    fun parseCommand(text: String): CanonicalCommand
}
