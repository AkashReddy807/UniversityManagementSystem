package com.example.universitymanagementsystem

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import kotlinx.coroutines.delay

// PREMIUM STUDENT PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentHomeScreen(
    navController: NavController,
    studentName: String,
    rollNo: String,
    department: String
) {
    var isMenuOpen by remember { mutableStateOf(false) }
    var startAnimations by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        delay(100)
        startAnimations = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Very subtle academic grid pattern (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val strokeWidth = 1.dp.toPx()
                val step = 56.dp.toPx()
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().height(72.dp),
                    color = ColorLightGray.copy(alpha = 0.85f),
                    border = BorderStroke(0.5.dp, ColorBorders)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = ColorDarkText)
                        }
                        Text(
                            "University Management System",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = ColorDarkText,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Serif
                            )
                        )
                        IconButton(onClick = { isMenuOpen = !isMenuOpen }) {
                            Icon(Icons.Default.Menu, "Menu", tint = ColorDarkText)
                        }
                    }
                }
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // WELCOME STUDENT IDENTITY CARD
                item {
                    AnimatedVisibility(
                        visible = startAnimations,
                        enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 4 }
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(12.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                            color = ColorCards,
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(20.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(ColorLightGray)
                                        .border(2.dp, ColorCards, CircleShape)
                                        .shadow(4.dp, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, null, modifier = Modifier.size(32.dp), tint = ColorPrimaryGray)
                                }

                                Spacer(Modifier.width(20.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(
                                            studentName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = ColorDarkText
                                            )
                                        )
                                        Spacer(Modifier.width(8.dp))
                                        Surface(
                                            color = Color.Transparent,
                                            border = BorderStroke(1.dp, ColorBorders),
                                            shape = RoundedCornerShape(100.dp)
                                        ) {
                                            Text(
                                                "Student",
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                                style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray)
                                            )
                                        }
                                    }
                                    Text(rollNo, color = ColorPrimaryGray, fontSize = 16.sp)
                                    Text(department, color = ColorPrimaryGray, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // ACADEMIC SERVICES GRID
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Academic Services", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 22.sp))
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            PremiumFeatureCard(
                                title = "Timetable",
                                icon = Icons.Outlined.Schedule,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.StudentTimetableSelect.createRoute(department)) }
                            )
                            PremiumFeatureCard(
                                title = "Attendance",
                                icon = Icons.Outlined.TaskAlt,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.StudentAttendance.createRoute(rollNo, department)) }
                            )
                        }
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            PremiumFeatureCard(
                                title = "Biometric",
                                icon = Icons.Outlined.Fingerprint,
                                modifier = Modifier.weight(1f),
                                onClick = { navController.navigate(Screen.StudentBiometricAttendance.createRoute(rollNo, department)) }
                            )
                            PremiumFeatureCard(
                                title = "Profile",
                                icon = Icons.Outlined.Person,
                                modifier = Modifier.weight(1f),
                                onClick = { /* Navigate to Profile */ }
                            )
                        }
                    }
                }

                // STUDENT TOOLS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Student Tools", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 22.sp))
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(end = 16.dp)
                        ) {
                            items(listOf(
                                Pair("Notifications", Icons.Outlined.Notifications),
                                Pair("Calendar", Icons.Outlined.CalendarToday),
                                Pair("Library", Icons.Outlined.MenuBook),
                                Pair("Support", Icons.Outlined.HeadsetMic)
                            )) { tool ->
                                StudentToolCard(
                                    title = tool.first,
                                    icon = tool.second,
                                    onClick = { /* Action */ }
                                )
                            }
                        }
                    }
                }

                // TODAY'S OVERVIEW
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text("Today's Overview", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 22.sp))
                        
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            OverviewSummaryCard(
                                title = "Next Class",
                                mainValue = "DBMS",
                                subValue = "10:00 AM • Room G2",
                                icon = Icons.Outlined.School
                            )
                            OverviewSummaryCard(
                                title = "Attendance Overview",
                                mainValue = "92%",
                                subValue = "Classes Attended: 32 / 35",
                                icon = Icons.Outlined.TrendingUp
                            )
                            OverviewSummaryCard(
                                title = "Upcoming Activity",
                                mainValue = "System Audit",
                                subValue = "Due Tomorrow • 11:59 PM",
                                icon = Icons.Outlined.Assignment
                            )
                        }
                    }
                }

                // QUICK ACCESS BAR
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 8.dp)
                    ) {
                        items(listOf("Today's Timetable", "Attendance History", "Face Registration", "Digital Library")) { chip ->
                            Surface(
                                border = BorderStroke(1.dp, ColorBorders),
                                shape = RoundedCornerShape(100.dp),
                                color = Color.Transparent
                            ) {
                                Text(
                                    chip,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.labelMedium.copy(color = ColorPrimaryGray)
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
fun PremiumIconLayered(
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier.size(68.dp)
    ) {
        // Outer Decorative Shape (Soft Geometric)
        Surface(
            modifier = Modifier.size(68.dp),
            shape = RoundedCornerShape(20.dp),
            color = ColorLightGray,
            shadowElevation = 0.5.dp
        ) {}

        // Inner Circular Container
        Surface(
            modifier = Modifier.size(52.dp),
            shape = CircleShape,
            color = ColorCards,
            shadowElevation = 4.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(26.dp),
                    tint = ColorDarkText
                )
            }
        }
    }
}

@Composable
fun PremiumFeatureCard(
    title: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(145.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        color = ColorCards,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = if (isPressed) 2.dp else 6.dp,
        interactionSource = interactionSource
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PremiumIconLayered(icon = icon)
            Spacer(Modifier.height(12.dp))
            Text(
                title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = ColorDarkText
                )
            )
        }
    }
}

@Composable
fun StudentToolCard(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(width = 110.dp, height = 118.dp) // Adjusted height to accommodate layered icon
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        color = ColorCards,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = if (isPressed) 1.dp else 2.dp,
        border = BorderStroke(1.dp, ColorLightGray),
        interactionSource = interactionSource
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PremiumIconLayered(icon = icon, modifier = Modifier.scale(0.85f)) // Slightly scaled for tool cards
            Spacer(Modifier.height(4.dp))
            Text(
                title, 
                style = MaterialTheme.typography.labelMedium.copy(
                    color = ColorDarkText, 
                    fontWeight = FontWeight.SemiBold
                ),
                textAlign = TextAlign.Center
            )
        }
    }
}

// Extension to scale the PremiumIconLayered for smaller cards
@Composable
fun Modifier.scale(scale: Float): Modifier = graphicsLayer(scaleX = scale, scaleY = scale)

@Composable
fun OverviewSummaryCard(
    title: String,
    mainValue: String,
    subValue: String,
    icon: ImageVector
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ColorCards,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp,
        border = BorderStroke(1.dp, ColorLightGray)
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(ColorLightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = ColorDarkText, modifier = Modifier.size(24.dp))
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title, color = ColorPrimaryGray, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                Text(mainValue, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                Text(subValue, color = ColorPrimaryGray, fontSize = 13.sp)
            }
        }
    }
}
