package com.axiora.app.core.ai.extraction

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RegexExtractor @Inject constructor() : EntityExtractor {

    private val dateRegex = Regex("""\b(?:today|tomorrow|yesterday|next\s+(?:monday|tuesday|wednesday|thursday|friday|saturday|sunday)|this\s+(?:week|month|year))\b""", RegexOption.IGNORE_CASE)
    private val timeRegex = Regex("""\b(?:1[0-2]|0?[1-9])(?::[0-5][0-9])?\s*(?:am|pm)\b|\b(?:[01]?[0-9]|2[0-3]):[0-5][0-9]\b""", RegexOption.IGNORE_CASE)
    private val phoneRegex = Regex("""\b\+?[\d\-\s()]{7,15}\b""")
    private val currencyRegex = Regex("""\b(?:usd|eur|gbp|\$|€|£)?\s?\d+(?:,\d{3})*(?:\.\d{2})?\b""", RegexOption.IGNORE_CASE)

    override suspend fun extract(text: String): List<ExtractedEntity> {
        val entities = mutableListOf<ExtractedEntity>()

        dateRegex.findAll(text).forEach {
            entities.add(ExtractedEntity("DATE", it.value))
        }
        
        timeRegex.findAll(text).forEach {
            entities.add(ExtractedEntity("TIME", it.value))
        }

        // We use a simple heuristic to prevent false positives for phone numbers
        phoneRegex.findAll(text).forEach {
            if (it.value.count { char -> char.isDigit() } >= 7) {
                entities.add(ExtractedEntity("PHONE", it.value.trim()))
            }
        }
        
        // Similarly for currency
        currencyRegex.findAll(text).forEach {
            if (it.value.any { char -> char.isDigit() }) {
                entities.add(ExtractedEntity("CURRENCY", it.value.trim()))
            }
        }

        return entities
    }
}
