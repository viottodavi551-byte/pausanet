package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Star
import com.example.ui.components.ClassicCrownIcon
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.VpnKey
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R

private val ServerOrange = Color(0xFFFF6A3D)
private val ServerIndigo = Color(0xFF414FA5)
private val ServerInk = Color(0xFF1F2430)
private val ServerMuted = Color(0xFF7B8190)
private val ServerDivider = Color(0xFFF0F1F5)
private val ServerGold = Color(0xFFF3C644)
private val ServerGreen = Color(0xFF16A34A)
private val ServerBgGray = Color(0xFFF5F6FA)

enum class ServerListTab(val label: String) {
    LOCATIONS("Locais"),
    STREAMING("Streaming"),
    MULTIHOP("MultiHop"),
    STATIC_IP("IP Estático")
}

data class ClassicServerItem(
    val id: String,
    val country: String,
    val city: String,
    val flagCode: String,
    val tab: ServerListTab,
    val region: String? = null,
    val isFree: Boolean = false,
    val isPremium: Boolean = false,
    val isAuto: Boolean = false,
    val signalBars: Int = 4,
    val cities: List<ClassicServerItem> = emptyList()
)

val ClassicQuickServers: List<ClassicServerItem> = listOf(
    ClassicServerItem(
        id = "auto",
        country = "Servidor mais rápido-automático",
        city = "",
        flagCode = "AUTO",
        tab = ServerListTab.LOCATIONS,
        isAuto = true,
        isFree = true
    ),
    ClassicServerItem(
        id = "ly_tripoli",
        country = "Líbia",
        city = "Tripoli",
        flagCode = "LY",
        tab = ServerListTab.LOCATIONS,
        isPremium = true
    ),
    ClassicServerItem(
        id = "ro_bucharest",
        country = "Romênia",
        city = "Bucharest",
        flagCode = "RO",
        tab = ServerListTab.LOCATIONS,
        isPremium = true
    ),
    ClassicServerItem(
        id = "it_milan",
        country = "Itália",
        city = "Milan",
        flagCode = "IT",
        tab = ServerListTab.LOCATIONS,
        isPremium = true
    ),
    ClassicServerItem(
        id = "gb_london",
        country = "Reino Unido",
        city = "London",
        flagCode = "GB",
        tab = ServerListTab.LOCATIONS,
        isFree = true,
        signalBars = 3
    ),
    ClassicServerItem(
        id = "de_frankfurt",
        country = "Alemanha",
        city = "Frankfurt am Main",
        flagCode = "DE",
        tab = ServerListTab.LOCATIONS,
        isFree = true,
        signalBars = 3
    ),
    ClassicServerItem(
        id = "ca_toronto",
        country = "Canadá",
        city = "Toronto",
        flagCode = "CA",
        tab = ServerListTab.LOCATIONS,
        isFree = true,
        signalBars = 4
    )
)

