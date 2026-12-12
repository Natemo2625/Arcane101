package com.example.ui

import android.opengl.GLSurfaceView
import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.SportsKabaddi
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.ArcaneAudioManager
import com.example.input.GameActionEvent
import com.example.input.GameInputManager
import com.example.input.InputSource
import com.example.model.CastleItem
import com.example.model.CoopDuelBattle
import com.example.model.EnemyTemplate
import com.example.model.Friendship
import com.example.model.FurnitureItem
import com.example.model.FurnitureShape
import com.example.model.GearItem
import com.example.model.GearRarity
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.PublicWizard
import com.example.model.QuestDef
import com.example.model.SpiralZone
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.WizardAppearance
import com.example.model.WizardSave
import com.example.model.WorldData
import com.example.model.WorldNpc
import com.example.settings.GameSettingsManager
import com.example.settings.TouchControlsMode
import com.example.ui.theme.AstralGold
import com.example.ui.theme.HealthCrimson
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import com.example.viewmodel.UiState
import com.example.viewmodel.WizardViewModel
import com.example.world3d.NearbyInteraction
import com.example.world3d.ProjectedNameplate
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldActionAnim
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
    onBuyOrEquipCastle: (CastleItem) -> Unit,
    onBuyFurniture: (FurnitureItem) -> Unit,
    onTogglePlaceFurniture: (String) -> Unit,
    onSellGear: (String) -> Unit,
    onSellTreasureCard: (String) -> Unit,
    onSellFurniture: (String) -> Unit,
    onSellCastle: (String) -> Unit,
    onRestAtCommons: () -> Unit,
    onOpenSpellbook: () -> Unit,
    onOpenSocialHub: () -> Unit,
    onSwitchWizard: () -> Unit,
    onSignOut: () -> Unit,
    openBattlesState: UiState<List<CoopDuelBattle>> = UiState.Success(emptyList()),
    onJoinBattle: (CoopDuelBattle) -> Unit = {},
    showTutorial: Boolean = false,
    tutorialAlreadyCompleted: Boolean = false,
    onOpenTutorial: () -> Unit = {},
    onCompleteTutorial: () -> Unit = {},
    onDismissTutorialOptional: () -> Unit = {},
    onInteractEstateBuff: (String, Boolean) -> Unit = { _, _ -> },
    onStartTrainingDummyDuel: () -> Unit = {},
    onStartCastlePvp: () -> Unit = {},
    onStartGauntletRun: (String) -> Unit = {},
    publicWizardsState: UiState<List<PublicWizard>> = UiState.Success(emptyList()),
    friendshipsState: UiState<List<Friendship>> = UiState.Success(emptyList()),
    onSendFriendRequest: (PublicWizard) -> Unit = {},
    onRespondFriendRequest: (String, Boolean) -> Unit = { _, _ -> },
    onUnfriend: (String) -> Unit = {},
    onTeleportToFriend: (PublicWizard) -> Unit = {},
    onSyncWorldPresence: (Boolean) -> Unit = {},
    isAudioMuted: Boolean = false,
    onToggleAudioMute: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    isExternalModalOpen: Boolean = false,
    onUpdateCustomization: (
        wizardId: String,
        wizardName: String,
        appearance: WizardAppearance,
        cosmeticHatId: String,
        cosmeticRobeId: String,
        cosmeticWandId: String,
        petNames: Map<String, String>
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    var currentZone by remember { mutableStateOf(worldState.zone) }
    var nearby by remember { mutableStateOf<NearbyInteraction?>(null) }
    var activeNpc by remember { mutableStateOf<WorldNpc?>(null) }
    var showBazaarShop by remember { mutableStateOf(false) }
    var shopModeTab by remember { mutableIntStateOf(0) } // 0=Gear&Pins, 1=Castles&Furniture, 2=Sell
    var showHousingDialog by remember { mutableStateOf(false) }
    var showSpiralDoor by remember { mutableStateOf(false) }
    var showOpenBattlesDialog by remember { mutableStateOf(false) }
    var showGauntletsDialog by remember { mutableStateOf(false) }
    var showCastlePvpDialog by remember { mutableStateOf(false) }
    var showFriendsDialog by remember { mutableStateOf(false) }
    var showWardrobe by remember { mutableStateOf(false) }
    var wardrobeInitialTab by remember { mutableStateOf(CustomizerStudioTab.STYLE) }
    var showSpellTrainer by remember { mutableStateOf(false) }
    var trainerSchool by remember(wizard.magicSchool) { mutableStateOf(wizard.magicSchool) }
    var shopSlotFilter by remember { mutableStateOf<GearSlot?>(null) }
    var shopItemSpellsOnly by remember { mutableStateOf(false) }

    val gameSettings by GameSettingsManager.settings.collectAsStateWithLifecycle()
    val activeInputSource by GameInputManager.activeInputSource.collectAsStateWithLifecycle()
    var touchMoveX by remember { mutableFloatStateOf(0f) }
    var touchMoveY by remember { mutableFloatStateOf(0f) }
    var touchLookX by remember { mutableFloatStateOf(0f) }
    var touchLookY by remember { mutableFloatStateOf(0f) }
    val worldFocusRequester = remember { FocusRequester() }

    val hasAnyModalOpen = activeNpc != null ||
        showBazaarShop ||
        showHousingDialog ||
        showSpiralDoor ||
        showOpenBattlesDialog ||
        showGauntletsDialog ||
        showCastlePvpDialog ||
        showFriendsDialog ||
        showWardrobe ||
        showSpellTrainer ||
        showTutorial ||
        isExternalModalOpen
    val latestModalOpen by rememberUpdatedState(hasAnyModalOpen)
    val latestNearby by rememberUpdatedState(nearby)
    val latestCurrentZone by rememberUpdatedState(currentZone)

    LaunchedEffect(hasAnyModalOpen) {
        if (hasAnyModalOpen) {
            GameInputManager.clearHeldKeys()
        } else {
            runCatching { worldFocusRequester.requestFocus() }
        }
    }

    fun triggerNearbyInteraction(target: NearbyInteraction) {
        when (target) {
            is NearbyInteraction.TalkNpc -> {
                worldState.triggerWorldAction(WorldActionAnim.GREET_NPC, 0.9f)
                if (target.npc.opensHousing) {
                    ArcaneAudioManager.playDialogueSpeech(
                        target.npc.school,
                        target.npc.dialogue
                    )
                    showHousingDialog = true
                } else {
                    activeNpc = target.npc
                }
            }
            is NearbyInteraction.EnterDuel -> onStartDuel(target.spawn.enemy)
            is NearbyInteraction.TravelPortal -> {
                worldState.triggerWorldAction(WorldActionAnim.CHANNEL_PORTAL, 0.9f)
                worldState.visitingEstateOwnerId = ""
                worldState.teleportToZone(
                    target.portal.targetZone,
                    target.portal.spawnX,
                    target.portal.spawnZ
                )
                currentZone = target.portal.targetZone
                onZoneChanged(currentZone)
            }
            is NearbyInteraction.InteractFurniture -> {
                when (target.furniture.shape) {
                    FurnitureShape.THRONE -> worldState.toggleThroneSeat(
                        slotIndex = target.slotIndex,
                        fx = target.x,
                        fz = target.z,
                        faceYaw = target.faceYaw
                    )
                    FurnitureShape.BRAZIER -> worldState.toggleBrazier(target.slotIndex)
                    FurnitureShape.FOUNTAIN -> onInteractEstateBuff(target.furniture.name, true)
                    FurnitureShape.ALCHEMY_TABLE -> onInteractEstateBuff(target.furniture.name, false)
                    FurnitureShape.TRAINING_DUMMY -> onStartTrainingDummyDuel()
                    else -> worldState.triggerWorldAction(WorldActionAnim.GREET_NPC, 0.8f)
                }
            }
            NearbyInteraction.EnterCastlePvp -> showCastlePvpDialog = true
        }
    }

    val allFriendships = remember(friendshipsState) {
        (friendshipsState as? UiState.Success)?.data.orEmpty()
    }
    val pendingIncomingFriends = remember(allFriendships, wizard.userId) {
        allFriendships.filter { it.status == "pending" && it.recipientId == wizard.userId }
    }
    val acceptedFriends = remember(allFriendships, wizard.userId) {
        allFriendships.filter { it.status == "accepted" }
    }

    val joinableBattles = remember(openBattlesState, wizard.userId) {
        (openBattlesState as? UiState.Success)?.data
            ?.filter {
                it.isActiveAndFresh() &&
                    it.joinable &&
                    it.participantIds.size < it.maxPlayers &&
                    !it.participantIds.contains(wizard.userId)
            }
            ?: emptyList()
    }

    var questExpanded by remember { mutableStateOf(false) }
    var questDistanceMeters by remember { mutableFloatStateOf(0f) }
    var questArrowAngleDeg by remember { mutableFloatStateOf(0f) }
    var questDirectionStep by remember { mutableStateOf("") }
    var nameplates by remember { mutableStateOf<List<ProjectedNameplate>>(emptyList()) }

    val incompleteQuests = remember(wizard.completedQuestIds, wizard.magicSchool, wizard.level) {
        SpellCatalog.unlockedIncompleteQuests(
            completedQuestIds = wizard.completedQuestIds,
            school = wizard.magicSchool,
            level = wizard.level.toInt()
        )
    }
    val activeQuest: QuestDef? = remember(incompleteQuests, trackedQuestId) {
        incompleteQuests.firstOrNull { it.id == trackedQuestId } ?: incompleteQuests.firstOrNull()
    }
    val latestActiveQuest by rememberUpdatedState(activeQuest)

    DisposableEffect(Unit) {
        onSyncWorldPresence(true)
        onDispose {
            GameInputManager.clearHeldKeys()
            onSyncWorldPresence(true)
        }
    }

    LaunchedEffect(Unit) {
        GameInputManager.actions.collect { action ->
            if (latestModalOpen) return@collect
            when (action) {
                GameActionEvent.Interact -> latestNearby?.let { triggerNearbyInteraction(it) }
                GameActionEvent.QuickDuel -> {
                    val firstEnemy = WorldData.getZoneContent(latestCurrentZone).enemies.firstOrNull()
                    if (firstEnemy != null) onStartDuel(firstEnemy.enemy) else showHousingDialog = true
                }
                GameActionEvent.OpenAstralGate -> showSpiralDoor = true
                GameActionEvent.OpenSpellbook -> onOpenSpellbook()
                GameActionEvent.OpenSocial -> onOpenSocialHub()
                else -> Unit
            }
        }
    }

    // 60Hz game movement, collision & directional quest tracker loop
    LaunchedEffect(Unit) {
        var lastTime = System.nanoTime()
        while (true) {
            val now = System.nanoTime()
            val dt = (now - lastTime) / 1_000_000_000f
            lastTime = now
            val cfg = GameSettingsManager.current
            if (latestModalOpen) {
                worldState.moveInputX = 0f
                worldState.moveInputY = 0f
                worldState.lookInputX = 0f
                worldState.lookInputY = 0f
            } else {
                val (mx, my) = GameInputManager.combineDirectionalAxes(
                    touchX = touchMoveX,
                    touchY = touchMoveY,
                    kbdX = GameInputManager.kbdMoveX,
                    kbdY = GameInputManager.kbdMoveY,
                    padX = GameInputManager.padMoveX,
                    padY = GameInputManager.padMoveY
                )
                worldState.moveInputX = mx
                worldState.moveInputY = my

                val (lx, ly) = GameInputManager.combineDirectionalAxes(
                    touchX = touchLookX,
                    touchY = touchLookY,
                    kbdX = GameInputManager.kbdLookYaw,
                    kbdY = 0f,
                    padX = GameInputManager.padLookX,
                    padY = GameInputManager.padLookY
                )
                val yMult = if (cfg.invertCameraY) -1f else 1f
                worldState.lookInputX = lx * cfg.cameraSensitivity
                worldState.lookInputY = ly * cfg.cameraSensitivity * yMult
            }
            if (!worldState.duelMode) {
                val interaction = worldState.stepSimulation(dt) { wisp ->
                    onCollectWisp(wisp.isHealth)
                }
                nearby = interaction
                currentZone = worldState.zone
                nameplates = worldState.projectedNameplates
                onSyncWorldPresence(false)
            }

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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(worldFocusRequester)
            .focusable()
            .onKeyEvent { ev ->
                if (hasAnyModalOpen) {
                    if (showTutorial &&
                        tutorialAlreadyCompleted &&
                        ev.type == KeyEventType.KeyDown &&
                        ev.nativeKeyEvent.keyCode == AndroidKeyEvent.KEYCODE_ESCAPE
                    ) {
                        onDismissTutorialOptional()
                        return@onKeyEvent true
                    }
                    return@onKeyEvent false
                }
                val isDown = ev.type == KeyEventType.KeyDown
                val isUp = ev.type == KeyEventType.KeyUp
                if (!isDown && !isUp) return@onKeyEvent false
                val kc = ev.nativeKeyEvent.keyCode
                if (GameInputManager.onKeyboardMovementKey(kc, isDown)) {
                    return@onKeyEvent true
                }
                if (!isDown || ev.nativeKeyEvent.repeatCount > 0) return@onKeyEvent false
                when (kc) {
                    AndroidKeyEvent.KEYCODE_F, AndroidKeyEvent.KEYCODE_ENTER -> {
                        GameInputManager.markKeyboardMouseActive()
                        nearby?.let { triggerNearbyInteraction(it) }
                        true
                    }
                    AndroidKeyEvent.KEYCODE_R -> {
                        GameInputManager.markKeyboardMouseActive()
                        val firstEnemy = WorldData.getZoneContent(currentZone).enemies.firstOrNull()
                        if (firstEnemy != null) onStartDuel(firstEnemy.enemy) else showHousingDialog = true
                        true
                    }
                    AndroidKeyEvent.KEYCODE_M -> {
                        GameInputManager.markKeyboardMouseActive()
                        showSpiralDoor = true
                        true
                    }
                    AndroidKeyEvent.KEYCODE_B -> {
                        GameInputManager.markKeyboardMouseActive()
                        onOpenSpellbook()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_H -> {
                        GameInputManager.markKeyboardMouseActive()
                        onOpenSocialHub()
                        true
                    }
                    else -> false
                }
            }
    ) {
        // 3D OpenGL ES World View + Touch / Mouse Camera Orbit & Wheel Pitch
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val cfg = GameSettingsManager.current
                        val yMult = if (cfg.invertCameraY) -1f else 1f
                        worldState.cameraYaw = (worldState.cameraYaw - dragAmount.x * 0.35f * cfg.cameraSensitivity) % 360f
                        worldState.cameraPitch = (worldState.cameraPitch + dragAmount.y * 0.2f * cfg.cameraSensitivity * yMult).coerceIn(14f, 48f)
                    }
                }
                .pointerInput(Unit) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Scroll) {
                                val scrollY = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                if (scrollY != 0f) {
                                    GameInputManager.markKeyboardMouseActive()
                                    val cfg = GameSettingsManager.current
                                    val yMult = if (cfg.invertCameraY) -1f else 1f
                                    worldState.cameraPitch = (worldState.cameraPitch + scrollY * 2.8f * cfg.cameraSensitivity * yMult).coerceIn(14f, 48f)
                                }
                            }
                        }
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    GLSurfaceView(ctx).apply {
                        isFocusable = false
                        isFocusableInTouchMode = false
                        setEGLContextClientVersion(2)
                        setRenderer(SpiralWorldRenderer(worldState))
                        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Overhead 3D Projected Nameplates for Player, NPCs & Enemies
        if (nameplates.isNotEmpty()) {
            ProjectedNameplateOverlay(nameplates = nameplates)
        }

        // LANDSCAPE TOP HUD: Left (Status + Quest Tracker), Right (Dorm/Gate/Switch/SignOut + Action Strip)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                    border = BorderStroke(1.dp, wizard.magicSchool.accentColor.copy(alpha = 0.7f))
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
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
                            Spacer(modifier = Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = wizard.wizardName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "${wizard.magicSchool.displayName} • ${wizard.gold}g",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, contentDescription = "Health", tint = HealthCrimson, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            LinearProgressIndicator(
                                progress = { (wizard.currentHp.toFloat() / wizard.maxHp.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                color = HealthCrimson,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .width(102.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${wizard.currentHp}/${wizard.maxHp}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.WaterDrop, contentDescription = "Mana", tint = ManaCyan, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            LinearProgressIndicator(
                                progress = { (wizard.currentMana.toFloat() / wizard.maxMana.coerceAtLeast(1L)).coerceIn(0f, 1f) },
                                color = ManaCyan,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .width(102.dp)
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${wizard.currentMana}/${wizard.maxMana}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }
                }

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

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                        border = BorderStroke(
                            1.dp,
                            if (currentZone == SpiralZone.WIZARD_DORM) LifeEmerald else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                val nextZone = if (currentZone == SpiralZone.WIZARD_DORM) SpiralZone.WIZARD_COMMONS else SpiralZone.WIZARD_DORM
                                worldState.visitingEstateOwnerId = ""
                                worldState.teleportToZone(nextZone, 0f, 3.8f)
                                currentZone = nextZone
                                onZoneChanged(nextZone)
                            }
                            .testTag("dorm_teleport_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (currentZone == SpiralZone.WIZARD_DORM) Icons.Filled.Castle else Icons.Filled.Home,
                                contentDescription = "Toggle My Dorm",
                                tint = if (currentZone == SpiralZone.WIZARD_DORM) LifeEmerald else AstralGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (currentZone == SpiralZone.WIZARD_DORM) "Plaza" else "Dorm",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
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
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = currentZone.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                        border = BorderStroke(
                            1.dp,
                            if (isAudioMuted) MaterialTheme.colorScheme.outline else AstralGold.copy(alpha = 0.7f)
                        )
                    ) {
                        IconButton(
                            onClick = onToggleAudioMute,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("audio_mute_button")
                        ) {
                            Icon(
                                imageVector = if (isAudioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = if (isAudioMuted) "Unmute audio" else "Mute audio",
                                tint = if (isAudioMuted) MaterialTheme.colorScheme.onSurfaceVariant else AstralGold,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.7f))
                    ) {
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("world_settings_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Settings,
                                contentDescription = "Open Settings",
                                tint = ManaCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.84f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        IconButton(
                            onClick = onSwitchWizard,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("switch_wizard_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwitchAccount,
                                contentDescription = "Switch Wizard",
                                tint = AstralGold,
                                modifier = Modifier.size(20.dp)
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
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                // Horizontally scrollable Quick Action Strip so chips never collide with the left status HUD
                val friendsBadge = if (pendingIncomingFriends.isNotEmpty()) {
                    "Friends (${acceptedFriends.size}+${pendingIncomingFriends.size})"
                } else {
                    "Friends (${acceptedFriends.size})"
                }
                LazyRow(
                    modifier = Modifier.widthIn(max = 460.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)
                ) {
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.Groups,
                            label = friendsBadge,
                            tint = if (pendingIncomingFriends.isNotEmpty()) AstralGold else ManaCyan,
                            bg = if (pendingIncomingFriends.isNotEmpty()) AstralGold.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                            onClick = { showFriendsDialog = true },
                            modifier = Modifier.testTag("world_friends_button")
                        )
                    }
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.SportsKabaddi,
                            label = "Battles (${joinableBattles.size})",
                            tint = if (joinableBattles.isNotEmpty()) HealthCrimson else MaterialTheme.colorScheme.onSurface,
                            bg = if (joinableBattles.isNotEmpty()) HealthCrimson.copy(alpha = 0.22f)
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f),
                            onClick = { showOpenBattlesDialog = true },
                            modifier = Modifier.testTag("open_battles_button")
                        )
                    }
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.Castle,
                            label = "Gauntlets",
                            tint = AstralGold,
                            bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                            onClick = { showGauntletsDialog = true },
                            modifier = Modifier.testTag("open_gauntlets_button")
                        )
                    }
                    if (currentZone == SpiralZone.WIZARD_COMMONS) {
                        item {
                            HudMiniActionChip(
                                icon = Icons.Filled.LocalHospital,
                                label = "Heal",
                                tint = ManaCyan,
                                bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                                onClick = onRestAtCommons,
                                modifier = Modifier.testTag("rest_fountain_button")
                            )
                        }
                    }
                    if (currentZone == SpiralZone.WIZARD_DORM) {
                        item {
                            HudMiniActionChip(
                                icon = Icons.Filled.Chair,
                                label = "Decorate",
                                tint = LifeEmerald,
                                bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                                onClick = { showHousingDialog = true },
                                modifier = Modifier.testTag("decorate_dorm_button")
                            )
                        }
                    }
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.ShoppingBag,
                            label = "Shop",
                            tint = MaterialTheme.colorScheme.primary,
                            bg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                            onClick = { showBazaarShop = true },
                            modifier = Modifier.testTag("gear_shop_button")
                        )
                    }
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.AutoFixHigh,
                            label = "Train",
                            tint = AstralGold,
                            bg = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                            onClick = {
                                trainerSchool = wizard.magicSchool
                                showSpellTrainer = true
                            },
                            modifier = Modifier.testTag("spell_trainer_button")
                        )
                    }
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.Checkroom,
                            label = "Look",
                            tint = MaterialTheme.colorScheme.tertiary,
                            bg = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.9f),
                            onClick = {
                                wardrobeInitialTab = CustomizerStudioTab.STYLE
                                showWardrobe = true
                            },
                            modifier = Modifier.testTag("customize_look_button")
                        )
                    }
                    item {
                        HudMiniActionChip(
                            icon = Icons.Filled.School,
                            label = "Tutorial",
                            tint = AstralGold,
                            bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
                            onClick = onOpenTutorial,
                            modifier = Modifier.testTag("tutorial_hud_button")
                        )
                    }
                }

                ArcaneMiniRadar(worldState = worldState)
            }
        }

        // LANDSCAPE BOTTOM OVERLAY
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .safeDrawingPadding()
                .padding(horizontal = 14.dp, vertical = 6.dp)
        ) {
            val currentNearby = nearby
            if (currentNearby != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { triggerNearbyInteraction(currentNearby) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = when (currentNearby) {
                                is NearbyInteraction.EnterDuel -> HealthCrimson
                                is NearbyInteraction.TravelPortal -> ManaCyan
                                is NearbyInteraction.InteractFurniture -> LifeEmerald
                                is NearbyInteraction.TalkNpc -> MaterialTheme.colorScheme.primary
                                NearbyInteraction.EnterCastlePvp -> ManaCyan
                            },
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("context_interact_button")
                    ) {
                        val label = when (currentNearby) {
                            is NearbyInteraction.TalkNpc -> if (currentNearby.npc.opensHousing) "Decorate Estate (${currentNearby.npc.name})" else "Talk to ${currentNearby.npc.name}"
                            is NearbyInteraction.EnterDuel -> "Enter Duel: ${currentNearby.spawn.enemy.name} (Rank ${currentNearby.spawn.enemy.rank})"
                            is NearbyInteraction.TravelPortal -> "Astral Portal -> ${currentNearby.portal.targetZone.displayName}"
                            is NearbyInteraction.InteractFurniture -> when (currentNearby.furniture.shape) {
                                FurnitureShape.THRONE -> if (worldState.seatedFurnitureSlotIndex == currentNearby.slotIndex) {
                                    "Stand Up"
                                } else {
                                    "Sit in ${currentNearby.furniture.name}"
                                }
                                FurnitureShape.BRAZIER -> if (worldState.dousedBrazierSlots.contains(currentNearby.slotIndex)) {
                                    "Kindle ${currentNearby.furniture.name}"
                                } else {
                                    "Douse ${currentNearby.furniture.name}"
                                }
                                FurnitureShape.FOUNTAIN, FurnitureShape.ALCHEMY_TABLE -> "Channel ${currentNearby.furniture.name}"
                                FurnitureShape.CRYSTAL_GLOBE, FurnitureShape.ORRERY -> "Scry ${currentNearby.furniture.name}"
                                FurnitureShape.TRAINING_DUMMY -> "Spar ${currentNearby.furniture.name} (DPS Meter)"
                                else -> "Inspect ${currentNearby.furniture.name}"
                            }
                            NearbyInteraction.EnterCastlePvp -> "Castle 4v4 PvP Dueling Sigil"
                        }
                        Icon(
                            imageVector = when (currentNearby) {
                                is NearbyInteraction.EnterDuel, NearbyInteraction.EnterCastlePvp -> Icons.Filled.SportsKabaddi
                                is NearbyInteraction.TravelPortal -> Icons.Filled.Bolt
                                is NearbyInteraction.InteractFurniture -> when (currentNearby.furniture.shape) {
                                    FurnitureShape.THRONE -> Icons.Filled.Chair
                                    FurnitureShape.FOUNTAIN, FurnitureShape.ALCHEMY_TABLE -> Icons.Filled.AutoAwesome
                                    FurnitureShape.TRAINING_DUMMY -> Icons.Filled.SportsKabaddi
                                    else -> Icons.Filled.Home
                                }
                                is NearbyInteraction.TalkNpc -> if (currentNearby.npc.opensHousing) Icons.Filled.Chair else Icons.Filled.AutoStories
                            },
                            contentDescription = label,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            val showTouchJoysticks = when (gameSettings.touchControlsMode) {
                TouchControlsMode.ALWAYS -> true
                TouchControlsMode.HIDE -> false
                TouchControlsMode.AUTO -> activeInputSource == InputSource.TOUCH
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                if (showTouchJoysticks) {
                    VirtualThumbstick(
                        label = "MOVE",
                        accentColor = MaterialTheme.colorScheme.primary,
                        testTag = "move_joystick",
                        onMove = { dx, dy ->
                            touchMoveX = dx
                            touchMoveY = dy
                        }
                    )
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        modifier = Modifier.testTag("input_hint_pill")
                    ) {
                        Text(
                            text = if (activeInputSource == InputSource.GAMEPAD) {
                                "L-Stick Move • R-Stick Look • A Interact • X Duel • Start Settings"
                            } else {
                                "WASD Move • Mouse/Q-E Look • F Interact • M Gate • Esc Settings"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Compact floating 3-mode nav dock in bottom center for unobstructed 3D landscape play
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("nav_world")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Explore, contentDescription = "3D World", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("3D World", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onOpenSpellbook() }
                                .testTag("nav_spellbook")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.AutoStories, contentDescription = "Spellbook", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Spellbook", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onOpenSocialHub() }
                                .testTag("nav_social")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Groups, contentDescription = "Social Hub", tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Social", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }

                // Bottom-right contextual shortcut + dedicated Look-Around Joystick
                val zoneContent = remember(currentZone) { WorldData.getZoneContent(currentZone) }
                val firstEnemy = zoneContent.enemies.firstOrNull()
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (firstEnemy != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            border = BorderStroke(1.5.dp, HealthCrimson.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { onStartDuel(firstEnemy.enemy) }
                                .testTag("quick_duel_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SportsKabaddi,
                                    contentDescription = "Quick Duel",
                                    tint = HealthCrimson,
                                    modifier = Modifier.size(18.dp)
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
                    } else {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                            border = BorderStroke(1.5.dp, LifeEmerald.copy(alpha = 0.85f)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clickable { showHousingDialog = true }
                                .testTag("estate_curator_shortcut")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Castle, contentDescription = "Manage Estate", tint = LifeEmerald, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Column {
                                    Text("Manage Estate", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onBackground)
                                    Text(SpellCatalog.getCastle(wizard.equippedCastleId).name, style = MaterialTheme.typography.labelSmall, color = LifeEmerald)
                                }
                            }
                        }
                    }

                    if (showTouchJoysticks) {
                        VirtualThumbstick(
                            label = "LOOK",
                            accentColor = ManaCyan,
                            testTag = "look_joystick",
                            onMove = { dx, dy ->
                                touchLookX = dx
                                touchLookY = dy
                            }
                        )
                    }
                }
            }
        }

        if (showTutorial) {
            AcademyTutorialOverlay(
                wizardName = wizard.wizardName,
                isOptional = tutorialAlreadyCompleted,
                onComplete = onCompleteTutorial,
                onDismissOptional = onDismissTutorialOptional
            )
        }
    }

    // NPC Dialogue Dialog + School-Styled Character Speech Sound
    val npc = activeNpc
    LaunchedEffect(npc?.id) {
        if (npc != null) {
            ArcaneAudioManager.playDialogueSpeech(npc.school, npc.dialogue)
        }
    }
    if (npc != null) {
        ArcaneLandscapeDialog(
            title = npc.name,
            titleColor = npc.school.accentColor,
            borderColor = npc.school.accentColor.copy(alpha = 0.7f),
            widthFraction = 0.72f,
            maxWidth = 600.dp,
            heightFraction = 0.64f,
            onDismissRequest = { activeNpc = null },
            headerAction = {
                ArcaneStatusPill(text = npc.school.displayName, color = npc.school.accentColor)
            },
            footer = {
                if (npc.opensShop || npc.opensSocial || npc.opensSpellTrainer || npc.opensHousing) {
                    TextButton(
                        onClick = {
                            ArcaneAudioManager.playDialogueAdvance(npc.school)
                            activeNpc = null
                        },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) { Text("Close") }
                }
                when {
                    npc.opensShop -> {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(npc.school)
                                activeNpc = null
                                showBazaarShop = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Open Grand Exchange") }
                    }
                    npc.opensSocial -> {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(npc.school)
                                activeNpc = null
                                onOpenSocialHub()
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Open Social Hub") }
                    }
                    npc.opensSpellTrainer -> {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(npc.school)
                                trainerSchool = npc.school
                                activeNpc = null
                                showSpellTrainer = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Train Spells") }
                    }
                    npc.opensHousing -> {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(npc.school)
                                activeNpc = null
                                showHousingDialog = true
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Decorate Estate") }
                    }
                    else -> {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(npc.school)
                                activeNpc = null
                            },
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) { Text("Farewell") }
                    }
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = npc.role,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, npc.school.accentColor.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = npc.dialogue,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }
        }
    }

    if (showOpenBattlesDialog) {
        JoinActiveBattlesDialog(
            wizard = wizard,
            openBattlesState = openBattlesState,
            onJoinBattle = { battle ->
                showOpenBattlesDialog = false
                onJoinBattle(battle)
            },
            onDismiss = { showOpenBattlesDialog = false }
        )
    }

    if (showGauntletsDialog) {
        GauntletsAndBountiesDialog(
            wizard = wizard,
            onStartGauntlet = { gauntletId ->
                showGauntletsDialog = false
                onStartGauntletRun(gauntletId)
            },
            onDismiss = { showGauntletsDialog = false }
        )
    }

    if (showCastlePvpDialog) {
        CastlePvpSigilDialog(
            openPvpBattles = joinableBattles.filter { it.isPvp },
            onHostPvp = {
                showCastlePvpDialog = false
                onStartCastlePvp()
            },
            onJoinPvp = { battle ->
                showCastlePvpDialog = false
                onJoinBattle(battle)
            },
            onDismiss = { showCastlePvpDialog = false }
        )
    }

    if (showFriendsDialog) {
        FriendsAndTeleportDialog(
            myUid = wizard.userId,
            publicWizardsState = publicWizardsState,
            friendshipsState = friendshipsState,
            onSendFriendRequest = onSendFriendRequest,
            onRespondFriendRequest = onRespondFriendRequest,
            onUnfriend = onUnfriend,
            onTeleportToFriend = { target ->
                showFriendsDialog = false
                onTeleportToFriend(target)
                currentZone = worldState.zone
            },
            onDismiss = { showFriendsDialog = false }
        )
    }

    // Arcane Spell Trainer Dialog (Spacious landscape grid)
    if (showSpellTrainer) {
        ArcaneLandscapeDialog(
            title = "Arcane Spell Trainer",
            onDismissRequest = { showSpellTrainer = false },
            headerAction = {
                ArcaneStatusPill(text = "${wizard.gold} Gold")
            },
            footer = {
                TextButton(
                    onClick = { showSpellTrainer = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Done") }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Primary school (${wizard.magicSchool.displayName}) trains at 50% tuition. Pair cross-trained schools with a Mastery Pin in your Gear!",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MagicSchool.entries) { sch ->
                        FilterChip(
                            selected = trainerSchool == sch,
                            onClick = { trainerSchool = sch },
                            label = { Text(sch.displayName) }
                        )
                    }
                }
                val schoolSpells = SpellCatalog.trainableSpells.filter { it.school == trainerSchool }
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 310.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    gridItems(schoolSpells, key = { it.id }) { spell ->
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
        }
    }

    // Wizard Studio Dialog (Identity, Hair/Style, Gear Look Stitching & Dye, Pet Naming & Dye)
    if (showWardrobe) {
        WizardCustomizationStudioDialog(
            wizard = wizard,
            initialTab = wardrobeInitialTab,
            onDismiss = { showWardrobe = false },
            onSave = { name, app, hatId, robeId, wandId, petNames ->
                onUpdateCustomization(wizard.id, name, app, hatId, robeId, wandId, petNames)
                showWardrobe = false
            }
        )
    }

    // Astral World Gate Teleporter (Multi-column realm grid)
    if (showSpiralDoor) {
        ArcaneLandscapeDialog(
            title = "Astral World Gate",
            onDismissRequest = { showSpiralDoor = false },
            headerAction = {
                ArcaneStatusPill(text = "In: ${currentZone.displayName}", color = ManaCyan)
            },
            footer = {
                TextButton(
                    onClick = { showSpiralDoor = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Close") }
            }
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 230.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridItems(SpiralZone.entries, key = { it.name }) { z ->
                    val isHere = z == currentZone
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isHere) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        border = BorderStroke(1.dp, if (isHere) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                worldState.visitingEstateOwnerId = ""
                                worldState.teleportToZone(z, 0f, 3.8f)
                                currentZone = z
                                onZoneChanged(z)
                                showSpiralDoor = false
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(z.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(z.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            }
                            if (isHere) {
                                Spacer(Modifier.width(6.dp))
                                Text("Here", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = LifeEmerald)
                            }
                        }
                    }
                }
            }
        }
    }

    // Estate & Housing Curator Dialog (Steward Pip)
    if (showHousingDialog) {
        val ownedCastles = (wizard.ownedCastleIds + "castle_dorm").distinct()
        ArcaneLandscapeDialog(
            title = "Dorm & Castle Decorator",
            onDismissRequest = { showHousingDialog = false },
            headerAction = {
                ArcaneStatusPill(text = "${wizard.placedFurnitureIds.size}/16 Placed • ${wizard.gold}g")
            },
            footer = {
                TextButton(
                    onClick = { showHousingDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Done") }
            }
        ) {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 310.dp),
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Your Castles & Estates", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                }
                gridItems(SpellCatalog.castleCatalog, key = { it.id }) { castle ->
                    val isEquipped = wizard.equippedCastleId == castle.id
                    val isOwned = ownedCastles.contains(castle.id) || castle.isDefault
                    CastleShopRow(
                        castle = castle,
                        isOwned = isOwned,
                        isEquipped = isEquipped,
                        canAfford = wizard.gold >= castle.goldCost,
                        onBuyOrEquip = { onBuyOrEquipCastle(castle) }
                    )
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text("Your Owned Furniture (${wizard.ownedFurnitureIds.size}/60)", style = MaterialTheme.typography.titleMedium, color = LifeEmerald)
                }
                val distinctFurn = wizard.ownedFurnitureIds.distinct()
                if (distinctFurn.isEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyStateCard(
                            title = "No Furniture Owned Yet",
                            subtitle = "Buy Furniture in the Grand Exchange Shop or earn drops from Realm enemies!"
                        )
                    }
                } else {
                    gridItems(distinctFurn, key = { it }) { furnId ->
                        val furn = SpellCatalog.getFurniture(furnId)
                        val ownedQty = wizard.ownedFurnitureIds.count { it == furnId }
                        val placedQty = wizard.placedFurnitureIds.count { it == furnId }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, furn.school.accentColor.copy(alpha = 0.45f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text("${furn.name} (Owned: $ownedQty • Placed: $placedQty)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = furn.school.accentColor)
                                    Text(furn.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End)
                                ) {
                                    OutlinedButton(
                                        onClick = { onSellFurniture(furnId) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text("Sell +${furn.sellValue}g")
                                    }
                                    Button(
                                        onClick = { onTogglePlaceFurniture(furnId) },
                                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 40.dp)
                                    ) {
                                        Text(if (placedQty < ownedQty) "Place" else "Store")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Grand Exchange Shop Dialog (Gear & Mastery Pins | Castles & Furniture | Sell Items)
    if (showBazaarShop) {
        val ownedGearIds = (wizard.ownedGearIds + listOf(
            wizard.equippedHatId,
            wizard.equippedRobeId,
            wizard.equippedWandId,
            wizard.equippedPetId,
            wizard.equippedPinId,
            "hat_apprentice",
            "robe_apprentice",
            "wand_ember",
            "pet_imp",
            "pin_none"
        )).toSet()
        val ownedCastles = (wizard.ownedCastleIds + "castle_dorm").distinct()

        ArcaneLandscapeDialog(
            title = "Orin Brassbeard's Grand Exchange",
            onDismissRequest = { showBazaarShop = false },
            headerAction = {
                ArcaneStatusPill(text = "${wizard.gold} Gold")
            },
            footer = {
                TextButton(
                    onClick = { showBazaarShop = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Done") }
            }
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = shopModeTab == 0,
                            onClick = { shopModeTab = 0 },
                            label = { Text("Gear & Mastery Pins") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = shopModeTab == 1,
                            onClick = { shopModeTab = 1 },
                            label = { Text("Castles & Furniture") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = shopModeTab == 2,
                            onClick = { shopModeTab = 2 },
                            leadingIcon = { Icon(Icons.Filled.Sell, contentDescription = null, modifier = Modifier.size(15.dp)) },
                            label = { Text("Sell Items") }
                        )
                    }
                }

                when (shopModeTab) {
                    0 -> {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = shopSlotFilter == null,
                                    onClick = { shopSlotFilter = null },
                                    label = { Text("All") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = shopItemSpellsOnly,
                                    onClick = { shopItemSpellsOnly = !shopItemSpellsOnly },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    label = { Text("Item Spells") },
                                    modifier = Modifier.testTag("bazaar_item_spells_filter")
                                )
                            }
                            items(GearSlot.entries) { slot ->
                                FilterChip(
                                    selected = shopSlotFilter == slot,
                                    onClick = { shopSlotFilter = slot },
                                    label = { Text(if (slot == GearSlot.PIN) "MASTERY PINS" else slot.name) }
                                )
                            }
                        }
                        val filteredGear = SpellCatalog.gearCatalog.filter {
                            (shopSlotFilter == null || it.slot == shopSlotFilter) &&
                                (!shopItemSpellsOnly || it.grantedSpellIds.isNotEmpty() || it.mayCastAbilities.isNotEmpty() || it.willCastAbilities.isNotEmpty())
                        }
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 310.dp),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            gridItems(filteredGear, key = { it.id }) { gear ->
                                val isEquipped = gear.id in listOf(
                                    wizard.equippedHatId,
                                    wizard.equippedRobeId,
                                    wizard.equippedWandId,
                                    wizard.equippedPetId,
                                    wizard.equippedPinId
                                )
                                val isOwned = gear.id in ownedGearIds
                                GearShopItemCard(
                                    gear = gear,
                                    isEquipped = isEquipped,
                                    isOwned = isOwned,
                                    canAfford = wizard.gold >= gear.goldCost,
                                    isSameSchoolPinBlocked = SpellCatalog.isSameSchoolPinRestricted(gear, wizard.magicSchool),
                                    onAction = { onBuyGear(gear) }
                                )
                            }
                        }
                    }

                    1 -> {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 310.dp),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text("Estates & Rare Castles", style = MaterialTheme.typography.titleSmall, color = AstralGold)
                            }
                            gridItems(SpellCatalog.castleCatalog, key = { it.id }) { castle ->
                                CastleShopRow(
                                    castle = castle,
                                    isOwned = ownedCastles.contains(castle.id) || castle.isDefault,
                                    isEquipped = wizard.equippedCastleId == castle.id,
                                    canAfford = wizard.gold >= castle.goldCost,
                                    onBuyOrEquip = { onBuyOrEquipCastle(castle) }
                                )
                            }
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Text("Dorm & Castle Furniture", style = MaterialTheme.typography.titleSmall, color = LifeEmerald)
                            }
                            gridItems(SpellCatalog.furnitureCatalog, key = { it.id }) { item ->
                                val ownedCount = wizard.ownedFurnitureIds.count { it == item.id }
                                FurnitureShopRow(
                                    item = item,
                                    ownedCount = ownedCount,
                                    canAfford = wizard.gold >= item.goldCost,
                                    onBuy = { onBuyFurniture(item) }
                                )
                            }
                        }
                    }

                    else -> {
                        val sellableGear = wizard.ownedGearIds.distinct().map { SpellCatalog.getGear(it) }.filter { gear ->
                            !(gear.goldCost == 0 && !gear.isDropOnly) &&
                                gear.id != wizard.equippedHatId &&
                                gear.id != wizard.equippedRobeId &&
                                gear.id != wizard.equippedWandId &&
                                gear.id != wizard.equippedPetId &&
                                gear.id != wizard.equippedPinId
                        }
                        val groupedTcs = wizard.treasureCards.groupingBy { it }.eachCount().entries.toList()
                        val groupedFurn = wizard.ownedFurnitureIds.groupingBy { it }.eachCount().entries.toList()
                        val sellableCastles = wizard.ownedCastleIds.distinct().filter {
                            it != "castle_dorm" && it != wizard.equippedCastleId
                        }.map { SpellCatalog.getCastle(it) }

                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 310.dp),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (sellableGear.isEmpty() && groupedTcs.isEmpty() && groupedFurn.isEmpty() && sellableCastles.isEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    EmptyStateCard(
                                        title = "Nothing Spare to Sell",
                                        subtitle = "No extra unequipped Gear, Treasure Cards, Furniture, or Castles to sell yet."
                                    )
                                }
                            }
                            if (sellableGear.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text(
                                        text = "Spare Gear (${sellableGear.size}) — Selling keeps gear appearances unlocked in Look Studio",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                gridItems(sellableGear, key = { "sell_g_${it.id}" }) { gear ->
                                    SellRowCard(
                                        title = "${gear.name} (${gear.slot.name})",
                                        subtitle = gear.description,
                                        goldGain = gear.sellValue,
                                        accent = gear.school.accentColor,
                                        onSell = { onSellGear(gear.id) }
                                    )
                                }
                            }
                            if (groupedTcs.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text("Treasure Cards", style = MaterialTheme.typography.titleSmall, color = AstralGold)
                                }
                                gridItems(groupedTcs, key = { "sell_tc_${it.key}" }) { (tcId, qty) ->
                                    val tc = SpellCatalog.getSpell(tcId)
                                    SellRowCard(
                                        title = "${tc.name} x$qty",
                                        subtitle = tc.description,
                                        goldGain = tc.sellGold,
                                        accent = tc.school.accentColor,
                                        onSell = { onSellTreasureCard(tcId) }
                                    )
                                }
                            }
                            if (groupedFurn.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text("Furniture", style = MaterialTheme.typography.titleSmall, color = LifeEmerald)
                                }
                                gridItems(groupedFurn, key = { "sell_f_${it.key}" }) { (furnId, qty) ->
                                    val furn = SpellCatalog.getFurniture(furnId)
                                    SellRowCard(
                                        title = "${furn.name} x$qty",
                                        subtitle = furn.description,
                                        goldGain = furn.sellValue,
                                        accent = furn.school.accentColor,
                                        onSell = { onSellFurniture(furnId) }
                                    )
                                }
                            }
                            if (sellableCastles.isNotEmpty()) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Text("Spare Castles", style = MaterialTheme.typography.titleSmall, color = ManaCyan)
                                }
                                gridItems(sellableCastles, key = { "sell_c_${it.id}" }) { castle ->
                                    SellRowCard(
                                        title = castle.name,
                                        subtitle = castle.description,
                                        goldGain = castle.sellValue,
                                        accent = ManaCyan,
                                        onSell = { onSellCastle(castle.id) }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudMiniActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, tint.copy(alpha = 0.32f)),
        modifier = modifier
            .heightIn(min = 42.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

@Composable
fun GearShopItemCard(
    gear: GearItem,
    isEquipped: Boolean,
    isOwned: Boolean,
    canAfford: Boolean,
    onAction: () -> Unit,
    onSell: (() -> Unit)? = null,
    isSameSchoolPinBlocked: Boolean = false
) {
    val rarityColor = when (gear.rarity) {
        GearRarity.SOVEREIGN -> ManaCyan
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
                isSameSchoolPinBlocked -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                gear.rarity == GearRarity.SOVEREIGN -> ManaCyan.copy(alpha = 0.75f)
                gear.rarity == GearRarity.MYTHIC -> AstralGold.copy(alpha = 0.75f)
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
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = gear.school.accentColor
                )
                if (gear.rarity != GearRarity.COMMON) {
                    Text(gear.rarity.label, style = MaterialTheme.typography.labelSmall, color = rarityColor)
                }
                Text(gear.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (gear.grantedSpellIds.isNotEmpty()) {
                    val grantedSummary = gear.grantedSpellIds
                        .groupingBy { it }
                        .eachCount()
                        .entries
                        .joinToString(" • ") { (spellId, qty) ->
                            val s = SpellCatalog.getSpell(spellId)
                            if (qty > 1) "${s.name} x$qty" else s.name
                        }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = ManaCyan.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                Icons.Filled.AutoAwesome,
                                contentDescription = "Gear-exclusive spell",
                                tint = ManaCyan,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Grants Item Spells: $grantedSummary",
                                style = MaterialTheme.typography.labelSmall,
                                color = ManaCyan,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
                gear.mayCastAbilities.forEach { mc ->
                    val mcSpell = SpellCatalog.getSpell(mc.spellId)
                    val petTag = if (gear.slot == GearSlot.PET) "Pet May-Cast" else "May-Cast"
                    val triggerDesc = mc.label.ifBlank { mcSpell.name }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AstralGold.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, AstralGold.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "$petTag (${mc.chancePercent}%): $triggerDesc",
                            style = MaterialTheme.typography.labelSmall,
                            color = AstralGold,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                gear.willCastAbilities.forEach { wc ->
                    val wcSpell = SpellCatalog.getSpell(wc.spellId)
                    val petTag = if (gear.slot == GearSlot.PET) "Pet Will-Cast" else "Will-Cast"
                    val abilityDesc = wc.label.ifBlank { wcSpell.name }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = LifeEmerald.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "$petTag (0 Pips • ${wc.cooldownRounds}r CD): $abilityDesc",
                            style = MaterialTheme.typography.labelSmall,
                            color = LifeEmerald,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
                if (isSameSchoolPinBlocked) {
                    Text(
                        text = "Locked: Cannot buy or equip a Mastery Pin of your own school.",
                        style = MaterialTheme.typography.labelSmall,
                        color = HealthCrimson
                    )
                } else if (gear.isDropOnly && !isOwned && gear.dropSourceHint.isNotBlank()) {
                    Text(
                        text = "Drop Relic • ${gear.dropSourceHint}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralGold
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onSell != null && isOwned && !isEquipped && !(gear.goldCost == 0 && !gear.isDropOnly)) {
                    OutlinedButton(
                        onClick = onSell,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Sell +${gear.sellValue}g", style = MaterialTheme.typography.labelSmall)
                    }
                }
                when {
                    isSameSchoolPinBlocked -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Lock, contentDescription = "Same-school pin blocked", tint = HealthCrimson, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Own School", style = MaterialTheme.typography.labelSmall, color = HealthCrimson)
                            }
                        }
                    }
                    isEquipped -> Text("Equipped", style = MaterialTheme.typography.labelSmall, color = LifeEmerald)
                    isOwned -> {
                        Button(onClick = onAction, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                            Text("Equip")
                        }
                    }
                    gear.isDropOnly -> {
                        Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                            Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Lock, contentDescription = "Drop only", tint = AstralGold, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Drop", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                            }
                        }
                    }
                    else -> {
                        OutlinedButton(
                            onClick = onAction,
                            enabled = canAfford,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.MonetizationOn, contentDescription = "Gold cost", modifier = Modifier.size(13.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("${gear.goldCost}")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CastleShopRow(
    castle: CastleItem,
    isOwned: Boolean,
    isEquipped: Boolean,
    canAfford: Boolean,
    onBuyOrEquip: () -> Unit,
    onSell: (() -> Unit)? = null
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            1.dp,
            if (isEquipped) LifeEmerald else if (castle.isDropOnly) AstralGold.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(castle.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = castle.themeSchool.accentColor)
                Text(castle.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (castle.isDropOnly && !isOwned && castle.dropSourceHint.isNotBlank()) {
                    Text(castle.dropSourceHint, style = MaterialTheme.typography.labelSmall, color = AstralGold)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onSell != null && isOwned && !isEquipped && !castle.isDefault) {
                    OutlinedButton(onClick = onSell, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) {
                        Text("Sell +${castle.sellValue}g", style = MaterialTheme.typography.labelSmall)
                    }
                }
                when {
                    isEquipped -> Text("Active Estate", style = MaterialTheme.typography.labelSmall, color = LifeEmerald)
                    isOwned -> Button(onClick = onBuyOrEquip, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                        Text("Move In")
                    }
                    castle.isDropOnly -> Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = "Boss drop", tint = AstralGold, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Boss Drop", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                        }
                    }
                    else -> OutlinedButton(
                        onClick = onBuyOrEquip,
                        enabled = canAfford,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.MonetizationOn, contentDescription = "Gold cost", modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("${castle.goldCost}")
                    }
                }
            }
        }
    }
}

@Composable
fun FurnitureShopRow(
    item: FurnitureItem,
    ownedCount: Int,
    canAfford: Boolean,
    onBuy: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text("${item.name} (Owned: $ownedCount)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = item.school.accentColor)
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (item.isDropOnly && item.dropSourceHint.isNotBlank()) {
                    Text(item.dropSourceHint, style = MaterialTheme.typography.labelSmall, color = AstralGold)
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            if (item.isDropOnly) {
                Surface(shape = RoundedCornerShape(8.dp), color = MaterialTheme.colorScheme.surface) {
                    Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = "Drop only", tint = AstralGold, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("Drop", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                    }
                }
            } else {
                OutlinedButton(
                    onClick = onBuy,
                    enabled = canAfford,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Icon(Icons.Filled.MonetizationOn, contentDescription = "Gold cost", modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(3.dp))
                    Text("${item.goldCost}")
                }
            }
        }
    }
}

@Composable
fun SellRowCard(
    title: String,
    subtitle: String,
    goldGain: Int,
    accent: Color,
    onSell: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = accent)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onSell,
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text("Sell +${goldGain}g")
            }
        }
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
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.background.copy(alpha = 0.82f),
            border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.75f)),
            modifier = Modifier.testTag("quest_tracker_complete_card")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "All quests complete", tint = LifeEmerald, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("All Realm Quests Complete!", style = MaterialTheme.typography.labelMedium, color = LifeEmerald)
            }
        }
        return
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
        border = BorderStroke(1.dp, AstralGold.copy(alpha = 0.72f)),
        modifier = Modifier
            .widthIn(max = 278.dp)
            .clickable { onToggleExpanded() }
            .testTag("quest_tracker_card")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(AstralGold.copy(alpha = 0.20f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Navigation,
                        contentDescription = "Quest direction compass",
                        tint = AstralGold,
                        modifier = Modifier
                            .size(16.dp)
                            .graphicsLayer { rotationZ = arrowAngleDeg }
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activeQuest.isOptionalSpellQuest) "[Spell Quest] ${activeQuest.title}" else activeQuest.title,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (activeQuest.isOptionalSpellQuest) ManaCyan else AstralGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$directionStep • ${distanceMeters.toInt().coerceAtLeast(1)}m",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "Hide quest details" else "Show quest details",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                if (activeQuest.isOptionalSpellQuest) {
                    Text(
                        text = "Optional ${activeQuest.requiredSchool?.displayName ?: ""} Spell Quest • Lv.${activeQuest.requiredLevel}+",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = ManaCyan
                    )
                }
                Text(
                    text = "From ${activeQuest.giverName} • Zone: ${activeQuest.targetZone.displayName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = ManaCyan
                )
                Text(
                    text = activeQuest.objectiveText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                val spellBonus = activeQuest.rewardSpellId?.let { " • +${SpellCatalog.getSpell(it).name}" } ?: ""
                val furnBonus = activeQuest.rewardFurnitureId?.let { " • +${SpellCatalog.getFurniture(it).name}" } ?: ""
                Text(
                    text = "+${activeQuest.rewardXp} XP • +${activeQuest.rewardGold}g$spellBonus$furnBonus",
                    style = MaterialTheme.typography.labelSmall,
                    color = AstralGold
                )

                if (currentZone != activeQuest.targetZone) {
                    OutlinedButton(
                        onClick = onOpenAstralGate,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 36.dp)
                    ) {
                        Text("Gate -> ${activeQuest.targetZone.displayName}", style = MaterialTheme.typography.labelSmall)
                    }
                }

                if (incompleteQuests.size > 1) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(incompleteQuests.size) { idx ->
                            val q = incompleteQuests[idx]
                            val selected = q.id == activeQuest.id
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (selected) AstralGold.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, if (selected) AstralGold else MaterialTheme.colorScheme.outline),
                                modifier = Modifier.clickable { onSelectQuest(q.id) }
                            ) {
                                Text(
                                    text = "Q${idx + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) AstralGold else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
    label: String,
    accentColor: Color,
    testTag: String,
    onMove: (Float, Float) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    val density = LocalDensity.current
    val maxRadiusPx = with(density) { 34.dp.toPx() }
    val knobRadiusPx = with(density) { 11.dp.toPx() }
    val bgColor = MaterialTheme.colorScheme.background

    DisposableEffect(testTag) {
        onDispose {
            knobOffset = Offset.Zero
            onMove(0f, 0f)
        }
    }

    Box(
        modifier = Modifier
            .size(110.dp)
            .testTag(testTag)
            .pointerInput(testTag, maxRadiusPx) {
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
                    GameInputManager.markTouchActive()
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
            val radius = size.minDimension / 2f - 4f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(bgColor.copy(alpha = 0.55f), bgColor.copy(alpha = 0.86f))
                ),
                radius = radius,
                center = center
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.68f),
                radius = radius,
                center = center,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
            )
            // Subtle N/S/E/W reticle pips inside the outer ring
            val pipOffset = radius - 10f
            val pipColor = accentColor.copy(alpha = 0.45f)
            drawCircle(color = pipColor, radius = 3f, center = Offset(center.x, center.y - pipOffset))
            drawCircle(color = pipColor, radius = 3f, center = Offset(center.x, center.y + pipOffset))
            drawCircle(color = pipColor, radius = 3f, center = Offset(center.x - pipOffset, center.y))
            drawCircle(color = pipColor, radius = 3f, center = Offset(center.x + pipOffset, center.y))

            drawCircle(
                color = accentColor,
                radius = knobRadiusPx,
                center = center + knobOffset
            )
            drawCircle(
                color = Color.White.copy(alpha = 0.35f),
                radius = knobRadiusPx,
                center = center + knobOffset,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2f)
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.85f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
private fun JoinActiveBattlesDialog(
    wizard: WizardSave,
    openBattlesState: UiState<List<CoopDuelBattle>>,
    onJoinBattle: (CoopDuelBattle) -> Unit,
    onDismiss: () -> Unit
) {
    ArcaneLandscapeDialog(
        title = "Join Active Battles (Co-op & 4v4 PvP)",
        onDismissRequest = onDismiss,
        footer = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Close") }
        }
    ) {
        when (openBattlesState) {
            UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Scanning the Spiral for active Duel Circles...", style = MaterialTheme.typography.bodyMedium)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(openBattlesState.message, color = MaterialTheme.colorScheme.error)
            }
            is UiState.Success -> {
                val joinable = openBattlesState.data.filter {
                    it.isActiveAndFresh() &&
                        it.joinable &&
                        it.participantIds.size < it.maxPlayers &&
                        !it.participantIds.contains(wizard.userId)
                }
                if (joinable.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        EmptyStateCard(
                            title = "No Open Battles to Join",
                            subtitle = "Start a duel, enter a Gauntlet, or host a 4v4 Castle PvP match from your Dorm Sigil!"
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 300.dp),
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        gridItems(joinable, key = { it.id }) { battle ->
                            val enemySchool = battle.enemyMagicSchool
                            val subLine = if (battle.isPvp) {
                                "4v4 PvP • Alpha ${battle.teamCount(0)}/4 vs Omega ${battle.teamCount(1)}/4 (You join Team ${if (battle.nextAlternatingTeamIndex() == 0) "Alpha" else "Omega"})"
                            } else {
                                "${battle.participantIds.size}/${battle.maxPlayers} Wizards • ${battle.enemyHp}/${battle.enemyMaxHp} Enemy HP"
                            }
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, if (battle.isPvp) ManaCyan else enemySchool.accentColor.copy(alpha = 0.7f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                        Text(
                                            text = (if (battle.isPvp) "Castle 4v4 PvP: " else "") + battle.enemyName + if (battle.enemyIsBoss) " (Boss)" else "",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (battle.isPvp) ManaCyan else enemySchool.accentColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Host: ${battle.hostName} • ${battle.zoneName} • Round ${battle.round}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = subLine,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ManaCyan
                                        )
                                    }
                                    Button(
                                        onClick = { onJoinBattle(battle) },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("join_battle_${battle.id}")
                                    ) {
                                        Text("Join")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GauntletsAndBountiesDialog(
    wizard: WizardSave,
    onStartGauntlet: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val todayUtc = SpellCatalog.utcTodayString()
    val dailyBounties = remember(todayUtc) { SpellCatalog.dailyBountiesForDate(todayUtc) }
    ArcaneLandscapeDialog(
        title = "Dungeon Gauntlets & Daily Bounties",
        onDismissRequest = onDismiss,
        headerAction = {
            ArcaneStatusPill(text = "$todayUtc UTC", color = ManaCyan)
        },
        footer = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Close") }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Left Pane: Co-op 3-Room Dungeon Gauntlets
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "gauntlet_sec") {
                    Text(
                        text = "Linked 3-Room Gauntlets",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = AstralGold
                    )
                }
                items(SpellCatalog.gauntletCatalog, key = { it.id }) { gauntlet ->
                    val rewardReagentsText = gauntlet.rewardReagents.entries.joinToString(", ") { (rId, cnt) ->
                        "${cnt}x ${SpellCatalog.getReagent(rId).name}"
                    }
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        border = BorderStroke(1.dp, gauntlet.school.accentColor.copy(alpha = 0.75f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(gauntlet.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = gauntlet.school.accentColor)
                                Text(gauntlet.subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(
                                    text = "+${gauntlet.bonusXp} XP • +${gauntlet.bonusGold}g • $rewardReagentsText + Sovereign Pin",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AstralGold
                                )
                            }
                            Button(
                                onClick = { onStartGauntlet(gauntlet.id) },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("start_${gauntlet.id}_button")
                            ) {
                                Text("Enter")
                            }
                        }
                    }
                }
            }

            // Right Pane: Daily Boss Bounties
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item(key = "bounty_sec") {
                    Text(
                        text = "Daily Boss Bounties",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ManaCyan
                    )
                }
                items(dailyBounties, key = { it.id }) { bounty ->
                    val claimed = wizard.dailyBountyDate == todayUtc && wizard.claimedBountyIds.contains(bounty.id)
                    val reagent = SpellCatalog.getReagent(bounty.rewardReagentId)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(1.dp, if (claimed) LifeEmerald else reagent.school.accentColor.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text("${bounty.title} (${bounty.targetZone.displayName})", style = MaterialTheme.typography.titleSmall, color = reagent.school.accentColor)
                                Text("+${bounty.rewardXp} XP • +${bounty.rewardGold}g • +${bounty.rewardReagentCount}x ${reagent.name}", style = MaterialTheme.typography.bodySmall, color = AstralGold)
                            }
                            Spacer(Modifier.width(8.dp))
                            ArcaneStatusPill(
                                text = if (claimed) "CLAIMED" else "HUNT",
                                color = if (claimed) LifeEmerald else ManaCyan
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CastlePvpSigilDialog(
    openPvpBattles: List<CoopDuelBattle>,
    onHostPvp: () -> Unit,
    onJoinPvp: (CoopDuelBattle) -> Unit,
    onDismiss: () -> Unit
) {
    ArcaneLandscapeDialog(
        title = "Castle 4v4 PvP Dueling Sigil",
        onDismissRequest = onDismiss,
        titleColor = ManaCyan,
        borderColor = ManaCyan.copy(alpha = 0.65f),
        widthFraction = 0.78f,
        maxWidth = 680.dp,
        heightFraction = 0.78f,
        footer = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Close") }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Up to 4 wizards per side (Team Alpha vs Team Omega). Each new challenger automatically alternates sides as they join!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Button(
                onClick = onHostPvp,
                colors = ButtonDefaults.buttonColors(containerColor = ManaCyan, contentColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("host_castle_pvp_button")
            ) {
                Text("Host New 4v4 Castle PvP Battle")
            }
            if (openPvpBattles.isNotEmpty()) {
                Text("Open Castle PvP Matches:", style = MaterialTheme.typography.labelLarge, color = AstralGold)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 260.dp),
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    gridItems(openPvpBattles, key = { it.id }) { b ->
                        val nextSide = if (b.nextAlternatingTeamIndex() == 0) "Alpha" else "Omega"
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, ManaCyan)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${b.hostName}'s 4v4 Arena", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        text = "Alpha ${b.teamCount(0)}/4 vs Omega ${b.teamCount(1)}/4 • Team $nextSide",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ManaCyan
                                    )
                                }
                                Button(
                                    onClick = { onJoinPvp(b) },
                                    modifier = Modifier.heightIn(min = 44.dp)
                                ) { Text("Join") }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FriendsAndTeleportDialog(
    myUid: String,
    publicWizardsState: UiState<List<PublicWizard>>,
    friendshipsState: UiState<List<Friendship>>,
    onSendFriendRequest: (PublicWizard) -> Unit,
    onRespondFriendRequest: (String, Boolean) -> Unit,
    onUnfriend: (String) -> Unit,
    onTeleportToFriend: (PublicWizard) -> Unit,
    onDismiss: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val publicList = (publicWizardsState as? UiState.Success)?.data.orEmpty()
    val publicByUid = remember(publicList) { publicList.associateBy { it.userId } }
    val allFriendships = (friendshipsState as? UiState.Success)?.data.orEmpty()
    val pendingIncoming = remember(allFriendships, myUid) {
        allFriendships.filter { it.status == "pending" && it.recipientId == myUid }
    }
    val accepted = remember(allFriendships, myUid) {
        allFriendships.filter { it.status == "accepted" }
    }
    val acceptedFriendUids = remember(accepted, myUid) {
        accepted.map { if (it.requesterId == myUid) it.recipientId else it.requesterId }.toSet()
    }
    val pendingFriendUids = remember(allFriendships, myUid) {
        allFriendships.filter { it.status == "pending" }
            .map { if (it.requesterId == myUid) it.recipientId else it.requesterId }
            .toSet()
    }
    val filteredOthers = remember(publicList, myUid, searchQuery) {
        val q = searchQuery.trim().lowercase()
        publicList.filter { w ->
            w.userId != myUid && (q.isEmpty() || w.wizardName.lowercase().contains(q) || w.currentZone.lowercase().contains(q))
        }
    }

    ArcaneLandscapeDialog(
        title = "Friends List & Wizard Teleport",
        onDismissRequest = onDismiss,
        headerAction = {
            ArcaneStatusPill(text = "${accepted.size} Friends", color = LifeEmerald)
        },
        footer = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text("Close") }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { if (it.length <= 40) searchQuery = it },
                placeholder = { Text("Search wizards or zones...") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("friends_search_input")
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 300.dp),
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pendingIncoming.isNotEmpty()) {
                    item(key = "hdr_pending", span = { GridItemSpan(maxLineSpan) }) {
                        Text("Incoming Friend Requests (${pendingIncoming.size})", style = MaterialTheme.typography.titleSmall, color = AstralGold)
                    }
                    gridItems(pendingIncoming, key = { "req_${it.id}" }) { fr ->
                        val school = MagicSchool.fromRaw(fr.requesterSchool)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, school.accentColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(fr.requesterName, style = MaterialTheme.typography.titleSmall, color = school.accentColor)
                                    Text("${school.displayName} Wizard wants to be friends", style = MaterialTheme.typography.bodySmall)
                                }
                                IconButton(onClick = { onRespondFriendRequest(fr.id, true) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Check, contentDescription = "Accept Friend", tint = LifeEmerald)
                                }
                                IconButton(onClick = { onRespondFriendRequest(fr.id, false) }, modifier = Modifier.size(48.dp)) {
                                    Icon(Icons.Filled.Close, contentDescription = "Decline Friend", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }

                item(key = "hdr_friends", span = { GridItemSpan(maxLineSpan) }) {
                    Text("Your Friends (${accepted.size})", style = MaterialTheme.typography.titleSmall, color = LifeEmerald)
                }
                if (accepted.isEmpty()) {
                    item(key = "empty_friends", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "No friends added yet. Add a Wizard below to teleport directly to their zone!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    gridItems(accepted, key = { "fr_${it.id}" }) { fr ->
                        val isRequester = fr.requesterId == myUid
                        val friendUid = if (isRequester) fr.recipientId else fr.requesterId
                        val friendName = if (isRequester) fr.recipientName else fr.requesterName
                        val friendSchool = MagicSchool.fromRaw(if (isRequester) fr.recipientSchool else fr.requesterSchool)
                        val pub = publicByUid[friendUid]
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(30.dp)
                                            .clip(CircleShape)
                                            .background(friendSchool.primaryColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = pub?.level?.toString() ?: friendSchool.displayName.take(1),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pub?.wizardName ?: friendName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = friendSchool.accentColor)
                                        Text(
                                            text = if (pub != null) "${friendSchool.displayName} • ${pub.currentZone}" else "${friendSchool.displayName} • Offline",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (pub != null) ManaCyan else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TextButton(
                                        onClick = { onUnfriend(fr.id) },
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Text("Remove", color = MaterialTheme.colorScheme.error)
                                    }
                                    Button(
                                        onClick = { if (pub != null) onTeleportToFriend(pub) },
                                        enabled = pub != null,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = ManaCyan, contentColor = Color.White),
                                        modifier = Modifier
                                            .heightIn(min = 42.dp)
                                            .testTag("teleport_friend_$friendUid")
                                    ) {
                                        Icon(Icons.Filled.Bolt, contentDescription = "Teleport", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Teleport", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "hdr_realm", span = { GridItemSpan(maxLineSpan) }) {
                    Text("Wizards in the Realm (${filteredOthers.size})", style = MaterialTheme.typography.titleSmall, color = ManaCyan)
                }
                if (filteredOthers.isEmpty()) {
                    item(key = "empty_realm", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "No other wizards currently listed.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    gridItems(filteredOthers, key = { "pub_${it.userId}" }) { w ->
                        val isFriend = acceptedFriendUids.contains(w.userId)
                        val isPending = pendingFriendUids.contains(w.userId)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, w.magicSchool.primaryColor.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(w.magicSchool.primaryColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${w.level}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(w.wizardName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = w.magicSchool.accentColor)
                                    Text("${w.magicSchool.displayName} • ${w.currentZone}", style = MaterialTheme.typography.bodySmall)
                                }
                                when {
                                    isFriend -> {
                                        ArcaneStatusPill(text = "Friend", color = LifeEmerald)
                                    }
                                    isPending -> {
                                        ArcaneStatusPill(text = "Pending", color = AstralGold)
                                    }
                                    else -> {
                                        OutlinedButton(
                                            onClick = { onSendFriendRequest(w) },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier
                                                .heightIn(min = 44.dp)
                                                .testTag("add_friend_${w.userId}")
                                        ) {
                                            Icon(Icons.Filled.PersonAdd, contentDescription = "Add Friend", modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Add Friend", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

