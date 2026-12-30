package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val PromoIndigoTop = Color(0xFF333D97)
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
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Upper Indigo Illustration Banner showing 100% of the artwork (no crop!)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PromoIndigoTop)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                Image(
                    painter = painterResource(id = R.drawable.promo_banner),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    alignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 310.dp)
                        .aspectRatio(493f / 303f)
                )
            }

            // Close button (48dp touch target)
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 6.dp, end = 6.dp)
                    .testTag("classic_promo_close_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Fechar",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Lower white body matching photo 2 balanced spacing
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Benefits list with orange checkmarks
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .wrapContentWidth()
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

            Spacer(modifier = Modifier.height(64.dp))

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

            Spacer(modifier = Modifier.height(28.dp))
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
