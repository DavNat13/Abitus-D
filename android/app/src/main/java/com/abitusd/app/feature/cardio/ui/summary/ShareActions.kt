package com.abitusd.app.feature.cardio.ui.summary

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.abitusd.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Quick actions under the preview. An action with [pkg] is shown only when that app is installed. */
internal enum class ShareAction(
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
    val pkg: String? = null,
) {
    Save(R.string.share_action_save, ShareIcons.Save),
    CopyImage(R.string.share_action_copy_image, ShareIcons.Copy),
    CopyLink(R.string.share_action_copy_link, ShareIcons.Link),
    Instagram(R.string.share_action_instagram, ShareIcons.Share, ShareActions.INSTAGRAM),
    WhatsApp(R.string.share_action_whatsapp, ShareIcons.Share, ShareActions.WHATSAPP),
    More(R.string.share_action_more, ShareIcons.More),
}

/** Runs a quick action on the card exported at full size; nothing leaves the phone except what the athlete sends. */
internal object ShareActions {
    const val INSTAGRAM = "com.instagram.android"
    const val WHATSAPP = "com.whatsapp"
    private const val LINK_PREFIX = "abitusd://activity/"
    private const val EXPORT_SCALE = 2f

    /** Deep link to the activity; opens it only where the app is installed. */
    fun link(id: String): String = LINK_PREFIX + id

    fun installed(
        context: Context,
        pkg: String,
    ): Boolean = context.packageManager.getLaunchIntentForPackage(pkg) != null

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
    ): Int? {
        val zone = ShareLayoutPlan.mapZone(layout, format, card.place.isNotBlank())
        val export = background.map?.let { captureBasemap(context, card.route, format, it.url, EXPORT_SCALE, zone) }
        val bitmap =
            withContext(Dispatchers.Default) {
                ShareImage.render(card, format, colors, export, EXPORT_SCALE, layout)
            }
        return withContext(Dispatchers.IO) { run(context, action, bitmap, card.id, chooser) }
    }

    private fun run(
        context: Context,
        action: ShareAction,
        bitmap: Bitmap,
        id: String,
        chooser: String,
    ): Int? =
        when (action) {
            ShareAction.Save ->
                if (ShareSave.toGallery(context, bitmap) != null) R.string.share_saved else R.string.share_save_failed

            ShareAction.CopyImage -> {
                val uri = ShareImage.cacheUri(context, bitmap, "abitus-${System.currentTimeMillis()}.png")
                copy(context, ClipData.newUri(context.contentResolver, "Abitus-D", uri))
                R.string.share_copied_image
            }

            ShareAction.CopyLink -> {
                copy(context, ClipData.newPlainText("Abitus-D", link(id)))
                R.string.share_copied_link
            }

            ShareAction.Instagram, ShareAction.WhatsApp -> sendTo(context, action.pkg, bitmap, chooser)

            ShareAction.More -> {
                ShareImage.share(context, bitmap, chooser)
                null
            }
        }

    private fun sendTo(
        context: Context,
        pkg: String?,
        bitmap: Bitmap,
        chooser: String,
    ): Int? =
        try {
            ShareImage.share(context, bitmap, chooser, pkg)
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
