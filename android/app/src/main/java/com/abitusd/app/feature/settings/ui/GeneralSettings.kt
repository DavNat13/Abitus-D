package com.abitusd.app.feature.settings.ui

import androidx.activity.compose.LocalActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.ThemeMode
import com.abitusd.app.core.designsystem.theme.ThemePreference
import com.abitusd.app.core.i18n.AppLanguage
import com.abitusd.app.feature.profile.ui.EnglishNamesViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class ThemeViewModel
    @Inject
    constructor(
        private val preference: ThemePreference,
    ) : ViewModel() {
        val mode = preference.mode

        fun select(value: ThemeMode) = preference.set(value)
    }

/** Language, theme and disciplines with English exercise names, as rows that open sheets. */
@Composable
fun GeneralSettings(
    theme: ThemeViewModel = hiltViewModel(),
    names: EnglishNamesViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    val mode by theme.mode.collectAsStateWithLifecycle()
    val disciplines by names.disciplines.collectAsStateWithLifecycle()
    val chosen by names.selected.collectAsStateWithLifecycle()
    val languages =
        listOf(
            SettingOption(AppLanguage.SPANISH, stringResource(R.string.language_spanish)),
            SettingOption(AppLanguage.ENGLISH, stringResource(R.string.language_english)),
        )
    GroupList {
        ChoiceRow(stringResource(R.string.profile_language), AppIcons.Language, languages, AppLanguage.saved(context)) {
            AppLanguage.save(context, it)
            activity?.recreate()
        }
        GroupDivider()
        ChoiceRow(
            stringResource(R.string.profile_theme),
            AppIcons.Theme,
            ThemeMode.entries.map { SettingOption(it, stringResource(it.label)) },
            mode,
            theme::select,
        )
        GroupDivider()
        val picked = disciplines.filter { it.id in chosen }
        val englishNames =
            when {
                picked.isEmpty() -> stringResource(R.string.settings_none)
                picked.size == disciplines.size -> stringResource(R.string.settings_all)
                picked.size <= 2 -> picked.joinToString(", ") { it.name }
                else -> pluralStringResource(R.plurals.settings_disciplines, picked.size, picked.size)
            }
        MultiChoiceRow(
            stringResource(R.string.profile_english_names),
            AppIcons.Library,
            englishNames,
            stringResource(R.string.profile_english_names_hint),
            disciplines.map { SettingOption(it.id, it.name) },
            chosen,
            names::toggle,
        )
    }
}
