package com.example.world3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke sculpted 3D spell animations for Fire, Ice, and Storm schools
 * (trained spells, Treasure Cards, and elemental Gear/Relic spells).
 */
internal object SpellAnimationsElemental3D {

    // ==================== FIRE SPELLS ====================

    fun drawCinderLynx(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.78f) {
            val lp = ((p - 0.24f) / 0.54f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * lp
            val z = cz + (tz - cz) * lp
            val y = 0.62f + sin(lp * PI.toFloat()) * 1.65f
            val pitch = -28f + lp * 56f
            // Quadruped lynx body + feline head + tufted lynx ears + blazing tail
            ctx.drawLocal(ctx.quadrupedBodyMesh, x, y, z, yaw, 1.05f, 0f, 0f, 0f, 0.34f, 0.32f, 0.52f, rotX = pitch, r = 0.96f, g = 0.34f, b = 0.10f, emissive = 0.85f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.felineHeadMesh, x, y + 0.14f, z, yaw, 1.05f, 0f, 0f, 0.38f, 0.28f, 0.28f, 0.30f, rotX = pitch * 0.5f, r = 1.0f, g = 0.52f, b = 0.14f, emissive = 0.92f, mat = MaterialPreset.LAVA)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.coneMesh, x, y + 0.36f, z, yaw, 1.05f, s * 0.11f, 0f, 0.34f, 0.05f, 0.18f, 0.05f, rotZ = -s * 16f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.96f)
                ctx.drawLocal(ctx.animalLegMesh, x, y - 0.14f, z, yaw, 1.05f, s * 0.14f, 0f, 0.22f, 0.12f, 0.28f, 0.12f, rotX = -26f + lp * 42f, r = 0.92f, g = 0.30f, b = 0.08f, emissive = 0.80f)
                ctx.drawLocal(ctx.animalLegMesh, x, y - 0.14f, z, yaw, 1.05f, s * 0.14f, 0f, -0.22f, 0.12f, 0.28f, 0.12f, rotX = 30f - lp * 40f, r = 0.92f, g = 0.30f, b = 0.08f, emissive = 0.80f)
            }
            ctx.drawLocal(ctx.coneMesh, x, y + 0.16f, z, yaw, 1.05f, 0f, 0f, -0.44f, 0.08f, 0.34f, 0.08f, rotX = -48f, r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.96f, mat = MaterialPreset.LAVA)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.42f, 0.12f, 1.0f, 0.86f, 0.25f)
    }

    fun drawEmberSprite(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val ep = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val sx = cx + sin(t * 9f) * 0.42f
            val sz = cz + 0.62f * (if (tz < cz) -1f else 1f)
            val bounce = 1.25f + abs(sin(t * 14f)) * 0.28f
            ctx.drawLocal(ctx.torsoMesh, sx, bounce, sz, yaw, 0.85f, 0f, 0f, 0f, 0.22f, 0.42f, 0.20f, r = 0.98f, g = 0.38f, b = 0.10f, emissive = 0.90f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.impHeadMesh, sx, bounce + 0.36f, sz, yaw, 0.85f, 0f, 0f, 0f, 0.28f, 0.28f, 0.28f, r = 1.0f, g = 0.72f, b = 0.20f, emissive = 0.95f)
            for (k in 0..3) {
                val kProg = (ep * 1.45f - k * 0.14f).coerceIn(0f, 1f)
                val bx = sx + (tx - sx) * kProg + sin(kProg * 8f + k) * 0.18f
                val bz = sz + (tz - sz) * kProg
                val by = bounce + 0.25f + sin(kProg * PI.toFloat()) * (0.75f + k * 0.22f)
                ctx.drawMesh(ctx.sphereMesh, bx, by, bz, 0.18f, 0.18f, 0.18f, r = 1.0f, g = 0.48f + k * 0.08f, b = 0.12f, emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.40f, 0.10f, 1.0f, 0.84f, 0.24f)
    }

    fun drawCinderLash(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val wp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val segments = 9
            for (s in 0..segments) {
                val u = (s / segments.toFloat()) * wp.coerceAtLeast(0.18f)
                val wave = sin(u * PI.toFloat() * 3.0f - wp * 14f) * (0.48f * (1f - u * 0.4f))
                val perpX = cos(Math.toRadians(yaw.toDouble())).toFloat()
                val perpZ = -sin(Math.toRadians(yaw.toDouble())).toFloat()
                val wx = cx + (tx - cx) * u + perpX * wave
                val wz = cz + (tz - cz) * u + perpZ * wave
                val wy = 1.15f + sin(u * PI.toFloat()) * 0.85f
                val rad = 0.16f - (s / segments.toFloat()) * 0.07f
                ctx.drawMesh(ctx.sphereMesh, wx, wy, wz, rad, rad, rad * 1.4f, rotY = yaw, r = 1.0f, g = 0.36f + u * 0.46f, b = 0.10f, emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.36f, 0.08f, 1.0f, 0.82f, 0.20f)
    }

    fun drawSolarPhoenix(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.78f) {
            val sp = ((p - 0.22f) / 0.56f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 1.30f + sin(sp * PI.toFloat()) * 2.30f
            val flap = sin(t * 20f) * 38f
            ctx.drawLocal(ctx.birdBodyMesh, x, y, z, yaw, 1.15f, 0f, 0f, 0f, 0.36f, 0.36f, 0.56f, rotX = -18f, r = 1.0f, g = 0.56f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.coneMesh, x, y + 0.36f, z, yaw, 1.15f, 0f, 0f, 0.14f, 0.08f, 0.34f, 0.08f, rotX = -35f, r = 1.0f, g = 0.92f, b = 0.26f, emissive = 0.98f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.featheredWingMesh, x, y + 0.08f, z, yaw, 1.15f, s * 0.16f, 0f, 0f, jointRotZ = s * flap, sx = s * 1.18f, sy = 0.54f, sz = 0.42f, r = 1.0f, g = 0.84f, b = 0.20f, emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
            for (tp in 1..3) {
                ctx.drawLocal(ctx.coneMesh, x, y - tp * 0.12f, z, yaw, 1f, (tp - 2) * 0.10f, 0f, -0.45f - tp * 0.18f, 0.06f, 0.48f, 0.06f, rotX = -82f, r = 1.0f, g = 0.72f, b = 0.16f, emissive = 0.92f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.58f, 0.12f, 1.0f, 0.92f, 0.28f)
    }

    fun drawMeteorShower(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.24f..0.72f) {
            val mp = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            targets.forEachIndexed { idx, (tx, tz) ->
                for (m in 0..2) {
                    val delay = ((m * 0.11f + idx * 0.05f) % 0.24f)
                    val prog = ((mp - delay) / (1f - delay)).coerceIn(0f, 1f)
                    val my = (1f - prog) * 6.8f + 0.45f
                    val mx = tx + (1f - prog) * (if (m % 2 == 0) 1.9f else -1.5f)
                    val mz = tz + (1f - prog) * 1.4f
                    ctx.drawMesh(ctx.rockMesh, mx, my, mz, 0.56f, 0.56f, 0.56f, rotY = t * 240f, rotX = t * 180f, r = 0.98f, g = 0.36f, b = 0.10f, emissive = 0.95f, mat = MaterialPreset.LAVA)
                    ctx.drawMesh(ctx.coneMesh, mx + 0.25f, my + 0.55f, mz + 0.2f, 0.34f, 0.95f, 0.34f, rotZ = -24f, rotX = 18f, r = 1.0f, g = 0.78f, b = 0.18f, a = 0.85f, emissive = 0.96f, mat = MaterialPreset.LAVA)
                }
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.38f, 0.10f, 1.0f, 0.84f, 0.22f) }
    }

    fun drawPyreWyrmAnvil(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val ap = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val anvilY = if (ap < 0.45f) 4.6f - (ap / 0.45f) * 3.85f else 0.75f
            // Dropping obsidian forge anvil + horned horn-end
            ctx.drawMesh(ctx.boxMesh, tx, anvilY, tz, 0.92f, 0.48f, 0.50f, rotY = 18f, r = 0.24f, g = 0.20f, b = 0.26f, emissive = 0.48f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawMesh(ctx.coneMesh, tx + 0.55f, anvilY + 0.08f, tz, 0.18f, 0.52f, 0.18f, rotZ = -90f, r = 0.36f, g = 0.30f, b = 0.36f, mat = MaterialPreset.METAL_STEEL)
            // Coiled Pyre Wyrm swooping above the anvil breathing molten forge fire
            val wx = cx + (tx - cx) * (ap * 0.72f)
            val wz = cz + (tz - cz) * (ap * 0.72f)
            val wy = 2.05f + sin(ap * PI.toFloat()) * 1.15f
            ctx.drawLocal(ctx.dragonHeadMesh, wx, wy, wz, yaw, 1.05f, 0f, 0f, 0f, 0.42f, 0.42f, 0.52f, r = 1.0f, g = 0.50f, b = 0.12f, emissive = 0.92f, mat = MaterialPreset.LAVA)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.dragonWingMesh, wx, wy, wz, yaw, 1.05f, s * 0.16f, 0f, -0.15f, jointRotZ = s * sin(t * 16f) * 30f, sx = s * 1.0f, sy = 0.52f, sz = 0.36f, r = 0.96f, g = 0.32f, b = 0.10f, emissive = 0.86f, mat = MaterialPreset.LAVA)
            }
            ctx.drawMesh(ctx.coneMesh, tx, anvilY + 0.85f, tz, 0.38f, 1.05f, 0.38f, r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.96f, mat = MaterialPreset.LAVA)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.45f, 0.10f, 1.0f, 0.82f, 0.22f)
    }

    fun drawMagmaDragonSweep(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.78f) {
            val dp = ((p - 0.22f) / 0.56f).coerceIn(0f, 1f)
            val avgX = targets.map { it.first }.average().toFloat()
            val avgZ = targets.map { it.second }.average().toFloat()
            val arcX = cx + (avgX - cx) * (dp * 0.82f) + sin(dp * PI.toFloat() * 1.5f) * 1.2f
            val arcZ = cz + (avgZ - cz) * (dp * 0.82f)
            val arcY = 2.25f + sin(dp * PI.toFloat()) * 1.55f
            val dragonYaw = Math.toDegrees(atan2((avgX - cx).toDouble(), (avgZ - cz).toDouble())).toFloat()
            val flap = sin(t * 14f) * 36f
            ctx.drawLocal(ctx.serpentBodyMesh, arcX, arcY, arcZ, dragonYaw, 1.25f, 0f, 0f, 0f, 0.42f, 0.42f, 0.82f, r = 0.90f, g = 0.26f, b = 0.10f, emissive = 0.85f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.dragonHeadMesh, arcX, arcY + 0.22f, arcZ, dragonYaw, 1.25f, 0f, 0f, 0.54f, 0.42f, 0.42f, 0.52f, r = 1.0f, g = 0.56f, b = 0.14f, emissive = 0.94f, mat = MaterialPreset.LAVA)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.dragonWingMesh, arcX, arcY + 0.18f, arcZ, dragonYaw, 1.25f, s * 0.22f, 0f, 0f, jointRotZ = s * flap, sx = s * 1.40f, sy = 0.68f, sz = 0.46f, r = 1.0f, g = 0.64f, b = 0.14f, emissive = 0.88f, mat = MaterialPreset.LAVA)
            }
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.coneMesh, (arcX + tx) * 0.5f, (arcY + 0.7f) * 0.5f, (arcZ + tz) * 0.5f, 0.46f, 1.9f, 0.46f, rotX = 52f, rotY = dragonYaw, r = 1.0f, g = 0.76f, b = 0.18f, a = 0.82f, emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.46f, 0.12f, 1.0f, 0.88f, 0.25f) }
    }

    fun drawHeliosNova(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.78f) {
            val np = ((p - 0.22f) / 0.56f).coerceIn(0f, 1f)
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            val sunRad = 0.55f + sin(np * PI.toFloat()) * 0.65f
            ctx.drawMesh(ctx.sphereMesh, mx, 2.75f, mz, sunRad, sunRad, sunRad, r = 1.0f, g = 0.90f, b = 0.26f, emissive = 1.0f, mat = MaterialPreset.LAVA)
            for (rIdx in 0..1) {
                val ringScale = 0.95f + np * (2.6f + rIdx * 0.9f)
                ctx.drawMesh(ctx.torusMesh, mx, 2.75f, mz, ringScale, 0.35f, ringScale, rotY = t * 240f, rotX = if (rIdx == 0) 25f else -25f, r = 1.0f, g = 0.58f, b = 0.12f, a = (1f - np).coerceIn(0.25f, 1f), emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
            for (ray in 0..7) {
                val ang = ray * 45f + t * 90f
                val rad = 1.1f + np * 2.2f
                ctx.drawMesh(ctx.bladeMesh, mx + cos(Math.toRadians(ang.toDouble())).toFloat() * rad, 1.45f, mz + sin(Math.toRadians(ang.toDouble())).toFloat() * rad, 0.16f, 1.45f, 0.10f, rotY = -ang, rotZ = 35f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.98f)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.68f, 0.16f, 1.0f, 0.94f, 0.30f) }
    }

    fun drawAshenEfreet(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val ep = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val djinnY = 0.55f + sin(ep * PI.toFloat()) * 0.92f
            val slashRot = -65f + ep * 165f
            ctx.drawMesh(ctx.vortexWispMesh, tx, 0.65f, tz + 1.15f, 0.72f, 0.72f, 0.72f, rotY = t * 260f, r = 0.32f, g = 0.22f, b = 0.24f, emissive = 0.55f, mat = MaterialPreset.SHADOW)
            ctx.drawLocal(ctx.torsoMesh, tx, djinnY + 1.05f, tz + 1.15f, yaw + 180f, 1.3f, 0f, 0f, 0f, 0.38f, 0.74f, 0.28f, r = 0.96f, g = 0.34f, b = 0.10f, emissive = 0.85f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.impHeadMesh, tx, djinnY + 1.82f, tz + 1.15f, yaw + 180f, 1.3f, 0f, 0f, 0f, 0.30f, 0.32f, 0.30f, r = 1.0f, g = 0.58f, b = 0.16f, emissive = 0.92f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, tx, djinnY + 2.08f, tz + 1.15f, yaw + 180f, 1.3f, s * 0.14f, 0f, 0f, 0.06f, 0.32f, 0.06f, rotZ = -s * 24f, r = 1.0f, g = 0.86f, b = 0.24f, emissive = 0.95f)
            }
            ctx.drawMesh(ctx.bladeMesh, tx, 1.35f, tz + 0.55f, 0.26f, 1.45f, 0.12f, rotZ = slashRot, rotY = yaw, r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.98f, mat = MaterialPreset.METAL_GOLD)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.42f, 0.10f, 1.0f, 0.86f, 0.22f)
    }

    fun drawHeliosSerpent(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            for (seg in 0..5) {
                val u = (sp - seg * 0.06f).coerceIn(0f, 1f)
                val sx = cx + (tx - cx) * u + sin(u * 12f + seg) * 0.38f
                val sz = cz + (tz - cz) * u
                val sy = 0.8f + sin(u * PI.toFloat()) * 1.95f
                if (seg == 0) {
                    ctx.drawLocal(ctx.dragonHeadMesh, sx, sy, sz, yaw, 1.0f, 0f, 0f, 0f, 0.38f, 0.38f, 0.46f, r = 1.0f, g = 0.84f, b = 0.20f, emissive = 0.98f, mat = MaterialPreset.LAVA)
                } else {
                    val rad = (0.36f - seg * 0.03f).coerceAtLeast(0.16f)
                    ctx.drawLocal(ctx.serpentBodyMesh, sx, sy, sz, yaw, 1f, 0f, 0f, 0f, rad, rad, rad * 1.4f, r = 1.0f, g = 0.62f - seg * 0.05f, b = 0.14f, emissive = 0.92f, mat = MaterialPreset.LAVA)
                }
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.64f, 0.16f, 1.0f, 0.92f, 0.30f)
    }

    // ==================== ICE SPELLS ====================

    fun drawRimeScarab(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val sp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 0.38f + sin(t * 28f) * 0.06f + sin(sp * PI.toFloat()) * 0.48f
            ctx.drawLocal(ctx.scarabShellMesh, x, y, z, yaw, 1.05f, 0f, 0f, 0f, 0.38f, 0.28f, 0.44f, r = 0.38f, g = 0.88f, b = 1.0f, emissive = 0.84f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                for (leg in -1..1) {
                    val scuttle = sin(t * 28f + leg * 1.8f) * 24f
                    ctx.drawLocal(ctx.animalLegMesh, x, y - 0.04f, z, yaw, 1f, s * 0.20f, 0f, leg * 0.14f, 0.08f, 0.18f, 0.08f, rotZ = s * (42f + scuttle), r = 0.68f, g = 0.96f, b = 1.0f, emissive = 0.85f)
                }
            }
            ctx.drawLocal(ctx.diamondMesh, x, y + 0.18f, z, yaw, 1f, 0f, 0f, 0f, 0.16f, 0.18f, 0.16f, r = 0.88f, g = 0.99f, b = 1.0f, emissive = 0.95f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.90f, 1.0f, 0.86f, 0.98f, 1.0f)
    }

    fun drawFrostGolem(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val fp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val gx = tx - sin(Math.toRadians(yaw.toDouble())).toFloat() * 0.8f
            val gz = tz - cos(Math.toRadians(yaw.toDouble())).toFloat() * 0.8f
            // Stacked Frost Golem lobbing glowing snowballs
            ctx.drawMesh(ctx.rockMesh, gx, 0.42f, gz, 0.42f, 0.38f, 0.42f, r = 0.82f, g = 0.94f, b = 1.0f, emissive = 0.45f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawMesh(ctx.rockMesh, gx, 0.95f, gz, 0.34f, 0.34f, 0.34f, r = 0.88f, g = 0.97f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawMesh(ctx.sphereMesh, gx, 1.38f, gz, 0.24f, 0.24f, 0.24f, r = 0.94f, g = 0.99f, b = 1.0f, emissive = 0.60f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.coneMesh, gx, 1.38f, gz, yaw, 1f, 0f, 0f, 0.22f, 0.05f, 0.22f, 0.05f, rotX = 90f, r = 1.0f, g = 0.52f, b = 0.12f, emissive = 0.6f)
            val bx = cx + (tx - cx) * fp
            val bz = cz + (tz - cz) * fp
            val by = 1.25f + sin(fp * PI.toFloat()) * 1.15f
            ctx.drawMesh(ctx.sphereMesh, bx, by, bz, 0.34f, 0.34f, 0.34f, r = 0.92f, g = 0.98f, b = 1.0f, emissive = 0.72f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.46f, 0.92f, 1.0f, 0.88f, 0.98f, 1.0f)
    }

    fun drawBlizzardHailstorm(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.24f..0.76f) {
            val bp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.torusMesh, tx, 2.55f, tz, 1.85f, 0.55f, 1.85f, rotY = t * 280f, r = 0.52f, g = 0.92f, b = 1.0f, a = 0.85f, emissive = 0.86f, mat = MaterialPreset.ICE_CRYSTAL)
                for (i in 0..5) {
                    val ang = i * 60f + t * 140f
                    val ix = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.72f
                    val iz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.72f
                    val iy = (4.0f - ((bp * 1.4f + i * 0.15f) % 1f) * 3.6f).coerceAtLeast(0.2f)
                    ctx.drawMesh(ctx.coneMesh, ix, iy, iz, 0.16f, 0.68f, 0.16f, rotX = 180f, r = 0.76f, g = 0.96f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.ICE_CRYSTAL)
                }
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.45f, 0.92f, 1.0f, 0.86f, 0.98f, 1.0f) }
    }

    fun drawGlacierWyvern(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val wp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * wp
            val z = cz + (tz - cz) * wp
            val y = 1.65f + sin(wp * PI.toFloat()) * 1.65f
            val flap = sin(t * 16f) * 34f
            ctx.drawLocal(ctx.capsuleMesh, x, y, z, yaw, 1.15f, 0f, 0f, 0f, 0.24f, 0.64f, 0.24f, rotX = 72f, r = 0.34f, g = 0.82f, b = 1.0f, emissive = 0.78f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.dragonHeadMesh, x, y + 0.20f, z, yaw, 1.15f, 0f, 0f, 0.46f, 0.36f, 0.34f, 0.44f, r = 0.68f, g = 0.95f, b = 1.0f, emissive = 0.90f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.dragonWingMesh, x, y + 0.12f, z, yaw, 1.15f, s * 0.16f, 0f, 0f, jointRotZ = s * flap, sx = s * 1.12f, sy = 0.54f, sz = 0.38f, r = 0.68f, g = 0.95f, b = 1.0f, emissive = 0.88f, mat = MaterialPreset.ICE_CRYSTAL)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.44f, 0.92f, 1.0f, 0.86f, 0.98f, 1.0f)
    }

    fun drawBorealTitanSlam(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val gp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat() + 1.4f
            val slamArm = if (gp < 0.5f) -115f else -115f + ((gp - 0.5f) * 2f) * 135f
            ctx.drawLocal(ctx.torsoMesh, cx, 1.75f, cz, 180f, 1.6f, 0f, 0f, 0f, 0.44f, 0.82f, 0.36f, r = 0.42f, g = 0.82f, b = 0.98f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.headMesh, cx, 2.58f, cz, 180f, 1.6f, 0f, 0f, 0f, 0.24f, 0.28f, 0.24f, r = 0.78f, g = 0.94f, b = 1.0f, emissive = 0.72f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, cx, 2.86f, cz, 180f, 1.6f, s * 0.16f, 0f, 0f, 0.06f, 0.28f, 0.06f, rotZ = -s * 28f, r = 0.92f, g = 0.98f, b = 1.0f, emissive = 0.82f)
                ctx.drawLocalPivoted(ctx.capsuleMesh, cx, 2.25f, cz, 180f, 1.6f, s * 0.48f, 0f, 0f, jointRotX = slamArm, offsetY = -0.35f, sx = 0.14f, sy = 0.72f, sz = 0.14f, r = 0.62f, g = 0.92f, b = 1.0f, emissive = 0.75f, mat = MaterialPreset.ICE_CRYSTAL)
            }
            // Giant Ice Warhammer
            ctx.drawLocalPivoted(ctx.columnMesh, cx, 2.25f, cz, 180f, 1.6f, 0.48f, 0f, 0f, jointRotX = slamArm, offsetY = -0.75f, sx = 0.09f, sy = 1.1f, sz = 0.09f, r = 0.75f, g = 0.94f, b = 1.0f, emissive = 0.85f)
            ctx.drawLocalPivoted(ctx.boxMesh, cx, 2.25f, cz, 180f, 1.6f, 0.48f, 0f, 0f, jointRotX = slamArm, offsetY = -1.25f, sx = 0.45f, sy = 0.34f, sz = 0.62f, r = 0.48f, g = 0.90f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.ICE_CRYSTAL)
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.44f, 0.92f, 1.0f, 0.86f, 0.98f, 1.0f) }
    }

    fun drawTundraMammoth(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val mp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * mp
            val z = cz + (tz - cz) * mp
            val stomp = abs(sin(t * 14f)) * 0.14f
            ctx.drawLocal(ctx.quadrupedBodyMesh, x, 0.92f + stomp, z, yaw, 1.35f, 0f, 0f, 0f, 0.52f, 0.50f, 0.64f, r = 0.46f, g = 0.34f, b = 0.26f, emissive = 0.35f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.headMesh, x, 1.12f + stomp, z, yaw, 1.35f, 0f, 0f, 0.48f, 0.32f, 0.32f, 0.32f, r = 0.54f, g = 0.40f, b = 0.30f, mat = MaterialPreset.FUR)
            // Trunk curving forward + ivory tusks
            ctx.drawLocal(ctx.hornMesh, x, 0.84f + stomp, z, yaw, 1.35f, 0f, 0f, 0.72f, 0.09f, 0.52f, 0.09f, rotX = 115f, r = 0.50f, g = 0.38f, b = 0.28f, mat = MaterialPreset.FUR)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.animalLegMesh, x, 0.45f + stomp, z, yaw, 1.35f, s * 0.22f, 0f, 0.26f, 0.16f, 0.42f, 0.16f, r = 0.40f, g = 0.30f, b = 0.22f, mat = MaterialPreset.FUR)
                ctx.drawLocal(ctx.animalLegMesh, x, 0.45f + stomp, z, yaw, 1.35f, s * 0.22f, 0f, -0.26f, 0.16f, 0.42f, 0.16f, r = 0.40f, g = 0.30f, b = 0.22f, mat = MaterialPreset.FUR)
                ctx.drawLocal(ctx.hornMesh, x, 0.96f + stomp, z, yaw, 1.35f, s * 0.22f, 0f, 0.68f, 0.08f, 0.62f, 0.08f, rotX = -62f, r = 0.96f, g = 0.96f, b = 0.92f, emissive = 0.55f, mat = MaterialPreset.SCALES_BONE)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.48f, 0.92f, 1.0f, 0.88f, 0.98f, 1.0f)
    }

    fun drawPermafrostSeraph(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val y = 2.75f - sp * 1.15f
            ctx.drawLocal(ctx.skirtMesh, tx, y, tz, yaw + 180f, 1f, 0f, 0f, 0f, 0.36f, 0.85f, 0.36f, r = 0.72f, g = 0.96f, b = 1.0f, emissive = 0.86f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.headMesh, tx, y + 0.72f, tz, yaw + 180f, 1f, 0f, 0f, 0f, 0.20f, 0.22f, 0.20f, r = 0.90f, g = 0.98f, b = 1.0f, emissive = 0.90f)
            ctx.drawMesh(ctx.torusMesh, tx, y + 1.05f, tz, 0.46f, 0.14f, 0.46f, rotY = t * 180f, r = 0.85f, g = 0.99f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.featheredWingMesh, tx, y + 0.38f, tz, yaw + 180f, 1f, s * 0.18f, 0f, 0f, jointRotZ = s * sin(t * 12f) * 28f, sx = s * 1.05f, sy = 0.54f, sz = 0.34f, r = 0.88f, g = 0.98f, b = 1.0f, emissive = 0.94f, mat = MaterialPreset.ICE_CRYSTAL)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.50f, 0.94f, 1.0f, 0.88f, 0.99f, 1.0f)
    }

    // ==================== STORM SPELLS ====================

    fun drawVoltSerpent(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val vp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            for (seg in 0..5) {
                val u = (vp - seg * 0.05f).coerceIn(0f, 1f)
                val sx = cx + (tx - cx) * u + sin(u * 18f + seg) * 0.38f
                val sz = cz + (tz - cz) * u
                val sy = 1.15f + cos(u * 14f) * 0.28f
                if (seg == 0) {
                    ctx.drawLocal(ctx.dragonHeadMesh, sx, sy, sz, yaw, 0.9f, 0f, 0f, 0f, 0.32f, 0.30f, 0.40f, r = 1.0f, g = 0.92f, b = 0.24f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
                } else {
                    ctx.drawLocal(ctx.serpentBodyMesh, sx, sy, sz, yaw, 0.9f, 0f, 0f, 0f, 0.24f, 0.24f, 0.40f, r = 0.34f, g = 0.86f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.38f, 0.82f, 1.0f, 1.0f, 0.92f, 0.28f)
    }

    fun drawSparkWingSwarm(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val bp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            for (b in 0..2) {
                val bx = cx + (tx - cx) * bp + (b - 1) * 0.62f
                val bz = cz + (tz - cz) * bp
                val by = 1.45f + sin(bp * PI.toFloat() + b) * 1.15f
                ctx.drawLocal(ctx.birdBodyMesh, bx, by, bz, yaw, 1f, 0f, 0f, 0f, 0.20f, 0.20f, 0.28f, r = 0.42f, g = 0.32f, b = 0.96f, emissive = 0.92f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(ctx.dragonWingMesh, bx, by, bz, yaw, 1f, s * 0.10f, 0f, 0f, jointRotZ = s * sin(t * 24f + b) * 38f, sx = s * 0.52f, sy = 0.26f, sz = 0.20f, r = 1.0f, g = 0.90f, b = 0.24f, emissive = 0.96f)
                }
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.74f, 1.0f, 1.0f, 0.90f, 0.26f)
    }

    fun drawRiptideShark(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val sp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 0.55f + sin(sp * PI.toFloat()) * 1.45f
            ctx.drawMesh(ctx.torusMesh, x, 0.18f, z, 1.45f, 0.55f, 1.45f, rotY = t * 180f, r = 0.20f, g = 0.72f, b = 1.0f, a = 0.78f, emissive = 0.82f, mat = MaterialPreset.WATER)
            ctx.drawLocal(ctx.capsuleMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.30f, 0.76f, 0.30f, rotX = 82f, r = 0.26f, g = 0.54f, b = 0.96f, emissive = 0.78f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.dragonHeadMesh, x, y + 0.04f, z, yaw, 1f, 0f, 0f, 0.38f, 0.32f, 0.28f, 0.38f, r = 0.32f, g = 0.64f, b = 0.98f, emissive = 0.85f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.bladeMesh, x, y + 0.38f, z, yaw, 1f, 0f, 0f, 0f, 0.08f, 0.46f, 0.26f, r = 0.98f, g = 0.88f, b = 0.25f, emissive = 0.92f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.25f, 0.80f, 1.0f, 1.0f, 0.92f, 0.26f)
    }

    fun drawMaelstromTempest(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat()
            for (layer in 0..3) {
                val r = 1.1f + layer * 0.65f
                ctx.drawMesh(ctx.torusMesh, cx, 0.45f + layer * 0.62f, cz, r, 0.45f, r, rotY = t * (260f - layer * 40f), r = 0.28f, g = 0.68f, b = 1.0f, a = 0.82f, emissive = 0.90f, mat = MaterialPreset.WATER)
            }
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.bladeMesh, tx, 1.85f, tz, 0.16f, 3.2f, 0.16f, rotY = t * 320f, r = 1.0f, g = 0.92f, b = 0.26f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.32f, 0.78f, 1.0f, 1.0f, 0.94f, 0.26f) }
    }

    fun drawAbyssalSurge(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat()
            // Cresting tidal arch wave + three plunging golden sea-trident prongs
            ctx.drawMesh(ctx.archMesh, cx, 0.95f + sin(sp * PI.toFloat()) * 1.1f, cz, 2.8f, 2.2f, 1.3f, r = 0.18f, g = 0.74f, b = 1.0f, a = 0.86f, emissive = 0.90f, mat = MaterialPreset.WATER)
            targets.forEach { (tx, tz) ->
                val dropY = 3.2f - sp * 1.95f
                ctx.drawMesh(ctx.columnMesh, tx, dropY, tz, 0.10f, 1.85f, 0.10f, r = 1.0f, g = 0.88f, b = 0.26f, emissive = 0.96f, mat = MaterialPreset.METAL_GOLD)
                for (prong in -1..1) {
                    ctx.drawMesh(ctx.bladeMesh, tx + prong * 0.24f, dropY + 0.85f, tz, 0.08f, 0.52f, 0.08f, r = 0.42f, g = 0.94f, b = 1.0f, emissive = 0.98f)
                }
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.22f, 0.84f, 1.0f, 1.0f, 0.94f, 0.30f) }
    }

    fun drawAbyssalKraken(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, isTcBolt: Boolean) {
        if (p in 0.22f..0.76f) {
            val kp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val rise = sin(kp * PI.toFloat())
            ctx.drawMesh(ctx.sphereMesh, tx, 0.4f + rise * 0.65f, tz, 0.52f, 0.68f, 0.52f, r = 0.32f, g = 0.22f, b = 0.78f, emissive = 0.86f, mat = MaterialPreset.SCALES_BONE)
            for (k in 0..5) {
                val ang = k * 60f + t * 65f
                val kx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
                val kz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
                ctx.drawMesh(ctx.tentacleMesh, kx, 0.35f + rise * 0.75f, kz, 0.30f, 1.45f * rise.coerceAtLeast(0.28f), 0.30f, rotY = -ang, rotZ = 18f, r = 0.42f, g = 0.26f, b = 0.90f, emissive = 0.88f, mat = MaterialPreset.SCALES_BONE)
            }
            val boltWidth = if (isTcBolt) 0.30f else 0.20f
            ctx.drawMesh(ctx.bladeMesh, tx, 2.25f - kp * 0.95f, tz, boltWidth, 2.4f, boltWidth, rotY = t * 300f, r = 1.0f, g = 0.92f, b = 0.28f, emissive = 0.98f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.68f, 1.0f, 1.0f, 0.92f, 0.26f)
    }

    fun drawThunderSovereign(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat() + 1.2f
            ctx.drawMesh(ctx.torsoMesh, cx, 1.95f, cz, 0.54f, 1.05f, 0.44f, rotY = 180f, r = 0.26f, g = 0.32f, b = 0.76f, emissive = 0.72f)
            ctx.drawMesh(ctx.headMesh, cx, 2.68f, cz, 0.32f, 0.36f, 0.32f, rotY = 180f, r = 0.98f, g = 0.88f, b = 0.26f, emissive = 0.88f)
            ctx.drawMesh(ctx.pharaohNemesMesh, cx, 2.74f, cz, 0.36f, 0.42f, 0.36f, rotY = 180f, r = 1.0f, g = 0.88f, b = 0.26f, emissive = 0.90f, mat = MaterialPreset.METAL_GOLD)
            val slamY = 2.6f - sp * 1.95f
            ctx.drawMesh(ctx.columnMesh, cx, slamY + 0.45f, cz - 0.85f, 0.08f, 0.85f, 0.08f, r = 0.75f, g = 0.85f, b = 1.0f, emissive = 0.90f)
            ctx.drawMesh(ctx.boxMesh, cx, slamY, cz - 0.85f, 0.68f, 0.44f, 0.44f, rotZ = t * 140f, r = 1.0f, g = 0.90f, b = 0.26f, emissive = 0.96f, mat = MaterialPreset.METAL_GOLD)
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.34f, 0.74f, 1.0f, 1.0f, 0.94f, 0.26f) }
    }

    fun drawDeepseaLeviathan(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val lp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            for (seg in 0..5) {
                val u = (lp + seg * 0.14f)
                val sx = tx + cos(u * PI.toFloat() * 1.4f) * 1.15f
                val sz = tz + sin(u * PI.toFloat() * 1.4f) * 1.15f
                val sy = 0.65f + sin(u * PI.toFloat()) * 1.45f
                if (seg == 0) {
                    ctx.drawMesh(ctx.dragonHeadMesh, sx, sy, sz, 0.56f, 0.54f, 0.68f, rotY = yaw, r = 0.24f, g = 0.78f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.SCALES_BONE)
                } else {
                    ctx.drawMesh(ctx.serpentBodyMesh, sx, sy, sz, 0.42f, 0.40f, 0.56f, rotY = u * 90f, r = 0.18f, g = 0.66f, b = 0.98f, emissive = 0.84f, mat = MaterialPreset.SCALES_BONE)
                }
            }
            ctx.drawMesh(ctx.torusMesh, tx, 0.22f, tz, 2.15f, 0.55f, 2.15f, rotY = t * 210f, r = 0.32f, g = 0.88f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.WATER)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.26f, 0.78f, 1.0f, 1.0f, 0.92f, 0.26f)
    }

    fun drawAstralOwlDive(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val op = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * op
            val z = cz + (tz - cz) * op
            val y = 3.25f - op * 1.85f + sin(op * PI.toFloat()) * 0.95f
            ctx.drawLocal(ctx.birdBodyMesh, x, y, z, yaw, 1.2f, 0f, 0f, 0f, 0.36f, 0.46f, 0.40f, r = 0.42f, g = 0.52f, b = 0.98f, emissive = 0.88f)
            ctx.drawLocal(ctx.owlHeadMesh, x, y + 0.38f, z, yaw, 1.2f, 0f, 0f, 0.22f, 0.30f, 0.30f, 0.30f, r = 0.72f, g = 0.78f, b = 1.0f, emissive = 0.95f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.featheredWingMesh, x, y + 0.14f, z, yaw, 1.2f, s * 0.18f, 0f, 0f, jointRotZ = s * sin(t * 16f) * 32f, sx = s * 1.25f, sy = 0.58f, sz = 0.40f, r = 1.0f, g = 0.92f, b = 0.30f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.45f, 0.65f, 1.0f, 1.0f, 0.94f, 0.28f)
    }

    fun drawArcJoltBolt(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float) {
        if (p in 0.22f..0.74f) {
            for (seg in 0..6) {
                val frac = seg / 6f
                val bx = cx + (tx - cx) * frac + sin(t * 48f + seg * 2.1f) * 0.30f
                val bz = cz + (tz - cz) * frac + cos(t * 40f + seg * 1.7f) * 0.26f
                ctx.drawMesh(ctx.diamondMesh, bx, 1.40f + sin(frac * 9f) * 0.25f, bz, 0.20f, 0.46f, 0.20f, rotZ = 38f, r = 0.48f, g = 0.94f, b = 1.0f, emissive = 0.98f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.92f, 1.0f, 1.0f, 0.94f, 0.28f)
    }
}
