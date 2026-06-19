package com.memoryos.app.core.audio

import kotlin.math.abs
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnergyBasedVadEngine @Inject constructor() : VadEngine {
    override fun speechProbability(pcm: ShortArray): Float {
        if (pcm.isEmpty()) return 0f
        val average = pcm.map { abs(it.toInt()) }.average().toFloat()
        return (average / Short.MAX_VALUE.toFloat()).coerceIn(0f, 1f)
    }
}
