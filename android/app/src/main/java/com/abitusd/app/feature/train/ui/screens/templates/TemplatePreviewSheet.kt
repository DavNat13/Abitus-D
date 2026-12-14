package com.abitusd.app.feature.train.ui.screens.templates

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.AppButtonStyle
import com.abitusd.app.core.designsystem.component.ButtonRow
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.InfoIcons
import com.abitusd.app.core.designsystem.icon.PlanIcons

/** Everything a template creates, with the decision at the bottom: create or cancel. */
@Composable
internal fun TemplatePreviewSheet(
    open: OpenTemplate,
    onCreate: () -> Unit,
    onAdapt: () -> Unit,
    onDismiss: () -> Unit,
) {
    val preview = open.preview
    AppBottomSheet(
        stringResource(preview.template.name),
        onDismiss,
        icon = PlanIcons.Templates,
        footer = { Actions(open, onCreate, onDismiss) },
    ) {
        if (!preview.ready) {
            StatusBanner(
                stringResource(R.string.train_template_needs_catalog),
                StatusKind.Warning,
                icon = InfoIcons.Warning,
            )
        }
        if (open.alreadyCreated) {
            StatusBanner(stringResource(R.string.tpl_preview_already), StatusKind.Warning, icon = InfoIcons.Warning)
        }
        if (open.care) {
            StatusBanner(stringResource(R.string.tpl_own_care), StatusKind.Warning, icon = InfoIcons.Warning)
        }
        if (open.daysTaken) {
            StatusBanner(stringResource(R.string.tpl_days_taken), StatusKind.Warning, icon = InfoIcons.Warning)
        }
        if (open.noPull) {
            StatusBanner(stringResource(R.string.tpl_own_no_pull), StatusKind.Warning, icon = InfoIcons.Warning)
        }
        if (open.missing > 0) {
            StatusBanner(
                stringResource(R.string.tpl_missing, open.missing),
                StatusKind.Warning,
                icon = InfoIcons.Warning,
            )
            AppButton(stringResource(R.string.tpl_adapt), onAdapt, style = AppButtonStyle.Secondary)
        }
        if (open.adapted) StatusBanner(stringResource(R.string.tpl_adapted), StatusKind.Success)
        TemplateSummary(preview)
        if (preview.ready) {
            TemplateEquipmentCard(preview)
            preview.routines.forEach { TemplateRoutineCard(it) }
            TemplateDaysCard(preview)
        }
    }
}

@Composable
private fun Actions(
    open: OpenTemplate,
    onCreate: () -> Unit,
    onDismiss: () -> Unit,
) {
    ButtonRow(
        first = {
            AppButton(stringResource(R.string.common_cancel), onDismiss, it, AppButtonStyle.Secondary)
        },
        second = {
            AppButton(
                stringResource(if (open.alreadyCreated) R.string.tpl_preview_again else R.string.tpl_preview_create),
                onCreate,
                it,
                enabled = open.preview.ready,
                loading = open.creating,
            )
        },
    )
}
