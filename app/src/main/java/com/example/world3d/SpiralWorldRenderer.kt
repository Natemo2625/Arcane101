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
import kotlin.math.sqrt

class SpiralWorldRenderer(
    private val state: WorldGameState,
    private val onDuelAnimFinished: () -> Unit = {}
) : GLSurfaceView.Renderer {

    private val ctx = WorldRenderContext()
    private val startTimeMs = System.currentTimeMillis()
    private var lastFrameMs = startTimeMs
    private var viewportWidth = 1
    private var viewportHeight = 1
    private val playerWorldPos = FloatArray(4)
    private val playerClipPos = FloatArray(4)

    private val tmpWorld = FloatArray(4)
    private val tmpClip = FloatArray(4)

    private fun projectToScreen(wx: Float, wy: Float, wz: Float): Pair<Float, Float>? {
        tmpWorld[0] = wx
        tmpWorld[1] = wy
        tmpWorld[2] = wz
        tmpWorld[3] = 1f
        Matrix.multiplyMV(tmpClip, 0, ctx.vpMatrix, 0, tmpWorld, 0)
        val w = tmpClip[3]
        if (w <= 0.05f) return null
        val nx = (tmpClip[0] / w + 1f) * 0.5f
        val ny = (1f - tmpClip[1] / w) * 0.5f
        if (nx < -0.1f || nx > 1.1f || ny < -0.1f || ny > 1.1f) return null
        return nx to ny
    }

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
        Matrix.perspectiveM(ctx.projMatrix, 0, 50f, aspect, 0.5f, 165f)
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
        ctx.disablePlayerCutout()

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
            timeSec = t,
            equippedHatId = state.previewHatId,
            equippedRobeId = state.previewRobeId,
            equippedWandId = state.previewWandId
        )
        HumanAvatar3D.drawCompanionPet(ctx, 0f, 0f, spinYaw, state.previewPetId, t)
        state.projectedNameplates = emptyList()
    }

    private fun renderWorldExploration(t: Float) {
        val zone = state.zone
        val content = WorldData.getZoneContent(zone)
        val sky = zone.skyBottom

        GLES20.glClearColor(sky.first, sky.second, sky.third, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)
        ctx.disablePlayerCutout()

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

        // 1. Flat ground disc & zone paths / estate floor
        val baseSize = if (zone.isPrivateEstate) 34f else 104f
        ctx.drawMesh(ctx.boxMesh, 0f, -0.05f, 0f, baseSize, 0.1f, baseSize, r = zone.groundPrimary.first, g = zone.groundPrimary.second, b = zone.groundPrimary.third)
        if (zone.isPrivateEstate) {
            EstateAndScenery3D.drawPrivateEstateFloor(ctx, state.equippedCastleId)
        } else {
            EstateAndScenery3D.drawOutdoorGround(ctx, zone)
        }

        val framePlates = mutableListOf<ProjectedNameplate>()

        // 2. Opaque Portals, Wisps, NPCs, Enemies, Quest Diamond, and Player Avatar + Companion Pet
        for (portal in content.portals) {
            ctx.drawMesh(ctx.ringMesh, portal.x, 0.08f, portal.z, 2.2f, 1f, 2.2f, rotY = t * 50f, r = 0.25f, g = 0.88f, b = 1f, emissive = 0.7f)
            ctx.drawMesh(ctx.diamondMesh, portal.x, 2.7f + sin(t * 2.5f) * 0.12f, portal.z, 0.35f, 0.55f, 0.35f, rotY = t * 90f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.9f)
        }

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
                timeSec = t,
                equippedHatId = "hat_prof",
                equippedRobeId = "robe_prof"
            )
            ctx.drawMesh(ctx.diamondMesh, npc.x, 2.48f + sin(t * 3f) * 0.08f, npc.z, 0.16f, 0.26f, 0.16f, rotY = t * 80f, r = 0.98f, g = 0.84f, b = 0.24f, emissive = 0.9f)
            val dSq = (npc.x - state.playerX) * (npc.x - state.playerX) + (npc.z - state.playerZ) * (npc.z - state.playerZ)
            if (dSq <= 26f * 26f) {
                projectToScreen(npc.x, 2.78f, npc.z)?.let { (sx, sy) ->
                    framePlates.add(
                        ProjectedNameplate(
                            id = "npc_${npc.id}",
                            label = npc.name,
                            subLabel = npc.role,
                            screenX = sx,
                            screenY = sy,
                            school = npc.school,
                            isBoss = false,
                            kind = NameplateKind.NPC
                        )
                    )
                }
            }
        }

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
            val dSq = (ex - state.playerX) * (ex - state.playerX) + (ez - state.playerZ) * (ez - state.playerZ)
            if (dSq <= 24f * 24f) {
                val headY = if (spawn.enemy.isBoss) 2.90f else 2.28f
                projectToScreen(ex, headY, ez)?.let { (sx, sy) ->
                    framePlates.add(
                        ProjectedNameplate(
                            id = "enemy_${spawn.spawnId}",
                            label = spawn.enemy.name,
                            subLabel = if (spawn.enemy.isBoss) "Boss • Rk.${spawn.enemy.rank}" else "Rk.${spawn.enemy.rank}",
                            screenX = sx,
                            screenY = sy,
                            school = spawn.enemy.school,
                            isBoss = spawn.enemy.isBoss,
                            kind = NameplateKind.ENEMY
                        )
                    )
                }
            }
        }

        if (state.questBeaconActive) {
            val bx = state.questBeaconX
            val bz = state.questBeaconZ
            val pulse = 1.1f + sin(t * 4.5f) * 0.2f
            ctx.drawMesh(ctx.ringMesh, bx, 0.08f, bz, 2.6f * pulse, 1f, 2.6f * pulse, rotY = -t * 75f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.92f)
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
            timeSec = t,
            equippedHatId = state.equippedHatId,
            equippedRobeId = state.equippedRobeId,
            equippedWandId = state.equippedWandId
        )
        HumanAvatar3D.drawCompanionPet(ctx, state.playerX, state.playerZ, state.playerYaw, state.equippedPetId, t)
        projectToScreen(state.playerX, 2.38f, state.playerZ)?.let { (sx, sy) ->
            framePlates.add(
                ProjectedNameplate(
                    id = "player_local",
                    label = state.playerName,
                    subLabel = state.playerSchool.displayName,
                    screenX = sx,
                    screenY = sy,
                    school = state.playerSchool,
                    isBoss = false,
                    kind = NameplateKind.PLAYER
                )
            )
        }
        state.projectedNameplates = framePlates

        // 3. Enable smooth radial see-through cutout around the player for structures/pillars in front of camera
        playerWorldPos[0] = state.playerX
        playerWorldPos[1] = 1.08f
        playerWorldPos[2] = state.playerZ
        playerWorldPos[3] = 1f
        Matrix.multiplyMV(playerClipPos, 0, ctx.vpMatrix, 0, playerWorldPos, 0)
        val clipW = playerClipPos[3].takeIf { it > 0.01f } ?: 1f
        val ndcX = playerClipPos[0] / clipW
        val ndcY = playerClipPos[1] / clipW
        val dx = state.playerX - camX
        val dy = 1.25f - camY
        val dz = state.playerZ - camZ
        val fwdLen = sqrt(dx * dx + dy * dy + dz * dz).coerceAtLeast(0.001f)
        val fwdX = dx / fwdLen
        val fwdY = dy / fwdLen
        val fwdZ = dz / fwdLen
        val playerFwdDist = (state.playerX - camX) * fwdX + (1.08f - camY) * fwdY + (state.playerZ - camZ) * fwdZ
        val aspect = viewportWidth.toFloat() / viewportHeight.coerceAtLeast(1).toFloat()
        ctx.setPlayerCutout(ndcX, ndcY, playerFwdDist, aspect, fwdX, fwdY, fwdZ)

        if (zone.isPrivateEstate) {
            EstateAndScenery3D.drawPrivateEstateProps(ctx, state.equippedCastleId, state.placedFurnitureIds, t)
        } else {
            EstateAndScenery3D.drawOutdoorProps(ctx, zone, t)
        }

        // Buildings & Towers (fade smoothly in a circle around player when obstructing line of sight)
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

        // 4. Translucent Portal Pillars & Quest Beacon Beam (drawn last without depth writes + cutout active)
        GLES20.glDepthMask(false)
        for (portal in content.portals) {
            ctx.drawMesh(ctx.cylinderMesh, portal.x, 1.5f, portal.z, 0.22f, 3.0f, 0.22f, r = 0.35f, g = 0.75f, b = 1f, a = 0.42f, emissive = 0.85f)
        }
        if (state.questBeaconActive) {
            ctx.drawMesh(ctx.cylinderMesh, state.questBeaconX, 3.8f, state.questBeaconZ, 0.14f, 7.6f, 0.14f, r = 1.0f, g = 0.88f, b = 0.35f, a = 0.42f, emissive = 0.95f)
        }
        GLES20.glDepthMask(true)
        ctx.disablePlayerCutout()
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
        ctx.disablePlayerCutout()

        val p = if (state.duelAnimActive) state.duelAnimProgress.coerceIn(0f, 1f) else -1f
        val shake = if (p in 0.62f..0.82f && !state.duelAnimFizzled && state.duelAnimKind in listOf(SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN)) {
            sin(t * 65f) * 0.14f
        } else {
            0f
        }
        val aspect = (viewportWidth.toFloat() / viewportHeight.toFloat()).coerceAtLeast(0.55f)
        val aspectZoom = if (aspect < 1.6f) (1.6f / aspect).coerceIn(1f, 2.2f) else 1f
        val camX = 13.0f * aspectZoom + shake
        val camY = 5.7f * aspectZoom
        val camZ = shake * 0.5f
        Matrix.setLookAtM(ctx.viewMatrix, 0, camX, camY, camZ, 0f, 0.55f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(ctx.vpMatrix, 0, ctx.projMatrix, 0, ctx.viewMatrix, 0)

        GLES20.glUniform3f(ctx.uLightDirLoc, 0.5f, 0.85f, 0.3f)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, bgR, bgG, bgB)

        // Duel Sigil Floor
        ctx.drawMesh(ctx.cylinderMesh, 0f, -0.05f, 0f, 7.6f, 0.12f, 7.6f, r = 0.16f, g = 0.14f, b = 0.28f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.03f, 0f, 6.2f, 1f, 6.2f, rotY = t * 14f, r = es.r, g = es.g, b = es.b, emissive = 0.55f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.04f, 0f, 3.8f, 1f, 3.8f, rotY = -t * 20f, r = 0.96f, g = 0.78f, b = 0.25f, emissive = 0.4f)

        val wizards = state.duelTeammates.ifEmpty {
            listOf(
                DuelAvatarRenderInfo(
                    userId = "local",
                    school = state.playerSchool,
                    appearance = state.playerAppearance,
                    slotIndex = 0,
                    isAlive = true
                )
            )
        }
        val count = wizards.size

        val fallbackEnemyTemplate = WorldData.enemyTemplates[state.duelEnemyId]
        val enemyList = state.duelEnemies.ifEmpty {
            listOf(
                DuelEnemyRenderInfo(
                    enemyId = state.duelEnemyId,
                    name = fallbackEnemyTemplate?.name ?: "Enemy",
                    school = es,
                    isBoss = state.duelEnemyIsBoss,
                    rank = fallbackEnemyTemplate?.rank ?: 1,
                    slotIndex = 0,
                    isAlive = true
                )
            )
        }
        val enemyCount = enemyList.size

        fun wizardCoord(orderIdx: Int): Pair<Float, Float> {
            return when (count) {
                1 -> 0f to 3.2f
                2 -> (if (orderIdx == 0) -1.1f else 1.1f) to 3.32f
                3 -> when (orderIdx) {
                    0 -> -1.75f to 3.45f
                    1 -> 0f to 3.12f
                    else -> 1.75f to 3.45f
                }
                else -> when (orderIdx) {
                    0 -> -2.15f to 3.55f
                    1 -> -0.72f to 3.18f
                    2 -> 0.72f to 3.18f
                    else -> 2.15f to 3.55f
                }
            }
        }

        fun enemyCoord(orderIdx: Int): Pair<Float, Float> {
            return when (enemyCount) {
                1 -> 0f to -3.2f
                2 -> (if (orderIdx == 0) -1.15f else 1.15f) to -3.32f
                3 -> when (orderIdx) {
                    0 -> -1.75f to -3.45f
                    1 -> 0f to -3.12f
                    else -> 1.75f to -3.45f
                }
                else -> when (orderIdx) {
                    0 -> -2.15f to -3.55f
                    1 -> -0.72f to -3.18f
                    2 -> 0.72f to -3.18f
                    else -> 2.15f to -3.55f
                }
            }
        }

        fun coordForSlot(slotIndex: Int): Pair<Float, Float> {
            val foundIdx = wizards.indexOfFirst { it.slotIndex == slotIndex }
            return if (foundIdx >= 0) wizardCoord(foundIdx) else wizardCoord(0)
        }

        fun enemyCoordForSlot(slotIndex: Int): Pair<Float, Float> {
            val foundIdx = enemyList.indexOfFirst { it.slotIndex == slotIndex }
            return if (foundIdx >= 0) enemyCoord(foundIdx) else enemyCoord(0)
        }

        val casterPose = if (p >= 0f && p < 0.36f) sin((p / 0.36f) * PI).toFloat() else 0f
        val targetIsDamaged = !state.duelAnimFizzled && !state.duelAnimIsHeal &&
            state.duelAnimKind in listOf(SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN, SpellKind.TRAP, SpellKind.WEAKNESS)
        val victimRecoil = if (p in 0.62f..0.94f && targetIsDamaged) sin(((p - 0.62f) / 0.32f) * PI).toFloat() else 0f

        val duelPlates = mutableListOf<ProjectedNameplate>()

        wizards.forEachIndexed { idx, wiz ->
            val (wx, wz) = wizardCoord(idx)
            val wyaw = 180f - wx * 9f
            ctx.drawMesh(
                ctx.ringMesh,
                wx, 0.06f, wz,
                1.25f, 1f, 1.25f,
                rotY = t * (40f + idx * 8f),
                r = wiz.school.r, g = wiz.school.g, b = wiz.school.b,
                emissive = if (wiz.isAlive) 0.75f else 0.25f
            )
            val isCasting = state.duelAnimActive && state.duelAnimFromPlayer && wiz.slotIndex == state.duelAnimCasterSlot
            val isHit = state.duelAnimActive && !state.duelAnimFromPlayer &&
                (state.duelAnimKind == SpellKind.AOE_DAMAGE || wiz.slotIndex == state.duelAnimTargetSlot)
            HumanAvatar3D.drawHumanWizard(
                ctx = ctx,
                x = wx,
                z = wz,
                yaw = wyaw,
                walkPhase = 0f,
                walkBlend = 0f,
                idleBob = if (wiz.isAlive) sin(t * 2.5f + idx * 0.7f) * 0.02f else -0.08f,
                school = wiz.school,
                appearance = wiz.appearance,
                scale = if (wiz.isAlive) 1.0f else 0.80f,
                timeSec = t,
                castPose = if (isCasting) casterPose else 0f,
                hitRecoil = if (isHit) victimRecoil else 0f,
                equippedHatId = wiz.equippedHatId,
                equippedRobeId = wiz.equippedRobeId,
                equippedWandId = wiz.equippedWandId
            )
            HumanAvatar3D.drawCompanionPet(ctx, wx, wz, wyaw, wiz.equippedPetId, t)
            projectToScreen(wx, 2.38f, wz)?.let { (sx, sy) ->
                duelPlates.add(
                    ProjectedNameplate(
                        id = "duel_wiz_${wiz.slotIndex}",
                        label = wiz.wizardName,
                        subLabel = wiz.school.displayName,
                        screenX = sx,
                        screenY = sy,
                        school = wiz.school,
                        isBoss = false,
                        kind = if (idx == 0) NameplateKind.PLAYER else NameplateKind.TEAMMATE
                    )
                )
            }
        }

        enemyList.forEachIndexed { idx, en ->
            val (ex, ez) = enemyCoord(idx)
            val eyaw = -ex * 9f
            val ringScale = if (en.isBoss) 1.75f else 1.35f
            ctx.drawMesh(
                ctx.ringMesh,
                ex, 0.06f, ez,
                ringScale, 1f, ringScale,
                rotY = -t * (38f + idx * 7f),
                r = en.school.r, g = en.school.g, b = en.school.b,
                emissive = if (en.isAlive) 0.75f else 0.22f
            )
            val isEnemyCasting = state.duelAnimActive && !state.duelAnimFromPlayer && en.slotIndex == state.duelAnimCasterSlot
            val isEnemyHit = state.duelAnimActive && state.duelAnimFromPlayer &&
                (state.duelAnimKind == SpellKind.AOE_DAMAGE || en.slotIndex == state.duelAnimTargetSlot)
            val baseScale = if (en.isBoss) 1.28f else 1.04f
            EnemyModels3D.drawEnemyModel(
                ctx = ctx,
                enemyId = en.enemyId,
                school = en.school,
                isBoss = en.isBoss,
                x = ex,
                z = ez,
                yaw = eyaw,
                t = t + idx * 0.6f,
                scale = if (en.isAlive) baseScale else baseScale * 0.72f,
                castPose = if (isEnemyCasting) casterPose else 0f,
                hitRecoil = if (isEnemyHit) victimRecoil else 0f
            )
            if (en.isAlive) {
                val enemyHeadY = if (en.isBoss) 2.95f else 2.40f
                projectToScreen(ex, enemyHeadY, ez)?.let { (sx, sy) ->
                    duelPlates.add(
                        ProjectedNameplate(
                            id = "duel_enemy_${en.slotIndex}",
                            label = en.name,
                            subLabel = if (en.isBoss) "Boss • Rk.${en.rank}" else "Rk.${en.rank}",
                            screenX = sx,
                            screenY = sy,
                            school = en.school,
                            isBoss = en.isBoss,
                            kind = NameplateKind.ENEMY
                        )
                    )
                }
            }
        }
        state.projectedNameplates = duelPlates

        if (state.duelAnimActive && p >= 0f) {
            val (cWizX, cWizZ) = coordForSlot(state.duelAnimCasterSlot)
            val (tWizX, tWizZ) = coordForSlot(state.duelAnimTargetSlot)
            val (cEnX, cEnZ) = enemyCoordForSlot(state.duelAnimCasterSlot)
            val (tEnX, tEnZ) = enemyCoordForSlot(state.duelAnimTargetSlot)
            val casterPos = if (state.duelAnimFromPlayer) cWizX to cWizZ else cEnX to cEnZ
            val oppPos = if (state.duelAnimFromPlayer) {
                if (state.duelAnimKind == SpellKind.AOE_DAMAGE && enemyCount > 1) 0f to -3.28f else tEnX to tEnZ
            } else {
                tWizX to tWizZ
            }
            val selfTargetPos = if (state.duelAnimFromPlayer) tWizX to tWizZ else cEnX to cEnZ
            val targetPos = if (state.duelAnimKind in listOf(SpellKind.HEAL, SpellKind.HOT, SpellKind.BLADE, SpellKind.SHIELD)) {
                selfTargetPos
            } else {
                oppPos
            }
            drawDuelSpellVfx(t, p, casterPos.first, casterPos.second, targetPos.first, targetPos.second)
        }
    }

    private fun drawDuelSpellVfx(
        t: Float,
        p: Float,
        casterX: Float,
        casterZ: Float,
        targetX: Float,
        targetZ: Float
    ) {
        val spSchool = state.duelAnimSchool
        val sr = spSchool.r
        val sg = spSchool.g
        val sb = spSchool.b
        val ar = spSchool.accentColor.red
        val ag = spSchool.accentColor.green
        val ab = spSchool.accentColor.blue

        // Phase 1: School Casting Sigil
        if (p < 0.40f) {
            val sigilGrowth = (p / 0.25f).coerceIn(0f, 1.15f)
            val fade = if (p > 0.30f) 1f - ((p - 0.30f) / 0.10f) else 1f
            ctx.drawMesh(ctx.ringMesh, casterX, 0.14f, casterZ, 2.2f * sigilGrowth, 1f, 2.2f * sigilGrowth, rotY = t * 180f, r = sr, g = sg, b = sb, a = fade, emissive = 0.9f)
            ctx.drawMesh(ctx.ringMesh, casterX, 1.35f + p * 0.9f, casterZ, 1.4f * sigilGrowth, 1f, 1.4f * sigilGrowth, rotY = -t * 210f, r = ar, g = ag, b = ab, a = fade, emissive = 0.9f)
        }

        // Fizzle spark
        if (state.duelAnimFizzled) {
            if (p in 0.26f..0.75f) {
                val fp = (p - 0.26f) / 0.49f
                for (i in 0..4) {
                    val ang = i * 72f + t * 240f
                    val sx = casterX + cos(ang) * (0.25f + fp * 0.8f)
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
                    ctx.drawMesh(ctx.ringMesh, targetX, 0.3f + rise, targetZ, 1.6f, 1f, 1.6f, rotY = t * 160f, r = 0.22f, g = 0.95f, b = 0.52f, emissive = 0.9f)
                    for (i in 0..5) {
                        val ang = t * 5f + i * 1.05f
                        ctx.drawMesh(ctx.diamondMesh, targetX + cos(ang) * 0.7f, 0.4f + (i * 0.25f + rise * 0.6f) % 2.1f, targetZ + sin(ang) * 0.7f, 0.14f, 0.22f, 0.14f, r = 0.45f, g = 1.0f, b = 0.68f, emissive = 0.95f)
                    }
                }
                SpellKind.BLADE, SpellKind.SHIELD, SpellKind.TRAP, SpellKind.WEAKNESS -> {
                    val s = 0.5f + tp * 1.2f
                    ctx.drawMesh(ctx.diamondMesh, targetX, 2.0f - tp * 0.5f, targetZ, 0.38f * s, 0.62f * s, 0.38f * s, rotY = t * 180f, r = sr, g = sg, b = sb, emissive = 0.92f)
                    ctx.drawMesh(ctx.ringMesh, targetX, 1.3f, targetZ, 1.6f, 1f, 1.6f, rotY = t * 160f, r = ar, g = ag, b = ab, emissive = 0.85f)
                }
                SpellKind.AOE_DAMAGE -> {
                    val curX = casterX + (targetX - casterX) * tp
                    val curZ = casterZ + (targetZ - casterZ) * tp
                    val height = sin(tp * PI).toFloat() * 2.8f + (1f - tp) * 1.5f + tp * 1.2f
                    ctx.drawMesh(ctx.sphereMesh, curX, height + 0.5f, curZ, 0.62f, 0.62f, 0.62f, r = sr, g = sg, b = sb, emissive = 0.95f)
                    ctx.drawMesh(ctx.ringMesh, curX, height + 0.5f, curZ, 1.2f, 1f, 1.2f, rotY = t * 220f, rotX = 60f, r = ar, g = ag, b = ab, emissive = 0.95f)
                }
                else -> {
                    val curX = casterX + (targetX - casterX) * tp
                    val curZ = casterZ + (targetZ - casterZ) * tp
                    val height = 1.45f + sin(tp * PI).toFloat() * 1.1f
                    ctx.drawMesh(ctx.diamondMesh, curX, height, curZ, 0.44f, 0.44f, 0.76f, rotY = t * 260f, r = sr, g = sg, b = sb, emissive = 0.96f)
                    ctx.drawMesh(ctx.sphereMesh, curX, height, curZ + (if (state.duelAnimFromPlayer) 0.45f else -0.45f), 0.26f, 0.26f, 0.26f, r = ar, g = ag, b = ab, emissive = 0.88f)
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
                    ctx.drawMesh(ctx.ringMesh, targetX, 0.25f + ip * 1.8f, targetZ, expand * 0.9f, 1f, expand * 0.9f, r = 0.25f, g = 0.98f, b = 0.55f, a = fade, emissive = 0.92f)
                }
                SpellKind.DRAIN -> {
                    ctx.drawMesh(ctx.ringMesh, targetX, 1.15f, targetZ, expand, 1f, expand, rotY = t * 180f, r = sr, g = sg, b = sb, a = fade, emissive = 0.92f)
                    val retX = targetX + (casterX - targetX) * ip
                    val retZ = targetZ + (casterZ - targetZ) * ip
                    ctx.drawMesh(ctx.sphereMesh, retX, 1.35f + sin(ip * PI).toFloat() * 0.85f, retZ, 0.34f, 0.34f, 0.34f, r = 0.25f, g = 0.98f, b = 0.58f, a = fade, emissive = 0.95f)
                }
                else -> {
                    ctx.drawMesh(ctx.sphereMesh, targetX, 1.25f, targetZ, 0.9f + ip * 1.35f, 0.9f + ip * 1.35f, 0.9f + ip * 1.35f, r = sr, g = sg, b = sb, a = fade * 0.72f, emissive = 0.98f)
                    ctx.drawMesh(ctx.ringMesh, targetX, 0.16f, targetZ, expand * 1.35f, 1f, expand * 1.35f, rotY = -t * 150f, r = ar, g = ag, b = ab, a = fade, emissive = 0.92f)
                    for (k in 0..5) {
                        val ang = k * 60f + ip * 90f
                        val rad = 0.45f + ip * 1.45f
                        ctx.drawMesh(ctx.diamondMesh, targetX + cos(ang) * rad, 1.25f + abs(sin(ang)) * 0.8f, targetZ + sin(ang) * rad, 0.18f, 0.28f, 0.18f, rotY = ang, r = ar, g = ag, b = ab, a = fade, emissive = 0.95f)
                    }
                }
            }
        }
    }
}
