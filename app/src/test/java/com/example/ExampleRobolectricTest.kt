package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.db.FootballDatabase
import com.example.data.model.SimVolatility
import com.example.data.repository.CareerRepository
import com.example.data.repository.ManualGoalInput
import com.example.data.repository.ManualMatchResultInput
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import com.example.data.model.CompetitionType
import com.example.data.remote.ApiFootballPlayerDto
import com.example.data.remote.ApiFootballService
import com.example.data.remote.ApiFootballSquadEntry
import com.example.data.remote.ApiFootballSquadResponse
import com.example.data.remote.ApiFootballTeamInfo
import com.example.data.remote.OnlineDatabaseUpdater
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import retrofit2.Response

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var db: FootballDatabase
    private lateinit var repo: CareerRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, FootballDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repo = CareerRepository(db.footballDao())
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun offlineCareerLifecycleAndValidationAndBackupRestoreWork() = runTest {
        repo.createCareer("Chelsea Universe", "2026/27", SimVolatility.REALISTIC, true)

        val career = db.footballDao().getCareer()
        assertNotNull(career)
        assertEquals("chelsea", career?.controlledClubId)
        assertEquals("2026/27", career?.currentSeasonLabel)

        val meta = db.footballDao().getDatabaseMeta()
        assertNotNull(meta)
        assertTrue((meta?.completeClubs ?: 0) >= 12)
        assertTrue((meta?.incompleteClubs ?: 0) > 0)

        val fixtures = db.footballDao().getFixturesForSeason("2026/27")
        assertTrue(fixtures.size > 500)

        // Simulate AI until Chelsea match blocks progression
        val report = repo.simulateUntilNextChelseaMatch()
        assertNotNull(report.blockedByChelseaFixture)

        val chelseaFx = report.blockedByChelseaFixture!!
        val homeSquad = db.footballDao().getPlayersByClub(chelseaFx.homeClubId)
        val awaySquad = db.footballDao().getPlayersByClub(chelseaFx.awayClubId)
        val homeScorer = homeSquad.first { it.position.code == "ST" || it.position.code == "AM" }
        val awayPlayer = awaySquad.first()

        // Cross-club scorer MUST be rejected!
        val badScorer = repo.submitChelseaResult(
            ManualMatchResultInput(
                fixtureId = chelseaFx.id,
                homeScore = 1,
                awayScore = 0,
                goals = listOf(ManualGoalInput(chelseaFx.homeClubId, awayPlayer.id, null, false, false, 12)),
                motmPlayerId = homeScorer.id
            )
        )
        assertTrue("Cross-club scorer must be rejected", badScorer.isFailure)

        // Cross-club assist MUST be rejected!
        val badAssist = repo.submitChelseaResult(
            ManualMatchResultInput(
                fixtureId = chelseaFx.id,
                homeScore = 1,
                awayScore = 0,
                goals = listOf(ManualGoalInput(chelseaFx.homeClubId, homeScorer.id, awayPlayer.id, false, false, 12)),
                motmPlayerId = homeScorer.id
            )
        )
        assertTrue("Cross-club assist must be rejected", badAssist.isFailure)

        // Valid result picking opponent player as MOTM -> preserved verbatim!
        val submitted = repo.submitChelseaResult(
            ManualMatchResultInput(
                fixtureId = chelseaFx.id,
                homeScore = 1,
                awayScore = 0,
                goals = listOf(ManualGoalInput(chelseaFx.homeClubId, homeScorer.id, null, false, false, 68)),
                motmPlayerId = awayPlayer.id
            )
        )
        assertTrue(submitted.isSuccess)
        assertEquals(awayPlayer.id, submitted.getOrNull()?.motmPlayerId)

        // Duplicate entry MUST be rejected!
        val duplicate = repo.submitChelseaResult(
            ManualMatchResultInput(
                fixtureId = chelseaFx.id,
                homeScore = 2,
                awayScore = 0,
                goals = emptyList(),
                motmPlayerId = homeScorer.id
            )
        )
        assertTrue("Duplicate Chelsea result must be rejected", duplicate.isFailure)

        // Local JSON backup & restore roundtrip (including databaseMeta)
        val json = repo.exportBackupJson()
        assertTrue(json.contains("Chelsea Universe"))
        repo.resetCareer()
        assertEquals(null, db.footballDao().getCareer())

        val restore = repo.restoreBackupJson(json)
        assertTrue(restore.isSuccess)
        val restoredCareer = repo.observeCareer().first()
        assertEquals("Chelsea Universe", restoredCareer?.careerName)
        assertEquals(awayPlayer.id, db.footballDao().getFixtureById(chelseaFx.id)?.motmPlayerId)
        assertNotNull(db.footballDao().getDatabaseMeta())
    }

    @Test
    fun onlineSquadRefreshPreservesCareerStatsAndEnzoOverride() = runTest {
        repo.createCareer("Sync Test", "2026/27", SimVolatility.REALISTIC, true)
        val chelseaFx = db.footballDao().getFixturesForSeason("2026/27").first { it.isChelseaMatch }
        val homeSquad = db.footballDao().getPlayersByClub(chelseaFx.homeClubId)
        val awaySquad = db.footballDao().getPlayersByClub(chelseaFx.awayClubId)
        val protectedPlayer = homeSquad.first { it.position.code == "AM" || it.position.code == "ST" }

        repo.submitChelseaResult(
            ManualMatchResultInput(
                fixtureId = chelseaFx.id,
                homeScore = 1,
                awayScore = 0,
                goals = listOf(ManualGoalInput(chelseaFx.homeClubId, protectedPlayer.id, null, false, false, 30)),
                motmPlayerId = awaySquad.first().id
            )
        )
        val statsBefore = db.footballDao().getAllStats()

        // Fake API-Football service attempting to move Enzo Fernández to Chelsea & move a stat-protected player
        val fakeService = object : ApiFootballService {
            override suspend fun getTeamSquad(apiKey: String, teamId: Int): Response<ApiFootballSquadResponse> {
                val players = (1..12).map { i ->
                    ApiFootballPlayerDto(id = 1000 + i, name = "API New Player $i", position = if (i == 1) "Goalkeeper" else "Midfielder")
                } + listOf(
                    ApiFootballPlayerDto(id = 9991, name = "Enzo Fernández", position = "Midfielder"),
                    ApiFootballPlayerDto(id = 9992, name = protectedPlayer.fullName, position = "Midfielder")
                )
                return Response.success(
                    ApiFootballSquadResponse(
                        results = 1,
                        response = listOf(ApiFootballSquadEntry(ApiFootballTeamInfo(teamId, "Chelsea"), players))
                    )
                )
            }
        }

        // Missing API key fails gracefully
        val noKeyRepo = CareerRepository(db.footballDao(), onlineUpdater = OnlineDatabaseUpdater(fakeService) { "" })
        assertTrue(noKeyRepo.refreshSquadsFromOnline(listOf("chelsea")).isFailure)

        // With API key, sync merges cleanly while protecting Enzo & career stats!
        val syncedRepo = CareerRepository(db.footballDao(), onlineUpdater = OnlineDatabaseUpdater(fakeService) { "valid-test-key" })
        val outcome = syncedRepo.refreshSquadsFromOnline(listOf("chelsea"))
        assertTrue("Online sync failed: ${outcome.exceptionOrNull()}", outcome.isSuccess)

        val enzoAfter = db.footballDao().getAllPlayers().first { it.fullName == "Enzo Fernández" }
        assertEquals("man_city", enzoAfter.clubId)
        assertTrue(db.footballDao().getPlayersByClub("chelsea").any { it.fullName == "API New Player 1" })
        assertEquals(statsBefore, db.footballDao().getAllStats())
        assertEquals(ApiFootballService.SOURCE_LABEL, db.footballDao().getDatabaseMeta()?.sourceName)
    }

    @Test
    fun fullSeasonProgressionArchivesAwardsAndRollsToNextSeason() = runTest {
        repo.createCareer("Multi-Season", "2026/27", SimVolatility.REALISTIC, true)

        var safety = 0
        while (safety < 120) {
            safety++
            val pending = db.footballDao().getFixturesForSeason("2026/27").filter { !it.isCompleted }.sortedBy { it.roundOrder }
            if (pending.isEmpty()) {
                val gen = repo.checkAndGenerateKnockoutDraws("2026/27")
                if (gen == null) break
                continue
            }
            val chelseaPending = pending.firstOrNull { it.isChelseaMatch && it.roundOrder == pending.first().roundOrder }
            if (chelseaPending != null) {
                val home = db.footballDao().getPlayersByClub(chelseaPending.homeClubId)
                val res = repo.submitChelseaResult(
                    ManualMatchResultInput(
                        fixtureId = chelseaPending.id,
                        homeScore = 2,
                        awayScore = 0,
                        goals = emptyList(),
                        motmPlayerId = home.first().id
                    )
                )
                assertTrue("Chelsea submit failed at ${chelseaPending.stageDetail}: ${res.exceptionOrNull()}", res.isSuccess)
            } else {
                repo.simulateNextAiRound()
            }
        }

        val remaining = db.footballDao().getFixturesForSeason("2026/27").filter { !it.isCompleted }
        assertTrue("Expected all 2026/27 fixtures resolved, remaining=${remaining.size}", remaining.isEmpty())

        val archiveResult = repo.endSeasonAndArchive()
        assertTrue("End season failed: ${archiveResult.exceptionOrNull()}", archiveResult.isSuccess)
        val awards2026 = db.footballDao().getAwardsForSeason("2026/27")
        assertTrue("Expected >= 10 awards generated, got ${awards2026.size}", awards2026.size >= 10)

        // Roll into 2027/28 season & verify history preserved
        val next = repo.startNextSeason()
        assertTrue(next.isSuccess)
        assertEquals("2027/28", next.getOrNull())
        assertEquals(1, db.footballDao().getAllArchives().size)
        assertEquals(awards2026.size, db.footballDao().getAwardsForSeason("2026/27").size)
        assertTrue(db.footballDao().getFixturesForSeason("2027/28").any { it.competitionName == CompetitionType.PREMIER_LEAGUE.name })
    }

    @Test
    fun migration1To2PreservesExistingData() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_v1.db"
        context.deleteDatabase(dbName)
        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(dbName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        db.execSQL(
                            """
                            CREATE TABLE clubs (
                                id TEXT NOT NULL PRIMARY KEY,
                                name TEXT NOT NULL,
                                shortName TEXT NOT NULL,
                                country TEXT NOT NULL,
                                domesticTier TEXT NOT NULL,
                                reputation INTEGER NOT NULL,
                                attackStrength INTEGER NOT NULL,
                                midfieldStrength INTEGER NOT NULL,
                                defenseStrength INTEGER NOT NULL,
                                tacticalStyleName TEXT NOT NULL,
                                accentHex TEXT NOT NULL,
                                isUserControlled INTEGER NOT NULL,
                                inPremierLeague INTEGER NOT NULL,
                                inChampionsLeague INTEGER NOT NULL,
                                inEuropaLeague INTEGER NOT NULL,
                                inConferenceLeague INTEGER NOT NULL
                            )
                            """.trimIndent()
                        )
                        db.execSQL(
                            "INSERT INTO clubs VALUES ('chelsea','Chelsea FC','CHE','England','PL',88,86,85,84,'POSSESSION','#3B82F6',1,1,0,0,0)"
                        )
                    }

                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
                })
                .build()
        )
        val supportDb = helper.writableDatabase
        FootballDatabase.MIGRATION_1_2.migrate(supportDb)

        supportDb.query("SELECT id, squadComplete, dataSource, lastUpdatedAt FROM clubs WHERE id='chelsea'").use { c ->
            assertTrue(c.moveToFirst())
            assertEquals("chelsea", c.getString(0))
            assertEquals(0, c.getInt(1))
            assertFalse(c.getString(2).isBlank())
            assertEquals(0L, c.getLong(3))
        }
        supportDb.query("SELECT name FROM sqlite_master WHERE type='table' AND name='database_meta'").use { c ->
            assertTrue("database_meta table must exist after MIGRATION_1_2", c.moveToFirst())
        }
        helper.close()
        context.deleteDatabase(dbName)
    }
}
