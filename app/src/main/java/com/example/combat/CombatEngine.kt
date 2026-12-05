package com.example.combat

import com.example.model.EnemyTemplate
import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.SpellKind
import com.example.model.WizardSave
import kotlin.math.roundToInt
import kotlin.random.Random

object CombatEngine {

    fun startDuel(
        wizard: WizardSave,
        enemyTemplate: EnemyTemplate,
        hatBonusDmg: Int,
        robeBonusDmg: Int,
        wandBonusDmg: Int,
        petBonusDmg: Int,
        powerPipChance: Int
    ): DuelState {
        val totalDmgBonus = hatBonusDmg + robeBonusDmg + wandBonusDmg + petBonusDmg
        val deck = wizard.deckSpellIds.map { SpellCatalog.getSpell(it) }.shuffled()
        val initialHand = deck.take(7)
        val remainingDraw = deck.drop(7)
        val tcDeck = wizard.treasureCards.map { SpellCatalog.getSpell(it) }.shuffled()

        val player = CombatantState(
            id = "player",
            name = wizard.wizardName,
            school = wizard.magicSchool,
            hp = wizard.currentHp.toInt().coerceIn(50, wizard.maxHp.toInt()),
            maxHp = wizard.maxHp.toInt(),
            regularPips = 1,
            powerPips = if (Random.nextInt(100) < powerPipChance) 1 else 0,
            accuracyBonus = wizard.accuracyBonus.toInt(),
            damageBonusPercent = totalDmgBonus,
            isPlayer = true
        )

        val enemy = CombatantState(
            id = "enemy_0",
            name = enemyTemplate.name,
            school = enemyTemplate.school,
            hp = enemyTemplate.maxHp,
            maxHp = enemyTemplate.maxHp,
            regularPips = if (enemyTemplate.isBoss) 2 else 1,
            powerPips = if (enemyTemplate.isBoss) 1 else 0,
            isPlayer = false,
            isBoss = enemyTemplate.isBoss
        )

        return DuelState(
            round = 1,
            phase = DuelPhase.PLANNING,
            player = player,
            enemies = listOf(enemy),
            enemyTemplate = enemyTemplate,
            drawPile = remainingDraw,
            hand = initialHand,
            treasureDeck = tcDeck,
            combatLog = listOf("You entered the Duel Circle against ${enemyTemplate.name}!")
        )
    }

    fun spendPips(combatant: CombatantState, cost: Int, spellSchool: MagicSchool): CombatantState {
        if (cost <= 0) return combatant
        var remaining = cost
        var pp = combatant.powerPips
        var rp = combatant.regularPips
        val ppValue = if (spellSchool == combatant.school) 2 else 1

        if (ppValue == 2) {
            val ppNeeded = (remaining / 2).coerceAtMost(pp)
            pp -= ppNeeded
            remaining -= ppNeeded * 2
            if (remaining > 0 && rp >= remaining) {
                rp -= remaining
                remaining = 0
            } else if (remaining > 0 && pp > 0) {
                pp -= 1
                remaining = 0
            }
        } else {
            val rpUsed = remaining.coerceAtMost(rp)
            rp -= rpUsed
            remaining -= rpUsed
            if (remaining > 0) {
                val ppUsed = remaining.coerceAtMost(pp)
                pp -= ppUsed
            }
        }
        return combatant.copy(regularPips = rp.coerceAtLeast(0), powerPips = pp.coerceAtLeast(0))
    }

