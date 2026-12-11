package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SocialRepository
import com.example.model.BazaarOffer
import com.example.model.CommonsMessage
import com.example.model.Friendship
import com.example.model.PetHatchSession
import com.example.model.PublicWizard
import com.example.model.TradeSession
import com.example.model.WizardSave
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.retryWhen
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SocialViewModel(
    private val repository: SocialRepository,
    val currentUserId: String,
    private val loginSessionStartMs: Long = System.currentTimeMillis() - 5_000L
) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.cleanupStaleSocialDocs(currentUserId)
        }
    }

    private fun <T> Flow<T>.toUiStateFlow(tagLabel: String): StateFlow<UiState<T>> =
        map<T, UiState<T>> { UiState.Success(it) }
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
                Log.w(TAG, "Error observing $tagLabel", rootError)
                emit(UiState.Error(rootError.message ?: "Failed to load $tagLabel"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 0L, replayExpirationMillis = 0L),
                initialValue = UiState.Loading
            )

    val publicWizards: StateFlow<UiState<List<PublicWizard>>> =
        repository.observePublicWizards().toUiStateFlow("wizards")

    val commonsMessages: StateFlow<UiState<List<CommonsMessage>>> =
        repository.observeCommonsMessages(minCreatedAtMs = loginSessionStartMs).toUiStateFlow("plaza chat")

    val friendships: StateFlow<UiState<List<Friendship>>> =
        repository.observeFriendships(currentUserId).toUiStateFlow("friends")

    val bazaarOffers: StateFlow<UiState<List<BazaarOffer>>> =
        repository.observeBazaarOffers().toUiStateFlow("exchange offers")

    val trades: StateFlow<UiState<List<TradeSession>>> =
        repository.observeTrades(currentUserId).toUiStateFlow("trades")

    val petHatchSessions: StateFlow<UiState<List<PetHatchSession>>> =
        repository.observePetHatchSessions(currentUserId).toUiStateFlow("pet hatches")

    private val settlingTradeIds = mutableSetOf<String>()
    private val claimingHatchIds = mutableSetOf<String>()

    private val _feedback = MutableStateFlow<String?>(null)
    val feedback: StateFlow<String?> = _feedback.asStateFlow()

    fun clearFeedback() {
        _feedback.value = null
    }

    fun postChat(wizard: WizardSave, text: String, emoteTag: String? = null) {
        viewModelScope.launch {
            repository.postCommonsMessage(wizard, text, emoteTag)
                .onFailure { _feedback.value = it.localizedMessage ?: "Failed to send message." }
        }
    }

    fun sendFriendRequest(me: WizardSave, target: PublicWizard) {
        viewModelScope.launch {
            repository.sendFriendRequest(me, target)
                .onSuccess { _feedback.value = "Friend request sent to ${target.wizardName}!" }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not send friend request." }
        }
    }

    fun respondFriendRequest(friendshipId: String, accept: Boolean) {
        viewModelScope.launch {
            repository.respondToFriendRequest(friendshipId, accept)
                .onSuccess { _feedback.value = if (accept) "Friend added!" else "Request declined." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Update failed." }
        }
    }

    fun unfriend(friendshipId: String) {
        viewModelScope.launch {
            repository.removeFriendship(friendshipId)
                .onSuccess { _feedback.value = "Wizard removed from friends." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Remove failed." }
        }
    }

    fun postBazaarOffer(
        wizard: WizardSave,
        offeredCardId: String,
        requestedCardId: String,
        goldPrice: Long
    ) {
        viewModelScope.launch {
            repository.postBazaarOffer(wizard, offeredCardId, requestedCardId, goldPrice)
                .onSuccess { _feedback.value = "Listed Treasure Card on the Exchange!" }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not post offer." }
        }
    }

    fun claimBazaarOffer(buyer: WizardSave, offer: BazaarOffer) {
        viewModelScope.launch {
            repository.claimBazaarOffer(buyer, offer)
                .onSuccess { _feedback.value = "Claimed ${offer.offeredCardName}!" }
                .onFailure { _feedback.value = it.localizedMessage ?: "Claim failed." }
        }
    }

    fun cancelBazaarOffer(wizard: WizardSave, offer: BazaarOffer) {
        viewModelScope.launch {
            repository.cancelBazaarOffer(wizard, offer)
                .onSuccess { _feedback.value = "Listing cancelled and card returned." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Cancel failed." }
        }
    }

    fun startTrade(
        initiator: WizardSave,
        partner: PublicWizard,
        cards: List<String>,
        gold: Long,
        gearIds: List<String> = emptyList(),
        onStarted: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.startLiveTrade(initiator, partner, cards, gold, gearIds)
                .onSuccess { id ->
                    _feedback.value = "Trade window opened with ${partner.wizardName}!"
                    onStarted(id)
                }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not start trade." }
        }
    }

    fun updateTradeOffer(
        me: WizardSave,
        trade: TradeSession,
        cards: List<String>,
        gold: Long,
        gearIds: List<String> = emptyList()
    ) {
        viewModelScope.launch {
            repository.updateLiveTradeOffer(me, trade, cards, gold, gearIds)
                .onSuccess { _feedback.value = "Offer updated." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Offer update failed." }
        }
    }

    fun acceptTrade(me: WizardSave, trade: TradeSession) {
        viewModelScope.launch {
            repository.acceptLiveTrade(me, trade)
                .onSuccess { completed ->
                    _feedback.value = if (completed) "Trade completed! Items & gear exchanged." else "Offer locked! Waiting for partner."
                }
                .onFailure { _feedback.value = it.localizedMessage ?: "Accept failed." }
        }
    }

    fun claimCompletedTradeIfNeeded(me: WizardSave, trade: TradeSession) {
        if (trade.status != "completed") return
        if (trade.appliedByIds.contains(me.userId)) return
        if (!settlingTradeIds.add(trade.id)) return
        viewModelScope.launch {
            try {
                repository.claimCompletedTrade(me, trade)
                    .onSuccess { applied ->
                        if (applied) {
                            _feedback.value = "Received traded items & gear from ${if (trade.initiatorId == me.userId) trade.partnerName else trade.initiatorName}!"
                        }
                    }
                    .onFailure {
                        settlingTradeIds.remove(trade.id)
                    }
            } catch (e: CancellationException) {
                settlingTradeIds.remove(trade.id)
                throw e
            }
        }
    }

    fun cancelTrade(tradeId: String) {
        viewModelScope.launch {
            repository.cancelLiveTrade(tradeId)
                .onSuccess { _feedback.value = "Trade cancelled." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Cancel failed." }
        }
    }

    fun startPetHatch(
        initiator: WizardSave,
        partner: PublicWizard,
        myPetId: String,
        mayCastSpellId: String,
        willCastSpellId: String,
        statModType: String,
        onStarted: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.startPetHatchSession(
                initiator = initiator,
                partner = partner,
                myPetId = myPetId,
                mayCastSpellId = mayCastSpellId,
                willCastSpellId = willCastSpellId,
                statModType = statModType
            ).onSuccess { id ->
                _feedback.value = "Pet Hatchery opened with ${partner.wizardName} (any level allowed)!"
                onStarted(id)
            }.onFailure {
                _feedback.value = it.localizedMessage ?: "Could not open Pet Hatchery."
            }
        }
    }

    fun updatePetHatch(
        me: WizardSave,
        session: PetHatchSession,
        myPetId: String,
        mayCastSpellId: String,
        willCastSpellId: String,
        statModType: String
    ) {
        viewModelScope.launch {
            repository.updatePetHatchSession(me, session, myPetId, mayCastSpellId, willCastSpellId, statModType)
                .onSuccess { _feedback.value = "Hatchery inheritance updated." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Update failed." }
        }
    }

    fun acceptPetHatch(me: WizardSave, session: PetHatchSession) {
        viewModelScope.launch {
            repository.acceptPetHatchSession(me, session)
                .onSuccess { completed ->
                    _feedback.value = if (completed) {
                        "Egg hatched! Claiming inherited talents & stat boon..."
                    } else {
                        "Hatchery locked! Waiting for friend to accept."
                    }
                }
                .onFailure { _feedback.value = it.localizedMessage ?: "Accept failed." }
        }
    }

    fun claimCompletedPetHatchIfNeeded(me: WizardSave, session: PetHatchSession) {
        if (session.status != "completed") return
        if (session.claimedByIds.contains(me.userId)) return
        if (!claimingHatchIds.add(session.id)) return
        viewModelScope.launch {
            try {
                repository.claimCompletedPetHatch(me, session)
                    .onSuccess { trait ->
                        if (trait != null) {
                            _feedback.value = "Pet hatched! Inherited ${trait.mayCastLabel}, ${trait.willCastLabel}, +${trait.statBonusValue} ${trait.statBonusType}."
                        }
                    }
                    .onFailure {
                        claimingHatchIds.remove(session.id)
                    }
            } catch (e: CancellationException) {
                claimingHatchIds.remove(session.id)
                throw e
            }
        }
    }

    fun cancelPetHatch(hatchId: String) {
        viewModelScope.launch {
            repository.cancelPetHatchSession(hatchId)
                .onSuccess { _feedback.value = "Pet Hatchery closed." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Close failed." }
        }
    }

    private companion object {
        const val TAG = "SocialVM"
    }
}
