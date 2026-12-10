package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.functions.FirebaseFunctionsException
import com.google.firebase.functions.functions
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

sealed interface ServerCallOutcome {
    data class Verified(val data: Map<String, Any?>) : ServerCallOutcome
    data class Rejected(val message: String) : ServerCallOutcome
    data class Unavailable(val reason: String) : ServerCallOutcome
}

/**
 * Invokes Cloud Functions v2 callables protected by Firebase App Check.
 * - If Cloud Functions are deployed on Blaze and return success/rejection, that result is authoritative.
 * - If Functions are not yet deployed (UNIMPLEMENTED / NOT_FOUND), callers can fall back to
 *   Firestore rules-validated transactions without breaking offline/Spark testing.
 */
class ServerAuthorityClient {
    private val functions = Firebase.functions("us-central1")

    suspend fun claimDuelRewards(
        wizardId: String,
        battleId: String?,
        enemyId: String,
        partySize: Int,
        claimedXp: Int,
        claimedGold: Int,
        tcDropId: String?,
        gearDropId: String?,
        furnitureDropId: String?,
        castleDropId: String?
    ): ServerCallOutcome = callFunction(
        name = "claimDuelRewards",
        payload = buildMap {
            put("wizardId", wizardId)
            if (battleId != null) put("battleId", battleId)
            put("enemyId", enemyId)
            put("partySize", partySize)
            put("claimedXp", claimedXp)
            put("claimedGold", claimedGold)
            if (tcDropId != null) put("tcDropId", tcDropId)
            if (gearDropId != null) put("gearDropId", gearDropId)
            if (furnitureDropId != null) put("furnitureDropId", furnitureDropId)
            if (castleDropId != null) put("castleDropId", castleDropId)
        }
    )

    suspend fun purchaseCatalogItem(
        wizardId: String,
        category: String,
        itemId: String
    ): ServerCallOutcome = callFunction(
        name = "purchaseCatalogItem",
        payload = mapOf(
            "wizardId" to wizardId,
            "category" to category,
            "itemId" to itemId
        )
    )

    suspend fun completeGearTrade(
        tradeId: String,
        initiatorWizardId: String? = null,
        partnerWizardId: String? = null
    ): ServerCallOutcome = callFunction(
        name = "completeGearTrade",
        payload = buildMap {
            put("tradeId", tradeId)
            if (!initiatorWizardId.isNullOrBlank()) put("initiatorWizardId", initiatorWizardId)
            if (!partnerWizardId.isNullOrBlank()) put("partnerWizardId", partnerWizardId)
        }
    )

    @Suppress("UNCHECKED_CAST")
    private suspend fun callFunction(
        name: String,
        payload: Map<String, Any>
    ): ServerCallOutcome {
        return try {
            val res = functions.getHttpsCallable(name).call(payload).await()
            val map = (res.getData() as? Map<String, Any?>).orEmpty()
            ServerCallOutcome.Verified(map)
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFunctionsException) {
            when (e.code) {
                FirebaseFunctionsException.Code.INVALID_ARGUMENT,
                FirebaseFunctionsException.Code.FAILED_PRECONDITION,
                FirebaseFunctionsException.Code.PERMISSION_DENIED,
                FirebaseFunctionsException.Code.RESOURCE_EXHAUSTED,
                FirebaseFunctionsException.Code.ALREADY_EXISTS,
                FirebaseFunctionsException.Code.UNAUTHENTICATED -> {
                    Log.w(TAG, "Server rejected $name [${e.code}]: ${e.message}")
                    ServerCallOutcome.Rejected(e.message ?: "Server validation denied action.")
                }
                else -> {
                    Log.d(TAG, "Cloud Function $name unavailable [${e.code}], using rules-validated fallback.")
                    ServerCallOutcome.Unavailable(e.message ?: e.code.name)
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "Cloud Function $name fallback: ${e.message}")
            ServerCallOutcome.Unavailable(e.message ?: "Functions unreachable")
        }
    }

    companion object {
        private const val TAG = "ServerAuthority"
    }
}
