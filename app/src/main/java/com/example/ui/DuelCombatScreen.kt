package com.example.ui

import android.opengl.GLSurfaceView
import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Chair
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.combat.CombatantState
import com.example.combat.DuelPhase
import com.example.combat.DuelState
import com.example.combat.WillCastSlotState
import com.example.input.GameActionEvent
import com.example.input.GameInputManager
import com.example.input.InputSource
import com.example.model.GearItem
import com.example.model.GearRarity
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.SpellKind
import com.example.ui.theme.AstralGold
import com.example.ui.theme.HealthCrimson
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import com.example.world3d.NameplateKind
import com.example.world3d.ProjectedNameplate
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldGameState
import kotlinx.coroutines.delay

@Composable
fun DuelCombatScreen(
    duel: DuelState,
    worldState: WorldGameState,
    onSelectCard: (Int) -> Unit,
    onTargetEnemy: (Int) -> Unit,
    onTargetAlly: (String) -> Unit = {},
    onUseWillCast: (String, Int?, String?) -> Unit = { _, _, _ -> },
    onToggleDiscard: () -> Unit,
    onDrawTreasureCard: () -> Unit,
    onPassTurn: () -> Unit,
    onCancelSubmittedSpell: () -> Unit = {},
    onForceResolveRound: () -> Unit = {},
    onAdvanceGauntletRoom: () -> Unit = {},
    onEquipGear: (GearItem) -> Unit,
    onExitDuel: (Boolean) -> Unit,
    isAudioMuted: Boolean = false,
    onToggleAudioMute: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    isSettingsOpen: Boolean = false
) {
    BackHandler {
        onExitDuel(duel.phase != DuelPhase.VICTORY)
    }

    var impactVisible by remember { mutableStateOf(false) }
    var sidePopupVisible by remember { mutableStateOf(false) }
    var joinLogPopupVisible by remember { mutableStateOf(false) }
    var joinLogText by remember { mutableStateOf<String?>(null) }
    var selectedWillCastId by remember { mutableStateOf<String?>(null) }
    var selectedEnemyTargetIdx by remember { mutableIntStateOf(0) }
    var nameplates by remember { mutableStateOf<List<ProjectedNameplate>>(emptyList()) }
    val latestFx = duel.lastFx
    val topLog = duel.combatLog.firstOrNull()
    val activeInputSource by GameInputManager.activeInputSource.collectAsStateWithLifecycle()
    val duelFocusRequester = remember { FocusRequester() }

    val selectedCard = duel.selectedHandIndex?.let { duel.hand.getOrNull(it) }
    val selectedWillCast = selectedWillCastId?.let { wcId -> duel.willCastSlots.firstOrNull { it.id == wcId } }
    val previewSpell: SpellDef? = when {
        duel.phase != DuelPhase.PLANNING || duel.discardMode -> null
        selectedWillCast != null -> selectedWillCast.spell
        selectedCard != null -> selectedCard
        else -> null
    }
    val activeSelectionKind: SpellKind? = previewSpell?.kind
    val selectingSupport = activeSelectionKind?.isFriendlySupport == true
    val selectingOffensive = activeSelectionKind?.isOffensiveOrDebuff == true

    LaunchedEffect(duel.enemies) {
        val currentTarget = duel.enemies.getOrNull(selectedEnemyTargetIdx)
        if (currentTarget == null || !currentTarget.isAlive) {
            selectedEnemyTargetIdx = duel.enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
        }
    }

    LaunchedEffect(duel.selectedHandIndex, duel.phase) {
        if (duel.selectedHandIndex != null || duel.phase != DuelPhase.PLANNING) {
            selectedWillCastId = null
        }
    }

    LaunchedEffect(duel.phase, isSettingsOpen) {
        if (!isSettingsOpen) {
            runCatching { duelFocusRequester.requestFocus() }
        }
    }

    val latestDuel by rememberUpdatedState(duel)
    val latestSettingsOpen by rememberUpdatedState(isSettingsOpen)
    val latestWillCastId by rememberUpdatedState(selectedWillCastId)
    val latestEnemyTargetIdx by rememberUpdatedState(selectedEnemyTargetIdx)

    fun cycleTarget(delta: Int) {
        val enemies = latestDuel.enemies
        val living = enemies.mapIndexedNotNull { idx, e -> if (e.isAlive) idx else null }
        if (living.isEmpty()) return
        val curPos = living.indexOf(latestEnemyTargetIdx).let { if (it < 0) 0 else it }
        val nextPos = (curPos + delta + living.size) % living.size
        selectedEnemyTargetIdx = living[nextPos]
    }

    fun cycleCard(delta: Int) {
        val d = latestDuel
        if (d.phase != DuelPhase.PLANNING || d.hand.isEmpty()) return
        val size = d.hand.size
        val cur = d.selectedHandIndex
        val next = when {
            cur == null && delta >= 0 -> 0
            cur == null -> size - 1
            else -> (cur + delta + size) % size
        }
        onSelectCard(next)
    }

    fun triggerCardSlot(slotIdx: Int) {
        val d = latestDuel
        if (d.phase != DuelPhase.PLANNING) return
        val spell = d.hand.getOrNull(slotIdx) ?: return
        val playable = d.discardMode || d.player.availablePipsFor(spell.school) >= spell.pipCost
        if (!playable) return
        if (d.discardMode) {
            onSelectCard(slotIdx)
            return
        }
        if (d.selectedHandIndex == slotIdx) {
            if (spell.kind.isFriendlySupport) {
                onTargetAlly(d.player.id)
            } else {
                val target = if (d.enemies.getOrNull(latestEnemyTargetIdx)?.isAlive == true) {
                    latestEnemyTargetIdx
                } else {
                    d.enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
                }
                onTargetEnemy(target)
            }
        } else {
            onSelectCard(slotIdx)
        }
    }

    fun confirmSelectionOrEndAction() {
        val d = latestDuel
        if (d.phase == DuelPhase.VICTORY || d.phase == DuelPhase.DEFEAT) {
            val hasNextGauntlet = d.phase == DuelPhase.VICTORY &&
                d.gauntletId.isNotBlank() &&
                d.gauntletStage in 1 until d.gauntletTotalStages
            if (hasNextGauntlet) onAdvanceGauntletRoom() else onExitDuel(false)
            return
        }
        if (d.phase != DuelPhase.PLANNING) return

        val wcId = latestWillCastId
        if (wcId != null) {
            val wc = d.willCastSlots.firstOrNull { it.id == wcId }
            selectedWillCastId = null
            if (wc != null && wc.spell.kind.isFriendlySupport) {
                onUseWillCast(wcId, null, d.player.id)
            } else {
                val target = if (d.enemies.getOrNull(latestEnemyTargetIdx)?.isAlive == true) {
                    latestEnemyTargetIdx
                } else {
                    d.enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
                }
                onUseWillCast(wcId, target, null)
            }
            return
        }

        val sel = d.selectedHandIndex
        if (sel == null) {
            val firstPlayable = d.hand.indexOfFirst { d.player.availablePipsFor(it.school) >= it.pipCost }
            if (firstPlayable >= 0) {
                onSelectCard(firstPlayable)
            }
            return
        }
        val spell = d.hand.getOrNull(sel) ?: return
        if (d.discardMode) {
            onSelectCard(sel)
        } else if (spell.kind.isFriendlySupport) {
            onTargetAlly(d.player.id)
        } else {
            val target = if (d.enemies.getOrNull(latestEnemyTargetIdx)?.isAlive == true) {
                latestEnemyTargetIdx
            } else {
                d.enemies.indexOfFirst { it.isAlive }.coerceAtLeast(0)
            }
            onTargetEnemy(target)
        }
    }

    fun cancelOrBackAction() {
        val d = latestDuel
        when {
            d.phase == DuelPhase.WAITING_TEAMMATES && d.hasOtherPlayersInBattle -> onCancelSubmittedSpell()
            d.discardMode -> onToggleDiscard()
            latestWillCastId != null -> selectedWillCastId = null
            else -> d.selectedHandIndex?.let { onSelectCard(it) }
        }
    }

    LaunchedEffect(Unit) {
        GameInputManager.actions.collect { action ->
            if (latestSettingsOpen) return@collect
            when (action) {
                is GameActionEvent.CycleCard -> cycleCard(action.delta)
                is GameActionEvent.CycleTarget -> cycleTarget(action.delta)
                is GameActionEvent.SelectCardSlot -> triggerCardSlot(action.index)
                GameActionEvent.ConfirmCast -> confirmSelectionOrEndAction()
                GameActionEvent.PassTurn -> if (latestDuel.phase == DuelPhase.PLANNING) onPassTurn()
                GameActionEvent.DrawTreasure -> {
                    if (latestDuel.phase == DuelPhase.PLANNING && latestDuel.treasureDeck.isNotEmpty()) {
                        onDrawTreasureCard()
                    }
                }
                GameActionEvent.CancelOrBack -> cancelOrBackAction()
                else -> Unit
            }
        }
    }

    LaunchedEffect(worldState) {
        while (true) {
            withFrameNanos {
                nameplates = worldState.projectedNameplates
            }
            delay(16L)
        }
    }

    LaunchedEffect(topLog, latestFx?.eventId) {
        if (topLog.isNullOrBlank()) {
            joinLogPopupVisible = false
            return@LaunchedEffect
        }
        if (latestFx != null && topLog == latestFx.summaryText) {
            joinLogPopupVisible = false
            return@LaunchedEffect
        }
        joinLogText = topLog
        joinLogPopupVisible = true
        delay(2200L)
        joinLogPopupVisible = false
    }

    LaunchedEffect(latestFx?.eventId) {
        impactVisible = false
        val fx = latestFx
        if (fx == null) {
            sidePopupVisible = false
            return@LaunchedEffect
        }
        sidePopupVisible = true
        val isProjectedStrike = !fx.fizzled && fx.spellKind in listOf(
            SpellKind.DAMAGE,
            SpellKind.AOE_DAMAGE,
            SpellKind.DOT,
            SpellKind.DRAIN,
            SpellKind.TRAP,
            SpellKind.WEAKNESS
        )
        val targetP = when {
            fx.fizzled -> 0.45f
            isProjectedStrike -> 0.62f
            else -> 0.56f
        }
        val maxWaitMs = when {
            fx.fizzled -> 750L
            isProjectedStrike -> 1320L
            else -> 1120L
        }
        val startMs = System.currentTimeMillis()
        while (true) {
            val elapsed = System.currentTimeMillis() - startMs
            if (elapsed >= maxWaitMs) break
            if (elapsed >= 120L && (!worldState.duelAnimActive || worldState.duelAnimProgress >= targetP)) break
            delay(20L)
        }
        impactVisible = true
        delay(if (fx.fizzled) 650L else 950L)
        impactVisible = false
        delay(220L)
        sidePopupVisible = false
    }

    val enemyTargetImpact = impactVisible && latestFx != null && (
        (!latestFx.fizzled && latestFx.fromPlayer && latestFx.spellKind in listOf(
            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN, SpellKind.TRAP, SpellKind.WEAKNESS
        )) || (!latestFx.fromPlayer && !latestFx.fizzled && latestFx.spellKind in listOf(
            SpellKind.HEAL, SpellKind.HOT, SpellKind.BLADE, SpellKind.SHIELD
        ))
    )
    val playerTargetImpact = impactVisible && latestFx != null && (
        (!latestFx.fizzled && !latestFx.fromPlayer && latestFx.spellKind in listOf(
            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN, SpellKind.TRAP, SpellKind.WEAKNESS
        )) || (latestFx.fromPlayer && !latestFx.fizzled && latestFx.spellKind in listOf(
            SpellKind.HEAL, SpellKind.HOT, SpellKind.BLADE, SpellKind.SHIELD
        ))
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .focusRequester(duelFocusRequester)
            .focusable()
            .onKeyEvent { ev ->
                if (isSettingsOpen || ev.type != KeyEventType.KeyDown || ev.nativeKeyEvent.repeatCount > 0) {
                    return@onKeyEvent false
                }
                val kc = ev.nativeKeyEvent.keyCode
                when (kc) {
                    in AndroidKeyEvent.KEYCODE_1..AndroidKeyEvent.KEYCODE_7 -> {
                        GameInputManager.markKeyboardMouseActive()
                        triggerCardSlot(kc - AndroidKeyEvent.KEYCODE_1)
                        true
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT, AndroidKeyEvent.KEYCODE_A -> {
                        GameInputManager.markKeyboardMouseActive()
                        cycleCard(-1)
                        true
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT, AndroidKeyEvent.KEYCODE_D -> {
                        GameInputManager.markKeyboardMouseActive()
                        cycleCard(1)
                        true
                    }
                    AndroidKeyEvent.KEYCODE_TAB, AndroidKeyEvent.KEYCODE_DPAD_DOWN -> {
                        GameInputManager.markKeyboardMouseActive()
                        cycleTarget(1)
                        true
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_UP -> {
                        GameInputManager.markKeyboardMouseActive()
                        cycleTarget(-1)
                        true
                    }
                    AndroidKeyEvent.KEYCODE_SPACE, AndroidKeyEvent.KEYCODE_ENTER, AndroidKeyEvent.KEYCODE_F -> {
                        GameInputManager.markKeyboardMouseActive()
                        confirmSelectionOrEndAction()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_P -> {
                        GameInputManager.markKeyboardMouseActive()
                        if (duel.phase == DuelPhase.PLANNING) onPassTurn()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_T -> {
                        GameInputManager.markKeyboardMouseActive()
                        if (duel.phase == DuelPhase.PLANNING && duel.treasureDeck.isNotEmpty()) {
                            onDrawTreasureCard()
                        }
                        true
                    }
                    AndroidKeyEvent.KEYCODE_DEL -> {
                        GameInputManager.markKeyboardMouseActive()
                        cancelOrBackAction()
                        true
                    }
                    else -> false
                }
            }
    ) {
        // Live 3D Duel Circle Stage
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

        // Subtle vignette for HUD legibility while keeping the 3D stage clear
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.58f),
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.85f)
                        )
                    )
                )
        )

        // Overhead 3D Projected Nameplates (Players, Teammates & Enemy)
        if (nameplates.isNotEmpty() && duel.phase != DuelPhase.VICTORY && duel.phase != DuelPhase.DEFEAT) {
            ProjectedNameplateOverlay(nameplates = nameplates)
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP LANDSCAPE ROW: Round Badge + Compact Enemy Strip + Flee Button
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "Rd ${duel.round}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                    if (duel.phase == DuelPhase.PLANNING || duel.phase == DuelPhase.WAITING_TEAMMATES) {
                        val timerSec = duel.turnSecondsRemaining ?: 30
                        val urgent = timerSec <= 10
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (urgent) HealthCrimson.copy(alpha = 0.94f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                            border = BorderStroke(
                                width = 1.5.dp,
                                color = if (urgent) Color.White else ManaCyan.copy(alpha = 0.9f)
                            ),
                            modifier = Modifier.testTag("turn_timer_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.HourglassTop,
                                    contentDescription = "Turn timer",
                                    tint = if (urgent) Color.White else ManaCyan,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${timerSec}s",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (urgent) Color.White else ManaCyan
                                )
                            }
                        }
                    }
                }

                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    itemsIndexed(duel.enemies) { idx, enemy ->
                        val targetHighlight = enemy.isAlive &&
                            duel.phase == DuelPhase.PLANNING &&
                            (selectingOffensive || (activeInputSource != InputSource.TOUCH && idx == selectedEnemyTargetIdx))
                        val isEnemyFlashing = enemyTargetImpact && latestFx.fromPlayer && !latestFx.isHeal &&
                            (latestFx.spellKind == SpellKind.AOE_DAMAGE || idx == latestFx.targetSlot)
                        CombatantPlate(
                            combatant = enemy,
                            isTargetedHighlight = targetHighlight,
                            isHitFlashing = isEnemyFlashing,
                            compact = true,
                            onClick = {
                                if (duel.phase == DuelPhase.PLANNING && enemy.isAlive) {
                                    selectedEnemyTargetIdx = idx
                                    val wcId = selectedWillCastId
                                    if (wcId != null) {
                                        if (!selectingSupport) selectedWillCastId = null
                                        onUseWillCast(wcId, idx, null)
                                    } else if (duel.selectedHandIndex != null) {
                                        onTargetEnemy(idx)
                                    }
                                }
                            },
                            modifier = Modifier
                                .widthIn(
                                    min = 122.dp,
                                    max = if (duel.enemies.size == 1) 232.dp else 164.dp
                                )
                                .alpha(if (enemy.isAlive) 1f else 0.55f)
                                .testTag("enemy_plate_$idx")
                        )
                    }
                }

                OutlinedButton(
                    onClick = onToggleAudioMute,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("duel_audio_mute_button")
                ) {
                    Icon(
                        imageVector = if (isAudioMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = if (isAudioMuted) "Unmute audio" else "Mute audio",
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = onOpenSettings,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("duel_settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Open Settings",
                        modifier = Modifier.size(16.dp)
                    )
                }

                OutlinedButton(
                    onClick = { onExitDuel(true) },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("flee_duel_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                        contentDescription = "Flee Duel",
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                    Text("Flee", fontSize = 11.sp)
                }
            }

            if (duel.isTrainingDummy) {
                val roundsElapsed = duel.round.coerceAtLeast(1)
                val dpr = duel.totalDamageDealt / roundsElapsed
                val procPct = if (duel.mayCastRolls > 0) (duel.mayCastProcs * 100) / duel.mayCastRolls else 0
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                    border = BorderStroke(1.2.dp, AstralGold.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("training_dummy_dps_card")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "SPARRING DPS METER • Total ${duel.totalDamageDealt} Dmg • DPR $dpr/rd • Peak ${duel.peakHitDamage}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AstralGold
                            )
                            Text(
                                text = "May-Cast Procs: ${duel.mayCastProcs}/${duel.mayCastRolls} ($procPct%) • Dummy auto-resets HP",
                                style = MaterialTheme.typography.labelSmall,
                                color = ManaCyan
                            )
                        }
                        OutlinedButton(
                            onClick = { onExitDuel(false) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 38.dp)
                                .testTag("end_sparring_button")
                        ) {
                            Text("End Sparring", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                        }
                    }
                }
            } else if (duel.gauntletId.isNotBlank()) {
                val gauntletTitle = SpellCatalog.getGauntlet(duel.gauntletId)?.title ?: "Dungeon Gauntlet"
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, AstralGold.copy(alpha = 0.75f)),
                    modifier = Modifier.testTag("gauntlet_stage_banner")
                ) {
                    Text(
                        text = "$gauntletTitle • Chamber ${duel.gauntletStage}/${duel.gauntletTotalStages}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = AstralGold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            } else if (duel.isPvp) {
                val allyTeamLabel = if (duel.myTeamIndex == 0) "Team Alpha" else "Team Omega"
                val oppTeamLabel = if (duel.myTeamIndex == 0) "Team Omega" else "Team Alpha"
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.75f)),
                    modifier = Modifier.testTag("castle_pvp_banner")
                ) {
                    Text(
                        text = "CASTLE 4v4 PVP • $allyTeamLabel (${duel.teammates.size}/4) vs $oppTeamLabel (${duel.opposingWizards.size.coerceAtLeast(duel.enemies.size)}/4)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = ManaCyan,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // CO-OP PARTY STRIP (up to 4 wizards at the Duel Circle)
            if (duel.teammates.size > 1) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    itemsIndexed(duel.teammates) { _, tm ->
                        val isMe = tm.userId == duel.player.id
                        val isHit = playerTargetImpact && !latestFx.fromPlayer && !latestFx.isHeal &&
                            (latestFx.spellKind == SpellKind.AOE_DAMAGE || tm.slotIndex == latestFx.targetSlot)
                        val isAllyTargetHighlight = duel.phase == DuelPhase.PLANNING && tm.combatant.isAlive && selectingSupport
                        val borderColor = when {
                            isHit -> HealthCrimson
                            isAllyTargetHighlight -> LifeEmerald
                            tm.hasSubmittedAction -> LifeEmerald
                            isMe -> AstralGold
                            else -> tm.combatant.school.accentColor.copy(alpha = 0.7f)
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = when {
                                isHit -> HealthCrimson.copy(alpha = 0.30f)
                                isAllyTargetHighlight -> LifeEmerald.copy(alpha = 0.22f)
                                else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.86f)
                            },
                            border = BorderStroke(if (isMe || isHit || isAllyTargetHighlight) 2.dp else 1.dp, borderColor),
                            modifier = Modifier
                                .clickable(enabled = duel.phase == DuelPhase.PLANNING && tm.combatant.isAlive) {
                                    val wcId = selectedWillCastId
                                    if (wcId != null) {
                                        if (selectingSupport) selectedWillCastId = null
                                        onUseWillCast(wcId, null, tm.userId)
                                    } else if (duel.selectedHandIndex != null) {
                                        onTargetAlly(tm.userId)
                                    }
                                }
                                .testTag("party_member_chip_${tm.slotIndex}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(tm.combatant.school.primaryColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tm.combatant.school.displayName.take(1),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                                Column {
                                    Text(
                                        text = if (isMe) "${tm.combatant.name} (You)" else tm.combatant.name,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (!tm.combatant.isAlive) "Defeated" else "${tm.combatant.hp}/${tm.combatant.maxHp} HP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (!tm.combatant.isAlive) HealthCrimson else LifeEmerald
                                    )
                                }
                                Icon(
                                    imageVector = if (tm.hasSubmittedAction) Icons.Filled.CheckCircle else Icons.Filled.HourglassTop,
                                    contentDescription = if (tm.hasSubmittedAction) "Action Locked" else "Choosing Spell",
                                    tint = if (tm.hasSubmittedAction) LifeEmerald else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }

            // LOWER-CENTER: Planning Prompt / Waiting Teammates Chip (keeps dead center clean for Turn Timer)
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val selectedIdx = duel.selectedHandIndex
                if (duel.phase == DuelPhase.WAITING_TEAMMATES) {
                    val secSuffix = duel.turnSecondsRemaining?.let { " • Auto-pass ${it}s" } ?: ""
                    val hasOtherWizards = duel.hasOtherPlayersInBattle
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.86f),
                        border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.7f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.HourglassTop,
                                contentDescription = "Waiting for other wizards",
                                tint = ManaCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = (duel.waitingSummary ?: "Spell locked! Waiting for other wizards...") + secSuffix,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (hasOtherWizards) {
                                OutlinedButton(
                                    onClick = onCancelSubmittedSpell,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("cancel_chosen_spell_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Close,
                                        contentDescription = "Cancel Chosen Spell",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cancel Spell", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (duel.hostId == duel.player.id && hasOtherWizards) {
                                Button(
                                    onClick = onForceResolveRound,
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("force_resolve_round_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = "Resolve Round Now",
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Cast Now", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                } else if (duel.phase == DuelPhase.PLANNING && duel.discardMode) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.8f)),
                        modifier = Modifier.testTag("discard_mode_banner")
                    ) {
                        Text(
                            text = "Discard Mode: Tap any card in hand to discard it.",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                } else if (previewSpell != null) {
                    val isWillCastPreview = selectedWillCast != null && selectedCard == null
                    val targetHint = when {
                        previewSpell.kind == SpellKind.AOE_DAMAGE -> "All Enemies"
                        previewSpell.kind.isFriendlySupport && duel.teammates.size > 1 -> "1 Ally / Self"
                        previewSpell.kind.isFriendlySupport -> "Self"
                        else -> "1 Enemy"
                    }
                    val actionPrompt = when {
                        isWillCastPreview && previewSpell.kind.isFriendlySupport -> "Tap yourself/teammate or tap badge again"
                        isWillCastPreview -> "Tap enemy or tap badge again"
                        previewSpell.kind.isFriendlySupport -> "Tap ally/self or tap card again"
                        else -> "Tap enemy or tap card again"
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                        border = BorderStroke(1.2.dp, previewSpell.school.accentColor.copy(alpha = 0.85f)),
                        modifier = Modifier
                            .widthIn(max = 540.dp)
                            .testTag("selected_spell_info_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.weight(1f, fill = false)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(previewSpell.school.primaryColor),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = previewSpell.school.displayName.take(1),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = previewSpell.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (isWillCastPreview || previewSpell.isTreasureCard || previewSpell.isGearOnly) {
                                        Text(
                                            text = when {
                                                isWillCastPreview -> "WILL-CAST"
                                                previewSpell.isTreasureCard -> "TC"
                                                else -> "GEAR"
                                            },
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (previewSpell.isTreasureCard) AstralGold else ManaCyan
                                        )
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${previewSpell.pipCost} Pip${if (previewSpell.pipCost == 1) "" else "s"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AstralGold
                                    )
                                    Text(
                                        text = "${previewSpell.accuracy}% Acc",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ManaCyan
                                    )
                                    Text(
                                        text = targetHint,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LifeEmerald
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = previewSpell.description,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.92f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = actionPrompt,
                                    fontSize = 9.5.sp,
                                    color = previewSpell.school.accentColor,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // BOTTOM AREA: Optional Pet / Gear Will-Cast Bar + Player Controls + 7-Card Hand
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                if (duel.phase == DuelPhase.PLANNING && duel.willCastSlots.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        itemsIndexed(duel.willCastSlots) { idx, wcSlot ->
                            WillCastAbilityChip(
                                slot = wcSlot,
                                selected = selectedWillCastId == wcSlot.id,
                                enabled = wcSlot.isReady,
                                onClick = {
                                    val livingIndices = duel.enemies.mapIndexedNotNull { eIdx, e -> if (e.isAlive) eIdx else null }
                                    val isSupport = wcSlot.spell.kind.isFriendlySupport
                                    if (selectedWillCastId == wcSlot.id) {
                                        selectedWillCastId = null
                                        if (isSupport) {
                                            onUseWillCast(wcSlot.id, null, duel.player.id)
                                        } else {
                                            onUseWillCast(wcSlot.id, livingIndices.firstOrNull() ?: 0, null)
                                        }
                                    } else {
                                        selectedWillCastId = wcSlot.id
                                    }
                                },
                                modifier = Modifier.testTag("will_cast_chip_$idx")
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier.widthIn(min = 240.dp, max = 300.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CombatantPlate(
                            combatant = duel.player,
                            isTargetedHighlight = duel.phase == DuelPhase.PLANNING && duel.player.isAlive && selectingSupport,
                            isHitFlashing = playerTargetImpact && !latestFx.fromPlayer && !latestFx.isHeal,
                            onClick = {
                                if (duel.phase == DuelPhase.PLANNING) {
                                    val wcId = selectedWillCastId
                                    if (wcId != null) {
                                        if (selectingSupport) selectedWillCastId = null
                                        onUseWillCast(wcId, null, duel.player.id)
                                    } else if (duel.selectedHandIndex != null) {
                                        onTargetAlly(duel.player.id)
                                    }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("player_plate")
                        )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onPassTurn,
                            enabled = duel.phase == DuelPhase.PLANNING,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("pass_turn_button")
                        ) {
                            Icon(Icons.Filled.SkipNext, contentDescription = "Pass", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Pass", style = MaterialTheme.typography.labelSmall)
                        }

                        OutlinedButton(
                            onClick = onDrawTreasureCard,
                            enabled = duel.phase == DuelPhase.PLANNING && duel.treasureDeck.isNotEmpty(),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1.05f)
                                .height(42.dp)
                                .testTag("draw_tc_button")
                        ) {
                            Icon(Icons.Filled.Style, contentDescription = "Draw Treasure Card", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("TC (${duel.treasureDeck.size})", style = MaterialTheme.typography.labelSmall)
                        }

                        Button(
                            onClick = onToggleDiscard,
                            enabled = duel.phase == DuelPhase.PLANNING,
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (duel.discardMode) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(42.dp)
                                .testTag("discard_mode_button")
                        ) {
                            Icon(Icons.Filled.DeleteSweep, contentDescription = "Discard", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(if (duel.discardMode) "Cancel" else "Discard", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(130.dp)
                ) {
                    itemsIndexed(duel.hand) { idx, spell ->
                        val playable = duel.player.availablePipsFor(spell.school) >= spell.pipCost
                        val isSelected = duel.selectedHandIndex == idx
                        DuelSpellCard(
                            spell = spell,
                            playable = playable || duel.discardMode,
                            selected = isSelected,
                            discardMode = duel.discardMode,
                            onClick = { onSelectCard(idx) },
                            modifier = Modifier.testTag("hand_card_$idx")
                        )
                    }
                }
                }
            }
        }

        // RIGHT SIDE: Auto-Fading Joined Battle & Action Pop-ups (compact, out of center view)
        val fx = duel.lastFx
        val showSidePopups = duel.phase != DuelPhase.VICTORY && duel.phase != DuelPhase.DEFEAT
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .safeDrawingPadding()
                .padding(end = 10.dp)
                .widthIn(max = 195.dp)
        ) {
            AnimatedVisibility(
                visible = showSidePopups && joinLogPopupVisible && !joinLogText.isNullOrBlank(),
                enter = fadeIn(tween(180)) + slideInHorizontally(animationSpec = tween(200)) { it / 2 },
                exit = fadeOut(tween(420))
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.75f)),
                    modifier = Modifier.testTag("joined_battle_side_popup")
                ) {
                    Text(
                        text = joinLogText.orEmpty(),
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = showSidePopups && sidePopupVisible && fx != null,
                enter = fadeIn(tween(180)) + slideInHorizontally(animationSpec = tween(200)) { it / 2 },
                exit = fadeOut(tween(420))
            ) {
                if (fx != null) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.testTag("battle_side_popup")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (fx.fizzled) MaterialTheme.colorScheme.error.copy(alpha = 0.90f)
                            else fx.school.primaryColor.copy(alpha = 0.90f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.7f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                horizontalAlignment = Alignment.End
                            ) {
                                if (fx.fromPet || fx.summaryText.startsWith("[")) {
                                    val badge = when {
                                        fx.summaryText.startsWith("[Pet May-Cast") -> "PET MAY-CAST"
                                        fx.summaryText.startsWith("[Gear May-Cast") -> "GEAR MAY-CAST"
                                        fx.fromPet -> "PET WILL-CAST"
                                        else -> "GEAR WILL-CAST"
                                    }
                                    Text(
                                        text = badge,
                                        fontSize = 8.5.sp,
                                        lineHeight = 10.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = AstralGold,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = if (fx.fizzled) "FIZZLE!" else fx.spellName,
                                    fontSize = 11.sp,
                                    lineHeight = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = fx.summaryText,
                                    fontSize = 9.5.sp,
                                    lineHeight = 12.sp,
                                    color = Color.White.copy(alpha = 0.95f),
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = impactVisible,
                            enter = scaleIn(initialScale = 0.6f, animationSpec = tween(160)) + fadeIn(tween(120)),
                            exit = scaleOut(targetScale = 1.12f, animationSpec = tween(220)) + fadeOut(tween(220))
                        ) {
                            val badgeLabel = when {
                                fx.fizzled -> "FIZZLE!"
                                fx.isHeal -> "+${fx.amount} HP!"
                                fx.amount > 0 -> "-${fx.amount} HP!"
                                fx.spellKind == SpellKind.BLADE -> "CHARM ACTIVE!"
                                fx.spellKind == SpellKind.SHIELD -> "WARD RAISED!"
                                fx.spellKind == SpellKind.TRAP -> "TRAP SET!"
                                else -> "HEXED!"
                            }
                            val badgeColor = when {
                                fx.fizzled -> MaterialTheme.colorScheme.error
                                fx.isHeal -> LifeEmerald
                                fx.amount > 0 -> HealthCrimson
                                else -> AstralGold
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = badgeColor.copy(alpha = 0.95f),
                                border = BorderStroke(1.5.dp, Color.White)
                            ) {
                                Text(
                                    text = badgeLabel,
                                    fontSize = 11.5.sp,
                                    lineHeight = 14.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // VICTORY / DEFEAT MODAL OVERLAY
        if (duel.phase == DuelPhase.VICTORY || duel.phase == DuelPhase.DEFEAT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.84f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        2.dp,
                        if (duel.phase == DuelPhase.VICTORY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .widthIn(max = 620.dp)
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(20.dp)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val hasNextGauntletRoom = duel.phase == DuelPhase.VICTORY &&
                            duel.gauntletId.isNotBlank() &&
                            duel.gauntletStage in 1 until duel.gauntletTotalStages
                        Text(
                            text = if (duel.phase == DuelPhase.VICTORY) {
                                if (duel.isPvp) "TEAM VICTORY!" else "VICTORY!"
                            } else {
                                if (duel.isPvp) "TEAM DEFEATED" else "DEFEATED"
                            },
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (duel.phase == DuelPhase.VICTORY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = if (duel.phase == DuelPhase.VICTORY) {
                                when {
                                    duel.isPvp -> "Your ${if (duel.myTeamIndex == 0) "Team Alpha" else "Team Omega"} squad claimed the Castle Dueling Sigil!"
                                    duel.gauntletId.isNotBlank() -> {
                                        val gTitle = SpellCatalog.getGauntlet(duel.gauntletId)?.title ?: "Gauntlet"
                                        if (hasNextGauntletRoom) {
                                            "Cleared Chamber ${duel.gauntletStage}/${duel.gauntletTotalStages} of $gTitle! Ready for the next boss chamber."
                                        } else {
                                            "Conquered all ${duel.gauntletTotalStages} chambers of $gTitle! Reagents, Badge & Sovereign loot awarded!"
                                        }
                                    }
                                    duel.teammates.size > 1 && duel.enemies.size > 1 ->
                                        "Your ${duel.teammates.size}-wizard party vanquished ${duel.enemyTemplate.name} & reinforcements!"
                                    duel.teammates.size > 1 ->
                                        "Your ${duel.teammates.size}-wizard party vanquished ${duel.enemyTemplate.name}!"
                                    else -> "You vanquished ${duel.enemyTemplate.name}!"
                                }
                            } else {
                                "${duel.enemyTemplate.name} overwhelmed your wards. Head back to recover!"
                            },
                            style = MaterialTheme.typography.bodyMedium
                        )

                        val droppedGear = if (duel.phase == DuelPhase.VICTORY) {
                            duel.gearDropId?.let { SpellCatalog.getGear(it) }
                        } else null
                        val droppedFurn = if (duel.phase == DuelPhase.VICTORY) {
                            duel.furnitureDropId?.let { SpellCatalog.getFurniture(it) }
                        } else null
                        val droppedCastle = if (duel.phase == DuelPhase.VICTORY) {
                            duel.castleDropId?.let { SpellCatalog.getCastle(it) }
                        } else null

                        if (duel.phase == DuelPhase.VICTORY) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text("Rewards Earned:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("+${duel.xpReward} XP • +${duel.goldReward} Gold", style = MaterialTheme.typography.bodyMedium, color = AstralGold)
                                    duel.tcRewardId?.let { tcId ->
                                        val tc = SpellCatalog.getSpell(tcId)
                                        Text("+1 Treasure Card: ${tc.name}", style = MaterialTheme.typography.bodyMedium, color = tc.school.accentColor)
                                    }

                                    if (droppedGear != null) {
                                        val rarityColor = when (droppedGear.rarity) {
                                            GearRarity.SOVEREIGN -> ManaCyan
                                            GearRarity.MYTHIC -> AstralGold
                                            GearRarity.EPIC -> droppedGear.school.accentColor
                                            GearRarity.RARE -> LifeEmerald
                                            GearRarity.COMMON -> MaterialTheme.colorScheme.primary
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = rarityColor.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, rarityColor.copy(alpha = 0.75f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(9.dp),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = "${droppedGear.rarity.label.uppercase()}! ${droppedGear.name} (${droppedGear.slot.name})",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = rarityColor,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = droppedGear.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                                if (droppedGear.grantedSpellIds.isNotEmpty()) {
                                                    val grantedSummary = droppedGear.grantedSpellIds
                                                        .groupingBy { it }
                                                        .eachCount()
                                                        .entries
                                                        .joinToString(" • ") { (spellId, qty) ->
                                                            val s = SpellCatalog.getSpell(spellId)
                                                            if (qty > 1) "${s.name} x$qty" else s.name
                                                        }
                                                    Text(
                                                        text = "Item Spells: $grantedSummary",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = ManaCyan,
                                                        fontWeight = FontWeight.SemiBold
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (droppedFurn != null) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = LifeEmerald.copy(alpha = 0.16f),
                                            border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.75f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Filled.Chair, contentDescription = "Furniture drop", tint = LifeEmerald, modifier = Modifier.size(18.dp))
                                                Column {
                                                    Text("FURNITURE DROP! ${droppedFurn.name}", style = MaterialTheme.typography.labelLarge, color = LifeEmerald, fontWeight = FontWeight.Bold)
                                                    Text(droppedFurn.description, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    }

                                    if (droppedCastle != null) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = AstralGold.copy(alpha = 0.22f),
                                            border = BorderStroke(1.5.dp, AstralGold),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(Icons.Filled.Castle, contentDescription = "Castle drop", tint = AstralGold, modifier = Modifier.size(20.dp))
                                                Column {
                                                    Text("ULTRA-RARE CASTLE DROP! ${droppedCastle.name}", style = MaterialTheme.typography.labelLarge, color = AstralGold, fontWeight = FontWeight.Bold)
                                                    Text(droppedCastle.description, style = MaterialTheme.typography.bodySmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (hasNextGauntletRoom) {
                                Button(
                                    onClick = onAdvanceGauntletRoom,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AstralGold,
                                        contentColor = MaterialTheme.colorScheme.background
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("gauntlet_next_chamber_button")
                                ) {
                                    Text(
                                        text = "Next Chamber (${duel.gauntletStage + 1}/${duel.gauntletTotalStages})",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else if (droppedGear != null) {
                                OutlinedButton(
                                    onClick = {
                                        onEquipGear(droppedGear)
                                        onExitDuel(false)
                                    },
                                    border = BorderStroke(1.5.dp, AstralGold),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("equip_drop_return_button")
                                ) {
                                    Text(
                                        text = "Equip & Return",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = AstralGold
                                    )
                                }
                            }

                            Button(
                                onClick = { onExitDuel(false) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("return_to_world_button")
                            ) {
                                Text(if (hasNextGauntletRoom) "Leave Gauntlet" else "Return to the Realm", style = MaterialTheme.typography.labelLarge)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CombatantPlate(
    combatant: CombatantState,
    isTargetedHighlight: Boolean,
    isHitFlashing: Boolean,
    compact: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(if (compact) 10.dp else 14.dp),
        color = if (isHitFlashing) HealthCrimson.copy(alpha = 0.28f) else MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        border = BorderStroke(
            width = if (isHitFlashing || isTargetedHighlight) 2.dp else 1.dp,
            color = when {
                isHitFlashing -> HealthCrimson
                isTargetedHighlight -> AstralGold
                else -> combatant.school.accentColor.copy(alpha = 0.7f)
            }
        ),
        modifier = modifier.clickable(enabled = combatant.isAlive || !compact, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(
                horizontal = if (compact) 7.dp else 10.dp,
                vertical = if (compact) 4.dp else 6.dp
            ),
            verticalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Box(
                        modifier = Modifier
                            .size(if (compact) 16.dp else 24.dp)
                            .clip(CircleShape)
                            .background(combatant.school.primaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = combatant.school.displayName.take(1),
                            fontSize = if (compact) 9.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
                    Text(
                        text = combatant.name + if (combatant.isBoss) (if (compact) " (B)" else " (Boss)") else "",
                        fontSize = if (compact) 10.5.sp else 13.5.sp,
                        lineHeight = if (compact) 12.sp else 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                // Pips Row: Golden Power Pips + White Regular Pips
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 2.dp else 3.dp)
                ) {
                    repeat(combatant.powerPips) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 8.dp else 12.dp)
                                .clip(CircleShape)
                                .background(AstralGold)
                                .border(1.dp, Color.White, CircleShape)
                        )
                    }
                    repeat(combatant.regularPips) {
                        Box(
                            modifier = Modifier
                                .size(if (compact) 6.dp else 10.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                        )
                    }
                    Spacer(modifier = Modifier.width(if (compact) 2.dp else 4.dp))
                    Text(
                        text = "${combatant.displayPipTotal}p",
                        fontSize = if (compact) 9.5.sp else 11.sp,
                        color = AstralGold
                    )
                }
            }

            // HP Bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Favorite,
                    contentDescription = "HP",
                    tint = HealthCrimson,
                    modifier = Modifier.size(if (compact) 10.dp else 13.dp)
                )
                Spacer(modifier = Modifier.width(if (compact) 3.dp else 5.dp))
                LinearProgressIndicator(
                    progress = { (combatant.hp.toFloat() / combatant.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = if (combatant.isPlayer) LifeEmerald else HealthCrimson,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(if (compact) 4.dp else 7.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(if (compact) 4.dp else 6.dp))
                Text(
                    text = if (!combatant.isAlive && compact) "Out" else "${combatant.hp}/${combatant.maxHp}",
                    fontSize = if (compact) 9.5.sp else 11.sp,
                    lineHeight = if (compact) 11.sp else 13.sp,
                    color = if (!combatant.isAlive) HealthCrimson else MaterialTheme.colorScheme.onSurface
                )
            }

            val hasEffects = combatant.blades.isNotEmpty() ||
                combatant.traps.isNotEmpty() ||
                combatant.shields.isNotEmpty() ||
                combatant.weaknesses.isNotEmpty() ||
                combatant.overTimes.isNotEmpty()

            if (hasEffects) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(if (compact) 3.dp else 5.dp)) {
                    itemsIndexed(combatant.blades) { _, b ->
                        WardChip(label = if (compact) b.label else "Blade ${b.label}", color = AstralGold, compact = compact)
                    }
                    itemsIndexed(combatant.shields) { _, s ->
                        WardChip(label = s.label, color = MaterialTheme.colorScheme.secondary, compact = compact)
                    }
                    itemsIndexed(combatant.traps) { _, t ->
                        WardChip(label = t.label, color = HealthCrimson, compact = compact)
                    }
                    itemsIndexed(combatant.weaknesses) { _, w ->
                        WardChip(label = "-${w.percent}% Wk", color = MaterialTheme.colorScheme.onSurfaceVariant, compact = compact)
                    }
                    itemsIndexed(combatant.overTimes) { _, o ->
                        WardChip(label = o.label, color = if (o.isHeal) LifeEmerald else HealthCrimson, compact = compact)
                    }
                }
            }
        }
    }
}

@Composable
private fun WardChip(label: String, color: Color, compact: Boolean = false) {
    Surface(
        color = color.copy(alpha = 0.18f),
        shape = RoundedCornerShape(if (compact) 6.dp else 8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Text(
            text = label,
            fontSize = if (compact) 8.5.sp else 10.5.sp,
            lineHeight = if (compact) 10.sp else 13.sp,
            color = color,
            modifier = Modifier.padding(
                horizontal = if (compact) 4.dp else 5.dp,
                vertical = if (compact) 1.dp else 2.dp
            )
        )
    }
}

@Composable
private fun DuelSpellCard(
    spell: SpellDef,
    playable: Boolean,
    selected: Boolean,
    discardMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val borderColor = when {
        discardMode -> MaterialTheme.colorScheme.error
        selected -> AstralGold
        playable && spell.isGearOnly -> ManaCyan
        playable -> spell.school.accentColor
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Card(
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(if (selected) 2.5.dp else 1.2.dp, borderColor),
        modifier = modifier
            .width(102.dp)
            .height(128.dp)
            .alpha(if (playable) 1f else 0.48f)
            .clickable(enabled = playable, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(spell.school.primaryColor)
                    .padding(horizontal = 7.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.background
                ) {
                    Text(
                        text = "${spell.pipCost}",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralGold,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
                Text(
                    text = "${spell.accuracy}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Icon(
                    imageVector = when (spell.kind) {
                        SpellKind.SHIELD -> Icons.Filled.Shield
                        SpellKind.HEAL, SpellKind.HOT -> Icons.Filled.Favorite
                        SpellKind.BLADE, SpellKind.TRAP -> Icons.Filled.AutoAwesome
                        else -> Icons.Filled.LocalFireDepartment
                    },
                    contentDescription = spell.kind.name,
                    tint = spell.school.accentColor,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = spell.name,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spell.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        when {
                            spell.isTreasureCard -> AstralGold.copy(alpha = 0.25f)
                            spell.isGearOnly -> ManaCyan.copy(alpha = 0.25f)
                            else -> spell.school.primaryColor.copy(alpha = 0.25f)
                        }
                    )
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = when {
                        spell.isTreasureCard -> "TREASURE"
                        spell.isGearOnly -> "GEAR SPELL"
                        else -> spell.school.displayName.uppercase()
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when {
                        spell.isTreasureCard -> AstralGold
                        spell.isGearOnly -> ManaCyan
                        else -> spell.school.accentColor
                    },
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun WillCastAbilityChip(
    slot: WillCastSlotState,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = if (slot.fromPet) AstralGold else ManaCyan
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = when {
            selected -> accent.copy(alpha = 0.28f)
            enabled -> MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
            else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.70f)
        },
        border = BorderStroke(if (selected) 2.dp else 1.2.dp, if (enabled) accent else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
            .heightIn(min = 42.dp)
            .alpha(if (enabled) 1f else 0.58f)
            .clickable(enabled = enabled, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = if (slot.fromPet) Icons.Filled.Pets else Icons.Filled.AutoAwesome,
                contentDescription = if (slot.fromPet) "Pet Will-Cast" else "Gear Will-Cast",
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Column {
                Text(
                    text = "${if (slot.fromPet) "PET" else "GEAR"} • ${slot.label}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    text = if (enabled) "${slot.spell.name} (0 Pip)" else "${slot.spell.name} • CD ${slot.remainingCooldown}r",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (enabled) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun ProjectedNameplateOverlay(nameplates: List<ProjectedNameplate>) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val wPx = constraints.maxWidth.toFloat()
        val hPx = constraints.maxHeight.toFloat()
        nameplates.forEach { plate ->
            val borderCol = when {
                plate.isBoss -> AstralGold
                plate.kind == NameplateKind.ENEMY -> HealthCrimson.copy(alpha = 0.85f)
                plate.kind == NameplateKind.NPC -> AstralGold.copy(alpha = 0.85f)
                plate.kind == NameplateKind.PLAYER -> LifeEmerald.copy(alpha = 0.85f)
                else -> plate.school.accentColor.copy(alpha = 0.85f)
            }
            val titleCol = when {
                plate.isBoss -> AstralGold
                plate.kind == NameplateKind.ENEMY -> Color(0xFFFFB4B4)
                plate.kind == NameplateKind.NPC -> AstralGold
                plate.kind == NameplateKind.PLAYER -> LifeEmerald
                else -> plate.school.accentColor
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, borderCol),
                modifier = Modifier.graphicsLayer {
                    translationX = (plate.screenX * wPx) - (size.width * 0.5f)
                    translationY = (plate.screenY * hPx) - size.height
                }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = plate.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = titleCol,
                        maxLines = 1
                    )
                    if (plate.subLabel.isNotBlank()) {
                        Text(
                            text = plate.subLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}
