package com.abitusd.app.feature.cardio.ui.map

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.icon.CardioIcons
import com.abitusd.app.feature.cardio.domain.CardioActivity

/** Full-size map of the ready and live screens with a button to choose the base map. */
@Composable
fun CardioMap(
    points: List<Pair<Double, Double>>,
    style: MapStyle,
    onStyle: (MapStyle) -> Unit,
    modifier: Modifier = Modifier,
    activity: CardioActivity? = null,
) {
    var choosing by remember { mutableStateOf(false) }
    Box(modifier.fillMaxSize()) {
        RouteMap(
            points,
            stringResource(R.string.cardio_route_description),
            follow = true,
            style = style,
            fill = true,
            onLayers = { choosing = true },
        )
    }
    if (choosing) {
        AppBottomSheet(stringResource(R.string.map_style), { choosing = false }) {
            GroupList {
                MapStyle.available(activity).forEachIndexed { index, option ->
                    if (index > 0) GroupDivider()
                    GroupRow(
                        stringResource(option.label),
                        icon = if (option == style) AppIcons.Check else CardioIcons.Layers,
                        onClick = {
                            choosing = false
                            onStyle(option)
                        },
                    )
                }
            }
        }
    }
}
