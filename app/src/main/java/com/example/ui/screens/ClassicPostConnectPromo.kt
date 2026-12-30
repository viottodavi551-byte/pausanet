package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val PromoIndigoTop = Color(0xFF283174)
private val PromoIndigoMain = Color(0xFF4353AF)
private val PromoIndigoButton = Color(0xFF5A6BC8)
private val PromoOrange = Color(0xFFFF7A3D)
private val PromoOrangeSelected = Color(0xFFFF6E31)
private val PromoOrangeSoft = Color(0xFFFF9561)
private val PromoYellowBadge = Color(0xFFFFE14D)
private val PromoInk = Color(0xFF3A3F4B)
private val PromoMuted = Color(0xFF8A909E)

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
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Upper Indigo Illustration Banner using the exact reference artwork
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(255.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(PromoIndigoTop, PromoIndigoMain)
                    )
                )
        ) {
            Image(
                painter = painterResource(id = R.drawable.promo_banner),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 560.dp)
                    .align(Alignment.BottomCenter)
            )

            // Smooth white convex bottom curve joining cleanly into the white lower body
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .align(Alignment.BottomCenter)
            ) {
                val w = size.width
                val h = size.height
                val whiteCurve = Path().apply {
                    moveTo(0f, 0f)
                    quadraticTo(w * 0.5f, h * 1.45f, w, 0f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(whiteCurve, color = Color.White)
            }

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
                        .background(Color.Black.copy(alpha = 0.28f))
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

        // Scrollable lower white body (centered max width so landscape keeps clean vertical proportions)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Spacer(modifier = Modifier.height(18.dp))

                // Benefits list with orange checkmarks
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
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
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 16.sp
                                ),
                                color = PromoInk
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(34.dp))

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
                        .height(56.dp)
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

                Spacer(modifier = Modifier.height(24.dp))
            }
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
