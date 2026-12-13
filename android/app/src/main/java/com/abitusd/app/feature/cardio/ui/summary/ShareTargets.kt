package com.abitusd.app.feature.cardio.ui.summary

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** One destination of the image: an activity of an installed app, with the name and icon that app declares. */
internal class ShareTarget(
    val component: ComponentName,
    val label: String,
    val icon: ImageBitmap,
)

/** Every destination of the phone for a PNG, the social apps first (Instagram lists stories and messages apart). */
internal object ShareTargets {
    private const val ICON_PX = 192
    private val FIRST =
        listOf("com.instagram.android", "com.whatsapp", "com.facebook.katana", "com.facebook.orca")

    fun load(context: Context): List<ShareTarget> {
        val packages = context.packageManager
        val send = Intent(Intent.ACTION_SEND).setType("image/png")
        return packages
            .queryIntentActivities(send, 0)
            .filter { it.activityInfo.packageName != context.packageName && it.activityInfo.exported }
            .sortedBy { FIRST.indexOf(it.activityInfo.packageName).takeIf { i -> i >= 0 } ?: FIRST.size }
            .map {
                ShareTarget(
                    component = ComponentName(it.activityInfo.packageName, it.activityInfo.name),
                    label = it.loadLabel(packages).toString(),
                    icon = it.loadIcon(packages).toBitmap(ICON_PX, ICON_PX).asImageBitmap(),
                )
            }
    }
}
