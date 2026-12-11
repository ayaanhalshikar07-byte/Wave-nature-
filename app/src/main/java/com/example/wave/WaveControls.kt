package com.example.wave

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.TrendingFlat
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.theme.AmberVector
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateVoid
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import java.util.Locale

@Composable
fun WaveModeSelector(
    selectedMode: WaveMode,
    onSelectMode: (WaveMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ModeChipButton(
            label = stringResource(R.string.mode_transverse),
            selected = selectedMode == WaveMode.TRANSVERSE,
            onClick = { onSelectMode(WaveMode.TRANSVERSE) },
            modifier = Modifier
                .weight(1f)
                .testTag("btn_transverse")
        )
        ModeChipButton(
            label = stringResource(R.string.mode_longitudinal),
            selected = selectedMode == WaveMode.LONGITUDINAL,
            onClick = { onSelectMode(WaveMode.LONGITUDINAL) },
            modifier = Modifier
                .weight(1f)
                .testTag("btn_longitudinal")
        )
    }
}

@Composable
private fun ModeChipButton(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(10.dp)
    val bgColor = if (selected) ElectricCyan else SlateVoid
    val textColor = if (selected) SlateVoid else TextPrimary
    val borderColor = if (selected) ElectricCyan else SlateBorder

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(48.dp)
            .clip(shape)
            .background(bgColor)
            .border(1.dp, borderColor, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun PlaybackActionRow(
    isPaused: Boolean,
    onTogglePause: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onTogglePause,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isPaused) ElectricCyan else SlateVoid,
                contentColor = if (isPaused) SlateVoid else TextPrimary
            ),
            border = BorderStroke(1.dp, if (isPaused) ElectricCyan else SlateBorder),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("btn_pause_resume")
        ) {
            Icon(
                imageVector = if (isPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                contentDescription = stringResource(R.string.cd_pause_resume),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(if (isPaused) R.string.action_resume else R.string.action_pause),
                style = MaterialTheme.typography.labelLarge
            )
        }

        OutlinedButton(
            onClick = onReset,
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SlateVoid,
                contentColor = TextPrimary
            ),
            border = BorderStroke(1.dp, SlateBorder),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            modifier = Modifier
                .height(48.dp)
                .testTag("btn_reset")
        ) {
            Icon(
                imageVector = Icons.Rounded.Refresh,
                contentDescription = stringResource(R.string.cd_reset_wave),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(R.string.action_reset),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WaveLegendRow(modifier: Modifier = Modifier) {
    FlowRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LegendDotItem(
            color = ElectricCyan,
            label = stringResource(R.string.legend_medium)
        )
        LegendDotItem(
            color = CoralRose,
            label = stringResource(R.string.legend_tracked)
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Rounded.TrendingFlat,
                contentDescription = null,
                tint = AmberVector,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = stringResource(R.string.legend_propagation),
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun LegendDotItem(
    color: Color,
    label: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted
        )
    }
}

@Composable
fun WaveParameterCard(
    label: String,
    formattedValue: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    sliderTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SlateVoid,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Text(
                    text = formattedValue,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Slider(
                value = value,
                onValueChange = onValueChange,
                valueRange = valueRange,
                colors = SliderDefaults.colors(
                    thumbColor = ElectricCyan,
                    activeTrackColor = ElectricCyan,
                    inactiveTrackColor = SlateBorder
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(sliderTag)
            )
        }
    }
}

@Composable
fun WaveControlsColumn(
    uiState: WaveUiState,
    onAmplitudeChange: (Float) -> Unit,
    onFrequencyChange: (Float) -> Unit,
    onWavelengthChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WaveParameterCard(
            label = stringResource(R.string.label_amplitude),
            formattedValue = "${uiState.amplitude.toInt()} px",
            value = uiState.amplitude,
            valueRange = WaveUiState.MIN_AMPLITUDE..WaveUiState.MAX_AMPLITUDE,
            onValueChange = onAmplitudeChange,
            sliderTag = "slider_amplitude"
        )
        WaveParameterCard(
            label = stringResource(R.string.label_frequency),
            formattedValue = String.format(Locale.US, "%.1f Hz", uiState.frequency),
            value = uiState.frequency,
            valueRange = WaveUiState.MIN_FREQUENCY..WaveUiState.MAX_FREQUENCY,
            onValueChange = onFrequencyChange,
            sliderTag = "slider_frequency"
        )
        WaveParameterCard(
            label = stringResource(R.string.label_wavelength),
            formattedValue = "${uiState.wavelength.toInt()} px",
            value = uiState.wavelength,
            valueRange = WaveUiState.MIN_WAVELENGTH..WaveUiState.MAX_WAVELENGTH,
            onValueChange = onWavelengthChange,
            sliderTag = "slider_wavelength"
        )
    }
}

@Composable
fun WaveTelemetryFooter(
    uiState: WaveUiState,
    modifier: Modifier = Modifier
) {
    val prefix = stringResource(R.string.motion_transverse_prefix)
    val emphasis = stringResource(
        if (uiState.mode == WaveMode.TRANSVERSE) {
            R.string.motion_transverse_emphasis
        } else {
            R.string.motion_longitudinal_emphasis
        }
    )
    val suffix = stringResource(R.string.motion_suffix)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = SlateVoid,
        border = BorderStroke(1.dp, SlateBorder)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = TextMuted)) {
                        append(prefix)
                    }
                    withStyle(SpanStyle(color = TextPrimary, fontWeight = FontWeight.SemiBold)) {
                        append(emphasis)
                    }
                    withStyle(SpanStyle(color = TextMuted)) {
                        append(suffix)
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag("text_motion_desc")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.label_wave_speed),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted
                )
                Text(
                    text = "${uiState.waveSpeed} px/s",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = ElectricCyan,
                    modifier = Modifier.testTag("text_wave_speed")
                )
            }
        }
    }
}
