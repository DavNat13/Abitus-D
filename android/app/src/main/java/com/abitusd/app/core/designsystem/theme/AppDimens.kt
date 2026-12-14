package com.abitusd.app.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/** Spacing scale on a 4 dp base (05b-UI-TOKENS.md). */
object AppSpacing {
    val xxxs = 2.dp
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp
    val screenMargin = 20.dp
    val fabClearance = 96.dp
}

/** Corner radii and sizes of components (05b and 05c). */
object AppShapes {
    val field = RoundedCornerShape(12.dp)
    val button = RoundedCornerShape(12.dp)
    val card = RoundedCornerShape(16.dp)
    val hero = RoundedCornerShape(24.dp)
    val sheet = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    val pill = RoundedCornerShape(percent = 50)
}

object AppSizes {
    val buttonHeight = 52.dp
    val fieldHeight = 56.dp
    val touchTarget = 48.dp
    val none = 0.dp
    val icon = 24.dp
    val iconSmall = 20.dp
    val badge = 40.dp
    val stepBadge = 28.dp
    val headerBadge = 32.dp
    val sessionButton = 56.dp
    val volumeBar = 8.dp
    val listItemMin = 72.dp
    val sheetHandleWidth = 32.dp
    val sheetHandle = 4.dp
    val skeletonLine = 14.dp
    val iconContainer = 64.dp
    val borderThin = 1.dp
    val borderButton = 1.5.dp
    val borderFocus = 2.dp
    val codeBox = 48.dp
    val maxContentWidth = 480.dp
    val bodyMapHeight = 440.dp

    /** Two bodies side by side in a sheet. */
    val bodyMapSmall = 260.dp

    /** Room a fixed bottom bar takes from a form. */
    val bottomBarSpace = 88.dp
    val dayCircle = 40.dp
    val statTileMin = 112.dp
    val iconTiny = 16.dp

    /** Height of the day bars of the cardio week (19e). */
    val dayBarsHeight = 120.dp
}
