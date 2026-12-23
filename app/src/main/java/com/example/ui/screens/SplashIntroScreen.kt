package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalGridLine
import com.example.ui.theme.ClinicalSurface
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.MetabolicViolet
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

@Composable
fun SplashIntroScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val bootProgress = remember { Animatable(0f) }
    val titleAlpha = remember { Animatable(0f) }
    val titleScale = remember { Animatable(0.88f) }
    val badgeAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        titleAlpha.animateTo(1f, tween(durationMillis = 650, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        titleScale.animateTo(1f, tween(durationMillis = 820, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        delay(280L)
        badgeAlpha.animateTo(1f, tween(durationMillis = 550, easing = FastOutSlowInEasing))
    }
    LaunchedEffect(Unit) {
        bootProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 3100, easing = FastOutSlowInEasing),
        )
        delay(320L)
        onFinished()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "qrmaSplash")
    val outerRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "outerRotation",
    )
    val innerRotation by infiniteTransition.animateFloat(
        initialValue = 360f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing), RepeatMode.Restart),
        label = "innerRotation",
    )
    val pulseFactor by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1500, easing = LinearEasing), RepeatMode.Restart),
        label = "pulseFactor",
    )
    val wavePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "wavePhase",
    )
    val scanSweep by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "scanSweep",
    )

    val p = bootProgress.value
    val statusText = when {
        p < 0.30f -> "Inisialisasi modul sensor kuantum..."
        p < 0.62f -> "Kalibrasi spektrum resonansi & EKG..."
        p < 0.88f -> "Menyiapkan pemetaan 12 organ tubuh..."
        else -> "Sistem QRMA 999 siap digunakan"
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(Color(0xFF071B2C), ClinicalBackground, Color(0xFF02060D)),
                    radius = 1200f,
                ),
            )
            .testTag("splash_intro_screen"),
    ) {
        // Fullscreen Animated Quantum Grid, HUD Brackets, Radar Rings & Resonance Wave
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f

            // Subtle clinical grid
            val step = 48.dp.toPx()
            var gx = 0f
            while (gx < w) {
                drawLine(ClinicalGridLine.copy(alpha = 0.42f), Offset(gx, 0f), Offset(gx, h), 1f)
                gx += step
            }
            var gy = 0f
            while (gy < h) {
                drawLine(ClinicalGridLine.copy(alpha = 0.42f), Offset(0f, gy), Offset(w, gy), 1f)
                gy += step
            }

            // Sweeping horizontal laser scanline
            val scanY = h * scanSweep
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, SurgicalCyan.copy(alpha = 0.08f), Color.Transparent),
                    startY = scanY - 36.dp.toPx(),
                    endY = scanY + 36.dp.toPx(),
                ),
                topLeft = Offset(0f, scanY - 36.dp.toPx()),
                size = Size(w, 72.dp.toPx()),
            )
            drawLine(
                color = SurgicalCyan.copy(alpha = 0.32f),
                start = Offset(0f, scanY),
                end = Offset(w, scanY),
                strokeWidth = 1.4.dp.toPx(),
            )

            // Live Quantum Resonance / ECG Pulse Wave across horizon
            val path = Path()
            val samples = 180
            for (i in 0..samples) {
                val nx = i.toFloat() / samples
                val x = nx * w
                val t = ((nx * 2.6f) + wavePhase * 2f) % 1f
                val pqrst =
                    0.16f * exp(-((t - 0.18f) * (t - 0.18f)) / 0.0012f) -
                        0.20f * exp(-((t - 0.33f) * (t - 0.33f)) / 0.0003f) +
                        1.0f * exp(-((t - 0.36f) * (t - 0.36f)) / 0.00035f) -
                        0.32f * exp(-((t - 0.39f) * (t - 0.39f)) / 0.0003f) +
                        0.26f * exp(-((t - 0.58f) * (t - 0.58f)) / 0.0028f)
                val carrier = sin((nx * 14f + wavePhase * 4f) * PI).toFloat() * 0.08f
                val y = cy - (pqrst * 46.dp.toPx() + carrier * 18.dp.toPx())
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(
                path = path,
                color = SurgicalCyan.copy(alpha = 0.16f),
                style = Stroke(width = 6.dp.toPx(), cap = StrokeCap.Round),
            )
            drawPath(
                path = path,
                color = VitalEmerald.copy(alpha = 0.36f),
                style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round),
            )

            // Concentric Quantum Radar Rings
            val baseR = minOf(w, h) * 0.34f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(SurgicalCyan.copy(alpha = 0.16f), MetabolicViolet.copy(alpha = 0.06f), Color.Transparent),
                    center = Offset(cx, cy),
                    radius = baseR * 1.45f,
                ),
                center = Offset(cx, cy),
                radius = baseR * 1.45f,
            )

            // Expanding resonance ping
            drawCircle(
                color = SurgicalCyan.copy(alpha = (1f - pulseFactor) * 0.45f),
                radius = baseR * (0.45f + pulseFactor * 0.95f),
                center = Offset(cx, cy),
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // Outer rotating dashed ring
            rotate(degrees = outerRotation, pivot = Offset(cx, cy)) {
                drawCircle(
                    color = SurgicalCyan.copy(alpha = 0.42f),
                    radius = baseR * 1.18f,
                    center = Offset(cx, cy),
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 14f), 0f),
                    ),
                )
                for (i in 0 until 24) {
                    val rad = (i * 15.0) * PI / 180.0
                    val inner = if (i % 3 == 0) baseR * 1.07f else baseR * 1.11f
                    val outer = baseR * 1.15f
                    drawLine(
                        color = if (i % 3 == 0) VitalEmerald.copy(alpha = 0.68f) else SurgicalCyan.copy(alpha = 0.30f),
                        start = Offset(cx + (cos(rad) * inner).toFloat(), cy + (sin(rad) * inner).toFloat()),
                        end = Offset(cx + (cos(rad) * outer).toFloat(), cy + (sin(rad) * outer).toFloat()),
                        strokeWidth = if (i % 3 == 0) 2.2.dp.toPx() else 1.dp.toPx(),
                    )
                }
            }

            // Inner counter-rotating arc ring
            rotate(degrees = innerRotation, pivot = Offset(cx, cy)) {
                val arcSize = Size(baseR * 1.88f, baseR * 1.88f)
                val arcTopLeft = Offset(cx - baseR * 0.94f, cy - baseR * 0.94f)
                drawArc(
                    color = MetabolicViolet.copy(alpha = 0.55f),
                    startAngle = 0f,
                    sweepAngle = 78f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = VitalEmerald.copy(alpha = 0.60f),
                    startAngle = 120f,
                    sweepAngle = 62f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                )
                drawArc(
                    color = SurgicalCyan.copy(alpha = 0.65f),
                    startAngle = 240f,
                    sweepAngle = 82f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Corner HUD surgical brackets
            val pad = 22.dp.toPx()
            val len = 28.dp.toPx()
            val bColor = SurgicalCyan.copy(alpha = 0.55f)
            val bStroke = 2.dp.toPx()
            // Top-left
            drawLine(bColor, Offset(pad, pad), Offset(pad + len, pad), bStroke)
            drawLine(bColor, Offset(pad, pad), Offset(pad, pad + len), bStroke)
            // Top-right
            drawLine(bColor, Offset(w - pad, pad), Offset(w - pad - len, pad), bStroke)
            drawLine(bColor, Offset(w - pad, pad), Offset(w - pad, pad + len), bStroke)
            // Bottom-left
            drawLine(bColor, Offset(pad, h - pad), Offset(pad + len, h - pad), bStroke)
            drawLine(bColor, Offset(pad, h - pad), Offset(pad, h - pad - len), bStroke)
            // Bottom-right
            drawLine(bColor, Offset(w - pad, h - pad), Offset(w - pad - len, h - pad), bStroke)
            drawLine(bColor, Offset(w - pad, h - pad), Offset(w - pad, h - pad - len), bStroke)
        }

        // Foreground Content
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 16.dp),
        ) {
            // Skip button (top-right, >=48dp touch target)
            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onFinished)
                    .testTag("splash_skip_button"),
                shape = RoundedCornerShape(50),
                color = ClinicalSurface.copy(alpha = 0.80f),
                border = BorderStroke(1.dp, ClinicalBorder),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = stringResource(R.string.splash_skip),
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = "Lewati animasi pembuka",
                        tint = SurgicalCyan,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            // Center Branding Identity
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 26.dp)
                    .widthIn(max = 680.dp)
                    .scale(titleScale.value)
                    .alpha(titleAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Uploaded Company Logo inside Pulsing Quantum Halo
                Box(
                    modifier = Modifier.size(118.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SurgicalCyan.copy(alpha = 0.42f * (1f - pulseFactor * 0.4f)),
                                    VitalEmerald.copy(alpha = 0.16f),
                                    Color.Transparent,
                                ),
                            ),
                            radius = size.minDimension * 0.56f,
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = BorderStroke(
                            width = 2.5.dp,
                            brush = Brush.sweepGradient(
                                colors = listOf(SurgicalCyan, VitalEmerald, MetabolicViolet, SurgicalCyan),
                            ),
                        ),
                        shadowElevation = 12.dp,
                        modifier = Modifier.size(102.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.logo_vde_splash),
                            contentDescription = "Logo PT. Victoria Duta Expansi",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(2.dp)
                                .clip(CircleShape),
                        )
                    }
                }

                // Exact Requested Title
                Text(
                    text = stringResource(R.string.splash_title),
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp,
                    lineHeight = 28.sp,
                    letterSpacing = 2.2.sp,
                    color = TextPrimary,
                    textAlign = TextAlign.Center,
                )

                // Glowing QRMA 999 Monospace Badge
                Surface(
                    modifier = Modifier.alpha(badgeAlpha.value),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFF062535),
                    border = BorderStroke(
                        width = 1.4.dp,
                        brush = Brush.horizontalGradient(
                            colors = listOf(SurgicalCyan, VitalEmerald, MetabolicViolet),
                        ),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(VitalEmerald),
                        )
                        Text(
                            text = stringResource(R.string.splash_code),
                            fontFamily = MonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            letterSpacing = 4.sp,
                            color = SurgicalCyan,
                        )
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(VitalEmerald),
                        )
                    }
                }

                Text(
                    text = stringResource(R.string.splash_subtitle),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.2.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.alpha(badgeAlpha.value),
                )
            }

            // Bottom Boot Progress Bar
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "${(p * 100).toInt()}%",
                        fontFamily = MonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = SurgicalCyan,
                    )
                }
                LinearProgressIndicator(
                    progress = { p.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = SurgicalCyan,
                    trackColor = ClinicalBorder,
                    strokeCap = StrokeCap.Round,
                )
                Text(
                    text = "QUANTUM RESONANSI • VISUALISASI DIAGNOSTIK",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontSize = 9.sp,
                    letterSpacing = 1.2.sp,
                )
            }
        }
    }
}
