package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.ClassSchedule
import com.example.ui.viewmodel.CampusViewModel

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ScheduleScreen(viewModel: CampusViewModel) {
    val activeSchedules by viewModel.activeClassSchedules.collectAsState()
    val selectedDayIndex by viewModel.selectedDayIndex.collectAsState()
    val userInitials by viewModel.userInitials.collectAsState()

    var showAddClassDialog by remember { mutableStateOf(false) }
    var selectedClassToOption by remember { mutableStateOf<ClassSchedule?>(null) }

    val daysOfWeek = listOf(
        DayItem("Mon", "12", 0),
        DayItem("Tue", "13", 1),
        DayItem("Wed", "14", 2),
        DayItem("Thu", "15", 3),
        DayItem("Fri", "16", 4),
        DayItem("Sat", "17", 5)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111319))
            .padding(horizontal = 16.dp)
    ) {
        // App bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Profile Avatar Initial circle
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
                        color = Color.White,
                        letterSpacing = (-0.2).sp
                    )
                )
            }
            IconButton(onClick = { /* Search shortcut */ }) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search Schedule",
                    tint = Color(0xFFC3C6D5)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Horizontal Calendar Strip
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            items(daysOfWeek) { day ->
                val isSelected = selectedDayIndex == day.index
                val dynamicBackground = if (isSelected) Color(0xFF64DCAE) else Color(0xFF1E1F26)
                val dynamicTextColor = if (isSelected) Color(0xFF003827) else Color(0xFF8D909F)
                val numberTextColor = if (isSelected) Color(0xFF003827) else Color.White

                Column(
                    modifier = Modifier
                        .width(52.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(dynamicBackground)
                        .clickable { viewModel.setSelectedDayIndex(day.index) }
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = day.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = dynamicTextColor
                        )
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = day.number,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = numberTextColor
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Section Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Today's Schedule",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
            val classCount = activeSchedules.size
            Text(
                text = "$classCount Class${if (classCount != 1) "es" else ""}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF64DCAE)
                )
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Schedules List
        if (activeSchedules.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.EventAvailable,
                        contentDescription = "No classes",
                        tint = Color(0xFF434653),
                        modifier = Modifier.size(54.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No classes scheduled for today",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFF8D909F),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(activeSchedules) { schedule ->
                    ClassScheduleCard(
                        schedule = schedule,
                        onClick = { selectedClassToOption = schedule }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Library Hours Banner Card at bottom + Floating Action Button integration
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(16.dp))
        ) {
            // Unsplash college library evening image
            AsyncImage(
                model = "https://images.unsplash.com/photo-1541339907198-e08756dedf3f?w=600&auto=format&fit=crop",
                contentDescription = "Library interior",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            // Color overlay to ensure text is highly readable
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.4f),
                                Color.Black.copy(alpha = 0.8f)
                            )
                        )
                    )
            )
            // Content
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Library Hours",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB3C5FF)
                        )
                    )
                    Text(
                        text = "Open until 11:00 PM",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                }
                // Custom FLOATING style action button in Teal as shown in screenshots
                FloatingActionButton(
                    onClick = { showAddClassDialog = true },
                    containerColor = Color(0xFF64DCAE),
                    contentColor = Color(0xFF003827),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(52.dp)
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Class")
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    // Modal to add class to Room DB
    if (showAddClassDialog) {
        AddClassDialog(
            onDismiss = { showAddClassDialog = false },
            onConfirm = { code, name, prof, time, loc, day, status ->
                viewModel.addClassSchedule(code, name, prof, time, loc, day, status)
                showAddClassDialog = false
            }
        )
    }

    // Modal option when clicking a Class Card to complete/change/delete it
    if (selectedClassToOption != null) {
        val selectedClass = selectedClassToOption!!
        AlertDialog(
            onDismissRequest = { selectedClassToOption = null },
            containerColor = Color(0xFF1E1F26),
            titleContentColor = Color.White,
            textContentColor = Color(0xFFC3C6D5),
            title = { Text("Manage Course: ${selectedClass.courseCode}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${selectedClass.courseName} under ${selectedClass.professor}")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Toggle Course Status:", fontWeight = FontWeight.Bold, color = Color.White)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                viewModel.updateClassStatus(selectedClass, "DONE")
                                selectedClassToOption = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF282A30)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("DONE", color = Color.LightGray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                viewModel.updateClassStatus(selectedClass, "IN PROGRESS")
                                selectedClassToOption = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A4FBD)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("ACTIVE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                viewModel.updateClassStatus(selectedClass, "UPCOMING")
                                selectedClassToOption = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9F1C)),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("UPCOMING", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.removeClassSchedule(selectedClass.id)
                        selectedClassToOption = null
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFEFB8C8))
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = "Delete", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete Course", fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedClassToOption = null }) {
                    Text("Close", color = Color(0xFF8D909F))
                }
            }
        )
    }
}

