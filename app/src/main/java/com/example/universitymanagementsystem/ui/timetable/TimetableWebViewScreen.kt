package com.example.universitymanagementsystem.ui.timetable

import android.app.Application
import android.widget.Toast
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.Screen
import com.example.universitymanagementsystem.viewmodel.SubjectViewModel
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
fun TimetableWebViewScreen(
    navController: NavController,
    semester: String,
    classType: String,
    room: String,
    department: String
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    
    val subjectVM: SubjectViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )
    val viewModel: TimetableViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var semesterStartDate by remember { mutableStateOf<String?>(null) }
    val isSemesterStarted = semesterStartDate != null

    var showToolsMenu by remember { mutableStateOf(false) }
    var showAddSubjectDialog by remember { mutableStateOf(false) }

    val subjects = remember(subjectVM.subjects) {
        listOf("Select Subject") + subjectVM.subjects
    }

    LaunchedEffect(department, classType, semester, room) {
        viewModel.syncSemesterFromFirebase(semester, classType, room, department)
        viewModel.loadSemesterStartDate(semester, classType, room, department) { date ->
            semesterStartDate = date
        }
        subjectVM.syncFromFirebase(department, classType, semester, room)
        subjectVM.loadAssignedSubjects(semester, classType, room, department)
        subjectVM.loadAllSubjects(semester, classType, room, department)
        viewModel.applySavedTimetableToUI(semester, classType, room, department)
    }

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
                        IconButton(onClick = { /* Menu */ }) {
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
                            .shadow(25.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(22.dp)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Class Schedule", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                            Spacer(Modifier.height(12.dp))
                            Text(department, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold, color = ColorDarkText))
                            Spacer(Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Semester $semester", color = ColorPrimaryGray, fontSize = 14.sp)
                                Text("Room $room", color = ColorPrimaryGray, fontSize = 14.sp)
                            }
                            Spacer(Modifier.height(16.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val status = if (isSemesterStarted) "Active" else "Not Started"
                                val statusColor = if (isSemesterStarted) ColorSuccess else ColorPrimaryGray
                                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(statusColor))
                                Spacer(Modifier.width(8.dp))
                                Text("Status: $status", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = statusColor))
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // TIMETABLE SECTION TITLE
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Weekly Timetable", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                        Spacer(Modifier.weight(1f))
                        if (isSemesterStarted) {
                            Icon(Icons.Default.Edit, null, modifier = Modifier.size(14.dp), tint = ColorSuccess)
                            Spacer(Modifier.width(4.dp))
                            Text("Editing Mode", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = ColorSuccess))
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // PREMIUM TIMETABLE CARD - NEATLY ALIGNED
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(24.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(24.dp)
                    ) {
                        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                PremiumTimeHeader(viewModel.timeSlots)
                                viewModel.days.forEach { day ->
                                    PremiumDayRow(day, viewModel.timeSlots, viewModel, subjects, isSemesterStarted)
                                    HorizontalDivider(color = ColorBorders.copy(alpha = 0.5f), thickness = 0.5.dp)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(120.dp))
                }

                // FLOATING STICKY ACTION BAR
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .shadow(25.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.1f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(1.dp, ColorBorders)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxSize().padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActionBarButton("Tools", Icons.Default.Settings, enabled = isSemesterStarted, modifier = Modifier.weight(1f)) {
                                showToolsMenu = true
                            }

                            if (!isSemesterStarted) {
                                ActionBarButton("Start Semester", Icons.Default.PlayArrow, modifier = Modifier.weight(1.2f), primary = true) {
                                    viewModel.startSemester(semester, classType, room, department) { date ->
                                        semesterStartDate = date
                                        Toast.makeText(context, "Semester Started", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            } else {
                                ActionBarButton("Save Changes", Icons.Default.Save, modifier = Modifier.weight(1.2f), primary = true) {
                                    viewModel.saveTimetable(semester, classType, room, department, {
                                        Toast.makeText(context, it, Toast.LENGTH_LONG).show()
                                    }, {
                                        Toast.makeText(context, "Changes Synchronized", Toast.LENGTH_SHORT).show()
                                        viewModel.applySavedTimetableToUI(semester, classType, room, department)
                                    })
                                }
                                ActionBarButton("Archive Semester", Icons.Default.Archive, modifier = Modifier.weight(1f)) {
                                    viewModel.endSemester(semester, classType, room, department) {
                                        viewModel.clearTimetable()
                                        semesterStartDate = null
                                        navController.popBackStack()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // TOOLS BOTTOM SHEET
            if (showToolsMenu) {
                ModalBottomSheet(
                    onDismissRequest = { showToolsMenu = false },
                    containerColor = ColorCards,
                    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                    dragHandle = { BottomSheetDefaults.DragHandle(color = ColorBorders) }
                ) {
                    Column(Modifier.padding(horizontal = 24.dp, vertical = 16.dp)) {
                        Text("Administrative Menu", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
                        Spacer(Modifier.height(24.dp))
                        
                        PremiumToolItem("Add Subject", Icons.Default.LibraryAdd) {
                            showToolsMenu = false
                            showAddSubjectDialog = true
                        }
                        PremiumToolItem("Assign Faculty", Icons.Default.AssignmentInd) {
                            showToolsMenu = false
                            navController.navigate(Screen.AssignFaculty.createRoute(semester, classType, room, department))
                        }
                        PremiumToolItem("View Timetable", Icons.Default.GridView) {
                            showToolsMenu = false
                            navController.navigate(Screen.ViewTimetable.createRoute(semester, classType, room, department))
                        }
                        PremiumToolItem("Add Students", Icons.Default.GroupAdd) {
                            showToolsMenu = false
                            navController.navigate(Screen.StudentList.createRoute(semester, classType, room, department))
                        }
                        Spacer(Modifier.height(40.dp))
                    }
                }
            }

            // ADD SUBJECT BOTTOM SHEET
            if (showAddSubjectDialog) {
                PremiumAddSubjectBottomSheet(
                    existingSubjects = subjectVM.allSubjects,
                    onDismiss = { showAddSubjectDialog = false },
                    onSave = { newSub ->
                        subjectVM.addSubject(newSub, department, classType, semester, room) { success ->
                            if (success) {
                                Toast.makeText(context, "Curriculum Updated", Toast.LENGTH_SHORT).show()
                                showAddSubjectDialog = false
                                subjectVM.loadAllSubjects(semester, classType, room, department)
                            } else {
                                Toast.makeText(context, "Subject already exists", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun ActionBarButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.95f else 1f, label = "scale")

    Surface(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .height(50.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(16.dp),
        color = if (primary) ColorPrimaryGray else ColorLightGray,
        contentColor = if (primary) Color.White else ColorDarkText,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 12.sp)
        }
    }
}

@Composable
fun PremiumToolItem(text: String, icon: ImageVector, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = ColorLightGray.copy(alpha = 0.4f),
        border = BorderStroke(0.5.dp, ColorBorders)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(CircleShape).background(ColorCards), contentAlignment = Alignment.Center) {
                Icon(icon, null, modifier = Modifier.size(20.dp), tint = ColorPrimaryGray)
            }
            Spacer(Modifier.width(16.dp))
            Text(text, fontWeight = FontWeight.SemiBold, color = ColorDarkText, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            Icon(Icons.Default.ChevronRight, null, modifier = Modifier.size(20.dp), tint = ColorBorders)
        }
    }
}

@Composable
fun PremiumTimeHeader(times: List<String>) {
    Row(
        modifier = Modifier
            .height(60.dp)
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(ColorLightGray)
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // FIXED ALIGNMENT: 120dp for Day Column
        Text(
            "DAY",
            modifier = Modifier.width(120.dp).padding(start = 24.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                color = ColorPrimaryGray,
                letterSpacing = 1.sp
            )
        )
        times.forEach { time ->
            Box(
                modifier = Modifier.width(260.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = time,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = ColorDarkText,
                        textAlign = TextAlign.Center
                    )
                )
            }
        }
    }
}

@Composable
fun PremiumDayRow(
    day: String,
    timeSlots: List<String>,
    viewModel: TimetableViewModel,
    subjects: List<String>,
    isEditable: Boolean
) {
    Row(
        modifier = Modifier
            .height(130.dp) 
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // NEATLY ALIGNED DAY NAME
        Box(
            modifier = Modifier.width(120.dp).fillMaxHeight().padding(start = 24.dp),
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

            val entry = viewModel.getTimetableEntry(day, time)
            val isTwoSections = entry?.twoSections == true
            val cellWidth = if (isTwoSections) 520.dp else 260.dp

            if (isTwoSections) skipNext = true

            PremiumSubjectCell(
                day = day,
                time = time,
                subjects = subjects,
                selected = entry?.subject ?: "Select Subject",
                isTwoSections = isTwoSections,
                onSelected = { viewModel.updateTimetableEntry(day, time, it) },
                onToggleTwoSections = { viewModel.toggleTwoSections(day, time, it) },
                modifier = Modifier
                    .width(cellWidth)
                    .padding(horizontal = 12.dp),
                enabled = isEditable && !(entry?.disabled ?: false)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumSubjectCell(
    day: String,
    time: String,
    subjects: List<String>,
    selected: String,
    isTwoSections: Boolean,
    onSelected: (String) -> Unit,
    onToggleTwoSections: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        // Label for the dropdown
        Text(
            "Curriculum Subject", 
            fontSize = 11.sp, 
            fontWeight = FontWeight.SemiBold,
            color = if (enabled) ColorPrimaryGray else ColorPrimaryGray.copy(alpha = 0.5f),
            modifier = Modifier.padding(start = 4.dp, bottom = 6.dp)
        )

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { if (enabled) expanded = !expanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = if (selected == "Select Subject") "" else selected,
                onValueChange = {},
                readOnly = true,
                placeholder = { Text("Choose Subject", fontSize = 14.sp, color = ColorPrimaryGray.copy(alpha = 0.6f)) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.fillMaxWidth().height(56.dp).menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorPrimaryGray,
                    unfocusedBorderColor = ColorBorders,
                    disabledBorderColor = ColorBorders.copy(alpha = 0.5f),
                    unfocusedContainerColor = Color.White,
                    focusedContainerColor = Color.White,
                    disabledContainerColor = ColorLightGray.copy(alpha = 0.3f)
                ),
                enabled = enabled,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (selected == "Select Subject") ColorPrimaryGray else ColorDarkText,
                ),
                singleLine = true
            )

            if (enabled) {
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(ColorCards).border(0.5.dp, ColorBorders, RoundedCornerShape(12.dp))
                ) {
                    subjects.forEach {
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    if (it == "Select Subject") "Unassigned" else it, 
                                    fontSize = 14.sp,
                                    color = ColorDarkText
                                ) 
                            },
                            onClick = {
                                onSelected(it)
                                expanded = false
                            },
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }
                }
            }
        }

        // Checkbox Alignment
        val isFirstSlot = time == "10:00 AM - 11:30 AM" || time == "2:00 PM - 3:30 PM"
        if (isFirstSlot && enabled) {
            Row(
                modifier = Modifier
                    .padding(top = 6.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onToggleTwoSections(!isTwoSections) },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isTwoSections,
                    onCheckedChange = { onToggleTwoSections(it) },
                    modifier = Modifier.size(32.dp),
                    colors = CheckboxDefaults.colors(checkedColor = ColorPrimaryGray)
                )
                Text(
                    "Enable Double Session",
                    fontSize = 11.sp,
                    color = ColorPrimaryGray,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else if (isTwoSections) {
            Row(
                modifier = Modifier.padding(top = 6.dp, start = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.MergeType, null, modifier = Modifier.size(12.dp), tint = ColorPrimaryGray)
                Spacer(Modifier.width(6.dp))
                Text(
                    "Extended Period",
                    fontSize = 10.sp,
                    color = ColorPrimaryGray,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        } else {
            // Invisible placeholder for row symmetry
            Spacer(Modifier.height(38.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PremiumAddSubjectBottomSheet(
    existingSubjects: List<String>,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var isListVisible by remember { mutableStateOf(true) }

    val filteredSubjects = remember(existingSubjects, searchQuery) {
        existingSubjects.filter { it.contains(searchQuery, ignoreCase = true) }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        dragHandle = null,
        modifier = Modifier.fillMaxHeight(0.8f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            // HEADER
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Add Subject",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = ColorDarkText
                    )
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(Icons.Default.Close, "Close", tint = ColorDarkText)
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(
                "Create a new subject or choose one from the existing list.",
                style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray)
            )

            Spacer(Modifier.height(20.dp))

            // Scrollable Content Area
            Column(modifier = Modifier.weight(1f)) {
                // SUBJECT INPUT
                Text(
                    "Subject Name",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = ColorDarkText),
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    placeholder = { Text("Enter subject name", color = ColorPrimaryGray) },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ColorPrimaryGray,
                        unfocusedBorderColor = ColorBorders
                    ),
                    singleLine = true
                )

                Spacer(Modifier.height(24.dp))

                // EXISTING SUBJECTS HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Available Subjects",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = ColorDarkText
                        )
                    )
                    TextButton(onClick = { isListVisible = !isListVisible }) {
                        Text(
                            if (isListVisible) "Hide" else "Show",
                            color = ColorPrimaryGray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                if (isListVisible) {
                    Spacer(Modifier.height(16.dp))
                    
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search subjects", fontSize = 14.sp, color = ColorPrimaryGray) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp), tint = ColorPrimaryGray) },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = ColorBorders,
                            unfocusedBorderColor = ColorBorders
                        )
                    )

                    Spacer(Modifier.height(12.dp))

                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        if (filteredSubjects.isEmpty()) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    if (existingSubjects.isEmpty()) "No subjects available.\nCreate your first subject." 
                                    else "No matches found.",
                                    textAlign = TextAlign.Center,
                                    color = ColorPrimaryGray,
                                    fontSize = 14.sp
                                )
                            }
                        } else {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                filteredSubjects.forEach { subject ->
                                    Surface(
                                        modifier = Modifier.clickable { name = subject },
                                        shape = RoundedCornerShape(12.dp),
                                        color = ColorLightGray.copy(alpha = 0.5f),
                                        border = BorderStroke(1.dp, ColorBorders)
                                    ) {
                                        Text(
                                            text = subject,
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Medium,
                                                color = ColorDarkText
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // ACTION BUTTONS (FIXED AT BOTTOM)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, ColorBorders),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorPrimaryGray)
                ) {
                    Text("Cancel", fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { if (name.isNotBlank()) onSave(name) },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray)
                ) {
                    Text("Add Subject", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
