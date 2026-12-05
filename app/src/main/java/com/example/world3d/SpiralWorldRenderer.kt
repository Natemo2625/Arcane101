package com.example.world3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.MagicSchool
import com.example.model.WorldData
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

class SpiralWorldRenderer(
    private val gameState: WorldGameState
) : GLSurfaceView.Renderer {

    private var programId = 0
    private var aPositionLoc = 0
    private var aNormalLoc = 0
    private var uMvpMatrixLoc = 0
    private var uModelMatrixLoc = 0
    private var uColorLoc = 0
    private var uLightDirLoc = 0

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private lateinit var boxMesh: MeshData
    private lateinit var cylinderMesh: MeshData
    private lateinit var coneMesh: MeshData
    private lateinit var ringMesh: MeshData
    private lateinit var diamondMesh: MeshData

    private var startTimeNs = System.nanoTime()

    private class MeshData(val buffer: FloatBuffer, val vertexCount: Int)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val vertexShaderCode = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            varying float vDepth;
            void main() {
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                vDepth = gl_Position.z;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            varying vec3 vNormal;
            varying float vDepth;
            void main() {
                float diff = max(dot(normalize(vNormal), normalize(uLightDir)), 0.0);
                float rim = 0.42 + diff * 0.58;
                vec3 litColor = uColor.rgb * rim;
                float fogFactor = clamp((vDepth - 18.0) / 36.0, 0.0, 0.55);
                vec3 fogColor = vec3(0.14, 0.12, 0.30);
                gl_FragColor = vec4(mix(litColor, fogColor, fogFactor), uColor.a);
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

        boxMesh = createBoxMesh()
        cylinderMesh = createCylinderMesh(16)
        coneMesh = createConeMesh(16)
        ringMesh = createRingMesh(28, 0.80f, 1.0f)
        diamondMesh = createDiamondMesh()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, 52f, ratio, 0.5f, 95f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val elapsedSec = (System.nanoTime() - startTimeNs) / 1_000_000_000f
        val zone = gameState.zone
        val sky = zone.skyBottom

        GLES20.glClearColor(sky.first, sky.second, sky.third, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(programId)
        GLES20.glUniform3f(uLightDirLoc, 0.45f, 0.85f, 0.35f)

        if (gameState.duelMode) {
            renderDuelArena(elapsedSec)
        } else {
            renderWorldExploration(elapsedSec)
        }
    }

    private fun renderWorldExploration(t: Float) {
        val zone = gameState.zone
        val content = WorldData.getZoneContent(zone)

        val yawRad = Math.toRadians(gameState.cameraYaw.toDouble())
        val pitchRad = Math.toRadians(gameState.cameraPitch.toDouble())
        val camDist = 9.2f
        val camX = gameState.playerX + (sin(yawRad) * cos(pitchRad) * camDist).toFloat()
        val camY = (sin(pitchRad) * camDist).toFloat() + 1.8f
        val camZ = gameState.playerZ + (cos(yawRad) * cos(pitchRad) * camDist).toFloat()

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            gameState.playerX, 1.1f, gameState.playerZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // 1. Ground tiles + Plaza cobblestone path
        for (gx in -4..4) {
            for (gz in -4..4) {
                val isPath = abs(gx) == 0 || abs(gz) == 0
                val c = if (isPath) zone.pathColor
                else if ((gx + gz) % 2 == 0) zone.groundPrimary else zone.groundSecondary
                drawMesh(
                    boxMesh,
                    x = gx * 5f, y = -0.25f, z = gz * 5f,
                    sx = 5f, sy = 0.5f, sz = 5f,
                    r = c.first, g = c.second, b = c.third
                )
            }
        }

        // Central plaza rune ring
        drawMesh(
            ringMesh,
            x = 0f, y = 0.04f, z = 0f,
            sx = 4.2f, sy = 1f, sz = 4.2f,
            rotY = t * 14f,
            r = 0.96f, g = 0.78f, b = 0.32f, a = 0.85f
        )

        // 2. Wizard Academy Buildings & Spires
        for (b in content.buildings) {
            if (b.isTower) {
                drawMesh(
                    cylinderMesh,
                    x = b.x, y = b.height * 0.35f, z = b.z,
                    sx = b.width * 0.5f, sy = b.height * 0.7f, sz = b.width * 0.5f,
                    r = b.wallColor.first, g = b.wallColor.second, b = b.wallColor.third
                )
                drawMesh(
                    coneMesh,
                    x = b.x, y = b.height * 0.82f, z = b.z,
                    sx = b.width * 0.62f, sy = b.height * 0.36f, sz = b.width * 0.62f,
                    r = b.roofColor.first, g = b.roofColor.second, b = b.roofColor.third
                )
                // Floating crystal atop spire
                drawMesh(
                    diamondMesh,
                    x = b.x, y = b.height + 0.8f + sin(t * 2f + b.x) * 0.25f, z = b.z,
                    sx = 0.55f, sy = 0.85f, sz = 0.55f,
                    rotY = t * 50f,
                    r = 0.40f, g = 0.85f, b = 1.0f, a = 0.9f
                )
            } else {
                drawMesh(
                    boxMesh,
                    x = b.x, y = b.height * 0.32f, z = b.z,
                    sx = b.width, sy = b.height * 0.64f, sz = b.width * 0.85f,
                    r = b.wallColor.first, g = b.wallColor.second, b = b.wallColor.third
                )
                drawMesh(
                    coneMesh,
                    x = b.x, y = b.height * 0.75f, z = b.z,
                    sx = b.width * 0.75f, sy = b.height * 0.32f, sz = b.width * 0.75f,
                    rotY = 45f,
                    r = b.roofColor.first, g = b.roofColor.second, b = b.roofColor.third
                )
            }
        }

        // 3. Astral Zone Portals
        for (p in content.portals) {
            drawMesh(
                ringMesh,
                x = p.x, y = 0.05f, z = p.z,
                sx = 2.1f, sy = 1f, sz = 2.1f,
                rotY = -t * 45f,
                r = 0.25f, g = 0.85f, b = 1.0f, a = 0.9f
            )
            drawMesh(
                diamondMesh,
                x = p.x, y = 1.9f + sin(t * 2.5f) * 0.2f, z = p.z,
                sx = 0.6f, sy = 1.1f, sz = 0.6f,
                rotY = t * 65f,
                r = 0.95f, g = 0.78f, b = 0.28f
            )
        }

        // 4. Floating Health & Mana Wisps
        val nowMs = System.currentTimeMillis()
        for (w in content.wisps) {
            if (!gameState.isWispCollected(w.id, nowMs)) {
                val bob = sin(t * 3f + w.x) * 0.2f
                drawMesh(
                    diamondMesh,
                    x = w.x, y = 0.95f + bob, z = w.z,
                    sx = 0.38f, sy = 0.55f, sz = 0.38f,
                    rotY = t * 80f,
                    r = if (w.isHealth) 0.95f else 0.22f,
                    g = if (w.isHealth) 0.22f else 0.78f,
                    b = if (w.isHealth) 0.28f else 0.98f
                )
            }
        }

        // 5. NPCs
        for (npc in content.npcs) {
            drawWizardCharacter(
                x = npc.x, z = npc.z, yaw = 0f,
                bob = sin(t * 2f + npc.x) * 0.04f,
                school = npc.school,
                scale = 1.05f
            )
            // Floating quest/interact diamond above NPC
            drawMesh(
                diamondMesh,
                x = npc.x, y = 2.75f + sin(t * 3.5f) * 0.14f, z = npc.z,
                sx = 0.24f, sy = 0.36f, sz = 0.24f,
                rotY = t * 90f,
                r = 0.98f, g = 0.82f, b = 0.25f
            )
        }

        // 6. Duel Circles & Roaming Enemies
        for (e in content.enemies) {
            // Glowing Duel Circle on ground
            drawMesh(
                ringMesh,
                x = e.x, y = 0.05f, z = e.z,
                sx = 2.6f, sy = 1f, sz = 2.6f,
                rotY = t * 32f,
                r = 0.92f, g = 0.25f, b = 0.35f, a = 0.88f
            )
            drawMesh(
                ringMesh,
                x = e.x, y = 0.06f, z = e.z,
                sx = 1.7f, sy = 1f, sz = 1.7f,
                rotY = -t * 48f,
                r = 0.98f, g = 0.72f, b = 0.22f, a = 0.85f
            )
            val patrolX = e.x + sin(t * 0.9f + e.z) * (e.patrolRadius * 0.45f)
            val patrolZ = e.z + cos(t * 0.9f + e.x) * (e.patrolRadius * 0.45f)
            drawEnemyCreature(
                x = patrolX, z = patrolZ,
                yaw = t * 25f,
                bob = abs(sin(t * 3f)) * 0.12f,
                school = e.enemy.school,
                scale = if (e.enemy.isBoss) 1.45f else 1.0f
            )
        }

        // 7. Player Wizard
        val walkBob = abs(sin(gameState.walkCycle)) * 0.12f
        drawWizardCharacter(
            x = gameState.playerX,
            z = gameState.playerZ,
            yaw = gameState.playerYaw,
            bob = walkBob,
            school = gameState.playerSchool,
            scale = 1.0f
        )
    }

    private fun renderDuelArena(t: Float) {
        GLES20.glClearColor(0.07f, 0.05f, 0.19f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        Matrix.setLookAtM(
            viewMatrix, 0,
            0f, 3.6f, 8.2f,
            0f, 1.1f, 0f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // Stone arena floor
        drawMesh(
            cylinderMesh,
            x = 0f, y = -0.25f, z = 0f,
            sx = 6.2f, sy = 0.5f, sz = 6.2f,
            r = 0.17f, g = 0.15f, b = 0.34f
        )

        // Arcane Duel Circle Rings
        drawMesh(
            ringMesh,
            x = 0f, y = 0.03f, z = 0f,
            sx = 5.2f, sy = 1f, sz = 5.2f,
            rotY = t * 18f,
            r = 0.96f, g = 0.78f, b = 0.30f, a = 0.92f
        )
        drawMesh(
            ringMesh,
            x = 0f, y = 0.04f, z = 0f,
            sx = 3.8f, sy = 1f, sz = 3.8f,
            rotY = -t * 24f,
            r = 0.35f, g = 0.78f, b = 0.98f, a = 0.85f
        )

        // Player Wizard on Left Sigil
        drawWizardCharacter(
            x = -2.5f, z = 0.4f, yaw = 90f,
            bob = sin(t * 2.5f) * 0.05f,
            school = gameState.playerSchool,
            scale = 1.15f
        )

        // Enemy on Right Sigil
        drawEnemyCreature(
            x = 2.5f, z = -0.3f, yaw = -90f,
            bob = sin(t * 3.0f) * 0.08f,
            school = gameState.duelEnemySchool,
            scale = if (gameState.duelEnemyIsBoss) 1.55f else 1.2f
        )

        // Spell Projectile Animation across Duel Circle
        val p = gameState.projectileProgress
        if (p in 0f..1f) {
            val startX = if (gameState.projectileFromPlayer) -2.2f else 2.2f
            val endX = if (gameState.projectileFromPlayer) 2.2f else -2.2f
            val currX = startX + (endX - startX) * p
            val arcY = 1.4f + sin(p * PI.toFloat()) * 1.3f
            val sc = gameState.projectileSchool
            drawMesh(
                diamondMesh,
                x = currX, y = arcY, z = 0f,
                sx = 0.55f, sy = 0.55f, sz = 0.55f,
                rotY = t * 240f,
                r = sc.r, g = sc.g, b = sc.b
            )
            gameState.projectileProgress = if (p + 0.035f > 1f) -1f else p + 0.035f
        }
    }

    private fun drawWizardCharacter(
        x: Float,
        z: Float,
        yaw: Float,
        bob: Float,
        school: MagicSchool,
        scale: Float
    ) {
        // Robe body
        drawMesh(
            cylinderMesh,
            x = x, y = (0.65f + bob) * scale, z = z,
            sx = 0.42f * scale, sy = 1.25f * scale, sz = 0.42f * scale,
            rotY = yaw,
            r = school.r, g = school.g, b = school.b
        )
        // Head
        drawMesh(
            boxMesh,
            x = x, y = (1.48f + bob) * scale, z = z,
            sx = 0.42f * scale, sy = 0.42f * scale, sz = 0.42f * scale,
            rotY = yaw,
            r = 0.94f, g = 0.80f, b = 0.70f
        )
        // Hat brim
        drawMesh(
            cylinderMesh,
            x = x, y = (1.72f + bob) * scale, z = z,
            sx = 0.52f * scale, sy = 0.08f * scale, sz = 0.52f * scale,
            rotY = yaw,
            r = school.r * 0.7f, g = school.g * 0.7f, b = school.b * 0.7f
        )
        // Pointed Wizard Hat
        drawMesh(
            coneMesh,
            x = x, y = (2.05f + bob) * scale, z = z,
            sx = 0.34f * scale, sy = 0.65f * scale, sz = 0.34f * scale,
            rotY = yaw,
            r = school.r, g = school.g, b = school.b
        )
        // Orbiting Wand Crystal
        val wandX = x + cos(Math.toRadians(yaw.toDouble())).toFloat() * 0.58f * scale
        val wandZ = z - sin(Math.toRadians(yaw.toDouble())).toFloat() * 0.58f * scale
        drawMesh(
            diamondMesh,
            x = wandX, y = (1.15f + bob) * scale, z = wandZ,
            sx = 0.16f * scale, sy = 0.28f * scale, sz = 0.16f * scale,
            rotY = yaw * 2f,
            r = 0.98f, g = 0.84f, b = 0.32f
        )
    }

    private fun drawEnemyCreature(
        x: Float,
        z: Float,
        yaw: Float,
        bob: Float,
        school: MagicSchool,
        scale: Float
    ) {
        drawMesh(
            boxMesh,
            x = x, y = (0.72f + bob) * scale, z = z,
            sx = 0.68f * scale, sy = 1.25f * scale, sz = 0.52f * scale,
            rotY = yaw,
            r = school.r * 0.82f, g = school.g * 0.82f, b = school.b * 0.82f
        )
        drawMesh(
            diamondMesh,
            x = x, y = (1.72f + bob) * scale, z = z,
            sx = 0.45f * scale, sy = 0.52f * scale, sz = 0.45f * scale,
            rotY = yaw,
            r = 0.96f, g = 0.26f, b = 0.36f
        )
    }

    private fun drawMesh(
        mesh: MeshData,
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotY: Float = 0f,
        r: Float,
        g: Float,
        b: Float,
        a: Float = 1f
    ) {
        Matrix.setIdentityM(modelMatrix, 0)
        Matrix.translateM(modelMatrix, 0, x, y, z)
        if (rotY != 0f) Matrix.rotateM(modelMatrix, 0, rotY, 0f, 1f, 0f)
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
        Matrix.multiplyMM(mvpMatrix, 0, vpMatrix, 0, modelMatrix, 0)

        GLES20.glUniformMatrix4fv(uMvpMatrixLoc, 1, false, mvpMatrix, 0)
        GLES20.glUniformMatrix4fv(uModelMatrixLoc, 1, false, modelMatrix, 0)
        GLES20.glUniform4f(uColorLoc, r, g, b, a)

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

    private fun createBoxMesh(): MeshData {
        val v = mutableListOf<Float>()
        val h = 0.5f
        // Front (+Z)
        v.addTri(-h, -h, h, h, -h, h, h, h, h, 0f, 0f, 1f)
        v.addTri(-h, -h, h, h, h, h, -h, h, h, 0f, 0f, 1f)
        // Back (-Z)
        v.addTri(h, -h, -h, -h, -h, -h, -h, h, -h, 0f, 0f, -1f)
        v.addTri(h, -h, -h, -h, h, -h, h, h, -h, 0f, 0f, -1f)
        // Top (+Y)
        v.addTri(-h, h, h, h, h, h, h, h, -h, 0f, 1f, 0f)
        v.addTri(-h, h, h, h, h, -h, -h, h, -h, 0f, 1f, 0f)
        // Bottom (-Y)
        v.addTri(-h, -h, -h, h, -h, -h, h, -h, h, 0f, -1f, 0f)
        v.addTri(-h, -h, -h, h, -h, h, -h, -h, h, 0f, -1f, 0f)
        // Right (+X)
        v.addTri(h, -h, h, h, -h, -h, h, h, -h, 1f, 0f, 0f)
        v.addTri(h, -h, h, h, h, -h, h, h, h, 1f, 0f, 0f)
        // Left (-X)
        v.addTri(-h, -h, -h, -h, -h, h, -h, h, h, -1f, 0f, 0f)
        v.addTri(-h, -h, -h, -h, h, h, -h, h, -h, -1f, 0f, 0f)
        return toMesh(v)
    }

    private fun createCylinderMesh(segments: Int): MeshData {
        val v = mutableListOf<Float>()
        val step = (2.0 * PI / segments).toFloat()
        for (i in 0 until segments) {
            val a1 = i * step
            val a2 = (i + 1) * step
            val x1 = cos(a1); val z1 = sin(a1)
            val x2 = cos(a2); val z2 = sin(a2)
            // Side quads (CCW outer)
            v.addTri(x1, -0.5f, z1, x2, -0.5f, z2, x2, 0.5f, z2, x1, 0f, z1)
            v.addTri(x1, -0.5f, z1, x2, 0.5f, z2, x1, 0.5f, z1, x1, 0f, z1)
            // Top cap
            v.addTri(0f, 0.5f, 0f, x2, 0.5f, z2, x1, 0.5f, z1, 0f, 1f, 0f)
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
            v.addTri(x1, -0.5f, z1, x2, -0.5f, z2, 0f, 0.5f, 0f, (x1 + x2) * 0.5f, 0.5f, (z1 + z2) * 0.5f)
            v.addTri(0f, -0.5f, 0f, x1, -0.5f, z1, x2, -0.5f, z2, 0f, -1f, 0f)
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
            v.addTri(x1, 0f, z1, x2, 0f, z2, 0f, 1f, 0f, x1 + x2, 0.6f, z1 + z2)
            v.addTri(x2, 0f, z2, x1, 0f, z1, 0f, -1f, 0f, x1 + x2, -0.6f, z1 + z2)
        }
        return toMesh(v)
    }
}
