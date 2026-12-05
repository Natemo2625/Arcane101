package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.SocialRepository
import com.example.model.BazaarOffer
import com.example.model.CommonsMessage
import com.example.model.Friendship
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
    val currentUserId: String
) : ViewModel() {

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
        repository.observeCommonsMessages().toUiStateFlow("plaza chat")

    val friendships: StateFlow<UiState<List<Friendship>>> =
        repository.observeFriendships(currentUserId).toUiStateFlow("friends")

    val bazaarOffers: StateFlow<UiState<List<BazaarOffer>>> =
        repository.observeBazaarOffers().toUiStateFlow("exchange offers")

    val trades: StateFlow<UiState<List<TradeSession>>> =
        repository.observeTrades(currentUserId).toUiStateFlow("trades")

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
        onStarted: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.startLiveTrade(initiator, partner, cards, gold)
                .onSuccess { id ->
                    _feedback.value = "Trade window opened with ${partner.wizardName}!"
                    onStarted(id)
                }
                .onFailure { _feedback.value = it.localizedMessage ?: "Could not start trade." }
        }
    }

    fun updateTradeOffer(trade: TradeSession, cards: List<String>, gold: Long) {
        viewModelScope.launch {
            repository.updateLiveTradeOffer(trade, cards, gold)
                .onSuccess { _feedback.value = "Offer updated." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Offer update failed." }
        }
    }

    fun acceptTrade(me: WizardSave, trade: TradeSession) {
        viewModelScope.launch {
            repository.acceptLiveTrade(me, trade)
                .onSuccess { completed ->
                    _feedback.value = if (completed) "Trade completed! Items exchanged." else "Offer locked! Waiting for partner."
                }
                .onFailure { _feedback.value = it.localizedMessage ?: "Accept failed." }
        }
    }

    fun cancelTrade(tradeId: String) {
        viewModelScope.launch {
            repository.cancelLiveTrade(tradeId)
                .onSuccess { _feedback.value = "Trade cancelled." }
                .onFailure { _feedback.value = it.localizedMessage ?: "Cancel failed." }
        }
    }

    private companion object {
        const val TAG = "SocialVM"
    }
}
