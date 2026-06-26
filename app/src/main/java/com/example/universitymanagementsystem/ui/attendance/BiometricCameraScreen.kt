@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.universitymanagementsystem.ui.attendance

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.*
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
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.universitymanagementsystem.Screen
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.BiometricAttendanceEntity
import com.example.universitymanagementsystem.data.repository.BiometricAttendanceRepository
import com.example.universitymanagementsystem.face.*
import com.example.universitymanagementsystem.ml.FaceEmbeddingHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

// PREMIUM PALETTE
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)
private val ColorPrimaryAction = Color(0xFF222222)

@Composable
fun BiometricCameraScreen(
    navController: NavController,
    facultyName: String,
    classType: String,
    semester: String,
    date: String,
    room: String,
    department: String,
    subject: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isMenuOpen by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    var presentCount by remember { mutableIntStateOf(0) }

    val db = AppDatabase.getDatabase(context)
    val faceDao = db.faceDao()
    val studentDao = db.studentDao()
    val studentsDao = db.studentsDao()
    val attendanceDao = db.biometricAttendanceDao()
    val embeddingHelper = remember { FaceEmbeddingHelper(context) }

    var startAnimations by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        FaceDetectorHelper.initDetector(context)
        presentCount = attendanceDao.getForSession(date, semester, classType, subject).size
        delay(100)
        startAnimations = true
    }

    // 📸 CAMERA LAUNCHER
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri?.let { uri ->
                isProcessing = true
                scope.launch {
                    val bitmap = FaceUtils.loadFixedBitmap(context, uri)
                    if (bitmap != null) {
                        processAndRecord(
                            bitmap, context, embeddingHelper, faceDao, studentDao, studentsDao,
                            attendanceDao, facultyName, semester, classType, date, room, department, subject
                        )
                        presentCount = attendanceDao.getForSession(date, semester, classType, subject).size
                    }
                    isProcessing = false
                }
            }
        }
    }

    // 🖼 GALLERY LAUNCHER
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            isProcessing = true
            scope.launch {
                val bitmap = FaceUtils.loadFixedBitmap(context, it)
                if (bitmap != null) {
                    processAndRecord(
                        bitmap, context, embeddingHelper, faceDao, studentDao, studentsDao,
                        attendanceDao, facultyName, semester, classType, date, room, department, subject
                    )
                    presentCount = attendanceDao.getForSession(date, semester, classType, subject).size
                }
                isProcessing = false
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorBackground)
            .drawBehind {
                // Very subtle academic grid pattern (2% opacity)
                val gridColor = ColorPrimaryGray.copy(alpha = 0.02f)
                val step = 64.dp.toPx()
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
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // PAGE HEADER
                item {
                    Column {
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
                            "Capture or import attendance for today's session.",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = ColorPrimaryGray,
                                fontSize = 15.sp
                            )
                        )
                    }
                }

                // SESSION INFORMATION CARD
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
                            Column(modifier = Modifier.padding(22.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(ColorPrimaryGray))
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            subject,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 22.sp,
                                                color = ColorDarkText
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        color = ColorCards,
                                        border = BorderStroke(1.dp, ColorBorders),
                                        shape = RoundedCornerShape(100.dp)
                                    ) {
                                        Text(
                                            "Today's Session",
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = ColorPrimaryGray,
                                                fontSize = 11.sp
                                            )
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "$semester ($classType) • Room $room • $facultyName",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = ColorPrimaryGray,
                                        fontSize = 15.sp
                                    )
                                )
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(8.dp)) }

                // PRIMARY ACTIONS
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        if (isProcessing) {
                            Surface(
                                modifier = Modifier.fillMaxWidth().height(200.dp),
                                color = ColorCards,
                                shape = RoundedCornerShape(18.dp),
                                border = BorderStroke(1.dp, ColorLightGray)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    CircularProgressIndicator(color = ColorPrimaryGray, strokeWidth = 3.dp)
                                    Spacer(Modifier.height(20.dp))
                                    Text("Scanning Session Photo...", fontWeight = FontWeight.Bold, color = ColorDarkText)
                                    Text("Identifying student faces using AI", style = MaterialTheme.typography.bodySmall, color = ColorPrimaryGray)
                                }
                            }
                        } else {
                            BiometricActionItem(
                                title = "Capture Session Photo",
                                subtitle = "Capture live classroom image.",
                                icon = Icons.Outlined.PhotoCamera,
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        val uri = CameraUtils.createImageUri(context)
                                        if (uri != null) {
                                            capturedImageUri = uri
                                            cameraLauncher.launch(uri)
                                        } else {
                                            Toast.makeText(context, "Error creating image file", Toast.LENGTH_SHORT).show()
                                        }
                                    } else {
                                        Toast.makeText(context, "Camera permission required", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )

                            BiometricActionItem(
                                title = "Import from Gallery",
                                subtitle = "Choose an existing classroom photo.",
                                icon = Icons.Outlined.Collections,
                                onClick = { galleryLauncher.launch("image/*") }
                            )

                            BiometricActionItem(
                                title = "Attendance Statistics",
                                subtitle = "View attendance reports.",
                                icon = Icons.Outlined.Analytics,
                                onClick = {
                                    navController.navigate(Screen.FacultyBiometricAttendanceList.createRoute(date, semester, classType, department, subject))
                                }
                            )
                        }
                    }
                }

                // SESSION SUMMARY CARD
                item {
                    Spacer(Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.02f)),
                        color = ColorCards,
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, ColorLightGray)
                    ) {
                        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            Text(
                                "Session Summary",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = ColorDarkText)
                            )
                            SummaryDataRow("Subject", subject)
                            SummaryDataRow("Class", "$semester ($classType)")
                            SummaryDataRow("Date", date)
                            SummaryDataRow("Faculty", facultyName)
                            SummaryDataRow("Attendance Status", if (presentCount > 0) "$presentCount Students Marked" else "Pending Capture")
                        }
                    }
                }
                
                item { Spacer(Modifier.height(24.dp)) }
            }
        }
    }
}

