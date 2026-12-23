package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.ui.theme.ClinicalGridLine
import com.example.ui.theme.ClinicalGridMajor
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

enum class WaveformType {
    ECG,
    SPO2,
    BLOOD_PRESSURE,
}

/**
 * Generates mathematically modeled clinical physiology waveform samples in range [-1f, 1f]:
 * - ECG: authentic Lead II P-Q-R-S-T cardiac complex
 * - SPO2: photoplethysmograph arterial pulse with systolic peak and dicrotic notch
 * - BLOOD_PRESSURE: sharp arterial upstroke, systolic dome, dicrotic notch, diastolic runoff
 */
fun sampleWaveform(type: WaveformType, cyclePhase: Float, intensity: Float = 1f): Float {
    val t = ((cyclePhase % 1f) + 1f) % 1f
    val raw = when (type) {
        WaveformType.ECG -> {
            val p = 0.14f * gaussian(t, 0.16f, 0.032f)
            val q = -0.16f * gaussian(t, 0.275f, 0.013f)
            val r = 0.96f * gaussian(t, 0.305f, 0.013f)
            val s = -0.28f * gaussian(t, 0.335f, 0.014f)
            val tWave = 0.24f * gaussian(t, 0.56f, 0.052f)
            val baseline = 0.018f * sin(t * 2f * PI.toFloat())
            p + q + r + s + tWave + baseline
        }

        WaveformType.SPO2 -> {
            val systolic = 0.92f * gaussian(t, 0.22f, 0.095f)
            val notchDip = -0.18f * gaussian(t, 0.41f, 0.032f)
            val dicrotic = 0.42f * gaussian(t, 0.49f, 0.090f)
            val tail = 0.10f * gaussian(t, 0.68f, 0.12f)
            ((systolic + notchDip + dicrotic + tail) * 1.45f) - 0.55f
        }

        WaveformType.BLOOD_PRESSURE -> {
            val upstroke = 0.95f * gaussian(t, 0.20f, 0.055f)
            val shoulder = 0.48f * gaussian(t, 0.31f, 0.075f)
            val notch = -0.16f * gaussian(t, 0.40f, 0.025f)
            val dicroticPeak = 0.36f * gaussian(t, 0.47f, 0.068f)
            val runoff = if (t > 0.47f) {
                0.28f * exp(-((t - 0.47f) * 4.5f).toDouble()).toFloat()
            } else 0f
            ((upstroke + shoulder + notch + dicroticPeak + runoff) * 1.25f) - 0.58f
        }
    }
    return (raw * intensity).coerceIn(-1f, 1f)
}

private fun gaussian(x: Float, mean: Float, sigma: Float): Float {
    val diff = (x - mean) / sigma
    return exp((-0.5f * diff * diff).toDouble()).toFloat()
}

