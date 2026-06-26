package com.example.universitymanagementsystem.ui.attendance

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.model.AttendanceDetail
import com.example.universitymanagementsystem.data.model.AttendanceSummary
import com.example.universitymanagementsystem.viewmodel.StudentAttendanceViewModel
import com.example.universitymanagementsystem.viewmodel.StudentAttendanceVMFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// PREMIUM ERP PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentAttendanceScreen(
    navController: NavController,
    roll: String,
    department: String
) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    val viewModel: StudentAttendanceViewModel = viewModel(
        factory = StudentAttendanceVMFactory(db.attendanceDao())
    )

    val summary by viewModel.summary.collectAsState()
    val details by viewModel.details.collectAsState()
    
    var showHistorySheet by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf("") }
    var selectedFaculty by remember { mutableStateOf("") }
    var studentName by remember { mutableStateOf("Student") }

    var isMenuOpen by remember { mutableStateOf(false) }
    var startAnimations by remember { mutableStateOf(false) }

    LaunchedEffect(roll) {
        viewModel.loadAttendance(roll)
        scope.launch {
            val s = db.studentDao().getStudentByRoll(roll)
            if (s != null) studentName = s.name
        }
        delay(100)
        startAnimations = true
    }

    val totalAttended = summary.sumOf { it.attended }
    val totalClasses = summary.sumOf { it.total }
    val overallPercentage = if (totalClasses > 0) (totalAttended * 100 / totalClasses) else 0
    val attendanceStatus = when {
        overallPercentage >= 90 -> "Excellent"
        overallPercentage >= 75 -> "Good"
        overallPercentage >= 50 -> "Average"
        else -> "Low"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle Academic Grid pattern (2-3% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.025f)
                val step = 56.dp.toPx()
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), 1.dp.toPx())
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), 1.dp.toPx())
                }
                // Abstract geometric line
                drawLine(gridColor, Offset(0f, size.height * 0.15f), Offset(size.width, size.height * 0.35f), 2.dp.toPx())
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // PAGE HEADER
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Attendance",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = ColorDarkText
                            )
                        )
                        Text(
                            "Track your subject-wise attendance and academic progress.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                // STUDENT PROFILE CARD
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
                            Box(modifier = Modifier.padding(20.dp)) {
                                // STATUS BADGE
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd),
                                    color = ColorCards,
                                    border = BorderStroke(1.dp, ColorBorders),
                                    shape = RoundedCornerShape(100.dp)
                                ) {
                                    Text(
                                        attendanceStatus,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = ColorPrimaryGray,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        modifier = Modifier.size(60.dp),
                                        shape = CircleShape,
                                        color = ColorLightGray,
                                        shadowElevation = 2.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Person, null, modifier = Modifier.size(36.dp), tint = ColorPrimaryGray)
                                        }
                                    }

                                    Spacer(Modifier.width(16.dp))

                                    Column {
                                        Text(
                                            studentName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = ColorDarkText
                                            )
                                        )
                                        Text(roll, color = ColorPrimaryGray, fontSize = 16.sp)
                                        Text(department, color = ColorPrimaryGray, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }


                // SECTION TITLE
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            "Course Attendance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = ColorDarkText
                            )
                        )
                        Text(
                            "${summary.size} Subjects",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (summary.isEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Outlined.CheckCircle, null, modifier = Modifier.size(64.dp), tint = ColorPrimaryGray.copy(alpha = 0.4f))
                            Spacer(Modifier.height(16.dp))
                            Text("No attendance records available.", color = ColorPrimaryGray, fontWeight = FontWeight.Medium)
                        }
                    }
                } else {
                    items(summary) { item ->
                        PremiumSubjectAttendanceCard(item) {
                            selectedSubject = item.subject
                            selectedFaculty = item.faculty
                            viewModel.loadDetails(roll, item.subject, item.faculty)
                            showHistorySheet = true
                        }
                    }
                }

                // SUMMARY FOOTER CARD
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ColorCards,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Attendance Summary", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                            HorizontalDivider(color = ColorLightGray, thickness = 0.5.dp)
                            SummaryStatRow("Total Subjects", summary.size.toString())
                            SummaryStatRow("Overall Percentage", "$overallPercentage%")
                            SummaryStatRow("Last Updated", "Today")
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }

    if (showHistorySheet) {
        AttendanceHistoryBottomSheet(
            subject = selectedSubject,
            faculty = selectedFaculty,
            details = details,
            onDismiss = { showHistorySheet = false }
        )
    }
}

