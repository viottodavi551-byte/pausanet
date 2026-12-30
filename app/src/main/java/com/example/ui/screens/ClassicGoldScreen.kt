package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val GoldTop = Color(0xFFFFE259)
private val GoldMid = Color(0xFFF5B700)
private val GoldBottom = Color(0xFFD99B00)
private val GoldTitle = Color(0xFFA65E00)
private val GoldPillBg = Color(0xFFFFEC66)
private val GoldOrangeBadge = Color(0xFFFF6A2B)
private val GoldCardText = Color(0xFF141414)
private val GoldCardMuted = Color(0xFF6B7280)

private sealed interface GoldFeatureValue {
    data class TextValue(val text: String) : GoldFeatureValue
    data object LockValue : GoldFeatureValue
    data object CheckValue : GoldFeatureValue
}

@Composable
fun ClassicGoldScreen(
    onClose: () -> Unit,
    onSubscribeMock: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showAnnualPlan by remember { mutableStateOf(false) }

    BackHandler(onBack = onClose)

    val features = remember {
        listOf(
            "Servidores de Países" to GoldFeatureValue.TextValue("Tudo"),
            "Servidores de Streaming" to GoldFeatureValue.TextValue("Tudo"),
            "Servidores de Nível Superior" to GoldFeatureValue.TextValue("Limite"),
            "Servidores MultiHop" to GoldFeatureValue.TextValue("5"),
            "Servidores com IP Estático" to GoldFeatureValue.LockValue,
            "Recursos de Segurança" to GoldFeatureValue.CheckValue,
            "Sem anúncios" to GoldFeatureValue.CheckValue
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(GoldTop, GoldMid, GoldBottom)
                )
            )
    ) {
        // Subtle warm highlight glow in top-left corner
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.Transparent),
                    center = Offset(size.width * 0.18f, size.height * 0.04f),
                    radius = size.width * 0.65f
                ),
                center = Offset(size.width * 0.18f, size.height * 0.04f),
                radius = size.width * 0.65f
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top close button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("classic_gold_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.cd_close_gold),
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            // Gold Plan Header + Feature Rows
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Gold Plan",
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = GoldTitle
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Glowing yellow pill "10 DISPOSITIVOS"
                Box(
                    modifier = Modifier
                        .shadow(elevation = 8.dp, shape = RoundedCornerShape(8.dp), ambientColor = Color.White, spotColor = Color.White)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GoldPillBg)
                        .border(1.2.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "10 DISPOSITIVOS",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.6.sp
                        ),
                        color = GoldCardText
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    features.forEach { (label, value) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 15.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            when (value) {
                                is GoldFeatureValue.TextValue -> Text(
                                    text = value.text,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp
                                    ),
                                    color = Color.White
                                )
                                GoldFeatureValue.LockValue -> Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = "Bloqueado",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                GoldFeatureValue.CheckValue -> Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = "Incluído",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = "E Mais",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        ),
                        color = Color.White.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            // Rounded white bottom card matching the reference layout
            Surface(
                color = Color.White,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                shadowElevation = 12.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp)
                    .navigationBarsPadding()
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateContentSize()
                        .padding(horizontal = 20.dp, vertical = 26.dp)
                ) {
                    val priceText = if (showAnnualPlan) "R$ 29,99/mês" else "R$ 61,99/mês"
                    val subtitleText = if (showAnnualPlan) {
                        "7 dias de teste gratuito, R$ 359,88 cobrados por ano"
                    } else {
                        "7 dias de teste gratuito, R$ 61,99 cobrados por mês"
                    }

                    Text(
                        text = priceText,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 28.sp
                        ),
                        color = GoldCardText,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        ),
                        color = GoldCardMuted,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    // Bold black pill button "ASSINAR" + floating orange speech bubble "MELHOR VALOR"
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Button(
                            onClick = onSubscribeMock,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(999.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("classic_gold_subscribe_button")
                        ) {
                            Text(
                                text = "ASSINAR",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp
                                )
                            )
                        }

                        // Floating speech bubble badge on the top-right edge
                        Column(
                            horizontalAlignment = Alignment.Start,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = (-6).dp, y = (-18).dp)
                        ) {
                            Surface(
                                color = GoldOrangeBadge,
                                shape = RoundedCornerShape(6.dp),
                                shadowElevation = 4.dp
                            ) {
                                Text(
                                    text = "MELHOR VALOR",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp,
                                        letterSpacing = 0.4.sp
                                    ),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Canvas(
                                modifier = Modifier
                                    .padding(start = 12.dp)
                                    .size(width = 10.dp, height = 6.dp)
                            ) {
                                val path = Path().apply {
                                    moveTo(0f, 0f)
                                    lineTo(size.width, 0f)
                                    lineTo(size.width / 2f, size.height)
                                    close()
                                }
                                drawPath(path = path, color = GoldOrangeBadge)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Underlined "OUTROS PLANOS" link toggles Monthly / Annual preview cleanly
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showAnnualPlan = !showAnnualPlan }
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                            .testTag("classic_gold_other_plans_button")
                    ) {
                        Text(
                            text = if (showAnnualPlan) "VER PLANO MENSAL" else "OUTROS PLANOS",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline,
                                letterSpacing = 0.5.sp
                            ),
                            color = GoldCardText
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Honest local demo disclaimer (no unauthorized Google Play billing claim)
                    Text(
                        text = stringResource(R.string.classic_gold_disclaimer),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        ),
                        color = GoldCardMuted.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )
                }
            }
        }
    }
}
