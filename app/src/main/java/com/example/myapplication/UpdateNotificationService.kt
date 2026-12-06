package com.example.myapplication

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.Build
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class UpdateNotificationService : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val interval = prefs.getInt("UPDATE_NOTIFICATION_INTERVAL", 0)
        val storeInterval = prefs.getInt("APP_STORE_UPDATE_NOTIFICATION_INTERVAL", 0)

        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            if (interval > 0) UpdateCheckScheduler.scheduleUpdateCheck(context, interval)
            if (storeInterval > 0) UpdateCheckScheduler.scheduleStoreUpdateCheck(context, storeInterval)
            return
        }

        if (intent.action == "com.example.myapplication.CHECK_STORE_UPDATES") {
            if (storeInterval > 0) {
                UpdateCheckScheduler.scheduleStoreUpdateCheck(context, storeInterval)
                val pendingResult = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    try {
                        performStoreBackgroundCheck(context, prefs)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    } finally {
                        pendingResult.finish()
                    }
                }
            }
            return
        }

        if (interval > 0) {
            UpdateCheckScheduler.scheduleUpdateCheck(context, interval)
        } else {
            return
        }

        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                performBackgroundCheck(context, prefs)
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun performStoreBackgroundCheck(context: Context, prefs: SharedPreferences) {
        val languageSetting = prefs.getString("LANGUAGE_SETTING", "en") ?: "en"
        val releaseChannel = prefs.getString("RELEASE_CHANNEL_SETTING", "Newest") ?: "Newest"
        val isCurrentPre = releaseChannel == "Pre-Release" || releaseChannel == "Newest"
        
        try {
            val pm = context.packageManager
            val currentVersion = pm.getPackageInfo(context.packageName, 0).versionName ?: ""
            
            val rels = fetchGitHubReleases("DigitalTechLab", "Opi-Store", "")
            val targetObj = if (isCurrentPre) {
                rels.firstOrNull()
            } else {
                rels.firstOrNull { !it.isPreRelease } ?: rels.firstOrNull()
            }
            
            if (targetObj != null && isNewerVersion(currentVersion, targetObj.version)) {
                sendStoreUpdateNotification(context, targetObj.version, languageSetting)
            }
        } catch (e: Exception) {
        }
    }

    private suspend fun performBackgroundCheck(context: Context, prefs: SharedPreferences) {
        val pm = context.packageManager
        val mapping = prefs.getStringSet("INSTALLED_APPS_META", emptySet()) ?: emptySet()
        val githubToken = prefs.getString("GITHUB_TOKEN", "") ?: ""
        val codebergToken = prefs.getString("CODEBERG_TOKEN", "") ?: ""
        val releaseChannel = prefs.getString("RELEASE_CHANNEL_SETTING", "Newest") ?: "Newest"
        val languageSetting = prefs.getString("LANGUAGE_SETTING", "en") ?: "en"

        val updatedApps = mutableListOf<Pair<String, String>>()
        val validMapping = mutableSetOf<String>()

        mapping.forEach { entry ->
            val parts = entry.split("|")
            if (parts.size in 4..5) {
                val pkg = parts[0]
                val platform = parts[1]
                val owner = parts[2]
                val appName = parts[3]
                try {
                    val info = pm.getPackageInfo(pkg, 0)
                    validMapping.add(entry)
                    val currentVersion = info.versionName ?: ""
                    val appLabel = info.applicationInfo?.loadLabel(pm)?.toString() ?: appName

                    val rels = if (platform == "GitHub") fetchGitHubReleases(owner, appName, githubToken)
                               else if (platform == "Codeberg") fetchCodebergReleases(owner, appName, codebergToken)
                               else emptyList()

                    val latest = selectReleaseByChannel(rels, releaseChannel)
                    if (latest != null && isNewerVersion(currentVersion, latest.version)) {
                        updatedApps.add(Pair(pkg, appLabel))
                    }
                } catch (e: Exception) {
                    // App is uninstalled from device -> skip and prune from META
                }
            }
        }

        if (validMapping.size != mapping.size) {
            prefs.edit().putStringSet("INSTALLED_APPS_META", validMapping).apply()
        }

        if (updatedApps.isNotEmpty()) {
            sendUpdateNotification(context, updatedApps, languageSetting)
        }
    }

    private fun sendUpdateNotification(context: Context, updatedApps: List<Pair<String, String>>, lang: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "app_updates_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = t(context, "updates", lang)
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_APK_MANAGER_APPS", true)
            if (updatedApps.size == 1) {
                putExtra("TARGET_PACKAGE_NAME", updatedApps[0].first)
            } else {
                putExtra("TARGET_PACKAGE_NAME", "")
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1002,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title: String
        val text: String

        if (updatedApps.size == 1) {
            val appLabel = updatedApps[0].second
            val template = t(context, "notification_single_update", lang)
            title = String.format(template, appLabel)
            text = title
        } else {
            title = t(context, "notification_multiple_updates", lang)
            text = title
        }

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(text)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        notificationManager.notify(1001, builder.build())
    }

    private fun sendStoreUpdateNotification(context: Context, newVersion: String, lang: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "app_updates_channel"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channelName = t(context, "updates", lang)
            val channel = NotificationChannel(channelId, channelName, NotificationManager.IMPORTANCE_DEFAULT)
            notificationManager.createNotificationChannel(channel)
        }

        val contentIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("OPEN_APP_STORE_UPDATES", true)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            1003,
            contentIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = t(context, "notification_store_update", lang)

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText("Version $newVersion")
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        notificationManager.notify(1002, builder.build())
    }
}

object UpdateCheckScheduler {
    fun scheduleUpdateCheck(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, UpdateNotificationService::class.java).apply {
            action = "com.example.myapplication.CHECK_UPDATES"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (intervalMinutes <= 0) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val triggerAtMillis = System.currentTimeMillis() + intervalMinutes * 60 * 1000L
        val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, pendingIntent)
        try {
            alarmManager.setAlarmClock(clockInfo, pendingIntent)
        } catch (e: Exception) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun scheduleStoreUpdateCheck(context: Context, intervalMinutes: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, UpdateNotificationService::class.java).apply {
            action = "com.example.myapplication.CHECK_STORE_UPDATES"
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            1002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        if (intervalMinutes <= 0) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val triggerAtMillis = System.currentTimeMillis() + intervalMinutes * 60 * 1000L
        val clockInfo = AlarmManager.AlarmClockInfo(triggerAtMillis, pendingIntent)
        try {
            alarmManager.setAlarmClock(clockInfo, pendingIntent)
        } catch (e: Exception) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }
}
