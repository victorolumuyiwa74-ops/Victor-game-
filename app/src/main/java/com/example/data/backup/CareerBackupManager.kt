package com.example.data.backup

import com.example.data.model.ArchivedMatchSummary
import com.example.data.model.FullCareerBackup
import com.example.data.model.PlayerStatRow
import com.example.data.model.SeasonAwardEntity
import com.example.data.model.StandingRow
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object CareerBackupManager {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(FullCareerBackup::class.java).indent("  ")
    private val standingsAdapter = moshi.adapter<List<StandingRow>>(
        Types.newParameterizedType(List::class.java, StandingRow::class.java)
    )
    private val awardsAdapter = moshi.adapter<List<SeasonAwardEntity>>(
        Types.newParameterizedType(List::class.java, SeasonAwardEntity::class.java)
    )
    private val matchSummaryAdapter = moshi.adapter<List<ArchivedMatchSummary>>(
        Types.newParameterizedType(List::class.java, ArchivedMatchSummary::class.java)
    )
    private val playerStatAdapter = moshi.adapter<List<PlayerStatRow>>(
        Types.newParameterizedType(List::class.java, PlayerStatRow::class.java)
    )

    fun encodeBackup(backup: FullCareerBackup): String = backupAdapter.toJson(backup)

    fun decodeBackup(json: String): FullCareerBackup? =
        runCatching { backupAdapter.fromJson(json) }.getOrNull()

    fun encodeStandings(rows: List<StandingRow>): String = standingsAdapter.toJson(rows)
    fun decodeStandings(json: String): List<StandingRow> =
        runCatching { standingsAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeAwards(rows: List<SeasonAwardEntity>): String = awardsAdapter.toJson(rows)
    fun decodeAwards(json: String): List<SeasonAwardEntity> =
        runCatching { awardsAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeMatchSummaries(rows: List<ArchivedMatchSummary>): String = matchSummaryAdapter.toJson(rows)
    fun decodeMatchSummaries(json: String): List<ArchivedMatchSummary> =
        runCatching { matchSummaryAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodePlayerStats(rows: List<PlayerStatRow>): String = playerStatAdapter.toJson(rows)
    fun decodePlayerStats(json: String): List<PlayerStatRow> =
        runCatching { playerStatAdapter.fromJson(json) }.getOrNull().orEmpty()
}
