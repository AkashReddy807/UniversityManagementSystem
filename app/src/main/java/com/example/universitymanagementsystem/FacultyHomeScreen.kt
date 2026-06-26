package com.example.universitymanagementsystem

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.universitymanagementsystem.viewmodel.FacultySessionViewModel
import kotlinx.coroutines.delay

// PREMIUM REDESIGN PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyHomeScreen(
    navController: NavController,
    sessionViewModel: FacultySessionViewModel
) {
    val context = LocalContext.current
    val faculty by sessionViewModel.faculty.collectAsState()

    val facultyName = faculty.name
    val department = faculty.department
    val email = faculty.email

    var isMenuOpen by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var dialogTitle by remember { mutableStateOf("") }
    var dialogMessage by remember { mutableStateOf("") }
    
    // Animation entry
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
                // Subtle Academic Timetable Grid (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val strokeWidth = 1.dp.toPx()
                val step = 56.dp.toPx()
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }
                drawLine(gridColor, Offset(0f, size.height * 0.2f), Offset(size.width, size.height * 0.4f), strokeWidth * 2)
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // PREMIUM FIXED HEADER (72dp)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // PREMIUM WELCOME CARD
                AnimatedVisibility(
                    visible = startAnimations,
                    enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { it / 4 }
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Box(modifier = Modifier.padding(20.dp)) {
                            // STATUS BADGE
                            Surface(
                                modifier = Modifier.align(Alignment.TopEnd),
                                color = ColorCards,
                                border = BorderStroke(1.dp, ColorBorders),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    "Faculty",
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ColorPrimaryGray)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                // PROFILE IMAGE
                                Surface(
                                    modifier = Modifier.size(60.dp),
                                    shape = CircleShape,
                                    color = ColorLightGray,
                                    shadowElevation = 4.dp
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.Person, null, modifier = Modifier.size(32.dp), tint = ColorPrimaryGray)
                                    }
                                }

                                Spacer(Modifier.width(16.dp))

                                Column {
                                    Text(
                                        facultyName,
                                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp, color = ColorDarkText)
                                    )
                                    Text(
                                        department,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Medium, fontSize = 16.sp)
                                    )
                                    Text(
                                        email,
                                        style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray.copy(alpha = 0.6f), fontSize = 15.sp)
                                    )
                                }
                            }
                        }
                    }
                }

                // WORKSPACE SECTION
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "Workspace",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 22.sp)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FacultyFeatureTile(
                            label = "Timetable",
                            icon = Icons.Outlined.Schedule,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate(Screen.FacultyTimetable.createRoute(facultyName))
                        }
                        FacultyFeatureTile(
                            label = "Attendance",
                            icon = Icons.Outlined.TaskAlt,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate(Screen.FacultyAttendance.createRoute(facultyName, department))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        FacultyFeatureTile(
                            label = "Biometric",
                            icon = Icons.Outlined.Fingerprint,
                            modifier = Modifier.weight(1f)
                        ) {
                            navController.navigate(Screen.Biometric.createRoute(facultyName, department))
                        }
                        FacultyFeatureTile(
                            label = "Students",
                            icon = Icons.Outlined.Groups,
                            modifier = Modifier.weight(1f)
                        ) {
                            Toast.makeText(context, "Student List coming soon", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                // QUICK ACTIONS
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "Quick Actions",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 22.sp)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FacultyQuickActionTile("Notifications", Icons.Outlined.Notifications, Modifier.weight(1f))
                        FacultyQuickActionTile("Calendar", Icons.Outlined.CalendarToday, Modifier.weight(1f))
                        FacultyQuickActionTile("Library", Icons.Outlined.MenuBook, Modifier.weight(1f))
                        FacultyQuickActionTile("Support", Icons.Outlined.HeadsetMic, Modifier.weight(1f))
                    }
                }

                // TODAY'S OVERVIEW
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "Today's Overview",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 22.sp)
                    )
                    FacultyOverviewTile("Next Class", "Software Engineering - Room 302", "10:00 AM", Icons.Outlined.Schedule)
                    FacultyOverviewTile("Pending Attendance", "2 Classes remaining to verify", "", Icons.Outlined.FactCheck)
                    FacultyOverviewTile("Announcements", "Campus placement drive on Monday", "", Icons.Outlined.Campaign)
                }

                // BOTTOM ACTION BAR
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = { navController.navigate(Screen.FacultyTimetable.createRoute(facultyName)) },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorLightGray),
                        border = BorderStroke(1.dp, ColorBorders)
                    ) {
                        Text("View Timetable", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = ColorDarkText)
                    }
                    Button(
                        onClick = { navController.navigate(Screen.FacultyAttendance.createRoute(facultyName, department)) },
                        modifier = Modifier.weight(1f).height(52.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text("Take Attendance", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.White)
                    }
                }
            }
        }

        // SIDE MENU
        if (isMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(0.4f))
                    .clickable { isMenuOpen = false }
                    .zIndex(10f)
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxWidth(0.75f)
                    .fillMaxHeight()
                    .zIndex(11f),
                color = ColorCards,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp).statusBarsPadding()) {
                    Text("Menu", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                    Spacer(Modifier.height(32.dp))

                    FacultyDrawerMenuTile("Home Dashboard", Icons.Outlined.Home) { isMenuOpen = false }
                    FacultyDrawerMenuTile("About System", Icons.Outlined.Info) { 
                        isMenuOpen = false
                        dialogTitle = "About"
                        dialogMessage = "University Management System v2.1\nRedesigned Enterprise Edition"
                        showInfoDialog = true
                    }
                    FacultyDrawerMenuTile("Contact Support", Icons.Outlined.ContactSupport) { 
                        isMenuOpen = false
                        dialogTitle = "Support"
                        dialogMessage = "Faculty Support Line:\nsupport@university.edu\nExt: 4402"
                        showInfoDialog = true
                    }
                    FacultyDrawerMenuTile("Logout", Icons.AutoMirrored.Outlined.Logout) { 
                        isMenuOpen = false
                        sessionViewModel.clear()
                        navController.navigate(Screen.Home.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                    
                    Spacer(Modifier.weight(1f))
                    Text("University Management System v1.0", style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray))
                }
            }
        }

        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                containerColor = ColorCards,
                shape = RoundedCornerShape(24.dp),
                title = { Text(dialogTitle, fontWeight = FontWeight.Bold) },
                text = { Text(dialogMessage) },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) {
                        Text("Close", color = ColorDarkText, fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    }
}

