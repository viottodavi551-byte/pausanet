package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Wifi
import com.example.ui.components.ClassicCrownIcon
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val PromoIndigoTop = Color(0xFF283174)
private val PromoIndigoMain = Color(0xFF4353AF)
private val PromoIndigoButton = Color(0xFF5363C4)
private val PromoOrange = Color(0xFFFF7A3D)
private val PromoOrangeSelected = Color(0xFFFF6629)
private val PromoOrangeSoft = Color(0xFFFF9866)
private val PromoYellowBadge = Color(0xFFFFE14D)
private val PromoInk = Color(0xFF2B2F3A)
private val PromoMuted = Color(0xFF7B8190)

@Composable
fun ClassicPostConnectPromo(
    onClose: () -> Unit,
    onTryPremiumMock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedAnnual by remember { mutableStateOf(false) }

    BackHandler(onBack = onClose)

    val benefits = remember {
        listOf(
            "Sem anúncios",
            "Velocidades Ultra-Rápidas",
            "Rede Global de Servidores",
            "Conecte-se a 10 dispositivos"
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Upper Indigo Illustration Banner (clean original geometric shapes — NO rabbit mascot)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(258.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PromoIndigoTop, PromoIndigoMain)
                    )
                )
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Soft decorative speed arcs
                drawCircle(
                    color = Color(0xFF5C6ED1).copy(alpha = 0.25f),
                    radius = w * 0.44f,
                    center = Offset(w * 0.50f, h * 0.56f)
                )
                drawCircle(
                    color = Color(0xFF7A8BEA).copy(alpha = 0.18f),
                    radius = w * 0.28f,
                    center = Offset(w * 0.50f, h * 0.52f)
                )
                // Soft sky cloud dots
                drawCircle(
                    color = Color.White.copy(alpha = 0.22f),
                    radius = 22.dp.toPx(),
                    center = Offset(w * 0.16f, h * 0.30f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.18f),
                    radius = 16.dp.toPx(),
                    center = Offset(w * 0.23f, h * 0.31f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.20f),
                    radius = 20.dp.toPx(),
                    center = Offset(w * 0.72f, h * 0.22f)
                )
                // White bottom convex arc cutting cleanly into white lower card
                val whiteCurve = Path().apply {
                    moveTo(0f, h * 0.88f)
                    quadraticTo(w * 0.5f, h * 1.03f, w, h * 0.88f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(whiteCurve, color = Color.White)
            }

            // Original geometric badge composition (crown, shield, wifi, sparkles, pause-bolt emblem)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(22.dp),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(top = 18.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(PromoYellowBadge.copy(alpha = 0.22f))
                ) {
                    ClassicCrownIcon(
                        color = PromoYellowBadge,
                        filled = true,
                        size = 34.dp
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .border(2.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Bolt,
                        contentDescription = null,
                        tint = PromoOrange,
                        modifier = Modifier.size(48.dp)
                    )
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF16A34A).copy(alpha = 0.24f))
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(32.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.Outlined.Star,
                contentDescription = null,
                tint = PromoYellowBadge,
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 42.dp, bottom = 52.dp)
                    .size(20.dp)
            )
            Icon(
                imageVector = Icons.Outlined.Wifi,
                contentDescription = null,
                tint = Color(0xFF7DD3FC),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 44.dp, bottom = 54.dp)
                    .size(22.dp)
            )

            // Close button (48dp touch target)
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 8.dp)
                    .testTag("classic_promo_close_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Fechar",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Scrollable lower white body
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
        ) {
            Spacer(modifier = Modifier.height(14.dp))

            // Benefits list with orange checkmarks
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                benefits.forEach { text ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = PromoOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = text,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp
                            ),
                            color = PromoInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(30.dp))

            // Option 1: 1 MÊS
            PromoPlanPill(
                title = "1 MÊS",
                priceRight = "R$ 61,99/mês",
                subRight = null,
                badgeText = null,
                selected = !selectedAnnual,
                onClick = { selectedAnnual = false },
                testTag = "classic_promo_plan_monthly"
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Option 2: 1 ANO (POUPE 58%)
            PromoPlanPill(
                title = "1 ANO",
                priceRight = "R$ 314,99/ ano",
                subRight = "R$ 26,25/mês",
                badgeText = "POUPE 58%",
                selected = selectedAnnual,
                onClick = { selectedAnnual = true },
                testTag = "classic_promo_plan_annual"
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Primary Indigo CTA button
            Button(
                onClick = onTryPremiumMock,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PromoIndigoButton,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(999.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("classic_promo_cta_button")
            ) {
                Text(
                    text = "Experimente o Premium de Graça",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (selectedAnnual) {
                    "7 dias de teste gratuito. Depois R$ 314,99/ano."
                } else {
                    "7 dias de teste gratuito. Depois R$ 61,99/mês."
                },
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                color = PromoMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Honest local demo disclaimer (replacing scribbled-out Google Play billing line)
            Text(
                text = stringResource(R.string.classic_gold_disclaimer),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                ),
                color = PromoMuted.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PromoPlanPill(
    title: String,
    priceRight: String,
    subRight: String?,
    badgeText: String?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor = if (selected) PromoOrangeSelected else PromoOrangeSoft
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(999.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(62.dp)
            .clip(RoundedCornerShape(999.dp))
            .then(
                if (selected) Modifier.border(2.dp, Color(0xFFFFD0B5), RoundedCornerShape(999.dp))
                else Modifier
            )
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    ),
                    color = Color.White
                )
                if (badgeText != null) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Surface(
                        color = PromoYellowBadge,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFF4A3300),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = priceRight,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    ),
                    color = Color.White
                )
                if (subRight != null) {
                    Text(
                        text = subRight,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = Color.White.copy(alpha = 0.90f)
                    )
                }
            }
        }
    }
}
