package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SimVolatility
import com.example.ui.components.PitchCard
import com.example.ui.components.StatBadge
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CareerSetupScreen(
    isBusy: Boolean,
    errorMessage: String?,
    onStartCareer: (String, String, SimVolatility, Boolean) -> Unit
) {
    var careerName by rememberSaveable { mutableStateOf("Chelsea FC Career") }
    var startingSeason by rememberSaveable { mutableStateOf("2026/27") }
    var volatility by rememberSaveable { mutableStateOf(SimVolatility.REALISTIC) }
    var rotationEnabled by rememberSaveable { mutableStateOf(true) }

    val seasons = listOf("2026/27", "2027/28", "2028/29")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        PitchSurfaceVariant,
                        PitchBlack,
                        PitchBlack
                    )
                )
            )
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Brand Hero Banner (no photos, crisp geometric identity)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(EmeraldContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.SportsSoccer,
                        contentDescription = "Football Universe",
                        tint = EmeraldPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Column {
                    Text(
                        text = "FOOTBALL UNIVERSE",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontFamily = DisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        ),
                        color = TextPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CloudOff,
                            contentDescription = "Offline",
                            tint = EmeraldPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "100% Offline Career & AI Simulation Engine",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnEmeraldContainer
                        )
                    }
                }
            }

            Text(
                text = "Play every Chelsea FC fixture in eFootball and record results manually. The local AI manages every other club, European league phase, cup draw, player stat, and award.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )

            // Locked Club Card
            PitchCard(accentBorder = ChelseaBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ChelseaBlueContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = "Chelsea FC",
                                tint = ChelseaBlue,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "USER-CONTROLLED CLUB",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                            Text(
                                text = "Chelsea FC",
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary
                            )
                            Text(
                                text = "Premier League • FA Cup • Carabao Cup",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                    StatBadge(
                        text = "LOCKED",
                        containerColor = ChelseaBlueContainer,
                        contentColor = ChelseaBlue
                    )
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "No club switching • No transfer market • All other clubs AI-controlled",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            // Career Configuration
            PitchCard {
                Text(
                    text = "CAREER DETAILS",
                    style = MaterialTheme.typography.labelSmall,
                    color = EmeraldPrimary
                )
                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = careerName,
                    onValueChange = { careerName = it },
                    label = { Text("Career Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("career_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = EmeraldPrimary,
                        unfocusedBorderColor = PitchBorder,
                        focusedLabelColor = EmeraldPrimary,
                        unfocusedLabelColor = TextSecondary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = EmeraldPrimary
                    )
                )

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "Starting Season",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    seasons.forEach { season ->
                        val selected = startingSeason == season
                        FilterChip(
                            selected = selected,
                            onClick = { startingSeason = season },
                            label = { Text(season) },
                            modifier = Modifier.testTag("season_chip_$season"),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                Text(
                    text = "AI Simulation Volatility",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimVolatility.entries.forEach { mode ->
                        val selected = volatility == mode
                        FilterChip(
                            selected = selected,
                            onClick = { volatility = mode },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer
                            )
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Squad Fatigue & Rotation",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary
                        )
                        Text(
                            text = "AI clubs rotate squads during congested weeks and early cups.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = rotationEnabled,
                        onCheckedChange = { rotationEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PitchBlack,
                            checkedTrackColor = EmeraldPrimary
                        )
                    )
                }
            }

            // Verified Database Summary Card
            Surface(
                shape = MaterialTheme.shapes.small,
                color = PitchSurface,
                border = BorderStroke(1.dp, PitchBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "BUNDLED 2026/27 OFFLINE DATABASE",
                        style = MaterialTheme.typography.labelSmall,
                        color = EmeraldPrimary
                    )
                    Text(
                        text = "• 20 Premier League clubs (380 fixtures, 19H / 19A)\n" +
                            "• 36 Champions League, 16 Europa League, 12 Conference League clubs\n" +
                            "• 32 English clubs across FA Cup, Carabao Cup & Community Shield\n" +
                            "• Custom assignment active: Enzo Fernández → Manchester City",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Button(
                onClick = { onStartCareer(careerName, startingSeason, volatility, rotationEnabled) },
                enabled = !isBusy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_career_button"),
                shape = MaterialTheme.shapes.medium,
                colors = ButtonDefaults.buttonColors(
                    containerColor = EmeraldPrimary,
                    contentColor = PitchBlack
                )
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = PitchBlack,
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(10.dp))
                    Text("Generating Universe Fixtures…", fontWeight = FontWeight.Bold)
                } else {
                    Icon(Icons.Default.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("START CAREER", fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
