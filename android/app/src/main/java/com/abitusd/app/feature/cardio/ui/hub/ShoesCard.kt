package com.abitusd.app.feature.cardio.ui.hub

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.AppTextField
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.NumberField
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.feature.cardio.ui.CardioFormat
import com.abitusd.app.feature.cardio.ui.CardioLabels
import com.abitusd.app.feature.cardio.ui.summary.Value

/** Shoes with their distance; tapping one makes it the default for runs, walks and hikes. */
@Composable
fun ShoesCard(viewModel: ShoesViewModel = hiltViewModel()) {
    val shoes by viewModel.shoes.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    var adding by remember { mutableStateOf(false) }
    val unit = stringResource(CardioLabels.unit(settings.unit))
    SectionTitle(
        stringResource(
            R.string.cardio_shoes,
        ),
        actionLabel = stringResource(R.string.cardio_shoe_add),
        onAction = {
            adding =
                true
        },
    )
    if (shoes.isNotEmpty()) {
        GroupList {
            shoes.forEachIndexed { i, use ->
                if (i > 0) GroupDivider()
                val isDefault = use.shoe.id == settings.defaultShoe
                GroupRow(
                    use.shoe.name,
                    supporting =
                        if (isDefault) {
                            stringResource(
                                R.string.cardio_shoe_default,
                            )
                        } else {
                            stringResource(R.string.cardio_shoe_make_default)
                        },
                    icon = AppIcons.ActiveRest,
                    onClick = { viewModel.setDefault(use.shoe.id) },
                    trailing = {
                        Value(
                            stringResource(
                                R.string.cardio_value_unit,
                                CardioFormat.distance(use.meters, settings.unit),
                                unit,
                            ),
                        )
                    },
                )
            }
        }
    }
    if (adding) AddShoeSheet(unit, onAdd = { n, d -> viewModel.add(n, d) }, onDismiss = { adding = false })
}

@Composable
private fun AddShoeSheet(
    unit: String,
    onAdd: (String, Double?) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var start by remember { mutableStateOf<Double?>(null) }
    AppBottomSheet(stringResource(R.string.cardio_shoe_add), onDismiss) {
        AppTextField(name, { name = it }, stringResource(R.string.cardio_shoe_name))
        NumberField(start, stringResource(R.string.cardio_shoe_start, unit), {
            start =
                it.replace(',', '.').toDoubleOrNull()
        }, decimal = true)
        InfoPill(stringResource(R.string.cardio_shoe_hint))
        AppButton(stringResource(R.string.cardio_manual_save), {
            onAdd(name, start)
            onDismiss()
        }, enabled = name.isNotBlank(), icon = AppIcons.Check)
        AppButton(stringResource(R.string.common_cancel), onDismiss, style = AppButtonStyle.Text)
    }
}
