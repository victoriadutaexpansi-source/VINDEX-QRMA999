package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.rounded.Height
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.PatientData
import com.example.ui.components.ClinicalPanelCard
import com.example.ui.components.RadialScoreGauge
import com.example.ui.components.ReferenceRangeBar
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StatusPill
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurface
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.ClinicalViewportBg
import com.example.ui.theme.MetabolicViolet
import com.example.ui.theme.PulseRose
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TelemetryValueSmall
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import java.util.Locale
import kotlin.math.roundToInt

private val GenderOptions = listOf("Laki-laki", "Perempuan")

@Composable
fun PatientDataScreen(
    patient: PatientData,
    onSavePatient: (PatientData, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    var name by remember(patient) { mutableStateOf(patient.fullName) }
    var ageText by remember(patient) { mutableStateOf(patient.age.toString()) }
    var weightText by remember(patient) { mutableStateOf(patient.weightKg.roundToInt().toString()) }
    var heightText by remember(patient) { mutableStateOf(patient.heightCm.roundToInt().toString()) }
    var gender by remember(patient) { mutableStateOf(patient.gender) }
    var notes by remember(patient) { mutableStateOf(patient.notes) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val draftPatient = remember(name, ageText, weightText, heightText, gender, notes) {
        PatientData(
            fullName = name.trim(),
            age = ageText.toIntOrNull()?.coerceIn(1, 120) ?: patient.age,
            gender = gender,
            weightKg = weightText.replace(",", ".").toFloatOrNull()?.coerceIn(15f, 250f) ?: patient.weightKg,
            heightCm = heightText.replace(",", ".").toFloatOrNull()?.coerceIn(60f, 240f) ?: patient.heightCm,
            notes = notes.trim(),
        )
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = SurgicalCyan,
        unfocusedBorderColor = ClinicalBorder,
        focusedLabelColor = SurgicalCyan,
        unfocusedLabelColor = TextSecondary,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        cursorColor = SurgicalCyan,
        focusedContainerColor = ClinicalBackground,
        unfocusedContainerColor = ClinicalBackground,
    )

    fun submit(goToPindai: Boolean) {
        val parsedAge = ageText.toIntOrNull()
        val parsedWeight = weightText.replace(",", ".").toFloatOrNull()
        val parsedHeight = heightText.replace(",", ".").toFloatOrNull()
        when {
            parsedAge == null || parsedAge !in 1..120 -> {
                validationError = "Masukkan usia valid (1–120 tahun)."
            }
            parsedWeight == null || parsedWeight !in 15f..250f -> {
                validationError = "Masukkan berat badan valid (15–250 kg)."
            }
            parsedHeight == null || parsedHeight !in 60f..240f -> {
                validationError = "Masukkan tinggi badan valid (60–240 cm)."
            }
            else -> {
                validationError = null
                onSavePatient(
                    draftPatient.copy(
                        fullName = name.trim().ifBlank { "Pasien Umum" },
                        age = parsedAge,
                        weightKg = parsedWeight,
                        heightCm = parsedHeight,
                    ),
                    goToPindai,
                )
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Header Command Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = stringResource(R.string.patient_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurgicalCyanContainer,
                        border = BorderStroke(1.dp, SurgicalCyan.copy(alpha = 0.5f)),
                    ) {
                        Text(
                            text = "LAYER 1 • QRMA 999",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurgicalCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "Lengkapi identitas pasien sebelum melanjutkan ke pemeriksaan Pindai 12 organ.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }

        // 2-Column Horizontal Split Layout
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // LEFT COLUMN: Registration Form
            ClinicalPanelCard(
                modifier = Modifier
                    .weight(1.32f)
                    .fillMaxHeight(),
                borderColor = SurgicalCyan.copy(alpha = 0.35f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionEyebrow(label = "Formulir Registrasi Pasien", accent = SurgicalCyan)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                name = it
                                validationError = null
                            },
                            label = { Text("Nama Lengkap") },
                            placeholder = { Text("Contoh: Budi Santoso", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Default.Person, null, tint = SurgicalCyan) },
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1.6f)
                                .testTag("patient_name_input"),
                        )
                        OutlinedTextField(
                            value = ageText,
                            onValueChange = {
                                ageText = it.filter { ch -> ch.isDigit() }.take(3)
                                validationError = null
                            },
                            label = { Text("Usia (thn)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(0.75f)
                                .testTag("patient_age_input"),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = {
                                weightText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(5)
                                validationError = null
                            },
                            label = { Text("Berat (kg)") },
                            leadingIcon = { Icon(Icons.Rounded.MonitorWeight, null, tint = VitalEmerald) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("patient_weight_input"),
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = {
                                heightText = it.filter { ch -> ch.isDigit() || ch == '.' || ch == ',' }.take(5)
                                validationError = null
                            },
                            label = { Text("Tinggi (cm)") },
                            leadingIcon = { Icon(Icons.Rounded.Height, null, tint = MetabolicViolet) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("patient_height_input"),
                        )
                    }

                    // Gender Chips
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text("Jenis Kelamin", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GenderOptions.forEach { opt ->
                                val selected = gender == opt
                                FilterChip(
                                    selected = selected,
                                    onClick = { gender = opt },
                                    label = {
                                        Text(
                                            text = opt,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = ClinicalBackground,
                                        labelColor = TextSecondary,
                                        selectedContainerColor = SurgicalCyanContainer,
                                        selectedLabelColor = SurgicalCyan,
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = selected,
                                        borderColor = ClinicalBorder,
                                        selectedBorderColor = SurgicalCyan,
                                    ),
                                    modifier = Modifier.testTag("patient_gender_${opt.lowercase()}"),
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it.take(120) },
                        label = { Text("Keluhan / Catatan Klinis (Opsional)") },
                        placeholder = { Text("Contoh: pegal sendi lutut, kontrol rutin...", color = TextMuted) },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("patient_notes_input"),
                    )

                    if (validationError != null) {
                        Text(
                            text = validationError ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = PulseRose,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        OutlinedButton(
                            onClick = { submit(goToPindai = false) },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ClinicalBorder),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("patient_save_only_button"),
                        ) {
                            Icon(Icons.Default.CheckCircle, null, tint = VitalEmerald, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                        }

                        Button(
                            onClick = { submit(goToPindai = true) },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurgicalCyan,
                                contentColor = ClinicalBackground,
                            ),
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("patient_save_and_scan_button"),
                        ) {
                            Icon(Icons.Rounded.Radar, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Simpan & Lanjut ke Pindai",
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            // RIGHT COLUMN: Live Patient Identity Card + Auto BMI Gauge + Readiness Preview
            Column(
                modifier = Modifier
                    .weight(0.96f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Identity Card
                ClinicalPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = VitalEmerald.copy(alpha = 0.42f),
                    backgroundColor = ClinicalSurfaceElevated,
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(SurgicalCyanContainer.copy(alpha = 0.45f), Color.Transparent),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(Icons.Default.Badge, null, tint = VitalEmerald, modifier = Modifier.size(14.dp))
                                Text(
                                    text = "KARTU PASIEN AKTIF",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VitalEmerald,
                                )
                            }
                            Text(
                                text = draftPatient.displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${draftPatient.age} thn • ${draftPatient.gender}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }

                // Auto-calculated BMI (IMT) Card
                ClinicalPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = draftPatient.bmiStatus.color.copy(alpha = 0.42f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            SectionEyebrow(label = "Indeks Massa Tubuh (IMT)", accent = SurgicalCyan)
                            StatusPill(status = draftPatient.bmiStatus)
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            RadialScoreGauge(
                                score = draftPatient.bmiGaugeScore,
                                status = draftPatient.bmiStatus,
                                subtitle = draftPatient.bmiCategory.uppercase(),
                                size = 86.dp,
                                strokeWidth = 8.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = String.format(Locale.US, "%.1f kg/m²", draftPatient.bmi),
                                    style = TelemetryValueSmall.copy(color = draftPatient.bmiStatus.color),
                                )
                                ReferenceRangeBar(
                                    value = draftPatient.bmi,
                                    minValue = 15f,
                                    normalHigh = 24.9f,
                                    borderlineHigh = 29.9f,
                                    maxValue = 38f,
                                    accentColor = draftPatient.bmiStatus.color,
                                )
                            }
                        }
                    }
                }

                // Readiness Mini Hologram Preview
                ClinicalPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SurgicalCyan.copy(alpha = 0.35f),
                    backgroundColor = ClinicalViewportBg,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_body_holo),
                            contentDescription = "Pratinjau pemindaian tubuh holografik",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ClinicalBackground),
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "SIAP DIPINDAI",
                                style = MaterialTheme.typography.labelSmall,
                                color = VitalEmerald,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "3 Gelombang + 12 Organ Tubuh",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                            )
                            Text(
                                text = if (draftPatient.notes.isNotBlank()) {
                                    "Catatan: ${draftPatient.notes}"
                                } else {
                                    "Sensor EKG, SpO2, ABP, dan resonansi 12 organ siap digunakan."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
