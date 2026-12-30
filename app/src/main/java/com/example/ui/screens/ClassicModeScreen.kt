package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Dns
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.HeadsetMic
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.ThumbUp
import com.example.ui.components.ClassicCarrotIcon
import com.example.ui.components.ClassicCrownIcon
import com.example.ui.components.ClassicRabbitIcon
import com.example.ui.components.ClassicRabbitPose
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.AppPreferences
import com.example.model.InstalledAppInfo
import com.example.model.ServiceRuntimeState
import kotlinx.coroutines.launch

private val ClassicOrange = Color(0xFFFF6A3D)
private val ClassicOrangeSoft = Color(0xFFFFA57E)
private val ClassicAmber = Color(0xFFFFB020)
private val ClassicIndigo = Color(0xFF414FA5)
private val ClassicIndigoDeep = Color(0xFF33408C)
private val ClassicInk = Color(0xFF1F2430)
private val ClassicMuted = Color(0xFF6B7280)

private enum class ClassicConnectionPhase {
    IDLE,
    CONNECTING,
    CONNECTED
}

@Composable
fun ClassicModeScreen(
    prefs: AppPreferences,
    runtime: ServiceRuntimeState,
    classicConnectTrigger: Int,
    installedApps: List<InstalledAppInfo>,
    isLoadingApps: Boolean,
    getAppIcon: (String) -> Bitmap?,
    onLoadInstalledApps: () -> Unit,
    onTogglePackage: (String) -> Unit,
    onRequestStandbyConnect: () -> Unit,
    onDisconnectStandby: () -> Unit,
    onSelectServer: (String) -> Unit,
    onToggleFavoriteServer: (String) -> Unit,
    onToggleAutoPreWarm: (Boolean) -> Unit,
    onToggleNotificationControl: () -> Unit,
    onOpenRulesSheet: () -> Unit,
    onOpenSettingsSheet: () -> Unit,
    onAboutReturnToAdvanced: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val goldToastText = stringResource(R.string.classic_gold_toast)

    var showGoldScreen by remember { mutableStateOf(false) }
    var showOfferScreen by remember { mutableStateOf(false) }
    var showServerList by remember { mutableStateOf(false) }
    var showStatsScreen by remember { mutableStateOf(false) }
    var showSplitTunnel by remember { mutableStateOf(false) }
    var showClassicSettings by remember { mutableStateOf(false) }
    var showPostConnectPromo by remember { mutableStateOf(false) }
    var pendingReport by remember { mutableStateOf<ClassicSessionReport?>(null) }

    var showAccountDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }
    var showRateDialog by remember { mutableStateOf(false) }
    var dialogStars by remember { mutableIntStateOf(5) }

    var phase by remember {
        mutableStateOf(if (runtime.isRunning) ClassicConnectionPhase.CONNECTED else ClassicConnectionPhase.IDLE)
    }
    var lastHandledTrigger by remember { mutableIntStateOf(classicConnectTrigger) }
    val connectingProgress = remember { Animatable(0f) }

    // Trigger 2s connecting progress animation + post-connect demo promo ONLY when a new Classic connect starts
    LaunchedEffect(classicConnectTrigger) {
        if (classicConnectTrigger > lastHandledTrigger) {
            lastHandledTrigger = classicConnectTrigger
            phase = ClassicConnectionPhase.CONNECTING
            showPostConnectPromo = false
            connectingProgress.snapTo(0f)
            connectingProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2000, easing = FastOutSlowInEasing)
            )
            phase = ClassicConnectionPhase.CONNECTED
            showPostConnectPromo = true
        }
    }

    // Keep phase synced if VPN is stopped or revoked externally
    LaunchedEffect(runtime.isRunning) {
        if (!runtime.isRunning && phase == ClassicConnectionPhase.CONNECTED) {
            phase = ClassicConnectionPhase.IDLE
            showPostConnectPromo = false
        } else if (runtime.isRunning && phase == ClassicConnectionPhase.IDLE) {
            phase = ClassicConnectionPhase.CONNECTED
        }
    }

    var sessionAutoServer by remember { mutableStateOf<ClassicServerItem?>(null) }
    LaunchedEffect(phase, prefs.classicSelectedServerId) {
        if (prefs.classicSelectedServerId == "auto" && phase != ClassicConnectionPhase.IDLE) {
            if (sessionAutoServer == null) {
                sessionAutoServer = pickRandomClassicServer()
            }
        } else if (phase == ClassicConnectionPhase.IDLE) {
            sessionAutoServer = null
        }
    }

    val selectedServer = remember(prefs.classicSelectedServerId, sessionAutoServer, phase) {
        if (prefs.classicSelectedServerId == "auto" && phase != ClassicConnectionPhase.IDLE) {
            sessionAutoServer ?: pickRandomClassicServer()
        } else {
            findClassicServerById(prefs.classicSelectedServerId)
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = Color.White,
                drawerShape = RoundedCornerShape(0.dp),
                windowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.fillMaxWidth(0.84f)
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(colors = listOf(ClassicOrange, ClassicAmber))
                        )
                        .statusBarsPadding()
                        .padding(vertical = 26.dp, horizontal = 20.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFFF5F0))
                        ) {
                            ClassicRabbitIcon(
                                color = Color(0xFFFFA082),
                                pose = ClassicRabbitPose.EMBLEM,
                                cutoutColor = Color(0xFFFFF5F0),
                                size = 54.dp
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.28f),
                        shape = RoundedCornerShape(999.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable {
                                scope.launch { drawerState.close() }
                                showAccountDialog = true
                            }
                            .testTag("classic_drawer_login_button")
                    ) {
                        Text(
                            text = "Entrar",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 30.dp, vertical = 8.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = 10.dp)
                ) {
                    DrawerMenuItemCustomIconRow(
                        iconContent = {
                            ClassicCrownIcon(
                                color = ClassicAmber,
                                filled = true,
                                size = 22.dp
                            )
                        },
                        label = "Atualizar para Premium",
                        labelColor = Color(0xFFD9B200),
                        isBold = true,
                        onClick = {
                            scope.launch { drawerState.close() }
                            showGoldScreen = true
                        },
                        testTag = "classic_drawer_features"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.Person,
                        iconTint = ClassicOrange,
                        label = "Minha Conta",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showAccountDialog = true
                        },
                        testTag = "classic_drawer_account"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.Dns,
                        iconTint = ClassicOrange,
                        label = stringResource(R.string.classic_drawer_server_location),
                        onClick = {
                            scope.launch { drawerState.close() }
                            showServerList = true
                        },
                        testTag = "classic_drawer_server_location"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.FilterAlt,
                        iconTint = ClassicOrange,
                        label = stringResource(R.string.classic_drawer_split_tunnel),
                        onClick = {
                            scope.launch { drawerState.close() }
                            showSplitTunnel = true
                        },
                        testTag = "classic_drawer_split_tunnel"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.BarChart,
                        iconTint = ClassicOrange,
                        label = stringResource(R.string.classic_drawer_stats),
                        onClick = {
                            scope.launch { drawerState.close() }
                            showStatsScreen = true
                        },
                        testTag = "classic_drawer_stats"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.Settings,
                        iconTint = ClassicOrange,
                        label = "Definições",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showClassicSettings = true
                        },
                        testTag = "classic_drawer_settings"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.HeadsetMic,
                        iconTint = ClassicOrange,
                        label = "Ajuda e Suporte",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showHelpDialog = true
                        },
                        testTag = "classic_drawer_help"
                    )
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.ThumbUp,
                        iconTint = ClassicOrange,
                        label = "Avalie-nos",
                        onClick = {
                            scope.launch { drawerState.close() }
                            showRateDialog = true
                        },
                        testTag = "classic_drawer_rate"
                    )

                    HorizontalDivider(
                        color = Color(0xFFE5E7EB),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )

                    // Tapping "Sobre" returns cleanly to the dark Advanced Mode grid and persists it
                    DrawerMenuItemRow(
                        icon = Icons.Outlined.Info,
                        iconTint = ClassicOrange,
                        label = stringResource(R.string.classic_about_return),
                        onClick = {
                            scope.launch { drawerState.close() }
                            onAboutReturnToAdvanced()
                        },
                        testTag = "classic_drawer_about_return"
                    )
                }

                    Spacer(modifier = Modifier.navigationBarsPadding())
            }
        }
    ) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            when (phase) {
                ClassicConnectionPhase.CONNECTING -> {
                    ClassicConnectingView(
                        selectedServer = selectedServer,
                        progress = connectingProgress.value
                    )
                }
                ClassicConnectionPhase.CONNECTED -> {
                    ClassicConnectedDashboard(
                        selectedServer = selectedServer,
                        runtime = runtime,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenGold = { showGoldScreen = true },
                        onOpenOffer = { showOfferScreen = true },
                        onOpenServerList = { showServerList = true },
                        onDisconnect = {
                            val elapsed = if (runtime.connectedSinceMillis > 0L) {
                                (System.currentTimeMillis() - runtime.connectedSinceMillis).coerceAtLeast(0L)
                            } else 0L
                            pendingReport = ClassicSessionReport(
                                server = selectedServer,
                                durationMillis = elapsed,
                                bytesTransferred = runtime.sessionBytesTransferred
                            )
                            onDisconnectStandby()
                            phase = ClassicConnectionPhase.IDLE
                        },
                        onOpenStats = { showStatsScreen = true },
                        onOpenSplitTunnel = { showSplitTunnel = true }
                    )
                }
                ClassicConnectionPhase.IDLE -> {
                    ClassicDisconnectedHome(
                        selectedServer = selectedServer,
                        onOpenDrawer = { scope.launch { drawerState.open() } },
                        onOpenGold = { showGoldScreen = true },
                        onOpenServerList = { showServerList = true },
                        onConnect = onRequestStandbyConnect
                    )
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            )

            AnimatedVisibility(
                visible = showServerList,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicServerListScreen(
                    selectedServerId = prefs.classicSelectedServerId,
                    favoriteServerIds = prefs.classicFavoriteServerIds,
                    onSelectServer = { item ->
                        if (item.isAuto) {
                            sessionAutoServer = pickRandomClassicServer()
                        } else {
                            sessionAutoServer = null
                        }
                        onSelectServer(item.id)
                        showServerList = false
                        // Immediately request local VPN standby connection WITHOUT floating bubble
                        onRequestStandbyConnect()
                    },
                    onToggleFavorite = onToggleFavoriteServer,
                    onClose = { showServerList = false }
                )
            }

            AnimatedVisibility(
                visible = showStatsScreen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicStatsScreen(
                    selectedServer = selectedServer,
                    runtime = runtime,
                    onClose = { showStatsScreen = false }
                )
            }

            AnimatedVisibility(
                visible = showSplitTunnel,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicSplitTunnelScreen(
                    installedApps = installedApps,
                    isLoadingApps = isLoadingApps,
                    selectedPackages = prefs.selectedPackages,
                    getAppIcon = getAppIcon,
                    onLoadInstalledApps = onLoadInstalledApps,
                    onTogglePackage = onTogglePackage,
                    onClose = { showSplitTunnel = false }
                )
            }

            AnimatedVisibility(
                visible = showPostConnectPromo,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicPostConnectPromo(
                    onClose = { showPostConnectPromo = false },
                    onTryPremiumMock = {
                        showPostConnectPromo = false
                        scope.launch {
                            snackbarHostState.showSnackbar(goldToastText)
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = showClassicSettings,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicSettingsScreen(
                    prefs = prefs,
                    onToggleAutoPreWarm = onToggleAutoPreWarm,
                    onToggleNotificationControl = onToggleNotificationControl,
                    onOpenRulesSheet = onOpenRulesSheet,
                    onOpenGoldScreen = { showGoldScreen = true },
                    onOpenSplitTunnel = { showSplitTunnel = true },
                    onOpenAdvancedEngineSheet = onOpenSettingsSheet,
                    onClose = { showClassicSettings = false }
                )
            }

            AnimatedVisibility(
                visible = showOfferScreen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicOfferScreen(
                    onClose = { showOfferScreen = false },
                    onClaimDemo = {
                        showOfferScreen = false
                        scope.launch {
                            snackbarHostState.showSnackbar(goldToastText)
                        }
                    }
                )
            }

            AnimatedVisibility(
                visible = pendingReport != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                pendingReport?.let { report ->
                    ClassicConnectionReportScreen(
                        report = report,
                        onClose = { pendingReport = null }
                    )
                }
            }

            AnimatedVisibility(
                visible = showGoldScreen,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                ClassicGoldScreen(
                    onClose = { showGoldScreen = false },
                    onSubscribeMock = {
                        showGoldScreen = false
                        scope.launch {
                            snackbarHostState.showSnackbar(goldToastText)
                        }
                    }
                )
            }

            if (showAccountDialog) {
                AlertDialog(
                    onDismissRequest = { showAccountDialog = false },
                    containerColor = Color.White,
                    title = { Text("Minha Conta", color = ClassicInk, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            text = "O Turbo VPN funciona 100% localmente neste aparelho, sem login, sem cadastro e sem cobranças.",
                            color = ClassicMuted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showAccountDialog = false }) {
                            Text("OK", color = ClassicOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showHelpDialog) {
                AlertDialog(
                    onDismissRequest = { showHelpDialog = false },
                    containerColor = Color.White,
                    title = { Text("Ajuda e Suporte", color = ClassicInk, fontWeight = FontWeight.Bold) },
                    text = {
                        Text(
                            text = "• Escolha um servidor para testar a VPN local sem bolha flutuante.\n• Use Tunelamento Dividido para selecionar aplicativos.\n• Toque em Sobre no menu lateral para voltar ao modo avançado escuro.",
                            color = ClassicMuted
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showHelpDialog = false }) {
                            Text("Entendi", color = ClassicOrange, fontWeight = FontWeight.Bold)
                        }
                    }
                )
            }

            if (showRateDialog) {
                AlertDialog(
                    onDismissRequest = { showRateDialog = false },
                    containerColor = Color.White,
                    title = { Text("Avalie o Turbo VPN", color = ClassicInk, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "O que você achou da interface?",
                                color = ClassicMuted
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row {
                                for (s in 1..5) {
                                    IconButton(onClick = { dialogStars = s }) {
                                        Icon(
                                            imageVector = if (s <= dialogStars) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                            contentDescription = "$s estrelas",
                                            tint = if (s <= dialogStars) ClassicOrange else Color(0xFFB5BAC5),
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showRateDialog = false
                            scope.launch { snackbarHostState.showSnackbar("Obrigado pela avaliação!") }
                        }) {
                            Text("Enviar", color = ClassicOrange, fontWeight = FontWeight.Bold)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showRateDialog = false }) {
                            Text("Fechar", color = ClassicMuted)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ClassicDisconnectedHome(
    selectedServer: ClassicServerItem,
    onOpenDrawer: () -> Unit,
    onOpenGold: () -> Unit,
    onOpenServerList: () -> Unit,
    onConnect: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        // Orange Top Bar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(ClassicOrange)
                .statusBarsPadding()
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            IconButton(
                onClick = onOpenDrawer,
                modifier = Modifier.testTag("classic_menu_button")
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
                modifier = Modifier.testTag("classic_crown_button")
            ) {
                ClassicCrownIcon(
                    color = Color.White,
                    filled = false,
                    size = 26.dp
                )
            }
        }

        // White Hero + Curved Indigo Bottom Panel matching reference proportions
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val crestRatio = 0.675f
            val crestY = maxHeight * crestRatio
            val rabbitSize = 112.dp
            // Standing rabbit PNG is cropped tightly with minimal transparent bottom padding
            val rabbitBottomPad = rabbitSize * 0.02f

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRect(color = Color.White)
                val apexY = size.height * crestRatio
                val edgeDrop = 34.dp.toPx()
                val curvePath = Path().apply {
                    moveTo(0f, apexY + edgeDrop)
                    quadraticTo(
                        size.width / 2f,
                        apexY - edgeDrop,
                        size.width,
                        apexY + edgeDrop
                    )
                    lineTo(size.width, size.height)
                    lineTo(0f, size.height)
                    close()
                }
                drawPath(
                    path = curvePath,
                    brush = Brush.verticalGradient(
                        colors = listOf(ClassicIndigo, ClassicIndigoDeep),
                        startY = apexY - edgeDrop,
                        endY = size.height
                    )
                )
            }

            // "Toque para ligar" speech bubble + sitting rabbit resting flush on the indigo dome crest
            Box(
                contentAlignment = Alignment.BottomCenter,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .height(crestY + rabbitBottomPad)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        color = ClassicOrangeSoft.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.classic_tap_connect),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                        )
                    }
                    Canvas(modifier = Modifier.size(width = 14.dp, height = 8.dp)) {
                        val tri = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, 0f)
                            lineTo(size.width / 2f, size.height)
                            close()
                        }
                        drawPath(path = tri, color = ClassicOrangeSoft.copy(alpha = 0.90f))
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(rabbitSize)
                            .clickable(onClick = onConnect)
                    ) {
                        ClassicRabbitIcon(
                            color = ClassicOrange,
                            pose = ClassicRabbitPose.SITTING,
                            size = rabbitSize
                        )
                    }
                }
            }

            // Server selector + circular orange carrot connect button positioned right below the curve crest
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .padding(top = crestY + 32.dp)
                    .navigationBarsPadding()
            ) {
                // Country flag badge + "London (GB) >" (or bolt + "Servidor mais rápido >" on auto)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenServerList)
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("classic_fastest_server_button")
                ) {
                    if (selectedServer.isAuto) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        CircularFlagBadge(flagCode = selectedServer.flagCode, sizeDp = 22)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatClassicServerChipLabel(selectedServer),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Medium),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.85f),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                val infinite = rememberInfiniteTransition(label = "pulse")
                val pulseScale by infinite.animateFloat(
                    initialValue = 1f,
                    targetValue = 1.05f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1100),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "pulse_scale"
                )

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(92.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .scale(pulseScale)
                            .clip(CircleShape)
                            .background(ClassicOrange.copy(alpha = 0.18f))
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(6.dp, CircleShape)
                            .clip(CircleShape)
                            .background(ClassicOrange)
                            .clickable(onClick = onConnect)
                            .testTag("classic_connect_button")
                    ) {
                        ClassicCarrotIcon(
                            color = Color.White,
                            cutoutColor = ClassicOrange,
                            size = 42.dp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerMenuItemCustomIconRow(
    iconContent: @Composable () -> Unit,
    label: String,
    labelColor: Color = ClassicInk,
    isBold: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 22.dp, vertical = 14.dp)
            .testTag(testTag)
    ) {
        iconContent()
        Spacer(modifier = Modifier.width(18.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal
            ),
            color = labelColor
        )
    }
}

@Composable
private fun DrawerMenuItemRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    labelColor: Color = ClassicInk,
    isBold: Boolean = false,
    onClick: () -> Unit,
    testTag: String
) {
    DrawerMenuItemCustomIconRow(
        iconContent = {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        },
        label = label,
        labelColor = labelColor,
        isBold = isBold,
        onClick = onClick,
        testTag = testTag
    )
}

@Composable
fun PausaNetClassicLogo(color: Color, sizeDp: Int) {
    ClassicRabbitIcon(
        color = color,
        pose = ClassicRabbitPose.SITTING,
        size = sizeDp.dp
    )
}
