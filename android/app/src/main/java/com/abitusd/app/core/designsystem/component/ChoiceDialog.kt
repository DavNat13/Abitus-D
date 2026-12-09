package com.abitusd.app.core.designsystem.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.abitusd.app.core.designsystem.theme.AppShapes
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme

/** One button of a [ChoiceDialog]; [destructive] paints it in the error color. */
class DialogChoice(
    val label: String,
    val destructive: Boolean = false,
    val onClick: () -> Unit,
)

/**
 * Dialog of 05c with more than two answers, stacked one per line so long labels and text at
 * 200 % never get cut. The last choice is the safe one (stay); every choice closes the dialog.
 */
@Composable
fun ChoiceDialog(
    title: String,
    message: String,
    choices: List<DialogChoice>,
    onDismiss: () -> Unit,
) {
    val colors = AppTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = AppShapes.hero,
        containerColor = colors.surface,
        title = { Text(title, style = AppTheme.typography.titleMedium, color = colors.textPrimary) },
        text = { Text(message, style = AppTheme.typography.body, color = colors.textSecondary) },
        confirmButton = {
            Column(horizontalAlignment = Alignment.End) {
                choices.forEach { choice ->
                    TextButton(
                        onClick = {
                            onDismiss()
                            choice.onClick()
                        },
                        modifier = Modifier.heightIn(min = AppSizes.touchTarget),
                    ) {
                        Text(
                            choice.label,
                            style = AppTheme.typography.label,
                            color = if (choice.destructive) colors.error else colors.primary,
                        )
                    }
                }
            }
        },
    )
}
