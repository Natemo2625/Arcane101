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
    val unlockLevel: Int = 1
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
    val description: String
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
    val rewardTcId: String? = null
)

object SpellCatalog {
    val allSpells: List<SpellDef> = listOf(
        // FIRE
        SpellDef("fire_cat", "Cinder Lynx", MagicSchool.FIRE, 1, 75, SpellKind.DAMAGE, 85, 125, description = "85-125 Fire damage to 1 enemy.", unlockLevel = 1),
        SpellDef("fire_elf", "Ember Sprite", MagicSchool.FIRE, 2, 75, SpellKind.DOT, 55, 65, dotPerTick = 45, ticks = 3, description = "55-65 Fire + 135 over 3 rounds.", unlockLevel = 1),
        SpellDef("fire_blade", "Pyre Blade", MagicSchool.FIRE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.FIRE, description = "+35% to next Fire spell.", unlockLevel = 1),
        SpellDef("sunbird", "Solar Phoenix", MagicSchool.FIRE, 3, 75, SpellKind.DAMAGE, 295, 355, description = "295-355 Fire damage.", unlockLevel = 2),
        SpellDef("meteor_strike", "Starfall Meteor", MagicSchool.FIRE, 4, 75, SpellKind.AOE_DAMAGE, 305, 345, description = "305-345 Fire damage to all enemies.", unlockLevel = 4),

        // ICE
        SpellDef("frost_beetle", "Rime Scarab", MagicSchool.ICE, 1, 80, SpellKind.DAMAGE, 70, 110, description = "70-110 Ice damage.", unlockLevel = 1),
        SpellDef("tower_shield", "Aegis Ward", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 50, description = "-50% to next incoming attack.", unlockLevel = 1),
        SpellDef("ice_blade", "Glacier Blade", MagicSchool.ICE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.ICE, description = "+35% to next Ice spell.", unlockLevel = 1),
        SpellDef("evil_snowman", "Frost Golem", MagicSchool.ICE, 3, 80, SpellKind.DAMAGE, 240, 300, description = "240-300 Ice damage.", unlockLevel = 2),
        SpellDef("blizzard", "Hailstorm", MagicSchool.ICE, 4, 80, SpellKind.AOE_DAMAGE, 250, 290, description = "250-290 Ice damage to all enemies.", unlockLevel = 4),

        // STORM
        SpellDef("thunder_snake", "Volt Serpent", MagicSchool.STORM, 1, 70, SpellKind.DAMAGE, 105, 145, description = "105-145 Storm damage.", unlockLevel = 1),
        SpellDef("storm_blade", "Tempest Blade", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.STORM, description = "+35% to next Storm spell.", unlockLevel = 1),
        SpellDef("lightning_bats", "Spark Wing", MagicSchool.STORM, 2, 70, SpellKind.DAMAGE, 245, 285, description = "245-285 Storm damage.", unlockLevel = 1),
        SpellDef("storm_shark", "Riptide Drake", MagicSchool.STORM, 3, 70, SpellKind.DAMAGE, 375, 435, description = "375-435 Storm damage.", unlockLevel = 2),
        SpellDef("tempest", "Maelstrom", MagicSchool.STORM, 4, 70, SpellKind.AOE_DAMAGE, 320, 360, description = "320-360 Storm damage to all enemies.", unlockLevel = 4),

        // MYTH
        SpellDef("blood_bat", "Rune Fang", MagicSchool.MYTH, 1, 80, SpellKind.DAMAGE, 80, 120, description = "80-120 Myth damage.", unlockLevel = 1),
        SpellDef("myth_blade", "Fable Blade", MagicSchool.MYTH, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.MYTH, description = "+35% to next Myth spell.", unlockLevel = 1),
        SpellDef("troll", "Stone Troll", MagicSchool.MYTH, 2, 80, SpellKind.DAMAGE, 175, 215, description = "175-215 Myth damage.", unlockLevel = 1),
        SpellDef("cyclops", "One-Eyed Titan", MagicSchool.MYTH, 3, 80, SpellKind.DAMAGE, 265, 325, description = "265-325 Myth damage.", unlockLevel = 2),
        SpellDef("humongofrog", "Titan Toad", MagicSchool.MYTH, 4, 80, SpellKind.AOE_DAMAGE, 265, 325, description = "265-325 Myth damage to all enemies.", unlockLevel = 4),

        // LIFE
        SpellDef("imp", "Brambleling", MagicSchool.LIFE, 1, 90, SpellKind.DAMAGE, 65, 105, description = "65-105 Life damage.", unlockLevel = 1),
        SpellDef("sprite", "Dewdrop", MagicSchool.LIFE, 1, 100, SpellKind.HOT, 50, 50, dotPerTick = 70, ticks = 3, description = "Heal 50 + 210 over 3 rounds.", unlockLevel = 1),
        SpellDef("life_blade", "Verdant Blade", MagicSchool.LIFE, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.LIFE, description = "+35% to next Life spell.", unlockLevel = 1),
        SpellDef("leprechaun", "Clover Warden", MagicSchool.LIFE, 2, 90, SpellKind.DAMAGE, 155, 195, description = "155-195 Life damage.", unlockLevel = 1),
        SpellDef("seraph", "Radiant Angel", MagicSchool.LIFE, 4, 90, SpellKind.DAMAGE, 330, 390, description = "330-390 Life damage.", unlockLevel = 3),
        SpellDef("satyr", "Sylvan Blessing", MagicSchool.LIFE, 4, 100, SpellKind.HEAL, 620, 620, description = "Restore 620 Health.", unlockLevel = 4),

        // DEATH
        SpellDef("dark_sprite", "Umbral Wisp", MagicSchool.DEATH, 1, 85, SpellKind.DAMAGE, 75, 115, description = "75-115 Death damage.", unlockLevel = 1),
        SpellDef("death_blade", "Dusk Blade", MagicSchool.DEATH, 0, 100, SpellKind.BLADE, modifierPercent = 35, targetSchool = MagicSchool.DEATH, description = "+35% to next Death spell.", unlockLevel = 1),
        SpellDef("ghoul", "Graveclaw", MagicSchool.DEATH, 2, 85, SpellKind.DRAIN, 160, 160, description = "160 Death damage, heal 50%.", unlockLevel = 1),
        SpellDef("feint", "Hex Gambit", MagicSchool.DEATH, 1, 100, SpellKind.TRAP, modifierPercent = 70, selfTrapPercent = 30, description = "+70% trap on enemy, +30% on self.", unlockLevel = 2),
        SpellDef("vampire", "Crimson Leech", MagicSchool.DEATH, 4, 85, SpellKind.DRAIN, 325, 325, description = "325 Death damage, heal 50%.", unlockLevel = 3),

        // BALANCE
        SpellDef("scarab", "Dune Beetle", MagicSchool.BALANCE, 1, 85, SpellKind.DAMAGE, 75, 115, description = "75-115 Balance damage.", unlockLevel = 1),
        SpellDef("balance_blade", "Prism Blade", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 25, targetSchool = null, description = "+25% to next attack of any school.", unlockLevel = 1),
        SpellDef("weakness", "Enfeeble", MagicSchool.BALANCE, 0, 100, SpellKind.WEAKNESS, modifierPercent = 25, description = "-25% to enemy's next attack.", unlockLevel = 1),
        SpellDef("scorpion", "Gilded Scorpion", MagicSchool.BALANCE, 2, 85, SpellKind.DAMAGE, 175, 215, description = "175-215 Balance damage.", unlockLevel = 1),
        SpellDef("sandstorm", "Dune Tempest", MagicSchool.BALANCE, 4, 85, SpellKind.AOE_DAMAGE, 265, 305, description = "265-305 Balance damage to all enemies.", unlockLevel = 3),

        // TRADABLE TREASURE CARDS (TC)
        SpellDef("tc_feint", "Hex Gambit TC", MagicSchool.DEATH, 1, 100, SpellKind.TRAP, modifierPercent = 75, selfTrapPercent = 25, isTreasureCard = true, description = "+75% trap on target, +25% on self."),
        SpellDef("tc_meteor", "Starfall Meteor TC", MagicSchool.FIRE, 4, 85, SpellKind.AOE_DAMAGE, 340, 380, isTreasureCard = true, description = "340-380 Fire damage to all enemies."),
        SpellDef("tc_tower_shield", "Aegis Ward TC", MagicSchool.ICE, 0, 100, SpellKind.SHIELD, modifierPercent = 55, isTreasureCard = true, description = "-55% to next incoming attack."),
        SpellDef("tc_satyr", "Sylvan Blessing TC", MagicSchool.LIFE, 4, 100, SpellKind.HEAL, 680, 680, isTreasureCard = true, description = "Restore 680 Health."),
        SpellDef("tc_storm_blade", "Tempest Blade TC", MagicSchool.STORM, 0, 100, SpellKind.BLADE, modifierPercent = 45, targetSchool = MagicSchool.STORM, isTreasureCard = true, description = "+45% to next Storm spell."),
        SpellDef("tc_kraken", "Leviathan Bolt TC", MagicSchool.STORM, 4, 80, SpellKind.DAMAGE, 520, 580, isTreasureCard = true, description = "520-580 Storm damage to 1 enemy."),
        SpellDef("tc_balance_blade", "Prism Blade TC", MagicSchool.BALANCE, 0, 100, SpellKind.BLADE, modifierPercent = 30, targetSchool = null, isTreasureCard = true, description = "+30% to next attack of any school."),
        SpellDef("tc_vampire", "Crimson Leech TC", MagicSchool.DEATH, 4, 90, SpellKind.DRAIN, 360, 360, isTreasureCard = true, description = "360 Death damage, heal 50%.")
    )

