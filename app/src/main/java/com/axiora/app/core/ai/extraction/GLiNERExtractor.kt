package com.axiora.app.core.ai.extraction

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GLiNERExtractor @Inject constructor() : EntityExtractor {

    // TODO: Initialize ONNX Environment and load GLiNER-small-v2
    // val onnxEnv: OrtEnvironment
    // val onnxSession: OrtSession

    override suspend fun extract(text: String): List<ExtractedEntity> {
        // Placeholder for GLiNER ONNX execution
        // 1. Tokenize input
        // 2. Run ONNX inference
        // 3. Decode outputs to entities (PERSON, ORGANIZATION, LOCATION, PROJECT)
        
        return emptyList()
    }
}
