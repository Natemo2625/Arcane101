package com.example.data

import com.example.combat.CombatantState
import com.example.model.CoopDuelBattle
import com.example.model.CoopEnemyEffects
import com.example.model.CoopEnemySlot
import com.example.model.CoopPlayerSlot
import com.example.model.CoopRoundAction
import com.example.model.EnemyTemplate
import com.example.model.SpiralZone
import com.example.model.WizardSave
import com.example.model.WorldData
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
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

class CoopBattleRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before joining battles.")
    }

    private fun battleRef(battleId: String) = db.collection("duel_battles").document(battleId)

    private fun <T> Flow<T>.wrapCatch(op: OperationType, path: String, uid: String): Flow<T> =
        catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            val toLog = fsErr ?: (error as? Exception)
            if (toLog != null && auth.currentUser?.uid == uid) {
                handleFirestoreError(toLog, op, path)
            }
            throw error
        }

    fun observeOpenBattles(): Flow<List<CoopDuelBattle>> = flow {
        val uid = requireUserId()
        val path = "duel_battles"
        emitAll(
            db.collection(path)
                .whereEqualTo("joinable", true)
                .snapshots()
                .map { snap ->
                    snap.documents
                        .mapNotNull { CoopDuelBattle.fromSnapshot(it) }
                        .filter { it.status == "active" && it.participantIds.size < 4 }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .wrapCatch(OperationType.LIST, path, uid)
        )
    }

    fun observeBattle(battleId: String): Flow<CoopDuelBattle?> = flow {
        val uid = requireUserId()
        val path = "duel_battles/$battleId"
        emitAll(
            battleRef(battleId)
                .snapshots()
                .map { snap -> if (snap.exists()) CoopDuelBattle.fromSnapshot(snap) else null }
                .wrapCatch(OperationType.GET, path, uid)
        )
    }

    suspend fun createBattle(
        battleId: String,
        host: WizardSave,
        zone: SpiralZone,
        hostCombatant: CombatantState,
        enemy: EnemyTemplate
    ): Result<Unit> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            check(uid == host.userId) { "Signed-in user mismatch." }
            val slot = CoopPlayerSlot.fromCombatant(hostCombatant, host, slotIndex = 0)
            val initialEnemySlot = CoopEnemySlot.fromEnemyTemplate(enemy, slotIndex = 0)
            val data = mapOf(
                "hostId" to uid,
                "zoneName" to zone.displayName.take(40),
                "enemyId" to enemy.id,
                "enemyName" to enemy.name,
                "enemySchool" to enemy.school.name,
                "enemyIsBoss" to enemy.isBoss,
                "enemyHp" to enemy.maxHp.toLong(),
                "enemyMaxHp" to enemy.maxHp.toLong(),
                "enemyRegularPips" to (if (enemy.isBoss) 2L else 1L),
                "enemyPowerPips" to (if (enemy.isBoss) 1L else 0L),
                "enemyEffects" to CoopEnemyEffects().toMap(),
                "enemies" to listOf(initialEnemySlot.toMap()),
                "round" to 1L,
                "status" to "active",
                "joinable" to true,
                "maxPlayers" to 4L,
                "participantIds" to listOf(uid),
                "players" to mapOf(uid to slot.toMap()),
                "pendingActions" to emptyMap<String, Any>(),
                "combatLog" to listOf("${host.wizardName} entered the Duel Circle vs ${enemy.name}!"),
                "lastRoundSeq" to 0L,
                "lastRoundEvents" to emptyList<Map<String, Any>>(),
                "claimedByIds" to emptyList<String>(),
                "xpReward" to 0L,
                "goldReward" to 0L,
                "roundStartedAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            battleRef(battleId).set(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinBattle(
        battleId: String,
        joiner: WizardSave,
        joinerCombatant: CombatantState
    ): Result<CoopDuelBattle> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            check(uid == joiner.userId) { "Signed-in user mismatch." }
            val ref = battleRef(battleId)
            val joinedBattle = db.runTransaction { tx ->
                val snap = tx.get(ref)
                val battle = CoopDuelBattle.fromSnapshot(snap)
                    ?: throw IllegalStateException("This battle is no longer active.")
                if (battle.status != "active") {
                    throw IllegalStateException("This battle has already ended.")
                }
                if (battle.participantIds.contains(uid)) {
                    return@runTransaction battle
                }
                if (battle.participantIds.size >= 4 || !battle.joinable) {
                    throw IllegalStateException("This duel circle is already full (4/4 wizards).")
                }
                val usedSlots = battle.players.values.map { it.slotIndex }.toSet()
                val freeSlot = (0..3).firstOrNull { !usedSlots.contains(it) } ?: battle.participantIds.size.coerceAtMost(3)
                val newSlot = CoopPlayerSlot.fromCombatant(joinerCombatant, joiner, freeSlot)
                val nextParticipants = battle.participantIds + uid
                val nextPlayers = battle.players + (uid to newSlot)
                val nextJoinable = nextParticipants.size < 4

                val currentEnemySlots = battle.orderedEnemies
                val hostTemplate = WorldData.enemyTemplates[battle.enemyId] ?: EnemyTemplate(
                    id = battle.enemyId,
                    name = battle.enemyName,
                    school = battle.enemyMagicSchool,
                    rank = 1,
                    maxHp = battle.enemyMaxHp.toInt().coerceAtLeast(100),
                    isBoss = battle.enemyIsBoss,
                    spellIds = listOf("dark_sprite", "ghoul"),
                    xpReward = 80,
                    goldReward = 50,
                    tcDropId = null
                )
                val addedReinforcement: CoopEnemySlot? =
                    if (currentEnemySlots.size < nextParticipants.size && currentEnemySlots.size < 4) {
                        val reinforcement = WorldData.reinforcementEnemyFor(hostTemplate, battle.zoneName)
                        CoopEnemySlot.fromEnemyTemplate(reinforcement, slotIndex = currentEnemySlots.size)
                    } else null
                val nextEnemies = if (addedReinforcement != null) currentEnemySlots + addedReinforcement else currentEnemySlots

                val joinMsg = if (addedReinforcement != null) {
                    "${joiner.wizardName} joined (${nextParticipants.size}/4) — ${addedReinforcement.name} entered the duel!"
                } else {
                    "${joiner.wizardName} joined the Duel Circle (${nextParticipants.size}/4)!"
                }
                val nextLog = (listOf(joinMsg) + battle.combatLog).take(16)

                val updateFields = buildMap<String, Any> {
                    put("participantIds", nextParticipants)
                    put("players.$uid", newSlot.toMap())
                    put("enemies", nextEnemies.map { it.toMap() })
                    put("joinable", nextJoinable)
                    put("combatLog", nextLog)
                    if (battle.participantIds.size == 1) {
                        put("roundStartedAt", FieldValue.serverTimestamp())
                    }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                tx.update(ref, updateFields)
                battle.copy(
                    participantIds = nextParticipants,
                    players = nextPlayers,
                    enemies = nextEnemies,
                    joinable = nextJoinable,
                    combatLog = nextLog
                )
            }.await()
            Result.success(joinedBattle)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitAction(
        battleId: String,
        round: Long,
        type: String,
        spellId: String,
        targetEnemyIndex: Int
    ): Result<Unit> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            val action = CoopRoundAction(
                round = round,
                type = type,
                spellId = spellId,
                targetEnemyIndex = targetEnemyIndex
            )
            battleRef(battleId).update(
                mapOf(
                    "pendingActions.$uid" to action.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishResolvedRound(
        battleId: String,
        expectedRound: Long,
        updates: Map<String, Any>
    ): Result<Boolean> {
        val path = "duel_battles/$battleId"
        return try {
            requireUserId()
            val ref = battleRef(battleId)
            val published = db.runTransaction { tx ->
                val snap = tx.get(ref)
                val battle = CoopDuelBattle.fromSnapshot(snap) ?: return@runTransaction false
                if (battle.status != "active" || battle.round != expectedRound) {
                    return@runTransaction false
                }
                val payload = updates +
                    ("roundStartedAt" to FieldValue.serverTimestamp()) +
                    ("updatedAt" to FieldValue.serverTimestamp())
                tx.update(ref, payload)
                true
            }.await()
            Result.success(published)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markRewardsClaimed(battleId: String): Result<Unit> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            val ref = battleRef(battleId)
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                val battle = CoopDuelBattle.fromSnapshot(snap) ?: return@runTransaction
                if (battle.status != "victory" || !battle.participantIds.contains(uid)) return@runTransaction
                if (battle.claimedByIds.contains(uid)) return@runTransaction
                tx.update(
                    ref,
                    mapOf(
                        "claimedByIds" to (battle.claimedByIds + uid).distinct().take(4),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveOrCancelBattle(battleId: String, wizardName: String): Result<Unit> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            val ref = battleRef(battleId)
            db.runTransaction { tx ->
                val snap = tx.get(ref)
                val battle = CoopDuelBattle.fromSnapshot(snap) ?: return@runTransaction
                if (battle.status != "active" || !battle.participantIds.contains(uid)) return@runTransaction

                if (battle.participantIds.size <= 1) {
                    tx.update(
                        ref,
                        mapOf(
                            "status" to "cancelled",
                            "joinable" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val remainingIds = battle.participantIds.filterNot { it == uid }
                    val remainingPlayers = battle.players.filterKeys { it != uid }
                    val remainingActions = battle.pendingActions.filterKeys { it != uid }
                    val nextHostId = if (battle.hostId == uid) {
                        battle.orderedPlayers.firstOrNull { it.userId != uid }?.userId ?: remainingIds.first()
                    } else {
                        battle.hostId
                    }
                    val nextLog = (listOf("$wizardName fled the Duel Circle.") + battle.combatLog).take(16)
                    tx.update(
                        ref,
                        mapOf(
                            "participantIds" to remainingIds,
                            "players" to remainingPlayers.mapValues { it.value.toMap() },
                            "pendingActions" to remainingActions.mapValues { it.value.toMap() },
                            "hostId" to nextHostId,
                            "joinable" to (remainingIds.size < 4),
                            "combatLog" to nextLog,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }
}
