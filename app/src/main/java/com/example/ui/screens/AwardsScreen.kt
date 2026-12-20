package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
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
import com.example.data.model.AwardType
import com.example.engine.AwardsCalculator
import com.example.ui.components.EmptyStatePanel
import com.example.ui.components.PitchCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun AwardsScreen(
    state: FootballUiState,
    onOpenPlayer: (String) -> Unit
) {
    val activeSeason = state.career?.currentSeasonLabel ?: "2026/27"
    val availableSeasons = remember(activeSeason, state.awards) {
        (listOf(activeSeason) + state.awards.map { it.seasonLabel }).distinct().sortedDescending()
    }
    var selectedSeason by remember(activeSeason) { mutableStateOf(activeSeason) }
    val savedAwards = state.awards.filter { it.seasonLabel == selectedSeason }

    val displayAwards = remember(savedAwards, state.playerMatchStats, state.playersById, state.clubsById, selectedSeason, activeSeason) {
        if (savedAwards.isNotEmpty()) savedAwards
        else if (selectedSeason == activeSeason && state.playerMatchStats.isNotEmpty()) {
            AwardsCalculator.generateSeasonAwards(activeSeason, state.playerMatchStats, state.playersById, state.clubsById)
        } else emptyList()
    }

    val isFinalized = savedAwards.isNotEmpty()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = if (isFinalized) "$selectedSeason Season Awards" else "Live Award Race ($selectedSeason)",
                subtitle = if (isFinalized)
                    "Officially finalized and archived across all clubs"
                else
                    "Projected leaders across all clubs • Finalized at season end"
            )
        }

        if (availableSeasons.size > 1) {
            item {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    availableSeasons.forEach { s ->
                        FilterChip(
                            selected = selectedSeason == s,
                            onClick = { selectedSeason = s },
                            label = { Text(s) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = TrophyGoldContainer,
                                selectedLabelColor = TrophyGold
                            )
                        )
                    }
                }
            }
        }

        item {
            PitchCard {
                Text("PLAYER OF THE SEASON FORMULA", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Score = (Goals × 4.0) + (Assists × 3.0) + (MOTM × 6.0) + (Appearances × 0.6) + (Avg Rating × 5.0)",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        if (displayAwards.isEmpty()) {
            item {
                EmptyStatePanel(
                    title = "Awards race not started",
                    subtitle = "Play or simulate matches to track all 12 season awards.",
                    icon = Icons.Outlined.EmojiEvents
                )
            }
        } else {
            items(displayAwards, key = { it.id }) { aw ->
                val type = runCatching { AwardType.valueOf(aw.awardTypeName) }.getOrNull()
                val isPots = type == AwardType.PLAYER_OF_THE_SEASON
                PitchCard(
                    accentBorder = if (isPots) TrophyGold else null,
                    onClick = { onOpenPlayer(aw.playerId) }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Default.EmojiEvents, null, tint = if (isPots) TrophyGold else EmeraldPrimary, modifier = Modifier.size(20.dp))
                            Text(
                                text = type?.title ?: aw.awardTypeName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isPots) TrophyGold else OnEmeraldContainer
                            )
                        }
                        StatBadge(
                            aw.primaryValue,
                            containerColor = if (isPots) TrophyGoldContainer else EmeraldContainer,
                            contentColor = if (isPots) TrophyGold else OnEmeraldContainer
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = aw.playerName,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary
                    )
                    Text(
                        text = aw.clubName,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(aw.breakdown, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
