package com.abitusd.app.core.sync

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.database.progress.AssessmentEntity
import com.abitusd.app.core.database.progress.BodyMeasurementEntity
import com.abitusd.app.core.database.progress.TrainingPauseEntity
import com.abitusd.app.core.security.HealthKeys

fun progressAdapters(
    database: AbitusDatabase,
    keys: HealthKeys,
): List<SyncTableAdapter> {
    val dao = database.measurementDao()
    val tests = database.assessmentDao()
    val cardio = database.cardioDao()
    return listOf(
        PlanningSyncAdapter(
            PlanningTableAccess(
                "body_measurements",
                BodyMeasurementEntity.serializer(),
                dao::dirty,
                dao::find,
                dao::upsert,
                dao::clean,
            ),
            WireSealer("body_measurements", WireSealer.MEASUREMENTS, keys::current),
        ),
        PlanningSyncAdapter(
            PlanningTableAccess(
                "assessments",
                AssessmentEntity.serializer(),
                tests::dirtyAssessments,
                tests::findAssessment,
                tests::upsertAssessments,
                tests::cleanAssessment,
            ),
        ),
        PlanningSyncAdapter(
            PlanningTableAccess(
                "training_pauses",
                TrainingPauseEntity.serializer(),
                tests::dirtyPauses,
                tests::findPause,
                tests::upsertPauses,
                tests::cleanPause,
            ),
        ),
        PlanningSyncAdapter(
            PlanningTableAccess(
                "cardio_tracks",
                CardioTrackEntity.serializer(),
                cardio::dirtyTracks,
                cardio::findTrack,
                cardio::upsertTracks,
                cardio::cleanTrack,
            ),
            WireSealer("cardio_tracks", WireSealer.CARDIO, keys::current),
        ),
        shoeAdapter(database),
        goalAdapter(database),
    )
}

private fun shoeAdapter(database: AbitusDatabase): SyncTableAdapter {
    val shoes = database.shoeDao()
    return PlanningSyncAdapter(
        PlanningTableAccess(
            "shoes",
            com.abitusd.app.core.database.cardio.ShoeEntity
                .serializer(),
            shoes::dirtyShoes,
            shoes::findShoe,
            shoes::upsertShoes,
            shoes::cleanShoe,
        ),
    )
}

private fun goalAdapter(database: AbitusDatabase): SyncTableAdapter {
    val goals = database.goalDao()
    return PlanningSyncAdapter(
        PlanningTableAccess(
            "goals",
            com.abitusd.app.core.database.progress.GoalEntity
                .serializer(),
            goals::dirty,
            goals::find,
            goals::upsert,
            goals::clean,
        ),
    )
}
