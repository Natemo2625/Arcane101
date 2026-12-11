package com.example.world3d

import com.example.model.FurnitureItem
import com.example.model.FurnitureShape
import com.example.model.MagicSchool
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.WizardAppearance
import com.example.model.WorldData
import com.example.model.WorldEnemySpawn
import com.example.model.WorldNpc
import com.example.model.WorldPortal
import com.example.model.WorldWisp
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

enum class NameplateKind {
    PLAYER,
    TEAMMATE,
    NPC,
    ENEMY
}

enum class WorldActionAnim {
    NONE,
    GREET_NPC,
    CHANNEL_PORTAL,
    COLLECT_WISP,
    VICTORY_CHEER
}

data class ProjectedNameplate(
    val id: String,
    val label: String,
    val subLabel: String = "",
    val screenX: Float,
    val screenY: Float,
    val school: MagicSchool,
    val isBoss: Boolean = false,
    val kind: NameplateKind
)

data class DuelAvatarRenderInfo(
    val userId: String,
    val wizardName: String = "Wizard",
    val school: MagicSchool,
    val appearance: WizardAppearance,
    val slotIndex: Int,
    val isAlive: Boolean = true,
    val equippedHatId: String = "hat_apprentice",
    val equippedRobeId: String = "robe_apprentice",
    val equippedWandId: String = "wand_ember",
    val equippedPetId: String = "pet_imp",
    val teamIndex: Int = 0
)

data class DuelEnemyRenderInfo(
    val enemyId: String,
    val name: String,
    val school: MagicSchool,
    val isBoss: Boolean,
    val rank: Int = 1,
    val slotIndex: Int = 0,
    val isAlive: Boolean = true
)

data class RemoteWorldPlayer(
    val userId: String,
    val wizardName: String,
    val school: MagicSchool,
    val level: Int,
    val currentZone: String,
    val estateOwnerId: String = "",
    val targetX: Float = 0f,
    val targetZ: Float = 3.8f,
    val targetYaw: Float = 180f,
    val targetWalkSpeed: Float = 0f,
    val renderX: Float = targetX,
    val renderZ: Float = targetZ,
    val renderYaw: Float = targetYaw,
    val walkCycle: Float = 0f,
    val walkSpeedNorm: Float = 0f,
    val petX: Float = targetX + 0.88f,
    val petZ: Float = targetZ + 0.65f,
    val petYaw: Float = targetYaw,
    val appearance: WizardAppearance = WizardAppearance(),
    val equippedHatId: String = "hat_apprentice",
    val equippedRobeId: String = "robe_apprentice",
    val equippedWandId: String = "wand_ember",
    val equippedPetId: String = "pet_imp"
)

sealed interface NearbyInteraction {
    data class TalkNpc(val npc: WorldNpc) : NearbyInteraction
    data class EnterDuel(val spawn: WorldEnemySpawn) : NearbyInteraction
    data class TravelPortal(val portal: WorldPortal) : NearbyInteraction
    data class InteractFurniture(
        val furniture: FurnitureItem,
        val slotIndex: Int,
        val x: Float,
        val z: Float,
        val faceYaw: Float
    ) : NearbyInteraction
    data object EnterCastlePvp : NearbyInteraction
}

class WorldGameState {
    @Volatile var zone: SpiralZone = SpiralZone.WIZARD_COMMONS
    @Volatile var playerX: Float = 0f
    @Volatile var playerZ: Float = 3.8f
    @Volatile var playerYaw: Float = 180f
    @Volatile var petX: Float = 0.88f
    @Volatile var petZ: Float = 4.42f
    @Volatile var petYaw: Float = 180f
    @Volatile var cameraYaw: Float = 0f
    @Volatile var cameraPitch: Float = 24f
    @Volatile var moveInputX: Float = 0f
    @Volatile var moveInputY: Float = 0f
    @Volatile var lookInputX: Float = 0f
    @Volatile var lookInputY: Float = 0f
    @Volatile var walkCycle: Float = 0f
    @Volatile var walkSpeedNorm: Float = 0f
    @Volatile var playerName: String = "Wizard"
    @Volatile var playerSchool: MagicSchool = MagicSchool.FIRE
    @Volatile var playerAppearance: WizardAppearance = WizardAppearance()
    @Volatile var equippedHatId: String = "hat_apprentice"
    @Volatile var equippedRobeId: String = "robe_apprentice"
    @Volatile var equippedWandId: String = "wand_ember"
    @Volatile var equippedPetId: String = "pet_imp"
    @Volatile var equippedPetName: String = "Ember Imp"
    @Volatile var equippedCastleId: String = "castle_dorm"
    @Volatile var placedFurnitureIds: List<String> = listOf("furn_rug")
    @Volatile var visitingEstateOwnerId: String = ""
    @Volatile var remotePlayers: List<RemoteWorldPlayer> = emptyList()
    private val smoothedRemotes = LinkedHashMap<String, RemoteWorldPlayer>()
    @Volatile var projectedNameplates: List<ProjectedNameplate> = emptyList()

