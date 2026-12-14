package com.abitusd.app.feature.train.data

import android.content.Context
import android.content.res.Configuration
import com.abitusd.app.core.database.catalog.LibraryDao
import com.abitusd.app.core.database.planning.PlanningDao
import com.abitusd.app.core.i18n.AppLocale
import com.abitusd.app.feature.library.domain.EnglishNamesStore
import com.abitusd.app.feature.train.domain.CatalogFact
import com.abitusd.app.feature.train.domain.PlanTemplate
import com.abitusd.app.feature.train.domain.TemplatePreview
import com.abitusd.app.feature.train.domain.TemplatePreviews
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.util.Locale
import javax.inject.Inject

private val APP_LANGUAGES = listOf("es", "en")

/** Reads what a template would create, without creating anything. */
class TemplatePreviewLoader
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val library: LibraryDao,
        private val planning: PlanningDao,
        private val englishNames: EnglishNamesStore,
    ) {
        suspend fun preview(template: PlanTemplate): TemplatePreview {
            val slugs = template.routines.flatMap { r -> r.exercises.map { it.slug } }.distinct()
            val rows = library.exerciseFacts(slugs, AppLocale.current(), englishNames.disciplines.value.toList())
            val facts =
                rows.groupBy { it.slug }.mapValues { (slug, group) ->
                    val equipment =
                        group.mapNotNull { row ->
                            row.equipmentSlug?.let { it to (row.equipmentName ?: it) }
                        }
                    CatalogFact(slug, group.first().name, group.first().metricType, equipment.toMap())
                }
            return TemplatePreviews.build(template, facts)
        }

        /** Required equipment of every exercise a plan could use; a missing slug is not in the catalog yet. */
        suspend fun equipment(slugs: List<String>): Map<String, Set<String>> =
            library
                .exerciseFacts(slugs, AppLocale.current(), englishNames.disciplines.value.toList())
                .groupBy { it.slug }
                .mapValues { (_, rows) -> rows.mapNotNull { it.equipmentSlug }.toSet() }

        /** Whether routines of [template] already exist, whatever the language they were created in. */
        suspend fun alreadyCreated(template: PlanTemplate): Boolean {
            val names = APP_LANGUAGES.map { localized(it).getString(template.name) }
            val folders = planning.routines().first().map { it.folder }
            return TemplatePreviews.alreadyCreated(folders, names)
        }

        private fun localized(language: String): Context {
            val configuration = Configuration(context.resources.configuration)
            configuration.setLocale(Locale.forLanguageTag(language))
            return context.createConfigurationContext(configuration)
        }
    }
