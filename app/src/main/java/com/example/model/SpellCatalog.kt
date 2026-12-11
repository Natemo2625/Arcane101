package com.example.model

enum class SpellKind {
    DAMAGE,
    AOE_DAMAGE,
    DOT,
    DRAIN,
    HEAL,
    HOT,
    BLADE,
    TRAP,
    SHIELD,
    WEAKNESS;

    val isFriendlySupport: Boolean
        get() = this == HEAL || this == HOT || this == BLADE || this == SHIELD

    val isOffensiveOrDebuff: Boolean
        get() = !isFriendlySupport
}

data class SpellDef(
    val id: String,
    val name: String,
    val school: MagicSchool,
    val pipCost: Int,
    val accuracy: Int,
    val kind: SpellKind,
    val minPower: Int = 0,
    val maxPower: Int = 0,
    val dotPerTick: Int = 0,
    val ticks: Int = 0,
    val modifierPercent: Int = 0,
    val selfTrapPercent: Int = 0,
    val targetSchool: MagicSchool? = null,
    val isTreasureCard: Boolean = false,
    val isGearOnly: Boolean = false,
    val description: String,
    val unlockLevel: Int = 1,
    val tuitionCost: Int = 100,
    val sellGold: Int = 45
)

enum class GearRarity(val label: String) {
    COMMON("Standard"),
    RARE("Rare"),
    EPIC("Epic Relic"),
    MYTHIC("Mythic Drop"),
    SOVEREIGN("School Sovereign")
}

enum class GearSlot { HAT, ROBE, WAND, PET, PIN }

data class MayCastAbility(
    val spellId: String,
    val chancePercent: Int,
    val label: String = ""
)

data class WillCastAbility(
    val spellId: String,
    val cooldownRounds: Int,
    val label: String = ""
)

data class GearItem(
    val id: String,
    val name: String,
    val slot: GearSlot,
    val school: MagicSchool,
    val hpBonus: Int = 0,
    val manaBonus: Int = 0,
    val powerPipBonus: Int = 0,
    val accuracyBonus: Int = 0,
    val damageBonus: Int = 0,
    val goldCost: Int = 0,
    val description: String,
    val isDropOnly: Boolean = false,
    val rarity: GearRarity = GearRarity.COMMON,
    val dropSourceHint: String = "",
    /** True when damageBonus applies specifically to [school] (+ cross-trained Mastery Pin school) and outperforms universal gear. */
    val isSchoolExclusive: Boolean = false,
    /** For GearSlot.PIN: attaches Power Pip Mastery + gear synergy to this cross-trained school. */
    val masterySchool: MagicSchool? = null,
    /** Gear-exclusive spells automatically woven into combat decks when this gear is equipped. */
    val grantedSpellIds: List<String> = emptyList(),
    /** Passive chance-to-trigger bonus spells (auto-cast by wizard, or by pet if GearSlot.PET). */
    val mayCastAbilities: List<MayCastAbility> = emptyList(),
    /** Active player-selected cooldown spells (cast by wizard, or by pet if GearSlot.PET). */
    val willCastAbilities: List<WillCastAbility> = emptyList(),
    val sellValue: Int = (goldCost * 0.45f).toInt().coerceAtLeast(if (isDropOnly) 180 else 25)
)

data class CastleItem(
    val id: String,
    val name: String,
    val themeSchool: MagicSchool,
    val description: String,
    val goldCost: Int = 0,
    val sellValue: Int = 0,
    val isDropOnly: Boolean = false,
    val isDefault: Boolean = false,
    val rarity: GearRarity = GearRarity.COMMON,
    val dropSourceHint: String = "",
    val floorColor: Triple<Float, Float, Float>,
    val wallColor: Triple<Float, Float, Float>,
    val accentColor: Triple<Float, Float, Float>
)

enum class FurnitureShape {
    BOOKSHELF,
    CRYSTAL_GLOBE,
    ALCHEMY_TABLE,
    BRAZIER,
    THRONE,
    FOUNTAIN,
    STATUE,
    BANNER,
    ORRERY,
    RUG,
    TRAINING_DUMMY
}

data class FurnitureItem(
    val id: String,
    val name: String,
    val school: MagicSchool,
    val shape: FurnitureShape,
    val goldCost: Int = 0,
    val sellValue: Int = (goldCost * 0.5f).toInt().coerceAtLeast(65),
    val isDropOnly: Boolean = false,
    val rarity: GearRarity = GearRarity.RARE,
    val description: String,
    val dropSourceHint: String = "",
    val primaryRgb: Triple<Float, Float, Float>,
    val accentRgb: Triple<Float, Float, Float>
)

data class QuestDef(
    val id: String,
    val title: String,
    val giverName: String,
    val zoneName: String,
    val targetZone: SpiralZone,
    val objectiveText: String,
    val requiredEnemyId: String? = null,
    val rewardXp: Int,
    val rewardGold: Int,
    val rewardTcId: String? = null,
    val rewardSpellId: String? = null,
    val rewardFurnitureId: String? = null,
    val requiredSchool: MagicSchool? = null,
    val requiredLevel: Int = 1,
    val isOptionalSpellQuest: Boolean = false
)

