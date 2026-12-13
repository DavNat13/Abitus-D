package com.abitusd.app.feature.workout.ui.fields

import com.abitusd.app.R
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.Measure
import com.abitusd.app.feature.workout.domain.SetField

fun measureLabel(measure: Measure) =
    when (measure) {
        Measure.REPS -> R.string.measure_reps
        Measure.DURATION -> R.string.measure_duration
        Measure.DISTANCE -> R.string.measure_distance
        Measure.LOAD -> R.string.measure_load
        Measure.TEMPO -> R.string.measure_tempo
        Measure.HEIGHT -> R.string.measure_height
        Measure.CALORIES -> R.string.measure_calories
        Measure.SPEED -> R.string.measure_speed
        Measure.PACE -> R.string.measure_pace
        Measure.INCLINE -> R.string.measure_incline
        Measure.RPE -> R.string.measure_rpe
        Measure.RIR -> R.string.measure_rir
    }

fun fieldLabel(field: SetField) =
    when (field) {
        SetField.REPS_MIN -> R.string.field_reps
        SetField.REPS_MAX -> R.string.field_reps_max
        SetField.DURATION -> R.string.field_duration
        SetField.DISTANCE -> R.string.field_distance
        SetField.LOAD -> R.string.field_load
        SetField.TEMPO -> R.string.field_tempo
        SetField.HEIGHT -> R.string.field_height
        SetField.CALORIES -> R.string.field_calories
        SetField.SPEED -> R.string.field_speed
        SetField.PACE -> R.string.field_pace
        SetField.INCLINE -> R.string.field_incline
        SetField.RPE -> R.string.measure_rpe
        SetField.RIR -> R.string.measure_rir
    }

fun loadTypeLabel(type: LoadType) =
    when (type) {
        LoadType.BARBELL -> R.string.load_barbell
        LoadType.EZ_BAR -> R.string.load_ez_bar
        LoadType.TRAP_BAR -> R.string.load_trap_bar
        LoadType.DUMBBELL -> R.string.load_dumbbell
        LoadType.KETTLEBELL -> R.string.load_kettlebell
        LoadType.PLATE -> R.string.load_plate
        LoadType.CABLE -> R.string.load_cable
        LoadType.MACHINE -> R.string.load_machine
        LoadType.SMITH -> R.string.load_smith
        LoadType.MEDICINE_BALL -> R.string.load_medicine_ball
        LoadType.ADDED -> R.string.load_added
        LoadType.ASSISTED -> R.string.load_assisted
    }
