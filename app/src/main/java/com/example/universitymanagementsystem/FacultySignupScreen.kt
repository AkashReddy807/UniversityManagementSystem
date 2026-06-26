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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.universitymanagementsystem.viewmodel.FacultySignupViewModel
import com.example.universitymanagementsystem.viewmodel.FacultySessionViewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FacultySignupScreen(
    navController: NavController,
    sessionViewModel: FacultySessionViewModel
) {
    val context = LocalContext.current
    val app = context.applicationContext as android.app.Application

    val viewModel: FacultySignupViewModel = viewModel(
        factory = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
    )

    // Form states (Preserving functionality)
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    val departments = listOf(
        "Computer Science & Engineering",
        "Electronics & Communication Engineering",
        "Electrical & Electronics Engineering",
        "Mechanical Engineering",
        "Civil Engineering",
        "Information Technology"
    )

    var expanded by remember { mutableStateOf(false) }

    // UI States
    var isMenuOpen by remember { mutableStateOf(false) }
    var visibleCount by remember { mutableIntStateOf(0) }
    
    LaunchedEffect(Unit) {
        delay(100)
        repeat(9) { 
            delay(80)
            visibleCount++
        }
    }

    // Color definitions from prompt
    val bgHex = Color(0xFFF5F5F5)
    val cardHex = Color(0xFFFFFFFF)
    val primaryGrayHex = Color(0xFF9B9B9B)
    val darkTextHex = Color(0xFF222222)
    val borderHex = Color(0xFFD8D8D8)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgHex)
            .drawBehind {
                // Subtle timetable grid lines & academic patterns (Opacity 2-3%)
                val color = primaryGrayHex.copy(alpha = 0.025f)
                val strokeWidth = 1.dp.toPx()
                val step = 48.dp.toPx()
                
                for (x in 0..size.width.toInt() step step.toInt()) {
                    drawLine(color, Offset(x.toFloat(), 0f), Offset(x.toFloat(), size.height), strokeWidth)
                }
                for (y in 0..size.height.toInt() step step.toInt()) {
                    drawLine(color, Offset(0f, y.toFloat()), Offset(size.width, y.toFloat()), strokeWidth)
                }

                drawLine(color, Offset(0f, size.height * 0.15f), Offset(size.width, size.height * 0.3f), strokeWidth * 2)
                drawLine(color, Offset(size.width, size.height * 0.7f), Offset(0f, size.height * 0.85f), strokeWidth * 2)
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
                    color = cardHex,
                    tonalElevation = 8.dp
                ) {
                    Column(modifier = Modifier.padding(top = 80.dp)) {
                        FacultyDrawerItem("About System", darkTextHex) { isMenuOpen = false }
                        FacultyDrawerItem("Contact Support", darkTextHex) { isMenuOpen = false }
                        Spacer(modifier = Modifier.weight(1f))
                        FacultyDrawerItem("Switch to Login", darkTextHex) { 
                            isMenuOpen = false
                            navController.navigate(Screen.Login.route)
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                // FIXED PREMIUM HEADER (72dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(72.dp),
                    color = primaryGrayHex.copy(alpha = 0.08f),
                    border = BorderStroke(0.5.dp, borderHex)
                ) {
                    Box(modifier = Modifier.fillMaxSize().blur(12.dp))
                    
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.icon),
                            contentDescription = "Logo",
                            modifier = Modifier.size(36.dp)
                        )
                        
                        Text(
                            "University Management System",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 17.sp
                            ),
                            color = darkTextHex,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                        
                        IconButton(onClick = { isMenuOpen = !isMenuOpen }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu", tint = darkTextHex)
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
                Spacer(modifier = Modifier.height(32.dp))

                // FORM CONTAINER
                AnimatedVisibility(
                    visible = visibleCount >= 1,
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
                        colors = CardDefaults.cardColors(containerColor = cardHex)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            // PAGE TITLE
                            Text(
                                text = "FACULTY\nSIGN UP",
                                style = MaterialTheme.typography.headlineLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 34.sp,
                                    letterSpacing = 0.5.sp,
                                    lineHeight = 42.sp
                                ),
                                color = darkTextHex,
                                textAlign = TextAlign.Center
                            )
                            
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Premium divider
                            Box(
                                modifier = Modifier
                                    .width(70.dp)
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(primaryGrayHex)
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                "Create your faculty account to access schedules, attendance management, and academic resources.",
                                style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 20.sp),
                                color = primaryGrayHex,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            // FORM FIELDS
                            Column(modifier = Modifier.fillMaxWidth()) {
                                FacultySignupFormField(
                                    label = "Full Name",
                                    value = name,
                                    onValueChange = { name = it },
                                    placeholder = "Enter full name",
                                    isVisible = visibleCount >= 2,
                                    darkTextHex = darkTextHex,
                                    primaryGrayHex = primaryGrayHex,
                                    borderHex = borderHex
                                )
                                
                                Spacer(modifier = Modifier.height(18.dp))

                                FacultySignupFormField(
                                    label = "Email",
                                    value = email,
                                    onValueChange = { email = it },
                                    placeholder = "Enter email address",
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                    isVisible = visibleCount >= 3,
                                    darkTextHex = darkTextHex,
                                    primaryGrayHex = primaryGrayHex,
                                    borderHex = borderHex
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                // Department Dropdown
                                AnimatedVisibility(visible = visibleCount >= 4, enter = fadeIn() + slideInVertically { 20 }) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        Text(
                                            "Department",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 15.sp
                                            ),
                                            color = darkTextHex.copy(alpha = 0.85f)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ExposedDropdownMenuBox(
                                            expanded = expanded,
                                            onExpandedChange = { expanded = !expanded },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            OutlinedTextField(
                                                value = department,
                                                onValueChange = {},
                                                readOnly = true,
                                                placeholder = { Text("Select Department", color = primaryGrayHex, fontSize = 18.sp) },
                                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                                                modifier = Modifier
                                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                                    .fillMaxWidth()
                                                    .height(58.dp),
                                                shape = RoundedCornerShape(14.dp),
                                                colors = OutlinedTextFieldDefaults.colors(
                                                    focusedBorderColor = darkTextHex,
                                                    unfocusedBorderColor = borderHex,
                                                    focusedContainerColor = cardHex,
                                                    unfocusedContainerColor = cardHex,
                                                    focusedTextColor = darkTextHex,
                                                    unfocusedTextColor = darkTextHex
                                                )
                                            )
                                            ExposedDropdownMenu(
                                                expanded = expanded,
                                                onDismissRequest = { expanded = false },
                                                modifier = Modifier.background(cardHex)
                                            ) {
                                                departments.forEach { dept ->
                                                    DropdownMenuItem(
                                                        text = { Text(dept, color = darkTextHex) },
                                                        onClick = {
                                                            department = dept
                                                            expanded = false
                                                        }
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(18.dp))

                                FacultySignupFormField(
                                    label = "Password",
                                    value = password,
                                    onValueChange = { password = it },
                                    placeholder = "Enter password",
                                    isPassword = true,
                                    passwordVisible = passwordVisible,
                                    onVisibilityToggle = { passwordVisible = !passwordVisible },
                                    isVisible = visibleCount >= 5,
                                    darkTextHex = darkTextHex,
                                    primaryGrayHex = primaryGrayHex,
                                    borderHex = borderHex
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                FacultySignupFormField(
                                    label = "Confirm Password",
                                    value = confirmPassword,
                                    onValueChange = { confirmPassword = it },
                                    placeholder = "Confirm password",
                                    isPassword = true,
                                    passwordVisible = confirmPasswordVisible,
                                    onVisibilityToggle = { confirmPasswordVisible = !confirmPasswordVisible },
                                    isVisible = visibleCount >= 6,
                                    darkTextHex = darkTextHex,
                                    primaryGrayHex = primaryGrayHex,
                                    borderHex = borderHex
                                )
                            }

                            Spacer(modifier = Modifier.height(28.dp))

                            // SIGN UP BUTTON
                            AnimatedVisibility(visible = visibleCount >= 7, enter = fadeIn() + scaleIn()) {
                                val interactionSource = remember { MutableInteractionSource() }
                                val isPressed by interactionSource.collectIsPressedAsState()
                                val btnScale by animateFloatAsState(if (isPressed) 0.97f else 1f, label = "scale")

                                Button(
                                    onClick = {
                                        when {
                                            name.isBlank() || email.isBlank() || department.isBlank()
                                                    || password.isBlank() || confirmPassword.isBlank() -> {
                                                Toast.makeText(context, "All fields are required", Toast.LENGTH_SHORT).show()
                                            }
                                            password != confirmPassword -> {
                                                Toast.makeText(context, "Passwords do not match", Toast.LENGTH_SHORT).show()
                                            }
                                            else -> {
                                                viewModel.registerFaculty(
                                                    name = name,
                                                    email = email,
                                                    department = department,
                                                    password = password,
                                                    onSuccess = {
                                                        sessionViewModel.setFaculty(
                                                            name = name,
                                                            department = department,
                                                            email = email
                                                        )
                                                        Toast.makeText(context, "Faculty Registered Successfully", Toast.LENGTH_SHORT).show()
                                                        navController.navigate(Screen.FacultyHome.route) {
                                                            popUpTo(Screen.FacultySignup.route) { inclusive = true }
                                                        }
                                                    },
                                                    onDuplicate = {
                                                        Toast.makeText(context, "Faculty already registered", Toast.LENGTH_LONG).show()
                                                    },
                                                    onError = { msg ->
                                                        Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                                                    }
                                                )
                                            }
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
                                        containerColor = primaryGrayHex,
                                        contentColor = Color.White
                                    ),
                                    interactionSource = interactionSource,
                                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
                                ) {
                                    Text(
                                        "SIGN UP",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = 1.2.sp,
                                            fontSize = 16.sp
                                        )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            // LOGIN SECTION
                            AnimatedVisibility(visible = visibleCount >= 8, enter = fadeIn()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        "Already have an account? ",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif),
                                        color = darkTextHex.copy(alpha = 0.75f)
                                    )
                                    
                                    var isLoginLinkPressed by remember { mutableStateOf(false) }
                                    val underlineAlpha by animateFloatAsState(if (isLoginLinkPressed) 1f else 0.4f, label = "underline")
                                    
                                    Box(
                                        modifier = Modifier
                                            .clickable { 
                                                isLoginLinkPressed = true
                                                navController.navigate(Screen.Login.route) 
                                            }
                                            .padding(vertical = 4.dp)
                                            .drawBehind {
                                                val sWidth = 1.dp.toPx()
                                                val y = size.height - sWidth
                                                drawLine(
                                                    color = primaryGrayHex.copy(alpha = underlineAlpha),
                                                    start = Offset(0f, y),
                                                    end = Offset(size.width, y),
                                                    strokeWidth = sWidth
                                                )
                                            }
                                    ) {
                                        Text(
                                            "Login",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = FontFamily.Serif,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = primaryGrayHex
                                        )
                                    }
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
fun FacultySignupFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isVisible: Boolean,
    darkTextHex: Color,
    primaryGrayHex: Color,
    borderHex: Color,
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
                color = darkTextHex.copy(alpha = 0.85f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = { Text(placeholder, color = primaryGrayHex, fontSize = 18.sp) },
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
                                tint = primaryGrayHex,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                } else null,
                keyboardOptions = keyboardOptions,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = darkTextHex,
                    unfocusedBorderColor = borderHex,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = darkTextHex,
                    unfocusedTextColor = darkTextHex
                ),
                singleLine = true
            )
        }
    }
}

@Composable
fun FacultyDrawerItem(title: String, textColor: Color, onClick: () -> Unit) {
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
            color = textColor
        )
    }
}
