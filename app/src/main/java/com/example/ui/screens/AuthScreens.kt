package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DataRepository
import com.example.ui.theme.*

@Composable
fun LoginScreen(
    repository: DataRepository,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp)
    ) {
        // Subtle ambient radial glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonPurple.copy(alpha = 0.05f), Color.Transparent),
                        center = Offset(800f, 200f),
                        radius = 900f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // Mini glowing Logo
            Box(
                modifier = Modifier.size(90.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.size(80.dp)) {
                    val w = size.width
                    val h = size.height
                    val path = Path().apply {
                        moveTo(w * 0.2f, h * 0.1f)
                        lineTo(w * 0.6f, h * 0.1f)
                        cubicTo(w * 0.95f, h * 0.1f, w * 0.95f, h * 0.9f, w * 0.6f, h * 0.9f)
                        lineTo(w * 0.2f, h * 0.9f)
                        close()
                    }
                    drawPath(
                        path = path,
                        color = NeonGreen,
                        style = Stroke(width = 3.dp.toPx())
                    )
                    // arrow inside D
                    val arrow = Path().apply {
                        moveTo(w * 0.4f, h * 0.7f)
                        lineTo(w * 0.4f, h * 0.4f)
                        lineTo(w * 0.3f, h * 0.4f)
                        lineTo(w * 0.5f, h * 0.15f)
                        lineTo(w * 0.7f, h * 0.4f)
                        lineTo(w * 0.6f, h * 0.4f)
                        lineTo(w * 0.6f, h * 0.7f)
                        close()
                    }
                    drawPath(path = arrow, color = NeonGreen)
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Large Title
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) {
                        append("Data")
                    }
                    withStyle(style = SpanStyle(color = NeonGreen, fontWeight = FontWeight.Black)) {
                        append("Sell")
                    }
                },
                fontSize = 32.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )

            Text(
                text = "SECURE FINTECH GATEWAY",
                color = TextGray,
                fontSize = 11.sp,
                letterSpacing = 2.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(top = 4.dp, bottom = 32.dp)
            )

            // Input fields
            CyberTextField(
                value = email,
                onValueChange = { email = it },
                label = "EMAIL ID",
                placeholder = "enter your registered email",
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = NeonGreen
                    )
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            CyberTextField(
                value = password,
                onValueChange = { password = it },
                label = "SECURE PASSWORD",
                placeholder = "••••••••",
                isPassword = true,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = NeonGreen
                    )
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Forgot Password Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    text = "Forgot Password?",
                    color = NeonGreen,
                    fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable {
                        Toast.makeText(context, "OTP Reset instructions sent to your email.", Toast.LENGTH_SHORT).show()
                    }
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Login Button
            CyberButton(
                text = "AUTHORIZE LOGIN",
                onClick = {
                    if (email.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Please configure both email and password.", Toast.LENGTH_SHORT).show()
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(context, "Please enter a valid email address.", Toast.LENGTH_SHORT).show()
                    } else {
                        // Extract name suggestion from email
                        val suggestedName = email.substringBefore("@").replaceFirstChar { it.uppercase() }
                        repository.login(email, suggestedName)
                        Toast.makeText(context, "Access Granted. Welcome back, $suggestedName!", Toast.LENGTH_SHORT).show()
                        onLoginSuccess()
                    }
                }
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Footer link
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToRegister() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = TextGray)) {
                            append("Don't have an account? ")
                        }
                        withStyle(style = SpanStyle(color = NeonGreen, fontWeight = FontWeight.Bold)) {
                            append("REGISTER NOW")
                        }
                    },
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun RegisterScreen(
    repository: DataRepository,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var referralCode by remember { mutableStateOf("") }

    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(24.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonGreen.copy(alpha = 0.04f), Color.Transparent),
                        center = Offset(200f, 800f),
                        radius = 900f
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "CREATE ACCOUNT",
                color = TextWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Text(
                text = "REGISTER AS DATA MERCHANT",
                color = TextGray,
                fontSize = 11.sp,
                letterSpacing = 1.5.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(top = 4.dp, bottom = 24.dp)
            )

            // Name
            CyberTextField(
                value = name,
                onValueChange = { name = it },
                label = "FULL NAME",
                placeholder = "Ahsan Kumar",
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = NeonGreen)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Email
            CyberTextField(
                value = email,
                onValueChange = { email = it },
                label = "EMAIL ID",
                placeholder = "yourname@domain.com",
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Email, contentDescription = null, tint = NeonGreen)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Phone
            CyberTextField(
                value = phone,
                onValueChange = { phone = it },
                label = "MOBILE NUMBER (+91)",
                placeholder = "9876543210",
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Phone, contentDescription = null, tint = NeonGreen)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Password
            CyberTextField(
                value = password,
                onValueChange = { password = it },
                label = "CREATE PASSWORD",
                placeholder = "••••••••",
                isPassword = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = NeonGreen)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Confirm Password
            CyberTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it },
                label = "CONFIRM PASSWORD",
                placeholder = "••••••••",
                isPassword = true,
                leadingIcon = {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = NeonPurple)
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            // Referral Code
            CyberTextField(
                value = referralCode,
                onValueChange = { referralCode = it },
                label = "REFERRAL CODE (OPTIONAL)",
                placeholder = "DS-XXXXXX",
                leadingIcon = {
                    Icon(imageVector = Icons.Default.CardGiftcard, contentDescription = null, tint = NeonPurple)
                },
                focusedBorderColor = NeonPurple
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Register Button
            CyberButton(
                text = "INITIALIZE REGISTRATION",
                onClick = {
                    if (name.isBlank() || email.isBlank() || phone.isBlank() || password.isBlank()) {
                        Toast.makeText(context, "Please complete all mandatory fields.", Toast.LENGTH_SHORT).show()
                    } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                        Toast.makeText(context, "Please provide a valid email ID.", Toast.LENGTH_SHORT).show()
                    } else if (phone.length < 10) {
                        Toast.makeText(context, "Please enter a valid 10-digit Indian phone number.", Toast.LENGTH_SHORT).show()
                    } else if (password != confirmPassword) {
                        Toast.makeText(context, "Passwords do not match.", Toast.LENGTH_SHORT).show()
                    } else {
                        repository.register(name, email, phone)
                        Toast.makeText(context, "Registration Successful. Welcome to DataSell!", Toast.LENGTH_SHORT).show()
                        onRegisterSuccess()
                    }
                }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Footer link
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onNavigateToLogin() },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(style = SpanStyle(color = TextGray)) {
                            append("Already have an account? ")
                        }
                        withStyle(style = SpanStyle(color = NeonGreen, fontWeight = FontWeight.Bold)) {
                            append("LOGIN")
                        }
                    },
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Monospace,
                    textAlign = TextAlign.Center
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
