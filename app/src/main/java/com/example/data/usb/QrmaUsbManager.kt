package com.example.data.usb

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbDeviceConnection
import android.hardware.usb.UsbEndpoint
import android.hardware.usb.UsbInterface
import android.hardware.usb.UsbManager
import android.os.Build
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class UsbConnectionStatus(val label: String) {
    DISCONNECTED("USB Terputus"),
    PERMISSION_REQUIRED("Izin USB Diperlukan"),
    CONNECTING("Menghubungkan..."),
    CONNECTED("USB Terhubung"),
    ERROR("Error USB"),
}

data class QrmaUsbState(
    val status: UsbConnectionStatus = UsbConnectionStatus.DISCONNECTED,
    val deviceName: String? = null,
    val vidPidLabel: String? = null,
    val latestReading: QrmaSensorReading? = null,
    val isHandHolding: Boolean = false,
    val packetCount: Long = 0L,
    val lastValidPacketMillis: Long = 0L,
    val errorMessage: String? = null,
) {
    val isConnected: Boolean
        get() = status == UsbConnectionStatus.CONNECTED
}

class QrmaUsbManager(context: Context) {
    private val appContext = context.applicationContext
    private val usbManager = appContext.getSystemService(Context.USB_SERVICE) as? UsbManager
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _state = MutableStateFlow(QrmaUsbState())
    val state: StateFlow<QrmaUsbState> = _state.asStateFlow()

    private var activeDevice: UsbDevice? = null
    private var connection: UsbDeviceConnection? = null
    private var claimedInterface: UsbInterface? = null
    private var endpointIn: UsbEndpoint? = null
    private var endpointOut: UsbEndpoint? = null
    private var ioJob: Job? = null
    private var watchdogJob: Job? = null
    private var receiverRegistered = false

    private val permissionAction = "${appContext.packageName}.ACTION_QRMA_USB_PERMISSION"

