package com.example.world3d

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sculpted companion pet 3D models where every pet closely reflects its name
 * and school theme with cohesive anatomy and expressive idle/cast animations.
 */
object PetModels3D {

    fun companionPetWorldPos(playerX: Float, playerZ: Float, playerYaw: Float): Pair<Float, Float> {
        val rad = Math.toRadians(playerYaw.toDouble())
        val rightX = cos(rad).toFloat()
        val rightZ = -sin(rad).toFloat()
        val backX = -sin(rad).toFloat()
        val backZ = -cos(rad).toFloat()
        return (playerX + rightX * 0.85f + backX * 0.42f) to (playerZ + rightZ * 0.85f + backZ * 0.42f)
    }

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
        val (defaultPetX, defaultPetZ) = companionPetWorldPos(playerX, playerZ, playerYaw)
        val petX = petXOverride ?: defaultPetX
        val petZ = petZOverride ?: defaultPetZ
        val baseYaw = petYawOverride ?: playerYaw
        val sc = if (isAlive) 1.0f else 0.78f
        val flap = sin(t * 9.5f) * 24f + castReact * 18f
        val cheerLift = if (isPetCasting) sin(castReact * 3.14159f) * 0.24f else castReact * 0.14f
        val petYaw = baseYaw + (if (isPetCasting) sin(castReact * 6.283f) * 14f else 0f)
        val castEmissive = if (isPetCasting) 0.55f + castReact * 0.40f else 0.18f

        ctx.drawGroundShadow(petX, petZ, radius = 0.28f * sc, alpha = 0.30f)

        when (petId) {
            "pet_fennec" -> drawStarlightFox(ctx, petX, petZ, petYaw, t, sc, cheerLift, castReact, castEmissive)
            "pet_brass_owl" -> drawChronoBrassOwl(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castEmissive)
            "pet_phoenix" -> drawSunburstPhoenixChick(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castReact, castEmissive)
            "pet_wyrm" -> drawAstralStarWyrm(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castReact, castEmissive)
            "pet_star_dragon" -> drawCelestialMiniWyrm(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castReact, castEmissive)
            "pet_yeti" -> drawFrostpawCub(ctx, petX, petZ, petYaw, t, sc, cheerLift, castReact, castEmissive)
            "pet_frost_spirit" -> drawBorealIceSprite(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castEmissive)
            "pet_enchanted" -> drawClockworkArmament(ctx, petX, petZ, petYaw, t, sc, cheerLift, castReact, castEmissive)
            "pet_bazaar_shade" -> drawShadowImpFamiliar(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castReact, castEmissive)
            "pet_relic_sylvan" -> drawEmeraldDryadSprout(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castReact, castEmissive)
            else -> drawEmberlingFamiliar(ctx, petX, petZ, petYaw, t, sc, cheerLift, flap, castReact, castEmissive)
        }

