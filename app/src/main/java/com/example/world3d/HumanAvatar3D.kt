package com.example.world3d

import com.example.model.MagicSchool
import com.example.model.WizardAppearance
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object HumanAvatar3D {

    private data class RobeVisualStyle(
        val r: Float,
        val g: Float,
        val b: Float,
        val trimR: Float,
        val trimG: Float,
        val trimB: Float,
        val pauldronStyle: Int, // 0=classic orb, 1=spiked war, 2=wing/fin, 3=layered mantle
        val collarGlow: Float
    )

    private fun resolveRobeStyle(robeId: String, school: MagicSchool, trim: com.example.model.AppearanceSwatch): RobeVisualStyle {
        return when (robeId) {
            "robe_sunfire" -> RobeVisualStyle(0.84f, 0.24f, 0.12f, 1.0f, 0.72f, 0.18f, 1, 0.28f)
            "robe_duelist" -> RobeVisualStyle(0.24f, 0.18f, 0.34f, 0.72f, 0.34f, 0.90f, 2, 0.22f)
            "robe_emberforge" -> RobeVisualStyle(0.32f, 0.14f, 0.14f, 1.0f, 0.44f, 0.12f, 3, 0.35f)
            "robe_obsidian_plate" -> RobeVisualStyle(0.16f, 0.14f, 0.18f, 1.0f, 0.48f, 0.14f, 1, 0.42f)
            "robe_glacier" -> RobeVisualStyle(0.34f, 0.64f, 0.88f, 0.84f, 0.96f, 1.0f, 3, 0.35f)
            "robe_celestial" -> RobeVisualStyle(0.26f, 0.22f, 0.54f, 0.98f, 0.82f, 0.26f, 2, 0.45f)
            "robe_eclipse_shroud" -> RobeVisualStyle(0.18f, 0.12f, 0.28f, 0.76f, 0.32f, 0.98f, 2, 0.50f)
            "robe_aether_vestment" -> RobeVisualStyle(0.24f, 0.30f, 0.66f, 1.0f, 0.88f, 0.34f, 2, 0.55f)
            "robe_spec_fire" -> RobeVisualStyle(0.88f, 0.22f, 0.10f, 1.0f, 0.82f, 0.20f, 1, 0.48f)
            "robe_spec_ice" -> RobeVisualStyle(0.22f, 0.52f, 0.86f, 0.68f, 0.96f, 1.0f, 3, 0.48f)
            "robe_spec_storm" -> RobeVisualStyle(0.36f, 0.18f, 0.72f, 0.98f, 0.88f, 0.22f, 2, 0.48f)
            "robe_spec_myth" -> RobeVisualStyle(0.76f, 0.56f, 0.18f, 0.26f, 0.48f, 0.86f, 3, 0.45f)
            "robe_spec_life" -> RobeVisualStyle(0.14f, 0.58f, 0.30f, 0.96f, 0.84f, 0.30f, 2, 0.42f)
            "robe_spec_death" -> RobeVisualStyle(0.16f, 0.15f, 0.24f, 0.68f, 0.28f, 0.96f, 1, 0.48f)
            "robe_bazaar_ember" -> RobeVisualStyle(0.76f, 0.24f, 0.14f, 0.96f, 0.68f, 0.22f, 1, 0.24f)
            "robe_bazaar_verdant" -> RobeVisualStyle(0.18f, 0.52f, 0.28f, 0.92f, 0.80f, 0.34f, 2, 0.24f)
            "robe_relic_glacier" -> RobeVisualStyle(0.24f, 0.60f, 0.94f, 0.86f, 0.98f, 1.0f, 3, 0.56f)
            "robe_relic_lich" -> RobeVisualStyle(0.14f, 0.12f, 0.24f, 0.78f, 0.30f, 1.0f, 1, 0.56f)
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
        equippedWandId: String = "wand_ember"
    ) {
        val skin = appearance.skinTone
        val hairCol = appearance.hairColor
        val trim = appearance.robeTrimColor
        val robeStyle = resolveRobeStyle(equippedRobeId, school, trim)
        val hitGlow = hitRecoil * 0.65f

        val stride = sin(walkPhase) * walkBlend
        val strideCos = cos(walkPhase) * walkBlend
        val stepLift = abs(stride) * 0.055f
        val bodyY = idleBob + stepLift
        val torsoLean = walkBlend * 5.5f - hitRecoil * 14f
        val swayZ = strideCos * 2.2f
        val backShift = -hitRecoil * 0.14f

        ctx.drawGroundShadow(x, z, radius = 0.44f * scale, alpha = 0.36f)

        // 1. Articulated Two-Segment Legs (Hip -> Thigh -> Knee -> Shin -> Cuffed Boot)
        for (side in listOf(-1f, 1f)) {
            val hipAngle = (if (side < 0f) 1f else -1f) * stride * 34f
            val kneeBend = ((-stride * side).coerceAtLeast(0f) * 34f + walkBlend * 10f).coerceIn(0f, 48f)
            val hipX = side * 0.125f
            val hipY = 0.74f + bodyY
            val hipZ = backShift

            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = hipX, pivotY = hipY, pivotZ = hipZ,
                jointRotX = hipAngle,
                offsetY = -0.17f,
                sx = 0.090f, sy = 0.34f, sz = 0.095f,
                r = 0.18f, g = 0.17f, b = 0.24f
            )

            val hipRad = Math.toRadians(hipAngle.toDouble())
            val kneeX = hipX
            val kneeY = hipY - cos(hipRad).toFloat() * 0.33f
            val kneeZ = hipZ - sin(hipRad).toFloat() * 0.33f

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                kneeX, kneeY, kneeZ,
                sx = 0.092f, sy = 0.092f, sz = 0.092f,
                r = robeStyle.trimR * 0.65f, g = robeStyle.trimG * 0.65f, b = robeStyle.trimB * 0.65f
            )

            val shinAngle = hipAngle - kneeBend
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle,
                offsetY = -0.16f,
                sx = 0.080f, sy = 0.32f, sz = 0.084f,
                r = 0.20f, g = 0.15f, b = 0.13f
            )
            // Boot cuff + boot foot
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle,
                offsetY = -0.22f,
                sx = 0.095f, sy = 0.07f, sz = 0.095f,
                r = robeStyle.trimR * 0.8f, g = robeStyle.trimG * 0.8f, b = robeStyle.trimB * 0.8f
            )
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle * 0.35f,
                offsetY = -0.33f, offsetZ = 0.055f,
                sx = 0.145f, sy = 0.12f, sz = 0.25f,
                r = 0.22f, g = 0.13f, b = 0.10f
            )
        }

        // 2. Flowing Lower Robe Coat & Trim Hem
        ctx.drawLocalPivoted(
            ctx.skirtMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.84f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.4f, jointRotZ = swayZ,
            offsetY = -0.26f,
            sx = 0.32f, sy = 0.54f, sz = 0.28f,
            r = robeStyle.r * 0.86f, g = robeStyle.g * 0.86f, b = robeStyle.b * 0.86f, emissive = hitGlow
        )
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.84f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.4f, jointRotZ = swayZ,
            offsetY = -0.52f,
            sx = 0.335f, sy = 0.06f, sz = 0.295f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = robeStyle.collarGlow * 0.35f
        )

        // 3. Belt, Brass Buckle & Hip Spell Pouch
        ctx.drawLocal(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            0f, 0.86f + bodyY, backShift,
            sx = 0.235f, sy = 0.088f, sz = 0.195f,
            r = 0.22f, g = 0.14f, b = 0.09f
        )
        ctx.drawLocal(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            0f, 0.86f + bodyY, backShift + 0.195f,
            sx = 0.105f, sy = 0.084f, sz = 0.048f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = 0.25f
        )
        ctx.drawLocal(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            -0.23f, 0.80f + bodyY, backShift + 0.05f,
            sx = 0.09f, sy = 0.13f, sz = 0.11f,
            r = 0.36f, g = 0.22f, b = 0.12f
        )

        // 4. Sculpted Torso Tunic, Tabard, Collar & Shoulder-Hinged Cloak
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            offsetY = 0.26f,
            sx = 0.225f, sy = 0.52f, sz = 0.175f,
            r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = hitGlow
        )
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            offsetY = 0.26f, offsetZ = 0.16f,
            sx = 0.14f, sy = 0.44f, sz = 0.046f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = robeStyle.collarGlow * 0.25f
        )
        if (robeStyle.pauldronStyle >= 2) {
            ctx.drawLocalPivoted(
                ctx.diamondMesh, x, 0f, z, yaw, scale,
                pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
                jointRotX = torsoLean, jointRotZ = swayZ,
                offsetY = 0.30f, offsetZ = 0.185f,
                sx = 0.075f, sy = 0.11f, sz = 0.035f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                emissive = 0.72f
            )
        }
        // Shoulder Mantle Collar
        ctx.drawLocal(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            0f, 1.35f + bodyY, backShift,
            sx = 0.30f, sy = 0.095f, sz = 0.225f,
            r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = robeStyle.collarGlow * 0.35f
        )
        // Cape hinged directly at collar/shoulder line (pivotY = 1.35f)
        val capeFlutter = 10f + walkBlend * (14f + sin(walkPhase * 2f) * 5f) + abs(sin(timeSec * 2.2f)) * 4f
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 1.35f + bodyY, pivotZ = backShift - 0.14f,
            jointRotX = -capeFlutter,
            offsetY = -0.40f, offsetZ = -0.02f,
            sx = if (robeStyle.pauldronStyle >= 2) 0.52f else 0.44f, sy = 0.82f, sz = 0.055f,
            r = robeStyle.trimR * 0.82f, g = robeStyle.trimG * 0.82f, b = robeStyle.trimB * 0.82f
        )

        // 5. Articulated Shoulders -> Upper Arms -> Elbows -> Forearms & Hands -> Equipped Wand/Staff
        for (side in listOf(-1f, 1f)) {
            val armSwing = (if (side < 0f) -1f else 1f) * stride * 28f
            val shoulderAngleX = armSwing - castPose * (if (side > 0f) 84f else 36f) + hitRecoil * 38f
            val elbowBendX = (-14f - walkBlend * 14f - castPose * 22f).coerceIn(-68f, 0f)
            val shoulderX = side * 0.28f
            val shoulderY = 1.31f + bodyY
            val shoulderZ = backShift

            // Style-specific Shoulder Pauldron
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                shoulderX, shoulderY, shoulderZ,
                sx = if (robeStyle.pauldronStyle == 3) 0.145f else 0.120f,
                sy = 0.120f, sz = 0.120f,
                r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = hitGlow + robeStyle.collarGlow * 0.25f
            )
            when (robeStyle.pauldronStyle) {
                1 -> {
                    ctx.drawLocal(
                        ctx.coneMesh, x, 0f, z, yaw, scale,
                        shoulderX + side * 0.05f, shoulderY + 0.14f, shoulderZ,
                        sx = 0.075f, sy = 0.20f, sz = 0.075f, rotZ = -side * 24f,
                        r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB, emissive = 0.35f
                    )
                }
                2 -> {
                    ctx.drawLocal(
                        ctx.boxMesh, x, 0f, z, yaw, scale,
                        shoulderX + side * 0.10f, shoulderY + 0.07f, shoulderZ - 0.03f,
                        sx = 0.18f, sy = 0.09f, sz = 0.16f, rotZ = side * 20f,
                        r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = 0.35f
                    )
                }
                3 -> {
                    ctx.drawLocal(
                        ctx.cylinderMesh, x, 0f, z, yaw, scale,
                        shoulderX + side * 0.04f, shoulderY + 0.04f, shoulderZ,
                        sx = 0.155f, sy = 0.09f, sz = 0.155f, rotZ = -side * 16f,
                        r = robeStyle.r * 0.9f, g = robeStyle.g * 0.9f, b = robeStyle.b * 0.9f
                    )
                }
                else -> Unit
            }

            // Upper Arm hanging from Shoulder Pivot
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = shoulderX, pivotY = shoulderY, pivotZ = shoulderZ,
                jointRotX = shoulderAngleX, jointRotZ = side * 6f,
                offsetY = -0.12f,
                sx = 0.078f, sy = 0.25f, sz = 0.078f,
                r = robeStyle.r, g = robeStyle.g, b = robeStyle.b, emissive = hitGlow
            )

            val shRad = Math.toRadians(shoulderAngleX.toDouble())
            val elbowX = shoulderX + side * 0.025f
            val elbowY = shoulderY - cos(shRad).toFloat() * 0.23f
            val elbowZ = shoulderZ - sin(shRad).toFloat() * 0.23f

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                elbowX, elbowY, elbowZ,
                sx = 0.076f, sy = 0.076f, sz = 0.076f,
                r = robeStyle.r * 0.9f, g = robeStyle.g * 0.9f, b = robeStyle.b * 0.9f
            )

            val foreAngleX = shoulderAngleX + elbowBendX
            val fRad = Math.toRadians(foreAngleX.toDouble())
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = elbowX, pivotY = elbowY, pivotZ = elbowZ,
                jointRotX = foreAngleX,
                offsetY = -0.12f,
                sx = 0.070f, sy = 0.24f, sz = 0.070f,
                r = robeStyle.r * 0.92f, g = robeStyle.g * 0.92f, b = robeStyle.b * 0.92f, emissive = hitGlow
            )
            // Bracer cuff near wrist
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = elbowX, pivotY = elbowY, pivotZ = elbowZ,
                jointRotX = foreAngleX,
                offsetY = -0.19f,
                sx = 0.080f, sy = 0.06f, sz = 0.080f,
                r = robeStyle.trimR, g = robeStyle.trimG, b = robeStyle.trimB
            )

            val handX = elbowX
            val handY = elbowY - cos(fRad).toFloat() * 0.24f
            val handZ = elbowZ - sin(fRad).toFloat() * 0.24f
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                handX, handY, handZ,
                sx = 0.072f, sy = 0.072f, sz = 0.072f,
                r = skin.r, g = skin.g, b = skin.b, emissive = hitGlow
            )

            // Distinct 3D Wand / Staff / Trident / Hammer / Scythe gripped directly in Right Hand (side > 0)
            if (side > 0f) {
                drawEquippedWand(
                    ctx = ctx,
                    x = x, z = z, yaw = yaw, scale = scale,
                    handX = handX, handY = handY, handZ = handZ,
                    foreAngleX = foreAngleX,
                    castPose = castPose,
                    school = school,
                    wandId = equippedWandId,
                    timeSec = timeSec
                )
            }
        }

        // 6. Neck, Expressive Human Head, Ears & Facial Features
        val headY = 1.59f + bodyY
        val headZ = backShift + walkBlend * 0.03f
        ctx.drawLocal(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            0f, 1.42f + bodyY, headZ,
            sx = 0.090f, sy = 0.16f, sz = 0.090f,
            r = skin.r * 0.94f, g = skin.g * 0.94f, b = skin.b * 0.94f
        )
        ctx.drawLocal(
            ctx.sphereMesh, x, 0f, z, yaw, scale,
            0f, headY, headZ,
            sx = 0.222f, sy = 0.248f, sz = 0.222f,
            r = skin.r, g = skin.g, b = skin.b
        )
        for (earSide in listOf(-1f, 1f)) {
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                earSide * 0.215f, headY - 0.01f, headZ - 0.01f,
                sx = 0.038f, sy = 0.056f, sz = 0.034f,
                r = skin.r * 0.92f, g = skin.g * 0.88f, b = skin.b * 0.86f
            )
        }
        ctx.drawLocal(
            ctx.sphereMesh, x, 0f, z, yaw, scale,
            0f, headY - 0.02f, headZ + 0.222f,
            sx = 0.034f, sy = 0.040f, sz = 0.042f,
            r = skin.r * 0.92f, g = skin.g * 0.86f, b = skin.b * 0.82f
        )
        ctx.drawLocal(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            0f, headY - 0.095f, headZ + 0.195f,
            sx = 0.085f, sy = 0.016f, sz = 0.025f,
            r = skin.r * 0.65f, g = skin.g * 0.42f, b = skin.b * 0.42f
        )
        for (eyeSide in listOf(-1f, 1f)) {
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                eyeSide * 0.08f, headY + 0.03f, headZ + 0.19f,
                sx = 0.042f, sy = 0.046f, sz = 0.026f,
                r = 0.99f, g = 0.99f, b = 1.0f, emissive = 0.14f
            )
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                eyeSide * 0.08f, headY + 0.03f, headZ + 0.212f,
                sx = 0.024f, sy = 0.028f, sz = 0.018f,
                r = 0.14f, g = 0.18f, b = 0.28f
            )
            ctx.drawLocal(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                eyeSide * 0.08f, headY + 0.086f, headZ + 0.196f,
                sx = 0.070f, sy = 0.018f, sz = 0.022f,
                r = hairCol.r, g = hairCol.g, b = hairCol.b
            )
        }

        // 7. 3D Sculpted Hairstyles (0..4)
        ctx.drawLocal(
            ctx.sphereMesh, x, 0f, z, yaw, scale,
            0f, headY + 0.06f, headZ - 0.02f,
            sx = 0.236f, sy = 0.215f, sz = 0.236f,
            r = hairCol.r, g = hairCol.g, b = hairCol.b
        )
        when (appearance.hairStyleIndex) {
            0 -> {
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    0f, headY - 0.02f, headZ - 0.15f,
                    sx = 0.30f, sy = 0.18f, sz = 0.16f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
            }
            1 -> {
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    0f, headY - 0.20f, headZ - 0.16f,
                    sx = 0.36f, sy = 0.54f, sz = 0.14f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(
                        ctx.cylinderMesh, x, 0f, z, yaw, scale,
                        s * 0.19f, headY - 0.16f, headZ + 0.02f,
                        sx = 0.072f, sy = 0.42f, sz = 0.072f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b
                    )
                }
            }
            2 -> {
                for (i in -2..2) {
                    ctx.drawLocal(
                        ctx.coneMesh, x, 0f, z, yaw, scale,
                        i * 0.07f, headY + 0.27f - abs(i) * 0.03f, headZ + 0.04f - abs(i) * 0.03f,
                        sx = 0.072f, sy = 0.22f, sz = 0.072f, rotX = -15f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b
                    )
                }
            }
            3 -> {
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(
                        ctx.cylinderMesh, x, 0f, z, yaw, scale,
                        s * 0.21f, headY - 0.22f, headZ - 0.03f,
                        sx = 0.062f, sy = 0.48f, sz = 0.062f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b
                    )
                    ctx.drawLocal(
                        ctx.sphereMesh, x, 0f, z, yaw, scale,
                        s * 0.21f, headY - 0.45f, headZ - 0.03f,
                        sx = 0.062f, sy = 0.062f, sz = 0.062f,
                        r = trim.r, g = trim.g, b = trim.b
                    )
                }
            }
            else -> {
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    0.06f, headY + 0.12f, headZ + 0.14f,
                    sx = 0.24f, sy = 0.10f, sz = 0.14f, rotY = 18f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    0f, headY - 0.08f, headZ - 0.15f,
                    sx = 0.32f, sy = 0.28f, sz = 0.15f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
            }
        }

        // 8. Equipped Hat Style (per-gear custom headgear, or customizer hatStyleIndex when apprentice cowl is worn)
        drawEquippedHeadgear(
            ctx = ctx,
            x = x, z = z, yaw = yaw, scale = scale,
            headY = headY, headZ = headZ,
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
        castPose: Float,
        school: MagicSchool,
        wandId: String,
        timeSec: Float
    ) {
        val staffTilt = foreAngleX + 68f
        val stRad = Math.toRadians(staffTilt.toDouble())
        val tipX = handX
        val tipY = handY + cos(stRad).toFloat() * 1.10f
        val tipZ = handZ - sin(stRad).toFloat() * 1.10f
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

        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = handX, pivotY = handY, pivotZ = handZ,
            jointRotX = staffTilt,
            offsetY = 0.30f,
            sx = 0.034f, sy = 1.54f, sz = 0.034f,
            r = shaftColor.first, g = shaftColor.second, b = shaftColor.third
        )

        when (wandId) {
            "wand_tidecaller", "wand_spec_storm", "wand_skyiron", "wand_bazaar_storm", "wand_relic_tempest" -> {
                // Winged Trident / Sky-Lance Spearhead
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    tipX, tipY - 0.04f, tipZ,
                    sx = 0.32f, sy = 0.04f, sz = 0.06f,
                    r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.75f
                )
                ctx.drawLocal(
                    ctx.coneMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.14f, tipZ,
                    sx = 0.07f * gemScale, sy = 0.34f * gemScale, sz = 0.07f * gemScale,
                    r = 0.98f, g = 0.88f, b = 0.28f, emissive = 0.90f
                )
                if (wandId == "wand_tidecaller" || wandId == "wand_spec_storm" || wandId == "wand_relic_tempest") {
                    for (s in listOf(-1f, 1f)) {
                        ctx.drawLocal(
                            ctx.coneMesh, x, 0f, z, yaw, scale,
                            tipX + s * 0.14f, tipY + 0.08f, tipZ,
                            sx = 0.045f, sy = 0.22f, sz = 0.045f, rotZ = -s * 12f,
                            r = 0.35f, g = 0.88f, b = 1.0f, emissive = 0.85f
                        )
                    }
                }
            }
            "wand_obsidian", "wand_spec_fire" -> {
                // Forged Flame-Blade & Ember Core
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.10f, tipZ,
                    sx = 0.14f * gemScale, sy = 0.34f * gemScale, sz = 0.04f, rotY = 45f,
                    r = 1.0f, g = 0.44f, b = 0.10f, emissive = 0.88f + castPose * 0.12f
                )
                ctx.drawLocal(
                    ctx.diamondMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.24f, tipZ,
                    sx = 0.09f * gemScale, sy = 0.16f * gemScale, sz = 0.09f * gemScale, rotY = timeSec * 140f,
                    r = 1.0f, g = 0.84f, b = 0.26f, emissive = 0.95f
                )
            }
            "wand_frost", "wand_spec_ice" -> {
                // Spiked Permafrost Crystal Mace
                ctx.drawLocal(
                    ctx.diamondMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.05f, tipZ,
                    sx = 0.16f * gemScale, sy = 0.24f * gemScale, sz = 0.16f * gemScale, rotY = timeSec * 90f,
                    r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.88f
                )
                ctx.drawLocal(
                    ctx.ringMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.05f, tipZ,
                    sx = 0.24f, sy = 1f, sz = 0.24f, rotX = 90f, rotY = timeSec * 120f,
                    r = 0.84f, g = 0.98f, b = 1.0f, emissive = 0.72f
                )
            }
            "wand_spec_myth" -> {
                // Heavy Gearwork Chronos Hammer
                ctx.drawLocal(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.04f, tipZ,
                    sx = 0.15f * gemScale, sy = 0.34f * gemScale, sz = 0.15f * gemScale, rotZ = 90f,
                    r = 0.90f, g = 0.70f, b = 0.22f, emissive = 0.45f
                )
                ctx.drawLocal(
                    ctx.ringMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.04f, tipZ,
                    sx = 0.28f, sy = 1f, sz = 0.28f, rotY = timeSec * 150f, rotX = 90f,
                    r = 0.38f, g = 0.86f, b = 1.0f, emissive = 0.82f
                )
            }
            "wand_eclipse", "wand_spec_death", "wand_astral_eclipse" -> {
                // Crescent Scythe / Void Eclipse Head
                ctx.drawLocal(
                    ctx.boxMesh, x, 0f, z, yaw, scale,
                    tipX + 0.12f, tipY + 0.06f, tipZ,
                    sx = 0.32f * gemScale, sy = 0.07f, sz = 0.04f, rotZ = -22f,
                    r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.84f
                )
                ctx.drawLocal(
                    ctx.sphereMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.05f, tipZ,
                    sx = 0.09f * gemScale, sy = 0.09f * gemScale, sz = 0.09f * gemScale,
                    r = 0.96f, g = 0.45f, b = 1.0f, emissive = 0.94f
                )
            }
            "wand_starforged", "wand_aether_scepter", "wand_spec_balance", "wand_relic_zenith" -> {
                // Spinning Astrolabe / Sun Khopesh Scepter
                ctx.drawLocal(
                    ctx.ringMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.06f, tipZ,
                    sx = 0.24f * gemScale, sy = 1f, sz = 0.24f * gemScale, rotY = timeSec * 160f, rotX = 65f,
                    r = 1.0f, g = 0.84f, b = 0.26f, emissive = 0.88f
                )
                ctx.drawLocal(
                    ctx.diamondMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.06f, tipZ,
                    sx = 0.10f * gemScale, sy = 0.16f * gemScale, sz = 0.10f * gemScale, rotY = -timeSec * 200f,
                    r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.95f
                )
            }
            "wand_jade", "wand_spec_life" -> {
                // Blooming Sylvan Emerald Blossom Staff
                ctx.drawLocal(
                    ctx.sphereMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.06f, tipZ,
                    sx = 0.12f * gemScale, sy = 0.14f * gemScale, sz = 0.12f * gemScale,
                    r = 0.24f, g = 0.95f, b = 0.52f, emissive = 0.85f
                )
                ctx.drawLocal(
                    ctx.ringMesh, x, 0f, z, yaw, scale,
                    tipX, tipY + 0.06f, tipZ,
                    sx = 0.22f, sy = 1f, sz = 0.22f, rotY = timeSec * 110f,
                    r = 0.98f, g = 0.84f, b = 0.34f, emissive = 0.72f
                )
            }
            else -> {
                ctx.drawLocal(
                    ctx.diamondMesh, x, 0f, z, yaw, scale,
                    tipX, tipY, tipZ,
                    sx = 0.105f * gemScale, sy = 0.18f * gemScale, sz = 0.105f * gemScale,
                    rotY = timeSec * (110f + castPose * 220f),
                    r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                    emissive = 0.78f + castPose * 0.22f
                )
            }
        }
    }

    private fun drawEquippedHeadgear(
        ctx: WorldRenderContext,
        x: Float,
        z: Float,
        yaw: Float,
        scale: Float,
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
                // Spellweave Brim Hat with glowing astral ribbon
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.20f, headZ, 0.50f, 0.055f, 0.50f, r = 0.22f, g = 0.26f, b = 0.48f)
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.26f, headZ, 0.26f, 0.07f, 0.26f, r = 0.36f, g = 0.86f, b = 1.0f, emissive = 0.65f)
                ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, headY + 0.55f, headZ - 0.03f, 0.27f, 0.60f, 0.27f, rotX = -10f, r = 0.28f, g = 0.34f, b = 0.62f)
            }
            "hat_frostguard", "hat_bazaar_frost", "hat_spec_ice" -> {
                // Nordic Horned Permafrost Battlehelm
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.14f, headZ, 0.28f, 0.18f, 0.28f, r = 0.36f, g = 0.66f, b = 0.92f)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, headY + 0.26f, headZ + 0.18f, 0.08f, 0.14f, 0.06f, r = 0.45f, g = 0.95f, b = 1.0f, emissive = 0.9f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.24f, headY + 0.26f, headZ, 0.06f, 0.24f, 0.06f, rotZ = -s * 28f, r = 0.84f, g = 0.96f, b = 1.0f, emissive = 0.45f)
                }
            }
            "hat_gloom_hood", "hat_spec_death" -> {
                // Dread Lich Horned Crown / Shadow Hood
                ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, headY + 0.30f, headZ - 0.04f, 0.30f, 0.42f, 0.32f, rotX = -18f, r = 0.18f, g = 0.14f, b = 0.28f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.20f, headY + 0.26f, headZ + 0.06f, 0.055f, 0.28f, 0.055f, rotZ = -s * 22f, r = 0.88f, g = 0.84f, b = 0.72f, emissive = 0.3f)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, headY + 0.22f, headZ + 0.22f, 0.06f, 0.10f, 0.05f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.92f)
            }
            "hat_emberforge", "hat_spec_fire", "hat_relic_helios" -> {
                // Pyresteel / Helios Sun-Plume Warhelm
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.16f, headZ, 0.28f, 0.18f, 0.28f, r = 0.28f, g = 0.14f, b = 0.14f)
                ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, headY + 0.30f, headZ - 0.02f, 0.08f, 0.26f, 0.38f, r = 1.0f, g = 0.48f, b = 0.12f, emissive = 0.85f)
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, headY + 0.22f, headZ + 0.22f, 0.07f, 0.11f, 0.05f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.9f)
            }
            "hat_archmage", "hat_spec_storm" -> {
                // Tempest Finned Crown
                ctx.drawLocal(ctx.ringMesh, x, 0f, z, yaw, scale, 0f, headY + 0.18f, headZ, 0.27f, 1f, 0.27f, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.55f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, s * 0.24f, headY + 0.22f, headZ - 0.02f, 0.16f, 0.18f, 0.05f, rotZ = -s * 24f, r = 0.42f, g = 0.88f, b = 1.0f, emissive = 0.78f)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, headY + 0.28f, headZ + 0.18f, 0.07f, 0.14f, 0.05f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.92f)
            }
            "hat_boreal", "hat_boreal_crown", "hat_celestial", "hat_wyrmcrest", "hat_spec_myth", "hat_relic_chronos" -> {
                // Floating Spire Crown & Crystal Diadem
                ctx.drawLocal(ctx.ringMesh, x, 0f, z, yaw, scale, 0f, headY + 0.18f, headZ, 0.28f, 1f, 0.28f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.65f)
                for (i in 0..3) {
                    val ang = i * 90f + timeSec * 45f
                    val ox = cos(Math.toRadians(ang.toDouble())).toFloat() * 0.22f
                    val oz = sin(Math.toRadians(ang.toDouble())).toFloat() * 0.22f
                    ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, ox, headY + 0.30f, headZ + oz, 0.055f, 0.12f, 0.055f, r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.88f)
                }
            }
            "hat_spec_life" -> {
                // Emerald Canopy Antlered Leaf Crown
                ctx.drawLocal(ctx.ringMesh, x, 0f, z, yaw, scale, 0f, headY + 0.16f, headZ, 0.26f, 1f, 0.26f, r = 0.22f, g = 0.84f, b = 0.42f, emissive = 0.55f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, s * 0.18f, headY + 0.30f, headZ, 0.045f, 0.28f, 0.045f, rotZ = -s * 24f, r = 0.48f, g = 0.32f, b = 0.16f)
                    ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.26f, headY + 0.42f, headZ, 0.07f, 0.07f, 0.07f, r = 0.28f, g = 0.94f, b = 0.50f, emissive = 0.72f)
                }
            }
            "hat_spec_balance" -> {
                // Royal Sunswept Pharaoh Nemes Headdress
                ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.16f, headZ, 0.30f, 0.14f, 0.30f, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.4f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, s * 0.23f, headY - 0.02f, headZ - 0.02f, 0.12f, 0.36f, 0.20f, rotZ = s * 12f, r = 0.18f, g = 0.40f, b = 0.78f)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, headY + 0.26f, headZ + 0.22f, 0.07f, 0.13f, 0.06f, r = 1.0f, g = 0.88f, b = 0.26f, emissive = 0.92f)
            }
            else -> {
                // Apprentice Cowl falls back cleanly to Customizer Hat Style (0..3)
                when (hatStyleIndex) {
                    0 -> {
                        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.20f, headZ, 0.48f, 0.055f, 0.48f, r = school.r * 0.72f, g = school.g * 0.72f, b = school.b * 0.72f)
                        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, headY + 0.25f, headZ, 0.25f, 0.06f, 0.25f, r = trim.r, g = trim.g, b = trim.b)
                        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, headY + 0.54f, headZ - 0.03f, 0.27f, 0.58f, 0.27f, rotX = -8f, r = school.r, g = school.g, b = school.b)
                    }
                    1 -> {
                        ctx.drawLocal(ctx.ringMesh, x, 0f, z, yaw, scale, 0f, headY + 0.16f, headZ, 0.25f, 1f, 0.25f, r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f)
                        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, headY + 0.20f, headZ + 0.23f, 0.06f, 0.09f, 0.05f, r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f)
                    }
                    2 -> {
                        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0.04f, headY + 0.23f, headZ - 0.02f, 0.30f, 0.12f, 0.30f, rotX = -10f, r = school.r, g = school.g, b = school.b)
                        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0.04f, headY + 0.26f, headZ + 0.18f, 0.05f, 0.05f, 0.05f, r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f)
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
        t: Float
    ) {
        val rad = Math.toRadians(playerYaw.toDouble())
        val rightX = cos(rad).toFloat()
        val rightZ = -sin(rad).toFloat()
        val fwdX = sin(rad).toFloat()
        val fwdZ = cos(rad).toFloat()
        val px = playerX - rightX * 0.95f - fwdX * 0.45f
        val pz = playerZ - rightZ * 0.95f - fwdZ * 0.45f
        val bob = sin(t * 4.2f) * 0.10f + 0.56f

        ctx.drawGroundShadow(px, pz, radius = 0.22f, alpha = 0.24f)

        when (petId) {
            "pet_enchanted" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob, pz, playerYaw, 1f, 0f, 0f, 0f, 0.22f, 0.22f, 0.22f, r = 0.92f, g = 0.74f, b = 0.24f, emissive = 0.25f)
                ctx.drawLocal(ctx.ringMesh, px, bob, pz, t * 110f, 1f, 0f, 0f, 0f, 0.36f, 1f, 0.36f, r = 0.45f, g = 0.85f, b = 1f, emissive = 0.6f)
            }
            "pet_fennec" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob - 0.12f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.22f, 0.18f, 0.28f, r = 0.45f, g = 0.30f, b = 0.86f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.coneMesh, px, bob + 0.12f, pz, playerYaw, 1f, s * 0.09f, 0f, 0.05f, 0.06f, 0.18f, 0.06f, r = 0.95f, g = 0.82f, b = 0.32f)
                }
            }
            "pet_phoenix" -> {
                val flap = sin(t * 10f) * 32f
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.12f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.20f, 0.24f, r = 0.98f, g = 0.46f, b = 0.12f, emissive = 0.55f)
                for (s in listOf(-1f, 1f)) {
                    // Wing pivoted right at bird torso side
                    ctx.drawLocalPivoted(
                        ctx.boxMesh, px, bob + 0.14f, pz, playerYaw, 1f,
                        pivotX = s * 0.14f, pivotY = 0.02f, pivotZ = 0f,
                        jointRotZ = s * flap,
                        offsetX = s * 0.16f,
                        sx = 0.30f, sy = 0.04f, sz = 0.14f,
                        r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.55f
                    )
                }
            }
            "pet_yeti" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob - 0.10f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.26f, 0.24f, 0.26f, r = 0.82f, g = 0.92f, b = 1.0f)
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.14f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.16f, 0.18f, r = 0.92f, g = 0.97f, b = 1.0f)
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.34f, pz, t * 90f, 1f, 0f, 0f, 0f, 0.10f, 0.14f, 0.10f, r = 0.28f, g = 0.84f, b = 1.0f, emissive = 0.65f)
            }
            "pet_wyrm" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.10f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.18f, 0.34f, r = 0.28f, g = 0.20f, b = 0.58f, emissive = 0.35f)
                ctx.drawLocal(ctx.ringMesh, px, bob + 0.10f, pz, -t * 120f, 1f, 0f, 0f, 0f, 0.42f, 1f, 0.42f, r = 0.98f, g = 0.80f, b = 0.25f, emissive = 0.75f)
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.34f, pz, t * 140f, 1f, 0f, 0f, 0f, 0.10f, 0.18f, 0.10f, r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.85f)
            }
            "pet_frost_spirit" -> {
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.14f, pz, t * 90f, 1f, 0f, 0f, 0f, 0.18f, 0.30f, 0.18f, r = 0.48f, g = 0.92f, b = 1.0f, emissive = 0.75f)
                ctx.drawLocal(ctx.ringMesh, px, bob + 0.14f, pz, -t * 140f, 1f, 0f, 0f, 0f, 0.40f, 1f, 0.40f, r = 0.85f, g = 0.98f, b = 1.0f, emissive = 0.65f)
            }
            "pet_star_dragon" -> {
                val wingFlap = sin(t * 9f) * 32f
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.16f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.18f, 0.16f, 0.32f, r = 0.95f, g = 0.78f, b = 0.22f, emissive = 0.45f)
                for (s in listOf(-1f, 1f)) {
                    // Shoulder-pivoted flapping wings so roots never detach
                    ctx.drawLocalPivoted(
                        ctx.boxMesh, px, bob + 0.18f, pz, playerYaw, 1f,
                        pivotX = s * 0.14f, pivotY = 0.02f, pivotZ = 0f,
                        jointRotZ = s * wingFlap,
                        offsetX = s * 0.18f,
                        sx = 0.34f, sy = 0.04f, sz = 0.16f,
                        r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.55f
                    )
                }
                ctx.drawLocal(ctx.diamondMesh, px, bob + 0.26f, pz, playerYaw, 1f, 0f, 0f, 0.24f, 0.08f, 0.12f, 0.12f, r = 1.0f, g = 0.90f, b = 0.40f, emissive = 0.85f)
            }
            "pet_brass_owl" -> {
                val wingFlap = sin(t * 8f) * 26f
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.16f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.24f, 0.18f, r = 0.86f, g = 0.66f, b = 0.24f, emissive = 0.35f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(
                        ctx.boxMesh, px, bob + 0.18f, pz, playerYaw, 1f,
                        pivotX = s * 0.15f, pivotY = 0.04f, pivotZ = 0f,
                        jointRotZ = s * wingFlap,
                        offsetX = s * 0.14f,
                        sx = 0.28f, sy = 0.04f, sz = 0.14f,
                        r = 0.45f, g = 0.78f, b = 1.0f, emissive = 0.55f
                    )
                    ctx.drawLocal(ctx.sphereMesh, px, bob + 0.26f, pz, playerYaw, 1f, s * 0.07f, 0f, 0.16f, 0.045f, 0.045f, 0.03f, r = 0.45f, g = 0.95f, b = 1.0f, emissive = 0.95f)
                }
            }
            "pet_bazaar_shade" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.08f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.24f, 0.20f, r = 0.24f, g = 0.16f, b = 0.40f, emissive = 0.45f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.coneMesh, px, bob + 0.30f, pz, playerYaw, 1f, s * 0.08f, 0f, 0f, 0.05f, 0.14f, 0.05f, rotZ = -s * 16f, r = 0.76f, g = 0.34f, b = 1.0f, emissive = 0.85f)
                }
                ctx.drawLocal(ctx.ringMesh, px, bob + 0.08f, pz, -t * 110f, 1f, 0f, 0f, 0f, 0.34f, 1f, 0.34f, r = 0.72f, g = 0.30f, b = 0.98f, emissive = 0.65f)
            }
            "pet_relic_sylvan" -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob + 0.08f, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.22f, 0.20f, r = 0.18f, g = 0.78f, b = 0.38f, emissive = 0.45f)
                ctx.drawLocal(ctx.coneMesh, px, bob + 0.28f, pz, t * 70f, 1f, 0f, 0f, 0f, 0.14f, 0.18f, 0.14f, r = 0.34f, g = 0.96f, b = 0.52f, emissive = 0.65f)
                ctx.drawLocal(ctx.ringMesh, px, bob + 0.08f, pz, t * 130f, 1f, 0f, 0f, 0f, 0.36f, 1f, 0.36f, r = 0.98f, g = 0.84f, b = 0.30f, emissive = 0.75f)
            }
            else -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.24f, 0.20f, r = 0.95f, g = 0.36f, b = 0.18f, emissive = 0.35f)
                ctx.drawLocal(ctx.coneMesh, px, bob + 0.22f, pz, playerYaw, 1f, -0.08f, 0f, 0f, 0.05f, 0.14f, 0.05f, r = 0.98f, g = 0.78f, b = 0.22f)
                ctx.drawLocal(ctx.coneMesh, px, bob + 0.22f, pz, playerYaw, 1f, 0.08f, 0f, 0f, 0.05f, 0.14f, 0.05f, r = 0.98f, g = 0.78f, b = 0.22f)
            }
        }
    }
}
