package com.example.model

import androidx.compose.ui.graphics.Color

data class AppearanceSwatch(
    val label: String,
    val r: Float,
    val g: Float,
    val b: Float
) {
    val composeColor: Color get() = Color(r, g, b)
}

data class WizardAppearance(
    val skinToneIndex: Int = 1,
    val hairStyleIndex: Int = 0,
    val hairColorIndex: Int = 1,
    val hatStyleIndex: Int = 0,
    val robeTrimColorIndex: Int = 0,
    val isFemale: Boolean = false,
    val hatColorIndex: Int = -1,
    val robeColorIndex: Int = -1,
    val wandColorIndex: Int = -1,
    val petColorIndex: Int = -1
) {
    val skinTone: AppearanceSwatch
        get() = WizardAppearanceCatalog.skinTones[skinToneIndex.coerceIn(0, WizardAppearanceCatalog.skinTones.lastIndex)]

    val hairStyleName: String
        get() = WizardAppearanceCatalog.hairStyles[hairStyleIndex.coerceIn(0, WizardAppearanceCatalog.hairStyles.lastIndex)]

    val hairColor: AppearanceSwatch
        get() = WizardAppearanceCatalog.hairColors[hairColorIndex.coerceIn(0, WizardAppearanceCatalog.hairColors.lastIndex)]

    val hatStyleName: String
        get() = WizardAppearanceCatalog.hatStyles[hatStyleIndex.coerceIn(0, WizardAppearanceCatalog.hatStyles.lastIndex)]

    val robeTrimColor: AppearanceSwatch
        get() = WizardAppearanceCatalog.robeTrimColors[robeTrimColorIndex.coerceIn(0, WizardAppearanceCatalog.robeTrimColors.lastIndex)]

    val hatDyeColor: AppearanceSwatch?
        get() = WizardAppearanceCatalog.gearDyeColors.getOrNull(hatColorIndex)

    val robeDyeColor: AppearanceSwatch?
        get() = WizardAppearanceCatalog.gearDyeColors.getOrNull(robeColorIndex)

    val wandDyeColor: AppearanceSwatch?
        get() = WizardAppearanceCatalog.gearDyeColors.getOrNull(wandColorIndex)

    val petDyeColor: AppearanceSwatch?
        get() = WizardAppearanceCatalog.gearDyeColors.getOrNull(petColorIndex)
}

object WizardAppearanceCatalog {
    val skinTones: List<AppearanceSwatch> = listOf(
        AppearanceSwatch("Porcelain", 0.97f, 0.85f, 0.77f),
        AppearanceSwatch("Warm Ivory", 0.93f, 0.78f, 0.66f),
        AppearanceSwatch("Olive Tan", 0.82f, 0.64f, 0.49f),
        AppearanceSwatch("Golden Bronze", 0.70f, 0.50f, 0.35f),
        AppearanceSwatch("Rich Umber", 0.52f, 0.35f, 0.24f),
        AppearanceSwatch("Deep Espresso", 0.35f, 0.22f, 0.15f)
    )

    val hairStyles: List<String> = listOf(
        "Short Tapered",
        "Long Flowing",
        "Spiky Crest",
        "Twin Braids",
        "Side Swept"
    )

    val hairColors: List<AppearanceSwatch> = listOf(
        AppearanceSwatch("Raven", 0.12f, 0.12f, 0.16f),
        AppearanceSwatch("Chestnut", 0.36f, 0.22f, 0.14f),
        AppearanceSwatch("Golden", 0.86f, 0.70f, 0.32f),
        AppearanceSwatch("Auburn", 0.65f, 0.24f, 0.14f),
        AppearanceSwatch("Silver", 0.84f, 0.87f, 0.92f),
        AppearanceSwatch("Astral Violet", 0.48f, 0.28f, 0.78f),
        AppearanceSwatch("Ember Red", 0.78f, 0.18f, 0.20f)
    )

    val hatStyles: List<String> = listOf(
        "Pointed Brim",
        "Archmage Circlet",
        "Scholar Beret",
        "No Hat"
    )

