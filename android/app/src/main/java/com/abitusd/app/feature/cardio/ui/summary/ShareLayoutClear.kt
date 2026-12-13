package com.abitusd.app.feature.cardio.ui.summary

/**
 * Full on a transparent card: the same centred column as StackPlain (label above each value, one value size),
 * the route in solid blue behind it and the lockup centred directly above the first label. No date, no city, no rules.
 * Without a route it becomes Grid3.
 */
internal object ShareLayoutClear {
    private const val LOCKUP = 40f
    private const val LOCKUP_GAP = 40f

    fun plan(
        b: SceneBuilder,
        card: ShareCard,
    ) {
        val f = b.frame
        if (card.route.size < 2 || card.all.isEmpty()) {
            ShareLayoutGrid.grid3(b, card)
            return
        }
        b.route(ShareRect(f.left, f.z0, f.right, f.z1), behind = true)
        val lockupH = f.dy(LOCKUP)
        val gap = f.dy(LOCKUP_GAP)
        val top = ShareLayoutStack.centred(b, card.all, f.z0 + lockupH + gap)
        ShareHeader.lockup(b, card, f.cx - f.lockupWidth(lockupH) / 2, top - gap - lockupH, lockupH)
    }
}
