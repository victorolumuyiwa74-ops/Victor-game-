package com.example.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
@Entity(tableName = "careers")
data class CareerEntity(
    @PrimaryKey val id: Int = 1,
    val careerName: String,
    val startingSeason: String,
    val currentSeasonNumber: Int,
    val currentSeasonLabel: String,
    val controlledClubId: String = "chelsea",
    val volatilityName: String = SimVolatility.REALISTIC.name,
    val currentRoundIndex: Int = 1,
    val seasonCompleted: Boolean = false,
    val rotationEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "clubs")
data class ClubEntity(
    @PrimaryKey val id: String,
    val name: String,
    val shortName: String,
    val country: String,
    val domesticTier: String, // "PL", "CHAMP", "EUROPE"
    val reputation: Int,      // 1..100
    val attackStrength: Int,
    val midfieldStrength: Int,
    val defenseStrength: Int,
    val tacticalStyleName: String = TacticalStyle.BALANCED.name,
    val accentHex: String = "#22C55E",
    val isUserControlled: Boolean = false,
    val inPremierLeague: Boolean = false,
    val inChampionsLeague: Boolean = false,
    val inEuropaLeague: Boolean = false,
    val inConferenceLeague: Boolean = false,
    val squadComplete: Boolean = false,
    val dataSource: String = "Bundled 2026/27 Verified Seed",
    val lastUpdatedAt: Long = 0L
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "database_meta")
data class DatabaseMetaEntity(
    @PrimaryKey val id: Int = 1,
    val sourceName: String = "Bundled 2026/27 Verified Seed",
    val lastUpdatedAt: Long = 0L,
    val seasonLabel: String = "2026/27",
    val lastSyncMessage: String = "Offline database ready. Refresh online anytime with API-Football key.",
    val totalClubs: Int = 0,
    val totalPlayers: Int = 0,
    val completeClubs: Int = 0,
    val incompleteClubs: Int = 0
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "players",
    indices = [Index(value = ["clubId"])]
)
data class PlayerEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val clubId: String,
    val positionName: String,
    val overall: Int,
    val attacking: Int,
    val defending: Int,
    val passing: Int,
    val shooting: Int,
    val physical: Int,
    val goalkeeping: Int = 15,
    val form: Int = 72,       // 40..99 dynamic
    val fitness: Int = 96     // 50..100 dynamic
) {
    val position: Position
        get() = runCatching { Position.valueOf(positionName) }.getOrDefault(Position.CM)
}

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "fixtures",
    indices = [
        Index(value = ["seasonLabel", "competitionName"]),
        Index(value = ["roundOrder"]),
        Index(value = ["homeClubId"]),
        Index(value = ["awayClubId"])
    ]
)
data class FixtureEntity(
    @PrimaryKey val id: String,
    val seasonLabel: String,
    val competitionName: String,
    val stageName: String,
    val stageDetail: String,          // e.g. "Matchday 1", "League Phase MD 3", "Quarter-Final Leg 1"
    val roundOrder: Int,              // Global chronological round order (1..60)
    val matchdayNumber: Int,          // Competition-specific matchday/round number
    val tieId: String? = null,        // Shared across two-legged knockouts
    val legNumber: Int = 1,           // 1 or 2
    val homeClubId: String,
    val awayClubId: String,
    val homeScore: Int? = null,
    val awayScore: Int? = null,
    val homeExtraTimeScore: Int? = null,
    val awayExtraTimeScore: Int? = null,
    val homePensScore: Int? = null,
    val awayPensScore: Int? = null,
    val wentToExtraTime: Boolean = false,
    val wentToPenalties: Boolean = false,
    val winnerClubId: String? = null,
    val motmPlayerId: String? = null,
    val statusName: String = MatchStatus.SCHEDULED.name,
    val isChelseaMatch: Boolean = false,
    val isUserEntered: Boolean = false,
    val homePossession: Int? = null,
    val homeShots: Int? = null,
    val awayShots: Int? = null,
    val homeShotsOnTarget: Int? = null,
    val awayShotsOnTarget: Int? = null,
    val homeXg: Double? = null,
    val awayXg: Double? = null,
    val summaryNote: String? = null,
    val playedAt: Long? = null
) {
    val competition: CompetitionType
        get() = CompetitionType.valueOf(competitionName)
    val stage: FixtureStage
        get() = FixtureStage.valueOf(stageName)
    val status: MatchStatus
        get() = MatchStatus.valueOf(statusName)
    val isCompleted: Boolean
        get() = statusName == MatchStatus.COMPLETED.name
    val displayHomeScore: Int?
        get() = homeExtraTimeScore ?: homeScore
    val displayAwayScore: Int?
        get() = awayExtraTimeScore ?: awayScore
}

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "match_events",
    indices = [
        Index(value = ["fixtureId"]),
        Index(value = ["playerId"]),
        Index(value = ["seasonLabel", "competitionName"])
    ]
)
data class MatchEventEntity(
    @PrimaryKey val id: String,
    val fixtureId: String,
    val seasonLabel: String,
    val competitionName: String,
    val clubId: String,
    val playerId: String?,        // null allowed for Own Goal if unassigned
    val assistPlayerId: String? = null,
    val eventTypeName: String,    // GOAL, PENALTY_GOAL, OWN_GOAL
    val minute: Int = 45
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "player_match_stats",
    indices = [
        Index(value = ["fixtureId"]),
        Index(value = ["playerId"]),
        Index(value = ["seasonLabel", "competitionName"])
    ]
)
data class PlayerMatchStatEntity(
    @PrimaryKey val id: String,
    val fixtureId: String,
    val seasonLabel: String,
    val competitionName: String,
    val clubId: String,
    val playerId: String,
    val goals: Int = 0,
    val assists: Int = 0,
    val saves: Int = 0,
    val tackles: Int = 0,
    val keyPasses: Int = 0,
    val cleanSheet: Boolean = false,
    val rating: Double = 6.5,
    val isMotm: Boolean = false
)

