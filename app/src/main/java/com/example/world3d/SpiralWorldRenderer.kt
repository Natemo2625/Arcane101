package com.example.world3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import com.example.model.MagicSchool
import com.example.model.SpellKind
import com.example.model.SpiralZone
import com.example.model.WorldData
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class SpiralWorldRenderer(
    private val state: WorldGameState,
    private val onDuelAnimFinished: () -> Unit = {}
) : GLSurfaceView.Renderer {

    private val ctx = WorldRenderContext()
    private val startTimeMs = System.currentTimeMillis()
    private var lastFrameMs = startTimeMs
    private var viewportWidth = 1
    private var viewportHeight = 1

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        GLES20.glEnable(GLES20.GL_DEPTH_TEST)
        GLES20.glEnable(GLES20.GL_BLEND)
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA)
        ctx.initGl()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        viewportWidth = width.coerceAtLeast(1)
        viewportHeight = height.coerceAtLeast(1)
        GLES20.glViewport(0, 0, viewportWidth, viewportHeight)
        val aspect = viewportWidth.toFloat() / viewportHeight.toFloat()
        Matrix.perspectiveM(ctx.projMatrix, 0, 50f, aspect, 0.5f, 120f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val nowMs = System.currentTimeMillis()
        val dt = ((nowMs - lastFrameMs) / 1000f).coerceIn(0.001f, 0.05f)
        lastFrameMs = nowMs
        val elapsed = (nowMs - startTimeMs) / 1000f

        when {
            state.previewMode -> renderCharacterPreview(elapsed)
            state.duelMode -> renderDuelArena(elapsed, dt)
            else -> renderWorldExploration(elapsed)
        }
    }

    private fun renderCharacterPreview(t: Float) {
        val school = state.previewSchool
        val bgR = 0.07f + school.r * 0.14f
        val bgG = 0.06f + school.g * 0.14f
        val bgB = 0.14f + school.b * 0.16f
        GLES20.glClearColor(bgR, bgG, bgB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)

        val camX = 0f
        val camY = 1.60f
        val camZ = 4.65f
        Matrix.setLookAtM(ctx.viewMatrix, 0, camX, camY, camZ, 0f, 1.05f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(ctx.vpMatrix, 0, ctx.projMatrix, 0, ctx.viewMatrix, 0)

        GLES20.glUniform3f(ctx.uLightDirLoc, 0.35f, 0.85f, 0.75f)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, bgR, bgG, bgB)

        ctx.drawMesh(ctx.cylinderMesh, 0f, -0.05f, 0f, 1.7f, 0.10f, 1.7f, r = 0.24f, g = 0.22f, b = 0.36f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.02f, 0f, 1.75f, 1f, 1.75f, r = school.r, g = school.g, b = school.b, emissive = 0.65f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.04f, 0f, 1.35f, 1f, 1.35f, rotY = t * 40f, r = 0.98f, g = 0.82f, b = 0.30f, emissive = 0.55f)

        val spinYaw = (t * 24f) + state.previewYawOffset
        val idleBob = sin(t * 2.8f) * 0.02f
        HumanAvatar3D.drawHumanWizard(
            ctx = ctx,
            x = 0f,
            z = 0f,
            yaw = spinYaw,
            walkPhase = 0f,
            walkBlend = 0f,
            idleBob = idleBob,
            school = school,
            appearance = state.previewAppearance,
            scale = 1.0f,
            timeSec = t
        )
        HumanAvatar3D.drawCompanionPet(ctx, 0f, 0f, spinYaw, state.previewPetId, t)
    }

    private fun renderWorldExploration(t: Float) {
        val zone = state.zone
        val content = WorldData.getZoneContent(zone)
        val sky = zone.skyBottom

        GLES20.glClearColor(sky.first, sky.second, sky.third, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)

        val camRadYaw = Math.toRadians(state.cameraYaw.toDouble())
        val camRadPitch = Math.toRadians(state.cameraPitch.toDouble())
        val dist = if (zone.isPrivateEstate) 7.4f else 8.2f
        val horizDist = (dist * cos(camRadPitch)).toFloat()
        val camX = state.playerX + (sin(camRadYaw) * horizDist).toFloat()
        val camZ = state.playerZ + (cos(camRadYaw) * horizDist).toFloat()
        val camY = (1.6f + (dist * sin(camRadPitch)).toFloat()).coerceAtLeast(1.8f)

        Matrix.setLookAtM(
            ctx.viewMatrix, 0,
            camX, camY, camZ,
            state.playerX, 1.25f, state.playerZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(ctx.vpMatrix, 0, ctx.projMatrix, 0, ctx.viewMatrix, 0)

        GLES20.glUniform3f(ctx.uLightDirLoc, 0.45f, 0.9f, 0.35f)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, sky.first, sky.second, sky.third)

        // Outer sky disc / ground mosaic
        ctx.drawMesh(ctx.boxMesh, 0f, -0.05f, 0f, 64f, 0.1f, 64f, r = zone.groundPrimary.first, g = zone.groundPrimary.second, b = zone.groundPrimary.third)

        if (zone.isPrivateEstate) {
            EstateAndScenery3D.drawPrivateEstate(ctx, state.equippedCastleId, state.placedFurnitureIds, t)
        } else {
            EstateAndScenery3D.drawOutdoorWorldEnvironment(ctx, zone, t)
        }

        // Buildings
        for (b in content.buildings) {
            ctx.drawMesh(
                ctx.boxMesh, b.x, b.height * 0.5f, b.z,
                b.width, b.height, b.width,
                r = b.wallColor.first, g = b.wallColor.second, b = b.wallColor.third
            )
            if (b.isTower) {
                ctx.drawMesh(
                    ctx.coneMesh, b.x, b.height + b.width * 0.45f, b.z,
                    b.width * 0.85f, b.width * 0.95f, b.width * 0.85f,
                    r = b.roofColor.first, g = b.roofColor.second, b = b.roofColor.third
                )
            } else {
                ctx.drawMesh(
                    ctx.boxMesh, b.x, b.height + 0.35f, b.z,
                    b.width * 1.08f, 0.7f, b.width * 1.08f,
                    r = b.roofColor.first, g = b.roofColor.second, b = b.roofColor.third
                )
            }
        }

        // Portals
        for (portal in content.portals) {
            ctx.drawMesh(ctx.ringMesh, portal.x, 0.08f, portal.z, 2.2f, 1f, 2.2f, rotY = t * 50f, r = 0.25f, g = 0.88f, b = 1f, emissive = 0.7f)
            ctx.drawMesh(ctx.cylinderMesh, portal.x, 1.5f, portal.z, 0.22f, 3.0f, 0.22f, r = 0.35f, g = 0.75f, b = 1f, a = 0.42f, emissive = 0.85f)
            ctx.drawMesh(ctx.diamondMesh, portal.x, 2.7f + sin(t * 2.5f) * 0.12f, portal.z, 0.35f, 0.55f, 0.35f, rotY = t * 90f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.9f)
        }

        // Wisps
        val nowMs = System.currentTimeMillis()
        for (wisp in content.wisps) {
            if (!state.isWispCollected(wisp.id, nowMs)) {
                val bob = sin(t * 3.5f + wisp.x) * 0.15f
                val wr = if (wisp.isHealth) 0.96f else 0.25f
                val wg = if (wisp.isHealth) 0.24f else 0.65f
                val wb = if (wisp.isHealth) 0.35f else 1.0f
                ctx.drawMesh(ctx.sphereMesh, wisp.x, 0.9f + bob, wisp.z, 0.28f, 0.28f, 0.28f, r = wr, g = wg, b = wb, emissive = 0.9f)
                ctx.drawMesh(ctx.ringMesh, wisp.x, 0.9f + bob, wisp.z, 0.45f, 1f, 0.45f, rotY = t * 110f, r = wr, g = wg, b = wb, emissive = 0.7f)
            }
        }

        // NPCs
        for (npc in content.npcs) {
            val facePlayer = Math.toDegrees(atan2((state.playerX - npc.x).toDouble(), (state.playerZ - npc.z).toDouble())).toFloat()
            ctx.drawMesh(ctx.ringMesh, npc.x, 0.05f, npc.z, 1.3f, 1f, 1.3f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.45f)
            HumanAvatar3D.drawHumanWizard(
                ctx = ctx,
                x = npc.x,
                z = npc.z,
                yaw = facePlayer,
                walkPhase = 0f,
                walkBlend = 0f,
                idleBob = sin(t * 2.2f + npc.x) * 0.02f,
                school = npc.school,
                appearance = npc.appearance,
                scale = 1.08f,
                timeSec = t
            )
            ctx.drawMesh(ctx.diamondMesh, npc.x, 2.48f + sin(t * 3f) * 0.08f, npc.z, 0.16f, 0.26f, 0.16f, rotY = t * 80f, r = 0.98f, g = 0.84f, b = 0.24f, emissive = 0.9f)
        }

        // Enemies with patrolling & duel circles
        for (spawn in content.enemies) {
            val angle = t * 0.65f + spawn.x
            val ex = spawn.x + cos(angle) * spawn.patrolRadius
            val ez = spawn.z + sin(angle) * spawn.patrolRadius
            val enemyYaw = Math.toDegrees(atan2((-sin(angle)).toDouble(), cos(angle).toDouble())).toFloat()

            ctx.drawMesh(ctx.ringMesh, spawn.x, 0.04f, spawn.z, 2.4f, 1f, 2.4f, rotY = -t * 30f, r = spawn.enemy.school.r, g = spawn.enemy.school.g, b = spawn.enemy.school.b, emissive = 0.5f)
            EnemyModels3D.drawEnemyModel(
                ctx = ctx,
                enemyId = spawn.enemy.id,
                school = spawn.enemy.school,
                isBoss = spawn.enemy.isBoss,
                x = ex,
                z = ez,
                yaw = enemyYaw,
                t = t,
                scale = if (spawn.enemy.isBoss) 1.25f else 0.96f
            )
        }

        // Quest Beacon Beam
        if (state.questBeaconActive) {
            val bx = state.questBeaconX
            val bz = state.questBeaconZ
            val pulse = 1.1f + sin(t * 4.5f) * 0.2f
            ctx.drawMesh(ctx.ringMesh, bx, 0.08f, bz, 2.6f * pulse, 1f, 2.6f * pulse, rotY = -t * 75f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.92f)
            ctx.drawMesh(ctx.cylinderMesh, bx, 3.8f, bz, 0.14f, 7.6f, 0.14f, r = 1.0f, g = 0.88f, b = 0.35f, a = 0.42f, emissive = 0.95f)
            ctx.drawMesh(ctx.diamondMesh, bx, 3.0f + sin(t * 3.5f) * 0.2f, bz, 0.28f, 0.48f, 0.28f, rotY = t * 120f, r = 1.0f, g = 0.92f, b = 0.40f, emissive = 0.95f)
        }

        // Local Wizard Player with two-bone walk cycle & Companion Pet
        val idleBob = sin(t * 2.6f) * 0.02f
        HumanAvatar3D.drawHumanWizard(
            ctx = ctx,
            x = state.playerX,
            z = state.playerZ,
            yaw = state.playerYaw,
            walkPhase = state.walkCycle,
            walkBlend = state.walkSpeedNorm,
            idleBob = idleBob,
            school = state.playerSchool,
            appearance = state.playerAppearance,
            scale = 1.0f,
            timeSec = t
        )
        HumanAvatar3D.drawCompanionPet(ctx, state.playerX, state.playerZ, state.playerYaw, state.equippedPetId, t)
    }

    private fun renderDuelArena(t: Float, dt: Float) {
        if (state.duelAnimActive) {
            val nextP = state.duelAnimProgress + dt * 0.56f
            if (nextP >= 1.0f) {
                state.duelAnimActive = false
                state.duelAnimProgress = -1f
                onDuelAnimFinished()
            } else {
                state.duelAnimProgress = nextP
            }
        }

        val es = state.duelEnemySchool
        val bgR = 0.05f + es.r * 0.08f
        val bgG = 0.04f + es.g * 0.08f
        val bgB = 0.12f + es.b * 0.12f
        GLES20.glClearColor(bgR, bgG, bgB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)

        val p = if (state.duelAnimActive) state.duelAnimProgress.coerceIn(0f, 1f) else -1f
        val shake = if (p in 0.62f..0.82f && !state.duelAnimFizzled && state.duelAnimKind in listOf(SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN)) {
            sin(t * 65f) * 0.14f
        } else {
            0f
        }
        val camX = 7.0f + shake
        val camY = 3.7f
        val camZ = 0.4f + shake * 0.5f
        Matrix.setLookAtM(ctx.viewMatrix, 0, camX, camY, camZ, 0f, 1.3f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(ctx.vpMatrix, 0, ctx.projMatrix, 0, ctx.viewMatrix, 0)

        GLES20.glUniform3f(ctx.uLightDirLoc, 0.5f, 0.85f, 0.3f)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, bgR, bgG, bgB)

        // Duel Sigil Floor
        ctx.drawMesh(ctx.cylinderMesh, 0f, -0.05f, 0f, 7.6f, 0.12f, 7.6f, r = 0.16f, g = 0.14f, b = 0.28f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.03f, 0f, 6.2f, 1f, 6.2f, rotY = t * 14f, r = es.r, g = es.g, b = es.b, emissive = 0.55f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.04f, 0f, 3.8f, 1f, 3.8f, rotY = -t * 20f, r = 0.96f, g = 0.78f, b = 0.25f, emissive = 0.4f)

        val playerZ = 3.2f
        val enemyZ = -3.2f
        ctx.drawMesh(ctx.ringMesh, 0f, 0.06f, playerZ, 1.4f, 1f, 1.4f, rotY = t * 40f, r = state.playerSchool.r, g = state.playerSchool.g, b = state.playerSchool.b, emissive = 0.75f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.06f, enemyZ, 1.8f, 1f, 1.8f, rotY = -t * 40f, r = es.r, g = es.g, b = es.b, emissive = 0.75f)

        val casterPose = if (p >= 0f && p < 0.36f) sin((p / 0.36f) * PI).toFloat() else 0f
        val targetIsDamaged = !state.duelAnimFizzled && !state.duelAnimIsHeal &&
            state.duelAnimKind in listOf(SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN, SpellKind.TRAP, SpellKind.WEAKNESS)
        val victimRecoil = if (p in 0.62f..0.94f && targetIsDamaged) sin(((p - 0.62f) / 0.32f) * PI).toFloat() else 0f

        HumanAvatar3D.drawHumanWizard(
            ctx = ctx,
            x = 0f,
            z = playerZ,
            yaw = 180f,
            walkPhase = 0f,
            walkBlend = 0f,
            idleBob = sin(t * 2.5f) * 0.02f,
            school = state.playerSchool,
            appearance = state.playerAppearance,
            scale = 1.0f,
            timeSec = t,
            castPose = if (state.duelAnimFromPlayer) casterPose else 0f,
            hitRecoil = if (!state.duelAnimFromPlayer) victimRecoil else 0f
        )

        EnemyModels3D.drawEnemyModel(
            ctx = ctx,
            enemyId = state.duelEnemyId,
            school = es,
            isBoss = state.duelEnemyIsBoss,
            x = 0f,
            z = enemyZ,
            yaw = 0f,
            t = t,
            scale = if (state.duelEnemyIsBoss) 1.32f else 1.10f,
            castPose = if (!state.duelAnimFromPlayer) casterPose else 0f,
            hitRecoil = if (state.duelAnimFromPlayer) victimRecoil else 0f
        )

        if (state.duelAnimActive && p >= 0f) {
            drawDuelSpellVfx(t, p, playerZ, enemyZ)
        }
    }

    private fun drawDuelSpellVfx(t: Float, p: Float, playerZ: Float, enemyZ: Float) {
        val spSchool = state.duelAnimSchool
        val sr = spSchool.r
        val sg = spSchool.g
        val sb = spSchool.b
        val ar = spSchool.accentColor.red
        val ag = spSchool.accentColor.green
        val ab = spSchool.accentColor.blue

        val casterZ = if (state.duelAnimFromPlayer) playerZ else enemyZ
        val oppZ = if (state.duelAnimFromPlayer) enemyZ else playerZ
        val targetZ = if (state.duelAnimKind in listOf(SpellKind.HEAL, SpellKind.HOT, SpellKind.BLADE, SpellKind.SHIELD)) casterZ else oppZ

        // Phase 1: School Casting Sigil
        if (p < 0.40f) {
            val sigilGrowth = (p / 0.25f).coerceIn(0f, 1.15f)
            val fade = if (p > 0.30f) 1f - ((p - 0.30f) / 0.10f) else 1f
            ctx.drawMesh(ctx.ringMesh, 0f, 0.14f, casterZ, 2.2f * sigilGrowth, 1f, 2.2f * sigilGrowth, rotY = t * 180f, r = sr, g = sg, b = sb, a = fade, emissive = 0.9f)
            ctx.drawMesh(ctx.ringMesh, 0f, 1.35f + p * 0.9f, casterZ, 1.4f * sigilGrowth, 1f, 1.4f * sigilGrowth, rotY = -t * 210f, r = ar, g = ag, b = ab, a = fade, emissive = 0.9f)
        }

        // Fizzle spark
        if (state.duelAnimFizzled) {
            if (p in 0.26f..0.75f) {
                val fp = (p - 0.26f) / 0.49f
                for (i in 0..4) {
                    val ang = i * 72f + t * 240f
                    val sx = cos(ang) * (0.25f + fp * 0.8f)
                    val sz = casterZ + sin(ang) * (0.25f + fp * 0.8f)
                    ctx.drawMesh(ctx.boxMesh, sx, 1.5f - fp * 0.6f, sz, 0.14f, 0.14f, 0.14f, rotY = ang, r = 0.65f, g = 0.65f, b = 0.72f, a = 1f - fp, emissive = 0.5f)
                }
            }
            return
        }

        // Phase 2: Projectile / Buff Invocation
        if (p in 0.30f..0.64f) {
            val tp = ((p - 0.30f) / 0.34f).coerceIn(0f, 1f)
            when (state.duelAnimKind) {
                SpellKind.HEAL, SpellKind.HOT -> {
                    val rise = tp * 2.2f
                    ctx.drawMesh(ctx.ringMesh, 0f, 0.3f + rise, targetZ, 1.6f, 1f, 1.6f, rotY = t * 160f, r = 0.22f, g = 0.95f, b = 0.52f, emissive = 0.9f)
                    for (i in 0..5) {
                        val ang = t * 5f + i * 1.05f
                        ctx.drawMesh(ctx.diamondMesh, cos(ang) * 0.7f, 0.4f + (i * 0.25f + rise * 0.6f) % 2.1f, targetZ + sin(ang) * 0.7f, 0.14f, 0.22f, 0.14f, r = 0.45f, g = 1.0f, b = 0.68f, emissive = 0.95f)
                    }
                }
                SpellKind.BLADE, SpellKind.SHIELD, SpellKind.TRAP, SpellKind.WEAKNESS -> {
                    val s = 0.5f + tp * 1.2f
                    ctx.drawMesh(ctx.diamondMesh, 0f, 2.0f - tp * 0.5f, targetZ, 0.38f * s, 0.62f * s, 0.38f * s, rotY = t * 180f, r = sr, g = sg, b = sb, emissive = 0.92f)
                    ctx.drawMesh(ctx.ringMesh, 0f, 1.3f, targetZ, 1.6f, 1f, 1.6f, rotY = t * 160f, r = ar, g = ag, b = ab, emissive = 0.85f)
                }
                SpellKind.AOE_DAMAGE -> {
                    val curZ = casterZ + (targetZ - casterZ) * tp
                    val height = sin(tp * PI).toFloat() * 2.8f + (1f - tp) * 1.5f + tp * 1.2f
                    ctx.drawMesh(ctx.sphereMesh, 0f, height + 0.5f, curZ, 0.62f, 0.62f, 0.62f, r = sr, g = sg, b = sb, emissive = 0.95f)
                    ctx.drawMesh(ctx.ringMesh, 0f, height + 0.5f, curZ, 1.2f, 1f, 1.2f, rotY = t * 220f, rotX = 60f, r = ar, g = ag, b = ab, emissive = 0.95f)
                }
                else -> {
                    val curZ = casterZ + (targetZ - casterZ) * tp
                    val height = 1.45f + sin(tp * PI).toFloat() * 1.1f
                    ctx.drawMesh(ctx.diamondMesh, 0f, height, curZ, 0.44f, 0.44f, 0.76f, rotY = t * 260f, r = sr, g = sg, b = sb, emissive = 0.96f)
                    ctx.drawMesh(ctx.sphereMesh, 0f, height, curZ + (if (state.duelAnimFromPlayer) 0.45f else -0.45f), 0.26f, 0.26f, 0.26f, r = ar, g = ag, b = ab, emissive = 0.88f)
                }
            }
        }

        // Phase 3: Impact Blast & Drain Return
        if (p >= 0.60f) {
            val ip = ((p - 0.60f) / 0.40f).coerceIn(0f, 1f)
            val fade = (1f - ip).coerceIn(0f, 1f)
            val expand = 0.6f + ip * 2.2f

            when (state.duelAnimKind) {
                SpellKind.HEAL, SpellKind.HOT -> {
                    ctx.drawMesh(ctx.ringMesh, 0f, 0.25f + ip * 1.8f, targetZ, expand * 0.9f, 1f, expand * 0.9f, r = 0.25f, g = 0.98f, b = 0.55f, a = fade, emissive = 0.92f)
                }
                SpellKind.DRAIN -> {
                    ctx.drawMesh(ctx.ringMesh, 0f, 1.15f, targetZ, expand, 1f, expand, rotY = t * 180f, r = sr, g = sg, b = sb, a = fade, emissive = 0.92f)
                    val retZ = targetZ + (casterZ - targetZ) * ip
                    ctx.drawMesh(ctx.sphereMesh, 0f, 1.35f + sin(ip * PI).toFloat() * 0.85f, retZ, 0.34f, 0.34f, 0.34f, r = 0.25f, g = 0.98f, b = 0.58f, a = fade, emissive = 0.95f)
                }
                else -> {
                    ctx.drawMesh(ctx.sphereMesh, 0f, 1.25f, targetZ, 0.9f + ip * 1.35f, 0.9f + ip * 1.35f, 0.9f + ip * 1.35f, r = sr, g = sg, b = sb, a = fade * 0.72f, emissive = 0.98f)
                    ctx.drawMesh(ctx.ringMesh, 0f, 0.16f, targetZ, expand * 1.35f, 1f, expand * 1.35f, rotY = -t * 150f, r = ar, g = ag, b = ab, a = fade, emissive = 0.92f)
                    for (k in 0..5) {
                        val ang = k * 60f + ip * 90f
                        val rad = 0.45f + ip * 1.45f
                        ctx.drawMesh(ctx.diamondMesh, cos(ang) * rad, 1.25f + abs(sin(ang)) * 0.8f, targetZ + sin(ang) * rad, 0.18f, 0.28f, 0.18f, rotY = ang, r = ar, g = ag, b = ab, a = fade, emissive = 0.95f)
                    }
                }
            }
        }
    }
}
