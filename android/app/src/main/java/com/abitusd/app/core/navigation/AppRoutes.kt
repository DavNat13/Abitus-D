package com.abitusd.app.core.navigation

import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.legal.LegalDocument
import kotlinx.serialization.Serializable

/** Typed navigation keys of the access flow. Saved across configuration changes. */
@Serializable data object WelcomeRoute : NavKey

@Serializable data object RegisterRoute : NavKey

@Serializable data class VerifyRoute(
    val email: String,
) : NavKey

@Serializable data class LoginRoute(
    val passwordWasReset: Boolean = false,
) : NavKey

@Serializable data object ForgotPasswordRoute : NavKey

@Serializable data class ResetPasswordRoute(
    val email: String,
) : NavKey

@Serializable data class LegalRoute(
    val document: LegalDocument,
) : NavKey

/** Typed navigation keys of the signed-in app. */
@Serializable data object MainRoute : NavKey

@Serializable data object ProfileRoute : NavKey

@Serializable data object AthleteRoute : NavKey

@Serializable data object SettingsRoute : NavKey

@Serializable data object TrashRoute : NavKey

@Serializable data object SearchRoute : NavKey

@Serializable data object AboutRoute : NavKey

@Serializable data object ClockRoute : NavKey

@Serializable data object WeatherRoute : NavKey

@Serializable data object GlossaryRoute : NavKey

@Serializable data class ExerciseDetailRoute(
    val id: String,
) : NavKey

@Serializable data class OwnExerciseFormRoute(
    val editId: String? = null,
    /** Opened from the routine exercise picker: saving hands the id back instead of opening the detail. */
    val pick: Boolean = false,
) : NavKey

@Serializable data class RoutineEditorRoute(
    val id: String? = null,
) : NavKey

@Serializable data class ProgramEditorRoute(
    val id: String? = null,
) : NavKey

@Serializable data class PreSessionRoute(
    val routineId: String? = null,
    val scheduledWorkoutId: String? = null,
) : NavKey

@Serializable data object ActiveSessionRoute : NavKey

@Serializable data class SessionSummaryRoute(
    val sessionId: String,
    val finished: Boolean = false,
) : NavKey

@Serializable data object HistoryRoute : NavKey
