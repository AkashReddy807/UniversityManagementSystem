@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.universitymanagementsystem.ui.attendance

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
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
import com.example.universitymanagementsystem.data.model.BiometricAttendanceDetail
import com.example.universitymanagementsystem.data.model.BiometricAttendanceSummary
import com.example.universitymanagementsystem.viewmodel.StudentBiometricAttendanceVMFactory
import com.example.universitymanagementsystem.viewmodel.StudentBiometricAttendanceViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// PREMIUM ERP PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)
private val ColorPrimaryButton = Color(0xFF222222)

@Composable
fun StudentBiometricAttendanceScreen(
    navController: NavController,
    roll: String,
    department: String
) {
    val context = LocalContext.current
    val db = AppDatabase.getDatabase(context)
    val scope = rememberCoroutineScope()

    val viewModel: StudentBiometricAttendanceViewModel = viewModel(
        factory = StudentBiometricAttendanceVMFactory(db.biometricAttendanceDao())
    )

    val summary by viewModel.summary.collectAsState()
    val details by viewModel.details.collectAsState()

    var showDetailsDialog by remember { mutableStateOf(false) }
    var selectedSubject by remember { mutableStateOf("") }
    var isMenuOpen by remember { mutableStateOf(false) }
    var studentName by remember { mutableStateOf("Student") }

    var startAnimations by remember { mutableStateOf(false) }

    LaunchedEffect(roll) {
        viewModel.loadAttendance(roll)
        scope.launch {
            val student = db.studentDao().getStudentByRoll(roll)
            if (student != null) studentName = student.name
        }
        delay(100)
        startAnimations = true
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Subtle AI neural grid pattern (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 48.dp.toPx()
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(gridColor, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }
                // Fingerprint abstract pattern lines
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // PAGE HEADER
                item {
                    Column(modifier = Modifier.padding(bottom = 4.dp)) {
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
                            "View attendance verified through facial recognition.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                // STUDENT INFORMATION CARD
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
                            Box(modifier = Modifier.padding(20.dp)) {
                                // STATUS BADGE
                                Surface(
                                    modifier = Modifier.align(Alignment.TopEnd),
                                    color = ColorCards,
                                    border = BorderStroke(1.dp, ColorBorders),
                                    shape = RoundedCornerShape(100.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Default.Fingerprint, null, modifier = Modifier.size(14.dp), tint = ColorPrimaryGray)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "Biometric Verified",
                                            style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray, fontSize = 10.sp)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    // PROFILE IMAGE
                                    Surface(
                                        modifier = Modifier.size(60.dp),
                                        shape = CircleShape,
                                        color = ColorLightGray,
                                        shadowElevation = 2.dp
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Fingerprint, null, modifier = Modifier.size(32.dp), tint = ColorPrimaryGray)
                                        }
                                    }

                                    Spacer(Modifier.width(16.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            studentName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 20.sp,
                                                color = ColorDarkText
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(roll, color = ColorPrimaryGray, fontSize = 16.sp)
                                        Text(department, color = ColorPrimaryGray, fontSize = 15.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }
                    }
                }

                // BIOMETRIC SUMMARY CARD
                item {
                    val totalSessions = summary.sumOf { it.total }
                    val attendedSessions = summary.sumOf { it.attended }
                    val avgPerc = if (totalSessions > 0) (attendedSessions * 100 / totalSessions) else 0

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ColorBorders)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(
                                "Biometric Summary",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                BiometricStatItem("Verified Sessions", "$attendedSessions Sessions")
                                BiometricStatItem("Attendance", "$avgPerc%")
                                BiometricStatItem("Last Verification", "25-06-2026")
                            }
                        }
                    }
                }

                // SECTION TITLE
                item {
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            "Subject Performance",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = ColorDarkText
                            )
                        )
                        Text(
                            "${summary.size} Subjects",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }

                if (summary.isEmpty()) {
                    item {
                        PremiumBiometricEmptyState { viewModel.loadAttendance(roll) }
                    }
                } else {
                    items(summary) { item ->
                        SubjectBiometricPerformanceCard(item) {
                            selectedSubject = item.subject
                            viewModel.loadDetails(roll, item.subject)
                            showDetailsDialog = true
                        }
                    }
                    
                    // RECENT VERIFICATION CARD
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = ColorCards,
                            shape = RoundedCornerShape(18.dp),
                            border = BorderStroke(1.dp, ColorLightGray)
                        ) {
                            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Recent Verification", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold))
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text("Last Verified Date", color = ColorPrimaryGray, fontSize = 12.sp)
                                        Text("25-06-2026", fontWeight = FontWeight.Medium, color = ColorDarkText)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("Method", color = ColorPrimaryGray, fontSize = 12.sp)
                                        Text("AI Face Recognition", fontWeight = FontWeight.Medium, color = ColorDarkText)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Status", color = ColorPrimaryGray, fontSize = 12.sp)
                                        Text("Verified Successfully", fontWeight = FontWeight.Bold, color = ColorPrimaryGray)
                                    }
                                }
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(24.dp)) }
            }
        }

        // SIDE MENU OVERLAY (Simplified)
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
                    Text("Menu", style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold))
                    Spacer(Modifier.height(32.dp))
                    Text("Settings", modifier = Modifier.padding(vertical = 12.dp))
                    Text("Help & Support", modifier = Modifier.padding(vertical = 12.dp))
                    Spacer(Modifier.weight(1f))
                    Text("University Management System v1.0", style = MaterialTheme.typography.labelSmall.copy(color = ColorPrimaryGray))
                }
            }
        }
    }

    if (showDetailsDialog) {
        PremiumBiometricHistoryDialog(
            subject = selectedSubject,
            details = details,
            onClose = { showDetailsDialog = false }
        )
    }
}

