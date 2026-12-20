package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.data.model.PlayerEntity
import com.example.data.repository.ManualGoalInput
import com.example.data.repository.ManualMatchResultInput
import com.example.ui.components.CompetitionBadge
import com.example.ui.components.PositionCodeChip
import com.example.ui.components.StatBadge
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChelseaResultEntrySheet(
    fixture: FixtureEntity,
    homeClubName: String,
    awayClubName: String,
    homeSquad: List<PlayerEntity>,
    awaySquad: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onSubmit: (ManualMatchResultInput) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val playersById = remember(homeSquad, awaySquad) { (homeSquad + awaySquad).associateBy { it.id } }

    var homeScore by remember { mutableIntStateOf(0) }
    var awayScore by remember { mutableIntStateOf(0) }
    var wentToEt by remember { mutableStateOf(false) }
    var wentToPens by remember { mutableStateOf(false) }
    var homePens by remember { mutableIntStateOf(5) }
    var awayPens by remember { mutableIntStateOf(4) }
    var motmPlayerId by remember { mutableStateOf<String?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val goalEntries = remember { mutableStateListOf<ManualGoalInput>() }

    // Picker dialogs state
    var showGoalDialogForClubId by remember { mutableStateOf<String?>(null) }
    var showMotmPicker by remember { mutableStateOf(false) }

    val isKnockout = fixture.stage in setOf(
        FixtureStage.COMMUNITY_SHIELD_FINAL,
        FixtureStage.UEFA_PLAYOFF,
        FixtureStage.ROUND_OF_32,
        FixtureStage.ROUND_OF_16,
        FixtureStage.QUARTER_FINAL,
        FixtureStage.SEMI_FINAL,
        FixtureStage.FINAL
    )

    val homeGoalsLogged = goalEntries.count { it.clubId == fixture.homeClubId }
    val awayGoalsLogged = goalEntries.count { it.clubId == fixture.awayClubId }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = PitchSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CompetitionBadge(fixture.competition)
                        Text(fixture.stageDetail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Enter eFootball Match Result",
                        style = MaterialTheme.typography.headlineSmall,
                        color = TextPrimary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                }
            }

            // Scoreboard Steppers
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = PitchSurfaceVariant,
                border = BorderStroke(1.dp, PitchBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ScoreStepper(
                        clubName = homeClubName,
                        isChelsea = fixture.homeClubId == "chelsea",
                        score = homeScore,
                        testPrefix = "home",
                        onMinus = { if (homeScore > 0) homeScore-- },
                        onPlus = { if (homeScore < 15) homeScore++ },
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "–",
                        style = MaterialTheme.typography.displayMedium.copy(fontFamily = DisplayFontFamily),
                        color = TextMuted,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    )
                    ScoreStepper(
                        clubName = awayClubName,
                        isChelsea = fixture.awayClubId == "chelsea",
                        score = awayScore,
                        testPrefix = "away",
                        onMinus = { if (awayScore > 0) awayScore-- },
                        onPlus = { if (awayScore < 15) awayScore++ },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Extra Time & Penalties for knockout fixtures
            if (isKnockout) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PitchSurfaceVariant,
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Went to Extra Time", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Switch(
                                checked = wentToEt,
                                onCheckedChange = { wentToEt = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PitchBlack, checkedTrackColor = EmeraldPrimary)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Decided by Penalty Shootout", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                Text("Shootout pens do NOT count as player goals", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                            }
                            Switch(
                                checked = wentToPens,
                                onCheckedChange = { wentToPens = it },
                                colors = SwitchDefaults.colors(checkedThumbColor = PitchBlack, checkedTrackColor = EmeraldPrimary)
                            )
                        }
                        if (wentToPens) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ScoreStepper(
                                    clubName = "$homeClubName Pens",
                                    isChelsea = false,
                                    score = homePens,
                                    testPrefix = "hpens",
                                    onMinus = { if (homePens > 0) homePens-- },
                                    onPlus = { if (homePens < 20) homePens++ },
                                    modifier = Modifier.weight(1f)
                                )
                                Text("–", color = TextMuted, modifier = Modifier.padding(horizontal = 6.dp))
                                ScoreStepper(
                                    clubName = "$awayClubName Pens",
                                    isChelsea = false,
                                    score = awayPens,
                                    testPrefix = "apens",
                                    onMinus = { if (awayPens > 0) awayPens-- },
                                    onPlus = { if (awayPens < 20) awayPens++ },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // Goalscorers & Assists
            Text("GOALSCORERS & ASSISTS", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { showGoalDialogForClubId = fixture.homeClubId },
                    enabled = homeGoalsLogged < homeScore,
                    modifier = Modifier.weight(1f).testTag("add_home_goal_button"),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${homeClubName.take(10)} ($homeGoalsLogged/$homeScore)", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { showGoalDialogForClubId = fixture.awayClubId },
                    enabled = awayGoalsLogged < awayScore,
                    modifier = Modifier.weight(1f).testTag("add_away_goal_button"),
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${awayClubName.take(10)} ($awayGoalsLogged/$awayScore)", maxLines = 1)
                }
            }

            if (goalEntries.isNotEmpty()) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = PitchSurfaceVariant,
                    border = BorderStroke(1.dp, PitchBorder)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        goalEntries.forEachIndexed { idx, g ->
                            val clubLabel = if (g.clubId == fixture.homeClubId) homeClubName else awayClubName
                            val scorerName = if (g.isOwnGoal) "Own Goal" else (playersById[g.scorerPlayerId]?.fullName ?: "Unknown")
                            val assistName = g.assistPlayerId?.let { playersById[it]?.fullName }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${g.minute}' $scorerName${if (g.isPenaltyGoal) " (Pen)" else ""}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = TextPrimary
                                    )
                                    Text(
                                        text = "$clubLabel${if (assistName != null) " • Assist: $assistName" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextSecondary
                                    )
                                }
                                IconButton(onClick = { goalEntries.removeAt(idx) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Remove goal", tint = LossCrimson, modifier = Modifier.size(18.dp))
                                }
                            }
                            if (idx < goalEntries.lastIndex) HorizontalDivider(color = PitchBorder)
                        }
                    }
                }
            }

            // Man of the Match Picker (FULL squads from BOTH teams — never auto-selected!)
            Text("MAN OF THE MATCH (REQUIRED)", style = MaterialTheme.typography.labelSmall, color = TrophyGold)
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showMotmPicker = true }
                    .testTag("motm_picker_button"),
                shape = MaterialTheme.shapes.small,
                color = if (motmPlayerId != null) TrophyGoldContainer else PitchSurfaceVariant,
                border = BorderStroke(1.dp, if (motmPlayerId != null) TrophyGold.copy(alpha = 0.6f) else PitchBorder)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(Icons.Default.Star, contentDescription = null, tint = TrophyGold)
                        Column {
                            val selectedMotm = motmPlayerId?.let { playersById[it] }
                            Text(
                                text = selectedMotm?.fullName ?: "Select from Chelsea or Opponent Squad",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = if (selectedMotm != null) TrophyGold else TextPrimary
                            )
                            val teamLabel = when (selectedMotm?.clubId) {
                                fixture.homeClubId -> homeClubName
                                fixture.awayClubId -> awayClubName
                                else -> "Your choice is strictly saved without override"
                            }
                            Text(teamLabel, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                    StatBadge("CHOOSE", containerColor = EmeraldContainer, contentColor = OnEmeraldContainer)
                }
            }

            if (validationError != null) {
                Text(validationError!!, style = MaterialTheme.typography.bodySmall, color = LossCrimson)
            }

            Button(
                onClick = {
                    val chosenMotm = motmPlayerId
                    when {
                        chosenMotm == null -> validationError = "Please select the Man of the Match from either squad."
                        wentToPens && homePens == awayPens -> validationError = "Penalty shootout scores cannot be tied."
                        else -> {
                            validationError = null
                            onSubmit(
                                ManualMatchResultInput(
                                    fixtureId = fixture.id,
                                    homeScore = homeScore,
                                    awayScore = awayScore,
                                    wentToExtraTime = wentToEt,
                                    wentToPenalties = wentToPens,
                                    homePensScore = if (wentToPens) homePens else null,
                                    awayPensScore = if (wentToPens) awayPens else null,
                                    goals = goalEntries.toList(),
                                    motmPlayerId = chosenMotm
                                )
                            )
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("submit_chelsea_result_button"),
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("SAVE MATCH RESULT", fontWeight = FontWeight.Bold)
            }
        }
    }

    // Goal Entry Dialog
    val addingForClub = showGoalDialogForClubId
    if (addingForClub != null) {
        val squad = if (addingForClub == fixture.homeClubId) homeSquad else awaySquad
        val clubLabel = if (addingForClub == fixture.homeClubId) homeClubName else awayClubName
        AddGoalDialog(
            clubLabel = clubLabel,
            squad = squad,
            onDismiss = { showGoalDialogForClubId = null },
            onAdd = { scorerId, assistId, isPen, isOg, minute ->
                goalEntries.add(
                    ManualGoalInput(
                        clubId = addingForClub,
                        scorerPlayerId = if (isOg) null else scorerId,
                        assistPlayerId = if (isOg || isPen) null else assistId,
                        isPenaltyGoal = isPen,
                        isOwnGoal = isOg,
                        minute = minute
                    )
                )
                showGoalDialogForClubId = null
            }
        )
    }

    // MOTM Dialog (shows full Chelsea & opponent squads!)
    if (showMotmPicker) {
        MotmPickerDialog(
            homeClubName = homeClubName,
            awayClubName = awayClubName,
            homeSquad = homeSquad,
            awaySquad = awaySquad,
            selectedId = motmPlayerId,
            onDismiss = { showMotmPicker = false },
            onSelect = {
                motmPlayerId = it
                validationError = null
                showMotmPicker = false
            }
        )
    }
}