@Composable
fun PremiumSubjectAttendanceCard(
    item: AttendanceSummary,
    onViewHistory: () -> Unit
) {
    val percentage = if (item.total > 0) (item.attended * 100 / item.total) else 0

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
        color = ColorCards,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(item.subject, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ColorDarkText))
                    Text("Faculty: ${item.faculty}", fontSize = 15.sp, color = ColorPrimaryGray)
                    Text("Classes: ${item.total}", fontSize = 15.sp, color = ColorPrimaryGray)
                }
                
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
                    CircularProgressIndicator(
                        progress = { percentage / 100f },
                        modifier = Modifier.fillMaxSize(),
                        color = ColorPrimaryGray,
                        strokeWidth = 6.dp,
                        trackColor = ColorLightGray,
                        strokeCap = StrokeCap.Round
                    )
                    Text(
                        text = "$percentage%",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = ColorDarkText
                    )
                }
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.attended} / ${item.total} Classes",
                    fontSize = 15.sp,
                    color = ColorPrimaryGray,
                    fontWeight = FontWeight.Medium
                )
                
                OutlinedButton(
                    onClick = onViewHistory,
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ColorBorders),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorDarkText)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("View History", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryStatRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = ColorPrimaryGray, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(value, fontWeight = FontWeight.SemiBold, color = ColorDarkText, fontSize = 15.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceHistoryBottomSheet(
    subject: String,
    faculty: String,
    details: List<AttendanceDetail>,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ColorCards,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        tonalElevation = 8.dp,
        scrimColor = Color.Black.copy(alpha = 0.35f),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .width(42.dp)
                    .height(5.dp)
                    .clip(CircleShape)
                    .background(ColorPrimaryGray)
            )
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.75f)
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 20.dp)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = subject,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp,
                        color = ColorDarkText
                    ),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Surface(
                    onClick = onDismiss,
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, ColorBorders),
                    color = ColorCards
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Close, null, modifier = Modifier.size(20.dp), tint = ColorDarkText)
                    }
                }
            }
            
            Text(
                text = "Faculty: $faculty",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = ColorPrimaryGray,
                    fontSize = 15.sp
                )
            )
            
            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = ColorLightGray, thickness = 1.dp)
            Spacer(Modifier.height(16.dp))
            
            Text(
                text = "Attendance History",
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 18.sp,
                    color = ColorDarkText
                )
            )
            
            Spacer(Modifier.height(12.dp))
            
            // HISTORY LIST
            Box(modifier = Modifier.weight(1f)) {
                if (details.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                        color = ColorCards,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(48.dp), tint = ColorPrimaryGray)
                            Spacer(Modifier.height(12.dp))
                            Text("No Attendance History", fontWeight = FontWeight.Bold, color = ColorDarkText)
                            Text("Your attendance history will appear here after classes are conducted.", textAlign = TextAlign.Center, color = ColorPrimaryGray, fontSize = 14.sp)
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(details) { detail ->
                            HistoryItemCardRow(detail)
                        }
                    }
                }
            }
            
            // BOTTOM SUMMARY
            if (details.isNotEmpty()) {
                val attended = details.count { it.attendance_status.lowercase() == "present" }
                val total = details.size
                val perc = if (total > 0) (attended * 100 / total) else 0
                
                Spacer(Modifier.height(20.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = ColorCards,
                    shape = RoundedCornerShape(18.dp),
                    shadowElevation = 2.dp,
                    border = BorderStroke(1.dp, ColorLightGray)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Attendance Summary", fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 15.sp)
                        SummaryDataItemRow("Total Classes", total.toString())
                        SummaryDataItemRow("Present", attended.toString())
                        SummaryDataItemRow("Attendance", "$perc%")
                    }
                }
            }
            
            Spacer(Modifier.height(20.dp))
            
            // CLOSE BUTTON
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray)
            ) {
                Text("Close", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Composable
fun HistoryItemCardRow(detail: AttendanceDetail) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ColorCards,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, ColorLightGray)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.CalendarMonth, null, modifier = Modifier.size(20.dp), tint = ColorPrimaryGray)
                Spacer(Modifier.width(12.dp))
                Text(
                    text = detail.date,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = ColorDarkText,
                        fontSize = 16.sp
                    )
                )
            }
            
            val isPresent = detail.attendance_status.lowercase() == "present"
            Surface(
                color = ColorCards,
                border = BorderStroke(1.dp, ColorPrimaryGray),
                shape = RoundedCornerShape(100.dp)
            ) {
                Text(
                    text = if (isPresent) "Present" else "Absent",
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                    color = ColorDarkText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                )
            }
        }
    }
}

@Composable
fun SummaryDataItemRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = ColorPrimaryGray, fontSize = 15.sp, fontWeight = FontWeight.Medium)
        Text(value, fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 15.sp)
    }
}
