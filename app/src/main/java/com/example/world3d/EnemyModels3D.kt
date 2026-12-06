package com.example.world3d

import com.example.model.MagicSchool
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
        hitRecoil: Float = 0f
    ) {
        val hitGlow = hitRecoil * 0.65f
        val castGlow = castPose * 0.45f
        val floatBob = sin(t * 2.8f + x) * 0.08f
        val backShift = -hitRecoil * 0.16f

        ctx.drawGroundShadow(x, z, radius = (if (isBoss) 0.78f else 0.52f) * scale, alpha = 0.36f)

        when (enemyId) {
            "lost_soul" -> drawLostSoul(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "dark_fairy" -> drawDarkFairy(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "rotting_fodder" -> drawRottingFodder(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow)
            "skeletal_pirate" -> drawSkeletalPirate(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow)
            "kraken_cultist" -> drawKrakenCultist(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "cinder_hound" -> drawCinderHound(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "obsidian_knight" -> drawObsidianKnight(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "glacier_yeti" -> drawGlacierYeti(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow)
            "frost_monarch" -> drawFrostMonarch(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "astral_construct" -> drawAstralConstruct(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "void_dragon" -> drawDragonForm(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow, isAstral = false)

            // === 13 CREATURE & BOSS MODELS ===
            "thorny_dryad" -> drawThornyDryad(ctx, x, z, yaw, t, scale, backShift, castPose, hitGlow, castGlow)
            "mossback_golem" -> drawMossbackGolem(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow)
            "dune_sphinx" -> drawDuneSphinx(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "sunscarab_lord" -> drawSunscarabLord(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "brass_automaton" -> drawBrassAutomaton(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow)
            "clockwork_overlord" -> drawClockworkOverlord(ctx, x, z, yaw, t, scale, backShift, castPose, hitGlow, castGlow)
            "marsh_banshee" -> drawMarshBanshee(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "dread_lich" -> drawDreadLich(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "tempest_serpent" -> drawTempestSerpent(ctx, x, z, yaw, t, scale, backShift, castPose, hitGlow, castGlow)
            "storm_leviathan" -> drawStormLeviathan(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "eclipse_weaver" -> drawEclipseWeaver(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "astral_archon" -> drawAstralArchon(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "celestial_titan" -> drawCelestialTitan(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)

            // === 12 NEW EXPANDED WORLD ENEMY MODELS ===
            "alley_trickster" -> drawAlleyTrickster(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "meadow_spriggan" -> drawMeadowSpriggan(ctx, x, z, yaw, t, scale, backShift, castPose, hitGlow, castGlow)
            "storm_sprite" -> drawStormSprite(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "ember_elemental" -> drawEmberElemental(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "ice_wisp" -> drawIceWisp(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "void_acolyte" -> drawVoidAcolyte(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "jungle_stalker" -> drawJungleStalker(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "sand_golem" -> drawSandGolem(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow)
            "steam_sentinel" -> drawSteamSentinel(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)
            "bog_reaper" -> drawBogReaper(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "reef_krakeling" -> drawReefKrakeling(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow)
            "comet_colossus" -> drawCometColossus(ctx, x, z, yaw, t, scale, backShift, castPose, hitRecoil, hitGlow, castGlow)

            else -> {
                ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.0f + floatBob, backShift, 0.35f, 0.45f, 0.35f, r = school.r, g = school.g, b = school.b, emissive = hitGlow)
            }
        }

        if (isBoss) {
            ctx.drawLocal(
                ctx.ringMesh, x, 0f, z, t * 70f, scale,
                0f, 2.38f + floatBob * 0.5f, 0f,
                sx = 0.50f, sy = 1f, sz = 0.50f,
                r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.65f
            )
            ctx.drawLocal(
                ctx.diamondMesh, x, 0f, z, -t * 110f, scale,
                0f, 2.58f + floatBob * 0.5f, 0f,
                sx = 0.14f, sy = 0.24f, sz = 0.14f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f
            )
        }
    }

    private fun drawLostSoul(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.72f + floatBob
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.36f, 1.05f, 0.36f, rotX = 180f - hitRecoil * 14f, r = 0.24f, g = 0.28f, b = 0.52f, a = 0.92f, emissive = 0.32f + hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, y + 0.52f, backShift, 0.25f, 0.28f, 0.25f, r = 0.38f, g = 0.44f, b = 0.74f, a = 0.94f, emissive = 0.42f + hitGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, y + 0.55f, backShift + 0.21f, 0.04f, 0.04f, 0.03f, r = 0.4f, g = 0.96f, b = 1f, emissive = 0.95f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = y + 0.30f, pivotZ = backShift,
                jointRotX = -32f - castPose * 55f, jointRotZ = s * 22f,
                offsetY = -0.20f, sx = 0.07f, sy = 0.42f, sz = 0.07f,
                r = 0.35f, g = 0.40f, b = 0.70f, a = 0.9f, emissive = 0.3f + castGlow
            )
        }
    }

    private fun drawDarkFairy(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 1.02f + floatBob * 1.4f
        val wingFlap = sin(t * 15f) * 34f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, y - 0.14f, backShift, 0.22f, 0.44f, 0.22f, r = 0.34f, g = 0.15f, b = 0.48f, emissive = hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, y + 0.30f, backShift, 0.16f, 0.18f, 0.16f, r = 0.85f, g = 0.80f, b = 0.92f)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, y + 0.52f, backShift, 0.18f, 0.26f, 0.18f, r = 0.20f, g = 0.10f, b = 0.34f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.055f, y + 0.32f, backShift + 0.14f, 0.03f, 0.03f, 0.02f, r = 0.92f, g = 0.35f, b = 1.0f, emissive = 0.9f)
            // Attached upper wing anchored at shoulder spine (pivotX = s*0.09f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.09f, pivotY = y + 0.16f, pivotZ = backShift - 0.08f,
                jointRotY = -s * wingFlap, jointRotZ = s * 14f,
                offsetX = s * 0.25f, offsetZ = -0.02f,
                sx = 0.50f, sy = 0.24f, sz = 0.03f,
                r = 0.72f, g = 0.22f, b = 0.95f, a = 0.84f, emissive = 0.58f + castGlow + hitGlow
            )
            // Lower winglet also anchored at spine joint
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.08f, pivotY = y + 0.04f, pivotZ = backShift - 0.08f,
                jointRotY = -s * wingFlap * 0.85f, jointRotZ = -s * 18f,
                offsetX = s * 0.17f, offsetZ = -0.02f,
                sx = 0.34f, sy = 0.15f, sz = 0.025f,
                r = 0.56f, g = 0.18f, b = 0.82f, a = 0.80f, emissive = 0.45f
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
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = 0.62f, pivotZ = backShift,
                jointRotX = s * shamble * 14f, offsetY = -0.31f,
                sx = 0.10f, sy = 0.62f, sz = 0.10f, r = 0.24f, g = 0.30f, b = 0.22f
            )
        }
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.68f, pivotZ = backShift,
            jointRotX = 14f - hitRecoil * 16f, jointRotZ = shamble * 6f,
            offsetY = 0.34f, sx = 0.52f, sy = 0.68f, sz = 0.34f,
            r = 0.26f, g = 0.40f, b = 0.24f, emissive = hitGlow
        )
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.48f, backShift + 0.12f, 0.22f, 0.24f, 0.22f, r = 0.38f, g = 0.52f, b = 0.32f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.50f, backShift + 0.31f, 0.038f, 0.038f, 0.025f, r = 0.72f, g = 1.0f, b = 0.30f, emissive = 0.9f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.28f, pivotY = 1.24f, pivotZ = backShift + 0.06f,
                jointRotX = -75f - castPose * 25f + s * shamble * 12f,
                offsetY = -0.26f, sx = 0.085f, sy = 0.52f, sz = 0.085f,
                r = 0.36f, g = 0.48f, b = 0.28f
            )
        }
    }

    private fun drawSkeletalPirate(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val sw = sin(t * 4.2f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.13f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * sw * 14f, offsetY = -0.33f,
                sx = 0.075f, sy = 0.66f, sz = 0.075f, r = 0.85f, g = 0.82f, b = 0.72f
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.04f, backShift, 0.42f, 0.60f, 0.28f, r = 0.20f, g = 0.26f, b = 0.42f, emissive = hitGlow)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.04f, backShift + 0.14f, 0.18f, 0.50f, 0.04f, r = 0.88f, g = 0.84f, b = 0.72f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.54f, backShift, 0.21f, 0.23f, 0.22f, r = 0.90f, g = 0.86f, b = 0.75f)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift, 0.56f, 0.12f, 0.42f, r = 0.16f, g = 0.14f, b = 0.26f)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.88f, backShift, 0.30f, 0.24f, 0.30f, r = 0.22f, g = 0.20f, b = 0.36f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.56f, backShift + 0.20f, 0.04f, 0.04f, 0.03f, r = 0.35f, g = 0.85f, b = 1.0f, emissive = 0.9f)
            val armA = if (s > 0f) -65f - castPose * 45f else s * sw * 14f
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.28f, pivotZ = backShift,
                jointRotX = armA, offsetY = -0.22f,
                sx = 0.07f, sy = 0.46f, sz = 0.07f, r = 0.85f, g = 0.82f, b = 0.72f
            )
        }
        // Cutlass gripped in right hand
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0.26f, pivotY = 1.18f, pivotZ = backShift + 0.36f,
            jointRotX = -35f - castPose * 30f,
            offsetY = 0.32f, sx = 0.05f, sy = 0.72f, sz = 0.09f, r = 0.78f, g = 0.86f, b = 0.96f, emissive = 0.25f
        )
    }

    private fun drawKrakenCultist(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f + y, backShift, 0.42f, 0.84f, 0.42f, r = 0.26f, g = 0.14f, b = 0.44f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift, 0.28f, 0.58f, 0.26f, r = 0.32f, g = 0.16f, b = 0.54f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift, 0.26f, 0.30f, 0.28f, r = 0.34f, g = 0.24f, b = 0.62f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.68f + y, backShift + 0.25f, 0.045f, 0.045f, 0.03f, r = 0.4f, g = 0.92f, b = 1.0f, emissive = 0.95f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = -45f - castPose * 45f, jointRotZ = s * 22f,
                offsetY = -0.25f, sx = 0.09f, sy = 0.50f, sz = 0.09f,
                r = 0.34f, g = 0.24f, b = 0.62f, emissive = castGlow
            )
            // Face-anchored tentacles
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.08f, pivotY = 1.50f + y, pivotZ = backShift + 0.23f,
                jointRotX = sin(t * 4f + s) * 18f,
                offsetY = -0.18f, sx = 0.045f, sy = 0.36f, sz = 0.045f, r = 0.30f, g = 0.18f, b = 0.52f
            )
        }
        // Back tentacles hinged at hips
        for (i in 0..3) {
            val ang = (i - 1.5f) * 32f
            val wave = sin(t * 4.5f + i) * 18f
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = sin(i.toFloat()) * 0.16f, pivotY = 0.45f + y, pivotZ = backShift - 0.16f,
                jointRotY = ang, jointRotX = -55f + wave,
                offsetZ = -0.35f, sx = 0.075f, sy = 0.72f, sz = 0.075f,
                r = 0.40f, g = 0.22f, b = 0.68f, emissive = 0.22f
            )
        }
    }

    private fun drawCinderHound(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 6.5f)
        val lunge = castPose * 0.22f - hitRecoil * 0.15f
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 0.72f, backShift + lunge, 0.46f, 0.42f, 0.96f, r = 0.22f, g = 0.12f, b = 0.12f, emissive = hitGlow)
        // Dorsal flame ridge
        for (i in -1..1) {
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.00f, backShift + lunge + i * 0.24f, 0.12f, 0.24f, 0.12f, r = 1.0f, g = 0.46f, b = 0.12f, emissive = 0.78f + castGlow)
        }
        // 4 legs hinged at hips/shoulders
        for (lx in listOf(-0.20f, 0.20f)) {
            for (lz in listOf(-0.34f, 0.34f)) {
                val swing = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * gait * 22f
                ctx.drawLocalPivoted(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.56f, pivotZ = backShift + lunge + lz,
                    jointRotX = swing, offsetY = -0.28f,
                    sx = 0.11f, sy = 0.56f, sz = 0.11f, r = 0.24f, g = 0.13f, b = 0.12f
                )
            }
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 0.96f, backShift + lunge + 0.56f, 0.36f, 0.34f, 0.44f, r = 0.26f, g = 0.14f, b = 0.13f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.11f, 1.02f, backShift + lunge + 0.76f, 0.045f, 0.045f, 0.03f, r = 1.0f, g = 0.65f, b = 0.12f, emissive = 0.95f)
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.14f, 1.24f, backShift + lunge + 0.48f, 0.08f, 0.22f, 0.08f, rotZ = s * 18f, r = 0.98f, g = 0.42f, b = 0.10f, emissive = 0.65f)
        }
        // Hinged Flame Tail
        ctx.drawLocalPivoted(
            ctx.coneMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.80f, pivotZ = backShift + lunge - 0.48f,
            jointRotY = sin(t * 7f) * 26f, jointRotX = -52f,
            offsetY = 0.22f, sx = 0.12f, sy = 0.46f, sz = 0.12f,
            r = 1.0f, g = 0.45f, b = 0.10f, emissive = 0.75f
        )
    }

    private fun drawObsidianKnight(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val slam = castPose * 48f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, s * 0.18f, 0.42f, backShift, 0.22f, 0.84f, 0.22f, r = 0.14f, g = 0.12f, b = 0.14f)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.42f, 1.50f, backShift, 0.22f, 0.22f, 0.22f, r = 0.28f, g = 0.14f, b = 0.12f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.42f, pivotY = 1.46f, pivotZ = backShift,
                jointRotX = -15f - slam, offsetY = -0.34f,
                sx = 0.16f, sy = 0.68f, sz = 0.16f, r = 0.18f, g = 0.14f, b = 0.16f
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.64f, 0.76f, 0.40f, r = 0.16f, g = 0.13f, b = 0.15f, emissive = hitGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.22f, backShift + 0.22f, 0.14f, 0.22f, 0.08f, r = 1.0f, g = 0.42f, b = 0.10f, emissive = 0.88f + castGlow)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.76f, backShift, 0.34f, 0.38f, 0.34f, r = 0.20f, g = 0.16f, b = 0.18f)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.78f, backShift + 0.18f, 0.24f, 0.06f, 0.04f, r = 1.0f, g = 0.56f, b = 0.12f, emissive = 0.95f)
        // Greatsword pivoted with right arm
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0.42f, pivotY = 1.46f, pivotZ = backShift,
            jointRotX = -35f - slam, offsetY = -0.62f, offsetZ = 0.45f,
            sx = 0.08f, sy = 1.10f, sz = 0.16f, r = 1.0f, g = 0.44f, b = 0.12f, emissive = 0.55f + castGlow
        )
    }

    private fun drawGlacierYeti(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val sway = sin(t * 3.5f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = 0.60f, pivotZ = backShift,
                jointRotX = s * sway * 16f, offsetY = -0.30f,
                sx = 0.17f, sy = 0.60f, sz = 0.17f, r = 0.72f, g = 0.84f, b = 0.96f
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.42f, pivotY = 1.38f, pivotZ = backShift,
                jointRotX = -22f - castPose * 58f + s * sway * 14f,
                offsetY = -0.36f, sx = 0.15f, sy = 0.72f, sz = 0.15f, r = 0.76f, g = 0.88f, b = 0.98f
            )
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.22f, 1.96f, backShift, 0.09f, 0.28f, 0.09f, rotZ = s * 20f, r = 0.30f, g = 0.84f, b = 1.0f, emissive = 0.48f)
        }
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.10f, backShift, 0.46f, 0.54f, 0.38f, r = 0.82f, g = 0.91f, b = 0.99f, emissive = hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift + 0.06f, 0.29f, 0.27f, 0.27f, r = 0.78f, g = 0.88f, b = 0.98f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.75f, backShift + 0.30f, 0.045f, 0.045f, 0.03f, r = 0.22f, g = 0.85f, b = 1.0f, emissive = 0.95f)
        }
    }

    private fun drawFrostMonarch(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.9f
        val wingBeat = sin(t * 5.2f) * 20f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.62f + y, backShift, 0.48f, 0.96f, 0.48f, r = 0.22f, g = 0.54f, b = 0.88f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.28f + y, backShift, 0.30f, 0.62f, 0.26f, r = 0.52f, g = 0.82f, b = 0.98f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.78f + y, backShift, 0.22f, 0.25f, 0.22f, r = 0.76f, g = 0.92f, b = 1.0f)
        for (i in -2..2) {
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, i * 0.09f, 2.08f + y, backShift, 0.06f, 0.28f, 0.06f, r = 0.45f, g = 0.94f, b = 1.0f, emissive = 0.7f)
        }
        // Attached crystalline shoulder-pivoted wings!
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, 1.80f + y, backShift + 0.20f, 0.04f, 0.04f, 0.03f, r = 0.55f, g = 0.98f, b = 1.0f, emissive = 0.95f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = 1.45f + y, pivotZ = backShift - 0.14f,
                jointRotY = -s * wingBeat, jointRotZ = s * 18f,
                offsetX = s * 0.32f, sx = 0.64f, sy = 0.52f, sz = 0.05f,
                r = 0.45f, g = 0.88f, b = 1.0f, a = 0.82f, emissive = 0.55f + castGlow
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.42f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 50f, offsetY = -0.26f,
                sx = 0.085f, sy = 0.52f, sz = 0.085f, r = 0.60f, g = 0.90f, b = 1.0f
            )
        }
    }

    private fun drawAstralConstruct(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 75f, scale, 0f, 0.92f + y, backShift, 0.54f, 1f, 0.54f, r = 0.96f, g = 0.78f, b = 0.25f, emissive = 0.58f + castGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, -t * 50f, scale, 0f, 1.18f + y, backShift, 0.36f, 0.64f, 0.36f, r = 0.45f, g = 0.34f, b = 0.86f, emissive = 0.42f + hitGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 90f, scale, 0f, 1.84f + y, backShift, 0.22f, 0.34f, 0.22f, r = 0.98f, g = 0.84f, b = 0.32f, emissive = 0.72f + castGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.24f + y, pivotZ = backShift,
                jointRotX = -castPose * 45f, jointRotZ = s * 14f,
                offsetX = s * 0.16f, sx = 0.24f, sy = 0.54f, sz = 0.20f,
                r = 0.56f, g = 0.42f, b = 0.92f, emissive = 0.4f + castGlow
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

        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.02f + y, backShift, 0.46f, 0.62f, 0.52f, r = bodyR, g = bodyG, b = bodyB, emissive = 0.22f + hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift + 0.28f, 0.26f, 0.24f, 0.38f, r = bodyR * 1.2f, g = bodyG * 1.2f, b = bodyB * 1.2f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.16f, 1.98f + y, backShift + 0.16f, 0.08f, 0.34f, 0.08f, rotZ = s * 18f, r = 0.95f, g = 0.78f, b = 0.26f, emissive = 0.45f)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.10f, 1.76f + y, backShift + 0.58f, 0.05f, 0.05f, 0.03f, r = wingR, g = wingG, b = wingB, emissive = 0.98f)
            // Attached anatomical shoulder-hinged dragon wings!
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.32f, pivotY = 1.32f + y, pivotZ = backShift - 0.16f,
                jointRotY = -s * flap, jointRotZ = s * 18f,
                offsetX = s * 0.45f, sx = 0.90f, sy = 0.48f, sz = 0.05f,
                r = wingR, g = wingG, b = wingB, a = 0.88f, emissive = 0.42f + castGlow
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.18f + y, pivotZ = backShift + 0.14f,
                jointRotX = -38f - castPose * 45f, offsetY = -0.24f,
                sx = 0.10f, sy = 0.48f, sz = 0.10f, r = bodyR, g = bodyG, b = bodyB
            )
        }
        // Hinged Dragon Tail
        ctx.drawLocalPivoted(
            ctx.coneMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.76f + y, pivotZ = backShift - 0.40f,
            jointRotY = sin(t * 4.5f) * 22f, jointRotX = -65f,
            offsetY = 0.42f, sx = 0.18f, sy = 0.88f, sz = 0.18f,
            r = bodyR, g = bodyG, b = bodyB
        )
    }

    // === NEW REALM CREATURES ===

    private fun drawThornyDryad(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.2f) * 4f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f, backShift, 0.36f, 0.92f, 0.36f, r = 0.32f, g = 0.24f, b = 0.14f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.22f, 0.52f, 0.20f, r = 0.18f, g = 0.62f, b = 0.32f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.60f, backShift, 0.20f, 0.22f, 0.20f, r = 0.68f, g = 0.88f, b = 0.62f)
        // Antler boughs
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.62f, backShift + 0.18f, 0.036f, 0.036f, 0.024f, r = 0.40f, g = 1.0f, b = 0.50f, emissive = 0.95f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.12f, pivotY = 1.76f, pivotZ = backShift,
                jointRotZ = s * 28f + sway, offsetY = 0.18f,
                sx = 0.055f, sy = 0.38f, sz = 0.055f, r = 0.38f, g = 0.26f, b = 0.14f
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.32f, pivotZ = backShift,
                jointRotX = -32f - castPose * 52f, jointRotZ = s * 16f,
                offsetY = -0.24f, sx = 0.075f, sy = 0.48f, sz = 0.075f, r = 0.20f, g = 0.66f, b = 0.34f, emissive = castGlow
            )
        }
    }

    private fun drawMossbackGolem(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 0.64f, pivotZ = backShift,
                jointRotX = s * walk * 14f, offsetY = -0.32f,
                sx = 0.24f, sy = 0.64f, sz = 0.26f, r = 0.34f, g = 0.42f, b = 0.30f
            )
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.48f, 1.54f, backShift, 0.26f, 0.24f, 0.26f, r = 0.16f, g = 0.58f, b = 0.28f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.48f, pivotY = 1.48f, pivotZ = backShift,
                jointRotX = -20f - castPose * 48f, offsetY = -0.40f,
                sx = 0.22f, sy = 0.80f, sz = 0.22f, r = 0.38f, g = 0.46f, b = 0.34f
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.72f, 0.80f, 0.46f, r = 0.36f, g = 0.44f, b = 0.32f, emissive = hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift + 0.10f, 0.26f, 0.24f, 0.26f, r = 0.42f, g = 0.52f, b = 0.38f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.74f, backShift + 0.33f, 0.045f, 0.045f, 0.03f, r = 0.35f, g = 1.0f, b = 0.45f, emissive = 0.95f)
        }
    }

    private fun drawDuneSphinx(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 4.5f)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 0.72f, backShift, 0.48f, 0.42f, 0.94f, r = 0.82f, g = 0.66f, b = 0.34f, emissive = hitGlow)
        for (lx in listOf(-0.20f, 0.20f)) {
            for (lz in listOf(-0.34f, 0.34f)) {
                ctx.drawLocalPivoted(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.56f, pivotZ = backShift + lz,
                    jointRotX = (if (lz > 0f) 1f else -1f) * gait * 15f, offsetY = -0.28f,
                    sx = 0.12f, sy = 0.56f, sz = 0.12f, r = 0.78f, g = 0.62f, b = 0.32f
                )
            }
        }
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift + 0.46f, 0.24f, 0.28f, 0.24f, r = 0.86f, g = 0.70f, b = 0.40f)
        // Nemes royal headdress flares
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, s * 0.22f, 1.18f, backShift + 0.42f, 0.14f, 0.40f, 0.24f, rotZ = s * 14f, r = 0.16f, g = 0.38f, b = 0.72f)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, 1.22f, backShift + 0.68f, 0.04f, 0.04f, 0.03f, r = 1.0f, g = 0.85f, b = 0.20f, emissive = 0.9f)
            // Attached golden sphinx wings
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.96f, pivotZ = backShift,
                jointRotZ = s * (16f + sin(t * 5f) * 18f),
                offsetX = s * 0.28f, sx = 0.56f, sy = 0.22f, sz = 0.05f,
                r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.35f + castGlow
            )
        }
    }

    private fun drawSunscarabLord(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        val wingBeat = sin(t * 10f) * 24f
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.06f + y, backShift, 0.52f, 0.68f, 0.44f, r = 0.88f, g = 0.68f, b = 0.18f, emissive = 0.28f + hitGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.12f + y, backShift + 0.38f, 0.16f, 0.22f, 0.08f, r = 1.0f, g = 0.92f, b = 0.32f, emissive = 0.88f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift + 0.10f, 0.24f, 0.26f, 0.24f, r = 0.16f, g = 0.36f, b = 0.68f)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, yaw, scale, 0f, 1.98f + y, backShift + 0.10f, 0.32f, 1f, 0.32f, rotX = 85f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.24f + y, pivotZ = backShift - 0.16f,
                jointRotY = -s * wingBeat, jointRotZ = s * 20f,
                offsetX = s * 0.36f, sx = 0.72f, sy = 0.34f, sz = 0.04f,
                r = 0.98f, g = 0.78f, b = 0.22f, a = 0.88f, emissive = 0.45f + castGlow
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.36f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 45f, offsetY = -0.26f,
                sx = 0.10f, sy = 0.52f, sz = 0.10f, r = 0.88f, g = 0.68f, b = 0.20f
            )
        }
    }

    private fun drawBrassAutomaton(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val walk = sin(t * 4f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.16f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * walk * 16f, offsetY = -0.33f,
                sx = 0.12f, sy = 0.66f, sz = 0.12f, r = 0.56f, g = 0.42f, b = 0.20f
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.34f, pivotY = 1.36f, pivotZ = backShift,
                jointRotX = -24f - castPose * 50f, offsetY = -0.28f,
                sx = 0.11f, sy = 0.56f, sz = 0.11f, r = 0.74f, g = 0.56f, b = 0.26f
            )
        }
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.14f, backShift, 0.34f, 0.68f, 0.28f, r = 0.68f, g = 0.50f, b = 0.22f, emissive = hitGlow)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 80f, scale, 0f, 1.18f, backShift - 0.28f, 0.38f, 1f, 0.38f, rotX = 90f, r = 0.94f, g = 0.74f, b = 0.26f, emissive = 0.35f)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.66f, backShift, 0.20f, 0.28f, 0.20f, r = 0.76f, g = 0.58f, b = 0.28f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.68f, backShift + 0.18f, 0.08f, 0.08f, 0.05f, r = 0.38f, g = 0.92f, b = 1.0f, emissive = 0.95f)
    }

    private fun drawClockworkOverlord(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        drawBrassAutomaton(ctx, x, z, yaw, t, scale * 1.12f, backShift, castPose, 0f, hitGlow)
        // Spinning brass clockwork halo & twin steam plumes
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 90f, scale, 0f, 1.85f, backShift - 0.26f, 0.68f, 1f, 0.68f, rotX = 90f, r = 0.98f, g = 0.78f, b = 0.22f, emissive = 0.6f + castGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, s * 0.26f, 1.86f, backShift - 0.16f, 0.08f, 0.44f, 0.08f, rotZ = s * 14f, r = 0.42f, g = 0.34f, b = 0.28f)
        }
    }

    private fun drawMarshBanshee(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.35f + floatBob * 1.3f
        val wingSwish = sin(t * 7f) * 22f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f + y, backShift, 0.36f, 0.92f, 0.36f, r = 0.18f, g = 0.42f, b = 0.38f, a = 0.88f, emissive = 0.25f + hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.34f + y, backShift, 0.21f, 0.25f, 0.21f, r = 0.52f, g = 0.82f, b = 0.72f, emissive = 0.35f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.37f + y, backShift + 0.19f, 0.04f, 0.04f, 0.03f, r = 0.4f, g = 1.0f, b = 0.65f, emissive = 0.98f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = 1.12f + y, pivotZ = backShift - 0.06f,
                jointRotY = -s * wingSwish, jointRotZ = s * 22f,
                offsetX = s * 0.26f, sx = 0.50f, sy = 0.36f, sz = 0.04f,
                r = 0.26f, g = 0.72f, b = 0.58f, a = 0.76f, emissive = 0.45f + castGlow
            )
        }
    }

    private fun drawDreadLich(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.8f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.58f + y, backShift, 0.44f, 0.94f, 0.42f, r = 0.16f, g = 0.14f, b = 0.24f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.24f + y, backShift, 0.26f, 0.58f, 0.24f, r = 0.26f, g = 0.16f, b = 0.38f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift, 0.22f, 0.25f, 0.22f, r = 0.88f, g = 0.86f, b = 0.78f)
        // Bone Lich Horns
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.16f, 1.98f + y, backShift, 0.07f, 0.32f, 0.07f, rotZ = s * 20f, r = 0.86f, g = 0.84f, b = 0.74f)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.74f + y, backShift + 0.20f, 0.04f, 0.04f, 0.03f, r = 0.82f, g = 0.30f, b = 1.0f, emissive = 0.98f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.30f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = -38f - castPose * 52f, offsetY = -0.26f,
                sx = 0.08f, sy = 0.50f, sz = 0.08f, r = 0.86f, g = 0.84f, b = 0.74f, emissive = castGlow
            )
        }
        // Scythe in right hand
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0.30f, pivotY = 1.24f + y, pivotZ = backShift + 0.32f,
            jointRotX = -20f - castPose * 35f, offsetY = 0.24f,
            sx = 0.04f, sy = 1.56f, sz = 0.04f, r = 0.30f, g = 0.24f, b = 0.34f
        )
    }

    private fun drawTempestSerpent(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val coil = sin(t * 4.8f)
        for (i in 0..3) {
            val segY = 0.32f + i * 0.32f
            val segX = sin(t * 4.8f + i * 1.1f) * 0.14f
            val segZ = backShift - (3 - i) * 0.14f
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, segX, segY, segZ, 0.26f - i * 0.02f, 0.24f, 0.28f, r = 0.18f, g = 0.42f, b = 0.82f, emissive = 0.25f + hitGlow)
        }
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, coil * 0.06f, 1.58f, backShift + 0.14f, 0.26f, 0.24f, 0.34f, r = 0.24f, g = 0.56f, b = 0.94f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 1.62f, backShift + 0.44f, 0.045f, 0.045f, 0.03f, r = 1.0f, g = 0.88f, b = 0.25f, emissive = 0.98f)
            // Attached Lightning Fin Fan
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.20f, pivotY = 1.56f, pivotZ = backShift + 0.06f,
                jointRotZ = s * (16f + sin(t * 7f) * 18f),
                offsetX = s * 0.18f, sx = 0.36f, sy = 0.26f, sz = 0.04f,
                r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.65f + castGlow
            )
        }
    }

    private fun drawStormLeviathan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        drawTempestSerpent(ctx, x, z, yaw, t, scale * 1.15f, backShift, castPose, hitGlow, castGlow)
        // Crowned Leviathan Orbiting Tempest Ring & Trident Horns
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 115f, scale, 0f, 1.44f + floatBob, backShift, 0.72f, 1f, 0.72f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.72f + castGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.18f, 1.98f, backShift + 0.12f, 0.09f, 0.42f, 0.09f, rotZ = s * 16f, r = 1.0f, g = 0.85f, b = 0.24f, emissive = 0.78f)
        }
    }

    private fun drawEclipseWeaver(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.60f + y, backShift, 0.42f, 0.94f, 0.38f, r = 0.26f, g = 0.12f, b = 0.22f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.24f + y, backShift, 0.24f, 0.56f, 0.22f, r = 0.88f, g = 0.32f, b = 0.14f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift, 0.21f, 0.23f, 0.21f, r = 0.95f, g = 0.76f, b = 0.56f)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, -t * 95f, scale, 0f, 1.48f + y, backShift - 0.18f, 0.58f, 1f, 0.58f, rotX = 90f, r = 1.0f, g = 0.48f, b = 0.14f, emissive = 0.72f + castGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, 1.74f + y, backShift + 0.19f, 0.04f, 0.04f, 0.03f, r = 1.0f, g = 0.52f, b = 0.12f, emissive = 0.95f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.38f + y, pivotZ = backShift,
                jointRotX = -35f - castPose * 52f, offsetY = -0.25f,
                sx = 0.08f, sy = 0.48f, sz = 0.08f, r = 0.92f, g = 0.38f, b = 0.14f
            )
        }
    }

    private fun drawAstralArchon(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        drawDragonForm(ctx, x, z, yaw, t, scale, floatBob, backShift, castPose, hitGlow, castGlow, isAstral = true)
    }

    private fun drawCelestialTitan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 2.5f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 0.70f, pivotZ = backShift,
                jointRotX = s * walk * 12f, offsetY = -0.35f,
                sx = 0.24f, sy = 0.70f, sz = 0.24f, r = 0.34f, g = 0.30f, b = 0.68f
            )
            // Celestial Pauldrons & Articulated Arms
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.50f, 1.62f, backShift, 0.26f, 0.26f, 0.26f, r = 0.98f, g = 0.80f, b = 0.24f, emissive = 0.38f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.50f, pivotY = 1.56f, pivotZ = backShift,
                jointRotX = -20f - castPose * 55f, offsetY = -0.42f,
                sx = 0.20f, sy = 0.84f, sz = 0.20f, r = 0.42f, g = 0.36f, b = 0.78f, emissive = 0.25f + castGlow
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.24f, backShift, 0.76f, 0.84f, 0.46f, r = 0.32f, g = 0.28f, b = 0.66f, emissive = 0.22f + hitGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 70f, scale, 0f, 1.30f, backShift + 0.24f, 0.16f, 0.24f, 0.08f, r = 1.0f, g = 0.86f, b = 0.28f, emissive = 0.92f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.84f, backShift, 0.26f, 0.28f, 0.26f, r = 0.94f, g = 0.84f, b = 0.34f, emissive = 0.45f)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 85f, scale, 0f, 1.45f, backShift - 0.28f, 0.92f, 1f, 0.92f, rotX = 90f, r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.72f + castGlow)
    }

    // === 12 NEW EXPANDED WORLD ENEMY MODELS ===

    private fun drawAlleyTrickster(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val bounce = abs(sin(t * 5.2f)) * 0.08f
        val walk = sin(t * 5.2f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.11f, pivotY = 0.48f + bounce, pivotZ = backShift,
                jointRotX = s * walk * 22f, offsetY = -0.24f,
                sx = 0.08f, sy = 0.48f, sz = 0.08f, r = 0.32f, g = 0.22f, b = 0.18f
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 1.06f + bounce, pivotZ = backShift,
                jointRotX = -35f - castPose * 55f, jointRotZ = s * 16f,
                offsetY = -0.20f, sx = 0.07f, sy = 0.40f, sz = 0.07f,
                r = 0.72f, g = 0.48f, b = 0.18f, emissive = castGlow
            )
            // Pointed goblin ears anchored to head
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.19f, 1.42f + bounce, backShift, 0.07f, 0.22f, 0.07f, rotZ = s * 62f, r = 0.56f, g = 0.68f, b = 0.32f)
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, 1.40f + bounce, backShift + 0.17f, 0.036f, 0.036f, 0.024f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.92f)
        }
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.72f + bounce, backShift, 0.32f, 0.62f, 0.28f, r = 0.62f, g = 0.40f, b = 0.14f, emissive = hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.38f + bounce, backShift, 0.19f, 0.20f, 0.19f, r = 0.54f, g = 0.66f, b = 0.30f)
        // Jaunty jester hood + brass bell
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.62f + bounce, backShift - 0.02f, 0.18f, 0.34f, 0.18f, rotX = -18f - hitRecoil * 12f, r = 0.84f, g = 0.56f, b = 0.16f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.76f + bounce, backShift - 0.08f, 0.06f, 0.06f, 0.06f, r = 1.0f, g = 0.85f, b = 0.25f, emissive = 0.55f)
    }

    private fun drawMeadowSpriggan(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val sway = sin(t * 3.8f) * 8f
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.11f, pivotY = 0.52f, pivotZ = backShift,
                jointRotX = s * sin(t * 4f) * 14f, offsetY = -0.26f,
                sx = 0.085f, sy = 0.52f, sz = 0.085f, r = 0.36f, g = 0.25f, b = 0.14f
            )
            // Attached petal collar wings
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.14f, pivotY = 1.18f, pivotZ = backShift - 0.10f,
                jointRotY = -s * (14f + sin(t * 6f) * 16f), jointRotZ = s * 22f,
                offsetX = s * 0.20f, sx = 0.40f, sy = 0.24f, sz = 0.04f,
                r = 0.24f, g = 0.84f, b = 0.42f, emissive = 0.28f + castGlow
            )
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.24f, pivotZ = backShift,
                jointRotX = -32f - castPose * 52f, offsetY = -0.22f,
                sx = 0.065f, sy = 0.44f, sz = 0.065f, r = 0.40f, g = 0.28f, b = 0.15f
            )
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, 1.54f, backShift + 0.16f, 0.036f, 0.036f, 0.024f, r = 0.50f, g = 1.0f, b = 0.40f, emissive = 0.95f)
        }
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 0.96f, backShift, 0.22f, 0.72f, 0.20f, r = 0.34f, g = 0.24f, b = 0.14f, emissive = hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.52f, backShift, 0.19f, 0.22f, 0.19f, r = 0.48f, g = 0.78f, b = 0.38f)
        // Blossom crown
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw + sway, scale, 0f, 1.76f, backShift, 0.26f, 0.24f, 0.26f, rotX = 180f, r = 0.95f, g = 0.48f, b = 0.68f, emissive = 0.35f)
    }

    private fun drawStormSprite(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.96f + floatBob * 1.4f
        val wingFlap = sin(t * 16f) * 32f
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, y - 0.16f, backShift, 0.24f, 0.68f, 0.24f, rotX = 180f, r = 0.26f, g = 0.22f, b = 0.76f, emissive = 0.45f + hitGlow)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, y + 0.34f, backShift, 0.18f, 0.20f, 0.18f, r = 0.56f, g = 0.72f, b = 1.0f, emissive = 0.35f)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 140f, scale, 0f, y + 0.18f, backShift, 0.44f, 1f, 0.44f, rotX = 32f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.85f + castGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, y + 0.36f, backShift + 0.16f, 0.036f, 0.036f, 0.024f, r = 1.0f, g = 0.94f, b = 0.35f, emissive = 0.98f)
            // Attached lightning bolt wings
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.10f, pivotY = y + 0.20f, pivotZ = backShift - 0.06f,
                jointRotY = -s * wingFlap, jointRotZ = s * 18f,
                offsetX = s * 0.25f, sx = 0.50f, sy = 0.22f, sz = 0.03f,
                r = 0.48f, g = 0.92f, b = 1.0f, a = 0.86f, emissive = 0.75f + castGlow
            )
        }
    }

    private fun drawEmberElemental(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.55f + floatBob
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, y, backShift, 0.40f, 0.88f, 0.40f, rotX = 180f, r = 0.94f, g = 0.32f, b = 0.08f, emissive = 0.75f + hitGlow)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, y + 0.62f, backShift, 0.46f, 0.50f, 0.34f, r = 0.26f, g = 0.12f, b = 0.10f, emissive = 0.25f)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 80f, scale, 0f, y + 0.66f, backShift + 0.19f, 0.14f, 0.22f, 0.08f, r = 1.0f, g = 0.74f, b = 0.16f, emissive = 0.95f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, y + 1.12f, backShift, 0.22f, 0.24f, 0.22f, r = 1.0f, g = 0.46f, b = 0.10f, emissive = 0.85f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.07f, y + 1.14f, backShift + 0.20f, 0.04f, 0.04f, 0.03f, r = 1.0f, g = 0.96f, b = 0.45f, emissive = 0.98f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.32f, pivotY = y + 0.78f, pivotZ = backShift,
                jointRotX = -32f - castPose * 54f, jointRotZ = s * 14f,
                offsetY = -0.26f, sx = 0.14f, sy = 0.52f, sz = 0.14f,
                r = 0.96f, g = 0.38f, b = 0.10f, emissive = 0.75f + castGlow
            )
        }
    }

    private fun drawIceWisp(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 1.12f + floatBob * 1.4f
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 60f, scale, 0f, y, backShift, 0.38f, 0.68f, 0.38f, r = 0.56f, g = 0.92f, b = 1.0f, a = 0.92f, emissive = 0.68f + hitGlow)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, -t * 95f, scale, 0f, y, backShift, 0.64f, 1f, 0.64f, rotX = 68f, r = 0.84f, g = 0.98f, b = 1.0f, emissive = 0.72f + castGlow)
        for (i in 0..3) {
            val ang = Math.toRadians((t * 95f + i * 90f).toDouble())
            val sx = (cos(ang) * 0.52f).toFloat()
            val sz = (sin(ang) * 0.52f).toFloat() + backShift
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, sx, y - 0.12f, sz, 0.10f, 0.30f, 0.10f, r = 0.38f, g = 0.84f, b = 1.0f, emissive = 0.65f)
        }
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, y + 0.08f, backShift + 0.24f, 0.04f, 0.04f, 0.03f, r = 0.92f, g = 1.0f, b = 1.0f, emissive = 0.98f)
        }
    }

    private fun drawVoidAcolyte(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = floatBob * 0.7f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.56f + y, backShift, 0.38f, 0.88f, 0.38f, r = 0.16f, g = 0.12f, b = 0.34f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.22f + y, backShift, 0.23f, 0.56f, 0.21f, r = 0.24f, g = 0.18f, b = 0.48f)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.72f + y, backShift, 0.26f, 0.44f, 0.26f, r = 0.14f, g = 0.10f, b = 0.30f)
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift + 0.08f, 0.16f, 0.18f, 0.16f, r = 0.06f, g = 0.04f, b = 0.12f)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, t * 75f, scale, 0f, 1.38f + y, backShift - 0.18f, 0.54f, 1f, 0.54f, rotX = 90f, r = 0.58f, g = 0.32f, b = 0.98f, emissive = 0.72f + castGlow)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.055f, 1.68f + y, backShift + 0.22f, 0.036f, 0.036f, 0.025f, r = 0.62f, g = 0.92f, b = 1.0f, emissive = 0.98f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.24f, pivotY = 1.34f + y, pivotZ = backShift,
                jointRotX = -38f - castPose * 52f, offsetY = -0.24f,
                sx = 0.075f, sy = 0.46f, sz = 0.075f, r = 0.26f, g = 0.20f, b = 0.52f
            )
        }
    }

    private fun drawJungleStalker(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val gait = sin(t * 7.2f)
        val pounce = castPose * 0.25f - hitRecoil * 0.14f
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 0.66f, backShift + pounce, 0.42f, 0.36f, 0.92f, r = 0.14f, g = 0.48f, b = 0.24f, emissive = hitGlow)
        // Dorsal moss-fern ridge
        for (i in -1..1) {
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 0.90f, backShift + pounce + i * 0.24f, 0.09f, 0.22f, 0.14f, r = 0.28f, g = 0.86f, b = 0.40f, emissive = 0.25f + castGlow)
        }
        for (lx in listOf(-0.18f, 0.18f)) {
            for (lz in listOf(-0.34f, 0.34f)) {
                val sw = (if (lz > 0f) 1f else -1f) * (if (lx > 0f) 1f else -1f) * gait * 24f
                ctx.drawLocalPivoted(
                    ctx.cylinderMesh, x, 0f, z, yaw, scale,
                    pivotX = lx, pivotY = 0.52f, pivotZ = backShift + pounce + lz,
                    jointRotX = sw, offsetY = -0.26f,
                    sx = 0.10f, sy = 0.52f, sz = 0.10f, r = 0.12f, g = 0.40f, b = 0.20f
                )
            }
        }
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 0.86f, backShift + pounce + 0.54f, 0.22f, 0.20f, 0.28f, r = 0.18f, g = 0.56f, b = 0.28f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.09f, 0.90f, backShift + pounce + 0.78f, 0.042f, 0.042f, 0.03f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.95f)
            ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, s * 0.12f, 1.06f, backShift + pounce + 0.44f, 0.07f, 0.16f, 0.07f, rotZ = s * 16f, r = 0.24f, g = 0.72f, b = 0.34f)
        }
        // Whip-vine hinged tail
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0f, pivotY = 0.72f, pivotZ = backShift + pounce - 0.46f,
            jointRotY = sin(t * 6.5f) * 26f, jointRotX = -58f,
            offsetY = 0.28f, sx = 0.07f, sy = 0.58f, sz = 0.07f, r = 0.20f, g = 0.68f, b = 0.30f
        )
    }

    private fun drawSandGolem(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.62f, pivotZ = backShift,
                jointRotX = s * walk * 14f, offsetY = -0.31f,
                sx = 0.22f, sy = 0.62f, sz = 0.24f, r = 0.76f, g = 0.60f, b = 0.34f
            )
            ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, s * 0.46f, 1.54f, backShift, 0.24f, 0.24f, 0.26f, rotZ = s * 12f, r = 0.88f, g = 0.70f, b = 0.32f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = 1.46f, pivotZ = backShift,
                jointRotX = -18f - castPose * 52f, offsetY = -0.38f,
                sx = 0.20f, sy = 0.76f, sz = 0.20f, r = 0.78f, g = 0.62f, b = 0.34f
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.70f, 0.78f, 0.44f, r = 0.80f, g = 0.64f, b = 0.36f, emissive = hitGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 65f, scale, 0f, 1.24f, backShift + 0.23f, 0.14f, 0.22f, 0.06f, r = 0.24f, g = 0.90f, b = 1.0f, emissive = 0.92f)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.72f, backShift, 0.32f, 0.32f, 0.32f, r = 0.84f, g = 0.68f, b = 0.38f)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 2.00f, backShift, 0.36f, 0.26f, 0.36f, r = 0.94f, g = 0.76f, b = 0.22f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.08f, 1.74f, backShift + 0.17f, 0.04f, 0.04f, 0.03f, r = 0.28f, g = 0.96f, b = 1.0f, emissive = 0.95f)
        }
    }

    private fun drawSteamSentinel(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 3.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.17f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * walk * 16f, offsetY = -0.33f,
                sx = 0.14f, sy = 0.66f, sz = 0.14f, r = 0.44f, g = 0.36f, b = 0.26f
            )
            // Cannon-gauntlet arms
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.38f, pivotY = 1.38f, pivotZ = backShift,
                jointRotX = -42f - castPose * 46f, offsetY = -0.28f,
                sx = 0.13f, sy = 0.60f, sz = 0.13f, r = 0.74f, g = 0.56f, b = 0.24f, emissive = castGlow * 0.6f
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift, 0.56f, 0.70f, 0.38f, r = 0.54f, g = 0.42f, b = 0.24f, emissive = hitGlow)
        // Boiler pressure core
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.18f, backShift + 0.19f, 0.14f, 0.14f, 0.10f, r = 1.0f, g = 0.56f, b = 0.14f, emissive = 0.90f)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.68f, backShift, 0.22f, 0.26f, 0.22f, r = 0.68f, g = 0.52f, b = 0.26f)
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.70f, backShift + 0.19f, 0.20f, 0.06f, 0.04f, r = 0.38f, g = 0.94f, b = 1.0f, emissive = 0.96f)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.62f, backShift - 0.20f, 0.09f, 0.48f, 0.09f, r = 0.34f, g = 0.28f, b = 0.24f)
    }

    private fun drawBogReaper(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.18f + floatBob * 1.1f
        ctx.drawLocal(ctx.skirtMesh, x, 0f, z, yaw, scale, 0f, 0.58f + y, backShift, 0.40f, 0.96f, 0.38f, r = 0.14f, g = 0.24f, b = 0.22f, emissive = hitGlow)
        ctx.drawLocal(ctx.cylinderMesh, x, 0f, z, yaw, scale, 0f, 1.24f + y, backShift, 0.22f, 0.56f, 0.20f, r = 0.18f, g = 0.32f, b = 0.28f)
        // Hooded cowl
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.74f + y, backShift - 0.02f, 0.28f, 0.48f, 0.28f, r = 0.12f, g = 0.20f, b = 0.18f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.06f, 1.64f + y, backShift + 0.16f, 0.038f, 0.038f, 0.026f, r = 0.45f, g = 1.0f, b = 0.60f, emissive = 0.98f)
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.26f, pivotY = 1.36f + y, pivotZ = backShift,
                jointRotX = -38f - castPose * 50f, offsetY = -0.24f,
                sx = 0.07f, sy = 0.46f, sz = 0.07f, r = 0.82f, g = 0.80f, b = 0.72f
            )
        }
        // Spectral scythe attached to right hand
        ctx.drawLocalPivoted(
            ctx.cylinderMesh, x, 0f, z, yaw, scale,
            pivotX = 0.28f, pivotY = 1.24f + y, pivotZ = backShift + 0.30f,
            jointRotX = -22f - castPose * 36f, offsetY = 0.22f,
            sx = 0.04f, sy = 1.48f, sz = 0.04f, r = 0.26f, g = 0.42f, b = 0.36f, emissive = 0.25f + castGlow
        )
        ctx.drawLocalPivoted(
            ctx.boxMesh, x, 0f, z, yaw, scale,
            pivotX = 0.28f, pivotY = 1.24f + y, pivotZ = backShift + 0.30f,
            jointRotX = -22f - castPose * 36f, offsetY = 0.92f, offsetZ = 0.22f,
            sx = 0.04f, sy = 0.12f, sz = 0.56f, r = 0.45f, g = 1.0f, b = 0.65f, emissive = 0.78f + castGlow
        )
    }

    private fun drawReefKrakeling(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        floatBob: Float, backShift: Float, castPose: Float, hitGlow: Float, castGlow: Float
    ) {
        val y = 0.25f + floatBob
        ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, 0f, 1.18f + y, backShift, 0.32f, 0.42f, 0.34f, r = 0.20f, g = 0.46f, b = 0.88f, emissive = 0.22f + hitGlow)
        ctx.drawLocal(ctx.coneMesh, x, 0f, z, yaw, scale, 0f, 1.66f + y, backShift - 0.06f, 0.22f, 0.42f, 0.24f, rotX = -22f, r = 0.26f, g = 0.58f, b = 0.96f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocal(ctx.sphereMesh, x, 0f, z, yaw, scale, s * 0.11f, 1.24f + y, backShift + 0.29f, 0.05f, 0.05f, 0.03f, r = 1.0f, g = 0.88f, b = 0.22f, emissive = 0.95f)
            // Attached reef ear-fins
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.28f, pivotY = 1.32f + y, pivotZ = backShift,
                jointRotZ = s * (20f + sin(t * 7f) * 16f), offsetX = s * 0.18f,
                sx = 0.36f, sy = 0.24f, sz = 0.04f, r = 0.35f, g = 0.88f, b = 1.0f, emissive = 0.58f + castGlow
            )
        }
        // 4 swirling lower tentacles anchored beneath mantle
        for (i in 0..3) {
            val ang = (i - 1.5f) * 34f
            val wave = sin(t * 5.2f + i) * 20f
            ctx.drawLocalPivoted(
                ctx.cylinderMesh, x, 0f, z, yaw, scale,
                pivotX = (i - 1.5f) * 0.12f, pivotY = 0.86f + y, pivotZ = backShift,
                jointRotY = ang, jointRotX = -14f + wave - castPose * 32f,
                offsetY = -0.34f, sx = 0.08f, sy = 0.68f, sz = 0.08f,
                r = 0.22f, g = 0.52f, b = 0.92f
            )
        }
    }

    private fun drawCometColossus(
        ctx: WorldRenderContext, x: Float, z: Float, yaw: Float, t: Float, scale: Float,
        backShift: Float, castPose: Float, hitRecoil: Float, hitGlow: Float, castGlow: Float
    ) {
        val walk = sin(t * 2.8f)
        for (s in listOf(-1f, 1f)) {
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.22f, pivotY = 0.66f, pivotZ = backShift,
                jointRotX = s * walk * 14f, offsetY = -0.33f,
                sx = 0.22f, sy = 0.66f, sz = 0.22f, r = 0.28f, g = 0.26f, b = 0.58f
            )
            // Starlight crystal shoulders
            ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, s * 0.48f, 1.60f, backShift, 0.20f, 0.32f, 0.20f, rotZ = s * 22f, r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.65f)
            ctx.drawLocalPivoted(
                ctx.boxMesh, x, 0f, z, yaw, scale,
                pivotX = s * 0.46f, pivotY = 1.50f, pivotZ = backShift,
                jointRotX = -22f - castPose * 52f, offsetY = -0.40f,
                sx = 0.18f, sy = 0.80f, sz = 0.18f, r = 0.36f, g = 0.32f, b = 0.72f, emissive = 0.22f + castGlow
            )
        }
        ctx.drawLocal(ctx.boxMesh, x, 0f, z, yaw, scale, 0f, 1.20f, backShift, 0.68f, 0.80f, 0.44f, r = 0.26f, g = 0.24f, b = 0.54f, emissive = hitGlow)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, t * 90f, scale, 0f, 1.24f, backShift + 0.24f, 0.16f, 0.24f, 0.08f, r = 0.50f, g = 0.94f, b = 1.0f, emissive = 0.96f)
        ctx.drawLocal(ctx.diamondMesh, x, 0f, z, yaw, scale, 0f, 1.78f, backShift, 0.28f, 0.38f, 0.28f, r = 0.42f, g = 0.76f, b = 1.0f, emissive = 0.62f)
        ctx.drawLocal(ctx.ringMesh, x, 0f, z, -t * 75f, scale, 0f, 1.44f, backShift - 0.22f, 0.78f, 1f, 0.78f, rotX = 75f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.72f + castGlow)
    }
}
