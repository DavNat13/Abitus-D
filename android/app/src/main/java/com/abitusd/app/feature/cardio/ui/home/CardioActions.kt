package com.abitusd.app.feature.cardio.ui.home

import kotlinx.serialization.Serializable

/** Screens opened from the cards of the cardio front page (19e, task C). */
@Serializable
enum class CardioScreen { WEEK, MANUAL, TRAINING, PERFORMANCE, HEALTH, HISTORY, GEAR, PLAN }

/** Navigation callbacks of the cardio tab, passed down from the shell. */
data class CardioActions(
    val onLive: () -> Unit,
    val onAthlete: () -> Unit,
    val onReady: (StartRequest) -> Unit,
    val onPool: () -> Unit,
    val onManual: (String) -> Unit,
    val onOpen: (String) -> Unit,
    val onScreen: (CardioScreen) -> Unit,
)
