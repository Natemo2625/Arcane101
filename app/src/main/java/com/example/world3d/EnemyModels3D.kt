package com.example.world3d

import com.example.model.MagicSchool
import com.example.model.SpellKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object EnemyModels3D {

    fun drawEnemyModel(
        ctx: WorldRenderContext,
        enemyId: String,
        school: MagicSchool,
        isBoss: Boolean,
        x: Float,
        z: Float,
        yaw: Float,
        t: Float,
        scale: Float,
        castPose: Float = 0f,
        hitRecoil: Float = 0f,
        castKind: SpellKind = SpellKind.DAMAGE,
        castFizzled: Boolean = false,
        isAlive: Boolean = true
    ) {
        val phaseShift = x * 0.43f + z * 0.61f
        val fizzle = if (castFizzled && castPose > 0.05f) castPose else 0f
        val activeCast = if (!castFizzled) castPose else 0f
        val isSupportCast = castKind == SpellKind.HEAL || castKind == SpellKind.HOT ||
            castKind == SpellKind.SHIELD || castKind == SpellKind.BLADE
        val hitGlow = if (isAlive) hitRecoil * 0.65f else 0f
        val castGlow = if (isAlive) activeCast * 0.55f else 0f

        val attackLunge = if (!isSupportCast && activeCast > 0f) sin(activeCast * PI.toFloat()) * 0.34f else 0f
        val supportRise = if (isSupportCast && activeCast > 0f) sin(activeCast * PI.toFloat()) * 0.14f else 0f
        val idleSwayYaw = if (isAlive) sin(t * 1.45f + phaseShift) * 4.5f + fizzle * sin(t * 24f) * 8f else 36f
        val aliveFloat = if (isAlive) (sin(t * 2.8f + phaseShift) * 0.08f + supportRise) else -0.34f
        val backShift = if (!isAlive) -0.18f else (attackLunge - hitRecoil * 0.18f - fizzle * 0.16f)
        val effYaw = yaw + idleSwayYaw
        val effScale = if (!isAlive) scale * 0.78f else scale
        val effCastPose = if (!isAlive) 0f else if (castFizzled) 0f else activeCast
        val effHitRecoil = if (!isAlive) 0.45f else (hitRecoil + fizzle * 0.65f).coerceAtMost(1.2f)

        ctx.drawGroundShadow(x, z, radius = (if (isBoss) 0.80f else 0.54f) * effScale, alpha = if (isAlive) 0.38f else 0.22f)

        when (enemyId) {
            "lost_soul" -> drawLostSoul(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "dark_fairy" -> drawDarkFairy(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "rotting_fodder" -> drawRottingFodder(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "skeletal_pirate" -> drawSkeletalPirate(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "kraken_cultist" -> drawKrakenCultist(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "cinder_hound" -> drawCinderHound(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "obsidian_knight" -> drawObsidianKnight(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "glacier_yeti" -> drawGlacierYeti(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "frost_monarch" -> drawFrostMonarch(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "astral_construct" -> drawAstralConstruct(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "void_dragon" -> drawVoidDragon(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "training_dummy" -> drawTrainingDummy(ctx, x, z, effYaw, t, effScale, backShift, effHitRecoil, hitGlow)

            "thorny_dryad" -> EnemyModelsMid3D.drawThornyDryad(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "mossback_golem" -> EnemyModelsMid3D.drawMossbackGolem(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "dune_sphinx" -> EnemyModelsMid3D.drawDuneSphinx(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "sunscarab_lord" -> EnemyModelsMid3D.drawSunscarabLord(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "brass_automaton" -> EnemyModelsMid3D.drawBrassAutomaton(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "clockwork_overlord" -> EnemyModelsMid3D.drawClockworkOverlord(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "alley_trickster" -> EnemyModelsMid3D.drawAlleyTrickster(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "meadow_spriggan" -> EnemyModelsMid3D.drawMeadowSpriggan(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "storm_sprite" -> EnemyModelsMid3D.drawStormSprite(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, hitGlow, castGlow)
            "ember_elemental" -> EnemyModelsMid3D.drawEmberElemental(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "ice_wisp" -> EnemyModelsMid3D.drawIceWisp(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, hitGlow, castGlow)
            "void_acolyte" -> EnemyModelsMid3D.drawVoidAcolyte(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)

            "marsh_banshee" -> EnemyModelsHigh3D.drawMarshBanshee(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "dread_lich" -> EnemyModelsHigh3D.drawDreadLich(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "tempest_serpent" -> EnemyModelsHigh3D.drawTempestSerpent(ctx, x, z, effYaw, t, effScale, backShift, hitGlow, castGlow)
            "storm_leviathan" -> EnemyModelsHigh3D.drawStormLeviathan(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "eclipse_weaver" -> EnemyModelsHigh3D.drawEclipseWeaver(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "astral_archon" -> EnemyModelsHigh3D.drawAstralArchon(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "celestial_titan" -> EnemyModelsHigh3D.drawCelestialTitan(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "jungle_stalker" -> EnemyModelsHigh3D.drawJungleStalker(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "sand_golem" -> EnemyModelsHigh3D.drawSandGolem(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "steam_sentinel" -> EnemyModelsHigh3D.drawSteamSentinel(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "bog_reaper" -> EnemyModelsHigh3D.drawBogReaper(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "reef_krakeling" -> EnemyModelsHigh3D.drawReefKrakeling(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "comet_colossus" -> EnemyModelsHigh3D.drawCometColossus(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)

            else -> {
                ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, effYaw, effScale, 0f, 0.45f + aliveFloat, backShift, 0.45f, 0.90f, 0.45f, r = school.r, g = school.g, b = school.b, emissive = 0.4f + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }

        if (!isAlive) {
            ctx.drawMesh(
                ctx.ringMesh,
                x = x, y = 0.08f, z = z,
                sx = 0.72f * scale, sy = 0.20f, sz = 0.72f * scale,
                rotY = t * 50f,
                r = school.r * 0.55f, g = school.g * 0.55f, b = school.b * 0.55f, a = 0.48f, emissive = 0.25f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }

        if (isBoss && isAlive) {
            ctx.drawLocal(
                ctx.torusMesh, x, 0f, z, t * 70f, effScale,
                0f, 2.42f + aliveFloat * 0.5f, 0f,
                sx = 0.48f, sy = 0.42f, sz = 0.48f,
                r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.60f, mat = MaterialPreset.METAL_GOLD
            )
            ctx.drawLocal(
                ctx.diamondMesh, x, 0f, z, -t * 110f, effScale,
                0f, 2.62f + aliveFloat * 0.5f, 0f,
                sx = 0.14f, sy = 0.24f, sz = 0.14f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    private fun drawLostSoul(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.22f + floatBob
        // Swirling translucent phantom wisp lower body + tattered cloak + hooded skull
        ctx.drawLocal(ctx.vortexWispMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.44f, 0.95f, 0.44f, rotY = t * 42f, rotX = -hitRecoil * 12f, r = 0.22f, g = 0.30f, b = 0.62f, a = 0.86f, emissive = 0.35f + hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.capeMesh, x, 0f, z, yaw, scale, 0f, y + 0.72f, backShift - 0.16f, 0.46f, 0.88f, 0.44f, rotX = 16f + hitRecoil * 8f, r = 0.16f, g = 0.22f, b = 0.48f, a = 0.84f, emissive = 0.24f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.skullMesh, x, 0f, z, yaw, scale, 0f, y + 1.24f, backShift + 0.04f, 0.19f, 0.22f, 0.20f, r = 0.72f, g = 0.82f, b = 0.98f, a = 0.94f, emissive = 0.38f + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, y + 1.22f, backShift - 0.02f, 0.30f, 0.28f, 0.30f, r = 0.16f, g = 0.20f, b = 0.42f, a = 0.90f, mat = MaterialPreset.CLOTH)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.062f, y + 1.26f, backShift + 0.21f, 0.028f, 0.024f, 0.018f, r = 0.42f, g = 0.96f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val armTilt = -42f - castPose * 52f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = y + 1.06f, pivotZ = backShift,
                jointRotX = armTilt, jointRotZ = s * 16f,
                sx = 0.060f, sy = 0.36f, sz = 0.060f,
                r = 0.32f, g = 0.40f, b = 0.72f, a = 0.88f, emissive = 0.32f + castGlow, mat = MaterialPreset.CLOTH
            )
            val rad = Math.toRadians(armTilt.toDouble())
            ctx.drawLocalPivoted(
                ctx.humanHandMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = y + 1.06f - cos(rad).toFloat() * 0.36f, pivotZ = backShift - sin(rad).toFloat() * 0.36f,
                jointRotX = armTilt - 18f, jointRotY = if (s > 0f) -90f else 90f,
                sx = 0.042f, sy = 0.12f, sz = 0.042f,
                r = 0.62f, g = 0.78f, b = 0.96f, a = 0.90f, emissive = 0.45f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    private fun drawDarkFairy(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.62f + floatBob * 1.3f
        val wingFlap = sin(t * 15f) * 30f
        // Slender dark-petal fairy skirt + human torso + fairy head + flowing hair + 4 feathered butterfly wings
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, y + 0.18f, backShift, 0.19f, 0.44f, 0.18f, r = 0.30f, g = 0.12f, b = 0.46f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, y + 0.18f, backShift, 0.15f, 0.36f, 0.13f, r = 0.44f, g = 0.18f, b = 0.62f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, y + 0.66f, backShift, 0.145f, 0.155f, 0.145f, r = 0.84f, g = 0.78f, b = 0.92f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hairStyleMeshes[1], x, 0f, z, yaw, scale, 0f, y + 0.66f, backShift, 0.148f, 0.158f, 0.148f, r = 0.18f, g = 0.08f, b = 0.30f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.044f, y + 0.675f, backShift + 0.122f, 0.022f, 0.017f, 0.013f, r = 0.94f, g = 0.36f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            // Pointed pixie ears & graceful arms
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.14f, y + 0.67f, backShift - 0.02f, 0.024f, 0.12f, 0.024f, rotZ = -s * 72f, r = 0.84f, g = 0.78f, b = 0.92f, mat = MaterialPreset.SKIN)
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.15f, pivotY = y + 0.48f, pivotZ = backShift,
                jointRotX = -24f - castPose * 52f, jointRotZ = s * 16f,
                sx = 0.045f, sy = 0.28f, sz = 0.045f, r = 0.82f, g = 0.76f, b = 0.90f, mat = MaterialPreset.SKIN
            )
            // Upper & lower butterfly wings
            val fairySweep = 16f + wingFlap
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.07f, pivotY = y + 0.44f, pivotZ = backShift - 0.08f,
                jointRotY = if (s < 0f) 180f - fairySweep else fairySweep, jointRotZ = 16f,
                sx = 0.56f, sy = 0.32f, sz = 0.16f,
                r = 0.74f, g = 0.24f, b = 0.96f, a = 0.86f, emissive = 0.58f + castGlow + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.06f, pivotY = y + 0.28f, pivotZ = backShift - 0.08f,
                jointRotY = if (s < 0f) 180f - fairySweep * 0.8f else fairySweep * 0.8f, jointRotZ = -22f,
                sx = 0.38f, sy = 0.22f, sz = 0.12f,
                r = 0.56f, g = 0.18f, b = 0.84f, a = 0.80f, emissive = 0.45f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    private fun drawRottingFodder(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val shamble = sin(t * 3.8f)
        // Articulated zombie legs + ragged trousers
        for (s in listOf(-1f, 1f)) {
            val hipA = s * shamble * 18f
            val kneeB = ((-s * shamble).coerceAtLeast(0f) * 28f + 12f)
            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.115f, pivotY = 0.72f, pivotZ = backShift,
                jointRotX = hipA, sx = 0.078f, sy = 0.34f, sz = 0.080f,
                r = 0.24f, g = 0.30f, b = 0.22f, mat = MaterialPreset.CLOTH
            )
            val rad = Math.toRadians(hipA.toDouble())
            val ky = 0.72f - cos(rad).toFloat() * 0.34f
            val kz = backShift - sin(rad).toFloat() * 0.34f
            ctx.drawLocalPivoted(
                ctx.humanShinBootMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.115f, pivotY = ky, pivotZ = kz,
                jointRotX = hipA + kneeB, sx = 0.074f, sy = 0.34f, sz = 0.076f,
                r = 0.30f, g = 0.38f, b = 0.24f, mat = MaterialPreset.SCALES_BONE
            )
        }
        val leanX = 16f - hitRecoil * 16f
        val swayZ = shamble * 7f
        ctx.drawLocalPivoted(
            ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.72f, pivotZ = backShift,
            jointRotX = leanX * 0.4f, jointRotZ = swayZ,
            sx = 0.23f, sy = 0.34f, sz = 0.20f, r = 0.20f, g = 0.28f, b = 0.20f, mat = MaterialPreset.CLOTH
        )
        ctx.drawLocalPivoted(
            ctx.humanTorsoMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.70f, pivotZ = backShift,
            jointRotX = leanX, jointRotZ = swayZ,
            sx = 0.225f, sy = 0.54f, sz = 0.175f, r = 0.26f, g = 0.38f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.CLOTH
        )
        // Exposed zombie ribs peeking out front + fungal swamp moss on shoulder
        ctx.drawLocalPivoted(
            ctx.ribcageMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.70f, pivotZ = backShift,
            jointRotX = leanX, jointRotZ = swayZ,
            offsetY = 0.32f, offsetZ = 0.05f, sx = 0.20f, sy = 0.36f, sz = 0.22f,
            r = 0.82f, g = 0.80f, b = 0.68f, mat = MaterialPreset.SCALES_BONE
        )
        ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw, scale, -0.18f, 1.32f, backShift + 0.06f, 0.15f, 0.14f, 0.15f, r = 0.28f, g = 0.62f, b = 0.24f, mat = MaterialPreset.FOLIAGE)
        // Exposed skull head + glowing blight eyes + outstretched zombie arms
        ctx.drawLocal(ctx.skullMesh, x, 0f, z, yaw, scale, 0f, 1.48f, backShift + 0.16f, 0.185f, 0.21f, 0.195f, rotX = leanX * 0.4f, r = 0.52f, g = 0.66f, b = 0.44f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.062f, 1.49f, backShift + 0.335f, 0.026f, 0.024f, 0.018f, r = 0.72f, g = 1.0f, b = 0.28f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val armA = -74f - castPose * 24f + s * shamble * 12f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.18f, pivotZ = backShift + 0.12f,
                jointRotX = armA, jointRotZ = s * 10f,
                sx = 0.068f, sy = 0.28f, sz = 0.068f, r = 0.36f, g = 0.48f, b = 0.28f, emissive = castGlow * 0.4f, mat = MaterialPreset.SCALES_BONE
            )
            val armRad = Math.toRadians(armA.toDouble())
            ctx.drawLocalPivoted(
                ctx.humanHandMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.18f - cos(armRad).toFloat() * 0.28f, pivotZ = backShift + 0.12f - sin(armRad).toFloat() * 0.28f,
                jointRotX = armA - 12f, jointRotY = if (s > 0f) -90f else 90f,
                sx = 0.044f, sy = 0.14f, sz = 0.044f, r = 0.42f, g = 0.54f, b = 0.32f, mat = MaterialPreset.SCALES_BONE
            )
        }
    }

    private fun drawSkeletalPirate(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sw = sin(t * 4.2f)
        // Skeletal boots & sea-soaked captain coat + exposed skeletal ribcage + authentic tricorne hat + cutlass
        for (s in listOf(-1f, 1f)) {
            val hipA = s * sw * 16f
            ctx.drawLocalPivoted(
                ctx.humanThighMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.112f, pivotY = 0.74f, pivotZ = backShift,
                jointRotX = hipA, sx = 0.068f, sy = 0.34f, sz = 0.068f,
                r = 0.84f, g = 0.80f, b = 0.70f, mat = MaterialPreset.SCALES_BONE
            )
            val rad = Math.toRadians(hipA.toDouble())
            val ky = 0.74f - cos(rad).toFloat() * 0.34f
            val kz = backShift - sin(rad).toFloat() * 0.34f
            ctx.drawLocalPivoted(
                ctx.humanShinBootMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.112f, pivotY = ky, pivotZ = kz,
                jointRotX = hipA + 8f, sx = 0.076f, sy = 0.34f, sz = 0.080f,
                r = 0.18f, g = 0.15f, b = 0.14f, mat = MaterialPreset.LEATHER
            )
            ctx.drawLocalPivoted(
                ctx.humanBootFootMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.112f, pivotY = (ky - 0.34f).coerceAtLeast(0.06f), pivotZ = kz,
                sx = 0.115f, sy = 0.108f, sz = 0.16f, r = 0.16f, g = 0.13f, b = 0.12f, mat = MaterialPreset.LEATHER
            )
        }
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.76f, backShift, 0.25f, 0.48f, 0.22f, r = 0.18f, g = 0.24f, b = 0.42f, emissive = hitGlow, mat = MaterialPreset.CLOTH, secR = 0.88f, secG = 0.74f, secB = 0.26f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.74f, backShift, 0.24f, 0.56f, 0.19f, r = 0.20f, g = 0.26f, b = 0.46f, emissive = hitGlow, mat = MaterialPreset.CLOTH, secR = 0.92f, secG = 0.78f, secB = 0.28f)
        ctx.drawLocal(ctx.ribcageMesh, x, 0f, z, yaw, scale, 0f, 1.04f, backShift + 0.06f, 0.19f, 0.38f, 0.22f, r = 0.88f, g = 0.84f, b = 0.74f, mat = MaterialPreset.SCALES_BONE)
        // Barnacle clusters encrusted on shoulder
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, -0.22f, 1.28f, backShift, 0.14f, 0.12f, 0.14f, r = 0.42f, g = 0.68f, b = 0.64f, mat = MaterialPreset.STONE)

        ctx.drawLocal(ctx.skullMesh, x, 0f, z, yaw, scale, 0f, 1.54f, backShift, 0.19f, 0.22f, 0.20f, r = 0.90f, g = 0.86f, b = 0.75f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.tricorneHatMesh, x, 0f, z, yaw, scale, 0f, 1.74f, backShift - 0.01f, 0.38f, 0.34f, 0.38f, rotX = -4f, r = 0.16f, g = 0.18f, b = 0.34f, mat = MaterialPreset.CLOTH)

        val rightArmAngle = -60f - castPose * 48f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.062f, 1.56f, backShift + 0.18f, 0.028f, 0.024f, 0.018f, r = 0.35f, g = 0.90f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val armA = if (s > 0f) rightArmAngle else s * sw * 14f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.245f, pivotY = 1.24f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 10f,
                sx = 0.068f, sy = 0.24f, sz = 0.068f, r = 0.20f, g = 0.26f, b = 0.46f, mat = MaterialPreset.CLOTH
            )
            val rad = Math.toRadians(armA.toDouble())
            val elY = 1.24f - cos(rad).toFloat() * 0.24f
            val elZ = backShift - sin(rad).toFloat() * 0.24f
            val foreA = armA - 18f
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = elY, pivotZ = elZ,
                jointRotX = foreA, jointRotZ = s * 6f,
                sx = 0.065f, sy = 0.24f, sz = 0.065f, r = 0.86f, g = 0.82f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
            val fRad = Math.toRadians(foreA.toDouble())
            val haY = elY - cos(fRad).toFloat() * 0.24f
            val haZ = elZ - sin(fRad).toFloat() * 0.24f
            ctx.drawLocalPivoted(
                ctx.humanHandMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.27f, pivotY = haY, pivotZ = haZ,
                jointRotX = foreA, jointRotY = if (s > 0f) -90f else 90f,
                sx = 0.040f, sy = 0.11f, sz = 0.040f, r = 0.86f, g = 0.82f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
            if (s > 0f) {
                ctx.drawLocalPivoted(
                    ctx.bladeMesh, x, 0f, z, yaw, scale,
                    pivotX = 0.28f, pivotY = haY, pivotZ = haZ,
                    jointRotX = foreA + 86f, jointRotZ = 10f,
                    offsetY = 0.34f, sx = 0.06f, sy = 0.78f, sz = 0.11f,
                    r = 0.82f, g = 0.88f, b = 0.96f, emissive = 0.25f + castGlow, mat = MaterialPreset.METAL_STEEL
                )
            }
        }
    }

    private fun drawKrakenCultist(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.78f + y, backShift, 0.30f, 0.78f, 0.28f, r = 0.24f, g = 0.14f, b = 0.44f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE, secR = 0.38f, secG = 0.88f, secB = 1.0f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.76f + y, backShift, 0.26f, 0.60f, 0.22f, r = 0.32f, g = 0.16f, b = 0.56f, mat = MaterialPreset.SILK_ROBE)
        // Octopus cephalopod mantle head + swept fin collar + 4 writhing facial tentacles
        ctx.drawLocal(ctx.birdBodyMesh, x, 0f, z, yaw, scale, 0f, 1.62f + y, backShift - 0.02f, 0.24f, 0.32f, 0.26f, rotX = -20f, r = 0.34f, g = 0.24f, b = 0.64f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.owlHeadMesh, x, 0f, z, yaw, scale, 0f, 1.54f + y, backShift + 0.04f, 0.21f, 0.21f, 0.22f, r = 0.34f, g = 0.24f, b = 0.64f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.56f + y, backShift + 0.22f, 0.036f, 0.030f, 0.022f, r = 0.40f, g = 0.94f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            // Robed arms wielding abyssal trident
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.27f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotX = -38f - castPose * 48f, jointRotZ = s * 16f,
                sx = 0.080f, sy = 0.26f, sz = 0.080f, r = 0.32f, g = 0.18f, b = 0.56f, emissive = castGlow, mat = MaterialPreset.SILK_ROBE
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.10f + y, pivotZ = backShift + 0.14f,
                jointRotX = -54f - castPose * 48f, sx = 0.075f, sy = 0.24f, sz = 0.075f,
                r = 0.34f, g = 0.24f, b = 0.64f, mat = MaterialPreset.SCALES_BONE
            )
            // Writhing facial beard tentacles
            for (k in 0..1) {
                ctx.drawLocalPivoted(
                    ctx.tentacleMesh, x, 0f, z, yaw, scale,
                    pivotX = s * (0.05f + k * 0.06f), pivotY = 1.42f + y, pivotZ = backShift + 0.18f,
                    jointRotX = sin(t * 4.5f + s + k) * 20f - 10f, jointRotZ = s * (8f + k * 10f),
                    sx = 0.14f, sy = 0.36f, sz = 0.14f, r = 0.32f, g = 0.20f, b = 0.58f, mat = MaterialPreset.SCALES_BONE
                )
            }
        }
        // Massive curling Kraken sea-tentacles emerging behind the cultist's back
        for (i in 0..3) {
            val ang = (i - 1.5f) * 34f
            val wave = sin(t * 4.2f + i * 1.1f) * 18f
            ctx.drawLocalPivoted(
                ctx.tentacleMesh, x, 0f, z, yaw, scale,
                pivotX = (i - 1.5f) * 0.16f, pivotY = 0.85f + y, pivotZ = backShift - 0.16f,
                jointRotY = 180f + ang, jointRotX = -115f + wave,
                sx = 0.42f, sy = 0.92f, sz = 0.42f, r = 0.38f, g = 0.22f, b = 0.66f, emissive = 0.24f, mat = MaterialPreset.SCALES_BONE
            )
        }
        // Abyssal Trident in right hand
        ctx.drawLocalPivoted(
            ctx.columnMesh, x, 0f, z, yaw, scale,
            pivotX = 0.32f, pivotY = 0.92f + y, pivotZ = backShift + 0.30f,
            jointRotX = -castPose * 32f, offsetY = 0.38f,
            sx = 0.036f, sy = 1.65f, sz = 0.036f, r = 0.20f, g = 0.48f, b = 0.86f, mat = MaterialPreset.METAL_STEEL
        )
        for (p in -1..1) {
            ctx.drawLocal(ctx.bladeMesh, x, 0f, z, yaw, scale, 0.32f + p * 0.10f, 1.98f + y, backShift + 0.30f, 0.045f, 0.28f, 0.045f, r = 0.45f, g = 0.94f, b = 1.0f, emissive = 0.82f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    private fun drawCinderHound(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 6.5f)
        val lunge = castPose * 0.24f - hitRecoil * 0.14f
        // Muscular quadruped hound body + lava spine ridge + 4 articulated hound legs
        ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0f, z, yaw, scale, 0f, 0.66f, backShift + lunge, 0.72f, 0.68f, 0.62f, r = 0.22f, g = 0.12f, b = 0.12f, emissive = 0.18f + hitGlow, mat = MaterialPreset.LAVA, secR = 1.0f, secG = 0.46f, secB = 0.10f)
        for (i in -1..1) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, 0f, 0.96f, backShift + lunge + i * 0.24f, 0.075f, 0.24f, 0.095f, rotX = -22f, r = 1.0f, g = 0.48f, b = 0.10f, emissive = 0.82f + castGlow, mat = MaterialPreset.LAVA)
        }
        for (lx in listOf(-0.20f, 0.20f)) {
            for (lz in listOf(-0.36f, 0.34f)) {
                val swing = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * gait * 24f
                ctx.drawLocalPivoted(
                    ctx.animalLegMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.56f, pivotZ = backShift + lunge + lz,
                    jointRotX = swing, sx = 0.095f, sy = 0.56f, sz = 0.095f,
                    r = 0.22f, g = 0.12f, b = 0.12f, mat = MaterialPreset.METAL_OBSIDIAN
                )
            }
        }
        // Sculpted canine snout head + glowing magma eyes + swept hound ears + flaming whip tail
        ctx.drawLocal(ctx.canineHeadMesh, x, 0f, z, yaw, scale, 0f, 0.96f, backShift + lunge + 0.58f, 0.23f, 0.23f, 0.28f, rotX = -4f - castPose * 12f, r = 0.26f, g = 0.14f, b = 0.13f, mat = MaterialPreset.METAL_OBSIDIAN)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.095f, 1.01f, backShift + lunge + 0.72f, 0.036f, 0.028f, 0.022f, r = 1.0f, g = 0.68f, b = 0.12f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.13f, 1.18f, backShift + lunge + 0.46f, 0.055f, 0.24f, 0.065f, rotX = -24f, rotZ = -s * 20f, r = 1.0f, g = 0.46f, b = 0.10f, emissive = 0.72f, mat = MaterialPreset.LAVA)
        }
        ctx.drawLocalPivoted(
            ctx.tentacleMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.78f, pivotZ = backShift + lunge - 0.52f,
            jointRotY = 180f + sin(t * 7f) * 24f, jointRotX = -124f,
            sx = 0.28f, sy = 0.56f, sz = 0.28f,
            r = 1.0f, g = 0.46f, b = 0.10f, emissive = 0.78f, mat = MaterialPreset.LAVA
        )
    }

    private fun drawObsidianKnight(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val slam = castPose * 48f
        // Armored obsidian titan with sculpted greaves, plate pauldrons (no round balls!), magma chest core, horned helm, greatsword
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanThighMesh, x, 0f, z, yaw, scale, s * 0.155f, 0.84f, backShift, 0.115f, 0.42f, 0.115f, r = 0.16f, g = 0.13f, b = 0.17f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawLocal(ctx.humanShinBootMesh, x, 0f, z, yaw, scale, s * 0.155f, 0.42f, backShift, 0.120f, 0.42f, 0.125f, r = 0.20f, g = 0.15f, b = 0.16f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawLocal(ctx.humanBootFootMesh, x, 0f, z, yaw, scale, s * 0.155f, 0.06f, backShift, 0.16f, 0.12f, 0.20f, r = 0.14f, g = 0.12f, b = 0.15f, mat = MaterialPreset.METAL_OBSIDIAN)
        }
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.88f, backShift, 0.34f, 0.52f, 0.28f, r = 0.16f, g = 0.12f, b = 0.16f, emissive = hitGlow, mat = MaterialPreset.METAL_OBSIDIAN, secR = 1.0f, secG = 0.46f, secB = 0.12f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.84f, backShift, 0.35f, 0.72f, 0.26f, r = 0.18f, g = 0.14f, b = 0.16f, emissive = hitGlow, mat = MaterialPreset.METAL_OBSIDIAN, secR = 1.0f, secG = 0.46f, secB = 0.12f)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.32f, backShift + 0.24f, 0.12f, 0.20f, 0.06f, r = 1.0f, g = 0.46f, b = 0.10f, emissive = 0.92f + castGlow, mat = MaterialPreset.LAVA)
        // Armored horned knight helm with glowing slit visor
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.76f, backShift, 0.22f, 0.24f, 0.22f, r = 0.18f, g = 0.14f, b = 0.16f, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, 1.74f, backShift, 0.31f, 0.28f, 0.31f, r = 0.14f, g = 0.12f, b = 0.16f, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.79f, backShift + 0.21f, 0.20f, 0.04f, 0.04f, r = 1.0f, g = 0.56f, b = 0.12f, emissive = 0.96f, mat = MaterialPreset.LAVA)

        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.22f, 1.98f, backShift, 0.065f, 0.32f, 0.065f, rotZ = -s * 28f, r = 1.0f, g = 0.46f, b = 0.12f, emissive = 0.55f, mat = MaterialPreset.LAVA)
            // Layered armored shoulder plates (scarabShellMesh) instead of round ball pauldrons
            ctx.drawLocal(ctx.scarabShellMesh, x, 0f, z, yaw, scale, s * 0.38f, 1.54f, backShift, 0.22f, 0.20f, 0.22f, rotZ = -s * 32f, r = 0.24f, g = 0.14f, b = 0.14f, mat = MaterialPreset.METAL_OBSIDIAN)
            val armA = -18f - slam
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.37f, pivotY = 1.48f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 10f,
                sx = 0.105f, sy = 0.34f, sz = 0.105f, r = 0.18f, g = 0.14f, b = 0.16f, mat = MaterialPreset.METAL_OBSIDIAN
            )
            val rad = Math.toRadians(armA.toDouble())
            val elY = 1.48f - cos(rad).toFloat() * 0.34f
            val elZ = backShift - sin(rad).toFloat() * 0.34f
            val foreA = armA - 22f
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.39f, pivotY = elY, pivotZ = elZ,
                jointRotX = foreA, jointRotZ = s * 6f,
                sx = 0.105f, sy = 0.34f, sz = 0.105f, r = 0.24f, g = 0.14f, b = 0.14f, mat = MaterialPreset.METAL_OBSIDIAN
            )
            if (s > 0f) {
                val fRad = Math.toRadians(foreA.toDouble())
                val haY = elY - cos(fRad).toFloat() * 0.34f
                val haZ = elZ - sin(fRad).toFloat() * 0.34f
                ctx.drawLocalPivoted(
                    ctx.bladeMesh, x, 0f, z, yaw, scale,
                    pivotX = 0.40f, pivotY = haY, pivotZ = haZ,
                    jointRotX = foreA + 76f, offsetY = 0.54f,
                    sx = 0.095f, sy = 1.24f, sz = 0.18f, r = 1.0f, g = 0.46f, b = 0.12f, emissive = 0.58f + castGlow, mat = MaterialPreset.LAVA
                )
            }
        }
    }

    private fun drawGlacierYeti(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.5f)
        // Massive hulking snow-yeti with thick fur legs, hunching broad fur torso, jagged ice shoulder spikes, fanged beast head
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.animalLegMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.72f, pivotZ = backShift,
                jointRotX = s * sway * 16f, sx = 0.15f, sy = 0.72f, sz = 0.15f,
                r = 0.74f, g = 0.86f, b = 0.98f, mat = MaterialPreset.FUR
            )
            val armA = -24f - castPose * 58f + s * sway * 14f
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.42f, pivotY = 1.40f, pivotZ = backShift,
                jointRotX = armA, jointRotZ = s * 14f,
                sx = 0.135f, sy = 0.40f, sz = 0.135f, r = 0.78f, g = 0.89f, b = 0.99f, mat = MaterialPreset.FUR
            )
            val rad = Math.toRadians(armA.toDouble())
            val elY = 1.40f - cos(rad).toFloat() * 0.40f
            val elZ = backShift - sin(rad).toFloat() * 0.40f
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = elY, pivotZ = elZ,
                jointRotX = armA - 22f, jointRotZ = s * 8f,
                sx = 0.140f, sy = 0.38f, sz = 0.140f, r = 0.70f, g = 0.84f, b = 0.98f, emissive = castGlow * 0.3f, mat = MaterialPreset.FUR
            )
            // Ice crystal spines on shoulders & brow
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, s * 0.32f, 1.56f, backShift - 0.08f, 0.10f, 0.26f, 0.10f, rotZ = -s * 28f, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.58f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.74f, backShift, 0.42f, 0.76f, 0.32f, rotX = 12f, r = 0.82f, g = 0.92f, b = 1.0f, emissive = hitGlow, mat = MaterialPreset.FUR)
        ctx.drawLocal(ctx.felineHeadMesh, x, 0f, z, yaw, scale, 0f, 1.66f, backShift + 0.12f, 0.27f, 0.26f, 0.26f, r = 0.80f, g = 0.90f, b = 0.99f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.19f, 1.92f, backShift + 0.04f, 0.068f, 0.28f, 0.068f, rotZ = -s * 22f, r = 0.34f, g = 0.88f, b = 1.0f, emissive = 0.52f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.092f, 1.70f, backShift + 0.33f, 0.034f, 0.026f, 0.020f, r = 0.24f, g = 0.88f, b = 1.0f, emissive = 0.96f, mat = MaterialPreset.ICE_CRYSTAL)
        }
    }

    private fun drawFrostMonarch(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.9f
        val wingBeat = sin(t * 5.2f) * 20f
        ctx.drawLocal(ctx.humanCoatSkirtMesh, x, 0f, z, yaw, scale, 0f, 0.82f + y, backShift, 0.34f, 0.80f, 0.32f, r = 0.22f, g = 0.54f, b = 0.88f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE, secR = 0.72f, secG = 0.96f, secB = 1.0f)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.80f + y, backShift, 0.27f, 0.62f, 0.22f, r = 0.50f, g = 0.82f, b = 0.98f, mat = MaterialPreset.ICE_CRYSTAL, secR = 0.90f, secG = 0.98f, secB = 1.0f)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift, 0.20f, 0.22f, 0.20f, r = 0.76f, g = 0.92f, b = 1.0f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.hairStyleMeshes[1], x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift, 0.205f, 0.225f, 0.205f, r = 0.88f, g = 0.96f, b = 1.0f, mat = MaterialPreset.ICE_CRYSTAL)
        for (i in -2..2) {
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, i * 0.08f, 1.96f + y, backShift + 0.04f, 0.048f, 0.22f, 0.048f, r = 0.45f, g = 0.94f, b = 1.0f, emissive = 0.74f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.062f, 1.68f + y, backShift + 0.17f, 0.028f, 0.020f, 0.016f, r = 0.55f, g = 0.98f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.ICE_CRYSTAL)
            val sweep = 16f + wingBeat
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 1.38f + y, pivotZ = backShift - 0.14f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 18f,
                sx = 0.74f, sy = 0.58f, sz = 0.20f,
                r = 0.45f, g = 0.88f, b = 1.0f, a = 0.84f, emissive = 0.55f + castGlow, mat = MaterialPreset.ICE_CRYSTAL
            )
            ctx.drawLocalPivoted(
                ctx.humanUpperArmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.27f, pivotY = 1.36f + y, pivotZ = backShift,
                jointRotX = -32f - castPose * 50f, jointRotZ = s * 12f,
                sx = 0.078f, sy = 0.28f, sz = 0.078f, r = 0.60f, g = 0.90f, b = 1.0f, mat = MaterialPreset.ICE_CRYSTAL
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.12f + y, pivotZ = backShift + 0.14f,
                jointRotX = -46f - castPose * 50f, sx = 0.075f, sy = 0.26f, sz = 0.075f,
                r = 0.72f, g = 0.94f, b = 1.0f, mat = MaterialPreset.ICE_CRYSTAL
            )
        }
    }

    private fun drawAstralConstruct(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        // Starforged Sentinel: floating astrolabe rings + faceted crystal core + sculpted sentinel armor plates + hooded helm
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 75f, scale, 0f, 0.94f + y, backShift, 0.54f, 0.54f, 0.54f, r = 0.96f, g = 0.78f, b = 0.25f, emissive = 0.58f + castGlow, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.scarabShellMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift, 0.34f, 0.48f, 0.30f, r = 0.28f, g = 0.24f, b = 0.62f, emissive = 0.22f + hitGlow, mat = MaterialPreset.METAL_STEEL)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, -t * 55f, scale, 0f, 1.22f + y, backShift + 0.20f, 0.14f, 0.24f, 0.10f, r = 0.48f, g = 0.94f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.hoodCowlMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift, 0.26f, 0.26f, 0.26f, r = 0.92f, g = 0.76f, b = 0.24f, emissive = 0.36f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 90f, scale, 0f, 1.76f + y, backShift + 0.08f, 0.13f, 0.22f, 0.13f, r = 0.98f, g = 0.84f, b = 0.32f, emissive = 0.85f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.featheredWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotY = if (s < 0f) 180f - 18f else 18f, jointRotZ = 24f + castPose * 18f,
                sx = 0.42f, sy = 0.24f, sz = 0.14f, r = 0.96f, g = 0.80f, b = 0.26f, emissive = 0.48f, mat = MaterialPreset.METAL_GOLD
            )
            ctx.drawLocalPivoted(
                ctx.humanForearmMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.40f, pivotY = 1.20f + y, pivotZ = backShift + 0.06f,
                jointRotX = -32f - castPose * 52f, jointRotZ = s * 12f,
                sx = 0.090f, sy = 0.34f, sz = 0.090f, r = 0.48f, g = 0.38f, b = 0.86f, emissive = 0.35f + castGlow, mat = MaterialPreset.METAL_STEEL
            )
        }
    }

    private fun drawVoidDragon(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.4f
        val flap = sin(t * 5.8f) * 26f
        // Four-legged winged Eclipse Dragon with muscular quadruped torso, clawed dragon legs, fierce dragon head, and massive bat wings
        ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0f, z, yaw, scale, 0f, 0.82f + y, backShift, 0.88f, 0.78f, 0.74f, rotX = -10f, r = 0.16f, g = 0.11f, b = 0.30f, emissive = 0.22f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        for (lx in listOf(-0.24f, 0.24f)) {
            for (lz in listOf(-0.40f, 0.38f)) {
                ctx.drawLocalPivoted(
                    ctx.animalLegMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.66f + y, pivotZ = backShift + lz,
                    jointRotX = sin(t * 4f + lz * 5f) * 10f,
                    sx = 0.115f, sy = 0.66f, sz = 0.115f, r = 0.14f, g = 0.10f, b = 0.26f, mat = MaterialPreset.SCALES_BONE
                )
            }
        }
        // Sinuous dragon neck + sculpted horned dragon head + glowing eclipse eyes
        ctx.drawLocal(ctx.humanUpperArmMesh, x, 0f, z, yaw, scale, 0f, 1.38f + y, backShift + 0.62f, 0.17f, 0.44f, 0.17f, rotX = 152f, r = 0.18f, g = 0.12f, b = 0.34f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.dragonHeadMesh, x, 0f, z, yaw, scale, 0f, 1.56f + y, backShift + 0.80f, 0.26f, 0.24f, 0.34f, rotX = -6f - castPose * 14f, r = 0.22f, g = 0.14f, b = 0.42f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.humanEyeMesh, x, 0f, z, yaw, scale, s * 0.11f, 1.62f + y, backShift + 1.00f, 0.040f, 0.030f, 0.022f, r = 0.84f, g = 0.32f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val sweep = 18f + flap
            ctx.drawLocalPivoted(
                ctx.dragonWingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 1.08f + y, pivotZ = backShift + 0.10f,
                jointRotY = if (s < 0f) 180f - sweep else sweep, jointRotZ = 20f,
                sx = 1.15f, sy = 0.72f, sz = 0.32f,
                r = 0.56f, g = 0.20f, b = 0.94f, a = 0.90f, emissive = 0.48f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        ctx.drawLocalPivoted(
            ctx.tentacleMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.86f + y, pivotZ = backShift - 0.62f,
            jointRotY = 180f + sin(t * 4.2f) * 20f, jointRotX = -115f,
            sx = 0.46f, sy = 1.05f, sz = 0.46f, r = 0.16f, g = 0.11f, b = 0.30f, mat = MaterialPreset.SCALES_BONE
        )
    }

    private fun drawTrainingDummy(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val rock = sin(t * 2.2f) * 2.5f + sin(t * 14f) * hitRecoil * 14f
        val leanBack = -hitRecoil * 18f
        ctx.drawLocal(ctx.groundDiscMesh, x, 0f, z, yaw, scale, 0f, 0.06f, backShift, 0.60f, 0.12f, 0.60f, r = 0.42f, g = 0.28f, b = 0.16f, mat = MaterialPreset.WOOD_POLISHED)
        ctx.drawLocal(ctx.columnMesh, x, 0f, z, yaw, scale, 0f, 0.72f, backShift, 0.14f, 1.38f, 0.14f, rotX = leanBack * 0.3f, rotZ = rock * 0.3f, r = 0.48f, g = 0.32f, b = 0.18f, mat = MaterialPreset.WOOD_BARK)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.34f, backShift, 0.98f, 0.13f, 0.13f, rotX = leanBack, rotZ = rock, r = 0.54f, g = 0.36f, b = 0.20f, emissive = hitGlow * 0.25f, mat = MaterialPreset.WOOD_POLISHED)
        ctx.drawLocal(ctx.humanTorsoMesh, x, 0f, z, yaw, scale, 0f, 0.86f, backShift, 0.28f, 0.62f, 0.23f, rotX = leanBack, rotZ = rock, r = 0.86f, g = 0.70f, b = 0.40f, emissive = hitGlow * 0.45f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, yaw, scale, 0f, 1.22f, backShift + 0.22f, 0.25f, 0.25f, 0.25f, rotX = 90f + leanBack, rotZ = rock, r = 0.95f, g = 0.24f, b = 0.18f, emissive = 0.35f + hitGlow, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.22f, backShift + 0.24f, 0.08f, 0.08f, 0.04f, r = 1.0f, g = 0.85f, b = 0.24f, emissive = 0.58f + hitGlow, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.humanHeadMesh, x, 0f, z, yaw, scale, 0f, 1.66f, backShift, 0.19f, 0.21f, 0.19f, rotX = leanBack, rotZ = rock, r = 0.88f, g = 0.74f, b = 0.46f, emissive = hitGlow * 0.35f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.wizardHatMesh, x, 0f, z, yaw, scale, 0f, 1.94f, backShift - 0.02f, 0.40f, 0.42f, 0.40f, rotX = leanBack, rotZ = rock, r = 0.26f, g = 0.32f, b = 0.68f, mat = MaterialPreset.SILK_ROBE)
    }
}