        if (isPetCasting && castReact > 0.08f) {
            val auraScale = (0.34f + castReact * 0.24f) * sc
            ctx.drawLocal(
                ctx.torusMesh, petX, 0f, petZ, t * 220f, 1f,
                0f, 0.42f + cheerLift, 0f,
                auraScale, auraScale * 0.5f, auraScale,
                r = 1.0f, g = 0.88f, b = 0.34f, a = 0.86f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    private fun drawStarlightFox(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, castReact: Float, castEmissive: Float
    ) {
        val trot = sin(t * 7.2f)
        val hop = abs(trot) * 0.03f + cheerLift
        // Sleek quadruped fox body
        ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0f, z, yaw, sc, 0f, 0.28f + hop, 0f, 0.24f, 0.22f, 0.26f, r = 0.20f, g = 0.42f, b = 0.86f, emissive = castEmissive * 0.35f, mat = MaterialPreset.FUR, secR = 0.62f, secG = 0.88f, secB = 1.0f)
        for (lx in listOf(-0.08f, 0.08f)) {
            for (lz in listOf(-0.14f, 0.14f)) {
                val sw = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * trot * 20f
                ctx.drawLocalPivoted(
                    ctx.animalLegMesh, x, 0f, z, yaw, sc,
                    pivotX = lx, pivotY = 0.22f + hop, pivotZ = lz,
                    jointRotX = sw, sx = 0.045f, sy = 0.22f, sz = 0.045f,
                    r = 0.16f, g = 0.34f, b = 0.74f, mat = MaterialPreset.FUR
                )
            }
        }
        // Sculpted fox head + snout + oversized fennec ears + bright eyes
        ctx.drawLocal(ctx.canineHeadMesh, x, 0f, z, yaw, sc, 0f, 0.42f + hop, 0.24f, 0.105f, 0.105f, 0.125f, rotX = -6f - castReact * 10f, r = 0.26f, g = 0.50f, b = 0.94f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.075f, 0.56f + hop, 0.21f, 0.046f, 0.19f, 0.036f, rotZ = -s * 24f, r = 0.24f, g = 0.48f, b = 0.92f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.075f, 0.55f + hop, 0.22f, 0.026f, 0.13f, 0.020f, rotZ = -s * 24f, r = 0.55f, g = 0.92f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.046f, 0.445f + hop, 0.31f, 0.018f, 0.016f, 0.014f, r = 1.0f, g = 0.92f, b = 0.36f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        // Big fluffy swept fox brush tail with glowing star-tip
        val tailWag = sin(t * 6.5f) * 22f
        ctx.drawLocalPivoted(
            ctx.quadrupedBodyMesh, x, 0f, z, yaw, sc,
            pivotX = 0f, pivotY = 0.29f + hop, pivotZ = -0.22f,
            jointRotY = tailWag, jointRotX = -38f,
            offsetZ = -0.14f, sx = 0.16f, sy = 0.18f, sz = 0.18f,
            r = 0.28f, g = 0.56f, b = 0.96f, mat = MaterialPreset.FUR
        )
        ctx.drawLocalPivoted(
            ctx.diamondMesh, x, 0f, z, yaw, sc,
            pivotX = 0f, pivotY = 0.29f + hop, pivotZ = -0.22f,
            jointRotY = tailWag, jointRotX = -38f,
            offsetZ = -0.32f, sx = 0.055f, sy = 0.055f, sz = 0.075f,
            r = 1.0f, g = 0.92f, b = 0.40f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL
        )
    }

    private fun drawChronoBrassOwl(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castEmissive: Float
    ) {
        val hover = 0.46f + sin(t * 3.8f) * 0.06f + cheerLift
        // Avian brass body + ticking chrono gear dial on chest
        ctx.drawLocal(ctx.birdBodyMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.18f, 0.23f, 0.17f, r = 0.78f, g = 0.60f, b = 0.24f, emissive = 0.14f + castEmissive * 0.25f, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, yaw, sc, 0f, hover + 0.02f, 0.12f, 0.14f, 0.14f, 0.14f, rotX = 90f, rotY = t * 140f, r = 1.0f, g = 0.84f, b = 0.28f, emissive = 0.62f, mat = MaterialPreset.METAL_GOLD)
        // Iconic Owl head with facial discs, hooked beak, and ear tufts
        ctx.drawLocal(ctx.owlHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.22f, 0.02f, 0.145f, 0.135f, 0.145f, rotY = sin(t * 1.9f) * 18f, r = 0.84f, g = 0.66f, b = 0.26f, mat = MaterialPreset.METAL_BRASS)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.056f, hover + 0.235f, 0.138f, 0.028f, 0.028f, 0.018f, r = 0.42f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.11f, pivotY = hover + 0.08f, pivotZ = 0f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.4f) else (14f + flap * 0.4f),
                jointRotZ = 16f + flap * 0.6f,
                sx = 0.28f, sy = 0.19f, sz = 0.12f,
                r = 0.88f, g = 0.70f, b = 0.28f, mat = MaterialPreset.METAL_GOLD
            )
            // Perched brass talons
            ctx.drawLocal(ctx.animalLegMesh, x, 0f, z, yaw, sc, s * 0.06f, hover - 0.10f, 0.02f, 0.032f, 0.14f, 0.042f, r = 0.96f, g = 0.78f, b = 0.26f, mat = MaterialPreset.METAL_GOLD)
        }
    }

    private fun drawSunburstPhoenixChick(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castReact: Float, castEmissive: Float
    ) {
        val hover = 0.44f + sin(t * 4.5f) * 0.07f + cheerLift
        ctx.drawLocal(ctx.birdBodyMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.17f, 0.21f, 0.16f, r = 0.96f, g = 0.42f, b = 0.10f, emissive = 0.36f + castEmissive * 0.3f, mat = MaterialPreset.LAVA)
        // Plump chick head + golden crest + bright hooked beak
        ctx.drawLocal(ctx.owlHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.19f, 0.03f, 0.125f, 0.120f, 0.125f, rotX = -castReact * 12f, r = 1.0f, g = 0.56f, b = 0.14f, emissive = 0.35f, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, 0f, hover + 0.31f, 0.01f, 0.036f, 0.14f, 0.048f, rotX = -28f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.75f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.048f, hover + 0.205f, 0.135f, 0.022f, 0.022f, 0.015f, r = 1.0f, g = 0.96f, b = 0.55f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.11f, pivotY = hover + 0.07f, pivotZ = 0f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.5f) else (14f + flap * 0.5f),
                jointRotZ = 18f + flap * 0.8f,
                sx = 0.30f, sy = 0.20f, sz = 0.12f,
                r = 1.0f, g = 0.72f, b = 0.16f, emissive = 0.65f, mat = MaterialPreset.LAVA
            )
            // Trailing sunburst tail feathers
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.04f, hover - 0.10f, -0.14f, 0.034f, 0.22f, 0.04f, rotX = -118f, rotZ = s * 14f, r = 1.0f, g = 0.84f, b = 0.22f, emissive = 0.78f, mat = MaterialPreset.LAVA)
        }
    }

    private fun drawAstralStarWyrm(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castReact: Float, castEmissive: Float
    ) {
        val hover = 0.10f + sin(t * 3.4f) * 0.05f + cheerLift
        // Sinuous coiled serpent-wyrm body
        ctx.drawLocal(ctx.serpentBodyMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.30f, 0.36f, 0.30f, r = 0.26f, g = 0.16f, b = 0.48f, emissive = 0.30f + castEmissive * 0.25f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.dragonHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.56f, 0.06f, 0.11f, 0.10f, 0.135f, rotX = -6f - castReact * 14f, r = 0.34f, g = 0.22f, b = 0.62f, emissive = 0.35f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.052f, hover + 0.585f, 0.14f, 0.020f, 0.016f, 0.014f, r = 0.88f, g = 0.52f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.07f, pivotY = hover + 0.40f, pivotZ = 0.01f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.45f) else (14f + flap * 0.45f),
                jointRotZ = 20f + flap * 0.6f,
                sx = 0.26f, sy = 0.22f, sz = 0.12f,
                r = 0.72f, g = 0.42f, b = 1.0f, a = 0.86f, emissive = 0.58f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, sc, 0f, hover + 0.38f, 0.02f, 0.22f, 0.22f, 0.22f, rotX = 72f, rotY = t * 110f, r = 0.98f, g = 0.84f, b = 0.28f, emissive = 0.70f, mat = MaterialPreset.METAL_GOLD)
    }

    private fun drawCelestialMiniWyrm(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castReact: Float, castEmissive: Float
    ) {
        val hover = 0.42f + sin(t * 3.8f) * 0.06f + cheerLift
        // Four-legged winged Mythic Star Dragon
        ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.24f, 0.24f, 0.28f, r = 0.24f, g = 0.34f, b = 0.78f, emissive = 0.25f + castEmissive * 0.25f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.dragonHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.16f, 0.26f, 0.105f, 0.095f, 0.135f, rotX = -8f - castReact * 12f, r = 0.94f, g = 0.76f, b = 0.24f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
        for (lx in listOf(-0.08f, 0.08f)) {
            for (lz in listOf(-0.14f, 0.14f)) {
                ctx.drawLocalPivoted(
                    ctx.animalLegMesh, x, 0f, z, yaw, sc,
                    pivotX = lx, pivotY = hover - 0.05f, pivotZ = lz,
                    jointRotX = sin(t * 5f + lz * 6f) * 14f,
                    sx = 0.042f, sy = 0.18f, sz = 0.042f,
                    r = 0.22f, g = 0.30f, b = 0.70f, mat = MaterialPreset.SCALES_BONE
                )
            }
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.050f, hover + 0.18f, 0.345f, 0.018f, 0.016f, 0.014f, r = 0.48f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.09f, pivotY = hover + 0.06f, pivotZ = 0f,
                jointRotY = if (s < 0f) 180f - (16f + flap * 0.5f) else (16f + flap * 0.5f),
                jointRotZ = 20f + flap * 0.7f,
                sx = 0.34f, sy = 0.22f, sz = 0.14f,
                r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.50f, mat = MaterialPreset.METAL_GOLD
            )
        }
        ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, 0f, hover - 0.02f, -0.24f, 0.042f, 0.26f, 0.042f, rotX = -68f, rotZ = sin(t * 5f) * 16f, r = 0.28f, g = 0.38f, b = 0.82f, mat = MaterialPreset.SCALES_BONE)
    }

    private fun drawFrostpawCub(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, castReact: Float, castEmissive: Float
    ) {
        val walk = sin(t * 5.6f)
        val bob = abs(walk) * 0.025f + cheerLift
        // Plump furry snow-yeti torso + stubby limbs + big paws
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, sc, 0f, 0.24f + bob, 0f, 0.16f, 0.26f, 0.14f, r = 0.82f, g = 0.92f, b = 1.0f, emissive = castEmissive * 0.15f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.animalLegMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.09f, pivotY = 0.25f + bob, pivotZ = 0f,
                jointRotX = s * walk * 20f,
                sx = 0.068f, sy = 0.25f, sz = 0.068f,
                r = 0.72f, g = 0.86f, b = 0.98f, mat = MaterialPreset.FUR
            )
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.16f, pivotY = 0.45f + bob, pivotZ = 0f,
                jointRotX = -22f - castReact * 45f - s * walk * 16f, jointRotZ = s * 16f,
                sx = 0.055f, sy = 0.20f, sz = 0.055f,
                r = 0.76f, g = 0.88f, b = 0.99f, mat = MaterialPreset.FUR
            )
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.085f, 0.68f + bob, 0.01f, 0.028f, 0.10f, 0.028f, rotZ = -s * 24f, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        ctx.drawLocal(ctx.felineHeadMesh, x, 0f, z, yaw, sc, 0f, 0.58f + bob, 0.04f, 0.13f, 0.125f, 0.13f, r = 0.86f, g = 0.94f, b = 1.0f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.052f, 0.605f + bob, 0.15f, 0.020f, 0.018f, 0.014f, r = 0.25f, g = 0.88f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.ICE_CRYSTAL)
        }
    }

    private fun drawBorealIceSprite(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castEmissive: Float
    ) {
        val hover = 0.46f + sin(t * 4.2f) * 0.08f + cheerLift
        // Swirling crystalline wisp gown + sprite torso + ice-crown fairy head + 4 butterfly wings
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, sc, 0f, hover - 0.26f, 0f, 0.18f, 0.36f, 0.18f, rotY = t * 65f, r = 0.36f, g = 0.84f, b = 1.0f, a = 0.86f, emissive = 0.52f + castEmissive * 0.35f, mat = MaterialPreset.ICE_CRYSTAL)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, sc, 0f, hover + 0.06f, 0f, 0.095f, 0.20f, 0.085f, r = 0.48f, g = 0.88f, b = 1.0f, emissive = 0.38f, mat = MaterialPreset.ICE_CRYSTAL)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.34f, 0f, 0.092f, 0.098f, 0.092f, r = 0.84f, g = 0.96f, b = 1.0f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, sc, 0f, hover + 0.47f, 0f, 0.036f, 0.085f, 0.036f, rotY = t * 90f, r = 0.50f, g = 0.96f, b = 1.0f, emissive = 0.88f, mat = MaterialPreset.ICE_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.028f, hover + 0.35f, 0.076f, 0.015f, 0.012f, 0.010f, r = 0.30f, g = 0.92f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.05f, pivotY = hover + 0.18f, pivotZ = -0.04f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.5f) else (14f + flap * 0.5f),
                jointRotZ = 20f + flap * 0.6f,
                sx = 0.32f, sy = 0.18f, sz = 0.10f,
                r = 0.64f, g = 0.95f, b = 1.0f, a = 0.82f, emissive = 0.72f, mat = MaterialPreset.ICE_CRYSTAL
            )
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.04f, pivotY = hover + 0.08f, pivotZ = -0.04f,
                jointRotY = if (s < 0f) 180f - (16f + flap * 0.4f) else (16f + flap * 0.4f),
                jointRotZ = -18f,
                sx = 0.22f, sy = 0.13f, sz = 0.08f,
                r = 0.46f, g = 0.88f, b = 1.0f, a = 0.78f, emissive = 0.62f, mat = MaterialPreset.ICE_CRYSTAL
            )
        }
    }

    private fun drawClockworkArmament(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, castReact: Float, castEmissive: Float
    ) {
        val hover = 0.48f + sin(t * 3.8f) * 0.06f + cheerLift
        // Enchanted floating astrolabe + clockwork gear heart + crossed levitating swords & brass buckler
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.22f, 0.22f, 0.22f, rotX = 90f, rotY = t * 95f, r = 0.88f, g = 0.68f, b = 0.24f, emissive = 0.28f, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.08f, 0.13f, 0.08f, rotY = -t * 140f, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.92f + castEmissive * 0.2f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, sc, 0f, hover, 0f, 0.28f, 0.28f, 0.28f, rotX = 68f + sin(t * 3f) * 18f, rotY = t * 120f, r = 1.0f, g = 0.84f, b = 0.28f, emissive = 0.55f, mat = MaterialPreset.METAL_GOLD)
        // Crossed hovering enchanted blades
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.bladeMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.16f, pivotY = hover - 0.04f, pivotZ = 0.04f,
                jointRotZ = s * (32f - castReact * 28f), jointRotX = -12f,
                offsetY = 0.14f, sx = 0.036f, sy = 0.36f, sz = 0.052f,
                r = 0.84f, g = 0.90f, b = 0.98f, emissive = 0.45f, mat = MaterialPreset.METAL_STEEL
            )
        }
        // Small hovering heraldic shield on front
        ctx.drawLocal(ctx.scarabShellMesh, x, 0f, z, yaw, sc, 0f, hover - 0.02f, 0.12f, 0.10f, 0.13f, 0.05f, r = 0.22f, g = 0.36f, b = 0.72f, mat = MaterialPreset.METAL_GOLD)
    }

    private fun drawShadowImpFamiliar(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castReact: Float, castEmissive: Float
    ) {
        val hover = 0.36f + sin(t * 4.2f) * 0.06f + cheerLift
        // Swirling phantom wisp tail + hooded shadow imp + curled bat wings + cursed lantern
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, sc, 0f, hover - 0.24f, 0f, 0.17f, 0.34f, 0.17f, rotY = t * 65f, r = 0.16f, g = 0.12f, b = 0.28f, a = 0.90f, emissive = 0.28f + castEmissive * 0.3f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.impHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.18f, 0.02f, 0.115f, 0.115f, 0.115f, r = 0.24f, g = 0.18f, b = 0.38f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, sc, 0f, hover + 0.16f, -0.01f, 0.17f, 0.16f, 0.17f, r = 0.12f, g = 0.10f, b = 0.22f, mat = MaterialPreset.CLOTH)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.044f, hover + 0.19f, 0.125f, 0.018f, 0.015f, 0.012f, r = 0.88f, g = 0.38f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.075f, hover + 0.30f, 0.02f, 0.026f, 0.11f, 0.026f, rotZ = -s * 28f, r = 0.62f, g = 0.42f, b = 0.88f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.07f, pivotY = hover + 0.08f, pivotZ = -0.04f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.5f) else (14f + flap * 0.5f),
                jointRotZ = 18f + flap * 0.6f,
                sx = 0.28f, sy = 0.18f, sz = 0.10f,
                r = 0.34f, g = 0.18f, b = 0.58f, a = 0.88f, emissive = 0.42f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        // Floating soul crystal orb held near right claw
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, sc, 0.16f, hover + 0.06f + castReact * 0.08f, 0.10f, 0.042f, 0.068f, 0.042f, rotY = t * 140f, r = 0.42f, g = 0.94f, b = 1.0f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
    }

    private fun drawEmeraldDryadSprout(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castReact: Float, castEmissive: Float
    ) {
        val bounce = abs(sin(t * 4.8f)) * 0.03f + cheerLift
        // Root-woven trunk base + verdant tunic + cute sprout sprite head + leaf petals & blossom bud
        ctx.drawLocal(ctx.trunkMesh, x, 0f, z, yaw, sc, 0f, 0.16f + bounce, 0f, 0.095f, 0.28f, 0.095f, r = 0.36f, g = 0.25f, b = 0.14f, mat = MaterialPreset.WOOD_BARK)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, sc, 0f, 0.26f + bounce, 0f, 0.105f, 0.22f, 0.095f, r = 0.18f, g = 0.68f, b = 0.34f, emissive = 0.18f + castEmissive * 0.2f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, sc, 0f, 0.54f + bounce, 0f, 0.102f, 0.108f, 0.102f, r = 0.72f, g = 0.94f, b = 0.66f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw, sc, 0f, 0.68f + bounce, 0f, 0.16f, 0.13f, 0.16f, r = 0.20f, g = 0.74f, b = 0.34f, mat = MaterialPreset.FOLIAGE)
        // Blooming flower bud atop the sprout
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, sc, 0f, 0.78f + bounce + castReact * 0.04f, 0f, 0.048f, 0.08f, 0.048f, rotY = t * 80f, r = 1.0f, g = 0.68f, b = 0.84f, emissive = 0.68f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.032f, 0.55f + bounce, 0.084f, 0.017f, 0.014f, 0.011f, r = 0.26f, g = 0.96f, b = 0.45f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.06f, pivotY = 0.40f + bounce, pivotZ = -0.04f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.4f) else (14f + flap * 0.4f),
                jointRotZ = 22f + flap * 0.5f,
                sx = 0.26f, sy = 0.16f, sz = 0.10f,
                r = 0.28f, g = 0.86f, b = 0.44f, mat = MaterialPreset.FOLIAGE
            )
        }
    }

    private fun drawEmberlingFamiliar(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, sc: Float,
        cheerLift: Float, flap: Float, castReact: Float, castEmissive: Float
    ) {
        val hover = 0.36f + sin(t * 4.5f) * 0.06f + cheerLift
        // Classic fire imp familiar: sculpted torso + satyr legs + expressive goblin/imp head + horns + bat wings
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, sc, 0f, hover - 0.10f, 0f, 0.115f, 0.23f, 0.105f, r = 0.88f, g = 0.26f, b = 0.12f, emissive = 0.24f + castEmissive * 0.2f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.impHeadMesh, x, 0f, z, yaw, sc, 0f, hover + 0.20f, 0.02f, 0.12f, 0.12f, 0.12f, r = 0.94f, g = 0.34f, b = 0.14f, emissive = 0.22f, mat = MaterialPreset.SKIN)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.animalLegMesh, x, 0f, z, yaw, sc, s * 0.065f, hover - 0.08f, 0f, 0.040f, 0.20f, 0.040f, rotX = s * sin(t * 6f) * 14f, r = 0.78f, g = 0.22f, b = 0.10f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.humanUpperArmMesh, x, 0f, z, yaw, sc, s * 0.125f, hover + 0.08f, 0f, 0.036f, 0.16f, 0.036f, rotX = -26f - castReact * 40f, rotZ = s * 18f, r = 0.88f, g = 0.30f, b = 0.12f, mat = MaterialPreset.SKIN)
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, sc, s * 0.046f, hover + 0.21f, 0.130f, 0.018f, 0.015f, 0.012f, r = 1.0f, g = 0.90f, b = 0.24f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            // Pointed ears & curved horns
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.115f, hover + 0.21f, 0f, 0.024f, 0.10f, 0.024f, rotZ = -s * 68f, r = 0.92f, g = 0.34f, b = 0.14f, mat = MaterialPreset.SKIN)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, s * 0.068f, hover + 0.31f, 0.02f, 0.028f, 0.115f, 0.028f, rotZ = -s * 26f, r = 1.0f, g = 0.78f, b = 0.22f, emissive = 0.45f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw, sc,
                pivotX = s * 0.07f, pivotY = hover + 0.08f, pivotZ = -0.05f,
                jointRotY = if (s < 0f) 180f - (14f + flap * 0.5f) else (14f + flap * 0.5f),
                jointRotZ = 18f + flap * 0.6f,
                sx = 0.30f, sy = 0.19f, sz = 0.11f,
                r = 0.98f, g = 0.42f, b = 0.12f, a = 0.90f, emissive = 0.45f, mat = MaterialPreset.LAVA
            )
        }
        // Flickering flame-tipped imp tail
        ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, sc, 0f, hover - 0.08f, -0.14f, 0.026f, 0.22f, 0.026f, rotX = -65f, rotZ = sin(t * 7f) * 20f, r = 0.88f, g = 0.26f, b = 0.10f, mat = MaterialPreset.SCALES_BONE)
    }
}
