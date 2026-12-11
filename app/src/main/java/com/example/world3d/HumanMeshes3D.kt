package com.example.world3d

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Continuous sculpted organic human anatomy, hair, clothing, and headgear meshes.
 * Designed so limbs share exact joint-socket radii at pivots and faces integrate
 * nose, lips, eye sockets, jawline, ears, and neck in a single unbroken surface.
 */
internal object HumanMeshes3D {

    private fun gauss(d: Float, sigma: Float): Float = exp(-(d * d) / (2f * sigma * sigma))

    /**
     * Single continuous human head + integrated neck + cheekbones + brow + orbital sockets
     * + sculpted nose bridge & nostrils + sculpted upper/lower lips + chin/jawline + ears.
     * Cranium spans roughly y in [-0.95..1.0], neck extends seamlessly down to y = -1.72.
     */
    fun createNaturalHumanHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 36
        val stacks = 26
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)

        for (st in 0..stacks) {
            val v = st / stacks.toFloat() // 0 = crown top, 1 = neck base
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th) // +Z is face forward
                val side = sin(th)  // +/-X is left/right

                if (v <= 0.78f) {
                    val hv = v / 0.78f // 0 crown .. 1 chin/jaw bottom
                    val phi = (hv * PI).toFloat()
                    var y = cos(phi) * 0.96f
                    val baseR = sin(phi).coerceAtLeast(0.025f)

                    // Natural skull elongation front-to-back & narrow jaw taper
                    val lowerMask = ((-y).coerceIn(0f, 1f))
                    val jawTaper = 1f - lowerMask * 0.28f
                    var rx = baseR * 0.90f * jawTaper
                    var rz = baseR * (1.02f - lowerMask * 0.14f)

                    // Cheekbones & temples
                    val cheek = gauss(y - (-0.06f), 0.22f) * gauss(abs(side) - 0.56f, 0.25f) * max(0f, front) * 0.085f
                    // Brow ridge
                    val brow = gauss(y - 0.24f, 0.10f) * max(0f, front - 0.35f) * 0.10f
                    // Subtle orbital eye socket hollows (so flush almond eyes nestle inside!)
                    val eyeYDist = y - 0.10f
                    val eyeXDist = abs(side) - 0.34f
                    val socketHollow = if (front > 0.45f) {
                        gauss(eyeYDist, 0.11f) * gauss(eyeXDist, 0.15f) * (front - 0.45f) * 0.14f
                    } else 0f
                    // Sculpted integrated nose bridge + tip + nostril wings
                    val noseBridge = if (front > 0.5f) {
                        gauss(side, 0.12f) * gauss(y - 0.03f, 0.18f) * ((y + 0.18f).coerceIn(0f, 0.36f) / 0.36f) * 0.19f
                    } else 0f
                    val noseTip = if (front > 0.5f) {
                        gauss(side, 0.11f) * gauss(y - (-0.12f), 0.065f) * 0.13f
                    } else 0f
                    val nostrils = if (front > 0.5f) {
                        gauss(abs(side) - 0.10f, 0.055f) * gauss(y - (-0.15f), 0.045f) * 0.06f
                    } else 0f
                    // Sculpted mouth & subtle Cupid's bow lips
                    val upperLip = if (front > 0.5f) {
                        gauss(side, 0.21f) * gauss(y - (-0.33f), 0.036f) * 0.065f
                    } else 0f
                    val lipCrease = if (front > 0.5f) {
                        gauss(side, 0.19f) * gauss(y - (-0.38f), 0.022f) * 0.040f
                    } else 0f
                    val lowerLip = if (front > 0.5f) {
                        gauss(side, 0.17f) * gauss(y - (-0.43f), 0.038f) * 0.060f
                    } else 0f
                    // Defined chin
                    val chinBump = if (front > 0.25f) {
                        gauss(side, 0.24f) * gauss(y - (-0.68f), 0.16f) * front * 0.11f
                    } else 0f
                    // Integrated natural ears sculpted cleanly into the skull sides
                    val earRidge = gauss(abs(side) - 0.96f, 0.12f) * gauss(front - (-0.06f), 0.16f) * gauss(y - (-0.02f), 0.19f) * 0.15f

                    val x = side * rx + side * (cheek + earRidge)
                    val z = front * rz + brow - socketHollow + noseBridge + noseTip + nostrils + upperLip - lipCrease + lowerLip + chinBump
                    if (hv > 0.86f) {
                        // Gently transition under-chin into neck cylinder so there's no folded lip
                        val blend = ((hv - 0.86f) / 0.14f).coerceIn(0f, 1f)
                        y = y * (1f - blend * 0.18f)
                    }

                    // Natural anatomical vertex shading (subtle lip tint, cheek warmth, orbital shadow)
                    val lipMask = (gauss(y - (-0.33f), 0.045f) + gauss(y - (-0.43f), 0.045f)).coerceAtMost(1f) *
                        gauss(side, 0.19f) * max(0f, front - 0.45f)
                    val socketShade = (socketHollow * 1.4f + lipCrease * 1.8f).coerceIn(0f, 0.24f)
                    val cr = (1f - socketShade * 0.45f + cheek * 0.35f).coerceIn(0.75f, 1.04f)
                    val cg = (1f - lipMask * 0.24f - socketShade * 0.65f).coerceIn(0.62f, 1.0f)
                    val cb = (1f - lipMask * 0.24f - socketShade * 0.60f).coerceIn(0.62f, 1.0f)
                    row.add(LoftVertex(x, y, z, cr, cg, cb))
                } else {
                    // Seamless neck flowing down into torso collar (y from -0.82 down to -1.70)
                    val nv = (v - 0.78f) / 0.22f
                    val y = -0.82f - nv * 0.88f
                    val neckR = 0.40f + nv * nv * 0.12f
                    val cr = 0.95f - (1f - nv) * 0.05f
                    val cg = 0.93f - (1f - nv) * 0.06f
                    val cb = 0.92f - (1f - nv) * 0.06f
                    row.add(LoftVertex(side * neckR, y, front * (neckR * 0.95f) - 0.08f, cr, cg, cb))
                }
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted feminine head + slender neck + softer brow + higher cheekbones + fuller lips + tapered jawline.
     */
    fun createFemaleHumanHead(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 36
        val stacks = 26
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)

        for (st in 0..stacks) {
            val v = st / stacks.toFloat()
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)

                if (v <= 0.78f) {
                    val hv = v / 0.78f
                    val phi = (hv * PI).toFloat()
                    var y = cos(phi) * 0.96f
                    val baseR = sin(phi).coerceAtLeast(0.025f)

                    val lowerMask = (-y).coerceIn(0f, 1f)
                    val jawTaper = 1f - lowerMask * 0.36f
                    val rx = baseR * 0.87f * jawTaper
                    val rz = baseR * (1.00f - lowerMask * 0.16f)

                    val cheek = gauss(y - (-0.03f), 0.20f) * gauss(abs(side) - 0.54f, 0.24f) * max(0f, front) * 0.105f
                    val brow = gauss(y - 0.25f, 0.09f) * max(0f, front - 0.38f) * 0.055f
                    val socketHollow = if (front > 0.45f) {
                        gauss(y - 0.10f, 0.11f) * gauss(abs(side) - 0.34f, 0.15f) * (front - 0.45f) * 0.13f
                    } else 0f
                    val noseBridge = if (front > 0.5f) {
                        gauss(side, 0.10f) * gauss(y - 0.03f, 0.17f) * ((y + 0.18f).coerceIn(0f, 0.36f) / 0.36f) * 0.16f
                    } else 0f
                    val noseTip = if (front > 0.5f) {
                        gauss(side, 0.095f) * gauss(y - (-0.11f), 0.06f) * 0.115f
                    } else 0f
                    val nostrils = if (front > 0.5f) {
                        gauss(abs(side) - 0.085f, 0.05f) * gauss(y - (-0.14f), 0.04f) * 0.048f
                    } else 0f
                    val upperLip = if (front > 0.5f) {
                        gauss(side, 0.20f) * gauss(y - (-0.33f), 0.036f) * 0.075f
                    } else 0f
                    val lipCrease = if (front > 0.5f) {
                        gauss(side, 0.18f) * gauss(y - (-0.38f), 0.020f) * 0.042f
                    } else 0f
                    val lowerLip = if (front > 0.5f) {
                        gauss(side, 0.17f) * gauss(y - (-0.43f), 0.040f) * 0.075f
                    } else 0f
                    val chinBump = if (front > 0.25f) {
                        gauss(side, 0.19f) * gauss(y - (-0.68f), 0.15f) * front * 0.085f
                    } else 0f
                    val earRidge = gauss(abs(side) - 0.94f, 0.11f) * gauss(front - (-0.06f), 0.15f) * gauss(y - (-0.02f), 0.18f) * 0.13f

                    val x = side * rx + side * (cheek + earRidge)
                    val z = front * rz + brow - socketHollow + noseBridge + noseTip + nostrils + upperLip - lipCrease + lowerLip + chinBump
                    if (hv > 0.86f) {
                        val blend = ((hv - 0.86f) / 0.14f).coerceIn(0f, 1f)
                        y *= (1f - blend * 0.18f)
                    }

                    val lipMask = (gauss(y - (-0.33f), 0.048f) + gauss(y - (-0.43f), 0.048f)).coerceAtMost(1f) *
                        gauss(side, 0.19f) * max(0f, front - 0.45f)
                    val cheekFlush = cheek * 4.5f
                    val socketShade = (socketHollow * 1.3f + lipCrease * 1.6f).coerceIn(0f, 0.20f)
                    val cr = (1f - socketShade * 0.40f + cheekFlush * 0.05f).coerceIn(0.78f, 1.05f)
                    val cg = (1f - lipMask * 0.30f - socketShade * 0.60f).coerceIn(0.60f, 1.0f)
                    val cb = (1f - lipMask * 0.26f - socketShade * 0.56f).coerceIn(0.60f, 1.0f)
                    row.add(LoftVertex(x, y, z, cr, cg, cb))
                } else {
                    val nv = (v - 0.78f) / 0.22f
                    val y = -0.82f - nv * 0.88f
                    val neckR = 0.35f + nv * nv * 0.10f
                    val cr = 0.96f - (1f - nv) * 0.04f
                    val cg = 0.94f - (1f - nv) * 0.05f
                    val cb = 0.93f - (1f - nv) * 0.05f
                    row.add(LoftVertex(side * neckR, y, front * (neckR * 0.94f) - 0.08f, cr, cg, cb))
                }
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Flush almond-shaped eye plate seated cleanly inside the head's orbital socket.
     * Local front (+Z) curves gently with sclera white + darker upper lash shadow rim.
     */
    fun createAlmondEyeMesh(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 18
        val rings = ArrayList<List<LoftVertex>>(5)
        for (st in 0..4) {
            val f = st / 4f // 0 back edge .. 1 cornea peak
            val r = cos(f * PI.toFloat() * 0.5f).coerceAtLeast(0.05f)
            val z = sin(f * PI.toFloat() * 0.5f) * 0.45f
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val c = cos(th)
                val s = sin(th)
                // Almond tapering at outer corners
                val almondY = s * r * (0.65f + 0.35f * (1f - abs(c)))
                val x = c * r
                val upperRimShade = if (s > 0.35f && f < 0.45f) 0.55f else 1.0f
                row.add(LoftVertex(x, almondY, z, upperRimShade, upperRimShade, upperRimShade))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = false, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Smooth upper arm pivoted at shoulder center (0, 0, 0), tapering continuously down
     * to the elbow center (0, -1, 0) with exact elbow radius 0.72f for seamless bending.
     */
    fun createHumanUpperArm(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 22
        val stacks = 14
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val y: Float
            val rad: Float
            when {
                t < 0.20f -> {
                    val u = t / 0.20f
                    val phi = u * PI.toFloat() * 0.5f
                    y = cos(phi) * 0.14f
                    rad = sin(phi).coerceAtLeast(0.03f) * 1.02f
                }
                t <= 0.86f -> {
                    val u = (t - 0.20f) / 0.66f
                    y = -u * 0.94f
                    val bicep = sin(u * PI.toFloat()) * 0.08f
                    rad = 1.02f * (1f - u) + 0.72f * u + bicep
                }
                else -> {
                    val u = (t - 0.86f) / 0.14f
                    val phi = PI.toFloat() * 0.5f + u * PI.toFloat() * 0.5f
                    y = -0.94f + cos(phi) * 0.11f
                    rad = sin(phi).coerceAtLeast(0.03f) * 0.72f
                }
            }
            val shade = 0.95f + 0.05f * (1f - t)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                LoftVertex(cos(th) * rad, y, sin(th) * rad * 0.95f, shade, shade, shade)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Continuous forearm + integrated folded sleeve cuff pivoted at elbow center (0, 0, 0)
     * with matching elbow socket radius 0.72f, ending at wrist center (0, -1, 0).
     */
    fun createHumanForearmSleeve(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 22
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val y: Float
            val rad: Float
            var tint = 1f
            when {
                t < 0.16f -> {
                    val u = t / 0.16f
                    val phi = u * PI.toFloat() * 0.5f
                    y = cos(phi) * 0.11f
                    rad = sin(phi).coerceAtLeast(0.03f) * 0.72f
                }
                t < 0.68f -> {
                    val u = (t - 0.16f) / 0.52f
                    y = -u * 0.72f
                    rad = 0.72f + sin(u * PI.toFloat()) * 0.12f - u * 0.08f
                }
                t < 0.88f -> {
                    // Integrated flared gauntlet/sleeve cuff
                    val u = (t - 0.68f) / 0.20f
                    y = -0.72f - u * 0.24f
                    rad = 0.86f - u * 0.10f
                    tint = 0.86f // subtle cuff shading contrast
                }
                else -> {
                    val u = (t - 0.88f) / 0.12f
                    val phi = PI.toFloat() * 0.5f + u * PI.toFloat() * 0.5f
                    y = -0.96f + cos(phi) * 0.07f
                    rad = sin(phi).coerceAtLeast(0.03f) * 0.60f
                    tint = 0.82f
                }
            }
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                LoftVertex(cos(th) * rad, y, sin(th) * rad * 0.94f, tint, tint, tint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted human hand (wrist -> palm -> curved fingers + opposable thumb).
     * Wrist socket centered at (0, 0, 0); fingers curve downward to y = -1.0.
     */
    fun createSculptedHand(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 18
        val palmStacks = 8
        val rings = ArrayList<List<LoftVertex>>(palmStacks + 1)
        for (st in 0..palmStacks) {
            val t = st / palmStacks.toFloat()
            val y = 0.04f - t * 0.60f
            val rx = if (t < 0.7f) 0.52f + t * 0.42f else 0.82f - (t - 0.7f) * 0.4f
            val rz = 0.44f - t * 0.08f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                LoftVertex(cos(th) * rx, y, sin(th) * rz)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)

        // 4 natural grouped curved fingers tapering cleanly from knuckles
        for (f in 0 until 4) {
            val fx = -0.52f + f * 0.34f
            val fLen = when (f) {
                1, 2 -> 0.48f
                0 -> 0.42f
                else -> 0.36f
            }
            val fRings = ArrayList<List<LoftVertex>>(6)
            for (st in 0..5) {
                val u = st / 5f
                val fy = -0.50f - u * fLen
                val fz = sin(u * PI.toFloat() * 0.5f) * 0.14f
                val fr = (0.17f * (1f - u * 0.42f)).coerceAtLeast(0.04f)
                val row = (0 until 10).map { sl ->
                    val th = (2.0 * PI * sl / 10).toFloat()
                    LoftVertex(fx + cos(th) * fr, fy, fz + sin(th) * fr * 0.9f, 0.97f, 0.95f, 0.94f)
                }
                fRings.add(row)
            }
            mb.addLoftRings(fRings, closeStart = true, closeEnd = true)
        }

        // Opposable thumb on the +Z/+X inner side
        val thumbRings = ArrayList<List<LoftVertex>>(5)
        for (st in 0..4) {
            val u = st / 4f
            val tx = -0.62f - u * 0.24f
            val ty = -0.20f - u * 0.36f
            val tz = 0.20f + u * 0.26f
            val tr = 0.19f * (1f - u * 0.40f)
            val row = (0 until 10).map { sl ->
                val th = (2.0 * PI * sl / 10).toFloat()
                LoftVertex(tx + cos(th) * tr, ty, tz + sin(th) * tr, 0.97f, 0.95f, 0.94f)
            }
            thumbRings.add(row)
        }
        mb.addLoftRings(thumbRings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted human thigh pivoted at hip (0, 0, 0), ending smoothly at knee (0, -1, 0)
     * with exact knee cap radius 0.78f.
     */
    fun createHumanThigh(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 22
        val stacks = 14
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val y: Float
            val rad: Float
            when {
                t < 0.18f -> {
                    val u = t / 0.18f
                    val phi = u * PI.toFloat() * 0.5f
                    y = cos(phi) * 0.14f
                    rad = sin(phi).coerceAtLeast(0.03f) * 1.04f
                }
                t <= 0.88f -> {
                    val u = (t - 0.18f) / 0.70f
                    y = -u * 0.96f
                    val quad = sin(u * PI.toFloat()) * 0.08f
                    rad = 1.04f * (1f - u) + 0.78f * u + quad
                }
                else -> {
                    val u = (t - 0.88f) / 0.12f
                    val phi = PI.toFloat() * 0.5f + u * PI.toFloat() * 0.5f
                    y = -0.96f + cos(phi) * 0.11f
                    rad = sin(phi).coerceAtLeast(0.03f) * 0.78f
                }
            }
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                LoftVertex(cos(th) * rad * 0.96f, y, sin(th) * rad)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted shin + knee cap + integrated turned-down leather boot cuff.
     * Pivots cleanly at knee (0, 0, 0) with matching radius 0.78f, ending at ankle (0, -1, 0).
     */
    fun createHumanShinBoot(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 22
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val y: Float
            val rad: Float
            var cr = 1f; var cg = 1f; var cb = 1f
            when {
                t < 0.16f -> {
                    val u = t / 0.16f
                    val phi = u * PI.toFloat() * 0.5f
                    y = cos(phi) * 0.12f
                    rad = sin(phi).coerceAtLeast(0.03f) * 0.78f
                    cr = 0.88f; cg = 0.86f; cb = 0.86f // knee shading
                }
                t < 0.42f -> {
                    val u = (t - 0.16f) / 0.26f
                    y = -u * 0.30f
                    rad = 0.78f + sin(u * PI.toFloat() * 0.7f) * 0.10f
                }
                t < 0.58f -> {
                    // Integrated folded boot cuff collar
                    val u = (t - 0.42f) / 0.16f
                    y = -0.30f - u * 0.16f
                    rad = 0.96f + sin(u * PI.toFloat()) * 0.12f
                    cr = 0.84f; cg = 0.78f; cb = 0.74f
                }
                t < 0.90f -> {
                    val u = (t - 0.58f) / 0.32f
                    y = -0.46f - u * 0.50f
                    rad = 0.84f * (1f - u) + 0.64f * u
                }
                else -> {
                    val u = (t - 0.90f) / 0.10f
                    val phi = PI.toFloat() * 0.5f + u * PI.toFloat() * 0.5f
                    y = -0.96f + cos(phi) * 0.08f
                    rad = sin(phi).coerceAtLeast(0.03f) * 0.64f
                }
            }
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val calfPush = if (t in 0.16f..0.42f && sin(th) < 0f) -sin(th) * 0.12f else 0f
                LoftVertex(cos(th) * rad * 0.95f, y, sin(th) * (rad + calfPush), cr, cg, cb)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted natural fantasy boot/shoe with rounded heel, arched instep, rounded toe cap,
     * and slim integrated sole. Ankle pivot centered at (0, 0, 0), sole rests at y = -0.58.
     */
    fun createSculptedBootFoot(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 20
        val stacks = 12
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        // Loft horizontally from heel (-Z) to rounded toe (+Z) while sculpting ankle shaft on top!
        for (st in 0..stacks) {
            val u = st / stacks.toFloat() // 0 = heel back, 1 = toe tip
            val z = -0.34f + u * 1.18f
            val env = sin(u * PI.toFloat()).coerceAtLeast(0.04f)
            val width = (0.48f * env + if (u in 0.45f..0.82f) 0.10f else 0f).coerceAtLeast(0.05f)
            val topArch = if (u < 0.36f) {
                0.16f * (1f - u / 0.36f) // rises smoothly around ankle
            } else {
                -0.14f - ((u - 0.36f) / 0.64f) * 0.16f // instep slopes gently to toe
            }
            val botY = -0.56f
            val midY = (topArch + botY) * 0.5f
            val ry = ((topArch - botY) * 0.5f).coerceAtLeast(0.04f) * env.coerceAtLeast(0.28f)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val rawY = midY + sin(th) * ry
                val isSole = rawY < -0.44f
                val tint = if (isSole) 0.42f else if (u > 0.78f) 0.88f else 1.0f
                LoftVertex(cos(th) * width, rawY.coerceAtLeast(botY), z, tint, tint, tint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Unified human upper body + tailored tunic/coat silhouette with sculpted pectorals,
     * waist taper, collar lapel relief, and integrated belt sash so no floating boxes/donuts exist.
     */
    fun createHumanTorsoGarment(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 32
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat() // 0 = top shoulder/collar y=1.0, 1 = waist/hip seam y=0.0
            val y = 1.0f - t
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                // Taper from broad shoulders (t=0.14) down to tailored waist (t=0.78) then flare slightly to hip (t=1.0)
                val shoulderW = if (t < 0.14f) 0.45f + (t / 0.14f) * 0.65f else 1.10f - (t - 0.14f) * 0.34f
                val waistCinch = exp(-((t - 0.80f) * (t - 0.80f)) / 0.025f) * 0.12f
                val beltRidge = exp(-((t - 0.84f) * (t - 0.84f)) / 0.004f) * 0.08f
                val collarRim = exp(-((t - 0.06f) * (t - 0.06f)) / 0.004f) * 0.07f
                val chestDepth = 0.74f + sin(t * PI.toFloat()) * 0.16f + max(0f, front) * exp(-((t - 0.34f) * (t - 0.34f)) / 0.05f) * 0.12f
                val rx = (shoulderW - waistCinch + beltRidge + collarRim).coerceAtLeast(0.32f)
                val rz = (chestDepth - waistCinch + beltRidge + collarRim).coerceAtLeast(0.30f)

                // Subtle sculpted center lapel/tabard trim & belt shading
                val onLapel = front > 0.72f && abs(side) < 0.24f && t > 0.08f && t < 0.82f
                val onBelt = t in 0.80f..0.89f
                val onCollar = t < 0.11f
                val cr = when {
                    onBelt -> 0.56f
                    onLapel || onCollar -> 0.88f
                    else -> 1.0f
                }
                val cg = when {
                    onBelt -> 0.46f
                    onLapel || onCollar -> 0.86f
                    else -> 1.0f
                }
                val cb = when {
                    onBelt -> 0.40f
                    onLapel || onCollar -> 0.84f
                    else -> 1.0f
                }
                row.add(LoftVertex(side * rx, y, front * rz, cr, cg, cb))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Tailored draped lower coat / pleated robe skirt matching waist radius of [createHumanTorsoGarment]
     * at y = 0.0 and flaring gently to y = -1.0 with sculpted cloth folds and hem border.
     */
    fun createHumanCoatSkirt(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 32
        val stacks = 10
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val f = st / stacks.toFloat() // 0 = waist, 1 = bottom hem
            val y = 0.04f - f * 1.04f
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val fold = sin(th * 7f) * 0.055f * f
                // Slight front coat notch so boots remain cleanly visible while walking
                val frontOpening = if (front > 0.78f) (front - 0.78f) * 0.12f * f else 0f
                val rx = 0.84f + f * 0.36f + fold
                val rz = 0.76f + f * 0.32f + fold - frontOpening
                val hemShade = if (f > 0.88f) 0.82f else 1.0f - abs(fold) * 0.9f
                row.add(LoftVertex(side * rx, y, front * rz, hemShade, hemShade, hemShade))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = false)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted feminine upper body + fitted robe bodice with narrower shoulders, contoured bust,
     * cinched waist, and hip flare.
     */
    fun createFemaleHumanTorsoGarment(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 32
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val y = 1.0f - t
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val shoulderW = when {
                    t < 0.14f -> 0.40f + (t / 0.14f) * 0.56f
                    t < 0.80f -> 0.96f - (t - 0.14f) * 0.36f
                    else -> 0.72f + (t - 0.80f) * 0.75f
                }
                val waistCinch = exp(-((t - 0.76f) * (t - 0.76f)) / 0.020f) * 0.17f
                val beltRidge = exp(-((t - 0.82f) * (t - 0.82f)) / 0.004f) * 0.08f
                val collarRim = exp(-((t - 0.06f) * (t - 0.06f)) / 0.004f) * 0.06f
                val bustLift = max(0f, front) * exp(-((t - 0.36f) * (t - 0.36f)) / 0.022f) *
                    (0.18f + 0.06f * gauss(abs(side) - 0.38f, 0.24f))
                val chestDepth = 0.68f + sin(t * PI.toFloat()) * 0.12f + bustLift + (if (t > 0.80f) (t - 0.80f) * 0.32f else 0f)
                val rx = (shoulderW - waistCinch + beltRidge + collarRim).coerceAtLeast(0.30f)
                val rz = (chestDepth - waistCinch + beltRidge + collarRim).coerceAtLeast(0.28f)

                val onLapel = front > 0.72f && abs(side) < 0.22f && t > 0.08f && t < 0.80f
                val onBelt = t in 0.78f..0.87f
                val onCollar = t < 0.11f
                val cr = when {
                    onBelt -> 0.58f
                    onLapel || onCollar -> 0.90f
                    else -> 1.0f
                }
                val cg = when {
                    onBelt -> 0.48f
                    onLapel || onCollar -> 0.88f
                    else -> 1.0f
                }
                val cb = when {
                    onBelt -> 0.42f
                    onLapel || onCollar -> 0.86f
                    else -> 1.0f
                }
                row.add(LoftVertex(side * rx, y, front * rz, cr, cg, cb))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Graceful flared A-line pleated skirt matching the waist of [createFemaleHumanTorsoGarment].
     */
    fun createFemaleHumanCoatSkirt(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 32
        val stacks = 10
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val f = st / stacks.toFloat()
            val y = 0.04f - f * 1.06f
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val fold = sin(th * 9f) * 0.06f * f
                val frontOpening = if (front > 0.84f) (front - 0.84f) * 0.07f * f else 0f
                val rx = 0.82f + f * 0.48f + fold
                val rz = 0.74f + f * 0.42f + fold - frontOpening
                val hemShade = if (f > 0.88f) 0.84f else 1.0f - abs(fold) * 0.8f
                row.add(LoftVertex(side * rx, y, front * rz, hemShade, hemShade, hemShade))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = false)
        return mb.buildFloatArray()
    }

    /**
     * Continuous sculpted natural hair styles 0..4 plus tucked versions that preserve
     * each hairstyle's signature silhouette beneath the hat brim without poking upward.
     */
    fun createHairStyle(styleIndex: Int, tuckedUnderHat: Boolean): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 28
        val stacks = 14
        val capRings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val f = st / stacks.toFloat()
            val phi = (f * PI * (if (tuckedUnderHat) 0.54 else 0.72)).toFloat()
            val y = cos(phi) * 1.02f + (if (tuckedUnderHat) 0.01f else 0.04f)
            val rBase = sin(phi).coerceAtLeast(0.03f)
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val frontLift = if (front > 0.35f) (front - 0.35f) * f * 0.42f else 0f
                val backDrape = if (front < -0.15f) (-front - 0.15f) * f * (if (tuckedUnderHat) 0.22f else 0.38f) else 0f
                val strandWave = 1f + sin(th * 12f) * (if (tuckedUnderHat) 0.018f else 0.032f) * f
                val rx = (rBase * (if (tuckedUnderHat) 0.96f else 0.97f) + 0.035f) * strandWave
                val rz = (rBase * (if (tuckedUnderHat) 1.04f else 1.06f) + 0.035f) * strandWave
                val shade = 0.86f + 0.14f * (1f - f)
                row.add(LoftVertex(side * rx, y + frontLift - backDrape, front * rz - 0.02f, shade, shade, shade))
            }
            capRings.add(row)
        }
        mb.addLoftRings(capRings, closeStart = true, closeEnd = true)

        when (styleIndex) {
            0 -> {
                // Short Tapered: layered cheek & nape locks (lowered under hats so temples stay tidy)
                val startY = if (tuckedUnderHat) 0.20f else 0.30f
                val dropY = if (tuckedUnderHat) 0.72f else 0.86f
                for (side in listOf(-1f, 1f)) {
                    val lock = (0..5).map { st ->
                        val u = st / 5f
                        val lx = side * (0.86f - u * 0.10f)
                        val ly = startY - u * dropY
                        val lz = 0.26f - u * 0.20f
                        val lr = (if (tuckedUnderHat) 0.19f else 0.22f) * (1f - u * 0.55f)
                        (0 until 10).map { sl ->
                            val th = (2.0 * PI * sl / 10).toFloat()
                            LoftVertex(lx + cos(th) * lr * 0.65f, ly, lz + sin(th) * lr, 0.95f, 0.95f, 0.95f)
                        }
                    }
                    mb.addLoftRings(lock, closeStart = true, closeEnd = true)
                }
            }
            1 -> {
                // Long Flowing: flowing back mane draping smoothly from below the hat rim
                val capeRows = 10
                val capeCols = 14
                val topY = if (tuckedUnderHat) 0.20f else 0.32f
                val totalDrop = if (tuckedUnderHat) 2.02f else 2.15f
                val longRings = ArrayList<List<LoftVertex>>(capeRows + 1)
                for (r in 0..capeRows) {
                    val u = r / capeRows.toFloat()
                    val y = topY - u * totalDrop
                    val spread = 0.88f + u * 0.38f
                    val thick = (0.20f * (1f - u * 0.45f)).coerceAtLeast(0.06f)
                    val backZ = -0.62f - sin(u * PI.toFloat() * 0.7f) * 0.34f
                    val row = ArrayList<LoftVertex>(capeCols * 2)
                    for (c in 0 until capeCols) {
                        val a = -PI.toFloat() * 0.5f + (c / (capeCols - 1f)) * PI.toFloat()
                        val wave = sin(a * 6f + u * 3f) * 0.04f
                        row.add(LoftVertex(sin(a) * spread, y, backZ + cos(a) * 0.28f + thick + wave, 0.94f, 0.94f, 0.94f))
                    }
                    for (c in capeCols - 1 downTo 0) {
                        val a = -PI.toFloat() * 0.5f + (c / (capeCols - 1f)) * PI.toFloat()
                        row.add(LoftVertex(sin(a) * spread, y, backZ + cos(a) * 0.28f - thick, 0.84f, 0.84f, 0.84f))
                    }
                    longRings.add(row)
                }
                mb.addLoftRings(longRings, closeStart = true, closeEnd = true)
            }
            2 -> {
                // Spiky Crest: crown wind tufts when hatless, flared temple/nape spikes below hat band
                if (!tuckedUnderHat) {
                    for (i in -2..2) {
                        val baseAngle = i * 0.32f
                        val tuft = (0..6).map { st ->
                            val u = st / 6f
                            val tx = sin(baseAngle) * (0.28f + u * 0.44f)
                            val ty = 0.78f + sin(u * PI.toFloat() * 0.65f) * 0.24f - abs(i) * 0.06f
                            val tz = 0.14f - u * 0.76f
                            val tr = 0.21f * (1f - u * 0.78f)
                            (0 until 10).map { sl ->
                                val th = (2.0 * PI * sl / 10).toFloat()
                                LoftVertex(tx + cos(th) * tr, ty + sin(th) * tr * 0.65f, tz, 0.98f - u * 0.1f, 0.98f - u * 0.1f, 0.98f - u * 0.1f)
                            }
                        }
                        mb.addLoftRings(tuft, closeStart = true, closeEnd = true)
                    }
                } else {
                    for (side in listOf(-1f, 1f)) {
                        for (tier in 0..1) {
                            val spike = (0..5).map { st ->
                                val u = st / 5f
                                val lx = side * (0.86f + u * (0.22f - tier * 0.06f))
                                val ly = (0.30f - tier * 0.24f) - u * 0.22f
                                val lz = (0.14f - tier * 0.32f) - u * 0.24f
                                val lr = 0.18f * (1f - u * 0.82f)
                                (0 until 8).map { sl ->
                                    val th = (2.0 * PI * sl / 8).toFloat()
                                    LoftVertex(lx + cos(th) * lr * 0.6f, ly + sin(th) * lr * 0.7f, lz, 0.94f, 0.94f, 0.94f)
                                }
                            }
                            mb.addLoftRings(spike, closeStart = true, closeEnd = true)
                        }
                    }
                }
            }
            3 -> {
                // Twin Braids: always drape cleanly past cheeks & shoulders even under a hat!
                val startY = if (tuckedUnderHat) 0.16f else 0.25f
                val dropY = if (tuckedUnderHat) 1.80f else 1.90f
                for (side in listOf(-1f, 1f)) {
                    val braid = (0..9).map { st ->
                        val u = st / 9f
                        val bx = side * (0.94f + sin(u * PI.toFloat()) * 0.12f)
                        val by = startY - u * dropY
                        val bz = -0.18f + u * 0.10f
                        val br = (0.20f + sin(u * 22f) * 0.035f) * (1f - u * 0.48f)
                        (0 until 10).map { sl ->
                            val th = (2.0 * PI * sl / 10).toFloat()
                            LoftVertex(bx + cos(th) * br, by, bz + sin(th) * br, 0.92f, 0.92f, 0.92f)
                        }
                    }
                    mb.addLoftRings(braid, closeStart = true, closeEnd = true)
                }
            }
            else -> {
                // Side Swept: scholarly fringe curving across the brow (tucked just below brim when wearing hat)
                val baseY = if (tuckedUnderHat) 0.44f else 0.78f
                val slopeY = if (tuckedUnderHat) 0.30f else 0.42f
                val fringe = (0..6).map { st ->
                    val u = st / 6f
                    val fx = -0.44f + u * 1.22f
                    val fy = baseY - u * slopeY
                    val fz = (if (tuckedUnderHat) 0.78f else 0.74f) - abs(u - 0.4f) * 0.28f
                    val fr = (if (tuckedUnderHat) 0.17f else 0.24f) * sin(u * PI.toFloat()).coerceAtLeast(0.22f)
                    (0 until 10).map { sl ->
                        val th = (2.0 * PI * sl / 10).toFloat()
                        LoftVertex(fx, fy + cos(th) * fr, fz + sin(th) * fr * 0.65f, 0.96f, 0.96f, 0.96f)
                    }
                }
                mb.addLoftRings(fringe, closeStart = true, closeEnd = true)
            }
        }
        return mb.buildFloatArray()
    }

    /**
     * Sculpted natural wizard beard & mustache hugging the lower jaw of [createNaturalHumanHead].
     */
    fun createSculptedBeard(): FloatArray {
        val mb = SmoothMeshBuilder()
        val stacks = 9
        val slices = 18
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val u = st / stacks.toFloat()
            val y = -0.36f - u * 1.15f
            val taper = 1f - u * 0.78f
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (-PI * 0.55 + (sl / slices.toFloat()) * PI * 1.10).toFloat()
                val sx = sin(th) * 0.62f * taper
                val sz = cos(th) * 0.38f * taper + 0.66f - u * 0.14f
                val wave = 1f + sin(th * 8f) * 0.04f
                val shade = 0.85f + 0.15f * (1f - u)
                row.add(LoftVertex(sx * wave, y, sz * wave, shade, shade, shade))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Authentic bent-tip pointed Wizard Hat (curved wide brim + creased drooping spire)
     * as one seamless mesh instead of flat disk + rigid cone.
     */
    fun createPointedWizardHat(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 28
        val stacks = 16
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat() // 0 = outer brim rim -> 1 = bent tip
            val r: Float
            val y: Float
            var offZ = 0f
            var offX = 0f
            when {
                t < 0.30f -> {
                    val u = t / 0.30f
                    r = 1.0f - u * 0.44f
                    y = -0.35f + sin(u * PI.toFloat() * 0.5f) * 0.10f
                }
                else -> {
                    val u = (t - 0.30f) / 0.70f
                    r = (0.56f * (1f - u * 0.94f)).coerceAtLeast(0.02f)
                    y = -0.25f + u * 1.25f - u * u * 0.18f
                    offZ = -u * u * 0.46f
                    offX = sin(u * 2.2f) * 0.10f * u
                }
            }
            val onBand = t in 0.28f..0.40f
            val tint = if (onBand) 0.55f else 1.0f
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val brimWave = if (t < 0.28f) sin(th * 2f) * 0.04f * (1f - t / 0.28f) else 0f
                LoftVertex(offX + cos(th) * r, y + brimWave, offZ + sin(th) * r, tint, tint, tint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = false, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Authentic 3-cornered Pirate / Admiral Tricorne Hat.
     */
    fun createTricorneHat(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 30
        val stacks = 12
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat()
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                val triWave = cos(th * 3f) // 3 upturned corners
                val r = if (t < 0.45f) {
                    val u = t / 0.45f
                    0.56f + (1f - u) * (0.40f + 0.14f * triWave)
                } else {
                    val u = (t - 0.45f) / 0.55f
                    (0.56f * (1f - u * 0.45f)).coerceAtLeast(0.04f)
                }
                val y = if (t < 0.45f) {
                    val u = t / 0.45f
                    -0.18f + (1f - u) * (0.28f - 0.12f * triWave)
                } else {
                    val u = (t - 0.45f) / 0.55f
                    -0.18f + u * 0.52f
                }
                val isTrim = t < 0.12f
                val cr = if (isTrim) 1.0f else 0.92f
                val cg = if (isTrim) 0.92f else 0.90f
                val cb = if (isTrim) 0.72f else 0.90f
                row.add(LoftVertex(sin(th) * r, y, cos(th) * r, cr, cg, cb))
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = false, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Continuous draped Necromancer / Cultist Hood + Shoulder Cowl.
     * Sculpted with a full domed hood roof + overhanging brow peak and a thick
     * double-walled open-front cowl framing the cheeks and shoulders without face clipping.
     */
    fun createHoodCowl(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 26

        // Part A: Full hood dome from pointed back peak down to brow rim (z in front of forehead)
        val domeStacks = 9
        val domeRings = ArrayList<List<LoftVertex>>(domeStacks + 1)
        for (st in 0..domeStacks) {
            val u = st / domeStacks.toFloat() // 0 = pointed back tip -> 1 = lower brow/temple rim
            val phi = (u * PI * 0.56).toFloat()
            val yCenter = 0.94f - u * 0.56f
            val rx = (0.06f + sin(phi) * 0.72f).coerceAtLeast(0.04f)
            val rz = (0.06f + sin(phi) * 0.76f).coerceAtLeast(0.04f)
            val offZ = -0.58f * (1f - u) * (1f - u)
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                val front = cos(th)
                val side = sin(th)
                val browDip = if (front > 0f) -front * front * u * 0.16f else -(-front) * u * 0.10f
                val browPush = if (front > 0.35f) (front - 0.35f) * u * 0.14f else 0f
                val tint = 0.88f + 0.12f * (1f - u)
                LoftVertex(side * rx, yCenter + browDip, offZ + front * rz + browPush, tint, tint, tint)
            }
            domeRings.add(row)
        }
        mb.addLoftRings(domeRings, closeStart = true, closeEnd = false)

        // Part B: Thick double-walled open-front cowl framing temples, cheeks, nape, and chest collar
        val cowlStacks = 9
        val arcCols = 16
        val cowlRings = ArrayList<List<LoftVertex>>(cowlStacks + 1)
        for (st in 0..cowlStacks) {
            val u = st / cowlStacks.toFloat() // 0 = upper temple edge -> 1 = flared shoulder mantle
            val y = 0.44f - u * 1.06f
            val rOuterX = 0.78f + u * 0.18f + (if (u > 0.65f) (u - 0.65f) * 0.55f else 0f)
            val rOuterZ = 0.80f + u * 0.10f + (if (u > 0.65f) (u - 0.65f) * 0.40f else 0f)
            val rInnerX = rOuterX - 0.10f
            val rInnerZ = rOuterZ - 0.10f
            val openHalfAngle = (0.31f * PI.toFloat()) - u * 0.04f // ~56 deg opening in front of face
            val row = ArrayList<LoftVertex>(arcCols * 2)
            for (c in 0 until arcCols) {
                val frac = c / (arcCols - 1f)
                val th = openHalfAngle + frac * (2f * PI.toFloat() - 2f * openHalfAngle)
                val shade = 0.90f - u * 0.08f
                row.add(LoftVertex(sin(th) * rOuterX, y, cos(th) * rOuterZ, shade, shade, shade))
            }
            for (c in arcCols - 1 downTo 0) {
                val frac = c / (arcCols - 1f)
                val th = openHalfAngle + frac * (2f * PI.toFloat() - 2f * openHalfAngle)
                row.add(LoftVertex(sin(th) * rInnerX, y, cos(th) * rInnerZ, 0.68f, 0.68f, 0.68f))
            }
            cowlRings.add(row)
        }
        mb.addLoftRings(cowlRings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }

    /**
     * Sculpted puffed Scholar Beret with tucked headband seated cleanly around the upper hair dome
     * so the crown puff clears the skull and hair apex with zero clipping.
     */
    fun createScholarBeret(): FloatArray {
        val mb = SmoothMeshBuilder()
        val slices = 28
        val stacks = 12
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val t = st / stacks.toFloat() // 0 = fitted headband rim -> 1 = puffy beret stem
            val y: Float
            val r: Float
            val offX: Float
            val offZ: Float
            val tint: Float
            when {
                t < 0.22f -> {
                    val u = t / 0.22f
                    y = 0.78f + u * 0.16f
                    r = 0.76f + u * 0.16f
                    offX = 0.02f * u
                    offZ = -0.02f * u
                    tint = 0.72f
                }
                t < 0.85f -> {
                    val u = (t - 0.22f) / 0.63f
                    y = 0.94f + sin(u * PI.toFloat() * 0.5f) * 0.44f
                    r = 0.92f + sin(u * PI.toFloat() * 0.68f) * 0.34f - u * u * 0.76f
                    offX = 0.02f + u * 0.09f
                    offZ = -0.02f - u * 0.05f
                    tint = 0.96f + 0.04f * u
                }
                else -> {
                    val u = (t - 0.85f) / 0.15f
                    y = 1.38f + u * 0.10f
                    r = (0.18f * (1f - u * 0.78f)).coerceAtLeast(0.03f)
                    offX = 0.11f
                    offZ = -0.07f
                    tint = 0.78f
                }
            }
            val row = (0 until slices).map { sl ->
                val th = (2.0 * PI * sl / slices).toFloat()
                LoftVertex(offX + cos(th) * r, y, offZ + sin(th) * r, tint, tint, tint)
            }
            rings.add(row)
        }
        mb.addLoftRings(rings, closeStart = true, closeEnd = true)
        return mb.buildFloatArray()
    }
}
