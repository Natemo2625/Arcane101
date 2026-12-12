package com.example.combat

import com.example.model.EnemyTemplate
import com.example.model.MagicSchool
import com.example.model.SpellDef
import com.example.model.SpellKind

data class BladeEffect(
    val id: String,
    val school: MagicSchool?,
    val percent: Int,
    val label: String
)

data class TrapEffect(
    val id: String,
    val school: MagicSchool?,
    val percent: Int,
    val label: String
)

data class ShieldEffect(
    val id: String,
    val school: MagicSchool?,
    val percent: Int,
    val label: String
)

data class WeaknessEffect(
    val id: String,
    val percent: Int
)

data class OverTimeEffect(
    val id: String,
    val isHeal: Boolean,
    val school: MagicSchool,
    val perTick: Int,
    val remainingTicks: Int,
    val label: String
)

data class CombatantState(
    val id: String,
    val name: String,
    val school: MagicSchool,
    val hp: Int,
    val maxHp: Int,
    val regularPips: Int = 1,
    val powerPips: Int = 0,
    val accuracyBonus: Int = 0,
    val damageBonusPercent: Int = 0,
    val masterySchool: MagicSchool? = null,
    val schoolDamageBonuses: Map<MagicSchool, Int> = emptyMap(),
    val isPlayer: Boolean = false,
    val isBoss: Boolean = false,
    val templateId: String = "",
    val blades: List<BladeEffect> = emptyList(),
    val traps: List<TrapEffect> = emptyList(),
    val shields: List<ShieldEffect> = emptyList(),
    val weaknesses: List<WeaknessEffect> = emptyList(),
    val overTimes: List<OverTimeEffect> = emptyList()
) {
    val isAlive: Boolean get() = hp > 0

    fun availablePipsFor(spellSchool: MagicSchool): Int {
        val ppValue = if (spellSchool == school || spellSchool == masterySchool) 2 else 1
        return regularPips + (powerPips * ppValue)
    }

    fun effectiveDamageBonus(spellSchool: MagicSchool): Int {
        return damageBonusPercent + (schoolDamageBonuses[spellSchool] ?: 0)
    }

    val displayPipTotal: Int get() = regularPips + (powerPips * 2)
}

enum class DuelPhase {
    PLANNING,
    WAITING_TEAMMATES,
    ANIMATING,
    VICTORY,
    DEFEAT,
    FLED
}

data class TeammateUiState(
    val userId: String,
    val combatant: CombatantState,
    val appearance: com.example.model.WizardAppearance,
    val slotIndex: Int,
    val hasSubmittedAction: Boolean = false,
    val equippedHatId: String = "hat_apprentice",
    val equippedRobeId: String = "robe_apprentice",
    val equippedWandId: String = "wand_ember",
    val equippedPetId: String = "pet_imp",
    val teamIndex: Int = 0,
    val equippedBadgeId: String = "",
    val cosmeticHatId: String = "",
    val cosmeticRobeId: String = "",
    val cosmeticWandId: String = "",
    val equippedPetName: String = ""
) {
    val visualHatId: String
        get() = cosmeticHatId.ifBlank { equippedHatId }.ifBlank { "hat_apprentice" }

    val visualRobeId: String
        get() = cosmeticRobeId.ifBlank { equippedRobeId }.ifBlank { "robe_apprentice" }

    val visualWandId: String
        get() = cosmeticWandId.ifBlank { equippedWandId }.ifBlank { "wand_ember" }
}

data class WillCastSlotState(
    val id: String,
    val gearId: String,
    val gearName: String,
    val fromPet: Boolean,
    val spell: SpellDef,
    val label: String,
    val cooldownRounds: Int,
    val remainingCooldown: Int = 0
) {
    val isReady: Boolean get() = remainingCooldown <= 0
}

data class CastFxEvent(
    val eventId: Long = System.nanoTime(),
    val fromPlayer: Boolean,
    val fromPet: Boolean = false,
    val casterUid: String = "",
    val casterSlot: Int = 0,
    val targetSlot: Int = 0,
    val school: MagicSchool,
    val spellId: String = "",
    val spellName: String,
    val spellKind: SpellKind = SpellKind.DAMAGE,
    val fizzled: Boolean,
    val amount: Int,
    val isHeal: Boolean,
    val summaryText: String
)

data class DuelState(
    val battleId: String? = null,
    val hostId: String = "",
    val round: Int = 1,
    val phase: DuelPhase = DuelPhase.PLANNING,
    val player: CombatantState,
    val teammates: List<TeammateUiState> = emptyList(),
    val opposingWizards: List<TeammateUiState> = emptyList(),
    val enemies: List<CombatantState>,
    val enemyTemplate: EnemyTemplate,
    val drawPile: List<SpellDef>,
    val hand: List<SpellDef>,
    val treasureDeck: List<SpellDef>,
    val discardPile: List<SpellDef> = emptyList(),
    val selectedHandIndex: Int? = null,
    val discardMode: Boolean = false,
    val hatId: String = "hat_apprentice",
    val robeId: String = "robe_apprentice",
    val wandId: String = "wand_ember",
    val petId: String = "pet_imp",
    val pinId: String = "pin_none",
    val hatchedTrait: com.example.model.HatchedPetTrait? = null,
    val willCastSlots: List<WillCastSlotState> = emptyList(),
    val combatLog: List<String> = listOf("Duel begun! Select a spell card to cast."),
    val lastFx: CastFxEvent? = null,
    val waitingSummary: String? = null,
    val turnSecondsRemaining: Int? = null,
    val isTrainingDummy: Boolean = false,
    val isPvp: Boolean = false,
    val myTeamIndex: Int = 0,
    val winningTeam: Int = -1,
    val gauntletId: String = "",
    val gauntletStage: Int = 0,
    val gauntletTotalStages: Int = 0,
    val totalDamageDealt: Int = 0,
    val peakHitDamage: Int = 0,
    val mayCastProcs: Int = 0,
    val mayCastRolls: Int = 0,
    val xpReward: Int = 0,
    val goldReward: Int = 0,
    val tcRewardId: String? = null,
    val gearDropId: String? = null,
    val furnitureDropId: String? = null,
    val castleDropId: String? = null
) {
    val hasOtherPlayersInBattle: Boolean
        get() = (teammates.count { it.userId != player.id } + opposingWizards.size) >= 1
}
