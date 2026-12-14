package com.abitusd.app.core.sync

/** Ids the server refused and has not accepted since; they stay on the phone until edited again. */
object RejectedChanges {
    private const val MAX = 500

    fun merge(
        stored: String?,
        accepted: Collection<String>,
        rejected: Collection<String>,
    ): String =
        (stored.orEmpty().split(',').filter { it.isNotBlank() } + rejected)
            .distinct()
            .filterNot { it in accepted }
            .takeLast(MAX)
            .joinToString(",")

    fun count(stored: String?): Int = stored.orEmpty().split(',').count { it.isNotBlank() }
}
