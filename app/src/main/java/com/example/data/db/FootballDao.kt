package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.model.CareerEntity
import com.example.data.model.ClubEntity
import com.example.data.model.DatabaseMetaEntity
import com.example.data.model.FixtureEntity
import com.example.data.model.MatchEventEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.SeasonArchiveEntity
import com.example.data.model.SeasonAwardEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FootballDao {
    // Career
    @Query("SELECT * FROM careers WHERE id = 1 LIMIT 1")
    fun observeCareer(): Flow<CareerEntity?>

    @Query("SELECT * FROM careers WHERE id = 1 LIMIT 1")
    suspend fun getCareer(): CareerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCareer(career: CareerEntity)

    // Clubs
    @Query("SELECT * FROM clubs ORDER BY name ASC")
    fun observeAllClubs(): Flow<List<ClubEntity>>

    @Query("SELECT * FROM clubs ORDER BY name ASC")
    suspend fun getAllClubs(): List<ClubEntity>

    @Query("SELECT * FROM clubs WHERE id = :id LIMIT 1")
    suspend fun getClubById(id: String): ClubEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertClubs(clubs: List<ClubEntity>)

    // Players
    @Query("SELECT * FROM players ORDER BY overall DESC, fullName ASC")
    fun observeAllPlayers(): Flow<List<PlayerEntity>>

    @Query("SELECT * FROM players ORDER BY overall DESC, fullName ASC")
    suspend fun getAllPlayers(): List<PlayerEntity>

    @Query("SELECT * FROM players WHERE clubId = :clubId ORDER BY overall DESC, fullName ASC")
    suspend fun getPlayersByClub(clubId: String): List<PlayerEntity>

    @Query("SELECT * FROM players WHERE id = :playerId LIMIT 1")
    suspend fun getPlayerById(playerId: String): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayers(players: List<PlayerEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertPlayersIgnore(players: List<PlayerEntity>)

    @Update
    suspend fun updatePlayers(players: List<PlayerEntity>)

    // Fixtures
    @Query("SELECT * FROM fixtures WHERE seasonLabel = :seasonLabel ORDER BY roundOrder ASC, matchdayNumber ASC, id ASC")
    fun observeFixturesForSeason(seasonLabel: String): Flow<List<FixtureEntity>>

    @Query("SELECT * FROM fixtures WHERE seasonLabel = :seasonLabel ORDER BY roundOrder ASC, matchdayNumber ASC, id ASC")
    suspend fun getFixturesForSeason(seasonLabel: String): List<FixtureEntity>

    @Query("SELECT * FROM fixtures ORDER BY seasonLabel ASC, roundOrder ASC")
    suspend fun getAllFixtures(): List<FixtureEntity>

    @Query("SELECT * FROM fixtures WHERE id = :fixtureId LIMIT 1")
    suspend fun getFixtureById(fixtureId: String): FixtureEntity?

    @Query("SELECT * FROM fixtures WHERE seasonLabel = :seasonLabel AND competitionName = :compName ORDER BY roundOrder ASC, matchdayNumber ASC")
    suspend fun getFixturesByCompetition(seasonLabel: String, compName: String): List<FixtureEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFixtures(fixtures: List<FixtureEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFixture(fixture: FixtureEntity)

    // Match Events
    @Query("SELECT * FROM match_events WHERE seasonLabel = :seasonLabel")
    fun observeEventsForSeason(seasonLabel: String): Flow<List<MatchEventEntity>>

    @Query("SELECT * FROM match_events WHERE fixtureId = :fixtureId")
    suspend fun getEventsForFixture(fixtureId: String): List<MatchEventEntity>

    @Query("SELECT * FROM match_events")
    suspend fun getAllEvents(): List<MatchEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvents(events: List<MatchEventEntity>)

    @Query("DELETE FROM match_events WHERE fixtureId = :fixtureId")
    suspend fun deleteEventsForFixture(fixtureId: String)

    // Player Match Stats
    @Query("SELECT * FROM player_match_stats WHERE seasonLabel = :seasonLabel")
    fun observeStatsForSeason(seasonLabel: String): Flow<List<PlayerMatchStatEntity>>

    @Query("SELECT * FROM player_match_stats WHERE seasonLabel = :seasonLabel")
    suspend fun getStatsForSeason(seasonLabel: String): List<PlayerMatchStatEntity>

    @Query("SELECT * FROM player_match_stats WHERE fixtureId = :fixtureId")
    suspend fun getStatsForFixture(fixtureId: String): List<PlayerMatchStatEntity>

    @Query("SELECT * FROM player_match_stats")
    suspend fun getAllStats(): List<PlayerMatchStatEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayerStats(stats: List<PlayerMatchStatEntity>)

    @Query("DELETE FROM player_match_stats WHERE fixtureId = :fixtureId")
    suspend fun deleteStatsForFixture(fixtureId: String)

    // Awards
    @Query("SELECT * FROM season_awards ORDER BY seasonLabel DESC, awardTypeName ASC")
    fun observeAllAwards(): Flow<List<SeasonAwardEntity>>

    @Query("SELECT * FROM season_awards WHERE seasonLabel = :seasonLabel")
    suspend fun getAwardsForSeason(seasonLabel: String): List<SeasonAwardEntity>

    @Query("SELECT * FROM season_awards")
    suspend fun getAllAwards(): List<SeasonAwardEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAwards(awards: List<SeasonAwardEntity>)

    @Query("DELETE FROM season_awards WHERE seasonLabel = :seasonLabel")
    suspend fun deleteAwardsForSeason(seasonLabel: String)

    // Archives
    @Query("SELECT * FROM season_archives ORDER BY seasonNumber DESC")
    fun observeAllArchives(): Flow<List<SeasonArchiveEntity>>

    @Query("SELECT * FROM season_archives ORDER BY seasonNumber DESC")
    suspend fun getAllArchives(): List<SeasonArchiveEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertArchive(archive: SeasonArchiveEntity)

    // Database Metadata
    @Query("SELECT * FROM database_meta WHERE id = 1 LIMIT 1")
    fun observeDatabaseMeta(): Flow<DatabaseMetaEntity?>

    @Query("SELECT * FROM database_meta WHERE id = 1 LIMIT 1")
    suspend fun getDatabaseMeta(): DatabaseMetaEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDatabaseMeta(meta: DatabaseMetaEntity)

    // Transactional helpers
    @Transaction
    suspend fun recordMatchResultAtomic(
        fixture: FixtureEntity,
        events: List<MatchEventEntity>,
        stats: List<PlayerMatchStatEntity>,
        updatedPlayers: List<PlayerEntity>
    ) {
        deleteEventsForFixture(fixture.id)
        deleteStatsForFixture(fixture.id)
        upsertFixture(fixture)
        if (events.isNotEmpty()) upsertEvents(events)
        if (stats.isNotEmpty()) upsertPlayerStats(stats)
        if (updatedPlayers.isNotEmpty()) updatePlayers(updatedPlayers)
    }

    @Transaction
    suspend fun clearAllTables() {
        clearCareers()
        clearClubs()
        clearPlayers()
        clearFixtures()
        clearEvents()
        clearStats()
        clearAwards()
        clearArchives()
        clearDatabaseMeta()
    }

    @Query("DELETE FROM careers")
    suspend fun clearCareers()

    @Query("DELETE FROM clubs")
    suspend fun clearClubs()

    @Query("DELETE FROM players")
    suspend fun clearPlayers()

    @Query("DELETE FROM fixtures")
    suspend fun clearFixtures()

    @Query("DELETE FROM match_events")
    suspend fun clearEvents()

    @Query("DELETE FROM player_match_stats")
    suspend fun clearStats()

    @Query("DELETE FROM season_awards")
    suspend fun clearAwards()

    @Query("DELETE FROM season_archives")
    suspend fun clearArchives()

    @Query("DELETE FROM database_meta")
    suspend fun clearDatabaseMeta()
}
