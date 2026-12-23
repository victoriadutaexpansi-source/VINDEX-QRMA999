package com.example.data.printer

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.print.pdf.PrintedPdfDocument
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileOutputStream
import java.util.UUID

data class PairedPrinterDevice(
    val name: String,
    val address: String,
)

sealed interface ThermalPrintResult {
    data class Success(val message: String) : ThermalPrintResult
    data class Failure(val message: String) : ThermalPrintResult
}

object ThermalBluetoothPrinter {
    private val SPP_UUID: UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB")

    fun hasBluetoothPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun isBluetoothEnabled(context: Context): Boolean {
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter: BluetoothAdapter? = manager?.adapter
        return adapter?.isEnabled == true
    }

    @SuppressLint("MissingPermission")
    fun listPairedDevices(context: Context): List<PairedPrinterDevice> {
        if (!hasBluetoothPermission(context)) return emptyList()
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter ?: return emptyList()
        if (!adapter.isEnabled) return emptyList()

        return runCatching {
            adapter.bondedDevices.orEmpty()
                .map { device ->
                    PairedPrinterDevice(
                        name = device.name?.takeIf { it.isNotBlank() } ?: "Printer BT",
                        address = device.address,
                    )
                }
                .sortedWith(
                    compareByDescending<PairedPrinterDevice> {
                        val lower = it.name.lowercase()
                        lower.contains("print") || lower.contains("pos") || lower.contains("rpp") ||
                            lower.contains("mpt") || lower.contains("58") || lower.contains("thermal")
                    }.thenBy { it.name },
                )
        }.getOrDefault(emptyList())
    }

    @SuppressLint("MissingPermission")
    suspend fun printViaBluetooth(
        context: Context,
        deviceAddress: String,
        receipt: ThermalReceiptContent,
    ): ThermalPrintResult = withContext(Dispatchers.IO) {
        if (!hasBluetoothPermission(context)) {
            return@withContext ThermalPrintResult.Failure("Izin Bluetooth belum diberikan.")
        }
        val manager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = manager?.adapter
            ?: return@withContext ThermalPrintResult.Failure("Perangkat tidak mendukung Bluetooth.")
        if (!adapter.isEnabled) {
            return@withContext ThermalPrintResult.Failure("Nyalakan Bluetooth terlebih dahulu.")
        }

        val device: BluetoothDevice = try {
            adapter.getRemoteDevice(deviceAddress)
        } catch (_: Throwable) {
            return@withContext ThermalPrintResult.Failure("Alamat printer Bluetooth tidak valid.")
        }

        val payload = ThermalReceiptBuilder.toEscPosBytes(receipt)
        var socket: android.bluetooth.BluetoothSocket? = null
        try {
            runCatching { adapter.cancelDiscovery() }
            socket = device.createRfcommSocketToServiceRecord(SPP_UUID)
            socket.connect()
            val out = socket.outputStream
            out.write(payload)
            out.flush()
            ThermalPrintResult.Success("Struk 58mm terkirim ke ${device.name ?: "Printer BT"}")
        } catch (_: Throwable) {
            ThermalPrintResult.Failure("Gagal terhubung ke printer 58mm. Pastikan printer menyala & terpasang.")
        } finally {
            runCatching { socket?.close() }
        }
    }

    /**
     * System print / PDF fallback formatted tightly to 58mm thermal roll width.
     */
    fun printViaSystemManager(
        context: Context,
        jobName: String,
        receipt: ThermalReceiptContent,
    ): ThermalPrintResult {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: return ThermalPrintResult.Failure("Layanan cetak sistem tidak tersedia.")

        val attributes = PrintAttributes.Builder()
            // 58mm ≈ 2283 mils width; generous length for full receipt
            .setMediaSize(PrintAttributes.MediaSize("ROLL_58MM", "Thermal 58mm", 2283, 6200))
            .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            .build()

        val adapter = object : PrintDocumentAdapter() {
            private var pdfDocument: PrintedPdfDocument? = null

            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?,
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }
                pdfDocument = PrintedPdfDocument(context, newAttributes)
                val info = PrintDocumentInfo.Builder("$jobName.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()
                callback.onLayoutFinished(info, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback,
            ) {
                val doc = pdfDocument ?: run {
                    callback.onWriteFailed("Dokumen cetak gagal dibuat.")
                    return
                }
                try {
                    val page = doc.startPage(0)
                    val canvas: Canvas = page.canvas
                    canvas.drawColor(Color.WHITE)

                    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = Color.BLACK
                        textSize = 7.4f
                        typeface = Typeface.MONOSPACE
                    }
                    val boldPaint = Paint(paint).apply {
                        typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                    }

                    var y = 18f
                    val x = 8f
                    val lineHeight = 10.2f

                    receipt.lines.forEachIndexed { idx, line ->
                        val isBold = idx <= 2 ||
                            line == "DATA PASIEN" ||
                            line == "HASIL PEMERIKSAAN" ||
                            line == "RINGKASAN ORGAN" ||
                            line.startsWith("Operator pemeriksa") ||
                            line == ThermalReceiptBuilder.OPERATOR_NAME
                        canvas.drawText(line, x, y, if (isBold) boldPaint else paint)
                        y += lineHeight
                    }

                    doc.finishPage(page)
                    FileOutputStream(destination.fileDescriptor).use { out ->
                        doc.writeTo(out)
                    }
                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (err: Throwable) {
                    callback.onWriteFailed(err.message ?: "Gagal menulis dokumen cetak.")
                } finally {
                    doc.close()
                    pdfDocument = null
                }
            }
        }

        return runCatching {
            printManager.print(jobName, adapter, attributes)
            ThermalPrintResult.Success("Dialog cetak sistem 58mm dibuka.")
        }.getOrElse {
            ThermalPrintResult.Failure("Tidak dapat membuka layanan cetak sistem.")
        }
    }
}
