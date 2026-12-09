package com.example.world3d

import com.example.model.MagicSchool
import com.example.model.SpellKind
import kotlin.math.PI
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
            "rotting_fodder" -> drawRottingFodder(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow)
            "skeletal_pirate" -> drawSkeletalPirate(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "kraken_cultist" -> drawKrakenCultist(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "cinder_hound" -> drawCinderHound(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "obsidian_knight" -> drawObsidianKnight(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "glacier_yeti" -> drawGlacierYeti(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "frost_monarch" -> drawFrostMonarch(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "astral_construct" -> drawAstralConstruct(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "void_dragon" -> drawDragonForm(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow, isAstral = false)

            "thorny_dryad" -> drawThornyDryad(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "mossback_golem" -> drawMossbackGolem(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "dune_sphinx" -> drawDuneSphinx(ctx, x, z, effYaw, t, effScale, backShift, hitGlow, castGlow)
            "sunscarab_lord" -> drawSunscarabLord(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "brass_automaton" -> drawBrassAutomaton(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "clockwork_overlord" -> drawClockworkOverlord(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)

            "marsh_banshee" -> EnemyModelsHigh3D.drawMarshBanshee(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, hitGlow, castGlow)
            "dread_lich" -> EnemyModelsHigh3D.drawDreadLich(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "tempest_serpent" -> EnemyModelsHigh3D.drawTempestSerpent(ctx, x, z, effYaw, t, effScale, backShift, hitGlow, castGlow)
            "storm_leviathan" -> EnemyModelsHigh3D.drawStormLeviathan(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "eclipse_weaver" -> EnemyModelsHigh3D.drawEclipseWeaver(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "astral_archon" -> drawDragonForm(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow, isAstral = true)
            "celestial_titan" -> EnemyModelsHigh3D.drawCelestialTitan(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)

            "alley_trickster" -> EnemyModelsHigh3D.drawAlleyTrickster(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "meadow_spriggan" -> EnemyModelsHigh3D.drawMeadowSpriggan(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "storm_sprite" -> EnemyModelsHigh3D.drawStormSprite(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, hitGlow, castGlow)
            "ember_elemental" -> EnemyModelsHigh3D.drawEmberElemental(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "ice_wisp" -> EnemyModelsHigh3D.drawIceWisp(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, hitGlow, castGlow)
            "void_acolyte" -> EnemyModelsHigh3D.drawVoidAcolyte(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "jungle_stalker" -> EnemyModelsHigh3D.drawJungleStalker(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, effHitRecoil, hitGlow, castGlow)
            "sand_golem" -> EnemyModelsHigh3D.drawSandGolem(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow)
            "steam_sentinel" -> EnemyModelsHigh3D.drawSteamSentinel(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)
            "bog_reaper" -> EnemyModelsHigh3D.drawBogReaper(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "reef_krakeling" -> EnemyModelsHigh3D.drawReefKrakeling(ctx, x, z, effYaw, t, effScale, aliveFloat, backShift, effCastPose, hitGlow, castGlow)
            "comet_colossus" -> EnemyModelsHigh3D.drawCometColossus(ctx, x, z, effYaw, t, effScale, backShift, effCastPose, hitGlow, castGlow)

            else -> {
                ctx.drawLocal(ctx.sphereMesh, x, 0f, z, effYaw, effScale, 0f, 1.0f + aliveFloat, backShift, 0.35f, 0.45f, 0.35f, r = school.r, g = school.g, b = school.b, emissive = hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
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
                0f, 2.38f + aliveFloat * 0.5f, 0f,
                sx = 0.50f, sy = 0.45f, sz = 0.50f,
                r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.60f, mat = MaterialPreset.METAL_GOLD
            )
            ctx.drawLocal(
                ctx.diamondMesh, x, 0f, z, -t * 110f, effScale,
                0f, 2.58f + aliveFloat * 0.5f, 0f,
                sx = 0.14f, sy = 0.24f, sz = 0.14f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    private fun drawLostSoul(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.72f + floatBob
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.34f, 1.08f, 0.34f, rotX = 180f - hitRecoil * 14f, r = 0.22f, g = 0.28f, b = 0.56f, a = 0.90f, emissive = 0.35f + hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.capeMesh, x, 0f, z, yaw, scale, 0f, y + 0.16f, backShift - 0.18f, 0.48f, 0.92f, 0.45f, rotX = -12f, r = 0.16f, g = 0.20f, b = 0.44f, a = 0.82f, emissive = 0.22f, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, y + 0.54f, backShift, 0.23f, 0.27f, 0.24f, r = 0.38f, g = 0.46f, b = 0.78f, a = 0.94f, emissive = 0.42f + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.075f, y + 0.56f, backShift + 0.21f, 0.036f, 0.032f, 0.025f, r = 0.4f, g = 0.96f, b = 1f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = y + 0.32f, pivotZ = backShift,
                jointRotX = -32f - castPose * 55f, jointRotZ = s * 22f,
                offsetY = -0.20f, sx = 0.068f, sy = 0.44f, sz = 0.068f,
                r = 0.35f, g = 0.42f, b = 0.72f, a = 0.9f, emissive = 0.32f + castGlow, mat = MaterialPreset.CLOTH
            )
        }
    }

    private fun drawDarkFairy(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 1.02f + floatBob * 1.4f
        val wingFlap = sin(t * 15f) * 34f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, y - 0.14f, backShift, 0.22f, 0.48f, 0.22f, r = 0.34f, g = 0.15f, b = 0.48f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, y + 0.14f, backShift, 0.15f, 0.26f, 0.12f, r = 0.42f, g = 0.18f, b = 0.58f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, y + 0.34f, backShift, 0.15f, 0.17f, 0.15f, r = 0.85f, g = 0.80f, b = 0.92f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, y + 0.54f, backShift, 0.18f, 0.26f, 0.18f, r = 0.20f, g = 0.10f, b = 0.34f, mat = MaterialPreset.SILK_ROBE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.055f, y + 0.36f, backShift + 0.14f, 0.026f, 0.026f, 0.02f, r = 0.92f, g = 0.35f, b = 1.0f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val fairySweep = 16f + wingFlap
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.07f, pivotY = y + 0.18f, pivotZ = backShift - 0.08f,
                jointRotY = if (s < 0f) 180f - fairySweep else fairySweep, jointRotZ = 14f,
                sx = 0.55f, sy = 0.30f, sz = 0.18f,
                r = 0.72f, g = 0.22f, b = 0.95f, a = 0.84f, emissive = 0.58f + castGlow + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL
            )
            val lowerSweep = 16f + wingFlap * 0.85f
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.06f, pivotY = y + 0.04f, pivotZ = backShift - 0.08f,
                jointRotY = if (s < 0f) 180f - lowerSweep else lowerSweep, jointRotZ = -22f,
                sx = 0.36f, sy = 0.20f, sz = 0.14f,
                r = 0.56f, g = 0.18f, b = 0.82f, a = 0.80f, emissive = 0.45f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
    }

    private fun drawRottingFodder(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val shamble = sin(t * 3.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = 0.62f, pivotZ = backShift,
                jointRotX = s * shamble * 14f, offsetY = -0.31f,
                sx = 0.095f, sy = 0.64f, sz = 0.095f, r = 0.24f, g = 0.30f, b = 0.22f, mat = MaterialPreset.CLOTH
            )
        }
        ctx.drawLocalPivoted(
            ctx.torsoMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.68f, pivotZ = backShift,
            jointRotX = 14f - hitRecoil * 16f, jointRotZ = shamble * 6f,
            offsetY = 0.34f, sx = 0.26f, sy = 0.68f, sz = 0.20f,
            r = 0.26f, g = 0.40f, b = 0.24f, emissive = hitGlow, mat = MaterialPreset.CLOTH
        )
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.48f, backShift + 0.12f, 0.20f, 0.24f, 0.21f, r = 0.38f, g = 0.52f, b = 0.32f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.068f, 1.50f, backShift + 0.29f, 0.032f, 0.032f, 0.025f, r = 0.72f, g = 1.0f, b = 0.30f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.28f, pivotY = 1.24f, pivotZ = backShift + 0.06f,
                jointRotX = -75f - castPose * 25f + s * shamble * 12f,
                offsetY = -0.26f, sx = 0.080f, sy = 0.54f, sz = 0.080f,
                r = 0.36f, g = 0.48f, b = 0.28f, mat = MaterialPreset.SCALES_BONE
            )
        }
    }

    private fun drawSkeletalPirate(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float
    ) {
        val sw = sin(t * 4.2f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.13f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * sw * 14f, offsetY = -0.33f,
                sx = 0.072f, sy = 0.66f, sz = 0.072f, r = 0.86f, g = 0.82f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.04f, backShift, 0.23f, 0.62f, 0.18f, r = 0.20f, g = 0.26f, b = 0.42f, emissive = hitGlow, mat = MaterialPreset.CLOTH)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.04f, backShift + 0.14f, 0.18f, 0.50f, 0.05f, r = 0.88f, g = 0.84f, b = 0.72f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.54f, backShift, 0.20f, 0.23f, 0.21f, r = 0.90f, g = 0.86f, b = 0.75f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.76f, backShift, 0.50f, 0.07f, 0.44f, r = 0.16f, g = 0.14f, b = 0.26f, mat = MaterialPreset.LEATHER)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.92f, backShift, 0.30f, 0.25f, 0.30f, r = 0.22f, g = 0.20f, b = 0.36f, mat = MaterialPreset.CLOTH)
        val rightArmAngle = -65f - castPose * 45f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.56f, backShift + 0.19f, 0.036f, 0.036f, 0.028f, r = 0.35f, g = 0.85f, b = 1.0f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val armA = if (s > 0f) rightArmAngle else s * sw * 14f
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.28f, pivotZ = backShift,
                jointRotX = armA, offsetY = -0.22f,
                sx = 0.068f, sy = 0.48f, sz = 0.068f, r = 0.86f, g = 0.82f, b = 0.72f, mat = MaterialPreset.SCALES_BONE
            )
        }
        val pirateArmRad = Math.toRadians(rightArmAngle.toDouble())
        val pirateHandY = 1.28f - cos(pirateArmRad).toFloat() * 0.44f
        val pirateHandZ = backShift - sin(pirateArmRad).toFloat() * 0.44f
        // Forged Cutlass anchored cleanly to the animated right hand
        ctx.drawLocalPivoted(
            ctx.bladeMesh, x, 0f, z, yaw, scale,
            pivotX = 0.26f, pivotY = pirateHandY, pivotZ = pirateHandZ,
            jointRotX = 52f - castPose * 32f,
            offsetY = 0.34f, sx = 0.06f, sy = 0.78f, sz = 0.11f, r = 0.82f, g = 0.88f, b = 0.96f, emissive = 0.22f, mat = MaterialPreset.METAL_STEEL
        )
    }

    private fun drawKrakenCultist(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f + y, backShift, 0.42f, 0.84f, 0.42f, r = 0.26f, g = 0.14f, b = 0.44f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift, 0.26f, 0.58f, 0.24f, r = 0.32f, g = 0.16f, b = 0.54f, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift, 0.24f, 0.29f, 0.26f, r = 0.34f, g = 0.24f, b = 0.62f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.68f + y, backShift + 0.23f, 0.042f, 0.042f, 0.03f, r = 0.4f, g = 0.92f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = -45f - castPose * 45f, jointRotZ = s * 22f,
                offsetY = -0.25f, sx = 0.088f, sy = 0.52f, sz = 0.088f,
                r = 0.34f, g = 0.24f, b = 0.62f, emissive = castGlow, mat = MaterialPreset.SILK_ROBE
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.08f, pivotY = 1.46f + y, pivotZ = backShift + 0.24f,
                jointRotX = sin(t * 4f + s) * 18f,
                offsetY = -0.18f, sx = 0.044f, sy = 0.36f, sz = 0.044f, r = 0.30f, g = 0.18f, b = 0.52f, mat = MaterialPreset.SCALES_BONE
            )
        }
        for (i in 0..3) {
            val ang = (i - 1.5f) * 32f
            val wave = sin(t * 4.5f + i) * 18f
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = sin(i.toFloat()) * 0.16f, pivotY = 0.45f + y, pivotZ = backShift - 0.34f,
                jointRotY = ang, jointRotX = -55f + wave,
                offsetZ = -0.34f, sx = 0.072f, sy = 0.72f, sz = 0.072f,
                r = 0.40f, g = 0.22f, b = 0.68f, emissive = 0.22f, mat = MaterialPreset.SCALES_BONE
            )
        }
    }

    private fun drawCinderHound(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 6.5f)
        val lunge = castPose * 0.22f - hitRecoil * 0.15f
        ctx.drawLocal(ctx.capsuleMesh, x, 0f, z, yaw, scale, 0f, 0.72f, backShift + lunge, 0.24f, 0.96f, 0.26f, rotX = 90f, r = 0.22f, g = 0.12f, b = 0.12f, emissive = hitGlow, mat = MaterialPreset.LAVA)
        for (i in -1..1) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, 0f, 1.00f, backShift + lunge + i * 0.24f, 0.10f, 0.26f, 0.10f, r = 1.0f, g = 0.46f, b = 0.12f, emissive = 0.78f + castGlow, mat = MaterialPreset.LAVA)
        }
        for (lx in listOf(-0.20f, 0.20f)) {
            for (lz in listOf(-0.34f, 0.34f)) {
                val swing = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * gait * 22f
                ctx.drawLocalPivoted(
                    ctx.capsuleMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.56f, pivotZ = backShift + lunge + lz,
                    jointRotX = swing, offsetY = -0.28f,
                    sx = 0.10f, sy = 0.56f, sz = 0.10f, r = 0.24f, g = 0.13f, b = 0.12f, mat = MaterialPreset.METAL_OBSIDIAN
                )
            }
        }
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 0.96f, backShift + lunge + 0.54f, 0.22f, 0.22f, 0.28f, r = 0.26f, g = 0.14f, b = 0.13f, mat = MaterialPreset.METAL_OBSIDIAN)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.10f, 1.02f, backShift + lunge + 0.75f, 0.042f, 0.042f, 0.03f, r = 1.0f, g = 0.65f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.14f, 1.22f, backShift + lunge + 0.46f, 0.07f, 0.24f, 0.07f, rotZ = s * 18f, r = 0.98f, g = 0.42f, b = 0.10f, emissive = 0.65f, mat = MaterialPreset.LAVA)
        }
        ctx.drawLocalPivoted(
            ctx.hornMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.80f, pivotZ = backShift + lunge - 0.48f,
            jointRotY = sin(t * 7f) * 26f, jointRotX = -52f,
            offsetY = 0.22f, sx = 0.11f, sy = 0.48f, sz = 0.11f,
            r = 1.0f, g = 0.45f, b = 0.10f, emissive = 0.75f, mat = MaterialPreset.LAVA
        )
    }

    private fun drawObsidianKnight(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val slam = castPose * 48f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.capsuleMesh, x, 0f, z, yaw, scale, s * 0.18f, 0.42f, backShift, 0.13f, 0.84f, 0.13f, r = 0.16f, g = 0.14f, b = 0.18f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.42f, 1.50f, backShift, 0.22f, 0.22f, 0.22f, r = 0.28f, g = 0.14f, b = 0.12f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.46f, 1.72f, backShift, 0.07f, 0.24f, 0.07f, rotZ = -s * 24f, r = 1.0f, g = 0.46f, b = 0.12f, emissive = 0.45f, mat = MaterialPreset.LAVA)
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.42f, pivotY = 1.46f, pivotZ = backShift,
                jointRotX = -15f - slam, offsetY = -0.34f,
                sx = 0.12f, sy = 0.68f, sz = 0.12f, r = 0.18f, g = 0.14f, b = 0.16f, mat = MaterialPreset.METAL_OBSIDIAN
            )
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.36f, 0.78f, 0.26f, r = 0.16f, g = 0.13f, b = 0.15f, emissive = hitGlow, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.22f, backShift + 0.295f, 0.14f, 0.22f, 0.08f, r = 1.0f, g = 0.42f, b = 0.10f, emissive = 0.88f + castGlow, mat = MaterialPreset.LAVA)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.76f, backShift, 0.22f, 0.26f, 0.22f, r = 0.20f, g = 0.16f, b = 0.18f, mat = MaterialPreset.METAL_OBSIDIAN)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.78f, backShift + 0.21f, 0.22f, 0.05f, 0.04f, r = 1.0f, g = 0.56f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.LAVA)
        val knightArmRad = Math.toRadians((-15f - slam).toDouble())
        val knightHandY = 1.46f - cos(knightArmRad).toFloat() * 0.64f
        val knightHandZ = backShift - sin(knightArmRad).toFloat() * 0.64f
        ctx.drawLocalPivoted(
            ctx.bladeMesh, x, 0f, z, yaw, scale,
            pivotX = 0.42f, pivotY = knightHandY, pivotZ = knightHandZ,
            jointRotX = 55f - slam, offsetY = 0.50f,
            sx = 0.09f, sy = 1.18f, sz = 0.18f, r = 1.0f, g = 0.44f, b = 0.12f, emissive = 0.55f + castGlow, mat = MaterialPreset.METAL_GOLD
        )
    }

    private fun drawGlacierYeti(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float
    ) {
        val sway = sin(t * 3.5f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = 0.60f, pivotZ = backShift,
                jointRotX = s * sway * 16f, offsetY = -0.30f,
                sx = 0.15f, sy = 0.60f, sz = 0.15f, r = 0.72f, g = 0.84f, b = 0.96f, mat = MaterialPreset.FUR
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.42f, pivotY = 1.38f, pivotZ = backShift,
                jointRotX = -22f - castPose * 58f + s * sway * 14f,
                offsetY = -0.36f, sx = 0.14f, sy = 0.72f, sz = 0.14f, r = 0.76f, g = 0.88f, b = 0.98f, mat = MaterialPreset.FUR
            )
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.22f, 1.96f, backShift, 0.08f, 0.28f, 0.08f, rotZ = s * 20f, r = 0.30f, g = 0.84f, b = 1.0f, emissive = 0.48f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.10f, backShift, 0.44f, 0.68f, 0.36f, r = 0.82f, g = 0.91f, b = 0.99f, emissive = hitGlow, mat = MaterialPreset.FUR)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift + 0.06f, 0.27f, 0.26f, 0.26f, r = 0.78f, g = 0.88f, b = 0.98f, mat = MaterialPreset.FUR)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.75f, backShift + 0.29f, 0.042f, 0.042f, 0.03f, r = 0.22f, g = 0.85f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.ICE_CRYSTAL)
        }
    }

    private fun drawFrostMonarch(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.9f
        val wingBeat = sin(t * 5.2f) * 20f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.62f + y, backShift, 0.48f, 0.96f, 0.48f, r = 0.22f, g = 0.54f, b = 0.88f, emissive = hitGlow, mat = MaterialPreset.SILK_ROBE)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.28f + y, backShift, 0.29f, 0.62f, 0.24f, r = 0.52f, g = 0.82f, b = 0.98f, mat = MaterialPreset.ICE_CRYSTAL)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.78f + y, backShift, 0.21f, 0.24f, 0.21f, r = 0.76f, g = 0.92f, b = 1.0f, mat = MaterialPreset.SKIN)
        for (i in -2..2) {
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, i * 0.08f, 2.08f + y, backShift, 0.055f, 0.22f, 0.055f, r = 0.45f, g = 0.94f, b = 1.0f, emissive = 0.7f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, 1.80f + y, backShift + 0.19f, 0.038f, 0.038f, 0.03f, r = 0.55f, g = 0.98f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.ICE_CRYSTAL)
            val monarchSweep = 16f + wingBeat
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.18f, pivotY = 1.45f + y, pivotZ = backShift - 0.14f,
                jointRotY = if (s < 0f) 180f - monarchSweep else monarchSweep, jointRotZ = 18f,
                sx = 0.72f, sy = 0.56f, sz = 0.22f,
                r = 0.45f, g = 0.88f, b = 1.0f, a = 0.82f, emissive = 0.55f + castGlow, mat = MaterialPreset.ICE_CRYSTAL
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.42f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 50f, offsetY = -0.26f,
                sx = 0.082f, sy = 0.52f, sz = 0.082f, r = 0.60f, g = 0.90f, b = 1.0f, mat = MaterialPreset.ICE_CRYSTAL
            )
        }
    }

    private fun drawAstralConstruct(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, t * 75f, scale, 0f, 0.92f + y, backShift, 0.54f, 0.54f, 0.54f, r = 0.96f, g = 0.78f, b = 0.25f, emissive = 0.58f + castGlow, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, -t * 50f, scale, 0f, 1.18f + y, backShift, 0.36f, 0.64f, 0.36f, r = 0.45f, g = 0.34f, b = 0.86f, emissive = 0.42f + hitGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 90f, scale, 0f, 1.84f + y, backShift, 0.22f, 0.34f, 0.22f, r = 0.98f, g = 0.84f, b = 0.32f, emissive = 0.72f + castGlow, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.bladeMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.24f + y, pivotZ = backShift,
                jointRotX = -castPose * 45f, jointRotZ = s * 14f,
                offsetX = s * 0.16f, sx = 0.22f, sy = 0.58f, sz = 0.18f,
                r = 0.56f, g = 0.42f, b = 0.92f, emissive = 0.4f + castGlow, mat = MaterialPreset.METAL_GOLD
            )
        }
    }

    private fun drawDragonForm(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float,
        isAstral: Boolean
    ) {
        val y = floatBob * 0.7f
        val flap = sin(t * 6f) * 28f
        val bodyR = if (isAstral) 0.22f else 0.16f
        val bodyG = if (isAstral) 0.38f else 0.12f
        val bodyB = if (isAstral) 0.78f else 0.32f
        val wingR = if (isAstral) 0.44f else 0.55f
        val wingG = if (isAstral) 0.82f else 0.20f
        val wingB = if (isAstral) 1.0f else 0.94f

        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.02f + y, backShift, 0.42f, 0.68f, 0.44f, r = bodyR, g = bodyG, b = bodyB, emissive = 0.22f + hitGlow, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.capsuleMesh, x, 0f, z, yaw, scale, 0f, 1.46f + y, backShift + 0.14f, 0.15f, 0.46f, 0.16f, rotX = 24f, r = bodyR * 1.1f, g = bodyG * 1.1f, b = bodyB * 1.1f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift + 0.28f, 0.24f, 0.24f, 0.36f, r = bodyR * 1.2f, g = bodyG * 1.2f, b = bodyB * 1.2f, mat = MaterialPreset.SCALES_BONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.hornMesh, x, 0f, z, yaw, scale, s * 0.16f, 1.98f + y, backShift + 0.16f, 0.08f, 0.36f, 0.08f, rotZ = s * 18f, r = 0.95f, g = 0.78f, b = 0.26f, emissive = 0.45f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.10f, 1.76f + y, backShift + 0.56f, 0.046f, 0.046f, 0.03f, r = wingR, g = wingG, b = wingB, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            val dragonSweep = 18f + flap
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.32f + y, pivotZ = backShift - 0.16f,
                jointRotY = if (s < 0f) 180f - dragonSweep else dragonSweep, jointRotZ = 18f,
                sx = 0.98f, sy = 0.56f, sz = 0.24f,
                r = wingR, g = wingG, b = wingB, a = 0.88f, emissive = 0.42f + castGlow, mat = MaterialPreset.SCALES_BONE
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.18f + y, pivotZ = backShift + 0.14f,
                jointRotX = -38f - castPose * 45f, offsetY = -0.24f,
                sx = 0.095f, sy = 0.48f, sz = 0.095f, r = bodyR, g = bodyG, b = bodyB, mat = MaterialPreset.SCALES_BONE
            )
        }
        ctx.drawLocalPivoted(
            ctx.hornMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.76f + y, pivotZ = backShift - 0.36f,
            jointRotY = sin(t * 4.5f) * 22f, jointRotX = -65f,
            offsetY = 0.42f, sx = 0.16f, sy = 0.92f, sz = 0.16f,
            r = bodyR, g = bodyG, b = bodyB, mat = MaterialPreset.SCALES_BONE
        )
    }

    private fun drawThornyDryad(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.2f) * 4f
        ctx.drawLocal(ctx.trunkMesh, x, 0f, z, yaw, scale, 0f, 0.56f, backShift, 0.24f, 0.94f, 0.24f, r = 0.32f, g = 0.24f, b = 0.14f, emissive = hitGlow, mat = MaterialPreset.WOOD_BARK)
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.21f, 0.52f, 0.19f, r = 0.18f, g = 0.62f, b = 0.32f, mat = MaterialPreset.FOLIAGE)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.60f, backShift, 0.19f, 0.22f, 0.19f, r = 0.68f, g = 0.88f, b = 0.62f, mat = MaterialPreset.SKIN)
        ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw, scale, 0f, 1.88f, backShift - 0.04f, 0.32f, 0.26f, 0.30f, r = 0.16f, g = 0.66f, b = 0.30f, mat = MaterialPreset.FOLIAGE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.62f, backShift + 0.17f, 0.036f, 0.036f, 0.024f, r = 0.40f, g = 1.0f, b = 0.50f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawLocalPivoted(
                ctx.hornMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.12f, pivotY = 1.76f, pivotZ = backShift,
                jointRotZ = s * 28f + sway, offsetY = 0.18f,
                sx = 0.052f, sy = 0.38f, sz = 0.052f, r = 0.38f, g = 0.26f, b = 0.14f, mat = MaterialPreset.WOOD_BARK
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.32f, pivotZ = backShift,
                jointRotX = -32f - castPose * 52f, jointRotZ = s * 16f,
                offsetY = -0.24f, sx = 0.072f, sy = 0.48f, sz = 0.072f, r = 0.20f, g = 0.66f, b = 0.34f, emissive = castGlow, mat = MaterialPreset.FOLIAGE
            )
        }
    }

    private fun drawMossbackGolem(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 0.64f, pivotZ = backShift,
                jointRotX = s * walk * 14f, offsetY = -0.32f,
                sx = 0.26f, sy = 0.64f, sz = 0.26f, r = 0.34f, g = 0.42f, b = 0.30f, mat = MaterialPreset.STONE
            )
            ctx.drawLocal(ctx.canopyMesh, x, 0f, z, yaw, scale, s * 0.48f, 1.54f, backShift, 0.32f, 0.28f, 0.32f, r = 0.16f, g = 0.58f, b = 0.28f, mat = MaterialPreset.FOLIAGE)
            ctx.drawLocalPivoted(
                ctx.rockMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.48f, pivotY = 1.48f, pivotZ = backShift,
                jointRotX = -20f - castPose * 48f, offsetY = -0.40f,
                sx = 0.24f, sy = 0.80f, sz = 0.24f, r = 0.38f, g = 0.46f, b = 0.34f, mat = MaterialPreset.STONE
            )
        }
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.72f, 0.84f, 0.48f, r = 0.36f, g = 0.44f, b = 0.32f, emissive = hitGlow, mat = MaterialPreset.STONE, secR = 0.16f, secG = 0.52f, secB = 0.24f)
        ctx.drawLocal(ctx.rockMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift + 0.10f, 0.28f, 0.26f, 0.28f, r = 0.42f, g = 0.52f, b = 0.38f, mat = MaterialPreset.STONE)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.74f, backShift + 0.32f, 0.044f, 0.044f, 0.03f, r = 0.35f, g = 1.0f, b = 0.45f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    private fun drawDuneSphinx(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 4.5f)
        ctx.drawLocal(ctx.capsuleMesh, x, 0f, z, yaw, scale, 0f, 0.72f, backShift, 0.26f, 0.94f, 0.26f, rotX = 90f, r = 0.82f, g = 0.66f, b = 0.34f, emissive = hitGlow, mat = MaterialPreset.FUR)
        for (lx in listOf(-0.20f, 0.20f)) {
            for (lz in listOf(-0.34f, 0.34f)) {
                ctx.drawLocalPivoted(
                    ctx.capsuleMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.56f, pivotZ = backShift + lz,
                    jointRotX = (if (lz > 0f) 1f else -1f) * gait * 15f, offsetY = -0.28f,
                    sx = 0.11f, sy = 0.56f, sz = 0.11f, r = 0.78f, g = 0.62f, b = 0.32f, mat = MaterialPreset.FUR
                )
            }
        }
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift + 0.46f, 0.22f, 0.26f, 0.22f, r = 0.86f, g = 0.70f, b = 0.40f, mat = MaterialPreset.SKIN)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.capeMesh, x, 0f, z, yaw, scale, s * 0.20f, 1.18f, backShift + 0.42f, 0.16f, 0.40f, 0.24f, rotZ = s * 14f, r = 0.16f, g = 0.38f, b = 0.72f, mat = MaterialPreset.SILK_ROBE)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, 1.22f, backShift + 0.66f, 0.038f, 0.038f, 0.03f, r = 1.0f, g = 0.85f, b = 0.20f, emissive = 0.9f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.18f, pivotY = 0.96f, pivotZ = backShift,
                jointRotY = if (s < 0f) 180f - 18f else 18f,
                jointRotZ = 16f + sin(t * 5f) * 18f,
                sx = 0.62f, sy = 0.26f, sz = 0.16f,
                r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.35f + castGlow, mat = MaterialPreset.METAL_GOLD
            )
        }
    }

    private fun drawSunscarabLord(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        val wingBeat = sin(t * 10f) * 24f
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.06f + y, backShift, 0.44f, 0.68f, 0.38f, r = 0.88f, g = 0.68f, b = 0.18f, emissive = 0.28f + hitGlow, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.12f + y, backShift + 0.38f, 0.16f, 0.22f, 0.08f, r = 1.0f, g = 0.92f, b = 0.32f, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawLocal(ctx.headMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift + 0.10f, 0.22f, 0.25f, 0.22f, r = 0.16f, g = 0.36f, b = 0.68f, mat = MaterialPreset.SCALES_BONE)
        ctx.drawLocal(ctx.torusMesh, x, 0f, z, yaw, scale, 0f, 1.98f + y, backShift + 0.10f, 0.32f, 0.32f, 0.32f, rotX = 85f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.78f, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            val scarabSweep = 16f + wingBeat
            ctx.drawLocalPivoted(
                ctx.wingMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 1.24f + y, pivotZ = backShift - 0.16f,
                jointRotY = if (s < 0f) 180f - scarabSweep else scarabSweep, jointRotZ = 20f,
                sx = 0.78f, sy = 0.38f, sz = 0.18f,
                r = 0.98f, g = 0.78f, b = 0.22f, a = 0.88f, emissive = 0.45f + castGlow, mat = MaterialPreset.METAL_GOLD
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 45f, offsetY = -0.26f,
                sx = 0.095f, sy = 0.52f, sz = 0.095f, r = 0.88f, g = 0.68f, b = 0.20f, mat = MaterialPreset.METAL_GOLD
            )
        }
    }

    private fun drawBrassAutomaton(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float
    ) {
        val walk = sin(t * 4f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * walk * 16f, offsetY = -0.33f,
                sx = 0.11f, sy = 0.66f, sz = 0.11f, r = 0.56f, g = 0.42f, b = 0.20f, mat = MaterialPreset.METAL_BRASS
            )
            ctx.drawLocalPivoted(
                ctx.capsuleMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.34f, pivotY = 1.36f, pivotZ = backShift,
                jointRotX = -24f - castPose * 50f, offsetY = -0.28f,
                sx = 0.10f, sy = 0.56f, sz = 0.10f, r = 0.74f, g = 0.56f, b = 0.26f, mat = MaterialPreset.METAL_BRASS
            )
        }
        ctx.drawLocal(ctx.torsoMesh, x, 0f, z, yaw, scale, 0f, 1.14f, backShift, 0.32f, 0.68f, 0.24f, r = 0.68f, g = 0.50f, b = 0.22f, emissive = hitGlow, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, t * 80f, scale, 0f, 1.18f, backShift - 0.28f, 0.42f, 0.42f, 0.42f, rotX = 90f, r = 0.94f, g = 0.74f, b = 0.26f, emissive = 0.30f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.66f, backShift, 0.20f, 0.28f, 0.20f, r = 0.76f, g = 0.58f, b = 0.28f, mat = MaterialPreset.METAL_BRASS)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.68f, backShift + 0.18f, 0.08f, 0.08f, 0.05f, r = 0.38f, g = 0.92f, b = 1.0f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
    }

    private fun drawClockworkOverlord(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        drawBrassAutomaton(ctx, x, z, yaw, t, scale * 1.12f, backShift, castPose, hitGlow)
        ctx.drawLocal(ctx.gearMesh, x, 0f, z, t * 90f, scale, 0f, 1.98f, backShift - 0.34f, 0.72f, 0.72f, 0.72f, rotX = 90f, r = 0.98f, g = 0.78f, b = 0.22f, emissive = 0.55f + castGlow, mat = MaterialPreset.METAL_GOLD)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.columnMesh, x, 0f, z, yaw, scale, s * 0.34f, 1.96f, backShift - 0.24f, 0.08f, 0.44f, 0.08f, rotZ = s * 14f, r = 0.42f, g = 0.34f, b = 0.28f, mat = MaterialPreset.METAL_STEEL)
        }
    }
}
