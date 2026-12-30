package com.example.ui.screens

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Icon
import com.example.ui.components.ClassicCrownIcon
import com.example.ui.components.ClassicDiscountTagIcon
import com.example.ui.components.ClassicRabbitIcon
import com.example.ui.components.ClassicRabbitPose
import com.example.ui.components.drawClassicConcentricShield
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ServiceRuntimeState
import kotlinx.coroutines.delay

private val ConnOrange = Color(0xFFFF6A3D)
private val ConnIndigo = Color(0xFF414FA5)
private val ConnIndigoDeep = Color(0xFF33408C)
private val ConnLavenderBg = Color(0xFFE6EAFF)
private val ConnInk = Color(0xFF1F2430)
private val ConnMuted = Color(0xFF7B8190)
private val ConnCardBorder = Color(0xFFECEEF3)
private val ConnGreen = Color(0xFF16A34A)
private val ConnOfferBg = Color(0xFFFFF8EC)

@Composable
fun ClassicConnectingView(
    selectedServer: ClassicServerItem,
    progress: Float,
    modifier: Modifier = Modifier
) {
    val label = if (selectedServer.isAuto) {
        "Turbo VPN está encontrando o servidor mais rápido..."
    } else {
        "Turbo VPN está conectando a ${formatClassicServerChipLabel(selectedServer)}..."
    }

    val infinite = rememberInfiniteTransition(label = "connecting_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(520),
            repeatMode = RepeatMode.Reverse
        ),
        label = "connecting_scale"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        val crestRatio = 0.60f
        val crestY = maxHeight * crestRatio
        val edgeDrop = 34.dp
        val rabbitSize = 112.dp

        // White top + curved indigo bottom panel
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = Color.White)
            val apexY = size.height * crestRatio
            val dropPx = edgeDrop.toPx()
            val curvePath = Path().apply {
                moveTo(0f, apexY + dropPx)
                quadraticTo(
                    size.width / 2f,
                    apexY - dropPx,
                    size.width,
                    apexY + dropPx
                )
                lineTo(size.width, size.height)
                lineTo(0f, size.height)
                close()
            }
            drawPath(
                path = curvePath,
                brush = Brush.verticalGradient(
                    colors = listOf(ConnIndigo, ConnIndigoDeep),
                    startY = apexY - dropPx,
                    endY = size.height
                )
            )
        }

        // Top soft lavender status pill
        Surface(
            color = ConnLavenderBg,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 34.dp, start = 28.dp, end = 28.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                ),
                color = ConnIndigo,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp)
            )
        }

        // Animated running rabbit right above the dome crest
        Box(
            contentAlignment = Alignment.BottomCenter,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .height(crestY + rabbitSize * 0.16f)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(rabbitSize)
                    .scale(pulse)
            ) {
                ClassicRabbitIcon(
                    color = ConnOrange,
                    pose = ClassicRabbitPose.RUNNING,
                    size = rabbitSize
                )
            }
        }

        // Horizontal orange progress bar inside the indigo panel below the crest
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = crestY + 56.dp, start = 36.dp, end = 36.dp)
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color.White.copy(alpha = 0.90f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(progress.coerceIn(0.06f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(ConnOrange)
            )
        }
    }
}

