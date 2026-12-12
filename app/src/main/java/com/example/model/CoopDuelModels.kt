package com.example.model

import com.example.combat.BladeEffect
import com.example.combat.CombatantState
import com.example.combat.OverTimeEffect
import com.example.combat.ShieldEffect
import com.example.combat.TrapEffect
import com.example.combat.WeaknessEffect
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot

data class CoopPlayerSlot(
    val userId: String = "",
    val wizardName: String = "",
    val school: String = MagicSchool.FIRE.name,
    val level: Long = 1L,
    val hp: Long = 440L,
    val maxHp: Long = 440L,
    val regularPips: Long = 1L,
    val powerPips: Long = 0L,
    val powerPipChance: Long = 10L,
    val accuracyBonus: Long = 0L,
    val damageBonusPercent: Long = 0L,
    val masterySchool: String? = null,
    val schoolDamageBonuses: Map<String, Long> = emptyMap(),
    val slotIndex: Int = 0,
    val equippedHatId: String = "hat_apprentice",
    val equippedRobeId: String = "robe_apprentice",
    val equippedWandId: String = "wand_ember",
    val equippedPetId: String = "pet_imp",
    val cosmeticHatId: String = "",
    val cosmeticRobeId: String = "",
    val cosmeticWandId: String = "",
    val skinToneIndex: Int = 1,
    val hairStyleIndex: Int = 0,
    val hairColorIndex: Int = 1,
    val hatStyleIndex: Int = 0,
    val robeTrimColorIndex: Int = 0,
    val hatColorIndex: Int = -1,
    val robeColorIndex: Int = -1,
    val wandColorIndex: Int = -1,
    val petColorIndex: Int = -1,
    val equippedPetName: String = "",
    val isFemale: Boolean = false,
    val teamIndex: Int = 0,
    val equippedBadgeId: String = "",
    val hatchedStatType: String = "",
    val hatchedStatValue: Int = 0,
    val hatchedMayCastId: String = "",
    val hatchedWillCastId: String = "",
    val blades: List<BladeEffect> = emptyList(),
    val traps: List<TrapEffect> = emptyList(),
    val shields: List<ShieldEffect> = emptyList(),
    val weaknesses: List<WeaknessEffect> = emptyList(),
    val overTimes: List<OverTimeEffect> = emptyList()
) {
    val magicSchool: MagicSchool get() = MagicSchool.fromRaw(school)

    val visualHatId: String
        get() = cosmeticHatId.ifBlank { equippedHatId }.ifBlank { "hat_apprentice" }

    val visualRobeId: String
        get() = cosmeticRobeId.ifBlank { equippedRobeId }.ifBlank { "robe_apprentice" }

    val visualWandId: String
        get() = cosmeticWandId.ifBlank { equippedWandId }.ifBlank { "wand_ember" }

    val appearance: WizardAppearance
        get() = WizardAppearance(
            skinToneIndex = skinToneIndex.coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex),
            hairStyleIndex = hairStyleIndex.coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex),
            hairColorIndex = hairColorIndex.coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex),
            hatStyleIndex = hatStyleIndex.coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex),
            robeTrimColorIndex = robeTrimColorIndex.coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex),
            isFemale = isFemale,
            hatColorIndex = hatColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            robeColorIndex = robeColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            wandColorIndex = wandColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1,
            petColorIndex = petColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices } ?: -1
        )

    fun toCombatantState(): CombatantState = CombatantState(
        id = userId,
        name = wizardName,
        school = magicSchool,
        hp = hp.toInt().coerceAtLeast(0),
        maxHp = maxHp.toInt().coerceAtLeast(1),
        regularPips = regularPips.toInt().coerceAtLeast(0),
        powerPips = powerPips.toInt().coerceAtLeast(0),
        accuracyBonus = accuracyBonus.toInt(),
        damageBonusPercent = damageBonusPercent.toInt(),
        masterySchool = masterySchool?.takeIf { it.isNotBlank() }?.let { MagicSchool.fromRaw(it) },
        schoolDamageBonuses = schoolDamageBonuses.entries.associate { (k, v) ->
            MagicSchool.fromRaw(k) to v.toInt()
        },
        isPlayer = true,
        isBoss = false,
        blades = blades,
        traps = traps,
        shields = shields,
        weaknesses = weaknesses,
        overTimes = overTimes
    )

    fun toMap(): Map<String, Any> = buildMap {
        put("userId", userId)
        put("wizardName", wizardName)
        put("school", school)
        put("level", level)
        put("hp", hp)
        put("maxHp", maxHp)
        put("regularPips", regularPips)
        put("powerPips", powerPips)
        put("powerPipChance", powerPipChance)
        put("accuracyBonus", accuracyBonus)
        put("damageBonusPercent", damageBonusPercent)
        if (!masterySchool.isNullOrBlank()) put("masterySchool", masterySchool)
        put("schoolDamageBonuses", schoolDamageBonuses)
        put("slotIndex", slotIndex.toLong())
        put("equippedHatId", equippedHatId)
        put("equippedRobeId", equippedRobeId)
        put("equippedWandId", equippedWandId)
        put("equippedPetId", equippedPetId)
        if (cosmeticHatId.isNotBlank()) put("cosmeticHatId", cosmeticHatId)
        if (cosmeticRobeId.isNotBlank()) put("cosmeticRobeId", cosmeticRobeId)
        if (cosmeticWandId.isNotBlank()) put("cosmeticWandId", cosmeticWandId)
        put("skinToneIndex", skinToneIndex.toLong())
        put("hairStyleIndex", hairStyleIndex.toLong())
        put("hairColorIndex", hairColorIndex.toLong())
        put("hatStyleIndex", hatStyleIndex.toLong())
        put("robeTrimColorIndex", robeTrimColorIndex.toLong())
        put("hatColorIndex", hatColorIndex.toLong())
        put("robeColorIndex", robeColorIndex.toLong())
        put("wandColorIndex", wandColorIndex.toLong())
        put("petColorIndex", petColorIndex.toLong())
        if (equippedPetName.isNotBlank()) put("equippedPetName", equippedPetName)
        put("isFemale", isFemale)
        put("teamIndex", teamIndex.toLong())
        if (equippedBadgeId.isNotBlank()) put("equippedBadgeId", equippedBadgeId)
        if (hatchedStatType.isNotBlank()) put("hatchedStatType", hatchedStatType)
        if (hatchedStatValue > 0) put("hatchedStatValue", hatchedStatValue.toLong())
        if (hatchedMayCastId.isNotBlank()) put("hatchedMayCastId", hatchedMayCastId)
        if (hatchedWillCastId.isNotBlank()) put("hatchedWillCastId", hatchedWillCastId)
        put("blades", blades.map { CoopEffectCodec.bladeToMap(it) })
        put("traps", traps.map { CoopEffectCodec.trapToMap(it) })
        put("shields", shields.map { CoopEffectCodec.shieldToMap(it) })
        put("weaknesses", weaknesses.map { CoopEffectCodec.weaknessToMap(it) })
        put("overTimes", overTimes.map { CoopEffectCodec.overTimeToMap(it) })
    }

    companion object {
        fun fromCombatant(
            c: CombatantState,
            save: WizardSave,
            slotIndex: Int,
            teamIndex: Int = 0
        ): CoopPlayerSlot {
            val trait = save.hatchedTraitFor(save.equippedPetId)
            return CoopPlayerSlot(
                userId = save.userId,
                wizardName = save.wizardName,
                school = save.school,
                level = save.level,
                hp = c.hp.toLong(),
                maxHp = c.maxHp.toLong(),
                regularPips = c.regularPips.toLong(),
                powerPips = c.powerPips.toLong(),
                powerPipChance = save.powerPipChance,
                accuracyBonus = c.accuracyBonus.toLong(),
                damageBonusPercent = c.damageBonusPercent.toLong(),
                masterySchool = c.masterySchool?.name,
                schoolDamageBonuses = c.schoolDamageBonuses.entries.associate { (k, v) -> k.name to v.toLong() },
                slotIndex = slotIndex,
                equippedHatId = save.equippedHatId.ifBlank { "hat_apprentice" },
                equippedRobeId = save.equippedRobeId.ifBlank { "robe_apprentice" },
                equippedWandId = save.equippedWandId.ifBlank { "wand_ember" },
                equippedPetId = save.equippedPetId.ifBlank { "pet_imp" },
                cosmeticHatId = save.cosmeticHatId,
                cosmeticRobeId = save.cosmeticRobeId,
                cosmeticWandId = save.cosmeticWandId,
                skinToneIndex = save.skinToneIndex.toInt(),
                hairStyleIndex = save.hairStyleIndex.toInt(),
                hairColorIndex = save.hairColorIndex.toInt(),
                hatStyleIndex = save.hatStyleIndex.toInt(),
                robeTrimColorIndex = save.robeTrimColorIndex.toInt(),
                hatColorIndex = save.hatColorIndex.toInt(),
                robeColorIndex = save.robeColorIndex.toInt(),
                wandColorIndex = save.wandColorIndex.toInt(),
                petColorIndex = save.petColorIndex.toInt(),
                equippedPetName = save.petDisplayName(),
                isFemale = save.isFemale,
                teamIndex = teamIndex,
                equippedBadgeId = save.equippedBadgeId,
                hatchedStatType = trait?.statBonusType ?: "",
                hatchedStatValue = trait?.statBonusValue ?: 0,
                hatchedMayCastId = trait?.mayCastSpellId ?: "",
                hatchedWillCastId = trait?.willCastSpellId ?: "",
                blades = c.blades,
                traps = c.traps,
                shields = c.shields,
                weaknesses = c.weaknesses,
                overTimes = c.overTimes
            )
        }

        @Suppress("UNCHECKED_CAST")
        fun fromMap(map: Map<String, Any?>): CoopPlayerSlot {
            val dmgMap = (map["schoolDamageBonuses"] as? Map<String, Any?>).orEmpty()
                .mapValues { (_, v) -> (v as? Number)?.toLong() ?: 0L }
            return CoopPlayerSlot(
                userId = map["userId"] as? String ?: "",
                wizardName = map["wizardName"] as? String ?: "Wizard",
                school = map["school"] as? String ?: MagicSchool.FIRE.name,
                level = (map["level"] as? Number)?.toLong() ?: 1L,
                hp = (map["hp"] as? Number)?.toLong() ?: 440L,
                maxHp = (map["maxHp"] as? Number)?.toLong() ?: 440L,
                regularPips = (map["regularPips"] as? Number)?.toLong() ?: 1L,
                powerPips = (map["powerPips"] as? Number)?.toLong() ?: 0L,
                powerPipChance = (map["powerPipChance"] as? Number)?.toLong() ?: 10L,
                accuracyBonus = (map["accuracyBonus"] as? Number)?.toLong() ?: 0L,
                damageBonusPercent = (map["damageBonusPercent"] as? Number)?.toLong() ?: 0L,
                masterySchool = map["masterySchool"] as? String,
                schoolDamageBonuses = dmgMap,
                slotIndex = (map["slotIndex"] as? Number)?.toInt() ?: 0,
                equippedHatId = (map["equippedHatId"] as? String)?.ifBlank { "hat_apprentice" } ?: "hat_apprentice",
                equippedRobeId = (map["equippedRobeId"] as? String)?.ifBlank { "robe_apprentice" } ?: "robe_apprentice",
                equippedWandId = (map["equippedWandId"] as? String)?.ifBlank { "wand_ember" } ?: "wand_ember",
                equippedPetId = (map["equippedPetId"] as? String)?.ifBlank { "pet_imp" } ?: "pet_imp",
                cosmeticHatId = map["cosmeticHatId"] as? String ?: "",
                cosmeticRobeId = map["cosmeticRobeId"] as? String ?: "",
                cosmeticWandId = map["cosmeticWandId"] as? String ?: "",
                skinToneIndex = (map["skinToneIndex"] as? Number)?.toInt() ?: 1,
                hairStyleIndex = (map["hairStyleIndex"] as? Number)?.toInt() ?: 0,
                hairColorIndex = (map["hairColorIndex"] as? Number)?.toInt() ?: 1,
                hatStyleIndex = (map["hatStyleIndex"] as? Number)?.toInt() ?: 0,
                robeTrimColorIndex = (map["robeTrimColorIndex"] as? Number)?.toInt() ?: 0,
                hatColorIndex = (map["hatColorIndex"] as? Number)?.toInt() ?: -1,
                robeColorIndex = (map["robeColorIndex"] as? Number)?.toInt() ?: -1,
                wandColorIndex = (map["wandColorIndex"] as? Number)?.toInt() ?: -1,
                petColorIndex = (map["petColorIndex"] as? Number)?.toInt() ?: -1,
                equippedPetName = map["equippedPetName"] as? String ?: "",
                isFemale = map["isFemale"] as? Boolean ?: false,
                teamIndex = ((map["teamIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, 1),
                equippedBadgeId = map["equippedBadgeId"] as? String ?: "",
                hatchedStatType = map["hatchedStatType"] as? String ?: "",
                hatchedStatValue = (map["hatchedStatValue"] as? Number)?.toInt() ?: 0,
                hatchedMayCastId = map["hatchedMayCastId"] as? String ?: "",
                hatchedWillCastId = map["hatchedWillCastId"] as? String ?: "",
                blades = CoopEffectCodec.parseBlades(map["blades"]),
                traps = CoopEffectCodec.parseTraps(map["traps"]),
                shields = CoopEffectCodec.parseShields(map["shields"]),
                weaknesses = CoopEffectCodec.parseWeaknesses(map["weaknesses"]),
                overTimes = CoopEffectCodec.parseOverTimes(map["overTimes"])
            )
        }
    }
}

data class CoopRoundAction(
    val round: Long = 1L,
    val type: String = "cast",
    val spellId: String = "",
    val targetEnemyIndex: Int = 0,
    val willCastId: String = "",
    val targetAllyUid: String = ""
) {
    fun toMap(): Map<String, Any> = buildMap {
        put("round", round)
        put("type", type)
        put("spellId", spellId)
        put("targetEnemyIndex", targetEnemyIndex.toLong())
        if (willCastId.isNotBlank()) put("willCastId", willCastId)
        if (targetAllyUid.isNotBlank()) put("targetAllyUid", targetAllyUid)
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): CoopRoundAction = CoopRoundAction(
            round = (map["round"] as? Number)?.toLong() ?: 1L,
            type = map["type"] as? String ?: "pass",
            spellId = map["spellId"] as? String ?: "",
            targetEnemyIndex = (map["targetEnemyIndex"] as? Number)?.toInt() ?: 0,
            willCastId = map["willCastId"] as? String ?: "",
            targetAllyUid = map["targetAllyUid"] as? String ?: ""
        )
    }
}

data class CoopPlayerReward(
    val xpReward: Long = 0L,
    val goldReward: Long = 0L,
    val tcRewardId: String? = null,
    val gearDropId: String? = null,
    val furnitureDropId: String? = null,
    val castleDropId: String? = null
) {
    fun toMap(): Map<String, Any> = buildMap {
        put("xpReward", xpReward)
        put("goldReward", goldReward)
        if (tcRewardId != null) put("tcRewardId", tcRewardId)
        if (gearDropId != null) put("gearDropId", gearDropId)
        if (furnitureDropId != null) put("furnitureDropId", furnitureDropId)
        if (castleDropId != null) put("castleDropId", castleDropId)
    }

    companion object {
        fun fromMap(map: Map<String, Any?>): CoopPlayerReward = CoopPlayerReward(
            xpReward = (map["xpReward"] as? Number)?.toLong() ?: 0L,
            goldReward = (map["goldReward"] as? Number)?.toLong() ?: 0L,
            tcRewardId = map["tcRewardId"] as? String,
            gearDropId = map["gearDropId"] as? String,
            furnitureDropId = map["furnitureDropId"] as? String,
            castleDropId = map["castleDropId"] as? String
        )
    }
}

data class CoopRoundEvent(
    val fromPlayer: Boolean = true,
    val fromPet: Boolean = false,
    val casterUid: String = "",
    val casterName: String = "",
    val casterSlot: Int = 0,
    val targetSlot: Int = 0,
    val school: String = MagicSchool.FIRE.name,
    val spellId: String = "",
    val spellName: String = "",
    val spellKind: String = SpellKind.DAMAGE.name,
    val fizzled: Boolean = false,
    val amount: Int = 0,
    val isHeal: Boolean = false,
    val summaryText: String = "",
    val enemyHpAfter: Int = 0,
    val enemyHpsAfter: Map<String, Int> = emptyMap(),
    val playerHpsAfter: Map<String, Int> = emptyMap(),
    val casterRegularPipsAfter: Int = -1,
    val casterPowerPipsAfter: Int = -1
) {
    val magicSchool: MagicSchool get() = MagicSchool.fromRaw(school)
    val kindEnum: SpellKind
        get() = runCatching { SpellKind.valueOf(spellKind) }.getOrDefault(SpellKind.DAMAGE)

    fun toMap(): Map<String, Any> = buildMap {
        put("fromPlayer", fromPlayer)
        put("fromPet", fromPet)
        put("casterUid", casterUid)
        put("casterName", casterName)
        put("casterSlot", casterSlot.toLong())
        put("targetSlot", targetSlot.toLong())
        put("school", school)
        put("spellId", spellId)
        put("spellName", spellName)
        put("spellKind", spellKind)
        put("fizzled", fizzled)
        put("amount", amount.toLong())
        put("isHeal", isHeal)
        put("summaryText", summaryText)
        put("enemyHpAfter", enemyHpAfter.toLong())
        if (enemyHpsAfter.isNotEmpty()) {
            put("enemyHpsAfter", enemyHpsAfter.mapValues { it.value.toLong() })
        }
        put("playerHpsAfter", playerHpsAfter.mapValues { it.value.toLong() })
        if (casterRegularPipsAfter >= 0) put("casterRegularPipsAfter", casterRegularPipsAfter.toLong())
        if (casterPowerPipsAfter >= 0) put("casterPowerPipsAfter", casterPowerPipsAfter.toLong())
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromMap(map: Map<String, Any?>): CoopRoundEvent {
            val hps = (map["playerHpsAfter"] as? Map<String, Any?>).orEmpty()
                .mapValues { (_, v) -> (v as? Number)?.toInt() ?: 0 }
            val enemyHps = (map["enemyHpsAfter"] as? Map<String, Any?>).orEmpty()
                .mapValues { (_, v) -> (v as? Number)?.toInt() ?: 0 }
            return CoopRoundEvent(
                fromPlayer = map["fromPlayer"] as? Boolean ?: true,
                fromPet = map["fromPet"] as? Boolean ?: false,
                casterUid = map["casterUid"] as? String ?: "",
                casterName = map["casterName"] as? String ?: "",
                casterSlot = (map["casterSlot"] as? Number)?.toInt() ?: 0,
                targetSlot = (map["targetSlot"] as? Number)?.toInt() ?: 0,
                school = map["school"] as? String ?: MagicSchool.FIRE.name,
                spellId = map["spellId"] as? String ?: "",
                spellName = map["spellName"] as? String ?: "",
                spellKind = map["spellKind"] as? String ?: SpellKind.DAMAGE.name,
                fizzled = map["fizzled"] as? Boolean ?: false,
                amount = (map["amount"] as? Number)?.toInt() ?: 0,
                isHeal = map["isHeal"] as? Boolean ?: false,
                summaryText = map["summaryText"] as? String ?: "",
                enemyHpAfter = (map["enemyHpAfter"] as? Number)?.toInt() ?: 0,
                enemyHpsAfter = enemyHps,
                playerHpsAfter = hps,
                casterRegularPipsAfter = (map["casterRegularPipsAfter"] as? Number)?.toInt() ?: -1,
                casterPowerPipsAfter = (map["casterPowerPipsAfter"] as? Number)?.toInt() ?: -1
            )
        }
    }
}

data class CoopEnemyEffects(
    val blades: List<BladeEffect> = emptyList(),
    val traps: List<TrapEffect> = emptyList(),
    val shields: List<ShieldEffect> = emptyList(),
    val weaknesses: List<WeaknessEffect> = emptyList(),
    val overTimes: List<OverTimeEffect> = emptyList()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "blades" to blades.map { CoopEffectCodec.bladeToMap(it) },
        "traps" to traps.map { CoopEffectCodec.trapToMap(it) },
        "shields" to shields.map { CoopEffectCodec.shieldToMap(it) },
        "weaknesses" to weaknesses.map { CoopEffectCodec.weaknessToMap(it) },
        "overTimes" to overTimes.map { CoopEffectCodec.overTimeToMap(it) }
    )

    companion object {
        fun fromMap(map: Map<String, Any?>?): CoopEnemyEffects {
            if (map == null) return CoopEnemyEffects()
            return CoopEnemyEffects(
                blades = CoopEffectCodec.parseBlades(map["blades"]),
                traps = CoopEffectCodec.parseTraps(map["traps"]),
                shields = CoopEffectCodec.parseShields(map["shields"]),
                weaknesses = CoopEffectCodec.parseWeaknesses(map["weaknesses"]),
                overTimes = CoopEffectCodec.parseOverTimes(map["overTimes"])
            )
        }
    }
}

