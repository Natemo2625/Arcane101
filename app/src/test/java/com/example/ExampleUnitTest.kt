package com.example

import com.example.combat.CombatantState
import com.example.model.CoopPlayerSlot
import com.example.model.GearRarity
import com.example.model.MagicSchool
import com.example.model.PublicWizard
import com.example.model.SpellCatalog
import com.example.model.WizardSave
import com.example.model.WorldData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
        assertTrue(decoded?.isFemale == true)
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
}
