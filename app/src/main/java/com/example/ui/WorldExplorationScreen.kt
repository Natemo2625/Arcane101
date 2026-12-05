package com.example.ui

import android.opengl.GLSurfaceView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.EnemyTemplate
import com.example.model.GearItem
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.WizardSave
import com.example.model.WorldData
import com.example.model.WorldNpc
import com.example.ui.theme.HealthCrimson
import com.example.ui.theme.ManaCyan
import com.example.world3d.NearbyInteraction
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldGameState
import kotlinx.coroutines.delay
import kotlin.math.hypot

@Composable
fun WorldExplorationScreen(
    wizard: WizardSave,
    worldState: WorldGameState,
    onCollectWisp: (Boolean) -> Unit,
    onZoneChanged: (SpiralZone) -> Unit,
    onStartDuel: (EnemyTemplate) -> Unit,
    onBuyGear: (GearItem) -> Unit,
    onRestAtCommons: () -> Unit,
    onOpenSpellbook: () -> Unit,
    onOpenSocialHub: () -> Unit,
    onSignOut: () -> Unit
) {
    var currentZone by remember { mutableStateOf(worldState.zone) }
    var nearby by remember { mutableStateOf<NearbyInteraction?>(null) }
    var activeNpc by remember { mutableStateOf<WorldNpc?>(null) }
    var showBazaarShop by remember { mutableStateOf(false) }
    var showSpiralDoor by remember { mutableStateOf(false) }

    // 60Hz game movement & collision loop
    LaunchedEffect(Unit) {
        var lastTime = System.nanoTime()
        while (true) {
            val now = System.nanoTime()
            val dt = (now - lastTime) / 1_000_000_000f
            lastTime = now
            if (!worldState.duelMode) {
                val interaction = worldState.stepSimulation(dt) { wisp ->
                    onCollectWisp(wisp.isHealth)
                }
                nearby = interaction
            }
            delay(16L)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // 3D OpenGL ES World View + Touch Camera Orbit
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        worldState.cameraYaw = (worldState.cameraYaw - dragAmount.x * 0.35f) % 360f
                        worldState.cameraPitch = (worldState.cameraPitch + dragAmount.y * 0.2f).coerceIn(14f, 48f)
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    GLSurfaceView(ctx).apply {
                        setEGLContextClientVersion(2)
                        setRenderer(SpiralWorldRenderer(worldState))
                        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top Floating RPG Status HUD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // Wizard Portrait + HP/Mana Globes
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, wizard.magicSchool.accentColor.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(wizard.magicSchool.primaryColor),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${wizard.level}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = wizard.wizardName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${wizard.magicSchool.displayName} • ${wizard.gold} Gold",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // HP Bar
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "Health",
                                tint = HealthCrimson,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            LinearProgressIndicator(
                                progress = { (wizard.currentHp.toFloat() / wizard.maxHp.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                color = HealthCrimson,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${wizard.currentHp}/${wizard.maxHp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        // Mana Bar
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.WaterDrop,
                                contentDescription = "Mana",
                                tint = ManaCyan,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            LinearProgressIndicator(
                                progress = { (wizard.currentMana.toFloat() / wizard.maxMana.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                color = ManaCyan,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .width(120.dp)
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "${wizard.currentMana}/${wizard.maxMana}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

                // Zone Pill + Sign Out
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .clickable { showSpiralDoor = true }
                                .testTag("spiral_door_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Explore,
                                    contentDescription = "Astral Gate",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = currentZone.displayName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                        }

                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                        ) {
                            IconButton(
                                onClick = onSignOut,
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("sign_out_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Sign out",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    // Quick Action Strip: Rest & Shop
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (currentZone == SpiralZone.WIZARD_COMMONS) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .clickable { onRestAtCommons() }
                                    .testTag("rest_fountain_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalHospital,
                                        contentDescription = "Restore HP and Mana",
                                        tint = ManaCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Heal", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier
                                .clickable { showBazaarShop = true }
                                .testTag("gear_shop_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = "Gear Shop",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Shop", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Controls Layer: Contextual Interact Pill + Virtual Thumbstick + Bottom Navigation
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
        ) {
            // Contextual Nearby Prompt
            val currentNearby = nearby
            if (currentNearby != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = {
                            when (currentNearby) {
                                is NearbyInteraction.TalkNpc -> activeNpc = currentNearby.npc
                                is NearbyInteraction.EnterDuel -> onStartDuel(currentNearby.spawn.enemy)
                                is NearbyInteraction.TravelPortal -> {
                                    worldState.teleportToZone(
                                        currentNearby.portal.targetZone,
                                        currentNearby.portal.spawnX,
                                        currentNearby.portal.spawnZ
                                    )
                                    currentZone = currentNearby.portal.targetZone
                                    onZoneChanged(currentZone)
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (currentNearby) {
                                is NearbyInteraction.EnterDuel -> HealthCrimson
                                is NearbyInteraction.TravelPortal -> ManaCyan
                                is NearbyInteraction.TalkNpc -> MaterialTheme.colorScheme.primary
                            },
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("context_interact_button")
                    ) {
                        val label = when (currentNearby) {
                            is NearbyInteraction.TalkNpc -> "Talk to ${currentNearby.npc.name}"
                            is NearbyInteraction.EnterDuel -> "Enter Duel: ${currentNearby.spawn.enemy.name} (Rank ${currentNearby.spawn.enemy.rank})"
                            is NearbyInteraction.TravelPortal -> "Astral Portal -> ${currentNearby.portal.targetZone.displayName}"
                        }
                        Icon(
                            imageVector = when (currentNearby) {
                                is NearbyInteraction.EnterDuel -> Icons.Filled.SportsKabaddi
                                is NearbyInteraction.TravelPortal -> Icons.Filled.Bolt
                                is NearbyInteraction.TalkNpc -> Icons.Filled.AutoStories
                            },
                            contentDescription = label,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Virtual Thumbstick + Quick Duel Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                VirtualThumbstick(
                    onMove = { dx, dy ->
                        worldState.moveInputX = dx
                        worldState.moveInputY = dy
                    }
                )

                // Quick Duel shortcut for current zone's nearest enemy
                val zoneContent = remember(currentZone) { WorldData.getZoneContent(currentZone) }
                val firstEnemy = zoneContent.enemies.firstOrNull()
                if (firstEnemy != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                        border = BorderStroke(1.5.dp, HealthCrimson.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .clickable { onStartDuel(firstEnemy.enemy) }
                            .testTag("quick_duel_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SportsKabaddi,
                                contentDescription = "Quick Duel",
                                tint = HealthCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = "Duel ${firstEnemy.enemy.name}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${firstEnemy.enemy.maxHp} HP • ${firstEnemy.enemy.school.displayName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // Docked Bottom Navigation Bar
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.94f),
                windowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Filled.Explore, contentDescription = "3D World") },
                    label = { Text("Explore 3D") },
                    modifier = Modifier.testTag("nav_world")
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenSpellbook,
                    icon = { Icon(Icons.Filled.AutoStories, contentDescription = "Spellbook") },
                    label = { Text("Spellbook") },
                    modifier = Modifier.testTag("nav_spellbook")
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenSocialHub,
                    icon = { Icon(Icons.Filled.Groups, contentDescription = "Social Hub") },
                    label = { Text("Social Hub") },
                    modifier = Modifier.testTag("nav_social")
                )
            }
        }
    }

    // NPC Dialogue Dialog
    val npc = activeNpc
    if (npc != null) {
        AlertDialog(
            onDismissRequest = { activeNpc = null },
            title = {
                Text(
                    text = npc.name,
                    style = MaterialTheme.typography.headlineMedium,
                    color = npc.school.accentColor
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = npc.role,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = npc.dialogue,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            },
            confirmButton = {
                if (npc.opensShop) {
                    Button(onClick = {
                        activeNpc = null
                        showBazaarShop = true
                    }) {
                        Text("Open Gear Shop")
                    }
                } else if (npc.opensSocial) {
                    Button(onClick = {
                        activeNpc = null
                        onOpenSocialHub()
                    }) {
                        Text("Open Social Hub")
                    }
                } else {
                    Button(onClick = { activeNpc = null }) {
                        Text("Farewell")
                    }
                }
            },
            dismissButton = {
                if (npc.opensShop || npc.opensSocial) {
                    TextButton(onClick = { activeNpc = null }) { Text("Close") }
                }
            }
        )
    }

    // Astral Gate Zone Teleporter Dialog
    if (showSpiralDoor) {
        AlertDialog(
            onDismissRequest = { showSpiralDoor = false },
            title = { Text("Astral World Gate", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SpiralZone.entries.forEach { z ->
                        val isHere = z == currentZone
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isHere) MaterialTheme.colorScheme.primaryContainer
                                else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            border = BorderStroke(1.dp, if (isHere) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    worldState.teleportToZone(z, 0f, 2f)
                                    currentZone = z
                                    onZoneChanged(z)
                                    showSpiralDoor = false
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = z.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = z.subtitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpiralDoor = false }) { Text("Close") }
            }
        )
    }

    // Grand Exchange Gear & Pet Shop Dialog
    if (showBazaarShop) {
        AlertDialog(
            onDismissRequest = { showBazaarShop = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Exchange Gear & Pets", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${wizard.gold} Gold",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            text = {
                LazyColumn(
                    modifier = Modifier.height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(SpellCatalog.gearCatalog) { gear ->
                        val isEquipped = gear.id in listOf(
                            wizard.equippedHatId,
                            wizard.equippedRobeId,
                            wizard.equippedWandId,
                            wizard.equippedPetId
                        )
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(
                                1.dp,
                                if (isEquipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${gear.name} (${gear.slot.name})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = gear.school.accentColor
                                    )
                                    Text(
                                        text = gear.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                if (isEquipped) {
                                    Text(
                                        text = "Equipped",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                } else {
                                    OutlinedButton(
                                        onClick = { onBuyGear(gear) },
                                        enabled = wizard.gold >= gear.goldCost,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.MonetizationOn,
                                            contentDescription = "Gold cost",
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("${gear.goldCost}")
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBazaarShop = false }) { Text("Done") }
            }
        )
    }
}

@Composable
private fun VirtualThumbstick(
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val maxRadiusPx = 95f
    val ringColor = MaterialTheme.colorScheme.primary
    val bgColor = MaterialTheme.colorScheme.background

    Box(
        modifier = Modifier
            .size(124.dp)
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    },
                    onDragCancel = {
                        knobOffset = Offset.Zero
                        onMove(0f, 0f)
                    }
                ) { change, dragAmount ->
                    change.consume()
                    val candidate = knobOffset + dragAmount
                    val dist = hypot(candidate.x, candidate.y)
                    val clamped = if (dist > maxRadiusPx) {
                        Offset(candidate.x / dist * maxRadiusPx, candidate.y / dist * maxRadiusPx)
                    } else candidate
                    knobOffset = clamped
                    onMove(clamped.x / maxRadiusPx, clamped.y / maxRadiusPx)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(bgColor.copy(alpha = 0.55f), bgColor.copy(alpha = 0.85f))
                ),
                radius = size.minDimension / 2f - 4f,
                center = center
            )
            drawCircle(
                color = ringColor.copy(alpha = 0.65f),
                radius = size.minDimension / 2f - 4f,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            drawCircle(
                color = ringColor,
                radius = 26f,
                center = center + knobOffset
            )
        }
    }
}
