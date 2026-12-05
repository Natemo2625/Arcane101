package com.example.model

enum class SpiralZone(
    val displayName: String,
    val subtitle: String,
    val skyTop: Triple<Float, Float, Float>,
    val skyBottom: Triple<Float, Float, Float>,
    val groundPrimary: Triple<Float, Float, Float>,
    val groundSecondary: Triple<Float, Float, Float>,
    val pathColor: Triple<Float, Float, Float>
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
    val appearance: WizardAppearance = WizardAppearance()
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
    val tcDropId: String?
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
            tcDropId = "tc_feint"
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
            tcDropId = "tc_vampire"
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
            tcDropId = "tc_tower_shield"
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
            tcDropId = "tc_storm_blade"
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
            tcDropId = "tc_kraken"
        )
    ).associateBy { it.id }

    fun getZoneContent(zone: SpiralZone): ZoneContent = when (zone) {
        SpiralZone.WIZARD_COMMONS -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-10f, -12f, 4.5f, 11f, true, Triple(0.75f, 0.72f, 0.68f), Triple(0.22f, 0.35f, 0.78f)),
                WorldBuilding(11f, -11f, 4.8f, 12f, true, Triple(0.72f, 0.68f, 0.65f), Triple(0.75f, 0.25f, 0.25f)),
                WorldBuilding(-13f, 8f, 5.2f, 6.5f, false, Triple(0.55f, 0.42f, 0.32f), Triple(0.65f, 0.48f, 0.18f)),
                WorldBuilding(13f, 9f, 5.0f, 7.0f, false, Triple(0.48f, 0.45f, 0.58f), Triple(0.45f, 0.25f, 0.68f)),
                WorldBuilding(0f, -18f, 6.5f, 15f, true, Triple(0.80f, 0.78f, 0.74f), Triple(0.85f, 0.68f, 0.22f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_ambrose",
                    name = "Archmage Aldric",
                    role = "Starfall Headmaster",
                    school = MagicSchool.BALANCE,
                    x = 0f,
                    z = -6f,
                    dialogue = "Welcome back, young Wizard! Hone your spells in Silverhorn Glade's Duel Circles, or visit the Grand Exchange to trade Treasure Cards with fellow students.",
                    appearance = WizardAppearance(skinToneIndex = 1, hairStyleIndex = 1, hairColorIndex = 4, hatStyleIndex = 1, robeTrimColorIndex = 0)
                ),
                WorldNpc(
                    id = "npc_elik",
                    name = "Orin Brassbeard",
                    role = "Exchange Gear & Pet Merchant",
                    school = MagicSchool.MYTH,
                    x = -7.5f,
                    z = 4.5f,
                    dialogue = "Finest robes, aetherforged spears, and enchanted pets in the Astral Reach! Spend your hard-won Gold wisely.",
                    opensShop = true,
                    appearance = WizardAppearance(skinToneIndex = 2, hairStyleIndex = 2, hairColorIndex = 3, hatStyleIndex = 2, robeTrimColorIndex = 0)
                ),
                WorldNpc(
                    id = "npc_social_herald",
                    name = "Herald Lyra",
                    role = "Social Plaza & Trading Guide",
                    school = MagicSchool.LIFE,
                    x = 7.5f,
                    z = 4.5f,
                    dialogue = "Step into the Social Hub to chat in Starfall Plaza, add Wizards to your friends list, or trade Treasure Cards!",
                    opensSocial = true,
                    appearance = WizardAppearance(skinToneIndex = 3, hairStyleIndex = 3, hairColorIndex = 2, hatStyleIndex = 1, robeTrimColorIndex = 3)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("commons_duel_1", enemyTemplates.getValue("lost_soul"), 0f, 11f, 0.5f)
            ),
            portals = listOf(
                WorldPortal("portal_to_unicorn", "Silverhorn Glade", SpiralZone.UNICORN_WAY, 0f, 18f, 0f, -12f),
                WorldPortal("portal_to_triton", "Tempest Causeway", SpiralZone.TRITON_AVENUE, 16f, -2f, -12f, 0f)
            ),
            wisps = listOf(
                WorldWisp("w_c1", -4f, 0f, true),
                WorldWisp("w_c2", 4f, 0f, false)
            )
        )

        SpiralZone.UNICORN_WAY -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-14f, -10f, 4.2f, 9f, true, Triple(0.76f, 0.74f, 0.70f), Triple(0.18f, 0.65f, 0.45f)),
                WorldBuilding(14f, -8f, 4.2f, 9.5f, true, Triple(0.76f, 0.74f, 0.70f), Triple(0.25f, 0.58f, 0.85f)),
                WorldBuilding(-12f, 12f, 4.0f, 5.5f, false, Triple(0.50f, 0.48f, 0.45f), Triple(0.32f, 0.55f, 0.32f)),
                WorldBuilding(13f, 12f, 4.5f, 8.0f, true, Triple(0.65f, 0.62f, 0.60f), Triple(0.45f, 0.25f, 0.60f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_ceren",
                    name = "Lyris Dawnwatch",
                    role = "Silverhorn Glade Sentinel",
                    school = MagicSchool.MYTH,
                    x = -3.5f,
                    z = -9f,
                    dialogue = "Gloom Pixies and Blighted Husks have overrun the meadow! Step onto a glowing Duel Circle to engage them in turn-based spell combat.",
                    appearance = WizardAppearance(skinToneIndex = 0, hairStyleIndex = 1, hairColorIndex = 5, hatStyleIndex = 0, robeTrimColorIndex = 1)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("uw_fairy_1", enemyTemplates.getValue("dark_fairy"), -6f, 2f, 2.2f),
                WorldEnemySpawn("uw_fodder_1", enemyTemplates.getValue("rotting_fodder"), 6.5f, 4f, 2.5f),
                WorldEnemySpawn("uw_fairy_2", enemyTemplates.getValue("dark_fairy"), 0f, 12f, 1.8f)
            ),
            portals = listOf(
                WorldPortal("portal_uw_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, 0f, -17f, 0f, 12f),
                WorldPortal("portal_uw_triton", "Tempest Causeway", SpiralZone.TRITON_AVENUE, 0f, 18f, -12f, 0f)
            ),
            wisps = listOf(
                WorldWisp("w_u1", -8f, -4f, true),
                WorldWisp("w_u2", 8f, -4f, false),
                WorldWisp("w_u3", 0f, 5f, true),
                WorldWisp("w_u4", -5f, 11f, false)
            )
        )

        SpiralZone.TRITON_AVENUE -> ZoneContent(
            buildings = listOf(
                WorldBuilding(-14f, -13f, 5f, 12f, true, Triple(0.35f, 0.36f, 0.48f), Triple(0.48f, 0.22f, 0.78f)),
                WorldBuilding(14f, -13f, 5f, 12f, true, Triple(0.35f, 0.36f, 0.48f), Triple(0.48f, 0.22f, 0.78f)),
                WorldBuilding(14f, 10f, 6f, 14f, true, Triple(0.28f, 0.28f, 0.40f), Triple(0.88f, 0.70f, 0.20f))
            ),
            npcs = listOf(
                WorldNpc(
                    id = "npc_storm_warden",
                    name = "Warden Vance",
                    role = "Storm Canal Guardian",
                    school = MagicSchool.STORM,
                    x = -8f,
                    z = -4f,
                    dialogue = "The Abyssal Tidecaller channels immense Storm magic ahead. Stock up on Aegis Wards and Blades before entering the boss Duel Circle!",
                    appearance = WizardAppearance(skinToneIndex = 4, hairStyleIndex = 4, hairColorIndex = 0, hatStyleIndex = 2, robeTrimColorIndex = 4)
                )
            ),
            enemies = listOf(
                WorldEnemySpawn("ta_pirate_1", enemyTemplates.getValue("skeletal_pirate"), -2f, 3f, 2.2f),
                WorldEnemySpawn("ta_pirate_2", enemyTemplates.getValue("skeletal_pirate"), 4f, -6f, 2.0f),
                WorldEnemySpawn("ta_boss_kraken", enemyTemplates.getValue("kraken_cultist"), 9f, 5f, 0.6f)
            ),
            portals = listOf(
                WorldPortal("portal_ta_commons", "Starfall Plaza", SpiralZone.WIZARD_COMMONS, -17f, 0f, 11f, -2f),
                WorldPortal("portal_ta_unicorn", "Silverhorn Glade", SpiralZone.UNICORN_WAY, -10f, 15f, 0f, 12f)
            ),
            wisps = listOf(
                WorldWisp("w_t1", -4f, -8f, true),
                WorldWisp("w_t2", 2f, 8f, false),
                WorldWisp("w_t3", 5f, 0f, true)
            )
        )
    }
}
