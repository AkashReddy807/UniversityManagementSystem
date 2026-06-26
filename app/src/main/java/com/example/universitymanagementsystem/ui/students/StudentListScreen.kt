package com.example.universitymanagementsystem.ui.students

import android.app.Application
import androidx.compose.animation.*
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.viewmodel.StudentsViewModel
import kotlinx.coroutines.launch

// EXACT PREMIUM COLOR PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(
    navController: NavController,
    semester: String,
    classType: String,
    room: String,
    department: String
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: StudentsViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var showAddDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedRoll by remember { mutableStateOf("") }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.loadStudents(semester, classType, room, department)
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
            snackbarHost = { SnackbarHost(snackbarHostState) },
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
            },
            bottomBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 20.dp, start = 20.dp, end = 20.dp)
                        .shadow(18.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                    color = ColorCards,
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        PremiumActionButton(
                            text = "Add Student",
                            icon = Icons.Default.Add,
                            modifier = Modifier.weight(1f),
                            primary = false,
                            onClick = { showAddDialog = true }
                        )

                        PremiumActionButton(
                            text = "Save",
                            icon = Icons.Default.Save,
                            modifier = Modifier.weight(1f),
                            primary = true,
                            onClick = {
                                viewModel.saveStudents(semester, classType, room, department) {
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Students saved successfully")
                                    }
                                }
                            }
                        )
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 20.dp)
            ) {
                // PREMIUM CLASS INFORMATION CARD
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(16.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                    color = ColorCards,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            "Class Information",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        // Neat Grid for Department & Class
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                            InfoItem(
                                label = "Department", 
                                value = department, 
                                modifier = Modifier.weight(1.6f) // Increased weight for long department names
                            )
                            Spacer(Modifier.width(12.dp))
                            InfoItem(
                                label = "Class", 
                                value = classType, 
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            InfoItem(
                                label = "Semester", 
                                value = semester, 
                                modifier = Modifier.weight(1.6f)
                            )
                            Spacer(Modifier.width(12.dp))
                            InfoItem(
                                label = "Room", 
                                value = room, 
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // STUDENTS SECTION HEADER
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Students",
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 22.sp, color = ColorDarkText)
                    )
                    val count = viewModel.tempStudents.size
                    Text(
                        if (count == 1) "1 Student" else "$count Students",
                        style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Medium)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // TABLE CONTAINER WITH PERFECT ALIGNMENT
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                    color = ColorCards,
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        // NEAT STICKY-LIKE HEADER
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(ColorLightGray)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("S.No", modifier = Modifier.width(40.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = ColorPrimaryGray))
                            Text("Name", modifier = Modifier.weight(1f).padding(horizontal = 12.dp), textAlign = TextAlign.Start, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = ColorPrimaryGray))
                            Text("Roll Number", modifier = Modifier.width(100.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = ColorPrimaryGray))
                            Text("Action", modifier = Modifier.width(50.dp), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = ColorPrimaryGray))
                        }

                        if (viewModel.tempStudents.isEmpty()) {
                            // EMPTY STATE
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(48.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.PersonOutline, null, modifier = Modifier.size(48.dp), tint = ColorPrimaryGray.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(16.dp))
                                Text("No students added", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium, color = ColorPrimaryGray))
                                Text("Tap \"Add Student\" to add your first student.", style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray, textAlign = TextAlign.Center))
                            }
                        } else {
                            viewModel.tempStudents.forEachIndexed { index, student ->
                                AlignedStudentRow(
                                    index = index + 1,
                                    name = student.name,
                                    roll = student.roll,
                                    onDelete = {
                                        selectedRoll = student.roll
                                        showDeleteDialog = true
                                    }
                                )
                                if (index < viewModel.tempStudents.size - 1) {
                                    HorizontalDivider(color = ColorLightGray, thickness = 0.8.dp, modifier = Modifier.padding(horizontal = 12.dp))
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(100.dp))
            }
        }

        if (showAddDialog) {
            PremiumAddStudentDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { name, roll, onError ->
                    viewModel.addTempStudent(name, roll, semester, classType, room, department, onError)
                }
            )
        }

        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                containerColor = ColorCards,
                shape = RoundedCornerShape(24.dp),
                title = { Text("Delete Student", fontWeight = FontWeight.Bold, color = ColorDarkText) },
                text = { Text("Are you sure you want to remove this student from the list?", color = ColorPrimaryGray) },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.deleteTempStudent(selectedRoll)
                            showDeleteDialog = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                        shape = RoundedCornerShape(12.dp)
                    ) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteDialog = false }) { Text("Cancel", color = ColorPrimaryGray) }
                }
            )
        }
    }
}

