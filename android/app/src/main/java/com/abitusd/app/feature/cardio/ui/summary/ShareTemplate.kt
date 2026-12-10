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
    StackRoute,
    StackPlain,
    RouteStack,
    Banner,
    Pills,
    Splits,
    RotatedRoute,
    RotatedText,
    StartTime,
    Location,
    DateTicket,
    ;

    /** Whether the shared route drawing runs; the grids are figures only and the custom layouts draw their own. */
    val drawsRoute: Boolean get() = this == Full || this == RouteOnly || this == Column || this == Ticket

    /** Layouts of Fase 2: they paint their own logo, header and route (see [ShareLayoutExtra]). */
    val custom: Boolean get() = this !in BUILT_IN

}

private val BUILT_IN = setOf(ShareLayout.Full, ShareLayout.RouteOnly, ShareLayout.FiguresOnly, ShareLayout.Column, ShareLayout.Grid3, ShareLayout.Grid6, ShareLayout.Ticket)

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
    StackRoute(R.string.share_tpl_stack_route, ShareBackground.Clear, ShareLayout.StackRoute),
    StackPlain(R.string.share_tpl_stack_plain, ShareBackground.Clear, ShareLayout.StackPlain),
    RouteStack(R.string.share_tpl_route_stack, ShareBackground.Clear, ShareLayout.RouteStack),
    Banner(R.string.share_tpl_banner, ShareBackground.Dark, ShareLayout.Banner),
    Pills(R.string.share_tpl_pills, ShareBackground.Clear, ShareLayout.Pills),
    Splits(R.string.share_tpl_splits, ShareBackground.Clear, ShareLayout.Splits),
    RotatedRoute(R.string.share_tpl_rotated_route, ShareBackground.Clear, ShareLayout.RotatedRoute),
    RotatedText(R.string.share_tpl_rotated_text, ShareBackground.Clear, ShareLayout.RotatedText),
    StartTime(R.string.share_tpl_start_time, ShareBackground.Clear, ShareLayout.StartTime),
    Location(R.string.share_tpl_location, ShareBackground.Clear, ShareLayout.Location),
    DateTicket(R.string.share_tpl_date_ticket, ShareBackground.Clear, ShareLayout.DateTicket),
}
