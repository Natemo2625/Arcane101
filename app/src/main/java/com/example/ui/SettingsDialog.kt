package com.example.ui

import android.view.KeyEvent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Gamepad
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.audio.ArcaneAudioManager
import com.example.input.GameInputManager
import com.example.input.InputSource
import com.example.settings.GameSettings
import com.example.settings.GameSettingsManager
import com.example.settings.GraphicsPreset
import com.example.settings.TouchControlsMode
import com.example.ui.theme.AstralGold
import com.example.ui.theme.LifeEmerald
import com.example.ui.theme.ManaCyan
import kotlin.math.roundToInt

private enum class SettingsTab(val label: String) {
    AUDIO("Audio Levels"),
    GRAPHICS("Graphics"),
    CONTROLS("Keyboard & Controller")
}

@Composable
fun SettingsDialog(
    settings: GameSettings,
    onDismiss: () -> Unit
) {
    var activeTab by remember { mutableStateOf(SettingsTab.AUDIO) }
    val hasGamepad by GameInputManager.hasGamepadConnected.collectAsStateWithLifecycle()
    val hasKeyboard by GameInputManager.hasKeyboardConnected.collectAsStateWithLifecycle()
    val activeInputSource by GameInputManager.activeInputSource.collectAsStateWithLifecycle()

    val presetBadge = settings.activePreset?.label ?: "Custom"

    ArcaneLandscapeDialog(
        title = "Settings",
        onDismissRequest = onDismiss,
        widthFraction = 0.92f,
        maxWidth = 840.dp,
        heightFraction = 0.88f,
        modifier = Modifier.onPreviewKeyEvent { ev ->
            if (ev.type == KeyEventType.KeyDown && ev.nativeKeyEvent.repeatCount == 0) {
                when (ev.nativeKeyEvent.keyCode) {
                    KeyEvent.KEYCODE_ESCAPE,
                    KeyEvent.KEYCODE_BUTTON_START,
                    KeyEvent.KEYCODE_BUTTON_B -> {
                        onDismiss()
                        true
                    }
                    else -> false
                }
            } else {
                false
            }
        },
        headerAction = {
            ArcaneStatusPill(
                text = if (settings.masterMuted) "Muted" else "Graphics: $presetBadge",
                color = if (settings.masterMuted) MaterialTheme.colorScheme.error else ManaCyan
            )
        },
        footer = {
            OutlinedButton(
                onClick = { GameSettingsManager.resetDefaults() },
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("settings_reset_defaults_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.RestartAlt,
                    contentDescription = "Reset Settings to Defaults",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Reset Defaults")
            }
            Button(
                onClick = onDismiss,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("settings_done_button")
            ) {
                Text("Done")
            }
        }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            ArcanePillTabs(
                tabs = SettingsTab.entries.map { it.label },
                selectedIndex = activeTab.ordinal,
                onSelect = { activeTab = SettingsTab.entries[it] },
                testTagPrefix = "settings_tab"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                when (activeTab) {
                    SettingsTab.AUDIO -> {
                        SettingsSwitchRow(
                            title = "Mute All Audio",
                            subtitle = "Silences music, spell effects, and character dialogue without losing slider levels.",
                            checked = settings.masterMuted,
                            onCheckedChange = { GameSettingsManager.setMasterMuted(it) },
                            icon = if (settings.masterMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                            testTag = "settings_master_mute_switch"
                        )

                        AudioVolumeCard(
                            title = "Master Volume",
                            subtitle = "Overall output gain across all channels",
                            icon = Icons.Filled.Tune,
                            value = settings.masterVolume,
                            enabled = !settings.masterMuted,
                            sliderTag = "settings_master_volume_slider",
                            onValueChange = { GameSettingsManager.setMasterVolume(it) }
                        )

                        AudioVolumeCard(
                            title = "Music Volume",
                            subtitle = "Zone themes, Castle ambiance, and duel orchestration",
                            icon = Icons.Filled.MusicNote,
                            value = settings.musicVolume,
                            enabled = !settings.masterMuted,
                            sliderTag = "settings_music_volume_slider",
                            onValueChange = { GameSettingsManager.setMusicVolume(it) }
                        )

                        AudioVolumeCard(
                            title = "Spell & Combat SFX",
                            subtitle = "Spell projectiles, school impacts, fizzles, and hit chimes",
                            icon = Icons.Filled.GraphicEq,
                            value = settings.spellSfxVolume,
                            enabled = !settings.masterMuted,
                            sliderTag = "settings_sfx_volume_slider",
                            onValueChange = { GameSettingsManager.setSpellSfxVolume(it) },
                            previewActionLabel = "Test SFX",
                            previewButtonTag = "settings_test_sfx_button",
                            onPreview = { ArcaneAudioManager.playSampleSfx() }
                        )

                        AudioVolumeCard(
                            title = "Dialogue & UI Voices",
                            subtitle = "NPC speech cadence and tutorial voice cues",
                            icon = Icons.Filled.RecordVoiceOver,
                            value = settings.dialogueVolume,
                            enabled = !settings.masterMuted,
                            sliderTag = "settings_dialogue_volume_slider",
                            onValueChange = { GameSettingsManager.setDialogueVolume(it) },
                            previewActionLabel = "Test Voice",
                            previewButtonTag = "settings_test_dialogue_button",
                            onPreview = { ArcaneAudioManager.playSampleDialogue() }
                        )
                    }

                    SettingsTab.GRAPHICS -> {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                            border = BorderStroke(1.dp, ManaCyan.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Graphics Quality Preset",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    ArcaneStatusPill(
                                        text = settings.activePreset?.label ?: "Custom",
                                        color = AstralGold
                                    )
                                }
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(GraphicsPreset.entries, key = { it.name }) { preset ->
                                        val selected = settings.activePreset == preset
                                        FilterChip(
                                            selected = selected,
                                            onClick = { GameSettingsManager.applyGraphicsPreset(preset) },
                                            label = { Text(preset.label) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                                                selectedLabelColor = MaterialTheme.colorScheme.primary
                                            ),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("graphics_preset_${preset.name.lowercase()}")
                                        )
                                    }
                                }
                                Text(
                                    text = settings.activePreset?.description
                                        ?: "Custom mix of shader lighting, shadows, scenery density, and frame cap.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        SegmentedChoiceCard(
                            title = "Shader & Sky Detail",
                            subtitle = "Controls procedural material detail, stars, and drifting volumetric clouds",
                            options = listOf(0 to "Fast", 1 to "Balanced", 2 to "Full PBR"),
                            selectedValue = settings.shaderQuality,
                            tagPrefix = "shader_quality",
                            onSelect = { GameSettingsManager.setShaderQuality(it) }
                        )

                        SettingsSwitchRow(
                            title = "Ground Contact Shadows",
                            subtitle = "Renders soft shadow discs beneath wizards, pets, enemies, and scenery",
                            checked = settings.shadowsEnabled,
                            onCheckedChange = { GameSettingsManager.setShadowsEnabled(it) },
                            icon = Icons.Filled.Tune,
                            testTag = "settings_shadows_switch"
                        )

                        SegmentedChoiceCard(
                            title = "Horizon & Scenery Detail",
                            subtitle = "Controls distant Spiral mountain rings, floating islands, lanterns, and prop clusters",
                            options = listOf(0 to "Minimal", 1 to "Standard", 2 to "Full"),
                            selectedValue = settings.horizonDetail,
                            tagPrefix = "horizon_detail",
                            onSelect = { GameSettingsManager.setHorizonDetail(it) }
                        )

                        SegmentedChoiceCard(
                            title = "Target Frame Rate",
                            subtitle = "Lower frame caps reduce heat and battery drain on mobile devices",
                            options = listOf(30 to "30 FPS", 45 to "45 FPS", 60 to "60 FPS"),
                            selectedValue = settings.targetFps,
                            tagPrefix = "target_fps",
                            onSelect = { GameSettingsManager.setTargetFps(it) }
                        )
                    }

                    SettingsTab.CONTROLS -> {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)),
                            border = BorderStroke(1.dp, LifeEmerald.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Input Devices",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = GameInputManager.inputProfileSummary(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    ArcaneStatusPill(
                                        text = when (activeInputSource) {
                                            InputSource.GAMEPAD -> "Active: Controller"
                                            InputSource.KEYBOARD_MOUSE -> "Active: Key+Mouse"
                                            InputSource.TOUCH -> "Active: Touch"
                                        },
                                        color = ManaCyan
                                    )
                                    if (hasGamepad) {
                                        ArcaneStatusPill(text = "Gamepad", color = LifeEmerald)
                                    }
                                    if (hasKeyboard) {
                                        ArcaneStatusPill(text = "Keyboard", color = AstralGold)
                                    }
                                }
                            }
                        }

                        AudioVolumeCard(
                            title = "Camera Orbit Sensitivity",
                            subtitle = "Applies to mouse drag, mouse wheel, right thumbstick, and Q/E rotation",
                            icon = Icons.Filled.Gamepad,
                            value = (settings.cameraSensitivity - 0.4f) / 1.6f,
                            valueLabel = "${(settings.cameraSensitivity * 100f).roundToInt()}%",
                            enabled = true,
                            sliderTag = "settings_camera_sensitivity_slider",
                            onValueChange = { norm ->
                                GameSettingsManager.setCameraSensitivity(0.4f + norm * 1.6f)
                            }
                        )

                        SettingsSwitchRow(
                            title = "Invert Camera Vertical Look",
                            subtitle = "Flips vertical drag, mouse wheel, and controller right-stick pitch",
                            checked = settings.invertCameraY,
                            onCheckedChange = { GameSettingsManager.setInvertCameraY(it) },
                            icon = Icons.Filled.Tune,
                            testTag = "settings_invert_y_switch"
                        )

                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "On-Screen Virtual Joysticks",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(TouchControlsMode.entries, key = { it.name }) { mode ->
                                        FilterChip(
                                            selected = settings.touchControlsMode == mode,
                                            onClick = { GameSettingsManager.setTouchControlsMode(mode) },
                                            label = {
                                                Text(
                                                    when (mode) {
                                                        TouchControlsMode.AUTO -> "Auto"
                                                        TouchControlsMode.ALWAYS -> "Always Show"
                                                        TouchControlsMode.HIDE -> "Always Hide"
                                                    }
                                                )
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("touch_mode_${mode.name.lowercase()}")
                                        )
                                    }
                                }
                                Text(
                                    text = settings.touchControlsMode.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ControlsReferenceCard(
                                title = "Keyboard & Mouse",
                                icon = Icons.Filled.Keyboard,
                                lines = listOf(
                                    "WASD / Arrows: Move",
                                    "Mouse Drag / Q & E: Rotate Camera",
                                    "Mouse Wheel: Adjust Camera Pitch",
                                    "F or Enter: Interact / Portal / Talk",
                                    "M: Astral Gate • B: Spellbook • H: Social • R: Quick Duel",
                                    "Duel 1–7 / Left-Right: Select Card • Tab: Cycle Target",
                                    "Duel Space/Enter: Cast • P: Pass • T: Draw TC • Backspace: Cancel",
                                    "Esc: Open / Close Settings"
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            ControlsReferenceCard(
                                title = "Controller (Gamepad)",
                                icon = Icons.Filled.Gamepad,
                                lines = listOf(
                                    "Left Stick / D-Pad: Move",
                                    "Right Stick: Camera Orbit & Pitch",
                                    "A Button: Interact (World) / Cast Spell (Duel)",
                                    "X Button: Quick Duel (World) / Draw TC (Duel)",
                                    "Y Button: Spellbook (World) / Pass Turn (Duel)",
                                    "B Button: Cancel Spell / Deselect / Close Settings",
                                    "L1 / R1: Cycle Hand Card • L2 / R2: Cycle Target",
                                    "Start: Open / Close Settings • Select: Astral Gate"
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.testTag(testTag)
            )
        }
    }
}

@Composable
private fun AudioVolumeCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    value: Float,
    enabled: Boolean,
    sliderTag: String,
    onValueChange: (Float) -> Unit,
    valueLabel: String = "${(value * 100f).roundToInt()}%",
    previewActionLabel: String? = null,
    previewButtonTag: String? = null,
    onPreview: (() -> Unit)? = null
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (previewActionLabel != null && onPreview != null && previewButtonTag != null) {
                        OutlinedButton(
                            onClick = onPreview,
                            enabled = enabled,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(previewButtonTag)
                        ) {
                            Text(previewActionLabel, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    ArcaneStatusPill(
                        text = valueLabel,
                        color = if (enabled) AstralGold else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Slider(
                value = value.coerceIn(0f, 1f),
                onValueChange = onValueChange,
                enabled = enabled,
                colors = SliderDefaults.colors(
                    thumbColor = MaterialTheme.colorScheme.primary,
                    activeTrackColor = MaterialTheme.colorScheme.primary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(sliderTag)
            )
        }
    }
}

@Composable
private fun <T> SegmentedChoiceCard(
    title: String,
    subtitle: String,
    options: List<Pair<T, String>>,
    selectedValue: T,
    tagPrefix: String,
    onSelect: (T) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                options.forEach { (value, label) ->
                    val selected = value == selectedValue
                    FilterChip(
                        selected = selected,
                        onClick = { onSelect(value) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                            selectedLabelColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("${tagPrefix}_$value")
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlsReferenceCard(
    title: String,
    icon: ImageVector,
    lines: List<String>,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.48f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = ManaCyan,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = ManaCyan
                )
            }
            lines.forEach { line ->
                Text(
                    text = "• $line",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
