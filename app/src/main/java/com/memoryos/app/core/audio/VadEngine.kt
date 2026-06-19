package com.memoryos.app.core.audio

interface VadEngine {
    fun speechProbability(pcm: ShortArray): Float
    fun isSpeech(pcm: ShortArray): Boolean = speechProbability(pcm) >= 0.55f
}
