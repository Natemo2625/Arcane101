package com.example.world3d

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
        val pauldronStyle: Int, // 0=classic orb, 1=spiked war, 2=wing/fin, 3=layered mantle
        val collarGlow: Float,
        val isArmoredPlate: Boolean = false
    )

    private fun resolveRobeStyle(robeId: String, school: MagicSchool, trim: com.example.model.AppearanceSwatch): RobeVisualStyle {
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
        worldActionProgress: Float = 0f
    ) {
        val skin = appearance.skinTone
        val hairCol = appearance.hairColor
        val trim = appearance.robeTrimColor
        val robeStyle = resolveRobeStyle(equippedRobeId, school, trim)
        val robeMat = if (robeStyle.isArmoredPlate) MaterialPreset.METAL_STEEL else MaterialPreset.SILK_ROBE
        val trimMat = MaterialPreset.METAL_GOLD
        val hitGlow = if (isAlive) hitRecoil * 0.65f else 0f

        // Natural breathing & idle weight shift
        val phaseShift = (x * 0.37f + z * 0.53f)
        val breath = if (isAlive) sin(timeSec * 2.3f + phaseShift) * 0.014f else 0f
        val weightShift = if (isAlive && walkBlend < 0.1f) sin(timeSec * 1.15f + phaseShift) * 2.4f else 0f

        // World action envelope (0 -> 1 -> 0 smooth bell curve where progress counts down 1->0)
        val wa = if (worldActionType != WorldActionAnim.NONE && worldActionProgress > 0f) {
            sin(worldActionProgress.coerceIn(0f, 1f) * PI.toFloat())
        } else 0f

        // Fizzle startle vs active casting arc
        val fizzleFactor = if (castFizzled && castPose > 0.05f) castPose else 0f
        val activeCast = if (!castFizzled) castPose else 0f
        val isSupportCast = castKind == SpellKind.HEAL || castKind == SpellKind.HOT ||
            castKind == SpellKind.SHIELD || castKind == SpellKind.BLADE
        val isCharmCast = castKind == SpellKind.BLADE || castKind == SpellKind.SHIELD ||
            castKind == SpellKind.TRAP || castKind == SpellKind.WEAKNESS

        // NPC role micro-animation (e.g., trainers draw arcane runes, bazaar/housing gesture welcomingly)
        val npcWave = if (isNpc && isAlive) {
            val isTrainer = npcRoleHint.contains("Professor", ignoreCase = true) ||
                npcRoleHint.contains("Trainer", ignoreCase = true) ||
                npcRoleHint.contains("Master", ignoreCase = true)
            if (isTrainer) sin(timeSec * 1.9f + phaseShift) * 0.5f + 0.5f else 0f
        } else 0f
        val npcGreet = if (isNpc && isAlive && npcWave == 0f) {
            ((sin(timeSec * 1.4f + phaseShift) + 1f) * 0.5f) * 0.42f
        } else 0f

        val stride = sin(walkPhase) * walkBlend
        val strideCos = cos(walkPhase) * walkBlend
        val stepLift = abs(stride) * 0.055f
        val defeatDrop = if (!isAlive) -0.24f else 0f
        val victoryJump = if (worldActionType == WorldActionAnim.VICTORY_CHEER) wa * 0.22f else 0f
        val portalFloat = if (worldActionType == WorldActionAnim.CHANNEL_PORTAL) wa * 0.14f else 0f
        val bodyY = idleBob + stepLift + breath + defeatDrop + victoryJump + portalFloat

        val greetBow = if (worldActionType == WorldActionAnim.GREET_NPC) wa * 18f else 0f
        val portalLean = if (worldActionType == WorldActionAnim.CHANNEL_PORTAL) -wa * 10f else 0f
        val castLean = when {
            fizzleFactor > 0f -> -fizzleFactor * 18f
            isSupportCast -> -activeCast * 9f
            else -> activeCast * 14f
        }
        val torsoLean = if (!isAlive) 42f else (walkBlend * 5.5f - hitRecoil * 14f + castLean + greetBow + portalLean)
        val swayZ = if (!isAlive) 8f else (strideCos * 2.2f + weightShift + fizzleFactor * sin(timeSec * 22f) * 5f)
        val backShift = if (!isAlive) -0.08f else (-hitRecoil * 0.14f - fizzleFactor * 0.12f)

        ctx.drawGroundShadow(x, z, radius = (if (!isAlive) 0.54f else 0.46f) * scale, alpha = if (!isAlive) 0.28f else 0.38f)

        // 1. Sculpted Anatomical Legs (Capsule Thighs -> Knee Greave -> Capsule Shins -> Ankle Boots + Soles)
        for (side in listOf(-1f, 1f)) {
            val hipAngle = if (!isAlive) {
                if (side < 0f) 70f else 52f
            } else {
                (if (side < 0f) 1f else -1f) * stride * 34f - victoryJump * 22f
            }
            val kneeBend = if (!isAlive) {
                82f
            } else {
                ((-stride * side).coerceAtLeast(0f) * 34f + walkBlend * 10f).coerceIn(0f, 48f)
            }
            val hipX = side * 0.12f
            val hipY = 0.74f + bodyY
            val hipZ = backShift

            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = hipX, pivotY = hipY, pivotZ = hipZ,
                jointRotX = hipAngle,
                offsetY = -0.17f,
                sx = 0.086f, sy = 0.36f, sz = 0.090f,
                r = 0.18f, g = 0.17f, b = 0.24f, mat = MaterialPreset.CLOTH
            )

            val hipRad = Math.toRadians(hipAngle.toDouble())
            val kneeX = hipX
            val kneeY = hipY - cos(hipRad).toFloat() * 0.33f
            val kneeZ = hipZ - sin(hipRad).toFloat() * 0.33f

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                kneeX, kneeY, kneeZ + 0.018f,
                sx = 0.086f, sy = 0.086f, sz = 0.086f,
                r = robeStyle.trimR * 0.78f, g = robeStyle.trimG * 0.78f, b = robeStyle.trimB * 0.78f,
                mat = trimMat
            )

            val shinAngle = hipAngle - kneeBend
            val shinRad = Math.toRadians(shinAngle.toDouble())
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle,
                offsetY = -0.16f,
                sx = 0.076f, sy = 0.33f, sz = 0.080f,
                r = 0.22f, g = 0.14f, b = 0.11f, mat = MaterialPreset.LEATHER
            )
            // Sculpted leather cuff + ankle-pivoted boot & sole (never detaches during stride)
            ctx.drawLocalPivoted(
                ctx.torusMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle,
                offsetY = -0.20f,
                sx = 0.094f, sy = 0.14f, sz = 0.094f,
                r = robeStyle.trimR * 0.85f, g = robeStyle.trimG * 0.85f, b = robeStyle.trimB * 0.85f,
                mat = trimMat
            )
            val ankleY = (kneeY - cos(shinRad).toFloat() * 0.31f).coerceAtLeast(0.065f)
            val ankleZ = kneeZ - sin(shinRad).toFloat() * 0.31f
            val footTilt = (shinAngle * 0.25f).coerceIn(-16f, 18f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = ankleY, pivotZ = ankleZ,
                jointRotX = footTilt,
                offsetY = -0.02f, offsetZ = 0.056f,
                sx = 0.132f, sy = 0.105f, sz = 0.24f,
                r = 0.24f, g = 0.14f, b = 0.10f, mat = MaterialPreset.LEATHER
            )
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = ankleY, pivotZ = ankleZ,
                jointRotX = footTilt,
                offsetY = -0.068f, offsetZ = 0.058f,
                sx = 0.138f, sy = 0.030f, sz = 0.255f,
                r = 0.09f, g = 0.07f, b = 0.07f, mat = MaterialPreset.STONE
            )
        }

        // 2. Pleated Lower Robe Coat & Gold Filigree Hem
        ctx.drawLocalPivoted(
            ctx.skirtMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.84f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.35f, jointRotZ = swayZ,
            offsetY = -0.25f,
            sx = 0.32f, sy = 0.52f, sz = 0.28f,
            r = robeStyle.r * 0.88f, g = robeStyle.g * 0.88f, b = robeStyle.b * 0.88f, emissive = hitGlow,
            mat = robeMat, secR = robeStyle.trimR, secG = robeStyle.trimG, secB = robeStyle.trimB
        )
        ctx.drawLocalPivoted(
            ctx.torusMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.84f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.35f, jointRotZ = swayZ,
            offsetY = -0.50f,
            sx = 0.34f, sy = 0.18f, sz = 0.30f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = robeStyle.collarGlow * 0.32f,
            mat = trimMat
        )

        // 3. Sculpted Leather Belt, Embossed Gold Buckle & Hip Spell Satchel
        ctx.drawLocalPivoted(
            ctx.torusMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.5f, jointRotZ = swayZ,
            sx = 0.24f, sy = 0.24f, sz = 0.20f,
            r = 0.22f, g = 0.14f, b = 0.09f, mat = MaterialPreset.LEATHER
        )
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.5f, jointRotZ = swayZ,
            offsetZ = 0.195f,
            sx = 0.11f, sy = 0.085f, sz = 0.048f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = 0.22f,
            mat = trimMat
        )
        ctx.drawLocal(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            -0.25f, 0.80f + bodyY, backShift + 0.05f,
            sx = 0.085f, sy = 0.13f, sz = 0.105f,
            r = 0.36f, g = 0.22f, b = 0.12f, mat = MaterialPreset.LEATHER
        )

        // 4. Anatomically Sculpted Torso, Tabard, Gem Medallion, Mantle Collar & Flowing Pleated Cape
        val waistY = 0.86f + bodyY
        ctx.drawLocalPivoted(
            ctx.torsoMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = waistY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            offsetY = 0.26f,
            sx = 0.225f, sy = 0.54f, sz = 0.175f,
            r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = hitGlow,
            mat = robeMat, secR = robeStyle.trimR, secG = robeStyle.trimG, secB = robeStyle.trimB
        )
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = waistY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            offsetY = 0.26f, offsetZ = 0.172f,
            sx = 0.145f, sy = 0.44f, sz = 0.046f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = robeStyle.collarGlow * 0.22f,
            mat = MaterialPreset.SILK_ROBE
        )
        if (robeStyle.pauldronStyle >= 1) {
            ctx.drawLocalPivoted(
                ctx.diamondMesh, x, 0f, z, yaw, scale,
                pivotX = 0f, pivotY = waistY, pivotZ = backShift,
                jointRotX = torsoLean, jointRotZ = swayZ,
                offsetY = 0.31f, offsetZ = 0.198f,
                sx = 0.072f, sy = 0.105f, sz = 0.036f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        // Compute transformed upper-torso anchor so collar, cape, shoulders, neck, and head follow torsoLean cleanly
        val (upOffX, upOffY, upOffZ) = rotateOffset(0f, 0.49f, 0f, torsoLean, swayZ)
        val upperX = upOffX
        val upperY = waistY + upOffY
        val upperZ = backShift + upOffZ

        // Layered Mantle Collar
        ctx.drawLocalPivoted(
            ctx.torusMesh, x, 0f, z, yaw, scale,
            pivotX = upperX, pivotY = upperY, pivotZ = upperZ,
            jointRotX = torsoLean * 0.55f, jointRotZ = swayZ,
            sx = 0.28f, sy = 0.32f, sz = 0.21f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = robeStyle.collarGlow * 0.30f,
            mat = trimMat
        )
        // Draped flowing cape anchored cleanly behind the collar/back so torso never pokes through
        val capeFlutter = if (!isAlive) 8f else (15f + walkBlend * (14f + sin(walkPhase * 2f) * 5f) + abs(sin(timeSec * 2.2f)) * 4f + activeCast * 18f + portalFloat * 45f)
        ctx.drawLocalPivoted(
            ctx.capeMesh, x, 0f, z, yaw, scale,
            pivotX = upperX, pivotY = upperY - 0.02f, pivotZ = upperZ - 0.21f,
            jointRotX = torsoLean * 0.35f - capeFlutter, jointRotZ = swayZ * 0.5f,
            offsetY = -0.42f, offsetZ = -0.02f,
            sx = if (robeStyle.pauldronStyle >= 2) 0.54f else 0.45f, sy = 0.84f, sz = 0.52f,
            r = robeStyle.trimR * 0.82f, g = robeStyle.trimG * 0.82f, b = robeStyle.trimB * 0.82f,
            mat = MaterialPreset.CLOTH, secR = robeStyle.r, secG = robeStyle.g, secB = robeStyle.b
        )

        // 5. Articulated Shoulders -> Capsule Arms -> Gauntlet Bracers -> Sculpted Hands & Wand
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
            val shoulderOutZ = when {
                !isAlive -> side * 14f
                worldActionType == WorldActionAnim.VICTORY_CHEER || worldActionType == WorldActionAnim.CHANNEL_PORTAL -> side * (6f + wa * 22f)
                isSupportCast && activeCast > 0f -> side * (6f + activeCast * 18f)
                isCharmCast && activeCast > 0f && side > 0f -> side * (6f + sin(activeCast * PI.toFloat()) * 24f)
                else -> side * 6f
            }
            val elbowBendX = if (!isAlive) {
                -22f
            } else {
                (-14f - walkBlend * 14f - activeCast * (if (isSupportCast) 28f else 20f) - wa * 24f).coerceIn(-78f, 0f)
            }
            val (shOffX, shOffY, shOffZ) = rotateOffset(side * 0.28f, 0.45f, 0f, torsoLean, swayZ)
            val shoulderX = shOffX
            val shoulderY = waistY + shOffY
            val shoulderZ = backShift + shOffZ

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                shoulderX, shoulderY, shoulderZ,
                sx = if (robeStyle.pauldronStyle == 3) 0.138f else 0.116f,
                sy = 0.112f, sz = 0.118f,
                r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB,
                emissive = hitGlow + robeStyle.collarGlow * 0.22f, mat = trimMat
            )
            when (robeStyle.pauldronStyle) {
                1 -> {
                    ctx.drawLocal(
                        ctx.hornMesh, x, 0f, z, yaw, scale,
                        shoulderX + side * 0.065f, shoulderY + 0.14f, shoulderZ,
                        sx = 0.052f, sy = 0.21f, sz = 0.052f, rotZ = -side * 24f,
                        r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = 0.28f, mat = trimMat
                    )
                }
                2 -> {
                    ctx.drawLocal(
                        ctx.wingMesh, x, 0f, z, yaw, scale,
                        shoulderX + side * 0.04f, shoulderY + 0.06f, shoulderZ - 0.02f,
                        sx = 0.21f, sy = 0.16f, sz = 0.15f,
                        rotY = if (side < 0f) 180f else 0f, rotZ = 14f,
                        r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = 0.28f, mat = trimMat
                    )
                }
                3 -> {
                    ctx.drawLocal(
                        ctx.torusMesh, x, 0f, z, yaw, scale,
                        shoulderX + side * 0.04f, shoulderY + 0.03f, shoulderZ,
                        sx = 0.152f, sy = 0.195f, sz = 0.152f, rotZ = -side * 16f,
                        r = robeStyle.r * 0.92f, g = robeStyle.g * 0.92f, b = robeStyle.b * 0.92f, mat = robeMat
                    )
                }
                else -> Unit
            }

            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = shoulderX, pivotY = shoulderY, pivotZ = shoulderZ,
                jointRotX = shoulderAngleX, jointRotZ = shoulderOutZ,
                offsetY = -0.12f,
                sx = 0.072f, sy = 0.26f, sz = 0.072f,
                r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = hitGlow, mat = robeMat
            )

            // Exact 3D elbow joint matching both shoulderAngleX AND shoulderOutZ
            val (elOffX, elOffY, elOffZ) = rotateOffset(0f, -0.23f, 0f, shoulderAngleX, shoulderOutZ)
            val elbowX = shoulderX + elOffX
            val elbowY = shoulderY + elOffY
            val elbowZ = shoulderZ + elOffZ

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                elbowX, elbowY, elbowZ,
                sx = 0.070f, sy = 0.070f, sz = 0.070f,
                r = robeStyle.r * 0.9f, g = robeStyle.g * 0.9f, b = robeStyle.b * 0.9f, mat = robeMat
            )

            val foreAngleX = shoulderAngleX + elbowBendX
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = elbowX, pivotY = elbowY, pivotZ = elbowZ,
                jointRotX = foreAngleX, jointRotZ = shoulderOutZ * 0.4f,
                offsetY = -0.12f,
                sx = 0.064f, sy = 0.25f, sz = 0.064f,
                r = robeStyle.r * 0.92f, g = robeStyle.g * 0.92f, b = robeStyle.b * 0.92f, emissive = hitGlow, mat = robeMat
            )
            // Metallic gauntlet bracer
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = elbowX, pivotY = elbowY, pivotZ = elbowZ,
                jointRotX = foreAngleX, jointRotZ = shoulderOutZ * 0.4f,
                offsetY = -0.18f,
                sx = 0.074f, sy = 0.09f, sz = 0.074f,
                r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, mat = trimMat
            )

            val (haOffX, haOffY, haOffZ) = rotateOffset(0f, -0.24f, 0f, foreAngleX, shoulderOutZ * 0.4f)
            val handX = elbowX + haOffX
            val handY = elbowY + haOffY
            val handZ = elbowZ + haOffZ
            ctx.drawLocal(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                handX, handY, handZ,
                sx = 0.064f, sy = 0.086f, sz = 0.074f,
                r = skin.r, g = skin.g, b = skin.b, emissive = hitGlow, mat = MaterialPreset.SKIN
            )

            if (side > 0f) {
                drawEquippedWand(
                    ctx = ctx,
                    x = x, z = z, yaw = yaw, scale = scale,
                    handX = handX, handY = handY, handZ = handZ,
                    foreAngleX = foreAngleX,
                    shoulderOutZ = shoulderOutZ * 0.4f,
                    castPose = castPose,
                    school = school,
                    wandId = equippedWandId,
                    timeSec = timeSec
                )
            }
        }

        // 6. Realistic Sculpted Human Head, Jawline, Nose Bridge, Lips, Ears & Expressive Iris Eyes
        val (nkOffX, nkOffY, nkOffZ) = rotateOffset(0f, 0.56f, 0f, torsoLean, swayZ)
        val (hdOffX, hdOffY, hdOffZ) = rotateOffset(0f, 0.73f, walkBlend * 0.025f, torsoLean, swayZ)
        val headX = hdOffX
        val headY = waistY + hdOffY
        val headZ = backShift + hdOffZ
        val headNod = if (!isAlive) 22f else (greetBow * 0.55f - fizzleFactor * 14f)
        ctx.drawLocal(
            ctx.capsuleMesh, x, 0f, z, yaw, scale,
            nkOffX, waistY + nkOffY, backShift + nkOffZ,
            sx = 0.082f, sy = 0.18f, sz = 0.082f,
            r = skin.r * 0.94f, g = skin.g * 0.92f, b = skin.b * 0.90f, mat = MaterialPreset.SKIN
        )
        ctx.drawLocal(
            ctx.headMesh, x, 0f, z, yaw, scale,
            headX, headY, headZ,
            sx = 0.205f, sy = 0.245f, sz = 0.212f, rotX = headNod,
            r = skin.r, g = skin.g, b = skin.b, mat = MaterialPreset.SKIN
        )
        for (earSide in listOf(-1f, 1f)) {
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                headX + earSide * 0.195f, headY - 0.01f, headZ - 0.015f,
                sx = 0.030f, sy = 0.052f, sz = 0.034f,
                r = skin.r * 0.92f, g = skin.g * 0.87f, b = skin.b * 0.85f, mat = MaterialPreset.SKIN
            )
        }
        // Sculpted nose bridge & tip
        ctx.drawLocal(
            ctx.capsuleMesh, x, 0f, z, yaw, scale,
            headX, headY - 0.01f, headZ + 0.205f,
            sx = 0.022f, sy = 0.068f, sz = 0.028f, rotX = -14f,
            r = skin.r * 0.95f, g = skin.g * 0.89f, b = skin.b * 0.85f, mat = MaterialPreset.SKIN
        )
        // Natural lips
        ctx.drawLocal(
            ctx.capsuleMesh, x, 0f, z, yaw, scale,
            headX, headY - 0.095f, headZ + 0.186f,
            sx = 0.052f, sy = 0.018f, sz = 0.022f, rotZ = 90f,
            r = skin.r * 0.72f, g = skin.g * 0.48f, b = skin.b * 0.48f, mat = MaterialPreset.SKIN
        )
        // Recessed realistic eyes (sclera + colored iris + pupil + specular catchlight) & natural arched brows
        for (eyeSide in listOf(-1f, 1f)) {
            val ex = headX + eyeSide * 0.072f
            val ey = headY + 0.028f
            val ez = headZ + 0.182f
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                ex, ey, ez,
                sx = 0.036f, sy = 0.028f, sz = 0.018f,
                r = 0.98f, g = 0.98f, b = 0.99f, emissive = 0.08f, mat = MaterialPreset.MARBLE
            )
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                ex, ey, ez + 0.014f,
                sx = 0.020f, sy = 0.021f, sz = 0.012f,
                r = 0.18f + school.r * 0.25f, g = 0.26f + school.g * 0.25f, b = 0.42f + school.b * 0.25f,
                mat = MaterialPreset.MAGIC_CRYSTAL
            )
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                ex, ey, ez + 0.021f,
                sx = 0.011f, sy = 0.012f, sz = 0.008f,
                r = 0.04f, g = 0.04f, b = 0.06f, mat = MaterialPreset.STANDARD
            )
            ctx.drawLocal(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                ex, headY + 0.074f, headZ + 0.188f,
                sx = 0.016f, sy = 0.068f, sz = 0.018f, rotZ = 90f - eyeSide * 8f,
                r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
            )
        }

        // 7. Layered Sculpted Hairstyles (0..4) tucked cleanly under hats/helmets/hoods
        val enclosedHat = equippedHatId in listOf(
            "hat_bazaar_mage", "hat_frostguard", "hat_bazaar_frost", "hat_spec_ice",
            "hat_gloom_hood", "hat_spec_death", "hat_emberforge", "hat_spec_fire", "hat_relic_helios"
        ) || (equippedHatId == "hat_apprentice" && (appearance.hatStyleIndex == 0 || appearance.hatStyleIndex == 2))
        ctx.drawLocal(
            ctx.sphereMesh, x, 0f, z, yaw, scale,
            headX, headY + if (enclosedHat) 0.032f else 0.052f, headZ - 0.022f,
            sx = if (enclosedHat) 0.208f else 0.220f,
            sy = if (enclosedHat) 0.185f else 0.205f,
            sz = if (enclosedHat) 0.210f else 0.222f,
            r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
        )
        when (appearance.hairStyleIndex) {
            0 -> {
                for (i in -2..2) {
                    ctx.drawLocal(
                        ctx.capsuleMesh, x, 0f, z, yaw, scale,
                        headX + i * 0.058f, headY - 0.03f, headZ - 0.16f,
                        sx = 0.056f, sy = 0.19f, sz = 0.060f, rotX = 12f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                    )
                }
            }
            1 -> {
                ctx.drawLocal(
                    ctx.capeMesh, x, 0f, z, yaw, scale,
                    headX, headY - 0.20f, headZ - 0.20f,
                    sx = 0.36f, sy = 0.54f, sz = 0.42f, rotX = -10f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                )
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(
                        ctx.capsuleMesh, x, 0f, z, yaw, scale,
                        headX + s * 0.188f, headY - 0.15f, headZ - 0.045f,
                        sx = 0.060f, sy = 0.40f, sz = 0.060f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                    )
                }
            }
            2 -> {
                if (!enclosedHat) {
                    for (i in -2..2) {
                        ctx.drawLocal(
                            ctx.hornMesh, x, 0f, z, yaw, scale,
                            headX + i * 0.062f, headY + 0.24f - abs(i) * 0.03f, headZ + 0.03f - abs(i) * 0.03f,
                            sx = 0.054f, sy = 0.20f, sz = 0.054f, rotX = -15f,
                            r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                        )
                    }
                }
            }
            3 -> {
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(
                        ctx.capsuleMesh, x, 0f, z, yaw, scale,
                        headX + s * 0.205f, headY - 0.20f, headZ - 0.04f,
                        sx = 0.054f, sy = 0.44f, sz = 0.054f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                    )
                    ctx.drawLocal(
                        ctx.torusMesh, x, 0f, z, yaw, scale,
                        headX + s * 0.205f, headY - 0.41f, headZ - 0.04f,
                        sx = 0.064f, sy = 0.064f, sz = 0.064f,
                        r = trim.r, g = trim.g, b = trim.b, mat = trimMat
                    )
                }
            }
            else -> {
                ctx.drawLocal(
                    ctx.capsuleMesh, x, 0f, z, yaw, scale,
                    headX + 0.05f, headY + (if (enclosedHat) 0.09f else 0.12f), headZ + 0.14f,
                    sx = 0.060f, sy = 0.22f, sz = 0.068f, rotZ = 68f, rotY = 18f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                )
                ctx.drawLocal(
                    ctx.capeMesh, x, 0f, z, yaw, scale,
                    headX, headY - 0.08f, headZ - 0.19f,
                    sx = 0.32f, sy = 0.28f, sz = 0.42f, rotX = -8f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b, mat = MaterialPreset.FUR
                )
            }
        }

        drawEquippedHeadgear(
            ctx = ctx,
            x = x, z = z, yaw = yaw, scale = scale,
            headX = headX, headY = headY, headZ = headZ,
            hatId = equippedHatId,
            hatStyleIndex = appearance.hatStyleIndex,
            school = school,
            trim = trim,
            timeSec = timeSec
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
        hatId: String,
        hatStyleIndex: Int,
        school: MagicSchool,
        trim: com.example.model.AppearanceSwatch,
        timeSec: Float
    ) {
        when (hatId) {
            "hat_bazaar_mage" -> {
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX, headY + 0.215f, headZ, 0.50f, 0.055f, 0.50f, r = 0.22f, g = 0.26f, b = 0.48f, mat = MaterialPreset.SILK_ROBE)
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.26f, headZ, 0.26f, 0.18f, 0.26f, r = 0.36f, g = 0.86f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, headX, headY + 0.55f, headZ - 0.03f, 0.27f, 0.58f, 0.27f, rotX = -10f, r = 0.28f, g = 0.34f, b = 0.62f, mat = MaterialPreset.SILK_ROBE)
            }
            "hat_frostguard", "hat_bazaar_frost", "hat_spec_ice" -> {
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX, headY + 0.175f, headZ, 0.27f, 0.23f, 0.27f, r = 0.36f, g = 0.66f, b = 0.92f, mat = MaterialPreset.METAL_STEEL)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.26f, headZ + 0.21f, 0.08f, 0.14f, 0.06f, r = 0.45f, g = 0.95f, b = 1.0f, emissive = 0.9f, mat = MaterialPreset.ICE_CRYSTAL)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, headX + s * 0.25f, headY + 0.27f, headZ, 0.055f, 0.26f, 0.055f, rotZ = -s * 28f, r = 0.84f, g = 0.96f, b = 1.0f, emissive = 0.42f, mat = MaterialPreset.ICE_CRYSTAL)
                }
            }
            "hat_gloom_hood", "hat_spec_death" -> {
                ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, headX, headY + 0.28f, headZ - 0.03f, 0.36f, 0.48f, 0.38f, rotX = -16f, r = 0.18f, g = 0.14f, b = 0.28f, mat = MaterialPreset.CLOTH)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, headX + s * 0.22f, headY + 0.27f, headZ + 0.05f, 0.052f, 0.28f, 0.052f, rotZ = -s * 22f, r = 0.88f, g = 0.84f, b = 0.72f, emissive = 0.25f, mat = MaterialPreset.SCALES_BONE)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.24f, headZ + 0.23f, 0.06f, 0.10f, 0.05f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "hat_emberforge", "hat_spec_fire", "hat_relic_helios" -> {
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX, headY + 0.175f, headZ, 0.27f, 0.23f, 0.27f, r = 0.28f, g = 0.14f, b = 0.14f, mat = MaterialPreset.METAL_STEEL)
                ctx.drawLocal(ctx.wingMesh, x, 0f, z, yaw, scale, headX, headY + 0.34f, headZ - 0.02f, 0.09f, 0.28f, 0.36f, rotY = 90f, r = 1.0f, g = 0.48f, b = 0.12f, emissive = 0.82f, mat = MaterialPreset.LAVA)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.23f, headZ + 0.23f, 0.07f, 0.11f, 0.05f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "hat_archmage", "hat_spec_storm" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.19f, headZ, 0.26f, 0.24f, 0.26f, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.45f, mat = MaterialPreset.METAL_GOLD)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.wingMesh, x, 0f, z, yaw, scale, headX + s * 0.22f, headY + 0.22f, headZ - 0.02f, 0.22f, 0.18f, 0.08f, rotY = if (s < 0f) 180f else 0f, rotZ = 18f, r = 0.42f, g = 0.88f, b = 1.0f, emissive = 0.78f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.28f, headZ + 0.19f, 0.07f, 0.14f, 0.05f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "hat_boreal", "hat_boreal_crown", "hat_celestial", "hat_wyrmcrest", "hat_spec_myth", "hat_relic_chronos" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.19f, headZ, 0.26f, 0.24f, 0.26f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.52f, mat = MaterialPreset.METAL_GOLD)
                for (i in 0..3) {
                    val ang = i * 90f + timeSec * 45f
                    val ox = cos(Math.toRadians(ang.toDouble())).toFloat() * 0.22f
                    val oz = sin(Math.toRadians(ang.toDouble())).toFloat() * 0.22f
                    ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX + ox, headY + 0.30f, headZ + oz, 0.055f, 0.12f, 0.055f, r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
            }
            "hat_spec_life" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.17f, headZ, 0.25f, 0.22f, 0.25f, r = 0.22f, g = 0.84f, b = 0.42f, emissive = 0.45f, mat = MaterialPreset.FOLIAGE)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, headX + s * 0.19f, headY + 0.30f, headZ, 0.042f, 0.28f, 0.042f, rotZ = -s * 24f, r = 0.48f, g = 0.32f, b = 0.16f, mat = MaterialPreset.WOOD_BARK)
                    ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, headX + s * 0.27f, headY + 0.42f, headZ, 0.07f, 0.07f, 0.07f, r = 0.28f, g = 0.94f, b = 0.50f, emissive = 0.72f, mat = MaterialPreset.FOLIAGE)
                }
            }
            "hat_spec_balance" -> {
                ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.18f, headZ, 0.28f, 0.24f, 0.28f, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.38f, mat = MaterialPreset.METAL_GOLD)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.capeMesh, x, 0f, z, yaw, scale, headX + s * 0.24f, headY - 0.02f, headZ - 0.02f, 0.14f, 0.36f, 0.24f, rotZ = s * 12f, r = 0.18f, g = 0.40f, b = 0.78f, mat = MaterialPreset.SILK_ROBE)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.26f, headZ + 0.23f, 0.07f, 0.13f, 0.06f, r = 1.0f, g = 0.88f, b = 0.26f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            else -> {
                when (hatStyleIndex) {
                    0 -> {
                        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX, headY + 0.215f, headZ, 0.48f, 0.05f, 0.48f, r = school.r * 0.72f, g = school.g * 0.72f, b = school.b * 0.72f, mat = MaterialPreset.SILK_ROBE)
                        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.255f, headZ, 0.25f, 0.16f, 0.25f, r = trim.r, g = trim.g, b = trim.b, mat = MaterialPreset.METAL_GOLD)
                        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, headX, headY + 0.54f, headZ - 0.03f, 0.27f, 0.57f, 0.27f, rotX = -8f, r = school.r, g = school.g, b = school.b, mat = MaterialPreset.SILK_ROBE)
                    }
                    1 -> {
                        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, headX, headY + 0.17f, headZ, 0.24f, 0.20f, 0.24f, r = trim.r, g = trim.g, b = trim.b, emissive = 0.30f, mat = MaterialPreset.METAL_GOLD)
                        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, headX, headY + 0.21f, headZ + 0.23f, 0.06f, 0.09f, 0.05f, r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
                    }
                    2 -> {
                        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, headX + 0.04f, headY + 0.24f, headZ - 0.02f, 0.30f, 0.12f, 0.30f, rotX = -10f, r = school.r, g = school.g, b = school.b, mat = MaterialPreset.CLOTH)
                        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, headX + 0.04f, headY + 0.27f, headZ + 0.19f, 0.05f, 0.05f, 0.05f, r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
                    }
                    else -> Unit
                }
            }
        }
    }

    fun drawCompanionPet(
        ctx: WorldRenderContext,
        playerX: Float,
        playerZ: Float,
        playerYaw: Float,
        petId: String,
        t: Float,
        castReact: Float = 0f,
        isAlive: Boolean = true
    ) {
        val rad = Math.toRadians(playerYaw.toDouble())
        val rightX = cos(rad).toFloat()
        val rightZ = -sin(rad).toFloat()
        val fwdX = sin(rad).toFloat()
        val fwdZ = cos(rad).toFloat()
        val px = playerX - rightX * 1.08f - fwdX * 0.48f
        val pz = playerZ - rightZ * 1.08f - fwdZ * 0.48f
        val hop = if (isAlive && castReact > 0.05f) sin(castReact * PI.toFloat() * 2f) * 0.22f else 0f
        val bob = if (!isAlive) 0.26f else (sin(t * 4.2f) * 0.10f + 0.56f + hop)

        ctx.drawGroundShadow(px, pz, radius = 0.25f, alpha = if (isAlive) 0.26f else 0.16f)

        when (petId) {
            "pet_enchanted" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.20f, 0.20f, r = 0.92f, g = 0.74f, b = 0.24f, emissive = 0.22f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.gearMesh, px, bob, pz, t * 110f, 1f, 0f, 0f, 0f, 0.34f, 0.34f, 0.34f, rotX = 65f, r = 0.45f, g = 0.85f, b = 1f, emissive = 0.6f, mat = MaterialPreset.METAL_BRASS)
            }
            "pet_fennec" -> {
                ctx.drawLocal(ctx.capsuleMesh, px, bob - 0.12f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.16f, 0.32f, 0.16f, rotX = 90f, r = 0.45f, g = 0.30f, b = 0.86f, mat = MaterialPreset.FUR)
                ctx.drawLocal(ctx.headMesh, px, bob + 0.04f, pz, playerYaw, 1f, 0f, 0f, 0.16f, 0.13f, 0.12f, 0.15f, r = 0.52f, g = 0.36f, b = 0.92f, mat = MaterialPreset.FUR)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, px, bob + 0.16f, pz, playerYaw, 1f, s * 0.08f, 0f, 0.14f, 0.05f, 0.18f, 0.05f, rotZ = -s * 18f, r = 0.95f, g = 0.82f, b = 0.32f, mat = MaterialPreset.FUR)
                }
            }
            "pet_phoenix" -> {
                val flap = sin(t * 10f) * 32f
                ctx.drawLocal(ctx.capsuleMesh, px, bob + 0.12f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.14f, 0.28f, 0.16f, rotX = 65f, r = 0.98f, g = 0.46f, b = 0.12f, emissive = 0.55f, mat = MaterialPreset.LAVA)
                ctx.drawLocal(ctx.coneMesh, px, bob + 0.18f, pz, playerYaw, 1f, 0f, 0f, 0.17f, 0.04f, 0.10f, 0.04f, rotX = 85f, r = 1.0f, g = 0.86f, b = 0.26f, mat = MaterialPreset.METAL_GOLD)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(
                        ctx.wingMesh, px, bob + 0.14f, pz, playerYaw, 1f,
                        pivotX = s * 0.10f, pivotY = 0.02f, pivotZ = 0f,
                        jointRotY = if (s < 0f) 180f else 0f, jointRotZ = flap,
                        sx = 0.36f, sy = 0.18f, sz = 0.16f,
                        r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.55f, mat = MaterialPreset.LAVA
                    )
                }
            }
            "pet_yeti" -> {
                ctx.drawLocal(ctx.torsoMesh, px, bob - 0.10f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.22f, 0.28f, 0.20f, r = 0.82f, g = 0.92f, b = 1.0f, mat = MaterialPreset.FUR)
                ctx.drawLocal(ctx.headMesh, px, bob + 0.14f, pz, playerYaw, 1f, 0f, 0f, 0.04f, 0.16f, 0.15f, 0.16f, r = 0.92f, g = 0.97f, b = 1.0f, mat = MaterialPreset.FUR)
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.36f, pz, t * 90f, 1f, 0f, 0f, 0f, 0.10f, 0.14f, 0.10f, r = 0.28f, g = 0.84f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.ICE_CRYSTAL)
            }
            "pet_wyrm" -> {
                ctx.drawLocal(ctx.capsuleMesh, px, bob + 0.10f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.15f, 0.36f, 0.15f, rotX = 85f, r = 0.28f, g = 0.20f, b = 0.58f, emissive = 0.30f, mat = MaterialPreset.SCALES_BONE)
                ctx.drawLocal(ctx.torusMesh, px, bob + 0.10f, pz, -t * 120f, 1f, 0f, 0f, 0f, 0.42f, 0.42f, 0.42f, r = 0.98f, g = 0.80f, b = 0.25f, emissive = 0.68f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.36f, pz, t * 140f, 1f, 0f, 0f, 0f, 0.10f, 0.18f, 0.10f, r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "pet_frost_spirit" -> {
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.14f, pz, t * 90f, 1f, 0f, 0f, 0f, 0.18f, 0.30f, 0.18f, r = 0.48f, g = 0.92f, b = 1.0f, emissive = 0.75f, mat = MaterialPreset.ICE_CRYSTAL)
                ctx.drawLocal(ctx.torusMesh, px, bob + 0.14f, pz, -t * 140f, 1f, 0f, 0f, 0f, 0.40f, 0.40f, 0.40f, rotX = 45f, r = 0.85f, g = 0.98f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.ICE_CRYSTAL)
            }
            "pet_star_dragon" -> {
                val wingFlap = sin(t * 9f) * 32f
                ctx.drawLocal(ctx.capsuleMesh, px, bob + 0.16f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.15f, 0.34f, 0.15f, rotX = 85f, r = 0.95f, g = 0.78f, b = 0.22f, emissive = 0.38f, mat = MaterialPreset.SCALES_BONE)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(
                        ctx.wingMesh, px, bob + 0.18f, pz, playerYaw, 1f,
                        pivotX = s * 0.10f, pivotY = 0.02f, pivotZ = 0f,
                        jointRotY = if (s < 0f) 180f else 0f, jointRotZ = wingFlap,
                        sx = 0.38f, sy = 0.20f, sz = 0.18f,
                        r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.MAGIC_CRYSTAL
                    )
                }
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.24f, pz, playerYaw, 1f, 0f, 0f, 0.22f, 0.08f, 0.12f, 0.12f, r = 1.0f, g = 0.90f, b = 0.40f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "pet_brass_owl" -> {
                val wingFlap = sin(t * 8f) * 26f
                ctx.drawLocal(ctx.torsoMesh, px, bob + 0.16f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.26f, 0.16f, r = 0.86f, g = 0.66f, b = 0.24f, emissive = 0.28f, mat = MaterialPreset.METAL_BRASS)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(
                        ctx.wingMesh, px, bob + 0.18f, pz, playerYaw, 1f,
                        pivotX = s * 0.12f, pivotY = 0.04f, pivotZ = 0f,
                        jointRotY = if (s < 0f) 180f else 0f, jointRotZ = wingFlap,
                        sx = 0.32f, sy = 0.18f, sz = 0.14f,
                        r = 0.45f, g = 0.78f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.METAL_STEEL
                    )
                    ctx.drawLocal(ctx.sphereMesh, px, bob + 0.26f, pz, playerYaw, 1f, s * 0.07f, 0f, 0.16f, 0.042f, 0.042f, 0.03f, r = 0.45f, g = 0.95f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
            }
            "pet_bazaar_shade" -> {
                ctx.drawLocal(ctx.torsoMesh, px, bob + 0.08f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.28f, 0.18f, r = 0.24f, g = 0.16f, b = 0.40f, emissive = 0.42f, mat = MaterialPreset.CLOTH)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, px, bob + 0.30f, pz, playerYaw, 1f, s * 0.08f, 0f, 0f, 0.045f, 0.15f, 0.045f, rotZ = -s * 16f, r = 0.76f, g = 0.34f, b = 1.0f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
                ctx.drawLocal(ctx.torusMesh, px, bob + 0.08f, pz, -t * 110f, 1f, 0f, 0f, 0f, 0.34f, 0.34f, 0.34f, r = 0.72f, g = 0.30f, b = 0.98f, emissive = 0.65f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            "pet_relic_sylvan" -> {
                ctx.drawLocal(ctx.torsoMesh, px, bob + 0.08f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.26f, 0.18f, r = 0.18f, g = 0.78f, b = 0.38f, emissive = 0.38f, mat = MaterialPreset.FOLIAGE)
                ctx.drawLocal(ctx.canopyMesh, px, bob + 0.28f, pz, t * 70f, 1f, 0f, 0f, 0f, 0.16f, 0.16f, 0.16f, r = 0.34f, g = 0.96f, b = 0.52f, emissive = 0.52f, mat = MaterialPreset.FOLIAGE)
                ctx.drawLocal(ctx.torusMesh, px, bob + 0.08f, pz, t * 130f, 1f, 0f, 0f, 0f, 0.36f, 0.36f, 0.36f, r = 0.98f, g = 0.84f, b = 0.30f, emissive = 0.75f, mat = MaterialPreset.METAL_GOLD)
            }
            else -> {
                ctx.drawLocal(ctx.torsoMesh, px, bob, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.26f, 0.18f, r = 0.95f, g = 0.36f, b = 0.18f, emissive = 0.35f, mat = MaterialPreset.SCALES_BONE)
                ctx.drawLocal(ctx.hornMesh, px, bob + 0.22f, pz, playerYaw, 1f, -0.08f, 0f, 0f, 0.045f, 0.15f, 0.045f, rotZ = 14f, r = 0.98f, g = 0.78f, b = 0.22f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.hornMesh, px, bob + 0.22f, pz, playerYaw, 1f, 0.08f, 0f, 0f, 0.045f, 0.15f, 0.045f, rotZ = -14f, r = 0.98f, g = 0.78f, b = 0.22f, mat = MaterialPreset.METAL_GOLD)
            }
        }
    }
}
