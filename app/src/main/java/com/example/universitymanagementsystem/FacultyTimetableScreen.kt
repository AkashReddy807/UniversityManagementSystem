package com.example.universitymanagementsystem

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.universitymanagementsystem.data.model.FacultyTimetableEntry
import com.example.universitymanagementsystem.ui.timetable.FacultyTimetableViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultyTimetableScreen(
    navController: NavController,
    facultyName: String
) {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val viewModel: FacultyTimetableViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    var isMenuOpen by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var infoDialogContent by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }

    LaunchedEffect(facultyName) {
        viewModel.loadFacultyTimetable(facultyName)
    }

    Box(modifier = Modifier.fillMaxSize().background(AppColors.appBackground)) {

        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text("University Management System", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            Text(
                                "Faculty Schedule",
                                style = MaterialTheme.typography.bodySmall,
                                color = AppColors.grayDark
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = AppColors.black
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { isMenuOpen = !isMenuOpen }) {
                            Icon(
                                Icons.Default.Menu,
                                contentDescription = "Menu",
                                tint = AppColors.black
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = AppColors.grayLight,
                        titleContentColor = AppColors.black
                    )
                )
            },
            containerColor = Color.Transparent
        ) { padding ->

            Column(
                modifier = Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                // ✅ PREMIUM HEADER CARD
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.white)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            "JNTU COLLEGE OF ENGINEERING HYDERABAD",
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center,
                            color = AppColors.primaryDark,
                            fontSize = 16.sp
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "Department of Computer Science and Engineering",
                            textAlign = TextAlign.Center,
                            color = AppColors.grayDark,
                            fontSize = 14.sp
                        )

                        Spacer(Modifier.height(16.dp))

                        Surface(
                            color = AppColors.primaryLight.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                "Faculty: $facultyName",
                                fontWeight = FontWeight.Bold,
                                color = AppColors.primaryDark,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ✅ TIMETABLE SECTION
                Text(
                    "Weekly Timetable",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.primaryDark,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(4.dp),
                    colors = CardDefaults.cardColors(containerColor = AppColors.white)
                ) {
                    Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
                        Column {
                            FacultyTimeHeaderRow(viewModel.timeSlots)

                            for (day in viewModel.days) {
                                FacultyTimetableDayRow(
                                    day = day,
                                    timeSlots = viewModel.timeSlots,
                                    timetable = viewModel.timetable
                                )
                                HorizontalDivider(color = AppColors.grayLight.copy(alpha = 0.5f))
                            }
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                // ✅ CLASS DETAILS
                Text(
                    "Current Assignments",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.primaryDark,
                    modifier = Modifier.padding(start = 4.dp, bottom = 12.dp)
                )

                val classDetails = extractClassDetails(viewModel.timetable)

                for (detail in classDetails) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.white),
                        elevation = CardDefaults.cardElevation(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(AppColors.primaryLight, RoundedCornerShape(3.dp))
                            )
                            Spacer(Modifier.width(16.dp))
                            Text(
                                detail,
                                style = MaterialTheme.typography.bodyMedium,
                                color = AppColors.black,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // ✅ SIDE MENU
        if (isMenuOpen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AppColors.black.copy(0.6f))
                    .clickable { isMenuOpen = false }
                    .zIndex(2f)
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .fillMaxWidth(0.75f)
                    .fillMaxHeight(),
                color = AppColors.white,
                tonalElevation = 8.dp
            ) {
                Column(modifier = Modifier.padding(top = 60.dp, start = 24.dp, end = 24.dp)) {
                    Text("SYSTEM MENU", style = MaterialTheme.typography.labelLarge, color = AppColors.grayMedium)
                    Spacer(Modifier.height(32.dp))

                    FacultyMenuListItem("About Portal", Icons.Default.Menu) {
                        isMenuOpen = false
                        infoDialogContent = { Text("Faculty Academic Portal v2.0", Modifier.padding(16.dp)) }
                        showInfoDialog = true
                    }

                    FacultyMenuListItem("Support Hub", Icons.Default.Menu) {
                        isMenuOpen = false
                        infoDialogContent = { Text("Contact: helpdesk@university.edu", Modifier.padding(16.dp)) }
                        showInfoDialog = true
                    }
                }
            }
        }

        if (showInfoDialog) {
            AlertDialog(
                onDismissRequest = { showInfoDialog = false },
                confirmButton = {
                    TextButton(onClick = { showInfoDialog = false }) {
                        Text("Dismiss", color = AppColors.primaryDark)
                    }
                },
                text = { infoDialogContent?.invoke() },
                shape = RoundedCornerShape(20.dp),
                containerColor = AppColors.white
            )
        }
    }
}

@Composable
fun FacultyMenuListItem(text: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = AppColors.primaryDark, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(text, fontWeight = FontWeight.Bold, fontSize = 17.sp, color = AppColors.black)
    }
}

@Composable
fun FacultyTimeHeaderRow(times: List<String>) {
    Row(
        modifier = Modifier
            .background(AppColors.primaryDark)
            .padding(vertical = 12.dp)
    ) {
        Text(
            "DAY",
            modifier = Modifier.width(100.dp).padding(start = 16.dp),
            color = AppColors.white,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp
        )

        times.forEach { time ->
            Text(
                time,
                modifier = Modifier.width(220.dp),
                color = AppColors.white,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun FacultyTimetableDayRow(
    day: String,
    timeSlots: List<String>,
    timetable: List<FacultyTimetableEntry>
) {
    Row(
        modifier = Modifier.padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Text(
            day,
            modifier = Modifier.width(100.dp).padding(start = 16.dp),
            fontWeight = FontWeight.ExtraBold,
            color = AppColors.primaryDark
        )

        var skipNext = false

        timeSlots.forEach { time ->

            if (skipNext) {
                skipNext = false
                return@forEach
            }

            val entry = timetable.firstOrNull {
                it.day.equals(day, true) &&
                        it.timeSlot.equals(time, true)
            }

            val isLabStart =
                entry?.twoSections == true &&
                        (time == "10:00 AM - 11:30 AM" || time == "2:00 PM - 3:30 PM")

            val cellWidth =
                if (isLabStart) {
                    skipNext = true
                    440.dp
                } else {
                    220.dp
                }

            Box(
                modifier = Modifier
                    .width(cellWidth)
                    .height(60.dp)
                    .padding(horizontal = 8.dp)
                    .background(
                        if (entry != null) AppColors.primaryLight.copy(alpha = 0.05f) else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        if (entry != null) 1.dp else 0.dp,
                        if (entry != null) AppColors.primaryLight.copy(alpha = 0.2f) else Color.Transparent,
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (entry != null) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = entry.subject,
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            color = AppColors.primaryDark,
                            fontSize = 14.sp
                        )
                        if (entry.twoSections) {
                            Text(
                                "MERGED SESSION",
                                style = MaterialTheme.typography.labelSmall,
                                color = AppColors.primaryLight,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }
                }
            }
        }
    }
}

fun extractClassDetails(
    timetable: List<FacultyTimetableEntry>
): List<String> {
    return timetable
        .distinctBy { it.subject + it.classType + it.semester + it.room }
        .map { entry ->
            if (entry.twoSections) {
                "${entry.subject} LAB – ${entry.classType} | Sem ${entry.semester} | Room ${entry.room}"
            } else {
                "${entry.subject} – ${entry.classType} | Sem ${entry.semester} | Room ${entry.room}"
            }
        }
}
