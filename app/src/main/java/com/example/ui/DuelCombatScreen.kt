package com.example.ui

import android.opengl.GLSurfaceView
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.combat.CombatantState
import com.example.combat.DuelPhase
import com.example.combat.DuelState
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.SpellKind
import com.example.ui.theme.AstralGold
import com.example.ui.theme.HealthCrimson
import com.example.ui.theme.LifeEmerald
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldGameState

@Composable
fun DuelCombatScreen(
    duel: DuelState,
    worldState: WorldGameState,
    onSelectCard: (Int) -> Unit,
    onTargetEnemy: (Int) -> Unit,
    onToggleDiscard: () -> Unit,
    onDrawTreasureCard: () -> Unit,
    onPassTurn: () -> Unit,
    onExitDuel: (Boolean) -> Unit
) {
    BackHandler {
        onExitDuel(duel.phase != DuelPhase.VICTORY)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Live 3D Duel Circle Stage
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

        // Subtle vignette for HUD legibility
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                            Color.Transparent,
                            MaterialTheme.colorScheme.background.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // TOP: Enemy Plate & Round Counter
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "Round ${duel.round}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }

                    OutlinedButton(
                        onClick = { onExitDuel(true) },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("flee_duel_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DirectionsRun,
                            contentDescription = "Flee Duel",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Flee", style = MaterialTheme.typography.labelSmall)
                    }
                }

                duel.enemies.forEachIndexed { idx, enemy ->
                    val targetHighlight = duel.selectedHandIndex != null && duel.phase == DuelPhase.PLANNING
                    CombatantPlate(
                        combatant = enemy,
                        isTargetedHighlight = targetHighlight,
                        onClick = { if (targetHighlight) onTargetEnemy(idx) },
                        modifier = Modifier.testTag("enemy_plate_$idx")
                    )
                }
            }

            // CENTER: Animated Spell Banner & Recent Log
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val fx = duel.lastFx
                AnimatedVisibility(
                    visible = fx != null,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    if (fx != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (fx.fizzled) MaterialTheme.colorScheme.error.copy(alpha = 0.9f)
                            else fx.school.primaryColor.copy(alpha = 0.92f),
                            border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.65f))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = if (fx.fizzled) "FIZZLE!" else fx.spellName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = fx.summaryText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                val selectedIdx = duel.selectedHandIndex
                if (duel.phase == DuelPhase.PLANNING) {
                    val prompt = when {
                        duel.discardMode -> "Discard Mode: Tap any card to discard it."
                        selectedIdx != null -> {
                            val card = duel.hand.getOrNull(selectedIdx)
                            "Selected ${card?.name}. Tap card again or tap Enemy to cast!"
                        }
                        else -> duel.combatLog.firstOrNull() ?: "Select a card to cast."
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f)
                    ) {
                        Text(
                            text = prompt,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // BOTTOM: Player Status Plate + Action Controls + 7-Card Hand
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                CombatantPlate(
                    combatant = duel.player,
                    isTargetedHighlight = false,
                    onClick = {
                        if (duel.selectedHandIndex != null && duel.phase == DuelPhase.PLANNING) {
                            onTargetEnemy(0)
                        }
                    },
                    modifier = Modifier.testTag("player_plate")
                )

                // Control strip: Pass / Draw TC / Discard Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onPassTurn,
                        enabled = duel.phase == DuelPhase.PLANNING,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("pass_turn_button")
                    ) {
                        Icon(Icons.Filled.SkipNext, contentDescription = "Pass", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pass", style = MaterialTheme.typography.labelLarge)
                    }

                    OutlinedButton(
                        onClick = onDrawTreasureCard,
                        enabled = duel.phase == DuelPhase.PLANNING && duel.treasureDeck.isNotEmpty(),
                        modifier = Modifier
                            .weight(1.1f)
                            .height(42.dp)
                            .testTag("draw_tc_button")
                    ) {
                        Icon(Icons.Filled.Style, contentDescription = "Draw Treasure Card", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("TC (${duel.treasureDeck.size})", style = MaterialTheme.typography.labelLarge)
                    }

                    Button(
                        onClick = onToggleDiscard,
                        enabled = duel.phase == DuelPhase.PLANNING,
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
                        Icon(Icons.Filled.DeleteSweep, contentDescription = "Discard", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (duel.discardMode) "Cancel" else "Discard", style = MaterialTheme.typography.labelLarge)
                    }
                }

                // Hand of up to 7 Spell Cards
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(164.dp)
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

        // VICTORY / DEFEAT MODAL OVERLAY
        if (duel.phase == DuelPhase.VICTORY || duel.phase == DuelPhase.DEFEAT) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = 0.82f)),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        2.dp,
                        if (duel.phase == DuelPhase.VICTORY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = if (duel.phase == DuelPhase.VICTORY) "VICTORY!" else "DEFEATED",
                            style = MaterialTheme.typography.displayLarge,
                            color = if (duel.phase == DuelPhase.VICTORY) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Text(
                            text = if (duel.phase == DuelPhase.VICTORY) {
                                "You vanquished ${duel.enemyTemplate.name}!"
                            } else {
                                "${duel.enemyTemplate.name} overwhelmed your wards. Head back to the Starfall Fountain to recover!"
                            },
                            style = MaterialTheme.typography.bodyLarge
                        )

                        if (duel.phase == DuelPhase.VICTORY) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Rewards Earned:", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("+${duel.xpReward} XP", style = MaterialTheme.typography.bodyLarge)
                                    Text("+${duel.goldReward} Gold", style = MaterialTheme.typography.bodyLarge, color = AstralGold)
                                    duel.tcRewardId?.let { tcId ->
                                        val tc = SpellCatalog.getSpell(tcId)
                                        Text("+1 Treasure Card: ${tc.name}", style = MaterialTheme.typography.bodyLarge, color = tc.school.accentColor)
                                    }
                                }
                            }
                        }

                        Button(
                            onClick = { onExitDuel(false) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("return_to_world_button")
                        ) {
                            Text("Return to the Realm", style = MaterialTheme.typography.labelLarge)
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
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
        border = BorderStroke(
            width = if (isTargetedHighlight) 2.5.dp else 1.dp,
            color = if (isTargetedHighlight) AstralGold else combatant.school.accentColor.copy(alpha = 0.7f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(combatant.school.primaryColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = combatant.school.displayName.take(1),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = combatant.name + if (combatant.isBoss) " (Boss)" else "",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Pips Row: Golden Power Pips + White Regular Pips
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    repeat(combatant.powerPips) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(AstralGold)
                                .border(1.dp, Color.White, CircleShape)
                        )
                    }
                    repeat(combatant.regularPips) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.92f))
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "${combatant.displayPipTotal}p",
                        style = MaterialTheme.typography.labelSmall,
                        color = AstralGold
                    )
                }
            }

            // HP Bar
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Favorite, contentDescription = "HP", tint = HealthCrimson, modifier = Modifier.size(14.dp))
                Spacer(modifier = Modifier.width(6.dp))
                LinearProgressIndicator(
                    progress = { (combatant.hp.toFloat() / combatant.maxHp.coerceAtLeast(1)).coerceIn(0f, 1f) },
                    color = if (combatant.isPlayer) LifeEmerald else HealthCrimson,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${combatant.hp}/${combatant.maxHp}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Hanging Wards & Charms
            val hasEffects = combatant.blades.isNotEmpty() ||
                combatant.traps.isNotEmpty() ||
                combatant.shields.isNotEmpty() ||
                combatant.weaknesses.isNotEmpty() ||
                combatant.overTimes.isNotEmpty()

            if (hasEffects) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(combatant.blades) { _, b ->
                        WardChip(label = "Blade ${b.label}", color = AstralGold)
                    }
                    itemsIndexed(combatant.shields) { _, s ->
                        WardChip(label = s.label, color = MaterialTheme.colorScheme.secondary)
                    }
                    itemsIndexed(combatant.traps) { _, t ->
                        WardChip(label = t.label, color = HealthCrimson)
                    }
                    itemsIndexed(combatant.weaknesses) { _, w ->
                        WardChip(label = "-${w.percent}% Weak", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    itemsIndexed(combatant.overTimes) { _, o ->
                        WardChip(label = o.label, color = if (o.isHeal) LifeEmerald else HealthCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun WardChip(label: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.18f),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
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
        playable -> spell.school.accentColor
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
    }

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(if (selected) 2.5.dp else 1.2.dp, borderColor),
        modifier = modifier
            .width(114.dp)
            .height(158.dp)
            .alpha(if (playable) 1f else 0.48f)
            .clickable(enabled = playable, onClick = onClick)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Card Header Banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(spell.school.primaryColor)
                    .padding(horizontal = 8.dp, vertical = 5.dp),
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
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                    modifier = Modifier.size(24.dp)
                )
                Text(
                    text = spell.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = spell.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (spell.isTreasureCard) AstralGold.copy(alpha = 0.25f)
                        else spell.school.primaryColor.copy(alpha = 0.25f)
                    )
                    .padding(vertical = 3.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (spell.isTreasureCard) "TREASURE" else spell.school.displayName.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (spell.isTreasureCard) AstralGold else spell.school.accentColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
