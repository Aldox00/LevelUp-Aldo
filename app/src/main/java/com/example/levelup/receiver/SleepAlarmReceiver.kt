package com.example.levelup.receiver

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.levelup.MainActivity
import com.example.levelup.data.AppDatabase
import com.example.levelup.data.Challenge
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import kotlin.math.sqrt

class SleepAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val missionName = intent.getStringExtra("mission_name") ?: "Misión de Sueño"
        
        val database = AppDatabase.getDatabase(context)
        val challengeDao = database.challengeDao()
        val userDao = database.userDao()

        CoroutineScope(Dispatchers.IO).launch {
            // Buscamos la misión por nombre (o lógica de ID si se implementó)
            val challenges = challengeDao.getAllChallenges().firstOrNull()
            val mission = challenges?.find { it.title == missionName && !it.isCompleted }
            
            mission?.let {
                // 1. ACTUALIZAR PROGRESO Y ESTADO (Llenar la barra visualmente)
                val updatedMission = it.copy(
                    isCompleted = true,
                    currentProgress = it.goalProgress 
                )
                challengeDao.updateChallenge(updatedMission)

                // 2. OTORGAR XP AL USUARIO
                val user = userDao.getUser().firstOrNull()
                user?.let { u ->
                    val newXp = u.xp + it.xpReward
                    val newLevel = (sqrt(newXp.toDouble()) / 10.0).toInt().coerceAtLeast(1)
                    var newCoins = u.coins
                    if (newLevel > u.level) {
                        newCoins += (newLevel - u.level) * 10
                    }
                    userDao.updateUser(u.copy(xp = newXp, level = newLevel, coins = newCoins))
                }
            }
        }

        // Lógica de Notificación y Sonido (Inalterada)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
        val channelId = "sleep_mission_alarm_channel_v3"

        audioManager.setStreamVolume(AudioManager.STREAM_ALARM, audioManager.getStreamMaxVolume(AudioManager.STREAM_ALARM), 0)

        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM).build()

            val channel = NotificationChannel(channelId, "Alarma Crítica de LevelUp!", NotificationManager.IMPORTANCE_HIGH).apply {
                setSound(alarmSound, audioAttributes)
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000, 500)
            }
            notificationManager.createNotificationChannel(channel)
        }

        val mainIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(context, 0, mainIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("¡DESPIERTA, HÉROE!")
            .setContentText("Tu misión '$missionName' se ha completado. ¡XP ganado!")
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setSound(alarmSound)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setAutoCancel(true)
            .setFullScreenIntent(pendingIntent, true)
            .build()

        notification.flags = notification.flags or Notification.FLAG_INSISTENT
        notificationManager.notify(1001, notification)
    }
}
