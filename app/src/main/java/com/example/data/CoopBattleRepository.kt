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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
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
        val ticker = flow {
            while (true) {
                emit(Unit)
                delay(15_000L)
            }
        }
        val snapshotsFlow = db.collection(path)
            .whereEqualTo("joinable", true)
            .snapshots()
            .map { snap ->
                snap.documents.mapNotNull { CoopDuelBattle.fromSnapshot(it) }
            }
        emitAll(
            combine(snapshotsFlow, ticker) { list, _ ->
                val nowMs = System.currentTimeMillis()
                list.filter {
                    it.isActiveAndFresh(nowMs) &&
                        it.participantIds.size < it.maxPlayers.coerceIn(4, 8)
                }.sortedByDescending { it.createdAt?.seconds ?: 0L }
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
        enemy: EnemyTemplate,
        mode: String = "coop_pve",
        gauntletId: String = "",
        gauntletStage: Int = 0
    ): Result<Unit> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            check(uid == host.userId) { "Signed-in user mismatch." }
            val isPvp = mode == "pvp"
            val maxCap = if (isPvp) 8 else 4
            val slot = CoopPlayerSlot.fromCombatant(hostCombatant, host, slotIndex = 0, teamIndex = 0)
            val initialEnemies = if (isPvp) {
                emptyList()
            } else {
                listOf(CoopEnemySlot.fromEnemyTemplate(enemy, slotIndex = 0).toMap())
            }
            val introLog = if (isPvp) {
                "${host.wizardName} opened the 4v4 Castle PvP Ring (Team Alpha)!"
            } else {
                "${host.wizardName} entered the Duel Circle vs ${enemy.name}!"
            }
            val data = buildMap<String, Any> {
                put("hostId", uid)
                put("zoneName", zone.displayName.take(40))
                put("enemyId", enemy.id)
                put("enemyName", enemy.name)
                put("enemySchool", enemy.school.name)
                put("enemyIsBoss", enemy.isBoss)
                put("enemyHp", if (isPvp) 100L else enemy.maxHp.toLong())
                put("enemyMaxHp", if (isPvp) 100L else enemy.maxHp.toLong())
                put("enemyRegularPips", if (enemy.isBoss) 2L else 1L)
                put("enemyPowerPips", if (enemy.isBoss) 1L else 0L)
                put("enemyEffects", CoopEnemyEffects().toMap())
                put("enemies", initialEnemies)
                put("round", 1L)
                put("status", "active")
                put("joinable", true)
                put("maxPlayers", maxCap.toLong())
                put("participantIds", listOf(uid))
                put("players", mapOf(uid to slot.toMap()))
                put("pendingActions", emptyMap<String, Any>())
                put("combatLog", listOf(introLog))
                put("lastRoundSeq", 0L)
                put("lastRoundEvents", emptyList<Map<String, Any>>())
                put("claimedByIds", emptyList<String>())
                put("xpReward", 0L)
                put("goldReward", 0L)
                put("mode", if (isPvp) "pvp" else "coop_pve")
                if (gauntletId.isNotBlank()) put("gauntletId", gauntletId)
                if (gauntletStage > 0) put("gauntletStage", gauntletStage.toLong())
                put("winningTeam", -1L)
                put("roundStartedAt", FieldValue.serverTimestamp())
                put("createdAt", FieldValue.serverTimestamp())
                put("updatedAt", FieldValue.serverTimestamp())
            }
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
                val cap = battle.maxPlayers.coerceIn(4, 8)
                if (battle.participantIds.size >= cap || !battle.joinable) {
                    val label = if (battle.isPvp) "4v4 PvP circle is full (8/8 wizards)." else "This duel circle is already full ($cap/$cap wizards)."
                    throw IllegalStateException(label)
                }
                val usedSlots = battle.players.values.map { it.slotIndex }.toSet()
                val freeSlot = (0 until cap).firstOrNull { !usedSlots.contains(it) }
                    ?: battle.participantIds.size.coerceAtMost(cap - 1)
                val assignedTeam = if (battle.isPvp) battle.nextAlternatingTeamIndex() else 0
                val newSlot = CoopPlayerSlot.fromCombatant(
                    joinerCombatant,
                    joiner,
                    slotIndex = freeSlot,
                    teamIndex = assignedTeam
                )
                val nextParticipants = battle.participantIds + uid
                val nextPlayers = battle.players + (uid to newSlot)
                val nextJoinable = nextParticipants.size < cap

                val currentEnemySlots = if (battle.isPvp) battle.enemies else battle.orderedEnemies
                val addedReinforcement: CoopEnemySlot? = if (!battle.isPvp) {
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
                    if (currentEnemySlots.size < nextParticipants.size && currentEnemySlots.size < 4) {
                        val reinforcement = WorldData.reinforcementEnemyFor(hostTemplate, battle.zoneName)
                        CoopEnemySlot.fromEnemyTemplate(reinforcement, slotIndex = currentEnemySlots.size)
                    } else null
                } else null
                val nextEnemies = if (addedReinforcement != null) currentEnemySlots + addedReinforcement else currentEnemySlots

                val joinMsg = when {
                    battle.isPvp -> {
                        val teamLabel = if (assignedTeam == 0) "Team Alpha" else "Team Omega"
                        "${joiner.wizardName} joined $teamLabel (${nextParticipants.size}/$cap)!"
                    }
                    addedReinforcement != null ->
                        "${joiner.wizardName} joined (${nextParticipants.size}/$cap) — ${addedReinforcement.name} entered the duel!"
                    else ->
                        "${joiner.wizardName} joined the Duel Circle (${nextParticipants.size}/$cap)!"
                }
                val nextLog = (listOf(joinMsg) + battle.combatLog).take(16)

                val updateFields = buildMap<String, Any> {
                    put("participantIds", nextParticipants)
                    put("players.$uid", newSlot.toMap())
                    put("enemies", nextEnemies.map { it.toMap() })
                    put("joinable", nextJoinable)
                    put("combatLog", nextLog)
                    put("roundStartedAt", FieldValue.serverTimestamp())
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
        targetEnemyIndex: Int,
        willCastId: String = "",
        targetAllyUid: String = ""
    ): Result<Unit> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            val action = CoopRoundAction(
                round = round,
                type = type,
                spellId = spellId,
                targetEnemyIndex = targetEnemyIndex,
                willCastId = willCastId,
                targetAllyUid = targetAllyUid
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

    suspend fun cancelSubmittedAction(
        battleId: String,
        expectedRound: Long
    ): Result<Boolean> {
        val path = "duel_battles/$battleId"
        return try {
            val uid = requireUserId()
            val ref = battleRef(battleId)
            val cancelled = db.runTransaction { tx ->
                val snap = tx.get(ref)
                val battle = CoopDuelBattle.fromSnapshot(snap) ?: return@runTransaction false
                if (battle.status != "active" || battle.round != expectedRound) {
                    return@runTransaction false
                }
                if (!battle.participantIds.contains(uid) || battle.participantIds.size <= 1) {
                    return@runTransaction false
                }
                if (!battle.pendingActions.containsKey(uid)) {
                    return@runTransaction false
                }
                tx.update(
                    ref,
                    mapOf(
                        "pendingActions.$uid" to FieldValue.delete(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                true
            }.await()
            Result.success(cancelled)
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
                val cap = battle.maxPlayers.coerceIn(4, 8)
                tx.update(
                    ref,
                    mapOf(
                        "claimedByIds" to (battle.claimedByIds + uid).distinct().take(cap),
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
                    if (battle.hostId == uid) {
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
                    val remainingIds = battle.participantIds.filterNot { it == uid }
                    val remainingPlayers = battle.players.filterKeys { it != uid }
                    val remainingActions = battle.pendingActions.filterKeys { it != uid }
                    val nextHostId = if (battle.hostId == uid) {
                        battle.orderedPlayers.firstOrNull { it.userId != uid }?.userId ?: remainingIds.first()
                    } else {
                        battle.hostId
                    }
                    val cap = battle.maxPlayers.coerceIn(4, 8)
                    val nextLog = (listOf("$wizardName fled the Duel Circle.") + battle.combatLog).take(16)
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
            Result.success(Unit)
        } catch (e: Exception) {
            if (e is CancellationException) throw e
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun touchBattleHeartbeat(battleId: String) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return
        try {
            val ref = battleRef(battleId)
            val snap = ref.get().await()
            val battle = if (snap.exists()) CoopDuelBattle.fromSnapshot(snap) else null
            if (battle != null && battle.status == "active" && battle.hostId == uid) {
                ref.update(mapOf("updatedAt" to FieldValue.serverTimestamp())).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Non-fatal heartbeat; battle may have just ended or transferred host
        }
    }

    suspend fun leaveOrCancelAllActiveBattlesForUser(wizardName: String) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return
        try {
            val activeDocs = db.collection("duel_battles")
                .whereArrayContains("participantIds", uid)
                .get()
                .await()
                .documents
            for (doc in activeDocs) {
                val battle = CoopDuelBattle.fromSnapshot(doc) ?: continue
                if (battle.status == "active") {
                    leaveOrCancelBattle(battle.id, wizardName)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort cleanup on sign-out or account action
        }
    }

    suspend fun cleanupStaleHostedBattles(activeBattleId: String? = null) {
        val uid = auth.currentUser?.uid?.takeIf { it.isNotBlank() } ?: return
        val nowMs = System.currentTimeMillis()
        try {
            val myDocs = db.collection("duel_battles")
                .whereArrayContains("participantIds", uid)
                .get()
                .await()
                .documents
            for (doc in myDocs) {
                val battle = CoopDuelBattle.fromSnapshot(doc) ?: continue
                if (battle.hostId != uid) continue
                if (!activeBattleId.isNullOrBlank() && battle.id == activeBattleId) continue
                val ageMs = nowMs - (battle.updatedAt?.toDate()?.time ?: battle.createdAt?.toDate()?.time ?: nowMs)
                val allClaimed = battle.participantIds.isNotEmpty() &&
                    battle.claimedByIds.containsAll(battle.participantIds)
                val shouldDelete = when (battle.status) {
                    "cancelled", "defeat" -> true
                    "victory" -> allClaimed || ageMs > 600_000L
                    "active" -> (activeBattleId == null && battle.participantIds.size <= 1) || ageMs > 300_000L
                    else -> false
                }
                if (shouldDelete) {
                    runCatching { doc.reference.delete().await() }
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Best-effort cleanup of stale hosted battles
        }
    }
}
