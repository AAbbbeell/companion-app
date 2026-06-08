package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.SubcomposeAsyncImage
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onDismiss: () -> Unit) {
    // Basic animation states
    var logoScaled by remember { mutableStateOf(false) }
    var textAlpha by remember { mutableStateOf(0f) }
    val loadingProgress = remember { Animatable(0f) }

    // Glow aura breathe animation
    val infiniteTransition = rememberInfiniteTransition(label = "glowPulse")
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowScale"
    )
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.25f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowAlpha"
    )

    // Slowly rotating outer accent ring
    val currentRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "logoRotation"
    )

    // Run animations sequentially
    LaunchedEffect(Unit) {
        logoScaled = true
        delay(200)
        textAlpha = 1f
        // Smooth linear fill of our loading track
        loadingProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 2400, easing = LinearEasing)
        )
        onDismiss()
    }

    val logoScaleMultiplier by animateFloatAsState(
        targetValue = if (logoScaled) 1f else 0.85f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "logoScale"
    )

    val slideOffsetY by animateDpAsState(
        targetValue = if (logoScaled) 0.dp else 40.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "slideOffsetY"
    )

    val softTextAlpha by animateFloatAsState(
        targetValue = textAlpha,
        animationSpec = tween(1200, easing = EaseOutCubic),
        label = "textAlpha"
    )

    // High fidelity dark slate mesh background
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0C0E14), // Surface Lowest
                        Color(0xFF111319), // Base Surface
                        Color(0xFF191B22)  // Surface Low
                    )
                )
            )
            .clickable { onDismiss() }, // Enable micro-click default skip transition
        contentAlignment = Alignment.Center
    ) {
        // Glowing Aura Radial Gradient background layer
        Box(
            modifier = Modifier
                .size(320.dp)
                .scale(glowScale)
                .alpha(glowAlpha)
                .blur(70.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF1A4FBD), // Primary Deep Blue accent
                            Color(0xFF1CA47A), // Teal accent
                            Color.Transparent
                        )
                    )
                )
        )

        // Middle logo content
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
                .offset(y = slideOffsetY)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(210.dp)
                    .scale(logoScaleMultiplier)
            ) {
                // Rotating dashed track ring
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 2.dp.toPx()
                    val dashPathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(
                        intervals = floatArrayOf(25f, 25f),
                        phase = currentRotation * 2.5f
                    )
                    drawCircle(
                        color = Color(0xFF64DCAE).copy(alpha = 0.35f),
                        radius = size.minDimension / 2f - 4.dp.toPx(),
                        style = Stroke(
                            width = strokeWidth,
                            pathEffect = dashPathEffect
                        )
                    )
                }

                // Inner static/spring logo card
                Box(
                    modifier = Modifier
                        .size(165.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF15181F))
                        .border(1.dp, Color(0xFF282A30), RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Main Logo Image with solid Vector Fallback
                    SubcomposeAsyncImage(
                        model = "https://lh3.googleusercontent.com/aida-public/AB6AXuDC5K1WV5ntW_Fyuc2MkGI--3J6DGkBr_KVxv0E7mkyEndLSF_Q8cl_EqAId5JV8rjmdUy3QTnm5Xr3QzJWGRhGjwKcKmv30sDLfpxiT_UNyXnJWFcr2a1UVsN6e5p4N2GGrxjXoHoxNY4ygc9QfXoA62-wVT8F3kpSDxgXtIf3r1yu19UDtwAMy1fPm_xfBqxTqEWvUXXwlVGNIYhl8nh8RbSu1rCnmKC4f1-9jN0KlNzDZXZotz7hZqkplNj-N7215wLlY8-gdyrO",
                        contentDescription = "Smart Campus Logo",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        contentScale = ContentScale.Fit,
                        error = {
                            // Custom vector icon fallback block
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = "Graduation Cap Logo Fallback",
                                tint = Color(0xFF64DCAE),
                                modifier = Modifier.size(90.dp)
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Branding Section with fade-in text
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.alpha(softTextAlpha)
            ) {
                Text(
                    text = "Smart Campus",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = (-0.5).sp
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Companion",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64DCAE), // Bright Teal
                        letterSpacing = (-0.2).sp
                    ),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Modern linear loading indicator
            Box(
                modifier = Modifier
                    .width(160.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFF1E1F26))
                    .alpha(softTextAlpha)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(loadingProgress.value)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1CA47A), Color(0xFF64DCAE))
                            )
                        )
                )
            }
        }

        // Footer block positioned elegantly at the bottom
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 48.dp)
                .alpha(softTextAlpha)
        ) {
            Text(
                text = "ACADEMIC EXCELLENCE THROUGH EFFICIENCY",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFC3C6D5).copy(alpha = 0.65f),
                    letterSpacing = 1.6.sp
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(Color(0xFF191B22))
                    .padding(vertical = 4.dp, horizontal = 12.dp)
            ) {
                Text(
                    text = "v1.0.0",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF8D909F)
                    )
                )
            }
        }
    }
}
