package com.example.world3d

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Shared indexed mesh builder that computes C1-continuous area-weighted vertex normals
 * and supports per-vertex RGB shading tints [x, y, z, nx, ny, nz, cr, cg, cb].
 */
internal data class LoftVertex(
    val x: Float,
    val y: Float,
    val z: Float,
    val r: Float = 1f,
    val g: Float = 1f,
    val b: Float = 1f
)

internal class SmoothMeshBuilder {
    private val vx = ArrayList<Float>(512)
    private val vy = ArrayList<Float>(512)
    private val vz = ArrayList<Float>(512)
    private val vr = ArrayList<Float>(512)
    private val vg = ArrayList<Float>(512)
    private val vb = ArrayList<Float>(512)
    private val nx = ArrayList<Float>(512)
    private val ny = ArrayList<Float>(512)
    private val nz = ArrayList<Float>(512)
    private val indices = ArrayList<Int>(1024)
    private val facetedFloats = ArrayList<Float>(256)

    fun addVertex(x: Float, y: Float, z: Float, r: Float = 1f, g: Float = 1f, b: Float = 1f): Int {
        val idx = vx.size
        vx.add(x); vy.add(y); vz.add(z)
        vr.add(r); vg.add(g); vb.add(b)
        nx.add(0f); ny.add(0f); nz.add(0f)
        return idx
    }

    fun addTriIdx(i0: Int, i1: Int, i2: Int) {
        indices.add(i0)
        indices.add(i1)
        indices.add(i2)
    }

    /**
     * Adds a triangle while verifying outward winding relative to an interior reference point
     * `(refX, refY, refZ)`. Guarantees outward normals regardless of curve curvature.
     */
    fun addOutwardTri(i0: Int, i1: Int, i2: Int, refX: Float, refY: Float, refZ: Float) {
        val ux = vx[i1] - vx[i0]; val uy = vy[i1] - vy[i0]; val uz = vz[i1] - vz[i0]
        val wx = vx[i2] - vx[i0]; val wy = vy[i2] - vy[i0]; val wz = vz[i2] - vz[i0]
        val fnx = uy * wz - uz * wy
        val fny = uz * wx - ux * wz
        val fnz = ux * wy - uy * wx
        val cx = (vx[i0] + vx[i1] + vx[i2]) / 3f - refX
        val cy = (vy[i0] + vy[i1] + vy[i2]) / 3f - refY
        val cz = (vz[i0] + vz[i1] + vz[i2]) / 3f - refZ
        if (fnx * cx + fny * cy + fnz * cz >= 0f) {
            addTriIdx(i0, i1, i2)
        } else {
            addTriIdx(i0, i2, i1)
        }
    }

    /**
     * Connects consecutive closed rings of equal vertex count with smooth averaged normals,
     * optionally closing the start and/or end cap around its centroid.
     */
    fun addLoftRings(
        rings: List<List<LoftVertex>>,
        closeStart: Boolean = true,
        closeEnd: Boolean = true
    ) {
        if (rings.size < 2) return
        val nCols = rings[0].size
        val ringIndices = ArrayList<IntArray>(rings.size)
        val ringCenters = ArrayList<FloatArray>(rings.size)

        for (ring in rings) {
            val ids = IntArray(nCols)
            var cx = 0f; var cy = 0f; var cz = 0f
            for (c in 0 until nCols) {
                val p = ring[c]
                ids[c] = addVertex(p.x, p.y, p.z, p.r, p.g, p.b)
                cx += p.x; cy += p.y; cz += p.z
            }
            ringIndices.add(ids)
            val inv = 1f / nCols.toFloat()
            ringCenters.add(floatArrayOf(cx * inv, cy * inv, cz * inv))
        }

        for (r in 0 until rings.size - 1) {
            val a = ringIndices[r]
            val b = ringIndices[r + 1]
            val ca = ringCenters[r]
            val cb = ringCenters[r + 1]
            val rx = (ca[0] + cb[0]) * 0.5f
            val ry = (ca[1] + cb[1]) * 0.5f
            val rz = (ca[2] + cb[2]) * 0.5f
            for (c in 0 until nCols) {
                val next = (c + 1) % nCols
                addOutwardTri(a[c], b[next], a[next], rx, ry, rz)
                addOutwardTri(a[c], b[c], b[next], rx, ry, rz)
            }
        }

        if (closeStart && rings.size >= 2) {
            val firstRing = rings.first()
            val c0 = ringCenters.first()
            val cNext = ringCenters[1]
            var avgR = 0f; var avgG = 0f; var avgB = 0f
            for (p in firstRing) { avgR += p.r; avgG += p.g; avgB += p.b }
            val inv = 1f / nCols
            val poleIdx = addVertex(c0[0], c0[1], c0[2], avgR * inv, avgG * inv, avgB * inv)
            val ids = ringIndices.first()
            val refX = (c0[0] + cNext[0]) * 0.5f
            val refY = (c0[1] + cNext[1]) * 0.5f
            val refZ = (c0[2] + cNext[2]) * 0.5f
            for (c in 0 until nCols) {
                val next = (c + 1) % nCols
                addOutwardTri(poleIdx, ids[c], ids[next], refX, refY, refZ)
            }
        }

        if (closeEnd && rings.size >= 2) {
            val lastRing = rings.last()
            val cLast = ringCenters.last()
            val cPrev = ringCenters[rings.size - 2]
            var avgR = 0f; var avgG = 0f; var avgB = 0f
            for (p in lastRing) { avgR += p.r; avgG += p.g; avgB += p.b }
            val inv = 1f / nCols
            val poleIdx = addVertex(cLast[0], cLast[1], cLast[2], avgR * inv, avgG * inv, avgB * inv)
            val ids = ringIndices.last()
            val refX = (cLast[0] + cPrev[0]) * 0.5f
            val refY = (cLast[1] + cPrev[1]) * 0.5f
            val refZ = (cLast[2] + cPrev[2]) * 0.5f
            for (c in 0 until nCols) {
                val next = (c + 1) % nCols
                addOutwardTri(poleIdx, ids[next], ids[c], refX, refY, refZ)
            }
        }
    }

