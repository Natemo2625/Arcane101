package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoStories
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Style
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.GearItem
import com.example.model.SpellCatalog
import com.example.model.WizardSave
import com.example.ui.theme.AstralGold
import com.example.ui.theme.LifeEmerald

@Composable
fun SpellbookScreen(
    wizard: WizardSave,
    trackedQuestId: String? = null,
    onSelectTrackedQuest: ((String) -> Unit)? = null,
    onAddSpellCopy: (String) -> Unit,
    onRemoveSpellCopy: (String) -> Unit,
    onBuyOrEquipGear: (GearItem) -> Unit,
    onBackToWorld: () -> Unit,
    onOpenSocialHub: () -> Unit
) {
    BackHandler { onBackToWorld() }
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Deck (${wizard.deckSpellIds.size}/40)", "Treasure (${wizard.treasureCards.size})", "Gear & Stats", "Quests")

    Scaffold(
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBackToWorld) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to 3D World"
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Wizard Spellbook",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Lv.${wizard.level} ${wizard.magicSchool.displayName} • ${wizard.xp}/${wizard.level * 180} XP",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                TabRow(selectedTabIndex = selectedTab) {
                    tabs.forEachIndexed { idx, title ->
                        Tab(
                            selected = selectedTab == idx,
                            onClick = { selectedTab = idx },
                            text = { Text(title, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("spellbook_tab_$idx")
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.background,
                windowInsets = WindowInsets(0, 0, 0, 0),
                modifier = Modifier.navigationBarsPadding()
            ) {
                NavigationBarItem(
                    selected = false,
                    onClick = onBackToWorld,
                    icon = { Icon(Icons.Filled.Explore, contentDescription = "3D World") },
                    label = { Text("Explore 3D") }
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Filled.AutoStories, contentDescription = "Spellbook") },
                    label = { Text("Spellbook") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onOpenSocialHub,
                    icon = { Icon(Icons.Filled.Groups, contentDescription = "Social Hub") },
                    label = { Text("Social Hub") }
                )
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    item {
                        Text(
                            text = "Tap + or - to customize your active combat deck (up to 4 copies per spell).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(wizard.learnedSpellIds.distinct()) { spellId ->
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
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(spell.school.primaryColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${spell.pipCost}", style = MaterialTheme.typography.titleMedium, color = Color.White)
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(spell.name, style = MaterialTheme.typography.titleMedium, color = spell.school.accentColor)
                                    Text("${spell.accuracy}% Acc • ${spell.description}", style = MaterialTheme.typography.bodyMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { onRemoveSpellCopy(spellId) },
                                        enabled = count > 0
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Remove copy")
                                    }
                                    Text(
                                        text = "$count",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = AstralGold,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                    IconButton(
                                        onClick = { onAddSpellCopy(spellId) },
                                        enabled = count < 4
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Add copy")
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (wizard.treasureCards.isEmpty()) {
                        item {
                            EmptyStateCard(
                                title = "No Treasure Cards Yet",
                                subtitle = "Win Duel Circle battles or trade with other Wizards in the Social Hub Exchange!"
                            )
                        }
                    } else {
                        val grouped = wizard.treasureCards.groupingBy { it }.eachCount().entries.toList()
                        items(grouped) { (tcId, qty) ->
                            val tc = SpellCatalog.getSpell(tcId)
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, AstralGold.copy(alpha = 0.6f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Style, contentDescription = tc.name, tint = AstralGold)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("${tc.name} x$qty", style = MaterialTheme.typography.titleMedium, color = AstralGold)
                                        Text("${tc.pipCost} Pip • ${tc.accuracy}% Acc • ${tc.description}", style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                            }
                        }
                    }
                }

                2 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text("Wizard Combat Stats", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                Text("Health: ${wizard.currentHp}/${wizard.maxHp} • Mana: ${wizard.currentMana}/${wizard.maxMana}")
                                Text("Power Pip Chance: ${wizard.powerPipChance}% • Bonus Accuracy: +${wizard.accuracyBonus}%")
                                Text("Duels Won: ${wizard.wins} • Gold: ${wizard.gold}", color = AstralGold)
                            }
                        }
                    }
                    items(SpellCatalog.gearCatalog) { gear ->
                        val equipped = gear.id in listOf(
                            wizard.equippedHatId,
                            wizard.equippedRobeId,
                            wizard.equippedWandId,
                            wizard.equippedPetId
                        )
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(1.dp, if (equipped) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${gear.name} (${gear.slot.name})", style = MaterialTheme.typography.titleMedium, color = gear.school.accentColor)
                                    Text(gear.description, style = MaterialTheme.typography.bodyMedium)
                                }
                                if (equipped) {
                                    Text("Equipped", style = MaterialTheme.typography.labelLarge, color = LifeEmerald)
                                } else {
                                    OutlinedButton(
                                        onClick = { onBuyOrEquipGear(gear) },
                                        enabled = wizard.gold >= gear.goldCost
                                    ) {
                                        Text("${gear.goldCost}g")
                                    }
                                }
                            }
                        }
                    }
                }

                3 -> {
                    val activeTracked = trackedQuestId
                        ?: SpellCatalog.quests.firstOrNull { !wizard.completedQuestIds.contains(it.id) }?.id
                    items(SpellCatalog.quests) { quest ->
                        val done = wizard.completedQuestIds.contains(quest.id)
                        val isTracked = !done && quest.id == activeTracked
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            border = BorderStroke(
                                width = if (isTracked) 1.5.dp else 1.dp,
                                color = if (done) LifeEmerald else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(quest.title, style = MaterialTheme.typography.titleLarge, color = if (done) LifeEmerald else MaterialTheme.colorScheme.primary)
                                    Text("From ${quest.giverName} • Go to ${quest.targetZone.displayName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(quest.objectiveText, style = MaterialTheme.typography.bodyMedium)
                                    Text("Reward: ${quest.rewardXp} XP • ${quest.rewardGold} Gold", style = MaterialTheme.typography.labelSmall, color = AstralGold)
                                }
                                if (done) {
                                    Icon(Icons.Filled.CheckCircle, contentDescription = "Completed", tint = LifeEmerald)
                                } else if (onSelectTrackedQuest != null) {
                                    OutlinedButton(
                                        onClick = { onSelectTrackedQuest(quest.id) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(if (isTracked) "Tracking" else "Track")
                                    }
                                }
                            }
                        }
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
            modifier = Modifier.padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.AutoStories, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(34.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
