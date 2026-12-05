package com.example.data

import com.example.model.BazaarOffer
import com.example.model.CommonsMessage
import com.example.model.Friendship
import com.example.model.PublicWizard
import com.example.model.SpellCatalog
import com.example.model.TradeSession
import com.example.model.WizardSave
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SocialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun wizardSlotRef(uid: String, wizardId: String) =
        db.collection("users").document(uid).collection("wizards").document(wizardId)

    private fun <T> Flow<T>.wrapFirestoreCatch(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val exceptionToLog = firestoreError ?: (error as? Exception)
            if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(exceptionToLog, op, path)
            }
            throw error
        }

    fun observePublicWizards(): Flow<List<PublicWizard>> = flow {
        val uid = requireUserId()
        val path = "public_wizards"
        emitAll(
            db.collection(path)
                .whereEqualTo("lookingForSocial", true)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PublicWizard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.level }
                }
                .wrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeCommonsMessages(): Flow<List<CommonsMessage>> = flow {
        val uid = requireUserId()
        val path = "commons_messages"
        emitAll(
            db.collection(path)
                .whereEqualTo("channel", "commons")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommonsMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                        .take(60)
                }
                .wrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeFriendships(userId: String): Flow<List<Friendship>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "friendships"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(Friendship::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .wrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeBazaarOffers(): Flow<List<BazaarOffer>> = flow {
        val uid = requireUserId()
        val path = "bazaar_offers"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "active")
                .snapshots()
                .map { snap ->
                    snap.toObjects(BazaarOffer::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .wrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeTrades(userId: String): Flow<List<TradeSession>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "trades"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(TradeSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .wrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    suspend fun postCommonsMessage(
        wizard: WizardSave,
        text: String,
        emoteTag: String? = null
    ): Result<Unit> {
        val cleanText = text.trim()
        var path = "commons_messages"
        return try {
            val uid = requireUserId()
            require(cleanText.isNotEmpty() && cleanText.length <= 240) { "Message must be 1 to 240 characters." }
            val docRef = db.collection("commons_messages").document()
            path = docRef.path
            val payload = mapOf(
                "authorId" to uid,
                "wizardName" to wizard.wizardName,
                "school" to wizard.school,
                "level" to wizard.level,
                "channel" to "commons",
                "text" to cleanText,
                "emoteTag" to emoteTag?.take(32),
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null } as Map<String, Any>
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun sendFriendRequest(
        me: WizardSave,
        target: PublicWizard
    ): Result<Unit> {
        var path = "friendships"
        return try {
            val uid = requireUserId()
            require(target.userId != uid) { "Cannot add yourself as a friend." }
            val docId = listOf(uid, target.userId).sorted().joinToString("_")
            val docRef = db.collection("friendships").document(docId)
            path = docRef.path
            val existing = docRef.get().await()
            if (existing.exists()) {
                return Result.failure(IllegalStateException("Friendship or request already exists."))
            }
            val payload = mapOf(
                "requesterId" to uid,
                "requesterName" to me.wizardName,
                "requesterSchool" to me.school,
                "recipientId" to target.userId,
                "recipientName" to target.wizardName,
                "recipientSchool" to target.school,
                "participantIds" to listOf(uid, target.userId),
                "status" to "pending",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun respondToFriendRequest(friendshipId: String, accept: Boolean): Result<Unit> {
        val path = "friendships/$friendshipId"
        return try {
            requireUserId()
            require(friendshipId.isNotBlank()) { "Invalid friendship ID." }
            db.collection("friendships").document(friendshipId).update(
                mapOf(
                    "status" to if (accept) "accepted" else "declined",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun removeFriendship(friendshipId: String): Result<Unit> {
        val path = "friendships/$friendshipId"
        return try {
            requireUserId()
            db.collection("friendships").document(friendshipId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun postBazaarOffer(
        wizard: WizardSave,
        offeredCardId: String,
        requestedCardId: String,
        goldPrice: Long
    ): Result<Unit> {
        var path = "bazaar_offers"
        return try {
            val uid = requireUserId()
            require(wizard.id.isNotBlank()) { "Missing active wizard slot." }
            require(wizard.treasureCards.contains(offeredCardId)) { "You do not own this Treasure Card." }
            require(goldPrice in 0L..50000L) { "Gold price must be between 0 and 50,000." }
            val spell = SpellCatalog.getSpell(offeredCardId)
            val docRef = db.collection("bazaar_offers").document()
            path = docRef.path

            val updatedCards = wizard.treasureCards.toMutableList().apply { remove(offeredCardId) }
            val batch = db.batch()
            batch.set(
                docRef,
                mapOf(
                    "sellerId" to uid,
                    "sellerName" to wizard.wizardName,
                    "sellerSchool" to wizard.school,
                    "offeredCardId" to spell.id,
                    "offeredCardName" to spell.name,
                    "offeredCardSchool" to spell.school.name,
                    "requestedCardId" to requestedCardId,
                    "goldPrice" to goldPrice,
                    "status" to "active",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                wizardSlotRef(uid, wizard.id),
                mapOf(
                    "treasureCards" to updatedCards,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_wizards").document(uid),
                mapOf(
                    "featuredTcCount" to updatedCards.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimBazaarOffer(buyer: WizardSave, offer: BazaarOffer): Result<Unit> {
        val path = "bazaar_offers/${offer.id}"
        return try {
            val uid = requireUserId()
            require(buyer.id.isNotBlank()) { "Missing active wizard slot." }
            require(offer.sellerId != uid) { "You cannot claim your own Exchange listing." }
            require(buyer.gold >= offer.goldPrice) { "Not enough Gold (${offer.goldPrice} required)." }
            if (offer.requestedCardId.isNotBlank()) {
                val reqName = SpellCatalog.getSpell(offer.requestedCardId).name
                require(buyer.treasureCards.contains(offer.requestedCardId)) {
                    "Requires $reqName in your Treasure Cards."
                }
            }

            val updatedCards = buyer.treasureCards.toMutableList().apply {
                if (offer.requestedCardId.isNotBlank()) remove(offer.requestedCardId)
                if (size < 50) add(offer.offeredCardId)
            }
            val newGold = (buyer.gold - offer.goldPrice).coerceAtLeast(0L)

            val batch = db.batch()
            batch.update(
                db.collection("bazaar_offers").document(offer.id),
                mapOf(
                    "status" to "claimed",
                    "buyerId" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                wizardSlotRef(uid, buyer.id),
                mapOf(
                    "gold" to newGold,
                    "treasureCards" to updatedCards,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                db.collection("public_wizards").document(uid),
                mapOf(
                    "featuredTcCount" to updatedCards.size.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelBazaarOffer(wizard: WizardSave, offer: BazaarOffer): Result<Unit> {
        val path = "bazaar_offers/${offer.id}"
        return try {
            val uid = requireUserId()
            require(wizard.id.isNotBlank()) { "Missing active wizard slot." }
            check(offer.sellerId == uid) { "Only seller can cancel listing." }
            val updatedCards = (wizard.treasureCards + offer.offeredCardId).take(50)
            val batch = db.batch()
            batch.update(
                db.collection("bazaar_offers").document(offer.id),
                mapOf(
                    "status" to "cancelled",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                wizardSlotRef(uid, wizard.id),
                mapOf(
                    "treasureCards" to updatedCards,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startLiveTrade(
        initiator: WizardSave,
        partner: PublicWizard,
        initialCards: List<String>,
        initialGold: Long
    ): Result<String> {
        var path = "trades"
        return try {
            val uid = requireUserId()
            require(partner.userId != uid) { "Cannot trade with yourself." }
            require(initialCards.size <= 4) { "You can offer up to 4 Treasure Cards." }
            require(initialGold in 0L..initiator.gold.coerceAtMost(50000L)) { "Invalid gold amount." }

            val docRef = db.collection("trades").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "initiatorId" to uid,
                    "initiatorName" to initiator.wizardName,
                    "initiatorSchool" to initiator.school,
                    "partnerId" to partner.userId,
                    "partnerName" to partner.wizardName,
                    "partnerSchool" to partner.school,
                    "participantIds" to listOf(uid, partner.userId),
                    "initiatorCards" to initialCards,
                    "partnerCards" to emptyList<String>(),
                    "initiatorGold" to initialGold,
                    "partnerGold" to 0L,
                    "initiatorAccepted" to false,
                    "partnerAccepted" to false,
                    "status" to "open",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLiveTradeOffer(
        trade: TradeSession,
        cards: List<String>,
        gold: Long
    ): Result<Unit> {
        val path = "trades/${trade.id}"
        return try {
            val uid = requireUserId()
            require(cards.size <= 4) { "Maximum 4 cards per trade." }
            require(gold in 0L..50000L) { "Gold must be 0 to 50,000." }
            val isInitiator = trade.initiatorId == uid
            check(isInitiator || trade.partnerId == uid) { "Not a participant in this trade." }

            val updateMap = if (isInitiator) {
                mapOf(
                    "initiatorCards" to cards,
                    "initiatorGold" to gold,
                    "initiatorAccepted" to false,
                    "partnerAccepted" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "partnerCards" to cards,
                    "partnerGold" to gold,
                    "partnerAccepted" to false,
                    "initiatorAccepted" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("trades").document(trade.id).update(updateMap).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptLiveTrade(
        me: WizardSave,
        trade: TradeSession
    ): Result<Boolean> {
        val path = "trades/${trade.id}"
        return try {
            val uid = requireUserId()
            require(me.id.isNotBlank()) { "Missing active wizard slot." }
            val isInitiator = trade.initiatorId == uid
            check(isInitiator || trade.partnerId == uid) { "Not a participant in this trade." }

            val otherAccepted = if (isInitiator) trade.partnerAccepted else trade.initiatorAccepted
            val completing = otherAccepted

            val batch = db.batch()
            val tradeUpdate = if (isInitiator) {
                mapOf(
                    "initiatorAccepted" to true,
                    "status" to if (completing) "completed" else "open",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "partnerAccepted" to true,
                    "status" to if (completing) "completed" else "open",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            batch.update(db.collection("trades").document(trade.id), tradeUpdate)

            if (completing) {
                val givenCards = if (isInitiator) trade.initiatorCards else trade.partnerCards
                val receivedCards = if (isInitiator) trade.partnerCards else trade.initiatorCards
                val givenGold = if (isInitiator) trade.initiatorGold else trade.partnerGold
                val receivedGold = if (isInitiator) trade.partnerGold else trade.initiatorGold

                val nextCards = me.treasureCards.toMutableList().apply {
                    givenCards.forEach { remove(it) }
                    receivedCards.forEach { if (size < 50) add(it) }
                }
                val nextGold = (me.gold - givenGold + receivedGold).coerceAtLeast(0L)
                batch.update(
                    wizardSlotRef(uid, me.id),
                    mapOf(
                        "gold" to nextGold,
                        "treasureCards" to nextCards,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(completing)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelLiveTrade(tradeId: String): Result<Unit> {
        val path = "trades/$tradeId"
        return try {
            requireUserId()
            db.collection("trades").document(tradeId).update(
                mapOf(
                    "status" to "cancelled",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
