package com.example.universitymanagementsystem.ui.timetable

import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.universitymanagementsystem.data.entity.TimetableEntity
import com.example.universitymanagementsystem.viewmodel.TimetableViewModel

// EXACT PREMIUM COLOR PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)
private val ColorSuccess = Color(0xFF2E7D32)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ViewTimetableScreen(
    navController: NavController,
    semester: String,
    classType: String,
    room: String,
    department: String,
    viewModel: TimetableViewModel
) {
    var timetable by remember { mutableStateOf<List<TimetableEntity>>(emptyList()) }
    var isMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(semester, classType, room, department) {
        timetable = viewModel.getSavedTimetable(
            semester, classType, room, department
        )
    }

    val timetableByDay = timetable.groupBy { it.day }
    val subjectFaculty = timetable
        .distinctBy { it.subject }
        .associate { it.subject to it.faculty }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                val gridColor = ColorPrimaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 48.dp.toPx()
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
            Box(modifier = Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // CLASS INFORMATION CARD
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Schedule, null, modifier = Modifier.size(24.dp), tint = ColorPrimaryGray)
                                Spacer(Modifier.width(12.dp))
                                Text("Class Schedule", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                            }
                            Spacer(Modifier.height(16.dp))
                            Text(department, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = ColorDarkText))
                            Spacer(Modifier.height(6.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Semester $semester", color = ColorPrimaryGray, fontSize = 14.sp)
                                Text("Room $room", color = ColorPrimaryGray, fontSize = 14.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // WEEKLY TIMETABLE SECTION TITLE
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Weekly Timetable", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                        Spacer(Modifier.weight(1f))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ColorBorders),
                            color = ColorCards
                        ) {
                            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Lock, null, modifier = Modifier.size(14.dp), tint = ColorPrimaryGray)
                                Spacer(Modifier.width(6.dp))
                                Text("Read Only", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ColorPrimaryGray))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // PREMIUM UNIFIED TIMETABLE CARD - NEATLY ALIGNED
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                // NEAT HEADER
                                PremiumReadOnlyHeader(viewModel.timeSlots)
                                
                                viewModel.days.forEach { day ->
                                    PremiumReadOnlyDayRow(day, viewModel.timeSlots, timetableByDay)
                                    HorizontalDivider(color = ColorLightGray, thickness = 0.8.dp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // CURRICULUM & FACULTY - NEATLY ALIGNED
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(modifier = Modifier.padding(24.dp)) {
                            Text(
                                "Curriculum & Faculty", 
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                            )
                            Spacer(Modifier.height(20.dp))
                            
                            if (subjectFaculty.isEmpty()) {
                                Text("No assignments found.", color = ColorPrimaryGray, fontSize = 14.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                            } else {
                                subjectFaculty.entries.forEachIndexed { index, entry ->
                                    Row(
                                        modifier = Modifier.padding(vertical = 12.dp).fillMaxWidth(), 
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier.size(36.dp).clip(CircleShape).background(ColorLightGray), 
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${index + 1}", 
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                                            )
                                        }
                                        Spacer(Modifier.width(20.dp))
                                        
                                        // ALIGNED Subject - Faculty structure
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = entry.key, 
                                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                                            )
                                            Spacer(Modifier.height(4.dp))
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.Person, null, modifier = Modifier.size(14.dp), tint = ColorPrimaryGray)
                                                Spacer(Modifier.width(6.dp))
                                                Text(
                                                    text = entry.value.ifBlank { "Unassigned Faculty" }, 
                                                    style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Medium)
                                                )
                                            }
                                        }
                                    }
                                    if (index < subjectFaculty.size - 1) {
                                        HorizontalDivider(color = ColorLightGray, thickness = 0.5.dp, modifier = Modifier.padding(start = 56.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }

                // SIDE MENU OVERLAY
                if (isMenuOpen) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(0.4f))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { isMenuOpen = false }
                    )
                    
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxWidth(0.7f)
                            .fillMaxHeight(),
                        color = ColorCards,
                        tonalElevation = 8.dp
                    ) {
                        Column(modifier = Modifier.padding(24.dp).statusBarsPadding()) {
                            Text("Menu", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                            Spacer(Modifier.height(32.dp))
                            
                            SideMenuItem("Share Schedule", Icons.Default.Share) { isMenuOpen = false }
                            SideMenuItem("Export as PDF", Icons.Default.PictureAsPdf) { isMenuOpen = false }
                            SideMenuItem("Academic Calendar", Icons.Default.Event) { isMenuOpen = false }
                            
                            Spacer(Modifier.weight(1f))
                            Text("University Management System v1.0", style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumReadOnlyHeader(times: List<String>) {
    Row(
        modifier = Modifier
            .height(60.dp)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(ColorLightGray)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Aligned Day Label - 130dp for safety with long names
        Text(
            "DAY",
            modifier = Modifier.width(130.dp).padding(start = 24.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ColorPrimaryGray,
                letterSpacing = 1.sp
            )
        )
        times.forEach { time ->
            Text(
                time,
                modifier = Modifier.width(260.dp),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = ColorDarkText,
                    textAlign = TextAlign.Center
                )
            )
        }
    }
}

@Composable
fun PremiumReadOnlyDayRow(
    day: String,
    timeSlots: List<String>,
    timetableByDay: Map<String, List<TimetableEntity>>
) {
    Row(
        modifier = Modifier
            .height(90.dp) // Neatly sized row
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Neatly Aligned Day Name
        Box(
            modifier = Modifier.width(130.dp).fillMaxHeight().padding(start = 24.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                text = day,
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

            val entry = timetableByDay[day]?.firstOrNull { it.timeSlot == time }
            val isMergedStart = entry?.twoSections == true && 
                               (time == "10:00 AM - 11:30 AM" || time == "2:00 PM - 3:30 PM")

            val width = if (isMergedStart) {
                skipNext = true
                520.dp
            } else {
                260.dp
            }

            PremiumViewTimetableCell(width, entry?.subject ?: "No Session")
        }
    }
}

@Composable
fun SideMenuItem(text: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, modifier = Modifier.size(22.dp), tint = ColorPrimaryGray)
        Spacer(Modifier.width(16.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = ColorDarkText))
    }
}

@Composable
fun PremiumViewTimetableCell(width: androidx.compose.ui.unit.Dp, subject: String) {
    val isEmpty = subject == "No Session" || subject == "Select Subject"
    
    Box(
        modifier = Modifier
            .width(width)
            .fillMaxHeight()
            .padding(10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = RoundedCornerShape(14.dp),
            color = if (isEmpty) Color.Transparent else ColorLightGray.copy(alpha = 0.4f),
            border = if (isEmpty) null else BorderStroke(0.5.dp, ColorBorders)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (isEmpty) "No Session" else subject,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (isEmpty) FontWeight.Normal else FontWeight.Bold,
                        color = if (isEmpty) ColorPrimaryGray else ColorDarkText,
                        fontSize = if (isEmpty) 15.sp else 14.sp,
                        textAlign = TextAlign.Center
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
