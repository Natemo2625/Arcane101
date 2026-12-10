package com.example.audio

import com.example.model.MagicSchool
import com.example.model.SpiralZone

enum class SynthTimbre {
    HARP,
    FLUTE,
    BELL,
    STRINGS,
    BRASS,
    LUTE,
    ORGAN,
    SYNTH_ELECTRIC,
    DARK_CHOIR,
    MUSIC_BOX,
    OUD,
    MARIMBA
}

data class MusicScore(
    val id: String,
    val displayName: String,
    val bpm: Float,
    val rootMidi: Int,
    val chordProgression: List<IntArray>,
    val melodyOffsets: IntArray,
    val bassOffsets: IntArray,
    val arpPattern: IntArray,
    val melodyTimbre: SynthTimbre,
    val padTimbre: SynthTimbre,
    val percussionFlavor: Int = 0 // 0 = soft pulse, 1 = march snare, 2 = anvil chime, 3 = clockwork tick
) {
    override fun equals(other: Any?): Boolean = (other is MusicScore) && other.id == id
    override fun hashCode(): Int = id.hashCode()
}

object ArcaneMusicThemes {
    private const val REST = -999

    fun resolveSceneScore(
        inAuthOrMenu: Boolean,
        inDuel: Boolean,
        duelIsBoss: Boolean,
        duelIsPvp: Boolean,
        zone: SpiralZone,
        equippedCastleId: String
    ): MusicScore = when {
        inAuthOrMenu -> menuTheme
        inDuel && duelIsPvp -> duelPvpTheme
        inDuel && duelIsBoss -> duelBossTheme
        inDuel -> duelStandardTheme
        zone == SpiralZone.WIZARD_DORM -> castleThemes[equippedCastleId] ?: castleThemes.getValue("castle_dorm")
        else -> worldThemes[zone] ?: worldThemes.getValue(SpiralZone.WIZARD_COMMONS)
    }

    private val menuTheme = MusicScore(
        id = "menu_astral",
        displayName = "Astral Reach Overture",
        bpm = 84f,
        rootMidi = 62, // D4
        chordProgression = listOf(
            intArrayOf(0, 4, 7, 11),
            intArrayOf(2, 6, 9, 14),
            intArrayOf(-3, 0, 4, 7),
            intArrayOf(-5, -1, 2, 7)
        ),
        melodyOffsets = intArrayOf(
            0, REST, 4, 7, 11, REST, 9, 7,
            6, REST, 7, 9, 14, REST, 11, 9,
            7, REST, 4, 2, 0, REST, 2, 4,
            6, REST, 7, 11, 14, REST, 12, REST
        ),
        bassOffsets = intArrayOf(-12, -12, -10, -10, -15, -15, -17, -12),
        arpPattern = intArrayOf(0, 1, 2, 3, 2, 1, 0, 2),
        melodyTimbre = SynthTimbre.HARP,
        padTimbre = SynthTimbre.STRINGS,
        percussionFlavor = 0
    )

