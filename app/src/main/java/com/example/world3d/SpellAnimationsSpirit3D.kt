package com.example.world3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke sculpted 3D spell animations for Myth, Life, Death, and Balance schools
 * (trained spells, Treasure Cards, and spiritual/cosmic Gear/Relic spells).
 */
internal object SpellAnimationsSpirit3D {

    // ==================== MYTH SPELLS ====================

    fun drawRuneFangBat(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val mp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * mp
            val z = cz + (tz - cz) * mp
            val y = 1.35f + sin(mp * PI.toFloat()) * 1.05f
            ctx.drawLocal(ctx.impHeadMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.26f, 0.28f, 0.28f, r = 0.96f, g = 0.80f, b = 0.24f, emissive = 0.86f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.dragonWingMesh, x, y + 0.06f, z, yaw, 1f, s * 0.12f, 0f, 0f, jointRotZ = s * sin(t * 24f) * 36f, sx = s * 0.65f, sy = 0.34f, sz = 0.22f, r = 0.28f, g = 0.54f, b = 0.98f, emissive = 0.88f)
                ctx.drawLocal(ctx.hornMesh, x, y - 0.08f, z, yaw, 1f, s * 0.07f, 0f, 0.18f, 0.04f, 0.24f, 0.04f, rotX = 160f, r = 1.0f, g = 0.94f, b = 0.42f, emissive = 0.96f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.80f, 0.24f, 0.32f, 0.56f, 0.98f)
    }