@Composable
fun ClassScheduleCard(schedule: ClassSchedule, onClick: () -> Unit) {
    // Left edge color mapping
    val statusColor = when (schedule.status) {
        "DONE" -> Color(0xFF434653)
        "IN PROGRESS" -> Color(0xFF1A4FBD)
        "UPCOMING" -> Color(0xFFF9BD22)
        else -> Color(0xFF8D909F)
    }

    // Secondary indicators
    val statusLabel = schedule.status
    val labelBgColor = when (schedule.status) {
        "DONE" -> Color(0xFF282A30)
        "IN PROGRESS" -> Color(0xFF002A76)
        "UPCOMING" -> Color(0xFF705200)
        else -> Color(0xFF1E1F26)
    }
    val labelTextColor = when (schedule.status) {
        "DONE" -> Color(0xFFC3C6D5)
        "IN PROGRESS" -> Color(0xFFB3C5FF)
        "UPCOMING" -> Color(0xFFFFDF9F)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1E1F26))
            .border(1.dp, Color(0xFF282A30), RoundedCornerShape(12.dp))
            .clickable { onClick() }
    ) {
        // Aesthetic Left-side border block
        Box(
            modifier = Modifier
                .width(5.dp)
                .fillMaxHeight()
                .align(Alignment.CenterStart)
                .background(statusColor)
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp)
                .padding(start = 18.dp, end = 14.dp)
        ) {
            // Header: Code and Label Tag
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = schedule.courseCode,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (schedule.status == "UPCOMING") Color(0xFFF9BD22) else Color(0xFF8D909F)
                        )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF434653)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = schedule.professor,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF8D909F)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Capsule Badge status tag matching design sheet
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(labelBgColor)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 9.sp,
                            color = labelTextColor,
                            letterSpacing = 0.5.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Course title
            Text(
                text = schedule.courseName,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer info: Time and Location Room
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.AccessTime,
                        contentDescription = "Time",
                        tint = Color(0xFF8D909F),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = schedule.timeSlot,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFC3C6D5),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = "Room",
                        tint = Color(0xFF8D909F),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = schedule.location,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color(0xFFC3C6D5),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }

            // In-Progress live animated progress indicator
            if (schedule.status == "IN PROGRESS") {
                Spacer(modifier = Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { schedule.progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp)),
                    color = Color(0xFF1CA47A), // Nice secondary brand teal
                    trackColor = Color(0xFF434653)
                )
            }
        }
    }
}

@Composable
fun AddClassDialog(
    onDismiss: () -> Unit,
    onConfirm: (code: String, name: String, prof: String, time: String, loc: String, day: Int, status: String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var prof by remember { mutableStateOf("") }
    var timeStart by remember { mutableStateOf("09:00") }
    var timeEnd by remember { mutableStateOf("10:30") }
    var loc by remember { mutableStateOf("") }
    var daySelected by remember { mutableStateOf(1) } // Tuesday by default
    var statusSelected by remember { mutableStateOf("UPCOMING") }

    val daysText = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF1E1F26),
        titleContentColor = Color.White,
        textContentColor = Color(0xFFC3C6D5),
        title = {
            Text(
                "Add Classroom Schedule",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Course Code (e.g. CS302)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64DCAE),
                            unfocusedBorderColor = Color(0xFF434653),
                            focusedLabelColor = Color(0xFF64DCAE),
                            unfocusedLabelColor = Color(0xFF8D909F),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Course Name (e.g. Mobile Design)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64DCAE),
                            unfocusedBorderColor = Color(0xFF434653),
                            focusedLabelColor = Color(0xFF64DCAE),
                            unfocusedLabelColor = Color(0xFF8D909F),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    OutlinedTextField(
                        value = prof,
                        onValueChange = { prof = it },
                        label = { Text("Professor Name (e.g. Prof. Smith)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64DCAE),
                            unfocusedBorderColor = Color(0xFF434653),
                            focusedLabelColor = Color(0xFF64DCAE),
                            unfocusedLabelColor = Color(0xFF8D909F),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = timeStart,
                            onValueChange = { timeStart = it },
                            label = { Text("Starts (e.g. 09:00)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF64DCAE)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = timeEnd,
                            onValueChange = { timeEnd = it },
                            label = { Text("Ends (e.g. 10:30)") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color(0xFF64DCAE)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                item {
                    OutlinedTextField(
                        value = loc,
                        onValueChange = { loc = it },
                        label = { Text("Class Location (e.g. Lab 3)") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64DCAE),
                            unfocusedBorderColor = Color(0xFF434653),
                            focusedLabelColor = Color(0xFF64DCAE),
                            unfocusedLabelColor = Color(0xFF8D909F),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Text("Day of Week:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(daysText.indices.toList()) { index ->
                            val isSelected = index == daySelected
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF1A4FBD) else Color(0xFF282A30))
                                    .clickable { daySelected = index }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = daysText[index],
                                    color = if (isSelected) Color.White else Color(0xFF8D909F),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                item {
                    Text("Status:", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 12.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val statuses = listOf("UPCOMING", "IN PROGRESS", "DONE")
                        statuses.forEach { status ->
                            val isSelected = status == statusSelected
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) Color(0xFF64DCAE) else Color(0xFF282A30))
                                    .clickable { statusSelected = status }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = status,
                                    color = if (isSelected) Color(0xFF003827) else Color(0xFF8D909F),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (code.isNotBlank() && name.isNotBlank() && loc.isNotBlank()) {
                        val fullTimeStr = "$timeStart - $timeEnd"
                        onConfirm(code, name, prof.ifBlank { "TBD" }, fullTimeStr, loc, daySelected, statusSelected)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF64DCAE), contentColor = Color(0xFF003827))
            ) {
                Text("Add", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = Color(0xFF8D909F))
            }
        }
    )
}

data class DayItem(val label: String, val number: String, val index: Int)