data class CoopEnemySlot(
    val slotIndex: Int = 0,
    val enemyId: String = "lost_soul",
    val name: String = "Enemy",
    val school: String = MagicSchool.DEATH.name,
    val isBoss: Boolean = false,
    val hp: Long = 350L,
    val maxHp: Long = 350L,
    val regularPips: Long = 1L,
    val powerPips: Long = 0L,
    val effects: CoopEnemyEffects = CoopEnemyEffects()
) {
    val magicSchool: MagicSchool get() = MagicSchool.fromRaw(school)

    fun toCombatantState(): CombatantState = CombatantState(
        id = "enemy_$slotIndex",
        name = name,
        school = magicSchool,
        hp = hp.toInt().coerceAtLeast(0),
        maxHp = maxHp.toInt().coerceAtLeast(1),
        regularPips = regularPips.toInt().coerceAtLeast(0),
        powerPips = powerPips.toInt().coerceAtLeast(0),
        isPlayer = false,
        isBoss = isBoss,
        templateId = enemyId,
        blades = effects.blades,
        traps = effects.traps,
        shields = effects.shields,
        weaknesses = effects.weaknesses,
        overTimes = effects.overTimes
    )

    fun toMap(): Map<String, Any> = mapOf(
        "slotIndex" to slotIndex.toLong(),
        "enemyId" to enemyId,
        "name" to name,
        "school" to school,
        "isBoss" to isBoss,
        "hp" to hp,
        "maxHp" to maxHp,
        "regularPips" to regularPips,
        "powerPips" to powerPips,
        "effects" to effects.toMap()
    )

    companion object {
        fun fromEnemyTemplate(enemy: EnemyTemplate, slotIndex: Int): CoopEnemySlot = CoopEnemySlot(
            slotIndex = slotIndex,
            enemyId = enemy.id,
            name = enemy.name,
            school = enemy.school.name,
            isBoss = enemy.isBoss,
            hp = enemy.maxHp.toLong(),
            maxHp = enemy.maxHp.toLong(),
            regularPips = if (enemy.isBoss) 2L else 1L,
            powerPips = if (enemy.isBoss) 1L else 0L
        )

        fun fromCombatant(c: CombatantState, enemyId: String, slotIndex: Int): CoopEnemySlot = CoopEnemySlot(
            slotIndex = slotIndex,
            enemyId = enemyId,
            name = c.name,
            school = c.school.name,
            isBoss = c.isBoss,
            hp = c.hp.toLong().coerceAtLeast(0L),
            maxHp = c.maxHp.toLong().coerceAtLeast(1L),
            regularPips = c.regularPips.toLong().coerceAtLeast(0L),
            powerPips = c.powerPips.toLong().coerceAtLeast(0L),
            effects = CoopEnemyEffects(
                blades = c.blades,
                traps = c.traps,
                shields = c.shields,
                weaknesses = c.weaknesses,
                overTimes = c.overTimes
            )
        )

        @Suppress("UNCHECKED_CAST")
        fun fromMap(map: Map<String, Any?>, fallbackIndex: Int = 0): CoopEnemySlot = CoopEnemySlot(
            slotIndex = (map["slotIndex"] as? Number)?.toInt() ?: fallbackIndex,
            enemyId = map["enemyId"] as? String ?: "lost_soul",
            name = map["name"] as? String ?: "Enemy",
            school = map["school"] as? String ?: MagicSchool.DEATH.name,
            isBoss = map["isBoss"] as? Boolean ?: false,
            hp = (map["hp"] as? Number)?.toLong() ?: 350L,
            maxHp = (map["maxHp"] as? Number)?.toLong() ?: 350L,
            regularPips = (map["regularPips"] as? Number)?.toLong() ?: 1L,
            powerPips = (map["powerPips"] as? Number)?.toLong() ?: 0L,
            effects = CoopEnemyEffects.fromMap(map["effects"] as? Map<String, Any?>)
        )
    }
}

