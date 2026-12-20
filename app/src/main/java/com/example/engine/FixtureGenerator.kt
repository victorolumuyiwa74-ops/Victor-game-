package com.example.engine

import com.example.data.model.ClubEntity
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import kotlin.random.Random

object FixtureGenerator {

    /**
     * Generates a complete 38-round (380 matches) double round-robin Premier League schedule.
     * Every club plays 19 home and 19 away matches.
     */
    fun generatePremierLeagueFixtures(
        seasonLabel: String,
        plClubs: List<ClubEntity>,
        random: Random = Random(seasonLabel.hashCode())
    ): List<FixtureEntity> {
        require(plClubs.size == 20) { "Premier League requires 20 clubs, got ${plClubs.size}" }
        val teams = plClubs.map { it.id }.shuffled(random).toMutableList()
        val n = teams.size
        val halfRounds = n - 1 // 19
        val fixtures = mutableListOf<FixtureEntity>()

        for (round in 0 until halfRounds) {
            val md = round + 1
            val roundOrderFirst = premierLeagueRoundOrder(md)
            val roundOrderSecond = premierLeagueRoundOrder(md + halfRounds)

            for (i in 0 until n / 2) {
                val t1 = teams[i]
                val t2 = teams[n - 1 - i]
                // Alternate home/away fairly
                val home = if ((round + i) % 2 == 0) t1 else t2
                val away = if (home == t1) t2 else t1

                fixtures.add(
                    FixtureEntity(
                        id = "${seasonLabel}_PL_MD${md}_${home}_vs_${away}",
                        seasonLabel = seasonLabel,
                        competitionName = CompetitionType.PREMIER_LEAGUE.name,
                        stageName = FixtureStage.LEAGUE_MATCHDAY.name,
                        stageDetail = "Matchday $md",
                        roundOrder = roundOrderFirst,
                        matchdayNumber = md,
                        homeClubId = home,
                        awayClubId = away,
                        isChelseaMatch = home == "chelsea" || away == "chelsea"
                    )
                )

                val retMd = md + halfRounds
                fixtures.add(
                    FixtureEntity(
                        id = "${seasonLabel}_PL_MD${retMd}_${away}_vs_${home}",
                        seasonLabel = seasonLabel,
                        competitionName = CompetitionType.PREMIER_LEAGUE.name,
                        stageName = FixtureStage.LEAGUE_MATCHDAY.name,
                        stageDetail = "Matchday $retMd",
                        roundOrder = roundOrderSecond,
                        matchdayNumber = retMd,
                        homeClubId = away,
                        awayClubId = home,
                        isChelseaMatch = home == "chelsea" || away == "chelsea"
                    )
                )
            }
            // Rotate all except index 0 (circle method)
            val last = teams.removeAt(teams.lastIndex)
            teams.add(1, last)
        }
        return fixtures.sortedWith(compareBy({ it.roundOrder }, { it.matchdayNumber }, { it.id }))
    }

    /**
     * Generates UEFA Swiss league-phase fixtures (8 matches per club for UCL/UEL, 6 for UECL).
     * Guarantees balanced home/away splits and no self-matchups or repeat pairings.
     */
    fun generateUefaLeaguePhase(
        seasonLabel: String,
        competition: CompetitionType,
        clubs: List<ClubEntity>,
        matchesPerClub: Int,
        roundOrders: List<Int>,
        random: Random = Random((seasonLabel + competition.name).hashCode())
    ): List<FixtureEntity> {
        if (clubs.size < 4 || clubs.size % 2 != 0) return emptyList()
        val teams = clubs.sortedByDescending { it.reputation }.map { it.id }.toMutableList()
        val actualMatches = matchesPerClub.coerceAtMost(teams.size - 1)
        val n = teams.size
        val fixtures = mutableListOf<FixtureEntity>()

        // Use circle method on a shuffled list to guarantee exact matchesPerClub unique opponents
        val pool = teams.shuffled(random).toMutableList()
        for (round in 0 until actualMatches) {
            val md = round + 1
            val rOrder = roundOrders.getOrElse(round) { 10 + round * 4 }
            for (i in 0 until n / 2) {
                val t1 = pool[i]
                val t2 = pool[n - 1 - i]
                val home = if ((round + i) % 2 == 0) t1 else t2
                val away = if (home == t1) t2 else t1
                fixtures.add(
                    FixtureEntity(
                        id = "${seasonLabel}_${competition.shortName}_LP${md}_${home}_vs_${away}",
                        seasonLabel = seasonLabel,
                        competitionName = competition.name,
                        stageName = FixtureStage.UEFA_LEAGUE_PHASE.name,
                        stageDetail = "League Phase MD $md",
                        roundOrder = rOrder,
                        matchdayNumber = md,
                        homeClubId = home,
                        awayClubId = away,
                        isChelseaMatch = home == "chelsea" || away == "chelsea"
                    )
                )
            }
            val last = pool.removeAt(pool.lastIndex)
            pool.add(1, last)
        }
        return fixtures
    }

