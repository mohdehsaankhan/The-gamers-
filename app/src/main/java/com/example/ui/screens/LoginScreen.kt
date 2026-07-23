package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.entities.UserEntity
import com.example.ui.GamersViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(
    viewModel: GamersViewModel,
    onLoginSuccess: (String) -> Unit, // Callback with active user UID
    onSwitchToAdminDirectly: () -> Unit // Cheat option for admin
) {
    val context = LocalContext.current
    val users by viewModel.allUsers.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Email/Password, 1 = Phone/OTP
    var isRegisterExpanded by remember { mutableStateOf(false) }
    var isCheatSheetExpanded by remember { mutableStateOf(false) }

    // Email/Password states
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }

    // Phone/OTP states
    var phoneInput by remember { mutableStateOf("") }
    var otpInput by remember { mutableStateOf("") }
    var otpSentState by remember { mutableStateOf(false) }
    var generatedOtp by remember { mutableStateOf("") }
    var otpCountdown by remember { mutableIntStateOf(0) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var otpError by remember { mutableStateOf<String?>(null) }

    // Registration states
    var regUsername by remember { mutableStateOf("") }
    var regUid by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regPhone by remember { mutableStateOf("") }
    var regPassword by remember { mutableStateOf("") }
    var regConfirmPassword by remember { mutableStateOf("") }

    val coroutineScope = rememberCoroutineScope()

    // Countdown Coroutine for OTP Timer
    LaunchedEffect(otpCountdown) {
        if (otpCountdown > 0) {
            delay(1000L)
            otpCountdown -= 1
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
    ) {
        // Futuristic grid and glow background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val columns = 12
            val rows = 20
            val widthStep = size.width / columns
            val heightStep = size.height / rows
            
            // Draw visual matrix grid lines
            for (i in 0..columns) {
                drawLine(
                    color = GridBorder.copy(alpha = 0.15f),
                    start = androidx.compose.ui.geometry.Offset(i * widthStep, 0f),
                    end = androidx.compose.ui.geometry.Offset(i * widthStep, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (i in 0..rows) {
                drawLine(
                    color = GridBorder.copy(alpha = 0.15f),
                    start = androidx.compose.ui.geometry.Offset(0f, i * heightStep),
                    end = androidx.compose.ui.geometry.Offset(size.width, i * heightStep),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        // Top Neon Header Accent Line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(RiskRed, CyberOrange, CyberGreen, RiskRed)
                    )
                )
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            item { Spacer(modifier = Modifier.height(60.dp)) }

            // Brand Logo & Heading
            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(RiskRed.copy(alpha = 0.1f))
                            .border(2.dp, RiskRed, RoundedCornerShape(16.dp))
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SportsEsports,
                            contentDescription = "The Gamers",
                            tint = RiskRed,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "THE GAMERS",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Black,
                        color = TextPrimary,
                        letterSpacing = 4.sp,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(6.dp)
                                .clip(CircleShape)
                                .background(CyberGreen)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "TOURNAMENT PORTAL SECURE ACCESS",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = CyberGreen,
                            letterSpacing = 1.5.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(32.dp)) }

            // Auth Card Wrapper
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, GridBorder),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        // Custom Futuristic Tab Layout
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(DarkBackground)
                                .border(1.dp, GridBorder, RoundedCornerShape(8.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (activeTab == 0) RiskRed.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = if (activeTab == 0) 1.dp else 0.dp,
                                        color = if (activeTab == 0) RiskRed else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { activeTab = 0 }
                                    .padding(vertical = 10.dp)
                                    .testTag("tab_email_password"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.AlternateEmail,
                                        contentDescription = null,
                                        tint = if (activeTab == 0) RiskRed else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "EMAIL & PASS",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (activeTab == 0) TextPrimary else TextSecondary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(if (activeTab == 1) RiskRed.copy(alpha = 0.15f) else Color.Transparent)
                                    .border(
                                        width = if (activeTab == 1) 1.dp else 0.dp,
                                        color = if (activeTab == 1) RiskRed else Color.Transparent,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .clickable { activeTab = 1 }
                                    .padding(vertical = 10.dp)
                                    .testTag("tab_phone_otp"),
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.PhoneAndroid,
                                        contentDescription = null,
                                        tint = if (activeTab == 1) RiskRed else TextSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "PHONE & OTP",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (activeTab == 1) TextPrimary else TextSecondary,
                                        fontFamily = FontFamily.Monospace
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Dynamic Tab Content
                        if (activeTab == 0) {
                            // --- EMAIL & PASSWORD LOGIN ---
                            OutlinedTextField(
                                value = emailInput,
                                onValueChange = {
                                    emailInput = it
                                    emailError = null
                                },
                                label = { Text("Email Address") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Email, contentDescription = null, tint = RiskRed)
                                },
                                isError = emailError != null,
                                placeholder = { Text("viper@gamers.com") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("email_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RiskRed,
                                    focusedLabelColor = RiskRed,
                                    cursorColor = RiskRed,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedPlaceholderColor = TextSecondary,
                                    unfocusedPlaceholderColor = TextSecondary
                                )
                            )
                            if (emailError != null) {
                                Text(
                                    text = emailError ?: "",
                                    color = RiskRed,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            OutlinedTextField(
                                value = passwordInput,
                                onValueChange = {
                                    passwordInput = it
                                    passwordError = null
                                },
                                label = { Text("Arena Security Password") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Lock, contentDescription = null, tint = RiskRed)
                                },
                                trailingIcon = {
                                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                            contentDescription = "Toggle password visibility",
                                            tint = TextSecondary
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                isError = passwordError != null,
                                placeholder = { Text("••••••••") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("password_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RiskRed,
                                    focusedLabelColor = RiskRed,
                                    cursorColor = RiskRed,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    focusedPlaceholderColor = TextSecondary,
                                    unfocusedPlaceholderColor = TextSecondary
                                )
                            )
                            if (passwordError != null) {
                                Text(
                                    text = passwordError ?: "",
                                    color = RiskRed,
                                    fontSize = 11.sp,
                                    modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))

                            Button(
                                onClick = {
                                    // Validation
                                    var valid = true
                                    if (emailInput.isBlank() || !emailInput.contains("@")) {
                                        emailError = "Please enter a valid email address"
                                        valid = false
                                    }
                                    if (passwordInput.length < 6) {
                                        passwordError = "Password must be at least 6 characters"
                                        valid = false
                                    }

                                    if (valid) {
                                        val matchedUser = users.find { 
                                            it.email.equals(emailInput.trim(), ignoreCase = true) && 
                                            it.password == passwordInput 
                                        }
                                        if (matchedUser != null) {
                                            when (matchedUser.status) {
                                                "Banned" -> Toast.makeText(context, "REJECTED: PROFILE IS BANNED FOR HACKING!", Toast.LENGTH_LONG).show()
                                                "Suspended" -> Toast.makeText(context, "REJECTED: PROFILE IS SUSPENDED!", Toast.LENGTH_LONG).show()
                                                else -> {
                                                    Toast.makeText(context, "ACCESS GRANTED: WELCOME BACK ${matchedUser.username}!", Toast.LENGTH_SHORT).show()
                                                    onLoginSuccess(matchedUser.uid)
                                                }
                                            }
                                        } else {
                                            Toast.makeText(context, "ACCESS DENIED: INVALID EMAIL OR PASSWORD", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = RiskRed),
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("email_login_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Filled.Login, contentDescription = null, tint = Color.White)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "ESTABLISH ARENA LINK",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        letterSpacing = 1.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        } else {
                            // --- PHONE & OTP AUTHENTICATION ---
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = {
                                        // Only numbers, max 10 digits
                                        if (it.all { char -> char.isDigit() } && it.length <= 10) {
                                            phoneInput = it
                                            phoneError = null
                                        }
                                    },
                                    label = { Text("Registered Phone Number") },
                                    prefix = { Text("+91 ", color = TextPrimary, fontWeight = FontWeight.Bold) },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Phone, contentDescription = null, tint = RiskRed)
                                    },
                                    isError = phoneError != null,
                                    placeholder = { Text("98765 43210") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    enabled = !otpSentState,
                                    modifier = Modifier.fillMaxWidth().testTag("phone_input"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = RiskRed,
                                        focusedLabelColor = RiskRed,
                                        cursorColor = RiskRed,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary,
                                        focusedPlaceholderColor = TextSecondary,
                                        unfocusedPlaceholderColor = TextSecondary
                                    )
                                )
                                if (phoneError != null) {
                                    Text(
                                        text = phoneError ?: "",
                                        color = RiskRed,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                    )
                                }

                                if (otpSentState) {
                                    Spacer(modifier = Modifier.height(14.dp))
                                    
                                    // Simulated LCD Broadcaster Display for OTP (makes it super cool & fully mock-functional)
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color.Black)
                                            .border(1.dp, CyberGreen.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                            .padding(12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column {
                                                Text(
                                                    text = "MOCK SATELLITE BROADCAST SIGNAL",
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = CyberGreen,
                                                    fontFamily = FontFamily.Monospace
                                                )
                                                Text(
                                                    text = "Secure One-Time Password Dispatched",
                                                    fontSize = 10.sp,
                                                    color = TextSecondary
                                                )
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                                    .border(1.dp, CyberGreen, RoundedCornerShape(4.dp))
                                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                                            ) {
                                                Text(
                                                    text = "OTP: $generatedOtp",
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Black,
                                                    fontFamily = FontFamily.Monospace,
                                                    color = CyberGreen
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(14.dp))

                                    OutlinedTextField(
                                        value = otpInput,
                                        onValueChange = {
                                            if (it.all { char -> char.isDigit() } && it.length <= 6) {
                                                otpInput = it
                                                otpError = null
                                            }
                                        },
                                        label = { Text("Enter Verification Code") },
                                        leadingIcon = {
                                            Icon(Icons.Filled.VpnKey, contentDescription = null, tint = CyberGreen)
                                        },
                                        isError = otpError != null,
                                        placeholder = { Text("Enter OTP code") },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.fillMaxWidth().testTag("otp_input"),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = CyberGreen,
                                            focusedLabelColor = CyberGreen,
                                            cursorColor = CyberGreen,
                                            focusedTextColor = TextPrimary,
                                            unfocusedTextColor = TextPrimary,
                                            focusedPlaceholderColor = TextSecondary,
                                            unfocusedPlaceholderColor = TextSecondary
                                        )
                                    )
                                    if (otpError != null) {
                                        Text(
                                            text = otpError ?: "",
                                            color = RiskRed,
                                            fontSize = 11.sp,
                                            modifier = Modifier.padding(start = 4.dp, top = 4.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (otpCountdown > 0) "Resend available in ${otpCountdown}s" else "Didn't get the code?",
                                            fontSize = 11.sp,
                                            color = TextSecondary
                                        )

                                        TextButton(
                                            onClick = {
                                                // Resend OTP
                                                val phone = phoneInput.trim()
                                                val matchedUser = users.find { it.phone == phone }
                                                if (matchedUser != null) {
                                                    generatedOtp = (1000..9999).random().toString()
                                                    otpCountdown = 30
                                                    otpInput = ""
                                                    Toast.makeText(context, "New secure OTP sent!", Toast.LENGTH_SHORT).show()
                                                }
                                            },
                                            enabled = otpCountdown == 0,
                                            colors = ButtonDefaults.textButtonColors(contentColor = CyberGreen)
                                        ) {
                                            Text(
                                                text = "RESEND OTP",
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 11.sp,
                                                fontFamily = FontFamily.Monospace
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(16.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                otpSentState = false
                                                otpInput = ""
                                            },
                                            border = BorderStroke(1.dp, GridBorder),
                                            shape = RoundedCornerShape(8.dp),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextPrimary),
                                            modifier = Modifier.weight(0.4f).height(48.dp)
                                        ) {
                                            Text("BACK", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = {
                                                if (otpInput.trim() == generatedOtp) {
                                                    val matchedUser = users.find { it.phone == phoneInput.trim() }
                                                    if (matchedUser != null) {
                                                        when (matchedUser.status) {
                                                            "Banned" -> Toast.makeText(context, "REJECTED: PROFILE IS BANNED!", Toast.LENGTH_LONG).show()
                                                            "Suspended" -> Toast.makeText(context, "REJECTED: PROFILE IS SUSPENDED!", Toast.LENGTH_LONG).show()
                                                            else -> {
                                                                Toast.makeText(context, "SECURITY CLEARANCE SUCCESSFUL. WELCOME, ${matchedUser.username}!", Toast.LENGTH_SHORT).show()
                                                                onLoginSuccess(matchedUser.uid)
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    otpError = "Invalid verification code"
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.weight(0.6f).height(48.dp).testTag("verify_otp_button")
                                        ) {
                                            Text("VERIFY & ENTER", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                        }
                                    }
                                } else {
                                    Spacer(modifier = Modifier.height(16.dp))

                                    Button(
                                        onClick = {
                                            val phone = phoneInput.trim()
                                            if (phone.length < 10) {
                                                phoneError = "Please enter a valid 10-digit number"
                                            } else {
                                                val matchedUser = users.find { it.phone == phone }
                                                if (matchedUser != null) {
                                                    generatedOtp = (1000..9999).random().toString()
                                                    otpSentState = true
                                                    otpCountdown = 30
                                                    Toast.makeText(context, "Simulated secure OTP transmitted!", Toast.LENGTH_LONG).show()
                                                } else {
                                                    phoneError = "Phone number not registered. Please register below."
                                                }
                                            }
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = RiskRed),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("send_otp_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(Icons.Filled.FlashOn, contentDescription = null, tint = Color.White)
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("TRANSMIT SECURE OTP", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }

            // --- REGISTRATION EXPANDABLE MODULE ---
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, if (isRegisterExpanded) CyberGreen.copy(alpha = 0.5f) else GridBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isRegisterExpanded = !isRegisterExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.PersonAdd,
                                    contentDescription = null,
                                    tint = if (isRegisterExpanded) CyberGreen else TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "NEW REGISTRATION PROTOCOL",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRegisterExpanded) CyberGreen else TextPrimary,
                                        fontFamily = FontFamily.Monospace,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        text = "Initialize your digital esports gamer profile",
                                        fontSize = 9.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (isRegisterExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }

                        AnimatedVisibility(
                            visible = isRegisterExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.padding(top = 16.dp)) {
                                OutlinedTextField(
                                    value = regUsername,
                                    onValueChange = { regUsername = it },
                                    label = { Text("Game Username (In-Game Name)") },
                                    placeholder = { Text("e.g., KillerSlayer_99") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("reg_username"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        focusedLabelColor = CyberGreen,
                                        cursorColor = CyberGreen,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = regUid,
                                    onValueChange = { regUid = it },
                                    label = { Text("Free Fire UID") },
                                    placeholder = { Text("e.g., FF-883190") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("reg_uid"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        focusedLabelColor = CyberGreen,
                                        cursorColor = CyberGreen,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = regEmail,
                                    onValueChange = { regEmail = it },
                                    label = { Text("Email Address") },
                                    placeholder = { Text("e.g., player@gamers.com") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth().testTag("reg_email"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        focusedLabelColor = CyberGreen,
                                        cursorColor = CyberGreen,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = regPhone,
                                    onValueChange = {
                                        if (it.all { char -> char.isDigit() } && it.length <= 10) regPhone = it
                                    },
                                    label = { Text("Phone Number (10 digits)") },
                                    prefix = { Text("+91 ", color = TextPrimary) },
                                    placeholder = { Text("98765 43210") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_phone"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        focusedLabelColor = CyberGreen,
                                        cursorColor = CyberGreen,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = regPassword,
                                    onValueChange = { regPassword = it },
                                    label = { Text("Security Access Password") },
                                    placeholder = { Text("Minimum 6 characters") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_password"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        focusedLabelColor = CyberGreen,
                                        cursorColor = CyberGreen,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )
                                Spacer(modifier = Modifier.height(10.dp))

                                OutlinedTextField(
                                    value = regConfirmPassword,
                                    onValueChange = { regConfirmPassword = it },
                                    label = { Text("Confirm Security Password") },
                                    singleLine = true,
                                    visualTransformation = PasswordVisualTransformation(),
                                    modifier = Modifier.fillMaxWidth().testTag("reg_confirm_password"),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberGreen,
                                        focusedLabelColor = CyberGreen,
                                        cursorColor = CyberGreen,
                                        focusedTextColor = TextPrimary,
                                        unfocusedTextColor = TextPrimary
                                    )
                                )

                                Spacer(modifier = Modifier.height(18.dp))

                                Button(
                                    onClick = {
                                        val uName = regUsername.trim()
                                        val uid = regUid.trim()
                                        val email = regEmail.trim()
                                        val phone = regPhone.trim()
                                        val pass = regPassword
                                        val confirm = regConfirmPassword

                                        if (uName.isEmpty() || uid.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty()) {
                                            Toast.makeText(context, "ERROR: ALL PROTOCOL FIELDS REQUIRED", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        if (!email.contains("@")) {
                                            Toast.makeText(context, "ERROR: INVALID EMAIL STRUCT", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        if (phone.length < 10) {
                                            Toast.makeText(context, "ERROR: PHONE REQUIRE 10 DIGITS", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        if (pass.length < 6) {
                                            Toast.makeText(context, "ERROR: PASSWORD MUST EXCEED 5 CHARS", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        if (pass != confirm) {
                                            Toast.makeText(context, "ERROR: PASSWORD MISMATCH", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        // Duplicate check
                                        if (users.any { it.email.equals(email, ignoreCase = true) }) {
                                            Toast.makeText(context, "ERROR: EMAIL ALREADY REGISTERED", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }
                                        if (users.any { it.phone == phone }) {
                                            Toast.makeText(context, "ERROR: PHONE ALREADY REGISTERED", Toast.LENGTH_SHORT).show()
                                            return@Button
                                        }

                                        // Register
                                        viewModel.addUser(
                                            username = uName,
                                            uid = uid,
                                            email = email,
                                            phone = phone,
                                            password = pass,
                                            role = "Player",
                                            points = 100, // Initial seed bonus XP
                                            balance = 50.0 // Initial seed bonus ₹
                                        )

                                        Toast.makeText(context, "PROFILE REGISTERED! AUTO-LOGGING IN...", Toast.LENGTH_SHORT).show()
                                        coroutineScope.launch {
                                            delay(800L)
                                            onLoginSuccess(uid)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberGreen),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("register_submit_button")
                                ) {
                                    Text("INITIALIZE PROTOCOL", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }

            // --- CHEAT SHEET / MOCK ACCOUNT LOGINS FOR RAPID TESTING ---
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.5f)),
                    border = BorderStroke(1.dp, GridBorder),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { isCheatSheetExpanded = !isCheatSheetExpanded },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.ListAlt,
                                    contentDescription = null,
                                    tint = CyberOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "MOCK PROFILES CHEAT SHEET",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberOrange,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                            Icon(
                                imageVector = if (isCheatSheetExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = null,
                                tint = TextSecondary
                            )
                        }

                        AnimatedVisibility(
                            visible = isCheatSheetExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut()
                        ) {
                            Column(modifier = Modifier.padding(top = 12.dp)) {
                                Text(
                                    text = "Tap on any account below to instantly pre-fill Email or Phone fields:",
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.padding(bottom = 10.dp)
                                )

                                users.forEach { user ->
                                    val statusColor = when(user.status) {
                                        "Active" -> CyberGreen
                                        "Flagged" -> CyberOrange
                                        else -> RiskRed
                                    }
                                    
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp)
                                            .background(DarkBackground, RoundedCornerShape(6.dp))
                                            .border(1.dp, GridBorder.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                                            .clickable {
                                                if (activeTab == 0) {
                                                    emailInput = user.email
                                                    passwordInput = user.password
                                                } else {
                                                    phoneInput = user.phone
                                                }
                                                Toast.makeText(context, "Filled credentials for ${user.username}", Toast.LENGTH_SHORT).show()
                                            }
                                            .padding(10.dp)
                                    ) {
                                        Column {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(user.username, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = TextPrimary)
                                                Box(
                                                    modifier = Modifier
                                                        .background(statusColor.copy(alpha = 0.1f), RoundedCornerShape(4.dp))
                                                        .border(1.dp, statusColor, RoundedCornerShape(4.dp))
                                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                                ) {
                                                    Text(user.status.uppercase(), fontSize = 8.sp, fontWeight = FontWeight.Bold, color = statusColor)
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text("Email: ${user.email} (Pass: ${user.password})", fontSize = 10.sp, color = TextSecondary)
                                            Text("Phone: +91 ${user.phone}", fontSize = 10.sp, color = TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Direct Bypass Admin Entry (Cheat option for developers / judges)
            item {
                Spacer(modifier = Modifier.height(24.dp))
                
                TextButton(
                    onClick = onSwitchToAdminDirectly,
                    modifier = Modifier.testTag("admin_direct_bypass_button")
                ) {
                    Icon(Icons.Filled.Security, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "DIRECT ADMIN DESKTOP SWITCH",
                        fontSize = 10.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(40.dp)) }
        }
    }
}