data class CoopDuelBattle(
    val id: String = "",
    val hostId: String = "",
    val zoneName: String = "",
    val enemyId: String = "",
    val enemyName: String = "",
    val enemySchool: String = MagicSchool.DEATH.name,
    val enemyIsBoss: Boolean = false,
    val enemyHp: Long = 350L,
    val enemyMaxHp: Long = 350L,
    val enemyRegularPips: Long = 1L,
    val enemyPowerPips: Long = 0L,
    val enemyEffects: CoopEnemyEffects = CoopEnemyEffects(),
    val enemies: List<CoopEnemySlot> = emptyList(),
    val round: Long = 1L,
    val status: String = "active",
    val joinable: Boolean = true,
    val maxPlayers: Int = 4,
    val participantIds: List<String> = emptyList(),
    val players: Map<String, CoopPlayerSlot> = emptyMap(),
    val pendingActions: Map<String, CoopRoundAction> = emptyMap(),
    val combatLog: List<String> = emptyList(),
    val lastRoundSeq: Long = 0L,
    val lastRoundEvents: List<CoopRoundEvent> = emptyList(),
    val claimedByIds: List<String> = emptyList(),
    val xpReward: Long = 0L,
    val goldReward: Long = 0L,
    val tcRewardId: String? = null,
    val gearDropId: String? = null,
    val furnitureDropId: String? = null,
    val castleDropId: String? = null,
    val playerRewards: Map<String, CoopPlayerReward> = emptyMap(),
    val mode: String = "coop_pve",
    val gauntletId: String = "",
    val gauntletStage: Int = 0,
    val winningTeam: Int = -1,
    val roundStartedAt: Timestamp? = null,
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val isPvp: Boolean get() = mode == "pvp"
    val enemyMagicSchool: MagicSchool get() = MagicSchool.fromRaw(enemySchool)
    val orderedPlayers: List<CoopPlayerSlot>
        get() = participantIds.mapNotNull { players[it] }.sortedBy { it.slotIndex }

    fun teamPlayers(teamIdx: Int): List<CoopPlayerSlot> =
        orderedPlayers.filter { it.teamIndex == teamIdx }

    fun teamCount(teamIdx: Int): Int =
        orderedPlayers.count { it.teamIndex == teamIdx }

    /** Wizard101 alternating fill: always place the next joiner on the side with fewer wizards (Team 0 first on tie). */
    fun nextAlternatingTeamIndex(): Int =
        if (teamCount(0) <= teamCount(1)) 0 else 1

    val orderedEnemies: List<CoopEnemySlot>
        get() = if (enemies.isNotEmpty()) {
            enemies.sortedBy { it.slotIndex }
        } else {
            listOf(
                CoopEnemySlot(
                    slotIndex = 0,
                    enemyId = enemyId,
                    name = enemyName,
                    school = enemySchool,
                    isBoss = enemyIsBoss,
                    hp = enemyHp,
                    maxHp = enemyMaxHp,
                    regularPips = enemyRegularPips,
                    powerPips = enemyPowerPips,
                    effects = enemyEffects
                )
            )
        }

    val hostName: String
        get() = players[hostId]?.wizardName?.takeIf { it.isNotBlank() }
            ?: orderedPlayers.firstOrNull()?.wizardName?.takeIf { it.isNotBlank() }
            ?: "Wizard"

    fun isActiveAndFresh(
        nowMs: Long = System.currentTimeMillis(),
        maxAgeMs: Long = DEFAULT_BATTLE_MAX_AGE_MS
    ): Boolean {
        if (status != "active") return false
        if (hostId.isBlank() || participantIds.isEmpty()) return false
        if (!participantIds.contains(hostId)) return false
        val hostSlot = players[hostId] ?: return false
        if (hostSlot.wizardName.trim().length < 2) return false
        val tsMs = (updatedAt ?: createdAt)?.toDate()?.time ?: return false
        return (nowMs - tsMs) <= maxAgeMs
    }

    fun toEnemyCombatant(): CombatantState = orderedEnemies.first().toCombatantState()

    fun toEnemyCombatants(): List<CombatantState> = orderedEnemies.map { it.toCombatantState() }

    companion object {
        const val DEFAULT_BATTLE_MAX_AGE_MS = 75_000L

        @Suppress("UNCHECKED_CAST")
        fun fromSnapshot(doc: DocumentSnapshot): CoopDuelBattle? {
            val data = doc.data ?: return null
            val participantsRaw = (data["participantIds"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
            val playersRaw = (data["players"] as? Map<String, Any?>).orEmpty()
            val parsedPlayers = playersRaw.mapNotNull { (k, v) ->
                (v as? Map<String, Any?>)?.let { k to CoopPlayerSlot.fromMap(it) }
            }.toMap()
            val actionsRaw = (data["pendingActions"] as? Map<String, Any?>).orEmpty()
            val parsedActions = actionsRaw.mapNotNull { (k, v) ->
                (v as? Map<String, Any?>)?.let { k to CoopRoundAction.fromMap(it) }
            }.toMap()
            val eventsRaw = (data["lastRoundEvents"] as? List<*>).orEmpty()
            val parsedEvents = eventsRaw.mapNotNull { (it as? Map<String, Any?>)?.let(CoopRoundEvent::fromMap) }
            val enemiesRaw = (data["enemies"] as? List<*>).orEmpty()
            val parsedEnemies = enemiesRaw.mapIndexedNotNull { idx, item ->
                (item as? Map<String, Any?>)?.let { CoopEnemySlot.fromMap(it, idx) }
            }
            val logRaw = (data["combatLog"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
            val claimedRaw = (data["claimedByIds"] as? List<*>)?.mapNotNull { it as? String }.orEmpty()
            val rewardsRaw = (data["playerRewards"] as? Map<String, Any?>).orEmpty()
            val parsedRewards = rewardsRaw.mapNotNull { (k, v) ->
                (v as? Map<String, Any?>)?.let { k to CoopPlayerReward.fromMap(it) }
            }.toMap()

            return CoopDuelBattle(
                id = doc.id,
                hostId = data["hostId"] as? String ?: "",
                zoneName = data["zoneName"] as? String ?: "Astral Realm",
                enemyId = data["enemyId"] as? String ?: "lost_soul",
                enemyName = data["enemyName"] as? String ?: "Enemy",
                enemySchool = data["enemySchool"] as? String ?: MagicSchool.DEATH.name,
                enemyIsBoss = data["enemyIsBoss"] as? Boolean ?: false,
                enemyHp = (data["enemyHp"] as? Number)?.toLong() ?: 350L,
                enemyMaxHp = (data["enemyMaxHp"] as? Number)?.toLong() ?: 350L,
                enemyRegularPips = (data["enemyRegularPips"] as? Number)?.toLong() ?: 1L,
                enemyPowerPips = (data["enemyPowerPips"] as? Number)?.toLong() ?: 0L,
                enemyEffects = CoopEnemyEffects.fromMap(data["enemyEffects"] as? Map<String, Any?>),
                enemies = parsedEnemies,
                round = (data["round"] as? Number)?.toLong() ?: 1L,
                status = data["status"] as? String ?: "active",
                joinable = data["joinable"] as? Boolean ?: true,
                maxPlayers = (data["maxPlayers"] as? Number)?.toInt() ?: 4,
                participantIds = participantsRaw,
                players = parsedPlayers,
                pendingActions = parsedActions,
                combatLog = logRaw,
                lastRoundSeq = (data["lastRoundSeq"] as? Number)?.toLong() ?: 0L,
                lastRoundEvents = parsedEvents,
                claimedByIds = claimedRaw,
                xpReward = (data["xpReward"] as? Number)?.toLong() ?: 0L,
                goldReward = (data["goldReward"] as? Number)?.toLong() ?: 0L,
                tcRewardId = data["tcRewardId"] as? String,
                gearDropId = data["gearDropId"] as? String,
                furnitureDropId = data["furnitureDropId"] as? String,
                castleDropId = data["castleDropId"] as? String,
                playerRewards = parsedRewards,
                mode = data["mode"] as? String ?: "coop_pve",
                gauntletId = data["gauntletId"] as? String ?: "",
                gauntletStage = (data["gauntletStage"] as? Number)?.toInt() ?: 0,
                winningTeam = (data["winningTeam"] as? Number)?.toInt() ?: -1,
                roundStartedAt = doc.getTimestamp("roundStartedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            )
        }
    }
}

private object CoopEffectCodec {
    fun bladeToMap(b: BladeEffect): Map<String, Any> = buildMap {
        put("id", b.id)
        if (b.school != null) put("school", b.school.name)
        put("percent", b.percent.toLong())
        put("label", b.label)
    }

    fun trapToMap(t: TrapEffect): Map<String, Any> = buildMap {
        put("id", t.id)
        if (t.school != null) put("school", t.school.name)
        put("percent", t.percent.toLong())
        put("label", t.label)
    }

    fun shieldToMap(s: ShieldEffect): Map<String, Any> = buildMap {
        put("id", s.id)
        if (s.school != null) put("school", s.school.name)
        put("percent", s.percent.toLong())
        put("label", s.label)
    }

    fun weaknessToMap(w: WeaknessEffect): Map<String, Any> = mapOf(
        "id" to w.id,
        "percent" to w.percent.toLong()
    )

    fun overTimeToMap(o: OverTimeEffect): Map<String, Any> = mapOf(
        "id" to o.id,
        "isHeal" to o.isHeal,
        "school" to o.school.name,
        "perTick" to o.perTick.toLong(),
        "remainingTicks" to o.remainingTicks.toLong(),
        "label" to o.label
    )

    fun parseBlades(raw: Any?): List<BladeEffect> = (raw as? List<*>).orEmpty().mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        BladeEffect(
            id = m["id"] as? String ?: "",
            school = (m["school"] as? String)?.let { MagicSchool.fromRaw(it) },
            percent = (m["percent"] as? Number)?.toInt() ?: 0,
            label = m["label"] as? String ?: ""
        )
    }

    fun parseTraps(raw: Any?): List<TrapEffect> = (raw as? List<*>).orEmpty().mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        TrapEffect(
            id = m["id"] as? String ?: "",
            school = (m["school"] as? String)?.let { MagicSchool.fromRaw(it) },
            percent = (m["percent"] as? Number)?.toInt() ?: 0,
            label = m["label"] as? String ?: ""
        )
    }

    fun parseShields(raw: Any?): List<ShieldEffect> = (raw as? List<*>).orEmpty().mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        ShieldEffect(
            id = m["id"] as? String ?: "",
            school = (m["school"] as? String)?.let { MagicSchool.fromRaw(it) },
            percent = (m["percent"] as? Number)?.toInt() ?: 0,
            label = m["label"] as? String ?: ""
        )
    }

    fun parseWeaknesses(raw: Any?): List<WeaknessEffect> = (raw as? List<*>).orEmpty().mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        WeaknessEffect(
            id = m["id"] as? String ?: "",
            percent = (m["percent"] as? Number)?.toInt() ?: 0
        )
    }

    fun parseOverTimes(raw: Any?): List<OverTimeEffect> = (raw as? List<*>).orEmpty().mapNotNull { item ->
        val m = item as? Map<*, *> ?: return@mapNotNull null
        OverTimeEffect(
            id = m["id"] as? String ?: "",
            isHeal = m["isHeal"] as? Boolean ?: false,
            school = MagicSchool.fromRaw(m["school"] as? String),
            perTick = (m["perTick"] as? Number)?.toInt() ?: 0,
            remainingTicks = (m["remainingTicks"] as? Number)?.toInt() ?: 0,
            label = m["label"] as? String ?: ""
        )
    }
}
