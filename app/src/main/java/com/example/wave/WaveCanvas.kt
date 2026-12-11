package com.example.wave

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.AmberVector
import com.example.ui.theme.CoralRose
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.InterFontFamily
import com.example.ui.theme.ObsidianCanvas
import com.example.ui.theme.SlateBorder
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun WaveSimulationCanvas(
    uiState: WaveUiState,
    onSelectTrackedParticle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    canvasHeight: Dp = 280.dp
) {
    var simulationTime by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(uiState.resetSignal) {
        simulationTime = 0f
    }

    LaunchedEffect(uiState.isPaused, uiState.resetSignal) {
        if (!uiState.isPaused) {
            var lastFrameNanos = 0L
            while (true) {
                withFrameNanos { frameNanos ->
                    if (lastFrameNanos != 0L) {
                        val dt = ((frameNanos - lastFrameNanos) / 1_000_000_000f)
                            .coerceIn(0f, 0.05f)
                        simulationTime += dt
                    }
                    lastFrameNanos = frameNanos
                }
            }
        }
    }

    val textMeasurer = rememberTextMeasurer()
    val propagationLabel = stringResource(R.string.legend_propagation)
    val canvasDescription = stringResource(R.string.cd_wave_canvas)
    val labelStyle = TextStyle(
        color = AmberVector,
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp
    )

    val shape = RoundedCornerShape(12.dp)

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(canvasHeight)
            .clip(shape)
            .background(ObsidianCanvas)
            .border(1.dp, SlateBorder, shape)
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val marginX = 24.dp.toPx()
                    val activeWidth = (size.width - marginX * 2f).coerceAtLeast(1f)
                    val normalized = ((tapOffset.x - marginX) / activeWidth).coerceIn(0f, 1f)
                    val nearestIndex = (normalized * (WaveUiState.NUM_COLUMNS - 1)).roundToInt()
                    onSelectTrackedParticle(nearestIndex)
                }
            }
            .semantics { contentDescription = canvasDescription }
            .testTag("wave_canvas")
    ) {
        val marginX = 24.dp.toPx()
        val activeWidth = (size.width - marginX * 2f).coerceAtLeast(1f)
        val centerY = size.height * 0.54f

        drawOscilloscopeGrid(
            marginX = marginX,
            centerY = centerY
        )

        drawPropagationHeader(
            textMeasurer = textMeasurer,
            label = propagationLabel,
            labelStyle = labelStyle,
            marginX = marginX
        )

        // Equilibrium dashed reference line
        drawLine(
            color = SlateBorder,
            start = Offset(marginX, centerY),
            end = Offset(size.width - marginX, centerY),
            strokeWidth = 1.25.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(
                floatArrayOf(6.dp.toPx(), 6.dp.toPx()),
                0f
            )
        )

        val numCols = WaveUiState.NUM_COLUMNS
        val colSpacingPx = activeWidth / (numCols - 1)
        val logicalStep = WaveUiState.LOGICAL_WAVE_SPAN / (numCols - 1)
        val k = uiState.waveNumber
        val omega = uiState.angularFrequency
        val trackedIndex = uiState.trackedParticleIndex

        if (uiState.mode == WaveMode.TRANSVERSE) {
            // Scale amplitude cleanly to available canvas height while matching 10..85 px ratio
            val maxVisualAmpPx = size.height * 0.34f
            val ampPx = maxVisualAmpPx * (uiState.amplitude / WaveUiState.MAX_AMPLITUDE)

            // Connecting medium string curve
            val wavePath = Path()
            for (i in 0 until numCols) {
                val xPx = marginX + i * colSpacingPx
                val logicalX = i * logicalStep
                val dy = WavePhysics.phaseDisplacement(
                    maxDisplacement = ampPx,
                    waveNumber = k,
                    logicalX = logicalX,
                    angularFrequency = omega,
                    timeSeconds = simulationTime
                )
                val yPx = centerY - dy
                if (i == 0) {
                    wavePath.moveTo(xPx, yPx)
                } else {
                    wavePath.lineTo(xPx, yPx)
                }
            }
            drawPath(
                path = wavePath,
                color = ElectricCyan.copy(alpha = 0.38f),
                style = Stroke(
                    width = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Vertical guide track for the tracked particle
            val trackedXPx = marginX + trackedIndex * colSpacingPx
            val guideExtent = ampPx + 8.dp.toPx()
            drawLine(
                color = CoralRose.copy(alpha = 0.55f),
                start = Offset(trackedXPx, centerY - guideExtent),
                end = Offset(trackedXPx, centerY + guideExtent),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )

            // Draw medium particles and tracked particle
            val normalRadius = 4.dp.toPx()
            val trackedRadius = 6.5.dp.toPx()
            val glowRadius = 12.dp.toPx()

            for (i in 0 until numCols) {
                val xPx = marginX + i * colSpacingPx
                val logicalX = i * logicalStep
                val dy = WavePhysics.phaseDisplacement(
                    maxDisplacement = ampPx,
                    waveNumber = k,
                    logicalX = logicalX,
                    angularFrequency = omega,
                    timeSeconds = simulationTime
                )
                val center = Offset(xPx, centerY - dy)

                if (i == trackedIndex) {
                    drawCircle(
                        color = CoralRose.copy(alpha = 0.25f),
                        radius = glowRadius,
                        center = center
                    )
                    drawCircle(
                        color = CoralRose,
                        radius = trackedRadius,
                        center = center
                    )
                } else {
                    drawCircle(
                        color = ElectricCyan,
                        radius = normalRadius,
                        center = center
                    )
                }
            }
        } else {
            // Longitudinal mode: 5 rows of particles showing compressions and rarefactions
            val rowOffsetsDp = floatArrayOf(-44f, -22f, 0f, 22f, 44f)
            val maxDispPx = min(
                colSpacingPx * 0.88f,
                colSpacingPx * 0.95f * (uiState.amplitude / WaveUiState.MAX_AMPLITUDE)
            )

            // Horizontal guide track for tracked particle on middle row
            val trackedBaseXPx = marginX + trackedIndex * colSpacingPx
            val guideExtent = maxDispPx + 8.dp.toPx()
            drawLine(
                color = CoralRose.copy(alpha = 0.55f),
                start = Offset(trackedBaseXPx - guideExtent, centerY),
                end = Offset(trackedBaseXPx + guideExtent, centerY),
                strokeWidth = 1.8.dp.toPx(),
                cap = StrokeCap.Round
            )

            val normalRadius = 3.7.dp.toPx()
            val trackedRadius = 6.5.dp.toPx()
            val glowRadius = 12.dp.toPx()

            for (rIndex in rowOffsetsDp.indices) {
                val yPx = centerY + rowOffsetsDp[rIndex].dp.toPx()
                val isMiddleRow = rIndex == 2

                for (i in 0 until numCols) {
                    val baseXPx = marginX + i * colSpacingPx
                    val logicalX = i * logicalStep
                    val dx = WavePhysics.phaseDisplacement(
                        maxDisplacement = maxDispPx,
                        waveNumber = k,
                        logicalX = logicalX,
                        angularFrequency = omega,
                        timeSeconds = simulationTime
                    )
                    val xPx = baseXPx + dx
                    val center = Offset(xPx, yPx)

                    if (isMiddleRow && i == trackedIndex) {
                        drawCircle(
                            color = CoralRose.copy(alpha = 0.25f),
                            radius = glowRadius,
                            center = center
                        )
                        drawCircle(
                            color = CoralRose,
                            radius = trackedRadius,
                            center = center
                        )
                    } else {
                        val compression = WavePhysics.compressionFactor(
                            waveNumber = k,
                            logicalX = logicalX,
                            angularFrequency = omega,
                            timeSeconds = simulationTime
                        )
                        // Subtle brightness emphasis in compression zones
                        val alpha = (0.72f + 0.28f * ((compression + 1f) * 0.5f)).coerceIn(0.65f, 1f)
                        drawCircle(
                            color = ElectricCyan.copy(alpha = alpha),
                            radius = normalRadius,
                            center = center
                        )
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawOscilloscopeGrid(
    marginX: Float,
    centerY: Float
) {
    val gridColor = SlateBorder.copy(alpha = 0.24f)
    val verticalDivs = 8
    val activeWidth = size.width - marginX * 2f
    val stepX = activeWidth / verticalDivs
    val strokeW = 0.8.dp.toPx()

    for (i in 0..verticalDivs) {
        val x = marginX + i * stepX
        drawLine(
            color = gridColor,
            start = Offset(x, 38.dp.toPx()),
            end = Offset(x, size.height - 14.dp.toPx()),
            strokeWidth = strokeW
        )
    }

    val halfSpan = (size.height - 56.dp.toPx()) * 0.35f
    for (factor in floatArrayOf(-1f, -0.5f, 0.5f, 1f)) {
        val y = centerY + factor * halfSpan
        drawLine(
            color = gridColor,
            start = Offset(marginX, y),
            end = Offset(size.width - marginX, y),
            strokeWidth = strokeW
        )
    }
}

private fun DrawScope.drawPropagationHeader(
    textMeasurer: TextMeasurer,
    label: String,
    labelStyle: TextStyle,
    marginX: Float
) {
    val measured = textMeasurer.measure(text = label, style = labelStyle)
    val textTop = 10.dp.toPx()
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(marginX, textTop)
    )

    val arrowStartX = marginX + measured.size.width + 10.dp.toPx()
    val arrowEndX = (arrowStartX + 76.dp.toPx()).coerceAtMost(size.width - marginX)
    if (arrowEndX > arrowStartX + 18.dp.toPx()) {
        val arrowY = textTop + measured.size.height / 2f
        drawVectorArrow(
            start = Offset(arrowStartX, arrowY),
            end = Offset(arrowEndX, arrowY),
            color = AmberVector,
            strokeWidth = 2.dp.toPx(),
            headSize = 7.dp.toPx()
        )
    }
}

private fun DrawScope.drawVectorArrow(
    start: Offset,
    end: Offset,
    color: Color,
    strokeWidth: Float,
    headSize: Float
) {
    drawLine(
        color = color,
        start = start,
        end = end,
        strokeWidth = strokeWidth,
        cap = StrokeCap.Round
    )
    val angle = atan2(end.y - start.y, end.x - start.x)
    val arrowAngle = (PI / 6.0).toFloat()

    val p1 = Offset(
        end.x - headSize * cos(angle - arrowAngle),
        end.y - headSize * sin(angle - arrowAngle)
    )
    val p2 = Offset(
        end.x - headSize * cos(angle + arrowAngle),
        end.y - headSize * sin(angle + arrowAngle)
    )
    val headPath = Path().apply {
        moveTo(end.x, end.y)
        lineTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        close()
    }
    drawPath(path = headPath, color = color)
}
