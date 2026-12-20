package com.example.engine

import com.example.data.model.ClubEntity
import com.example.data.model.CompetitionType
import com.example.data.model.FixtureEntity
import com.example.data.model.FixtureStage
import com.example.data.model.StandingRow

object StandingsCalculator {

    /**
     * Calculates official standings using Pts -> GD -> GF -> Head-to-Head points -> H2H GD -> Alphabetical.
     */
    fun computeTable(
        clubs: List<ClubEntity>,
        fixtures: List<FixtureEntity>,
        competition: CompetitionType
    ): List<StandingRow> {
        val relevant = fixtures.filter {
            it.competitionName == competition.name &&
                it.isCompleted &&
                (competition == CompetitionType.PREMIER_LEAGUE || it.stageName == FixtureStage.UEFA_LEAGUE_PHASE.name)
        }

        data class Acc(
            var p: Int = 0,
            var w: Int = 0,
            var d: Int = 0,
            var l: Int = 0,
            var gf: Int = 0,
            var ga: Int = 0,
            val form: MutableList<String> = mutableListOf()
        )

        val map = clubs.associate { it.id to Acc() }
        val sortedFixtures = relevant.sortedBy { it.roundOrder }

        sortedFixtures.forEach { fx ->
            val hs = fx.homeScore ?: return@forEach
            val ascore = fx.awayScore ?: return@forEach
            val homeAcc = map[fx.homeClubId] ?: return@forEach
            val awayAcc = map[fx.awayClubId] ?: return@forEach

            homeAcc.p++
            awayAcc.p++
            homeAcc.gf += hs
            homeAcc.ga += ascore
            awayAcc.gf += ascore
            awayAcc.ga += hs

            when {
                hs > ascore -> {
                    homeAcc.w++; homeAcc.form.add("W")
                    awayAcc.l++; awayAcc.form.add("L")
                }
                hs < ascore -> {
                    homeAcc.l++; homeAcc.form.add("L")
                    awayAcc.w++; awayAcc.form.add("W")
                }
                else -> {
                    homeAcc.d++; homeAcc.form.add("D")
                    awayAcc.d++; awayAcc.form.add("D")
                }
            }
        }

        fun h2hScore(aId: String, bId: String): Int {
            var aPts = 0; var bPts = 0
            var aGd = 0; var bGd = 0
            relevant.filter {
                (it.homeClubId == aId && it.awayClubId == bId) ||
                    (it.homeClubId == bId && it.awayClubId == aId)
            }.forEach { fx ->
                val hs = fx.homeScore ?: return@forEach
                val ascore = fx.awayScore ?: return@forEach
                if (fx.homeClubId == aId) {
                    aGd += hs - ascore; bGd += ascore - hs
                    when { hs > ascore -> aPts += 3; hs < ascore -> bPts += 3; else -> { aPts++; bPts++ } }
                } else {
                    bGd += hs - ascore; aGd += ascore - hs
                    when { hs > ascore -> bPts += 3; hs < ascore -> aPts += 3; else -> { aPts++; bPts++ } }
                }
            }
            return when {
                aPts != bPts -> bPts - aPts
                aGd != bGd -> bGd - aGd
                else -> 0
            }
        }

        val sorted = clubs.sortedWith { a, b ->
            val aa = map[a.id]!!
            val ba = map[b.id]!!
            val aPts = aa.w * 3 + aa.d
            val bPts = ba.w * 3 + ba.d
            if (aPts != bPts) return@sortedWith bPts - aPts
            val aGd = aa.gf - aa.ga
            val bGd = ba.gf - ba.ga
            if (aGd != bGd) return@sortedWith bGd - aGd
            if (aa.gf != ba.gf) return@sortedWith ba.gf - aa.gf
            val h2h = h2hScore(a.id, b.id)
            if (h2h != 0) return@sortedWith h2h
            a.name.compareTo(b.name)
        }

        return sorted.mapIndexed { idx, c ->
            val pos = idx + 1
            val acc = map[c.id]!!
            val note = when (competition) {
                CompetitionType.PREMIER_LEAGUE -> when {
                    pos <= 4 -> "UCL"
                    pos == 5 -> "UEL"
                    pos == 6 -> "UECL"
                    pos >= 18 -> "REL"
                    else -> ""
                }
                CompetitionType.CHAMPIONS_LEAGUE -> when {
                    pos <= 8 -> "R16"
                    pos <= 24 -> "PO"
                    else -> "OUT"
                }
                CompetitionType.EUROPA_LEAGUE -> when {
                    pos <= 8 -> "QF"
                    pos <= 16 -> "OUT"
                    else -> ""
                }
                CompetitionType.CONFERENCE_LEAGUE -> when {
                    pos <= 8 -> "QF"
                    else -> "OUT"
                }
                else -> ""
            }
            StandingRow(
                position = pos,
                clubId = c.id,
                clubName = c.name,
                clubShortName = c.shortName,
                played = acc.p,
                won = acc.w,
                drawn = acc.d,
                lost = acc.l,
                goalsFor = acc.gf,
                goalsAgainst = acc.ga,
                goalDifference = acc.gf - acc.ga,
                points = acc.w * 3 + acc.d,
                form = acc.form.takeLast(5),
                statusNote = note
            )
        }
    }
}