@Composable
fun FacultyFeatureTile(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(150.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .shadow(8.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
        color = ColorCards,
        shape = RoundedCornerShape(22.dp),
        interactionSource = interactionSource
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(60.dp),
                shape = CircleShape,
                color = ColorLightGray.copy(alpha = 0.5f),
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, modifier = Modifier.size(30.dp), tint = ColorPrimaryGray)
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 16.sp))
        }
    }
}

@Composable
fun FacultyQuickActionTile(label: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.height(100.dp),
        color = ColorCards,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.5.dp, ColorBorders)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, modifier = Modifier.size(24.dp), tint = ColorPrimaryGray)
            Spacer(Modifier.height(12.dp))
            Text(label, style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Bold))
        }
    }
}

@Composable
fun FacultyOverviewTile(title: String, desc: String, time: String, icon: ImageVector) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ColorCards,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.5.dp, ColorBorders.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, modifier = Modifier.size(24.dp), tint = ColorPrimaryGray)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ColorPrimaryGray))
                Text(desc, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold, color = ColorDarkText))
            }
            if (time.isNotEmpty()) {
                Text(time, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold, color = ColorPrimaryGray))
            }
        }
    }
}

@Composable
fun FacultyDrawerMenuTile(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, modifier = Modifier.size(22.dp), tint = ColorPrimaryGray)
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = ColorDarkText))
    }
}
