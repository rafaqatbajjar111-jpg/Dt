package com.example.ui.screens

import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.PauseCircleFilled
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.service.BandwidthSellingService
import com.example.data.DataRepository
import com.example.ui.theme.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    repository: DataRepository
) {
    val context = LocalContext.current
    val scrollState = rememberScrollState()

    // Observe AppState flows
    val sessionMB by repository.sessionDataSoldMB.collectAsState()
    val timerSecs by repository.sessionTimerSeconds.collectAsState()
    val isSessionActive by repository.isSessionActive.collectAsState()
    val availableBalance by repository.availableBalance.collectAsState()
    val todayEarnings by repository.todayEarnings.collectAsState()
    val chartPoints by repository.chartPoints.collectAsState()
    val livePingMs by repository.livePingMs.collectAsState()
    val networkType by repository.networkType.collectAsState()

    // Request permission launcher
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            repository.toggleSessionActive()
            val serviceIntent = Intent(context, BandwidthSellingService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(serviceIntent)
            } else {
                context.startService(serviceIntent)
            }
            Toast.makeText(context, "Node connected! Background telemetry initialized.", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(context, "Notifications permission is required to sell in background!", Toast.LENGTH_LONG).show()
        }
    }

    fun handleStartSellingToggle() {
        if (isSessionActive) {
            // Stop selling
            repository.toggleSessionActive()
            context.stopService(Intent(context, BandwidthSellingService::class.java))
            Toast.makeText(context, "Data selling paused.", Toast.LENGTH_SHORT).show()
        } else {
            // Start selling
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val hasPermission = androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED

                if (hasPermission) {
                    repository.toggleSessionActive()
                    val serviceIntent = Intent(context, BandwidthSellingService::class.java)
                    context.startForegroundService(serviceIntent)
                    Toast.makeText(context, "Node connected! Background telemetry initialized.", Toast.LENGTH_SHORT).show()
                } else {
                    permissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                }
            } else {
                repository.toggleSessionActive()
                val serviceIntent = Intent(context, BandwidthSellingService::class.java)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(serviceIntent)
                } else {
                    context.startService(serviceIntent)
                }
                Toast.makeText(context, "Node connected! Background telemetry initialized.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun formatTimer(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CyberBlack)
    ) {
        // App header
        CenterAlignedTopAppBar(
            title = {
                Text(
                    "Dashboard",
                    color = TextWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace
                )
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = CyberBlack)
        )

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Session Card with gradient border (Top Card)
            CyberCardGradient(
                startColor = NeonGreen,
                endColor = NeonPurple,
                borderWidth = 1.5.dp
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left half
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "DATA SOLD",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = String.format(Locale.US, "%.2f MB", sessionMB),
                                color = NeonGreen,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.TrendingUp,
                                contentDescription = "Growth",
                                tint = NeonGreen,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(NeonGreen.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                "SPEED ACCELERATED • RATE: ₹0.50 / MB",
                                color = NeonGreen,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace,
                                letterSpacing = 0.5.sp
                            )
                        }
                    }

                    // Divider
                    Box(
                        modifier = Modifier
                            .height(50.dp)
                            .width(1.dp)
                            .background(BorderGray)
                    )

                    // Right half
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 16.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "TIMER",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Schedule,
                                contentDescription = "Clock",
                                tint = TextWhite,
                                modifier = Modifier
                                    .size(20.dp)
                                    .padding(end = 4.dp)
                            )
                            Text(
                                text = formatTimer(timerSecs),
                                color = TextWhite,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        val statusText = if (!isSessionActive) {
                            "Paused Session"
                        } else if (networkType == "None") {
                            "Offline (No Internet)"
                        } else if (livePingMs <= 0) {
                            "Connecting ($networkType)..."
                        } else {
                            "Selling ($networkType) • ${livePingMs}ms"
                        }

                        val statusColor = if (!isSessionActive) {
                            TextGray
                        } else if (networkType == "None" || livePingMs <= 0) {
                            Color.Red
                        } else {
                            NeonGreen
                        }

                        Text(
                            text = statusText,
                            color = statusColor,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = { handleStartSellingToggle() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSessionActive) Color.Red.copy(alpha = 0.85f) else NeonGreen,
                    contentColor = if (isSessionActive) TextWhite else CyberBlack
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .clip(RoundedCornerShape(8.dp))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isSessionActive) Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isSessionActive) "STOP SELLING DATA" else "START SELLING DATA",
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }

            // Two state widgets side-by-side: Today vs Accumulated
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Total Earnings Card
                CyberCard(
                    modifier = Modifier.weight(1f),
                    borderColor = NeonPurple
                ) {
                    Text(
                        text = "TOTAL EARNINGS",
                        color = TextGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format(Locale.US, "₹%.2f", availableBalance),
                        color = TextWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Available Balance",
                        color = NeonPurpleLight,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }

                // Today's Earnings Card
                CyberCard(
                    modifier = Modifier.weight(1f),
                    borderColor = NeonGreen
                ) {
                    Text(
                        text = "TODAY'S EARNINGS",
                        color = TextGray,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = String.format(Locale.US, "₹%.2f", todayEarnings),
                        color = TextWhite,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Live Earnings",
                        color = NeonGreen,
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Promotional banner with illustration
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(CyberDarkNavy, CyberDarkCard),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 600f)
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Text Column
                    Column(modifier = Modifier.weight(1.3f)) {
                        Text(
                            text = "Sell Your Data",
                            color = NeonGreen,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "Earn Money",
                            color = TextWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Your Data, Your Earnings",
                            color = TextGray,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Right Illustration: Cyber phone with WiFi signal and floating rupee coins drawn in Vector Canvas
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(85.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val w = size.width
                            val h = size.height

                            // Draw phone diagonal slant
                            val phonePath = Path().apply {
                                moveTo(w * 0.45f, h * 0.1f)
                                lineTo(w * 0.75f, h * 0.25f)
                                lineTo(w * 0.55f, h * 0.9f)
                                lineTo(w * 0.25f, h * 0.75f)
                                close()
                            }
                            drawPath(
                                path = phonePath,
                                color = BorderGray,
                                style = Stroke(width = 4f)
                            )
                            drawPath(
                                path = phonePath,
                                color = CyberDarkCard
                            )

                            // Inner phone screen
                            val innerScreen = Path().apply {
                                moveTo(w * 0.47f, h * 0.17f)
                                lineTo(w * 0.73f, h * 0.3f)
                                lineTo(w * 0.53f, h * 0.83f)
                                lineTo(w * 0.27f, h * 0.7f)
                                close()
                            }
                            drawPath(
                                path = innerScreen,
                                color = NeonGreen.copy(alpha = 0.2f)
                            )

                            // Signal vectors (Green WiFi)
                            drawCircle(
                                color = NeonGreen,
                                radius = 6f,
                                center = Offset(w * 0.5f, h * 0.5f)
                            )
                            drawArc(
                                color = NeonGreen,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(w * 0.42f, h * 0.4f),
                                size = Size(w * 0.16f, h * 0.15f),
                                style = Stroke(width = 3f)
                            )
                            drawArc(
                                color = NeonGreen,
                                startAngle = 180f,
                                sweepAngle = 180f,
                                useCenter = false,
                                topLeft = Offset(w * 0.36f, h * 0.32f),
                                size = Size(w * 0.28f, h * 0.26f),
                                style = Stroke(width = 3f)
                            )

                            // Floating currency representations (Green Rupee Coins)
                            drawCircle(
                                color = NeonGreen,
                                radius = 12f,
                                center = Offset(w * 0.15f, h * 0.35f)
                            )
                            drawCircle(
                                color = NeonPurple,
                                radius = 9f,
                                center = Offset(w * 0.85f, h * 0.3f)
                            )
                            drawCircle(
                                color = NeonGreen,
                                radius = 14f,
                                center = Offset(w * 0.8f, h * 0.75f)
                            )
                        }
                    }
                }
            }

            // Live Data Selling chart card
            CyberCard(
                borderColor = BorderGray,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Header of chart
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        NeonDot()
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Live Data Selling",
                            color = TextWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable {
                        handleStartSellingToggle()
                    }) {
                        Icon(
                            imageVector = Icons.Default.Wifi,
                            contentDescription = "Status",
                            tint = if (isSessionActive) NeonGreen else TextGray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isSessionActive) "Connected" else "Paused",
                            color = if (isSessionActive) NeonGreen else TextGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Line Chart Custom Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val w = size.width
                        val h = size.height

                        // Draw Grid Horizontal guidelines
                        val gridLineCount = 3
                        for (i in 0..gridLineCount) {
                            val yLine = h * (i.toFloat() / gridLineCount.toFloat())
                            drawLine(
                                color = BorderGray,
                                start = Offset(0f, yLine),
                                end = Offset(w, yLine),
                                strokeWidth = 1f
                            )
                        }

                        // Label axes markers (150 MB at top, 0 MB at bottom)
                        // Handled using simple lines and positions

                        // Build chart points path
                        if (chartPoints.isNotEmpty()) {
                            val minX = 0f
                            val maxX = 936f // 15 mins
                            val minY = 0f
                            val maxY = 150f

                            val pointPath = Path()
                            val fillPath = Path()

                            chartPoints.forEachIndexed { index, pair ->
                                val elapsedSecs = pair.first.toFloat()
                                val mbVal = pair.second.toFloat()

                                // Map coordinates
                                val cx = (elapsedSecs / maxX) * w
                                val cy = h - ((mbVal / maxY) * h)

                                if (index == 0) {
                                    pointPath.moveTo(cx, cy)
                                    fillPath.moveTo(cx, h)
                                    fillPath.lineTo(cx, cy)
                                } else {
                                    pointPath.lineTo(cx, cy)
                                    fillPath.lineTo(cx, cy)
                                }

                                if (index == chartPoints.size - 1) {
                                    fillPath.lineTo(cx, h)
                                    fillPath.close()

                                    // Draw glowing bubble at rightmost point
                                    drawCircle(
                                        color = NeonGreen,
                                        radius = 7.dp.toPx(),
                                        center = Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = NeonGreen.copy(alpha = 0.4f),
                                        radius = 12.dp.toPx(),
                                        center = Offset(cx, cy)
                                    )
                                }
                            }

                            // Draw translucent gradient fill below line
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(NeonGreen.copy(alpha = 0.25f), Color.Transparent)
                                )
                            )

                            // Draw core line
                            drawPath(
                                path = pointPath,
                                color = NeonGreen,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }
                    }

                    // Tooltip text at top-right
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = (-14).dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(NeonGreen)
                            .padding(vertical = 2.dp, horizontal = 6.dp)
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.2f MB", sessionMB),
                            color = CyberBlack,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    // Y-axis indicators overlays
                    Text("150 MB", color = TextGray, fontSize = 9.sp, modifier = Modifier.align(Alignment.TopStart))
                    Text("75 MB", color = TextGray, fontSize = 9.sp, modifier = Modifier.align(Alignment.CenterStart))
                    Text("0 MB", color = TextGray, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomStart))

                    // X-axis timestamps overlays
                    Text("00:00", color = TextGray, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomStart).offset(y = 14.dp))
                    Text("00:08", color = TextGray, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomCenter).offset(y = 14.dp))
                    Text("00:15", color = TextGray, fontSize = 9.sp, modifier = Modifier.align(Alignment.BottomEnd).offset(y = 14.dp))
                }

                Spacer(modifier = Modifier.height(28.dp))

                // 3 stat chips inside card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatChip(
                        label = String.format(Locale.US, "%.2f MB", sessionMB),
                        icon = Icons.Default.TrendingUp,
                        color = NeonPurple,
                        modifier = Modifier.weight(1f)
                    )
                    StatChip(
                        label = formatTimer(timerSecs).substring(3), // just mins and secs
                        icon = Icons.Default.Schedule,
                        color = NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                    StatChip(
                        label = String.format(Locale.US, "₹%.2f", todayEarnings),
                        icon = Icons.Default.CurrencyRupee,
                        color = NeonGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Refer & earn banner card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(NeonPurple, CyberDarkNavy)
                        )
                    )
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CyberDarkCard),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CardGiftcard,
                                contentDescription = null,
                                tint = NeonPurpleLight,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                "Refer & Earn",
                                color = TextWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                "Invite friends and earn more",
                                color = TextGray,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(CyberDarkCard)
                            .clickable {
                                Toast
                                    .makeText(
                                        context,
                                        "Referral code copied! Share with friends to earn ₹50 on sign up.",
                                        Toast.LENGTH_LONG
                                    )
                                    .show()
                            }
                            .padding(vertical = 8.dp, horizontal = 12.dp)
                    ) {
                        Text(
                            "Invite Now →",
                            color = NeonPurpleLight,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun StatChip(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(BorderGray)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            color = TextWhite,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}
