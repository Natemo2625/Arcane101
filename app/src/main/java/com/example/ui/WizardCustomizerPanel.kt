package com.example.ui

import android.opengl.GLSurfaceView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.AppearanceSwatch
import com.example.model.GearItem
import com.example.model.GearSlot
import com.example.model.MagicSchool
import com.example.model.SpellCatalog
import com.example.model.WizardAppearance
import com.example.model.WizardAppearanceCatalog
import com.example.model.WizardNameGenerator
import com.example.model.WizardSave
import com.example.ui.theme.AstralGold
import com.example.ui.theme.ManaCyan
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldGameState

enum class CustomizerStudioTab(val label: String) {
    STYLE("Identity & Style"),
    GEAR_DYE("Gear Look & Dye"),
    PET("Companion Pet")
}

@Composable
fun WizardPreview3DCard(
    school: MagicSchool,
    appearance: WizardAppearance,
    hatId: String = "hat_apprentice",
    robeId: String = "robe_apprentice",
    wandId: String = "wand_ember",
    petId: String = "pet_imp",
    badgeText: String = "${school.displayName} • ${appearance.hatStyleName}",
    modifier: Modifier = Modifier
) {
    val previewState = remember {
        WorldGameState().apply {
            previewMode = true
            previewSchool = school
            previewAppearance = appearance
            previewHatId = hatId
            previewRobeId = robeId
            previewWandId = wandId
            previewPetId = petId
        }
    }

    LaunchedEffect(school, appearance, hatId, robeId, wandId, petId) {
        previewState.previewSchool = school
        previewState.previewAppearance = appearance
        previewState.previewHatId = hatId
        previewState.previewRobeId = robeId
        previewState.previewWandId = wandId
        previewState.previewPetId = petId
    }

    Card(
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.5.dp, school.accentColor.copy(alpha = 0.75f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        previewState.previewYawOffset += dragAmount.x * 0.45f
                    }
                }
        ) {
            AndroidView(
                factory = { ctx ->
                    GLSurfaceView(ctx).apply {
                        isFocusable = false
                        isFocusableInTouchMode = false
                        setEGLContextClientVersion(2)
                        setRenderer(SpiralWorldRenderer(previewState))
                        renderMode = GLSurfaceView.RENDERMODE_CONTINUOUSLY
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, school.accentColor.copy(alpha = 0.55f)),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = school.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.background.copy(alpha = 0.65f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
            ) {
                Text(
                    text = "Drag to rotate 3D",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun WizardCustomizerPanel(
    school: MagicSchool,
    appearance: WizardAppearance,
    onAppearanceChange: (WizardAppearance) -> Unit,
    modifier: Modifier = Modifier,
    previewHeightDp: Int = 200,
    showPreviewCard: Boolean = true,
    hatId: String = "hat_apprentice",
    robeId: String = "robe_apprentice",
    wandId: String = "wand_ember",
    petId: String = "pet_imp"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (showPreviewCard) {
            WizardPreview3DCard(
                school = school,
                appearance = appearance,
                hatId = hatId,
                robeId = robeId,
                wandId = wandId,
                petId = petId,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(previewHeightDp.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Wizard Style: ${if (appearance.isFemale) "Witch (Female)" else "Wizard (Male)"}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !appearance.isFemale,
                    onClick = { onAppearanceChange(appearance.copy(isFemale = false)) },
                    label = { Text("Wizard (Male)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = school.primaryColor.copy(alpha = 0.28f),
                        selectedLabelColor = school.accentColor
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gender_male_chip")
                )
                FilterChip(
                    selected = appearance.isFemale,
                    onClick = { onAppearanceChange(appearance.copy(isFemale = true)) },
                    label = { Text("Witch (Female)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = school.primaryColor.copy(alpha = 0.28f),
                        selectedLabelColor = school.accentColor
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("gender_female_chip")
                )
            }
        }

        SwatchSelectorRow(
            title = "Skin Tone",
            selectedLabel = appearance.skinTone.label,
            swatches = WizardAppearanceCatalog.skinTones,
            selectedIndex = appearance.skinToneIndex,
            tagPrefix = "skin_swatch",
            onSelect = { idx -> onAppearanceChange(appearance.copy(skinToneIndex = idx)) }
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Hairstyle: ${appearance.hairStyleName}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(WizardAppearanceCatalog.hairStyles) { idx, label ->
                    val selected = idx == appearance.hairStyleIndex
                    FilterChip(
                        selected = selected,
                        onClick = { onAppearanceChange(appearance.copy(hairStyleIndex = idx)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = school.primaryColor.copy(alpha = 0.28f),
                            selectedLabelColor = school.accentColor
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hair_style_$idx")
                    )
                }
            }
        }

        SwatchSelectorRow(
            title = "Hair Color",
            selectedLabel = appearance.hairColor.label,
            swatches = WizardAppearanceCatalog.hairColors,
            selectedIndex = appearance.hairColorIndex,
            tagPrefix = "hair_color",
            onSelect = { idx -> onAppearanceChange(appearance.copy(hairColorIndex = idx)) }
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = "Headgear: ${appearance.hatStyleName}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                itemsIndexed(WizardAppearanceCatalog.hatStyles) { idx, label ->
                    val selected = idx == appearance.hatStyleIndex
                    FilterChip(
                        selected = selected,
                        onClick = { onAppearanceChange(appearance.copy(hatStyleIndex = idx)) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = school.primaryColor.copy(alpha = 0.28f),
                            selectedLabelColor = school.accentColor
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("hat_style_$idx")
                    )
                }
            }
        }

        SwatchSelectorRow(
            title = "Robe Trim & Cape",
            selectedLabel = appearance.robeTrimColor.label,
            swatches = WizardAppearanceCatalog.robeTrimColors,
            selectedIndex = appearance.robeTrimColorIndex,
            tagPrefix = "trim_color",
            onSelect = { idx -> onAppearanceChange(appearance.copy(robeTrimColorIndex = idx)) }
        )
    }
}

@Composable
fun WizardCustomizationStudioDialog(
    wizard: WizardSave,
    initialTab: CustomizerStudioTab = CustomizerStudioTab.STYLE,
    isBusy: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (
        wizardName: String,
        appearance: WizardAppearance,
        cosmeticHatId: String,
        cosmeticRobeId: String,
        cosmeticWandId: String,
        petNames: Map<String, String>
    ) -> Unit
) {
    var activeTab by remember(wizard.id, initialTab) { mutableStateOf(initialTab) }
    var draftName by remember(wizard.id) { mutableStateOf(wizard.wizardName) }
    var draftAppearance by remember(wizard.id) { mutableStateOf(wizard.appearance) }
    var draftCosmeticHatId by remember(wizard.id) { mutableStateOf(wizard.cosmeticHatId) }
    var draftCosmeticRobeId by remember(wizard.id) { mutableStateOf(wizard.cosmeticRobeId) }
    var draftCosmeticWandId by remember(wizard.id) { mutableStateOf(wizard.cosmeticWandId) }
    var draftPetNames by remember(wizard.id) { mutableStateOf(wizard.petNames) }

    val trimmedName = draftName.trim()
    val nameValid = trimmedName.length in 2..24

    val activePetId = wizard.equippedPetId.ifBlank { "pet_imp" }
    val activePetGear = remember(activePetId) { SpellCatalog.getGear(activePetId) }
    val activePetDraftName = draftPetNames[activePetId].orEmpty()

    val visualHatId = draftCosmeticHatId.ifBlank { wizard.equippedHatId }.ifBlank { "hat_apprentice" }
    val visualRobeId = draftCosmeticRobeId.ifBlank { wizard.equippedRobeId }.ifBlank { "robe_apprentice" }
    val visualWandId = draftCosmeticWandId.ifBlank { wizard.equippedWandId }.ifBlank { "wand_ember" }

    val ownedGearSet = remember(
        wizard.ownedGearIds,
        wizard.equippedHatId,
        wizard.equippedRobeId,
        wizard.equippedWandId,
        wizard.equippedPetId
    ) {
        (wizard.ownedGearIds + listOf(
            wizard.equippedHatId,
            wizard.equippedRobeId,
            wizard.equippedWandId,
            wizard.equippedPetId,
            "hat_apprentice",
            "robe_apprentice",
            "wand_ember",
            "pet_imp"
        )).toSet()
    }

    val discoveredIds = remember(wizard.effectiveDiscoveredGearIds) { wizard.effectiveDiscoveredGearIds }
    val discoveredHats = remember(discoveredIds) {
        discoveredIds.map { SpellCatalog.getGear(it) }.filter { it.slot == GearSlot.HAT }.distinctBy { it.id }
    }
    val discoveredRobes = remember(discoveredIds) {
        discoveredIds.map { SpellCatalog.getGear(it) }.filter { it.slot == GearSlot.ROBE }.distinctBy { it.id }
    }
    val discoveredWands = remember(discoveredIds) {
        discoveredIds.map { SpellCatalog.getGear(it) }.filter { it.slot == GearSlot.WAND }.distinctBy { it.id }
    }
    val discoveredPets = remember(discoveredIds) {
        discoveredIds.map { SpellCatalog.getGear(it) }.filter { it.slot == GearSlot.PET }.distinctBy { it.id }
    }

    ArcaneLandscapeDialog(
        title = "Wizard Studio — ${wizard.wizardName}",
        onDismissRequest = onDismiss,
        widthFraction = 0.94f,
        maxWidth = 880.dp,
        heightFraction = 0.90f,
        headerAction = {
            ArcaneStatusPill(
                text = "Lvl ${wizard.level} ${wizard.magicSchool.displayName}",
                color = wizard.magicSchool.accentColor
            )
        },
        footer = {
            TextButton(
                onClick = onDismiss,
                enabled = !isBusy,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("cancel_customization_button")
            ) { Text("Cancel") }
            Button(
                onClick = {
                    onSave(
                        trimmedName,
                        draftAppearance,
                        draftCosmeticHatId,
                        draftCosmeticRobeId,
                        draftCosmeticWandId,
                        draftPetNames
                    )
                },
                enabled = nameValid && !isBusy,
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("save_customization_button")
            ) { Text("Save Changes") }
        }
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(0.40f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WizardPreview3DCard(
                    school = wizard.magicSchool,
                    appearance = draftAppearance,
                    hatId = visualHatId,
                    robeId = visualRobeId,
                    wandId = visualWandId,
                    petId = activePetId,
                    badgeText = "${trimmedName.ifBlank { wizard.wizardName }} • Pet: ${activePetDraftName.trim().ifBlank { activePetGear.name }}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, wizard.magicSchool.accentColor.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Shown Look: ${SpellCatalog.getGear(visualHatId).name} • ${SpellCatalog.getGear(visualRobeId).name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Wand: ${SpellCatalog.getGear(visualWandId).name} • Companion: ${activePetDraftName.trim().ifBlank { activePetGear.name }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ManaCyan,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(0.60f)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ArcanePillTabs(
                    tabs = CustomizerStudioTab.entries.map { it.label },
                    selectedIndex = activeTab.ordinal,
                    onSelect = { activeTab = CustomizerStudioTab.entries[it] },
                    testTagPrefix = "studio_tab"
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (activeTab) {
                        CustomizerStudioTab.STYLE -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = draftName,
                                    onValueChange = { if (it.length <= 24) draftName = it },
                                    label = { Text("Wizard Name (2–24 chars)") },
                                    singleLine = true,
                                    isError = !nameValid,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("studio_wizard_name_input")
                                )
                                OutlinedButton(
                                    onClick = {
                                        draftName = WizardNameGenerator.randomWizardName(
                                            isFemale = draftAppearance.isFemale,
                                            excluding = draftName
                                        )
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("studio_random_wizard_name_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Casino,
                                        contentDescription = "Generate Random Wizard Name",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Random")
                                }
                            }
                            if (!nameValid) {
                                Text(
                                    text = "Wizard name must be 2 to 24 characters.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }

                            WizardCustomizerPanel(
                                school = wizard.magicSchool,
                                appearance = draftAppearance,
                                onAppearanceChange = { draftAppearance = it },
                                showPreviewCard = false
                            )
                        }

                        CustomizerStudioTab.GEAR_DYE -> {
                            Text(
                                text = "Choose any Hat, Robe, or Wand look you have ever obtained—even items you later sold—while keeping your equipped gear stats.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            GearStitchSelectorSection(
                                title = "Hat Appearance",
                                equippedGearId = wizard.equippedHatId,
                                selectedCosmeticId = draftCosmeticHatId,
                                discoveredItems = discoveredHats,
                                ownedGearSet = ownedGearSet,
                                tagPrefix = "stitch_hat",
                                accentColor = wizard.magicSchool.accentColor,
                                onSelect = { draftCosmeticHatId = it }
                            )
                            DyeSwatchSelectorRow(
                                title = "Hat Dye",
                                selectedIndex = draftAppearance.hatColorIndex,
                                tagPrefix = "hat_dye",
                                onSelect = { draftAppearance = draftAppearance.copy(hatColorIndex = it) }
                            )

                            GearStitchSelectorSection(
                                title = "Robe Appearance",
                                equippedGearId = wizard.equippedRobeId,
                                selectedCosmeticId = draftCosmeticRobeId,
                                discoveredItems = discoveredRobes,
                                ownedGearSet = ownedGearSet,
                                tagPrefix = "stitch_robe",
                                accentColor = wizard.magicSchool.accentColor,
                                onSelect = { draftCosmeticRobeId = it }
                            )
                            DyeSwatchSelectorRow(
                                title = "Robe Dye",
                                selectedIndex = draftAppearance.robeColorIndex,
                                tagPrefix = "robe_dye",
                                onSelect = { draftAppearance = draftAppearance.copy(robeColorIndex = it) }
                            )

                            GearStitchSelectorSection(
                                title = "Wand Appearance",
                                equippedGearId = wizard.equippedWandId,
                                selectedCosmeticId = draftCosmeticWandId,
                                discoveredItems = discoveredWands,
                                ownedGearSet = ownedGearSet,
                                tagPrefix = "stitch_wand",
                                accentColor = wizard.magicSchool.accentColor,
                                onSelect = { draftCosmeticWandId = it }
                            )
                            DyeSwatchSelectorRow(
                                title = "Wand Dye",
                                selectedIndex = draftAppearance.wandColorIndex,
                                tagPrefix = "wand_dye",
                                onSelect = { draftAppearance = draftAppearance.copy(wandColorIndex = it) }
                            )
                        }

                        CustomizerStudioTab.PET -> {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                border = BorderStroke(1.dp, activePetGear.school.accentColor.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Active Companion: ${activePetGear.name}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = activePetGear.school.accentColor
                                    )
                                    Text(
                                        text = "Affinity: ${wizard.petAffinityFor(activePetId)}/${SpellCatalog.MAX_PET_AFFINITY} • ${activePetGear.description}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = activePetDraftName,
                                    onValueChange = { next ->
                                        if (next.length <= 20) {
                                            draftPetNames = if (next.isEmpty()) {
                                                draftPetNames - activePetId
                                            } else {
                                                draftPetNames + (activePetId to next)
                                            }
                                        }
                                    },
                                    label = { Text("Pet Name (blank = ${activePetGear.name})") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("studio_pet_name_input")
                                )
                                OutlinedButton(
                                    onClick = {
                                        val generated = WizardNameGenerator.randomPetName(
                                            excluding = activePetDraftName.ifBlank { activePetGear.name }
                                        )
                                        draftPetNames = draftPetNames + (activePetId to generated)
                                    },
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("studio_random_pet_name_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Casino,
                                        contentDescription = "Generate Random Pet Name",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("Random")
                                }
                            }

                            if (activePetDraftName.isNotBlank()) {
                                TextButton(
                                    onClick = { draftPetNames = draftPetNames - activePetId },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .testTag("reset_pet_name_button")
                                ) {
                                    Text("Reset Pet Name to ${activePetGear.name}")
                                }
                            }

                            DyeSwatchSelectorRow(
                                title = "Pet Color Dye",
                                selectedIndex = draftAppearance.petColorIndex,
                                tagPrefix = "pet_dye",
                                onSelect = { draftAppearance = draftAppearance.copy(petColorIndex = it) }
                            )

                            val otherPets = discoveredPets.filter { it.id != activePetId }
                            if (otherPets.isNotEmpty()) {
                                Text(
                                    text = "Other Obtained Pets (${otherPets.size})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AstralGold
                                )
                                otherPets.forEach { pet ->
                                    val petCustomName = draftPetNames[pet.id].orEmpty()
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = petCustomName,
                                            onValueChange = { next ->
                                                if (next.length <= 20) {
                                                    draftPetNames = if (next.isEmpty()) {
                                                        draftPetNames - pet.id
                                                    } else {
                                                        draftPetNames + (pet.id to next)
                                                    }
                                                }
                                            },
                                            label = { Text("${pet.name} Name") },
                                            singleLine = true,
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("other_pet_name_input_${pet.id}")
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                val generated = WizardNameGenerator.randomPetName(
                                                    excluding = petCustomName.ifBlank { pet.name }
                                                )
                                                draftPetNames = draftPetNames + (pet.id to generated)
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("other_pet_random_name_${pet.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Casino,
                                                contentDescription = "Random name for ${pet.name}",
                                                modifier = Modifier.size(16.dp)
                                            )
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
}

@Composable
private fun GearStitchSelectorSection(
    title: String,
    equippedGearId: String,
    selectedCosmeticId: String,
    discoveredItems: List<GearItem>,
    ownedGearSet: Set<String>,
    tagPrefix: String,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    val equippedGear = SpellCatalog.getGear(equippedGearId)
    val effectiveId = selectedCosmeticId.ifBlank { equippedGearId }
    val activeLabel = if (selectedCosmeticId.isBlank()) {
        "Match Equipped (${equippedGear.name})"
    } else {
        SpellCatalog.getGear(selectedCosmeticId).name
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$title:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = activeLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            item(key = "${tagPrefix}_match") {
                FilterChip(
                    selected = selectedCosmeticId.isBlank(),
                    onClick = { onSelect("") },
                    label = { Text("Equipped (${equippedGear.name})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = accentColor.copy(alpha = 0.24f),
                        selectedLabelColor = accentColor
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${tagPrefix}_match_equipped")
                )
            }
            items(discoveredItems, key = { "${tagPrefix}_${it.id}" }) { gear ->
                val isSelected = selectedCosmeticId == gear.id
                val soldTag = if (!ownedGearSet.contains(gear.id)) " (Sold)" else ""
                FilterChip(
                    selected = isSelected,
                    onClick = { onSelect(if (gear.id == equippedGearId) "" else gear.id) },
                    label = { Text("${gear.name}$soldTag") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = gear.school.primaryColor.copy(alpha = 0.28f),
                        selectedLabelColor = gear.school.accentColor
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("${tagPrefix}_${gear.id}")
                )
            }
        }
    }
}

@Composable
private fun DyeSwatchSelectorRow(
    title: String,
    selectedIndex: Int,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$title:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = WizardAppearanceCatalog.dyeColorLabel(selectedIndex),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            item(key = "${tagPrefix}_default") {
                val isDefaultSelected = selectedIndex !in WizardAppearanceCatalog.gearDyeColors.indices
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(-1) }
                        .testTag("${tagPrefix}_default"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(
                                width = if (isDefaultSelected) 2.5.dp else 1.dp,
                                color = if (isDefaultSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Block,
                            contentDescription = "Default original color",
                            tint = if (isDefaultSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            itemsIndexed(WizardAppearanceCatalog.gearDyeColors) { idx, swatch ->
                val isSelected = idx == selectedIndex
                val checkTint = if (swatch.composeColor.luminance() > 0.55f) Color.Black else Color.White
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(idx) }
                        .testTag("${tagPrefix}_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatch.composeColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected ${swatch.label}",
                                tint = checkTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwatchSelectorRow(
    title: String,
    selectedLabel: String,
    swatches: List<AppearanceSwatch>,
    selectedIndex: Int,
    tagPrefix: String,
    onSelect: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "$title:",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = selectedLabel,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            contentPadding = PaddingValues(vertical = 2.dp)
        ) {
            itemsIndexed(swatches) { idx, swatch ->
                val isSelected = idx == selectedIndex
                val checkTint = if (swatch.composeColor.luminance() > 0.55f) Color.Black else Color.White
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onSelect(idx) }
                        .testTag("${tagPrefix}_$idx"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(swatch.composeColor)
                            .border(
                                width = if (isSelected) 2.5.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isSelected) {
                            Icon(
                                imageVector = Icons.Filled.Check,
                                contentDescription = "Selected ${swatch.label}",
                                tint = checkTint,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
