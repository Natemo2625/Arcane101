package com.example.world3d

import com.example.model.MagicSchool
import com.example.model.SpiralZone
import com.example.model.WizardAppearance
import com.example.model.WorldData
import com.example.model.WorldEnemySpawn
import com.example.model.WorldNpc
import com.example.model.WorldPortal
import com.example.model.WorldWisp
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
    val equippedPetId: String = "pet_imp"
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

sealed interface NearbyInteraction {
    data class TalkNpc(val npc: WorldNpc) : NearbyInteraction
    data class EnterDuel(val spawn: WorldEnemySpawn) : NearbyInteraction
    data class TravelPortal(val portal: WorldPortal) : NearbyInteraction
}

class WorldGameState {
    @Volatile var zone: SpiralZone = SpiralZone.WIZARD_COMMONS
    @Volatile var playerX: Float = 0f
    @Volatile var playerZ: Float = 2f
    @Volatile var playerYaw: Float = 180f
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
    @Volatile var equippedCastleId: String = "castle_dorm"
    @Volatile var placedFurnitureIds: List<String> = listOf("furn_rug")
    @Volatile var projectedNameplates: List<ProjectedNameplate> = emptyList()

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

    // Duel Arena animation state (up to 4 teammates and up to 4 enemies)
    @Volatile var duelMode: Boolean = false
    @Volatile var duelTeammates: List<DuelAvatarRenderInfo> = emptyList()
    @Volatile var duelEnemies: List<DuelEnemyRenderInfo> = emptyList()
    @Volatile var duelEnemyId: String = "lost_soul"
    @Volatile var duelEnemySchool: MagicSchool = MagicSchool.DEATH
    @Volatile var duelEnemyIsBoss: Boolean = false
    @Volatile var duelAnimActive: Boolean = false
    @Volatile var duelAnimProgress: Float = -1f
    @Volatile var duelAnimFromPlayer: Boolean = true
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

    fun stepSimulation(
        dtSeconds: Float,
        onCollectWisp: (WorldWisp) -> Unit
    ): NearbyInteraction? {
        val dt = dtSeconds.coerceIn(0f, 0.05f)
        val content = WorldData.getZoneContent(zone)
        val limit = if (zone.isPrivateEstate) 12.5f else 33f

        val mag = hypot(moveInputX, moveInputY)
        if (mag > 0.08f) {
            val rad = Math.toRadians(cameraYaw.toDouble())
            val forwardX = -sin(rad).toFloat()
            val forwardZ = -cos(rad).toFloat()
            val rightX = cos(rad).toFloat()
            val rightZ = -sin(rad).toFloat()

            val worldDx = (rightX * moveInputX + forwardX * (-moveInputY))
            val worldDz = (rightZ * moveInputX + forwardZ * (-moveInputY))
            val speedNorm = mag.coerceAtMost(1f)
            val speed = 6.4f * speedNorm

            playerX = (playerX + worldDx * speed * dt).coerceIn(-limit, limit)
            playerZ = (playerZ + worldDz * speed * dt).coerceIn(-limit, limit)
            playerYaw = Math.toDegrees(atan2(worldDx.toDouble(), worldDz.toDouble())).toFloat()
            walkCycle += dt * (8.5f + speedNorm * 2.5f)
            walkSpeedNorm = (walkSpeedNorm + dt * 7f).coerceAtMost(1f)
        } else {
            walkSpeedNorm = (walkSpeedNorm - dt * 6f).coerceAtLeast(0f)
        }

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
        return best
    }

    fun teleportToZone(target: SpiralZone, x: Float = 0f, z: Float = 2f) {
        zone = target
        playerX = x
        playerZ = z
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
        spellId: String = ""
    ) {
        duelAnimFromPlayer = fromPlayer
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
    }
}
