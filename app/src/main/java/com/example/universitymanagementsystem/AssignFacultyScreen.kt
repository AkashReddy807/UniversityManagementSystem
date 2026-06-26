package com.example.universitymanagementsystem.ui.assignfaculty

import android.app.Application
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.data.entity.FacultyAssignmentEntity
import com.example.universitymanagementsystem.viewmodel.AssignFacultyViewModel

// EXACT PREMIUM COLOR PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignFacultyScreen(
    navController: NavController,
    semester: String,
    classType: String,
    room: String,
    department: String
) {
    val context = LocalContext.current
    val app = context.applicationContext as Application

    val viewModel: AssignFacultyViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(app)
    )

    val facultyList = remember { mutableStateListOf<String>() }
    val rows = remember { mutableStateListOf<FacultyAssignmentEntity>() }

    /* ---------------- LOAD DATA ---------------- */
    LaunchedEffect(Unit) {
        viewModel.syncFromFirebase(
            department = department,
            semester = semester,
            classType = classType,
            room = room
        )

        facultyList.clear()
        facultyList.add("Select Faculty")
        facultyList.addAll(viewModel.loadFaculty())

        val subjects = viewModel.loadSubjects(
            department = department,
            classType = classType,
            semester = semester,
            room = room
        )

        if (subjects.isEmpty()) {
            Toast.makeText(
                context,
                "No subjects found. Please add subjects first.",
                Toast.LENGTH_LONG
            ).show()
            return@LaunchedEffect
        }

        val existing = viewModel.loadAssignments(
            semester = semester,
            classType = classType,
            room = room,
            department = department
        )

        rows.clear()
        subjects.forEach { subject ->
            val old = existing.find { it.subject == subject }

            rows.add(
                FacultyAssignmentEntity(
                    subject = subject,
                    faculty1 = old?.faculty1 ?: "Select Faculty",
                    faculty2 = old?.faculty2,
                    semester = semester,
                    classType = classType,
                    room = room,
                    department = department,
                    isLab = subject.contains("lab", true)
                )
            )
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle Academic Geometry & Grid Pattern (2-3% opacity)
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
                drawLine(gridColor, Offset(size.width, size.height * 0.65f), Offset(0f, size.height * 0.85f), strokeWidth * 2)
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
                            "Assign Faculty",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = ColorDarkText,
                                textAlign = TextAlign.Center,
                                fontFamily = FontFamily.Serif
                            )
                        )
                        IconButton(onClick = { /* Menu Optional */ }) {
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
                    // PAGE HEADER
                    Text(
                        "Assign Faculty to Subjects",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 24.sp,
                            color = ColorDarkText,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Select faculty members for each subject.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ColorPrimaryGray,
                            textAlign = TextAlign.Center
                        )
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // ASSIGNMENT CARDS LIST
                    Column(
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rows.forEachIndexed { index, row ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(8.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                                color = ColorCards,
                                shape = RoundedCornerShape(22.dp)
                            ) {
                                Column(modifier = Modifier.padding(20.dp)) {
                                    Text(
                                        text = row.subject,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp,
                                            color = ColorDarkText
                                        )
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // FIRST FACULTY DROPDOWN
                                    PremiumFacultyField(
                                        label = "Faculty",
                                        placeholder = "Select Faculty",
                                        facultyList = facultyList,
                                        selected = row.faculty1,
                                        onSelected = { selected ->
                                            rows[index] = row.copy(faculty1 = selected)
                                        }
                                    )

                                    Spacer(modifier = Modifier.height(16.dp))

                                    // SECOND FACULTY CHECKBOX OPTION
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                val isCurrentlyAssigned = row.faculty2 != null
                                                rows[index] = if (isCurrentlyAssigned) row.copy(faculty2 = null) else row.copy(faculty2 = "Select Faculty")
                                            }
                                            .padding(vertical = 4.dp)
                                    ) {
                                        Checkbox(
                                            checked = row.faculty2 != null,
                                            onCheckedChange = { checked ->
                                                rows[index] = if (checked) row.copy(faculty2 = "Select Faculty") else row.copy(faculty2 = null)
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = ColorPrimaryGray)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            "Assign Second Faculty",
                                            style = MaterialTheme.typography.bodyMedium.copy(color = ColorDarkText, fontWeight = FontWeight.Medium)
                                        )
                                    }

                                    // SECOND FACULTY DROPDOWN (ANIMATED DISCOVERY)
                                    AnimatedVisibility(
                                        visible = row.faculty2 != null,
                                        enter = fadeIn() + expandVertically(),
                                        exit = fadeOut() + shrinkVertically()
                                    ) {
                                        Column {
                                            Spacer(modifier = Modifier.height(16.dp))
                                            PremiumFacultyField(
                                                label = "Second Faculty",
                                                placeholder = "Select Faculty",
                                                facultyList = facultyList,
                                                selected = row.faculty2 ?: "Select Faculty",
                                                onSelected = { selected ->
                                                    if (selected == row.faculty1 && selected != "Select Faculty") {
                                                        Toast.makeText(
                                                            context,
                                                            "Same faculty cannot be assigned twice",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    } else {
                                                        rows[index] = row.copy(faculty2 = selected)
                                                    }
                                                }
                                            )
                                        }
                                    }

                                    // ASSIGNMENT STATUS ROW
                                    if (row.faculty1 != "Select Faculty" && (row.faculty2 == null || row.faculty2 != "Select Faculty")) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Start
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CheckCircle,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp),
                                                tint = ColorPrimaryGray
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                "Faculty Assigned",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = ColorPrimaryGray,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(100.dp)) // Floating bar clearance padding
                }

                // FIXED STICKY ACTION BAR
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .shadow(20.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), spotColor = Color.Black.copy(alpha = 0.06f))
                        .background(ColorCards)
                        .statusBarsPadding(),
                    color = ColorCards,
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // BACK BUTTON
                        OutlinedButton(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, ColorPrimaryGray),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorPrimaryGray)
                        ) {
                            Text("Back", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp))
                        }

                        // SAVE BUTTON
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

                        Button(
                            onClick = {
                                val validAssignments = rows.filter {
                                    it.faculty1 != "Select Faculty" &&
                                            (it.faculty2 == null || it.faculty2 != "Select Faculty")
                                }

                                viewModel.saveAssignments(validAssignments) {
                                    Toast.makeText(
                                        context,
                                        "Faculty assigned successfully",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    navController.popBackStack()
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(56.dp)
                                .graphicsLayer { scaleX = scale; scaleY = scale },
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray, contentColor = Color.White),
                            interactionSource = interactionSource
                        ) {
                            Text("Save", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PremiumFacultyField(
    label: String,
    placeholder: String,
    facultyList: List<String>,
    selected: String,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = ColorDarkText),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(BorderStroke(1.dp, ColorPrimaryGray), RoundedCornerShape(14.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = ColorPrimaryGray
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (selected == "Select Faculty") placeholder else selected,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 17.sp,
                            color = if (selected == "Select Faculty") ColorPrimaryGray else ColorDarkText
                        )
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = ColorPrimaryGray,
                    modifier = Modifier.size(24.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.85f)
                    .background(ColorCards)
                    .border(BorderStroke(0.5.dp, ColorBorders), RoundedCornerShape(12.dp))
            ) {
                facultyList.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (option == "Select Faculty") "None" else option,
                                style = MaterialTheme.typography.bodyLarge.copy(color = ColorDarkText)
                            )
                        },
                        onClick = {
                            onSelected(option)
                            expanded = false
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}
