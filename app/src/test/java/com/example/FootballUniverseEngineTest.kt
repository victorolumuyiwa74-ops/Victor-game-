package com.example

import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.SimVolatility
import com.example.data.seed.SeedCatalog
import com.example.engine.AwardsCalculator
import com.example.engine.FixtureGenerator
import com.example.engine.MatchSimulationEngine
import com.example.engine.StandingsCalculator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class FootballUniverseEngineTest {

    @Test
    fun seedCatalogHasZeroDuplicatesAndCorrectCustomAssignment() {
        val issues = SeedCatalog.validate()
        assertTrue("Seed validation issues: $issues", issues.isEmpty())

        val enzo = SeedCatalog.allPlayers.firstOrNull { it.fullName == "Enzo Fernández" }
        assertNotNull("Enzo Fernández must exist", enzo)
        assertEquals("man_city", enzo?.clubId)

        val chelseaPlayers = SeedCatalog.allPlayers.filter { it.clubId == "chelsea" }
        assertTrue("Chelsea should have full squad", chelseaPlayers.size >= 20)
        assertTrue("Enzo Fernández must not be in Chelsea", chelseaPlayers.none { it.fullName == "Enzo Fernández" })

        val isak = SeedCatalog.allPlayers.firstOrNull { it.fullName == "Alexander Isak" }
        assertEquals("liverpool", isak?.clubId)
    }

    @Test
    fun premierLeagueGenerates380BalancedFixtures() {
        val plClubs = SeedCatalog.allClubs.filter { it.inPremierLeague }
        assertEquals(20, plClubs.size)

        val fixtures = FixtureGenerator.generatePremierLeagueFixtures("2026/27", plClubs, Random(42))
        assertEquals(380, fixtures.size)

        plClubs.forEach { club ->
            val home = fixtures.count { it.homeClubId == club.id }
            val away = fixtures.count { it.awayClubId == club.id }
            assertEquals("${club.name} home count", 19, home)
            assertEquals("${club.name} away count", 19, away)
        }
    }

    @Test
    fun uclGenerates36ClubSwissLeaguePhase() {
        val uclClubs = SeedCatalog.allClubs.filter { it.inChampionsLeague }
        assertEquals(36, uclClubs.size)

        val lp = FixtureGenerator.generateUefaLeaguePhase(
            "2026/27", CompetitionType.CHAMPIONS_LEAGUE, uclClubs, 8, FixtureGenerator.uclLeaguePhaseRounds, Random(7)
        )
        assertEquals(144, lp.size) // 36 * 8 / 2
        uclClubs.forEach { c ->
            val count = lp.count { it.homeClubId == c.id || it.awayClubId == c.id }
            assertEquals("${c.name} UCL LP matches", 8, count)
        }
    }

    @Test
    fun aiEngineRefusesChelseaAndEnforcesValidSquadMotm() {
        val engine = MatchSimulationEngine()
        val chelsea = SeedCatalog.allClubs.first { it.id == "chelsea" }
        val arsenal = SeedCatalog.allClubs.first { it.id == "arsenal" }
        val manCity = SeedCatalog.allClubs.first { it.id == "man_city" }

        val chelseaFx = FixtureEntity(
            id = "fx_ch",
            seasonLabel = "2026/27",
            competitionName = CompetitionType.PREMIER_LEAGUE.name,
            stageName = FixtureStage.LEAGUE_MATCHDAY.name,
            stageDetail = "Matchday 1",
            roundOrder = 1,
            matchdayNumber = 1,
            homeClubId = "chelsea",
            awayClubId = "arsenal",
            isChelseaMatch = true
        )

        var threw = false
        try {
            engine.simulateMatch(
                chelseaFx, chelsea, arsenal,
                SeedCatalog.allPlayers.filter { it.clubId == "chelsea" },
                SeedCatalog.allPlayers.filter { it.clubId == "arsenal" }
            )
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue("AI must never simulate Chelsea matches", threw)

        val aiFx = FixtureEntity(
            id = "fx_ai",
            seasonLabel = "2026/27",
            competitionName = CompetitionType.FA_CUP.name,
            stageName = FixtureStage.FINAL.name,
            stageDetail = "Final",
            roundOrder = 55,
            matchdayNumber = 5,
            homeClubId = "man_city",
            awayClubId = "arsenal",
            isChelseaMatch = false
        )
        val mcSquad = SeedCatalog.allPlayers.filter { it.clubId == "man_city" }
        val arsSquad = SeedCatalog.allPlayers.filter { it.clubId == "arsenal" }
        val sim = engine.simulateMatch(aiFx, manCity, arsenal, mcSquad, arsSquad, SimVolatility.REALISTIC, true, null, Random(123))

        assertTrue(sim.updatedFixture.isCompleted)
        assertNotNull(sim.updatedFixture.winnerClubId)
        val validIds = (mcSquad + arsSquad).map { it.id }.toSet()
        assertTrue(sim.updatedFixture.motmPlayerId in validIds)
        sim.events.forEach { ev ->
            if (ev.playerId != null) assertTrue(ev.playerId in validIds)
            if (ev.assistPlayerId != null) assertTrue(ev.assistPlayerId in validIds)
        }
        // Regular goal event count matches match score (shootout pens never included in events)
        val homeEventGoals = sim.events.count { it.clubId == "man_city" }
        val awayEventGoals = sim.events.count { it.clubId == "arsenal" }
        assertEquals(sim.updatedFixture.displayHomeScore, homeEventGoals)
        assertEquals(sim.updatedFixture.displayAwayScore, awayEventGoals)
    }

    @Test
    fun competitionStatsStaySeparateAndAllCompsCombinesWithoutDoubleCount() {
        val players = SeedCatalog.allPlayers.associateBy { it.id }
        val clubs = SeedCatalog.allClubs.associateBy { it.id }
        val palmer = SeedCatalog.allPlayers.first { it.fullName == "Cole Palmer" }

        val stats = listOf(
            PlayerMatchStatEntity("s1", "f1", "2026/27", CompetitionType.PREMIER_LEAGUE.name, "chelsea", palmer.id, goals = 2, assists = 1, rating = 8.5, isMotm = true),
            PlayerMatchStatEntity("s1_dup", "f1", "2026/27", CompetitionType.PREMIER_LEAGUE.name, "chelsea", palmer.id, goals = 2, assists = 1, rating = 8.5, isMotm = true),
            PlayerMatchStatEntity("s2", "f2", "2026/27", CompetitionType.CHAMPIONS_LEAGUE.name, "chelsea", palmer.id, goals = 3, assists = 0, rating = 9.0, isMotm = true),
            PlayerMatchStatEntity("s3", "f3", "2026/27", CompetitionType.FA_CUP.name, "chelsea", palmer.id, goals = 1, assists = 2, rating = 8.0, isMotm = false)
        )

        val pl = AwardsCalculator.computePlayerStats(stats, players, clubs, CompetitionType.PREMIER_LEAGUE).single()
        assertEquals(2, pl.goals)
        assertEquals(1, pl.appearances)

        val ucl = AwardsCalculator.computePlayerStats(stats, players, clubs, CompetitionType.CHAMPIONS_LEAGUE).single()
        assertEquals(3, ucl.goals)

        val all = AwardsCalculator.computePlayerStats(stats, players, clubs, null).single()
        assertEquals(6, all.goals)
        assertEquals(3, all.assists)
        assertEquals(2, all.motmCount)
        assertEquals(3, all.appearances)

        val expectedScore = AwardsCalculator.calculatePlayerOfSeasonScore(6, 3, 2, 3, 8.5)
        assertEquals(expectedScore, all.pSeasonScore, 0.05)

        val awards = AwardsCalculator.generateSeasonAwards("2026/27", stats, players, clubs)
        assertTrue(awards.any { it.awardTypeName == "PL_GOLDEN_BOOT" && it.playerId == palmer.id })
        assertNull(awards.find { it.awardTypeName == "EUROPA_LEAGUE_GOLDEN_BOOT" })
    }

    @Test
    fun standingsTieBreakOrdersCorrectly() {
        val a = SeedCatalog.allClubs.first { it.id == "arsenal" }
        val b = SeedCatalog.allClubs.first { it.id == "chelsea" }
        val fx = listOf(
            FixtureEntity("t1", "2026/27", CompetitionType.PREMIER_LEAGUE.name, FixtureStage.LEAGUE_MATCHDAY.name, "MD 1", 1, 1, null, 1, a.id, b.id, homeScore = 2, awayScore = 0, statusName = "COMPLETED")
        )
        val table = StandingsCalculator.computeTable(listOf(a, b), fx, CompetitionType.PREMIER_LEAGUE)
        assertEquals(a.id, table[0].clubId)
        assertEquals(3, table[0].points)
        assertEquals(b.id, table[1].clubId)
        assertEquals(0, table[1].points)
    }

    @Test
    fun squadCompletenessFlagsAndRecordsAndAllClubAwardsWork() {
        val completeCount = SeedCatalog.allClubs.count { it.squadComplete }
        val incompleteCount = SeedCatalog.allClubs.count { !it.squadComplete }
        assertTrue("Expected at least 12 complete clubs, got $completeCount", completeCount >= 12)
        assertEquals(SeedCatalog.allClubs.size, completeCount + incompleteCount)
        assertTrue(SeedCatalog.allClubs.first { it.id == "chelsea" }.squadComplete)
        assertTrue(SeedCatalog.allClubs.first { it.id == "arsenal" }.squadComplete)
        assertTrue(SeedCatalog.allClubs.first { it.id == "man_city" }.squadComplete)
        assertTrue(SeedCatalog.allClubs.first { it.id == "real_madrid" }.squadComplete)
        assertTrue(!SeedCatalog.allClubs.first { it.id == "stoke" }.squadComplete)

        // Mixed squads must never allow cross-club goal/assist events
        val engine = MatchSimulationEngine()
        val manCity = SeedCatalog.allClubs.first { it.id == "man_city" }
        val arsenal = SeedCatalog.allClubs.first { it.id == "arsenal" }
        val mcSquad = SeedCatalog.allPlayers.filter { it.clubId == "man_city" }
        val arsSquad = SeedCatalog.allPlayers.filter { it.clubId == "arsenal" }
        val mixed = mcSquad + arsSquad
        val fx = FixtureEntity(
            id = "fx_mix", seasonLabel = "2026/27", competitionName = CompetitionType.PREMIER_LEAGUE.name,
            stageName = FixtureStage.LEAGUE_MATCHDAY.name, stageDetail = "MD 2", roundOrder = 2, matchdayNumber = 2,
            homeClubId = "man_city", awayClubId = "arsenal"
        )
        val sim = engine.simulateMatch(fx, manCity, arsenal, mixed, mixed, SimVolatility.REALISTIC, true, null, Random(9))
        val playersById = SeedCatalog.allPlayers.associateBy { it.id }
        sim.events.forEach { ev ->
            val scorer = ev.playerId?.let { playersById[it] }
            if (scorer != null) assertEquals("Scorer club mismatch", ev.clubId, scorer.clubId)
            val assister = ev.assistPlayerId?.let { playersById[it] }
            if (assister != null) assertEquals("Assister club mismatch", ev.clubId, assister.clubId)
        }

        // Awards must pick best player across ALL clubs (not restricted to Chelsea)
        val haaland = SeedCatalog.allPlayers.first { it.fullName == "Erling Haaland" }
        val palmer = SeedCatalog.allPlayers.first { it.fullName == "Cole Palmer" }
        val stats = listOf(
            PlayerMatchStatEntity("h1", "f1", "2026/27", CompetitionType.PREMIER_LEAGUE.name, "man_city", haaland.id, goals = 4, assists = 1, rating = 9.4, isMotm = true),
            PlayerMatchStatEntity("h2", "f2", "2026/27", CompetitionType.PREMIER_LEAGUE.name, "man_city", haaland.id, goals = 2, assists = 2, rating = 8.9, isMotm = true),
            PlayerMatchStatEntity("p1", "f3", "2026/27", CompetitionType.PREMIER_LEAGUE.name, "chelsea", palmer.id, goals = 1, assists = 0, rating = 7.2, isMotm = false)
        )
        val clubsById = SeedCatalog.allClubs.associateBy { it.id }
        val awards = AwardsCalculator.generateSeasonAwards("2026/27", stats, playersById, clubsById)
        assertEquals(haaland.id, awards.first { it.awardTypeName == "PL_GOLDEN_BOOT" }.playerId)
        assertEquals(haaland.id, awards.first { it.awardTypeName == "PL_PLAYMAKER" }.playerId)
        assertEquals(haaland.id, awards.first { it.awardTypeName == "PLAYER_OF_THE_SEASON" }.playerId)

        // Club & Player Records computation
        val recFixtures = listOf(
            FixtureEntity("f1", "2026/27", CompetitionType.PREMIER_LEAGUE.name, FixtureStage.LEAGUE_MATCHDAY.name, "MD 1", 1, 1, null, 1, "man_city", "arsenal", homeScore = 5, awayScore = 1, winnerClubId = "man_city", statusName = "COMPLETED"),
            FixtureEntity("f2", "2026/27", CompetitionType.PREMIER_LEAGUE.name, FixtureStage.LEAGUE_MATCHDAY.name, "MD 2", 2, 2, null, 1, "man_city", "chelsea", homeScore = 3, awayScore = 0, winnerClubId = "man_city", statusName = "COMPLETED")
        )
        val records = AwardsCalculator.computeRecords(recFixtures, stats, playersById, clubsById, CompetitionType.PREMIER_LEAGUE)
        assertTrue(records.any { it.title == "Biggest Win" && it.value == "4 Goal Margin" })
        assertTrue(records.any { it.title == "Highest-Scoring Match" && it.value == "6 Goals" })
        assertTrue(records.any { it.title == "Most Goals in One Match" && it.subject == "Erling Haaland" })
        assertTrue(records.any { it.title == "Top Attacking Club" && it.subject == "Manchester City" })
        assertTrue(records.any { it.title == "Longest Winning Streak" && it.value == "2 Wins" })
    }
}
