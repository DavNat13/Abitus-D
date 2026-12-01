package com.abitusd.app.core.sync

import com.abitusd.app.core.database.AbitusDatabase
import com.abitusd.app.core.database.cardio.CardioTrackEntity
import com.abitusd.app.core.database.progress.AssessmentEntity
import com.abitusd.app.core.database.progress.BodyMeasurementEntity
import com.abitusd.app.core.database.progress.TrainingPauseEntity

fun progressAdapters(database: AbitusDatabase): List<SyncTableAdapter> {
    val dao = database.measurementDao()
    val tests = database.assessmentDao()
    val cardio = database.cardioDao()
    val shoes = database.shoeDao()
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
        ),
        PlanningSyncAdapter(
            PlanningTableAccess(
                "shoes",
                com.abitusd.app.core.database.cardio.ShoeEntity
                    .serializer(),
                shoes::dirtyShoes,
                shoes::findShoe,
                shoes::upsertShoes,
                shoes::cleanShoe,
            ),
        ),
    )
}