@Composable
private fun ScoreStepper(
    clubName: String,
    isChelsea: Boolean,
    score: Int,
    testPrefix: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = clubName,
            style = MaterialTheme.typography.labelLarge,
            color = if (isChelsea) ChelseaBlue else TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMinus, modifier = Modifier.testTag("${testPrefix}_minus")) {
                Icon(Icons.Default.Remove, contentDescription = "Decrease score", tint = TextSecondary)
            }
            Text(
                text = score.toString(),
                style = MaterialTheme.typography.displayMedium.copy(
                    fontFamily = DisplayFontFamily,
                    fontSize = 36.sp
                ),
                color = EmeraldPrimary
            )
            IconButton(onClick = onPlus, modifier = Modifier.testTag("${testPrefix}_plus")) {
                Icon(Icons.Default.Add, contentDescription = "Increase score", tint = EmeraldPrimary)
            }
        }
    }
}

@Composable
private fun AddGoalDialog(
    clubLabel: String,
    squad: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onAdd: (scorerId: String?, assistId: String?, isPen: Boolean, isOg: Boolean, minute: Int) -> Unit
) {
    var scorerId by remember { mutableStateOf(squad.firstOrNull()?.id) }
    var assistId by remember { mutableStateOf<String?>(null) }
    var isPen by remember { mutableStateOf(false) }
    var isOg by remember { mutableStateOf(false) }
    var minuteText by remember { mutableStateOf("45") }
    var step by remember { mutableIntStateOf(0) } // 0 = scorer, 1 = assist

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchSurface,
        title = {
            Text("Add $clubLabel Goal", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isPen, onClick = { isPen = !isPen; if (isPen) { isOg = false; assistId = null } }, label = { Text("Penalty") })
                    FilterChip(selected = isOg, onClick = { isOg = !isOg; if (isOg) { isPen = false; assistId = null } }, label = { Text("Own Goal") })
                    OutlinedTextField(
                        value = minuteText,
                        onValueChange = { if (it.length <= 3) minuteText = it.filter(Char::isDigit) },
                        label = { Text("Min") },
                        singleLine = true,
                        modifier = Modifier.width(72.dp)
                    )
                }
                if (!isOg) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = step == 0,
                            onClick = { step = 0 },
                            label = { Text("Scorer") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldContainer, selectedLabelColor = OnEmeraldContainer)
                        )
                        FilterChip(
                            selected = step == 1,
                            onClick = { step = 1 },
                            enabled = !isPen,
                            label = { Text("Assist (Optional)") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldContainer, selectedLabelColor = OnEmeraldContainer)
                        )
                    }
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        if (step == 1) {
                            item {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { assistId = null }.padding(vertical = 10.dp, horizontal = 6.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("No Assist", color = TextSecondary)
                                    if (assistId == null) Icon(Icons.Default.Check, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        items(squad, key = { it.id }) { p ->
                            val isSelected = if (step == 0) scorerId == p.id else assistId == p.id
                            val disabled = step == 1 && p.id == scorerId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(enabled = !disabled) {
                                        if (step == 0) {
                                            scorerId = p.id
                                            if (assistId == p.id) assistId = null
                                        } else {
                                            assistId = p.id
                                        }
                                    }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PositionCodeChip(p.position.code)
                                Text(
                                    text = p.fullName,
                                    color = if (disabled) TextMuted else TextPrimary,
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isSelected) Icon(Icons.Default.Check, null, tint = EmeraldPrimary, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val m = (minuteText.toIntOrNull() ?: 45).coerceIn(1, 120)
                    onAdd(scorerId, assistId, isPen, isOg, m)
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
            ) {
                Text("Add Goal", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
private fun MotmPickerDialog(
    homeClubName: String,
    awayClubName: String,
    homeSquad: List<PlayerEntity>,
    awaySquad: List<PlayerEntity>,
    selectedId: String?,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0 = home, 1 = away
    var query by remember { mutableStateOf("") }
    val activeSquad = (if (tab == 0) homeSquad else awaySquad).filter {
        query.isBlank() || it.fullName.contains(query, ignoreCase = true)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PitchSurface,
        title = {
            Text("Select Man of the Match", style = MaterialTheme.typography.titleLarge, color = TrophyGold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == 0,
                        onClick = { tab = 0 },
                        label = { Text(homeClubName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChelseaBlueContainer, selectedLabelColor = ChelseaBlue)
                    )
                    FilterChip(
                        selected = tab == 1,
                        onClick = { tab = 1 },
                        label = { Text(awayClubName, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = EmeraldContainer, selectedLabelColor = OnEmeraldContainer)
                    )
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search player name…") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = TextMuted) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(modifier = Modifier.heightIn(max = 300.dp)) {
                    items(activeSquad, key = { it.id }) { p ->
                        val isSel = p.id == selectedId
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelect(p.id) }
                                .padding(vertical = 10.dp, horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PositionCodeChip(p.position.code)
                            Text(
                                text = p.fullName,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isSel) TrophyGold else TextPrimary,
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = p.overall.toString(),
                                fontFamily = MonoFontFamily,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            if (isSel) Icon(Icons.Default.Star, null, tint = TrophyGold, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = TextSecondary) }
        }
    )
}
