package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.MetabolicMetrics
import com.example.data.VitalMetrics
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.PulseRose
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManualInputSheet(
    currentVitals: VitalMetrics,
    currentMetabolic: MetabolicMetrics,
    onApply: (VitalMetrics, MetabolicMetrics) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var hrText by remember { mutableStateOf(currentVitals.heartRateBpm.toString()) }
    var spo2Text by remember { mutableStateOf(currentVitals.spo2Percent.toString()) }
    var sysText by remember { mutableStateOf(currentVitals.systolicMmHg.toString()) }
    var diaText by remember { mutableStateOf(currentVitals.diastolicMmHg.toString()) }
    var uricText by remember { mutableStateOf(String.format(Locale.US, "%.1f", currentMetabolic.uricAcidMgDl)) }
    var cholText by remember { mutableStateOf(currentMetabolic.totalCholesterolMgDl.toString()) }
    var ldlText by remember { mutableStateOf(currentMetabolic.ldlMgDl.toString()) }
    var hdlText by remember { mutableStateOf(currentMetabolic.hdlMgDl.toString()) }
    var tgText by remember { mutableStateOf(currentMetabolic.triglyceridesMgDl.toString()) }
    var glucoseText by remember { mutableStateOf(currentMetabolic.bloodSugarMgDl.toString()) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClinicalSurfaceElevated,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Input Hasil Lab & Vital Asli",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "Masukkan hasil pemeriksaan laboratorium atau alat medis Anda agar gelombang dan skor 12 organ terkalibrasi sesuai data nyata.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            SectionEyebrow(label = "Tanda Vital", accent = SurgicalCyan)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClinicalNumberField("Detak Jantung (BPM)", hrText, { hrText = it }, Modifier.weight(1f), "input_hr")
                ClinicalNumberField("SpO2 (%)", spo2Text, { spo2Text = it }, Modifier.weight(1f), "input_spo2")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClinicalNumberField("Sistolik (mmHg)", sysText, { sysText = it }, Modifier.weight(1f), "input_sys")
                ClinicalNumberField("Diastolik (mmHg)", diaText, { diaText = it }, Modifier.weight(1f), "input_dia")
            }

            SectionEyebrow(label = "Panel Metabolik Darah", accent = SurgicalCyan)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClinicalNumberField("Asam Urat (mg/dL)", uricText, { uricText = it }, Modifier.weight(1f), "input_uric", decimal = true)
                ClinicalNumberField("Gula Darah (mg/dL)", glucoseText, { glucoseText = it }, Modifier.weight(1f), "input_glucose")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClinicalNumberField("Kolesterol Total", cholText, { cholText = it }, Modifier.weight(1f), "input_chol")
                ClinicalNumberField("Trigliserida", tgText, { tgText = it }, Modifier.weight(1f), "input_tg")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClinicalNumberField("LDL (mg/dL)", ldlText, { ldlText = it }, Modifier.weight(1f), "input_ldl")
                ClinicalNumberField("HDL (mg/dL)", hdlText, { hdlText = it }, Modifier.weight(1f), "input_hdl")
            }

            errorMessage?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = PulseRose,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ClinicalBorder),
                ) {
                    Text(text = stringResource(R.string.action_close), color = TextPrimary)
                }
                Button(
                    onClick = {
                        val hr = hrText.trim().toIntOrNull()
                        val spo2 = spo2Text.trim().toIntOrNull()
                        val sys = sysText.trim().toIntOrNull()
                        val dia = diaText.trim().toIntOrNull()
                        val uric = uricText.trim().replace(',', '.').toFloatOrNull()
                        val chol = cholText.trim().toIntOrNull()
                        val ldl = ldlText.trim().toIntOrNull()
                        val hdl = hdlText.trim().toIntOrNull()
                        val tg = tgText.trim().toIntOrNull()
                        val glu = glucoseText.trim().toIntOrNull()

                        if (hr == null || spo2 == null || sys == null || dia == null ||
                            uric == null || chol == null || ldl == null || hdl == null || tg == null || glu == null
                        ) {
                            errorMessage = "Mohon isi semua kolom dengan angka yang valid."
                        } else if (hr !in 35..220 || spo2 !in 70..100 || sys !in 70..250 || dia !in 40..150 ||
                            uric !in 1f..20f || chol !in 50..500 || glu !in 30..600
                        ) {
                            errorMessage = "Beberapa nilai berada di luar rentang klinis wajar."
                        } else {
                            errorMessage = null
                            onApply(
                                currentVitals.copy(
                                    heartRateBpm = hr,
                                    spo2Percent = spo2,
                                    systolicMmHg = sys,
                                    diastolicMmHg = dia,
                                ),
                                MetabolicMetrics(
                                    uricAcidMgDl = uric,
                                    totalCholesterolMgDl = chol,
                                    ldlMgDl = ldl.coerceIn(20, 350),
                                    hdlMgDl = hdl.coerceIn(10, 150),
                                    triglyceridesMgDl = tg.coerceIn(20, 1000),
                                    bloodSugarMgDl = glu,
                                ),
                            )
                        }
                    },
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("apply_manual_lab_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurgicalCyan,
                        contentColor = ClinicalBackground,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.action_apply),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClinicalNumberField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    testTag: String,
    decimal: Boolean = false,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
            )
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = SurgicalCyan,
            unfocusedBorderColor = ClinicalBorder,
            focusedLabelColor = SurgicalCyan,
            unfocusedLabelColor = TextMuted,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            cursorColor = SurgicalCyan,
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.testTag(testTag),
    )
}
