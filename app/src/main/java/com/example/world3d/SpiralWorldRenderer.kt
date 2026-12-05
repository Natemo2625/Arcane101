package com.example.world3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.MagicSchool
import com.example.model.SpiralZone
import com.example.model.SpellKind
import com.example.model.WizardAppearance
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
    private val gameState: WorldGameState,
    private val isPreviewWidget: Boolean = false
) : GLSurfaceView.Renderer {

    private var programId = 0
    private var aPositionLoc = 0
    private var aNormalLoc = 0
    private var uMvpMatrixLoc = 0
    private var uModelMatrixLoc = 0
    private var uColorLoc = 0
    private var uLightDirLoc = 0
    private var uCameraPosLoc = 0
    private var uEmissiveLoc = 0
    private var uFogColorLoc = 0

    private val projMatrix = FloatArray(16)
    private val viewMatrix = FloatArray(16)
    private val vpMatrix = FloatArray(16)
    private val modelMatrix = FloatArray(16)
    private val mvpMatrix = FloatArray(16)

    private lateinit var boxMesh: MeshData
    private lateinit var cylinderMesh: MeshData
    private lateinit var skirtMesh: MeshData
    private lateinit var coneMesh: MeshData
    private lateinit var sphereMesh: MeshData
    private lateinit var ringMesh: MeshData
    private lateinit var diamondMesh: MeshData

    private var startTimeNs = System.nanoTime()
    private var lastFrameNs = System.nanoTime()

    private class MeshData(val buffer: FloatBuffer, val vertexCount: Int)

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_CULL_FACE)
        GLES20.glCullFace(GLES20.GL_BACK)
        GLES20.glFrontFace(GLES20.GL_CCW)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)

        val vertexShaderCode = """
            uniform mat4 uMVPMatrix;
            uniform mat4 uModelMatrix;
            attribute vec3 aPosition;
            attribute vec3 aNormal;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying float vDepth;
            void main() {
                vec4 worldPos = uModelMatrix * vec4(aPosition, 1.0);
                gl_Position = uMVPMatrix * vec4(aPosition, 1.0);
                vNormal = normalize((uModelMatrix * vec4(aNormal, 0.0)).xyz);
                vWorldPos = worldPos.xyz;
                vDepth = gl_Position.z;
            }
        """.trimIndent()

        val fragmentShaderCode = """
            precision mediump float;
            uniform vec4 uColor;
            uniform vec3 uLightDir;
            uniform vec3 uCameraPos;
            uniform float uEmissive;
            uniform vec3 uFogColor;
            varying vec3 vNormal;
            varying vec3 vWorldPos;
            varying float vDepth;
            void main() {
                vec3 N = normalize(vNormal);
                vec3 L = normalize(uLightDir);
                vec3 V = normalize(uCameraPos - vWorldPos);
                vec3 H = normalize(L + V);

                float hemi = N.y * 0.5 + 0.5;
                vec3 ambient = mix(vec3(0.22, 0.20, 0.30), vec3(0.42, 0.44, 0.56), hemi);
                float diff = max(dot(N, L), 0.0);
                float spec = pow(max(dot(N, H), 0.0), 22.0) * 0.24;
                float fresnel = pow(1.0 - max(dot(N, V), 0.0), 3.0) * 0.16;

                vec3 lit = uColor.rgb * (ambient + diff * 0.72 + uEmissive) + vec3(spec + fresnel);
                float fogFactor = clamp((vDepth - 22.0) / 40.0, 0.0, 0.58);
                gl_FragColor = vec4(mix(lit, uFogColor, fogFactor), uColor.a);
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

        boxMesh = createBoxMesh()
        cylinderMesh = createTaperedCylinderMesh(18, 1.0f, 1.0f)
        skirtMesh = createTaperedCylinderMesh(18, 0.58f, 1.0f)
        coneMesh = createConeMesh(18)
        sphereMesh = createSphereMesh(16, 10)
        ringMesh = createRingMesh(32, 0.78f, 1.0f)
        diamondMesh = createDiamondMesh()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        GLES20.glViewport(0, 0, width, height)
        val ratio = width.toFloat() / height.coerceAtLeast(1).toFloat()
        Matrix.perspectiveM(projMatrix, 0, if (isPreviewWidget) 42f else 52f, ratio, 0.4f, 110f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowNs = System.nanoTime()
        val elapsedSec = (nowNs - startTimeNs) / 1_000_000_000f
        val dtSec = ((nowNs - lastFrameNs) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
        lastFrameNs = nowNs

        val zone = gameState.zone
        val sky = zone.skyBottom

        if (isPreviewWidget) {
            GLES20.glClearColor(0.08f, 0.06f, 0.20f, 1f)
        } else {
            GLES20.glClearColor(sky.first, sky.second, sky.third, 1f)
        }
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(programId)
        GLES20.glUniform3f(uLightDirLoc, 0.48f, 0.88f, 0.42f)
        GLES20.glUniform3f(uFogColorLoc, sky.first, sky.second, sky.third)

        if (isPreviewWidget) {
            renderCharacterPreview(elapsedSec)
        } else if (gameState.duelMode) {
            renderDuelArena(elapsedSec, dtSec)
        } else {
            renderWorldExploration(elapsedSec)
        }
    }

    private fun renderCharacterPreview(t: Float) {
        val camX = 0f
        val camY = 1.65f
        val camZ = 3.85f
        GLES20.glUniform3f(uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(uFogColorLoc, 0.08f, 0.06f, 0.20f)
        Matrix.setLookAtM(viewMatrix, 0, camX, camY, camZ, 0f, 1.15f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        val school = gameState.previewSchool
        val app = gameState.previewAppearance

        // Pedestal
        drawMesh(
            cylinderMesh,
            x = 0f, y = -0.14f, z = 0f,
            sx = 1.25f, sy = 0.28f, sz = 1.25f,
            r = 0.18f, g = 0.16f, b = 0.34f
        )
        drawMesh(
            ringMesh,
            x = 0f, y = 0.03f, z = 0f,
            sx = 1.45f, sy = 1f, sz = 1.45f,
            rotY = t * 28f,
            r = school.r, g = school.g, b = school.b, a = 0.9f, emissive = 0.45f
        )

        val spinYaw = (t * 36f) % 360f
        drawHumanWizard(
            x = 0f, z = 0f, yaw = spinYaw,
            walkPhase = 0f,
            idleBob = sin(t * 2.2f) * 0.03f,
            school = school,
            appearance = app,
            scale = 1.08f,
            timeSec = t
        )
    }

    private fun renderWorldExploration(t: Float) {
        val zone = gameState.zone
        val content = WorldData.getZoneContent(zone)

        val yawRad = Math.toRadians(gameState.cameraYaw.toDouble())
        val pitchRad = Math.toRadians(gameState.cameraPitch.toDouble())
        val camDist = 8.6f
        val camX = gameState.playerX + (sin(yawRad) * cos(pitchRad) * camDist).toFloat()
        val camY = (sin(pitchRad) * camDist).toFloat() + 1.85f
        val camZ = gameState.playerZ + (cos(yawRad) * cos(pitchRad) * camDist).toFloat()
        GLES20.glUniform3f(uCameraPosLoc, camX, camY, camZ)

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            gameState.playerX, 1.15f, gameState.playerZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // 1. Ground tiles, stone curbs & crossroads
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
                if (isPath && (gx != 0 || gz != 0)) {
                    // Subtle paving stones & curbs
                    val stoneTint = if ((gx + gz) % 2 == 0) 1.07f else 0.93f
                    drawMesh(
                        boxMesh,
                        x = gx * 5f, y = 0.02f, z = gz * 5f,
                        sx = 3.2f, sy = 0.05f, sz = 3.2f,
                        r = (zone.pathColor.first * stoneTint).coerceAtMost(1f),
                        g = (zone.pathColor.second * stoneTint).coerceAtMost(1f),
                        b = (zone.pathColor.third * stoneTint).coerceAtMost(1f)
                    )
                }
            }
        }

        // Central Starfall Fountain (Starfall Plaza) or Rune Mosaic
        if (zone == SpiralZone.WIZARD_COMMONS) {
            drawPlazaFountain(t)
        } else {
            drawMesh(
                ringMesh,
                x = 0f, y = 0.04f, z = 0f,
                sx = 4.2f, sy = 1f, sz = 4.2f,
                rotY = t * 14f,
                r = 0.96f, g = 0.78f, b = 0.32f, a = 0.85f, emissive = 0.35f
            )
        }

        // 2. Detailed Academy Buildings & Spires
        for (b in content.buildings) {
            drawDetailedBuilding(b, t)
        }

        // 3. Trees & Lantern Posts framing the pathways
        drawZoneScenery(zone, t)

        // 4. Ornate Astral Zone Portals
        for (p in content.portals) {
            val isQuestTarget = gameState.questBeaconActive &&
                hypotSq(p.x - gameState.questBeaconX, p.z - gameState.questBeaconZ) < 1.5f
            drawPortalArchway(p.x, p.z, t, isQuestTarget)
        }

        // 5. Floating Health & Mana Wisps
        val nowMs = System.currentTimeMillis()
        for (w in content.wisps) {
            if (!gameState.isWispCollected(w.id, nowMs)) {
                val bob = sin(t * 3f + w.x) * 0.22f
                drawMesh(
                    sphereMesh,
                    x = w.x, y = 0.95f + bob, z = w.z,
                    sx = 0.26f, sy = 0.26f, sz = 0.26f,
                    r = if (w.isHealth) 0.95f else 0.24f,
                    g = if (w.isHealth) 0.24f else 0.78f,
                    b = if (w.isHealth) 0.32f else 0.98f,
                    emissive = 0.65f
                )
                drawMesh(
                    ringMesh,
                    x = w.x, y = 0.95f + bob, z = w.z,
                    sx = 0.42f, sy = 1f, sz = 0.42f,
                    rotY = t * 90f,
                    r = if (w.isHealth) 1.0f else 0.45f,
                    g = if (w.isHealth) 0.48f else 0.92f,
                    b = if (w.isHealth) 0.52f else 1.0f,
                    a = 0.75f, emissive = 0.4f
                )
            }
        }

        // 6. Human NPCs
        for (npc in content.npcs) {
            val dx = gameState.playerX - npc.x
            val dz = gameState.playerZ - npc.z
            val facePlayerYaw = Math.toDegrees(kotlin.math.atan2(dx.toDouble(), dz.toDouble())).toFloat()
            drawHumanWizard(
                x = npc.x, z = npc.z,
                yaw = facePlayerYaw,
                walkPhase = 0f,
                idleBob = sin(t * 2f + npc.x) * 0.025f,
                school = npc.school,
                appearance = npc.appearance,
                scale = 1.05f,
                timeSec = t
            )
            // Quest / Shop marker diamond above NPC
            drawMesh(
                diamondMesh,
                x = npc.x, y = 2.85f + sin(t * 3.5f) * 0.14f, z = npc.z,
                sx = 0.22f, sy = 0.34f, sz = 0.22f,
                rotY = t * 90f,
                r = 0.98f, g = 0.82f, b = 0.25f, emissive = 0.55f
            )
        }

        // 7. Duel Circles & Detailed Roaming Enemies
        for (e in content.enemies) {
            val isQuestTarget = gameState.questBeaconActive &&
                hypotSq(e.x - gameState.questBeaconX, e.z - gameState.questBeaconZ) < 1.5f
            drawMesh(
                ringMesh,
                x = e.x, y = 0.05f, z = e.z,
                sx = 2.65f, sy = 1f, sz = 2.65f,
                rotY = t * 32f,
                r = if (isQuestTarget) 0.98f else 0.92f,
                g = if (isQuestTarget) 0.82f else 0.25f,
                b = if (isQuestTarget) 0.22f else 0.35f,
                a = 0.90f, emissive = 0.45f
            )
            drawMesh(
                ringMesh,
                x = e.x, y = 0.06f, z = e.z,
                sx = 1.75f, sy = 1f, sz = 1.75f,
                rotY = -t * 48f,
                r = 0.98f, g = 0.72f, b = 0.22f, a = 0.85f, emissive = 0.4f
            )
            val patrolX = e.x + sin(t * 0.9f + e.z) * (e.patrolRadius * 0.45f)
            val patrolZ = e.z + cos(t * 0.9f + e.x) * (e.patrolRadius * 0.45f)
            drawEnemyCreature(
                x = patrolX, z = patrolZ,
                yaw = t * 28f,
                bob = abs(sin(t * 3f)) * 0.10f,
                enemyId = e.enemy.id,
                school = e.enemy.school,
                isBoss = e.enemy.isBoss,
                scale = if (e.enemy.isBoss) 1.38f else 1.0f,
                t = t
            )
        }

        // 8. 3D Quest Waypoint Pillar Beacon
        if (gameState.questBeaconActive) {
            val pulse = 1.0f + sin(t * 4.5f) * 0.18f
            drawMesh(
                ringMesh,
                x = gameState.questBeaconX, y = 0.09f, z = gameState.questBeaconZ,
                sx = 3.1f * pulse, sy = 1f, sz = 3.1f * pulse,
                rotY = t * 60f,
                r = 0.99f, g = 0.86f, b = 0.24f, a = 0.92f, emissive = 0.7f
            )
            drawMesh(
                diamondMesh,
                x = gameState.questBeaconX, y = 3.55f + sin(t * 3.5f) * 0.25f, z = gameState.questBeaconZ,
                sx = 0.38f, sy = 0.62f, sz = 0.38f,
                rotY = t * 110f,
                r = 1.0f, g = 0.88f, b = 0.25f, emissive = 0.8f
            )
        }

        // 9. Human Player Wizard + Equipped Companion Pet
        val idleBob = sin(t * 2.4f) * 0.02f
        drawHumanWizard(
            x = gameState.playerX,
            z = gameState.playerZ,
            yaw = gameState.playerYaw,
            walkPhase = gameState.walkCycle,
            idleBob = idleBob,
            school = gameState.playerSchool,
            appearance = gameState.playerAppearance,
            scale = 1.0f,
            timeSec = t
        )
        drawCompanionPet(
            playerX = gameState.playerX,
            playerZ = gameState.playerZ,
            playerYaw = gameState.playerYaw,
            petId = gameState.equippedPetId,
            t = t
        )
    }

    private fun renderDuelArena(t: Float, dtSec: Float) {
        GLES20.glClearColor(0.07f, 0.05f, 0.19f, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)

        // Advance duel animation timeline smoothly with dtSec
        if (gameState.duelAnimActive && gameState.duelAnimProgress >= 0f) {
            val duration = if (gameState.duelAnimFizzled) 0.85f else 1.18f
            val next = gameState.duelAnimProgress + (dtSec / duration)
            if (next >= 1f) {
                gameState.clearDuelAnim()
            } else {
                gameState.duelAnimProgress = next
            }
        }

        val animActive = gameState.duelAnimActive && gameState.duelAnimProgress in 0f..1f
        val p = gameState.duelAnimProgress
        val fromPlayer = gameState.duelAnimFromPlayer
        val kind = gameState.duelAnimKind
        val fizzled = gameState.duelAnimFizzled
        val isOffensive = kind == SpellKind.DAMAGE ||
            kind == SpellKind.AOE_DAMAGE ||
            kind == SpellKind.DOT ||
            kind == SpellKind.DRAIN ||
            kind == SpellKind.TRAP ||
            kind == SpellKind.WEAKNESS

        // Camera impact shake on heavy impacts (p in 0.66..0.85)
        val isHeavyHit = animActive && !fizzled && isOffensive && p in 0.66f..0.85f &&
            (gameState.duelAnimAmount >= 180 || kind == SpellKind.AOE_DAMAGE)
        val shakeMag = if (isHeavyHit) sin((p - 0.66f) * 85f) * 0.14f else 0f

        val camX = shakeMag
        val camY = 3.6f + abs(shakeMag) * 0.4f
        val camZ = 8.2f
        GLES20.glUniform3f(uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(uFogColorLoc, 0.07f, 0.05f, 0.19f)

        Matrix.setLookAtM(
            viewMatrix, 0,
            camX, camY, camZ,
            shakeMag * 0.5f, 1.1f, 0f,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(vpMatrix, 0, projMatrix, 0, viewMatrix, 0)

        // Tiered Stone Arena Floor
        drawMesh(
            cylinderMesh,
            x = 0f, y = -0.35f, z = 0f,
            sx = 7.0f, sy = 0.4f, sz = 7.0f,
            r = 0.14f, g = 0.12f, b = 0.28f
        )
        drawMesh(
            cylinderMesh,
            x = 0f, y = -0.15f, z = 0f,
            sx = 5.8f, sy = 0.3f, sz = 5.8f,
            r = 0.21f, g = 0.18f, b = 0.38f
        )

        // Arcane Duel Circle Rings
        drawMesh(
            ringMesh,
            x = 0f, y = 0.03f, z = 0f,
            sx = 5.2f, sy = 1f, sz = 5.2f,
            rotY = t * 18f,
            r = 0.96f, g = 0.78f, b = 0.30f, a = 0.92f, emissive = 0.45f
        )
        drawMesh(
            ringMesh,
            x = 0f, y = 0.04f, z = 0f,
            sx = 3.8f, sy = 1f, sz = 3.8f,
            rotY = -t * 24f,
            r = 0.35f, g = 0.78f, b = 0.98f, a = 0.85f, emissive = 0.4f
        )

        // Compute caster pose & hit recoil curves
        val castBell = if (animActive && p <= 0.40f) sin((p / 0.40f) * PI.toFloat()) else 0f
        val hitBell = if (animActive && !fizzled && isOffensive && p >= 0.66f) {
            sin(((p - 0.66f) / 0.34f) * PI.toFloat())
        } else 0f

        val playerCastPose = if (fromPlayer) castBell else 0f
        val enemyCastPose = if (!fromPlayer) castBell else 0f
        val playerHitRecoil = if (!fromPlayer) hitBell else 0f
        val enemyHitRecoil = if (fromPlayer) hitBell else 0f

        val playerX = -2.4f - playerHitRecoil * 0.42f
        val playerZ = 0.4f
        val enemyX = 2.4f + enemyHitRecoil * 0.42f
        val enemyZ = -0.3f

        // Player Human Wizard on Left Sigil
        drawHumanWizard(
            x = playerX, z = playerZ, yaw = 90f,
            walkPhase = 0f,
            idleBob = sin(t * 2.5f) * 0.04f,
            school = gameState.playerSchool,
            appearance = gameState.playerAppearance,
            scale = 1.12f,
            timeSec = t,
            castPose = playerCastPose,
            hitRecoil = playerHitRecoil
        )

        // Enemy on Right Sigil
        drawEnemyCreature(
            x = enemyX, z = enemyZ, yaw = -90f,
            bob = sin(t * 3.0f) * 0.08f,
            enemyId = gameState.duelEnemyId,
            school = gameState.duelEnemySchool,
            isBoss = gameState.duelEnemyIsBoss,
            scale = if (gameState.duelEnemyIsBoss) 1.48f else 1.18f,
            t = t,
            castPose = enemyCastPose,
            hitRecoil = enemyHitRecoil
        )

        // 3-Phase Spell Cast, Travel, Aura & Impact VFX
        if (animActive) {
            drawDuelSpellEffects(
                p = p,
                t = t,
                fromPlayer = fromPlayer,
                playerX = playerX,
                playerZ = playerZ,
                enemyX = enemyX,
                enemyZ = enemyZ,
                school = gameState.duelAnimSchool,
                kind = kind,
                fizzled = fizzled
            )
        }
    }

    private fun drawDuelSpellEffects(
        p: Float,
        t: Float,
        fromPlayer: Boolean,
        playerX: Float,
        playerZ: Float,
        enemyX: Float,
        enemyZ: Float,
        school: MagicSchool,
        kind: SpellKind,
        fizzled: Boolean
    ) {
        val casterX = if (fromPlayer) playerX else enemyX
        val casterZ = if (fromPlayer) playerZ else enemyZ
        val targetX = if (fromPlayer) enemyX else playerX
        val targetZ = if (fromPlayer) enemyZ else playerZ
        val sr = school.r
        val sg = school.g
        val sb = school.b

        // Phase 1: School Magic Sigil & Rising Sparkles beneath Caster (0.0 .. 0.40)
        if (p <= 0.42f) {
            val sigilP = (p / 0.42f).coerceIn(0f, 1f)
            val sigilAlpha = sin(sigilP * PI.toFloat())
            val sigilScale = 1.35f + sigilP * 0.65f
            drawMesh(
                ringMesh,
                x = casterX, y = 0.08f, z = casterZ,
                sx = sigilScale, sy = 1f, sz = sigilScale,
                rotY = t * 180f,
                r = sr, g = sg, b = sb, a = sigilAlpha * 0.92f, emissive = 0.85f
            )
            drawMesh(
                ringMesh,
                x = casterX, y = 0.14f + sigilP * 1.4f, z = casterZ,
                sx = sigilScale * 0.72f, sy = 1f, sz = sigilScale * 0.72f,
                rotY = -t * 220f,
                r = 1f, g = 0.90f, b = 0.45f, a = sigilAlpha * 0.8f, emissive = 0.8f
            )
            for (i in 0 until 4) {
                val ang = t * 6f + i * 1.57f
                val mx = casterX + cos(ang) * 0.85f
                val mz = casterZ + sin(ang) * 0.85f
                val my = 0.35f + ((sigilP + i * 0.2f) % 1f) * 1.9f
                drawMesh(
                    diamondMesh,
                    x = mx, y = my, z = mz,
                    sx = 0.12f, sy = 0.20f, sz = 0.12f,
                    rotY = t * 240f,
                    r = sr, g = sg, b = sb, a = sigilAlpha, emissive = 0.9f
                )
            }
        }

        // FIZZLE: Sputtering gray smoke clouds & misfire sparks above caster
        if (fizzled) {
            if (p >= 0.20f) {
                val fp = ((p - 0.20f) / 0.80f).coerceIn(0f, 1f)
                val fade = (1f - fp).coerceIn(0f, 1f)
                for (i in 0 until 5) {
                    val ang = i * 1.25f + fp * 4f
                    val ox = cos(ang) * (0.3f + fp * 0.85f)
                    val oz = sin(ang) * (0.3f + fp * 0.85f)
                    val oy = 1.9f + fp * 1.25f + (i % 2) * 0.22f
                    drawMesh(
                        sphereMesh,
                        x = casterX + ox, y = oy, z = casterZ + oz,
                        sx = 0.22f * (1f - fp * 0.35f), sy = 0.18f, sz = 0.22f * (1f - fp * 0.35f),
                        r = 0.42f, g = 0.40f, b = 0.46f, a = fade * 0.85f, emissive = 0.15f
                    )
                }
                drawMesh(
                    diamondMesh,
                    x = casterX, y = 2.4f + fp * 0.6f, z = casterZ,
                    sx = 0.24f, sy = 0.24f, sz = 0.24f,
                    rotY = t * 300f,
                    r = 1.0f, g = 0.25f, b = 0.20f, a = fade, emissive = 0.85f
                )
            }
            return
        }

        // Self-Buffs & Heals: BLADE, SHIELD, HEAL, HOT manifest visibly on the caster
        if (kind == SpellKind.BLADE || kind == SpellKind.SHIELD || kind == SpellKind.HEAL || kind == SpellKind.HOT) {
            if (p >= 0.20f) {
                val bp = ((p - 0.20f) / 0.80f).coerceIn(0f, 1f)
                val fade = sin(bp * PI.toFloat()).coerceIn(0f, 1f)
                when (kind) {
                    SpellKind.BLADE -> {
                        // Orbiting glowing school blades rising around caster
                        for (i in 0 until 3) {
                            val ang = t * 7.5f + i * 2.094f
                            val bx = casterX + cos(ang) * 0.95f
                            val bz = casterZ + sin(ang) * 0.95f
                            val by = 1.0f + bp * 1.35f
                            drawMesh(
                                diamondMesh,
                                x = bx, y = by, z = bz,
                                sx = 0.16f, sy = 0.42f, sz = 0.10f,
                                rotY = -ang * 57f,
                                r = sr, g = sg, b = sb, a = fade, emissive = 0.95f
                            )
                        }
                    }
                    SpellKind.SHIELD -> {
                        // Protective translucent dome & rotating shield panels
                        drawMesh(
                            sphereMesh,
                            x = casterX, y = 1.15f, z = casterZ,
                            sx = 1.15f, sy = 1.35f, sz = 1.15f,
                            r = sr, g = sg, b = sb, a = fade * 0.34f, emissive = 0.65f
                        )
                        drawMesh(
                            ringMesh,
                            x = casterX, y = 1.15f, z = casterZ,
                            sx = 1.45f, sy = 1f, sz = 1.45f,
                            rotY = t * 180f,
                            r = 0.65f, g = 0.92f, b = 1.0f, a = fade * 0.9f, emissive = 0.85f
                        )
                    }
                    else -> {
                        // HEAL / HOT: Emerald-gold healing light column & rising orbs
                        drawMesh(
                            cylinderMesh,
                            x = casterX, y = 1.25f, z = casterZ,
                            sx = 0.92f, sy = 2.5f, sz = 0.92f,
                            r = 0.25f, g = 0.96f, b = 0.56f, a = fade * 0.35f, emissive = 0.9f
                        )
                        for (i in 0 until 6) {
                            val ang = t * 5f + i * 1.05f
                            val hx = casterX + cos(ang) * 0.72f
                            val hz = casterZ + sin(ang) * 0.72f
                            val hy = 0.3f + ((bp * 1.5f + i * 0.18f) % 1f) * 2.4f
                            drawMesh(
                                sphereMesh,
                                x = hx, y = hy, z = hz,
                                sx = 0.14f, sy = 0.14f, sz = 0.14f,
                                r = 0.45f, g = 1.0f, b = 0.65f, a = fade, emissive = 0.95f
                            )
                        }
                    }
                }
            }
            return
        }

        // Phase 2: Offensive / Curse Spell Projectile Travel (0.26 .. 0.68)
        if (p in 0.24f..0.68f) {
            val tp = ((p - 0.24f) / 0.44f).coerceIn(0f, 1f)
            if (kind == SpellKind.AOE_DAMAGE) {
                // Sky-drop meteor / storm / blizzard descent onto target area
                val dropX = targetX
                val dropZ = targetZ
                val dropY = 5.4f - tp * 4.15f
                drawSchoolConstruct(dropX, dropY, dropZ, school, kind, t, scale = 1.55f)
                // Secondary descending shards around target
                for (i in 0 until 3) {
                    val ang = i * 2.09f + t * 3f
                    drawMesh(
                        coneMesh,
                        x = dropX + cos(ang) * 0.85f,
                        y = dropY + 0.6f + i * 0.35f,
                        z = dropZ + sin(ang) * 0.85f,
                        sx = 0.22f, sy = 0.65f, sz = 0.22f,
                        rotX = 180f,
                        r = sr, g = sg, b = sb, emissive = 0.9f
                    )
                }
                // Ground target warning ring
                drawMesh(
                    ringMesh,
                    x = targetX, y = 0.08f, z = targetZ,
                    sx = 1.85f * (1.25f - tp * 0.3f), sy = 1f, sz = 1.85f * (1.25f - tp * 0.3f),
                    rotY = t * 180f,
                    r = sr, g = sg, b = sb, a = 0.85f, emissive = 0.85f
                )
            } else {
                // Horizontal arcing 3D projectile + glowing trail orbs
                val currX = casterX + (targetX - casterX) * tp
                val currZ = casterZ + (targetZ - casterZ) * tp
                val currY = 1.35f + sin(tp * PI.toFloat()) * 1.15f
                drawSchoolConstruct(currX, currY, currZ, school, kind, t, scale = 1.15f)
                for (trail in 1..3) {
                    val tBack = (tp - trail * 0.075f).coerceAtLeast(0f)
                    val tx = casterX + (targetX - casterX) * tBack
                    val tz = casterZ + (targetZ - casterZ) * tBack
                    val ty = 1.35f + sin(tBack * PI.toFloat()) * 1.15f
                    val ts = (0.24f - trail * 0.05f).coerceAtLeast(0.06f)
                    drawMesh(
                        sphereMesh,
                        x = tx, y = ty, z = tz,
                        sx = ts, sy = ts, sz = ts,
                        r = sr, g = sg, b = sb, a = 0.72f - trail * 0.16f, emissive = 0.9f
                    )
                }
            }
        }

        // Phase 3: VISIBLE IMPACT BURST AT TARGET (0.66 .. 1.0)
        if (p >= 0.66f) {
            val hitP = ((p - 0.66f) / 0.34f).coerceIn(0f, 1f)
            val fade = (1f - hitP).coerceIn(0f, 1f)

            // Expanding ground shockwave ring
            val shockScale = 0.65f + hitP * 2.65f
            drawMesh(
                ringMesh,
                x = targetX, y = 0.10f, z = targetZ,
                sx = shockScale, sy = 1f, sz = shockScale,
                rotY = t * 210f,
                r = sr, g = sg, b = sb, a = fade * 0.95f, emissive = 0.95f
            )
            // Secondary torso-level impact ring
            drawMesh(
                ringMesh,
                x = targetX, y = 1.25f, z = targetZ,
                sx = 0.55f + hitP * 2.1f, sy = 1f, sz = 0.55f + hitP * 2.1f,
                rotY = -t * 250f, rotX = 35f,
                r = 1f, g = 0.92f, b = 0.52f, a = fade * 0.90f, emissive = 0.95f
            )
            // Bright central hit flash sphere
            val coreScale = (1f - hitP) * 0.92f + 0.18f
            drawMesh(
                sphereMesh,
                x = targetX, y = 1.25f, z = targetZ,
                sx = coreScale, sy = coreScale, sz = coreScale,
                r = 1.0f, g = 0.92f, b = 0.72f, a = fade * 0.85f, emissive = 1.0f
            )
            // 8 radiating 3D impact sparks exploding outward
            for (i in 0 until 8) {
                val ang = i * 0.7854f + 0.3f
                val dist = 0.25f + hitP * 1.85f
                val sx = targetX + cos(ang) * dist
                val sz = targetZ + sin(ang) * dist
                val sy = 1.25f + sin(hitP * PI.toFloat()) * (if (i % 2 == 0) 0.85f else -0.35f)
                drawMesh(
                    diamondMesh,
                    x = sx, y = sy, z = sz,
                    sx = 0.16f * fade + 0.04f, sy = 0.26f * fade + 0.05f, sz = 0.16f * fade + 0.04f,
                    rotY = t * 320f + i * 45f,
                    r = sr, g = sg, b = sb, a = fade, emissive = 0.95f
                )
            }

            // DRAIN spells visibly siphon soul-essence BACK from the target to the caster!
            if (kind == SpellKind.DRAIN) {
                val dp = hitP
                val drainX = targetX + (casterX - targetX) * dp
                val drainZ = targetZ + (casterZ - targetZ) * dp
                val drainY = 1.25f + sin(dp * PI.toFloat()) * 0.85f
                drawMesh(
                    sphereMesh,
                    x = drainX, y = drainY, z = drainZ,
                    sx = 0.28f, sy = 0.28f, sz = 0.28f,
                    r = 0.30f, g = 0.96f, b = 0.58f, a = 0.92f, emissive = 0.95f
                )
                drawMesh(
                    ringMesh,
                    x = drainX, y = drainY, z = drainZ,
                    sx = 0.52f, sy = 1f, sz = 0.52f,
                    rotY = t * 280f,
                    r = 0.85f, g = 0.35f, b = 0.98f, a = 0.85f, emissive = 0.9f
                )
            }
        }
    }

    private fun drawSchoolConstruct(
        x: Float,
        y: Float,
        z: Float,
        school: MagicSchool,
        kind: SpellKind,
        t: Float,
        scale: Float
    ) {
        val sr = school.r
        val sg = school.g
        val sb = school.b
        when (school) {
            MagicSchool.FIRE -> {
                drawMesh(sphereMesh, x, y, z, 0.34f * scale, 0.34f * scale, 0.34f * scale, r = 1.0f, g = 0.45f, b = 0.10f, emissive = 0.95f)
                drawMesh(coneMesh, x, y + 0.22f * scale, z, 0.38f * scale, 0.52f * scale, 0.38f * scale, rotY = t * 320f, r = 1.0f, g = 0.78f, b = 0.18f, emissive = 0.9f)
            }
            MagicSchool.ICE -> {
                drawMesh(diamondMesh, x, y, z, 0.32f * scale, 0.56f * scale, 0.32f * scale, rotY = t * 240f, rotX = 65f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.9f)
                drawMesh(ringMesh, x, y, z, 0.58f * scale, 1f, 0.58f * scale, rotY = -t * 200f, r = 0.85f, g = 0.98f, b = 1.0f, emissive = 0.8f)
            }
            MagicSchool.STORM -> {
                drawMesh(diamondMesh, x, y, z, 0.38f * scale, 0.58f * scale, 0.22f * scale, rotY = t * 360f, rotX = 45f, r = 0.75f, g = 0.42f, b = 1.0f, emissive = 0.95f)
                drawMesh(ringMesh, x, y, z, 0.68f * scale, 1f, 0.68f * scale, rotY = t * 300f, r = 1.0f, g = 0.90f, b = 0.22f, emissive = 0.9f)
            }
            MagicSchool.MYTH -> {
                drawMesh(boxMesh, x, y, z, 0.42f * scale, 0.42f * scale, 0.42f * scale, rotY = t * 220f, rotX = t * 140f, r = 0.96f, g = 0.78f, b = 0.22f, emissive = 0.85f)
                drawMesh(ringMesh, x, y, z, 0.66f * scale, 1f, 0.66f * scale, rotY = -t * 260f, r = 0.40f, g = 0.76f, b = 1.0f, emissive = 0.8f)
            }
            MagicSchool.LIFE -> {
                drawMesh(sphereMesh, x, y, z, 0.32f * scale, 0.32f * scale, 0.32f * scale, r = 0.28f, g = 0.92f, b = 0.48f, emissive = 0.9f)
                drawMesh(ringMesh, x, y, z, 0.62f * scale, 1f, 0.62f * scale, rotY = t * 220f, r = 0.98f, g = 0.86f, b = 0.35f, emissive = 0.85f)
            }
            MagicSchool.DEATH -> {
                drawMesh(sphereMesh, x, y, z, 0.32f * scale, 0.34f * scale, 0.32f * scale, r = 0.22f, g = 0.14f, b = 0.32f, emissive = 0.5f)
                drawMesh(ringMesh, x, y, z, 0.64f * scale, 1f, 0.64f * scale, rotY = t * 260f, r = 0.72f, g = 0.32f, b = 0.96f, emissive = 0.9f)
            }
            MagicSchool.BALANCE -> {
                drawMesh(sphereMesh, x, y, z, 0.34f * scale, 0.34f * scale, 0.34f * scale, r = sr, g = sg, b = sb, emissive = 0.9f)
                drawMesh(ringMesh, x, y, z, 0.68f * scale, 1f, 0.68f * scale, rotY = t * 260f, rotX = 30f, r = 1.0f, g = 0.86f, b = 0.28f, emissive = 0.9f)
            }
        }
        if (kind == SpellKind.TRAP || kind == SpellKind.WEAKNESS) {
            drawMesh(ringMesh, x, y, z, 0.75f * scale, 1f, 0.75f * scale, rotY = -t * 300f, r = 1.0f, g = 0.28f, b = 0.35f, emissive = 0.9f)
        }
    }

    private fun drawHumanWizard(
        x: Float,
        z: Float,
        yaw: Float,
        walkPhase: Float,
        idleBob: Float,
        school: MagicSchool,
        appearance: WizardAppearance,
        scale: Float,
        timeSec: Float,
        castPose: Float = 0f,
        hitRecoil: Float = 0f
    ) {
        val yawRad = Math.toRadians(yaw.toDouble())
        val fwdX = sin(yawRad).toFloat()
        val fwdZ = cos(yawRad).toFloat()
        val rightX = cos(yawRad).toFloat()
        val rightZ = -sin(yawRad).toFloat()

        val swing = sin(walkPhase) * 28f
        val bob = idleBob + abs(sin(walkPhase)) * 0.06f
        val skin = appearance.skinTone
        val hairCol = appearance.hairColor
        val trim = appearance.robeTrimColor
        val hitGlow = hitRecoil * 0.65f

        // Helper transforms a local offset (lx = right, ly = up, lz = forward) to world
        fun localX(lx: Float, lz: Float) = x + (rightX * lx + fwdX * (lz - hitRecoil * 0.14f)) * scale
        fun localZ(lx: Float, lz: Float) = z + (rightZ * lx + fwdZ * (lz - hitRecoil * 0.14f)) * scale
        fun localY(ly: Float) = (ly + bob) * scale

        // 1. Boots & Articulated Legs (swing opposite during walk)
        for (side in listOf(-1f, 1f)) {
            val legAngle = if (side < 0f) swing else -swing
            val legRad = Math.toRadians(legAngle.toDouble())
            val footFwd = sin(legRad).toFloat() * 0.24f
            // Leg trouser
            drawMesh(
                cylinderMesh,
                x = localX(side * 0.13f, footFwd * 0.5f),
                y = localY(0.32f),
                z = localZ(side * 0.13f, footFwd * 0.5f),
                sx = 0.085f * scale, sy = 0.42f * scale, sz = 0.085f * scale,
                rotY = yaw, rotX = legAngle,
                r = 0.16f, g = 0.16f, b = 0.22f
            )
            // Boot
            drawMesh(
                boxMesh,
                x = localX(side * 0.13f, footFwd + 0.04f),
                y = localY(0.08f),
                z = localZ(side * 0.13f, footFwd + 0.04f),
                sx = 0.15f * scale, sy = 0.14f * scale, sz = 0.24f * scale,
                rotY = yaw,
                r = 0.22f, g = 0.14f, b = 0.10f
            )
        }

        // 2. Flared Lower Robe Skirt + Trim Hem
        drawMesh(
            skirtMesh,
            x = localX(0f, 0f),
            y = localY(0.56f),
            z = localZ(0f, 0f),
            sx = 0.34f * scale, sy = 0.56f * scale, sz = 0.30f * scale,
            rotY = yaw,
            r = school.r * 0.85f, g = school.g * 0.85f, b = school.b * 0.85f
        )
        drawMesh(
            cylinderMesh,
            x = localX(0f, 0f),
            y = localY(0.30f),
            z = localZ(0f, 0f),
            sx = 0.35f * scale, sy = 0.06f * scale, sz = 0.31f * scale,
            rotY = yaw,
            r = trim.r, g = trim.g, b = trim.b
        )

        // 3. Belt & Gold Buckle
        drawMesh(
            cylinderMesh,
            x = localX(0f, 0f),
            y = localY(0.84f),
            z = localZ(0f, 0f),
            sx = 0.23f * scale, sy = 0.08f * scale, sz = 0.19f * scale,
            rotY = yaw,
            r = 0.24f, g = 0.16f, b = 0.10f
        )
        drawMesh(
            boxMesh,
            x = localX(0f, 0.19f),
            y = localY(0.84f),
            z = localZ(0f, 0.19f),
            sx = 0.10f * scale, sy = 0.08f * scale, sz = 0.04f * scale,
            rotY = yaw,
            r = 0.96f, g = 0.80f, b = 0.24f, emissive = 0.2f
        )

        // 4. Fitted Upper Torso Tunic + Shoulder Mantle/Cloak
        drawMesh(
            cylinderMesh,
            x = localX(0f, 0f),
            y = localY(1.12f),
            z = localZ(0f, 0f),
            sx = 0.22f * scale, sy = 0.50f * scale, sz = 0.17f * scale,
            rotY = yaw,
            r = school.r, g = school.g, b = school.b
        )
        // School Sash / Vest Front Panel
        drawMesh(
            boxMesh,
            x = localX(0f, 0.15f),
            y = localY(1.12f),
            z = localZ(0f, 0.15f),
            sx = 0.14f * scale, sy = 0.44f * scale, sz = 0.05f * scale,
            rotY = yaw,
            r = trim.r, g = trim.g, b = trim.b
        )
        // Back Flowing Cape
        drawMesh(
            boxMesh,
            x = localX(0f, -0.19f),
            y = localY(0.95f),
            z = localZ(0f, -0.19f),
            sx = 0.42f * scale, sy = 0.78f * scale, sz = 0.06f * scale,
            rotY = yaw, rotX = 10f + abs(swing) * 0.25f,
            r = trim.r * 0.88f, g = trim.g * 0.88f, b = trim.b * 0.88f
        )

        // 5. Shoulders, Articulated Arms, Hands & Wizard Staff (raises during castPose)
        for (side in listOf(-1f, 1f)) {
            val baseArmAngle = if (side < 0f) -swing else swing * 0.75f - 10f
            val armAngle = baseArmAngle - castPose * (if (side > 0f) 78f else 32f) + hitRecoil * 38f
            val armRad = Math.toRadians(armAngle.toDouble())
            val handFwd = -sin(armRad).toFloat() * 0.28f
            val handLift = castPose * (if (side > 0f) 0.42f else 0.18f)

            // Shoulder pauldron sphere
            drawMesh(
                sphereMesh,
                x = localX(side * 0.27f, 0f),
                y = localY(1.30f),
                z = localZ(side * 0.27f, 0f),
                sx = 0.11f * scale, sy = 0.11f * scale, sz = 0.11f * scale,
                r = trim.r, g = trim.g, b = trim.b, emissive = hitGlow
            )
            // Arm + Sleeve
            drawMesh(
                cylinderMesh,
                x = localX(side * 0.29f, handFwd * 0.5f),
                y = localY(1.06f + handLift * 0.5f),
                z = localZ(side * 0.29f, handFwd * 0.5f),
                sx = 0.075f * scale, sy = 0.44f * scale, sz = 0.075f * scale,
                rotY = yaw, rotX = armAngle,
                r = school.r, g = school.g, b = school.b, emissive = hitGlow
            )
            // Human Hand
            drawMesh(
                sphereMesh,
                x = localX(side * 0.29f, handFwd),
                y = localY(0.83f + handLift),
                z = localZ(side * 0.29f, handFwd),
                sx = 0.075f * scale, sy = 0.075f * scale, sz = 0.075f * scale,
                r = skin.r, g = skin.g, b = skin.b, emissive = hitGlow
            )
            // Staff in Right Hand (side > 0)
            if (side > 0f) {
                val staffX = localX(0.32f, handFwd + 0.12f)
                val staffZ = localZ(0.32f, handFwd + 0.12f)
                drawMesh(
                    cylinderMesh,
                    x = staffX,
                    y = localY(1.08f + handLift),
                    z = staffZ,
                    sx = 0.032f * scale, sy = 1.48f * scale, sz = 0.032f * scale,
                    rotY = yaw, rotX = 12f + castPose * 24f,
                    r = 0.42f, g = 0.26f, b = 0.14f
                )
                val gemScale = 1f + castPose * 0.75f
                drawMesh(
                    diamondMesh,
                    x = localX(0.32f, handFwd + 0.27f + castPose * 0.14f),
                    y = localY(1.86f + handLift * 1.15f),
                    z = localZ(0.32f, handFwd + 0.27f + castPose * 0.14f),
                    sx = 0.10f * scale * gemScale, sy = 0.17f * scale * gemScale, sz = 0.10f * scale * gemScale,
                    rotY = timeSec * (120f + castPose * 240f),
                    r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                    emissive = 0.75f + castPose * 0.25f
                )
            }
        }

        // 6. Neck & Smooth Human Head with Face (Eyes & Nose)
        drawMesh(
            cylinderMesh,
            x = localX(0f, 0f),
            y = localY(1.40f),
            z = localZ(0f, 0f),
            sx = 0.09f * scale, sy = 0.14f * scale, sz = 0.09f * scale,
            r = skin.r * 0.94f, g = skin.g * 0.94f, b = skin.b * 0.94f
        )
        // Human Head
        drawMesh(
            sphereMesh,
            x = localX(0f, 0f),
            y = localY(1.58f),
            z = localZ(0f, 0f),
            sx = 0.22f * scale, sy = 0.24f * scale, sz = 0.22f * scale,
            r = skin.r, g = skin.g, b = skin.b
        )
        // Nose
        drawMesh(
            sphereMesh,
            x = localX(0f, 0.22f),
            y = localY(1.56f),
            z = localZ(0f, 0.22f),
            sx = 0.035f * scale, sy = 0.04f * scale, sz = 0.04f * scale,
            r = skin.r * 0.92f, g = skin.g * 0.88f, b = skin.b * 0.86f
        )
        // Eyes + Eyebrows
        for (eyeSide in listOf(-1f, 1f)) {
            drawMesh(
                sphereMesh,
                x = localX(eyeSide * 0.08f, 0.19f),
                y = localY(1.61f),
                z = localZ(eyeSide * 0.08f, 0.19f),
                sx = 0.038f * scale, sy = 0.042f * scale, sz = 0.025f * scale,
                r = 0.98f, g = 0.98f, b = 0.99f, emissive = 0.15f
            )
            drawMesh(
                sphereMesh,
                x = localX(eyeSide * 0.08f, 0.21f),
                y = localY(1.61f),
                z = localZ(eyeSide * 0.08f, 0.21f),
                sx = 0.022f * scale, sy = 0.026f * scale, sz = 0.018f * scale,
                r = 0.12f, g = 0.14f, b = 0.20f
            )
            drawMesh(
                boxMesh,
                x = localX(eyeSide * 0.08f, 0.195f),
                y = localY(1.665f),
                z = localZ(eyeSide * 0.08f, 0.195f),
                sx = 0.065f * scale, sy = 0.018f * scale, sz = 0.02f * scale,
                rotY = yaw,
                r = hairCol.r, g = hairCol.g, b = hairCol.b
            )
        }

        // 7. 3D Sculpted Hairstyles (0..4)
        // Base Hair Cap
        drawMesh(
            sphereMesh,
            x = localX(0f, -0.02f),
            y = localY(1.64f),
            z = localZ(0f, -0.02f),
            sx = 0.235f * scale, sy = 0.21f * scale, sz = 0.235f * scale,
            r = hairCol.r, g = hairCol.g, b = hairCol.b
        )
        when (appearance.hairStyleIndex) {
            0 -> {
                // Short Tapered: back nape + slight sideburns
                drawMesh(
                    boxMesh,
                    x = localX(0f, -0.15f),
                    y = localY(1.56f),
                    z = localZ(0f, -0.15f),
                    sx = 0.30f * scale, sy = 0.18f * scale, sz = 0.16f * scale,
                    rotY = yaw,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
            }
            1 -> {
                // Long Flowing: back cascade + twin shoulder locks
                drawMesh(
                    boxMesh,
                    x = localX(0f, -0.16f),
                    y = localY(1.38f),
                    z = localZ(0f, -0.16f),
                    sx = 0.36f * scale, sy = 0.54f * scale, sz = 0.14f * scale,
                    rotY = yaw,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
                for (s in listOf(-1f, 1f)) {
                    drawMesh(
                        cylinderMesh,
                        x = localX(s * 0.19f, 0.02f),
                        y = localY(1.42f),
                        z = localZ(s * 0.19f, 0.02f),
                        sx = 0.07f * scale, sy = 0.42f * scale, sz = 0.07f * scale,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b
                    )
                }
            }
            2 -> {
                // Spiky Arcane Crest
                for (i in -2..2) {
                    drawMesh(
                        coneMesh,
                        x = localX(i * 0.07f, 0.04f - abs(i) * 0.03f),
                        y = localY(1.86f - abs(i) * 0.03f),
                        z = localZ(i * 0.07f, 0.04f - abs(i) * 0.03f),
                        sx = 0.07f * scale, sy = 0.22f * scale, sz = 0.07f * scale,
                        rotY = yaw, rotX = -15f,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b
                    )
                }
            }
            3 -> {
                // Twin Braids
                for (s in listOf(-1f, 1f)) {
                    drawMesh(
                        cylinderMesh,
                        x = localX(s * 0.21f, -0.03f),
                        y = localY(1.36f),
                        z = localZ(s * 0.21f, -0.03f),
                        sx = 0.06f * scale, sy = 0.48f * scale, sz = 0.06f * scale,
                        r = hairCol.r, g = hairCol.g, b = hairCol.b
                    )
                    drawMesh(
                        sphereMesh,
                        x = localX(s * 0.21f, -0.03f),
                        y = localY(1.13f),
                        z = localZ(s * 0.21f, -0.03f),
                        sx = 0.06f * scale, sy = 0.06f * scale, sz = 0.06f * scale,
                        r = trim.r, g = trim.g, b = trim.b
                    )
                }
            }
            else -> {
                // Side Swept Scholar
                drawMesh(
                    boxMesh,
                    x = localX(0.06f, 0.14f),
                    y = localY(1.70f),
                    z = localZ(0.06f, 0.14f),
                    sx = 0.24f * scale, sy = 0.10f * scale, sz = 0.14f * scale,
                    rotY = yaw + 18f,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
                drawMesh(
                    boxMesh,
                    x = localX(0f, -0.15f),
                    y = localY(1.50f),
                    z = localZ(0f, -0.15f),
                    sx = 0.32f * scale, sy = 0.28f * scale, sz = 0.15f * scale,
                    rotY = yaw,
                    r = hairCol.r, g = hairCol.g, b = hairCol.b
                )
            }
        }

        // 8. Customizable Headgear (0..3)
        when (appearance.hatStyleIndex) {
            0 -> {
                // Pointed Brim Wizard Hat
                drawMesh(
                    cylinderMesh,
                    x = localX(0f, 0f),
                    y = localY(1.78f),
                    z = localZ(0f, 0f),
                    sx = 0.48f * scale, sy = 0.055f * scale, sz = 0.48f * scale,
                    rotY = yaw,
                    r = school.r * 0.72f, g = school.g * 0.72f, b = school.b * 0.72f
                )
                drawMesh(
                    cylinderMesh,
                    x = localX(0f, 0f),
                    y = localY(1.83f),
                    z = localZ(0f, 0f),
                    sx = 0.25f * scale, sy = 0.06f * scale, sz = 0.25f * scale,
                    rotY = yaw,
                    r = trim.r, g = trim.g, b = trim.b
                )
                drawMesh(
                    coneMesh,
                    x = localX(0f, -0.03f),
                    y = localY(2.12f),
                    z = localZ(0f, -0.03f),
                    sx = 0.27f * scale, sy = 0.58f * scale, sz = 0.27f * scale,
                    rotY = yaw, rotX = -8f,
                    r = school.r, g = school.g, b = school.b
                )
            }
            1 -> {
                // Archmage Circlet + Glowing Gem (leaves full hair visible)
                drawMesh(
                    ringMesh,
                    x = localX(0f, 0f),
                    y = localY(1.74f),
                    z = localZ(0f, 0f),
                    sx = 0.25f * scale, sy = 1f, sz = 0.25f * scale,
                    rotY = yaw,
                    r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f
                )
                drawMesh(
                    diamondMesh,
                    x = localX(0f, 0.23f),
                    y = localY(1.78f),
                    z = localZ(0f, 0.23f),
                    sx = 0.06f * scale, sy = 0.09f * scale, sz = 0.05f * scale,
                    rotY = yaw,
                    r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue,
                    emissive = 0.8f
                )
            }
            2 -> {
                // Scholar Beret
                drawMesh(
                    cylinderMesh,
                    x = localX(0.04f, -0.02f),
                    y = localY(1.81f),
                    z = localZ(0.04f, -0.02f),
                    sx = 0.30f * scale, sy = 0.12f * scale, sz = 0.30f * scale,
                    rotY = yaw, rotX = -10f,
                    r = school.r, g = school.g, b = school.b
                )
                drawMesh(
                    sphereMesh,
                    x = localX(0.04f, 0.18f),
                    y = localY(1.84f),
                    z = localZ(0.04f, 0.18f),
                    sx = 0.05f * scale, sy = 0.05f * scale, sz = 0.05f * scale,
                    r = trim.r, g = trim.g, b = trim.b, emissive = 0.35f
                )
            }
            else -> {
                // No hat — bare sculpted hairstyle
            }
        }
    }

    private fun drawCompanionPet(
        playerX: Float,
        playerZ: Float,
        playerYaw: Float,
        petId: String,
        t: Float
    ) {
        val rad = Math.toRadians(playerYaw.toDouble())
        val rightX = cos(rad).toFloat()
        val rightZ = -sin(rad).toFloat()
        val fwdX = sin(rad).toFloat()
        val fwdZ = cos(rad).toFloat()
        val px = playerX - rightX * 0.95f - fwdX * 0.45f
        val pz = playerZ - rightZ * 0.95f - fwdZ * 0.45f
        val bob = sin(t * 4.2f) * 0.12f + 0.55f

        when (petId) {
            "pet_enchanted" -> {
                drawMesh(sphereMesh, px, bob, pz, 0.22f, 0.22f, 0.22f, r = 0.92f, g = 0.74f, b = 0.24f, emissive = 0.25f)
                drawMesh(ringMesh, px, bob, pz, 0.36f, 1f, 0.36f, rotY = t * 110f, r = 0.45f, g = 0.85f, b = 1f, emissive = 0.6f)
            }
            "pet_fennec" -> {
                drawMesh(sphereMesh, px, bob - 0.12f, pz, 0.22f, 0.18f, 0.28f, r = 0.45f, g = 0.30f, b = 0.86f)
                drawMesh(coneMesh, px - 0.09f, bob + 0.12f, pz, 0.06f, 0.18f, 0.06f, r = 0.95f, g = 0.82f, b = 0.32f)
                drawMesh(coneMesh, px + 0.09f, bob + 0.12f, pz, 0.06f, 0.18f, 0.06f, r = 0.95f, g = 0.82f, b = 0.32f)
            }
            "pet_phoenix" -> {
                drawMesh(sphereMesh, px, bob + 0.12f, pz, 0.20f, 0.22f, 0.24f, r = 0.98f, g = 0.46f, b = 0.12f, emissive = 0.55f)
                drawMesh(coneMesh, px - 0.18f, bob + 0.15f, pz, 0.10f, 0.26f, 0.08f, rotX = 65f, r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.5f)
                drawMesh(coneMesh, px + 0.18f, bob + 0.15f, pz, 0.10f, 0.26f, 0.08f, rotX = 65f, r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.5f)
            }
            "pet_yeti" -> {
                drawMesh(sphereMesh, px, bob - 0.10f, pz, 0.26f, 0.24f, 0.26f, r = 0.82f, g = 0.92f, b = 1.0f)
                drawMesh(sphereMesh, px, bob + 0.14f, pz, 0.18f, 0.16f, 0.18f, r = 0.92f, g = 0.97f, b = 1.0f)
                drawMesh(diamondMesh, px, bob + 0.34f, pz, 0.10f, 0.14f, 0.10f, rotY = t * 90f, r = 0.28f, g = 0.84f, b = 1.0f, emissive = 0.65f)
            }
            "pet_wyrm" -> {
                drawMesh(sphereMesh, px, bob + 0.10f, pz, 0.18f, 0.18f, 0.34f, rotY = playerYaw, r = 0.28f, g = 0.20f, b = 0.58f, emissive = 0.35f)
                drawMesh(ringMesh, px, bob + 0.10f, pz, 0.42f, 1f, 0.42f, rotY = -t * 120f, r = 0.98f, g = 0.80f, b = 0.25f, emissive = 0.75f)
                drawMesh(diamondMesh, px, bob + 0.34f, pz, 0.10f, 0.18f, 0.10f, rotY = t * 140f, r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.85f)
            }
            "pet_frost_spirit" -> {
                drawMesh(diamondMesh, px, bob + 0.14f, pz, 0.18f, 0.30f, 0.18f, rotY = t * 90f, r = 0.48f, g = 0.92f, b = 1.0f, emissive = 0.75f)
                drawMesh(ringMesh, px, bob + 0.14f, pz, 0.40f, 1f, 0.40f, rotY = -t * 140f, r = 0.85f, g = 0.98f, b = 1.0f, emissive = 0.65f)
            }
            "pet_star_dragon" -> {
                val wingFlap = sin(t * 9f) * 28f
                drawMesh(sphereMesh, px, bob + 0.16f, pz, 0.18f, 0.16f, 0.32f, rotY = playerYaw, r = 0.95f, g = 0.78f, b = 0.22f, emissive = 0.45f)
                drawMesh(boxMesh, px - rightX * 0.26f, bob + 0.24f, pz - rightZ * 0.26f, 0.32f, 0.04f, 0.16f, rotY = playerYaw, rotX = wingFlap, r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.55f)
                drawMesh(boxMesh, px + rightX * 0.26f, bob + 0.24f, pz + rightZ * 0.26f, 0.32f, 0.04f, 0.16f, rotY = playerYaw, rotX = -wingFlap, r = 0.65f, g = 0.42f, b = 1.0f, emissive = 0.55f)
                drawMesh(diamondMesh, px + fwdX * 0.24f, bob + 0.26f, pz + fwdZ * 0.24f, 0.08f, 0.12f, 0.12f, rotY = playerYaw, r = 1.0f, g = 0.90f, b = 0.40f, emissive = 0.85f)
            }
            else -> {
                // Emberling Familiar
                drawMesh(sphereMesh, px, bob, pz, 0.20f, 0.24f, 0.20f, r = 0.95f, g = 0.36f, b = 0.18f, emissive = 0.35f)
                drawMesh(coneMesh, px - 0.08f, bob + 0.22f, pz, 0.05f, 0.14f, 0.05f, r = 0.98f, g = 0.78f, b = 0.22f)
                drawMesh(coneMesh, px + 0.08f, bob + 0.22f, pz, 0.05f, 0.14f, 0.05f, r = 0.98f, g = 0.78f, b = 0.22f)
            }
        }
    }

    private fun drawEnemyCreature(
        x: Float,
        z: Float,
        yaw: Float,
        bob: Float,
        enemyId: String,
        school: MagicSchool,
        isBoss: Boolean,
        scale: Float,
        t: Float,
        castPose: Float = 0f,
        hitRecoil: Float = 0f
    ) {
        val rad = Math.toRadians(yaw.toDouble())
        val rightX = cos(rad).toFloat()
        val rightZ = -sin(rad).toFloat()
        val fwdX = sin(rad).toFloat()
        val fwdZ = cos(rad).toFloat()

        val castLift = castPose * 0.24f
        val hitEm = hitRecoil * 0.75f
        fun ex(lx: Float, lz: Float) = x + (rightX * lx + fwdX * (lz + castPose * 0.15f - hitRecoil * 0.18f)) * scale
        fun ez(lx: Float, lz: Float) = z + (rightZ * lx + fwdZ * (lz + castPose * 0.15f - hitRecoil * 0.18f)) * scale
        fun ey(ly: Float) = (ly + bob + castLift) * scale

        when (enemyId) {
            "lost_soul" -> {
                // Wandering Shade: Hovering ghostly wisp with tattered swaying shroud tail
                val sway = sin(t * 3.5f) * 0.12f
                drawMesh(coneMesh, ex(sway * 0.5f, -0.05f), ey(0.65f), ez(sway * 0.5f, -0.05f), 0.34f * scale, 0.95f * scale, 0.34f * scale, rotY = yaw, rotX = 180f, r = 0.35f, g = 0.26f, b = 0.56f, a = 0.85f, emissive = 0.3f + hitEm)
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.22f), ez(0f, 0f), 0.28f * scale, 0.34f * scale, 0.26f * scale, r = 0.52f, g = 0.42f, b = 0.80f, a = 0.9f, emissive = 0.35f + hitEm)
                // Hollow ghostly skull & cyan eyes
                drawMesh(sphereMesh, ex(0f, 0.04f), ey(1.62f), ez(0f, 0.04f), 0.22f * scale, 0.25f * scale, 0.22f * scale, r = 0.82f, g = 0.86f, b = 0.96f, emissive = 0.25f + hitEm)
                for (s in listOf(-1f, 1f)) {
                    drawMesh(sphereMesh, ex(s * 0.08f, 0.23f), ey(1.64f), ez(s * 0.08f, 0.23f), 0.05f * scale, 0.05f * scale, 0.03f * scale, r = 0.25f, g = 0.95f, b = 1.0f, emissive = 0.95f)
                    drawMesh(diamondMesh, ex(s * 0.36f, 0.18f + castPose * 0.2f), ey(1.18f + sin(t * 4f + s) * 0.08f), ez(s * 0.36f, 0.18f + castPose * 0.2f), 0.09f * scale, 0.16f * scale, 0.09f * scale, rotY = t * 90f, r = 0.68f, g = 0.55f, b = 1.0f, emissive = 0.7f)
                }
            }

            "dark_fairy" -> {
                // Gloom Pixie: Slender agile fae with 4 rapidly fluttering moth wings + star wand
                val hover = sin(t * 5.2f) * 0.14f
                val wingFlap = sin(t * 16f) * 32f
                drawMesh(skirtMesh, ex(0f, 0f), ey(0.75f + hover), ez(0f, 0f), 0.24f * scale, 0.62f * scale, 0.22f * scale, rotY = yaw, r = 0.32f, g = 0.14f, b = 0.45f, emissive = hitEm)
                drawMesh(cylinderMesh, ex(0f, 0f), ey(1.16f + hover), ez(0f, 0f), 0.15f * scale, 0.36f * scale, 0.13f * scale, rotY = yaw, r = 0.52f, g = 0.20f, b = 0.68f, emissive = hitEm)
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.48f + hover), ez(0f, 0f), 0.19f * scale, 0.21f * scale, 0.19f * scale, r = 0.85f, g = 0.76f, b = 0.95f, emissive = hitEm)
                for (s in listOf(-1f, 1f)) {
                    // Upper & Lower Butterfly Wings
                    drawMesh(diamondMesh, ex(s * 0.36f, -0.18f), ey(1.30f + hover), ez(s * 0.36f, -0.18f), 0.34f * scale, 0.18f * scale, 0.05f * scale, rotY = yaw + s * (25f + wingFlap), r = 0.86f, g = 0.32f, b = 0.94f, a = 0.88f, emissive = 0.65f)
                    drawMesh(diamondMesh, ex(s * 0.28f, -0.16f), ey(1.06f + hover), ez(s * 0.28f, -0.16f), 0.24f * scale, 0.14f * scale, 0.05f * scale, rotY = yaw + s * (20f + wingFlap * 0.8f), r = 0.45f, g = 0.18f, b = 0.75f, a = 0.85f, emissive = 0.55f)
                    drawMesh(sphereMesh, ex(s * 0.07f, 0.17f), ey(1.50f + hover), ez(s * 0.07f, 0.17f), 0.04f * scale, 0.04f * scale, 0.025f * scale, r = 1.0f, g = 0.35f, b = 0.85f, emissive = 0.95f)
                }
                // Pointed pixie crown + wand orb
                drawMesh(coneMesh, ex(0f, -0.02f), ey(1.74f + hover), ez(0f, -0.02f), 0.18f * scale, 0.30f * scale, 0.18f * scale, rotY = yaw, r = 0.92f, g = 0.34f, b = 0.75f)
                drawMesh(sphereMesh, ex(0.28f, 0.34f), ey(1.22f + hover + castPose * 0.3f), ez(0.28f, 0.34f), 0.10f * scale, 0.10f * scale, 0.10f * scale, r = 1.0f, g = 0.55f, b = 0.95f, emissive = 0.95f)
            }

            "rotting_fodder" -> {
                // Blighted Husk: Hunched shambling wrapped mummy/zombie with toxic green eyes & raised claw
                for (s in listOf(-1f, 1f)) {
                    drawMesh(cylinderMesh, ex(s * 0.15f, s * 0.06f), ey(0.32f), ez(s * 0.15f, s * 0.06f), 0.10f * scale, 0.58f * scale, 0.10f * scale, r = 0.34f, g = 0.38f, b = 0.28f, emissive = hitEm)
                }
                // Bandaged hunched torso
                drawMesh(boxMesh, ex(0f, 0.04f), ey(0.95f), ez(0f, 0.04f), 0.44f * scale, 0.72f * scale, 0.30f * scale, rotY = yaw, rotX = 14f, r = 0.46f, g = 0.48f, b = 0.36f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.05f), ey(0.96f), ez(0f, 0.05f), 0.46f * scale, 0.14f * scale, 0.32f * scale, rotY = yaw + 10f, r = 0.65f, g = 0.64f, b = 0.52f)
                // Outstretched zombie arms
                drawMesh(cylinderMesh, ex(-0.30f, 0.32f), ey(1.08f + castPose * 0.22f), ez(-0.30f, 0.32f), 0.09f * scale, 0.52f * scale, 0.09f * scale, rotY = yaw, rotX = 72f, r = 0.42f, g = 0.46f, b = 0.34f)
                drawMesh(cylinderMesh, ex(0.30f, 0.38f), ey(1.16f + castPose * 0.30f), ez(0.30f, 0.38f), 0.09f * scale, 0.55f * scale, 0.09f * scale, rotY = yaw, rotX = 82f, r = 0.42f, g = 0.46f, b = 0.34f)
                // Tilted mummy skull head + glowing green eyes
                drawMesh(sphereMesh, ex(0.04f, 0.16f), ey(1.48f), ez(0.04f, 0.16f), 0.23f * scale, 0.25f * scale, 0.23f * scale, r = 0.56f, g = 0.58f, b = 0.44f, emissive = hitEm)
                for (s in listOf(-1f, 1f)) {
                    drawMesh(sphereMesh, ex(0.04f + s * 0.08f, 0.37f), ey(1.50f), ez(0.04f + s * 0.08f, 0.37f), 0.048f * scale, 0.048f * scale, 0.025f * scale, r = 0.42f, g = 1.0f, b = 0.32f, emissive = 0.95f)
                }
            }

            "skeletal_pirate" -> {
                // Barnacle Wraith: Bone-white skeleton with pirate coat, tricorn hat & glowing storm cutlass
                for (s in listOf(-1f, 1f)) {
                    drawMesh(cylinderMesh, ex(s * 0.14f, 0f), ey(0.34f), ez(s * 0.14f, 0f), 0.065f * scale, 0.62f * scale, 0.065f * scale, r = 0.85f, g = 0.84f, b = 0.78f, emissive = hitEm)
                }
                // Pirate vest & bone ribcage
                drawMesh(boxMesh, ex(0f, 0f), ey(1.00f), ez(0f, 0f), 0.40f * scale, 0.64f * scale, 0.24f * scale, rotY = yaw, r = 0.18f, g = 0.22f, b = 0.45f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.11f), ey(1.04f), ez(0f, 0.11f), 0.22f * scale, 0.42f * scale, 0.06f * scale, rotY = yaw, r = 0.88f, g = 0.86f, b = 0.78f)
                // Skeleton arms + Storm Cutlass in right hand
                drawMesh(cylinderMesh, ex(-0.28f, 0.08f), ey(1.02f), ez(-0.28f, 0.08f), 0.055f * scale, 0.50f * scale, 0.055f * scale, rotY = yaw, rotX = 18f, r = 0.86f, g = 0.84f, b = 0.76f)
                drawMesh(cylinderMesh, ex(0.28f, 0.20f), ey(1.06f + castPose * 0.35f), ez(0.28f, 0.20f), 0.055f * scale, 0.50f * scale, 0.055f * scale, rotY = yaw, rotX = 48f - castPose * 45f, r = 0.86f, g = 0.84f, b = 0.76f)
                // Glowing Storm Cutlass
                drawMesh(boxMesh, ex(0.30f, 0.46f), ey(1.36f + castPose * 0.4f), ez(0.30f, 0.46f), 0.05f * scale, 0.78f * scale, 0.12f * scale, rotY = yaw, rotX = 28f - castPose * 30f, r = 0.52f, g = 0.88f, b = 1.0f, emissive = 0.7f)
                // Skull head + purple storm eyes + Tricorn Pirate Hat
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.56f), ez(0f, 0f), 0.22f * scale, 0.24f * scale, 0.22f * scale, r = 0.90f, g = 0.88f, b = 0.80f, emissive = hitEm)
                for (s in listOf(-1f, 1f)) {
                    drawMesh(sphereMesh, ex(s * 0.08f, 0.20f), ey(1.58f), ez(s * 0.08f, 0.20f), 0.048f * scale, 0.048f * scale, 0.025f * scale, r = 0.72f, g = 0.32f, b = 1.0f, emissive = 0.95f)
                }
                drawMesh(cylinderMesh, ex(0f, 0f), ey(1.78f), ez(0f, 0f), 0.46f * scale, 0.07f * scale, 0.42f * scale, rotY = yaw, r = 0.14f, g = 0.14f, b = 0.22f)
                drawMesh(coneMesh, ex(0f, 0f), ey(1.94f), ez(0f, 0f), 0.26f * scale, 0.28f * scale, 0.26f * scale, rotY = yaw, r = 0.28f, g = 0.18f, b = 0.48f)
            }

            "kraken_cultist" -> {
                // Abyssal Tidecaller (Boss): Tentacled Kraken Priest with 4 writhing tentacles & Storm Trident
                drawMesh(skirtMesh, ex(0f, 0f), ey(0.58f), ez(0f, 0f), 0.48f * scale, 1.0f * scale, 0.44f * scale, rotY = yaw, r = 0.22f, g = 0.12f, b = 0.42f, emissive = hitEm)
                // 4 Writhing Kraken Tentacles around base
                for (i in 0 until 4) {
                    val ang = i * 1.57f + 0.78f
                    val sway = sin(t * 3.5f + i) * 14f
                    drawMesh(coneMesh, ex(cos(ang) * 0.44f, sin(ang) * 0.44f), ey(0.52f), ez(cos(ang) * 0.44f, sin(ang) * 0.44f), 0.13f * scale, 0.85f * scale, 0.13f * scale, rotY = yaw + i * 90f, rotX = 38f + sway, r = 0.46f, g = 0.22f, b = 0.74f, emissive = 0.2f + hitEm)
                }
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.22f), ez(0f, 0f), 0.36f * scale, 0.36f * scale, 0.30f * scale, r = 0.36f, g = 0.18f, b = 0.62f, emissive = hitEm)
                // Kraken Hood + Glowing Eyes
                drawMesh(coneMesh, ex(0f, -0.04f), ey(1.82f), ez(0f, -0.04f), 0.30f * scale, 0.56f * scale, 0.32f * scale, rotY = yaw, rotX = -15f, r = 0.48f, g = 0.24f, b = 0.78f)
                drawMesh(sphereMesh, ex(0f, 0.04f), ey(1.62f), ez(0f, 0.04f), 0.24f * scale, 0.24f * scale, 0.24f * scale, r = 0.14f, g = 0.12f, b = 0.25f)
                for (s in listOf(-1f, 1f)) {
                    drawMesh(sphereMesh, ex(s * 0.08f, 0.25f), ey(1.64f), ez(s * 0.08f, 0.25f), 0.055f * scale, 0.045f * scale, 0.03f * scale, r = 1.0f, g = 0.85f, b = 0.20f, emissive = 0.95f)
                }
                // Storm Trident in right hand
                drawMesh(cylinderMesh, ex(0.42f, 0.22f), ey(1.22f + castPose * 0.3f), ez(0.42f, 0.22f), 0.04f * scale, 1.75f * scale, 0.04f * scale, rotY = yaw, rotX = 12f, r = 0.85f, g = 0.72f, b = 0.24f)
                for (prong in listOf(-0.10f, 0f, 0.10f)) {
                    drawMesh(coneMesh, ex(0.42f + prong, 0.40f), ey(2.15f + castPose * 0.3f), ez(0.42f + prong, 0.40f), 0.04f * scale, 0.32f * scale, 0.04f * scale, r = 0.42f, g = 0.92f, b = 1.0f, emissive = 0.85f)
                }
            }

            "cinder_hound" -> {
                // Cinder Hound: True Quadruped Volcanic Wolf on 4 legs + Flame Mane & Molten Tail!
                val trot = sin(t * 7f) * 20f
                // Horizontal muscular hound body
                drawMesh(boxMesh, ex(0f, 0f), ey(0.72f), ez(0f, 0f), 0.42f * scale, 0.36f * scale, 0.98f * scale, rotY = yaw, r = 0.24f, g = 0.12f, b = 0.10f, emissive = hitEm)
                // Molten rib glow
                drawMesh(boxMesh, ex(0f, 0.05f), ey(0.73f), ez(0f, 0.05f), 0.44f * scale, 0.16f * scale, 0.62f * scale, rotY = yaw, r = 0.96f, g = 0.36f, b = 0.10f, emissive = 0.65f)
                // 4 Hound Legs
                for (lx in listOf(-0.18f, 0.18f)) {
                    for (lz in listOf(-0.34f, 0.34f)) {
                        val legRot = if (lx * lz > 0f) trot else -trot
                        drawMesh(cylinderMesh, ex(lx, lz), ey(0.32f), ez(lx, lz), 0.08f * scale, 0.56f * scale, 0.08f * scale, rotY = yaw, rotX = legRot, r = 0.20f, g = 0.10f, b = 0.08f)
                    }
                }
                // Hound Head & Extended Wolf Snout
                drawMesh(boxMesh, ex(0f, 0.56f), ey(0.98f + castPose * 0.15f), ez(0f, 0.56f), 0.32f * scale, 0.28f * scale, 0.34f * scale, rotY = yaw, r = 0.28f, g = 0.12f, b = 0.10f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.80f), ey(0.92f + castPose * 0.15f), ez(0f, 0.80f), 0.18f * scale, 0.16f * scale, 0.28f * scale, rotY = yaw, r = 0.22f, g = 0.10f, b = 0.08f)
                // Pointed Flame Ears + Blazing Mane Spikes + Molten Tail
                for (s in listOf(-1f, 1f)) {
                    drawMesh(coneMesh, ex(s * 0.12f, 0.48f), ey(1.22f + castPose * 0.15f), ez(s * 0.12f, 0.48f), 0.08f * scale, 0.22f * scale, 0.08f * scale, rotY = yaw, r = 0.98f, g = 0.42f, b = 0.10f, emissive = 0.8f)
                    drawMesh(sphereMesh, ex(s * 0.10f, 0.72f), ey(1.04f + castPose * 0.15f), ez(s * 0.10f, 0.72f), 0.045f * scale, 0.04f * scale, 0.03f * scale, r = 1.0f, g = 0.84f, b = 0.18f, emissive = 0.95f)
                }
                drawMesh(coneMesh, ex(0f, -0.58f), ey(0.92f), ez(0f, -0.58f), 0.09f * scale, 0.42f * scale, 0.09f * scale, rotY = yaw, rotX = -48f, r = 1.0f, g = 0.45f, b = 0.12f, emissive = 0.85f)
            }

            "obsidian_knight" -> {
                // Obsidian Colossus (Boss): Massive armored volcanic knight with molten chest core, greatsword & tower shield
                for (s in listOf(-1f, 1f)) {
                    drawMesh(boxMesh, ex(s * 0.20f, 0f), ey(0.38f), ez(s * 0.20f, 0f), 0.22f * scale, 0.74f * scale, 0.24f * scale, rotY = yaw, r = 0.16f, g = 0.14f, b = 0.16f, emissive = hitEm)
                }
                // Broad Obsidian Chestplate + Glowing Molten Core
                drawMesh(boxMesh, ex(0f, 0f), ey(1.12f), ez(0f, 0f), 0.76f * scale, 0.82f * scale, 0.44f * scale, rotY = yaw, r = 0.18f, g = 0.15f, b = 0.18f, emissive = hitEm)
                drawMesh(diamondMesh, ex(0f, 0.23f), ey(1.16f), ez(0f, 0.23f), 0.22f * scale, 0.28f * scale, 0.08f * scale, rotY = yaw, r = 1.0f, g = 0.42f, b = 0.10f, emissive = 0.95f)
                // Horned Knight Visor Helm
                drawMesh(boxMesh, ex(0f, 0.02f), ey(1.74f), ez(0f, 0.02f), 0.34f * scale, 0.38f * scale, 0.34f * scale, rotY = yaw, r = 0.20f, g = 0.16f, b = 0.18f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.20f), ey(1.74f), ez(0f, 0.20f), 0.26f * scale, 0.06f * scale, 0.04f * scale, rotY = yaw, r = 1.0f, g = 0.48f, b = 0.12f, emissive = 0.95f)
                for (s in listOf(-1f, 1f)) {
                    drawMesh(coneMesh, ex(s * 0.22f, 0.02f), ey(1.98f), ez(s * 0.22f, 0.02f), 0.08f * scale, 0.34f * scale, 0.08f * scale, rotY = yaw, r = 0.92f, g = 0.36f, b = 0.12f, emissive = 0.65f)
                }
                // Left Tower Shield + Right Molten Greatsword
                drawMesh(boxMesh, ex(-0.54f, 0.18f), ey(1.06f), ez(-0.54f, 0.18f), 0.12f * scale, 0.88f * scale, 0.52f * scale, rotY = yaw, r = 0.24f, g = 0.16f, b = 0.14f)
                drawMesh(boxMesh, ex(0.54f, 0.28f), ey(1.36f + castPose * 0.35f), ez(0.54f, 0.28f), 0.08f * scale, 1.25f * scale, 0.16f * scale, rotY = yaw, rotX = 24f - castPose * 35f, r = 1.0f, g = 0.45f, b = 0.12f, emissive = 0.85f)
            }

            "glacier_yeti" -> {
                // Rime Stalker: Hulking shaggy frost beast with huge wide shoulders & heavy swinging arms
                for (s in listOf(-1f, 1f)) {
                    drawMesh(cylinderMesh, ex(s * 0.22f, 0f), ey(0.32f), ez(s * 0.22f, 0f), 0.15f * scale, 0.60f * scale, 0.15f * scale, r = 0.72f, g = 0.86f, b = 0.98f, emissive = hitEm)
                }
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.05f), ez(0f, 0f), 0.56f * scale, 0.56f * scale, 0.44f * scale, r = 0.82f, g = 0.92f, b = 1.0f, emissive = hitEm)
                // Heavy ape-like arms & ice fists
                for (s in listOf(-1f, 1f)) {
                    drawMesh(cylinderMesh, ex(s * 0.56f, 0.12f), ey(0.95f + castPose * 0.25f), ez(s * 0.56f, 0.12f), 0.14f * scale, 0.72f * scale, 0.14f * scale, rotY = yaw, rotX = 22f - castPose * 55f, r = 0.74f, g = 0.88f, b = 0.98f)
                    drawMesh(sphereMesh, ex(s * 0.58f, 0.26f), ey(0.58f + castPose * 0.45f), ez(s * 0.58f, 0.26f), 0.16f * scale, 0.16f * scale, 0.16f * scale, r = 0.42f, g = 0.84f, b = 1.0f, emissive = 0.35f)
                    // Curved Yeti Horns
                    drawMesh(coneMesh, ex(s * 0.20f, 0.08f), ey(1.78f), ez(s * 0.20f, 0.08f), 0.08f * scale, 0.28f * scale, 0.08f * scale, rotY = yaw, r = 0.36f, g = 0.82f, b = 1.0f, emissive = 0.45f)
                }
                drawMesh(sphereMesh, ex(0f, 0.12f), ey(1.56f), ez(0f, 0.12f), 0.28f * scale, 0.26f * scale, 0.28f * scale, r = 0.52f, g = 0.72f, b = 0.92f, emissive = hitEm)
                for (s in listOf(-1f, 1f)) {
                    drawMesh(sphereMesh, ex(s * 0.09f, 0.38f), ey(1.58f), ez(s * 0.09f, 0.38f), 0.05f * scale, 0.045f * scale, 0.03f * scale, r = 0.35f, g = 0.95f, b = 1.0f, emissive = 0.95f)
                }
            }

            "frost_monarch" -> {
                // Boreal Archon (Boss): Tall hovering ice sovereign with crystal wings, orbiting frost shards & scepter
                drawMesh(skirtMesh, ex(0f, 0f), ey(0.68f), ez(0f, 0f), 0.44f * scale, 1.15f * scale, 0.40f * scale, rotY = yaw, r = 0.22f, g = 0.58f, b = 0.92f, emissive = 0.2f + hitEm)
                drawMesh(cylinderMesh, ex(0f, 0f), ey(1.36f), ez(0f, 0f), 0.28f * scale, 0.55f * scale, 0.22f * scale, rotY = yaw, r = 0.35f, g = 0.76f, b = 1.0f, emissive = 0.25f + hitEm)
                // Twin Crystal Wing Blades on Back
                for (s in listOf(-1f, 1f)) {
                    drawMesh(diamondMesh, ex(s * 0.52f, -0.22f), ey(1.48f), ez(s * 0.52f, -0.22f), 0.42f * scale, 0.78f * scale, 0.08f * scale, rotY = yaw + s * 28f, r = 0.58f, g = 0.94f, b = 1.0f, a = 0.9f, emissive = 0.65f)
                }
                // Crystalline Ice Crown & Orbiting Shards
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.82f), ez(0f, 0f), 0.24f * scale, 0.26f * scale, 0.24f * scale, r = 0.78f, g = 0.94f, b = 1.0f, emissive = 0.3f + hitEm)
                for (i in 0 until 4) {
                    val ang = t * 2.5f + i * 1.57f
                    drawMesh(diamondMesh, ex(cos(ang) * 0.65f, sin(ang) * 0.65f), ey(1.40f + sin(t * 3f + i) * 0.12f), ez(cos(ang) * 0.65f, sin(ang) * 0.65f), 0.10f * scale, 0.24f * scale, 0.10f * scale, rotY = t * 140f, r = 0.45f, g = 0.92f, b = 1.0f, emissive = 0.85f)
                }
                drawMesh(coneMesh, ex(0f, 0f), ey(2.14f), ez(0f, 0f), 0.22f * scale, 0.36f * scale, 0.22f * scale, rotY = yaw, r = 0.85f, g = 0.96f, b = 1.0f, emissive = 0.7f)
            }

            "astral_construct" -> {
                // Starforged Sentinel: Floating golden-indigo astrolabe automaton with counter-spinning rings & shields
                val floatY = sin(t * 2.8f) * 0.14f
                drawMesh(diamondMesh, ex(0f, 0f), ey(1.12f + floatY), ez(0f, 0f), 0.34f * scale, 0.54f * scale, 0.34f * scale, rotY = t * 50f, r = 0.94f, g = 0.76f, b = 0.24f, emissive = 0.55f + hitEm)
                // Counter-rotating Gyroscopic Rings
                drawMesh(ringMesh, ex(0f, 0f), ey(1.12f + floatY), ez(0f, 0f), 0.68f * scale, 1f, 0.68f * scale, rotY = t * 90f, rotX = 48f, r = 0.45f, g = 0.76f, b = 1.0f, emissive = 0.75f)
                drawMesh(ringMesh, ex(0f, 0f), ey(1.12f + floatY), ez(0f, 0f), 0.68f * scale, 1f, 0.68f * scale, rotY = -t * 110f, rotX = -48f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.75f)
                // Floating Cyclops Head Diamond
                drawMesh(diamondMesh, ex(0f, 0f), ey(1.86f + floatY), ez(0f, 0f), 0.22f * scale, 0.28f * scale, 0.22f * scale, rotY = yaw, r = 0.28f, g = 0.24f, b = 0.56f, emissive = hitEm)
                drawMesh(sphereMesh, ex(0f, 0.20f), ey(1.86f + floatY), ez(0f, 0.20f), 0.08f * scale, 0.08f * scale, 0.05f * scale, r = 1.0f, g = 0.90f, b = 0.25f, emissive = 0.95f)
                // Orbiting Runic Shield Plates
                for (s in listOf(-1f, 1f)) {
                    drawMesh(boxMesh, ex(s * 0.66f, 0.14f + castPose * 0.25f), ey(1.15f + floatY), ez(s * 0.66f, 0.14f + castPose * 0.25f), 0.14f * scale, 0.52f * scale, 0.34f * scale, rotY = yaw + s * 20f, r = 0.36f, g = 0.32f, b = 0.68f, emissive = 0.45f)
                }
            }

            "void_dragon" -> {
                // Eclipse Wyrm (Final Boss): Full 3D Winged Dragon with horned snout, serpentine tail & flapping wings!
                val wingFlap = sin(t * 4.5f) * 24f + castPose * 26f
                // Muscular Dragon Torso + Eclipse Core Chest
                drawMesh(sphereMesh, ex(0f, -0.05f), ey(1.05f), ez(0f, -0.05f), 0.46f * scale, 0.44f * scale, 0.74f * scale, rotY = yaw, r = 0.18f, g = 0.14f, b = 0.34f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.22f), ey(1.00f), ez(0f, 0.22f), 0.28f * scale, 0.32f * scale, 0.22f * scale, rotY = yaw, r = 0.94f, g = 0.74f, b = 0.22f, emissive = 0.65f)
                // Claws & Hind Legs
                for (s in listOf(-1f, 1f)) {
                    drawMesh(cylinderMesh, ex(s * 0.32f, -0.18f), ey(0.38f), ez(s * 0.32f, -0.18f), 0.15f * scale, 0.74f * scale, 0.18f * scale, rotY = yaw, r = 0.22f, g = 0.16f, b = 0.40f)
                }
                // Sweeping Serpentine Tail + Spike
                drawMesh(coneMesh, ex(sin(t * 2.5f) * 0.14f, -0.82f), ey(0.76f), ez(sin(t * 2.5f) * 0.14f, -0.82f), 0.18f * scale, 0.88f * scale, 0.18f * scale, rotY = yaw, rotX = -65f, r = 0.26f, g = 0.18f, b = 0.46f)
                // Long Neck & Horned Dragon Snout Head
                drawMesh(cylinderMesh, ex(0f, 0.38f), ey(1.56f + castPose * 0.18f), ez(0f, 0.38f), 0.17f * scale, 0.66f * scale, 0.19f * scale, rotY = yaw, rotX = 24f, r = 0.22f, g = 0.16f, b = 0.42f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.56f), ey(1.94f + castPose * 0.22f), ez(0f, 0.56f), 0.30f * scale, 0.26f * scale, 0.42f * scale, rotY = yaw, r = 0.20f, g = 0.14f, b = 0.38f, emissive = hitEm)
                drawMesh(boxMesh, ex(0f, 0.84f), ey(1.88f + castPose * 0.22f), ez(0f, 0.84f), 0.20f * scale, 0.16f * scale, 0.32f * scale, rotY = yaw, r = 0.26f, g = 0.18f, b = 0.44f)
                for (s in listOf(-1f, 1f)) {
                    // Dragon Horns + Glowing Violet Eyes
                    drawMesh(coneMesh, ex(s * 0.14f, 0.42f), ey(2.22f + castPose * 0.22f), ez(s * 0.14f, 0.42f), 0.07f * scale, 0.38f * scale, 0.07f * scale, rotY = yaw, rotX = -25f, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.65f)
                    drawMesh(sphereMesh, ex(s * 0.12f, 0.74f), ey(1.98f + castPose * 0.22f), ez(s * 0.12f, 0.74f), 0.055f * scale, 0.045f * scale, 0.03f * scale, r = 0.85f, g = 0.40f, b = 1.0f, emissive = 0.98f)
                    // HUGE Dragon Wings
                    drawMesh(boxMesh, ex(s * 0.76f, -0.14f), ey(1.42f + wingFlap * 0.01f), ez(s * 0.76f, -0.14f), 0.96f * scale, 0.06f * scale, 0.52f * scale, rotY = yaw + s * 16f, rotX = s * wingFlap, r = 0.28f, g = 0.18f, b = 0.54f, emissive = 0.25f)
                    drawMesh(diamondMesh, ex(s * 1.18f, -0.18f), ey(1.48f + wingFlap * 0.015f), ez(s * 1.18f, -0.18f), 0.36f * scale, 0.08f * scale, 0.42f * scale, rotY = yaw + s * 22f, r = 0.78f, g = 0.44f, b = 1.0f, emissive = 0.65f)
                }
            }

            else -> {
                // Fallback stylized caster
                drawMesh(skirtMesh, ex(0f, 0f), ey(0.55f), ez(0f, 0f), 0.42f * scale, 0.95f * scale, 0.38f * scale, rotY = yaw, r = school.r * 0.55f, g = school.g * 0.55f, b = school.b * 0.55f, emissive = hitEm)
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.18f), ez(0f, 0f), 0.36f * scale, 0.32f * scale, 0.28f * scale, r = school.r * 0.82f, g = school.g * 0.82f, b = school.b * 0.82f, emissive = hitEm)
                drawMesh(sphereMesh, ex(0f, 0f), ey(1.66f), ez(0f, 0f), 0.26f * scale, 0.28f * scale, 0.26f * scale, r = 0.16f, g = 0.15f, b = 0.25f, emissive = hitEm)
            }
        }

        // Boss Crown & Swirling Aura
        if (isBoss) {
            drawMesh(
                ringMesh,
                x = ex(0f, 0f), y = ey(if (enemyId == "void_dragon") 2.52f else 2.08f), z = ez(0f, 0f),
                sx = 0.52f * scale, sy = 1f, sz = 0.52f * scale,
                rotY = t * 90f,
                r = 0.98f, g = 0.78f, b = 0.20f, emissive = 0.75f
            )
            drawMesh(
                diamondMesh,
                x = ex(0f, 0f), y = ey(if (enemyId == "void_dragon") 2.82f else 2.36f), z = ez(0f, 0f),
                sx = 0.18f * scale, sy = 0.28f * scale, sz = 0.18f * scale,
                rotY = -t * 110f,
                r = school.accentColor.red, g = school.accentColor.green, b = school.accentColor.blue, emissive = 0.85f
            )
        }
    }

    private fun drawPlazaFountain(t: Float) {
        // Outer stone rim
        drawMesh(cylinderMesh, 0f, 0.22f, 0f, 3.0f, 0.44f, 3.0f, r = 0.68f, g = 0.66f, b = 0.62f)
        // Water pool
        drawMesh(cylinderMesh, 0f, 0.42f, 0f, 2.6f, 0.10f, 2.6f, r = 0.16f, g = 0.68f, b = 0.96f, emissive = 0.35f)
        // Center pedestal & upper basin
        drawMesh(cylinderMesh, 0f, 1.0f, 0f, 0.65f, 1.35f, 0.65f, r = 0.75f, g = 0.72f, b = 0.68f)
        drawMesh(cylinderMesh, 0f, 1.75f, 0f, 1.35f, 0.22f, 1.35f, r = 0.72f, g = 0.70f, b = 0.66f)
        // Glowing fountain spire crystal
        drawMesh(diamondMesh, 0f, 2.45f + sin(t * 2.5f) * 0.12f, 0f, 0.36f, 0.56f, 0.36f, rotY = t * 55f, r = 0.32f, g = 0.88f, b = 1.0f, emissive = 0.75f)
        drawMesh(ringMesh, 0f, 0.05f, 0f, 3.65f, 1f, 3.65f, rotY = t * 18f, r = 0.96f, g = 0.78f, b = 0.32f, a = 0.85f, emissive = 0.4f)
    }

    private fun drawDetailedBuilding(b: com.example.model.WorldBuilding, t: Float) {
        // Base plinth
        drawMesh(
            boxMesh,
            x = b.x, y = 0.35f, z = b.z,
            sx = b.width * 1.12f, sy = 0.7f, sz = b.width * 1.05f,
            r = b.wallColor.first * 0.72f, g = b.wallColor.second * 0.72f, b = b.wallColor.third * 0.72f
        )
        if (b.isTower) {
            drawMesh(
                cylinderMesh,
                x = b.x, y = b.height * 0.36f, z = b.z,
                sx = b.width * 0.48f, sy = b.height * 0.72f, sz = b.width * 0.48f,
                r = b.wallColor.first, g = b.wallColor.second, b = b.wallColor.third
            )
            // Parapet cornice ring
            drawMesh(
                cylinderMesh,
                x = b.x, y = b.height * 0.72f, z = b.z,
                sx = b.width * 0.54f, sy = 0.45f, sz = b.width * 0.54f,
                r = 0.82f, g = 0.72f, b = 0.42f
            )
            // Glowing tower windows (4 sides)
            for (angle in listOf(0f, 90f, 180f, 270f)) {
                val r = Math.toRadians(angle.toDouble())
                val wx = b.x + sin(r).toFloat() * b.width * 0.48f
                val wz = b.z + cos(r).toFloat() * b.width * 0.48f
                drawMesh(
                    boxMesh,
                    x = wx, y = b.height * 0.46f, z = wz,
                    sx = 0.55f, sy = 1.15f, sz = 0.14f,
                    rotY = angle,
                    r = 0.98f, g = 0.82f, b = 0.35f, emissive = 0.75f
                )
            }
            drawMesh(
                coneMesh,
                x = b.x, y = b.height * 0.90f, z = b.z,
                sx = b.width * 0.62f, sy = b.height * 0.36f, sz = b.width * 0.62f,
                r = b.roofColor.first, g = b.roofColor.second, b = b.roofColor.third
            )
            drawMesh(
                diamondMesh,
                x = b.x, y = b.height + 1.15f + sin(t * 2f + b.x) * 0.25f, z = b.z,
                sx = 0.52f, sy = 0.82f, sz = 0.52f,
                rotY = t * 50f,
                r = 0.40f, g = 0.88f, b = 1.0f, a = 0.95f, emissive = 0.8f
            )
        } else {
            drawMesh(
                boxMesh,
                x = b.x, y = b.height * 0.34f, z = b.z,
                sx = b.width, sy = b.height * 0.68f, sz = b.width * 0.86f,
                r = b.wallColor.first, g = b.wallColor.second, b = b.wallColor.third
            )
            // Front door & glowing windows
            drawMesh(
                boxMesh,
                x = b.x, y = 1.25f, z = b.z + b.width * 0.44f,
                sx = 1.15f, sy = 2.1f, sz = 0.18f,
                r = 0.30f, g = 0.18f, b = 0.10f
            )
            for (side in listOf(-1f, 1f)) {
                drawMesh(
                    boxMesh,
                    x = b.x + side * b.width * 0.28f, y = b.height * 0.45f, z = b.z + b.width * 0.44f,
                    sx = 0.65f, sy = 0.95f, sz = 0.14f,
                    r = 0.98f, g = 0.84f, b = 0.38f, emissive = 0.72f
                )
            }
            drawMesh(
                coneMesh,
                x = b.x, y = b.height * 0.82f, z = b.z,
                sx = b.width * 0.76f, sy = b.height * 0.32f, sz = b.width * 0.76f,
                rotY = 45f,
                r = b.roofColor.first, g = b.roofColor.second, b = b.roofColor.third
            )
        }
    }

    private fun drawZoneScenery(zone: SpiralZone, t: Float) {
        val treePositions = when (zone) {
            SpiralZone.WIZARD_COMMONS -> listOf(-8f to -5f, 8f to -5f, -15f to -3f, 15f to -6f, -9f to 13f, 9f to 13f)
            SpiralZone.UNICORN_WAY -> listOf(-10f to -3f, 10f to -3f, -11f to 8f, 11f to 9f, -6f to -14f, 6f to -14f)
            SpiralZone.TRITON_AVENUE -> listOf(-11f to -6f, 11f to -6f, -12f to 10f, 11f to 12f)
            SpiralZone.EMBER_FORGE -> listOf(-10f to -5f, 10f to -5f, -9f to 11f, 9f to 8f)
            SpiralZone.GLACIER_SPIRE -> listOf(-10f to -4f, 10f to -4f, -11f to 7f, 11f to 7f, -6f to -14f, 6f to -14f)
            SpiralZone.SUNKEN_SANCTUM -> listOf(-10f to -5f, 10f to -5f, -10f to 7f, 10f to 7f)
        }
        val leafColor = when (zone) {
            SpiralZone.WIZARD_COMMONS -> Triple(0.18f, 0.56f, 0.28f)
            SpiralZone.UNICORN_WAY -> Triple(0.22f, 0.66f, 0.34f)
            SpiralZone.TRITON_AVENUE -> Triple(0.18f, 0.34f, 0.52f)
            SpiralZone.EMBER_FORGE -> Triple(0.92f, 0.32f, 0.12f)
            SpiralZone.GLACIER_SPIRE -> Triple(0.58f, 0.86f, 0.98f)
            SpiralZone.SUNKEN_SANCTUM -> Triple(0.55f, 0.35f, 0.88f)
        }
        val isCrystalWorld = zone == SpiralZone.EMBER_FORGE || zone == SpiralZone.SUNKEN_SANCTUM
        for ((tx, tz) in treePositions) {
            if (isCrystalWorld) {
                // Glowing volcanic basalt / astral crystal spires
                drawMesh(cylinderMesh, tx, 0.45f, tz, 0.65f, 0.9f, 0.65f, r = 0.22f, g = 0.18f, b = 0.26f)
                drawMesh(
                    diamondMesh, tx, 2.0f + sin(t * 2f + tx) * 0.08f, tz,
                    0.58f, 1.35f, 0.58f, rotY = t * 18f,
                    r = leafColor.first, g = leafColor.second, b = leafColor.third, emissive = 0.55f
                )
            } else {
                drawMesh(cylinderMesh, tx, 1.05f, tz, 0.28f, 2.1f, 0.28f, r = 0.42f, g = 0.26f, b = 0.14f)
                drawMesh(coneMesh, tx, 2.35f, tz, 1.35f, 1.8f, 1.35f, r = leafColor.first, g = leafColor.second, b = leafColor.third)
                drawMesh(coneMesh, tx, 3.25f, tz, 0.98f, 1.4f, 0.98f, r = leafColor.first * 1.15f, g = leafColor.second * 1.15f, b = leafColor.third * 1.15f)
            }
        }

        // Arcane Lamp Posts along crossroads
        val lampSpots = listOf(-2.6f to 6.5f, 2.6f to 6.5f, -2.6f to -6.5f, 2.6f to -6.5f)
        val lampColor = when (zone) {
            SpiralZone.EMBER_FORGE -> Triple(1.0f, 0.42f, 0.16f)
            SpiralZone.GLACIER_SPIRE -> Triple(0.38f, 0.88f, 1.0f)
            SpiralZone.SUNKEN_SANCTUM -> Triple(0.75f, 0.48f, 1.0f)
            else -> Triple(1.0f, 0.86f, 0.42f)
        }
        for ((lx, lz) in lampSpots) {
            drawMesh(cylinderMesh, lx, 1.25f, lz, 0.08f, 2.5f, 0.08f, r = 0.18f, g = 0.18f, b = 0.24f)
            drawMesh(
                sphereMesh,
                lx, 2.58f, lz,
                0.22f, 0.24f, 0.22f,
                r = lampColor.first, g = (lampColor.second + sin(t * 2f + lx) * 0.06f).coerceIn(0f, 1f), b = lampColor.third,
                emissive = 0.9f
            )
        }
    }

    private fun drawPortalArchway(px: Float, pz: Float, t: Float, highlighted: Boolean) {
        // Twin stone pillars + top lintel
        drawMesh(boxMesh, px - 1.45f, 1.6f, pz, 0.48f, 3.2f, 0.48f, r = 0.45f, g = 0.44f, b = 0.56f)
        drawMesh(boxMesh, px + 1.45f, 1.6f, pz, 0.48f, 3.2f, 0.48f, r = 0.45f, g = 0.44f, b = 0.56f)
        drawMesh(boxMesh, px, 3.32f, pz, 3.5f, 0.45f, 0.58f, r = 0.52f, g = 0.50f, b = 0.64f)

        // Swirling ground & crystal vortex
        drawMesh(
            ringMesh,
            x = px, y = 0.05f, z = pz,
            sx = 2.25f, sy = 1f, sz = 2.25f,
            rotY = -t * 52f,
            r = if (highlighted) 1.0f else 0.25f,
            g = if (highlighted) 0.84f else 0.85f,
            b = if (highlighted) 0.28f else 1.0f,
            a = 0.92f, emissive = 0.65f
        )
        drawMesh(
            diamondMesh,
            x = px, y = 1.85f + sin(t * 2.6f) * 0.22f, z = pz,
            sx = 0.52f, sy = 0.95f, sz = 0.52f,
            rotY = t * 72f,
            r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.75f
        )
    }

    private fun hypotSq(dx: Float, dz: Float): Float = dx * dx + dz * dz

    private fun drawMesh(
        mesh: MeshData,
        x: Float,
        y: Float,
        z: Float,
        sx: Float,
        sy: Float,
        sz: Float,
        rotY: Float = 0f,
        rotX: Float = 0f,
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
        Matrix.scaleM(modelMatrix, 0, sx, sy, sz)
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
            // Outward CCW winding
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
            // Top cap (+Y)
            v.addTri(0f, 0.5f, 0f, tx2, 0.5f, tz2, tx1, 0.5f, tz1, 0f, 1f, 0f)
            // Bottom cap (-Y)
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
            // CCW outward from +Y
            v.addTri(x2, 0f, z2, x1, 0f, z1, 0f, 1f, 0f, x1 + x2, 0.6f, z1 + z2)
            v.addTri(x1, 0f, z1, x2, 0f, z2, 0f, -1f, 0f, x1 + x2, -0.6f, z1 + z2)
        }
        return toMesh(v)
    }
}
