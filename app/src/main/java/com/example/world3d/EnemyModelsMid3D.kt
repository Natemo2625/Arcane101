package com.example.world3d

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Reworked mid-realm enemies & bosses with cohesive sculpted anatomy matching each enemy's exact name.
 */
object EnemyModelsMid3D {

    fun drawThornyDryad(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.2f) * 4f
        // Rooted bark base + verdant leafy tunic + graceful forest-dryad head + antler branches
        ctx.drawLocal(ctx.trunkMesh, x, 0f, z, yaw, scale, 0f, 0.46f, backShift, 0.24f, 0.90f, 0.24f, r = 0.32f, g = 0.24f, b = 0.14f, emissive = hitGlow, mat = MaterialPreset.WOOD_BARK)
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.78f, backShift, 0.24f, 0.56f, 0.22f, r = 0.16f, g = 0.54f, b = 0.26f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.76f, backShift, 0.21f, 0.52f, 0.18f, r = 0.18f, g = 0.64f, b = 0.32f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.50f, backShift, 0.18f, 0.20f, 0.18f, r = 0.66f, g = 0.88f, b = 0.60f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw, scale, 0f, 1.76f, backShift - 0.04f, 0.32f, 0.24f, 0.30f, r = 0.16f, g = 0.66f, b = 0.30f, mat = MaterialPreset.FOLIAGE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.056f, 1.52f, backShift + 0.15f, 0.025f, 0.018f, 0.014f, r = 0.42f, g = 1.0f, b = 0.50f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.13f, 1.78f, backShift, 0.044f, 0.36f, 0.044f, rotZ = -s * 28f + sway, r = 0.38f, g = 0.26f, b = 0.14f, mat = MaterialPreset.WOOD_BARK)
            val armA = -32f - castPose * 52f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 1.24f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 14f,
                sx = 0.062f, sy = 0.25f, sz = 0.062f, r = 0.20f, g = 0.66f, b = 0.34f, emissive = castGlow, mat = MaterialPreset.FOLIAGE
            )
            val rad = Math.toRadians(armA.toDouble())
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.25f, pivotY = 1.24f - cos(rad).toFloat() * 0.25f, pivotZ = backShift - sin(rad).toFloat() * 0.25f,
                jointRotX = armA - 16f, sx = 0.058f, sy = 0.24f, sz = 0.058f, r = 0.36f, g = 0.26f, b = 0.16f, mat = MaterialPreset.WOOD_BARK
            )
        }
    }

    fun drawMossbackGolem(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        // Ancient rock colossus with living trees & moss canopies growing from rocky shoulders
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.animalLegMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 0.72f, pivotZ = backShift,
                jointRotX = s * walk * 14f, sx = 0.16f, sy = 0.72f, sz = 0.16f,
                r = 0.34f, g = 0.42f, b = 0.30f, mat = MaterialPreset.STONE
            )
            ctx.drawLocal(ctx.trunkMesh, x, 0f, z, yaw, scale, s * 0.44f, 1.56f, backShift - 0.06f, 0.08f, 0.32f, 0.08f, rotZ = -s * 20f, r = 0.32f, g = 0.24f, b = 0.14f, mat = MaterialPreset.WOOD_BARK)
            ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw, scale, s * 0.48f, 1.72f, backShift - 0.06f, 0.34f, 0.26f, 0.34f, r = 0.16f, g = 0.60f, b = 0.28f, mat = MaterialPreset.FOLIAGE)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.48f, pivotY = 1.48f, pivotZ = backShift,
                jointRotX = -20f - castPose * 48f, offsetY = -0.38f,
                sx = 0.26f, sy = 0.78f, sz = 0.26f, r = 0.38f, g = 0.46f, b = 0.34f, mat = MaterialPreset.STONE
            )
        }
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.74f, 0.84f, 0.50f, r = 0.36f, g = 0.44f, b = 0.32f, emissive = hitGlow, mat = MaterialPreset.STONE, secR = 0.16f, secG = 0.52f, secB = 0.24f)
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.74f, backShift + 0.10f, 0.28f, 0.26f, 0.28f, r = 0.42f, g = 0.52f, b = 0.38f, mat = MaterialPreset.STONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.75f, backShift + 0.31f, 0.036f, 0.026f, 0.020f, r = 0.35f, g = 1.0f, b = 0.45f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    fun drawDuneSphinx(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 4.5f)
        // Winged Lion Sphinx with royal pharaoh nemes headdress and noble sculpted human visage
        ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0f, z, yaw, scale, 0f, 0.68f, backShift, 0.76f, 0.70f, 0.66f, r = 0.84f, g = 0.66f, b = 0.34f, emissive = hitGlow, mat = MaterialPreset.FUR, secR = 0.96f, secG = 0.82f, secB = 0.48f)
        for (lx in listOf(-0.20f, 0.20f)) {
            for (lz in listOf(-0.36f, 0.36f)) {
                ctx.drawLocalPivoted(
                    ctx.animalLegMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.58f, pivotZ = backShift + lz,
                    jointRotX = (if (lz > 0f) 1f else -1f) * gait * 15f,
                    sx = 0.105f, sy = 0.58f, sz = 0.105f, r = 0.80f, g = 0.62f, b = 0.32f, mat = MaterialPreset.FUR
                )
            }
        }
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift + 0.52f, 0.21f, 0.23f, 0.21f, rotX = -castPose * 10f, r = 0.86f, g = 0.70f, b = 0.40f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.pharaohNemesMesh, x, 0f, z, yaw, scale, 0f, 1.22f, backShift + 0.52f, 0.24f, 0.23f, 0.24f, r = 0.96f, g = 0.78f, b = 0.24f, mat = MaterialPreset.METAL_GOLD, secR = 0.16f, secG = 0.36f, secB = 0.72f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.064f, 1.20f, backShift + 0.695f, 0.028f, 0.020f, 0.016f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.92f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.94f, pivotZ = backShift + 0.04f,
                jointRotY = if (s < 0f) 180f - 18f else 18f,
                jointRotZ = 24f + sin(t * 5f) * 14f,
                sx = 0.76f, sy = 0.42f, sz = 0.18f,
                r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.35f + castGlow, mat = MaterialPreset.METAL_GOLD
            )
        }
        ctx.drawLocalPivoted(
            ctx.tentacleMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.78f, pivotZ = backShift - 0.54f,
            jointRotY = 180f + sin(t * 5f) * 20f, jointRotX = -125f,
            sx = 0.24f, sy = 0.52f, sz = 0.24f, r = 0.82f, g = 0.64f, b = 0.32f, mat = MaterialPreset.FUR
        )
    }

    fun drawSunscarabLord(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        val wingBeat = sin(t * 10f) * 22f
        // Armored Beetle Pharaoh: iridescent lapis-gold Scarab Carapace thorax, beetle mandibles, Pharaoh Nemes + solar disc, dual khopesh blades
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.76f + y, backShift, 0.28f, 0.62f, 0.24f, r = 0.18f, g = 0.34f, b = 0.66f, emissive = hitGlow, mat = MaterialPreset.METAL_GOLD, secR = 0.96f, secG = 0.78f, secB = 0.24f)
        ctx.drawLocal(ctx.scarabShellMesh, x, 0f, z, yaw, scale, 0f, 1.16f + y, backShift, 0.44f, 0.62f, 0.42f, r = 0.90f, g = 0.70f, b = 0.20f, emissive = 0.28f + hitGlow, mat = MaterialPreset.METAL_GOLD, secR = 0.18f, secG = 0.42f, secB = 0.84f)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift + 0.30f, 0.14f, 0.22f, 0.06f, r = 1.0f, g = 0.92f, b = 0.32f, emissive = 0.90f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.owlHeadMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift + 0.08f, 0.20f, 0.22f, 0.22f, r = 0.16f, g = 0.36f, b = 0.68f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.pharaohNemesMesh, x, 0f, z, yaw, scale, 0f, 1.68f + y, backShift + 0.06f, 0.22f, 0.22f, 0.22f, r = 0.96f, g = 0.78f, b = 0.22f, mat = MaterialPreset.METAL_GOLD, secR = 0.16f, secG = 0.38f, secB = 0.74f)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, 0f, 1.98f + y, backShift + 0.06f, 0.32f, 0.32f, 0.32f, rotX = 85f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.82f, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.075f, 1.68f + y, backShift + 0.26f, 0.032f, 0.024f, 0.018f, r = 1.0f, g = 0.92f, b = 0.24f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            // Beetle mandibles
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.10f, 1.54f + y, backShift + 0.24f, 0.040f, 0.18f, 0.040f, rotX = 52f, rotZ = s * 28f, r = 0.96f, g = 0.78f, b = 0.22f, mat = MaterialPreset.METAL_GOLD)
            val sweep = 18f + wingBeat
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.28f + y, pivotZ = backShift - 0.18f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 20f,
                sx = 0.82f, sy = 0.42f, sz = 0.18f,
                r = 0.98f, g = 0.80f, b = 0.24f, a = 0.88f, emissive = 0.48f + castGlow, mat = MaterialPreset.METAL_GOLD
            )
            val armA = -42f - castPose * 46f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.34f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 14f,
                sx = 0.088f, sy = 0.28f, sz = 0.088f, r = 0.88f, g = 0.68f, b = 0.20f, mat = MaterialPreset.METAL_GOLD
            )
            val rad = Math.toRadians(armA.toDouble())
            val haY = 1.32f + y - cos(rad).toFloat() * 0.32f
            val haZ = backShift - sin(rad).toFloat() * 0.32f
            ctx.drawLocalPivoted(
                ctx.bladeMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.38f, pivotY = haY, pivotZ = haZ,
                jointRotX = armA + 74f, jointRotZ = -s * 16f, offsetY = 0.32f,
                sx = 0.055f, sy = 0.68f, sz = 0.10f, r = 1.0f, g = 0.84f, b = 0.26f, emissive = 0.42f + castGlow, mat = MaterialPreset.METAL_GOLD
            )
        }
    }

    fun drawBrassAutomaton(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 4f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = 0.74f, pivotZ = backShift,
                jointRotX = s * walk * 16f, sx = 0.092f, sy = 0.36f, sz = 0.092f,
                r = 0.56f, g = 0.42f, b = 0.20f, mat = MaterialPreset.METAL_BRASS
            )
            val rad = Math.toRadians((s * walk * 16f).toDouble())
            val ky = 0.74f - cos(rad).toFloat() * 0.36f
            val kz = backShift - sin(rad).toFloat() * 0.36f
            ctx.drawLocalPivoted(
                ctx.humanShinBootMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = ky, pivotZ = kz,
                jointRotX = s * walk * 16f, sx = 0.096f, sy = 0.36f, sz = 0.096f,
                r = 0.68f, g = 0.50f, b = 0.22f, mat = MaterialPreset.METAL_BRASS
            )
            ctx.drawLocalPivoted(
                ctx.humanBootFootMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = (ky - 0.36f).coerceAtLeast(0.06f), pivotZ = kz,
                sx = 0.14f, sy = 0.11f, sz = 0.18f, r = 0.48f, g = 0.36f, b = 0.18f, mat = MaterialPreset.METAL_BRASS
            )
            val armA = -24f - castPose * 48f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.32f, pivotY = 1.32f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 10f,
                sx = 0.092f, sy = 0.28f, sz = 0.092f, r = 0.74f, g = 0.56f, b = 0.26f, mat = MaterialPreset.METAL_BRASS
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.35f, pivotY = 1.06f, pivotZ = backShift + 0.10f,
                jointRotX = armA - 18f, sx = 0.095f, sy = 0.28f, sz = 0.095f,
                r = 0.62f, g = 0.46f, b = 0.22f, mat = MaterialPreset.METAL_BRASS
            )
        }
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.76f, backShift, 0.31f, 0.64f, 0.24f, r = 0.68f, g = 0.50f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, yaw, scale, 0f, 1.14f, backShift + 0.20f, 0.20f, 0.20f, 0.20f, rotX = 90f, rotY = t * 90f, r = 1.0f, g = 0.82f, b = 0.26f, emissive = 0.42f + castGlow, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, t * 80f, scale, 0f, 1.18f, backShift - 0.26f, 0.46f, 0.46f, 0.46f, rotX = 90f, r = 0.94f, g = 0.74f, b = 0.26f, emissive = 0.30f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.62f, backShift, 0.19f, 0.28f, 0.19f, r = 0.76f, g = 0.58f, b = 0.28f, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, 0f, 1.64f, backShift + 0.18f, 0.068f, 0.044f, 0.032f, r = 0.38f, g = 0.92f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
    }

    fun drawClockworkOverlord(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        // Distinct Grand Commander of Clockwork: armored trench coat, dual boiler chest, crown halo, twin smokestacks, and Chronos Hammer
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanThighMesh, x, 0f, z, yaw, scale, s * 0.16f, 0.78f, backShift, 0.11f, 0.38f, 0.11f, r = 0.42f, g = 0.32f, b = 0.18f, mat = MaterialPreset.METAL_BRASS)
            ctx.drawLocal(ctx.humanShinBootMesh, x, 0f, z, yaw, scale, s * 0.16f, 0.40f, backShift, 0.115f, 0.38f, 0.115f, r = 0.78f, g = 0.60f, b = 0.24f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.humanBootFootMesh, x, 0f, z, yaw, scale, s * 0.16f, 0.06f, backShift, 0.16f, 0.12f, 0.20f, r = 0.42f, g = 0.30f, b = 0.16f, mat = MaterialPreset.METAL_BRASS)
            // Twin brass turbine shoulder pauldrons & back smokestacks
            ctx.drawLocal(ctx.gearMesh, x, 0f, z, yaw, scale, s * 0.38f, 1.54f, backShift, 0.26f, 0.26f, 0.26f, rotZ = 90f, rotY = t * 110f, r = 1.0f, g = 0.80f, b = 0.24f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.columnMesh, x, 0f, z, yaw, scale, s * 0.26f, 1.90f, backShift - 0.22f, 0.075f, 0.48f, 0.075f, rotZ = -s * 14f, r = 0.46f, g = 0.38f, b = 0.28f, mat = MaterialPreset.METAL_STEEL)
        }
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.84f, backShift, 0.34f, 0.62f, 0.28f, r = 0.22f, g = 0.28f, b = 0.56f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE, secR = 1.0f, secG = 0.80f, secB = 0.26f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.82f, backShift, 0.36f, 0.72f, 0.26f, r = 0.78f, g = 0.60f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.METAL_GOLD, secR = 0.24f, secG = 0.34f, secB = 0.68f)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.26f, backShift + 0.24f, 0.14f, 0.22f, 0.08f, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.94f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, t * 90f, scale, 0f, 1.78f, backShift - 0.28f, 0.68f, 0.68f, 0.68f, rotX = 90f, r = 1.0f, g = 0.82f, b = 0.24f, emissive = 0.62f + castGlow, mat = MaterialPreset.METAL_GOLD)
        // Winged Commander Helm
        ctx.drawLocal(ctx.owlHeadMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift, 0.21f, 0.22f, 0.21f, r = 0.88f, g = 0.68f, b = 0.24f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift + 0.20f, 0.22f, 0.05f, 0.04f, r = 0.42f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            val armA = if (s > 0f) -46f - castPose * 52f else -24f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.38f, pivotY = 1.44f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 12f,
                sx = 0.10f, sy = 0.32f, sz = 0.10f, r = 0.82f, g = 0.62f, b = 0.24f, mat = MaterialPreset.METAL_GOLD
            )
            val rad = Math.toRadians(armA.toDouble())
            val haY = 1.44f - cos(rad).toFloat() * 0.46f
            val haZ = backShift - sin(rad).toFloat() * 0.46f
            if (s > 0f) {
                // Massive Gearwork Chronos Hammer
                ctx.drawLocalPivoted(
                    ctx.columnMesh, x, 0f, z, yaw, scale,
                    pivotX = 0.42f, pivotY = haY, pivotZ = haZ,
                    jointRotX = armA + 86f, offsetY = 0.36f,
                    sx = 0.048f, sy = 1.38f, sz = 0.048f, r = 0.44f, g = 0.34f, b = 0.20f, mat = MaterialPreset.METAL_BRASS
                )
                ctx.drawLocalPivoted(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    pivotX = 0.42f, pivotY = haY, pivotZ = haZ,
                    jointRotX = armA + 86f, jointRotZ = 90f, offsetY = 0.92f,
                    sx = 0.22f, sy = 0.44f, sz = 0.22f, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.45f + castGlow, mat = MaterialPreset.METAL_GOLD
                )
            }
        }
    }

    fun drawAlleyTrickster(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val bounce = abs(sin(t * 5.2f)) * 0.06f
        val walk = sin(t * 5.2f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.animalLegMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.11f, pivotY = 0.48f + bounce, pivotZ = backShift,
                jointRotX = s * walk * 20f, sx = 0.068f, sy = 0.48f, sz = 0.068f,
                r = 0.32f, g = 0.22f, b = 0.18f, mat = MaterialPreset.LEATHER
            )
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = 1.02f + bounce, pivotZ = backShift,
                jointRotX = -32f - castPose * 52f, jointRotZ = s * 14f,
                sx = 0.060f, sy = 0.28f, sz = 0.060f, r = 0.72f, g = 0.48f, b = 0.18f, emissive = castGlow, mat = MaterialPreset.CLOTH
            )
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.18f, 1.38f + bounce, backShift, 0.042f, 0.18f, 0.042f, rotZ = -s * 68f, r = 0.56f, g = 0.68f, b = 0.32f, mat = MaterialPreset.SKIN)
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.056f, 1.37f + bounce, backShift + 0.155f, 0.025f, 0.018f, 0.014f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.58f + bounce, backShift, 0.20f, 0.38f, 0.18f, r = 0.56f, g = 0.36f, b = 0.12f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.56f + bounce, backShift, 0.19f, 0.50f, 0.16f, r = 0.68f, g = 0.46f, b = 0.16f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.impHeadMesh, x, 0f, z, yaw, scale, 0f, 1.35f + bounce, backShift, 0.175f, 0.185f, 0.175f, r = 0.54f, g = 0.66f, b = 0.30f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.wizardHatMesh, x, 0f, z, yaw, scale, 0f, 1.58f + bounce, backShift - 0.02f, 0.34f, 0.36f, 0.34f, rotX = -hitRecoil * 12f, rotZ = -10f, r = 0.84f, g = 0.56f, b = 0.16f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, 0.26f, 0.82f + bounce, backShift + 0.22f, 0.042f, 0.36f, 0.065f, rotX = 68f, r = 0.86f, g = 0.92f, b = 0.98f, emissive = 0.35f, mat = MaterialPreset.METAL_STEEL)
    }

    fun drawMeadowSpriggan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.8f) * 8f
        ctx.drawLocal(ctx.trunkMesh, x, 0f, z, yaw, scale, 0f, 0.46f, backShift, 0.19f, 0.82f, 0.18f, r = 0.34f, g = 0.24f, b = 0.14f, emissive = hitGlow, mat = MaterialPreset.WOOD_BARK)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.72f, backShift, 0.17f, 0.48f, 0.15f, r = 0.24f, g = 0.64f, b = 0.28f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.impHeadMesh, x, 0f, z, yaw, scale, 0f, 1.44f, backShift, 0.165f, 0.175f, 0.165f, r = 0.48f, g = 0.78f, b = 0.38f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw + sway, scale, 0f, 1.66f, backShift, 0.28f, 0.22f, 0.28f, r = 0.96f, g = 0.52f, b = 0.72f, emissive = 0.38f, mat = MaterialPreset.FOLIAGE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.054f, 1.45f, backShift + 0.15f, 0.024f, 0.018f, 0.014f, r = 0.50f, g = 1.0f, b = 0.40f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val sweep = 14f + sin(t * 6f) * 16f
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.10f, pivotY = 1.14f, pivotZ = backShift - 0.08f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 22f,
                sx = 0.44f, sy = 0.26f, sz = 0.14f, r = 0.24f, g = 0.84f, b = 0.42f, emissive = 0.28f + castGlow, mat = MaterialPreset.FOLIAGE
            )
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.18f, pivotY = 1.16f, pivotZ = backShift,
                jointRotX = -32f - castPose * 52f, sx = 0.052f, sy = 0.32f, sz = 0.052f, r = 0.38f, g = 0.26f, b = 0.15f, mat = MaterialPreset.WOOD_BARK
            )
        }
    }

    fun drawStormSprite(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.48f + floatBob * 1.4f
        val wingFlap = sin(t * 16f) * 30f
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, scale, 0f, y - 0.18f, backShift, 0.28f, 0.64f, 0.28f, rotY = t * 80f, r = 0.26f, g = 0.24f, b = 0.82f, a = 0.90f, emissive = 0.48f + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, y + 0.36f, backShift, 0.14f, 0.32f, 0.12f, r = 0.34f, g = 0.44f, b = 0.94f, emissive = 0.35f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, y + 0.80f, backShift, 0.15f, 0.16f, 0.15f, r = 0.62f, g = 0.78f, b = 1.0f, emissive = 0.35f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hairStyleMeshes[2], x, 0f, z, yaw, scale, 0f, y + 0.80f, backShift, 0.155f, 0.165f, 0.155f, r = 0.32f, g = 0.86f, b = 1.0f, emissive = 0.48f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 140f, scale, 0f, y + 0.64f, backShift, 0.42f, 0.42f, 0.42f, rotX = 32f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.85f + castGlow, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.044f, y + 0.81f, backShift + 0.125f, 0.022f, 0.017f, 0.014f, r = 1.0f, g = 0.94f, b = 0.35f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val sweep = 14f + wingFlap
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.08f, pivotY = y + 0.62f, pivotZ = backShift - 0.06f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 18f,
                sx = 0.52f, sy = 0.28f, sz = 0.14f, r = 0.48f, g = 0.92f, b = 1.0f, a = 0.86f, emissive = 0.78f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    fun drawEmberElemental(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.18f + floatBob
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.48f, 0.88f, 0.48f, rotY = -t * 75f, r = 0.98f, g = 0.36f, b = 0.08f, emissive = 0.82f + hitGlow, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, y + 0.96f, backShift, 0.50f, 0.54f, 0.38f, r = 0.24f, g = 0.12f, b = 0.10f, emissive = 0.32f, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 80f, scale, 0f, y + 0.98f, backShift + 0.20f, 0.14f, 0.22f, 0.08f, r = 1.0f, g = 0.74f, b = 0.16f, emissive = 0.95f, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, y + 1.46f, backShift, 0.19f, 0.20f, 0.19f, r = 1.0f, g = 0.46f, b = 0.10f, emissive = 0.88f, mat = MaterialPreset.LAVA)
        for (i in -1..1) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, i * 0.08f, y + 1.66f, backShift, 0.05f, 0.24f, 0.05f, rotZ = -i * 18f, r = 1.0f, g = 0.78f, b = 0.18f, emissive = 0.92f, mat = MaterialPreset.LAVA)
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.058f, y + 1.48f, backShift + 0.16f, 0.026f, 0.020f, 0.016f, r = 1.0f, g = 0.96f, b = 0.45f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.34f, pivotY = y + 1.12f, pivotZ = backShift,
                jointRotX = -32f - castPose * 54f, jointRotZ = s * 14f, offsetY = -0.24f,
                sx = 0.17f, sy = 0.52f, sz = 0.17f, r = 0.96f, g = 0.38f, b = 0.10f, emissive = 0.78f + castGlow, mat = MaterialPreset.LAVA
            )
        }
    }

    fun drawIceWisp(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.75f + floatBob * 1.4f
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, scale, 0f, y - 0.38f, backShift, 0.30f, 0.65f, 0.30f, rotY = t * 90f, r = 0.36f, g = 0.84f, b = 1.0f, a = 0.78f, emissive = 0.62f, mat = MaterialPreset.ICE_CRYSTAL)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 55f, scale, 0f, y + 0.40f, backShift, 0.36f, 0.58f, 0.36f, r = 0.58f, g = 0.94f, b = 1.0f, a = 0.92f, emissive = 0.68f + hitGlow, mat = MaterialPreset.ICE_CRYSTAL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, -t * 95f, scale, 0f, y + 0.40f, backShift, 0.62f, 0.62f, 0.62f, rotX = 68f, r = 0.84f, g = 0.98f, b = 1.0f, emissive = 0.72f + castGlow, mat = MaterialPreset.ICE_CRYSTAL)
        for (i in 0..3) {
            val ang = Math.toRadians((t * 95f + i * 90f).toDouble())
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, (cos(ang) * 0.52f).toFloat(), y + 0.30f, (sin(ang) * 0.52f).toFloat() + backShift, 0.09f, 0.28f, 0.09f, r = 0.38f, g = 0.84f, b = 1.0f, emissive = 0.65f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.07f, y + 0.46f, backShift + 0.24f, 0.028f, 0.022f, 0.018f, r = 0.92f, g = 1.0f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    fun drawVoidAcolyte(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.7f
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.78f + y, backShift, 0.28f, 0.76f, 0.26f, r = 0.16f, g = 0.12f, b = 0.34f, emissive = hitGlow, mat = MaterialPreset.CLOTH, secR = 0.58f, secG = 0.32f, secB = 0.98f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.76f + y, backShift, 0.24f, 0.58f, 0.20f, r = 0.24f, g = 0.18f, b = 0.48f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.54f + y, backShift, 0.17f, 0.18f, 0.17f, r = 0.06f, g = 0.04f, b = 0.12f, mat = MaterialPreset.SHADOW)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, 1.54f + y, backShift - 0.02f, 0.30f, 0.29f, 0.30f, r = 0.14f, g = 0.10f, b = 0.30f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 75f, scale, 0f, 1.38f + y, backShift - 0.26f, 0.54f, 0.54f, 0.54f, rotX = 90f, r = 0.58f, g = 0.32f, b = 0.98f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.054f, 1.56f + y, backShift + 0.15f, 0.025f, 0.018f, 0.014f, r = 0.62f, g = 0.92f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.28f + y, pivotZ = backShift,
                jointRotX = -38f - castPose * 52f, jointRotZ = s * 12f,
                sx = 0.070f, sy = 0.26f, sz = 0.070f, r = 0.26f, g = 0.20f, b = 0.52f, mat = MaterialPreset.SILK_ROBE
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.27f, pivotY = 1.06f + y, pivotZ = backShift + 0.12f,
                jointRotX = -52f - castPose * 52f, sx = 0.068f, sy = 0.24f, sz = 0.068f,
                r = 0.22f, g = 0.16f, b = 0.44f, mat = MaterialPreset.SILK_ROBE
            )
        }
    }
}