@JsonClass(generateAdapter = true)
@Entity(
    tableName = "season_awards",
    indices = [Index(value = ["seasonLabel"])]
)
data class SeasonAwardEntity(
    @PrimaryKey val id: String,
    val seasonLabel: String,
    val awardTypeName: String,
    val playerId: String,
    val playerName: String,
    val clubId: String,
    val clubName: String,
    val primaryValue: String,   // e.g. "28 Goals" or "92.4 Score"
    val breakdown: String       // Transparent formula breakdown
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "season_archives")
data class SeasonArchiveEntity(
    @PrimaryKey val seasonLabel: String,
    val seasonNumber: Int,
    val premierLeagueWinnerId: String,
    val premierLeagueWinnerName: String,
    val championsLeagueWinnerId: String?,
    val championsLeagueWinnerName: String?,
    val europaLeagueWinnerId: String?,
    val europaLeagueWinnerName: String?,
    val conferenceLeagueWinnerId: String?,
    val conferenceLeagueWinnerName: String?,
    val faCupWinnerId: String?,
    val faCupWinnerName: String?,
    val carabaoCupWinnerId: String?,
    val carabaoCupWinnerName: String?,
    val communityShieldWinnerId: String?,
    val communityShieldWinnerName: String?,
    val chelseaPlPosition: Int,
    val chelseaPlPoints: Int,
    val chelseaRecord: String, // e.g. "21W 9D 8L"
    val finalPlTableJson: String,
    val awardsJson: String,
    val chelseaResultsJson: String,
    val topStatsJson: String,
    val archivedAt: Long = System.currentTimeMillis()
)

// Computed projection models (non-Entity)
@JsonClass(generateAdapter = true)
data class StandingRow(
    val position: Int,
    val clubId: String,
    val clubName: String,
    val clubShortName: String,
    val played: Int,
    val won: Int,
    val drawn: Int,
    val lost: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val goalDifference: Int,
    val points: Int,
    val form: List<String> = emptyList(), // Last 5: W, D, L
    val statusNote: String = ""
)

@JsonClass(generateAdapter = true)
data class PlayerStatRow(
    val playerId: String,
    val playerName: String,
    val clubId: String,
    val clubName: String,
    val positionCode: String,
    val appearances: Int,
    val goals: Int,
    val assists: Int,
    val motmCount: Int,
    val cleanSheets: Int,
    val saves: Int,
    val averageRating: Double,
    val pSeasonScore: Double = 0.0
)

@JsonClass(generateAdapter = true)
data class ArchivedMatchSummary(
    val competitionName: String,
    val stageDetail: String,
    val homeClubName: String,
    val awayClubName: String,
    val scoreLine: String,
    val motmName: String?
)

@JsonClass(generateAdapter = true)
data class RecordHighlight(
    val title: String,
    val value: String,
    val subject: String,
    val detail: String,
    val playerId: String? = null,
    val clubId: String? = null
)

@JsonClass(generateAdapter = true)
data class FullCareerBackup(
    val version: Int = 2,
    val exportedAt: Long,
    val career: CareerEntity,
    val clubs: List<ClubEntity>,
    val players: List<PlayerEntity>,
    val fixtures: List<FixtureEntity>,
    val matchEvents: List<MatchEventEntity>,
    val playerMatchStats: List<PlayerMatchStatEntity>,
    val awards: List<SeasonAwardEntity>,
    val archives: List<SeasonArchiveEntity>,
    val databaseMeta: DatabaseMetaEntity? = null
)
