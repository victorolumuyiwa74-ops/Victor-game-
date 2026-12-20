package com.example.ui.state

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppScreen
import com.example.data.model.CareerEntity
import com.example.data.model.ClubEntity
import com.example.data.model.CompetitionType
import com.example.data.model.DatabaseMetaEntity
import com.example.data.model.FixtureEntity
import com.example.data.model.MatchEventEntity
import com.example.data.model.PlayerEntity
import com.example.data.model.PlayerMatchStatEntity
import com.example.data.model.PlayerStatRow
import com.example.data.model.RecordHighlight
import com.example.data.model.SeasonArchiveEntity
import com.example.data.model.SeasonAwardEntity
import com.example.data.model.SimVolatility
import com.example.data.model.StandingRow
import com.example.data.repository.CareerRepository
import com.example.data.repository.ManualMatchResultInput
import com.example.engine.AwardsCalculator
import com.example.engine.StandingsCalculator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FootballUiState(
    val isLoading: Boolean = true,
    val isBusy: Boolean = false,
    val career: CareerEntity? = null,
    val clubs: List<ClubEntity> = emptyList(),
    val clubsById: Map<String, ClubEntity> = emptyMap(),
    val players: List<PlayerEntity> = emptyList(),
    val playersById: Map<String, PlayerEntity> = emptyMap(),
    val fixtures: List<FixtureEntity> = emptyList(),
    val events: List<MatchEventEntity> = emptyList(),
    val playerMatchStats: List<PlayerMatchStatEntity> = emptyList(),
    val awards: List<SeasonAwardEntity> = emptyList(),
    val archives: List<SeasonArchiveEntity> = emptyList(),
    val plStandings: List<StandingRow> = emptyList(),
    val uclStandings: List<StandingRow> = emptyList(),
    val uelStandings: List<StandingRow> = emptyList(),
    val ueclStandings: List<StandingRow> = emptyList(),
    val allCompPlayerStats: List<PlayerStatRow> = emptyList(),
    val databaseMeta: DatabaseMetaEntity? = null,
    val hasApiKey: Boolean = false,
    val statusBanner: String? = null,
    val errorMessage: String? = null
) {
    val nextChelseaFixture: FixtureEntity?
        get() = fixtures.firstOrNull { it.isChelseaMatch && !it.isCompleted }

    val lastChelseaResult: FixtureEntity?
        get() = fixtures.lastOrNull { it.isChelseaMatch && it.isCompleted }

    val chelseaPlRow: StandingRow?
        get() = plStandings.firstOrNull { it.clubId == "chelsea" }

    val pendingCount: Int
        get() = fixtures.count { !it.isCompleted }

    val completedCount: Int
        get() = fixtures.count { it.isCompleted }

    val canEndSeason: Boolean
        get() = career != null && !career.seasonCompleted && fixtures.isNotEmpty() && pendingCount == 0

    fun statsForCompetition(competition: CompetitionType?): List<PlayerStatRow> =
        if (competition == null) allCompPlayerStats
        else AwardsCalculator.computePlayerStats(playerMatchStats, playersById, clubsById, competition)

    fun recordsForCompetition(competition: CompetitionType?): List<RecordHighlight> =
        AwardsCalculator.computeRecords(fixtures, playerMatchStats, playersById, clubsById, competition)
}

