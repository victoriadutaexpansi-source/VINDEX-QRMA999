package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.TipsAndUpdates
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OrganScanResult
import com.example.ui.theme.ClinicalBackground
import com.example.ui.theme.ClinicalBorder
import com.example.ui.theme.ClinicalSurfaceElevated
import com.example.ui.theme.ClinicalViewportBg
import com.example.ui.theme.SurgicalCyan
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VitalEmerald
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OrganDetailSheet(
    result: OrganScanResult,
    onRescanOrgan: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val pulseTransition = rememberInfiniteTransition(label = "organDetailPulse")
    val organScale by pulseTransition.animateFloat(
        initialValue = 0.96f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "organScale",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ClinicalSurfaceElevated,
        contentColor = TextPrimary,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Hero animated organ anatomy visual + title + radial score gauge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    modifier = Modifier.size(92.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = ClinicalViewportBg,
                    border = BorderStroke(1.5.dp, result.status.color.copy(alpha = 0.65f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        result.status.color.copy(alpha = 0.16f),
                                        ClinicalViewportBg,
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Image(
                            painter = painterResource(id = result.organ.imageRes),
                            contentDescription = "Gambar anatomi ${result.organ.displayName}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .scale(organScale)
                                .clip(RoundedCornerShape(12.dp)),
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = String.format(Locale.US, "ORGAN #%02d • %.1f MHz", result.organ.ordinal + 1, result.organ.frequencyMhz),
                        style = MaterialTheme.typography.labelSmall,
                        color = SurgicalCyan,
                    )
                    Text(
                        text = result.organ.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary,
                    )
                    Text(
                        text = result.organ.systemName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                }
                RadialScoreGauge(
                    score = result.score,
                    status = result.status,
                    subtitle = result.status.label.uppercase(),
                    size = 86.dp,
                    strokeWidth = 7.dp,
                )
            }

            // Biomarker & Signal metadata
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ClinicalBackground,
                border = BorderStroke(1.dp, ClinicalBorder),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = SurgicalCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Column {
                            Text(
                                text = "Korelasi Biomarker",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                            )
                            Text(
                                text = result.organ.linkedBiomarker,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Kualitas Sinyal",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                        Text(
                            text = "${result.signalQuality}%",
                            style = MaterialTheme.typography.labelLarge,
                            color = VitalEmerald,
                        )
                    }
                }
            }

            Text(
                text = result.organ.description,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(VitalEmerald.copy(alpha = 0.10f), RoundedCornerShape(12.dp))
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.TipsAndUpdates,
                    contentDescription = null,
                    tint = VitalEmerald,
                    modifier = Modifier.size(20.dp),
                )
                Column {
                    Text(
                        text = "Saran Perawatan Holistik",
                        style = MaterialTheme.typography.titleSmall,
                        color = VitalEmerald,
                    )
                    Text(
                        text = result.organ.baseTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextPrimary,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("organ_detail_close_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ClinicalBorder),
                ) {
                    Text(text = stringResource(R.string.action_close), color = TextPrimary)
                }
                Button(
                    onClick = onRescanOrgan,
                    modifier = Modifier
                        .weight(1.4f)
                        .height(48.dp)
                        .testTag("organ_rescan_single_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SurgicalCyan,
                        contentColor = ClinicalBackground,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Default.Radar,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(text = "Pindai Ulang", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
