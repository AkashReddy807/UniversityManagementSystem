package com.example.universitymanagementsystem

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.outlined.Class
import androidx.compose.material.icons.outlined.Layers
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.ui.components.getSemesterOptions
import com.example.universitymanagementsystem.viewmodel.StudentTimetableVMFactory
import com.example.universitymanagementsystem.viewmodel.StudentTimetableViewModel
import kotlinx.coroutines.delay

// PREMIUM ERP PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentTimetableSelectionScreen(
    navController: NavController,
    department: String
) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)

    val viewModel: StudentTimetableViewModel = viewModel(
        factory = StudentTimetableVMFactory(db.timetableLogDao())
    )

    val room by viewModel.room.collectAsState()
    val loading by viewModel.loading.collectAsState()

    var isMenuOpen by remember { mutableStateOf(false) }
    var startAnimations by remember { mutableStateOf(false) }

    val classOptions = listOf("Regular", "IDP", "IDDMP")
    var selectedClass by remember { mutableStateOf("") }
    var selectedSemester by remember { mutableStateOf("") }
    var attemptedFetch by remember { mutableStateOf(false) }

    val semesterOptions = remember(selectedClass) {
        if (selectedClass.isEmpty()) emptyList() else getSemesterOptions(selectedClass)
    }

    LaunchedEffect(Unit) {
        delay(100)
        startAnimations = true
    }

    LaunchedEffect(room) {
        if (room != null && attemptedFetch) {
            navController.navigate(
                Screen.ViewTimetable.createRoute(
                    semester = selectedSemester,
                    classType = selectedClass,
                    room = room!!,
                    department = department
                )
            )
            attemptedFetch = false
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle Academic Grid pattern (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val strokeWidth = 1.dp.toPx()
                val step = 56.dp.toPx()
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
                horizontalAlignment = Alignment.CenterHorizontally,
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // PAGE HEADER
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 20.dp, bottom = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Surface(
                            modifier = Modifier.size(64.dp),
                            shape = CircleShape,
                            color = ColorLightGray,
                            shadowElevation = 2.dp
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Default.CalendarMonth,
                                    null,
                                    tint = ColorPrimaryGray,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "View Class Timetable",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 28.sp,
                                color = ColorDarkText
                            )
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Select your class and semester to view your timetable.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontSize = 15.sp,
                                textAlign = TextAlign.Center
                            ),
                            modifier = Modifier.padding(horizontal = 40.dp)
                        )
                    }
                }

                // SELECTION CARD
                item {
                    AnimatedVisibility(
                        visible = startAnimations,
                        enter = fadeIn(tween(600)) + slideInVertically(tween(600)) { it / 4 }
                    ) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .shadow(8.dp, RoundedCornerShape(24.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                            color = ColorCards,
                            shape = RoundedCornerShape(24.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                verticalArrangement = Arrangement.spacedBy(18.dp)
                            ) {
                                Text(
                                    "Timetable Selection",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 18.sp,
                                        color = ColorDarkText
                                    )
                                )

                                PremiumSelectionDropdown(
                                    label = "Class",
                                    placeholder = "Select Class",
                                    options = classOptions,
                                    selectedValue = selectedClass,
                                    onValueSelected = {
                                        selectedClass = it
                                        selectedSemester = ""
                                    },
                                    icon = Icons.Outlined.Class
                                )

                                PremiumSelectionDropdown(
                                    label = "Semester",
                                    placeholder = "Select Semester",
                                    options = semesterOptions,
                                    selectedValue = selectedSemester,
                                    onValueSelected = { selectedSemester = it },
                                    icon = Icons.Outlined.Layers
                                )

                                // SELECTION SUMMARY
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.dp, ColorLightGray),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            "Selection Preview",
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = ColorPrimaryGray
                                            )
                                        )
                                        PreviewRow("Class", selectedClass.ifEmpty { "—" })
                                        PreviewRow("Semester", selectedSemester.ifEmpty { "—" })
                                    }
                                }
                            }
                        }
                    }
                }

                // ACTION BUTTON
                item {
                    Spacer(Modifier.height(24.dp))
                    val isEnabled = selectedClass.isNotEmpty() && selectedSemester.isNotEmpty() && !loading
                    Button(
                        onClick = {
                            attemptedFetch = true
                            viewModel.fetchRoom(selectedSemester, selectedClass, department)
                        },
                        enabled = isEnabled,
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .height(56.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ColorPrimaryGray,
                            contentColor = Color.White,
                            disabledContainerColor = ColorBorders,
                            disabledContentColor = Color.White.copy(alpha = 0.6f)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                    ) {
                        if (loading) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("View Timetable", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(Modifier.width(10.dp))
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    if (attemptedFetch && !loading && room == null) {
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "No schedule has been published yet for the selected criteria.",
                            color = Color.Red.copy(alpha = 0.8f),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 40.dp)
                        )
                    }
                }

                // QUICK NOTE CARD
                item {
                    Spacer(Modifier.height(20.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .shadow(4.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                "Quick Note",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = ColorDarkText
                                )
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                NoteItem("Select your enrolled program.")
                                NoteItem("Choose your current semester.")
                                NoteItem("View the latest published timetable.")
                            }
                        }
                    }
                }
            }
        }

        // SIDE MENU OVERLAY (Simplified)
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
                    .fillMaxWidth(0.7f)
                    .fillMaxHeight()
                    .zIndex(11f),
                color = ColorCards,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(24.dp).statusBarsPadding()) {
                    Text("Menu", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(32.dp))
                    Text("Help & Support", modifier = Modifier.clickable { }.padding(vertical = 12.dp))
                    Text("Settings", modifier = Modifier.clickable { }.padding(vertical = 12.dp))
                    Spacer(modifier = Modifier.weight(1f))
                    Text("Version 1.0.2", style = MaterialTheme.typography.labelSmall, color = ColorPrimaryGray)
                }
            }
        }
    }
}

@Composable
fun PreviewRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = ColorPrimaryGray, fontSize = 14.sp)
        Text(value, fontWeight = FontWeight.SemiBold, color = ColorDarkText, fontSize = 14.sp)
    }
}

@Composable
fun NoteItem(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text("• ", color = ColorPrimaryGray, fontWeight = FontWeight.Bold)
        Text(text, style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray, fontSize = 13.sp))
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PremiumSelectionDropdown(
    label: String,
    placeholder: String,
    options: List<String>,
    selectedValue: String,
    onValueSelected: (String) -> Unit,
    icon: ImageVector
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            label,
            style = MaterialTheme.typography.labelMedium.copy(
                color = ColorPrimaryGray,
                fontWeight = FontWeight.Medium,
                fontSize = 15.sp
            )
        )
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .menuAnchor(),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ColorPrimaryGray,
                    unfocusedBorderColor = ColorBorders,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    cursorColor = ColorPrimaryGray
                ),
                leadingIcon = {
                    Icon(icon, null, tint = ColorPrimaryGray, modifier = Modifier.size(20.dp))
                },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                },
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    color = ColorDarkText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(ColorCards).border(1.dp, ColorBorders, RoundedCornerShape(12.dp))
            ) {
                if (options.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text("No options available", color = ColorPrimaryGray) },
                        onClick = { }
                    )
                } else {
                    options.forEach { option ->
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    option, 
                                    style = MaterialTheme.typography.bodyLarge.copy(color = ColorDarkText)
                                ) 
                            },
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
}
