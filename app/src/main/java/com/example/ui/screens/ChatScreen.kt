package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.ChatMessageEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AikoViewModel
import kotlinx.coroutines.launch

// Helper to decode base64 strings into Bitmaps
fun decodeBase64ToBitmap(base64Str: String): Bitmap? {
    return try {
        val decodedBytes = Base64.decode(base64Str, Base64.DEFAULT)
        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: AikoViewModel,
    onNavigateBack: () -> Unit
) {
    val messages by viewModel.chatMessages.collectAsState()
    val isSending by viewModel.isSending.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val isVoiceActive by viewModel.isVoiceActive.collectAsState()
    val voiceWaveform by viewModel.voiceWaveform.collectAsState()

    var textInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // Automatically scroll to the bottom of the list when new messages arrive
    LaunchedEffect(messages.size, isSending) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    NeonGlowBackground {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // CHAT NAVIGATION TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp, bottom = 12.dp, start = 16.dp, end = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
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
                    Column {
                        Text(
                            text = "${userProfile?.aikoName ?: "Aiko"} Core",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Status: ${if (isSending) "Thinking..." else "Listening..."}",
                            color = if (isSending) NeonViolet else AccentGreen,
                            fontSize = 11.sp
                        )
                    }
                }

                Row {
                    // Mute/Voice Mode button
                    IconButton(
                        onClick = { viewModel.toggleVoiceMode(true) },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GlassBg)
                            .testTag("voice_mode_toggle")
                    ) {
                        Icon(Icons.Filled.Mic, "Voice Mode", tint = NeonCyan)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    // Clear logs button
                    IconButton(
                        onClick = { viewModel.clearChat() },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GlassBg)
                    ) {
                        Icon(Icons.Filled.DeleteOutline, "Clear Chat", tint = AccentRed)
                    }
                }
            }

            // CHAT LOGS LIST
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { message ->
                    ChatBubble(message)
                }

                if (isSending) {
                    item {
                        ThinkingIndicator(userProfile?.aikoName ?: "Aiko")
                    }
                }
            }

            // CONSOLE INPUT BAR
            Surface(
                color = Color.Transparent,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
            ) {
                TitaniumGlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    glowColor = NeonViolet
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text("Ask to read emails, schedule calendar, or search web...", fontSize = 13.sp, color = TextSecondary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            maxLines = 4,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("chat_screen_input")
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        IconButton(
                            onClick = {
                                if (textInput.isNotBlank()) {
                                    viewModel.sendMessage(textInput)
                                    textInput = ""
                                    focusManager.clearFocus()
                                }
                            },
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(NeonCyan.copy(alpha = 0.25f), NeonViolet.copy(alpha = 0.25f))
                                    )
                                )
                                .border(1.dp, Brush.horizontalGradient(listOf(NeonCyan, NeonViolet)), CircleShape)
                                .testTag("chat_screen_send")
                        ) {
                            Icon(Icons.Filled.Send, "Send", tint = TextPrimary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // FULL SCREEN VOICE MODE OVERLAY
        AnimatedVisibility(
            visible = isVoiceActive,
            enter = fadeIn() + slideInVertically(initialOffsetY = { it }),
            exit = fadeOut() + slideOutVertically(targetOffsetY = { it })
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(TitaniumDark.copy(alpha = 0.95f))
                    .clickable(enabled = false) {}, // Intercept clicks
                contentAlignment = Alignment.Center
            ) {
                // Glow circles
                Box(
                    modifier = Modifier
                        .size(300.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(NeonCyan.copy(alpha = 0.15f), Color.Transparent)
                            )
                        )
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(24.dp)
                ) {
                    Text(
                        text = "LIVE SENSOR VOICE MATRIX",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Floating speaking core
                    AikoAvatar(
                        mood = userProfile?.mood ?: "excited",
                        level = userProfile?.level ?: 1,
                        isListening = !isSending,
                        isSpeaking = isSending,
                        selectedOutfit = userProfile?.selectedOutfit ?: "none",
                        selectedAura = userProfile?.selectedAura ?: "none",
                        currentFormId = userProfile?.currentFormId ?: "Form 1",
                        modifier = Modifier.size(200.dp)
                    )

                    Spacer(modifier = Modifier.height(32.dp))

                    Text(
                        text = if (isSending) "${userProfile?.aikoName ?: "Aiko"} is speaking..." else "Listening to your voice...",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // DYNAMIC SOUND WAVE AUDIO MATRIX
                    Row(
                        modifier = Modifier
                            .height(40.dp)
                            .fillMaxWidth(0.6f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        voiceWaveform.forEach { heightFactor ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight(heightFactor)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(NeonCyan, NeonViolet)
                                        )
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(48.dp))

                    // CLOSE SESSION BUTTON
                    Button(
                        onClick = { viewModel.toggleVoiceMode(false) },
                        colors = ButtonDefaults.buttonColors(containerColor = AccentRed.copy(alpha = 0.15f)),
                        modifier = Modifier
                            .border(1.dp, AccentRed, RoundedCornerShape(24.dp))
                            .testTag("voice_mode_close")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.MicOff, "End Voice", tint = TextPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Disconnect Voice Mode", color = TextPrimary, fontSize = 14.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ChatBubble(message: ChatMessageEntity) {
    val isAiko = message.sender == "aiko"
    val isSystemCard = message.isTaskUpdate

    if (isSystemCard) {
        // Glorious level up / system update card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            TitaniumGlassCard(
                modifier = Modifier.fillMaxWidth(0.9f),
                cornerRadius = 12.dp,
                glowColor = AccentGold
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (message.content.contains("EVOLUTION")) Icons.Filled.MilitaryTech else Icons.Filled.ElectricBolt,
                        contentDescription = "System Log",
                        tint = AccentGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = message.content,
                        color = TextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    } else {
        // Normal chat messages
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = if (isAiko) Arrangement.Start else Arrangement.End
        ) {
            if (isAiko) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonCyan.copy(alpha = 0.3f), NeonViolet.copy(alpha = 0.3f))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.AutoAwesome, "Aiko Core", tint = NeonCyan, modifier = Modifier.size(16.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
            }

            Column(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalAlignment = if (isAiko) Alignment.Start else Alignment.End
            ) {
                Box(
                    modifier = Modifier
                        .clip(
                            RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isAiko) 0.dp else 16.dp,
                                bottomEnd = if (isAiko) 16.dp else 0.dp
                            )
                        )
                        .background(
                            if (isAiko) GlassBg else NeonCyan.copy(alpha = 0.15f)
                        )
                        .border(
                            1.dp,
                            if (isAiko) GlassBorder else NeonCyan.copy(alpha = 0.35f),
                            RoundedCornerShape(
                                topStart = 16.dp,
                                topEnd = 16.dp,
                                bottomStart = if (isAiko) 0.dp else 16.dp,
                                bottomEnd = if (isAiko) 16.dp else 0.dp
                            )
                        )
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = message.content,
                            color = TextPrimary,
                            fontSize = 14.sp,
                            lineHeight = 20.sp
                        )

                        // If an image URL/data exists, render it inline
                        if (message.imageUrl != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val bitmap = remember(message.imageUrl) { decodeBase64ToBitmap(message.imageUrl) }
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap.asImageBitmap(),
                                    contentDescription = "Visual hologram",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                    }
                }
                
                // Timestamp
                val timeStr = remember(message.timestamp) {
                    val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
                    sdf.format(java.util.Date(message.timestamp))
                }
                Text(
                    text = timeStr,
                    color = TextSecondary,
                    fontSize = 9.sp,
                    modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                )
            }
        }
    }
}

@Composable
fun ThinkingIndicator(name: String) {
    val infiniteTransition = rememberInfiniteTransition(label = "thinking")
    val translationY by infiniteTransition.animateFloat(
        initialValue = -4f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(GlassBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.AutoAwesome, "Thinking", tint = NeonViolet, modifier = Modifier.size(16.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        
        Box(
            modifier = Modifier
                .offset(y = translationY.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(GlassBg)
                .border(1.dp, GlassBorder, RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = "$name is analyzing standard capsule details...", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.width(6.dp))
                CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp, color = NeonCyan)
            }
        }
    }
}
