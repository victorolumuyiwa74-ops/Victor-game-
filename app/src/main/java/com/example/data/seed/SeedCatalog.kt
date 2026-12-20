package com.example.data.seed

import com.example.data.model.ClubEntity
import com.example.data.model.DatabaseMetaEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.PositionGroup

object SeedCatalog {

    const val SEED_SOURCE_NAME = "Bundled 2026/27 Verified Seed"
    const val SEED_LAST_UPDATED_DATE = "2026-12-19"
    const val SEED_UPDATED_EPOCH_MS = 1797724800000L // 2026-12-19T24:00:00Z approx

    val allPlayers: List<PlayerEntity> =
        PremierLeagueSeedPart1.players +
            PremierLeagueSeedPart2.players +
            EuropeanClubsSeedUCL.players +
            EuropeanClubsSeedMore.players +
            DomesticCupSeed.players

    private val rawClubs: List<ClubEntity> =
        PremierLeagueSeedPart1.clubs +
            PremierLeagueSeedPart2.clubs +
            EuropeanClubsSeedUCL.clubs +
            EuropeanClubsSeedMore.clubs +
            DomesticCupSeed.clubs

    private val playersByClubId: Map<String, List<PlayerEntity>> = allPlayers.groupBy { it.clubId }

    fun isSquadComplete(players: List<PlayerEntity>): Boolean {
        val gks = players.count { it.position.group == PositionGroup.GOALKEEPER }
        val defs = players.count { it.position.group == PositionGroup.DEFENDER }
        val mids = players.count { it.position.group == PositionGroup.MIDFIELDER }
        val fwds = players.count { it.position.group == PositionGroup.FORWARD }
        return players.size >= 20 && gks >= 2 && defs >= 5 && mids >= 5 && fwds >= 3
    }

    val allClubs: List<ClubEntity> = rawClubs.map { club ->
        val squad = playersByClubId[club.id].orEmpty()
        club.copy(
            squadComplete = isSquadComplete(squad),
            dataSource = SEED_SOURCE_NAME,
            lastUpdatedAt = SEED_UPDATED_EPOCH_MS
        )
    }

    val initialDatabaseMeta: DatabaseMetaEntity
        get() {
            val complete = allClubs.count { it.squadComplete }
            return DatabaseMetaEntity(
                id = 1,
                sourceName = SEED_SOURCE_NAME,
                lastUpdatedAt = SEED_UPDATED_EPOCH_MS,
                seasonLabel = "2026/27",
                lastSyncMessage = "Offline database initialized ($SEED_LAST_UPDATED_DATE): $complete complete, ${allClubs.size - complete} marked incomplete.",
                totalClubs = allClubs.size,
                totalPlayers = allPlayers.size,
                completeClubs = complete,
                incompleteClubs = allClubs.size - complete
            )
        }

    /**
     * Explicit transparency notes listing scope, custom assignments, API options, and any data
     * that cannot be verified offline as a full first-team roster.
     */
    val dataVerificationNotes: List<String> = listOf(
        "Data Source & Date: $SEED_SOURCE_NAME (Last updated $SEED_LAST_UPDATED_DATE). LiveScore is referenced conceptually only — no private endpoints are scraped and no unpermitted public API is assumed.",
        "Online Refresh API: Optional squad refreshes use API-Football v3 (api-sports.io /players/squads) when FOOTBALL_DATA_API_KEY is configured in the AI Studio Secrets panel. Without a key or internet, the full game runs 100% offline.",
        "Custom Assignment: Enzo Fernández is assigned to Manchester City instead of Chelsea FC per your career setup instruction. This override is strictly preserved during online refreshes.",
        "Squad Completeness Honesty: 12 major clubs (Chelsea, Arsenal, Liverpool, Man City, Man Utd, Real Madrid, Barcelona, PSG, Bayern, Inter, Atlético, Dortmund) have verified 20–28 player first-team squads. Remaining clubs (10–19 players) are explicitly labeled INCOMPLETE rather than inventing reserve/academy names.",
        "Premier League (20 clubs): Includes promoted sides Coventry City, Ipswich Town, and Hull City, with West Ham United, Burnley, and Wolves in the Championship domestic cup pool.",
        "European Qualification (2026/27): English Champions League clubs are Arsenal, Manchester City, Manchester United, Aston Villa, and Liverpool. Europa League includes Bournemouth, Crystal Palace, and Sunderland. Conference League includes Brighton & Hove Albion. Chelsea FC does not start in Europe for 2026/27 and qualifies dynamically in later seasons.",
        "Unverified / Omitted European Clubs: Real-world 2026/27 UCL debutants Viking FK and Sabah were omitted rather than fabricating players, replaced by Athletic Club and Bayer Leverkusen.",
        "Player Attributes & Ratings: Official proprietary EA/eFootball ratings are not redistributed; attribute values are modeled estimates based on real-world stature and role."
    )

    fun validate(): List<String> {
        val issues = mutableListOf<String>()
        val clubIds = allClubs.map { it.id }
        if (clubIds.size != clubIds.toSet().size) {
            issues.add("Duplicate club IDs detected")
        }
        val playerIds = allPlayers.map { it.id }
        if (playerIds.size != playerIds.toSet().size) {
            val dupes = playerIds.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
            issues.add("Duplicate player IDs detected: $dupes")
        }
        val playerNames = allPlayers.map { it.fullName.lowercase() }
        if (playerNames.size != playerNames.toSet().size) {
            val dupes = playerNames.groupingBy { it }.eachCount().filter { it.value > 1 }.keys
            issues.add("Duplicate player names detected: $dupes")
        }
        val enzo = allPlayers.find { it.fullName == "Enzo Fernández" }
        if (enzo?.clubId != "man_city") {
            issues.add("Enzo Fernández must be assigned to man_city")
        }
        val chelseaHasEnzo = allPlayers.any { it.clubId == "chelsea" && it.fullName.contains("Enzo") }
        if (chelseaHasEnzo) {
            issues.add("Enzo Fernández must not be in Chelsea squad")
        }
        val clubIdSet = clubIds.toSet()
        val orphanPlayers = allPlayers.filter { it.clubId !in clubIdSet }
        if (orphanPlayers.isNotEmpty()) {
            issues.add("Players assigned to missing clubs: ${orphanPlayers.map { it.fullName }}")
        }
        allClubs.forEach { club ->
            val squad = playersByClubId[club.id].orEmpty()
            val groups = squad.map { it.position.group }.toSet()
            if (PositionGroup.GOALKEEPER !in groups) issues.add("${club.name} is missing a Goalkeeper")
            if (PositionGroup.DEFENDER !in groups) issues.add("${club.name} is missing a Defender")
            if (PositionGroup.MIDFIELDER !in groups) issues.add("${club.name} is missing a Midfielder")
            if (PositionGroup.FORWARD !in groups) issues.add("${club.name} is missing a Forward")
        }
        val plCount = allClubs.count { it.inPremierLeague }
        if (plCount != 20) {
            issues.add("Expected 20 Premier League clubs, found $plCount")
        }
        val uclCount = allClubs.count { it.inChampionsLeague }
        if (uclCount != 36) {
            issues.add("Expected 36 Champions League clubs, found $uclCount")
        }
        return issues
    }
}
