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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AikoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: AikoViewModel,
    onNavigateBack: () -> Unit,
    onLogout: () -> Unit
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val scrollState = rememberScrollState()

    // Form inputs
    var trainerName by remember { mutableStateOf("") }
    var companionName by remember { mutableStateOf("") }
    var selectedLanguage by remember { mutableStateOf("Auto-detect") }
    var toneValue by remember { mutableStateOf(0.5f) }
    var notificationsEnabled by remember { mutableStateOf(true) }

    var expandedLangDropdown by remember { mutableStateOf(false) }

    // Initialize states from persistent user profile
    LaunchedEffect(userProfile) {
        userProfile?.let {
            trainerName = it.name
            companionName = it.aikoName
            selectedLanguage = it.language
            toneValue = it.voiceTone
            notificationsEnabled = it.notificationsEnabled
        }
    }

    val languages = listOf("Auto-detect", "English Only", "Hinglish / Roman Urdu", "Hindi Only")

    NeonGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(36.dp))

            // BAR TITLE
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
                    text = "System Settings",
                    color = TextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TRAINER PROFILE SECTION CARD
            TitaniumGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = NeonCyan
            ) {
                Text(
                    text = "TRAINER PROFILE",
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                OutlinedTextField(
                    value = trainerName,
                    onValueChange = { trainerName = it },
                    label = { Text("Trainer Call Sign") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                        .testTag("settings_trainer_name")
                )

                OutlinedTextField(
                    value = companionName,
                    onValueChange = { companionName = it },
                    label = { Text("Companion Designation") },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = GlassBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_companion_name")
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // NEURAL VOICE & INTERFACES CARD
            TitaniumGlassCard(
                modifier = Modifier.fillMaxWidth(),
                glowColor = NeonViolet
            ) {
                Text(
                    text = "NEURAL RESPONSIVE INTERFACES",
                    color = NeonViolet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                // LANGUAGE MATRIX DROP DOWN
                Text("Responsive Synthesizer Language:", color = TextSecondary, fontSize = 12.sp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GlassBg)
                        .border(1.dp, GlassBorder, RoundedCornerShape(10.dp))
                        .clickable { expandedLangDropdown = true }
                        .padding(14.dp)
                        .testTag("language_selector")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = selectedLanguage, color = TextPrimary, fontSize = 14.sp)
                        Icon(Icons.Filled.ArrowDropDown, "Open", tint = TextSecondary)
                    }

                    DropdownMenu(
                        expanded = expandedLangDropdown,
                        onDismissRequest = { expandedLangDropdown = false },
                        modifier = Modifier
                            .background(TitaniumGray)
                            .border(1.dp, GlassBorder, RoundedCornerShape(8.dp))
                    ) {
                        languages.forEach { lang ->
                            DropdownMenuItem(
                                text = { Text(text = lang, color = TextPrimary) },
                                onClick = {
                                    selectedLanguage = lang
                                    expandedLangDropdown = false
                                },
                                modifier = Modifier.testTag("language_option_$lang")
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // PERSONALITY TONE SLIDER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Personality Slider Mode:", color = TextSecondary, fontSize = 12.sp)
                    Text(
                        text = if (toneValue < 0.35f) "Playful" else if (toneValue > 0.65f) "Professional" else "Balanced",
                        color = NeonCyan,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Slider(
                    value = toneValue,
                    onValueChange = { toneValue = it },
                    colors = SliderDefaults.colors(
                        thumbColor = NeonCyan,
                        activeTrackColor = NeonCyan,
                        inactiveTrackColor = GlassBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("personality_slider")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Playful (Default)", color = TextSecondary, fontSize = 10.sp)
                    Text("Professional", color = TextSecondary, fontSize = 10.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // NOTIFICATION PREFERENCE TOGGLE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Real-time telemetry reports", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        Text("Notify when tasks complete or streak resets.", color = TextSecondary, fontSize = 11.sp)
                    }

                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonCyan,
                            checkedTrackColor = NeonCyan.copy(alpha = 0.4f),
                            uncheckedThumbColor = TextSecondary,
                            uncheckedTrackColor = GlassBg
                        ),
                        modifier = Modifier.testTag("notifications_switch")
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // SAVE & COGNITIVE LOGOUT ACTIONS
            GlassButton(
                text = "Apply Neural Core Settings",
                onClick = {
                    viewModel.updateSettings(
                        name = trainerName,
                        aikoName = companionName,
                        language = selectedLanguage,
                        voiceTone = toneValue,
                        notificationsEnabled = notificationsEnabled
                    )
                    onNavigateBack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("save_settings_button")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    viewModel.logout()
                    onLogout()
                },
                colors = ButtonDefaults.buttonColors(containerColor = AccentRed.copy(alpha = 0.15f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, AccentRed, RoundedCornerShape(12.dp))
                    .testTag("settings_logout_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(Icons.Filled.Logout, "Logout", tint = TextPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Disconnect Trainer Session", color = TextPrimary, fontSize = 14.sp)
                }
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}