    private val byId = allSpells.associateBy { it.id }

    fun getSpell(id: String): SpellDef = byId[id] ?: allSpells.first()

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
        return base + listOf("balance_blade", "tower_shield", "sprite")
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
        // Hats
        GearItem("hat_apprentice", "Starfall Novice Cowl", GearSlot.HAT, MagicSchool.BALANCE, hpBonus = 40, accuracyBonus = 3, goldCost = 0, description = "Standard academy initiate hat."),
        GearItem("hat_archmage", "Astral Sovereign Crown", GearSlot.HAT, MagicSchool.STORM, hpBonus = 140, powerPipBonus = 10, accuracyBonus = 6, damageBonus = 10, goldCost = 450, description = "+140 HP, +10% Power Pip, +6% Acc, +10% Dmg."),
        GearItem("hat_frostguard", "Glacierpeak Bastion Helm", GearSlot.HAT, MagicSchool.ICE, hpBonus = 220, accuracyBonus = 5, goldCost = 350, description = "+220 HP, +5% Accuracy."),
        // Robes
        GearItem("robe_apprentice", "Astral Initiate Mantle", GearSlot.ROBE, MagicSchool.BALANCE, hpBonus = 60, manaBonus = 15, goldCost = 0, description = "Woven arcane school tunic."),
        GearItem("robe_duelist", "Morvath's Dusk Vestment", GearSlot.ROBE, MagicSchool.DEATH, hpBonus = 210, powerPipBonus = 12, damageBonus = 15, goldCost = 600, description = "+210 HP, +12% Power Pip, +15% Damage."),
        GearItem("robe_sunfire", "Cinderforge Flame Tunic", GearSlot.ROBE, MagicSchool.FIRE, hpBonus = 175, accuracyBonus = 8, damageBonus = 12, goldCost = 420, description = "+175 HP, +8% Acc, +12% Dmg."),
        // Wands
        GearItem("wand_ember", "Apprentice Spark Staff", GearSlot.WAND, MagicSchool.FIRE, manaBonus = 10, powerPipBonus = 5, goldCost = 0, description = "Grants +5% Power Pip chance."),
        GearItem("wand_skyiron", "Aetherforged Spear", GearSlot.WAND, MagicSchool.MYTH, hpBonus = 50, powerPipBonus = 15, damageBonus = 15, goldCost = 520, description = "+50 HP, +15% Power Pip, +15% Spell Damage."),
        GearItem("wand_jade", "Jade Blossom Rod", GearSlot.WAND, MagicSchool.LIFE, hpBonus = 90, accuracyBonus = 10, powerPipBonus = 10, goldCost = 400, description = "+90 HP, +10% Acc, +10% Power Pip."),
        // Pets
        GearItem("pet_imp", "Emberling Familiar", GearSlot.PET, MagicSchool.FIRE, hpBonus = 30, accuracyBonus = 3, goldCost = 0, description = "Loyal academy familiar."),
        GearItem("pet_enchanted", "Clockwork Armament", GearSlot.PET, MagicSchool.BALANCE, hpBonus = 90, powerPipBonus = 10, damageBonus = 8, goldCost = 480, description = "+90 HP, +10% Power Pip, +8% Damage."),
        GearItem("pet_fennec", "Starlight Fox", GearSlot.PET, MagicSchool.STORM, hpBonus = 70, accuracyBonus = 8, damageBonus = 12, goldCost = 460, description = "+70 HP, +8% Acc, +12% Damage.")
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
            giverName = "Orin Brassbeard",
            zoneName = "Tempest Causeway",
            targetZone = SpiralZone.TRITON_AVENUE,
            objectiveText = "Defeat the Abyssal Tidecaller guarding the storm canal tower.",
            requiredEnemyId = "kraken_cultist",
            rewardXp = 380,
            rewardGold = 400,
            rewardTcId = "tc_kraken"
        )
    )
}
