package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppScreen
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.ui.components.CompetitionBadge
import com.example.ui.components.FormPills
import com.example.ui.components.MetricTile
import com.example.ui.components.PitchCard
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
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun DashboardScreen(
    state: FootballUiState,
    onEnterChelseaResult: (String) -> Unit,
    onSimulateRound: () -> Unit,
    onSimToChelsea: () -> Unit,
    onEndSeason: () -> Unit,
    onStartNextSeason: () -> Unit,
    onNavigate: (AppScreen) -> Unit,
    onOpenPlayer: (String) -> Unit
) {
    val career = state.career ?: return
    val nextChelsea = state.nextChelseaFixture
    val lastChelsea = state.lastChelseaResult
    val chelseaRow = state.chelseaPlRow
    val totalFixtures = state.fixtures.size.coerceAtLeast(1)
    val progress = state.completedCount.toFloat() / totalFixtures.toFloat()

    val chelseaStats = state.allCompPlayerStats.filter { it.clubId == "chelsea" }
    val chelseaTopScorer = chelseaStats.maxByOrNull { it.goals }?.takeIf { it.goals > 0 }
    val chelseaTopAssist = chelseaStats.maxByOrNull { it.assists }?.takeIf { it.assists > 0 }

    val plTopScorer = state.statsForCompetition(CompetitionType.PREMIER_LEAGUE).maxByOrNull { it.goals }?.takeIf { it.goals > 0 }
    val plTopAssist = state.statsForCompetition(CompetitionType.PREMIER_LEAGUE).maxByOrNull { it.assists }?.takeIf { it.assists > 0 }
    val uclTopScorer = state.statsForCompetition(CompetitionType.CHAMPIONS_LEAGUE).maxByOrNull { it.goals }?.takeIf { it.goals > 0 }

    val chelseaClub = state.clubsById["chelsea"]
    val uclProgress = clubCompetitionStatus(state, "chelsea", CompetitionType.CHAMPIONS_LEAGUE, chelseaClub?.inChampionsLeague == true)
    val uelProgress = clubCompetitionStatus(state, "chelsea", CompetitionType.EUROPA_LEAGUE, chelseaClub?.inEuropaLeague == true)
    val ueclProgress = clubCompetitionStatus(state, "chelsea", CompetitionType.CONFERENCE_LEAGUE, chelseaClub?.inConferenceLeague == true)
    val faProgress = clubCompetitionStatus(state, "chelsea", CompetitionType.FA_CUP, true)
    val carProgress = clubCompetitionStatus(state, "chelsea", CompetitionType.CARABAO_CUP, true)

    val recentResults = state.fixtures.filter { it.isCompleted }.sortedByDescending { it.playedAt ?: 0L }.take(5)
    val upcomingFixtures = state.fixtures.filter { !it.isCompleted }.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Season Progress Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = career.careerName.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = "Season ${career.currentSeasonLabel}",
                        style = MaterialTheme.typography.displaySmall.copy(fontFamily = DisplayFontFamily),
                        color = TextPrimary
                    )
                }
                StatBadge(
                    text = "${state.completedCount}/${state.fixtures.size} PLAYED",
                    containerColor = EmeraldContainer,
                    contentColor = OnEmeraldContainer
                )
            }
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
                color = EmeraldPrimary,
                trackColor = PitchBorder
            )
        }

        // Next Chelsea Fixture OR End / Next Season Hero
        item {
            when {
                career.seasonCompleted -> {
                    PitchCard(accentBorder = TrophyGold) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = TrophyGold)
                            Text("SEASON ${career.currentSeasonLabel} COMPLETE", style = MaterialTheme.typography.titleMedium, color = TrophyGold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Final standings, trophies, and all 12 season awards have been archived. Start the next season with dynamic European qualification.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { onNavigate(AppScreen.AWARDS) },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("View Awards")
                            }
                            Button(
                                onClick = onStartNextSeason,
                                enabled = !state.isBusy,
                                modifier = Modifier.weight(1f).testTag("start_next_season_button"),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
                            ) {
                                Text("Next Season", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                state.canEndSeason -> {
                    PitchCard(accentBorder = TrophyGold) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TrophyGold)
                            Text("ALL FIXTURES COMPLETED", style = MaterialTheme.typography.titleMedium, color = TrophyGold)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Every league, European, and cup match has been resolved. End the season to compute awards and archive Career History.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = onEndSeason,
                            enabled = !state.isBusy,
                            modifier = Modifier.fillMaxWidth().testTag("end_season_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = TrophyGold, contentColor = PitchBlack)
                        ) {
                            Icon(Icons.Default.EmojiEvents, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("End Season & Generate Awards", fontWeight = FontWeight.Bold)
                        }
                    }
                }
                nextChelsea != null -> {
                    val homeName = state.clubsById[nextChelsea.homeClubId]?.name ?: nextChelsea.homeClubId
                    val awayName = state.clubsById[nextChelsea.awayClubId]?.name ?: nextChelsea.awayClubId
                    val isChelseaNow = state.fixtures.filter { !it.isCompleted }.minOfOrNull { it.roundOrder } == nextChelsea.roundOrder

                    PitchCard(accentBorder = ChelseaBlue) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CompetitionBadge(nextChelsea.competition)
                                Text(nextChelsea.stageDetail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            StatBadge(
                                text = if (isChelseaNow) "YOUR TURN" else "UPCOMING",
                                containerColor = ChelseaBlueContainer,
                                contentColor = ChelseaBlue
                            )
                        }
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = homeName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (nextChelsea.homeClubId == "chelsea") ChelseaBlue else TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "VS",
                                style = MaterialTheme.typography.displaySmall.copy(fontFamily = DisplayFontFamily, fontSize = 22.sp),
                                color = TextMuted,
                                modifier = Modifier.padding(horizontal = 10.dp)
                            )
                            Text(
                                text = awayName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = if (nextChelsea.awayClubId == "chelsea") ChelseaBlue else TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.End
                            )
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (isChelseaNow) "Play this match in eFootball, then record the score, scorers, assists, and Man of the Match."
                            else "Simulate pending AI rounds up to this matchday or enter the result once played.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = { onEnterChelseaResult(nextChelsea.id) },
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("dashboard_enter_result_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Enter eFootball Result", fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = onSimulateRound,
                                enabled = !state.isBusy,
                                modifier = Modifier.weight(1f).testTag("dashboard_sim_round_button"),
                                border = BorderStroke(1.dp, PitchBorder)
                            ) {
                                if (state.isBusy) {
                                    CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp, color = EmeraldPrimary)
                                } else {
                                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldPrimary)
                                }
                                Spacer(Modifier.width(4.dp))
                                Text("Sim Round", maxLines = 1, color = TextPrimary)
                            }
                            OutlinedButton(
                                onClick = onSimToChelsea,
                                enabled = !state.isBusy,
                                modifier = Modifier.weight(1f).testTag("dashboard_sim_to_chelsea_button"),
                                border = BorderStroke(1.dp, PitchBorder)
                            ) {
                                Icon(Icons.Default.FastForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = EmeraldPrimary)
                                Spacer(Modifier.width(4.dp))
                                Text("Sim to Chelsea", maxLines = 1, color = TextPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Key Metric Grid
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricTile(
                    label = "PL Position",
                    value = chelseaRow?.let { "#${it.position}" } ?: "—",
                    sublabel = chelseaRow?.let { "${it.points} pts • ${it.won}W ${it.drawn}D ${it.lost}L" } ?: "Not started",
                    accent = EmeraldPrimary,
                    modifier = Modifier.weight(1f)
                )
                MetricTile(
                    label = "Goal Diff",
                    value = chelseaRow?.let { if (it.goalDifference >= 0) "+${it.goalDifference}" else "${it.goalDifference}" } ?: "0",
                    sublabel = chelseaRow?.let { "${it.goalsFor} GF • ${it.goalsAgainst} GA" } ?: "—",
                    accent = ChelseaBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Form & Last Chelsea Result
        if (lastChelsea != null || (chelseaRow?.form?.isNotEmpty() == true)) {
            item {
                PitchCard(onClick = { onNavigate(AppScreen.MATCH_HISTORY) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("LAST CHELSEA RESULT", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        if (chelseaRow?.form?.isNotEmpty() == true) {
                            FormPills(chelseaRow.form)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    if (lastChelsea != null) {
                        val h = state.clubsById[lastChelsea.homeClubId]?.name ?: lastChelsea.homeClubId
                        val a = state.clubsById[lastChelsea.awayClubId]?.name ?: lastChelsea.awayClubId
                        val motm = lastChelsea.motmPlayerId?.let { state.playersById[it]?.fullName }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompetitionBadge(lastChelsea.competition)
                            Text(
                                text = "$h ${lastChelsea.displayHomeScore ?: 0}–${lastChelsea.displayAwayScore ?: 0} $a",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                modifier = Modifier.weight(1f).padding(horizontal = 8.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (motm != null) {
                            Spacer(Modifier.height(4.dp))
                            Text("MOTM: $motm", style = MaterialTheme.typography.bodySmall, color = TrophyGold)
                        }
                    } else {
                        Text("No completed Chelsea matches yet.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        // Chelsea Competition Progress
        item {
            SectionHeader(title = "Competition Progress", subtitle = "Chelsea FC campaign status")
            PitchCard(onClick = { onNavigate(AppScreen.COMPETITIONS) }) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProgressRow(CompetitionType.PREMIER_LEAGUE, chelseaRow?.let { "${it.position}th (${it.played}/38 played)" } ?: "Matchday 1")
                    ProgressRow(
                        CompetitionType.CHAMPIONS_LEAGUE,
                        if (chelseaClub?.inChampionsLeague == true) uclProgress else "Did not qualify"
                    )
                    if (chelseaClub?.inEuropaLeague == true) ProgressRow(CompetitionType.EUROPA_LEAGUE, uelProgress)
                    if (chelseaClub?.inConferenceLeague == true) ProgressRow(CompetitionType.CONFERENCE_LEAGUE, ueclProgress)
                    ProgressRow(CompetitionType.FA_CUP, faProgress)
                    ProgressRow(CompetitionType.CARABAO_CUP, carProgress)
                }
            }
        }

        // Chelsea & Competition Leaders
        item {
            SectionHeader(title = "Leaders", subtitle = "Club and league standouts")
            PitchCard {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LeaderRow("Chelsea Top Scorer", chelseaTopScorer?.playerName, chelseaTopScorer?.let { "${it.goals}G" }) {
                        chelseaTopScorer?.let { onOpenPlayer(it.playerId) }
                    }
                    LeaderRow("Chelsea Assist Leader", chelseaTopAssist?.playerName, chelseaTopAssist?.let { "${it.assists}A" }) {
                        chelseaTopAssist?.let { onOpenPlayer(it.playerId) }
                    }
                    LeaderRow("PL Golden Boot Leader", plTopScorer?.let { "${it.playerName} (${state.clubsById[it.clubId]?.shortName})" }, plTopScorer?.let { "${it.goals}G" }) {
                        plTopScorer?.let { onOpenPlayer(it.playerId) }
                    }
                    LeaderRow("PL Playmaker Leader", plTopAssist?.let { "${it.playerName} (${state.clubsById[it.clubId]?.shortName})" }, plTopAssist?.let { "${it.assists}A" }) {
                        plTopAssist?.let { onOpenPlayer(it.playerId) }
                    }
                    LeaderRow("UCL Golden Boot Leader", uclTopScorer?.let { "${it.playerName} (${state.clubsById[it.clubId]?.shortName})" }, uclTopScorer?.let { "${it.goals}G" }) {
                        uclTopScorer?.let { onOpenPlayer(it.playerId) }
                    }
                }
            }
        }

        // Recent Results
        if (recentResults.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Recent Results",
                    trailing = {
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary,
                            modifier = Modifier.clickable { onNavigate(AppScreen.MATCH_HISTORY) }.padding(8.dp)
                        )
                    }
                )
            }
            items(recentResults, key = { "rec_${it.id}" }) { fx ->
                CompactFixtureRow(fx, state)
            }
        }

        // Upcoming Fixtures
        if (upcomingFixtures.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Upcoming Fixtures",
                    trailing = {
                        Text(
                            text = "All",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary,
                            modifier = Modifier.clickable { onNavigate(AppScreen.FIXTURES) }.padding(8.dp)
                        )
                    }
                )
            }
            items(upcomingFixtures, key = { "up_${it.id}" }) { fx ->
                CompactFixtureRow(fx, state, onClick = if (fx.isChelseaMatch) { { onEnterChelseaResult(fx.id) } } else null)
            }
        }

        item { Spacer(Modifier.height(12.dp)) }
    }
}

@Composable
private fun ProgressRow(comp: CompetitionType, status: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CompetitionBadge(comp)
            Text(comp.displayName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
        }
        Text(
            text = status,
            style = MaterialTheme.typography.bodySmall,
            color = if (status == "Did not qualify" || status == "Eliminated") TextMuted else OnEmeraldContainer
        )
    }
}

@Composable
private fun LeaderRow(label: String, player: String?, stat: String?, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (player != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Text(
                text = player ?: "Awaiting matches",
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = if (player != null) TextPrimary else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (stat != null) {
            StatBadge(stat, containerColor = EmeraldContainer, contentColor = OnEmeraldContainer)
        }
    }
}

@Composable
fun CompactFixtureRow(
    fx: FixtureEntity,
    state: FootballUiState,
    onClick: (() -> Unit)? = null
) {
    val h = state.clubsById[fx.homeClubId]?.name ?: fx.homeClubId
    val a = state.clubsById[fx.awayClubId]?.name ?: fx.awayClubId
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.small,
        color = PitchSurface,
        border = BorderStroke(1.dp, if (fx.isChelseaMatch) ChelseaBlue.copy(alpha = 0.5f) else PitchBorder)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            CompetitionBadge(fx.competition)
            Spacer(Modifier.width(8.dp))
            Text(
                text = h,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (fx.homeClubId == "chelsea") FontWeight.Bold else FontWeight.Normal),
                color = if (fx.homeClubId == "chelsea") ChelseaBlue else TextPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = androidx.compose.ui.text.style.TextAlign.End
            )
            Text(
                text = if (fx.isCompleted) {
                    val pens = if (fx.wentToPenalties) " (${fx.homePensScore}-${fx.awayPensScore}p)" else ""
                    " ${fx.displayHomeScore ?: 0}–${fx.displayAwayScore ?: 0}$pens "
                } else " vs ",
                fontFamily = MonoFontFamily,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (fx.isCompleted) EmeraldPrimary else TextMuted,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Text(
                text = a,
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = if (fx.awayClubId == "chelsea") FontWeight.Bold else FontWeight.Normal),
                color = if (fx.awayClubId == "chelsea") ChelseaBlue else TextPrimary,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun clubCompetitionStatus(
    state: FootballUiState,
    clubId: String,
    comp: CompetitionType,
    entered: Boolean
): String {
    if (!entered) return "Did not qualify"
    val clubFx = state.fixtures.filter {
        it.competitionName == comp.name && (it.homeClubId == clubId || it.awayClubId == clubId)
    }
    if (clubFx.isEmpty()) return "Awaiting draw"
    val final = clubFx.firstOrNull { it.stageName == FixtureStage.FINAL.name && it.isCompleted }
    if (final != null) return if (final.winnerClubId == clubId) "Winner" else "Runner-up"
    val pending = clubFx.firstOrNull { !it.isCompleted }
    if (pending != null) return pending.stageDetail
    val lastCompleted = clubFx.lastOrNull { it.isCompleted }
    return if (lastCompleted?.winnerClubId != null && lastCompleted.winnerClubId != clubId) "Eliminated" else "Active"
}