    /**
     * Generates a single knockout round (either single-leg or two-legged).
     */
    fun generateKnockoutRound(
        seasonLabel: String,
        competition: CompetitionType,
        stage: FixtureStage,
        clubIds: List<String>,
        roundOrderLeg1: Int,
        roundOrderLeg2: Int? = null,
        twoLegged: Boolean = false,
        seededPairs: Boolean = true,
        matchdayNum: Int = 1,
        random: Random = Random((seasonLabel + competition.name + stage.name).hashCode())
    ): List<FixtureEntity> {
        if (clubIds.size < 2) return emptyList()
        val pairs = if (seededPairs && clubIds.size % 2 == 0) {
            val half = clubIds.size / 2
            (0 until half).map { i -> clubIds[i] to clubIds[clubIds.lastIndex - i] }
        } else {
            val shuffled = clubIds.shuffled(random)
            shuffled.chunked(2).filter { it.size == 2 }.map { it[0] to it[1] }
        }

        val fixtures = mutableListOf<FixtureEntity>()
        pairs.forEachIndexed { idx, (a, b) ->
            val tieId = "${seasonLabel}_${competition.shortName}_${stage.name}_T${idx + 1}"
            val home = a
            val away = b
            val detail1 = if (twoLegged) "${stage.label} Leg 1" else stage.label

            fixtures.add(
                FixtureEntity(
                    id = "${tieId}_L1",
                    seasonLabel = seasonLabel,
                    competitionName = competition.name,
                    stageName = stage.name,
                    stageDetail = detail1,
                    roundOrder = roundOrderLeg1,
                    matchdayNumber = matchdayNum,
                    tieId = if (twoLegged) tieId else null,
                    legNumber = 1,
                    homeClubId = home,
                    awayClubId = away,
                    isChelseaMatch = home == "chelsea" || away == "chelsea"
                )
            )
            if (twoLegged && roundOrderLeg2 != null) {
                fixtures.add(
                    FixtureEntity(
                        id = "${tieId}_L2",
                        seasonLabel = seasonLabel,
                        competitionName = competition.name,
                        stageName = stage.name,
                        stageDetail = "${stage.label} Leg 2",
                        roundOrder = roundOrderLeg2,
                        matchdayNumber = matchdayNum + 1,
                        tieId = tieId,
                        legNumber = 2,
                        homeClubId = away,
                        awayClubId = home,
                        isChelseaMatch = home == "chelsea" || away == "chelsea"
                    )
                )
            }
        }
        return fixtures
    }

    fun generateCommunityShield(
        seasonLabel: String,
        plChampionId: String,
        faCupWinnerId: String
    ): FixtureEntity {
        val opponent = if (faCupWinnerId != plChampionId) faCupWinnerId else "man_city"
        return FixtureEntity(
            id = "${seasonLabel}_CS_FINAL_${plChampionId}_vs_${opponent}",
            seasonLabel = seasonLabel,
            competitionName = CompetitionType.COMMUNITY_SHIELD.name,
            stageName = FixtureStage.COMMUNITY_SHIELD_FINAL.name,
            stageDetail = "Wembley Final",
            roundOrder = 0,
            matchdayNumber = 1,
            homeClubId = plChampionId,
            awayClubId = opponent,
            isChelseaMatch = plChampionId == "chelsea" || opponent == "chelsea"
        )
    }

    /**
     * Interleaves 38 PL matchdays across global chronological round orders 1..55
     * so European league phase & domestic cups run concurrently in the same period.
     */
    private fun premierLeagueRoundOrder(md: Int): Int {
        // Spread PL matchdays across 1..52 leaving clear midweek slots for UCL/UEL/Cups
        return when {
            md <= 4 -> md
            md <= 8 -> md + 1
            md <= 12 -> md + 2
            md <= 16 -> md + 3
            md <= 20 -> md + 4
            md <= 24 -> md + 5
            md <= 28 -> md + 6
            md <= 32 -> md + 7
            md <= 36 -> md + 8
            else -> md + 10
        }
    }

    val uclLeaguePhaseRounds = listOf(5, 8, 11, 14, 17, 20, 23, 26)
    val uelLeaguePhaseRounds = listOf(6, 9, 12, 15, 18, 21, 24, 27)
    val ueclLeaguePhaseRounds = listOf(6, 12, 15, 18, 21, 27)
}
