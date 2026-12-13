package com.abitusd.app.feature.cardio.ui.summary

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Section 20 checks 1, 2, 3, 7 and 8: bounds, no overlaps, no activity names, minimum sizes and one route. */
class ShareSceneBoundsTest {
    private val layouts = ShareLayout.entries.filter { it.planned }
    private val tolerance = 1.5f

    /** Every planned layout on every format, with 1 to 6 figures, with and without city, route and map. */
    private fun forEachCase(action: (ShareLayout, ShareFormat, Int, ShareCard, Boolean) -> Unit) {
        for (layout in layouts) {
            for (format in ShareFormat.entries) {
                for (n in 1..6) {
                    for (place in listOf("Madrid", "")) {
                        for (routed in listOf(true, false)) {
                            for (basemap in listOf(false, true)) {
                                val card = testCard(n = n, place = place, routed = routed, title = "Sesión especial", splits = 6)
                                action(layout, format, n, card, basemap)
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    fun everyPlacedElementStaysInsideTheContentZone() {
        forEachCase { layout, format, n, card, basemap ->
            val f = frameOf(format, basemap)
            placed(layout, card, format, basemap).filterNot { it is Placed.Scrim }.forEach { p ->
                val b = p.box
                val inside =
                    b.left >= f.left - tolerance && b.right <= f.right + tolerance &&
                        b.top >= f.z0 - tolerance && b.bottom <= f.z1 + tolerance
                assertTrue("$layout $format n=$n map=$basemap outside: $p", inside)
            }
        }
    }

    @Test
    fun storyKeepsTheSafeBands() {
        forEachCase { layout, format, _, card, basemap ->
            if (format != ShareFormat.Story) return@forEachCase
            placed(layout, card, format, basemap).filterNot { it is Placed.Scrim }.forEach { p ->
                assertTrue("$layout outside the Story bands: $p", p.box.top >= 260f - tolerance && p.box.bottom <= 1580f + tolerance)
            }
        }
    }

    @Test
    fun textDoesNotCrossOtherTextRoutesBarsOrRules() {
        forEachCase { layout, format, n, card, basemap ->
            val items = placed(layout, card, format, basemap)
            val texts = items.texts()
            val others = items.filter { (it is Placed.Route && !it.behind) || it is Placed.Bar || it is Placed.Rule }
            texts.forEachIndexed { i, t ->
                texts.drop(i + 1).forEach { u ->
                    assertFalse("$layout n=$n text overlap: ${t.value} / ${u.value}", t.box.overlaps(u.box))
                }
                others.forEach { o ->
                    assertFalse("$layout n=$n ${t.value} crosses $o", t.box.overlaps(o.box))
                }
            }
        }
    }

    @Test
    fun noTextIsSmallerThanTwentyTwoPixels() {
        forEachCase { layout, format, _, card, basemap ->
            placed(layout, card, format, basemap).texts().forEach { t ->
                assertTrue("$layout ${t.value} at ${t.size}", t.size >= 22f - 0.01f)
            }
        }
    }

    @Test
    fun atMostOneRouteWhichTakesNoMoreThanSixtyTwoPercentOfTheCard() {
        forEachCase { layout, format, _, card, basemap ->
            val f = frameOf(format, basemap)
            val routes = placed(layout, card, format, basemap).filterIsInstance<Placed.Route>().filterNot { it.behind }
            assertTrue("$layout has ${routes.size} routes", routes.size <= 1)
            routes.forEach { assertTrue("$layout route too tall", it.box.height <= 0.62f * f.height + tolerance) }
        }
    }

    private val activityNames =
        setOf(
            "Carrera", "Caminata", "Senderismo", "Ciclismo", "Remo en ergómetro", "Actividad libre",
            "Partido o competencia", "Aguas abiertas", "Run", "Walk", "Hike", "Ride", "Indoor rowing",
            "Free activity", "Match or competition", "Open water swim",
        )

    @Test
    fun noTextCarriesAnActivityName() {
        forEachCase { layout, format, _, card, basemap ->
            placed(layout, card, format, basemap).texts().forEach { t ->
                assertFalse("$layout prints an activity name: ${t.value}", t.value.trim().lowercase() in activityNames.map { it.lowercase() })
            }
        }
    }

    @Test
    fun noLayoutPrintsTheSessionTitle() {
        for (layout in layouts) {
            val texts = placed(layout, testCard(title = "Sesión especial")).texts()
            val printed = texts.any { it.value.startsWith("Sesión") }
            assertTrue("$layout title printed: $printed", !printed)
        }
    }
}
