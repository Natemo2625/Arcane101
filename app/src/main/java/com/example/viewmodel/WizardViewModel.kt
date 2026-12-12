package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.ArcaneAudioManager
import com.example.combat.CombatEngine
import com.example.combat.CombatantState
import com.example.combat.CastFxEvent
import com.example.combat.DuelPhase
import com.example.combat.DuelState
import com.example.combat.TeammateUiState
import com.example.data.AccountDeletionResult
import com.example.data.CoopBattleRepository
import com.example.data.ServerAuthorityClient
import com.example.data.ServerCallOutcome
import com.example.data.WizardRepository
import com.example.model.AccountSettings
import com.example.model.CastleItem
import com.example.model.CoopDuelBattle
import com.example.model.CoopRoundAction
import com.example.model.EnemyTemplate
import com.example.model.FurnitureItem
import com.example.model.GearItem
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.PublicWizard
import com.example.model.QuestDef
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.SpellKind
import com.example.model.WizardAppearance
import com.example.model.WizardAppearanceCatalog
import com.example.model.WizardSave
import com.example.model.WorldData
import com.example.world3d.DuelAvatarRenderInfo
import com.example.world3d.DuelEnemyRenderInfo
import com.example.world3d.RemoteWorldPlayer
import com.example.world3d.WorldActionAnim
import com.example.world3d.WorldCollision
import com.example.world3d.WorldGameState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlin.math.hypot
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class WizardViewModel(
    private val repository: WizardRepository,
    private val coopRepository: CoopBattleRepository,
    val currentUserId: String
) : ViewModel() {

    val worldState = WorldGameState()
    private val serverAuthority = ServerAuthorityClient()

    private val reloadTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    private val _selectedWizardId = MutableStateFlow<String?>(null)
    val selectedWizardId: StateFlow<String?> = _selectedWizardId.asStateFlow()

    private val _isInWizardSelect = MutableStateFlow(true)
    val isInWizardSelect: StateFlow<Boolean> = _isInWizardSelect.asStateFlow()

    private val _isCreatingWizard = MutableStateFlow(false)
    val isCreatingWizard: StateFlow<Boolean> = _isCreatingWizard.asStateFlow()

    private val _requiresDeletionReauth = MutableStateFlow(false)
    val requiresDeletionReauth: StateFlow<Boolean> = _requiresDeletionReauth.asStateFlow()

    private val _accountDeletedSignOut = MutableStateFlow(false)
    val accountDeletedSignOut: StateFlow<Boolean> = _accountDeletedSignOut.asStateFlow()

    private val _showTutorial = MutableStateFlow(false)
    val showTutorial: StateFlow<Boolean> = _showTutorial.asStateFlow()
    private var tutorialDismissedThisSession = false

    private var deletionTriggered = false
    private var deletionInFlight = false
    private var deletionMonitorJob: Job? = null
    private var lastTrackedDeletionTargetMs: Long? = null
    private var pendingVictoryJob: Job? = null
    private var coopCreateJob: Job? = null
    private var coopObserverJob: Job? = null
    private var coopAnimationJob: Job? = null
    private var coopTurnTimerJob: Job? = null
    private var turnTimeoutJob: Job? = null
    private var activeTimerBattleId: String? = null
    private var activeTimerRound: Long = -1L
    private var activeTimerParticipantCount: Int = 0
    private var activeTimerStartedAtMs: Long = 0L
    private var timedOutForcedRound: Long = -1L
    private var coopResolvingRound: Long = -1L
    private var coopSyncEnabled: Boolean = false
    private var lastHandledRoundSeq: Long = 0L
    private var lastResolvedHostRound: Long = 0L
    private var pendingLocalCastIndex: Int? = null
    private var pendingLocalWillCastId: String? = null
    private var pendingLocalWillCastPrevCooldown: Int? = null
    private var latestCoopBattle: CoopDuelBattle? = null
    private var lastPresenceSyncMs: Long = 0L
    private var lastSyncedZoneName: String = ""
    private var lastSyncedMoving: Boolean = false
    private var latestPublicWizards: List<PublicWizard> = emptyList()
    private var isAppInForeground: Boolean = true
    private var presenceHeartbeatJob: Job? = null

    private fun <T> Flow<T>.withPermissionRetry(): Flow<T> = this.retryWhen { error, attempt ->
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        val user = Firebase.auth.currentUser
        if (user != null &&
            user.uid == currentUserId &&
            firestoreError?.code == FirebaseFirestoreException.Code.PERMISSION_DENIED &&
            attempt < 2L
        ) {
            delay(350L * (attempt + 1L))
            try {
                user.getIdToken(true).await()
            } catch (_: Exception) {
            }
            true
        } else {
            false
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val accountSettingsState: StateFlow<UiState<AccountSettings?>> = reloadTrigger
        .flatMapLatest {
            flow {
                try {
                    repository.ensureAccountMigrated(currentUserId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Migration check note: ${e.message}")
                }
                emitAll(repository.observeAccountSettings(currentUserId))
            }
                .map<AccountSettings?, UiState<AccountSettings?>> { settings ->
                    UiState.Success(settings)
                }
                .withPermissionRetry()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (Firebase.auth.currentUser?.uid != currentUserId) {
                        emit(UiState.Loading)
                        return@catch
                    }
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing account settings", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load account settings"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
            initialValue = UiState.Loading
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val wizardsState: StateFlow<UiState<List<WizardSave>>> = reloadTrigger
        .flatMapLatest {
            flow {
                try {
                    repository.ensureAccountMigrated(currentUserId)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    Log.w(TAG, "Migration check note: ${e.message}")
                }
                emitAll(repository.observeWizards(currentUserId))
            }
                .map<List<WizardSave>, UiState<List<WizardSave>>> { list ->
                    UiState.Success(list)
                }
                .withPermissionRetry()
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    if (Firebase.auth.currentUser?.uid != currentUserId) {
                        emit(UiState.Loading)
                        return@catch
                    }
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing wizards", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load wizard profiles"))
                }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
            initialValue = UiState.Loading
        )

    val wizardState: StateFlow<UiState<WizardSave?>> = combine(
        wizardsState,
        accountSettingsState,
        _selectedWizardId
    ) { wizRes, settingsRes, chosenId ->
        when {
            wizRes is UiState.Error -> UiState.Error(wizRes.message)
            settingsRes is UiState.Error -> UiState.Error(settingsRes.message)
            wizRes is UiState.Loading || settingsRes is UiState.Loading -> UiState.Loading
            wizRes is UiState.Success && settingsRes is UiState.Success -> {
                val list = wizRes.data
                val settings = settingsRes.data
                val preferredId = chosenId?.takeIf { id -> list.any { it.id == id } }
                    ?: settings?.activeWizardId?.takeIf { id -> list.any { it.id == id } }
                    ?: list.firstOrNull()?.id
                val active = list.firstOrNull { it.id == preferredId }
                if (active != null) {
                    worldState.playerName = active.wizardName.ifBlank { "Wizard" }
                    worldState.playerSchool = active.magicSchool
                    worldState.playerAppearance = active.appearance
                    worldState.equippedHatId = active.visualHatId
                    worldState.equippedRobeId = active.visualRobeId
                    worldState.equippedWandId = active.visualWandId
                    worldState.equippedPetId = active.equippedPetId.ifBlank { "pet_imp" }
                    worldState.equippedCastleId = active.equippedCastleId.ifBlank { "castle_dorm" }
                    worldState.placedFurnitureIds = active.placedFurnitureIds
                }
                UiState.Success(active)
            }
            else -> UiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
        initialValue = UiState.Loading
    )

    private val _activeDuel = MutableStateFlow<DuelState?>(null)
    val activeDuel: StateFlow<DuelState?> = _activeDuel.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val openBattlesState: StateFlow<UiState<List<CoopDuelBattle>>> = reloadTrigger
        .flatMapLatest { coopRepository.observeOpenBattles() }
        .map<List<CoopDuelBattle>, UiState<List<CoopDuelBattle>>> { UiState.Success(it) }
        .withPermissionRetry()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            if (Firebase.auth.currentUser?.uid != currentUserId) {
                emit(UiState.Loading)
                return@catch
            }
            emit(UiState.Error((fsErr ?: error).message ?: "Failed to load active battles"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
            initialValue = UiState.Loading
        )

    private val _bannerMessage = MutableStateFlow<String?>(null)
    val bannerMessage: StateFlow<String?> = _bannerMessage.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _trackedQuestId = MutableStateFlow<String?>(null)
    val trackedQuestId: StateFlow<String?> = _trackedQuestId.asStateFlow()

    init {
        viewModelScope.launch {
            accountSettingsState.collect { st ->
                val settings = (st as? UiState.Success)?.data
                val sched = settings?.deletionScheduledForMs
                if (sched == null) {
                    deletionTriggered = false
                    lastTrackedDeletionTargetMs = null
                    _requiresDeletionReauth.value = false
                    deletionMonitorJob?.cancel()
                    deletionMonitorJob = null
                } else if (sched != lastTrackedDeletionTargetMs || deletionMonitorJob?.isActive != true) {
                    lastTrackedDeletionTargetMs = sched
                    startDeletionMonitor(sched)
                }

                if (settings != null &&
                    !settings.tutorialCompleted &&
                    !tutorialDismissedThisSession &&
                    !_isInWizardSelect.value &&
                    !_isCreatingWizard.value &&
                    !_showTutorial.value
                ) {
                    _showTutorial.value = true
                }
            }
        }
        startPresenceHeartbeatLoop()
        viewModelScope.launch {
            coopRepository.cleanupStaleHostedBattles(activeBattleId = _activeDuel.value?.battleId)
            repository.cleanupOrphanedPublicPresenceIfNoWizards(currentUserId)
        }
    }

    private fun startPresenceHeartbeatLoop() {
        presenceHeartbeatJob?.cancel()
        presenceHeartbeatJob = viewModelScope.launch {
            while (isActive) {
                delay(20_000L)
                if (!isAppInForeground) continue
                if (_isInWizardSelect.value || _isCreatingWizard.value) continue
                syncWorldPresence(force = true)
                val duel = _activeDuel.value
                val battleId = duel?.battleId
                if (battleId != null &&
                    duel.phase != DuelPhase.VICTORY &&
                    duel.phase != DuelPhase.DEFEAT &&
                    (latestCoopBattle?.hostId == currentUserId || duel.hostId == currentUserId)
                ) {
                    coopRepository.touchBattleHeartbeat(battleId)
                }
            }
        }
    }

    fun setAppForeground(inForeground: Boolean) {
        if (isAppInForeground == inForeground) return
        isAppInForeground = inForeground
        if (inForeground) {
            if (!_isInWizardSelect.value && !_isCreatingWizard.value) {
                syncWorldPresence(force = true)
            }
        } else {
            viewModelScope.launch(NonCancellable) {
                repository.setPublicPresenceOffline(currentUserId)
            }
        }
    }

    suspend fun prepareSignOutCleanup() {
        val duel = _activeDuel.value
        val save = (wizardState.value as? UiState.Success)?.data
        val wizardName = save?.wizardName ?: "Wizard"
        val battleId = duel?.battleId
        val shouldLeaveActive = battleId != null &&
            duel.phase != DuelPhase.VICTORY &&
            duel.phase != DuelPhase.DEFEAT

        resetDuelRuntimeTracking()
        worldState.duelTeammates = emptyList()
        worldState.duelOpposingWizards = emptyList()
        worldState.duelIsPvp = false
        worldState.duelIsTrainingDummy = false
        worldState.clearDuelAnim()
        worldState.duelMode = false
        worldState.updateRemotePlayers(emptyList())
        _activeDuel.value = null

        withContext(NonCancellable) {
            withTimeoutOrNull(2_500L) {
                if (shouldLeaveActive) {
                    coopRepository.leaveOrCancelBattle(battleId, wizardName)
                }
                coopRepository.leaveOrCancelAllActiveBattlesForUser(wizardName)
                repository.setPublicPresenceOffline(currentUserId)
            }
        }
    }

    private fun startDeletionMonitor(scheduledForMs: Long) {
        deletionMonitorJob?.cancel()
        deletionMonitorJob = viewModelScope.launch {
            var attempt = 0
            while (isActive) {
                val latestSched = (accountSettingsState.value as? UiState.Success)?.data?.deletionScheduledForMs
                if (latestSched == null) {
                    deletionTriggered = false
                    break
                }
                if (_requiresDeletionReauth.value) {
                    delay(3_000L)
                    continue
                }
                val remaining = latestSched - System.currentTimeMillis()
                if (remaining > 0L) {
                    delay(remaining.coerceAtMost(60_000L))
                    continue
                }
                if (deletionInFlight) {
                    delay(1_000L)
                    continue
                }
                deletionTriggered = true
                val succeeded = executeExpiredDeletionInternal()
                if (succeeded) {
                    break
                }
                attempt++
                val retryDelayMs = when (attempt) {
                    1 -> 5_000L
                    2 -> 15_000L
                    3 -> 30_000L
                    else -> 60_000L
                }
                delay(retryDelayMs)
            }
        }
    }

    fun recheckExpiredDeletionIfDue() {
        val sched = (accountSettingsState.value as? UiState.Success)?.data?.deletionScheduledForMs
        if (sched != null && System.currentTimeMillis() >= sched && !_requiresDeletionReauth.value) {
            if (deletionMonitorJob?.isActive != true) {
                startDeletionMonitor(sched)
            } else if (!deletionInFlight) {
                executeExpiredDeletionNow()
            }
        }
    }

    fun selectTrackedQuest(questId: String?) {
        _trackedQuestId.value = questId
    }

    fun retryObserve() {
        viewModelScope.launch {
            try {
                Firebase.auth.currentUser?.getIdToken(true)?.await()
            } catch (_: Exception) {
            }
            reloadTrigger.emit(Unit)
        }
    }

    fun clearBanner() {
        _bannerMessage.value = null
    }

    fun showBanner(msg: String) {
        _bannerMessage.value = msg
    }

    // === MULTI-WIZARD SELECTOR & 24H ACCOUNT DELETION ===

    fun highlightWizard(wizardId: String) {
        _selectedWizardId.value = wizardId
    }

    fun selectWizardAndPlay(wizard: WizardSave) {
        _selectedWizardId.value = wizard.id
        _isCreatingWizard.value = false
        _isInWizardSelect.value = false
        worldState.visitingEstateOwnerId = ""
        worldState.teleportToZone(SpiralZone.WIZARD_COMMONS, 0f, 3.8f)
        val settings = (accountSettingsState.value as? UiState.Success)?.data
        if (settings?.tutorialCompleted != true && !tutorialDismissedThisSession) {
            _showTutorial.value = true
        }
        viewModelScope.launch {
            repository.selectActiveWizard(currentUserId, wizard)
            syncWorldPresence(force = true)
        }
        syncRemoteWorldPlayers(latestPublicWizards)
    }

    fun enterWizardSelect() {
        exitDuel(fled = _activeDuel.value?.phase != DuelPhase.VICTORY && _activeDuel.value != null)
        _showTutorial.value = false
        _isCreatingWizard.value = false
        _isInWizardSelect.value = true
        worldState.updateRemotePlayers(emptyList())
        viewModelScope.launch(NonCancellable) {
            repository.setPublicPresenceOffline(currentUserId)
        }
    }

    fun openCreateNewWizard() {
        _isCreatingWizard.value = true
    }

    fun cancelCreateWizard() {
        _isCreatingWizard.value = false
    }

    fun createWizard(
        name: String,
        school: MagicSchool,
        appearance: WizardAppearance = WizardAppearance(),
        newAccountDeletionCode: String? = null,
        replayTutorial: Boolean = false
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val settings = (accountSettingsState.value as? UiState.Success)?.data
            val shouldStartTutorial = (settings == null || !settings.tutorialCompleted) || replayTutorial
            val result = repository.createWizard(
                userId = currentUserId,
                wizardName = name,
                school = school,
                appearance = appearance,
                newAccountDeletionCode = newAccountDeletionCode
            )
            _isBusy.value = false
            result.onSuccess { slotId ->
                _selectedWizardId.value = slotId
                _isCreatingWizard.value = false
                _isInWizardSelect.value = false
                worldState.visitingEstateOwnerId = ""
                worldState.teleportToZone(SpiralZone.WIZARD_COMMONS, 0f, 3.8f)
                if (shouldStartTutorial) {
                    tutorialDismissedThisSession = false
                    _showTutorial.value = true
                } else {
                    _showTutorial.value = false
                }
                syncWorldPresence(force = true)
                syncRemoteWorldPlayers(latestPublicWizards)
                _bannerMessage.value = "Created Wizard $name (${school.displayName})!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Could not create wizard."
            }
        }
    }

    fun completeTutorial() {
        _showTutorial.value = false
        tutorialDismissedThisSession = true
        worldState.triggerWorldAction(WorldActionAnim.VICTORY_CHEER, 1.1f)
        viewModelScope.launch {
            repository.markTutorialCompleted(currentUserId)
        }
    }

    fun dismissTutorialOptional() {
        val completed = (accountSettingsState.value as? UiState.Success)?.data?.tutorialCompleted == true
        if (!completed) return
        _showTutorial.value = false
        tutorialDismissedThisSession = true
    }

    fun openTutorialOptional() {
        _showTutorial.value = true
    }

    fun deleteWizard(wizard: WizardSave) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteWizard(currentUserId, wizard.id)
            _isBusy.value = false
            res.onSuccess {
                if (_selectedWizardId.value == wizard.id) {
                    _selectedWizardId.value = null
                }
                _bannerMessage.value = "Deleted wizard ${wizard.wizardName}."
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Could not delete wizard."
            }
        }
    }

    fun requestFullDataDeletion(enteredSecurityCode: String?) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.requestFullDataDeletion(currentUserId, enteredSecurityCode)
            _isBusy.value = false
            res.onSuccess {
                _bannerMessage.value = "Full account deletion scheduled in 24 hours. You can cancel anytime before then."
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Unable to schedule deletion."
            }
        }
    }

    fun cancelFullDataDeletion() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.cancelFullDataDeletion(currentUserId)
            _isBusy.value = false
            res.onSuccess {
                deletionTriggered = false
                _requiresDeletionReauth.value = false
                _bannerMessage.value = "Scheduled full account deletion cancelled."
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Unable to cancel deletion."
            }
        }
    }

    fun executeExpiredDeletionNow() {
        if (deletionInFlight) return
        viewModelScope.launch {
            executeExpiredDeletionInternal()
        }
    }

    fun completeReauthDeletionWithToken(idToken: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val reauthRes = repository.reauthenticateWithGoogleIdToken(idToken)
            if (reauthRes.isFailure) {
                _isBusy.value = false
                _bannerMessage.value = reauthRes.exceptionOrNull()?.localizedMessage
                    ?: "Google re-verification failed. Please try again."
                return@launch
            }
            _requiresDeletionReauth.value = false
            _isBusy.value = false
            executeExpiredDeletionInternal()
        }
    }

    private suspend fun executeExpiredDeletionInternal(): Boolean {
        if (deletionInFlight) return false
        deletionInFlight = true
        _isBusy.value = true
        return try {
            when (val res = repository.executeExpiredAccountDeletion(currentUserId)) {
                AccountDeletionResult.Completed -> {
                    deletionMonitorJob?.cancel()
                    deletionMonitorJob = null
                    _selectedWizardId.value = null
                    _activeDuel.value = null
                    _isCreatingWizard.value = false
                    _isInWizardSelect.value = true
                    _requiresDeletionReauth.value = false
                    _accountDeletedSignOut.value = true
                    _bannerMessage.value = "Your account and all wizard data have been permanently deleted."
                    true
                }
                AccountDeletionResult.RequiresRecentLogin -> {
                    _requiresDeletionReauth.value = true
                    _bannerMessage.value = "Verify Google Sign-In to permanently delete your account."
                    false
                }
                is AccountDeletionResult.Failed -> {
                    deletionTriggered = false
                    _bannerMessage.value = res.message
                    false
                }
            }
        } finally {
            _isBusy.value = false
            deletionInFlight = false
        }
    }

    // === APPEARANCE & WORLD ===

    fun updateAppearance(appearance: WizardAppearance) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        updateWizardCustomization(
            targetWizardId = save.id,
            wizardName = save.wizardName,
            appearance = appearance,
            cosmeticHatId = save.cosmeticHatId,
            cosmeticRobeId = save.cosmeticRobeId,
            cosmeticWandId = save.cosmeticWandId,
            petNames = save.petNames
        )
    }

    fun updateWizardCustomization(
        targetWizardId: String? = null,
        wizardName: String,
        appearance: WizardAppearance,
        cosmeticHatId: String,
        cosmeticRobeId: String,
        cosmeticWandId: String,
        petNames: Map<String, String>
    ) {
        val allWizards = (wizardsState.value as? UiState.Success)?.data.orEmpty()
        val activeSave = (wizardState.value as? UiState.Success)?.data
        val target = if (!targetWizardId.isNullOrBlank()) {
            allWizards.firstOrNull { it.id == targetWizardId }
        } else {
            activeSave
        } ?: return

        val cleanName = wizardName.trim()
        if (cleanName.length !in 2..24) {
            _bannerMessage.value = "Wizard name must be 2 to 24 characters."
            return
        }

        val discovered = target.effectiveDiscoveredGearIds
        val discoveredSet = discovered.toSet()
        val validHat = cosmeticHatId.trim().takeIf {
            it.isNotEmpty() && discoveredSet.contains(it) && SpellCatalog.getGear(it).slot == GearSlot.HAT
        }.orEmpty()
        val validRobe = cosmeticRobeId.trim().takeIf {
            it.isNotEmpty() && discoveredSet.contains(it) && SpellCatalog.getGear(it).slot == GearSlot.ROBE
        }.orEmpty()
        val validWand = cosmeticWandId.trim().takeIf {
            it.isNotEmpty() && discoveredSet.contains(it) && SpellCatalog.getGear(it).slot == GearSlot.WAND
        }.orEmpty()

        val sanitizedAppearance = appearance.copy(
            skinToneIndex = appearance.skinToneIndex.coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex),
            hairStyleIndex = appearance.hairStyleIndex.coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex),
            hairColorIndex = appearance.hairColorIndex.coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex),
            hatStyleIndex = appearance.hatStyleIndex.coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex),
            robeTrimColorIndex = appearance.robeTrimColorIndex.coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex),
            hatColorIndex = appearance.hatColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            robeColorIndex = appearance.robeColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            wandColorIndex = appearance.wandColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            petColorIndex = appearance.petColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1
        )

        val sanitizedPetNames = petNames.entries
            .mapNotNull { (k, v) ->
                val key = k.trim()
                val valClean = v.trim().take(20)
                if (key.isBlank() || valClean.isBlank()) null else key to valClean
            }
            .take(40)
            .toMap()

        val activePetId = target.equippedPetId.ifBlank { "pet_imp" }
        val activePetDisplayName = sanitizedPetNames[activePetId]?.takeIf { it.isNotBlank() }
            ?: SpellCatalog.getGear(activePetId).name

        val fields = mutableMapOf<String, Any>(
            "wizardName" to cleanName,
            "skinToneIndex" to sanitizedAppearance.skinToneIndex.toLong(),
            "hairStyleIndex" to sanitizedAppearance.hairStyleIndex.toLong(),
            "hairColorIndex" to sanitizedAppearance.hairColorIndex.toLong(),
            "hatStyleIndex" to sanitizedAppearance.hatStyleIndex.toLong(),
            "robeTrimColorIndex" to sanitizedAppearance.robeTrimColorIndex.toLong(),
            "hatColorIndex" to sanitizedAppearance.hatColorIndex.toLong(),
            "robeColorIndex" to sanitizedAppearance.robeColorIndex.toLong(),
            "wandColorIndex" to sanitizedAppearance.wandColorIndex.toLong(),
            "petColorIndex" to sanitizedAppearance.petColorIndex.toLong(),
            "isFemale" to sanitizedAppearance.isFemale,
            "cosmeticHatId" to validHat,
            "cosmeticRobeId" to validRobe,
            "cosmeticWandId" to validWand,
            "petNames" to sanitizedPetNames,
            "discoveredGearIds" to discovered
        )

        val isUpdatingActive = (activeSave?.id == target.id)
        val publicPatch = if (isUpdatingActive && !_isInWizardSelect.value && !_isCreatingWizard.value) {
            mapOf(
                "wizardName" to cleanName,
                "skinToneIndex" to sanitizedAppearance.skinToneIndex.toLong(),
                "hairStyleIndex" to sanitizedAppearance.hairStyleIndex.toLong(),
                "hairColorIndex" to sanitizedAppearance.hairColorIndex.toLong(),
                "hatStyleIndex" to sanitizedAppearance.hatStyleIndex.toLong(),
                "robeTrimColorIndex" to sanitizedAppearance.robeTrimColorIndex.toLong(),
                "hatColorIndex" to sanitizedAppearance.hatColorIndex.toLong(),
                "robeColorIndex" to sanitizedAppearance.robeColorIndex.toLong(),
                "wandColorIndex" to sanitizedAppearance.wandColorIndex.toLong(),
                "petColorIndex" to sanitizedAppearance.petColorIndex.toLong(),
                "isFemale" to sanitizedAppearance.isFemale,
                "cosmeticHatId" to validHat,
                "cosmeticRobeId" to validRobe,
                "cosmeticWandId" to validWand,
                "equippedPetName" to activePetDisplayName.take(32)
            )
        } else null

        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateWizardFields(
                userId = currentUserId,
                wizardId = target.id,
                fields = fields,
                publicPatch = publicPatch
            )
            _isBusy.value = false
            res.onSuccess {
                if (isUpdatingActive) {
                    worldState.playerName = cleanName
                    worldState.playerAppearance = sanitizedAppearance
                    worldState.equippedHatId = validHat.ifBlank { target.equippedHatId }.ifBlank { "hat_apprentice" }
                    worldState.equippedRobeId = validRobe.ifBlank { target.equippedRobeId }.ifBlank { "robe_apprentice" }
                    worldState.equippedWandId = validWand.ifBlank { target.equippedWandId }.ifBlank { "wand_ember" }
                    if (!_isInWizardSelect.value && !_isCreatingWizard.value) {
                        syncWorldPresence(force = true)
                    }
                }
                _bannerMessage.value = "Updated look for $cleanName!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Failed to update customization."
            }
        }
    }

    fun renamePet(petId: String, newName: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val cleanKey = petId.trim().ifBlank { return }
        val cleanVal = newName.trim().take(20)
        val updatedNames = save.petNames.toMutableMap().apply {
            if (cleanVal.isBlank()) remove(cleanKey) else put(cleanKey, cleanVal)
        }.takeIf { it.size <= 40 } ?: return
        val activePetId = save.equippedPetId.ifBlank { "pet_imp" }
        val publicPatch = if (cleanKey == activePetId && !_isInWizardSelect.value) {
            mapOf("equippedPetName" to (cleanVal.ifBlank { SpellCatalog.getGear(activePetId).name }).take(32))
        } else null
        viewModelScope.launch {
            repository.updateWizardFields(
                userId = currentUserId,
                wizardId = save.id,
                fields = mapOf("petNames" to updatedNames),
                publicPatch = publicPatch
            ).onSuccess {
                val display = cleanVal.ifBlank { SpellCatalog.getGear(cleanKey).name }
                _bannerMessage.value = "Pet renamed to $display!"
            }
        }
    }

    fun onWispCollected(isHealth: Boolean) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val nextHp = if (isHealth) (save.currentHp + (save.maxHp * 0.25f).toLong()).coerceAtMost(save.maxHp) else save.currentHp
        val nextMana = if (!isHealth) (save.currentMana + (save.maxMana * 0.35f).toLong()).coerceAtMost(save.maxMana) else save.currentMana
        if (nextHp == save.currentHp && nextMana == save.currentMana) return

        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf("currentHp" to nextHp, "currentMana" to nextMana)
            )
        }
    }

    fun onZoneChanged(zone: SpiralZone, enteringOwnEstate: Boolean = true) {
        if (!zone.isPrivateEstate || enteringOwnEstate) {
            worldState.visitingEstateOwnerId = ""
        }
        syncRemoteWorldPlayers(latestPublicWizards)
        syncWorldPresence(force = true)
    }

    fun syncWorldPresence(force: Boolean = false) {
        if (_isInWizardSelect.value || _isCreatingWizard.value) return
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val zoneNow = worldState.zone
        val isMoving = hypot(worldState.moveInputX, worldState.moveInputY) > 0.08f || worldState.walkSpeedNorm > 0.1f
        val nowMs = System.currentTimeMillis()
        val stoppedMoving = lastSyncedMoving && !isMoving
        val zoneChanged = lastSyncedZoneName != zoneNow.displayName
        if (!force && !stoppedMoving && !zoneChanged) {
            if (!isMoving && (nowMs - lastPresenceSyncMs) < 3_000L) return
            if (isMoving && (nowMs - lastPresenceSyncMs) < 250L) return
        }
        lastPresenceSyncMs = nowMs
        lastSyncedZoneName = zoneNow.displayName
        lastSyncedMoving = isMoving

        val estateOwner = if (zoneNow.isPrivateEstate) {
            worldState.visitingEstateOwnerId.ifBlank { currentUserId }
        } else {
            ""
        }
        viewModelScope.launch {
            repository.updatePublicPresence(
                userId = currentUserId,
                wizard = save,
                currentZone = zoneNow.displayName,
                estateOwnerId = estateOwner,
                posX = worldState.playerX,
                posZ = worldState.playerZ,
                posYaw = worldState.playerYaw,
                walkSpeed = if (isMoving) 1f else 0f
            )
        }
    }

    fun syncRemoteWorldPlayers(publicWizards: List<PublicWizard>) {
        latestPublicWizards = publicWizards
        val nowMs = System.currentTimeMillis()
        val zoneNow = worldState.zone
        val myEstateContext = worldState.visitingEstateOwnerId.ifBlank { currentUserId }

        val mapped = publicWizards
            .asSequence()
            .filter { it.userId != currentUserId }
            .filter { it.currentZone == zoneNow.displayName }
            .filter { it.isOnlineRecently(nowMs, maxAgeMs = 45_000L) }
            .filter {
                if (!zoneNow.isPrivateEstate) true
                else it.estateOwnerId.ifBlank { it.userId } == myEstateContext
            }
            .map { w ->
                RemoteWorldPlayer(
                    userId = w.userId,
                    wizardName = w.wizardName.ifBlank { "Wizard" },
                    school = w.magicSchool,
                    level = w.level.toInt().coerceAtLeast(1),
                    currentZone = w.currentZone,
                    estateOwnerId = w.estateOwnerId,
                    targetX = w.posX.toFloat(),
                    targetZ = w.posZ.toFloat(),
                    targetYaw = w.posYaw.toFloat(),
                    targetWalkSpeed = w.walkSpeed.toFloat().coerceIn(0f, 1.5f),
                    appearance = w.appearance,
                    equippedHatId = w.visualHatId,
                    equippedRobeId = w.visualRobeId,
                    equippedWandId = w.visualWandId,
                    equippedPetId = w.equippedPetId.ifBlank { "pet_imp" }
                )
            }
            .toList()
        worldState.updateRemotePlayers(mapped)
    }

    fun teleportToFriend(friend: PublicWizard) {
        if ((wizardState.value as? UiState.Success)?.data == null) return
        if (_activeDuel.value != null) {
            _bannerMessage.value = "Finish or flee your current duel before teleporting to a friend!"
            return
        }
        val targetZone = SpiralZone.entries.firstOrNull { it.displayName == friend.currentZone }
            ?: SpiralZone.WIZARD_COMMONS
        val targetEstateOwner = if (targetZone.isPrivateEstate) {
            friend.estateOwnerId.ifBlank { friend.userId }
        } else {
            ""
        }
        worldState.visitingEstateOwnerId = targetEstateOwner
        val content = WorldData.getZoneContent(targetZone)
        val existingPlayers = latestPublicWizards
            .filter { it.userId != currentUserId && it.currentZone == targetZone.displayName }
            .filter { !targetZone.isPrivateEstate || it.estateOwnerId.ifBlank { it.userId } == targetEstateOwner }
            .map { it.posX.toFloat() to it.posZ.toFloat() }
        val (safeX, safeZ) = WorldCollision.findNonStackingSpotNear(
            zone = targetZone,
            content = content,
            placedFurnitureIds = if (targetZone.isPrivateEstate) worldState.placedFurnitureIds else emptyList(),
            targetX = friend.posX.toFloat(),
            targetZ = friend.posZ.toFloat(),
            existingPlayers = existingPlayers
        )
        worldState.teleportToZone(targetZone, safeX, safeZ)
        worldState.triggerWorldAction(WorldActionAnim.CHANNEL_PORTAL, 0.9f)
        syncRemoteWorldPlayers(latestPublicWizards)
        syncWorldPresence(force = true)
        _bannerMessage.value = "Teleported to ${friend.wizardName} in ${targetZone.displayName}!"
    }

    // === COMBAT (1-4 PLAYER CO-OP + POST-ANIMATION VICTORY/DEFEAT) ===

    fun startDuel(
        enemyTemplate: EnemyTemplate,
        gauntletId: String = "",
        gauntletStage: Int = 0,
        gauntletTotalStages: Int = 0
    ) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (save.deckSpellIds.isEmpty()) {
            _bannerMessage.value = "Add at least 1 spell to your Deck in the Spellbook before dueling!"
            return
        }
        val hat = SpellCatalog.getGear(save.equippedHatId)
        val robe = SpellCatalog.getGear(save.equippedRobeId)
        val wand = SpellCatalog.getGear(save.equippedWandId)
        val pet = SpellCatalog.getGear(save.equippedPetId)
        val pin = SpellCatalog.getGear(save.equippedPinId)

        val isDummy = enemyTemplate.id == "training_dummy"
        val battleId = if (isDummy) null else "battle_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val duel = CombatEngine.startDuel(
            wizard = save,
            enemyTemplate = enemyTemplate,
            hat = hat,
            robe = robe,
            wand = wand,
            pet = pet,
            pin = pin,
            powerPipChance = save.powerPipChance.toInt(),
            battleId = battleId,
            gauntletId = gauntletId,
            gauntletStage = gauntletStage,
            gauntletTotalStages = gauntletTotalStages
        )

        resetDuelRuntimeTracking()
        worldState.duelIsPvp = false
        worldState.duelIsTrainingDummy = isDummy
        worldState.duelEnemyId = enemyTemplate.id
        worldState.duelEnemySchool = enemyTemplate.school
        worldState.duelEnemyIsBoss = enemyTemplate.isBoss
        syncWorldDuelRenderers(duel.teammates, duel.enemies, enemyTemplate)
        worldState.clearDuelAnim()
        worldState.duelMode = true
        _activeDuel.value = duel.copy(turnSecondsRemaining = if (isDummy) null else 30)
        if (!isDummy) {
            syncActiveTurnTimer()
        }

        if (battleId != null) {
            coopCreateJob = viewModelScope.launch {
                val res = coopRepository.createBattle(
                    battleId = battleId,
                    host = save,
                    zone = worldState.zone,
                    hostCombatant = duel.player,
                    enemy = enemyTemplate,
                    mode = "coop_pve",
                    gauntletId = gauntletId,
                    gauntletStage = gauntletStage
                )
                if (res.isSuccess) {
                    coopSyncEnabled = true
                    attachCoopBattleObserver(battleId, enemyTemplate)
                } else {
                    coopSyncEnabled = false
                }
            }
        }
    }

    fun startTrainingDummyDuel() {
        val dummy = WorldData.enemyTemplates["training_dummy"] ?: return
        startDuel(dummy)
    }

    fun startGauntletRun(gauntletId: String) {
        val gauntlet = SpellCatalog.getGauntlet(gauntletId) ?: return
        val firstRoom = gauntlet.rooms.firstOrNull() ?: return
        val enemy = WorldData.enemyTemplates[firstRoom.enemyId] ?: return
        _bannerMessage.value = "Entered ${gauntlet.title} — Stage 1/${gauntlet.rooms.size}: ${firstRoom.roomTitle}!"
        startDuel(
            enemyTemplate = enemy,
            gauntletId = gauntlet.id,
            gauntletStage = 1,
            gauntletTotalStages = gauntlet.rooms.size
        )
    }

    fun advanceGauntletNextRoom() {
        val current = _activeDuel.value ?: return
        val gauntlet = SpellCatalog.getGauntlet(current.gauntletId) ?: return
        val nextStage = current.gauntletStage + 1
        val nextRoom = gauntlet.rooms.getOrNull(nextStage - 1)
        if (nextRoom == null) {
            exitDuel(fled = false)
            return
        }
        val enemy = WorldData.enemyTemplates[nextRoom.enemyId] ?: return
        exitDuel(fled = false)
        _bannerMessage.value = "${gauntlet.title} — Stage $nextStage/${gauntlet.rooms.size}: ${nextRoom.roomTitle}!"
        startDuel(
            enemyTemplate = enemy,
            gauntletId = gauntlet.id,
            gauntletStage = nextStage,
            gauntletTotalStages = gauntlet.rooms.size
        )
    }

    fun startCastlePvpBattle() {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (save.deckSpellIds.isEmpty()) {
            _bannerMessage.value = "Add at least 1 spell to your Deck in the Spellbook before entering Castle PvP!"
            return
        }
        val hat = SpellCatalog.getGear(save.equippedHatId)
        val robe = SpellCatalog.getGear(save.equippedRobeId)
        val wand = SpellCatalog.getGear(save.equippedWandId)
        val pet = SpellCatalog.getGear(save.equippedPetId)
        val pin = SpellCatalog.getGear(save.equippedPinId)

        val pvpPlaceholder = EnemyTemplate(
            id = "pvp_arena",
            name = "Castle 4v4 PvP",
            school = MagicSchool.BALANCE,
            rank = 1,
            maxHp = 100,
            isBoss = false,
            spellIds = emptyList(),
            xpReward = 140,
            goldReward = 120,
            tcDropId = null
        )
        val battleId = "pvp_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val duel = CombatEngine.startDuel(
            wizard = save,
            enemyTemplate = pvpPlaceholder,
            hat = hat,
            robe = robe,
            wand = wand,
            pet = pet,
            pin = pin,
            powerPipChance = save.powerPipChance.toInt(),
            battleId = battleId
        ).copy(
            isPvp = true,
            myTeamIndex = 0,
            enemies = emptyList(),
            opposingWizards = emptyList(),
            combatLog = listOf("Opened 4v4 Castle PvP Circle! Wizards alternate teams as they join.")
        )

        resetDuelRuntimeTracking()
        worldState.duelIsPvp = true
        worldState.duelIsTrainingDummy = false
        worldState.duelEnemyId = pvpPlaceholder.id
        worldState.duelEnemySchool = MagicSchool.BALANCE
        worldState.duelEnemyIsBoss = false
        syncWorldDuelRenderers(duel.teammates, emptyList(), pvpPlaceholder, opposingWizards = emptyList())
        worldState.clearDuelAnim()
        worldState.duelMode = true
        _activeDuel.value = duel
        syncActiveTurnTimer()

        coopCreateJob = viewModelScope.launch {
            val res = coopRepository.createBattle(
                battleId = battleId,
                host = save,
                zone = worldState.zone,
                hostCombatant = duel.player,
                enemy = pvpPlaceholder,
                mode = "pvp"
            )
            if (res.isSuccess) {
                coopSyncEnabled = true
                attachCoopBattleObserver(battleId, pvpPlaceholder)
            } else {
                coopSyncEnabled = false
                _bannerMessage.value = "Could not host online Castle PvP match."
            }
        }
    }

    fun joinCoopBattle(battle: CoopDuelBattle) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (_activeDuel.value != null) {
            _bannerMessage.value = "Finish or flee your current duel before joining another!"
            return
        }
        if (save.deckSpellIds.isEmpty()) {
            _bannerMessage.value = "Add at least 1 spell to your Deck in the Spellbook before joining a battle!"
            return
        }
        if (battle.participantIds.contains(currentUserId)) {
            _bannerMessage.value = "You are already in this battle!"
            return
        }
        val cap = battle.maxPlayers.coerceIn(4, 8)
        if (battle.participantIds.size >= cap || !battle.joinable) {
            _bannerMessage.value = if (battle.isPvp) {
                "4v4 PvP circle is already full ($cap/$cap wizards)."
            } else {
                "This battle is already full ($cap/$cap wizards)."
            }
            return
        }

        val enemyTemplate = WorldData.enemyTemplates[battle.enemyId] ?: EnemyTemplate(
            id = battle.enemyId,
            name = battle.enemyName,
            school = battle.enemyMagicSchool,
            maxHp = battle.enemyMaxHp.toInt().coerceAtLeast(100),
            rank = 1,
            isBoss = battle.enemyIsBoss,
            xpReward = 80,
            goldReward = 50,
            tcDropId = null,
            spellIds = if (battle.isPvp) emptyList() else listOf("dark_sprite", "ghoul")
        )

        val hat = SpellCatalog.getGear(save.equippedHatId)
        val robe = SpellCatalog.getGear(save.equippedRobeId)
        val wand = SpellCatalog.getGear(save.equippedWandId)
        val pet = SpellCatalog.getGear(save.equippedPetId)
        val pin = SpellCatalog.getGear(save.equippedPinId)
        val myCombatant = CombatEngine.buildCombatantState(
            save, hat, robe, wand, pet, pin, save.powerPipChance.toInt()
        )

        viewModelScope.launch {
            _isBusy.value = true
            val joinRes = coopRepository.joinBattle(battle.id, save, myCombatant)
            _isBusy.value = false

            joinRes.onSuccess { joined ->
                resetDuelRuntimeTracking()
                lastHandledRoundSeq = joined.lastRoundSeq
                coopSyncEnabled = true

                val baseDeck = save.deckSpellIds.map { SpellCatalog.getSpell(it) }
                val gearSpells = SpellCatalog.grantedSpellsForGear(hat.id, robe.id, wand.id, pet.id, pin.id)
                val deck = (baseDeck + gearSpells).shuffled()
                val initialHand = deck.take(7)
                val remainingDraw = deck.drop(7)
                val tcDeck = save.treasureCards.map { SpellCatalog.getSpell(it) }.shuffled()

                val myTeam = joined.players[currentUserId]?.teamIndex ?: 0
                val allSlotsUi = joined.orderedPlayers.map { slot ->
                    TeammateUiState(
                        userId = slot.userId,
                        combatant = slot.toCombatantState(),
                        appearance = slot.appearance,
                        slotIndex = slot.slotIndex,
                        hasSubmittedAction = joined.pendingActions[slot.userId]?.round == joined.round,
                        equippedHatId = slot.equippedHatId,
                        equippedRobeId = slot.equippedRobeId,
                        equippedWandId = slot.equippedWandId,
                        equippedPetId = slot.equippedPetId,
                        teamIndex = slot.teamIndex,
                        equippedBadgeId = slot.equippedBadgeId,
                        cosmeticHatId = slot.cosmeticHatId,
                        cosmeticRobeId = slot.cosmeticRobeId,
                        cosmeticWandId = slot.cosmeticWandId,
                        equippedPetName = slot.equippedPetName.ifBlank { SpellCatalog.getGear(slot.equippedPetId).name }
                    )
                }
                val teammatesUi = if (joined.isPvp) allSlotsUi.filter { it.teamIndex == myTeam } else allSlotsUi
                val oppUi = if (joined.isPvp) allSlotsUi.filter { it.teamIndex != myTeam } else emptyList()
                val initialEnemies = if (joined.isPvp) {
                    oppUi.map { it.combatant.copy(isPlayer = false) }
                } else {
                    joined.toEnemyCombatants()
                }
                val hatchedTrait = save.hatchedTraitFor(pet.id)
                val gauntlet = SpellCatalog.getGauntlet(joined.gauntletId)

                worldState.duelIsPvp = joined.isPvp
                worldState.duelIsTrainingDummy = false
                worldState.duelEnemyId = enemyTemplate.id
                worldState.duelEnemySchool = enemyTemplate.school
                worldState.duelEnemyIsBoss = enemyTemplate.isBoss
                syncWorldDuelRenderers(teammatesUi, initialEnemies, enemyTemplate, oppUi)
                worldState.clearDuelAnim()
                worldState.duelMode = true

                val mySlot = joined.players[currentUserId]?.toCombatantState() ?: myCombatant
                latestCoopBattle = joined
                _activeDuel.value = DuelState(
                    battleId = joined.id,
                    hostId = joined.hostId,
                    round = joined.round.toInt(),
                    phase = computeCoopPhase(joined, DuelPhase.PLANNING),
                    player = mySlot,
                    teammates = teammatesUi,
                    opposingWizards = oppUi,
                    enemies = initialEnemies,
                    enemyTemplate = enemyTemplate,
                    drawPile = remainingDraw,
                    hand = initialHand,
                    treasureDeck = tcDeck,
                    hatId = hat.id,
                    robeId = robe.id,
                    wandId = wand.id,
                    petId = pet.id,
                    pinId = pin.id,
                    hatchedTrait = hatchedTrait,
                    willCastSlots = CombatEngine.buildWillCastSlots(hat.id, robe.id, wand.id, pet.id, pin.id, hatchedTrait),
                    combatLog = joined.combatLog.ifEmpty { listOf("Joined ${joined.hostName}'s duel vs ${enemyTemplate.name}!") },
                    waitingSummary = buildWaitingSummary(joined),
                    turnSecondsRemaining = 30,
                    isPvp = joined.isPvp,
                    myTeamIndex = myTeam,
                    gauntletId = joined.gauntletId,
                    gauntletStage = joined.gauntletStage,
                    gauntletTotalStages = gauntlet?.rooms?.size ?: 0
                )
                syncActiveTurnTimer()
                attachCoopBattleObserver(joined.id, enemyTemplate)
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Unable to join battle."
            }
        }
    }

    private fun resetDuelRuntimeTracking() {
        coopCreateJob?.cancel()
        coopObserverJob?.cancel()
        coopAnimationJob?.cancel()
        coopTurnTimerJob?.cancel()
        coopTurnTimerJob = null
        turnTimeoutJob?.cancel()
        turnTimeoutJob = null
        activeTimerBattleId = null
        activeTimerRound = -1L
        activeTimerParticipantCount = 0
        activeTimerStartedAtMs = 0L
        timedOutForcedRound = -1L
        coopResolvingRound = -1L
        coopSyncEnabled = false
        lastHandledRoundSeq = 0L
        lastResolvedHostRound = 0L
        pendingLocalCastIndex = null
        pendingLocalWillCastId = null
        pendingLocalWillCastPrevCooldown = null
        latestCoopBattle = null
    }

    private fun attachCoopBattleObserver(battleId: String, enemyTemplate: EnemyTemplate) {
        coopObserverJob?.cancel()
        coopObserverJob = viewModelScope.launch {
            coopRepository.observeBattle(battleId)
                .catch { /* Keep local play resilient if listener closes */ }
                .collect { battle ->
                    if (battle == null) return@collect
                    val currentDuel = _activeDuel.value ?: return@collect
                    if (currentDuel.battleId != battleId) return@collect
                    latestCoopBattle = battle

                    if (battle.status == "cancelled") {
                        stopActiveTurnTimer()
                        _bannerMessage.value = "Duel Circle closed."
                        return@collect
                    }

                    // If a new round resolved remotely/by host, animate every event sequentially first
                    if (battle.lastRoundSeq > lastHandledRoundSeq && battle.lastRoundEvents.isNotEmpty()) {
                        lastHandledRoundSeq = battle.lastRoundSeq
                        timedOutForcedRound = -1L
                        playCoopRoundEventsAndSyncState(battle)
                        return@collect
                    } else if (battle.lastRoundSeq > lastHandledRoundSeq) {
                        lastHandledRoundSeq = battle.lastRoundSeq
                        timedOutForcedRound = -1L
                        pendingLocalCastIndex = null
                        pendingLocalWillCastId = null
                        pendingLocalWillCastPrevCooldown = null
                    }

                    // Don't interrupt ongoing cast animations while teammates join or lock moves
                    if (coopAnimationJob?.isActive == true) {
                        val existingAliveByUid = (worldState.duelTeammates + worldState.duelOpposingWizards)
                            .associate { it.userId to it.isAlive }
                        val existingEnemyAliveBySlot = worldState.duelEnemies.associate { it.slotIndex to it.isAlive }
                        val myTeam = battle.players[currentUserId]?.teamIndex ?: 0
                        val mappedAvatars = battle.orderedPlayers.map { slot ->
                            DuelAvatarRenderInfo(
                                userId = slot.userId,
                                wizardName = slot.wizardName.ifBlank { "Wizard" },
                                school = slot.magicSchool,
                                appearance = slot.appearance,
                                slotIndex = slot.slotIndex,
                                isAlive = existingAliveByUid[slot.userId] ?: (slot.hp > 0),
                                equippedHatId = slot.visualHatId,
                                equippedRobeId = slot.visualRobeId,
                                equippedWandId = slot.visualWandId,
                                equippedPetId = slot.equippedPetId,
                                teamIndex = slot.teamIndex
                            )
                        }
                        if (battle.isPvp) {
                            worldState.duelTeammates = mappedAvatars.filter { it.teamIndex == myTeam }
                                .mapIndexed { idx, a -> a.copy(slotIndex = idx) }
                            worldState.duelOpposingWizards = mappedAvatars.filter { it.teamIndex != myTeam }
                                .mapIndexed { idx, a -> a.copy(slotIndex = idx) }
                            worldState.duelEnemies = emptyList()
                        } else {
                            worldState.duelTeammates = mappedAvatars
                            worldState.duelOpposingWizards = emptyList()
                            worldState.duelEnemies = battle.orderedEnemies.map { en ->
                                val tpl = WorldData.enemyTemplates[en.enemyId] ?: enemyTemplate
                                DuelEnemyRenderInfo(
                                    enemyId = en.enemyId,
                                    name = en.name,
                                    school = en.magicSchool,
                                    isBoss = en.isBoss,
                                    rank = tpl.rank,
                                    slotIndex = en.slotIndex,
                                    isAlive = existingEnemyAliveBySlot[en.slotIndex] ?: (en.hp > 0L)
                                )
                            }
                        }
                        return@collect
                    }

                    syncActivePlanningStateFromBattle(battle)
                    syncActiveTurnTimer()

                    // Host auto-resolves as soon as every living active wizard has locked their move
                    if (battle.status == "active" &&
                        battle.hostId == currentUserId &&
                        battle.round > lastResolvedHostRound &&
                        battle.round != coopResolvingRound
                    ) {
                        val living = battle.orderedPlayers.filter { it.hp > 0L }
                        val allLocked = if (battle.isPvp) {
                            battle.teamCount(0) > 0 && battle.teamCount(1) > 0 && living.all {
                                battle.pendingActions[it.userId]?.round == battle.round
                            }
                        } else {
                            living.isNotEmpty() && living.all {
                                battle.pendingActions[it.userId]?.round == battle.round
                            }
                        }
                        if (allLocked) {
                            val targetRound = battle.round
                            coopResolvingRound = targetRound
                            val updates = CombatEngine.resolveCoopRound(battle, enemyTemplate)
                            val publishRes = coopRepository.publishResolvedRound(battle.id, targetRound, updates)
                            coopResolvingRound = -1L
                            if (publishRes.isSuccess) {
                                lastResolvedHostRound = targetRound
                            }
                        }
                    }
                }
        }
    }

    private fun syncWorldDuelRenderers(
        teammates: List<TeammateUiState>,
        enemies: List<CombatantState>,
        fallbackTemplate: EnemyTemplate,
        opposingWizards: List<TeammateUiState> = emptyList()
    ) {
        worldState.duelTeammates = teammates.mapIndexed { idx, it ->
            DuelAvatarRenderInfo(
                userId = it.userId,
                wizardName = it.combatant.name.ifBlank { "Wizard" },
                school = it.combatant.school,
                appearance = it.appearance,
                slotIndex = if (opposingWizards.isNotEmpty()) idx else it.slotIndex,
                isAlive = it.combatant.isAlive,
                equippedHatId = it.visualHatId,
                equippedRobeId = it.visualRobeId,
                equippedWandId = it.visualWandId,
                equippedPetId = it.equippedPetId,
                teamIndex = it.teamIndex
            )
        }
        worldState.duelOpposingWizards = opposingWizards.mapIndexed { idx, it ->
            DuelAvatarRenderInfo(
                userId = it.userId,
                wizardName = it.combatant.name.ifBlank { "Wizard" },
                school = it.combatant.school,
                appearance = it.appearance,
                slotIndex = idx,
                isAlive = it.combatant.isAlive,
                equippedHatId = it.visualHatId,
                equippedRobeId = it.visualRobeId,
                equippedWandId = it.visualWandId,
                equippedPetId = it.equippedPetId,
                teamIndex = it.teamIndex
            )
        }
        worldState.duelEnemies = if (worldState.duelIsPvp) {
            emptyList()
        } else {
            enemies.mapIndexed { idx, en ->
                val tpl = WorldData.enemyTemplates[en.templateId] ?: fallbackTemplate
                DuelEnemyRenderInfo(
                    enemyId = en.templateId.ifBlank { fallbackTemplate.id },
                    name = en.name,
                    school = en.school,
                    isBoss = en.isBoss,
                    rank = tpl.rank,
                    slotIndex = idx,
                    isAlive = en.isAlive
                )
            }
        }
    }

    private fun computeCoopPhase(battle: CoopDuelBattle, fallbackPhase: DuelPhase): DuelPhase {
        if (battle.status != "active") return fallbackPhase
        val activeSlots = battle.orderedPlayers
        val hasTeammates = activeSlots.count { it.userId != currentUserId } >= 1
        val mySlotAlive = (battle.players[currentUserId]?.hp ?: 1L) > 0L
        val myActionSubmitted = battle.pendingActions[currentUserId]?.round == battle.round
        val otherPendingLiving = activeSlots.any { slot ->
            slot.userId != currentUserId &&
                slot.hp > 0L &&
                battle.pendingActions[slot.userId]?.round != battle.round
        }
        return when {
            hasTeammates && otherPendingLiving && (myActionSubmitted || !mySlotAlive) -> DuelPhase.WAITING_TEAMMATES
            myActionSubmitted || (!mySlotAlive && hasTeammates) -> DuelPhase.ANIMATING
            else -> DuelPhase.PLANNING
        }
    }

    private fun stopActiveTurnTimer() {
        coopTurnTimerJob?.cancel()
        coopTurnTimerJob = null
        activeTimerBattleId = null
        activeTimerRound = -1L
        activeTimerParticipantCount = 0
        activeTimerStartedAtMs = 0L
        val cur = _activeDuel.value
        if (cur != null && cur.turnSecondsRemaining != null) {
            _activeDuel.value = cur.copy(turnSecondsRemaining = null)
        }
    }

    private fun computeSyncedTurnSeconds(
        battle: CoopDuelBattle?,
        resetToFullIfSkewed: Boolean
    ): Int {
        val startedMs = battle?.roundStartedAt?.toDate()?.time ?: return 30
        val elapsedSec = ((System.currentTimeMillis() - startedMs) / 1000L).toInt()
        if (elapsedSec !in 0..29) {
            return if (resetToFullIfSkewed || elapsedSec < 0) 30 else 1
        }
        return (30 - elapsedSec).coerceIn(1, 30)
    }

    private fun syncActiveTurnTimer() {
        val curDuel = _activeDuel.value
        val curRound = curDuel?.round?.toLong() ?: -1L
        if (curDuel == null ||
            curDuel.isTrainingDummy ||
            curDuel.phase == DuelPhase.ANIMATING ||
            curRound == timedOutForcedRound ||
            (curDuel.phase != DuelPhase.PLANNING && curDuel.phase != DuelPhase.WAITING_TEAMMATES)
        ) {
            stopActiveTurnTimer()
            return
        }

        val timerKey = curDuel.battleId ?: "local"
        val liveBattle = latestCoopBattle?.takeIf {
            it.id == curDuel.battleId && it.status == "active" && it.round == curRound
        }
        val participantCount = liveBattle?.participantIds?.size
            ?: (curDuel.teammates.size + curDuel.opposingWizards.size).coerceAtLeast(1)
        val startedAtMs = liveBattle?.roundStartedAt?.toDate()?.time ?: 0L

        if (activeTimerBattleId == timerKey &&
            activeTimerRound == curRound &&
            activeTimerParticipantCount == participantCount &&
            activeTimerStartedAtMs == startedAtMs &&
            coopTurnTimerJob?.isActive == true
        ) {
            return
        }

        val joinedOrReset = (activeTimerBattleId == timerKey && activeTimerRound == curRound) &&
            (participantCount != activeTimerParticipantCount || startedAtMs != activeTimerStartedAtMs)

        coopTurnTimerJob?.cancel()
        activeTimerBattleId = timerKey
        activeTimerRound = curRound
        activeTimerParticipantCount = participantCount
        activeTimerStartedAtMs = startedAtMs

        val initialRemaining = if (liveBattle != null) {
            computeSyncedTurnSeconds(liveBattle, resetToFullIfSkewed = joinedOrReset)
        } else {
            curDuel.turnSecondsRemaining?.coerceIn(1, 30) ?: 30
        }

        coopTurnTimerJob = viewModelScope.launch {
            var remaining = initialRemaining
            while (remaining > 0) {
                val d = _activeDuel.value ?: return@launch
                val keyNow = d.battleId ?: "local"
                val latestB = latestCoopBattle?.takeIf { it.id == d.battleId && it.status == "active" && it.round == curRound }
                val latestParticipants = latestB?.participantIds?.size
                    ?: (d.teammates.size + d.opposingWizards.size).coerceAtLeast(1)
                val latestStartedMs = latestB?.roundStartedAt?.toDate()?.time ?: 0L
                if (keyNow != timerKey ||
                    d.round.toLong() != curRound ||
                    latestParticipants != participantCount ||
                    latestStartedMs != startedAtMs ||
                    timedOutForcedRound == curRound ||
                    (d.phase != DuelPhase.PLANNING && d.phase != DuelPhase.WAITING_TEAMMATES)
                ) {
                    if (d.phase != DuelPhase.PLANNING && d.phase != DuelPhase.WAITING_TEAMMATES && d.turnSecondsRemaining != null) {
                        _activeDuel.value = d.copy(turnSecondsRemaining = null)
                    }
                    return@launch
                }
                if (d.turnSecondsRemaining != remaining) {
                    _activeDuel.value = d.copy(turnSecondsRemaining = remaining)
                }
                delay(1000L)
                remaining--
            }

            // Clear timer handle first so stopActiveTurnTimer() never cancels the timeout resolution job.
            coopTurnTimerJob = null
            activeTimerBattleId = null
            activeTimerRound = -1L
            activeTimerParticipantCount = 0
            activeTimerStartedAtMs = 0L

            val d = _activeDuel.value ?: return@launch
            val keyNow = d.battleId ?: "local"
            val latestB = latestCoopBattle?.takeIf { it.id == d.battleId && it.status == "active" && it.round == curRound }
            val latestParticipants = latestB?.participantIds?.size
                ?: (d.teammates.size + d.opposingWizards.size).coerceAtLeast(1)
            val latestStartedMs = latestB?.roundStartedAt?.toDate()?.time ?: 0L
            if (keyNow != timerKey || d.round.toLong() != curRound) return@launch
            if (latestParticipants != participantCount || latestStartedMs != startedAtMs) {
                syncActiveTurnTimer()
                return@launch
            }
            if (d.phase != DuelPhase.PLANNING && d.phase != DuelPhase.WAITING_TEAMMATES) return@launch

            turnTimeoutJob?.cancel()
            turnTimeoutJob = viewModelScope.launch {
                handleActiveTurnTimeout(d.battleId, curRound, participantCount, startedAtMs)
            }
        }
    }

    private suspend fun handleActiveTurnTimeout(
        battleId: String?,
        targetRound: Long,
        expectedParticipantCount: Int,
        expectedStartedAtMs: Long
    ) {
        val currentDuel = _activeDuel.value ?: return
        if (currentDuel.round.toLong() != targetRound) return
        if (currentDuel.phase != DuelPhase.PLANNING && currentDuel.phase != DuelPhase.WAITING_TEAMMATES) return

        val remoteBattle = latestCoopBattle?.takeIf {
            coopSyncEnabled &&
                battleId != null &&
                it.id == battleId &&
                it.status == "active" &&
                it.round == targetRound
        }
        if (remoteBattle != null) {
            val nowStartedMs = remoteBattle.roundStartedAt?.toDate()?.time ?: 0L
            if (remoteBattle.participantIds.size != expectedParticipantCount || nowStartedMs != expectedStartedAtMs) {
                syncActiveTurnTimer()
                return
            }
        }

        timedOutForcedRound = targetRound
        pendingLocalCastIndex = null
        pendingLocalWillCastId = null
        pendingLocalWillCastPrevCooldown = null

        if (remoteBattle == null) {
            executeLocalSoloTurn(
                initial = currentDuel,
                handIndex = null,
                targetEnemyIndex = 0,
                passLogOverride = "${currentDuel.player.name} timed out (30s) — forced Pass!"
            )
            return
        }

        val mySlot = remoteBattle.players[currentUserId]
        val myAlreadySubmitted = remoteBattle.pendingActions[currentUserId]?.round == targetRound
        _activeDuel.value = currentDuel.copy(
            phase = DuelPhase.ANIMATING,
            selectedHandIndex = null,
            discardMode = false,
            waitingSummary = if (mySlot != null && mySlot.hp > 0L && !myAlreadySubmitted) {
                "30s turn limit reached — forced Pass!"
            } else {
                "30s turn limit reached — resolving round..."
            },
            turnSecondsRemaining = null
        )

        if (mySlot != null && mySlot.hp > 0L && !myAlreadySubmitted) {
            coopRepository.submitAction(
                battleId = remoteBattle.id,
                round = targetRound,
                type = "pass",
                spellId = "",
                targetEnemyIndex = 0
            )
        }

        val template = currentDuel.enemyTemplate
        var published = false
        repeat(3) { attempt ->
            val latest = latestCoopBattle?.takeIf { it.id == remoteBattle.id } ?: remoteBattle
            if (latest.status != "active" || latest.round != targetRound) {
                return
            }
            val latestStarted = latest.roundStartedAt?.toDate()?.time ?: 0L
            if (latest.participantIds.size != expectedParticipantCount || latestStarted != expectedStartedAtMs) {
                timedOutForcedRound = -1L
                syncActivePlanningStateFromBattle(latest)
                syncActiveTurnTimer()
                return
            }
            // Ensure our own forced pass is reflected in pendingActions immediately during resolution
            val mergedActions = latest.pendingActions.toMutableMap()
            if (mySlot != null && mySlot.hp > 0L && mergedActions[currentUserId]?.round != targetRound) {
                mergedActions[currentUserId] = CoopRoundAction(
                    round = targetRound,
                    type = "pass",
                    spellId = "",
                    targetEnemyIndex = 0
                )
            }
            val effectiveBattle = latest.copy(pendingActions = mergedActions)
            val updates = CombatEngine.resolveCoopRound(effectiveBattle, template, timedOutForcedPass = true)
            val publishRes = coopRepository.publishResolvedRound(
                battleId = remoteBattle.id,
                expectedRound = targetRound,
                updates = updates
            )
            if (publishRes.isSuccess) {
                published = true
                if (effectiveBattle.hostId == currentUserId) {
                    lastResolvedHostRound = targetRound
                }
                return
            }
            val err = publishRes.exceptionOrNull()
            val fsCode = generateSequence(err) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
                ?.code
            if (fsCode != FirebaseFirestoreException.Code.PERMISSION_DENIED &&
                fsCode != FirebaseFirestoreException.Code.ABORTED
            ) {
                return@repeat
            }
            if (attempt < 2) delay(1500L)
        }

        // If 1-player Firestore publish failed offline, still resolve locally so timer never locks up
        if (!published && remoteBattle.orderedPlayers.count { it.userId != currentUserId } == 0) {
            coopSyncEnabled = false
            executeLocalSoloTurn(
                initial = currentDuel,
                handIndex = null,
                targetEnemyIndex = 0,
                passLogOverride = "${currentDuel.player.name} timed out (30s) — forced Pass!"
            )
        }
    }

    private fun buildWaitingSummary(battle: CoopDuelBattle): String? {
        val activeSlots = battle.orderedPlayers
        if (activeSlots.count { it.userId != currentUserId } < 1 || battle.status != "active") return null
        val living = activeSlots.filter { it.hp > 0L }
        val readyCount = living.count { battle.pendingActions[it.userId]?.round == battle.round }
        return if (readyCount >= living.size) {
            "All wizards ready! Casting spells..."
        } else {
            "$readyCount/${living.size} wizards ready"
        }
    }

    private fun syncActivePlanningStateFromBattle(battle: CoopDuelBattle) {
        val current = _activeDuel.value ?: return
        if (current.phase == DuelPhase.VICTORY || current.phase == DuelPhase.DEFEAT) return

        val myTeam = battle.players[currentUserId]?.teamIndex ?: 0
        val allSlotsUi = battle.orderedPlayers.map { slot ->
            TeammateUiState(
                userId = slot.userId,
                combatant = slot.toCombatantState(),
                appearance = slot.appearance,
                slotIndex = slot.slotIndex,
                hasSubmittedAction = battle.pendingActions[slot.userId]?.round == battle.round,
                equippedHatId = slot.equippedHatId,
                equippedRobeId = slot.equippedRobeId,
                equippedWandId = slot.equippedWandId,
                equippedPetId = slot.equippedPetId,
                teamIndex = slot.teamIndex,
                equippedBadgeId = slot.equippedBadgeId,
                cosmeticHatId = slot.cosmeticHatId,
                cosmeticRobeId = slot.cosmeticRobeId,
                cosmeticWandId = slot.cosmeticWandId,
                equippedPetName = slot.equippedPetName.ifBlank { SpellCatalog.getGear(slot.equippedPetId).name }
            )
        }
        val teammatesUi = if (battle.isPvp) allSlotsUi.filter { it.teamIndex == myTeam } else allSlotsUi
        val oppUi = if (battle.isPvp) allSlotsUi.filter { it.teamIndex != myTeam } else emptyList()
        val nextEnemies = if (battle.isPvp) {
            oppUi.map { it.combatant.copy(isPlayer = false) }
        } else {
            battle.toEnemyCombatants()
        }
        syncWorldDuelRenderers(teammatesUi, nextEnemies, current.enemyTemplate, oppUi)

        val mySlot = battle.players[currentUserId]?.toCombatantState() ?: current.player
        val timeoutLockedThisRound = battle.round == timedOutForcedRound && current.phase == DuelPhase.ANIMATING
        val nextPhase = if (timeoutLockedThisRound) DuelPhase.ANIMATING else computeCoopPhase(battle, current.phase)
        val roundChanged = battle.round.toInt() != current.round
        val prevParticipants = (current.teammates.size + current.opposingWizards.size).coerceAtLeast(1)
        val participantsChanged = battle.participantIds.size != prevParticipants
        val startedAtMs = battle.roundStartedAt?.toDate()?.time ?: 0L
        val timerReset = roundChanged || participantsChanged || (startedAtMs != activeTimerStartedAtMs && startedAtMs > 0L)

        _activeDuel.value = current.copy(
            hostId = battle.hostId,
            round = battle.round.toInt(),
            phase = nextPhase,
            player = mySlot,
            teammates = teammatesUi,
            opposingWizards = oppUi,
            enemies = nextEnemies,
            myTeamIndex = myTeam,
            winningTeam = battle.winningTeam,
            combatLog = battle.combatLog.ifEmpty { current.combatLog },
            waitingSummary = if (battle.isPvp && battle.teamCount(1 - myTeam) == 0) {
                "Team Alpha ${battle.teamCount(0)}/4 • Waiting for Team Omega Challenger (auto-alternating)..."
            } else if (timeoutLockedThisRound) {
                current.waitingSummary
            } else {
                buildWaitingSummary(battle)
            },
            turnSecondsRemaining = when {
                nextPhase != DuelPhase.PLANNING && nextPhase != DuelPhase.WAITING_TEAMMATES -> null
                timerReset -> computeSyncedTurnSeconds(battle, resetToFullIfSkewed = true)
                else -> current.turnSecondsRemaining ?: computeSyncedTurnSeconds(battle, resetToFullIfSkewed = false)
            }
        )
    }

    private fun playCoopRoundEventsAndSyncState(battle: CoopDuelBattle) {
        stopActiveTurnTimer()
        coopAnimationJob?.cancel()
        coopAnimationJob = viewModelScope.launch {
            val baseDuel = _activeDuel.value ?: return@launch

            // Consume the card we locked this round into discardPile
            val castIdx = pendingLocalCastIndex
            pendingLocalCastIndex = null
            pendingLocalWillCastId = null
            pendingLocalWillCastPrevCooldown = null
            var nextHand = baseDuel.hand
            var nextDiscard = baseDuel.discardPile
            if (castIdx != null && castIdx in nextHand.indices) {
                val spent = nextHand[castIdx]
                nextHand = nextHand.toMutableList().apply { removeAt(castIdx) }
                if (!spent.isTreasureCard) {
                    nextDiscard = nextDiscard + spent
                }
            }

            var current = baseDuel.copy(
                hostId = battle.hostId,
                phase = DuelPhase.ANIMATING,
                hand = nextHand,
                discardPile = nextDiscard,
                selectedHandIndex = null,
                discardMode = false,
                waitingSummary = null,
                turnSecondsRemaining = null
            )
            _activeDuel.value = current

            // Step through each cast/enemy animation sequentially; reveal HP changes when the spell hits,
            // while deducting pips immediately when a wizard successfully casts
            val myTeam = battle.players[currentUserId]?.teamIndex ?: current.myTeamIndex
            val allyUidSet = current.teammates.map { it.userId }.toSet()
            for (ev in battle.lastRoundEvents) {
                val fxFromPlayer = if (battle.isPvp) {
                    if (ev.casterUid.isNotBlank()) ev.casterUid in allyUidSet else (ev.fromPlayer == (myTeam == 0))
                } else ev.fromPlayer
                val fxCasterSlot = if (battle.isPvp) {
                    val idxInAlly = current.teammates.indexOfFirst { it.slotIndex == ev.casterSlot }
                    val idxInOpp = current.opposingWizards.indexOfFirst { it.slotIndex == ev.casterSlot }
                    if (fxFromPlayer) idxInAlly.coerceAtLeast(0) else idxInOpp.coerceAtLeast(0)
                } else ev.casterSlot
                val fxTargetSlot = if (battle.isPvp) {
                    val idxInOpp = current.opposingWizards.indexOfFirst { it.slotIndex == ev.targetSlot }
                    val idxInAlly = current.teammates.indexOfFirst { it.slotIndex == ev.targetSlot }
                    if (fxFromPlayer && !ev.isHeal) idxInOpp.coerceAtLeast(0)
                    else if (!fxFromPlayer && !ev.isHeal) idxInAlly.coerceAtLeast(0)
                    else idxInAlly.coerceAtLeast(idxInOpp.coerceAtLeast(0))
                } else ev.targetSlot

                val fx = CastFxEvent(
                    fromPlayer = fxFromPlayer,
                    fromPet = ev.fromPet,
                    casterUid = ev.casterUid,
                    casterSlot = fxCasterSlot,
                    targetSlot = fxTargetSlot,
                    school = ev.magicSchool,
                    spellId = ev.spellId,
                    spellName = ev.spellName,
                    spellKind = ev.kindEnum,
                    fizzled = ev.fizzled,
                    amount = ev.amount,
                    isHeal = ev.isHeal,
                    summaryText = ev.summaryText
                )

                val hasImmediatePipUpdate = !ev.fizzled &&
                    ev.casterRegularPipsAfter >= 0 &&
                    ev.casterPowerPipsAfter >= 0 &&
                    ev.casterUid.isNotBlank()
                val immediatePlayer = if (hasImmediatePipUpdate && ev.casterUid == currentUserId) {
                    current.player.copy(
                        regularPips = ev.casterRegularPipsAfter,
                        powerPips = ev.casterPowerPipsAfter
                    )
                } else {
                    current.player
                }
                val immediateTeammates = if (hasImmediatePipUpdate) {
                    current.teammates.map { tm ->
                        if (tm.userId == ev.casterUid) {
                            tm.copy(
                                combatant = tm.combatant.copy(
                                    regularPips = ev.casterRegularPipsAfter,
                                    powerPips = ev.casterPowerPipsAfter
                                )
                            )
                        } else tm
                    }
                } else {
                    current.teammates
                }
                val immediateOpp = if (hasImmediatePipUpdate) {
                    current.opposingWizards.map { opp ->
                        if (opp.userId == ev.casterUid) {
                            opp.copy(
                                combatant = opp.combatant.copy(
                                    regularPips = ev.casterRegularPipsAfter,
                                    powerPips = ev.casterPowerPipsAfter
                                )
                            )
                        } else opp
                    }
                } else {
                    current.opposingWizards
                }
                val immediateEnemies = if (battle.isPvp && hasImmediatePipUpdate) {
                    immediateOpp.map { it.combatant.copy(isPlayer = false) }
                } else {
                    current.enemies
                }

                // Emit pre-impact cast state first (deducting pips immediately on cast while keeping HPs intact until hit)
                current = current.copy(
                    phase = DuelPhase.ANIMATING,
                    player = immediatePlayer,
                    teammates = immediateTeammates,
                    opposingWizards = immediateOpp,
                    enemies = immediateEnemies,
                    lastFx = fx,
                    combatLog = (listOf(ev.summaryText) + current.combatLog).take(12)
                )
                _activeDuel.value = current

                val animStartMs = System.currentTimeMillis()
                ArcaneAudioManager.playSpellCastSound(
                    spellId = ev.spellId,
                    school = ev.magicSchool,
                    spellKind = ev.kindEnum,
                    pipCost = SpellCatalog.getSpell(ev.spellId).pipCost,
                    fizzled = ev.fizzled
                )
                worldState.triggerDuelCast(
                    fromPlayer = fxFromPlayer,
                    school = ev.magicSchool,
                    spellKind = ev.kindEnum,
                    fizzled = ev.fizzled,
                    amount = ev.amount,
                    isHeal = ev.isHeal,
                    casterSlot = fxCasterSlot,
                    targetSlot = fxTargetSlot,
                    spellId = ev.spellId,
                    fromPet = ev.fromPet
                )
                awaitBattleImpactPoint(ev.fizzled, ev.kindEnum, animStartMs)
                ArcaneAudioManager.playSpellImpactSound(
                    spellId = ev.spellId,
                    school = ev.magicSchool,
                    spellKind = ev.kindEnum,
                    isHeal = ev.isHeal,
                    fizzled = ev.fizzled
                )

                val stepTeammates = current.teammates.map { tm ->
                    val hpAfter = ev.playerHpsAfter[tm.userId] ?: tm.combatant.hp
                    tm.copy(combatant = tm.combatant.copy(hp = hpAfter.coerceAtLeast(0)))
                }
                val stepOpp = current.opposingWizards.map { opp ->
                    val hpAfter = ev.playerHpsAfter[opp.userId] ?: opp.combatant.hp
                    opp.copy(combatant = opp.combatant.copy(hp = hpAfter.coerceAtLeast(0)))
                }
                val stepEnemies = if (battle.isPvp) {
                    stepOpp.map { it.combatant.copy(isPlayer = false) }
                } else {
                    current.enemies.mapIndexed { idx, en ->
                        val hpAfter = ev.enemyHpsAfter[idx.toString()]
                            ?: if (idx == 0) ev.enemyHpAfter else en.hp
                        en.copy(hp = hpAfter.coerceAtLeast(0))
                    }
                }
                val stepMyHp = ev.playerHpsAfter[currentUserId] ?: current.player.hp

                syncWorldDuelRenderers(stepTeammates, stepEnemies, current.enemyTemplate, stepOpp)
                current = current.copy(
                    player = current.player.copy(hp = stepMyHp.coerceAtLeast(0)),
                    teammates = stepTeammates,
                    opposingWizards = stepOpp,
                    enemies = stepEnemies
                )
                _activeDuel.value = current

                awaitBattleAnimationFinish(ev.fizzled, animStartMs)
            }

            // All round animations have finished! Now apply final round state or reveal Victory/Defeat
            val latest = latestCoopBattle?.takeIf { it.lastRoundSeq >= battle.lastRoundSeq } ?: battle
            val latestTeam = latest.players[currentUserId]?.teamIndex ?: myTeam
            val allFinalSlots = latest.orderedPlayers.map { slot ->
                TeammateUiState(
                    userId = slot.userId,
                    combatant = slot.toCombatantState(),
                    appearance = slot.appearance,
                    slotIndex = slot.slotIndex,
                    hasSubmittedAction = latest.pendingActions[slot.userId]?.round == latest.round,
                    equippedHatId = slot.equippedHatId,
                    equippedRobeId = slot.equippedRobeId,
                    equippedWandId = slot.equippedWandId,
                    equippedPetId = slot.equippedPetId,
                    teamIndex = slot.teamIndex,
                    equippedBadgeId = slot.equippedBadgeId,
                    cosmeticHatId = slot.cosmeticHatId,
                    cosmeticRobeId = slot.cosmeticRobeId,
                    cosmeticWandId = slot.cosmeticWandId,
                    equippedPetName = slot.equippedPetName.ifBlank { SpellCatalog.getGear(slot.equippedPetId).name }
                )
            }
            val finalTeammates = if (latest.isPvp) allFinalSlots.filter { it.teamIndex == latestTeam } else allFinalSlots
            val finalOpp = if (latest.isPvp) allFinalSlots.filter { it.teamIndex != latestTeam } else emptyList()
            val finalMyPlayer = latest.players[currentUserId]?.toCombatantState() ?: current.player
            val finalEnemies = if (latest.isPvp) {
                finalOpp.map { it.combatant.copy(isPlayer = false) }
            } else {
                latest.toEnemyCombatants()
            }
            syncWorldDuelRenderers(finalTeammates, finalEnemies, current.enemyTemplate, finalOpp)

            when (latest.status) {
                "victory" -> {
                    coopAnimationJob = null
                    val pvpLost = latest.isPvp && latest.winningTeam >= 0 && latest.winningTeam != latestTeam
                    val resolvedPhase = if (pvpLost) DuelPhase.DEFEAT else DuelPhase.VICTORY
                    val myReward = latest.playerRewards[currentUserId]
                    val hasIndividualRewards = latest.playerRewards.containsKey(currentUserId)
                    val victoryState = current.copy(
                        hostId = latest.hostId,
                        round = latest.round.toInt(),
                        phase = resolvedPhase,
                        player = finalMyPlayer,
                        teammates = finalTeammates,
                        opposingWizards = finalOpp,
                        enemies = finalEnemies,
                        myTeamIndex = latestTeam,
                        winningTeam = latest.winningTeam,
                        combatLog = latest.combatLog.ifEmpty { current.combatLog },
                        xpReward = if (pvpLost) 0 else (myReward?.xpReward?.toInt() ?: latest.xpReward.toInt()),
                        goldReward = if (pvpLost) 0 else (myReward?.goldReward?.toInt() ?: latest.goldReward.toInt()),
                        tcRewardId = if (pvpLost) null else if (hasIndividualRewards) myReward?.tcRewardId else latest.tcRewardId,
                        gearDropId = if (pvpLost) null else if (hasIndividualRewards) myReward?.gearDropId else latest.gearDropId,
                        furnitureDropId = if (pvpLost) null else if (hasIndividualRewards) myReward?.furnitureDropId else latest.furnitureDropId,
                        castleDropId = if (pvpLost) null else if (hasIndividualRewards) myReward?.castleDropId else latest.castleDropId,
                        turnSecondsRemaining = null
                    )
                    if (!pvpLost) {
                        pendingVictoryJob = viewModelScope.launch {
                            handleDuelVictory(victoryState)
                            coopRepository.markRewardsClaimed(latest.id)
                        }
                    } else {
                        handleDuelDefeat()
                    }
                    _activeDuel.value = victoryState
                }
                "defeat" -> {
                    coopAnimationJob = null
                    _activeDuel.value = current.copy(
                        hostId = latest.hostId,
                        round = latest.round.toInt(),
                        phase = DuelPhase.DEFEAT,
                        player = finalMyPlayer,
                        teammates = finalTeammates,
                        opposingWizards = finalOpp,
                        enemies = finalEnemies,
                        myTeamIndex = latestTeam,
                        combatLog = latest.combatLog.ifEmpty { current.combatLog },
                        turnSecondsRemaining = null
                    )
                    handleDuelDefeat()
                }
                else -> {
                    var draw = current.drawPile
                    var discard = current.discardPile
                    val refilledHand = current.hand.toMutableList()
                    while (refilledHand.size < 7) {
                        if (draw.isEmpty() && discard.isNotEmpty()) {
                            draw = discard.shuffled()
                            discard = emptyList()
                        }
                        if (draw.isEmpty()) break
                        refilledHand.add(draw.first())
                        draw = draw.drop(1)
                    }
                    val nextPhase = computeCoopPhase(latest, DuelPhase.PLANNING)
                    val roundAdvanced = latest.round.toInt() > current.round
                    val nextWillCastSlots = if (roundAdvanced) {
                        current.willCastSlots.map {
                            it.copy(remainingCooldown = (it.remainingCooldown - 1).coerceAtLeast(0))
                        }
                    } else {
                        current.willCastSlots
                    }
                    timedOutForcedRound = -1L
                    coopAnimationJob = null
                    _activeDuel.value = current.copy(
                        hostId = latest.hostId,
                        round = latest.round.toInt(),
                        phase = nextPhase,
                        player = finalMyPlayer,
                        teammates = finalTeammates,
                        opposingWizards = finalOpp,
                        enemies = finalEnemies,
                        myTeamIndex = latestTeam,
                        drawPile = draw,
                        hand = refilledHand,
                        discardPile = discard,
                        willCastSlots = nextWillCastSlots,
                        selectedHandIndex = null,
                        discardMode = false,
                        combatLog = latest.combatLog.ifEmpty { current.combatLog },
                        waitingSummary = buildWaitingSummary(latest),
                        turnSecondsRemaining = if (nextPhase == DuelPhase.PLANNING || nextPhase == DuelPhase.WAITING_TEAMMATES) 30 else null
                    )
                    syncActiveTurnTimer()
                }
            }
        }
    }

    private suspend fun awaitBattleImpactPoint(
        isFizzled: Boolean,
        spellKind: SpellKind,
        startMs: Long
    ) {
        if (isFizzled) {
            while (true) {
                val elapsed = System.currentTimeMillis() - startMs
                if (elapsed >= 750L) break
                if (!worldState.duelAnimActive || worldState.duelAnimProgress >= 0.50f) break
                delay(20L)
            }
            return
        }
        val isProjectedStrike = spellKind in listOf(
            SpellKind.DAMAGE,
            SpellKind.AOE_DAMAGE,
            SpellKind.DOT,
            SpellKind.DRAIN,
            SpellKind.TRAP,
            SpellKind.WEAKNESS
        )
        // Synchronize HP deduction with SpiralWorldRenderer hit impact (p >= 0.62f strike, 0.56f heal/ward)
        val targetP = if (isProjectedStrike) 0.62f else 0.56f
        val safetyMaxMs = if (isProjectedStrike) 1380L else 1200L
        while (true) {
            val elapsed = System.currentTimeMillis() - startMs
            if (elapsed >= safetyMaxMs) break
            if (!worldState.duelAnimActive || worldState.duelAnimProgress >= targetP) break
            delay(20L)
        }
    }

    private suspend fun awaitBattleAnimationFinish(
        isFizzled: Boolean,
        startMs: Long = System.currentTimeMillis()
    ) {
        val minDurationMs = if (isFizzled) 1050L else 1850L
        val maxWaitMs = 2300L
        while (true) {
            val elapsed = System.currentTimeMillis() - startMs
            if (elapsed >= maxWaitMs) break
            if (elapsed >= minDurationMs && !worldState.duelAnimActive) break
            delay(40L)
        }
        delay(140L)
    }

    fun forceResolveCoopRoundNow() {
        val battle = latestCoopBattle ?: return
        if (battle.hostId != currentUserId || battle.status != "active") return
        if (battle.round <= lastResolvedHostRound || battle.round == coopResolvingRound) return
        viewModelScope.launch {
            val targetRound = battle.round
            coopResolvingRound = targetRound
            val template = _activeDuel.value?.enemyTemplate ?: run {
                coopResolvingRound = -1L
                return@launch
            }
            val updates = CombatEngine.resolveCoopRound(battle, template, timedOutForcedPass = true)
            val publishRes = coopRepository.publishResolvedRound(battle.id, targetRound, updates)
            coopResolvingRound = -1L
            if (publishRes.isSuccess) {
                lastResolvedHostRound = targetRound
            }
        }
    }

    fun selectHandCard(index: Int) {
        val duel = _activeDuel.value ?: return
        if (duel.phase != DuelPhase.PLANNING) return

        if (duel.discardMode) {
            _activeDuel.value = CombatEngine.discardCard(duel, index)
            return
        }

        val card = duel.hand.getOrNull(index) ?: return
        if (duel.player.availablePipsFor(card.school) < card.pipCost) {
            _bannerMessage.value = "Need ${card.pipCost} Pips for ${card.name}!"
            return
        }

        if (duel.selectedHandIndex == index) {
            if (card.kind.isFriendlySupport) {
                executeTurnWithCard(index, targetEnemyIndex = 0, targetAllyUid = currentUserId)
            } else {
                val defaultTarget = duel.enemies.indexOfFirst { it.isAlive }.takeIf { it >= 0 } ?: 0
                executeTurnWithCard(index, targetEnemyIndex = defaultTarget, targetAllyUid = "")
            }
            return
        } else {
            _activeDuel.value = duel.copy(selectedHandIndex = index)
        }
    }

    fun toggleDiscardMode() {
        val duel = _activeDuel.value ?: return
        if (duel.phase != DuelPhase.PLANNING) return
        _activeDuel.value = duel.copy(discardMode = !duel.discardMode, selectedHandIndex = null)
    }

    fun drawTreasureCardInDuel() {
        val duel = _activeDuel.value ?: return
        if (duel.phase != DuelPhase.PLANNING) return
        if (duel.treasureDeck.isEmpty()) {
            _bannerMessage.value = "No Treasure Cards left in your sideboard!"
            return
        }
        if (duel.hand.size >= 7) {
            _bannerMessage.value = "Hand is full (7 cards). Discard a card first."
            return
        }
        _activeDuel.value = CombatEngine.drawTreasureCard(duel)
    }

    fun castSelectedOnTarget(targetEnemyIndex: Int = 0) {
        val duel = _activeDuel.value ?: return
        val idx = duel.selectedHandIndex ?: return
        val card = duel.hand.getOrNull(idx) ?: return
        if (card.kind.isFriendlySupport) {
            _bannerMessage.value = "${card.name} is a support spell — tap yourself or a teammate!"
            return
        }
        executeTurnWithCard(idx, targetEnemyIndex = targetEnemyIndex, targetAllyUid = "")
    }

    fun castSelectedOnAlly(targetAllyUid: String) {
        val duel = _activeDuel.value ?: return
        if (duel.phase != DuelPhase.PLANNING) return
        val idx = duel.selectedHandIndex ?: return
        val card = duel.hand.getOrNull(idx) ?: return
        if (card.kind.isOffensiveOrDebuff) {
            _bannerMessage.value = "${card.name} can only target enemies!"
            return
        }
        val allyOk = duel.teammates.any { it.userId == targetAllyUid && it.combatant.isAlive } ||
            targetAllyUid == currentUserId
        if (!allyOk) {
            _bannerMessage.value = "Select a living teammate or yourself for ${card.name}!"
            return
        }
        executeTurnWithCard(idx, targetEnemyIndex = 0, targetAllyUid = targetAllyUid)
    }

    fun passDuelTurn() {
        val duel = _activeDuel.value ?: return
        if (duel.phase != DuelPhase.PLANNING) return
        executeTurnWithCard(null)
    }

    fun useWillCastAbility(
        willCastId: String,
        targetEnemyIndex: Int? = null,
        targetAllyUid: String? = null
    ) {
        val initial = _activeDuel.value ?: return
        if (initial.phase != DuelPhase.PLANNING) return
        val slot = initial.willCastSlots.firstOrNull { it.id == willCastId } ?: return
        if (!slot.isReady) {
            _bannerMessage.value = "${slot.label} is on cooldown (${slot.remainingCooldown} rounds left)."
            return
        }
        if (slot.spell.kind.isFriendlySupport && targetEnemyIndex != null) {
            _bannerMessage.value = "${slot.label} is a support spell — tap yourself or a teammate!"
            return
        }
        if (slot.spell.kind.isOffensiveOrDebuff && !targetAllyUid.isNullOrBlank()) {
            _bannerMessage.value = "${slot.label} can only target enemies!"
            return
        }
        val resolvedAllyUid = if (slot.spell.kind.isFriendlySupport) {
            targetAllyUid?.takeIf { it.isNotBlank() } ?: currentUserId
        } else {
            ""
        }
        val resolvedEnemyIdx = if (slot.spell.kind.isOffensiveOrDebuff) {
            targetEnemyIndex ?: initial.enemies.indexOfFirst { it.isAlive }.takeIf { it >= 0 } ?: 0
        } else {
            0
        }

        viewModelScope.launch {
            coopCreateJob?.join()
            val battleId = initial.battleId
            if (battleId != null && coopSyncEnabled) {
                val liveBattle = latestCoopBattle
                val hasPendingOthers = if (liveBattle != null && liveBattle.id == battleId) {
                    val activeSlots = liveBattle.orderedPlayers
                    activeSlots.count { it.userId != currentUserId } >= 1 &&
                        activeSlots.any { s ->
                            s.userId != currentUserId &&
                                s.hp > 0L &&
                                liveBattle.pendingActions[s.userId]?.round != liveBattle.round
                        }
                } else {
                    (initial.teammates + initial.opposingWizards).any {
                        it.userId != currentUserId && it.combatant.isAlive && !it.hasSubmittedAction
                    }
                }
                val waitPhase = if (hasPendingOthers) DuelPhase.WAITING_TEAMMATES else DuelPhase.ANIMATING
                val updatedSlots = initial.willCastSlots.map {
                    if (it.id == slot.id) it.copy(remainingCooldown = slot.cooldownRounds + 1) else it
                }
                pendingLocalCastIndex = null
                pendingLocalWillCastId = slot.id
                pendingLocalWillCastPrevCooldown = slot.remainingCooldown
                _activeDuel.value = initial.copy(
                    phase = waitPhase,
                    willCastSlots = updatedSlots,
                    selectedHandIndex = null,
                    discardMode = false,
                    waitingSummary = if (hasPendingOthers) {
                        "Locked ${slot.label} • Waiting for other wizards..."
                    } else null
                )
                val res = coopRepository.submitAction(
                    battleId = battleId,
                    round = initial.round.toLong(),
                    type = "will_cast",
                    spellId = slot.spell.id,
                    targetEnemyIndex = resolvedEnemyIdx,
                    willCastId = slot.id,
                    targetAllyUid = resolvedAllyUid
                )
                if (res.isSuccess) return@launch
                pendingLocalWillCastId = null
                pendingLocalWillCastPrevCooldown = null
                coopSyncEnabled = false
            }

            executeLocalSoloTurn(
                initial = initial,
                handIndex = null,
                targetEnemyIndex = resolvedEnemyIdx,
                willCastId = slot.id
            )
        }
    }

    fun cancelSubmittedSpell() {
        val current = _activeDuel.value ?: return
        if (current.phase != DuelPhase.WAITING_TEAMMATES) return
        if (!current.hasOtherPlayersInBattle) return
        val battleId = current.battleId ?: return

        val restoredSlots = pendingLocalWillCastId?.let { wcId ->
            val prevCd = pendingLocalWillCastPrevCooldown ?: 0
            current.willCastSlots.map { if (it.id == wcId) it.copy(remainingCooldown = prevCd) else it }
        } ?: current.willCastSlots

        val savedCastIdx = pendingLocalCastIndex
        val savedWillCastId = pendingLocalWillCastId
        val savedWillCastCd = pendingLocalWillCastPrevCooldown
        val prevPhase = current.phase
        val prevSummary = current.waitingSummary

        pendingLocalCastIndex = null
        pendingLocalWillCastId = null
        pendingLocalWillCastPrevCooldown = null

        _activeDuel.value = current.copy(
            phase = DuelPhase.PLANNING,
            willCastSlots = restoredSlots,
            selectedHandIndex = null,
            discardMode = false,
            waitingSummary = null
        )

        viewModelScope.launch {
            val res = coopRepository.cancelSubmittedAction(battleId, current.round.toLong())
            val cancelled = res.getOrDefault(false)
            if (!cancelled) {
                val nowDuel = _activeDuel.value
                if (nowDuel != null &&
                    nowDuel.battleId == battleId &&
                    nowDuel.round == current.round &&
                    nowDuel.phase == DuelPhase.PLANNING
                ) {
                    pendingLocalCastIndex = savedCastIdx
                    pendingLocalWillCastId = savedWillCastId
                    pendingLocalWillCastPrevCooldown = savedWillCastCd
                    _activeDuel.value = nowDuel.copy(
                        phase = prevPhase,
                        willCastSlots = current.willCastSlots,
                        waitingSummary = prevSummary
                    )
                }
                _bannerMessage.value = res.exceptionOrNull()?.localizedMessage
                    ?: "Round already locked in — cannot cancel this turn."
            } else {
                _bannerMessage.value = "Spell cancelled! Choose your next move."
            }
        }
    }

    private fun executeTurnWithCard(
        handIndex: Int?,
        targetEnemyIndex: Int = 0,
        targetAllyUid: String = ""
    ) {
        val initial = _activeDuel.value ?: return
        if (initial.phase != DuelPhase.PLANNING) return

        viewModelScope.launch {
            coopCreateJob?.join()
            val battleId = initial.battleId
            if (battleId != null && coopSyncEnabled) {
                val chosenCard = handIndex?.let { initial.hand.getOrNull(it) }
                pendingLocalCastIndex = handIndex
                pendingLocalWillCastId = null
                pendingLocalWillCastPrevCooldown = null
                val liveBattle = latestCoopBattle
                val hasPendingOthers = if (liveBattle != null && liveBattle.id == battleId) {
                    val activeSlots = liveBattle.orderedPlayers
                    activeSlots.count { it.userId != currentUserId } >= 1 &&
                        activeSlots.any { slot ->
                            slot.userId != currentUserId &&
                                slot.hp > 0L &&
                                liveBattle.pendingActions[slot.userId]?.round != liveBattle.round
                        }
                } else {
                    (initial.teammates + initial.opposingWizards).any {
                        it.userId != currentUserId && it.combatant.isAlive && !it.hasSubmittedAction
                    }
                }
                val waitPhase = if (hasPendingOthers) DuelPhase.WAITING_TEAMMATES else DuelPhase.ANIMATING
                _activeDuel.value = initial.copy(
                    phase = waitPhase,
                    selectedHandIndex = null,
                    discardMode = false,
                    waitingSummary = if (hasPendingOthers) {
                        "Locked ${chosenCard?.name ?: "Pass"} • Waiting for other wizards..."
                    } else null
                )
                val res = coopRepository.submitAction(
                    battleId = battleId,
                    round = initial.round.toLong(),
                    type = if (chosenCard != null) "cast" else "pass",
                    spellId = chosenCard?.id ?: "",
                    targetEnemyIndex = targetEnemyIndex,
                    targetAllyUid = targetAllyUid
                )
                if (res.isSuccess) return@launch
                pendingLocalCastIndex = null
                coopSyncEnabled = false
            }

            // Local solo fallback (also withholds Victory/Defeat modal until last animation finishes!)
            executeLocalSoloTurn(initial, handIndex, targetEnemyIndex)
        }
    }

    private suspend fun executeLocalSoloTurn(
        initial: DuelState,
        handIndex: Int?,
        targetEnemyIndex: Int,
        passLogOverride: String? = null,
        willCastId: String? = null
    ) {
        stopActiveTurnTimer()
        var current = initial.copy(
            phase = DuelPhase.ANIMATING,
            selectedHandIndex = null,
            discardMode = false,
            turnSecondsRemaining = null
        )
        _activeDuel.value = current
        var pendingTerminalState: DuelState? = null

        if (willCastId != null || handIndex != null) {
            val (afterPlayer, pFx) = if (willCastId != null) {
                CombatEngine.resolvePlayerWillCast(current, willCastId, targetEnemyIndex)
            } else {
                CombatEngine.resolvePlayerCast(current, handIndex!!, targetEnemyIndex)
            }
            val postPlayerStep = if (afterPlayer.phase == DuelPhase.VICTORY || afterPlayer.phase == DuelPhase.DEFEAT) {
                pendingTerminalState = afterPlayer
                afterPlayer.copy(phase = DuelPhase.ANIMATING)
            } else {
                afterPlayer
            }

            // Show cast, pip deduction (when cast succeeds), & hand consumption first, keeping HPs untouched until spell hits
            val preImpactPlayer = current.copy(
                phase = DuelPhase.ANIMATING,
                player = current.player.copy(
                    regularPips = postPlayerStep.player.regularPips,
                    powerPips = postPlayerStep.player.powerPips
                ),
                teammates = current.teammates.mapIndexed { idx, tm ->
                    if (idx == 0) {
                        tm.copy(
                            combatant = tm.combatant.copy(
                                regularPips = postPlayerStep.player.regularPips,
                                powerPips = postPlayerStep.player.powerPips
                            )
                        )
                    } else tm
                },
                hand = postPlayerStep.hand,
                discardPile = postPlayerStep.discardPile,
                willCastSlots = postPlayerStep.willCastSlots,
                selectedHandIndex = null,
                lastFx = pFx,
                combatLog = postPlayerStep.combatLog
            )
            _activeDuel.value = preImpactPlayer

            val animStartMs = System.currentTimeMillis()
            ArcaneAudioManager.playSpellCastSound(
                spellId = pFx.spellId,
                school = pFx.school,
                spellKind = pFx.spellKind,
                pipCost = SpellCatalog.getSpell(pFx.spellId).pipCost,
                fizzled = pFx.fizzled
            )
            worldState.triggerDuelCast(
                fromPlayer = true,
                school = pFx.school,
                spellKind = pFx.spellKind,
                fizzled = pFx.fizzled,
                amount = pFx.amount,
                isHeal = pFx.isHeal,
                casterSlot = 0,
                targetSlot = pFx.targetSlot,
                spellId = pFx.spellId,
                fromPet = pFx.fromPet
            )
            awaitBattleImpactPoint(pFx.fizzled, pFx.spellKind, animStartMs)
            ArcaneAudioManager.playSpellImpactSound(
                spellId = pFx.spellId,
                school = pFx.school,
                spellKind = pFx.spellKind,
                isHeal = pFx.isHeal,
                fizzled = pFx.fizzled
            )

            current = postPlayerStep.copy(
                teammates = postPlayerStep.teammates.mapIndexed { idx, tm ->
                    if (idx == 0) tm.copy(combatant = postPlayerStep.player) else tm
                }
            )
            syncWorldDuelRenderers(current.teammates, current.enemies, current.enemyTemplate)
            _activeDuel.value = current
            awaitBattleAnimationFinish(pFx.fizzled, animStartMs)

            // Roll gear/pet May-Cast auto-proc after a non-fizzled cast if enemies are still standing
            if (!pFx.fizzled && pendingTerminalState == null && current.enemies.any { it.isAlive }) {
                val (afterMayCast, mayFx) = CombatEngine.rollPlayerMayCast(current, targetEnemyIndex)
                if (mayFx != null) {
                    val postMayStep = if (afterMayCast.phase == DuelPhase.VICTORY || afterMayCast.phase == DuelPhase.DEFEAT) {
                        pendingTerminalState = afterMayCast
                        afterMayCast.copy(phase = DuelPhase.ANIMATING)
                    } else {
                        afterMayCast
                    }
                    _activeDuel.value = current.copy(
                        phase = DuelPhase.ANIMATING,
                        lastFx = mayFx,
                        combatLog = postMayStep.combatLog
                    )
                    val mayStartMs = System.currentTimeMillis()
                    ArcaneAudioManager.playSpellCastSound(
                        spellId = mayFx.spellId,
                        school = mayFx.school,
                        spellKind = mayFx.spellKind,
                        pipCost = SpellCatalog.getSpell(mayFx.spellId).pipCost,
                        fizzled = mayFx.fizzled
                    )
                    worldState.triggerDuelCast(
                        fromPlayer = true,
                        school = mayFx.school,
                        spellKind = mayFx.spellKind,
                        fizzled = mayFx.fizzled,
                        amount = mayFx.amount,
                        isHeal = mayFx.isHeal,
                        casterSlot = 0,
                        targetSlot = mayFx.targetSlot,
                        spellId = mayFx.spellId,
                        fromPet = mayFx.fromPet
                    )
                    awaitBattleImpactPoint(mayFx.fizzled, mayFx.spellKind, mayStartMs)
                    ArcaneAudioManager.playSpellImpactSound(
                        spellId = mayFx.spellId,
                        school = mayFx.school,
                        spellKind = mayFx.spellKind,
                        isHeal = mayFx.isHeal,
                        fizzled = mayFx.fizzled
                    )

                    current = postMayStep.copy(
                        teammates = postMayStep.teammates.mapIndexed { idx, tm ->
                            if (idx == 0) tm.copy(combatant = postMayStep.player) else tm
                        }
                    )
                    syncWorldDuelRenderers(current.teammates, current.enemies, current.enemyTemplate)
                    _activeDuel.value = current
                    awaitBattleAnimationFinish(mayFx.fizzled, mayStartMs)
                }
            }
        } else {
            val passText = passLogOverride ?: "${current.player.name} passed to save Pips."
            current = current.copy(
                lastFx = CastFxEvent(
                    fromPlayer = true,
                    school = current.player.school,
                    spellId = "pass",
                    spellName = "Pass",
                    spellKind = SpellKind.BLADE,
                    fizzled = false,
                    amount = 0,
                    isHeal = false,
                    summaryText = passText
                ),
                combatLog = (listOf(passText) + current.combatLog).take(12)
            )
            _activeDuel.value = current
            delay(450L)
        }

        val terminalVictory = pendingTerminalState
        if (terminalVictory?.phase == DuelPhase.VICTORY) {
            pendingVictoryJob = viewModelScope.launch { handleDuelVictory(terminalVictory) }
            _activeDuel.value = terminalVictory.copy(turnSecondsRemaining = null)
            return
        }

        if (!initial.isTrainingDummy) {
            val (afterEnemy, eFx) = CombatEngine.resolveEnemyTurnClean(current)
            val postEnemyStep = if (afterEnemy.phase == DuelPhase.DEFEAT || afterEnemy.phase == DuelPhase.VICTORY) {
                pendingTerminalState = afterEnemy
                afterEnemy.copy(phase = DuelPhase.ANIMATING)
            } else {
                afterEnemy
            }
            if (eFx != null) {
                // Keep pre-impact HP intact while enemy spell travels to player
                _activeDuel.value = current.copy(
                    phase = DuelPhase.ANIMATING,
                    lastFx = eFx,
                    combatLog = postEnemyStep.combatLog
                )

                val animStartMs = System.currentTimeMillis()
                ArcaneAudioManager.playSpellCastSound(
                    spellId = eFx.spellId,
                    school = eFx.school,
                    spellKind = eFx.spellKind,
                    pipCost = SpellCatalog.getSpell(eFx.spellId).pipCost,
                    fizzled = eFx.fizzled
                )
                worldState.triggerDuelCast(
                    fromPlayer = false,
                    school = eFx.school,
                    spellKind = eFx.spellKind,
                    fizzled = eFx.fizzled,
                    amount = eFx.amount,
                    isHeal = eFx.isHeal,
                    casterSlot = 0,
                    targetSlot = 0,
                    spellId = eFx.spellId
                )
                awaitBattleImpactPoint(eFx.fizzled, eFx.spellKind, animStartMs)
                ArcaneAudioManager.playSpellImpactSound(
                    spellId = eFx.spellId,
                    school = eFx.school,
                    spellKind = eFx.spellKind,
                    isHeal = eFx.isHeal,
                    fizzled = eFx.fizzled
                )

                current = postEnemyStep.copy(
                    teammates = postEnemyStep.teammates.mapIndexed { idx, tm ->
                        if (idx == 0) tm.copy(combatant = postEnemyStep.player) else tm
                    }
                )
                syncWorldDuelRenderers(current.teammates, current.enemies, current.enemyTemplate)
                _activeDuel.value = current
                awaitBattleAnimationFinish(eFx.fizzled, animStartMs)
            } else {
                current = postEnemyStep
                _activeDuel.value = current
            }
        }

        val terminalDefeat = pendingTerminalState
        if (terminalDefeat?.phase == DuelPhase.DEFEAT) {
            _activeDuel.value = terminalDefeat.copy(turnSecondsRemaining = null)
            handleDuelDefeat()
            return
        }

        val save = (wizardState.value as? UiState.Success)?.data
        val ppChance = save?.powerPipChance?.toInt() ?: 10
        val nextRoundState = CombatEngine.advanceNextRound(current, ppChance)
        timedOutForcedRound = -1L
        val nextReady = if (nextRoundState.phase == DuelPhase.PLANNING && !nextRoundState.isTrainingDummy) {
            nextRoundState.copy(turnSecondsRemaining = 30)
        } else {
            nextRoundState.copy(turnSecondsRemaining = null)
        }
        _activeDuel.value = nextReady
        if (nextReady.phase == DuelPhase.VICTORY) {
            pendingVictoryJob = viewModelScope.launch { handleDuelVictory(nextReady) }
        } else if (nextReady.phase == DuelPhase.DEFEAT) {
            handleDuelDefeat()
        } else if (!nextReady.isTrainingDummy) {
            syncActiveTurnTimer()
        }
    }

    private suspend fun handleDuelVictory(duel: DuelState) {
        if (duel.isTrainingDummy) return
        worldState.triggerWorldAction(com.example.world3d.WorldActionAnim.VICTORY_CHEER, 1.35f)
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        var earnedXp = duel.xpReward
        var earnedGold = duel.goldReward
        val tcDrop = duel.tcRewardId

        val serverOutcome = if (duel.isPvp) ServerCallOutcome.Unavailable("Castle PvP rewards handled locally") else serverAuthority.claimDuelRewards(
            wizardId = save.id,
            battleId = duel.battleId,
            enemyId = duel.enemyTemplate.id,
            partySize = duel.teammates.size.coerceAtLeast(1),
            claimedXp = earnedXp,
            claimedGold = earnedGold,
            tcDropId = tcDrop,
            gearDropId = duel.gearDropId,
            furnitureDropId = duel.furnitureDropId,
            castleDropId = duel.castleDropId
        )
        if (serverOutcome is ServerCallOutcome.Rejected) {
            _bannerMessage.value = serverOutcome.message
            return
        }

        val serverVerified = serverOutcome as? ServerCallOutcome.Verified
        val serverLevel = (serverVerified?.data?.get("newLevel") as? Number)?.toLong()
        val serverXp = (serverVerified?.data?.get("newXp") as? Number)?.toLong()
        val serverGold = (serverVerified?.data?.get("nextGold") as? Number)?.toLong()

        var newXp = serverXp ?: (save.xp + earnedXp)
        var newLevel = serverLevel ?: save.level
        var newMaxHp = save.maxHp
        var newMaxMana = save.maxMana
        var newPpChance = save.powerPipChance
        val nextLearned = save.learnedSpellIds.toMutableList()

        val unlockedSpellNames = mutableListOf<String>()
        if (serverVerified == null) {
            while (newXp >= newLevel * 180L && newLevel < 100L) {
                newXp -= newLevel * 180L
                newLevel += 1L
                newMaxHp += 65L
                newMaxMana += 10L
                if (newPpChance < 75L) newPpChance += 4L
            }
        }
        if (newLevel > save.level) {
            SpellCatalog.allSpells
                .filter {
                    !it.isTreasureCard &&
                        !it.isGearOnly &&
                        it.school == save.magicSchool &&
                        it.unlockLevel <= newLevel.toInt() &&
                        !SpellCatalog.questOnlySpellIds.contains(it.id)
                }
                .forEach {
                    if (!nextLearned.contains(it.id) && nextLearned.size < 100) {
                        nextLearned.add(it.id)
                        unlockedSpellNames.add(it.name)
                    }
                }
        }

        val nextTreasure = save.treasureCards.toMutableList()
        if (tcDrop != null && nextTreasure.size < 50) {
            nextTreasure.add(tcDrop)
        }

        val nextFurniture = save.ownedFurnitureIds.toMutableList()
        val nextQuests = save.completedQuestIds.toMutableList()
        var bonusGold = 0L
        var bonusXp = 0L
        val bannerParts = mutableListOf<String>()
        val completedThisTurn = mutableListOf<String>()

        fun awardQuest(q: QuestDef) {
            nextQuests.add(q.id)
            completedThisTurn.add(q.id)
            bonusGold += q.rewardGold
            bonusXp += q.rewardXp
            if (q.rewardTcId != null && nextTreasure.size < 50) nextTreasure.add(q.rewardTcId)
            val bonusSpellId = q.rewardSpellId
            if (bonusSpellId != null && !nextLearned.contains(bonusSpellId) && nextLearned.size < 100) {
                nextLearned.add(bonusSpellId)
                unlockedSpellNames.add(SpellCatalog.getSpell(bonusSpellId).name)
            }
            val bonusFurnId = q.rewardFurnitureId
            if (bonusFurnId != null && nextFurniture.size < 60) {
                nextFurniture.add(bonusFurnId)
                bannerParts.add("Quest Housing Trophy: ${SpellCatalog.getFurniture(bonusFurnId).name}")
            }
        }

        if (!duel.isPvp) {
            val activeMain = SpellCatalog.activeMainQuest(save.completedQuestIds)
            if (activeMain != null &&
                activeMain.requiredEnemyId == duel.enemyTemplate.id &&
                (activeMain.requiredSchool == null || activeMain.requiredSchool == save.magicSchool) &&
                save.level >= activeMain.requiredLevel.toLong() &&
                !nextQuests.contains(activeMain.id) &&
                nextQuests.size < 150
            ) {
                awardQuest(activeMain)
            }

            SpellCatalog.quests
                .filter { it.isOptionalSpellQuest }
                .forEach { q ->
                    val meetsSchool = q.requiredSchool == null || q.requiredSchool == save.magicSchool
                    val meetsLevel = save.level >= q.requiredLevel.toLong()
                    if (q.requiredEnemyId == duel.enemyTemplate.id &&
                        meetsSchool &&
                        meetsLevel &&
                        !nextQuests.contains(q.id) &&
                        nextQuests.size < 150
                    ) {
                        awardQuest(q)
                    }
                }
        }

        if (_trackedQuestId.value != null && completedThisTurn.contains(_trackedQuestId.value)) {
            _trackedQuestId.value = null
        }

        val nextOwnedGear = (save.ownedGearIds + listOf(
            save.equippedHatId,
            save.equippedRobeId,
            save.equippedWandId,
            save.equippedPetId,
            save.equippedPinId,
            "hat_apprentice",
            "robe_apprentice",
            "wand_ember",
            "pet_imp",
            "pin_none"
        )).distinct().toMutableList()

        val gearDropId = duel.gearDropId
        if (gearDropId != null) {
            val gear = SpellCatalog.getGear(gearDropId)
            nextOwnedGear.remove(gearDropId)
            nextOwnedGear.add(0, gearDropId)
            bannerParts.add("Gear drop: ${gear.name}")
        }

        val furnDropId = duel.furnitureDropId
        if (furnDropId != null) {
            val furn = SpellCatalog.getFurniture(furnDropId)
            if (nextFurniture.size < 60) {
                nextFurniture.add(furnDropId)
            }
            bannerParts.add("Furniture drop: ${furn.name}")
        }

        val nextCastles = (save.ownedCastleIds.ifEmpty { listOf("castle_dorm") }).toMutableList()
        val castleDropId = duel.castleDropId
        if (castleDropId != null) {
            val castle = SpellCatalog.getCastle(castleDropId)
            if (!nextCastles.contains(castleDropId) && nextCastles.size < 20) {
                nextCastles.add(castleDropId)
            }
            bannerParts.add("ULTRA RARE CASTLE DROP: ${castle.name}")
        }

        // Pet Affinity progression (+12 standard, +20 boss/gauntlet)
        val petId = save.equippedPetId.ifBlank { "pet_imp" }
        val affGain = if (duel.enemyTemplate.isBoss || duel.gauntletId.isNotBlank()) 20 else 12
        val prevAff = save.petAffinityFor(petId)
        val nextAff = (prevAff + affGain).coerceAtMost(SpellCatalog.MAX_PET_AFFINITY)
        val nextAffinities = save.petAffinities.toMutableMap().apply { put(petId, nextAff.toLong()) }
        if (prevAff < SpellCatalog.MAX_PET_AFFINITY && nextAff >= SpellCatalog.MAX_PET_AFFINITY) {
            bannerParts.add("${SpellCatalog.getGear(petId).name} reached 100/100 Affinity (Ready to Hatch!)")
        }

        // Reagents, Badges, Gauntlet Clears & Daily Boss Bounties
        val nextReagents = save.reagents.toMutableMap()
        val nextBadges = save.unlockedBadgeIds.toMutableList()
        var nextEquippedBadge = save.equippedBadgeId

        fun unlockBadge(badgeId: String) {
            if (!nextBadges.contains(badgeId) && nextBadges.size < 30) {
                nextBadges.add(badgeId)
                if (nextEquippedBadge.isBlank()) nextEquippedBadge = badgeId
                SpellCatalog.getBadge(badgeId)?.let { bannerParts.add("Badge Unlocked: ${it.title}") }
            }
        }

        if (duel.isPvp) {
            unlockBadge("badge_arena_champion")
            bannerParts.add("Castle 4v4 PvP Victory!")
        }

        val clearedGauntlet = duel.gauntletId.takeIf { it.isNotBlank() && duel.gauntletStage >= duel.gauntletTotalStages }
            ?.let { SpellCatalog.getGauntlet(it) }
        if (clearedGauntlet != null) {
            bonusXp += clearedGauntlet.bonusXp
            bonusGold += clearedGauntlet.bonusGold
            clearedGauntlet.rewardReagents.forEach { (rId, cnt) ->
                nextReagents[rId] = ((nextReagents[rId] ?: 0L) + cnt).coerceAtMost(999L)
            }
            val pinDrop = clearedGauntlet.sovereignPinPool.random()
            if (!nextOwnedGear.contains(pinDrop)) nextOwnedGear.add(0, pinDrop)
            bannerParts.add("GAUNTLET CLEAR! Dropped ${SpellCatalog.getGear(pinDrop).name}")
            unlockBadge(clearedGauntlet.rewardBadgeId)
        } else if (duel.enemyTemplate.isBoss && !duel.isPvp) {
            // Normal bosses occasionally yield crafting reagents
            val bonusReagent = SpellCatalog.reagentCatalog.random()
            nextReagents[bonusReagent.id] = ((nextReagents[bonusReagent.id] ?: 0L) + 1L).coerceAtMost(999L)
        }

        val todayUtc = SpellCatalog.utcTodayString()
        val baseClaimedBounties = if (save.dailyBountyDate == todayUtc) save.claimedBountyIds else emptyList()
        val nextClaimedBounties = baseClaimedBounties.toMutableList()
        if (!duel.isPvp) {
            val matchedBounty = SpellCatalog.dailyBountiesForDate(todayUtc)
                .firstOrNull { it.targetEnemyId == duel.enemyTemplate.id && !nextClaimedBounties.contains(it.id) }
            if (matchedBounty != null && nextClaimedBounties.size < 10) {
                nextClaimedBounties.add(matchedBounty.id)
                bonusXp += matchedBounty.rewardXp
                bonusGold += matchedBounty.rewardGold
                nextReagents[matchedBounty.rewardReagentId] =
                    ((nextReagents[matchedBounty.rewardReagentId] ?: 0L) + matchedBounty.rewardReagentCount).coerceAtMost(999L)
                bannerParts.add("Daily Bounty Complete: ${matchedBounty.title}")
                unlockBadge("badge_bounty_hunter")
            }
        }

        if (unlockedSpellNames.isNotEmpty()) {
            bannerParts.add("New spell learned: ${unlockedSpellNames.joinToString(", ")}")
        }
        if (bannerParts.isNotEmpty()) {
            _bannerMessage.value = bannerParts.joinToString(" • ") + "!"
        }

        val levelsGained = (newLevel - save.level).coerceAtLeast(0L)
        if (serverVerified != null && levelsGained > 0L) {
            newMaxHp += levelsGained * 65L
            newMaxMana += levelsGained * 10L
            newPpChance = (newPpChance + levelsGained * 4L).coerceAtMost(75L)
        }

        val boundedMaxHp = newMaxHp.coerceIn(100L, 25_000L)
        val boundedMaxMana = newMaxMana.coerceIn(20L, 2_000L)
        val boundedPp = newPpChance.coerceIn(0L, 100L)
        val finalHp = (duel.player.hp.toLong().coerceAtLeast(80L)).coerceAtMost(boundedMaxHp)
        val finalMana = (save.currentMana - 6L).coerceIn(15L, boundedMaxMana)

        val nextDiscoveredGear = (save.effectiveDiscoveredGearIds + nextOwnedGear)
            .filter { it.isNotBlank() && it != "pin_none" }
            .distinct()
            .take(200)

        val updateFields = if (serverVerified != null) {
            buildMap<String, Any> {
                put("currentHp", finalHp)
                put("currentMana", finalMana)
                put("petAffinities", nextAffinities)
                put("reagents", nextReagents)
                if (nextBadges != save.unlockedBadgeIds) put("unlockedBadgeIds", nextBadges)
                if (nextEquippedBadge != save.equippedBadgeId) put("equippedBadgeId", nextEquippedBadge)
                if (todayUtc != save.dailyBountyDate || nextClaimedBounties != save.claimedBountyIds) {
                    put("dailyBountyDate", todayUtc)
                    put("claimedBountyIds", nextClaimedBounties)
                }
                if (nextOwnedGear.distinct() != save.ownedGearIds.distinct()) {
                    put("ownedGearIds", nextOwnedGear.distinct().take(150))
                }
                if (nextDiscoveredGear != save.discoveredGearIds.distinct()) {
                    put("discoveredGearIds", nextDiscoveredGear)
                }
                if (nextLearned != save.learnedSpellIds) put("learnedSpellIds", nextLearned)
                if (completedThisTurn.isNotEmpty()) put("completedQuestIds", nextQuests)
                if (bonusXp > 0L) put("xp", (newXp + bonusXp).coerceAtMost(10_000_000L))
                if (bonusGold > 0L) put("gold", ((serverGold ?: save.gold) + bonusGold).coerceAtMost(10_000_000L))
                if (nextTreasure.size > save.treasureCards.size + (if (tcDrop != null) 1 else 0)) {
                    put("treasureCards", nextTreasure)
                }
                if (nextFurniture.size > save.ownedFurnitureIds.size + (if (furnDropId != null) 1 else 0)) {
                    put("ownedFurnitureIds", nextFurniture.take(60))
                }
            }
        } else {
            buildMap<String, Any> {
                put("level", newLevel)
                put("xp", (newXp + bonusXp).coerceAtMost(10_000_000L))
                put("gold", (save.gold + earnedGold + bonusGold).coerceAtMost(10_000_000L))
                put("maxHp", boundedMaxHp)
                put("currentHp", finalHp)
                put("maxMana", boundedMaxMana)
                put("currentMana", finalMana)
                put("powerPipChance", boundedPp)
                put("wins", (save.wins + 1L))
                put("learnedSpellIds", nextLearned)
                put("treasureCards", nextTreasure)
                put("completedQuestIds", nextQuests)
                put("ownedGearIds", nextOwnedGear.distinct().take(150))
                put("discoveredGearIds", nextDiscoveredGear)
                put("ownedFurnitureIds", nextFurniture.take(60))
                put("ownedCastleIds", nextCastles.distinct().take(20))
                put("petAffinities", nextAffinities)
                put("reagents", nextReagents)
                put("unlockedBadgeIds", nextBadges)
                put("equippedBadgeId", nextEquippedBadge)
                put("dailyBountyDate", todayUtc)
                put("claimedBountyIds", nextClaimedBounties)
            }
        }

        repository.updateWizardFields(
            userId = currentUserId,
            wizardId = save.id,
            fields = updateFields,
            publicPatch = mapOf(
                "level" to newLevel,
                "wins" to (save.wins + 1L),
                "featuredTcCount" to nextTreasure.size.toLong()
            )
        )
    }

    private suspend fun handleDuelDefeat() {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        repository.updateWizardFields(
            currentUserId,
            save.id,
            fields = mapOf(
                "currentHp" to (save.maxHp / 2L).coerceAtLeast(100L),
                "currentMana" to (save.maxMana / 2L).coerceAtLeast(20L)
            )
        )
    }

    fun exitDuel(fled: Boolean = false) {
        val current = _activeDuel.value
        val save = (wizardState.value as? UiState.Success)?.data
        val battleId = current?.battleId
        val shouldLeaveRemote = battleId != null && current.phase != DuelPhase.VICTORY && current.phase != DuelPhase.DEFEAT

        resetDuelRuntimeTracking()
        worldState.duelTeammates = emptyList()
        worldState.duelOpposingWizards = emptyList()
        worldState.duelIsPvp = false
        worldState.duelIsTrainingDummy = false
        worldState.clearDuelAnim()
        worldState.duelMode = false
        _activeDuel.value = null

        if (shouldLeaveRemote) {
            viewModelScope.launch {
                coopRepository.leaveOrCancelBattle(battleId, save?.wizardName ?: "Wizard")
            }
        }
        if (fled && save != null && current?.isTrainingDummy != true) {
            viewModelScope.launch {
                repository.updateWizardFields(
                    currentUserId,
                    save.id,
                    mapOf("currentHp" to (current?.player?.hp?.toLong()?.coerceAtLeast(50L) ?: save.currentHp))
                )
            }
        }
    }

    // === SPELLS & DECK ===

    fun toggleSpellInDeck(spellId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val nextDeck = save.deckSpellIds.toMutableList()
        val count = nextDeck.count { it == spellId }
        if (count >= 4) {
            nextDeck.removeAll { it == spellId }
            if (nextDeck.isEmpty()) {
                _bannerMessage.value = "Deck must contain at least 1 spell."
                return
            }
        } else {
            if (nextDeck.size >= 40) {
                _bannerMessage.value = "Deck limit is 40 spells."
                return
            }
            nextDeck.add(spellId)
        }
        viewModelScope.launch {
            repository.updateWizardFields(currentUserId, save.id, mapOf("deckSpellIds" to nextDeck))
        }
    }

    fun removeOneSpellCopyFromDeck(spellId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val nextDeck = save.deckSpellIds.toMutableList()
        if (nextDeck.size <= 1) {
            _bannerMessage.value = "Deck must contain at least 1 spell."
            return
        }
        nextDeck.remove(spellId)
        viewModelScope.launch {
            repository.updateWizardFields(currentUserId, save.id, mapOf("deckSpellIds" to nextDeck))
        }
    }

    fun learnSpell(spell: SpellDef, addToDeck: Boolean = true) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (spell.isTreasureCard || spell.isGearOnly) return
        if (SpellCatalog.questOnlySpellIds.contains(spell.id)) {
            val matchingQuest = SpellCatalog.quests.firstOrNull { it.rewardSpellId == spell.id }
            _bannerMessage.value = if (matchingQuest != null && matchingQuest.requiredSchool == save.magicSchool) {
                "${spell.name} unlocks via Optional Spell Quest \"${matchingQuest.title}\" (Lv.${matchingQuest.requiredLevel})!"
            } else {
                "${spell.name} is an Optional Spell Quest reward exclusive to ${spell.school.displayName} Wizards!"
            }
            return
        }
        if (save.learnedSpellIds.contains(spell.id)) {
            _bannerMessage.value = "You already know ${spell.name}."
            return
        }
        if (save.level < spell.unlockLevel) {
            _bannerMessage.value = "Reach Wizard Level ${spell.unlockLevel} to train ${spell.name}!"
            return
        }
        val cost = spellTuitionCost(save, spell)
        if (save.gold < cost) {
            _bannerMessage.value = "Need $cost Gold to train ${spell.name}!"
            return
        }
        if (save.learnedSpellIds.size >= 100) {
            _bannerMessage.value = "Spellbook capacity reached."
            return
        }

        val nextLearned = save.learnedSpellIds + spell.id
        val nextDeck = if (addToDeck && save.deckSpellIds.size < 40 && save.deckSpellIds.count { it == spell.id } < 4) {
            save.deckSpellIds + spell.id
        } else {
            save.deckSpellIds
        }

        viewModelScope.launch {
            val res = repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - cost),
                    "learnedSpellIds" to nextLearned,
                    "deckSpellIds" to nextDeck
                )
            )
            res.onSuccess {
                _bannerMessage.value = "Trained ${spell.name}" +
                    if (nextDeck.size > save.deckSpellIds.size) " & added to Deck!" else "!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Failed to learn spell."
            }
        }
    }

    // === GEAR, MASTERY PINS, CASTLES, FURNITURE & SELLING ===

    fun buyAndEquipGear(gear: GearItem) {
        val recentVictoryDropId = _activeDuel.value
            ?.takeIf { it.phase == DuelPhase.VICTORY }
            ?.gearDropId
        viewModelScope.launch {
            pendingVictoryJob?.join()
            val save = (wizardState.value as? UiState.Success)?.data ?: return@launch
            if (SpellCatalog.isSameSchoolPinRestricted(gear, save.magicSchool)) {
                _bannerMessage.value = "${save.magicSchool.displayName} Wizards cannot buy or equip a ${save.magicSchool.displayName} Mastery Pin!"
                return@launch
            }
            val ownedSet = (save.ownedGearIds + listOf(
                save.equippedHatId,
                save.equippedRobeId,
                save.equippedWandId,
                save.equippedPetId,
                save.equippedPinId,
                "hat_apprentice",
                "robe_apprentice",
                "wand_ember",
                "pet_imp",
                "pin_none"
            )).filter { it.isNotBlank() }.toSet()
            val alreadyOwned = ownedSet.contains(gear.id) || (recentVictoryDropId != null && gear.id == recentVictoryDropId)
            if (gear.isDropOnly && !alreadyOwned) {
                _bannerMessage.value = gear.dropSourceHint.ifBlank { "Defeat realm enemies to obtain ${gear.name}!" }
                return@launch
            }
            val cost = if (alreadyOwned) 0L else gear.goldCost.toLong()
            if (save.gold < cost) {
                _bannerMessage.value = "Need ${gear.goldCost} Gold for ${gear.name}!"
                return@launch
            }
            var serverPurchased = false
            if (cost > 0L) {
                when (val auth = serverAuthority.purchaseCatalogItem(save.id, "gear", gear.id)) {
                    is ServerCallOutcome.Rejected -> {
                        _bannerMessage.value = auth.message
                        return@launch
                    }
                    is ServerCallOutcome.Verified -> serverPurchased = true
                    is ServerCallOutcome.Unavailable -> Unit
                }
            }
            val nextHat = (if (gear.slot == GearSlot.HAT) gear.id else save.equippedHatId).ifBlank { "hat_apprentice" }
            val nextRobe = (if (gear.slot == GearSlot.ROBE) gear.id else save.equippedRobeId).ifBlank { "robe_apprentice" }
            val nextWand = (if (gear.slot == GearSlot.WAND) gear.id else save.equippedWandId).ifBlank { "wand_ember" }
            val nextPet = (if (gear.slot == GearSlot.PET) gear.id else save.equippedPetId).ifBlank { "pet_imp" }
            val nextPin = (if (gear.slot == GearSlot.PIN) gear.id else save.equippedPinId).ifBlank { "pin_none" }
            val nextOwned = (listOf(gear.id) + ownedSet).distinct().take(150)
            val nextDiscovered = (save.effectiveDiscoveredGearIds + nextOwned)
                .filter { it.isNotBlank() && it != "pin_none" }
                .distinct()
                .take(200)

            val stats = recomputeWizardStats(save, nextHat, nextRobe, nextWand, nextPet, nextPin)
            val publicGearPatch = buildMap<String, Any> {
                if (gear.slot == GearSlot.HAT) put("equippedHatId", nextHat)
                if (gear.slot == GearSlot.ROBE) put("equippedRobeId", nextRobe)
                if (gear.slot == GearSlot.WAND) put("equippedWandId", nextWand)
                if (gear.slot == GearSlot.PET) {
                    put("equippedPetId", nextPet)
                    put("equippedPetName", save.petDisplayName(nextPet).take(32))
                }
            }.takeIf { it.isNotEmpty() }
            val fields = if (serverPurchased) {
                mapOf(
                    "equippedHatId" to nextHat,
                    "equippedRobeId" to nextRobe,
                    "equippedWandId" to nextWand,
                    "equippedPetId" to nextPet,
                    "equippedPinId" to nextPin,
                    "maxHp" to stats.maxHp,
                    "currentHp" to stats.maxHp,
                    "maxMana" to stats.maxMana,
                    "currentMana" to stats.maxMana,
                    "powerPipChance" to stats.pp,
                    "accuracyBonus" to stats.acc
                )
            } else {
                mapOf(
                    "gold" to (save.gold - cost).coerceIn(0L, 10_000_000L),
                    "equippedHatId" to nextHat,
                    "equippedRobeId" to nextRobe,
                    "equippedWandId" to nextWand,
                    "equippedPetId" to nextPet,
                    "equippedPinId" to nextPin,
                    "ownedGearIds" to nextOwned,
                    "discoveredGearIds" to nextDiscovered,
                    "maxHp" to stats.maxHp,
                    "currentHp" to stats.maxHp,
                    "maxMana" to stats.maxMana,
                    "currentMana" to stats.maxMana,
                    "powerPipChance" to stats.pp,
                    "accuracyBonus" to stats.acc
                )
            }

            val res = repository.updateWizardFields(currentUserId, save.id, fields, publicPatch = publicGearPatch)
            res.onSuccess {
                syncWorldPresence(force = true)
                _bannerMessage.value = "Equipped ${gear.name}!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Purchase failed."
            }
        }
    }

    fun buyOrEquipCastle(castle: CastleItem) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val owned = (save.ownedCastleIds + "castle_dorm").distinct()
        val alreadyOwned = owned.contains(castle.id) || castle.isDefault
        if (castle.isDropOnly && !alreadyOwned) {
            _bannerMessage.value = castle.dropSourceHint.ifBlank { "Defeat realm bosses to unlock ${castle.name}!" }
            return
        }
        val cost = if (alreadyOwned) 0L else castle.goldCost.toLong()
        if (save.gold < cost) {
            _bannerMessage.value = "Need ${castle.goldCost} Gold for ${castle.name}!"
            return
        }
        val nextOwned = (owned + castle.id).distinct().take(20)
        viewModelScope.launch {
            var serverPurchased = false
            if (cost > 0L) {
                when (val auth = serverAuthority.purchaseCatalogItem(save.id, "castle", castle.id)) {
                    is ServerCallOutcome.Rejected -> {
                        _bannerMessage.value = auth.message
                        return@launch
                    }
                    is ServerCallOutcome.Verified -> serverPurchased = true
                    is ServerCallOutcome.Unavailable -> Unit
                }
            }
            val fields = if (serverPurchased) {
                mapOf("equippedCastleId" to castle.id)
            } else {
                mapOf(
                    "gold" to (save.gold - cost),
                    "equippedCastleId" to castle.id,
                    "ownedCastleIds" to nextOwned
                )
            }
            val res = repository.updateWizardFields(currentUserId, save.id, fields)
            res.onSuccess {
                worldState.equippedCastleId = castle.id
                _bannerMessage.value = if (alreadyOwned) "Moved into ${castle.name}!" else "Purchased & moved into ${castle.name}!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Castle update failed."
            }
        }
    }

    fun buyFurniture(item: FurnitureItem) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (item.isDropOnly) {
            _bannerMessage.value = item.dropSourceHint.ifBlank { "Obtained from Realm Drops!" }
            return
        }
        if (save.gold < item.goldCost) {
            _bannerMessage.value = "Need ${item.goldCost} Gold for ${item.name}!"
            return
        }
        if (save.ownedFurnitureIds.size >= 60) {
            _bannerMessage.value = "Furniture chest is full (60 items). Sell extra items first!"
            return
        }
        val nextOwned = save.ownedFurnitureIds + item.id
        val nextPlaced = if (save.placedFurnitureIds.size < 16) save.placedFurnitureIds + item.id else save.placedFurnitureIds
        viewModelScope.launch {
            var serverPurchased = false
            if (item.goldCost > 0) {
                when (val auth = serverAuthority.purchaseCatalogItem(save.id, "furniture", item.id)) {
                    is ServerCallOutcome.Rejected -> {
                        _bannerMessage.value = auth.message
                        return@launch
                    }
                    is ServerCallOutcome.Verified -> serverPurchased = true
                    is ServerCallOutcome.Unavailable -> Unit
                }
            }
            val fields = if (serverPurchased) {
                if (nextPlaced.size > save.placedFurnitureIds.size) mapOf("placedFurnitureIds" to nextPlaced) else emptyMap()
            } else {
                mapOf(
                    "gold" to (save.gold - item.goldCost),
                    "ownedFurnitureIds" to nextOwned,
                    "placedFurnitureIds" to nextPlaced
                )
            }
            if (fields.isEmpty()) {
                _bannerMessage.value = "Bought ${item.name} for your estate!"
                return@launch
            }
            repository.updateWizardFields(currentUserId, save.id, fields).onSuccess {
                worldState.placedFurnitureIds = nextPlaced
                _bannerMessage.value = "Bought ${item.name} for your estate!"
            }
        }
    }

    fun togglePlaceFurniture(furnitureId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val ownedCount = save.ownedFurnitureIds.count { it == furnitureId }
        val placedCount = save.placedFurnitureIds.count { it == furnitureId }
        val nextPlaced = save.placedFurnitureIds.toMutableList()
        val actionMsg: String
        if (placedCount >= ownedCount && placedCount > 0) {
            nextPlaced.remove(furnitureId)
            actionMsg = "Stored ${SpellCatalog.getFurniture(furnitureId).name} in inventory."
        } else if (placedCount > 0 && save.placedFurnitureIds.size >= 16) {
            nextPlaced.remove(furnitureId)
            actionMsg = "Stored ${SpellCatalog.getFurniture(furnitureId).name} in inventory."
        } else {
            if (nextPlaced.size >= 16) {
                _bannerMessage.value = "Room display limit is 16 furniture pieces. Remove one first."
                return
            }
            nextPlaced.add(furnitureId)
            actionMsg = "Placed ${SpellCatalog.getFurniture(furnitureId).name} in your Dorm!"
        }
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf("placedFurnitureIds" to nextPlaced)
            ).onSuccess {
                worldState.placedFurnitureIds = nextPlaced
                _bannerMessage.value = actionMsg
            }
        }
    }

    fun sellGear(gearId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val gear = SpellCatalog.getGear(gearId)
        if (gear.goldCost == 0 && !gear.isDropOnly) {
            _bannerMessage.value = "Starter gear cannot be sold."
            return
        }
        if (gearId == save.equippedHatId ||
            gearId == save.equippedRobeId ||
            gearId == save.equippedWandId ||
            gearId == save.equippedPetId ||
            gearId == save.equippedPinId
        ) {
            _bannerMessage.value = "Unequip ${gear.name} by equipping another item before selling."
            return
        }
        val nextOwned = save.ownedGearIds.toMutableList()
        if (!nextOwned.remove(gearId)) return
        val preservedDiscovered = (save.effectiveDiscoveredGearIds + gearId)
            .filter { it.isNotBlank() && it != "pin_none" }
            .distinct()
            .take(200)
        val gain = gear.sellValue.toLong()
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold + gain).coerceAtMost(10_000_000L),
                    "ownedGearIds" to nextOwned,
                    "discoveredGearIds" to preservedDiscovered
                )
            ).onSuccess {
                _bannerMessage.value = "Sold ${gear.name} for +$gain Gold!"
            }
        }
    }

    fun sellTreasureCard(tcId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val nextTcs = save.treasureCards.toMutableList()
        if (!nextTcs.remove(tcId)) return
        val tc = SpellCatalog.getSpell(tcId)
        val gain = tc.sellGold.toLong()
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                fields = mapOf(
                    "gold" to (save.gold + gain).coerceAtMost(10_000_000L),
                    "treasureCards" to nextTcs
                ),
                publicPatch = mapOf("featuredTcCount" to nextTcs.size.toLong())
            ).onSuccess {
                _bannerMessage.value = "Sold ${tc.name} for +$gain Gold!"
            }
        }
    }

    fun sellFurniture(furnitureId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val nextOwned = save.ownedFurnitureIds.toMutableList()
        if (!nextOwned.remove(furnitureId)) return
        val remainingCount = nextOwned.count { it == furnitureId }
        val nextPlaced = save.placedFurnitureIds.toMutableList()
        while (nextPlaced.count { it == furnitureId } > remainingCount) {
            nextPlaced.remove(furnitureId)
        }
        val item = SpellCatalog.getFurniture(furnitureId)
        val gain = item.sellValue.toLong()
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold + gain).coerceAtMost(10_000_000L),
                    "ownedFurnitureIds" to nextOwned,
                    "placedFurnitureIds" to nextPlaced
                )
            ).onSuccess {
                worldState.placedFurnitureIds = nextPlaced
                _bannerMessage.value = "Sold ${item.name} for +$gain Gold!"
            }
        }
    }

    fun sellCastle(castleId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (castleId == "castle_dorm") {
            _bannerMessage.value = "Your academy Student Dorm cannot be sold."
            return
        }
        if (castleId == save.equippedCastleId) {
            _bannerMessage.value = "Move to another Dorm/Castle before selling this estate."
            return
        }
        val nextOwned = save.ownedCastleIds.toMutableList()
        if (!nextOwned.remove(castleId)) return
        val castle = SpellCatalog.getCastle(castleId)
        val gain = castle.sellValue.toLong()
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold + gain).coerceAtMost(10_000_000L),
                    "ownedCastleIds" to nextOwned
                )
            ).onSuccess {
                _bannerMessage.value = "Sold ${castle.name} for +$gain Gold!"
            }
        }
    }

    fun restAtCommons() {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf("currentHp" to save.maxHp, "currentMana" to save.maxMana)
            ).onSuccess {
                _bannerMessage.value = "Restored full Health & Mana!"
            }
        }
    }

    fun interactWithEstateBuff(furnitureName: String, isFountain: Boolean) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        worldState.triggerEstateBuffAnim()
        val nextHp = if (isFountain) save.maxHp else (save.currentHp + (save.maxHp * 0.40f).toLong()).coerceAtMost(save.maxHp)
        val nextMana = if (isFountain) save.maxMana else (save.currentMana + (save.maxMana * 0.50f).toLong()).coerceAtMost(save.maxMana)
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf("currentHp" to nextHp, "currentMana" to nextMana)
            ).onSuccess {
                _bannerMessage.value = if (isFountain) {
                    "$furnitureName restored full Health & Mana!"
                } else {
                    "Brewed Elixir at $furnitureName (+HP & Mana restored)!"
                }
            }
        }
    }

    fun feedPetSnack() {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val petId = save.equippedPetId.ifBlank { "pet_imp" }
        val curAff = save.petAffinityFor(petId)
        if (curAff >= SpellCatalog.MAX_PET_AFFINITY) {
            _bannerMessage.value = "${SpellCatalog.getGear(petId).name} is already at 100/100 Affinity (Ready to Hatch)!"
            return
        }
        if (save.gold < SpellCatalog.PET_SNACK_GOLD_COST) {
            _bannerMessage.value = "Need ${SpellCatalog.PET_SNACK_GOLD_COST} Gold for an Arcane Pet Snack."
            return
        }
        val nextAff = (curAff + SpellCatalog.PET_SNACK_AFFINITY_GAIN).coerceAtMost(SpellCatalog.MAX_PET_AFFINITY)
        val nextMap = save.petAffinities.toMutableMap().apply { put(petId, nextAff.toLong()) }
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - SpellCatalog.PET_SNACK_GOLD_COST).coerceAtLeast(0L),
                    "petAffinities" to nextMap
                )
            ).onSuccess {
                _bannerMessage.value = "${SpellCatalog.getGear(petId).name} Affinity increased to $nextAff/100!"
            }
        }
    }

    fun craftRecipe(recipeId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val recipe = SpellCatalog.craftingRecipes.firstOrNull { it.id == recipeId } ?: return
        val output = SpellCatalog.getGear(recipe.outputGearId)
        if (save.gold < recipe.goldCost) {
            _bannerMessage.value = "Need ${recipe.goldCost} Gold to craft ${output.name}."
            return
        }
        for ((rId, needed) in recipe.reagentCosts) {
            val owned = save.reagents[rId] ?: 0L
            if (owned < needed) {
                val rName = SpellCatalog.getReagent(rId).name
                _bannerMessage.value = "Missing reagents: need ${needed}x $rName (have $owned)."
                return
            }
        }
        val nextReagents = save.reagents.toMutableMap()
        recipe.reagentCosts.forEach { (rId, needed) ->
            nextReagents[rId] = ((nextReagents[rId] ?: 0L) - needed).coerceAtLeast(0L)
        }
        val nextGear = save.ownedGearIds.toMutableList().apply {
            if (!contains(output.id)) add(0, output.id)
        }.distinct().take(150)
        val nextDiscovered = (save.effectiveDiscoveredGearIds + output.id)
            .filter { it.isNotBlank() && it != "pin_none" }
            .distinct()
            .take(200)
        val nextBadges = save.unlockedBadgeIds.toMutableList()
        var nextEquippedBadge = save.equippedBadgeId
        if (output.id.startsWith("pin_sovereign") && !nextBadges.contains("badge_sovereign_crafter") && nextBadges.size < 30) {
            nextBadges.add("badge_sovereign_crafter")
            if (nextEquippedBadge.isBlank()) nextEquippedBadge = "badge_sovereign_crafter"
        }
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - recipe.goldCost).coerceAtLeast(0L),
                    "reagents" to nextReagents,
                    "ownedGearIds" to nextGear,
                    "discoveredGearIds" to nextDiscovered,
                    "unlockedBadgeIds" to nextBadges,
                    "equippedBadgeId" to nextEquippedBadge
                )
            ).onSuccess {
                _bannerMessage.value = "Crafted ${output.name}!"
            }
        }
    }

    fun equipCosmeticBadge(badgeId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        if (badgeId.isNotBlank() && !save.unlockedBadgeIds.contains(badgeId)) return
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf("equippedBadgeId" to badgeId)
            ).onSuccess {
                val label = SpellCatalog.getBadge(badgeId)?.title ?: "None"
                _bannerMessage.value = "Equipped Badge: $label"
            }
        }
    }

    private data class ComputedStats(val maxHp: Long, val maxMana: Long, val pp: Long, val acc: Long)

    private fun recomputeWizardStats(
        save: WizardSave,
        hatId: String,
        robeId: String,
        wandId: String,
        petId: String,
        pinId: String
    ): ComputedStats {
        val rawPin = SpellCatalog.getGear(pinId)
        val effectivePin = if (SpellCatalog.isSameSchoolPinRestricted(rawPin, save.magicSchool)) {
            SpellCatalog.getGear("pin_none")
        } else rawPin
        val items = listOf(
            SpellCatalog.getGear(hatId),
            SpellCatalog.getGear(robeId),
            SpellCatalog.getGear(wandId),
            SpellCatalog.getGear(petId),
            effectivePin
        )
        val hatchedTrait = save.hatchedTraitFor(petId)
        val hatchedHp = if (hatchedTrait?.statBonusType == SpellCatalog.PetStatModType.MAX_HP.key) hatchedTrait.statBonusValue.toLong() else 0L
        val hatchedPp = if (hatchedTrait?.statBonusType == SpellCatalog.PetStatModType.POWER_PIP.key) hatchedTrait.statBonusValue.toLong() else 0L
        val hatchedAcc = if (hatchedTrait?.statBonusType == SpellCatalog.PetStatModType.ACCURACY.key) hatchedTrait.statBonusValue else 0

        val levelBonusHp = (save.level - 1L) * 65L
        val maxHp = (save.magicSchool.baseHp + levelBonusHp + items.sumOf { it.hpBonus } + hatchedHp).coerceIn(100L, 25000L)
        val maxMana = (30L + (save.level - 1L) * 10L + items.sumOf { it.manaBonus }).coerceIn(20L, 2000L)
        val pp = (5L + (save.level - 1L) * 4L + items.sumOf { it.powerPipBonus } + hatchedPp).coerceIn(0L, 100L)
        val acc = (items.sumOf { it.accuracyBonus } + hatchedAcc).coerceIn(0, 100).toLong()
        return ComputedStats(maxHp, maxMana, pp, acc)
    }

    override fun onCleared() {
        presenceHeartbeatJob?.cancel()
        deletionMonitorJob?.cancel()
        resetDuelRuntimeTracking()
        super.onCleared()
    }

    companion object {
        private const val TAG = "WizardVM"

        fun spellTuitionCost(wizard: WizardSave, spell: SpellDef): Int {
            return if (spell.school == wizard.magicSchool) {
                (spell.tuitionCost / 2).coerceAtLeast(35)
            } else {
                spell.tuitionCost
            }
        }
    }
}