    fun drawStoneTrollClub(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val mp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val swing = -75f + mp * 150f
            ctx.drawLocal(ctx.torsoMesh, tx, 1.05f, tz + 0.95f, yaw + 180f, 1.15f, 0f, 0f, 0f, 0.40f, 0.72f, 0.36f, r = 0.62f, g = 0.56f, b = 0.48f, mat = MaterialPreset.STONE)
            ctx.drawLocal(ctx.impHeadMesh, tx, 1.66f, tz + 0.95f, yaw + 180f, 1.15f, 0f, 0f, 0f, 0.28f, 0.28f, 0.28f, r = 0.68f, g = 0.62f, b = 0.54f, mat = MaterialPreset.STONE)
            ctx.drawLocalPivoted(ctx.trunkMesh, tx, 1.45f, tz + 0.95f, yaw + 180f, 1.15f, 0.34f, 0f, 0f, jointRotX = swing, offsetY = 0.58f, sx = 0.16f, sy = 1.20f, sz = 0.16f, r = 0.52f, g = 0.36f, b = 0.18f, emissive = 0.45f, mat = MaterialPreset.WOOD_BARK)
            ctx.drawLocalPivoted(ctx.rockMesh, tx, 1.45f, tz + 0.95f, yaw + 180f, 1.15f, 0.34f, 0f, 0f, jointRotX = swing, offsetY = 1.12f, sx = 0.24f, sy = 0.28f, sz = 0.24f, r = 0.88f, g = 0.74f, b = 0.26f, emissive = 0.72f, mat = MaterialPreset.STONE)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.80f, 0.24f, 0.32f, 0.56f, 0.98f)
    }

    fun drawCyclopsTitan(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.75f) {
            val cp = ((p - 0.22f) / 0.53f).coerceIn(0f, 1f)
            val gx = tx - sin(Math.toRadians(yaw.toDouble())).toFloat() * 0.95f
            val gz = tz - cos(Math.toRadians(yaw.toDouble())).toFloat() * 0.95f
            ctx.drawMesh(ctx.torsoMesh, gx, 1.45f, gz, 0.46f, 0.84f, 0.36f, rotY = yaw, r = 0.78f, g = 0.60f, b = 0.36f, mat = MaterialPreset.METAL_BRASS)
            ctx.drawMesh(ctx.headMesh, gx, 2.15f, gz, 0.28f, 0.30f, 0.28f, rotY = yaw, r = 0.88f, g = 0.72f, b = 0.52f, mat = MaterialPreset.SKIN)
            // Single glowing giant Cyclops eye
            ctx.drawLocal(ctx.sphereMesh, gx, 2.18f, gz, yaw, 1f, 0f, 0f, 0.24f, 0.10f, 0.10f, 0.08f, r = 0.32f, g = 0.80f, b = 1.0f, emissive = 0.98f)
            val x = cx + (tx - cx) * cp
            val z = cz + (tz - cz) * cp
            ctx.drawMesh(ctx.columnMesh, x, 1.65f, z, 0.12f, 1.85f, 0.12f, rotX = 90f, rotY = yaw, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.88f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawLocal(ctx.bladeMesh, x, 1.65f, z, yaw, 1f, 0f, 0f, 0.95f, 0.20f, 0.48f, 0.12f, rotX = 90f, r = 0.32f, g = 0.64f, b = 1.0f, emissive = 0.95f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.24f, 0.32f, 0.60f, 1.0f)
    }

    fun drawTitanToadSlam(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.74f) {
            val fp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat()
            val jumpY = 0.55f + abs(sin(fp * PI.toFloat())) * 2.5f
            ctx.drawMesh(ctx.quadrupedBodyMesh, cx, jumpY, cz, 0.96f, 0.66f, 0.98f, r = 0.44f, g = 0.68f, b = 0.28f, emissive = 0.45f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawMesh(ctx.impHeadMesh, cx, jumpY + 0.34f, cz - 0.48f, 0.52f, 0.38f, 0.44f, r = 0.52f, g = 0.76f, b = 0.32f, emissive = 0.52f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawMesh(ctx.torusMesh, cx, 0.14f, cz, 1.2f + fp * 2.9f, 0.45f, 1.2f + fp * 2.9f, r = 0.98f, g = 0.80f, b = 0.24f, a = (1f - fp).coerceAtLeast(0.2f), emissive = 0.88f)
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.24f, 0.32f, 0.60f, 1.0f) }
    }

    fun drawLabyrinthBull(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val mp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * mp
            val z = cz + (tz - cz) * mp
            ctx.drawLocal(ctx.torsoMesh, x, 1.18f, z, yaw, 1.20f, 0f, 0f, 0f, 0.40f, 0.72f, 0.36f, r = 0.48f, g = 0.28f, b = 0.18f, emissive = 0.45f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.canineHeadMesh, x, 1.66f, z, yaw, 1.20f, 0f, 0f, 0.14f, 0.28f, 0.28f, 0.36f, r = 0.42f, g = 0.24f, b = 0.14f, mat = MaterialPreset.FUR)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, x, 1.76f, z, yaw, 1.20f, s * 0.22f, 0f, 0.14f, 0.08f, 0.48f, 0.08f, rotZ = -s * 42f, r = 0.98f, g = 0.84f, b = 0.26f, emissive = 0.85f, mat = MaterialPreset.METAL_GOLD)
            }
            ctx.drawLocal(ctx.bladeMesh, x, 1.45f, z, yaw, 1.20f, 0.42f, 0f, 0.24f, 0.32f, 0.85f, 0.10f, rotX = 40f + mp * 85f, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.90f, mat = MaterialPreset.METAL_GOLD)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.80f, 0.24f, 0.34f, 0.58f, 1.0f)
    }

    fun drawTwinCerberusAoE(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.75f) {
            val op = ((p - 0.22f) / 0.53f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat() + 0.9f
            ctx.drawMesh(ctx.sphereMesh, cx, 3.05f, cz + 0.6f, 0.72f, 0.72f, 0.72f, r = 0.94f, g = 0.96f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MARBLE)
            ctx.drawMesh(ctx.quadrupedBodyMesh, cx, 1.05f, cz, 0.52f, 0.46f, 0.72f, rotY = 180f, r = 0.24f, g = 0.36f, b = 0.76f, emissive = 0.65f, mat = MaterialPreset.FUR)
            for (s in listOf(-1f, 1f)) {
                ctx.drawMesh(ctx.canineHeadMesh, cx + s * 0.34f, 1.56f, cz - 0.38f, 0.28f, 0.28f, 0.40f, rotY = 180f, rotX = -18f, r = 0.36f, g = 0.56f, b = 0.98f, emissive = 0.88f, mat = MaterialPreset.FUR)
            }
            ctx.drawMesh(ctx.torusMesh, cx, 0.25f, cz, 1.4f + op * 2.6f, 0.55f, 1.4f + op * 2.6f, rotY = t * 180f, r = 0.98f, g = 0.84f, b = 0.24f, emissive = 0.94f)
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.24f, 0.32f, 0.62f, 1.0f) }
    }

    fun drawGorgonMedusa(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val mp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            // Petrifying marble pillar + 5 writhing Gorgon snake-hair heads
            ctx.drawMesh(ctx.columnMesh, tx, 1.05f, tz, 0.42f, 2.0f * sin(mp * PI.toFloat()).coerceAtLeast(0.25f), 0.42f, r = 0.54f, g = 0.58f, b = 0.66f, emissive = 0.55f, mat = MaterialPreset.MARBLE)
            for (k in 0..4) {
                val ang = k * 72f + t * 140f
                val sx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.65f
                val sz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.65f
                ctx.drawMesh(ctx.serpentBodyMesh, sx, 2.05f + sin(t * 10f + k) * 0.20f, sz, 0.18f, 0.38f, 0.18f, rotY = -ang, r = 0.34f, g = 0.84f, b = 0.48f, emissive = 0.88f, mat = MaterialPreset.SCALES_BONE)
            }
            ctx.drawMesh(ctx.torusMesh, tx, 1.35f, tz, 1.45f, 0.48f, 1.45f, rotY = -t * 190f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.90f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.32f, 0.64f, 1.0f)
    }

    fun drawCrownBasilisk(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val bp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val rise = sin(bp * PI.toFloat()).coerceAtLeast(0.25f)
            val bx = tx - sin(Math.toRadians(yaw.toDouble())).toFloat() * 0.85f
            val bz = tz - cos(Math.toRadians(yaw.toDouble())).toFloat() * 0.85f
            ctx.drawLocal(ctx.serpentBodyMesh, bx, 0.95f * rise, bz, yaw, 1.25f, 0f, 0f, 0f, 0.42f, 0.72f, 0.48f, r = 0.28f, g = 0.68f, b = 0.42f, emissive = 0.75f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.dragonHeadMesh, bx, 1.72f * rise, bz, yaw, 1.25f, 0f, 0f, 0.28f, 0.40f, 0.36f, 0.48f, r = 0.34f, g = 0.78f, b = 0.48f, emissive = 0.88f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawMesh(ctx.torusMesh, bx, 2.02f * rise, bz, 0.42f, 0.22f, 0.42f, rotY = t * 120f, r = 1.0f, g = 0.86f, b = 0.24f, emissive = 0.96f, mat = MaterialPreset.METAL_GOLD)
            val vx = bx + (tx - bx) * bp
            val vz = bz + (tz - bz) * bp
            ctx.drawMesh(ctx.sphereMesh, vx, 1.45f, vz, 0.28f, 0.28f, 0.28f, r = 0.48f, g = 0.98f, b = 0.34f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.84f, 0.26f, 0.38f, 0.92f, 0.44f)
    }

    fun drawChronosShatter(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val mp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.gearMesh, tx, 2.35f - mp * 0.75f, tz, 1.45f, 1.45f, 1.45f, rotY = t * 240f, rotX = 65f, r = 0.98f, g = 0.84f, b = 0.26f, emissive = 0.94f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.gearMesh, tx, 1.55f, tz, 0.95f, 0.95f, 0.95f, rotY = -t * 300f, rotZ = 45f, r = 0.34f, g = 0.74f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawMesh(ctx.torusMesh, tx, 0.20f, tz, 1.55f, 0.45f, 1.55f, rotY = -t * 210f, r = 0.32f, g = 0.66f, b = 1.0f, emissive = 0.92f)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.32f, 0.64f, 1.0f) }
    }

    // ==================== LIFE SPELLS ====================

    fun drawBramblelingImp(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val ip = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val ix = cx + sin(t * 10f) * 0.35f
            val iz = cz + 0.55f * (if (tz < cz) -1f else 1f)
            ctx.drawLocal(ctx.impHeadMesh, ix, 1.55f, iz, yaw, 0.9f, 0f, 0f, 0f, 0.26f, 0.26f, 0.26f, r = 0.30f, g = 0.90f, b = 0.42f, emissive = 0.85f, mat = MaterialPreset.FOLIAGE)
            ctx.drawLocal(ctx.canopyMesh, ix, 1.15f, iz, yaw, 0.9f, 0f, 0f, 0f, 0.28f, 0.34f, 0.28f, r = 0.22f, g = 0.78f, b = 0.32f, mat = MaterialPreset.FOLIAGE)
            for (k in 0..2) {
                val u = (ip * 1.4f - k * 0.16f).coerceIn(0f, 1f)
                val dx = ix + (tx - ix) * u
                val dz = iz + (tz - iz) * u
                ctx.drawMesh(ctx.coneMesh, dx, 1.45f + sin(u * PI.toFloat()) * 0.55f, dz, 0.10f, 0.42f, 0.10f, rotX = 90f, rotY = yaw, r = 0.48f, g = 0.98f, b = 0.44f, emissive = 0.92f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    fun drawCloverWarden(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float) {
        if (p in 0.22f..0.76f) {
            val lp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            // Golden Pot + Emerald-Gold Rainbow Arch + Dancing Clover Leaves
            ctx.drawMesh(ctx.archMesh, tx, 0.85f, tz, 2.2f, 1.9f, 0.9f, rotY = 25f, r = 0.28f, g = 0.96f, b = 0.48f, emissive = 0.88f, secR = 1.0f, secG = 0.86f, secB = 0.22f)
            ctx.drawMesh(ctx.cylinderMesh, tx, 0.48f * sin(lp * PI.toFloat()).coerceAtLeast(0.25f), tz, 0.46f, 0.44f, 0.46f, r = 0.22f, g = 0.20f, b = 0.24f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawMesh(ctx.sphereMesh, tx, 0.68f, tz, 0.36f, 0.18f, 0.36f, r = 1.0f, g = 0.86f, b = 0.22f, emissive = 0.95f, mat = MaterialPreset.METAL_GOLD)
            for (k in 0..3) {
                val ang = k * 90f + t * 220f
                val ox = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.72f
                val oz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.72f
                ctx.drawMesh(ctx.diamondMesh, ox, 1.35f + sin(lp * PI.toFloat()) * 0.65f, oz, 0.24f, 0.34f, 0.14f, rotY = ang, r = 0.26f, g = 0.96f, b = 0.46f, emissive = 0.92f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    fun drawRadiantSeraph(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val y = 2.65f - sp * 1.15f
            ctx.drawLocal(ctx.skirtMesh, tx, y, tz, yaw + 180f, 1f, 0f, 0f, 0f, 0.36f, 0.88f, 0.36f, r = 0.26f, g = 0.92f, b = 0.48f, emissive = 0.84f, mat = MaterialPreset.SILK_ROBE)
            ctx.drawMesh(ctx.torusMesh, tx, y + 1.05f, tz, 0.46f, 0.14f, 0.46f, rotY = t * 180f, r = 1.0f, g = 0.90f, b = 0.28f, emissive = 0.98f, mat = MaterialPreset.METAL_GOLD)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.featheredWingMesh, tx, y + 0.35f, tz, yaw + 180f, 1f, s * 0.18f, 0f, 0f, jointRotZ = s * sin(t * 14f) * 28f, sx = s * 1.08f, sy = 0.58f, sz = 0.34f, r = 0.98f, g = 0.88f, b = 0.32f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    fun drawStarwoodCentaur(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val ap = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val centX = cx + (tx - cx) * (ap * 0.45f)
            val centZ = cz + (tz - cz) * (ap * 0.45f)
            ctx.drawLocal(ctx.quadrupedBodyMesh, centX, 0.78f, centZ, yaw, 1.0f, 0f, 0f, 0f, 0.36f, 0.34f, 0.54f, r = 0.52f, g = 0.34f, b = 0.20f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.torsoMesh, centX, 1.28f, centZ, yaw, 1.0f, 0f, 0f, 0.18f, 0.28f, 0.52f, 0.24f, r = 0.22f, g = 0.82f, b = 0.42f, emissive = 0.68f)
            ctx.drawLocal(ctx.archMesh, centX, 1.38f, centZ, yaw, 1.0f, 0f, 0f, 0.42f, 0.18f, 0.54f, 0.18f, rotZ = 90f, r = 0.98f, g = 0.86f, b = 0.24f, emissive = 0.90f)
            val arrowU = ((ap - 0.18f) / 0.82f).coerceIn(0f, 1f)
            val ax = centX + (tx - centX) * arrowU
            val az = centZ + (tz - centZ) * arrowU
            ctx.drawMesh(ctx.columnMesh, ax, 1.45f, az, 0.08f, 1.45f, 0.08f, rotX = 90f, rotY = yaw, r = 0.24f, g = 0.98f, b = 0.52f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    fun drawElderGroveWarden(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val fp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val grow = sin(fp * PI.toFloat()).coerceAtLeast(0.25f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.trunkMesh, tx, 0.85f * grow, tz, 0.46f, 2.0f * grow, 0.46f, r = 0.36f, g = 0.24f, b = 0.14f, emissive = 0.35f, mat = MaterialPreset.WOOD_BARK)
                ctx.drawMesh(ctx.canopyMesh, tx, 2.10f * grow, tz, 1.25f * grow, 0.98f * grow, 1.25f * grow, rotY = t * 80f, r = 0.22f, g = 0.86f, b = 0.38f, emissive = 0.72f, mat = MaterialPreset.FOLIAGE)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f) }
    }

    fun drawEmeraldGuardians(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float) {
        if (p in 0.22f..0.75f) {
            val gp = ((p - 0.22f) / 0.53f).coerceIn(0f, 1f)
            val hop = abs(sin(t * 14f)) * 0.35f
            for (s in listOf(-0.68f, 0f, 0.68f)) {
                val gx = tx + s
                ctx.drawMesh(ctx.torsoMesh, gx, 0.52f + hop, tz + 0.45f, 0.22f, 0.42f, 0.22f, r = 0.18f, g = 0.78f, b = 0.38f, emissive = 0.75f, mat = MaterialPreset.CLOTH)
                ctx.drawMesh(ctx.coneMesh, gx, 0.92f + hop, tz + 0.45f, 0.18f, 0.38f, 0.18f, r = 0.98f, g = 0.84f, b = 0.22f, emissive = 0.85f)
                ctx.drawMesh(ctx.boxMesh, gx + 0.22f, 0.75f + hop, tz + 0.20f, 0.18f, 0.14f, 0.24f, rotZ = sin(t * 20f) * 45f, r = 0.28f, g = 0.98f, b = 0.56f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.96f, 0.52f, 0.98f, 0.88f, 0.30f)
    }

    fun drawSylvanBloomHeal(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, kindId: String) {
        if (p < 0.22f) return
        val hp = ((p - 0.22f) / 0.78f).coerceIn(0f, 1f)
        val alpha = if (hp > 0.78f) (1f - hp) / 0.22f else 1f
        when (kindId) {
            "rebirth" -> {
                val bloom = sin(hp * PI.toFloat()).coerceAtLeast(0.25f)
                ctx.drawMesh(ctx.trunkMesh, tx, 0.95f * bloom, tz, 0.42f, 2.1f * bloom, 0.42f, r = 0.42f, g = 0.28f, b = 0.16f, a = alpha, mat = MaterialPreset.WOOD_BARK)
                ctx.drawMesh(ctx.canopyMesh, tx, 2.25f * bloom, tz, 1.55f * bloom, 1.05f * bloom, 1.55f * bloom, rotY = t * 65f, r = 0.28f, g = 0.96f, b = 0.52f, a = alpha, emissive = 0.88f, mat = MaterialPreset.FOLIAGE)
            }
            "item_emerald_revival" -> {
                for (helix in 0..1) {
                    val phase = helix * 180f + t * 240f
                    for (step in 0..4) {
                        val ang = phase + step * 48f
                        val ox = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
                        val oz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
                        ctx.drawMesh(ctx.diamondMesh, ox, 0.45f + step * 0.44f, oz, 0.20f, 0.28f, 0.20f, rotY = ang, r = if (helix == 0) 0.24f else 1.0f, g = 0.96f, b = if (helix == 0) 0.52f else 0.28f, a = alpha, emissive = 0.95f)
                    }
                }
            }
            "item_dew_mending" -> {
                for (i in 0..5) {
                    val ang = i * 60f + t * 90f
                    val gx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.92f
                    val gz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.92f
                    ctx.drawMesh(ctx.grassTuftMesh, gx, 0.25f, gz, 0.65f, 0.65f, 0.65f, rotY = ang, r = 0.28f, g = 0.92f, b = 0.46f, a = alpha, emissive = 0.85f, mat = MaterialPreset.FOLIAGE)
                }
            }
            "satyr" -> {
                ctx.drawMesh(ctx.hornMesh, tx - 0.16f, 2.25f, tz, 0.05f, 0.28f, 0.05f, rotZ = 22f, r = 0.98f, g = 0.86f, b = 0.26f, a = alpha, emissive = 0.92f)
                ctx.drawMesh(ctx.hornMesh, tx + 0.16f, 2.25f, tz, 0.05f, 0.28f, 0.05f, rotZ = -22f, r = 0.98f, g = 0.86f, b = 0.26f, a = alpha, emissive = 0.92f)
            }
        }
        ctx.drawMesh(ctx.torusMesh, tx, 0.35f + hp * 2.1f, tz, 1.50f, 0.45f, 1.50f, rotY = t * 170f, r = 0.24f, g = 0.98f, b = 0.54f, a = alpha, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (i in 0..7) {
            val ang = i * 45f + t * 140f
            val rx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
            val rz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
            ctx.drawMesh(ctx.canopyMesh, rx, 0.4f + ((hp * 2.2f + i * 0.28f) % 2.3f), rz, 0.18f, 0.18f, 0.18f, r = 0.36f, g = 0.98f, b = 0.58f, a = alpha, emissive = 0.92f, mat = MaterialPreset.FOLIAGE)
        }
    }

    // ==================== DEATH SPELLS ====================

    fun drawUmbralWisp(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float) {
        if (p in 0.22f..0.74f) {
            val wp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * wp
            val z = cz + (tz - cz) * wp
            ctx.drawMesh(ctx.vortexWispMesh, x, 1.35f + sin(wp * PI.toFloat()) * 0.85f, z, 0.48f, 0.48f, 0.48f, rotY = t * 280f, r = 0.48f, g = 0.24f, b = 0.86f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.58f, 0.26f, 0.92f, 0.94f, 0.42f, 1.0f)
    }

    fun drawGraveclawDrain(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float, isSiphon: Boolean) {
        if (p in 0.24f..0.72f) {
            val dp = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            if (isSiphon) {
                for (ring in 0..2) {
                    val r = 0.85f - dp * 0.35f + ring * 0.22f
                    ctx.drawMesh(ctx.torusMesh, tx, 0.55f + ring * 0.55f, tz, r, 0.36f, r, rotY = t * 260f, r = 0.62f, g = 0.22f, b = 0.96f, emissive = 0.94f)
                }
            } else {
                val rise = sin(dp * PI.toFloat())
                ctx.drawLocal(ctx.skullMesh, tx, 0.62f + rise * 0.45f, tz + 0.55f, yaw, 0.9f, 0f, 0f, 0f, 0.28f, 0.28f, 0.28f, r = 0.88f, g = 0.86f, b = 0.78f, mat = MaterialPreset.SCALES_BONE)
                for (c in -1..1) {
                    ctx.drawMesh(ctx.hornMesh, tx + c * 0.28f, 0.55f + rise * 0.85f, tz, 0.09f, 0.95f * rise.coerceAtLeast(0.2f), 0.09f, rotX = 14f, r = 0.82f, g = 0.80f, b = 0.72f, emissive = 0.65f, mat = MaterialPreset.SCALES_BONE)
                }
            }
        }
        SpellAnimations3D.drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.62f, 0.24f, 0.92f)
    }

    fun drawCrimsonVampireDrain(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.74f) {
            val vp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            for (b in 0..2) {
                val u = (vp + b * 0.06f).coerceIn(0f, 1f)
                val bx = cx + (tx - cx) * u + (b - 1) * 0.45f
                val bz = cz + (tz - cz) * u
                val by = 1.45f + sin(u * PI.toFloat()) * 1.15f
                ctx.drawLocal(ctx.capeMesh, bx, by, bz, yaw, 1f, 0f, 0f, 0f, 0.44f, 0.44f, 0.44f, r = 0.48f, g = 0.12f, b = 0.24f, emissive = 0.75f, mat = MaterialPreset.SILK_ROBE)
                ctx.drawLocal(ctx.skullMesh, bx, by + 0.18f, bz, yaw, 1f, 0f, 0f, 0f, 0.16f, 0.16f, 0.16f, r = 0.98f, g = 0.24f, b = 0.36f, emissive = 0.92f)
            }
        }
        SpellAnimations3D.drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.92f, 0.22f, 0.42f)
    }

    fun drawSoulReaperScythe(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.74f) {
            val rp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val slash = -75f + rp * 165f
            ctx.drawLocal(ctx.ribcageMesh, tx, 1.35f, tz + 0.85f, yaw + 180f, 1f, 0f, 0f, 0f, 0.30f, 0.46f, 0.26f, r = 0.84f, g = 0.82f, b = 0.74f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.skullMesh, tx, 1.92f, tz + 0.85f, yaw + 180f, 1f, 0f, 0f, 0f, 0.24f, 0.26f, 0.24f, r = 0.90f, g = 0.88f, b = 0.80f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawMesh(ctx.columnMesh, tx, 1.45f, tz + 0.40f, 0.07f, 1.55f, 0.07f, rotZ = slash - 35f, rotY = yaw, r = 0.32f, g = 0.24f, b = 0.40f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawMesh(ctx.bladeMesh, tx, 1.55f, tz + 0.20f, 0.28f, 1.45f, 0.12f, rotZ = slash, rotY = yaw, r = 0.74f, g = 0.32f, b = 0.98f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        SpellAnimations3D.drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.72f, 0.28f, 0.98f)
    }

    fun drawHarvestSpecterDrain(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, targets: List<Pair<Float, Float>>, isEclipse: Boolean) {
        if (p in 0.22f..0.74f) {
            val sp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            if (isEclipse) {
                ctx.drawMesh(ctx.sphereMesh, mx, 2.35f, mz, 0.65f, 0.65f, 0.65f, r = 0.08f, g = 0.06f, b = 0.14f, emissive = 0.2f, mat = MaterialPreset.SHADOW)
                ctx.drawMesh(ctx.torusMesh, mx, 2.35f, mz, 1.05f, 0.32f, 1.05f, rotX = 65f, rotY = t * 240f, r = 0.82f, g = 0.34f, b = 1.0f, emissive = 0.98f)
                ctx.drawMesh(ctx.bladeMesh, mx, 1.45f, mz, 0.24f, 1.85f, 0.12f, rotY = t * 360f, rotZ = 82f, r = 0.88f, g = 0.36f, b = 1.0f, emissive = 0.96f)
            } else {
                ctx.drawMesh(ctx.trunkMesh, mx, 1.15f, mz, 0.12f, 1.65f, 0.12f, rotY = t * 300f, r = 0.42f, g = 0.28f, b = 0.16f, mat = MaterialPreset.WOOD_BARK)
                ctx.drawMesh(ctx.torsoMesh, mx, 1.35f, mz, 0.34f, 0.78f, 0.30f, rotY = t * 320f, r = 0.26f, g = 0.18f, b = 0.36f, emissive = 0.78f, mat = MaterialPreset.CLOTH)
                ctx.drawMesh(ctx.wizardHatMesh, mx, 2.02f, mz, 0.38f, 0.38f, 0.38f, rotY = t * 320f, r = 0.32f, g = 0.20f, b = 0.44f)
                ctx.drawMesh(ctx.bladeMesh, mx, 1.65f, mz, 0.22f, 1.65f, 0.10f, rotY = t * 340f, rotZ = 82f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.94f)
                for (crow in 0..2) {
                    val ang = crow * 120f + t * 240f
                    ctx.drawMesh(ctx.birdBodyMesh, mx + cos(Math.toRadians(ang.toDouble())).toFloat() * 1.15f, 2.15f, mz + sin(Math.toRadians(ang.toDouble())).toFloat() * 1.15f, 0.18f, 0.18f, 0.22f, rotY = -ang, r = 0.14f, g = 0.12f, b = 0.18f, mat = MaterialPreset.SHADOW)
                }
            }
            ctx.drawMesh(ctx.torusMesh, mx, 0.24f, mz, 1.4f + sp * 2.2f, 0.48f, 1.4f + sp * 2.2f, rotY = t * 240f, r = 0.74f, g = 0.32f, b = 0.98f, emissive = 0.90f)
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.76f, 0.32f, 0.98f) }
    }

    fun drawBoneWyrmBreath(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.74f) {
            val bp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * bp
            val z = cz + (tz - cz) * bp
            val y = 1.85f + sin(bp * PI.toFloat()) * 1.45f
            ctx.drawLocal(ctx.ribcageMesh, x, y - 0.12f, z, yaw, 1.2f, 0f, 0f, -0.15f, 0.34f, 0.44f, 0.44f, rotX = 72f, r = 0.88f, g = 0.86f, b = 0.76f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.skullMesh, x, y + 0.14f, z, yaw, 1.2f, 0f, 0f, 0.34f, 0.30f, 0.28f, 0.40f, r = 0.92f, g = 0.90f, b = 0.80f, emissive = 0.62f, mat = MaterialPreset.SCALES_BONE)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.dragonWingMesh, x, y + 0.12f, z, yaw, 1.2f, s * 0.16f, 0f, 0f, jointRotZ = s * sin(t * 14f) * 32f, sx = s * 1.22f, sy = 0.56f, sz = 0.36f, r = 0.72f, g = 0.36f, b = 0.94f, emissive = 0.85f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.72f, 0.32f, 0.96f, 0.88f, 0.86f, 0.76f)
    }

    fun drawCryptSovereign(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float) {
        if (p in 0.22f..0.74f) {
            val cp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val rise = sin(cp * PI.toFloat()).coerceAtLeast(0.25f)
            ctx.drawMesh(ctx.boxMesh, tx, 1.15f * rise, tz, 0.75f, 1.65f, 0.44f, r = 0.20f, g = 0.14f, b = 0.28f, emissive = 0.65f, mat = MaterialPreset.METAL_OBSIDIAN)
            for (s in listOf(-1f, 1f)) {
                ctx.drawMesh(ctx.hornMesh, tx + s * 0.22f, 2.25f - cp * 0.85f, tz, 0.08f, 0.75f, 0.08f, rotX = 180f, r = 0.96f, g = 0.36f, b = 0.98f, emissive = 0.94f)
            }
        }
        SpellAnimations3D.drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.86f, 0.28f, 0.96f)
    }

    // ==================== BALANCE SPELLS ====================

    fun drawDuneScarab(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val sp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 0.45f + sin(sp * PI.toFloat()) * 1.15f
            ctx.drawLocal(ctx.scarabShellMesh, x, y, z, yaw, 1.1f, 0f, 0f, 0f, 0.40f, 0.30f, 0.46f, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.92f, mat = MaterialPreset.METAL_GOLD)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.animalLegMesh, x, y - 0.06f, z, yaw, 1f, s * 0.22f, 0f, 0f, 0.08f, 0.18f, 0.08f, rotZ = s * 45f, r = 0.98f, g = 0.86f, b = 0.32f, mat = MaterialPreset.METAL_GOLD)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.38f, 0.78f, 0.98f)
    }

    fun drawAetherSpark(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.74f) {
            val sp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 1.45f + sin(sp * PI.toFloat()) * 0.55f
            ctx.drawMesh(ctx.diamondMesh, x, y, z, 0.24f, 0.64f, 0.24f, rotY = t * 320f, rotZ = 45f, r = 1.0f, g = 0.92f, b = 0.34f, emissive = 0.98f)
            ctx.drawMesh(ctx.diamondMesh, x, y, z, 0.64f, 0.24f, 0.24f, rotY = t * 320f, rotZ = 45f, r = 0.44f, g = 0.92f, b = 1.0f, emissive = 0.98f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.90f, 0.32f, 0.42f, 0.92f, 1.0f)
    }

    fun drawGildedScorpion(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val sp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            ctx.drawLocal(ctx.quadrupedBodyMesh, tx, 0.62f, tz + 0.65f * (1f - sp), yaw, 1f, 0f, 0f, 0f, 0.38f, 0.26f, 0.48f, r = 0.94f, g = 0.74f, b = 0.22f, emissive = 0.78f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.hornMesh, tx, 1.25f, tz + 0.35f, 0.12f, 0.85f, 0.12f, rotX = -45f - sp * 45f, r = 1.0f, g = 0.88f, b = 0.28f, emissive = 0.95f)
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.38f, 0.78f, 0.98f)
    }

    fun drawSandstormCyclone(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            for (layer in 0..3) {
                val rad = 1.0f + layer * 0.68f
                ctx.drawMesh(ctx.torusMesh, mx, 0.35f + layer * 0.58f, mz, rad, 0.45f, rad, rotY = t * (260f + layer * 35f), r = 0.96f, g = 0.78f, b = 0.32f, a = 0.85f, emissive = 0.82f, mat = MaterialPreset.STONE)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.38f, 0.78f, 0.98f) }
    }

    fun drawTriadHydra(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val hp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val cols = listOf(Triple(1.0f, 0.42f, 0.12f), Triple(0.38f, 0.90f, 1.0f), Triple(0.64f, 0.36f, 1.0f))
            for (h in -1..1) {
                val c = cols[h + 1]
                val hy = 1.25f + sin((hp + (h + 1) * 0.12f) * PI.toFloat()) * 1.15f
                ctx.drawMesh(ctx.serpentBodyMesh, tx + h * 0.58f, 0.75f, tz + 0.62f, 0.22f, 0.62f, 0.22f, rotY = yaw, r = 0.82f, g = 0.66f, b = 0.26f, mat = MaterialPreset.SCALES_BONE)
                ctx.drawMesh(ctx.dragonHeadMesh, tx + h * 0.58f, hy, tz + 0.42f * (1f - hp), 0.30f, 0.30f, 0.40f, rotY = yaw, r = c.first, g = c.second, b = c.third, emissive = 0.94f, mat = MaterialPreset.SCALES_BONE)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.42f, 0.84f, 1.0f)
    }

    fun drawSolarSovereignRa(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val rp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            ctx.drawMesh(ctx.pharaohNemesMesh, mx, 2.35f, mz + 0.8f, 0.45f, 0.52f, 0.45f, rotY = 180f, r = 1.0f, g = 0.86f, b = 0.24f, emissive = 0.92f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.sphereMesh, mx, 3.25f, mz, 0.68f, 0.68f, 0.68f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.98f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.torusMesh, mx, 3.25f, mz, 1.55f, 0.55f, 1.55f, rotY = t * 180f, rotX = 70f, r = 1.0f, g = 0.92f, b = 0.36f, emissive = 0.95f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.columnMesh, tx, 1.45f, tz, 0.48f * sin(rp * PI.toFloat()).coerceAtLeast(0.2f), 3.1f, 0.48f, r = 1.0f, g = 0.88f, b = 0.28f, a = 0.72f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.88f, 0.26f, 0.42f, 0.82f, 1.0f) }
    }

    fun drawAstralCataclysm(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.78f) {
            val cp = ((p - 0.22f) / 0.56f).coerceIn(0f, 1f)
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            ctx.drawMesh(ctx.torusMesh, mx, 3.1f, mz, 2.4f, 0.35f, 2.4f, rotY = t * 220f, rotX = 28f, r = 0.42f, g = 0.90f, b = 1.0f, emissive = 0.95f)
            ctx.drawMesh(ctx.gearMesh, mx, 3.1f, mz, 1.25f, 1.25f, 1.25f, rotY = -t * 180f, r = 1.0f, g = 0.88f, b = 0.28f, emissive = 0.96f, mat = MaterialPreset.METAL_GOLD)
            targets.forEachIndexed { idx, (tx, tz) ->
                val starY = (4.8f - cp * 4.2f - idx * 0.25f).coerceAtLeast(0.35f)
                ctx.drawMesh(ctx.diamondMesh, tx, starY, tz, 0.42f, 0.72f, 0.42f, rotY = t * 280f, r = 1.0f, g = 0.92f, b = 0.36f, emissive = 0.98f)
            }
        }
        targets.forEach { (tx, tz) -> SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.86f, 0.28f, 0.42f, 0.92f, 1.0f) }
    }

    fun drawAstralChimera(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val cp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            ctx.drawLocal(ctx.quadrupedBodyMesh, tx, 1.15f, tz + 0.5f * (1f - cp), yaw + 180f, 1.25f, 0f, 0f, 0f, 0.42f, 0.42f, 0.62f, r = 0.86f, g = 0.68f, b = 0.22f, emissive = 0.82f)
            ctx.drawLocal(ctx.felineHeadMesh, tx, 1.54f, tz + 0.35f * (1f - cp), yaw + 180f, 1.25f, 0f, 0f, 0.26f, 0.28f, 0.28f, 0.30f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.88f)
            ctx.drawLocal(ctx.dragonHeadMesh, tx - 0.32f, 1.62f, tz + 0.35f * (1f - cp), yaw + 180f, 1.25f, 0f, 0f, 0.20f, 0.24f, 0.24f, 0.32f, r = 0.32f, g = 0.92f, b = 0.56f, emissive = 0.90f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.dragonWingMesh, tx, 1.48f, tz + 0.5f * (1f - cp), yaw + 180f, 1.25f, s * 0.2f, 0f, 0f, jointRotZ = s * sin(t * 15f) * 30f, sx = s * 1.15f, sy = 0.54f, sz = 0.34f, r = 0.32f, g = 0.88f, b = 0.58f, emissive = 0.92f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.32f, 0.92f, 0.56f)
    }

    fun drawSabertooth(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val jp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val y = 1.05f + sin(jp * PI.toFloat()) * 1.35f
            ctx.drawLocal(ctx.quadrupedBodyMesh, tx, y, tz + 0.55f * (1f - jp), yaw, 1.18f, 0f, 0f, 0f, 0.38f, 0.36f, 0.58f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.86f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.felineHeadMesh, tx, y + 0.14f, tz + 0.55f * (1f - jp), yaw, 1.18f, 0f, 0f, 0.42f, 0.32f, 0.32f, 0.34f, r = 1.0f, g = 0.88f, b = 0.32f, emissive = 0.92f, mat = MaterialPreset.FUR)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, tx, y + 0.02f, tz + 0.55f * (1f - jp), yaw, 1.18f, s * 0.09f, 0f, 0.62f, 0.05f, 0.28f, 0.05f, rotX = 165f, r = 0.98f, g = 0.98f, b = 0.94f, emissive = 0.90f, mat = MaterialPreset.SCALES_BONE)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.84f, 0.26f, 0.42f, 0.88f, 1.0f)
    }

    fun drawAstralJudgment(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val jp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val barTilt = sin(t * 8f) * 14f
            ctx.drawMesh(ctx.columnMesh, tx, 1.75f, tz, 0.09f, 2.2f, 0.09f, r = 1.0f, g = 0.88f, b = 0.26f, emissive = 0.90f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.boxMesh, tx, 2.65f - jp * 0.65f, tz, 1.45f, 0.12f, 0.14f, rotZ = barTilt, rotY = yaw, r = 1.0f, g = 0.86f, b = 0.26f, emissive = 0.94f, mat = MaterialPreset.METAL_GOLD)
            for (s in listOf(-1f, 1f)) {
                ctx.drawMesh(ctx.diamondMesh, tx + s * 0.68f, 2.28f - jp * 0.65f, tz, 0.26f, 0.36f, 0.26f, rotY = t * 180f, r = 0.42f, g = 0.88f, b = 1.0f, emissive = 0.96f)
            }
        }
        SpellAnimations3D.drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.88f, 0.26f, 0.42f, 0.92f, 1.0f)
    }
}