@Composable
fun BiometricStatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = ColorPrimaryGray, fontSize = 12.sp)
        Text(value, fontWeight = FontWeight.Bold, color = ColorDarkText, fontSize = 14.sp)
    }
}

@Composable
fun SubjectBiometricPerformanceCard(
    item: BiometricAttendanceSummary,
    onViewDetails: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
        color = ColorCards,
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(item.subject, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp, color = ColorDarkText))
                    Text("Faculty: ${item.faculty}", fontSize = 15.sp, color = ColorPrimaryGray)
                    Text("Verified Sessions: ${item.attended}", fontSize = 14.sp, color = ColorPrimaryGray)
                }
                
                CircularGrayscalePercentageIndicator(item.percentage)
            }

            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${item.attended} / ${item.total} Sessions",
                    fontSize = 14.sp,
                    color = ColorPrimaryGray,
                    fontWeight = FontWeight.Medium
                )
                
                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ColorBorders),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorDarkText)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("View Details", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold))
                        Spacer(Modifier.width(6.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun CircularGrayscalePercentageIndicator(percentage: Int) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(64.dp)) {
        CircularProgressIndicator(
            progress = { percentage / 100f },
            modifier = Modifier.fillMaxSize(),
            color = ColorPrimaryGray,
            strokeWidth = 6.dp,
            trackColor = ColorLightGray,
            strokeCap = StrokeCap.Round
        )
        Text(
            text = "$percentage%",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = ColorDarkText
        )
    }
}

@Composable
fun PremiumBiometricEmptyState(onRefresh: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = ColorCards,
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(80.dp).clip(CircleShape).background(ColorLightGray),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Fingerprint, null, modifier = Modifier.size(40.dp), tint = ColorPrimaryGray)
            }
            Spacer(Modifier.height(20.dp))
            Text("No Biometric Records", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = ColorDarkText))
            Spacer(Modifier.height(8.dp))
            Text(
                "Your biometric attendance will appear here once your face has been successfully verified during attendance sessions.",
                textAlign = TextAlign.Center,
                color = ColorPrimaryGray,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onRefresh,
                colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryButton),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Refresh, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Refresh Records")
                }
            }
        }
    }
}

@Composable
fun PremiumBiometricHistoryDialog(
    subject: String,
    details: List<BiometricAttendanceDetail>,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Close", color = ColorDarkText, fontWeight = FontWeight.Bold)
            }
        },
        title = { 
            Column {
                Text(subject, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                Text("Verification History", style = MaterialTheme.typography.bodySmall, color = ColorPrimaryGray)
            }
        },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 400.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                details.forEach { detail ->
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ColorLightGray.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(0.5.dp, ColorBorders)
                    ) {
                        Row(
                            Modifier.padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(detail.date, color = ColorDarkText, fontWeight = FontWeight.Medium)
                            
                            Surface(
                                color = ColorCards,
                                border = BorderStroke(1.dp, ColorBorders),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(
                                    text = detail.status,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    color = if (detail.status == "Present") ColorDarkText else ColorPrimaryGray,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = ColorCards
    )
}
