package com.memoryos.app.core.embeddings

import android.content.Context
import android.util.Log
import ai.onnxruntime.OnnxTensor
import ai.onnxruntime.OrtEnvironment
import ai.onnxruntime.OrtSession
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.LongBuffer
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

@Singleton
class OnnxEmbeddingService @Inject constructor(
    @ApplicationContext private val context: Context
) : EmbeddingService {

    private val env: OrtEnvironment by lazy { OrtEnvironment.getEnvironment() }
    private var session: OrtSession? = null

    // For a real implementation, we would need a proper Tokenizer (e.g., HuggingFace tokenizers in Java).
    // For this MVP placeholder, we assume model.onnx is placed in filesDir/bge_small.
    private fun ensureModelLoaded(): Boolean {
        if (session != null) return true
        val modelPath = File(context.filesDir, "bge_small/model.onnx").absolutePath
        if (!File(modelPath).exists()) {
            Log.e("OnnxEmbedding", "ONNX model not found at $modelPath")
            return false
        }
        return try {
            val options = OrtSession.SessionOptions()
            session = env.createSession(modelPath, options)
            true
        } catch (e: Exception) {
            Log.e("OnnxEmbedding", "Failed to load ONNX model", e)
            false
        }
    }

    override suspend fun generateEmbedding(text: String): FloatArray = withContext(Dispatchers.IO) {
        if (!ensureModelLoaded()) {
            // Fallback for MVP if model is not downloaded: return a mock 384-dimensional vector
            return@withContext FloatArray(384) { 0.1f }
        }

        try {
            // A real implementation requires tokenizing 'text' into input_ids, attention_mask, token_type_ids
            // This is a placeholder showing the ONNX API usage
            val inputIds = LongArray(128) { 0L } // mock tokens
            val attentionMask = LongArray(128) { 1L } // mock mask
            
            val shape = longArrayOf(1, 128)
            val inputTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(inputIds), shape)
            val maskTensor = OnnxTensor.createTensor(env, LongBuffer.wrap(attentionMask), shape)
            
            val inputs = mapOf(
                "input_ids" to inputTensor,
                "attention_mask" to maskTensor
            )
            
            val result = session?.run(inputs)
            
            // Assume the output is the last_hidden_state or pooler_output
            val outputTensor = result?.get(0) as? OnnxTensor
            val floatArray = outputTensor?.floatBuffer?.array() ?: FloatArray(384) { 0f }
            
            result?.close()
            inputTensor.close()
            maskTensor.close()
            
            floatArray
        } catch (e: Exception) {
            Log.e("OnnxEmbedding", "Embedding generation failed", e)
            FloatArray(384) { 0f }
        }
    }

    override suspend fun cosineSimilarity(first: FloatArray, second: FloatArray): Float {
        if (first.size != second.size) return 0f
        val dot = first.zip(second).sumOf { (a, b) -> (a * b).toDouble() }.toFloat()
        val normA = sqrt(first.sumOf { (it * it).toDouble() }.toFloat())
        val normB = sqrt(second.sumOf { (it * it).toDouble() }.toFloat())
        return if (normA == 0f || normB == 0f) 0f else dot / (normA * normB)
    }
}
