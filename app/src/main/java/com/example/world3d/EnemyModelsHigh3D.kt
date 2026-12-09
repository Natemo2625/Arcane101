package com.example.world3d

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object EnemyModelsHigh3D {

    fun drawMarshBanshee(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.35f + floatBob * 1.3f
        val wingSwish = sin(t * 7f) * 22f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f + y, backShift, 0.36f, 0.94f, 0.36f, r = 0.18f, g = 0.42f, b = 0.38f, a = 0.88f, emissive = 0.25f + hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.34f + y, backShift, 0.20f, 0.24f, 0.20f, r = 0.52f, g = 0.82f, b = 0.72f, emissive = 0.35f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.37f + y, backShift + 0.18f, 0.038f, 0.038f, 0.03f, r = 0.4f, g = 1.0f, b = 0.65f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val bansheeSweep = 16f + wingSwish
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.12f, pivotY = 1.12f + y, pivotZ = backShift - 0.06f,
                jointRotY = if (s < 0f) 180f - bansheeSweep else bansheeSweep, jointRotZ = 22f,
                sx = 0.55f, sy = 0.40f, sz = 0.18f,
                r = 0.26f, g = 0.72f, b = 0.58f, a = 0.76f, emissive = 0.45f + castGlow, mat = MaterialPreset.SILK_ROBE
            )
        }
    }

    fun drawDreadLich(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.8f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.58f + y, backShift, 0.44f, 0.94f, 0.42f, r = 0.16f, g = 0.14f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.24f + y, backShift, 0.24f, 0.58f, 0.22f, r = 0.26f, g = 0.16f, b = 0.38f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.capeMesh, x, 0f, z, yaw, scale, 0f, 1.05f + y, backShift - 0.18f, 0.58f, 0.98f, 0.50f, r = 0.14f, g = 0.10f, b = 0.22f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift, 0.21f, 0.25f, 0.21f, r = 0.88f, g = 0.86f, b = 0.78f, mat = MaterialPreset.SCALES_BONE)
        val lichArmAngle = -38f - castPose * 52f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.16f, 1.98f + y, backShift, 0.068f, 0.34f, 0.068f, rotZ = s * 20f, r = 0.86f, g = 0.84f, b = 0.74f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.74f + y, backShift + 0.19f, 0.038f, 0.038f, 0.03f, r = 0.82f, g = 0.30f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = lichArmAngle, offsetY = -0.26f,
                sx = 0.074f, sy = 0.50f, sz = 0.074f, r = 0.86f, g = 0.84f, b = 0.74f, emissive = castGlow, mat = MaterialPreset.SCALES_BONE
            )
        }
        val lichArmRad = Math.toRadians(lichArmAngle.toDouble())
        val lichHandY = 1.38f + y - cos(lichArmRad).toFloat() * 0.48f
        val lichHandZ = backShift - sin(lichArmRad).toFloat() * 0.48f
        val lichStaffTilt = 16f - castPose * 32f
        val lichStaffRad = Math.toRadians(lichStaffTilt.toDouble())
        ctx.drawLocalPivoted(
            ctx.columnMesh, x, 0f, z, yaw, scale,
            pivotX = 0.30f, pivotY = lichHandY, pivotZ = lichHandZ,
            jointRotX = lichStaffTilt, offsetY = 0.44f,
            sx = 0.04f, sy = 1.56f, sz = 0.04f, r = 0.30f, g = 0.24f, b = 0.34f, mat = MaterialPreset.METAL_STEEL
        )
        val lichTipY = lichHandY + cos(lichStaffRad).toFloat() * 1.18f
        val lichTipZ = lichHandZ + sin(lichStaffRad).toFloat() * 1.18f
        ctx.drawLocalPivoted(
            ctx.bladeMesh, x, 0f, z, yaw, scale,
            pivotX = 0.30f, pivotY = lichTipY, pivotZ = lichTipZ,
            jointRotX = lichStaffTilt, offsetY = 0.24f,
            jointRotZ = 82f, sx = 0.10f, sy = 0.56f, sz = 0.08f,
            r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.80f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
        )
    }

    fun drawTempestSerpent(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val coil = sin(t * 4.8f)
        for (i in 0..3) {
            val segY = 0.32f + i * 0.32f
            val segX = sin(t * 4.8f + i * 1.1f) * 0.14f
            val segZ = backShift - (3 - i) * 0.14f
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, segX, segY, segZ, 0.26f - i * 0.02f, 0.24f, 0.28f, r = 0.18f, g = 0.42f, b = 0.82f, emissive = 0.25f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        }
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, coil * 0.06f, 1.58f, backShift + 0.14f, 0.24f, 0.24f, 0.34f, r = 0.24f, g = 0.56f, b = 0.94f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.62f, backShift + 0.42f, 0.042f, 0.042f, 0.03f, r = 1.0f, g = 0.88f, b = 0.25f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 1.56f, pivotZ = backShift + 0.06f,
                jointRotY = if (s < 0f) 180f - 16f else 16f,
                jointRotZ = 16f + sin(t * 7f) * 18f,
                sx = 0.40f, sy = 0.28f, sz = 0.16f,
                r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.65f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    fun drawStormLeviathan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        drawTempestSerpent(ctx, x, z, yaw, t, scale * 1.15f, backShift, hitGlow, castGlow)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 115f, scale, 0f, 1.44f + floatBob, backShift, 0.72f, 0.72f, 0.72f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.18f, 1.98f, backShift + 0.12f, 0.085f, 0.44f, 0.085f, rotZ = s * 16f, r = 1.0f, g = 0.85f, b = 0.24f, emissive = 0.78f, mat = MaterialPreset.METAL_GOLD)
        }
    }

    fun drawEclipseWeaver(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.60f + y, backShift, 0.42f, 0.94f, 0.38f, r = 0.26f, g = 0.12f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.24f + y, backShift, 0.23f, 0.56f, 0.21f, r = 0.88f, g = 0.32f, b = 0.14f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift, 0.20f, 0.23f, 0.20f, r = 0.95f, g = 0.76f, b = 0.56f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, -t * 95f, scale, 0f, 1.48f + y, backShift - 0.18f, 0.58f, 0.58f, 0.58f, rotX = 90f, r = 1.0f, g = 0.48f, b = 0.14f, emissive = 0.72f + castGlow, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.74f + y, backShift + 0.18f, 0.038f, 0.038f, 0.03f, r = 1.0f, g = 0.52f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 52f, offsetY = -0.25f,
                sx = 0.078f, sy = 0.48f, sz = 0.078f, r = 0.92f, g = 0.38f, b = 0.14f, mat = MaterialPreset.SILK_ROBE
            )
        }
    }

    fun drawCelestialTitan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 2.5f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 0.70f, pivotZ = backShift,
                jointRotX = s * walk * 12f, offsetY = -0.35f,
                sx = 0.16f, sy = 0.70f, sz = 0.16f, r = 0.34f, g = 0.30f, b = 0.68f, mat = MaterialPreset.METAL_STEEL
            )
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.50f, 1.62f, backShift, 0.26f, 0.26f, 0.26f, r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.50f, pivotY = 1.56f, pivotZ = backShift,
                jointRotX = -20f - castPose * 55f, offsetY = -0.42f,
                sx = 0.14f, sy = 0.84f, sz = 0.14f, r = 0.42f, g = 0.36f, b = 0.78f, emissive = 0.25f + castGlow, mat = MaterialPreset.METAL_STEEL
            )
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.24f, backShift, 0.44f, 0.86f, 0.32f, r = 0.32f, g = 0.28f, b = 0.66f, emissive = 0.22f + hitGlow, mat = MaterialPreset.METAL_STEEL)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 70f, scale, 0f, 1.30f, backShift + 0.26f, 0.16f, 0.24f, 0.08f, r = 1.0f, g = 0.86f, b = 0.28f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.84f, backShift, 0.25f, 0.28f, 0.25f, r = 0.94f, g = 0.84f, b = 0.34f, emissive = 0.42f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 85f, scale, 0f, 1.45f, backShift - 0.28f, 0.92f, 0.92f, 0.92f, rotX = 90f, r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
    }

    fun drawAlleyTrickster(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val bounce = abs(sin(t * 5.2f)) * 0.08f
        val walk = sin(t * 5.2f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.11f, pivotY = 0.48f + bounce, pivotZ = backShift,
                jointRotX = s * walk * 22f, offsetY = -0.24f,
                sx = 0.078f, sy = 0.48f, sz = 0.078f, r = 0.32f, g = 0.22f, b = 0.18f, mat = MaterialPreset.LEATHER
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 1.06f + bounce, pivotZ = backShift,
                jointRotX = -35f - castPose * 55f, jointRotZ = s * 16f,
                offsetY = -0.20f, sx = 0.068f, sy = 0.40f, sz = 0.068f,
                r = 0.72f, g = 0.48f, b = 0.18f, emissive = castGlow, mat = MaterialPreset.CLOTH
            )
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.19f, 1.42f + bounce, backShift, 0.06f, 0.22f, 0.06f, rotZ = s * 62f, r = 0.56f, g = 0.68f, b = 0.32f, mat = MaterialPreset.SKIN)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, 1.40f + bounce, backShift + 0.17f, 0.036f, 0.036f, 0.024f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.72f + bounce, backShift, 0.32f, 0.62f, 0.28f, r = 0.62f, g = 0.40f, b = 0.14f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.38f + bounce, backShift, 0.18f, 0.20f, 0.18f, r = 0.54f, g = 0.66f, b = 0.30f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, 0f, 1.62f + bounce, backShift - 0.02f, 0.14f, 0.34f, 0.14f, rotX = -18f - hitRecoil * 12f, r = 0.84f, g = 0.56f, b = 0.16f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.76f + bounce, backShift - 0.12f, 0.06f, 0.06f, 0.06f, r = 1.0f, g = 0.85f, b = 0.25f, emissive = 0.55f, mat = MaterialPreset.METAL_GOLD)
    }

    fun drawMeadowSpriggan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.8f) * 8f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.11f, pivotY = 0.52f, pivotZ = backShift,
                jointRotX = s * sin(t * 4f) * 14f, offsetY = -0.26f,
                sx = 0.080f, sy = 0.52f, sz = 0.080f, r = 0.36f, g = 0.25f, b = 0.14f, mat = MaterialPreset.WOOD_BARK
            )
            val sprigganSweep = 14f + sin(t * 6f) * 16f
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.12f, pivotY = 1.18f, pivotZ = backShift - 0.10f,
                jointRotY = if (s < 0f) 180f - sprigganSweep else sprigganSweep, jointRotZ = 22f,
                sx = 0.44f, sy = 0.26f, sz = 0.16f,
                r = 0.24f, g = 0.84f, b = 0.42f, emissive = 0.28f + castGlow, mat = MaterialPreset.FOLIAGE
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.24f, pivotZ = backShift,
                jointRotX = -32f - castPose * 52f, offsetY = -0.22f,
                sx = 0.062f, sy = 0.44f, sz = 0.062f, r = 0.40f, g = 0.28f, b = 0.15f, mat = MaterialPreset.WOOD_BARK
            )
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, 1.54f, backShift + 0.16f, 0.036f, 0.036f, 0.024f, r = 0.50f, g = 1.0f, b = 0.40f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        ctx.drawLocal(ctx.trunkMesh, x, 0f, z, yaw, scale, 0f, 0.96f, backShift, 0.19f, 0.72f, 0.18f, r = 0.34f, g = 0.24f, b = 0.14f, emissive = hitGlow, mat = MaterialPreset.WOOD_BARK)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.52f, backShift, 0.18f, 0.22f, 0.18f, r = 0.48f, g = 0.78f, b = 0.38f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw + sway, scale, 0f, 1.78f, backShift, 0.28f, 0.24f, 0.28f, r = 0.95f, g = 0.48f, b = 0.68f, emissive = 0.35f, mat = MaterialPreset.FOLIAGE)
    }

    fun drawStormSprite(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.96f + floatBob * 1.4f
        val wingFlap = sin(t * 16f) * 32f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, y - 0.16f, backShift, 0.24f, 0.68f, 0.24f, rotX = 180f, r = 0.26f, g = 0.22f, b = 0.76f, emissive = 0.45f + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, y + 0.34f, backShift, 0.18f, 0.20f, 0.18f, r = 0.56f, g = 0.72f, b = 1.0f, emissive = 0.35f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 140f, scale, 0f, y + 0.18f, backShift, 0.44f, 0.44f, 0.44f, rotX = 32f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.85f + castGlow, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, y + 0.36f, backShift + 0.15f, 0.036f, 0.036f, 0.024f, r = 1.0f, g = 0.94f, b = 0.35f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val spriteSweep = 14f + wingFlap
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.08f, pivotY = y + 0.20f, pivotZ = backShift - 0.06f,
                jointRotY = if (s < 0f) 180f - spriteSweep else spriteSweep, jointRotZ = 18f,
                sx = 0.52f, sy = 0.26f, sz = 0.16f,
                r = 0.48f, g = 0.92f, b = 1.0f, a = 0.86f, emissive = 0.75f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    fun drawEmberElemental(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.55f + floatBob
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.40f, 0.88f, 0.40f, rotX = 180f, r = 0.94f, g = 0.32f, b = 0.08f, emissive = 0.75f + hitGlow, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, y + 0.62f, backShift, 0.48f, 0.52f, 0.36f, r = 0.26f, g = 0.12f, b = 0.10f, emissive = 0.25f, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 80f, scale, 0f, y + 0.66f, backShift + 0.19f, 0.14f, 0.22f, 0.08f, r = 1.0f, g = 0.74f, b = 0.16f, emissive = 0.95f, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, y + 1.12f, backShift, 0.21f, 0.24f, 0.21f, r = 1.0f, g = 0.46f, b = 0.10f, emissive = 0.85f, mat = MaterialPreset.LAVA)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, y + 1.14f, backShift + 0.19f, 0.04f, 0.04f, 0.03f, r = 1.0f, g = 0.96f, b = 0.45f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.32f, pivotY = y + 0.78f, pivotZ = backShift,
                jointRotX = -32f - castPose * 54f, jointRotZ = s * 14f,
                offsetY = -0.26f, sx = 0.16f, sy = 0.52f, sz = 0.16f,
                r = 0.96f, g = 0.38f, b = 0.10f, emissive = 0.75f + castGlow, mat = MaterialPreset.LAVA
            )
        }
    }

    fun drawIceWisp(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 1.12f + floatBob * 1.4f
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 60f, scale, 0f, y, backShift, 0.38f, 0.68f, 0.38f, r = 0.56f, g = 0.92f, b = 1.0f, a = 0.92f, emissive = 0.68f + hitGlow, mat = MaterialPreset.ICE_CRYSTAL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, -t * 95f, scale, 0f, y, backShift, 0.64f, 0.64f, 0.64f, rotX = 68f, r = 0.84f, g = 0.98f, b = 1.0f, emissive = 0.72f + castGlow, mat = MaterialPreset.ICE_CRYSTAL)
        for (i in 0..3) {
            val ang = Math.toRadians((t * 95f + i * 90f).toDouble())
            val sx = (cos(ang) * 0.52f).toFloat()
            val sz = (sin(ang) * 0.52f).toFloat() + backShift
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, sx, y - 0.12f, sz, 0.10f, 0.30f, 0.10f, r = 0.38f, g = 0.84f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, y + 0.08f, backShift + 0.24f, 0.04f, 0.04f, 0.03f, r = 0.92f, g = 1.0f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    fun drawVoidAcolyte(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.7f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f + y, backShift, 0.38f, 0.88f, 0.38f, r = 0.16f, g = 0.12f, b = 0.34f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.22f + y, backShift, 0.23f, 0.56f, 0.21f, r = 0.24f, g = 0.18f, b = 0.48f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.74f + y, backShift, 0.31f, 0.48f, 0.32f, r = 0.14f, g = 0.10f, b = 0.30f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift + 0.06f, 0.15f, 0.17f, 0.15f, r = 0.06f, g = 0.04f, b = 0.12f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 75f, scale, 0f, 1.38f + y, backShift - 0.18f, 0.54f, 0.54f, 0.54f, rotX = 90f, r = 0.58f, g = 0.32f, b = 0.98f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.055f, 1.68f + y, backShift + 0.21f, 0.036f, 0.036f, 0.025f, r = 0.62f, g = 0.92f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.34f + y, pivotZ = backShift,
                jointRotX = -38f - castPose * 52f, offsetY = -0.24f,
                sx = 0.072f, sy = 0.46f, sz = 0.072f, r = 0.26f, g = 0.20f, b = 0.52f, mat = MaterialPreset.SILK_ROBE
            )
        }
    }

    fun drawJungleStalker(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 7.2f)
        val pounce = castPose * 0.25f - hitRecoil * 0.14f
        ctx.drawLocal(ctx.capsuleMesh, x, 0f, z, yaw, scale, 0f, 0.66f, backShift + pounce, 0.24f, 0.92f, 0.24f, rotX = 90f, r = 0.14f, g = 0.48f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.FUR)
        for (i in -1..1) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, 0f, 0.90f, backShift + pounce + i * 0.24f, 0.08f, 0.22f, 0.12f, r = 0.28f, g = 0.86f, b = 0.40f, emissive = 0.25f + castGlow, mat = MaterialPreset.FOLIAGE)
        }
        for (lx in listOf(-0.18f, 0.18f)) {
            for (lz in listOf(-0.34f, 0.34f)) {
                val sw = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * gait * 24f
                ctx.drawLocalPivoted(
                    ctx.capsuleMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.52f, pivotZ = backShift + pounce + lz,
                    jointRotX = sw, offsetY = -0.26f,
                    sx = 0.095f, sy = 0.52f, sz = 0.095f, r = 0.12f, g = 0.40f, b = 0.20f, mat = MaterialPreset.FUR
                )
            }
        }
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 0.86f, backShift + pounce + 0.54f, 0.21f, 0.20f, 0.28f, r = 0.18f, g = 0.56f, b = 0.28f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 0.90f, backShift + pounce + 0.76f, 0.042f, 0.042f, 0.03f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.12f, 1.06f, backShift + pounce + 0.44f, 0.06f, 0.16f, 0.06f, rotZ = s * 16f, r = 0.24f, g = 0.72f, b = 0.34f, mat = MaterialPreset.FOLIAGE)
        }
        ctx.drawLocalPivoted(
            ctx.hornMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.72f, pivotZ = backShift + pounce - 0.46f,
            jointRotY = sin(t * 6.5f) * 26f, jointRotX = -58f,
            offsetY = 0.28f, sx = 0.07f, sy = 0.58f, sz = 0.07f, r = 0.20f, g = 0.68f, b = 0.30f, mat = MaterialPreset.FOLIAGE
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
            ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, s * 0.46f, 1.54f, backShift, 0.26f, 0.26f, 0.26f, rotZ = s * 12f, r = 0.88f, g = 0.70f, b = 0.32f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = 1.46f, pivotZ = backShift,
                jointRotX = -18f - castPose * 52f, offsetY = -0.38f,
                sx = 0.22f, sy = 0.76f, sz = 0.22f, r = 0.78f, g = 0.62f, b = 0.34f, mat = MaterialPreset.STONE
            )
        }
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.72f, 0.82f, 0.48f, r = 0.80f, g = 0.64f, b = 0.36f, emissive = hitGlow, mat = MaterialPreset.STONE)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 65f, scale, 0f, 1.24f, backShift + 0.25f, 0.14f, 0.22f, 0.06f, r = 0.24f, g = 0.90f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift, 0.32f, 0.32f, 0.32f, r = 0.84f, g = 0.68f, b = 0.38f, mat = MaterialPreset.STONE)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 2.00f, backShift, 0.36f, 0.26f, 0.36f, r = 0.94f, g = 0.76f, b = 0.22f, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, 1.74f, backShift + 0.17f, 0.04f, 0.04f, 0.03f, r = 0.28f, g = 0.96f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    fun drawSteamSentinel(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 3.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.17f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * walk * 16f, offsetY = -0.33f,
                sx = 0.13f, sy = 0.66f, sz = 0.13f, r = 0.44f, g = 0.36f, b = 0.26f, mat = MaterialPreset.METAL_BRASS
            )
            ctx.drawLocalPivoted(
                ctx.columnMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.38f, pivotY = 1.38f, pivotZ = backShift,
                jointRotX = -42f - castPose * 46f, offsetY = -0.28f,
                sx = 0.12f, sy = 0.60f, sz = 0.12f, r = 0.74f, g = 0.56f, b = 0.24f, emissive = castGlow * 0.6f, mat = MaterialPreset.METAL_BRASS
            )
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.32f, 0.70f, 0.24f, r = 0.54f, g = 0.42f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift + 0.19f, 0.14f, 0.14f, 0.10f, r = 1.0f, g = 0.56f, b = 0.14f, emissive = 0.90f, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.68f, backShift, 0.22f, 0.26f, 0.22f, r = 0.68f, g = 0.52f, b = 0.26f, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.70f, backShift + 0.19f, 0.20f, 0.06f, 0.04f, r = 0.38f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.columnMesh, x, 0f, z, yaw, scale, 0f, 1.62f, backShift - 0.20f, 0.09f, 0.48f, 0.09f, r = 0.34f, g = 0.28f, b = 0.24f, mat = MaterialPreset.METAL_STEEL)
    }

    fun drawBogReaper(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.18f + floatBob * 1.1f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.58f + y, backShift, 0.40f, 0.96f, 0.38f, r = 0.14f, g = 0.24f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.24f + y, backShift, 0.22f, 0.56f, 0.20f, r = 0.18f, g = 0.32f, b = 0.28f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.74f + y, backShift - 0.02f, 0.28f, 0.48f, 0.28f, r = 0.12f, g = 0.20f, b = 0.18f, mat = MaterialPreset.CLOTH)
        val reaperArmAngle = -38f - castPose * 50f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, 1.64f + y, backShift + 0.16f, 0.038f, 0.038f, 0.026f, r = 0.45f, g = 1.0f, b = 0.60f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.36f + y, pivotZ = backShift,
                jointRotX = reaperArmAngle, offsetY = -0.24f,
                sx = 0.068f, sy = 0.46f, sz = 0.068f, r = 0.82f, g = 0.80f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
        }
        val reaperArmRad = Math.toRadians(reaperArmAngle.toDouble())
        val reaperHandY = 1.36f + y - cos(reaperArmRad).toFloat() * 0.44f
        val reaperHandZ = backShift - sin(reaperArmRad).toFloat() * 0.44f
        val reaperStaffTilt = 16f - castPose * 34f
        val reaperStaffRad = Math.toRadians(reaperStaffTilt.toDouble())
        ctx.drawLocalPivoted(
            ctx.columnMesh, x, 0f, z, yaw, scale,
            pivotX = 0.28f, pivotY = reaperHandY, pivotZ = reaperHandZ,
            jointRotX = reaperStaffTilt, offsetY = 0.42f,
            sx = 0.04f, sy = 1.48f, sz = 0.04f, r = 0.26f, g = 0.42f, b = 0.36f, emissive = 0.25f + castGlow, mat = MaterialPreset.WOOD_BARK
        )
        val reaperTipY = reaperHandY + cos(reaperStaffRad).toFloat() * 1.12f
        val reaperTipZ = reaperHandZ + sin(reaperStaffRad).toFloat() * 1.12f
        ctx.drawLocalPivoted(
            ctx.bladeMesh, x, 0f, z, yaw, scale,
            pivotX = 0.28f, pivotY = reaperTipY, pivotZ = reaperTipZ,
            jointRotX = reaperStaffTilt, offsetY = 0.24f,
            jointRotZ = 82f, sx = 0.09f, sy = 0.58f, sz = 0.06f,
            r = 0.45f, g = 1.0f, b = 0.65f, emissive = 0.78f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
        )
    }

    fun drawReefKrakeling(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.25f + floatBob
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift, 0.32f, 0.42f, 0.34f, r = 0.20f, g = 0.46f, b = 0.88f, emissive = 0.22f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift - 0.06f, 0.22f, 0.42f, 0.24f, rotX = -22f, r = 0.26f, g = 0.58f, b = 0.96f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.11f, 1.24f + y, backShift + 0.29f, 0.048f, 0.048f, 0.03f, r = 1.0f, g = 0.88f, b = 0.22f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotY = if (s < 0f) 180f - 16f else 16f,
                jointRotZ = 20f + sin(t * 7f) * 16f,
                sx = 0.40f, sy = 0.26f, sz = 0.16f, r = 0.35f, g = 0.88f, b = 1.0f, emissive = 0.58f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        for (i in 0..3) {
            val ang = (i - 1.5f) * 34f
            val wave = sin(t * 5.2f + i) * 20f
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = (i - 1.5f) * 0.12f, pivotY = 0.86f + y, pivotZ = backShift,
                jointRotY = ang, jointRotX = -14f + wave - castPose * 32f,
                offsetY = -0.34f, sx = 0.078f, sy = 0.68f, sz = 0.078f,
                r = 0.22f, g = 0.52f, b = 0.92f, mat = MaterialPreset.SCALES_BONE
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
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * walk * 14f, offsetY = -0.33f,
                sx = 0.15f, sy = 0.66f, sz = 0.15f, r = 0.28f, g = 0.26f, b = 0.58f, mat = MaterialPreset.METAL_STEEL
            )
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, s * 0.48f, 1.60f, backShift, 0.20f, 0.32f, 0.20f, rotZ = s * 22f, r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = 1.50f, pivotZ = backShift,
                jointRotX = -22f - castPose * 52f, offsetY = -0.40f,
                sx = 0.13f, sy = 0.80f, sz = 0.13f, r = 0.36f, g = 0.32f, b = 0.72f, emissive = 0.22f + castGlow, mat = MaterialPreset.METAL_STEEL
            )
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.20f, backShift, 0.42f, 0.82f, 0.30f, r = 0.26f, g = 0.24f, b = 0.54f, emissive = hitGlow, mat = MaterialPreset.METAL_STEEL)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 90f, scale, 0f, 1.24f, backShift + 0.24f, 0.16f, 0.24f, 0.08f, r = 0.50f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.78f, backShift, 0.28f, 0.38f, 0.28f, r = 0.42f, g = 0.76f, b = 1.0f, emissive = 0.62f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, -t * 75f, scale, 0f, 1.44f, backShift - 0.22f, 0.78f, 0.78f, 0.78f, rotX = 75f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.72f + castGlow, mat = MaterialPreset.METAL_GOLD)
    }
}
