package com.freelance.bellmanager

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import java.util.Calendar

class BellNotificationService : NotificationListenerService() {

    private var mediaPlayer: MediaPlayer? = null

    private val fiverrPkg = "com.fiverr.fiverr"
    private val upworkPkg = "com.upwork.android.apps.main"
    private val freelancerPkg = "com.freelancer.android.messenger"

    private val socialApps = setOf(
        "com.instagram.android",
        "com.facebook.katana",
        "com.facebook.orca",
        "com.zhiliaoapp.musically",
        "com.twitter.android",
        "com.snapchat.android"
    )

    override fun onCreate() {
        super.onCreate()
        startAsForegroundService()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        val pkg = sbn?.packageName ?: return
        val prefs = getSharedPreferences("BellRules", Context.MODE_PRIVATE)

        val isSleepTime = isWithinTimeWindow(
            startHour = prefs.getInt("sleep_start_hr", 23),
            endHour = prefs.getInt("sleep_end_hr", 7)
        )

        if (pkg in socialApps && isSleepTime) {
            cancelNotification(sbn.key)
            return
        }

        val muteUntil = prefs.getLong("mute_until_$pkg", 0L)
        if (System.currentTimeMillis() < muteUntil) {
            return
        }

        when (pkg) {
            fiverrPkg -> playBellSound(getSoundUri(prefs, "fiverr"), bypassDnd = true)
            upworkPkg -> playBellSound(getSoundUri(prefs, "upwork"), bypassDnd = true)
            freelancerPkg -> playBellSound(getSoundUri(prefs, "freelancer"), bypassDnd = true)
        }
    }

    private fun getSoundUri(prefs: android.content.SharedPreferences, appKey: String): Uri {
        val overrideUntil = prefs.getLong("${appKey}_override_until", 0L)
        val savedUriString = if (System.currentTimeMillis() < overrideUntil) {
            prefs.getString("${appKey}_temp_sound_uri", null)
        } else {
            prefs.getString("${appKey}_default_sound_uri", null)
        }

        return if (!savedUriString.isNullOrEmpty()) {
            Uri.parse(savedUriString)
        } else {
            RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        }
    }

    private fun playBellSound(soundUri: Uri, bypassDnd: Boolean) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(applicationContext, soundUri)
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(if (bypassDnd) AudioAttributes.USAGE_ALARM else AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                )
                prepare()
                start()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun isWithinTimeWindow(startHour: Int, endHour: Int): Boolean {
        val now = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (startHour > endHour) {
            now >= startHour || now < endHour
        } else {
            now in startHour until endHour
        }
    }

    private fun startAsForegroundService() {
        val channelId = "bell_engine_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "24/7 Freelance Bell Monitor",
                NotificationManager.IMPORTANCE_LOW
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        val notification: Notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Freelance Bell Guard Active")
            .setContentText("Monitoring Fiverr, Upwork & Freelancer 24/7")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .build()

        startForeground(101, notification)
    }
}
