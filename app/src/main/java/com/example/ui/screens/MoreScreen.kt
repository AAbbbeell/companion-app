package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.CampusViewModel

@Composable
fun MoreScreen(viewModel: CampusViewModel) {
    val userInitials by viewModel.userInitials.collectAsState()
    val userName by viewModel.userName.collectAsState()
    val studentId by viewModel.studentId.collectAsState()

    var showEditProfileDialog by remember { mutableStateOf(false) }

    // Night overlay mock state
    var nightEyeSaverEnabled by remember { mutableStateOf(false) }
    var compactModeEnabled by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111319))
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = Color(0xFF64DCAE),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Companion Settings",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }
        }

        // Profile Section Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1F26))
                    .border(1.dp, Color(0xFF282A30), RoundedCornerShape(16.dp))
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Large Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(99.dp))
                                .background(Color(0xFF1A4FBD)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userInitials,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        Column {
                            Text(
                                text = userName,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "ST ID: $studentId",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color(0xFF8D909F)
                                )
                            )
                        }
                    }

                    // Edit Profile Circle button
                    IconButton(
                        onClick = { showEditProfileDialog = true },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = Color(0xFF282A30))
                    ) {
                        Icon(imageVector = Icons.Default.Edit, contentDescription = "Edit Profile", tint = Color(0xFF64DCAE))
                    }
                }
            }
        }

        // Account and Session Info
        item {
            Text(
                text = "ACCOUNT & SESSION",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8D909F),
                    letterSpacing = 1.sp
                )
            )
        }

        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1F26))
                    .border(1.dp, Color(0xFF282A30), RoundedCornerShape(16.dp))
            ) {
                PreferenceActionRow(
                    icon = Icons.Default.Logout,
                    title = "Sign Out from Account",
                    description = "Securely end your active companion session.",
                    color = Color(0xFFFFB4AB),
                    onClick = { viewModel.logout() }
                )
            }
        }

        // Preferences Title
        item {
            Text(
                text = "UTILITY PREFERENCES",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8D909F),
                    letterSpacing = 1.sp
                )
            )
        }

        // Night Eye Protection toggle
        item {
            PreferenceToggleRow(
                icon = Icons.Default.Visibility,
                title = "Night Session Eye Saver",
                description = "Adds a warm amber tint to help reduce strain.",
                checked = nightEyeSaverEnabled,
                onCheckedChange = { nightEyeSaverEnabled = it }
            )
        }

        // Compact planner toggle
        item {
            PreferenceToggleRow(
                icon = Icons.Default.Compress,
                title = "Compact Schedules Layout",
                description = "Condenses vertical card gaps in planner lists.",
                checked = compactModeEnabled,
                onCheckedChange = { compactModeEnabled = it }
            )
        }

        // Database Title
        item {
            Text(
                text = "PERSISTENT DATABASE CONTROLS",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF8D909F),
                    letterSpacing = 1.sp
                )
            )
        }

        // Database Tools actions list card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF1E1F26))
                    .border(1.dp, Color(0xFF282A30), RoundedCornerShape(16.dp))
            ) {
                // Clear Database Action
                PreferenceActionRow(
                    icon = Icons.Default.DeleteForever,
                    title = "Clear Database",
                    description = "Deletes all custom schedules and bulletins.",
                    color = Color(0xFFFFB4AB),
                    onClick = { viewModel.resetDatabase() }
                )

                HorizontalDivider(color = Color(0xFF282A30), thickness = 1.dp)

                // Populate action
                PreferenceActionRow(
                    icon = Icons.Default.BackupTable,
                    title = "Reload Screengrab Mock Data",
                    description = "Restores baseline classes (CS302 smith/adams/lee).",
                    color = Color(0xFFB3C5FF),
                    onClick = { viewModel.resetDatabase() }
                )

                HorizontalDivider(color = Color(0xFF282A30), thickness = 1.dp)

                // Supabase status action
                val isSupa = viewModel.isSupabaseConfigured
                PreferenceActionRow(
                    icon = if (isSupa) Icons.Default.CloudQueue else Icons.Default.Storage,
                    title = if (isSupa) "Supabase Connected" else "Supabase Sandbox Mode",
                    description = if (isSupa) "Active: Synced in real-time with Cloud database." else "Inactive: Using local Room SQLite db. Register keys to sync.",
                    color = if (isSupa) Color(0xFF64DCAE) else Color(0xFF8B949E),
                    onClick = {}
                )
            }
        }

        // Platform Specs
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Campus Companion for Android",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF434653)
                        )
                    )
                    Text(
                        text = "Build Architecture: Jetpack Compose + Local Room DB",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color(0xFF434653)
                        )
                    )
                }
            }
        }
    }

    // Dialogue to edit profile details
    if (showEditProfileDialog) {
        var editName by remember { mutableStateOf(userName) }
        var editId by remember { mutableStateOf(studentId) }
        var editInitials by remember { mutableStateOf(userInitials) }

        AlertDialog(
            onDismissRequest = { showEditProfileDialog = false },
            containerColor = Color(0xFF1E1F26),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC3C6D5),
            title = { Text("Edit Student Profile", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = editInitials,
                        onValueChange = { editInitials = it },
                        label = { Text("Profile Initials (e.g. JD)") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF64DCAE)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Student Full Name") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF64DCAE)),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = editId,
                        onValueChange = { editId = it },
                        label = { Text("Student Identity ID") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF64DCAE)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editName.isNotBlank() && editInitials.isNotBlank()) {
                            viewModel.updateUserProfile(editInitials, editName, editId)
                        }
                        showEditProfileDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64DCAE), contentColor = Color(0xFF003827))
                ) {
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditProfileDialog = false }) {
                    Text("Discard", color = Color(0xFF8D909F))
                }
            }
        )
    }
}

@Composable
fun PreferenceToggleRow(
    icon: ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF1E1F26))
            .border(1.dp, Color(0xFF282A30), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF282A30)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = icon, contentDescription = title, tint = Color(0xFFC3C6D5))
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF8D909F)
                        )
                    )
                }
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color(0xFF64DCAE),
                    checkedTrackColor = Color(0xFF1CA47A),
                    uncheckedThumbColor = Color(0xFF8D909F),
                    uncheckedTrackColor = Color(0xFF282A30)
                )
            )
        }
    }
}

@Composable
fun PreferenceActionRow(
    icon: ImageVector,
    title: String,
    description: String,
    color: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF282A30)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = title, tint = color)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFF8D909F)
                    )
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = "Action",
            tint = Color(0xFF434653)
        )
    }
}
