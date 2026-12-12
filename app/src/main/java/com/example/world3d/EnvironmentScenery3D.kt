package com.example.world3d

import com.example.model.SpiralZone
import com.example.model.WorldBuilding
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

object EnvironmentScenery3D {

    internal val lanternSpots: List<Pair<Float, Float>> = listOf(
        -8f to -2.7f, 8f to -2.7f, -8f to 2.7f, 8f to 2.7f,
        -2.7f to -8f, 2.7f to -8f, -2.7f to 8f, 2.7f to 8f
    )

    internal val biomeCorners: List<Pair<Float, Float>> = listOf(
        -11f to -11f, 11f to -11f, -11f to 11f, 11f to 11f,
        -22f to -12f, 22f to -12f, -22f to 12f, 22f to 12f,
        -12f to -22f, 12f to -22f, -12f to 22f, 12f to 22f,
        -26f to -26f, 26f to -26f, -26f to 26f, 26f to 26f
    )

    fun drawZoneSkyAndHorizon(
        ctx: WorldRenderContext,
        zone: SpiralZone,
        camX: Float,
        camY: Float,
        camZ: Float,
        sunX: Float,
        sunY: Float,
        sunZ: Float,
        t: Float
    ) {
        val starIntensity = when (zone) {
            SpiralZone.SUNKEN_SANCTUM, SpiralZone.ASTRAL_NEXUS -> 1.0f
            SpiralZone.WIZARD_COMMONS, SpiralZone.TRITON_AVENUE, SpiralZone.SHADOWFEN_NECROPOLIS -> 0.55f
            SpiralZone.WIZARD_DORM, SpiralZone.THUNDER_ARCHIPELAGO -> 0.45f
            else -> 0.12f
        }
        ctx.drawSkyDome(
            camX = camX, camY = camY, camZ = camZ,
            topColor = zone.skyTop,
            bottomColor = zone.skyBottom,
            sunDirX = sunX, sunDirY = sunY, sunDirZ = sunZ,
            starIntensity = starIntensity,
            timeSec = t
        )

        if (zone.isPrivateEstate) return

        // Distant mountain / horizon archipelago silhouette grounded in atmospheric haze
        val mColor = when (zone) {
            SpiralZone.EMBER_FORGE -> Triple(0.24f, 0.10f, 0.08f)
            SpiralZone.GLACIER_SPIRE -> Triple(0.55f, 0.74f, 0.90f)
            SpiralZone.GILDED_DUNES -> Triple(0.68f, 0.50f, 0.28f)
            SpiralZone.CLOCKWORK_FOUNDRY -> Triple(0.28f, 0.22f, 0.18f)
            SpiralZone.SHADOWFEN_NECROPOLIS -> Triple(0.14f, 0.18f, 0.20f)
            SpiralZone.SUNKEN_SANCTUM, SpiralZone.ASTRAL_NEXUS -> Triple(0.16f, 0.14f, 0.34f)
            else -> Triple(
                zone.skyBottom.first * 0.55f + zone.groundSecondary.first * 0.45f,
                zone.skyBottom.second * 0.55f + zone.groundSecondary.second * 0.45f,
                zone.skyBottom.third * 0.55f + zone.groundSecondary.third * 0.45f
            )
        }
        if (ctx.horizonDetail >= 1) {
            ctx.drawMesh(
                ctx.mountainRingMesh,
                0f, -1.0f, 0f,
                sx = 74f, sy = 18f, sz = 74f,
                r = mColor.first, g = mColor.second, b = mColor.third,
                mat = MaterialPreset.STONE
            )
        }

        // Floating distant Spiral islands & celestial spires on the outer horizon (Ultra / Detail 2)
        if (ctx.horizonDetail >= 2) {
            for (i in 0 until 6) {
                val ang = (2.0 * PI * i / 6.0 + 0.35).toFloat()
                val dist = 54f + (i % 2) * 8f
                val ix = cos(ang) * dist
                val iz = sin(ang) * dist
                val iy = 7.5f + (i % 3) * 2.5f + sin(t * 0.7f + i) * 0.35f
                ctx.drawMesh(
                    ctx.coneMesh, ix, iy - 1.6f, iz,
                    4.2f, 3.6f, 4.2f, rotX = 180f, rotY = i * 40f,
                    r = mColor.first * 0.9f, g = mColor.second * 0.9f, b = mColor.third * 0.9f,
                    mat = MaterialPreset.STONE
                )
                ctx.drawMesh(
                    ctx.rockMesh, ix, iy + 0.3f, iz,
                    4.6f, 0.9f, 4.6f, rotY = i * 35f,
                    r = zone.groundPrimary.first, g = zone.groundPrimary.second, b = zone.groundPrimary.third,
                    mat = MaterialPreset.GRASS_GROUND
                )
                if (zone == SpiralZone.SUNKEN_SANCTUM || zone == SpiralZone.ASTRAL_NEXUS) {
                    ctx.drawMesh(
                        ctx.diamondMesh, ix, iy + 2.6f, iz,
                        0.8f, 1.8f, 0.8f, rotY = t * 25f + i * 30f,
                        r = 0.45f, g = 0.88f, b = 1.0f, emissive = 0.75f,
                        mat = MaterialPreset.MAGIC_CRYSTAL
                    )
                }
            }
        }
    }

