package com.abitusd.app.feature.info

import com.abitusd.app.core.designsystem.component.ScreenInfo
import com.abitusd.app.feature.cardio.ui.CardioInfo
import com.abitusd.app.feature.cardio.ui.CardioMoreInfo
import com.abitusd.app.feature.cardio.ui.CardioScreensInfo
import com.abitusd.app.feature.data.ui.DataInfo
import com.abitusd.app.feature.data.ui.ImportInfo
import com.abitusd.app.feature.profile.ui.AccountInfo
import com.abitusd.app.feature.progress.ui.ProgressInfo
import com.abitusd.app.feature.train.ui.EditorInfo
import com.abitusd.app.feature.train.ui.TrainInfo
import com.abitusd.app.feature.workout.ui.BrowseInfo
import com.abitusd.app.feature.workout.ui.WorkoutInfo

/** Every information sheet of the app by screen, so one test can guard all of them. */
object InfoCatalog {
    val all: Map<String, ScreenInfo> =
        mapOf(
            "home" to BrowseInfo.home,
            "weather detail" to BrowseInfo.weather,
            "library" to BrowseInfo.library,
            "exercise detail" to EditorInfo.detail,
            "own exercise" to EditorInfo.ownExercise,
            "routine editor" to EditorInfo.routine,
            "program editor" to EditorInfo.program,
            "train" to TrainInfo.home,
            "routines" to ImportInfo.routines,
            "import routine" to ImportInfo.importRoutine,
            "programs" to TrainInfo.programs,
            "calendar" to TrainInfo.calendar,
            "templates" to TrainInfo.templates,
            "session" to WorkoutInfo.session,
            "preview" to WorkoutInfo.preview,
            "workout summary" to WorkoutInfo.summary,
            "history" to WorkoutInfo.history,
            "cardio" to CardioInfo.hub,
            "cardio week" to CardioInfo.week,
            "cardio pool" to CardioInfo.pool,
            "cardio manual list" to CardioInfo.manualList,
            "cardio training" to CardioScreensInfo.training,
            "cardio performance" to CardioScreensInfo.performance,
            "cardio health" to CardioScreensInfo.health,
            "cardio history" to CardioScreensInfo.history,
            "cardio gear" to CardioScreensInfo.gear,
            "cardio live" to CardioMoreInfo.live,
            "cardio summary" to CardioMoreInfo.summary,
            "cardio manual form" to CardioMoreInfo.manual,
            "progress" to ProgressInfo.progress,
            "profile" to AccountInfo.profile,
            "athlete" to AccountInfo.athlete,
            "clock" to AccountInfo.clock,
            "glossary" to AccountInfo.glossary,
            "search" to AccountInfo.search,
            "settings" to DataInfo.settings,
            "trash" to DataInfo.trash,
        )
}
