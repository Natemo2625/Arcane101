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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.model.AppearanceSwatch
import com.example.model.MagicSchool
import com.example.model.WizardAppearance
import com.example.model.WizardAppearanceCatalog
import com.example.world3d.SpiralWorldRenderer
import com.example.world3d.WorldGameState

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
                            .heightIn(min = 42.dp)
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
                            .heightIn(min = 42.dp)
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
