package com.example.world3d

import android.opengl.GLES20
import android.opengl.Matrix
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

class MeshData(val buffer: FloatBuffer, val vertexCount: Int)

class WorldRenderContext {
    var programId = 0
    var aPositionLoc = 0
    var aNormalLoc = 0
    var uMvpMatrixLoc = 0
    var uModelMatrixLoc = 0
    var uColorLoc = 0
    var uLightDirLoc = 0
    var uCameraPosLoc = 0
    var uEmissiveLoc = 0
    var uFogColorLoc = 0
    var uPlayerCutoutLoc = 0
    var uCameraForwardLoc = 0

    val projMatrix = FloatArray(16)
    val viewMatrix = FloatArray(16)
    val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    lateinit var boxMesh: MeshData
    lateinit var cylinderMesh: MeshData
    lateinit var skirtMesh: MeshData
    lateinit var coneMesh: MeshData
    lateinit var sphereMesh: MeshData
    lateinit var ringMesh: MeshData
    lateinit var diamondMesh: MeshData

    fun initGl() {
        val vertexShaderCode = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying vec4 vClipPos;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                vWorldPos = worldPos.xyz;
                vClipPos = gl_Position;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            uniform vec3 uCameraPos;
            uniform float uEmissive;
            uniform vec3 uFogColor;
            uniform vec4 uPlayerCutout;
            uniform vec3 uCameraForward;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying vec4 vClipPos;
            void main() {
                vec3 N = normalize(vNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos);
                vec3 H = normalize(L + V);

                float hemi = N.y * 0.5 + 0.5;
                vec3 ambient = mix(vec3(0.22, 0.21, 0.34), vec3(0.48, 0.50, 0.64), hemi);
                float diff = max(dot(N, L), 0.0);
                float fillDiff = max(dot(N, normalize(vec3(-0.55, 0.42, -0.65))), 0.0) * 0.26;
                float bounceDiff = max(dot(N, vec3(0.0, -1.0, 0.0)), 0.0) * 0.12;
                float spec = pow(max(dot(N, H), 0.001), 30.0) * 0.30;
                float fresnel = pow(max(1.0 - max(dot(N, V), 0.0), 0.001), 3.2) * 0.20;

                // Subtle organic stone/fabric micro-variation from world coordinates
                float grain = sin(vWorldPos.x * 4.2 + vWorldPos.z * 3.1) * cos(vWorldPos.y * 3.7 - vWorldPos.z * 2.4);
                float surfaceMod = 1.0 + grain * 0.032;
                float aoGround = mix(0.90, 1.0, clamp(vWorldPos.y * 0.85, 0.0, 1.0));

                vec3 keyTint = vec3(1.04, 1.00, 0.94);
                vec3 lit = uColor.rgb * surfaceMod * aoGround * (ambient + diff * 0.76 * keyTint + fillDiff + bounceDiff + uEmissive)
                    + vec3(spec) * mix(vec3(0.92, 0.94, 1.0), keyTint, 0.65)
                    + uColor.rgb * fresnel * 0.55 + vec3(fresnel * 0.16);

                float vDepth = vClipPos.z;
                float fogFactor = clamp((vDepth - 38.0) / 58.0, 0.0, 0.48);
                float outAlpha = uColor.a;

                if (uPlayerCutout.w > 0.0 && vClipPos.w > 0.01 && vWorldPos.y > 0.14) {
                    float fragForwardDist = dot(vWorldPos - uCameraPos, uCameraForward);
                    if (fragForwardDist < uPlayerCutout.z - 0.35) {
                        vec2 fragNdc = vClipPos.xy / vClipPos.w;
                        vec2 delta = fragNdc - uPlayerCutout.xy;
                        delta.x *= uPlayerCutout.w;
                        float screenDist = length(delta);
                        float fade = smoothstep(0.18, 0.52, screenDist);
                        outAlpha *= mix(0.08, 1.0, fade);
                    }
                }

                gl_FragColor = vec4(mix(lit, uFogColor, fogFactor), outAlpha);
            }
        """.trimIndent()

        val vs = compileShader(GLES20.GL_VERTEX_SHADER, vertexShaderCode)
        val fs = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentShaderCode)
        programId = GLES20.glCreateProgram().also {
            GLES20.glAttachShader(it, vs)
            GLES20.glAttachShader(it, fs)
            GLES20.glLinkProgram(it)
        }

        aPositionLoc = GLES20.glGetAttribLocation(programId, "aPosition")
        aNormalLoc = GLES20.glGetAttribLocation(programId, "aNormal")
        uMvpMatrixLoc = GLES20.glGetUniformLocation(programId, "uMVPMatrix")
        uModelMatrixLoc = GLES20.glGetUniformLocation(programId, "uModelMatrix")
        uColorLoc = GLES20.glGetUniformLocation(programId, "uColor")
        uLightDirLoc = GLES20.glGetUniformLocation(programId, "uLightDir")
        uCameraPosLoc = GLES20.glGetUniformLocation(programId, "uCameraPos")
        uEmissiveLoc = GLES20.glGetUniformLocation(programId, "uEmissive")
        uFogColorLoc = GLES20.glGetUniformLocation(programId, "uFogColor")
        uPlayerCutoutLoc = GLES20.glGetUniformLocation(programId, "uPlayerCutout")
        uCameraForwardLoc = GLES20.glGetUniformLocation(programId, "uCameraForward")

        boxMesh = createBoxMesh()
        cylinderMesh = createTaperedCylinderMesh(24, 1.0f, 1.0f)
        skirtMesh = createTaperedCylinderMesh(24, 0.56f, 1.0f)
        coneMesh = createConeMesh(24)
        sphereMesh = createSphereMesh(22, 14)
        ringMesh = createRingMesh(40, 0.78f, 1.0f)
        diamondMesh = createDiamondMesh()
    }

    fun setPlayerCutout(
        ndcX: Float,
        ndcY: Float,
        forwardDist: Float,
        aspect: Float,
        fwdX: Float,
        fwdY: Float,
        fwdZ: Float
    ) {
        GLES20.glUniform4f(uPlayerCutoutLoc, ndcX, ndcY, forwardDist, aspect.coerceAtLeast(0.1f))
        GLES20.glUniform3f(uCameraForwardLoc, fwdX, fwdY, fwdZ)
    }

    fun disablePlayerCutout() {
        GLES20.glUniform4f(uPlayerCutoutLoc, 0f, 0f, 0f, 0f)
        GLES20.glUniform3f(uCameraForwardLoc, 0f, 0f, -1f)
    }

    fun drawMesh(
        mesh: MeshData,
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotY: Float = 0f,
        rotX: Float = 0f,
        rotZ: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f,
        emissive: Float = 0f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotY != 0f) Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
        if (rotX != 0f) Matrix.rotateM(modelMatrix, 0, rotX, 1f, 0f, 0f)
        if (rotZ != 0f) Matrix.rotateM(modelMatrix, 0, rotZ, 0f, 0f, 1f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(mesh, r, g, b, a, emissive)
    }

    /**
     * Hierarchical joint-pivoted draw in entity local coordinates.
     * Ensures wings, capes, tails, legs, and arms rotate around their true anatomical joint
     * so limbs and wings NEVER detach from shoulders or hips when animating.
     */
    fun drawLocalPivoted(
        mesh: MeshData,
        originX: Float,
        originY: Float,
        originZ: Float,
        entityYaw: Float,
        entityScale: Float,
        pivotX: Float,
        pivotY: Float,
        pivotZ: Float,
        jointRotY: Float = 0f,
        jointRotX: Float = 0f,
        jointRotZ: Float = 0f,
        offsetX: Float = 0f,
        offsetY: Float = 0f,
        offsetZ: Float = 0f,
        sx: Float,
        sy: Float,
        sz: Float,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f,
        emissive: Float = 0f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, originX, originY, originZ)
        if (entityYaw != 0f) Matrix.rotateM(modelMatrix, 0, entityYaw, 0f, 1f, 0f)
        if (entityScale != 1f) Matrix.scaleM(modelMatrix, 0, entityScale, entityScale, entityScale)
        if (pivotX != 0f || pivotY != 0f || pivotZ != 0f) {
            Matrix.translateM(modelMatrix, 0, pivotX, pivotY, pivotZ)
        }
        if (jointRotY != 0f) Matrix.rotateM(modelMatrix, 0, jointRotY, 0f, 1f, 0f)
        if (jointRotX != 0f) Matrix.rotateM(modelMatrix, 0, jointRotX, 1f, 0f, 0f)
        if (jointRotZ != 0f) Matrix.rotateM(modelMatrix, 0, jointRotZ, 0f, 0f, 1f)
        if (offsetX != 0f || offsetY != 0f || offsetZ != 0f) {
            Matrix.translateM(modelMatrix, 0, offsetX, offsetY, offsetZ)
        }
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        commitDraw(mesh, r, g, b, a, emissive)
    }

    /**
     * Convenience wrapper for un-jointed parts expressed directly in entity-local coordinates.
     */
    fun drawLocal(
        mesh: MeshData,
        originX: Float,
        originY: Float,
        originZ: Float,
        entityYaw: Float,
        entityScale: Float,
        lx: Float,
        ly: Float,
        lz: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotY: Float = 0f,
        rotX: Float = 0f,
        rotZ: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f,
        emissive: Float = 0f
    ) {
        drawLocalPivoted(
            mesh = mesh,
            originX = originX, originY = originY, originZ = originZ,
            entityYaw = entityYaw, entityScale = entityScale,
            pivotX = lx, pivotY = ly, pivotZ = lz,
            jointRotY = rotY, jointRotX = rotX, jointRotZ = rotZ,
            offsetX = 0f, offsetY = 0f, offsetZ = 0f,
            sx = sx, sy = sy, sz = sz,
            r = r, g = g, b = b, a = a, emissive = emissive
        )
    }

    fun drawGroundShadow(x: Float, z: Float, radius: Float, alpha: Float = 0.34f) {
        drawMesh(
            cylinderMesh,
            x = x, y = 0.015f, z = z,
            sx = radius, sy = 0.02f, sz = radius,
            r = 0.02f, g = 0.02f, b = 0.06f, a = alpha
        )
    }

    private fun commitDraw(
        mesh: MeshData,
        r: Float,
        g: Float,
        b: Float,
        a: Float,
        emissive: Float
    ) {
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)
        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorLoc, r.coerceIn(0f, 1f), g.coerceIn(0f, 1f), b.coerceIn(0f, 1f), a)
        GLES20.glUniform1f(uEmissiveLoc, emissive)

        mesh.buffer.position(0)
        GLES20.glEnableVertexAttribArray(aPositionLoc)
        GLES20.glVertexAttribPointer(aPositionLoc, 3, GLES20.GL_FLOAT, false, 24, mesh.buffer)

        mesh.buffer.position(3)
        GLES20.glEnableVertexAttribArray(aNormalLoc)
        GLES20.glVertexAttribPointer(aNormalLoc, 3, GLES20.GL_FLOAT, false, 24, mesh.buffer)

        GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, mesh.vertexCount)
    }

    private fun compileShader(type: Int, code: String): Int {
        return GLES20.glCreateShader(type).also { shader ->
            GLES20.glShaderSource(shader, code)
            GLES20.glCompileShader(shader)
        }
    }

    private fun toMesh(floats: List<Float>): MeshData {
        val arr = floats.toFloatArray()
        val buf = ByteBuffer.allocateDirect(arr.size * 4)
            .order(ByteOrder.nativeOrder())
            .asFloatBuffer()
            .put(arr)
        buf.position(0)
        return MeshData(buf, arr.size / 6)
    }

    private fun MutableList<Float>.addTri(
        x1: Float, y1: Float, z1: Float,
        x2: Float, y2: Float, z2: Float,
        x3: Float, y3: Float, z3: Float,
        nx: Float, ny: Float, nz: Float
    ) {
        addAll(listOf(x1, y1, z1, nx, ny, nz, x2, y2, z2, nx, ny, nz, x3, y3, z3, nx, ny, nz))
    }

    private fun MutableList<Float>.addSmoothTri(
        x1: Float, y1: Float, z1: Float, nx1: Float, ny1: Float, nz1: Float,
        x2: Float, y2: Float, z2: Float, nx2: Float, ny2: Float, nz2: Float,
        x3: Float, y3: Float, z3: Float, nx3: Float, ny3: Float, nz3: Float
    ) {
        addAll(
            listOf(
                x1, y1, z1, nx1, ny1, nz1,
                x2, y2, z2, nx2, ny2, nz2,
                x3, y3, z3, nx3, ny3, nz3
            )
        )
    }

    private fun createBoxMesh(): MeshData {
        val v = mutableListOf<Float>()
        val h = 0.5f
        v.addTri(-h, -h, h, h, -h, h, h, h, h, 0f, 0f, 1f)
        v.addTri(-h, -h, h, h, h, h, -h, h, h, 0f, 0f, 1f)
        v.addTri(h, -h, -h, -h, -h, -h, -h, h, -h, 0f, 0f, -1f)
        v.addTri(h, -h, -h, -h, h, -h, h, h, -h, 0f, 0f, -1f)
        v.addTri(-h, h, h, h, h, h, h, h, -h, 0f, 1f, 0f)
        v.addTri(-h, h, h, h, h, -h, -h, h, -h, 0f, 1f, 0f)
        v.addTri(-h, -h, -h, h, -h, -h, h, -h, h, 0f, -1f, 0f)
        v.addTri(-h, -h, -h, h, -h, h, -h, -h, h, 0f, -1f, 0f)
        v.addTri(h, -h, h, h, -h, -h, h, h, -h, 1f, 0f, 0f)
        v.addTri(h, -h, h, h, h, -h, h, h, h, 1f, 0f, 0f)
        v.addTri(-h, -h, -h, -h, -h, h, -h, h, h, -1f, 0f, 0f)
        v.addTri(-h, -h, -h, -h, h, h, -h, h, -h, -1f, 0f, 0f)
        return toMesh(v)
    }

    private fun createTaperedCylinderMesh(segments: Int, topRadius: Float, bottomRadius: Float): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val c1 = cos(a1); val s1 = sin(a1)
            val c2 = cos(a2); val s2 = sin(a2)
            val bx1 = c1 * bottomRadius; val bz1 = s1 * bottomRadius
            val bx2 = c2 * bottomRadius; val bz2 = s2 * bottomRadius
            val tx1 = c1 * topRadius; val tz1 = s1 * topRadius
            val tx2 = c2 * topRadius; val tz2 = s2 * topRadius
            v.addSmoothTri(
                bx2, -0.5f, bz2, c2, 0.1f, s2,
                bx1, -0.5f, bz1, c1, 0.1f, s1,
                tx1, 0.5f, tz1, c1, 0.1f, s1
            )
            v.addSmoothTri(
                bx2, -0.5f, bz2, c2, 0.1f, s2,
                tx1, 0.5f, tz1, c1, 0.1f, s1,
                tx2, 0.5f, tz2, c2, 0.1f, s2
            )
            v.addTri(0f, 0.5f, 0f, tx2, 0.5f, tz2, tx1, 0.5f, tz1, 0f, 1f, 0f)
            v.addTri(0f, -0.5f, 0f, bx1, -0.5f, bz1, bx2, -0.5f, bz2, 0f, -1f, 0f)
        }
        return toMesh(v)
    }

    private fun createConeMesh(segments: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val x1 = cos(a1); val z1 = sin(a1)
            val x2 = cos(a2); val z2 = sin(a2)
            v.addSmoothTri(
                x2, -0.5f, z2, x2, 0.45f, z2,
                x1, -0.5f, z1, x1, 0.45f, z1,
                0f, 0.5f, 0f, (x1 + x2) * 0.5f, 0.65f, (z1 + z2) * 0.5f
            )
            v.addTri(0f, -0.5f, 0f, x1, -0.5f, z1, x2, -0.5f, z2, 0f, -1f, 0f)
        }
        return toMesh(v)
    }

    private fun createSphereMesh(slices: Int, stacks: Int): MeshData {
        val v = mutableListOf<Float>()
        for (stack in 0 until stacks) {
            val phi1 = (PI * stack / stacks).toFloat()
            val phi2 = (PI * (stack + 1) / stacks).toFloat()
            val y1 = cos(phi1); val r1 = sin(phi1)
            val y2 = cos(phi2); val r2 = sin(phi2)
            for (slice in 0 until slices) {
                val th1 = (2.0 * PI * slice / slices).toFloat()
                val th2 = (2.0 * PI * (slice + 1) / slices).toFloat()

                val trX = r1 * cos(th1); val trY = y1; val trZ = r1 * sin(th1)
                val tlX = r1 * cos(th2); val tlY = y1; val tlZ = r1 * sin(th2)
                val brX = r2 * cos(th1); val brY = y2; val brZ = r2 * sin(th1)
                val blX = r2 * cos(th2); val blY = y2; val blZ = r2 * sin(th2)

                if (stack > 0) {
                    v.addSmoothTri(
                        blX, blY, blZ, blX, blY, blZ,
                        trX, trY, trZ, trX, trY, trZ,
                        tlX, tlY, tlZ, tlX, tlY, tlZ
                    )
                }
                if (stack < stacks - 1) {
                    v.addSmoothTri(
                        blX, blY, blZ, blX, blY, blZ,
                        brX, brY, brZ, brX, brY, brZ,
                        trX, trY, trZ, trX, trY, trZ
                    )
                }
            }
        }
        return toMesh(v)
    }

    private fun createRingMesh(segments: Int, innerR: Float, outerR: Float): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val c1 = cos(a1); val s1 = sin(a1)
            val c2 = cos(a2); val s2 = sin(a2)
            v.addTri(c1 * innerR, 0f, s1 * innerR, c2 * outerR, 0f, s2 * outerR, c1 * outerR, 0f, s1 * outerR, 0f, 1f, 0f)
            v.addTri(c1 * innerR, 0f, s1 * innerR, c2 * innerR, 0f, s2 * innerR, c2 * outerR, 0f, s2 * outerR, 0f, 1f, 0f)
        }
        return toMesh(v)
    }

    private fun createDiamondMesh(): MeshData {
        val v = mutableListOf<Float>()
        val pts = listOf(1f to 0f, 0f to 1f, -1f to 0f, 0f to -1f)
        for (i in 0 until 4) {
            val (x1, z1) = pts[i]
            val (x2, z2) = pts[(i + 1) % 4]
            v.addTri(x2, 0f, z2, x1, 0f, z1, 0f, 1f, 0f, x1 + x2, 0.6f, z1 + z2)
            v.addTri(x1, 0f, z1, x2, 0f, z2, 0f, -1f, 0f, x1 + x2, -0.6f, z1 + z2)
        }
        return toMesh(v)
    }
}
