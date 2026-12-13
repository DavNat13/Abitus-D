package com.abitusd.app.core.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ActionRail
import com.abitusd.app.core.designsystem.component.RailAction
import com.abitusd.app.core.designsystem.component.SectionTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val WHATSAPP = "com.whatsapp"
private const val ICON_PX = 192

/**
 * Row of actions for a file of the app: save it where the athlete chooses, send it to WhatsApp (when installed)
 * or to any other app. [produce] creates the file only when an action is pressed and hands it to its callback.
 */
@Composable
fun FileShareRow(
    title: String,
    mime: String,
    busy: Boolean = false,
    produce: ((File) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var toSave by rememberSaveable { mutableStateOf<String?>(null) }
    var pressed by remember { mutableStateOf("") }
    val whatsapp = remember(context) { appIcon(context, WHATSAPP) }
    val save =
        rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument(mime)) { target ->
            val path = toSave
            if (target != null && path != null) {
                scope.launch {
                    val saved =
                        withContext(Dispatchers.IO) {
                            runCatching {
                                context.contentResolver.openOutputStream(target)?.use { out ->
                                    File(path).inputStream().use { it.copyTo(out) }
                                } != null
                            }.getOrDefault(false)
                        }
                    val message = if (saved) R.string.share_file_saved else R.string.share_file_save_failed
                    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
            }
        }

    fun action(
        key: String,
        run: (File) -> Unit,
    ): () -> Unit =
        {
            pressed = key
            produce(run)
        }
    val saveLabel = stringResource(R.string.share_action_save)
    val shareLabel = stringResource(R.string.share_action_share)
    val actions =
        listOfNotNull(
            RailAction(
                saveLabel,
                R.drawable.ic_action_download,
                busy = busy && pressed == saveLabel,
                onClick =
                    action(saveLabel) {
                        toSave = it.absolutePath
                        save.launch(it.name)
                    },
            ),
            whatsapp?.let { icon ->
                RailAction(
                    "WhatsApp",
                    appIcon = icon,
                    busy = busy && pressed == WHATSAPP,
                    onClick =
                        action(WHATSAPP) {
                            send(context, it, mime, title, WHATSAPP)
                        },
                )
            },
            RailAction(
                shareLabel,
                R.drawable.ic_ios_share,
                busy = busy && pressed == shareLabel,
                onClick = action(shareLabel) { send(context, it, mime, title, null) },
            ),
        )
    SectionTitle(title)
    ActionRail(actions, enabled = !busy)
}

private fun appIcon(
    context: Context,
    pkg: String,
) = try {
    context.packageManager
        .getApplicationIcon(pkg)
        .toBitmap(ICON_PX, ICON_PX)
        .asImageBitmap()
} catch (_: PackageManager.NameNotFoundException) {
    null
}

private fun send(
    context: Context,
    file: File,
    mime: String,
    title: String,
    pkg: String?,
) {
    val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
    val intent =
        Intent(Intent.ACTION_SEND)
            .setType(mime)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    intent.clipData = ClipData.newRawUri(file.name, uri)
    try {
        val start = if (pkg != null) intent.setPackage(pkg) else Intent.createChooser(intent, title)
        context.startActivity(start)
    } catch (_: ActivityNotFoundException) {
        Toast.makeText(context, R.string.share_app_missing, Toast.LENGTH_SHORT).show()
    }
}
