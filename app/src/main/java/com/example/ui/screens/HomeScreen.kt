package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: AikoViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToTasks: () -> Unit
) {
    val user by viewModel.userProfile.collectAsState()
    val tasks by viewModel.tasks.collectAsState()
    
    val completedCount = tasks.count { it.status == "complete" }
    val pendingCount = tasks.count { it.status == "pending" }

    var quickInputText by remember { mutableStateOf("") }
    val scrollState = rememberScrollState()

    NeonGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(28.dp))

            // TOP NAVIGATION / APP BAR (Immersive UI)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Titanium glowing orb
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(NeonCyan, NeonViolet)
                                )
                            )
                            .padding(2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(ImmersiveBackground),
                            contentAlignment = Alignment.Center
                        ) {
                            // Pulsing core
                            val infiniteTransition = rememberInfiniteTransition(label = "pulse")
                            val pulseAlpha by infiniteTransition.animateFloat(
                                initialValue = 0.4f,
                                targetValue = 0.9f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_alpha"
                            )
                            Box(
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .background(NeonCyan.copy(alpha = pulseAlpha))
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "COMPANION",
                            color = TextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = user?.aikoName ?: "AIKO",
                            color = TextPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Lv. ${user?.level ?: 1}",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                        val stageName = viewModel.aikoRepository.getEvolutionStageName(user?.level ?: 1)
                        Text(
                            text = stageName,
                            color = TextSecondary,
                            fontSize = 10.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                            .clickable { viewModel.simulateTaskCompletionAndLevelUp() }
                            .testTag("simulate_xp_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "🔥 ${user?.streak ?: 1}",
                            color = AccentGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // GIANT VECTOR AIKO AVATAR CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                AikoAvatar(
                    mood = user?.mood ?: "happy",
                    level = user?.level ?: 1,
                    isListening = false,
                    isSpeaking = false,
                    selectedOutfit = user?.selectedOutfit ?: "none",
                    selectedAura = user?.selectedAura ?: "none",
                    currentFormId = user?.currentFormId ?: "Form 1",
                    modifier = Modifier.size(200.dp)
                )
            }

            // AIKO BADGES (Name, Stage, Mood)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = user?.aikoName ?: "Aiko",
                    color = TextPrimary,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                
                val stage = viewModel.aikoRepository.getEvolutionStageName(user?.level ?: 1)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonCyan.copy(alpha = 0.2f), NeonViolet.copy(alpha = 0.2f))
                            )
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = stage.uppercase(),
                        color = NeonCyan,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Mood subtext indicator
            val moodLabel = when (user?.mood) {
                "happy" -> "😊 Feeling blissful and eager to work!"
                "proud" -> "🏆 Super proud of completed tasks!"
                "sulky" -> "🥺 Quiet... wants more training sessions."
                "excited" -> "⚡ Energized! Ready for heavy research!"
                "tired" -> "💤 System power lower, steady state."
                "curious" -> "🧐 Exploring Workspace files..."
                else -> "😊 Companion stable."
            }
            Text(
                text = moodLabel,
                color = TextSecondary,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )

            // COMPANION STATS GRID (Level, XP progress, trust, streak, task counters)
            TitaniumGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = NeonCyan
            ) {
                // LEVEL AND XP ROW
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Level ${user?.level ?: 1}",
                        color = TextPrimary,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${user?.xp ?: 0} / ${user?.xpMax ?: 100} XP",
                        color = NeonCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                // Custom Neon progress bar
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White.copy(alpha = 0.08f))
                ) {
                    val progressFactor = (user?.xp?.toFloat() ?: 0f) / (user?.xpMax?.toFloat() ?: 100f)
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(progressFactor.coerceIn(0f, 1f))
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NeonCyan, NeonViolet)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stats row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    // Trust stat
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Favorite, "Affection", tint = Color.Red, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${user?.trust ?: 50}%", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = "Affection", color = TextSecondary, fontSize = 11.sp)
                    }

                    // Tasks stat
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.AddTask, "Completed Tasks", tint = AccentGreen, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "$completedCount", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = "Completed", color = TextSecondary, fontSize = 11.sp)
                    }

                    // Daily Streak stat
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocalFireDepartment, "Streak", tint = AccentGold, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(text = "${user?.streak ?: 1} Day", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Text(text = "Active Streak", color = TextSecondary, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // GOOGLE WORKSPACE CONNECTOR BANNER
            val googleActive by viewModel.isGoogleConnected.collectAsState()
            Card(
                onClick = onNavigateToTasks, // Go to task history/history log where workspace cards exist
                colors = CardDefaults.cardColors(
                    containerColor = if (googleActive) NeonCyan.copy(alpha = 0.04f) else Color.White.copy(alpha = 0.04f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        1.dp,
                        if (googleActive) NeonCyan.copy(alpha = 0.25f) else GlassBorder,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudQueue,
                            contentDescription = "Workspace",
                            tint = if (googleActive) NeonCyan else TextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = if (googleActive) "Google Workspace Connected" else "Link Workspace Capsule",
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (googleActive) "Gmail and Calendar syncing active." else "Authorize Aiko to summarize inbox & calendar.",
                                color = TextSecondary,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Go",
                        tint = TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // QUICK CHAT INPUT BAR
            TitaniumGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = NeonViolet
            ) {
                Text(
                    text = "QUICK COMPANION INPUT",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = quickInputText,
                        onValueChange = { quickInputText = it },
                        placeholder = { Text("Feed a task or chat in Hinglish...", fontSize = 13.sp, color = TextSecondary) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonCyan,
                            unfocusedBorderColor = GlassBorder,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("quick_chat_input"),
                        maxLines = 2
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    IconButton(
                        onClick = {
                            if (quickInputText.isNotBlank()) {
                                viewModel.sendMessage(quickInputText)
                                quickInputText = ""
                                onNavigateToChat()
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NeonCyan.copy(alpha = 0.25f), NeonViolet.copy(alpha = 0.25f))
                                )
                            )
                            .border(
                                1.dp,
                                Brush.horizontalGradient(listOf(NeonCyan, NeonViolet)),
                                CircleShape
                            )
                            .testTag("quick_chat_send")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Send,
                            contentDescription = "Send",
                            tint = TextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SUMMARY SHORTCUTS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Button(
                    onClick = onNavigateToChat,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassBg),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).padding(end = 6.dp)
                ) {
                    Icon(Icons.Filled.ChatBubbleOutline, contentDescription = "Chat", tint = NeonCyan)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Neural Chat", fontSize = 11.sp, color = TextPrimary)
                }

                Button(
                    onClick = onNavigateToTasks,
                    colors = ButtonDefaults.buttonColors(containerColor = GlassBg),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f).padding(start = 6.dp)
                ) {
                    Icon(Icons.Filled.ListAlt, contentDescription = "Tasks", tint = NeonViolet)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Task Logs", fontSize = 11.sp, color = TextPrimary)
                }
            }
            
            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
