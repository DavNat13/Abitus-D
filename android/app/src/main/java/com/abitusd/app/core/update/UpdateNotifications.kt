package com.abitusd.app.core.update

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import com.abitusd.app.BuildConfig
import com.abitusd.app.R
import com.abitusd.app.core.timer.canNotify
import com.abitusd.app.core.timer.notifyIfAllowed

/** One notification per published version; it opens the release page. */
object UpdateNotifications {
    private const val CHANNEL = "app_update"
    private const val ID = 4301
    private const val PREFS = "abitusd_update"
    private const val NOTIFIED = "notified_version"

    fun createChannel(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.update_channel),
                NotificationManager.IMPORTANCE_DEFAULT,
            ),
        )
    }

    fun showOnce(
        context: Context,
        update: AvailableUpdate,
    ) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!canNotify(context) || prefs.getString(NOTIFIED, null) == update.version) return
        val open =
            PendingIntent.getActivity(
                context,
                ID,
                Intent(Intent.ACTION_VIEW, Uri.parse(downloadPage(update))),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val text = context.getString(R.string.update_note)
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_sync)
                .setColor(context.getColor(R.color.ic_launcher_background))
                .setContentTitle(context.getString(R.string.update_title, update.version))
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(open)
                .build()
        notifyIfAllowed(context, ID, notification)
        prefs.edit { putString(NOTIFIED, update.version) }
    }
}

/** The shared folder when this build has one, else the release page. */
internal fun downloadPage(update: AvailableUpdate): String = BuildConfig.DOWNLOAD_URL.ifBlank { update.url }
