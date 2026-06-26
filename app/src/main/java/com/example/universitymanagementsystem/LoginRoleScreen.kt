package com.example.universitymanagementsystem

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginRoleScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    
    // Sequential fade-in animation state
    var visibleCards by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        repeat(3) {
            delay(150)
            visibleCards++
        }
    }

    // Floating background movement state (Subtle movement)
    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")
    val bgAnimOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_float"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .drawBehind {
                // Subtle timetable grid pattern & geometry lines (Opacity 2-3%)
                val color = AppColors.primaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                
                // Vertical grid lines
                for (x in -20..size.width.toInt() + 20 step 40.dp.toPx().toInt()) {
                    drawLine(
                        color = color,
                        start = Offset(x.toFloat() + bgAnimOffset, 0f),
                        end = Offset(x.toFloat() + bgAnimOffset, size.height),
                        strokeWidth = strokeWidth
                    )
                }

                // Academic geometry lines
                drawLine(color, Offset(0f, size.height * 0.1f), Offset(size.width, size.height * 0.25f), strokeWidth * 2)
                drawLine(color, Offset(size.width, size.height * 0.75f), Offset(0f, size.height * 0.9f), strokeWidth * 2)
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    color = AppColors.white,
                    border = BorderStroke(0.5.dp, AppColors.lightBorder)
                ) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "Identity Verification",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.SansSerif
                                ),
                                color = AppColors.darkText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = AppColors.darkText)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent
                        )
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(56.dp))

                // WELCOME SECTION
                Text(
                    "Welcome Back",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Serif,
                        fontSize = 32.sp,
                        letterSpacing = (-0.5).sp
                    ),
                    color = AppColors.darkText,
                    textAlign = TextAlign.Center
                )
                
                Spacer(Modifier.height(14.dp))
                
                Text(
                    "Please select your role to continue",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        lineHeight = 22.sp,
                        fontSize = 15.sp
                    ),
                    color = AppColors.primaryGray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.widthIn(max = 340.dp)
                )

                Spacer(Modifier.height(56.dp))

                // ROLE SELECTION SECTION
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AnimatedVisibility(
                        visible = visibleCards >= 1,
                        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }
                    ) {
                        PremiumRoleLoginCard(
                            title = " HOD ",
                            description = "Manage institutional schedules, faculty allocation and academic operations.",
                            imageRes = R.drawable.admin,
                            onClick = { navController.navigate(Screen.AdminLogin.route) }
                        )
                    }

                    AnimatedVisibility(
                        visible = visibleCards >= 2,
                        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }
                    ) {
                        PremiumRoleLoginCard(
                            title = "Academic Faculty",
                            description = "Access timetable schedules, attendance tracking and academic tools.",
                            imageRes = R.drawable.fac1,
                            onClick = { navController.navigate(Screen.FacultyLogin.route) }
                        )
                    }

                    AnimatedVisibility(
                        visible = visibleCards >= 3,
                        enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 3 }
                    ) {
                        PremiumRoleLoginCard(
                            title = "Enrolled Student",
                            description = "View timetable, attendance records and academic updates.",
                            imageRes = R.drawable.student,
                            onClick = { navController.navigate(Screen.StudentLogin.route) }
                        )
                    }
                }

                Spacer(Modifier.height(56.dp))

                // BOTTOM SECTION
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Need a new account? ",
                        color = AppColors.primaryGray,
                        fontSize = 14.sp
                    )
                    
                    var isSignUpPressed by remember { mutableStateOf(false) }
                    val underlineAlpha by animateFloatAsState(if (isSignUpPressed) 1f else 0.5f, label = "underline")
                    
                    Box(
                        modifier = Modifier
                            .clickable { 
                                isSignUpPressed = true
                                navController.navigate(Screen.Signup.route)
                            }
                            .padding(vertical = 4.dp)
                            .drawBehind {
                                val strokeWidth = 1.dp.toPx()
                                val y = size.height - strokeWidth
                                drawLine(
                                    color = AppColors.darkText.copy(alpha = underlineAlpha),
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = strokeWidth
                                )
                            }
                    ) {
                        Text(
                            "Sign Up",
                            color = AppColors.darkText,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                
                Spacer(Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun PremiumRoleLoginCard(
    title: String,
    description: String,
    imageRes: Int,
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(150),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = 30.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = Color.Black.copy(alpha = 0.05f),
                ambientColor = Color.Transparent,
                clip = false
            )
            .clickable(
                onClick = onClick,
                onHold = { isPressed = true },
                onRelease = { isPressed = false }
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.white),
        border = BorderStroke(1.dp, AppColors.lightBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // ROLE IMAGE CONTAINER (72dp x 72dp, 16dp radius, soft gray bg)
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(AppColors.background),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(Modifier.width(18.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = AppColors.darkText,
                    maxLines = 1,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    description,
                    fontSize = 12.sp,
                    color = AppColors.primaryGray,
                    lineHeight = 16.sp,
                    maxLines = 2
                )
            }

            Icon(
                Icons.AutoMirrored.Filled.ArrowForward,
                null,
                tint = AppColors.primaryGray.copy(alpha = 0.4f),
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// Extension to handle onHold/onRelease for the scale animation
fun Modifier.clickable(
    onClick: () -> Unit,
    onHold: () -> Unit,
    onRelease: () -> Unit
): Modifier = this.pointerInput(Unit) {
    detectTapGestures(
        onPress = {
            onHold()
            try {
                awaitRelease()
            } finally {
                onRelease()
            }
        },
        onTap = { onClick() }
    )
}
