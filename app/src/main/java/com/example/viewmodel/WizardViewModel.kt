package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.combat.CombatEngine
import com.example.combat.CastFxEvent
import com.example.combat.DuelPhase
import com.example.combat.DuelState
import com.example.combat.TeammateUiState
import com.example.data.CoopBattleRepository
import com.example.data.WizardRepository
import com.example.model.AccountSettings
import com.example.model.CastleItem
import com.example.model.CoopDuelBattle
import com.example.model.EnemyTemplate
import com.example.model.FurnitureItem
import com.example.model.GearItem
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.WizardAppearance
import com.example.model.WizardAppearanceCatalog
import com.example.model.WizardSave
import com.example.model.WorldData
import com.example.world3d.DuelAvatarRenderInfo
import com.example.world3d.WorldGameState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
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

    private val reloadTrigger = MutableSharedFlow<Unit>(replay = 1).apply { tryEmit(Unit) }

    private val _selectedWizardId = MutableStateFlow<String?>(null)
    val selectedWizardId: StateFlow<String?> = _selectedWizardId.asStateFlow()

    private val _isInWizardSelect = MutableStateFlow(true)
    val isInWizardSelect: StateFlow<Boolean> = _isInWizardSelect.asStateFlow()

    private val _isCreatingWizard = MutableStateFlow(false)
    val isCreatingWizard: StateFlow<Boolean> = _isCreatingWizard.asStateFlow()

    private var deletionTriggered = false
    private var pendingVictoryJob: Job? = null
    private var coopCreateJob: Job? = null
    private var coopObserverJob: Job? = null
    private var coopAnimationJob: Job? = null
    private var coopTurnTimerJob: Job? = null
    private var activeTimerBattleId: String? = null
    private var activeTimerRound: Long = -1L
    private var coopResolvingRound: Long = -1L
    private var coopSyncEnabled: Boolean = false
    private var lastHandledRoundSeq: Long = 0L
    private var lastResolvedHostRound: Long = 0L
    private var pendingLocalCastIndex: Int? = null
    private var latestCoopBattle: CoopDuelBattle? = null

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
                    worldState.playerSchool = active.magicSchool
                    worldState.playerAppearance = active.appearance
                    worldState.equippedPetId = active.equippedPetId
                    worldState.equippedCastleId = active.equippedCastleId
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
                if (sched != null) {
                    val remaining = sched - System.currentTimeMillis()
                    if (remaining <= 0L && !deletionTriggered) {
                        deletionTriggered = true
                        executeExpiredDeletionNow()
                    }
                } else {
                    deletionTriggered = false
                }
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
        worldState.teleportToZone(SpiralZone.WIZARD_COMMONS, 0f, 2f)
        viewModelScope.launch {
            repository.selectActiveWizard(currentUserId, wizard)
        }
    }

    fun enterWizardSelect() {
        exitDuel(fled = _activeDuel.value?.phase != DuelPhase.VICTORY && _activeDuel.value != null)
        _isCreatingWizard.value = false
        _isInWizardSelect.value = true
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
        newAccountDeletionCode: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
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
                worldState.teleportToZone(SpiralZone.WIZARD_COMMONS, 0f, 2f)
                _bannerMessage.value = "Created Wizard $name (${school.displayName})!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Could not create wizard."
            }
        }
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
                _bannerMessage.value = "Full data deletion scheduled in 24 hours. You can cancel anytime before then."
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
                _bannerMessage.value = "Scheduled full data deletion cancelled."
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Unable to cancel deletion."
            }
        }
    }

    fun executeExpiredDeletionNow() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.executeExpiredAccountDeletion(currentUserId)
            _isBusy.value = false
            res.onSuccess {
                _selectedWizardId.value = null
                _activeDuel.value = null
                _isCreatingWizard.value = false
                _isInWizardSelect.value = true
                _bannerMessage.value = "24-hour full data deletion completed. All wizard data has been erased."
            }.onFailure { err ->
                deletionTriggered = false
                _bannerMessage.value = err.localizedMessage ?: "Could not finalize scheduled deletion."
            }
        }
    }

    // === APPEARANCE & WORLD ===

    fun updateAppearance(appearance: WizardAppearance) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateWizardFields(
                userId = currentUserId,
                wizardId = save.id,
                fields = mapOf(
                    "skinToneIndex" to appearance.skinToneIndex.coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex).toLong(),
                    "hairStyleIndex" to appearance.hairStyleIndex.coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex).toLong(),
                    "hairColorIndex" to appearance.hairColorIndex.coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex).toLong(),
                    "hatStyleIndex" to appearance.hatStyleIndex.coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex).toLong(),
                    "robeTrimColorIndex" to appearance.robeTrimColorIndex.coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex).toLong()
                )
            )
            _isBusy.value = false
            res.onSuccess {
                worldState.playerAppearance = appearance
                _bannerMessage.value = "Wizard appearance updated!"
            }.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Failed to update appearance."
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

    fun onZoneChanged(zone: SpiralZone) {
        viewModelScope.launch {
            repository.updatePublicStatus(
                currentUserId,
                statusText = "Exploring ${zone.displayName}",
                currentZone = zone.displayName
            )
        }
    }

    // === COMBAT (1-4 PLAYER CO-OP + POST-ANIMATION VICTORY/DEFEAT) ===

    fun startDuel(enemyTemplate: EnemyTemplate) {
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

        val battleId = "battle_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val duel = CombatEngine.startDuel(
            wizard = save,
            enemyTemplate = enemyTemplate,
            hat = hat,
            robe = robe,
            wand = wand,
            pet = pet,
            pin = pin,
            powerPipChance = save.powerPipChance.toInt(),
            battleId = battleId
        )

        resetDuelRuntimeTracking()
        worldState.duelEnemyId = enemyTemplate.id
        worldState.duelEnemySchool = enemyTemplate.school
        worldState.duelEnemyIsBoss = enemyTemplate.isBoss
        worldState.duelTeammates = listOf(
            DuelAvatarRenderInfo(
                userId = save.userId,
                school = save.magicSchool,
                appearance = save.appearance,
                slotIndex = 0,
                isAlive = true
            )
        )
        worldState.clearDuelAnim()
        worldState.duelMode = true
        _activeDuel.value = duel

        coopCreateJob = viewModelScope.launch {
            val res = coopRepository.createBattle(
                battleId = battleId,
                host = save,
                zone = worldState.zone,
                hostCombatant = duel.player,
                enemy = enemyTemplate
            )
            if (res.isSuccess) {
                coopSyncEnabled = true
                attachCoopBattleObserver(battleId, enemyTemplate)
            } else {
                coopSyncEnabled = false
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
        if (battle.participantIds.size >= 4 || !battle.joinable) {
            _bannerMessage.value = "This battle is already full (4/4 wizards)."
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
            spellIds = listOf("dark_sprite", "ghoul")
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

                val deck = save.deckSpellIds.map { SpellCatalog.getSpell(it) }.shuffled()
                val initialHand = deck.take(7)
                val remainingDraw = deck.drop(7)
                val tcDeck = save.treasureCards.map { SpellCatalog.getSpell(it) }.shuffled()

                val teammatesUi = joined.orderedPlayers.map { slot ->
                    TeammateUiState(
                        userId = slot.userId,
                        combatant = slot.toCombatantState(),
                        appearance = slot.appearance,
                        slotIndex = slot.slotIndex,
                        hasSubmittedAction = joined.pendingActions[slot.userId]?.round == joined.round
                    )
                }

                worldState.duelEnemyId = enemyTemplate.id
                worldState.duelEnemySchool = enemyTemplate.school
                worldState.duelEnemyIsBoss = enemyTemplate.isBoss
                worldState.duelTeammates = teammatesUi.map {
                    DuelAvatarRenderInfo(
                        userId = it.userId,
                        school = it.combatant.school,
                        appearance = it.appearance,
                        slotIndex = it.slotIndex,
                        isAlive = it.combatant.isAlive
                    )
                }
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
                    enemies = listOf(joined.toEnemyCombatant()),
                    enemyTemplate = enemyTemplate,
                    drawPile = remainingDraw,
                    hand = initialHand,
                    treasureDeck = tcDeck,
                    combatLog = joined.combatLog.ifEmpty { listOf("Joined ${joined.hostName}'s duel vs ${enemyTemplate.name}!") },
                    waitingSummary = buildWaitingSummary(joined)
                )
                syncCoopTurnTimer(joined)
                attachCoopBattleObserver(joined.id, enemyTemplate)
                _bannerMessage.value = "Joined ${joined.hostName}'s Duel Circle (${joined.participantIds.size}/4)!"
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
        activeTimerBattleId = null
        activeTimerRound = -1L
        coopResolvingRound = -1L
        coopSyncEnabled = false
        lastHandledRoundSeq = 0L
        lastResolvedHostRound = 0L
        pendingLocalCastIndex = null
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
                        stopCoopTurnTimer()
                        _bannerMessage.value = "Duel Circle closed."
                        return@collect
                    }

                    // If a new round resolved remotely/by host, animate every event sequentially first
                    if (battle.lastRoundSeq > lastHandledRoundSeq && battle.lastRoundEvents.isNotEmpty()) {
                        lastHandledRoundSeq = battle.lastRoundSeq
                        playCoopRoundEventsAndSyncState(battle)
                        return@collect
                    } else if (battle.lastRoundSeq > lastHandledRoundSeq) {
                        lastHandledRoundSeq = battle.lastRoundSeq
                        pendingLocalCastIndex = null
                    }

                    // Don't interrupt ongoing cast animations while teammates join or lock moves
                    if (coopAnimationJob?.isActive == true) {
                        worldState.duelTeammates = battle.orderedPlayers.map { slot ->
                            DuelAvatarRenderInfo(
                                userId = slot.userId,
                                school = slot.magicSchool,
                                appearance = slot.appearance,
                                slotIndex = slot.slotIndex,
                                isAlive = slot.hp > 0
                            )
                        }
                        return@collect
                    }

                    syncActivePlanningStateFromBattle(battle)
                    syncCoopTurnTimer(battle)

                    // Host auto-resolves as soon as every living active wizard has locked their move
                    if (battle.status == "active" &&
                        battle.hostId == currentUserId &&
                        battle.round > lastResolvedHostRound &&
                        battle.round != coopResolvingRound
                    ) {
                        val living = battle.orderedPlayers.filter { it.hp > 0L }
                        val allLocked = living.isNotEmpty() && living.all {
                            battle.pendingActions[it.userId]?.round == battle.round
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

    private fun stopCoopTurnTimer() {
        coopTurnTimerJob?.cancel()
        coopTurnTimerJob = null
        activeTimerBattleId = null
        activeTimerRound = -1L
        val cur = _activeDuel.value
        if (cur != null && cur.turnSecondsRemaining != null) {
            _activeDuel.value = cur.copy(turnSecondsRemaining = null)
        }
    }

    private fun syncCoopTurnTimer(battle: CoopDuelBattle) {
        val activeSlots = battle.orderedPlayers
        val hasTeammates = activeSlots.count { it.userId != currentUserId } >= 1
        val curDuel = _activeDuel.value
        if (battle.status != "active" ||
            !hasTeammates ||
            coopAnimationJob?.isActive == true ||
            curDuel == null ||
            (curDuel.phase != DuelPhase.PLANNING && curDuel.phase != DuelPhase.WAITING_TEAMMATES)
        ) {
            stopCoopTurnTimer()
            return
        }

        if (activeTimerBattleId == battle.id &&
            activeTimerRound == battle.round &&
            coopTurnTimerJob?.isActive == true
        ) {
            return
        }

        coopTurnTimerJob?.cancel()
        activeTimerBattleId = battle.id
        activeTimerRound = battle.round

        val battleId = battle.id
        val targetRound = battle.round
        coopTurnTimerJob = viewModelScope.launch {
            var remaining = 30
            while (remaining > 0) {
                val d = _activeDuel.value ?: return@launch
                val liveBattle = latestCoopBattle
                val stillHasTeammates = (liveBattle?.orderedPlayers?.count { it.userId != currentUserId }
                    ?: d.teammates.count { it.userId != currentUserId }) >= 1
                if (d.battleId != battleId ||
                    d.round.toLong() != targetRound ||
                    !stillHasTeammates ||
                    (d.phase != DuelPhase.PLANNING && d.phase != DuelPhase.WAITING_TEAMMATES)
                ) {
                    if (d.turnSecondsRemaining != null) {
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

            val d = _activeDuel.value ?: return@launch
            if (d.battleId != battleId || d.round.toLong() != targetRound) return@launch
            if (d.phase != DuelPhase.PLANNING && d.phase != DuelPhase.WAITING_TEAMMATES) return@launch
            handleCoopTurnTimeout(battleId, targetRound)
        }
    }

    private suspend fun handleCoopTurnTimeout(battleId: String, targetRound: Long) {
        val battle = latestCoopBattle ?: return
        if (battle.id != battleId || battle.round != targetRound || battle.status != "active") return
        if (battle.orderedPlayers.count { it.userId != currentUserId } < 1) return

        val mySlot = battle.players[currentUserId]
        val myAlreadySubmitted = battle.pendingActions[currentUserId]?.round == targetRound
        if (mySlot != null && mySlot.hp > 0L && !myAlreadySubmitted) {
            pendingLocalCastIndex = null
            _activeDuel.value = _activeDuel.value?.copy(
                phase = DuelPhase.ANIMATING,
                selectedHandIndex = null,
                discardMode = false,
                waitingSummary = "30s turn limit reached — forced Pass!",
                turnSecondsRemaining = null
            )
            coopRepository.submitAction(
                battleId = battleId,
                round = targetRound,
                type = "pass",
                spellId = "",
                targetEnemyIndex = 0
            )
        } else {
            _activeDuel.value = _activeDuel.value?.copy(
                phase = DuelPhase.ANIMATING,
                waitingSummary = "30s turn limit reached — resolving round...",
                turnSecondsRemaining = null
            )
        }

        val template = _activeDuel.value?.enemyTemplate ?: return
        repeat(3) { attempt ->
            val latest = latestCoopBattle ?: battle
            if (latest.id != battleId || latest.status != "active" || latest.round != targetRound) {
                return
            }
            val updates = CombatEngine.resolveCoopRound(latest, template, timedOutForcedPass = true)
            val publishRes = coopRepository.publishResolvedRound(
                battleId = battleId,
                expectedRound = targetRound,
                updates = updates
            )
            if (publishRes.isSuccess) {
                if (latest.hostId == currentUserId) {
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
                return
            }
            if (attempt < 2) delay(1500L)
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

        val teammatesUi = battle.orderedPlayers.map { slot ->
            TeammateUiState(
                userId = slot.userId,
                combatant = slot.toCombatantState(),
                appearance = slot.appearance,
                slotIndex = slot.slotIndex,
                hasSubmittedAction = battle.pendingActions[slot.userId]?.round == battle.round
            )
        }
        worldState.duelTeammates = teammatesUi.map {
            DuelAvatarRenderInfo(
                userId = it.userId,
                school = it.combatant.school,
                appearance = it.appearance,
                slotIndex = it.slotIndex,
                isAlive = it.combatant.isAlive
            )
        }

        val mySlot = battle.players[currentUserId]?.toCombatantState() ?: current.player
        val nextPhase = computeCoopPhase(battle, current.phase)
        val hasTeammates = battle.orderedPlayers.count { it.userId != currentUserId } >= 1

        _activeDuel.value = current.copy(
            hostId = battle.hostId,
            round = battle.round.toInt(),
            phase = nextPhase,
            player = mySlot,
            teammates = teammatesUi,
            enemies = listOf(battle.toEnemyCombatant()),
            combatLog = battle.combatLog.ifEmpty { current.combatLog },
            waitingSummary = buildWaitingSummary(battle),
            turnSecondsRemaining = if (hasTeammates && (nextPhase == DuelPhase.PLANNING || nextPhase == DuelPhase.WAITING_TEAMMATES)) {
                current.turnSecondsRemaining
            } else null
        )
    }

    private fun playCoopRoundEventsAndSyncState(battle: CoopDuelBattle) {
        stopCoopTurnTimer()
        coopAnimationJob?.cancel()
        coopAnimationJob = viewModelScope.launch {
            val baseDuel = _activeDuel.value ?: return@launch

            // Consume the card we locked this round into discardPile
            val castIdx = pendingLocalCastIndex
            pendingLocalCastIndex = null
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
                waitingSummary = null
            )
            _activeDuel.value = current

            // Step through each cast/enemy animation sequentially before revealing round outcome
            for (ev in battle.lastRoundEvents) {
                val fx = CastFxEvent(
                    fromPlayer = ev.fromPlayer,
                    casterUid = ev.casterUid,
                    casterSlot = ev.casterSlot,
                    targetSlot = ev.targetSlot,
                    school = ev.magicSchool,
                    spellName = ev.spellName,
                    spellKind = ev.kindEnum,
                    fizzled = ev.fizzled,
                    amount = ev.amount,
                    isHeal = ev.isHeal,
                    summaryText = ev.summaryText
                )

                val stepEnemies = current.enemies.mapIndexed { idx, en ->
                    if (idx == 0) en.copy(hp = ev.enemyHpAfter.coerceAtLeast(0)) else en
                }
                val stepTeammates = current.teammates.map { tm ->
                    val hpAfter = ev.playerHpsAfter[tm.userId] ?: tm.combatant.hp
                    tm.copy(combatant = tm.combatant.copy(hp = hpAfter.coerceAtLeast(0)))
                }
                val stepMyHp = ev.playerHpsAfter[currentUserId] ?: current.player.hp

                worldState.duelTeammates = stepTeammates.map {
                    DuelAvatarRenderInfo(
                        userId = it.userId,
                        school = it.combatant.school,
                        appearance = it.appearance,
                        slotIndex = it.slotIndex,
                        isAlive = it.combatant.isAlive
                    )
                }

                current = current.copy(
                    phase = DuelPhase.ANIMATING,
                    player = current.player.copy(hp = stepMyHp.coerceAtLeast(0)),
                    teammates = stepTeammates,
                    enemies = stepEnemies,
                    lastFx = fx,
                    combatLog = (listOf(ev.summaryText) + current.combatLog).take(12)
                )
                _activeDuel.value = current

                worldState.triggerDuelCast(
                    fromPlayer = ev.fromPlayer,
                    school = ev.magicSchool,
                    spellKind = ev.kindEnum,
                    fizzled = ev.fizzled,
                    amount = ev.amount,
                    isHeal = ev.isHeal,
                    casterSlot = ev.casterSlot,
                    targetSlot = ev.targetSlot
                )
                awaitBattleAnimationFinish(ev.fizzled)
            }

            // All round animations have finished! Now apply final round state or reveal Victory/Defeat
            val latest = latestCoopBattle?.takeIf { it.lastRoundSeq >= battle.lastRoundSeq } ?: battle
            val finalTeammates = latest.orderedPlayers.map { slot ->
                TeammateUiState(
                    userId = slot.userId,
                    combatant = slot.toCombatantState(),
                    appearance = slot.appearance,
                    slotIndex = slot.slotIndex,
                    hasSubmittedAction = latest.pendingActions[slot.userId]?.round == latest.round
                )
            }
            worldState.duelTeammates = finalTeammates.map {
                DuelAvatarRenderInfo(
                    userId = it.userId,
                    school = it.combatant.school,
                    appearance = it.appearance,
                    slotIndex = it.slotIndex,
                    isAlive = it.combatant.isAlive
                )
            }
            val finalMyPlayer = latest.players[currentUserId]?.toCombatantState() ?: current.player
            val finalEnemies = listOf(latest.toEnemyCombatant())

            when (latest.status) {
                "victory" -> {
                    val victoryState = current.copy(
                        hostId = latest.hostId,
                        round = latest.round.toInt(),
                        phase = DuelPhase.VICTORY,
                        player = finalMyPlayer,
                        teammates = finalTeammates,
                        enemies = finalEnemies,
                        combatLog = latest.combatLog.ifEmpty { current.combatLog },
                        xpReward = latest.xpReward.toInt(),
                        goldReward = latest.goldReward.toInt(),
                        tcRewardId = latest.tcRewardId,
                        gearDropId = latest.gearDropId,
                        furnitureDropId = latest.furnitureDropId,
                        castleDropId = latest.castleDropId
                    )
                    pendingVictoryJob = viewModelScope.launch {
                        handleDuelVictory(victoryState)
                        coopRepository.markRewardsClaimed(latest.id)
                    }
                    _activeDuel.value = victoryState
                }
                "defeat" -> {
                    _activeDuel.value = current.copy(
                        hostId = latest.hostId,
                        round = latest.round.toInt(),
                        phase = DuelPhase.DEFEAT,
                        player = finalMyPlayer,
                        teammates = finalTeammates,
                        enemies = finalEnemies,
                        combatLog = latest.combatLog.ifEmpty { current.combatLog }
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
                    _activeDuel.value = current.copy(
                        hostId = latest.hostId,
                        round = latest.round.toInt(),
                        phase = nextPhase,
                        player = finalMyPlayer,
                        teammates = finalTeammates,
                        enemies = finalEnemies,
                        drawPile = draw,
                        hand = refilledHand,
                        discardPile = discard,
                        selectedHandIndex = null,
                        discardMode = false,
                        combatLog = latest.combatLog.ifEmpty { current.combatLog },
                        waitingSummary = buildWaitingSummary(latest),
                        turnSecondsRemaining = null
                    )
                    syncCoopTurnTimer(latest)
                }
            }
        }
    }

    private suspend fun awaitBattleAnimationFinish(isFizzled: Boolean) {
        val minDurationMs = if (isFizzled) 1050L else 1850L
        val maxWaitMs = 2300L
        val startMs = System.currentTimeMillis()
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
            executeTurnWithCard(index)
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
        executeTurnWithCard(idx, targetEnemyIndex)
    }

    fun passDuelTurn() {
        val duel = _activeDuel.value ?: return
        if (duel.phase != DuelPhase.PLANNING) return
        executeTurnWithCard(null)
    }

    private fun executeTurnWithCard(handIndex: Int?, targetEnemyIndex: Int = 0) {
        val initial = _activeDuel.value ?: return
        if (initial.phase != DuelPhase.PLANNING) return

        viewModelScope.launch {
            coopCreateJob?.join()
            val battleId = initial.battleId
            if (battleId != null && coopSyncEnabled) {
                val chosenCard = handIndex?.let { initial.hand.getOrNull(it) }
                pendingLocalCastIndex = handIndex
                val liveBattle = latestCoopBattle
                val hasPendingTeammates = if (liveBattle != null && liveBattle.id == battleId) {
                    val activeSlots = liveBattle.orderedPlayers
                    activeSlots.count { it.userId != currentUserId } >= 1 &&
                        activeSlots.any { slot ->
                            slot.userId != currentUserId &&
                                slot.hp > 0L &&
                                liveBattle.pendingActions[slot.userId]?.round != liveBattle.round
                        }
                } else {
                    initial.teammates.any {
                        it.userId != currentUserId && it.combatant.isAlive && !it.hasSubmittedAction
                    }
                }
                val waitPhase = if (hasPendingTeammates) DuelPhase.WAITING_TEAMMATES else DuelPhase.ANIMATING
                _activeDuel.value = initial.copy(
                    phase = waitPhase,
                    selectedHandIndex = null,
                    discardMode = false,
                    waitingSummary = if (hasPendingTeammates) {
                        "Locked ${chosenCard?.name ?: "Pass"} • Waiting for teammates..."
                    } else null
                )
                val res = coopRepository.submitAction(
                    battleId = battleId,
                    round = initial.round.toLong(),
                    type = if (chosenCard != null) "cast" else "pass",
                    spellId = chosenCard?.id ?: "",
                    targetEnemyIndex = targetEnemyIndex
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
        targetEnemyIndex: Int
    ) {
        var current = initial.copy(phase = DuelPhase.ANIMATING, selectedHandIndex = null, discardMode = false)
        _activeDuel.value = current
        var pendingTerminalState: DuelState? = null

        if (handIndex != null) {
            val (afterPlayer, pFx) = CombatEngine.resolvePlayerCast(current, handIndex, targetEnemyIndex)
            if (afterPlayer.phase == DuelPhase.VICTORY || afterPlayer.phase == DuelPhase.DEFEAT) {
                pendingTerminalState = afterPlayer
                current = afterPlayer.copy(phase = DuelPhase.ANIMATING)
            } else {
                current = afterPlayer
            }
            worldState.triggerDuelCast(
                fromPlayer = true,
                school = pFx.school,
                spellKind = pFx.spellKind,
                fizzled = pFx.fizzled,
                amount = pFx.amount,
                isHeal = pFx.isHeal,
                casterSlot = 0,
                targetSlot = 0
            )
            _activeDuel.value = current
            awaitBattleAnimationFinish(pFx.fizzled)
        } else {
            current = current.copy(
                combatLog = (listOf("${current.player.name} passed to save Pips.") + current.combatLog).take(12)
            )
            _activeDuel.value = current
            delay(350L)
        }

        val terminalVictory = pendingTerminalState
        if (terminalVictory?.phase == DuelPhase.VICTORY) {
            pendingVictoryJob = viewModelScope.launch { handleDuelVictory(terminalVictory) }
            _activeDuel.value = terminalVictory
            return
        }

        val (afterEnemy, eFx) = CombatEngine.resolveEnemyTurnClean(current)
        if (afterEnemy.phase == DuelPhase.DEFEAT || afterEnemy.phase == DuelPhase.VICTORY) {
            pendingTerminalState = afterEnemy
            current = afterEnemy.copy(phase = DuelPhase.ANIMATING)
        } else {
            current = afterEnemy
        }
        if (eFx != null) {
            worldState.triggerDuelCast(
                fromPlayer = false,
                school = eFx.school,
                spellKind = eFx.spellKind,
                fizzled = eFx.fizzled,
                amount = eFx.amount,
                isHeal = eFx.isHeal,
                casterSlot = 0,
                targetSlot = 0
            )
            _activeDuel.value = current
            awaitBattleAnimationFinish(eFx.fizzled)
        } else {
            _activeDuel.value = current
        }

        val terminalDefeat = pendingTerminalState
        if (terminalDefeat?.phase == DuelPhase.DEFEAT) {
            _activeDuel.value = terminalDefeat
            handleDuelDefeat()
            return
        }

        val save = (wizardState.value as? UiState.Success)?.data
        val ppChance = save?.powerPipChance?.toInt() ?: 10
        val nextRoundState = CombatEngine.advanceNextRound(current, ppChance)
        _activeDuel.value = nextRoundState
        if (nextRoundState.phase == DuelPhase.VICTORY) {
            pendingVictoryJob = viewModelScope.launch { handleDuelVictory(nextRoundState) }
        } else if (nextRoundState.phase == DuelPhase.DEFEAT) {
            handleDuelDefeat()
        }
    }

    private suspend fun handleDuelVictory(duel: DuelState) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val earnedXp = duel.xpReward
        val earnedGold = duel.goldReward
        val tcDrop = duel.tcRewardId

        var newXp = save.xp + earnedXp
        var newLevel = save.level
        var newMaxHp = save.maxHp
        var newMaxMana = save.maxMana
        var newPpChance = save.powerPipChance
        val nextLearned = save.learnedSpellIds.toMutableList()

        val unlockedSpellNames = mutableListOf<String>()
        while (newXp >= newLevel * 180L && newLevel < 100L) {
            newXp -= newLevel * 180L
            newLevel += 1L
            newMaxHp += 65L
            newMaxMana += 10L
            if (newPpChance < 75L) newPpChance += 4L
            SpellCatalog.allSpells
                .filter { !it.isTreasureCard && it.school == save.magicSchool && it.unlockLevel <= newLevel.toInt() }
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
        var questBonusGold = 0L
        var questBonusXp = 0L
        val bannerParts = mutableListOf<String>()

        SpellCatalog.quests.forEach { q ->
            if (q.requiredEnemyId == duel.enemyTemplate.id && !nextQuests.contains(q.id) && nextQuests.size < 50) {
                nextQuests.add(q.id)
                questBonusGold += q.rewardGold
                questBonusXp += q.rewardXp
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

        if (unlockedSpellNames.isNotEmpty()) {
            bannerParts.add("New spell learned: ${unlockedSpellNames.joinToString(", ")}")
        }
        if (bannerParts.isNotEmpty()) {
            _bannerMessage.value = bannerParts.joinToString(" • ") + "!"
        }

        val boundedMaxHp = newMaxHp.coerceIn(100L, 25_000L)
        val boundedMaxMana = newMaxMana.coerceIn(20L, 2_000L)
        val boundedPp = newPpChance.coerceIn(0L, 100L)
        val finalHp = (duel.player.hp.toLong().coerceAtLeast(80L)).coerceAtMost(boundedMaxHp)
        val finalMana = (save.currentMana - 6L).coerceIn(15L, boundedMaxMana)

        repository.updateWizardFields(
            userId = currentUserId,
            wizardId = save.id,
            fields = mapOf(
                "level" to newLevel,
                "xp" to (newXp + questBonusXp).coerceAtMost(10_000_000L),
                "gold" to (save.gold + earnedGold + questBonusGold).coerceAtMost(10_000_000L),
                "maxHp" to boundedMaxHp,
                "currentHp" to finalHp,
                "maxMana" to boundedMaxMana,
                "currentMana" to finalMana,
                "powerPipChance" to boundedPp,
                "wins" to (save.wins + 1L),
                "learnedSpellIds" to nextLearned,
                "treasureCards" to nextTreasure,
                "completedQuestIds" to nextQuests,
                "ownedGearIds" to nextOwnedGear.distinct().take(150),
                "ownedFurnitureIds" to nextFurniture.take(60),
                "ownedCastleIds" to nextCastles.distinct().take(20)
            ),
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
        worldState.clearDuelAnim()
        worldState.duelMode = false
        _activeDuel.value = null

        if (shouldLeaveRemote && battleId != null) {
            viewModelScope.launch {
                coopRepository.leaveOrCancelBattle(battleId, save?.wizardName ?: "Wizard")
            }
        }
        if (fled && save != null) {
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
        if (spell.isTreasureCard) return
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
            val nextHat = (if (gear.slot == GearSlot.HAT) gear.id else save.equippedHatId).ifBlank { "hat_apprentice" }
            val nextRobe = (if (gear.slot == GearSlot.ROBE) gear.id else save.equippedRobeId).ifBlank { "robe_apprentice" }
            val nextWand = (if (gear.slot == GearSlot.WAND) gear.id else save.equippedWandId).ifBlank { "wand_ember" }
            val nextPet = (if (gear.slot == GearSlot.PET) gear.id else save.equippedPetId).ifBlank { "pet_imp" }
            val nextPin = (if (gear.slot == GearSlot.PIN) gear.id else save.equippedPinId).ifBlank { "pin_none" }
            val nextOwned = (listOf(gear.id) + ownedSet).distinct().take(150)

            val stats = recomputeWizardStats(save, nextHat, nextRobe, nextWand, nextPet, nextPin)

            val res = repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - cost).coerceIn(0L, 10_000_000L),
                    "equippedHatId" to nextHat,
                    "equippedRobeId" to nextRobe,
                    "equippedWandId" to nextWand,
                    "equippedPetId" to nextPet,
                    "equippedPinId" to nextPin,
                    "ownedGearIds" to nextOwned,
                    "maxHp" to stats.maxHp,
                    "currentHp" to stats.maxHp,
                    "maxMana" to stats.maxMana,
                    "currentMana" to stats.maxMana,
                    "powerPipChance" to stats.pp,
                    "accuracyBonus" to stats.acc
                )
            )
            res.onSuccess {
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
            val res = repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - cost),
                    "equippedCastleId" to castle.id,
                    "ownedCastleIds" to nextOwned
                )
            )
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
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - item.goldCost),
                    "ownedFurnitureIds" to nextOwned,
                    "placedFurnitureIds" to nextPlaced
                )
            ).onSuccess {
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
        val gain = gear.sellValue.toLong()
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold + gain).coerceAtMost(10_000_000L),
                    "ownedGearIds" to nextOwned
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

    private data class ComputedStats(val maxHp: Long, val maxMana: Long, val pp: Long, val acc: Long)

    private fun recomputeWizardStats(
        save: WizardSave,
        hatId: String,
        robeId: String,
        wandId: String,
        petId: String,
        pinId: String
    ): ComputedStats {
        val items = listOf(
            SpellCatalog.getGear(hatId),
            SpellCatalog.getGear(robeId),
            SpellCatalog.getGear(wandId),
            SpellCatalog.getGear(petId),
            SpellCatalog.getGear(pinId)
        )
        val levelBonusHp = (save.level - 1L) * 65L
        val maxHp = (save.magicSchool.baseHp + levelBonusHp + items.sumOf { it.hpBonus }).coerceIn(100L, 25000L)
        val maxMana = (30L + (save.level - 1L) * 10L + items.sumOf { it.manaBonus }).coerceIn(20L, 2000L)
        val pp = (5L + (save.level - 1L) * 4L + items.sumOf { it.powerPipBonus }).coerceIn(0L, 100L)
        val acc = items.sumOf { it.accuracyBonus }.coerceIn(0, 100).toLong()
        return ComputedStats(maxHp, maxMana, pp, acc)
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
