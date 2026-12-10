package com.example.world3d

import com.example.model.FurnitureShape
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.ZoneContent
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.sin

object WorldCollision {

    const val PLAYER_RADIUS = 0.40f
    const val PET_RADIUS = 0.28f
    private const val DORM_FLOOR_RADIUS = 12.1f
    private const val OUTDOOR_HALF_LIMIT = 33.0f

    fun resolveMovement(
        zone: SpiralZone,
        content: ZoneContent,
        placedFurnitureIds: List<String>,
        startX: Float,
        startZ: Float,
        radius: Float = PLAYER_RADIUS,
        includeNpcs: Boolean = true,
        otherPlayers: List<Pair<Float, Float>> = emptyList()
    ): Pair<Float, Float> {
        var x = startX
        var z = startZ

        repeat(3) {
            if (zone.isPrivateEstate) {
                // Keep wizard/pet inside the circular sanctuary floor
                val distCenter = hypot(x, z)
                if (distCenter > DORM_FLOOR_RADIUS) {
                    val s = DORM_FLOOR_RADIUS / distCenter
                    x *= s
                    z *= s
                }

                // Back sanctuary wall & sculpted hearth
                resolveAabb(x, z, radius, -7.5f, 7.5f, -12.98f, -12.22f).let {
                    x = it.first; z = it.second
                }
                resolveAabb(x, z, radius, -1.72f, 1.72f, -12.45f, -11.30f).let {
                    x = it.first; z = it.second
                }

                // 8 octagonal fluted columns
                for (i in 0 until 8) {
                    val ang = (2.0 * PI * i / 8.0).toFloat()
                    val cx = cos(ang) * 11.6f
                    val cz = sin(ang) * 11.6f
                    resolveCircle(x, z, radius, cx, cz, 0.70f).let {
                        x = it.first; z = it.second
                    }
                }

                // Placed solid furniture (rugs remain walkable)
                val slots = EstateAndScenery3D.estateSlots
                for ((index, furnId) in placedFurnitureIds.take(slots.size).withIndex()) {
                    val furn = SpellCatalog.getFurniture(furnId)
                    val (fx, fz) = slots[index]
                    val faceYaw = Math.toDegrees(kotlin.math.atan2(-fx.toDouble(), -fz.toDouble())).toFloat()
                    when (furn.shape) {
                        FurnitureShape.RUG -> Unit
                        FurnitureShape.BOOKSHELF -> {
                            resolveOrientedBox(x, z, radius, fx, fz, 0.84f, 0.32f, faceYaw).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.ALCHEMY_TABLE -> {
                            resolveOrientedBox(x, z, radius, fx, fz, 0.92f, 0.48f, faceYaw).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.THRONE -> {
                            resolveOrientedBox(x, z, radius, fx, fz, 0.60f, 0.52f, faceYaw).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.CRYSTAL_GLOBE -> {
                            resolveCircle(x, z, radius, fx, fz, 0.46f).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.BRAZIER -> {
                            resolveCircle(x, z, radius, fx, fz, 0.54f).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.FOUNTAIN -> {
                            resolveCircle(x, z, radius, fx, fz, 1.38f).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.STATUE -> {
                            resolveCircle(x, z, radius, fx, fz, 0.62f).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.BANNER -> {
                            resolveCircle(x, z, radius, fx, fz, 0.28f).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.ORRERY -> {
                            resolveCircle(x, z, radius, fx, fz, 0.54f).let {
                                x = it.first; z = it.second
                            }
                        }
                        FurnitureShape.TRAINING_DUMMY -> {
                            resolveCircle(x, z, radius, fx, fz, 0.52f).let {
                                x = it.first; z = it.second
                            }
                        }
                    }
                }
            } else {
                x = x.coerceIn(-OUTDOOR_HALF_LIMIT, OUTDOOR_HALF_LIMIT)
                z = z.coerceIn(-OUTDOOR_HALF_LIMIT, OUTDOOR_HALF_LIMIT)

                // Central realm monument
                val centralRadius = when (zone) {
                    SpiralZone.WIZARD_COMMONS -> 2.55f
                    SpiralZone.EMBER_FORGE, SpiralZone.GLACIER_SPIRE, SpiralZone.GILDED_DUNES -> 2.60f
                    SpiralZone.SUNKEN_SANCTUM, SpiralZone.ASTRAL_NEXUS -> 2.40f
                    SpiralZone.CLOCKWORK_FOUNDRY -> 2.20f
                    SpiralZone.VERDANT_CANOPY -> 1.18f
                    else -> 0.72f
                }
                resolveCircle(x, z, radius, 0f, 0f, centralRadius).let {
                    x = it.first; z = it.second
                }

                // Pathway lantern posts
                for ((lx, lz) in EnvironmentScenery3D.lanternSpots) {
                    resolveCircle(x, z, radius, lx, lz, 0.24f).let {
                        x = it.first; z = it.second
                    }
                }

                // Natural biome clusters (trees, boulders, ice formations, pillars, gears)
                for ((idx, pos) in EnvironmentScenery3D.biomeCorners.withIndex()) {
                    val (px, pz) = pos
                    when (zone) {
                        SpiralZone.UNICORN_WAY, SpiralZone.WIZARD_COMMONS, SpiralZone.VERDANT_CANOPY -> {
                            resolveCircle(x, z, radius, px, pz, 0.64f).let {
                                x = it.first; z = it.second
                            }
                            resolveCircle(x, z, radius, px + 1.1f, pz - 0.8f, 0.68f).let {
                                x = it.first; z = it.second
                            }
                        }
                        SpiralZone.EMBER_FORGE -> {
                            resolveCircle(x, z, radius, px, pz, 1.22f).let {
                                x = it.first; z = it.second
                            }
                        }
                        SpiralZone.GLACIER_SPIRE -> {
                            resolveCircle(x, z, radius, px, pz, 1.18f).let {
                                x = it.first; z = it.second
                            }
                        }
                        SpiralZone.GILDED_DUNES -> {
                            val rad = if (idx % 3 == 0) 0.46f else 0.60f
                            resolveCircle(x, z, radius, px, pz, rad).let {
                                x = it.first; z = it.second
                            }
                        }
                        SpiralZone.CLOCKWORK_FOUNDRY -> {
                            resolveCircle(x, z, radius, px, pz, 0.58f).let {
                                x = it.first; z = it.second
                            }
                        }
                        else -> {
                            resolveCircle(x, z, radius, px, pz, 0.56f).let {
                                x = it.first; z = it.second
                            }
                        }
                    }
                }

                // Architectural buildings (foundation plinth + corner buttresses + doorway frame)
                for (b in content.buildings) {
                    val halfW = max(b.width * 0.55f, b.width * 0.48f + 0.17f)
                    resolveAabb(
                        x, z, radius,
                        minX = b.x - halfW,
                        maxX = b.x + halfW,
                        minZ = b.z - halfW,
                        maxZ = b.z + halfW + 0.14f
                    ).let {
                        x = it.first; z = it.second
                    }
                }
            }

            // Friendly NPCs (solid body collision well inside the 2.9m talk prompt radius)
            if (includeNpcs) {
                for (npc in content.npcs) {
                    resolveCircle(x, z, radius, npc.x, npc.z, 0.42f).let {
                        x = it.first; z = it.second
                    }
                }
            }

            // Other online players in the same zone (prevents standing/stacking on each other)
            for ((ox, oz) in otherPlayers) {
                resolveCircle(x, z, radius, ox, oz, PLAYER_RADIUS + 0.12f).let {
                    x = it.first; z = it.second
                }
            }
        }

        return if (zone.isPrivateEstate) {
            val d = hypot(x, z)
            if (d > DORM_FLOOR_RADIUS) (x * (DORM_FLOOR_RADIUS / d)) to (z * (DORM_FLOOR_RADIUS / d)) else x to z
        } else {
            x.coerceIn(-OUTDOOR_HALF_LIMIT, OUTDOOR_HALF_LIMIT) to z.coerceIn(-OUTDOOR_HALF_LIMIT, OUTDOOR_HALF_LIMIT)
        }
    }

    fun findNonStackingSpotNear(
        zone: SpiralZone,
        content: ZoneContent,
        placedFurnitureIds: List<String>,
        targetX: Float,
        targetZ: Float,
        existingPlayers: List<Pair<Float, Float>>
    ): Pair<Float, Float> {
        val radii = listOf(1.55f, 2.25f, 3.0f)
        for (r in radii) {
            for (step in 0 until 8) {
                val angle = (2.0 * PI * step / 8.0).toFloat()
                val candX = targetX + cos(angle) * r
                val candZ = targetZ + sin(angle) * r
                val (safeX, safeZ) = resolveMovement(
                    zone = zone,
                    content = content,
                    placedFurnitureIds = placedFurnitureIds,
                    startX = candX,
                    startZ = candZ,
                    otherPlayers = existingPlayers
                )
                val clearOfAll = existingPlayers.all { (px, pz) ->
                    hypot(safeX - px, safeZ - pz) >= 1.0f
                }
                if (clearOfAll) return safeX to safeZ
            }
        }
        return resolveMovement(
            zone = zone,
            content = content,
            placedFurnitureIds = placedFurnitureIds,
            startX = targetX + 1.6f,
            startZ = targetZ + 0.6f,
            otherPlayers = existingPlayers
        )
    }

    fun clampCameraDistance(
        zone: SpiralZone,
        content: ZoneContent,
        targetX: Float,
        targetZ: Float,
        camDirX: Float,
        camDirZ: Float,
        cosPitch: Float,
        desiredDist: Float,
        minDist: Float = 2.4f
    ): Float {
        var d = minDist
        while (d <= desiredDist) {
            val horiz = d * cosPitch
            val cx = targetX + camDirX * horiz
            val cz = targetZ + camDirZ * horiz
            if (isCameraPointBlocked(zone, content, cx, cz)) {
                return (d - 0.35f).coerceIn(minDist, desiredDist)
            }
            d += 0.35f
        }
        return desiredDist
    }

    private fun isCameraPointBlocked(
        zone: SpiralZone,
        content: ZoneContent,
        cx: Float,
        cz: Float
    ): Boolean {
        val camPad = 0.42f
        if (zone.isPrivateEstate) {
            if (hypot(cx, cz) > 12.2f) return true
            if (cx in (-7.5f - camPad)..(7.5f + camPad) && cz in (-13.1f - camPad)..(-11.2f + camPad)) {
                return true
            }
            for (i in 0 until 8) {
                val ang = (2.0 * PI * i / 8.0).toFloat()
                val px = cos(ang) * 11.6f
                val pz = sin(ang) * 11.6f
                if (hypot(cx - px, cz - pz) < 0.72f + camPad) return true
            }
            return false
        }

        for (b in content.buildings) {
            val halfW = max(b.width * 0.55f, b.width * 0.48f + 0.17f) + camPad
            if (cx in (b.x - halfW)..(b.x + halfW) && cz in (b.z - halfW)..(b.z + halfW + 0.14f)) {
                return true
            }
        }
        val centralRad = when (zone) {
            SpiralZone.WIZARD_COMMONS, SpiralZone.EMBER_FORGE, SpiralZone.GLACIER_SPIRE, SpiralZone.GILDED_DUNES -> 2.65f
            SpiralZone.SUNKEN_SANCTUM, SpiralZone.ASTRAL_NEXUS -> 2.40f
            SpiralZone.CLOCKWORK_FOUNDRY -> 2.20f
            else -> 1.15f
        }
        return hypot(cx, cz) < centralRad + camPad
    }

    private fun resolveCircle(
        px: Float,
        pz: Float,
        pRadius: Float,
        cx: Float,
        cz: Float,
        cRadius: Float
    ): Pair<Float, Float> {
        val dx = px - cx
        val dz = pz - cz
        val minDist = pRadius + cRadius
        val distSq = dx * dx + dz * dz
        if (distSq >= minDist * minDist) return px to pz
        val dist = kotlin.math.sqrt(distSq)
        return if (dist < 0.0001f) {
            cx to (cz + minDist)
        } else {
            val push = minDist / dist
            (cx + dx * push) to (cz + dz * push)
        }
    }

    private fun resolveAabb(
        px: Float,
        pz: Float,
        pRadius: Float,
        minX: Float,
        maxX: Float,
        minZ: Float,
        maxZ: Float
    ): Pair<Float, Float> {
        val closestX = px.coerceIn(minX, maxX)
        val closestZ = pz.coerceIn(minZ, maxZ)
        val dx = px - closestX
        val dz = pz - closestZ
        val distSq = dx * dx + dz * dz

        if (distSq > pRadius * pRadius) return px to pz

        if (distSq > 0.000001f) {
            val dist = kotlin.math.sqrt(distSq)
            val overlap = pRadius - dist
            return (px + (dx / dist) * overlap) to (pz + (dz / dist) * overlap)
        }

        // Center is inside the AABB: push out along nearest face
        val leftPen = px - minX
        val rightPen = maxX - px
        val topPen = pz - minZ
        val botPen = maxZ - pz
        val minPen = minOf(leftPen, rightPen, topPen, botPen)
        return when (minPen) {
            leftPen -> (minX - pRadius) to pz
            rightPen -> (maxX + pRadius) to pz
            topPen -> px to (minZ - pRadius)
            else -> px to (maxZ + pRadius)
        }
    }

    private fun resolveOrientedBox(
        px: Float,
        pz: Float,
        pRadius: Float,
        cx: Float,
        cz: Float,
        halfW: Float,
        halfD: Float,
        yawDeg: Float
    ): Pair<Float, Float> {
        val rad = Math.toRadians(yawDeg.toDouble())
        val cosA = cos(rad).toFloat()
        val sinA = sin(rad).toFloat()
        val rx = px - cx
        val rz = pz - cz
        // Inverse Y-rotation into local box space: localX = rx * cosA - rz * sinA, localZ = rx * sinA + rz * cosA
        val localX = rx * cosA - rz * sinA
        val localZ = rx * sinA + rz * cosA
        val (resLocalX, resLocalZ) = resolveAabb(localX, localZ, pRadius, -halfW, halfW, -halfD, halfD)
        if (resLocalX == localX && resLocalZ == localZ) return px to pz
        // Forward Y-rotation back to world space
        val worldX = cx + (resLocalX * cosA + resLocalZ * sinA)
        val worldZ = cz + (-resLocalX * sinA + resLocalZ * cosA)
        return worldX to worldZ
    }
}
