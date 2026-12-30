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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val OfferOrangeTop = Color(0xFFFF7A33)
private val OfferOrangeBottom = Color(0xFFFF9E4D)
private val OfferGoldLight = Color(0xFFFFE566)
private val OfferGoldDeep = Color(0xFFFFAE14)
private val OfferRibbonIndigo = Color(0xFF4555B8)
private val OfferBrownText = Color(0xFF6E3B00)
private val OfferCheckOrange = Color(0xFFFF7A3D)
private val OfferInk = Color(0xFF2B2F3A)
private val OfferMuted = Color(0xFF7B8190)

@Composable
fun ClassicOfferScreen(
    initialRemainingSec: Long = 23 * 3600L + 19 * 60L + 12L,
    onClose: () -> Unit,
    onClaimDemo: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onClose)

    var remainingSec by remember(initialRemainingSec) { mutableLongStateOf(initialRemainingSec) }
    LaunchedEffect(Unit) {
        while (remainingSec > 0L) {
            delay(1000L)
            remainingSec--
        }
    }

    val hours = (remainingSec / 3600L).coerceIn(0L, 99L)
    val mins = ((remainingSec % 3600L) / 60L).coerceIn(0L, 59L)
    val secs = (remainingSec % 60L).coerceIn(0L, 59L)
    val hStr = String.format(Locale.US, "%02d", hours)
    val mStr = String.format(Locale.US, "%02d", mins)
    val sStr = String.format(Locale.US, "%02d", secs)

    val perks = remember {
        listOf(
            "Zero anúncios. Apenas velocidade.",
            "Velocidades Turbo. Sem Limitação.",
            "Servidores Otimizados para Streaming.",
            "Acesso Global. 10 Dispositivos."
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Upper orange sunburst header with gold shield badge
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(264.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(OfferOrangeTop, OfferOrangeBottom)
                    )
                )

                // Sunburst radial rays
                val center = Offset(w / 2f, h * 0.42f)
                val rayCount = 12
                val radius = w * 0.95f
                for (i in 0 until rayCount) {
                    val startAngle = (i * 360.0 / rayCount) * PI / 180.0
                    val endAngle = ((i + 0.5) * 360.0 / rayCount) * PI / 180.0
                    val ray = Path().apply {
                        moveTo(center.x, center.y)
                        lineTo(
                            center.x + (cos(startAngle) * radius).toFloat(),
                            center.y + (sin(startAngle) * radius).toFloat()
                        )
                        lineTo(
                            center.x + (cos(endAngle) * radius).toFloat(),
                            center.y + (sin(endAngle) * radius).toFloat()
                        )
                        close()
                    }
                    drawPath(ray, color = Color.White.copy(alpha = 0.09f))
                }

                // Bottom white convex curve cutting into lower section
                val bottomCurve = Path().apply {
                    moveTo(0f, h * 0.85f)
                    quadraticTo(w / 2f, h * 1.04f, w, h * 0.85f)
                    lineTo(w, h)
                    lineTo(0f, h)
                    close()
                }
                drawPath(bottomCurve, color = Color.White)
            }

            // Close button top-right
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 8.dp, end = 8.dp)
                    .testTag("classic_offer_close_button")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.32f))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Fechar oferta",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Gold Shield Badge centered
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .statusBarsPadding()
                    .padding(top = 12.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(width = 164.dp, height = 132.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height
                        val shield = Path().apply {
                            moveTo(w * 0.5f, h * 0.14f)
                            lineTo(w * 0.84f, h * 0.22f)
                            lineTo(w * 0.82f, h * 0.64f)
                            quadraticTo(w * 0.72f, h * 0.86f, w * 0.5f, h * 0.96f)
                            quadraticTo(w * 0.28f, h * 0.86f, w * 0.18f, h * 0.64f)
                            lineTo(w * 0.16f, h * 0.22f)
                            close()
                        }
                        drawPath(
                            shield,
                            brush = Brush.verticalGradient(listOf(OfferGoldLight, OfferGoldDeep))
                        )
                        drawPath(
                            shield,
                            color = Color.White.copy(alpha = 0.38f),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Stopwatch circle crowning the shield
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = (-2).dp)
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFEDE8))
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Timer,
                            contentDescription = null,
                            tint = Color(0xFFFF5E3A),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    // Golden ribbon "PRÊMIO"
                    Surface(
                        color = Color(0xFFFFC414),
                        shape = RoundedCornerShape(6.dp),
                        shadowElevation = 4.dp,
                        modifier = Modifier.offset(y = (-4).dp)
                    ) {
                        Text(
                            text = "PRÊMIO",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                letterSpacing = 0.6.sp
                            ),
                            color = OfferBrownText,
                            modifier = Modifier.padding(horizontal = 24.dp, vertical = 5.dp)
                        )
                    }

                    // "43% DE DESCONTO"
                    Text(
                        text = "43% DE DESCONTO",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = OfferBrownText,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "R$ 189,99/ ano",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp
                    ),
                    color = Color.White
                )
                Text(
                    text = "R$ 334,99/ ano",
                    style = MaterialTheme.typography.bodySmall.copy(
                        textDecoration = TextDecoration.LineThrough,
                        fontSize = 13.sp
                    ),
                    color = Color.White.copy(alpha = 0.85f)
                )
            }

            // Left indigo angled ribbon: "Apenas 24 horas"
            Surface(
                color = OfferRibbonIndigo,
                shape = RoundedCornerShape(topEnd = 4.dp, bottomEnd = 4.dp),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .statusBarsPadding()
                    .padding(top = 56.dp)
            ) {
                Text(
                    text = "Apenas 24 horas",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 12.sp
                    ),
                    color = Color.White,
                    modifier = Modifier.padding(start = 12.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)
                )
            }
        }

        // Scrollable white body
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
        ) {
            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Oferta termina em",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                ),
                color = Color(0xFFB57C43)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 6 orange flip-clock countdown digits
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                FlipDigitTile(hStr[0])
                Spacer(modifier = Modifier.width(6.dp))
                FlipDigitTile(hStr[1])
                ColonDots()
                FlipDigitTile(mStr[0])
                Spacer(modifier = Modifier.width(6.dp))
                FlipDigitTile(mStr[1])
                ColonDots()
                FlipDigitTile(sStr[0])
                Spacer(modifier = Modifier.width(6.dp))
                FlipDigitTile(sStr[1])
            }

            Spacer(modifier = Modifier.height(34.dp))

            // 4 checkmark rows
            Column(
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            ) {
                perks.forEach { perk ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = OfferCheckOrange,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = perk,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontWeight = FontWeight.Normal,
                                fontSize = 15.sp
                            ),
                            color = OfferInk
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            Spacer(modifier = Modifier.height(28.dp))

            // Big orange gradient CTA button
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .shadow(6.dp, RoundedCornerShape(999.dp))
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(Color(0xFFFFAE54), Color(0xFFFF6F42))
                        )
                    )
                    .testTag("classic_offer_claim_button")
            ) {
                Button(
                    onClick = onClaimDemo,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.Transparent,
                        contentColor = Color.White
                    ),
                    elevation = ButtonDefaults.buttonElevation(0.dp, 0.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "COMEÇAR AGORA",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            letterSpacing = 0.6.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Honest local demo disclaimer (no Google Play billing claim)
            Text(
                text = stringResource(R.string.classic_gold_disclaimer),
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                color = OfferMuted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(bottom = 18.dp)
            )
        }
    }
}

@Composable
private fun FlipDigitTile(digit: Char) {
    Surface(
        color = Color(0xFFFF963C),
        shape = RoundedCornerShape(8.dp),
        shadowElevation = 2.dp,
        modifier = Modifier.size(width = 44.dp, height = 58.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = digit.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 30.sp
                ),
                color = Color.White
            )
        }
    }
}

@Composable
private fun ColonDots() {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = 6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFA552))
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFFFFA552))
        )
    }
}