    val robeTrimColors: List<AppearanceSwatch> = listOf(
        AppearanceSwatch("Astral Gold", 0.94f, 0.76f, 0.26f),
        AppearanceSwatch("Frost Silver", 0.78f, 0.86f, 0.95f),
        AppearanceSwatch("Ruby Crimson", 0.84f, 0.22f, 0.28f),
        AppearanceSwatch("Verdant Jade", 0.18f, 0.74f, 0.48f),
        AppearanceSwatch("Twilight Indigo", 0.38f, 0.30f, 0.78f),
        AppearanceSwatch("Obsidian Trim", 0.22f, 0.22f, 0.28f)
    )

    val gearDyeColors: List<AppearanceSwatch> = listOf(
        AppearanceSwatch("Scarlet Flame", 0.86f, 0.22f, 0.18f),
        AppearanceSwatch("Frost Sapphire", 0.22f, 0.56f, 0.92f),
        AppearanceSwatch("Storm Amethyst", 0.54f, 0.24f, 0.86f),
        AppearanceSwatch("Myth Gold", 0.92f, 0.72f, 0.20f),
        AppearanceSwatch("Emerald Life", 0.16f, 0.68f, 0.36f),
        AppearanceSwatch("Twilight Plum", 0.42f, 0.18f, 0.52f),
        AppearanceSwatch("Midnight Onyx", 0.15f, 0.15f, 0.22f),
        AppearanceSwatch("Ivory Pearl", 0.90f, 0.91f, 0.95f),
        AppearanceSwatch("Solar Amber", 0.96f, 0.54f, 0.16f),
        AppearanceSwatch("Celestial Teal", 0.16f, 0.76f, 0.78f),
        AppearanceSwatch("Coral Rose", 0.88f, 0.34f, 0.56f),
        AppearanceSwatch("Royal Cobalt", 0.20f, 0.28f, 0.74f)
    )

    fun normalizeDyeIndex(index: Int): Int =
        if (index in gearDyeColors.indices) index else -1
}

object WizardNameGenerator {
    private val maleFirstNames = listOf(
        "Valerian", "Kaelen", "Alden", "Caspian", "Orion",
        "Dorian", "Alaric", "Theron", "Lucian", "Rowan",
        "Evander", "Soren", "Malakor", "Cyrus", "Gideon"
    )

    private val femaleFirstNames = listOf(
        "Vespera", "Lyra", "Seraphina", "Aurelia", "Isolde",
        "Celeste", "Sylvi", "Freya", "Morgana", "Nyx",
        "Elowen", "Sabrina", "Astrid", "Selene", "Kira"
    )

    private val surnames = listOf(
        "Starweaver", "Flameheart", "Frostblade", "Stormsinger", "Dawnwhisper",
        "Nightbloom", "Ashborne", "Skywarden", "Suncrest", "Moonshadow",
        "Ironwood", "Runecaster", "Spellbinder", "Thornvale", "Windrunner"
    )

    private val petNames = listOf(
        "Sparky", "Emberclaw", "Frostpaw", "Starwing", "Pip",
        "Cinder", "Nimbus", "Zephyr", "Bramble", "Tinker",
        "Whiskers", "Glimmer", "Solstice", "Pebble", "Nova",
        "Comet", "Shadow", "Clover", "Mochi", "Biscuit"
    )

    fun randomWizardName(
        isFemale: Boolean? = null,
        excluding: String? = null
    ): String {
        val pool = when (isFemale) {
            true -> femaleFirstNames
            false -> maleFirstNames
            null -> maleFirstNames + femaleFirstNames
        }
        repeat(10) {
            val first = pool.random()
            val last = surnames.random()
            val candidate = "$first $last".take(24).trim()
            if (candidate.length in 2..24 && !candidate.equals(excluding?.trim(), ignoreCase = true)) {
                return candidate
            }
        }
        val fallbackFirst = pool.random()
        val fallbackLast = surnames.random()
        return "$fallbackFirst $fallbackLast".take(24).trim()
    }

    fun randomPetName(excluding: String? = null): String {
        repeat(8) {
            val candidate = petNames.random().take(24).trim()
            if (!candidate.equals(excluding?.trim(), ignoreCase = true)) {
                return candidate
            }
        }
        return petNames.random().take(24).trim()
    }
}

