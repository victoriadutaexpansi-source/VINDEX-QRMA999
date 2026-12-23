package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClinicalStatus
import com.example.data.DataSource
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurface
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TelemetryValueLarge
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald

@Composable
fun ClinicalPanelCard(
    modifier: Modifier = Modifier,
    borderColor: Color = ClinicalBorder,
    backgroundColor: Color = ClinicalSurface,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
    ) {
        content()
    }
}

@Composable
fun StatusPill(
    status: ClinicalStatus,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = status.containerColor,
        border = BorderStroke(1.dp, status.color.copy(alpha = 0.45f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(status.color),
            )
            Text(
                text = status.label,
                style = MaterialTheme.typography.labelSmall,
                color = status.color,
                maxLines = 1,
                softWrap = false,
            )
        }
    }
}

@Composable
fun SimulationModeBanner(
    source: DataSource,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = if (source == DataSource.MANUAL_LAB) VitalEmerald else SurgicalCyan
    val container = if (source == DataSource.MANUAL_LAB) {
        VitalEmerald.copy(alpha = 0.14f)
    } else {
        SurgicalCyanContainer
    }
    val label = if (source == DataSource.MANUAL_LAB) {
        "DATA LAB MANUAL"
    } else {
        stringResource(R.string.badge_simulation_mode)
    }

    Row(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .background(container)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .testTag("simulation_badge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Icon(
            imageVector = if (source == DataSource.MANUAL_LAB) Icons.Default.Biotech else Icons.Rounded.Science,
            contentDescription = label,
            tint = accent,
            modifier = Modifier.size(14.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = accent,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
        )
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = "Informasi mode data",
            tint = accent.copy(alpha = 0.85f),
            modifier = Modifier.size(13.dp),
        )
    }
}

@Composable
fun SimulationDisclaimerDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = ClinicalSurfaceElevated,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Science,
                contentDescription = null,
                tint = SurgicalCyan,
            )
        },
        title = {
            Text(
                text = stringResource(R.string.disclaimer_title),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.disclaimer_body),
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("disclaimer_close_button"),
            ) {
                Text(
                    text = stringResource(R.string.action_close),
                    color = SurgicalCyan,
                )
            }
        },
    )
}

@Composable
fun RadialScoreGauge(
    score: Int,
    status: ClinicalStatus,
    subtitle: String,
    size: Dp = 128.dp,
    strokeWidth: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    val animatedProgress by animateFloatAsState(
        targetValue = (score / 100f).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 650),
        label = "scoreGauge",
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.size(size)) {
            val strokePx = strokeWidth.toPx()
            val inset = strokePx / 2f + 2f
            val arcSize = Size(this.size.width - inset * 2f, this.size.height - inset * 2f)
            val topLeft = Offset(inset, inset)

            // Background track
            drawArc(
                color = ClinicalBorder.copy(alpha = 0.7f),
                startAngle = 135f,
                sweepAngle = 270f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
            // Value glow arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(status.color.copy(alpha = 0.55f), status.color, SurgicalCyan),
                ),
                startAngle = 135f,
                sweepAngle = 270f * animatedProgress,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round),
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$score",
                style = TelemetryValueLarge,
                color = TextPrimary,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = status.color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun ReferenceRangeBar(
    value: Float,
    minValue: Float,
    normalHigh: Float,
    borderlineHigh: Float,
    maxValue: Float,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val fraction = ((value - minValue) / (maxValue - minValue)).coerceIn(0.02f, 0.98f)
    val normalEnd = ((normalHigh - minValue) / (maxValue - minValue)).coerceIn(0.1f, 0.9f)
    val borderlineEnd = ((borderlineHigh - minValue) / (maxValue - minValue)).coerceIn(normalEnd + 0.05f, 0.95f)

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(18.dp),
        ) {
            val barHeight = 6.dp.toPx()
            val barTop = (size.height - barHeight) / 2f
            val radius = CornerRadius(barHeight / 2f, barHeight / 2f)

            // Normal zone
            drawRoundRect(
                color = VitalEmerald.copy(alpha = 0.38f),
                topLeft = Offset(0f, barTop),
                size = Size(size.width * normalEnd, barHeight),
                cornerRadius = radius,
            )
            // Borderline zone
            drawRoundRect(
                color = Color(0xFFFFB703).copy(alpha = 0.42f),
                topLeft = Offset(size.width * normalEnd + 2f, barTop),
                size = Size(size.width * (borderlineEnd - normalEnd) - 2f, barHeight),
                cornerRadius = radius,
            )
            // High zone
            drawRoundRect(
                color = Color(0xFFFF4D6D).copy(alpha = 0.45f),
                topLeft = Offset(size.width * borderlineEnd + 2f, barTop),
                size = Size(size.width * (1f - borderlineEnd) - 2f, barHeight),
                cornerRadius = radius,
            )

            // Active marker needle
            val markerX = size.width * fraction
            drawCircle(
                color = accentColor.copy(alpha = 0.35f),
                radius = 9.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
            )
            drawCircle(
                color = accentColor,
                radius = 5.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
            )
            drawCircle(
                color = Color.White,
                radius = 2.dp.toPx(),
                center = Offset(markerX, size.height / 2f),
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = formatClean(minValue),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
            Text(
                text = "Normal ≤ ${formatClean(normalHigh)}",
                style = MaterialTheme.typography.labelSmall,
                color = VitalEmerald.copy(alpha = 0.9f),
            )
            Text(
                text = formatClean(maxValue),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
            )
        }
    }
}

private fun formatClean(v: Float): String {
    return if (v % 1f == 0f) v.toInt().toString() else String.format(java.util.Locale.US, "%.1f", v)
}

@Composable
fun SectionEyebrow(
    label: String,
    accent: Color = SurgicalCyan,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .width(3.dp)
                .height(14.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(accent),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelMedium,
            color = accent,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
