@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.example.universitymanagementsystem.ui.attendance

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.repository.BiometricAttendanceRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// PREMIUM ERP PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)
private val ColorDarkGrayHeader = Color(0xFF444444)

@Composable
fun FacultyBiometricAttendanceListScreen(
    navController: NavController,
    date: String,
    semester: String,
    classType: String,
    department: String,
    subject: String
) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()
    val repository = remember { BiometricAttendanceRepository(db.biometricAttendanceDao()) }

    var studentRecords by remember { mutableStateOf<List<Triple<String, String, String>>>(emptyList()) }
    var searchQuery by remember { mutableStateOf("") }
    var isSyncing by remember { mutableStateOf(false) }
    var isMenuOpen by remember { mutableStateOf(false) }
    var startAnimations by remember { mutableStateOf(false) }

    val filteredRecords = remember(studentRecords, searchQuery) {
        if (searchQuery.isEmpty()) studentRecords
        else studentRecords.filter { it.second.contains(searchQuery, ignoreCase = true) || it.first.contains(searchQuery, ignoreCase = true) }
    }

    val verifiedCount = studentRecords.count { it.third == "Present" }

    LaunchedEffect(Unit) {
        scope.launch {
            isSyncing = true
            try {
                repository.syncFromFirebase(date, semester, classType, subject)
            } catch (_: Exception) {}

            val room = db.timetableLogDao().getRoom(semester, classType, department) ?: ""
            val students = db.studentsDao().getStudentsForAttendance(semester, classType, room)
            val bio = db.biometricAttendanceDao().getForSession(date, semester, classType, subject)
            val bioMap = bio.associateBy { it.roll }

            studentRecords = students.map { s ->
                val record = bioMap[s.roll]
                val status = when {
                    record == null -> "Absent"
                    record.status == "P" -> "Present"
                    else -> "Absent"
                }
                Triple(s.roll, s.name, status)
            }
            isSyncing = false
            delay(100)
            startAnimations = true
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle academic grid pattern (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val strokeWidth = 1.dp.toPx()
                val step = 64.dp.toPx()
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
                // PAGE HEADER
                item {
                    Column {
                        Text(
                            "Biometric Attendance",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = ColorDarkText
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Automatically verified student attendance.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                // SESSION INFORMATION CARD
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
                            Column(modifier = Modifier.padding(22.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ColorPrimaryGray))
                                    Spacer(Modifier.width(10.dp))
                                    Text(
                                        subject,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                            color = ColorDarkText
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                
                                Text(
                                    "$date • $semester ($classType) • Room G2", // Room static for UI example or pull from db
                                    style = MaterialTheme.typography.bodyMedium.copy(color = ColorDarkText, fontSize = 16.sp)
                                )
                                
                                Text(
                                    department,
                                    style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray, fontSize = 14.sp)
                                )
                            }
                        }
                    }
                }

                // VERIFICATION SUMMARY CARD
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                "Verification Summary",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                SummaryStatItem("Detected", studentRecords.size.toString())
                                SummaryStatItem("Verified", verifiedCount.toString())
                                SummaryStatItem("Marked", verifiedCount.toString())
                            }
                        }
                    }
                }

                // SEARCH & LIST HEADER
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Text("Verified Students", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp))
                            Text("$verifiedCount Students", style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontWeight = FontWeight.SemiBold))
                        }

                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search by Name or Roll Number", color = ColorPrimaryGray) },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = ColorPrimaryGray,
                                unfocusedBorderColor = ColorBorders
                            ),
                            leadingIcon = { Icon(Icons.Default.Search, null, tint = ColorPrimaryGray) },
                            singleLine = true
                        )
                    }
                }

                // STUDENT REGISTER TABLE
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 300.dp)
                            .shadow(16.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, ColorBorders.copy(alpha = 0.5f))
                    ) {
                        Column {
                            // Table Header
                            Surface(
                                modifier = Modifier.fillMaxWidth().height(54.dp),
                                color = ColorDarkGrayHeader,
                                shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableHeaderCell("S.No", 0.12f, TextAlign.Center)
                                    TableHeaderCell("Student Name", 0.38f)
                                    TableHeaderCell("Roll Number", 0.30f)
                                    TableHeaderCell("Verification", 0.20f, TextAlign.Center)
                                }
                            }

                            if (filteredRecords.isEmpty() && !isSyncing) {
                                Column(
                                    modifier = Modifier.fillMaxWidth().padding(40.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(Icons.Outlined.Face, null, modifier = Modifier.size(64.dp), tint = ColorPrimaryGray.copy(alpha = 0.4f))
                                    Spacer(Modifier.height(16.dp))
                                    Text("No attendance has been verified.", color = ColorPrimaryGray, textAlign = TextAlign.Center)
                                    Text("Capture or import a classroom image to begin verification.", style = MaterialTheme.typography.bodySmall, color = ColorPrimaryGray, textAlign = TextAlign.Center)
                                }
                            } else {
                                filteredRecords.forEachIndexed { index, record ->
                                    VerifiedStudentRow(index + 1, record)
                                    HorizontalDivider(color = ColorLightGray, thickness = 1.dp)
                                }
                            }
                        }
                    }
                }

                // BOTTOM INFO CARD
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp),
                        color = ColorCards,
                        shape = RoundedCornerShape(18.dp),
                        shadowElevation = 2.dp,
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text("Verification completed automatically using AI facial recognition.", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium, color = ColorDarkText))
                            Text("Attendance records have been generated from the verified faces.", style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = ColorPrimaryGray, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 20.sp)
    }
}

@Composable
fun RowScope.TableHeaderCell(text: String, weight: Float, textAlign: TextAlign = TextAlign.Start) {
    Text(
        text,
        modifier = Modifier.weight(weight),
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        textAlign = textAlign
    )
}

@Composable
fun VerifiedStudentRow(sNo: Int, record: Triple<String, String, String>) {
    val (roll, name, status) = record
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(sNo.toString(), modifier = Modifier.weight(0.12f), style = MaterialTheme.typography.bodyMedium.copy(color = ColorDarkText, textAlign = TextAlign.Center))
        Text(name, modifier = Modifier.weight(0.38f), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 17.sp, color = ColorDarkText), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(roll, modifier = Modifier.weight(0.30f), style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontSize = 15.sp))
        
        Box(modifier = Modifier.weight(0.20f), contentAlignment = Alignment.Center) {
            if (status == "Present") {
                Surface(
                    color = Color.White,
                    border = BorderStroke(1.dp, ColorBorders),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Check, null, modifier = Modifier.size(14.dp), tint = ColorPrimaryGray)
                        Text("Verified", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 12.sp, color = ColorPrimaryGray))
                    }
                }
            } else {
                Text("—", color = ColorPrimaryGray)
            }
        }
    }
}