    fun drawOutdoorGround(
        ctx: WorldRenderContext,
        zone: SpiralZone
    ) {
        val g1 = zone.groundPrimary
        val g2 = zone.groundSecondary
        val p = zone.pathColor
        val groundMat = when (zone) {
            SpiralZone.GLACIER_SPIRE -> MaterialPreset.ICE_CRYSTAL
            SpiralZone.GILDED_DUNES -> MaterialPreset.STONE
            SpiralZone.EMBER_FORGE, SpiralZone.CLOCKWORK_FOUNDRY -> MaterialPreset.STONE
            else -> MaterialPreset.GRASS_GROUND
        }

        // Main terrain floor disc + secondary terrain contour ring
        ctx.drawMesh(
            ctx.groundDiscMesh, 0f, -0.06f, 0f, 52f, 0.12f, 52f,
            r = g1.first, g = g1.second, b = g1.third,
            mat = groundMat, secR = g2.first, secG = g2.second, secB = g2.third
        )
        // Outer elevated terrain rim mounds to frame the playable world naturally
        if (ctx.horizonDetail >= 1) {
            val step = if (ctx.horizonDetail >= 2) 1 else 2
            for (i in 0 until 16 step step) {
                val ang = (2.0 * PI * i / 16.0).toFloat()
                val rx = cos(ang) * 38f
                val rz = sin(ang) * 38f
                ctx.drawMesh(
                    ctx.rockMesh, rx, 0.4f, rz,
                    6.2f + (i % 3) * 1.4f, 1.6f + (i % 2) * 0.8f, 5.4f,
                    rotY = (i * 22.5f),
                    r = g2.first * 0.92f, g = g2.second * 0.92f, b = g2.third * 0.92f,
                    mat = groundMat, secR = g1.first, secG = g1.second, secB = g1.third
                )
            }
        }

        // Cobblestone & dressed flagstone crossroads
        val curbR = p.first * 0.72f; val curbG = p.second * 0.72f; val curbB = p.third * 0.72f
        ctx.drawMesh(
            ctx.boxMesh, 0f, 0.015f, 0f, 4.4f, 0.05f, 66f,
            r = p.first * 0.92f, g = p.second * 0.92f, b = p.third * 0.92f,
            mat = MaterialPreset.STONE, secR = curbR, secG = curbG, secB = curbB
        )
        ctx.drawMesh(
            ctx.boxMesh, 0f, 0.015f, 0f, 66f, 0.05f, 4.4f,
            r = p.first * 0.92f, g = p.second * 0.92f, b = p.third * 0.92f,
            mat = MaterialPreset.STONE, secR = curbR, secG = curbG, secB = curbB
        )
        // Road curb borders
        for (side in listOf(-2.28f, 2.28f)) {
            ctx.drawMesh(ctx.boxMesh, side, 0.04f, 0f, 0.22f, 0.08f, 66f, r = curbR, g = curbG, b = curbB, mat = MaterialPreset.STONE)
            ctx.drawMesh(ctx.boxMesh, 0f, 0.04f, side, 66f, 0.08f, 0.22f, r = curbR, g = curbG, b = curbB, mat = MaterialPreset.STONE)
        }

        // Grand inlaid central marble & gold plaza dais
        ctx.drawMesh(
            ctx.groundDiscMesh, 0f, 0.025f, 0f, 6.2f, 0.06f, 6.2f,
            r = p.first * 1.05f, g = p.second * 1.05f, b = p.third * 1.05f,
            mat = MaterialPreset.MARBLE, secR = curbR, secG = curbG, secB = curbB
        )
        ctx.drawMesh(
            ctx.ringMesh, 0f, 0.065f, 0f, 5.8f, 0.45f, 5.8f,
            r = 0.88f, g = 0.72f, b = 0.28f, emissive = 0.18f,
            mat = MaterialPreset.METAL_GOLD
        )
        ctx.drawMesh(
            ctx.ringMesh, 0f, 0.055f, 0f, 16.5f, 0.40f, 16.5f,
            r = curbR, g = curbG, b = curbB, emissive = 0.08f,
            mat = MaterialPreset.STONE
        )

        // Four corner stone battle plaza pads
        for (qx in listOf(-18f, 18f)) {
            for (qz in listOf(-18f, 18f)) {
                ctx.drawMesh(
                    ctx.groundDiscMesh, qx, 0.02f, qz, 4.8f, 0.05f, 4.8f,
                    r = p.first * 0.88f, g = p.second * 0.88f, b = p.third * 0.88f,
                    mat = MaterialPreset.STONE
                )
                ctx.drawMesh(
                    ctx.ringMesh, qx, 0.055f, qz, 4.4f, 0.40f, 4.4f,
                    r = 0.80f, g = 0.66f, b = 0.28f, emissive = 0.16f,
                    mat = MaterialPreset.METAL_GOLD
                )
            }
        }
    }

