package com.abitusd.app.feature.train.ui.calendar

import android.content.Context
import java.io.File

/** Writes the calendar to the cache so it can be saved or sent. */
fun icsFile(
    context: Context,
    ics: String,
): File {
    val dir = File(context.cacheDir, "ics").apply { mkdirs() }
    return File(dir, "abitusd.ics").apply { writeText(ics) }
}
