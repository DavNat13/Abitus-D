package com.abitusd.app.feature.cardio.domain

/** What is running now, for the persistent bar of 05-UI-UX.md: a GPS activity, a pool swim or a gym session. */
sealed interface Ongoing {
    data class Gps(
        val activity: CardioActivity,
    ) : Ongoing

    data class Pool(
        val lengths: Int,
    ) : Ongoing

    data class Gym(
        val title: String,
    ) : Ongoing

    /** Live cardio keeps its place when the app comes back after a long absence. */
    val keepsPlace: Boolean get() = this !is Gym

    companion object {
        /** GPS first (it records in the background), then the pool, then the gym session. */
        fun of(
            gpsActivity: String?,
            poolLengths: Int?,
            gymTitle: String?,
        ): Ongoing? =
            when {
                gpsActivity != null -> Gps(CardioActivity.of(gpsActivity))
                poolLengths != null -> Pool(poolLengths)
                gymTitle != null -> Gym(gymTitle)
                else -> null
            }
    }
}
