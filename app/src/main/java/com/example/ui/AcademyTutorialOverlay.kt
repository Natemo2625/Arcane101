package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.ArcaneAudioManager
import com.example.model.MagicSchool

private data class TutorialLesson(
    val title: String,
    val badge: String,
    val body: String,
    val tip: String,
    val icon: ImageVector,
    val accentColor: Color
)

@Composable
fun AcademyTutorialOverlay(
    wizardName: String,
    isOptional: Boolean,
    onComplete: () -> Unit,
    onDismissOptional: () -> Unit
) {
    var stepIndex by remember { mutableIntStateOf(0) }

    val lessons = remember(wizardName) {
        listOf(
            TutorialLesson(
                title = "Welcome to Starfall Academy, $wizardName",
                badge = "Step 1 of 6 • Movement & 3D Camera",
                body = "Use the MOVE thumbstick on the bottom-left to walk across Starfall Plaza and the Spiral realms. Use the LOOK thumbstick on the bottom-right (or drag anywhere across the 3D world) to look around smoothly.",
                tip = "Your 3D wizard, school robe, wand, and companion pet stay live right beside you.",
                icon = Icons.Filled.Explore,
                accentColor = Color(0xFF60A5FA)
            ),
            TutorialLesson(
                title = "Gather Wisps & Heal at the Fountain",
                badge = "Step 2 of 6 • Health & Mana",
                body = "Glowing red Health Wisps and blue Mana Wisps float throughout the plaza. Walk into them to recover vitality between fights, or visit the shimmering Starfall Fountain for a full restore.",
                tip = "Watch your green Health and cerulean Mana bars in the top-left HUD.",
                icon = Icons.Filled.Favorite,
                accentColor = Color(0xFFF472B6)
            ),
            TutorialLesson(
                title = "Train Spells & Collect Gear-Granted Cards",
                badge = "Step 3 of 6 • Professors, Bazaar & Deck",
                body = "Walk near Professors or open your Spellbook to train new spells as you level up. Bazaar and boss-drop Hats, Robes, Wands, Pets, and Mastery Pins can grant exclusive item cards directly in battle.",
                tip = "Add trained spells to your deck in the Spellbook and customize Treasure Cards in your sideboard.",
                icon = Icons.AutoMirrored.Filled.MenuBook,
                accentColor = Color(0xFFFBBF24)
            ),
            TutorialLesson(
                title = "Follow Ordered Quests & Astral Gates",
                badge = "Step 4 of 6 • Quests & Realm Portals",
                body = "Main Story Quests unlock one realm at a time in order—even if allies help you win a harder fight early, each main quest must be completed once unlocked. Walk through glowing Astral Gates to travel between realms.",
                tip = "Tap the tracked quest banner or open Quests inside your Spellbook to check your next objective.",
                icon = Icons.Filled.AutoFixHigh,
                accentColor = Color(0xFFA78BFA)
            ),
            TutorialLesson(
                title = "Master Duel Circles & Co-Op Turn Timers",
                badge = "Step 5 of 6 • Pips, Blades, Traps & Co-Op",
                body = "Each round grants a Pip (or a 2-point Power Pip for your school or Mastery Pin). Stack Blades and Traps before casting heavy hits! In 1–4 player battles, you have 30 seconds each round to pick a spell or Pass.",
                tip = "When friends join an open Duel Circle on their devices, extra enemies step in to match your party.",
                icon = Icons.Filled.Timer,
                accentColor = Color(0xFF34D399)
            ),
            TutorialLesson(
                title = "Ready to Duel the Astral Reach!",
                badge = "Step 6 of 6 • Graduation",
                body = if (isOptional) {
                    "You have already mastered the Academy basics. You can revisit this tutorial anytime from the HUD or replay it when creating a new wizard."
                } else {
                    "Completing this graduation unlocks free exploration and makes the tutorial optional for every future wizard slot on your account!"
                },
                tip = "Tap Complete Tutorial below to save your progress and begin your adventure.",
                icon = Icons.Filled.School,
                accentColor = Color(0xFFF59E0B)
            )
        )
    }

    val current = lessons[stepIndex]
    val isLast = stepIndex == lessons.lastIndex

    LaunchedEffect(stepIndex) {
        ArcaneAudioManager.playDialogueSpeech(
            school = MagicSchool.BALANCE,
            text = current.body,
            isMentor = true
        )
    }

    BackHandler(enabled = true) {
        when {
            stepIndex > 0 -> stepIndex -= 1
            isOptional -> onDismissOptional()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.42f))
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("tutorial_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
            ),
            border = BorderStroke(1.5.dp, current.accentColor.copy(alpha = 0.78f)),
            modifier = Modifier
                .widthIn(max = 580.dp)
                .fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(current.accentColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = current.icon,
                                contentDescription = current.title,
                                tint = current.accentColor,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = current.badge,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = current.accentColor
                            )
                            Text(
                                text = current.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (isOptional) {
                        TextButton(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(MagicSchool.BALANCE)
                                onDismissOptional()
                            },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("tutorial_skip_button")
                        ) {
                            Text("Skip")
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { (stepIndex + 1).toFloat() / lessons.size.toFloat() },
                    color = current.accentColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp))
                )

                Text(
                    text = current.body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = current.accentColor.copy(alpha = 0.13f),
                    border = BorderStroke(1.dp, current.accentColor.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AutoAwesome,
                            contentDescription = "Academy tip",
                            tint = current.accentColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = current.tip,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = {
                            if (stepIndex > 0) {
                                ArcaneAudioManager.playDialogueAdvance(MagicSchool.BALANCE)
                                stepIndex -= 1
                            }
                        },
                        enabled = stepIndex > 0,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("tutorial_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Previous step",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Back")
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(lessons.size) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(if (idx == stepIndex) 10.dp else 7.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (idx <= stepIndex) current.accentColor
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                                    )
                            )
                        }
                    }

                    if (!isLast) {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(MagicSchool.BALANCE)
                                stepIndex += 1
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = current.accentColor),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("tutorial_next_button")
                        ) {
                            Text("Next", color = Color.Black, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Next step",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        Button(
                            onClick = {
                                ArcaneAudioManager.playDialogueAdvance(MagicSchool.BALANCE)
                                onComplete()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = current.accentColor),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("tutorial_complete_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Complete tutorial",
                                tint = Color.Black,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Complete Tutorial",
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
