package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onLoadingComplete: () -> Unit
) {
    var progress by remember { mutableStateOf(0f) }

    // Animate progress smoothly from 0% to 100% in 3.5 seconds
    LaunchedEffect(Unit) {
        val steps = 100
        val delayInterval = 35L // Total ~3.5 seconds
        for (i in 0..steps) {
            progress = i / 100f
            delay(delayInterval)
        }
        onLoadingComplete()
    }

    val infiniteTransition = rememberInfiniteTransition(label = "floating")
    
    // Float animations for floating circles
    val float1 by infiniteTransition.animateFloat(
        initialValue = -8f, targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(2000, easing = EaseInOutSine), RepeatMode.Reverse), label = "f1"
    )
    val float2 by infiniteTransition.animateFloat(
        initialValue = 6f, targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(1800, easing = EaseInOutSine), RepeatMode.Reverse), label = "f2"
    )
    val rotateLogo by infiniteTransition.animateFloat(
        initialValue = -3f, targetValue = 3f,
        animationSpec = infiniteRepeatable(tween(2500, easing = EaseInOutSine), RepeatMode.Reverse), label = "r1"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        // Decorative grid or ambient background glow
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.radialGradient(
                        colors = listOf(NeonGreen.copy(alpha = 0.08f), Color.Transparent),
                        center = Offset(250f, 400f),
                        radius = 800f
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Logo Container with floating surrounding elements
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // Outer rotating cybernetic ring
                Box(
                    modifier = Modifier
                        .size(190.dp)
                        .rotate(rotateLogo),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawArc(
                            brush = Brush.sweepGradient(listOf(NeonGreen, NeonPurple, NeonGreen)),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = 1.5.dp.toPx())
                        )
                    }
                }

                // Core logo - Genuine brand logo image (PNG format, remains stable & perfectly legible)
                Image(
                    painter = painterResource(id = R.drawable.app_logo),
                    contentDescription = "Data Sell Logo",
                    modifier = Modifier
                        .size(140.dp)
                        .clip(CircleShape)
                )

                // Floating Icons surrounding the logo (placed on the stable container)
                // Top-Left: WiFi Icon
                FloatingCircleIcon(
                    icon = Icons.Default.Wifi,
                    backgroundColor = CyberDarkCard,
                    borderColor = NeonGreen,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 10.dp, y = (float1 + 10).dp)
                )

                // Top-Right: Cellular Icon
                FloatingCircleIcon(
                    icon = Icons.Default.SignalCellularAlt,
                    backgroundColor = CyberDarkCard,
                    borderColor = NeonGreen,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-10).dp, y = (float2 + 15).dp)
                )

                // Mid-Left: Cloud Upload Icon
                FloatingCircleIcon(
                    icon = Icons.Default.CloudUpload,
                    backgroundColor = CyberDarkCard,
                    borderColor = NeonGreen,
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .offset(x = (-25).dp, y = float2.dp)
                )

                // Mid-Right: Rupee currency symbol
                FloatingCircleIcon(
                    icon = Icons.Default.CurrencyRupee,
                    backgroundColor = CyberDarkCard,
                    borderColor = NeonGreen,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .offset(x = 25.dp, y = float1.dp)
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // App Name with white and neon green split typography
            Text(
                text = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = TextWhite, fontWeight = FontWeight.Bold)) {
                        append("Data")
                    }
                    withStyle(style = SpanStyle(color = NeonGreen, fontWeight = FontWeight.Black)) {
                        append("Sell")
                    }
                },
                fontSize = 42.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Spaced uppercase subtitle
            Text(
                text = "SELL DATA • EARN MONEY",
                color = TextGray,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                fontFamily = FontFamily.Monospace,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Loading label
            Text(
                text = "Loading...",
                color = TextGray,
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            // Neon green progress bar
            Box(
                modifier = Modifier
                    .width(260.dp)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(BorderGray)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                        .background(
                            Brush.horizontalGradient(
                                listOf(NeonGreen, NeonPurple)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Percentage counter
            Text(
                text = "${(progress * 100).toInt()}%",
                color = NeonGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        // Developed by trademark at bottom
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Developed By Prime Khatab",
                color = TextWhite,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 0.5.sp
            )
            Text(
                text = "Innovate • Build • Inspire",
                color = TextGray,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}

@Composable
fun FloatingCircleIcon(
    icon: ImageVector,
    backgroundColor: Color,
    borderColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(46.dp)
            .clip(CircleShape)
            .background(backgroundColor)
            .border(1.dp, borderColor.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = NeonGreen,
            modifier = Modifier.size(20.dp)
        )
    }
}