object SpellCatalog {
    val allSpells: List<SpellDef> = listOf(
        // === FIRE ===
        SpellDef("fire_cat", "Cinder Lynx", MagicSchool.FIRE, 1, 75, SpellKind.DAMAGE, 85, 125, description = "85-125 Fire damage to 1 enemy.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("fire_elf", "Ember Sprite", MagicSchool.FIRE, 2, 75, SpellKind.DOT, 55, 65, dotPerTick = 45, ticks = 3, description = "55-65 Fire + 135 over 3 rounds.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("fire_blade", "Pyre Blade", MagicSchool.FIRE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.FIRE, description = "+35% to next Fire spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("fire_trap", "Cinder Trap", MagicSchool.FIRE, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.FIRE, description = "+30% to next Fire hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("sunbird", "Solar Phoenix", MagicSchool.FIRE, 3, 75, SpellKind.DAMAGE, 295, 355, description = "295-355 Fire damage.", unlockLevel = 2, tuitionCost = 160),
        SpellDef("meteor_strike", "Starfall Meteor", MagicSchool.FIRE, 4, 75, SpellKind.AOE_DAMAGE, 305, 345, description = "305-345 Fire damage to all enemies.", unlockLevel = 4, tuitionCost = 220),
        SpellDef("hephaestus", "Pyre Wyrm", MagicSchool.FIRE, 5, 75, SpellKind.DOT, 210, 250, dotPerTick = 90, ticks = 3, description = "210-250 Fire + 270 over 3 rounds.", unlockLevel = 5, tuitionCost = 290),
        SpellDef("fire_dragon", "Magma Dragon", MagicSchool.FIRE, 7, 75, SpellKind.AOE_DAMAGE, 520, 600, description = "520-600 Fire damage to all enemies.", unlockLevel = 6, tuitionCost = 380),
        SpellDef("efreet", "Ashen Efreet", MagicSchool.FIRE, 8, 75, SpellKind.DAMAGE, 795, 895, description = "795-895 Fire damage to 1 enemy.", unlockLevel = 8, tuitionCost = 520),
        SpellDef("sun_serpent", "Helios Serpent", MagicSchool.FIRE, 10, 75, SpellKind.DAMAGE, 960, 1080, description = "960-1080 scorching Fire burst.", unlockLevel = 10, tuitionCost = 680),
        SpellDef("ignite_aura", "Blaze Chant", MagicSchool.FIRE, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.FIRE, description = "+45% to next Fire spell.", unlockLevel = 7, tuitionCost = 420),

        // === ICE ===
        SpellDef("frost_beetle", "Rime Scarab", MagicSchool.ICE, 1, 80, SpellKind.DAMAGE, 70, 110, description = "70-110 Ice damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("tower_shield", "Aegis Ward", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 50, description = "-50% to next incoming attack.", unlockLevel = 1, tuitionCost = 120),
        SpellDef("ice_blade", "Glacier Blade", MagicSchool.ICE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.ICE, description = "+35% to next Ice spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("ice_trap", "Frost Trap", MagicSchool.ICE, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.ICE, description = "+30% to next Ice hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("evil_snowman", "Frost Golem", MagicSchool.ICE, 3, 80, SpellKind.DAMAGE, 240, 300, description = "240-300 Ice damage.", unlockLevel = 2, tuitionCost = 160),
        SpellDef("blizzard", "Hailstorm", MagicSchool.ICE, 4, 80, SpellKind.AOE_DAMAGE, 250, 290, description = "250-290 Ice damage to all enemies.", unlockLevel = 4, tuitionCost = 220),
        SpellDef("ice_wyvern", "Glacier Wyvern", MagicSchool.ICE, 5, 80, SpellKind.DAMAGE, 390, 460, description = "390-460 Ice damage.", unlockLevel = 5, tuitionCost = 280),
        SpellDef("frost_giant", "Boreal Titan", MagicSchool.ICE, 7, 80, SpellKind.AOE_DAMAGE, 440, 500, description = "440-500 Ice damage to all enemies.", unlockLevel = 6, tuitionCost = 380),
        SpellDef("wool_mammoth", "Tundra Mammoth", MagicSchool.ICE, 8, 80, SpellKind.DAMAGE, 690, 770, description = "690-770 Ice crushing strike.", unlockLevel = 8, tuitionCost = 520),
        SpellDef("snow_angel", "Permafrost Seraph", MagicSchool.ICE, 9, 80, SpellKind.DOT, 380, 440, dotPerTick = 120, ticks = 3, description = "380-440 Ice + 360 over 3 rounds.", unlockLevel = 9, tuitionCost = 620),
        SpellDef("glacial_fortress", "Bastion Bulwark", MagicSchool.ICE, 1, 100, SpellKind.SHIELD, modifierPercent = 65, description = "-65% to next incoming attack.", unlockLevel = 7, tuitionCost = 400),

        // === STORM ===
        SpellDef("thunder_snake", "Volt Serpent", MagicSchool.STORM, 1, 70, SpellKind.DAMAGE, 105, 145, description = "105-145 Storm damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("storm_blade", "Tempest Blade", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.STORM, description = "+35% to next Storm spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("storm_trap", "Spark Trap", MagicSchool.STORM, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.STORM, description = "+30% to next Storm hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("lightning_bats", "Spark Wing", MagicSchool.STORM, 2, 70, SpellKind.DAMAGE, 245, 285, description = "245-285 Storm damage.", unlockLevel = 1, tuitionCost = 120),
        SpellDef("storm_shark", "Riptide Drake", MagicSchool.STORM, 3, 70, SpellKind.DAMAGE, 375, 435, description = "375-435 Storm damage.", unlockLevel = 2, tuitionCost = 170),
        SpellDef("tempest", "Maelstrom", MagicSchool.STORM, 4, 70, SpellKind.AOE_DAMAGE, 320, 360, description = "320-360 Storm damage to all enemies.", unlockLevel = 4, tuitionCost = 230),
        SpellDef("kraken", "Abyssal Kraken", MagicSchool.STORM, 5, 70, SpellKind.DAMAGE, 520, 600, description = "520-600 Storm damage.", unlockLevel = 5, tuitionCost = 300),
        SpellDef("storm_lord", "Thunder Sovereign", MagicSchool.STORM, 7, 70, SpellKind.AOE_DAMAGE, 590, 660, description = "590-660 Storm damage to all enemies.", unlockLevel = 6, tuitionCost = 400),
        SpellDef("leviathan", "Deepsea Leviathan", MagicSchool.STORM, 8, 70, SpellKind.DAMAGE, 940, 1050, description = "940-1050 crushing Storm surge.", unlockLevel = 8, tuitionCost = 540),
        SpellDef("storm_owl", "Astral Owl", MagicSchool.STORM, 10, 70, SpellKind.DAMAGE, 1180, 1320, description = "1180-1320 devastating lightning strike.", unlockLevel = 10, tuitionCost = 700),
        SpellDef("galvanic_charm", "Stormsurge Aura", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.STORM, description = "+45% to next Storm spell.", unlockLevel = 7, tuitionCost = 420),

        // === MYTH ===
        SpellDef("blood_bat", "Rune Fang", MagicSchool.MYTH, 1, 80, SpellKind.DAMAGE, 80, 120, description = "80-120 Myth damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("myth_blade", "Fable Blade", MagicSchool.MYTH, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.MYTH, description = "+35% to next Myth spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("myth_trap", "Rune Trap", MagicSchool.MYTH, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.MYTH, description = "+30% to next Myth hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("troll", "Stone Troll", MagicSchool.MYTH, 2, 80, SpellKind.DAMAGE, 175, 215, description = "175-215 Myth damage.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("cyclops", "One-Eyed Titan", MagicSchool.MYTH, 3, 80, SpellKind.DAMAGE, 265, 325, description = "265-325 Myth damage.", unlockLevel = 2, tuitionCost = 160),
        SpellDef("humongofrog", "Titan Toad", MagicSchool.MYTH, 4, 80, SpellKind.AOE_DAMAGE, 265, 325, description = "265-325 Myth damage to all enemies.", unlockLevel = 4, tuitionCost = 220),
        SpellDef("minotaur", "Labyrinth Bull", MagicSchool.MYTH, 5, 80, SpellKind.DAMAGE, 440, 510, description = "440-510 Myth damage.", unlockLevel = 5, tuitionCost = 290),
        SpellDef("orthrus", "Twin-Fanged Cerberus", MagicSchool.MYTH, 7, 80, SpellKind.AOE_DAMAGE, 490, 550, description = "490-550 Myth damage to all enemies.", unlockLevel = 6, tuitionCost = 380),
        SpellDef("medusa", "Gorgon Sovereign", MagicSchool.MYTH, 8, 80, SpellKind.DAMAGE, 740, 830, description = "740-830 petrifying Myth strike.", unlockLevel = 8, tuitionCost = 520),
        SpellDef("basilisk", "Crown Basilisk", MagicSchool.MYTH, 9, 80, SpellKind.DOT, 420, 480, dotPerTick = 135, ticks = 3, description = "420-480 Myth + 405 over 3 rounds.", unlockLevel = 9, tuitionCost = 640),
        SpellDef("colossus_pact", "Legend Blade", MagicSchool.MYTH, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.MYTH, description = "+45% to next Myth spell.", unlockLevel = 7, tuitionCost = 420),

        // === LIFE ===
        SpellDef("imp", "Brambleling", MagicSchool.LIFE, 1, 90, SpellKind.DAMAGE, 65, 105, description = "65-105 Life damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("sprite", "Dewdrop", MagicSchool.LIFE, 1, 100, SpellKind.HOT, 50, 50, dotPerTick = 70, ticks = 3, description = "Heal 50 + 210 over 3 rounds.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("life_blade", "Verdant Blade", MagicSchool.LIFE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.LIFE, description = "+35% to next Life spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("life_trap", "Briar Trap", MagicSchool.LIFE, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.LIFE, description = "+30% to next Life hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("leprechaun", "Clover Warden", MagicSchool.LIFE, 2, 90, SpellKind.DAMAGE, 155, 195, description = "155-195 Life damage.", unlockLevel = 1, tuitionCost = 115),
        SpellDef("seraph", "Radiant Angel", MagicSchool.LIFE, 4, 90, SpellKind.DAMAGE, 330, 390, description = "330-390 Life damage.", unlockLevel = 3, tuitionCost = 210),
        SpellDef("satyr", "Sylvan Blessing", MagicSchool.LIFE, 4, 100, SpellKind.HEAL, 620, 620, description = "Restore 620 Health.", unlockLevel = 4, tuitionCost = 250),
        SpellDef("centaur", "Starwood Centaur", MagicSchool.LIFE, 5, 90, SpellKind.DAMAGE, 390, 460, description = "390-460 Life damage.", unlockLevel = 5, tuitionCost = 290),
        SpellDef("forest_lord", "Elder Grove Warden", MagicSchool.LIFE, 7, 90, SpellKind.AOE_DAMAGE, 450, 510, description = "450-510 Life damage to all enemies.", unlockLevel = 6, tuitionCost = 380),
        SpellDef("gnomes", "Emerald Guardians", MagicSchool.LIFE, 9, 90, SpellKind.DAMAGE, 780, 860, description = "780-860 booming nature strike.", unlockLevel = 9, tuitionCost = 600),
        SpellDef("rebirth", "Canopy Rebirth", MagicSchool.LIFE, 6, 100, SpellKind.HOT, 750, 750, dotPerTick = 120, ticks = 3, description = "Restore 750 + 360 over 3 rounds.", unlockLevel = 7, tuitionCost = 440),
        SpellDef("canopy_blade", "Gaia Charm", MagicSchool.LIFE, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.LIFE, description = "+45% to next Life spell.", unlockLevel = 7, tuitionCost = 420),

        // === DEATH ===
        SpellDef("dark_sprite", "Umbral Wisp", MagicSchool.DEATH, 1, 85, SpellKind.DAMAGE, 75, 115, description = "75-115 Death damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("death_blade", "Dusk Blade", MagicSchool.DEATH, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.DEATH, description = "+35% to next Death spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("death_trap", "Gloom Trap", MagicSchool.DEATH, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.DEATH, description = "+30% to next Death hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("ghoul", "Graveclaw", MagicSchool.DEATH, 2, 85, SpellKind.DRAIN, 160, 160, description = "160 Death damage, heal 50%.", unlockLevel = 1, tuitionCost = 120),
        SpellDef("feint", "Hex Gambit", MagicSchool.DEATH, 1, 100, SpellKind.TRAP, modifierPercent = 70, selfTrapPercent = 30, description = "+70% trap on enemy, +30% on self.", unlockLevel = 2, tuitionCost = 180),
        SpellDef("vampire", "Crimson Leech", MagicSchool.DEATH, 4, 85, SpellKind.DRAIN, 325, 325, description = "325 Death damage, heal 50%.", unlockLevel = 3, tuitionCost = 220),
        SpellDef("wraith", "Soul Reaper", MagicSchool.DEATH, 5, 85, SpellKind.DRAIN, 440, 440, description = "440 Death damage, heal 50%.", unlockLevel = 5, tuitionCost = 300),
        SpellDef("scarecrow", "Harvest Specter", MagicSchool.DEATH, 7, 85, SpellKind.DRAIN, 520, 520, description = "520 Death damage, heal 50%.", unlockLevel = 6, tuitionCost = 390),
        SpellDef("skeletal_dragon", "Bone Wyrm", MagicSchool.DEATH, 8, 85, SpellKind.DOT, 360, 410, dotPerTick = 140, ticks = 3, description = "360-410 Death + 420 over 3 rounds.", unlockLevel = 8, tuitionCost = 520),
        SpellDef("dr_von", "Crypt Sovereign", MagicSchool.DEATH, 9, 85, SpellKind.DRAIN, 790, 790, description = "790 Death damage, heal 50%.", unlockLevel = 9, tuitionCost = 640),
        SpellDef("umbral_blade", "Nightmare Charm", MagicSchool.DEATH, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.DEATH, description = "+45% to next Death spell.", unlockLevel = 7, tuitionCost = 420),

        // === BALANCE ===
        SpellDef("scarab", "Dune Beetle", MagicSchool.BALANCE, 1, 85, SpellKind.DAMAGE, 75, 115, description = "75-115 Balance damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("balance_blade", "Prism Blade", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 25, targetSchool = null, description = "+25% to next attack of any school.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("weakness", "Enfeeble", MagicSchool.BALANCE, 0, 100, SpellKind.WEAKNESS, modifierPercent = 25, description = "-25% to enemy's next attack.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("hex", "Astral Curse", MagicSchool.BALANCE, 1, 100, SpellKind.TRAP, modifierPercent = 35, targetSchool = null, description = "+35% trap for any school on target.", unlockLevel = 2, tuitionCost = 150),
        SpellDef("scorpion", "Gilded Scorpion", MagicSchool.BALANCE, 2, 85, SpellKind.DAMAGE, 175, 215, description = "175-215 Balance damage.", unlockLevel = 1, tuitionCost = 115),
        SpellDef("sandstorm", "Dune Tempest", MagicSchool.BALANCE, 4, 85, SpellKind.AOE_DAMAGE, 265, 305, description = "265-305 Balance damage to all enemies.", unlockLevel = 3, tuitionCost = 220),
        SpellDef("hydra", "Triad Hydra", MagicSchool.BALANCE, 6, 85, SpellKind.DAMAGE, 510, 570, description = "510-570 Balance damage.", unlockLevel = 5, tuitionCost = 310),
        SpellDef("ra", "Solar Sovereign", MagicSchool.BALANCE, 7, 85, SpellKind.AOE_DAMAGE, 460, 530, description = "460-530 Balance damage to all enemies.", unlockLevel = 6, tuitionCost = 390),
        SpellDef("chimera", "Astral Chimera", MagicSchool.BALANCE, 9, 85, SpellKind.DAMAGE, 770, 860, description = "770-860 tri-elemental Balance burst.", unlockLevel = 9, tuitionCost = 620),
        SpellDef("bladestorm", "Radiant Bladestorm", MagicSchool.BALANCE, 1, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = null, description = "+35% to next attack of ANY school.", unlockLevel = 7, tuitionCost = 430),
        SpellDef("sabertooth", "Sunlit Sabertooth", MagicSchool.BALANCE, 10, 85, SpellKind.DAMAGE, 940, 1050, description = "940-1050 Balance sovereign fang.", unlockLevel = 10, tuitionCost = 700),

        // === TRADABLE TREASURE CARDS (TC) ===
        SpellDef("tc_feint", "Hex Gambit TC", MagicSchool.DEATH, 1, 100, SpellKind.TRAP, modifierPercent = 75, selfTrapPercent = 25, isTreasureCard = true, description = "+75% trap on target, +25% on self.", sellGold = 80),
        SpellDef("tc_meteor", "Starfall Meteor TC", MagicSchool.FIRE, 4, 85, SpellKind.AOE_DAMAGE, 340, 380, isTreasureCard = true, description = "340-380 Fire damage to all enemies.", sellGold = 95),
        SpellDef("tc_tower_shield", "Aegis Ward TC", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 55, isTreasureCard = true, description = "-55% to next incoming attack.", sellGold = 65),
        SpellDef("tc_satyr", "Sylvan Blessing TC", MagicSchool.LIFE, 4, 100, SpellKind.HEAL, 680, 680, isTreasureCard = true, description = "Restore 680 Health.", sellGold = 90),
        SpellDef("tc_storm_blade", "Tempest Blade TC", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.STORM, isTreasureCard = true, description = "+45% to next Storm spell.", sellGold = 70),
        SpellDef("tc_kraken", "Leviathan Bolt TC", MagicSchool.STORM, 4, 80, SpellKind.DAMAGE, 520, 580, isTreasureCard = true, description = "520-580 Storm damage to 1 enemy.", sellGold = 110),
        SpellDef("tc_balance_blade", "Prism Blade TC", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 30, targetSchool = null, isTreasureCard = true, description = "+30% to next attack of any school.", sellGold = 70),
        SpellDef("tc_vampire", "Crimson Leech TC", MagicSchool.DEATH, 4, 90, SpellKind.DRAIN, 360, 360, isTreasureCard = true, description = "360 Death damage, heal 50%.", sellGold = 95),
        SpellDef("tc_dragon_ember", "Magma Dragon TC", MagicSchool.FIRE, 7, 85, SpellKind.AOE_DAMAGE, 580, 640, isTreasureCard = true, description = "580-640 Fire damage to all enemies.", sellGold = 135),
        SpellDef("tc_frost_giant", "Boreal Titan TC", MagicSchool.ICE, 7, 88, SpellKind.AOE_DAMAGE, 490, 550, isTreasureCard = true, description = "490-550 Ice damage to all enemies.", sellGold = 135),
        SpellDef("tc_judgment", "Astral Judgment TC", MagicSchool.BALANCE, 6, 90, SpellKind.DAMAGE, 560, 640, isTreasureCard = true, description = "560-640 Balance damage to 1 enemy.", sellGold = 130),
        SpellDef("tc_scarecrow", "Harvest Specter TC", MagicSchool.DEATH, 7, 90, SpellKind.DRAIN, 570, 570, isTreasureCard = true, description = "570 Death damage, heal 50%.", sellGold = 140),
        SpellDef("tc_gnomes", "Emerald Guardians TC", MagicSchool.LIFE, 8, 92, SpellKind.DAMAGE, 830, 910, isTreasureCard = true, description = "830-910 Life damage.", sellGold = 165),
        SpellDef("tc_storm_owl", "Astral Owl TC", MagicSchool.STORM, 9, 80, SpellKind.DAMAGE, 1240, 1380, isTreasureCard = true, description = "1240-1380 Storm damage.", sellGold = 195),
        SpellDef("tc_sun_serpent", "Helios Serpent TC", MagicSchool.FIRE, 9, 85, SpellKind.DAMAGE, 1020, 1120, isTreasureCard = true, description = "1020-1120 Fire damage.", sellGold = 185),
        SpellDef("tc_bladestorm", "Radiant Bladestorm TC", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 40, targetSchool = null, isTreasureCard = true, description = "+40% to next attack of ANY school.", sellGold = 120),

        // === GEAR-EXCLUSIVE SPELLS (ONLY OBTAINABLE VIA EQUIPPED GEAR) ===
        // Basic Bazaar Gear Spells
        SpellDef("item_aether_spark", "Aether Spark", MagicSchool.BALANCE, 0, 100, SpellKind.DAMAGE, 105, 135, isGearOnly = true, description = "Gear Spell: 105-135 Balance hit (0 Pip)."),
        SpellDef("item_ember_lash", "Cinder Lash", MagicSchool.FIRE, 2, 85, SpellKind.DOT, 130, 160, dotPerTick = 60, ticks = 3, isGearOnly = true, description = "Gear Spell: 130-160 Fire + 180 over 3 rds."),
        SpellDef("item_rime_bastion", "Rime Bastion", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 60, isGearOnly = true, description = "Gear Spell: -60% Ice Fortress shield."),
        SpellDef("item_arc_jolt", "Arcane Jolt", MagicSchool.STORM, 3, 80, SpellKind.DAMAGE, 390, 450, isGearOnly = true, description = "Gear Spell: 390-450 Storm surge."),
        SpellDef("item_fable_ward", "Fable Charm", MagicSchool.MYTH, 0, 100, SpellKind.BLADE, modifierPercent = 40, targetSchool = MagicSchool.MYTH, isGearOnly = true, description = "Gear Spell: +40% to next Myth spell."),
        SpellDef("item_dew_mending", "Meadow Mending", MagicSchool.LIFE, 2, 100, SpellKind.HOT, 210, 210, dotPerTick = 85, ticks = 3, isGearOnly = true, description = "Gear Spell: Heal 210 + 255 over 3 rds."),
        SpellDef("item_soul_sip", "Shadow Siphon", MagicSchool.DEATH, 3, 90, SpellKind.DRAIN, 280, 280, isGearOnly = true, description = "Gear Spell: 280 Death damage, heal 50%."),

        // Stronger Drop-Exclusive Relic Gear Spells
        SpellDef("item_helios_nova", "Helios Nova", MagicSchool.FIRE, 5, 85, SpellKind.AOE_DAMAGE, 470, 530, isGearOnly = true, description = "Relic Spell: 470-530 Fire damage to all enemies."),
        SpellDef("item_boreal_aegis", "Permafrost Aegis", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 75, isGearOnly = true, description = "Relic Spell: -75% incoming damage shield."),
        SpellDef("item_abyssal_surge", "Abyssal Surge", MagicSchool.STORM, 4, 85, SpellKind.AOE_DAMAGE, 430, 490, isGearOnly = true, description = "Relic Spell: 430-490 Storm damage to all enemies."),
        SpellDef("item_chronos_strike", "Chronos Shatter", MagicSchool.MYTH, 6, 90, SpellKind.AOE_DAMAGE, 560, 640, isGearOnly = true, description = "Relic Spell: 560-640 Myth damage to all enemies."),
        SpellDef("item_emerald_revival", "Emerald Revival", MagicSchool.LIFE, 4, 100, SpellKind.HOT, 520, 520, dotPerTick = 140, ticks = 3, isGearOnly = true, description = "Relic Spell: Heal 520 + 420 over 3 rds."),
        SpellDef("item_eclipse_reap", "Eclipse Reap", MagicSchool.DEATH, 5, 92, SpellKind.DRAIN, 490, 490, isGearOnly = true, description = "Relic Spell: 490 Death damage, heal 50%."),
        SpellDef("item_zenith_sharpen", "Zenith Aura", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = null, isGearOnly = true, description = "Relic Spell: +45% to next attack of ANY school."),
        SpellDef("item_astral_cataclysm", "Astral Cataclysm", MagicSchool.BALANCE, 7, 90, SpellKind.AOE_DAMAGE, 640, 720, isGearOnly = true, description = "Mythic Relic Spell: 640-720 Balance to all enemies.")
    )

    private val byId = allSpells.associateBy { it.id }

    fun getSpell(id: String): SpellDef = byId[id] ?: allSpells.first()

    val trainableSpells: List<SpellDef> = allSpells.filter { !it.isTreasureCard && !it.isGearOnly }

    val treasureCards: List<SpellDef> = allSpells.filter { it.isTreasureCard }

    val gearExclusiveSpells: List<SpellDef> = allSpells.filter { it.isGearOnly }

    fun starterLearnedFor(school: MagicSchool): List<String> {
        val base = when (school) {
            MagicSchool.FIRE -> listOf("fire_cat", "fire_blade", "fire_elf", "sunbird")
            MagicSchool.ICE -> listOf("frost_beetle", "tower_shield", "ice_blade", "evil_snowman")
            MagicSchool.STORM -> listOf("thunder_snake", "storm_blade", "lightning_bats", "storm_shark")
            MagicSchool.MYTH -> listOf("blood_bat", "myth_blade", "troll", "cyclops")
            MagicSchool.LIFE -> listOf("imp", "sprite", "life_blade", "leprechaun")
            MagicSchool.DEATH -> listOf("dark_sprite", "death_blade", "ghoul", "feint")
            MagicSchool.BALANCE -> listOf("scarab", "balance_blade", "weakness", "scorpion")
        }
        return (base + listOf("balance_blade", "tower_shield", "sprite")).distinct()
    }

    fun starterDeckFor(school: MagicSchool): List<String> {
        val primary = starterLearnedFor(school)
        return listOf(
            primary[0], primary[0], primary[0],
            primary[1], primary[1],
            primary[2], primary[2],
            primary[3],
            "balance_blade", "tower_shield", "sprite"
        )
    }

    fun starterTreasureCardsFor(school: MagicSchool): List<String> = when (school) {
        MagicSchool.FIRE -> listOf("tc_meteor", "tc_feint", "tc_balance_blade")
        MagicSchool.ICE -> listOf("tc_tower_shield", "tc_satyr", "tc_feint")
        MagicSchool.STORM -> listOf("tc_kraken", "tc_storm_blade", "tc_tower_shield")
        MagicSchool.MYTH -> listOf("tc_feint", "tc_tower_shield", "tc_balance_blade")
        MagicSchool.LIFE -> listOf("tc_satyr", "tc_balance_blade", "tc_tower_shield")
        MagicSchool.DEATH -> listOf("tc_vampire", "tc_feint", "tc_tower_shield")
        MagicSchool.BALANCE -> listOf("tc_balance_blade", "tc_feint", "tc_satyr")
    }

    val gearCatalog: List<GearItem> = listOf(
        // === HATS (Universal + Bazaar Spellweave + Drop Relics + School-Specific Sovereign Gear) ===
        GearItem("hat_apprentice", "Starfall Novice Cowl", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 40, accuracyBonus = 3, goldCost = 0, description = "Standard academy initiate hat.", sellValue = 0),
        GearItem("hat_bazaar_mage", "Apprentice Spellweave Cap", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 110, accuracyBonus = 4, goldCost = 240, description = "+110 HP, +4% Acc. Grants 2x Aether Spark + May-Cast Prism Blade (18%).", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_aether_spark", "item_aether_spark"), mayCastAbilities = listOf(MayCastAbility("balance_blade", 18, "Prism Attunement"))),
        GearItem("hat_bazaar_frost", "Frostguard Visor", GearSlot.HAT, MagicSchool.ICE, hpBonus = 180, powerPipBonus = 6, goldCost = 340, description = "+180 HP, +6% PP. Grants 2x Rime Bastion (-60% Ward).", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_rime_bastion", "item_rime_bastion")),
        GearItem("hat_frostguard", "Glacierpeak Bastion Helm", GearSlot.HAT, MagicSchool.ICE, hpBonus = 220, accuracyBonus = 5, goldCost = 350, description = "+220 HP, +5% Universal Acc.", rarity = GearRarity.RARE),
        GearItem("hat_gloom_hood", "Gloomweaver Shadow Hood", GearSlot.HAT, MagicSchool.DEATH, hpBonus = 190, manaBonus = 20, powerPipBonus = 8, accuracyBonus = 7, damageBonus = 12, description = "+190 HP, +20 Mana, +8% PP, +7% Acc, +12% All Dmg. Grants Shadow Siphon + May-Cast Dusk Blade (20%).", isDropOnly = true, rarity = GearRarity.EPIC, dropSourceHint = "Drops from Gloom Pixie & Blighted Husk", grantedSpellIds = listOf("item_soul_sip"), mayCastAbilities = listOf(MayCastAbility("death_blade", 20, "Dusk Blessing")), sellValue = 280),
        GearItem("hat_archmage", "Astral Sovereign Crown", GearSlot.HAT, MagicSchool.STORM, hpBonus = 140, powerPipBonus = 10, accuracyBonus = 6, damageBonus = 10, goldCost = 450, description = "+140 HP, +10% PP, +6% Acc, +10% All Dmg.", rarity = GearRarity.RARE),
        GearItem("hat_emberforge", "Pyresteel Warhelm", GearSlot.HAT, MagicSchool.FIRE, hpBonus = 280, powerPipBonus = 12, accuracyBonus = 8, damageBonus = 16, goldCost = 780, description = "+280 HP, +12% PP, +8% Acc, +16% All Dmg. Grants Cinder Lash.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_ember_lash")),
        GearItem("hat_boreal", "Boreal Diamond Coronet", GearSlot.HAT, MagicSchool.ICE, hpBonus = 360, manaBonus = 40, powerPipBonus = 14, accuracyBonus = 10, damageBonus = 14, goldCost = 980, description = "+360 HP, +40 Mana, +14% PP, +10% Acc, +14% All Dmg. Grants Rime Bastion + Will-Cast Aegis Ward.", rarity = GearRarity.EPIC, grantedSpellIds = listOf("item_rime_bastion"), willCastAbilities = listOf(WillCastAbility("tower_shield", 3, "Glacier Barrier"))),
        GearItem("hat_celestial", "Astral Eclipse Diadem", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 420, manaBonus = 60, powerPipBonus = 20, accuracyBonus = 14, damageBonus = 22, goldCost = 1450, description = "+420 HP, +60 Mana, +20% PP, +14% Acc, +22% All Dmg.", rarity = GearRarity.EPIC),
        GearItem("hat_boreal_crown", "Archon's Permafrost Crown", GearSlot.HAT, MagicSchool.ICE, hpBonus = 480, manaBonus = 75, powerPipBonus = 23, accuracyBonus = 16, damageBonus = 26, description = "+480 HP, +75 Mana, +23% PP, +16% Acc, +26% All Dmg. Permafrost Aegis + May-Cast Ward & Will-Cast Bastion.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Boreal Archon & Rime Stalker", grantedSpellIds = listOf("item_boreal_aegis"), mayCastAbilities = listOf(MayCastAbility("tower_shield", 22, "Rime Bulwark")), willCastAbilities = listOf(WillCastAbility("glacial_fortress", 4, "Boreal Bastion")), sellValue = 650),
        GearItem("hat_wyrmcrest", "Eclipse Wyrmcrest Helm", GearSlot.HAT, MagicSchool.DEATH, hpBonus = 560, manaBonus = 90, powerPipBonus = 26, accuracyBonus = 18, damageBonus = 28, description = "+560 HP, +90 Mana, +26% PP, +18% Acc, +28% All Dmg. Eclipse Reap + May-Cast Dusk Blade & Will-Cast Hex Gambit.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm", grantedSpellIds = listOf("item_eclipse_reap"), mayCastAbilities = listOf(MayCastAbility("death_blade", 22, "Wyrm Fang")), willCastAbilities = listOf(WillCastAbility("feint", 4, "Wyrm Hex")), sellValue = 820),
        GearItem("hat_relic_helios", "Helios Sunfire Crown", GearSlot.HAT, MagicSchool.FIRE, hpBonus = 580, manaBonus = 80, powerPipBonus = 26, accuracyBonus = 18, damageBonus = 44, description = "DROP RELIC: +44% FIRE Dmg, +580 HP. Grants Helios Nova, May-Cast Blaze Chant & Will-Cast Solar Phoenix.", isDropOnly = true, rarity = GearRarity.MYTHIC, isSchoolExclusive = true, dropSourceHint = "Drops from Obsidian Colossus & Comet Colossus", grantedSpellIds = listOf("item_helios_nova", "item_zenith_sharpen"), mayCastAbilities = listOf(MayCastAbility("ignite_aura", 24, "Sunfire Aura")), willCastAbilities = listOf(WillCastAbility("sunbird", 3, "Solar Flare")), sellValue = 980),
        GearItem("hat_relic_chronos", "Chronos Gearwork Crest", GearSlot.HAT, MagicSchool.MYTH, hpBonus = 590, manaBonus = 80, powerPipBonus = 26, accuracyBonus = 19, damageBonus = 42, description = "DROP RELIC: +42% MYTH Dmg, +590 HP. Grants Chronos Shatter, May-Cast Fable Blade & Will-Cast Titan.", isDropOnly = true, rarity = GearRarity.MYTHIC, isSchoolExclusive = true, dropSourceHint = "Drops from Clockwork Overlord & Brass Automaton", grantedSpellIds = listOf("item_chronos_strike", "item_zenith_sharpen"), mayCastAbilities = listOf(MayCastAbility("myth_blade", 24, "Clockwork Fable")), willCastAbilities = listOf(WillCastAbility("cyclops", 3, "Chronos Hammer")), sellValue = 990),

        // School-Specific Hats (Stronger School Damage than ANY Universal Hat — Drop-Only Sovereign Gear!)
        GearItem("hat_spec_fire", "Helios Pyromancer Crest", GearSlot.HAT, MagicSchool.FIRE, hpBonus = 510, manaBonus = 70, powerPipBonus = 24, accuracyBonus = 18, damageBonus = 42, description = "SOVEREIGN DROP: +42% FIRE Dmg (beats universal!), +510 HP, +24% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Eclipse Weaver & Comet Colossus", sellValue = 980),
        GearItem("hat_spec_ice", "Permafrost Warden Helm", GearSlot.HAT, MagicSchool.ICE, hpBonus = 720, manaBonus = 75, powerPipBonus = 22, accuracyBonus = 16, damageBonus = 36, description = "SOVEREIGN DROP: +36% ICE Dmg, +720 HP, +22% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Boreal Archon & Glacier Wisp", sellValue = 980),
        GearItem("hat_spec_storm", "Leviathan Tempest Helm", GearSlot.HAT, MagicSchool.STORM, hpBonus = 420, manaBonus = 80, powerPipBonus = 26, accuracyBonus = 22, damageBonus = 46, description = "SOVEREIGN DROP: +46% STORM Dmg, +420 HP, +22% Acc, +26% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Tempest Sea Serpent & Storm Leviathan", sellValue = 1020),
        GearItem("hat_spec_myth", "Gorgon Sovereign Circlet", GearSlot.HAT, MagicSchool.MYTH, hpBonus = 540, manaBonus = 70, powerPipBonus = 24, accuracyBonus = 18, damageBonus = 40, description = "SOVEREIGN DROP: +40% MYTH Dmg, +540 HP, +24% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Brass Automaton & Clockwork Overlord", sellValue = 980),
        GearItem("hat_spec_life", "Emerald Canopy Crown", GearSlot.HAT, MagicSchool.LIFE, hpBonus = 640, manaBonus = 85, powerPipBonus = 24, accuracyBonus = 16, damageBonus = 38, description = "SOVEREIGN DROP: +38% LIFE Dmg, +640 HP, +24% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Thorny Dryad & Elder Mossback", sellValue = 980),
        GearItem("hat_spec_death", "Dread Lich Bone Crown", GearSlot.HAT, MagicSchool.DEATH, hpBonus = 580, manaBonus = 80, powerPipBonus = 25, accuracyBonus = 18, damageBonus = 41, description = "SOVEREIGN DROP: +41% DEATH Dmg, +580 HP, +25% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Marsh Banshee & Dread Lich", sellValue = 990),
        GearItem("hat_spec_balance", "Sunswept Pharaoh Headdress", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 600, manaBonus = 85, powerPipBonus = 25, accuracyBonus = 18, damageBonus = 39, description = "SOVEREIGN DROP: +39% BALANCE Dmg, +600 HP, +25% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Dune Sphinx & Sunscarab Lord", sellValue = 990),

        // === ROBES ===
        GearItem("robe_apprentice", "Astral Initiate Mantle", GearSlot.ROBE, MagicSchool.BALANCE, hpBonus = 60, manaBonus = 15, goldCost = 0, description = "Woven arcane school tunic.", sellValue = 0),
        GearItem("robe_bazaar_ember", "Cinderweave Vest", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 190, damageBonus = 10, goldCost = 380, description = "+190 HP, +10% All Dmg. Grants Cinder Lash & Fable Charm.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_ember_lash", "item_fable_ward")),
        GearItem("robe_bazaar_verdant", "Sylvan Initiate Cloak", GearSlot.ROBE, MagicSchool.LIFE, hpBonus = 220, manaBonus = 25, accuracyBonus = 6, goldCost = 410, description = "+220 HP, +25 Mana, +6% Acc. Grants 2x Meadow Mending + May-Cast Dewdrop (20%).", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_dew_mending", "item_dew_mending"), mayCastAbilities = listOf(MayCastAbility("sprite", 20, "Meadow Dew"))),
        GearItem("robe_sunfire", "Cinderforge Flame Tunic", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 175, accuracyBonus = 8, damageBonus = 12, goldCost = 420, description = "+175 HP, +8% Acc, +12% All Dmg.", rarity = GearRarity.RARE),
        GearItem("robe_duelist", "Morvath's Dusk Vestment", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 210, powerPipBonus = 12, damageBonus = 15, goldCost = 600, description = "+210 HP, +12% PP, +15% All Dmg. Grants Shadow Siphon.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_soul_sip")),
        GearItem("robe_emberforge", "Volcanic Ashplate Coat", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 320, manaBonus = 30, powerPipBonus = 14, damageBonus = 18, goldCost = 880, description = "+320 HP, +30 Mana, +14% PP, +18% All Dmg.", rarity = GearRarity.RARE),
        GearItem("robe_obsidian_plate", "Obsidian Colossus Mantle", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 410, manaBonus = 50, powerPipBonus = 18, accuracyBonus = 10, damageBonus = 22, description = "+410 HP, +50 Mana, +18% PP, +22% All Dmg. Helios Nova, May-Cast Pyre Blade & Will-Cast Ember Sprite.", isDropOnly = true, rarity = GearRarity.EPIC, dropSourceHint = "Drops from Obsidian Colossus & Cinder Hound", grantedSpellIds = listOf("item_helios_nova"), mayCastAbilities = listOf(MayCastAbility("fire_blade", 20, "Forge Ember")), willCastAbilities = listOf(WillCastAbility("fire_elf", 3, "Obsidian Burn")), sellValue = 420),
        GearItem("robe_glacier", "Glacierborn Aegis Mail", GearSlot.ROBE, MagicSchool.ICE, hpBonus = 450, manaBonus = 45, powerPipBonus = 16, accuracyBonus = 10, damageBonus = 16, goldCost = 1100, description = "+450 HP, +45 Mana, +16% PP, +10% Acc, +16% All Dmg.", rarity = GearRarity.EPIC),
        GearItem("robe_celestial", "Starweaver Astral Regalia", GearSlot.ROBE, MagicSchool.MYTH, hpBonus = 520, manaBonus = 70, powerPipBonus = 22, accuracyBonus = 12, damageBonus = 25, goldCost = 1650, description = "+520 HP, +70 Mana, +22% PP, +12% Acc, +25% All Dmg.", rarity = GearRarity.EPIC),
        GearItem("robe_eclipse_shroud", "Wyrmscale Eclipse Shroud", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 650, manaBonus = 90, powerPipBonus = 26, accuracyBonus = 16, damageBonus = 28, description = "+650 HP, +90 Mana, +26% PP, +16% Acc, +28% All Dmg. Grants Eclipse Reap.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm & Starforged Sentinel", grantedSpellIds = listOf("item_eclipse_reap"), sellValue = 860),
        GearItem("robe_aether_vestment", "Aether Zenith Cosmic Coat", GearSlot.ROBE, MagicSchool.BALANCE, hpBonus = 720, manaBonus = 100, powerPipBonus = 28, accuracyBonus = 18, damageBonus = 29, description = "+720 HP, +100 Mana, +28% PP, +29% All Dmg. Astral Cataclysm, May-Cast Bladestorm & Will-Cast Zenith Aura.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Celestial Titan & Astral Archon", grantedSpellIds = listOf("item_astral_cataclysm"), mayCastAbilities = listOf(MayCastAbility("bladestorm", 24, "Cosmic Radiance")), willCastAbilities = listOf(WillCastAbility("item_zenith_sharpen", 4, "Zenith Will")), sellValue = 1100),
        GearItem("robe_relic_glacier", "Permafrost Archon Plate", GearSlot.ROBE, MagicSchool.ICE, hpBonus = 860, manaBonus = 95, powerPipBonus = 26, accuracyBonus = 17, damageBonus = 34, description = "DROP RELIC: +860 HP, +34% All Dmg. Grants 2x Permafrost Aegis + May-Cast Aegis Ward (24%).", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Boreal Archon & Astral Archon", grantedSpellIds = listOf("item_boreal_aegis", "item_boreal_aegis"), mayCastAbilities = listOf(MayCastAbility("tower_shield", 24, "Glacial Ward")), sellValue = 980),
        GearItem("robe_relic_lich", "Crypt Sovereign Vestment", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 760, manaBonus = 100, powerPipBonus = 27, accuracyBonus = 18, damageBonus = 45, description = "DROP RELIC: +45% DEATH Dmg, +760 HP. Grants 2x Eclipse Reap + May-Cast Graveclaw (20%).", isDropOnly = true, rarity = GearRarity.MYTHIC, isSchoolExclusive = true, dropSourceHint = "Drops from Dread Lich & Marsh Banshee", grantedSpellIds = listOf("item_eclipse_reap", "item_eclipse_reap"), mayCastAbilities = listOf(MayCastAbility("ghoul", 20, "Grave Siphon")), sellValue = 1040),

        // School-Specific Robes (Drop-Only Sovereign Gear!)
        GearItem("robe_spec_fire", "Efreet Magma Vestment", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 680, manaBonus = 90, powerPipBonus = 24, accuracyBonus = 16, damageBonus = 44, description = "SOVEREIGN DROP: +44% FIRE Dmg, +680 HP, +24% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Eclipse Weaver & Comet Colossus", sellValue = 1080),
        GearItem("robe_spec_ice", "Frostvault Boreal Armor", GearSlot.ROBE, MagicSchool.ICE, hpBonus = 920, manaBonus = 90, powerPipBonus = 22, accuracyBonus = 15, damageBonus = 38, description = "SOVEREIGN DROP: +38% ICE Dmg, +920 HP, +22% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Astral Archon & Boreal Archon", sellValue = 1080),
        GearItem("robe_spec_storm", "Stormcrest Raijin Coat", GearSlot.ROBE, MagicSchool.STORM, hpBonus = 580, manaBonus = 95, powerPipBonus = 26, accuracyBonus = 22, damageBonus = 48, description = "SOVEREIGN DROP: +48% STORM Dmg, +580 HP, +22% Acc.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Storm Leviathan & Reef Krakeling", sellValue = 1120),
        GearItem("robe_spec_myth", "Gearwork Conjurer Plate", GearSlot.ROBE, MagicSchool.MYTH, hpBonus = 700, manaBonus = 90, powerPipBonus = 25, accuracyBonus = 17, damageBonus = 42, description = "SOVEREIGN DROP: +42% MYTH Dmg, +700 HP, +25% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Steam Sentinel & Clockwork Overlord", sellValue = 1080),
        GearItem("robe_spec_life", "Druidlord Canopy Mantle", GearSlot.ROBE, MagicSchool.LIFE, hpBonus = 820, manaBonus = 110, powerPipBonus = 24, accuracyBonus = 16, damageBonus = 40, description = "SOVEREIGN DROP: +40% LIFE Dmg, +820 HP, +24% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Elder Mossback & Canopy Stalker", sellValue = 1080),
        GearItem("robe_spec_death", "Gloommarsh Lich Shroud", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 740, manaBonus = 95, powerPipBonus = 26, accuracyBonus = 18, damageBonus = 43, description = "SOVEREIGN DROP: +43% DEATH Dmg, +740 HP, +26% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Dread Lich & Bog Reaper", sellValue = 1100),
        GearItem("robe_spec_balance", "Dune Sorcerer Regalia", GearSlot.ROBE, MagicSchool.BALANCE, hpBonus = 780, manaBonus = 100, powerPipBonus = 26, accuracyBonus = 18, damageBonus = 41, description = "SOVEREIGN DROP: +41% BALANCE Dmg, +780 HP, +26% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Sunscarab Lord & Sandstone Golem", sellValue = 1100),

        // === WANDS ===
        GearItem("wand_ember", "Apprentice Spark Staff", GearSlot.WAND, MagicSchool.FIRE, manaBonus = 10, powerPipBonus = 5, goldCost = 0, description = "Grants +5% Power Pip chance.", sellValue = 0),
        GearItem("wand_bazaar_storm", "Tempest Spark Rod", GearSlot.WAND, MagicSchool.STORM, manaBonus = 20, powerPipBonus = 10, damageBonus = 10, goldCost = 360, description = "+20 Mana, +10% PP, +10% All Dmg. Grants Arcane Jolt & Aether Spark.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_arc_jolt", "item_aether_spark")),
        GearItem("wand_jade", "Jade Blossom Rod", GearSlot.WAND, MagicSchool.LIFE, hpBonus = 90, accuracyBonus = 10, powerPipBonus = 10, goldCost = 400, description = "+90 HP, +10% Acc, +10% PP. Grants Meadow Mending + May-Cast Dewdrop (18%).", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_dew_mending"), mayCastAbilities = listOf(MayCastAbility("sprite", 18, "Jade Mend"))),
        GearItem("wand_skyiron", "Aetherforged Spear", GearSlot.WAND, MagicSchool.MYTH, hpBonus = 50, powerPipBonus = 15, damageBonus = 15, goldCost = 520, description = "+50 HP, +15% PP, +15% All Dmg. Grants Fable Charm.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_fable_ward")),
        GearItem("wand_tidecaller", "Tidecaller's Storm Trident", GearSlot.WAND, MagicSchool.STORM, hpBonus = 150, manaBonus = 35, powerPipBonus = 18, accuracyBonus = 12, damageBonus = 20, description = "+150 HP, +35 Mana, +18% PP, +20% All Dmg. Abyssal Surge, May-Cast Tempest Blade & Will-Cast Spark Wing.", isDropOnly = true, rarity = GearRarity.EPIC, dropSourceHint = "Drops from Abyssal Tidecaller", grantedSpellIds = listOf("item_abyssal_surge"), mayCastAbilities = listOf(MayCastAbility("storm_blade", 22, "Tide Surge")), willCastAbilities = listOf(WillCastAbility("lightning_bats", 3, "Trident Bolt")), sellValue = 360),
        GearItem("wand_obsidian", "Obsidian Ember Scepter", GearSlot.WAND, MagicSchool.FIRE, hpBonus = 110, manaBonus = 30, powerPipBonus = 18, accuracyBonus = 8, damageBonus = 20, goldCost = 820, description = "+110 HP, +30 Mana, +18% PP, +8% Acc, +20% All Dmg.", rarity = GearRarity.EPIC),
        GearItem("wand_frost", "Glacierheart Crystal Rod", GearSlot.WAND, MagicSchool.ICE, hpBonus = 160, manaBonus = 40, powerPipBonus = 20, accuracyBonus = 12, damageBonus = 18, goldCost = 1050, description = "+160 HP, +40 Mana, +20% PP, +12% Acc, +18% All Dmg.", rarity = GearRarity.EPIC),
        GearItem("wand_eclipse", "Celestial Void Staff", GearSlot.WAND, MagicSchool.DEATH, hpBonus = 200, manaBonus = 60, powerPipBonus = 25, accuracyBonus = 15, damageBonus = 25, goldCost = 1580, description = "+200 HP, +60 Mana, +25% PP, +15% Acc, +25% All Dmg.", rarity = GearRarity.EPIC),
        GearItem("wand_starforged", "Starforged Astrolabe Rod", GearSlot.WAND, MagicSchool.BALANCE, hpBonus = 250, manaBonus = 70, powerPipBonus = 27, accuracyBonus = 16, damageBonus = 27, description = "+250 HP, +70 Mana, +27% PP, +27% All Dmg. Zenith Aura, May-Cast Prism Blade & Will-Cast Dune Tempest.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Starforged Sentinel", grantedSpellIds = listOf("item_zenith_sharpen"), mayCastAbilities = listOf(MayCastAbility("balance_blade", 22, "Astral Echo")), willCastAbilities = listOf(WillCastAbility("sandstorm", 4, "Starfall Strike")), sellValue = 750),
        GearItem("wand_astral_eclipse", "Eclipse Wyrmfang Staff", GearSlot.WAND, MagicSchool.STORM, hpBonus = 290, manaBonus = 85, powerPipBonus = 30, accuracyBonus = 18, damageBonus = 28, description = "+290 HP, +85 Mana, +30% PP, +18% Acc, +28% All Dmg. Grants Abyssal Surge.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm", grantedSpellIds = listOf("item_abyssal_surge"), sellValue = 900),
        GearItem("wand_aether_scepter", "Titan's Zenith Scepter", GearSlot.WAND, MagicSchool.MYTH, hpBonus = 340, manaBonus = 95, powerPipBonus = 32, accuracyBonus = 20, damageBonus = 30, description = "+340 HP, +95 Mana, +32% PP, +20% Acc, +30% All Dmg. Grants Chronos Shatter.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Celestial Titan", grantedSpellIds = listOf("item_chronos_strike"), sellValue = 1150),
        GearItem("wand_relic_tempest", "Maelstrom Sovereign Lance", GearSlot.WAND, MagicSchool.STORM, hpBonus = 280, manaBonus = 85, powerPipBonus = 30, accuracyBonus = 22, damageBonus = 44, description = "DROP RELIC: +44% STORM Dmg, +280 HP. Grants 2x Abyssal Surge, May-Cast Stormsurge & Will-Cast Riptide.", isDropOnly = true, rarity = GearRarity.MYTHIC, isSchoolExclusive = true, dropSourceHint = "Drops from Storm Leviathan & Tempest Sea Serpent", grantedSpellIds = listOf("item_abyssal_surge", "item_abyssal_surge"), mayCastAbilities = listOf(MayCastAbility("galvanic_charm", 24, "Maelstrom Charge")), willCastAbilities = listOf(WillCastAbility("storm_shark", 3, "Tempest Lance")), sellValue = 1080),
        GearItem("wand_relic_zenith", "Celestial Zenith Astrolabe", GearSlot.WAND, MagicSchool.BALANCE, hpBonus = 360, manaBonus = 100, powerPipBonus = 32, accuracyBonus = 20, damageBonus = 34, description = "DROP RELIC: +360 HP, +34% All Dmg. Astral Cataclysm, May-Cast Bladestorm & Will-Cast Aether Spark.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Celestial Titan & Sunscarab Lord", grantedSpellIds = listOf("item_astral_cataclysm", "item_zenith_sharpen"), mayCastAbilities = listOf(MayCastAbility("bladestorm", 24, "Zenith Radiance")), willCastAbilities = listOf(WillCastAbility("item_aether_spark", 2, "Astrolabe Spark")), sellValue = 1220),

        // School-Specific Wands
        GearItem("wand_spec_fire", "Sun-Serpent Pyre Blade", GearSlot.WAND, MagicSchool.FIRE, hpBonus = 260, manaBonus = 75, powerPipBonus = 28, accuracyBonus = 16, damageBonus = 38, description = "SCHOOL GEAR: +38% FIRE Dmg, +260 HP, +28% PP. Grants Helios Nova.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Clockwork Overlord & Comet Colossus", grantedSpellIds = listOf("item_helios_nova"), sellValue = 980),
        GearItem("wand_spec_ice", "Permafrost Sovereign Mace", GearSlot.WAND, MagicSchool.ICE, hpBonus = 360, manaBonus = 80, powerPipBonus = 26, accuracyBonus = 16, damageBonus = 34, description = "SOVEREIGN DROP: +34% ICE Dmg, +360 HP, +26% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Boreal Archon & Astral Archon", sellValue = 1020),
        GearItem("wand_spec_storm", "Leviathan Sky-Lance", GearSlot.WAND, MagicSchool.STORM, hpBonus = 220, manaBonus = 80, powerPipBonus = 30, accuracyBonus = 22, damageBonus = 42, description = "SCHOOL GEAR: +42% STORM Dmg, +220 HP, +22% Acc. Grants Abyssal Surge.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Storm Leviathan", grantedSpellIds = listOf("item_abyssal_surge"), sellValue = 1050),
        GearItem("wand_spec_myth", "Gearwork Chronos Hammer", GearSlot.WAND, MagicSchool.MYTH, hpBonus = 280, manaBonus = 75, powerPipBonus = 28, accuracyBonus = 18, damageBonus = 37, description = "SCHOOL GEAR: +37% MYTH Dmg, +280 HP, +28% PP. Grants Chronos Shatter.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Clockwork Overlord", grantedSpellIds = listOf("item_chronos_strike"), sellValue = 980),
        GearItem("wand_spec_life", "Verdant Elderbranch Staff", GearSlot.WAND, MagicSchool.LIFE, hpBonus = 340, manaBonus = 95, powerPipBonus = 28, accuracyBonus = 16, damageBonus = 36, description = "SOVEREIGN DROP: +36% LIFE Dmg, +340 HP, +28% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Elder Mossback & Canopy Stalker", sellValue = 1000),
        GearItem("wand_spec_death", "Dread Lich Scythe", GearSlot.WAND, MagicSchool.DEATH, hpBonus = 300, manaBonus = 85, powerPipBonus = 30, accuracyBonus = 18, damageBonus = 39, description = "SCHOOL GEAR: +39% DEATH Dmg, +300 HP, +30% PP. Grants Eclipse Reap.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Dread Lich", grantedSpellIds = listOf("item_eclipse_reap"), sellValue = 1020),
        GearItem("wand_spec_balance", "Sunswept Khopesh Staff", GearSlot.WAND, MagicSchool.BALANCE, hpBonus = 320, manaBonus = 90, powerPipBonus = 30, accuracyBonus = 18, damageBonus = 37, description = "SOVEREIGN DROP: +37% BALANCE Dmg, +320 HP, +30% PP.", isDropOnly = true, rarity = GearRarity.SOVEREIGN, isSchoolExclusive = true, dropSourceHint = "Drops from Sunscarab Lord & Sandstone Golem", sellValue = 1000),

        // === PETS (Include Pet-Cast May-Cast & Will-Cast Spells!) ===
        GearItem("pet_imp", "Emberling Familiar", GearSlot.PET, MagicSchool.FIRE, hpBonus = 30, accuracyBonus = 3, goldCost = 0, description = "Loyal academy familiar. May-Cast Cinder Lynx (16%) & Will-Cast Pyre Blade.", mayCastAbilities = listOf(MayCastAbility("fire_cat", 16, "Emberling Pounce")), willCastAbilities = listOf(WillCastAbility("fire_blade", 3, "Cinder Cheer")), sellValue = 0),
        GearItem("pet_bazaar_shade", "Shadow Imp Familiar", GearSlot.PET, MagicSchool.DEATH, hpBonus = 110, accuracyBonus = 6, damageBonus = 10, goldCost = 420, description = "+110 HP, +6% Acc, +10% All Dmg. May-Cast Graveclaw (20%) & Will-Cast Dusk Blade.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_soul_sip", "item_rime_bastion"), mayCastAbilities = listOf(MayCastAbility("ghoul", 20, "Shade Leech")), willCastAbilities = listOf(WillCastAbility("death_blade", 3, "Dusk Howl"))),
        GearItem("pet_fennec", "Starlight Fox", GearSlot.PET, MagicSchool.STORM, hpBonus = 70, accuracyBonus = 8, damageBonus = 12, goldCost = 460, description = "+70 HP, +8% Acc, +12% All Dmg. May-Cast Tempest Blade (22%) & Will-Cast Volt Serpent.", rarity = GearRarity.RARE, mayCastAbilities = listOf(MayCastAbility("storm_blade", 22, "Starlight Surge")), willCastAbilities = listOf(WillCastAbility("thunder_snake", 2, "Fox Volt"))),
        GearItem("pet_enchanted", "Clockwork Armament", GearSlot.PET, MagicSchool.BALANCE, hpBonus = 90, powerPipBonus = 10, damageBonus = 8, goldCost = 480, description = "+90 HP, +10% PP, +8% All Dmg. May-Cast Prism Blade (22%) & Will-Cast Enfeeble.", rarity = GearRarity.RARE, grantedSpellIds = listOf("item_fable_ward"), mayCastAbilities = listOf(MayCastAbility("balance_blade", 22, "Gearwork Charm")), willCastAbilities = listOf(WillCastAbility("weakness", 2, "Pendulum Hex"))),
        GearItem("pet_phoenix", "Sunburst Phoenix Chick", GearSlot.PET, MagicSchool.FIRE, hpBonus = 140, powerPipBonus = 12, accuracyBonus = 10, damageBonus = 16, goldCost = 850, description = "+140 HP, +12% PP, +16% All Dmg. May-Cast Dewdrop (22%) & Will-Cast Solar Phoenix.", rarity = GearRarity.EPIC, grantedSpellIds = listOf("item_ember_lash"), mayCastAbilities = listOf(MayCastAbility("sprite", 22, "Phoenix Tears")), willCastAbilities = listOf(WillCastAbility("sunbird", 3, "Solar Dive"))),
        GearItem("pet_yeti", "Frostpaw Cub", GearSlot.PET, MagicSchool.ICE, hpBonus = 210, manaBonus = 35, powerPipBonus = 14, accuracyBonus = 10, damageBonus = 14, goldCost = 1020, description = "+210 HP, +35 Mana, +14% PP, +14% All Dmg. May-Cast Aegis Ward (24%) & Will-Cast Frost Golem.", rarity = GearRarity.EPIC, mayCastAbilities = listOf(MayCastAbility("tower_shield", 24, "Frostpaw Ward")), willCastAbilities = listOf(WillCastAbility("evil_snowman", 3, "Snowball Slam"))),
        GearItem("pet_wyrm", "Astral Star-Wyrm", GearSlot.PET, MagicSchool.DEATH, hpBonus = 240, manaBonus = 50, powerPipBonus = 18, accuracyBonus = 12, damageBonus = 20, goldCost = 1500, description = "+240 HP, +50 Mana, +18% PP, +20% All Dmg. May-Cast Shadow Siphon (22%) & Will-Cast Hex Gambit.", rarity = GearRarity.EPIC, mayCastAbilities = listOf(MayCastAbility("item_soul_sip", 22, "Star-Wyrm Drain")), willCastAbilities = listOf(WillCastAbility("feint", 4, "Wyrm Curse"))),
        GearItem("pet_frost_spirit", "Boreal Ice Sprite", GearSlot.PET, MagicSchool.ICE, hpBonus = 270, manaBonus = 60, powerPipBonus = 20, accuracyBonus = 14, damageBonus = 23, description = "+270 HP, +60 Mana, +23% All Dmg. May-Cast Aegis Ward (26%) & Will-Cast Hailstorm.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Boreal Archon & Rime Stalker", grantedSpellIds = listOf("item_boreal_aegis"), mayCastAbilities = listOf(MayCastAbility("tower_shield", 26, "Boreal Freeze")), willCastAbilities = listOf(WillCastAbility("blizzard", 4, "Glacier Breath")), sellValue = 620),
        GearItem("pet_star_dragon", "Celestial Mini-Wyrm", GearSlot.PET, MagicSchool.MYTH, hpBonus = 320, manaBonus = 80, powerPipBonus = 24, accuracyBonus = 16, damageBonus = 26, description = "+320 HP, +80 Mana, +26% All Dmg. May-Cast Legend Blade (24%) & Will-Cast Titan Toad.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm", grantedSpellIds = listOf("item_chronos_strike"), mayCastAbilities = listOf(MayCastAbility("colossus_pact", 24, "Star-Dragon Roar")), willCastAbilities = listOf(WillCastAbility("humongofrog", 4, "Celestial Quake")), sellValue = 780),
        GearItem("pet_brass_owl", "Chrono Brass Owl", GearSlot.PET, MagicSchool.MYTH, hpBonus = 340, manaBonus = 85, powerPipBonus = 25, accuracyBonus = 16, damageBonus = 28, description = "+340 HP, +85 Mana, +28% All Dmg. May-Cast Zenith Aura (25%) & Will-Cast One-Eyed Titan.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Clockwork Overlord & Celestial Titan", grantedSpellIds = listOf("item_zenith_sharpen"), mayCastAbilities = listOf(MayCastAbility("item_zenith_sharpen", 25, "Brass Foresight")), willCastAbilities = listOf(WillCastAbility("cyclops", 3, "Chrono Talon")), sellValue = 920),
        GearItem("pet_relic_sylvan", "Emerald Dryad Sprout", GearSlot.PET, MagicSchool.LIFE, hpBonus = 310, manaBonus = 80, powerPipBonus = 24, accuracyBonus = 16, damageBonus = 26, description = "DROP RELIC: +310 HP, +26% All Dmg. May-Cast Meadow Mending (28%) & Will-Cast Sylvan Blessing.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Elder Mossback & Thorny Dryad", grantedSpellIds = listOf("item_emerald_revival", "item_zenith_sharpen"), mayCastAbilities = listOf(MayCastAbility("item_dew_mending", 28, "Dryad Bloom")), willCastAbilities = listOf(WillCastAbility("satyr", 4, "Grove Blessing")), sellValue = 890),

        // === CROSS-TRAINING SCHOOL MASTERY PINS (Attachable to Gear!) ===
        GearItem("pin_none", "Unattuned Gear Socket", GearSlot.PIN, MagicSchool.BALANCE, goldCost = 0, description = "No cross-school Mastery Pin attached.", sellValue = 0),
        GearItem("pin_mastery_fire", "Pyre Mastery Pin", GearSlot.PIN, MagicSchool.FIRE, hpBonus = 60, damageBonus = 18, goldCost = 650, description = "Grants Power Pip Mastery + gear boost for FIRE spells!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.FIRE),
        GearItem("pin_mastery_ice", "Glacier Mastery Pin", GearSlot.PIN, MagicSchool.ICE, hpBonus = 90, damageBonus = 16, goldCost = 650, description = "Grants Power Pip Mastery + gear boost for ICE spells!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.ICE),
        GearItem("pin_mastery_storm", "Tempest Mastery Pin", GearSlot.PIN, MagicSchool.STORM, hpBonus = 50, damageBonus = 20, goldCost = 680, description = "Grants Power Pip Mastery + gear boost for STORM spells!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.STORM),
        GearItem("pin_mastery_myth", "Conjurer Mastery Pin", GearSlot.PIN, MagicSchool.MYTH, hpBonus = 65, damageBonus = 18, goldCost = 650, description = "Grants Power Pip Mastery + gear boost for MYTH spells!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.MYTH),
        GearItem("pin_mastery_life", "Theurgist Mastery Pin", GearSlot.PIN, MagicSchool.LIFE, hpBonus = 80, damageBonus = 17, goldCost = 650, description = "Grants Power Pip Mastery + gear boost for LIFE healing & spells!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.LIFE),
        GearItem("pin_mastery_death", "Necromancer Mastery Pin", GearSlot.PIN, MagicSchool.DEATH, hpBonus = 70, damageBonus = 19, goldCost = 680, description = "Grants Power Pip Mastery + gear boost for DEATH drains!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.DEATH),
        GearItem("pin_mastery_balance", "Sorcerer Mastery Pin", GearSlot.PIN, MagicSchool.BALANCE, hpBonus = 75, damageBonus = 18, goldCost = 650, description = "Grants Power Pip Mastery + gear boost for BALANCE spells!", rarity = GearRarity.EPIC, masterySchool = MagicSchool.BALANCE),

        // === GAUNTLET & CRAFTED SOVEREIGN PINS ===
        GearItem("pin_sovereign_fire", "Sovereign Pyre Pin", GearSlot.PIN, MagicSchool.FIRE, hpBonus = 120, accuracyBonus = 8, powerPipBonus = 10, damageBonus = 30, description = "SOVEREIGN RELIC: +120 HP, +8% Acc, +10% PP, +30% FIRE Mastery & May-Cast Pyre Blade (24%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.FIRE, mayCastAbilities = listOf(MayCastAbility("fire_blade", 24, "Sovereign Pyre")), sellValue = 680),
        GearItem("pin_sovereign_ice", "Sovereign Boreal Pin", GearSlot.PIN, MagicSchool.ICE, hpBonus = 175, accuracyBonus = 8, powerPipBonus = 10, damageBonus = 26, description = "SOVEREIGN RELIC: +175 HP, +8% Acc, +10% PP, +26% ICE Mastery & May-Cast Aegis Ward (26%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.ICE, mayCastAbilities = listOf(MayCastAbility("tower_shield", 26, "Sovereign Ward")), sellValue = 680),
        GearItem("pin_sovereign_storm", "Sovereign Tempest Pin", GearSlot.PIN, MagicSchool.STORM, hpBonus = 105, accuracyBonus = 12, powerPipBonus = 12, damageBonus = 34, description = "SOVEREIGN RELIC: +105 HP, +12% Acc, +12% PP, +34% STORM Mastery & May-Cast Tempest Blade (24%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.STORM, mayCastAbilities = listOf(MayCastAbility("storm_blade", 24, "Sovereign Bolt")), sellValue = 710),
        GearItem("pin_sovereign_myth", "Sovereign Conjurer Pin", GearSlot.PIN, MagicSchool.MYTH, hpBonus = 130, accuracyBonus = 9, powerPipBonus = 11, damageBonus = 29, description = "SOVEREIGN RELIC: +130 HP, +9% Acc, +11% PP, +29% MYTH Mastery & May-Cast Legend Blade (24%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.MYTH, mayCastAbilities = listOf(MayCastAbility("colossus_pact", 24, "Sovereign Conjure")), sellValue = 680),
        GearItem("pin_sovereign_life", "Sovereign Elder Pin", GearSlot.PIN, MagicSchool.LIFE, hpBonus = 160, accuracyBonus = 9, powerPipBonus = 11, damageBonus = 27, description = "SOVEREIGN RELIC: +160 HP, +9% Acc, +11% PP, +27% LIFE Mastery & May-Cast Meadow Mending (26%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.LIFE, mayCastAbilities = listOf(MayCastAbility("item_dew_mending", 26, "Sovereign Bloom")), sellValue = 680),
        GearItem("pin_sovereign_death", "Sovereign Crypt Pin", GearSlot.PIN, MagicSchool.DEATH, hpBonus = 135, accuracyBonus = 10, powerPipBonus = 12, damageBonus = 31, description = "SOVEREIGN RELIC: +135 HP, +10% Acc, +12% PP, +31% DEATH Mastery & May-Cast Shadow Siphon (24%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.DEATH, mayCastAbilities = listOf(MayCastAbility("item_soul_sip", 24, "Sovereign Siphon")), sellValue = 700),
        GearItem("pin_sovereign_balance", "Sovereign Astral Pin", GearSlot.PIN, MagicSchool.BALANCE, hpBonus = 150, accuracyBonus = 10, powerPipBonus = 12, damageBonus = 29, description = "SOVEREIGN RELIC: +150 HP, +10% Acc, +12% PP, +29% BALANCE Mastery & May-Cast Bladestorm (26%).", isDropOnly = true, rarity = GearRarity.SOVEREIGN, dropSourceHint = "Gauntlet Reward or Sovereign Workshop", masterySchool = MagicSchool.BALANCE, mayCastAbilities = listOf(MayCastAbility("bladestorm", 26, "Sovereign Aura")), sellValue = 740)
    )

    const val MAX_TRADE_LEVEL_DIFF: Int = 5
    const val MAX_PET_AFFINITY: Int = 100
    const val PET_SNACK_GOLD_COST: Int = 40
    const val PET_SNACK_AFFINITY_GAIN: Int = 20

    data class EquippedMayCast(
        val gear: GearItem,
        val ability: MayCastAbility
    )

    data class EquippedWillCast(
        val id: String,
        val gear: GearItem,
        val ability: WillCastAbility
    )

    fun getGear(id: String): GearItem = gearCatalog.firstOrNull { it.id == id } ?: gearCatalog.first()

    fun resolveHatchSpellId(rawId: String, forWillCast: Boolean): String {
        if (rawId.isBlank()) return ""
        if (byId.containsKey(rawId)) return rawId
        val maybePet = gearCatalog.firstOrNull { it.id == rawId }
        return if (forWillCast) {
            maybePet?.willCastAbilities?.firstOrNull()?.spellId ?: ""
        } else {
            maybePet?.mayCastAbilities?.firstOrNull()?.spellId ?: ""
        }
    }

    fun grantedSpellsForGear(
        hatId: String,
        robeId: String,
        wandId: String,
        petId: String,
        pinId: String
    ): List<SpellDef> {
        val equipped = listOf(hatId, robeId, wandId, petId, pinId)
            .filter { it.isNotBlank() }
            .map { getGear(it) }
        return equipped.flatMap { gear ->
            gear.grantedSpellIds.mapNotNull { id -> byId[id] }
        }
    }

    fun mayCastsForEquipped(
        hatId: String,
        robeId: String,
        wandId: String,
        petId: String,
        pinId: String,
        hatchedTrait: HatchedPetTrait? = null
    ): List<EquippedMayCast> {
        val equipped = listOf(hatId, robeId, wandId, petId, pinId)
            .filter { it.isNotBlank() && it != "pin_none" }
            .distinct()
            .map { getGear(it) }
        val base = equipped.flatMap { gear ->
            gear.mayCastAbilities.map { ab -> EquippedMayCast(gear = gear, ability = ab) }
        }.toMutableList()
        val petGear = petId.takeIf { it.isNotBlank() }?.let { getGear(it) }
        val inheritedSpellId = hatchedTrait?.mayCastSpellId?.let { resolveHatchSpellId(it, forWillCast = false) }.orEmpty()
        if (petGear != null && inheritedSpellId.isNotBlank() && base.none { it.gear.id == petGear.id && it.ability.spellId == inheritedSpellId }) {
            val spellName = getSpell(inheritedSpellId).name
            val label = hatchedTrait?.mayCastLabel?.takeIf { it.isNotBlank() } ?: "Hatched: $spellName"
            val chance = (hatchedTrait?.mayCastChance ?: 22L).toInt().coerceIn(8, 40)
            base.add(
                EquippedMayCast(
                    gear = petGear,
                    ability = MayCastAbility(
                        spellId = inheritedSpellId,
                        chancePercent = chance,
                        label = label
                    )
                )
            )
        }
        return base
    }

    fun willCastsForEquipped(
        hatId: String,
        robeId: String,
        wandId: String,
        petId: String,
        pinId: String,
        hatchedTrait: HatchedPetTrait? = null
    ): List<EquippedWillCast> {
        val equipped = listOf(hatId, robeId, wandId, petId, pinId)
            .filter { it.isNotBlank() && it != "pin_none" }
            .distinct()
            .map { getGear(it) }
        val base = equipped.flatMap { gear ->
            gear.willCastAbilities.mapIndexed { idx, ab ->
                EquippedWillCast(
                    id = "${gear.id}:${ab.spellId}:$idx",
                    gear = gear,
                    ability = ab
                )
            }
        }.toMutableList()
        val petGear = petId.takeIf { it.isNotBlank() }?.let { getGear(it) }
        val inheritedSpellId = hatchedTrait?.willCastSpellId?.let { resolveHatchSpellId(it, forWillCast = true) }.orEmpty()
        if (petGear != null && inheritedSpellId.isNotBlank() && base.none { it.gear.id == petGear.id && it.ability.spellId == inheritedSpellId }) {
            val spellName = getSpell(inheritedSpellId).name
            val label = hatchedTrait?.willCastLabel?.takeIf { it.isNotBlank() } ?: "Hatched: $spellName"
            val cd = (hatchedTrait?.willCastCooldown ?: 3L).toInt().coerceIn(2, 6)
            base.add(
                EquippedWillCast(
                    id = "${petGear.id}:$inheritedSpellId:hatched",
                    gear = petGear,
                    ability = WillCastAbility(
                        spellId = inheritedSpellId,
                        cooldownRounds = cd,
                        label = label
                    )
                )
            )
        }
        return base
    }

    fun canTradeAtLevels(levelA: Int, levelB: Int): Boolean =
        kotlin.math.abs(levelA - levelB) <= MAX_TRADE_LEVEL_DIFF

    fun isGearTradable(gearId: String, wizard: WizardSave): Boolean {
        if (gearId.isBlank() || gearId == "pin_none") return false
        if (!wizard.ownedGearIds.contains(gearId)) return false
        if (gearId == wizard.equippedHatId ||
            gearId == wizard.equippedRobeId ||
            gearId == wizard.equippedWandId ||
            gearId == wizard.equippedPetId ||
            gearId == wizard.equippedPinId
        ) return false
        val gear = getGear(gearId)
        return !(gear.goldCost == 0 && !gear.isDropOnly)
    }

    fun tradableSpareGearFor(wizard: WizardSave): List<GearItem> =
        wizard.ownedGearIds
            .distinct()
            .filter { isGearTradable(it, wizard) }
            .map { getGear(it) }

    fun isSameSchoolPinRestricted(gear: GearItem, wizardSchool: MagicSchool): Boolean =
        gear.slot == GearSlot.PIN && gear.masterySchool == wizardSchool

    val questOnlySpellIds: Set<String> = setOf(
        // Fire
        "fire_trap", "hephaestus", "efreet",
        // Ice
        "ice_trap", "ice_wyvern", "snow_angel",
        // Storm
        "storm_trap", "kraken", "leviathan",
        // Myth
        "myth_trap", "minotaur", "medusa",
        // Life
        "life_trap", "satyr", "rebirth",
        // Death
        "death_trap", "wraith", "dr_von",
        // Balance
        "hex", "hydra", "chimera"
    )

    val castleCatalog: List<CastleItem> = listOf(
        CastleItem(
            id = "castle_dorm",
            name = "Starfall Student Dorm",
            themeSchool = MagicSchool.BALANCE,
            description = "Cozy enchanted academy suite with fireplace and oak parquet floors.",
            goldCost = 0,
            sellValue = 0,
            isDefault = true,
            rarity = GearRarity.COMMON,
            floorColor = Triple(0.32f, 0.24f, 0.18f),
            wallColor = Triple(0.45f, 0.40f, 0.56f),
            accentColor = Triple(0.95f, 0.78f, 0.30f)
        ),
        CastleItem(
            id = "castle_glade_cottage",
            name = "Silverhorn Meadow Villa",
            themeSchool = MagicSchool.LIFE,
            description = "Sunlit emerald cottage framed by glowing forest lanterns.",
            goldCost = 1200,
            sellValue = 600,
            rarity = GearRarity.RARE,
            floorColor = Triple(0.20f, 0.42f, 0.25f),
            wallColor = Triple(0.76f, 0.74f, 0.68f),
            accentColor = Triple(0.24f, 0.88f, 0.54f)
        ),
        CastleItem(
            id = "castle_pyre_keep",
            name = "Emberforge Basalt Keep",
            themeSchool = MagicSchool.FIRE,
            description = "Volcanic fortress hall warmed by molten rune braziers.",
            goldCost = 2400,
            sellValue = 1200,
            rarity = GearRarity.EPIC,
            floorColor = Triple(0.24f, 0.14f, 0.14f),
            wallColor = Triple(0.32f, 0.20f, 0.18f),
            accentColor = Triple(1.0f, 0.48f, 0.14f)
        ),
        CastleItem(
            id = "castle_frost_manor",
            name = "Permafrost Crystal Manor",
            themeSchool = MagicSchool.ICE,
            description = "Gleaming ice palace with sapphire pillars and frosted chandeliers.",
            goldCost = 3200,
            sellValue = 1600,
            rarity = GearRarity.EPIC,
            floorColor = Triple(0.55f, 0.74f, 0.88f),
            wallColor = Triple(0.78f, 0.90f, 0.98f),
            accentColor = Triple(0.32f, 0.88f, 1.0f)
        ),
        CastleItem(
            id = "castle_solar_pyramid",
            name = "Sunswept Pharaoh Estate",
            themeSchool = MagicSchool.BALANCE,
            description = "Gilded sandstone sanctuary crowned with desert obelisks.",
            goldCost = 4200,
            sellValue = 2100,
            rarity = GearRarity.EPIC,
            floorColor = Triple(0.74f, 0.62f, 0.36f),
            wallColor = Triple(0.84f, 0.72f, 0.44f),
            accentColor = Triple(1.0f, 0.84f, 0.22f)
        ),
        // Ultra-rare Boss Drop Castles!
        CastleItem(
            id = "castle_wyrmspire_citadel",
            name = "Eclipse Wyrmspire Citadel",
            themeSchool = MagicSchool.DEATH,
            description = "Mythic obsidian castle floating above violet starlight. Extremely rare boss drop!",
            goldCost = 0,
            sellValue = 3500,
            isDropOnly = true,
            rarity = GearRarity.MYTHIC,
            dropSourceHint = "3% Rare Drop: Eclipse Wyrm & Dread Lich",
            floorColor = Triple(0.18f, 0.14f, 0.30f),
            wallColor = Triple(0.24f, 0.18f, 0.42f),
            accentColor = Triple(0.78f, 0.42f, 1.0f)
        ),
        CastleItem(
            id = "castle_abyssal_palace",
            name = "Abyssal Tidecrest Palace",
            themeSchool = MagicSchool.STORM,
            description = "Tempest-carved sea citadel pulsing with stormlight. Extremely rare boss drop!",
            goldCost = 0,
            sellValue = 3600,
            isDropOnly = true,
            rarity = GearRarity.MYTHIC,
            dropSourceHint = "3% Rare Drop: Storm Leviathan & Abyssal Tidecaller",
            floorColor = Triple(0.14f, 0.20f, 0.38f),
            wallColor = Triple(0.22f, 0.30f, 0.56f),
            accentColor = Triple(0.45f, 0.90f, 1.0f)
        ),
        CastleItem(
            id = "castle_clockwork_bastion",
            name = "Grand Gearwork Observatory",
            themeSchool = MagicSchool.MYTH,
            description = "Brass clockwork stronghold filled with rotating astrolabes. Extremely rare boss drop!",
            goldCost = 0,
            sellValue = 3800,
            isDropOnly = true,
            rarity = GearRarity.MYTHIC,
            dropSourceHint = "3% Rare Drop: Clockwork Overlord & Boreal Archon",
            floorColor = Triple(0.32f, 0.26f, 0.18f),
            wallColor = Triple(0.62f, 0.48f, 0.26f),
            accentColor = Triple(1.0f, 0.85f, 0.28f)
        ),
        CastleItem(
            id = "castle_aether_sanctuary",
            name = "Aether Zenith Sanctuary",
            themeSchool = MagicSchool.BALANCE,
            description = "Crystalline cosmic palace suspended at the crown of the Reach!",
            goldCost = 0,
            sellValue = 4500,
            isDropOnly = true,
            rarity = GearRarity.MYTHIC,
            dropSourceHint = "4% Rare Drop: Celestial Titan & Astral Archon",
            floorColor = Triple(0.22f, 0.20f, 0.44f),
            wallColor = Triple(0.38f, 0.34f, 0.68f),
            accentColor = Triple(1.0f, 0.88f, 0.34f)
        )
    )

    fun getCastle(id: String): CastleItem = castleCatalog.firstOrNull { it.id == id } ?: castleCatalog.first()

    val furnitureCatalog: List<FurnitureItem> = listOf(
        FurnitureItem("furn_bookshelf", "Tome Bookshelf", MagicSchool.MYTH, FurnitureShape.BOOKSHELF, goldCost = 180, description = "Carved oak bookcase stacked with spellbooks.", primaryRgb = Triple(0.48f, 0.30f, 0.16f), accentRgb = Triple(0.95f, 0.78f, 0.25f)),
        FurnitureItem("furn_rug", "Starfall Plush Carpet", MagicSchool.BALANCE, FurnitureShape.RUG, goldCost = 150, description = "Woven royal astral rug for your dorm floor.", primaryRgb = Triple(0.55f, 0.16f, 0.28f), accentRgb = Triple(0.95f, 0.80f, 0.28f)),
        FurnitureItem("furn_crystal_globe", "Astral Star Globe", MagicSchool.STORM, FurnitureShape.CRYSTAL_GLOBE, goldCost = 260, description = "Levitating scrying orb of storm starlight.", primaryRgb = Triple(0.32f, 0.85f, 1.0f), accentRgb = Triple(0.94f, 0.78f, 0.24f)),
        FurnitureItem("furn_alchemy_table", "Elixir Alchemist Desk", MagicSchool.DEATH, FurnitureShape.ALCHEMY_TABLE, goldCost = 320, description = "Brewing station with glowing reagent flasks.", primaryRgb = Triple(0.35f, 0.24f, 0.40f), accentRgb = Triple(0.32f, 0.96f, 0.56f)),
        FurnitureItem("furn_fire_brazier", "Emberforge Rune Brazier", MagicSchool.FIRE, FurnitureShape.BRAZIER, goldCost = 280, description = "Ever-burning basalt torch illuminating the room.", primaryRgb = Triple(0.24f, 0.20f, 0.22f), accentRgb = Triple(1.0f, 0.48f, 0.12f)),
        FurnitureItem("furn_frost_statue", "Boreal Ice Sculpture", MagicSchool.ICE, FurnitureShape.STATUE, goldCost = 340, description = "Shimmering crystalline ice wyvern carving.", primaryRgb = Triple(0.52f, 0.88f, 1.0f), accentRgb = Triple(0.90f, 0.98f, 1.0f)),
        FurnitureItem("furn_life_fountain", "Sylvan Mini-Fountain", MagicSchool.LIFE, FurnitureShape.FOUNTAIN, goldCost = 380, description = "Soothing emerald basin brimming with spring water.", primaryRgb = Triple(0.70f, 0.72f, 0.68f), accentRgb = Triple(0.20f, 0.88f, 0.56f)),
        FurnitureItem("furn_throne", "Sovereign Velvet Throne", MagicSchool.FIRE, FurnitureShape.THRONE, goldCost = 460, description = "Gilded high-backed chair fit for an Archmage.", primaryRgb = Triple(0.75f, 0.18f, 0.24f), accentRgb = Triple(0.98f, 0.82f, 0.28f)),
        FurnitureItem("furn_banner_reach", "Banner of the Seven", MagicSchool.BALANCE, FurnitureShape.BANNER, goldCost = 210, description = "Tall ceremonial tapestry standard.", primaryRgb = Triple(0.26f, 0.24f, 0.62f), accentRgb = Triple(0.98f, 0.82f, 0.26f)),
        FurnitureItem("furn_orrery", "Celestial Brass Orrery", MagicSchool.MYTH, FurnitureShape.ORRERY, goldCost = 520, isDropOnly = true, rarity = GearRarity.EPIC, description = "Spinning golden planetary model of the Astral Reach.", dropSourceHint = "Drops from Starforged Sentinel & Clockwork Overlord", primaryRgb = Triple(0.92f, 0.74f, 0.22f), accentRgb = Triple(0.38f, 0.82f, 1.0f), sellValue = 310),
        FurnitureItem("furn_dragon_statue", "Eclipse Dragon Trophy", MagicSchool.DEATH, FurnitureShape.STATUE, goldCost = 640, isDropOnly = true, rarity = GearRarity.MYTHIC, description = "Obsidian dragon bust commemorating victory over darkness.", dropSourceHint = "Drops from Eclipse Wyrm & Dread Lich", primaryRgb = Triple(0.24f, 0.18f, 0.38f), accentRgb = Triple(0.84f, 0.42f, 1.0f), sellValue = 420),
        FurnitureItem("furn_storm_coil", "Tempest Arc Coil", MagicSchool.STORM, FurnitureShape.CRYSTAL_GLOBE, goldCost = 480, isDropOnly = true, rarity = GearRarity.EPIC, description = "Crackling violet lightning spire trophy.", dropSourceHint = "Drops from Abyssal Tidecaller & Storm Leviathan", primaryRgb = Triple(0.45f, 0.22f, 0.86f), accentRgb = Triple(1.0f, 0.88f, 0.24f), sellValue = 290),
        FurnitureItem("furn_moss_shrine", "Emerald Canopy Shrine", MagicSchool.LIFE, FurnitureShape.FOUNTAIN, goldCost = 450, isDropOnly = true, rarity = GearRarity.EPIC, description = "Ancient mossy fountain overflowing with lifeforce.", dropSourceHint = "Drops from Thorny Dryad & Elder Mossback", primaryRgb = Triple(0.18f, 0.62f, 0.36f), accentRgb = Triple(0.96f, 0.84f, 0.32f), sellValue = 280),
        FurnitureItem("furn_pharaoh_urn", "Gilded Scarab Pedestal", MagicSchool.BALANCE, FurnitureShape.BRAZIER, goldCost = 440, isDropOnly = true, rarity = GearRarity.EPIC, description = "Golden desert brazier from Sunswept Dunes.", dropSourceHint = "Drops from Dune Sphinx & Sunscarab Lord", primaryRgb = Triple(0.88f, 0.70f, 0.22f), accentRgb = Triple(1.0f, 0.65f, 0.18f), sellValue = 275),
        FurnitureItem("furn_aether_altar", "Aether Zenith Astrolabe", MagicSchool.BALANCE, FurnitureShape.ORRERY, goldCost = 750, isDropOnly = true, rarity = GearRarity.MYTHIC, description = "Floating cosmic astrolabe from the Aether Zenith.", dropSourceHint = "Drops from Celestial Titan & Astral Archon", primaryRgb = Triple(0.42f, 0.62f, 1.0f), accentRgb = Triple(1.0f, 0.86f, 0.28f), sellValue = 480),
        FurnitureItem("furn_obsidian_throne", "Colossus Magma Throne", MagicSchool.FIRE, FurnitureShape.THRONE, goldCost = 580, isDropOnly = true, rarity = GearRarity.EPIC, description = "Forged obsidian throne pulsing with embers.", dropSourceHint = "Drops from Obsidian Colossus", primaryRgb = Triple(0.20f, 0.14f, 0.16f), accentRgb = Triple(1.0f, 0.42f, 0.10f), sellValue = 360),
        FurnitureItem("furn_training_dummy", "Arcane Sparring Dummy", MagicSchool.BALANCE, FurnitureShape.TRAINING_DUMMY, goldCost = 120, rarity = GearRarity.COMMON, description = "Place in your Dorm/Estate to practice decks and measure live DPS & May-Cast proc rates!", primaryRgb = Triple(0.58f, 0.40f, 0.22f), accentRgb = Triple(0.95f, 0.78f, 0.24f), sellValue = 60)
    )

    fun getFurniture(id: String): FurnitureItem = furnitureCatalog.firstOrNull { it.id == id } ?: furnitureCatalog.first()

    val quests: List<QuestDef> = listOf(
        // === MAIN REALM STORYLINE QUESTS (XP, Gold, Treasure Cards & Furniture) ===
        QuestDef(
            id = "quest_commons_welcome",
            title = "Welcome to the Astral Reach",
            giverName = "Archmage Aldric",
            zoneName = "Starfall Plaza",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "Travel through the Silverhorn Glade portal and defeat a Gloom Pixie.",
            requiredEnemyId = "dark_fairy",
            rewardXp = 150,
            rewardGold = 180,
            rewardTcId = "tc_feint",
            rewardFurnitureId = "furn_bookshelf"
        ),
        QuestDef(
            id = "quest_commons_tricksters",
            title = "Mischief in Starfall Plaza",
            giverName = "Archmage Aldric",
            zoneName = "Starfall Plaza",
            targetZone = SpiralZone.WIZARD_COMMONS,
            objectiveText = "Subdue an Alley Trickster causing trouble near the outer courtyard.",
            requiredEnemyId = "alley_trickster",
            rewardXp = 190,
            rewardGold = 210,
            rewardTcId = "tc_balance_blade"
        ),
        QuestDef(
            id = "quest_unicorn_undead",
            title = "Shadows on Silverhorn Glade",
            giverName = "Lyris Dawnwatch",
            zoneName = "Silverhorn Glade",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "Vanquish a Blighted Husk lurking near the ancient ruins.",
            requiredEnemyId = "rotting_fodder",
            rewardXp = 220,
            rewardGold = 240,
            rewardTcId = "tc_meteor"
        ),
        QuestDef(
            id = "quest_unicorn_spriggans",
            title = "Thicket of Silverhorn",
            giverName = "Lyris Dawnwatch",
            zoneName = "Silverhorn Glade",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "Defeat a Rogue Meadow Spriggan patrolling the outer glade.",
            requiredEnemyId = "meadow_spriggan",
            rewardXp = 260,
            rewardGold = 270,
            rewardTcId = "tc_satyr"
        ),
        QuestDef(
            id = "quest_triton_sprites",
            title = "Surges on the Causeway",
            giverName = "Warden Vance",
            zoneName = "Tempest Causeway",
            targetZone = SpiralZone.TRITON_AVENUE,
            objectiveText = "Dispel a Storm Sprite crackling above the canal arches.",
            requiredEnemyId = "storm_sprite",
            rewardXp = 310,
            rewardGold = 330,
            rewardTcId = "tc_storm_blade"
        ),
        QuestDef(
            id = "quest_triton_kraken",
            title = "Storm Over Tempest Causeway",
            giverName = "Warden Vance",
            zoneName = "Tempest Causeway",
            targetZone = SpiralZone.TRITON_AVENUE,
            objectiveText = "Defeat the Abyssal Tidecaller guarding the storm canal tower.",
            requiredEnemyId = "kraken_cultist",
            rewardXp = 380,
            rewardGold = 400,
            rewardTcId = "tc_kraken",
            rewardFurnitureId = "furn_crystal_globe"
        ),
        QuestDef(
            id = "quest_ember_hounds",
            title = "Ashes of Emberforge",
            giverName = "Ignatius Ashveil",
            zoneName = "Emberforge Bastion",
            targetZone = SpiralZone.EMBER_FORGE,
            objectiveText = "Track down a Cinder Hound roaming the volcanic ash road.",
            requiredEnemyId = "cinder_hound",
            rewardXp = 460,
            rewardGold = 450,
            rewardTcId = "tc_meteor"
        ),
        QuestDef(
            id = "quest_ember_elementals",
            title = "Molten Crucible",
            giverName = "Ignatius Ashveil",
            zoneName = "Emberforge Bastion",
            targetZone = SpiralZone.EMBER_FORGE,
            objectiveText = "Extinguish an Ember Elemental near the outer lava vents.",
            requiredEnemyId = "ember_elemental",
            rewardXp = 550,
            rewardGold = 510,
            rewardTcId = "tc_dragon_ember"
        ),
        QuestDef(
            id = "quest_ember_boss",
            title = "Heart of the Obsidian Forge",
            giverName = "Ignatius Ashveil",
            zoneName = "Emberforge Bastion",
            targetZone = SpiralZone.EMBER_FORGE,
            objectiveText = "Vanquish the Obsidian Colossus guarding the Emberforge anvil.",
            requiredEnemyId = "obsidian_knight",
            rewardXp = 680,
            rewardGold = 620,
            rewardTcId = "tc_dragon_ember",
            rewardFurnitureId = "furn_fire_brazier"
        ),
        QuestDef(
            id = "quest_glacier_stalker",
            title = "Footprints in Permafrost",
            giverName = "Lady Borealis",
            zoneName = "Frostvault Citadel",
            targetZone = SpiralZone.GLACIER_SPIRE,
            objectiveText = "Defeat a Rime Stalker prowling the sapphire glacier road.",
            requiredEnemyId = "glacier_yeti",
            rewardXp = 760,
            rewardGold = 700,
            rewardTcId = "tc_tower_shield"
        ),
        QuestDef(
            id = "quest_glacier_wisps",
            title = "Shards of Winterlight",
            giverName = "Lady Borealis",
            zoneName = "Frostvault Citadel",
            targetZone = SpiralZone.GLACIER_SPIRE,
            objectiveText = "Shatter an Ice Wisp circling the outer permafrost obelisks.",
            requiredEnemyId = "ice_wisp",
            rewardXp = 840,
            rewardGold = 770,
            rewardTcId = "tc_frost_giant"
        ),
        QuestDef(
            id = "quest_glacier_boss",
            title = "Crown of the Boreal Archon",
            giverName = "Lady Borealis",
            zoneName = "Frostvault Citadel",
            targetZone = SpiralZone.GLACIER_SPIRE,
            objectiveText = "Defeat the Boreal Archon atop the frozen citadel circle.",
            requiredEnemyId = "frost_monarch",
            rewardXp = 980,
            rewardGold = 900,
            rewardTcId = "tc_frost_giant"
        ),
        QuestDef(
            id = "quest_sanctum_acolytes",
            title = "Intruders at the Observatory",
            giverName = "Astronomer Selene",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "Repel a Void Acolyte tampering with the starlight sextants.",
            requiredEnemyId = "void_acolyte",
            rewardXp = 1040,
            rewardGold = 960,
            rewardTcId = "tc_vampire"
        ),
        QuestDef(
            id = "quest_sanctum_sentinel",
            title = "Echoes of the Observatory",
            giverName = "Astronomer Selene",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "Subdue a Starforged Sentinel patrolling the starlight ruins.",
            requiredEnemyId = "astral_construct",
            rewardXp = 1150,
            rewardGold = 1050,
            rewardTcId = "tc_judgment"
        ),
        QuestDef(
            id = "quest_sanctum_wyrm",
            title = "Slay the Eclipse Wyrm",
            giverName = "Astronomer Selene",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "Defeat the Eclipse Wyrm commanding the apex celestial arena.",
            requiredEnemyId = "void_dragon",
            rewardXp = 1600,
            rewardGold = 1500,
            rewardTcId = "tc_scarecrow"
        ),
        QuestDef(
            id = "quest_canopy_dryads",
            title = "Blight in the Emerald Canopy",
            giverName = "Elder Sylva",
            zoneName = "Emerald Canopy",
            targetZone = SpiralZone.VERDANT_CANOPY,
            objectiveText = "Purify a Thorny Dryad tangled among the ancient canopy trees.",
            requiredEnemyId = "thorny_dryad",
            rewardXp = 1280,
            rewardGold = 1180,
            rewardTcId = "tc_satyr"
        ),
        QuestDef(
            id = "quest_canopy_stalkers",
            title = "Prowlers Beneath the Boughs",
            giverName = "Elder Sylva",
            zoneName = "Emerald Canopy",
            targetZone = SpiralZone.VERDANT_CANOPY,
            objectiveText = "Defeat a Canopy Stalker hiding in the deep jungle clearing.",
            requiredEnemyId = "jungle_stalker",
            rewardXp = 1420,
            rewardGold = 1300,
            rewardTcId = "tc_gnomes"
        ),
        QuestDef(
            id = "quest_canopy_boss",
            title = "Awaken the Elder Mossback",
            giverName = "Elder Sylva",
            zoneName = "Emerald Canopy",
            targetZone = SpiralZone.VERDANT_CANOPY,
            objectiveText = "Defeat the Elder Mossback Guardian at the jungle temple.",
            requiredEnemyId = "mossback_golem",
            rewardXp = 1650,
            rewardGold = 1550,
            rewardTcId = "tc_gnomes",
            rewardFurnitureId = "furn_moss_shrine"
        ),
        QuestDef(
            id = "quest_dunes_sphinx",
            title = "Riddles of Sunswept Dunes",
            giverName = "Vizier Kael",
            zoneName = "Sunswept Dunes",
            targetZone = SpiralZone.GILDED_DUNES,
            objectiveText = "Best a Dune Sphinx guarding the sandstone crossroads.",
            requiredEnemyId = "dune_sphinx",
            rewardXp = 1750,
            rewardGold = 1650,
            rewardTcId = "tc_bladestorm"
        ),
        QuestDef(
            id = "quest_dunes_golems",
            title = "Awakened Sandstone",
            giverName = "Vizier Kael",
            zoneName = "Sunswept Dunes",
            targetZone = SpiralZone.GILDED_DUNES,
            objectiveText = "Topple a Sand Golem roaming the gilded oasis dunes.",
            requiredEnemyId = "sand_golem",
            rewardXp = 1920,
            rewardGold = 1780,
            rewardTcId = "tc_judgment"
        ),
        QuestDef(
            id = "quest_dunes_scarab",
            title = "Pharaoh's Golden Scarab",
            giverName = "Vizier Kael",
            zoneName = "Sunswept Dunes",
            targetZone = SpiralZone.GILDED_DUNES,
            objectiveText = "Overcome the Sunscarab Lord at the Gilded Pyramid.",
            requiredEnemyId = "sunscarab_lord",
            rewardXp = 2100,
            rewardGold = 1950,
            rewardTcId = "tc_judgment",
            rewardFurnitureId = "furn_pharaoh_urn"
        ),
        QuestDef(
            id = "quest_foundry_automaton",
            title = "Runaway Cogworks",
            giverName = "Artificer Bram",
            zoneName = "Gearwork Foundry",
            targetZone = SpiralZone.CLOCKWORK_FOUNDRY,
            objectiveText = "Disable a Brass Automaton patrolling the brass plaza.",
            requiredEnemyId = "brass_automaton",
            rewardXp = 2250,
            rewardGold = 2100,
            rewardTcId = "tc_dragon_ember"
        ),
        QuestDef(
            id = "quest_foundry_sentinels",
            title = "Overclocked Steam",
            giverName = "Artificer Bram",
            zoneName = "Gearwork Foundry",
            targetZone = SpiralZone.CLOCKWORK_FOUNDRY,
            objectiveText = "Shut down a Steam Sentinel guarding the eastern gear-bridge.",
            requiredEnemyId = "steam_sentinel",
            rewardXp = 2450,
            rewardGold = 2280,
            rewardTcId = "tc_bladestorm"
        ),
        QuestDef(
            id = "quest_foundry_overlord",
            title = "Heart of the Clockwork Spire",
            giverName = "Artificer Bram",
            zoneName = "Gearwork Foundry",
            targetZone = SpiralZone.CLOCKWORK_FOUNDRY,
            objectiveText = "Shatter the Clockwork Overlord atop the foundry platform.",
            requiredEnemyId = "clockwork_overlord",
            rewardXp = 2700,
            rewardGold = 2500,
            rewardTcId = "tc_sun_serpent",
            rewardFurnitureId = "furn_orrery"
        ),
        QuestDef(
            id = "quest_shadowfen_banshee",
            title = "Wails in Gloommarsh",
            giverName = "Archivist Vesper",
            zoneName = "Gloommarsh Keep",
            targetZone = SpiralZone.SHADOWFEN_NECROPOLIS,
            objectiveText = "Silence a Marsh Banshee drifting over the cursed mire.",
            requiredEnemyId = "marsh_banshee",
            rewardXp = 2850,
            rewardGold = 2650,
            rewardTcId = "tc_feint"
        ),
        QuestDef(
            id = "quest_shadowfen_reapers",
            title = "Harvest of the Mire",
            giverName = "Archivist Vesper",
            zoneName = "Gloommarsh Keep",
            targetZone = SpiralZone.SHADOWFEN_NECROPOLIS,
            objectiveText = "Vanquish a Bog Reaper lurking along the sunken crypt wall.",
            requiredEnemyId = "bog_reaper",
            rewardXp = 3100,
            rewardGold = 2850,
            rewardTcId = "tc_scarecrow"
        ),
        QuestDef(
            id = "quest_shadowfen_lich",
            title = "Crown of the Dread Lich",
            giverName = "Archivist Vesper",
            zoneName = "Gloommarsh Keep",
            targetZone = SpiralZone.SHADOWFEN_NECROPOLIS,
            objectiveText = "Vanquish the Dread Lich commanding Gloommarsh Keep.",
            requiredEnemyId = "dread_lich",
            rewardXp = 3400,
            rewardGold = 3100,
            rewardTcId = "tc_scarecrow",
            rewardFurnitureId = "furn_dragon_statue"
        ),
        QuestDef(
            id = "quest_thunder_serpent",
            title = "Tides of Stormcrest Isles",
            giverName = "Captain Tempest",
            zoneName = "Stormcrest Isles",
            targetZone = SpiralZone.THUNDER_ARCHIPELAGO,
            objectiveText = "Subdue a Tempest Sea Serpent along the jagged cliffwalk.",
            requiredEnemyId = "tempest_serpent",
            rewardXp = 3550,
            rewardGold = 3250,
            rewardTcId = "tc_storm_blade"
        ),
        QuestDef(
            id = "quest_thunder_krakeling",
            title = "Surge from the Trench",
            giverName = "Captain Tempest",
            zoneName = "Stormcrest Isles",
            targetZone = SpiralZone.THUNDER_ARCHIPELAGO,
            objectiveText = "Defeat a Reef Krakeling surging onto the lightning causeway.",
            requiredEnemyId = "reef_krakeling",
            rewardXp = 3820,
            rewardGold = 3520,
            rewardTcId = "tc_kraken"
        ),
        QuestDef(
            id = "quest_thunder_leviathan",
            title = "Wrath of the Storm Leviathan",
            giverName = "Captain Tempest",
            zoneName = "Stormcrest Isles",
            targetZone = SpiralZone.THUNDER_ARCHIPELAGO,
            objectiveText = "Triumph over the Storm Leviathan in the thunder maelstrom.",
            requiredEnemyId = "storm_leviathan",
            rewardXp = 4100,
            rewardGold = 3800,
            rewardTcId = "tc_storm_owl",
            rewardFurnitureId = "furn_storm_coil"
        ),
        QuestDef(
            id = "quest_aether_weaver",
            title = "Torn Threads of Aether",
            giverName = "Grand Oracle Lyra",
            zoneName = "Aether Zenith",
            targetZone = SpiralZone.ASTRAL_NEXUS,
            objectiveText = "Defeat an Eclipse Weaver distorting the starlight bridge.",
            requiredEnemyId = "eclipse_weaver",
            rewardXp = 4400,
            rewardGold = 4000,
            rewardTcId = "tc_sun_serpent"
        ),
        QuestDef(
            id = "quest_aether_comet",
            title = "Blaze of the Falling Star",
            giverName = "Grand Oracle Lyra",
            zoneName = "Aether Zenith",
            targetZone = SpiralZone.ASTRAL_NEXUS,
            objectiveText = "Shatter a Comet Colossus guarding the eastern zenith ring.",
            requiredEnemyId = "comet_colossus",
            rewardXp = 4650,
            rewardGold = 4250,
            rewardTcId = "tc_dragon_ember"
        ),
        QuestDef(
            id = "quest_aether_archon",
            title = "Challenger of the Zenith",
            giverName = "Grand Oracle Lyra",
            zoneName = "Aether Zenith",
            targetZone = SpiralZone.ASTRAL_NEXUS,
            objectiveText = "Best the Astral Archon guarding the summit citadel.",
            requiredEnemyId = "astral_archon",
            rewardXp = 4900,
            rewardGold = 4500,
            rewardTcId = "tc_gnomes"
        ),
        QuestDef(
            id = "quest_aether_titan",
            title = "Heart of the Celestial Titan",
            giverName = "Grand Oracle Lyra",
            zoneName = "Aether Zenith",
            targetZone = SpiralZone.ASTRAL_NEXUS,
            objectiveText = "Defeat the supreme Celestial Titan at the apex of the Astral Reach!",
            requiredEnemyId = "celestial_titan",
            rewardXp = 6200,
            rewardGold = 5800,
            rewardTcId = "tc_storm_owl",
            rewardFurnitureId = "furn_aether_altar"
        ),

        // === OPTIONAL SCHOOL-MATCHED, LEVEL-GATED SPELL QUESTS ===
        // FIRE
        QuestDef(
            id = "quest_spell_fire_1",
            title = "Spark of the Cinder Trap",
            giverName = "Ignatius Ashveil",
            zoneName = "Silverhorn Glade",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "[Optional Fire Lv.2 Spell Quest] Defeat a Gloom Pixie to unlock Cinder Trap.",
            requiredEnemyId = "dark_fairy",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "fire_trap",
            requiredSchool = MagicSchool.FIRE,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_fire_2",
            title = "Trial of the Pyre Wyrm",
            giverName = "Ignatius Ashveil",
            zoneName = "Emberforge Bastion",
            targetZone = SpiralZone.EMBER_FORGE,
            objectiveText = "[Optional Fire Lv.5 Spell Quest] Vanquish the Obsidian Colossus to unlock Pyre Wyrm.",
            requiredEnemyId = "obsidian_knight",
            rewardXp = 650,
            rewardGold = 500,
            rewardSpellId = "hephaestus",
            requiredSchool = MagicSchool.FIRE,
            requiredLevel = 5,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_fire_3",
            title = "Summon the Ashen Efreet",
            giverName = "Ignatius Ashveil",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "[Optional Fire Lv.8 Spell Quest] Defeat the Eclipse Wyrm to unlock Ashen Efreet.",
            requiredEnemyId = "void_dragon",
            rewardXp = 1200,
            rewardGold = 900,
            rewardSpellId = "efreet",
            requiredSchool = MagicSchool.FIRE,
            requiredLevel = 8,
            isOptionalSpellQuest = true
        ),

        // ICE
        QuestDef(
            id = "quest_spell_ice_1",
            title = "Chill of the Frost Trap",
            giverName = "Lady Borealis",
            zoneName = "Silverhorn Glade",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "[Optional Ice Lv.2 Spell Quest] Defeat a Blighted Husk to unlock Frost Trap.",
            requiredEnemyId = "rotting_fodder",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "ice_trap",
            requiredSchool = MagicSchool.ICE,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_ice_2",
            title = "Wings of the Glacier Wyvern",
            giverName = "Lady Borealis",
            zoneName = "Frostvault Citadel",
            targetZone = SpiralZone.GLACIER_SPIRE,
            objectiveText = "[Optional Ice Lv.5 Spell Quest] Defeat a Rime Stalker to unlock Glacier Wyvern.",
            requiredEnemyId = "glacier_yeti",
            rewardXp = 650,
            rewardGold = 500,
            rewardSpellId = "ice_wyvern",
            requiredSchool = MagicSchool.ICE,
            requiredLevel = 5,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_ice_3",
            title = "Hymn of the Permafrost Seraph",
            giverName = "Lady Borealis",
            zoneName = "Frostvault Citadel",
            targetZone = SpiralZone.GLACIER_SPIRE,
            objectiveText = "[Optional Ice Lv.8 Spell Quest] Defeat the Boreal Archon to unlock Permafrost Seraph.",
            requiredEnemyId = "frost_monarch",
            rewardXp = 1200,
            rewardGold = 900,
            rewardSpellId = "snow_angel",
            requiredSchool = MagicSchool.ICE,
            requiredLevel = 8,
            isOptionalSpellQuest = true
        ),

        // STORM
        QuestDef(
            id = "quest_spell_storm_1",
            title = "Arc of the Spark Trap",
            giverName = "Captain Tempest",
            zoneName = "Tempest Causeway",
            targetZone = SpiralZone.TRITON_AVENUE,
            objectiveText = "[Optional Storm Lv.2 Spell Quest] Defeat a Barnacle Wraith to unlock Spark Trap.",
            requiredEnemyId = "skeletal_pirate",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "storm_trap",
            requiredSchool = MagicSchool.STORM,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_storm_2",
            title = "Call of the Abyssal Kraken",
            giverName = "Captain Tempest",
            zoneName = "Tempest Causeway",
            targetZone = SpiralZone.TRITON_AVENUE,
            objectiveText = "[Optional Storm Lv.5 Spell Quest] Defeat the Abyssal Tidecaller to unlock Abyssal Kraken.",
            requiredEnemyId = "kraken_cultist",
            rewardXp = 650,
            rewardGold = 500,
            rewardSpellId = "kraken",
            requiredSchool = MagicSchool.STORM,
            requiredLevel = 5,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_storm_3",
            title = "Maelstrom of the Leviathan",
            giverName = "Captain Tempest",
            zoneName = "Stormcrest Isles",
            targetZone = SpiralZone.THUNDER_ARCHIPELAGO,
            objectiveText = "[Optional Storm Lv.8 Spell Quest] Defeat a Tempest Sea Serpent to unlock Deepsea Leviathan.",
            requiredEnemyId = "tempest_serpent",
            rewardXp = 1200,
            rewardGold = 900,
            rewardSpellId = "leviathan",
            requiredSchool = MagicSchool.STORM,
            requiredLevel = 8,
            isOptionalSpellQuest = true
        ),

        // MYTH
        QuestDef(
            id = "quest_spell_myth_1",
            title = "Carving the Rune Trap",
            giverName = "Artificer Bram",
            zoneName = "Starfall Plaza",
            targetZone = SpiralZone.WIZARD_COMMONS,
            objectiveText = "[Optional Myth Lv.2 Spell Quest] Subdue an Alley Trickster to unlock Rune Trap.",
            requiredEnemyId = "alley_trickster",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "myth_trap",
            requiredSchool = MagicSchool.MYTH,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_myth_2",
            title = "Charge of the Labyrinth Bull",
            giverName = "Artificer Bram",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "[Optional Myth Lv.5 Spell Quest] Subdue a Starforged Sentinel to unlock Labyrinth Bull.",
            requiredEnemyId = "astral_construct",
            rewardXp = 650,
            rewardGold = 500,
            rewardSpellId = "minotaur",
            requiredSchool = MagicSchool.MYTH,
            requiredLevel = 5,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_myth_3",
            title = "Gaze of the Gorgon Sovereign",
            giverName = "Artificer Bram",
            zoneName = "Gearwork Foundry",
            targetZone = SpiralZone.CLOCKWORK_FOUNDRY,
            objectiveText = "[Optional Myth Lv.8 Spell Quest] Disable a Brass Automaton to unlock Gorgon Sovereign.",
            requiredEnemyId = "brass_automaton",
            rewardXp = 1200,
            rewardGold = 900,
            rewardSpellId = "medusa",
            requiredSchool = MagicSchool.MYTH,
            requiredLevel = 8,
            isOptionalSpellQuest = true
        ),

        // LIFE
        QuestDef(
            id = "quest_spell_life_1",
            title = "Seed of the Briar Trap",
            giverName = "Elder Sylva",
            zoneName = "Silverhorn Glade",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "[Optional Life Lv.2 Spell Quest] Defeat a Meadow Spriggan to unlock Briar Trap.",
            requiredEnemyId = "meadow_spriggan",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "life_trap",
            requiredSchool = MagicSchool.LIFE,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_life_2",
            title = "Gift of the Sylvan Blessing",
            giverName = "Elder Sylva",
            zoneName = "Emerald Canopy",
            targetZone = SpiralZone.VERDANT_CANOPY,
            objectiveText = "[Optional Life Lv.4 Spell Quest] Purify a Thorny Dryad to unlock Sylvan Blessing.",
            requiredEnemyId = "thorny_dryad",
            rewardXp = 620,
            rewardGold = 480,
            rewardSpellId = "satyr",
            requiredSchool = MagicSchool.LIFE,
            requiredLevel = 4,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_life_3",
            title = "Hymn of Canopy Rebirth",
            giverName = "Elder Sylva",
            zoneName = "Emerald Canopy",
            targetZone = SpiralZone.VERDANT_CANOPY,
            objectiveText = "[Optional Life Lv.7 Spell Quest] Defeat the Elder Mossback to unlock Canopy Rebirth.",
            requiredEnemyId = "mossback_golem",
            rewardXp = 1150,
            rewardGold = 860,
            rewardSpellId = "rebirth",
            requiredSchool = MagicSchool.LIFE,
            requiredLevel = 7,
            isOptionalSpellQuest = true
        ),

        // DEATH
        QuestDef(
            id = "quest_spell_death_1",
            title = "Seal of the Gloom Trap",
            giverName = "Archivist Vesper",
            zoneName = "Silverhorn Glade",
            targetZone = SpiralZone.UNICORN_WAY,
            objectiveText = "[Optional Death Lv.2 Spell Quest] Defeat a Gloom Pixie to unlock Gloom Trap.",
            requiredEnemyId = "dark_fairy",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "death_trap",
            requiredSchool = MagicSchool.DEATH,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_death_2",
            title = "Pact of the Soul Reaper",
            giverName = "Archivist Vesper",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "[Optional Death Lv.5 Spell Quest] Repel a Void Acolyte to unlock Soul Reaper.",
            requiredEnemyId = "void_acolyte",
            rewardXp = 650,
            rewardGold = 500,
            rewardSpellId = "wraith",
            requiredSchool = MagicSchool.DEATH,
            requiredLevel = 5,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_death_3",
            title = "Rite of the Crypt Sovereign",
            giverName = "Archivist Vesper",
            zoneName = "Gloommarsh Keep",
            targetZone = SpiralZone.SHADOWFEN_NECROPOLIS,
            objectiveText = "[Optional Death Lv.9 Spell Quest] Vanquish the Dread Lich to unlock Crypt Sovereign.",
            requiredEnemyId = "dread_lich",
            rewardXp = 1350,
            rewardGold = 980,
            rewardSpellId = "dr_von",
            requiredSchool = MagicSchool.DEATH,
            requiredLevel = 9,
            isOptionalSpellQuest = true
        ),

        // BALANCE
        QuestDef(
            id = "quest_spell_balance_1",
            title = "Seal of the Astral Curse",
            giverName = "Archmage Aldric",
            zoneName = "Tempest Causeway",
            targetZone = SpiralZone.TRITON_AVENUE,
            objectiveText = "[Optional Balance Lv.2 Spell Quest] Dispel a Storm Sprite to unlock Astral Curse.",
            requiredEnemyId = "storm_sprite",
            rewardXp = 220,
            rewardGold = 180,
            rewardSpellId = "hex",
            requiredSchool = MagicSchool.BALANCE,
            requiredLevel = 2,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_balance_2",
            title = "Heads of the Triad Hydra",
            giverName = "Astronomer Selene",
            zoneName = "Celestial Observatory",
            targetZone = SpiralZone.SUNKEN_SANCTUM,
            objectiveText = "[Optional Balance Lv.5 Spell Quest] Subdue a Starforged Sentinel to unlock Triad Hydra.",
            requiredEnemyId = "astral_construct",
            rewardXp = 650,
            rewardGold = 500,
            rewardSpellId = "hydra",
            requiredSchool = MagicSchool.BALANCE,
            requiredLevel = 5,
            isOptionalSpellQuest = true
        ),
        QuestDef(
            id = "quest_spell_balance_3",
            title = "Crown of the Astral Chimera",
            giverName = "Vizier Kael",
            zoneName = "Sunswept Dunes",
            targetZone = SpiralZone.GILDED_DUNES,
            objectiveText = "[Optional Balance Lv.8 Spell Quest] Best a Dune Sphinx to unlock Astral Chimera.",
            requiredEnemyId = "dune_sphinx",
            rewardXp = 1200,
            rewardGold = 900,
            rewardSpellId = "chimera",
            requiredSchool = MagicSchool.BALANCE,
            requiredLevel = 8,
            isOptionalSpellQuest = true
        )
    )

    fun mainStoryQuests(): List<QuestDef> = quests.filter { !it.isOptionalSpellQuest }

    fun activeMainQuest(completedQuestIds: List<String>): QuestDef? =
        mainStoryQuests().firstOrNull { !completedQuestIds.contains(it.id) }

    fun isQuestUnlocked(
        quest: QuestDef,
        completedQuestIds: List<String>,
        school: MagicSchool,
        level: Int
    ): Boolean {
        if (completedQuestIds.contains(quest.id)) return false
        return if (quest.isOptionalSpellQuest) {
            quest.requiredSchool == school && level >= quest.requiredLevel
        } else {
            activeMainQuest(completedQuestIds)?.id == quest.id
        }
    }

    fun unlockedIncompleteQuests(
        completedQuestIds: List<String>,
        school: MagicSchool,
        level: Int
    ): List<QuestDef> = quests.filter { q ->
        isQuestUnlocked(
            quest = q,
            completedQuestIds = completedQuestIds,
            school = school,
            level = level
        )
    }

    // === PET HATCHING STAT MODIFIERS ===
    enum class PetStatModType(val key: String, val label: String, val bonusValue: Int, val unit: String) {
        DAMAGE("DAMAGE", "Spell Power", 8, "% All Damage"),
        ACCURACY("ACCURACY", "Precision Eye", 6, "% Accuracy"),
        POWER_PIP("POWER_PIP", "Astral Pip Boon", 8, "% Power Pip"),
        MAX_HP("MAX_HP", "Vitality Core", 160, " Max HP");

        companion object {
            fun fromKey(raw: String?): PetStatModType =
                entries.firstOrNull { it.key == raw } ?: DAMAGE
        }
    }

    // === CRAFTING REAGENTS ===
    data class ReagentDef(
        val id: String,
        val name: String,
        val school: MagicSchool,
        val description: String
    )

    val reagentCatalog: List<ReagentDef> = listOf(
        ReagentDef("reagent_astral_ember", "Astral Ember", MagicSchool.FIRE, "Forged ember salvaged from Gauntlets & Emberforge bosses."),
        ReagentDef("reagent_abyssal_pearl", "Abyssal Pearl", MagicSchool.STORM, "Storm-charged pearl dropped in Vault Gauntlets & Reef bounties."),
        ReagentDef("reagent_chronos_cog", "Chronos Cog", MagicSchool.MYTH, "Precision brass gear dropped in Crucible Gauntlets & Foundry bosses."),
        ReagentDef("reagent_verdant_heart", "Verdant Heartwood", MagicSchool.LIFE, "Ancient living amber from Zenith Gauntlets & Grove bounties."),
        ReagentDef("reagent_wyrm_scale", "Eclipse Wyrm Scale", MagicSchool.DEATH, "Mythic obsidian scale dropped in high-tier Gauntlets & Zenith bounties.")
    )

    fun getReagent(id: String): ReagentDef =
        reagentCatalog.firstOrNull { it.id == id } ?: reagentCatalog.first()

    // === COSMETIC BADGES ===
    data class CosmeticBadgeDef(
        val id: String,
        val title: String,
        val school: MagicSchool,
        val unlockHint: String
    )

    val badgeCatalog: List<CosmeticBadgeDef> = listOf(
        CosmeticBadgeDef("badge_vault_delver", "Vault Delver", MagicSchool.STORM, "Clear the Sunken Vault Gauntlet"),
        CosmeticBadgeDef("badge_crucible_forger", "Crucible Forger", MagicSchool.FIRE, "Clear the Emberforge Crucible Gauntlet"),
        CosmeticBadgeDef("badge_zenith_conqueror", "Zenith Conqueror", MagicSchool.BALANCE, "Clear the Zenith Sanctuary Gauntlet"),
        CosmeticBadgeDef("badge_bounty_hunter", "Bounty Warden", MagicSchool.MYTH, "Claim a Daily Boss Bounty"),
        CosmeticBadgeDef("badge_sovereign_crafter", "Master Artificer", MagicSchool.LIFE, "Craft any Sovereign Pin in the Workshop"),
        CosmeticBadgeDef("badge_arena_champion", "Estate Duelist", MagicSchool.DEATH, "Win a 4v4 Castle PvP Battle")
    )

    fun getBadge(id: String): CosmeticBadgeDef? = badgeCatalog.firstOrNull { it.id == id }

    // === SOVEREIGN PIN & RELIC CRAFTING RECIPES ===
    data class CraftingRecipe(
        val id: String,
        val outputGearId: String,
        val goldCost: Int,
        val reagentCosts: Map<String, Int>
    )

    val craftingRecipes: List<CraftingRecipe> = listOf(
        CraftingRecipe("craft_pin_fire", "pin_sovereign_fire", 450, mapOf("reagent_astral_ember" to 3, "reagent_chronos_cog" to 1)),
        CraftingRecipe("craft_pin_ice", "pin_sovereign_ice", 450, mapOf("reagent_abyssal_pearl" to 3, "reagent_chronos_cog" to 1)),
        CraftingRecipe("craft_pin_storm", "pin_sovereign_storm", 480, mapOf("reagent_abyssal_pearl" to 3, "reagent_astral_ember" to 1)),
        CraftingRecipe("craft_pin_myth", "pin_sovereign_myth", 450, mapOf("reagent_chronos_cog" to 3, "reagent_verdant_heart" to 1)),
        CraftingRecipe("craft_pin_life", "pin_sovereign_life", 450, mapOf("reagent_verdant_heart" to 3, "reagent_abyssal_pearl" to 1)),
        CraftingRecipe("craft_pin_death", "pin_sovereign_death", 470, mapOf("reagent_wyrm_scale" to 3, "reagent_astral_ember" to 1)),
        CraftingRecipe("craft_pin_balance", "pin_sovereign_balance", 500, mapOf("reagent_wyrm_scale" to 2, "reagent_verdant_heart" to 2)),
        CraftingRecipe("craft_pet_owl", "pet_brass_owl", 650, mapOf("reagent_chronos_cog" to 3, "reagent_wyrm_scale" to 2)),
        CraftingRecipe("craft_wand_zenith", "wand_relic_zenith", 800, mapOf("reagent_wyrm_scale" to 3, "reagent_astral_ember" to 2, "reagent_verdant_heart" to 2))
    )

    // === CO-OP DUNGEON GAUNTLETS (3 LINKED ROOMS) ===
    data class GauntletRoomDef(
        val stage: Int,
        val roomTitle: String,
        val enemyId: String
    )

    data class GauntletDef(
        val id: String,
        val title: String,
        val subtitle: String,
        val school: MagicSchool,
        val recommendedLevel: Int,
        val rooms: List<GauntletRoomDef>,
        val bonusXp: Int,
        val bonusGold: Int,
        val rewardReagents: Map<String, Int>,
        val sovereignPinPool: List<String>,
        val rewardBadgeId: String
    )

    val gauntletCatalog: List<GauntletDef> = listOf(
        GauntletDef(
            id = "gauntlet_sunken_vault",
            title = "Sunken Vault Gauntlet",
            subtitle = "3 Linked Flooded Chambers (Lv.3+)",
            school = MagicSchool.STORM,
            recommendedLevel = 3,
            rooms = listOf(
                GauntletRoomDef(1, "Flooded Gatehouse", "skeletal_pirate"),
                GauntletRoomDef(2, "Frozen Lock", "glacier_yeti"),
                GauntletRoomDef(3, "Sanctum of the Tide", "kraken_cultist")
            ),
            bonusXp = 320,
            bonusGold = 280,
            rewardReagents = mapOf("reagent_abyssal_pearl" to 2, "reagent_astral_ember" to 1),
            sovereignPinPool = listOf("pin_sovereign_storm", "pin_sovereign_ice", "pin_sovereign_life"),
            rewardBadgeId = "badge_vault_delver"
        ),
        GauntletDef(
            id = "gauntlet_ember_crucible",
            title = "Emberforge Crucible Gauntlet",
            subtitle = "3 Linked Volcanic Trials (Lv.6+)",
            school = MagicSchool.FIRE,
            recommendedLevel = 6,
            rooms = listOf(
                GauntletRoomDef(1, "Cinder Bridge", "cinder_hound"),
                GauntletRoomDef(2, "Clockwork Furnace", "astral_construct"),
                GauntletRoomDef(3, "Heart of the Forge", "obsidian_knight")
            ),
            bonusXp = 540,
            bonusGold = 460,
            rewardReagents = mapOf("reagent_astral_ember" to 2, "reagent_chronos_cog" to 2),
            sovereignPinPool = listOf("pin_sovereign_fire", "pin_sovereign_myth", "pin_sovereign_death"),
            rewardBadgeId = "badge_crucible_forger"
        ),
        GauntletDef(
            id = "gauntlet_zenith_sanctuary",
            title = "Zenith Sanctuary Gauntlet",
            subtitle = "3 Linked Astral Pinnacle Chambers (Lv.10+)",
            school = MagicSchool.BALANCE,
            recommendedLevel = 10,
            rooms = listOf(
                GauntletRoomDef(1, "Lightning Causeway", "tempest_serpent"),
                GauntletRoomDef(2, "Frostlight Spire", "astral_archon"),
                GauntletRoomDef(3, "Crown of the Titan", "celestial_titan")
            ),
            bonusXp = 920,
            bonusGold = 820,
            rewardReagents = mapOf("reagent_wyrm_scale" to 2, "reagent_verdant_heart" to 2),
            sovereignPinPool = listOf("pin_sovereign_balance", "pin_sovereign_death", "pin_sovereign_storm", "pin_sovereign_fire"),
            rewardBadgeId = "badge_zenith_conqueror"
        )
    )

    fun getGauntlet(id: String): GauntletDef? = gauntletCatalog.firstOrNull { it.id == id }

    // === DAILY BOSS BOUNTIES ===
    data class DailyBountyDef(
        val id: String,
        val title: String,
        val targetEnemyId: String,
        val targetZone: SpiralZone,
        val rewardXp: Int,
        val rewardGold: Int,
        val rewardReagentId: String,
        val rewardReagentCount: Int
    )

    val dailyBountiesCatalog: List<DailyBountyDef> = listOf(
        DailyBountyDef("bounty_tidecaller", "Hunt: Abyssal Tidecaller", "kraken_cultist", SpiralZone.TRITON_AVENUE, 260, 240, "reagent_abyssal_pearl", 2),
        DailyBountyDef("bounty_colossus", "Hunt: Obsidian Colossus", "obsidian_knight", SpiralZone.EMBER_FORGE, 340, 320, "reagent_astral_ember", 2),
        DailyBountyDef("bounty_archon", "Hunt: Boreal Archon", "frost_monarch", SpiralZone.GLACIER_SPIRE, 420, 390, "reagent_chronos_cog", 2),
        DailyBountyDef("bounty_wyrm", "Hunt: Eclipse Wyrm", "void_dragon", SpiralZone.SUNKEN_SANCTUM, 520, 480, "reagent_wyrm_scale", 2),
        DailyBountyDef("bounty_mossback", "Hunt: Elder Mossback", "mossback_golem", SpiralZone.VERDANT_CANOPY, 600, 540, "reagent_verdant_heart", 2),
        DailyBountyDef("bounty_overlord", "Hunt: Clockwork Overlord", "clockwork_overlord", SpiralZone.CLOCKWORK_FOUNDRY, 680, 620, "reagent_chronos_cog", 3),
        DailyBountyDef("bounty_lich", "Hunt: Dread Lich", "dread_lich", SpiralZone.SHADOWFEN_NECROPOLIS, 780, 720, "reagent_wyrm_scale", 3),
        DailyBountyDef("bounty_leviathan", "Hunt: Storm Leviathan", "storm_leviathan", SpiralZone.THUNDER_ARCHIPELAGO, 880, 800, "reagent_abyssal_pearl", 3),
        DailyBountyDef("bounty_titan", "Hunt: Celestial Titan", "celestial_titan", SpiralZone.ASTRAL_NEXUS, 1050, 960, "reagent_wyrm_scale", 3)
    )

    fun utcTodayString(): String {
        val fmt = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).apply {
            timeZone = java.util.TimeZone.getTimeZone("UTC")
        }
        return fmt.format(java.util.Date())
    }

    fun dailyBountiesForDate(utcDate: String = utcTodayString()): List<DailyBountyDef> {
        val seed = kotlin.math.abs(utcDate.hashCode())
        val size = dailyBountiesCatalog.size
        val picked = linkedSetOf<Int>()
        var step = 0
        while (picked.size < 3 && step < size * 2) {
            picked.add((seed + step * 3) % size)
            step += 1
        }
        return picked.map { dailyBountiesCatalog[it] }
    }
}
