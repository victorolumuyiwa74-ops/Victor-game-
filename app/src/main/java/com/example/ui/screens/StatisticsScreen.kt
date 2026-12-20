package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetitionType
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PitchCard
import com.example.ui.components.PositionCodeChip
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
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

@Composable
fun StatisticsScreen(
    state: FootballUiState,
    selectedComp: CompetitionType?, // null = ALL COMPETITIONS
    onSelectComp: (CompetitionType?) -> Unit,
    onOpenPlayer: (String) -> Unit
) {
    var category by remember { mutableStateOf("GOALS") } // GOALS, ASSISTS, MOTM, APPS, RECORDS

    val scopedStats = remember(state.playerMatchStats, selectedComp, state.playersById, state.clubsById) {
        state.statsForCompetition(selectedComp)
    }

    val records = remember(state.fixtures, state.playerMatchStats, selectedComp, state.playersById, state.clubsById) {
        state.recordsForCompetition(selectedComp)
    }

    val sortedRows = remember(scopedStats, category) {
        when (category) {
            "GOALS" -> scopedStats.filter { it.goals > 0 }.sortedWith(compareByDescending<com.example.data.model.PlayerStatRow> { it.goals }.thenBy { it.appearances })
            "ASSISTS" -> scopedStats.filter { it.assists > 0 }.sortedWith(compareByDescending<com.example.data.model.PlayerStatRow> { it.assists }.thenBy { it.appearances })
            "MOTM" -> scopedStats.filter { it.motmCount > 0 }.sortedWith(compareByDescending<com.example.data.model.PlayerStatRow> { it.motmCount }.thenByDescending { it.averageRating })
            "APPS" -> scopedStats.sortedWith(compareByDescending<com.example.data.model.PlayerStatRow> { it.appearances }.thenByDescending { it.averageRating })
            else -> emptyList()
        }.take(40)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Surface(color = PitchSurfaceVariant, border = BorderStroke(0.5.dp, PitchBorder)) {
            Column(modifier = Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                // Separate Competition Tabs + ALL COMPETITIONS
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                    FilterChip(
                        selected = selectedComp == null,
                        onClick = { onSelectComp(null) },
                        label = { Text("ALL COMPETITIONS") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ChelseaBlueContainer,
                            selectedLabelColor = ChelseaBlue
                        )
                    )
                }

                // Category Tabs
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(
                        "GOALS" to "Top Scorers",
                        "ASSISTS" to "Assist Leaders",
                        "MOTM" to "MOTM Leaders",
                        "APPS" to "Appearances",
                        "RECORDS" to "Records"
                    ).forEach { (key, label) ->
                        FilterChip(
                            selected = category == key,
                            onClick = { category = key },
                            label = { Text(label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer
                            )
                        )
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                SectionHeader(
                    title = selectedComp?.displayName ?: "All Competitions Combined",
                    subtitle = if (selectedComp == null)
                        "Aggregated totals across every competition (no double-counting)"
                    else
                        "Strictly isolated ${selectedComp.displayName} statistics"
                )
            }

            if (category == "RECORDS") {
                if (records.isEmpty()) {
                    item {
                        EmptyStatePanel(
                            title = "No records set yet",
                            subtitle = "Complete matches in this competition to populate club and player records.",
                            icon = Icons.Outlined.BarChart
                        )
                    }
                } else {
                    itemsIndexed(records, key = { idx, r -> "rec_${selectedComp?.name ?: "ALL"}_${r.title}_$idx" }) { _, rec ->
                        PitchCard(
                            onClick = rec.playerId?.let { pid -> { onOpenPlayer(pid) } }
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(rec.title.uppercase(), style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                StatBadge(rec.value, EmeraldContainer, OnEmeraldContainer)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = rec.subject,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (rec.clubId == "chelsea") ChelseaBlue else TextPrimary
                            )
                            Text(rec.detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            } else if (sortedRows.isEmpty()) {
                item {
                    EmptyStatePanel(
                        title = "No statistics recorded yet",
                        subtitle = "Complete matches in this competition to populate leaderboards.",
                        icon = Icons.Outlined.BarChart
                    )
                }
            } else {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(PitchSurfaceVariant, MaterialTheme.shapes.extraSmall)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("#", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(24.dp))
                        Text("PLAYER", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                        Text("APP", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(34.dp), textAlign = TextAlign.End)
                        val mainHeader = when (category) {
                            "GOALS" -> "GLS"
                            "ASSISTS" -> "AST"
                            "MOTM" -> "MOTM"
                            else -> "RAT"
                        }
                        Text(mainHeader, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary, modifier = Modifier.width(42.dp), textAlign = TextAlign.End)
                    }
                }
                itemsIndexed(sortedRows, key = { idx, r -> "${selectedComp?.name ?: "ALL"}_${category}_${r.playerId}_$idx" }) { idx, row ->
                    val isChelsea = row.clubId == "chelsea"
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenPlayer(row.playerId) },
                        shape = MaterialTheme.shapes.extraSmall,
                        color = PitchSurface,
                        border = BorderStroke(1.dp, if (isChelsea) ChelseaBlue.copy(alpha = 0.45f) else PitchBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${idx + 1}",
                                fontFamily = MonoFontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (idx == 0) TrophyGold else TextMuted,
                                modifier = Modifier.width(24.dp)
                            )
                            PositionCodeChip(row.positionCode)
                            Spacer(Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = row.playerName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (isChelsea) ChelseaBlue else TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = row.clubName,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${row.appearances}",
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.width(34.dp),
                                textAlign = TextAlign.End
                            )
                            val mainVal = when (category) {
                                "GOALS" -> "${row.goals}"
                                "ASSISTS" -> "${row.assists}"
                                "MOTM" -> "${row.motmCount}"
                                else -> "%.2f".format(row.averageRating)
                            }
                            Text(
                                text = mainVal,
                                fontFamily = MonoFontFamily,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (idx == 0) TrophyGold else EmeraldPrimary,
                                modifier = Modifier.width(42.dp),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                    if (idx == sortedRows.lastIndex) HorizontalDivider(color = PitchBorder.copy(alpha = 0f))
                }
            }
            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}
