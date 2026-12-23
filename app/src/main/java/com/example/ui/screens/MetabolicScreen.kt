package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bloodtype
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClinicalEvaluator
import com.example.data.ClinicalStatus
import com.example.data.printer.ThermalReceiptBuilder
import com.example.ui.VitaScanUiState
import com.example.ui.components.ClinicalPanelCard
import com.example.ui.components.RadialScoreGauge
import com.example.ui.components.ReferenceRangeBar
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.StatusPill
import com.example.ui.components.ThermalPrintDialog
import com.example.ui.theme.ArterialAmber
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.MetabolicViolet
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.TelemetryValueMedium
import com.example.ui.theme.TelemetryValueSmall
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import java.util.Locale

@Composable
fun MetabolicScreen(
    uiState: VitaScanUiState,
    modifier: Modifier = Modifier,
) {
    val metabolic = uiState.snapshot.metabolic
    val vitals = uiState.snapshot.vitals
    val uaStatus = ClinicalEvaluator.evaluateUricAcid(metabolic.uricAcidMgDl)
    val cholStatus = ClinicalEvaluator.evaluateCholesterol(metabolic.totalCholesterolMgDl)
    val gluStatus = ClinicalEvaluator.evaluateBloodSugar(metabolic.bloodSugarMgDl)
    val bpStatus = ClinicalEvaluator.evaluateBloodPressure(vitals.systolicMmHg, vitals.diastolicMmHg)

    val avgMetabolicScore = listOf(
        ClinicalEvaluator.uricAcidScore(metabolic.uricAcidMgDl),
        ClinicalEvaluator.cholesterolScore(metabolic.totalCholesterolMgDl),
        ClinicalEvaluator.bloodSugarScore(metabolic.bloodSugarMgDl),
    ).average().toInt()

    val recommendations = ClinicalEvaluator.buildRecommendations(vitals, metabolic)
    val receiptSummary = remember(uiState.snapshot) { ThermalReceiptBuilder.build(uiState.snapshot) }
    var showPrintDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Compact Widescreen Header Bar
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
                        text = stringResource(R.string.hasil_title),
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = ClinicalSurfaceElevated,
                        border = BorderStroke(1.dp, SurgicalCyan.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "${uiState.snapshot.patient.displayName} • ${uiState.snapshot.patient.age}th • ${uiState.snapshot.patient.gender}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurgicalCyan,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = "Layer 3 • Asam Urat • Kolesterol & Fraksi Lipid • Gula Darah • Ringkasan 12 Organ",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Button(
                onClick = { showPrintDialog = true },
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurgicalCyan,
                    contentColor = ClinicalBackground,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("hasil_print_58mm_button"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Print,
                    contentDescription = "Print struk 58mm",
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Print 58mm",
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                )
            }
        }

        // 2-Column Horizontal Split Dashboard
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // LEFT COLUMN: Score Gauge Hero + Hemodynamic Link + Recommendations
            Column(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                ClinicalPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MetabolicViolet.copy(alpha = 0.45f),
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_medical_banner),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            alpha = 0.40f,
                            modifier = Modifier.matchParentSize(),
                        )
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            ClinicalBackground.copy(alpha = 0.90f),
                                            ClinicalBackground.copy(alpha = 0.65f),
                                        ),
                                    ),
                                ),
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            RadialScoreGauge(
                                score = avgMetabolicScore,
                                status = ClinicalEvaluator.evaluateScore(avgMetabolicScore),
                                subtitle = "METABOLIK",
                                size = 104.dp,
                                strokeWidth = 9.dp,
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Ringkasan Kimia Darah",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                )
                                Text(
                                    text = "Korelasi aktif dengan gelombang TD ${vitals.systolicMmHg}/${vitals.diastolicMmHg} mmHg (MAP ${vitals.mapMmHg}).",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                )
                            }
                        }
                    }
                }

                // Hemodynamic Correlation Card
                ClinicalPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = ArterialAmber.copy(alpha = 0.35f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SectionEyebrow(label = "Korelasi Tekanan Darah", accent = ArterialAmber)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${vitals.systolicMmHg}/${vitals.diastolicMmHg} mmHg",
                                style = TelemetryValueSmall.copy(color = bpStatus.color),
                            )
                            StatusPill(status = bpStatus)
                        }
                        Text(
                            text = "LDL dan gula darah tinggi memengaruhi elastisitas arteri dan pola gelombang ABP.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                // 12-Organ Summary Snapshot
                val goodOrgans = uiState.snapshot.organs.count { it.status == ClinicalStatus.OPTIMAL || it.status == ClinicalStatus.NORMAL }
                val borderOrgans = uiState.snapshot.organs.count { it.status == ClinicalStatus.BORDERLINE }
                val attnOrgans = uiState.snapshot.organs.count { it.status == ClinicalStatus.ATTENTION }
                ClinicalPanelCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = SurgicalCyan.copy(alpha = 0.35f),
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
                            SectionEyebrow(label = "Ringkasan 12 Organ", accent = SurgicalCyan)
                            Text(
                                text = "Skor ${uiState.snapshot.holisticScore}/100",
                                style = MaterialTheme.typography.labelSmall,
                                color = VitalEmerald,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = ClinicalBackground,
                                border = BorderStroke(1.dp, VitalEmerald.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("$goodOrgans", style = TelemetryValueSmall.copy(color = VitalEmerald))
                                    Text("Optimal/Normal", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = ClinicalBackground,
                                border = BorderStroke(1.dp, ArterialAmber.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("$borderOrgans", style = TelemetryValueSmall.copy(color = ArterialAmber))
                                    Text("Sedang", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp),
                                color = ClinicalBackground,
                                border = BorderStroke(1.dp, com.example.ui.theme.PulseRose.copy(alpha = 0.35f)),
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text("$attnOrgans", style = TelemetryValueSmall.copy(color = com.example.ui.theme.PulseRose))
                                    Text("Perhatian", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                            }
                        }
                    }
                }

                // Personalized Recommendations
                ClinicalPanelCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        SectionEyebrow(label = "Rekomendasi Holistik", accent = VitalEmerald)
                        recommendations.forEach { (title, desc) ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.HealthAndSafety,
                                    contentDescription = null,
                                    tint = VitalEmerald,
                                    modifier = Modifier.size(18.dp).padding(top = 2.dp),
                                )
                                Column {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // RIGHT COLUMN: Asam Urat + Gula Darah side-by-side + Full Kolesterol Lipid Panel
            Column(
                modifier = Modifier
                    .weight(1.30f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    MetabolicCompactCard(
                        title = stringResource(R.string.metric_uric_acid),
                        subtitle = "Purin & ginjal",
                        valueText = String.format(Locale.US, "%.1f", metabolic.uricAcidMgDl),
                        unit = "mg/dL",
                        status = uaStatus,
                        icon = Icons.Default.Science,
                        accent = if (uaStatus == ClinicalStatus.OPTIMAL || uaStatus == ClinicalStatus.NORMAL) SurgicalCyan else uaStatus.color,
                        value = metabolic.uricAcidMgDl,
                        minVal = 2.0f,
                        normalHigh = 7.0f,
                        borderlineHigh = 8.0f,
                        maxVal = 11.0f,
                        insightText = when {
                            metabolic.uricAcidMgDl <= 6.0f -> "Risiko kristal urat rendah."
                            metabolic.uricAcidMgDl <= 7.0f -> "Batas atas normal pria."
                            else -> "Kurangi makanan tinggi purin."
                        },
                        testTag = "card_uric_acid",
                        modifier = Modifier.weight(1f),
                    )

                    MetabolicCompactCard(
                        title = stringResource(R.string.metric_blood_sugar),
                        subtitle = "HbA1c est. ${String.format(Locale.US, "%.1f", metabolic.estimatedHbA1c)}%",
                        valueText = "${metabolic.bloodSugarMgDl}",
                        unit = "mg/dL",
                        status = gluStatus,
                        icon = Icons.Default.Bloodtype,
                        accent = if (gluStatus == ClinicalStatus.OPTIMAL || gluStatus == ClinicalStatus.NORMAL) VitalEmerald else gluStatus.color,
                        value = metabolic.bloodSugarMgDl.toFloat(),
                        minVal = 60f,
                        normalHigh = 100f,
                        borderlineHigh = 126f,
                        maxVal = 200f,
                        insightText = when {
                            metabolic.bloodSugarMgDl < 100 -> "Regulasi insulin optimal."
                            metabolic.bloodSugarMgDl <= 125 -> "Pantau karbohidrat sederhana."
                            else -> "Disarankan cek HbA1c lab."
                        },
                        testTag = "card_blood_sugar",
                        modifier = Modifier.weight(1f),
                    )
                }

                // Cholesterol & Lipid Fractions Card
                ClinicalPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_cholesterol"),
                    borderColor = cholStatus.color.copy(alpha = 0.42f),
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
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(cholStatus.containerColor),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = "Kolesterol",
                                        tint = cholStatus.color,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column {
                                    Text(
                                        text = stringResource(R.string.metric_cholesterol),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                    )
                                    Text(
                                        text = "LDL, HDL & Trigliserida",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${metabolic.totalCholesterolMgDl}",
                                        style = TelemetryValueMedium.copy(color = cholStatus.color),
                                    )
                                    Text(
                                        text = "mg/dL",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary,
                                        modifier = Modifier.padding(bottom = 2.dp),
                                    )
                                }
                                StatusPill(status = cholStatus)
                            }
                        }

                        ReferenceRangeBar(
                            value = metabolic.totalCholesterolMgDl.toFloat(),
                            minValue = 120f,
                            normalHigh = 200f,
                            borderlineHigh = 240f,
                            maxValue = 300f,
                            accentColor = cholStatus.color,
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = ClinicalSurfaceElevated,
                            border = BorderStroke(1.dp, ClinicalBorder),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                LipidFractionCol(
                                    label = stringResource(R.string.metric_ldl),
                                    value = metabolic.ldlMgDl,
                                    target = "< 100",
                                    max = 200f,
                                    status = ClinicalEvaluator.evaluateLdl(metabolic.ldlMgDl),
                                    modifier = Modifier.weight(1f),
                                )
                                LipidFractionCol(
                                    label = stringResource(R.string.metric_hdl),
                                    value = metabolic.hdlMgDl,
                                    target = "≥ 60",
                                    max = 100f,
                                    status = ClinicalEvaluator.evaluateHdl(metabolic.hdlMgDl),
                                    modifier = Modifier.weight(1f),
                                )
                                LipidFractionCol(
                                    label = stringResource(R.string.metric_triglycerides),
                                    value = metabolic.triglyceridesMgDl,
                                    target = "< 150",
                                    max = 280f,
                                    status = ClinicalEvaluator.evaluateTriglycerides(metabolic.triglyceridesMgDl),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // 3-Group Organ Summary Card (mirrors 58mm receipt)
                ClinicalPanelCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hasil_organ_groups_card"),
                    borderColor = SurgicalCyan.copy(alpha = 0.35f),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        SectionEyebrow(label = "Ringkasan Sistem Organ", accent = SurgicalCyan)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(
                                receiptSummary.digestion,
                                receiptSummary.jointBone,
                                receiptSummary.circulation,
                            ).forEach { group ->
                                val st = ClinicalEvaluator.evaluateScore(group.score)
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp),
                                    color = ClinicalBackground,
                                    border = BorderStroke(1.dp, st.color.copy(alpha = 0.4f)),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Text(
                                            text = group.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TextSecondary,
                                            maxLines = 1,
                                        )
                                        Text(
                                            text = "${group.score}%",
                                            style = TelemetryValueSmall.copy(color = st.color),
                                        )
                                        Text(
                                            text = group.statusLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = st.color,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Operator Pemeriksa Row
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ClinicalSurfaceElevated,
                    border = BorderStroke(1.dp, ClinicalBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hasil_operator_row"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Operator pemeriksa : ${ThermalReceiptBuilder.OPERATOR_NAME}",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Tensi ${vitals.systolicMmHg}/${vitals.diastolicMmHg} • HR ${vitals.heartRateBpm}",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurgicalCyan,
                        )
                    }
                }
            }
        }
    }

    if (showPrintDialog) {
        ThermalPrintDialog(
            snapshot = uiState.snapshot,
            onDismiss = { showPrintDialog = false },
        )
    }
}