@Composable
fun ClassicConnectedDashboard(
    selectedServer: ClassicServerItem,
    runtime: ServiceRuntimeState,
    onOpenDrawer: () -> Unit,
    onOpenGold: () -> Unit,
    onOpenOffer: () -> Unit,
    onOpenServerList: () -> Unit,
    onDisconnect: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenSplitTunnel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var offerRemainingSec by remember { mutableLongStateOf(23 * 3600L + 59 * 60L + 19L) }
    var selectedStars by remember { mutableIntStateOf(5) }

    LaunchedEffect(runtime.isRunning, runtime.connectedSinceMillis) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            if (offerRemainingSec > 0L) offerRemainingSec--
            delay(1000L)
        }
    }

    val elapsedMillis = if (runtime.isRunning && runtime.connectedSinceMillis > 0L) {
        (nowMillis - runtime.connectedSinceMillis).coerceAtLeast(0L)
    } else 0L

    val countryLine = if (selectedServer.isAuto) "Automático" else selectedServer.country
    val cityLine = when {
        selectedServer.isAuto -> "Servidor mais rápido"
        selectedServer.city.isNotEmpty() -> selectedServer.city.substringAfter("• ").trim()
        else -> selectedServer.country
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF7F8FB))
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Upper Indigo Hero + overlapping white server card
        Box(modifier = Modifier.fillMaxWidth()) {
            // Indigo curved backdrop with subtle shield silhouette
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(364.dp)
            ) {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(ConnIndigo, ConnIndigoDeep)
                    ),
                    size = Size(w, h - 24.dp.toPx())
                )
                // Concentric layered shield behind resting rabbit, timer, and "Desligar" button
                drawClassicConcentricShield(
                    center = Offset(w / 2f, h * 0.49f),
                    outerWidth = w * 0.94f,
                    outerHeight = 356.dp.toPx()
                )

                // White convex curve bottom
                val bottomCurve = Path().apply {
                    moveTo(0f, h - 38.dp.toPx())
                    quadraticTo(w / 2f, h - 12.dp.toPx(), w, h - 38.dp.toPx())
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(bottomCurve, color = Color(0xFFF7F8FB))
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Indigo top bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 6.dp, vertical = 8.dp)
                ) {
                    IconButton(
                        onClick = onOpenDrawer,
                        modifier = Modifier.testTag("classic_connected_menu_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = stringResource(R.string.cd_open_drawer),
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onOpenGold,
                        modifier = Modifier.testTag("classic_connected_crown_button")
                    ) {
                        ClassicCrownIcon(
                            color = Color.White,
                            filled = false,
                            size = 26.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Resting reclining rabbit icon inside shield
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(width = 148.dp, height = 96.dp)
                ) {
                    ClassicRabbitIcon(
                        color = Color(0xFFFF7A45),
                        pose = ClassicRabbitPose.RESTING,
                        cutoutColor = Color(0xFF3A4696),
                        size = 148.dp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Live timer row
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.90f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatDurationHms(elapsedMillis),
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = Color.White,
                        modifier = Modifier.testTag("classic_connected_timer")
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // "Desligar" pill button
                Surface(
                    color = Color.White.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(999.dp))
                        .clip(RoundedCornerShape(999.dp))
                        .clickable(onClick = onDisconnect)
                        .testTag("classic_disconnect_button")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 46.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "Desligar",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Overlapping white rounded server card with circular flag
                Surface(
                    color = Color.White,
                    shape = RoundedCornerShape(14.dp),
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(onClick = onOpenServerList)
                        .testTag("classic_connected_server_card")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        CircularFlagBadge(flagCode = selectedServer.flagCode, sizeDp = 34)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = countryLine,
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                                color = ConnMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = cityLine,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 16.sp
                                ),
                                color = ConnInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = "Trocar servidor",
                            tint = ConnMuted
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 5-star rating card
        Surface(
            color = Color.White,
            shape = RoundedCornerShape(14.dp),
            shadowElevation = 1.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp)
            ) {
                Text(
                    text = "Se você gostou, por favor, nos avalie com 5 estrelas.",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.sp,
                        lineHeight = 21.sp
                    ),
                    color = ConnInk,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    for (star in 1..5) {
                        val filled = star <= selectedStars
                        IconButton(
                            onClick = { selectedStars = star },
                            modifier = Modifier.testTag("classic_rate_star_$star")
                        ) {
                            Icon(
                                imageVector = if (filled) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "$star estrelas",
                                tint = if (filled) ConnOrange else Color(0xFFB5BAC5),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(22.dp))

        // "Ferramentas Rápidas" header
        Text(
            text = "Ferramentas Rápidas",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp
            ),
            color = ConnInk,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Countdown banner ("Apenas 24 horas" demo -> opens Gold Plan)
        Surface(
            color = ConnOfferBg,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .border(1.dp, Color(0xFFFFE5B8), RoundedCornerShape(14.dp))
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onOpenOffer)
                .testTag("classic_offer_banner")
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                ClassicDiscountTagIcon()
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Apenas 24 horas • demo",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        ),
                        color = ConnInk
                    )
                    Text(
                        text = "Termina em ${formatDurationHms(offerRemainingSec * 1000L)}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        ),
                        color = Color(0xFFE07A22)
                    )
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                    contentDescription = "Ver Gold Plan",
                    tint = ConnMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Side-by-side quick tools: Estatístico | Tunelamento Dividido
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            QuickToolCard(
                title = "Estatístico",
                subtitle = "Veja como a VPN o protege\n>",
                icon = Icons.Filled.VerifiedUser,
                iconTint = ConnGreen,
                iconBg = Color(0xFFE8F8EE),
                onClick = onOpenStats,
                testTag = "classic_tool_stats",
                modifier = Modifier.weight(1f)
            )
            QuickToolCard(
                title = "Tunelamento Dividido",
                subtitle = "Escolha quais as aplicações que usam a VPN",
                icon = Icons.Outlined.FilterAlt,
                iconTint = ConnOrange,
                iconBg = Color(0xFFFFEFEA),
                onClick = onOpenSplitTunnel,
                testTag = "classic_tool_split_tunnel",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(26.dp))
    }
}

@Composable
private fun QuickToolCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color.White,
        shape = RoundedCornerShape(14.dp),
        modifier = modifier
            .border(1.dp, ConnCardBorder, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                ),
                color = ConnInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = ConnMuted,
                minLines = 2,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
