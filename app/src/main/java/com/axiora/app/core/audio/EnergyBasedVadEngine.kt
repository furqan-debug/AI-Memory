package com.axiora.app.core.audio

import kotlin.math.abs
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EnergyBasedVadEngine @Inject constructor() : VadEngine {
    override fun speechProbability(pcm: ShortArray): Float {
        if (pcm.isEmpty()) return 0f
        val average = pcm.map { abs(it.toInt()) }.average().toFloat()
        // Normal speech has an average absolute amplitude between 500 and 3000.
        // We set 1500 as the threshold for 1.0f probability.
        return (average / 1500f).coerceIn(0f, 1f)
    }
}
