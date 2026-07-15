package com.example

import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.util.Base64
import java.io.ByteArrayOutputStream
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.compose.ui.graphics.asImageBitmap
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.LifecycleOwner
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.zIndex
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.*
import com.example.ui.MainViewModel
import com.example.ui.Screen
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.InputStream

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                RTFRSApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RTFRSApp(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current
    val currentScreen by viewModel.currentScreen.collectAsState()
    val activeBanner by viewModel.activeBannerNotification.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // App Navigation Routing Controller
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                fadeIn(animationSpec = tween(350)) togetherWith fadeOut(animationSpec = tween(350))
            },
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                Screen.Splash -> SplashScreen()
                Screen.LoginSelection -> LoginSelectionScreen(viewModel)
                Screen.StudentLogin -> StudentLoginScreen(viewModel)
                Screen.TeacherLogin -> TeacherLoginScreen(viewModel)
                Screen.StudentDashboard -> StudentDashboardScreen(viewModel)
                Screen.MidMarks -> StudentMarksScreen(viewModel, isMid = true)
                Screen.SemesterMarks -> StudentMarksScreen(viewModel, isMid = false)
                Screen.TeacherDashboard -> TeacherDashboardScreen(viewModel)
                Screen.YearDashboard -> YearDashboardScreen(viewModel)
                Screen.NewStudentRegistration -> NewStudentRegistrationScreen(viewModel)
                Screen.StudentList -> StudentListScreen(viewModel)
                Screen.ExcelUpload -> ExcelUploadScreen(viewModel)
                Screen.NotificationsList -> NotificationsListScreen(viewModel)
                Screen.Settings -> SettingsScreen(viewModel)
                Screen.CctvHub -> CctvHubScreen(viewModel)
            }
        }

        // Heads-Up Floating Alert Push Notification Banner Overlay
        AnimatedVisibility(
            visible = activeBanner != null,
            enter = slideInVertically(initialOffsetY = { -it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { -it }) + fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 48.dp, start = 16.dp, end = 16.dp)
                .zIndex(100f)
        ) {
            activeBanner?.let { notif ->
                HeadsUpNotificationBanner(
                    notif = notif,
                    onDismiss = { viewModel.clearBannerNotification() }
                )
            }
        }
    }
}

// 1. SPLASH SCREEN (Shows 5 seconds with modern circular scanning animations)
@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "SplashScanner")
    
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "scannerRotation"
    )

    val scannerScale by infiniteTransition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scannerPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF090D16),
                        Color(0xFF131D33),
                        Color(0xFF020408)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // High Tech Face Scanner Logo Representation
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(180.dp)
                    .scale(scannerScale)
            ) {
                // outer scanner ring
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .rotate(rotationAngle)
                ) {
                    drawCircle(
                        color = Color(0xFF3B82F6),
                        style = Stroke(
                            width = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(40f, 30f), 0f)
                        )
                    )
                }

                // inner scanner ring
                Canvas(
                    modifier = Modifier
                        .size(140.dp)
                        .rotate(-rotationAngle)
                ) {
                    drawCircle(
                        color = Color(0xFF06B6D4),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(20f, 15f), 0f)
                        )
                    )
                }

                // Center core biometric face icon representation
                Box(
                    modifier = Modifier
                        .size(90.dp)
                        .background(Color(0xFF1E293B), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = "RTFRS Scan Core Logo",
                        tint = Color(0xFF3B82F6),
                        modifier = Modifier.size(50.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "RTFRS",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                fontFamily = FontFamily.SansSerif,
                letterSpacing = 4.sp
            )

            Text(
                text = "Real-Time Face Recognition System",
                fontSize = 14.sp,
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 8.dp, start = 32.dp, end = 32.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            CircularProgressIndicator(
                color = Color(0xFF3B82F6),
                strokeWidth = 3.dp,
                modifier = Modifier.size(24.dp)
            )

            Text(
                text = "AI ATTENDANCE PROJECT",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF3B82F6),
                letterSpacing = 2.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}

// 2. LOGIN SELECTION SCREEN
@Composable
fun LoginSelectionScreen(viewModel: MainViewModel) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                        Color(0xFF0E1726)
                    )
                )
            )
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Miniature Logo
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFF1E293B), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = "Logo",
                    tint = Color(0xFF3B82F6),
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "RTFRS Attendance",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Select your portal to authenticate",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF94A3B8),
                modifier = Modifier.padding(top = 4.dp, bottom = 48.dp)
            )

            // STUDENT PORTAL BUTTON CARD
            Card(
                onClick = { viewModel.navigateTo(Screen.StudentLogin) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("student_login_selection"),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0xFFEFF6FF), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.School,
                            contentDescription = "Student Icon",
                            tint = Color(0xFF3B82F6),
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Student Portal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "Check periods, view mid & sem marks, monitor status.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Go",
                        tint = Color(0xFF3B82F6)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // TEACHER PORTAL BUTTON CARD
            Card(
                onClick = { viewModel.navigateTo(Screen.TeacherLogin) },
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF0F52BA) // Primary Blue Theme
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
                    .testTag("teacher_login_selection")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .background(Color(0x22FFFFFF), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = "Teacher Icon",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Teacher Portal",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Run AI scanner, register profiles, import Excel sheets.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFDBEAFE)
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = "Go",
                        tint = Color.White
                    )
                }
            }
        }
    }
}

