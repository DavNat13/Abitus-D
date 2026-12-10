package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertTrue
import org.junit.Test

/** A single long word (a city or a title with no spaces) shrinks to fit the width instead of overflowing. */
class ShareLongWordTest {
    private val city = "Villanueva-de-la-Cañada"
    private val tolerance = 1.5f

    @Test
    fun aLongCityNameShrinksBelowTheHeroSizeAndFitsTheWidth() {
        val f = frameOf(ShareFormat.Story)
        val text = placed(ShareLayout.Location, testCard(place = city, n = 1)).texts().first { it.value == city }
        assertTrue("size ${text.size}", text.size < 128f && text.size >= 22f)
        assertTrue("width ${text.box.width}", text.box.width <= f.cw + tolerance)
    }

    @Test
    fun aLongBannerTitleWordFitsTheWidthToo() {
        val f = frameOf(ShareFormat.Story)
        val text = placed(ShareLayout.Banner, testCard(title = city)).texts().first { it.value == city }
        assertTrue("width ${text.box.width}", text.box.width <= f.cw + tolerance)
    }
}
