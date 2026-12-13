package com.abitusd.app.feature.cardio.ui.summary

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abitusd.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Actions of the share carousel; [App] sends to one of the [ShareTargets], which brings its own name and icon. */
internal enum class ShareAction(
    @StringRes val label: Int = 0,
    @DrawableRes val icon: Int = 0,
) {
    Save(R.string.share_action_save, ShareIcons.Save),
    CopyImage(R.string.share_action_copy_image, ShareIcons.Copy),
    App,
    More(R.string.share_action_more, ShareIcons.More),
}

/** Runs a quick action on the card exported at full size; nothing leaves the phone except what the athlete sends. */
internal object ShareActions {
    private const val EXPORT_SCALE = 2f

    /** Exports the card, runs [action] and returns the text to show, if any. */
    suspend fun perform(
        context: Context,
        action: ShareAction,
        card: ShareCard,
        format: ShareFormat,
        background: ShareBackground,
        layout: ShareLayout,
        colors: ShareColors,
        chooser: String,
        target: ComponentName? = null,
    ): Int? {
        val zone = ShareLayoutPlan.mapZone(layout, format, card.place.isNotBlank())
        val export = background.map?.let { captureBasemap(context, card.route, format, it.url, EXPORT_SCALE, zone) }
        val bitmap =
            withContext(Dispatchers.Default) {
                ShareImage.render(card, format, colors, export, EXPORT_SCALE, layout)
            }
        return withContext(Dispatchers.IO) { run(context, action, bitmap, chooser, target) }
    }

    private fun run(
        context: Context,
        action: ShareAction,
        bitmap: Bitmap,
        chooser: String,
        target: ComponentName?,
    ): Int? =
        when (action) {
            ShareAction.Save -> {
                if (ShareSave.toGallery(context, bitmap) != null) R.string.share_saved else R.string.share_save_failed
            }

            ShareAction.CopyImage -> {
                val uri = ShareImage.cacheUri(context, bitmap, "abitus-${System.currentTimeMillis()}.png")
                copy(context, ClipData.newUri(context.contentResolver, "Abitus-D", uri))
                R.string.share_copied_image
            }

            ShareAction.App -> {
                sendTo(context, target, bitmap, chooser)
            }

            ShareAction.More -> {
                ShareImage.share(context, bitmap, chooser)
                null
            }
        }

    private fun sendTo(
        context: Context,
        target: ComponentName?,
        bitmap: Bitmap,
        chooser: String,
    ): Int? =
        try {
            ShareImage.share(context, bitmap, chooser, target)
            null
        } catch (_: ActivityNotFoundException) {
            R.string.share_app_missing
        }

    private fun copy(
        context: Context,
        clip: ClipData,
    ) {
        context.getSystemService(ClipboardManager::class.java).setPrimaryClip(clip)
    }
}