@Composable
fun MedicalWaveformCanvas(
    type: WaveformType,
    phase: Float,
    color: Color,
    cyclesVisible: Float,
    isScanning: Boolean,
    isFlatline: Boolean = false,
    amplitudeScale: Float = 1f,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        // Millimeter medical monitor grid
        val cols = 12
        val rows = 4
        for (i in 1 until cols) {
            val x = w * i / cols
            val isMajor = i % 3 == 0
            drawLine(
                color = if (isMajor) ClinicalGridMajor.copy(alpha = 0.65f) else ClinicalGridLine.copy(alpha = 0.45f),
                start = Offset(x, 0f),
                end = Offset(x, h),
                strokeWidth = if (isMajor) 1.2f else 0.7f,
            )
        }
        for (j in 1 until rows) {
            val y = h * j / rows
            val isCenter = j == rows / 2
            drawLine(
                color = if (isCenter) ClinicalGridMajor.copy(alpha = 0.75f) else ClinicalGridLine.copy(alpha = 0.45f),
                start = Offset(0f, y),
                end = Offset(w, y),
                strokeWidth = if (isCenter) 1.3f else 0.7f,
            )
        }

        val centerY = h * 0.54f
        val effectiveAmp = if (isFlatline) 0f else amplitudeScale.coerceIn(0f, 1f)

        // Flat baseline when no scan is running / waiting before scan starts
        if (effectiveAmp <= 0.005f) {
            drawLine(
                color = color.copy(alpha = 0.22f),
                start = Offset(0f, centerY),
                end = Offset(w, centerY),
                strokeWidth = 7f,
                cap = StrokeCap.Round,
            )
            drawLine(
                color = color.copy(alpha = 0.68f),
                start = Offset(0f, centerY),
                end = Offset(w, centerY),
                strokeWidth = 2.4f,
                cap = StrokeCap.Round,
            )
            val dotX = w * 0.96f
            drawCircle(color = color.copy(alpha = 0.22f), radius = 8f, center = Offset(dotX, centerY))
            drawCircle(color = color.copy(alpha = 0.85f), radius = 4f, center = Offset(dotX, centerY))
            return@Canvas
        }

        val samples = 160
        val amplitude = h * (if (type == WaveformType.ECG) 0.40f else 0.34f) * effectiveAmp
        val intensity = if (isScanning) 1.0f else 0.90f

        val fullPath = Path()
        val glowFillPath = Path()
        val leadFraction = ((phase % 1f) + 1f) % 1f
        val leadX = w * leadFraction
        var leadY = centerY

        // Draw segmented sweep trail with phosphor fade gap ahead of cursor
        val gapWidth = w * 0.06f

        val segmentPaths = mutableListOf<Pair<Path, Float>>()
        var currentPath = Path()
        var started = false

        for (i in 0..samples) {
            val xFrac = i.toFloat() / samples
            val x = xFrac * w
            val distanceBehind = ((leadFraction - xFrac) % 1f + 1f) % 1f
            val isInGap = xFrac > leadFraction && (x - leadX) < gapWidth

            val yVal = sampleWaveform(type, xFrac * cyclesVisible + phase * 0.15f, intensity)
            val y = centerY - yVal * amplitude

            if (i == 0) {
                fullPath.moveTo(x, y)
                glowFillPath.moveTo(x, h)
                glowFillPath.lineTo(x, y)
            } else {
                fullPath.lineTo(x, y)
                glowFillPath.lineTo(x, y)
            }

            if (kotlin.math.abs(xFrac - leadFraction) <= 1f / samples) {
                leadY = y
            }

            if (isInGap) {
                if (started) {
                    segmentPaths.add(currentPath to 0.5f)
                    currentPath = Path()
                    started = false
                }
            } else {
                if (!started) {
                    currentPath.moveTo(x, y)
                    started = true
                } else {
                    currentPath.lineTo(x, y)
                }
                val alpha = (1f - distanceBehind * 0.68f).coerceIn(0.28f, 1f)
                if (i % 16 == 0 && i > 0) {
                    segmentPaths.add(currentPath to alpha)
                    currentPath = Path()
                    currentPath.moveTo(x, y)
                }
            }
        }
        if (started) {
            segmentPaths.add(currentPath to 0.9f)
        }

        glowFillPath.lineTo(w, h)
        glowFillPath.close()

        // Soft phosphor area fill under the curve
        drawPath(
            path = glowFillPath,
            brush = Brush.verticalGradient(
                colors = listOf(
                    color.copy(alpha = if (isScanning) 0.24f else 0.15f),
                    Color.Transparent,
                ),
                startY = h * 0.15f,
                endY = h,
            ),
        )

        // Outer neon halo stroke
        for ((seg, alpha) in segmentPaths) {
            drawPath(
                path = seg,
                color = color.copy(alpha = alpha * 0.25f),
                style = Stroke(width = 9f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }
        // Crisp primary trace
        for ((seg, alpha) in segmentPaths) {
            drawPath(
                path = seg,
                color = color.copy(alpha = alpha),
                style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round),
            )
        }

        // Sweep beam vertical hairline while active
        if (isScanning) {
            drawLine(
                color = color.copy(alpha = 0.22f),
                start = Offset(leadX, 0f),
                end = Offset(leadX, h),
                strokeWidth = 2.5f,
            )
        }

        // Leading glowing phosphor cursor dot
        drawCircle(
            color = color.copy(alpha = 0.28f),
            radius = if (isScanning) 14f else 10f,
            center = Offset(leadX, leadY),
        )
        drawCircle(
            color = color,
            radius = 5.5f,
            center = Offset(leadX, leadY),
        )
        drawCircle(
            color = Color.White,
            radius = 2.2f,
            center = Offset(leadX, leadY),
        )
    }
}
