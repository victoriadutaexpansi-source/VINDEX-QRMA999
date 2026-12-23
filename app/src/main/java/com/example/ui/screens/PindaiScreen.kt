package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.rounded.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ClinicalEvaluator
import com.example.data.ClinicalStatus
import com.example.data.OrganId
import com.example.data.OrganScanResult
import com.example.data.ScanPhase
import com.example.data.ScanProfile
import com.example.data.usb.QrmaUsbState
import com.example.data.usb.UsbConnectionStatus
import com.example.ui.VitaScanUiState
import com.example.ui.audio.MedicalBeepPlayer
import com.example.ui.components.ClinicalPanelCard
import com.example.ui.components.MedicalWaveformCanvas
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StatusPill
import com.example.ui.components.WaveformType
import com.example.ui.theme.ArterialAmber
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurface
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.ClinicalViewportBg
import com.example.ui.theme.MetabolicViolet
import com.example.ui.theme.PulseRose
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TelemetryValueMedium
import com.example.ui.theme.TelemetryValueSmall
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun PindaiScreen(
    uiState: VitaScanUiState,
    onStartOrStopScan: () -> Unit,
    onTogglePause: () -> Unit,
    onToggleSound: () -> Unit,
    onRequestUsbConnect: () -> Unit,
    onSelectProfile: (ScanProfile) -> Unit,
    onJumpToMetabolic: () -> Unit,
    onSelectOrgan: (OrganId) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptic = LocalHapticFeedback.current
    val vitals = uiState.snapshot.vitals
    val metabolic = uiState.snapshot.metabolic
    val organs = uiState.snapshot.organs

    val bpm = vitals.heartRateBpm.coerceIn(48, 150)
    val rr = vitals.respirationPerMin.coerceIn(10, 30)
    val paused = uiState.isWavesPaused
    val isScanning = uiState.isFullScanning || uiState.isOrganScanning
    val activeIdx = uiState.activeOrganIndex

    val isActivelyMeasuring = isScanning && !uiState.isWaitingForSensor
    val isScanFinished = uiState.scanPhase == ScanPhase.COMPLETE
    val hasStartedScan = isActivelyMeasuring || uiState.scanProgress > 0f || isScanFinished
    val showScanVisuals = isActivelyMeasuring
    val isFlatline = !isActivelyMeasuring && !isScanFinished

    val waveAmp by animateFloatAsState(
        targetValue = if (isFlatline) 0f else 1f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "waveAmp",
    )
    val rawRamp = when {
        isScanFinished -> 1f
        hasStartedScan -> uiState.scanProgress.coerceIn(0f, 1f)
        else -> 0f
    }
    val easedRamp by animateFloatAsState(
        targetValue = rawRamp,
        animationSpec = tween(durationMillis = 160, easing = FastOutSlowInEasing),
        label = "telemetryRamp",
    )

    // 60fps real-time oscilloscope phase clock (frozen when paused or flatline)
    var ecgPhase by remember { mutableFloatStateOf(0f) }
    var spo2Phase by remember { mutableFloatStateOf(0.25f) }
    var bpPhase by remember { mutableFloatStateOf(0.55f) }

    LaunchedEffect(paused, bpm, isActivelyMeasuring, isFlatline) {
        if (paused || isFlatline) return@LaunchedEffect
        var lastTime = 0L
        val speedBoost = if (isActivelyMeasuring) 1.35f else 1.0f
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastTime != 0L) {
                    val dt = ((frameNanos - lastTime) / 1_000_000_000f).coerceIn(0f, 0.05f)
                    val bps = (bpm / 60f) * speedBoost
                    ecgPhase = (ecgPhase + dt * bps * 0.24f) % 100f
                    spo2Phase = (spo2Phase + dt * bps * 0.22f) % 100f
                    bpPhase = (bpPhase + dt * bps * 0.23f) % 100f
                }
                lastTime = frameNanos
            }
        }
    }

    // Animated Organ Transfer / Spotlight State
    var focusedIndex by remember { mutableIntStateOf(0) }
    var isAutoCycling by remember { mutableStateOf(true) }
    var slideDirection by remember { mutableIntStateOf(1) }

    LaunchedEffect(activeIdx) {
        if (activeIdx != null) {
            slideDirection = if (activeIdx >= focusedIndex) 1 else -1
            focusedIndex = activeIdx
        }
    }

    LaunchedEffect(isAutoCycling, isScanning) {
        if (!isAutoCycling || isScanning) return@LaunchedEffect
        while (true) {
            delay(2400L)
            slideDirection = 1
            focusedIndex = (focusedIndex + 1) % OrganId.entries.size
        }
    }

    val thumbnailScrollState = rememberScrollState()
    LaunchedEffect(focusedIndex) {
        thumbnailScrollState.animateScrollTo((focusedIndex * 116).coerceAtLeast(0))
    }

    LaunchedEffect(activeIdx, isScanning) {
        if (isScanning && activeIdx != null) {
            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        }
    }

    // Medical monitor "tit..tit..tit" sound effect strictly while actively receiving sensor data
    val beepPlayer = remember { MedicalBeepPlayer() }
    DisposableEffect(Unit) {
        onDispose { beepPlayer.release() }
    }
    var wasScanningForSound by remember { mutableStateOf(false) }
    LaunchedEffect(isScanning, uiState.isWaitingForSensor, uiState.isSoundEnabled, uiState.scanPhase) {
        if (isScanning) {
            wasScanningForSound = true
            if (!uiState.isSoundEnabled || uiState.isWaitingForSensor) return@LaunchedEffect
            while (true) {
                if (uiState.scanPhase == ScanPhase.ORGANS) {
                    beepPlayer.playOrganBeep()
                    delay(360L)
                } else {
                    beepPlayer.playScanBeep()
                    delay(460L)
                }
            }
        } else if (wasScanningForSound) {
            wasScanningForSound = false
            if (uiState.isSoundEnabled && uiState.scanPhase == ScanPhase.COMPLETE) {
                beepPlayer.playCompleteChime()
            }
        }
    }

    // Unified physiological & holographic animations
    val infiniteTransition = rememberInfiniteTransition(label = "pindaiAnimations")
    val breathDuration = (60_000 / rr / 2).coerceIn(1200, 2600)
    val breathFactor by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(breathDuration, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "breathFactor",
    )
    val heartScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween((60_000 / bpm).coerceIn(300, 900) / 2, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "heartScale",
    )
    val lungScale by infiniteTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(animation = tween(breathDuration, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse),
        label = "lungScale",
    )
    val heartPulse by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween((60_000 / bpm).coerceIn(420, 1200), easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "heartPulse",
    )
    val pulseRing by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(1200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "pulseRing",
    )
    val energyFlow by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(animation = tween(2400, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "energyFlow",
    )
    val organScanSweep by infiniteTransition.animateFloat(
        initialValue = 0.08f,
        targetValue = 0.92f,
        animationSpec = infiniteRepeatable(animation = tween(1400, easing = LinearEasing), repeatMode = RepeatMode.Reverse),
        label = "organScanSweep",
    )
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(animation = tween(6500, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "orbitAngle",
    )
    val radarRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(animation = tween(5200, easing = LinearEasing), repeatMode = RepeatMode.Restart),
        label = "radarRotation",
    )

    val previewOrgan = OrganId.entries.getOrElse(focusedIndex) { OrganId.HEART }
    val targetLaserY = if (isScanning) uiState.laserBeamProgress else previewOrgan.anchorY
    val beamYFraction by animateFloatAsState(
        targetValue = targetLaserY.coerceIn(0.05f, 0.88f),
        animationSpec = tween(durationMillis = if (isScanning) 180 else 600, easing = FastOutSlowInEasing),
        label = "beamYFraction",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        // UNIFIED COMMAND BAR: Title "Pindai" + Status + Controls
        ClinicalPanelCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = if (isScanning) SurgicalCyan.copy(alpha = 0.78f) else ClinicalBorder,
            backgroundColor = ClinicalSurface,
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = stringResource(R.string.pindai_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = SurgicalCyanContainer,
                                border = BorderStroke(1.dp, SurgicalCyan.copy(alpha = 0.4f)),
                            ) {
                                Text(
                                    text = "${uiState.snapshot.patient.displayName} • ${uiState.snapshot.patient.age}th",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SurgicalCyan,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            uiState.isWaitingForSensor -> ArterialAmber
                                            isScanning -> SurgicalCyan
                                            paused -> ArterialAmber
                                            else -> VitalEmerald
                                        },
                                    ),
                            )
                            Text(
                                text = when {
                                    uiState.isWaitingForSensor -> "MENUNGGU SENSOR (${uiState.remainingScanSeconds}d)"
                                    isScanning -> "${uiState.remainingScanSeconds}d • ${(uiState.scanProgress * 100).toInt()}%"
                                    paused -> "DIJEDA"
                                    uiState.scanPhase == ScanPhase.COMPLETE -> "SELESAI"
                                    else -> "SIAGA • 60d"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    uiState.isWaitingForSensor -> ArterialAmber
                                    isScanning -> SurgicalCyan
                                    else -> VitalEmerald
                                },
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = when {
                                uiState.isWaitingForSensor && !uiState.usbState.isConnected ->
                                    "Colokkan USB QRMA (5608:0808) & genggam batang sensor"
                                uiState.isWaitingForSensor ->
                                    "USB terhubung • Genggam sensor untuk menjalankan hitung mundur 60d"
                                uiState.usbState.isHandHolding && uiState.usbState.latestReading != null ->
                                    "Sensor aktif (${uiState.usbState.latestReading.rawHex}) • ${uiState.scanPhase.label}"
                                else -> uiState.scanPhase.label
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (uiState.isWaitingForSensor) ArterialAmber else TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Clickable USB QRMA Status Pill
                    val usbColor = when {
                        uiState.usbState.isHandHolding -> VitalEmerald
                        uiState.usbState.isConnected -> SurgicalCyan
                        uiState.usbState.status == UsbConnectionStatus.PERMISSION_REQUIRED -> ArterialAmber
                        else -> TextMuted
                    }
                    val usbText = when {
                        uiState.usbState.isHandHolding -> "GENGGAM"
                        uiState.usbState.isConnected -> "USB SIAP"
                        uiState.usbState.status == UsbConnectionStatus.PERMISSION_REQUIRED -> "IZIN USB"
                        uiState.usbState.status == UsbConnectionStatus.CONNECTING -> "HUBUNG..."
                        else -> "USB OFF"
                    }
                    Surface(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onRequestUsbConnect)
                            .testTag("usb_status_button"),
                        shape = RoundedCornerShape(10.dp),
                        color = ClinicalBackground,
                        border = BorderStroke(1.dp, usbColor.copy(alpha = 0.65f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Usb,
                                contentDescription = "Hubungkan USB QRMA",
                                tint = usbColor,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = usbText,
                                style = MaterialTheme.typography.labelSmall,
                                color = usbColor,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                            )
                        }
                    }

                    // Holistic Score Badge
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ClinicalBackground,
                        border = BorderStroke(1.dp, ClinicalBorder),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Text("SKOR", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            val dispScore = (uiState.snapshot.holisticScore * easedRamp).roundToInt()
                            Text(
                                text = if (!hasStartedScan) "-" else "$dispScore",
                                style = TelemetryValueSmall.copy(
                                    color = if (!hasStartedScan) TextMuted else ClinicalEvaluator.evaluateScore(uiState.snapshot.holisticScore).color,
                                ),
                            )
                        }
                    }

                    Button(
                        onClick = onStartOrStopScan,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("start_scan_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isScanning) PulseRose else SurgicalCyan,
                            contentColor = if (isScanning) Color.White else ClinicalBackground,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Icon(
                            imageVector = if (isScanning) Icons.Default.Stop else Icons.Default.Radar,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isScanning) "Stop" else "Pindai",
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ClinicalSurfaceElevated,
                        border = BorderStroke(
                            1.dp,
                            if (uiState.isSoundEnabled) SurgicalCyan.copy(alpha = 0.45f) else ClinicalBorder,
                        ),
                    ) {
                        IconButton(
                            onClick = onToggleSound,
                            modifier = Modifier.testTag("toggle_scan_sound_button"),
                        ) {
                            Icon(
                                imageVector = if (uiState.isSoundEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = if (uiState.isSoundEnabled) "Matikan suara pemindaian" else "Aktifkan suara pemindaian",
                                tint = if (uiState.isSoundEnabled) SurgicalCyan else TextMuted,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = ClinicalSurfaceElevated,
                        border = BorderStroke(1.dp, ClinicalBorder),
                    ) {
                        IconButton(
                            onClick = onTogglePause,
                            modifier = Modifier.testTag("toggle_wave_pause_button"),
                        ) {
                            Icon(
                                imageVector = if (paused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                contentDescription = if (paused) "Lanjutkan gelombang" else "Jeda gelombang",
                                tint = if (paused) VitalEmerald else TextSecondary,
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isScanning) {
                    LinearProgressIndicator(
                        progress = { uiState.scanProgress.coerceIn(0.02f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp),
                        color = SurgicalCyan,
                        trackColor = ClinicalBorder,
                    )
                }
            }
        }

        // UNIFIED 3-COLUMN HORIZONTAL WORKSTATION:
        // [Left: 3 Waveforms + Metabolic Strip] | [Center: Living Body Hologram] | [Right: Organ Transfer + 12-Organ Grid]
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // LEFT COLUMN: 3 Live Waveforms + Full Sensor Data Panel (always fits without clipping)
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1.22f)
                    .fillMaxHeight(),
            ) {
                val adaptiveWaveHeight = when {
                    maxHeight < 290.dp -> 24.dp
                    maxHeight < 330.dp -> 28.dp
                    maxHeight < 380.dp -> 34.dp
                    else -> 42.dp
                }
                val panelGap = if (maxHeight < 320.dp) 3.dp else 5.dp

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(panelGap),
                ) {
                    val dispBpm = (vitals.heartRateBpm * easedRamp).roundToInt()
                    val dispHrv = (vitals.hrvMs * easedRamp).roundToInt()
                    val dispSpo2 = (vitals.spo2Percent * easedRamp).roundToInt()
                    val dispPi = vitals.perfusionIndex * easedRamp
                    val dispRr = (vitals.respirationPerMin * easedRamp).roundToInt()
                    val dispSys = (vitals.systolicMmHg * easedRamp).roundToInt()
                    val dispDia = (vitals.diastolicMmHg * easedRamp).roundToInt()
                    val dispMap = (vitals.mapMmHg * easedRamp).roundToInt()
                    val dispUric = metabolic.uricAcidMgDl * easedRamp
                    val dispChol = (metabolic.totalCholesterolMgDl * easedRamp).roundToInt()
                    val dispSugar = (metabolic.bloodSugarMgDl * easedRamp).roundToInt()
                    val rawSignal = organs.firstOrNull { it.organ == previewOrgan }?.signalQuality ?: 95

                    CompactWaveformPanel(
                        title = "EKG Lead II",
                        valueText = if (!hasStartedScan) "-" else "$dispBpm",
                        unit = "BPM",
                        secondary = if (!hasStartedScan) "HRV - ms" else "HRV ${dispHrv}ms",
                        status = ClinicalEvaluator.evaluateHeartRate(vitals.heartRateBpm),
                        hasData = hasStartedScan,
                        waveColor = VitalEmerald,
                        waveType = WaveformType.ECG,
                        phase = ecgPhase,
                        cycles = 3.8f,
                        isScanning = isActivelyMeasuring,
                        isFlatline = isFlatline,
                        amplitudeScale = waveAmp,
                        waveHeight = adaptiveWaveHeight,
                        organRes = if (showScanVisuals) R.drawable.organ_heart else null,
                        organScale = if (paused || isFlatline) 1f else heartScale,
                        onOrganClick = { onSelectOrgan(OrganId.HEART) },
                        testTag = "waveform_ecg_card",
                    )

                    CompactWaveformPanel(
                        title = "SpO2 / PPG",
                        valueText = if (!hasStartedScan) "-" else "$dispSpo2",
                        unit = "%",
                        secondary = if (!hasStartedScan) "PI - • RR -" else String.format(Locale.US, "PI %.1f • RR %d", dispPi, dispRr),
                        status = ClinicalEvaluator.evaluateSpo2(vitals.spo2Percent),
                        hasData = hasStartedScan,
                        waveColor = SurgicalCyan,
                        waveType = WaveformType.SPO2,
                        phase = spo2Phase,
                        cycles = 4.2f,
                        isScanning = isActivelyMeasuring,
                        isFlatline = isFlatline,
                        amplitudeScale = waveAmp,
                        waveHeight = adaptiveWaveHeight,
                        organRes = if (showScanVisuals) R.drawable.organ_lungs else null,
                        organScale = if (paused || isFlatline) 1f else lungScale,
                        onOrganClick = { onSelectOrgan(OrganId.LUNGS) },
                        testTag = "waveform_spo2_card",
                    )

                    CompactWaveformPanel(
                        title = "Tekanan Darah",
                        valueText = if (!hasStartedScan) "-/-" else "$dispSys/$dispDia",
                        unit = "mmHg",
                        secondary = if (!hasStartedScan) "MAP -" else "MAP $dispMap",
                        status = ClinicalEvaluator.evaluateBloodPressure(vitals.systolicMmHg, vitals.diastolicMmHg),
                        hasData = hasStartedScan,
                        waveColor = ArterialAmber,
                        waveType = WaveformType.BLOOD_PRESSURE,
                        phase = bpPhase,
                        cycles = 4.0f,
                        isScanning = isActivelyMeasuring,
                        isFlatline = isFlatline,
                        amplitudeScale = waveAmp,
                        waveHeight = adaptiveWaveHeight,
                        organRes = null,
                        organScale = 1f,
                        onOrganClick = { onSelectOrgan(OrganId.KIDNEYS) },
                        testTag = "waveform_bp_card",
                    )

                    // Dedicated Sensor Telemetry Data Column beneath the 3 waveforms
                    SensorDataPanel(
                        vitals = vitals,
                        metabolic = metabolic,
                        activeOrgan = previewOrgan,
                        signalQuality = rawSignal,
                        zPosMm = (beamYFraction * 1720f).roundToInt(),
                        isScanning = isActivelyMeasuring,
                        isScanFinished = isScanFinished,
                        hasStartedScan = hasStartedScan,
                        ramp = easedRamp,
                        usbState = uiState.usbState,
                        remainingSeconds = uiState.remainingScanSeconds,
                    )

                // Quick Metabolic Strip: Asam Urat, Kolesterol, Gula Darah
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    InlineBiomarkerChip(
                        label = "Asam Urat",
                        value = if (!hasStartedScan) "-" else String.format(Locale.US, "%.1f", dispUric),
                        status = ClinicalEvaluator.evaluateUricAcid(metabolic.uricAcidMgDl),
                        hasData = hasStartedScan,
                        onClick = onJumpToMetabolic,
                        modifier = Modifier.weight(1f),
                    )
                    InlineBiomarkerChip(
                        label = "Kolesterol",
                        value = if (!hasStartedScan) "-" else "$dispChol",
                        status = ClinicalEvaluator.evaluateCholesterol(metabolic.totalCholesterolMgDl),
                        hasData = hasStartedScan,
                        onClick = onJumpToMetabolic,
                        modifier = Modifier.weight(1f),
                    )
                    InlineBiomarkerChip(
                        label = "Gula Darah",
                        value = if (!hasStartedScan) "-" else "$dispSugar",
                        status = ClinicalEvaluator.evaluateBloodSugar(metabolic.bloodSugarMgDl),
                        hasData = hasStartedScan,
                        onClick = onJumpToMetabolic,
                        modifier = Modifier.weight(1f),
                    )
                }

                // Compact Simulation Calibration Profile Chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ScanProfile.entries.forEach { profile ->
                        val selected = uiState.snapshot.profile == profile
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectProfile(profile) },
                            label = {
                                Text(
                                    text = profile.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ClinicalSurface,
                                labelColor = TextSecondary,
                                selectedContainerColor = SurgicalCyanContainer,
                                selectedLabelColor = SurgicalCyan,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ClinicalBorder,
                                selectedBorderColor = SurgicalCyan.copy(alpha = 0.7f),
                            ),
                            modifier = Modifier.testTag("profile_chip_${profile.name.lowercase()}"),
                        )
                    }
                }
                }
            }

            // CENTER COLUMN: Living Holographic Human Body Scanner Viewport
            ClinicalPanelCard(
                modifier = Modifier
                    .weight(0.76f)
                    .fillMaxHeight()
                    .testTag("organ_scanner_viewport"),
                borderColor = if (isScanning) SurgicalCyan.copy(alpha = 0.85f) else SurgicalCyan.copy(alpha = 0.42f),
                backgroundColor = ClinicalViewportBg,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(ClinicalViewportBg),
                    contentAlignment = Alignment.Center,
                ) {
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxHeight()
                            .aspectRatio(3f / 4f, matchHeightConstraintsFirst = true),
                        contentAlignment = Alignment.Center,
                    ) {
                        val boxW = constraints.maxWidth.toFloat()
                        val boxH = constraints.maxHeight.toFloat()

                        if (showScanVisuals) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(SurgicalCyan.copy(alpha = 0.14f + breathFactor * 0.05f), Color.Transparent),
                                        center = Offset(w * 0.5f, h * 0.42f),
                                        radius = w * 0.65f,
                                    ),
                                    center = Offset(w * 0.5f, h * 0.42f),
                                    radius = w * 0.65f,
                                )
                                val baseCenter = Offset(w * 0.5f, h * 0.905f)
                                drawOval(
                                    color = SurgicalCyan.copy(alpha = 0.30f),
                                    topLeft = Offset(baseCenter.x - w * 0.40f, baseCenter.y - h * 0.036f),
                                    size = Size(w * 0.80f, h * 0.072f),
                                    style = Stroke(width = 1.4.dp.toPx()),
                                )
                                drawOval(
                                    color = VitalEmerald.copy(alpha = 0.48f),
                                    topLeft = Offset(baseCenter.x - w * 0.28f, baseCenter.y - h * 0.025f),
                                    size = Size(w * 0.56f, h * 0.050f),
                                    style = Stroke(
                                        width = 1.8.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), orbitAngle * 24f),
                                    ),
                                )
                                val orbX = baseCenter.x + cos(orbitAngle) * w * 0.40f
                                val orbY = baseCenter.y + sin(orbitAngle) * h * 0.036f
                                drawCircle(color = SurgicalCyan.copy(alpha = 0.45f), radius = 5.dp.toPx(), center = Offset(orbX, orbY))
                                drawCircle(color = Color.White, radius = 2.dp.toPx(), center = Offset(orbX, orbY))
                            }

                            Image(
                                painter = painterResource(id = R.drawable.img_body_holo),
                                contentDescription = "Animasi tubuh manusia holografik 12 organ",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = 1.0f + breathFactor * 0.016f
                                        scaleY = 1.0f + breathFactor * 0.010f
                                        translationY = -breathFactor * 3.dp.toPx()
                                    },
                            )

                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                // Pulsing heart aura
                                val heartPos = Offset(w * OrganId.HEART.anchorX, h * OrganId.HEART.anchorY)
                                drawCircle(
                                    brush = Brush.radialGradient(
                                        colors = listOf(PulseRose.copy(alpha = (1f - heartPulse) * 0.46f), Color.Transparent),
                                        center = heartPos,
                                        radius = 8.dp.toPx() + heartPulse * 22.dp.toPx(),
                                    ),
                                    center = heartPos,
                                    radius = 8.dp.toPx() + heartPulse * 22.dp.toPx(),
                                )

                                // Bio-energy circulatory flow particles
                                listOf(0f, 0.33f, 0.66f).forEach { off ->
                                    val t = (energyFlow + off) % 1f
                                    drawCircle(
                                        color = SurgicalCyan.copy(alpha = (1f - t) * 0.72f),
                                        radius = 1.8.dp.toPx(),
                                        center = Offset(w * 0.50f, h * (0.296f - t * 0.21f)),
                                    )
                                    drawCircle(
                                        color = VitalEmerald.copy(alpha = (1f - t) * 0.68f),
                                        radius = 2.dp.toPx(),
                                        center = Offset(w * (0.50f - 0.055f * t), h * (0.296f + t * 0.45f)),
                                    )
                                    drawCircle(
                                        color = SurgicalCyan.copy(alpha = (1f - t) * 0.68f),
                                        radius = 2.dp.toPx(),
                                        center = Offset(w * (0.50f + 0.055f * t), h * (0.296f + t * 0.45f)),
                                    )
                                }

                                // 3D CT ring & horizontal laser beam
                                val laserY = h * beamYFraction
                                val ringW = w * (0.40f + if (beamYFraction in 0.18f..0.52f) 0.18f else 0.02f)
                                drawOval(
                                    color = SurgicalCyan.copy(alpha = 0.64f),
                                    topLeft = Offset(w * 0.5f - ringW / 2f, laserY - 5.dp.toPx()),
                                    size = Size(ringW, 10.dp.toPx()),
                                    style = Stroke(width = 1.8.dp.toPx()),
                                )
                                drawLine(
                                    color = SurgicalCyan.copy(alpha = 0.92f),
                                    start = Offset(0f, laserY),
                                    end = Offset(w, laserY),
                                    strokeWidth = 2.4f,
                                )

                                // Dashed transfer beam pointing straight to right-side 12-Organ Spotlight!
                                val organPos = Offset(w * previewOrgan.anchorX, h * previewOrgan.anchorY)
                                drawLine(
                                    color = SurgicalCyan.copy(alpha = 0.78f),
                                    start = organPos,
                                    end = Offset(w, organPos.y),
                                    strokeWidth = 1.6.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), -energyFlow * 42f),
                                )

                                // Target lock-on reticle
                                drawCircle(
                                    color = SurgicalCyan.copy(alpha = (1f - pulseRing) * 0.85f),
                                    radius = 9.dp.toPx() + pulseRing * 16.dp.toPx(),
                                    center = organPos,
                                    style = Stroke(width = 1.6.dp.toPx()),
                                )
                                drawCircle(
                                    color = VitalEmerald,
                                    radius = 10.dp.toPx(),
                                    center = organPos,
                                    style = Stroke(width = 1.4.dp.toPx()),
                                )
                            }

                            // 12 Clickable organ nodes
                            organs.forEachIndexed { idx, result ->
                                val isLocked = focusedIndex == idx
                                val dotColor = when {
                                    isLocked -> Color.White
                                    !result.scanned -> TextMuted.copy(alpha = 0.55f)
                                    else -> result.status.color
                                }
                                Box(
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                x = (boxW * result.organ.anchorX).roundToInt() - 24.dp.roundToPx(),
                                                y = (boxH * result.organ.anchorY).roundToInt() - 24.dp.roundToPx(),
                                            )
                                        }
                                        .minimumInteractiveComponentSize()
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            slideDirection = if (idx >= focusedIndex) 1 else -1
                                            focusedIndex = idx
                                            isAutoCycling = false
                                        }
                                        .testTag("organ_node_${result.organ.name.lowercase()}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (isLocked) 16.dp else 10.dp)
                                            .clip(CircleShape)
                                            .background(dotColor.copy(alpha = if (isLocked) 0.42f else 0.25f)),
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(if (isLocked) 7.dp else 5.dp)
                                            .clip(CircleShape)
                                            .background(dotColor),
                                    )
                                }
                            }
                        } else {
                            // Standby placeholder when not actively scanning (no body image shown)
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(ClinicalBackground.copy(alpha = 0.72f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            color = (if (uiState.isWaitingForSensor) ArterialAmber else SurgicalCyan).copy(alpha = 0.42f),
                                            radius = size.minDimension * 0.46f,
                                            style = Stroke(
                                                width = 1.4.dp.toPx(),
                                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                                            ),
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.Radar,
                                        contentDescription = "Siaga pemindaian",
                                        tint = if (uiState.isWaitingForSensor) ArterialAmber else TextMuted,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                                Text(
                                    text = when {
                                        uiState.isWaitingForSensor -> "MENUNGGU SENSOR"
                                        isScanFinished -> "PEMINDAIAN SELESAI"
                                        else -> "SIAGA"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.8.sp),
                                    color = when {
                                        uiState.isWaitingForSensor -> ArterialAmber
                                        isScanFinished -> VitalEmerald
                                        else -> TextMuted
                                    },
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                )
                            }
                        }
                    }

                    // Corner Surgical HUD Brackets & Scanning Medical Frame
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val pad = 6.dp.toPx()
                        val len = 14.dp.toPx()
                        val c = if (isScanning) SurgicalCyan.copy(alpha = 0.85f) else SurgicalCyan.copy(alpha = 0.38f)
                        val sw = 1.5.dp.toPx()
                        // Top-left
                        drawLine(c, Offset(pad, pad), Offset(pad + len, pad), sw)
                        drawLine(c, Offset(pad, pad), Offset(pad, pad + len), sw)
                        // Top-right
                        drawLine(c, Offset(size.width - pad, pad), Offset(size.width - pad - len, pad), sw)
                        drawLine(c, Offset(size.width - pad, pad), Offset(size.width - pad, pad + len), sw)
                        // Bottom-left
                        drawLine(c, Offset(pad, size.height - pad), Offset(pad + len, size.height - pad), sw)
                        drawLine(c, Offset(pad, size.height - pad), Offset(pad, size.height - pad - len), sw)
                        // Bottom-right
                        drawLine(c, Offset(size.width - pad, size.height - pad), Offset(size.width - pad - len, size.height - pad), sw)
                        drawLine(c, Offset(size.width - pad, size.height - pad), Offset(size.width - pad, size.height - pad - len), sw)
                    }

                    // Top-Left Medical Region, Axial Coordinates & Bio-Resonance
                    val activeOrganResult = organs.firstOrNull { it.organ == previewOrgan }
                    val regionLabel = medicalRegionFromY(beamYFraction)
                    val latinName = medicalLatinName(previewOrgan)
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(1.dp),
                    ) {
                        Text(
                            text = regionLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.6.sp),
                            color = if (isScanning) VitalEmerald else SurgicalCyan,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                        )
                        Text(
                            text = if (!hasStartedScan) "AXIAL Z -" else String.format(Locale.US, "AXIAL Z %.0f mm", beamYFraction * 1720f),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = TextSecondary,
                            maxLines = 1,
                        )
                        Text(
                            text = if (!hasStartedScan) "RES -" else String.format(Locale.US, "RES %.1f MHz", previewOrgan.frequencyMhz * easedRamp),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = if (!hasStartedScan) TextMuted else SurgicalCyan,
                            maxLines = 1,
                        )
                        Text(
                            text = latinName.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                            color = if (isScanning) ArterialAmber else TextMuted,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    // Top-Right Scan Modality & Completed Organ Counter
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(horizontal = 10.dp, vertical = 9.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ClinicalBackground.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, (if (isScanning) VitalEmerald else SurgicalCyan).copy(alpha = 0.50f)),
                        ) {
                            Text(
                                text = "${uiState.completedOrganCount}/12 ORGAN",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                                color = if (isScanning) VitalEmerald else SurgicalCyan,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = if (isScanning) "TOMOGRAFI AKTIF" else "BIO-CT • SIAGA",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp, letterSpacing = 0.4.sp),
                            color = if (isScanning) ArterialAmber else TextMuted,
                            maxLines = 1,
                        )
                    }

                    // Left Margin Flanking Medical Telemetry Indicators
                    val hudHrv = (vitals.hrvMs * easedRamp).roundToInt()
                    val hudSpo2 = (vitals.spo2Percent * easedRamp).roundToInt()
                    val hudMap = (vitals.mapMmHg * easedRamp).roundToInt()
                    val hudImp = (medicalImpedanceOhm(previewOrgan, vitals.spo2Percent) * easedRamp).roundToInt()
                    val hudBpm = (vitals.heartRateBpm * easedRamp).roundToInt()
                    val hudPi = vitals.perfusionIndex * easedRamp
                    val hudSnr = ((activeOrganResult?.signalQuality ?: 96) * easedRamp).roundToInt()
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        MedicalHudTag(
                            term = "HRV",
                            detail = if (!hasStartedScan) "-" else "$hudHrv ms",
                            color = if (!hasStartedScan) TextMuted else VitalEmerald,
                            highlighted = isActivelyMeasuring,
                        )
                        MedicalHudTag(
                            term = "SaO2",
                            detail = if (!hasStartedScan) "-" else "$hudSpo2%",
                            color = if (!hasStartedScan) TextMuted else SurgicalCyan,
                            highlighted = isActivelyMeasuring && uiState.scanPhase == ScanPhase.SPO2_WAVE,
                        )
                        MedicalHudTag(
                            term = "MAP",
                            detail = if (!hasStartedScan) "-" else "$hudMap",
                            color = if (!hasStartedScan) TextMuted else ArterialAmber,
                            highlighted = isActivelyMeasuring && uiState.scanPhase == ScanPhase.ABP_WAVE,
                        )
                        MedicalHudTag(
                            term = "Z-IMP",
                            detail = if (!hasStartedScan) "-" else "${hudImp}Ω",
                            color = if (!hasStartedScan) TextMuted else MetabolicViolet,
                            highlighted = isActivelyMeasuring,
                        )
                    }

                    // Right Margin Flanking Medical System Terms
                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .padding(end = 8.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        MedicalHudTag(
                            term = "SINUS",
                            detail = if (!hasStartedScan) "-" else if (hudBpm in 60..100) "NORM" else "EVAL",
                            color = if (!hasStartedScan) TextMuted else VitalEmerald,
                            highlighted = isActivelyMeasuring && uiState.scanPhase == ScanPhase.ECG_WAVE,
                            alignEnd = true,
                        )
                        MedicalHudTag(
                            term = "PERFUSI",
                            detail = if (!hasStartedScan) "-" else String.format(Locale.US, "PI %.1f", hudPi),
                            color = if (!hasStartedScan) TextMuted else SurgicalCyan,
                            highlighted = isActivelyMeasuring,
                            alignEnd = true,
                        )
                        MedicalHudTag(
                            term = "SNR",
                            detail = if (!hasStartedScan) "-" else "$hudSnr%",
                            color = if (!hasStartedScan) TextMuted else ArterialAmber,
                            highlighted = isActivelyMeasuring && uiState.scanPhase == ScanPhase.ORGANS,
                            alignEnd = true,
                        )
                        MedicalHudTag(
                            term = "STATUS",
                            detail = if (!hasStartedScan) "-" else (activeOrganResult?.status?.label?.uppercase() ?: "-"),
                            color = if (!hasStartedScan) TextMuted else (activeOrganResult?.status?.color ?: VitalEmerald),
                            highlighted = isActivelyMeasuring,
                            alignEnd = true,
                        )
                    }

                    // Bottom Live Medical Terminology Banner
                    val diagnosticLine = medicalDiagnosticBannerText(
                        phase = uiState.scanPhase,
                        organ = previewOrgan,
                        isScanning = isScanning,
                        isWaitingForSensor = uiState.isWaitingForSensor,
                        hasStartedScan = hasStartedScan,
                        remainingSeconds = uiState.remainingScanSeconds,
                        score = if (!hasStartedScan) 0 else ((activeOrganResult?.score ?: 88) * easedRamp).roundToInt(),
                    )
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = ClinicalBackground.copy(alpha = 0.88f),
                        border = BorderStroke(
                            1.dp,
                            when {
                                uiState.isWaitingForSensor -> ArterialAmber.copy(alpha = 0.85f)
                                isScanning -> SurgicalCyan.copy(alpha = 0.7f)
                                else -> ClinicalBorder.copy(alpha = 0.9f)
                            },
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (isScanning) VitalEmerald else SurgicalCyan),
                            )
                            AnimatedContent(
                                targetState = diagnosticLine,
                                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                                label = "bodyMedicalTermBanner",
                                modifier = Modifier.weight(1f),
                            ) { line ->
                                Column {
                                    Text(
                                        text = line.first,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, letterSpacing = 0.4.sp),
                                        color = if (isScanning) VitalEmerald else SurgicalCyan,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = line.second,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.5.sp),
                                        color = TextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: Animated 12-Organ Spotlight + Thumbnail Filmstrip + Compact 12-Organ Grid
            LazyColumn(
                modifier = Modifier
                    .weight(1.02f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(7.dp),
                contentPadding = PaddingValues(bottom = 6.dp),
            ) {
                item {
                    ClinicalPanelCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("organ_transfer_spotlight"),
                        borderColor = SurgicalCyan.copy(alpha = 0.45f),
                        backgroundColor = ClinicalSurfaceElevated,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                SectionEyebrow(label = "12 Organ (${focusedIndex + 1}/12)", accent = SurgicalCyan)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            slideDirection = -1
                                            isAutoCycling = false
                                            focusedIndex = (focusedIndex - 1 + OrganId.entries.size) % OrganId.entries.size
                                        },
                                        modifier = Modifier.testTag("organ_prev_button"),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, "Organ sebelumnya", tint = SurgicalCyan)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .minimumInteractiveComponentSize()
                                            .clip(RoundedCornerShape(50))
                                            .clickable { isAutoCycling = !isAutoCycling }
                                            .testTag("toggle_auto_cycle_organs"),
                                        shape = RoundedCornerShape(50),
                                        color = if (isAutoCycling) VitalEmerald.copy(alpha = 0.16f) else ClinicalBackground,
                                        border = BorderStroke(1.dp, if (isAutoCycling) VitalEmerald else ClinicalBorder),
                                    ) {
                                        Icon(
                                            imageVector = if (isAutoCycling) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = if (isAutoCycling) "Jeda otomatis" else "Putar otomatis",
                                            tint = if (isAutoCycling) VitalEmerald else TextSecondary,
                                            modifier = Modifier.padding(6.dp).size(16.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            slideDirection = 1
                                            isAutoCycling = false
                                            focusedIndex = (focusedIndex + 1) % OrganId.entries.size
                                        },
                                        modifier = Modifier.testTag("organ_next_button"),
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Organ berikutnya", tint = SurgicalCyan)
                                    }
                                }
                            }

                            AnimatedContent(
                                targetState = previewOrgan,
                                transitionSpec = {
                                    (slideInHorizontally { width -> if (slideDirection > 0) width / 2 else -width / 2 } + fadeIn(tween(240)) + scaleIn(initialScale = 0.90f)) togetherWith
                                        (slideOutHorizontally { width -> if (slideDirection > 0) -width / 2 else width / 2 } + fadeOut(tween(200)) + scaleOut(targetScale = 0.90f))
                                },
                                label = "pindaiOrganSpotlight",
                            ) { organ ->
                                val result = organs.firstOrNull { it.organ == organ }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(ClinicalViewportBg)
                                        .clickable { onSelectOrgan(organ) }
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(ClinicalBackground),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        if (showScanVisuals) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                rotate(degrees = radarRotation) {
                                                    drawCircle(
                                                        color = (result?.status?.color ?: SurgicalCyan).copy(alpha = 0.40f),
                                                        radius = size.minDimension * 0.44f,
                                                        style = Stroke(
                                                            width = 1.4.dp.toPx(),
                                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)),
                                                        ),
                                                    )
                                                }
                                            }
                                            Image(
                                                painter = painterResource(id = organ.imageRes),
                                                contentDescription = organ.displayName,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(6.dp)
                                                    .scale(1.0f + breathFactor * 0.05f),
                                            )
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                val sy = size.height * organScanSweep
                                                drawLine(
                                                    color = SurgicalCyan.copy(alpha = 0.92f),
                                                    start = Offset(0f, sy),
                                                    end = Offset(size.width, sy),
                                                    strokeWidth = 1.8.dp.toPx(),
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = Icons.Default.Radar,
                                                contentDescription = "Menunggu pemindaian organ",
                                                tint = TextMuted.copy(alpha = 0.55f),
                                                modifier = Modifier.size(26.dp),
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = organ.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = TextPrimary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = organ.systemName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        if (result != null) {
                                            val spotScore = if (result.scanned || isScanFinished) {
                                                result.score
                                            } else {
                                                (result.score * easedRamp).roundToInt()
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            ) {
                                                Text(
                                                    text = if (!hasStartedScan) "-" else "$spotScore%",
                                                    style = TelemetryValueSmall.copy(
                                                        color = if (!hasStartedScan) TextMuted else result.status.color,
                                                    ),
                                                )
                                                if (hasStartedScan) {
                                                    StatusPill(status = result.status)
                                                } else {
                                                    Text(
                                                        text = "MENUNGGU",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = TextMuted,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Synchronized 12-organ filmstrip
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(thumbnailScrollState),
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                OrganId.entries.forEachIndexed { idx, organ ->
                                    val selected = idx == focusedIndex
                                    Surface(
                                        modifier = Modifier
                                            .width(54.dp)
                                            .clickable {
                                                slideDirection = if (idx >= focusedIndex) 1 else -1
                                                focusedIndex = idx
                                                isAutoCycling = false
                                            }
                                            .testTag("strip_organ_${organ.name.lowercase()}"),
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) SurgicalCyanContainer else ClinicalBackground,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) SurgicalCyan else ClinicalBorder,
                                        ),
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            if (showScanVisuals) {
                                                Image(
                                                    painter = painterResource(id = organ.imageRes),
                                                    contentDescription = organ.displayName,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.size(30.dp).clip(RoundedCornerShape(5.dp)),
                                                )
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .size(30.dp)
                                                        .clip(RoundedCornerShape(5.dp))
                                                        .background(ClinicalViewportBg),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(if (selected) SurgicalCyan.copy(alpha = 0.65f) else TextMuted.copy(alpha = 0.35f)),
                                                    )
                                                }
                                            }
                                            Text(
                                                text = organ.displayName.take(6),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (selected) SurgicalCyan else TextMuted,
                                                maxLines = 1,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Compact 2-Column 12-Organ Grid
                val rows = organs.chunked(2)
                items(rows.size) { rowIndex ->
                    val pair = rows[rowIndex]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        pair.forEach { result ->
                            val isHighlighted = activeIdx == result.organ.ordinal || focusedIndex == result.organ.ordinal
                            CompactOrganRowCard(
                                result = result,
                                showOrganImage = showScanVisuals,
                                hasStartedScan = hasStartedScan,
                                isScanFinished = isScanFinished,
                                ramp = easedRamp,
                                isHighlighted = isHighlighted,
                                onClick = { onSelectOrgan(result.organ) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactWaveformPanel(
    title: String,
    valueText: String,
    unit: String,
    secondary: String,
    status: ClinicalStatus,
    hasData: Boolean,
    waveColor: Color,
    waveType: WaveformType,
    phase: Float,
    cycles: Float,
    isScanning: Boolean,
    isFlatline: Boolean,
    amplitudeScale: Float,
    waveHeight: Dp,
    organRes: Int?,
    organScale: Float,
    onOrganClick: () -> Unit,
    testTag: String,
) {
    ClinicalPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag),
        borderColor = if (isScanning) waveColor.copy(alpha = 0.55f) else ClinicalBorder,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (organRes != null) {
                        Surface(
                            modifier = Modifier
                                .size(16.dp)
                                .clickable(onClick = onOrganClick),
                            shape = RoundedCornerShape(4.dp),
                            color = ClinicalViewportBg,
                            border = BorderStroke(1.dp, waveColor.copy(alpha = 0.45f)),
                        ) {
                            Image(
                                painter = painterResource(id = organRes),
                                contentDescription = title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(1.dp).scale(organScale),
                            )
                        }
                    } else {
                        Icon(Icons.Default.Bloodtype, title, tint = waveColor, modifier = Modifier.size(13.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.SemiBold,
                        color = TextPrimary,
                        maxLines = 1,
                    )
                    Text(
                        text = "• $secondary",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                MedicalWaveformCanvas(
                    type = waveType,
                    phase = phase,
                    color = waveColor,
                    cyclesVisible = cycles,
                    isScanning = isScanning,
                    isFlatline = isFlatline,
                    amplitudeScale = amplitudeScale,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(waveHeight)
                        .clip(RoundedCornerShape(7.dp))
                        .background(ClinicalBackground),
                )
            }

            Column(
                modifier = Modifier.width(82.dp),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(if (hasData) status.color else TextMuted),
                )
                Text(
                    text = valueText,
                    style = TelemetryValueSmall.copy(
                        color = if (hasData) waveColor else TextMuted,
                        fontWeight = FontWeight.Bold,
                    ),
                    maxLines = 1,
                )
                Text(text = unit, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun SensorDataPanel(
    vitals: com.example.data.VitalMetrics,
    metabolic: com.example.data.MetabolicMetrics,
    activeOrgan: OrganId,
    signalQuality: Int,
    zPosMm: Int,
    isScanning: Boolean,
    isScanFinished: Boolean,
    hasStartedScan: Boolean,
    ramp: Float,
    usbState: QrmaUsbState,
    remainingSeconds: Int,
) {
    val hrvVal = (vitals.hrvMs * ramp).roundToInt()
    val piVal = vitals.perfusionIndex * ramp
    val rrVal = (vitals.respirationPerMin * ramp).roundToInt()
    val mapVal = (vitals.mapMmHg * ramp).roundToInt()
    val hba1cVal = metabolic.estimatedHbA1c * ramp
    val sigVal = (signalQuality * ramp).roundToInt()
    val freqVal = activeOrgan.frequencyMhz * ramp
    val ldlVal = (metabolic.ldlMgDl * ramp).roundToInt()
    val hdlVal = (metabolic.hdlMgDl * ramp).roundToInt()
    val tgVal = (metabolic.triglyceridesMgDl * ramp).roundToInt()

    ClinicalPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sensor_data_panel"),
        borderColor = SurgicalCyan.copy(alpha = if (isScanning) 0.55f else 0.28f),
        backgroundColor = ClinicalSurfaceElevated,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SectionEyebrow(label = "Data Sensor", accent = SurgicalCyan)
                Text(
                    text = when {
                        isScanning -> "LIVE • 250 Hz"
                        isScanFinished -> "SELESAI • 250 Hz"
                        else -> "DATAR • SIAGA"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = if (isScanning || isScanFinished) VitalEmerald else TextMuted,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SensorDatumCell(
                    label = "HRV / Ritme",
                    value = if (!hasStartedScan) "-" else "$hrvVal ms",
                    accent = if (!hasStartedScan) TextMuted else VitalEmerald,
                    modifier = Modifier.weight(1f),
                )
                SensorDatumCell(
                    label = "Perfusi (PI)",
                    value = if (!hasStartedScan) "-" else String.format(Locale.US, "%.1f%%", piVal),
                    accent = if (!hasStartedScan) TextMuted else SurgicalCyan,
                    modifier = Modifier.weight(1f),
                )
                SensorDatumCell(
                    label = "Napas (RR)",
                    value = if (!hasStartedScan) "-" else "$rrVal/mnt",
                    accent = if (!hasStartedScan) TextMuted else SurgicalCyan,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                SensorDatumCell(
                    label = "MAP Arteri",
                    value = if (!hasStartedScan) "-" else "$mapVal mmHg",
                    accent = if (!hasStartedScan) TextMuted else ArterialAmber,
                    modifier = Modifier.weight(1f),
                )
                SensorDatumCell(
                    label = "Est. HbA1c",
                    value = if (!hasStartedScan) "-" else String.format(Locale.US, "%.1f%%", hba1cVal),
                    accent = if (!hasStartedScan) TextMuted else MetabolicViolet,
                    modifier = Modifier.weight(1f),
                )
                SensorDatumCell(
                    label = "Sinyal / Freq",
                    value = if (!hasStartedScan) "-" else String.format(Locale.US, "%d%% • %.1f", sigVal, freqVal),
                    accent = if (!hasStartedScan) TextMuted else VitalEmerald,
                    modifier = Modifier.weight(1f),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (!hasStartedScan) "Target: - (Z: - mm)" else "Target: ${activeOrgan.displayName} (Z: $zPosMm mm)",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (!hasStartedScan) "LDL - • HDL - • TG -" else "LDL $ldlVal • HDL $hdlVal • TG $tgVal",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.5.sp),
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            // Live USB QRMA Handheld Sensor Frame Row
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = ClinicalBackground,
                border = BorderStroke(
                    1.dp,
                    if (usbState.isHandHolding) VitalEmerald.copy(alpha = 0.45f) else ClinicalBorder,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (usbState.latestReading != null) {
                            "USB ${usbState.latestReading.rawHex}"
                        } else {
                            "USB 5608:0808 • Menunggu paket"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = if (usbState.isHandHolding) VitalEmerald else TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = when {
                            usbState.isHandHolding -> "GENGGAM • ${remainingSeconds}d"
                            usbState.isConnected -> "LEPAS • ${usbState.packetCount}pkt"
                            else -> "OFFLINE • 60d"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
                        color = if (usbState.isHandHolding) VitalEmerald else ArterialAmber,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SensorDatumCell(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(ClinicalBackground)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp, lineHeight = 10.sp),
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 10.5.sp, lineHeight = 12.sp),
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun InlineBiomarkerChip(
    label: String,
    value: String,
    status: ClinicalStatus,
    hasData: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accentColor = if (hasData) status.color else TextMuted
    ClinicalPanelCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("chip_${label.lowercase().replace(" ", "_")}"),
        borderColor = accentColor.copy(alpha = if (hasData) 0.40f else 0.25f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = value,
                    style = TelemetryValueSmall.copy(color = accentColor, fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "mg/dL",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                )
            }
            Spacer(modifier = Modifier.height(1.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accentColor.copy(alpha = if (hasData) 0.8f else 0.30f)),
            )
        }
    }
}

@Composable
private fun CompactOrganRowCard(
    result: OrganScanResult,
    showOrganImage: Boolean,
    hasStartedScan: Boolean,
    isScanFinished: Boolean,
    ramp: Float,
    isHighlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val showNumber = hasStartedScan || result.scanned || isScanFinished
    val displayScore = if (result.scanned || isScanFinished) result.score else (result.score * ramp).roundToInt()
    val scoreColor = if (result.scanned || isScanFinished) result.status.color else SurgicalCyan
    ClinicalPanelCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("organ_card_${result.organ.name.lowercase()}"),
        borderColor = if (isHighlighted) SurgicalCyan else (if (showNumber) scoreColor else ClinicalBorder).copy(alpha = 0.35f),
        backgroundColor = if (isHighlighted) SurgicalCyanContainer.copy(alpha = 0.48f) else ClinicalSurfaceElevated,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = RoundedCornerShape(8.dp),
                color = ClinicalViewportBg,
                border = BorderStroke(1.dp, (if (isHighlighted) SurgicalCyan else if (showNumber) scoreColor else ClinicalBorder).copy(alpha = 0.45f)),
            ) {
                if (showOrganImage) {
                    Image(
                        painter = painterResource(id = result.organ.imageRes),
                        contentDescription = result.organ.displayName,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize().padding(2.dp),
                    )
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Radar,
                            contentDescription = result.organ.displayName,
                            tint = if (showNumber) scoreColor.copy(alpha = 0.65f) else TextMuted.copy(alpha = 0.45f),
                            modifier = Modifier.size(16.dp),
                        )
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = result.organ.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (showNumber) "$displayScore%" else "-",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showNumber) scoreColor else TextMuted,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun MedicalHudTag(
    term: String,
    detail: String,
    color: Color,
    highlighted: Boolean,
    alignEnd: Boolean = false,
) {
    Column(
        horizontalAlignment = if (alignEnd) Alignment.End else Alignment.Start,
        modifier = Modifier
            .clip(RoundedCornerShape(4.dp))
            .background(
                ClinicalBackground.copy(alpha = if (highlighted) 0.78f else 0.45f),
            )
            .padding(horizontal = 4.dp, vertical = 2.dp),
    ) {
        Text(
            text = term,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 7.sp, letterSpacing = 0.5.sp),
            color = if (highlighted) color else TextMuted,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
        )
        Text(
            text = detail,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = color.copy(alpha = if (highlighted) 1f else 0.85f),
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

private fun medicalLatinName(organ: OrganId): String = when (organ) {
    OrganId.HEART -> "Cor"
    OrganId.LUNGS -> "Pulmones"
    OrganId.KIDNEYS -> "Renes"
    OrganId.GALLBLADDER -> "Vesica Fellea"
    OrganId.SPLEEN -> "Splen"
    OrganId.INTESTINE -> "Intestinum"
    OrganId.KNEE_JOINT -> "Articulatio Genu"
    OrganId.BLADDER -> "Vesica Urinaria"
    OrganId.STOMACH -> "Gaster"
    OrganId.PANCREAS -> "Pancreas"
    OrganId.LIVER -> "Hepar"
    OrganId.BRAIN -> "Encephalon"
}

private fun medicalRegionFromY(beamY: Float): String = when {
    beamY < 0.16f -> "REGIO CRANIALIS"
    beamY < 0.33f -> "REGIO THORACICA"
    beamY < 0.43f -> "REGIO EPIGASTRICA"
    beamY < 0.52f -> "REGIO ABDOMINALIS"
    beamY < 0.62f -> "REGIO PELVICA"
    else -> "EXTREMITAS INFERIOR"
}

private fun medicalImpedanceOhm(organ: OrganId, spo2: Int): Int {
    val base = 460 + (organ.ordinal * 19) % 120
    return base + (100 - spo2) * 6
}

private fun medicalDiagnosticBannerText(
    phase: ScanPhase,
    organ: OrganId,
    isScanning: Boolean,
    isWaitingForSensor: Boolean,
    hasStartedScan: Boolean,
    remainingSeconds: Int,
    score: Int,
): Pair<String, String> {
    val latin = medicalLatinName(organ).uppercase()
    if (isWaitingForSensor) {
        return "MENUNGGU SENSOR GENGGAM USB QRMA" to "Genggam batang sensor (VID 5608:0808) • Sisa ${remainingSeconds} detik"
    }
    if (!isScanning && !hasStartedScan) {
        return "SISTEM SIAGA • BELUM ADA PEMINDAIAN" to "Tekan Pindai & genggam sensor USB untuk memulai"
    }
    if (!isScanning) {
        return "${organ.displayName.uppercase()} • $latin" to "${organ.systemName} • Homeostasis $score%"
    }
    return when (phase) {
        ScanPhase.CALIBRATING -> "KALIBRASI BIO-IMPEDANSI (${remainingSeconds}d)" to "Sinkronisasi impedansi jaringan & baseline sinus"
        ScanPhase.ECG_WAVE -> "ANALISIS ELEKTROKARDIOGRAFI (${remainingSeconds}d)" to "Dekomposisi PQRST • Konduksi AV & variabilitas HRV"
        ScanPhase.SPO2_WAVE -> "OKSIMETRI & PERFUSI ALVEOLAR (${remainingSeconds}d)" to "Saturasi oksihemoglobin SpO2 • Pletismografi PPG"
        ScanPhase.ABP_WAVE -> "HEMODINAMIKA ARTERI ABP (${remainingSeconds}d)" to "Tekanan sistolik/diastolik • Arterial Blood Pressure"
        ScanPhase.METABOLIC -> "ANALISIS BIOMARKER METABOLIK (${remainingSeconds}d)" to "Asam urat (purin) • Profil lipid • Glukosa & HbA1c"
        ScanPhase.ORGANS -> "TOMOGRAFI: $latin (${remainingSeconds}d)" to "${organ.displayName} • ${organ.linkedBiomarker}"
        else -> "PEMINDAIAN HOLISTIK TERVERIFIKASI" to "Seluruh 12 organ • Status homeostasis $score%"
    }
}
