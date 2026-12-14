package com.abitusd.app.feature.train.data

import com.abitusd.app.core.database.athlete.AthleteProfileEntity
import com.abitusd.app.feature.onboarding.data.AthleteRepository
import com.abitusd.app.feature.train.domain.PlanTemplate
import com.abitusd.app.feature.train.domain.StrengthGear
import com.abitusd.app.feature.train.domain.StrengthInput
import com.abitusd.app.feature.train.domain.StrengthPlan
import com.abitusd.app.feature.train.domain.StrengthSlots
import javax.inject.Inject

private const val MINUTE_S = 60

/** Joins the athlete profile with the catalog to build or adapt strength plans. */
class StrengthPlanner
    @Inject
    constructor(
        private val athletes: AthleteRepository,
        private val loader: TemplatePreviewLoader,
    ) {
        suspend fun profile(): AthleteProfileEntity = athletes.load()

        fun complete(p: AthleteProfileEntity) =
            p.level != null &&
                p.daysPerWeek != null &&
                p.sessionDurationS != null &&
                (p.place != null || p.equipment.isNotBlank())

        fun needsCare(p: AthleteProfileEntity) = p.healthLimited == true || p.injuries.isNotBlank()

        /** Null while the catalog is not on the device. */
        suspend fun build(p: AthleteProfileEntity): PlanTemplate? {
            val catalog = loader.equipment(StrengthSlots.all())
            val input =
                StrengthInput(
                    requireNotNull(p.daysPerWeek),
                    StrengthGear.available(p.place, p.equipment),
                    p.goal,
                    p.level,
                    requireNotNull(p.sessionDurationS) / MINUTE_S,
                )
            return StrengthPlan.build(input, catalog).takeIf { plan -> plan.routines.all { it.exercises.isNotEmpty() } }
        }

        /** How many exercises of [template] the profile cannot do; 0 when it says nothing about gear. */
        suspend fun missing(
            template: PlanTemplate,
            p: AthleteProfileEntity,
        ): Int =
            if (p.place == null && p.equipment.isBlank()) {
                0
            } else {
                val known = catalog(template)
                if (known.isEmpty()) 0 else StrengthPlan.missing(template, available(p), known)
            }

        /** Null when some routine would be left without exercises. */
        suspend fun adapt(
            template: PlanTemplate,
            p: AthleteProfileEntity,
        ): PlanTemplate? =
            StrengthPlan
                .adapt(template, available(p), catalog(template))
                .takeIf { plan -> plan.routines.all { it.exercises.isNotEmpty() } }

        private fun available(p: AthleteProfileEntity) = StrengthGear.available(p.place, p.equipment)

        private suspend fun catalog(template: PlanTemplate) =
            loader.equipment(StrengthSlots.all() + template.routines.flatMap { r -> r.exercises.map { it.slug } })
    }
