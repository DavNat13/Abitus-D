package com.abitusd.app.core.navigation

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import com.abitusd.app.feature.legal.LegalDocument
import com.abitusd.app.feature.onboarding.ui.AthleteScreen
import com.abitusd.app.feature.profile.ui.ProfileScreen
import com.abitusd.app.feature.settings.ui.SettingsScreen

/** Profile and athlete profile on the signed-in stack. */
fun EntryProviderScope<NavKey>.profileEntries(
    stack: NavBackStack<NavKey>,
    back: () -> Unit,
) {
    entry<ProfileRoute> {
        ProfileScreen(
            onBack = back,
            onOpenAthlete = { stack.add(AthleteRoute) },
            onOpenGlossary = { stack.add(GlossaryRoute) },
            onOpenSettings = { stack.add(SettingsRoute) },
            onOpenAbout = { stack.add(AboutRoute) },
        )
    }
    entry<AthleteRoute> { AthleteScreen(onDone = back, onBack = back) }
    entry<AboutRoute> {
        com.abitusd.app.feature.profile.ui.AboutScreen(
            onBack = back,
            onOpenPrivacy = { stack.add(LegalRoute(LegalDocument.PRIVACY)) },
            onOpenTerms = { stack.add(LegalRoute(LegalDocument.TERMS)) },
            onOpenCredits = { stack.add(LegalRoute(LegalDocument.CREDITS)) },
        )
    }
    entry<SettingsRoute> { SettingsScreen(onBack = back, onOpenTrash = { stack.add(TrashRoute) }) }
    entry<SearchRoute> {
        com.abitusd.app.feature.search.GlobalSearchScreen(
            onBack = back,
            onOpenExercise = { stack.add(ExerciseDetailRoute(it)) },
            onOpenRoutine = { stack.add(RoutineEditorRoute(it)) },
            onOpenSession = { stack.add(SessionSummaryRoute(it, finished = true)) },
        )
    }
    entry<TrashRoute> {
        com.abitusd.app.feature.data.ui
            .TrashScreen(onBack = back)
    }
}
