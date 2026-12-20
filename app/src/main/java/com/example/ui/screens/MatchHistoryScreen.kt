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
import androidx.compose.material.icons.outlined.History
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CompetitionBadge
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

@Composable
fun MatchHistoryScreen(
    state: FootballUiState,
    onOpenPlayer: (String) -> Unit
) {
    var chelseaOnly by remember { mutableStateOf(false) }

    val completed = remember(state.fixtures, chelseaOnly) {
        state.fixtures
            .filter { it.isCompleted && (!chelseaOnly || it.isChelseaMatch) }
            .sortedByDescending { it.playedAt ?: it.roundOrder.toLong() }
            .take(100)
    }

    val eventsByFixture = remember(state.events) { state.events.groupBy { it.fixtureId } }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = !chelseaOnly,
                onClick = { chelseaOnly = false },
                label = { Text("All Matches") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldContainer, selectedLabelColor = OnEmeraldContainer)
            )
            FilterChip(
                selected = chelseaOnly,
                onClick = { chelseaOnly = true },
                label = { Text("Chelsea FC Only") },
                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChelseaBlueContainer, selectedLabelColor = ChelseaBlue)
            )
        }

        if (completed.isEmpty()) {
            EmptyStatePanel(
                title = "No completed matches yet",
                subtitle = "Record a Chelsea eFootball result or simulate an AI round to build match history.",
                icon = Icons.Outlined.History
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    SectionHeader(title = "Match History", subtitle = "${completed.size} recorded results")
                }
                items(completed, key = { it.id }) { fx ->
                    val h = state.clubsById[fx.homeClubId]?.name ?: fx.homeClubId
                    val a = state.clubsById[fx.awayClubId]?.name ?: fx.awayClubId
                    val motm = fx.motmPlayerId?.let { state.playersById[it] }
                    val evs = eventsByFixture[fx.id].orEmpty().sortedBy { it.minute }

                    PitchCard(accentBorder = if (fx.isChelseaMatch) ChelseaBlue else null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                CompetitionBadge(fx.competition)
                                Text(fx.stageDetail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatBadge(
                                if (fx.isUserEntered) "eFOOTBALL" else "AI SIM",
                                if (fx.isUserEntered) ChelseaBlueContainer else EmeraldContainer,
                                if (fx.isUserEntered) ChelseaBlue else OnEmeraldContainer
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = h,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (fx.homeClubId == "chelsea") ChelseaBlue else TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                            Text(
                                text = "  ${fx.displayHomeScore ?: 0}–${fx.displayAwayScore ?: 0}  ",
                                fontFamily = MonoFontFamily,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = EmeraldPrimary
                            )
                            Text(
                                text = a,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (fx.awayClubId == "chelsea") ChelseaBlue else TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (fx.wentToPenalties || fx.homeXg != null) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = buildString {
                                    if (fx.wentToPenalties) append("Pens ${fx.homePensScore}–${fx.awayPensScore} ")
                                    if (fx.homeXg != null) append("xG ${fx.homeXg}–${fx.awayXg} • Poss ${fx.homePossession}%/${100 - (fx.homePossession ?: 50)}%")
                                }.trim(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        if (evs.isNotEmpty()) {
                            Spacer(Modifier.height(8.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                evs.forEach { ev ->
                                    val scorer = ev.playerId?.let { state.playersById[it]?.fullName } ?: "Own Goal"
                                    val assist = ev.assistPlayerId?.let { state.playersById[it]?.fullName }
                                    val tag = if (ev.eventTypeName == "PENALTY_GOAL") " (P)" else if (ev.eventTypeName == "OWN_GOAL") " (OG)" else ""
                                    Text(
                                        text = "${ev.minute}' $scorer$tag${if (assist != null) " (ast: $assist)" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }
                        if (motm != null) {
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Man of the Match: ${motm.fullName}",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = TrophyGold
                            )
                        }
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}
