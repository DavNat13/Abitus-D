package com.abitusd.app.feature.train.domain

/** Catalog equipment a person can use, from the place and the gear of the athlete profile. */
object StrengthGear {
    private val GYM =
        setOf(
            "bodyweight",
            "barbell",
            "dumbbell",
            "kettlebell",
            "bands",
            "bench",
            "pull_up_bar",
            "dip_bars",
            "cable",
            "machine",
            "box",
            "ez_bar",
            "trap_bar",
            "medicine_ball",
            "stability_ball",
            "other",
        )

    /** A park is taken to have bars when the profile lists no gear. */
    private val PARK = setOf("bodyweight", "pull_up_bar", "dip_bars")

    fun available(
        place: String?,
        gear: String,
    ): Set<String> {
        if (place == "gym") return GYM
        val listed = gear.split(',').filter { it.isNotBlank() }.map { if (it == "band") "bands" else it }
        if (listed.isEmpty() && place == "park") return PARK
        return listed.toSet() + "bodyweight"
    }
}
