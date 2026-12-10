package com.example.world3d

import com.example.model.FurnitureItem
import com.example.model.FurnitureShape
import com.example.model.SpellCatalog
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object EstateAndScenery3D {

    internal val estateSlots: List<Pair<Float, Float>> = listOf(
        -5.8f to -5.2f,
        5.8f to -5.2f,
        -7.2f to 0.0f,
        7.2f to 0.0f,
        -5.5f to 5.5f,
        5.5f to 5.5f,
        -3.2f to -7.8f,
        3.2f to -7.8f,
        -8.6f to -3.2f,
        8.6f to -3.2f,
        -8.2f to 4.0f,
        8.2f to 4.0f,
        0.0f to 0.0f,
        -3.2f to 7.8f,
        3.2f to 7.8f,
        0.0f to 5.4f
    )

    fun drawPrivateEstateFloor(
        ctx: WorldRenderContext,
        castleId: String
    ) {
        val castle = SpellCatalog.getCastle(castleId)
        val fl = castle.floorColor
        val ac = castle.accentColor

        // Polished marble & oak sanctuary floor with gold filigree medallions
        ctx.drawMesh(
            ctx.groundDiscMesh, 0f, 0.01f, 0f, 13.0f, 0.06f, 13.0f,
            r = fl.first, g = fl.second, b = fl.third,
            mat = MaterialPreset.MARBLE, secR = fl.first * 0.72f, secG = fl.second * 0.72f, secB = fl.third * 0.72f
        )
        ctx.drawMesh(
            ctx.ringMesh, 0f, 0.055f, 0f, 11.4f, 0.45f, 11.4f,
            r = ac.first, g = ac.second, b = ac.third, emissive = 0.28f,
            mat = MaterialPreset.METAL_GOLD
        )
        ctx.drawMesh(
            ctx.ringMesh, 0f, 0.055f, 0f, 5.2f, 0.45f, 5.2f,
            r = ac.first, g = ac.second, b = ac.third, emissive = 0.25f,
            mat = MaterialPreset.METAL_GOLD
        )
    }

    fun drawPrivateEstateProps(
        ctx: WorldRenderContext,
        castleId: String,
        placedFurnitureIds: List<String>,
        t: Float,
        dousedBrazierSlots: Set<Int> = emptySet(),
        buffPulse: Float = 0f
    ) {
        val castle = SpellCatalog.getCastle(castleId)
        val wl = castle.wallColor
        val ac = castle.accentColor

        // Octagonal Fluted Stone Columns & Glowing Crystal Capitals
        for (i in 0 until 8) {
            val ang = (2.0 * PI * i / 8.0).toFloat()
            val px = cos(ang) * 11.6f
            val pz = sin(ang) * 11.6f
            ctx.drawMesh(ctx.columnMesh, px, 2.8f, pz, 0.54f, 5.6f, 0.54f, r = wl.first, g = wl.second, b = wl.third, mat = MaterialPreset.MARBLE)
            ctx.drawMesh(ctx.diamondMesh, px, 5.95f, pz, 0.36f, 0.52f, 0.36f, rotY = t * 40f + i * 25f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }

        // Grand Sanctuary Back Wall, Arched Stained-Glass Windows & Sculpted Hearth
        ctx.drawMesh(ctx.boxMesh, 0f, 2.8f, -12.6f, 15.0f, 5.6f, 0.75f, r = wl.first * 0.9f, g = wl.second * 0.9f, b = wl.third * 0.9f, mat = MaterialPreset.STONE)
        for (sx in listOf(-4.5f, 4.5f)) {
            ctx.drawMesh(ctx.archMesh, sx, 3.2f, -12.1f, 2.2f, 2.4f, 0.45f, r = wl.first * 0.7f, g = wl.second * 0.7f, b = wl.third * 0.7f, mat = MaterialPreset.STONE)
            ctx.drawMesh(ctx.boxMesh, sx, 2.8f, -12.15f, 1.35f, 2.2f, 0.14f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.68f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        ctx.drawMesh(ctx.boxMesh, 0f, 1.45f, -12.0f, 3.4f, 2.9f, 0.85f, r = wl.first * 0.68f, g = wl.second * 0.68f, b = wl.third * 0.68f, mat = MaterialPreset.STONE)
        ctx.drawMesh(ctx.archMesh, 0f, 1.25f, -11.55f, 2.0f, 1.8f, 0.45f, r = wl.first * 0.58f, g = wl.second * 0.58f, b = wl.third * 0.58f, mat = MaterialPreset.STONE)
        ctx.drawMesh(ctx.diamondMesh, 0f, 0.85f + sin(t * 5f) * 0.05f, -11.6f, 0.58f, 0.72f, 0.44f, r = 1.0f, g = 0.52f, b = 0.14f, emissive = 0.92f, mat = MaterialPreset.LAVA)

        // Ornate Suspended Astral Chandelier
        ctx.drawMesh(ctx.torusMesh, 0f, 5.45f, 0f, 2.4f, 0.75f, 2.4f, rotY = t * 24f, r = 0.96f, g = 0.80f, b = 0.28f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
        ctx.drawMesh(ctx.diamondMesh, 0f, 5.45f + sin(t * 2f) * 0.12f, 0f, 0.42f, 0.68f, 0.42f, rotY = -t * 50f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)

        // Castle 4v4 PvP Dueling Sigil at (0f, -4.0f)
        ctx.drawMesh(ctx.groundDiscMesh, 0f, 0.048f, -4.0f, 1.82f, 0.05f, 1.82f, r = 0.15f, g = 0.14f, b = 0.25f, mat = MaterialPreset.MARBLE)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.072f, -4.0f, 1.72f, 0.45f, 1.72f, rotY = t * 28f, r = 0.98f, g = 0.78f, b = 0.24f, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.082f, -4.0f, 1.20f, 0.45f, 1.20f, rotY = -t * 42f, r = 0.22f, g = 0.88f, b = 1.0f, emissive = 0.75f, mat = MaterialPreset.MAGIC_CRYSTAL)
        val sigilBob = sin(t * 3.0f) * 0.08f
        ctx.drawMesh(ctx.diamondMesh, -0.26f, 1.18f + sigilBob, -4.0f, 0.16f, 0.32f, 0.16f, rotY = t * 70f, rotZ = 24f, r = 0.98f, g = 0.76f, b = 0.22f, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawMesh(ctx.diamondMesh, 0.26f, 1.18f - sigilBob, -4.0f, 0.16f, 0.32f, 0.16f, rotY = -t * 70f, rotZ = -24f, r = 0.25f, g = 0.86f, b = 1.0f, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)

        // Placed furniture around gallery
        for ((index, furnId) in placedFurnitureIds.take(estateSlots.size).withIndex()) {
            val furn = SpellCatalog.getFurniture(furnId)
            val (fx, fz) = estateSlots[index]
            drawFurniturePiece(
                ctx = ctx,
                item = furn,
                x = fx,
                z = fz,
                t = t,
                slotIdx = index,
                brazierLit = index !in dousedBrazierSlots,
                buffPulse = buffPulse
            )
        }
    }

    private fun drawFurniturePiece(
        ctx: WorldRenderContext,
        item: FurnitureItem,
        x: Float,
        z: Float,
        t: Float,
        slotIdx: Int,
        brazierLit: Boolean = true,
        buffPulse: Float = 0f
    ) {
        val p = item.primaryRgb
        val a = item.accentRgb
        val faceYaw = Math.toDegrees(kotlin.math.atan2(-x.toDouble(), -z.toDouble())).toFloat()
        val pulseBoost = if (buffPulse > 0f) sin(t * 10f) * 0.2f + 0.35f else 0f

        when (item.shape) {
            FurnitureShape.RUG -> {
                ctx.drawLocal(ctx.boxMesh, x, 0.04f, z, faceYaw, 1f, 0f, 0f, 0f, 3.5f, 0.045f, 2.5f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.CLOTH)
                ctx.drawLocal(ctx.boxMesh, x, 0.055f, z, faceYaw, 1f, 0f, 0f, 0f, 2.8f, 0.04f, 1.8f, r = a.first, g = a.second, b = a.third, emissive = 0.18f, mat = MaterialPreset.SILK_ROBE)
            }
            FurnitureShape.BOOKSHELF -> {
                ctx.drawGroundShadow(x, z, 0.95f, 0.26f)
                ctx.drawLocal(ctx.boxMesh, x, 1.15f, z, faceYaw, 1f, 0f, 0f, 0f, 1.65f, 2.35f, 0.56f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.WOOD_POLISHED)
                for (row in 0..2) {
                    for (bk in -2..2) {
                        val hueShift = ((bk + row) % 3) * 0.18f
                        ctx.drawLocal(
                            ctx.boxMesh, x, 0.56f + row * 0.58f, z, faceYaw, 1f,
                            bk * 0.25f, 0f, 0.18f, 0.16f, 0.34f, 0.24f,
                            r = (a.first + hueShift).coerceAtMost(1f), g = a.second * 0.85f, b = a.third,
                            emissive = 0.16f, mat = MaterialPreset.LEATHER
                        )
                    }
                }
            }
            FurnitureShape.CRYSTAL_GLOBE -> {
                ctx.drawGroundShadow(x, z, 0.72f, 0.28f)
                ctx.drawLocal(ctx.columnMesh, x, 0.55f, z, faceYaw, 1f, 0f, 0f, 0f, 0.34f, 1.1f, 0.34f, r = a.first, g = a.second, b = a.third, mat = MaterialPreset.MARBLE)
                ctx.drawLocal(ctx.sphereMesh, x, 1.50f + sin(t * 2.5f + slotIdx) * 0.08f, z, t * 40f, 1f, 0f, 0f, 0f, 0.42f, 0.42f, 0.42f, r = p.first, g = p.second, b = p.third, emissive = 0.80f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawLocal(ctx.torusMesh, x, 1.50f, z, t * 75f, 1f, 0f, 0f, 0f, 0.62f, 0.62f, 0.62f, rotX = 35f, r = a.first, g = a.second, b = a.third, emissive = 0.60f, mat = MaterialPreset.METAL_GOLD)
            }
            FurnitureShape.ALCHEMY_TABLE -> {
                ctx.drawGroundShadow(x, z, 0.95f, 0.26f)
                ctx.drawLocal(ctx.boxMesh, x, 0.92f, z, faceYaw, 1f, 0f, 0f, 0f, 1.80f, 0.14f, 0.92f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.WOOD_POLISHED)
                for (lx in listOf(-0.68f, 0.68f)) {
                    ctx.drawLocal(ctx.columnMesh, x, 0.44f, z, faceYaw, 1f, lx, 0f, 0f, 0.12f, 0.88f, 0.12f, r = p.first * 0.8f, g = p.second * 0.8f, b = p.third * 0.8f, mat = MaterialPreset.WOOD_POLISHED)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 1.24f + pulseBoost * 0.18f, z, t * (65f + pulseBoost * 160f), 1f, -0.35f, 0f, 0f, 0.15f, 0.26f, 0.15f, r = a.first, g = a.second, b = a.third, emissive = (0.85f + pulseBoost).coerceAtMost(1f), mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawLocal(ctx.sphereMesh, x, 1.18f, z, faceYaw, 1f, 0.35f, 0f, 0f, 0.18f, 0.22f, 0.18f, r = 0.45f, g = 0.85f, b = 1.0f, emissive = (0.72f + pulseBoost).coerceAtMost(1f), mat = MaterialPreset.WATER)
            }
            FurnitureShape.BRAZIER -> {
                ctx.drawGroundShadow(x, z, 0.68f, 0.28f)
                ctx.drawLocal(ctx.columnMesh, x, 0.55f, z, faceYaw, 1f, 0f, 0f, 0f, 0.38f, 1.1f, 0.38f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.METAL_BRASS)
                ctx.drawLocal(ctx.torusMesh, x, 1.15f, z, faceYaw, 1f, 0f, 0f, 0f, 0.58f, 0.45f, 0.58f, r = p.first * 1.15f, g = p.second * 1.15f, b = p.third * 1.15f, mat = MaterialPreset.METAL_GOLD)
                if (brazierLit) {
                    ctx.drawLocal(ctx.diamondMesh, x, 1.56f + sin(t * 5f + slotIdx) * 0.08f, z, t * 90f, 1f, 0f, 0f, 0f, 0.30f, 0.46f, 0.30f, r = a.first, g = a.second, b = a.third, emissive = 0.95f, mat = MaterialPreset.LAVA)
                } else {
                    ctx.drawLocal(ctx.sphereMesh, x, 1.24f, z, faceYaw, 1f, 0f, 0f, 0f, 0.18f, 0.08f, 0.18f, r = 0.22f, g = 0.18f, b = 0.18f, emissive = 0.08f, mat = MaterialPreset.STONE)
                }
            }
            FurnitureShape.THRONE -> {
                ctx.drawGroundShadow(x, z, 0.88f, 0.28f)
                ctx.drawLocal(ctx.boxMesh, x, 0.45f, z, faceYaw, 1f, 0f, 0f, 0f, 1.18f, 0.45f, 1.0f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.WOOD_POLISHED)
                ctx.drawLocal(ctx.boxMesh, x, 0.70f, z, faceYaw, 1f, 0f, 0f, 0f, 0.95f, 0.14f, 0.82f, r = a.first, g = a.second, b = a.third, mat = MaterialPreset.SILK_ROBE)
                ctx.drawLocal(ctx.boxMesh, x, 1.38f, z, faceYaw, 1f, 0f, 0f, -0.40f, 1.12f, 1.88f, 0.24f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.diamondMesh, x, 2.48f, z, faceYaw, 1f, 0f, 0f, -0.36f, 0.22f, 0.32f, 0.12f, r = a.first, g = a.second, b = a.third, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            FurnitureShape.FOUNTAIN -> {
                ctx.drawGroundShadow(x, z, 1.15f, 0.28f)
                ctx.drawLocal(ctx.groundDiscMesh, x, 0.28f, z, faceYaw, 1f, 0f, 0f, 0f, 1.35f, 0.56f, 1.35f, r = p.first, g = p.second, b = p.third, mat = MaterialPreset.MARBLE)
                ctx.drawLocal(ctx.torusMesh, x, 0.58f, z, faceYaw, 1f, 0f, 0f, 0f, 1.38f, 0.42f, 1.38f, r = p.first * 1.05f, g = p.second * 1.05f, b = p.third * 1.05f, mat = MaterialPreset.MARBLE)
                ctx.drawLocal(ctx.columnMesh, x, 0.88f, z, faceYaw, 1f, 0f, 0f, 0f, 0.28f, 1.15f, 0.28f, r = p.first * 0.9f, g = p.second * 0.9f, b = p.third * 0.9f, mat = MaterialPreset.MARBLE)
                ctx.drawLocal(ctx.groundDiscMesh, x, 0.58f, z, faceYaw, 1f, 0f, 0f, 0f, 1.18f, 0.08f, 1.18f, r = a.first, g = a.second, b = a.third, emissive = (0.48f + pulseBoost).coerceAtMost(1f), mat = MaterialPreset.WATER)
                if (buffPulse > 0f) {
                    ctx.drawLocal(ctx.ringMesh, x, 1.15f + (1.6f - buffPulse) * 0.55f, z, t * 140f, 1f, 0f, 0f, 0f, 1.45f, 0.42f, 1.45f, r = 0.35f, g = 0.92f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
            }
            FurnitureShape.STATUE -> {
                ctx.drawGroundShadow(x, z, 0.82f, 0.28f)
                ctx.drawLocal(ctx.boxMesh, x, 0.42f, z, faceYaw, 1f, 0f, 0f, 0f, 0.98f, 0.84f, 0.98f, r = p.first * 0.78f, g = p.second * 0.78f, b = p.third * 0.78f, mat = MaterialPreset.STONE)
                ctx.drawLocal(ctx.diamondMesh, x, 1.55f, z, t * 22f, 1f, 0f, 0f, 0f, 0.42f, 0.92f, 0.42f, r = p.first, g = p.second, b = p.third, emissive = 0.45f, mat = MaterialPreset.MARBLE)
                ctx.drawLocal(ctx.torusMesh, x, 1.85f, z, -t * 60f, 1f, 0f, 0f, 0f, 0.56f, 0.56f, 0.56f, r = a.first, g = a.second, b = a.third, emissive = 0.78f, mat = MaterialPreset.METAL_GOLD)
            }
            FurnitureShape.BANNER -> {
                ctx.drawGroundShadow(x, z, 0.52f, 0.24f)
                ctx.drawLocal(ctx.columnMesh, x, 1.35f, z, faceYaw, 1f, 0f, 0f, 0f, 0.08f, 2.7f, 0.08f, r = a.first, g = a.second, b = a.third, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.capeMesh, x, 1.75f, z, faceYaw, 1f, 0f, 0f, 0.08f, 0.86f, 1.55f, 0.55f, r = p.first, g = p.second, b = p.third, emissive = 0.22f, mat = MaterialPreset.SILK_ROBE)
            }
            FurnitureShape.ORRERY -> {
                ctx.drawGroundShadow(x, z, 0.86f, 0.26f)
                ctx.drawLocal(ctx.columnMesh, x, 0.50f, z, faceYaw, 1f, 0f, 0f, 0f, 0.40f, 1.0f, 0.40f, r = p.first * 0.75f, g = p.second * 0.75f, b = p.third * 0.75f, mat = MaterialPreset.METAL_BRASS)
                ctx.drawLocal(ctx.sphereMesh, x, 1.55f, z, t * 40f, 1f, 0f, 0f, 0f, 0.30f, 0.30f, 0.30f, r = 1.0f, g = 0.86f, b = 0.28f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawLocal(ctx.torusMesh, x, 1.55f, z, t * 65f, 1f, 0f, 0f, 0f, 0.85f, 0.85f, 0.85f, rotX = 28f, r = p.first, g = p.second, b = p.third, emissive = 0.55f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.torusMesh, x, 1.55f, z, -t * 85f, 1f, 0f, 0f, 0f, 0.65f, 0.65f, 0.65f, rotX = -42f, r = a.first, g = a.second, b = a.third, emissive = 0.65f, mat = MaterialPreset.METAL_STEEL)
            }
            FurnitureShape.TRAINING_DUMMY -> {
                val sway = sin(t * 2.1f + slotIdx) * 2.5f
                ctx.drawGroundShadow(x, z, 0.72f, 0.28f)
                ctx.drawLocal(ctx.groundDiscMesh, x, 0.06f, z, faceYaw, 1f, 0f, 0f, 0f, 0.56f, 0.12f, 0.56f, r = 0.42f, g = 0.28f, b = 0.16f, mat = MaterialPreset.WOOD_POLISHED)
                ctx.drawLocal(ctx.columnMesh, x, 0.72f, z, faceYaw, 1f, 0f, 0f, 0f, 0.13f, 1.38f, 0.13f, r = 0.48f, g = 0.32f, b = 0.18f, mat = MaterialPreset.WOOD_BARK)
                ctx.drawLocal(ctx.boxMesh, x, 1.38f, z, faceYaw, 1f, 0f, 0f, 0f, 0.96f, 0.14f, 0.14f, rotZ = sway, r = 0.52f, g = 0.36f, b = 0.20f, mat = MaterialPreset.WOOD_POLISHED)
                ctx.drawLocal(ctx.torsoMesh, x, 1.18f, z, faceYaw, 1f, 0f, 0f, 0f, 0.30f, 0.64f, 0.25f, rotZ = sway, r = 0.84f, g = 0.68f, b = 0.38f, mat = MaterialPreset.CLOTH)
                ctx.drawLocal(ctx.ringMesh, x, 1.22f, z, faceYaw, 1f, 0f, 0f, 0.22f, 0.24f, 0.24f, 0.24f, rotX = 90f, r = 0.92f, g = 0.24f, b = 0.18f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.sphereMesh, x, 1.22f, z, faceYaw, 1f, 0f, 0f, 0.24f, 0.07f, 0.07f, 0.04f, r = 1.0f, g = 0.84f, b = 0.22f, emissive = 0.55f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawLocal(ctx.headMesh, x, 1.66f, z, faceYaw, 1f, 0f, 0f, 0f, 0.20f, 0.24f, 0.20f, rotZ = sway, r = 0.86f, g = 0.72f, b = 0.44f, mat = MaterialPreset.CLOTH)
                ctx.drawLocal(ctx.bladeMesh, x, 1.42f, z, faceYaw, 1f, 0.48f, 0f, 0.12f, 0.06f, 0.62f, 0.09f, rotX = 48f, r = 0.62f, g = 0.44f, b = 0.24f, mat = MaterialPreset.WOOD_POLISHED)
            }
        }
    }
}
