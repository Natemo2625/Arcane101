package com.example.world3d

import com.example.model.FurnitureItem
import com.example.model.FurnitureShape
import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.SpiralZone
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object EstateAndScenery3D {

    private val estateSlots: List<Pair<Float, Float>> = listOf(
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

    fun drawOutdoorGround(
        ctx: WorldRenderContext,
        zone: SpiralZone
    ) {
        val pr = zone.pathColor.first
        val pg = zone.pathColor.second
        val pb = zone.pathColor.third

        // Central plaza inlaid medallion & grand stone crossroads spanning enlarged realms
        ctx.drawMesh(ctx.cylinderMesh, 0f, 0.02f, 0f, 5.4f, 0.06f, 5.4f, r = pr, g = pg, b = pb)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.06f, 0f, 5.2f, 1f, 5.2f, r = 0.85f, g = 0.72f, b = 0.30f, emissive = 0.25f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.05f, 0f, 16.5f, 1f, 16.5f, r = pr * 0.88f, g = pg * 0.88f, b = pb * 0.88f, emissive = 0.14f)
        ctx.drawMesh(ctx.boxMesh, 0f, 0.01f, 0f, 4.4f, 0.04f, 68f, r = pr * 0.90f, g = pg * 0.90f, b = pb * 0.90f)
        ctx.drawMesh(ctx.boxMesh, 0f, 0.01f, 0f, 68f, 0.04f, 4.4f, r = pr * 0.90f, g = pg * 0.90f, b = pb * 0.90f)
        // Outer arena stone pads in each quadrant
        for (qx in listOf(-18f, 18f)) {
            for (qz in listOf(-18f, 18f)) {
                ctx.drawMesh(ctx.cylinderMesh, qx, 0.015f, qz, 4.6f, 0.04f, 4.6f, r = pr * 0.82f, g = pg * 0.82f, b = pb * 0.82f)
                ctx.drawMesh(ctx.ringMesh, qx, 0.04f, qz, 4.4f, 1f, 4.4f, r = 0.75f, g = 0.65f, b = 0.32f, emissive = 0.18f)
            }
        }
    }

    fun drawOutdoorProps(
        ctx: WorldRenderContext,
        zone: SpiralZone,
        t: Float
    ) {

        // Central landmark per realm
        when (zone) {
            SpiralZone.WIZARD_COMMONS -> {
                ctx.drawMesh(ctx.cylinderMesh, 0f, 0.35f, 0f, 2.2f, 0.7f, 2.2f, r = 0.72f, g = 0.70f, b = 0.66f)
                ctx.drawMesh(ctx.cylinderMesh, 0f, 1.15f, 0f, 0.55f, 1.6f, 0.55f, r = 0.65f, g = 0.64f, b = 0.62f)
                ctx.drawMesh(ctx.sphereMesh, 0f, 0.72f, 0f, 1.85f, 0.14f, 1.85f, r = 0.25f, g = 0.75f, b = 0.95f, a = 0.85f, emissive = 0.35f)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.4f + sin(t * 2f) * 0.1f, 0f, 0.38f, 0.55f, 0.38f, rotY = t * 50f, r = 0.98f, g = 0.80f, b = 0.28f, emissive = 0.78f)
            }
            SpiralZone.EMBER_FORGE -> {
                ctx.drawMesh(ctx.cylinderMesh, 0f, 0.45f, 0f, 2.3f, 0.9f, 2.3f, r = 0.22f, g = 0.14f, b = 0.14f)
                ctx.drawMesh(ctx.sphereMesh, 0f, 0.92f, 0f, 1.7f, 0.18f, 1.7f, r = 1.0f, g = 0.42f, b = 0.10f, emissive = 0.90f)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.15f + sin(t * 3f) * 0.15f, 0f, 0.40f, 0.62f, 0.40f, rotY = t * 75f, r = 1.0f, g = 0.55f, b = 0.15f, emissive = 0.95f)
            }
            SpiralZone.GLACIER_SPIRE -> {
                ctx.drawMesh(ctx.cylinderMesh, 0f, 0.4f, 0f, 2.4f, 0.8f, 2.4f, r = 0.65f, g = 0.85f, b = 0.98f)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.1f + sin(t * 2.2f) * 0.1f, 0f, 0.48f, 0.95f, 0.48f, rotY = t * 40f, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.85f)
            }
            SpiralZone.SUNKEN_SANCTUM, SpiralZone.ASTRAL_NEXUS -> {
                ctx.drawMesh(ctx.ringMesh, 0f, 1.3f, 0f, 1.5f, 1f, 1.5f, rotY = t * 45f, rotX = 65f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.72f)
                ctx.drawMesh(ctx.ringMesh, 0f, 1.3f, 0f, 1.15f, 1f, 1.15f, rotY = -t * 60f, rotX = -55f, r = 0.52f, g = 0.34f, b = 0.96f, emissive = 0.72f)
                ctx.drawMesh(ctx.diamondMesh, 0f, 1.3f + sin(t * 2.4f) * 0.12f, 0f, 0.36f, 0.56f, 0.36f, rotY = t * 80f, r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.92f)
            }
            SpiralZone.GILDED_DUNES -> {
                ctx.drawMesh(ctx.coneMesh, 0f, 1.5f, 0f, 1.6f, 3.0f, 1.6f, rotY = 45f, r = 0.92f, g = 0.74f, b = 0.32f, emissive = 0.25f)
                ctx.drawMesh(ctx.diamondMesh, 0f, 3.3f + sin(t * 2.5f) * 0.1f, 0f, 0.32f, 0.48f, 0.32f, rotY = t * 60f, r = 1.0f, g = 0.88f, b = 0.25f, emissive = 0.9f)
            }
            SpiralZone.CLOCKWORK_FOUNDRY -> {
                ctx.drawMesh(ctx.cylinderMesh, 0f, 0.35f, 0f, 2.2f, 0.7f, 2.2f, r = 0.56f, g = 0.42f, b = 0.22f)
                ctx.drawMesh(ctx.ringMesh, 0f, 1.55f, 0f, 1.4f, 1f, 1.4f, rotY = t * 70f, rotX = 90f, r = 0.96f, g = 0.76f, b = 0.24f, emissive = 0.6f)
                ctx.drawMesh(ctx.sphereMesh, 0f, 1.55f, 0f, 0.42f, 0.42f, 0.42f, r = 0.38f, g = 0.88f, b = 1.0f, emissive = 0.85f)
            }
            SpiralZone.VERDANT_CANOPY -> {
                ctx.drawMesh(ctx.cylinderMesh, 0f, 1.2f, 0f, 0.9f, 2.4f, 0.9f, r = 0.36f, g = 0.24f, b = 0.14f)
                ctx.drawMesh(ctx.sphereMesh, 0f, 2.6f, 0f, 2.1f, 1.4f, 2.1f, r = 0.14f, g = 0.72f, b = 0.36f, emissive = 0.22f)
            }
            else -> Unit
        }

        // Inner and outer ring realm props (trees / crystal spires / obelisks / gears)
        val corners = listOf(
            -11f to -11f, 11f to -11f, -11f to 11f, 11f to 11f,
            -22f to -12f, 22f to -12f, -22f to 12f, 22f to 12f,
            -12f to -22f, 12f to -22f, -12f to 22f, 12f to 22f,
            -26f to -26f, 26f to -26f, -26f to 26f, 26f to 26f
        )
        for ((idx, pos) in corners.withIndex()) {
            val (px, pz) = pos
            when (zone) {
                SpiralZone.UNICORN_WAY, SpiralZone.WIZARD_COMMONS, SpiralZone.VERDANT_CANOPY -> {
                    ctx.drawMesh(ctx.cylinderMesh, px, 1.0f, pz, 0.40f, 2.0f, 0.40f, r = 0.36f, g = 0.23f, b = 0.12f)
                    ctx.drawMesh(ctx.sphereMesh, px, 2.35f, pz, 1.35f, 1.25f, 1.35f, r = 0.14f + (idx % 2) * 0.05f, g = 0.56f, b = 0.24f)
                }
                SpiralZone.EMBER_FORGE -> {
                    ctx.drawMesh(ctx.coneMesh, px, 1.4f, pz, 0.75f, 2.8f, 0.75f, r = 0.22f, g = 0.13f, b = 0.13f)
                    ctx.drawMesh(ctx.diamondMesh, px, 2.95f, pz, 0.25f, 0.42f, 0.25f, rotY = t * 40f + idx, r = 1.0f, g = 0.44f, b = 0.10f, emissive = 0.85f)
                }
                SpiralZone.GLACIER_SPIRE -> {
                    ctx.drawMesh(ctx.diamondMesh, px, 1.7f, pz, 0.60f, 2.0f, 0.60f, rotY = idx * 30f, r = 0.42f, g = 0.88f, b = 1.0f, emissive = 0.55f)
                }
                SpiralZone.GILDED_DUNES -> {
                    ctx.drawMesh(ctx.boxMesh, px, 1.6f, pz, 0.68f, 3.2f, 0.68f, r = 0.84f, g = 0.70f, b = 0.38f)
                    ctx.drawMesh(ctx.coneMesh, px, 3.5f, pz, 0.68f, 0.75f, 0.68f, r = 1.0f, g = 0.84f, b = 0.26f, emissive = 0.35f)
                }
                SpiralZone.CLOCKWORK_FOUNDRY -> {
                    ctx.drawMesh(ctx.cylinderMesh, px, 1.4f, pz, 0.52f, 2.8f, 0.52f, r = 0.54f, g = 0.40f, b = 0.22f)
                    ctx.drawMesh(ctx.ringMesh, px, 2.8f, pz, 0.88f, 1f, 0.88f, rotY = t * 50f + idx * 45f, rotX = 90f, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.45f)
                }
                else -> {
                    ctx.drawMesh(ctx.cylinderMesh, px, 1.5f, pz, 0.48f, 3.0f, 0.48f, r = 0.30f, g = 0.28f, b = 0.48f)
                    ctx.drawMesh(ctx.sphereMesh, px, 3.2f, pz, 0.30f, 0.30f, 0.30f, r = 0.55f, g = 0.88f, b = 1.0f, emissive = 0.8f)
                }
            }
        }
    }

    fun drawPrivateEstateFloor(
        ctx: WorldRenderContext,
        castleId: String
    ) {
        val castle = SpellCatalog.getCastle(castleId)
        val fl = castle.floorColor
        val ac = castle.accentColor

        // Inner grand hall floor & decorative border inlay
        ctx.drawMesh(ctx.cylinderMesh, 0f, 0.01f, 0f, 12.6f, 0.05f, 12.6f, r = fl.first, g = fl.second, b = fl.third)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.05f, 0f, 11.4f, 1f, 11.4f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.32f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.05f, 0f, 5.0f, 1f, 5.0f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.28f)
    }

    fun drawPrivateEstateProps(
        ctx: WorldRenderContext,
        castleId: String,
        placedFurnitureIds: List<String>,
        t: Float
    ) {
        val castle = SpellCatalog.getCastle(castleId)
        val wl = castle.wallColor
        val ac = castle.accentColor

        // Octagonal Castle Columns & Back Wall Alcove
        for (i in 0 until 8) {
            val ang = (2.0 * PI * i / 8.0).toFloat()
            val px = cos(ang) * 11.6f
            val pz = sin(ang) * 11.6f
            ctx.drawMesh(ctx.cylinderMesh, px, 2.8f, pz, 0.62f, 5.6f, 0.62f, r = wl.first, g = wl.second, b = wl.third)
            ctx.drawMesh(ctx.sphereMesh, px, 5.7f, pz, 0.45f, 0.45f, 0.45f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.65f)
        }
        // Grand Back Sanctuary Wall & Hearth
        ctx.drawMesh(ctx.boxMesh, 0f, 2.6f, -12.6f, 14f, 5.2f, 0.7f, r = wl.first * 0.9f, g = wl.second * 0.9f, b = wl.third * 0.9f)
        ctx.drawMesh(ctx.boxMesh, 0f, 1.4f, -12.0f, 3.2f, 2.8f, 0.8f, r = wl.first * 0.65f, g = wl.second * 0.65f, b = wl.third * 0.65f)
        ctx.drawMesh(ctx.sphereMesh, 0f, 0.75f, -11.7f, 0.85f, 0.75f, 0.45f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.92f)

        // Suspended floating chandelier / astral dome jewel above the hall
        ctx.drawMesh(ctx.ringMesh, 0f, 5.4f, 0f, 2.4f, 1f, 2.4f, rotY = t * 28f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.6f)
        ctx.drawMesh(ctx.diamondMesh, 0f, 5.4f + sin(t * 2f) * 0.12f, 0f, 0.42f, 0.68f, 0.42f, rotY = -t * 50f, r = ac.first, g = ac.second, b = ac.third, emissive = 0.9f)

        // Render all placed furniture pieces around the circular estate gallery
        for ((index, furnId) in placedFurnitureIds.take(estateSlots.size).withIndex()) {
            val furn = SpellCatalog.getFurniture(furnId)
            val (fx, fz) = estateSlots[index]
            drawFurniturePiece(ctx, furn, fx, fz, t, index)
        }
    }

    private fun drawFurniturePiece(
        ctx: WorldRenderContext,
        item: FurnitureItem,
        x: Float,
        z: Float,
        t: Float,
        slotIdx: Int
    ) {
        val p = item.primaryRgb
        val a = item.accentRgb
        val faceYaw = Math.toDegrees(kotlin.math.atan2(-x.toDouble(), -z.toDouble())).toFloat()

        when (item.shape) {
            FurnitureShape.RUG -> {
                ctx.drawLocal(ctx.boxMesh, x, 0.04f, z, faceYaw, 1f, 0f, 0f, 0f, 3.4f, 0.05f, 2.4f, r = p.first, g = p.second, b = p.third)
                ctx.drawLocal(ctx.boxMesh, x, 0.055f, z, faceYaw, 1f, 0f, 0f, 0f, 2.8f, 0.05f, 1.8f, r = a.first, g = a.second, b = a.third, emissive = 0.25f)
            }
            FurnitureShape.BOOKSHELF -> {
                ctx.drawGroundShadow(x, z, 0.9f, 0.24f)
                ctx.drawLocal(ctx.boxMesh, x, 1.15f, z, faceYaw, 1f, 0f, 0f, 0f, 1.6f, 2.3f, 0.55f, r = p.first, g = p.second, b = p.third)
                for (row in 0..2) {
                    ctx.drawLocal(ctx.boxMesh, x, 0.55f + row * 0.58f, z, faceYaw, 1f, 0f, 0f, 0.20f, 1.35f, 0.32f, 0.22f, r = a.first * (0.7f + row * 0.1f), g = a.second * 0.8f, b = a.third, emissive = 0.22f)
                }
            }
            FurnitureShape.CRYSTAL_GLOBE -> {
                ctx.drawGroundShadow(x, z, 0.7f, 0.26f)
                ctx.drawLocal(ctx.cylinderMesh, x, 0.55f, z, faceYaw, 1f, 0f, 0f, 0f, 0.36f, 1.1f, 0.36f, r = a.first, g = a.second, b = a.third)
                ctx.drawLocal(ctx.sphereMesh, x, 1.48f + sin(t * 2.5f + slotIdx) * 0.08f, z, t * 40f, 1f, 0f, 0f, 0f, 0.42f, 0.42f, 0.42f, r = p.first, g = p.second, b = p.third, emissive = 0.82f)
                ctx.drawLocal(ctx.ringMesh, x, 1.48f, z, t * 75f, 1f, 0f, 0f, 0f, 0.62f, 1f, 0.62f, rotX = 35f, r = a.first, g = a.second, b = a.third, emissive = 0.7f)
            }
            FurnitureShape.ALCHEMY_TABLE -> {
                ctx.drawGroundShadow(x, z, 0.95f, 0.24f)
                ctx.drawLocal(ctx.boxMesh, x, 0.92f, z, faceYaw, 1f, 0f, 0f, 0f, 1.75f, 0.14f, 0.90f, r = p.first, g = p.second, b = p.third)
                for (lx in listOf(-0.68f, 0.68f)) {
                    ctx.drawLocal(ctx.cylinderMesh, x, 0.44f, z, faceYaw, 1f, lx, 0f, 0f, 0.12f, 0.88f, 0.60f, r = p.first * 0.8f, g = p.second * 0.8f, b = p.third * 0.8f)
                }
                ctx.drawLocal(ctx.diamondMesh, x, 1.24f, z, t * 65f, 1f, -0.35f, 0f, 0f, 0.14f, 0.26f, 0.14f, r = a.first, g = a.second, b = a.third, emissive = 0.85f)
                ctx.drawLocal(ctx.sphereMesh, x, 1.18f, z, faceYaw, 1f, 0.35f, 0f, 0f, 0.18f, 0.22f, 0.18f, r = 0.45f, g = 0.85f, b = 1.0f, emissive = 0.75f)
            }
            FurnitureShape.BRAZIER -> {
                ctx.drawGroundShadow(x, z, 0.68f, 0.28f)
                ctx.drawLocal(ctx.cylinderMesh, x, 0.55f, z, faceYaw, 1f, 0f, 0f, 0f, 0.42f, 1.1f, 0.42f, r = p.first, g = p.second, b = p.third)
                ctx.drawLocal(ctx.cylinderMesh, x, 1.15f, z, faceYaw, 1f, 0f, 0f, 0f, 0.68f, 0.28f, 0.68f, r = p.first * 1.15f, g = p.second * 1.15f, b = p.third * 1.15f)
                ctx.drawLocal(ctx.diamondMesh, x, 1.56f + sin(t * 5f + slotIdx) * 0.08f, z, t * 90f, 1f, 0f, 0f, 0f, 0.30f, 0.46f, 0.30f, r = a.first, g = a.second, b = a.third, emissive = 0.95f)
            }
            FurnitureShape.THRONE -> {
                ctx.drawGroundShadow(x, z, 0.85f, 0.26f)
                ctx.drawLocal(ctx.boxMesh, x, 0.45f, z, faceYaw, 1f, 0f, 0f, 0f, 1.15f, 0.45f, 1.0f, r = p.first, g = p.second, b = p.third)
                ctx.drawLocal(ctx.boxMesh, x, 1.35f, z, faceYaw, 1f, 0f, 0f, -0.40f, 1.10f, 1.85f, 0.24f, r = p.first, g = p.second, b = p.third)
                ctx.drawLocal(ctx.diamondMesh, x, 2.45f, z, faceYaw, 1f, 0f, 0f, -0.36f, 0.22f, 0.32f, 0.12f, r = a.first, g = a.second, b = a.third, emissive = 0.85f)
            }
            FurnitureShape.FOUNTAIN -> {
                ctx.drawGroundShadow(x, z, 1.1f, 0.28f)
                ctx.drawLocal(ctx.cylinderMesh, x, 0.28f, z, faceYaw, 1f, 0f, 0f, 0f, 1.35f, 0.56f, 1.35f, r = p.first, g = p.second, b = p.third)
                ctx.drawLocal(ctx.cylinderMesh, x, 0.85f, z, faceYaw, 1f, 0f, 0f, 0f, 0.34f, 1.15f, 0.34f, r = p.first * 0.9f, g = p.second * 0.9f, b = p.third * 0.9f)
                ctx.drawLocal(ctx.sphereMesh, x, 0.58f, z, faceYaw, 1f, 0f, 0f, 0f, 1.10f, 0.12f, 1.10f, r = a.first, g = a.second, b = a.third, emissive = 0.65f)
            }
            FurnitureShape.STATUE -> {
                ctx.drawGroundShadow(x, z, 0.78f, 0.28f)
                ctx.drawLocal(ctx.boxMesh, x, 0.42f, z, faceYaw, 1f, 0f, 0f, 0f, 0.95f, 0.84f, 0.95f, r = p.first * 0.75f, g = p.second * 0.75f, b = p.third * 0.75f)
                ctx.drawLocal(ctx.diamondMesh, x, 1.55f, z, t * 22f, 1f, 0f, 0f, 0f, 0.42f, 0.88f, 0.42f, r = p.first, g = p.second, b = p.third, emissive = 0.45f)
                ctx.drawLocal(ctx.ringMesh, x, 1.85f, z, -t * 60f, 1f, 0f, 0f, 0f, 0.55f, 1f, 0.55f, r = a.first, g = a.second, b = a.third, emissive = 0.8f)
            }
            FurnitureShape.BANNER -> {
                ctx.drawGroundShadow(x, z, 0.5f, 0.22f)
                ctx.drawLocal(ctx.cylinderMesh, x, 1.35f, z, faceYaw, 1f, 0f, 0f, 0f, 0.08f, 2.7f, 0.08f, r = a.first, g = a.second, b = a.third)
                ctx.drawLocal(ctx.boxMesh, x, 1.75f, z, faceYaw, 1f, 0f, 0f, 0.08f, 0.82f, 1.55f, 0.05f, r = p.first, g = p.second, b = p.third, emissive = 0.25f)
            }
            FurnitureShape.ORRERY -> {
                ctx.drawGroundShadow(x, z, 0.85f, 0.26f)
                ctx.drawLocal(ctx.cylinderMesh, x, 0.50f, z, faceYaw, 1f, 0f, 0f, 0f, 0.48f, 1.0f, 0.48f, r = p.first * 0.7f, g = p.second * 0.7f, b = p.third * 0.7f)
                ctx.drawLocal(ctx.sphereMesh, x, 1.55f, z, t * 40f, 1f, 0f, 0f, 0f, 0.30f, 0.30f, 0.30f, r = 1.0f, g = 0.86f, b = 0.28f, emissive = 0.9f)
                ctx.drawLocal(ctx.ringMesh, x, 1.55f, z, t * 65f, 1f, 0f, 0f, 0f, 0.85f, 1f, 0.85f, rotX = 28f, r = p.first, g = p.second, b = p.third, emissive = 0.65f)
                ctx.drawLocal(ctx.ringMesh, x, 1.55f, z, -t * 85f, 1f, 0f, 0f, 0f, 0.65f, 1f, 0.65f, rotX = -42f, r = a.first, g = a.second, b = a.third, emissive = 0.75f)
            }
        }
    }
}
