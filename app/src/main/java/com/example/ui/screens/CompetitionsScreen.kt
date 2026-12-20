package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureStage
import com.example.ui.components.CompetitionBadge
import com.example.ui.components.PitchCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun CompetitionsScreen(
    state: FootballUiState,
    onOpenStandings: (CompetitionType) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                title = "Competitions",
                subtitle = "Season ${state.career?.currentSeasonLabel ?: "2026/27"} • Tap any card for table & bracket"
            )
        }

        items(CompetitionType.entries, key = { it.name }) { comp ->
            val fx = state.fixtures.filter { it.competitionName == comp.name }
            val completed = fx.count { it.isCompleted }
            val total = fx.size.coerceAtLeast(1)
            val ratio = completed.toFloat() / total.toFloat()

            val finalStage = if (comp == CompetitionType.COMMUNITY_SHIELD) FixtureStage.COMMUNITY_SHIELD_FINAL else FixtureStage.FINAL
            val finalWinner = fx.firstOrNull { it.stageName == finalStage.name && it.isCompleted }?.winnerClubId
                ?.let { state.clubsById[it]?.name }

            val chelseaClub = state.clubsById["chelsea"]
            val chelseaEntered = when (comp) {
                CompetitionType.PREMIER_LEAGUE, CompetitionType.FA_CUP, CompetitionType.CARABAO_CUP -> true
                CompetitionType.CHAMPIONS_LEAGUE -> chelseaClub?.inChampionsLeague == true
                CompetitionType.EUROPA_LEAGUE -> chelseaClub?.inEuropaLeague == true
                CompetitionType.CONFERENCE_LEAGUE -> chelseaClub?.inConferenceLeague == true
                CompetitionType.COMMUNITY_SHIELD -> fx.any { it.isChelseaMatch }
            }

            val formatDesc = when (comp) {
                CompetitionType.PREMIER_LEAGUE -> "20 clubs • 38 matchdays (19H / 19A)"
                CompetitionType.CHAMPIONS_LEAGUE -> "36 clubs • 8-match league phase • PO, R16, QF, SF, Final"
                CompetitionType.EUROPA_LEAGUE -> "16 clubs • 8-match league phase • QF, SF, Final"
                CompetitionType.CONFERENCE_LEAGUE -> "12 clubs • 6-match league phase • QF, SF, Final"
                CompetitionType.FA_CUP -> "32 English clubs • Single-leg knockouts with ET & pens"
                CompetitionType.CARABAO_CUP -> "32 English clubs • Two-legged SF • Wembley Final"
                CompetitionType.COMMUNITY_SHIELD -> "PL Champions vs FA Cup Holders • Single-leg Final"
            }

            PitchCard(onClick = { onOpenStandings(comp) }) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompetitionBadge(comp)
                        Text(comp.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    }
                    when {
                        finalWinner != null -> StatBadge("WON", TrophyGoldContainer, TrophyGold)
                        chelseaEntered -> StatBadge("CHELSEA IN", ChelseaBlueContainer, ChelseaBlue)
                        else -> StatBadge("AI ONLY", EmeraldContainer, OnEmeraldContainer)
                    }
                }
                Spacer(Modifier.height(6.dp))
                Text(formatDesc, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                Spacer(Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(MaterialTheme.shapes.extraSmall),
                    color = if (finalWinner != null) TrophyGold else EmeraldPrimary,
                    trackColor = PitchBorder
                )
                Spacer(Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$completed / ${fx.size} matches played", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    if (finalWinner != null) {
                        Text("Winner: $finalWinner", style = MaterialTheme.typography.bodySmall, color = TrophyGold)
                    }
                }
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }
}
