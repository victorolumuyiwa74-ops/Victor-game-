package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.ui.components.CompetitionBadge
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun FixturesScreen(
    state: FootballUiState,
    onEnterChelseaResult: (String) -> Unit,
    onSimulateRound: () -> Unit,
    onSimToChelsea: () -> Unit
) {
    var modeFilter by remember { mutableStateOf("UPCOMING") } // UPCOMING, CHELSEA, COMPLETED, ALL
    var compFilter by remember { mutableStateOf<CompetitionType?>(null) }

    val filtered = remember(state.fixtures, modeFilter, compFilter) {
        state.fixtures.filter { fx ->
            val modeOk = when (modeFilter) {
                "UPCOMING" -> !fx.isCompleted
                "CHELSEA" -> fx.isChelseaMatch
                "COMPLETED" -> fx.isCompleted
                else -> true
            }
            val compOk = compFilter == null || fx.competitionName == compFilter!!.name
            modeOk && compOk
        }.let { list ->
            if (modeFilter == "COMPLETED") list.sortedByDescending { it.roundOrder } else list
        }
    }

    val grouped = remember(filtered) {
        filtered.take(120).groupBy { "${it.competition.shortName} • ${it.stageDetail}" }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Progression Action Bar
        Surface(color = PitchSurfaceVariant, border = BorderStroke(0.5.dp, PitchBorder)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onSimulateRound,
                        enabled = !state.isBusy && state.pendingCount > 0,
                        modifier = Modifier.weight(1f).testTag("fixtures_sim_round_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
                    ) {
                        Icon(Icons.Default.PlayArrow, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Sim AI Round", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onSimToChelsea,
                        enabled = !state.isBusy && state.pendingCount > 0,
                        modifier = Modifier.weight(1f).testTag("fixtures_sim_to_chelsea_button"),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Icon(Icons.Default.FastForward, null, modifier = Modifier.size(16.dp), tint = EmeraldPrimary)
                        Spacer(Modifier.width(4.dp))
                        Text("Sim to Chelsea", color = TextPrimary, maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("UPCOMING" to "Upcoming", "CHELSEA" to "Chelsea", "COMPLETED" to "Results", "ALL" to "All").forEach { (key, label) ->
                        FilterChip(
                            selected = modeFilter == key,
                            onClick = { modeFilter = key },
                            label = { Text(label) },
                            modifier = Modifier.testTag("fixture_filter_$key"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer
                            )
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = compFilter == null,
                        onClick = { compFilter = null },
                        label = { Text("All Comps") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaBlueContainer,
                            selectedLabelColor = ChelseaBlue
                        )
                    )
                    CompetitionType.entries.forEach { comp ->
                        FilterChip(
                            selected = compFilter == comp,
                            onClick = { compFilter = comp },
                            label = { Text(comp.shortName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = ChelseaBlueContainer,
                                selectedLabelColor = ChelseaBlue
                            )
                        )
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            EmptyStatePanel(
                title = "No fixtures match filters",
                subtitle = "Try switching between Upcoming, Chelsea, or Results tabs.",
                icon = Icons.Outlined.CalendarMonth
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                grouped.forEach { (header, fxList) ->
                    item(key = "hdr_$header") {
                        Text(
                            text = header.uppercase(),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = DisplayFontFamily,
                                letterSpacing = 0.8.sp,
                                fontSize = 15.sp
                            ),
                            color = EmeraldPrimary,
                            modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                        )
                    }
                    items(fxList, key = { it.id }) { fx ->
                        FixtureDetailCard(fx, state, onEnterChelseaResult)
                    }
                }
                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun FixtureDetailCard(
    fx: FixtureEntity,
    state: FootballUiState,
    onEnterChelseaResult: (String) -> Unit
) {
    val home = state.clubsById[fx.homeClubId]?.name ?: fx.homeClubId
    val away = state.clubsById[fx.awayClubId]?.name ?: fx.awayClubId
    val motm = fx.motmPlayerId?.let { state.playersById[it]?.fullName }

    Surface(
        shape = MaterialTheme.shapes.small,
        color = PitchSurfaceVariant,
        border = BorderStroke(1.dp, if (fx.isChelseaMatch) ChelseaBlue.copy(alpha = 0.65f) else PitchBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    CompetitionBadge(fx.competition)
                    Text(fx.stageDetail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
                if (fx.isChelseaMatch && !fx.isCompleted) {
                    StatBadge("AWAITING USER", containerColor = ChelseaBlueContainer, contentColor = ChelseaBlue)
                } else if (fx.isCompleted) {
                    StatBadge(
                        if (fx.isUserEntered) "eFOOTBALL" else "AI SIM",
                        containerColor = if (fx.isUserEntered) ChelseaBlueContainer else EmeraldContainer,
                        contentColor = if (fx.isUserEntered) ChelseaBlue else OnEmeraldContainer
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = home,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (fx.homeClubId == "chelsea") ChelseaBlue else TextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = androidx.compose.ui.text.style.TextAlign.End
                )
                Text(
                    text = if (fx.isCompleted) {
                        val pens = if (fx.wentToPenalties) " (${fx.homePensScore}-${fx.awayPensScore}p)" else ""
                        "  ${fx.displayHomeScore ?: 0} – ${fx.displayAwayScore ?: 0}$pens  "
                    } else "   VS   ",
                    fontFamily = MonoFontFamily,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (fx.isCompleted) EmeraldPrimary else TextMuted
                )
                Text(
                    text = away,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (fx.awayClubId == "chelsea") ChelseaBlue else TextPrimary,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (fx.isCompleted && (motm != null || fx.summaryNote != null)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = motm?.let { "MOTM: $it" } ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = TrophyGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (fx.summaryNote != null) {
                        Text(fx.summaryNote, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                }
            }

            if (fx.isChelseaMatch && !fx.isCompleted) {
                Button(
                    onClick = { onEnterChelseaResult(fx.id) },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
                ) {
                    Icon(Icons.Default.Edit, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enter Chelsea Result", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
