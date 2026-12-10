package com.example.world3d

import kotlin.math.cos
import kotlin.math.sin

/**
 * Reworked high-realm enemies & bosses with cohesive sculpted anatomy matching each enemy's exact name.
 */
object EnemyModelsHigh3D {

    fun drawMarshBanshee(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.24f + floatBob * 1.3f
        val wingSwish = sin(t * 7f) * 20f
        // Swirling marsh-mist phantom tail + gaunt spirit torso + hollow skull with wild flowing spectral hair
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.42f, 0.96f, 0.42f, rotY = -t * 50f, r = 0.18f, g = 0.44f, b = 0.38f, a = 0.88f, emissive = 0.28f + hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, y + 0.88f, backShift, 0.20f, 0.48f, 0.17f, r = 0.20f, g = 0.48f, b = 0.42f, a = 0.90f, emissive = 0.25f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.skullMesh, x, 0f, z, yaw, scale, 0f, y + 1.48f, backShift, 0.18f, 0.21f, 0.19f, r = 0.56f, g = 0.88f, b = 0.78f, emissive = 0.38f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.hairStyleMeshes[1], x, 0f, z, yaw, scale, 0f, y + 1.48f, backShift, 0.195f, 0.22f, 0.195f, r = 0.14f, g = 0.34f, b = 0.30f, a = 0.86f, mat = MaterialPreset.CLOTH)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.058f, y + 1.50f, backShift + 0.165f, 0.026f, 0.022f, 0.016f, r = 0.40f, g = 1.0f, b = 0.65f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val sweep = 16f + wingSwish
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = y + 1.24f, pivotZ = backShift - 0.08f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 22f,
                sx = 0.56f, sy = 0.40f, sz = 0.16f, r = 0.26f, g = 0.72f, b = 0.58f, a = 0.76f, emissive = 0.45f + castGlow, mat = MaterialPreset.SILK_ROBE
            )
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = y + 1.26f, pivotZ = backShift,
                jointRotX = -38f - castPose * 46f, jointRotZ = s * 16f,
                sx = 0.056f, sy = 0.36f, sz = 0.056f, r = 0.48f, g = 0.80f, b = 0.72f, a = 0.86f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    fun drawDreadLich(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.8f
        // Dread Lich Boss: tattered dark robes, exposed skeletal ribcage, crowned horned skull, skeletal arms, Dread Grim Scythe
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.80f + y, backShift, 0.30f, 0.80f, 0.28f, r = 0.15f, g = 0.13f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.CLOTH, secR = 0.68f, secG = 0.28f, secB = 0.96f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.78f + y, backShift, 0.24f, 0.58f, 0.20f, r = 0.26f, g = 0.16f, b = 0.38f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.ribcageMesh, x, 0f, z, yaw, scale, 0f, 1.12f + y, backShift + 0.05f, 0.20f, 0.38f, 0.22f, r = 0.88f, g = 0.86f, b = 0.78f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.capeMesh, x, 0f, z, yaw, scale, 0f, 1.06f + y, backShift - 0.24f, 0.58f, 0.98f, 0.50f, rotX = 12f, r = 0.14f, g = 0.10f, b = 0.22f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.skullMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift, 0.20f, 0.23f, 0.21f, r = 0.88f, g = 0.86f, b = 0.78f, mat = MaterialPreset.SCALES_BONE)
        val lichArmAngle = -38f - castPose * 52f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.15f, 1.94f + y, backShift, 0.058f, 0.34f, 0.058f, rotZ = -s * 20f, r = 0.86f, g = 0.84f, b = 0.74f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.064f, 1.68f + y, backShift + 0.185f, 0.028f, 0.024f, 0.018f, r = 0.82f, g = 0.30f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotX = lichArmAngle, jointRotZ = s * 10f,
                sx = 0.068f, sy = 0.26f, sz = 0.068f, r = 0.86f, g = 0.84f, b = 0.74f, emissive = castGlow * 0.4f, mat = MaterialPreset.SCALES_BONE
            )
            val rad = Math.toRadians(lichArmAngle.toDouble())
            val elY = 1.32f + y - cos(rad).toFloat() * 0.26f
            val elZ = backShift - sin(rad).toFloat() * 0.26f
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.28f, pivotY = elY, pivotZ = elZ,
                jointRotX = lichArmAngle - 16f, sx = 0.064f, sy = 0.25f, sz = 0.064f,
                r = 0.86f, g = 0.84f, b = 0.74f, mat = MaterialPreset.SCALES_BONE
            )
        }
        val lichArmRad = Math.toRadians((lichArmAngle - 10f).toDouble())
        val lichHandY = 1.32f + y - cos(lichArmRad).toFloat() * 0.48f
        val lichHandZ = backShift - sin(lichArmRad).toFloat() * 0.48f
        val lichStaffTilt = 16f - castPose * 32f
        val lichStaffRad = Math.toRadians(lichStaffTilt.toDouble())
        ctx.drawLocalPivoted(
            ctx.columnMesh, x, 0f, z, yaw, scale,
            pivotX = 0.30f, pivotY = lichHandY, pivotZ = lichHandZ,
            jointRotX = lichStaffTilt, offsetY = 0.44f,
            sx = 0.04f, sy = 1.60f, sz = 0.04f, r = 0.30f, g = 0.24f, b = 0.34f, mat = MaterialPreset.METAL_STEEL
        )
        val lichTipY = lichHandY + cos(lichStaffRad).toFloat() * 1.20f
        val lichTipZ = lichHandZ + sin(lichStaffRad).toFloat() * 1.20f
        ctx.drawLocalPivoted(
            ctx.bladeMesh, x, 0f, z, yaw, scale,
            pivotX = 0.30f, pivotY = lichTipY, pivotZ = lichTipZ,
            jointRotX = lichStaffTilt, offsetY = 0.24f, jointRotZ = 82f,
            sx = 0.10f, sy = 0.60f, sz = 0.08f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.82f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
        )
    }

    fun drawTempestSerpent(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 4.5f) * 8f
        // Continuous one-piece S-coiled sea serpent body + fierce horned dragon/serpent head + gill fins
        ctx.drawLocal(ctx.serpentBodyMesh, x, 0f, z, yaw + sway * 0.4f, scale, 0f, 0.04f, backShift, 0.92f, 1.0f, 0.92f, r = 0.18f, g = 0.46f, b = 0.86f, emissive = 0.24f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.dragonHeadMesh, x, 0f, z, yaw + sway, scale, 0f, 1.62f, backShift + 0.18f, 0.24f, 0.22f, 0.30f, rotX = -6f, r = 0.24f, g = 0.56f, b = 0.94f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw + sway, scale, s * 0.105f, 1.66f, backShift + 0.36f, 0.036f, 0.028f, 0.020f, r = 1.0f, g = 0.88f, b = 0.25f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw + sway, scale,
                pivotX = s * 0.14f, pivotY = 1.38f, pivotZ = backShift + 0.04f,
                jointRotY = if (s < 0f) 180f - 18f else 18f, jointRotZ = 18f + sin(t * 7f) * 16f,
                sx = 0.46f, sy = 0.34f, sz = 0.16f, r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.65f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    fun drawStormLeviathan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.8f) * 6f
        // Distinct Colossal Leviathan Boss: raging whirlpool water-spout base, deep-indigo colossal coiled body, manta fins, triple-horned crown & barbels
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, scale, 0f, 0.02f, backShift, 0.82f, 0.56f, 0.82f, rotY = -t * 140f, r = 0.24f, g = 0.74f, b = 0.98f, a = 0.68f, emissive = 0.58f, mat = MaterialPreset.WATER)
        ctx.drawLocal(ctx.serpentBodyMesh, x, 0f, z, yaw + sway * 0.3f, scale, 0f, 0.06f, backShift, 1.08f, 1.15f, 1.08f, r = 0.12f, g = 0.26f, b = 0.64f, emissive = 0.28f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.dragonHeadMesh, x, 0f, z, yaw + sway, scale, 0f, 1.84f, backShift + 0.22f, 0.30f, 0.26f, 0.38f, rotX = -8f - castPose * 12f, r = 0.16f, g = 0.38f, b = 0.82f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 115f, scale, 0f, 1.44f + floatBob, backShift, 0.78f, 0.78f, 0.78f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw + sway, scale, s * 0.13f, 1.90f, backShift + 0.46f, 0.044f, 0.032f, 0.022f, r = 0.52f, g = 0.98f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw + sway, scale, s * 0.18f, 2.12f, backShift + 0.14f, 0.075f, 0.44f, 0.075f, rotZ = -s * 18f, r = 1.0f, g = 0.85f, b = 0.24f, emissive = 0.78f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.tentacleMesh, x, 0f, z, yaw + sway, scale, s * 0.12f, 1.72f, backShift + 0.44f, 0.14f, 0.38f, 0.14f, rotX = 18f, rotZ = -s * 24f, r = 0.42f, g = 0.88f, b = 1.0f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw + sway, scale,
                pivotX = s * 0.18f, pivotY = 1.48f, pivotZ = backShift,
                jointRotY = if (s < 0f) 180f - 16f else 16f, jointRotZ = 14f + sin(t * 6f) * 14f,
                sx = 0.84f, sy = 0.54f, sz = 0.22f, r = 0.28f, g = 0.76f, b = 1.0f, a = 0.88f, emissive = 0.62f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    fun drawEclipseWeaver(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.80f + y, backShift, 0.28f, 0.76f, 0.26f, r = 0.26f, g = 0.12f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE, secR = 1.0f, secG = 0.54f, secB = 0.16f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.78f + y, backShift, 0.23f, 0.56f, 0.19f, r = 0.88f, g = 0.32f, b = 0.14f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.56f + y, backShift, 0.19f, 0.21f, 0.19f, r = 0.95f, g = 0.76f, b = 0.56f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hairStyleMeshes[1], x, 0f, z, yaw, scale, 0f, 1.56f + y, backShift, 0.195f, 0.215f, 0.195f, r = 0.18f, g = 0.08f, b = 0.14f, mat = MaterialPreset.FUR)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, -t * 95f, scale, 0f, 1.48f + y, backShift - 0.26f, 0.58f, 0.58f, 0.58f, rotX = 90f, r = 1.0f, g = 0.48f, b = 0.14f, emissive = 0.76f + castGlow, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.058f, 1.58f + y, backShift + 0.16f, 0.026f, 0.018f, 0.014f, r = 1.0f, g = 0.52f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 52f, jointRotZ = s * 12f,
                sx = 0.072f, sy = 0.26f, sz = 0.072f, r = 0.92f, g = 0.38f, b = 0.14f, mat = MaterialPreset.SILK_ROBE
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.27f, pivotY = 1.08f + y, pivotZ = backShift + 0.14f,
                jointRotX = -48f - castPose * 52f, sx = 0.070f, sy = 0.24f, sz = 0.070f, r = 0.94f, g = 0.52f, b = 0.18f, mat = MaterialPreset.SILK_ROBE
            )
        }
    }

    fun drawAstralArchon(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.8f
        val wingBeat = sin(t * 4.8f) * 18f
        // Distinct Winged Celestial Ice-Seraph Sovereign Boss (4 Seraph Wings + Armored Greaves + Astral Halberd)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanThighMesh, x, 0f, z, yaw, scale, s * 0.125f, 0.78f + y, backShift, 0.088f, 0.36f, 0.088f, r = 0.22f, g = 0.44f, b = 0.82f, mat = MaterialPreset.METAL_STEEL)
            ctx.drawLocal(ctx.humanShinBootMesh, x, 0f, z, yaw, scale, s * 0.125f, 0.42f + y, backShift, 0.092f, 0.36f, 0.092f, r = 0.54f, g = 0.86f, b = 1.0f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.80f + y, backShift, 0.29f, 0.68f, 0.26f, r = 0.18f, g = 0.34f, b = 0.76f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE, secR = 0.68f, secG = 0.95f, secB = 1.0f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.78f + y, backShift, 0.28f, 0.64f, 0.22f, r = 0.34f, g = 0.68f, b = 0.98f, emissive = 0.24f + hitGlow, mat = MaterialPreset.ICE_CRYSTAL, secR = 1.0f, secG = 0.86f, secB = 0.32f)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.64f + y, backShift, 0.20f, 0.22f, 0.20f, r = 0.78f, g = 0.94f, b = 1.0f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, 1.62f + y, backShift, 0.31f, 0.29f, 0.31f, r = 0.20f, g = 0.38f, b = 0.80f, mat = MaterialPreset.METAL_STEEL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 75f, scale, 0f, 1.72f + y, backShift - 0.24f, 0.64f, 0.64f, 0.64f, rotX = 90f, r = 0.50f, g = 0.94f, b = 1.0f, emissive = 0.76f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)

        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.062f, 1.66f + y, backShift + 0.175f, 0.028f, 0.020f, 0.016f, r = 0.56f, g = 0.98f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.16f, 1.88f + y, backShift, 0.052f, 0.28f, 0.052f, rotZ = -s * 24f, r = 0.98f, g = 0.84f, b = 0.28f, emissive = 0.58f, mat = MaterialPreset.METAL_GOLD)
            // Upper & lower Seraphic Archon wings (4 total wings!)
            val sweep = 18f + wingBeat
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.18f, pivotY = 1.46f + y, pivotZ = backShift - 0.14f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 24f,
                sx = 0.92f, sy = 0.56f, sz = 0.20f, r = 0.58f, g = 0.92f, b = 1.0f, a = 0.88f, emissive = 0.58f + castGlow, mat = MaterialPreset.ICE_CRYSTAL
            )
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 1.24f + y, pivotZ = backShift - 0.14f,
                jointRotY = if (s < 0f) 180f - sweep * 0.8f else sweep * 0.8f, jointRotZ = -18f,
                sx = 0.64f, sy = 0.38f, sz = 0.16f, r = 0.96f, g = 0.82f, b = 0.28f, a = 0.84f, emissive = 0.45f, mat = MaterialPreset.METAL_GOLD
            )
            val armA = -32f - castPose * 48f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.28f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 12f,
                sx = 0.082f, sy = 0.28f, sz = 0.082f, r = 0.34f, g = 0.68f, b = 0.98f, mat = MaterialPreset.METAL_STEEL
            )
            if (s > 0f) {
                ctx.drawLocalPivoted(
                    ctx.columnMesh, x, 0f, z, yaw, scale,
                    pivotX = 0.34f, pivotY = 1.12f + y, pivotZ = backShift + 0.18f,
                    jointRotX = -castPose * 32f, offsetY = 0.36f,
                    sx = 0.036f, sy = 1.72f, sz = 0.036f, r = 0.96f, g = 0.80f, b = 0.26f, mat = MaterialPreset.METAL_GOLD
                )
                ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, 0.34f, 2.10f + y, backShift + 0.18f, 0.08f, 0.40f, 0.08f, r = 0.48f, g = 0.96f, b = 1.0f, emissive = 0.88f, mat = MaterialPreset.ICE_CRYSTAL)
            }
        }
    }

    fun drawCelestialTitan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 2.5f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.175f, pivotY = 0.82f, pivotZ = backShift,
                jointRotX = s * walk * 12f, sx = 0.12f, sy = 0.42f, sz = 0.12f,
                r = 0.34f, g = 0.30f, b = 0.68f, mat = MaterialPreset.METAL_STEEL
            )
            ctx.drawLocal(ctx.humanShinBootMesh, x, 0f, z, yaw, scale, s * 0.175f, 0.42f, backShift, 0.125f, 0.40f, 0.125f, r = 0.96f, g = 0.78f, b = 0.24f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.humanBootFootMesh, x, 0f, z, yaw, scale, s * 0.175f, 0.06f, backShift, 0.17f, 0.12f, 0.21f, r = 0.30f, g = 0.26f, b = 0.62f, mat = MaterialPreset.METAL_STEEL)
            // Layered armored war-mantle pauldrons + articulated gauntlet arms
            ctx.drawLocal(ctx.scarabShellMesh, x, 0f, z, yaw, scale, s * 0.40f, 1.60f, backShift, 0.24f, 0.22f, 0.24f, rotZ = -s * 30f, r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
            val armA = -20f - castPose * 55f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.40f, pivotY = 1.54f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 10f,
                sx = 0.115f, sy = 0.36f, sz = 0.115f, r = 0.42f, g = 0.36f, b = 0.78f, emissive = 0.25f + castGlow, mat = MaterialPreset.METAL_STEEL
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.44f, pivotY = 1.20f, pivotZ = backShift + 0.10f,
                jointRotX = armA - 18f, sx = 0.115f, sy = 0.34f, sz = 0.115f,
                r = 0.96f, g = 0.78f, b = 0.26f, mat = MaterialPreset.METAL_GOLD
            )
        }
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.88f, backShift, 0.38f, 0.56f, 0.30f, r = 0.28f, g = 0.24f, b = 0.62f, emissive = hitGlow, mat = MaterialPreset.METAL_STEEL, secR = 1.0f, secG = 0.82f, secB = 0.26f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.84f, backShift, 0.38f, 0.78f, 0.28f, r = 0.32f, g = 0.28f, b = 0.66f, emissive = 0.22f + hitGlow, mat = MaterialPreset.METAL_STEEL, secR = 1.0f, secG = 0.84f, secB = 0.26f)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 70f, scale, 0f, 1.32f, backShift + 0.26f, 0.16f, 0.24f, 0.08f, r = 1.0f, g = 0.86f, b = 0.28f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.82f, backShift, 0.22f, 0.24f, 0.22f, r = 0.94f, g = 0.84f, b = 0.34f, emissive = 0.42f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, 1.80f, backShift, 0.32f, 0.28f, 0.32f, r = 0.32f, g = 0.28f, b = 0.68f, mat = MaterialPreset.METAL_STEEL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 85f, scale, 0f, 1.48f, backShift - 0.28f, 0.92f, 0.92f, 0.92f, rotX = 90f, r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
    }

    fun drawJungleStalker(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 7.2f)
        val pounce = castPose * 0.25f - hitRecoil * 0.14f
        ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0f, z, yaw, scale, 0f, 0.64f, backShift + pounce, 0.72f, 0.64f, 0.64f, r = 0.14f, g = 0.48f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.FUR, secR = 0.28f, secG = 0.82f, secB = 0.38f)
        for (lx in listOf(-0.18f, 0.18f)) {
            for (lz in listOf(-0.36f, 0.34f)) {
                val sw = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * gait * 24f
                ctx.drawLocalPivoted(
                    ctx.animalLegMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.54f, pivotZ = backShift + pounce + lz,
                    jointRotX = sw, sx = 0.092f, sy = 0.54f, sz = 0.092f, r = 0.12f, g = 0.40f, b = 0.20f, mat = MaterialPreset.FUR
                )
            }
        }
        // Broad panther feline head + leafy neck ruff + golden feline eyes + sweeping vine tail
        ctx.drawLocal(ctx.felineHeadMesh, x, 0f, z, yaw, scale, 0f, 0.88f, backShift + pounce + 0.58f, 0.22f, 0.20f, 0.24f, rotX = -6f - castPose * 12f, r = 0.18f, g = 0.56f, b = 0.28f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.090f, 0.91f, backShift + pounce + 0.74f, 0.034f, 0.024f, 0.018f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.13f, 1.04f, backShift + pounce + 0.48f, 0.048f, 0.16f, 0.048f, rotZ = -s * 18f, r = 0.24f, g = 0.72f, b = 0.34f, mat = MaterialPreset.FOLIAGE)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 0.82f, pivotZ = backShift + pounce + 0.36f,
                jointRotY = if (s < 0f) 180f - 28f else 28f, jointRotZ = 18f,
                sx = 0.30f, sy = 0.20f, sz = 0.12f, r = 0.24f, g = 0.78f, b = 0.36f, emissive = castGlow * 0.3f, mat = MaterialPreset.FOLIAGE
            )
        }
        ctx.drawLocalPivoted(
            ctx.tentacleMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.74f, pivotZ = backShift + pounce - 0.52f,
            jointRotY = 180f + sin(t * 6.5f) * 24f, jointRotX = -124f,
            sx = 0.22f, sy = 0.62f, sz = 0.22f, r = 0.20f, g = 0.68f, b = 0.30f, mat = MaterialPreset.FOLIAGE
        )
    }

    fun drawSandGolem(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.62f, pivotZ = backShift,
                jointRotX = s * walk * 14f, offsetY = -0.31f,
                sx = 0.24f, sy = 0.62f, sz = 0.24f, r = 0.76f, g = 0.60f, b = 0.34f, mat = MaterialPreset.STONE
            )
            ctx.drawLocal(ctx.scarabShellMesh, x, 0f, z, yaw, scale, s * 0.44f, 1.54f, backShift, 0.22f, 0.20f, 0.22f, rotZ = -s * 24f, r = 0.88f, g = 0.70f, b = 0.32f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = 1.46f, pivotZ = backShift,
                jointRotX = -18f - castPose * 52f, offsetY = -0.38f,
                sx = 0.22f, sy = 0.76f, sz = 0.22f, r = 0.78f, g = 0.62f, b = 0.34f, mat = MaterialPreset.STONE
            )
        }
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.72f, 0.82f, 0.48f, r = 0.80f, g = 0.64f, b = 0.36f, emissive = hitGlow, mat = MaterialPreset.STONE)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 65f, scale, 0f, 1.24f, backShift + 0.25f, 0.14f, 0.22f, 0.06f, r = 0.24f, g = 0.90f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        // Carved sandstone Anubis-guardian head + Pharaoh collar
        ctx.drawLocal(ctx.canineHeadMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift + 0.08f, 0.22f, 0.24f, 0.26f, r = 0.84f, g = 0.68f, b = 0.38f, mat = MaterialPreset.STONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.13f, 1.98f, backShift + 0.02f, 0.048f, 0.24f, 0.048f, rotZ = -s * 12f, r = 0.94f, g = 0.76f, b = 0.22f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.085f, 1.75f, backShift + 0.24f, 0.032f, 0.022f, 0.018f, r = 0.28f, g = 0.96f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    fun drawSteamSentinel(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 3.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 0.72f, pivotZ = backShift,
                jointRotX = s * walk * 16f, sx = 0.105f, sy = 0.36f, sz = 0.105f, r = 0.44f, g = 0.36f, b = 0.26f, mat = MaterialPreset.METAL_BRASS
            )
            ctx.drawLocal(ctx.humanShinBootMesh, x, 0f, z, yaw, scale, s * 0.16f, 0.36f, backShift, 0.11f, 0.36f, 0.11f, r = 0.64f, g = 0.48f, b = 0.24f, mat = MaterialPreset.METAL_BRASS)
            ctx.drawLocalPivoted(
                ctx.columnMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.38f, pivotZ = backShift,
                jointRotX = -42f - castPose * 46f, offsetY = -0.28f,
                sx = 0.11f, sy = 0.58f, sz = 0.11f, r = 0.74f, g = 0.56f, b = 0.24f, emissive = castGlow * 0.6f, mat = MaterialPreset.METAL_BRASS
            )
        }
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.14f, backShift, 0.32f, 0.72f, 0.28f, r = 0.54f, g = 0.42f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.16f, backShift + 0.26f, 0.13f, 0.15f, 0.08f, r = 1.0f, g = 0.56f, b = 0.14f, emissive = 0.92f, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.owlHeadMesh, x, 0f, z, yaw, scale, 0f, 1.68f, backShift, 0.21f, 0.22f, 0.21f, r = 0.68f, g = 0.52f, b = 0.26f, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, 0f, 1.69f, backShift + 0.20f, 0.085f, 0.044f, 0.032f, r = 0.38f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.columnMesh, x, 0f, z, yaw, scale, 0f, 1.64f, backShift - 0.22f, 0.09f, 0.52f, 0.09f, r = 0.34f, g = 0.28f, b = 0.24f, mat = MaterialPreset.METAL_STEEL)
    }

    fun drawBogReaper(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.16f + floatBob * 1.1f
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.78f + y, backShift, 0.29f, 0.78f, 0.27f, r = 0.14f, g = 0.24f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.76f + y, backShift, 0.22f, 0.56f, 0.19f, r = 0.18f, g = 0.32f, b = 0.28f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.ribcageMesh, x, 0f, z, yaw, scale, 0f, 1.08f + y, backShift + 0.04f, 0.18f, 0.34f, 0.20f, r = 0.80f, g = 0.82f, b = 0.72f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.skullMesh, x, 0f, z, yaw, scale, 0f, 1.56f + y, backShift, 0.18f, 0.21f, 0.19f, r = 0.82f, g = 0.80f, b = 0.70f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, 1.56f + y, backShift - 0.02f, 0.31f, 0.30f, 0.31f, r = 0.12f, g = 0.20f, b = 0.18f, mat = MaterialPreset.CLOTH)
        val armA = -38f - castPose * 50f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.058f, 1.58f + y, backShift + 0.165f, 0.026f, 0.022f, 0.016f, r = 0.45f, g = 1.0f, b = 0.60f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.30f + y, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 10f,
                sx = 0.064f, sy = 0.25f, sz = 0.064f, r = 0.82f, g = 0.80f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.27f, pivotY = 1.08f + y, pivotZ = backShift + 0.12f,
                jointRotX = armA - 16f, sx = 0.060f, sy = 0.24f, sz = 0.060f, r = 0.82f, g = 0.80f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
        }
        // Will-o'-wisp bog lantern in left hand + curved bog scythe in right hand
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, -0.28f, 0.88f + y, backShift + 0.28f, 0.075f, 0.13f, 0.075f, rotY = t * 110f, r = 0.45f, g = 1.0f, b = 0.65f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
        val reaperArmRad = Math.toRadians((armA - 10f).toDouble())
        val reaperHandY = 1.30f + y - cos(reaperArmRad).toFloat() * 0.46f
        val reaperHandZ = backShift - sin(reaperArmRad).toFloat() * 0.46f
        val reaperStaffTilt = 16f - castPose * 34f
        val reaperStaffRad = Math.toRadians(reaperStaffTilt.toDouble())
        ctx.drawLocalPivoted(
            ctx.columnMesh, x, 0f, z, yaw, scale,
            pivotX = 0.28f, pivotY = reaperHandY, pivotZ = reaperHandZ,
            jointRotX = reaperStaffTilt, offsetY = 0.42f,
            sx = 0.04f, sy = 1.52f, sz = 0.04f, r = 0.26f, g = 0.42f, b = 0.36f, emissive = 0.25f + castGlow, mat = MaterialPreset.WOOD_BARK
        )
        val reaperTipY = reaperHandY + cos(reaperStaffRad).toFloat() * 1.14f
        val reaperTipZ = reaperHandZ + sin(reaperStaffRad).toFloat() * 1.14f
        ctx.drawLocalPivoted(
            ctx.bladeMesh, x, 0f, z, yaw, scale,
            pivotX = 0.28f, pivotY = reaperTipY, pivotZ = reaperTipZ,
            jointRotX = reaperStaffTilt, offsetY = 0.24f, jointRotZ = 82f,
            sx = 0.09f, sy = 0.58f, sz = 0.06f, r = 0.45f, g = 1.0f, b = 0.65f, emissive = 0.80f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
        )
    }

    fun drawReefKrakeling(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.36f + floatBob
        // Pelagic Squid/Kraken creature: tapered cephalopod mantle + darting side fins + big golden kraken eyes + 6 writhing curved tentacles
        ctx.drawLocal(ctx.birdBodyMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift, 0.34f, 0.48f, 0.36f, rotX = 180f, r = 0.20f, g = 0.48f, b = 0.90f, emissive = 0.22f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, 0f, 1.56f + y, backShift - 0.04f, 0.18f, 0.38f, 0.20f, rotX = -18f, r = 0.26f, g = 0.58f, b = 0.96f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.14f, 1.02f + y, backShift + 0.25f, 0.042f, 0.032f, 0.022f, r = 1.0f, g = 0.88f, b = 0.22f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotY = if (s < 0f) 180f - 18f else 18f, jointRotZ = 20f + sin(t * 7f) * 16f,
                sx = 0.42f, sy = 0.28f, sz = 0.16f, r = 0.35f, g = 0.88f, b = 1.0f, emissive = 0.58f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        for (i in 0..5) {
            val ang = (i - 2.5f) * 52f
            val wave = sin(t * 5.2f + i * 0.9f) * 18f
            ctx.drawLocalPivoted(
                ctx.tentacleMesh, x, 0f, z, yaw, scale,
                pivotX = (i - 2.5f) * 0.08f, pivotY = 0.84f + y, pivotZ = backShift,
                jointRotY = ang, jointRotX = -12f + wave - castPose * 26f,
                sx = 0.38f, sy = 0.84f, sz = 0.38f, r = 0.22f, g = 0.52f, b = 0.92f, mat = MaterialPreset.SCALES_BONE
            )
        }
    }

    fun drawCometColossus(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.18f, pivotY = 0.78f, pivotZ = backShift,
                jointRotX = s * walk * 14f, sx = 0.12f, sy = 0.40f, sz = 0.12f, r = 0.28f, g = 0.26f, b = 0.58f, mat = MaterialPreset.METAL_STEEL
            )
            ctx.drawLocal(ctx.humanShinBootMesh, x, 0f, z, yaw, scale, s * 0.18f, 0.38f, backShift, 0.125f, 0.38f, 0.125f, r = 0.34f, g = 0.30f, b = 0.68f, mat = MaterialPreset.METAL_STEEL)
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, s * 0.44f, 1.56f, backShift, 0.18f, 0.32f, 0.18f, rotZ = -s * 24f, r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.68f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = 1.48f, pivotZ = backShift,
                jointRotX = -22f - castPose * 52f, offsetY = -0.38f,
                sx = 0.24f, sy = 0.78f, sz = 0.24f, r = 0.36f, g = 0.32f, b = 0.72f, emissive = 0.25f + castGlow, mat = MaterialPreset.METAL_STEEL
            )
        }
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.72f, 0.84f, 0.48f, r = 0.26f, g = 0.24f, b = 0.54f, emissive = hitGlow, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 90f, scale, 0f, 1.24f, backShift + 0.26f, 0.16f, 0.24f, 0.08f, r = 1.0f, g = 0.64f, b = 0.18f, emissive = 0.96f, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.76f, backShift, 0.22f, 0.24f, 0.22f, r = 0.42f, g = 0.76f, b = 1.0f, emissive = 0.64f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (i in -1..1) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, i * 0.09f, 2.00f, backShift, 0.055f, 0.28f, 0.055f, rotZ = -i * 20f, r = 1.0f, g = 0.58f, b = 0.16f, emissive = 0.90f, mat = MaterialPreset.LAVA)
        }
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, -t * 75f, scale, 0f, 1.44f, backShift - 0.22f, 0.78f, 0.78f, 0.78f, rotX = 75f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.72f + castGlow, mat = MaterialPreset.METAL_GOLD)
    }
}
