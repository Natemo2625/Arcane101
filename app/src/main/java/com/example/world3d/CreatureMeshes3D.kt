package com.example.world3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin

/**
 * Custom sculpted 3D meshes for quadruped beasts, dragons, sea serpents, scarabs,
 * owls, skulls, ribcages, tentacles, spectral wisps, feathered/bat wings, and pharaoh crowns.
 */
internal object CreatureMeshes3D {

    private fun gauss(d: Float, sigma: Float): Float = exp(-(d * d) / (2f * sigma * sigma))

    /**
     * Muscular quadruped beast body spanning z in [-1.0 .. +1.0] (+Z = chest/neck, -Z = rump).
     */
    fun createQuadrupedBody(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 24
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat() // 0 = rear rump (-Z), 1 = chest/neck front (+Z)
            val z = -0.95f + u * 1.90f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.06f)
            // Deep ribcage around u=0.68, tucked waist u=0.35, rounded rump u=0.18
            val chestBoost = gauss(u - 0.68f, 0.20f) * 0.34f
            val hipBoost = gauss(u - 0.22f, 0.16f) * 0.22f
            val waistTuck = gauss(u - 0.44f, 0.12f) * 0.08f
            val neckLift = if (u > 0.78f) ((u - 0.78f) / 0.22f) * 0.28f else 0f
            val rx = (0.34f * env + chestBoost * 0.55f + hipBoost * 0.55f - waistTuck * 0.3f).coerceAtLeast(0.06f)
            val ry = (0.36f * env + chestBoost * 0.75f + hipBoost * 0.45f - waistTuck).coerceAtLeast(0.06f)
            val centerY = neckLift - waistTuck * 0.2f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val s = sin(th)
                val spineRidge = if (s > 0.65f) (s - 0.65f) * 0.10f else 0f
                val underBellyTint = if (s < -0.35f) 0.84f else 1.0f
                LoftVertex(cos(th) * rx, centerY + s * ry + spineRidge, z, underBellyTint, underBellyTint, underBellyTint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Articulated animal leg pivoted at hip/shoulder (0, 0, 0) with muscular thigh,
     * angled hock/knee, slender cannon bone, and rounded paw resting at (0, -1, 0).
     */
    fun createAnimalLeg(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 16
        val stacks = 14
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val y = 0.06f - t * 1.06f
            val rad: Float
            val zOff: Float
            val pawScaleZ: Float
            when {
                t < 0.18f -> {
                    val u = t / 0.18f
                    rad = sin(u * PI.toFloat() * 0.5f).coerceAtLeast(0.12f) * 0.92f
                    zOff = 0f; pawScaleZ = 1.05f
                }
                t < 0.52f -> {
                    val u = (t - 0.18f) / 0.34f
                    rad = 0.92f * (1f - u) + 0.52f * u
                    zOff = -u * 0.26f // natural hock bend back
                    pawScaleZ = 1.0f
                }
                t < 0.86f -> {
                    val u = (t - 0.52f) / 0.34f
                    rad = 0.52f - u * 0.12f
                    zOff = -0.26f + u * 0.32f // lower leg angled forward
                    pawScaleZ = 1.0f
                }
                else -> {
                    // Rounded animal paw
                    val u = (t - 0.86f) / 0.14f
                    rad = (0.48f * sin((1f - u * 0.65f) * PI.toFloat() * 0.5f)).coerceAtLeast(0.18f)
                    zOff = 0.16f + u * 0.14f
                    pawScaleZ = 1.45f
                }
            }
            val pawDark = if (t > 0.86f) 0.78f else 1.0f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                LoftVertex(cos(th) * rad * 0.88f, y, zOff + sin(th) * rad * pawScaleZ, pawDark, pawDark, pawDark)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted wolf/hound/fox head (+Z elongated muzzle, dark nose tip, brow ridges,
     * orbital hollows, cheek ruff, and defined lower jaw).
     */
    fun createCanineHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 28
        val stacks = 18
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat() // 0 = back skull (-Z), 1 = nose tip (+Z)
            val z = -0.78f + u * 1.82f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.05f)
            val isSnout = u > 0.54f
            val snoutFactor = if (isSnout) ((u - 0.54f) / 0.46f) else 0f
            val rx = (0.88f * env * (1f - snoutFactor * 0.62f)).coerceAtLeast(0.07f)
            val ry = (0.82f * env * (1f - snoutFactor * 0.56f)).coerceAtLeast(0.06f)
            val centerY = if (isSnout) -snoutFactor * 0.16f else 0.04f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val sx = cos(th)
                val sy = sin(th)
                val cheekRuff = gauss(u - 0.36f, 0.12f) * abs(sx) * 0.18f
                val browRidge = gauss(u - 0.52f, 0.08f) * max(0f, sy) * 0.10f
                val eyeHollow = gauss(u - 0.58f, 0.07f) * gauss(abs(sx) - 0.55f, 0.18f) * gauss(sy - 0.35f, 0.20f) * 0.14f
                val jawSplit = if (isSnout && abs(sy) < 0.15f) 0.06f else 0f
                val isNoseTip = u > 0.90f
                val shade = when {
                    isNoseTip -> 0.25f
                    eyeHollow > 0.04f -> 0.72f
                    sy < -0.45f -> 0.85f
                    else -> 1.0f
                }
                LoftVertex(
                    sx * (rx + cheekRuff - eyeHollow - jawSplit),
                    centerY + sy * (ry + browRidge - eyeHollow * 0.5f),
                    z,
                    shade, shade, shade
                )
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted big-cat / panther / lion head (+Z short broad feline muzzle, cheek ruffs, brow).
     */
    fun createFelineHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 28
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat()
            val z = -0.78f + u * 1.62f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.06f)
            val snoutFactor = if (u > 0.62f) ((u - 0.62f) / 0.38f) else 0f
            val rx = (0.94f * env * (1f - snoutFactor * 0.46f)).coerceAtLeast(0.10f)
            val ry = (0.86f * env * (1f - snoutFactor * 0.42f)).coerceAtLeast(0.08f)
            val centerY = if (isSnout(u)) -snoutFactor * 0.12f else 0.03f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val sx = cos(th); val sy = sin(th)
                val whiskerPad = gauss(u - 0.80f, 0.10f) * abs(sx) * max(0f, -sy + 0.3f) * 0.12f
                val brow = gauss(u - 0.60f, 0.08f) * max(0f, sy) * 0.10f
                val nose = u > 0.92f && sy > -0.2f
                val shade = if (nose) 0.32f else if (sy < -0.5f) 0.86f else 1.0f
                LoftVertex(sx * (rx + whiskerPad), centerY + sy * (ry + brow), z, shade, shade, shade)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    private fun isSnout(u: Float) = u > 0.62f

