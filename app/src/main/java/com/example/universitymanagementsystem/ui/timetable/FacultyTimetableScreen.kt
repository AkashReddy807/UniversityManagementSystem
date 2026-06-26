package com.example.universitymanagementsystem.ui.timetable

import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Assignment
import androidx.compose.material.icons.outlined.Schedule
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.universitymanagementsystem.data.model.FacultyTimetableEntry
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
fun FacultyTimetableScreen(
    navController: NavController,
    facultyName: String
) {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val viewModel: FacultyTimetableViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var isMenuOpen by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var infoDialogContent by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }
    
    var startAnimations by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(100)
        startAnimations = true
    }

    LaunchedEffect(facultyName) {
        viewModel.loadFacultyTimetable(facultyName)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle Academic patterns (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val strokeWidth = 1.dp.toPx()
                val step = 56.dp.toPx()
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }
                drawLine(gridColor, Offset(0f, size.height * 0.15f), Offset(size.width, size.height * 0.35f), strokeWidth * 2)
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
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // FACULTY INFORMATION CARD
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
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "JNTU COLLEGE OF ENGINEERING HYDERABAD",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 22.sp,
                                    color = ColorDarkText,
                                    textAlign = TextAlign.Center
                                )
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Department of Computer Science and Engineering",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = ColorPrimaryGray,
                                    textAlign = TextAlign.Center
                                )
                            )
                            Spacer(Modifier.height(16.dp))
                            Surface(
                                color = ColorCards,
                                border = BorderStroke(1.dp, ColorBorders),
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    "Faculty: $facultyName",
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = ColorDarkText
                                    )
                                )
                            }
                        }
                    }
                }

                // WEEKLY TIMETABLE
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            "Weekly Timetable",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = ColorDarkText
                            )
                        )
                        Surface(
                            color = ColorLightGray,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Faculty Schedule",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorPrimaryGray
                                )
                            )
                        }
                    }

                    // PREMIUM NEATLY ALIGNED TIMETABLE CARD
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                PremiumFacultyHeader(viewModel.timeSlots)
                                Spacer(Modifier.height(8.dp))
                                
                                viewModel.days.forEach { day ->
                                    PremiumFacultyRow(day, viewModel.timeSlots, viewModel.timetable)
                                    HorizontalDivider(color = ColorLightGray.copy(alpha = 0.5f), thickness = 0.8.dp)
                                }
                            }
                        }
                    }
                }

                // ASSIGNMENTS
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        "Current Assignments",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp,
                            color = ColorDarkText
                        )
                    )

                    val classDetails = extractClassDetails(viewModel.timetable)
                    
                    if (classDetails.isEmpty()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.Assignment, null, modifier = Modifier.size(48.dp), tint = ColorPrimaryGray.copy(alpha = 0.4f))
                            Spacer(Modifier.height(16.dp))
                            Text("No current assignments available.", color = ColorPrimaryGray)
                        }
                    } else {
                        classDetails.forEach { detail ->
                            PremiumAssignmentTile(detail)
                        }
                    }
                }
                
                Spacer(Modifier.height(40.dp))
            }
        }

        // SIDE MENU
        if (isMenuOpen) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.4f)).clickable { isMenuOpen = false }.zIndex(10f)
            )
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.75f).fillMaxHeight().zIndex(11f),
                color = ColorCards,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp).statusBarsPadding()) {
                    Text("Menu", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                    Spacer(Modifier.height(32.dp))
                    TimetableMenuItem("About Portal", Icons.Default.Info) {
                        isMenuOpen = false
                        infoDialogContent = { Text("Faculty Academic Portal v2.0", Modifier.padding(16.dp)) }
                        showInfoDialog = true
                    }
                    TimetableMenuItem("Support Hub", Icons.Default.HeadsetMic) {
                        isMenuOpen = false
                        infoDialogContent = { Text("Contact: helpdesk@university.edu", Modifier.padding(16.dp)) }
                        showInfoDialog = true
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
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) {
                        Text("Dismiss", color = ColorDarkText, fontWeight = FontWeight.Bold)
                    }
                },
                text = { infoDialogContent?.invoke() }
            )
        }
    }
}

@Composable
fun PremiumFacultyHeader(times: List<String>) {
    Row(
        modifier = Modifier
            .height(60.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .background(ColorLightGray)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Aligned Day Label - Consistent Width 140dp for more space
        Box(
            modifier = Modifier.width(140.dp).fillMaxHeight().padding(start = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                "DAY",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ColorPrimaryGray,
                    letterSpacing = 1.sp
                )
            )
        }
        times.forEach { time ->
            Text(
                time,
                modifier = Modifier.width(260.dp),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = ColorDarkText,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

@Composable
fun PremiumFacultyRow(
    day: String,
    timeSlots: List<String>,
    timetable: List<FacultyTimetableEntry>
) {
    Row(
        modifier = Modifier.height(90.dp).padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Aligned Day Column - Consistent Width 140dp
        Box(
            modifier = Modifier.width(140.dp).fillMaxHeight().padding(start = 20.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                day,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = ColorDarkText
                )
            )
        }

        var skipNext = false
        timeSlots.forEach { time ->
            if (skipNext) {
                skipNext = false
                return@forEach
            }

            val entry = timetable.firstOrNull {
                it.day.equals(day, true) && it.timeSlot.equals(time, true)
            }

            val isLabStart = entry?.twoSections == true &&
                    (time == "10:00 AM - 11:30 AM" || time == "2:00 PM - 3:30 PM")

            val cellWidth = if (isLabStart) {
                skipNext = true
                520.dp
            } else {
                260.dp
            }

            Box(
                modifier = Modifier
                    .width(cellWidth)
                    .fillMaxHeight()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (entry != null) {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(14.dp),
                        color = ColorCards,
                        border = BorderStroke(0.5.dp, ColorBorders),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = entry.subject,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                color = ColorDarkText,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Place, null, modifier = Modifier.size(12.dp), tint = ColorPrimaryGray)
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "Room ${entry.room}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray)
                                )
                            }
                            if (entry.twoSections) {
                                Spacer(Modifier.height(4.dp))
                                Surface(color = ColorLightGray, shape = CircleShape) {
                                    Text(
                                        "MERGED SESSION",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 8.sp,
                                            fontWeight = FontWeight.Black,
                                            color = ColorDarkText
                                        )
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        "No Session",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = ColorPrimaryGray.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun PremiumAssignmentTile(detail: String) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
        shape = RoundedCornerShape(18.dp),
        color = ColorCards,
        shadowElevation = 4.dp
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(ColorLightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Outlined.Schedule, null, modifier = Modifier.size(20.dp), tint = ColorPrimaryGray)
            }
            Spacer(Modifier.width(16.dp))
            Text(
                detail,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = ColorDarkText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun TimetableMenuItem(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, modifier = Modifier.size(22.dp), tint = ColorPrimaryGray)
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = ColorDarkText))
    }
}

fun extractClassDetails(
    timetable: List<FacultyTimetableEntry>
): List<String> {
    return timetable
        .distinctBy { it.subject + it.classType + it.semester + it.room }
        .map { entry ->
            val type = if (entry.twoSections) "LAB" else "Lec"
            "${entry.subject} ($type) — ${entry.classType} | Sem ${entry.semester} | Room ${entry.room}"
        }
}