@Composable
fun BiometricActionItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "scale")

    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        color = ColorCards,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = if (isPressed) 2.dp else 6.dp,
        interactionSource = interactionSource
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(52.dp),
                shape = CircleShape,
                color = ColorLightGray,
                shadowElevation = 2.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, null, modifier = Modifier.size(24.dp), tint = ColorPrimaryAction)
                }
            }
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = ColorDarkText
                    )
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = ColorPrimaryGray,
                        fontSize = 14.sp
                    )
                )
            }
            Icon(Icons.Default.ChevronRight, null, tint = ColorBorders)
        }
    }
}

@Composable
fun SummaryDataRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = ColorPrimaryGray, fontSize = 14.sp)
        Text(
            value,
            fontWeight = FontWeight.Medium,
            color = ColorDarkText,
            fontSize = 14.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

suspend fun processAndRecord(
    bmp: Bitmap,
    context: android.content.Context,
    embeddingHelper: FaceEmbeddingHelper,
    faceDao: com.example.universitymanagementsystem.data.dao.FaceDao,
    studentDao: com.example.universitymanagementsystem.data.dao.StudentDao,
    studentsDao: com.example.universitymanagementsystem.data.dao.StudentsDao,
    attendanceDao: com.example.universitymanagementsystem.data.dao.BiometricAttendanceDao,
    facultyName: String,
    semester: String,
    classType: String,
    date: String,
    room: String,
    department: String,
    subject: String
) = withContext(Dispatchers.Default) {
    // Resize to high resolution for better face detection in group photos
    val resized = FaceUtils.getResizedBitmap(bmp, 3072)
    
    // Apply adaptive normalization for poor lighting/overexposure
    val normalized = FaceUtils.normalizeImage(resized)
    
    // Detect all faces in the group photo (optimized for 30-60 people)
    val faceRects = FaceDetectorHelper.detectFaces(normalized)

    if (faceRects.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No faces detected. Ensure good lighting and clear visibility.", Toast.LENGTH_LONG).show()
        }
        resized.recycle()
        normalized.recycle()
        return@withContext
    }

    withContext(Dispatchers.Main) {
        Toast.makeText(context, "Detected ${faceRects.size} faces. Processing...", Toast.LENGTH_SHORT).show()
    }

    // Get expected students for this session
    val expectedStudents = studentsDao.getStudentsForAttendance(semester, classType, room)
    
    // Load and decrypt all registered face embeddings
    val encryptedKnown = faceDao.getAllFaces()
    
    android.util.Log.d("processAndRecord", "Total encrypted faces in database: ${encryptedKnown.size}")
    
    val known = encryptedKnown.filter { face ->
        // Filter to only students in this session or include all if no session filter
        val matchesSession = expectedStudents.any { it.roll == face.rollNumber } || expectedStudents.isEmpty()
        android.util.Log.d("processAndRecord", "Face ${face.rollNumber} matches session: $matchesSession")
        matchesSession
    }.mapNotNull {
        try {
            val decrypted = EncryptionUtils.decrypt(it.embedding)
            val embeddingArray = decrypted.split(",").map { v -> v.toFloat() }.toFloatArray()
            android.util.Log.d("processAndRecord", "Successfully decrypted embedding for ${it.rollNumber}, size: ${embeddingArray.size}")
            it.rollNumber to embeddingArray
        } catch (e: Exception) {
            android.util.Log.e("processAndRecord", "Decryption failed for ${it.rollNumber}: ${e.message}", e)
            null
        }
    }

    if (known.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No registered biometric data for this session. Students must register their faces first.", Toast.LENGTH_LONG).show()
        }
        resized.recycle()
        normalized.recycle()
        return@withContext
    }

    android.util.Log.d("processAndRecord", "Processing ${faceRects.size} faces against ${known.size} known embeddings")

    val repo = BiometricAttendanceRepository(attendanceDao)
    var count = 0
    var processedCount = 0
    val recognizedStudents = mutableSetOf<String>() // Track unique students

    // Process each detected face
    for (rect in faceRects) {
        try {
            // Crop face with padding for better recognition
            val padding = (rect.width() * 0.15f).toInt()
            val paddedLeft = (rect.left - padding).coerceAtLeast(0)
            val paddedTop = (rect.top - padding).coerceAtLeast(0)
            val paddedRight = (rect.right + padding).coerceAtMost(normalized.width)
            val paddedBottom = (rect.bottom + padding).coerceAtMost(normalized.height)
            
            val cropped = Bitmap.createBitmap(normalized, paddedLeft, paddedTop, paddedRight - paddedLeft, paddedBottom - paddedTop)
            
            // Generate embedding using TensorFlow Lite
            val embedding = embeddingHelper.getEmbedding(cropped)
            android.util.Log.d("processAndRecord", "Generated embedding for face ${processedCount + 1}")
            
            // Try multiple thresholds for better matching
            val thresholds = listOf(0.75f, 0.70f, 0.65f, 0.60f)
            var matchedRoll: String? = null
            
            for (threshold in thresholds) {
                matchedRoll = FaceMatcher.findBestMatch(embedding, known, threshold = threshold, isGroupPhoto = true)
                if (matchedRoll != null) {
                    android.util.Log.d("processAndRecord", "Matched $matchedRoll at threshold $threshold")
                    break
                }
            }

            if (matchedRoll != null && !recognizedStudents.contains(matchedRoll)) {
                recognizedStudents.add(matchedRoll)
                
                val studentRecord = studentDao.getStudentByRoll(matchedRoll)
                val resolvedName = studentRecord?.name ?: matchedRoll
                
                // Check if already marked for this session
                val existing = attendanceDao.getOne(matchedRoll, date, semester, classType, subject)
                if (existing == null) {
                    repo.insertAndSync(
                        BiometricAttendanceEntity(
                            roll = matchedRoll,
                            studentName = resolvedName, 
                            faculty = facultyName,
                            date = date,
                            semester = semester,
                            classType = classType,
                            subject = subject,
                            status = "P"
                        )
                    )
                    count++
                    android.util.Log.d("processAndRecord", "Marked attendance for $matchedRoll ($resolvedName)")
                }
            } else {
                android.util.Log.d("processAndRecord", "No match found for face ${processedCount + 1}")
            }
            
            cropped.recycle()
            processedCount++
        } catch (e: Exception) {
            android.util.Log.e("processAndRecord", "Error processing face ${processedCount + 1}: ${e.message}", e)
        }
    }

    resized.recycle()
    normalized.recycle()

    withContext(Dispatchers.Main) {
        val message = when {
            count > 0 -> "Scanning Complete. $count students marked present out of ${faceRects.size} detected."
            faceRects.size > 0 -> "Scanning Complete. ${faceRects.size} faces detected but no matches found. Ensure students are registered."
            else -> "No faces detected in the image."
        }
        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
    }
}
