package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.EaseInQuad
import androidx.compose.animation.core.EaseOutQuad
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.BottomTab
import com.example.ui.viewmodel.CampusViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainAppScreen(viewModel: CampusViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF111319)),
        bottomBar = {
            // Elegant M3 Navigation Bar with Navigation indicators
            NavigationBar(
                containerColor = Color(0xFF111319),
                tonalElevation = 8.dp,
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
            ) {
                // Home Tab
                NavigationBarItem(
                    selected = activeTab == BottomTab.HOME,
                    onClick = { viewModel.setActiveTab(BottomTab.HOME) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Home"
                        )
                    },
                    label = { Text("Home", fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00174A),
                        selectedTextColor = Color(0xFF64DCAE),
                        indicatorColor = Color(0xFFFFDF9F), // Gorgeous amber pill highlight
                        unselectedIconColor = Color(0xFF8D909F),
                        unselectedTextColor = Color(0xFF8D909F)
                    )
                )

                // Map Tab
                NavigationBarItem(
                    selected = activeTab == BottomTab.MAP,
                    onClick = { viewModel.setActiveTab(BottomTab.MAP) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Map,
                            contentDescription = "Map"
                        )
                    },
                    label = { Text("Map", fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00174A),
                        selectedTextColor = Color(0xFF64DCAE),
                        indicatorColor = Color(0xFFFFDF9F),
                        unselectedIconColor = Color(0xFF8D909F),
                        unselectedTextColor = Color(0xFF8D909F)
                    )
                )

                // Schedule Tab
                NavigationBarItem(
                    selected = activeTab == BottomTab.SCHEDULE,
                    onClick = { viewModel.setActiveTab(BottomTab.SCHEDULE) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Schedule"
                        )
                    },
                    label = { Text("Schedule", fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00174A),
                        selectedTextColor = Color(0xFF64DCAE),
                        indicatorColor = Color(0xFFFFDF9F),
                        unselectedIconColor = Color(0xFF8D909F),
                        unselectedTextColor = Color(0xFF8D909F)
                    )
                )

                // Announcements Tab
                NavigationBarItem(
                    selected = activeTab == BottomTab.ANNOUNCEMENTS,
                    onClick = { viewModel.setActiveTab(BottomTab.ANNOUNCEMENTS) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = "Announcements"
                        )
                    },
                    label = { Text("Updates", fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00174A),
                        selectedTextColor = Color(0xFF64DCAE),
                        indicatorColor = Color(0xFFFFDF9F),
                        unselectedIconColor = Color(0xFF8D909F),
                        unselectedTextColor = Color(0xFF8D909F)
                    )
                )

                // More Tab
                NavigationBarItem(
                    selected = activeTab == BottomTab.MORE,
                    onClick = { viewModel.setActiveTab(BottomTab.MORE) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Menu,
                            contentDescription = "More"
                        )
                    },
                    label = { Text("More", fontSize = 10.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color(0xFF00174A),
                        selectedTextColor = Color(0xFF64DCAE),
                        indicatorColor = Color(0xFFFFDF9F),
                        unselectedIconColor = Color(0xFF8D909F),
                        unselectedTextColor = Color(0xFF8D909F)
                    )
                )
            }
        },
        contentWindowInsets = WindowInsets.safeDrawing // Notch protection built-in
    ) { innerPadding ->
        // Animated Swapping of Screens
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(Color(0xFF111319))
        ) {
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(220, easing = EaseOutQuad)) + 
                     slideInHorizontally(animationSpec = tween(220, easing = EaseOutQuad), initialOffsetX = { 40 })
                    ).togetherWith(
                     fadeOut(animationSpec = tween(180, easing = EaseInQuad))
                    )
                },
                label = "ScreenSwitchAnimation"
            ) { targetTab ->
                when (targetTab) {
                    BottomTab.HOME -> HomeScreen(viewModel = viewModel)
                    BottomTab.MAP -> MapScreen(viewModel = viewModel)
                    BottomTab.SCHEDULE -> ScheduleScreen(viewModel = viewModel)
                    BottomTab.ANNOUNCEMENTS -> AnnouncementsScreen(viewModel = viewModel)
                    BottomTab.MORE -> MoreScreen(viewModel = viewModel)
                }
            }
        }
    }
}
