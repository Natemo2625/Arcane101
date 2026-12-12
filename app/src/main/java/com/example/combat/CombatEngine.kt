package com.example.combat

import com.example.model.CoopDuelBattle
import com.example.model.CoopEnemyEffects
import com.example.model.CoopEnemySlot
import com.example.model.CoopPlayerReward
import com.example.model.CoopPlayerSlot
import com.example.model.CoopRoundEvent
import com.example.model.EnemyBonusDrop
import com.example.model.EnemyTemplate
import com.example.model.GearItem
import com.example.model.GearSlot
import com.example.model.HatchedPetTrait
import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.SpellKind
import com.example.model.WizardSave
import com.example.model.WorldData
import kotlin.math.roundToInt
import kotlin.random.Random

object CombatEngine {

    fun buildCombatantState(
        wizard: WizardSave,
        hat: GearItem,
        robe: GearItem,
        wand: GearItem,
        pet: GearItem,
        pin: GearItem,
        powerPipChance: Int
    ): CombatantState {
        val effectivePin = if (SpellCatalog.isSameSchoolPinRestricted(pin, wizard.magicSchool)) {
            SpellCatalog.getGear("pin_none")
        } else {
            pin
        }
        val equipped = listOf(hat, robe, wand, pet, effectivePin)
        val hatchedTrait = wizard.hatchedTraitFor(pet.id)
        val hatchedDmg = if (hatchedTrait?.statBonusType == SpellCatalog.PetStatModType.DAMAGE.key) {
            hatchedTrait.statBonusValue
        } else 0
        val hatchedAcc = if (hatchedTrait?.statBonusType == SpellCatalog.PetStatModType.ACCURACY.key) {
            hatchedTrait.statBonusValue
        } else 0

        val universalDmgBonus = equipped
            .filter { !it.isSchoolExclusive && it.slot != GearSlot.PIN }
            .sumOf { it.damageBonus } + hatchedDmg

        val schoolBonuses = mutableMapOf<MagicSchool, Int>()
        equipped.filter { it.isSchoolExclusive }.forEach { item ->
            schoolBonuses[item.school] = (schoolBonuses[item.school] ?: 0) + item.damageBonus
        }

        val masterySchool = effectivePin.masterySchool
        if (masterySchool != null) {
            val primarySchoolBonus = schoolBonuses[wizard.magicSchool] ?: 0
            val channeledBonus = if (masterySchool != wizard.magicSchool) primarySchoolBonus else 0
            schoolBonuses[masterySchool] = (schoolBonuses[masterySchool] ?: 0) + effectivePin.damageBonus + channeledBonus
        }

        return CombatantState(
            id = wizard.userId.ifBlank { "player" },
            name = wizard.wizardName,
            school = wizard.magicSchool,
            hp = wizard.currentHp.toInt().coerceIn(50, wizard.maxHp.toInt()),
            maxHp = wizard.maxHp.toInt(),
            regularPips = 1,
            powerPips = if (Random.nextInt(100) < powerPipChance) 1 else 0,
            accuracyBonus = (wizard.accuracyBonus.toInt() + hatchedAcc).coerceIn(0, 100),
            damageBonusPercent = universalDmgBonus,
            masterySchool = masterySchool,
            schoolDamageBonuses = schoolBonuses,
            isPlayer = true
        )
    }

    fun startDuel(
        wizard: WizardSave,
        enemyTemplate: EnemyTemplate,
        hat: GearItem,
        robe: GearItem,
        wand: GearItem,
        pet: GearItem,
        pin: GearItem,
        powerPipChance: Int,
        battleId: String? = null,
        gauntletId: String = "",
        gauntletStage: Int = 0,
        gauntletTotalStages: Int = 0
    ): DuelState {
        val baseDeck = wizard.deckSpellIds.map { SpellCatalog.getSpell(it) }
        val gearSpells = SpellCatalog.grantedSpellsForGear(hat.id, robe.id, wand.id, pet.id, pin.id)
        val deck = (baseDeck + gearSpells).shuffled()
        val initialHand = deck.take(7)
        val remainingDraw = deck.drop(7)
        val tcDeck = wizard.treasureCards.map { SpellCatalog.getSpell(it) }.shuffled()

        val hatchedTrait = wizard.hatchedTraitFor(pet.id)
        val player = buildCombatantState(wizard, hat, robe, wand, pet, pin, powerPipChance)
        val willCasts = buildWillCastSlots(hat.id, robe.id, wand.id, pet.id, pin.id, hatchedTrait)
        val isDummy = enemyTemplate.id == "training_dummy"

        val enemy = CombatantState(
            id = "enemy_0",
            name = enemyTemplate.name,
            school = enemyTemplate.school,
            hp = enemyTemplate.maxHp,
            maxHp = enemyTemplate.maxHp,
            regularPips = if (enemyTemplate.isBoss) 2 else 1,
            powerPips = if (enemyTemplate.isBoss) 1 else 0,
            isPlayer = false,
            isBoss = enemyTemplate.isBoss,
            templateId = enemyTemplate.id
        )

        val introText = if (isDummy) {
            "Sparring started vs Arcane Training Dummy! Practice rotations & watch live DPS."
        } else if (gauntletId.isNotBlank() && gauntletStage > 0) {
            "Gauntlet Chamber $gauntletStage/$gauntletTotalStages — ${enemyTemplate.name} awaits!"
        } else {
            "You entered the Duel Circle against ${enemyTemplate.name}!"
        }

        return DuelState(
            battleId = battleId,
            hostId = wizard.userId,
            round = 1,
            phase = DuelPhase.PLANNING,
            player = player,
            teammates = listOf(
                TeammateUiState(
                    userId = wizard.userId,
                    combatant = player,
                    appearance = wizard.appearance,
                    slotIndex = 0,
                    hasSubmittedAction = false,
                    equippedHatId = hat.id,
                    equippedRobeId = robe.id,
                    equippedWandId = wand.id,
                    equippedPetId = pet.id,
                    teamIndex = 0,
                    equippedBadgeId = wizard.equippedBadgeId,
                    cosmeticHatId = wizard.cosmeticHatId,
                    cosmeticRobeId = wizard.cosmeticRobeId,
                    cosmeticWandId = wizard.cosmeticWandId,
                    equippedPetName = wizard.petDisplayName()
                )
            ),
            enemies = listOf(enemy),
            enemyTemplate = enemyTemplate,
            drawPile = remainingDraw,
            hand = initialHand,
            treasureDeck = tcDeck,
            hatId = hat.id,
            robeId = robe.id,
            wandId = wand.id,
            petId = pet.id,
            pinId = pin.id,
            hatchedTrait = hatchedTrait,
            willCastSlots = willCasts,
            combatLog = listOf(introText),
            turnSecondsRemaining = 30,
            isTrainingDummy = isDummy,
            gauntletId = gauntletId,
            gauntletStage = gauntletStage,
            gauntletTotalStages = gauntletTotalStages
        )
    }

    fun buildWillCastSlots(
        hatId: String,
        robeId: String,
        wandId: String,
        petId: String,
        pinId: String,
        hatchedTrait: HatchedPetTrait? = null
    ): List<WillCastSlotState> = SpellCatalog.willCastsForEquipped(hatId, robeId, wandId, petId, pinId, hatchedTrait).map { wc ->
        WillCastSlotState(
            id = wc.id,
            gearId = wc.gear.id,
            gearName = wc.gear.name,
            fromPet = wc.gear.slot == GearSlot.PET,
            spell = SpellCatalog.getSpell(wc.ability.spellId),
            label = wc.ability.label,
            cooldownRounds = wc.ability.cooldownRounds,
            remainingCooldown = 0
        )
    }

    fun spendPips(combatant: CombatantState, cost: Int, spellSchool: MagicSchool): CombatantState {
        if (cost <= 0) return combatant
        var remaining = cost
        var pp = combatant.powerPips
        var rp = combatant.regularPips
        val ppValue = if (spellSchool == combatant.school || spellSchool == combatant.masterySchool) 2 else 1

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
                spellId = "pass",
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
                spellId = spell.id,
                spellName = spell.name,
                spellKind = spell.kind,
                fizzled = true,
                amount = 0,
                isHeal = false,
                summaryText = "${spell.name} FIZZLED! ($effectiveAcc% accuracy)"
            )
            val updated = state.copy(
                hand = newHand,
                discardPile = if (spell.isTreasureCard) state.discardPile else state.discardPile + spell,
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

        val isDmgHit = !fx.isHeal && fx.amount > 0 && spell.kind in listOf(
            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN
        )
        val revivedEnemies = if (state.isTrainingDummy) {
            nextEnemies.map { if (!it.isAlive) it.copy(hp = it.maxHp, overTimes = emptyList()) else it }
        } else nextEnemies
        val nextPhase = if (!state.isTrainingDummy && revivedEnemies.none { it.isAlive }) DuelPhase.VICTORY else state.phase
        val droppedGear = if (nextPhase == DuelPhase.VICTORY) rollGearDrop(state.enemyTemplate) else null
        val droppedFurniture = if (nextPhase == DuelPhase.VICTORY) rollBonusDrop(state.enemyTemplate.furnitureDrops) else null
        val droppedCastle = if (nextPhase == DuelPhase.VICTORY) rollBonusDrop(state.enemyTemplate.castleDrops) else null
        val updated = state.copy(
            player = nextPlayer,
            enemies = revivedEnemies,
            phase = nextPhase,
            hand = newHand,
            discardPile = if (spell.isTreasureCard) state.discardPile else state.discardPile + spell,
            selectedHandIndex = null,
            lastFx = fx,
            combatLog = (listOf(fx.summaryText) + state.combatLog).take(12),
            totalDamageDealt = state.totalDamageDealt + if (isDmgHit) fx.amount else 0,
            peakHitDamage = if (isDmgHit) maxOf(state.peakHitDamage, fx.amount) else state.peakHitDamage,
            xpReward = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.xpReward else 0,
            goldReward = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.goldReward else 0,
            tcRewardId = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.tcDropId else null,
            gearDropId = droppedGear,
            furnitureDropId = droppedFurniture,
            castleDropId = droppedCastle
        )
        return updated to fx
    }

