package com.abitusd.app.feature.cardio.domain

import androidx.annotation.StringRes
import com.abitusd.app.R

/**
 * Running field tests (11c Pruebas estandarizadas). The activity ends on its own: Cooper at
 * 12 minutes of elapsed time (Cooper 1968), the 5 km test at 5000 m. The session result keeps
 * "test:<key>" so the summary shows the test card.
 */
enum class FieldTest(
    val key: String,
    @param:StringRes val label: Int,
) {
    COOPER("cooper", R.string.cardio_test_cooper),
    FIVE_K("5k", R.string.cardio_test_5k),
    ;

    /** True once the test is complete. */
    fun done(
        elapsedS: Long,
        distanceM: Double,
    ): Boolean =
        when (this) {
            COOPER -> elapsedS >= RacePredictor.COOPER_SECONDS
            FIVE_K -> distanceM >= FIVE_K_M
        }

    companion object {
        const val RESULT_PREFIX = "test:"
        private const val FIVE_K_M = 5000.0

        fun of(key: String?): FieldTest? = entries.firstOrNull { it.key == key }

        fun ofResult(result: String?): FieldTest? =
            of(
                result?.removePrefix(RESULT_PREFIX)?.takeIf {
                    result.startsWith(RESULT_PREFIX)
                },
            )
    }
}
