package com.example.world3d

import com.example.model.AppearanceSwatch
import com.example.model.MagicSchool
import com.example.model.SpellKind
import com.example.model.WizardAppearance
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object HumanAvatar3D {

    private fun rotateOffset(
        ox: Float,
        oy: Float,
        oz: Float,
        rxDeg: Float,
        rzDeg: Float
    ): Triple<Float, Float, Float> {
        val rx = Math.toRadians(rxDeg.toDouble())
        val rz = Math.toRadians(rzDeg.toDouble())
        val x1 = (ox * cos(rz) - oy * sin(rz)).toFloat()
        val y1 = (ox * sin(rz) + oy * cos(rz)).toFloat()
        val y2 = (y1 * cos(rx) - oz * sin(rx)).toFloat()
        val z2 = (y1 * sin(rx) + oz * cos(rx)).toFloat()
        return Triple(x1, y2, z2)
    }

    private data class RobeVisualStyle(
        val r: Float,
        val g: Float,
        val b: Float,
        val trimR: Float,
        val trimG: Float,
        val trimB: Float,
        val pauldronStyle: Int, // 0=tailored cloth, 1=armored war mantle, 2=wing mantle, 3=layered collar mantle
        val collarGlow: Float,
        val isArmoredPlate: Boolean = false
    )

    private data class NpcVisualPreset(
        val hatId: String,
        val robeId: String,
        val wandId: String,
        val hasBeard: Boolean = false,
        val hasPharaohNemes: Boolean = false,
        val hasTricorne: Boolean = false
    )

    private fun resolveNpcPreset(npcId: String, defaultHat: String, defaultRobe: String, defaultWand: String): NpcVisualPreset {
        return when (npcId) {
            "npc_ambrose" -> NpcVisualPreset("hat_bazaar_mage", "robe_celestial", "wand_starforged", hasBeard = true)
            "npc_elik" -> NpcVisualPreset("hat_apprentice", "robe_spec_myth", "wand_spec_myth", hasBeard = true)
            "npc_social_herald" -> NpcVisualPreset("hat_spec_life", "robe_spec_life", "wand_jade", hasBeard = false)
            "npc_steward" -> NpcVisualPreset("hat_apprentice", "robe_spec_balance", "wand_aether_scepter", hasBeard = false)
            "npc_ceren" -> NpcVisualPreset("hat_spec_myth", "robe_duelist", "wand_spec_myth", hasBeard = false)
            "npc_storm_warden" -> NpcVisualPreset("hat_archmage", "robe_spec_storm", "wand_tidecaller", hasBeard = false)
            "npc_ignatius" -> NpcVisualPreset("hat_emberforge", "robe_spec_fire", "wand_obsidian", hasBeard = true)
            "npc_borealis" -> NpcVisualPreset("hat_boreal_crown", "robe_relic_glacier", "wand_frost", hasBeard = false)
            "npc_selene" -> NpcVisualPreset("hat_bazaar_mage", "robe_aether_vestment", "wand_aether_scepter", hasBeard = false)
            "npc_sylva" -> NpcVisualPreset("hat_spec_life", "robe_spec_life", "wand_spec_life", hasBeard = false)
            "npc_kael" -> NpcVisualPreset("hat_spec_balance", "robe_spec_balance", "wand_spec_balance", hasBeard = true, hasPharaohNemes = true)
            "npc_bram" -> NpcVisualPreset("hat_relic_chronos", "robe_spec_myth", "wand_spec_myth", hasBeard = true)
            "npc_vesper" -> NpcVisualPreset("hat_gloom_hood", "robe_relic_lich", "wand_spec_death", hasBeard = false)
            "npc_captain_tempest" -> NpcVisualPreset("hat_spec_storm", "robe_spec_storm", "wand_spec_storm", hasBeard = true, hasTricorne = true)
            "npc_oracle_lyra" -> NpcVisualPreset("hat_celestial", "robe_aether_vestment", "wand_relic_zenith", hasBeard = false)
            else -> NpcVisualPreset(defaultHat, defaultRobe, defaultWand)
        }
    }

    private fun resolveRobeStyle(robeId: String, school: MagicSchool, trim: AppearanceSwatch): RobeVisualStyle {
        return when (robeId) {
            "robe_sunfire" -> RobeVisualStyle(0.84f, 0.24f, 0.12f, 1.0f, 0.72f, 0.18f, 1, 0.28f, isArmoredPlate = true)
            "robe_duelist" -> RobeVisualStyle(0.24f, 0.18f, 0.34f, 0.72f, 0.34f, 0.90f, 2, 0.22f)
            "robe_emberforge" -> RobeVisualStyle(0.32f, 0.14f, 0.14f, 1.0f, 0.44f, 0.12f, 3, 0.35f, isArmoredPlate = true)
            "robe_obsidian_plate" -> RobeVisualStyle(0.16f, 0.14f, 0.18f, 1.0f, 0.48f, 0.14f, 1, 0.42f, isArmoredPlate = true)
            "robe_glacier" -> RobeVisualStyle(0.34f, 0.64f, 0.88f, 0.84f, 0.96f, 1.0f, 3, 0.35f)
            "robe_celestial" -> RobeVisualStyle(0.26f, 0.22f, 0.54f, 0.98f, 0.82f, 0.26f, 2, 0.45f)
            "robe_eclipse_shroud" -> RobeVisualStyle(0.18f, 0.12f, 0.28f, 0.76f, 0.32f, 0.98f, 2, 0.50f)
            "robe_aether_vestment" -> RobeVisualStyle(0.24f, 0.30f, 0.66f, 1.0f, 0.88f, 0.34f, 2, 0.55f)
            "robe_spec_fire" -> RobeVisualStyle(0.88f, 0.22f, 0.10f, 1.0f, 0.82f, 0.20f, 1, 0.48f, isArmoredPlate = true)
            "robe_spec_ice" -> RobeVisualStyle(0.22f, 0.52f, 0.86f, 0.68f, 0.96f, 1.0f, 3, 0.48f, isArmoredPlate = true)
            "robe_spec_storm" -> RobeVisualStyle(0.36f, 0.18f, 0.72f, 0.98f, 0.88f, 0.22f, 2, 0.48f)
            "robe_spec_myth" -> RobeVisualStyle(0.76f, 0.56f, 0.18f, 0.26f, 0.48f, 0.86f, 3, 0.45f, isArmoredPlate = true)
            "robe_spec_life" -> RobeVisualStyle(0.14f, 0.58f, 0.30f, 0.96f, 0.84f, 0.30f, 2, 0.42f)
            "robe_spec_death" -> RobeVisualStyle(0.16f, 0.15f, 0.24f, 0.68f, 0.28f, 0.96f, 1, 0.48f, isArmoredPlate = true)
            "robe_bazaar_ember" -> RobeVisualStyle(0.76f, 0.24f, 0.14f, 0.96f, 0.68f, 0.22f, 1, 0.24f)
            "robe_bazaar_verdant" -> RobeVisualStyle(0.18f, 0.52f, 0.28f, 0.92f, 0.80f, 0.34f, 2, 0.24f)
            "robe_relic_glacier" -> RobeVisualStyle(0.24f, 0.60f, 0.94f, 0.86f, 0.98f, 1.0f, 3, 0.56f, isArmoredPlate = true)
            "robe_relic_lich" -> RobeVisualStyle(0.14f, 0.12f, 0.24f, 0.78f, 0.30f, 1.0f, 1, 0.56f, isArmoredPlate = true)
            "robe_spec_balance" -> RobeVisualStyle(0.78f, 0.60f, 0.28f, 0.20f, 0.42f, 0.78f, 3, 0.44f)
            else -> RobeVisualStyle(school.r, school.g, school.b, trim.r, trim.g, trim.b, 0, 0.12f)
        }
    }

    fun drawHumanWizard(
        ctx: WorldRenderContext,
        x: Float,
        z: Float,
        yaw: Float,
        walkPhase: Float,
        walkBlend: Float,
        idleBob: Float,
        school: MagicSchool,
        appearance: WizardAppearance,
        scale: Float,
        timeSec: Float,
        castPose: Float = 0f,
        hitRecoil: Float = 0f,
        equippedHatId: String = "hat_apprentice",
        equippedRobeId: String = "robe_apprentice",
        equippedWandId: String = "wand_ember",
        castKind: SpellKind = SpellKind.DAMAGE,
        castFizzled: Boolean = false,
        isAlive: Boolean = true,
        isNpc: Boolean = false,
        npcRoleHint: String = "",
        worldActionType: WorldActionAnim = WorldActionAnim.NONE,
        worldActionProgress: Float = 0f,
        isSeated: Boolean = false,
        npcId: String = ""
    ) {
        val npcPreset = if (isNpc && npcId.isNotBlank()) {
            resolveNpcPreset(npcId, equippedHatId, equippedRobeId, equippedWandId)
        } else {
            NpcVisualPreset(equippedHatId, equippedRobeId, equippedWandId)
        }
        val activeHatId = npcPreset.hatId
        val activeRobeId = npcPreset.robeId
        val activeWandId = npcPreset.wandId

        val skin = appearance.skinTone
        val hairCol = appearance.hairColor
        val trim = appearance.robeTrimColor
        val robeStyle = resolveRobeStyle(activeRobeId, school, trim)
        val robeMat = if (robeStyle.isArmoredPlate) MaterialPreset.METAL_STEEL else MaterialPreset.SILK_ROBE
        val trimMat = MaterialPreset.METAL_GOLD
        val hitGlow = if (isAlive) hitRecoil * 0.65f else 0f

        val phaseShift = (x * 0.37f + z * 0.53f)
        val breath = if (isAlive) sin(timeSec * 2.3f + phaseShift) * 0.014f else 0f
        val weightShift = if (isAlive && walkBlend < 0.1f) sin(timeSec * 1.15f + phaseShift) * 2.2f else 0f

        val wa = if (worldActionType != WorldActionAnim.NONE && worldActionProgress > 0f) {
            sin(worldActionProgress.coerceIn(0f, 1f) * PI.toFloat())
        } else 0f

        val fizzleFactor = if (castFizzled && castPose > 0.05f) castPose else 0f
        val activeCast = if (!castFizzled) castPose else 0f
        val isSupportCast = castKind == SpellKind.HEAL || castKind == SpellKind.HOT ||
            castKind == SpellKind.SHIELD || castKind == SpellKind.BLADE
        val isCharmCast = castKind == SpellKind.BLADE || castKind == SpellKind.SHIELD ||
            castKind == SpellKind.TRAP || castKind == SpellKind.WEAKNESS

        val npcWave = if (isNpc && isAlive) {
            val isTrainer = npcRoleHint.contains("Professor", ignoreCase = true) ||
                npcRoleHint.contains("Trainer", ignoreCase = true) ||
                npcRoleHint.contains("Master", ignoreCase = true)
            if (isTrainer) sin(timeSec * 1.9f + phaseShift) * 0.5f + 0.5f else 0f
        } else 0f
        val npcGreet = if (isNpc && isAlive && npcWave == 0f) {
            ((sin(timeSec * 1.4f + phaseShift) + 1f) * 0.5f) * 0.42f
        } else 0f

        val seatedPose = isSeated && isAlive && walkBlend < 0.1f
        val stride = if (seatedPose) 0f else sin(walkPhase) * walkBlend
        val strideCos = if (seatedPose) 0f else cos(walkPhase) * walkBlend
        val stepLift = if (seatedPose) 0f else abs(stride) * 0.052f
        val defeatDrop = if (!isAlive) -0.24f else 0f
        val seatedShiftY = if (seatedPose) 0.02f else 0f
        val victoryJump = if (!seatedPose && worldActionType == WorldActionAnim.VICTORY_CHEER) wa * 0.22f else 0f
        val portalFloat = if (!seatedPose && worldActionType == WorldActionAnim.CHANNEL_PORTAL) wa * 0.14f else 0f
        val bodyY = (if (seatedPose) 0f else idleBob) + stepLift + breath + defeatDrop + seatedShiftY + victoryJump + portalFloat

        val greetBow = if (worldActionType == WorldActionAnim.GREET_NPC) wa * 18f else 0f
        val portalLean = if (worldActionType == WorldActionAnim.CHANNEL_PORTAL) -wa * 10f else 0f
        val castLean = when {
            fizzleFactor > 0f -> -fizzleFactor * 18f
            isSupportCast -> -activeCast * 9f
            else -> activeCast * 14f
        }
        val torsoLean = if (!isAlive) 42f else if (seatedPose) -4f else (walkBlend * 5.5f - hitRecoil * 14f + castLean + greetBow + portalLean)
        val swayZ = if (!isAlive) 8f else if (seatedPose) 0f else (strideCos * 2.2f + weightShift + fizzleFactor * sin(timeSec * 22f) * 5f)
        val backShift = if (!isAlive) -0.08f else (-hitRecoil * 0.14f - fizzleFactor * 0.12f)

        ctx.drawGroundShadow(x, z, radius = (if (!isAlive) 0.54f else 0.46f) * scale, alpha = if (!isAlive) 0.28f else 0.38f)

        // 1. Seamless Articulated Human Legs (socketed Thigh -> seamless Knee -> Shin+Boot Cuff -> Sculpted Boot)
        val thighLen = 0.34f
        val shinLen = 0.34f
        for (side in listOf(-1f, 1f)) {
            val hipAngle = when {
                !isAlive -> if (side < 0f) 70f else 52f
                seatedPose -> -84f
                else -> (if (side < 0f) 1f else -1f) * stride * 34f - victoryJump * 22f
            }
            val kneeBend = when {
                !isAlive -> 82f
                seatedPose -> 78f
                else -> ((-stride * side).coerceAtLeast(0f) * 34f + walkBlend * 10f).coerceIn(0f, 48f)
            }
            val hipX = side * 0.112f
            val hipY = 0.75f + bodyY
            val hipZ = backShift

            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = hipX, pivotY = hipY, pivotZ = hipZ,
                jointRotX = hipAngle,
                sx = 0.086f, sy = thighLen, sz = 0.090f,
                r = 0.19f, g = 0.18f, b = 0.25f, mat = MaterialPreset.CLOTH
            )

            val hipRad = Math.toRadians(hipAngle.toDouble())
            val kneeX = hipX
            val kneeY = hipY - cos(hipRad).toFloat() * thighLen
            val kneeZ = hipZ - sin(hipRad).toFloat() * thighLen

            val shinAngle = when {
                !isAlive -> hipAngle - kneeBend
                seatedPose -> -6f
                else -> hipAngle + kneeBend
            }
            val shinRad = Math.toRadians(shinAngle.toDouble())
            ctx.drawLocalPivoted(
                ctx.humanShinBootMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle,
                sx = 0.086f, sy = shinLen, sz = 0.090f,
                r = 0.24f, g = 0.16f, b = 0.12f, mat = MaterialPreset.LEATHER
            )

            val ankleY = (kneeY - cos(shinRad).toFloat() * shinLen).coerceAtLeast(0.060f)
            val ankleZ = kneeZ - sin(shinRad).toFloat() * shinLen
            val footTilt = (shinAngle * 0.22f).coerceIn(-15f, 16f)
            ctx.drawLocalPivoted(
                ctx.humanBootFootMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = ankleY, pivotZ = ankleZ,
                jointRotX = footTilt,
                sx = 0.126f, sy = 0.112f, sz = 0.172f,
                r = 0.22f, g = 0.14f, b = 0.10f, mat = MaterialPreset.LEATHER
            )
        }

        // 2. Unified Tailored Robe Coat Skirt & Upper Torso (no detached boxes or floating belt donuts)
        val waistY = 0.76f + bodyY
        val skirtRotX = if (seatedPose) -62f else (torsoLean.coerceAtLeast(-6f) * 0.35f)
        val skirtDepth = 0.215f + walkBlend * 0.032f
        ctx.drawLocalPivoted(
            ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = waistY + 0.02f, pivotZ = backShift,
            jointRotX = skirtRotX, jointRotZ = swayZ,
            sx = 0.258f, sy = 0.44f, sz = skirtDepth,
            r = robeStyle.r * 0.90f, g = robeStyle.g * 0.90f, b = robeStyle.b * 0.90f, emissive = hitGlow,
            mat = robeMat, secR = robeStyle.trimR, secG = robeStyle.trimG, secB = robeStyle.trimB
        )

        ctx.drawLocalPivoted(
            ctx.humanTorsoMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = waistY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            sx = 0.248f, sy = 0.56f, sz = 0.195f,
            r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = hitGlow,
            mat = robeMat, secR = robeStyle.trimR, secG = robeStyle.trimG, secB = robeStyle.trimB
        )

        if (robeStyle.pauldronStyle >= 1) {
            ctx.drawLocalPivoted(
                ctx.diamondMesh, x, 0f, z, yaw, scale,
                pivotX = 0f, pivotY = waistY, pivotZ = backShift,
                jointRotX = torsoLean, jointRotZ = swayZ,
                offsetY = 0.38f, offsetZ = 0.168f,
                sx = 0.048f, sy = 0.072f, sz = 0.024f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                emissive = 0.70f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }

        val (upOffX, upOffY, upOffZ) = rotateOffset(0f, 0.53f, 0f, torsoLean, swayZ)
        val upperX = upOffX
        val upperY = waistY + upOffY
        val upperZ = backShift + upOffZ

        // Smooth tailored cape flowing naturally behind back (safe clearance behind torso, thighs & seated throne)
        val capeFlutter = if (!isAlive) 14f else if (seatedPose) 4f else (14f + walkBlend * (12f + sin(walkPhase * 2f) * 4f) + abs(sin(timeSec * 2.2f)) * 4f + activeCast * 16f + portalFloat * 32f)
        val capeAngleX = if (!isAlive) (torsoLean + 14f) else (torsoLean.coerceAtLeast(0f) * 0.42f + capeFlutter)
        ctx.drawLocalPivoted(
            ctx.capeMesh, x, 0f, z, yaw, scale,
            pivotX = upperX, pivotY = upperY - 0.02f, pivotZ = upperZ - 0.175f,
            jointRotX = capeAngleX, jointRotZ = swayZ * 0.4f,
            offsetY = -0.41f, offsetZ = -0.024f,
            sx = if (robeStyle.pauldronStyle >= 2) 0.50f else 0.42f, sy = 0.80f, sz = 0.48f,
            r = robeStyle.trimR * 0.85f, g = robeStyle.trimG * 0.85f, b = robeStyle.trimB * 0.85f,
            mat = MaterialPreset.CLOTH, secR = robeStyle.r, secG = robeStyle.g, secB = robeStyle.b
        )

        // 3. Seamless Articulated Arms (socketed Upper Arm -> Elbow -> Forearm + Sleeve Cuff -> 5-Finger Hand)
        val upperArmLen = 0.25f
        val forearmLen = 0.24f
        for (side in listOf(-1f, 1f)) {
            val armSwing = if (!isAlive) 0f else ((if (side < 0f) -1f else 1f) * stride * 28f + breath * 140f)
            val castArmX = when {
                !isAlive -> 18f
                fizzleFactor > 0f -> (if (side > 0f) 24f else 32f) * fizzleFactor
                isSupportCast -> -activeCast * 112f
                isCharmCast -> -activeCast * (if (side > 0f) 96f else 68f) + sin(activeCast * PI.toFloat() * 2f) * (if (side > 0f) 18f else 0f)
                else -> -activeCast * (if (side > 0f) 92f else 38f)
            }
            val worldArmX = when (worldActionType) {
                WorldActionAnim.GREET_NPC -> if (side > 0f) -wa * (84f + sin(timeSec * 10f) * 16f) else 0f
                WorldActionAnim.CHANNEL_PORTAL -> -wa * 116f
                WorldActionAnim.COLLECT_WISP -> -wa * 64f
                WorldActionAnim.VICTORY_CHEER -> -wa * (if (side > 0f) 128f else 108f)
                WorldActionAnim.NONE -> 0f
            }
            val npcArmX = if (isNpc && isAlive) {
                if (side > 0f) -npcWave * 74f - npcGreet * 42f else -npcWave * 28f
            } else 0f
            val shoulderAngleX = armSwing + castArmX + worldArmX + npcArmX + hitRecoil * 38f
            val raiseAbduct = ((-shoulderAngleX - 38f).coerceAtLeast(0f) * 0.25f).coerceAtMost(24f)
            val shoulderOutZ = when {
                !isAlive -> side * 14f
                worldActionType == WorldActionAnim.VICTORY_CHEER || worldActionType == WorldActionAnim.CHANNEL_PORTAL -> side * (5f + wa * 22f + raiseAbduct * 0.35f)
                isSupportCast && activeCast > 0f -> side * (5f + activeCast * 18f + raiseAbduct * 0.35f)
                isCharmCast && activeCast > 0f && side > 0f -> side * (5f + sin(activeCast * PI.toFloat()) * 24f + raiseAbduct * 0.35f)
                else -> side * (5f + raiseAbduct)
            }
            val elbowBendX = if (!isAlive) {
                -22f
            } else {
                (-14f - walkBlend * 14f - activeCast * (if (isSupportCast) 28f else 20f) - wa * 24f).coerceIn(-78f, 0f)
            }
            val (shOffX, shOffY, shOffZ) = rotateOffset(side * 0.245f, 0.47f, 0f, torsoLean, swayZ)
            val shoulderX = shOffX
            val shoulderY = waistY + shOffY
            val shoulderZ = backShift + shOffZ
            val pauldronRotX = (shoulderAngleX * 0.35f).coerceIn(-45f, 22f)

            // Contoured shoulder-to-elbow upper sleeve (merges inside torso shoulder slope seamlessly)
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = shoulderX, pivotY = shoulderY, pivotZ = shoulderZ,
                jointRotX = shoulderAngleX, jointRotZ = shoulderOutZ,
                sx = 0.078f, sy = upperArmLen, sz = 0.078f,
                r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = hitGlow, mat = robeMat
            )

            // Subtle tailored pauldron trim when wearing armored/master vestments (no detached round balls)
            when (robeStyle.pauldronStyle) {
                1 -> {
                    ctx.drawLocalPivoted(
                        ctx.capeMesh, x, 0f, z, yaw, scale,
                        pivotX = shoulderX, pivotY = shoulderY + 0.03f, pivotZ = shoulderZ,
                        jointRotX = pauldronRotX, jointRotZ = -side * 38f + shoulderOutZ * 0.4f,
                        offsetX = side * 0.03f, offsetY = -0.06f,
                        sx = 0.14f, sy = 0.15f, sz = 0.14f,
                        r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = 0.22f, mat = trimMat
                    )
                }
                2 -> {
                    ctx.drawLocalPivoted(
                        ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                        pivotX = shoulderX, pivotY = shoulderY + 0.02f, pivotZ = shoulderZ - 0.02f,
                        jointRotY = if (side < 0f) 180f else 0f, jointRotX = pauldronRotX * 0.6f, jointRotZ = 16f,
                        offsetX = side * 0.02f, offsetY = 0.04f,
                        sx = 0.18f, sy = 0.14f, sz = 0.12f,
                        r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = 0.24f, mat = trimMat
                    )
                }
                3 -> {
                    ctx.drawLocalPivoted(
                        ctx.capeMesh, x, 0f, z, yaw, scale,
                        pivotX = shoulderX, pivotY = shoulderY + 0.02f, pivotZ = shoulderZ,
                        jointRotX = pauldronRotX * 0.6f, jointRotZ = -side * 28f + shoulderOutZ * 0.35f,
                        offsetY = -0.05f,
                        sx = 0.15f, sy = 0.13f, sz = 0.15f,
                        r = robeStyle.r * 0.88f, g = robeStyle.g * 0.88f, b = robeStyle.b * 0.88f, mat = robeMat
                    )
                }
                else -> Unit
            }

            // Elbow pivot shares exact matching socket radius (0.72 * 0.078)
            val (elOffX, elOffY, elOffZ) = rotateOffset(0f, -upperArmLen, 0f, shoulderAngleX, shoulderOutZ)
            val elbowX = shoulderX + elOffX
            val elbowY = shoulderY + elOffY
            val elbowZ = shoulderZ + elOffZ

            val foreAngleX = shoulderAngleX + elbowBendX
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = elbowX, pivotY = elbowY, pivotZ = elbowZ,
                jointRotX = foreAngleX, jointRotZ = shoulderOutZ * 0.4f,
                sx = 0.078f, sy = forearmLen, sz = 0.078f,
                r = robeStyle.r * 0.94f, g = robeStyle.g * 0.94f, b = robeStyle.b * 0.94f, emissive = hitGlow,
                mat = robeMat, secR = robeStyle.trimR, secG = robeStyle.trimG, secB = robeStyle.trimB
            )

            val (haOffX, haOffY, haOffZ) = rotateOffset(0f, -forearmLen, 0f, foreAngleX, shoulderOutZ * 0.4f)
            val handX = elbowX + haOffX
            val handY = elbowY + haOffY
            val handZ = elbowZ + haOffZ

            // Sculpted 5-finger anatomical human hand tucked cleanly into sleeve wrist
            ctx.drawLocalPivoted(
                ctx.humanHandMesh, x, 0f, z, yaw, scale,
                pivotX = handX, pivotY = handY + 0.01f, pivotZ = handZ,
                jointRotY = if (side > 0f) -90f else 90f,
                jointRotX = foreAngleX, jointRotZ = shoulderOutZ * 0.4f,
                sx = 0.042f, sy = 0.105f, sz = 0.044f,
                r = skin.r, g = skin.g, b = skin.b, emissive = hitGlow, mat = MaterialPreset.SKIN
            )

            if (side > 0f) {
                drawEquippedWand(
                    ctx = ctx,
                    x = x, z = z, yaw = yaw, scale = scale,
                    handX = handX, handY = handY - 0.04f, handZ = handZ + 0.02f,
                    foreAngleX = foreAngleX,
                    shoulderOutZ = shoulderOutZ * 0.4f,
                    castPose = castPose,
                    school = school,
                    wandId = activeWandId,
                    timeSec = timeSec
                )
            }
        }

        // 4. Unified Sculpted Human Head + Integrated Neck + Eyes + Sculpted Hair + Hats
        val (hdOffX, hdOffY, hdOffZ) = rotateOffset(0f, 0.78f, walkBlend * 0.02f, torsoLean, swayZ)
        val headX = hdOffX
        val headY = waistY + hdOffY
        val headZ = backShift + hdOffZ
        val headNod = if (!isAlive) 22f else (greetBow * 0.55f - fizzleFactor * 14f)

        // Single continuous anatomical head+neck+ears+nose+lips+chin mesh
        ctx.drawLocal(
            ctx.humanHeadMesh, x, 0f, z, yaw, scale,
            headX, headY, headZ,
            sx = 0.205f, sy = 0.225f, sz = 0.205f, rotX = headNod,
            r = skin.r, g = skin.g, b = skin.b, emissive = hitGlow, mat = MaterialPreset.SKIN
        )

        // Flush almond eyes seated smoothly inside the head's orbital hollows
        for (eyeSide in listOf(-1f, 1f)) {
            val (eOffX, eOffY, eOffZ) = rotateOffset(eyeSide * 0.062f, 0.022f, 0.170f, headNod, 0f)
            val ex = headX + eOffX
            val ey = headY + eOffY
            val ez = headZ + eOffZ
            ctx.drawLocal(
                ctx.humanEyeMesh, x, 0f, z, yaw, scale,
                ex, ey, ez,
                sx = 0.032f, sy = 0.022f, sz = 0.018f, rotX = headNod,
                r = 0.98f, g = 0.98f, b = 0.99f, emissive = 0.05f, mat = MaterialPreset.MARBLE
            )
            ctx.drawLocal(
                ctx.humanEyeMesh, x, 0f, z, yaw, scale,
                ex, ey, ez + 0.005f,
                sx = 0.016f, sy = 0.017f, sz = 0.010f, rotX = headNod,
                r = 0.18f + school.r * 0.25f, g = 0.26f + school.g * 0.25f, b = 0.42f + school.b * 0.25f,
                mat = MaterialPreset.MAGIC_CRYSTAL
            )
            ctx.drawLocal(
                ctx.humanEyeMesh, x, 0f, z, yaw, scale,
                ex, ey, ez + 0.009f,
                sx = 0.008f, sy = 0.009f, sz = 0.006f, rotX = headNod,
                r = 0.04f, g = 0.04f, b = 0.06f, mat = MaterialPreset.STANDARD
            )
        }

        // Sculpted NPC Beard when appropriate for iconic named characters
        if (npcPreset.hasBeard) {
            ctx.drawLocal(
                ctx.beardMesh, x, 0f, z, yaw, scale,
                headX, headY, headZ,
                sx = 0.205f, sy = 0.225f, sz = 0.205f, rotX = headNod,
                r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
            )
        }

        // Layered sculpted hairstyle fitted closely to cranium (tucked cleanly when hat/hood worn)
        val enclosedHat = activeHatId in listOf(
            "hat_bazaar_mage", "hat_frostguard", "hat_bazaar_frost", "hat_spec_ice",
            "hat_gloom_hood", "hat_spec_death", "hat_emberforge", "hat_spec_fire", "hat_relic_helios"
        ) || (activeHatId == "hat_apprentice" && (appearance.hatStyleIndex == 0 || appearance.hatStyleIndex == 2))
        val hairMesh = if (enclosedHat) {
            ctx.hairTuckedMesh
        } else {
            ctx.hairStyleMeshes[appearance.hairStyleIndex.coerceIn(0, ctx.hairStyleMeshes.lastIndex)]
        }
        ctx.drawLocal(
            hairMesh, x, 0f, z, yaw, scale,
            headX, headY, headZ,
            sx = 0.208f, sy = 0.228f, sz = 0.208f, rotX = headNod,
            r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
        )

        drawEquippedHeadgear(
            ctx = ctx,
            x = x, z = z, yaw = yaw, scale = scale,
            headX = headX, headY = headY, headZ = headZ,
            headNod = headNod,
            hatId = activeHatId,
            hatStyleIndex = appearance.hatStyleIndex,
            school = school,
            trim = trim,
            timeSec = timeSec,
            hasPharaohNemes = npcPreset.hasPharaohNemes,
            hasTricorne = npcPreset.hasTricorne
        )
    }

    private fun drawEquippedWand(
        ctx: WorldRenderContext,
        x: Float,
        z: Float,
        yaw: Float,
        scale: Float,
        handX: Float,
        handY: Float,
        handZ: Float,
        foreAngleX: Float,
        shoulderOutZ: Float,
        castPose: Float,
        school: MagicSchool,
        wandId: String,
        timeSec: Float
    ) {
        val staffTilt = foreAngleX + 68f
        val (tipOffX, tipOffY, tipOffZ) = rotateOffset(0f, 1.07f, 0f, staffTilt, shoulderOutZ)
        val tipX = handX + tipOffX
        val tipY = handY + tipOffY
        val tipZ = handZ + tipOffZ
        val gemScale = 1f + castPose * 0.72f

        val shaftColor = when (wandId) {
            "wand_obsidian", "wand_spec_fire" -> Triple(0.18f, 0.12f, 0.14f)
            "wand_frost", "wand_spec_ice" -> Triple(0.58f, 0.84f, 0.98f)
            "wand_jade", "wand_spec_life" -> Triple(0.30f, 0.44f, 0.20f)
            "wand_eclipse", "wand_spec_death", "wand_astral_eclipse" -> Triple(0.22f, 0.16f, 0.34f)
            "wand_starforged", "wand_spec_myth", "wand_spec_balance", "wand_aether_scepter", "wand_relic_zenith" -> Triple(0.84f, 0.66f, 0.22f)
            "wand_tidecaller", "wand_spec_storm", "wand_skyiron", "wand_bazaar_storm", "wand_relic_tempest" -> Triple(0.22f, 0.34f, 0.62f)
            else -> Triple(0.42f, 0.26f, 0.14f)
        }
        val shaftMat = when (wandId) {
            "wand_starforged", "wand_spec_myth", "wand_spec_balance", "wand_aether_scepter", "wand_relic_zenith" -> MaterialPreset.METAL_GOLD
            "wand_frost", "wand_spec_ice" -> MaterialPreset.ICE_CRYSTAL
            "wand_obsidian", "wand_spec_fire" -> MaterialPreset.METAL_OBSIDIAN
            else -> MaterialPreset.WOOD_POLISHED
        }

        ctx.drawLocalPivoted(
            ctx.columnMesh, x, 0f, z, yaw, scale,
            pivotX = handX, pivotY = handY, pivotZ = handZ,
            jointRotX = staffTilt, jointRotZ = shoulderOutZ,
            offsetY = 0.30f,
            sx = 0.032f, sy = 1.54f, sz = 0.032f,
            r = shaftColor.first, g = shaftColor.second, b = shaftColor.third, mat = shaftMat
        )

        when (wandId) {
            "wand_tidecaller", "wand_spec_storm", "wand_skyiron", "wand_bazaar_storm", "wand_relic_tempest" -> {
                ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, tipX, tipY - 0.04f, tipZ, 0.32f, 0.045f, 0.06f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.72f, mat = MaterialPreset.METAL_STEEL)
                ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.16f, tipZ, 0.08f * gemScale, 0.38f * gemScale, 0.08f * gemScale, r = 0.98f, g = 0.88f, b = 0.28f, emissive = 0.85f, mat = MaterialPreset.METAL_GOLD)
                if (wandId == "wand_tidecaller" || wandId == "wand_spec_storm" || wandId == "wand_relic_tempest") {
                    for (s in listOf(-1f, 1f)) {
                        ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, tipX + s * 0.14f, tipY + 0.10f, tipZ, 0.055f, 0.26f, 0.055f, rotZ = -s * 12f, r = 0.35f, g = 0.88f, b = 1.0f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
                    }
                }
            }
            "wand_obsidian", "wand_spec_fire" -> {
                ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.12f, tipZ, 0.14f * gemScale, 0.36f * gemScale, 0.06f, rotY = 45f, r = 1.0f, g = 0.44f, b = 0.10f, emissive = 0.88f + castPose * 0.12f, mat = MaterialPreset.LAVA)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.24f, tipZ, 0.09f * gemScale, 0.16f * gemScale, 0.09f * gemScale, rotY = timeSec * 140f, r = 1.0f, g = 0.84f, b = 0.26f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "wand_frost", "wand_spec_ice" -> {
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.05f, tipZ, 0.16f * gemScale, 0.26f * gemScale, 0.16f * gemScale, rotY = timeSec * 90f, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.88f, mat = MaterialPreset.ICE_CRYSTAL)
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.05f, tipZ, 0.24f, 0.24f, 0.24f, rotX = 90f, rotY = timeSec * 120f, r = 0.84f, g = 0.98f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.ICE_CRYSTAL)
            }
            "wand_spec_myth" -> {
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.04f, tipZ, 0.15f * gemScale, 0.34f * gemScale, 0.15f * gemScale, rotZ = 90f, r = 0.90f, g = 0.70f, b = 0.22f, emissive = 0.38f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.gearMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.04f, tipZ, 0.28f, 0.28f, 0.28f, rotY = timeSec * 150f, rotX = 90f, r = 0.38f, g = 0.86f, b = 1.0f, emissive = 0.78f, mat = MaterialPreset.METAL_BRASS)
            }
            "wand_eclipse", "wand_spec_death", "wand_astral_eclipse" -> {
                ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, tipX + 0.12f, tipY + 0.06f, tipZ, 0.10f, 0.36f * gemScale, 0.06f, rotZ = -74f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.84f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.05f, tipZ, 0.09f * gemScale, 0.09f * gemScale, 0.09f * gemScale, r = 0.96f, g = 0.45f, b = 1.0f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "wand_starforged", "wand_aether_scepter", "wand_spec_balance", "wand_relic_zenith" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.06f, tipZ, 0.24f * gemScale, 0.24f * gemScale, 0.24f * gemScale, rotY = timeSec * 160f, rotX = 65f, r = 1.0f, g = 0.84f, b = 0.26f, emissive = 0.82f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.06f, tipZ, 0.10f * gemScale, 0.16f * gemScale, 0.10f * gemScale, rotY = -timeSec * 200f, r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "wand_jade", "wand_spec_life" -> {
                ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.06f, tipZ, 0.12f * gemScale, 0.14f * gemScale, 0.12f * gemScale, r = 0.24f, g = 0.95f, b = 0.52f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, tipX, tipY + 0.06f, tipZ, 0.22f, 0.22f, 0.22f, rotY = timeSec * 110f, r = 0.98f, g = 0.84f, b = 0.34f, emissive = 0.65f, mat = MaterialPreset.METAL_GOLD)
            }
            else -> {
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, tipX, tipY, tipZ, 0.105f * gemScale, 0.18f * gemScale, 0.105f * gemScale, rotY = timeSec * (110f + castPose * 220f), r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.78f + castPose * 0.22f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
    }

    private fun drawEquippedHeadgear(
        ctx: WorldRenderContext,
        x: Float,
        z: Float,
        yaw: Float,
        scale: Float,
        headX: Float,
        headY: Float,
        headZ: Float,
        headNod: Float,
        hatId: String,
        hatStyleIndex: Int,
        school: MagicSchool,
        trim: AppearanceSwatch,
        timeSec: Float,
        hasPharaohNemes: Boolean = false,
        hasTricorne: Boolean = false
    ) {
        if (hasPharaohNemes) {
            ctx.drawLocal(
                ctx.pharaohNemesMesh, x, 0f, z, yaw, scale,
                headX, headY + 0.04f, headZ,
                0.23f, 0.22f, 0.23f, rotX = headNod,
                r = 0.94f, g = 0.76f, b = 0.24f, mat = MaterialPreset.METAL_GOLD, secR = 0.16f, secG = 0.36f, secB = 0.72f
            )
            ctx.drawLocal(
                ctx.diamondMesh, x, 0f, z, yaw, scale,
                headX, headY + 0.24f, headZ + 0.21f,
                0.055f, 0.10f, 0.045f,
                r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.90f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
            return
        }
        if (hasTricorne) {
            ctx.drawLocal(
                ctx.tricorneHatMesh, x, 0f, z, yaw, scale,
                headX, headY + 0.22f, headZ - 0.01f,
                0.38f, 0.34f, 0.38f, rotX = headNod - 4f,
                r = 0.18f, g = 0.16f, b = 0.32f, mat = MaterialPreset.CLOTH
            )
            return
        }

        when (hatId) {
            "hat_bazaar_mage" -> {
                ctx.drawLocal(
                    ctx.wizardHatMesh, x, 0f, z, yaw, scale,
                    headX, headY + 0.32f, headZ - 0.02f,
                    0.44f, 0.48f, 0.44f, rotX = headNod,
                    r = 0.24f, g = 0.30f, b = 0.56f, mat = MaterialPreset.SILK_ROBE
                )
            }
            "hat_frostguard", "hat_bazaar_frost", "hat_spec_ice" -> {
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX, headY + 0.16f, headZ, 0.24f, 0.18f, 0.24f, rotX = headNod, r = 0.36f, g = 0.66f, b = 0.92f, mat = MaterialPreset.METAL_STEEL)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.23f, headZ + 0.20f, 0.07f, 0.12f, 0.05f, r = 0.45f, g = 0.95f, b = 1.0f, emissive = 0.9f, mat = MaterialPreset.ICE_CRYSTAL)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, headX + s * 0.22f, headY + 0.25f, headZ, 0.048f, 0.22f, 0.048f, rotZ = -s * 28f, r = 0.84f, g = 0.96f, b = 1.0f, emissive = 0.42f, mat = MaterialPreset.ICE_CRYSTAL)
                }
            }
            "hat_gloom_hood", "hat_spec_death" -> {
                ctx.drawLocal(
                    ctx.hoodCowlMesh, x, 0f, z, yaw, scale,
                    headX, headY + 0.04f, headZ,
                    0.34f, 0.32f, 0.34f, rotX = headNod,
                    r = 0.18f, g = 0.14f, b = 0.28f, mat = MaterialPreset.CLOTH
                )
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.24f, headZ + 0.21f, 0.055f, 0.09f, 0.04f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "hat_emberforge", "hat_spec_fire", "hat_relic_helios" -> {
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX, headY + 0.16f, headZ, 0.24f, 0.18f, 0.24f, rotX = headNod, r = 0.28f, g = 0.14f, b = 0.14f, mat = MaterialPreset.METAL_STEEL)
                ctx.drawLocal(ctx.featheredWingMesh, x, 0f, z, yaw, scale, headX, headY + 0.31f, headZ - 0.02f, 0.08f, 0.24f, 0.32f, rotY = 90f, r = 1.0f, g = 0.48f, b = 0.12f, emissive = 0.82f, mat = MaterialPreset.LAVA)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.21f, headZ + 0.20f, 0.06f, 0.10f, 0.04f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "hat_archmage", "hat_spec_storm" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.17f, headZ, 0.24f, 0.20f, 0.24f, rotX = headNod, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.45f, mat = MaterialPreset.METAL_GOLD)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.featheredWingMesh, x, 0f, z, yaw, scale, headX + s * 0.20f, headY + 0.20f, headZ - 0.02f, 0.20f, 0.16f, 0.07f, rotY = if (s < 0f) 180f else 0f, rotZ = 18f, r = 0.42f, g = 0.88f, b = 1.0f, emissive = 0.78f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.25f, headZ + 0.19f, 0.06f, 0.12f, 0.045f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "hat_boreal", "hat_boreal_crown", "hat_celestial", "hat_wyrmcrest", "hat_spec_myth", "hat_relic_chronos" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.17f, headZ, 0.24f, 0.20f, 0.24f, rotX = headNod, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.52f, mat = MaterialPreset.METAL_GOLD)
                for (i in 0..3) {
                    val ang = i * 90f + timeSec * 45f
                    val ox = cos(Math.toRadians(ang.toDouble())).toFloat() * 0.20f
                    val oz = sin(Math.toRadians(ang.toDouble())).toFloat() * 0.20f
                    ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX + ox, headY + 0.27f, headZ + oz, 0.05f, 0.10f, 0.05f, r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
            }
            "hat_spec_life" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.16f, headZ, 0.23f, 0.18f, 0.23f, rotX = headNod, r = 0.22f, g = 0.84f, b = 0.42f, emissive = 0.45f, mat = MaterialPreset.FOLIAGE)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, headX + s * 0.17f, headY + 0.27f, headZ, 0.038f, 0.24f, 0.038f, rotZ = -s * 24f, r = 0.48f, g = 0.32f, b = 0.16f, mat = MaterialPreset.WOOD_BARK)
                }
            }
            "hat_spec_balance" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.16f, headZ, 0.25f, 0.20f, 0.25f, rotX = headNod, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.38f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.23f, headZ + 0.20f, 0.06f, 0.11f, 0.05f, r = 1.0f, g = 0.88f, b = 0.26f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            else -> {
                when (hatStyleIndex) {
                    0 -> {
                        ctx.drawLocal(
                            ctx.wizardHatMesh, x, 0f, z, yaw, scale,
                            headX, headY + 0.30f, headZ - 0.02f,
                            0.42f, 0.45f, 0.42f, rotX = headNod,
                            r = school.r, g = school.g, b = school.b, mat = MaterialPreset.SILK_ROBE
                        )
                    }
                    1 -> {
                        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.16f, headZ, 0.22f, 0.18f, 0.22f, rotX = headNod, r = trim.r, g = trim.g, b = trim.b, emissive = 0.30f, mat = MaterialPreset.METAL_GOLD)
                        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.19f, headZ + 0.20f, 0.05f, 0.08f, 0.04f, r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
                    }
                    2 -> {
                        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX + 0.03f, headY + 0.22f, headZ - 0.02f, 0.27f, 0.10f, 0.27f, rotX = headNod - 10f, r = school.r, g = school.g, b = school.b, mat = MaterialPreset.CLOTH)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun companionPetWorldPos(playerX: Float, playerZ: Float, playerYaw: Float): Pair<Float, Float> =
        PetModels3D.companionPetWorldPos(playerX, playerZ, playerYaw)

    fun drawCompanionPet(
        ctx: WorldRenderContext,
        playerX: Float,
        playerZ: Float,
        playerYaw: Float,
        petId: String,
        t: Float,
        castReact: Float = 0f,
        isAlive: Boolean = true,
        petXOverride: Float? = null,
        petZOverride: Float? = null,
        petYawOverride: Float? = null,
        isPetCasting: Boolean = false
    ) {
        PetModels3D.drawCompanionPet(
            ctx = ctx,
            playerX = playerX,
            playerZ = playerZ,
            playerYaw = playerYaw,
            petId = petId,
            t = t,
            castReact = castReact,
            isAlive = isAlive,
            petXOverride = petXOverride,
            petZOverride = petZOverride,
            petYawOverride = petYawOverride,
            isPetCasting = isPetCasting
        )
    }
}
