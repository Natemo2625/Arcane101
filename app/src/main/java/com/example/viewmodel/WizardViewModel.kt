package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.combat.CombatEngine
import com.example.combat.DuelPhase
import com.example.combat.DuelState
import com.example.data.WizardRepository
import com.example.model.AccountSettings
import com.example.model.CastleItem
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
import com.example.world3d.WorldGameState
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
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

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class WizardViewModel(
    private val repository: WizardRepository,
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
        worldState.clearDuelAnim()
        worldState.duelMode = false
        _activeDuel.value = null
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

    // === COMBAT ===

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

        val duel = CombatEngine.startDuel(
            wizard = save,
            enemyTemplate = enemyTemplate,
            hat = hat,
            robe = robe,
            wand = wand,
            pet = pet,
            pin = pin,
            powerPipChance = save.powerPipChance.toInt()
        )
        worldState.duelEnemyId = enemyTemplate.id
        worldState.duelEnemySchool = enemyTemplate.school
        worldState.duelEnemyIsBoss = enemyTemplate.isBoss
        worldState.clearDuelAnim()
        worldState.duelMode = true
        _activeDuel.value = duel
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
            var current = initial.copy(phase = DuelPhase.ANIMATING, selectedHandIndex = null, discardMode = false)
            _activeDuel.value = current

            if (handIndex != null) {
                val (afterPlayer, pFx) = CombatEngine.resolvePlayerCast(current, handIndex, targetEnemyIndex)
                worldState.triggerDuelCast(
                    fromPlayer = true,
                    school = pFx.school,
                    spellKind = pFx.spellKind,
                    fizzled = pFx.fizzled,
                    amount = pFx.amount,
                    isHeal = pFx.isHeal
                )
                current = afterPlayer
                _activeDuel.value = current
                delay(if (pFx.fizzled) 900L else 1250L)
            } else {
                current = current.copy(
                    combatLog = (listOf("${current.player.name} passed to save Pips.") + current.combatLog).take(12)
                )
                _activeDuel.value = current
                delay(350L)
            }

            if (current.phase == DuelPhase.VICTORY) {
                handleDuelVictory(current)
                return@launch
            }

            val (afterEnemy, eFx) = CombatEngine.resolveEnemyTurnClean(current)
            if (eFx != null) {
                worldState.triggerDuelCast(
                    fromPlayer = false,
                    school = eFx.school,
                    spellKind = eFx.spellKind,
                    fizzled = eFx.fizzled,
                    amount = eFx.amount,
                    isHeal = eFx.isHeal
                )
            }
            current = afterEnemy
            _activeDuel.value = current
            delay(if (eFx?.fizzled == true) 900L else 1250L)

            if (current.phase == DuelPhase.DEFEAT) {
                handleDuelDefeat()
                return@launch
            }

            val save = (wizardState.value as? UiState.Success)?.data
            val ppChance = save?.powerPipChance?.toInt() ?: 10
            _activeDuel.value = CombatEngine.advanceNextRound(current, ppChance)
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
            if (nextOwnedGear.size < 80) {
                nextOwnedGear.add(gearDropId)
            }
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

        val finalHp = (duel.player.hp.toLong().coerceAtLeast(80L)).coerceAtMost(newMaxHp)
        val finalMana = (save.currentMana - 6L).coerceAtLeast(15L)

        repository.updateWizardFields(
            userId = currentUserId,
            wizardId = save.id,
            fields = mapOf(
                "level" to newLevel,
                "xp" to (newXp + questBonusXp).coerceAtMost(10_000_000L),
                "gold" to (save.gold + earnedGold + questBonusGold).coerceAtMost(10_000_000L),
                "maxHp" to newMaxHp,
                "currentHp" to finalHp,
                "maxMana" to newMaxMana,
                "currentMana" to finalMana,
                "powerPipChance" to newPpChance,
                "wins" to (save.wins + 1L),
                "learnedSpellIds" to nextLearned,
                "treasureCards" to nextTreasure,
                "completedQuestIds" to nextQuests,
                "ownedGearIds" to nextOwnedGear.distinct().take(80),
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
        if (fled) {
            val save = (wizardState.value as? UiState.Success)?.data
            if (save != null) {
                viewModelScope.launch {
                    repository.updateWizardFields(
                        currentUserId,
                        save.id,
                        mapOf("currentHp" to (_activeDuel.value?.player?.hp?.toLong()?.coerceAtLeast(50L) ?: save.currentHp))
                    )
                }
            }
        }
        worldState.clearDuelAnim()
        worldState.duelMode = false
        _activeDuel.value = null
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
        val save = (wizardState.value as? UiState.Success)?.data ?: return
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
        )).toSet()
        val alreadyOwned = ownedSet.contains(gear.id)
        if (gear.isDropOnly && !alreadyOwned) {
            _bannerMessage.value = gear.dropSourceHint.ifBlank { "Defeat realm enemies to obtain ${gear.name}!" }
            return
        }
        val cost = if (alreadyOwned) 0L else gear.goldCost.toLong()
        if (save.gold < cost) {
            _bannerMessage.value = "Need ${gear.goldCost} Gold for ${gear.name}!"
            return
        }
        val nextHat = if (gear.slot == GearSlot.HAT) gear.id else save.equippedHatId
        val nextRobe = if (gear.slot == GearSlot.ROBE) gear.id else save.equippedRobeId
        val nextWand = if (gear.slot == GearSlot.WAND) gear.id else save.equippedWandId
        val nextPet = if (gear.slot == GearSlot.PET) gear.id else save.equippedPetId
        val nextPin = if (gear.slot == GearSlot.PIN) gear.id else save.equippedPinId
        val nextOwned = (ownedSet + gear.id).toList().take(80)

        val stats = recomputeWizardStats(save, nextHat, nextRobe, nextWand, nextPet, nextPin)

        viewModelScope.launch {
            val res = repository.updateWizardFields(
                currentUserId,
                save.id,
                mapOf(
                    "gold" to (save.gold - cost),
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
        val acc = items.sumOf { it.accuracyBonus }.coerceIn(0, 60).toLong()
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
