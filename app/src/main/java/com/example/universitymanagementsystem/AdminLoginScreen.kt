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
import com.example.universitymanagementsystem.viewmodel.AdminLoginViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(navController: NavController) {

    val context = LocalContext.current
    val application = context.applicationContext as android.app.Application
    val viewModel: AdminLoginViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(application)
    )

    // Form states
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    // UI states
    var isMenuOpen by remember { mutableStateOf(false) }
    var showForgotDialog by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    var infoDialogContent by remember { mutableStateOf<(@Composable () -> Unit)?>(null) }

    var visibleCount by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        delay(150)
        repeat(5) {
            delay(100)
            visibleCount++
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.background)
            .drawBehind {
                val color = AppColors.primaryGray.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 56.dp.toPx()

                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(color, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(color, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }

                drawLine(color, Offset(0f, size.height * 0.1f), Offset(size.width, size.height * 0.25f), strokeWidth * 2)
                drawLine(color, Offset(size.width, size.height * 0.75f), Offset(0f, size.height * 0.9f), strokeWidth * 2)
            }
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // FIXED PREMIUM HEADER - Corrected Cutoff
                Surface(
                    modifier = Modifier.fillMaxWidth().statusBarsPadding(),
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
                        windowInsets = WindowInsets(0, 0, 0, 0) // Already padded by Surface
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
                Spacer(modifier = Modifier.height(32.dp))

                // MAIN FORM CONTAINER
                AnimatedVisibility(
                    visible = visibleCount >= 1,
                    enter = fadeIn(tween(800)) + slideInVertically(tween(800)) { it / 4 }
                ) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth(0.9f)
                            .shadow(
                                elevation = 35.dp,
                                shape = RoundedCornerShape(28.dp),
                                spotColor = Color.Black.copy(alpha = 0.05f),
                                ambientColor = Color.Transparent
                            ),
                        shape = RoundedCornerShape(28.dp),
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
                                        contentDescription = null,
                                        modifier = Modifier.size(48.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // PAGE TITLE - Neat and Correct
                            Text(
                                text = "ADMIN\nLOGIN",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 32.sp,
                                    letterSpacing = 0.5.sp,
                                    lineHeight = 40.sp
                                ),
                                color = AppColors.darkText,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Premium Divider
                            Box(
                                modifier = Modifier
                                    .width(70.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(AppColors.primaryGray)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            // SUBTITLE - Neat and Correct
                            Text(
                                text = "Secure access to the university portal for administrators to manage schedules and resources.",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                                color = AppColors.primaryGray,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(32.dp))

                            // FORM FIELDS
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AdminPremiumLoginField(
                                    label = "Email",
                                    value = email,
                                    onValueChange = { email = it },
                                    placeholder = "Enter your email",
                                    isVisible = visibleCount >= 2,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                AdminPremiumLoginField(
                                    label = "Password",
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = "Enter your password",
                                    isVisible = visibleCount >= 3,
                                    isPassword = true,
                                    passwordVisible = passwordVisible,
                                    onVisibilityToggle = { passwordVisible = !passwordVisible }
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // LOGIN BUTTON
                            AnimatedVisibility(visible = visibleCount >= 4, enter = fadeIn() + scaleIn()) {
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()
                                val btnScale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

                                Button(
                                    onClick = {
                                        if (email.isBlank() || password.isBlank()) {
                                            Toast.makeText(context, "Enter email \u0026 password", Toast.LENGTH_SHORT).show()
                                        } else {
                                            viewModel.loginAdmin(
                                                email.trim(),
                                                password.trim(),
                                                onSuccess = { department ->
                                                    Toast.makeText(context, "Login Successful", Toast.LENGTH_SHORT).show()
                                                    if (department.isNullOrBlank()) {
                                                        Toast.makeText(context, "Department info missing.", Toast.LENGTH_LONG).show()
                                                    } else {
                                                        navController.navigate(Screen.AdminTimetable.createRoute(department)) {
                                                            popUpTo(Screen.AdminLogin.route) { inclusive = true }
                                                        }
                                                    }
                                                },
                                                onError = { msg -> Toast.makeText(context, msg, Toast.LENGTH_LONG).show() }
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

                            Spacer(modifier = Modifier.height(20.dp))

                            // FORGOT PASSWORD
                            AnimatedVisibility(visible = visibleCount >= 5, enter = fadeIn()) {
                                var isForgotPressed by remember { mutableStateOf(false) }
                                val underlineAlpha by animateFloatAsState(if (isForgotPressed) 1f else 0.4f, label = "underline")

                                Box(
                                    modifier = Modifier
                                        .clickable {
                                            isForgotPressed = true
                                            showForgotDialog = true
                                        }
                                        .padding(vertical = 4.dp)
                                        .drawBehind {
                                            val sWidth = 1.dp.toPx()
                                            val y = size.height - sWidth
                                            drawLine(
                                                color = AppColors.primaryGray.copy(alpha = underlineAlpha),
                                                start = Offset(0f, y),
                                                end = Offset(size.width, y),
                                                strokeWidth = sWidth
                                            )
                                        }
                                ) {
                                    Text(
                                        "Forgot Password?",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif),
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

        // SIDE MENU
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
                        AdminLogDrawerItem("About System") {
                            isMenuOpen = false
                            infoDialogContent = { AboutContent() }
                            showInfoDialog = true
                        }
                        AdminLogDrawerItem("Support Hub") {
                            isMenuOpen = false
                            infoDialogContent = { ContactContent() }
                            showInfoDialog = true
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        AdminLogDrawerItem("Register as Admin") {
                            isMenuOpen = false
                            navController.navigate(Screen.AdminSignup.route)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }

    if (showInfoDialog) {
        InfoDialog(onClose = { showInfoDialog = false }, content = { infoDialogContent?.invoke() })
    }

    if (showForgotDialog) {
        ForgotPasswordDialog(onClose = { showForgotDialog = false })
    }
}

@Composable
fun AdminPremiumLoginField(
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
fun AdminLogDrawerItem(title: String, onClick: () -> Unit) {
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
