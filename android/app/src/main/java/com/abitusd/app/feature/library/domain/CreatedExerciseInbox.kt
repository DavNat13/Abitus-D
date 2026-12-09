package com.abitusd.app.feature.library.domain

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Hands the exercise created (or chosen) in the form back to the routine editor that opened it.
 * The editor keeps its draft on the back stack, so only the id travels; it adds the exercise and
 * calls [consume] so it is added once.
 */
object CreatedExerciseInbox {
    private val mutable = MutableStateFlow<String?>(null)
    val pending: StateFlow<String?> = mutable.asStateFlow()

    fun offer(exerciseId: String) {
        mutable.value = exerciseId
    }

    fun consume(exerciseId: String) {
        mutable.compareAndSet(exerciseId, null)
    }
}
