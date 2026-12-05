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
    WEAKNESS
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
    val description: String,
    val unlockLevel: Int = 1,
    val tuitionCost: Int = 100
)

enum class GearRarity(val label: String) {
    COMMON("Standard"),
    RARE("Rare"),
    EPIC("Epic Relic"),
    MYTHIC("Mythic Drop")
}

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
    val dropSourceHint: String = ""
)

enum class GearSlot { HAT, ROBE, WAND, PET }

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
    val rewardSpellId: String? = null
)

object SpellCatalog {
    val allSpells: List<SpellDef> = listOf(
        // FIRE
        SpellDef("fire_cat", "Cinder Lynx", MagicSchool.FIRE, 1, 75, SpellKind.DAMAGE, 85, 125, description = "85-125 Fire damage to 1 enemy.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("fire_elf", "Ember Sprite", MagicSchool.FIRE, 2, 75, SpellKind.DOT, 55, 65, dotPerTick = 45, ticks = 3, description = "55-65 Fire + 135 over 3 rounds.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("fire_blade", "Pyre Blade", MagicSchool.FIRE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.FIRE, description = "+35% to next Fire spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("fire_trap", "Cinder Trap", MagicSchool.FIRE, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.FIRE, description = "+30% to next Fire hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("sunbird", "Solar Phoenix", MagicSchool.FIRE, 3, 75, SpellKind.DAMAGE, 295, 355, description = "295-355 Fire damage.", unlockLevel = 2, tuitionCost = 160),
        SpellDef("meteor_strike", "Starfall Meteor", MagicSchool.FIRE, 4, 75, SpellKind.AOE_DAMAGE, 305, 345, description = "305-345 Fire damage to all enemies.", unlockLevel = 4, tuitionCost = 220),
        SpellDef("hephaestus", "Pyre Wyrm", MagicSchool.FIRE, 5, 75, SpellKind.DOT, 210, 250, dotPerTick = 90, ticks = 3, description = "210-250 Fire + 270 over 3 rounds.", unlockLevel = 5, tuitionCost = 290),
        SpellDef("fire_dragon", "Magma Dragon", MagicSchool.FIRE, 7, 75, SpellKind.AOE_DAMAGE, 520, 600, description = "520-600 Fire damage to all enemies.", unlockLevel = 6, tuitionCost = 380),

        // ICE
        SpellDef("frost_beetle", "Rime Scarab", MagicSchool.ICE, 1, 80, SpellKind.DAMAGE, 70, 110, description = "70-110 Ice damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("tower_shield", "Aegis Ward", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 50, description = "-50% to next incoming attack.", unlockLevel = 1, tuitionCost = 120),
        SpellDef("ice_blade", "Glacier Blade", MagicSchool.ICE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.ICE, description = "+35% to next Ice spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("ice_trap", "Frost Trap", MagicSchool.ICE, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.ICE, description = "+30% to next Ice hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("evil_snowman", "Frost Golem", MagicSchool.ICE, 3, 80, SpellKind.DAMAGE, 240, 300, description = "240-300 Ice damage.", unlockLevel = 2, tuitionCost = 160),
        SpellDef("blizzard", "Hailstorm", MagicSchool.ICE, 4, 80, SpellKind.AOE_DAMAGE, 250, 290, description = "250-290 Ice damage to all enemies.", unlockLevel = 4, tuitionCost = 220),
        SpellDef("ice_wyvern", "Glacier Wyvern", MagicSchool.ICE, 5, 80, SpellKind.DAMAGE, 390, 460, description = "390-460 Ice damage.", unlockLevel = 5, tuitionCost = 280),
        SpellDef("frost_giant", "Boreal Titan", MagicSchool.ICE, 7, 80, SpellKind.AOE_DAMAGE, 440, 500, description = "440-500 Ice damage to all enemies.", unlockLevel = 6, tuitionCost = 380),

        // STORM
        SpellDef("thunder_snake", "Volt Serpent", MagicSchool.STORM, 1, 70, SpellKind.DAMAGE, 105, 145, description = "105-145 Storm damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("storm_blade", "Tempest Blade", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.STORM, description = "+35% to next Storm spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("storm_trap", "Spark Trap", MagicSchool.STORM, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.STORM, description = "+30% to next Storm hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("lightning_bats", "Spark Wing", MagicSchool.STORM, 2, 70, SpellKind.DAMAGE, 245, 285, description = "245-285 Storm damage.", unlockLevel = 1, tuitionCost = 120),
        SpellDef("storm_shark", "Riptide Drake", MagicSchool.STORM, 3, 70, SpellKind.DAMAGE, 375, 435, description = "375-435 Storm damage.", unlockLevel = 2, tuitionCost = 170),
        SpellDef("tempest", "Maelstrom", MagicSchool.STORM, 4, 70, SpellKind.AOE_DAMAGE, 320, 360, description = "320-360 Storm damage to all enemies.", unlockLevel = 4, tuitionCost = 230),
        SpellDef("kraken", "Abyssal Kraken", MagicSchool.STORM, 5, 70, SpellKind.DAMAGE, 520, 600, description = "520-600 Storm damage.", unlockLevel = 5, tuitionCost = 300),
        SpellDef("storm_lord", "Thunder Sovereign", MagicSchool.STORM, 7, 70, SpellKind.AOE_DAMAGE, 590, 660, description = "590-660 Storm damage to all enemies.", unlockLevel = 6, tuitionCost = 400),

        // MYTH
        SpellDef("blood_bat", "Rune Fang", MagicSchool.MYTH, 1, 80, SpellKind.DAMAGE, 80, 120, description = "80-120 Myth damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("myth_blade", "Fable Blade", MagicSchool.MYTH, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.MYTH, description = "+35% to next Myth spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("myth_trap", "Rune Trap", MagicSchool.MYTH, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.MYTH, description = "+30% to next Myth hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("troll", "Stone Troll", MagicSchool.MYTH, 2, 80, SpellKind.DAMAGE, 175, 215, description = "175-215 Myth damage.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("cyclops", "One-Eyed Titan", MagicSchool.MYTH, 3, 80, SpellKind.DAMAGE, 265, 325, description = "265-325 Myth damage.", unlockLevel = 2, tuitionCost = 160),
        SpellDef("humongofrog", "Titan Toad", MagicSchool.MYTH, 4, 80, SpellKind.AOE_DAMAGE, 265, 325, description = "265-325 Myth damage to all enemies.", unlockLevel = 4, tuitionCost = 220),
        SpellDef("minotaur", "Labyrinth Bull", MagicSchool.MYTH, 5, 80, SpellKind.DAMAGE, 440, 510, description = "440-510 Myth damage.", unlockLevel = 5, tuitionCost = 290),
        SpellDef("orthrus", "Twin-Fanged Cerberus", MagicSchool.MYTH, 7, 80, SpellKind.AOE_DAMAGE, 490, 550, description = "490-550 Myth damage to all enemies.", unlockLevel = 6, tuitionCost = 380),

        // LIFE
        SpellDef("imp", "Brambleling", MagicSchool.LIFE, 1, 90, SpellKind.DAMAGE, 65, 105, description = "65-105 Life damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("sprite", "Dewdrop", MagicSchool.LIFE, 1, 100, SpellKind.HOT, 50, 50, dotPerTick = 70, ticks = 3, description = "Heal 50 + 210 over 3 rounds.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("life_blade", "Verdant Blade", MagicSchool.LIFE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.LIFE, description = "+35% to next Life spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("life_trap", "Briar Trap", MagicSchool.LIFE, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.LIFE, description = "+30% to next Life hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("leprechaun", "Clover Warden", MagicSchool.LIFE, 2, 90, SpellKind.DAMAGE, 155, 195, description = "155-195 Life damage.", unlockLevel = 1, tuitionCost = 115),
        SpellDef("seraph", "Radiant Angel", MagicSchool.LIFE, 4, 90, SpellKind.DAMAGE, 330, 390, description = "330-390 Life damage.", unlockLevel = 3, tuitionCost = 210),
        SpellDef("satyr", "Sylvan Blessing", MagicSchool.LIFE, 4, 100, SpellKind.HEAL, 620, 620, description = "Restore 620 Health.", unlockLevel = 4, tuitionCost = 250),
        SpellDef("centaur", "Starwood Centaur", MagicSchool.LIFE, 5, 90, SpellKind.DAMAGE, 390, 460, description = "390-460 Life damage.", unlockLevel = 5, tuitionCost = 290),
        SpellDef("forest_lord", "Elder Grove Warden", MagicSchool.LIFE, 7, 90, SpellKind.AOE_DAMAGE, 450, 510, description = "450-510 Life damage to all enemies.", unlockLevel = 6, tuitionCost = 380),

        // DEATH
        SpellDef("dark_sprite", "Umbral Wisp", MagicSchool.DEATH, 1, 85, SpellKind.DAMAGE, 75, 115, description = "75-115 Death damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("death_blade", "Dusk Blade", MagicSchool.DEATH, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.DEATH, description = "+35% to next Death spell.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("death_trap", "Gloom Trap", MagicSchool.DEATH, 0, 100, SpellKind.TRAP, modifierPercent = 30, targetSchool = MagicSchool.DEATH, description = "+30% to next Death hit on target.", unlockLevel = 2, tuitionCost = 120),
        SpellDef("ghoul", "Graveclaw", MagicSchool.DEATH, 2, 85, SpellKind.DRAIN, 160, 160, description = "160 Death damage, heal 50%.", unlockLevel = 1, tuitionCost = 120),
        SpellDef("feint", "Hex Gambit", MagicSchool.DEATH, 1, 100, SpellKind.TRAP, modifierPercent = 70, selfTrapPercent = 30, description = "+70% trap on enemy, +30% on self.", unlockLevel = 2, tuitionCost = 180),
        SpellDef("vampire", "Crimson Leech", MagicSchool.DEATH, 4, 85, SpellKind.DRAIN, 325, 325, description = "325 Death damage, heal 50%.", unlockLevel = 3, tuitionCost = 220),
        SpellDef("wraith", "Soul Reaper", MagicSchool.DEATH, 5, 85, SpellKind.DRAIN, 440, 440, description = "440 Death damage, heal 50%.", unlockLevel = 5, tuitionCost = 300),
        SpellDef("scarecrow", "Harvest Specter", MagicSchool.DEATH, 7, 85, SpellKind.DRAIN, 520, 520, description = "520 Death damage, heal 50%.", unlockLevel = 6, tuitionCost = 390),

        // BALANCE
        SpellDef("scarab", "Dune Beetle", MagicSchool.BALANCE, 1, 85, SpellKind.DAMAGE, 75, 115, description = "75-115 Balance damage.", unlockLevel = 1, tuitionCost = 80),
        SpellDef("balance_blade", "Prism Blade", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 25, targetSchool = null, description = "+25% to next attack of any school.", unlockLevel = 1, tuitionCost = 110),
        SpellDef("weakness", "Enfeeble", MagicSchool.BALANCE, 0, 100, SpellKind.WEAKNESS, modifierPercent = 25, description = "-25% to enemy's next attack.", unlockLevel = 1, tuitionCost = 100),
        SpellDef("hex", "Astral Curse", MagicSchool.BALANCE, 1, 100, SpellKind.TRAP, modifierPercent = 35, targetSchool = null, description = "+35% trap for any school on target.", unlockLevel = 2, tuitionCost = 150),
        SpellDef("scorpion", "Gilded Scorpion", MagicSchool.BALANCE, 2, 85, SpellKind.DAMAGE, 175, 215, description = "175-215 Balance damage.", unlockLevel = 1, tuitionCost = 115),
        SpellDef("sandstorm", "Dune Tempest", MagicSchool.BALANCE, 4, 85, SpellKind.AOE_DAMAGE, 265, 305, description = "265-305 Balance damage to all enemies.", unlockLevel = 3, tuitionCost = 220),
        SpellDef("hydra", "Triad Hydra", MagicSchool.BALANCE, 6, 85, SpellKind.DAMAGE, 510, 570, description = "510-570 Balance damage.", unlockLevel = 5, tuitionCost = 310),
        SpellDef("ra", "Solar Sovereign", MagicSchool.BALANCE, 7, 85, SpellKind.AOE_DAMAGE, 460, 530, description = "460-530 Balance damage to all enemies.", unlockLevel = 6, tuitionCost = 390),

        // TRADABLE TREASURE CARDS (TC)
        SpellDef("tc_feint", "Hex Gambit TC", MagicSchool.DEATH, 1, 100, SpellKind.TRAP, modifierPercent = 75, selfTrapPercent = 25, isTreasureCard = true, description = "+75% trap on target, +25% on self."),
        SpellDef("tc_meteor", "Starfall Meteor TC", MagicSchool.FIRE, 4, 85, SpellKind.AOE_DAMAGE, 340, 380, isTreasureCard = true, description = "340-380 Fire damage to all enemies."),
        SpellDef("tc_tower_shield", "Aegis Ward TC", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 55, isTreasureCard = true, description = "-55% to next incoming attack."),
        SpellDef("tc_satyr", "Sylvan Blessing TC", MagicSchool.LIFE, 4, 100, SpellKind.HEAL, 680, 680, isTreasureCard = true, description = "Restore 680 Health."),
        SpellDef("tc_storm_blade", "Tempest Blade TC", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.STORM, isTreasureCard = true, description = "+45% to next Storm spell."),
        SpellDef("tc_kraken", "Leviathan Bolt TC", MagicSchool.STORM, 4, 80, SpellKind.DAMAGE, 520, 580, isTreasureCard = true, description = "520-580 Storm damage to 1 enemy."),
        SpellDef("tc_balance_blade", "Prism Blade TC", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 30, targetSchool = null, isTreasureCard = true, description = "+30% to next attack of any school."),
        SpellDef("tc_vampire", "Crimson Leech TC", MagicSchool.DEATH, 4, 90, SpellKind.DRAIN, 360, 360, isTreasureCard = true, description = "360 Death damage, heal 50%."),
        SpellDef("tc_dragon_ember", "Magma Dragon TC", MagicSchool.FIRE, 7, 85, SpellKind.AOE_DAMAGE, 580, 640, isTreasureCard = true, description = "580-640 Fire damage to all enemies."),
        SpellDef("tc_frost_giant", "Boreal Titan TC", MagicSchool.ICE, 7, 88, SpellKind.AOE_DAMAGE, 490, 550, isTreasureCard = true, description = "490-550 Ice damage to all enemies."),
        SpellDef("tc_judgment", "Astral Judgment TC", MagicSchool.BALANCE, 6, 90, SpellKind.DAMAGE, 560, 640, isTreasureCard = true, description = "560-640 Balance damage to 1 enemy."),
        SpellDef("tc_scarecrow", "Harvest Specter TC", MagicSchool.DEATH, 7, 90, SpellKind.DRAIN, 570, 570, isTreasureCard = true, description = "570 Death damage, heal 50%.")
    )

    private val byId = allSpells.associateBy { it.id }

    fun getSpell(id: String): SpellDef = byId[id] ?: allSpells.first()

    val trainableSpells: List<SpellDef> = allSpells.filter { !it.isTreasureCard }

    val treasureCards: List<SpellDef> = allSpells.filter { it.isTreasureCard }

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
        // Hats (Shop + Drop-Exclusive Relics)
        GearItem("hat_apprentice", "Starfall Novice Cowl", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 40, accuracyBonus = 3, goldCost = 0, description = "Standard academy initiate hat."),
        GearItem("hat_frostguard", "Glacierpeak Bastion Helm", GearSlot.HAT, MagicSchool.ICE, hpBonus = 220, accuracyBonus = 5, goldCost = 350, description = "+220 HP, +5% Accuracy.", rarity = GearRarity.RARE),
        GearItem("hat_gloom_hood", "Gloomweaver Shadow Hood", GearSlot.HAT, MagicSchool.DEATH, hpBonus = 190, manaBonus = 20, powerPipBonus = 8, accuracyBonus = 7, damageBonus = 12, description = "+190 HP, +20 Mana, +8% PP, +7% Acc, +12% Dmg.", isDropOnly = true, rarity = GearRarity.EPIC, dropSourceHint = "Drops from Gloom Pixie & Blighted Husk"),
        GearItem("hat_archmage", "Astral Sovereign Crown", GearSlot.HAT, MagicSchool.STORM, hpBonus = 140, powerPipBonus = 10, accuracyBonus = 6, damageBonus = 10, goldCost = 450, description = "+140 HP, +10% Power Pip, +6% Acc, +10% Dmg.", rarity = GearRarity.RARE),
        GearItem("hat_emberforge", "Pyresteel Warhelm", GearSlot.HAT, MagicSchool.FIRE, hpBonus = 280, powerPipBonus = 12, accuracyBonus = 8, damageBonus = 16, goldCost = 780, description = "+280 HP, +12% Power Pip, +8% Acc, +16% Dmg.", rarity = GearRarity.RARE),
        GearItem("hat_boreal", "Boreal Diamond Coronet", GearSlot.HAT, MagicSchool.ICE, hpBonus = 360, manaBonus = 40, powerPipBonus = 14, accuracyBonus = 10, damageBonus = 14, goldCost = 980, description = "+360 HP, +40 Mana, +14% PP, +10% Acc, +14% Dmg.", rarity = GearRarity.EPIC),
        GearItem("hat_celestial", "Astral Eclipse Diadem", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 420, manaBonus = 60, powerPipBonus = 20, accuracyBonus = 14, damageBonus = 22, goldCost = 1450, description = "+420 HP, +60 Mana, +20% PP, +14% Acc, +22% Dmg.", rarity = GearRarity.EPIC),
        GearItem("hat_boreal_crown", "Archon's Permafrost Crown", GearSlot.HAT, MagicSchool.ICE, hpBonus = 480, manaBonus = 75, powerPipBonus = 23, accuracyBonus = 16, damageBonus = 26, description = "+480 HP, +75 Mana, +23% PP, +16% Acc, +26% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Boreal Archon & Rime Stalker"),
        GearItem("hat_wyrmcrest", "Eclipse Wyrmcrest Helm", GearSlot.HAT, MagicSchool.DEATH, hpBonus = 560, manaBonus = 90, powerPipBonus = 26, accuracyBonus = 18, damageBonus = 30, description = "+560 HP, +90 Mana, +26% PP, +18% Acc, +30% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm"),

        // Robes (Shop + Drop-Exclusive Relics)
        GearItem("robe_apprentice", "Astral Initiate Mantle", GearSlot.ROBE, MagicSchool.BALANCE, hpBonus = 60, manaBonus = 15, goldCost = 0, description = "Woven arcane school tunic."),
        GearItem("robe_sunfire", "Cinderforge Flame Tunic", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 175, accuracyBonus = 8, damageBonus = 12, goldCost = 420, description = "+175 HP, +8% Acc, +12% Dmg.", rarity = GearRarity.RARE),
        GearItem("robe_duelist", "Morvath's Dusk Vestment", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 210, powerPipBonus = 12, damageBonus = 15, goldCost = 600, description = "+210 HP, +12% Power Pip, +15% Damage.", rarity = GearRarity.RARE),
        GearItem("robe_emberforge", "Volcanic Ashplate Coat", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 320, manaBonus = 30, powerPipBonus = 14, damageBonus = 18, goldCost = 880, description = "+320 HP, +30 Mana, +14% PP, +18% Dmg.", rarity = GearRarity.RARE),
        GearItem("robe_obsidian_plate", "Obsidian Colossus Mantle", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 410, manaBonus = 50, powerPipBonus = 18, accuracyBonus = 10, damageBonus = 22, description = "+410 HP, +50 Mana, +18% PP, +10% Acc, +22% Dmg.", isDropOnly = true, rarity = GearRarity.EPIC, dropSourceHint = "Drops from Obsidian Colossus & Cinder Hound"),
        GearItem("robe_glacier", "Glacierborn Aegis Mail", GearSlot.ROBE, MagicSchool.ICE, hpBonus = 450, manaBonus = 45, powerPipBonus = 16, accuracyBonus = 10, damageBonus = 16, goldCost = 1100, description = "+450 HP, +45 Mana, +16% PP, +10% Acc, +16% Dmg.", rarity = GearRarity.EPIC),
        GearItem("robe_celestial", "Starweaver Astral Regalia", GearSlot.ROBE, MagicSchool.MYTH, hpBonus = 520, manaBonus = 70, powerPipBonus = 22, accuracyBonus = 12, damageBonus = 25, goldCost = 1650, description = "+520 HP, +70 Mana, +22% PP, +12% Acc, +25% Dmg.", rarity = GearRarity.EPIC),
        GearItem("robe_eclipse_shroud", "Wyrmscale Eclipse Shroud", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 650, manaBonus = 90, powerPipBonus = 26, accuracyBonus = 16, damageBonus = 32, description = "+650 HP, +90 Mana, +26% PP, +16% Acc, +32% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm & Starforged Sentinel"),

        // Wands (Shop + Drop-Exclusive Relics)
        GearItem("wand_ember", "Apprentice Spark Staff", GearSlot.WAND, MagicSchool.FIRE, manaBonus = 10, powerPipBonus = 5, goldCost = 0, description = "Grants +5% Power Pip chance."),
        GearItem("wand_jade", "Jade Blossom Rod", GearSlot.WAND, MagicSchool.LIFE, hpBonus = 90, accuracyBonus = 10, powerPipBonus = 10, goldCost = 400, description = "+90 HP, +10% Acc, +10% Power Pip.", rarity = GearRarity.RARE),
        GearItem("wand_skyiron", "Aetherforged Spear", GearSlot.WAND, MagicSchool.MYTH, hpBonus = 50, powerPipBonus = 15, damageBonus = 15, goldCost = 520, description = "+50 HP, +15% Power Pip, +15% Spell Damage.", rarity = GearRarity.RARE),
        GearItem("wand_tidecaller", "Tidecaller's Storm Trident", GearSlot.WAND, MagicSchool.STORM, hpBonus = 150, manaBonus = 35, powerPipBonus = 18, accuracyBonus = 12, damageBonus = 20, description = "+150 HP, +35 Mana, +18% PP, +12% Acc, +20% Dmg.", isDropOnly = true, rarity = GearRarity.EPIC, dropSourceHint = "Drops from Abyssal Tidecaller"),
        GearItem("wand_obsidian", "Obsidian Ember Scepter", GearSlot.WAND, MagicSchool.FIRE, hpBonus = 110, manaBonus = 30, powerPipBonus = 18, accuracyBonus = 8, damageBonus = 20, goldCost = 820, description = "+110 HP, +30 Mana, +18% PP, +8% Acc, +20% Dmg.", rarity = GearRarity.EPIC),
        GearItem("wand_frost", "Glacierheart Crystal Rod", GearSlot.WAND, MagicSchool.ICE, hpBonus = 160, manaBonus = 40, powerPipBonus = 20, accuracyBonus = 12, damageBonus = 18, goldCost = 1050, description = "+160 HP, +40 Mana, +20% PP, +12% Acc, +18% Dmg.", rarity = GearRarity.EPIC),
        GearItem("wand_eclipse", "Celestial Void Staff", GearSlot.WAND, MagicSchool.DEATH, hpBonus = 200, manaBonus = 60, powerPipBonus = 25, accuracyBonus = 15, damageBonus = 26, goldCost = 1580, description = "+200 HP, +60 Mana, +25% PP, +15% Acc, +26% Dmg.", rarity = GearRarity.EPIC),
        GearItem("wand_starforged", "Starforged Astrolabe Rod", GearSlot.WAND, MagicSchool.BALANCE, hpBonus = 250, manaBonus = 70, powerPipBonus = 27, accuracyBonus = 16, damageBonus = 29, description = "+250 HP, +70 Mana, +27% PP, +16% Acc, +29% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Starforged Sentinel"),
        GearItem("wand_astral_eclipse", "Eclipse Wyrmfang Staff", GearSlot.WAND, MagicSchool.STORM, hpBonus = 290, manaBonus = 85, powerPipBonus = 30, accuracyBonus = 18, damageBonus = 34, description = "+290 HP, +85 Mana, +30% PP, +18% Acc, +34% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm"),

        // Pets (Shop + Drop-Exclusive Companions)
        GearItem("pet_imp", "Emberling Familiar", GearSlot.PET, MagicSchool.FIRE, hpBonus = 30, accuracyBonus = 3, goldCost = 0, description = "Loyal academy familiar."),
        GearItem("pet_fennec", "Starlight Fox", GearSlot.PET, MagicSchool.STORM, hpBonus = 70, accuracyBonus = 8, damageBonus = 12, goldCost = 460, description = "+70 HP, +8% Acc, +12% Damage.", rarity = GearRarity.RARE),
        GearItem("pet_enchanted", "Clockwork Armament", GearSlot.PET, MagicSchool.BALANCE, hpBonus = 90, powerPipBonus = 10, damageBonus = 8, goldCost = 480, description = "+90 HP, +10% Power Pip, +8% Damage.", rarity = GearRarity.RARE),
        GearItem("pet_phoenix", "Sunburst Phoenix Chick", GearSlot.PET, MagicSchool.FIRE, hpBonus = 140, powerPipBonus = 12, accuracyBonus = 10, damageBonus = 16, goldCost = 850, description = "+140 HP, +12% PP, +10% Acc, +16% Dmg.", rarity = GearRarity.EPIC),
        GearItem("pet_yeti", "Frostpaw Cub", GearSlot.PET, MagicSchool.ICE, hpBonus = 210, manaBonus = 35, powerPipBonus = 14, accuracyBonus = 10, damageBonus = 14, goldCost = 1020, description = "+210 HP, +35 Mana, +14% PP, +10% Acc, +14% Dmg.", rarity = GearRarity.EPIC),
        GearItem("pet_wyrm", "Astral Star-Wyrm", GearSlot.PET, MagicSchool.DEATH, hpBonus = 240, manaBonus = 50, powerPipBonus = 18, accuracyBonus = 12, damageBonus = 20, goldCost = 1500, description = "+240 HP, +50 Mana, +18% PP, +12% Acc, +20% Dmg.", rarity = GearRarity.EPIC),
        GearItem("pet_frost_spirit", "Boreal Ice Sprite", GearSlot.PET, MagicSchool.ICE, hpBonus = 270, manaBonus = 60, powerPipBonus = 20, accuracyBonus = 14, damageBonus = 23, description = "+270 HP, +60 Mana, +20% PP, +14% Acc, +23% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Boreal Archon & Rime Stalker"),
        GearItem("pet_star_dragon", "Celestial Mini-Wyrm", GearSlot.PET, MagicSchool.MYTH, hpBonus = 320, manaBonus = 80, powerPipBonus = 24, accuracyBonus = 16, damageBonus = 28, description = "+320 HP, +80 Mana, +24% PP, +16% Acc, +28% Dmg.", isDropOnly = true, rarity = GearRarity.MYTHIC, dropSourceHint = "Drops from Eclipse Wyrm")
    )

    fun getGear(id: String): GearItem = gearCatalog.firstOrNull { it.id == id } ?: gearCatalog.first()

    val quests: List<QuestDef> = listOf(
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
            rewardTcId = "tc_feint"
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
            rewardSpellId = "hex"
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
            rewardTcId = "tc_meteor",
            rewardSpellId = "fire_trap"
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
            rewardSpellId = "hephaestus"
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
            rewardTcId = "tc_tower_shield",
            rewardSpellId = "ice_trap"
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
            rewardTcId = "tc_frost_giant",
            rewardSpellId = "ice_wyvern"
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
            rewardTcId = "tc_judgment",
            rewardSpellId = "hydra"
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
            rewardTcId = "tc_scarecrow",
            rewardSpellId = "scarecrow"
        )
    )
}
