package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.InstalledAppInfo

private val SplitOrange = Color(0xFFFF6A3D)
private val SplitOrangeTrack = Color(0xFFFFCEBF)
private val SplitInk = Color(0xFF1F2430)
private val SplitMuted = Color(0xFF7B8190)
private val SplitBandBg = Color(0xFFF3F4F6)
private val SplitDivider = Color(0xFFF0F1F5)

enum class SplitTunnelMode(
    val title: String,
    val description: String
) {
    ROUTE_VIA_VPN(
        title = "Rotear via VPN",
        description = "Todos os aplicativos são executados por meio de conexão VPN criptografada. Você pode excluir qualquer aplicativo tocando no botão ao lado."
    ),
    BYPASS_VPN(
        title = "Ignorar VPN",
        description = "Todos os aplicativos NÃO SÃO executados por meio de conexão VPN criptografada. Você pode excluir qualquer aplicativo tocando no botão ao lado."
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClassicSplitTunnelScreen(
    installedApps: List<InstalledAppInfo>,
    isLoadingApps: Boolean,
    selectedPackages: List<String>,
    getAppIcon: (String) -> Bitmap?,
    onLoadInstalledApps: () -> Unit,
    onTogglePackage: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var currentMode by remember { mutableStateOf(SplitTunnelMode.ROUTE_VIA_VPN) }
    var showModeSheet by remember { mutableStateOf(false) }
    var draftMode by remember { mutableStateOf(currentMode) }

    LaunchedEffect(Unit) {
        onLoadInstalledApps()
    }

    BackHandler {
        when {
            showModeSheet -> showModeSheet = false
            searchVisible -> {
                searchVisible = false
                searchQuery = ""
            }
            else -> onClose()
        }
    }

    val filteredApps = remember(installedApps, searchQuery) {
        val q = searchQuery.trim().lowercase()
        installedApps.filter { app ->
            q.isEmpty() ||
                app.label.lowercase().contains(q) ||
                app.packageName.lowercase().contains(q)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Orange Top Bar
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SplitOrange)
                .statusBarsPadding()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp)
            ) {
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.testTag("classic_split_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
                Text(
                    text = "Tunelamento Dividido",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = {
                        searchVisible = !searchVisible
                        if (!searchVisible) searchQuery = ""
                    },
                    modifier = Modifier.testTag("classic_split_search_toggle")
                ) {
                    Icon(
                        imageVector = if (searchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
                        contentDescription = "Buscar aplicativo",
                        tint = Color.White
                    )
                }
            }

            AnimatedVisibility(visible = searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Buscar aplicativo...",
                            color = SplitMuted,
                            fontSize = 14.sp
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = SplitInk,
                        unfocusedTextColor = SplitInk
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .testTag("classic_split_search_input")
                )
            }
        }

        // Mode row opening "Modo de seleção" bottom sheet
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    draftMode = currentMode
                    showModeSheet = true
                }
                .padding(horizontal = 18.dp, vertical = 16.dp)
                .testTag("classic_split_mode_row")
        ) {
            Text(
                text = "Modo",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = SplitInk,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = currentMode.title,
                style = MaterialTheme.typography.bodyMedium,
                color = SplitMuted
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = SplitMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(SplitBandBg)
        )

        // Section Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Text(
                text = if (currentMode == SplitTunnelMode.ROUTE_VIA_VPN) {
                    "Aplicativos usam VPN"
                } else {
                    "Aplicativos ignoram VPN"
                },
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                ),
                color = SplitInk,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${selectedPackages.size} ativos",
                style = MaterialTheme.typography.labelMedium,
                color = SplitOrange
            )
        }

        when {
            isLoadingApps && installedApps.isEmpty() -> {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    CircularProgressIndicator(color = SplitOrange)
                }
            }
            filteredApps.isEmpty() -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(top = 48.dp, start = 24.dp, end = 24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Apps,
                        contentDescription = null,
                        tint = SplitMuted,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Nenhum aplicativo encontrado.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SplitMuted
                    )
                }
            }
            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .navigationBarsPadding(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(filteredApps, key = { it.packageName }) { app ->
                        val isSelected = selectedPackages.contains(app.packageName)
                        val isChecked = if (currentMode == SplitTunnelMode.ROUTE_VIA_VPN) isSelected else !isSelected
                        val iconBitmap = remember(app.packageName) {
                            getAppIcon(app.packageName)?.asImageBitmap()
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onTogglePackage(app.packageName) }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                                .testTag("classic_split_app_${app.packageName}")
                        ) {
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap,
                                    contentDescription = app.label,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                            } else {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(SplitBandBg)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Apps,
                                        contentDescription = null,
                                        tint = SplitMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 15.sp
                                ),
                                color = SplitInk,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = isChecked,
                                onCheckedChange = { onTogglePackage(app.packageName) },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = SplitOrange,
                                    checkedTrackColor = SplitOrangeTrack,
                                    uncheckedThumbColor = Color.White,
                                    uncheckedTrackColor = Color(0xFFD6DAE2),
                                    uncheckedBorderColor = Color.Transparent
                                )
                            )
                        }
                        HorizontalDivider(
                            color = SplitDivider,
                            thickness = 0.7.dp,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                    }
                }
            }
        }
    }

    if (showModeSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showModeSheet = false },
            sheetState = sheetState,
            containerColor = Color.White,
            dragHandle = null,
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 22.dp)
            ) {
                Text(
                    text = "Modo de seleção",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp
                    ),
                    color = SplitInk,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                SplitTunnelMode.entries.forEachIndexed { idx, mode ->
                    val selected = draftMode == mode
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { draftMode = mode }
                            .padding(vertical = 10.dp)
                            .testTag("classic_split_mode_option_${mode.name.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 12.dp)
                        ) {
                            Text(
                                text = mode.title,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                ),
                                color = SplitInk
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = mode.description,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp
                                ),
                                color = SplitInk.copy(alpha = 0.85f)
                            )
                        }
                        RadioButton(
                            selected = selected,
                            onClick = { draftMode = mode },
                            colors = RadioButtonDefaults.colors(
                                selectedColor = SplitOrange,
                                unselectedColor = Color(0xFFB5BAC5)
                            )
                        )
                    }
                    if (idx == 0) {
                        HorizontalDivider(
                            color = SplitDivider,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = {
                        currentMode = draftMode
                        showModeSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SplitOrange,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(999.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("classic_split_mode_save_button")
                ) {
                    Text(
                        text = "SALVAR",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    )
                }
            }
        }
    }
}
