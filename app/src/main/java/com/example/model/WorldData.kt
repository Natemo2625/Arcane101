package com.example.model

enum class SpiralZone(
    val displayName: String,
    val subtitle: String,
    val skyTop: Triple<Float, Float, Float>,
    val skyBottom: Triple<Float, Float, Float>,
    val groundPrimary: Triple<Float, Float, Float>,
    val groundSecondary: Triple<Float, Float, Float>,
    val pathColor: Triple<Float, Float, Float>,
    val isPrivateEstate: Boolean = false
) {
    WIZARD_COMMONS(
        displayName = "Starfall Plaza",
        subtitle = "Heart of Starfall Academy & Grand Exchange",
        skyTop = Triple(0.06f, 0.06f, 0.22f),
        skyBottom = Triple(0.22f, 0.16f, 0.42f),
        groundPrimary = Triple(0.18f, 0.28f, 0.20f),
        groundSecondary = Triple(0.14f, 0.23f, 0.16f),
        pathColor = Triple(0.55f, 0.50f, 0.42f)
    ),
    WIZARD_DORM(
        displayName = "My Dorm & Castle",
        subtitle = "Private Wizard Estate & Trophy Hall",
        skyTop = Triple(0.08f, 0.06f, 0.18f),
        skyBottom = Triple(0.24f, 0.18f, 0.36f),
        groundPrimary = Triple(0.28f, 0.22f, 0.16f),
        groundSecondary = Triple(0.24f, 0.18f, 0.14f),
        pathColor = Triple(0.45f, 0.36f, 0.24f),
        isPrivateEstate = true
    ),
    UNICORN_WAY(
        displayName = "Silverhorn Glade",
        subtitle = "Enchanted Meadow & Duel Circles",
        skyTop = Triple(0.07f, 0.14f, 0.28f),
        skyBottom = Triple(0.24f, 0.35f, 0.45f),
        groundPrimary = Triple(0.16f, 0.36f, 0.22f),
        groundSecondary = Triple(0.12f, 0.30f, 0.18f),
        pathColor = Triple(0.62f, 0.56f, 0.45f)
    ),
    TRITON_AVENUE(
        displayName = "Tempest Causeway",
        subtitle = "Storm-Lit Canal & Boss Citadel",
        skyTop = Triple(0.05f, 0.04f, 0.16f),
        skyBottom = Triple(0.18f, 0.10f, 0.32f),
        groundPrimary = Triple(0.15f, 0.16f, 0.26f),
        groundSecondary = Triple(0.11f, 0.12f, 0.21f),
        pathColor = Triple(0.32f, 0.34f, 0.48f)
    ),
    EMBER_FORGE(
        displayName = "Emberforge Bastion",
        subtitle = "Volcanic Magma Citadels & Ash Fields",
        skyTop = Triple(0.14f, 0.04f, 0.03f),
        skyBottom = Triple(0.40f, 0.14f, 0.06f),
        groundPrimary = Triple(0.21f, 0.14f, 0.13f),
        groundSecondary = Triple(0.15f, 0.10f, 0.10f),
        pathColor = Triple(0.58f, 0.27f, 0.14f)
    ),
    GLACIER_SPIRE(
        displayName = "Frostvault Citadel",
        subtitle = "Crystal Glaciers & Boreal Keeps",
        skyTop = Triple(0.04f, 0.12f, 0.25f),
        skyBottom = Triple(0.22f, 0.44f, 0.58f),
        groundPrimary = Triple(0.56f, 0.72f, 0.85f),
        groundSecondary = Triple(0.46f, 0.63f, 0.78f),
        pathColor = Triple(0.34f, 0.52f, 0.74f)
    ),
    SUNKEN_SANCTUM(
        displayName = "Celestial Observatory",
        subtitle = "Astral Starlight Ruins & Wyrm Sanctum",
        skyTop = Triple(0.04f, 0.02f, 0.15f),
        skyBottom = Triple(0.18f, 0.10f, 0.38f),
        groundPrimary = Triple(0.18f, 0.16f, 0.32f),
        groundSecondary = Triple(0.13f, 0.11f, 0.24f),
        pathColor = Triple(0.48f, 0.43f, 0.64f)
    ),
    VERDANT_CANOPY(
        displayName = "Emerald Canopy",
        subtitle = "Ancient Jungle Ruins & Sylvan Guardians",
        skyTop = Triple(0.04f, 0.18f, 0.12f),
        skyBottom = Triple(0.16f, 0.42f, 0.28f),
        groundPrimary = Triple(0.12f, 0.36f, 0.18f),
        groundSecondary = Triple(0.09f, 0.28f, 0.14f),
        pathColor = Triple(0.48f, 0.44f, 0.28f)
    ),
    GILDED_DUNES(
        displayName = "Sunswept Dunes",
        subtitle = "Golden Sandstone Pyramids & Sphinx Trials",
        skyTop = Triple(0.24f, 0.14f, 0.06f),
        skyBottom = Triple(0.62f, 0.42f, 0.20f),
        groundPrimary = Triple(0.76f, 0.62f, 0.36f),
        groundSecondary = Triple(0.68f, 0.54f, 0.30f),
        pathColor = Triple(0.84f, 0.72f, 0.46f)
    ),
    CLOCKWORK_FOUNDRY(
        displayName = "Gearwork Foundry",
        subtitle = "Brass Clockwork Bridges & Steam Automata",
        skyTop = Triple(0.12f, 0.09f, 0.07f),
        skyBottom = Triple(0.36f, 0.26f, 0.18f),
        groundPrimary = Triple(0.24f, 0.22f, 0.24f),
        groundSecondary = Triple(0.18f, 0.16f, 0.18f),
        pathColor = Triple(0.64f, 0.48f, 0.24f)
    ),
    SHADOWFEN_NECROPOLIS(
        displayName = "Gloommarsh Keep",
        subtitle = "Haunted Mire Citadels & Dread Lich Vault",
        skyTop = Triple(0.04f, 0.05f, 0.10f),
        skyBottom = Triple(0.14f, 0.16f, 0.26f),
        groundPrimary = Triple(0.14f, 0.18f, 0.18f),
        groundSecondary = Triple(0.10f, 0.14f, 0.14f),
        pathColor = Triple(0.30f, 0.32f, 0.38f)
    ),
    THUNDER_ARCHIPELAGO(
        displayName = "Stormcrest Isles",
        subtitle = "Lightning Sea Cliffs & Leviathan Trench",
        skyTop = Triple(0.05f, 0.04f, 0.20f),
        skyBottom = Triple(0.18f, 0.16f, 0.44f),
        groundPrimary = Triple(0.14f, 0.20f, 0.34f),
        groundSecondary = Triple(0.10f, 0.15f, 0.28f),
        pathColor = Triple(0.36f, 0.44f, 0.68f)
    ),
    ASTRAL_NEXUS(
        displayName = "Aether Zenith",
        subtitle = "Endgame Cosmic Crown & Celestial Titan Arena",
        skyTop = Triple(0.03f, 0.01f, 0.12f),
        skyBottom = Triple(0.22f, 0.12f, 0.46f),
        groundPrimary = Triple(0.20f, 0.18f, 0.40f),
        groundSecondary = Triple(0.15f, 0.13f, 0.32f),
        pathColor = Triple(0.84f, 0.70f, 0.32f)
    )
}

data class WorldBuilding(
    val x: Float,
    val z: Float,
    val width: Float,
    val height: Float,
    val isTower: Boolean,
    val wallColor: Triple<Float, Float, Float>,
    val roofColor: Triple<Float, Float, Float>
)

data class WorldNpc(
    val id: String,
    val name: String,
    val role: String,
    val school: MagicSchool,
    val x: Float,
    val z: Float,
    val dialogue: String,
    val opensShop: Boolean = false,
    val opensSocial: Boolean = false,
    val opensSpellTrainer: Boolean = false,
    val opensHousing: Boolean = false,
    val appearance: WizardAppearance = WizardAppearance()
)

data class EnemyGearDrop(
    val gearId: String,
    val chancePercent: Int
)

data class EnemyBonusDrop(
    val itemId: String,
    val chancePercent: Int
)

data class EnemyTemplate(
    val id: String,
    val name: String,
    val school: MagicSchool,
    val rank: Int,
    val maxHp: Int,
    val isBoss: Boolean = false,
    val spellIds: List<String>,
    val xpReward: Int,
    val goldReward: Int,
    val tcDropId: String?,
    val gearDrops: List<EnemyGearDrop> = emptyList(),
    val furnitureDrops: List<EnemyBonusDrop> = emptyList(),
    val castleDrops: List<EnemyBonusDrop> = emptyList()
)

