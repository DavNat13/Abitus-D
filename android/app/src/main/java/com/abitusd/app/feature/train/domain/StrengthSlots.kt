package com.abitusd.app.feature.train.domain

/**
 * Movement patterns and the catalog exercises that fill each one, in order of preference.
 * Own criteria (PENDIENTE de revisión humana, 03 regla 16).
 */
internal enum class Slot(
    val slugs: List<String>,
    /** Main lifts get the heavy sets of the goal. */
    val main: Boolean = false,
) {
    SQUAT(listOf("barbell_back_squat", "goblet_squat", "leg_press", "bodyweight_squat"), main = true),
    HINGE(listOf("romanian_deadlift", "lying_leg_curl", "single_leg_glute_bridge", "glute_bridge"), main = true),
    PUSH(
        listOf("barbell_bench_press", "dumbbell_bench_press", "machine_chest_press", "push_up", "knee_push_up"),
        main = true,
    ),
    ROW(
        listOf("barbell_bent_over_row", "one_arm_dumbbell_row", "seated_cable_row", "inverted_row", "superman"),
        main = true,
    ),
    PRESS(listOf("standing_overhead_press", "seated_dumbbell_shoulder_press", "pike_push_up"), main = true),
    PULL_UP(listOf("pull_up", "chin_up", "band_pull_apart", "bird_dog"), main = true),
    LUNGE(listOf("walking_lunge", "bulgarian_split_squat")),
    INCLINE(listOf("incline_dumbbell_press", "incline_push_up", "knee_push_up")),
    DEADLIFT(listOf("conventional_deadlift", "romanian_deadlift", "glute_bridge"), main = true),
    SHOULDERS(listOf("dumbbell_lateral_raise", "band_pull_apart", "pike_push_up")),
    REAR(listOf("face_pull", "band_pull_apart", "bird_dog")),
    CURL(listOf("barbell_curl", "dumbbell_curl", "hammer_curl", "chin_up")),
    TRICEPS(listOf("triceps_pushdown", "bench_dip")),
    CALF(listOf("standing_calf_raise")),
    CORE(listOf("plank", "dead_bug")),
    OBLIQUE(listOf("side_plank", "bird_dog")),
    ABS(listOf("hanging_leg_raise", "lying_leg_raise")),
}

internal object StrengthSlots {
    private val SUPPORTS = setOf("pull_up_bar", "dip_bars", "rings", "barbell")

    /** Needs the catalog does not list: a bench to press on and something to row under. */
    private val ALSO =
        mapOf(
            "barbell_bench_press" to "bench",
            "dumbbell_bench_press" to "bench",
            "incline_dumbbell_press" to "bench",
        )
    private val TIMED = setOf("plank", "side_plank", "superman")

    fun all() = Slot.entries.flatMap { it.slugs }.distinct()

    fun timed(slug: String) = slug in TIMED

    fun fits(
        slug: String,
        available: Set<String>,
        catalog: Map<String, Set<String>>,
    ): Boolean {
        val needs = catalog[slug] ?: return false
        if (slug == "inverted_row" && available.none { it in SUPPORTS }) return false
        return available.containsAll(needs) && ALSO[slug]?.let { it in available } != false
    }
}
