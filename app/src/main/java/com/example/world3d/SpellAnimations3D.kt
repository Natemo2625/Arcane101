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
 * and multi-target AoE VFX renderer for every spell in Arcane 101.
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
        val id = normalizeSpellId(rawId)
        val targets = targetCoords.ifEmpty { listOf(targetX to targetZ) }
        val aimYaw = Math.toDegrees(atan2((targetX - casterX).toDouble(), (targetZ - casterZ).toDouble())).toFloat()

        // Pass / zero-pip focus shimmer
        if (id == "pass" || id.isBlank()) {
            drawFocusPassOrGeneric(ctx, state.duelAnimKind, p, t, casterX, casterZ, targetX, targetZ, sr, sg, sb, ar, ag, ab)
            return
        }

        // Dispatch by bespoke spell ID or fallback by SpellKind
        when (id) {
            // === CHARMS, SHIELDS, TRAPS, WEAKNESSES ===
            "fire_blade", "ice_blade", "storm_blade", "myth_blade", "life_blade", "death_blade",
            "balance_blade", "ignite_aura", "galvanic_charm", "colossus_pact", "canopy_blade",
            "umbral_blade", "bladestorm", "item_fable_ward", "item_zenith_sharpen" ->
                drawSculptedBlade(ctx, t, p, targetX, targetZ, sr, sg, sb, ar, ag, ab, isAura = id.contains("aura") || id.contains("storm") || id.contains("zenith"))

            "tower_shield", "glacial_fortress", "item_rime_bastion", "item_boreal_aegis" ->
                drawIceFortressShield(ctx, t, p, targetX, targetZ, isGrand = id == "glacial_fortress" || id == "item_boreal_aegis")

            "fire_trap", "ice_trap", "storm_trap", "myth_trap", "life_trap", "death_trap", "feint", "hex" ->
                drawSculptedTrap(ctx, t, p, casterX, casterZ, targetX, targetZ, sr, sg, sb, ar, ag, ab, isFeint = id == "feint")

            "weakness" ->
                drawWeaknessShackle(ctx, t, p, targetX, targetZ, sr, sg, sb, ar, ag, ab)

            // === FIRE SPELLS ===
            "fire_cat" -> drawCinderLynx(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "fire_elf", "item_ember_lash" -> drawEmberSpriteOrLash(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw, isLash = id == "item_ember_lash")
            "sunbird" -> drawSolarPhoenix(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "meteor_strike" -> drawMeteorShower(ctx, t, p, targets)
            "hephaestus" -> drawPyreWyrmAnvil(ctx, t, p, targetX, targetZ)
            "fire_dragon", "item_helios_nova" -> drawMagmaDragonSweep(ctx, t, p, casterX, casterZ, targets, isHelios = id == "item_helios_nova")
            "efreet" -> drawAshenEfreet(ctx, t, p, targetX, targetZ, aimYaw)
            "sun_serpent" -> drawHeliosSerpent(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)

            // === ICE SPELLS ===
            "frost_beetle" -> drawRimeScarab(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "evil_snowman" -> drawFrostGolem(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "blizzard" -> drawBlizzardHailstorm(ctx, t, p, targets)
            "ice_wyvern" -> drawGlacierWyvern(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "frost_giant" -> drawBorealTitanSlam(ctx, t, p, targets)
            "wool_mammoth" -> drawTundraMammoth(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "snow_angel" -> drawPermafrostSeraph(ctx, t, p, targetX, targetZ, aimYaw)

            // === STORM SPELLS ===
            "thunder_snake" -> drawVoltSerpent(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "lightning_bats" -> drawSparkWingSwarm(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "storm_shark" -> drawRiptideShark(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "tempest", "item_abyssal_surge" -> drawMaelstromTempest(ctx, t, p, targets)
            "kraken" -> drawAbyssalKraken(ctx, t, p, targetX, targetZ)
            "storm_lord" -> drawThunderSovereign(ctx, t, p, targets)
            "leviathan" -> drawDeepseaLeviathan(ctx, t, p, targetX, targetZ, aimYaw)
            "storm_owl" -> drawAstralOwlDive(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "item_arc_jolt" -> drawArcJoltBolt(ctx, t, p, casterX, casterZ, targetX, targetZ)

            // === MYTH SPELLS ===
            "blood_bat", "troll" -> drawStoneTrollClub(ctx, t, p, targetX, targetZ, aimYaw, isBat = id == "blood_bat")
            "cyclops" -> drawCyclopsTitan(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "humongofrog" -> drawTitanToadSlam(ctx, t, p, targets)
            "minotaur" -> drawLabyrinthBull(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "orthrus" -> drawTwinCerberusAoE(ctx, t, p, targets)
            "medusa", "basilisk", "item_chronos_strike" -> drawGorgonOrChronosShatter(ctx, t, p, targets, isChronos = id == "item_chronos_strike")

            // === LIFE SPELLS ===
            "imp", "leprechaun" -> drawCloverWarden(ctx, t, p, targetX, targetZ, isImp = id == "imp")
            "seraph" -> drawRadiantSeraph(ctx, t, p, targetX, targetZ, aimYaw)
            "centaur" -> drawStarwoodCentaur(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "forest_lord" -> drawElderGroveWarden(ctx, t, p, targets)
            "gnomes" -> drawEmeraldGuardians(ctx, t, p, targetX, targetZ)
            "sprite", "satyr", "rebirth", "item_dew_mending", "item_emerald_revival" ->
                drawSylvanBloomHeal(ctx, t, p, targetX, targetZ, isGrand = id == "rebirth" || id == "item_emerald_revival" || id == "satyr")

            // === DEATH SPELLS ===
            "dark_sprite" -> drawUmbralWisp(ctx, t, p, casterX, casterZ, targetX, targetZ)
            "ghoul", "item_soul_sip" -> drawGraveclawDrain(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "vampire" -> drawCrimsonVampireDrain(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "wraith" -> drawSoulReaperScythe(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "scarecrow", "item_eclipse_reap" -> drawHarvestSpecterDrain(ctx, t, p, casterX, casterZ, targets)
            "skeletal_dragon" -> drawBoneWyrmBreath(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw)
            "dr_von" -> drawCryptSovereign(ctx, t, p, casterX, casterZ, targetX, targetZ)

            // === BALANCE SPELLS ===
            "scarab", "item_aether_spark" -> drawDuneScarab(ctx, t, p, casterX, casterZ, targetX, targetZ, aimYaw, isSpark = id == "item_aether_spark")
            "scorpion" -> drawGildedScorpion(ctx, t, p, targetX, targetZ, aimYaw)
            "sandstorm" -> drawSandstormCyclone(ctx, t, p, targets)
            "hydra" -> drawTriadHydra(ctx, t, p, targetX, targetZ, aimYaw)
            "ra", "item_astral_cataclysm" -> drawSolarSovereignRa(ctx, t, p, targets)
            "chimera" -> drawAstralChimera(ctx, t, p, targetX, targetZ, aimYaw)
            "sabertooth", "judgment" -> drawSabertoothOrJudgment(ctx, t, p, targetX, targetZ, aimYaw, isJudgment = id == "judgment")

            else -> drawFocusPassOrGeneric(ctx, state.duelAnimKind, p, t, casterX, casterZ, targetX, targetZ, sr, sg, sb, ar, ag, ab)
        }
    }

    private fun normalizeSpellId(rawId: String): String {
        return when {
            rawId == "tc_feint" -> "feint"
            rawId == "tc_meteor" -> "meteor_strike"
            rawId == "tc_tower_shield" -> "tower_shield"
            rawId == "tc_satyr" -> "satyr"
            rawId == "tc_storm_blade" -> "storm_blade"
            rawId == "tc_kraken" -> "kraken"
            rawId == "tc_balance_blade" -> "balance_blade"
            rawId == "tc_vampire" -> "vampire"
            rawId == "tc_dragon_ember" -> "fire_dragon"
            rawId == "tc_frost_giant" -> "frost_giant"
            rawId == "tc_judgment" -> "judgment"
            rawId == "tc_scarecrow" -> "scarecrow"
            rawId == "tc_gnomes" -> "gnomes"
            rawId == "tc_storm_owl" -> "storm_owl"
            rawId == "tc_sun_serpent" -> "sun_serpent"
            rawId == "tc_bladestorm" -> "bladestorm"
            else -> rawId
        }
    }

    // ==================== CHARMS / SHIELDS / TRAPS ====================

    private fun drawSculptedBlade(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float, isAura: Boolean
    ) {
        if (p < 0.25f) return
        val bp = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
        val alpha = if (bp > 0.78f) (1f - bp) / 0.22f else 1f
        val spin = t * 220f + bp * 360f
        val h = 1.95f + sin(bp * PI.toFloat()) * 0.45f
        for (i in 0..2) {
            val ang = spin + i * 120f
            val rad = if (isAura) 0.75f else 0.56f
            val ox = cos(Math.toRadians(ang.toDouble())).toFloat() * rad
            val oz = sin(Math.toRadians(ang.toDouble())).toFloat() * rad
            ctx.drawMesh(
                ctx.bladeMesh, tx + ox, h, tz + oz,
                0.18f, 0.52f, 0.10f, rotY = -ang, rotZ = 24f,
                r = sr, g = sg, b = sb, a = alpha, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL
            )
        }
        ctx.drawMesh(
            ctx.torusMesh, tx, h - 0.15f, tz,
            1.45f, 0.45f, 1.45f, rotY = -spin,
            r = ar, g = ag, b = ab, a = alpha, emissive = 0.85f, mat = MaterialPreset.METAL_GOLD
        )
    }

    private fun drawIceFortressShield(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, isGrand: Boolean
    ) {
        if (p < 0.24f) return
        val sp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (sp > 0.78f) (1f - sp) / 0.22f else 0.92f
        val scale = sin(sp * PI.toFloat()).coerceAtLeast(0.25f) * (if (isGrand) 1.38f else 1.08f)
        for (i in 0..3) {
            val ang = i * 90f + t * 110f
            val rad = 0.75f * scale
            ctx.drawMesh(
                ctx.diamondMesh,
                tx + cos(Math.toRadians(ang.toDouble())).toFloat() * rad,
                1.25f,
                tz + sin(Math.toRadians(ang.toDouble())).toFloat() * rad,
                0.28f * scale, 0.78f * scale, 0.12f, rotY = -ang,
                r = 0.42f, g = 0.90f, b = 1.0f, a = alpha, emissive = 0.82f, mat = MaterialPreset.ICE_CRYSTAL
            )
        }
        ctx.drawMesh(
            ctx.torusMesh, tx, 1.15f, tz,
            1.75f * scale, 0.55f, 1.75f * scale, rotY = -t * 140f,
            r = 0.75f, g = 0.96f, b = 1.0f, a = alpha, emissive = 0.78f, mat = MaterialPreset.ICE_CRYSTAL
        )
    }

    private fun drawSculptedTrap(
        ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float, isFeint: Boolean
    ) {
        if (p < 0.25f) return
        val tp = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
        val alpha = if (tp > 0.78f) (1f - tp) / 0.22f else 1f
        val snap = if (tp < 0.5f) (tp * 2f) else 1f
        ctx.drawMesh(ctx.ringMesh, tx, 0.10f, tz, 1.85f * snap, 0.35f, 1.85f * snap, rotY = t * 150f, r = sr, g = sg, b = sb, a = alpha, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (i in 0..5) {
            val ang = i * 60f + t * 90f
            val rx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.88f
            val rz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.88f
            ctx.drawMesh(ctx.hornMesh, rx, 0.26f + (1f - snap) * 0.35f, rz, 0.09f, 0.56f, 0.09f, rotY = -ang, rotZ = 22f, r = ar, g = ag, b = ab, a = alpha, emissive = 0.90f, mat = MaterialPreset.METAL_OBSIDIAN)
        }
        if (isFeint) {
            ctx.drawMesh(ctx.ringMesh, cx, 0.12f, cz, 1.25f, 0.35f, 1.25f, rotY = -t * 140f, r = 0.75f, g = 0.32f, b = 1.0f, a = alpha * 0.85f, emissive = 0.85f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
    }

    private fun drawWeaknessShackle(
        ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float,
        sr: Float, sg: Float, sb: Float, ar: Float, ag: Float, ab: Float
    ) {
        if (p < 0.25f) return
        val wp = ((p - 0.25f) / 0.75f).coerceIn(0f, 1f)
        val alpha = if (wp > 0.78f) (1f - wp) / 0.22f else 1f
        for (ring in 0..1) {
            ctx.drawMesh(
                ctx.torusMesh, tx, 0.95f + ring * 0.65f, tz,
                1.35f - wp * 0.25f, 0.45f, 1.35f - wp * 0.25f,
                rotY = (if (ring == 0) 1f else -1f) * t * 180f, rotX = 18f,
                r = 0.28f + sr * 0.4f, g = 0.24f + sg * 0.4f, b = 0.32f + sb * 0.4f, a = alpha, emissive = 0.78f, mat = MaterialPreset.METAL_OBSIDIAN
            )
        }
        ctx.drawMesh(ctx.diamondMesh, tx, 2.15f - wp * 0.5f, tz, 0.30f, 0.45f, 0.30f, rotY = t * 140f, r = ar, g = ag, b = ab, a = alpha, emissive = 0.90f)
    }

    // ==================== FIRE SPELLS ====================

    private fun drawCinderLynx(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.26f..0.78f) {
            val lp = ((p - 0.26f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * lp
            val z = cz + (tz - cz) * lp
            val y = 0.65f + sin(lp * PI.toFloat()) * 1.55f
            ctx.drawLocal(ctx.capsuleMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.24f, 0.62f, 0.24f, rotX = 90f, r = 0.98f, g = 0.38f, b = 0.12f, emissive = 0.85f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.headMesh, x, y + 0.18f, z, yaw, 1f, 0f, 0f, 0.32f, 0.20f, 0.18f, 0.22f, r = 1.0f, g = 0.54f, b = 0.14f, emissive = 0.90f, mat = MaterialPreset.LAVA)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.coneMesh, x, y + 0.34f, z, yaw, 1f, s * 0.10f, 0f, 0.30f, 0.06f, 0.16f, 0.06f, rotZ = -s * 18f, r = 1.0f, g = 0.86f, b = 0.24f, emissive = 0.95f)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.42f, 0.12f, 1.0f, 0.86f, 0.25f)
    }

    private fun drawEmberSpriteOrLash(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float, isLash: Boolean) {
        if (p in 0.24f..0.72f) {
            val ep = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            if (!isLash) {
                val sx = cx + sin(t * 9f) * 0.45f
                val sz = cz + 0.65f * (if (tz < cz) -1f else 1f)
                ctx.drawLocal(ctx.torsoMesh, sx, 1.4f, sz, yaw, 1f, 0f, 0f, 0f, 0.16f, 0.36f, 0.16f, r = 1.0f, g = 0.44f, b = 0.10f, emissive = 0.88f, mat = MaterialPreset.LAVA)
                ctx.drawLocal(ctx.headMesh, sx, 1.72f, sz, yaw, 1f, 0f, 0f, 0f, 0.16f, 0.16f, 0.16f, r = 1.0f, g = 0.78f, b = 0.22f, emissive = 0.92f)
            }
            for (k in 0..2) {
                val kProg = (ep * 1.4f - k * 0.18f).coerceIn(0f, 1f)
                val bx = cx + (tx - cx) * kProg
                val bz = cz + (tz - cz) * kProg
                val by = 1.45f + sin(kProg * PI.toFloat()) * (0.8f + k * 0.35f)
                ctx.drawMesh(ctx.sphereMesh, bx, by, bz, 0.24f, 0.24f, 0.24f, r = 1.0f, g = 0.45f, b = 0.12f, emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.40f, 0.10f, 1.0f, 0.84f, 0.24f)
    }

    private fun drawSolarPhoenix(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val sp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 1.35f + sin(sp * PI.toFloat()) * 2.15f
            val flap = sin(t * 18f) * 34f
            ctx.drawLocal(ctx.capsuleMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.22f, 0.56f, 0.22f, rotX = 72f, r = 1.0f, g = 0.52f, b = 0.12f, emissive = 0.94f, mat = MaterialPreset.LAVA)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(
                    ctx.wingMesh, x, y + 0.08f, z, yaw, 1f,
                    pivotX = s * 0.14f, pivotY = 0f, pivotZ = 0f,
                    jointRotZ = s * flap, sx = s * 0.92f, sy = 0.46f, sz = 0.34f,
                    r = 1.0f, g = 0.84f, b = 0.20f, emissive = 0.96f, mat = MaterialPreset.LAVA
                )
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.58f, 0.12f, 1.0f, 0.92f, 0.28f)
    }

    private fun drawMeteorShower(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.26f..0.70f) {
            val mp = ((p - 0.26f) / 0.44f).coerceIn(0f, 1f)
            targets.forEachIndexed { idx, (tx, tz) ->
                for (m in 0..1) {
                    val delay = ((m * 0.14f + idx * 0.06f) % 0.26f)
                    val prog = ((mp - delay) / (1f - delay)).coerceIn(0f, 1f)
                    val my = (1f - prog) * 6.8f + 0.45f
                    val mx = tx + (1f - prog) * (if (m == 0) 1.8f else -1.6f)
                    val mz = tz + (1f - prog) * 1.4f
                    ctx.drawMesh(ctx.rockMesh, mx, my, mz, 0.62f, 0.62f, 0.62f, rotY = t * 240f, rotX = t * 180f, r = 0.98f, g = 0.38f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.LAVA)
                    ctx.drawMesh(ctx.torusMesh, mx, my + 0.35f, mz, 0.95f, 0.55f, 0.95f, rotY = t * 220f, r = 1.0f, g = 0.82f, b = 0.22f, emissive = 0.90f, mat = MaterialPreset.LAVA)
                }
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.38f, 0.10f, 1.0f, 0.84f, 0.22f) }
    }

    private fun drawPyreWyrmAnvil(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float) {
        if (p in 0.24f..0.72f) {
            val ap = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            val y = if (ap < 0.55f) 4.4f - ap * 6.5f else 0.85f
            ctx.drawMesh(ctx.boxMesh, tx, y + 0.4f, tz, 0.92f, 0.56f, 0.52f, rotY = 18f, r = 0.26f, g = 0.22f, b = 0.28f, emissive = 0.45f, mat = MaterialPreset.METAL_OBSIDIAN)
            ctx.drawMesh(ctx.coneMesh, tx, y + 0.95f, tz, 0.38f, 0.95f, 0.38f, r = 1.0f, g = 0.48f, b = 0.12f, emissive = 0.95f, mat = MaterialPreset.LAVA)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.45f, 0.10f, 1.0f, 0.82f, 0.22f)
    }

    private fun drawMagmaDragonSweep(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, targets: List<Pair<Float, Float>>, isHelios: Boolean) {
        if (p in 0.22f..0.78f) {
            val dp = ((p - 0.22f) / 0.56f).coerceIn(0f, 1f)
            val avgX = targets.map { it.first }.average().toFloat()
            val avgZ = targets.map { it.second }.average().toFloat()
            val arcX = cx + (avgX - cx) * (dp * 0.82f) + sin(dp * PI.toFloat() * 1.5f) * 1.2f
            val arcZ = cz + (avgZ - cz) * (dp * 0.82f)
            val arcY = 2.15f + sin(dp * PI.toFloat()) * 1.65f
            val dragonYaw = Math.toDegrees(atan2((avgX - cx).toDouble(), (avgZ - cz).toDouble())).toFloat()
            val flap = sin(t * 14f) * 34f
            val br = if (isHelios) 1.0f else 0.92f
            val bg = if (isHelios) 0.72f else 0.26f
            ctx.drawLocal(ctx.torsoMesh, arcX, arcY, arcZ, dragonYaw, 1.25f, 0f, 0f, 0f, 0.34f, 0.78f, 0.32f, rotX = 68f, r = br, g = bg, b = 0.12f, emissive = 0.82f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.headMesh, arcX, arcY + 0.38f, arcZ, dragonYaw, 1.25f, 0f, 0f, 0.44f, 0.26f, 0.24f, 0.34f, r = 1.0f, g = 0.52f, b = 0.14f, emissive = 0.92f, mat = MaterialPreset.SCALES_BONE)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, arcX, arcY + 0.24f, arcZ, dragonYaw, 1.25f, s * 0.20f, 0f, 0f, jointRotZ = s * flap, sx = s * 1.35f, sy = 0.65f, sz = 0.44f, r = 1.0f, g = 0.64f, b = 0.14f, emissive = 0.85f, mat = MaterialPreset.LAVA)
            }
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.coneMesh, (arcX + tx) * 0.5f, (arcY + 0.8f) * 0.5f, (arcZ + tz) * 0.5f, 0.42f, 1.8f, 0.42f, rotX = 52f, rotY = dragonYaw, r = 1.0f, g = 0.76f, b = 0.18f, a = 0.82f, emissive = 0.96f, mat = MaterialPreset.LAVA)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.46f, 0.12f, 1.0f, 0.88f, 0.25f) }
    }

    private fun drawAshenEfreet(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val ep = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val djinnY = 0.5f + sin(ep * PI.toFloat()) * 0.9f
            val slashRot = -65f + ep * 165f
            ctx.drawLocal(ctx.torsoMesh, tx, djinnY + 1.05f, tz + 1.15f, yaw + 180f, 1.3f, 0f, 0f, 0f, 0.36f, 0.74f, 0.28f, r = 0.96f, g = 0.34f, b = 0.10f, emissive = 0.85f, mat = MaterialPreset.LAVA)
            ctx.drawLocal(ctx.headMesh, tx, djinnY + 1.82f, tz + 1.15f, yaw + 180f, 1.3f, 0f, 0f, 0f, 0.22f, 0.26f, 0.22f, r = 1.0f, g = 0.58f, b = 0.16f, emissive = 0.92f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, tx, djinnY + 2.08f, tz + 1.15f, yaw + 180f, 1.3f, s * 0.14f, 0f, 0f, 0.06f, 0.30f, 0.06f, rotZ = -s * 24f, r = 1.0f, g = 0.86f, b = 0.24f, emissive = 0.95f)
            }
            ctx.drawMesh(ctx.bladeMesh, tx, 1.35f, tz + 0.55f, 0.24f, 1.35f, 0.12f, rotZ = slashRot, rotY = yaw, r = 1.0f, g = 0.78f, b = 0.20f, emissive = 0.98f, mat = MaterialPreset.METAL_GOLD)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.42f, 0.10f, 1.0f, 0.86f, 0.22f)
    }

    private fun drawHeliosSerpent(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            for (seg in 0..5) {
                val u = (sp - seg * 0.06f).coerceIn(0f, 1f)
                val sx = cx + (tx - cx) * u + sin(u * 12f + seg) * 0.35f
                val sz = cz + (tz - cz) * u
                val sy = 0.8f + sin(u * PI.toFloat()) * 1.9f
                val rad = (0.34f - seg * 0.03f).coerceAtLeast(0.14f)
                ctx.drawMesh(ctx.sphereMesh, sx, sy, sz, rad, rad, rad, r = 1.0f, g = 0.62f - seg * 0.05f, b = 0.14f, emissive = 0.92f, mat = MaterialPreset.LAVA)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.64f, 0.16f, 1.0f, 0.92f, 0.30f)
    }

    // ==================== ICE SPELLS ====================

    private fun drawRimeScarab(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.26f..0.75f) {
            val sp = ((p - 0.26f) / 0.49f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 0.35f + sin(t * 28f) * 0.06f + sin(sp * PI.toFloat()) * 0.45f
            ctx.drawLocal(ctx.sphereMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.26f, 0.18f, 0.34f, r = 0.38f, g = 0.88f, b = 1.0f, emissive = 0.82f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.diamondMesh, x, y + 0.16f, z, yaw, 1f, 0f, 0f, 0f, 0.16f, 0.18f, 0.16f, r = 0.85f, g = 0.98f, b = 1.0f, emissive = 0.95f)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.90f, 1.0f, 0.86f, 0.98f, 1.0f)
    }

    private fun drawFrostGolem(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val fp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val bx = cx + (tx - cx) * fp
            val bz = cz + (tz - cz) * fp
            val by = 0.85f + sin(fp * PI.toFloat()) * 1.15f
            ctx.drawMesh(ctx.sphereMesh, bx, by - 0.25f, bz, 0.38f, 0.38f, 0.38f, r = 0.86f, g = 0.96f, b = 1.0f, emissive = 0.45f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawMesh(ctx.sphereMesh, bx, by + 0.24f, bz, 0.26f, 0.26f, 0.26f, r = 0.94f, g = 0.99f, b = 1.0f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawMesh(ctx.coneMesh, bx, by + 0.24f, bz + 0.26f, 0.06f, 0.22f, 0.06f, rotX = 90f, r = 1.0f, g = 0.52f, b = 0.12f, emissive = 0.6f)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.46f, 0.92f, 1.0f, 0.88f, 0.98f, 1.0f)
    }

    private fun drawBlizzardHailstorm(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.24f..0.76f) {
            val bp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.torusMesh, tx, 2.3f - bp * 1.1f, tz, 1.85f, 0.55f, 1.85f, rotY = t * 280f, r = 0.52f, g = 0.92f, b = 1.0f, a = 0.85f, emissive = 0.86f, mat = MaterialPreset.ICE_CRYSTAL)
                for (i in 0..4) {
                    val ang = i * 72f + t * 140f
                    val ix = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.72f
                    val iz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.72f
                    val iy = (3.8f - bp * 3.4f - i * 0.25f).coerceAtLeast(0.2f)
                    ctx.drawMesh(ctx.coneMesh, ix, iy, iz, 0.16f, 0.65f, 0.16f, rotX = 180f, r = 0.76f, g = 0.96f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.ICE_CRYSTAL)
                }
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.45f, 0.92f, 1.0f, 0.86f, 0.98f, 1.0f) }
    }

    private fun drawGlacierWyvern(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val wp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * wp
            val z = cz + (tz - cz) * wp
            val y = 1.65f + sin(wp * PI.toFloat()) * 1.65f
            val flap = sin(t * 16f) * 32f
            ctx.drawLocal(ctx.capsuleMesh, x, y, z, yaw, 1.1f, 0f, 0f, 0f, 0.22f, 0.64f, 0.22f, rotX = 70f, r = 0.36f, g = 0.82f, b = 1.0f, emissive = 0.78f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, x, y + 0.12f, z, yaw, 1.1f, s * 0.15f, 0f, 0f, jointRotZ = s * flap, sx = s * 0.98f, sy = 0.48f, sz = 0.34f, r = 0.68f, g = 0.95f, b = 1.0f, emissive = 0.86f, mat = MaterialPreset.ICE_CRYSTAL)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.44f, 0.92f, 1.0f, 0.86f, 0.98f, 1.0f)
    }

    private fun drawBorealTitanSlam(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val gp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat() + 1.4f
            val slamArm = if (gp < 0.5f) -115f else -115f + ((gp - 0.5f) * 2f) * 130f
            ctx.drawLocal(ctx.torsoMesh, cx, 1.75f, cz, 180f, 1.6f, 0f, 0f, 0f, 0.44f, 0.82f, 0.36f, r = 0.42f, g = 0.82f, b = 0.98f, emissive = 0.55f, mat = MaterialPreset.ICE_CRYSTAL)
            ctx.drawLocal(ctx.headMesh, cx, 2.58f, cz, 180f, 1.6f, 0f, 0f, 0f, 0.24f, 0.28f, 0.24f, r = 0.78f, g = 0.94f, b = 1.0f, emissive = 0.72f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.capsuleMesh, cx, 2.25f, cz, 180f, 1.6f, s * 0.48f, 0f, 0f, jointRotX = slamArm, offsetY = -0.35f, sx = 0.14f, sy = 0.72f, sz = 0.14f, r = 0.62f, g = 0.92f, b = 1.0f, emissive = 0.75f, mat = MaterialPreset.ICE_CRYSTAL)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.44f, 0.92f, 1.0f, 0.86f, 0.98f, 1.0f) }
    }

    private fun drawTundraMammoth(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val mp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * mp
            val z = cz + (tz - cz) * mp
            val stomp = abs(sin(t * 14f)) * 0.14f
            ctx.drawLocal(ctx.torsoMesh, x, 0.88f + stomp, z, yaw, 1.25f, 0f, 0f, 0f, 0.42f, 0.46f, 0.58f, rotX = 90f, r = 0.46f, g = 0.34f, b = 0.26f, emissive = 0.35f, mat = MaterialPreset.FUR)
            ctx.drawLocal(ctx.headMesh, x, 1.06f + stomp, z, yaw, 1.25f, 0f, 0f, 0.48f, 0.28f, 0.28f, 0.28f, r = 0.54f, g = 0.40f, b = 0.30f, mat = MaterialPreset.FUR)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, x, 0.96f + stomp, z, yaw, 1.25f, s * 0.20f, 0f, 0.68f, 0.08f, 0.58f, 0.08f, rotX = -62f, r = 0.96f, g = 0.96f, b = 0.92f, emissive = 0.55f, mat = MaterialPreset.SCALES_BONE)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.48f, 0.92f, 1.0f, 0.88f, 0.98f, 1.0f)
    }

    private fun drawPermafrostSeraph(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val sp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val y = 2.65f - sp * 1.1f
            ctx.drawLocal(ctx.skirtMesh, tx, y, tz, yaw + 180f, 1f, 0f, 0f, 0f, 0.36f, 0.85f, 0.36f, r = 0.72f, g = 0.96f, b = 1.0f, emissive = 0.86f, mat = MaterialPreset.ICE_CRYSTAL)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, tx, y + 0.35f, tz, yaw + 180f, 1f, s * 0.18f, 0f, 0f, jointRotZ = s * sin(t * 12f) * 28f, sx = s * 0.96f, sy = 0.52f, sz = 0.32f, r = 0.88f, g = 0.98f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.ICE_CRYSTAL)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.50f, 0.94f, 1.0f, 0.88f, 0.99f, 1.0f)
    }

    // ==================== STORM SPELLS ====================

    private fun drawVoltSerpent(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val vp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            for (seg in 0..4) {
                val u = (vp - seg * 0.06f).coerceIn(0f, 1f)
                val sx = cx + (tx - cx) * u + sin(u * 18f + seg) * 0.38f
                val sz = cz + (tz - cz) * u
                val sy = 1.15f + cos(u * 14f) * 0.28f
                ctx.drawMesh(ctx.diamondMesh, sx, sy, sz, 0.22f, 0.22f, 0.36f, rotY = yaw, r = 0.34f, g = 0.86f, b = 1.0f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.38f, 0.82f, 1.0f, 1.0f, 0.92f, 0.28f)
    }

    private fun drawSparkWingSwarm(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val bp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            for (b in 0..2) {
                val bx = cx + (tx - cx) * bp + (b - 1) * 0.58f
                val bz = cz + (tz - cz) * bp
                val by = 1.45f + sin(bp * PI.toFloat() + b) * 1.1f
                ctx.drawLocal(ctx.sphereMesh, bx, by, bz, yaw, 1f, 0f, 0f, 0f, 0.16f, 0.16f, 0.22f, r = 0.38f, g = 0.32f, b = 0.92f, emissive = 0.90f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(ctx.wingMesh, bx, by, bz, yaw, 1f, s * 0.08f, 0f, 0f, jointRotZ = s * sin(t * 24f + b) * 35f, sx = s * 0.44f, sy = 0.22f, sz = 0.16f, r = 0.98f, g = 0.88f, b = 0.24f, emissive = 0.95f)
                }
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.74f, 1.0f, 1.0f, 0.90f, 0.26f)
    }

    private fun drawRiptideShark(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val sp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = 0.55f + sin(sp * PI.toFloat()) * 1.45f
            ctx.drawMesh(ctx.torusMesh, x, 0.18f, z, 1.45f, 0.55f, 1.45f, rotY = t * 180f, r = 0.20f, g = 0.72f, b = 1.0f, a = 0.75f, emissive = 0.82f, mat = MaterialPreset.WATER)
            ctx.drawLocal(ctx.capsuleMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.28f, 0.72f, 0.28f, rotX = 82f, r = 0.28f, g = 0.54f, b = 0.94f, emissive = 0.75f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawLocal(ctx.bladeMesh, x, y + 0.34f, z, yaw, 1f, 0f, 0f, 0f, 0.08f, 0.42f, 0.24f, r = 0.98f, g = 0.88f, b = 0.25f, emissive = 0.90f)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.25f, 0.80f, 1.0f, 1.0f, 0.92f, 0.26f)
    }

    private fun drawMaelstromTempest(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat()
            for (layer in 0..3) {
                val r = 1.1f + layer * 0.65f
                ctx.drawMesh(ctx.torusMesh, cx, 0.45f + layer * 0.62f, cz, r, 0.45f, r, rotY = t * (260f - layer * 40f), r = 0.28f, g = 0.68f, b = 1.0f, a = 0.80f, emissive = 0.90f, mat = MaterialPreset.WATER)
            }
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.bladeMesh, tx, 1.85f, tz, 0.16f, 3.2f, 0.16f, rotY = t * 320f, r = 1.0f, g = 0.92f, b = 0.26f, emissive = 0.98f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.32f, 0.78f, 1.0f, 1.0f, 0.94f, 0.26f) }
    }

    private fun drawAbyssalKraken(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float) {
        if (p in 0.24f..0.76f) {
            val kp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val rise = sin(kp * PI.toFloat())
            for (k in 0..4) {
                val ang = k * 72f + t * 55f
                val kx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.78f
                val kz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.78f
                ctx.drawMesh(ctx.hornMesh, kx, 0.55f + rise * 0.75f, kz, 0.14f, 1.35f * rise.coerceAtLeast(0.25f), 0.14f, rotY = -ang, rotZ = 22f, r = 0.36f, g = 0.26f, b = 0.84f, emissive = 0.84f, mat = MaterialPreset.SCALES_BONE)
            }
            ctx.drawMesh(ctx.bladeMesh, tx, 2.15f - kp * 0.9f, tz, 0.22f, 2.2f, 0.22f, rotY = t * 280f, r = 1.0f, g = 0.92f, b = 0.28f, emissive = 0.98f)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.68f, 1.0f, 1.0f, 0.92f, 0.26f)
    }

    private fun drawThunderSovereign(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val sp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat() + 1.2f
            ctx.drawMesh(ctx.torsoMesh, cx, 1.95f, cz, 0.54f, 1.05f, 0.44f, rotY = 180f, r = 0.26f, g = 0.32f, b = 0.76f, emissive = 0.72f)
            ctx.drawMesh(ctx.headMesh, cx, 2.68f, cz, 0.32f, 0.36f, 0.32f, rotY = 180f, r = 0.98f, g = 0.88f, b = 0.26f, emissive = 0.88f)
            val slamY = 2.6f - sp * 1.95f
            ctx.drawMesh(ctx.boxMesh, cx, slamY, cz - 0.85f, 0.68f, 0.44f, 0.44f, rotZ = t * 140f, r = 1.0f, g = 0.90f, b = 0.26f, emissive = 0.96f, mat = MaterialPreset.METAL_GOLD)
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.34f, 0.74f, 1.0f, 1.0f, 0.94f, 0.26f) }
    }

    private fun drawDeepseaLeviathan(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val lp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            for (seg in 0..4) {
                val u = (lp + seg * 0.14f)
                val sx = tx + cos(u * PI.toFloat() * 1.4f) * 1.15f
                val sz = tz + sin(u * PI.toFloat() * 1.4f) * 1.15f
                val sy = 0.65f + sin(u * PI.toFloat()) * 1.4f
                ctx.drawMesh(ctx.sphereMesh, sx, sy, sz, 0.38f, 0.36f, 0.38f, r = 0.18f, g = 0.66f, b = 0.98f, emissive = 0.84f, mat = MaterialPreset.SCALES_BONE)
            }
            ctx.drawMesh(ctx.torusMesh, tx, 0.22f, tz, 2.15f, 0.55f, 2.15f, rotY = t * 210f, r = 0.32f, g = 0.88f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.WATER)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.26f, 0.78f, 1.0f, 1.0f, 0.92f, 0.26f)
    }

    private fun drawAstralOwlDive(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.76f) {
            val op = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * op
            val z = cz + (tz - cz) * op
            val y = 3.2f - op * 1.8f + sin(op * PI.toFloat()) * 0.9f
            ctx.drawLocal(ctx.torsoMesh, x, y, z, yaw, 1.2f, 0f, 0f, 0f, 0.28f, 0.52f, 0.28f, rotX = 55f, r = 0.42f, g = 0.52f, b = 0.98f, emissive = 0.88f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, x, y + 0.14f, z, yaw, 1.2f, s * 0.18f, 0f, 0f, jointRotZ = s * sin(t * 16f) * 32f, sx = s * 1.15f, sy = 0.54f, sz = 0.36f, r = 1.0f, g = 0.92f, b = 0.30f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.45f, 0.65f, 1.0f, 1.0f, 0.94f, 0.28f)
    }

    private fun drawArcJoltBolt(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float) {
        if (p in 0.24f..0.72f) {
            for (seg in 0..5) {
                val frac = seg / 5f
                val bx = cx + (tx - cx) * frac + sin(t * 42f + seg * 2.1f) * 0.28f
                val bz = cz + (tz - cz) * frac + cos(t * 36f + seg * 1.7f) * 0.24f
                ctx.drawMesh(ctx.diamondMesh, bx, 1.35f, bz, 0.18f, 0.44f, 0.18f, rotZ = 35f, r = 0.48f, g = 0.94f, b = 1.0f, emissive = 0.98f)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.42f, 0.92f, 1.0f, 1.0f, 0.94f, 0.28f)
    }

    // ==================== MYTH SPELLS ====================

    private fun drawStoneTrollClub(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float, isBat: Boolean) {
        if (p in 0.24f..0.74f) {
            val mp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            if (isBat) {
                val y = 1.3f + sin(mp * PI.toFloat()) * 0.95f
                ctx.drawLocal(ctx.sphereMesh, tx, y, tz + 0.55f * (1f - mp), yaw, 1f, 0f, 0f, 0f, 0.18f, 0.22f, 0.20f, r = 0.96f, g = 0.78f, b = 0.22f, emissive = 0.82f)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocalPivoted(ctx.wingMesh, tx, y, tz + 0.55f * (1f - mp), yaw, 1f, s * 0.1f, 0f, 0f, jointRotZ = s * sin(t * 22f) * 32f, sx = s * 0.55f, sy = 0.28f, sz = 0.18f, r = 0.28f, g = 0.52f, b = 0.96f, emissive = 0.85f)
                }
            } else {
                val swing = -75f + mp * 145f
                ctx.drawLocal(ctx.torsoMesh, tx, 1.05f, tz + 0.95f, yaw + 180f, 1.15f, 0f, 0f, 0f, 0.38f, 0.72f, 0.34f, r = 0.62f, g = 0.56f, b = 0.48f, mat = MaterialPreset.STONE)
                ctx.drawLocalPivoted(ctx.columnMesh, tx, 1.45f, tz + 0.95f, yaw + 180f, 1.15f, 0.32f, 0f, 0f, jointRotX = swing, offsetY = 0.55f, sx = 0.14f, sy = 1.15f, sz = 0.14f, r = 0.82f, g = 0.66f, b = 0.22f, emissive = 0.65f, mat = MaterialPreset.WOOD_BARK)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.80f, 0.24f, 0.32f, 0.56f, 0.98f)
    }

    private fun drawCyclopsTitan(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val cp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * cp
            val z = cz + (tz - cz) * cp
            ctx.drawMesh(ctx.columnMesh, x, 1.65f, z, 0.12f, 1.85f, 0.12f, rotX = 90f, rotY = yaw, r = 0.96f, g = 0.78f, b = 0.24f, emissive = 0.88f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.diamondMesh, x, 1.65f, z, 0.24f, 0.44f, 0.24f, rotY = yaw, r = 0.32f, g = 0.60f, b = 1.0f, emissive = 0.95f)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.24f, 0.32f, 0.60f, 1.0f)
    }

    private fun drawTitanToadSlam(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.74f) {
            val fp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat()
            val jumpY = 0.55f + abs(sin(fp * PI.toFloat())) * 2.4f
            ctx.drawMesh(ctx.sphereMesh, cx, jumpY, cz, 0.92f, 0.72f, 0.96f, r = 0.44f, g = 0.64f, b = 0.28f, emissive = 0.42f, mat = MaterialPreset.SCALES_BONE)
            ctx.drawMesh(ctx.torusMesh, cx, 0.14f, cz, 1.2f + fp * 2.8f, 0.45f, 1.2f + fp * 2.8f, r = 0.98f, g = 0.80f, b = 0.24f, a = (1f - fp).coerceAtLeast(0.2f), emissive = 0.88f)
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.24f, 0.32f, 0.60f, 1.0f) }
    }

    private fun drawLabyrinthBull(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val mp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * mp
            val z = cz + (tz - cz) * mp
            ctx.drawLocal(ctx.torsoMesh, x, 1.15f, z, yaw, 1.15f, 0f, 0f, 0f, 0.36f, 0.68f, 0.34f, r = 0.48f, g = 0.28f, b = 0.18f, emissive = 0.45f, mat = MaterialPreset.FUR)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocal(ctx.hornMesh, x, 1.72f, z, yaw, 1.15f, s * 0.22f, 0f, 0.14f, 0.08f, 0.46f, 0.08f, rotZ = -s * 42f, r = 0.98f, g = 0.84f, b = 0.26f, emissive = 0.85f, mat = MaterialPreset.METAL_GOLD)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.80f, 0.24f, 0.34f, 0.58f, 1.0f)
    }

    private fun drawTwinCerberusAoE(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.75f) {
            val op = ((p - 0.22f) / 0.53f).coerceIn(0f, 1f)
            val cx = targets.map { it.first }.average().toFloat()
            val cz = targets.map { it.second }.average().toFloat() + 1.0f
            ctx.drawMesh(ctx.sphereMesh, cx, 2.85f, cz, 0.72f, 0.72f, 0.72f, r = 0.94f, g = 0.96f, b = 1.0f, emissive = 0.92f, mat = MaterialPreset.MARBLE)
            ctx.drawMesh(ctx.torusMesh, cx, 0.25f, cz, 1.4f + op * 2.4f, 0.55f, 1.4f + op * 2.4f, rotY = t * 180f, r = 0.32f, g = 0.60f, b = 1.0f, emissive = 0.92f)
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.24f, 0.32f, 0.62f, 1.0f) }
    }

    private fun drawGorgonOrChronosShatter(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>, isChronos: Boolean) {
        if (p in 0.22f..0.75f) {
            val mp = ((p - 0.22f) / 0.53f).coerceIn(0f, 1f)
            targets.forEach { (tx, tz) ->
                if (isChronos) {
                    ctx.drawMesh(ctx.gearMesh, tx, 2.2f - mp * 0.7f, tz, 1.35f, 1.35f, 1.35f, rotY = t * 240f, rotX = 65f, r = 0.98f, g = 0.84f, b = 0.26f, emissive = 0.94f, mat = MaterialPreset.METAL_GOLD)
                } else {
                    ctx.drawMesh(ctx.columnMesh, tx, 1.1f, tz, 0.35f, 2.0f * sin(mp * PI.toFloat()).coerceAtLeast(0.25f), 0.35f, r = 0.44f, g = 0.50f, b = 0.62f, emissive = 0.65f, mat = MaterialPreset.STONE)
                }
                ctx.drawMesh(ctx.torusMesh, tx, 1.35f, tz, 1.55f, 0.55f, 1.55f, rotY = -t * 210f, r = 0.32f, g = 0.66f, b = 1.0f, emissive = 0.92f)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.32f, 0.64f, 1.0f) }
    }

    // ==================== LIFE SPELLS ====================

    private fun drawCloverWarden(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, isImp: Boolean) {
        if (p in 0.24f..0.75f) {
            val lp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            for (k in 0..3) {
                val ang = k * 90f + t * 220f
                val ox = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.68f
                val oz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.68f
                ctx.drawMesh(ctx.diamondMesh, ox, 1.15f + sin(lp * PI.toFloat()) * 0.65f, oz, 0.24f, 0.34f, 0.14f, rotY = ang, r = if (isImp) 0.28f else 0.98f, g = if (isImp) 0.94f else 0.84f, b = 0.34f, emissive = 0.92f)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    private fun drawRadiantSeraph(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.76f) {
            val sp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            val y = 2.65f - sp * 1.15f
            ctx.drawLocal(ctx.skirtMesh, tx, y, tz, yaw + 180f, 1f, 0f, 0f, 0f, 0.36f, 0.88f, 0.36f, r = 0.26f, g = 0.92f, b = 0.48f, emissive = 0.84f, mat = MaterialPreset.SILK_ROBE)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, tx, y + 0.35f, tz, yaw + 180f, 1f, s * 0.18f, 0f, 0f, jointRotZ = s * sin(t * 14f) * 28f, sx = s * 0.98f, sy = 0.54f, sz = 0.32f, r = 0.98f, g = 0.88f, b = 0.32f, emissive = 0.92f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    private fun drawStarwoodCentaur(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val ap = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * ap
            val z = cz + (tz - cz) * ap
            ctx.drawMesh(ctx.columnMesh, x, 1.45f, z, 0.08f, 1.45f, 0.08f, rotX = 90f, rotY = yaw, r = 0.24f, g = 0.96f, b = 0.50f, emissive = 0.96f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f)
    }

    private fun drawElderGroveWarden(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val fp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val grow = sin(fp * PI.toFloat()).coerceAtLeast(0.25f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.trunkMesh, tx, 0.85f * grow, tz, 0.42f, 1.9f * grow, 0.42f, r = 0.36f, g = 0.24f, b = 0.14f, emissive = 0.35f, mat = MaterialPreset.WOOD_BARK)
                ctx.drawMesh(ctx.canopyMesh, tx, 2.05f * grow, tz, 1.15f * grow, 0.95f * grow, 1.15f * grow, rotY = t * 80f, r = 0.22f, g = 0.86f, b = 0.38f, emissive = 0.72f, mat = MaterialPreset.FOLIAGE)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.94f, 0.48f, 0.98f, 0.86f, 0.28f) }
    }

    private fun drawEmeraldGuardians(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float) {
        if (p in 0.24f..0.75f) {
            val gp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val rise = sin(gp * PI.toFloat()).coerceAtLeast(0.2f)
            for (s in listOf(-0.68f, 0f, 0.68f)) {
                ctx.drawMesh(ctx.diamondMesh, tx + s, 0.65f + rise * 0.85f, tz, 0.28f, 0.58f, 0.28f, rotY = t * 140f, r = 0.22f, g = 0.95f, b = 0.52f, emissive = 0.90f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.24f, 0.96f, 0.52f, 0.98f, 0.88f, 0.30f)
    }

    private fun drawSylvanBloomHeal(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, isGrand: Boolean) {
        if (p < 0.24f) return
        val hp = ((p - 0.24f) / 0.76f).coerceIn(0f, 1f)
        val alpha = if (hp > 0.78f) (1f - hp) / 0.22f else 1f
        val scale = if (isGrand) 1.35f else 1.0f
        ctx.drawMesh(ctx.torusMesh, tx, 0.35f + hp * 2.1f, tz, 1.55f * scale, 0.45f, 1.55f * scale, rotY = t * 170f, r = 0.24f, g = 0.98f, b = 0.54f, a = alpha, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
        for (i in 0..7) {
            val ang = i * 45f + t * 140f
            val rx = tx + cos(Math.toRadians(ang.toDouble())).toFloat() * 0.85f * scale
            val rz = tz + sin(Math.toRadians(ang.toDouble())).toFloat() * 0.85f * scale
            ctx.drawMesh(ctx.canopyMesh, rx, 0.4f + ((hp * 2.2f + i * 0.28f) % 2.3f), rz, 0.18f, 0.18f, 0.18f, r = 0.36f, g = 0.98f, b = 0.58f, a = alpha, emissive = 0.92f, mat = MaterialPreset.FOLIAGE)
        }
    }

    // ==================== DEATH SPELLS ====================

    private fun drawUmbralWisp(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float) {
        if (p in 0.24f..0.74f) {
            val wp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * wp
            val z = cz + (tz - cz) * wp
            ctx.drawMesh(ctx.sphereMesh, x, 1.35f + sin(wp * PI.toFloat()) * 0.85f, z, 0.34f, 0.34f, 0.34f, r = 0.48f, g = 0.24f, b = 0.86f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.58f, 0.26f, 0.92f, 0.94f, 0.42f, 1.0f)
    }

    private fun drawGraveclawDrain(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.72f) {
            val dp = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            val rise = sin(dp * PI.toFloat())
            for (c in -1..1) {
                ctx.drawMesh(ctx.hornMesh, tx + c * 0.28f, 0.55f + rise * 0.85f, tz, 0.09f, 0.95f * rise.coerceAtLeast(0.2f), 0.09f, rotX = 14f, r = 0.82f, g = 0.80f, b = 0.72f, emissive = 0.65f, mat = MaterialPreset.SCALES_BONE)
            }
        }
        drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.62f, 0.24f, 0.92f)
    }

    private fun drawCrimsonVampireDrain(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.72f) {
            val vp = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            for (b in 0..2) {
                val u = (vp + b * 0.06f).coerceIn(0f, 1f)
                val bx = cx + (tx - cx) * u + (b - 1) * 0.42f
                val bz = cz + (tz - cz) * u
                val by = 1.45f + sin(u * PI.toFloat()) * 1.15f
                ctx.drawLocal(ctx.capeMesh, bx, by, bz, yaw, 1f, 0f, 0f, 0f, 0.42f, 0.42f, 0.42f, r = 0.48f, g = 0.12f, b = 0.24f, emissive = 0.75f, mat = MaterialPreset.SILK_ROBE)
                ctx.drawLocal(ctx.sphereMesh, bx, by + 0.16f, bz, yaw, 1f, 0f, 0f, 0f, 0.14f, 0.14f, 0.14f, r = 0.98f, g = 0.24f, b = 0.36f, emissive = 0.92f)
            }
        }
        drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.92f, 0.22f, 0.42f)
    }

    private fun drawSoulReaperScythe(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.72f) {
            val rp = ((p - 0.24f) / 0.48f).coerceIn(0f, 1f)
            val slash = -75f + rp * 165f
            ctx.drawMesh(ctx.bladeMesh, tx, 1.45f, tz, 0.28f, 1.45f, 0.12f, rotZ = slash, rotY = yaw, r = 0.74f, g = 0.32f, b = 0.98f, emissive = 0.94f, mat = MaterialPreset.MAGIC_CRYSTAL)
        }
        drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.72f, 0.28f, 0.98f)
    }

    private fun drawHarvestSpecterDrain(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.74f) {
            val sp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            ctx.drawMesh(ctx.torsoMesh, mx, 1.35f, mz, 0.34f, 0.78f, 0.30f, rotY = t * 320f, r = 0.26f, g = 0.18f, b = 0.36f, emissive = 0.78f, mat = MaterialPreset.CLOTH)
            ctx.drawMesh(ctx.bladeMesh, mx, 1.65f, mz, 0.22f, 1.65f, 0.10f, rotY = t * 340f, rotZ = 82f, r = 0.78f, g = 0.34f, b = 1.0f, emissive = 0.94f)
            ctx.drawMesh(ctx.torusMesh, mx, 0.24f, mz, 1.4f + sp * 2.2f, 0.48f, 1.4f + sp * 2.2f, rotY = t * 240f, r = 0.74f, g = 0.32f, b = 0.98f, emissive = 0.90f)
        }
        targets.forEach { (tx, tz) -> drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.76f, 0.32f, 0.98f) }
    }

    private fun drawBoneWyrmBreath(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.22f..0.74f) {
            val bp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * bp
            val z = cz + (tz - cz) * bp
            val y = 1.85f + sin(bp * PI.toFloat()) * 1.45f
            ctx.drawLocal(ctx.headMesh, x, y, z, yaw, 1.2f, 0f, 0f, 0f, 0.28f, 0.26f, 0.38f, r = 0.88f, g = 0.86f, b = 0.76f, emissive = 0.55f, mat = MaterialPreset.SCALES_BONE)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, x, y + 0.12f, z, yaw, 1.2f, s * 0.16f, 0f, 0f, jointRotZ = s * sin(t * 14f) * 32f, sx = s * 1.15f, sy = 0.52f, sz = 0.34f, r = 0.72f, g = 0.36f, b = 0.94f, emissive = 0.82f)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.72f, 0.32f, 0.96f, 0.88f, 0.86f, 0.76f)
    }

    private fun drawCryptSovereign(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float) {
        if (p in 0.22f..0.74f) {
            val cp = ((p - 0.22f) / 0.52f).coerceIn(0f, 1f)
            ctx.drawMesh(ctx.boxMesh, tx, 1.15f * sin(cp * PI.toFloat()).coerceAtLeast(0.25f), tz, 0.75f, 1.65f, 0.44f, r = 0.20f, g = 0.14f, b = 0.28f, emissive = 0.65f, mat = MaterialPreset.METAL_OBSIDIAN)
        }
        drawDrainReturn(ctx, t, p, cx, cz, tx, tz, 0.86f, 0.28f, 0.96f)
    }

    // ==================== BALANCE SPELLS ====================

    private fun drawDuneScarab(ctx: WorldRenderContext, t: Float, p: Float, cx: Float, cz: Float, tx: Float, tz: Float, yaw: Float, isSpark: Boolean) {
        if (p in 0.24f..0.74f) {
            val sp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            val x = cx + (tx - cx) * sp
            val z = cz + (tz - cz) * sp
            val y = if (isSpark) 1.45f else (0.45f + sin(sp * PI.toFloat()) * 1.15f)
            ctx.drawLocal(ctx.diamondMesh, x, y, z, yaw, 1f, 0f, 0f, 0f, 0.28f, 0.22f, 0.42f, r = 0.98f, g = 0.82f, b = 0.24f, emissive = 0.92f, mat = MaterialPreset.METAL_GOLD)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.38f, 0.78f, 0.98f)
    }

    private fun drawGildedScorpion(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.74f) {
            val sp = ((p - 0.24f) / 0.50f).coerceIn(0f, 1f)
            ctx.drawLocal(ctx.torsoMesh, tx, 0.65f, tz + 0.65f * (1f - sp), yaw, 1f, 0f, 0f, 0f, 0.34f, 0.26f, 0.46f, rotX = 90f, r = 0.94f, g = 0.74f, b = 0.22f, emissive = 0.72f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.hornMesh, tx, 1.15f, tz + 0.35f, 0.10f, 0.75f, 0.10f, rotX = -45f - sp * 45f, r = 1.0f, g = 0.88f, b = 0.28f, emissive = 0.95f)
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.38f, 0.78f, 0.98f)
    }

    private fun drawSandstormCyclone(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            for (layer in 0..3) {
                val rad = 1.0f + layer * 0.68f
                ctx.drawMesh(ctx.torusMesh, mx, 0.35f + layer * 0.58f, mz, rad, 0.45f, rad, rotY = t * (260f + layer * 35f), r = 0.96f, g = 0.78f, b = 0.32f, a = 0.85f, emissive = 0.82f, mat = MaterialPreset.STONE)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.38f, 0.78f, 0.98f) }
    }

    private fun drawTriadHydra(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val hp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            val cols = listOf(Triple(1.0f, 0.42f, 0.12f), Triple(0.38f, 0.90f, 1.0f), Triple(0.45f, 0.78f, 1.0f))
            for (h in -1..1) {
                val c = cols[h + 1]
                val hy = 1.25f + sin((hp + (h + 1) * 0.1f) * PI.toFloat()) * 1.15f
                ctx.drawMesh(ctx.headMesh, tx + h * 0.55f, hy, tz + 0.45f * (1f - hp), 0.22f, 0.22f, 0.34f, rotY = yaw, r = c.first, g = c.second, b = c.third, emissive = 0.92f, mat = MaterialPreset.SCALES_BONE)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.42f, 0.84f, 1.0f)
    }

    private fun drawSolarSovereignRa(ctx: WorldRenderContext, t: Float, p: Float, targets: List<Pair<Float, Float>>) {
        if (p in 0.22f..0.76f) {
            val rp = ((p - 0.22f) / 0.54f).coerceIn(0f, 1f)
            val mx = targets.map { it.first }.average().toFloat()
            val mz = targets.map { it.second }.average().toFloat()
            ctx.drawMesh(ctx.sphereMesh, mx, 3.25f, mz, 0.68f, 0.68f, 0.68f, r = 1.0f, g = 0.88f, b = 0.24f, emissive = 0.98f, mat = MaterialPreset.METAL_GOLD)
            ctx.drawMesh(ctx.torusMesh, mx, 3.25f, mz, 1.55f, 0.55f, 1.55f, rotY = t * 180f, rotX = 70f, r = 1.0f, g = 0.92f, b = 0.36f, emissive = 0.95f)
            targets.forEach { (tx, tz) ->
                ctx.drawMesh(ctx.columnMesh, tx, 1.45f, tz, 0.48f * sin(rp * PI.toFloat()).coerceAtLeast(0.2f), 3.1f, 0.48f, r = 1.0f, g = 0.88f, b = 0.28f, a = 0.72f, emissive = 0.95f, mat = MaterialPreset.MAGIC_CRYSTAL)
            }
        }
        targets.forEach { (tx, tz) -> drawBurstImpact(ctx, t, p, tx, tz, 1.0f, 0.88f, 0.26f, 0.42f, 0.82f, 1.0f) }
    }

    private fun drawAstralChimera(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float) {
        if (p in 0.24f..0.75f) {
            val cp = ((p - 0.24f) / 0.51f).coerceIn(0f, 1f)
            ctx.drawLocal(ctx.torsoMesh, tx, 1.35f, tz + 0.5f * (1f - cp), yaw + 180f, 1.25f, 0f, 0f, 0f, 0.36f, 0.66f, 0.34f, r = 0.86f, g = 0.68f, b = 0.22f, emissive = 0.85f)
            for (s in listOf(-1f, 1f)) {
                ctx.drawLocalPivoted(ctx.wingMesh, tx, 1.55f, tz + 0.5f * (1f - cp), yaw + 180f, 1.25f, s * 0.2f, 0f, 0f, jointRotZ = s * sin(t * 15f) * 30f, sx = s * 1.1f, sy = 0.54f, sz = 0.34f, r = 0.32f, g = 0.88f, b = 0.58f, emissive = 0.92f)
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.82f, 0.26f, 0.32f, 0.92f, 0.56f)
    }

    private fun drawSabertoothOrJudgment(ctx: WorldRenderContext, t: Float, p: Float, tx: Float, tz: Float, yaw: Float, isJudgment: Boolean) {
        if (p in 0.24f..0.76f) {
            val jp = ((p - 0.24f) / 0.52f).coerceIn(0f, 1f)
            if (isJudgment) {
                val barTilt = sin(t * 8f) * 14f
                ctx.drawMesh(ctx.boxMesh, tx, 2.55f - jp * 0.8f, tz, 1.35f, 0.12f, 0.14f, rotZ = barTilt, rotY = yaw, r = 1.0f, g = 0.86f, b = 0.26f, emissive = 0.94f, mat = MaterialPreset.METAL_GOLD)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawMesh(ctx.diamondMesh, tx + s * 0.62f, 2.25f - jp * 0.8f, tz, 0.24f, 0.34f, 0.24f, rotY = t * 180f, r = 0.42f, g = 0.88f, b = 1.0f, emissive = 0.96f)
                }
            } else {
                val y = 1.05f + sin(jp * PI.toFloat()) * 1.35f
                ctx.drawLocal(ctx.capsuleMesh, tx, y, tz + 0.55f * (1f - jp), yaw, 1.15f, 0f, 0f, 0f, 0.28f, 0.68f, 0.28f, rotX = 85f, r = 0.98f, g = 0.82f, b = 0.28f, emissive = 0.86f, mat = MaterialPreset.FUR)
                for (s in listOf(-1f, 1f)) {
                    ctx.drawLocal(ctx.hornMesh, tx + s * 0.08f, y + 0.02f, tz + 0.85f * (1f - jp), yaw, 1.15f, 0f, 0f, 0f, 0.045f, 0.24f, 0.045f, rotX = 165f, r = 0.98f, g = 0.98f, b = 0.94f, emissive = 0.88f)
                }
            }
        }
        drawBurstImpact(ctx, t, p, tx, tz, 0.98f, 0.84f, 0.26f, 0.42f, 0.88f, 1.0f)
    }

    // ==================== SHARED HELPERS ====================

    private fun drawBurstImpact(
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

    private fun drawDrainReturn(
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
        ctx: WorldRenderContext, kind: SpellKind, p: Float, t: Float,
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
