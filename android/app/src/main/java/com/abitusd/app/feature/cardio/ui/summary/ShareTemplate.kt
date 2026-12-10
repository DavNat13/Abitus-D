package com.abitusd.app.feature.cardio.ui.summary

import androidx.annotation.StringRes
import com.abitusd.app.R

/** What the card shows: everything, only the route, only the figures, or one of the grid and ticket layouts. */
enum class ShareLayout {
    Full,
    RouteOnly,
    FiguresOnly,
    Column,
    Grid3,
    Grid6,
    Ticket,
    ;

    /** Whether the layout draws the route; the grids are figures only. */
    val drawsRoute: Boolean get() = this != FiguresOnly && this != Grid3 && this != Grid6
}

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
    ClearFull(R.string.share_tpl_clear, ShareBackground.Clear, ShareLayout.Full),
    Grid3(R.string.share_tpl_grid3, ShareBackground.Clear, ShareLayout.Grid3),
    Grid6(R.string.share_tpl_grid6, ShareBackground.Dark, ShareLayout.Grid6),
    Ticket(R.string.share_tpl_ticket, ShareBackground.Clear, ShareLayout.Ticket),
}
