package com.example.ui.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.HealthSnapshot
import com.example.data.printer.PairedPrinterDevice
import com.example.data.printer.ThermalBluetoothPrinter
import com.example.data.printer.ThermalPrintResult
import com.example.data.printer.ThermalReceiptBuilder
import com.example.ui.theme.ArterialAmber
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurface
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.PulseRose
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import kotlinx.coroutines.launch

@Composable
fun ThermalPrintDialog(
    snapshot: HealthSnapshot,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val receipt = remember(snapshot) { ThermalReceiptBuilder.build(snapshot) }

    var hasPermission by remember { mutableStateOf(ThermalBluetoothPrinter.hasBluetoothPermission(context)) }
    var btEnabled by remember { mutableStateOf(ThermalBluetoothPrinter.isBluetoothEnabled(context)) }
    var devices by remember { mutableStateOf<List<PairedPrinterDevice>>(emptyList()) }
    var selectedAddress by remember { mutableStateOf<String?>(null) }
    var isPrinting by remember { mutableStateOf(false) }
    var feedback by remember { mutableStateOf<ThermalPrintResult?>(null) }

    fun refreshPrinters() {
        hasPermission = ThermalBluetoothPrinter.hasBluetoothPermission(context)
        btEnabled = ThermalBluetoothPrinter.isBluetoothEnabled(context)
        val list = ThermalBluetoothPrinter.listPairedDevices(context)
        devices = list
        if (selectedAddress == null || list.none { it.address == selectedAddress }) {
            selectedAddress = list.firstOrNull()?.address
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        refreshPrinters()
    }

    LaunchedEffect(Unit) {
        if (hasPermission) {
            refreshPrinters()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 760.dp)
                .heightIn(max = 430.dp),
            shape = RoundedCornerShape(18.dp),
            color = ClinicalSurface,
            border = BorderStroke(1.dp, SurgicalCyan.copy(alpha = 0.5f)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(Icons.Rounded.Print, null, tint = SurgicalCyan, modifier = Modifier.size(22.dp))
                        Column {
                            Text(
                                text = "Cetak Struk Thermal 58mm",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                            )
                            Text(
                                text = "Koneksi Bluetooth ESC/POS atau Cetak Sistem / PDF",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_print_dialog_button"),
                    ) {
                        Icon(Icons.Rounded.Close, "Tutup dialog cetak", tint = TextSecondary)
                    }
                }

                // 2-Column Body: White 58mm Receipt Preview (Left) | Printer Connection Controls (Right)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // LEFT: Authentic 58mm Thermal Paper Preview
                    Surface(
                        modifier = Modifier
                            .weight(1.05f)
                            .heightIn(min = 180.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFFFAF9F6),
                        border = BorderStroke(1.dp, ClinicalBorder),
                    ) {
                        Column(
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                        ) {
                            receipt.lines.forEachIndexed { idx, line ->
                                val isBold = idx <= 2 ||
                                    line == "DATA PASIEN" ||
                                    line == "HASIL PEMERIKSAAN" ||
                                    line == "RINGKASAN ORGAN" ||
                                    line.startsWith("Operator pemeriksa") ||
                                    line == ThermalReceiptBuilder.OPERATOR_NAME
                                Text(
                                    text = line.ifEmpty { " " },
                                    fontFamily = MonoFontFamily,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                                    color = Color(0xFF14181F),
                                )
                            }
                        }
                    }

                    // RIGHT: Bluetooth 58mm Printer Selector & Print Actions
                    Column(
                        modifier = Modifier
                            .weight(0.95f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionEyebrow(label = "Printer Bluetooth 58mm", accent = SurgicalCyan)
                            IconButton(
                                onClick = {
                                    if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                                        permissionLauncher.launch(
                                            arrayOf(
                                                Manifest.permission.BLUETOOTH_CONNECT,
                                                Manifest.permission.BLUETOOTH_SCAN,
                                            ),
                                        )
                                    } else {
                                        refreshPrinters()
                                    }
                                },
                                modifier = Modifier.testTag("refresh_printers_button"),
                            ) {
                                Icon(Icons.Rounded.Refresh, "Muat ulang printer Bluetooth", tint = SurgicalCyan)
                            }
                        }

                        if (!hasPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ClinicalSurfaceElevated,
                                border = BorderStroke(1.dp, ArterialAmber.copy(alpha = 0.5f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Text(
                                        text = "Izinkan akses Bluetooth untuk mencari printer thermal 58mm yang terpasang.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                    )
                                    Button(
                                        onClick = {
                                            permissionLauncher.launch(
                                                arrayOf(
                                                    Manifest.permission.BLUETOOTH_CONNECT,
                                                    Manifest.permission.BLUETOOTH_SCAN,
                                                ),
                                            )
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = ArterialAmber,
                                            contentColor = ClinicalBackground,
                                        ),
                                        modifier = Modifier.height(48.dp),
                                    ) {
                                        Icon(Icons.Rounded.Bluetooth, null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Izinkan Bluetooth", style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        } else if (!btEnabled) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ClinicalSurfaceElevated,
                                border = BorderStroke(1.dp, ArterialAmber.copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = "Bluetooth nonaktif. Aktifkan Bluetooth & pasangkan printer 58mm di Pengaturan perangkat.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ArterialAmber,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        } else if (devices.isEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = ClinicalBackground,
                                border = BorderStroke(1.dp, ClinicalBorder),
                            ) {
                                Text(
                                    text = "Belum ada printer Bluetooth yang dipasangkan. Pasangkan printer 58mm melalui Pengaturan Bluetooth lalu ketuk segarkan.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                    modifier = Modifier.padding(10.dp),
                                )
                            }
                        } else {
                            devices.forEach { device ->
                                val selected = selectedAddress == device.address
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { selectedAddress = device.address }
                                        .testTag("printer_device_${device.address}"),
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) SurgicalCyanContainer else ClinicalBackground,
                                    border = BorderStroke(1.dp, if (selected) SurgicalCyan else ClinicalBorder),
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bluetooth,
                                            contentDescription = null,
                                            tint = if (selected) SurgicalCyan else TextMuted,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = device.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) SurgicalCyan else TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                            Text(
                                                text = device.address,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = TextMuted,
                                            )
                                        }
                                        if (selected) {
                                            Icon(Icons.Rounded.CheckCircle, null, tint = VitalEmerald, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        feedback?.let { res ->
                            val isOk = res is ThermalPrintResult.Success
                            val msg = when (res) {
                                is ThermalPrintResult.Success -> res.message
                                is ThermalPrintResult.Failure -> res.message
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = (if (isOk) VitalEmerald else PulseRose).copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, (if (isOk) VitalEmerald else PulseRose).copy(alpha = 0.45f)),
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isOk) VitalEmerald else PulseRose,
                                    modifier = Modifier.padding(8.dp),
                                )
                            }
                        }

                        Button(
                            onClick = {
                                val target = selectedAddress
                                if (target == null) {
                                    feedback = ThermalPrintResult.Failure("Pilih printer Bluetooth 58mm terlebih dahulu.")
                                    return@Button
                                }
                                isPrinting = true
                                feedback = null
                                scope.launch {
                                    val result = ThermalBluetoothPrinter.printViaBluetooth(
                                        context = context,
                                        deviceAddress = target,
                                        receipt = receipt,
                                    )
                                    feedback = result
                                    isPrinting = false
                                }
                            },
                            enabled = !isPrinting && selectedAddress != null,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurgicalCyan,
                                contentColor = ClinicalBackground,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("confirm_bt_print_button"),
                        ) {
                            if (isPrinting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = ClinicalBackground,
                                    strokeWidth = 2.dp,
                                )
                            } else {
                                Icon(Icons.Rounded.Print, null, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isPrinting) "Mencetak..." else "Cetak Bluetooth 58mm",
                                style = MaterialTheme.typography.labelLarge,
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                feedback = ThermalBluetoothPrinter.printViaSystemManager(
                                    context = context,
                                    jobName = "QRMA999_${snapshot.patient.displayName.replace(" ", "_")}",
                                    receipt = receipt,
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ClinicalBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("system_print_fallback_button"),
                        ) {
                            Icon(Icons.Rounded.PictureAsPdf, null, tint = VitalEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Cetak Sistem / PDF 58mm", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}
