package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.CampusViewModel

@Composable
fun MapScreen(viewModel: CampusViewModel) {
    val searchQuery by viewModel.mapSearchQuery.collectAsState()
    val selectedBuilding by viewModel.selectedMapBuilding.collectAsState()
    val allSchedules by viewModel.allClassSchedules.collectAsState()

    // Map Coordinates grid layout models
    val mapBuildings = listOf(
        MapBuildingModel("Library", 0.15f, 0.15f, 0.35f, 0.25f, Color(0xFF1A4FBD), "Academic Hub, level 1-2"),
        MapBuildingModel("Lab 3", 0.55f, 0.15f, 0.35f, 0.18f, Color(0xFF1CA47A), "Computer Engineering Lab, North Wing"),
        MapBuildingModel("Room 402", 0.15f, 0.45f, 0.32f, 0.18f, Color(0xFF1CA47A), "General Classrooms, South Science Hall"),
        MapBuildingModel("Lecture Hall B", 0.52f, 0.45f, 0.38f, 0.2f, Color(0xFFF9BD22), "Main Auditorium Auditorium, West Wing"),
        MapBuildingModel("Grand Hall", 0.15f, 0.7f, 0.35f, 0.22f, Color(0xFF705200), "Social Events Ground, East Quad"),
        MapBuildingModel("Student Union", 0.55f, 0.72f, 0.35f, 0.18f, Color(0xFF282A30), "Dining Hall and Student Services")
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = "Map Icon",
                tint = Color(0xFF64DCAE),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Interactive Campus Map",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            )
        }

        // Search Bar suggestions
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { viewModel.setMapSearchQuery(it) },
            placeholder = {
                Text(
                    text = "Search classroom or facilities (e.g. Lab 3)",
                    color = Color(0xFF8D909F),
                    fontSize = 13.sp
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search map",
                    tint = Color(0xFF8D909F)
                )
            },
            trailingIcon = if (searchQuery.isNotBlank()) {
                {
                    IconButton(onClick = { viewModel.setMapSearchQuery("") }) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Clear", tint = Color.LightGray)
                    }
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color(0xFF0C0E14),
                unfocusedContainerColor = Color(0xFF0C0E14),
                focusedBorderColor = Color(0xFF64DCAE),
                unfocusedBorderColor = Color(0xFF434653),
                focusedTextColor = Color.White,
                unfocusedTextColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Quick Selection pill tags
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(mapBuildings) { b ->
                val isSelected = selectedBuilding == b.id
                val activeBgColor = if (isSelected) Color(0xFF64DCAE) else Color(0xFF1E1F26)
                val activeLabelColor = if (isSelected) Color(0xFF003827) else Color(0xFF8D909F)

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(activeBgColor)
                        .clickable {
                            if (isSelected) viewModel.selectMapBuilding(null)
                            else viewModel.selectMapBuilding(b.id)
                        }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = b.id,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = activeLabelColor
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large high-precision clickable Canvas Campus Map Box
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF0C0E14))
                .border(1.dp, Color(0xFF282A30), RoundedCornerShape(16.dp))
        ) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            val width = size.width
                            val height = size.height
                            // Find which building rectangular envelope was tapped
                            val tappedBuilding = mapBuildings.firstOrNull { b ->
                                val xMin = b.x * width
                                val xMax = (b.x + b.width) * width
                                val yMin = b.y * height
                                val yMax = (b.y + b.height) * height
                                offset.x in xMin..xMax && offset.y in yMin..yMax
                            }
                            if (tappedBuilding != null) {
                                viewModel.selectMapBuilding(tappedBuilding.id)
                            } else {
                                viewModel.selectMapBuilding(null)
                            }
                        }
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height

                // 1. Draw connecting walking paths lines
                // Horizontal spine
                drawRect(
                    color = Color(0xFF191B22),
                    topLeft = Offset(0.1f * canvasWidth, 0.4f * canvasHeight),
                    size = Size(0.8f * canvasWidth, 16f)
                )
                // Center vertical connection
                drawRect(
                    color = Color(0xFF191B22),
                    topLeft = Offset(0.5f * canvasWidth, 0.1f * canvasHeight),
                    size = Size(16f, 0.8f * canvasHeight)
                )

                // 2. Draw building blocks
                mapBuildings.forEach { b ->
                    val isSelected = selectedBuilding == b.id
                    val borderX = b.x * canvasWidth
                    val borderY = b.y * canvasHeight
                    val blockWidth = b.width * canvasWidth
                    val blockHeight = b.height * canvasHeight

                    // Base building block shadow
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.4f),
                        topLeft = Offset(borderX + 4f, borderY + 4f),
                        size = Size(blockWidth, blockHeight),
                        cornerRadius = CornerRadius(16f, 16f)
                    )

                    // Filling background color
                    val blockColor = if (isSelected) Color(0xFF1CA47A) else b.color.copy(alpha = 0.35f)
                    drawRoundRect(
                        color = blockColor,
                        topLeft = Offset(borderX, borderY),
                        size = Size(blockWidth, blockHeight),
                        cornerRadius = CornerRadius(16f, 16f)
                    )

                    // Stroke borders highlight
                    val outlineColor = if (isSelected) Color(0xFF64DCAE) else Color(0xFF434653)
                    val strokeWidth = if (isSelected) 3f else 1.5f
                    drawRoundRect(
                        color = outlineColor,
                        topLeft = Offset(borderX, borderY),
                        size = Size(blockWidth, blockHeight),
                        cornerRadius = CornerRadius(16f, 16f),
                        style = Stroke(width = strokeWidth)
                    )
                }
            }

            // High precision overlay labels inside coordinates to label visually
            mapBuildings.forEach { b ->
                val isSelected = selectedBuilding == b.id
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .offset(
                                x = (b.x * 290).dp, // Sourced layout offsets
                                y = (b.y * 360).dp
                            )
                            .padding(8.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isSelected) Icons.Default.LocationOn else Icons.Default.Apartment,
                                    contentDescription = null,
                                    tint = if (isSelected) Color(0xFF64DCAE) else Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = b.id,
                                    color = if (isSelected) Color(0xFF64DCAE) else Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }

            // Real-time walking coordinates pointer indicator overlay
            if (selectedBuilding != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF111319).copy(alpha = 0.85f))
                        .border(1.dp, Color(0xFF64DCAE), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Sector Highlighted: $selectedBuilding",
                        color = Color(0xFF64DCAE),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Reactive detail panel drawer at bottom
        AnimatedVisibility(
            visible = selectedBuilding != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
            modifier = Modifier.fillMaxWidth()
        ) {
            val matchingBuildingModel = mapBuildings.firstOrNull { it.id == selectedBuilding }
            if (matchingBuildingModel != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E1F26))
                        .border(1.dp, Color(0xFF282A30), RoundedCornerShape(14.dp))
                        .padding(16.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = matchingBuildingModel.id,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color(0xFF003827))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsWalk,
                                        contentDescription = "Walking",
                                        tint = Color(0xFF64DCAE),
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text(
                                        text = "3 min walk",
                                        color = Color(0xFF64DCAE),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                        }

                        Text(
                            text = matchingBuildingModel.description,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color(0xFF8D909F)
                            )
                        )

                        // Inspect DB classes scheduled in this building
                        val scheduledClasses = allSchedules.filter {
                            it.location.contains(matchingBuildingModel.id, ignoreCase = true)
                        }

                        HorizontalDivider(color = Color(0xFF282A30), thickness = 1.dp)

                        if (scheduledClasses.isNotEmpty()) {
                            Text(
                                text = "TODAY'S CLASSES HERE:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFB3C5FF),
                                    fontWeight = FontWeight.ExtraBold
                                )
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                scheduledClasses.take(2).forEach { cl ->
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color(0xFF0C0E14))
                                            .padding(8.dp)
                                    ) {
                                        Text(
                                            text = "${cl.courseCode} (${cl.timeSlot})",
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, "Empty", tint = Color(0xFF64DCAE), modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "No classes in this sector right now.",
                                    color = Color(0xFF8D909F),
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

// Map Building model metadata
data class MapBuildingModel(
    val id: String,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float,
    val color: Color,
    val description: String
)
