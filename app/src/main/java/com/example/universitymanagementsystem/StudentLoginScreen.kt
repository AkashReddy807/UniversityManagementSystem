package com.example.universitymanagementsystem

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.viewmodel.StudentLoginViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentLoginScreen(navController: NavController) {
    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val viewModel: StudentLoginViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    // Form states (Maintaining existing functionality)
    var rollNumber by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // UI States
    var isMenuOpen by remember { mutableStateOf(false) }
    var visibleFields by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(Unit) {
        delay(150)
        repeat(5) { 
            delay(100)
            visibleFields++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .drawBehind {
                // Subtle timetable grid lines & patterns
                val color = AppColors.primaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 56.dp.toPx()
                
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(color, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(color, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }

                drawLine(color, Offset(0f, size.height * 0.15f), Offset(size.width, size.height * 0.35f), strokeWidth * 2)
                drawLine(color, Offset(size.width, size.height * 0.65f), Offset(0f, size.height * 0.8f), strokeWidth * 2)
            }
    ) {
        // SIDE MENU OVERLAY
        AnimatedVisibility(
            visible = isMenuOpen,
            enter = slideInHorizontally(initialOffsetX = { it }),
            exit = slideOutHorizontally(targetOffsetX = { it }),
            modifier = Modifier.zIndex(20f)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.3f))
                    .clickable { isMenuOpen = false }
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .fillMaxWidth(0.75f)
                        .fillMaxHeight(),
                    color = AppColors.white,
                    tonalElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(top = 80.dp)) {
                        StudentLogDrawerItem("Academic Calendar") { isMenuOpen = false }
                        StudentLogDrawerItem("Help Center") { isMenuOpen = false }
                        Spacer(modifier = Modifier.weight(1f))
                        StudentLogDrawerItem("Create Account") { 
                            isMenuOpen = false
                            navController.navigate(Screen.StudentSignup.route) 
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // Standardized FIXED PREMIUM HEADER - Enhanced Visibility
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = AppColors.white.copy(alpha = 0.8f),
                    border = BorderStroke(0.5.dp, AppColors.lightBorder)
                ) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                "University Management System",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    fontFamily = FontFamily.Serif
                                ),
                                color = AppColors.darkText
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = AppColors.darkText)
                            }
                        },
                        actions = {
                            IconButton(onClick = { isMenuOpen = !isMenuOpen }) {
                                Icon(Icons.Default.Menu, contentDescription = "Menu", tint = AppColors.darkText)
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = Color.Transparent
                        ),
                        windowInsets = WindowInsets.statusBars
                    )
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
                Spacer(modifier = Modifier.height(40.dp))

                // MAIN LOGIN CONTAINER
                AnimatedVisibility(
                    visible = visibleFields >= 1,
                    enter = fadeIn(tween(1000)) + slideInVertically(tween(1000)) { it / 4 }
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .shadow(
                                elevation = 35.dp,
                                shape = RoundedCornerShape(30.dp),
                                spotColor = Color.Black.copy(alpha = 0.05f),
                                ambientColor = Color.Transparent
                            ),
                        shape = RoundedCornerShape(30.dp),
                        colors = CardDefaults.cardColors(containerColor = AppColors.white)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // TOP ICON
                            Surface(
                                modifier = Modifier
                                    .size(72.dp)
                                    .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color.Black.copy(alpha = 0.05f)),
                                shape = RoundedCornerShape(20.dp),
                                color = AppColors.background
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(id = R.drawable.icon),
                                        contentDescription = "Logo",
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // PAGE TITLE
                            Text(
                                "STUDENT LOGIN",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp,
                                    letterSpacing = 0.5.sp,
                                    lineHeight = 42.sp
                                ),
                                color = AppColors.darkText,
                                textAlign = TextAlign.Center
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Divider line
                            Box(
                                modifier = Modifier
                                    .width(70.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(AppColors.primaryGray)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // SUBTITLE
                            Text(
                                "Access your academic dashboard, timetable, attendance records, and university resources.",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = AppColors.primaryGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            // FORM FIELDS
                            Column(modifier = Modifier.fillMaxWidth()) {
                                StudentPremiumLoginField(
                                    label = "Roll Number",
                                    value = rollNumber,
                                    onValueChange = { rollNumber = it },
                                    placeholder = "Enter Roll Number",
                                    isVisible = visibleFields >= 2
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                StudentPremiumLoginField(
                                    label = "Password",
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = "Enter Password",
                                    isVisible = visibleFields >= 3,
                                    isPassword = true,
                                    passwordVisible = passwordVisible,
                                    onVisibilityToggle = { passwordVisible = !passwordVisible }
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // LOGIN BUTTON
                            AnimatedVisibility(visible = visibleFields >= 4, enter = fadeIn() + scaleIn()) {
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()
                                val btnScale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

                                Button(
                                    onClick = {
                                        if (rollNumber.isBlank() || password.isBlank()) {
                                            Toast.makeText(context, "Please fill all fields", Toast.LENGTH_SHORT).show()
                                        } else {
                                            viewModel.loginStudent(rollNumber.trim(), password.trim(), 
                                                onSuccess = { name, roll, dept ->
                                                    Toast.makeText(context, "Welcome back, $name", Toast.LENGTH_SHORT).show()
                                                    navController.navigate(Screen.StudentHome.createRoute(name, roll, dept)) {
                                                        popUpTo(Screen.StudentLogin.route) { inclusive = true }
                                                    }
                                                },
                                                onError = { Toast.makeText(context, "Authentication Failed", Toast.LENGTH_SHORT).show() }
                                            )
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .graphicsLayer {
                                            scaleX = btnScale
                                            scaleY = btnScale
                                        }
                                        .shadow(18.dp, RoundedCornerShape(28.dp), spotColor = Color.Black.copy(alpha = 0.08f)),
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AppColors.primaryGray,
                                        contentColor = Color.White
                                    ),
                                    interactionSource = interactionSource,
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
                                ) {
                                    Text(
                                        "Login",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 18.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            // OPTIONAL SUPPORT TEXT
                            AnimatedVisibility(visible = visibleFields >= 5, enter = fadeIn()) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        "Need help accessing your account?",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = AppColors.primaryGray
                                    )
                                    Text(
                                        "Contact your department administrator.",
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                        color = AppColors.primaryGray
                                    )
                                }
                            }
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(40.dp))
            }
        }
    }
}

@Composable
fun StudentPremiumLoginField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isVisible: Boolean,
    isPassword: Boolean = false,
    passwordVisible: Boolean = false,
    onVisibilityToggle: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    AnimatedVisibility(visible = isVisible, enter = fadeIn() + slideInVertically { 20 }) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = AppColors.darkText.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, color = AppColors.primaryGray, fontSize = 16.sp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp),
                shape = RoundedCornerShape(14.dp),
                visualTransformation = if (isPassword && !passwordVisible) PasswordVisualTransformation() else VisualTransformation.None,
                trailingIcon = if (isPassword) {
                    {
                        IconButton(onClick = { onVisibilityToggle?.invoke() }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                contentDescription = null,
                                tint = AppColors.primaryGray,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                } else null,
                keyboardOptions = keyboardOptions,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = AppColors.darkText,
                    unfocusedBorderColor = AppColors.lightBorder,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = AppColors.darkText,
                    unfocusedTextColor = AppColors.darkText
                ),
                singleLine = true
            )
        }
    }
}

@Composable
fun StudentLogDrawerItem(title: String, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        color = Color.Transparent
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(24.dp),
            style = MaterialTheme.typography.bodyLarge.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 18.sp
            ),
            color = AppColors.darkText
        )
    }
}
