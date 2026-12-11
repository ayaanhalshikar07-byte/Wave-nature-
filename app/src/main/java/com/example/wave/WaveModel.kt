package com.example.wave

import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

enum class WaveMode {
    TRANSVERSE,
    LONGITUDINAL
}

data class WaveUiState(
    val mode: WaveMode = WaveMode.TRANSVERSE,
    val isPaused: Boolean = false,
    val amplitude: Float = DEFAULT_AMPLITUDE,
    val frequency: Float = DEFAULT_FREQUENCY,
    val wavelength: Float = DEFAULT_WAVELENGTH,
    val trackedParticleIndex: Int = DEFAULT_TRACKED_INDEX,
    val resetSignal: Int = 0
) {
    val waveSpeed: Int
        get() = (frequency * wavelength).roundToInt()

    val angularFrequency: Float
        get() = (2.0 * PI * frequency).toFloat()

    val waveNumber: Float
        get() = (2.0 * PI / wavelength).toFloat()

    companion object {
        const val MIN_AMPLITUDE = 10f
        const val MAX_AMPLITUDE = 85f
        const val DEFAULT_AMPLITUDE = 45f

        const val MIN_FREQUENCY = 0.2f
        const val MAX_FREQUENCY = 3.0f
        const val DEFAULT_FREQUENCY = 1.0f

        const val MIN_WAVELENGTH = 100f
        const val MAX_WAVELENGTH = 400f
        const val DEFAULT_WAVELENGTH = 200f

        const val NUM_COLUMNS = 42
        const val DEFAULT_TRACKED_INDEX = 14
        const val LOGICAL_WAVE_SPAN = 720f
    }
}

object WavePhysics {
    fun phaseDisplacement(
        maxDisplacement: Float,
        waveNumber: Float,
        logicalX: Float,
        angularFrequency: Float,
        timeSeconds: Float
    ): Float {
        return maxDisplacement * sin(waveNumber * logicalX - angularFrequency * timeSeconds)
    }

    fun compressionFactor(
        waveNumber: Float,
        logicalX: Float,
        angularFrequency: Float,
        timeSeconds: Float
    ): Float {
        // Negative derivative of displacement sin(kx - wt) -> cos(kx - wt) indicates compression density
        return kotlin.math.cos(waveNumber * logicalX - angularFrequency * timeSeconds)
    }
}