    /**
     * Adds an ellipsoidal or rounded smooth blob merged cleanly into the indexed builder.
     */
    fun addSmoothEllipsoid(
        cx: Float, cy: Float, cz: Float,
        rx: Float, ry: Float, rz: Float,
        slices: Int = 16, stacks: Int = 10,
        r: Float = 1f, g: Float = 1f, b: Float = 1f
    ) {
        val rings = ArrayList<List<LoftVertex>>(stacks + 1)
        for (st in 0..stacks) {
            val phi = (PI * st / stacks).toFloat()
            val y = cos(phi) * ry
            val rad = sin(phi).coerceAtLeast(if (st == 0 || st == stacks) 0.002f else 0.002f)
            val row = ArrayList<LoftVertex>(slices)
            for (sl in 0 until slices) {
                val th = (2.0 * PI * sl / slices).toFloat()
                row.add(LoftVertex(cx + cos(th) * rad * rx, cy + y, cz + sin(th) * rad * rz, r, g, b))
            }
            rings.add(row)
        }
        addLoftRings(rings, closeStart = false, closeEnd = false)
    }

    /**
     * Adds a double-sided sculpted thick strip/panel (such as a feather, ear, crest, fin, or blade)
     * with crisp outward faceted normals.
     */
    fun addFacetedQuad(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        x4: Float, y4: Float, z4: Float,
        r: Float = 1f, g: Float = 1f, b: Float = 1f
    ) {
        addFacetedTri(x1, y1, z1, x2, y2, z2, x3, y3, z3, r, g, b)
        addFacetedTri(x1, y1, z1, x3, y3, z3, x4, y4, z4, r, g, b)
    }

    fun addFacetedTri(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        r: Float = 1f, g: Float = 1f, b: Float = 1f
    ) {
        val ux = x2 - x1; val uy = y2 - y1; val uz = z2 - z1
        val wx = x3 - x1; val wy = y3 - y1; val wz = z3 - z1
        var fnx = uy * wz - uz * wy
        var fny = uz * wx - ux * wz
        var fnz = ux * wy - uy * wx
        val len = sqrt(fnx * fnx + fny * fny + fnz * fnz).coerceAtLeast(0.0001f)
        fnx /= len; fny /= len; fnz /= len
        facetedFloats.addAll(
            listOf(
                x1, y1, z1, fnx, fny, fnz, r, g, b,
                x2, y2, z2, fnx, fny, fnz, r, g, b,
                x3, y3, z3, fnx, fny, fnz, r, g, b
            )
        )
    }

    fun buildFloatArray(): FloatArray {
        val triCount = indices.size / 3
        for (t in 0 until triCount) {
            val i0 = indices[t * 3]
            val i1 = indices[t * 3 + 1]
            val i2 = indices[t * 3 + 2]
            val ux = vx[i1] - vx[i0]; val uy = vy[i1] - vy[i0]; val uz = vz[i1] - vz[i0]
            val wx = vx[i2] - vx[i0]; val wy = vy[i2] - vy[i0]; val wz = vz[i2] - vz[i0]
            val fnx = uy * wz - uz * wy
            val fny = uz * wx - ux * wz
            val fnz = ux * wy - uy * wx
            nx[i0] += fnx; ny[i0] += fny; nz[i0] += fnz
            nx[i1] += fnx; ny[i1] += fny; nz[i1] += fnz
            nx[i2] += fnx; ny[i2] += fny; nz[i2] += fnz
        }
        val out = FloatArray(indices.size * 9 + facetedFloats.size)
        var pos = 0
        for (idx in indices) {
            val l = sqrt(nx[idx] * nx[idx] + ny[idx] * ny[idx] + nz[idx] * nz[idx]).coerceAtLeast(0.0001f)
            out[pos++] = vx[idx]; out[pos++] = vy[idx]; out[pos++] = vz[idx]
            out[pos++] = nx[idx] / l; out[pos++] = ny[idx] / l; out[pos++] = nz[idx] / l
            out[pos++] = vr[idx]; out[pos++] = vg[idx]; out[pos++] = vb[idx]
        }
        for (f in facetedFloats) {
            out[pos++] = f
        }
        return out
    }
}
