package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetitionType
import com.example.data.model.PlayerEntity
import com.example.data.model.PositionGroup
import com.example.engine.AwardsCalculator
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.MetricTile
import com.example.ui.components.PitchCard
import com.example.ui.components.PositionCodeChip
import com.example.ui.components.RatingPill
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ClubSquadScreen(
    state: FootballUiState,
    clubId: String,
    allowClubPicker: Boolean,
    onSelectClub: (String) -> Unit,
    onOpenPlayer: (String) -> Unit
) {
    val activeClub = state.clubsById[clubId] ?: state.clubsById["chelsea"]
    var tierFilter by remember { mutableStateOf("PL") }
    var search by remember { mutableStateOf("") }

    val clubsInPicker = remember(state.clubs, tierFilter) {
        when (tierFilter) {
            "PL" -> state.clubs.filter { it.inPremierLeague }
            "UCL" -> state.clubs.filter { it.inChampionsLeague }
            "EUROPE" -> state.clubs.filter { it.domesticTier == "EUROPE" }
            else -> state.clubs.filter { it.domesticTier == "CHAMP" }
        }.sortedBy { it.name }
    }

    val squad = remember(state.players, activeClub?.id, search) {
        state.players
            .filter { it.clubId == activeClub?.id }
            .filter { search.isBlank() || it.fullName.contains(search, ignoreCase = true) }
            .sortedWith(compareBy({ it.position.group.ordinal }, { -it.overall }))
    }

    val grouped = remember(squad) { squad.groupBy { it.position.group } }
    val statsByPlayer = remember(state.allCompPlayerStats) { state.allCompPlayerStats.associateBy { it.playerId } }

    Column(modifier = Modifier.fillMaxSize()) {
        if (allowClubPicker) {
            Surface(color = PitchSurfaceVariant, border = BorderStroke(0.5.dp, PitchBorder)) {
                Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("PL" to "Premier League", "UCL" to "Champions League", "EUROPE" to "European", "CHAMP" to "Championship").forEach { (k, label) ->
                            FilterChip(
                                selected = tierFilter == k,
                                onClick = { tierFilter = k },
                                label = { Text(label) },
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldContainer, selectedLabelColor = OnEmeraldContainer)
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        clubsInPicker.forEach { c ->
                            FilterChip(
                                selected = activeClub?.id == c.id,
                                onClick = { onSelectClub(c.id) },
                                label = { Text(c.name) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (c.id == "chelsea") ChelseaBlueContainer else EmeraldContainer,
                                    selectedLabelColor = if (c.id == "chelsea") ChelseaBlue else OnEmeraldContainer
                                )
                            )
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (activeClub != null) {
                item {
                    PitchCard(accentBorder = if (activeClub.id == "chelsea") ChelseaBlue else null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = if (activeClub.id == "chelsea") "USER-CONTROLLED CLUB" else "AI-CONTROLLED CLUB",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (activeClub.id == "chelsea") ChelseaBlue else EmeraldPrimary
                                )
                                Text(activeClub.name, style = MaterialTheme.typography.displaySmall.copy(fontFamily = DisplayFontFamily), color = TextPrimary)
                                Text("${activeClub.country} • ${squad.size} players • No shirt numbers", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            RatingPill(activeClub.reputation)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatBadge("ATT ${activeClub.attackStrength}", EmeraldContainer, OnEmeraldContainer)
                            StatBadge("MID ${activeClub.midfieldStrength}", ChelseaBlueContainer, ChelseaBlue)
                            StatBadge("DEF ${activeClub.defenseStrength}", PitchSurface, TextSecondary)
                        }
                        Spacer(Modifier.height(8.dp))
                        val updatedDate = if (activeClub.lastUpdatedAt > 0L) {
                            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(activeClub.lastUpdatedAt))
                        } else "2026-12-19"
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatBadge(
                                text = if (activeClub.squadComplete) "COMPLETE SQUAD" else "INCOMPLETE SQUAD",
                                containerColor = if (activeClub.squadComplete) EmeraldContainer else TrophyGoldContainer,
                                contentColor = if (activeClub.squadComplete) OnEmeraldContainer else TrophyGold
                            )
                            Text(
                                text = "${activeClub.dataSource.take(24)} • $updatedDate",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    placeholder = { Text("Filter squad by player name…") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (squad.isEmpty()) {
                item {
                    EmptyStatePanel("No players found", "Try clearing your search filter.", Icons.Outlined.Groups)
                }
            } else {
                PositionGroup.entries.forEach { group ->
                    val list = grouped[group].orEmpty()
                    if (list.isNotEmpty()) {
                        item(key = "grp_${group.name}") {
                            SectionHeader(title = group.label, subtitle = "${list.size} players")
                        }
                        items(list, key = { it.id }) { player ->
                            val st = statsByPlayer[player.id]
                            PlayerSquadRow(
                                player = player,
                                goals = st?.goals ?: 0,
                                assists = st?.assists ?: 0,
                                motm = st?.motmCount ?: 0,
                                onClick = { onOpenPlayer(player.id) }
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun PlayerSquadRow(
    player: PlayerEntity,
    goals: Int,
    assists: Int,
    motm: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.small,
        color = PitchSurface,
        border = BorderStroke(1.dp, PitchBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            PositionCodeChip(player.position.code)
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = player.fullName,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildString {
                        append(player.position.label)
                        if (goals > 0 || assists > 0 || motm > 0) {
                            append(" • ${goals}G ${assists}A")
                            if (motm > 0) append(" • ${motm} MOTM")
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1
                )
            }
            Text(
                text = "F${player.form}",
                fontFamily = MonoFontFamily,
                fontSize = 11.sp,
                color = if (player.form >= 80) EmeraldPrimary else TextMuted
            )
            RatingPill(player.overall)
        }
    }
}

@Composable
fun PlayerProfilesScreen(
    state: FootballUiState,
    selectedPlayerId: String?,
    onSelectPlayer: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val activePlayer = selectedPlayerId?.let { state.playersById[it] } ?: state.players.find { it.fullName == "Cole Palmer" } ?: state.players.firstOrNull()

    val searchMatches = remember(state.players, query) {
        if (query.isBlank()) emptyList()
        else state.players.filter { it.fullName.contains(query, ignoreCase = true) }.take(20)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search any real player (e.g. Haaland, Enzo, Palmer)…") },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = TextMuted) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (searchMatches.isNotEmpty()) {
            items(searchMatches, key = { "srch_${it.id}" }) { p ->
                val club = state.clubsById[p.clubId]?.name ?: p.clubId
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable {
                        onSelectPlayer(p.id)
                        query = ""
                    },
                    shape = MaterialTheme.shapes.small,
                    color = PitchSurfaceVariant,
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PositionCodeChip(p.position.code)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(p.fullName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            Text(club, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        RatingPill(p.overall)
                    }
                }
            }
        }

        if (activePlayer != null) {
            val club = state.clubsById[activePlayer.clubId]
            val allStat = state.allCompPlayerStats.find { it.playerId == activePlayer.id }

            item {
                PitchCard(accentBorder = if (activePlayer.clubId == "chelsea") ChelseaBlue else EmeraldPrimary) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PositionCodeChip(activePlayer.position.code)
                                Text(club?.name ?: activePlayer.clubId, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = activePlayer.fullName,
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = DisplayFontFamily),
                                color = TextPrimary
                            )
                            Text(activePlayer.position.label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("OVR", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(
                                text = activePlayer.overall.toString(),
                                style = MaterialTheme.typography.displayMedium.copy(fontFamily = DisplayFontFamily),
                                color = EmeraldPrimary
                            )
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricTile("Goals", "${allStat?.goals ?: 0}", "All Comps", EmeraldPrimary, Modifier.weight(1f))
                    MetricTile("Assists", "${allStat?.assists ?: 0}", "All Comps", ChelseaBlue, Modifier.weight(1f))
                    MetricTile("MOTM", "${allStat?.motmCount ?: 0}", "${allStat?.appearances ?: 0} Apps", TrophyGold, Modifier.weight(1f))
                }
            }

            item {
                PitchCard {
                    Text("PLAYER ATTRIBUTES", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                    Spacer(Modifier.height(10.dp))
                    AttributeBar("Attacking", activePlayer.attacking)
                    AttributeBar("Shooting", activePlayer.shooting)
                    AttributeBar("Passing", activePlayer.passing)
                    AttributeBar("Defending", activePlayer.defending)
                    AttributeBar("Physical", activePlayer.physical)
                    if (activePlayer.position.code == "GK") {
                        AttributeBar("Goalkeeping", activePlayer.goalkeeping)
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatBadge("FORM ${activePlayer.form}", EmeraldContainer, OnEmeraldContainer)
                        StatBadge("FITNESS ${activePlayer.fitness}%", ChelseaBlueContainer, ChelseaBlue)
                    }
                }
            }

            item {
                SectionHeader(title = "Competition Breakdown", subtitle = "Strictly separated totals")
                PitchCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompetitionType.entries.forEach { comp ->
                            val cs = AwardsCalculator.computePlayerStats(
                                state.playerMatchStats, state.playersById, state.clubsById, comp
                            ).find { it.playerId == activePlayer.id }
                            if (cs != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(comp.displayName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text(
                                        text = "${cs.appearances}A • ${cs.goals}G • ${cs.assists}Ast • ${cs.motmCount} MOTM",
                                        fontFamily = MonoFontFamily,
                                        fontSize = 11.sp,
                                        color = OnEmeraldContainer
                                    )
                                }
                            }
                        }
                        if (allStat == null) {
                            Text("No appearances recorded in this season yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun AttributeBar(label: String, value: Int) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Text(value.toString(), fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
        }
        Spacer(Modifier.height(3.dp))
        LinearProgressIndicator(
            progress = { (value / 100f).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
            color = when {
                value >= 86 -> TrophyGold
                value >= 78 -> EmeraldPrimary
                else -> ChelseaBlue
            },
            trackColor = PitchBorder
        )
    }
}
