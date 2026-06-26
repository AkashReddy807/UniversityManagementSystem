package com.example.universitymanagementsystem

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignupRoleScreen(navController: NavController) {
    val scrollState = rememberScrollState()
    
    // Sequential fade-in animation state
    var visibleCards by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        repeat(5) { // Header + 3 Cards + Info Section
            delay(120)
            visibleCards++
        }
    }

    // Floating background movement state
    val infiniteTransition = rememberInfiniteTransition(label = "bg_anim")
    val bgAnimOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bg_float"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .drawBehind {
                // Subtle geometric academic patterns & abstract lines (<3% opacity)
                val color = AppColors.primaryGray.copy(alpha = 0.02f)
                val strokeWidth = 1.dp.toPx()
                
                // Vertical grid lines with animation
                for (x in -40..size.width.toInt() + 40 step 64.dp.toPx().toInt()) {
                    drawLine(
                        color = color,
                        start = Offset(x.toFloat() + bgAnimOffset, 0f),
                        end = Offset(x.toFloat() + (bgAnimOffset * 0.5f), size.height),
                        strokeWidth = strokeWidth
                    )
                }

                // Abstract academic/timetable lines
                drawLine(color, Offset(0f, size.height * 0.2f), Offset(size.width, size.height * 0.3f), strokeWidth)
                drawLine(color, Offset(size.width, size.height * 0.7f), Offset(0f, size.height * 0.85f), strokeWidth)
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
                    shadowElevation = 2.dp
                ) {
                    TopAppBar(
                        title = {
                            Text(
                                "Account Creation",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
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
                // HEADER SECTION
                Spacer(Modifier.height(48.dp))
                
                AnimatedVisibility(
                    visible = visibleCards >= 1,
                    enter = fadeIn(tween(600)) + expandVertically(tween(600))
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Join the System",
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
                            "Select your profile type to begin enrollment and access university services.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                lineHeight = 22.sp,
                                fontSize = 15.sp
                            ),
                            color = AppColors.primaryGray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.widthIn(max = 340.dp)
                        )
                    }
                }

                Spacer(Modifier.height(48.dp))

                // ROLE SELECTION SECTION
                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    val roles = listOf(
                        Triple("HOD ", "Manage department schedules, faculty assignments, and operations.", R.drawable.admin),
                        Triple("Academic Faculty", "Access timetable schedules, manage attendance, and tools.", R.drawable.fac1),
                        Triple("University Student", "Register profile, view schedules, and track attendance progress.", R.drawable.student)
                    )
                    
                    roles.forEachIndexed { index, (title, desc, img) ->
                        AnimatedVisibility(
                            visible = visibleCards >= index + 2,
                            enter = fadeIn(tween(500)) + slideInVertically(tween(500)) { it / 4 }
                        ) {
                            PremiumRoleCard(
                                title = title,
                                description = desc,
                                imageRes = img,
                                onClick = {
                                    when(index) {
                                        0 -> navController.navigate(Screen.AdminSignup.route)
                                        1 -> navController.navigate(Screen.FacultySignup.route)
                                        2 -> navController.navigate(Screen.StudentSignup.route)
                                    }
                                }
                            )
                        }
                    }
                }


                Spacer(Modifier.height(48.dp))

                // BOTTOM SECTION
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "Already have an account? ",
                        color = AppColors.primaryGray,
                        fontSize = 14.sp
                    )
                    
                    var isLoginPressed by remember { mutableStateOf(false) }
                    val underlineAlpha by animateFloatAsState(if (isLoginPressed) 1f else 0.4f, label = "underline")
                    
                    Box(
                        modifier = Modifier
                            .clickable { 
                                isLoginPressed = true
                                navController.navigate(Screen.Login.route)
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
                            "Login",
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
fun PremiumRoleCard(
    title: String,
    description: String,
    imageRes: Int,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(150),
        label = "scale"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (isPressed) 12.dp else 8.dp,
                shape = RoundedCornerShape(22.dp),
                spotColor = Color.Black.copy(alpha = 0.05f),
                ambientColor = Color.Transparent,
                clip = false
            )
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = AppColors.lightBorder),
                onClick = onClick
            ),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.white),
        border = BorderStroke(1.dp, AppColors.lightBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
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

            Spacer(Modifier.width(20.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = AppColors.darkText,
                    maxLines = 1
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    description,
                    fontSize = 13.sp,
                    color = AppColors.primaryGray,
                    lineHeight = 18.sp,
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