val ClassicAllLocationGroups: List<Pair<String, List<ClassicServerItem>>> = listOf(
    "América do Norte" to listOf(
        ClassicServerItem(
            id = "grp_ca",
            country = "Canadá (2)",
            city = "",
            flagCode = "CA",
            tab = ServerListTab.LOCATIONS,
            region = "América do Norte",
            cities = listOf(
                ClassicServerItem("ca_node_toronto", "Canadá", "Toronto", "CA", ServerListTab.LOCATIONS, isFree = true, signalBars = 4),
                ClassicServerItem("ca_node_montreal", "Canadá", "Montreal", "CA", ServerListTab.LOCATIONS, isPremium = true, signalBars = 4)
            )
        ),
        ClassicServerItem(
            id = "grp_cr",
            country = "Costa Rica (1)",
            city = "",
            flagCode = "CR",
            tab = ServerListTab.LOCATIONS,
            region = "América do Norte",
            cities = listOf(
                ClassicServerItem("cr_sanjose", "Costa Rica", "San José", "CR", ServerListTab.LOCATIONS, isPremium = true, signalBars = 3)
            )
        ),
        ClassicServerItem(
            id = "grp_us",
            country = "Estados Unidos (4)",
            city = "",
            flagCode = "US",
            tab = ServerListTab.LOCATIONS,
            region = "América do Norte",
            cities = listOf(
                ClassicServerItem("us_ny", "Estados Unidos", "New York", "US", ServerListTab.LOCATIONS, isFree = true, signalBars = 4),
                ClassicServerItem("us_miami", "Estados Unidos", "Miami", "US", ServerListTab.LOCATIONS, isFree = true, signalBars = 4),
                ClassicServerItem("us_dallas", "Estados Unidos", "Dallas", "US", ServerListTab.LOCATIONS, isPremium = true, signalBars = 3),
                ClassicServerItem("us_la", "Estados Unidos", "Los Angeles", "US", ServerListTab.LOCATIONS, isPremium = true, signalBars = 3)
            )
        )
    ),
    "Europa" to listOf(
        ClassicServerItem(
            id = "grp_fr",
            country = "França (2)",
            city = "",
            flagCode = "FR",
            tab = ServerListTab.LOCATIONS,
            region = "Europa",
            cities = listOf(
                ClassicServerItem("fr_paris", "França", "Paris", "FR", ServerListTab.LOCATIONS, isFree = true, signalBars = 4),
                ClassicServerItem("fr_marseille", "França", "Marseille", "FR", ServerListTab.LOCATIONS, isPremium = true, signalBars = 3)
            )
        ),
        ClassicServerItem(
            id = "grp_es",
            country = "Espanha (1)",
            city = "",
            flagCode = "ES",
            tab = ServerListTab.LOCATIONS,
            region = "Europa",
            cities = listOf(
                ClassicServerItem("es_madrid", "Espanha", "Madrid", "ES", ServerListTab.LOCATIONS, isPremium = true, signalBars = 4)
            )
        ),
        ClassicServerItem(
            id = "grp_nl",
            country = "Países Baixos (2)",
            city = "",
            flagCode = "NL",
            tab = ServerListTab.LOCATIONS,
            region = "Europa",
            cities = listOf(
                ClassicServerItem("nl_amsterdam", "Países Baixos", "Amsterdam", "NL", ServerListTab.LOCATIONS, isFree = true, signalBars = 4),
                ClassicServerItem("nl_rotterdam", "Países Baixos", "Rotterdam", "NL", ServerListTab.LOCATIONS, isPremium = true, signalBars = 3)
            )
        )
    ),
    "América do Sul" to listOf(
        ClassicServerItem(
            id = "grp_br",
            country = "Brasil (2)",
            city = "",
            flagCode = "BR",
            tab = ServerListTab.LOCATIONS,
            region = "América do Sul",
            cities = listOf(
                ClassicServerItem("br_sp", "Brasil", "São Paulo", "BR", ServerListTab.LOCATIONS, isFree = true, signalBars = 4),
                ClassicServerItem("br_rj", "Brasil", "Rio de Janeiro", "BR", ServerListTab.LOCATIONS, isPremium = true, signalBars = 4)
            )
        ),
        ClassicServerItem(
            id = "grp_ar",
            country = "Argentina (1)",
            city = "",
            flagCode = "AR",
            tab = ServerListTab.LOCATIONS,
            region = "América do Sul",
            cities = listOf(
                ClassicServerItem("ar_ba", "Argentina", "Buenos Aires", "AR", ServerListTab.LOCATIONS, isPremium = true, signalBars = 3)
            )
        )
    )
)

val ClassicStreamingServers: List<ClassicServerItem> = listOf(
    ClassicServerItem("st_us_fl", "Estados Unidos", "Streaming HD • Miami", "US", ServerListTab.STREAMING, isPremium = true, signalBars = 4),
    ClassicServerItem("st_br_sp", "Brasil", "Streaming BR • São Paulo", "BR", ServerListTab.STREAMING, isPremium = true, signalBars = 4),
    ClassicServerItem("st_gb_ld", "Reino Unido", "Streaming UK • London", "GB", ServerListTab.STREAMING, isPremium = true, signalBars = 3),
    ClassicServerItem("st_jp_ty", "Japão", "Anime & Mídia • Tokyo", "JP", ServerListTab.STREAMING, isPremium = true, signalBars = 3),
    ClassicServerItem("st_de_fr", "Alemanha", "Esportes EU • Frankfurt", "DE", ServerListTab.STREAMING, isPremium = true, signalBars = 4)
)

