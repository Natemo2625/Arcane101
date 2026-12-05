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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.EnemyTemplate
import com.example.model.GearItem
import com.example.model.GearRarity
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.QuestDef
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.WizardAppearance
import com.example.model.WizardSave
import com.example.model.WorldData
import com.example.model.WorldNpc
import com.example.ui.theme.AstralGold
import com.example.ui.theme.HealthCrimson
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import com.example.viewmodel.WizardViewModel
import com.example.world3d.NearbyInteraction
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldGameState
import kotlinx.coroutines.delay
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

@Composable
fun WorldExplorationScreen(
    wizard: WizardSave,
    worldState: WorldGameState,
    trackedQuestId: String?,
    onSelectTrackedQuest: (String?) -> Unit,
    onUpdateAppearance: (WizardAppearance) -> Unit,
    onLearnSpell: (SpellDef) -> Unit,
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
    var showWardrobe by remember { mutableStateOf(false) }
    var showSpellTrainer by remember { mutableStateOf(false) }
    var trainerSchool by remember(wizard.magicSchool) { mutableStateOf(wizard.magicSchool) }
    var shopSlotFilter by remember { mutableStateOf<GearSlot?>(null) }
    var draftAppearance by remember(wizard.appearance) { mutableStateOf(wizard.appearance) }

    var questExpanded by remember { mutableStateOf(false) }
    var questDistanceMeters by remember { mutableFloatStateOf(0f) }
    var questArrowAngleDeg by remember { mutableFloatStateOf(0f) }
    var questDirectionStep by remember { mutableStateOf("") }

    val incompleteQuests = remember(wizard.completedQuestIds) {
        SpellCatalog.quests.filterNot { wizard.completedQuestIds.contains(it.id) }
    }
    val activeQuest: QuestDef? = remember(incompleteQuests, trackedQuestId) {
        incompleteQuests.firstOrNull { it.id == trackedQuestId } ?: incompleteQuests.firstOrNull()
    }
    val latestActiveQuest by rememberUpdatedState(activeQuest)

    // 60Hz game movement, collision & directional quest tracker loop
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
                currentZone = worldState.zone
            }

            // Update Quest Waypoint Beacon & Screen-Space Directional Arrow
            val q = latestActiveQuest
            if (q != null) {
                val content = WorldData.getZoneContent(worldState.zone)
                var targetX: Float? = null
                var targetZ: Float? = null
                var stepLabel = ""

                if (worldState.zone == q.targetZone) {
                    val nearestEnemy = content.enemies
                        .filter { it.enemy.id == q.requiredEnemyId }
                        .minByOrNull { hypot(it.x - worldState.playerX, it.z - worldState.playerZ) }
                    if (nearestEnemy != null) {
                        targetX = nearestEnemy.x
                        targetZ = nearestEnemy.z
                        stepLabel = "Approach ${nearestEnemy.enemy.name}"
                    }
                } else {
                    val targetPortal = WorldData.nextPortalToward(worldState.zone, q.targetZone)
                    if (targetPortal != null) {
                        targetX = targetPortal.x
                        targetZ = targetPortal.z
                        stepLabel = "Portal -> ${targetPortal.targetZone.displayName}"
                    }
                }

                if (targetX != null && targetZ != null) {
                    worldState.questBeaconActive = true
                    worldState.questBeaconX = targetX
                    worldState.questBeaconZ = targetZ

                    val dx = targetX - worldState.playerX
                    val dz = targetZ - worldState.playerZ
                    questDistanceMeters = hypot(dx, dz)

                    // Project world direction onto camera forward/right screen plane
                    val camRad = Math.toRadians(worldState.cameraYaw.toDouble())
                    val forwardX = -sin(camRad).toFloat()
                    val forwardZ = -cos(camRad).toFloat()
                    val rightX = cos(camRad).toFloat()
                    val rightZ = -sin(camRad).toFloat()

                    val dotForward = dx * forwardX + dz * forwardZ
                    val dotRight = dx * rightX + dz * rightZ
                    questArrowAngleDeg = Math.toDegrees(atan2(dotRight.toDouble(), dotForward.toDouble())).toFloat()
                    questDirectionStep = stepLabel
                } else {
                    worldState.questBeaconActive = false
                    questDirectionStep = q.objectiveText
                }
            } else {
                worldState.questBeaconActive = false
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

        // Top Floating RPG Status HUD + Directional Quest Tracker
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
                                    .size(48.dp)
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

                    // Quick Action Strip: Heal, Shop, Train, Look
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (currentZone == SpiralZone.WIZARD_COMMONS) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                                modifier = Modifier
                                    .heightIn(min = 40.dp)
                                    .clickable { onRestAtCommons() }
                                    .testTag("rest_fountain_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.LocalHospital,
                                        contentDescription = "Restore HP and Mana",
                                        tint = ManaCyan,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("Heal", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clickable { showBazaarShop = true }
                                .testTag("gear_shop_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ShoppingBag,
                                    contentDescription = "Gear Shop",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Shop", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clickable {
                                    trainerSchool = wizard.magicSchool
                                    showSpellTrainer = true
                                }
                                .testTag("spell_trainer_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoFixHigh,
                                    contentDescription = "Train Spells",
                                    tint = AstralGold,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Train", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clickable {
                                    draftAppearance = wizard.appearance
                                    showWardrobe = true
                                }
                                .testTag("customize_look_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Checkroom,
                                    contentDescription = "Customize Wizard Appearance",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Look", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // Directional Quest Tracker HUD Card
            QuestTrackerHudCard(
                activeQuest = activeQuest,
                incompleteQuests = incompleteQuests,
                currentZone = currentZone,
                directionStep = questDirectionStep,
                distanceMeters = questDistanceMeters,
                arrowAngleDeg = questArrowAngleDeg,
                expanded = questExpanded,
                onToggleExpanded = { questExpanded = !questExpanded },
                onSelectQuest = { qId -> onSelectTrackedQuest(qId) },
                onOpenAstralGate = { showSpiralDoor = true }
            )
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
                when {
                    npc.opensShop -> {
                        Button(onClick = {
                            activeNpc = null
                            showBazaarShop = true
                        }) { Text("Open Gear Shop") }
                    }
                    npc.opensSocial -> {
                        Button(onClick = {
                            activeNpc = null
                            onOpenSocialHub()
                        }) { Text("Open Social Hub") }
                    }
                    npc.opensSpellTrainer -> {
                        Button(onClick = {
                            trainerSchool = npc.school
                            activeNpc = null
                            showSpellTrainer = true
                        }) { Text("Train Spells") }
                    }
                    else -> {
                        Button(onClick = { activeNpc = null }) { Text("Farewell") }
                    }
                }
            },
            dismissButton = {
                if (npc.opensShop || npc.opensSocial || npc.opensSpellTrainer) {
                    TextButton(onClick = { activeNpc = null }) { Text("Close") }
                }
            }
        )
    }

    // Arcane Spell Trainer Dialog (learn primary & cross-school spells)
    if (showSpellTrainer) {
        AlertDialog(
            onDismissRequest = { showSpellTrainer = false },
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Arcane Spell Trainer", style = MaterialTheme.typography.titleLarge)
                    Text(
                        text = "${wizard.gold} Gold",
                        style = MaterialTheme.typography.labelLarge,
                        color = AstralGold
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Your primary school (${wizard.magicSchool.displayName}) trains at 50% Gold. Train any school!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MagicSchool.entries) { sch ->
                            FilterChip(
                                selected = trainerSchool == sch,
                                onClick = { trainerSchool = sch },
                                label = { Text(sch.displayName) }
                            )
                        }
                    }
                    val schoolSpells = SpellCatalog.trainableSpells.filter { it.school == trainerSchool }
                    LazyColumn(
                        modifier = Modifier.height(300.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(schoolSpells, key = { it.id }) { spell ->
                            val isLearned = wizard.learnedSpellIds.contains(spell.id)
                            val levelMet = wizard.level >= spell.unlockLevel
                            val cost = WizardViewModel.spellTuitionCost(wizard, spell)
                            SpellTrainerRowCard(
                                spell = spell,
                                isLearned = isLearned,
                                levelMet = levelMet,
                                cost = cost,
                                canAfford = wizard.gold >= cost,
                                onTrain = { onLearnSpell(spell) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSpellTrainer = false }) { Text("Done") }
            }
        )
    }

    // Wardrobe / Wizard Appearance Customizer Dialog
    if (showWardrobe) {
        AlertDialog(
            onDismissRequest = { showWardrobe = false },
            title = { Text("Wizard Wardrobe", style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 460.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    WizardCustomizerPanel(
                        school = wizard.magicSchool,
                        appearance = draftAppearance,
                        onAppearanceChange = { draftAppearance = it },
                        previewHeightDp = 190
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateAppearance(draftAppearance)
                        showWardrobe = false
                    },
                    modifier = Modifier.testTag("save_appearance_button")
                ) {
                    Text("Save Look")
                }
            },
            dismissButton = {
                TextButton(onClick = { showWardrobe = false }) { Text("Cancel") }
            }
        )
    }

    // Astral Gate Zone Teleporter Dialog (scrollable across all 6 worlds)
    if (showSpiralDoor) {
        AlertDialog(
            onDismissRequest = { showSpiralDoor = false },
            title = { Text("Astral World Gate", style = MaterialTheme.typography.headlineMedium) },
            text = {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(SpiralZone.entries) { z ->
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
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = shopSlotFilter == null,
                                onClick = { shopSlotFilter = null },
                                label = { Text("All") }
                            )
                        }
                        items(GearSlot.entries) { slot ->
                            FilterChip(
                                selected = shopSlotFilter == slot,
                                onClick = { shopSlotFilter = slot },
                                label = { Text(slot.name) }
                            )
                        }
                    }
                    val ownedGearIds = (wizard.ownedGearIds + listOf(
                        wizard.equippedHatId,
                        wizard.equippedRobeId,
                        wizard.equippedWandId,
                        wizard.equippedPetId,
                        "hat_apprentice",
                        "robe_apprentice",
                        "wand_ember",
                        "pet_imp"
                    )).toSet()
                    val filteredGear = SpellCatalog.gearCatalog.filter { shopSlotFilter == null || it.slot == shopSlotFilter }
                    LazyColumn(
                        modifier = Modifier.height(310.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        items(filteredGear, key = { it.id }) { gear ->
                            val isEquipped = gear.id in listOf(
                                wizard.equippedHatId,
                                wizard.equippedRobeId,
                                wizard.equippedWandId,
                                wizard.equippedPetId
                            )
                            val isOwned = gear.id in ownedGearIds
                            val rarityColor = when (gear.rarity) {
                                GearRarity.MYTHIC -> AstralGold
                                GearRarity.EPIC -> gear.school.accentColor
                                GearRarity.RARE -> LifeEmerald
                                GearRarity.COMMON -> MaterialTheme.colorScheme.onSurfaceVariant
                            }
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        isEquipped -> MaterialTheme.colorScheme.primary
                                        gear.rarity == GearRarity.MYTHIC -> AstralGold.copy(alpha = 0.7f)
                                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "${gear.name} (${gear.slot.name})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = gear.school.accentColor
                                        )
                                        if (gear.rarity != GearRarity.COMMON) {
                                            Text(
                                                text = gear.rarity.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = rarityColor
                                            )
                                        }
                                        Text(
                                            text = gear.description,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (gear.isDropOnly && !isOwned && gear.dropSourceHint.isNotBlank()) {
                                            Text(
                                                text = gear.dropSourceHint,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = AstralGold
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    when {
                                        isEquipped -> {
                                            Text(
                                                text = "Equipped",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = LifeEmerald
                                            )
                                        }
                                        isOwned -> {
                                            Button(
                                                onClick = { onBuyGear(gear) },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                Text("Equip")
                                            }
                                        }
                                        gear.isDropOnly -> {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.surface
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Filled.Lock,
                                                        contentDescription = "Drop only",
                                                        tint = AstralGold,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text("Drop", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                                                }
                                            }
                                        }
                                        else -> {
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
private fun QuestTrackerHudCard(
    activeQuest: QuestDef?,
    incompleteQuests: List<QuestDef>,
    currentZone: SpiralZone,
    directionStep: String,
    distanceMeters: Float,
    arrowAngleDeg: Float,
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    onSelectQuest: (String) -> Unit,
    onOpenAstralGate: () -> Unit
) {
    if (activeQuest == null) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.75f)),
            modifier = Modifier.testTag("quest_tracker_complete_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "All quests complete",
                    tint = LifeEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "All Realm Quests Complete!",
                    style = MaterialTheme.typography.labelLarge,
                    color = LifeEmerald
                )
            }
        }
        return
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, AstralGold.copy(alpha = 0.72f)),
        modifier = Modifier
            .widthIn(max = 315.dp)
            .clickable { onToggleExpanded() }
            .testTag("quest_tracker_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Rotating Compass Arrow pointing toward portal or target enemy
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AstralGold.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Navigation,
                        contentDescription = "Quest direction compass",
                        tint = AstralGold,
                        modifier = Modifier
                            .size(20.dp)
                            .graphicsLayer { rotationZ = arrowAngleDeg }
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = activeQuest.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = AstralGold,
                        maxLines = 1
                    )
                    Text(
                        text = "$directionStep • ${distanceMeters.toInt().coerceAtLeast(1)}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Hide quest details" else "Show quest details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }

            if (expanded) {
                Text(
                    text = "From ${activeQuest.giverName} • Target Zone: ${activeQuest.targetZone.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ManaCyan
                )
                Text(
                    text = activeQuest.objectiveText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val spellBonus = activeQuest.rewardSpellId?.let { " • +Spell: ${SpellCatalog.getSpell(it).name}" } ?: ""
                Text(
                    text = "Rewards: +${activeQuest.rewardXp} XP • +${activeQuest.rewardGold} Gold$spellBonus",
                    style = MaterialTheme.typography.labelSmall,
                    color = AstralGold
                )

                if (currentZone != activeQuest.targetZone) {
                    OutlinedButton(
                        onClick = onOpenAstralGate,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 40.dp)
                    ) {
                        Text("Teleport via Astral Gate -> ${activeQuest.targetZone.displayName}")
                    }
                }

                if (incompleteQuests.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(incompleteQuests.size) { idx ->
                            val q = incompleteQuests[idx]
                            val selected = q.id == activeQuest.id
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (selected) AstralGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (selected) AstralGold else MaterialTheme.colorScheme.outline
                                ),
                                modifier = Modifier.clickable { onSelectQuest(q.id) }
                            ) {
                                Text(
                                    text = "Q${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) AstralGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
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
