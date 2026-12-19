package com.wenodh.wenova

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import com.wenodh.wenova.data.LauncherPreferences
import com.wenodh.wenova.data.LocalReminder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

internal fun shouldScheduleReminder(
    completed: Boolean,
    dueAtMillis: Long,
    nowMillis: Long
): Boolean = !completed && dueAtMillis > nowMillis

object ReminderNotifications {
    private const val CHANNEL_ID = "wenova_reminders"

    fun schedule(context: Context, reminder: LocalReminder) {
        if (!shouldScheduleReminder(reminder.completed, reminder.dueAtMillis, System.currentTimeMillis())) return
        runCatching {
            context.getSystemService(AlarmManager::class.java).setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                reminder.dueAtMillis,
                pendingIntent(context, reminder)
            )
        }
    }

    fun cancel(context: Context, reminderId: String) {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra("reminder_id", reminderId)
        val pending = PendingIntent.getBroadcast(
            context, reminderId.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java).cancel(pending)
        context.getSystemService(NotificationManager::class.java).cancel(reminderId.hashCode())
    }

    private fun pendingIntent(context: Context, reminder: LocalReminder): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java)
            .putExtra("reminder_id", reminder.id)
            .putExtra("title", reminder.title)
        return PendingIntent.getBroadcast(
            context, reminder.id.hashCode(), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun show(context: Context, title: String, notificationId: Int) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        val manager = context.getSystemService(NotificationManager::class.java)
        if (!manager.areNotificationsEnabled()) return
        manager.createNotificationChannel(
            NotificationChannel(CHANNEL_ID, "Reminders", NotificationManager.IMPORTANCE_DEFAULT)
        )
        val openApp = context.packageManager.getLaunchIntentForPackage(context.packageName)
        val contentIntent = openApp?.let {
            PendingIntent.getActivity(
                context, 0, it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }
        val notification = Notification.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("WENOVA reminder")
            .setContentText(title)
            .setAutoCancel(true)
            .apply { if (contentIntent != null) setContentIntent(contentIntent) }
            .build()
        runCatching { manager.notify(notificationId, notification) }
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra("title") ?: return
        val reminderId = intent.getStringExtra("reminder_id") ?: return
        ReminderNotifications.show(context, title, reminderId.hashCode())
    }
}

/** Android removes scheduled alarms at reboot; restore future reminders from local DataStore. */
class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                LauncherPreferences(context.applicationContext).reminders.first()
                    .filterNot(LocalReminder::completed)
                    .filter { it.dueAtMillis > System.currentTimeMillis() }
                    .forEach { ReminderNotifications.schedule(context.applicationContext, it) }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
