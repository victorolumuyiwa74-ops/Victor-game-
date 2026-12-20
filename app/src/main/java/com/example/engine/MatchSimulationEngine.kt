package com.example.engine

import com.example.data.model.ClubEntity
import com.example.data.model.EventType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.data.model.MatchEventEntity
import com.example.data.model.MatchStatus
import com.example.data.model.PlayerEntity
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.Position
import com.example.data.model.PositionGroup
import com.example.data.model.SimVolatility
import com.example.data.model.TacticalStyle
import java.util.UUID
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.random.Random

data class SimulationResult(
    val updatedFixture: FixtureEntity,
    val events: List<MatchEventEntity>,
    val playerStats: List<PlayerMatchStatEntity>,
    val updatedPlayers: List<PlayerEntity>
)

class MatchSimulationEngine {

    /**
     * Simulates any AI-only match. Never simulates Chelsea matches!
     */
    fun simulateMatch(
        fixture: FixtureEntity,
        homeClub: ClubEntity,
        awayClub: ClubEntity,
        homeSquad: List<PlayerEntity>,
        awaySquad: List<PlayerEntity>,
        volatility: SimVolatility = SimVolatility.REALISTIC,
        rotationEnabled: Boolean = true,
        firstLegFixture: FixtureEntity? = null,
        random: Random = Random.Default
    ): SimulationResult {
        require(!fixture.isChelseaMatch && homeClub.id != "chelsea" && awayClub.id != "chelsea") {
            "Chelsea FC matches must never be automatically simulated."
        }
        require(!fixture.isCompleted) {
            "Fixture ${fixture.id} is already completed and cannot be simulated twice."
        }
        val validHomeSquad = homeSquad.filter { it.clubId == homeClub.id }
        val validAwaySquad = awaySquad.filter { it.clubId == awayClub.id }
        require(validHomeSquad.isNotEmpty() && validAwaySquad.isNotEmpty()) {
            "Both clubs must have players belonging to their club to simulate a match."
        }

        val homeXI = selectLineup(validHomeSquad, rotationEnabled, fixture.stage, random)
        val awayXI = selectLineup(validAwaySquad, rotationEnabled, fixture.stage, random)

        val homeStyle = runCatching { TacticalStyle.valueOf(homeClub.tacticalStyleName) }.getOrDefault(TacticalStyle.BALANCED)
        val awayStyle = runCatching { TacticalStyle.valueOf(awayClub.tacticalStyleName) }.getOrDefault(TacticalStyle.BALANCED)

        val homeUnits = calculateUnits(homeClub, homeXI)
        val awayUnits = calculateUnits(awayClub, awayXI)

        val isNeutral = fixture.stage == FixtureStage.FINAL || fixture.stage == FixtureStage.COMMUNITY_SHIELD_FINAL
        val homeAdvantage = if (isNeutral) 0.0 else 0.24
        val importanceDampen = when (fixture.stage) {
            FixtureStage.FINAL, FixtureStage.SEMI_FINAL -> 0.90
            FixtureStage.QUARTER_FINAL, FixtureStage.ROUND_OF_16 -> 0.95
            else -> 1.0
        }

        // Expected goals driven by club strength + live squad units + tactics + home adv + variance
        val attDiffHome = ((homeUnits.attack * 0.55 + homeUnits.midfield * 0.45) -
            (awayUnits.defense * 0.65 + awayUnits.gk * 0.35)) / 12.5
        val attDiffAway = ((awayUnits.attack * 0.55 + awayUnits.midfield * 0.45) -
            (homeUnits.defense * 0.65 + homeUnits.gk * 0.35)) / 12.5

        val baseHomeXg = (1.38 + attDiffHome * 0.48 + homeAdvantage) *
            homeStyle.attackMod * (2.0 - awayStyle.defenseMod) * importanceDampen
        val baseAwayXg = (1.14 + attDiffAway * 0.48) *
            awayStyle.attackMod * (2.0 - homeStyle.defenseMod) * importanceDampen

        // Match-day noise scaled by volatility setting (allows upsets while favoring stronger sides)
        val homeNoise = 1.0 + (random.nextDouble(-0.22, 0.24) * volatility.variance)
        val awayNoise = 1.0 + (random.nextDouble(-0.22, 0.24) * volatility.variance)

        val homeXg = (baseHomeXg * homeNoise).coerceIn(0.28, 4.30)
        val awayXg = (baseAwayXg * awayNoise).coerceIn(0.22, 3.90)

        var homeGoals90 = samplePoisson(homeXg, random).coerceAtMost(7)
        var awayGoals90 = samplePoisson(awayXg, random).coerceAtMost(7)

        // Generate 90' events (goalscorers & assists from actual squads)
        val events = mutableListOf<MatchEventEntity>()
        val goalCounts = mutableMapOf<String, Int>()
        val assistCounts = mutableMapOf<String, Int>()

        val homeScorers90 = assignGoalsAndAssists(
            fixture, homeClub.id, homeXI, homeGoals90, minuteRange = 2..90,
            events = events, goalCounts = goalCounts, assistCounts = assistCounts, random = random
        )
        val awayScorers90 = assignGoalsAndAssists(
            fixture, awayClub.id, awayXI, awayGoals90, minuteRange = 2..90,
            events = events, goalCounts = goalCounts, assistCounts = assistCounts, random = random
        )

        var homeEtTotal: Int? = null
        var awayEtTotal: Int? = null
        var wentToEt = false
        var wentToPens = false
        var homePens: Int? = null
        var awayPens: Int? = null
        var winnerId: String? = null

        val needsKnockoutWinner = fixture.stage in setOf(
            FixtureStage.COMMUNITY_SHIELD_FINAL,
            FixtureStage.UEFA_PLAYOFF,
            FixtureStage.ROUND_OF_32,
            FixtureStage.ROUND_OF_16,
            FixtureStage.QUARTER_FINAL,
            FixtureStage.SEMI_FINAL,
            FixtureStage.FINAL
        ) && (fixture.tieId == null || fixture.legNumber == 2)

        if (needsKnockoutWinner) {
            val prevHomeAgg = firstLegFixture?.let {
                if (it.homeClubId == homeClub.id) (it.displayHomeScore ?: 0) else (it.displayAwayScore ?: 0)
            } ?: 0
            val prevAwayAgg = firstLegFixture?.let {
                if (it.awayClubId == awayClub.id) (it.displayAwayScore ?: 0) else (it.displayHomeScore ?: 0)
            } ?: 0

            val aggHome = prevHomeAgg + homeGoals90
            val aggAway = prevAwayAgg + awayGoals90

            if (aggHome == aggAway) {
                wentToEt = true
                val etHomeGoals = samplePoisson((homeXg * 0.28).coerceIn(0.15, 1.1), random).coerceAtMost(3)
                val etAwayGoals = samplePoisson((awayXg * 0.28).coerceIn(0.15, 1.1), random).coerceAtMost(3)
                homeEtTotal = homeGoals90 + etHomeGoals
                awayEtTotal = awayGoals90 + etAwayGoals

                assignGoalsAndAssists(
                    fixture, homeClub.id, homeXI, etHomeGoals, minuteRange = 92..120,
                    events = events, goalCounts = goalCounts, assistCounts = assistCounts, random = random
                )
                assignGoalsAndAssists(
                    fixture, awayClub.id, awayXI, etAwayGoals, minuteRange = 92..120,
                    events = events, goalCounts = goalCounts, assistCounts = assistCounts, random = random
                )

                val newAggHome = prevHomeAgg + homeEtTotal
                val newAggAway = prevAwayAgg + awayEtTotal
                if (newAggHome == newAggAway) {
                    wentToPens = true
                    val (hp, ap) = simulatePenaltyShootout(homeXI, awayXI, random)
                    homePens = hp
                    awayPens = ap
                    winnerId = if (hp > ap) homeClub.id else awayClub.id
                    // NOTE: Shootout penalties are NOT added to match_events or player goal counts!
                } else {
                    winnerId = if (newAggHome > newAggAway) homeClub.id else awayClub.id
                }
            } else {
                winnerId = if (aggHome > aggAway) homeClub.id else awayClub.id
            }
        } else if (!needsKnockoutWinner && fixture.tieId == null) {
            winnerId = when {
                homeGoals90 > awayGoals90 -> homeClub.id
                awayGoals90 > homeGoals90 -> awayClub.id
                else -> null
            }
        }

        val finalHomeGoals = homeEtTotal ?: homeGoals90
        val finalAwayGoals = awayEtTotal ?: awayGoals90

        // Match team stats
        val midDiff = homeUnits.midfield - awayUnits.midfield
        val stylePossAdj = (if (homeStyle == TacticalStyle.POSSESSION) 4.0 else 0.0) -
            (if (awayStyle == TacticalStyle.POSSESSION) 4.0 else 0.0)
        val homePoss = (50.0 + midDiff * 0.9 + stylePossAdj + random.nextDouble(-5.0, 5.0))
            .roundToInt().coerceIn(32, 70)

        val homeShots = (finalHomeGoals + 6 + (homeXg * 3.8).roundToInt() + random.nextInt(-3, 5)).coerceAtLeast(finalHomeGoals + 2)
        val awayShots = (finalAwayGoals + 5 + (awayXg * 3.6).roundToInt() + random.nextInt(-3, 5)).coerceAtLeast(finalAwayGoals + 2)
        val homeSoT = (finalHomeGoals + (homeShots * random.nextDouble(0.26, 0.44)).roundToInt()).coerceIn(finalHomeGoals, homeShots)
        val awaySoT = (finalAwayGoals + (awayShots * random.nextDouble(0.26, 0.44)).roundToInt()).coerceIn(finalAwayGoals, awayShots)

        val homeSaves = (awaySoT - finalAwayGoals).coerceAtLeast(0)
        val awaySaves = (homeSoT - finalHomeGoals).coerceAtLeast(0)

        // Build individual player stats & ratings
        val rawStats = mutableListOf<PlayerMatchStatEntity>()
        val homeWon = finalHomeGoals > finalAwayGoals || (wentToPens && (homePens ?: 0) > (awayPens ?: 0))
        val awayWon = finalAwayGoals > finalHomeGoals || (wentToPens && (awayPens ?: 0) > (homePens ?: 0))

        homeXI.forEach { player ->
            rawStats.add(
                buildPlayerStat(
                    fixture, homeClub.id, player,
                    goals = goalCounts[player.id] ?: 0,
                    assists = assistCounts[player.id] ?: 0,
                    saves = if (player.position == Position.GK) homeSaves else 0,
                    cleanSheet = finalAwayGoals == 0 && (player.position.group == PositionGroup.GOALKEEPER || player.position.group == PositionGroup.DEFENDER),
                    teamWon = homeWon,
                    teamLost = awayWon,
                    teamConceded = finalAwayGoals,
                    random = random
                )
            )
        }
        awayXI.forEach { player ->
            rawStats.add(
                buildPlayerStat(
                    fixture, awayClub.id, player,
                    goals = goalCounts[player.id] ?: 0,
                    assists = assistCounts[player.id] ?: 0,
                    saves = if (player.position == Position.GK) awaySaves else 0,
                    cleanSheet = finalHomeGoals == 0 && (player.position.group == PositionGroup.GOALKEEPER || player.position.group == PositionGroup.DEFENDER),
                    teamWon = awayWon,
                    teamLost = homeWon,
                    teamConceded = finalHomeGoals,
                    random = random
                )
            )
        }

        // Select AI Man of the Match strictly from the two participating squads based on impact
        val motmStat = rawStats.maxByOrNull { stat ->
            val winnerBonus = if ((stat.clubId == homeClub.id && homeWon) || (stat.clubId == awayClub.id && awayWon)) 0.35 else 0.0
            stat.rating + stat.goals * 0.45 + stat.assists * 0.30 + stat.saves * 0.08 +
                (if (stat.cleanSheet) 0.25 else 0.0) + winnerBonus
        }
        val finalStats = rawStats.map { it.copy(isMotm = it.id == motmStat?.id) }

        // Update player form & fitness (played XI drain slightly; bench recovers)
        val playedIds = (homeXI + awayXI).map { it.id }.toSet()
        val statByPlayer = finalStats.associateBy { it.playerId }
        val updatedPlayers = (homeSquad + awaySquad).map { player ->
            if (player.id in playedIds) {
                val r = statByPlayer[player.id]?.rating ?: 6.6
                val formDelta = when {
                    r >= 8.2 -> 3
                    r >= 7.5 -> 2
                    r >= 6.9 -> 1
                    r < 6.0 -> -2
                    r < 6.4 -> -1
                    else -> 0
                }
                player.copy(
                    form = (player.form + formDelta).coerceIn(48, 97),
                    fitness = (player.fitness - random.nextInt(5, 10)).coerceIn(66, 100)
                )
            } else {
                player.copy(
                    fitness = (player.fitness + random.nextInt(6, 12)).coerceIn(70, 100)
                )
            }
        }

        val summaryParts = buildList {
            if (homeScorers90.isNotEmpty() || awayScorers90.isNotEmpty()) {
                add("xG ${"%.2f".format(homeXg)}–${"%.2f".format(awayXg)}")
            }
            if (wentToEt && !wentToPens) add("After Extra Time")
            if (wentToPens) add("Pens ${homePens}–${awayPens}")
        }

        val updatedFixture = fixture.copy(
            homeScore = homeGoals90,
            awayScore = awayGoals90,
            homeExtraTimeScore = homeEtTotal,
            awayExtraTimeScore = awayEtTotal,
            homePensScore = homePens,
            awayPensScore = awayPens,
            wentToExtraTime = wentToEt,
            wentToPenalties = wentToPens,
            winnerClubId = winnerId,
            motmPlayerId = motmStat?.playerId,
            statusName = MatchStatus.COMPLETED.name,
            isUserEntered = false,
            homePossession = homePoss,
            homeShots = homeShots,
            awayShots = awayShots,
            homeShotsOnTarget = homeSoT,
            awayShotsOnTarget = awaySoT,
            homeXg = (homeXg * 100.0).roundToInt() / 100.0,
            awayXg = (awayXg * 100.0).roundToInt() / 100.0,
            summaryNote = summaryParts.joinToString(" • ").ifEmpty { null },
            playedAt = System.currentTimeMillis()
        )

        return SimulationResult(
            updatedFixture = updatedFixture,
            events = events.sortedBy { it.minute },
            playerStats = finalStats,
            updatedPlayers = updatedPlayers
        )
    }