data class WorldEnemySpawn(
    val spawnId: String,
    val enemy: EnemyTemplate,
    val x: Float,
    val z: Float,
    val patrolRadius: Float
)

data class WorldPortal(
    val id: String,
    val label: String,
    val targetZone: SpiralZone,
    val x: Float,
    val z: Float,
    val spawnX: Float,
    val spawnZ: Float
)

data class WorldWisp(
    val id: String,
    val x: Float,
    val z: Float,
    val isHealth: Boolean
)

data class ZoneContent(
    val buildings: List<WorldBuilding>,
    val npcs: List<WorldNpc>,
    val enemies: List<WorldEnemySpawn>,
    val portals: List<WorldPortal>,
    val wisps: List<WorldWisp>
)

object WorldData {
    val enemyTemplates: Map<String, EnemyTemplate> = listOf(
        EnemyTemplate(
            id = "lost_soul",
            name = "Wandering Shade",
            school = MagicSchool.DEATH,
            rank = 1,
            maxHp = 210,
            spellIds = listOf("dark_sprite", "ghoul", "weakness"),
            xpReward = 70,
            goldReward = 65,
            tcDropId = "tc_feint",
            gearDrops = listOf(
                EnemyGearDrop("hat_gloom_hood", 14),
                EnemyGearDrop("hat_frostguard", 18)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_rug", 18))
        ),
        EnemyTemplate(
            id = "dark_fairy",
            name = "Gloom Pixie",
            school = MagicSchool.DEATH,
            rank = 2,
            maxHp = 340,
            spellIds = listOf("dark_sprite", "ghoul", "death_blade", "tower_shield"),
            xpReward = 120,
            goldReward = 110,
            tcDropId = "tc_vampire",
            gearDrops = listOf(
                EnemyGearDrop("hat_gloom_hood", 24),
                EnemyGearDrop("wand_jade", 14)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_banner_reach", 20))
        ),
        EnemyTemplate(
            id = "rotting_fodder",
            name = "Blighted Husk",
            school = MagicSchool.DEATH,
            rank = 3,
            maxHp = 440,
            spellIds = listOf("ghoul", "death_blade", "weakness", "vampire"),
            xpReward = 165,
            goldReward = 145,
            tcDropId = "tc_tower_shield",
            gearDrops = listOf(
                EnemyGearDrop("hat_gloom_hood", 22),
                EnemyGearDrop("robe_sunfire", 16)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_alchemy_table", 18))
        ),
        EnemyTemplate(
            id = "skeletal_pirate",
            name = "Barnacle Wraith",
            school = MagicSchool.STORM,
            rank = 3,
            maxHp = 490,
            spellIds = listOf("thunder_snake", "lightning_bats", "storm_blade"),
            xpReward = 190,
            goldReward = 175,
            tcDropId = "tc_storm_blade",
            gearDrops = listOf(
                EnemyGearDrop("robe_duelist", 18),
                EnemyGearDrop("wand_skyiron", 16)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_crystal_globe", 20))
        ),
        EnemyTemplate(
            id = "kraken_cultist",
            name = "Abyssal Tidecaller",
            school = MagicSchool.STORM,
            rank = 4,
            maxHp = 780,
            isBoss = true,
            spellIds = listOf("lightning_bats", "storm_shark", "storm_blade", "tower_shield", "tempest"),
            xpReward = 340,
            goldReward = 320,
            tcDropId = "tc_kraken",
            gearDrops = listOf(
                EnemyGearDrop("wand_tidecaller", 48),
                EnemyGearDrop("pet_fennec", 22)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_storm_coil", 28)),
            castleDrops = listOf(EnemyBonusDrop("castle_abyssal_palace", 3))
        ),
        EnemyTemplate(
            id = "cinder_hound",
            name = "Cinder Hound",
            school = MagicSchool.FIRE,
            rank = 4,
            maxHp = 620,
            spellIds = listOf("fire_elf", "sunbird", "fire_blade"),
            xpReward = 240,
            goldReward = 225,
            tcDropId = "tc_meteor",
            gearDrops = listOf(
                EnemyGearDrop("robe_obsidian_plate", 20),
                EnemyGearDrop("hat_emberforge", 18)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_fire_brazier", 22))
        ),
        EnemyTemplate(
            id = "obsidian_knight",
            name = "Obsidian Colossus",
            school = MagicSchool.FIRE,
            rank = 5,
            maxHp = 1050,
            isBoss = true,
            spellIds = listOf("sunbird", "fire_blade", "meteor_strike", "hephaestus", "tower_shield"),
            xpReward = 430,
            goldReward = 410,
            tcDropId = "tc_dragon_ember",
            gearDrops = listOf(
                EnemyGearDrop("robe_obsidian_plate", 34),
                EnemyGearDrop("hat_relic_helios", 24),
                EnemyGearDrop("wand_obsidian", 20)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_obsidian_throne", 28))
        ),
        EnemyTemplate(
            id = "glacier_yeti",
            name = "Rime Stalker",
            school = MagicSchool.ICE,
            rank = 5,
            maxHp = 840,
            spellIds = listOf("evil_snowman", "ice_blade", "tower_shield", "blizzard"),
            xpReward = 310,
            goldReward = 290,
            tcDropId = "tc_tower_shield",
            gearDrops = listOf(
                EnemyGearDrop("pet_frost_spirit", 22),
                EnemyGearDrop("hat_boreal_crown", 16)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_frost_statue", 22))
        ),
        EnemyTemplate(
            id = "frost_monarch",
            name = "Boreal Archon",
            school = MagicSchool.ICE,
            rank = 6,
            maxHp = 1320,
            isBoss = true,
            spellIds = listOf("ice_blade", "blizzard", "ice_wyvern", "tower_shield", "frost_giant"),
            xpReward = 540,
            goldReward = 520,
            tcDropId = "tc_frost_giant",
            gearDrops = listOf(
                EnemyGearDrop("hat_boreal_crown", 28),
                EnemyGearDrop("hat_spec_ice", 22),
                EnemyGearDrop("wand_spec_ice", 22),
                EnemyGearDrop("robe_relic_glacier", 24),
                EnemyGearDrop("robe_spec_ice", 20),
                EnemyGearDrop("pet_frost_spirit", 24)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_frost_statue", 32)),
            castleDrops = listOf(EnemyBonusDrop("castle_clockwork_bastion", 3))
        ),
        EnemyTemplate(
            id = "astral_construct",
            name = "Starforged Sentinel",
            school = MagicSchool.BALANCE,
            rank = 6,
            maxHp = 1080,
            spellIds = listOf("scorpion", "balance_blade", "weakness", "sandstorm", "hydra"),
            xpReward = 460,
            goldReward = 440,
            tcDropId = "tc_judgment",
            gearDrops = listOf(
                EnemyGearDrop("wand_starforged", 28),
                EnemyGearDrop("robe_eclipse_shroud", 16)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_orrery", 24))
        ),
        EnemyTemplate(
            id = "void_dragon",
            name = "Eclipse Wyrm",
            school = MagicSchool.DEATH,
            rank = 7,
            maxHp = 1750,
            isBoss = true,
            spellIds = listOf("death_blade", "vampire", "wraith", "weakness", "scarecrow"),
            xpReward = 780,
            goldReward = 750,
            tcDropId = "tc_scarecrow",
            gearDrops = listOf(
                EnemyGearDrop("wand_astral_eclipse", 28),
                EnemyGearDrop("robe_eclipse_shroud", 24),
                EnemyGearDrop("hat_wyrmcrest", 18),
                EnemyGearDrop("pet_star_dragon", 15)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_dragon_statue", 30)),
            castleDrops = listOf(EnemyBonusDrop("castle_wyrmspire_citadel", 4))
        ),

        // === 14 NEW ENEMIES & BOSSES ===
        EnemyTemplate(
            id = "thorny_dryad",
            name = "Thorny Dryad",
            school = MagicSchool.LIFE,
            rank = 7,
            maxHp = 1280,
            spellIds = listOf("leprechaun", "seraph", "life_blade", "sprite"),
            xpReward = 580,
            goldReward = 540,
            tcDropId = "tc_satyr",
            gearDrops = listOf(
                EnemyGearDrop("hat_spec_life", 16),
                EnemyGearDrop("wand_jade", 22),
                EnemyGearDrop("pet_relic_sylvan", 14)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_moss_shrine", 25))
        ),
        EnemyTemplate(
            id = "mossback_golem",
            name = "Elder Mossback",
            school = MagicSchool.LIFE,
            rank = 8,
            maxHp = 2100,
            isBoss = true,
            spellIds = listOf("life_blade", "centaur", "forest_lord", "satyr", "gnomes"),
            xpReward = 960,
            goldReward = 920,
            tcDropId = "tc_gnomes",
            gearDrops = listOf(
                EnemyGearDrop("robe_spec_life", 24),
                EnemyGearDrop("wand_spec_life", 22),
                EnemyGearDrop("pet_relic_sylvan", 24)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_moss_shrine", 34), EnemyBonusDrop("furn_life_fountain", 20))
        ),
        EnemyTemplate(
            id = "dune_sphinx",
            name = "Dune Sphinx",
            school = MagicSchool.BALANCE,
            rank = 8,
            maxHp = 1520,
            spellIds = listOf("sandstorm", "balance_blade", "weakness", "hydra"),
            xpReward = 740,
            goldReward = 700,
            tcDropId = "tc_bladestorm",
            gearDrops = listOf(
                EnemyGearDrop("hat_spec_balance", 18),
                EnemyGearDrop("wand_starforged", 20)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_pharaoh_urn", 24))
        ),
        EnemyTemplate(
            id = "sunscarab_lord",
            name = "Sunscarab Lord",
            school = MagicSchool.BALANCE,
            rank = 9,
            maxHp = 2450,
            isBoss = true,
            spellIds = listOf("bladestorm", "hex", "ra", "chimera", "weakness"),
            xpReward = 1150,
            goldReward = 1100,
            tcDropId = "tc_judgment",
            gearDrops = listOf(
                EnemyGearDrop("robe_spec_balance", 26),
                EnemyGearDrop("wand_spec_balance", 24),
                EnemyGearDrop("wand_relic_zenith", 22)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_pharaoh_urn", 35), EnemyBonusDrop("furn_throne", 18))
        ),
        EnemyTemplate(
            id = "brass_automaton",
            name = "Brass Automaton",
            school = MagicSchool.MYTH,
            rank = 9,
            maxHp = 1780,
            spellIds = listOf("cyclops", "myth_blade", "humongofrog", "minotaur"),
            xpReward = 890,
            goldReward = 840,
            tcDropId = "tc_feint",
            gearDrops = listOf(
                EnemyGearDrop("hat_spec_myth", 18),
                EnemyGearDrop("pet_enchanted", 20),
                EnemyGearDrop("hat_relic_chronos", 14)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_orrery", 26))
        ),
        EnemyTemplate(
            id = "clockwork_overlord",
            name = "Clockwork Overlord",
            school = MagicSchool.MYTH,
            rank = 10,
            maxHp = 2850,
            isBoss = true,
            spellIds = listOf("colossus_pact", "orthrus", "medusa", "basilisk", "tower_shield"),
            xpReward = 1380,
            goldReward = 1320,
            tcDropId = "tc_sun_serpent",
            gearDrops = listOf(
                EnemyGearDrop("wand_spec_myth", 28),
                EnemyGearDrop("hat_relic_chronos", 22),
                EnemyGearDrop("wand_spec_fire", 20),
                EnemyGearDrop("pet_brass_owl", 22)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_orrery", 36)),
            castleDrops = listOf(EnemyBonusDrop("castle_clockwork_bastion", 3))
        ),
        EnemyTemplate(
            id = "marsh_banshee",
            name = "Marsh Banshee",
            school = MagicSchool.DEATH,
            rank = 10,
            maxHp = 2050,
            spellIds = listOf("vampire", "death_blade", "wraith", "weakness"),
            xpReward = 1050,
            goldReward = 980,
            tcDropId = "tc_vampire",
            gearDrops = listOf(
                EnemyGearDrop("hat_spec_death", 18),
                EnemyGearDrop("hat_wyrmcrest", 16),
                EnemyGearDrop("robe_relic_lich", 14)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_alchemy_table", 25))
        ),
        EnemyTemplate(
            id = "dread_lich",
            name = "Dread Lich",
            school = MagicSchool.DEATH,
            rank = 11,
            maxHp = 3300,
            isBoss = true,
            spellIds = listOf("umbral_blade", "feint", "scarecrow", "skeletal_dragon", "dr_von"),
            xpReward = 1620,
            goldReward = 1520,
            tcDropId = "tc_scarecrow",
            gearDrops = listOf(
                EnemyGearDrop("wand_spec_death", 28),
                EnemyGearDrop("robe_spec_death", 24),
                EnemyGearDrop("robe_relic_lich", 24)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_dragon_statue", 35)),
            castleDrops = listOf(EnemyBonusDrop("castle_wyrmspire_citadel", 4))
        ),
        EnemyTemplate(
            id = "tempest_serpent",
            name = "Tempest Sea Serpent",
            school = MagicSchool.STORM,
            rank = 11,
            maxHp = 2300,
            spellIds = listOf("storm_shark", "storm_blade", "tempest", "kraken"),
            xpReward = 1220,
            goldReward = 1150,
            tcDropId = "tc_kraken",
            gearDrops = listOf(
                EnemyGearDrop("hat_spec_storm", 18),
                EnemyGearDrop("wand_tidecaller", 20),
                EnemyGearDrop("wand_relic_tempest", 16)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_storm_coil", 26))
        ),
        EnemyTemplate(
            id = "storm_leviathan",
            name = "Storm Leviathan",
            school = MagicSchool.STORM,
            rank = 12,
            maxHp = 3750,
            isBoss = true,
            spellIds = listOf("galvanic_charm", "storm_lord", "leviathan", "storm_owl", "tower_shield"),
            xpReward = 1880,
            goldReward = 1780,
            tcDropId = "tc_storm_owl",
            gearDrops = listOf(
                EnemyGearDrop("wand_spec_storm", 30),
                EnemyGearDrop("robe_spec_storm", 24),
                EnemyGearDrop("wand_relic_tempest", 24)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_storm_coil", 38)),
            castleDrops = listOf(EnemyBonusDrop("castle_abyssal_palace", 4))
        ),
        EnemyTemplate(
            id = "eclipse_weaver",
            name = "Eclipse Weaver",
            school = MagicSchool.FIRE,
            rank = 12,
            maxHp = 2650,
            spellIds = listOf("meteor_strike", "fire_blade", "efreet", "ignite_aura"),
            xpReward = 1480,
            goldReward = 1380,
            tcDropId = "tc_sun_serpent",
            gearDrops = listOf(
                EnemyGearDrop("hat_spec_fire", 20),
                EnemyGearDrop("robe_spec_fire", 18)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_aether_altar", 24))
        ),
        EnemyTemplate(
            id = "astral_archon",
            name = "Astral Archon",
            school = MagicSchool.ICE,
            rank = 13,
            maxHp = 3500,
            isBoss = true,
            spellIds = listOf("glacial_fortress", "ice_blade", "wool_mammoth", "snow_angel", "frost_giant"),
            xpReward = 2150,
            goldReward = 2050,
            tcDropId = "tc_frost_giant",
            gearDrops = listOf(
                EnemyGearDrop("robe_aether_vestment", 28),
                EnemyGearDrop("robe_spec_ice", 26),
                EnemyGearDrop("wand_spec_ice", 24),
                EnemyGearDrop("robe_relic_glacier", 22)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_aether_altar", 32)),
            castleDrops = listOf(EnemyBonusDrop("castle_aether_sanctuary", 3))
        ),
        EnemyTemplate(
            id = "celestial_titan",
            name = "Celestial Titan",
            school = MagicSchool.BALANCE,
            rank = 15,
            maxHp = 4500,
            isBoss = true,
            spellIds = listOf("bladestorm", "ra", "chimera", "sabertooth", "glacial_fortress"),
            xpReward = 2850,
            goldReward = 2650,
            tcDropId = "tc_storm_owl",
            gearDrops = listOf(
                EnemyGearDrop("wand_aether_scepter", 26),
                EnemyGearDrop("wand_relic_zenith", 24),
                EnemyGearDrop("robe_aether_vestment", 22),
                EnemyGearDrop("pet_brass_owl", 20)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_aether_altar", 42), EnemyBonusDrop("furn_dragon_statue", 22)),
            castleDrops = listOf(EnemyBonusDrop("castle_aether_sanctuary", 4))
        ),

        // === 12 ADDITIONAL REALM ENEMIES FOR REWORKED LARGER WORLDS ===
        EnemyTemplate(
            id = "alley_trickster",
            name = "Alley Trickster",
            school = MagicSchool.MYTH,
            rank = 2,
            maxHp = 290,
            spellIds = listOf("blood_bat", "troll", "myth_blade"),
            xpReward = 105,
            goldReward = 95,
            tcDropId = "tc_balance_blade",
            gearDrops = listOf(EnemyGearDrop("wand_skyiron", 14), EnemyGearDrop("hat_archmage", 12)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_bookshelf", 16))
        ),
        EnemyTemplate(
            id = "meadow_spriggan",
            name = "Meadow Spriggan",
            school = MagicSchool.LIFE,
            rank = 3,
            maxHp = 410,
            spellIds = listOf("imp", "leprechaun", "life_blade", "sprite"),
            xpReward = 155,
            goldReward = 140,
            tcDropId = "tc_satyr",
            gearDrops = listOf(EnemyGearDrop("wand_jade", 18), EnemyGearDrop("robe_sunfire", 14)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_life_fountain", 16))
        ),
        EnemyTemplate(
            id = "storm_sprite",
            name = "Storm Sprite",
            school = MagicSchool.STORM,
            rank = 4,
            maxHp = 520,
            spellIds = listOf("lightning_bats", "storm_shark", "storm_blade"),
            xpReward = 225,
            goldReward = 210,
            tcDropId = "tc_storm_blade",
            gearDrops = listOf(EnemyGearDrop("pet_fennec", 18), EnemyGearDrop("wand_tidecaller", 16)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_crystal_globe", 20))
        ),
        EnemyTemplate(
            id = "ember_elemental",
            name = "Ember Elemental",
            school = MagicSchool.FIRE,
            rank = 5,
            maxHp = 790,
            spellIds = listOf("sunbird", "meteor_strike", "fire_blade"),
            xpReward = 330,
            goldReward = 310,
            tcDropId = "tc_dragon_ember",
            gearDrops = listOf(EnemyGearDrop("hat_emberforge", 22), EnemyGearDrop("robe_emberforge", 18)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_fire_brazier", 24))
        ),
        EnemyTemplate(
            id = "ice_wisp",
            name = "Glacier Wisp",
            school = MagicSchool.ICE,
            rank = 6,
            maxHp = 960,
            spellIds = listOf("blizzard", "ice_wyvern", "ice_blade", "tower_shield"),
            xpReward = 400,
            goldReward = 370,
            tcDropId = "tc_frost_giant",
            gearDrops = listOf(
                EnemyGearDrop("hat_boreal", 22),
                EnemyGearDrop("robe_glacier", 18),
                EnemyGearDrop("hat_spec_ice", 16)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_frost_statue", 24))
        ),
        EnemyTemplate(
            id = "void_acolyte",
            name = "Void Acolyte",
            school = MagicSchool.DEATH,
            rank = 7,
            maxHp = 1190,
            spellIds = listOf("vampire", "wraith", "death_blade", "weakness"),
            xpReward = 520,
            goldReward = 490,
            tcDropId = "tc_vampire",
            gearDrops = listOf(EnemyGearDrop("wand_eclipse", 22), EnemyGearDrop("pet_wyrm", 18)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_alchemy_table", 24))
        ),
        EnemyTemplate(
            id = "jungle_stalker",
            name = "Canopy Stalker",
            school = MagicSchool.LIFE,
            rank = 8,
            maxHp = 1480,
            spellIds = listOf("seraph", "centaur", "life_blade", "satyr"),
            xpReward = 690,
            goldReward = 650,
            tcDropId = "tc_gnomes",
            gearDrops = listOf(EnemyGearDrop("robe_spec_life", 16), EnemyGearDrop("wand_spec_life", 16)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_moss_shrine", 22))
        ),
        EnemyTemplate(
            id = "sand_golem",
            name = "Sandstone Golem",
            school = MagicSchool.BALANCE,
            rank = 9,
            maxHp = 1720,
            spellIds = listOf("sandstorm", "hydra", "balance_blade", "weakness"),
            xpReward = 820,
            goldReward = 770,
            tcDropId = "tc_judgment",
            gearDrops = listOf(EnemyGearDrop("robe_spec_balance", 16), EnemyGearDrop("wand_spec_balance", 16)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_pharaoh_urn", 22))
        ),
        EnemyTemplate(
            id = "steam_sentinel",
            name = "Steam Sentinel",
            school = MagicSchool.MYTH,
            rank = 10,
            maxHp = 1960,
            spellIds = listOf("humongofrog", "minotaur", "orthrus", "myth_blade"),
            xpReward = 980,
            goldReward = 920,
            tcDropId = "tc_bladestorm",
            gearDrops = listOf(EnemyGearDrop("robe_spec_myth", 16), EnemyGearDrop("wand_spec_myth", 16)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_orrery", 24))
        ),
        EnemyTemplate(
            id = "bog_reaper",
            name = "Bog Reaper",
            school = MagicSchool.DEATH,
            rank = 11,
            maxHp = 2240,
            spellIds = listOf("wraith", "scarecrow", "death_blade", "feint"),
            xpReward = 1140,
            goldReward = 1070,
            tcDropId = "tc_scarecrow",
            gearDrops = listOf(EnemyGearDrop("robe_spec_death", 18), EnemyGearDrop("hat_wyrmcrest", 16)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_dragon_statue", 22))
        ),
        EnemyTemplate(
            id = "reef_krakeling",
            name = "Reef Krakeling",
            school = MagicSchool.STORM,
            rank = 12,
            maxHp = 2520,
            spellIds = listOf("tempest", "kraken", "storm_lord", "storm_blade"),
            xpReward = 1350,
            goldReward = 1270,
            tcDropId = "tc_kraken",
            gearDrops = listOf(EnemyGearDrop("robe_spec_storm", 18), EnemyGearDrop("wand_spec_storm", 18)),
            furnitureDrops = listOf(EnemyBonusDrop("furn_storm_coil", 24))
        ),
        EnemyTemplate(
            id = "comet_colossus",
            name = "Comet Colossus",
            school = MagicSchool.FIRE,
            rank = 13,
            maxHp = 2900,
            spellIds = listOf("meteor_strike", "fire_dragon", "efreet", "ignite_aura"),
            xpReward = 1650,
            goldReward = 1550,
            tcDropId = "tc_sun_serpent",
            gearDrops = listOf(
                EnemyGearDrop("wand_spec_fire", 20),
                EnemyGearDrop("robe_spec_fire", 18),
                EnemyGearDrop("hat_relic_helios", 20)
            ),
            furnitureDrops = listOf(EnemyBonusDrop("furn_obsidian_throne", 24))
        ),
        EnemyTemplate(
            id = "training_dummy",
            name = "Arcane Sparring Dummy",
            school = MagicSchool.BALANCE,
            rank = 1,
            maxHp = 99999,
            isBoss = false,
            spellIds = listOf("scarab", "balance_blade"),
            xpReward = 0,
            goldReward = 0,
            tcDropId = null
        )
    ).associateBy { it.id }

    fun getZoneContent(zone: SpiralZone): ZoneContent = when (zone) {
        SpiralZone.WIZARD_COMMONS -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-18f, -18f, 5.2f, 12.5f, true, Triple(0.75f, 0.72f, 0.68f), Triple(0.22f, 0.35f, 0.78f)),
                WorldBuilding(18f, -18f, 5.4f, 13.0f, true, Triple(0.72f, 0.68f, 0.65f), Triple(0.75f, 0.25f, 0.25f)),
                WorldBuilding(-20f, 14f, 6.0f, 7.5f, false, Triple(0.55f, 0.42f, 0.32f), Triple(0.65f, 0.48f, 0.18f)),
                WorldBuilding(20f, 15f, 5.6f, 8.0f, false, Triple(0.48f, 0.45f, 0.58f), Triple(0.45f, 0.25f, 0.68f)),
                WorldBuilding(0f, -26f, 7.5f, 17f, true, Triple(0.80f, 0.78f, 0.74f), Triple(0.85f, 0.68f, 0.22f)),
                WorldBuilding(-22f, 0f, 4.6f, 10f, true, Triple(0.70f, 0.68f, 0.64f), Triple(0.24f, 0.64f, 0.48f)),
                WorldBuilding(22f, 2f, 4.6f, 10f, true, Triple(0.70f, 0.68f, 0.64f), Triple(0.82f, 0.52f, 0.20f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_ambrose",
                    name = "Archmage Aldric",
                    role = "Starfall Headmaster & Spell Trainer",
                    school = MagicSchool.BALANCE,
                    x = 0f,
                    z = -7.5f,
                    dialogue = "Welcome back, Wizard! Train foundation spells or take your School's Optional Spell Quests as you level up!",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 1, hairStyleIndex = 1, hairColorIndex = 4, hatStyleIndex = 1, robeTrimColorIndex = 0)
                ),
                WorldNpc(
                    id = "npc_elik",
                    name = "Orin Brassbeard",
                    role = "Grand Exchange Merchant",
                    school = MagicSchool.MYTH,
                    x = -9.5f,
                    z = 5.5f,
                    dialogue = "Buy apprentice & enchanted gear, Mastery Pins, Castles, Furniture—or hunt Realm Bosses for Sovereign & Mythic drops!",
                    opensShop = true,
                    appearance = WizardAppearance(skinToneIndex = 2, hairStyleIndex = 2, hairColorIndex = 3, hatStyleIndex = 2, robeTrimColorIndex = 0)
                ),
                WorldNpc(
                    id = "npc_social_herald",
                    name = "Herald Lyra",
                    role = "Social Plaza & Trading Guide",
                    school = MagicSchool.LIFE,
                    x = 9.5f,
                    z = 5.5f,
                    dialogue = "Step into the Social Hub to chat in Starfall Plaza, add Wizards to your friends list, or trade Treasure Cards!",
                    opensSocial = true,
                    appearance = WizardAppearance(skinToneIndex = 3, hairStyleIndex = 3, hairColorIndex = 2, hatStyleIndex = 1, robeTrimColorIndex = 3, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("commons_duel_1", enemyTemplates.getValue("lost_soul"), 0f, 13f, 0.8f),
                WorldEnemySpawn("commons_duel_2", enemyTemplates.getValue("lost_soul"), -10f, 16f, 2.0f),
                WorldEnemySpawn("commons_trick_1", enemyTemplates.getValue("alley_trickster"), 11f, 16f, 2.2f),
                WorldEnemySpawn("commons_trick_2", enemyTemplates.getValue("alley_trickster"), -13f, -6f, 2.2f)
            ),
            portals = listOf(
                WorldPortal("portal_to_unicorn", "Silverhorn Glade", SpiralZone.UNICORN_WAY, 0f, 28f, 0f, -21f),
                WorldPortal("portal_to_triton", "Tempest Causeway", SpiralZone.TRITON_AVENUE, 28f, -2f, -21f, 0f),
                WorldPortal("portal_to_sanctum", "Celestial Observatory", SpiralZone.SUNKEN_SANCTUM, -28f, -2f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_c1", -5f, 0f, true),
                WorldWisp("w_c2", 5f, 0f, false),
                WorldWisp("w_c3", -15f, 8f, true),
                WorldWisp("w_c4", 15f, 8f, false),
                WorldWisp("w_c5", 0f, 21f, true)
            )
        )

        SpiralZone.WIZARD_DORM -> ZoneContent(
            buildings = emptyList(),
            npcs = listOf(
                WorldNpc(
                    id = "npc_steward",
                    name = "Steward Pip",
                    role = "Estate Curator & Architect",
                    school = MagicSchool.BALANCE,
                    x = 0f,
                    z = -7.5f,
                    dialogue = "Welcome home! Arrange dropped or purchased Furniture around your Dorm or Castle, or swap Castles anytime.",
                    opensHousing = true,
                    appearance = WizardAppearance(skinToneIndex = 1, hairStyleIndex = 4, hairColorIndex = 2, hatStyleIndex = 2, robeTrimColorIndex = 0)
                )
            ),
            enemies = emptyList(),
            portals = listOf(
                WorldPortal("portal_dorm_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, 0f, 13f, 0f, 3.8f)
            ),
            wisps = emptyList()
        )

        SpiralZone.UNICORN_WAY -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-21f, -18f, 4.8f, 10.5f, true, Triple(0.76f, 0.74f, 0.70f), Triple(0.18f, 0.65f, 0.45f)),
                WorldBuilding(21f, -16f, 4.8f, 11.0f, true, Triple(0.76f, 0.74f, 0.70f), Triple(0.25f, 0.58f, 0.85f)),
                WorldBuilding(-21f, 18f, 4.8f, 6.5f, false, Triple(0.50f, 0.48f, 0.45f), Triple(0.32f, 0.55f, 0.32f)),
                WorldBuilding(21f, 18f, 5.0f, 9.5f, true, Triple(0.65f, 0.62f, 0.60f), Triple(0.45f, 0.25f, 0.60f)),
                WorldBuilding(-24f, 1f, 4.5f, 8.5f, true, Triple(0.68f, 0.66f, 0.62f), Triple(0.22f, 0.72f, 0.48f)),
                WorldBuilding(24f, 1f, 4.5f, 8.5f, false, Triple(0.62f, 0.56f, 0.48f), Triple(0.26f, 0.58f, 0.38f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_ceren",
                    name = "Lyris Dawnwatch",
                    role = "Silverhorn Glade Sentinel",
                    school = MagicSchool.MYTH,
                    x = -4.5f,
                    z = -12f,
                    dialogue = "Silverhorn Glade stretches far wider now! Gloom Pixies, Blighted Husks, and Meadow Spriggans roam the meadows.",
                    appearance = WizardAppearance(skinToneIndex = 0, hairStyleIndex = 1, hairColorIndex = 5, hatStyleIndex = 0, robeTrimColorIndex = 1, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("uw_fairy_1", enemyTemplates.getValue("dark_fairy"), -11f, -3f, 2.5f),
                WorldEnemySpawn("uw_fairy_2", enemyTemplates.getValue("dark_fairy"), 11f, -2f, 2.5f),
                WorldEnemySpawn("uw_fodder_1", enemyTemplates.getValue("rotting_fodder"), -10f, 11f, 2.8f),
                WorldEnemySpawn("uw_fodder_2", enemyTemplates.getValue("rotting_fodder"), 10f, 12f, 2.8f),
                WorldEnemySpawn("uw_sprig_1", enemyTemplates.getValue("meadow_spriggan"), 0f, 5f, 2.4f),
                WorldEnemySpawn("uw_sprig_2", enemyTemplates.getValue("meadow_spriggan"), 0f, 18f, 2.2f)
            ),
            portals = listOf(
                WorldPortal("portal_uw_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, 0f, -28f, 0f, 21f),
                WorldPortal("portal_uw_triton", "Tempest Causeway", SpiralZone.TRITON_AVENUE, 0f, 28f, -21f, 0f)
            ),
            wisps = listOf(
                WorldWisp("w_u1", -14f, -9f, true),
                WorldWisp("w_u2", 14f, -9f, false),
                WorldWisp("w_u3", 0f, -2f, true),
                WorldWisp("w_u4", -14f, 16f, false),
                WorldWisp("w_u5", 14f, 16f, true),
                WorldWisp("w_u6", 0f, 23f, false)
            )
        )

        SpiralZone.TRITON_AVENUE -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.5f, 13.5f, true, Triple(0.35f, 0.36f, 0.48f), Triple(0.48f, 0.22f, 0.78f)),
                WorldBuilding(22f, -20f, 5.5f, 13.5f, true, Triple(0.35f, 0.36f, 0.48f), Triple(0.48f, 0.22f, 0.78f)),
                WorldBuilding(22f, 18f, 6.5f, 15.5f, true, Triple(0.28f, 0.28f, 0.40f), Triple(0.88f, 0.70f, 0.20f)),
                WorldBuilding(-22f, 18f, 5.5f, 12.0f, true, Triple(0.32f, 0.34f, 0.46f), Triple(0.38f, 0.68f, 0.96f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_storm_warden",
                    name = "Warden Vance",
                    role = "Storm Canal Guardian",
                    school = MagicSchool.STORM,
                    x = -11f,
                    z = -7f,
                    dialogue = "Barnacle Wraiths and Storm Sprites patrol the causeway. The Abyssal Tidecaller holds the far eastern tower!",
                    appearance = WizardAppearance(skinToneIndex = 4, hairStyleIndex = 4, hairColorIndex = 0, hatStyleIndex = 2, robeTrimColorIndex = 4)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("ta_pirate_1", enemyTemplates.getValue("skeletal_pirate"), -9f, 5f, 2.5f),
                WorldEnemySpawn("ta_pirate_2", enemyTemplates.getValue("skeletal_pirate"), 4f, -11f, 2.5f),
                WorldEnemySpawn("ta_sprite_1", enemyTemplates.getValue("storm_sprite"), -4f, -12f, 2.4f),
                WorldEnemySpawn("ta_sprite_2", enemyTemplates.getValue("storm_sprite"), 5f, 10f, 2.5f),
                WorldEnemySpawn("ta_pirate_3", enemyTemplates.getValue("skeletal_pirate"), 11f, -6f, 2.4f),
                WorldEnemySpawn("ta_boss_kraken", enemyTemplates.getValue("kraken_cultist"), 16f, 8f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_ta_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, -28f, 0f, 21f, -2f),
                WorldPortal("portal_ta_unicorn", "Silverhorn Glade", SpiralZone.UNICORN_WAY, -16f, 26f, 0f, 21f),
                WorldPortal("portal_ta_ember", "Emberforge Bastion", SpiralZone.EMBER_FORGE, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_t1", -14f, -12f, true),
                WorldWisp("w_t2", 0f, 0f, false),
                WorldWisp("w_t3", 12f, 14f, true),
                WorldWisp("w_t4", -12f, 16f, false),
                WorldWisp("w_t5", 16f, -12f, true)
            )
        )

        SpiralZone.EMBER_FORGE -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.8f, 14f, true, Triple(0.26f, 0.18f, 0.18f), Triple(0.90f, 0.34f, 0.12f)),
                WorldBuilding(22f, -20f, 5.8f, 14f, true, Triple(0.26f, 0.18f, 0.18f), Triple(0.95f, 0.48f, 0.14f)),
                WorldBuilding(-22f, 19f, 6.0f, 8.5f, false, Triple(0.32f, 0.20f, 0.16f), Triple(0.84f, 0.26f, 0.12f)),
                WorldBuilding(22f, 19f, 6.5f, 15.5f, true, Triple(0.22f, 0.15f, 0.16f), Triple(0.98f, 0.65f, 0.18f)),
                WorldBuilding(-25f, 0f, 5.0f, 11f, true, Triple(0.28f, 0.17f, 0.16f), Triple(0.96f, 0.42f, 0.12f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_ignatius",
                    name = "Ignatius Ashveil",
                    role = "Pyromancy Master & Spell Trainer",
                    school = MagicSchool.FIRE,
                    x = -7.5f,
                    z = -12f,
                    dialogue = "The volcanic courtyard now spawns Ember Elementals alongside Cinder Hounds. Prove your Fire mastery!",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 3, hairStyleIndex = 2, hairColorIndex = 6, hatStyleIndex = 1, robeTrimColorIndex = 2)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("ef_hound_1", enemyTemplates.getValue("cinder_hound"), -11f, -2f, 2.6f),
                WorldEnemySpawn("ef_hound_2", enemyTemplates.getValue("cinder_hound"), 10f, -6f, 2.4f),
                WorldEnemySpawn("ef_elem_1", enemyTemplates.getValue("ember_elemental"), -10f, 12f, 2.5f),
                WorldEnemySpawn("ef_elem_2", enemyTemplates.getValue("ember_elemental"), 11f, 10f, 2.5f),
                WorldEnemySpawn("ef_hound_3", enemyTemplates.getValue("cinder_hound"), 0f, 3f, 2.2f),
                WorldEnemySpawn("ef_boss_knight", enemyTemplates.getValue("obsidian_knight"), 11f, 18f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_ef_triton", "Tempest Causeway", SpiralZone.TRITON_AVENUE, 0f, -28f, 21f, 0f),
                WorldPortal("portal_ef_glacier", "Frostvault Citadel", SpiralZone.GLACIER_SPIRE, 0f, 28f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_e1", -14f, -9f, true),
                WorldWisp("w_e2", 14f, -10f, false),
                WorldWisp("w_e3", -4f, 18f, true),
                WorldWisp("w_e4", 15f, 3f, false),
                WorldWisp("w_e5", -16f, 4f, true)
            )
        )

        SpiralZone.GLACIER_SPIRE -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -19f, 5.4f, 14.5f, true, Triple(0.68f, 0.84f, 0.96f), Triple(0.24f, 0.65f, 0.95f)),
                WorldBuilding(22f, -19f, 5.4f, 14.5f, true, Triple(0.68f, 0.84f, 0.96f), Triple(0.32f, 0.76f, 0.98f)),
                WorldBuilding(-22f, 19f, 5.5f, 8.0f, false, Triple(0.54f, 0.70f, 0.85f), Triple(0.26f, 0.56f, 0.88f)),
                WorldBuilding(22f, 19f, 6.2f, 16.0f, true, Triple(0.75f, 0.88f, 0.98f), Triple(0.85f, 0.94f, 1.0f)),
                WorldBuilding(-25f, 1f, 4.8f, 12.0f, true, Triple(0.64f, 0.80f, 0.94f), Triple(0.22f, 0.70f, 0.96f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_borealis",
                    name = "Lady Borealis",
                    role = "Frostvault Sage & Spell Trainer",
                    school = MagicSchool.ICE,
                    x = 7.5f,
                    z = -12f,
                    dialogue = "Chill winds sweep the expanded glacier plaza! Beware Glacier Wisps and Rime Stalkers before challenging the Boreal Archon.",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 0, hairStyleIndex = 1, hairColorIndex = 4, hatStyleIndex = 1, robeTrimColorIndex = 1, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("gs_yeti_1", enemyTemplates.getValue("glacier_yeti"), -11f, -1f, 2.5f),
                WorldEnemySpawn("gs_yeti_2", enemyTemplates.getValue("glacier_yeti"), 11f, 2f, 2.5f),
                WorldEnemySpawn("gs_wisp_1", enemyTemplates.getValue("ice_wisp"), -10f, 13f, 2.5f),
                WorldEnemySpawn("gs_wisp_2", enemyTemplates.getValue("ice_wisp"), 11f, 14f, 2.5f),
                WorldEnemySpawn("gs_wisp_3", enemyTemplates.getValue("ice_wisp"), 0f, -6f, 2.2f),
                WorldEnemySpawn("gs_boss_archon", enemyTemplates.getValue("frost_monarch"), 0f, 20f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_gs_ember", "Emberforge Bastion", SpiralZone.EMBER_FORGE, 0f, -28f, 0f, 21f),
                WorldPortal("portal_gs_sanctum", "Celestial Observatory", SpiralZone.SUNKEN_SANCTUM, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_g1", -15f, -10f, true),
                WorldWisp("w_g2", 15f, -8f, false),
                WorldWisp("w_g3", -12f, 20f, true),
                WorldWisp("w_g4", 12f, 20f, false),
                WorldWisp("w_g5", 0f, 7f, true)
            )
        )

        SpiralZone.SUNKEN_SANCTUM -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.5f, 15.0f, true, Triple(0.30f, 0.28f, 0.50f), Triple(0.95f, 0.76f, 0.26f)),
                WorldBuilding(22f, -20f, 5.5f, 15.0f, true, Triple(0.30f, 0.28f, 0.50f), Triple(0.55f, 0.34f, 0.92f)),
                WorldBuilding(-22f, 18f, 5.8f, 9.0f, false, Triple(0.26f, 0.24f, 0.44f), Triple(0.86f, 0.68f, 0.25f)),
                WorldBuilding(22f, 18f, 6.6f, 17.0f, true, Triple(0.24f, 0.22f, 0.42f), Triple(0.98f, 0.80f, 0.28f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_selene",
                    name = "Astronomer Selene",
                    role = "Grand Astral Trainer",
                    school = MagicSchool.BALANCE,
                    x = 0f,
                    z = -12f,
                    dialogue = "Void Acolytes and Starforged Sentinels guard the grand observatory floor before the Eclipse Wyrm's perch.",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 1, hairStyleIndex = 3, hairColorIndex = 5, hatStyleIndex = 0, robeTrimColorIndex = 0, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("ss_sentinel_1", enemyTemplates.getValue("astral_construct"), -11f, 0f, 2.5f),
                WorldEnemySpawn("ss_sentinel_2", enemyTemplates.getValue("astral_construct"), 11f, 0f, 2.5f),
                WorldEnemySpawn("ss_acolyte_1", enemyTemplates.getValue("void_acolyte"), -12f, 13f, 2.5f),
                WorldEnemySpawn("ss_acolyte_2", enemyTemplates.getValue("void_acolyte"), 12f, 13f, 2.5f),
                WorldEnemySpawn("ss_acolyte_3", enemyTemplates.getValue("void_acolyte"), 0f, 6f, 2.2f),
                WorldEnemySpawn("ss_boss_wyrm", enemyTemplates.getValue("void_dragon"), 0f, 20f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_ss_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, 0f, -28f, -25.5f, -2f),
                WorldPortal("portal_ss_glacier", "Frostvault Citadel", SpiralZone.GLACIER_SPIRE, -28f, 0f, 21f, 0f),
                WorldPortal("portal_ss_canopy", "Emerald Canopy", SpiralZone.VERDANT_CANOPY, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_s1", -15f, -8f, true),
                WorldWisp("w_s2", 15f, -8f, false),
                WorldWisp("w_s3", -10f, 20f, true),
                WorldWisp("w_s4", 10f, 20f, false),
                WorldWisp("w_s5", 0f, 13f, true)
            )
        )

        SpiralZone.VERDANT_CANOPY -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.6f, 13.0f, true, Triple(0.46f, 0.56f, 0.42f), Triple(0.14f, 0.74f, 0.42f)),
                WorldBuilding(22f, -20f, 5.6f, 13.0f, true, Triple(0.46f, 0.56f, 0.42f), Triple(0.22f, 0.80f, 0.48f)),
                WorldBuilding(22f, 18f, 6.2f, 14.5f, true, Triple(0.38f, 0.48f, 0.34f), Triple(0.92f, 0.76f, 0.24f)),
                WorldBuilding(-22f, 18f, 5.4f, 11.0f, true, Triple(0.40f, 0.52f, 0.36f), Triple(0.18f, 0.72f, 0.44f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_sylva",
                    name = "Elder Sylva",
                    role = "Theurgist Arch-Druid",
                    school = MagicSchool.LIFE,
                    x = -8f,
                    z = -12f,
                    dialogue = "The ancient boughs sprawl across the jungle! Beware Thorny Dryads, Canopy Stalkers, and the Elder Mossback.",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 2, hairStyleIndex = 1, hairColorIndex = 2, hatStyleIndex = 1, robeTrimColorIndex = 3, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("vc_dryad_1", enemyTemplates.getValue("thorny_dryad"), -11f, 0f, 2.5f),
                WorldEnemySpawn("vc_dryad_2", enemyTemplates.getValue("thorny_dryad"), 11f, -3f, 2.5f),
                WorldEnemySpawn("vc_stalker_1", enemyTemplates.getValue("jungle_stalker"), -11f, 13f, 2.5f),
                WorldEnemySpawn("vc_stalker_2", enemyTemplates.getValue("jungle_stalker"), 11f, 13f, 2.5f),
                WorldEnemySpawn("vc_dryad_3", enemyTemplates.getValue("thorny_dryad"), 0f, 6f, 2.2f),
                WorldEnemySpawn("vc_boss_moss", enemyTemplates.getValue("mossback_golem"), 0f, 19f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_vc_sanctum", "Celestial Observatory", SpiralZone.SUNKEN_SANCTUM, 0f, -28f, 21f, 0f),
                WorldPortal("portal_vc_dunes", "Sunswept Dunes", SpiralZone.GILDED_DUNES, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_vc1", -15f, -4f, true),
                WorldWisp("w_vc2", 15f, 3f, false),
                WorldWisp("w_vc3", 0f, 11f, true),
                WorldWisp("w_vc4", -12f, 20f, false),
                WorldWisp("w_vc5", 12f, 20f, true)
            )
        )

        SpiralZone.GILDED_DUNES -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 6.2f, 12.0f, false, Triple(0.84f, 0.70f, 0.40f), Triple(0.96f, 0.78f, 0.24f)),
                WorldBuilding(22f, -20f, 6.2f, 12.0f, false, Triple(0.84f, 0.70f, 0.40f), Triple(0.96f, 0.78f, 0.24f)),
                WorldBuilding(22f, 18f, 6.8f, 16.5f, true, Triple(0.76f, 0.62f, 0.34f), Triple(0.98f, 0.84f, 0.30f)),
                WorldBuilding(-22f, 18f, 6.0f, 13.0f, false, Triple(0.80f, 0.66f, 0.36f), Triple(0.92f, 0.76f, 0.22f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_kael",
                    name = "Vizier Kael",
                    role = "Sorcerer of the Gilded Oasis",
                    school = MagicSchool.BALANCE,
                    x = 8f,
                    z = -12f,
                    dialogue = "Dune Sphinxes and Sandstone Golems guard the Sunscarab Lord's desert pyramid!",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 3, hairStyleIndex = 0, hairColorIndex = 0, hatStyleIndex = 1, robeTrimColorIndex = 0)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("gd_sphinx_1", enemyTemplates.getValue("dune_sphinx"), -11f, 0f, 2.4f),
                WorldEnemySpawn("gd_sphinx_2", enemyTemplates.getValue("dune_sphinx"), 11f, 0f, 2.4f),
                WorldEnemySpawn("gd_golem_1", enemyTemplates.getValue("sand_golem"), -11f, 13f, 2.4f),
                WorldEnemySpawn("gd_golem_2", enemyTemplates.getValue("sand_golem"), 11f, 13f, 2.4f),
                WorldEnemySpawn("gd_golem_3", enemyTemplates.getValue("sand_golem"), 0f, -6f, 2.2f),
                WorldEnemySpawn("gd_boss_scarab", enemyTemplates.getValue("sunscarab_lord"), 0f, 19.5f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_gd_canopy", "Emerald Canopy", SpiralZone.VERDANT_CANOPY, 0f, -28f, 21f, 0f),
                WorldPortal("portal_gd_foundry", "Gearwork Foundry", SpiralZone.CLOCKWORK_FOUNDRY, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_gd1", -15f, -8f, true),
                WorldWisp("w_gd2", 15f, -8f, false),
                WorldWisp("w_gd3", -12f, 19f, true),
                WorldWisp("w_gd4", 12f, 19f, false),
                WorldWisp("w_gd5", 0f, 7f, true)
            )
        )

        SpiralZone.CLOCKWORK_FOUNDRY -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.8f, 15.0f, true, Triple(0.56f, 0.42f, 0.24f), Triple(0.88f, 0.68f, 0.26f)),
                WorldBuilding(22f, -20f, 5.8f, 15.0f, true, Triple(0.42f, 0.36f, 0.32f), Triple(0.45f, 0.78f, 0.96f)),
                WorldBuilding(-22f, 18f, 5.6f, 9.5f, false, Triple(0.48f, 0.38f, 0.26f), Triple(0.92f, 0.56f, 0.20f)),
                WorldBuilding(22f, 18f, 6.0f, 14.0f, true, Triple(0.52f, 0.40f, 0.24f), Triple(0.95f, 0.74f, 0.26f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_bram",
                    name = "Artificer Bram",
                    role = "Chrono Conjurer & Tinkerer",
                    school = MagicSchool.MYTH,
                    x = -8f,
                    z = -12f,
                    dialogue = "Brass Automatons and Steam Sentinels patrol the wide foundry floor around the Clockwork Overlord!",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 2, hairStyleIndex = 2, hairColorIndex = 1, hatStyleIndex = 2, robeTrimColorIndex = 0)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("cf_auto_1", enemyTemplates.getValue("brass_automaton"), -11f, 0f, 2.5f),
                WorldEnemySpawn("cf_auto_2", enemyTemplates.getValue("brass_automaton"), 11f, 0f, 2.5f),
                WorldEnemySpawn("cf_steam_1", enemyTemplates.getValue("steam_sentinel"), -11f, 13f, 2.5f),
                WorldEnemySpawn("cf_steam_2", enemyTemplates.getValue("steam_sentinel"), 11f, 13f, 2.5f),
                WorldEnemySpawn("cf_steam_3", enemyTemplates.getValue("steam_sentinel"), 0f, -6f, 2.2f),
                WorldEnemySpawn("cf_boss_overlord", enemyTemplates.getValue("clockwork_overlord"), 0f, 20f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_cf_dunes", "Sunswept Dunes", SpiralZone.GILDED_DUNES, 0f, -28f, 21f, 0f),
                WorldPortal("portal_cf_shadow", "Gloommarsh Keep", SpiralZone.SHADOWFEN_NECROPOLIS, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_cf1", -15f, -5f, true),
                WorldWisp("w_cf2", 15f, -5f, false),
                WorldWisp("w_cf3", 0f, 8f, true),
                WorldWisp("w_cf4", -12f, 20f, false),
                WorldWisp("w_cf5", 12f, 20f, true)
            )
        )

        SpiralZone.SHADOWFEN_NECROPOLIS -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.6f, 15.0f, true, Triple(0.22f, 0.24f, 0.34f), Triple(0.48f, 0.26f, 0.72f)),
                WorldBuilding(22f, -20f, 5.6f, 15.0f, true, Triple(0.22f, 0.24f, 0.34f), Triple(0.22f, 0.82f, 0.48f)),
                WorldBuilding(22f, 18f, 6.2f, 16.5f, true, Triple(0.18f, 0.20f, 0.28f), Triple(0.74f, 0.36f, 0.96f)),
                WorldBuilding(-22f, 18f, 5.4f, 12.0f, true, Triple(0.20f, 0.22f, 0.32f), Triple(0.56f, 0.28f, 0.86f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_vesper",
                    name = "Archivist Vesper",
                    role = "Necromancy Lorekeeper",
                    school = MagicSchool.DEATH,
                    x = 8f,
                    z = -12f,
                    dialogue = "Marsh Banshees and Bog Reapers haunt Gloommarsh Keep before the Dread Lich's sanctum.",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 0, hairStyleIndex = 4, hairColorIndex = 0, hatStyleIndex = 0, robeTrimColorIndex = 4, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("sf_banshee_1", enemyTemplates.getValue("marsh_banshee"), -11f, 0f, 2.5f),
                WorldEnemySpawn("sf_banshee_2", enemyTemplates.getValue("marsh_banshee"), 11f, -3f, 2.5f),
                WorldEnemySpawn("sf_reaper_1", enemyTemplates.getValue("bog_reaper"), -11f, 13f, 2.5f),
                WorldEnemySpawn("sf_reaper_2", enemyTemplates.getValue("bog_reaper"), 11f, 13f, 2.5f),
                WorldEnemySpawn("sf_reaper_3", enemyTemplates.getValue("bog_reaper"), 0f, 6f, 2.2f),
                WorldEnemySpawn("sf_boss_lich", enemyTemplates.getValue("dread_lich"), 0f, 20f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_sf_foundry", "Gearwork Foundry", SpiralZone.CLOCKWORK_FOUNDRY, 0f, -28f, 21f, 0f),
                WorldPortal("portal_sf_thunder", "Stormcrest Isles", SpiralZone.THUNDER_ARCHIPELAGO, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_sf1", -15f, 0f, true),
                WorldWisp("w_sf2", 15f, 0f, false),
                WorldWisp("w_sf3", -10f, 19f, true),
                WorldWisp("w_sf4", 10f, 19f, false),
                WorldWisp("w_sf5", 0f, -6f, true)
            )
        )

        SpiralZone.THUNDER_ARCHIPELAGO -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.6f, 15.0f, true, Triple(0.24f, 0.28f, 0.48f), Triple(0.45f, 0.88f, 1.0f)),
                WorldBuilding(22f, -20f, 5.6f, 15.0f, true, Triple(0.24f, 0.28f, 0.48f), Triple(1.0f, 0.84f, 0.28f)),
                WorldBuilding(-22f, 18f, 6.0f, 14.0f, true, Triple(0.20f, 0.24f, 0.42f), Triple(0.65f, 0.34f, 0.98f)),
                WorldBuilding(22f, 18f, 6.0f, 15.0f, true, Triple(0.22f, 0.26f, 0.46f), Triple(0.38f, 0.84f, 1.0f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_captain_tempest",
                    name = "Captain Tempest",
                    role = "Diviner Admiral",
                    school = MagicSchool.STORM,
                    x = -8f,
                    z = -12f,
                    dialogue = "Tempest Sea Serpents and Reef Krakelings swarm the causeway. Prepare before facing the Storm Leviathan!",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 4, hairStyleIndex = 2, hairColorIndex = 5, hatStyleIndex = 2, robeTrimColorIndex = 4)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("ta_serpent_1", enemyTemplates.getValue("tempest_serpent"), -11f, 1f, 2.5f),
                WorldEnemySpawn("ta_serpent_2", enemyTemplates.getValue("tempest_serpent"), 11f, 1f, 2.5f),
                WorldEnemySpawn("ta_krak_1", enemyTemplates.getValue("reef_krakeling"), -11f, 14f, 2.5f),
                WorldEnemySpawn("ta_krak_2", enemyTemplates.getValue("reef_krakeling"), 11f, 14f, 2.5f),
                WorldEnemySpawn("ta_krak_3", enemyTemplates.getValue("reef_krakeling"), 0f, -6f, 2.2f),
                WorldEnemySpawn("ta_boss_leviathan", enemyTemplates.getValue("storm_leviathan"), 0f, 20f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_th_shadow", "Gloommarsh Keep", SpiralZone.SHADOWFEN_NECROPOLIS, 0f, -28f, 21f, 0f),
                WorldPortal("portal_th_aether", "Aether Zenith", SpiralZone.ASTRAL_NEXUS, 28f, 0f, 0f, -21f)
            ),
            wisps = listOf(
                WorldWisp("w_th1", -15f, -6f, true),
                WorldWisp("w_th2", 15f, -6f, false),
                WorldWisp("w_th3", 0f, 10f, true),
                WorldWisp("w_th4", -12f, 20f, false),
                WorldWisp("w_th5", 12f, 20f, true)
            )
        )

        SpiralZone.ASTRAL_NEXUS -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-22f, -20f, 5.8f, 16.0f, true, Triple(0.28f, 0.24f, 0.56f), Triple(1.0f, 0.84f, 0.26f)),
                WorldBuilding(22f, -20f, 5.8f, 16.0f, true, Triple(0.28f, 0.24f, 0.56f), Triple(0.45f, 0.88f, 1.0f)),
                WorldBuilding(-22f, 18f, 5.8f, 15.0f, true, Triple(0.24f, 0.20f, 0.48f), Triple(0.84f, 0.42f, 1.0f)),
                WorldBuilding(22f, 18f, 6.8f, 18.0f, true, Triple(0.32f, 0.28f, 0.62f), Triple(1.0f, 0.88f, 0.34f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_oracle_lyra",
                    name = "Grand Oracle Lyra",
                    role = "Archmage of the Zenith",
                    school = MagicSchool.BALANCE,
                    x = 0f,
                    z = -12f,
                    dialogue = "Eclipse Weavers, Comet Colossi, and the Astral Archon guard the path to the supreme Celestial Titan!",
                    opensSpellTrainer = true,
                    appearance = WizardAppearance(skinToneIndex = 1, hairStyleIndex = 1, hairColorIndex = 4, hatStyleIndex = 1, robeTrimColorIndex = 0, isFemale = true)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("an_weaver_1", enemyTemplates.getValue("eclipse_weaver"), -12f, -1f, 2.4f),
                WorldEnemySpawn("an_comet_1", enemyTemplates.getValue("comet_colossus"), 12f, -1f, 2.4f),
                WorldEnemySpawn("an_comet_2", enemyTemplates.getValue("comet_colossus"), -12f, 13f, 2.4f),
                WorldEnemySpawn("an_archon_1", enemyTemplates.getValue("astral_archon"), 12f, 13f, 2.4f),
                WorldEnemySpawn("an_weaver_2", enemyTemplates.getValue("eclipse_weaver"), 0f, 6f, 2.0f),
                WorldEnemySpawn("an_boss_titan", enemyTemplates.getValue("celestial_titan"), 0f, 20.5f, 0.8f)
            ),
            portals = listOf(
                WorldPortal("portal_an_thunder", "Stormcrest Isles", SpiralZone.THUNDER_ARCHIPELAGO, 0f, -28f, 21f, 0f),
                WorldPortal("portal_an_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, -28f, 0f, 0f, 3.8f)
            ),
            wisps = listOf(
                WorldWisp("w_an1", -15f, -9f, true),
                WorldWisp("w_an2", 15f, -9f, false),
                WorldWisp("w_an3", -11f, 19f, true),
                WorldWisp("w_an4", 11f, 19f, false),
                WorldWisp("w_an5", 0f, -2f, true)
            )
        )
    }

    /**
     * Shortest-path BFS over zone portals so the quest compass points directly to the
     * connecting portal even when the target quest lies several realms away.
     */
    fun nextPortalToward(currentZone: SpiralZone, targetZone: SpiralZone): WorldPortal? {
        val currentContent = getZoneContent(currentZone)
        if (currentZone == targetZone) return null
        val direct = currentContent.portals.firstOrNull { it.targetZone == targetZone }
        if (direct != null) return direct

        val queue = ArrayDeque<Pair<SpiralZone, WorldPortal>>()
        val visited = mutableSetOf(currentZone)
        for (p in currentContent.portals) {
            if (visited.add(p.targetZone)) {
                queue.addLast(p.targetZone to p)
            }
        }
        while (queue.isNotEmpty()) {
            val (z, firstHop) = queue.removeFirst()
            if (z == targetZone) return firstHop
            for (nextP in getZoneContent(z).portals) {
                if (visited.add(nextP.targetZone)) {
                    queue.addLast(nextP.targetZone to firstHop)
                }
            }
        }
        return currentContent.portals.firstOrNull()
    }

    /**
     * When a teammate joins a co-op battle:
     * - Regular battles add another copy of the host enemy.
     * - Boss battles add the highest non-boss enemy in that zone (or just below the boss globally).
     */
    fun reinforcementEnemyFor(hostEnemy: EnemyTemplate, zoneName: String): EnemyTemplate {
        if (!hostEnemy.isBoss) return hostEnemy
        val zone = SpiralZone.entries.firstOrNull { it.displayName == zoneName }
        val zoneNonBoss = zone?.let { z ->
            getZoneContent(z).enemies
                .map { it.enemy }
                .filter { !it.isBoss && it.id != hostEnemy.id }
                .maxByOrNull { it.rank * 100_000 + it.maxHp }
        }
        if (zoneNonBoss != null) return zoneNonBoss

        return enemyTemplates.values
            .filter { !it.isBoss && it.id != hostEnemy.id && it.rank <= hostEnemy.rank }
            .maxByOrNull { it.rank * 100_000 + it.maxHp }
            ?: enemyTemplates.values
                .filter { !it.isBoss }
                .maxByOrNull { it.rank * 100_000 + it.maxHp }
            ?: hostEnemy
    }
}
