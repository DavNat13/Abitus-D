package com.abitusd.app.feature.library.ui.list

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.database.catalog.ExerciseListRow
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.OwnExerciseMark
import com.abitusd.app.core.designsystem.icon.DisciplineIcons

@Composable
fun ExerciseItem(
    row: ExerciseListRow,
    state: LibraryState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val discipline =
        state.disciplines
            .firstOrNull { it.id == row.disciplineId }
            ?.name
            .orEmpty()
    ListItemCard(
        title = row.name,
        onClick = onClick,
        modifier = modifier,
        icon = DisciplineIcons.of(state.icons[row.disciplineId]),
        meta = stringResource(R.string.library_item_meta, discipline, row.difficulty),
    ) {
        if (row.isOwn) OwnExerciseMark()
    }
}
