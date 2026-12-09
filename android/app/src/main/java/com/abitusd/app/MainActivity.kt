package com.abitusd.app

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.abitusd.app.core.designsystem.component.NoticeHost
import com.abitusd.app.core.designsystem.theme.AbitusTheme
import com.abitusd.app.core.designsystem.theme.ThemeMode
import com.abitusd.app.core.designsystem.theme.ThemePreference
import com.abitusd.app.core.i18n.AppLanguage
import com.abitusd.app.core.navigation.AppNavigation
import com.abitusd.app.core.navigation.HomeReturn
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : androidx.fragment.app.FragmentActivity() {
    @Inject lateinit var themePreference: ThemePreference

    /** Injected early so weekly views read the chosen first day from the start. */
    @Inject lateinit var weekStart: com.abitusd.app.core.i18n.WeekStartPreference

    @Inject lateinit var appLock: com.abitusd.app.core.security.AppLock

    @Inject lateinit var cardio: com.abitusd.app.feature.cardio.data.CardioRecorder

    private var stoppedAt: Long? = null

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(AppLanguage.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        com.abitusd.app.core.navigation.AppShortcuts
            .receive(intent)
        enableEdgeToEdge()
        setContent {
            val mode by themePreference.mode.collectAsStateWithLifecycle()
            val dark =
                mode == ThemeMode.DARK || mode == ThemeMode.BLACK || (mode == ThemeMode.SYSTEM && isSystemInDarkTheme())
            LaunchedEffect(dark) {
                val style =
                    if (dark) {
                        SystemBarStyle.dark(
                            Color.TRANSPARENT,
                        )
                    } else {
                        SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                    }
                enableEdgeToEdge(statusBarStyle = style, navigationBarStyle = style)
            }
            AbitusTheme(darkTheme = dark, pureBlack = mode == ThemeMode.BLACK) {
                val locked by appLock.locked.collectAsStateWithLifecycle()
                if (locked) {
                    com.abitusd.app.core.security
                        .LockScreen(appLock::unlock)
                } else {
                    Box {
                        AppNavigation()
                        NoticeHost(Modifier.align(Alignment.BottomCenter))
                    }
                }
            }
        }
    }

    override fun onKeyDown(
        keyCode: Int,
        event: android.view.KeyEvent,
    ): Boolean {
        val keys = com.abitusd.app.feature.clock.ui.ClockKeys
        val action =
            when (keyCode) {
                android.view.KeyEvent.KEYCODE_VOLUME_UP -> keys.onVolumeUp
                android.view.KeyEvent.KEYCODE_VOLUME_DOWN -> keys.onVolumeDown
                else -> null
            } ?: return super.onKeyDown(keyCode, event)
        action()
        return true
    }

    override fun onStart() {
        super.onStart()
        appLock.onForeground()
        val left = stoppedAt
        stoppedAt = null
        if (left != null && SystemClock.elapsedRealtime() - left >= HomeReturn.AWAY_MS) HomeReturn.signal()
    }

    override fun onStop() {
        super.onStop()
        appLock.onBackground()
        // A rotation stops the activity too; only leaving the app counts as being away.
        stoppedAt = if (isChangingConfigurations) null else SystemClock.elapsedRealtime()
    }

    /** Resumes a GPS activity left running when the process died; the app is visible here. */
    override fun onResume() {
        super.onResume()
        lifecycleScope.launch {
            if (cardio.restore() != null) {
                com.abitusd.app.feature.cardio.data.CardioService
                    .start(this@MainActivity)
            }
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        com.abitusd.app.core.navigation.AppShortcuts
            .receive(intent)
    }
}
