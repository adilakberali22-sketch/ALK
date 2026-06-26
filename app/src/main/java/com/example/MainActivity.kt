package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.compose.*
import com.example.data.repository.AuthState
import com.example.ui.components.NeonGlowBackground
import com.example.ui.components.TitaniumGlassCard
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AikoViewModel
import kotlinx.coroutines.flow.collectLatest

class MainActivity : ComponentActivity() {
    private val viewModel: AikoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val navController = rememberNavController()
                val authState by viewModel.authState.collectAsState()

                // State flow observer for Level-Up celebratory animations
                val scope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }
                var showLevelUpCelebration by remember { mutableStateOf<Int?>(null) }

                LaunchedEffect(Unit) {
                    viewModel.levelUpEvent.collectLatest { newLevel ->
                        showLevelUpCelebration = newLevel
                    }
                }

                // Decide Start Destination
                val startDestination = if (authState is AuthState.Success) "home" else "onboarding"

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize()) {
                        // Navigation Host
                        NavHost(
                            navController = navController,
                            startDestination = startDestination,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            composable("onboarding") {
                                OnboardingScreen(
                                    viewModel = viewModel,
                                    onLoginSuccess = {
                                        navController.navigate("home") {
                                            popUpTo("onboarding") { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable("home") {
                                HomeScreen(
                                    viewModel = viewModel,
                                    onNavigateToChat = { navController.navigate("chat") },
                                    onNavigateToTasks = { navController.navigate("task_history") }
                                )
                            }
                            composable("chat") {
                                ChatScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("task_history") {
                                TaskHistoryScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("evolution_gallery") {
                                AikoHubScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                            composable("settings") {
                                SettingsScreen(
                                    viewModel = viewModel,
                                    onNavigateBack = { navController.popBackStack() },
                                    onLogout = {
                                        navController.navigate("onboarding") {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    }
                                )
                            }
                        }

                        // FLOATING GLASSMORPHIC BOTTOM NAVIGATION BAR
                        val currentBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentRoute = currentBackStackEntry?.destination?.route
                        val showBottomBar = currentRoute != null && 
                                currentRoute != "onboarding" && 
                                currentRoute != "chat"

                        if (showBottomBar) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 24.dp, start = 24.dp, end = 24.dp)
                                    .align(Alignment.BottomCenter)
                            ) {
                                TitaniumGlassCard(
                                    modifier = Modifier.fillMaxWidth(),
                                    cornerRadius = 24.dp,
                                    glowColor = NeonCyan
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(52.dp),
                                        horizontalArrangement = Arrangement.SpaceAround,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        BottomNavItem(
                                            icon = Icons.Filled.Home,
                                            label = "Core",
                                            selected = currentRoute == "home",
                                            onClick = {
                                                if (currentRoute != "home") {
                                                    navController.navigate("home") {
                                                        popUpTo("home") { inclusive = false }
                                                    }
                                                }
                                            },
                                            modifier = Modifier.testTag("nav_home")
                                        )

                                        BottomNavItem(
                                            icon = Icons.Filled.MilitaryTech,
                                            label = "Evolution",
                                            selected = currentRoute == "evolution_gallery",
                                            onClick = {
                                                if (currentRoute != "evolution_gallery") {
                                                    navController.navigate("evolution_gallery")
                                                }
                                            },
                                            modifier = Modifier.testTag("nav_evolution")
                                        )

                                        BottomNavItem(
                                            icon = Icons.Filled.Settings,
                                            label = "System",
                                            selected = currentRoute == "settings",
                                            onClick = {
                                                if (currentRoute != "settings") {
                                                    navController.navigate("settings")
                                                }
                                            },
                                            modifier = Modifier.testTag("nav_settings")
                                        )
                                    }
                                }
                            }
                        }

                        // FULL SCREEN CELEBRATION LEVEL-UP OVERLAY ANIMATION
                        showLevelUpCelebration?.let { level ->
                            LevelUpCelebrationOverlay(
                                level = level,
                                onDismiss = { showLevelUpCelebration = null }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun BottomNavItem(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeColor = NeonCyan
    val inactiveColor = TextSecondary

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (selected) activeColor else inactiveColor,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            color = if (selected) activeColor else inactiveColor,
            fontSize = 9.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}

@Composable
fun LevelUpCelebrationOverlay(
    level: Int,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.9f))
            .clickable { onDismiss() },
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Exploding sparks animation placeholder or large icons
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(NeonViolet.copy(alpha = 0.4f), Color.Transparent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.MilitaryTech,
                    contentDescription = "Evolution Complete",
                    tint = AccentGold,
                    modifier = Modifier.size(72.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "NEURAL SYNC EVOLUTION!",
                color = AccentGold,
                fontSize = 24.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Congratulations, Trainer!\nYour companion has successfully evolved to Stage Lvl $level!",
                color = TextPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Check the Evolution Matrix to review your unlocked ability slots and voice parameters.",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 18.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(36.dp))

            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(24.dp))
                    .testTag("celebration_dismiss_button")
            ) {
                Text(
                    text = "Acknowledge Evolution",
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }
        }
    }
}
