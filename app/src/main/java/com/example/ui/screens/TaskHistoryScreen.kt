package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.database.TaskEntity
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.AikoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskHistoryScreen(
    viewModel: AikoViewModel,
    onNavigateBack: () -> Unit
) {
    val tasks by viewModel.tasks.collectAsState()
    val isGoogleConnected by viewModel.isGoogleConnected.collectAsState()

    var selectedFilter by remember { mutableStateOf("all") } // all, pending, completed
    var showAddTaskDialog by remember { mutableStateOf(false) }
    var showGoogleConnectDialog by remember { mutableStateOf(false) }

    // Manual Task Form State
    var taskTitle by remember { mutableStateOf("") }
    var taskDesc by remember { mutableStateOf("") }
    var taskComplexity by remember { mutableStateOf("medium") } // simple, medium, complex

    // Google Token Input State
    var googleTokenInput by remember { mutableStateOf("") }

    val filteredTasks = when (selectedFilter) {
        "pending" -> tasks.filter { it.status == "pending" || it.status == "in_progress" }
        "completed" -> tasks.filter { it.status == "complete" }
        else -> tasks
    }

    NeonGlowBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            // TOP BAR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 36.dp, bottom = 12.dp),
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
                    Text(
                        text = "Trainer Task Logs",
                        color = TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Row {
                    // Google Integration shortcut
                    IconButton(
                        onClick = { showGoogleConnectDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(if (isGoogleConnected) NeonCyan.copy(alpha = 0.2f) else GlassBg)
                            .testTag("google_settings_shortcut")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CloudQueue,
                            contentDescription = "Workspace Integrations",
                            tint = if (isGoogleConnected) NeonCyan else TextPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))

                    // Plus manual task button
                    IconButton(
                        onClick = { showAddTaskDialog = true },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(NeonCyan.copy(alpha = 0.25f), NeonViolet.copy(alpha = 0.25f))
                                )
                            )
                            .border(1.dp, Brush.horizontalGradient(listOf(NeonCyan, NeonViolet)), CircleShape)
                            .testTag("add_task_fab")
                    ) {
                        Icon(Icons.Filled.Add, "Add Task", tint = TextPrimary)
                    }
                }
            }

            // WORKSPACE ACTIVE INDICATOR
            Card(
                onClick = { showGoogleConnectDialog = true },
                colors = CardDefaults.cardColors(
                    containerColor = if (isGoogleConnected) NeonCyan.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.03f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
                    .border(
                        1.dp,
                        if (isGoogleConnected) NeonCyan.copy(alpha = 0.3f) else GlassBorder,
                        RoundedCornerShape(12.dp)
                    )
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isGoogleConnected) Icons.Filled.CloudDone else Icons.Filled.CloudQueue,
                        contentDescription = "Cloud Status",
                        tint = if (isGoogleConnected) NeonCyan else TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isGoogleConnected) "Google Workspace Live Sync Active" else "Workspace Simulation Active",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isGoogleConnected) "Aiko will use real Google REST requests." else "Standard pre-defined sandbox database active.",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = if (isGoogleConnected) "SETUP" else "LINK",
                        color = NeonCyan,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            // FILTER SEGMENTED BUTTONS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val filters = listOf(
                    "all" to "All Logs",
                    "pending" to "Active",
                    "completed" to "Completed"
                )
                filters.forEach { (key, label) ->
                    val isSelected = selectedFilter == key
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) NeonCyan.copy(alpha = 0.15f) else GlassBg)
                            .border(
                                1.dp,
                                if (isSelected) NeonCyan.copy(alpha = 0.5f) else GlassBorder,
                                RoundedCornerShape(10.dp)
                            )
                            .clickable { selectedFilter = key }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label,
                            color = if (isSelected) NeonCyan else TextPrimary,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // TASK LOGS LIST
            if (filteredTasks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.FactCheck,
                            contentDescription = "No tasks",
                            tint = TextSecondary,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No recorded tasks in this matrix.",
                            color = TextSecondary,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 16.dp)
                ) {
                    items(filteredTasks, key = { it.id }) { task ->
                        TaskRow(
                            task = task,
                            onComplete = { viewModel.completeTask(task.id) },
                            onDelete = { viewModel.deleteTask(task.id) }
                        )
                    }
                }
            }
        }

        // GOOGLE WORKSPACE CONNECTION DIALOG
        if (showGoogleConnectDialog) {
            AlertDialog(
                onDismissRequest = { showGoogleConnectDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudQueue, "Cloud", tint = NeonCyan)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Connect Google Workspace", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        Text(
                            text = "Sync AIKO with real Gmail & Calendar events. Provide a developer OAuth Access Token below.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = googleTokenInput,
                            onValueChange = { googleTokenInput = it },
                            placeholder = { Text("ya29.a0Ac...", fontSize = 12.sp) },
                            label = { Text("Google OAuth Token") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("google_token_input")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        if (isGoogleConnected) {
                            Text(
                                text = "✓ Device connected to Google Workspace Live Core.",
                                color = AccentGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        } else {
                            Text(
                                text = "AIKO will utilize a beautiful sandbox environment if empty.",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                confirmButton = {
                    Row {
                        if (isGoogleConnected) {
                            TextButton(
                                onClick = {
                                    viewModel.disconnectWorkspace()
                                    showGoogleConnectDialog = false
                                },
                                modifier = Modifier.testTag("google_disconnect_confirm")
                            ) {
                                Text("Disconnect", color = AccentRed)
                            }
                        }
                        TextButton(
                            onClick = {
                                if (googleTokenInput.isNotBlank()) {
                                    viewModel.connectWorkspace(googleTokenInput)
                                }
                                showGoogleConnectDialog = false
                            },
                            modifier = Modifier.testTag("google_connect_confirm")
                        ) {
                            Text("Connect", color = NeonCyan)
                        }
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showGoogleConnectDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = TitaniumGray,
                textContentColor = TextPrimary
            )
        }

        // MANUAL ADD TASK DIALOG
        if (showAddTaskDialog) {
            AlertDialog(
                onDismissRequest = { showAddTaskDialog = false },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.AddTask, "Add", tint = NeonViolet)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Log Manual Trainer Task", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Column {
                        OutlinedTextField(
                            value = taskTitle,
                            onValueChange = { taskTitle = it },
                            label = { Text("Task Title") },
                            placeholder = { Text("Draft Q3 Proposal...") },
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
                                .testTag("new_task_title_input")
                        )

                        OutlinedTextField(
                            value = taskDesc,
                            onValueChange = { taskDesc = it },
                            label = { Text("Description") },
                            placeholder = { Text("Draft replies to Alex Rivera...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = GlassBorder,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .testTag("new_task_desc_input")
                        )

                        Text("Complexity Matrix:", color = TextSecondary, fontSize = 12.sp, modifier = Modifier.padding(bottom = 6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val complexities = listOf("simple", "medium", "complex")
                            complexities.forEach { complexity ->
                                val active = taskComplexity == complexity
                                val activeColor = when (complexity) {
                                    "simple" -> AccentGreen
                                    "complex" -> AccentRed
                                    else -> AccentGold
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (active) activeColor.copy(alpha = 0.2f) else GlassBg)
                                        .border(
                                            1.dp,
                                            if (active) activeColor else GlassBorder,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { taskComplexity = complexity }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = complexity.uppercase(),
                                        color = if (active) activeColor else TextPrimary,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (taskTitle.isNotBlank()) {
                                viewModel.addTask(taskTitle, taskDesc, taskComplexity)
                                taskTitle = ""
                                taskDesc = ""
                                taskComplexity = "medium"
                            }
                            showAddTaskDialog = false
                        },
                        modifier = Modifier.testTag("save_task_button")
                    ) {
                        Text("Save Log", color = NeonCyan)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddTaskDialog = false }) {
                        Text("Cancel", color = TextSecondary)
                    }
                },
                containerColor = TitaniumGray,
                textContentColor = TextPrimary
            )
        }
    }
}

@Composable
fun TaskRow(
    task: TaskEntity,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val isCompleted = task.status == "complete"

    val complexityColor = when (task.complexity.lowercase()) {
        "simple" -> AccentGreen
        "complex" -> AccentRed
        else -> AccentGold
    }

    TitaniumGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("task_row_${task.id}"),
        glowColor = if (isCompleted) Color.Transparent else complexityColor
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Task status Checkbox Icon
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (isCompleted) AccentGreen.copy(alpha = 0.2f) else GlassBg)
                    .border(
                        1.dp,
                        if (isCompleted) AccentGreen else complexityColor,
                        CircleShape
                    )
                    .clickable { if (!isCompleted) onComplete() }
                    .testTag("complete_task_check_${task.id}"),
                contentAlignment = Alignment.Center
            ) {
                if (isCompleted) {
                    Icon(Icons.Filled.Check, "Done", tint = AccentGreen, modifier = Modifier.size(14.dp))
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    color = if (isCompleted) TextSecondary else TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                )
                if (task.description.isNotEmpty()) {
                    Text(
                        text = task.description,
                        color = TextSecondary,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Complexity label
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(complexityColor.copy(alpha = 0.15f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = task.complexity.uppercase(),
                            color = complexityColor,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // XP label
                    Icon(Icons.Filled.ElectricBolt, "XP Reward", tint = AccentGold, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = "+${task.xpReward} XP",
                        color = AccentGold,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Delete task action
            IconButton(
                onClick = onDelete,
                modifier = Modifier.testTag("delete_task_button_${task.id}")
            ) {
                Icon(Icons.Filled.Close, "Delete", tint = TextSecondary.copy(alpha = 0.6f), modifier = Modifier.size(16.dp))
            }
        }
    }
}