    // Estate interactive furniture state
    @Volatile var seatedFurnitureSlotIndex: Int? = null
    val isSeatedOnThrone: Boolean get() = seatedFurnitureSlotIndex != null
    @Volatile var dousedBrazierSlots: Set<Int> = emptySet()
    @Volatile var estateBuffTimer: Float = 0f

    // 3D Quest Waypoint Beacon
    @Volatile var questBeaconActive: Boolean = false
    @Volatile var questBeaconX: Float = 0f
    @Volatile var questBeaconZ: Float = 0f

    // Character Customizer / Selector Turntable Preview mode
    @Volatile var previewMode: Boolean = false
    @Volatile var previewSchool: MagicSchool = MagicSchool.FIRE
    @Volatile var previewAppearance: WizardAppearance = WizardAppearance()
    @Volatile var previewHatId: String = "hat_apprentice"
    @Volatile var previewRobeId: String = "robe_apprentice"
    @Volatile var previewWandId: String = "wand_ember"
    @Volatile var previewPetId: String = "pet_imp"
    @Volatile var previewYawOffset: Float = 0f

    // Duel Arena animation state (up to 4 teammates / 4v4 PvP / Training Dummy)
    @Volatile var duelMode: Boolean = false
    @Volatile var duelIsPvp: Boolean = false
    @Volatile var duelIsTrainingDummy: Boolean = false
    @Volatile var duelTeammates: List<DuelAvatarRenderInfo> = emptyList()
    @Volatile var duelOpposingWizards: List<DuelAvatarRenderInfo> = emptyList()
    @Volatile var duelEnemies: List<DuelEnemyRenderInfo> = emptyList()
    @Volatile var duelEnemyId: String = "lost_soul"
    @Volatile var duelEnemySchool: MagicSchool = MagicSchool.DEATH
    @Volatile var duelEnemyIsBoss: Boolean = false
    @Volatile var duelAnimActive: Boolean = false
    @Volatile var duelAnimProgress: Float = -1f
    @Volatile var duelAnimFromPlayer: Boolean = true
    @Volatile var duelAnimFromPet: Boolean = false
    @Volatile var duelAnimCasterSlot: Int = 0
    @Volatile var duelAnimTargetSlot: Int = 0
    @Volatile var duelAnimSchool: MagicSchool = MagicSchool.FIRE
    @Volatile var duelAnimKind: com.example.model.SpellKind = com.example.model.SpellKind.DAMAGE
    @Volatile var duelAnimSpellId: String = ""
    @Volatile var duelAnimFizzled: Boolean = false
    @Volatile var duelAnimAmount: Int = 0
    @Volatile var duelAnimIsHeal: Boolean = false

    // Overworld sculpted action animation state
    @Volatile var worldActionType: WorldActionAnim = WorldActionAnim.NONE
    @Volatile var worldActionTimer: Float = 0f
    @Volatile var worldActionDuration: Float = 0.85f

    private val collectedWisps = mutableMapOf<String, Long>()

    fun isWispCollected(wispId: String, nowMs: Long): Boolean {
        val t = collectedWisps[wispId] ?: return false
        return (nowMs - t) < 12_000L
    }

    fun updateRemotePlayers(incoming: List<RemoteWorldPlayer>) {
        val nextMap = LinkedHashMap<String, RemoteWorldPlayer>()
        for (rp in incoming) {
            val prev = smoothedRemotes[rp.userId]
            nextMap[rp.userId] = if (prev != null && prev.currentZone == rp.currentZone) {
                rp.copy(
                    renderX = prev.renderX,
                    renderZ = prev.renderZ,
                    renderYaw = prev.renderYaw,
                    walkCycle = prev.walkCycle,
                    walkSpeedNorm = prev.walkSpeedNorm,
                    petX = prev.petX,
                    petZ = prev.petZ,
                    petYaw = prev.petYaw
                )
            } else {
                rp
            }
        }
        smoothedRemotes.clear()
        smoothedRemotes.putAll(nextMap)
        remotePlayers = smoothedRemotes.values.toList()
    }

