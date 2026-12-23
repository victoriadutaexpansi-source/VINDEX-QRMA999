package com.example.data.usb

/**
 * Exact USB HID protocol specification reverse-engineered from NEW_PCA(1) (1).txt:
 * - Device: VID 0x5608 (22024), PID 0x0808 (2056), Interface 0 (HID Class 0x03)
 * - Endpoint IN:  0x81 (Interrupt, 8 bytes/report, ~50 Hz)
 *     Frame: [0x08, sensorByte, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06]
 *     sensorByte bit 7 (0x80): 1 = idle / sensor released (e.g. 0x9B..0x9E)
 *                              0 = hand gripping sensor rod (0x00..0x7F, steady ~0x1A..0x1F)
 * - Endpoint OUT: 0x02 (Interrupt, 8 bytes/command)
 *     Frame: [0x01, barMask, 0x03, onesDigit, tensDigit, blinkFlag, 0x00, 0x00]
 *     barMask: 0x00, 0x80, 0xC0, 0xE0, 0xF0, 0xF8, 0xFC
 *     onesDigit/tensDigit: BCD seconds counter (00..60)
 *     blinkFlag: 0x00 or 0x80
 */
data class QrmaSensorReading(
    val rawSensorByte: Int,
    val isHandHolding: Boolean,
    val signalQuality: Int,
    val rawHex: String,
    val timestampMillis: Long,
)

object QrmaUsbProtocol {
    const val VENDOR_ID = 0x5608 // 22024
    const val PRODUCT_ID = 0x0808 // 2056
    const val INTERFACE_INDEX = 0
    const val EP_IN_ADDRESS = 0x81
    const val EP_OUT_ADDRESS = 0x02
    const val REPORT_SIZE = 8
    const val SCAN_DURATION_SECONDS = 60
    const val SENSOR_TIMEOUT_MS = 1_200L

    private val SIGNATURE_TAIL = byteArrayOf(0x01, 0x02, 0x03, 0x04, 0x05, 0x06)
    private val BAR_MASKS = byteArrayOf(
        0x00.toByte(),
        0x80.toByte(),
        0xC0.toByte(),
        0xE0.toByte(),
        0xF0.toByte(),
        0xF8.toByte(),
        0xFC.toByte(),
    )

    fun parseInReport(
        buffer: ByteArray,
        length: Int,
        nowMillis: Long = System.currentTimeMillis(),
    ): QrmaSensorReading? {
        if (length < REPORT_SIZE) return null
        if (buffer[0] != 0x08.toByte()) return null
        for (i in SIGNATURE_TAIL.indices) {
            if (buffer[2 + i] != SIGNATURE_TAIL[i]) return null
        }

        val rawByte = buffer[1].toInt() and 0xFF
        val isHolding = (rawByte and 0x80) == 0
        val mag = rawByte and 0x7F
        val quality = if (!isHolding) {
            0
        } else {
            // Steady handheld contact recorded around 24..34; initial touch sweeps 5..122
            val distanceFromIdeal = kotlin.math.abs(mag - 28)
            (99 - (distanceFromIdeal / 2)).coerceIn(60, 99)
        }

        val hex = buildString(24) {
            for (i in 0 until REPORT_SIZE) {
                if (i > 0) append(' ')
                append(String.format(java.util.Locale.US, "%02X", buffer[i].toInt() and 0xFF))
            }
        }

        return QrmaSensorReading(
            rawSensorByte = rawByte,
            isHandHolding = isHolding,
            signalQuality = quality,
            rawHex = hex,
            timestampMillis = nowMillis,
        )
    }

    fun buildOutCommand(
        elapsedSeconds: Int,
        isHolding: Boolean,
        barStep: Int,
        blinkOn: Boolean,
    ): ByteArray {
        val clampedSec = elapsedSeconds.coerceIn(0, SCAN_DURATION_SECONDS)
        val barMask = if (isHolding) {
            BAR_MASKS[barStep.coerceIn(0, BAR_MASKS.lastIndex)]
        } else {
            0x00.toByte()
        }
        val ones = (clampedSec % 10).toByte()
        val tens = (clampedSec / 10).toByte()
        val blink = if (blinkOn && isHolding) 0x80.toByte() else 0x00.toByte()

        return byteArrayOf(
            0x01.toByte(),
            barMask,
            0x03.toByte(),
            ones,
            tens,
            blink,
            0x00.toByte(),
            0x00.toByte(),
        )
    }
}
