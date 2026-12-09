package com.abitusd.app.feature.library.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.motion.staggeredEnter
import com.abitusd.app.core.designsystem.theme.AppSpacing

/**
 * The library rows, already ordered own, favorites, rest. When the user has own exercises they
 * sit under "Mis ejercicios" and the others under "Ejercicios"; each row appears once.
 */
@Composable
internal fun ExerciseList(
    state: LibraryState,
    padding: PaddingValues,
    onOpenExercise: (String) -> Unit,
) {
    val own = state.items.count { it.isOwn }
    LazyColumn(contentPadding = padding, verticalArrangement = Arrangement.spacedBy(AppSpacing.sm)) {
        state.items.forEachIndexed { index, row ->
            if (own > 0 && index == 0) {
                item(key = "header-own") { SectionTitle(stringResource(R.string.library_my_exercises)) }
            }
            if (own > 0 && index == own) {
                item(key = "header-all") { SectionTitle(stringResource(R.string.library_all_exercises)) }
            }
            item(key = row.id) {
                ExerciseItem(
                    row,
                    state,
                    onClick = { onOpenExercise(row.id) },
                    modifier = Modifier.staggeredEnter(index),
                )
            }
        }
    }
}