@OptIn(ExperimentalCoroutinesApi::class)
class FootballViewModel(
    private val repository: CareerRepository
) : ViewModel() {

    private val _isBusy = MutableStateFlow(false)
    private val _statusBanner = MutableStateFlow<String?>(null)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedPlayerId = MutableStateFlow<String?>(null)
    val selectedPlayerId: StateFlow<String?> = _selectedPlayerId.asStateFlow()

    private val _selectedClubId = MutableStateFlow<String>("chelsea")
    val selectedClubId: StateFlow<String> = _selectedClubId.asStateFlow()

    private val _activeResultEntryFixtureId = MutableStateFlow<String?>(null)
    val activeResultEntryFixtureId: StateFlow<String?> = _activeResultEntryFixtureId.asStateFlow()

    private val _selectedStatsCompetition = MutableStateFlow<CompetitionType?>(CompetitionType.PREMIER_LEAGUE)
    val selectedStatsCompetition: StateFlow<CompetitionType?> = _selectedStatsCompetition.asStateFlow()

    private val _selectedStandingsCompetition = MutableStateFlow(CompetitionType.PREMIER_LEAGUE)
    val selectedStandingsCompetition: StateFlow<CompetitionType> = _selectedStandingsCompetition.asStateFlow()

    private val careerFlow = repository.observeCareer()

    private val seasonDataFlow = careerFlow.flatMapLatest { career ->
        if (career == null) {
            flowOf(Triple(emptyList<FixtureEntity>(), emptyList<MatchEventEntity>(), emptyList<PlayerMatchStatEntity>()))
        } else {
            combine(
                repository.observeFixtures(career.currentSeasonLabel),
                repository.observeEvents(career.currentSeasonLabel),
                repository.observeStats(career.currentSeasonLabel)
            ) { f, e, s -> Triple(f, e, s) }
        }
    }

    val uiState: StateFlow<FootballUiState> = combine(
        combine(
            careerFlow,
            repository.observeClubs(),
            repository.observePlayers(),
            repository.observeAwards(),
            repository.observeArchives()
        ) { career, clubs, players, awards, archives ->
            BaseBundle(career, clubs, players, awards, archives)
        },
        seasonDataFlow,
        combine(
            _isBusy,
            _statusBanner,
            _errorMessage,
            repository.observeDatabaseMeta()
        ) { busy, status, err, meta ->
            MetaFlags(busy, status, err, meta)
        }
    ) { base, season, flags ->
        val clubsById = base.clubs.associateBy { it.id }
        val playersById = base.players.associateBy { it.id }
        val (fixtures, events, stats) = season

        val plClubs = base.clubs.filter { it.inPremierLeague }
        val uclClubs = base.clubs.filter { it.inChampionsLeague }
        val uelClubs = base.clubs.filter { it.inEuropaLeague }
        val ueclClubs = base.clubs.filter { it.inConferenceLeague }

        FootballUiState(
            isLoading = false,
            isBusy = flags.busy,
            career = base.career,
            clubs = base.clubs,
            clubsById = clubsById,
            players = base.players,
            playersById = playersById,
            fixtures = fixtures,
            events = events,
            playerMatchStats = stats,
            awards = base.awards,
            archives = base.archives,
            plStandings = if (plClubs.isNotEmpty()) StandingsCalculator.computeTable(plClubs, fixtures, CompetitionType.PREMIER_LEAGUE) else emptyList(),
            uclStandings = if (uclClubs.isNotEmpty()) StandingsCalculator.computeTable(uclClubs, fixtures, CompetitionType.CHAMPIONS_LEAGUE) else emptyList(),
            uelStandings = if (uelClubs.isNotEmpty()) StandingsCalculator.computeTable(uelClubs, fixtures, CompetitionType.EUROPA_LEAGUE) else emptyList(),
            ueclStandings = if (ueclClubs.isNotEmpty()) StandingsCalculator.computeTable(ueclClubs, fixtures, CompetitionType.CONFERENCE_LEAGUE) else emptyList(),
            allCompPlayerStats = AwardsCalculator.computePlayerStats(stats, playersById, clubsById, null),
            databaseMeta = flags.meta,
            hasApiKey = repository.hasConfiguredApiKey(),
            statusBanner = flags.status,
            errorMessage = flags.error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FootballUiState(isLoading = true)
    )

    private data class MetaFlags(
        val busy: Boolean,
        val status: String?,
        val error: String?,
        val meta: DatabaseMetaEntity?
    )

    private data class BaseBundle(
        val career: CareerEntity?,
        val clubs: List<ClubEntity>,
        val players: List<PlayerEntity>,
        val awards: List<SeasonAwardEntity>,
        val archives: List<SeasonArchiveEntity>
    )

    fun navigateTo(screen: AppScreen) {
        _currentScreen.value = screen
    }

    fun openPlayerProfile(playerId: String) {
        _selectedPlayerId.value = playerId
        _currentScreen.value = AppScreen.PLAYER_PROFILES
    }

    fun openClubSquad(clubId: String) {
        _selectedClubId.value = clubId
        _currentScreen.value = if (clubId == "chelsea") AppScreen.CHELSEA_SQUAD else AppScreen.CLUB_SQUADS
    }

    fun openChelseaResultEntry(fixtureId: String) {
        _activeResultEntryFixtureId.value = fixtureId
    }

    fun closeChelseaResultEntry() {
        _activeResultEntryFixtureId.value = null
    }

    fun selectStatsCompetition(comp: CompetitionType?) {
        _selectedStatsCompetition.value = comp
    }

    fun selectStandingsCompetition(comp: CompetitionType) {
        _selectedStandingsCompetition.value = comp
    }

    fun clearMessages() {
        _statusBanner.value = null
        _errorMessage.value = null
    }

    fun createCareer(
        careerName: String,
        startingSeason: String,
        volatility: SimVolatility,
        rotationEnabled: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            runCatching {
                repository.createCareer(careerName, startingSeason, volatility, rotationEnabled)
            }.onSuccess {
                _currentScreen.value = AppScreen.DASHBOARD
                _statusBanner.value = "Career created! Chelsea FC awaits your first eFootball result."
            }.onFailure {
                _errorMessage.value = it.message ?: "Failed to create career."
            }
            _isBusy.value = false
        }
    }

    fun submitChelseaResult(input: ManualMatchResultInput) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.submitChelseaResult(input)
                .onSuccess {
                    _activeResultEntryFixtureId.value = null
                    _statusBanner.value = "Chelsea result saved! Tables, player stats, and MOTM updated."
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Could not save Chelsea match result."
                }
            _isBusy.value = false
        }
    }

    fun simulateNextAiRound() {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            runCatching { repository.simulateNextAiRound() }
                .onSuccess { report -> _statusBanner.value = report.message }
                .onFailure { _errorMessage.value = it.message ?: "AI simulation failed." }
            _isBusy.value = false
        }
    }

    fun simulateUntilNextChelseaMatch() {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            runCatching { repository.simulateUntilNextChelseaMatch() }
                .onSuccess { report -> _statusBanner.value = report.message }
                .onFailure { _errorMessage.value = it.message ?: "AI simulation failed." }
            _isBusy.value = false
        }
    }

    fun endSeason() {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.endSeasonAndArchive()
                .onSuccess { archive ->
                    _statusBanner.value = "Season ${archive.seasonLabel} archived and 12 awards generated!"
                    _currentScreen.value = AppScreen.AWARDS
                }
                .onFailure { _errorMessage.value = it.message ?: "Could not end season." }
            _isBusy.value = false
        }
    }

    fun startNextSeason() {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.startNextSeason()
                .onSuccess { label ->
                    _statusBanner.value = "Welcome to the $label season! European qualification updated."
                    _currentScreen.value = AppScreen.DASHBOARD
                }
                .onFailure { _errorMessage.value = it.message ?: "Could not start next season." }
            _isBusy.value = false
        }
    }

    fun updateSettings(volatility: SimVolatility, rotationEnabled: Boolean) {
        viewModelScope.launch {
            repository.updateCareerSettings(volatility, rotationEnabled)
            _statusBanner.value = "Simulation settings saved offline."
        }
    }

    fun refreshDatabaseOnline() {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.refreshSquadsFromOnline()
                .onSuccess { outcome ->
                    _statusBanner.value = outcome.meta.lastSyncMessage
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Online squad refresh failed. Offline database preserved."
                }
            _isBusy.value = false
        }
    }

    suspend fun exportBackupJson(): String = repository.exportBackupJson()

    fun restoreBackupJson(json: String) {
        viewModelScope.launch {
            _isBusy.value = true
            _errorMessage.value = null
            repository.restoreBackupJson(json)
                .onSuccess { name ->
                    _statusBanner.value = "Restored backup: $name"
                    _currentScreen.value = AppScreen.DASHBOARD
                }
                .onFailure {
                    _errorMessage.value = it.message ?: "Failed to restore backup."
                }
            _isBusy.value = false
        }
    }

    fun resetCareer() {
        viewModelScope.launch {
            _isBusy.value = true
            repository.resetCareer()
            _currentScreen.value = AppScreen.DASHBOARD
            _activeResultEntryFixtureId.value = null
            _statusBanner.value = null
            _errorMessage.value = null
            _isBusy.value = false
        }
    }

    class Factory(private val repository: CareerRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(FootballViewModel::class.java)) {
                return FootballViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