    private val duelStandardTheme = MusicScore(
        id = "duel_standard",
        displayName = "Arcane Duel Circle",
        bpm = 132f,
        rootMidi = 62, // D4 minor
        chordProgression = listOf(
            intArrayOf(0, 3, 7),
            intArrayOf(-2, 2, 5),
            intArrayOf(-4, 0, 3),
            intArrayOf(-5, -1, 2)
        ),
        melodyOffsets = intArrayOf(
            0, 3, 7, 3, 10, 7, 5, 3,
            2, 5, 8, 5, 12, 10, 8, 7,
            3, 7, 10, 7, 12, 10, 7, 5,
            3, 2, 0, -1, 2, 7, 12, REST
        ),
        bassOffsets = intArrayOf(-12, -12, -14, -14, -16, -16, -17, -14),
        arpPattern = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2),
        melodyTimbre = SynthTimbre.BRASS,
        padTimbre = SynthTimbre.STRINGS,
        percussionFlavor = 1
    )

    private val duelBossTheme = MusicScore(
        id = "duel_boss",
        displayName = "Titan's Reckoning",
        bpm = 142f,
        rootMidi = 60, // C4 harmonic minor
        chordProgression = listOf(
            intArrayOf(0, 3, 7),
            intArrayOf(-4, 0, 3),
            intArrayOf(-1, 2, 7),
            intArrayOf(-5, -1, 2)
        ),
        melodyOffsets = intArrayOf(
            0, 0, 7, 8, 7, 3, 2, 3,
            0, REST, 7, 11, 12, 11, 8, 7,
            8, 7, 5, 3, 2, 5, 7, REST,
            11, 12, 14, 15, 14, 11, 12, REST
        ),
        bassOffsets = intArrayOf(-12, -12, -16, -16, -13, -13, -17, -12),
        arpPattern = intArrayOf(0, 2, 1, 2, 0, 2, 1, 0),
        melodyTimbre = SynthTimbre.BRASS,
        padTimbre = SynthTimbre.DARK_CHOIR,
        percussionFlavor = 2
    )

    private val duelPvpTheme = MusicScore(
        id = "duel_pvp",
        displayName = "Sovereign Arena Clash",
        bpm = 138f,
        rootMidi = 64, // E4 dorian
        chordProgression = listOf(
            intArrayOf(0, 3, 7),
            intArrayOf(2, 5, 9),
            intArrayOf(-2, 2, 5),
            intArrayOf(0, 4, 7)
        ),
        melodyOffsets = intArrayOf(
            0, 7, 5, 3, 2, 5, 7, 9,
            10, 9, 7, 5, 7, REST, 12, 10,
            9, 7, 5, 3, 5, 7, 9, 12,
            14, 12, 9, 7, 5, 7, 12, REST
        ),
        bassOffsets = intArrayOf(-12, -12, -10, -10, -14, -14, -12, -12),
        arpPattern = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2),
        melodyTimbre = SynthTimbre.SYNTH_ELECTRIC,
        padTimbre = SynthTimbre.BRASS,
        percussionFlavor = 1
    )

    val worldThemes: Map<SpiralZone, MusicScore> = mapOf(
        SpiralZone.WIZARD_COMMONS to MusicScore(
            id = "world_commons",
            displayName = "Starfall Plaza",
            bpm = 104f,
            rootMidi = 67, // G4 major
            chordProgression = listOf(
                intArrayOf(0, 4, 7),
                intArrayOf(-5, -1, 2),
                intArrayOf(-3, 0, 4),
                intArrayOf(-7, -3, 2)
            ),
            melodyOffsets = intArrayOf(
                0, 4, 7, REST, 9, 7, 4, 2,
                0, 2, 4, 7, 12, REST, 11, 9,
                7, 4, 2, 4, 5, 7, 9, REST,
                11, 9, 7, 4, 2, REST, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -5, -17, -10, -15, -8, -19, -12),
            arpPattern = intArrayOf(0, 1, 2, 1, 0, 1, 2, 1),
            melodyTimbre = SynthTimbre.FLUTE,
            padTimbre = SynthTimbre.LUTE,
            percussionFlavor = 0
        ),
        SpiralZone.UNICORN_WAY to MusicScore(
            id = "world_unicorn",
            displayName = "Silverhorn Glade",
            bpm = 92f,
            rootMidi = 65, // F4 lydian
            chordProgression = listOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(2, 6, 9, 12),
                intArrayOf(-3, 0, 4, 7),
                intArrayOf(-5, -1, 2, 7)
            ),
            melodyOffsets = intArrayOf(
                0, REST, 4, 6, 7, REST, 11, 9,
                7, 6, 4, REST, 2, 4, 7, REST,
                9, 11, 12, REST, 11, 9, 7, 6,
                4, REST, 2, 0, 4, REST, 7, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -10, -10, -15, -15, -17, -12),
            arpPattern = intArrayOf(0, 2, 1, 3, 2, 1, 0, 2),
            melodyTimbre = SynthTimbre.HARP,
            padTimbre = SynthTimbre.FLUTE,
            percussionFlavor = 0
        ),
        SpiralZone.TRITON_AVENUE to MusicScore(
            id = "world_triton",
            displayName = "Tempest Causeway",
            bpm = 114f,
            rootMidi = 64, // E4 minor
            chordProgression = listOf(
                intArrayOf(0, 3, 7),
                intArrayOf(-5, -2, 2),
                intArrayOf(-4, 0, 3),
                intArrayOf(-2, 2, 5)
            ),
            melodyOffsets = intArrayOf(
                0, 3, 7, 10, 7, REST, 5, 3,
                2, 5, 7, REST, 10, 9, 7, 5,
                3, 7, 12, 10, 7, REST, 3, 2,
                0, REST, 2, 3, 5, 7, 3, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -17, -17, -16, -16, -14, -12),
            arpPattern = intArrayOf(0, 1, 2, 0, 1, 2, 1, 0),
            melodyTimbre = SynthTimbre.SYNTH_ELECTRIC,
            padTimbre = SynthTimbre.STRINGS,
            percussionFlavor = 1
        ),
        SpiralZone.EMBER_FORGE to MusicScore(
            id = "world_emberforge",
            displayName = "Emberforge Bastion",
            bpm = 118f,
            rootMidi = 62, // D4 phrygian dominant
            chordProgression = listOf(
                intArrayOf(0, 4, 7),
                intArrayOf(1, 5, 8),
                intArrayOf(-2, 2, 5),
                intArrayOf(0, 4, 7)
            ),
            melodyOffsets = intArrayOf(
                0, 1, 4, 7, 8, 7, 4, 1,
                0, REST, 4, 5, 7, 8, 10, 8,
                7, 5, 4, 1, 0, REST, 4, 7,
                12, 8, 7, 4, 1, 4, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -11, -11, -14, -14, -12, -5),
            arpPattern = intArrayOf(0, 2, 1, 2, 0, 2, 1, 2),
            melodyTimbre = SynthTimbre.BRASS,
            padTimbre = SynthTimbre.ORGAN,
            percussionFlavor = 2
        ),
        SpiralZone.GLACIER_SPIRE to MusicScore(
            id = "world_glacier",
            displayName = "Frostvault Citadel",
            bpm = 86f,
            rootMidi = 63, // Eb4 minor
            chordProgression = listOf(
                intArrayOf(0, 3, 7, 10),
                intArrayOf(-4, 0, 3, 7),
                intArrayOf(-2, 2, 5, 10),
                intArrayOf(-5, -2, 3, 7)
            ),
            melodyOffsets = intArrayOf(
                12, REST, 10, 7, 8, REST, 7, 3,
                5, REST, 7, 8, 10, REST, 12, REST,
                15, REST, 12, 10, 8, REST, 7, 5,
                3, REST, 5, 7, 10, REST, 12, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -16, -16, -14, -14, -17, -12),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 1, 0, 3),
            melodyTimbre = SynthTimbre.BELL,
            padTimbre = SynthTimbre.STRINGS,
            percussionFlavor = 0
        ),
        SpiralZone.SUNKEN_SANCTUM to MusicScore(
            id = "world_sanctum",
            displayName = "Celestial Observatory",
            bpm = 90f,
            rootMidi = 71, // B4 lydian
            chordProgression = listOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(-2, 2, 6, 9),
                intArrayOf(-5, -1, 4, 7),
                intArrayOf(-3, 1, 4, 9)
            ),
            melodyOffsets = intArrayOf(
                0, 4, 7, 11, 14, REST, 11, 7,
                6, REST, 9, 11, 12, 11, 9, 6,
                4, 7, 11, REST, 14, 16, 14, 11,
                9, REST, 7, 6, 4, REST, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -14, -14, -17, -17, -15, -12),
            arpPattern = intArrayOf(0, 2, 1, 3, 0, 3, 2, 1),
            melodyTimbre = SynthTimbre.BELL,
            padTimbre = SynthTimbre.HARP,
            percussionFlavor = 3
        ),
        SpiralZone.VERDANT_CANOPY to MusicScore(
            id = "world_canopy",
            displayName = "Emerald Canopy",
            bpm = 102f,
            rootMidi = 60, // C4 major pentatonic / mixolydian
            chordProgression = listOf(
                intArrayOf(0, 4, 7),
                intArrayOf(-2, 2, 7),
                intArrayOf(-5, 0, 4),
                intArrayOf(-7, -2, 2)
            ),
            melodyOffsets = intArrayOf(
                0, 2, 4, 7, 9, 7, 4, REST,
                5, 4, 2, 0, 2, 4, 7, REST,
                12, 9, 7, 4, 7, 9, 12, REST,
                10, 9, 7, 4, 2, 4, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -5, -14, -7, -17, -10, -19, -12),
            arpPattern = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2),
            melodyTimbre = SynthTimbre.MARIMBA,
            padTimbre = SynthTimbre.FLUTE,
            percussionFlavor = 0
        ),
        SpiralZone.GILDED_DUNES to MusicScore(
            id = "world_dunes",
            displayName = "Sunswept Dunes",
            bpm = 108f,
            rootMidi = 64, // E4 double harmonic
            chordProgression = listOf(
                intArrayOf(0, 4, 7),
                intArrayOf(1, 5, 8),
                intArrayOf(-1, 4, 7),
                intArrayOf(0, 4, 7)
            ),
            melodyOffsets = intArrayOf(
                0, 1, 4, 5, 7, 8, 11, 8,
                7, 5, 4, 1, 0, REST, 4, 7,
                8, 11, 12, 11, 8, 7, 5, 4,
                5, 4, 1, 0, 1, 4, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -11, -11, -13, -13, -12, -5),
            arpPattern = intArrayOf(0, 1, 2, 0, 2, 1, 0, 2),
            melodyTimbre = SynthTimbre.OUD,
            padTimbre = SynthTimbre.HARP,
            percussionFlavor = 1
        ),
        SpiralZone.CLOCKWORK_FOUNDRY to MusicScore(
            id = "world_clockwork",
            displayName = "Gearwork Foundry",
            bpm = 122f,
            rootMidi = 69, // A4 harmonic minor
            chordProgression = listOf(
                intArrayOf(0, 3, 7),
                intArrayOf(-4, 0, 5),
                intArrayOf(-1, 3, 7),
                intArrayOf(-5, -1, 2)
            ),
            melodyOffsets = intArrayOf(
                0, 3, 7, 11, 12, 11, 7, 3,
                5, 8, 12, 8, 7, 5, 3, 2,
                0, 7, 3, 11, 12, 7, 11, 12,
                14, 12, 11, 7, 5, 3, 2, 0
            ),
            bassOffsets = intArrayOf(-12, -5, -16, -9, -13, -5, -17, -12),
            arpPattern = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2),
            melodyTimbre = SynthTimbre.MUSIC_BOX,
            padTimbre = SynthTimbre.ORGAN,
            percussionFlavor = 3
        ),
        SpiralZone.SHADOWFEN_NECROPOLIS to MusicScore(
            id = "world_shadowfen",
            displayName = "Gloommarsh Keep",
            bpm = 84f,
            rootMidi = 61, // C#4 phrygian
            chordProgression = listOf(
                intArrayOf(0, 3, 7),
                intArrayOf(1, 5, 8),
                intArrayOf(-2, 1, 5),
                intArrayOf(-5, -1, 3)
            ),
            melodyOffsets = intArrayOf(
                0, REST, 1, 3, 7, REST, 8, 7,
                5, REST, 3, 1, 0, REST, -2, 0,
                3, REST, 7, 8, 10, REST, 8, 7,
                5, 3, 1, REST, 0, REST, -5, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -11, -11, -14, -14, -17, -12),
            arpPattern = intArrayOf(0, 2, 1, 0, 2, 1, 0, 2),
            melodyTimbre = SynthTimbre.ORGAN,
            padTimbre = SynthTimbre.DARK_CHOIR,
            percussionFlavor = 0
        ),
        SpiralZone.THUNDER_ARCHIPELAGO to MusicScore(
            id = "world_thunder",
            displayName = "Stormcrest Isles",
            bpm = 124f,
            rootMidi = 64, // E4 minor pentatonic
            chordProgression = listOf(
                intArrayOf(0, 3, 7),
                intArrayOf(-5, -2, 2),
                intArrayOf(-2, 2, 5),
                intArrayOf(0, 3, 7)
            ),
            melodyOffsets = intArrayOf(
                0, 3, 5, 7, 10, 7, 5, 3,
                12, 10, 7, 10, 12, REST, 15, 12,
                10, 7, 5, 7, 10, 12, 15, 12,
                10, 7, 5, 3, 0, 3, 7, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -17, -17, -14, -14, -12, -5),
            arpPattern = intArrayOf(0, 1, 2, 1, 2, 1, 0, 2),
            melodyTimbre = SynthTimbre.SYNTH_ELECTRIC,
            padTimbre = SynthTimbre.BRASS,
            percussionFlavor = 1
        ),
        SpiralZone.ASTRAL_NEXUS to MusicScore(
            id = "world_astral_nexus",
            displayName = "Aether Zenith",
            bpm = 98f,
            rootMidi = 66, // F#4 lydian
            chordProgression = listOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(2, 6, 9, 14),
                intArrayOf(-1, 4, 7, 11),
                intArrayOf(-3, 2, 6, 9)
            ),
            melodyOffsets = intArrayOf(
                0, 4, 7, 11, 14, REST, 16, 14,
                11, 9, 7, 6, 7, REST, 11, 14,
                18, REST, 16, 14, 11, 7, 6, 4,
                7, REST, 11, 14, 19, REST, 16, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -10, -10, -13, -13, -15, -12),
            arpPattern = intArrayOf(0, 1, 2, 3, 1, 2, 3, 2),
            melodyTimbre = SynthTimbre.HARP,
            padTimbre = SynthTimbre.BELL,
            percussionFlavor = 3
        )
    )

    val castleThemes: Map<String, MusicScore> = mapOf(
        "castle_dorm" to MusicScore(
            id = "castle_dorm",
            displayName = "Starfall Student Dorm",
            bpm = 88f,
            rootMidi = 60, // C4 major
            chordProgression = listOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(-3, 0, 4, 7),
                intArrayOf(-7, -3, 0, 4),
                intArrayOf(-5, -1, 2, 7)
            ),
            melodyOffsets = intArrayOf(
                4, REST, 7, 11, 12, REST, 9, 7,
                4, REST, 2, 4, 7, REST, 5, 4,
                0, REST, 4, 7, 9, REST, 11, 9,
                7, REST, 5, 4, 2, REST, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -15, -15, -19, -19, -17, -12),
            arpPattern = intArrayOf(0, 1, 2, 3, 2, 1, 0, 2),
            melodyTimbre = SynthTimbre.MUSIC_BOX,
            padTimbre = SynthTimbre.LUTE,
            percussionFlavor = 0
        ),
        "castle_glade_cottage" to MusicScore(
            id = "castle_glade_cottage",
            displayName = "Silverhorn Meadow Villa",
            bpm = 94f,
            rootMidi = 67, // G4 major pentatonic
            chordProgression = listOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(-5, -1, 2, 7),
                intArrayOf(-3, 0, 4, 9),
                intArrayOf(-7, -3, 0, 4)
            ),
            melodyOffsets = intArrayOf(
                7, 9, 12, REST, 11, 9, 7, 4,
                2, 4, 7, REST, 9, 7, 4, 2,
                0, 4, 7, 9, 12, REST, 14, 12,
                9, 7, 4, 2, 4, REST, 7, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -17, -17, -15, -15, -19, -12),
            arpPattern = intArrayOf(0, 2, 1, 3, 0, 2, 1, 2),
            melodyTimbre = SynthTimbre.FLUTE,
            padTimbre = SynthTimbre.HARP,
            percussionFlavor = 0
        ),
        "castle_pyre_keep" to MusicScore(
            id = "castle_pyre_keep",
            displayName = "Emberforge Basalt Keep",
            bpm = 96f,
            rootMidi = 62, // D4 dorian
            chordProgression = listOf(
                intArrayOf(0, 3, 7),
                intArrayOf(2, 5, 9),
                intArrayOf(-2, 2, 5),
                intArrayOf(-5, -2, 2)
            ),
            melodyOffsets = intArrayOf(
                0, REST, 3, 7, 9, 7, 5, 3,
                2, REST, 5, 9, 10, 9, 7, 5,
                3, 5, 7, REST, 10, 9, 7, 3,
                2, 0, -2, 0, 3, REST, 7, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -10, -10, -14, -14, -17, -12),
            arpPattern = intArrayOf(0, 1, 2, 1, 0, 2, 1, 2),
            melodyTimbre = SynthTimbre.LUTE,
            padTimbre = SynthTimbre.BRASS,
            percussionFlavor = 2
        ),
        "castle_frost_manor" to MusicScore(
            id = "castle_frost_manor",
            displayName = "Permafrost Crystal Manor",
            bpm = 82f,
            rootMidi = 66, // F#4 minor
            chordProgression = listOf(
                intArrayOf(0, 3, 7, 10),
                intArrayOf(-4, 0, 3, 7),
                intArrayOf(-2, 2, 5, 9),
                intArrayOf(-5, -1, 2, 7)
            ),
            melodyOffsets = intArrayOf(
                12, 10, 7, REST, 8, 7, 3, REST,
                5, 7, 10, REST, 12, 14, 12, 10,
                7, 8, 10, 12, 15, REST, 14, 12,
                10, 7, 5, 3, 2, REST, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -16, -16, -14, -14, -17, -12),
            arpPattern = intArrayOf(0, 2, 3, 1, 0, 3, 2, 1),
            melodyTimbre = SynthTimbre.BELL,
            padTimbre = SynthTimbre.STRINGS,
            percussionFlavor = 0
        ),
        "castle_solar_pyramid" to MusicScore(
            id = "castle_solar_pyramid",
            displayName = "Sunswept Pharaoh Estate",
            bpm = 98f,
            rootMidi = 62, // D4 phrygian
            chordProgression = listOf(
                intArrayOf(0, 4, 7),
                intArrayOf(1, 5, 8),
                intArrayOf(-2, 2, 5),
                intArrayOf(0, 4, 7)
            ),
            melodyOffsets = intArrayOf(
                7, 8, 7, 4, 5, 4, 1, 0,
                1, 4, 7, 8, 12, REST, 8, 7,
                4, 5, 7, 8, 10, 8, 7, 4,
                1, 4, 5, 4, 1, 0, 4, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -11, -11, -14, -14, -12, -5),
            arpPattern = intArrayOf(0, 1, 2, 0, 1, 2, 1, 0),
            melodyTimbre = SynthTimbre.OUD,
            padTimbre = SynthTimbre.HARP,
            percussionFlavor = 1
        ),
        "castle_wyrmspire_citadel" to MusicScore(
            id = "castle_wyrmspire_citadel",
            displayName = "Eclipse Wyrmspire Citadel",
            bpm = 86f,
            rootMidi = 58, // Bb3 minor
            chordProgression = listOf(
                intArrayOf(0, 3, 7, 11),
                intArrayOf(-4, 0, 3, 8),
                intArrayOf(-1, 3, 7, 10),
                intArrayOf(-5, -1, 2, 7)
            ),
            melodyOffsets = intArrayOf(
                12, REST, 11, 7, 8, REST, 7, 3,
                0, REST, 3, 7, 11, REST, 12, 8,
                7, REST, 5, 3, 2, REST, 7, 11,
                12, 11, 8, 7, 3, REST, 0, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -16, -16, -13, -13, -17, -12),
            arpPattern = intArrayOf(0, 2, 1, 3, 2, 0, 1, 3),
            melodyTimbre = SynthTimbre.ORGAN,
            padTimbre = SynthTimbre.DARK_CHOIR,
            percussionFlavor = 0
        ),
        "castle_abyssal_palace" to MusicScore(
            id = "castle_abyssal_palace",
            displayName = "Abyssal Tidecrest Palace",
            bpm = 92f,
            rootMidi = 64, // E4 dorian
            chordProgression = listOf(
                intArrayOf(0, 3, 7, 10),
                intArrayOf(2, 5, 9, 12),
                intArrayOf(-3, 0, 4, 7),
                intArrayOf(-2, 2, 5, 9)
            ),
            melodyOffsets = intArrayOf(
                0, 3, 7, 10, 9, REST, 7, 5,
                3, 5, 7, 12, 10, REST, 9, 7,
                5, 3, 2, 3, 7, REST, 10, 9,
                7, 5, 3, 2, 0, REST, 7, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -10, -10, -15, -15, -14, -12),
            arpPattern = intArrayOf(0, 1, 2, 3, 1, 2, 0, 3),
            melodyTimbre = SynthTimbre.HARP,
            padTimbre = SynthTimbre.BELL,
            percussionFlavor = 0
        ),
        "castle_clockwork_bastion" to MusicScore(
            id = "castle_clockwork_bastion",
            displayName = "Grand Gearwork Observatory",
            bpm = 110f,
            rootMidi = 67, // G4 harmonic minor
            chordProgression = listOf(
                intArrayOf(0, 3, 7),
                intArrayOf(-4, 0, 3),
                intArrayOf(-2, 2, 5),
                intArrayOf(-5, -1, 2)
            ),
            melodyOffsets = intArrayOf(
                0, 7, 3, 11, 12, 11, 7, 3,
                5, 12, 8, 12, 10, 8, 7, 5,
                3, 10, 7, 12, 14, 12, 11, 7,
                8, 7, 5, 3, 2, 7, 11, 12
            ),
            bassOffsets = intArrayOf(-12, -5, -16, -9, -14, -7, -17, -12),
            arpPattern = intArrayOf(0, 1, 2, 0, 2, 1, 0, 2),
            melodyTimbre = SynthTimbre.MUSIC_BOX,
            padTimbre = SynthTimbre.BRASS,
            percussionFlavor = 3
        ),
        "castle_aether_sanctuary" to MusicScore(
            id = "castle_aether_sanctuary",
            displayName = "Aether Zenith Sanctuary",
            bpm = 88f,
            rootMidi = 69, // A4 lydian
            chordProgression = listOf(
                intArrayOf(0, 4, 7, 11),
                intArrayOf(-2, 2, 6, 9),
                intArrayOf(-5, -1, 4, 7),
                intArrayOf(0, 4, 7, 11)
            ),
            melodyOffsets = intArrayOf(
                0, 4, 6, 7, 11, REST, 14, 11,
                9, 7, 6, 4, 7, REST, 11, 9,
                7, 11, 14, 16, 18, REST, 16, 14,
                11, 9, 7, 4, 6, REST, 12, REST
            ),
            bassOffsets = intArrayOf(-12, -12, -14, -14, -17, -17, -12, -5),
            arpPattern = intArrayOf(0, 2, 1, 3, 2, 1, 0, 3),
            melodyTimbre = SynthTimbre.HARP,
            padTimbre = SynthTimbre.STRINGS,
            percussionFlavor = 3
        )
    )

    fun pitchBiasForSchool(school: MagicSchool): Float = when (school) {
        MagicSchool.LIFE -> 1.18f
        MagicSchool.ICE -> 1.12f
        MagicSchool.MYTH -> 1.06f
        MagicSchool.STORM -> 1.02f
        MagicSchool.BALANCE -> 0.96f
        MagicSchool.FIRE -> 0.90f
        MagicSchool.DEATH -> 0.80f
    }
}
