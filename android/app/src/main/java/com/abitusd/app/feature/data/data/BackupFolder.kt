package com.abitusd.app.feature.data.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import androidx.core.content.edit

/** Folder chosen for the weekly backup, kept with a persisted permission (Storage Access Framework). */
object BackupFolder {
    private const val PREFS = "abitusd_backup"
    private const val TREE = "tree"
    private const val MIME = "application/octet-stream"
    const val WEEKLY_NAME = "abitus-d-respaldo-semanal.abk"

    fun get(context: Context): Uri? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(TREE, null)?.let(Uri::parse)

    fun set(
        context: Context,
        tree: Uri?,
    ) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        get(context)?.let { old -> runCatching { context.contentResolver.releasePersistableUriPermission(old, flags) } }
        tree?.let { context.contentResolver.takePersistableUriPermission(it, flags) }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
            if (tree == null) remove(TREE) else putString(TREE, tree.toString())
        }
    }

    /** The weekly file inside [tree], created the first time. */
    fun weeklyFile(
        context: Context,
        tree: Uri,
    ): Uri? {
        val parent = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val children =
            DocumentsContract.buildChildDocumentsUriUsingTree(
                tree,
                DocumentsContract.getTreeDocumentId(tree),
            )
        val columns =
            arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME)
        val existing =
            context.contentResolver.query(children, columns, null, null, null)?.use { c ->
                generateSequence { if (c.moveToNext()) c.getString(0) to c.getString(1) else null }
                    .firstOrNull { it.second == WEEKLY_NAME }
                    ?.first
            }
        return existing?.let { DocumentsContract.buildDocumentUriUsingTree(tree, it) }
            ?: DocumentsContract.createDocument(context.contentResolver, parent, MIME, WEEKLY_NAME)
    }
}