    private data class TeamUnits(
        val gk: Double,
        val defense: Double,
        val midfield: Double,
        val attack: Double
    )

    private fun calculateUnits(club: ClubEntity, xi: List<PlayerEntity>): TeamUnits {
        val gks = xi.filter { it.position == Position.GK }
        val defs = xi.filter { it.position.group == PositionGroup.DEFENDER }
        val mids = xi.filter { it.position.group == PositionGroup.MIDFIELDER }
        val fwds = xi.filter { it.position.group == PositionGroup.FORWARD }

        fun PlayerEntity.formFactor() = 1.0 + ((form - 72) / 260.0) + ((fitness - 92) / 400.0)

        val gkAvg = if (gks.isNotEmpty()) gks.map { it.goalkeeping * it.formFactor() }.average() else club.defenseStrength.toDouble()
        val defAvg = if (defs.isNotEmpty()) defs.map { (it.defending * 0.72 + it.physical * 0.28) * it.formFactor() }.average() else club.defenseStrength.toDouble()
        val midAvg = if (mids.isNotEmpty()) mids.map { (it.passing * 0.50 + it.overall * 0.30 + it.defending * 0.20) * it.formFactor() }.average() else club.midfieldStrength.toDouble()
        val attAvg = if (fwds.isNotEmpty()) fwds.map { (it.attacking * 0.45 + it.shooting * 0.40 + it.physical * 0.15) * it.formFactor() }.average() else club.attackStrength.toDouble()

        // Blend live XI ratings (70%) with club tactical/reputation baseline (30%)
        return TeamUnits(
            gk = gkAvg * 0.75 + club.defenseStrength * 0.25,
            defense = defAvg * 0.70 + club.defenseStrength * 0.30,
            midfield = midAvg * 0.70 + club.midfieldStrength * 0.30,
            attack = attAvg * 0.72 + club.attackStrength * 0.28
        )
    }