val ClassicMultiHopServers: List<ClassicServerItem> = listOf(
    ClassicServerItem("mh_nl_de", "Países Baixos → Alemanha", "Duplo salto rápido", "NL", ServerListTab.MULTIHOP, isPremium = true, signalBars = 4),
    ClassicServerItem("mh_us_ca", "Estados Unidos → Canadá", "Rota Américas", "US", ServerListTab.MULTIHOP, isPremium = true, signalBars = 4),
    ClassicServerItem("mh_fr_it", "França → Itália", "Rota Europa Sul", "FR", ServerListTab.MULTIHOP, isPremium = true, signalBars = 3),
    ClassicServerItem("mh_br_ar", "Brasil → Argentina", "Rota Cone Sul", "BR", ServerListTab.MULTIHOP, isPremium = true, signalBars = 4),
    ClassicServerItem("mh_gb_es", "Reino Unido → Espanha", "Duplo salto Atlântico", "GB", ServerListTab.MULTIHOP, isPremium = true, signalBars = 3)
)

val ClassicStaticIpServers: List<ClassicServerItem> = listOf(
    ClassicServerItem("ip_us_ny", "Estados Unidos", "IP Estático #01 • New York", "US", ServerListTab.STATIC_IP, isPremium = true, signalBars = 4),
    ClassicServerItem("ip_br_sp", "Brasil", "IP Estático #02 • São Paulo", "BR", ServerListTab.STATIC_IP, isPremium = true, signalBars = 4),
    ClassicServerItem("ip_de_fr", "Alemanha", "IP Estático #03 • Frankfurt", "DE", ServerListTab.STATIC_IP, isPremium = true, signalBars = 4),
    ClassicServerItem("ip_gb_ld", "Reino Unido", "IP Estático #04 • London", "GB", ServerListTab.STATIC_IP, isPremium = true, signalBars = 3)
)

fun findClassicServerById(id: String): ClassicServerItem {
    val allFlat = buildList {
        addAll(ClassicQuickServers)
        ClassicAllLocationGroups.forEach { (_, groups) ->
            groups.forEach { g ->
                add(g)
                addAll(g.cities)
            }
        }
        addAll(ClassicStreamingServers)
        addAll(ClassicMultiHopServers)
        addAll(ClassicStaticIpServers)
    }
    return allFlat.firstOrNull { it.id == id } ?: ClassicQuickServers.first()
}

fun pickRandomClassicServer(): ClassicServerItem {
    val pool = buildList {
        addAll(ClassicQuickServers.filter { !it.isAuto && it.isFree })
        ClassicAllLocationGroups.forEach { (_, groups) ->
            groups.forEach { g ->
                addAll(g.cities.filter { it.isFree })
            }
        }
    }.distinctBy { it.id }
    return pool.randomOrNull() ?: ClassicQuickServers.first { !it.isAuto }
}

fun formatClassicServerChipLabel(item: ClassicServerItem): String {
    if (item.isAuto) return "Servidor mais rápido"
    val cleanCity = item.city
        .substringAfter("• ")
        .trim()
        .ifEmpty { item.country }
    val code = item.flagCode.takeIf { it.length == 2 && it != "AUTO" }
    return if (code != null && !cleanCity.contains("($code)")) "$cleanCity ($code)" else cleanCity
}

