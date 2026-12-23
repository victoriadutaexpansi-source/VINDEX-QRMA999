package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ClinicalEvaluator
import com.example.data.DataSource
import com.example.data.local.ScanSessionEntity
import com.example.ui.components.ClinicalPanelCard
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.ArterialAmber
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalGridLine
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.PulseRose
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.SurgicalCyanContainer
import com.example.ui.theme.TelemetryValueMedium
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    sessions: List<ScanSessionEntity>,
    onSaveCurrentSession: () -> Unit,
    onLoadSession: (ScanSessionEntity) -> Unit,
    onDeleteSession: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.history_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                )
                Text(
                    text = "${sessions.size} catatan tersimpan lokal di perangkat",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Button(
                onClick = onSaveCurrentSession,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SurgicalCyan,
                    contentColor = ClinicalBackground,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("save_current_session_button"),
            ) {
                Icon(imageVector = Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = stringResource(R.string.action_save_session), style = MaterialTheme.typography.labelLarge)
            }
        }

        // 2-Column Horizontal Split: Trend Chart (Left) | Saved Sessions List (Right)
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            ClinicalPanelCard(
                modifier = Modifier
                    .weight(0.95f)
                    .fillMaxHeight(),
                borderColor = SurgicalCyan.copy(alpha = 0.35f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    SectionEyebrow(label = "Tren Skor Kesehatan Holistik", accent = SurgicalCyan)
                    if (sessions.size >= 2) {
                        HolisticTrendChart(
                            scores = sessions.take(12).reversed().map { it.holisticScore },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ClinicalBackground),
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ClinicalBackground),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(20.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(SurgicalCyanContainer),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(Icons.Default.History, null, tint = SurgicalCyan, modifier = Modifier.size(28.dp))
                                }
                                Text(
                                    text = "Simpan minimal 2 sesi untuk menampilkan grafik tren skor.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1.25f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 8.dp),
            ) {
                if (sessions.isEmpty()) {
                    item {
                        ClinicalPanelCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 40.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.history_empty_title),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    textAlign = TextAlign.Center,
                                )
                                Text(
                                    text = stringResource(R.string.history_empty_desc),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(items = sessions, key = { it.id }) { session ->
                        SessionHistoryCard(
                            session = session,
                            dateLabel = dateFormatter.format(Date(session.timestampMillis)),
                            onLoad = { onLoadSession(session) },
                            onDelete = { onDeleteSession(session.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HolisticTrendChart(
    scores: List<Int>,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.padding(14.dp)) {
        val w = size.width
        val h = size.height
        if (scores.size < 2 || w <= 0f || h <= 0f) return@Canvas

        for (i in 0..3) {
            val y = h * (i / 3f)
            drawLine(ClinicalGridLine, Offset(0f, y), Offset(w, y), strokeWidth = 1f)
        }

        val minScore = (scores.minOrNull() ?: 50).coerceAtMost(60).toFloat()
        val maxScore = (scores.maxOrNull() ?: 100).coerceAtLeast(95).toFloat()
        val span = (maxScore - minScore).coerceAtLeast(10f)

        val linePath = Path()
        val fillPath = Path()
        val points = scores.mapIndexed { index, score ->
            val x = w * (index.toFloat() / (scores.size - 1))
            val y = h - ((score - minScore) / span) * (h * 0.84f) - h * 0.08f
            Offset(x, y)
        }

        points.forEachIndexed { idx, pt ->
            if (idx == 0) {
                linePath.moveTo(pt.x, pt.y)
                fillPath.moveTo(pt.x, h)
                fillPath.lineTo(pt.x, pt.y)
            } else {
                linePath.lineTo(pt.x, pt.y)
                fillPath.lineTo(pt.x, pt.y)
            }
        }
        fillPath.lineTo(points.last().x, h)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(SurgicalCyan.copy(alpha = 0.30f), Color.Transparent),
            ),
        )
        drawPath(
            path = linePath,
            color = SurgicalCyan,
            style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
        points.forEach { pt ->
            drawCircle(color = ClinicalBackground, radius = 5.dp.toPx(), center = pt)
            drawCircle(color = VitalEmerald, radius = 3.5.dp.toPx(), center = pt)
        }
    }
}

@Composable
private fun SessionHistoryCard(
    session: ScanSessionEntity,
    dateLabel: String,
    onLoad: () -> Unit,
    onDelete: () -> Unit,
) {
    val status = ClinicalEvaluator.evaluateScore(session.holisticScore)
    val isManual = session.sourceName == DataSource.MANUAL_LAB.name

    ClinicalPanelCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLoad)
            .testTag("history_item_${session.id}"),
        borderColor = ClinicalBorder,
        backgroundColor = ClinicalSurfaceElevated,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurgicalCyanContainer,
                        border = BorderStroke(1.dp, SurgicalCyan.copy(alpha = 0.45f)),
                    ) {
                        Text(
                            text = "QRMA 999",
                            style = MaterialTheme.typography.labelSmall,
                            color = SurgicalCyan,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                    Text(
                        text = dateLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${session.holisticScore}",
                        style = TelemetryValueMedium.copy(color = status.color),
                    )
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("delete_history_${session.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Hapus catatan sesi",
                            tint = PulseRose.copy(alpha = 0.85f),
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = session.patientName,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "${session.patientAge} thn • ${session.patientGender}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                MiniMetric("HR", "${session.heartRateBpm}", VitalEmerald)
                MiniMetric("SpO2", "${session.spo2Percent}%", SurgicalCyan)
                MiniMetric("TD", "${session.systolicMmHg}/${session.diastolicMmHg}", ArterialAmber)
                MiniMetric("Urat", String.format(Locale.US, "%.1f", session.uricAcidMgDl), TextPrimary)
                MiniMetric("Kol.", "${session.totalCholesterolMgDl}", TextPrimary)
                MiniMetric("Gula", "${session.bloodSugarMgDl}", TextPrimary)
            }
        }
    }
}

@Composable
private fun MiniMetric(label: String, value: String, color: Color) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge,
            color = color,
            fontWeight = FontWeight.SemiBold,
        )
    }
}
