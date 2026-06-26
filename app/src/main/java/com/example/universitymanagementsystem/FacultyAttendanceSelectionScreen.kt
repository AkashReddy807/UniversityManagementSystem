package com.example.universitymanagementsystem

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.HeadsetMic
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.Assignment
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.viewmodel.AttendanceContext
import com.example.universitymanagementsystem.viewmodel.FacultyAttendanceViewModel
import java.text.SimpleDateFormat
import java.util.*
import com.example.universitymanagementsystem.ui.components.getSemesterOptions
import kotlinx.coroutines.delay

// PREMIUM PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyAttendanceSelectionScreen(
    navController: NavController,
    facultyName: String,
    department: String
) {
    val today = remember {
        SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
    }

    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val attendanceVM: FacultyAttendanceViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var selectedClass by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf("") }
    var selectedDate by remember { mutableStateOf(today) }

    var subjectList by remember { mutableStateOf<List<AttendanceContext>>(emptyList()) }
    var selectedSubject by remember { mutableStateOf<AttendanceContext?>(null) }
    var showSubjectPicker by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }
    var isMenuOpen by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var infoDialogContent by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }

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
                // Subtle Academic Grid & patterns (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 48.dp.toPx()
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // PAGE HEADER
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "Attendance Setup",
                        style = MaterialTheme.typography.displaySmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = ColorDarkText
                        )
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Select class details to begin attendance.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ColorPrimaryGray,
                            fontSize = 15.sp
                        )
                    )
                }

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
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Faculty", color = ColorPrimaryGray, fontSize = 13.sp)
                                    Text(facultyName, fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 16.sp)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Department", color = ColorPrimaryGray, fontSize = 13.sp)
                                    Text(department, fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 16.sp)
                                }
                            }
                        }
                    }
                }

                // ATTENDANCE DETAILS CARD
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                    color = ColorCards,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
                        Text(
                            "Attendance Details",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = ColorDarkText,
                                fontSize = 20.sp
                            )
                        )

                        // CLASS DROPDOWN
                        AttendancePremiumDropdown(
                            label = "Class",
                            placeholder = "Select Class",
                            options = listOf("Regular", "IDP", "IDDMP"),
                            selectedValue = selectedClass,
                            onValueSelected = {
                                selectedClass = it
                                selectedSemester = ""
                                selectedSubject = null
                                showSubjectPicker = false
                            },
                            icon = Icons.Outlined.Class
                        )

                        // SEMESTER DROPDOWN
                        AttendancePremiumDropdown(
                            label = "Semester",
                            placeholder = "Select Semester",
                            options = if (selectedClass.isEmpty()) emptyList() else getSemesterOptions(selectedClass),
                            selectedValue = selectedSemester,
                            onValueSelected = {
                                selectedSemester = it
                                selectedSubject = null
                                showSubjectPicker = false
                            },
                            icon = Icons.Outlined.Layers
                        )

                        // DATE PICKER
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Date", style = MaterialTheme.typography.labelMedium.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Medium, fontSize = 15.sp))
                            Surface(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, ColorBorders),
                                color = Color.Transparent
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = selectedDate,
                                        style = MaterialTheme.typography.bodyLarge.copy(color = ColorDarkText, fontSize = 17.sp),
                                        modifier = Modifier.weight(1f)
                                    )
                                    Icon(Icons.Outlined.CalendarToday, null, tint = ColorPrimaryGray, modifier = Modifier.size(22.dp))
                                }
                            }
                        }

                        // SUBJECT PICKER (Dynamic)
                        if (showSubjectPicker) {
                            AttendancePremiumDropdown(
                                label = "Subject",
                                placeholder = "Select Subject",
                                options = subjectList.map { it.subject },
                                selectedValue = selectedSubject?.subject ?: "",
                                onValueSelected = { subjectName ->
                                    selectedSubject = subjectList.first { it.subject == subjectName }
                                },
                                icon = Icons.Outlined.Assignment
                            )
                        }
                    }
                }

                // SELECTION SUMMARY CARD
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                    color = ColorCards,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, ColorLightGray)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Selection Summary", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                        AttendanceSummaryRow("Faculty", facultyName)
                        AttendanceSummaryRow("Department", department)
                        AttendanceSummaryRow("Class", selectedClass.ifEmpty { "—" })
                        AttendanceSummaryRow("Semester", selectedSemester.ifEmpty { "—" })
                        AttendanceSummaryRow("Date", selectedDate)
                    }
                }

                Spacer(modifier = Modifier.height(100.dp)) // Padding for sticky bar
            }
        }

        // STICKY BOTTOM ACTION BAR
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(20.dp)
                .shadow(18.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.1f)),
            color = ColorCards,
            shape = RoundedCornerShape(22.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cancel Button
                OutlinedButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, ColorPrimaryGray),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorPrimaryGray)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }

                // Next Button
                val isNextEnabled = selectedClass.isNotEmpty() && selectedSemester.isNotEmpty()
                Button(
                    onClick = {
                        if (selectedSubject != null) {
                            val s = selectedSubject!!
                            navController.navigate(
                                Screen.AttendanceMarking.createRoute(
                                    facultyName, selectedClass, selectedSemester, selectedDate,
                                    s.subject, s.room, s.department
                                )
                            )
                        } else {
                            attendanceVM.fetchSubjectsForAttendance(
                                facultyName, selectedSemester, selectedClass, department
                            ) { subjects ->
                                if (subjects.isEmpty()) {
                                    Toast.makeText(context, "No subject found", Toast.LENGTH_LONG).show()
                                } else if (subjects.size == 1) {
                                    val s = subjects.first()
                                    navController.navigate(
                                        Screen.AttendanceMarking.createRoute(
                                            facultyName, selectedClass, selectedSemester, selectedDate,
                                            s.subject, s.room, s.department
                                        )
                                    )
                                } else {
                                    subjectList = subjects
                                    showSubjectPicker = true
                                }
                            }
                        }
                    },
                    enabled = isNextEnabled,
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ColorPrimaryGray,
                        disabledContainerColor = ColorBorders,
                        contentColor = Color.White,
                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                ) {
                    Text("Next", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (showDatePicker) {
            val state = rememberDatePickerState()
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let {
                            selectedDate = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date(it))
                        }
                        showDatePicker = false
                    }) { Text("OK", color = ColorDarkText, fontWeight = FontWeight.Bold) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) { Text("Cancel", color = ColorPrimaryGray) }
                }
            ) {
                DatePicker(state = state)
            }
        }

        // SIDE MENU OVERLAY
        if (isMenuOpen) {
            Box(
                modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.4f)).clickable { isMenuOpen = false }.zIndex(10f)
            )
            Surface(
                modifier = Modifier.align(Alignment.TopEnd).fillMaxWidth(0.7f).fillMaxHeight().zIndex(11f),
                color = ColorCards,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp).statusBarsPadding()) {
                    Text("Menu", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                    Spacer(Modifier.height(32.dp))
                    AttendanceSelectionMenuTile("About System", Icons.Default.Info) {
                        isMenuOpen = false
                        infoDialogContent = { Text("University Attendance System v1.0", Modifier.padding(16.dp)) }
                        showInfoDialog = true
                    }
                    AttendanceSelectionMenuTile("Contact Support", Icons.Default.HeadsetMic) {
                        isMenuOpen = false
                        infoDialogContent = { Text("support@university.com", Modifier.padding(16.dp)) }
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
                        Text("Close", color = ColorDarkText, fontWeight = FontWeight.Bold)
                    }
                },
                text = { infoDialogContent?.invoke() }
            )
        }
    }
}

