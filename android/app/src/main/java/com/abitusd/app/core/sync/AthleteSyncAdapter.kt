package com.abitusd.app.core.sync

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.athlete.AthleteProfileEntity
import com.abitusd.app.core.security.HealthKeys

fun athleteAdapter(
    database: AbitusDatabase,
    keys: HealthKeys,
): SyncTableAdapter {
    val dao = database.athleteDao()
    return PlanningSyncAdapter(
        PlanningTableAccess(
            "athlete_profiles",
            AthleteProfileEntity.serializer(),
            dao::dirty,
            dao::find,
            dao::upsert,
            dao::clean,
        ),
        WireSealer("athlete_profiles", WireSealer.ATHLETE, keys::current),
    )
}
