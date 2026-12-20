package com.example.data.model

enum class CompetitionType(
    val displayName: String,
    val shortName: String,
    val isLeague: Boolean,
    val isEuropean: Boolean,
    val isDomesticCup: Boolean,
    val supportsTwoLegged: Boolean,
    val hasExtraTimeAndPens: Boolean
) {
    PREMIER_LEAGUE("Premier League", "PL", true, false, false, false, false),
    CHAMPIONS_LEAGUE("UEFA Champions League", "UCL", false, true, false, true, true),
    EUROPA_LEAGUE("UEFA Europa League", "UEL", false, true, false, true, true),
    CONFERENCE_LEAGUE("UEFA Conference League", "UECL", false, true, false, true, true),
    FA_CUP("FA Cup", "FAC", false, false, true, false, true),
    CARABAO_CUP("Carabao Cup", "EFL", false, false, true, true, true),
    COMMUNITY_SHIELD("Community Shield", "CS", false, false, true, false, true)
}

enum class Position(val code: String, val label: String, val group: PositionGroup) {
    GK("GK", "Goalkeeper", PositionGroup.GOALKEEPER),
    CB("CB", "Centre-Back", PositionGroup.DEFENDER),
    LB("LB", "Left-Back", PositionGroup.DEFENDER),
    RB("RB", "Right-Back", PositionGroup.DEFENDER),
    DM("DM", "Defensive Midfielder", PositionGroup.MIDFIELDER),
    CM("CM", "Central Midfielder", PositionGroup.MIDFIELDER),
    AM("AM", "Attacking Midfielder", PositionGroup.MIDFIELDER),
    LW("LW", "Left Winger", PositionGroup.FORWARD),
    RW("RW", "Right Winger", PositionGroup.FORWARD),
    ST("ST", "Striker", PositionGroup.FORWARD)
}

enum class PositionGroup(val label: String) {
    GOALKEEPER("Goalkeepers"),
    DEFENDER("Defenders"),
    MIDFIELDER("Midfielders"),
    FORWARD("Forwards")
}

enum class TacticalStyle(val label: String, val attackMod: Double, val defenseMod: Double, val tempoMod: Double) {
    POSSESSION("Possession", 1.04, 1.04, 0.98),
    HIGH_PRESS("High Press", 1.08, 0.99, 1.08),
    COUNTER("Counter-Attack", 1.02, 1.06, 1.02),
    BALANCED("Balanced", 1.00, 1.02, 1.00)
}

enum class MatchStatus {
    SCHEDULED,
    COMPLETED
}

enum class FixtureStage(val label: String, val sortOrder: Int) {
    COMMUNITY_SHIELD_FINAL("Final", 0),
    LEAGUE_MATCHDAY("Matchday", 10),
    UEFA_LEAGUE_PHASE("League Phase", 20),
    UEFA_PLAYOFF("Play-Off Round", 30),
    ROUND_OF_32("Round of 32", 40),
    ROUND_OF_16("Round of 16", 50),
    QUARTER_FINAL("Quarter-Final", 60),
    SEMI_FINAL("Semi-Final", 70),
    FINAL("Final", 80)
}

enum class EventType {
    GOAL,
    ASSIST,
    OWN_GOAL,
    PENALTY_GOAL
}

enum class AwardType(val title: String, val subtitle: String, val competition: CompetitionType?) {
    PL_GOLDEN_BOOT("Premier League Golden Boot", "Top Premier League goalscorer", CompetitionType.PREMIER_LEAGUE),
    PL_PLAYMAKER("Premier League Playmaker", "Most Premier League assists", CompetitionType.PREMIER_LEAGUE),
    UCL_GOLDEN_BOOT("Champions League Golden Boot", "Top Champions League goalscorer", CompetitionType.CHAMPIONS_LEAGUE),
    UCL_ASSIST_LEADER("Champions League Assist Leader", "Most Champions League assists", CompetitionType.CHAMPIONS_LEAGUE),
    FA_CUP_TOP_SCORER("FA Cup Top Scorer", "Top FA Cup goalscorer", CompetitionType.FA_CUP),
    CARABAO_CUP_TOP_SCORER("Carabao Cup Top Scorer", "Top Carabao Cup goalscorer", CompetitionType.CARABAO_CUP),
    UEL_GOLDEN_BOOT("Europa League Golden Boot", "Top Europa League goalscorer", CompetitionType.EUROPA_LEAGUE),
    UECL_GOLDEN_BOOT("Conference League Golden Boot", "Top Conference League goalscorer", CompetitionType.CONFERENCE_LEAGUE),
    OVERALL_GOLDEN_BOOT("Overall Season Golden Boot", "Most goals across all competitions", null),
    OVERALL_ASSIST_LEADER("Overall Season Assist Leader", "Most assists across all competitions", null),
    MOST_MOTM("Most Man of the Match Awards", "Highest MOTM count in all competitions", null),
    PLAYER_OF_THE_SEASON("Player of the Season", "Weighted goals, assists, MOTM, apps & rating", null)
}

enum class SimVolatility(val label: String, val variance: Double) {
    REALISTIC("Realistic", 1.0),
    COMPETITIVE("Balanced", 1.15),
    UNPREDICTABLE("High Upset", 1.32)
}

enum class AppScreen(val label: String, val isPrimaryBottomTab: Boolean) {
    DASHBOARD("Dashboard", true),
    FIXTURES("Fixtures", true),
    STANDINGS("Standings", true),
    STATISTICS("Statistics", true),
    HUB("Hub", true),
    COMPETITIONS("Competitions", false),
    CHELSEA_SQUAD("Chelsea Squad", false),
    CLUB_SQUADS("Club Squads", false),
    PLAYER_PROFILES("Player Profiles", false),
    MATCH_HISTORY("Match History", false),
    CAREER_HISTORY("Career History", false),
    AWARDS("Awards", false),
    SETTINGS("Settings", false)
}
