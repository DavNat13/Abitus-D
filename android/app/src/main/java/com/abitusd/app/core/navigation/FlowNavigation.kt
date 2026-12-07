package com.abitusd.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.abitusd.app.core.designsystem.motion.rememberReduceMotion
import com.abitusd.app.feature.auth.ui.WelcomeScreen
import com.abitusd.app.feature.auth.ui.login.LoginScreen
import com.abitusd.app.feature.auth.ui.recovery.ForgotPasswordScreen
import com.abitusd.app.feature.auth.ui.recovery.ResetPasswordScreen
import com.abitusd.app.feature.auth.ui.register.RegisterScreen
import com.abitusd.app.feature.auth.ui.verify.VerifyScreen
import com.abitusd.app.feature.legal.LegalDocument
import com.abitusd.app.feature.legal.LegalDocumentScreen

@Composable
internal fun FlowDisplay(
    backStack: NavBackStack<NavKey>,
    content: androidx.navigation3.runtime.EntryProviderScope<NavKey>.() -> Unit,
) {
    val reduce = rememberReduceMotion()
    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        entryDecorators =
            listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        entryProvider = entryProvider(builder = content),
        transitionSpec = { flowMotion(reduce, forward = true) },
        popTransitionSpec = { flowMotion(reduce, forward = false) },
        predictivePopTransitionSpec = { _ -> flowMotion(reduce, forward = false) },
    )
}

/** Welcome, registration, verification, sign in and recovery (05-UI-UX.md, Acceso). */
@Composable
fun AuthNavigation() {
    val stack = rememberNavBackStack(WelcomeRoute)
    val back: () -> Unit = { stack.removeLastOrNull() }
    FlowDisplay(stack) {
        entry<WelcomeRoute> {
            WelcomeScreen(onCreateAccount = { stack.add(RegisterRoute) }, onSignIn = { stack.add(LoginRoute()) })
        }
        entry<RegisterRoute> {
            RegisterScreen(
                onBack = back,
                onOpenTerms = { stack.add(LegalRoute(LegalDocument.TERMS)) },
                onOpenPrivacy = { stack.add(LegalRoute(LegalDocument.PRIVACY)) },
                onRegistered = { email -> stack.add(VerifyRoute(email)) },
            )
        }
        entry<VerifyRoute> { key -> VerifyScreen(email = key.email, onBack = back) }
        entry<LoginRoute> { key ->
            LoginScreen(
                passwordWasReset = key.passwordWasReset,
                onBack = back,
                onForgotPassword = { stack.add(ForgotPasswordRoute) },
                onCreateAccount = { stack.add(RegisterRoute) },
                onNeedsVerification = { email -> stack.add(VerifyRoute(email)) },
            )
        }
        entry<ForgotPasswordRoute> {
            ForgotPasswordScreen(onBack = back, onCodeSent = { email -> stack.add(ResetPasswordRoute(email)) })
        }
        entry<ResetPasswordRoute> { key ->
            ResetPasswordScreen(email = key.email, onBack = back, onDone = {
                stack.clear()
                stack.addAll(listOf(WelcomeRoute, LoginRoute(passwordWasReset = true)))
            })
        }
        entry<LegalRoute> { key -> LegalDocumentScreen(document = key.document, onBack = back) }
    }
}
