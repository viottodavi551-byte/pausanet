package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.util.Locale

data class ClassicSessionReport(
    val server: ClassicServerItem,
    val durationMillis: Long,
    val bytesTransferred: Long
)

private val ReportPeachTop = Color(0xFFFFD5BE)
private val ReportPeachMid = Color(0xFFFFEFE6)
private val ReportCardHeader = Color(0xFFFFF5EE)
private val ReportInk = Color(0xFF1F2430)
private val ReportMuted = Color(0xFF8B909D)

@Composable
fun ClassicConnectionReportScreen(
    report: ClassicSessionReport,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    val serverTitle = when {
        report.server.isAuto -> "Servidor mais rápido"
        report.server.city.isNotEmpty() -> report.server.city.substringAfter("• ").trim()
        else -> report.server.country
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ReportPeachTop, ReportPeachMid, Color.White, Color.White)
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top header bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("classic_report_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = ReportInk
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Relatório de Conexão",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp
                ),
                color = ReportInk
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // White rounded report card matching the screenshot
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(16.dp),
            shadowElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Soft peach card header with flag + server name + subtle globe watermark
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .background(ReportCardHeader)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val cx = size.width - 36.dp.toPx()
                        val cy = size.height * 0.62f
                        val r = 34.dp.toPx()
                        val wmColor = Color(0xFFFFD3B8).copy(alpha = 0.65f)
                        drawCircle(wmColor, radius = r, center = Offset(cx, cy), style = Stroke(2.2.dp.toPx()))
                        drawLine(wmColor, Offset(cx - r, cy), Offset(cx + r, cy), strokeWidth = 1.8.dp.toPx())
                        drawLine(wmColor, Offset(cx, cy - r), Offset(cx, cy + r), strokeWidth = 1.8.dp.toPx())
                        drawCircle(wmColor, radius = r * 0.55f, center = Offset(cx, cy), style = Stroke(1.6.dp.toPx()))
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 18.dp)
                    ) {
                        CircularFlagBadge(flagCode = report.server.flagCode, sizeDp = 28)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = serverTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 17.sp
                            ),
                            color = ReportInk
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 20.dp)
                ) {
                    ReportDetailRow(
                        icon = Icons.Filled.LocationOn,
                        label = "IP local da VPN",
                        value = "10.215.173.1"
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ReportDetailRow(
                        icon = Icons.Filled.Schedule,
                        label = "Duração",
                        value = formatDurationHms(report.durationMillis)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    ReportDetailRow(
                        icon = Icons.Filled.ShowChart,
                        label = "Dados transferidos",
                        value = formatReportBytes(report.bytesTransferred)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Text(
            text = "Resumo da sessão local (demonstração).",
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = ReportMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun ReportDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = Color(0xFF9EA4B0),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            color = ReportMuted,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            ),
            color = ReportInk
        )
    }
}

private fun formatReportBytes(bytes: Long): String = when {
    bytes >= 1_048_576L -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576f)
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024f)
    else -> "$bytes B"
}
