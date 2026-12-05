package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.combat.CombatEngine
import com.example.combat.DuelPhase
import com.example.combat.DuelState
import com.example.data.WizardRepository
import com.example.model.EnemyTemplate
import com.example.model.GearItem
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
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
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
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

    @OptIn(ExperimentalCoroutinesApi::class)
    val wizardState: StateFlow<UiState<WizardSave?>> = reloadTrigger
        .flatMapLatest {
            repository.observeWizardSave(currentUserId)
                .map<WizardSave?, UiState<WizardSave?>> { save ->
                    if (save != null) {
                        worldState.playerSchool = save.magicSchool
                        worldState.playerAppearance = save.appearance
                        worldState.equippedPetId = save.equippedPetId
                    }
                    UiState.Success(save)
                }
                .retryWhen { error, attempt ->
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
                    Log.w(TAG, "Error observing wizard save", rootError)
                    emit(UiState.Error(rootError.message ?: "Failed to load wizard profile"))
                }
        }
        .stateIn(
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

    fun createWizard(
        name: String,
        school: MagicSchool,
        appearance: WizardAppearance = WizardAppearance()
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.createWizard(currentUserId, name, school, appearance)
            _isBusy.value = false
            result.onFailure { err ->
                _bannerMessage.value = err.localizedMessage ?: "Could not create wizard."
            }
        }
    }

    fun updateAppearance(appearance: WizardAppearance) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateWizardFields(
                currentUserId,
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
                mapOf("currentHp" to nextHp, "currentMana" to nextMana)
            )
        }
    }

    fun onZoneChanged(zone: SpiralZone) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updatePublicStatus(
                currentUserId,
                statusText = "Exploring ${zone.displayName}",
                currentZone = zone.displayName
            )
        }
    }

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

        val duel = CombatEngine.startDuel(
            wizard = save,
            enemyTemplate = enemyTemplate,
            hatBonusDmg = hat.damageBonus,
            robeBonusDmg = robe.damageBonus,
            wandBonusDmg = wand.damageBonus,
            petBonusDmg = pet.damageBonus,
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

        _activeDuel.value = if (duel.selectedHandIndex == index) {
            // Second tap casts immediately!
            executeTurnWithCard(index)
            return
        } else {
            duel.copy(selectedHandIndex = index)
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
                handleDuelDefeat(current)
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

        val nextQuests = save.completedQuestIds.toMutableList()
        var questBonusGold = 0L
        var questBonusXp = 0L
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
            }
        }

        val nextOwnedGear = (save.ownedGearIds + listOf(
            save.equippedHatId,
            save.equippedRobeId,
            save.equippedWandId,
            save.equippedPetId,
            "hat_apprentice",
            "robe_apprentice",
            "wand_ember",
            "pet_imp"
        )).distinct().toMutableList()
        val gearDropId = duel.gearDropId
        val droppedGearName = if (gearDropId != null) {
            val gear = SpellCatalog.getGear(gearDropId)
            if (!nextOwnedGear.contains(gearDropId) && nextOwnedGear.size < 80) {
                nextOwnedGear.add(gearDropId)
            }
            gear.name
        } else null

        val bannerParts = mutableListOf<String>()
        if (unlockedSpellNames.isNotEmpty()) {
            bannerParts.add("New spell learned: ${unlockedSpellNames.joinToString(", ")}")
        }
        if (droppedGearName != null) {
            bannerParts.add("Relic drop obtained: $droppedGearName")
        }
        if (bannerParts.isNotEmpty()) {
            _bannerMessage.value = bannerParts.joinToString(" • ") + "!"
        }

        val finalHp = (duel.player.hp.toLong().coerceAtLeast(80L)).coerceAtMost(newMaxHp)
        val finalMana = (save.currentMana - 6L).coerceAtLeast(15L)

        repository.updateWizardFields(
            currentUserId,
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
                "ownedGearIds" to nextOwnedGear.take(80)
            ),
            publicPatch = mapOf(
                "level" to newLevel,
                "wins" to (save.wins + 1L),
                "featuredTcCount" to nextTreasure.size.toLong()
            )
        )
    }

    private suspend fun handleDuelDefeat(duel: DuelState) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        repository.updateWizardFields(
            currentUserId,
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
                        mapOf("currentHp" to (_activeDuel.value?.player?.hp?.toLong()?.coerceAtLeast(50L) ?: save.currentHp))
                    )
                }
            }
        }
        worldState.clearDuelAnim()
        worldState.duelMode = false
        _activeDuel.value = null
    }

    fun toggleSpellInDeck(spellId: String) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val nextDeck = save.deckSpellIds.toMutableList()
        val count = nextDeck.count { it == spellId }
        if (count >= 4) {
            // Remove all copies if max reached to cycle cleanly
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
            repository.updateWizardFields(currentUserId, mapOf("deckSpellIds" to nextDeck))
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
            repository.updateWizardFields(currentUserId, mapOf("deckSpellIds" to nextDeck))
        }
    }

    fun learnSpell(spell: com.example.model.SpellDef, addToDeck: Boolean = true) {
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

    companion object {
        private const val TAG = "WizardVM"

        fun spellTuitionCost(wizard: WizardSave, spell: com.example.model.SpellDef): Int {
            return if (spell.school == wizard.magicSchool) {
                (spell.tuitionCost / 2).coerceAtLeast(35)
            } else {
                spell.tuitionCost
            }
        }
    }

    fun buyAndEquipGear(gear: GearItem) {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        val ownedSet = (save.ownedGearIds + listOf(
            save.equippedHatId,
            save.equippedRobeId,
            save.equippedWandId,
            save.equippedPetId,
            "hat_apprentice",
            "robe_apprentice",
            "wand_ember",
            "pet_imp"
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
        val nextOwned = (ownedSet + gear.id).toList().take(80)

        val hatItem = SpellCatalog.getGear(nextHat)
        val robeItem = SpellCatalog.getGear(nextRobe)
        val wandItem = SpellCatalog.getGear(nextWand)
        val petItem = SpellCatalog.getGear(nextPet)

        val levelBonusHp = (save.level - 1L) * 65L
        val computedMaxHp = (save.magicSchool.baseHp + levelBonusHp + hatItem.hpBonus + robeItem.hpBonus + wandItem.hpBonus + petItem.hpBonus).coerceIn(100L, 25000L)
        val computedMaxMana = (30L + (save.level - 1L) * 10L + hatItem.manaBonus + robeItem.manaBonus + wandItem.manaBonus + petItem.manaBonus).coerceIn(20L, 2000L)
        val computedPp = (5L + (save.level - 1L) * 4L + hatItem.powerPipBonus + robeItem.powerPipBonus + wandItem.powerPipBonus + petItem.powerPipBonus).coerceIn(0L, 100L)
        val computedAcc = (hatItem.accuracyBonus + robeItem.accuracyBonus + wandItem.accuracyBonus + petItem.accuracyBonus).coerceIn(0, 50).toLong()

        viewModelScope.launch {
            val res = repository.updateWizardFields(
                currentUserId,
                mapOf(
                    "gold" to (save.gold - cost),
                    "equippedHatId" to nextHat,
                    "equippedRobeId" to nextRobe,
                    "equippedWandId" to nextWand,
                    "equippedPetId" to nextPet,
                    "ownedGearIds" to nextOwned,
                    "maxHp" to computedMaxHp,
                    "currentHp" to computedMaxHp,
                    "maxMana" to computedMaxMana,
                    "currentMana" to computedMaxMana,
                    "powerPipChance" to computedPp,
                    "accuracyBonus" to computedAcc
                )
            )
            res.onSuccess {
                _bannerMessage.value = "Equipped ${gear.name}!"
            }.onFailure {
                _bannerMessage.value = it.localizedMessage ?: "Purchase failed."
            }
        }
    }

    fun restAtCommons() {
        val save = (wizardState.value as? UiState.Success)?.data ?: return
        viewModelScope.launch {
            repository.updateWizardFields(
                currentUserId,
                mapOf("currentHp" to save.maxHp, "currentMana" to save.maxMana)
            ).onSuccess {
                _bannerMessage.value = "Restored full Health & Mana at the Starfall Fountain!"
            }
        }
    }
}
