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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Leaderboard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.data.model.StandingRow
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ConferenceTeal
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EuropaAmber
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold

@Composable
fun StandingsScreen(
    state: FootballUiState,
    selectedComp: CompetitionType,
    onSelectComp: (CompetitionType) -> Unit,
    onOpenClub: (String) -> Unit
) {
    val isTableComp = selectedComp in listOf(
        CompetitionType.PREMIER_LEAGUE,
        CompetitionType.CHAMPIONS_LEAGUE,
        CompetitionType.EUROPA_LEAGUE,
        CompetitionType.CONFERENCE_LEAGUE
    )

    val rows: List<StandingRow> = when (selectedComp) {
        CompetitionType.PREMIER_LEAGUE -> state.plStandings
        CompetitionType.CHAMPIONS_LEAGUE -> state.uclStandings
        CompetitionType.EUROPA_LEAGUE -> state.uelStandings
        CompetitionType.CONFERENCE_LEAGUE -> state.ueclStandings
        else -> emptyList()
    }

    val knockoutFixtures = state.fixtures.filter {
        it.competitionName == selectedComp.name &&
            it.stageName != FixtureStage.LEAGUE_MATCHDAY.name &&
            it.stageName != FixtureStage.UEFA_LEAGUE_PHASE.name
    }.groupBy { it.stage }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = PitchSurfaceVariant, border = BorderStroke(0.5.dp, PitchBorder)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CompetitionType.entries.forEach { comp ->
                    FilterChip(
                        selected = selectedComp == comp,
                        onClick = { onSelectComp(comp) },
                        label = { Text(comp.shortName) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = EmeraldContainer,
                            selectedLabelColor = OnEmeraldContainer
                        )
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                SectionHeader(
                    title = selectedComp.displayName,
                    subtitle = when (selectedComp) {
                        CompetitionType.PREMIER_LEAGUE -> "Tie-break: Pts → GD → GF → Head-to-Head"
                        CompetitionType.CHAMPIONS_LEAGUE -> "36-club Swiss phase • Top 8 R16, 9–24 Play-Offs"
                        CompetitionType.EUROPA_LEAGUE -> "16-club league phase • Top 8 Quarter-Finals"
                        CompetitionType.CONFERENCE_LEAGUE -> "12-club league phase • Top 8 Quarter-Finals"
                        CompetitionType.CARABAO_CUP -> "Single-leg R32/R16/QF • Two-legged SF • Wembley Final"
                        CompetitionType.FA_CUP -> "32 clubs single-leg knockout with ET & penalties"
                        CompetitionType.COMMUNITY_SHIELD -> "Season curtain-raiser at Wembley"
                    }
                )
            }

            if (isTableComp && rows.isNotEmpty()) {
                item {
                    StandingsTableCard(rows = rows, onOpenClub = onOpenClub)
                }
                item {
                    LegendRow(selectedComp)
                }
            }

            if (knockoutFixtures.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(title = "Knockout Progression", subtitle = "Fixtures, aggregate scores & finalists")
                }
                knockoutFixtures.entries.sortedByDescending { it.key.sortOrder }.forEach { (stage, fxList) ->
                    item(key = "ko_${stage.name}") {
                        Text(
                            text = stage.label.uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            color = TrophyGold,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }
                    items(fxList, key = { "kfx_${it.id}" }) { fx ->
                        CompactFixtureRow(fx, state)
                    }
                }
            } else if (!isTableComp) {
                item {
                    EmptyStatePanel(
                        title = "Bracket awaiting previous round",
                        subtitle = "Simulate or enter results to generate the next knockout draw.",
                        icon = Icons.Outlined.Leaderboard
                    )
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StandingsTableCard(
    rows: List<StandingRow>,
    onOpenClub: (String) -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = PitchSurface,
        border = BorderStroke(1.dp, PitchBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PitchSurfaceVariant)
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp), textAlign = TextAlign.Center)
                Text("CLUB", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                HeaderCell("P", 24)
                HeaderCell("W", 24)
                HeaderCell("D", 24)
                HeaderCell("L", 24)
                HeaderCell("GD", 32)
                HeaderCell("PTS", 32, EmeraldPrimary)
            }
            HorizontalDivider(color = PitchBorder)

            rows.forEachIndexed { idx, row ->
                val isChelsea = row.clubId == "chelsea"
                val zoneColor = when (row.statusNote) {
                    "UCL", "R16", "QF" -> EmeraldPrimary
                    "UEL", "PO" -> EuropaAmber
                    "UECL" -> ConferenceTeal
                    "REL", "OUT" -> LossCrimson
                    else -> Color.Transparent
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(if (isChelsea) ChelseaBlue.copy(alpha = 0.12f) else Color.Transparent)
                        .clickable { onOpenClub(row.clubId) }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(20.dp)
                            .background(zoneColor)
                    )
                    Text(
                        text = "${row.position}",
                        fontFamily = MonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isChelsea) ChelseaBlue else TextSecondary,
                        modifier = Modifier.width(22.dp),
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = row.clubName,
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontWeight = if (isChelsea) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (isChelsea) ChelseaBlue else TextPrimary,
                        modifier = Modifier.weight(1f).padding(end = 4.dp),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    NumCell(row.played.toString(), 24, TextSecondary)
                    NumCell(row.won.toString(), 24, TextSecondary)
                    NumCell(row.drawn.toString(), 24, TextSecondary)
                    NumCell(row.lost.toString(), 24, TextSecondary)
                    val gdStr = if (row.goalDifference > 0) "+${row.goalDifference}" else "${row.goalDifference}"
                    NumCell(gdStr, 32, if (row.goalDifference > 0) OnEmeraldContainer else if (row.goalDifference < 0) LossCrimson else TextSecondary)
                    NumCell(row.points.toString(), 32, TextPrimary, bold = true)
                }
                if (idx < rows.lastIndex) HorizontalDivider(color = PitchBorder.copy(alpha = 0.5f))
            }
        }
    }
}

@Composable
private fun HeaderCell(text: String, widthDp: Int, color: Color = TextMuted) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = color,
        modifier = Modifier.width(widthDp.dp),
        textAlign = TextAlign.End
    )
}

@Composable
private fun NumCell(text: String, widthDp: Int, color: Color, bold: Boolean = false) {
    Text(
        text = text,
        fontFamily = MonoFontFamily,
        fontSize = 11.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = color,
        modifier = Modifier.width(widthDp.dp),
        textAlign = TextAlign.End
    )
}

@Composable
private fun LegendRow(comp: CompetitionType) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        when (comp) {
            CompetitionType.PREMIER_LEAGUE -> {
                StatBadge("1–4 UCL", EmeraldContainer, OnEmeraldContainer)
                StatBadge("5 UEL", Color(0xFF2E2107), EuropaAmber)
                StatBadge("6 UECL", Color(0xFF0A2A27), ConferenceTeal)
                StatBadge("18–20 REL", Color(0xFF2E1414), LossCrimson)
            }
            CompetitionType.CHAMPIONS_LEAGUE -> {
                StatBadge("1–8 R16", EmeraldContainer, OnEmeraldContainer)
                StatBadge("9–24 Play-Offs", Color(0xFF2E2107), EuropaAmber)
                StatBadge("25–36 Out", Color(0xFF2E1414), LossCrimson)
            }
            else -> {
                StatBadge("Top 8 Quarter-Finals", EmeraldContainer, OnEmeraldContainer)
            }
        }
    }
}
