package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.CampusViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: CampusViewModel,
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier
) {
    val loginError by viewModel.loginError.collectAsState()
    val signupError by viewModel.signupError.collectAsState()

    var isLoginMode by remember { mutableStateOf(true) }

    // Form Field States
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var fullName by remember { mutableStateOf("") }
    var studentId by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    // Clear errors when switching modes
    LaunchedEffect(isLoginMode) {
        viewModel.clearLoginError()
        viewModel.clearSignupError()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0F1115)) // Match the rich background from SplashScreen
    ) {
        // Aesthetic Dark Space Glow Effects
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF13161C),
                            Color(0xFF090A0C)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp)
                .navigationBarsPadding()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Upper Logo & Branding Header
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF15181F))
                    .border(1.dp, Color(0xFF282A30), RoundedCornerShape(20.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.School,
                    contentDescription = "Campus Companion Logo",
                    tint = Color(0xFF64DCAE),
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CAMPUS COMPANION",
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = if (isLoginMode) "Welcome back! Login to continue" else "Create an account to join your campus",
                fontSize = 14.sp,
                color = Color(0xFF8B949E),
                modifier = Modifier.padding(top = 4.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Custom Toggle Tab Segment
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF15181F))
                    .padding(4.dp)
            ) {
                // Login Tab
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (isLoginMode) Color(0xFF1E222B) else Color.Transparent)
                        .clickable { isLoginMode = true }
                        .testTag("login_mode_tab")
                ) {
                    Text(
                        text = "Sign In",
                        color = if (isLoginMode) Color(0xFF64DCAE) else Color(0xFF8B949E),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                // Register Tab
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (!isLoginMode) Color(0xFF1E222B) else Color.Transparent)
                        .clickable { isLoginMode = false }
                        .testTag("signup_mode_tab")
                ) {
                    Text(
                        text = "Sign Up",
                        color = if (!isLoginMode) Color(0xFF64DCAE) else Color(0xFF8B949E),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Inputs Form Container Card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF13151A)
                ),
                shape = RoundedCornerShape(18.dp),
                border = BoxBorder(1.dp, Color(0xFF1C1E24)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                ) {
                    // Username Input (Required in both)
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        label = { Text("Username") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Person,
                                contentDescription = "Username Lock Icon",
                                tint = Color(0xFF8B949E)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64DCAE),
                            unfocusedBorderColor = Color(0xFF282A30),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFF64DCAE),
                            unfocusedLabelColor = Color(0xFF8B949E)
                        ),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("username_input")
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Animated Extra Signup Fields
                    AnimatedVisibility(
                        visible = !isLoginMode,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column {
                            // Full Name Input
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Face,
                                        contentDescription = "Full Name Icon",
                                        tint = Color(0xFF8B949E)
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF64DCAE),
                                    unfocusedBorderColor = Color(0xFF282A30),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = Color(0xFF64DCAE),
                                    unfocusedLabelColor = Color(0xFF8B949E)
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("fullname_input")
                            )

                            Spacer(modifier = Modifier.height(16.dp))

                            // Student ID Input
                            OutlinedTextField(
                                value = studentId,
                                onValueChange = { studentId = it },
                                label = { Text("Student ID (e.g., EE-20512)") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Badge,
                                        contentDescription = "Student Ident Icon",
                                        tint = Color(0xFF8B949E)
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color(0xFF64DCAE),
                                    unfocusedBorderColor = Color(0xFF282A30),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedLabelColor = Color(0xFF64DCAE),
                                    unfocusedLabelColor = Color(0xFF8B949E)
                                ),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Next
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("student_id_input")
                            )

                            Spacer(modifier = Modifier.height(16.dp))
                        }
                    }

                    // Password Input (Required in both)
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Security Lock Icon",
                                tint = Color(0xFF8B949E)
                            )
                        },
                        trailingIcon = {
                            IconButton(
                                onClick = { passwordVisible = !passwordVisible },
                                modifier = Modifier.testTag("toggle_password_visibility")
                            ) {
                                Icon(
                                    imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle password visibility",
                                    tint = Color(0xFF8B949E)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF64DCAE),
                            unfocusedBorderColor = Color(0xFF282A30),
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFF64DCAE),
                            unfocusedLabelColor = Color(0xFF8B949E)
                        ),
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("password_input")
                    )
                }
            }

            // Interactive Flow Error Messages
            val activeError = if (isLoginMode) loginError else signupError
            if (activeError != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2D161B))
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Error message banner icon",
                        tint = Color(0xFFF85149),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = activeError!!,
                        color = Color(0xFFF85149),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Main submission action button
            Button(
                onClick = {
                    focusManager.clearFocus()
                    isSubmitting = true
                    if (isLoginMode) {
                        viewModel.login(username, password) { success ->
                            isSubmitting = false
                            if (success) onAuthSuccess()
                        }
                    } else {
                        viewModel.signup(username, password, fullName, studentId) { success ->
                            isSubmitting = false
                            if (success) {
                                onAuthSuccess()
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("auth_submit_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent
                ),
                contentPadding = PaddingValues()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFF1CA47A), Color(0xFF64DCAE))
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isSubmitting) {
                        CircularProgressIndicator(
                            color = Color(0xFF0F1115),
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text(
                            text = if (isLoginMode) "Sign In" else "Create Account",
                            color = Color(0xFF0F1115),
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Text Assist Link
            Text(
                text = if (isLoginMode) "New student? Create an account" else "Already registered? Login to account",
                fontSize = 13.sp,
                color = Color(0xFF64DCAE),
                modifier = Modifier
                    .clickable { isLoginMode = !isLoginMode }
                    .padding(8.dp)
                    .testTag("toggle_mode_text_button")
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Supabase Integrator Panel / Indicator
            val isConfigured = viewModel.isSupabaseConfigured
            var showSqlGuide by remember { mutableStateOf(false) }
            val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isConfigured) Color(0xFF10261E) else Color(0xFF14161C)
                ),
                shape = RoundedCornerShape(16.dp),
                border = BoxBorder(1.dp, if (isConfigured) Color(0xFF1B4E3E) else Color(0xFF22242B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isConfigured) Icons.Default.CloudQueue else Icons.Default.Storage,
                            contentDescription = "Supabase API Connection Status Icon",
                            tint = if (isConfigured) Color(0xFF64DCAE) else Color(0xFF8B949E),
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isConfigured) "Supabase Connected" else "Supabase Local Sandbox Mode",
                            color = if (isConfigured) Color(0xFF64DCAE) else Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isConfigured) {
                            "Status active. All database storage (profiles and class schedules) synchronizes instantly with your Cloud Supabase database."
                        } else {
                            "Profiles, schedules, and courses are saved locally in on-device SQLite. Register URL & API Keys in AI Studio secrets to upgrade to sync!"
                        },
                        fontSize = 12.sp,
                        color = Color(0xFF8B949E),
                        lineHeight = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Show Supabase Setup & SQL tables",
                        color = Color(0xFF64DCAE),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .clickable { showSqlGuide = !showSqlGuide }
                            .padding(vertical = 4.dp)
                    )

                    AnimatedVisibility(visible = showSqlGuide) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                        ) {
                            Text(
                                text = "Run this script in your Supabase SQL Editor to prepare profiles and class_schedules tables:",
                                fontSize = 11.sp,
                                color = Color(0xFF8B949E),
                                lineHeight = 14.sp
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            val sqlScript = """
CREATE TABLE public.profiles (
    username text PRIMARY KEY,
    full_name text NOT NULL,
    student_id text NOT NULL,
    initials text NOT NULL
);

CREATE TABLE public.class_schedules (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    course_code text NOT NULL,
    course_name text NOT NULL,
    professor text NOT NULL,
    time_slot text NOT NULL,
    location text NOT NULL,
    day_of_week int4 NOT NULL,
    status text NOT NULL,
    progress float4 NOT NULL,
    username text NOT NULL
);

ALTER TABLE public.profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE public.class_schedules ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Allow public read/write access for demonstration" 
ON public.profiles FOR ALL USING (true);

CREATE POLICY "Allow public read/write access for demonstration" 
ON public.class_schedules FOR ALL USING (true);
                            """.trimIndent()

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF0F1115))
                                    .padding(10.dp)
                            ) {
                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "SUPABASE SQL SCHEMA",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF8B949E)
                                        )

                                        IconButton(
                                            onClick = {
                                                clipboardManager.setText(androidx.compose.ui.text.AnnotatedString(sqlScript))
                                            },
                                            modifier = Modifier.size(20.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ContentCopy,
                                                contentDescription = "Copy SQL",
                                                tint = Color(0xFF64DCAE),
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    Text(
                                        text = sqlScript,
                                        fontSize = 9.sp,
                                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                                        color = Color(0xFF64DCAE),
                                        lineHeight = 12.sp,
                                        maxLines = 15,
                                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "1. Open your Supabase Dashboard.\n2. Paste the URL & Anon key into the AI Studio Secrets panel.\n3. Make sure to update the application properties.",
                                fontSize = 11.sp,
                                color = Color(0xFF8B949E),
                                lineHeight = 16.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

private fun BoxBorder(width: androidx.compose.ui.unit.Dp, color: Color) = 
    androidx.compose.foundation.BorderStroke(width, color)