    fun resolvePlayerCast(
        state: DuelState,
        handIndex: Int,
        targetEnemyIndex: Int = 0
    ): Pair<DuelState, CastFxEvent> {
        val spell = state.hand.getOrNull(handIndex)
            ?: return state to CastFxEvent(
                fromPlayer = true,
                school = state.player.school,
                spellName = "Pass",
                fizzled = false,
                amount = 0,
                isHeal = false,
                summaryText = "${state.player.name} passed to save Pips."
            )

        val effectiveAcc = (spell.accuracy + state.player.accuracyBonus).coerceAtMost(100)
        val rolled = Random.nextInt(100)
        val newHand = state.hand.toMutableList().apply { removeAt(handIndex) }

        if (rolled >= effectiveAcc) {
            val fx = CastFxEvent(
                fromPlayer = true,
                school = spell.school,
                spellName = spell.name,
                spellKind = spell.kind,
                fizzled = true,
                amount = 0,
                isHeal = false,
                summaryText = "${spell.name} FIZZLED! ($effectiveAcc% accuracy)"
            )
            val updated = state.copy(
                hand = newHand,
                discardPile = state.discardPile + spell,
                selectedHandIndex = null,
                lastFx = fx,
                combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
            )
            return updated to fx
        }

        val spentPlayer = spendPips(state.player, spell.pipCost, spell.school)
        val (nextPlayer, nextEnemies, fx) = applySpellEffect(
            caster = spentPlayer,
            enemies = state.enemies,
            targetEnemyIndex = targetEnemyIndex,
            spell = spell,
            fromPlayer = true
        )

        val nextPhase = if (nextEnemies.none { it.isAlive }) DuelPhase.VICTORY else state.phase
        val droppedGear = if (nextPhase == DuelPhase.VICTORY) rollGearDrop(state.enemyTemplate) else null
        val updated = state.copy(
            player = nextPlayer,
            enemies = nextEnemies,
            phase = nextPhase,
            hand = newHand,
            discardPile = if (spell.isTreasureCard) state.discardPile else state.discardPile + spell,
            selectedHandIndex = null,
            lastFx = fx,
            combatLog = (listOf(fx.summaryText) + state.combatLog).take(12),
            xpReward = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.xpReward else 0,
            goldReward = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.goldReward else 0,
            tcRewardId = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.tcDropId else null,
            gearDropId = droppedGear
        )
        return updated to fx
    }

    fun resolveEnemyTurn(state: DuelState): Pair<DuelState, CastFxEvent?> {
        if (state.phase != DuelPhase.PLANNING && state.phase != DuelPhase.ANIMATING) return state to null
        val enemy = state.enemies.firstOrNull { it.isAlive } ?: return state to null

        val availableSpells = state.enemyTemplate.spellIds
            .map { SpellCatalog.getSpell(it) }
            .filter { enemy.availablePipsFor(it.school) >= it.pipCost }

        val chosen = availableSpells
            .filter {
                when (it.kind) {
                    SpellKind.SHIELD -> enemy.shields.size < 2 && Random.nextInt(100) < 35
                    SpellKind.BLADE -> enemy.blades.size < 2 && Random.nextInt(100) < 40
                    SpellKind.WEAKNESS -> state.player.weaknesses.isEmpty() && Random.nextInt(100) < 30
                    else -> true
                }
            }
            .maxByOrNull { it.pipCost * 10 + Random.nextInt(15) }
            ?: availableSpells.firstOrNull()

        if (chosen == null) {
            val fx = CastFxEvent(
                fromPlayer = false,
                school = enemy.school,
                spellName = "Pass",
                fizzled = false,
                amount = 0,
                isHeal = false,
                summaryText = "${enemy.name} passes and gathers Pips."
            )
            return state.copy(
                lastFx = fx,
                combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
            ) to fx
        }

        val rolled = Random.nextInt(100)
        if (rolled >= chosen.accuracy) {
            val fx = CastFxEvent(
                fromPlayer = false,
                school = chosen.school,
                spellName = chosen.name,
                fizzled = true,
                amount = 0,
                isHeal = false,
                summaryText = "${enemy.name}'s ${chosen.name} FIZZLED!"
            )
            return state.copy(
                lastFx = fx,
                combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
            ) to fx
        }

        val spentEnemy = spendPips(enemy, chosen.pipCost, chosen.school)
        val updatedEnemies = state.enemies.map { if (it.id == enemy.id) spentEnemy else it }
        val (nextPlayer, nextEnemies, fx) = applySpellEffect(
            caster = spentEnemy,
            enemies = updatedEnemies,
            targetEnemyIndex = 0,
            spell = chosen,
            fromPlayer = false
        )

        val defeated = !nextPlayer.isAlive
        val updated = state.copy(
            player = nextPlayer,
            enemies = nextEnemies,
            phase = if (defeated) DuelPhase.DEFEAT else state.phase,
            lastFx = fx,
            combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
        )
        return updated to fx
    }

