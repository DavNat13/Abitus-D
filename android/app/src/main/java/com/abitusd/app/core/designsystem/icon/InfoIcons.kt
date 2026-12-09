package com.abitusd.app.core.designsystem.icon

import androidx.annotation.DrawableRes
import com.abitusd.app.R

/** Semantic names of the icons used by the information sheets. */
object InfoIcons {
    /** Marker of the short points inside a section. */
    @DrawableRes val Bullet = R.drawable.ic_chevron_right

    /** Copy of the example to the clipboard. */
    @DrawableRes val Copy = R.drawable.ic_content_copy

    /** Header of the expandable example. */
    @DrawableRes val Example = R.drawable.ic_sticky_note_2

    /** Notice with a warning: a typical mistake or a limit. */
    @DrawableRes val Warning = R.drawable.ic_report

    /** Notice with a tip. */
    @DrawableRes val Tip = R.drawable.ic_lightbulb

    /** Closes the sheet. */
    @DrawableRes val Close = R.drawable.ic_close

    /** Opens or closes the example. */
    @DrawableRes val Expand = R.drawable.ic_expand_more
}
