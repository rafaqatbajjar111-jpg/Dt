package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.content.pm.ServiceInfo
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R
import com.example.data.DataRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import java.util.Locale

class BandwidthSellingService : Service() {

    private val serviceJob = Job()
    private val serviceScope = CoroutineScope(Dispatchers.Default + serviceJob)
    private lateinit var notificationManager: NotificationManager
    private val CHANNEL_ID = "bandwidth_selling_channel"
    private val NOTIFICATION_ID = 8821

    override fun onCreate() {
        super.onCreate()
        notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val repository = DataRepository.getInstance(applicationContext)

        // Show initial notification and put service in foreground
        val initialNotification = buildNotification("Initializing connection...", "Preparing secure data selling...", false)
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, initialNotification, ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(NOTIFICATION_ID, initialNotification)
        }

        // Observe repository stats reactively to update the notification live
        serviceScope.launch {
            combine(
                repository.isSessionActive,
                repository.sessionDataSoldMB,
                repository.sessionTimerSeconds,
                repository.todayEarnings,
                repository.livePingMs
            ) { args ->
                args
            }.collect { args ->
                val isActive = args[0] as Boolean
                val mbSold = args[1] as Double
                val timerSecs = args[2] as Int
                val earnings = args[3] as Double
                val ping = args[4] as Int

                if (isActive) {
                    if (ping <= 0) {
                        val notification = buildNotification(
                            "Waiting for Connection...",
                            "Offline. Please turn on Wi-Fi or Mobile Data to sell data.",
                            false
                        )
                        notificationManager.notify(NOTIFICATION_ID, notification)
                    } else {
                        val durationStr = formatTimer(timerSecs)
                        val title = "Active Selling: $mbSold MB ($ping ms)"
                        val content = "Earned: \u20B9${String.format(Locale.US, "%.2f", earnings)} | Time: $durationStr"
                        val notification = buildNotification(title, content, true)
                        notificationManager.notify(NOTIFICATION_ID, notification)
                    }
                } else {
                    val notification = buildNotification("Selling Paused", "Data selling paused. Tap resume to start selling.", false)
                    notificationManager.notify(NOTIFICATION_ID, notification)
                }
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        serviceJob.cancel()
        super.onDestroy()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Bandwidth Selling Status",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows live data sold, session timer, and dynamic earnings state."
                setShowBadge(false)
            }
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(title: String, content: String, isActive: Boolean): Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or (if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) PendingIntent.FLAG_IMMUTABLE else 0)
        )

        val builder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_upload) // System upload icon
            .setContentTitle(title)
            .setContentText(content)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setOngoing(true)
            .setOnlyAlertOnce(true)

        if (isActive) {
            builder.setColor(0xFF00FF00.toInt()) // Neon green accent color
        } else {
            builder.setColor(0xFF888888.toInt()) // Gray accent color
        }

        return builder.build()
    }

    private fun formatTimer(seconds: Int): String {
        val h = seconds / 3600
        val m = (seconds % 3600) / 60
        val s = seconds % 60
        return String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    }

}