    fun advanceNextRound(state: DuelState, powerPipChance: Int): DuelState {
        if (state.phase == DuelPhase.VICTORY || state.phase == DuelPhase.DEFEAT || state.phase == DuelPhase.FLED) {
            return state
        }

        // Tick Over-Time effects
        var player = tickOverTimes(state.player)
        var enemies = state.enemies.map { tickOverTimes(it) }

        if (!player.isAlive) {
            return state.copy(player = player, enemies = enemies, phase = DuelPhase.DEFEAT)
        }
        if (enemies.none { it.isAlive }) {
            return state.copy(
                player = player,
                enemies = enemies,
                phase = DuelPhase.VICTORY,
                xpReward = state.enemyTemplate.xpReward,
                goldReward = state.enemyTemplate.goldReward,
                tcRewardId = state.enemyTemplate.tcDropId,
                gearDropId = rollGearDrop(state.enemyTemplate)
            )
        }

        // Gain Pips (max 14 pips total visual cap, typical 7 slots)
        player = grantRoundPip(player, powerPipChance)
        enemies = enemies.map { e ->
            val eChance = if (e.isBoss) 45 else 20
            grantRoundPip(e, eChance)
        }

        // Refill hand up to 7 cards (reshuffle discard if needed)
        var draw = state.drawPile
        var discard = state.discardPile
        val hand = state.hand.toMutableList()
        while (hand.size < 7) {
            if (draw.isEmpty() && discard.isNotEmpty()) {
                draw = discard.shuffled()
                discard = emptyList()
            }
            if (draw.isEmpty()) break
            hand.add(draw.first())
            draw = draw.drop(1)
        }

        return state.copy(
            round = state.round + 1,
            phase = DuelPhase.PLANNING,
            player = player,
            enemies = enemies,
            drawPile = draw,
            hand = hand,
            discardPile = discard,
            selectedHandIndex = null,
            discardMode = false
        )
    }

    fun discardCard(state: DuelState, handIndex: Int): DuelState {
        val card = state.hand.getOrNull(handIndex) ?: return state
        val newHand = state.hand.toMutableList().apply { removeAt(handIndex) }
        val newDiscard = if (card.isTreasureCard) state.discardPile else state.discardPile + card
        return state.copy(
            hand = newHand,
            discardPile = newDiscard,
            selectedHandIndex = null,
            combatLog = (listOf("Discarded ${card.name}.") + state.combatLog).take(12)
        )
    }

    fun drawTreasureCard(state: DuelState): DuelState {
        if (state.treasureDeck.isEmpty() || state.hand.size >= 7) return state
        val tc = state.treasureDeck.first()
        return state.copy(
            hand = state.hand + tc,
            treasureDeck = state.treasureDeck.drop(1),
            combatLog = (listOf("Drew Treasure Card: ${tc.name}!") + state.combatLog).take(12)
        )
    }

    private fun grantRoundPip(c: CombatantState, powerPipChance: Int): CombatantState {
        if (c.regularPips + c.powerPips >= 7) return c
        return if (Random.nextInt(100) < powerPipChance) {
            c.copy(powerPips = c.powerPips + 1)
        } else {
            c.copy(regularPips = c.regularPips + 1)
        }
    }

    private fun tickOverTimes(c: CombatantState): CombatantState {
        if (c.overTimes.isEmpty()) return c
        var hp = c.hp
        val remaining = mutableListOf<OverTimeEffect>()
        for (ot in c.overTimes) {
            hp = if (ot.isHeal) {
                (hp + ot.perTick).coerceAtMost(c.maxHp)
            } else {
                (hp - ot.perTick).coerceAtLeast(0)
            }
            if (ot.remainingTicks > 1) {
                remaining.add(ot.copy(remainingTicks = ot.remainingTicks - 1))
            }
        }
        return c.copy(hp = hp, overTimes = remaining)
    }