    private fun selectLineup(
        squad: List<PlayerEntity>,
        rotationEnabled: Boolean,
        stage: FixtureStage,
        random: Random
    ): List<PlayerEntity> {
        val targetSize = squad.size.coerceAtMost(11)
        if (squad.size <= 11) return squad

        val rotateWeight = when {
            !rotationEnabled -> 0.0
            stage == FixtureStage.ROUND_OF_32 -> 7.0
            stage == FixtureStage.ROUND_OF_16 -> 3.0
            stage == FixtureStage.FINAL || stage == FixtureStage.SEMI_FINAL -> 1.0
            else -> 2.8
        }

        fun score(player: PlayerEntity): Double {
            val fatiguePenalty = if (rotationEnabled) (100 - player.fitness) * 0.32 else 0.0
            val formBonus = (player.form - 70) * 0.18
            return player.overall + formBonus - fatiguePenalty + random.nextDouble(-rotateWeight, rotateWeight)
        }

        val chosen = mutableListOf<PlayerEntity>()
        val gk = squad.filter { it.position == Position.GK }.maxByOrNull { score(it) }
        if (gk != null) chosen.add(gk)

        val defs = squad.filter { it.position.group == PositionGroup.DEFENDER }.sortedByDescending { score(it) }.take(4)
        val mids = squad.filter { it.position.group == PositionGroup.MIDFIELDER }.sortedByDescending { score(it) }.take(3)
        val fwds = squad.filter { it.position.group == PositionGroup.FORWARD }.sortedByDescending { score(it) }.take(3)

        chosen.addAll(defs)
        chosen.addAll(mids)
        chosen.addAll(fwds)

        if (chosen.size < targetSize) {
            val remaining = squad.filter { it !in chosen }.sortedByDescending { score(it) }
            chosen.addAll(remaining.take(targetSize - chosen.size))
        }
        return chosen.distinctBy { it.id }.take(targetSize)
    }

