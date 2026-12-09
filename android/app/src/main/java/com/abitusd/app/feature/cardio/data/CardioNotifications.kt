package com.abitusd.app.feature.cardio.data

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.abitusd.app.MainActivity
import com.abitusd.app.R
import com.abitusd.app.core.i18n.DistanceUnit
import com.abitusd.app.core.timer.notifyIfAllowed
import com.abitusd.app.feature.cardio.domain.CardioActivity
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels

/** Persistent notification of the GPS activity: distance, pace and the system chronometer. */
object CardioNotifications {
    private const val CHANNEL = "cardio_live"
    const val ID = 7401

    fun createChannel(context: Context) {
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(
                CHANNEL,
                context.getString(R.string.cardio_channel),
                NotificationManager.IMPORTANCE_LOW,
            ),
        )
    }

    fun show(
        context: Context,
        live: CardioLive,
        unit: DistanceUnit,
    ) = notifyIfAllowed(context, ID, build(context, live, unit))

    fun build(
        context: Context,
        live: CardioLive?,
        unit: DistanceUnit,
    ): Notification {
        createChannel(context)
        val builder =
            NotificationCompat
                .Builder(context, CHANNEL)
                .setSmallIcon(R.drawable.ic_timer)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setCategory(NotificationCompat.CATEGORY_WORKOUT)
                .setContentIntent(open(context))
        if (live == null) return builder.setContentTitle(context.getString(R.string.cardio_gps_waiting)).build()
        val a = live.active
        val text =
            context.getString(
                R.string.cardio_notification_text,
                CardioFormat.distance(live.stats.distanceM, unit),
                context.getString(CardioLabels.unit(unit)),
                CardioFormat.pace(live.stats.paceSPerKm, unit),
                context.getString(CardioLabels.paceUnit(unit)),
            )
        builder
            .setContentTitle(
                context.getString(CardioLabels.name(CardioActivity.of(a.activity))),
            ).setContentText(text)
        if (a.pausedSinceMs == null) {
            builder.setUsesChronometer(true).setWhen(a.startedAtMs + a.pausedMs)
        } else {
            builder.setSubText(context.getString(R.string.cardio_paused))
        }
        return builder.build()
    }

    private fun open(context: Context): PendingIntent =
        PendingIntent.getActivity(
            context,
            ID,
            // The action opens the live screen directly (AppShortcuts), from any tab or screen.
            Intent(context, MainActivity::class.java)
                .setAction(com.abitusd.app.core.navigation.AppShortcuts.ACTION_CARDIO_LIVE)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
}
