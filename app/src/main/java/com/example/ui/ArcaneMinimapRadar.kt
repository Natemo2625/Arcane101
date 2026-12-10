package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.FurnitureShape
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.WorldData
import com.example.ui.theme.AstralGold
import com.example.ui.theme.HealthCrimson
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import com.example.world3d.EstateAndScenery3D
import com.example.world3d.WorldGameState
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun ArcaneMiniRadar(
    worldState: WorldGameState,
    modifier: Modifier = Modifier
) {
    var px by remember { mutableFloatStateOf(worldState.playerX) }
    var pz by remember { mutableFloatStateOf(worldState.playerZ) }
    var camYaw by remember { mutableFloatStateOf(worldState.cameraYaw) }
    var zone by remember { mutableStateOf(worldState.zone) }
    var questActive by remember { mutableStateOf(worldState.questBeaconActive) }
    var questX by remember { mutableFloatStateOf(worldState.questBeaconX) }
    var questZ by remember { mutableFloatStateOf(worldState.questBeaconZ) }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    LaunchedEffect(worldState) {
        while (true) {
            px = worldState.playerX
            pz = worldState.playerZ
            camYaw = worldState.cameraYaw
            zone = worldState.zone
            questActive = worldState.questBeaconActive
            questX = worldState.questBeaconX
            questZ = worldState.questBeaconZ
            nowMs = System.currentTimeMillis()
            delay(65L)
        }
    }

    val content = remember(zone) { WorldData.getZoneContent(zone) }
    val bgColor = MaterialTheme.colorScheme.background
    val placedFurniture = worldState.placedFurnitureIds

    Surface(
        shape = CircleShape,
        color = bgColor.copy(alpha = 0.84f),
        border = BorderStroke(1.5.dp, AstralGold.copy(alpha = 0.78f)),
        modifier = modifier
            .size(88.dp)
            .testTag("world_minimap_radar")
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radarR = (size.minDimension / 2f - 6f).coerceAtLeast(10f)
                val maxWorldRange = if (zone.isPrivateEstate) 14f else 30f

                // Concentric radar range rings
                drawCircle(
                    color = AstralGold.copy(alpha = 0.18f),
                    radius = radarR * 0.52f,
                    center = center,
                    style = Stroke(width = 1.5f)
                )
                drawCircle(
                    color = AstralGold.copy(alpha = 0.34f),
                    radius = radarR,
                    center = center,
                    style = Stroke(width = 2f)
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(center.x - radarR, center.y),
                    end = Offset(center.x + radarR, center.y),
                    strokeWidth = 1f
                )
                drawLine(
                    color = Color.White.copy(alpha = 0.12f),
                    start = Offset(center.x, center.y - radarR),
                    end = Offset(center.x, center.y + radarR),
                    strokeWidth = 1f
                )

                val rad = Math.toRadians(camYaw.toDouble())
                val fwdX = -sin(rad).toFloat()
                val fwdZ = -cos(rad).toFloat()
                val rightX = cos(rad).toFloat()
                val rightZ = -sin(rad).toFloat()

                fun projectOffset(wx: Float, wz: Float): Offset {
                    val dx = wx - px
                    val dz = wz - pz
                    val dr = dx * rightX + dz * rightZ
                    val df = dx * fwdX + dz * fwdZ
                    val d = hypot(dr, df)
                    val scale = (d / maxWorldRange).coerceAtMost(1f)
                    val normR = if (d > 0.001f) dr / d else 0f
                    val normF = if (d > 0.001f) df / d else 0f
                    return Offset(
                        x = center.x + normR * scale * (radarR - 3f),
                        y = center.y - normF * scale * (radarR - 3f)
                    )
                }

                // Estate placed furniture dots
                if (zone.isPrivateEstate) {
                    val slots = EstateAndScenery3D.estateSlots
                    for ((idx, furnId) in placedFurniture.take(slots.size).withIndex()) {
                        val furn = SpellCatalog.getFurniture(furnId)
                        if (furn.shape == FurnitureShape.RUG) continue
                        val (fx, fz) = slots[idx]
                        drawCircle(
                            color = LifeEmerald.copy(alpha = 0.72f),
                            radius = 2.6f,
                            center = projectOffset(fx, fz)
                        )
                    }
                }

                // Uncollected wisps
                for (wisp in content.wisps) {
                    if (!worldState.isWispCollected(wisp.id, nowMs)) {
                        drawCircle(
                            color = if (wisp.isHealth) HealthCrimson.copy(alpha = 0.85f) else ManaCyan.copy(alpha = 0.85f),
                            radius = 2.4f,
                            center = projectOffset(wisp.x, wisp.z)
                        )
                    }
                }

                // Portals (Cyan rings)
                for (portal in content.portals) {
                    val p = projectOffset(portal.x, portal.z)
                    drawCircle(color = ManaCyan, radius = 4.6f, center = p, style = Stroke(width = 2.2f))
                    drawCircle(color = ManaCyan.copy(alpha = 0.45f), radius = 2.4f, center = p)
                }

                // Enemies (Crimson blips)
                for (enemy in content.enemies) {
                    drawCircle(
                        color = HealthCrimson,
                        radius = if (enemy.enemy.isBoss) 4.4f else 3.2f,
                        center = projectOffset(enemy.x, enemy.z)
                    )
                }

                // NPCs (Emerald / Gold diamond blips)
                for (npc in content.npcs) {
                    val nPos = projectOffset(npc.x, npc.z)
                    drawCircle(color = LifeEmerald, radius = 3.8f, center = nPos)
                    drawCircle(color = Color.White.copy(alpha = 0.75f), radius = 1.4f, center = nPos)
                }

                // Nearby Online Players (Bright Cyan + White halo)
                for (rp in worldState.remotePlayers) {
                    val rPos = projectOffset(rp.renderX, rp.renderZ)
                    drawCircle(color = ManaCyan, radius = 4.2f, center = rPos)
                    drawCircle(color = Color.White, radius = 1.8f, center = rPos)
                }

                // Quest beacon (Glowing Gold target reticle)
                if (questActive) {
                    val qPos = projectOffset(questX, questZ)
                    drawCircle(color = AstralGold, radius = 5.4f, center = qPos, style = Stroke(width = 2f))
                    drawCircle(color = AstralGold, radius = 2.8f, center = qPos)
                }

                // Player arrow at radar center pointing forward along camera yaw
                val arrow = Path().apply {
                    moveTo(center.x, center.y - 5.5f)
                    lineTo(center.x - 4f, center.y + 3.5f)
                    lineTo(center.x, center.y + 1.5f)
                    lineTo(center.x + 4f, center.y + 3.5f)
                    close()
                }
                drawPath(path = arrow, color = Color.White)
            }

            Text(
                text = if (zone == SpiralZone.WIZARD_DORM) "ESTATE" else "RADAR",
                style = MaterialTheme.typography.labelSmall,
                color = AstralGold.copy(alpha = 0.9f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
            )
        }
    }
}
