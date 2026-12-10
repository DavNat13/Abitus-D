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

    /** Whether the layout draws a route: the route zone of each layout is in its plan (see [ShareLayoutPlan]). */
    val drawsRoute: Boolean get() = this in ROUTED

    /** Whether the layout is placed by [ShareLayoutPlan]; the others keep their own painter in [ShareLegacy]. */
    val planned: Boolean get() = this !in LEGACY
}

private val ROUTED = setOf(ShareLayout.Full, ShareLayout.RouteOnly, ShareLayout.Column, ShareLayout.Ticket, ShareLayout.StackRoute, ShareLayout.RouteStack, ShareLayout.RotatedRoute)

private val LEGACY = setOf(ShareLayout.RouteOnly, ShareLayout.Column, ShareLayout.RouteStack)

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
    ;

    /** Whether the template is offered for this card: the split bars need at least two splits. */
    fun available(card: ShareCard): Boolean = layout != ShareLayout.Splits || card.splits.size >= 2
}
