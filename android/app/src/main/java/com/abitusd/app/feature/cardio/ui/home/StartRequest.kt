package com.abitusd.app.feature.cardio.ui.home

import kotlinx.serialization.Serializable

/** What a GPS activity will record; nothing is measured until the runner presses Start. */
@Serializable
data class StartRequest(
    val activity: String,
    val test: String = "",
    val workout: String = "",
    val brickOf: String? = null,
)
