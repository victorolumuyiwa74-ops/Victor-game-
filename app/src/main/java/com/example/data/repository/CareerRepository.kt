package com.example.data.repository

import com.example.data.backup.CareerBackupManager
import com.example.data.db.FootballDao
import com.example.data.model.ArchivedMatchSummary
import com.example.data.model.CareerEntity
import com.example.data.model.ClubEntity
import com.example.data.model.CompetitionType
import com.example.data.model.DatabaseMetaEntity
import com.example.data.model.EventType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.data.model.FullCareerBackup
import com.example.data.model.MatchEventEntity
import com.example.data.model.MatchStatus
import com.example.data.model.PlayerEntity
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.Position
import com.example.data.model.PositionGroup
import com.example.data.model.SeasonArchiveEntity
import com.example.data.model.SeasonAwardEntity
import com.example.data.model.SimVolatility
import com.example.data.remote.OnlineDatabaseUpdater
import com.example.data.remote.SquadRefreshOutcome
import com.example.data.seed.SeedCatalog
import com.example.engine.AwardsCalculator
import com.example.engine.FixtureGenerator
import com.example.engine.MatchSimulationEngine
import com.example.engine.StandingsCalculator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.util.UUID
import kotlin.math.roundToInt
import kotlin.random.Random

data class ManualGoalInput(
    val clubId: String,
    val scorerPlayerId: String?, // null = Own Goal
    val assistPlayerId: String?, // null = unassisted
    val isPenaltyGoal: Boolean = false,
    val isOwnGoal: Boolean = false,
    val minute: Int = 45
)

data class ManualMatchResultInput(
    val fixtureId: String,
    val homeScore: Int,
    val awayScore: Int,
    val wentToExtraTime: Boolean = false,
    val wentToPenalties: Boolean = false,
    val homePensScore: Int? = null,
    val awayPensScore: Int? = null,
    val goals: List<ManualGoalInput>,
    val motmPlayerId: String
)

data class SimulationBatchReport(
    val simulatedCount: Int,
    val blockedByChelseaFixture: FixtureEntity? = null,
    val generatedNewRound: String? = null,
    val message: String
)