    private fun assignGoalsAndAssists(
        fixture: FixtureEntity,
        clubId: String,
        xi: List<PlayerEntity>,
        goalCount: Int,
        minuteRange: IntRange,
        events: MutableList<MatchEventEntity>,
        goalCounts: MutableMap<String, Int>,
        assistCounts: MutableMap<String, Int>,
        random: Random
    ): List<String> {
        if (goalCount <= 0) return emptyList()
        val outfield = xi.filter { it.position != Position.GK }.ifEmpty { xi }
        val scorerNames = mutableListOf<String>()

        repeat(goalCount) {
            val scorer = weightedPick(outfield, random) { p ->
                val posWeight = when (p.position) {
                    Position.ST -> 6.8
                    Position.LW, Position.RW -> 3.6
                    Position.AM -> 3.1
                    Position.CM -> 1.35
                    Position.DM -> 0.55
                    Position.LB, Position.RB -> 0.55
                    Position.CB -> 0.42
                    Position.GK -> 0.01
                }
                val abilityWeight = ((p.shooting - 45).coerceAtLeast(10) / 38.0).pow(2.2) *
                    ((p.attacking - 45).coerceAtLeast(10) / 40.0)
                val formBoost = 0.85 + ((p.form - 65) / 100.0)
                (posWeight * abilityWeight * formBoost).coerceAtLeast(0.05)
            }

            val isPenaltyGoal = random.nextDouble() < 0.09
            val assister = if (!isPenaltyGoal && random.nextDouble() < 0.74) {
                val candidates = outfield.filter { it.id != scorer.id }
                if (candidates.isNotEmpty()) {
                    weightedPick(candidates, random) { p ->
                        val posWeight = when (p.position) {
                            Position.AM -> 4.2
                            Position.LW, Position.RW -> 3.7
                            Position.CM -> 2.7
                            Position.LB, Position.RB -> 2.0
                            Position.ST -> 1.8
                            Position.DM -> 1.3
                            Position.CB -> 0.35
                            Position.GK -> 0.05
                        }
                        val passWeight = ((p.passing - 45).coerceAtLeast(10) / 38.0).pow(2.0) *
                            ((p.attacking - 40).coerceAtLeast(10) / 42.0)
                        (posWeight * passWeight).coerceAtLeast(0.05)
                    }
                } else null
            } else null

            val minute = random.nextInt(minuteRange.first, minuteRange.last + 1)
            goalCounts[scorer.id] = (goalCounts[scorer.id] ?: 0) + 1
            if (assister != null) {
                assistCounts[assister.id] = (assistCounts[assister.id] ?: 0) + 1
            }

            events.add(
                MatchEventEntity(
                    id = "${fixture.id}_ev_${UUID.randomUUID().toString().take(8)}",
                    fixtureId = fixture.id,
                    seasonLabel = fixture.seasonLabel,
                    competitionName = fixture.competitionName,
                    clubId = clubId,
                    playerId = scorer.id,
                    assistPlayerId = assister?.id,
                    eventTypeName = if (isPenaltyGoal) EventType.PENALTY_GOAL.name else EventType.GOAL.name,
                    minute = minute
                )
            )
            scorerNames.add(scorer.fullName)
        }
        return scorerNames
    }

