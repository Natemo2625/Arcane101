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
    @Volatile var cameraPitch: Float = 26f
    @Volatile var moveInputX: Float = 0f
    @Volatile var moveInputY: Float = 0f
    @Volatile var walkCycle: Float = 0f
    @Volatile var playerSchool: MagicSchool = MagicSchool.FIRE
    @Volatile var playerAppearance: WizardAppearance = WizardAppearance()
    @Volatile var equippedPetId: String = "pet_imp"

    // 3D Quest Waypoint Beacon
    @Volatile var questBeaconActive: Boolean = false
    @Volatile var questBeaconX: Float = 0f
    @Volatile var questBeaconZ: Float = 0f

    // Character Customizer Turntable Preview mode (used by AvatarPreview3D)
    @Volatile var previewMode: Boolean = false
    @Volatile var previewSchool: MagicSchool = MagicSchool.FIRE
    @Volatile var previewAppearance: WizardAppearance = WizardAppearance()

    // Duel Arena animation state
    @Volatile var duelMode: Boolean = false
    @Volatile var duelEnemyId: String = "lost_soul"
    @Volatile var duelEnemySchool: MagicSchool = MagicSchool.DEATH
    @Volatile var duelEnemyIsBoss: Boolean = false
    @Volatile var duelAnimActive: Boolean = false
    @Volatile var duelAnimProgress: Float = -1f
    @Volatile var duelAnimFromPlayer: Boolean = true
    @Volatile var duelAnimSchool: MagicSchool = MagicSchool.FIRE
    @Volatile var duelAnimKind: com.example.model.SpellKind = com.example.model.SpellKind.DAMAGE
    @Volatile var duelAnimFizzled: Boolean = false
    @Volatile var duelAnimAmount: Int = 0
    @Volatile var duelAnimIsHeal: Boolean = false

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

        val mag = hypot(moveInputX, moveInputY)
        if (mag > 0.08f) {
            val rad = Math.toRadians(cameraYaw.toDouble())
            val forwardX = -sin(rad).toFloat()
            val forwardZ = -cos(rad).toFloat()
            val rightX = cos(rad).toFloat()
            val rightZ = -sin(rad).toFloat()

            val worldDx = (rightX * moveInputX + forwardX * (-moveInputY))
            val worldDz = (rightZ * moveInputX + forwardZ * (-moveInputY))
            val speed = 6.2f * mag.coerceAtMost(1f)

            val nextX = (playerX + worldDx * speed * dt).coerceIn(-19f, 19f)
            val nextZ = (playerZ + worldDz * speed * dt).coerceIn(-19f, 19f)
            playerX = nextX
            playerZ = nextZ
            playerYaw = Math.toDegrees(atan2(worldDx.toDouble(), worldDz.toDouble())).toFloat()
            walkCycle += dt * 10f
        } else {
            // Smoothly relax limb swing back toward neutral stance when idle
            val phaseMod = walkCycle % (2.0 * Math.PI).toFloat()
            if (kotlin.math.abs(phaseMod) > 0.08f) {
                walkCycle += (if (phaseMod > Math.PI) 1f else -1f) * dt * 6f
            }
        }

        val now = System.currentTimeMillis()
        for (wisp in content.wisps) {
            if (!isWispCollected(wisp.id, now)) {
                val dist = hypot(playerX - wisp.x, playerZ - wisp.z)
                if (dist < 1.35f) {
                    collectedWisps[wisp.id] = now
                    onCollectWisp(wisp)
                }
            }
        }

        // Check nearest interactable
        var bestDist = Float.MAX_VALUE
        var best: NearbyInteraction? = null

        for (npc in content.npcs) {
            val d = hypot(playerX - npc.x, playerZ - npc.z)
            if (d < 2.8f && d < bestDist) {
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

    fun triggerDuelCast(
        fromPlayer: Boolean,
        school: MagicSchool,
        spellKind: com.example.model.SpellKind,
        fizzled: Boolean,
        amount: Int,
        isHeal: Boolean
    ) {
        duelAnimFromPlayer = fromPlayer
        duelAnimSchool = school
        duelAnimKind = spellKind
        duelAnimFizzled = fizzled
        duelAnimAmount = amount
        duelAnimIsHeal = isHeal
        duelAnimProgress = 0f
        duelAnimActive = true
    }

    fun clearDuelAnim() {
        duelAnimActive = false
        duelAnimProgress = -1f
    }
}