    private val usbReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            val action = intent?.action ?: return
            val device: UsbDevice? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE, UsbDevice::class.java)
            } else {
                @Suppress("DEPRECATION")
                intent.getParcelableExtra(UsbManager.EXTRA_DEVICE)
            }

            when (action) {
                permissionAction -> {
                    val granted = intent.getBooleanExtra(UsbManager.EXTRA_PERMISSION_GRANTED, false)
                    if (granted && device != null && isMatchingQrmaDevice(device)) {
                        openDevice(device)
                    } else if (device != null && isMatchingQrmaDevice(device)) {
                        _state.update {
                            it.copy(
                                status = UsbConnectionStatus.PERMISSION_REQUIRED,
                                errorMessage = "Izin akses USB QRMA ditolak.",
                            )
                        }
                    }
                }

                UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                    if (device != null && isMatchingQrmaDevice(device)) {
                        requestConnect()
                    }
                }

                UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                    if (device != null && (device.deviceId == activeDevice?.deviceId || isMatchingQrmaDevice(device))) {
                        disconnectDevice()
                    }
                }
            }
        }
    }

    init {
        registerReceiver()
        startSensorWatchdog()
        requestConnect()
    }

    fun requestConnect() {
        val manager = usbManager ?: run {
            _state.update {
                it.copy(
                    status = UsbConnectionStatus.ERROR,
                    errorMessage = "Perangkat tidak mendukung USB Host.",
                )
            }
            return
        }

        val target = findQrmaDevice(manager)
        if (target == null) {
            disconnectDevice()
            return
        }

        if (activeDevice?.deviceId == target.deviceId && connection != null) {
            return
        }

        val vidPid = String.format(java.util.Locale.US, "%04X:%04X", target.vendorId, target.productId)
        if (manager.hasPermission(target)) {
            openDevice(target)
        } else {
            _state.update {
                it.copy(
                    status = UsbConnectionStatus.PERMISSION_REQUIRED,
                    deviceName = target.productName ?: "QRMA 999 USB",
                    vidPidLabel = vidPid,
                    errorMessage = "Ketuk izin USB untuk menghubungkan alat QRMA.",
                )
            }
            val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_MUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }
            val permIntent = PendingIntent.getBroadcast(
                appContext,
                0,
                Intent(permissionAction).setPackage(appContext.packageName),
                flags,
            )
            runCatching {
                manager.requestPermission(target, permIntent)
            }.onFailure { err ->
                _state.update {
                    it.copy(
                        status = UsbConnectionStatus.ERROR,
                        errorMessage = err.message ?: "Gagal meminta izin USB.",
                    )
                }
            }
        }
    }

    fun sendControlCommand(
        elapsedSeconds: Int,
        isHolding: Boolean,
        barStep: Int,
        blinkOn: Boolean,
    ) {
        val conn = connection ?: return
        val outEp = endpointOut ?: return
        val payload = QrmaUsbProtocol.buildOutCommand(
            elapsedSeconds = elapsedSeconds,
            isHolding = isHolding,
            barStep = barStep,
            blinkOn = blinkOn,
        )
        scope.launch {
            runCatching {
                conn.bulkTransfer(outEp, payload, payload.size, 80)
            }
        }
    }

    fun disconnectDevice() {
        ioJob?.cancel()
        ioJob = null
        runCatching {
            val iface = claimedInterface
            if (iface != null) connection?.releaseInterface(iface)
        }
        runCatching { connection?.close() }
        connection = null
        claimedInterface = null
        endpointIn = null
        endpointOut = null
        activeDevice = null

        _state.update {
            QrmaUsbState(
                status = UsbConnectionStatus.DISCONNECTED,
                isHandHolding = false,
            )
        }
    }

    fun release() {
        disconnectDevice()
        watchdogJob?.cancel()
        watchdogJob = null
        if (receiverRegistered) {
            runCatching { appContext.unregisterReceiver(usbReceiver) }
            receiverRegistered = false
        }
        scope.cancel()
    }

    private fun openDevice(device: UsbDevice) {
        val manager = usbManager ?: return
        disconnectDevice()

        val vidPid = String.format(java.util.Locale.US, "%04X:%04X", device.vendorId, device.productId)
        _state.update {
            it.copy(
                status = UsbConnectionStatus.CONNECTING,
                deviceName = device.productName ?: "QRMA 999 USB",
                vidPidLabel = vidPid,
                errorMessage = null,
            )
        }

        val conn = manager.openDevice(device)
        if (conn == null) {
            _state.update {
                it.copy(
                    status = UsbConnectionStatus.ERROR,
                    errorMessage = "Gagal membuka koneksi USB QRMA.",
                )
            }
            return
        }

        if (device.interfaceCount <= 0) {
            conn.close()
            _state.update {
                it.copy(
                    status = UsbConnectionStatus.ERROR,
                    errorMessage = "Antarmuka HID USB tidak ditemukan.",
                )
            }
            return
        }

        val iface = device.getInterface(
            QrmaUsbProtocol.INTERFACE_INDEX.coerceAtMost(device.interfaceCount - 1),
        )
        if (!conn.claimInterface(iface, true)) {
            conn.close()
            _state.update {
                it.copy(
                    status = UsbConnectionStatus.ERROR,
                    errorMessage = "Tidak dapat mengklaim antarmuka USB HID.",
                )
            }
            return
        }

        var inEp: UsbEndpoint? = null
        var outEp: UsbEndpoint? = null
        for (i in 0 until iface.endpointCount) {
            val ep = iface.getEndpoint(i)
            val isInterruptOrBulk = ep.type == UsbConstants.USB_ENDPOINT_XFER_INT ||
                ep.type == UsbConstants.USB_ENDPOINT_XFER_BULK
            if (!isInterruptOrBulk) continue
            if (ep.direction == UsbConstants.USB_DIR_IN && (ep.address == QrmaUsbProtocol.EP_IN_ADDRESS || inEp == null)) {
                inEp = ep
            } else if (ep.direction == UsbConstants.USB_DIR_OUT && (ep.address == QrmaUsbProtocol.EP_OUT_ADDRESS || outEp == null)) {
                outEp = ep
            }
        }

        if (inEp == null) {
            runCatching { conn.releaseInterface(iface) }
            conn.close()
            _state.update {
                it.copy(
                    status = UsbConnectionStatus.ERROR,
                    errorMessage = "Endpoint sensor IN (0x81) tidak ditemukan.",
                )
            }
            return
        }

        activeDevice = device
        connection = conn
        claimedInterface = iface
        endpointIn = inEp
        endpointOut = outEp

        _state.update {
            it.copy(
                status = UsbConnectionStatus.CONNECTED,
                deviceName = device.productName ?: "QRMA 999 USB",
                vidPidLabel = vidPid,
                errorMessage = null,
            )
        }

        startReadLoop(conn, inEp, outEp)
    }

    private fun startReadLoop(
        conn: UsbDeviceConnection,
        inEp: UsbEndpoint,
        outEp: UsbEndpoint?,
    ) {
        val readBuf = ByteArray(maxOf(inEp.maxPacketSize, QrmaUsbProtocol.REPORT_SIZE))
        ioJob = scope.launch {
            // Initial idle handshake matching PCAPNG startup command: 01 00 03 00 00 00 00 00
            if (outEp != null) {
                val initCmd = QrmaUsbProtocol.buildOutCommand(
                    elapsedSeconds = 0,
                    isHolding = false,
                    barStep = 0,
                    blinkOn = false,
                )
                runCatching { conn.bulkTransfer(outEp, initCmd, initCmd.size, 80) }
            }

            while (isActive) {
                val transferred = runCatching {
                    conn.bulkTransfer(inEp, readBuf, readBuf.size, 120)
                }.getOrDefault(-1)

                if (transferred >= QrmaUsbProtocol.REPORT_SIZE) {
                    val now = System.currentTimeMillis()
                    val reading = QrmaUsbProtocol.parseInReport(readBuf, transferred, now)
                    if (reading != null) {
                        _state.update { cur ->
                            cur.copy(
                                status = UsbConnectionStatus.CONNECTED,
                                latestReading = reading,
                                isHandHolding = reading.isHandHolding,
                                packetCount = cur.packetCount + 1L,
                                lastValidPacketMillis = now,
                            )
                        }
                    }
                } else {
                    delay(12L)
                }
            }
        }
    }

    private fun startSensorWatchdog() {
        watchdogJob = scope.launch {
            while (isActive) {
                delay(350L)
                val cur = _state.value
                if (cur.isHandHolding) {
                    val age = System.currentTimeMillis() - cur.lastValidPacketMillis
                    if (age > QrmaUsbProtocol.SENSOR_TIMEOUT_MS) {
                        _state.update { it.copy(isHandHolding = false) }
                    }
                }
            }
        }
    }

    private fun findQrmaDevice(manager: UsbManager): UsbDevice? {
        return manager.deviceList.values.firstOrNull { isMatchingQrmaDevice(it) }
    }

    private fun isMatchingQrmaDevice(device: UsbDevice): Boolean {
        return device.vendorId == QrmaUsbProtocol.VENDOR_ID &&
            device.productId == QrmaUsbProtocol.PRODUCT_ID
    }

    private fun registerReceiver() {
        if (receiverRegistered) return
        val filter = IntentFilter().apply {
            addAction(permissionAction)
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        ContextCompat.registerReceiver(
            appContext,
            usbReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )
        receiverRegistered = true
    }
}