    /**
     * Fierce dragon / sea-serpent sculpted head (+Z elongated horned snout, brow crests,
     * dorsal cranial horns, nostril bumps, and armored jaw).
     */
    fun createDragonHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 24
        val stacks = 18
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat()
            val z = -0.82f + u * 1.92f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.05f)
            val snoutFactor = if (u > 0.46f) ((u - 0.46f) / 0.54f) else 0f
            val rx = (0.88f * env * (1f - snoutFactor * 0.54f)).coerceAtLeast(0.10f)
            val ry = (0.76f * env * (1f - snoutFactor * 0.48f)).coerceAtLeast(0.08f)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val sx = cos(th); val sy = sin(th)
                // Brow crests above eyes & nostril bumps at snout tip
                val browRidge = gauss(u - 0.46f, 0.09f) * gauss(abs(sx) - 0.55f, 0.22f) * max(0f, sy) * 0.26f
                val nasalHorn = gauss(u - 0.88f, 0.06f) * max(0f, sy) * 0.14f
                val jawAngle = if (sy < -0.35f) -0.06f else 0f
                val scaleDark = if (sy < -0.45f) 0.78f else if (browRidge > 0.08f) 1.05f else 0.96f
                LoftVertex(sx * (rx + browRidge * 0.4f), sy * (ry + jawAngle) + browRidge + nasalHorn, z, scaleDark, scaleDark, scaleDark)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)

        // Swept-back cranial dragon horns integrated directly on the skull
        for (s in listOf(-1f, 1f)) {
            val hornRings = (0..7).map { st ->
                val t = st / 7f
                val hx = s * (0.42f + t * 0.36f)
                val hy = 0.40f + t * 0.58f
                val hz = -0.35f - t * 0.85f
                val hr = (0.20f * (1f - t * 0.85f)).coerceAtLeast(0.025f)
                (0 until 10).map { sl ->
                    val th = (2.0 * PI * sl / 10).toFloat()
                    LoftVertex(hx + cos(th) * hr, hy + sin(th) * hr, hz, 0.74f, 0.70f, 0.65f)
                }
            }
            mb.addLoftRings(hornRings, closeStart = true, closeEnd = true)
        }
        return mb.buildFloatArray()
    }

    /**
     * Continuous one-piece S-coiled Sea Serpent / Wyrm body rising from coiled floor base
     * at y = 0.06 up to neck top (0, 1.56, 0.14), with integrated dorsal spine ridge!
     */
    fun createCoiledSerpentBody(): FloatArray {
        val mb = SmoothMeshBuilder()
        val stacks = 34
        val slices = 20
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)

        val spine = Array(stacks + 1) { st ->
            val t = st / stacks.toFloat() // 0 = tail tip on coil, 1 = neck top
            when {
                t < 0.46f -> {
                    val u = t / 0.46f
                    val ang = u * PI.toFloat() * 1.95f
                    val rCoil = 0.62f * (0.35f + 0.65f * sin(u * PI.toFloat() * 0.72f))
                    floatArrayOf(cos(ang) * rCoil, 0.12f + u * 0.24f, sin(ang) * rCoil)
                }
                else -> {
                    val u = (t - 0.46f) / 0.54f
                    val cx = sin(u * PI.toFloat() * 1.1f) * 0.16f
                    val cy = 0.36f + u * 1.22f
                    val cz = -0.14f + sin(u * PI.toFloat() * 0.9f) * 0.22f + u * 0.28f
                    floatArrayOf(cx, cy, cz)
                }
            }
        }

        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val cur = spine[st]
            val next = spine[(st + 1).coerceAtMost(stacks)]
            val prev = spine[(st - 1).coerceAtLeast(0)]
            var tx = next[0] - prev[0]
            var ty = next[1] - prev[1]
            var tz = next[2] - prev[2]
            val tLen = kotlin.math.sqrt(tx * tx + ty * ty + tz * tz).coerceAtLeast(0.001f)
            tx /= tLen; ty /= tLen; tz /= tLen

            // Stable frame perpendicular to tangent
            var ux = 0f; var uy = 1f; var uz = 0f
            if (abs(ty) > 0.90f) { ux = 0f; uy = 0f; uz = 1f }
            // side = tangent x up
            var sx = ty * uz - tz * uy
            var sy = tz * ux - tx * uz
            var sz = tx * uy - ty * ux
            val sLen = kotlin.math.sqrt(sx * sx + sy * sy + sz * sz).coerceAtLeast(0.001f)
            sx /= sLen; sy /= sLen; sz /= sLen
            // binormal = side x tangent
            val bx = sy * tz - sz * ty
            val by = sz * tx - sx * tz
            val bz = sx * ty - sy * tx

            val thick = when {
                t < 0.15f -> 0.05f + (t / 0.15f) * 0.14f
                t < 0.55f -> 0.19f + sin(((t - 0.15f) / 0.40f) * PI.toFloat()) * 0.05f
                else -> 0.20f * (1f - (t - 0.55f) * 0.38f)
            }
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val c = cos(th); val s = sin(th)
                // Dorsal fin ridge along top/back (s > 0.6)
                val finSpikes = if (s > 0.68f && t > 0.22f) (s - 0.68f) * (0.28f + 0.14f * abs(sin(t * 28f))) else 0f
                val rMod = thick + finSpikes
                val bellyShade = if (s < -0.35f) 0.78f else if (finSpikes > 0.02f) 1.06f else 0.94f
                LoftVertex(
                    cur[0] + (sx * c + bx * s) * rMod,
                    cur[1] + (sy * c + by * s) * rMod,
                    cur[2] + (sz * c + bz * s) * rMod,
                    bellyShade, bellyShade, bellyShade
                )
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Smoothly tapering curling Kraken / Squid tentacle (pivoted at base (0,0,0),
     * curling outward & upward at tip along -Y / +Z).
     */
    fun createCurvedTentacle(): FloatArray {
        val mb = SmoothMeshBuilder()
        val stacks = 14
        val slices = 12
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val cy = -t * 0.85f + sin(t * PI.toFloat()) * 0.08f
            val cz = t * t * 0.52f + sin(t * PI.toFloat() * 1.4f) * 0.10f
            val r = (0.20f * (1f - t * 0.84f)).coerceAtLeast(0.024f)
            val suckerShade = 0.86f + 0.14f * (1f - t)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val c = cos(th); val s = sin(th)
                val suckerBump = if (s > 0.5f && st in 2..11 && st % 2 == 0) 0.03f else 0f
                LoftVertex(c * r, cy + s * (r + suckerBump), cz + s * r * 0.35f, suckerShade, suckerShade, suckerShade)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Armored Scarab Beetle Carapace (domed pronotum shield + split wing-case elytra + horn crest).
     */
    fun createScarabCarapace(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 26
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat() // 0 = rear abdomen, 1 = front pronotum collar
            val y = -0.60f + u * 1.20f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.06f)
            val seamCrease = gauss(u - 0.66f, 0.04f) * 0.12f
            val rx = (0.94f * env - seamCrease * 0.3f).coerceAtLeast(0.08f)
            val rz = (0.64f * env - seamCrease * 0.25f).coerceAtLeast(0.06f)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val sx = sin(th)
                val backZ = cos(th) // -Z is back carapace ridge, +Z is chest front
                val elytraSplit = if (u < 0.64f && backZ < -0.5f) gauss(sx, 0.08f) * 0.08f else 0f
                val ridgeTint = when {
                    u in 0.62f..0.70f -> 1.05f
                    elytraSplit > 0.03f -> 0.55f
                    backZ < 0f -> 0.96f
                    else -> 0.80f
                }
                LoftVertex(sx * rx, y, backZ * rz + (if (backZ < 0f) elytraSplit else 0f), ridgeTint, ridgeTint, ridgeTint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted human/lich anatomical Skull with hollow eye sockets, nasal cavity,
     * cheekbones, maxilla teeth ridge, and tapered jaw mandible.
     */
    fun createAnatomicalSkull(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 32
        val stacks = 20
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val phi = (PI * st / stacks).toFloat()
            val y = cos(phi)
            val baseR = sin(phi).coerceAtLeast(0.03f)
            val lower = ((-y).coerceIn(0f, 1f))
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val jawNarrow = 1f - lower * 0.36f
                val zygoma = if (front > 0.2f) gauss(y - (-0.06f), 0.14f) * gauss(abs(side) - 0.62f, 0.22f) * 0.14f else 0f
                val eyeSocket = if (front > 0.45f) gauss(y - 0.08f, 0.14f) * gauss(abs(side) - 0.34f, 0.15f) * 0.24f else 0f
                val nasalHole = if (front > 0.65f) gauss(y - (-0.15f), 0.10f) * gauss(side, 0.10f) * 0.18f else 0f
                val teethRidge = if (front > 0.55f && y in -0.52f..-0.30f) sin(side * 22f) * 0.025f else 0f
                val shade = (1f - (eyeSocket + nasalHole) * 2.2f).coerceIn(0.28f, 1.0f)
                LoftVertex(
                    side * baseR * 0.90f * jawNarrow + side * zygoma,
                    y * 0.98f,
                    front * baseR * (1.05f - lower * 0.12f) - eyeSocket - nasalHole + teethRidge,
                    shade, shade * 0.98f, shade * 0.94f
                )
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Anatomical Ribcage + Spine + Sternum + Pelvis spanning y in [-0.5 .. +0.5].
     */
    fun createSkeletonRibcage(): FloatArray {
        val mb = SmoothMeshBuilder()
        // Central spinal column
        val spineRings = (0..10).map { st ->
            val t = st / 10f
            val y = 0.50f - t * 1.00f
            val zOff = -0.32f - sin(t * PI.toFloat()) * 0.14f
            val r = 0.14f + sin(t * 24f) * 0.02f
            (0 until 10).map { sl ->
                val th = (2.0 * PI * sl / 10).toFloat()
                LoftVertex(cos(th) * r, y, zOff + sin(th) * r, 0.88f, 0.86f, 0.80f)
            }
        }
        mb.addLoftRings(spineRings, closeStart = true, closeEnd = true)

        // Sternum breastbone in front (+Z)
        val sternum = (0..6).map { st ->
            val t = st / 6f
            val y = 0.44f - t * 0.52f
            val r = 0.10f * (1f - t * 0.25f)
            (0 until 10).map { sl ->
                val th = (2.0 * PI * sl / 10).toFloat()
                LoftVertex(cos(th) * r * 1.2f, y, 0.46f + sin(th) * r * 0.6f, 0.96f, 0.94f, 0.88f)
            }
        }
        mb.addLoftRings(sternum, closeStart = true, closeEnd = true)

        // 4 Pairs of curved ribs wrapping from spine to sternum
        for (pair in 0 until 4) {
            val baseY = 0.40f - pair * 0.14f
            val ribScale = 0.85f + sin((pair / 3f) * PI.toFloat()) * 0.25f
            for (side in listOf(-1f, 1f)) {
                val ribRings = (0..8).map { st ->
                    val u = st / 8f
                    val ang = u * PI.toFloat() * 0.88f
                    val rx = side * sin(ang) * 0.78f * ribScale
                    val ry = baseY - sin(u * PI.toFloat() * 0.55f) * 0.08f
                    val rz = -0.34f + (1f - cos(ang)) * 0.42f
                    val rr = 0.055f
                    (0 until 8).map { sl ->
                        val th = (2.0 * PI * sl / 8).toFloat()
                        LoftVertex(rx + cos(th) * rr * 0.7f, ry + sin(th) * rr, rz + cos(th) * rr * 0.7f, 0.94f, 0.92f, 0.86f)
                    }
                }
                mb.addLoftRings(ribRings, closeStart = true, closeEnd = true)
            }
        }
        return mb.buildFloatArray()
    }

    /**
     * Multi-layered arched Feathered Wing spanning x from 0.0 (shoulder) to +1.0 (wingtip).
     */
    fun createFeatheredWing(): FloatArray {
        val mb = SmoothMeshBuilder()
        val numFeathers = 10
        for (i in 0 until numFeathers) {
            val u0 = i / numFeathers.toFloat()
            val u1 = (i + 1) / numFeathers.toFloat()
            val x0 = u0
            val x1 = u1
            val topY0 = 0.24f * sin(u0 * PI.toFloat() * 0.85f) + 0.14f * (1f - u0)
            val topY1 = 0.24f * sin(u1 * PI.toFloat() * 0.85f) + 0.14f * (1f - u1)
            val tipDrop = if (i % 2 == 0) 0.06f else 0f
            val botY0 = -0.58f * (1f - u0 * 0.52f) - tipDrop
            val botY1 = -0.58f * (1f - u1 * 0.52f) + tipDrop
            val zBow0 = -0.14f * sin(u0 * PI.toFloat())
            val zBow1 = -0.14f * sin(u1 * PI.toFloat())
            val thick = 0.026f * (1f - u0 * 0.45f)
            val shade = 0.84f + 0.16f * u0

            mb.addFacetedQuad(x0, topY0, zBow0 + thick, x0, botY0, zBow0 + thick, x1, botY1, zBow1 + thick, x1, topY1, zBow1 + thick, shade, shade, shade)
            mb.addFacetedQuad(x1, topY1, zBow1 - thick, x1, botY1, zBow1 - thick, x0, botY0, zBow0 - thick, x0, topY0, zBow0 - thick, shade * 0.88f, shade * 0.88f, shade * 0.88f)
            mb.addFacetedQuad(x0, topY0, zBow0 - thick, x0, topY0, zBow0 + thick, x1, topY1, zBow1 + thick, x1, topY1, zBow1 - thick, 1.0f, 1.0f, 1.0f)
        }
        return mb.buildFloatArray()
    }

    /**
     * Scalloped Dragon / Bat membrane Wing spanning x from 0.0 (shoulder) to +1.0 (tip)
     * with arched wing-arm bone and scalloped web panels.
     */
    fun createDragonMembraneWing(): FloatArray {
        val mb = SmoothMeshBuilder()
        // Sculpted upper wing-arm bone
        val boneRings = (0..8).map { st ->
            val u = st / 8f
            val bx = u
            val by = if (u < 0.42f) 0.12f + (u / 0.42f) * 0.28f else 0.40f - ((u - 0.42f) / 0.58f) * 0.34f
            val bz = -0.10f * sin(u * PI.toFloat())
            val br = 0.055f * (1f - u * 0.65f)
            (0 until 8).map { sl ->
                val th = (2.0 * PI * sl / 8).toFloat()
                LoftVertex(bx, by + cos(th) * br, bz + sin(th) * br, 0.72f, 0.70f, 0.74f)
            }
        }
        mb.addLoftRings(boneRings, closeStart = true, closeEnd = true)

        val segs = 9
        for (i in 0 until segs) {
            val u0 = i / segs.toFloat()
            val u1 = (i + 1) / segs.toFloat()
            fun armY(u: Float) = if (u < 0.42f) 0.12f + (u / 0.42f) * 0.28f else 0.40f - ((u - 0.42f) / 0.58f) * 0.34f
            fun scallopY(u: Float): Float {
                val arc = abs(sin(u * PI.toFloat() * 3f)) * 0.18f
                return -0.54f * (1f - u * 0.45f) + arc
            }
            val z0 = -0.10f * sin(u0 * PI.toFloat())
            val z1 = -0.10f * sin(u1 * PI.toFloat())
            val thick = 0.018f
            mb.addFacetedQuad(u0, armY(u0), z0 + thick, u0, scallopY(u0), z0 + thick, u1, scallopY(u1), z1 + thick, u1, armY(u1), z1 + thick, 0.94f, 0.92f, 0.98f)
            mb.addFacetedQuad(u1, armY(u1), z1 - thick, u1, scallopY(u1), z1 - thick, u0, scallopY(u0), z0 - thick, u0, armY(u0), z0 - thick, 0.82f, 0.80f, 0.88f)
        }
        return mb.buildFloatArray()
    }

    /**
     * Plump avian body for Phoenix, Owl, and birds (z: -0.8..0.7, y: -0.5..0.5).
     */
    fun createBirdBody(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 22
        val stacks = 14
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat() // 0 = top neck/chest, 1 = lower tail base
            val y = 0.55f - u * 1.05f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.08f)
            val rx = (0.78f * env).coerceAtLeast(0.08f)
            val rz = (0.72f * env).coerceAtLeast(0.08f)
            val zShift = -u * 0.22f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = sin(th)
                val breastShade = if (front > 0.35f) 1.04f else 0.90f
                LoftVertex(cos(th) * rx, y, zShift + front * rz, breastShade, breastShade, breastShade)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted Owl Head with round facial discs, hooked curved beak on front (+Z),
     * and signature upright feathered ear-tufts (plumicorns).
     */
    fun createOwlHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 26
        val stacks = 14
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val phi = (PI * st / stacks).toFloat()
            val y = cos(phi) * 0.88f
            val r = sin(phi).coerceAtLeast(0.05f)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                // Slight twin circular owl facial-disc flattening in front
                val discFlat = if (front > 0.65f) 0.12f else 0f
                val beakTip = if (front > 0.85f && y in -0.28f..0.05f) gauss(side, 0.14f) * 0.30f else 0f
                val discTint = if (front > 0.65f && abs(y) < 0.55f) 0.86f else 1.0f
                LoftVertex(side * r * 1.05f, y, front * (r * 0.92f - discFlat) + beakTip, discTint, discTint, discTint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)

        // Two angled owl ear-tufts (plumicorns)
        for (s in listOf(-1f, 1f)) {
            val tuft = (0..5).map { st ->
                val u = st / 5f
                val tx = s * (0.48f + u * 0.36f)
                val ty = 0.66f + u * 0.52f
                val tz = 0.12f - u * 0.18f
                val tr = (0.18f * (1f - u * 0.82f)).coerceAtLeast(0.025f)
                (0 until 8).map { sl ->
                    val th = (2.0 * PI * sl / 8).toFloat()
                    LoftVertex(tx + cos(th) * tr, ty, tz + sin(th) * tr, 0.82f, 0.82f, 0.82f)
                }
            }
            mb.addLoftRings(tuft, closeStart = true, closeEnd = true)
        }
        return mb.buildFloatArray()
    }

    /**
     * Swirling multi-ribbed Ghost / Elemental Vortex tail tapering from wide upper mantle (y=1.0)
     * down to a spiraled wisp point (y=0.0).
     */
    fun createVortexWisp(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 24
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat() // 0 = top mantle, 1 = tail tip
            val y = 1.0f - t
            val rBase = (0.72f * (1f - t * 0.94f)).coerceAtLeast(0.03f)
            val spiralX = sin(t * 4.5f) * 0.16f * t
            val spiralZ = cos(t * 4.5f) * 0.16f * t
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val flute = 1f + sin(th * 5f + t * 7f) * 0.14f
                val shade = 0.72f + 0.28f * (1f - t)
                LoftVertex(spiralX + cos(th) * rBase * flute, y, spiralZ + sin(th) * rBase * flute, shade, shade, shade)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Expressive Imp / Goblin head with pointed brow, mischievous nose, grin, and integrated chin.
     */
    fun createImpGoblinHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 26
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val phi = (PI * st / stacks).toFloat()
            val y = cos(phi) * 0.92f
            val r = sin(phi).coerceAtLeast(0.04f)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val brow = if (front > 0.45f) gauss(y - 0.22f, 0.10f) * 0.14f else 0f
                val nose = if (front > 0.65f) gauss(side, 0.14f) * gauss(y - (-0.02f), 0.12f) * 0.34f else 0f
                val grin = if (front > 0.55f) gauss(y - (-0.36f), 0.05f) * gauss(side, 0.42f) * 0.06f else 0f
                val shade = if (grin > 0.03f) 0.42f else 1.0f
                LoftVertex(side * r * 1.02f, y, front * r * 0.94f + brow + nose - grin, shade, shade, shade)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Royal Egyptian Pharaoh Nemes headdress framing head and draping down onto chest shoulders.
     */
    fun createPharaohNemes(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 28

        // Part A: Full golden striped crown + forehead brow cap above the eyes
        val capStacks = 6
        val capRings = ArrayList<List<LoftVertex>>(capStacks + 1)
        for (st in 0..capStacks) {
            val u = st / capStacks.toFloat() // 0 = crown apex -> 1 = forehead brow band
            val y = 1.18f - u * 0.56f
            val widthX = 0.24f + sin(u * PI.toFloat() * 0.5f) * 0.76f
            val depthZ = 0.26f + sin(u * PI.toFloat() * 0.5f) * 0.78f
            val stripeTint = if (st % 2 == 0) 1.0f else 0.45f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                LoftVertex(side * widthX, y, front * depthZ - 0.04f, stripeTint, stripeTint, if (st % 2 == 0) 1.0f else 0.78f)
            }
            capRings.add(row)
        }
        mb.addLoftRings(capRings, closeStart = true, closeEnd = false)

        // Part B: Thick flared cheek & chest lappets open in front of face
        val lappetStacks = 9
        val arcCols = 16
        val lappetRings = ArrayList<List<LoftVertex>>(lappetStacks + 1)
        for (st in 0..lappetStacks) {
            val u = st / lappetStacks.toFloat() // 0 = temple band -> 1 = wide flared chest lappets
            val y = 0.66f - u * 1.82f
            val widthX = 0.98f + sin(u * PI.toFloat() * 0.65f) * 0.54f
            val depthZ = 0.96f - u * 0.22f
            val openHalfAngle = (0.34f * PI.toFloat())
            val stripeTint = if (st % 2 == 0) 1.0f else 0.48f
            val cb = if (st % 2 == 0) 1.0f else 0.78f
            val row = ArrayList<LoftVertex>(arcCols * 2)
            for (c in 0 until arcCols) {
                val frac = c / (arcCols - 1f)
                val th = openHalfAngle + frac * (2f * PI.toFloat() - 2f * openHalfAngle)
                row.add(LoftVertex(sin(th) * widthX, y, cos(th) * depthZ - 0.04f, stripeTint, stripeTint, cb))
            }
            for (c in arcCols - 1 downTo 0) {
                val frac = c / (arcCols - 1f)
                val th = openHalfAngle + frac * (2f * PI.toFloat() - 2f * openHalfAngle)
                row.add(LoftVertex(sin(th) * (widthX - 0.11f), y, cos(th) * (depthZ - 0.10f) - 0.04f, 0.72f, 0.68f, 0.56f))
            }
            lappetRings.add(row)
        }
        mb.addLoftRings(lappetRings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }
}
