package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AikoViewModel

data class EvolutionStage(
    val levelMin: Int,
    val stageName: String,
    val description: String,
    val unlockedAbilities: List<String>,
    val unlockedVoice: String,
    val representationMood: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EvolutionGalleryScreen(
    viewModel: AikoViewModel,
    onNavigateBack: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val scrollState = rememberScrollState()

    val currentLevel = userProfile?.level ?: 1

    val stages = listOf(
        EvolutionStage(
            levelMin = 1,
            stageName = "Hatchling",
            description = "AIKO's infant neural core. Possesses high-frequency playful sound waves. Requires constant feeding of simple training tasks to stabilize orbits.",
            unlockedAbilities = listOf("Basic Chat Conversation", "Simple Tasks Tracker"),
            unlockedVoice = "Kore (Cheery & High)",
            representationMood = "happy"
        ),
        EvolutionStage(
            levelMin = 2,
            stageName = "Apprentice",
            description = "Dual gyroscope brackets activate. AIKO develops the ability to link Workspace elements and analyze standard daily calendar agendas.",
            unlockedAbilities = listOf("Google Calendar Alignment", "Daily Agendas Sync"),
            unlockedVoice = "Puck (Witty & Mid)",
            representationMood = "curious"
        ),
        EvolutionStage(
            levelMin = 3,
            stageName = "Specialist",
            description = "Triple orbital arrays stabilize. AIKO activates real-time global web search filters and analytical inbox summaries, classifying mail priorities.",
            unlockedAbilities = listOf("Neural Gmail Summaries", "Grounded Web Research"),
            unlockedVoice = "Fenrir (Calm & Grounded)",
            representationMood = "excited"
        ),
        EvolutionStage(
            levelMin = 5,
            stageName = "Master",
            description = "Quad dynamic halos activate. AIKO synthesizes pixel and digital frame representations on demand, integrating visual matrices.",
            unlockedAbilities = listOf("Visual Image Synthesis", "Multi-turn Tasks Plan"),
            unlockedVoice = "Kore (Cheery) & Puck (Witty)",
            representationMood = "proud"
        ),
        EvolutionStage(
            levelMin = 7,
            stageName = "Legendary",
            description = "The ultimate synthesis state. AIKO displays absolute neural fluidity, unlocking all customizable accents, and golden vector glows.",
            unlockedAbilities = listOf("Full Sensor Voice Mode", "Infinite Customizable Accents"),
            unlockedVoice = "All pre-built Voice models",
            representationMood = "excited"
        )
    )

    var selectedStageIndex by remember { mutableStateOf(0) }

    // Initialize selected index to the user's current stage
    LaunchedEffect(currentLevel) {
        val currentStageIndex = stages.indexOfLast { currentLevel >= it.levelMin }.coerceAtLeast(0)
        selectedStageIndex = currentStageIndex
    }

    val selectedStage = stages[selectedStageIndex]
    val isActiveStage = currentLevel >= selectedStage.levelMin && 
            (selectedStageIndex == stages.lastIndex || currentLevel < stages[selectedStageIndex + 1].levelMin)

    val isUnlocked = currentLevel >= selectedStage.levelMin

    NeonGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // TOP NAVIGATION
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GlassBg)
                ) {
                    Icon(Icons.Filled.ArrowBack, "Back", tint = TextPrimary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Evolution Matrix",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // HORIZONTAL STAGE CAROUSEL SELECTOR
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                stages.forEachIndexed { idx, stage ->
                    val isStageUnlocked = currentLevel >= stage.levelMin
                    val isSelected = selectedStageIndex == idx

                    val borderGrad = if (isSelected) {
                        Brush.horizontalGradient(listOf(NeonCyan, NeonViolet))
                    } else {
                        Brush.linearGradient(listOf(GlassBorder, GlassBorder))
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                if (isSelected) NeonCyan.copy(alpha = 0.12f) 
                                else if (isStageUnlocked) GlassBg 
                                else Color.Black.copy(alpha = 0.25f)
                            )
                            .border(1.dp, borderGrad, RoundedCornerShape(10.dp))
                            .clickable { selectedStageIndex = idx }
                            .padding(vertical = 12.dp)
                            .testTag("stage_tab_$idx"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (isStageUnlocked) Icons.Filled.MilitaryTech else Icons.Filled.Lock,
                                contentDescription = "Stage",
                                tint = if (isSelected) NeonCyan else if (isStageUnlocked) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Lvl ${stage.levelMin}",
                                color = if (isSelected) NeonCyan else if (isStageUnlocked) TextPrimary else TextSecondary.copy(alpha = 0.4f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // VISUAL HOVER AVATAR FOR THE SELECTED STAGE
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                contentAlignment = Alignment.Center
            ) {
                AikoAvatar(
                    mood = selectedStage.representationMood,
                    level = selectedStage.levelMin,
                    isListening = false,
                    isSpeaking = false,
                    modifier = Modifier.size(160.dp)
                )

                if (!isUnlocked) {
                    // Dark lock cover
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.6f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Filled.Lock, "Locked", tint = AccentRed, modifier = Modifier.size(28.dp))
                            Text(
                                text = "REQUIRES LVL ${selectedStage.levelMin}",
                                color = AccentRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STAGE METRIC SHIELDS
            TitaniumGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = if (isUnlocked) NeonCyan else Color.Transparent
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = selectedStage.stageName.uppercase(),
                        color = if (isUnlocked) TextPrimary else TextSecondary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp
                    )

                    if (isActiveStage) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(AccentGreen.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "ACTIVE STAGE",
                                color = AccentGreen,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else if (isUnlocked) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(NeonViolet.copy(alpha = 0.2f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "UNLOCKED",
                                color = NeonViolet,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.1f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "LOCKED",
                                color = TextSecondary,
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = selectedStage.description,
                    color = TextSecondary,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                HorizontalDivider(color = GlassBorder)

                Spacer(modifier = Modifier.height(12.dp))

                // UNLOCKED ABILITIES LIST
                Text(
                    text = "UNLOCKED ABILITIES:",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                selectedStage.unlockedAbilities.forEach { ability ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = "Ability",
                            tint = if (isUnlocked) AccentGreen else TextSecondary.copy(alpha = 0.5f),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = ability,
                            color = if (isUnlocked) TextPrimary else TextSecondary,
                            fontSize = 13.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // UNLOCKED VOICE MODEL
                Text(
                    text = "UNLOCKED NEURAL VOICE:",
                    color = NeonViolet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                Text(
                    text = if (isUnlocked) selectedStage.unlockedVoice else "Locked in high-tier database.",
                    color = if (isUnlocked) TextPrimary else TextSecondary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