class CareerRepository(
    private val dao: FootballDao,
    private val simEngine: MatchSimulationEngine = MatchSimulationEngine(),
    private val onlineUpdater: OnlineDatabaseUpdater = OnlineDatabaseUpdater()
) {
    fun observeCareer(): Flow<CareerEntity?> = dao.observeCareer()
    fun observeClubs(): Flow<List<ClubEntity>> = dao.observeAllClubs()
    fun observePlayers(): Flow<List<PlayerEntity>> = dao.observeAllPlayers()
    fun observeFixtures(seasonLabel: String): Flow<List<FixtureEntity>> = dao.observeFixturesForSeason(seasonLabel)
    fun observeEvents(seasonLabel: String): Flow<List<MatchEventEntity>> = dao.observeEventsForSeason(seasonLabel)
    fun observeStats(seasonLabel: String): Flow<List<PlayerMatchStatEntity>> = dao.observeStatsForSeason(seasonLabel)
    fun observeAwards(): Flow<List<SeasonAwardEntity>> = dao.observeAllAwards()
    fun observeArchives(): Flow<List<SeasonArchiveEntity>> = dao.observeAllArchives()
    fun observeDatabaseMeta(): Flow<DatabaseMetaEntity?> = dao.observeDatabaseMeta()

    fun hasConfiguredApiKey(): Boolean = onlineUpdater.hasConfiguredKey()

    suspend fun createCareer(
        careerName: String,
        startingSeason: String,
        volatility: SimVolatility,
        rotationEnabled: Boolean
    ) = withContext(Dispatchers.IO) {
        dao.clearAllTables()

        val clubs = SeedCatalog.allClubs
        val players = SeedCatalog.allPlayers
        dao.upsertClubs(clubs)
        dao.upsertPlayers(players)
        dao.upsertDatabaseMeta(SeedCatalog.initialDatabaseMeta)

        val career = CareerEntity(
            id = 1,
            careerName = careerName.trim().ifEmpty { "Chelsea FC Universe" },
            startingSeason = startingSeason,
            currentSeasonNumber = 1,
            currentSeasonLabel = startingSeason,
            controlledClubId = "chelsea",
            volatilityName = volatility.name,
            currentRoundIndex = 0,
            seasonCompleted = false,
            rotationEnabled = rotationEnabled
        )
        dao.upsertCareer(career)

        generateSeasonOpeningFixtures(
            seasonLabel = startingSeason,
            clubs = clubs,
            plChampionId = "arsenal",
            faCupWinnerId = "man_city"
        )
    }

    private suspend fun generateSeasonOpeningFixtures(
        seasonLabel: String,
        clubs: List<ClubEntity>,
        plChampionId: String,
        faCupWinnerId: String
    ) {
        val fixtures = mutableListOf<FixtureEntity>()
        val seedRandom = Random(seasonLabel.hashCode() * 31 + clubs.size)

        // Community Shield opener
        fixtures.add(FixtureGenerator.generateCommunityShield(seasonLabel, plChampionId, faCupWinnerId))

        // Premier League (20 clubs, 38 matchdays = 380 fixtures)
        val plClubs = clubs.filter { it.inPremierLeague }
        if (plClubs.size == 20) {
            fixtures.addAll(FixtureGenerator.generatePremierLeagueFixtures(seasonLabel, plClubs, seedRandom))
        }

        // UEFA Champions League League Phase (36 clubs, 8 matches each)
        val uclClubs = clubs.filter { it.inChampionsLeague }
        if (uclClubs.size >= 8 && uclClubs.size % 2 == 0) {
            fixtures.addAll(
                FixtureGenerator.generateUefaLeaguePhase(
                    seasonLabel = seasonLabel,
                    competition = CompetitionType.CHAMPIONS_LEAGUE,
                    clubs = uclClubs,
                    matchesPerClub = 8,
                    roundOrders = FixtureGenerator.uclLeaguePhaseRounds,
                    random = seedRandom
                )
            )
        }

        // UEFA Europa League League Phase (16 clubs, 8 matches each)
        val uelClubs = clubs.filter { it.inEuropaLeague }
        if (uelClubs.size >= 8 && uelClubs.size % 2 == 0) {
            fixtures.addAll(
                FixtureGenerator.generateUefaLeaguePhase(
                    seasonLabel = seasonLabel,
                    competition = CompetitionType.EUROPA_LEAGUE,
                    clubs = uelClubs,
                    matchesPerClub = 8,
                    roundOrders = FixtureGenerator.uelLeaguePhaseRounds,
                    random = seedRandom
                )
            )
        }

        // UEFA Conference League League Phase (12 clubs, 6 matches each)
        val ueclClubs = clubs.filter { it.inConferenceLeague }
        if (ueclClubs.size >= 8 && ueclClubs.size % 2 == 0) {
            fixtures.addAll(
                FixtureGenerator.generateUefaLeaguePhase(
                    seasonLabel = seasonLabel,
                    competition = CompetitionType.CONFERENCE_LEAGUE,
                    clubs = ueclClubs,
                    matchesPerClub = 6,
                    roundOrders = FixtureGenerator.ueclLeaguePhaseRounds,
                    random = seedRandom
                )
            )
        }

        // Domestic Cups (32 English clubs: 20 PL + 12 Championship)
        val englishClubs = clubs.filter { it.country == "England" }.take(32).map { it.id }
        if (englishClubs.size == 32) {
            fixtures.addAll(
                FixtureGenerator.generateKnockoutRound(
                    seasonLabel = seasonLabel,
                    competition = CompetitionType.CARABAO_CUP,
                    stage = FixtureStage.ROUND_OF_32,
                    clubIds = englishClubs,
                    roundOrderLeg1 = 7,
                    twoLegged = false,
                    seededPairs = false,
                    matchdayNum = 1,
                    random = Random((seasonLabel + "CARABAO").hashCode())
                )
            )
            fixtures.addAll(
                FixtureGenerator.generateKnockoutRound(
                    seasonLabel = seasonLabel,
                    competition = CompetitionType.FA_CUP,
                    stage = FixtureStage.ROUND_OF_32,
                    clubIds = englishClubs,
                    roundOrderLeg1 = 19,
                    twoLegged = false,
                    seededPairs = false,
                    matchdayNum = 1,
                    random = Random((seasonLabel + "FACUP").hashCode())
                )
            )
        }

        dao.upsertFixtures(fixtures)
    }

    /**
     * Submits a manually entered Chelsea FC match result from eFootball.
     * Validates goal counts, preserves user's MOTM selection verbatim, prevents duplicates.
     */
    suspend fun submitChelseaResult(input: ManualMatchResultInput): Result<FixtureEntity> =
        withContext(Dispatchers.IO) {
            runCatching {
                val fixture = dao.getFixtureById(input.fixtureId)
                    ?: error("Fixture not found.")
                require(fixture.isChelseaMatch) {
                    "Manual result entry is only for Chelsea FC fixtures."
                }
                require(!fixture.isCompleted) {
                    "This Chelsea match result has already been recorded."
                }
                require(input.homeScore >= 0 && input.awayScore >= 0) {
                    "Scores cannot be negative."
                }

                val homeSquad = dao.getPlayersByClub(fixture.homeClubId)
                val awaySquad = dao.getPlayersByClub(fixture.awayClubId)
                val validPlayers = (homeSquad + awaySquad).associateBy { it.id }
                require(input.motmPlayerId in validPlayers) {
                    "Man of the Match must belong to Chelsea or the opponent squad."
                }

                val isKnockoutSingleOrLeg2 = fixture.stage in setOf(
                    FixtureStage.COMMUNITY_SHIELD_FINAL,
                    FixtureStage.UEFA_PLAYOFF,
                    FixtureStage.ROUND_OF_32,
                    FixtureStage.ROUND_OF_16,
                    FixtureStage.QUARTER_FINAL,
                    FixtureStage.SEMI_FINAL,
                    FixtureStage.FINAL
                ) && (fixture.tieId == null || fixture.legNumber == 2)

                val firstLeg = if (fixture.tieId != null && fixture.legNumber == 2) {
                    dao.getFixturesByCompetition(fixture.seasonLabel, fixture.competitionName)
                        .find { it.tieId == fixture.tieId && it.legNumber == 1 }
                } else null

                val prevHomeAgg = firstLeg?.let {
                    if (it.homeClubId == fixture.homeClubId) (it.displayHomeScore ?: 0) else (it.displayAwayScore ?: 0)
                } ?: 0
                val prevAwayAgg = firstLeg?.let {
                    if (it.awayClubId == fixture.awayClubId) (it.displayAwayScore ?: 0) else (it.displayHomeScore ?: 0)
                } ?: 0

                val aggHome = prevHomeAgg + input.homeScore
                val aggAway = prevAwayAgg + input.awayScore

                if (isKnockoutSingleOrLeg2 && aggHome == aggAway) {
                    require(input.wentToPenalties && input.homePensScore != null && input.awayPensScore != null && input.homePensScore != input.awayPensScore) {
                        "Knockout tie is level on aggregate. Please enter penalty shootout score."
                    }
                }

                val homeGoalEntries = input.goals.filter { it.clubId == fixture.homeClubId }
                val awayGoalEntries = input.goals.filter { it.clubId == fixture.awayClubId }
                require(homeGoalEntries.size <= input.homeScore) {
                    "Home goalscorers (${homeGoalEntries.size}) cannot exceed home score (${input.homeScore})."
                }
                require(awayGoalEntries.size <= input.awayScore) {
                    "Away goalscorers (${awayGoalEntries.size}) cannot exceed away score (${input.awayScore})."
                }

                val events = mutableListOf<MatchEventEntity>()
                val goalCounts = mutableMapOf<String, Int>()
                val assistCounts = mutableMapOf<String, Int>()

                input.goals.forEachIndexed { idx, g ->
                    require(g.clubId == fixture.homeClubId || g.clubId == fixture.awayClubId) {
                        "Goal event must belong to either the home or away club."
                    }
                    if (!g.isOwnGoal && g.scorerPlayerId != null) {
                        val scorer = validPlayers[g.scorerPlayerId]
                            ?: error("Invalid goalscorer selected.")
                        require(scorer.clubId == g.clubId) {
                            "${scorer.fullName} does not belong to the scoring club."
                        }
                        goalCounts[g.scorerPlayerId] = (goalCounts[g.scorerPlayerId] ?: 0) + 1
                    }
                    if (g.isOwnGoal && g.scorerPlayerId != null) {
                        val ogPlayer = validPlayers[g.scorerPlayerId]
                            ?: error("Invalid own-goal player selected.")
                        require(ogPlayer.clubId != g.clubId) {
                            "An own goal must be credited to a player from the opposing club."
                        }
                    }
                    if (!g.isOwnGoal && !g.isPenaltyGoal && g.assistPlayerId != null) {
                        val assister = validPlayers[g.assistPlayerId]
                            ?: error("Invalid assist player selected.")
                        require(assister.clubId == g.clubId) {
                            "${assister.fullName} does not belong to the scoring club and cannot record this assist."
                        }
                        require(g.assistPlayerId != g.scorerPlayerId) { "A player cannot assist their own goal." }
                        assistCounts[g.assistPlayerId] = (assistCounts[g.assistPlayerId] ?: 0) + 1
                    }
                    events.add(
                        MatchEventEntity(
                            id = "${fixture.id}_uev_${idx}_${UUID.randomUUID().toString().take(6)}",
                            fixtureId = fixture.id,
                            seasonLabel = fixture.seasonLabel,
                            competitionName = fixture.competitionName,
                            clubId = g.clubId,
                            playerId = g.scorerPlayerId,
                            assistPlayerId = if (g.isOwnGoal || g.isPenaltyGoal) null else g.assistPlayerId,
                            eventTypeName = when {
                                g.isOwnGoal -> EventType.OWN_GOAL.name
                                g.isPenaltyGoal -> EventType.PENALTY_GOAL.name
                                else -> EventType.GOAL.name
                            },
                            minute = g.minute.coerceIn(1, 120)
                        )
                    )
                }

                val winnerClubId = when {
                    isKnockoutSingleOrLeg2 && input.wentToPenalties -> {
                        if ((input.homePensScore ?: 0) > (input.awayPensScore ?: 0)) fixture.homeClubId else fixture.awayClubId
                    }
                    isKnockoutSingleOrLeg2 -> {
                        if (aggHome > aggAway) fixture.homeClubId else fixture.awayClubId
                    }
                    input.homeScore > input.awayScore -> fixture.homeClubId
                    input.awayScore > input.homeScore -> fixture.awayClubId
                    else -> null
                }

                val homeWon = winnerClubId == fixture.homeClubId
                val awayWon = winnerClubId == fixture.awayClubId

                // Build appearance/stats records for participating XI + any scorer/assister/MOTM
                val involvedIds = (goalCounts.keys + assistCounts.keys + setOf(input.motmPlayerId))
                val homeLineup = (homeSquad.filter { it.id in involvedIds } + homeSquad.sortedByDescending { it.overall })
                    .distinctBy { it.id }.take(11.coerceAtLeast(homeSquad.count { it.id in involvedIds }))
                val awayLineup = (awaySquad.filter { it.id in involvedIds } + awaySquad.sortedByDescending { it.overall })
                    .distinctBy { it.id }.take(11.coerceAtLeast(awaySquad.count { it.id in involvedIds }))

                val stats = (homeLineup + awayLineup).distinctBy { it.id }.map { p ->
                    val g = goalCounts[p.id] ?: 0
                    val a = assistCounts[p.id] ?: 0
                    val isMotm = p.id == input.motmPlayerId
                    val isHome = p.clubId == fixture.homeClubId
                    val cs = (if (isHome) input.awayScore == 0 else input.homeScore == 0) &&
                        (p.position.group == PositionGroup.GOALKEEPER || p.position.group == PositionGroup.DEFENDER)
                    val won = if (isHome) homeWon else awayWon
                    val baseRating = 6.6 + g * 0.9 + a * 0.6 + (if (cs) 0.5 else 0.0) + (if (won) 0.3 else 0.0) + (if (isMotm) 1.0 else 0.0)
                    PlayerMatchStatEntity(
                        id = "${fixture.id}_ps_${p.id}",
                        fixtureId = fixture.id,
                        seasonLabel = fixture.seasonLabel,
                        competitionName = fixture.competitionName,
                        clubId = p.clubId,
                        playerId = p.id,
                        goals = g,
                        assists = a,
                        saves = if (p.position == Position.GK) (if (cs) 4 else 2) else 0,
                        cleanSheet = cs,
                        rating = ((baseRating.coerceIn(5.5, 9.8)) * 10.0).roundToInt() / 10.0,
                        isMotm = isMotm
                    )
                }

                // Update form gently based on user result
                val updatedPlayers = (homeSquad + awaySquad).map { p ->
                    val st = stats.find { it.playerId == p.id }
                    if (st != null) {
                        val delta = when {
                            st.isMotm -> 3
                            st.rating >= 7.8 -> 2
                            st.rating >= 7.0 -> 1
                            st.rating < 6.4 -> -1
                            else -> 0
                        }
                        p.copy(form = (p.form + delta).coerceIn(50, 97))
                    } else p
                }

                val summary = buildList {
                    add("Entered from eFootball")
                    if (input.wentToExtraTime && !input.wentToPenalties) add("AET")
                    if (input.wentToPenalties) add("Pens ${input.homePensScore}–${input.awayPensScore}")
                }.joinToString(" • ")

                val updatedFixture = fixture.copy(
                    homeScore = input.homeScore,
                    awayScore = input.awayScore,
                    homeExtraTimeScore = if (input.wentToExtraTime) input.homeScore else null,
                    awayExtraTimeScore = if (input.wentToExtraTime) input.awayScore else null,
                    homePensScore = if (input.wentToPenalties) input.homePensScore else null,
                    awayPensScore = if (input.wentToPenalties) input.awayPensScore else null,
                    wentToExtraTime = input.wentToExtraTime,
                    wentToPenalties = input.wentToPenalties,
                    winnerClubId = winnerClubId,
                    motmPlayerId = input.motmPlayerId,
                    statusName = MatchStatus.COMPLETED.name,
                    isUserEntered = true,
                    summaryNote = summary,
                    playedAt = System.currentTimeMillis()
                )

                dao.recordMatchResultAtomic(updatedFixture, events, stats, updatedPlayers)
                checkAndGenerateKnockoutDraws(fixture.seasonLabel)
                updatedFixture
            }
        }

    /**
     * Simulates all AI-only matches in the earliest pending round (or advances up to the next
     * unfinished Chelsea fixture). NEVER simulates Chelsea fixtures!
     */
    suspend fun simulateNextAiRound(): SimulationBatchReport = withContext(Dispatchers.IO) {
        val career = dao.getCareer() ?: return@withContext SimulationBatchReport(0, message = "No active career.")
        if (career.seasonCompleted) {
            return@withContext SimulationBatchReport(0, message = "Season is complete. Start next season to continue.")
        }
        val season = career.currentSeasonLabel
        val allFixtures = dao.getFixturesForSeason(season)
        val pending = allFixtures.filter { !it.isCompleted }.sortedBy { it.roundOrder }

        if (pending.isEmpty()) {
            val generated = checkAndGenerateKnockoutDraws(season)
            if (generated != null) {
                return@withContext SimulationBatchReport(0, generatedNewRound = generated, message = "Generated $generated")
            }
            return@withContext SimulationBatchReport(0, message = "All fixtures complete! End Season to generate awards.")
        }

        val earliestRound = pending.first().roundOrder
        val roundFixtures = pending.filter { it.roundOrder == earliestRound }
        val aiInRound = roundFixtures.filter { !it.isChelseaMatch }
        val chelseaInRound = roundFixtures.firstOrNull { it.isChelseaMatch }

        val volatility = runCatching { SimVolatility.valueOf(career.volatilityName) }.getOrDefault(SimVolatility.REALISTIC)
        val clubsMap = dao.getAllClubs().associateBy { it.id }
        val playersByClub = dao.getAllPlayers().groupBy { it.clubId }.mapValues { it.value.toMutableList() }
        val allById = allFixtures.associateBy { it.id }

        var simCount = 0
        for (fx in aiInRound) {
            val homeClub = clubsMap[fx.homeClubId] ?: continue
            val awayClub = clubsMap[fx.awayClubId] ?: continue
            val homeSquad = playersByClub[homeClub.id].orEmpty()
            val awaySquad = playersByClub[awayClub.id].orEmpty()
            if (homeSquad.isEmpty() || awaySquad.isEmpty()) continue

            val firstLeg = if (fx.tieId != null && fx.legNumber == 2) {
                allFixtures.find { it.tieId == fx.tieId && it.legNumber == 1 }
            } else null

            val result = simEngine.simulateMatch(
                fixture = fx,
                homeClub = homeClub,
                awayClub = awayClub,
                homeSquad = homeSquad,
                awaySquad = awaySquad,
                volatility = volatility,
                rotationEnabled = career.rotationEnabled,
                firstLegFixture = firstLeg
            )
            dao.recordMatchResultAtomic(result.updatedFixture, result.events, result.playerStats, result.updatedPlayers)

            // Update local squad snapshot for subsequent games in the batch
            result.updatedPlayers.forEach { up ->
                val list = playersByClub[up.clubId]
                val idx = list?.indexOfFirst { it.id == up.id } ?: -1
                if (list != null && idx >= 0) list[idx] = up
            }
            simCount++
        }

        val generated = checkAndGenerateKnockoutDraws(season)

        // Advance pointer only if no pending Chelsea match blocks this round
        val remainingChelsea = chelseaInRound ?: dao.getFixturesForSeason(season)
            .filter { !it.isCompleted && it.isChelseaMatch && it.roundOrder <= earliestRound }
            .minByOrNull { it.roundOrder }

        val updatedRound = if (remainingChelsea == null) earliestRound + 1 else earliestRound
        dao.upsertCareer(career.copy(currentRoundIndex = updatedRound))

        val msg = buildString {
            if (simCount > 0) append("Simulated $simCount AI match${if (simCount == 1) "" else "es"}.")
            if (remainingChelsea != null) {
                if (isNotEmpty()) append(" ")
                append("Waiting for your Chelsea result.")
            }
            if (generated != null) {
                if (isNotEmpty()) append(" ")
                append("New draw: $generated.")
            }
            if (isEmpty()) append("No AI fixtures pending in this round.")
        }

        SimulationBatchReport(
            simulatedCount = simCount,
            blockedByChelseaFixture = remainingChelsea,
            generatedNewRound = generated,
            message = msg
        )
    }

    /**
     * Simulates all AI matches strictly BEFORE the next unfinished Chelsea fixture,
     * stopping automatically right when it is your turn to play Chelsea in eFootball.
     */
    suspend fun simulateUntilNextChelseaMatch(): SimulationBatchReport = withContext(Dispatchers.IO) {
        var totalSim = 0
        var lastGenerated: String? = null
        var safetyCounter = 0

        while (safetyCounter < 80) {
            safetyCounter++
            val career = dao.getCareer() ?: break
            val all = dao.getFixturesForSeason(career.currentSeasonLabel)
            val pending = all.filter { !it.isCompleted }.sortedBy { it.roundOrder }
            if (pending.isEmpty()) {
                val gen = checkAndGenerateKnockoutDraws(career.currentSeasonLabel)
                if (gen != null) {
                    lastGenerated = gen
                    continue
                }
                break
            }
            val earliest = pending.first().roundOrder
            val roundFixtures = pending.filter { it.roundOrder == earliest }
            val hasAi = roundFixtures.any { !it.isChelseaMatch }
            val chelseaPending = roundFixtures.firstOrNull { it.isChelseaMatch }

            if (!hasAi && chelseaPending != null) {
                return@withContext SimulationBatchReport(
                    simulatedCount = totalSim,
                    blockedByChelseaFixture = chelseaPending,
                    generatedNewRound = lastGenerated,
                    message = if (totalSim > 0) "Simulated $totalSim AI matches. Ready for Chelsea fixture."
                    else "Waiting for your Chelsea result before advancing."
                )
            }

            val step = simulateNextAiRound()
            totalSim += step.simulatedCount
            if (step.generatedNewRound != null) lastGenerated = step.generatedNewRound
            if (step.blockedByChelseaFixture != null) {
                return@withContext SimulationBatchReport(
                    simulatedCount = totalSim,
                    blockedByChelseaFixture = step.blockedByChelseaFixture,
                    generatedNewRound = lastGenerated,
                    message = "Simulated $totalSim AI matches. Ready for Chelsea fixture."
                )
            }
            if (step.simulatedCount == 0 && step.generatedNewRound == null) break
        }

        SimulationBatchReport(
            simulatedCount = totalSim,
            blockedByChelseaFixture = null,
            generatedNewRound = lastGenerated,
            message = if (totalSim > 0) "Simulated $totalSim AI matches." else "Season complete! Ready to generate awards."
        )
    }

    /**
     * Progresses European & domestic cup brackets automatically when all fixtures in a stage complete.
     */
    suspend fun checkAndGenerateKnockoutDraws(seasonLabel: String): String? = withContext(Dispatchers.IO) {
        val allClubs = dao.getAllClubs()
        val fixtures = dao.getFixturesForSeason(seasonLabel)
        val newDraws = mutableListOf<String>()

        fun hasStage(comp: CompetitionType, stage: FixtureStage) =
            fixtures.any { it.competitionName == comp.name && it.stageName == stage.name }

        fun stageComplete(comp: CompetitionType, stage: FixtureStage): Boolean {
            val st = fixtures.filter { it.competitionName == comp.name && it.stageName == stage.name }
            return st.isNotEmpty() && st.all { it.isCompleted }
        }

        fun stageWinners(comp: CompetitionType, stage: FixtureStage): List<String> {
            val st = fixtures.filter { it.competitionName == comp.name && it.stageName == stage.name }
            // Single-leg or Leg-2 deciders carry winnerClubId
            return st.filter { it.tieId == null || it.legNumber == 2 }
                .mapNotNull { it.winnerClubId }
                .distinct()
        }

        // === CHAMPIONS LEAGUE (36-club Swiss format) ===
        if (stageComplete(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.UEFA_LEAGUE_PHASE) &&
            !hasStage(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.UEFA_PLAYOFF)
        ) {
            val uclClubs = allClubs.filter { it.inChampionsLeague }
            val table = StandingsCalculator.computeTable(uclClubs, fixtures, CompetitionType.CHAMPIONS_LEAGUE)
            val playoffClubs = table.drop(8).take(16).map { it.clubId }
            if (playoffClubs.size >= 4) {
                val poFixtures = FixtureGenerator.generateKnockoutRound(
                    seasonLabel, CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.UEFA_PLAYOFF,
                    playoffClubs, roundOrderLeg1 = 30, roundOrderLeg2 = 32, twoLegged = true, seededPairs = true, matchdayNum = 9
                )
                dao.upsertFixtures(poFixtures)
                newDraws.add("UCL Play-Off Round")
            }
        }
        if (stageComplete(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.UEFA_PLAYOFF) &&
            !hasStage(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.ROUND_OF_16)
        ) {
            val uclClubs = allClubs.filter { it.inChampionsLeague }
            val table = StandingsCalculator.computeTable(uclClubs, fixtures, CompetitionType.CHAMPIONS_LEAGUE)
            val top8 = table.take(8).map { it.clubId }
            val poWinners = stageWinners(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.UEFA_PLAYOFF)
            val r16Teams = (top8 + poWinners).distinct()
            if (r16Teams.size >= 4) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.ROUND_OF_16,
                        r16Teams, roundOrderLeg1 = 35, roundOrderLeg2 = 38, twoLegged = true, seededPairs = true, matchdayNum = 11
                    )
                )
                newDraws.add("UCL Round of 16")
            }
        }
        if (stageComplete(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.ROUND_OF_16) &&
            !hasStage(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.QUARTER_FINAL)
        ) {
            val teams = stageWinners(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.ROUND_OF_16)
            if (teams.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.QUARTER_FINAL,
                        teams, roundOrderLeg1 = 41, roundOrderLeg2 = 44, twoLegged = true, seededPairs = false, matchdayNum = 13
                    )
                )
                newDraws.add("UCL Quarter-Finals")
            }
        }
        if (stageComplete(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.QUARTER_FINAL) &&
            !hasStage(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.SEMI_FINAL)
        ) {
            val teams = stageWinners(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.QUARTER_FINAL)
            if (teams.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.SEMI_FINAL,
                        teams, roundOrderLeg1 = 47, roundOrderLeg2 = 50, twoLegged = true, seededPairs = false, matchdayNum = 15
                    )
                )
                newDraws.add("UCL Semi-Finals")
            }
        }
        if (stageComplete(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.SEMI_FINAL) &&
            !hasStage(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.FINAL)
        ) {
            val teams = stageWinners(CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.SEMI_FINAL)
            if (teams.size == 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CHAMPIONS_LEAGUE, FixtureStage.FINAL,
                        teams, roundOrderLeg1 = 54, twoLegged = false, seededPairs = true, matchdayNum = 17
                    )
                )
                newDraws.add("UCL Final")
            }
        }

        // === EUROPA LEAGUE ===
        if (stageComplete(CompetitionType.EUROPA_LEAGUE, FixtureStage.UEFA_LEAGUE_PHASE) &&
            !hasStage(CompetitionType.EUROPA_LEAGUE, FixtureStage.QUARTER_FINAL)
        ) {
            val uelClubs = allClubs.filter { it.inEuropaLeague }
            val top8 = StandingsCalculator.computeTable(uelClubs, fixtures, CompetitionType.EUROPA_LEAGUE).take(8).map { it.clubId }
            if (top8.size >= 4) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.EUROPA_LEAGUE, FixtureStage.QUARTER_FINAL,
                        top8, roundOrderLeg1 = 40, roundOrderLeg2 = 43, twoLegged = true, seededPairs = true, matchdayNum = 9
                    )
                )
                newDraws.add("UEL Quarter-Finals")
            }
        }
        if (stageComplete(CompetitionType.EUROPA_LEAGUE, FixtureStage.QUARTER_FINAL) &&
            !hasStage(CompetitionType.EUROPA_LEAGUE, FixtureStage.SEMI_FINAL)
        ) {
            val teams = stageWinners(CompetitionType.EUROPA_LEAGUE, FixtureStage.QUARTER_FINAL)
            if (teams.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.EUROPA_LEAGUE, FixtureStage.SEMI_FINAL,
                        teams, roundOrderLeg1 = 46, roundOrderLeg2 = 49, twoLegged = true, seededPairs = false, matchdayNum = 11
                    )
                )
                newDraws.add("UEL Semi-Finals")
            }
        }
        if (stageComplete(CompetitionType.EUROPA_LEAGUE, FixtureStage.SEMI_FINAL) &&
            !hasStage(CompetitionType.EUROPA_LEAGUE, FixtureStage.FINAL)
        ) {
            val teams = stageWinners(CompetitionType.EUROPA_LEAGUE, FixtureStage.SEMI_FINAL)
            if (teams.size == 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.EUROPA_LEAGUE, FixtureStage.FINAL,
                        teams, roundOrderLeg1 = 53, twoLegged = false, seededPairs = true, matchdayNum = 13
                    )
                )
                newDraws.add("UEL Final")
            }
        }

        // === CONFERENCE LEAGUE ===
        if (stageComplete(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.UEFA_LEAGUE_PHASE) &&
            !hasStage(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.QUARTER_FINAL)
        ) {
            val ueclClubs = allClubs.filter { it.inConferenceLeague }
            val top8 = StandingsCalculator.computeTable(ueclClubs, fixtures, CompetitionType.CONFERENCE_LEAGUE).take(8).map { it.clubId }
            if (top8.size >= 4) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CONFERENCE_LEAGUE, FixtureStage.QUARTER_FINAL,
                        top8, roundOrderLeg1 = 40, roundOrderLeg2 = 43, twoLegged = true, seededPairs = true, matchdayNum = 7
                    )
                )
                newDraws.add("UECL Quarter-Finals")
            }
        }
        if (stageComplete(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.QUARTER_FINAL) &&
            !hasStage(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.SEMI_FINAL)
        ) {
            val teams = stageWinners(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.QUARTER_FINAL)
            if (teams.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CONFERENCE_LEAGUE, FixtureStage.SEMI_FINAL,
                        teams, roundOrderLeg1 = 46, roundOrderLeg2 = 49, twoLegged = true, seededPairs = false, matchdayNum = 9
                    )
                )
                newDraws.add("UECL Semi-Finals")
            }
        }
        if (stageComplete(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.SEMI_FINAL) &&
            !hasStage(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.FINAL)
        ) {
            val teams = stageWinners(CompetitionType.CONFERENCE_LEAGUE, FixtureStage.SEMI_FINAL)
            if (teams.size == 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CONFERENCE_LEAGUE, FixtureStage.FINAL,
                        teams, roundOrderLeg1 = 52, twoLegged = false, seededPairs = true, matchdayNum = 11
                    )
                )
                newDraws.add("UECL Final")
            }
        }

        // === FA CUP (Single-leg progression) ===
        listOf(
            Triple(FixtureStage.ROUND_OF_32, FixtureStage.ROUND_OF_16, 28),
            Triple(FixtureStage.ROUND_OF_16, FixtureStage.QUARTER_FINAL, 36),
            Triple(FixtureStage.QUARTER_FINAL, FixtureStage.SEMI_FINAL, 45),
            Triple(FixtureStage.SEMI_FINAL, FixtureStage.FINAL, 55)
        ).forEachIndexed { idx, (prev, next, rOrder) ->
            if (stageComplete(CompetitionType.FA_CUP, prev) && !hasStage(CompetitionType.FA_CUP, next)) {
                val winners = stageWinners(CompetitionType.FA_CUP, prev)
                if (winners.size >= 2) {
                    dao.upsertFixtures(
                        FixtureGenerator.generateKnockoutRound(
                            seasonLabel, CompetitionType.FA_CUP, next, winners,
                            roundOrderLeg1 = rOrder, twoLegged = false, seededPairs = false, matchdayNum = idx + 2
                        )
                    )
                    newDraws.add("FA Cup ${next.label}")
                }
            }
        }

        // === CARABAO CUP (Two-legged SF!) ===
        if (stageComplete(CompetitionType.CARABAO_CUP, FixtureStage.ROUND_OF_32) &&
            !hasStage(CompetitionType.CARABAO_CUP, FixtureStage.ROUND_OF_16)
        ) {
            val w = stageWinners(CompetitionType.CARABAO_CUP, FixtureStage.ROUND_OF_32)
            if (w.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CARABAO_CUP, FixtureStage.ROUND_OF_16, w,
                        roundOrderLeg1 = 13, twoLegged = false, seededPairs = false, matchdayNum = 2
                    )
                )
                newDraws.add("Carabao Cup Round of 16")
            }
        }
        if (stageComplete(CompetitionType.CARABAO_CUP, FixtureStage.ROUND_OF_16) &&
            !hasStage(CompetitionType.CARABAO_CUP, FixtureStage.QUARTER_FINAL)
        ) {
            val w = stageWinners(CompetitionType.CARABAO_CUP, FixtureStage.ROUND_OF_16)
            if (w.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CARABAO_CUP, FixtureStage.QUARTER_FINAL, w,
                        roundOrderLeg1 = 22, twoLegged = false, seededPairs = false, matchdayNum = 3
                    )
                )
                newDraws.add("Carabao Cup Quarter-Finals")
            }
        }
        if (stageComplete(CompetitionType.CARABAO_CUP, FixtureStage.QUARTER_FINAL) &&
            !hasStage(CompetitionType.CARABAO_CUP, FixtureStage.SEMI_FINAL)
        ) {
            val w = stageWinners(CompetitionType.CARABAO_CUP, FixtureStage.QUARTER_FINAL)
            if (w.size >= 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CARABAO_CUP, FixtureStage.SEMI_FINAL, w,
                        roundOrderLeg1 = 29, roundOrderLeg2 = 33, twoLegged = true, seededPairs = false, matchdayNum = 4
                    )
                )
                newDraws.add("Carabao Cup Semi-Finals")
            }
        }
        if (stageComplete(CompetitionType.CARABAO_CUP, FixtureStage.SEMI_FINAL) &&
            !hasStage(CompetitionType.CARABAO_CUP, FixtureStage.FINAL)
        ) {
            val w = stageWinners(CompetitionType.CARABAO_CUP, FixtureStage.SEMI_FINAL)
            if (w.size == 2) {
                dao.upsertFixtures(
                    FixtureGenerator.generateKnockoutRound(
                        seasonLabel, CompetitionType.CARABAO_CUP, FixtureStage.FINAL, w,
                        roundOrderLeg1 = 39, twoLegged = false, seededPairs = true, matchdayNum = 6
                    )
                )
                newDraws.add("Carabao Cup Final")
            }
        }

        newDraws.joinToString(", ").ifEmpty { null }
    }

    /**
     * Ends the current season: generates all 12 awards, snapshots full archive (never erased!),
     * and flags seasonCompleted = true so the user can inspect awards before rolling to next season.
     */
    suspend fun endSeasonAndArchive(): Result<SeasonArchiveEntity> = withContext(Dispatchers.IO) {
        runCatching {
            val career = dao.getCareer() ?: error("No active career.")
            val season = career.currentSeasonLabel
            val fixtures = dao.getFixturesForSeason(season)
            val remaining = fixtures.filter { !it.isCompleted }
            require(remaining.isEmpty()) {
                "Complete all ${remaining.size} remaining fixtures before ending the season."
            }

            val allClubs = dao.getAllClubs()
            val clubsById = allClubs.associateBy { it.id }
            val playersById = dao.getAllPlayers().associateBy { it.id }
            val allStats = dao.getStatsForSeason(season)

            // Final PL Table
            val plClubs = allClubs.filter { it.inPremierLeague }
            val plTable = StandingsCalculator.computeTable(plClubs, fixtures, CompetitionType.PREMIER_LEAGUE)
            val plWinner = plTable.firstOrNull()

            fun finalWinnerId(comp: CompetitionType): String? {
                val stage = if (comp == CompetitionType.COMMUNITY_SHIELD) FixtureStage.COMMUNITY_SHIELD_FINAL else FixtureStage.FINAL
                return fixtures.firstOrNull { it.competitionName == comp.name && it.stageName == stage.name && it.isCompleted }?.winnerClubId
            }

            val uclW = finalWinnerId(CompetitionType.CHAMPIONS_LEAGUE)
            val uelW = finalWinnerId(CompetitionType.EUROPA_LEAGUE)
            val ueclW = finalWinnerId(CompetitionType.CONFERENCE_LEAGUE)
            val faW = finalWinnerId(CompetitionType.FA_CUP)
            val carW = finalWinnerId(CompetitionType.CARABAO_CUP)
            val csW = finalWinnerId(CompetitionType.COMMUNITY_SHIELD)

            // Generate & save 12 awards
            val awards = AwardsCalculator.generateSeasonAwards(season, allStats, playersById, clubsById)
            dao.deleteAwardsForSeason(season)
            dao.upsertAwards(awards)

            // Chelsea season summary
            val chelseaRow = plTable.find { it.clubId == "chelsea" }
            val chelseaMatches = fixtures.filter { it.isChelseaMatch && it.isCompleted }.sortedBy { it.roundOrder }.map { fx ->
                val h = clubsById[fx.homeClubId]?.name ?: fx.homeClubId
                val a = clubsById[fx.awayClubId]?.name ?: fx.awayClubId
                val score = buildString {
                    append("${fx.displayHomeScore ?: 0}–${fx.displayAwayScore ?: 0}")
                    if (fx.wentToPenalties) append(" (${fx.homePensScore}–${fx.awayPensScore}p)")
                    else if (fx.wentToExtraTime) append(" (AET)")
                }
                ArchivedMatchSummary(
                    competitionName = fx.competition.displayName,
                    stageDetail = fx.stageDetail,
                    homeClubName = h,
                    awayClubName = a,
                    scoreLine = score,
                    motmName = fx.motmPlayerId?.let { playersById[it]?.fullName }
                )
            }

            val topStats = AwardsCalculator.computePlayerStats(allStats, playersById, clubsById, null)
                .sortedByDescending { it.pSeasonScore }
                .take(25)

            val archive = SeasonArchiveEntity(
                seasonLabel = season,
                seasonNumber = career.currentSeasonNumber,
                premierLeagueWinnerId = plWinner?.clubId ?: "arsenal",
                premierLeagueWinnerName = plWinner?.clubName ?: "Arsenal",
                championsLeagueWinnerId = uclW,
                championsLeagueWinnerName = uclW?.let { clubsById[it]?.name },
                europaLeagueWinnerId = uelW,
                europaLeagueWinnerName = uelW?.let { clubsById[it]?.name },
                conferenceLeagueWinnerId = ueclW,
                conferenceLeagueWinnerName = ueclW?.let { clubsById[it]?.name },
                faCupWinnerId = faW,
                faCupWinnerName = faW?.let { clubsById[it]?.name },
                carabaoCupWinnerId = carW,
                carabaoCupWinnerName = carW?.let { clubsById[it]?.name },
                communityShieldWinnerId = csW,
                communityShieldWinnerName = csW?.let { clubsById[it]?.name },
                chelseaPlPosition = chelseaRow?.position ?: 0,
                chelseaPlPoints = chelseaRow?.points ?: 0,
                chelseaRecord = chelseaRow?.let { "${it.won}W ${it.drawn}D ${it.lost}L" } ?: "0W 0D 0L",
                finalPlTableJson = CareerBackupManager.encodeStandings(plTable),
                awardsJson = CareerBackupManager.encodeAwards(awards),
                chelseaResultsJson = CareerBackupManager.encodeMatchSummaries(chelseaMatches),
                topStatsJson = CareerBackupManager.encodePlayerStats(topStats)
            )
            dao.upsertArchive(archive)
            dao.upsertCareer(career.copy(seasonCompleted = true))
            archive
        }
    }

    /**
     * Rolls the career into the next season using dynamic European qualification from the
     * previous season's final Premier League standings & cup winners. Never erases archives!
     */
    suspend fun startNextSeason(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val career = dao.getCareer() ?: error("No active career.")
            require(career.seasonCompleted) {
                "End the current season first to archive history and generate awards."
            }

            val nextNumber = career.currentSeasonNumber + 1
            val nextLabel = incrementSeasonLabel(career.currentSeasonLabel)

            val prevSeason = career.currentSeasonLabel
            val prevFixtures = dao.getFixturesForSeason(prevSeason)
            val allClubs = dao.getAllClubs()
            val plClubs = allClubs.filter { it.inPremierLeague }
            val finalPlTable = StandingsCalculator.computeTable(plClubs, prevFixtures, CompetitionType.PREMIER_LEAGUE)

            val plChampId = finalPlTable.firstOrNull()?.clubId ?: "arsenal"
            val faWinnerId = prevFixtures.firstOrNull {
                it.competitionName == CompetitionType.FA_CUP.name && it.stageName == FixtureStage.FINAL.name
            }?.winnerClubId ?: plChampId
            val carWinnerId = prevFixtures.firstOrNull {
                it.competitionName == CompetitionType.CARABAO_CUP.name && it.stageName == FixtureStage.FINAL.name
            }?.winnerClubId
            val uclWinnerId = prevFixtures.firstOrNull {
                it.competitionName == CompetitionType.CHAMPIONS_LEAGUE.name && it.stageName == FixtureStage.FINAL.name
            }?.winnerClubId
            val uelWinnerId = prevFixtures.firstOrNull {
                it.competitionName == CompetitionType.EUROPA_LEAGUE.name && it.stageName == FixtureStage.FINAL.name
            }?.winnerClubId

            // Recompute English European qualification STRICTLY from league standings + cup wins
            val englishUcl = mutableSetOf<String>()
            englishUcl.addAll(finalPlTable.take(4).map { it.clubId })
            if (uclWinnerId != null && allClubs.any { it.id == uclWinnerId && it.country == "England" }) {
                englishUcl.add(uclWinnerId)
            }
            if (uelWinnerId != null && allClubs.any { it.id == uelWinnerId && it.country == "England" }) {
                englishUcl.add(uelWinnerId)
            }
            // Keep English UCL representation to 5 clubs max by adding 5th PL team if room
            if (englishUcl.size < 5) {
                finalPlTable.map { it.clubId }.firstOrNull { it !in englishUcl }?.let { englishUcl.add(it) }
            }

            val englishUel = mutableSetOf<String>()
            if (faWinnerId !in englishUcl && allClubs.any { it.id == faWinnerId && it.country == "England" }) {
                englishUel.add(faWinnerId)
            }
            for (row in finalPlTable) {
                if (englishUel.size >= 3) break
                if (row.clubId !in englishUcl && row.clubId !in englishUel) {
                    englishUel.add(row.clubId)
                }
            }

            val englishUecl = mutableSetOf<String>()
            if (carWinnerId != null && carWinnerId !in englishUcl && carWinnerId !in englishUel &&
                allClubs.any { it.id == carWinnerId && it.country == "England" }
            ) {
                englishUecl.add(carWinnerId)
            }
            if (englishUecl.isEmpty()) {
                finalPlTable.map { it.clubId }.firstOrNull { it !in englishUcl && it !in englishUel }?.let {
                    englishUecl.add(it)
                }
            }

            // Rebalance non-English European pools so UCL=36, UEL=16, UECL=12
            val nonEngUcl = allClubs.filter { it.country != "England" && it.inChampionsLeague }.map { it.id }
            val nonEngUel = allClubs.filter { it.country != "England" && it.inEuropaLeague }.map { it.id }
            val nonEngUecl = allClubs.filter { it.country != "England" && it.inConferenceLeague }.map { it.id }
            val extraEurope = allClubs.filter { it.country != "England" }.sortedByDescending { it.reputation }.map { it.id }

            val targetUcl = (englishUcl + nonEngUcl + extraEurope).distinct().take(36).toSet()
            val targetUel = (englishUel + nonEngUel + extraEurope.filter { it !in targetUcl })
                .distinct().filter { it !in targetUcl }.take(16).toSet()
            val targetUecl = (englishUecl + nonEngUecl + extraEurope.filter { it !in targetUcl && it !in targetUel })
                .distinct().filter { it !in targetUcl && it !in targetUel }.take(12).toSet()

            // Refresh clubs with new European entries (Chelsea ONLY enters Europe if qualified!)
            val updatedClubs = allClubs.map { c ->
                c.copy(
                    inChampionsLeague = c.id in targetUcl,
                    inEuropaLeague = c.id in targetUel,
                    inConferenceLeague = c.id in targetUecl
                )
            }
            dao.upsertClubs(updatedClubs)

            // Reset player fitness & nudge form for fresh pre-season
            val refreshedPlayers = dao.getAllPlayers().map { p ->
                p.copy(fitness = 96, form = (p.form + 72) / 2)
            }
            dao.updatePlayers(refreshedPlayers)

            dao.upsertCareer(
                career.copy(
                    currentSeasonNumber = nextNumber,
                    currentSeasonLabel = nextLabel,
                    currentRoundIndex = 0,
                    seasonCompleted = false
                )
            )

            generateSeasonOpeningFixtures(
                seasonLabel = nextLabel,
                clubs = updatedClubs,
                plChampionId = plChampId,
                faCupWinnerId = faWinnerId
            )
            nextLabel
        }
    }

    suspend fun updateCareerSettings(volatility: SimVolatility, rotationEnabled: Boolean) =
        withContext(Dispatchers.IO) {
            val career = dao.getCareer() ?: return@withContext
            dao.upsertCareer(career.copy(volatilityName = volatility.name, rotationEnabled = rotationEnabled))
        }

    /**
     * Safely refreshes club squads from the legitimate API-Football v3 endpoint when online.
     * NEVER overwrites career progress, fixtures, match stats, awards, archives, or the custom
     * Enzo Fernández -> Manchester City override.
     */
    suspend fun refreshSquadsFromOnline(
        clubIdsToRefresh: List<String> = onlineUpdater.teamIdMap.keys.toList()
    ): Result<SquadRefreshOutcome> = withContext(Dispatchers.IO) {
        val career = dao.getCareer()
        val existingClubs = dao.getAllClubs()
        val existingPlayers = dao.getAllPlayers()
        val statPlayerIds = dao.getAllStats().map { it.playerId }.toSet()
        val eventPlayerIds = dao.getAllEvents().mapNotNull { it.playerId }.toSet()
        val protectedIds = statPlayerIds + eventPlayerIds

        val result = onlineUpdater.fetchAndMerge(
            existingClubs = existingClubs,
            existingPlayers = existingPlayers,
            protectedPlayerIdsWithStats = protectedIds,
            clubIdsToRefresh = clubIdsToRefresh,
            seasonLabel = career?.currentSeasonLabel ?: "2026/27"
        )
        result.onSuccess { outcome ->
            dao.upsertClubs(outcome.updatedClubs)
            dao.upsertPlayers(outcome.mergedPlayers)
            dao.upsertDatabaseMeta(outcome.meta)
        }
        result
    }

    suspend fun exportBackupJson(): String = withContext(Dispatchers.IO) {
        val career = dao.getCareer() ?: error("No active career to export.")
        val backup = FullCareerBackup(
            version = 2,
            exportedAt = System.currentTimeMillis(),
            career = career,
            clubs = dao.getAllClubs(),
            players = dao.getAllPlayers(),
            fixtures = dao.getAllFixtures(),
            matchEvents = dao.getAllEvents(),
            playerMatchStats = dao.getAllStats(),
            awards = dao.getAllAwards(),
            archives = dao.getAllArchives(),
            databaseMeta = dao.getDatabaseMeta()
        )
        CareerBackupManager.encodeBackup(backup)
    }

    suspend fun restoreBackupJson(json: String): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val backup = CareerBackupManager.decodeBackup(json)
                ?: error("Backup file could not be read. Make sure it is a valid Football Universe JSON backup.")
            require(backup.clubs.isNotEmpty() && backup.players.isNotEmpty()) {
                "Backup file is missing club or player database records."
            }
            dao.clearAllTables()
            dao.upsertClubs(backup.clubs)
            dao.upsertPlayers(backup.players)
            dao.upsertCareer(backup.career)
            if (backup.fixtures.isNotEmpty()) dao.upsertFixtures(backup.fixtures)
            if (backup.matchEvents.isNotEmpty()) dao.upsertEvents(backup.matchEvents)
            if (backup.playerMatchStats.isNotEmpty()) dao.upsertPlayerStats(backup.playerMatchStats)
            if (backup.awards.isNotEmpty()) dao.upsertAwards(backup.awards)
            if (backup.archives.isNotEmpty()) backup.archives.forEach { dao.upsertArchive(it) }
            val meta = backup.databaseMeta ?: run {
                val complete = backup.clubs.count { it.squadComplete }
                DatabaseMetaEntity(
                    id = 1,
                    sourceName = backup.clubs.firstOrNull()?.dataSource ?: SeedCatalog.SEED_SOURCE_NAME,
                    lastUpdatedAt = backup.exportedAt,
                    seasonLabel = backup.career.currentSeasonLabel,
                    lastSyncMessage = "Restored from local JSON backup.",
                    totalClubs = backup.clubs.size,
                    totalPlayers = backup.players.size,
                    completeClubs = complete,
                    incompleteClubs = backup.clubs.size - complete
                )
            }
            dao.upsertDatabaseMeta(meta)
            backup.career.careerName
        }
    }

    suspend fun resetCareer() = withContext(Dispatchers.IO) {
        dao.clearAllTables()
    }

    private fun incrementSeasonLabel(current: String): String {
        val parts = current.split("/")
        if (parts.size == 2) {
            val start = parts[0].toIntOrNull()
            val end = parts[1].toIntOrNull()
            if (start != null && end != null) {
                return "${start + 1}/${String.format("%02d", (end + 1) % 100)}"
            }
        }
        return "$current+"
    }
}
