package com.abitusd.app.feature.train.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.AppBottomSheet
import com.abitusd.app.core.designsystem.component.AppButton
import com.abitusd.app.core.designsystem.component.ListItemCard
import com.abitusd.app.core.designsystem.component.StatusBanner
import com.abitusd.app.core.designsystem.component.StatusKind
import com.abitusd.app.core.designsystem.icon.PlanIcons
import com.abitusd.app.core.designsystem.motion.staggeredEnter
import com.abitusd.app.core.designsystem.theme.AppSpacing
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.train.domain.TemplateCatalog
import com.abitusd.app.feature.train.ui.screens.templates.TemplatePreviewSheet
import com.abitusd.app.feature.train.ui.screens.templates.TemplatesViewModel

/** "Usar plantilla" as its own screen: a tap shows what would be created and asks first. */
@Composable
internal fun TemplatesSection(
    header: LazyListScope.() -> Unit,
    onAthlete: () -> Unit,
    viewModel: TemplatesViewModel = hiltViewModel(),
) {
    val message by viewModel.message.collectAsStateWithLifecycle()
    val open by viewModel.open.collectAsStateWithLifecycle()
    val needsProfile by viewModel.needsProfile.collectAsStateWithLifecycle()
    LazyColumn(
        contentPadding =
            PaddingValues(start = AppSpacing.screenMargin, end = AppSpacing.screenMargin, bottom = AppSpacing.xl),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.sm),
    ) {
        header()
        message?.let {
            item(key = "template-message") {
                val ok = it == R.string.train_template_done
                StatusBanner(stringResource(it), if (ok) StatusKind.Success else StatusKind.Warning)
            }
        }
        item(key = "own-plan") {
            ListItemCard(
                title = stringResource(R.string.tpl_own),
                meta = stringResource(R.string.tpl_own_desc),
                icon = PlanIcons.Templates,
                onClick = viewModel::showOwn,
            )
        }
        itemsIndexed(TemplateCatalog.all, key = { _, t -> t.name }) { index, template ->
            ListItemCard(
                title = stringResource(template.name),
                meta = stringResource(template.description),
                icon = PlanIcons.Templates,
                onClick = { viewModel.show(template) },
                modifier = Modifier.staggeredEnter(index),
            )
        }
    }
    open?.let { TemplatePreviewSheet(it, viewModel::create, viewModel::adapt, viewModel::dismiss) }
    if (needsProfile) {
        AppBottomSheet(stringResource(R.string.tpl_own), viewModel::dismissProfile) {
            Text(
                stringResource(R.string.tpl_own_profile),
                style = AppTheme.typography.body,
                color = AppTheme.colors.textPrimary,
            )
            AppButton(stringResource(R.string.tpl_own_profile_action), {
                viewModel.dismissProfile()
                onAthlete()
            })
        }
    }
}
