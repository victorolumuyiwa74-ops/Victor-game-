package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class ApiFootballSquadResponse(
    val results: Int = 0,
    val response: List<ApiFootballSquadEntry> = emptyList(),
    val errors: Map<String, String>? = null
)

@JsonClass(generateAdapter = true)
data class ApiFootballSquadEntry(
    val team: ApiFootballTeamInfo? = null,
    val players: List<ApiFootballPlayerDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class ApiFootballTeamInfo(
    val id: Int = 0,
    val name: String = ""
)

@JsonClass(generateAdapter = true)
data class ApiFootballPlayerDto(
    val id: Int = 0,
    val name: String = "",
    val age: Int? = null,
    val position: String? = null
)

/**
 * Legitimate API-Football v3 (api-sports.io) Retrofit client.
 * Uses the permitted `/players/squads` endpoint (free tier allows 100 requests/day).
 * Requires `FOOTBALL_DATA_API_KEY` configured in the AI Studio Secrets panel.
 */
interface ApiFootballService {

    @GET("players/squads")
    suspend fun getTeamSquad(
        @Header("x-apisports-key") apiKey: String,
        @Query("team") teamId: Int
    ): Response<ApiFootballSquadResponse>

    companion object {
        const val BASE_URL = "https://v3.football.api-sports.io/"
        const val SOURCE_LABEL = "API-Football v3 (api-sports.io)"

        fun create(): ApiFootballService {
            val client = OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ApiFootballService::class.java)
        }
    }
}
