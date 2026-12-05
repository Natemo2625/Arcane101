package com.example.world3d

import com.example.model.MagicSchool
import com.example.model.WizardAppearance
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object HumanAvatar3D {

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
        hitRecoil: Float = 0f
    ) {
        val skin = appearance.skinTone
        val hairCol = appearance.hairColor
        val trim = appearance.robeTrimColor
        val hitGlow = hitRecoil * 0.65f

        val stride = sin(walkPhase) * walkBlend
        val strideCos = cos(walkPhase) * walkBlend
        val stepLift = abs(stride) * 0.055f
        val bodyY = idleBob + stepLift
        val torsoLean = walkBlend * 5.5f - hitRecoil * 14f
        val swayZ = strideCos * 2.2f
        val backShift = -hitRecoil * 0.14f

        ctx.drawGroundShadow(x, z, radius = 0.44f * scale, alpha = 0.36f)

        // 1. Articulated Two-Segment Legs (Hip -> Thigh -> Knee -> Shin -> Boot)
        for (side in listOf(-1f, 1f)) {
            val hipAngle = (if (side < 0f) 1f else -1f) * stride * 34f
            // Knee flexes backward when swinging forward / pushing off
            val kneeBend = ((-stride * side).coerceAtLeast(0f) * 34f + walkBlend * 10f).coerceIn(0f, 48f)
            val hipX = side * 0.125f
            val hipY = 0.74f + bodyY
            val hipZ = backShift

            // Thigh
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = hipX, pivotY = hipY, pivotZ = hipZ,
                jointRotX = hipAngle,
                offsetY = -0.17f,
                sx = 0.088f, sy = 0.34f, sz = 0.092f,
                r = 0.18f, g = 0.17f, b = 0.24f
            )

            // Exact anatomical knee joint position
            val hipRad = Math.toRadians(hipAngle.toDouble())
            val kneeX = hipX
            val kneeY = hipY - cos(hipRad).toFloat() * 0.33f
            val kneeZ = hipZ - sin(hipRad).toFloat() * 0.33f

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                kneeX, kneeY, kneeZ,
                sx = 0.088f, sy = 0.088f, sz = 0.088f,
                r = 0.20f, g = 0.18f, b = 0.26f
            )

            val shinAngle = hipAngle - kneeBend
            // Lower shin + cuff
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle,
                offsetY = -0.16f,
                sx = 0.078f, sy = 0.32f, sz = 0.082f,
                r = 0.22f, g = 0.16f, b = 0.14f
            )
            // Boot planted at end of shin
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = kneeX, pivotY = kneeY, pivotZ = kneeZ,
                jointRotX = shinAngle * 0.35f,
                offsetY = -0.33f, offsetZ = 0.055f,
                sx = 0.145f, sy = 0.12f, sz = 0.24f,
                r = 0.24f, g = 0.14f, b = 0.10f
            )
        }

        // 2. Flowing Lower Robe Coat & Gold-Trimmed Hem
        ctx.drawLocalPivoted(
            ctx.skirtMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.84f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.4f, jointRotZ = swayZ,
            offsetY = -0.26f,
            sx = 0.31f, sy = 0.54f, sz = 0.27f,
            r = school.r * 0.84f, g = school.g * 0.84f, b = school.b * 0.84f, emissive = hitGlow
        )
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.84f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean * 0.4f, jointRotZ = swayZ,
            offsetY = -0.52f,
            sx = 0.325f, sy = 0.055f, sz = 0.285f,
            r = trim.r, g = trim.g, b = trim.b
        )

        // 3. Belt & Brass Buckle
        ctx.drawLocal(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            0f, 0.86f + bodyY, backShift,
            sx = 0.23f, sy = 0.085f, sz = 0.19f,
            r = 0.22f, g = 0.14f, b = 0.09f
        )
        ctx.drawLocal(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            0f, 0.86f + bodyY, backShift + 0.19f,
            sx = 0.10f, sy = 0.08f, sz = 0.045f,
            r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.22f
        )

        // 4. Sculpted Torso Tunic, Collar & Shoulder-Hinged Cloak (zero detachment!)
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            offsetY = 0.26f,
            sx = 0.22f, sy = 0.52f, sz = 0.17f,
            r = school.r, g = school.g, b = school.b, emissive = hitGlow
        )
        // School Front Tabard
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + bodyY, pivotZ = backShift,
            jointRotX = torsoLean, jointRotZ = swayZ,
            offsetY = 0.26f, offsetZ = 0.155f,
            sx = 0.135f, sy = 0.44f, sz = 0.045f,
            r = trim.r, g = trim.g, b = trim.b
        )
        // Shoulder Mantle Collar
        ctx.drawLocal(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            0f, 1.35f + bodyY, backShift,
            sx = 0.29f, sy = 0.09f, sz = 0.22f,
            r = trim.r, g = trim.g, b = trim.b
        )
        // Cape hinged directly at collar/shoulder line (pivotY = 1.35f)
        val capeFlutter = 10f + walkBlend * (14f + sin(walkPhase * 2f) * 5f) + abs(sin(timeSec * 2.2f)) * 4f
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 1.35f + bodyY, pivotZ = backShift - 0.14f,
            jointRotX = -capeFlutter,
            offsetY = -0.40f, offsetZ = -0.02f,
            sx = 0.44f, sy = 0.80f, sz = 0.055f,
            r = trim.r * 0.86f, g = trim.g * 0.86f, b = trim.b * 0.86f
        )

        // 5. Articulated Shoulders -> Upper Arms -> Elbows -> Forearms & Hands -> Staff
        for (side in listOf(-1f, 1f)) {
            val armSwing = (if (side < 0f) -1f else 1f) * stride * 28f
            val shoulderAngleX = armSwing - castPose * (if (side > 0f) 84f else 36f) + hitRecoil * 38f
            val elbowBendX = (-14f - walkBlend * 14f - castPose * 22f).coerceIn(-68f, 0f)
            val shoulderX = side * 0.275f
            val shoulderY = 1.31f + bodyY
            val shoulderZ = backShift

            // Shoulder Pauldron
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                shoulderX, shoulderY, shoulderZ,
                sx = 0.115f, sy = 0.115f, sz = 0.115f,
                r = trim.r, g = trim.g, b = trim.b, emissive = hitGlow
            )

            // Upper Arm hanging from Shoulder Pivot
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = shoulderX, pivotY = shoulderY, pivotZ = shoulderZ,
                jointRotX = shoulderAngleX, jointRotZ = side * 6f,
                offsetY = -0.12f,
                sx = 0.076f, sy = 0.25f, sz = 0.076f,
                r = school.r, g = school.g, b = school.b, emissive = hitGlow
            )

            // Elbow position computed cleanly from shoulder rotation
            val shRad = Math.toRadians(shoulderAngleX.toDouble())
            val elbowX = shoulderX + side * 0.025f
            val elbowY = shoulderY - cos(shRad).toFloat() * 0.23f
            val elbowZ = shoulderZ - sin(shRad).toFloat() * 0.23f

            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                elbowX, elbowY, elbowZ,
                sx = 0.075f, sy = 0.075f, sz = 0.075f,
                r = school.r * 0.9f, g = school.g * 0.9f, b = school.b * 0.9f
            )

            val foreAngleX = shoulderAngleX + elbowBendX
            val fRad = Math.toRadians(foreAngleX.toDouble())
            // Forearm + Cuff
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = elbowX, pivotY = elbowY, pivotZ = elbowZ,
                jointRotX = foreAngleX,
                offsetY = -0.12f,
                sx = 0.068f, sy = 0.24f, sz = 0.068f,
                r = school.r * 0.92f, g = school.g * 0.92f, b = school.b * 0.92f, emissive = hitGlow
            )
            // Hand attached directly at wrist end of forearm
            val handX = elbowX
            val handY = elbowY - cos(fRad).toFloat() * 0.24f
            val handZ = elbowZ - sin(fRad).toFloat() * 0.24f
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                handX, handY, handZ,
                sx = 0.072f, sy = 0.072f, sz = 0.072f,
                r = skin.r, g = skin.g, b = skin.b, emissive = hitGlow
            )

            // Wizard Staff gripped directly inside Right Hand (side > 0)
            if (side > 0f) {
                val staffTilt = foreAngleX + 68f
                ctx.drawLocalPivoted(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    pivotX = handX, pivotY = handY, pivotZ = handZ,
                    jointRotX = staffTilt,
                    offsetY = 0.30f,
                    sx = 0.032f, sy = 1.52f, sz = 0.032f,
                    r = 0.42f, g = 0.26f, b = 0.14f
                )
                val stRad = Math.toRadians(staffTilt.toDouble())
                val tipX = handX
                val tipY = handY + cos(stRad).toFloat() * 1.10f
                val tipZ = handZ - sin(stRad).toFloat() * 1.10f
                val gemScale = 1f + castPose * 0.72f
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

        // 6. Neck, Expressive Human Head & Facial Features
        val headY = 1.59f + bodyY
        val headZ = backShift + walkBlend * 0.03f
        ctx.drawLocal(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            0f, 1.42f + bodyY, headZ,
            sx = 0.088f, sy = 0.16f, sz = 0.088f,
            r = skin.r * 0.94f, g = skin.g * 0.94f, b = skin.b * 0.94f
        )
        ctx.drawLocal(
            ctx.sphereMesh, x, 0f, z, yaw, scale,
            0f, headY, headZ,
            sx = 0.22f, sy = 0.245f, sz = 0.22f,
            r = skin.r, g = skin.g, b = skin.b
        )
        // Nose & subtle warm smile line
        ctx.drawLocal(
            ctx.sphereMesh, x, 0f, z, yaw, scale,
            0f, headY - 0.02f, headZ + 0.22f,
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
                sx = 0.040f, sy = 0.044f, sz = 0.026f,
                r = 0.99f, g = 0.99f, b = 1.0f, emissive = 0.14f
            )
            ctx.drawLocal(
                ctx.sphereMesh, x, 0f, z, yaw, scale,
                eyeSide * 0.08f, headY + 0.03f, headZ + 0.21f,
                sx = 0.024f, sy = 0.028f, sz = 0.018f,
                r = 0.14f, g = 0.18f, b = 0.28f
            )
            ctx.drawLocal(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                eyeSide * 0.08f, headY + 0.085f, headZ + 0.195f,
                sx = 0.068f, sy = 0.018f, sz = 0.022f,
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

        // 8. Headgear (0..3)
        when (appearance.hatStyleIndex) {
            0 -> {
                ctx.drawLocal(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    0f, headY + 0.20f, headZ,
                    sx = 0.48f, sy = 0.055f, sz = 0.48f,
                    r = school.r * 0.72f, g = school.g * 0.72f, b = school.b * 0.72f
                )
                ctx.drawLocal(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    0f, headY + 0.25f, headZ,
                    sx = 0.25f, sy = 0.06f, sz = 0.25f,
                    r = trim.r, g = trim.g, b = trim.b
                )
                ctx.drawLocal(
                    ctx.coneMesh, x, 0f, z, yaw, scale,
                    0f, headY + 0.54f, headZ - 0.03f,
                    sx = 0.27f, sy = 0.58f, sz = 0.27f, rotX = -8f,
                    r = school.r, g = school.g, b = school.b
                )
            }
            1 -> {
                ctx.drawLocal(
                    ctx.ringMesh, x, 0f, z, yaw, scale,
                    0f, headY + 0.16f, headZ,
                    sx = 0.25f, sy = 1f, sz = 0.25f,
                    r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f
                )
                ctx.drawLocal(
                    ctx.diamondMesh, x, 0f, z, yaw, scale,
                    0f, headY + 0.20f, headZ + 0.23f,
                    sx = 0.06f, sy = 0.09f, sz = 0.05f,
                    r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                    emissive = 0.85f
                )
            }
            2 -> {
                ctx.drawLocal(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    0.04f, headY + 0.23f, headZ - 0.02f,
                    sx = 0.30f, sy = 0.12f, sz = 0.30f, rotX = -10f,
                    r = school.r, g = school.g, b = school.b
                )
                ctx.drawLocal(
                    ctx.sphereMesh, x, 0f, z, yaw, scale,
                    0.04f, headY + 0.26f, headZ + 0.18f,
                    sx = 0.05f, sy = 0.05f, sz = 0.05f,
                    r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f
                )
            }
            else -> Unit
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
            else -> {
                ctx.drawLocal(ctx.sphereMesh, px, bob, pz, playerYaw, 1f, 0f, 0f, 0f, 0.20f, 0.24f, 0.20f, r = 0.95f, g = 0.36f, b = 0.18f, emissive = 0.35f)
                ctx.drawLocal(ctx.coneMesh, px, bob + 0.22f, pz, playerYaw, 1f, -0.08f, 0f, 0f, 0.05f, 0.14f, 0.05f, r = 0.98f, g = 0.78f, b = 0.22f)
                ctx.drawLocal(ctx.coneMesh, px, bob + 0.22f, pz, playerYaw, 1f, 0.08f, 0f, 0f, 0.05f, 0.14f, 0.05f, r = 0.98f, g = 0.78f, b = 0.22f)
            }
        }
    }
}
