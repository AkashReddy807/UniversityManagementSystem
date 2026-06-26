package com.example.universitymanagementsystem

import android.app.Application
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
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
import com.example.universitymanagementsystem.viewmodel.*
import kotlinx.coroutines.delay

// PREMIUM ERP PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)
private val ColorDarkGrayHeader = Color(0xFF444444)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AttendanceMarkingScreen(
    navController: NavController,
    facultyName: String,
    classType: String,
    semester: String,
    date: String,
    subject: String,
    room: String,
    department: String
) {
    val context = LocalContext.current
    val viewModel: AttendanceMarkingViewModel = viewModel(
        factory = AttendanceMarkingVMFactory(context.applicationContext as Application)
    )

    var isMenuOpen by remember { mutableStateOf(false) }
    var startAnimations by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadAttendance(facultyName, semester, classType, subject, date, room)
        delay(100)
        startAnimations = true
    }

    val students = viewModel.students
    val presentCount = students.count { it.status.value == "P" }
    val absentCount = students.count { it.status.value == "A" }
    val pendingCount = students.size - (presentCount + absentCount)
    val isComplete = students.isNotEmpty() && pendingCount == 0

    // Synchronized Horizontal Scroll State
    val horizontalScrollState = rememberScrollState()
    val tableMinWidth = 900.dp

    // Table Column Weights
    val sNoWeight = 0.12f
    val nameWeight = 0.40f
    val rollWeight = 0.28f
    val statusWeight = 0.20f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val step = 56.dp.toPx()
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), 1.dp.toPx())
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), 1.dp.toPx())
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
            },
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(20.dp, RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                    color = ColorCards,
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)
                ) {
                    Box(modifier = Modifier.padding(20.dp).navigationBarsPadding()) {
                        Button(
                            onClick = {
                                viewModel.saveAttendance(facultyName, semester, classType, subject, date, room) {
                                    Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
                                    if (it.contains("successfully")) navController.popBackStack()
                                }
                            },
                            enabled = isComplete,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ColorPrimaryGray,
                                contentColor = Color.White,
                                disabledContainerColor = ColorBorders,
                                disabledContentColor = Color.White.copy(alpha = 0.6f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(10.dp))
                                Text("Submit Attendance", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            }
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
                            "Attendance Marking",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = ColorDarkText
                            )
                        )
                        Text(
                            "Review and submit today's attendance.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                // ✅ COMPACT ENTERPRISE INFORMATION CARD - NO CLIPPING
                item {
                    AnimatedVisibility(
                        visible = startAnimations,
                        enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 4 }
                    ) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = ColorCards,
                            shape = RoundedCornerShape(24.dp),
                            shadowElevation = 8.dp
                        ) {
                            Column(modifier = Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Column {
                                    Text(
                                        text = "● $subject",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 22.sp,
                                            color = ColorDarkText
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Visible
                                    )
                                    Spacer(Modifier.height(8.dp))
                                    HorizontalDivider(color = ColorLightGray, thickness = 1.dp)
                                }
                                
                                // Grid Layout for info
                                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        InfoDetailItem("DEPARTMENT", department, Modifier.weight(1f))
                                        InfoDetailItem("FACULTY", facultyName, Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        InfoDetailItem("SEMESTER", semester, Modifier.weight(1f))
                                        InfoDetailItem("CLASS", classType, Modifier.weight(1f))
                                    }
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        InfoDetailItem("ROOM", room, Modifier.weight(1f))
                                        InfoDetailItem("DATE", date, Modifier.weight(1f))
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
                            "Student Attendance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = ColorDarkText
                            )
                        )
                        Text(
                            "${students.size} Total",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                // ✅ PREMIUM ATTENDANCE REGISTER - WITH HORIZONTAL SCROLL & NO CLUTTER
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 250.dp, max = 600.dp)
                            .shadow(22.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, ColorBorders.copy(alpha = 0.5f))
                    ) {
                        Box(modifier = Modifier.horizontalScroll(horizontalScrollState)) {
                            Column(modifier = Modifier.width(tableMinWidth)) {
                                // Sticky Header Simulation
                                Surface(
                                    modifier = Modifier.fillMaxWidth().height(56.dp),
                                    color = ColorDarkGrayHeader,
                                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TableHeaderLabel("S.No", sNoWeight, TextAlign.Center)
                                        TableHeaderLabel("Student Name", nameWeight)
                                        TableHeaderLabel("Roll Number", rollWeight)
                                        TableHeaderLabel("Status", statusWeight, TextAlign.Center)
                                    }
                                }

                                if (students.isEmpty()) {
                                    Box(modifier = Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(Icons.Default.Person, null, modifier = Modifier.size(64.dp), tint = ColorPrimaryGray.copy(alpha = 0.3f))
                                            Spacer(Modifier.height(16.dp))
                                            Text("No students available", color = ColorPrimaryGray, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                } else {
                                    // Internal vertical scroll for the register body
                                    Column(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
                                        students.forEachIndexed { index, student ->
                                            RegisterRowItem(
                                                sNo = index + 1,
                                                student = student,
                                                sNoW = sNoWeight,
                                                nameW = nameWeight,
                                                rollW = rollWeight,
                                                statusW = statusWeight
                                            )
                                            HorizontalDivider(color = ColorLightGray, thickness = 1.dp)
                                        }
                                        Spacer(Modifier.height(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                // ✅ ATTENDANCE SUMMARY CARD
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SummaryStatCol("Present", presentCount.toString())
                            SummaryStatCol("Absent", absentCount.toString())
                            SummaryStatCol("Pending", pendingCount.toString())
                        }
                    }
                }
                
                item { Spacer(Modifier.height(100.dp)) }
            }
        }
    }
}

@Composable
fun InfoDetailItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = ColorPrimaryGray, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
        Text(value, color = ColorDarkText, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun RowScope.TableHeaderLabel(text: String, weightValue: Float, textAlign: TextAlign = TextAlign.Start) {
    Text(
        text = text,
        modifier = Modifier.weight(weightValue),
        color = Color.White,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        textAlign = textAlign
    )
}

@Composable
fun SummaryStatCol(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = ColorPrimaryGray, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 20.sp)
    }
}

