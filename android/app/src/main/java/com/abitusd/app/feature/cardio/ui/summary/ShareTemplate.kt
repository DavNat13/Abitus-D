package com.abitusd.app.feature.cardio.ui.summary

import androidx.annotation.StringRes
import com.abitusd.app.R

/** What the card shows: everything, only the route, or only the figures. */
enum class ShareLayout { Full, RouteOnly, FiguresOnly, Column }

/** A ready-made card in the picker: a background and a layout, shown as a thumbnail. */
enum class ShareTemplate(
    @StringRes val label: Int,
    val background: ShareBackground,
    val layout: ShareLayout,
) {
    Complete(R.string.share_tpl_complete, ShareBackground.MapDark, ShareLayout.Full),
    Light(R.string.share_tpl_light, ShareBackground.MapLight, ShareLayout.Full),
    Colour(R.string.share_tpl_colour, ShareBackground.MapLiberty, ShareLayout.Full),
    RouteOnly(R.string.share_tpl_route, ShareBackground.Clear, ShareLayout.RouteOnly),
    FiguresOnly(R.string.share_tpl_figures, ShareBackground.Clear, ShareLayout.FiguresOnly),
    Night(R.string.share_tpl_night, ShareBackground.Dark, ShareLayout.Full),
    Column(R.string.share_tpl_column, ShareBackground.MapBright, ShareLayout.Column),
}
