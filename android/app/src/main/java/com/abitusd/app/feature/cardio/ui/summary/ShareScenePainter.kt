package com.abitusd.app.feature.cardio.ui.summary

import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import kotlin.math.ceil

/** Paints the elements a layout placed, in the order it placed them: rules and fills under the text that sits on them. */
internal class ScenePainter(
    private val c: Canvas,
    private val card: ShareCard,
    private val colors: ShareColors,
    private val basemap: ShareBasemap?,
    private val w: Float,
    private val u: Float,
    private val progress: Float,
) {
    fun paint(items: List<Placed>) {
        items.forEach { item ->
            when (item) {
                is Placed.Text -> text(item)
                is Placed.Rule -> rule(item)
                is Placed.Route -> route(item.box, item.faint)
                is Placed.Badge -> badge(item)
                is Placed.Logo -> logo(item)
                is Placed.Fill -> fill(item)
                is Placed.Bar -> bar(item)
                is Placed.Scrim -> ShareScrim.drawBottomFade(c, w, item.box.top, item.box.bottom)
            }
        }
    }

    private fun text(t: Placed.Text) {
        val muted = t.tone == Tone.MUTED || t.tone == Tone.BRAND_MUTED
        val paint = ShareText.paint(textColor(t.tone), t.size, colors, t.bold, t.tracking, align(t.anchor), t.numeric, muted, t.plain, u)
        if (t.rotated) {
            c.save()
            c.translate(t.x, t.y)
            c.rotate(-90f)
            c.drawText(t.value, 0f, 0f, paint)
            c.restore()
        } else {
            c.drawText(t.value, t.x, t.y, paint)
        }
    }

    private fun textColor(tone: Tone): Int =
        when (tone) {
            Tone.ROUTE, Tone.ROUTE_SOFT -> colors.route
            Tone.BRAND, Tone.BRAND_MUTED -> BRAND_INK
            Tone.WHITE -> WHITE
            else -> colors.text
        }

    private fun align(anchor: Anchor): Paint.Align =
        when (anchor) {
            Anchor.LEFT -> Paint.Align.LEFT
            Anchor.CENTER -> Paint.Align.CENTER
            Anchor.RIGHT -> Paint.Align.RIGHT
        }

    private fun rule(r: Placed.Rule) {
        val paint =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = ruleColor(r.tone)
                style = Paint.Style.STROKE
                strokeWidth = r.width
                if (r.dashed) pathEffect = DashPathEffect(floatArrayOf(DASH_ON * u, DASH_OFF * u), 0f)
            }
        val b = r.box
        if (b.width >= b.height) {
            c.drawLine(b.left, b.centerY, b.right, b.centerY, paint)
        } else {
            c.drawLine(b.centerX, b.top, b.centerX, b.bottom, paint)
        }
    }

    private fun ruleColor(tone: Tone): Int =
        when (tone) {
            Tone.ROUTE_SOFT -> withAlpha(colors.route, ALPHA_40)
            Tone.HAIRLINE -> withAlpha(colors.text, ALPHA_35)
            else -> withAlpha(colors.text, ALPHA_45)
        }

    /** The route, in one solid stroke; a map draws it at the snapshot's own pixels. */
    private fun route(
        box: ShareRect,
        faint: Boolean,
    ) {
        val area = if (basemap != null) box else box.inset(ROUTE_MARGIN * u)
        val points = ShareCanvas.routePoints(card, basemap, w, area)
        if (faint) c.saveLayerAlpha(null, FAINT_ALPHA)
        ShareRoute.draw(c, points.take(ceil(points.size * progress).toInt()), colors, u)
        if (faint) c.restore()
    }

    private fun badge(b: Placed.Badge) {
        val drawable = card.logos?.badges?.get(b.badge) ?: return
        synchronized(drawable) {
            if (b.routeTint) drawable.setTint(colors.route) else if (b.tinted) drawable.setTint(colors.text)
            ShareLogo.drawInside(c, drawable, b.box)
        }
    }

    private fun logo(l: Placed.Logo) {
        val logos = card.logos
        if (logos == null) {
            // The DateTicket frame is white: its fallback text takes the brand-navy variant, as its lockup does.
            val paint = ShareText.paint(if (l.dark) BRAND_INK else if (l.light) WHITE else colors.text, l.box.height * WATERMARK_SHARE, colors, bold = true, tracking = TRACK, align = Paint.Align.CENTER, u = u)
            c.drawText(l.fallback, l.box.centerX, l.box.bottom, paint)
        } else {
            ShareLogo.drawWith(c, if (l.dark) logos.dark else if (l.light) logos.light else logos.pick(colors), l.box.left, l.box.top, l.box.height, l.box.width)
        }
    }

    private fun fill(f: Placed.Fill) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = ShareColorMath.pillFill(colors.text) }
        c.drawRoundRect(f.box.left, f.box.top, f.box.right, f.box.bottom, f.radius, f.radius, paint)
    }

    private fun bar(b: Placed.Bar) {
        val color = if (b.tone == Tone.ROUTE) colors.route else withAlpha(colors.text, ALPHA_TRACK)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }
        c.drawRoundRect(b.box.left, b.box.top, b.box.right, b.box.bottom, b.radius, b.radius, paint)
    }

    private fun withAlpha(
        color: Int,
        alpha: Int,
    ): Int = (color and 0x00FFFFFF) or (alpha shl 24)

    private companion object {
        const val WHITE = 0xFFFFFFFF.toInt()
        const val BRAND_INK = 0xFF101632.toInt()
        const val FAINT_ALPHA = 0x66
        const val ALPHA_35 = 0x59
        const val ALPHA_40 = 0x66
        const val ALPHA_45 = 0x73
        const val ALPHA_TRACK = 0x24
        const val DASH_ON = 14f
        const val DASH_OFF = 10f
        const val ROUTE_MARGIN = 24f
        const val WATERMARK_SHARE = 0.68f
        const val TRACK = 0.18f
    }
}