@Composable
fun RegisterRowItem(
    sNo: Int, 
    student: StudentAttendanceUI,
    sNoW: Float,
    nameW: Float,
    rollW: Float,
    statusW: Float
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(82.dp) // Extended vertically for better visibility
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // S.No
        Text(
            text = sNo.toString().padStart(2, '0'),
            modifier = Modifier.weight(sNoW),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                color = ColorPrimaryGray,
                textAlign = TextAlign.Center
            )
        )

        // Student Name
        Text(
            text = student.name,
            modifier = Modifier.weight(nameW).padding(horizontal = 8.dp),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp,
                color = ColorDarkText
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        // Roll No
        Text(
            text = student.roll,
            modifier = Modifier.weight(rollW),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 15.sp,
                color = ColorDarkText,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold
            ),
            maxLines = 1
        )

        // Status Container (P and A buttons in one rounded container)
        Box(modifier = Modifier.weight(statusW), contentAlignment = Alignment.Center) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, ColorBorders),
                color = Color.White
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusMarkButton("P", student.status.value == "P") {
                        student.status.value = "P"
                    }
                    StatusMarkButton("A", student.status.value == "A") {
                        student.status.value = "A"
                    }
                }
            }
        }
    }
}

@Composable
fun StatusMarkButton(label: String, isSelected: Boolean, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else if (isSelected) 1.05f else 1f,
        animationSpec = spring(dampingRatio = 0.65f), label = "scale"
    )

    Surface(
        onClick = onClick,
        modifier = Modifier
            .size(42.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) ColorPrimaryGray else Color.Transparent,
        contentColor = if (isSelected) Color.White else ColorDarkText,
        border = if (isSelected) null else BorderStroke(1.dp, ColorPrimaryGray),
        shadowElevation = if (isSelected) 4.dp else 0.dp,
        interactionSource = interactionSource
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp
                )
            )
        }
    }
}
