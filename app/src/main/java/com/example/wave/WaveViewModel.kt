package com.example.wave

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.roundToInt

class WaveViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(WaveUiState())
    val uiState: StateFlow<WaveUiState> = _uiState.asStateFlow()

    fun selectMode(mode: WaveMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun togglePause() {
        _uiState.update { it.copy(isPaused = !it.isPaused) }
    }

    fun updateAmplitude(amplitude: Float) {
        val clamped = amplitude
            .roundToInt()
            .toFloat()
            .coerceIn(WaveUiState.MIN_AMPLITUDE, WaveUiState.MAX_AMPLITUDE)
        _uiState.update { it.copy(amplitude = clamped) }
    }

    fun updateFrequency(frequency: Float) {
        val snapped = ((frequency * 10f).roundToInt() / 10f)
            .coerceIn(WaveUiState.MIN_FREQUENCY, WaveUiState.MAX_FREQUENCY)
        _uiState.update { it.copy(frequency = snapped) }
    }

    fun updateWavelength(wavelength: Float) {
        val snapped = ((wavelength / 10f).roundToInt() * 10f)
            .coerceIn(WaveUiState.MIN_WAVELENGTH, WaveUiState.MAX_WAVELENGTH)
        _uiState.update { it.copy(wavelength = snapped) }
    }

    fun selectTrackedParticle(index: Int) {
        val clamped = index.coerceIn(0, WaveUiState.NUM_COLUMNS - 1)
        _uiState.update { it.copy(trackedParticleIndex = clamped) }
    }

    fun reset() {
        _uiState.update { current ->
            WaveUiState(
                mode = current.mode,
                resetSignal = current.resetSignal + 1
            )
        }
    }
}
