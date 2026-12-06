package com.abitusd.app.core.update

import android.content.Context
import android.os.Build
import com.abitusd.app.BuildConfig
import java.io.File

/**
 * Error report without personal data (Phase 10). On a crash it keeps only the exception types
 * and the stack frames, never their messages (which can hold values the person typed), plus the
 * app version and Android version. Nothing is sent: the person can share it from About.
 */
object CrashLog {
    private const val FILE = "last-crash.txt"
    private const val MAX_FRAMES = 40
    private const val MAX_CAUSES = 5

    fun install(context: Context) {
        val file = File(context.filesDir, FILE)
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { file.writeText(report(error)) }
            previous?.uncaughtException(thread, error)
        }
    }

    fun read(context: Context): String? = File(context.filesDir, FILE).takeIf { it.exists() }?.readText()

    fun clear(context: Context) {
        File(context.filesDir, FILE).delete()
    }

    /** Types and frames only; exception messages are left out on purpose. */
    fun report(error: Throwable): String =
        buildString {
            append(
                "Abitus-D ",
            ).append(BuildConfig.VERSION_NAME).append(" (").append(BuildConfig.VERSION_CODE).append(")\n")
            append("Android API ").append(Build.VERSION.SDK_INT).append('\n')
            generateSequence(error) { it.cause }.take(MAX_CAUSES).forEachIndexed { index, e ->
                append(if (index == 0) "" else "Caused by: ").append(e.javaClass.name).append('\n')
                e.stackTrace.take(MAX_FRAMES).forEach { append("  at ").append(it.toString()).append('\n') }
            }
        }
}
