package com.example.engine

import com.example.data.model.AwardType
import com.example.data.model.ClubEntity
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.PlayerStatRow
import com.example.data.model.RecordHighlight
import com.example.data.model.SeasonAwardEntity
import kotlin.math.abs
import kotlin.math.roundToInt

object AwardsCalculator {

    /**
     * Computes player stats strictly scoped to either a single competition or ALL COMPETITIONS.
     * Never double-counts a goal, assist, appearance, or MOTM award.
     */
    fun computePlayerStats(
        stats: List<PlayerMatchStatEntity>,
        playersById: Map<String, PlayerEntity>,
        clubsById: Map<String, ClubEntity>,
        competition: CompetitionType? = null // null = ALL COMPETITIONS
    ): List<PlayerStatRow> {
        val scoped = if (competition != null) {
            stats.filter { it.competitionName == competition.name }
        } else {
            stats
        }
        // Deduplicate strictly by (fixtureId, playerId) to prevent double-counting
        val unique = scoped.distinctBy { "${it.fixtureId}_${it.playerId}" }

        return unique.groupBy { it.playerId }.mapNotNull { (playerId, rows) ->
            val player = playersById[playerId] ?: return@mapNotNull null
            val club = clubsById[rows.last().clubId] ?: clubsById[player.clubId] ?: return@mapNotNull null
            val apps = rows.size
            val goals = rows.sumOf { it.goals }
            val assists = rows.sumOf { it.assists }
            val motm = rows.count { it.isMotm }
            val cs = rows.count { it.cleanSheet }
            val saves = rows.sumOf { it.saves }
            val avgRating = if (apps > 0) ((rows.map { it.rating }.average()) * 100.0).roundToInt() / 100.0 else 0.0
            val pSeasonScore = calculatePlayerOfSeasonScore(goals, assists, motm, apps, avgRating)

            PlayerStatRow(
                playerId = player.id,
                playerName = player.fullName,
                clubId = club.id,
                clubName = club.name,
                positionCode = player.position.code,
                appearances = apps,
                goals = goals,
                assists = assists,
                motmCount = motm,
                cleanSheets = cs,
                saves = saves,
                averageRating = avgRating,
                pSeasonScore = pSeasonScore
            )
        }
    }

    /**
     * Transparent Player of the Season formula:
     * Score = (Goals * 4.0) + (Assists * 3.0) + (MOTM * 6.0) + (Apps * 0.6) + (AvgRating * 5.0)
     */
    fun calculatePlayerOfSeasonScore(
        goals: Int,
        assists: Int,
        motm: Int,
        appearances: Int,
        avgRating: Double
    ): Double {
        if (appearances == 0) return 0.0
        val raw = goals * 4.0 + assists * 3.0 + motm * 6.0 + appearances * 0.6 + avgRating * 5.0
        return (raw * 10.0).roundToInt() / 10.0
    }

    fun generateSeasonAwards(
        seasonLabel: String,
        allStats: List<PlayerMatchStatEntity>,
        playersById: Map<String, PlayerEntity>,
        clubsById: Map<String, ClubEntity>
    ): List<SeasonAwardEntity> {
        val awards = mutableListOf<SeasonAwardEntity>()

        fun addAward(
            type: AwardType,
            winner: PlayerStatRow?,
            primaryValue: String,
            breakdown: String
        ) {
            if (winner == null) return
            awards.add(
                SeasonAwardEntity(
                    id = "${seasonLabel}_${type.name}",
                    seasonLabel = seasonLabel,
                    awardTypeName = type.name,
                    playerId = winner.playerId,
                    playerName = winner.playerName,
                    clubId = winner.clubId,
                    clubName = winner.clubName,
                    primaryValue = primaryValue,
                    breakdown = breakdown
                )
            )
        }

        val plStats = computePlayerStats(allStats, playersById, clubsById, CompetitionType.PREMIER_LEAGUE)
        val uclStats = computePlayerStats(allStats, playersById, clubsById, CompetitionType.CHAMPIONS_LEAGUE)
        val uelStats = computePlayerStats(allStats, playersById, clubsById, CompetitionType.EUROPA_LEAGUE)
        val ueclStats = computePlayerStats(allStats, playersById, clubsById, CompetitionType.CONFERENCE_LEAGUE)
        val faStats = computePlayerStats(allStats, playersById, clubsById, CompetitionType.FA_CUP)
        val carStats = computePlayerStats(allStats, playersById, clubsById, CompetitionType.CARABAO_CUP)
        val overallStats = computePlayerStats(allStats, playersById, clubsById, null)

        val plBoot = plStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.PL_GOLDEN_BOOT, plBoot, "${plBoot?.goals} Goals", "${plBoot?.goals}G • ${plBoot?.assists}A in ${plBoot?.appearances} PL apps")

