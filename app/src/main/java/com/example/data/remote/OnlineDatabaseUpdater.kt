package com.example.data.remote

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.BuildConfig
import com.example.data.model.ClubEntity
import com.example.data.model.DatabaseMetaEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.Position
import com.example.data.seed.SeedCatalog
import com.example.data.seed.slugId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class SquadRefreshOutcome(
    val clubsUpdated: Int,
    val playersAdded: Int,
    val playersReassigned: Int,
    val skippedClubs: Int,
    val updatedClubs: List<ClubEntity>,
    val mergedPlayers: List<PlayerEntity>,
    val meta: DatabaseMetaEntity
)

class OnlineDatabaseUpdater(
    private val service: ApiFootballService = ApiFootballService.create(),
    private val apiKeyProvider: () -> String = { BuildConfig.FOOTBALL_DATA_API_KEY }
) {
    /**
     * Standard API-Football v3 team IDs for Premier League & major European clubs.
     * Note: Batch kept concise to respect API-Football's free tier limit (100 req/day).
     */
    val teamIdMap: Map<String, Int> = mapOf(
        "arsenal" to 42,
        "aston_villa" to 66,
        "bournemouth" to 35,
        "brentford" to 55,
        "brighton" to 51,
        "chelsea" to 49,
        "crystal_palace" to 52,
        "everton" to 45,
        "fulham" to 36,
        "ipswich" to 57,
        "leeds" to 63,
        "liverpool" to 40,
        "man_city" to 50,
        "man_utd" to 33,
        "newcastle" to 34,
        "nottingham_forest" to 65,
        "sunderland" to 746,
        "tottenham" to 47,
        "real_madrid" to 541,
        "barcelona" to 529,
        "psg" to 85,
        "bayern" to 157,
        "inter" to 505,
        "atletico" to 530,
        "dortmund" to 165,
        "ac_milan" to 489,
        "juventus" to 496,
        "napoli" to 492
    )

    fun hasConfiguredKey(): Boolean {
        val key = apiKeyProvider().trim()
        return key.isNotEmpty() &&
            !key.equals("YOUR_API_FOOTBALL_KEY", ignoreCase = true) &&
            !key.equals("MY_API_KEY", ignoreCase = true)
    }

    fun isOnline(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
            caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
    }

    /**
     * Fetches updated squads from API-Football v3 and safely merges them into the existing
     * local database WITHOUT overwriting career progress, match stats, awards, or the custom
     * `Enzo Fernández -> Manchester City` override.
     */
    suspend fun fetchAndMerge(
        existingClubs: List<ClubEntity>,
        existingPlayers: List<PlayerEntity>,
        protectedPlayerIdsWithStats: Set<String>,
        clubIdsToRefresh: List<String> = teamIdMap.keys.toList(),
        seasonLabel: String = "2026/27",
        nowMillis: Long = System.currentTimeMillis()
    ): Result<SquadRefreshOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val apiKey = apiKeyProvider().trim()
            if (!hasConfiguredKey()) {
                error("API-Football key not configured. Add FOOTBALL_DATA_API_KEY in the AI Studio Secrets panel to enable live squad updates. Offline database remains ready.")
            }

            val clubMap = existingClubs.associateBy { it.id }.toMutableMap()
            val playerByNormalizedName = existingPlayers
                .associateBy { normalizeName(it.fullName) }
                .toMutableMap()
            val playersById = existingPlayers.associateBy { it.id }.toMutableMap()

            var clubsUpdated = 0
            var playersAdded = 0
            var playersReassigned = 0
            var skippedClubs = 0

            for (clubId in clubIdsToRefresh) {
                val teamId = teamIdMap[clubId] ?: run { skippedClubs++; continue }
                val club = clubMap[clubId] ?: run { skippedClubs++; continue }

                val response = try {
                    service.getTeamSquad(apiKey, teamId)
                } catch (e: Exception) {
                    skippedClubs++
                    continue
                }

                if (!response.isSuccessful) {
                    skippedClubs++
                    continue
                }

                val body = response.body()
                val rawPlayers = body?.response?.firstOrNull()?.players.orEmpty()
                    .filter { it.name.isNotBlank() }

                // Reject empty or clearly malformed payloads
                if (rawPlayers.size < 10) {
                    skippedClubs++
                    continue
                }

                for (dto in rawPlayers) {
                    val cleanName = dto.name.trim()
                    val norm = normalizeName(cleanName)

                    // STRICT CUSTOM OVERRIDE: Enzo Fernández MUST remain at Manchester City!
                    if (isEnzoFernandez(norm)) {
                        val existingEnzo = playerByNormalizedName[norm]
                        if (existingEnzo != null && existingEnzo.clubId != "man_city") {
                            val fixed = existingEnzo.copy(clubId = "man_city")
                            playerByNormalizedName[norm] = fixed
                            playersById[fixed.id] = fixed
                        }
                        continue
                    }

                    val existing = playerByNormalizedName[norm]
                    if (existing != null) {
                        // Preserve players with historical stats at their existing club to protect stat attribution
                        if (existing.clubId != clubId && existing.id !in protectedPlayerIdsWithStats) {
                            val moved = existing.copy(clubId = clubId)
                            playerByNormalizedName[norm] = moved
                            playersById[moved.id] = moved
                            playersReassigned++
                        }
                    } else {
                        val pos = mapApiPosition(dto.position)
                        val newId = uniquePlayerId(clubId, cleanName, playersById.keys)
                        val estOvr = (club.reputation - 8).coerceIn(66, 82)
                        val created = buildEstimatedPlayer(newId, cleanName, clubId, pos, estOvr)
                        playerByNormalizedName[norm] = created
                        playersById[created.id] = created
                        playersAdded++
                    }
                }

                val updatedClubSquad = playersById.values.filter { it.clubId == clubId }
                clubMap[clubId] = club.copy(
                    squadComplete = SeedCatalog.isSquadComplete(updatedClubSquad),
                    dataSource = ApiFootballService.SOURCE_LABEL,
                    lastUpdatedAt = nowMillis
                )
                clubsUpdated++
            }

            if (clubsUpdated == 0) {
                error("No clubs could be refreshed from API-Football (check internet connection, API key validity, or daily rate limit). Existing offline database preserved.")
            }

            // Guarantee Enzo override one final time after all merges
            val finalPlayers = playersById.values.map { p ->
                if (isEnzoFernandez(normalizeName(p.fullName)) && p.clubId != "man_city") {
                    p.copy(clubId = "man_city")
                } else p
            }

            val finalClubs = clubMap.values.sortedBy { it.name }
            val completeCount = finalClubs.count { it.squadComplete }
            val incompleteCount = finalClubs.size - completeCount

            val meta = DatabaseMetaEntity(
                id = 1,
                sourceName = ApiFootballService.SOURCE_LABEL,
                lastUpdatedAt = nowMillis,
                seasonLabel = seasonLabel,
                lastSyncMessage = "Synced $clubsUpdated clubs (+$playersAdded players, $playersReassigned reassigned). $completeCount complete, $incompleteCount incomplete. Career stats preserved.",
                totalClubs = finalClubs.size,
                totalPlayers = finalPlayers.size,
                completeClubs = completeCount,
                incompleteClubs = incompleteCount
            )

            SquadRefreshOutcome(
                clubsUpdated = clubsUpdated,
                playersAdded = playersAdded,
                playersReassigned = playersReassigned,
                skippedClubs = skippedClubs,
                updatedClubs = finalClubs,
                mergedPlayers = finalPlayers,
                meta = meta
            )
        }
    }

    private fun isEnzoFernandez(normalizedName: String): Boolean =
        normalizedName == "enzo fernandez" || normalizedName == "e fernandez"

    private fun normalizeName(name: String): String = name.lowercase()
        .replace("á", "a").replace("à", "a").replace("â", "a").replace("ã", "a").replace("ä", "a").replace("å", "a")
        .replace("é", "e").replace("è", "e").replace("ê", "e").replace("ë", "e")
        .replace("í", "i").replace("ì", "i").replace("î", "i").replace("ï", "i")
        .replace("ó", "o").replace("ò", "o").replace("ô", "o").replace("õ", "o").replace("ö", "o").replace("ø", "o")
        .replace("ú", "u").replace("ù", "u").replace("û", "u").replace("ü", "u")
        .replace("ñ", "n").replace("ç", "c").replace("ć", "c").replace("č", "c")
        .replace("š", "s").replace("ş", "s").replace("ž", "z").replace("ğ", "g").replace("ı", "i")
        .replace(Regex("[^a-z0-9 ]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()

    private fun mapApiPosition(apiPos: String?): Position = when (apiPos?.lowercase()?.trim()) {
        "goalkeeper" -> Position.GK
        "defender" -> Position.CB
        "midfielder" -> Position.CM
        "attacker" -> Position.ST
        else -> Position.CM
    }

    private fun uniquePlayerId(clubId: String, fullName: String, existingIds: Set<String>): String {
        val base = slugId(clubId, fullName)
        if (base !in existingIds) return base
        var idx = 2
        while ("${base}_$idx" in existingIds) idx++
        return "${base}_$idx"
    }

    private fun buildEstimatedPlayer(
        id: String,
        fullName: String,
        clubId: String,
        pos: Position,
        ovr: Int
    ): PlayerEntity = when (pos) {
        Position.GK -> PlayerEntity(id, fullName, clubId, pos.name, ovr, 16, 22, 64, 14, 72, goalkeeping = ovr + 1)
        Position.CB -> PlayerEntity(id, fullName, clubId, pos.name, ovr, 44, ovr + 1, 66, 38, 78, goalkeeping = 14)
        Position.ST -> PlayerEntity(id, fullName, clubId, pos.name, ovr, ovr + 1, 40, 68, ovr + 1, 76, goalkeeping = 14)
        else -> PlayerEntity(id, fullName, clubId, pos.name, ovr, ovr - 4, ovr - 6, ovr + 1, ovr - 6, 73, goalkeeping = 14)
    }
}
