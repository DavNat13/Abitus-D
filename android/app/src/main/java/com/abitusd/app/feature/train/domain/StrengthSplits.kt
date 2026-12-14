package com.abitusd.app.feature.train.domain

import com.abitusd.app.R
import com.abitusd.app.feature.train.domain.Slot.ABS
import com.abitusd.app.feature.train.domain.Slot.CALF
import com.abitusd.app.feature.train.domain.Slot.CORE
import com.abitusd.app.feature.train.domain.Slot.CURL
import com.abitusd.app.feature.train.domain.Slot.DEADLIFT
import com.abitusd.app.feature.train.domain.Slot.HINGE
import com.abitusd.app.feature.train.domain.Slot.INCLINE
import com.abitusd.app.feature.train.domain.Slot.LUNGE
import com.abitusd.app.feature.train.domain.Slot.OBLIQUE
import com.abitusd.app.feature.train.domain.Slot.PRESS
import com.abitusd.app.feature.train.domain.Slot.PULL_UP
import com.abitusd.app.feature.train.domain.Slot.PUSH
import com.abitusd.app.feature.train.domain.Slot.REAR
import com.abitusd.app.feature.train.domain.Slot.ROW
import com.abitusd.app.feature.train.domain.Slot.SHOULDERS
import com.abitusd.app.feature.train.domain.Slot.SQUAT
import com.abitusd.app.feature.train.domain.Slot.TRICEPS

/** Routines of each weekly structure; slots are filled in order until the session is full. */
internal object StrengthSplits {
    private val full =
        listOf(
            R.string.tpl_full_body_a to listOf(SQUAT, PUSH, ROW, CORE, LUNGE, CURL, OBLIQUE, TRICEPS),
            R.string.tpl_full_body_b to listOf(HINGE, PRESS, PULL_UP, LUNGE, ABS, INCLINE, CALF, CORE),
            R.string.tpl_full_body_c to listOf(DEADLIFT, INCLINE, ROW, SQUAT, OBLIQUE, SHOULDERS, CURL, CORE),
        )

    private val upperLower =
        listOf(
            R.string.tpl_upper_a to listOf(PUSH, ROW, PRESS, PULL_UP, TRICEPS, CURL, REAR, CORE),
            R.string.tpl_lower_a to listOf(SQUAT, HINGE, LUNGE, CORE, CALF, ABS, OBLIQUE),
            R.string.tpl_upper_b to listOf(INCLINE, PULL_UP, ROW, SHOULDERS, CURL, TRICEPS, REAR, CORE),
            R.string.tpl_lower_b to listOf(DEADLIFT, SQUAT, LUNGE, ABS, CALF, OBLIQUE, CORE),
        )

    private val pushPullLegs =
        listOf(
            R.string.tpl_push to listOf(PUSH, PRESS, INCLINE, SHOULDERS, TRICEPS, CORE, OBLIQUE),
            R.string.tpl_pull to listOf(PULL_UP, ROW, REAR, CURL, ABS, CORE, OBLIQUE),
            R.string.tpl_legs to listOf(SQUAT, HINGE, LUNGE, CALF, CORE, ABS, OBLIQUE),
        )

    fun forDays(days: Int): List<Pair<Int, List<Slot>>> =
        when (days) {
            2 -> full.take(2)
            3 -> full
            4 -> upperLower
            5 -> upperLower.take(2) + full.take(1) + upperLower.drop(2)
            else -> pushPullLegs
        }

    /** 0 is Monday. */
    fun weekdays(days: Int): List<Int> =
        when (days) {
            2 -> listOf(0, 3)
            3 -> listOf(0, 2, 4)
            4 -> listOf(0, 1, 3, 4)
            5 -> listOf(0, 1, 2, 3, 4)
            else -> listOf(0, 1, 2, 3, 4, 5)
        }
}
