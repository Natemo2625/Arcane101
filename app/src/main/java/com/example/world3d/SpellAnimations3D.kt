package com.example.world3d

import com.example.model.MagicSchool
import com.example.model.SpellKind
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

/**
 * Bespoke sculpted 3D spell invocation, creature summon, projectile, buff/shield/trap,
 * and multi-target AoE VFX dispatcher for every spell in Arcane 101.
 */
object SpellAnimations3D {

    fun drawDuelSpellVfx(
        ctx: WorldRenderContext,
        state: WorldGameState,
        t: Float,
        p: Float,
        casterX: Float,
        casterZ: Float,
        targetX: Float,
        targetZ: Float,
        targetCoords: List<Pair<Float, Float>>
    ) {
        val spSchool = state.duelAnimSchool
        val sr = spSchool.r
        val sg = spSchool.g
        val sb = spSchool.b
        val ar = spSchool.accentColor.red
        val ag = spSchool.accentColor.green
        val ab = spSchool.accentColor.blue

        // Phase 1: School Casting Sigil Ring beneath & around Caster
        if (p < 0.42f) {
            val sigilGrowth = (p / 0.24f).coerceIn(0f, 1.18f)
            val fade = if (p > 0.30f) 1f - ((p - 0.30f) / 0.12f) else 1f
            ctx.drawMesh(
                ctx.torusMesh, casterX, 0.12f, casterZ,
                2.3f * sigilGrowth, 0.42f, 2.3f * sigilGrowth,
                rotY = t * 185f, r = sr, g = sg, b = sb, a = fade, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
            ctx.drawMesh(
                ctx.torusMesh, casterX, 1.32f + p * 0.95f, casterZ,
                1.35f * sigilGrowth, 0.52f, 1.35f * sigilGrowth,
                rotY = -t * 215f, rotX = 32f, r = ar, g = ag, b = ab, a = fade * 0.9f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
            for (s in 0..5) {
                val ang = s * (PI.toFloat() / 3f) + t * 3.8f
                ctx.drawMesh(
                    ctx.diamondMesh,
                    casterX + cos(ang) * 0.95f * sigilGrowth,
                    0.55f + p * 1.4f,
                    casterZ + sin(ang) * 0.95f * sigilGrowth,
                    0.12f, 0.24f, 0.12f, rotY = t * 160f,
                    r = ar, g = ag, b = ab, a = fade, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL
                )
            }
        }

        // Sputtering Fizzle Cloud
        if (state.duelAnimFizzled) {
            if (p in 0.24f..0.78f) {
                val fp = ((p - 0.24f) / 0.54f).coerceIn(0f, 1f)
                for (i in 0..6) {
                    val ang = i * 51.4f + t * 220f
                    val sx = casterX + cos(ang) * (0.20f + fp * 0.85f)
                    val sz = casterZ + sin(ang) * (0.20f + fp * 0.85f)
                    ctx.drawMesh(
                        ctx.rockMesh, sx, 1.45f - fp * 0.72f, sz,
                        0.16f, 0.16f, 0.16f, rotY = ang,
                        r = 0.48f, g = 0.48f, b = 0.56f, a = (1f - fp).coerceIn(0f, 1f), emissive = 0.35f, mat = MaterialPreset.SHADOW
                    )
                }
            }
            return
        }

        val rawId = state.duelAnimSpellId.lowercase()
        val isTreasureCard = rawId.startsWith("tc_")
        val id = normalizeSpellId(rawId)
        val targets = targetCoords.ifEmpty { listOf(targetX to targetZ) }
        val aimYaw = Math.toDegrees(atan2((targetX - casterX).toDouble(), (targetZ - casterZ).toDouble())).toFloat()

        if (isTreasureCard && p in 0.16f..0.78f) {
            drawTreasureCardGoldenAura(ctx, t, p, casterX, casterZ)
        }

        if (id == "pass" || id.isBlank()) {
            drawFocusPassOrGeneric(ctx, p, t, casterX, casterZ, targetX, targetZ, sr, sg, sb, ar, ag, ab)
            return
        }

        when (id) {
            // === CHARMS / BLADES / AURAS ===
            "fire_blade", "ice_blade", "storm_blade", "myth_blade", "life_blade", "death_blade", "balance_blade" ->
                drawSculptedSchoolBlade(ctx, t, p, targetX, targetZ, id, sr, sg, sb, ar, ag, ab)

            "ignite_aura", "galvanic_charm", "colossus_pact", "canopy_blade", "umbral_blade",
            "bladestorm", "item_fable_ward", "item_zenith_sharpen" ->
                drawSculptedSignatureAura(ctx, t, p, targetX, targetZ, id, sr, sg, sb, ar, ag, ab)

            // === SHIELDS / FORTRESSES ===
            "tower_shield", "glacial_fortress", "item_rime_bastion", "item_boreal_aegis" ->
                drawSculptedShield(ctx, t, p, targetX, targetZ, id)

            // === TRAPS / WEAKNESS ===
            "fire_trap", "ice_trap", "storm_trap", "myth_trap", "life_trap", "death_trap", "feint", "hex" ->
                drawSculptedTrap(ctx, t, p, casterX, casterZ, targetX, targetZ, id, sr, sg, sb, ar, ag, ab)

            "weakness" ->
                drawWeaknessShackle(ctx, t, p, targetX, targetZ, sr, sg, sb, ar, ag, ab)

            // === FIRE SPELLS ===
            "fire_cat" -> SpellAnimationsElemental3D.drawCinderLynx(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "fire_elf" -> SpellAnimationsElemental3D.drawEmberSprite(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "item_ember_lash" -> SpellAnimationsElemental3D.drawCinderLash(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "sunbird" -> SpellAnimationsElemental3D.drawSolarPhoenix(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "meteor_strike" -> SpellAnimationsElemental3D.drawMeteorShower(ctx, t, p, targets)
            "hephaestus" -> SpellAnimationsElemental3D.drawPyreWyrmAnvil(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "fire_dragon" -> SpellAnimationsElemental3D.drawMagmaDragonSweep(ctx, t, p, casterX, casterZ, targets)
            "item_helios_nova" -> SpellAnimationsElemental3D.drawHeliosNova(ctx, t, p, targets)
            "efreet" -> SpellAnimationsElemental3D.drawAshenEfreet(ctx, t, p, targetX, targetZ, aimYaw)
            "sun_serpent" -> SpellAnimationsElemental3D.drawHeliosSerpent(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)

            // === ICE SPELLS ===
            "frost_beetle" -> SpellAnimationsElemental3D.drawRimeScarab(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "evil_snowman" -> SpellAnimationsElemental3D.drawFrostGolem(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "blizzard" -> SpellAnimationsElemental3D.drawBlizzardHailstorm(ctx, t, p, targets)
            "ice_wyvern" -> SpellAnimationsElemental3D.drawGlacierWyvern(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "frost_giant" -> SpellAnimationsElemental3D.drawBorealTitanSlam(ctx, t, p, targets)
            "wool_mammoth" -> SpellAnimationsElemental3D.drawTundraMammoth(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "snow_angel" -> SpellAnimationsElemental3D.drawPermafrostSeraph(ctx, t, p, targetX, targetZ, aimYaw)

            // === STORM SPELLS ===
            "thunder_snake" -> SpellAnimationsElemental3D.drawVoltSerpent(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "lightning_bats" -> SpellAnimationsElemental3D.drawSparkWingSwarm(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "storm_shark" -> SpellAnimationsElemental3D.drawRiptideShark(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "tempest" -> SpellAnimationsElemental3D.drawMaelstromTempest(ctx, t, p, targets)
            "item_abyssal_surge" -> SpellAnimationsElemental3D.drawAbyssalSurge(ctx, t, p, targets)
            "kraken" -> SpellAnimationsElemental3D.drawAbyssalKraken(ctx, t, p, targetX, targetZ, isTcBolt = isTreasureCard)
            "storm_lord" -> SpellAnimationsElemental3D.drawThunderSovereign(ctx, t, p, targets)
            "leviathan" -> SpellAnimationsElemental3D.drawDeepseaLeviathan(ctx, t, p, targetX, targetZ, aimYaw)
            "storm_owl" -> SpellAnimationsElemental3D.drawAstralOwlDive(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "item_arc_jolt" -> SpellAnimationsElemental3D.drawArcJoltBolt(ctx, t, p, casterX, casterZ, targetX, targetZ)

            // === MYTH SPELLS ===
            "blood_bat" -> SpellAnimationsSpirit3D.drawRuneFangBat(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "troll" -> SpellAnimationsSpirit3D.drawStoneTrollClub(ctx, t, p, targetX, targetZ, aimYaw)
            "cyclops" -> SpellAnimationsSpirit3D.drawCyclopsTitan(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "humongofrog" -> SpellAnimationsSpirit3D.drawTitanToadSlam(ctx, t, p, targets)
            "minotaur" -> SpellAnimationsSpirit3D.drawLabyrinthBull(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "orthrus" -> SpellAnimationsSpirit3D.drawTwinCerberusAoE(ctx, t, p, targets)
            "medusa" -> SpellAnimationsSpirit3D.drawGorgonMedusa(ctx, t, p, targetX, targetZ, aimYaw)
            "basilisk" -> SpellAnimationsSpirit3D.drawCrownBasilisk(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "item_chronos_strike" -> SpellAnimationsSpirit3D.drawChronosShatter(ctx, t, p, targets)

            // === LIFE SPELLS ===
            "imp" -> SpellAnimationsSpirit3D.drawBramblelingImp(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "leprechaun" -> SpellAnimationsSpirit3D.drawCloverWarden(ctx, t, p, targetX, targetZ)
            "seraph" -> SpellAnimationsSpirit3D.drawRadiantSeraph(ctx, t, p, targetX, targetZ, aimYaw)
            "centaur" -> SpellAnimationsSpirit3D.drawStarwoodCentaur(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "forest_lord" -> SpellAnimationsSpirit3D.drawElderGroveWarden(ctx, t, p, targets)
            "gnomes" -> SpellAnimationsSpirit3D.drawEmeraldGuardians(ctx, t, p, targetX, targetZ)
            "sprite", "satyr", "rebirth", "item_dew_mending", "item_emerald_revival" ->
                SpellAnimationsSpirit3D.drawSylvanBloomHeal(ctx, t, p, targetX, targetZ, kindId = id)

            // === DEATH SPELLS ===
            "dark_sprite" -> SpellAnimationsSpirit3D.drawUmbralWisp(ctx, t, p, casterX, casterZ, targetX, targetZ)
            "ghoul", "item_soul_sip" -> SpellAnimationsSpirit3D.drawGraveclawDrain(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw, isSiphon = id == "item_soul_sip")
            "vampire" -> SpellAnimationsSpirit3D.drawCrimsonVampireDrain(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "wraith" -> SpellAnimationsSpirit3D.drawSoulReaperScythe(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "scarecrow", "item_eclipse_reap" -> SpellAnimationsSpirit3D.drawHarvestSpecterDrain(ctx, t, p, casterX, casterZ, targets, isEclipse = id == "item_eclipse_reap")
            "skeletal_dragon" -> SpellAnimationsSpirit3D.drawBoneWyrmBreath(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "dr_von" -> SpellAnimationsSpirit3D.drawCryptSovereign(ctx, t, p, casterX, casterZ, targetX, targetZ)

            // === BALANCE SPELLS ===
            "scarab" -> SpellAnimationsSpirit3D.drawDuneScarab(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "item_aether_spark" -> SpellAnimationsSpirit3D.drawAetherSpark(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "scorpion" -> SpellAnimationsSpirit3D.drawGildedScorpion(ctx, t, p, targetX, targetZ, aimYaw)
            "sandstorm" -> SpellAnimationsSpirit3D.drawSandstormCyclone(ctx, t, p, targets)
            "hydra" -> SpellAnimationsSpirit3D.drawTriadHydra(ctx, t, p, targetX, targetZ, aimYaw)
            "ra" -> SpellAnimationsSpirit3D.drawSolarSovereignRa(ctx, t, p, targets)
            "item_astral_cataclysm" -> SpellAnimationsSpirit3D.drawAstralCataclysm(ctx, t, p, targets)
            "chimera" -> SpellAnimationsSpirit3D.drawAstralChimera(ctx, t, p, targetX, targetZ, aimYaw)
            "sabertooth" -> SpellAnimationsSpirit3D.drawSabertooth(ctx, t, p, targetX, targetZ, aimYaw)
            "judgment" -> SpellAnimationsSpirit3D.drawAstralJudgment(ctx, t, p, targetX, targetZ, aimYaw)

            else -> drawFocusPassOrGeneric(ctx, p, t, casterX, casterZ, targetX, targetZ, sr, sg, sb, ar, ag, ab)
        }
    }

    private fun normalizeSpellId(rawId: String): String = when (rawId) {
        "tc_feint" -> "feint"
        "tc_meteor" -> "meteor_strike"
        "tc_tower_shield" -> "tower_shield"
        "tc_satyr" -> "satyr"
        "tc_storm_blade" -> "storm_blade"
        "tc_kraken" -> "kraken"
        "tc_balance_blade" -> "balance_blade"
        "tc_vampire" -> "vampire"
        "tc_dragon_ember" -> "fire_dragon"
        "tc_frost_giant" -> "frost_giant"
        "tc_judgment" -> "judgment"
        "tc_scarecrow" -> "scarecrow"
        "tc_gnomes" -> "gnomes"
        "tc_storm_owl" -> "storm_owl"
        "tc_sun_serpent" -> "sun_serpent"
        "tc_bladestorm" -> "bladestorm"
        else -> rawId
    }

    private fun drawTreasureCardGoldenAura(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float) {
        val fade = if (p > 0.62f) (0.78f - p) / 0.16f else 1f
        ctx.drawMesh(ctx.torusMesh, cx, 0.25f, cz, 2.0f, 0.35f, 2.0f, rotY = -t * 240f, r = 1.0f, g = 0.88f, b = 0.22f, a = fade * 0.9f, emissive = 0.98f, mat = MaterialPreset.METAL_GOLD)
        for (i in 0..3) {
            val ang = i * 90f + t * 200f
            ctx.drawMesh(ctx.diamondMesh, cx + cos(Math.toRadians(ang.toDouble())).toFloat() * 1.15f, 1.35f, cz + sin(Math.toRadians(ang.toDouble())).toFloat() * 1.15f, 0.16f, 0.28f, 0.16f, rotY = ang, r = 1.0f, g = 0.92f, b = 0.32f, a = fade, emissive = 0.98f)
        }
    }

    // ==================== CHARMS / BLADES / AURAS ====================

    private fun drawSculptedSchoolBlade(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float,
        id: String, sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p < 0.24f) return
        val bp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (bp > 0.78f) (1f - bp) / 0.22f else 1f
        val spin = t * 220f + bp * 360f
        val h = 1.95f + sin(bp * PI.toFloat()) * 0.45f
        for (i in 0..2) {
            val ang = spin + i * 120f
            val ox = cos(Math.toRadians(ang.toDouble())).toFloat() * 0.56f
            val oz = sin(Math.toRadians(ang.toDouble())).toFloat() * 0.56f
            ctx.drawMesh(ctx.bladeMesh, tx + ox, h, tz + oz, 0.18f, 0.52f, 0.10f, rotY = -ang, rotZ = 24f, r = sr, g = sg, b = sb, a = alpha, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        val ringMesh = if (id == "balance_blade") ctx.gearMesh else ctx.torusMesh
        ctx.drawMesh(ringMesh, tx, h - 0.15f, tz, 1.45f, 0.45f, 1.45f, rotY = -spin, r = ar, g = ag, b = ab, a = alpha, emissive = 0.85f, mat = MaterialPreset.METAL_GOLD)
    }

    private fun drawSculptedSignatureAura(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float,
        id: String, sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p < 0.24f) return
        val bp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (bp > 0.78f) (1f - bp) / 0.22f else 1f
        val spin = t * 240f
        val h = 1.85f + sin(bp * PI.toFloat()) * 0.42f
        when (id) {
            "bladestorm" -> {
                for (i in 0..5) {
                    val ang = spin + i * 60f
                    val ox = cos(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
                    val oz = sin(Math.toRadians(ang.toDouble())).toFloat() * 0.85f
                    ctx.drawMesh(ctx.bladeMesh, tx + ox, h + (i % 2) * 0.25f, tz + oz, 0.18f, 0.62f, 0.10f, rotY = -ang, rotZ = 22f, r = 1.0f, g = 0.88f, b = 0.28f, a = alpha, emissive = 0.95f)
                }
            }
            "item_zenith_sharpen" -> {
                ctx.drawMesh(ctx.gearMesh, tx, h, tz, 1.55f, 1.55f, 1.55f, rotY = spin, rotX = 72f, r = 1.0f, g = 0.90f, b = 0.30f, a = alpha, emissive = 0.96f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.torusMesh, tx, h, tz, 1.25f, 0.42f, 1.25f, rotY = -spin, rotZ = 48f, r = 0.44f, g = 0.92f, b = 1.0f, a = alpha, emissive = 0.95f)
            }
            "ignite_aura" -> {
                for (k in 0..3) {
                    val ang = spin + k * 90f
                    ctx.drawMesh(ctx.coneMesh, tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.75f, 1.15f, tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.75f, 0.20f, 1.15f, 0.20f, r = 1.0f, g = 0.48f, b = 0.12f, a = alpha, emissive = 0.96f, mat = MaterialPreset.LAVA)
                }
            }
            "galvanic_charm" -> {
                for (r in 0..1) {
                    ctx.drawMesh(ctx.torusMesh, tx, h - 0.1f, tz, 1.65f, 0.42f, 1.65f, rotY = spin, rotX = if (r == 0) 32f else -32f, r = 0.42f, g = 0.88f, b = 1.0f, a = alpha, emissive = 0.96f)
                }
            }
            "colossus_pact", "item_fable_ward" -> {
                ctx.drawMesh(ctx.archMesh, tx, 1.35f, tz, 1.55f, 1.75f, 0.65f, rotY = spin * 0.35f, r = 1.0f, g = 0.84f, b = 0.26f, a = alpha, emissive = 0.90f, mat = MaterialPreset.METAL_GOLD)
                ctx.drawMesh(ctx.bladeMesh, tx, h + 0.25f, tz, 0.24f, 0.95f, 0.12f, rotY = -spin, r = 0.34f, g = 0.66f, b = 1.0f, a = alpha, emissive = 0.95f)
            }
            "canopy_blade" -> {
                ctx.drawMesh(ctx.torusMesh, tx, h, tz, 1.55f, 0.45f, 1.55f, rotY = spin, r = 0.36f, g = 0.24f, b = 0.14f, a = alpha, mat = MaterialPreset.WOOD_BARK)
                for (i in 0..3) {
                    val ang = spin + i * 90f
                    ctx.drawMesh(ctx.canopyMesh, tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.76f, h, tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.76f, 0.28f, 0.28f, 0.28f, r = 0.24f, g = 0.96f, b = 0.48f, a = alpha, emissive = 0.90f)
                }
            }
            "umbral_blade" -> {
                ctx.drawMesh(ctx.torusMesh, tx, h, tz, 1.50f, 0.45f, 1.50f, rotY = spin, r = 0.22f, g = 0.14f, b = 0.32f, a = alpha, emissive = 0.82f, mat = MaterialPreset.METAL_OBSIDIAN)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawMesh(ctx.bladeMesh, tx + s * 0.65f, h, tz, 0.24f, 0.95f, 0.10f, rotY = spin, rotZ = s * 32f, r = 0.78f, g = 0.34f, b = 1.0f, a = alpha, emissive = 0.96f)
                }
            }
        }
        ctx.drawMesh(ctx.diamondMesh, tx, h + 0.35f, tz, 0.26f, 0.42f, 0.26f, rotY = -spin, r = ar, g = ag, b = ab, a = alpha, emissive = 0.96f)
    }

    private fun drawSculptedShield(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, id: String) {
        if (p < 0.24f) return
        val sp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (sp > 0.78f) (1f - sp) / 0.22f else 0.92f
        val isFortress = id == "glacial_fortress" || id == "item_boreal_aegis"
        val scale = sin(sp * PI.toFloat()).coerceAtLeast(0.25f) * (if (isFortress) 1.38f else 1.08f)
        val colR = if (id == "item_boreal_aegis") 0.56f else 0.42f
        val mesh = if (isFortress) ctx.columnMesh else ctx.diamondMesh
        for (i in 0..3) {
            val ang = i * 90f + t * 110f
            val rad = 0.78f * scale
            ctx.drawMesh(
                mesh,
                tx + cos(Math.toRadians(ang.toDouble())).toFloat() * rad,
                1.25f,
                tz + sin(Math.toRadians(ang.toDouble())).toFloat() * rad,
                0.28f * scale, if (isFortress) 1.25f * scale else 0.78f * scale, 0.14f, rotY = -ang,
                r = colR, g = 0.90f, b = 1.0f, a = alpha, emissive = 0.86f, mat = MaterialPreset.ICE_CRYSTAL
            )
        }
        ctx.drawMesh(
            ctx.torusMesh, tx, 1.15f, tz,
            1.75f * scale, 0.55f, 1.75f * scale, rotY = -t * 140f,
            r = if (id == "item_rime_bastion" || id == "item_boreal_aegis") 0.92f else 0.75f,
            g = 0.96f, b = 1.0f, a = alpha, emissive = 0.82f, mat = MaterialPreset.ICE_CRYSTAL
        )
    }

    private fun drawSculptedTrap(
        ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float,
        id: String, sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p < 0.24f) return
        val tp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (tp > 0.78f) (1f - tp) / 0.22f else 1f
        val snap = if (tp < 0.5f) (tp * 2f) else 1f
        ctx.drawMesh(ctx.ringMesh, tx, 0.10f, tz, 1.85f * snap, 0.35f, 1.85f * snap, rotY = t * 150f, r = sr, g = sg, b = sb, a = alpha, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        val jawMesh = when (id) {
            "myth_trap" -> ctx.columnMesh
            "life_trap" -> ctx.trunkMesh
            "hex" -> ctx.diamondMesh
            else -> ctx.hornMesh
        }
        for (i in 0..5) {
            val ang = i * 60f + t * 90f
            val rx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.88f
            val rz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.88f
            ctx.drawMesh(jawMesh, rx, 0.26f + (1f - snap) * 0.35f, rz, 0.10f, 0.58f, 0.10f, rotY = -ang, rotZ = 22f, r = ar, g = ag, b = ab, a = alpha, emissive = 0.90f, mat = MaterialPreset.METAL_OBSIDIAN)
        }
        if (id == "feint") {
            ctx.drawMesh(ctx.ringMesh, cx, 0.12f, cz, 1.28f, 0.35f, 1.28f, rotY = -t * 140f, r = 0.78f, g = 0.32f, b = 1.0f, a = alpha * 0.85f, emissive = 0.88f, mat = MaterialPreset.MAGIC_CRYSTAL)
        } else if (id == "hex") {
            ctx.drawMesh(ctx.diamondMesh, tx, 2.05f, tz, 0.28f, 0.38f, 0.28f, rotY = t * 200f, r = 1.0f, g = 0.42f, b = 0.88f, a = alpha, emissive = 0.95f)
        }
    }

    private fun drawWeaknessShackle(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p < 0.24f) return
        val wp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (wp > 0.78f) (1f - wp) / 0.22f else 1f
        for (ring in 0..1) {
            ctx.drawMesh(
                ctx.torusMesh, tx, 0.95f + ring * 0.65f, tz,
                1.35f - wp * 0.25f, 0.45f, 1.35f - wp * 0.25f,
                rotY = (if (ring == 0) 1f else -1f) * t * 180f, rotX = 18f,
                r = 0.28f + sr * 0.4f, g = 0.24f + sg * 0.4f, b = 0.32f + sb * 0.4f, a = alpha, emissive = 0.78f, mat = MaterialPreset.METAL_OBSIDIAN
            )
        }
        // Floating inverse hourglass cones over weakened target
        ctx.drawMesh(ctx.coneMesh, tx, 2.25f - wp * 0.35f, tz, 0.22f, 0.34f, 0.22f, rotX = 180f, r = ar, g = ag, b = ab, a = alpha, emissive = 0.92f)
        ctx.drawMesh(ctx.coneMesh, tx, 1.90f - wp * 0.35f, tz, 0.22f, 0.34f, 0.22f, r = ar, g = ag, b = ab, a = alpha, emissive = 0.92f)
    }

    // ==================== SHARED IMPACT / DRAIN / GENERIC ====================

    internal fun drawBurstImpact(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p < 0.60f) return
        val ip = ((p - 0.60f) / 0.40f).coerceIn(0f, 1f)
        val fade = (1f - ip).coerceIn(0f, 1f)
        val expand = 0.65f + ip * 2.25f
        ctx.drawMesh(ctx.sphereMesh, tx, 1.25f, tz, 0.85f + ip * 1.35f, 0.85f + ip * 1.35f, 0.85f + ip * 1.35f, r = sr, g = sg, b = sb, a = fade * 0.72f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
        ctx.drawMesh(ctx.torusMesh, tx, 0.16f, tz, expand * 1.32f, 0.48f, expand * 1.32f, rotY = -t * 165f, r = ar, g = ag, b = ab, a = fade, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (k in 0..5) {
            val ang = k * 60f + ip * 95f
            val rad = 0.45f + ip * 1.48f
            ctx.drawMesh(ctx.diamondMesh, tx + cos(ang) * rad, 1.25f + abs(sin(ang)) * 0.85f, tz + sin(ang) * rad, 0.18f, 0.28f, 0.18f, rotY = ang, r = ar, g = ag, b = ab, a = fade, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    internal fun drawDrainReturn(
        ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float
    ) {
        drawBurstImpact(ctx, t, p, tx, tz, sr, sg, sb, 0.25f, 0.98f, 0.56f)
        if (p >= 0.58f) {
            val ip = ((p - 0.58f) / 0.42f).coerceIn(0f, 1f)
            val fade = (1f - ip).coerceIn(0f, 1f)
            for (orb in 0..2) {
                val u = (ip * 1.25f - orb * 0.12f).coerceIn(0f, 1f)
                val rx = tx + (cx - tx) * u
                val rz = tz + (cz - tz) * u
                val ry = 1.25f + sin(u * PI.toFloat()) * (0.95f + orb * 0.25f)
                ctx.drawMesh(ctx.sphereMesh, rx, ry, rz, 0.28f, 0.28f, 0.28f, r = 0.24f, g = 0.98f, b = 0.56f, a = fade, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
    }

    private fun drawFocusPassOrGeneric(
        ctx: WorldRenderContext, p: Float, t: Float,
        cx: Float, cz: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p in 0.28f..0.72f) {
            val tp = ((p - 0.28f) / 0.44f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * tp
            val z = cz + (tz - cz) * tp
            val y = 1.45f + sin(tp * PI.toFloat()) * 1.1f
            ctx.drawMesh(ctx.diamondMesh, x, y, z, 0.36f, 0.36f, 0.62f, rotY = t * 240f, r = sr, g = sg, b = sb, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        drawBurstImpact(ctx, t, p, tx, tz, sr, sg, sb, ar, ag, ab)
    }
}