    fun resolvePlayerWillCast(
        state: DuelState,
        willCastId: String,
        targetEnemyIndex: Int = 0
    ): Pair<DuelState, CastFxEvent> {
        val slot = state.willCastSlots.firstOrNull { it.id == willCastId && it.isReady }
            ?: return state to CastFxEvent(
                fromPlayer = true,
                school = state.player.school,
                spellId = "pass",
                spellName = "Will-Cast Unavailable",
                fizzled = false,
                amount = 0,
                isHeal = false,
                summaryText = "${state.player.name}'s Will-Cast is on cooldown."
            )

        val spell = slot.spell
        val nextSlots = state.willCastSlots.map {
            if (it.id == slot.id) it.copy(remainingCooldown = slot.cooldownRounds + 1) else it
        }
        val tagPrefix = if (slot.fromPet) "[Pet Will-Cast]" else "[Gear Will-Cast]"
        val effectiveAcc = (spell.accuracy + state.player.accuracyBonus).coerceAtMost(100)
        if (Random.nextInt(100) >= effectiveAcc) {
            val fx = CastFxEvent(
                fromPlayer = true,
                fromPet = slot.fromPet,
                school = spell.school,
                spellId = spell.id,
                spellName = spell.name,
                spellKind = spell.kind,
                fizzled = true,
                amount = 0,
                isHeal = false,
                summaryText = "$tagPrefix ${spell.name} FIZZLED! ($effectiveAcc% acc)"
            )
            val updated = state.copy(
                willCastSlots = nextSlots,
                selectedHandIndex = null,
                lastFx = fx,
                combatLog = (listOf(fx.summaryText) + state.combatLog).take(12)
            )
            return updated to fx
        }

        val (nextPlayer, nextEnemies, rawFx) = applySpellEffect(
            caster = state.player,
            enemies = state.enemies,
            targetEnemyIndex = targetEnemyIndex,
            spell = spell,
            fromPlayer = true
        )
        val fx = rawFx.copy(
            fromPet = slot.fromPet,
            summaryText = "$tagPrefix ${rawFx.summaryText}"
        )
        val isDmgHit = !fx.isHeal && fx.amount > 0 && spell.kind in listOf(
            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN
        )
        val revivedEnemies = if (state.isTrainingDummy) {
            nextEnemies.map { if (!it.isAlive) it.copy(hp = it.maxHp, overTimes = emptyList()) else it }
        } else nextEnemies
        val nextPhase = if (!state.isTrainingDummy && revivedEnemies.none { it.isAlive }) DuelPhase.VICTORY else state.phase
        val droppedGear = if (nextPhase == DuelPhase.VICTORY) rollGearDrop(state.enemyTemplate) else null
        val droppedFurniture = if (nextPhase == DuelPhase.VICTORY) rollBonusDrop(state.enemyTemplate.furnitureDrops) else null
        val droppedCastle = if (nextPhase == DuelPhase.VICTORY) rollBonusDrop(state.enemyTemplate.castleDrops) else null

        val updated = state.copy(
            player = nextPlayer,
            enemies = revivedEnemies,
            phase = nextPhase,
            willCastSlots = nextSlots,
            selectedHandIndex = null,
            lastFx = fx,
            combatLog = (listOf(fx.summaryText) + state.combatLog).take(12),
            totalDamageDealt = state.totalDamageDealt + if (isDmgHit) fx.amount else 0,
            peakHitDamage = if (isDmgHit) maxOf(state.peakHitDamage, fx.amount) else state.peakHitDamage,
            xpReward = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.xpReward else 0,
            goldReward = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.goldReward else 0,
            tcRewardId = if (nextPhase == DuelPhase.VICTORY) state.enemyTemplate.tcDropId else null,
            gearDropId = droppedGear,
            furnitureDropId = droppedFurniture,
            castleDropId = droppedCastle
        )
        return updated to fx
    }

    fun rollPlayerMayCast(
        state: DuelState,
        targetEnemyIndex: Int = 0
    ): Pair<DuelState, CastFxEvent?> {
        if (state.phase == DuelPhase.VICTORY ||
            state.phase == DuelPhase.DEFEAT ||
            state.phase == DuelPhase.FLED ||
            state.enemies.none { it.isAlive }
        ) {
            return state to null
        }

        val candidates = SpellCatalog.mayCastsForEquipped(
            state.hatId, state.robeId, state.wandId, state.petId, state.pinId, state.hatchedTrait
        )
        val rolledState = if (candidates.isNotEmpty()) state.copy(mayCastRolls = state.mayCastRolls + 1) else state
        for (mc in candidates) {
            if (Random.nextInt(100) < mc.ability.chancePercent) {
                val spell = SpellCatalog.getSpell(mc.ability.spellId)
                val fromPet = mc.gear.slot == GearSlot.PET
                val (nextPlayer, nextEnemies, rawFx) = applySpellEffect(
                    caster = rolledState.player,
                    enemies = rolledState.enemies,
                    targetEnemyIndex = targetEnemyIndex,
                    spell = spell,
                    fromPlayer = true
                )
                val prefix = if (fromPet) "[Pet May-Cast]" else "[Gear May-Cast]"
                val fx = rawFx.copy(
                    fromPet = fromPet,
                    summaryText = "$prefix ${mc.ability.label}: ${rawFx.summaryText}"
                )
                val isDmgHit = !fx.isHeal && fx.amount > 0 && spell.kind in listOf(
                    SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN
                )
                val revivedEnemies = if (rolledState.isTrainingDummy) {
                    nextEnemies.map { if (!it.isAlive) it.copy(hp = it.maxHp, overTimes = emptyList()) else it }
                } else nextEnemies
                val nextPhase = if (!rolledState.isTrainingDummy && revivedEnemies.none { it.isAlive }) DuelPhase.VICTORY else rolledState.phase
                val droppedGear = if (nextPhase == DuelPhase.VICTORY) rollGearDrop(rolledState.enemyTemplate) else null
                val droppedFurniture = if (nextPhase == DuelPhase.VICTORY) rollBonusDrop(rolledState.enemyTemplate.furnitureDrops) else null
                val droppedCastle = if (nextPhase == DuelPhase.VICTORY) rollBonusDrop(rolledState.enemyTemplate.castleDrops) else null
                val updated = rolledState.copy(
                    player = nextPlayer,
                    enemies = revivedEnemies,
                    phase = nextPhase,
                    lastFx = fx,
                    combatLog = (listOf(fx.summaryText) + rolledState.combatLog).take(12),
                    totalDamageDealt = rolledState.totalDamageDealt + if (isDmgHit) fx.amount else 0,
                    peakHitDamage = if (isDmgHit) maxOf(rolledState.peakHitDamage, fx.amount) else rolledState.peakHitDamage,
                    mayCastProcs = rolledState.mayCastProcs + 1,
                    xpReward = if (nextPhase == DuelPhase.VICTORY) rolledState.enemyTemplate.xpReward else rolledState.xpReward,
                    goldReward = if (nextPhase == DuelPhase.VICTORY) rolledState.enemyTemplate.goldReward else rolledState.goldReward,
                    tcRewardId = if (nextPhase == DuelPhase.VICTORY) rolledState.enemyTemplate.tcDropId else rolledState.tcRewardId,
                    gearDropId = droppedGear ?: rolledState.gearDropId,
                    furnitureDropId = droppedFurniture ?: rolledState.furnitureDropId,
                    castleDropId = droppedCastle ?: rolledState.castleDropId
                )
                return updated to fx
            }
        }
        return rolledState to null
    }

