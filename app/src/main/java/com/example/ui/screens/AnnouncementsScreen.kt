package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.Announcement
import com.example.ui.viewmodel.CampusViewModel

@Composable
fun AnnouncementsScreen(viewModel: CampusViewModel) {
    val bulletins by viewModel.filteredAnnouncements.collectAsState()
    val searchQuery by viewModel.announcementSearchQuery.collectAsState()
    val currentCategory by viewModel.selectedAnnouncementCategory.collectAsState()
    val userInitials by viewModel.userInitials.collectAsState()

    var showAddAnnouncementDialog by remember { mutableStateOf(false) }
    var selectedAnnouncementDetails by remember { mutableStateOf<Announcement?>(null) }

    val categories = listOf("All", "Academic", "Events", "Urgent")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111319))
            .padding(horizontal = 16.dp)
    ) {
        // App Bar Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Initials Badge
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1A4FBD)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userInitials,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Campus Companion",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                )
            }

            IconButton(onClick = { showAddAnnouncementDialog = true }) {
                Icon(
                    imageVector = Icons.Default.Campaign,
                    contentDescription = "Post Announcement",
                    tint = Color(0xFF64DCAE),
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Search Bar matching mockup
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setAnnouncementSearchQuery(it) },
            placeholder = {
                Text(
                    text = "Search announcements...",
                    color = Color(0xFF8D909F),
                    fontSize = 14.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search",
                    tint = Color(0xFF8D909F)
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF0C0E14),
                unfocusedContainerColor = Color(0xFF0C0E14),
                focusedBorderColor = Color(0xFF434653),
                unfocusedBorderColor = Color(0xFF434653),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Filter Category Chips Scroll
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(categories) { category ->
                val isSelected = currentCategory.lowercase() == category.lowercase()
                val bg = if (isSelected) Color(0xFFB3C5FF) else Color(0xFF1E1F26)
                val textCol = if (isSelected) Color(0xFF00174A) else Color(0xFF8D909F)
                val strokeCol = if (isSelected) Color(0xFFB3C5FF) else Color(0xFF282A30)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(bg)
                        .border(1.dp, strokeCol, RoundedCornerShape(99.dp))
                        .clickable { viewModel.setSelectedAnnouncementCategory(category) }
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = textCol,
                            fontSize = 13.sp
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Separate Lists into Pinned vs Latest
        val pinnedItem = bulletins.firstOrNull { it.isPinned }
        val latestItems = bulletins.filter { it.id != pinnedItem?.id }

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Pinned Announcement card block
            if (pinnedItem != null && (currentCategory == "All" || currentCategory.equals("Urgent", ignoreCase = true))) {
                item {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(bottom = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pinned",
                                tint = Color(0xFFFFB4AB),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "PINNED ANNOUNCEMENT",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFFB4AB),
                                    letterSpacing = 1.sp
                                )
                            )
                        }
                        
                        PinnedCard(
                            announcement = pinnedItem,
                            onClick = { selectedAnnouncementDetails = pinnedItem }
                        )
                    }
                }
            }

            // Title Header of Latest list
            if (latestItems.isNotEmpty()) {
                item {
                    Text(
                        text = "LATEST UPDATES",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF8D909F),
                            letterSpacing = 1.sp
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }

                items(latestItems) { announcement ->
                    AnnouncementListItemCard(
                        announcement = announcement,
                        onClick = { selectedAnnouncementDetails = announcement }
                    )
                }
            }

            if (bulletins.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = "Empty",
                                tint = Color(0xFF434653),
                                modifier = Modifier.size(54.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No announcements found",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color(0xFF8D909F),
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }

    // Announcement Details View Popup
    if (selectedAnnouncementDetails != null) {
        val detail = selectedAnnouncementDetails!!
        AlertDialog(
            onDismissRequest = { selectedAnnouncementDetails = null },
            containerColor = Color(0xFF1E1F26),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC3C6D5),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val statusColor = if (detail.category == "URGENT") Color(0xFFFFB4AB) else Color(0xFF64DCAE)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(statusColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = detail.category,
                            color = statusColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                    Text(
                        text = detail.timestampText,
                        color = Color(0xFF8D909F),
                        fontSize = 11.sp
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = detail.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Text(text = detail.content)
                    
                    if (detail.imageUrl != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        AsyncImage(
                            model = detail.imageUrl,
                            contentDescription = "Illustration",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            contentScale = ContentScale.Crop
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { selectedAnnouncementDetails = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A4FBD))
                ) {
                    Text("Got it")
                }
            },
            dismissButton = {
                // Ability to delete announcement if posted locally
                TextButton(
                    onClick = {
                        viewModel.deleteAnnouncement(detail.id)
                        selectedAnnouncementDetails = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFFB4AB))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Remove")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                }
            }
        )
    }

    // Modal dialogue to post new announcements
    if (showAddAnnouncementDialog) {
        AddAnnouncementDialog(
            onDismiss = { showAddAnnouncementDialog = false },
            onConfirm = { cat, title, valContent, isPinned, img ->
                viewModel.addAnnouncement(cat, title, valContent, "Just now", img, isPinned)
                showAddAnnouncementDialog = false
            }
        )
    }
}

