package com.abitusd.app.feature.train.ui.routines

import com.abitusd.app.core.database.AbitusDatabase
import javax.inject.Inject

/** Reads the [ExerciseProfile] of the exercises of a routine from the local catalog. */
class ExerciseProfiles
    @Inject
    constructor(
        private val database: AbitusDatabase,
    ) {
        suspend fun of(ids: List<String>): Map<String, ExerciseProfile> {
            if (ids.isEmpty()) return emptyMap()
            val wanted = ids.distinct()
            val equipment = database.periodizationDao().equipmentSlugs(wanted).groupBy({ it.exerciseId }, { it.slug })
            return database.libraryDao().sessionFacts(wanted).associate {
                it.id to ExerciseProfile(it.metricType, equipment[it.id].orEmpty(), it.usesBodyweight)
            }
        }
    }
