package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SimVolatility
import com.example.data.seed.SeedCatalog
import com.example.ui.components.PitchCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatBadge
import com.example.ui.state.FootballUiState
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBlack
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

import androidx.compose.foundation.layout.size
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun SettingsScreen(
    state: FootballUiState,
    onUpdateSettings: (SimVolatility, Boolean) -> Unit,
    onRefreshDatabase: () -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onResetCareer: () -> Unit
) {
    val career = state.career ?: return
    val currentVol = runCatching { SimVolatility.valueOf(career.volatilityName) }.getOrDefault(SimVolatility.REALISTIC)
    var showResetConfirm by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(title = "Settings & Data", subtitle = "100% offline local SQLite storage")
        }

        // Career Info
        item {
            PitchCard(accentBorder = ChelseaBlue) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(career.careerName, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
                        Text("Season ${career.currentSeasonLabel} (Year ${career.currentSeasonNumber})", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    StatBadge("CHELSEA LOCKED", ChelseaBlueContainer, ChelseaBlue)
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Lock, null, tint = TextMuted)
                    Text("No transfer market or club switching allowed.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }

        // Simulation Preferences
        item {
            PitchCard {
                Text("AI SIMULATION ENGINE", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                Spacer(Modifier.height(8.dp))
                Text("Match Volatility", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SimVolatility.entries.forEach { mode ->
                        FilterChip(
                            selected = currentVol == mode,
                            onClick = { onUpdateSettings(mode, career.rotationEnabled) },
                            label = { Text(mode.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = EmeraldContainer,
                                selectedLabelColor = OnEmeraldContainer
                            )
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Squad Fatigue & Rotation", style = MaterialTheme.typography.labelLarge, color = TextPrimary)
                        Text("AI rests tired players during congested weeks.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                    Switch(
                        checked = career.rotationEnabled,
                        onCheckedChange = { onUpdateSettings(currentVol, it) },
                        colors = SwitchDefaults.colors(checkedThumbColor = PitchBlack, checkedTrackColor = EmeraldPrimary)
                    )
                }
            }
        }

        // Local Backup & Restore (SAF zero-permission!)
        item {
            PitchCard {
                Text("LOCAL BACKUP & RESTORE", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Export your entire Football Universe career (clubs, squads, fixtures, stats, awards, and season archives) as a local JSON file.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onExportBackup,
                        modifier = Modifier.weight(1f).testTag("export_backup_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary, contentColor = PitchBlack)
                    ) {
                        Icon(Icons.Default.CloudDownload, null)
                        Spacer(Modifier.width(6.dp))
                        Text("Export", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onImportBackup,
                        modifier = Modifier.weight(1f).testTag("import_backup_button"),
                        border = BorderStroke(1.dp, PitchBorder)
                    ) {
                        Icon(Icons.Default.CloudUpload, null, tint = EmeraldPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text("Restore", color = TextPrimary)
                    }
                }
            }
        }

        // Online Squad Database Refresh & Metadata
        item {
            val completeClubs = state.clubs.count { it.squadComplete }
            val incompleteClubs = state.clubs.size - completeClubs
            val metaSource = state.databaseMeta?.sourceName ?: SeedCatalog.SEED_SOURCE_NAME
            val metaDate = state.databaseMeta?.lastUpdatedAt?.takeIf { it > 0L }?.let {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(it))
            } ?: SeedCatalog.SEED_LAST_UPDATED_DATE

            PitchCard {
                Text("FOOTBALL DATABASE & ONLINE SYNC", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Source: $metaSource",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Text(
                    text = "Last Updated: $metaDate • ${state.clubs.size} Clubs • ${state.players.size} Players",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatBadge("$completeClubs COMPLETE", EmeraldContainer, OnEmeraldContainer)
                    StatBadge("$incompleteClubs INCOMPLETE", TrophyGoldContainer, TrophyGold)
                }
                Spacer(Modifier.height(8.dp))
                state.databaseMeta?.lastSyncMessage?.let { msg ->
                    Text(msg, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Spacer(Modifier.height(8.dp))
                }
                if (!state.hasApiKey) {
                    Text(
                        text = "Optional live sync uses API-Football v3. Configure FOOTBALL_DATA_API_KEY in the AI Studio Secrets panel. Offline gameplay requires no key or internet.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = onRefreshDatabase,
                    enabled = !state.isBusy,
                    modifier = Modifier.fillMaxWidth().testTag("refresh_database_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldContainer, contentColor = OnEmeraldContainer)
                ) {
                    if (state.isBusy) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = OnEmeraldContainer)
                    } else {
                        Icon(Icons.Default.Sync, contentDescription = null)
                    }
                    Spacer(Modifier.width(8.dp))
                    Text("Refresh Squads Online (Preserves Career)", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Database Verification & Transparency Notes
        item {
            PitchCard {
                Text("DATABASE STATS & DATA NOTES", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${state.clubs.size} Clubs • ${state.players.size} Real Players • ${state.archives.size} Archived Seasons",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                SeedCatalog.dataVerificationNotes.forEach { note ->
                    Text(
                        text = "• $note",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(Modifier.height(6.dp))
                }
            }
        }

        // Reset Career
        item {
            OutlinedButton(
                onClick = { showResetConfirm = true },
                modifier = Modifier.fillMaxWidth().testTag("reset_career_button"),
                border = BorderStroke(1.dp, LossCrimson.copy(alpha = 0.6f))
            ) {
                Icon(Icons.Default.DeleteForever, null, tint = LossCrimson)
                Spacer(Modifier.width(8.dp))
                Text("Reset Career & Return to Setup", color = LossCrimson)
            }
        }
        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = PitchSurface,
            title = { Text("Reset Entire Career?", color = LossCrimson) },
            text = { Text("This deletes all fixtures, player stats, awards, and archived seasons stored locally on this device. Export a backup first if you want to keep it.", color = TextSecondary) },
            confirmButton = {
                Button(
                    onClick = {
                        showResetConfirm = false
                        onResetCareer()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LossCrimson, contentColor = TextPrimary)
                ) { Text("Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel", color = TextSecondary) }
            }
        )
    }
}
