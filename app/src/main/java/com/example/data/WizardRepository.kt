package com.example.data

import com.example.model.AccountSettings
import com.example.model.CoopDuelBattle
import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.WizardAppearance
import com.example.model.WizardAppearanceCatalog
import com.example.model.WizardSave
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.GoogleAuthProvider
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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import java.security.MessageDigest

sealed interface AccountDeletionResult {
    data object Completed : AccountDeletionResult
    data object RequiresRecentLogin : AccountDeletionResult
    data class Failed(val message: String) : AccountDeletionResult
}

class WizardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private val presenceWriteMutex = Mutex()

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun safePublicWizardName(raw: String): String {
        val cleaned = raw.trim().take(24)
        return if (cleaned.length >= 2) cleaned else "Wizard"
    }

    private fun hasValidAccountSettingsBase(snap: DocumentSnapshot, uid: String): Boolean {
        return snap.exists() &&
            snap.getString("userId") == uid &&
            snap.getTimestamp("createdAt") != null &&
            snap.getBoolean("requiresDeletionCode") != null &&
            snap.getString("deletionCodeHash") != null &&
            snap.getString("activeWizardId") != null
    }

    private fun hasValidPublicWizardBase(snap: DocumentSnapshot, uid: String): Boolean {
        return snap.exists() &&
            snap.getString("userId") == uid &&
            snap.getTimestamp("createdAt") != null &&
            snap.getString("currentZone") != null &&
            snap.getString("statusText") != null &&
            snap.getBoolean("lookingForSocial") != null
    }

    private fun accountSettingsRef(uid: String) =
        db.collection("users").document(uid).collection("account").document("settings")

    private fun wizardsCol(uid: String) =
        db.collection("users").document(uid).collection("wizards")

    private fun wizardDocRef(uid: String, wizardId: String) =
        wizardsCol(uid).document(wizardId)

    /**
     * Migrates any legacy single-character `/users/{uid}` document from before the 7-slot update
     * into `/users/{uid}/wizards/slot_1` and creates `/users/{uid}/account/settings` with
     * `requiresDeletionCode = false` so existing pre-update test accounts can request full deletion
     * without a security code.
     */
    suspend fun ensureAccountMigrated(userId: String) {
        val uid = requireUserId()
        if (uid != userId) return
        val settingsSnap = accountSettingsRef(uid).get().await()
        if (settingsSnap.exists()) return

        val legacyRef = db.collection("users").document(uid)
        val legacySnap = legacyRef.get().await()
        if (legacySnap.exists()) {
            val legacySave = legacySnap.toObject(
                WizardSave::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
            if (legacySave != null) {
                val migratedSave = legacySave.copy(
                    userId = uid,
                    equippedPinId = legacySave.equippedPinId.ifBlank { "pin_none" },
                    equippedCastleId = legacySave.equippedCastleId.ifBlank { "castle_dorm" },
                    ownedCastleIds = legacySave.ownedCastleIds.ifEmpty { listOf("castle_dorm") },
                    ownedFurnitureIds = legacySave.ownedFurnitureIds.ifEmpty { listOf("furn_rug") },
                    placedFurnitureIds = legacySave.placedFurnitureIds.ifEmpty { listOf("furn_rug") }
                )
                val migratedSettings = AccountSettings(
                    userId = uid,
                    requiresDeletionCode = false,
                    deletionCodeHash = "",
                    activeWizardId = "slot_1"
                )
                val batch = db.batch()
                batch.set(wizardDocRef(uid, "slot_1"), migratedSave.toCreateMap())
                batch.set(accountSettingsRef(uid), migratedSettings.toCreateMap())
                batch.delete(legacyRef)
                batch.commit().await()
            }
        }
    }

    fun observeAccountSettings(userId: String): Flow<AccountSettings?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val docRef = accountSettingsRef(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        AccountSettings::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeWizards(userId: String): Flow<List<WizardSave>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val colRef = wizardsCol(uid)
        emitAll(
            colRef.snapshots()
                .map { snap ->
                    snap.documents.mapNotNull { doc ->
                        doc.toObject(WizardSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                            ?.copy(id = doc.id)
                    }.sortedBy { it.id }
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, colRef.path)
                    }
                    throw error
                }
        )
    }

    suspend fun selectActiveWizard(userId: String, wizard: WizardSave): Result<Unit> {
        var path = "users/$userId/account/settings"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user write." }
            presenceWriteMutex.withLock {
                val settingsRef = accountSettingsRef(uid)
                val settingsSnap = settingsRef.get().await()
                val pubRef = db.collection("public_wizards").document(uid)
                val pubSnap = pubRef.get().await()

                val settingsCanUpdate = hasValidAccountSettingsBase(settingsSnap, uid)
                if (settingsSnap.exists() && !settingsCanUpdate) {
                    val savedTutorial = settingsSnap.getBoolean("tutorialCompleted") ?: false
                    val savedRequiresCode = settingsSnap.getBoolean("requiresDeletionCode") ?: false
                    val savedCodeHash = settingsSnap.getString("deletionCodeHash") ?: ""
                    val savedReqMs = (settingsSnap.get("deletionRequestedAtMs") as? Number)?.toLong()
                    val savedSchedMs = (settingsSnap.get("deletionScheduledForMs") as? Number)?.toLong()
                    settingsRef.delete().await()
                    settingsRef.set(
                        AccountSettings(
                            userId = uid,
                            requiresDeletionCode = savedRequiresCode,
                            deletionCodeHash = savedCodeHash.take(128),
                            deletionRequestedAtMs = savedReqMs,
                            deletionScheduledForMs = savedSchedMs,
                            activeWizardId = wizard.id.take(64),
                            tutorialCompleted = savedTutorial
                        ).toCreateMap()
                    ).await()
                }

                val pubCanUpdate = hasValidPublicWizardBase(pubSnap, uid)
                if (pubSnap.exists() && !pubCanUpdate) {
                    path = "public_wizards/$uid"
                    pubRef.delete().await()
                }

                val batch = db.batch()
                if (settingsCanUpdate) {
                    batch.update(
                        settingsRef,
                        mapOf(
                            "activeWizardId" to wizard.id.take(64),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else if (!settingsSnap.exists()) {
                    batch.set(
                        settingsRef,
                        AccountSettings(
                            userId = uid,
                            requiresDeletionCode = false,
                            deletionCodeHash = "",
                            activeWizardId = wizard.id.take(64)
                        ).toCreateMap()
                    )
                }
                path = "public_wizards/$uid"
                writePublicWizardDoc(
                    batch = batch,
                    uid = uid,
                    wizard = wizard,
                    exists = pubCanUpdate,
                    zoneName = "Starfall Plaza"
                )
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun createWizard(
        userId: String,
        wizardName: String,
        school: MagicSchool,
        appearance: WizardAppearance = WizardAppearance(),
        newAccountDeletionCode: String? = null
    ): Result<String> {
        val cleanName = wizardName.trim()
        val path = "users/$userId/wizards"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(cleanName.length in 2..24) { "Wizard name must be 2 to 24 characters." }

            val existingWizards = wizardsCol(uid).get().await()
            require(existingWizards.size() < MAX_WIZARDS) { "Maximum of $MAX_WIZARDS wizards reached." }

            val existingIds = existingWizards.documents.map { it.id }.toSet()
            val slotId = (1..MAX_WIZARDS).map { "slot_$it" }.firstOrNull { !existingIds.contains(it) }
                ?: "slot_${System.currentTimeMillis()}"

            val settingsRef = accountSettingsRef(uid)
            val settingsSnap = settingsRef.get().await()
            val cleanCode = newAccountDeletionCode?.trim().orEmpty()
            if (!settingsSnap.exists() && cleanCode.isNotEmpty()) {
                require(cleanCode.length in 4..16) {
                    "Optional Deletion Security Code must be 4 to 16 characters."
                }
            }

            val save = WizardSave(
                id = slotId,
                userId = uid,
                wizardName = cleanName,
                school = school.name,
                level = 1L,
                xp = 0L,
                gold = 350L,
                maxHp = school.baseHp.toLong() + 130L,
                currentHp = school.baseHp.toLong() + 130L,
                maxMana = 55L,
                currentMana = 55L,
                powerPipChance = 10L,
                accuracyBonus = 6L,
                wins = 0L,
                equippedHatId = "hat_apprentice",
                equippedRobeId = "robe_apprentice",
                equippedWandId = "wand_ember",
                equippedPetId = "pet_imp",
                equippedPinId = "pin_none",
                equippedCastleId = "castle_dorm",
                learnedSpellIds = SpellCatalog.starterLearnedFor(school),
                deckSpellIds = SpellCatalog.starterDeckFor(school),
                treasureCards = SpellCatalog.starterTreasureCardsFor(school),
                completedQuestIds = emptyList(),
                ownedGearIds = listOf("hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp", "pin_none"),
                discoveredGearIds = listOf("hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp"),
                ownedCastleIds = listOf("castle_dorm"),
                ownedFurnitureIds = listOf("furn_rug"),
                placedFurnitureIds = listOf("furn_rug"),
                skinToneIndex = appearance.skinToneIndex.coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex).toLong(),
                hairStyleIndex = appearance.hairStyleIndex.coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex).toLong(),
                hairColorIndex = appearance.hairColorIndex.coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex).toLong(),
                hatStyleIndex = appearance.hatStyleIndex.coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex).toLong(),
                robeTrimColorIndex = appearance.robeTrimColorIndex.coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex).toLong(),
                hatColorIndex = (appearance.hatColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1).toLong(),
                robeColorIndex = (appearance.robeColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1).toLong(),
                wandColorIndex = (appearance.wandColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1).toLong(),
                petColorIndex = (appearance.petColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1).toLong(),
                isFemale = appearance.isFemale
            )

            val publicSnap = db.collection("public_wizards").document(uid).get().await()
            val batch = db.batch()
            batch.set(wizardDocRef(uid, slotId), save.toCreateMap())
            if (!settingsSnap.exists()) {
                val hasCode = cleanCode.isNotEmpty()
                batch.set(
                    settingsRef,
                    AccountSettings(
                        userId = uid,
                        requiresDeletionCode = hasCode,
                        deletionCodeHash = if (hasCode) sha256(cleanCode) else "",
                        activeWizardId = slotId
                    ).toCreateMap()
                )
            } else {
                batch.update(
                    settingsRef,
                    mapOf(
                        "activeWizardId" to slotId,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            writePublicWizardDoc(batch, uid, save, exists = publicSnap.exists())
            batch.commit().await()
            Result.success(slotId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteWizard(userId: String, wizardId: String): Result<Unit> {
        val path = "users/$userId/wizards/$wizardId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user delete." }
            val allDocs = wizardsCol(uid).get().await().documents
            val remaining = allDocs.filter { it.id != wizardId }
            val nextWizard = remaining.firstOrNull()
                ?.toObject(WizardSave::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?.copy(id = remaining.first().id)

            val settingsRef = accountSettingsRef(uid)
            val settingsSnap = settingsRef.get().await()
            val pubSnap = db.collection("public_wizards").document(uid).get().await()

            leaveOrCancelActiveBattlesOnDelete(uid, nextWizard?.wizardName ?: "Wizard")

            val batch = db.batch()
            batch.delete(wizardDocRef(uid, wizardId))
            if (settingsSnap.exists()) {
                batch.update(
                    settingsRef,
                    mapOf(
                        "activeWizardId" to (nextWizard?.id ?: ""),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            if (nextWizard != null) {
                writePublicWizardDoc(batch, uid, nextWizard, exists = pubSnap.exists(), lookingForSocial = false)
            } else if (pubSnap.exists()) {
                batch.delete(db.collection("public_wizards").document(uid))
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun leaveOrCancelActiveBattlesOnDelete(uid: String, fallbackName: String) {
        try {
            val activeDocs = db.collection("duel_battles")
                .whereArrayContains("participantIds", uid)
                .get()
                .await()
                .documents
            for (doc in activeDocs) {
                val battle = CoopDuelBattle.fromSnapshot(doc) ?: continue
                if (battle.status != "active") continue
                val ref = doc.reference
                db.runTransaction { tx ->
                    val snap = tx.get(ref)
                    val cur = CoopDuelBattle.fromSnapshot(snap) ?: return@runTransaction
                    if (cur.status != "active" || !cur.participantIds.contains(uid)) return@runTransaction
                    if (cur.participantIds.size <= 1) {
                        if (cur.hostId == uid) {
                            tx.delete(ref)
                        } else {
                            tx.update(
                                ref,
                                mapOf(
                                    "status" to "cancelled",
                                    "joinable" to false,
                                    "updatedAt" to FieldValue.serverTimestamp()
                                )
                            )
                        }
                    } else {
                        val remainingIds = cur.participantIds.filterNot { it == uid }
                        val remainingPlayers = cur.players.filterKeys { it != uid }
                        val remainingActions = cur.pendingActions.filterKeys { it != uid }
                        val nextHostId = if (cur.hostId == uid) {
                            cur.orderedPlayers.firstOrNull { it.userId != uid }?.userId ?: remainingIds.first()
                        } else {
                            cur.hostId
                        }
                        val cap = cur.maxPlayers.coerceIn(4, 8)
                        val leaverName = cur.players[uid]?.wizardName?.ifBlank { fallbackName } ?: fallbackName
                        val nextLog = (listOf("$leaverName left the Duel Circle.") + cur.combatLog).take(16)
                        tx.update(
                            ref,
                            mapOf(
                                "participantIds" to remainingIds,
                                "players" to remainingPlayers.mapValues { it.value.toMap() },
                                "pendingActions" to remainingActions.mapValues { it.value.toMap() },
                                "hostId" to nextHostId,
                                "joinable" to (remainingIds.size < cap),
                                "combatLog" to nextLog,
                                "updatedAt" to FieldValue.serverTimestamp()
                            )
                        )
                    }
                }.await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort cleanup so wizard deletion still completes
        }
    }

    suspend fun updateWizardFields(
        userId: String,
        wizardId: String,
        fields: Map<String, Any>,
        publicPatch: Map<String, Any>? = null
    ): Result<Unit> {
        var path = "users/$userId/wizards/$wizardId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user write." }
            require(wizardId.isNotBlank()) { "Missing active wizard slot ID." }

            val safePayload = fields.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }

            db.collection("users").document(uid).collection("wizards").document(wizardId)
                .update(safePayload).await()

            if (!publicPatch.isNullOrEmpty()) {
                path = "public_wizards/$uid"
                val safePublic = publicPatch.toMutableMap().apply {
                    remove("id")
                    remove("userId")
                    remove("createdAt")
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                presenceWriteMutex.withLock {
                    val pubRef = db.collection("public_wizards").document(uid)
                    val pubSnap = pubRef.get().await()
                    if (pubSnap.exists() && hasValidPublicWizardBase(pubSnap, uid)) {
                        pubRef.update(safePublic).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePublicStatus(
        userId: String,
        statusText: String,
        currentZone: String
    ): Result<Unit> {
        val path = "public_wizards/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user write." }
            val trimmed = statusText.trim().take(100)
            val zone = currentZone.trim().take(40).ifBlank { "Starfall Plaza" }
            val pubRef = db.collection("public_wizards").document(uid)
            if (pubRef.get().await().exists()) {
                pubRef.update(
                    mapOf(
                        "statusText" to trimmed,
                        "currentZone" to zone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePublicPresence(
        userId: String,
        wizard: WizardSave,
        currentZone: String,
        estateOwnerId: String,
        posX: Float,
        posZ: Float,
        posYaw: Float,
        walkSpeed: Float
    ): Result<Unit> {
        val path = "public_wizards/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user write." }
            presenceWriteMutex.withLock {
                val pubRef = db.collection("public_wizards").document(uid)
                val pubSnap = pubRef.get().await()
                if (pubSnap.exists()) {
                    val safeZone = currentZone.trim().take(40).ifBlank { "Starfall Plaza" }
                    val safeX = if (posX.isFinite()) posX.toDouble().coerceIn(-39.5, 39.5) else 0.0
                    val safeZ = if (posZ.isFinite()) posZ.toDouble().coerceIn(-39.5, 39.5) else 3.8
                    val safeYaw = if (posYaw.isFinite()) (((posYaw % 360f) + 360f) % 360f).toDouble() else 180.0
                    val safeWalk = if (walkSpeed.isFinite()) walkSpeed.toDouble().coerceIn(0.0, 2.0) else 0.0
                    val presenceFields = mapOf(
                        "wizardName" to safePublicWizardName(wizard.wizardName),
                        "school" to wizard.magicSchool.name,
                        "level" to wizard.level.coerceIn(1L, 100L),
                        "wins" to wizard.wins.coerceIn(0L, 1_000_000L),
                        "statusText" to "Exploring $safeZone".take(100),
                        "currentZone" to safeZone,
                        "lookingForSocial" to true,
                        "featuredTcCount" to wizard.treasureCards.size.toLong().coerceIn(0L, 50L),
                        "estateOwnerId" to estateOwnerId.take(128),
                        "posX" to safeX,
                        "posZ" to safeZ,
                        "posYaw" to safeYaw,
                        "walkSpeed" to safeWalk,
                        "equippedHatId" to wizard.equippedHatId.ifBlank { "hat_apprentice" }.take(64),
                        "equippedRobeId" to wizard.equippedRobeId.ifBlank { "robe_apprentice" }.take(64),
                        "equippedWandId" to wizard.equippedWandId.ifBlank { "wand_ember" }.take(64),
                        "equippedPetId" to wizard.equippedPetId.ifBlank { "pet_imp" }.take(64),
                        "cosmeticHatId" to wizard.cosmeticHatId.take(64),
                        "cosmeticRobeId" to wizard.cosmeticRobeId.take(64),
                        "cosmeticWandId" to wizard.cosmeticWandId.take(64),
                        "skinToneIndex" to wizard.skinToneIndex.coerceIn(0L, 10L),
                        "hairStyleIndex" to wizard.hairStyleIndex.coerceIn(0L, 10L),
                        "hairColorIndex" to wizard.hairColorIndex.coerceIn(0L, 10L),
                        "hatStyleIndex" to wizard.hatStyleIndex.coerceIn(0L, 10L),
                        "robeTrimColorIndex" to wizard.robeTrimColorIndex.coerceIn(0L, 10L),
                        "hatColorIndex" to wizard.hatColorIndex.coerceIn(-1L, 15L),
                        "robeColorIndex" to wizard.robeColorIndex.coerceIn(-1L, 15L),
                        "wandColorIndex" to wizard.wandColorIndex.coerceIn(-1L, 15L),
                        "petColorIndex" to wizard.petColorIndex.coerceIn(-1L, 15L),
                        "equippedPetName" to wizard.petDisplayName().take(32),
                        "isFemale" to wizard.isFemale,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (hasValidPublicWizardBase(pubSnap, uid)) {
                        pubRef.update(presenceFields).await()
                    } else {
                        pubRef.delete().await()
                        pubRef.set(
                            presenceFields + mapOf(
                                "userId" to uid,
                                "createdAt" to FieldValue.serverTimestamp()
                            )
                        ).await()
                    }
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setPublicPresenceOffline(userId: String) {
        try {
            val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return
            if (uid != userId) return
            val pubRef = db.collection("public_wizards").document(uid)
            if (pubRef.get().await().exists()) {
                pubRef.update(
                    mapOf(
                        "lookingForSocial" to false,
                        "walkSpeed" to 0.0,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort offline mark during sign-out or backgrounding
        }
    }

    suspend fun requestFullDataDeletion(
        userId: String,
        enteredSecurityCode: String?
    ): Result<Long> {
        val path = "users/$userId/account/settings"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val settingsRef = accountSettingsRef(uid)
            val snap = settingsRef.get().await()
            val nowMs = System.currentTimeMillis()
            val scheduledMs = nowMs + DELETION_DELAY_MS

            if (snap.exists()) {
                val settings = snap.toObject(AccountSettings::class.java)
                    ?: AccountSettings(userId = uid)
                if (settings.requiresDeletionCode) {
                    val code = enteredSecurityCode?.trim().orEmpty()
                    require(code.isNotEmpty() && sha256(code) == settings.deletionCodeHash) {
                        "Invalid Security Code. Please check the code you set when enrolling."
                    }
                }
                settingsRef.update(
                    mapOf(
                        "deletionRequestedAtMs" to nowMs,
                        "deletionScheduledForMs" to scheduledMs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                // Pre-update account with no settings document yet: no code required.
                val newSettings = AccountSettings(
                    userId = uid,
                    requiresDeletionCode = false,
                    deletionCodeHash = "",
                    deletionRequestedAtMs = nowMs,
                    deletionScheduledForMs = scheduledMs,
                    activeWizardId = ""
                )
                settingsRef.set(newSettings.toCreateMap()).await()
            }
            Result.success(scheduledMs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelFullDataDeletion(userId: String): Result<Unit> {
        val path = "users/$userId/account/settings"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val ref = accountSettingsRef(uid)
            if (ref.get().await().exists()) {
                ref.update(
                    mapOf(
                        "deletionRequestedAtMs" to null,
                        "deletionScheduledForMs" to null,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markTutorialCompleted(userId: String): Result<Unit> {
        val path = "users/$userId/account/settings"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            presenceWriteMutex.withLock {
                val ref = accountSettingsRef(uid)
                val snap = ref.get().await()
                if (hasValidAccountSettingsBase(snap, uid)) {
                    ref.update(
                        mapOf(
                            "tutorialCompleted" to true,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    val savedRequiresCode = snap.getBoolean("requiresDeletionCode") ?: false
                    val savedCodeHash = snap.getString("deletionCodeHash") ?: ""
                    val savedActiveId = snap.getString("activeWizardId")?.takeIf { it.isNotBlank() } ?: "slot_1"
                    val savedReqMs = (snap.get("deletionRequestedAtMs") as? Number)?.toLong()
                    val savedSchedMs = (snap.get("deletionScheduledForMs") as? Number)?.toLong()
                    if (snap.exists()) {
                        ref.delete().await()
                    }
                    ref.set(
                        AccountSettings(
                            userId = uid,
                            requiresDeletionCode = savedRequiresCode,
                            deletionCodeHash = savedCodeHash.take(128),
                            deletionRequestedAtMs = savedReqMs,
                            deletionScheduledForMs = savedSchedMs,
                            activeWizardId = savedActiveId.take(64),
                            tutorialCompleted = true
                        ).toCreateMap()
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun reauthenticateWithGoogleIdToken(idToken: String): Result<Unit> {
        return try {
            val user = auth.currentUser ?: throw IllegalStateException("Not signed in.")
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            user.reauthenticate(credential).await()
            user.getIdToken(true).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Permanently deletes all user data across private wizard slots, account settings,
     * legacy root user doc, public profile, chat messages, friendships, bazaar offers, trades,
     * hosted duel battles, and finally deletes the Firebase Auth account itself so even
     * signing back in with the same Google email starts a fresh account.
     */
    suspend fun executeExpiredAccountDeletion(userId: String): AccountDeletionResult {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            val currentUser = auth.currentUser
                ?: return AccountDeletionResult.Failed("Not signed in.")

            // Check session freshness before deleting Firestore data so Auth.delete() won't be blocked afterward
            val lastSignInMs = currentUser.metadata?.lastSignInTimestamp ?: 0L
            if (lastSignInMs > 0L && (System.currentTimeMillis() - lastSignInMs) > 4L * 60L * 1000L) {
                return AccountDeletionResult.RequiresRecentLogin
            }

            try {
                currentUser.getIdToken(true).await()
            } catch (_: Exception) {
            }

            val refsToDelete = mutableListOf<com.google.firebase.firestore.DocumentReference>()

            wizardsCol(uid).get().await().documents.forEach { refsToDelete.add(it.reference) }
            db.collection("users").document(uid).collection("account").get().await().documents
                .forEach { refsToDelete.add(it.reference) }

            val legacyRef = db.collection("users").document(uid)
            if (legacyRef.get().await().exists()) refsToDelete.add(legacyRef)

            val publicRef = db.collection("public_wizards").document(uid)
            if (publicRef.get().await().exists()) refsToDelete.add(publicRef)

            db.collection("commons_messages").whereEqualTo("authorId", uid).get().await().documents
                .forEach { refsToDelete.add(it.reference) }
            db.collection("friendships").whereArrayContains("participantIds", uid).get().await().documents
                .forEach { refsToDelete.add(it.reference) }
            db.collection("bazaar_offers").whereEqualTo("sellerId", uid).get().await().documents
                .forEach { refsToDelete.add(it.reference) }
            db.collection("trades").whereArrayContains("participantIds", uid).get().await().documents
                .forEach { refsToDelete.add(it.reference) }
            db.collection("pet_hatch_sessions").whereArrayContains("participantIds", uid).get().await().documents
                .forEach { refsToDelete.add(it.reference) }
            db.collection("duel_battles").whereArrayContains("participantIds", uid).get().await().documents
                .filter { it.getString("hostId") == uid }
                .forEach { refsToDelete.add(it.reference) }

            refsToDelete
                .distinctBy { it.path }
                .chunked(400)
                .forEach { chunk ->
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it) }
                    batch.commit().await()
                }

            try {
                currentUser.delete().await()
            } catch (recentEx: FirebaseAuthRecentLoginRequiredException) {
                return AccountDeletionResult.RequiresRecentLogin
            }
            AccountDeletionResult.Completed
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseAuthRecentLoginRequiredException) {
            AccountDeletionResult.RequiresRecentLogin
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            AccountDeletionResult.Failed(e.localizedMessage ?: "Could not finalize scheduled account deletion.")
        }
    }

    suspend fun cleanupOrphanedPublicPresenceIfNoWizards(userId: String) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() && it == userId } ?: return
        try {
            val wizSnap = wizardsCol(uid).limit(1).get().await()
            if (wizSnap.isEmpty) {
                val pubRef = db.collection("public_wizards").document(uid)
                if (pubRef.get().await().exists()) {
                    pubRef.delete().await()
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort presence cleanup
        }
    }

    private suspend fun syncPublicWizardInBatch(
        batch: com.google.firebase.firestore.WriteBatch,
        uid: String,
        wizard: WizardSave,
        zoneName: String
    ) {
        val pubSnap = db.collection("public_wizards").document(uid).get().await()
        writePublicWizardDoc(batch, uid, wizard, exists = pubSnap.exists(), zoneName = zoneName)
    }

    private fun writePublicWizardDoc(
        batch: com.google.firebase.firestore.WriteBatch,
        uid: String,
        wizard: WizardSave,
        exists: Boolean,
        zoneName: String = "Starfall Plaza",
        lookingForSocial: Boolean = true
    ) {
        val ref = db.collection("public_wizards").document(uid)
        val safeZone = zoneName.trim().take(40).ifBlank { "Starfall Plaza" }
        val visualFields = mapOf(
            "wizardName" to safePublicWizardName(wizard.wizardName),
            "school" to wizard.magicSchool.name,
            "level" to wizard.level.coerceIn(1L, 100L),
            "wins" to wizard.wins.coerceIn(0L, 1_000_000L),
            "statusText" to "Exploring $safeZone".take(100),
            "featuredTcCount" to wizard.treasureCards.size.toLong().coerceIn(0L, 50L),
            "lookingForSocial" to lookingForSocial,
            "equippedHatId" to wizard.equippedHatId.ifBlank { "hat_apprentice" }.take(64),
            "equippedRobeId" to wizard.equippedRobeId.ifBlank { "robe_apprentice" }.take(64),
            "equippedWandId" to wizard.equippedWandId.ifBlank { "wand_ember" }.take(64),
            "equippedPetId" to wizard.equippedPetId.ifBlank { "pet_imp" }.take(64),
            "cosmeticHatId" to wizard.cosmeticHatId.take(64),
            "cosmeticRobeId" to wizard.cosmeticRobeId.take(64),
            "cosmeticWandId" to wizard.cosmeticWandId.take(64),
            "skinToneIndex" to wizard.skinToneIndex.coerceIn(0L, 10L),
            "hairStyleIndex" to wizard.hairStyleIndex.coerceIn(0L, 10L),
            "hairColorIndex" to wizard.hairColorIndex.coerceIn(0L, 10L),
            "hatStyleIndex" to wizard.hatStyleIndex.coerceIn(0L, 10L),
            "robeTrimColorIndex" to wizard.robeTrimColorIndex.coerceIn(0L, 10L),
            "hatColorIndex" to wizard.hatColorIndex.coerceIn(-1L, 15L),
            "robeColorIndex" to wizard.robeColorIndex.coerceIn(-1L, 15L),
            "wandColorIndex" to wizard.wandColorIndex.coerceIn(-1L, 15L),
            "petColorIndex" to wizard.petColorIndex.coerceIn(-1L, 15L),
            "equippedPetName" to wizard.petDisplayName().take(32),
            "isFemale" to wizard.isFemale
        )
        if (exists) {
            batch.update(
                ref,
                visualFields + mapOf("updatedAt" to FieldValue.serverTimestamp())
            )
        } else {
            batch.set(
                ref,
                visualFields + mapOf(
                    "userId" to uid,
                    "currentZone" to safeZone,
                    "posX" to 0.0,
                    "posZ" to 3.8,
                    "posYaw" to 180.0,
                    "walkSpeed" to 0.0,
                    "estateOwnerId" to "",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
    }

    companion object {
        const val MAX_WIZARDS = 7
        const val DELETION_DELAY_MS = 86_400_000L

        fun sha256(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            return digest.joinToString("") { "%02x".format(it) }
        }
    }
}
