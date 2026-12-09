package com.abitusd.app.core.navigation

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

/**
 * Editors with unsaved changes register here. While any is open, coming back after a long absence
 * must not clear the back stack (see HomeReturn), or the draft would be lost.
 */
object UnsavedWork {
    private val dirty: MutableSet<String> = ConcurrentHashMap.newKeySet()

    val any: Boolean get() = dirty.isNotEmpty()

    fun set(
        key: String,
        isDirty: Boolean,
    ) {
        if (isDirty) dirty.add(key) else dirty.remove(key)
    }
}

/** Mirrors [changed] into [UnsavedWork] under [key] while this scope lives. */
fun CoroutineScope.trackUnsaved(
    key: String,
    changed: Flow<Boolean>,
) {
    launch { changed.distinctUntilChanged().collect { UnsavedWork.set(key, it) } }
}
