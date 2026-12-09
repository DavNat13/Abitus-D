package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme

/**
 * The one mark of an exercise the user created: the own-exercise icon, plus the "Propio" label
 * unless [compact] (dropdowns and tight rows). TalkBack always reads "Ejercicio propio".
 */
@Composable
fun OwnExerciseMark(
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val colors = AppTheme.colors
    val description = stringResource(R.string.own_exercise_description)
    Row(
        modifier
            .clearAndSetSemantics { contentDescription = description }
            .background(colors.primaryContainer, AppShapes.pill)
            .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xxxs),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.xxs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            painterResource(AppIcons.OwnExercise),
            contentDescription = null,
            tint = colors.onPrimaryContainer,
            modifier = Modifier.size(AppSizes.iconSmall),
        )
        if (!compact) {
            Text(
                stringResource(R.string.library_own_tag),
                style = AppTheme.typography.caption,
                color = colors.onPrimaryContainer,
            )
        }
    }
}