    private fun applySpellEffect(
        caster: CombatantState,
        enemies: List<CombatantState>,
        targetEnemyIndex: Int,
        spell: SpellDef,
        fromPlayer: Boolean
    ): Triple<CombatantState, List<CombatantState>, CastFxEvent> {
        var nextCaster = caster
        var nextEnemies = enemies.toMutableList()
        var summary = "${caster.name} cast ${spell.name}!"
        var amount = 0
        var isHeal = false

        when (spell.kind) {
            SpellKind.BLADE -> {
                val blade = BladeEffect(
                    id = "${spell.id}_${System.nanoTime()}",
                    school = spell.targetSchool,
                    percent = spell.modifierPercent,
                    label = "+${spell.modifierPercent}% ${spell.targetSchool?.displayName ?: "All"}"
                )
                nextCaster = nextCaster.copy(blades = nextCaster.blades + blade)
                summary = "${caster.name} cast ${spell.name} (+${spell.modifierPercent}%)."
            }

            SpellKind.SHIELD -> {
                val shield = ShieldEffect(
                    id = "${spell.id}_${System.nanoTime()}",
                    school = spell.targetSchool,
                    percent = spell.modifierPercent,
                    label = "-${spell.modifierPercent}% Shield"
                )
                nextCaster = nextCaster.copy(shields = nextCaster.shields + shield)
                summary = "${caster.name} raised ${spell.name} (-${spell.modifierPercent}%)."
            }

            SpellKind.TRAP -> {
                val trap = TrapEffect(
                    id = "${spell.id}_${System.nanoTime()}",
                    school = spell.targetSchool,
                    percent = spell.modifierPercent,
                    label = "+${spell.modifierPercent}% Trap"
                )
                if (fromPlayer) {
                    val idx = targetEnemyIndex.coerceIn(0, nextEnemies.lastIndex)
                    val target = nextEnemies[idx]
                    nextEnemies[idx] = target.copy(traps = target.traps + trap)
                    if (spell.selfTrapPercent > 0) {
                        nextCaster = nextCaster.copy(
                            traps = nextCaster.traps + TrapEffect(
                                id = "self_${System.nanoTime()}",
                                school = null,
                                percent = spell.selfTrapPercent,
                                label = "+${spell.selfTrapPercent}% Backlash"
                            )
                        )
                    }
                    summary = "${caster.name} placed ${spell.name} on ${target.name}!"
                } else {
                    summary = "${caster.name} placed ${spell.name}!"
                }
            }

            SpellKind.WEAKNESS -> {
                val weak = WeaknessEffect("${spell.id}_${System.nanoTime()}", spell.modifierPercent)
                if (fromPlayer) {
                    val idx = targetEnemyIndex.coerceIn(0, nextEnemies.lastIndex)
                    val target = nextEnemies[idx]
                    nextEnemies[idx] = target.copy(weaknesses = target.weaknesses + weak)
                    summary = "${caster.name} afflicted ${target.name} with -${spell.modifierPercent}% Weakness."
                } else {
                    // Enemy casts Weakness on Player: handled via caller? Wait, let's return Weakness on target cleanly!
                    summary = "${caster.name} cast Weakness (-${spell.modifierPercent}%)."
                }
            }

            SpellKind.HEAL, SpellKind.HOT -> {
                isHeal = true
                val healAmt = spell.minPower
                amount = healAmt
                nextCaster = nextCaster.copy(hp = (nextCaster.hp + healAmt).coerceAtMost(nextCaster.maxHp))
                if (spell.kind == SpellKind.HOT && spell.ticks > 0) {
                    nextCaster = nextCaster.copy(
                        overTimes = nextCaster.overTimes + OverTimeEffect(
                            id = "${spell.id}_${System.nanoTime()}",
                            isHeal = true,
                            school = spell.school,
                            perTick = spell.dotPerTick,
                            remainingTicks = spell.ticks,
                            label = "+${spell.dotPerTick}/rd"
                        )
                    )
                }
                summary = "${caster.name} cast ${spell.name} (+$healAmt HP)!"
            }

            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN -> {
                val baseRoll = if (spell.maxPower > spell.minPower) {
                    Random.nextInt(spell.minPower, spell.maxPower + 1)
                } else spell.minPower

                // Consume matching blades & weakness on caster
                val matchingBlades = nextCaster.blades.filter { it.school == null || it.school == spell.school }
                val remainingBlades = nextCaster.blades - matchingBlades.toSet()
                val weakness = nextCaster.weaknesses.firstOrNull()
                val remainingWeaknesses = if (weakness != null) nextCaster.weaknesses.drop(1) else nextCaster.weaknesses

                var mult = 1.0 + (nextCaster.damageBonusPercent / 100.0)
                matchingBlades.forEach { mult *= (1.0 + it.percent / 100.0) }
                if (weakness != null) mult *= (1.0 - weakness.percent / 100.0)
                nextCaster = nextCaster.copy(blades = remainingBlades, weaknesses = remainingWeaknesses)

                if (fromPlayer) {
                    val indices = if (spell.kind == SpellKind.AOE_DAMAGE) nextEnemies.indices.toList()
                    else listOf(targetEnemyIndex.coerceIn(0, nextEnemies.lastIndex))

                    var totalDealt = 0
                    for (idx in indices) {
                        var target = nextEnemies[idx]
                        if (!target.isAlive) continue
                        var dmgMult = mult
                        val matchingTraps = target.traps.filter { it.school == null || it.school == spell.school }
                        matchingTraps.forEach { dmgMult *= (1.0 + it.percent / 100.0) }
                        val matchingShield = target.shields.lastOrNull { it.school == null || it.school == spell.school }
                        if (matchingShield != null) dmgMult *= (1.0 - matchingShield.percent / 100.0)

                        val finalDmg = (baseRoll * dmgMult).roundToInt().coerceAtLeast(5)
                        totalDealt += finalDmg
                        val nextOts = if (spell.kind == SpellKind.DOT && spell.ticks > 0) {
                            target.overTimes + OverTimeEffect(
                                id = "${spell.id}_${System.nanoTime()}",
                                isHeal = false,
                                school = spell.school,
                                perTick = spell.dotPerTick,
                                remainingTicks = spell.ticks,
                                label = "-${spell.dotPerTick}/rd"
                            )
                        } else target.overTimes

                        target = target.copy(
                            hp = (target.hp - finalDmg).coerceAtLeast(0),
                            traps = target.traps - matchingTraps.toSet(),
                            shields = if (matchingShield != null) target.shields - matchingShield else target.shields,
                            overTimes = nextOts
                        )
                        nextEnemies[idx] = target
                    }
                    amount = totalDealt
                    if (spell.kind == SpellKind.DRAIN && totalDealt > 0) {
                        val drained = (totalDealt * 0.5f).roundToInt()
                        nextCaster = nextCaster.copy(hp = (nextCaster.hp + drained).coerceAtMost(nextCaster.maxHp))
                        summary = "${spell.name} dealt $totalDealt dmg & drained +$drained HP!"
                    } else {
                        summary = "${spell.name} dealt $totalDealt ${spell.school.displayName} damage!"
                    }
                } else {
                    // Enemy attacking player: apply player traps & shields on player in caller?
                    // Here target is represented cleanly:
                    amount = (baseRoll * mult).roundToInt().coerceAtLeast(5)
                    summary = "${caster.name} cast ${spell.name} for $amount damage!"
                }
            }
        }

        // Wait: when enemy casts attack/weakness/heal, update both caster in nextEnemies AND player!
        if (!fromPlayer) {
            // Update enemy state in list
            val eIdx = nextEnemies.indexOfFirst { it.id == caster.id }
            if (eIdx >= 0) nextEnemies[eIdx] = nextCaster

            // Wait: in non-player branch above, `caster` was the enemy, so we need to return updated PLAYER separately!
            // Let's handle enemy->player target effects directly here:
            // Note: For enemy attacks/weaknesses, `player` wasn't passed in separately!
            // Let's avoid confusion by making a dedicated helper for enemy->player in resolveEnemyTurn, or passing player into applyEnemySpell!
        }

        val fx = CastFxEvent(
            fromPlayer = fromPlayer,
            school = spell.school,
            spellName = spell.name,
            spellKind = spell.kind,
            fizzled = false,
            amount = amount,
            isHeal = isHeal,
            summaryText = summary
        )
        return Triple(nextCaster, nextEnemies, fx)
    }

