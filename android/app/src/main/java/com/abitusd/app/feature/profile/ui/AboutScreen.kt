package com.abitusd.app.feature.profile.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.abitusd.app.BuildConfig
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme

/** About Abitus-D (Phase 9): version, what the app is, support and the legal documents. */
@Composable
fun AboutScreen(
    onBack: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenTerms: () -> Unit,
    onOpenCredits: () -> Unit,
) {
    val context = LocalContext.current
    val support = stringResource(R.string.about_support_email)
    FormScreen(title = stringResource(R.string.about_title), onBack = onBack) {
        Text(
            stringResource(R.string.about_text),
            style = AppTheme.typography.body,
            color = AppTheme.colors.textSecondary,
        )
        GroupList {
            GroupRow(
                stringResource(R.string.about_version),
                supporting = BuildConfig.VERSION_NAME,
                icon = AppIcons.Info,
            )
            GroupDivider()
            GroupRow(stringResource(R.string.about_support), supporting = support, icon = AppIcons.Email, onClick = {
                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$support")))
            })
        }
        com.abitusd.app.core.update
            .UpdateRow()
        com.abitusd.app.core.update
            .CrashRow()
        SectionTitle(stringResource(R.string.profile_legal))
        GroupList {
            GroupRow(stringResource(R.string.profile_privacy), icon = AppIcons.Safety, onClick = onOpenPrivacy)
            GroupDivider()
            GroupRow(stringResource(R.string.profile_terms), icon = AppIcons.Notes, onClick = onOpenTerms)
            GroupDivider()
            GroupRow(stringResource(R.string.profile_credits), icon = AppIcons.Favorite, onClick = onOpenCredits)
        }
    }
}
