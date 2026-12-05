package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.BalanceBronze
import com.example.ui.theme.BalanceSand
import com.example.ui.theme.DeathBone
import com.example.ui.theme.DeathPlum
import com.example.ui.theme.FireAmber
import com.example.ui.theme.FireCrimson
import com.example.ui.theme.IceFrost
import com.example.ui.theme.IceGlacier
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.LifeSage
import com.example.ui.theme.MythGold
import com.example.ui.theme.MythOchre
import com.example.ui.theme.StormBolt
import com.example.ui.theme.StormViolet

enum class MagicSchool(
    val displayName: String,
    val title: String,
    val primaryColor: Color,
    val accentColor: Color,
    val baseHp: Int,
    val baseAccuracy: Int,
    val motto: String,
    val r: Float,
    val g: Float,
    val b: Float
) {
    FIRE(
        displayName = "Fire",
        title = "Pyromancer",
        primaryColor = FireCrimson,
        accentColor = FireAmber,
        baseHp = 440,
        baseAccuracy = 75,
        motto = "Ignite the Astral Reach with blazing damage-over-time and fierce bursts.",
        r = 0.92f, g = 0.25f, b = 0.22f
    ),
    ICE(
        displayName = "Ice",
        title = "Thaumaturge",
        primaryColor = IceGlacier,
        accentColor = IceFrost,
        baseHp = 560,
        baseAccuracy = 80,
        motto = "Stand unyielding behind glacial shields and stalwart armor.",
        r = 0.12f, g = 0.72f, b = 0.90f
    ),
    STORM(
        displayName = "Storm",
        title = "Diviner",
        primaryColor = StormViolet,
        accentColor = StormBolt,
        baseHp = 400,
        baseAccuracy = 70,
        motto = "Command tempestuous lightning for unmatched single-hit devastation.",
        r = 0.52f, g = 0.22f, b = 0.85f
    ),
    MYTH(
        displayName = "Myth",
        title = "Conjurer",
        primaryColor = MythGold,
        accentColor = MythOchre,
        baseHp = 460,
        baseAccuracy = 80,
        motto = "Shatter wards and summon legendary creatures of ancient lore.",
        r = 0.88f, g = 0.56f, b = 0.12f
    ),
    LIFE(
        displayName = "Life",
        title = "Theurgist",
        primaryColor = LifeEmerald,
        accentColor = LifeSage,
        baseHp = 500,
        baseAccuracy = 90,
        motto = "Channel vibrant restoration and accurate, enduring nature magic.",
        r = 0.10f, g = 0.75f, b = 0.48f
    ),
    DEATH(
        displayName = "Death",
        title = "Necromancer",
        primaryColor = DeathPlum,
        accentColor = DeathBone,
        baseHp = 470,
        baseAccuracy = 85,
        motto = "Drain enemy vitality to sustain your own arcane life force.",
        r = 0.36f, g = 0.34f, b = 0.48f
    ),
    BALANCE(
        displayName = "Balance",
        title = "Sorcerer",
        primaryColor = BalanceBronze,
        accentColor = BalanceSand,
        baseHp = 490,
        baseAccuracy = 85,
        motto = "Harmonize universal blades, traps, and elemental sandstorms.",
        r = 0.76f, g = 0.48f, b = 0.18f
    );

    companion object {
        fun fromRaw(raw: String?): MagicSchool {
            return entries.firstOrNull { it.name == raw } ?: FIRE
        }
    }
}