    fun stepSimulation(
        dtSeconds: Float,
        onCollectWisp: (WorldWisp) -> Unit
    ): NearbyInteraction? {
        val dt = dtSeconds.coerceIn(0f, 0.05f)
        val content = WorldData.getZoneContent(zone)

        // Advance and de-stack remote visible players in the current zone
        if (smoothedRemotes.isNotEmpty()) {
            val posLerp = (1f - kotlin.math.exp(-dt * 8.5f)).coerceIn(0.08f, 1f)
            val entries = smoothedRemotes.values.toMutableList()
            for (i in entries.indices) {
                val rp = entries[i]
                var rx = rp.renderX + (rp.targetX - rp.renderX) * posLerp
                var rz = rp.renderZ + (rp.targetZ - rp.renderZ) * posLerp
                val yDiff = ((rp.targetYaw - rp.renderYaw + 540f) % 360f) - 180f
                val ryaw = (rp.renderYaw + yDiff * posLerp).let { ((it % 360f) + 360f) % 360f }
                val stepDist = hypot(rx - rp.renderX, rz - rp.renderZ)
                val moving = rp.targetWalkSpeed > 0.12f || stepDist > 0.015f
                val wSpeed = if (moving) (rp.walkSpeedNorm + dt * 6f).coerceAtMost(1f) else (rp.walkSpeedNorm - dt * 6f).coerceAtLeast(0f)
                val wCycle = if (moving) rp.walkCycle + dt * 9.5f else rp.walkCycle

                val otherCoords = mutableListOf<Pair<Float, Float>>()
                otherCoords.add(playerX to playerZ)
                for (j in entries.indices) {
                    if (j != i) otherCoords.add(entries[j].renderX to entries[j].renderZ)
                }
                val (safeRx, safeRz) = WorldCollision.resolveMovement(
                    zone = zone,
                    content = content,
                    placedFurnitureIds = placedFurnitureIds,
                    startX = rx,
                    startZ = rz,
                    otherPlayers = otherCoords
                )
                rx = safeRx
                rz = safeRz

                val rRad = Math.toRadians(ryaw.toDouble())
                val dPetX = rx - cos(rRad).toFloat() * 0.88f - sin(rRad).toFloat() * 0.65f
                val dPetZ = rz + sin(rRad).toFloat() * 0.88f - cos(rRad).toFloat() * 0.65f
                val petL = (1f - kotlin.math.exp(-dt * 6.5f)).coerceIn(0.05f, 1f)
                val (sPetX, sPetZ) = WorldCollision.resolveMovement(
                    zone = zone,
                    content = content,
                    placedFurnitureIds = placedFurnitureIds,
                    startX = rp.petX + (dPetX - rp.petX) * petL,
                    startZ = rp.petZ + (dPetZ - rp.petZ) * petL,
                    radius = WorldCollision.PET_RADIUS,
                    includeNpcs = false
                )
                val updated = rp.copy(
                    renderX = rx,
                    renderZ = rz,
                    renderYaw = ryaw,
                    walkCycle = wCycle,
                    walkSpeedNorm = wSpeed,
                    petX = sPetX,
                    petZ = sPetZ,
                    petYaw = ryaw
                )
                entries[i] = updated
                smoothedRemotes[rp.userId] = updated
            }
            remotePlayers = entries
        }

        val remoteCoords = remotePlayers.map { it.renderX to it.renderZ }

        val mag = hypot(moveInputX, moveInputY)
        if (mag > 0.08f) {
            if (seatedFurnitureSlotIndex != null) {
                seatedFurnitureSlotIndex = null
            }
            val rad = Math.toRadians(cameraYaw.toDouble())
            val forwardX = -sin(rad).toFloat()
            val forwardZ = -cos(rad).toFloat()
            val rightX = cos(rad).toFloat()
            val rightZ = -sin(rad).toFloat()

            val worldDx = (rightX * moveInputX + forwardX * (-moveInputY))
            val worldDz = (rightZ * moveInputX + forwardZ * (-moveInputY))
            val speedNorm = mag.coerceAtMost(1f)
            val speed = 6.4f * speedNorm

            val nextX = playerX + worldDx * speed * dt
            val nextZ = playerZ + worldDz * speed * dt
            val (resolvedX, resolvedZ) = WorldCollision.resolveMovement(
                zone = zone,
                content = content,
                placedFurnitureIds = placedFurnitureIds,
                startX = nextX,
                startZ = nextZ,
                otherPlayers = remoteCoords
            )
            playerX = resolvedX
            playerZ = resolvedZ
            playerYaw = Math.toDegrees(atan2(worldDx.toDouble(), worldDz.toDouble())).toFloat()
            walkCycle += dt * (8.5f + speedNorm * 2.5f)
            walkSpeedNorm = (walkSpeedNorm + dt * 7f).coerceAtMost(1f)
        } else {
            if (!isSeatedOnThrone) {
                val (resolvedX, resolvedZ) = WorldCollision.resolveMovement(
                    zone = zone,
                    content = content,
                    placedFurnitureIds = placedFurnitureIds,
                    startX = playerX,
                    startZ = playerZ,
                    otherPlayers = remoteCoords
                )
                playerX = resolvedX
                playerZ = resolvedZ
            }
            walkSpeedNorm = (walkSpeedNorm - dt * 6f).coerceAtLeast(0f)
        }

        // Smoothed collision-aware trailing companion pet
        val pRad = Math.toRadians(playerYaw.toDouble())
        val pRightX = cos(pRad).toFloat()
        val pRightZ = -sin(pRad).toFloat()
        val pFwdX = sin(pRad).toFloat()
        val pFwdZ = cos(pRad).toFloat()
        val desiredPetX = playerX - pRightX * 0.88f - pFwdX * 0.65f
        val desiredPetZ = playerZ - pRightZ * 0.88f - pFwdZ * 0.65f
        val petLerp = (1f - kotlin.math.exp(-dt * 6.5f)).coerceIn(0.05f, 1f)
        val rawPetX = petX + (desiredPetX - petX) * petLerp
        val rawPetZ = petZ + (desiredPetZ - petZ) * petLerp
        val (safePetX, safePetZ) = WorldCollision.resolveMovement(
            zone = zone,
            content = content,
            placedFurnitureIds = placedFurnitureIds,
            startX = rawPetX,
            startZ = rawPetZ,
            radius = WorldCollision.PET_RADIUS,
            includeNpcs = false
        )
        val petStepDx = safePetX - petX
        val petStepDz = safePetZ - petZ
        val petStepDist = hypot(petStepDx, petStepDz)
        val desiredPetYaw = if (petStepDist > 0.008f) {
            Math.toDegrees(atan2(petStepDx.toDouble(), petStepDz.toDouble())).toFloat()
        } else {
            playerYaw
        }
        val yawDiff = ((desiredPetYaw - petYaw + 540f) % 360f) - 180f
        petYaw = (petYaw + yawDiff * (1f - kotlin.math.exp(-dt * 8f))).let { ((it % 360f) + 360f) % 360f }
        petX = safePetX
        petZ = safePetZ

        val lookMag = hypot(lookInputX, lookInputY)
        if (lookMag > 0.08f) {
            cameraYaw = (cameraYaw - lookInputX * 135f * dt) % 360f
            cameraPitch = (cameraPitch + lookInputY * 55f * dt).coerceIn(14f, 48f)
        }

        if (worldActionTimer > 0f) {
            worldActionTimer = (worldActionTimer - dt).coerceAtLeast(0f)
            if (worldActionTimer <= 0f) {
                worldActionType = WorldActionAnim.NONE
            }
        }

        if (estateBuffTimer > 0f) {
            estateBuffTimer = (estateBuffTimer - dt).coerceAtLeast(0f)
        }

        val now = System.currentTimeMillis()
        for (wisp in content.wisps) {
            if (!isWispCollected(wisp.id, now)) {
                val dist = hypot(playerX - wisp.x, playerZ - wisp.z)
                if (dist < 1.35f) {
                    collectedWisps[wisp.id] = now
                    triggerWorldAction(WorldActionAnim.COLLECT_WISP, 0.7f)
                    onCollectWisp(wisp)
                }
            }
        }

        var bestDist = Float.MAX_VALUE
        var best: NearbyInteraction? = null

        for (npc in content.npcs) {
            val d = hypot(playerX - npc.x, playerZ - npc.z)
            if (d < 2.9f && d < bestDist) {
                bestDist = d
                best = NearbyInteraction.TalkNpc(npc)
            }
        }
        for (enemy in content.enemies) {
            val d = hypot(playerX - enemy.x, playerZ - enemy.z)
            if (d < 3.0f && d < bestDist) {
                bestDist = d
                best = NearbyInteraction.EnterDuel(enemy)
            }
        }
        for (portal in content.portals) {
            val d = hypot(playerX - portal.x, playerZ - portal.z)
            if (d < 2.9f && d < bestDist) {
                bestDist = d
                best = NearbyInteraction.TravelPortal(portal)
            }
        }

        if (zone.isPrivateEstate) {
            val pvpSigilDist = hypot(playerX - 0f, playerZ - (-4.0f))
            if (pvpSigilDist < 2.6f && pvpSigilDist < bestDist) {
                bestDist = pvpSigilDist
                best = NearbyInteraction.EnterCastlePvp
            }
            val slots = EstateAndScenery3D.estateSlots
            for ((idx, furnId) in placedFurnitureIds.take(slots.size).withIndex()) {
                val furn = SpellCatalog.getFurniture(furnId)
                if (furn.shape == FurnitureShape.RUG) continue
                val (fx, fz) = slots[idx]
                val d = hypot(playerX - fx, playerZ - fz)
                val maxRange = if (furn.shape == FurnitureShape.FOUNTAIN) 2.75f else 2.35f
                if (d < maxRange && d < bestDist) {
                    val faceYaw = Math.toDegrees(atan2(-fx.toDouble(), -fz.toDouble())).toFloat()
                    bestDist = d
                    best = NearbyInteraction.InteractFurniture(furn, idx, fx, fz, faceYaw)
                }
            }
        }
        return best
    }

