package com.example.ui.screens

import androidx.compose.animation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.viewmodel.BottomTab
import com.example.ui.viewmodel.CampusViewModel
import java.util.*

@Composable
fun HomeScreen(viewModel: CampusViewModel) {
    val userName by viewModel.userName.collectAsState()
    val allSchedules by viewModel.allClassSchedules.collectAsState()
    val allAnnouncements by viewModel.allAnnouncements.collectAsState()
    val userInitials by viewModel.userInitials.collectAsState()

    // Filter today's classes (Tuesday index 1)
    val todaysClasses = allSchedules.filter { it.dayOfWeek == 1 }
    val doneCount = todaysClasses.count { it.status == "DONE" }
    val totalCount = todaysClasses.size
    val completionPercent = if (totalCount > 0) (doneCount.toFloat() / totalCount) else 0.0f

    val nextClass = todaysClasses.firstOrNull { it.status == "IN PROGRESS" || it.status == "UPCOMING" }
    val pinnedNotice = allAnnouncements.firstOrNull { it.isPinned }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111319))
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming App Bar Content
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Good afternoon,",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = Color(0xFF8D909F),
                            fontWeight = FontWeight.Medium
                        )
                    )
                    Text(
                        text = "$userName!",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            letterSpacing = (-0.5).sp
                        )
                    )
                }

                // Initial Avatar Bubble
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(Color(0xFF1A4FBD))
                        .clickable { viewModel.setActiveTab(BottomTab.MORE) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = userInitials,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    )
                }
            }
        }

        // Daily Progress Dashboard card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1F26)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFF282A30), RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Tuesday Progress",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFF003827))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${todaysClasses.size} Classes Today",
                                color = Color(0xFF64DCAE),
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = "You have completed $doneCount of $totalCount classes today!",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = Color(0xFFC3C6D5)
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { completionPercent },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF64DCAE),
                        trackColor = Color(0xFF434653)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${(completionPercent * 100).toInt()}% Done",
                            color = Color(0xFF64DCAE),
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        // Quick Stats Row (Next Lecture & Library Status)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Next Class Widget box
                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E1F26))
                        .border(1.dp, Color(0xFF282A30), RoundedCornerShape(14.dp))
                        .clickable { viewModel.setActiveTab(BottomTab.SCHEDULE) }
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "NEXT CLASS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFB3C5FF),
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        if (nextClass != null) {
                            Text(
                                text = nextClass.courseCode,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = nextClass.courseName,
                                color = Color(0xFFC3C6D5),
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, "Room", tint = Color(0xFF64DCAE), modifier = Modifier.size(11.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = nextClass.location,
                                    color = Color(0xFF64DCAE),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        } else {
                            Text(
                                text = "All Done!",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Enjoy your evening",
                                color = Color(0xFF8D909F),
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Library Widget box
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF1E1F26))
                        .border(1.dp, Color(0xFF282A30), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "LIBRARY STATUS",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color(0xFFFFDF9F),
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "OPEN",
                            color = Color(0xFF64DCAE),
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Closes 11:00 PM",
                            color = Color(0xFFC3C6D5),
                            fontSize = 11.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Speed, "Cap", tint = Color(0xFF8D909F), modifier = Modifier.size(11.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Low Traffic",
                                color = Color(0xFF8D909F),
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // Active Notice Board Bullet Pinned Card
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ACTIVE ALERT NOTICE",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF8D909F),
                        letterSpacing = 1.sp
                    )
                )

                if (pinnedNotice != null) {
                    PinnedCard(
                        announcement = pinnedNotice,
                        onClick = { viewModel.setActiveTab(BottomTab.ANNOUNCEMENTS) }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF1E1F26))
                            .border(1.dp, Color(0xFF282A30), RoundedCornerShape(14.dp))
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No active priority alerts at this time.", color = Color(0xFF8D909F), fontSize = 13.sp)
                    }
                }
            }
        }

        // Beautiful visual gallery slide
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1507842217343-583bb7270b66?w=600&auto=format&fit=crop",
                    contentDescription = "Campus Gallery",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
                Text(
                    text = "Discover quiet study lounges in Building B Level 3",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
