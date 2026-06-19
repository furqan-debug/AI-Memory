package com.axiora.app.core.engine

import com.axiora.app.domain.models.CanonicalCommand
import javax.inject.Inject
import javax.inject.Singleton

class EnglishParser : LanguageParser {
    override fun parse(text: String): CanonicalCommand? {
        if (text.contains(Regex("[a-zA-Z]+"))) {
            // Very basic heuristic for English
            return CanonicalCommand(text, text.lowercase(), "en")
        }
        return null
    }
}

class RomanUrduParser : LanguageParser {
    // Example Roman Urdu keywords
    private val keywords = listOf("karo", "bhej", "do", "kya", "hai", "kal", "aaj")

    override fun parse(text: String): CanonicalCommand? {
        val lowerText = text.lowercase()
        val isRomanUrdu = keywords.any { lowerText.contains("\\b$it\\b".toRegex()) }
        if (isRomanUrdu) {
            return CanonicalCommand(text, lowerText, "ur-Latn")
        }
        return null
    }
}

class UrduParser : LanguageParser {
    private val urduRegex = Regex("[\\u0600-\\u06FF]+")

    override fun parse(text: String): CanonicalCommand? {
        if (urduRegex.containsMatchIn(text)) {
            return CanonicalCommand(text, text, "ur")
        }
        return null
    }
}

@Singleton
class LanguageEngineImpl @Inject constructor() : LanguageEngine {
    private val parsers = listOf(UrduParser(), RomanUrduParser(), EnglishParser())

    override fun parseCommand(text: String): CanonicalCommand {
        for (parser in parsers) {
            val result = parser.parse(text)
            if (result != null) return result
        }
        // Fallback to mixed/unknown
        return CanonicalCommand(text, text.lowercase(), "mixed")
    }
}
