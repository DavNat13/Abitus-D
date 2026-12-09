package com.abitusd.app.feature.progress.ui.body

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/** Balance between muscle groups and volume per movement pattern, for the period chosen. */
@Composable
fun BalanceTab(vm: BodyViewModel = hiltViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    BodyPeriodPicker(s, vm::setPeriod)
    BalanceCard(s)
    PatternVolumeCard()
}
