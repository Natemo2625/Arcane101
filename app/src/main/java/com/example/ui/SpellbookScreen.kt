package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CastleItem
import com.example.model.FurnitureItem
import com.example.model.GearItem
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.SpellDef
import com.example.model.WizardAppearance
import com.example.model.WizardSave
import com.example.ui.theme.AstralGold
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import com.example.viewmodel.WizardViewModel

@Composable
fun SpellbookScreen(
    wizard: WizardSave,
    trackedQuestId: String? = null,
    onSelectTrackedQuest: ((String) -> Unit)? = null,
    onAddSpellCopy: (String) -> Unit,
    onRemoveSpellCopy: (String) -> Unit,
    onLearnSpell: (SpellDef) -> Unit,
    onBuyOrEquipGear: (GearItem) -> Unit,
    onBuyOrEquipCastle: (CastleItem) -> Unit = {},
    onBuyFurniture: (FurnitureItem) -> Unit = {},
    onTogglePlaceFurniture: (String) -> Unit = {},
    onSellGear: (String) -> Unit = {},
    onSellTreasureCard: (String) -> Unit = {},
    onSellFurniture: (String) -> Unit = {},
    onSellCastle: (String) -> Unit = {},
    onFeedPetSnack: () -> Unit = {},
    onCraftRecipe: (String) -> Unit = {},
    onEquipBadge: (String) -> Unit = {},
    onBackToWorld: () -> Unit,
    onOpenSocialHub: () -> Unit,
    onUpdateCustomization: (
        wizardId: String,
        wizardName: String,
        appearance: WizardAppearance,
        cosmeticHatId: String,
        cosmeticRobeId: String,
        cosmeticWandId: String,
        petNames: Map<String, String>
    ) -> Unit = { _, _, _, _, _, _, _ -> }
) {
    BackHandler { onBackToWorld() }
    var selectedTab by remember { mutableIntStateOf(0) }
    var trainerSchool by remember(wizard.magicSchool) { mutableStateOf(wizard.magicSchool) }
    var gearSlotFilter by remember { mutableStateOf<GearSlot?>(null) }
    var gearItemSpellsOnly by remember { mutableStateOf(false) }
    var studioInitialTab by remember { mutableStateOf<CustomizerStudioTab?>(null) }

    val tabs = listOf(
        "Deck (${wizard.deckSpellIds.size}/40)",
        "Train Spells",
        "Treasure (${wizard.treasureCards.size})",
        "Gear & Pins",
        "Castles & Housing",
        "Quests",
        "Pets & Forge"
    )

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .safeDrawingPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconButton(
                        onClick = onBackToWorld,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to 3D World"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${wizard.wizardName}'s Spellbook",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Lv.${wizard.level} ${wizard.magicSchool.displayName} • ${wizard.xp}/${wizard.level * 180} XP • ${wizard.gold}g",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { studioInitialTab = CustomizerStudioTab.STYLE },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("spellbook_look_button")
                        ) {
                            Icon(Icons.Filled.Checkroom, contentDescription = "Wizard Studio", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Look", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onBackToWorld,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Explore, contentDescription = "Explore 3D", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("3D World", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = onOpenSocialHub,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.Groups, contentDescription = "Social Hub", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(5.dp))
                            Text("Social Hub", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                ArcanePillTabs(
                    tabs = tabs,
                    selectedIndex = selectedTab,
                    onSelect = { selectedTab = it },
                    testTagPrefix = "spellbook_tab"
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
            }
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 320.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Tap + or - to customize your active combat deck (up to 4 copies per spell).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    val equippedGearSpells = SpellCatalog.grantedSpellsForGear(
                        hatId = wizard.equippedHatId,
                        robeId = wizard.equippedRobeId,
                        wandId = wizard.equippedWandId,
                        petId = wizard.equippedPetId,
                        pinId = wizard.equippedPinId
                    )
                    if (equippedGearSpells.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            val groupedGearSpells = equippedGearSpells.groupingBy { it.id }.eachCount().entries.toList()
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = ManaCyan.copy(alpha = 0.10f)),
                                border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.65f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = "Equipped Gear Spells",
                                            tint = ManaCyan,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Equipped Gear Spells (Auto-Added to Battle Deck)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ManaCyan
                                        )
                                    }
                                    groupedGearSpells.forEach { (spellId, qty) ->
                                        val s = SpellCatalog.getSpell(spellId)
                                        Text(
                                            text = "• ${s.name}${if (qty > 1) " x$qty" else ""} (${s.pipCost} Pip, ${s.accuracy}% Acc) — ${s.description}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }
                    gridItems(wizard.learnedSpellIds.distinct()) { spellId ->
                        val spell = SpellCatalog.getSpell(spellId)
                        val count = wizard.deckSpellIds.count { it == spellId }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, spell.school.primaryColor.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(spell.school.primaryColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${spell.pipCost}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(spell.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = spell.school.accentColor)
                                    Text("${spell.accuracy}% Acc • ${spell.description}", style = MaterialTheme.typography.bodySmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onRemoveSpellCopy(spellId) },
                                        enabled = count > 0,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Remove copy")
                                    }
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = AstralGold,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    IconButton(
                                        onClick = { onAddSpellCopy(spellId) },
                                        enabled = count < 4,
                                        modifier = Modifier.size(44.dp)
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add copy")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Arcane Spell Academy — Train spells from your own school (50% tuition discount) or cross-train any school! Equip a Mastery Pin to convert Power Pips & Gear Damage for a cross-trained school.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(MagicSchool.entries) { sch ->
                                    FilterChip(
                                        selected = trainerSchool == sch,
                                        onClick = { trainerSchool = sch },
                                        label = {
                                            Text(
                                                if (sch == wizard.magicSchool) "${sch.displayName} (Yours)"
                                                else sch.displayName
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    val schoolSpells = SpellCatalog.trainableSpells.filter { it.school == trainerSchool }
                    gridItems(schoolSpells, key = { it.id }) { spell ->
                        val isLearned = wizard.learnedSpellIds.contains(spell.id)
                        val levelMet = wizard.level >= spell.unlockLevel
                        val cost = WizardViewModel.spellTuitionCost(wizard, spell)
                        SpellTrainerRowCard(
                            spell = spell,
                            isLearned = isLearned,
                            levelMet = levelMet,
                            cost = cost,
                            canAfford = wizard.gold >= cost,
                            onTrain = { onLearnSpell(spell) }
                        )
                    }
                }

                2 -> {
                    if (wizard.treasureCards.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyStateCard(
                                title = "No Treasure Cards Yet",
                                subtitle = "Win Duel Circle battles or trade with other Wizards in the Social Hub Exchange!"
                            )
                        }
                    } else {
                        val grouped = wizard.treasureCards.groupingBy { it }.eachCount().entries.toList()
                        gridItems(grouped) { (tcId, qty) ->
                            val tc = SpellCatalog.getSpell(tcId)
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, AstralGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Filled.Style, contentDescription = tc.name, tint = AstralGold)
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text("${tc.name} x$qty", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = AstralGold)
                                        Text("${tc.pipCost} Pip • ${tc.accuracy}% Acc • ${tc.description}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    OutlinedButton(
                                        onClick = { onSellTreasureCard(tcId) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Text("Sell +${tc.sellGold}g")
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        val equippedPin = SpellCatalog.getGear(wizard.equippedPinId)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("Wizard Combat Stats & Attunement", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                Text(
                                    text = "HP: ${wizard.currentHp}/${wizard.maxHp} • Mana: ${wizard.currentMana}/${wizard.maxMana} • PP: ${wizard.powerPipChance}% • Acc: +${wizard.accuracyBonus}%",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Text(
                                    text = if (equippedPin.masterySchool != null) {
                                        "Mastery Pin Active: ${equippedPin.name} (Cross-school Power Pips & School Gear boosted for ${equippedPin.masterySchool.displayName}!)"
                                    } else {
                                        "Mastery Pin: None attached (Buy a Mastery Pin below to cross-train with full Power Pip & Gear scaling!)"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ManaCyan
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Visual Look: ${SpellCatalog.getGear(wizard.visualHatId).name} • ${SpellCatalog.getGear(wizard.visualRobeId).name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { studioInitialTab = CustomizerStudioTab.GEAR_DYE },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("open_gear_stitch_button")
                                    ) {
                                        Icon(Icons.Filled.Checkroom, contentDescription = "Change Gear Look and Dye", modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Gear Look & Dye", style = MaterialTheme.typography.labelMedium)
                                    }
                                }
                            }
                        }
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            item {
                                FilterChip(
                                    selected = gearSlotFilter == null,
                                    onClick = { gearSlotFilter = null },
                                    label = { Text("All Gear") }
                                )
                            }
                            item {
                                FilterChip(
                                    selected = gearItemSpellsOnly,
                                    onClick = { gearItemSpellsOnly = !gearItemSpellsOnly },
                                    leadingIcon = {
                                        Icon(
                                            Icons.Filled.AutoAwesome,
                                            contentDescription = null,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    },
                                    label = { Text("Item Spells") },
                                    modifier = Modifier.testTag("spellbook_item_spells_filter")
                                )
                            }
                            items(GearSlot.entries) { slot ->
                                FilterChip(
                                    selected = gearSlotFilter == slot,
                                    onClick = { gearSlotFilter = slot },
                                    label = { Text(if (slot == GearSlot.PIN) "MASTERY PINS" else slot.name) }
                                )
                            }
                        }
                    }
                    val ownedGearIds = (wizard.ownedGearIds + listOf(
                        wizard.equippedHatId,
                        wizard.equippedRobeId,
                        wizard.equippedWandId,
                        wizard.equippedPetId,
                        wizard.equippedPinId,
                        "hat_apprentice",
                        "robe_apprentice",
                        "wand_ember",
                        "pet_imp",
                        "pin_none"
                    )).toSet()
                    val filteredGear = SpellCatalog.gearCatalog.filter {
                        (gearSlotFilter == null || it.slot == gearSlotFilter) &&
                            (!gearItemSpellsOnly || it.grantedSpellIds.isNotEmpty() || it.mayCastAbilities.isNotEmpty() || it.willCastAbilities.isNotEmpty())
                    }
                    gridItems(filteredGear, key = { it.id }) { gear ->
                        val equipped = gear.id in listOf(
                            wizard.equippedHatId,
                            wizard.equippedRobeId,
                            wizard.equippedWandId,
                            wizard.equippedPetId,
                            wizard.equippedPinId
                        )
                        val isOwned = gear.id in ownedGearIds
                        GearShopItemCard(
                            gear = gear,
                            isEquipped = equipped,
                            isOwned = isOwned,
                            canAfford = wizard.gold >= gear.goldCost,
                            onAction = { onBuyOrEquipGear(gear) },
                            onSell = { onSellGear(gear.id) },
                            isSameSchoolPinBlocked = SpellCatalog.isSameSchoolPinRestricted(gear, wizard.magicSchool)
                        )
                    }
                }

                4 -> {
                    val ownedCastles = (wizard.ownedCastleIds + "castle_dorm").distinct()
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Estates, Boss-Drop Castles & Furnishing (${wizard.placedFurnitureIds.size}/16 placed in room)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstralGold
                        )
                    }
                    gridItems(SpellCatalog.castleCatalog, key = { it.id }) { castle ->
                        CastleShopRow(
                            castle = castle,
                            isOwned = ownedCastles.contains(castle.id) || castle.isDefault,
                            isEquipped = wizard.equippedCastleId == castle.id,
                            canAfford = wizard.gold >= castle.goldCost,
                            onBuyOrEquip = { onBuyOrEquipCastle(castle) },
                            onSell = { onSellCastle(castle.id) }
                        )
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Furniture Catalog & Drops (Place/Store your items)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = LifeEmerald
                        )
                    }
                    gridItems(SpellCatalog.furnitureCatalog, key = { it.id }) { furn ->
                        val ownedQty = wizard.ownedFurnitureIds.count { it == furn.id }
                        val placedQty = wizard.placedFurnitureIds.count { it == furn.id }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${furn.name} (Owned: $ownedQty • Placed: $placedQty)",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = furn.school.accentColor
                                    )
                                    Text(furn.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    if (furn.isDropOnly && ownedQty == 0 && furn.dropSourceHint.isNotBlank()) {
                                        Text(furn.dropSourceHint, style = MaterialTheme.typography.labelSmall, color = AstralGold)
                                    }
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (ownedQty > 0) {
                                        Button(
                                            onClick = { onTogglePlaceFurniture(furn.id) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        ) {
                                            Text(if (placedQty < ownedQty) "Place" else "Store")
                                        }
                                        OutlinedButton(
                                            onClick = { onSellFurniture(furn.id) },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        ) {
                                            Text("Sell +${furn.sellValue}g")
                                        }
                                    }
                                    if (!furn.isDropOnly) {
                                        OutlinedButton(
                                            onClick = { onBuyFurniture(furn) },
                                            enabled = wizard.gold >= furn.goldCost,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.heightIn(min = 42.dp)
                                        ) {
                                            Text("Buy ${furn.goldCost}g")
                                        }
                                    } else if (ownedQty == 0) {
                                        ArcaneStatusPill(text = "Drop Only", color = AstralGold)
                                    }
                                }
                            }
                        }
                    }
                }

                5 -> {
                    val activeMain = SpellCatalog.activeMainQuest(wizard.completedQuestIds)
                    val completedSet = wizard.completedQuestIds.toSet()
                    val unlockedIds = SpellCatalog.unlockedIncompleteQuests(
                        completedQuestIds = wizard.completedQuestIds,
                        school = wizard.magicSchool,
                        level = wizard.level.toInt()
                    ).map { it.id }.toSet()
                    val visibleQuests = SpellCatalog.quests.filter { q ->
                        completedSet.contains(q.id) || unlockedIds.contains(q.id)
                    }
                    val lockedMainCount = SpellCatalog.mainStoryQuests()
                        .count { !completedSet.contains(it.id) && it.id != activeMain?.id }
                    val activeTracked = trackedQuestId?.takeIf { unlockedIds.contains(it) }
                        ?: visibleQuests.firstOrNull { !completedSet.contains(it.id) }?.id
                    gridItems(visibleQuests, key = { it.id }) { quest ->
                        val done = completedSet.contains(quest.id)
                        val isTracked = !done && quest.id == activeTracked
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(
                                width = if (isTracked) 1.5.dp else 1.dp,
                                color = when {
                                    done -> LifeEmerald
                                    quest.isOptionalSpellQuest -> ManaCyan
                                    else -> MaterialTheme.colorScheme.primary
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    if (quest.isOptionalSpellQuest) {
                                        Text(
                                            text = "OPTIONAL SPELL QUEST • ${quest.requiredSchool?.displayName?.uppercase() ?: ""} LV.${quest.requiredLevel}+",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = ManaCyan
                                        )
                                    } else if (!done) {
                                        Text(
                                            text = "ACTIVE MAIN STORY QUEST",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = AstralGold
                                        )
                                    }
                                    Text(
                                        text = quest.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (done) LifeEmerald else if (quest.isOptionalSpellQuest) ManaCyan else MaterialTheme.colorScheme.primary
                                    )
                                    Text("From ${quest.giverName} • Go to ${quest.targetZone.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(quest.objectiveText, style = MaterialTheme.typography.bodySmall)
                                    val spellBonus = quest.rewardSpellId?.let { " • +Spell: ${SpellCatalog.getSpell(it).name}" } ?: ""
                                    val furnBonus = quest.rewardFurnitureId?.let { " • +Housing: ${SpellCatalog.getFurniture(it).name}" } ?: ""
                                    Text("Reward: ${quest.rewardXp} XP • ${quest.rewardGold} Gold$spellBonus$furnBonus", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                                }
                                if (done) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = LifeEmerald)
                                } else if (onSelectTrackedQuest != null) {
                                    OutlinedButton(
                                        onClick = { onSelectTrackedQuest(quest.id) },
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.heightIn(min = 42.dp)
                                    ) {
                                        Text(if (isTracked) "Tracking" else "Track")
                                    }
                                }
                            }
                        }
                    }
                    if (lockedMainCount > 0) {
                        item(key = "locked_main_quests_notice", span = { GridItemSpan(maxLineSpan) }) {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                                modifier = Modifier.testTag("locked_main_quests_notice")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Lock,
                                        contentDescription = "Locked Storyline Quests",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Future Main Quests Locked ($lockedMainCount remaining)",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "Main storyline quests must be completed in order. Complete \"${activeMain?.title ?: "your active quest"}\" to unlock the next chapter.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                6 -> {
                    val petId = wizard.equippedPetId.ifBlank { "pet_imp" }
                    val petGear = SpellCatalog.getGear(petId)
                    val petAff = wizard.petAffinityFor(petId)
                    val hatched = wizard.hatchedTraitFor(petId)
                    val todayUtc = SpellCatalog.utcTodayString()
                    val dailyBounties = SpellCatalog.dailyBountiesForDate(todayUtc)

                    item(key = "pet_affinity_card", span = { GridItemSpan(maxLineSpan) }) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.2.dp, petGear.school.accentColor.copy(alpha = 0.75f))
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                val displayPetName = wizard.petDisplayName(petId)
                                val petHeading = if (displayPetName != petGear.name) {
                                    "Companion Pet: $displayPetName (${petGear.name})"
                                } else {
                                    "Companion Pet: ${petGear.name}"
                                }
                                Text(
                                    text = petHeading,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = petGear.school.accentColor
                                )
                                Text(
                                    text = "Hatching Affinity: $petAff/${SpellCatalog.MAX_PET_AFFINITY} (Win duels or feed snacks; at 100/100 hatch in Social -> Pet Hatchery at any level!)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LinearProgressIndicator(
                                    progress = { (petAff.toFloat() / SpellCatalog.MAX_PET_AFFINITY.toFloat()).coerceIn(0f, 1f) },
                                    color = if (petAff >= SpellCatalog.MAX_PET_AFFINITY) LifeEmerald else AstralGold,
                                    trackColor = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (hatched != null) {
                                    val statMeta = SpellCatalog.PetStatModType.fromKey(hatched.statBonusType)
                                    Text(
                                        text = "Inherited Traits: May-Cast ${hatched.mayCastLabel} • Will-Cast ${hatched.willCastLabel} • +${hatched.statBonusValue}${statMeta.unit}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ManaCyan,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Button(
                                        onClick = onFeedPetSnack,
                                        enabled = petAff < SpellCatalog.MAX_PET_AFFINITY && wizard.gold >= SpellCatalog.PET_SNACK_GOLD_COST,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("feed_pet_snack_button")
                                    ) {
                                        Text(
                                            if (petAff >= SpellCatalog.MAX_PET_AFFINITY) "Ready to Hatch (100/100)"
                                            else "Feed Snack (-${SpellCatalog.PET_SNACK_GOLD_COST}g, +${SpellCatalog.PET_SNACK_AFFINITY_GAIN} Aff.)"
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { studioInitialTab = CustomizerStudioTab.PET },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("customize_pet_button")
                                    ) {
                                        Text("Name & Dye Pet")
                                    }
                                    OutlinedButton(
                                        onClick = onOpenSocialHub,
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("go_pet_hatchery_button")
                                    ) {
                                        Text("Hatchery")
                                    }
                                }
                            }
                        }
                    }

                    item(key = "badges_header", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Cosmetic Badges (Unlocked ${wizard.unlockedBadgeIds.size}/${SpellCatalog.badgeCatalog.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstralGold
                        )
                    }
                    item(key = "badges_row", span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(SpellCatalog.badgeCatalog) { badge ->
                                val unlocked = wizard.unlockedBadgeIds.contains(badge.id)
                                val equipped = wizard.equippedBadgeId == badge.id
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (equipped) badge.school.primaryColor.copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.surfaceVariant
                                    ),
                                    border = BorderStroke(
                                        1.dp,
                                        if (equipped) AstralGold else if (unlocked) badge.school.accentColor else MaterialTheme.colorScheme.outline
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(badge.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = badge.school.accentColor)
                                        Text(badge.unlockHint, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        OutlinedButton(
                                            onClick = { onEquipBadge(if (equipped) "" else badge.id) },
                                            enabled = unlocked,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .heightIn(min = 40.dp)
                                                .testTag("equip_badge_${badge.id}")
                                        ) {
                                            Text(
                                                when {
                                                    equipped -> "Equipped"
                                                    unlocked -> "Equip"
                                                    else -> "Locked"
                                                },
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "bounties_header", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Daily Boss Bounties ($todayUtc UTC)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ManaCyan
                        )
                    }
                    gridItems(dailyBounties, key = { it.id }) { bounty ->
                        val claimed = wizard.dailyBountyDate == todayUtc && wizard.claimedBountyIds.contains(bounty.id)
                        val reagent = SpellCatalog.getReagent(bounty.rewardReagentId)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, if (claimed) LifeEmerald else reagent.school.accentColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(bounty.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = reagent.school.accentColor)
                                    Text("Realm: ${bounty.targetZone.displayName}", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        "Reward: +${bounty.rewardXp} XP • +${bounty.rewardGold}g • +${bounty.rewardReagentCount}x ${reagent.name}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = AstralGold
                                    )
                                }
                                ArcaneStatusPill(
                                    text = if (claimed) "CLAIMED" else "ACTIVE",
                                    color = if (claimed) LifeEmerald else ManaCyan
                                )
                            }
                        }
                    }

                    item(key = "reagents_header", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = "Reagent Pouch & Sovereign Crafting Workshop",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AstralGold
                        )
                    }
                    item(key = "reagents_pouch", span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(SpellCatalog.reagentCatalog) { reagent ->
                                val owned = wizard.reagents[reagent.id] ?: 0L
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    border = BorderStroke(1.dp, reagent.school.accentColor.copy(alpha = 0.65f))
                                ) {
                                    Text(
                                        text = "${reagent.name}: $owned",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = reagent.school.accentColor,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                    gridItems(SpellCatalog.craftingRecipes, key = { it.id }) { recipe ->
                        val output = SpellCatalog.getGear(recipe.outputGearId)
                        val hasGold = wizard.gold >= recipe.goldCost
                        val hasReagents = recipe.reagentCosts.all { (rId, req) -> (wizard.reagents[rId] ?: 0L) >= req }
                        val alreadyOwned = wizard.ownedGearIds.contains(output.id)
                        val costsText = recipe.reagentCosts.entries.joinToString(", ") { (rId, req) ->
                            val rName = SpellCatalog.getReagent(rId).name
                            val have = wizard.reagents[rId] ?: 0L
                            "$have/${req} $rName"
                        }
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, output.school.accentColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "${output.name} (${output.rarity.label})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = output.school.accentColor
                                    )
                                    Text(output.description, style = MaterialTheme.typography.bodySmall)
                                    Text(
                                        text = "Cost: ${recipe.goldCost}g • $costsText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (hasGold && hasReagents) LifeEmerald else AstralGold
                                    )
                                }
                                Button(
                                    onClick = { onCraftRecipe(recipe.id) },
                                    enabled = hasGold && hasReagents,
                                    modifier = Modifier
                                        .heightIn(min = 44.dp)
                                        .testTag("craft_${recipe.id}_button")
                                ) {
                                    Text(if (alreadyOwned) "Craft Copy" else "Craft")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val openTab = studioInitialTab
    if (openTab != null) {
        WizardCustomizationStudioDialog(
            wizard = wizard,
            initialTab = openTab,
            onDismiss = { studioInitialTab = null },
            onSave = { name, app, hatId, robeId, wandId, petNames ->
                onUpdateCustomization(wizard.id, name, app, hatId, robeId, wandId, petNames)
                studioInitialTab = null
            }
        )
    }
}

@Composable
fun SpellTrainerRowCard(
    spell: SpellDef,
    isLearned: Boolean,
    levelMet: Boolean,
    cost: Int,
    canAfford: Boolean,
    onTrain: () -> Unit
) {
    val isQuestOnly = spell.id in SpellCatalog.questOnlySpellIds
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        border = BorderStroke(
            1.dp,
            if (isLearned) LifeEmerald.copy(alpha = 0.7f) else spell.school.primaryColor.copy(alpha = 0.6f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(spell.school.primaryColor),
                contentAlignment = Alignment.Center
            ) {
                Text("${spell.pipCost}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = spell.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = spell.school.accentColor
                )
                val prefix = if (isQuestOnly) "Lv.${spell.unlockLevel} ${spell.school.displayName} Spell Quest Only" else "Lv.${spell.unlockLevel}"
                Text(
                    text = "$prefix • ${spell.accuracy}% Acc • ${spell.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            when {
                isLearned -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = LifeEmerald.copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = "Learned", tint = LifeEmerald, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Learned", style = MaterialTheme.typography.labelSmall, color = LifeEmerald)
                        }
                    }
                }
                isQuestOnly -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = "Unlock via Lv.${spell.unlockLevel} ${spell.school.displayName} Quest", tint = AstralGold, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lv.${spell.unlockLevel} Quest", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                        }
                    }
                }
                !levelMet -> {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surface
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = "Requires level ${spell.unlockLevel}", tint = ManaCyan, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lv.${spell.unlockLevel}", style = MaterialTheme.typography.labelSmall, color = ManaCyan)
                        }
                    }
                }
                else -> {
                    Button(
                        onClick = onTrain,
                        enabled = canAfford,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier
                            .heightIn(min = 42.dp)
                            .testTag("train_spell_${spell.id}")
                    ) {
                        Icon(Icons.Filled.AutoFixHigh, contentDescription = "Train ${spell.name}", modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Filled.MonetizationOn, contentDescription = null, modifier = Modifier.size(13.dp))
                        Text("$cost")
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(title: String, subtitle: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.AutoStories, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(30.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
