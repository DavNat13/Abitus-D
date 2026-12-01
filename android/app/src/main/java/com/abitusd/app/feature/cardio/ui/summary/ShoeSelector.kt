package com.abitusd.app.feature.cardio.ui.summary

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.designsystem.component.AppDropdown
import com.abitusd.app.core.designsystem.component.ChoiceOption
import com.abitusd.app.feature.cardio.ui.hub.ShoesViewModel

/** Shoe used in this activity; changing it moves the distance to the other shoe. */
@Composable
fun ShoeSelector(
    t: CardioTrackEntity,
    viewModel: ShoesViewModel = hiltViewModel(),
) {
    val shoes by viewModel.shoes.collectAsStateWithLifecycle()
    if (shoes.isEmpty()) return
    AppDropdown(
        stringResource(R.string.cardio_shoe),
        shoes.filter { !it.shoe.retired || it.shoe.id == t.shoeId }.map { ChoiceOption(it.shoe.id, it.shoe.name) },
        t.shoeId,
        { viewModel.assign(t.id, it) },
        noneLabel = stringResource(R.string.cardio_shoe_none),
    )
}