    // Dedicated clean resolver when enemy casts on player
    private fun applySpellEffectForEnemy(
        enemy: CombatantState,
        player: CombatantState,
        enemies: List<CombatantState>,
        spell: SpellDef
    ): Triple<CombatantState, List<CombatantState>, CastFxEvent> {
        var nextEnemy = enemy
        var nextPlayer = player
        var amount = 0
        var isHeal = false
        var summary = "${enemy.name} cast ${spell.name}!"

        when (spell.kind) {
            SpellKind.BLADE -> {
                nextEnemy = nextEnemy.copy(
                    blades = nextEnemy.blades + BladeEffect(
                        id = "${spell.id}_${System.nanoTime()}",
                        school = spell.targetSchool,
                        percent = spell.modifierPercent,
                        label = "+${spell.modifierPercent}%"
                    )
                )
                summary = "${enemy.name} boosted with ${spell.name}!"
            }
            SpellKind.SHIELD -> {
                nextEnemy = nextEnemy.copy(
                    shields = nextEnemy.shields + ShieldEffect(
                        id = "${spell.id}_${System.nanoTime()}",
                        school = spell.targetSchool,
                        percent = spell.modifierPercent,
                        label = "-${spell.modifierPercent}% Shield"
                    )
                )
                summary = "${enemy.name} raised ${spell.name}!"
            }
            SpellKind.WEAKNESS -> {
                nextPlayer = nextPlayer.copy(
                    weaknesses = nextPlayer.weaknesses + WeaknessEffect("${spell.id}_${System.nanoTime()}", spell.modifierPercent)
                )
                summary = "${enemy.name} cast Weakness (-${spell.modifierPercent}%) on you!"
            }
            SpellKind.HEAL, SpellKind.HOT -> {
                isHeal = true
                amount = spell.minPower
                nextEnemy = nextEnemy.copy(hp = (nextEnemy.hp + amount).coerceAtMost(nextEnemy.maxHp))
                summary = "${enemy.name} healed +$amount HP!"
            }
            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN -> {
                val baseRoll = if (spell.maxPower > spell.minPower) {
                    Random.nextInt(spell.minPower, spell.maxPower + 1)
                } else spell.minPower
                val matchingBlades = nextEnemy.blades.filter { it.school == null || it.school == spell.school }
                val weakness = nextEnemy.weaknesses.firstOrNull()
                var mult = 1.0
                matchingBlades.forEach { mult *= (1.0 + it.percent / 100.0) }
                if (weakness != null) mult *= (1.0 - weakness.percent / 100.0)

                val matchingTraps = nextPlayer.traps.filter { it.school == null || it.school == spell.school }
                matchingTraps.forEach { mult *= (1.0 + it.percent / 100.0) }
                val matchingShield = nextPlayer.shields.lastOrNull { it.school == null || it.school == spell.school }
                if (matchingShield != null) mult *= (1.0 - matchingShield.percent / 100.0)

                val finalDmg = (baseRoll * mult).roundToInt().coerceAtLeast(5)
                amount = finalDmg
                nextEnemy = nextEnemy.copy(
                    blades = nextEnemy.blades - matchingBlades.toSet(),
                    weaknesses = if (weakness != null) nextEnemy.weaknesses.drop(1) else nextEnemy.weaknesses,
                    hp = if (spell.kind == SpellKind.DRAIN) (nextEnemy.hp + (finalDmg / 2)).coerceAtMost(nextEnemy.maxHp) else nextEnemy.hp
                )
                nextPlayer = nextPlayer.copy(
                    hp = (nextPlayer.hp - finalDmg).coerceAtLeast(0),
                    traps = nextPlayer.traps - matchingTraps.toSet(),
                    shields = if (matchingShield != null) nextPlayer.shields - matchingShield else nextPlayer.shields
                )
                summary = if (matchingShield != null) {
                    "${enemy.name}'s ${spell.name} hit shield for $finalDmg dmg!"
                } else {
                    "${enemy.name} cast ${spell.name} for $finalDmg dmg!"
                }
            }
            SpellKind.TRAP -> Unit
        }

        val updatedEnemies = enemies.map { if (it.id == enemy.id) nextEnemy else it }
        return Triple(
            nextPlayer,
            updatedEnemies,
            CastFxEvent(
                fromPlayer = false,
                school = spell.school,
                spellName = spell.name,
                spellKind = spell.kind,
                fizzled = false,
                amount = amount,
                isHeal = isHeal,
                summaryText = summary
            )
        )
    }