    fun advanceNextRound(state: DuelState, powerPipChance: Int): DuelState {
        if (state.phase == DuelPhase.VICTORY || state.phase == DuelPhase.DEFEAT || state.phase == DuelPhase.FLED) {
            return state
        }

        var player = tickOverTimes(state.player)
        var enemies = state.enemies.map { tickOverTimes(it) }
        if (state.isTrainingDummy) {
            enemies = enemies.map { if (!it.isAlive) it.copy(hp = it.maxHp, overTimes = emptyList()) else it }
        }

        if (!player.isAlive) {
            return state.copy(player = player, enemies = enemies, phase = DuelPhase.DEFEAT)
        }
        if (!state.isTrainingDummy && enemies.none { it.isAlive }) {
            return state.copy(
                player = player,
                enemies = enemies,
                phase = DuelPhase.VICTORY,
                xpReward = state.enemyTemplate.xpReward,
                goldReward = state.enemyTemplate.goldReward,
                tcRewardId = state.enemyTemplate.tcDropId,
                gearDropId = rollGearDrop(state.enemyTemplate),
                furnitureDropId = rollBonusDrop(state.enemyTemplate.furnitureDrops),
                castleDropId = rollBonusDrop(state.enemyTemplate.castleDrops)
            )
        }

        player = grantRoundPip(player, powerPipChance)
        enemies = enemies.map { e ->
            val eChance = if (e.isBoss) 45 else 20
            grantRoundPip(e, eChance)
        }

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
            willCastSlots = state.willCastSlots.map {
                it.copy(remainingCooldown = (it.remainingCooldown - 1).coerceAtLeast(0))
            },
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
        val nextEnemies = enemies.toMutableList()
        var summary = "${caster.name} cast ${spell.name}!"
        var amount = 0
        var isHeal = false

        val preferredIdx = targetEnemyIndex.coerceIn(0, nextEnemies.lastIndex)
        val livingSingleIdx = if (nextEnemies[preferredIdx].isAlive) {
            preferredIdx
        } else {
            nextEnemies.indexOfFirst { it.isAlive }.takeIf { it >= 0 } ?: preferredIdx
        }
        var resolvedTargetSlot = livingSingleIdx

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
                    val idx = livingSingleIdx
                    resolvedTargetSlot = idx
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
                    val idx = livingSingleIdx
                    resolvedTargetSlot = idx
                    val target = nextEnemies[idx]
                    nextEnemies[idx] = target.copy(weaknesses = target.weaknesses + weak)
                    summary = "${caster.name} afflicted ${target.name} with -${spell.modifierPercent}% Weakness."
                } else {
                    summary = "${caster.name} cast Weakness (-${spell.modifierPercent}%)."
                }
            }

            SpellKind.HEAL, SpellKind.HOT -> {
                isHeal = true
                val healMult = 1.0 + (nextCaster.effectiveDamageBonus(spell.school) / 200.0)
                val healAmt = (spell.minPower * healMult).roundToInt().coerceAtLeast(spell.minPower)
                val tickAmt = (spell.dotPerTick * healMult).roundToInt().coerceAtLeast(spell.dotPerTick)
                amount = healAmt
                nextCaster = nextCaster.copy(hp = (nextCaster.hp + healAmt).coerceAtMost(nextCaster.maxHp))
                if (spell.kind == SpellKind.HOT && spell.ticks > 0) {
                    nextCaster = nextCaster.copy(
                        overTimes = nextCaster.overTimes + OverTimeEffect(
                            id = "${spell.id}_${System.nanoTime()}",
                            isHeal = true,
                            school = spell.school,
                            perTick = tickAmt,
                            remainingTicks = spell.ticks,
                            label = "+$tickAmt/rd"
                        )
                    )
                }
                summary = "${caster.name} cast ${spell.name} (+$healAmt HP)!"
            }

            SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN -> {
                val baseRoll = if (spell.maxPower > spell.minPower) {
                    Random.nextInt(spell.minPower, spell.maxPower + 1)
                } else spell.minPower

                val matchingBlades = nextCaster.blades.filter { it.school == null || it.school == spell.school }
                val remainingBlades = nextCaster.blades - matchingBlades.toSet()
                val weakness = nextCaster.weaknesses.firstOrNull()
                val remainingWeaknesses = if (weakness != null) nextCaster.weaknesses.drop(1) else nextCaster.weaknesses

                val gearSchoolDmg = nextCaster.effectiveDamageBonus(spell.school)
                var mult = 1.0 + (gearSchoolDmg / 100.0)
                matchingBlades.forEach { mult *= (1.0 + it.percent / 100.0) }
                if (weakness != null) mult *= (1.0 - weakness.percent / 100.0)
                nextCaster = nextCaster.copy(blades = remainingBlades, weaknesses = remainingWeaknesses)

                if (fromPlayer) {
                    val indices = if (spell.kind == SpellKind.AOE_DAMAGE) {
                        nextEnemies.indices.toList()
                    } else {
                        resolvedTargetSlot = livingSingleIdx
                        listOf(livingSingleIdx)
                    }
                    if (spell.kind == SpellKind.AOE_DAMAGE) {
                        resolvedTargetSlot = nextEnemies.indexOfFirst { it.isAlive }.takeIf { it >= 0 } ?: 0
                    }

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
                            val boostedDot = (spell.dotPerTick * (1.0 + gearSchoolDmg / 100.0)).roundToInt()
                            target.overTimes + OverTimeEffect(
                                id = "${spell.id}_${System.nanoTime()}",
                                isHeal = false,
                                school = spell.school,
                                perTick = boostedDot,
                                remainingTicks = spell.ticks,
                                label = "-$boostedDot/rd"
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
                        summary = "${spell.name} dealt $totalDealt ${spell.school.displayName} dmg!"
                    }
                } else {
                    amount = (baseRoll * mult).roundToInt().coerceAtLeast(5)
                    summary = "${caster.name} cast ${spell.name} for $amount damage!"
                }
            }
        }

        val fx = CastFxEvent(
            fromPlayer = fromPlayer,
            targetSlot = resolvedTargetSlot,
            school = spell.school,
            spellId = spell.id,
            spellName = spell.name,
            spellKind = spell.kind,
            fizzled = false,
            amount = amount,
            isHeal = isHeal,
            summaryText = summary
        )
        return Triple(nextCaster, nextEnemies, fx)
    }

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
                spellId = spell.id,
                spellName = spell.name,
                spellKind = spell.kind,
                fizzled = false,
                amount = amount,
                isHeal = isHeal,
                summaryText = summary
            )
        )
    }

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
                spellId = "pass",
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
                spellId = chosen.id,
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

    fun resolveCoopRound(
        battle: CoopDuelBattle,
        enemyTemplate: EnemyTemplate,
        timedOutForcedPass: Boolean = false
    ): Map<String, Any> {
        if (battle.isPvp) {
            return resolvePvpRound(battle, timedOutForcedPass)
        }
        val slotList = battle.orderedPlayers
        val mutableSlots = slotList.associateBy { it.userId }.toMutableMap()
        val combatantByUid = slotList.associate { it.userId to it.toCombatantState() }.toMutableMap()
        val enemySlots = battle.orderedEnemies.toMutableList()
        val enemyCombatants = enemySlots.map { it.toCombatantState() }.toMutableList()
        val roundEvents = mutableListOf<CoopRoundEvent>()
        val logEntries = mutableListOf<String>()

        fun snapshotHps(): Map<String, Int> = combatantByUid.mapValues { it.value.hp }
        fun snapshotEnemyHps(): Map<String, Int> = enemyCombatants.mapIndexed { idx, e -> idx.toString() to e.hp }.toMap()
        fun primaryEnemyHp(): Int = enemyCombatants.firstOrNull()?.hp ?: 0

        fun executeCoopWizardSpell(
            slot: CoopPlayerSlot,
            casterNow: CombatantState,
            spell: SpellDef,
            targetEnemyIndex: Int,
            targetAllyUid: String,
            spendCost: Boolean,
            fromPet: Boolean,
            prefixTag: String? = null
        ): Boolean {
            val spentCaster = if (spendCost) spendPips(casterNow, spell.pipCost, spell.school) else casterNow
            val tag = if (prefixTag != null) "$prefixTag " else ""

            fun resolveAllySlot(preferredUid: String, fallbackWounded: Boolean): CoopPlayerSlot {
                val explicit = preferredUid.takeIf { it.isNotBlank() }?.let { uid ->
                    combatantByUid[uid]?.takeIf { it.isAlive }?.let { mutableSlots[uid] }
                }
                if (explicit != null) return explicit
                if (fallbackWounded) {
                    val wounded = combatantByUid.values
                        .filter { it.isAlive }
                        .minByOrNull { it.hp.toFloat() / it.maxHp.coerceAtLeast(1) }
                    if (wounded != null) return mutableSlots[wounded.id] ?: slot
                }
                return slot
            }

            if (spell.kind == SpellKind.HEAL || spell.kind == SpellKind.HOT) {
                val targetSlot = resolveAllySlot(targetAllyUid, fallbackWounded = targetAllyUid.isBlank())
                val healTargetEntry = combatantByUid[targetSlot.userId] ?: spentCaster
                val healMult = 1.0 + (spentCaster.effectiveDamageBonus(spell.school) / 200.0)
                val healAmt = (spell.minPower * healMult).roundToInt().coerceAtLeast(spell.minPower)
                val tickAmt = (spell.dotPerTick * healMult).roundToInt().coerceAtLeast(spell.dotPerTick)
                val baseTarget = if (targetSlot.userId == slot.userId) spentCaster else healTargetEntry
                var updatedTarget = baseTarget.copy(
                    hp = (baseTarget.hp + healAmt).coerceAtMost(baseTarget.maxHp)
                )
                if (spell.kind == SpellKind.HOT && spell.ticks > 0) {
                    updatedTarget = updatedTarget.copy(
                        overTimes = updatedTarget.overTimes + OverTimeEffect(
                            id = "${spell.id}_${System.nanoTime()}",
                            isHeal = true,
                            school = spell.school,
                            perTick = tickAmt,
                            remainingTicks = spell.ticks,
                            label = "+$tickAmt/rd"
                        )
                    )
                }
                combatantByUid[slot.userId] = spentCaster
                combatantByUid[updatedTarget.id] = updatedTarget
                if (updatedTarget.id != slot.userId) {
                    val splash = (healAmt * 0.4f).roundToInt()
                    combatantByUid[slot.userId] = spentCaster.copy(
                        hp = (spentCaster.hp + splash).coerceAtMost(spentCaster.maxHp)
                    )
                }
                val summary = tag + if (updatedTarget.id == slot.userId) {
                    "${casterNow.name} cast ${spell.name} (+$healAmt HP)!"
                } else {
                    "${casterNow.name} cast ${spell.name} on ${updatedTarget.name} (+$healAmt HP)!"
                }
                logEntries.add(summary)
                val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = true,
                        fromPet = fromPet,
                        casterUid = slot.userId,
                        casterName = casterNow.name,
                        casterSlot = slot.slotIndex,
                        targetSlot = targetSlot.slotIndex,
                        school = spell.school.name,
                        spellId = spell.id,
                        spellName = spell.name,
                        spellKind = spell.kind.name,
                        fizzled = false,
                        amount = healAmt,
                        isHeal = true,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps(),
                        casterRegularPipsAfter = postCastPips.regularPips,
                        casterPowerPipsAfter = postCastPips.powerPips
                    )
                )
            } else if (spell.kind == SpellKind.BLADE) {
                val blade = BladeEffect(
                    id = "${spell.id}_${System.nanoTime()}",
                    school = spell.targetSchool,
                    percent = spell.modifierPercent,
                    label = "+${spell.modifierPercent}% ${spell.targetSchool?.displayName ?: "All"}"
                )
                combatantByUid[slot.userId] = spentCaster
                val summary: String
                val targetSlotIdx: Int
                if (spell.targetSchool == null && combatantByUid.size > 1 && (targetAllyUid.isBlank() || targetAllyUid == slot.userId)) {
                    combatantByUid.keys.toList().forEach { uid ->
                        val c = combatantByUid[uid] ?: return@forEach
                        if (c.isAlive) {
                            combatantByUid[uid] = c.copy(blades = c.blades + blade)
                        }
                    }
                    summary = "$tag${casterNow.name} empowered the party with ${spell.name} (+${spell.modifierPercent}%)!"
                    targetSlotIdx = slot.slotIndex
                } else {
                    val targetSlot = resolveAllySlot(targetAllyUid, fallbackWounded = false)
                    val targetC = combatantByUid[targetSlot.userId] ?: spentCaster
                    combatantByUid[targetSlot.userId] = targetC.copy(blades = targetC.blades + blade)
                    summary = if (targetSlot.userId == slot.userId) {
                        "$tag${casterNow.name} cast ${spell.name} (+${spell.modifierPercent}%)."
                    } else {
                        "$tag${casterNow.name} cast ${spell.name} on ${targetC.name} (+${spell.modifierPercent}%)!"
                    }
                    targetSlotIdx = targetSlot.slotIndex
                }
                logEntries.add(summary)
                val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = true,
                        fromPet = fromPet,
                        casterUid = slot.userId,
                        casterName = casterNow.name,
                        casterSlot = slot.slotIndex,
                        targetSlot = targetSlotIdx,
                        school = spell.school.name,
                        spellId = spell.id,
                        spellName = spell.name,
                        spellKind = spell.kind.name,
                        fizzled = false,
                        amount = 0,
                        isHeal = false,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps(),
                        casterRegularPipsAfter = postCastPips.regularPips,
                        casterPowerPipsAfter = postCastPips.powerPips
                    )
                )
            } else if (spell.kind == SpellKind.SHIELD) {
                val shield = ShieldEffect(
                    id = "${spell.id}_${System.nanoTime()}",
                    school = spell.targetSchool,
                    percent = spell.modifierPercent,
                    label = "-${spell.modifierPercent}% Shield"
                )
                combatantByUid[slot.userId] = spentCaster
                val targetSlot = resolveAllySlot(targetAllyUid, fallbackWounded = false)
                val targetC = combatantByUid[targetSlot.userId] ?: spentCaster
                combatantByUid[targetSlot.userId] = targetC.copy(shields = targetC.shields + shield)
                val summary = if (targetSlot.userId == slot.userId) {
                    "$tag${casterNow.name} raised ${spell.name} (-${spell.modifierPercent}%)."
                } else {
                    "$tag${casterNow.name} shielded ${targetC.name} with ${spell.name} (-${spell.modifierPercent}%)!"
                }
                logEntries.add(summary)
                val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = true,
                        fromPet = fromPet,
                        casterUid = slot.userId,
                        casterName = casterNow.name,
                        casterSlot = slot.slotIndex,
                        targetSlot = targetSlot.slotIndex,
                        school = spell.school.name,
                        spellId = spell.id,
                        spellName = spell.name,
                        spellKind = spell.kind.name,
                        fizzled = false,
                        amount = 0,
                        isHeal = false,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps(),
                        casterRegularPipsAfter = postCastPips.regularPips,
                        casterPowerPipsAfter = postCastPips.powerPips
                    )
                )
            } else {
                val (nextCaster, nextEnemies, fx) = applySpellEffect(
                    caster = spentCaster,
                    enemies = enemyCombatants,
                    targetEnemyIndex = targetEnemyIndex.coerceIn(0, enemyCombatants.lastIndex),
                    spell = spell,
                    fromPlayer = true
                )
                combatantByUid[slot.userId] = nextCaster
                enemyCombatants.clear()
                enemyCombatants.addAll(nextEnemies)
                val summary = "$tag${fx.summaryText}"
                logEntries.add(summary)
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = true,
                        fromPet = fromPet,
                        casterUid = slot.userId,
                        casterName = casterNow.name,
                        casterSlot = slot.slotIndex,
                        targetSlot = fx.targetSlot,
                        school = spell.school.name,
                        spellId = spell.id,
                        spellName = spell.name,
                        spellKind = spell.kind.name,
                        fizzled = false,
                        amount = fx.amount,
                        isHeal = fx.isHeal,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps(),
                        casterRegularPipsAfter = nextCaster.regularPips,
                        casterPowerPipsAfter = nextCaster.powerPips
                    )
                )
            }
            return true
        }

        // 1. Living teammates cast (or trigger Will-Cast + May-Cast) in slot order
        for (slot in slotList) {
            if (enemyCombatants.none { it.isAlive }) break
            val casterInitial = combatantByUid[slot.userId] ?: continue
            if (!casterInitial.isAlive) continue

            val action = battle.pendingActions[slot.userId]
            val isCast = action != null && action.round == battle.round && action.type == "cast" && action.spellId.isNotBlank()
            val isWillCast = action != null && action.round == battle.round && action.type == "will_cast" && action.spellId.isNotBlank()
            if (!isCast && !isWillCast) {
                val summary = if (timedOutForcedPass && (action == null || action.round != battle.round)) {
                    "${casterInitial.name} timed out — forced Pass!"
                } else {
                    "${casterInitial.name} passed to save Pips."
                }
                logEntries.add(summary)
                continue
            }

            val spell = SpellCatalog.getSpell(action.spellId)
            val slotTrait = if (slot.hatchedMayCastId.isNotBlank() || slot.hatchedWillCastId.isNotBlank()) {
                HatchedPetTrait(
                    mayCastSpellId = slot.hatchedMayCastId,
                    willCastSpellId = slot.hatchedWillCastId
                )
            } else null
            val fromPetWillCast = isWillCast && (
                action.willCastId.startsWith("${slot.equippedPetId}:") ||
                    SpellCatalog.willCastsForEquipped(slot.equippedHatId, slot.equippedRobeId, slot.equippedWandId, slot.equippedPetId, "", slotTrait)
                        .any { it.id == action.willCastId && it.gear.slot == GearSlot.PET }
                )
            if (isCast && casterInitial.availablePipsFor(spell.school) < spell.pipCost) {
                val summary = "${casterInitial.name} lacked Pips for ${spell.name} and passed."
                logEntries.add(summary)
                continue
            }

            val effectiveAcc = (spell.accuracy + casterInitial.accuracyBonus).coerceAtMost(100)
            if (Random.nextInt(100) >= effectiveAcc) {
                val summary = "${casterInitial.name}'s ${spell.name} FIZZLED! ($effectiveAcc% accuracy)"
                logEntries.add(summary)
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = true,
                        fromPet = fromPetWillCast,
                        casterUid = slot.userId,
                        casterName = casterInitial.name,
                        casterSlot = slot.slotIndex,
                        targetSlot = slot.slotIndex,
                        school = spell.school.name,
                        spellId = spell.id,
                        spellName = spell.name,
                        spellKind = spell.kind.name,
                        fizzled = true,
                        amount = 0,
                        isHeal = false,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps()
                    )
                )
                continue
            }

            val willPrefix = if (isWillCast) (if (fromPetWillCast) "[Pet Will-Cast]" else "[Gear Will-Cast]") else null
            executeCoopWizardSpell(
                slot = slot,
                casterNow = casterInitial,
                spell = spell,
                targetEnemyIndex = action.targetEnemyIndex,
                targetAllyUid = action.targetAllyUid,
                spendCost = isCast,
                fromPet = fromPetWillCast,
                prefixTag = willPrefix
            )

            // Roll Gear/Pet May-Cast trigger after a successful wizard cast
            if (enemyCombatants.any { it.isAlive }) {
                val mayCasts = SpellCatalog.mayCastsForEquipped(
                    slot.equippedHatId, slot.equippedRobeId, slot.equippedWandId, slot.equippedPetId, "", slotTrait
                )
                val triggered = mayCasts.firstOrNull { Random.nextInt(100) < it.ability.chancePercent }
                val updatedSelf = combatantByUid[slot.userId]
                if (triggered != null && updatedSelf != null && updatedSelf.isAlive) {
                    val mcFromPet = triggered.gear.slot == GearSlot.PET
                    val mcPrefix = if (mcFromPet) "[Pet May-Cast: ${triggered.ability.label}]" else "[Gear May-Cast: ${triggered.ability.label}]"
                    val mcSpell = SpellCatalog.getSpell(triggered.ability.spellId)
                    executeCoopWizardSpell(
                        slot = slot,
                        casterNow = updatedSelf,
                        spell = mcSpell,
                        targetEnemyIndex = action.targetEnemyIndex,
                        targetAllyUid = if (mcSpell.kind == SpellKind.HEAL || mcSpell.kind == SpellKind.HOT) "" else slot.userId,
                        spendCost = false,
                        fromPet = mcFromPet,
                        prefixTag = mcPrefix
                    )
                }
            }
        }

        // Check immediate Victory after player casts
        if (enemyCombatants.none { it.isAlive }) {
            return buildTerminalBattleUpdates(
                battle = battle,
                enemyTemplate = enemyTemplate,
                enemySlots = enemySlots,
                enemyCombatants = enemyCombatants,
                mutableSlots = mutableSlots,
                combatantByUid = combatantByUid,
                roundEvents = roundEvents,
                logEntries = logEntries,
                terminalStatus = "victory"
            )
        }

        // 2. Each living Enemy takes a turn against living wizards
        for (eIdx in enemyCombatants.indices) {
            val enemyNow = enemyCombatants[eIdx]
            if (!enemyNow.isAlive) continue

            val livingTeammates = slotList.mapNotNull { combatantByUid[it.userId]?.takeIf { c -> c.isAlive } }
            if (livingTeammates.isEmpty()) break

            val eTemplate = WorldData.enemyTemplates[enemySlots[eIdx].enemyId] ?: enemyTemplate
            val availableEnemySpells = eTemplate.spellIds
                .map { SpellCatalog.getSpell(it) }
                .filter { enemyNow.availablePipsFor(it.school) >= it.pipCost }
            val chosen = availableEnemySpells
                .filter {
                    when (it.kind) {
                        SpellKind.SHIELD -> enemyNow.shields.size < 2 && Random.nextInt(100) < 35
                        SpellKind.BLADE -> enemyNow.blades.size < 2 && Random.nextInt(100) < 40
                        SpellKind.WEAKNESS -> livingTeammates.first().weaknesses.isEmpty() && Random.nextInt(100) < 30
                        else -> true
                    }
                }
                .maxByOrNull { it.pipCost * 10 + Random.nextInt(15) }
                ?: availableEnemySpells.firstOrNull()

            if (chosen == null) {
                val summary = "${enemyNow.name} passes to gather Pips."
                logEntries.add(summary)
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = false,
                        casterUid = "enemy_$eIdx",
                        casterName = enemyNow.name,
                        casterSlot = eIdx,
                        targetSlot = 0,
                        school = enemyNow.school.name,
                        spellId = "pass",
                        spellName = "Pass",
                        spellKind = SpellKind.BLADE.name,
                        fizzled = false,
                        amount = 0,
                        isHeal = false,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps()
                    )
                )
            } else if (Random.nextInt(100) >= chosen.accuracy) {
                val summary = "${enemyNow.name}'s ${chosen.name} FIZZLED!"
                logEntries.add(summary)
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = false,
                        casterUid = "enemy_$eIdx",
                        casterName = enemyNow.name,
                        casterSlot = eIdx,
                        targetSlot = 0,
                        school = chosen.school.name,
                        spellId = chosen.id,
                        spellName = chosen.name,
                        spellKind = chosen.kind.name,
                        fizzled = true,
                        amount = 0,
                        isHeal = false,
                        summaryText = summary,
                        enemyHpAfter = primaryEnemyHp(),
                        enemyHpsAfter = snapshotEnemyHps(),
                        playerHpsAfter = snapshotHps()
                    )
                )
            } else {
                val spentEnemy = spendPips(enemyNow, chosen.pipCost, chosen.school)
                if (chosen.kind == SpellKind.AOE_DAMAGE && livingTeammates.size > 1) {
                    val matchingBlades = spentEnemy.blades.filter { it.school == null || it.school == chosen.school }
                    val weakness = spentEnemy.weaknesses.firstOrNull()
                    var totalHit = 0
                    val baseRoll = if (chosen.maxPower > chosen.minPower) {
                        Random.nextInt(chosen.minPower, chosen.maxPower + 1)
                    } else chosen.minPower
                    for (victim in livingTeammates) {
                        var mult = 1.0
                        matchingBlades.forEach { mult *= (1.0 + it.percent / 100.0) }
                        if (weakness != null) mult *= (1.0 - weakness.percent / 100.0)
                        val matchingTraps = victim.traps.filter { it.school == null || it.school == chosen.school }
                        matchingTraps.forEach { mult *= (1.0 + it.percent / 100.0) }
                        val matchingShield = victim.shields.lastOrNull { it.school == null || it.school == chosen.school }
                        if (matchingShield != null) mult *= (1.0 - matchingShield.percent / 100.0)
                        val dmg = (baseRoll * mult).roundToInt().coerceAtLeast(5)
                        totalHit = maxOf(totalHit, dmg)
                        combatantByUid[victim.id] = victim.copy(
                            hp = (victim.hp - dmg).coerceAtLeast(0),
                            traps = victim.traps - matchingTraps.toSet(),
                            shields = if (matchingShield != null) victim.shields - matchingShield else victim.shields
                        )
                    }
                    enemyCombatants[eIdx] = spentEnemy.copy(
                        blades = spentEnemy.blades - matchingBlades.toSet(),
                        weaknesses = if (weakness != null) spentEnemy.weaknesses.drop(1) else spentEnemy.weaknesses
                    )
                    val summary = "${enemyNow.name} blasted all Wizards with ${chosen.name} (~$totalHit dmg)!"
                    logEntries.add(summary)
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = false,
                            casterUid = "enemy_$eIdx",
                            casterName = enemyNow.name,
                            casterSlot = eIdx,
                            targetSlot = mutableSlots[livingTeammates.first().id]?.slotIndex ?: 0,
                            school = chosen.school.name,
                            spellId = chosen.id,
                            spellName = chosen.name,
                            spellKind = chosen.kind.name,
                            fizzled = false,
                            amount = totalHit,
                            isHeal = false,
                            summaryText = summary,
                            enemyHpAfter = primaryEnemyHp(),
                            enemyHpsAfter = snapshotEnemyHps(),
                            playerHpsAfter = snapshotHps()
                        )
                    )
                } else {
                    val chosenTarget = livingTeammates.random()
                    val (updatedVictim, updatedEnemies, fx) = applySpellEffectForEnemy(
                        enemy = spentEnemy,
                        player = chosenTarget,
                        enemies = enemyCombatants,
                        spell = chosen
                    )
                    enemyCombatants.clear()
                    enemyCombatants.addAll(updatedEnemies)
                    combatantByUid[chosenTarget.id] = updatedVictim
                    val targetSlot = if (fx.isHeal || chosen.kind in listOf(SpellKind.BLADE, SpellKind.SHIELD)) {
                        eIdx
                    } else {
                        mutableSlots[chosenTarget.id]?.slotIndex ?: 0
                    }
                    val targetedSummary = if (livingTeammates.size > 1 && !fx.isHeal) {
                        "${fx.summaryText} -> ${chosenTarget.name}"
                    } else fx.summaryText
                    logEntries.add(targetedSummary)
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = false,
                            casterUid = "enemy_$eIdx",
                            casterName = enemyNow.name,
                            casterSlot = eIdx,
                            targetSlot = targetSlot,
                            school = chosen.school.name,
                            spellId = chosen.id,
                            spellName = chosen.name,
                            spellKind = chosen.kind.name,
                            fizzled = false,
                            amount = fx.amount,
                            isHeal = fx.isHeal,
                            summaryText = targetedSummary,
                            enemyHpAfter = primaryEnemyHp(),
                            enemyHpsAfter = snapshotEnemyHps(),
                            playerHpsAfter = snapshotHps()
                        )
                    )
                }
            }
        }

        // Check Defeat after enemy turns
        if (combatantByUid.values.none { it.isAlive }) {
            return buildTerminalBattleUpdates(
                battle = battle,
                enemyTemplate = enemyTemplate,
                enemySlots = enemySlots,
                enemyCombatants = enemyCombatants,
                mutableSlots = mutableSlots,
                combatantByUid = combatantByUid,
                roundEvents = roundEvents,
                logEntries = logEntries,
                terminalStatus = "defeat"
            )
        }

        // 3. Tick over-time effects & grant next round pips
        for (i in enemyCombatants.indices) {
            enemyCombatants[i] = tickOverTimes(enemyCombatants[i])
        }
        combatantByUid.keys.toList().forEach { uid ->
            combatantByUid[uid]?.let { combatantByUid[uid] = tickOverTimes(it) }
        }

        if (enemyCombatants.none { it.isAlive }) {
            return buildTerminalBattleUpdates(
                battle = battle,
                enemyTemplate = enemyTemplate,
                enemySlots = enemySlots,
                enemyCombatants = enemyCombatants,
                mutableSlots = mutableSlots,
                combatantByUid = combatantByUid,
                roundEvents = roundEvents,
                logEntries = logEntries,
                terminalStatus = "victory"
            )
        }
        if (combatantByUid.values.none { it.isAlive }) {
            return buildTerminalBattleUpdates(
                battle = battle,
                enemyTemplate = enemyTemplate,
                enemySlots = enemySlots,
                enemyCombatants = enemyCombatants,
                mutableSlots = mutableSlots,
                combatantByUid = combatantByUid,
                roundEvents = roundEvents,
                logEntries = logEntries,
                terminalStatus = "defeat"
            )
        }

        for (i in enemyCombatants.indices) {
            val e = enemyCombatants[i]
            if (e.isAlive) {
                enemyCombatants[i] = grantRoundPip(e, if (e.isBoss) 45 else 20)
            }
        }
        combatantByUid.keys.toList().forEach { uid ->
            val slot = mutableSlots[uid]
            val c = combatantByUid[uid]
            if (slot != null && c != null && c.isAlive) {
                combatantByUid[uid] = grantRoundPip(c, slot.powerPipChance.toInt())
            }
        }

        val updatedPlayersMap = mutableSlots.mapValues { (uid, oldSlot) ->
            val c = combatantByUid[uid] ?: oldSlot.toCombatantState()
            oldSlot.copy(
                hp = c.hp.toLong(),
                regularPips = c.regularPips.toLong(),
                powerPips = c.powerPips.toLong(),
                blades = c.blades,
                traps = c.traps,
                shields = c.shields,
                weaknesses = c.weaknesses,
                overTimes = c.overTimes
            ).toMap()
        }
        val updatedEnemySlots = enemySlots.mapIndexed { idx, oldSlot ->
            CoopEnemySlot.fromCombatant(enemyCombatants[idx], oldSlot.enemyId, idx)
        }
        val leadEnemy = enemyCombatants.first()

        val mergedLog = (logEntries.asReversed() + battle.combatLog).take(16)
        return mapOf(
            "enemyHp" to leadEnemy.hp.toLong().coerceAtLeast(0L),
            "enemyMaxHp" to leadEnemy.maxHp.toLong(),
            "enemyRegularPips" to leadEnemy.regularPips.toLong(),
            "enemyPowerPips" to leadEnemy.powerPips.toLong(),
            "enemyEffects" to CoopEnemyEffects(
                blades = leadEnemy.blades,
                traps = leadEnemy.traps,
                shields = leadEnemy.shields,
                weaknesses = leadEnemy.weaknesses,
                overTimes = leadEnemy.overTimes
            ).toMap(),
            "enemies" to updatedEnemySlots.map { it.toMap() },
            "round" to (battle.round + 1L),
            "status" to "active",
            "joinable" to (battle.participantIds.size < battle.maxPlayers.coerceIn(4, 8)),
            "players" to updatedPlayersMap,
            "pendingActions" to emptyMap<String, Any>(),
            "combatLog" to mergedLog,
            "lastRoundSeq" to (battle.lastRoundSeq + 1L),
            "lastRoundEvents" to roundEvents.take(12).map { it.toMap() }
        )
    }

    private fun resolvePvpRound(
        battle: CoopDuelBattle,
        timedOutForcedPass: Boolean
    ): Map<String, Any> {
        val slotList = battle.orderedPlayers
        val mutableSlots = slotList.associateBy { it.userId }.toMutableMap()
        val combatantByUid = slotList.associate { it.userId to it.toCombatantState() }.toMutableMap()
        val roundEvents = mutableListOf<CoopRoundEvent>()
        val logEntries = mutableListOf<String>()

        fun snapshotHps(): Map<String, Int> = combatantByUid.mapValues { it.value.hp }
        fun teamAlive(teamIdx: Int): List<CoopPlayerSlot> =
            slotList.filter { it.teamIndex == teamIdx && (combatantByUid[it.userId]?.isAlive == true) }

        fun executePvpSpell(
            slot: CoopPlayerSlot,
            casterNow: CombatantState,
            spell: SpellDef,
            targetIdx: Int,
            targetAllyUid: String,
            spendCost: Boolean,
            fromPet: Boolean,
            prefixTag: String?
        ) {
            val myTeam = slot.teamIndex
            val allySlots = teamAlive(myTeam)
            val oppSlots = teamAlive(1 - myTeam)
            if (oppSlots.isEmpty()) return
            val spentCaster = if (spendCost) spendPips(casterNow, spell.pipCost, spell.school) else casterNow
            combatantByUid[slot.userId] = spentCaster
            val tag = if (prefixTag != null) "$prefixTag " else ""

            fun resolvePvpAllySlot(preferredUid: String, fallbackWounded: Boolean): CoopPlayerSlot {
                val explicit = preferredUid.takeIf { it.isNotBlank() }?.let { uid ->
                    allySlots.firstOrNull { it.userId == uid }
                }
                if (explicit != null) return explicit
                if (fallbackWounded) {
                    val wounded = allySlots.minByOrNull {
                        val c = combatantByUid[it.userId] ?: return@minByOrNull 1f
                        c.hp.toFloat() / c.maxHp.coerceAtLeast(1)
                    }
                    if (wounded != null) return wounded
                }
                return slot
            }

            when (spell.kind) {
                SpellKind.HEAL, SpellKind.HOT -> {
                    val targetSlot = resolvePvpAllySlot(targetAllyUid, fallbackWounded = targetAllyUid.isBlank())
                    val targetC = combatantByUid[targetSlot.userId] ?: spentCaster
                    val healMult = 1.0 + (spentCaster.effectiveDamageBonus(spell.school) / 200.0)
                    val healAmt = (spell.minPower * healMult).roundToInt().coerceAtLeast(spell.minPower)
                    val tickAmt = (spell.dotPerTick * healMult).roundToInt().coerceAtLeast(spell.dotPerTick)
                    var updated = targetC.copy(hp = (targetC.hp + healAmt).coerceAtMost(targetC.maxHp))
                    if (spell.kind == SpellKind.HOT && spell.ticks > 0) {
                        updated = updated.copy(
                            overTimes = updated.overTimes + OverTimeEffect(
                                id = "${spell.id}_${System.nanoTime()}",
                                isHeal = true,
                                school = spell.school,
                                perTick = tickAmt,
                                remainingTicks = spell.ticks,
                                label = "+$tickAmt/rd"
                            )
                        )
                    }
                    combatantByUid[targetSlot.userId] = updated
                    val summary = "$tag${casterNow.name} cast ${spell.name} on ${updated.name} (+$healAmt HP)!"
                    logEntries.add(summary)
                    val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = (myTeam == 0),
                            fromPet = fromPet,
                            casterUid = slot.userId,
                            casterName = casterNow.name,
                            casterSlot = slot.slotIndex,
                            targetSlot = targetSlot.slotIndex,
                            school = spell.school.name,
                            spellId = spell.id,
                            spellName = spell.name,
                            spellKind = spell.kind.name,
                            fizzled = false,
                            amount = healAmt,
                            isHeal = true,
                            summaryText = summary,
                            enemyHpAfter = 100,
                            playerHpsAfter = snapshotHps(),
                            casterRegularPipsAfter = postCastPips.regularPips,
                            casterPowerPipsAfter = postCastPips.powerPips
                        )
                    )
                }

                SpellKind.BLADE -> {
                    val blade = BladeEffect(
                        id = "${spell.id}_${System.nanoTime()}",
                        school = spell.targetSchool,
                        percent = spell.modifierPercent,
                        label = "+${spell.modifierPercent}% ${spell.targetSchool?.displayName ?: "All"}"
                    )
                    val summary: String
                    val targetSlotIdx: Int
                    if (spell.targetSchool == null && allySlots.size > 1 && (targetAllyUid.isBlank() || targetAllyUid == slot.userId)) {
                        allySlots.forEach { ally ->
                            combatantByUid[ally.userId]?.let { c ->
                                combatantByUid[ally.userId] = c.copy(blades = c.blades + blade)
                            }
                        }
                        summary = "$tag${casterNow.name} empowered allies with ${spell.name} (+${spell.modifierPercent}%)."
                        targetSlotIdx = slot.slotIndex
                    } else {
                        val targetSlot = resolvePvpAllySlot(targetAllyUid, fallbackWounded = false)
                        val targetC = combatantByUid[targetSlot.userId] ?: spentCaster
                        combatantByUid[targetSlot.userId] = targetC.copy(blades = targetC.blades + blade)
                        summary = if (targetSlot.userId == slot.userId) {
                            "$tag${casterNow.name} cast ${spell.name} (+${spell.modifierPercent}%)."
                        } else {
                            "$tag${casterNow.name} cast ${spell.name} on ${targetC.name} (+${spell.modifierPercent}%)!"
                        }
                        targetSlotIdx = targetSlot.slotIndex
                    }
                    logEntries.add(summary)
                    val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = (myTeam == 0),
                            fromPet = fromPet,
                            casterUid = slot.userId,
                            casterName = casterNow.name,
                            casterSlot = slot.slotIndex,
                            targetSlot = targetSlotIdx,
                            school = spell.school.name,
                            spellId = spell.id,
                            spellName = spell.name,
                            spellKind = spell.kind.name,
                            fizzled = false,
                            amount = 0,
                            isHeal = false,
                            summaryText = summary,
                            enemyHpAfter = 100,
                            playerHpsAfter = snapshotHps(),
                            casterRegularPipsAfter = postCastPips.regularPips,
                            casterPowerPipsAfter = postCastPips.powerPips
                        )
                    )
                }

                SpellKind.SHIELD -> {
                    val shield = ShieldEffect(
                        id = "${spell.id}_${System.nanoTime()}",
                        school = spell.targetSchool,
                        percent = spell.modifierPercent,
                        label = "-${spell.modifierPercent}% Shield"
                    )
                    val targetSlot = resolvePvpAllySlot(targetAllyUid, fallbackWounded = false)
                    val targetC = combatantByUid[targetSlot.userId] ?: spentCaster
                    combatantByUid[targetSlot.userId] = targetC.copy(shields = targetC.shields + shield)
                    val summary = if (targetSlot.userId == slot.userId) {
                        "$tag${casterNow.name} raised ${spell.name} (-${spell.modifierPercent}%)."
                    } else {
                        "$tag${casterNow.name} shielded ${targetC.name} with ${spell.name} (-${spell.modifierPercent}%)!"
                    }
                    logEntries.add(summary)
                    val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = (myTeam == 0),
                            fromPet = fromPet,
                            casterUid = slot.userId,
                            casterName = casterNow.name,
                            casterSlot = slot.slotIndex,
                            targetSlot = targetSlot.slotIndex,
                            school = spell.school.name,
                            spellId = spell.id,
                            spellName = spell.name,
                            spellKind = spell.kind.name,
                            fizzled = false,
                            amount = 0,
                            isHeal = false,
                            summaryText = summary,
                            enemyHpAfter = 100,
                            playerHpsAfter = snapshotHps(),
                            casterRegularPipsAfter = postCastPips.regularPips,
                            casterPowerPipsAfter = postCastPips.powerPips
                        )
                    )
                }

                SpellKind.TRAP, SpellKind.WEAKNESS -> {
                    val oppSlot = oppSlots[targetIdx.coerceIn(0, oppSlots.lastIndex)]
                    val oppC = combatantByUid[oppSlot.userId] ?: return
                    combatantByUid[oppSlot.userId] = if (spell.kind == SpellKind.TRAP) {
                        oppC.copy(
                            traps = oppC.traps + TrapEffect(
                                id = "${spell.id}_${System.nanoTime()}",
                                school = spell.targetSchool,
                                percent = spell.modifierPercent,
                                label = "+${spell.modifierPercent}% Trap"
                            )
                        )
                    } else {
                        oppC.copy(weaknesses = oppC.weaknesses + WeaknessEffect("${spell.id}_${System.nanoTime()}", spell.modifierPercent))
                    }
                    val summary = "$tag${casterNow.name} cast ${spell.name} on ${oppC.name}!"
                    logEntries.add(summary)
                    val postCastPips = combatantByUid[slot.userId] ?: spentCaster
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = (myTeam == 0),
                            fromPet = fromPet,
                            casterUid = slot.userId,
                            casterName = casterNow.name,
                            casterSlot = slot.slotIndex,
                            targetSlot = oppSlot.slotIndex,
                            school = spell.school.name,
                            spellId = spell.id,
                            spellName = spell.name,
                            spellKind = spell.kind.name,
                            fizzled = false,
                            amount = 0,
                            isHeal = false,
                            summaryText = summary,
                            enemyHpAfter = 100,
                            playerHpsAfter = snapshotHps(),
                            casterRegularPipsAfter = postCastPips.regularPips,
                            casterPowerPipsAfter = postCastPips.powerPips
                        )
                    )
                }

                SpellKind.DAMAGE, SpellKind.AOE_DAMAGE, SpellKind.DOT, SpellKind.DRAIN -> {
                    val baseRoll = if (spell.maxPower > spell.minPower) {
                        Random.nextInt(spell.minPower, spell.maxPower + 1)
                    } else spell.minPower
                    val matchingBlades = spentCaster.blades.filter { it.school == null || it.school == spell.school }
                    val weakness = spentCaster.weaknesses.firstOrNull()
                    val gearSchoolDmg = spentCaster.effectiveDamageBonus(spell.school)
                    var mult = 1.0 + (gearSchoolDmg / 100.0)
                    matchingBlades.forEach { mult *= (1.0 + it.percent / 100.0) }
                    if (weakness != null) mult *= (1.0 - weakness.percent / 100.0)
                    var afterCaster = spentCaster.copy(
                        blades = spentCaster.blades - matchingBlades.toSet(),
                        weaknesses = if (weakness != null) spentCaster.weaknesses.drop(1) else spentCaster.weaknesses
                    )
                    val targets = if (spell.kind == SpellKind.AOE_DAMAGE) {
                        oppSlots
                    } else {
                        listOf(oppSlots[targetIdx.coerceIn(0, oppSlots.lastIndex)])
                    }
                    var totalDealt = 0
                    for (tSlot in targets) {
                        val tC = combatantByUid[tSlot.userId] ?: continue
                        if (!tC.isAlive) continue
                        var dmgMult = mult
                        val matchingTraps = tC.traps.filter { it.school == null || it.school == spell.school }
                        matchingTraps.forEach { dmgMult *= (1.0 + it.percent / 100.0) }
                        val matchingShield = tC.shields.lastOrNull { it.school == null || it.school == spell.school }
                        if (matchingShield != null) dmgMult *= (1.0 - matchingShield.percent / 100.0)
                        val finalDmg = (baseRoll * dmgMult).roundToInt().coerceAtLeast(5)
                        totalDealt += finalDmg
                        val nextOts = if (spell.kind == SpellKind.DOT && spell.ticks > 0) {
                            val boostedDot = (spell.dotPerTick * (1.0 + gearSchoolDmg / 100.0)).roundToInt()
                            tC.overTimes + OverTimeEffect(
                                id = "${spell.id}_${System.nanoTime()}",
                                isHeal = false,
                                school = spell.school,
                                perTick = boostedDot,
                                remainingTicks = spell.ticks,
                                label = "-$boostedDot/rd"
                            )
                        } else tC.overTimes
                        combatantByUid[tSlot.userId] = tC.copy(
                            hp = (tC.hp - finalDmg).coerceAtLeast(0),
                            traps = tC.traps - matchingTraps.toSet(),
                            shields = if (matchingShield != null) tC.shields - matchingShield else tC.shields,
                            overTimes = nextOts
                        )
                    }
                    if (spell.kind == SpellKind.DRAIN && totalDealt > 0) {
                        val drained = (totalDealt * 0.5f).roundToInt()
                        afterCaster = afterCaster.copy(hp = (afterCaster.hp + drained).coerceAtMost(afterCaster.maxHp))
                    }
                    combatantByUid[slot.userId] = afterCaster
                    val firstTarget = targets.first()
                    val summary = if (targets.size > 1) {
                        "$tag${casterNow.name} hit opposing team with ${spell.name} ($totalDealt total dmg)!"
                    } else {
                        "$tag${casterNow.name} hit ${firstTarget.wizardName} with ${spell.name} for $totalDealt dmg!"
                    }
                    logEntries.add(summary)
                    roundEvents.add(
                        CoopRoundEvent(
                            fromPlayer = (myTeam == 0),
                            fromPet = fromPet,
                            casterUid = slot.userId,
                            casterName = casterNow.name,
                            casterSlot = slot.slotIndex,
                            targetSlot = firstTarget.slotIndex,
                            school = spell.school.name,
                            spellId = spell.id,
                            spellName = spell.name,
                            spellKind = spell.kind.name,
                            fizzled = false,
                            amount = totalDealt,
                            isHeal = false,
                            summaryText = summary,
                            enemyHpAfter = 100,
                            playerHpsAfter = snapshotHps(),
                            casterRegularPipsAfter = afterCaster.regularPips,
                            casterPowerPipsAfter = afterCaster.powerPips
                        )
                    )
                }
            }
        }

        for (slot in slotList) {
            if (teamAlive(0).isEmpty() || teamAlive(1).isEmpty()) break
            val casterNow = combatantByUid[slot.userId] ?: continue
            if (!casterNow.isAlive) continue
            val action = battle.pendingActions[slot.userId]
            val isCast = action != null && action.round == battle.round && action.type == "cast" && action.spellId.isNotBlank()
            val isWillCast = action != null && action.round == battle.round && action.type == "will_cast" && action.spellId.isNotBlank()
            if (!isCast && !isWillCast) {
                logEntries.add(
                    if (timedOutForcedPass && (action == null || action.round != battle.round)) "${casterNow.name} timed out — Pass."
                    else "${casterNow.name} passed."
                )
                continue
            }
            val spell = SpellCatalog.getSpell(action.spellId)
            if (isCast && casterNow.availablePipsFor(spell.school) < spell.pipCost) {
                logEntries.add("${casterNow.name} lacked Pips for ${spell.name}.")
                continue
            }
            val slotTrait = if (slot.hatchedMayCastId.isNotBlank() || slot.hatchedWillCastId.isNotBlank()) {
                HatchedPetTrait(mayCastSpellId = slot.hatchedMayCastId, willCastSpellId = slot.hatchedWillCastId)
            } else null
            val fromPetWillCast = isWillCast && (
                action.willCastId.startsWith("${slot.equippedPetId}:") ||
                    SpellCatalog.willCastsForEquipped(slot.equippedHatId, slot.equippedRobeId, slot.equippedWandId, slot.equippedPetId, "", slotTrait)
                        .any { it.id == action.willCastId && it.gear.slot == GearSlot.PET }
                )
            val effectiveAcc = (spell.accuracy + casterNow.accuracyBonus).coerceAtMost(100)
            if (Random.nextInt(100) >= effectiveAcc) {
                val summary = "${casterNow.name}'s ${spell.name} FIZZLED!"
                logEntries.add(summary)
                roundEvents.add(
                    CoopRoundEvent(
                        fromPlayer = (slot.teamIndex == 0),
                        fromPet = fromPetWillCast,
                        casterUid = slot.userId,
                        casterName = casterNow.name,
                        casterSlot = slot.slotIndex,
                        targetSlot = slot.slotIndex,
                        school = spell.school.name,
                        spellId = spell.id,
                        spellName = spell.name,
                        spellKind = spell.kind.name,
                        fizzled = true,
                        amount = 0,
                        isHeal = false,
                        summaryText = summary,
                        enemyHpAfter = 100,
                        playerHpsAfter = snapshotHps()
                    )
                )
                continue
            }
            val prefix = if (isWillCast) (if (fromPetWillCast) "[Pet Will-Cast]" else "[Gear Will-Cast]") else null
            executePvpSpell(slot, casterNow, spell, action.targetEnemyIndex, action.targetAllyUid, isCast, fromPetWillCast, prefix)

            if (teamAlive(1 - slot.teamIndex).isNotEmpty()) {
                val mayCasts = SpellCatalog.mayCastsForEquipped(
                    slot.equippedHatId, slot.equippedRobeId, slot.equippedWandId, slot.equippedPetId, "", slotTrait
                )
                val triggered = mayCasts.firstOrNull { Random.nextInt(100) < it.ability.chancePercent }
                val updatedSelf = combatantByUid[slot.userId]
                if (triggered != null && updatedSelf != null && updatedSelf.isAlive) {
                    val mcFromPet = triggered.gear.slot == GearSlot.PET
                    val mcPrefix = if (mcFromPet) "[Pet May-Cast: ${triggered.ability.label}]" else "[Gear May-Cast: ${triggered.ability.label}]"
                    val mcSpell = SpellCatalog.getSpell(triggered.ability.spellId)
                    executePvpSpell(
                        slot = slot,
                        casterNow = updatedSelf,
                        spell = mcSpell,
                        targetIdx = action.targetEnemyIndex,
                        targetAllyUid = if (mcSpell.kind == SpellKind.HEAL || mcSpell.kind == SpellKind.HOT) "" else slot.userId,
                        spendCost = false,
                        fromPet = mcFromPet,
                        prefixTag = mcPrefix
                    )
                }
            }
        }

        // Tick over-time effects & grant pips if duel remains active
        combatantByUid.keys.toList().forEach { uid ->
            combatantByUid[uid]?.let { combatantByUid[uid] = tickOverTimes(it) }
        }
        val aliveAlpha = teamAlive(0).size
        val aliveOmega = teamAlive(1).size
        val winnerTeam = when {
            aliveAlpha > 0 && aliveOmega == 0 -> 0
            aliveOmega > 0 && aliveAlpha == 0 -> 1
            else -> -1
        }
        val isOver = winnerTeam >= 0
        if (!isOver) {
            combatantByUid.keys.toList().forEach { uid ->
                val slot = mutableSlots[uid]
                val c = combatantByUid[uid]
                if (slot != null && c != null && c.isAlive) {
                    combatantByUid[uid] = grantRoundPip(c, slot.powerPipChance.toInt())
                }
            }
        } else {
            val teamTitle = if (winnerTeam == 0) "Team Alpha" else "Team Omega"
            logEntries.add("$teamTitle claimed victory in the 4v4 Castle PvP Arena!")
        }

        val updatedPlayersMap = mutableSlots.mapValues { (uid, oldSlot) ->
            val c = combatantByUid[uid] ?: oldSlot.toCombatantState()
            oldSlot.copy(
                hp = c.hp.toLong(),
                regularPips = c.regularPips.toLong(),
                powerPips = c.powerPips.toLong(),
                blades = c.blades,
                traps = c.traps,
                shields = c.shields,
                weaknesses = c.weaknesses,
                overTimes = c.overTimes
            ).toMap()
        }
        val mergedLog = (logEntries.asReversed() + battle.combatLog).take(16)
        return buildMap {
            put("enemyHp", 100L)
            put("enemyMaxHp", 100L)
            put("enemyRegularPips", 1L)
            put("enemyPowerPips", 0L)
            put("enemyEffects", CoopEnemyEffects().toMap())
            put("enemies", emptyList<Map<String, Any>>())
            put("round", battle.round + 1L)
            put("status", if (isOver) "victory" else "active")
            put("joinable", !isOver && battle.participantIds.size < battle.maxPlayers.coerceIn(4, 8))
            put("players", updatedPlayersMap)
            put("pendingActions", emptyMap<String, Any>())
            put("combatLog", mergedLog)
            put("lastRoundSeq", battle.lastRoundSeq + 1L)
            put("lastRoundEvents", roundEvents.take(24).map { it.toMap() })
            put("winningTeam", winnerTeam.toLong())
            put("xpReward", if (isOver) 140L else 0L)
            put("goldReward", if (isOver) 120L else 0L)
        }
    }

    private fun buildTerminalBattleUpdates(
        battle: CoopDuelBattle,
        enemyTemplate: EnemyTemplate,
        enemySlots: List<CoopEnemySlot>,
        enemyCombatants: List<CombatantState>,
        mutableSlots: Map<String, CoopPlayerSlot>,
        combatantByUid: Map<String, CombatantState>,
        roundEvents: List<CoopRoundEvent>,
        logEntries: List<String>,
        terminalStatus: String
    ): Map<String, Any> {
        val updatedPlayersMap = mutableSlots.mapValues { (uid, oldSlot) ->
            val c = combatantByUid[uid] ?: oldSlot.toCombatantState()
            oldSlot.copy(
                hp = c.hp.toLong(),
                regularPips = c.regularPips.toLong(),
                powerPips = c.powerPips.toLong(),
                blades = c.blades,
                traps = c.traps,
                shields = c.shields,
                weaknesses = c.weaknesses,
                overTimes = c.overTimes
            ).toMap()
        }
        val updatedEnemySlots = enemySlots.mapIndexed { idx, oldSlot ->
            CoopEnemySlot.fromCombatant(enemyCombatants[idx], oldSlot.enemyId, idx)
        }
        val leadEnemy = enemyCombatants.first()
        val isWin = terminalStatus == "victory"
        val scaleMult = 1.0 + (updatedEnemySlots.size - 1).coerceAtLeast(0) * 0.35
        val xpEach = if (isWin) (enemyTemplate.xpReward * scaleMult).roundToInt().toLong() else 0L
        val goldEach = if (isWin) (enemyTemplate.goldReward * scaleMult).roundToInt().toLong() else 0L
        val perPlayerRewards: Map<String, CoopPlayerReward> = if (isWin) {
            battle.participantIds.associateWith {
                val tcRoll = if (battle.participantIds.size <= 1) {
                    enemyTemplate.tcDropId
                } else {
                    when {
                        enemyTemplate.tcDropId != null && Random.nextInt(100) < 65 -> enemyTemplate.tcDropId
                        Random.nextInt(100) < 42 -> SpellCatalog.treasureCards.randomOrNull()?.id
                        else -> null
                    }
                }
                CoopPlayerReward(
                    xpReward = xpEach,
                    goldReward = goldEach,
                    tcRewardId = tcRoll,
                    gearDropId = rollGearDrop(enemyTemplate),
                    furnitureDropId = rollBonusDrop(enemyTemplate.furnitureDrops),
                    castleDropId = rollBonusDrop(enemyTemplate.castleDrops)
                )
            }
        } else emptyMap()
        val hostReward = perPlayerRewards[battle.hostId] ?: perPlayerRewards.values.firstOrNull()
        val mergedLog = (logEntries.asReversed() + battle.combatLog).take(16)

        return buildMap {
            put("enemyHp", leadEnemy.hp.toLong().coerceAtLeast(0L))
            put("enemyMaxHp", leadEnemy.maxHp.toLong())
            put("enemyRegularPips", leadEnemy.regularPips.toLong())
            put("enemyPowerPips", leadEnemy.powerPips.toLong())
            put(
                "enemyEffects",
                CoopEnemyEffects(
                    blades = leadEnemy.blades,
                    traps = leadEnemy.traps,
                    shields = leadEnemy.shields,
                    weaknesses = leadEnemy.weaknesses,
                    overTimes = leadEnemy.overTimes
                ).toMap()
            )
            put("enemies", updatedEnemySlots.map { it.toMap() })
            put("round", battle.round + 1L)
            put("status", terminalStatus)
            put("joinable", false)
            put("players", updatedPlayersMap)
            put("pendingActions", emptyMap<String, Any>())
            put("combatLog", mergedLog)
            put("lastRoundSeq", battle.lastRoundSeq + 1L)
            put("lastRoundEvents", roundEvents.take(12).map { it.toMap() })
            put("xpReward", xpEach)
            put("goldReward", goldEach)
            if (hostReward?.tcRewardId != null) put("tcRewardId", hostReward.tcRewardId)
            if (hostReward?.gearDropId != null) put("gearDropId", hostReward.gearDropId)
            if (hostReward?.furnitureDropId != null) put("furnitureDropId", hostReward.furnitureDropId)
            if (hostReward?.castleDropId != null) put("castleDropId", hostReward.castleDropId)
            if (perPlayerRewards.isNotEmpty()) {
                put("playerRewards", perPlayerRewards.mapValues { it.value.toMap() })
            }
        }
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

    private fun rollBonusDrop(drops: List<EnemyBonusDrop>): String? {
        if (drops.isEmpty()) return null
        val roll = Random.nextInt(100)
        var cumulative = 0
        for (drop in drops) {
            cumulative += drop.chancePercent
            if (roll < cumulative) return drop.itemId
        }
        return null
    }
}