@Composable
fun PinnedCard(announcement: Announcement, onClick: () -> Unit) {
    // Beautiful warning Deep Red/Crimson Card from Mockup
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFF93000A)) // Elegant crimson/red mockup palette
            .clickable { onClick() }
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // White text capsule
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color.White)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "URGENT",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF93000A),
                            fontSize = 9.sp
                        )
                    )
                }

                Text(
                    text = announcement.timestampText,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = announcement.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = announcement.content,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.85f)
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun AnnouncementListItemCard(announcement: Announcement, onClick: () -> Unit) {
    // Standard List Level 1 card
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1F26))
            .border(1.dp, Color(0xFF282A30), RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category Icon Block
            val vectorIcon: ImageVector = when (announcement.category) {
                "Academic", "ACADEMIC" -> Icons.Default.MenuBook
                "Events", "EVENTS" -> Icons.Default.Festival
                else -> Icons.Default.Campaign // Megaphone
            }
            val containerBg = when (announcement.category) {
                "Academic", "ACADEMIC" -> Color(0xFF282A30)
                "Events", "EVENTS" -> Color(0xFF003827)
                else -> Color(0xFF1E1F26)
            }
            val iconTint = when (announcement.category) {
                "Academic", "ACADEMIC" -> Color(0xFFB3C5FF)
                "Events", "EVENTS" -> Color(0xFF64DCAE)
                else -> Color(0xFFFFDF9F)
            }

            if (announcement.imageUrl != null) {
                // If announcement has an image attached (like Gala, Lab Safety)
                AsyncImage(
                    model = announcement.imageUrl,
                    contentDescription = "Bulletin illustration",
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                // Render custom colored Icon block
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(containerBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = vectorIcon,
                        contentDescription = announcement.category,
                        tint = iconTint,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            // Meta and text
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = announcement.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = iconTint,
                            fontSize = 10.sp
                        )
                    )

                    Text(
                        text = announcement.timestampText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFF8D909F)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = announcement.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = announcement.content,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = Color(0xFFC3C6D5)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AddAnnouncementDialog(
    onDismiss: () -> Unit,
    onConfirm: (category: String, title: String, content: String, isPinned: Boolean, image: String?) -> Unit
) {
    var category by remember { mutableStateOf("ACADEMIC") }
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }
    var imageUrl by remember { mutableStateOf("") }

    val categories = listOf("ACADEMIC", "EVENTS", "GENERAL", "URGENT")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1F26),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFC3C6D5),
        title = { Text("Post Live Announcement", fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Category:", fontWeight = FontWeight.Bold, color = Color.White)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        categories.forEach { cat ->
                            val isSelected = cat == category
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFFB3C5FF) else Color(0xFF282A30))
                                    .clickable {
                                        category = cat
                                        if (cat == "URGENT") isPinned = true
                                    }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = cat,
                                    color = if (isSelected) Color(0xFF00174A) else Color(0xFF8D909F),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Announcement Title") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF64DCAE)),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = { Text("Content / Details") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF64DCAE)),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 3
                    )
                }

                item {
                    OutlinedTextField(
                        value = imageUrl,
                        onValueChange = { imageUrl = it },
                        label = { Text("Optional Image URL") },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Color(0xFF64DCAE)),
                        placeholder = { Text("Unsplash image URL", fontSize = 11.sp) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Pin Bulletin at Top?", color = Color.White, fontWeight = FontWeight.Bold)
                        Switch(
                            checked = isPinned,
                            onCheckedChange = { isPinned = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF64DCAE),
                                checkedTrackColor = Color(0xFF1CA47A)
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && content.isNotBlank()) {
                        onConfirm(category, title, content, isPinned, imageUrl.ifBlank { null })
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64DCAE), contentColor = Color(0xFF003827))
            ) {
                Text("Post", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF8D909F))
            }
        }
    )
}