    private fun buildPlayerStat(
        fixture: FixtureEntity,
        clubId: String,
        player: PlayerEntity,
        goals: Int,
        assists: Int,
        saves: Int,
        cleanSheet: Boolean,
        teamWon: Boolean,
        teamLost: Boolean,
        teamConceded: Int,
        random: Random
    ): PlayerMatchStatEntity {
        val tackles = when (player.position.group) {
            PositionGroup.DEFENDER -> random.nextInt(2, 6)
            PositionGroup.MIDFIELDER -> random.nextInt(1, 5)
            PositionGroup.FORWARD -> random.nextInt(0, 2)
            PositionGroup.GOALKEEPER -> 0
        }
        val keyPasses = when (player.position) {
            Position.AM, Position.LW, Position.RW -> (player.passing / 35) + random.nextInt(0, 3)
            Position.CM -> (player.passing / 40) + random.nextInt(0, 2)
            Position.LB, Position.RB -> random.nextInt(0, 3)
            Position.ST -> random.nextInt(0, 2)
            else -> random.nextInt(0, 1)
        }

        var rating = 6.35 + ((player.overall - 75) * 0.018) + random.nextDouble(-0.45, 0.55)
        rating += goals * 0.92
        rating += assists * 0.62
        rating += keyPasses * 0.07
        rating += tackles * 0.05
        if (player.position == Position.GK) {
            rating += saves * 0.19
            if (cleanSheet) rating += 0.65
            rating -= teamConceded * 0.22
        } else if (cleanSheet && player.position.group == PositionGroup.DEFENDER) {
            rating += 0.55
        }
        if (teamWon) rating += 0.30
        if (teamLost) rating -= 0.22

        val clampedRating = ((rating.coerceIn(5.1, 9.8)) * 10.0).roundToInt() / 10.0

        return PlayerMatchStatEntity(
            id = "${fixture.id}_ps_${player.id}",
            fixtureId = fixture.id,
            seasonLabel = fixture.seasonLabel,
            competitionName = fixture.competitionName,
            clubId = clubId,
            playerId = player.id,
            goals = goals,
            assists = assists,
            saves = saves,
            tackles = tackles,
            keyPasses = keyPasses,
            cleanSheet = cleanSheet,
            rating = clampedRating,
            isMotm = false
        )
    }