// 3. STUDENT LOGIN SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentLoginScreen(viewModel: MainViewModel) {
    var pinText by remember { mutableStateOf("") }
    var passwordText by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf(false) }
    var loginErrorMessage by remember { mutableStateOf("") }
    var isBiometricMode by remember { mutableStateOf(false) }
    var isCapturingFace by remember { mutableStateOf(false) }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Access") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(
                        if (isBiometricMode) Color(0xFFFAF5FF) else Color(0xFFEFF6FF), 
                        RoundedCornerShape(20.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isBiometricMode) Icons.Default.Face else Icons.Default.Pin,
                    contentDescription = "Login Mode Icon",
                    tint = if (isBiometricMode) Color(0xFF8B5CF6) else Color(0xFF0F52BA),
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isBiometricMode) "Biometric Camera Login" else "PIN Authentication",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = if (isBiometricMode) "Look into the front camera to scan your face" else "Log in with your assigned Student PIN",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Switch Mode Buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp)
                    .background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Button(
                    onClick = { 
                        isBiometricMode = false 
                        loginError = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (!isBiometricMode) Color.White else Color.Transparent,
                        contentColor = if (!isBiometricMode) Color(0xFF1E293B) else Color(0xFF64748B)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    elevation = if (!isBiometricMode) ButtonDefaults.buttonElevation(defaultElevation = 1.dp) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text("PIN Code", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }

                Button(
                    onClick = { 
                        isBiometricMode = true 
                        loginError = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isBiometricMode) Color.White else Color.Transparent,
                        contentColor = if (isBiometricMode) Color(0xFF1E293B) else Color(0xFF64748B)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f),
                    elevation = if (isBiometricMode) ButtonDefaults.buttonElevation(defaultElevation = 1.dp) else ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Camera Face ID", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            if (isBiometricMode) {
                if (isCapturingFace) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp)
                            .clip(RoundedCornerShape(24.dp)),
                        colors = CardDefaults.cardColors(containerColor = Color.Black)
                    ) {
                        CameraEnrollmentView(
                            onPhotoCaptured = { base64 ->
                                isCapturingFace = false
                                val student = viewModel.performStudentFaceLogin(base64)
                                if (student != null) {
                                    loginError = false
                                    Toast.makeText(context, "Face recognized! Welcome ${student.name}", Toast.LENGTH_LONG).show()
                                } else {
                                    loginError = true
                                    loginErrorMessage = "Face biometric match failed. No student profile was found with this physical face. Register in the Faculty Portal first or log in with PIN."
                                }
                            },
                            onCancel = {
                                isCapturingFace = false
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                } else {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFBFBFE)),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Face,
                                contentDescription = "Camera Scan",
                                tint = Color(0xFF8B5CF6),
                                modifier = Modifier.size(56.dp)
                            )
                            Text(
                                "Hardware Camera Biometrics",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Place your device at eye level and press start to authenticate automatically through your physical camera.",
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF64748B)
                            )
                            Button(
                                onClick = { 
                                    isCapturingFace = true 
                                    loginError = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.PhotoCamera, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Start Camera Face Scan")
                            }
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = pinText,
                    onValueChange = { pinText = it; loginError = false },
                    label = { Text("Student PIN Number") },
                    placeholder = { Text("Enter Student PIN") },
                    singleLine = true,
                    isError = loginError,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_pin_input"),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = passwordText,
                    onValueChange = { passwordText = it; loginError = false },
                    label = { Text("Password") },
                    isError = loginError,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                        val description = if (passwordVisible) "Hide password" else "Show password"
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(imageVector = image, contentDescription = description)
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("student_password_input"),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            if (loginError) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error icon",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Column {
                            Text(
                                text = "Authentication Failed",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = if (isBiometricMode && loginErrorMessage.isNotEmpty()) loginErrorMessage else "Wrong Student PIN or Password. Please check your credentials and try again.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            if (!isBiometricMode) {
                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        if (viewModel.performStudentLogin(pinText, passwordText)) {
                            loginError = false
                        } else {
                            loginError = true
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .testTag("student_login_btn"),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Login to Dashboard", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 4. STUDENT DASHBOARD
@Composable
fun StudentDashboardScreen(viewModel: MainViewModel) {
    val studentState by viewModel.currentStudent.collectAsState()
    val student = studentState ?: return

    val totalPeriods = student.attendance.size
    val presentCount = student.attendance.count { it }
    val percentage = if (totalPeriods > 0) (presentCount.toFloat() / totalPeriods * 100).toInt() else 0

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = { Text("Student Dashboard") },
                actions = {
                    IconButton(onClick = { viewModel.performLogout() }) {
                        Icon(Icons.AutoMirrored.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Bio Info Card
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile image / Avatar with Face frame
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(70.dp)
                            .background(Color(0xFFEFF6FF), CircleShape)
                            .border(2.dp, Color(0xFF3B82F6), CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            tint = Color(0xFF3B82F6),
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "PIN: ${student.pin}  •  Section: ${student.section}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF64748B)
                        )
                        Text(
                            text = student.branch,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF0F52BA),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Attendance KPI Card
            Card(
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (percentage >= 75) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Attendance Score",
                            style = MaterialTheme.typography.bodyLarge,
                            color = if (percentage >= 75) Color(0xFF065F46) else Color(0xFF991B1B),
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Required: Min 75%",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }

                    Text(
                        text = "$percentage%",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        color = if (percentage >= 75) Color(0xFF10B981) else Color(0xFFEF4444)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Period Wise Attendance Table Checklist
            Text(
                text = "Today's Attendance Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    for (i in 1..7) {
                        val isPresent = student.attendance.getOrNull(i - 1) ?: true
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(Color(0xFFF1F5F9), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "$i",
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF475569)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = "Period $i",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                            }

                            // Green tick or Red Cross
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                if (isPresent) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = "Present",
                                        tint = Color(0xFF10B981),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Present",
                                        color = Color(0xFF10B981),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Cancel,
                                        contentDescription = "Absent",
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Absent",
                                        color = Color(0xFFEF4444),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                        if (i < 7) {
                            HorizontalDivider(color = Color(0xFFF1F5F9))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action Buttons to open Marks
            Text(
                text = "Performance Cards",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { viewModel.navigateTo(Screen.MidMarks) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Mid-1 Marks", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.navigateTo(Screen.MidMarks) },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Mid-2 Marks", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { viewModel.navigateTo(Screen.SemesterMarks) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA)),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Semester", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// 5. MID MARKS & SEMESTER MARKS SCREENS
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentMarksScreen(viewModel: MainViewModel, isMid: Boolean) {
    val studentState by viewModel.currentStudent.collectAsState()
    val student = studentState ?: return

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isMid) "Midterm Marks" else "Semester Marks") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Student Context Header
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = student.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(text = "PIN: ${student.pin}  |  Branch: ${student.branch}", fontSize = 13.sp, color = Color(0xFF475569))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Tables Columns Display
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column {
                    // Columns headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0F52BA))
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(text = "Subject", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(2f))
                        if (isMid) {
                            Text(text = "Mid-1", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            Text(text = "Mid-2", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        } else {
                            Text(text = "Internal", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            Text(text = "External", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                        }
                        Text(text = "Result", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                    }

                    // Populate rows
                    val subjects = AcademicConfig.SUBJECTS
                    subjects.forEach { sub ->
                        val mid1 = student.mid1Marks[sub.name] ?: 20
                        val mid2 = student.mid2Marks[sub.name] ?: 21
                        val sMark = student.semesterMarks[sub.name] ?: SemMarks(18, 54)
                        val total = sMark.internal + sMark.external
                        val isPass = if (isMid) (mid1 >= 10 || mid2 >= 10) else (total >= 40)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = sub.name,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(2f)
                            )

                            if (isMid) {
                                Text(text = "$mid1/25", modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                Text(text = "$mid2/25", modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            } else {
                                Text(text = "${sMark.internal}/25", modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                Text(text = "${sMark.external}/75", modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                            }

                            // Pass/Fail color tag
                            Text(
                                text = if (isPass) "PASS" else "FAIL",
                                color = if (isPass) Color(0xFF10B981) else Color(0xFFEF4444),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.End
                            )
                        }
                        HorizontalDivider(color = Color(0xFFF1F5F9))
                    }
                }
            }
        }
    }
}

// 6. TEACHER LOGIN SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherLoginScreen(viewModel: MainViewModel) {
    var teacherIdText by remember { mutableStateOf("") }
    var passwordText by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Teacher Portal Access") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color(0xFFEFF6FF), RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Biometric Admin",
                    tint = Color(0xFF0F52BA),
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Teacher Login",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Log in using your registered academic credentials",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            OutlinedTextField(
                value = teacherIdText,
                onValueChange = { teacherIdText = it; loginError = false },
                label = { Text("Teacher ID") },
                placeholder = { Text("Enter Teacher ID") },
                singleLine = true,
                isError = loginError,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_id_input"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = passwordText,
                onValueChange = { passwordText = it; loginError = false },
                label = { Text("Password") },
                isError = loginError,
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    val image = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    val description = if (passwordVisible) "Hide password" else "Show password"
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("teacher_password_input"),
                shape = RoundedCornerShape(12.dp)
            )

            if (loginError) {
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Error,
                            contentDescription = "Error icon",
                            tint = MaterialTheme.colorScheme.error
                        )
                        Column {
                            Text(
                                text = "Authentication Failed",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "Wrong Teacher ID or Password. Teacher ID must start with 'T' (e.g., T101) and password must be 'password'.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (viewModel.performTeacherLogin(teacherIdText, passwordText)) {
                        loginError = false
                    } else {
                        loginError = true
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("teacher_login_btn"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Login as Teacher", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// 7. TEACHER DASHBOARD (Top Bar, Stats & Year Selection screen)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherDashboardScreen(viewModel: MainViewModel) {
    val tid by viewModel.currentTeacherId.collectAsState()
    val notificationsList by viewModel.notifications.collectAsState()
    val activeNotifsCount = notificationsList.size
    
    var showNotifPanel by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Faculty: CHILAKALA VISHAK") },
                actions = {
                    // Notification Bar Bell
                    Box {
                        IconButton(onClick = { showNotifPanel = !showNotifPanel }) {
                            BadgedBox(
                                badge = {
                                    if (activeNotifsCount > 0) {
                                        Badge { Text("$activeNotifsCount") }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Notifications")
                            }
                        }
                    }

                    // Logout Button
                    IconButton(onClick = { viewModel.performLogout() }) {
                        Icon(Icons.AutoMirrored.Default.ExitToApp, contentDescription = "Logout")
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Banner
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Welcome, CHILAKALA VISHAK!", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(text = "RTFRS Real-Time Face Recognition AI Portal is Active", color = Color(0xFF94A3B8), style = MaterialTheme.typography.bodySmall)
                        }
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(0xFF3B82F6), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.School, contentDescription = "Prof", tint = Color.White)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // quick utilities links
                Text(
                    text = "Quick Management Panel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            onClick = { viewModel.navigateTo(Screen.NewStudentRegistration) },
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .testTag("btn_new_student"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.PersonAdd, contentDescription = "Add", tint = Color(0xFF0F52BA))
                                Text("New Student", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                        }

                        Card(
                            onClick = { viewModel.navigateTo(Screen.CctvHub) },
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .testTag("btn_cctv_hub"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Videocam, contentDescription = "CCTV", tint = Color(0xFF8B5CF6))
                                Text("CCTV Control", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            onClick = { viewModel.navigateTo(Screen.ExcelUpload) },
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .testTag("btn_excel_upload"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.CloudUpload, contentDescription = "Excel", tint = Color(0xFF10B981))
                                Text("Upload Excel", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                        }

                        Card(
                            onClick = { viewModel.navigateTo(Screen.NotificationsList) },
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .testTag("btn_alerts"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = "Alerts", tint = Color(0xFFEF4444))
                                Text("System Alerts", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            onClick = { viewModel.navigateTo(Screen.StudentList) },
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .testTag("btn_manage_students"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.People, contentDescription = "Students", tint = Color(0xFFF59E0B))
                                Text("Manage Students", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                        }

                        Card(
                            onClick = { viewModel.navigateTo(Screen.Settings) },
                            modifier = Modifier
                                .weight(1f)
                                .height(100.dp)
                                .testTag("btn_settings"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color(0xFF64748B))
                                Text("System Settings", fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 4.dp))
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // YEAR SELECTION CARD BUTTONS
                Text(
                    text = "Select Academic Year",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                listOf("1st Year", "2nd Year", "3rd Year").forEach { yearName ->
                    Card(
                        onClick = {
                            viewModel.setSelectedYear(yearName)
                            viewModel.navigateTo(Screen.YearDashboard)
                        },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .background(Color(0xFFEFF6FF), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = yearName.take(1),
                                        fontWeight = FontWeight.Black,
                                        color = Color(0xFF0F52BA)
                                    )
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Column {
                                    Text(text = yearName, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                                    Text(text = "View automated attendance grids", style = MaterialTheme.typography.bodySmall, color = Color(0xFF64748B))
                                }
                            }
                            Icon(Icons.Default.ChevronRight, contentDescription = "Open")
                        }
                    }
                }
            }

            // Real-time Notification Dropdown Bell List Drawer panel
            AnimatedVisibility(
                visible = showNotifPanel,
                enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
                exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it }),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(300.dp)
                    .background(MaterialTheme.colorScheme.surface)
                    .align(Alignment.TopEnd)
                    .zIndex(200f)
                    .border(1.dp, Color(0xFFE2E8F0))
                    .padding(16.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Recent Real-time Alerts", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        IconButton(onClick = { showNotifPanel = false }) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    }
                    HorizontalDivider()

                    if (notificationsList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No alerts triggered", color = Color.Gray, fontSize = 13.sp)
                        }
                    } else {
                        LazyColumn(modifier = Modifier.fillMaxSize()) {
                            items(notificationsList.take(6)) { item ->
                                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(
                                                    if (item.type == NotificationType.ABSENT) Color.Red else Color(0xFFF97316),
                                                    CircleShape
                                                )
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                    Text(text = item.message, fontSize = 11.sp, color = Color.DarkGray, modifier = Modifier.padding(start = 16.dp))
                                    Text(text = item.timestamp, fontSize = 9.sp, color = Color.Gray, modifier = Modifier.padding(start = 16.dp))
                                    HorizontalDivider(modifier = Modifier.padding(top = 4.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// 8. YEAR DASHBOARD (Attendance Table, Stats Cards, and Face scan CCTV simulator!)
@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun YearDashboardScreen(viewModel: MainViewModel) {
    val selectedYear by viewModel.selectedYear.collectAsState()
    val filteredStudents by viewModel.filteredStudents.collectAsState()
    val searchVal by viewModel.searchQuery.collectAsState()
    val isScanning by viewModel.isCctvScanning.collectAsState()

    var usePhysicalCamera by remember { mutableStateOf(false) }
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)

    // Calculate quick stats
    val totalCount = filteredStudents.size
    var presentCount = 0
    var absentCount = 0
    
    // Aggregate status from period 1 (simplification for stats)
    filteredStudents.forEach {
        val countPresent = it.attendance.count { present -> present }
        if (countPresent >= 5) presentCount++ else absentCount++
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("$selectedYear Console") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    // Menu button
                    IconButton(onClick = { viewModel.navigateTo(Screen.StudentList) }) {
                        Icon(Icons.Default.MenuBook, contentDescription = "Student List")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            // CCTV camera simulator with flashing boxes (Examiner presentation highlight!)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(Color.Black, RoundedCornerShape(16.dp))
                    .border(2.dp, Color(0xFF3B82F6), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (usePhysicalCamera && cameraPermissionState.status.isGranted) {
                    CameraXPreview(modifier = Modifier.fillMaxSize())
                }

                // CCTV stream simulation drawing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Draw camera rec blinking dots
                    drawCircle(
                        color = Color.Red,
                        radius = 6.dp.toPx(),
                        center = Offset(30.dp.toPx(), 30.dp.toPx())
                    )
                }

                // Blinking CCTV simulator overlay
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isScanning) {
                        CircularProgressIndicator(color = Color(0xFF06B6D4), modifier = Modifier.size(32.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "AI CLASSROOM CAMERA LIVE SCANNING...",
                            color = Color(0xFF06B6D4),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Detecting faces and mapping biometrics",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp
                        )
                    } else {
                        if (usePhysicalCamera && !cameraPermissionState.status.isGranted) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = "Camera", tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { cameraPermissionState.launchPermissionRequest() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Grant Camera Permission")
                            }
                        } else {
                            Icon(Icons.Default.Videocam, contentDescription = "Camera", tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(48.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { viewModel.runAISimulatedScan() },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("ai_trigger_scan_btn")
                            ) {
                                Icon(Icons.Default.Face, contentDescription = "Scan")
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (usePhysicalCamera) "Run Live AI Face Scan" else "Simulate AI CCTV Scan")
                            }
                        }
                    }
                }

                // Camera overlay label
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(if (usePhysicalCamera) "DEVICE_CAMERA_LIVE" else "CAM_101_LIVE", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Feed Selection Row
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("CCTV Attendance Source:", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = { usePhysicalCamera = false },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = if (!usePhysicalCamera) Color(0xFFEFF6FF) else Color.Transparent,
                            contentColor = if (!usePhysicalCamera) Color(0xFF1E40AF) else Color.Gray
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Simulated Feed", fontSize = 11.sp)
                    }
                    TextButton(
                        onClick = { 
                            usePhysicalCamera = true
                            if (!cameraPermissionState.status.isGranted) {
                                cameraPermissionState.launchPermissionRequest()
                            }
                        },
                        colors = ButtonDefaults.textButtonColors(
                            containerColor = if (usePhysicalCamera) Color(0xFFEFF6FF) else Color.Transparent,
                            contentColor = if (usePhysicalCamera) Color(0xFF1E40AF) else Color.Gray
                        ),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Physical Camera", fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // STATS CARDS
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Total
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Total Students", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
                        Text("$totalCount", fontSize = 20.sp, fontWeight = FontWeight.Black)
                    }
                }
                // Present
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE6F4EA))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Present Today", fontSize = 11.sp, color = Color(0xFF137333), fontWeight = FontWeight.Bold)
                        Text("$presentCount", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF137333))
                    }
                }
                // Absent
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFCE8E6))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Absent Today", fontSize = 11.sp, color = Color(0xFFC5221F), fontWeight = FontWeight.Bold)
                        Text("$absentCount", fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFFC5221F))
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Search Filter Row
            OutlinedTextField(
                value = searchVal,
                onValueChange = { viewModel.setSearchQuery(it) },
                placeholder = { Text("Search by student name or PIN...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // SCROLLABLE ATTENDANCE TABLE
            Text(
                text = "Automated Real-Time Period Table",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                // Table is horizontally scrollable, rows are vertically scrollable
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(rememberScrollState())
                ) {
                    Column {
                        // Table Header row
                        Row(
                            modifier = Modifier
                                .background(Color(0xFF0F52BA))
                                .padding(vertical = 12.dp, horizontal = 16.dp)
                        ) {
                            Text("Student Name", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(130.dp))
                            Text("PIN Number", color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.width(100.dp))
                            for (p in 1..7) {
                                Text(
                                    text = "P$p",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.width(48.dp)
                                )
                            }
                        }

                        // Table Body Rows
                        LazyColumn(modifier = Modifier.fillMaxWidth()) {
                            items(filteredStudents) { student ->
                                Row(
                                    modifier = Modifier
                                        .padding(vertical = 10.dp, horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = student.name,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.width(130.dp),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = student.pin,
                                        fontFamily = FontFamily.Monospace,
                                        modifier = Modifier.width(100.dp)
                                    )

                                    // Render 7 Periods check ticks/crosses
                                    for (p in 1..7) {
                                        val isPresent = student.attendance.getOrNull(p - 1) ?: true
                                        Box(
                                            modifier = Modifier.width(48.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (isPresent) {
                                                Text("✔", color = Color(0xFF10B981), fontWeight = FontWeight.Black, fontSize = 16.sp)
                                            } else {
                                                Text("✖", color = Color(0xFFEF4444), fontWeight = FontWeight.Black, fontSize = 16.sp)
                                            }
                                        }
                                    }
                                }
                                HorizontalDivider(color = Color(0xFFF1F5F9))
                            }
                        }
                    }
                }
            }
        }
    }
}

// 9. NEW STUDENT REGISTRATION (Captures facial biometric simulation!)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewStudentRegistrationScreen(viewModel: MainViewModel) {
    val name by viewModel.regName.collectAsState()
    val pin by viewModel.regPin.collectAsState()
    val password by viewModel.regPassword.collectAsState()
    val branch by viewModel.regBranch.collectAsState()
    val year by viewModel.regYear.collectAsState()
    val section by viewModel.regSection.collectAsState()
    val parentName by viewModel.regParentName.collectAsState()
    val parentMobile by viewModel.regParentMobile.collectAsState()
    val parentEmail by viewModel.regParentEmail.collectAsState()
    val photo by viewModel.regCapturedPhoto.collectAsState()
    val message by viewModel.registrationMessage.collectAsState()
    val registeredCredentials by viewModel.registeredCredentials.collectAsState()

    var isCapturingFace by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Student Face Enrollment") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // FACE PHOTO ENROLLER CARD
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(Color(0xFFF8FAFC), RoundedCornerShape(16.dp))
                    .border(
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                val currentPhoto = photo
                if (isCapturingFace) {
                    CameraEnrollmentView(
                        onPhotoCaptured = { base64 ->
                            viewModel.regCapturedPhoto.value = base64
                            isCapturingFace = false
                        },
                        onCancel = {
                            isCapturingFace = false
                        },
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                    )
                } else if (currentPhoto != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.fillMaxSize().padding(16.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .border(3.dp, Color(0xFF10B981), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (currentPhoto.startsWith("face_features")) {
                                Icon(
                                    imageVector = Icons.Default.Face,
                                    contentDescription = "Simulated Face",
                                    tint = Color(0xFF0F52BA),
                                    modifier = Modifier.size(64.dp)
                                )
                            } else {
                                val bitmap = remember(currentPhoto) {
                                    try {
                                        val decodedBytes = Base64.decode(currentPhoto, Base64.DEFAULT)
                                        BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                                    } catch (e: Exception) {
                                        null
                                    }
                                }
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap.asImageBitmap(),
                                        contentDescription = "Student Photo",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Icon(Icons.Default.Face, contentDescription = "Face", modifier = Modifier.fillMaxSize())
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("Facial Biometric Enrolled Successfully", color = Color(0xFF10B981), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        TextButton(onClick = { viewModel.regCapturedPhoto.value = null }) {
                            Text("Retake Photo", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { isCapturingFace = true }
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color(0xFFEFF6FF), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Capture Face",
                                tint = Color(0xFF0F52BA),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Connect Hardware Camera",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "RTFRS will open your physical camera to enroll facial metrics.",
                            fontSize = 11.sp,
                            color = Color.Gray,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { isCapturingFace = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Open Real-time Camera Feed", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = {
                                viewModel.regCapturedPhoto.value = "face_features_encoded_biometrics"
                            }
                        ) {
                            Text("Use Simulated Face Data Instead", color = Color(0xFF8B5CF6), fontSize = 11.sp)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // FORM FIELDS
            Text(
                text = "Biometric & Bio Details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = name,
                onValueChange = { viewModel.regName.value = it },
                label = { Text("Full Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("reg_name"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { viewModel.regPin.value = it },
                    label = { Text("PIN Number (User ID) *") },
                    placeholder = { Text("e.g. 23EEE005") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("reg_pin"),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = { viewModel.generateCredentials() },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA)),
                    modifier = Modifier.height(56.dp).padding(top = 4.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Regenerate")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Auto ID", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            var regPasswordVisible by remember { mutableStateOf(false) }

            OutlinedTextField(
                value = password,
                onValueChange = { viewModel.regPassword.value = it },
                label = { Text("Login Password *") },
                singleLine = true,
                visualTransformation = if (regPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    val image = if (regPasswordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff
                    val description = if (regPasswordVisible) "Hide password" else "Show password"
                    IconButton(onClick = { regPasswordVisible = !regPasswordVisible }) {
                        Icon(imageVector = image, contentDescription = description)
                    }
                },
                modifier = Modifier.fillMaxWidth().testTag("reg_password"),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = branch,
                    onValueChange = { viewModel.regBranch.value = it },
                    label = { Text("Branch") },
                    singleLine = true,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = section,
                    onValueChange = { viewModel.regSection.value = it },
                    label = { Text("Section") },
                    singleLine = true,
                    modifier = Modifier.width(80.dp),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Year selection dropdown
            OutlinedTextField(
                value = year,
                onValueChange = { viewModel.regYear.value = it },
                label = { Text("Academic Year (1st, 2nd, 3rd Year)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "Parent Communication Contacts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            OutlinedTextField(
                value = parentName,
                onValueChange = { viewModel.regParentName.value = it },
                label = { Text("Parent Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = parentMobile,
                onValueChange = { viewModel.regParentMobile.value = it },
                label = { Text("Parent Mobile Number *") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = parentEmail,
                onValueChange = { viewModel.regParentEmail.value = it },
                label = { Text("Parent Email (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Form response message
            message?.let { msg ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (msg.contains("Registered")) Color(0xFFE6F4EA) else Color(0xFFFCE8E6)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (msg.contains("Registered")) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = "Status",
                            tint = if (msg.contains("Registered")) Color(0xFF137333) else Color(0xFFC5221F)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = msg,
                            color = if (msg.contains("Registered")) Color(0xFF137333) else Color(0xFFC5221F),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { viewModel.handleRegisterStudent() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("submit_registration"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Complete Enrollment & Save", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }

    // Success Dialog showing newly produced credentials
    registeredCredentials?.let { student ->
        AlertDialog(
            onDismissRequest = { viewModel.registeredCredentials.value = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF10B981),
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Credentials Produced!", fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                    Text(
                        text = "Share these login details with the student/parent so they do not have to sign up manually.",
                        fontSize = 13.sp,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Student Name:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(student.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("User ID (PIN):", fontWeight = FontWeight.SemiBold, fontSize = 13.sp, color = Color(0xFF0F52BA))
                                Text(student.pin, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF0F52BA))
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Password:", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                                Text(student.password, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFFD97706))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.registeredCredentials.value = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA))
                ) {
                    Text("Got it")
                }
            }
        )
    }
}

// 10. EXCEL MARKS UPLOAD (Reads real spreadsheet xlsx via contracts, or mock simulation for demo)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExcelUploadScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val msg by viewModel.excelMessage.collectAsState()

    // File launcher picker
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(it)
                if (inputStream != null) {
                    viewModel.importExcelFile(inputStream)
                } else {
                    Toast.makeText(context, "Could not open selected spreadsheet", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                Toast.makeText(context, "Spreadsheet read error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Spreadsheet Sync Engine") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(Color(0xFFE6F4EA), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FileUpload,
                    contentDescription = "Excel Upload Icon",
                    tint = Color(0xFF137333),
                    modifier = Modifier.size(50.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Bulk Marks Uploader",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Text(
                text = "Select any .xlsx Microsoft Excel spreadsheet to map mid and sem scores dynamically by PIN.",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 32.dp, start = 16.dp, end = 16.dp)
            )

            // UPLOAD SPREADSHEET BUTTON
            Button(
                onClick = { launcher.launch("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("upload_excel_btn"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF137333))
            ) {
                Icon(Icons.Default.FolderOpen, contentDescription = "Folder")
                Spacer(modifier = Modifier.width(10.dp))
                Text("Select Excel (.xlsx) File", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // SIMULATED EXCEL SPREADSHEET BUTTON (Excellent fallback for emulator presentation)
            OutlinedButton(
                onClick = { viewModel.importSimulatedExcelTemplate() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("mock_excel_btn"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF137333))
            ) {
                Icon(Icons.Default.IntegrationInstructions, contentDescription = "Template", tint = Color(0xFF137333))
                Spacer(modifier = Modifier.width(10.dp))
                Text("Auto-Inject Excel Template", color = Color(0xFF137333), fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            // Msg status card
            msg?.let { m ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 32.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (m.contains("successfully") || m.contains("imported")) Color(0xFFE6F4EA) else Color(0xFFFCE8E6)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (m.contains("successfully") || m.contains("imported")) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = "Status",
                            tint = if (m.contains("successfully") || m.contains("imported")) Color(0xFF137333) else Color(0xFFC5221F)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = m,
                            color = if (m.contains("successfully") || m.contains("imported")) Color(0xFF137333) else Color(0xFFC5221F),
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Excel Column Format Guide
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Supported Columns Format Guide", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Sheet1 cols: PIN Number | Student Name | Subject | Mid-1 | Mid-2 | Semester",
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color.DarkGray
                    )
                }
            }
        }
    }
}

// 11. GENERAL STUDENT LIST
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentListScreen(viewModel: MainViewModel) {
    val students by viewModel.students.collectAsState()
    var selectedYearFilter by remember { mutableStateOf("All") }
    val yearsList = listOf("All", "1st Year", "2nd Year", "3rd Year")

    val filteredStudents = remember(students, selectedYearFilter) {
        if (selectedYearFilter == "All") {
            students
        } else {
            students.filter { it.year.equals(selectedYearFilter, ignoreCase = true) }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Registered Student List") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Horizontal row of Year Filter Cards/Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                yearsList.forEach { yr ->
                    val isSelected = selectedYearFilter == yr
                    val count = if (yr == "All") {
                        students.size
                    } else {
                        students.count { it.year.equals(yr, ignoreCase = true) }
                    }

                    Card(
                        onClick = { selectedYearFilter = yr },
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFFF1F5F9),
                            contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else Color(0xFF475569)
                        ),
                        border = if (isSelected) null else BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.testTag("year_filter_$yr")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSelected) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                            }
                            Text("$yr ($count)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            if (filteredStudents.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = null,
                            tint = Color.LightGray,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "No students registered for $selectedYearFilter",
                            color = Color.Gray,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp)
                ) {
                    items(filteredStudents) { student ->
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .border(1.dp, Color(0xFFE2E8F0), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val photoBase64 = student.photoBase64
                                if (photoBase64 != null && !photoBase64.startsWith("face_features")) {
                                    val bitmap = remember(photoBase64) {
                                        try {
                                            val decodedBytes = Base64.decode(photoBase64, Base64.DEFAULT)
                                            BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)
                                        } catch (e: Exception) {
                                            null
                                        }
                                    }
                                    if (bitmap != null) {
                                        Image(
                                            bitmap = bitmap.asImageBitmap(),
                                            contentDescription = "Student Photo",
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    } else {
                                        Icon(Icons.Default.AccountCircle, contentDescription = "Face", modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                                    }
                                } else {
                                    Icon(Icons.Default.AccountCircle, contentDescription = "Face", modifier = Modifier.fillMaxSize(), tint = Color.Gray)
                                }
                            }

                            Column {
                                Text(text = student.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(text = "PIN: ${student.pin}  |  Branch: ${student.branch}", fontSize = 12.sp, color = Color.Gray)
                                Text(text = "Year: ${student.year}  |  Section: ${student.section}", fontSize = 12.sp, color = Color.Gray)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .background(Color(0xFFEFF6FF), CircleShape)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text("Enrolled", color = Color(0xFF0F52BA), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
}
}

// 12. SYSTEM ALERTS / NOTIFICATION LOG SCREEN
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsListScreen(viewModel: MainViewModel) {
    val notifications by viewModel.notifications.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Real-time CCTV Alerts") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.clearAllNotifications() }) {
                        Text("Clear Logs")
                    }
                }
            )
        }
    ) { innerPadding ->
        if (notifications.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.NotificationsNone, contentDescription = "Empty", tint = Color.LightGray, modifier = Modifier.size(64.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("No alerts triggered. Activate CCTV Simulator.", color = Color.Gray)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
            ) {
                items(notifications) { item ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when (item.type) {
                                NotificationType.ABSENT -> Color(0xFFFEF2F2)
                                NotificationType.UNKNOWN_PERSON -> Color(0xFFFFF7ED)
                                else -> Color(0xFFF8FAFC)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = when (item.type) {
                                            NotificationType.ABSENT -> Icons.Default.Cancel
                                            NotificationType.UNKNOWN_PERSON -> Icons.Default.ReportProblem
                                            NotificationType.CAMERA_OFFLINE -> Icons.Default.CloudOff
                                            else -> Icons.Default.Info
                                        },
                                        contentDescription = "Alert Type",
                                        tint = when (item.type) {
                                            NotificationType.ABSENT -> Color(0xFFEF4444)
                                            NotificationType.UNKNOWN_PERSON -> Color(0xFFF97316)
                                            else -> Color(0xFF3B82F6)
                                        },
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(text = item.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }
                                Text(text = item.timestamp, fontSize = 10.sp, color = Color.Gray)
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = item.message, fontSize = 12.sp, color = Color.DarkGray)
                        }
                    }
                }
            }
        }
    }
}

// 13. SETTINGS & APP INFO
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: MainViewModel) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text("AI System Settings", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))

            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Auto Face Detection Threshold", fontWeight = FontWeight.SemiBold)
                    Text("Min score confidence: 85%", fontSize = 12.sp, color = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text("About RTFRS App", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color.Gray)
            Spacer(modifier = Modifier.height(12.dp))

            Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Project Name: Real-Time Face Recognition Attendance", fontWeight = FontWeight.SemiBold)
                    Text("Framework: Jetpack Compose Material 3", fontSize = 12.sp, color = Color.Gray)
                    Text("Backend: Cloud Firestore & Firebase Storage", fontSize = 12.sp, color = Color.Gray)
                    Text("Version: 1.0.0 (Production-Ready)", fontSize = 12.sp, color = Color.Gray)
                }
            }
        }
    }
}

// SUB COMPONENT: Heads-Up overlay push-like banner
@Composable
fun HeadsUpNotificationBanner(notif: NotificationItem, onDismiss: () -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // dark sleek slate
        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
        border = BorderStroke(1.5.dp, Color(0xFFEF4444)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDismiss() }
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color(0xFFFEF2F2), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsActive,
                    contentDescription = "Alert",
                    tint = Color(0xFFEF4444),
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notif.title,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Text(
                    text = notif.message,
                    color = Color(0xFFCBD5E1),
                    fontSize = 11.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(onClick = onDismiss) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CctvHubScreen(viewModel: MainViewModel) {
    val cameras by viewModel.cameras.collectAsState()
    val camName by viewModel.camName.collectAsState()
    val camRtspUrl by viewModel.camRtspUrl.collectAsState()
    val camLocation by viewModel.camLocation.collectAsState()
    val camIpAddress by viewModel.camIpAddress.collectAsState()
    val camPort by viewModel.camPort.collectAsState()
    val camBrand by viewModel.camBrand.collectAsState()
    val selectedCamera by viewModel.selectedCameraForEdit.collectAsState()

    val isTesting by viewModel.isTestingCctvConnection.collectAsState()
    val testResult by viewModel.cctvTestResult.collectAsState()
    val scanningCamId by viewModel.scanningCameraId.collectAsState()

    var showAddForm by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI CCTV Control Center") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateBack() }) {
                        Icon(Icons.AutoMirrored.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showAddForm = !showAddForm }) {
                        Icon(
                            imageVector = if (showAddForm) Icons.Default.Close else Icons.Default.AddAPhoto,
                            contentDescription = "Toggle Form",
                            tint = if (showAddForm) Color.Red else Color(0xFF0F52BA)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(scrollState)
        ) {
            // CCTV OVERVIEW BANNER
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)) // Sleek cyber slate
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Surveillance Core Status", color = Color(0xFF94A3B8), fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Active RTFRS Live Feeds", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(Color(0xFF10B981), CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                val onlineCount = cameras.count { it.isOnline }
                                Text("$onlineCount Online", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(8.dp).background(Color(0xFFEF4444), CircleShape))
                                Spacer(modifier = Modifier.width(6.dp))
                                val offlineCount = cameras.count { !it.isOnline }
                                Text("$offlineCount Offline", color = Color(0xFFCBD5E1), fontSize = 12.sp)
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(Color(0xFF1E293B), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Shield",
                            tint = Color(0xFF8B5CF6),
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ADD / EDIT FORM
            AnimatedVisibility(visible = showAddForm || selectedCamera != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.5.dp, Color(0xFF8B5CF6).copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (selectedCamera != null) "Edit IP Camera Configuration" else "Configure New CCTV Camera Stream",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF8B5CF6)
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = camName,
                            onValueChange = { viewModel.camName.value = it },
                            label = { Text("Camera Name *") },
                            placeholder = { Text("e.g. Lecture Hall Alpha") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("cam_form_name")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = camRtspUrl,
                            onValueChange = { viewModel.camRtspUrl.value = it },
                            label = { Text("RTSP Stream URL *") },
                            placeholder = { Text("rtsp://admin:pass@ip:port/h264") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("cam_form_rtsp")
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = camIpAddress,
                                onValueChange = { viewModel.camIpAddress.value = it },
                                label = { Text("IP Address *") },
                                placeholder = { Text("e.g. 192.168.1.105") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.3f).testTag("cam_form_ip")
                            )

                            OutlinedTextField(
                                value = camPort,
                                onValueChange = { viewModel.camPort.value = it },
                                label = { Text("Port") },
                                placeholder = { Text("554") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(0.7f).testTag("cam_form_port")
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = camLocation,
                                onValueChange = { viewModel.camLocation.value = it },
                                label = { Text("Location") },
                                placeholder = { Text("Classroom 101 / AI Lab") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("cam_form_location")
                            )

                            OutlinedTextField(
                                value = camBrand,
                                onValueChange = { viewModel.camBrand.value = it },
                                label = { Text("Brand / Codec") },
                                placeholder = { Text("Hikvision / H.264") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f).testTag("cam_form_brand")
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Connect Handshake Validator Output
                        testResult?.let { result ->
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (result.contains("SUCCESS")) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                                ),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (result.contains("SUCCESS")) Icons.Default.CheckCircle else Icons.Default.Error,
                                        contentDescription = "Test Connection Result",
                                        tint = if (result.contains("SUCCESS")) Color(0xFF10B981) else Color(0xFFEF4444)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = result,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (result.contains("SUCCESS")) Color(0xFF047857) else Color(0xFFB91C1C)
                                    )
                                }
                            }
                        }

                        if (isTesting) {
                            LinearProgressIndicator(
                                color = Color(0xFF8B5CF6),
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.testCctvConnection(camIpAddress, camPort) },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF475569)),
                                shape = RoundedCornerShape(12.dp),
                                enabled = !isTesting && camIpAddress.isNotEmpty(),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.Dns, contentDescription = "Test IP")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Test RTSP", fontSize = 11.sp)
                            }

                            Button(
                                onClick = {
                                    val saved = viewModel.addOrUpdateCctvCamera()
                                    if (saved) {
                                        Toast.makeText(context, "Camera Stream Linked!", Toast.LENGTH_SHORT).show()
                                        showAddForm = false
                                    } else {
                                        Toast.makeText(context, "Fill Name, RTSP URL and IP", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1.2f).testTag("save_cam_btn")
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Save")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save Feeds", fontSize = 11.sp)
                            }

                            IconButton(
                                onClick = {
                                    viewModel.clearCameraForm()
                                    showAddForm = false
                                },
                                modifier = Modifier.background(Color(0xFFF1F5F9), RoundedCornerShape(12.dp))
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Clear", tint = Color.Gray)
                            }
                        }
                    }
                }
            }

            // LIST OF CAMERAS Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Live Surveillance Desk",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                if (!showAddForm && selectedCamera == null) {
                    TextButton(onClick = { showAddForm = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Cam")
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Camera")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (cameras.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(32.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.VideocamOff, contentDescription = "No Cams", tint = Color.Gray, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("No CCTV Cameras Registered", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Add an RTSP stream camera above to start scanning classrooms.", fontSize = 12.sp, color = Color.Gray, textAlign = TextAlign.Center)
                    }
                }
            } else {
                cameras.forEach { camera ->
                    val isScanning = scanningCamId == camera.id
                    CctvCameraCard(
                        camera = camera,
                        isScanning = isScanning,
                        onScanClick = { viewModel.runAIScanOnCamera(camera) },
                        onToggleOnlineClick = { viewModel.toggleCctvCameraOnline(camera.id) },
                        onEditClick = {
                            viewModel.selectCameraForEditing(camera)
                            showAddForm = true
                        },
                        onDeleteClick = { viewModel.deleteCctvCamera(camera.id) }
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun CctvCameraCard(
    camera: CctvCamera,
    isScanning: Boolean,
    onScanClick: () -> Unit,
    onToggleOnlineClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cctv_effects")
    
    val blinkAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blinkAlpha"
    )

    val scanY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 160f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scanSweep"
    )

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        modifier = Modifier.fillMaxWidth().testTag("cctv_card_${camera.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (camera.isOnline) Icons.Default.Sensors else Icons.Default.SensorsOff,
                        contentDescription = "Status",
                        tint = if (camera.isOnline) Color(0xFF10B981) else Color(0xFFEF4444)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(camera.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            text = "${camera.brand} • ${camera.location} • RTSP Link",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp
                        )
                    }
                }

                IconButton(
                    onClick = onToggleOnlineClick,
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            if (camera.isOnline) Color(0xFF065F46) else Color(0xFF7F1D1D),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.PowerSettingsNew,
                        contentDescription = "Toggle Power",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(Color.Black, RoundedCornerShape(12.dp))
                    .border(
                        BorderStroke(
                            1.5.dp,
                            if (isScanning) Color(0xFF8B5CF6) else if (camera.isOnline) Color(0xFF334155) else Color(0xFF7F1D1D)
                        ),
                        RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (camera.isOnline) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        drawLine(Color.White.copy(alpha = 0.08f), Offset(w / 2f, 0f), Offset(w / 2f, h), strokeWidth = 1f)
                        drawLine(Color.White.copy(alpha = 0.08f), Offset(0f, h / 2f), Offset(w, h / 2f), strokeWidth = 1f)
                        
                        val bracketLen = 12.dp.toPx()
                        val bracketStroke = 2.dp.toPx()
                        val bracketColor = Color.White.copy(alpha = 0.3f)
                        drawLine(bracketColor, Offset(10.dp.toPx(), 10.dp.toPx()), Offset(10.dp.toPx() + bracketLen, 10.dp.toPx()), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(10.dp.toPx(), 10.dp.toPx()), Offset(10.dp.toPx(), 10.dp.toPx() + bracketLen), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(w - 10.dp.toPx(), 10.dp.toPx()), Offset(w - 10.dp.toPx() - bracketLen, 10.dp.toPx()), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(w - 10.dp.toPx(), 10.dp.toPx()), Offset(w - 10.dp.toPx(), 10.dp.toPx() + bracketLen), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(10.dp.toPx(), h - 10.dp.toPx()), Offset(10.dp.toPx() + bracketLen, h - 10.dp.toPx()), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(10.dp.toPx(), h - 10.dp.toPx()), Offset(10.dp.toPx(), h - 10.dp.toPx() - bracketLen), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(w - 10.dp.toPx(), h - 10.dp.toPx()), Offset(w - 10.dp.toPx() - bracketLen, h - 10.dp.toPx()), strokeWidth = bracketStroke)
                        drawLine(bracketColor, Offset(w - 10.dp.toPx(), h - 10.dp.toPx()), Offset(w - 10.dp.toPx(), h - 10.dp.toPx() - bracketLen), strokeWidth = bracketStroke)
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(Color.Red.copy(alpha = blinkAlpha), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("LIVE", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            }
                            Text("STREAM ACTIVE", color = Color(0xFF10B981), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("IP: ${camera.ipAddress}", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp)
                                Text("PORT: ${camera.port} RTSP", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("FPS: 30 | 1080p", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp)
                                Text("BITRATE: 4.8 Mbps", color = Color.White.copy(alpha = 0.5f), fontSize = 8.sp)
                            }
                        }
                    }

                    if (isScanning) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .offset(y = scanY.dp)
                                .background(Color(0xFF8B5CF6))
                        )

                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .offset(x = (-30).dp, y = (-20).dp)
                                .border(BorderStroke(1.5.dp, Color(0xFF06B6D4)), RoundedCornerShape(4.dp))
                        ) {
                            Text("RAHUL 98%", color = Color(0xFF06B6D4), fontSize = 7.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .offset(x = 60.dp, y = 20.dp)
                                .border(BorderStroke(1.5.dp, Color(0xFF10B981)), RoundedCornerShape(4.dp))
                        ) {
                            Text("SIMRAN 94%", color = Color(0xFF10B981), fontSize = 7.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(2.dp))
                        }

                        Box(
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(color = Color(0xFF8B5CF6), modifier = Modifier.size(16.dp), strokeWidth = 1.5.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("SCANNING BIOMETRICS...", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        IconButton(
                            onClick = onScanClick,
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color.White.copy(alpha = 0.12f), CircleShape)
                        ) {
                            Icon(Icons.Default.Face, contentDescription = "Run Scan", tint = Color.White, modifier = Modifier.size(24.dp))
                        }
                    }
                } else {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.VideocamOff, contentDescription = "Offline", tint = Color.Red.copy(alpha = 0.6f), modifier = Modifier.size(36.dp))
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("FEED DISCONNECTED", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        Text("Verify IP details and toggle feed power switch", color = Color.Gray, fontSize = 9.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = onScanClick,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        shape = RoundedCornerShape(8.dp),
                        enabled = camera.isOnline && !isScanning,
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Face, contentDescription = "AI Scan", modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("AI Face Scan", fontSize = 11.sp)
                    }

                    OutlinedButton(
                        onClick = onEditClick,
                        border = BorderStroke(1.dp, Color(0xFF475569)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(36.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.White, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Config", color = Color.White, fontSize = 11.sp)
                    }
                }

                IconButton(
                    onClick = onDeleteClick,
                    modifier = Modifier
                        .size(36.dp)
                        .background(Color(0xFF3F1D1D).copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraXPreview(
    modifier: Modifier = Modifier,
    lensFacing: Int = CameraSelector.LENS_FACING_FRONT,
    imageCapture: ImageCapture? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalContext.current as LifecycleOwner
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    DisposableEffect(lifecycleOwner) {
        onDispose {
            try {
                val cameraProvider = cameraProviderFuture.get()
                cameraProvider.unbindAll()
            } catch (exc: Exception) {
                // Ignore errors on unbind
            }
        }
    }

    AndroidView(
        factory = { ctx ->
            val previewView = PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val cameraSelector = CameraSelector.Builder()
                    .requireLensFacing(lensFacing)
                    .build()

                try {
                    cameraProvider.unbindAll()
                    if (imageCapture != null) {
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview,
                            imageCapture
                        )
                    } else {
                        cameraProvider.bindToLifecycle(
                            lifecycleOwner,
                            cameraSelector,
                            preview
                        )
                    }
                } catch (exc: Exception) {
                    exc.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
            previewView
        },
        modifier = modifier
    )
}

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun CameraEnrollmentView(
    onPhotoCaptured: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cameraPermissionState = rememberPermissionState(android.Manifest.permission.CAMERA)
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_FRONT) }
    val imageCapture = remember { ImageCapture.Builder().build() }
    var isCapturing by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (!cameraPermissionState.status.isGranted) {
            cameraPermissionState.launchPermissionRequest()
        }
    }

    if (cameraPermissionState.status.isGranted) {
        Box(
            modifier = modifier
                .background(Color.Black)
        ) {
            CameraXPreview(
                modifier = Modifier.fillMaxSize(),
                lensFacing = lensFacing,
                imageCapture = imageCapture
            )

            // Target circle guidelines
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val radius = 90.dp.toPx()
                drawCircle(
                    color = Color(0xFF10B981),
                    radius = radius,
                    center = Offset(w / 2f, h / 2f),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx())
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Cancel", tint = Color.White)
                    }

                    Text(
                        "Align Face in Circle",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    )

                    IconButton(
                        onClick = {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                                CameraSelector.LENS_FACING_BACK
                            } else {
                                CameraSelector.LENS_FACING_FRONT
                            }
                        },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), CircleShape)
                    ) {
                        Icon(Icons.Default.FlipCameraAndroid, contentDescription = "Flip Camera", tint = Color.White)
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(color = Color(0xFF10B981))
                    } else {
                        IconButton(
                            onClick = {
                                isCapturing = true
                                try {
                                    imageCapture.takePicture(
                                        ContextCompat.getMainExecutor(context),
                                        object : ImageCapture.OnImageCapturedCallback() {
                                            override fun onCaptureSuccess(image: ImageProxy) {
                                                try {
                                                    val buffer = image.planes[0].buffer
                                                    val bytes = ByteArray(buffer.remaining())
                                                    buffer.get(bytes)
                                                    var originalBitmap = BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
                                                    
                                                    val rotationDegrees = image.imageInfo.rotationDegrees
                                                    if (rotationDegrees != 0) {
                                                        val matrix = Matrix()
                                                        matrix.postRotate(rotationDegrees.toFloat())
                                                        originalBitmap = Bitmap.createBitmap(
                                                            originalBitmap,
                                                            0, 0,
                                                            originalBitmap.width,
                                                            originalBitmap.height,
                                                            matrix, true
                                                        )
                                                    }
                                                    
                                                    val outputStream = ByteArrayOutputStream()
                                                    originalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, outputStream)
                                                    val base64String = Base64.encodeToString(outputStream.toByteArray(), Base64.NO_WRAP)
                                                    
                                                    onPhotoCaptured(base64String)
                                                } catch (e: Exception) {
                                                    e.printStackTrace()
                                                    Toast.makeText(context, "Error decoding image: ${e.message}", Toast.LENGTH_SHORT).show()
                                                } finally {
                                                    image.close()
                                                    isCapturing = false
                                                }
                                            }

                                            override fun onError(exception: ImageCaptureException) {
                                                isCapturing = false
                                                Toast.makeText(context, "Capture failed: ${exception.message}", Toast.LENGTH_SHORT).show()
                                            }
                                        }
                                    )
                                } catch (e: Exception) {
                                    isCapturing = false
                                    Toast.makeText(context, "Camera capture error: ${e.message}", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .size(64.dp)
                                .background(Color.White, CircleShape)
                                .border(4.dp, Color.White.copy(alpha = 0.4f), CircleShape)
                        ) {
                            Icon(Icons.Default.Camera, contentDescription = "Shutter", tint = Color(0xFF0F52BA), modifier = Modifier.size(28.dp))
                        }
                    }
                }
            }
        }
    } else {
        Column(
            modifier = modifier
                .background(Color(0xFFF1F5F9))
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.PhotoCamera, contentDescription = "Camera Permission", tint = Color.Gray, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Camera Permission Required", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "RTFRS needs camera access to capture student face enrollment photos for physical identity registration.",
                fontSize = 10.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = { cameraPermissionState.launchPermissionRequest() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F52BA)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Grant Camera Permission", fontSize = 11.sp)
            }
        }
    }
}

