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
        get() = hatColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices }
            ?.let { WizardAppearanceCatalog.gearDyeColors[it] }

    val robeDyeColor: AppearanceSwatch?
        get() = robeColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices }
            ?.let { WizardAppearanceCatalog.gearDyeColors[it] }

    val wandDyeColor: AppearanceSwatch?
        get() = wandColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices }
            ?.let { WizardAppearanceCatalog.gearDyeColors[it] }

    val petDyeColor: AppearanceSwatch?
        get() = petColorIndex.takeIf { it in WizardAppearanceCatalog.gearDyeColors.indices }
            ?.let { WizardAppearanceCatalog.gearDyeColors[it] }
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
        AppearanceSwatch("Crimson Ruby", 0.86f, 0.20f, 0.22f),
        AppearanceSwatch("Solar Gold", 0.96f, 0.76f, 0.22f),
        AppearanceSwatch("Emerald", 0.18f, 0.72f, 0.40f),
        AppearanceSwatch("Frost Sapphire", 0.24f, 0.62f, 0.95f),
        AppearanceSwatch("Storm Amethyst", 0.56f, 0.28f, 0.88f),
        AppearanceSwatch("Obsidian", 0.16f, 0.16f, 0.22f),
        AppearanceSwatch("Moonstone", 0.84f, 0.89f, 0.96f),
        AppearanceSwatch("Rose Quartz", 0.90f, 0.44f, 0.66f),
        AppearanceSwatch("Twilight Indigo", 0.24f, 0.26f, 0.64f),
        AppearanceSwatch("Teal Lagoon", 0.16f, 0.70f, 0.74f),
        AppearanceSwatch("Copper Ember", 0.86f, 0.44f, 0.16f),
        AppearanceSwatch("Astral Ivory", 0.95f, 0.91f, 0.80f)
    )

    fun dyeColorLabel(index: Int): String =
        gearDyeColors.getOrNull(index)?.label ?: "Default"
}

object WizardNameGenerator {
    private val maleFirstNames = listOf(
        "Aldric", "Bastian", "Caelum", "Darian", "Evander", "Faelan",
        "Gideon", "Hadrian", "Icarus", "Julian", "Kaelen", "Leander",
        "Magnus", "Nolan", "Orion", "Percival", "Quentin", "Rowan",
        "Soren", "Theron", "Uther", "Valen", "Wren", "Zephyrus"
    )

    private val femaleFirstNames = listOf(
        "Aurelia", "Briar", "Celeste", "Dahlia", "Elara", "Freya",
        "Gwen", "Helena", "Isolde", "Juniper", "Kestrel", "Lyra",
        "Mirabel", "Nadia", "Ophelia", "Phoebe", "Quinn", "Rosalind",
        "Seraphina", "Thalia", "Undine", "Vespera", "Willow", "Zinnia"
    )

    private val arcaneSurnames = listOf(
        "Ashborn", "Brightveil", "Crestfall", "Dawnstar", "Emberwind", "Frostweave",
        "Galeheart", "Hallow", "Ironbark", "Moonshade", "Nightbloom", "Oakenshield",
        "Pyreborn", "Ravencrest", "Skywarden", "Starweaver", "Stormcaller", "Sunspire",
        "Thornwood", "Voidwalker", "Whisper", "Winterborne", "Wyrmbane", "Zephyr"
    )

    private val petNames = listOf(
        "Sparky", "Cinderpaw", "Pebble", "Zephyr", "Nyx", "Lumina",
        "Pippin", "Bramble", "Glimmer", "Cobalt", "Saffron", "Wisp",
        "Mochi", "Ember", "Starling", "Clover", "Biscuit", "Nimbus",
        "Thistle", "Echo", "Flicker", "Puddles", "Sprout", "Aether",
        "Comet", "Kip", "Maple", "Runepaw"
    )

    fun randomWizardName(isFemale: Boolean, excluding: String? = null): String {
        val pool = if (isFemale) femaleFirstNames else maleFirstNames
        val normalizedExcluded = excluding?.trim()
        repeat(16) {
            val first = pool.random()
            val candidate = if (kotlin.random.Random.nextInt(100) < 75) {
                val surname = arcaneSurnames.random()
                val joined = "$first $surname"
                if (joined.length <= 24) joined else first
            } else {
                first
            }
            if (candidate.length in 2..24 && !candidate.equals(normalizedExcluded, ignoreCase = true)) {
                return candidate
            }
        }
        return pool.firstOrNull { !it.equals(normalizedExcluded, ignoreCase = true) } ?: pool.first()
    }

    fun randomPetName(excluding: String? = null): String {
        val normalizedExcluded = excluding?.trim()
        val choices = petNames.filter { !it.equals(normalizedExcluded, ignoreCase = true) }
        return (choices.ifEmpty { petNames }).random()
    }
}