    private fun simulatePenaltyShootout(
        homeXI: List<PlayerEntity>,
        awayXI: List<PlayerEntity>,
        random: Random
    ): Pair<Int, Int> {
        val homeGk = homeXI.find { it.position == Position.GK }?.goalkeeping ?: 75
        val awayGk = awayXI.find { it.position == Position.GK }?.goalkeeping ?: 75
        val homeConv = (0.76 + (80 - awayGk) * 0.004).coerceIn(0.60, 0.88)
        val awayConv = (0.76 + (80 - homeGk) * 0.004).coerceIn(0.60, 0.88)

        var h = 0
        var a = 0
        for (kick in 1..5) {
            if (random.nextDouble() < homeConv) h++
            if (random.nextDouble() < awayConv) a++
            val rem = 5 - kick
            if (h > a + rem || a > h + rem) return h to a
        }
        var sudden = 0
        while (h == a && sudden < 12) {
            val hScored = random.nextDouble() < homeConv
            val aScored = random.nextDouble() < awayConv
            if (hScored) h++
            if (aScored) a++
            sudden++
        }
        if (h == a) {
            if (random.nextBoolean()) h++ else a++
        }
        return h to a
    }

    private fun samplePoisson(lambda: Double, random: Random): Int {
        val l = exp(-lambda)
        var k = 0
        var p = 1.0
        do {
            k++
            p *= random.nextDouble()
        } while (p > l)
        return k - 1
    }

    private fun <T> weightedPick(
        items: List<T>,
        random: Random,
        weightFn: (T) -> Double
    ): T {
        val weights = items.map { weightFn(it).coerceAtLeast(0.001) }
        val total = weights.sum()
        var r = random.nextDouble() * total
        items.forEachIndexed { idx, item ->
            r -= weights[idx]
            if (r <= 0.0) return item
        }
        return items.last()
    }
}