@Composable
fun ClassicServerListScreen(
    selectedServerId: String,
    favoriteServerIds: List<String>,
    onSelectServer: (ClassicServerItem) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(ServerListTab.LOCATIONS) }
    var searchVisible by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showOverflow by remember { mutableStateOf(false) }
    val expandedGroups = remember { mutableStateMapOf<String, Boolean>() }

    BackHandler {
        if (searchVisible) {
            searchVisible = false
            searchQuery = ""
        } else {
            onClose()
        }
    }

    val normalizedQuery = searchQuery.trim().lowercase()

    fun matchesQuery(item: ClassicServerItem): Boolean {
        if (normalizedQuery.isEmpty()) return true
        return item.country.lowercase().contains(normalizedQuery) ||
            item.city.lowercase().contains(normalizedQuery) ||
            (item.region?.lowercase()?.contains(normalizedQuery) == true)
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
                .background(ServerOrange)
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
                    modifier = Modifier.testTag("classic_server_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }

                Text(
                    text = stringResource(R.string.classic_server_location_title),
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
                    modifier = Modifier.testTag("classic_server_search_toggle")
                ) {
                    Icon(
                        imageVector = if (searchVisible) Icons.Outlined.Close else Icons.Outlined.Search,
                        contentDescription = "Buscar servidor",
                        tint = Color.White
                    )
                }

                Box {
                    IconButton(
                        onClick = { showOverflow = true },
                        modifier = Modifier.testTag("classic_server_overflow_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = "Mais opções",
                            tint = Color.White
                        )
                    }
                    DropdownMenu(
                        expanded = showOverflow,
                        onDismissRequest = { showOverflow = false },
                        containerColor = Color.White
                    ) {
                        DropdownMenuItem(
                            text = { Text("Selecionar automático", color = ServerInk) },
                            onClick = {
                                showOverflow = false
                                onSelectServer(ClassicQuickServers.first())
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Voltar ao início", color = ServerInk) },
                            onClick = {
                                showOverflow = false
                                onClose()
                            }
                        )
                    }
                }
            }

            AnimatedVisibility(visible = searchVisible) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "Buscar país ou cidade...",
                            color = ServerMuted,
                            fontSize = 14.sp
                        )
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = ServerInk,
                        unfocusedTextColor = ServerInk
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .testTag("classic_server_search_input")
                )
            }
        }

        // White Tab Bar: Locais | Streaming | MultiHop | IP Estático
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                ServerListTab.entries.forEach { tab ->
                    val isSelected = tab == activeTab
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .clickable { activeTab = tab }
                            .testTag("classic_server_tab_${tab.name.lowercase()}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.sp
                            ),
                            color = if (isSelected) ServerOrange else ServerMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isSelected) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth(0.72f)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                    .background(ServerOrange)
                            )
                        }
                    }
                }
            }
        }

        // Main list content
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(Color.White)
                .navigationBarsPadding(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            when (activeTab) {
                ServerListTab.LOCATIONS -> {
                    val quickFiltered = ClassicQuickServers.filter(::matchesQuery)
                    if (quickFiltered.isNotEmpty()) {
                        item(key = "header_quick") {
                            SectionHeader("Servidores rápidos")
                        }
                        items(quickFiltered, key = { it.id }) { item ->
                            ServerLocationRow(
                                item = item,
                                isSelected = selectedServerId == item.id,
                                isFavorite = favoriteServerIds.contains(item.id),
                                onSelect = { onSelectServer(item) },
                                onToggleFavorite = { onToggleFavorite(item.id) }
                            )
                            HorizontalDivider(
                                color = ServerDivider,
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }

                    // Thin spacer band between "Servidores rápidos" and "Todas as localizações"
                    item(key = "section_gap") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .background(ServerBgGray)
                        )
                    }

                    val filteredGroups = ClassicAllLocationGroups.mapNotNull { (region, groups) ->
                        val matching = groups.filter { g ->
                            matchesQuery(g) || g.cities.any(::matchesQuery)
                        }
                        if (matching.isEmpty()) null else region to matching
                    }

                    if (filteredGroups.isNotEmpty()) {
                        item(key = "header_all") {
                            SectionHeader("Todas as localizações")
                        }
                        filteredGroups.forEach { (region, groups) ->
                            item(key = "region_$region") {
                                Text(
                                    text = region,
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 13.sp
                                    ),
                                    color = ServerMuted,
                                    modifier = Modifier.padding(
                                        start = 18.dp,
                                        end = 18.dp,
                                        top = 12.dp,
                                        bottom = 4.dp
                                    )
                                )
                            }
                            groups.forEach { group ->
                                val isExpanded = expandedGroups[group.id] == true ||
                                    (normalizedQuery.isNotEmpty() && group.cities.any(::matchesQuery))
                                val groupHasSelectedCity = group.cities.any { it.id == selectedServerId }
                                item(key = group.id) {
                                    CountryGroupRow(
                                        item = group,
                                        isExpanded = isExpanded,
                                        isSelected = selectedServerId == group.id || groupHasSelectedCity,
                                        isFavorite = favoriteServerIds.contains(group.id),
                                        onClick = {
                                            if (group.cities.isEmpty()) {
                                                onSelectServer(group)
                                            } else {
                                                expandedGroups[group.id] = !isExpanded
                                            }
                                        },
                                        onToggleFavorite = { onToggleFavorite(group.id) }
                                    )
                                    HorizontalDivider(
                                        color = ServerDivider,
                                        thickness = 0.8.dp,
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                                if (isExpanded) {
                                    items(group.cities.filter(::matchesQuery), key = { it.id }) { city ->
                                        ServerLocationRow(
                                            item = city,
                                            isSelected = selectedServerId == city.id,
                                            isFavorite = favoriteServerIds.contains(city.id),
                                            indented = true,
                                            onSelect = { onSelectServer(city) },
                                            onToggleFavorite = { onToggleFavorite(city.id) }
                                        )
                                        HorizontalDivider(
                                            color = ServerDivider,
                                            thickness = 0.6.dp,
                                            modifier = Modifier.padding(start = 52.dp, end = 16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else if (quickFiltered.isEmpty()) {
                        item(key = "empty_search") {
                            EmptyServerSearchState()
                        }
                    }
                }

                ServerListTab.STREAMING -> {
                    val itemsList = ClassicStreamingServers.filter(::matchesQuery)
                    item(key = "header_streaming") {
                        SpecialTabBanner(
                            title = "Servidores de Streaming",
                            subtitle = "Rotas otimizadas para vídeo e mídia",
                            icon = { Icon(Icons.Outlined.LiveTv, contentDescription = null, tint = ServerOrange, modifier = Modifier.size(22.dp)) }
                        )
                    }
                    if (itemsList.isEmpty()) {
                        item(key = "empty_streaming") { EmptyServerSearchState() }
                    } else {
                        items(itemsList, key = { it.id }) { item ->
                            ServerLocationRow(
                                item = item,
                                isSelected = selectedServerId == item.id,
                                isFavorite = favoriteServerIds.contains(item.id),
                                onSelect = { onSelectServer(item) },
                                onToggleFavorite = { onToggleFavorite(item.id) }
                            )
                            HorizontalDivider(
                                color = ServerDivider,
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                ServerListTab.MULTIHOP -> {
                    val itemsList = ClassicMultiHopServers.filter(::matchesQuery)
                    item(key = "header_multihop") {
                        SpecialTabBanner(
                            title = "Servidores MultiHop",
                            subtitle = "Roteamento em duplo salto (demonstração local)",
                            icon = { Icon(Icons.Outlined.Route, contentDescription = null, tint = ServerOrange, modifier = Modifier.size(22.dp)) }
                        )
                    }
                    if (itemsList.isEmpty()) {
                        item(key = "empty_multihop") { EmptyServerSearchState() }
                    } else {
                        items(itemsList, key = { it.id }) { item ->
                            ServerLocationRow(
                                item = item,
                                isSelected = selectedServerId == item.id,
                                isFavorite = favoriteServerIds.contains(item.id),
                                onSelect = { onSelectServer(item) },
                                onToggleFavorite = { onToggleFavorite(item.id) }
                            )
                            HorizontalDivider(
                                color = ServerDivider,
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }

                ServerListTab.STATIC_IP -> {
                    val itemsList = ClassicStaticIpServers.filter(::matchesQuery)
                    item(key = "header_static_ip") {
                        SpecialTabBanner(
                            title = "Servidores com IP Estático",
                            subtitle = "Endereços dedicados (demonstração local)",
                            icon = { Icon(Icons.Outlined.VpnKey, contentDescription = null, tint = ServerOrange, modifier = Modifier.size(22.dp)) }
                        )
                    }
                    if (itemsList.isEmpty()) {
                        item(key = "empty_static") { EmptyServerSearchState() }
                    } else {
                        items(itemsList, key = { it.id }) { item ->
                            ServerLocationRow(
                                item = item,
                                isSelected = selectedServerId == item.id,
                                isFavorite = favoriteServerIds.contains(item.id),
                                onSelect = { onSelectServer(item) },
                                onToggleFavorite = { onToggleFavorite(item.id) }
                            )
                            HorizontalDivider(
                                color = ServerDivider,
                                thickness = 0.8.dp,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium.copy(
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        ),
        color = ServerInk,
        modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 8.dp)
    )
}

@Composable
private fun SpecialTabBanner(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(ServerBgGray)
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(ServerOrange.copy(alpha = 0.12f))
        ) {
            icon()
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = ServerInk
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = ServerMuted
            )
        }
    }
}

@Composable
private fun EmptyServerSearchState() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp)
    ) {
        Icon(
            imageVector = Icons.Outlined.Public,
            contentDescription = null,
            tint = ServerMuted,
            modifier = Modifier.size(42.dp)
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Nenhum servidor encontrado",
            style = MaterialTheme.typography.bodyMedium,
            color = ServerMuted
        )
    }
}

@Composable
private fun ServerLocationRow(
    item: ClassicServerItem,
    isSelected: Boolean,
    isFavorite: Boolean,
    indented: Boolean = false,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(
                start = if (indented) 44.dp else 18.dp,
                end = 8.dp,
                top = 8.dp,
                bottom = 8.dp
            )
            .testTag("classic_server_row_${item.id}")
    ) {
        if (item.isAuto) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(ServerIndigo)
            ) {
                Icon(
                    imageVector = Icons.Filled.Bolt,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        } else {
            CircularFlagBadge(flagCode = item.flagCode, sizeDp = 30)
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            if (item.isAuto) {
                Text(
                    text = item.country,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp
                    ),
                    color = ServerInk,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.country,
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
                        color = ServerMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (item.isFree) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "FREE",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = ServerOrange
                        )
                    }
                }
                if (item.city.isNotEmpty()) {
                    Text(
                        text = item.city,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp
                        ),
                        color = ServerInk,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        if (isSelected) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(ServerOrange)
            ) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Selecionado",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        } else if (item.isPremium) {
            ClassicCrownIcon(
                color = ServerGold,
                filled = true,
                size = 20.dp,
                modifier = Modifier.padding(end = 6.dp)
            )
        } else if (item.isFree && !item.isAuto) {
            SignalBarsIcon(
                bars = item.signalBars,
                modifier = Modifier.padding(end = 6.dp)
            )
        }

        if (!item.isAuto) {
            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("classic_server_fav_${item.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = if (isFavorite) "Remover favorito" else "Favoritar servidor",
                    tint = if (isFavorite) ServerGold else Color(0xFFB5BAC5),
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            Spacer(modifier = Modifier.width(8.dp))
        }
    }
}

@Composable
private fun CountryGroupRow(
    item: ClassicServerItem,
    isExpanded: Boolean,
    isSelected: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 18.dp, end = 8.dp, top = 8.dp, bottom = 8.dp)
            .testTag("classic_server_group_${item.id}")
    ) {
        CircularFlagBadge(flagCode = item.flagCode, sizeDp = 30)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = item.country,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 15.sp
            ),
            color = if (isSelected) ServerOrange else ServerInk,
            modifier = Modifier.weight(1f)
        )
        Icon(
            imageVector = if (isExpanded) Icons.Filled.KeyboardArrowDown else Icons.AutoMirrored.Outlined.KeyboardArrowRight,
            contentDescription = if (isExpanded) "Recolher" else "Expandir",
            tint = Color(0xFFB5BAC5),
            modifier = Modifier
                .padding(end = 4.dp)
                .size(22.dp)
        )
        IconButton(
            onClick = onToggleFavorite,
            modifier = Modifier.testTag("classic_server_fav_${item.id}")
        ) {
            Icon(
                imageVector = if (isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = if (isFavorite) "Remover favorito" else "Favoritar país",
                tint = if (isFavorite) ServerGold else Color(0xFFB5BAC5),
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

@Composable
private fun SignalBarsIcon(bars: Int, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(width = 18.dp, height = 16.dp)) {
        val barWidth = 2.6.dp.toPx()
        val gap = 1.8.dp.toPx()
        val heights = listOf(0.32f, 0.54f, 0.76f, 1.0f)
        heights.forEachIndexed { idx, frac ->
            val h = size.height * frac
            val x = idx * (barWidth + gap)
            drawLine(
                color = if (idx < bars) ServerGreen else Color(0xFFD6DAE2),
                start = Offset(x + barWidth / 2f, size.height),
                end = Offset(x + barWidth / 2f, size.height - h),
                strokeWidth = barWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun CircularFlagBadge(flagCode: String, sizeDp: Int) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .border(0.6.dp, Color(0xFFE5E7EB), CircleShape)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (flagCode) {
                "LY" -> {
                    drawRect(Color(0xFFE70013), Offset.Zero, Size(w, h * 0.28f))
                    drawRect(Color(0xFF111111), Offset(0f, h * 0.28f), Size(w, h * 0.44f))
                    drawRect(Color(0xFF239E46), Offset(0f, h * 0.72f), Size(w, h * 0.28f))
                    drawCircle(Color.White, radius = w * 0.14f, center = Offset(w * 0.48f, h * 0.5f))
                    drawCircle(Color(0xFF111111), radius = w * 0.115f, center = Offset(w * 0.52f, h * 0.5f))
                    drawCircle(Color.White, radius = w * 0.04f, center = Offset(w * 0.62f, h * 0.5f))
                }
                "RO" -> {
                    drawRect(Color(0xFF002B7F), Offset.Zero, Size(w / 3f, h))
                    drawRect(Color(0xFFFCD116), Offset(w / 3f, 0f), Size(w / 3f, h))
                    drawRect(Color(0xFFCE1126), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                }
                "IT" -> {
                    drawRect(Color(0xFF009246), Offset.Zero, Size(w / 3f, h))
                    drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                    drawRect(Color(0xFFCE2B37), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                }
                "FR" -> {
                    drawRect(Color(0xFF0055A4), Offset.Zero, Size(w / 3f, h))
                    drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                    drawRect(Color(0xFFEF4135), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                }
                "DE" -> {
                    drawRect(Color(0xFF111111), Offset.Zero, Size(w, h / 3f))
                    drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                    drawRect(Color(0xFFFFCE00), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                }
                "NL" -> {
                    drawRect(Color(0xFFAE1C28), Offset.Zero, Size(w, h / 3f))
                    drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                    drawRect(Color(0xFF21468B), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                }
                "ES" -> {
                    drawRect(Color(0xFFAA151B), Offset.Zero, Size(w, h * 0.25f))
                    drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(w, h * 0.5f))
                    drawRect(Color(0xFFAA151B), Offset(0f, h * 0.75f), Size(w, h * 0.25f))
                }
                "CR" -> {
                    drawRect(Color(0xFF002B7F), Offset.Zero, Size(w, h * 0.18f))
                    drawRect(Color.White, Offset(0f, h * 0.18f), Size(w, h * 0.16f))
                    drawRect(Color(0xFFCE1126), Offset(0f, h * 0.34f), Size(w, h * 0.32f))
                    drawRect(Color.White, Offset(0f, h * 0.66f), Size(w, h * 0.16f))
                    drawRect(Color(0xFF002B7F), Offset(0f, h * 0.82f), Size(w, h * 0.18f))
                }
                "AR" -> {
                    drawRect(Color(0xFF74ACDF), Offset.Zero, Size(w, h / 3f))
                    drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                    drawRect(Color(0xFF74ACDF), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                    drawCircle(Color(0xFFF6B40E), radius = w * 0.11f, center = Offset(w * 0.5f, h * 0.5f))
                }
                "BR" -> {
                    drawRect(Color(0xFF009B3A), Offset.Zero, Size(w, h))
                    val diamond = Path().apply {
                        moveTo(w * 0.5f, h * 0.16f)
                        lineTo(w * 0.86f, h * 0.5f)
                        lineTo(w * 0.5f, h * 0.84f)
                        lineTo(w * 0.14f, h * 0.5f)
                        close()
                    }
                    drawPath(diamond, Color(0xFFFEDF00))
                    drawCircle(Color(0xFF002776), radius = w * 0.19f, center = Offset(w * 0.5f, h * 0.5f))
                }
                "CA" -> {
                    drawRect(Color(0xFFFF0000), Offset.Zero, Size(w * 0.25f, h))
                    drawRect(Color.White, Offset(w * 0.25f, 0f), Size(w * 0.5f, h))
                    drawRect(Color(0xFFFF0000), Offset(w * 0.75f, 0f), Size(w * 0.25f, h))
                    val leaf = Path().apply {
                        moveTo(w * 0.5f, h * 0.25f)
                        lineTo(w * 0.62f, h * 0.52f)
                        lineTo(w * 0.70f, h * 0.48f)
                        lineTo(w * 0.58f, h * 0.64f)
                        lineTo(w * 0.53f, h * 0.64f)
                        lineTo(w * 0.53f, h * 0.76f)
                        lineTo(w * 0.47f, h * 0.76f)
                        lineTo(w * 0.47f, h * 0.64f)
                        lineTo(w * 0.42f, h * 0.64f)
                        lineTo(w * 0.30f, h * 0.48f)
                        lineTo(w * 0.38f, h * 0.52f)
                        close()
                    }
                    drawPath(leaf, Color(0xFFFF0000))
                }
                "GB" -> {
                    drawRect(Color(0xFF012169), Offset.Zero, Size(w, h))
                    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.18f)
                    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.18f)
                    drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = w * 0.08f)
                    drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = w * 0.08f)
                    drawRect(Color.White, Offset(0f, h * 0.36f), Size(w, h * 0.28f))
                    drawRect(Color.White, Offset(w * 0.36f, 0f), Size(w * 0.28f, h))
                    drawRect(Color(0xFFC8102E), Offset(0f, h * 0.42f), Size(w, h * 0.16f))
                    drawRect(Color(0xFFC8102E), Offset(w * 0.42f, 0f), Size(w * 0.16f, h))
                }
                "US" -> {
                    val stripeCount = 7
                    val stripeH = h / stripeCount
                    for (i in 0 until stripeCount) {
                        drawRect(
                            color = if (i % 2 == 0) Color(0xFFB22234) else Color.White,
                            topLeft = Offset(0f, i * stripeH),
                            size = Size(w, stripeH)
                        )
                    }
                    drawRect(Color(0xFF3C3B6E), Offset.Zero, Size(w * 0.5f, h * 0.54f))
                    val starOffsets = listOf(
                        Offset(w * 0.14f, h * 0.16f),
                        Offset(w * 0.32f, h * 0.16f),
                        Offset(w * 0.23f, h * 0.28f),
                        Offset(w * 0.14f, h * 0.40f),
                        Offset(w * 0.32f, h * 0.40f)
                    )
                    starOffsets.forEach { pt ->
                        drawCircle(Color.White, radius = w * 0.032f, center = pt)
                    }
                }
                "JP" -> {
                    drawRect(Color.White, Offset.Zero, Size(w, h))
                    drawCircle(Color(0xFFBC002D), radius = w * 0.26f, center = Offset(w * 0.5f, h * 0.5f))
                }
                else -> {
                    drawCircle(ServerIndigo, radius = w / 2f)
                    drawCircle(Color.White, radius = w * 0.28f, style = Stroke(width = 2.dp.toPx()))
                }
            }
        }
    }
}
