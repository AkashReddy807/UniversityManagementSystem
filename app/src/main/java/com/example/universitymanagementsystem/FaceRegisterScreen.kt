package com.example.universitymanagementsystem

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.navigation.NavController
import com.example.universitymanagementsystem.data.database.AppDatabase
import com.example.universitymanagementsystem.data.entity.StudentEntity
import com.example.universitymanagementsystem.data.repository.FaceRepository
import com.example.universitymanagementsystem.data.repository.StudentRepository
import com.example.universitymanagementsystem.face.CameraUtils
import com.example.universitymanagementsystem.face.FaceDetectorHelper
import com.example.universitymanagementsystem.face.FaceUtils
import com.example.universitymanagementsystem.ml.FaceEmbeddingHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

// Requested Premium Palette
private val ColorBackground = Color(0xFFF5F5F5)
private val ColorCards = Color(0xFFFFFFFF)
private val ColorPrimaryGray = Color(0xFF9B9B9B)
private val ColorDarkText = Color(0xFF222222)
private val ColorBorders = Color(0xFFD8D8D8)
private val ColorLightGray = Color(0xFFEFEFEF)
private val ColorSuccess = Color(0xFF4CAF50)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FaceRegisterScreen(
    navController: NavController,
    roll: String,
    name: String,
    email: String,
    department: String,
    course: String,
    yearSem: String,
    password: String
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val db = AppDatabase.getDatabase(context)
    val faceRepo = remember { FaceRepository(db.faceDao()) }
    val studentRepo = remember { StudentRepository(db.studentDao()) }
    val embeddingHelper = remember { FaceEmbeddingHelper(context) }

    val capturedImages = remember { mutableStateListOf<Bitmap>() }
    var isProcessing by remember { mutableStateOf(false) }
    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }

    // Initializations and Permissions
    LaunchedEffect(Unit) {
        FaceDetectorHelper.initDetector(context)
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.CAMERA] != true) {
            Toast.makeText(context, "Camera permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    // Camera Launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri?.let { uri ->
                scope.launch {
                    val bitmap = FaceUtils.loadFixedBitmap(context, uri)
                    if (bitmap != null) {
                        processAndAddFace(bitmap, context, capturedImages)
                    } else {
                        Toast.makeText(context, "Image capture failed", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    // Gallery Launcher
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        scope.launch {
            uris.forEach { uri ->
                val bitmap = FaceUtils.loadFixedBitmap(context, uri)
                if (bitmap != null) {
                    processAndAddFace(bitmap, context, capturedImages)
                }
            }
        }
    }

    // Animation orchestration
    var visibleSegments by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(100)
        repeat(9) {
            delay(80)
            visibleSegments++
        }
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
                drawLine(gridColor, Offset(0f, size.height * 0.15f), Offset(size.width, size.height * 0.35f), strokeWidth * 2)
                drawLine(gridColor, Offset(size.width, size.height * 0.65f), Offset(0f, size.height * 0.8f), strokeWidth * 2)
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                Surface(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding().height(72.dp),
                    color = ColorCards.copy(alpha = 0.8f),
                    border = BorderStroke(0.5.dp, ColorBorders)
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = ColorDarkText)
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                "University Management System",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold, fontSize = 17.sp, fontFamily = FontFamily.Serif
                                ),
                                color = ColorDarkText
                            )
                            Text(
                                "Secure Biometric Enrollment",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, fontWeight = FontWeight.Medium),
                                color = ColorPrimaryGray
                            )
                        }
                        Spacer(modifier = Modifier.width(48.dp))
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
                Spacer(modifier = Modifier.height(32.dp))

                // BIOMETRIC HERO SECTION
                AnimatedVisibility(visible = visibleSegments >= 1, enter = fadeIn() + slideInVertically { -20 }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            modifier = Modifier.size(72.dp).shadow(12.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(20.dp), color = ColorCards
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(32.dp), tint = ColorPrimaryGray)
                            }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "Register Facial Profile",
                            style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold, fontSize = 32.sp, fontFamily = FontFamily.Serif),
                            color = ColorDarkText, textAlign = TextAlign.Center
                        )
                        Text("Unique ID: $roll", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium, color = ColorPrimaryGray, fontSize = 16.sp), modifier = Modifier.padding(top = 4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // FACE SAMPLE STATUS SECTION
                AnimatedVisibility(visible = visibleSegments >= 2, enter = fadeIn()) {
                    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Face Samples", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = ColorDarkText)
                            Text("${capturedImages.size} / 7", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = if (capturedImages.size >= 4) ColorDarkText else ColorPrimaryGray)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        val progress by animateFloatAsState(targetValue = (capturedImages.size / 7f).coerceAtMost(1f), animationSpec = tween(1000), label = "progress")
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = ColorPrimaryGray, trackColor = ColorLightGray)
                        Text("Minimum 4 samples required (up to 7 for better accuracy)", style = MaterialTheme.typography.bodySmall.copy(color = ColorPrimaryGray, fontSize = 12.sp), modifier = Modifier.padding(top = 4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // FACE PREVIEW CONTAINER
                AnimatedVisibility(visible = visibleSegments >= 3, enter = fadeIn() + scaleIn()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).heightIn(min = 180.dp).shadow(elevation = 18.dp, shape = RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.04f)),
                        shape = RoundedCornerShape(20.dp), color = ColorCards, border = BorderStroke(1.dp, ColorBorders)
                    ) {
                        if (capturedImages.isEmpty()) {
                            Column(modifier = Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(48.dp), tint = ColorPrimaryGray.copy(alpha = 0.4f))
                                Spacer(modifier = Modifier.height(12.dp))
                                Text("No face samples captured", style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold), color = ColorDarkText)
                                Text("Capture 4-7 clear facial images for enrollment.", style = MaterialTheme.typography.bodySmall, color = ColorPrimaryGray, textAlign = TextAlign.Center)
                            }
                        } else {
                            LazyRow(modifier = Modifier.fillMaxSize().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                items(capturedImages.size) { i ->
                                    Box(modifier = Modifier.size(140.dp)) {
                                        Image(bitmap = capturedImages[i].asImageBitmap(), contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)).border(1.dp, ColorBorders, RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                                        IconButton(onClick = { capturedImages.removeAt(i) }, modifier = Modifier.align(Alignment.TopEnd).padding(6.dp).size(28.dp).background(ColorCards, CircleShape)) {
                                            Icon(Icons.Default.Close, "Remove", tint = ColorDarkText, modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ENROLLMENT GUIDELINES CARD
                AnimatedVisibility(visible = visibleSegments >= 4, enter = fadeIn() + slideInVertically { 20 }) {
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).shadow(elevation = 12.dp, shape = RoundedCornerShape(18.dp), spotColor = Color.Black.copy(alpha = 0.03f)),
                        shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = ColorCards)
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text("Capture Guidelines", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = ColorDarkText)
                            Spacer(modifier = Modifier.height(12.dp))
                            val guidelines = listOf("Face centered", "Good lighting", "Neutral expression", "Remove obstructions")
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                guidelines.chunked(2).forEach { row ->
                                    Row(modifier = Modifier.fillMaxWidth()) {
                                        row.forEach { guide ->
                                            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                                Text("✓", color = ColorSuccess, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(text = guide, style = MaterialTheme.typography.bodySmall, color = ColorPrimaryGray)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ACTIONS
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
                    AnimatedVisibility(visible = visibleSegments >= 5, enter = fadeIn() + slideInVertically { 20 }) {
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val scale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

                        Button(
                            onClick = {
                                val hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
                                if (!hasPermission) {
                                    permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                                } else {
                                    try {
                                        val uri = CameraUtils.createImageUri(context)
                                        if (uri != null) {
                                            capturedImageUri = uri
                                            cameraLauncher.launch(uri)
                                        } else {
                                            Toast.makeText(context, "Failed to create image file. Check storage permissions.", Toast.LENGTH_LONG).show()
                                        }
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Camera error: ${e.message}", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth().height(56.dp).graphicsLayer { scaleX = scale; scaleY = scale }.shadow(if (isPressed) 4.dp else 12.dp, RoundedCornerShape(16.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
                            shape = RoundedCornerShape(16.dp), colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray, contentColor = Color.White),
                            interactionSource = interactionSource
                        ) {
                            Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Add Face Sample", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 16.sp))
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    AnimatedVisibility(visible = visibleSegments >= 6, enter = fadeIn() + slideInVertically { 20 }) {
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp), border = BorderStroke(1.dp, ColorPrimaryGray),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = ColorDarkText)
                        ) {
                            Icon(Icons.Default.FolderOpen, null, modifier = Modifier.size(20.dp), tint = ColorPrimaryGray)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Import Batch", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Medium, fontSize = 16.sp))
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // FINALIZE ENROLLMENT BUTTON
                AnimatedVisibility(visible = visibleSegments >= 7, enter = fadeIn()) {
                    val isEnabled = capturedImages.size >= 4 && !isProcessing
                    val canAddMore = capturedImages.size < 7
                    Button(
                        enabled = isEnabled,
                        onClick = {
                            scope.launch {
                                isProcessing = true
                                try {
                                    for (bmp in capturedImages) {
                                        val embedding = embeddingHelper.getEmbedding(bmp)
                                        faceRepo.saveFace(roll, embedding.joinToString(","))
                                    }
                                    studentRepo.registerStudent(StudentEntity(name = name, rollNumber = roll, email = email, department = department, course = course, yearSem = yearSem, password = password))
                                    Toast.makeText(context, "Encrypted Profile Created with ${capturedImages.size} face samples", Toast.LENGTH_SHORT).show()
                                    navController.navigate(Screen.StudentHome.createRoute(name, roll, department)) {
                                        popUpTo(Screen.FaceRegister.route) { inclusive = true }
                                    }
                                } catch (e: Exception) {
                                    Toast.makeText(context, "Registration failed: ${e.message}", Toast.LENGTH_LONG).show()
                                } finally { isProcessing = false }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp).height(60.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ColorPrimaryGray, contentColor = Color.White, disabledContainerColor = ColorLightGray, disabledContentColor = ColorPrimaryGray)
                    ) {
                        if (isProcessing) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        else Text("Complete Registration", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp))
                    }
                }
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

suspend fun processAndAddFace(bmp: Bitmap, context: android.content.Context, list: MutableList<Bitmap>) = withContext(Dispatchers.Default) {
    // 1. AI Normalization
    val normalized = FaceUtils.normalizeImage(bmp)
    
    // 2. ML Kit Face Detection
    val faces = FaceDetectorHelper.detectFaces(normalized)
    
    if (faces.isEmpty()) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "No face detected. Please try again with better lighting.", Toast.LENGTH_SHORT).show()
        }
        return@withContext
    }
    
    if (faces.size > 1) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Multiple faces detected. Please ensure only you are in frame.", Toast.LENGTH_SHORT).show()
        }
        return@withContext
    }

    // 3. Crop face for storage
    val box = faces.first()
    try {
        val cropped = Bitmap.createBitmap(normalized, box.left, box.top, box.width(), box.height())
        withContext(Dispatchers.Main) {
            list.add(cropped)
        }
    } catch (e: Exception) {
        withContext(Dispatchers.Main) {
            Toast.makeText(context, "Sample capture failed: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