@Composable
fun InfoItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier, horizontalAlignment = Alignment.Start) {
        Text(
            text = label, 
            style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp),
            textAlign = TextAlign.Start
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value, 
            style = MaterialTheme.typography.bodyLarge.copy(color = ColorDarkText, fontWeight = FontWeight.Bold, fontSize = 16.sp),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Start
        )
    }
}

@Composable
fun AlignedStudentRow(
    index: Int,
    name: String,
    roll: String,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Aligned Columns - Matches Header Widths Perfectly
        Text(
            text = String.format("%02d", index), 
            modifier = Modifier.width(40.dp), 
            textAlign = TextAlign.Center, 
            style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontFamily = FontFamily.Monospace)
        )
        Text(
            text = name, 
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp), 
            textAlign = TextAlign.Start, 
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp, color = ColorDarkText)
        )
        Text(
            text = roll, 
            modifier = Modifier.width(100.dp), 
            textAlign = TextAlign.Center, 
            style = MaterialTheme.typography.bodyMedium.copy(color = ColorPrimaryGray, fontSize = 15.sp, fontWeight = FontWeight.Medium, fontFamily = FontFamily.Monospace)
        )
        Box(modifier = Modifier.width(50.dp), contentAlignment = Alignment.Center) {
            IconButton(
                onClick = onDelete, 
                modifier = Modifier.size(36.dp).clip(CircleShape).background(ColorLightGray.copy(alpha = 0.5f))
            ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
fun PremiumActionButton(
    text: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    primary: Boolean = true,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = modifier
            .height(56.dp)
            .graphicsLayer { scaleX = scale; scaleY = scale },
        shape = RoundedCornerShape(16.dp),
        color = if (primary) ColorPrimaryGray else ColorCards,
        contentColor = if (primary) Color.White else ColorPrimaryGray,
        border = if (!primary) BorderStroke(1.5.dp, ColorBorders) else null,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(icon, null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(10.dp))
            Text(text, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumAddStudentDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, (String) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var roll by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .wrapContentHeight()
                .shadow(32.dp, RoundedCornerShape(26.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
            color = ColorCards,
            shape = RoundedCornerShape(26.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp)
            ) {
                Text(
                    "Add Student",
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 28.sp,
                        color = ColorDarkText
                    )
                )
                Spacer(Modifier.height(24.dp))

                PremiumTextField(
                    label = "Name",
                    value = name,
                    onValueChange = { name = it; error = null },
                    placeholder = "Enter student name"
                )

                Spacer(Modifier.height(16.dp))

                PremiumTextField(
                    label = "Roll Number",
                    value = roll,
                    onValueChange = { roll = it; error = null },
                    placeholder = "Enter roll number"
                )

                error?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(it, color = Color.Red, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(start = 4.dp))
                }

                Spacer(Modifier.height(32.dp))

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
                        onClick = {
                            if (name.isBlank() || roll.isBlank()) {
                                error = "Fields cannot be empty"
                                return@Button
                            }
                            onAdd(name.trim(), roll.trim()) { msg -> error = msg }
                            if (error == null) {
                                onDismiss()
                            }
                        },
                        modifier = Modifier.weight(1f).height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold, color = ColorDarkText),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(placeholder, color = ColorPrimaryGray.copy(alpha = 0.6f)) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ColorPrimaryGray,
                unfocusedBorderColor = ColorBorders,
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White
            ),
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.sp, color = ColorDarkText)
        )
    }
}
