package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ClinicalEvaluator
import com.example.data.DataSource
import com.example.data.HealthSnapshot
import com.example.data.MetabolicMetrics
import com.example.data.OrganId
import com.example.data.PatientData
import com.example.data.ScanPhase
import com.example.data.ScanProfile
import com.example.data.ScanRepository
import com.example.data.VitalMetrics
import com.example.data.local.ScanSessionEntity
import com.example.data.usb.QrmaUsbManager
import com.example.data.usb.QrmaUsbProtocol
import com.example.data.usb.QrmaUsbState
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class VitaTab(val label: String) {
    PATIENT("Data Pasien"),
    PINDAI("Pindai"),
    HASIL("Hasil"),
    HISTORY("Riwayat"),
}

data class VitaScanUiState(
    val selectedTab: VitaTab = VitaTab.PATIENT,
    val snapshot: HealthSnapshot = ClinicalEvaluator.generateProfile(ScanProfile.OPTIMAL).let { base ->
        base.copy(organs = base.organs.map { it.copy(scanned = false) })
    },
    val scanPhase: ScanPhase = ScanPhase.IDLE,
    val isFullScanning: Boolean = false,
    val scanProgress: Float = 0f,
    val elapsedScanSeconds: Int = 0,
    val remainingScanSeconds: Int = QrmaUsbProtocol.SCAN_DURATION_SECONDS,
    val isWaitingForSensor: Boolean = false,
    val isWavesPaused: Boolean = false,
    val isSoundEnabled: Boolean = true,
    val isOrganScanning: Boolean = false,
    val activeOrganIndex: Int? = null,
    val laserBeamProgress: Float = 0.25f,
    val completedOrganCount: Int = 0,
    val selectedOrganForDetail: OrganId? = null,
    val showManualInputSheet: Boolean = false,
    val showDisclaimerDialog: Boolean = false,
    val statusBannerMessage: String? = null,
    val usbState: QrmaUsbState = QrmaUsbState(),
)