    // Fix resolveEnemyTurn to call applySpellEffectForEnemy cleanly!
    fun resolveEnemyTurnClean(state: DuelState): Pair<DuelState, CastFxEvent?> {
        if (state.phase == DuelPhase.VICTORY || state.phase == DuelPhase.DEFEAT || state.phase == DuelPhase.FLED) {
            return state to null
        }
        val enemy = state.enemies.firstOrNull { it.isAlive } ?: return state to null

        val availableSpells = state.enemyTemplate.spellIds
            .map { SpellCatalog.getSpell(it) }
            .filter { enemy.availablePipsFor(it.school) >= it.pipCost }

        val chosen = availableSpells
            .filter {
                when (it.kind) {
                    SpellKind.SHIELD -> enemy.shields.size < 2 && Random.nextInt(100) < 35
                    SpellKind.BLADE -> enemy.blades.size < 2 && Random.nextInt(100) < 40
                    SpellKind.WEAKNESS -> state.player.weaknesses.isEmpty() && Random.nextInt(100) < 30
                    else -> true
                }
            }
            .maxByOrNull { it.pipCost * 10 + Random.nextInt(15) }
            ?: availableSpells.firstOrNull()

        if (chosen == null) {
            val fx = CastFxEvent(
                fromPlayer = false,
                school = enemy.school,
                spellName = "Pass",
                spellKind = SpellKind.BLADE,
                fizzled = false,
                amount = 0,
                isHeal = false,
                summaryText = "${enemy.name} passes to gather Pips."
            )
            return state.copy(
                lastFx = fx,
                combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
            ) to fx
        }

        val rolled = Random.nextInt(100)
        if (rolled >= chosen.accuracy) {
            val fx = CastFxEvent(
                fromPlayer = false,
                school = chosen.school,
                spellName = chosen.name,
                spellKind = chosen.kind,
                fizzled = true,
                amount = 0,
                isHeal = false,
                summaryText = "${enemy.name}'s ${chosen.name} FIZZLED!"
            )
            return state.copy(
                lastFx = fx,
                combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
            ) to fx
        }

        val spentEnemy = spendPips(enemy, chosen.pipCost, chosen.school)
        val (nextPlayer, nextEnemies, fx) = applySpellEffectForEnemy(
            enemy = spentEnemy,
            player = state.player,
            enemies = state.enemies,
            spell = chosen
        )

        val defeated = !nextPlayer.isAlive
        val updated = state.copy(
            player = nextPlayer,
            enemies = nextEnemies,
            phase = if (defeated) DuelPhase.DEFEAT else state.phase,
            lastFx = fx,
            combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
        )
        return updated to fx
    }

    private fun rollGearDrop(template: EnemyTemplate): String? {
        if (template.gearDrops.isEmpty()) return null
        val roll = Random.nextInt(100)
        var cumulative = 0
        for (drop in template.gearDrops) {
            cumulative += drop.chancePercent
            if (roll < cumulative) return drop.gearId
        }
        return null
    }
}
