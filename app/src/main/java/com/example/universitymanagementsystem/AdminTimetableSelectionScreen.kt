package com.example.universitymanagementsystem

import android.app.Application
import android.widget.Toast
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Menu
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
import com.example.universitymanagementsystem.viewmodel.AdminTimetableViewModel

// EXACT PREMIUM COLOR PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminTimetableSelectionScreen(
    navController: NavController,
    department: String,
    selectedClass: String = "",
    semester: String = "",
    room: String = ""
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: AdminTimetableViewModel = viewModel(
        factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var classValue by remember { mutableStateOf(selectedClass) }
    var semesterValue by remember { mutableStateOf(semester) }
    var roomValue by remember { mutableStateOf(room) }

    val classOptions = listOf("Regular", "IDP", "IDDMP")
    val semesterOptions = remember(classValue) {
        if (classValue == "IDP") (1..5).flatMap { listOf("${it}-1", "${it}-2") }
        else (1..4).flatMap { listOf("${it}-1", "${it}-2") }
    }
    val roomOptions = (1..12).map { "G$it" } + (101..109).map { "$it" } + (201..209).map { "$it" }

    val isFormValid = classValue.isNotBlank() && semesterValue.isNotBlank() && roomValue.isNotBlank()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle Academic Geometry / Grid Pattern (2-3% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 48.dp.toPx()
                
                // Vertical lines
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                // Horizontal lines
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }
                
                // Abstract geometry lines
                drawLine(gridColor, Offset(0f, size.height * 0.1f), Offset(size.width, size.height * 0.4f), strokeWidth * 2)
                drawLine(gridColor, Offset(size.width, size.height * 0.7f), Offset(0f, size.height * 0.9f), strokeWidth * 2)
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // PREMIUM FIXED HEADER (72dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .height(72.dp),
                    color = ColorLightGray.copy(alpha = 0.85f), // Glass-like effect
                    border = BorderStroke(0.5.dp, ColorBorders)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ColorDarkText)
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
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = ColorDarkText)
                        }
                    }
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // ADMIN INFORMATION BAR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Admin  •  $department Department",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = ColorPrimaryGray,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // HERO SECTION
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Business,
                        contentDescription = null,
                        modifier = Modifier.size(72.dp),
                        tint = ColorPrimaryGray
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Configure Academic Schedule",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = ColorDarkText,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Serif
                        )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Set up class schedules and room assignments.",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = ColorPrimaryGray,
                            textAlign = TextAlign.Center
                        )
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // FORM CONTAINER
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .shadow(
                            elevation = 25.dp,
                            shape = RoundedCornerShape(24.dp),
                            spotColor = Color.Black.copy(alpha = 0.04f),
                            ambientColor = Color.Transparent
                        ),
                    color = ColorCards,
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp)
                    ) {
                        PremiumDropdown(
                            label = "Class Type",
                            placeholder = "Select Class Type",
                            options = classOptions,
                            selectedValue = classValue,
                            onValueSelected = {
                                classValue = it
                                semesterValue = ""
                            }
                        )

                        PremiumDropdown(
                            label = "Semester",
                            placeholder = "Select Semester",
                            options = semesterOptions,
                            selectedValue = semesterValue,
                            onValueSelected = { semesterValue = it }
                        )

                        PremiumDropdown(
                            label = "Room",
                            placeholder = "Select Room",
                            options = roomOptions,
                            selectedValue = roomValue,
                            onValueSelected = { roomValue = it }
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        // PRIMARY ACTION BUTTON
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

                        Button(
                            enabled = isFormValid,
                            onClick = {
                                viewModel.checkAndProceed(
                                    semester = semesterValue,
                                    classType = classValue,
                                    room = roomValue,
                                    department = department,
                                    onExactMatch = {
                                        navController.navigate(Screen.TimetableWebView.createRoute(semesterValue, classValue, roomValue, department))
                                    },
                                    onRoomConflict = { Toast.makeText(context, "Conflict: Room already occupied", Toast.LENGTH_LONG).show() },
                                    onSemClassConflict = { Toast.makeText(context, "Conflict: Class already assigned elsewhere", Toast.LENGTH_LONG).show() },
                                    onInsertSuccess = {
                                        navController.navigate(Screen.TimetableWebView.createRoute(semesterValue, classValue, roomValue, department))
                                    }
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .shadow(
                                    elevation = if (isPressed) 8.dp else 18.dp,
                                    shape = RoundedCornerShape(28.dp),
                                    spotColor = Color.Black.copy(alpha = 0.08f)
                                ),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ColorPrimaryGray,
                                contentColor = Color.White,
                                disabledContainerColor = ColorLightGray,
                                disabledContentColor = ColorPrimaryGray.copy(alpha = 0.6f)
                            ),
                            interactionSource = interactionSource,
                            contentPadding = PaddingValues(horizontal = 24.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    "Create Timetable",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

            }
        }
    }
}

@Composable
fun PremiumDropdown(
    label: String,
    placeholder: String,
    options: List<String>,
    selectedValue: String,
    onValueSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                color = ColorDarkText
            ),
            modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
        )
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .border(BorderStroke(1.2.dp, ColorBorders), RoundedCornerShape(14.dp))
                .clickable { expanded = !expanded }
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedValue.ifBlank { placeholder },
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 18.sp,
                        color = if (selectedValue.isBlank()) ColorPrimaryGray else ColorDarkText
                    )
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = ColorPrimaryGray,
                    modifier = Modifier.size(28.dp)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier
                    .fillMaxWidth(0.82f)
                    .background(ColorCards)
                    .border(BorderStroke(0.5.dp, ColorBorders), RoundedCornerShape(12.dp))
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyLarge.copy(color = ColorDarkText)
                            )
                        },
                        onClick = {
                            onValueSelected(option)
                            expanded = false
                        },
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)
                    )
                }
            }
        }
    }
}