    fun drawOutdoorProps(
        ctx: WorldRenderContext,
        zone: SpiralZone,
        t: Float
    ) {
        // 1. Central Realm Monument
        when (zone) {
            SpiralZone.WIZARD_COMMONS -> {
                // Multi-tiered carved marble fountain with glowing water basin & levitating Spiral astrolabe
                ctx.drawMesh(ctx.groundDiscMesh, 0f, 0.22f, 0f, 2.5f, 0.44f, 2.5f, r = 0.74f, g = 0.72f, b = 0.68f, mat = MaterialPreset.MARBLE)
                ctx.drawMesh(ctx.torusMesh, 0f, 0.48f, 0f, 2.55f, 0.55f, 2.55f, r = 0.82f, g = 0.79f, b = 0.74f, mat = MaterialPreset.MARBLE)
                ctx.drawMesh(ctx.groundDiscMesh, 0f, 0.45f, 0f, 2.25f, 0.08f, 2.25f, r = 0.22f, g = 0.68f, b = 0.92f, a = 0.88f, emissive = 0.24f, mat = MaterialPreset.WATER, secR = 0.55f, secG = 0.92f, secB = 1.0f)
                ctx.drawMesh(ctx.columnMesh, 0f, 1.35f, 0f, 0.42f, 2.1f, 0.42f, r = 0.76f, g = 0.74f, b = 0.70f, mat = MaterialPreset.MARBLE)
                ctx.drawMesh(ctx.torusMesh, 0f, 2.55f, 0f, 0.95f, 0.95f, 0.95f, rotY = t * 38f, rotX = 62f, r = 0.94f, g = 0.76f, b = 0.24f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.55f + sin(t * 2f) * 0.1f, 0f, 0.36f, 0.54f, 0.36f, rotY = t * 55f, r = 0.42f, g = 0.90f, b = 1.0f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            SpiralZone.EMBER_FORGE -> {
                ctx.drawMesh(ctx.rockMesh, 0f, 0.38f, 0f, 2.6f, 0.9f, 2.6f, r = 0.20f, g = 0.13f, b = 0.13f, mat = MaterialPreset.METAL_OBSIDIAN)
                ctx.drawMesh(ctx.groundDiscMesh, 0f, 0.72f, 0f, 1.85f, 0.14f, 1.85f, r = 1.0f, g = 0.38f, b = 0.08f, emissive = 0.82f, mat = MaterialPreset.LAVA)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.05f + sin(t * 3f) * 0.14f, 0f, 0.44f, 0.72f, 0.44f, rotY = t * 70f, r = 1.0f, g = 0.54f, b = 0.14f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawMesh(ctx.torusMesh, 0f, 1.95f, 0f, 1.15f, 0.65f, 1.15f, rotY = -t * 45f, rotX = 24f, r = 0.32f, g = 0.22f, b = 0.20f, mat = MaterialPreset.METAL_STEEL)
            }
            SpiralZone.GLACIER_SPIRE -> {
                ctx.drawMesh(ctx.rockMesh, 0f, 0.35f, 0f, 2.6f, 0.8f, 2.6f, r = 0.58f, g = 0.80f, b = 0.94f, mat = MaterialPreset.ICE_CRYSTAL)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.0f + sin(t * 2.2f) * 0.1f, 0f, 0.54f, 1.15f, 0.54f, rotY = t * 35f, r = 0.44f, g = 0.92f, b = 1.0f, emissive = 0.82f, mat = MaterialPreset.ICE_CRYSTAL)
                for (i in 0..3) {
                    val a = (PI * 0.5 * i + 0.4).toFloat()
                    ctx.drawMesh(ctx.diamondMesh, cos(a) * 1.1f, 1.0f, sin(a) * 1.1f, 0.24f, 0.72f, 0.24f, rotZ = cos(a) * 18f, rotX = -sin(a) * 18f, r = 0.62f, g = 0.94f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
                }
            }
            SpiralZone.SUNKEN_SANCTUM, SpiralZone.ASTRAL_NEXUS -> {
                ctx.drawMesh(ctx.groundDiscMesh, 0f, 0.18f, 0f, 2.4f, 0.36f, 2.4f, r = 0.26f, g = 0.24f, b = 0.46f, mat = MaterialPreset.MARBLE)
                ctx.drawMesh(ctx.torusMesh, 0f, 1.85f, 0f, 1.65f, 1.65f, 1.65f, rotY = t * 42f, rotX = 64f, r = 0.98f, g = 0.80f, b = 0.26f, emissive = 0.48f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.torusMesh, 0f, 1.85f, 0f, 1.25f, 1.25f, 1.25f, rotY = -t * 58f, rotX = -52f, r = 0.48f, g = 0.88f, b = 1.0f, emissive = 0.62f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawMesh(ctx.diamondMesh, 0f, 1.85f + sin(t * 2.4f) * 0.12f, 0f, 0.38f, 0.62f, 0.38f, rotY = t * 75f, r = 0.52f, g = 0.94f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            SpiralZone.GILDED_DUNES -> {
                ctx.drawMesh(ctx.groundDiscMesh, 0f, 0.22f, 0f, 2.6f, 0.44f, 2.6f, r = 0.78f, g = 0.64f, b = 0.34f, mat = MaterialPreset.STONE)
                ctx.drawMesh(ctx.coneMesh, 0f, 1.65f, 0f, 1.75f, 2.8f, 1.75f, rotY = 45f, r = 0.92f, g = 0.74f, b = 0.30f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.diamondMesh, 0f, 3.35f + sin(t * 2.5f) * 0.1f, 0f, 0.34f, 0.52f, 0.34f, rotY = t * 60f, r = 1.0f, g = 0.88f, b = 0.25f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            SpiralZone.CLOCKWORK_FOUNDRY -> {
                ctx.drawMesh(ctx.cylinderMesh, 0f, 0.40f, 0f, 2.2f, 0.8f, 2.2f, r = 0.44f, g = 0.34f, b = 0.20f, mat = MaterialPreset.METAL_BRASS)
                ctx.drawMesh(ctx.gearMesh, 0f, 1.55f, 0f, 1.45f, 1.45f, 1.45f, rotY = t * 65f, rotX = 90f, r = 0.92f, g = 0.72f, b = 0.24f, emissive = 0.25f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.sphereMesh, 0f, 1.55f, 0f, 0.44f, 0.44f, 0.44f, r = 0.38f, g = 0.88f, b = 1.0f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
            SpiralZone.VERDANT_CANOPY -> {
                ctx.drawMesh(ctx.trunkMesh, 0f, 1.45f, 0f, 0.72f, 3.0f, 0.72f, r = 0.36f, g = 0.24f, b = 0.14f, mat = MaterialPreset.WOOD_BARK)
                ctx.drawMesh(ctx.canopyMesh, 0f, 3.25f, 0f, 2.4f, 1.8f, 2.4f, r = 0.14f, g = 0.64f, b = 0.32f, mat = MaterialPreset.FOLIAGE, secR = 0.28f, secG = 0.84f, secB = 0.42f)
            }
            else -> {
                // Storm / Shadow spires
                ctx.drawMesh(ctx.columnMesh, 0f, 1.3f, 0f, 0.55f, 2.6f, 0.55f, r = 0.26f, g = 0.28f, b = 0.44f, mat = MaterialPreset.STONE)
                ctx.drawMesh(ctx.diamondMesh, 0f, 2.95f + sin(t * 2.4f) * 0.1f, 0f, 0.34f, 0.56f, 0.34f, rotY = t * 70f, r = 0.45f, g = 0.90f, b = 1.0f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }

        // 2. Pathway Lantern Posts along main crossroads (gives depth and warm pools of light)
        if (ctx.horizonDetail >= 1) {
            for ((lx, lz) in lanternSpots) {
                ctx.drawMesh(ctx.cylinderMesh, lx, 1.1f, lz, 0.08f, 2.2f, 0.08f, r = 0.18f, g = 0.18f, b = 0.22f, mat = MaterialPreset.METAL_STEEL)
                ctx.drawMesh(ctx.diamondMesh, lx, 2.28f, lz, 0.16f, 0.24f, 0.16f, r = 1.0f, g = 0.84f, b = 0.34f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }

        // 3. Natural Biome Clusters (Gnarled Trees, Grass Tufts, Boulders, Ponds, Gears, Crystals)
        val clusterStride = when (ctx.horizonDetail) {
            0 -> 3
            1 -> 2
            else -> 1
        }
        for ((idx, pos) in biomeCorners.withIndex()) {
            if (idx % clusterStride != 0) continue
            val (px, pz) = pos
            val rot = idx * 43f
            when (zone) {
                SpiralZone.UNICORN_WAY, SpiralZone.WIZARD_COMMONS, SpiralZone.VERDANT_CANOPY -> {
                    ctx.drawMesh(ctx.trunkMesh, px, 1.25f, pz, 0.38f, 2.5f, 0.38f, rotY = rot, r = 0.36f, g = 0.23f, b = 0.13f, mat = MaterialPreset.WOOD_BARK)
                    ctx.drawMesh(ctx.canopyMesh, px, 2.75f, pz, 1.85f, 1.55f, 1.85f, rotY = rot, r = 0.14f + (idx % 2) * 0.04f, g = 0.56f, b = 0.24f, mat = MaterialPreset.FOLIAGE, secR = 0.30f, secG = 0.78f, secB = 0.34f)
                    ctx.drawMesh(ctx.rockMesh, px + 1.1f, 0.22f, pz - 0.8f, 0.72f, 0.48f, 0.65f, rotY = rot, r = 0.42f, g = 0.44f, b = 0.42f, mat = MaterialPreset.STONE)
                    ctx.drawMesh(ctx.grassTuftMesh, px - 0.9f, 0.02f, pz + 0.9f, 0.55f, 0.55f, 0.55f, rotY = rot, r = 0.18f, g = 0.62f, b = 0.24f, mat = MaterialPreset.FOLIAGE)
                }
                SpiralZone.EMBER_FORGE -> {
                    ctx.drawMesh(ctx.rockMesh, px, 0.85f, pz, 1.25f, 1.8f, 1.15f, rotY = rot, r = 0.18f, g = 0.12f, b = 0.12f, mat = MaterialPreset.METAL_OBSIDIAN)
                    ctx.drawMesh(ctx.diamondMesh, px, 2.15f, pz, 0.30f, 0.62f, 0.30f, rotY = t * 35f + idx, r = 1.0f, g = 0.42f, b = 0.10f, emissive = 0.88f, mat = MaterialPreset.LAVA)
                }
                SpiralZone.GLACIER_SPIRE -> {
                    ctx.drawMesh(ctx.rockMesh, px, 0.35f, pz, 1.2f, 0.7f, 1.2f, rotY = rot, r = 0.65f, g = 0.84f, b = 0.96f, mat = MaterialPreset.ICE_CRYSTAL)
                    ctx.drawMesh(ctx.diamondMesh, px, 1.65f, pz, 0.55f, 1.85f, 0.55f, rotY = rot, r = 0.44f, g = 0.90f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
                }
                SpiralZone.GILDED_DUNES -> {
                    if (idx % 3 == 0) {
                        // Desert Oasis Palm
                        ctx.drawMesh(ctx.trunkMesh, px, 1.4f, pz, 0.26f, 2.8f, 0.26f, rotY = rot, r = 0.46f, g = 0.32f, b = 0.18f, mat = MaterialPreset.WOOD_BARK)
                        ctx.drawMesh(ctx.canopyMesh, px, 2.85f, pz, 1.65f, 0.72f, 1.65f, rotY = rot, r = 0.18f, g = 0.58f, b = 0.22f, mat = MaterialPreset.FOLIAGE)
                    } else {
                        ctx.drawMesh(ctx.columnMesh, px, 1.6f, pz, 0.46f, 3.2f, 0.46f, r = 0.84f, g = 0.70f, b = 0.38f, mat = MaterialPreset.STONE)
                        ctx.drawMesh(ctx.coneMesh, px, 3.55f, pz, 0.62f, 0.75f, 0.62f, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.32f, mat = MaterialPreset.METAL_GOLD)
                    }
                }
                SpiralZone.CLOCKWORK_FOUNDRY -> {
                    ctx.drawMesh(ctx.columnMesh, px, 1.4f, pz, 0.44f, 2.8f, 0.44f, r = 0.52f, g = 0.38f, b = 0.22f, mat = MaterialPreset.METAL_BRASS)
                    ctx.drawMesh(ctx.gearMesh, px, 2.85f, pz, 0.92f, 0.92f, 0.92f, rotY = t * 48f + idx * 45f, rotX = 90f, r = 0.94f, g = 0.74f, b = 0.24f, emissive = 0.35f, mat = MaterialPreset.METAL_GOLD)
                }
                else -> {
                    ctx.drawMesh(ctx.columnMesh, px, 1.5f, pz, 0.42f, 3.0f, 0.42f, r = 0.28f, g = 0.28f, b = 0.46f, mat = MaterialPreset.STONE)
                    ctx.drawMesh(ctx.diamondMesh, px, 3.25f, pz, 0.32f, 0.48f, 0.32f, rotY = t * 45f + idx, r = 0.48f, g = 0.88f, b = 1.0f, emissive = 0.82f, mat = MaterialPreset.MAGIC_CRYSTAL)
                }
            }
        }
    }

    fun drawDetailedBuilding(
        ctx: WorldRenderContext,
        b: WorldBuilding,
        zone: SpiralZone,
        t: Float
    ) {
        val wr = b.wallColor.first; val wg = b.wallColor.second; val wb = b.wallColor.third
        val rr = b.roofColor.first; val rg = b.roofColor.second; val rb = b.roofColor.third

        // 1. Dressed stone foundation plinth
        ctx.drawMesh(
            ctx.boxMesh, b.x, 0.24f, b.z,
            b.width * 1.10f, 0.48f, b.width * 1.10f,
            r = wr * 0.62f, g = wg * 0.62f, b = wb * 0.62f,
            mat = MaterialPreset.STONE
        )
        // 2. Main textured masonry walls
        ctx.drawMesh(
            ctx.boxMesh, b.x, b.height * 0.5f + 0.16f, b.z,
            b.width, b.height - 0.16f, b.width,
            r = wr, g = wg, b = wb,
            mat = MaterialPreset.STONE, secR = wr * 0.74f, secG = wg * 0.74f, secB = wb * 0.74f
        )
        // 3. Corner stone buttress pilasters & upper cornice
        val cOff = b.width * 0.48f
        for (cx in listOf(-cOff, cOff)) {
            for (cz in listOf(-cOff, cOff)) {
                ctx.drawMesh(
                    ctx.boxMesh, b.x + cx, b.height * 0.5f + 0.16f, b.z + cz,
                    0.34f, b.height, 0.34f,
                    r = wr * 0.78f, g = wg * 0.78f, b = wb * 0.78f,
                    mat = MaterialPreset.STONE
                )
            }
        }
        ctx.drawMesh(
            ctx.boxMesh, b.x, b.height + 0.08f, b.z,
            b.width * 1.07f, 0.22f, b.width * 1.07f,
            r = wr * 0.72f, g = wg * 0.72f, b = wb * 0.72f,
            mat = MaterialPreset.STONE
        )

        // 4. Arched Front Doorway & Glowing Warm Windows on facades
        val doorZ = b.z + b.width * 0.505f
        ctx.drawMesh(ctx.archMesh, b.x, 1.35f, doorZ, 1.55f, 1.55f, 0.55f, r = wr * 0.65f, g = wg * 0.65f, b = wb * 0.65f, mat = MaterialPreset.STONE)
        ctx.drawMesh(ctx.boxMesh, b.x, 0.92f, doorZ - 0.02f, 0.96f, 1.55f, 0.18f, r = 0.34f, g = 0.21f, b = 0.12f, mat = MaterialPreset.WOOD_POLISHED)

        val winGlow = if (zone == SpiralZone.EMBER_FORGE) Triple(1.0f, 0.52f, 0.16f) else Triple(1.0f, 0.86f, 0.46f)
        val winY = (b.height * 0.62f).coerceAtLeast(2.2f)
        val halfFace = b.width * 0.505f
        for (s in listOf(-1f, 1f)) {
            val wx = s * b.width * 0.26f
            ctx.drawMesh(ctx.boxMesh, b.x + wx, winY, b.z + halfFace, 0.58f, 0.92f, 0.12f, r = winGlow.first, g = winGlow.second, b = winGlow.third, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawMesh(ctx.boxMesh, b.x + wx, winY, b.z - halfFace, 0.58f, 0.92f, 0.12f, r = winGlow.first, g = winGlow.second, b = winGlow.third, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawMesh(ctx.boxMesh, b.x + halfFace, winY, b.z + wx, 0.12f, 0.92f, 0.58f, r = winGlow.first, g = winGlow.second, b = winGlow.third, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawMesh(ctx.boxMesh, b.x - halfFace, winY, b.z + wx, 0.12f, 0.92f, 0.58f, r = winGlow.first, g = winGlow.second, b = winGlow.third, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }

        // 5. Stepped Gothic Roof / Conical Spire + Brass Finial
        if (b.isTower) {
            ctx.drawMesh(
                ctx.coneMesh, b.x, b.height + b.width * 0.52f, b.z,
                b.width * 0.84f, b.width * 1.15f, b.width * 0.84f,
                r = rr, g = rg, b = rb,
                mat = MaterialPreset.CLOTH, secR = rr * 0.7f, secG = rg * 0.7f, secB = rb * 0.7f
            )
            ctx.drawMesh(
                ctx.diamondMesh, b.x, b.height + b.width * 1.15f, b.z,
                0.24f, 0.45f, 0.24f, rotY = t * 35f,
                r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.65f,
                mat = MaterialPreset.METAL_GOLD
            )
        } else {
            ctx.drawMesh(
                ctx.boxMesh, b.x, b.height + 0.34f, b.z,
                b.width * 1.14f, 0.45f, b.width * 1.14f,
                r = rr, g = rg, b = rb,
                mat = MaterialPreset.STONE
            )
            ctx.drawMesh(
                ctx.coneMesh, b.x, b.height + 1.12f, b.z,
                b.width * 0.80f, 1.35f, b.width * 0.80f, rotY = 45f,
                r = rr * 1.08f, g = rg * 1.08f, b = rb * 1.08f,
                mat = MaterialPreset.WOOD_POLISHED
            )
        }
    }
}
