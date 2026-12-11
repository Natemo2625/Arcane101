package com.example.data

import com.example.model.BazaarOffer
import com.example.model.CommonsMessage
import com.example.model.Friendship
import com.example.model.HatchedPetTrait
import com.example.model.PetHatchSession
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class SocialRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val serverAuthority = ServerAuthorityClient()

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
        val ticker = flow {
            while (true) {
                emit(Unit)
                delay(15_000L)
            }
        }
        val snapshotsFlow = db.collection(path)
            .whereEqualTo("lookingForSocial", true)
            .snapshots()
            .map { snap ->
                snap.toObjects(PublicWizard::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
        emitAll(
            combine(snapshotsFlow, ticker) { list, _ ->
                val nowMs = System.currentTimeMillis()
                list.filter { it.isOnlineRecently(nowMs) }
                    .sortedByDescending { it.level }
            }
                .wrapFirestoreCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeCommonsMessages(minCreatedAtMs: Long = 0L): Flow<List<CommonsMessage>> = flow {
        val uid = requireUserId()
        val path = "commons_messages"
        emitAll(
            db.collection(path)
                .whereEqualTo("channel", "commons")
                .snapshots()
                .map { snap ->
                    snap.toObjects(CommonsMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { msg ->
                            val msgMs = msg.createdAt?.toDate()?.time
                            if (msgMs != null) {
                                msgMs >= minCreatedAtMs
                            } else {
                                msg.authorId == uid
                            }
                        }
                        .sortedByDescending { it.createdAt?.toDate()?.time ?: Long.MAX_VALUE }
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

    fun observePetHatchSessions(userId: String): Flow<List<PetHatchSession>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val path = "pet_hatch_sessions"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantIds", uid)
                .snapshots()
                .map { snap ->
                    snap.toObjects(PetHatchSession::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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
                val existingStatus = existing.getString("status") ?: "pending"
                when (existingStatus) {
                    "accepted" -> return Result.failure(
                        IllegalStateException("You are already friends with ${target.wizardName}.")
                    )
                    "pending" -> return Result.failure(
                        IllegalStateException("Friend request already pending with ${target.wizardName}.")
                    )
                    else -> {
                        docRef.delete().await()
                    }
                }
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
            val ref = db.collection("friendships").document(friendshipId)
            if (accept) {
                ref.update(
                    mapOf(
                        "status" to "accepted",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                ref.delete().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (accept) OperationType.UPDATE else OperationType.DELETE, path)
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
        initialGold: Long,
        initialGearIds: List<String> = emptyList()
    ): Result<String> {
        var path = "trades"
        return try {
            val uid = requireUserId()
            require(partner.userId != uid) { "Cannot trade with yourself." }
            val myLevel = initiator.level.toInt().coerceIn(1, 100)
            val partnerLevel = partner.level.toInt().coerceIn(1, 100)
            require(SpellCatalog.canTradeAtLevels(myLevel, partnerLevel)) {
                "Anti-boosting rule: Wizards must be within +/-${SpellCatalog.MAX_TRADE_LEVEL_DIFF} levels to trade (Lv.$myLevel vs Lv.$partnerLevel)."
            }
            val cleanGear = initialGearIds.distinct()
            require(initialCards.size <= 4) { "You can offer up to 4 Treasure Cards." }
            require(cleanGear.size <= 2) { "You can offer up to 2 spare Gear items." }
            require(cleanGear.all { SpellCatalog.isGearTradable(it, initiator) }) {
                "Only unequipped non-starter Gear in your bag can be traded."
            }
            require(initialGold in 0L..initiator.gold.coerceAtMost(50000L)) { "Invalid gold amount." }

            val docRef = db.collection("trades").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "initiatorId" to uid,
                    "initiatorName" to initiator.wizardName,
                    "initiatorSchool" to initiator.school,
                    "initiatorLevel" to myLevel.toLong(),
                    "partnerId" to partner.userId,
                    "partnerName" to partner.wizardName,
                    "partnerSchool" to partner.school,
                    "partnerLevel" to partnerLevel.toLong(),
                    "participantIds" to listOf(uid, partner.userId),
                    "initiatorCards" to initialCards,
                    "partnerCards" to emptyList<String>(),
                    "initiatorGearIds" to cleanGear,
                    "partnerGearIds" to emptyList<String>(),
                    "initiatorGold" to initialGold,
                    "partnerGold" to 0L,
                    "initiatorAccepted" to false,
                    "partnerAccepted" to false,
                    "appliedByIds" to emptyList<String>(),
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
        me: WizardSave,
        trade: TradeSession,
        cards: List<String>,
        gold: Long,
        gearIds: List<String> = emptyList()
    ): Result<Unit> {
        val path = "trades/${trade.id}"
        return try {
            val uid = requireUserId()
            val cleanGear = gearIds.distinct()
            require(cards.size <= 4) { "Maximum 4 cards per trade." }
            require(cleanGear.size <= 2) { "Maximum 2 Gear items per trade." }
            require(cleanGear.all { SpellCatalog.isGearTradable(it, me) }) {
                "Only unequipped non-starter Gear can be offered."
            }
            require(gold in 0L..me.gold.coerceAtMost(50000L)) { "Gold must be 0 to your available Gold (max 50,000)." }
            val isInitiator = trade.initiatorId == uid
            check(isInitiator || trade.partnerId == uid) { "Not a participant in this trade." }

            val updateMap = if (isInitiator) {
                mapOf(
                    "initiatorCards" to cards,
                    "initiatorGearIds" to cleanGear,
                    "initiatorGold" to gold,
                    "initiatorAccepted" to false,
                    "partnerAccepted" to false,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "partnerCards" to cards,
                    "partnerGearIds" to cleanGear,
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
            require(SpellCatalog.canTradeAtLevels(trade.initiatorLevel.toInt(), trade.partnerLevel.toInt())) {
                "Anti-boosting rule: Wizards must remain within +/-${SpellCatalog.MAX_TRADE_LEVEL_DIFF} levels."
            }

            val givenCards = if (isInitiator) trade.initiatorCards else trade.partnerCards
            val givenGear = if (isInitiator) trade.initiatorGearIds else trade.partnerGearIds
            val givenGold = if (isInitiator) trade.initiatorGold else trade.partnerGold
            require(me.gold >= givenGold) { "You do not have $givenGold Gold." }
            require(givenGear.all { SpellCatalog.isGearTradable(it, me) }) {
                "Offered Gear is missing or currently equipped."
            }

            val otherAccepted = if (isInitiator) trade.partnerAccepted else trade.initiatorAccepted
            val completing = otherAccepted

            if (completing) {
                when (
                    val outcome = serverAuthority.completeGearTrade(
                        tradeId = trade.id,
                        initiatorWizardId = if (isInitiator) me.id else null,
                        partnerWizardId = if (!isInitiator) me.id else null
                    )
                ) {
                    is ServerCallOutcome.Verified -> return Result.success(true)
                    is ServerCallOutcome.Rejected -> return Result.failure(IllegalStateException(outcome.message))
                    is ServerCallOutcome.Unavailable -> Unit
                }
            }

            val batch = db.batch()
            val tradeUpdate = if (completing) {
                if (isInitiator) {
                    mapOf(
                        "initiatorAccepted" to true,
                        "status" to "completed",
                        "appliedByIds" to listOf(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf(
                        "partnerAccepted" to true,
                        "status" to "completed",
                        "appliedByIds" to listOf(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
            } else if (isInitiator) {
                mapOf(
                    "initiatorAccepted" to true,
                    "status" to "open",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "partnerAccepted" to true,
                    "status" to "open",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            batch.update(db.collection("trades").document(trade.id), tradeUpdate)

            if (completing) {
                val receivedCards = if (isInitiator) trade.partnerCards else trade.initiatorCards
                val receivedGear = if (isInitiator) trade.partnerGearIds else trade.initiatorGearIds
                val receivedGold = if (isInitiator) trade.partnerGold else trade.initiatorGold

                val nextCards = me.treasureCards.toMutableList().apply {
                    givenCards.forEach { remove(it) }
                    receivedCards.forEach { if (size < 50) add(it) }
                }
                val nextGear = me.ownedGearIds.toMutableList().apply {
                    givenGear.forEach { remove(it) }
                    receivedGear.forEach { if (!contains(it) && size < 150) add(it) }
                }
                val nextDiscovered = (me.effectiveDiscoveredGearIds + receivedGear)
                    .filter { it.isNotBlank() }
                    .distinct()
                    .take(200)
                val nextGold = (me.gold - givenGold + receivedGold).coerceAtLeast(0L)
                batch.update(
                    wizardSlotRef(uid, me.id),
                    mapOf(
                        "gold" to nextGold,
                        "treasureCards" to nextCards,
                        "ownedGearIds" to nextGear,
                        "discoveredGearIds" to nextDiscovered,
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

    suspend fun claimCompletedTrade(
        me: WizardSave,
        trade: TradeSession
    ): Result<Boolean> {
        val path = "trades/${trade.id}"
        return try {
            val uid = requireUserId()
            require(me.id.isNotBlank()) { "Missing active wizard slot." }
            val tradeRef = db.collection("trades").document(trade.id)
            val wizRef = wizardSlotRef(uid, me.id)

            val applied = db.runTransaction { tx ->
                val tSnap = tx.get(tradeRef)
                val wSnap = tx.get(wizRef)
                if (!tSnap.exists() || !wSnap.exists()) return@runTransaction false
                val status = tSnap.getString("status") ?: "open"
                if (status != "completed") return@runTransaction false
                @Suppress("UNCHECKED_CAST")
                val appliedBy = (tSnap.get("appliedByIds") as? List<String>).orEmpty()
                if (appliedBy.contains(uid)) return@runTransaction false

                val initiatorId = tSnap.getString("initiatorId").orEmpty()
                val isInit = initiatorId == uid
                @Suppress("UNCHECKED_CAST")
                val initCards = (tSnap.get("initiatorCards") as? List<String>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val partCards = (tSnap.get("partnerCards") as? List<String>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val initGear = (tSnap.get("initiatorGearIds") as? List<String>).orEmpty()
                @Suppress("UNCHECKED_CAST")
                val partGear = (tSnap.get("partnerGearIds") as? List<String>).orEmpty()
                val initGold = tSnap.getLong("initiatorGold") ?: 0L
                val partGold = tSnap.getLong("partnerGold") ?: 0L

                val givenCards = if (isInit) initCards else partCards
                val receivedCards = if (isInit) partCards else initCards
                val givenGear = if (isInit) initGear else partGear
                val receivedGear = if (isInit) partGear else initGear
                val givenGold = if (isInit) initGold else partGold
                val receivedGold = if (isInit) partGold else initGold

                @Suppress("UNCHECKED_CAST")
                val curTcs = (wSnap.get("treasureCards") as? List<String>).orEmpty().toMutableList()
                givenCards.forEach { curTcs.remove(it) }
                receivedCards.forEach { if (curTcs.size < 50) curTcs.add(it) }

                @Suppress("UNCHECKED_CAST")
                val curGear = (wSnap.get("ownedGearIds") as? List<String>).orEmpty().toMutableList()
                @Suppress("UNCHECKED_CAST")
                val baseDiscovered = (wSnap.get("discoveredGearIds") as? List<String>).orEmpty()
                val nextDiscovered = (baseDiscovered + curGear + receivedGear + givenGear + listOf(
                    wSnap.getString("equippedHatId").orEmpty(),
                    wSnap.getString("equippedRobeId").orEmpty(),
                    wSnap.getString("equippedWandId").orEmpty(),
                    wSnap.getString("equippedPetId").orEmpty(),
                    wSnap.getString("equippedPinId").orEmpty()
                )).filter { it.isNotBlank() }.distinct().take(200)
                givenGear.forEach { curGear.remove(it) }
                receivedGear.forEach { if (!curGear.contains(it) && curGear.size < 150) curGear.add(it) }

                val curGold = wSnap.getLong("gold") ?: 0L
                val nextGold = (curGold - givenGold + receivedGold).coerceAtLeast(0L)

                tx.update(
                    tradeRef,
                    mapOf(
                        "appliedByIds" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    wizRef,
                    mapOf(
                        "gold" to nextGold,
                        "treasureCards" to curTcs,
                        "ownedGearIds" to curGear,
                        "discoveredGearIds" to nextDiscovered,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                true
            }.await()
            Result.success(applied)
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

    suspend fun startPetHatchSession(
        initiator: WizardSave,
        partner: PublicWizard,
        myPetId: String,
        mayCastSpellId: String,
        willCastSpellId: String,
        statModType: String
    ): Result<String> {
        var path = "pet_hatch_sessions"
        return try {
            val uid = requireUserId()
            require(partner.userId != uid) { "Select a friend's wizard to hatch pets with." }
            val myAffinity = initiator.petAffinityFor(myPetId)
            require(myAffinity >= SpellCatalog.MAX_PET_AFFINITY) {
                "Your equipped pet needs 100/100 Affinity first (currently $myAffinity/100). Feed snacks or win duels!"
            }
            val cleanStatMod = SpellCatalog.PetStatModType.fromKey(statModType).key
            val resolvedMayCast = SpellCatalog.resolveHatchSpellId(mayCastSpellId, forWillCast = false)
                .ifBlank { SpellCatalog.getGear(myPetId).mayCastAbilities.firstOrNull()?.spellId ?: "fire_cat" }
            val resolvedWillCast = SpellCatalog.resolveHatchSpellId(willCastSpellId, forWillCast = true)
                .ifBlank { SpellCatalog.getGear(myPetId).willCastAbilities.firstOrNull()?.spellId ?: "fire_blade" }

            val docRef = db.collection("pet_hatch_sessions").document()
            path = docRef.path
            docRef.set(
                mapOf(
                    "initiatorId" to uid,
                    "initiatorName" to initiator.wizardName,
                    "initiatorSchool" to initiator.school,
                    "initiatorLevel" to initiator.level.coerceIn(1L, 100L),
                    "initiatorPetId" to myPetId,
                    "initiatorAffinity" to 100L,
                    "partnerId" to partner.userId,
                    "partnerName" to partner.wizardName,
                    "partnerSchool" to partner.school,
                    "partnerLevel" to partner.level.coerceIn(1L, 100L),
                    "partnerPetId" to "pet_imp",
                    "partnerAffinity" to 100L,
                    "participantIds" to listOf(uid, partner.userId),
                    "chosenMayCastSpellId" to resolvedMayCast,
                    "chosenWillCastSpellId" to resolvedWillCast,
                    "chosenStatModType" to cleanStatMod,
                    "initiatorAccepted" to false,
                    "partnerAccepted" to false,
                    "claimedByIds" to emptyList<String>(),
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

    suspend fun updatePetHatchSession(
        me: WizardSave,
        session: PetHatchSession,
        myPetId: String,
        mayCastSpellId: String,
        willCastSpellId: String,
        statModType: String
    ): Result<Unit> {
        val path = "pet_hatch_sessions/${session.id}"
        return try {
            val uid = requireUserId()
            check(uid == session.initiatorId || uid == session.partnerId) { "Not a participant in this Hatch." }
            val myAffinity = me.petAffinityFor(myPetId)
            require(myAffinity >= SpellCatalog.MAX_PET_AFFINITY) {
                "Equipped pet must be at 100/100 Affinity to lock in a Hatch ($myAffinity/100)."
            }
            val isInitiator = uid == session.initiatorId
            val cleanStatMod = SpellCatalog.PetStatModType.fromKey(statModType).key
            val payload = buildMap<String, Any> {
                if (isInitiator) put("initiatorPetId", myPetId) else put("partnerPetId", myPetId)
                put("chosenMayCastSpellId", mayCastSpellId)
                put("chosenWillCastSpellId", willCastSpellId)
                put("chosenStatModType", cleanStatMod)
                put("initiatorAccepted", false)
                put("partnerAccepted", false)
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("pet_hatch_sessions").document(session.id).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun acceptPetHatchSession(
        me: WizardSave,
        session: PetHatchSession
    ): Result<Boolean> {
        val path = "pet_hatch_sessions/${session.id}"
        return try {
            val uid = requireUserId()
            require(me.id.isNotBlank()) { "Missing active wizard slot." }
            val isInitiator = uid == session.initiatorId
            check(isInitiator || uid == session.partnerId) { "Not a participant in this Hatch." }
            val myPetId = if (isInitiator) session.initiatorPetId else me.equippedPetId
            val myAffinity = me.petAffinityFor(myPetId)
            require(myAffinity >= SpellCatalog.MAX_PET_AFFINITY) {
                "Your pet must reach 100/100 Affinity before hatching ($myAffinity/100)."
            }

            val ref = db.collection("pet_hatch_sessions").document(session.id)
            val completing = if (isInitiator) session.partnerAccepted else session.initiatorAccepted

            db.runTransaction { tx ->
                val snap = tx.get(ref)
                if (!snap.exists()) throw IllegalStateException("Hatch session disappeared.")
                val status = snap.getString("status") ?: "open"
                if (status != "open") return@runTransaction false
                val initAcc = snap.getBoolean("initiatorAccepted") ?: false
                val partAcc = snap.getBoolean("partnerAccepted") ?: false
                val willComplete = if (isInitiator) partAcc else initAcc
                val updates = buildMap<String, Any> {
                    if (isInitiator) {
                        put("initiatorPetId", myPetId)
                        put("initiatorAccepted", true)
                    } else {
                        put("partnerPetId", myPetId)
                        put("partnerAccepted", true)
                    }
                    if (willComplete) put("status", "completed")
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                tx.update(ref, updates)
                willComplete
            }.await()
            Result.success(completing)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimCompletedPetHatch(
        me: WizardSave,
        session: PetHatchSession
    ): Result<HatchedPetTrait?> {
        val path = "pet_hatch_sessions/${session.id}"
        return try {
            val uid = requireUserId()
            require(me.id.isNotBlank()) { "Missing active wizard slot." }
            val hatchRef = db.collection("pet_hatch_sessions").document(session.id)
            val wizRef = wizardSlotRef(uid, me.id)

            val appliedTrait = db.runTransaction { tx ->
                val hSnap = tx.get(hatchRef)
                val wSnap = tx.get(wizRef)
                if (!hSnap.exists() || !wSnap.exists()) return@runTransaction null
                if ((hSnap.getString("status") ?: "open") != "completed") return@runTransaction null
                @Suppress("UNCHECKED_CAST")
                val claimed = (hSnap.get("claimedByIds") as? List<String>).orEmpty()
                if (claimed.contains(uid)) return@runTransaction null

                val isInit = (hSnap.getString("initiatorId") == uid)
                val myPetId = if (isInit) {
                    hSnap.getString("initiatorPetId") ?: me.equippedPetId
                } else {
                    hSnap.getString("partnerPetId") ?: me.equippedPetId
                }
                val otherPetId = if (isInit) {
                    hSnap.getString("partnerPetId") ?: "pet_phoenix"
                } else {
                    hSnap.getString("initiatorPetId") ?: "pet_imp"
                }
                val otherPetName = SpellCatalog.getGear(otherPetId).name
                val rawMc = hSnap.getString("chosenMayCastSpellId").orEmpty()
                val rawWc = hSnap.getString("chosenWillCastSpellId").orEmpty()
                val mcSpellId = SpellCatalog.resolveHatchSpellId(rawMc, forWillCast = false)
                    .ifBlank { SpellCatalog.getGear(otherPetId).mayCastAbilities.firstOrNull()?.spellId ?: "fire_cat" }
                val wcSpellId = SpellCatalog.resolveHatchSpellId(rawWc, forWillCast = true)
                    .ifBlank { SpellCatalog.getGear(otherPetId).willCastAbilities.firstOrNull()?.spellId ?: "fire_blade" }
                val statMod = SpellCatalog.PetStatModType.fromKey(hSnap.getString("chosenStatModType"))
                val mcSpellName = SpellCatalog.getSpell(mcSpellId).name
                val wcSpellName = SpellCatalog.getSpell(wcSpellId).name

                val trait = HatchedPetTrait(
                    mayCastSpellId = mcSpellId,
                    mayCastLabel = "Hatched $mcSpellName",
                    mayCastChance = 22,
                    willCastSpellId = wcSpellId,
                    willCastLabel = "Hatched $wcSpellName",
                    willCastCooldown = 3,
                    statBonusType = statMod.key,
                    statBonusValue = statMod.bonusValue,
                    hatchedFromPetName = otherPetName
                )

                @Suppress("UNCHECKED_CAST")
                val existingTraits = (wSnap.get("hatchedPetTraits") as? Map<String, Any>).orEmpty().toMutableMap()
                existingTraits[myPetId] = trait.toMap()

                tx.update(
                    hatchRef,
                    mapOf(
                        "claimedByIds" to FieldValue.arrayUnion(uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                tx.update(
                    wizRef,
                    mapOf(
                        "hatchedPetTraits" to existingTraits,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                trait
            }.await()
            Result.success(appliedTrait)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelPetHatchSession(hatchId: String): Result<Unit> {
        val path = "pet_hatch_sessions/$hatchId"
        return try {
            requireUserId()
            db.collection("pet_hatch_sessions").document(hatchId).update(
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

    suspend fun cleanupStaleSocialDocs(userId: String) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() && it == userId } ?: return
        val nowMs = System.currentTimeMillis()
        val chatTtlMs = 12L * 60L * 60L * 1000L
        val refsToDelete = mutableListOf<com.google.firebase.firestore.DocumentReference>()
        try {
            db.collection("friendships")
                .whereArrayContains("participantIds", uid)
                .get()
                .await()
                .documents
                .filter { it.getString("status") == "declined" }
                .forEach { refsToDelete.add(it.reference) }

            db.collection("bazaar_offers")
                .whereEqualTo("sellerId", uid)
                .get()
                .await()
                .documents
                .filter { doc ->
                    val status = doc.getString("status").orEmpty()
                    status == "cancelled" || status == "claimed"
                }
                .forEach { refsToDelete.add(it.reference) }

            db.collection("trades")
                .whereArrayContains("participantIds", uid)
                .get()
                .await()
                .documents
                .filter { doc ->
                    val status = doc.getString("status").orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    val participants = (doc.get("participantIds") as? List<String>).orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    val applied = (doc.get("appliedByIds") as? List<String>).orEmpty()
                    status == "cancelled" ||
                        (status == "completed" && participants.isNotEmpty() && applied.containsAll(participants))
                }
                .forEach { refsToDelete.add(it.reference) }

            db.collection("pet_hatch_sessions")
                .whereArrayContains("participantIds", uid)
                .get()
                .await()
                .documents
                .filter { doc ->
                    val status = doc.getString("status").orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    val participants = (doc.get("participantIds") as? List<String>).orEmpty()
                    @Suppress("UNCHECKED_CAST")
                    val claimed = (doc.get("claimedByIds") as? List<String>).orEmpty()
                    status == "cancelled" ||
                        (status == "completed" && participants.isNotEmpty() && claimed.containsAll(participants))
                }
                .forEach { refsToDelete.add(it.reference) }

            db.collection("commons_messages")
                .whereEqualTo("authorId", uid)
                .get()
                .await()
                .documents
                .filter { doc ->
                    val ts = doc.getTimestamp("createdAt")?.toDate()?.time
                    ts != null && (nowMs - ts) > chatTtlMs
                }
                .forEach { refsToDelete.add(it.reference) }

            refsToDelete
                .distinctBy { it.path }
                .chunked(200)
                .forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it) }
                    batch.commit().await()
                }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort cleanup of stale social artifacts
        }
    }
}
