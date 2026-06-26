package com.example.universitymanagementsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ContactSupport
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.universitymanagementsystem.ui.attendance.*
import com.example.universitymanagementsystem.ui.assignfaculty.AssignFacultyScreen
import com.example.universitymanagementsystem.ui.students.StudentListScreen
import com.example.universitymanagementsystem.ui.timetable.FacultyTimetableScreen
import com.example.universitymanagementsystem.ui.timetable.TimetableWebViewScreen
import com.example.universitymanagementsystem.ui.timetable.ViewTimetableScreen
import com.example.universitymanagementsystem.viewmodel.FacultySessionViewModel
import com.example.universitymanagementsystem.viewmodel.TimetableViewModel

@OptIn(ExperimentalMaterial3Api::class)
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val sessionViewModel: FacultySessionViewModel = viewModel()

            NavHost(navController = navController, startDestination = Screen.Home.route) {
                composable(Screen.Home.route) { UniversityApp(navController) }
                composable(Screen.Signup.route) { SignupRoleScreen(navController = navController) }
                composable(Screen.Login.route) { LoginRoleScreen(navController = navController) }

                /* ---------- AUTH DESTINATIONS ---------- */
                composable(Screen.AdminLogin.route) { AdminLoginScreen(navController = navController) }
                composable(Screen.FacultyLogin.route) {
                    FacultyLoginScreen(navController = navController, sessionViewModel = sessionViewModel)
                }
                composable(Screen.StudentLogin.route) { StudentLoginScreen(navController = navController) }

                composable(Screen.AdminSignup.route) { AdminSignupScreen(navController = navController) }
                overrideFacultySignup(this, navController, sessionViewModel)
                composable(Screen.StudentSignup.route) { StudentSignupScreen(navController = navController) }

                /* ---------- STUDENT HOME ---------- */
                composable(
                    route = Screen.StudentHome.route,
                    arguments = listOf(
                        navArgument("name") { type = NavType.StringType },
                        navArgument("roll") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    StudentHomeScreen(
                        navController = navController,
                        studentName = backStackEntry.arguments?.getString("name") ?: "",
                        rollNo = backStackEntry.arguments?.getString("roll") ?: "",
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                /* ---------- ADMIN DESTINATIONS ---------- */
                composable(
                    route = Screen.AdminTimetable.route,
                    arguments = listOf(navArgument("department") { type = NavType.StringType })
                ) { backStackEntry ->
                    AdminTimetableSelectionScreen(
                        navController = navController,
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.AssignFaculty.route,
                    arguments = listOf(
                        navArgument("semester") { type = NavType.StringType },
                        navArgument("classType") { type = NavType.StringType },
                        navArgument("room") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    AssignFacultyScreen(
                        navController = navController,
                        semester = backStackEntry.arguments?.getString("semester") ?: "",
                        classType = backStackEntry.arguments?.getString("classType") ?: "",
                        room = backStackEntry.arguments?.getString("room") ?: "",
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.StudentList.route,
                    arguments = listOf(
                        navArgument("semester") { type = NavType.StringType },
                        navArgument("classType") { type = NavType.StringType },
                        navArgument("room") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStack ->
                    StudentListScreen(
                        navController,
                        semester = backStack.arguments?.getString("semester") ?: "",
                        classType = backStack.arguments?.getString("classType") ?: "",
                        room = backStack.arguments?.getString("room") ?: "",
                        department = backStack.arguments?.getString("department") ?: ""
                    )
                }

                /* ---------- FACULTY DESTINATIONS ---------- */
                composable(Screen.FacultyHome.route) {
                    FacultyHomeScreen(navController = navController, sessionViewModel = sessionViewModel)
                }

                composable(
                    route = Screen.FacultyTimetable.route,
                    arguments = listOf(navArgument("facultyName") { type = NavType.StringType })
                ) { backStackEntry ->
                    FacultyTimetableScreen(
                        navController = navController,
                        facultyName = backStackEntry.arguments?.getString("facultyName") ?: ""
                    )
                }

                composable(
                    route = Screen.FacultyAttendance.route,
                    arguments = listOf(
                        navArgument("facultyName") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    FacultyAttendanceSelectionScreen(
                        navController = navController,
                        facultyName = backStackEntry.arguments?.getString("facultyName") ?: "",
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.AttendanceMarking.route,
                    arguments = listOf(
                        navArgument("faculty") { type = NavType.StringType },
                        navArgument("classType") { type = NavType.StringType },
                        navArgument("semester") { type = NavType.StringType },
                        navArgument("date") { type = NavType.StringType },
                        navArgument("subject") { type = NavType.StringType },
                        navArgument("room") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    AttendanceMarkingScreen(
                        navController = navController,
                        facultyName = backStackEntry.arguments?.getString("faculty") ?: "",
                        classType = backStackEntry.arguments?.getString("classType") ?: "",
                        semester = backStackEntry.arguments?.getString("semester") ?: "",
                        date = backStackEntry.arguments?.getString("date") ?: "",
                        subject = backStackEntry.arguments?.getString("subject") ?: "",
                        room = backStackEntry.arguments?.getString("room") ?: "",
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.Biometric.route,
                    arguments = listOf(
                        navArgument("facultyName") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStack ->
                    FacultyBiometricAttendanceSelectionScreen(
                        navController = navController,
                        facultyName = backStack.arguments?.getString("facultyName") ?: "",
                        department = backStack.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.BiometricCamera.route,
                    arguments = listOf(
                        navArgument("facultyName") { type = NavType.StringType },
                        navArgument("classType") { type = NavType.StringType },
                        navArgument("semester") { type = NavType.StringType },
                        navArgument("date") { type = NavType.StringType },
                        navArgument("room") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType },
                        navArgument("subject") { type = NavType.StringType }
                    )
                ) { backStack ->
                    BiometricCameraScreen(
                        navController = navController,
                        facultyName = backStack.arguments?.getString("facultyName") ?: "",
                        classType = backStack.arguments?.getString("classType") ?: "",
                        semester = backStack.arguments?.getString("semester") ?: "",
                        date = backStack.arguments?.getString("date") ?: "",
                        room = backStack.arguments?.getString("room") ?: "",
                        department = backStack.arguments?.getString("department") ?: "",
                        subject = backStack.arguments?.getString("subject") ?: ""
                    )
                }

                composable(
                    route = Screen.FacultyBiometricAttendanceList.route,
                    arguments = listOf(
                        navArgument("date") { type = NavType.StringType },
                        navArgument("semester") { type = NavType.StringType },
                        navArgument("classType") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType },
                        navArgument("subject") { type = NavType.StringType }
                    )
                ) { backStack ->
                    FacultyBiometricAttendanceListScreen(
                        navController = navController,
                        date = backStack.arguments?.getString("date") ?: "",
                        semester = backStack.arguments?.getString("semester") ?: "",
                        classType = backStack.arguments?.getString("classType") ?: "",
                        department = backStack.arguments?.getString("department") ?: "",
                        subject = backStack.arguments?.getString("subject") ?: ""
                    )
                }

                /* ---------- STUDENT ATTENDANCE & BIOMETRIC ---------- */
                composable(
                    route = Screen.StudentAttendance.route,
                    arguments = listOf(
                        navArgument("roll") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStack ->
                    StudentAttendanceScreen(
                        navController = navController,
                        roll = backStack.arguments?.getString("roll") ?: "",
                        department = backStack.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.StudentBiometricAttendance.route,
                    arguments = listOf(
                        navArgument("roll") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    StudentBiometricAttendanceScreen(
                        navController = navController,
                        roll = backStackEntry.arguments?.getString("roll") ?: "",
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                composable(
                    route = Screen.FaceRegister.route,
                    arguments = listOf(
                        navArgument("roll") { type = NavType.StringType },
                        navArgument("name") { type = NavType.StringType },
                        navArgument("email") { type = NavType.StringType },
                        navArgument("department") { type = NavType.StringType },
                        navArgument("course") { type = NavType.StringType },
                        navArgument("yearSem") { type = NavType.StringType },
                        navArgument("password") { type = NavType.StringType }
                    )
                ) { backStackEntry ->
                    FaceRegisterScreen(
                        navController = navController,
                        roll = backStackEntry.arguments?.getString("roll") ?: "",
                        name = backStackEntry.arguments?.getString("name") ?: "",
                        email = backStackEntry.arguments?.getString("email") ?: "",
                        department = backStackEntry.arguments?.getString("department") ?: "",
                        course = backStackEntry.arguments?.getString("course") ?: "",
                        yearSem = backStackEntry.arguments?.getString("yearSem") ?: "",
                        password = backStackEntry.arguments?.getString("password") ?: ""
                    )
                }

                /* ---------- STUDENT TIMETABLE ---------- */
                composable(
                    route = Screen.StudentTimetableSelect.route,
                    arguments = listOf(navArgument("department") { type = NavType.StringType })
                ) { backStackEntry ->
                    StudentTimetableSelectionScreen(
                        navController = navController,
                        department = backStackEntry.arguments?.getString("department") ?: ""
                    )
                }

                /* ---------- TIMETABLE GRAPH ---------- */
                navigation(
                    startDestination = Screen.TimetableWebView.route,
                    route = "timetable_graph"
                ) {
                    composable(
                        route = Screen.TimetableWebView.route,
                        arguments = listOf(
                            navArgument("semester") { type = NavType.StringType },
                            navArgument("classType") { type = NavType.StringType },
                            navArgument("room") { type = NavType.StringType },
                            navArgument("department") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("timetable_graph")
                        }
                        val timetableViewModel: TimetableViewModel = viewModel(parentEntry)
                        TimetableWebViewScreen(
                            navController = navController,
                            semester = backStackEntry.arguments?.getString("semester") ?: "",
                            classType = backStackEntry.arguments?.getString("classType") ?: "",
                            room = backStackEntry.arguments?.getString("room") ?: "",
                            department = backStackEntry.arguments?.getString("department") ?: ""
                        )
                    }

                    composable(
                        route = Screen.ViewTimetable.route,
                        arguments = listOf(
                            navArgument("semester") { type = NavType.StringType },
                            navArgument("classType") { type = NavType.StringType },
                            navArgument("room") { type = NavType.StringType },
                            navArgument("department") { type = NavType.StringType }
                        )
                    ) { backStackEntry ->
                        val parentEntry = remember(backStackEntry) {
                            navController.getBackStackEntry("timetable_graph")
                        }
                        val timetableViewModel: TimetableViewModel = viewModel(parentEntry)
                        ViewTimetableScreen(
                            navController = navController,
                            semester = backStackEntry.arguments?.getString("semester") ?: "",
                            classType = backStackEntry.arguments?.getString("classType") ?: "",
                            room = backStackEntry.arguments?.getString("room") ?: "",
                            department = backStackEntry.arguments?.getString("department") ?: "",
                            viewModel = timetableViewModel
                        )
                    }
                }
            }
        }
    }

    private fun overrideFacultySignup(navGraphBuilder: androidx.navigation.NavGraphBuilder, navController: NavController, sessionViewModel: FacultySessionViewModel) {
        navGraphBuilder.composable(Screen.FacultySignup.route) {
            FacultySignupScreen(navController = navController, sessionViewModel = sessionViewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UniversityApp(navController: NavController) {
    var isMenuOpen by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()

    Box(modifier = Modifier.fillMaxSize()) {
        // FULL SCREEN BACKGROUND
        Image(
            painter = painterResource(id = R.drawable.back),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        
        // SOFT OFF-WHITE OVERLAY (88% opacity as requested 85-90%)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(AppColors.background.copy(alpha = 0.88f))
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    color = AppColors.background.copy(alpha = 0.7f), // Semi-transparent
                    border = BorderStroke(0.5.dp, AppColors.lightBorder)
                ) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "University Management System",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 18.sp,
                                    fontFamily = FontFamily.Serif
                                ),
                                color = AppColors.darkText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { isMenuOpen = !isMenuOpen }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = AppColors.darkText)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        modifier = Modifier.blur(if (isMenuOpen) 4.dp else 0.dp) // Glassmorphism-ish
                    )
                }
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(scrollState)
            ) {
                HomeScreenContent(navController = navController)
            }
        }

        // SIDE MENU
        AnimatedVisibility(visible = isMenuOpen, enter = fadeIn(), exit = fadeOut()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.2f))
                    .clickable { isMenuOpen = false }
                    .zIndex(10f)
            )
        }

        AnimatedVisibility(
            visible = isMenuOpen,
            enter = slideInHorizontally(initialOffsetX = { it }, animationSpec = tween(300)),
            exit = slideOutHorizontally(targetOffsetX = { it }, animationSpec = tween(300))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(0.75f)
                    .align(Alignment.TopEnd)
                    .background(AppColors.background)
                    .zIndex(11f)
                    .padding(top = 80.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    DrawerMenuItem("Home", Icons.Default.Home) { isMenuOpen = false }
                    DrawerMenuItem("About", Icons.Default.Info) { isMenuOpen = false }
                    DrawerMenuItem("Contact", Icons.AutoMirrored.Filled.ContactSupport) { isMenuOpen = false }
                    DrawerMenuItem("Login", Icons.AutoMirrored.Filled.Login) { 
                        isMenuOpen = false
                        navController.navigate(Screen.Login.route)
                    }
                }
            }
        }
    }
}

@Composable
fun DrawerMenuItem(title: String, icon: ImageVector, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = AppColors.primaryGray, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.width(16.dp))
        Text(title, color = AppColors.darkText, fontSize = 18.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun HomeScreenContent(navController: NavController) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp
    
    val headingSize = when {
        screenWidth >= 1024.dp -> 56.sp
        screenWidth >= 768.dp -> 48.sp
        else -> 40.sp
    }

    // Hero Section
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp, bottom = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Hero Icon (Animated floating)
        val infiniteTransition = rememberInfiniteTransition(label = "icon")
        val floatOffset by infiniteTransition.animateFloat(
            initialValue = -5f,
            targetValue = 5f,
            animationSpec = infiniteRepeatable(tween(2000, easing = LinearOutSlowInEasing), RepeatMode.Reverse),
            label = "float"
        )

        Icon(
            Icons.Default.Schedule,
            contentDescription = null,
            tint = AppColors.primaryGray,
            modifier = Modifier
                .size(80.dp)
                .graphicsLayer { translationY = floatOffset }
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        Text(
            text = "TIME TABLE\nMANAGEMENT",
            style = MaterialTheme.typography.displayMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = headingSize,
                fontFamily = FontFamily.Serif,
                lineHeight = headingSize * 1.15f,
                letterSpacing = 1.sp
            ),
            color = AppColors.darkText,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Streamline timetable scheduling, faculty allocation, attendance tracking, and academic planning through a modern university management platform.",
            style = MaterialTheme.typography.bodyMedium.copy(
                fontSize = 15.sp,
                lineHeight = 22.sp
            ),
            color = AppColors.primaryGray,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 320.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // CTA Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)
        ) {
            Button(
                onClick = { navController.navigate(Screen.Signup.route) },
                modifier = Modifier
                    .width(130.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.primaryGray),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
            ) {
                Text("Sign Up", fontWeight = FontWeight.Bold)
            }

            OutlinedButton(
                onClick = { navController.navigate(Screen.Login.route) },
                modifier = Modifier
                    .width(130.dp)
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, AppColors.primaryGray),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppColors.primaryGray)
            ) {
                Text("Login", fontWeight = FontWeight.Bold)
            }
        }
    }

    Spacer(modifier = Modifier.height(60.dp))


    // Features Section
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text("System Modules", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = AppColors.darkText)
        Spacer(Modifier.height(20.dp))
        val features = listOf(
            "Timetable Management" to Icons.AutoMirrored.Filled.EventNote,
            "Faculty Management" to Icons.Default.PersonOutline,
            "Attendance Tracking" to Icons.Default.CheckCircleOutline,
            "Student Records" to Icons.Default.AssignmentInd,
            "Exam Scheduling" to Icons.Default.PendingActions,
            "Performance Analytics" to Icons.Default.BarChart
        )
        
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            features.chunked(2).forEach { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    pair.forEach { feature ->
                        FeatureCard(feature.first, feature.second, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }


    Spacer(modifier = Modifier.height(80.dp))

    // Footer
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.lightBorder.copy(alpha = 0.3f))
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("University Management System", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = AppColors.darkText)
        Spacer(Modifier.height(8.dp))
        Text("Smart Academic Scheduling Platform", fontSize = 14.sp, color = AppColors.primaryGray)
        Spacer(Modifier.height(24.dp))
        Text("© 2026 University Management System. All rights reserved.", fontSize = 12.sp, color = AppColors.primaryGray)
    }
}

@Composable
fun StatCard(label: String, value: String) {
    Card(
        modifier = Modifier.size(width = 140.dp, height = 100.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.background.copy(alpha = 0.4f)),
        border = BorderStroke(0.5.dp, AppColors.lightBorder)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = AppColors.darkText)
            Text(label, fontSize = 14.sp, color = AppColors.primaryGray)
        }
    }
}

@Composable
fun FeatureCard(title: String, icon: ImageVector, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.height(120.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AppColors.background.copy(alpha = 0.5f)),
        border = BorderStroke(0.5.dp, AppColors.lightBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = AppColors.primaryGray, modifier = Modifier.size(32.dp))
            Spacer(modifier = Modifier.height(12.dp))
            Text(title, textAlign = TextAlign.Center, fontSize = 13.sp, fontWeight = FontWeight.Medium, color = AppColors.darkText)
        }
    }
}
