package com.abitusd.app.feature.workout.domain

/**
 * What the weight of a set is. [ASSISTED] takes load away from the body weight; [paired] loads
 * (dumbbells, kettlebells) are noted per unit, one or two of them.
 */
enum class LoadType(
    val key: String,
    val equipment: String? = null,
    val paired: Boolean = false,
) {
    BARBELL("barbell", "barbell"),
    EZ_BAR("ez_bar", "ez_bar"),
    TRAP_BAR("trap_bar", "trap_bar"),
    DUMBBELL("dumbbell", "dumbbell", paired = true),
    KETTLEBELL("kettlebell", "kettlebell", paired = true),
    PLATE("plate", "plate"),
    CABLE("cable", "cable"),
    MACHINE("machine", "machine"),
    SMITH("smith_machine", "smith_machine"),
    MEDICINE_BALL("medicine_ball", "medicine_ball"),
    ADDED("added"),
    ASSISTED("assisted"),
    ;

    companion object {
        /** The stored choice, else the first one the exercise equipment points to. */
        fun of(
            stored: String,
            equipmentSlugs: Collection<String>,
            usesBodyweight: Boolean,
        ): LoadType =
            entries.firstOrNull { it.key == stored }
                ?: ADDED.takeIf { usesBodyweight || "bodyweight" in equipmentSlugs }
                ?: entries.firstOrNull { it.equipment != null && it.equipment in equipmentSlugs }
                ?: BARBELL
    }
}
