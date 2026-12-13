package com.abitusd.app.feature.workout.ui.active

import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.platform.LocalDensity
import com.abitusd.app.core.database.session.SetEntity
import com.abitusd.app.feature.workout.domain.LoadType
import com.abitusd.app.feature.workout.domain.SetValues
import com.abitusd.app.feature.workout.ui.fields.SetValueFields

/** The typed fields of one performed set, only of what this exercise measures. */
@Composable
internal fun SessionSetFields(
    set: SetEntity,
    block: ExerciseBlock,
    onChange: ((SetEntity) -> SetEntity) -> Unit,
) {
    val assisted = block.loadType == LoadType.ASSISTED
    val added = assisted || block.loadType == LoadType.ADDED
    key(set.id) {
        SetValueFields(SetValues.of(set), block.measures, { transform ->
            onChange { SetValues.write(it, transform(SetValues.of(it)), added, assisted) }
        }, performed = true, loadType = block.loadType)
    }
}

/** True at very large text (150 % and up), where rows stack instead of sitting side by side. */
@Composable
internal fun largeText(): Boolean = LocalDensity.current.fontScale >= LARGE_TEXT

private const val LARGE_TEXT = 1.5f
