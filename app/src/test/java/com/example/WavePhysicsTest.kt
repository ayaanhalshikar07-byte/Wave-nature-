package com.example

import com.example.wave.WaveMode
import com.example.wave.WavePhysics
import com.example.wave.WaveUiState
import com.example.wave.WaveViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class WavePhysicsTest {
    @Test
    fun waveSpeedEqualsFrequencyTimesWavelength() {
        val state = WaveUiState(frequency = 1.5f, wavelength = 240f)
        assertEquals(360, state.waveSpeed)
    }

    @Test
    fun phaseDisplacementZeroAtOriginAndZeroTime() {
        val d = WavePhysics.phaseDisplacement(
            maxDisplacement = 45f,
            waveNumber = 0.03f,
            logicalX = 0f,
            angularFrequency = 6.28f,
            timeSeconds = 0f
        )
        assertTrue(abs(d) < 1e-4f)
    }

    @Test
    fun viewModelUpdatesAndResetsCleanly() {
        val vm = WaveViewModel()
        vm.selectMode(WaveMode.LONGITUDINAL)
        vm.updateAmplitude(70f)
        vm.updateFrequency(2.4f)
        vm.updateWavelength(320f)
        vm.togglePause()

        val updated = vm.uiState.value
        assertEquals(WaveMode.LONGITUDINAL, updated.mode)
        assertEquals(70f, updated.amplitude)
        assertEquals(2.4f, updated.frequency)
        assertEquals(320f, updated.wavelength)
        assertTrue(updated.isPaused)
        assertEquals(768, updated.waveSpeed)

        vm.reset()
        val resetState = vm.uiState.value
        assertEquals(WaveMode.LONGITUDINAL, resetState.mode)
        assertEquals(WaveUiState.DEFAULT_AMPLITUDE, resetState.amplitude)
        assertEquals(WaveUiState.DEFAULT_FREQUENCY, resetState.frequency)
        assertEquals(WaveUiState.DEFAULT_WAVELENGTH, resetState.wavelength)
        assertFalse(resetState.isPaused)
    }
}
