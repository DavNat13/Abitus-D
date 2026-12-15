package com.abitusd.app.feature.cardio.ui.home

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.abitusd.app.feature.cardio.data.CardioService
import com.abitusd.app.feature.cardio.data.LocationSource
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collect

/**
 * Wakes the GPS while the Cardio tab is on screen, so it is already locked when a run starts.
 * Only with the permission already granted; the positions are discarded.
 */
@Composable
internal fun GpsWarmup() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    LaunchedEffect(owner) {
        owner.lifecycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
            if (CardioService.hasPermission(context)) {
                LocationSource.fixes(context, false).catch { }.collect()
            }
        }
    }
}