    fun toggleThroneSeat(slotIndex: Int, fx: Float, fz: Float, faceYaw: Float): Boolean {
        return if (seatedFurnitureSlotIndex == slotIndex) {
            seatedFurnitureSlotIndex = null
            val rad = Math.toRadians(faceYaw.toDouble())
            playerX = fx + sin(rad).toFloat() * 1.15f
            playerZ = fz + cos(rad).toFloat() * 1.15f
            false
        } else {
            val rad = Math.toRadians(faceYaw.toDouble())
            seatedFurnitureSlotIndex = slotIndex
            playerX = fx + sin(rad).toFloat() * 0.16f
            playerZ = fz + cos(rad).toFloat() * 0.16f
            playerYaw = faceYaw
            walkSpeedNorm = 0f
            true
        }
    }

    fun toggleBrazier(slotIndex: Int): Boolean {
        val current = dousedBrazierSlots
        return if (current.contains(slotIndex)) {
            dousedBrazierSlots = current - slotIndex
            true
        } else {
            dousedBrazierSlots = current + slotIndex
            false
        }
    }

    fun triggerEstateBuffAnim() {
        estateBuffTimer = 1.6f
        triggerWorldAction(WorldActionAnim.VICTORY_CHEER, 1.0f)
    }

    fun teleportToZone(target: SpiralZone, x: Float = 0f, z: Float = 3.8f) {
        zone = target
        seatedFurnitureSlotIndex = null
        val content = WorldData.getZoneContent(target)
        val (safeX, safeZ) = WorldCollision.resolveMovement(
            zone = target,
            content = content,
            placedFurnitureIds = placedFurnitureIds,
            startX = x,
            startZ = z
        )
        playerX = safeX
        playerZ = safeZ
        val pRad = Math.toRadians(playerYaw.toDouble())
        val rawPetX = safeX - cos(pRad).toFloat() * 0.88f - sin(pRad).toFloat() * 0.65f
        val rawPetZ = safeZ + sin(pRad).toFloat() * 0.88f - cos(pRad).toFloat() * 0.65f
        val (safePetX, safePetZ) = WorldCollision.resolveMovement(
            zone = target,
            content = content,
            placedFurnitureIds = placedFurnitureIds,
            startX = rawPetX,
            startZ = rawPetZ,
            radius = WorldCollision.PET_RADIUS,
            includeNpcs = false
        )
        petX = safePetX
        petZ = safePetZ
        petYaw = playerYaw
        collectedWisps.clear()
    }

    fun triggerWorldAction(type: WorldActionAnim, durationSec: Float = 0.85f) {
        worldActionType = type
        worldActionDuration = durationSec.coerceAtLeast(0.25f)
        worldActionTimer = worldActionDuration
    }

    fun triggerDuelCast(
        fromPlayer: Boolean,
        school: MagicSchool,
        spellKind: com.example.model.SpellKind,
        fizzled: Boolean,
        amount: Int,
        isHeal: Boolean,
        casterSlot: Int = 0,
        targetSlot: Int = 0,
        spellId: String = "",
        fromPet: Boolean = false
    ) {
        duelAnimFromPlayer = fromPlayer
        duelAnimFromPet = fromPet
        duelAnimCasterSlot = casterSlot
        duelAnimTargetSlot = targetSlot
        duelAnimSchool = school
        duelAnimKind = spellKind
        duelAnimSpellId = spellId
        duelAnimFizzled = fizzled
        duelAnimAmount = amount
        duelAnimIsHeal = isHeal
        duelAnimProgress = 0f
        duelAnimActive = true
    }

    fun clearDuelAnim() {
        duelAnimActive = false
        duelAnimProgress = -1f
        duelAnimSpellId = ""
        duelAnimFromPet = false
    }
}
