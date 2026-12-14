package com.abitusd.app.core.share

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.content.FileProvider
import androidx.core.graphics.drawable.toBitmap
import com.abitusd.app.R
import java.io.File

private const val ICON_PX = 192

internal fun appIcon(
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

internal fun send(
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