@Composable
private fun AttendanceSummaryRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = ColorPrimaryGray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.SemiBold, color = ColorDarkText, fontSize = 14.sp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AttendancePremiumDropdown(
    label: String,
    placeholder: String,
    options: List<String>,
    selectedValue: String,
    onValueSelected: (String) -> Unit,
    icon: ImageVector
) {
    var expanded by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Medium, fontSize = 15.sp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = selectedValue,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text(placeholder, color = ColorPrimaryGray.copy(alpha = 0.6f)) },
                modifier = Modifier.fillMaxWidth().height(56.dp).menuAnchor(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorPrimaryGray,
                    unfocusedBorderColor = ColorBorders,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent
                ),
                leadingIcon = { Icon(icon, null, tint = ColorPrimaryGray, modifier = Modifier.size(20.dp)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = ColorDarkText, fontSize = 17.sp)
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(ColorCards).border(1.dp, ColorBorders, RoundedCornerShape(12.dp))
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, style = MaterialTheme.typography.bodyMedium.copy(color = ColorDarkText)) },
                        onClick = {
                            onValueSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AttendanceSelectionMenuTile(label: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable { onClick() }.padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, modifier = Modifier.size(22.dp), tint = ColorPrimaryGray)
        Spacer(Modifier.width(16.dp))
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = ColorDarkText))
    }
}
