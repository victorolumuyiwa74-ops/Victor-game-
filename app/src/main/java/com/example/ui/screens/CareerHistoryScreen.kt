package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.backup.CareerBackupManager
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PitchCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun CareerHistoryScreen(state: FootballUiState) {
    if (state.archives.isEmpty()) {
        EmptyStatePanel(
            title = "No archived seasons yet",
            subtitle = "Finish your current season and tap End Season to preserve tables, cup winners, awards, and Chelsea results permanently.",
            icon = Icons.Outlined.AutoStories
        )
        return
    }

    var selectedArchiveLabel by remember(state.archives) { mutableStateOf(state.archives.first().seasonLabel) }
    var tab by remember { mutableStateOf("WINNERS") } // WINNERS, TABLE, AWARDS, CHELSEA, STATS

    val archive = state.archives.find { it.seasonLabel == selectedArchiveLabel } ?: state.archives.first()
    val plTable = remember(archive) { CareerBackupManager.decodeStandings(archive.finalPlTableJson) }
    val awards = remember(archive) { CareerBackupManager.decodeAwards(archive.awardsJson) }
    val chelseaResults = remember(archive) { CareerBackupManager.decodeMatchSummaries(archive.chelseaResultsJson) }
    val topStats = remember(archive) { CareerBackupManager.decodePlayerStats(archive.topStatsJson) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "Career History", subtitle = "${state.archives.size} completed season(s) preserved")
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                state.archives.forEach { a ->
                    FilterChip(
                        selected = archive.seasonLabel == a.seasonLabel,
                        onClick = { selectedArchiveLabel = a.seasonLabel },
                        label = { Text(a.seasonLabel) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = TrophyGoldContainer, selectedLabelColor = TrophyGold)
                    )
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("WINNERS" to "Winners", "TABLE" to "PL Table", "AWARDS" to "Awards", "CHELSEA" to "Chelsea", "STATS" to "Top Stats").forEach { (k, label) ->
                    FilterChip(
                        selected = tab == k,
                        onClick = { tab = k },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldContainer, selectedLabelColor = OnEmeraldContainer)
                    )
                }
            }
        }

        when (tab) {
            "WINNERS" -> {
                item {
                    PitchCard(accentBorder = TrophyGold) {
                        Text("SEASON ${archive.seasonLabel} CHAMPIONS", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                        Spacer(Modifier.height(10.dp))
                        WinnerRow("Premier League", archive.premierLeagueWinnerName)
                        WinnerRow("Champions League", archive.championsLeagueWinnerName ?: "—")
                        WinnerRow("Europa League", archive.europaLeagueWinnerName ?: "—")
                        WinnerRow("Conference League", archive.conferenceLeagueWinnerName ?: "—")
                        WinnerRow("FA Cup", archive.faCupWinnerName ?: "—")
                        WinnerRow("Carabao Cup", archive.carabaoCupWinnerName ?: "—")
                        WinnerRow("Community Shield", archive.communityShieldWinnerName ?: "—")
                    }
                }
                item {
                    PitchCard(accentBorder = ChelseaBlue) {
                        Text("CHELSEA FC FINISH", style = MaterialTheme.typography.labelSmall, color = ChelseaBlue)
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "${archive.chelseaPlPosition}th Place • ${archive.chelseaPlPoints} pts",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary
                        )
                        Text(archive.chelseaRecord, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
            "TABLE" -> {
                items(plTable, key = { "arch_pl_${it.clubId}" }) { row ->
                    PitchCard(accentBorder = if (row.clubId == "chelsea") ChelseaBlue else null) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${row.position}. ${row.clubName}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = if (row.clubId == "chelsea") ChelseaBlue else TextPrimary)
                            Text("${row.won}W ${row.drawn}D ${row.lost}L  GD ${row.goalDifference}  ${row.points} PTS", fontFamily = MonoFontFamily, fontSize = 11.sp, color = EmeraldPrimary)
                        }
                    }
                }
            }
            "AWARDS" -> {
                items(awards, key = { "arch_aw_${it.id}" }) { aw ->
                    PitchCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(aw.awardTypeName.replace("_", " "), style = MaterialTheme.typography.labelSmall, color = TrophyGold)
                                Text(aw.playerName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                Text(aw.clubName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatBadge(aw.primaryValue, TrophyGoldContainer, TrophyGold)
                        }
                    }
                }
            }
            "CHELSEA" -> {
                items(chelseaResults.indices.toList(), key = { "arch_ch_$it" }) { idx ->
                    val m = chelseaResults[idx]
                    PitchCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${m.competitionName} • ${m.stageDetail}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            Text(m.scoreLine, fontFamily = MonoFontFamily, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = EmeraldPrimary)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text("${m.homeClubName} vs ${m.awayClubName}", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        m.motmName?.let { Text("MOTM: $it", style = MaterialTheme.typography.bodySmall, color = TrophyGold) }
                    }
                }
            }
            "STATS" -> {
                items(topStats, key = { "arch_st_${it.playerId}" }) { s ->
                    PitchCard {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(s.playerName, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                                Text(s.clubName, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Text("${s.goals}G ${s.assists}A ${s.motmCount}MOTM", fontFamily = MonoFontFamily, fontSize = 11.sp, color = OnEmeraldContainer)
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun WinnerRow(comp: String, winner: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(comp, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
        Text(winner, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = TextPrimary)
    }
}
