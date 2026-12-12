package com.example.world3d

import android.opengl.GLES20
import android.opengl.GLSurfaceView
import android.opengl.Matrix
import android.os.SystemClock
import com.example.model.MagicSchool
import com.example.model.SpellKind
import com.example.model.WorldData
import com.example.settings.GameSettingsManager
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
    private var smoothedCamDist = 8.2f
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
        Matrix.perspectiveM(ctx.projMatrix, 0, 50f, aspect, 0.5f, 185f)
    }

    override fun onDrawFrame(gl: GL10?) {
        val frameStartUptime = SystemClock.uptimeMillis()
        val gfx = GameSettingsManager.current
        ctx.applyGraphicsSettings(
            shaderQuality = gfx.shaderQuality,
            shadows = gfx.shadowsEnabled,
            horizon = gfx.horizonDetail
        )

        val nowMs = System.currentTimeMillis()
        val dt = ((nowMs - lastFrameMs) / 1000f).coerceIn(0.001f, 0.05f)
        lastFrameMs = nowMs
        val elapsed = (nowMs - startTimeMs) / 1000f

        when {
            state.previewMode -> renderCharacterPreview(elapsed)
            state.duelMode -> renderDuelArena(elapsed, dt)
            else -> renderWorldExploration(elapsed, dt)
        }

        val targetFps = gfx.targetFps
        if (targetFps in 24..55) {
            val targetFrameMs = 1000L / targetFps
            val renderElapsed = SystemClock.uptimeMillis() - frameStartUptime
            val remaining = targetFrameMs - renderElapsed
            if (remaining > 2L) {
                try {
                    Thread.sleep(remaining.coerceAtMost(35L))
                } catch (_: InterruptedException) {
                }
            }
        }
    }

    private fun renderCharacterPreview(t: Float) {
        val school = state.previewSchool
        val bgR = 0.08f + school.r * 0.16f
        val bgG = 0.07f + school.g * 0.16f
        val bgB = 0.16f + school.b * 0.18f
        GLES20.glClearColor(bgR, bgG, bgB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)
        ctx.disablePlayerCutout()
        ctx.setFrameTime(t)

        val camX = 0f
        val camY = 1.62f
        val camZ = 4.70f
        Matrix.setLookAtM(ctx.viewMatrix, 0, camX, camY, camZ, 0f, 1.05f, 0f, 0f, 1f, 0f)
        Matrix.multiplyMM(ctx.vpMatrix, 0, ctx.projMatrix, 0, ctx.viewMatrix, 0)

        ctx.drawSkyDome(
            camX = camX, camY = camY, camZ = camZ,
            topColor = Triple(0.03f, 0.03f, 0.12f),
            bottomColor = Triple(bgR, bgG, bgB),
            sunDirX = 0.35f, sunDirY = 0.65f, sunDirZ = -0.65f,
            starIntensity = 0.85f,
            timeSec = t
        )

        GLES20.glUniform3f(ctx.uLightDirLoc, 0.42f, 0.86f, 0.72f)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, bgR, bgG, bgB)

        // Heroic marble & gold pedestal dais + flanked sanctuary pillars behind the hero
        ctx.drawMesh(ctx.groundDiscMesh, 0f, -0.09f, 0f, 2.25f, 0.10f, 2.25f, r = 0.18f, g = 0.17f, b = 0.28f, mat = MaterialPreset.STONE)
        ctx.drawMesh(ctx.groundDiscMesh, 0f, -0.02f, 0f, 1.65f, 0.09f, 1.65f, r = 0.28f, g = 0.26f, b = 0.40f, mat = MaterialPreset.MARBLE)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.03f, 0f, 1.72f, 0.45f, 1.72f, r = school.r, g = school.g, b = school.b, emissive = 0.62f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.045f, 0f, 1.32f, 0.45f, 1.32f, rotY = t * 38f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.48f, mat = MaterialPreset.METAL_GOLD)

        for (s in listOf(-1f, 1f)) {
            ctx.drawMesh(ctx.columnMesh, s * 2.1f, 1.45f, -2.0f, 0.34f, 3.0f, 0.34f, r = 0.28f, g = 0.26f, b = 0.42f, mat = MaterialPreset.MARBLE)
            ctx.drawMesh(ctx.diamondMesh, s * 2.1f, 3.15f + sin(t * 2.5f + s) * 0.08f, -2.0f, 0.22f, 0.36f, 0.22f, rotY = t * 55f, r = school.r, g = school.g, b = school.b, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }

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
        HumanAvatar3D.drawCompanionPet(
            ctx = ctx,
            playerX = 0f,
            playerZ = 0f,
            playerYaw = spinYaw,
            petId = state.previewPetId,
            t = t,
            dyeColor = state.previewAppearance.petDyeColor
        )
        state.projectedNameplates = emptyList()
    }

    private fun renderWorldExploration(t: Float, dt: Float) {
        val zone = state.zone
        val content = WorldData.getZoneContent(zone)
        val sky = zone.skyBottom

        GLES20.glClearColor(sky.first, sky.second, sky.third, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)
        ctx.disablePlayerCutout()
        ctx.setFrameTime(t)

        val camRadYaw = Math.toRadians(state.cameraYaw.toDouble())
        val camRadPitch = Math.toRadians(state.cameraPitch.toDouble())
        val desiredDist = if (zone.isPrivateEstate) 7.4f else 8.2f
        val dirX = sin(camRadYaw).toFloat()
        val dirZ = cos(camRadYaw).toFloat()
        val cosPitch = cos(camRadPitch).toFloat()
        val safeDist = WorldCollision.clampCameraDistance(
            zone = zone,
            content = content,
            targetX = state.playerX,
            targetZ = state.playerZ,
            camDirX = dirX,
            camDirZ = dirZ,
            cosPitch = cosPitch,
            desiredDist = desiredDist
        )
        val lerpRate = (1f - kotlin.math.exp(-dt * 10f)).coerceIn(0.08f, 1f)
        smoothedCamDist += (safeDist - smoothedCamDist) * lerpRate
        val dist = smoothedCamDist.coerceIn(2.4f, desiredDist)
        val horizDist = dist * cosPitch
        val camX = state.playerX + dirX * horizDist
        val camZ = state.playerZ + dirZ * horizDist
        val camY = (1.6f + (dist * sin(camRadPitch)).toFloat()).coerceAtLeast(1.8f)

        Matrix.setLookAtM(
            ctx.viewMatrix, 0,
            camX, camY, camZ,
            state.playerX, 1.25f, state.playerZ,
            0f, 1f, 0f
        )
        Matrix.multiplyMM(ctx.vpMatrix, 0, ctx.projMatrix, 0, ctx.viewMatrix, 0)

        val sunX = 0.45f; val sunY = 0.85f; val sunZ = 0.35f
        EnvironmentScenery3D.drawZoneSkyAndHorizon(ctx, zone, camX, camY, camZ, sunX, sunY, sunZ, t)

        GLES20.glUniform3f(ctx.uLightDirLoc, sunX, sunY, sunZ)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, sky.first, sky.second, sky.third)

        // 1. Natural Terrain / Estate Marble Floor
        if (zone.isPrivateEstate) {
            ctx.drawMesh(ctx.groundDiscMesh, 0f, -0.06f, 0f, 18f, 0.12f, 18f, r = zone.groundPrimary.first, g = zone.groundPrimary.second, b = zone.groundPrimary.third, mat = MaterialPreset.STONE)
            EstateAndScenery3D.drawPrivateEstateFloor(ctx, state.equippedCastleId)
        } else {
            EnvironmentScenery3D.drawOutdoorGround(ctx, zone)
        }

        val framePlates = mutableListOf<ProjectedNameplate>()

        // 2. Portals, Wisps, NPCs, Enemies, Quest Beacon, and Local Wizard + Companion Pet
        for (portal in content.portals) {
            ctx.drawMesh(ctx.torusMesh, portal.x, 0.08f, portal.z, 2.15f, 0.45f, 2.15f, rotY = t * 50f, r = 0.25f, g = 0.88f, b = 1f, emissive = 0.72f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawMesh(ctx.diamondMesh, portal.x, 2.7f + sin(t * 2.5f) * 0.12f, portal.z, 0.35f, 0.55f, 0.35f, rotY = t * 90f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }

        val nowMs = System.currentTimeMillis()
        for (wisp in content.wisps) {
            if (!state.isWispCollected(wisp.id, nowMs)) {
                val bob = sin(t * 3.5f + wisp.x) * 0.15f
                val wr = if (wisp.isHealth) 0.96f else 0.25f
                val wg = if (wisp.isHealth) 0.24f else 0.65f
                val wb = if (wisp.isHealth) 0.35f else 1.0f
                ctx.drawMesh(ctx.sphereMesh, wisp.x, 0.9f + bob, wisp.z, 0.26f, 0.26f, 0.26f, r = wr, g = wg, b = wb, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
                ctx.drawMesh(ctx.torusMesh, wisp.x, 0.9f + bob, wisp.z, 0.44f, 0.44f, 0.44f, rotY = t * 110f, rotX = 35f, r = wr, g = wg, b = wb, emissive = 0.75f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }

        for (npc in content.npcs) {
            val facePlayer = Math.toDegrees(atan2((state.playerX - npc.x).toDouble(), (state.playerZ - npc.z).toDouble())).toFloat()
            ctx.drawMesh(ctx.ringMesh, npc.x, 0.05f, npc.z, 1.3f, 0.45f, 1.3f, r = 0.98f, g = 0.82f, b = 0.26f, emissive = 0.48f, mat = MaterialPreset.METAL_GOLD)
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
                equippedRobeId = "robe_prof",
                isNpc = true,
                npcRoleHint = npc.role,
                npcId = npc.id
            )
            ctx.drawMesh(ctx.diamondMesh, npc.x, 2.52f + sin(t * 3f) * 0.08f, npc.z, 0.16f, 0.26f, 0.16f, rotY = t * 80f, r = 0.98f, g = 0.84f, b = 0.24f, emissive = 0.9f, mat = MaterialPreset.MAGIC_CRYSTAL)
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

            ctx.drawMesh(ctx.ringMesh, spawn.x, 0.04f, spawn.z, 2.4f, 0.40f, 2.4f, rotY = -t * 30f, r = spawn.enemy.school.r, g = spawn.enemy.school.g, b = spawn.enemy.school.b, emissive = 0.55f, mat = MaterialPreset.MAGIC_CRYSTAL)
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
            ctx.drawMesh(ctx.ringMesh, bx, 0.08f, bz, 2.6f * pulse, 0.45f, 2.6f * pulse, rotY = -t * 75f, r = 1.0f, g = 0.84f, b = 0.24f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            ctx.drawMesh(ctx.diamondMesh, bx, 3.0f + sin(t * 3.5f) * 0.2f, bz, 0.28f, 0.48f, 0.28f, rotY = t * 120f, r = 1.0f, g = 0.92f, b = 0.40f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }

        val idleBob = sin(t * 2.6f) * 0.02f
        val worldActionProg = if (state.worldActionDuration > 0f) {
            (state.worldActionTimer / state.worldActionDuration).coerceIn(0f, 1f)
        } else 0f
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
            equippedWandId = state.equippedWandId,
            worldActionType = state.worldActionType,
            worldActionProgress = worldActionProg,
            isSeated = state.isSeatedOnThrone
        )
        val petCheer = if (state.worldActionType == WorldActionAnim.VICTORY_CHEER) worldActionProg else 0f
        HumanAvatar3D.drawCompanionPet(
            ctx = ctx,
            playerX = state.playerX,
            playerZ = state.playerZ,
            playerYaw = state.playerYaw,
            petId = state.equippedPetId,
            t = t,
            castReact = petCheer,
            petXOverride = state.petX,
            petZOverride = state.petZ,
            petYawOverride = state.petYaw,
            dyeColor = state.playerAppearance.petDyeColor
        )
        for (rp in state.remotePlayers) {
            val rpBob = sin(t * 2.5f + rp.renderX) * 0.02f
            ctx.drawMesh(
                ctx.ringMesh,
                rp.renderX, 0.04f, rp.renderZ,
                1.20f, 0.35f, 1.20f,
                rotY = t * 24f,
                r = rp.school.r, g = rp.school.g, b = rp.school.b,
                emissive = 0.45f,
                mat = MaterialPreset.MAGIC_CRYSTAL
            )
            HumanAvatar3D.drawHumanWizard(
                ctx = ctx,
                x = rp.renderX,
                z = rp.renderZ,
                yaw = rp.renderYaw,
                walkPhase = rp.walkCycle,
                walkBlend = rp.walkSpeedNorm,
                idleBob = rpBob,
                school = rp.school,
                appearance = rp.appearance,
                scale = 1.0f,
                timeSec = t,
                equippedHatId = rp.equippedHatId,
                equippedRobeId = rp.equippedRobeId,
                equippedWandId = rp.equippedWandId
            )
            HumanAvatar3D.drawCompanionPet(
                ctx = ctx,
                playerX = rp.renderX,
                playerZ = rp.renderZ,
                playerYaw = rp.renderYaw,
                petId = rp.equippedPetId,
                t = t,
                petXOverride = rp.petX,
                petZOverride = rp.petZ,
                petYawOverride = rp.petYaw,
                dyeColor = rp.appearance.petDyeColor
            )
            val dSq = (rp.renderX - state.playerX) * (rp.renderX - state.playerX) + (rp.renderZ - state.playerZ) * (rp.renderZ - state.playerZ)
            if (dSq <= 26f * 26f) {
                projectToScreen(rp.renderX, 2.38f, rp.renderZ)?.let { (sx, sy) ->
                    framePlates.add(
                        ProjectedNameplate(
                            id = "remote_${rp.userId}",
                            label = rp.wizardName,
                            subLabel = "Lv.${rp.level} ${rp.school.displayName}",
                            screenX = sx,
                            screenY = sy,
                            school = rp.school,
                            isBoss = false,
                            kind = NameplateKind.TEAMMATE
                        )
                    )
                }
            }
        }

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

        // 3. Smooth radial see-through cutout around the player for structures/trees/buildings in front of camera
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
            EstateAndScenery3D.drawPrivateEstateProps(
                ctx = ctx,
                castleId = state.equippedCastleId,
                placedFurnitureIds = state.placedFurnitureIds,
                t = t,
                dousedBrazierSlots = state.dousedBrazierSlots,
                buffPulse = state.estateBuffTimer
            )
        } else {
            EnvironmentScenery3D.drawOutdoorProps(ctx, zone, t)
        }

        // Architectural Fantasy Buildings
        for (b in content.buildings) {
            EnvironmentScenery3D.drawDetailedBuilding(ctx, b, zone, t)
        }

        // 4. Translucent Portal Pillars & Quest Beacon Beam
        GLES20.glDepthMask(false)
        for (portal in content.portals) {
            ctx.drawMesh(ctx.cylinderMesh, portal.x, 1.5f, portal.z, 0.22f, 3.0f, 0.22f, r = 0.35f, g = 0.75f, b = 1f, a = 0.42f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        if (state.questBeaconActive) {
            ctx.drawMesh(ctx.cylinderMesh, state.questBeaconX, 3.8f, state.questBeaconZ, 0.14f, 7.6f, 0.14f, r = 1.0f, g = 0.88f, b = 0.35f, a = 0.42f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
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
        val bgR = 0.06f + es.r * 0.10f
        val bgG = 0.05f + es.g * 0.10f
        val bgB = 0.14f + es.b * 0.14f
        GLES20.glClearColor(bgR, bgG, bgB, 1f)
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT or GLES20.GL_DEPTH_BUFFER_BIT)
        GLES20.glUseProgram(ctx.programId)
        ctx.disablePlayerCutout()
        ctx.setFrameTime(t)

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

        ctx.drawSkyDome(
            camX = camX, camY = camY, camZ = camZ,
            topColor = Triple(0.03f, 0.02f, 0.12f),
            bottomColor = Triple(bgR, bgG, bgB),
            sunDirX = -0.55f, sunDirY = 0.55f, sunDirZ = -0.50f,
            starIntensity = 0.90f,
            timeSec = t
        )

        GLES20.glUniform3f(ctx.uLightDirLoc, 0.45f, 0.88f, 0.35f)
        GLES20.glUniform3f(ctx.uCameraPosLoc, camX, camY, camZ)
        GLES20.glUniform3f(ctx.uFogColorLoc, bgR, bgG, bgB)

        // Arcane Colosseum Distant Horizon & Multi-Tiered Carved Stone Duel Dais
        if (ctx.horizonDetail >= 1) {
            ctx.drawMesh(ctx.mountainRingMesh, 0f, -1.5f, 0f, 52f, 12f, 52f, r = bgR * 0.9f, g = bgG * 0.9f, b = bgB * 0.9f, mat = MaterialPreset.STONE)
        }
        ctx.drawMesh(ctx.groundDiscMesh, 0f, -0.18f, 0f, 9.6f, 0.18f, 9.6f, r = 0.14f, g = 0.13f, b = 0.24f, mat = MaterialPreset.STONE)
        ctx.drawMesh(ctx.groundDiscMesh, 0f, -0.05f, 0f, 7.8f, 0.14f, 7.8f, r = 0.20f, g = 0.18f, b = 0.32f, mat = MaterialPreset.MARBLE, secR = 0.12f, secG = 0.11f, secB = 0.22f)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.035f, 0f, 6.4f, 0.45f, 6.4f, rotY = t * 14f, r = es.r, g = es.g, b = es.b, emissive = 0.58f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawMesh(ctx.ringMesh, 0f, 0.045f, 0f, 3.9f, 0.45f, 3.9f, rotY = -t * 20f, r = 0.96f, g = 0.78f, b = 0.26f, emissive = 0.42f, mat = MaterialPreset.METAL_GOLD)

        // Semicircle of Colosseum Pillars & Floating Braziers along the far (-X) and side rims so camera (+X) stays 100% clear
        for (i in 0..4) {
            val ang = Math.toRadians(115.0 + i * 32.5).toFloat()
            val px = cos(ang) * 9.0f
            val pz = sin(ang) * 9.0f
            ctx.drawMesh(ctx.columnMesh, px, 2.4f, pz, 0.52f, 4.8f, 0.52f, r = 0.22f, g = 0.20f, b = 0.34f, mat = MaterialPreset.MARBLE)
            ctx.drawMesh(ctx.torusMesh, px, 4.95f, pz, 0.65f, 0.45f, 0.65f, r = 0.96f, g = 0.78f, b = 0.24f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.diamondMesh, px, 5.45f + sin(t * 4f + i) * 0.08f, pz, 0.30f, 0.48f, 0.30f, rotY = t * 65f + i, r = es.r, g = es.g, b = es.b, emissive = 0.90f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }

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
        val oppWizards = if (state.duelIsPvp) state.duelOpposingWizards else emptyList()
        val isPvpRender = state.duelIsPvp && oppWizards.isNotEmpty()
        val enemyCount = if (isPvpRender) oppWizards.size else enemyList.size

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
            val foundIdx = if (isPvpRender) {
                oppWizards.indexOfFirst { it.slotIndex == slotIndex }
            } else {
                enemyList.indexOfFirst { it.slotIndex == slotIndex }
            }
            return if (foundIdx >= 0) enemyCoord(foundIdx) else enemyCoord(0)
        }

        val casterPose = if (p >= 0f && p < 0.36f) sin((p / 0.36f) * PI).toFloat() else 0f
        val targetIsDamaged = !state.duelAnimFizzled && !state.duelAnimIsHeal &&
            state.duelAnimKind in listOf(SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN, SpellKind.TRAP, SpellKind.WEAKNESS)
        val victimRecoil = if (p in 0.62f..0.94f && targetIsDamaged) sin(((p - 0.62f) / 0.32f) * PI).toFloat() else 0f

        val duelPlates = mutableListOf<ProjectedNameplate>()

        val duelActionProg = if (state.worldActionDuration > 0f) {
            (state.worldActionTimer / state.worldActionDuration).coerceIn(0f, 1f)
        } else 0f

        wizards.forEachIndexed { idx, wiz ->
            val (wx, wz) = wizardCoord(idx)
            val wyaw = 180f - wx * 9f
            ctx.drawMesh(
                ctx.ringMesh,
                wx, 0.06f, wz,
                1.25f, 0.45f, 1.25f,
                rotY = t * (40f + idx * 8f),
                r = wiz.school.r, g = wiz.school.g, b = wiz.school.b,
                emissive = if (wiz.isAlive) 0.75f else 0.25f,
                mat = MaterialPreset.MAGIC_CRYSTAL
            )
            val isCasting = state.duelAnimActive && state.duelAnimFromPlayer && wiz.slotIndex == state.duelAnimCasterSlot
            val isWizardCasting = isCasting && !state.duelAnimFromPet
            val isPetCasting = isCasting && state.duelAnimFromPet
            val isHit = state.duelAnimActive && !state.duelAnimFromPlayer &&
                (state.duelAnimKind == SpellKind.AOE_DAMAGE || wiz.slotIndex == state.duelAnimTargetSlot)
            HumanAvatar3D.drawHumanWizard(
                ctx = ctx,
                x = wx,
                z = wz,
                yaw = wyaw,
                walkPhase = 0f,
                walkBlend = 0f,
                idleBob = if (wiz.isAlive) sin(t * 2.5f + idx * 0.7f) * 0.02f else -0.02f,
                school = wiz.school,
                appearance = wiz.appearance,
                scale = if (wiz.isAlive) 1.0f else 0.90f,
                timeSec = t,
                castPose = if (isWizardCasting) casterPose else 0f,
                hitRecoil = if (isHit) victimRecoil else 0f,
                equippedHatId = wiz.equippedHatId,
                equippedRobeId = wiz.equippedRobeId,
                equippedWandId = wiz.equippedWandId,
                castKind = if (isWizardCasting) state.duelAnimKind else SpellKind.DAMAGE,
                castFizzled = isWizardCasting && state.duelAnimFizzled,
                isAlive = wiz.isAlive,
                worldActionType = when {
                    isPetCasting -> WorldActionAnim.GREET_NPC
                    idx == 0 -> state.worldActionType
                    else -> WorldActionAnim.NONE
                },
                worldActionProgress = if (isPetCasting) casterPose else if (idx == 0) duelActionProg else 0f
            )
            HumanAvatar3D.drawCompanionPet(
                ctx = ctx,
                playerX = wx,
                playerZ = wz,
                playerYaw = wyaw,
                petId = wiz.equippedPetId,
                t = t,
                castReact = if (isCasting && !state.duelAnimFizzled) casterPose else 0f,
                isAlive = wiz.isAlive,
                isPetCasting = isPetCasting && !state.duelAnimFizzled,
                dyeColor = wiz.appearance.petDyeColor
            )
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

        if (isPvpRender) {
            oppWizards.forEachIndexed { idx, opp ->
                val (ex, ez) = enemyCoord(idx)
                val eyaw = -ex * 9f
                ctx.drawMesh(
                    ctx.ringMesh,
                    ex, 0.06f, ez,
                    1.32f, 0.45f, 1.32f,
                    rotY = -t * (38f + idx * 7f),
                    r = opp.school.r, g = opp.school.g, b = opp.school.b,
                    emissive = if (opp.isAlive) 0.78f else 0.22f,
                    mat = MaterialPreset.MAGIC_CRYSTAL
                )
                val isOppCasting = state.duelAnimActive && !state.duelAnimFromPlayer && opp.slotIndex == state.duelAnimCasterSlot
                val isOppWizCasting = isOppCasting && !state.duelAnimFromPet
                val isOppPetCasting = isOppCasting && state.duelAnimFromPet
                val isOppHit = state.duelAnimActive && state.duelAnimFromPlayer &&
                    (state.duelAnimKind == SpellKind.AOE_DAMAGE || opp.slotIndex == state.duelAnimTargetSlot)
                HumanAvatar3D.drawHumanWizard(
                    ctx = ctx,
                    x = ex,
                    z = ez,
                    yaw = eyaw,
                    walkPhase = 0f,
                    walkBlend = 0f,
                    idleBob = if (opp.isAlive) sin(t * 2.5f + idx * 0.9f) * 0.02f else -0.02f,
                    school = opp.school,
                    appearance = opp.appearance,
                    scale = if (opp.isAlive) 1.0f else 0.90f,
                    timeSec = t,
                    castPose = if (isOppWizCasting) casterPose else 0f,
                    hitRecoil = if (isOppHit) victimRecoil else 0f,
                    equippedHatId = opp.equippedHatId,
                    equippedRobeId = opp.equippedRobeId,
                    equippedWandId = opp.equippedWandId,
                    castKind = if (isOppWizCasting) state.duelAnimKind else SpellKind.DAMAGE,
                    castFizzled = isOppWizCasting && state.duelAnimFizzled,
                    isAlive = opp.isAlive,
                    worldActionType = if (isOppPetCasting) WorldActionAnim.GREET_NPC else WorldActionAnim.NONE,
                    worldActionProgress = if (isOppPetCasting) casterPose else 0f
                )
                HumanAvatar3D.drawCompanionPet(
                    ctx = ctx,
                    playerX = ex,
                    playerZ = ez,
                    playerYaw = eyaw,
                    petId = opp.equippedPetId,
                    t = t,
                    castReact = if (isOppCasting && !state.duelAnimFizzled) casterPose else 0f,
                    isAlive = opp.isAlive,
                    isPetCasting = isOppPetCasting && !state.duelAnimFizzled,
                    dyeColor = opp.appearance.petDyeColor
                )
                if (opp.isAlive) {
                    projectToScreen(ex, 2.38f, ez)?.let { (sx, sy) ->
                        duelPlates.add(
                            ProjectedNameplate(
                                id = "duel_opp_${opp.slotIndex}",
                                label = opp.wizardName,
                                subLabel = "${opp.school.displayName} • Rival",
                                screenX = sx,
                                screenY = sy,
                                school = opp.school,
                                isBoss = false,
                                kind = NameplateKind.ENEMY
                            )
                        )
                    }
                }
            }
        } else {
            enemyList.forEachIndexed { idx, en ->
                val (ex, ez) = enemyCoord(idx)
                val eyaw = -ex * 9f
                val ringScale = if (en.isBoss) 1.75f else 1.35f
                ctx.drawMesh(
                    ctx.ringMesh,
                    ex, 0.06f, ez,
                    ringScale, 0.45f, ringScale,
                    rotY = -t * (38f + idx * 7f),
                    r = en.school.r, g = en.school.g, b = en.school.b,
                    emissive = if (en.isAlive) 0.75f else 0.22f,
                    mat = MaterialPreset.MAGIC_CRYSTAL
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
                    scale = baseScale,
                    castPose = if (isEnemyCasting) casterPose else 0f,
                    hitRecoil = if (isEnemyHit) victimRecoil else 0f,
                    castKind = if (isEnemyCasting) state.duelAnimKind else SpellKind.DAMAGE,
                    castFizzled = isEnemyCasting && state.duelAnimFizzled,
                    isAlive = en.isAlive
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
        }
        state.projectedNameplates = duelPlates

        if (state.duelAnimActive && p >= 0f) {
            val (cWizX, cWizZ) = coordForSlot(state.duelAnimCasterSlot)
            val (tWizX, tWizZ) = coordForSlot(state.duelAnimTargetSlot)
            val (cEnX, cEnZ) = enemyCoordForSlot(state.duelAnimCasterSlot)
            val (tEnX, tEnZ) = enemyCoordForSlot(state.duelAnimTargetSlot)
            val casterPos = if (state.duelAnimFromPlayer) {
                if (state.duelAnimFromPet) {
                    HumanAvatar3D.companionPetWorldPos(cWizX, cWizZ, 180f - cWizX * 9f)
                } else {
                    cWizX to cWizZ
                }
            } else {
                if (isPvpRender && state.duelAnimFromPet) {
                    HumanAvatar3D.companionPetWorldPos(cEnX, cEnZ, -cEnX * 9f)
                } else {
                    cEnX to cEnZ
                }
            }
            val oppPos = if (state.duelAnimFromPlayer) {
                if (state.duelAnimKind == SpellKind.AOE_DAMAGE && enemyCount > 1) 0f to -3.28f else tEnX to tEnZ
            } else {
                tWizX to tWizZ
            }
            val selfTargetPos = if (state.duelAnimFromPlayer) tWizX to tWizZ else tEnX to tEnZ
            val targetPos = if (state.duelAnimKind in listOf(SpellKind.HEAL, SpellKind.HOT, SpellKind.BLADE, SpellKind.SHIELD)) {
                selfTargetPos
            } else {
                oppPos
            }
            val targetCoords: List<Pair<Float, Float>> = when {
                state.duelAnimKind in listOf(SpellKind.HEAL, SpellKind.HOT, SpellKind.BLADE, SpellKind.SHIELD) ->
                    listOf(selfTargetPos)
                state.duelAnimFromPlayer && state.duelAnimKind == SpellKind.AOE_DAMAGE ->
                    if (isPvpRender) {
                        oppWizards.mapIndexedNotNull { idx, opp -> if (opp.isAlive) enemyCoord(idx) else null }
                            .ifEmpty { listOf(targetPos) }
                    } else {
                        enemyList.mapIndexedNotNull { idx, en -> if (en.isAlive) enemyCoord(idx) else null }
                            .ifEmpty { listOf(targetPos) }
                    }
                !state.duelAnimFromPlayer && state.duelAnimKind == SpellKind.AOE_DAMAGE ->
                    wizards.mapIndexedNotNull { idx, wiz -> if (wiz.isAlive) wizardCoord(idx) else null }
                        .ifEmpty { listOf(targetPos) }
                else -> listOf(targetPos)
            }
            SpellAnimations3D.drawDuelSpellVfx(
                ctx = ctx,
                state = state,
                t = t,
                p = p,
                casterX = casterPos.first,
                casterZ = casterPos.second,
                targetX = targetPos.first,
                targetZ = targetPos.second,
                targetCoords = targetCoords
            )
        }
    }
}
