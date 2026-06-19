package com.axiora.app.core.ai.extraction

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HybridExtractor @Inject constructor(
    private val regexExtractor: RegexExtractor,
    private val glinerExtractor: GLiNERExtractor
) : EntityExtractor {

    override suspend fun extract(text: String): List<ExtractedEntity> {
        val regexEntities = regexExtractor.extract(text)
        val glinerEntities = glinerExtractor.extract(text)

        // Combine and deduplicate
        val combined = (regexEntities + glinerEntities).toMutableList()
        
        // Basic deduplication logic: if two entities have exactly the same text,
        // we prefer the one from GLiNER if it provides more semantic meaning,
        // otherwise we just keep the first one.
        val deduplicated = combined.distinctBy { it.text.lowercase() }

        return deduplicated
    }
}
