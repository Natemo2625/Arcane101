package com.example

import com.example.combat.CombatEngine
import com.example.combat.CombatantState
import com.example.combat.TeammateUiState
import com.example.input.GameInputManager
import com.example.model.CoopDuelBattle
import com.example.model.CoopEnemySlot
import com.example.model.CoopPlayerSlot
import com.example.model.CoopRoundAction
import com.example.model.CoopRoundEvent
import com.example.model.GearRarity
import com.example.model.MagicSchool
import com.example.model.PublicWizard
import com.example.model.SpellCatalog
import com.example.model.WizardNameGenerator
import com.example.model.WizardSave
import com.example.model.WorldData
import com.example.settings.GameSettings
import com.example.settings.GameSettingsManager
import com.example.settings.GraphicsPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun sovereignAndMythicGear_areStrictlyDropOnly() {
        val topTierGear = SpellCatalog.gearCatalog.filter {
            it.rarity == GearRarity.SOVEREIGN || it.rarity == GearRarity.MYTHIC
        }
        assertTrue("Expected Sovereign and Mythic gear items to exist", topTierGear.isNotEmpty())
        topTierGear.forEach { gear ->
            assertTrue("${gear.id} must have isDropOnly = true", gear.isDropOnly)
            assertEquals("${gear.id} must have goldCost = 0", 0, gear.goldCost)
        }
    }

    @Test
    fun allDropOnlyGear_hasAnObtainableSource() {
        val dropPoolIds = WorldData.enemyTemplates.values
            .flatMap { enemy -> enemy.gearDrops.map { drop -> drop.gearId } }
            .toSet()
        val recipeOutputIds = SpellCatalog.craftingRecipes.map { it.outputGearId }.toSet()
        val gauntletPinIds = SpellCatalog.gauntletCatalog.flatMap { it.sovereignPinPool }.toSet()
        val allSources = dropPoolIds + recipeOutputIds + gauntletPinIds

        val missing = SpellCatalog.gearCatalog
            .filter { it.isDropOnly }
            .filter { it.id !in allSources }
            .map { it.id }

        assertTrue("Drop-only gear missing drop/craft/gauntlet source: $missing", missing.isEmpty())
    }

    @Test
    fun genderFlag_propagatesAcrossWizardSavePublicAndCoopSlot() {
        val save = WizardSave(
            userId = "u_female",
            wizardName = "Lyra",
            school = MagicSchool.MYTH.name,
            isFemale = true,
            hairStyleIndex = 3L,
            hatStyleIndex = 2L
        )
        assertTrue(save.appearance.isFemale)
        assertEquals(3, save.appearance.hairStyleIndex)

        val pub = PublicWizard(userId = "u_female", wizardName = "Lyra", isFemale = true, hairStyleIndex = 3L)
        assertTrue(pub.appearance.isFemale)
        assertEquals(3, pub.appearance.hairStyleIndex)

        val combatant = CombatantState(
            id = "u_female",
            name = "Lyra",
            school = MagicSchool.MYTH,
            hp = 450,
            maxHp = 450
        )
        val slot = CoopPlayerSlot.fromCombatant(combatant, save, slotIndex = 0)
        assertTrue(slot.isFemale)
        assertTrue(slot.appearance.isFemale)
        val decoded = CoopPlayerSlot.fromMap(slot.toMap())
        assertTrue(decoded.isFemale)
        assertFalse(WizardSave().appearance.isFemale)
    }

    @Test
    fun allCatalogSpells_haveDescriptionsAndValidAccuracy() {
        assertTrue(SpellCatalog.allSpells.size >= 100)
        SpellCatalog.allSpells.forEach { spell ->
            assertTrue("Spell ${spell.id} missing name", spell.name.isNotBlank())
            assertTrue("Spell ${spell.id} missing description", spell.description.isNotBlank())
            assertTrue("Spell ${spell.id} invalid accuracy ${spell.accuracy}", spell.accuracy in 1..100)
        }
    }

    @Test
    fun wizardNameGenerator_producesValidGenderedAndPetNames() {
        repeat(20) {
            val male = WizardNameGenerator.randomWizardName(isFemale = false, excluding = "Aldric")
            val female = WizardNameGenerator.randomWizardName(isFemale = true, excluding = "Vespera")
            val pet = WizardNameGenerator.randomPetName(excluding = "Sparky")
            assertTrue("Male name out of range: $male", male.length in 2..24)
            assertTrue("Female name out of range: $female", female.length in 2..24)
            assertTrue("Pet name blank: $pet", pet.length in 2..20)
            assertNotEquals("Aldric", male)
            assertNotEquals("Vespera", female)
            assertNotEquals("Sparky", pet)
        }
    }

    @Test
    fun wizardSave_retainsDiscoveredGearAppearancesAndDyesAndPetNames() {
        val soldHatId = "hat_archmage_solstice"
        val save = WizardSave(
            userId = "u_custom",
            wizardName = "Caelum",
            equippedHatId = "hat_apprentice",
            equippedRobeId = "robe_apprentice",
            equippedWandId = "wand_ember",
            equippedPetId = "pet_imp",
            ownedGearIds = listOf("hat_apprentice", "robe_apprentice", "wand_ember", "pet_imp"),
            discoveredGearIds = listOf(soldHatId),
            cosmeticHatId = soldHatId,
            hatColorIndex = 2L,
            robeColorIndex = 4L,
            wandColorIndex = 6L,
            petColorIndex = 9L,
            petNames = mapOf("pet_imp" to "Blazelet")
        )
        assertTrue(save.effectiveDiscoveredGearIds.contains(soldHatId))
        assertFalse(save.effectiveDiscoveredGearIds.contains("pin_none"))
        assertEquals(soldHatId, save.visualHatId)
        assertEquals("robe_apprentice", save.visualRobeId)
        assertEquals(2, save.appearance.hatColorIndex)
        assertEquals(4, save.appearance.robeColorIndex)
        assertEquals(6, save.appearance.wandColorIndex)
        assertEquals(9, save.appearance.petColorIndex)
        assertEquals("Blazelet", save.petDisplayName())
        assertEquals(SpellCatalog.getGear("pet_imp").name, save.copy(petNames = emptyMap()).petDisplayName())
    }

    @Test
    @Suppress("UNCHECKED_CAST")
    fun combatEngine_andDuelState_handleImmediatePipsAndMultiplayerCheck() {
        val save = WizardSave(
            userId = "u_caster",
            wizardName = "Soren",
            school = MagicSchool.STORM.name,
            accuracyBonus = 50L
        )
        val enemy = WorldData.enemyTemplates.values.first()
        val hat = SpellCatalog.getGear(save.equippedHatId)
        val robe = SpellCatalog.getGear(save.equippedRobeId)
        val wand = SpellCatalog.getGear(save.equippedWandId)
        val pet = SpellCatalog.getGear(save.equippedPetId)
        val pin = SpellCatalog.getGear(save.equippedPinId)
        val initialDuel = CombatEngine.startDuel(
            wizard = save,
            enemyTemplate = enemy,
            hat = hat,
            robe = robe,
            wand = wand,
            pet = pet,
            pin = pin,
            powerPipChance = save.powerPipChance.toInt()
        )
        val hundredAccBlade = SpellCatalog.allSpells.first { it.accuracy == 100 && it.pipCost == 0 }
        val twoPipSpell = SpellCatalog.allSpells.first { it.pipCost >= 1 && it.accuracy == 100 }
        val fundedState = initialDuel.copy(
            player = initialDuel.player.copy(regularPips = 4, powerPips = 0, accuracyBonus = 30),
            hand = listOf(twoPipSpell, hundredAccBlade)
        )
        val (afterCast, fx) = CombatEngine.resolvePlayerCast(fundedState, handIndex = 0, targetEnemyIndex = 0)
        assertFalse(fx.fizzled)
        assertTrue(
            "Expected pips to be deducted immediately after successful cast",
            afterCast.player.regularPips < 4 || afterCast.player.powerPips < 0
        )

        // Multiplayer battle helper covers both 2-player PvE and 1v1 Castle PvP
        val soloDuel = initialDuel.copy(
            teammates = listOf(
                TeammateUiState(
                    userId = save.userId,
                    combatant = initialDuel.player,
                    appearance = save.appearance,
                    slotIndex = 0
                )
            ),
            opposingWizards = emptyList()
        )
        assertFalse(soloDuel.hasOtherPlayersInBattle)

        val opponentCombatant = initialDuel.player.copy(id = "u_opponent", name = "Vespera")
        val pvp1v1 = soloDuel.copy(
            isPvp = true,
            opposingWizards = listOf(
                TeammateUiState(
                    userId = "u_opponent",
                    combatant = opponentCombatant,
                    appearance = save.appearance,
                    slotIndex = 1,
                    teamIndex = 1
                )
            )
        )
        assertTrue(pvp1v1.hasOtherPlayersInBattle)

        // Co-op round emits casterRegularPipsAfter on successful cast
        val slot0 = CoopPlayerSlot.fromCombatant(
            initialDuel.player.copy(regularPips = 3, powerPips = 0, accuracyBonus = 40),
            save,
            slotIndex = 0
        )
        val slot1 = CoopPlayerSlot.fromCombatant(
            initialDuel.player.copy(id = "u_ally", name = "Ally"),
            save.copy(userId = "u_ally", wizardName = "Ally"),
            slotIndex = 1
        )
        val battle = CoopDuelBattle(
            id = "b_test",
            hostId = "u_caster",
            participantIds = listOf("u_caster", "u_ally"),
            players = mapOf("u_caster" to slot0, "u_ally" to slot1),
            enemies = listOf(CoopEnemySlot.fromEnemyTemplate(enemy, 0)),
            pendingActions = mapOf(
                "u_caster" to CoopRoundAction(
                    round = 1L,
                    type = "cast",
                    spellId = hundredAccBlade.id,
                    targetEnemyIndex = 0
                ),
                "u_ally" to CoopRoundAction(round = 1L, type = "pass")
            )
        )
        val resultMap = CombatEngine.resolveCoopRound(battle, enemy)
        val rawEvents = resultMap["lastRoundEvents"] as? List<Map<String, Any?>> ?: emptyList()
        val events = rawEvents.map { CoopRoundEvent.fromMap(it) }
        val casterEvt = events.firstOrNull { it.casterUid == "u_caster" }
        assertTrue(casterEvt != null && !casterEvt.fizzled && casterEvt.casterRegularPipsAfter >= 0)
    }

    @Test
    fun gameSettings_presetsAndClampingBehavePredictably() {
        val ultra = GameSettings()
        assertEquals(GraphicsPreset.ULTRA, ultra.activePreset)

        val low = GameSettings(
            shaderQuality = GraphicsPreset.LOW.shaderQuality,
            shadowsEnabled = GraphicsPreset.LOW.shadowsEnabled,
            horizonDetail = GraphicsPreset.LOW.horizonDetail,
            targetFps = GraphicsPreset.LOW.targetFps
        )
        assertEquals(GraphicsPreset.LOW, low.activePreset)

        val custom = ultra.copy(shadowsEnabled = false)
        assertNull(custom.activePreset)

        assertEquals(0f, GameSettingsManager.clampVolume(-0.4f), 1e-4f)
        assertEquals(1f, GameSettingsManager.clampVolume(1.5f), 1e-4f)
        assertEquals(0, GameSettingsManager.clampShaderQuality(-3))
        assertEquals(2, GameSettingsManager.clampHorizonDetail(99))
        assertEquals(30, GameSettingsManager.normalizeTargetFps(24))
        assertEquals(45, GameSettingsManager.normalizeTargetFps(45))
        assertEquals(60, GameSettingsManager.normalizeTargetFps(120))
        assertEquals(0.4f, GameSettingsManager.clampSensitivity(0.1f), 1e-4f)
        assertEquals(2.0f, GameSettingsManager.clampSensitivity(3.5f), 1e-4f)
    }

    @Test
    fun gameInput_deadzoneAndDirectionalMergeWorkProperly() {
        val (dxZero, dyZero) = GameInputManager.applyRadialDeadzone(0.08f, -0.05f, deadzone = 0.16f)
        assertEquals(0f, dxZero, 1e-4f)
        assertEquals(0f, dyZero, 1e-4f)

        val (dxFull, dyFull) = GameInputManager.applyRadialDeadzone(1f, 0f, deadzone = 0.16f)
        assertEquals(1f, dxFull, 1e-4f)
        assertEquals(0f, dyFull, 1e-4f)

        val (mxTouch, myTouch) = GameInputManager.combineDirectionalAxes(
            touchX = 0.5f,
            touchY = -0.3f,
            kbdX = -1f,
            kbdY = 1f,
            padX = 0.9f,
            padY = 0.9f
        )
        assertEquals(0.5f, mxTouch, 1e-4f)
        assertEquals(-0.3f, myTouch, 1e-4f)

        val (mxPad, myKbd) = GameInputManager.combineDirectionalAxes(
            touchX = 0f,
            touchY = 0f,
            kbdX = -1f,
            kbdY = -1f,
            padX = 0.7f,
            padY = 0f
        )
        assertEquals(0.7f, mxPad, 1e-4f)
        assertEquals(-1f, myKbd, 1e-4f)
    }
}
