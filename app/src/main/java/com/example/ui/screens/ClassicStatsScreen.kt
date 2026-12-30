package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ServiceRuntimeState
import kotlinx.coroutines.delay
import java.util.Calendar
import java.util.Locale

private val StatsOrange = Color(0xFFFF6A3D)
private val StatsIndigo = Color(0xFF414FA5)
private val StatsInk = Color(0xFF1F2430)
private val StatsMuted = Color(0xFF7B8190)
private val StatsBandBg = Color(0xFFF3F4F6)
private val StatsMetricBg = Color(0xFFF4F5F7)
private val StatsGreen = Color(0xFF16A34A)
private val StatsGreenSoft = Color(0xFFE8F8EE)

@Composable
fun ClassicStatsScreen(
    selectedServer: ClassicServerItem,
    runtime: ServiceRuntimeState,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(runtime.isRunning, runtime.connectedSinceMillis) {
        while (runtime.isRunning) {
            nowMillis = System.currentTimeMillis()
            delay(1000L)
        }
    }

    val elapsedMillis = if (runtime.isRunning && runtime.connectedSinceMillis > 0L) {
        (nowMillis - runtime.connectedSinceMillis).coerceAtLeast(0L)
    } else 0L

    val todayIndex = remember {
        // Calendar.SUNDAY == 1 -> index 0
        (Calendar.getInstance().get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    }
    val dayLabels = remember { listOf("Dom.", "Seg.", "Ter.", "Qua.", "Qui.", "Sex.", "Sáb.") }

    val serverDisplay = remember(selectedServer) {
        when {
            selectedServer.isAuto -> "Automático"
            selectedServer.city.isNotEmpty() -> selectedServer.city.substringAfter("• ").trim()
            else -> selectedServer.country
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Orange Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(StatsOrange)
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 4.dp)
        ) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.testTag("classic_stats_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.cd_back),
                    tint = Color.White
                )
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "Estatístico",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // Honest local demo banner replacing the scribbled-out privacy paragraph
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(StatsBandBg)
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(
                    text = stringResource(R.string.classic_stats_demo_banner),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = StatsMuted
                )
            }

            // Real-time connection details
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Text(
                    text = "Detalhes da ligação em tempo real",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = StatsInk
                )
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    SpeedMetricCard(
                        label = "Transferir",
                        value = formatBytesPerSec(runtime.stats.downBytesPerSec),
                        modifier = Modifier.weight(1f)
                    )
                    SpeedMetricCard(
                        label = "Carregar",
                        value = formatBytesPerSec(runtime.stats.upBytesPerSec),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                StatsDetailRow(
                    label = "Servidor",
                    valueContent = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularFlagBadge(flagCode = selectedServer.flagCode, sizeDp = 22)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = serverDisplay,
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                                color = StatsInk
                            )
                        }
                    }
                )
                StatsDetailRow(
                    label = "IP local da VPN",
                    valueContent = {
                        Text(
                            text = if (runtime.isRunning) "10.215.173.1" else "Desconectado",
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = StatsInk
                        )
                    }
                )
                StatsDetailRow(
                    label = "Duração",
                    valueContent = {
                        Text(
                            text = formatDurationHms(elapsedMillis),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = StatsInk
                        )
                    }
                )
                StatsDetailRow(
                    label = "Dados transferidos",
                    valueContent = {
                        Text(
                            text = formatBytesCompact(runtime.sessionBytesTransferred),
                            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            color = StatsInk
                        )
                    }
                )
            }

            HorizontalDivider(color = StatsBandBg, thickness = 10.dp)

            // Weekly chart section ("Dados protegidos")
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Dados protegidos",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = StatsInk
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ProtectedBadge(isActive = runtime.isRunning)
                }

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "${formatBytesCompact(runtime.sessionBytesTransferred)} na sessão local atual (demonstração). O Turbo VPN mantém o túnel no aparelho.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 19.sp
                    ),
                    color = StatsMuted
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Clean weekly bar chart highlighting today's bar
                val sessionKb = (runtime.sessionBytesTransferred / 1024f).coerceAtLeast(if (runtime.isRunning) 80f else 18f)
                val barHeightFraction = ((sessionKb / 512f).coerceIn(0.22f, 0.92f))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                    ) {
                        val cols = 7
                        val cellW = size.width / cols
                        // Horizontal gridlines
                        for (i in 0..3) {
                            val y = size.height * (i / 3f)
                            drawLine(
                                color = Color(0xFFECEEF2),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1.dp.toPx()
                            )
                        }
                        // Vertical gridlines + bar for today
                        for (i in 0 until cols) {
                            val x = cellW * i
                            drawLine(
                                color = Color(0xFFECEEF2),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1.dp.toPx()
                            )
                            if (i == todayIndex) {
                                val barW = 16.dp.toPx()
                                val barH = size.height * barHeightFraction
                                drawRoundRect(
                                    color = StatsIndigo,
                                    topLeft = Offset(x + (cellW - barW) / 2f, size.height - barH),
                                    size = Size(barW, barH),
                                    cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                )
                            }
                        }
                        drawLine(
                            color = Color(0xFFECEEF2),
                            start = Offset(size.width, 0f),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        dayLabels.forEachIndexed { idx, label ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = if (idx == todayIndex) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = 11.sp
                                    ),
                                    color = if (idx == todayIndex) StatsInk else StatsMuted
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = StatsBandBg, thickness = 10.dp)

            // Protection time section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Tempo de proteção",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        ),
                        color = StatsInk
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    ProtectedBadge(isActive = runtime.isRunning)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (runtime.isRunning) {
                        "Sessão local ativa há ${formatDurationHms(elapsedMillis)}."
                    } else {
                        "Nenhuma sessão ativa no momento."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = StatsMuted
                )
            }
        }
    }
}

@Composable
private fun SpeedMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = StatsMetricBg,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = StatsMuted
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp
                ),
                color = StatsInk
            )
        }
    }
}

@Composable
private fun StatsDetailRow(
    label: String,
    valueContent: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
            color = StatsMuted,
            modifier = Modifier.weight(1f)
        )
        valueContent()
    }
}

@Composable
private fun ProtectedBadge(isActive: Boolean) {
    Surface(
        color = if (isActive) StatsGreenSoft else StatsBandBg,
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.VerifiedUser,
                contentDescription = null,
                tint = if (isActive) StatsGreen else StatsMuted,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = if (isActive) "Protegido" else "Em espera",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = if (isActive) StatsGreen else StatsMuted
            )
        }
    }
}

fun formatDurationHms(elapsedMillis: Long): String {
    val totalSec = (elapsedMillis / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
}

private fun formatBytesPerSec(bps: Long): String = when {
    bps >= 1_000_000L -> String.format(Locale.US, "%.1f MB/s", bps / 1_000_000f)
    bps >= 1_000L -> String.format(Locale.US, "%.1f KB/s", bps / 1_000f)
    else -> "$bps B/s"
}

private fun formatBytesCompact(bytes: Long): String = when {
    bytes >= 1_048_576L -> String.format(Locale.US, "%.1f MB", bytes / 1_048_576f)
    bytes >= 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024f)
    else -> "$bytes B"
}
