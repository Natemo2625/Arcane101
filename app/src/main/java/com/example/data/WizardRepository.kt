package com.example.data

import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.WizardAppearance
import com.example.model.WizardAppearanceCatalog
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

class WizardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeWizardSave(userId: String): Flow<WizardSave?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch." }
        val docRef = db.collection("users").document(uid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        WizardSave::class.java,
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

    suspend fun createWizard(
        userId: String,
        wizardName: String,
        school: MagicSchool,
        appearance: WizardAppearance = WizardAppearance()
    ): Result<Unit> {
        val cleanName = wizardName.trim()
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch." }
            require(cleanName.length in 2..24) { "Wizard name must be 2 to 24 characters." }

            val save = WizardSave(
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
                learnedSpellIds = SpellCatalog.starterLearnedFor(school),
                deckSpellIds = SpellCatalog.starterDeckFor(school),
                treasureCards = SpellCatalog.starterTreasureCardsFor(school),
                completedQuestIds = emptyList(),
                ownedGearIds = listOf("hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp"),
                skinToneIndex = appearance.skinToneIndex.coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex).toLong(),
                hairStyleIndex = appearance.hairStyleIndex.coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex).toLong(),
                hairColorIndex = appearance.hairColorIndex.coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex).toLong(),
                hatStyleIndex = appearance.hatStyleIndex.coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex).toLong(),
                robeTrimColorIndex = appearance.robeTrimColorIndex.coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex).toLong()
            )

            val publicPayload = mapOf(
                "userId" to uid,
                "wizardName" to cleanName,
                "school" to school.name,
                "level" to 1L,
                "wins" to 0L,
                "statusText" to "New Initiate in Starfall Plaza!",
                "currentZone" to "Starfall Plaza",
                "lookingForSocial" to true,
                "featuredTcCount" to save.treasureCards.size.toLong(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(db.collection("users").document(uid), save.toCreateMap())
            batch.set(db.collection("public_wizards").document(uid), publicPayload)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWizardFields(
        userId: String,
        fields: Map<String, Any>,
        publicPatch: Map<String, Any>? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Refusing cross-user write." }

            val safePayload = fields.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }

            db.collection("users").document(uid).update(safePayload).await()

            if (!publicPatch.isNullOrEmpty()) {
                val safePublic = publicPatch.toMutableMap().apply {
                    remove("id")
                    remove("userId")
                    remove("createdAt")
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                db.collection("public_wizards").document(uid).update(safePublic).await()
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
            db.collection("public_wizards").document(uid).update(
                mapOf(
                    "statusText" to trimmed,
                    "currentZone" to zone,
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
