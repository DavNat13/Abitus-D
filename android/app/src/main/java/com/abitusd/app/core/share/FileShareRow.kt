package com.abitusd.app.core.share

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.ActionRail
import com.abitusd.app.core.designsystem.component.RailAction
import com.abitusd.app.core.designsystem.component.SectionTitle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private const val WHATSAPP = "com.whatsapp"

/**
 * Row of actions for a file of the app: save it where the athlete chooses, send it to WhatsApp (when installed)
 * or to any other app. [produce] creates the file only when an action is pressed and hands it to its callback.
 */
@Composable
fun FileShareRow(
    title: String,
    mime: String,
    busy: Boolean = false,
    saveText: Int = R.string.share_action_save,
    withWhatsApp: Boolean = true,
    extra: List<RailAction> = emptyList(),
    produce: ((File) -> Unit) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var toSave by rememberSaveable { mutableStateOf<String?>(null) }
    var pressed by remember { mutableStateOf("") }
    val whatsapp = remember(context) { if (withWhatsApp) appIcon(context, WHATSAPP) else null }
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
    val saveLabel = stringResource(saveText)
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
    ActionRail(actions + extra, enabled = !busy)
}