class VitaScanViewModel(
    private val repository: ScanRepository,
    private val usbManager: QrmaUsbManager,
) : ViewModel() {

    private val _uiState = MutableStateFlow(VitaScanUiState())
    val uiState: StateFlow<VitaScanUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            usbManager.state.collect { usb ->
                _uiState.update { cur -> cur.copy(usbState = usb) }
            }
        }
    }

    fun requestUsbConnect() {
        usbManager.requestConnect()
    }

    val savedSessions: StateFlow<List<ScanSessionEntity>> = repository.sessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList(),
        )

    private var fullScanJob: Job? = null
    private var organScanJob: Job? = null

    fun selectTab(tab: VitaTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleWavesPaused() {
        _uiState.update { it.copy(isWavesPaused = !it.isWavesPaused) }
    }

    fun toggleSoundEnabled() {
        _uiState.update { it.copy(isSoundEnabled = !it.isSoundEnabled) }
    }

    fun setShowDisclaimer(show: Boolean) {
        _uiState.update { it.copy(showDisclaimerDialog = show) }
    }

    fun setShowManualInput(show: Boolean) {
        _uiState.update { it.copy(showManualInputSheet = show) }
    }

    fun openOrganDetail(organ: OrganId?) {
        _uiState.update { it.copy(selectedOrganForDetail = organ) }
    }

    fun clearBannerMessage() {
        _uiState.update { it.copy(statusBannerMessage = null) }
    }

    fun savePatientData(patient: PatientData, navigateToPindai: Boolean) {
        _uiState.update { current ->
            current.copy(
                snapshot = current.snapshot.copy(patient = patient),
                selectedTab = if (navigateToPindai) VitaTab.PINDAI else current.selectedTab,
                statusBannerMessage = if (navigateToPindai) {
                    "Data ${patient.displayName} disimpan • Siap dipindai"
                } else {
                    "Data pasien ${patient.displayName} diperbarui"
                },
            )
        }
    }

    fun switchProfile(profile: ScanProfile) {
        cancelRunningScans()
        val currentPatient = _uiState.value.snapshot.patient
        val wasComplete = _uiState.value.scanPhase == ScanPhase.COMPLETE
        val generated = ClinicalEvaluator.generateProfile(profile).let { base ->
            if (wasComplete) base.copy(patient = currentPatient)
            else base.copy(
                patient = currentPatient,
                organs = base.organs.map { it.copy(scanned = false) },
            )
        }
        _uiState.update {
            it.copy(
                snapshot = generated,
                scanPhase = if (wasComplete) ScanPhase.COMPLETE else ScanPhase.IDLE,
                scanProgress = if (wasComplete) 1f else 0f,
                elapsedScanSeconds = if (wasComplete) QrmaUsbProtocol.SCAN_DURATION_SECONDS else 0,
                remainingScanSeconds = if (wasComplete) 0 else QrmaUsbProtocol.SCAN_DURATION_SECONDS,
                completedOrganCount = if (wasComplete) 12 else 0,
                activeOrganIndex = null,
                statusBannerMessage = "Profil diubah ke: ${profile.label}",
            )
        }
    }

    fun startFullHolisticScan() {
        if (_uiState.value.isFullScanning) {
            stopFullScan()
            return
        }
        cancelRunningScans()
        usbManager.requestConnect()

        val currentPatient = _uiState.value.snapshot.patient
        val targetProfile = _uiState.value.snapshot.profile
        val targetSnapshot = ClinicalEvaluator.generateProfile(targetProfile).copy(patient = currentPatient)
        val totalDurationMs = QrmaUsbProtocol.SCAN_DURATION_SECONDS * 1000L
        val tickMs = 100L

        fullScanJob = viewModelScope.launch {
            val initialHolding = usbManager.state.value.isHandHolding
            _uiState.update {
                it.copy(
                    isFullScanning = true,
                    isWaitingForSensor = !initialHolding,
                    isWavesPaused = false,
                    scanPhase = ScanPhase.CALIBRATING,
                    scanProgress = 0f,
                    elapsedScanSeconds = 0,
                    remainingScanSeconds = QrmaUsbProtocol.SCAN_DURATION_SECONDS,
                    activeOrganIndex = null,
                    completedOrganCount = 0,
                    snapshot = it.snapshot.copy(
                        organs = it.snapshot.organs.map { o -> o.copy(scanned = false) },
                    ),
                    statusBannerMessage = if (initialHolding) {
                        "Sensor genggam terdeteksi • Pemindaian 60 detik dimulai"
                    } else {
                        "Menunggu data sensor genggam USB QRMA (5608:0808)..."
                    },
                )
            }

            var elapsedMs = 0L
            var barStep = 0
            var cmdTick = 0

            while (elapsedMs < totalDurationMs) {
                val usb = usbManager.state.value
                val isHolding = usb.isHandHolding
                cmdTick++

                if (!isHolding) {
                    // Pause scan timer strictly until valid handheld sensor frames arrive
                    if (cmdTick % 3 == 0 && usb.isConnected) {
                        val sec = (elapsedMs / 1000L).toInt()
                        usbManager.sendControlCommand(
                            elapsedSeconds = sec,
                            isHolding = false,
                            barStep = 0,
                            blinkOn = false,
                        )
                    }
                    _uiState.update { current ->
                        if (current.isWaitingForSensor) current else current.copy(isWaitingForSensor = true)
                    }
                    delay(tickMs)
                    continue
                }

                elapsedMs = (elapsedMs + tickMs).coerceAtMost(totalDurationMs)
                val p = (elapsedMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)
                val elapsedSec = (elapsedMs / 1000L).toInt().coerceIn(0, QrmaUsbProtocol.SCAN_DURATION_SECONDS)
                val remainingSec = (QrmaUsbProtocol.SCAN_DURATION_SECONDS - elapsedSec).coerceAtLeast(0)

                val phase = when {
                    p < 0.14f -> ScanPhase.CALIBRATING
                    p < 0.30f -> ScanPhase.ECG_WAVE
                    p < 0.46f -> ScanPhase.SPO2_WAVE
                    p < 0.62f -> ScanPhase.ABP_WAVE
                    p < 0.78f -> ScanPhase.METABOLIC
                    p < 1.0f -> ScanPhase.ORGANS
                    else -> ScanPhase.COMPLETE
                }

                // Send BCD timer & LED bar command to QRMA device over EP 0x02 every ~200ms
                if (cmdTick % 2 == 0) {
                    barStep = (barStep + 1) % 7
                    usbManager.sendControlCommand(
                        elapsedSeconds = elapsedSec,
                        isHolding = true,
                        barStep = barStep,
                        blinkOn = (cmdTick % 4) < 2,
                    )
                }

                // Modulate telemetry subtly from real USB handheld sensor byte
                val sensorDelta = ((usb.latestReading?.rawSensorByte ?: 28) - 28).coerceIn(-6, 6)
                val organProgressIdx = if (phase == ScanPhase.ORGANS) {
                    (((p - 0.78f) / 0.22f) * 12f).toInt().coerceIn(0, 11)
                } else null

                val updatedOrgans = if (organProgressIdx != null) {
                    targetSnapshot.organs.mapIndexed { idx, res ->
                        res.copy(scanned = idx <= organProgressIdx)
                    }
                } else {
                    _uiState.value.snapshot.organs
                }

                _uiState.update { current ->
                    current.copy(
                        isWaitingForSensor = false,
                        scanProgress = p,
                        elapsedScanSeconds = elapsedSec,
                        remainingScanSeconds = remainingSec,
                        scanPhase = phase,
                        activeOrganIndex = organProgressIdx,
                        laserBeamProgress = organProgressIdx?.let { OrganId.entries[it].anchorY } ?: p,
                        completedOrganCount = updatedOrgans.count { it.scanned },
                        snapshot = targetSnapshot.copy(
                            vitals = targetSnapshot.vitals.copy(
                                heartRateBpm = (targetSnapshot.vitals.heartRateBpm + sensorDelta).coerceIn(48, 160),
                            ),
                            organs = if (p >= 0.999f) targetSnapshot.organs else updatedOrgans,
                            timestampMillis = System.currentTimeMillis(),
                            source = DataSource.SIMULATION,
                        ),
                    )
                }
                delay(tickMs)
            }

            // Send final 60s completion frame to QRMA hardware
            usbManager.sendControlCommand(
                elapsedSeconds = QrmaUsbProtocol.SCAN_DURATION_SECONDS,
                isHolding = false,
                barStep = 0,
                blinkOn = false,
            )

            val completed = targetSnapshot.copy(timestampMillis = System.currentTimeMillis())
            repository.saveSnapshot(completed)
            _uiState.update {
                it.copy(
                    isFullScanning = false,
                    isWaitingForSensor = false,
                    scanPhase = ScanPhase.COMPLETE,
                    scanProgress = 1f,
                    elapsedScanSeconds = QrmaUsbProtocol.SCAN_DURATION_SECONDS,
                    remainingScanSeconds = 0,
                    activeOrganIndex = null,
                    completedOrganCount = 12,
                    snapshot = completed,
                    statusBannerMessage = "Pemindaian 60 detik selesai & disimpan ke Riwayat",
                )
            }
        }
    }

    fun stopFullScan() {
        fullScanJob?.cancel()
        fullScanJob = null
        usbManager.sendControlCommand(
            elapsedSeconds = 0,
            isHolding = false,
            barStep = 0,
            blinkOn = false,
        )
        _uiState.update {
            it.copy(
                isFullScanning = false,
                isWaitingForSensor = false,
                scanPhase = ScanPhase.IDLE,
                scanProgress = 0f,
                elapsedScanSeconds = 0,
                remainingScanSeconds = QrmaUsbProtocol.SCAN_DURATION_SECONDS,
                completedOrganCount = 0,
                activeOrganIndex = null,
                snapshot = it.snapshot.copy(
                    organs = it.snapshot.organs.map { o -> o.copy(scanned = false) },
                ),
            )
        }
    }

    fun startSequentialOrganScan() {
        if (_uiState.value.isOrganScanning) {
            organScanJob?.cancel()
            organScanJob = null
            _uiState.update { it.copy(isOrganScanning = false, activeOrganIndex = null) }
            return
        }
        cancelRunningScans()
        val baseSnapshot = _uiState.value.snapshot
        val computedOrgans = ClinicalEvaluator.computeOrgans(
            baseSnapshot.vitals,
            baseSnapshot.metabolic,
            scanned = true,
        )

        organScanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isOrganScanning = true,
                    activeOrganIndex = 0,
                    completedOrganCount = 0,
                    snapshot = baseSnapshot.copy(
                        organs = computedOrgans.map { o -> o.copy(scanned = false) },
                    ),
                )
            }

            OrganId.entries.forEachIndexed { idx, organ ->
                val startY = if (idx == 0) 0.04f else OrganId.entries[idx - 1].anchorY
                val endY = organ.anchorY
                val frames = 10
                for (f in 1..frames) {
                    val beamY = startY + (endY - startY) * (f / frames.toFloat())
                    _uiState.update {
                        it.copy(
                            activeOrganIndex = idx,
                            laserBeamProgress = beamY,
                        )
                    }
                    delay(28L)
                }
                delay(220L)
                _uiState.update { state ->
                    val nextOrgans = state.snapshot.organs.mapIndexed { oIdx, item ->
                        if (oIdx <= idx) computedOrgans[oIdx].copy(scanned = true) else item
                    }
                    state.copy(
                        snapshot = state.snapshot.copy(organs = nextOrgans),
                        completedOrganCount = nextOrgans.count { it.scanned },
                    )
                }
            }

            _uiState.update {
                it.copy(
                    isOrganScanning = false,
                    activeOrganIndex = null,
                    laserBeamProgress = 0.25f,
                    completedOrganCount = 12,
                    statusBannerMessage = "Pemindaian 12 organ tubuh selesai",
                )
            }
        }
    }

    fun rescanSingleOrgan(organ: OrganId) {
        cancelRunningScans()
        val idx = organ.ordinal
        organScanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    selectedOrganForDetail = null,
                    isOrganScanning = true,
                    activeOrganIndex = idx,
                    laserBeamProgress = organ.anchorY,
                )
            }
            delay(950L)
            val updated = _uiState.value.snapshot.organs.map { item ->
                if (item.organ == organ) {
                    val freshSignal = (94..99).random()
                    item.copy(signalQuality = freshSignal, scanned = true)
                } else item
            }
            _uiState.update {
                it.copy(
                    isOrganScanning = false,
                    activeOrganIndex = null,
                    snapshot = it.snapshot.copy(organs = updated),
                    statusBannerMessage = "Kalibrasi ulang ${organ.displayName} selesai",
                )
            }
        }
    }

    fun applyManualLabData(
        vitals: VitalMetrics,
        metabolic: MetabolicMetrics,
    ) {
        cancelRunningScans()
        val currentPatient = _uiState.value.snapshot.patient
        val newSnapshot = HealthSnapshot(
            vitals = vitals,
            metabolic = metabolic,
            organs = ClinicalEvaluator.computeOrgans(vitals, metabolic, scanned = true),
            timestampMillis = System.currentTimeMillis(),
            source = DataSource.MANUAL_LAB,
            profile = _uiState.value.snapshot.profile,
            patient = currentPatient,
        )
        viewModelScope.launch {
            repository.saveSnapshot(newSnapshot)
        }
        _uiState.update {
            it.copy(
                snapshot = newSnapshot,
                showManualInputSheet = false,
                scanPhase = ScanPhase.COMPLETE,
                scanProgress = 1f,
                completedOrganCount = 12,
                statusBannerMessage = "Data lab asli diterapkan & disimpan",
            )
        }
    }

    fun saveCurrentSession() {
        val current = _uiState.value.snapshot.copy(timestampMillis = System.currentTimeMillis())
        viewModelScope.launch {
            repository.saveSnapshot(current)
            _uiState.update {
                it.copy(statusBannerMessage = "Sesi berhasil disimpan ke Riwayat")
            }
        }
    }

    fun loadSession(entity: ScanSessionEntity) {
        cancelRunningScans()
        val restored = repository.toSnapshot(entity)
        _uiState.update {
            it.copy(
                snapshot = restored,
                selectedTab = VitaTab.HASIL,
                scanPhase = ScanPhase.COMPLETE,
                scanProgress = 1f,
                completedOrganCount = 12,
                statusBannerMessage = "Data sesi ${restored.patient.displayName} dimuat ke Hasil",
            )
        }
    }

    fun deleteSession(id: Long) {
        viewModelScope.launch {
            repository.deleteSession(id)
        }
    }

    private fun cancelRunningScans() {
        fullScanJob?.cancel()
        fullScanJob = null
        organScanJob?.cancel()
        organScanJob = null
        _uiState.update { it.copy(isFullScanning = false, isOrganScanning = false) }
    }

    override fun onCleared() {
        cancelRunningScans()
        usbManager.release()
        super.onCleared()
    }

    class Factory(
        private val repository: ScanRepository,
        private val usbManager: QrmaUsbManager,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return VitaScanViewModel(repository, usbManager) as T
        }
    }
}
