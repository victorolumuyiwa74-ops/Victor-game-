package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppScreen
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.screens.AwardsScreen
import com.example.ui.screens.CareerHistoryScreen
import com.example.ui.screens.CareerSetupScreen
import com.example.ui.screens.ChelseaResultEntrySheet
import com.example.ui.screens.ClubSquadScreen
import com.example.ui.screens.CompetitionsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.FixturesScreen
import com.example.ui.screens.MatchHistoryScreen
import com.example.ui.screens.PlayerProfilesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StandingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.state.FootballViewModel
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonContainer
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class NavTab(
    val screen: AppScreen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    NavTab(AppScreen.DASHBOARD, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard),
    NavTab(AppScreen.FIXTURES, "Fixtures", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    NavTab(AppScreen.STANDINGS, "Standings", Icons.Filled.Leaderboard, Icons.Outlined.Leaderboard),
    NavTab(AppScreen.STATISTICS, "Stats", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavTab(AppScreen.HUB, "Hub", Icons.Filled.GridView, Icons.Outlined.GridView)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FootballUniverseApp(viewModel: FootballViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedPlayerId by viewModel.selectedPlayerId.collectAsStateWithLifecycle()
    val selectedClubId by viewModel.selectedClubId.collectAsStateWithLifecycle()
    val activeEntryFixtureId by viewModel.activeResultEntryFixtureId.collectAsStateWithLifecycle()
    val selectedStatsComp by viewModel.selectedStatsCompetition.collectAsStateWithLifecycle()
    val selectedStandingsComp by viewModel.selectedStandingsCompetition.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Zero-permission Storage Access Framework launchers for local JSON backup/restore
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val json = viewModel.exportBackupJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(json.toByteArray(Charsets.UTF_8))
                        }
                    }
                }
            }
        }
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val json = withContext(Dispatchers.IO) {
                    runCatching {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
                    }.getOrNull()
                }
                if (json != null) viewModel.restoreBackupJson(json)
            }
        }
    }

    if (state.isLoading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(PitchBlack),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = EmeraldPrimary)
                Text("Loading Football Universe…", color = TextSecondary, style = MaterialTheme.typography.bodyMedium)
            }
        }
        return
    }

    if (state.career == null) {
        CareerSetupScreen(
            isBusy = state.isBusy,
            errorMessage = state.errorMessage,
            onStartCareer = { name, season, vol, rot ->
                viewModel.createCareer(name, season, vol, rot)
            }
        )
        return
    }

    // Proper BackHandler for all secondary screens and non-dashboard tabs
    BackHandler(enabled = currentScreen != AppScreen.DASHBOARD) {
        if (!currentScreen.isPrimaryBottomTab) {
            viewModel.navigateTo(AppScreen.HUB)
        } else {
            viewModel.navigateTo(AppScreen.DASHBOARD)
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(PitchBlack)) {
        val useRail = maxWidth >= 640.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = PitchBlack,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = PitchSurface,
                        titleContentColor = TextPrimary
                    ),
                    navigationIcon = {
                        if (!currentScreen.isPrimaryBottomTab) {
                            IconButton(onClick = { viewModel.navigateTo(AppScreen.HUB) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = if (currentScreen == AppScreen.DASHBOARD) "FOOTBALL UNIVERSE" else currentScreen.label.uppercase(),
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = DisplayFontFamily,
                                    letterSpacing = 1.sp
                                ),
                                color = TextPrimary
                            )
                        }
                    },
                    actions = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(end = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Outlined.CloudOff, contentDescription = "Offline mode", tint = EmeraldPrimary, modifier = Modifier.size(16.dp))
                            StatBadge(
                                text = state.career?.currentSeasonLabel ?: "2026/27",
                                containerColor = EmeraldContainer,
                                contentColor = OnEmeraldContainer
                            )
                        }
                    }
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = PitchSurface,
                        tonalElevation = 0.dp,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                    ) {
                        primaryTabs.forEach { tab ->
                            val selected = currentScreen == tab.screen ||
                                (tab.screen == AppScreen.HUB && !currentScreen.isPrimaryBottomTab)
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                modifier = Modifier.testTag("nav_${tab.screen.name.lowercase()}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = PitchBlack,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                if (useRail) {
                    NavigationRail(containerColor = PitchSurface) {
                        Spacer(Modifier.height(12.dp))
                        primaryTabs.forEach { tab ->
                            val selected = currentScreen == tab.screen ||
                                (tab.screen == AppScreen.HUB && !currentScreen.isPrimaryBottomTab)
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(tab.screen) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = PitchBlack,
                                    selectedTextColor = EmeraldPrimary,
                                    indicatorColor = EmeraldPrimary,
                                    unselectedIconColor = TextMuted,
                                    unselectedTextColor = TextMuted
                                )
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                    // Feedback banner
                    val banner = state.errorMessage ?: state.statusBanner
                    val isError = state.errorMessage != null
                    if (banner != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
                            shape = MaterialTheme.shapes.small,
                            color = if (isError) LossCrimsonContainer else EmeraldContainer,
                            border = BorderStroke(1.dp, if (isError) LossCrimson else EmeraldPrimary.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = banner,
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (isError) LossCrimson else OnEmeraldContainer,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { viewModel.clearMessages() }) {
                                    Icon(Icons.Outlined.Close, contentDescription = "Dismiss", tint = if (isError) LossCrimson else OnEmeraldContainer, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }

                    // Screen Host
                    when (currentScreen) {
                        AppScreen.DASHBOARD -> DashboardScreen(
                            state = state,
                            onEnterChelseaResult = { viewModel.openChelseaResultEntry(it) },
                            onSimulateRound = { viewModel.simulateNextAiRound() },
                            onSimToChelsea = { viewModel.simulateUntilNextChelseaMatch() },
                            onEndSeason = { viewModel.endSeason() },
                            onStartNextSeason = { viewModel.startNextSeason() },
                            onNavigate = { viewModel.navigateTo(it) },
                            onOpenPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.FIXTURES -> FixturesScreen(
                            state = state,
                            onEnterChelseaResult = { viewModel.openChelseaResultEntry(it) },
                            onSimulateRound = { viewModel.simulateNextAiRound() },
                            onSimToChelsea = { viewModel.simulateUntilNextChelseaMatch() }
                        )
                        AppScreen.STANDINGS -> StandingsScreen(
                            state = state,
                            selectedComp = selectedStandingsComp,
                            onSelectComp = { viewModel.selectStandingsCompetition(it) },
                            onOpenClub = { viewModel.openClubSquad(it) }
                        )
                        AppScreen.STATISTICS -> StatisticsScreen(
                            state = state,
                            selectedComp = selectedStatsComp,
                            onSelectComp = { viewModel.selectStatsCompetition(it) },
                            onOpenPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.HUB -> HubScreen(
                            onNavigate = { screen ->
                                if (screen == AppScreen.CHELSEA_SQUAD) viewModel.openClubSquad("chelsea")
                                else viewModel.navigateTo(screen)
                            }
                        )
                        AppScreen.COMPETITIONS -> CompetitionsScreen(
                            state = state,
                            onOpenStandings = { comp ->
                                viewModel.selectStandingsCompetition(comp)
                                viewModel.navigateTo(AppScreen.STANDINGS)
                            }
                        )
                        AppScreen.CHELSEA_SQUAD -> ClubSquadScreen(
                            state = state,
                            clubId = "chelsea",
                            allowClubPicker = false,
                            onSelectClub = {},
                            onOpenPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.CLUB_SQUADS -> ClubSquadScreen(
                            state = state,
                            clubId = selectedClubId,
                            allowClubPicker = true,
                            onSelectClub = { viewModel.openClubSquad(it) },
                            onOpenPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.PLAYER_PROFILES -> PlayerProfilesScreen(
                            state = state,
                            selectedPlayerId = selectedPlayerId,
                            onSelectPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.MATCH_HISTORY -> MatchHistoryScreen(
                            state = state,
                            onOpenPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.CAREER_HISTORY -> CareerHistoryScreen(state = state)
                        AppScreen.AWARDS -> AwardsScreen(
                            state = state,
                            onOpenPlayer = { viewModel.openPlayerProfile(it) }
                        )
                        AppScreen.SETTINGS -> SettingsScreen(
                            state = state,
                            onUpdateSettings = { vol, rot -> viewModel.updateSettings(vol, rot) },
                            onRefreshDatabase = { viewModel.refreshDatabaseOnline() },
                            onExportBackup = {
                                val label = (state.career?.currentSeasonLabel ?: "2026_27").replace("/", "_")
                                exportLauncher.launch("football_universe_backup_$label.json")
                            },
                            onImportBackup = {
                                importLauncher.launch(arrayOf("application/json", "*/*"))
                            },
                            onResetCareer = { viewModel.resetCareer() }
                        )
                    }
                }
            }
        }
    }

    // Chelsea Result Entry Modal Sheet
    val entryFx = activeEntryFixtureId?.let { id -> state.fixtures.find { it.id == id } }
    if (entryFx != null && !entryFx.isCompleted) {
        val homeClubName = state.clubsById[entryFx.homeClubId]?.name ?: entryFx.homeClubId
        val awayClubName = state.clubsById[entryFx.awayClubId]?.name ?: entryFx.awayClubId
        val homeSquad = state.players.filter { it.clubId == entryFx.homeClubId }.sortedByDescending { it.overall }
        val awaySquad = state.players.filter { it.clubId == entryFx.awayClubId }.sortedByDescending { it.overall }

        ChelseaResultEntrySheet(
            fixture = entryFx,
            homeClubName = homeClubName,
            awayClubName = awayClubName,
            homeSquad = homeSquad,
            awaySquad = awaySquad,
            onDismiss = { viewModel.closeChelseaResultEntry() },
            onSubmit = { input -> viewModel.submitChelseaResult(input) }
        )
    }
}

private data class HubTileItem(
    val screen: AppScreen,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val isChelsea: Boolean = false,
    val isGold: Boolean = false
)

@Composable
private fun HubScreen(onNavigate: (AppScreen) -> Unit) {
    val items = listOf(
        HubTileItem(AppScreen.COMPETITIONS, "Competitions", "All 7 formats & progress", Icons.Outlined.SportsSoccer),
        HubTileItem(AppScreen.CHELSEA_SQUAD, "Chelsea Squad", "Your locked first team", Icons.Outlined.Shield, isChelsea = true),
        HubTileItem(AppScreen.CLUB_SQUADS, "Club Squads", "PL, UCL, UEL, UECL & EFL", Icons.Outlined.Groups),
        HubTileItem(AppScreen.PLAYER_PROFILES, "Player Profiles", "Search stats & ratings", Icons.Outlined.Person),
        HubTileItem(AppScreen.MATCH_HISTORY, "Match History", "Scores, scorers & MOTM", Icons.Outlined.History),
        HubTileItem(AppScreen.AWARDS, "Awards", "12 season honors & formula", Icons.Outlined.EmojiEvents, isGold = true),
        HubTileItem(AppScreen.CAREER_HISTORY, "Career History", "Archived past seasons", Icons.Outlined.AutoStories, isGold = true),
        HubTileItem(AppScreen.SETTINGS, "Settings", "Offline backup & data notes", Icons.Outlined.Settings)
    )

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        SectionHeader(title = "Universe Hub", subtitle = "All 12 Football Universe modules")
        Spacer(Modifier.height(10.dp))
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items, key = { it.screen.name }) { tile ->
                val accent = when {
                    tile.isChelsea -> ChelseaBlue
                    tile.isGold -> TrophyGold
                    else -> EmeraldPrimary
                }
                val accentBg = when {
                    tile.isChelsea -> ChelseaBlueContainer
                    tile.isGold -> TrophyGold.copy(alpha = 0.14f)
                    else -> EmeraldContainer
                }
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(tile.screen) }
                        .testTag("hub_tile_${tile.screen.name.lowercase()}"),
                    shape = MaterialTheme.shapes.medium,
                    color = PitchSurfaceVariant,
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accentBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(tile.icon, contentDescription = tile.title, tint = accent, modifier = Modifier.size(22.dp))
                        }
                        Column {
                            Text(
                                text = tile.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Text(
                                text = tile.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
