package com.example.wave

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlatePanel
import com.example.ui.theme.SlateVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary

@Composable
fun WaveSimulatorScreen(
    viewModel: WaveViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = SlateVoid,
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateVoid)
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            val isExpandedLayout = maxWidth >= 680.dp

            Surface(
                modifier = Modifier
                    .widthIn(max = 1040.dp)
                    .fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SlatePanel,
                border = BorderStroke(1.dp, SlateBorder),
                tonalElevation = 2.dp
            ) {
                if (isExpandedLayout) {
                    ExpandedWaveLayout(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                } else {
                    CompactWaveLayout(
                        uiState = uiState,
                        viewModel = viewModel
                    )
                }
            }
        }
    }
}

@Composable
private fun SimulatorHeader(
    uiState: WaveUiState,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(ElectricCyan.copy(alpha = 0.14f), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Waves,
                    contentDescription = null,
                    tint = ElectricCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary
                )
                Text(
                    text = if (uiState.mode == WaveMode.TRANSVERSE) {
                        "90° Perpendicular Oscillation"
                    } else {
                        "0° / 180° Compression & Rarefaction"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }
    }
}

@Composable
private fun CompactWaveLayout(
    uiState: WaveUiState,
    viewModel: WaveViewModel
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        SimulatorHeader(uiState = uiState)

        WaveModeSelector(
            selectedMode = uiState.mode,
            onSelectMode = viewModel::selectMode
        )

        PlaybackActionRow(
            isPaused = uiState.isPaused,
            onTogglePause = viewModel::togglePause,
            onReset = viewModel::reset
        )

        WaveSimulationCanvas(
            uiState = uiState,
            onSelectTrackedParticle = viewModel::selectTrackedParticle,
            canvasHeight = 256.dp
        )

        WaveLegendRow()

        WaveControlsColumn(
            uiState = uiState,
            onAmplitudeChange = viewModel::updateAmplitude,
            onFrequencyChange = viewModel::updateFrequency,
            onWavelengthChange = viewModel::updateWavelength
        )

        WaveTelemetryFooter(uiState = uiState)
    }
}

@Composable
private fun ExpandedWaveLayout(
    uiState: WaveUiState,
    viewModel: WaveViewModel
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment = Alignment.Top
    ) {
        Column(
            modifier = Modifier.weight(1.35f),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            SimulatorHeader(uiState = uiState)

            WaveSimulationCanvas(
                uiState = uiState,
                onSelectTrackedParticle = viewModel::selectTrackedParticle,
                canvasHeight = 290.dp
            )

            WaveLegendRow()

            WaveTelemetryFooter(uiState = uiState)
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WaveModeSelector(
                selectedMode = uiState.mode,
                onSelectMode = viewModel::selectMode
            )

            PlaybackActionRow(
                isPaused = uiState.isPaused,
                onTogglePause = viewModel::togglePause,
                onReset = viewModel::reset
            )

            Spacer(modifier = Modifier.height(2.dp))

            WaveControlsColumn(
                uiState = uiState,
                onAmplitudeChange = viewModel::updateAmplitude,
                onFrequencyChange = viewModel::updateFrequency,
                onWavelengthChange = viewModel::updateWavelength
            )
        }
    }
}