@Composable
private fun MetabolicCompactCard(
    title: String,
    subtitle: String,
    valueText: String,
    unit: String,
    status: ClinicalStatus,
    icon: ImageVector,
    accent: Color,
    value: Float,
    minVal: Float,
    normalHigh: Float,
    borderlineHigh: Float,
    maxVal: Float,
    insightText: String,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    ClinicalPanelCard(
        modifier = modifier.testTag(testTag),
        borderColor = status.color.copy(alpha = 0.42f),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(imageVector = icon, contentDescription = title, tint = accent, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(text = title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
                StatusPill(status = status)
            }

            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = valueText, style = TelemetryValueMedium.copy(color = accent))
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    modifier = Modifier.padding(bottom = 2.dp),
                )
            }

            ReferenceRangeBar(
                value = value,
                minValue = minVal,
                normalHigh = normalHigh,
                borderlineHigh = borderlineHigh,
                maxValue = maxVal,
                accentColor = accent,
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(ClinicalSurfaceElevated)
                    .padding(8.dp),
            ) {
                Icon(Icons.Default.CheckCircle, null, tint = accent, modifier = Modifier.size(14.dp))
                Text(text = insightText, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
        }
    }
}

@Composable
private fun LipidFractionCol(
    label: String,
    value: Int,
    target: String,
    max: Float,
    status: ClinicalStatus,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
        )
        Text(
            text = "$value mg/dL",
            style = MaterialTheme.typography.labelLarge,
            color = status.color,
            fontWeight = FontWeight.Bold,
        )
        LinearProgressIndicator(
            progress = { (value / max).coerceIn(0.05f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            color = status.color,
            trackColor = ClinicalBackground,
            strokeCap = StrokeCap.Round,
        )
        Text(
            text = "Target $target",
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
        )
    }
}