        val plPlaymaker = plStats.sortedWith(compareByDescending<PlayerStatRow> { it.assists }.thenBy { it.appearances }.thenByDescending { it.goals }).firstOrNull { it.assists > 0 }
        addAward(AwardType.PL_PLAYMAKER, plPlaymaker, "${plPlaymaker?.assists} Assists", "${plPlaymaker?.assists}A • ${plPlaymaker?.goals}G in ${plPlaymaker?.appearances} PL apps")

        val uclBoot = uclStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.UCL_GOLDEN_BOOT, uclBoot, "${uclBoot?.goals} Goals", "${uclBoot?.goals}G • ${uclBoot?.assists}A in ${uclBoot?.appearances} UCL apps")

        val uclAssist = uclStats.sortedWith(compareByDescending<PlayerStatRow> { it.assists }.thenBy { it.appearances }.thenByDescending { it.goals }).firstOrNull { it.assists > 0 }
        addAward(AwardType.UCL_ASSIST_LEADER, uclAssist, "${uclAssist?.assists} Assists", "${uclAssist?.assists}A • ${uclAssist?.goals}G in ${uclAssist?.appearances} UCL apps")

        val faBoot = faStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.FA_CUP_TOP_SCORER, faBoot, "${faBoot?.goals} Goals", "${faBoot?.goals}G in ${faBoot?.appearances} FA Cup apps")

        val carBoot = carStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.CARABAO_CUP_TOP_SCORER, carBoot, "${carBoot?.goals} Goals", "${carBoot?.goals}G in ${carBoot?.appearances} Carabao Cup apps")

        val uelBoot = uelStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.UEL_GOLDEN_BOOT, uelBoot, "${uelBoot?.goals} Goals", "${uelBoot?.goals}G in ${uelBoot?.appearances} UEL apps")

        val ueclBoot = ueclStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.UECL_GOLDEN_BOOT, ueclBoot, "${ueclBoot?.goals} Goals", "${ueclBoot?.goals}G in ${ueclBoot?.appearances} UECL apps")

        val ovrBoot = overallStats.sortedWith(compareByDescending<PlayerStatRow> { it.goals }.thenBy { it.appearances }.thenByDescending { it.assists }).firstOrNull { it.goals > 0 }
        addAward(AwardType.OVERALL_GOLDEN_BOOT, ovrBoot, "${ovrBoot?.goals} Goals", "${ovrBoot?.goals}G • ${ovrBoot?.assists}A across ${ovrBoot?.appearances} all-comp apps")

        val ovrAssist = overallStats.sortedWith(compareByDescending<PlayerStatRow> { it.assists }.thenBy { it.appearances }.thenByDescending { it.goals }).firstOrNull { it.assists > 0 }
        addAward(AwardType.OVERALL_ASSIST_LEADER, ovrAssist, "${ovrAssist?.assists} Assists", "${ovrAssist?.assists}A • ${ovrAssist?.goals}G across ${ovrAssist?.appearances} all-comp apps")

        val motmKing = overallStats.sortedWith(compareByDescending<PlayerStatRow> { it.motmCount }.thenByDescending { it.averageRating }).firstOrNull { it.motmCount > 0 }
        addAward(AwardType.MOST_MOTM, motmKing, "${motmKing?.motmCount} MOTM", "${motmKing?.motmCount} awards • ${"%.2f".format(motmKing?.averageRating ?: 0.0)} avg rating")

        val pots = overallStats
            .filter { it.appearances >= 5 }
            .ifEmpty { overallStats }
            .sortedWith(compareByDescending<PlayerStatRow> { it.pSeasonScore }.thenByDescending { it.motmCount })
            .firstOrNull()
        addAward(
            AwardType.PLAYER_OF_THE_SEASON,
            pots,
            "${"%.1f".format(pots?.pSeasonScore ?: 0.0)} pts",
            "${pots?.goals}G(×4) + ${pots?.assists}A(×3) + ${pots?.motmCount}MOTM(×6) + ${pots?.appearances}App(×0.6) + ${"%.2f".format(pots?.averageRating ?: 0.0)}Rat(×5)"
        )

        return awards
    }

    /**
     * Computes club and player records scoped to a single competition or ALL COMPETITIONS.
     */
    fun computeRecords(
        fixtures: List<FixtureEntity>,
        stats: List<PlayerMatchStatEntity>,
        playersById: Map<String, PlayerEntity>,
        clubsById: Map<String, ClubEntity>,
        competition: CompetitionType? = null
    ): List<RecordHighlight> {
        val scopedFx = fixtures.filter {
            it.isCompleted && (competition == null || it.competitionName == competition.name)
        }
        if (scopedFx.isEmpty()) return emptyList()

        val scopedStats = stats
            .filter { competition == null || it.competitionName == competition.name }
            .distinctBy { "${it.fixtureId}_${it.playerId}" }

        val records = mutableListOf<RecordHighlight>()

        // 1. Biggest Win
        scopedFx.maxByOrNull { abs((it.displayHomeScore ?: 0) - (it.displayAwayScore ?: 0)) }
            ?.takeIf { (it.displayHomeScore ?: 0) != (it.displayAwayScore ?: 0) }
            ?.let { fx ->
                val h = fx.displayHomeScore ?: 0
                val a = fx.displayAwayScore ?: 0
                val homeName = clubsById[fx.homeClubId]?.name ?: fx.homeClubId
                val awayName = clubsById[fx.awayClubId]?.name ?: fx.awayClubId
                val winnerId = if (h > a) fx.homeClubId else fx.awayClubId
                records.add(
                    RecordHighlight(
                        title = "Biggest Win",
                        value = "${abs(h - a)} Goal Margin",
                        subject = "$homeName $h–$a $awayName",
                        detail = "${fx.competition.displayName} • ${fx.stageDetail}",
                        clubId = winnerId
                    )
                )
            }

        // 2. Highest-Scoring Match
        scopedFx.maxByOrNull { (it.displayHomeScore ?: 0) + (it.displayAwayScore ?: 0) }
            ?.takeIf { (it.displayHomeScore ?: 0) + (it.displayAwayScore ?: 0) > 0 }
            ?.let { fx ->
                val h = fx.displayHomeScore ?: 0
                val a = fx.displayAwayScore ?: 0
                val homeName = clubsById[fx.homeClubId]?.name ?: fx.homeClubId
                val awayName = clubsById[fx.awayClubId]?.name ?: fx.awayClubId
                records.add(
                    RecordHighlight(
                        title = "Highest-Scoring Match",
                        value = "${h + a} Goals",
                        subject = "$homeName $h–$a $awayName",
                        detail = "${fx.competition.displayName} • ${fx.stageDetail}"
                    )
                )
            }

        // 3. Most Goals in a Single Match (Player)
        scopedStats.maxByOrNull { it.goals }
            ?.takeIf { it.goals > 0 }
            ?.let { st ->
                val p = playersById[st.playerId]
                val c = clubsById[st.clubId]?.name ?: st.clubId
                val fx = scopedFx.find { it.id == st.fixtureId }
                records.add(
                    RecordHighlight(
                        title = "Most Goals in One Match",
                        value = "${st.goals} Goals",
                        subject = p?.fullName ?: st.playerId,
                        detail = "$c${fx?.let { " • ${it.stageDetail}" } ?: ""}",
                        playerId = st.playerId,
                        clubId = st.clubId
                    )
                )
            }

        // 4. Most Assists in a Single Match (Player)
        scopedStats.maxByOrNull { it.assists }
            ?.takeIf { it.assists > 0 }
            ?.let { st ->
                val p = playersById[st.playerId]
                val c = clubsById[st.clubId]?.name ?: st.clubId
                records.add(
                    RecordHighlight(
                        title = "Most Assists in One Match",
                        value = "${st.assists} Assists",
                        subject = p?.fullName ?: st.playerId,
                        detail = c,
                        playerId = st.playerId,
                        clubId = st.clubId
                    )
                )
            }

        // 5. Highest Single-Match Rating
        scopedStats.maxByOrNull { it.rating }?.let { st ->
            val p = playersById[st.playerId]
            val c = clubsById[st.clubId]?.name ?: st.clubId
            records.add(
                RecordHighlight(
                    title = "Best Single-Match Performance",
                    value = "${"%.1f".format(st.rating)} Rating",
                    subject = p?.fullName ?: st.playerId,
                    detail = "$c • ${st.goals}G ${st.assists}A",
                    playerId = st.playerId,
                    clubId = st.clubId
                )
            )
        }

        // Club aggregates
        val clubGoalsFor = mutableMapOf<String, Int>()
        val clubGoalsAgainst = mutableMapOf<String, Int>()
        val clubPlayed = mutableMapOf<String, Int>()
        val clubCleanSheets = mutableMapOf<String, Int>()
        val currentWinStreak = mutableMapOf<String, Int>()
        val maxWinStreak = mutableMapOf<String, Int>()

        scopedFx.sortedBy { it.roundOrder }.forEach { fx ->
            val h = fx.displayHomeScore ?: return@forEach
            val a = fx.displayAwayScore ?: return@forEach
            clubGoalsFor[fx.homeClubId] = (clubGoalsFor[fx.homeClubId] ?: 0) + h
            clubGoalsFor[fx.awayClubId] = (clubGoalsFor[fx.awayClubId] ?: 0) + a
            clubGoalsAgainst[fx.homeClubId] = (clubGoalsAgainst[fx.homeClubId] ?: 0) + a
            clubGoalsAgainst[fx.awayClubId] = (clubGoalsAgainst[fx.awayClubId] ?: 0) + h
            clubPlayed[fx.homeClubId] = (clubPlayed[fx.homeClubId] ?: 0) + 1
            clubPlayed[fx.awayClubId] = (clubPlayed[fx.awayClubId] ?: 0) + 1
            if (a == 0) clubCleanSheets[fx.homeClubId] = (clubCleanSheets[fx.homeClubId] ?: 0) + 1
            if (h == 0) clubCleanSheets[fx.awayClubId] = (clubCleanSheets[fx.awayClubId] ?: 0) + 1

            val homeWon = fx.winnerClubId == fx.homeClubId || (fx.winnerClubId == null && h > a)
            val awayWon = fx.winnerClubId == fx.awayClubId || (fx.winnerClubId == null && a > h)
            currentWinStreak[fx.homeClubId] = if (homeWon) (currentWinStreak[fx.homeClubId] ?: 0) + 1 else 0
            currentWinStreak[fx.awayClubId] = if (awayWon) (currentWinStreak[fx.awayClubId] ?: 0) + 1 else 0
            maxWinStreak[fx.homeClubId] = maxOf(maxWinStreak[fx.homeClubId] ?: 0, currentWinStreak[fx.homeClubId] ?: 0)
            maxWinStreak[fx.awayClubId] = maxOf(maxWinStreak[fx.awayClubId] ?: 0, currentWinStreak[fx.awayClubId] ?: 0)
        }

        // 6. Top Attacking Club
        clubGoalsFor.maxByOrNull { it.value }?.let { (cid, gf) ->
            records.add(
                RecordHighlight(
                    title = "Top Attacking Club",
                    value = "$gf Goals",
                    subject = clubsById[cid]?.name ?: cid,
                    detail = "${clubPlayed[cid] ?: 0} matches played",
                    clubId = cid
                )
            )
        }

        // 7. Best Defensive Club (min 2 matches played)
        val eligibleDef = clubGoalsAgainst.filter { (clubPlayed[it.key] ?: 0) >= 2 }
        eligibleDef.minByOrNull { it.value.toDouble() / (clubPlayed[it.key] ?: 1) }?.let { (cid, ga) ->
            val p = clubPlayed[cid] ?: 1
            records.add(
                RecordHighlight(
                    title = "Best Defensive Club",
                    value = "${"%.2f".format(ga.toDouble() / p)} GA/gm",
                    subject = clubsById[cid]?.name ?: cid,
                    detail = "$ga conceded in $p matches",
                    clubId = cid
                )
            )
        }

        // 8. Most Clean Sheets (Club)
        clubCleanSheets.maxByOrNull { it.value }?.takeIf { it.value > 0 }?.let { (cid, cs) ->
            records.add(
                RecordHighlight(
                    title = "Most Club Clean Sheets",
                    value = "$cs CS",
                    subject = clubsById[cid]?.name ?: cid,
                    detail = "${clubPlayed[cid] ?: 0} matches played",
                    clubId = cid
                )
            )
        }

        // 9. Longest Winning Streak (Club)
        maxWinStreak.maxByOrNull { it.value }?.takeIf { it.value >= 2 }?.let { (cid, streak) ->
            records.add(
                RecordHighlight(
                    title = "Longest Winning Streak",
                    value = "$streak Wins",
                    subject = clubsById[cid]?.name ?: cid,
                    detail = "Consecutive victories",
                    clubId = cid
                )
            )
        }

        return records
    }
}
