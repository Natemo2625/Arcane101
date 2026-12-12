package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.WizardRepository
import com.example.model.AccountSettings
import com.example.model.SpellCatalog
import com.example.model.WizardAppearance
import com.example.model.WizardSave
import kotlinx.coroutines.delay

@Composable
fun WizardSelectScreen(
    wizards: List<WizardSave>,
    selectedWizard: WizardSave?,
    accountSettings: AccountSettings?,
    isBusy: Boolean,
    onHighlightWizard: (String) -> Unit,
    onPlayWizard: (WizardSave) -> Unit,
    onCreateNewWizard: () -> Unit,
    onDeleteWizard: (WizardSave) -> Unit,
    onRequestFullDeletion: (String?) -> Unit,
    onCancelFullDeletion: () -> Unit,
    onExecuteExpiredDeletion: () -> Unit,
    onSignOut: () -> Unit,
    onOpenSettings: () -> Unit = {},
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
    var wizardToDelete by remember { mutableStateOf<WizardSave?>(null) }
    var customizingWizardId by remember { mutableStateOf<String?>(null) }
    var showFullDeletionDialog by remember { mutableStateOf(false) }
    var enteredSecurityCode by remember { mutableStateOf("") }
    var nowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }

    val deletionScheduledFor = accountSettings?.deletionScheduledForMs
    LaunchedEffect(deletionScheduledFor) {
        if (deletionScheduledFor != null) {
            var lastRecheckAt = 0L
            while (true) {
                nowMs = System.currentTimeMillis()
                if (nowMs >= deletionScheduledFor && (lastRecheckAt == 0L || nowMs - lastRecheckAt >= 8_000L)) {
                    lastRecheckAt = nowMs
                    onExecuteExpiredDeletion()
                }
                delay(1000L)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.surface
                    )
                )
            )
            .safeDrawingPadding()
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // LEFT PANEL: Account Header, Deletion Banner, 7-Slot Wizard List & Account Controls
            Column(
                modifier = Modifier
                    .weight(1.12f)
                    .fillMaxHeight(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Select Your Wizard",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${wizards.size} / ${WizardRepository.MAX_WIZARDS} Wizard Slots Used",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onCreateNewWizard,
                            enabled = !isBusy && wizards.size < WizardRepository.MAX_WIZARDS,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("new_wizard_slot_button")
                        ) {
                            Icon(Icons.Filled.Add, contentDescription = "New Wizard", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("New Wizard")
                        }
                        OutlinedButton(
                            onClick = onOpenSettings,
                            enabled = !isBusy,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("select_settings_button")
                        ) {
                            Icon(Icons.Filled.Settings, contentDescription = "Settings", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Settings")
                        }
                        OutlinedButton(
                            onClick = onSignOut,
                            enabled = !isBusy,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("select_sign_out_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Sign Out", modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Log Out")
                        }
                    }
                }

                // Active 24-Hour Full Deletion Countdown Banner
                if (deletionScheduledFor != null) {
                    val remainingSec = ((deletionScheduledFor - nowMs).coerceAtLeast(0L)) / 1000L
                    val hrs = remainingSec / 3600L
                    val mins = (remainingSec % 3600L) / 60L
                    val secs = remainingSec % 60L
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.20f)
                        ),
                        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    Icons.Filled.Timer,
                                    contentDescription = "Deletion countdown",
                                    tint = MaterialTheme.colorScheme.error
                                )
                                Column {
                                    Text(
                                        text = if (remainingSec == 0L) {
                                            "Deletion Timer Expired — Auto-Finalizing..."
                                        } else {
                                            "Full Account Deletion in %02dh %02dm %02ds".format(hrs, mins, secs)
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                    Text(
                                        text = if (remainingSec == 0L) {
                                            "Auto-rechecking and erasing all characters and cloud saves..."
                                        } else {
                                            "All characters and cloud saves auto-erase when timer ends."
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            Button(
                                onClick = onCancelFullDeletion,
                                enabled = !isBusy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    contentColor = MaterialTheme.colorScheme.primary
                                ),
                                modifier = Modifier.testTag("cancel_full_deletion_button")
                            ) {
                                Text("Cancel")
                            }
                        }
                    }
                }

                // Scrollable Wizard Slots
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(wizards, key = { it.id }) { wiz ->
                        val isSelected = selectedWizard?.id == wiz.id
                        val school = wiz.magicSchool
                        val castle = SpellCatalog.getCastle(wiz.equippedCastleId)
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) school.accentColor else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) school.primaryColor.copy(alpha = 0.24f) else MaterialTheme.colorScheme.surface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onHighlightWizard(wiz.id) }
                                .testTag("wizard_slot_${wiz.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = wiz.wizardName,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            color = school.primaryColor.copy(alpha = 0.30f),
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "Lvl ${wiz.level} ${school.displayName}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = school.accentColor,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = "${wiz.gold} Gold • ${wiz.wins} Wins • Estate: ${castle.name}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedButton(
                                        onClick = { wizardToDelete = wiz },
                                        enabled = !isBusy,
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("delete_wizard_${wiz.id}")
                                    ) {
                                        Icon(Icons.Filled.Delete, contentDescription = "Delete ${wiz.wizardName}", modifier = Modifier.size(16.dp))
                                    }
                                    Button(
                                        onClick = { onPlayWizard(wiz) },
                                        enabled = !isBusy,
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("play_wizard_${wiz.id}")
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = "Play ${wiz.wizardName}", modifier = Modifier.size(18.dp))
                                        Text("Play")
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Account Data Deletion Trigger
                if (deletionScheduledFor == null) {
                    OutlinedButton(
                        onClick = {
                            enteredSecurityCode = ""
                            showFullDeletionDialog = true
                        },
                        enabled = !isBusy,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("request_full_deletion_button")
                    ) {
                        Icon(Icons.Filled.DeleteForever, contentDescription = "Request Full Data Deletion", modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Request Full Account Data Deletion (24h Grace Period)")
                    }
                }
            }

            // RIGHT PANEL: Live 3D Wizard Turntable & Detailed Loadout Card
            if (selectedWizard != null) {
                val school = selectedWizard.magicSchool
                val hat = SpellCatalog.getGear(selectedWizard.equippedHatId)
                val robe = SpellCatalog.getGear(selectedWizard.equippedRobeId)
                val wand = SpellCatalog.getGear(selectedWizard.equippedWandId)
                val pin = SpellCatalog.getGear(selectedWizard.equippedPinId)

                Column(
                    modifier = Modifier
                        .weight(0.88f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WizardPreview3DCard(
                        school = school,
                        appearance = selectedWizard.appearance,
                        hatId = selectedWizard.visualHatId,
                        robeId = selectedWizard.visualRobeId,
                        wandId = selectedWizard.visualWandId,
                        petId = selectedWizard.equippedPetId,
                        badgeText = "${selectedWizard.wizardName} • Lvl ${selectedWizard.level} ${school.title}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .heightIn(min = 120.dp)
                    )
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, school.accentColor.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "HP ${selectedWizard.currentHp}/${selectedWizard.maxHp} • Mana ${selectedWizard.currentMana}/${selectedWizard.maxMana} • ${selectedWizard.powerPipChance}% Power Pip",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Hat: ${hat.name} • Robe: ${robe.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Wand: ${wand.name} • Pet: ${selectedWizard.petDisplayName()} • Pin: ${pin.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedButton(
                                    onClick = { customizingWizardId = selectedWizard.id },
                                    enabled = !isBusy,
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("customize_selected_wizard_button")
                                ) {
                                    Icon(Icons.Filled.Checkroom, contentDescription = "Customize ${selectedWizard.wizardName}", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Customize")
                                }
                                Button(
                                    onClick = { onPlayWizard(selectedWizard) },
                                    enabled = !isBusy,
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("enter_world_primary_button")
                                ) {
                                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Enter World", modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Enter Starfall Plaza",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirm Single Wizard Slot Deletion
    val targetDelete = wizardToDelete
    if (targetDelete != null) {
        ArcaneLandscapeDialog(
            title = "Delete ${targetDelete.wizardName}?",
            onDismissRequest = { wizardToDelete = null },
            titleColor = MaterialTheme.colorScheme.error,
            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
            widthFraction = 0.70f,
            maxWidth = 540.dp,
            heightFraction = 0.56f,
            footer = {
                TextButton(
                    onClick = { wizardToDelete = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Cancel")
                }
                Button(
                    onClick = {
                        wizardToDelete = null
                        onDeleteWizard(targetDelete)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_delete_wizard_button")
                ) {
                    Text("Delete Wizard")
                }
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = "This permanently deletes Level ${targetDelete.level} ${targetDelete.wizardName} (${targetDelete.magicSchool.displayName}), including their gear, castles, and gold.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }

    // Request 24-Hour Full Data Deletion Dialog
    if (showFullDeletionDialog) {
        val needsCode = accountSettings?.requiresDeletionCode == true
        ArcaneLandscapeDialog(
            title = "Schedule Full Account Data Deletion",
            onDismissRequest = { showFullDeletionDialog = false },
            titleColor = MaterialTheme.colorScheme.error,
            borderColor = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
            widthFraction = 0.78f,
            maxWidth = 600.dp,
            heightFraction = 0.68f,
            footer = {
                TextButton(
                    onClick = { showFullDeletionDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text("Keep Account")
                }
                Button(
                    onClick = {
                        showFullDeletionDialog = false
                        onRequestFullDeletion(if (needsCode) enteredSecurityCode else null)
                    },
                    enabled = !needsCode || enteredSecurityCode.trim().isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("confirm_full_deletion_button")
                ) {
                    Text("Schedule 24h Deletion")
                }
            }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (needsCode) {
                        "Enter the Security Code you created on sign-up to schedule permanent deletion of all your wizards, chat logs, trades, and saves in 24 hours. You can cancel anytime within 24 hours."
                    } else {
                        "Your legacy account was created before Security Codes were introduced, so no code is required. Scheduling starts a 24-hour countdown to permanently erase all your wizards and cloud data (cancellable anytime during the 24 hours)."
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                if (needsCode) {
                    OutlinedTextField(
                        value = enteredSecurityCode,
                        onValueChange = { enteredSecurityCode = it },
                        label = { Text("Account Deletion Security Code") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("deletion_security_code_input")
                    )
                }
            }
        }
    }

    val customizingWizard = customizingWizardId?.let { id -> wizards.firstOrNull { it.id == id } }
    if (customizingWizard != null) {
        WizardCustomizationStudioDialog(
            wizard = customizingWizard,
            initialTab = CustomizerStudioTab.STYLE,
            isBusy = isBusy,
            onDismiss = { customizingWizardId = null },
            onSave = { name, app, hatId, robeId, wandId, petNames ->
                onUpdateCustomization(customizingWizard.id, name, app, hatId, robeId, wandId, petNames)
                customizingWizardId = null
            }
        )
    }
}
