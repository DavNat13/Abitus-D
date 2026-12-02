package com.abitusd.app.feature.cardio.ui.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.FormScreen
import com.abitusd.app.core.designsystem.component.IconRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AbitusTheme

/**
 * Privacy rationale that Health Connect opens from its permission screen (required by the
 * platform: ACTION_SHOW_PERMISSIONS_RATIONALE and, on Android 14+, VIEW_PERMISSION_USAGE).
 * Says what is read, why, and that only summaries are kept and nothing goes to third parties.
 */
class HealthRationaleActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AbitusTheme {
                FormScreen(stringResource(R.string.health_rationale_title), onBack = ::finish) {
                    IconRow(AppIcons.Info, stringResource(R.string.health_rationale_what))
                    IconRow(AppIcons.Progression, stringResource(R.string.health_rationale_why))
                    IconRow(AppIcons.Safety, stringResource(R.string.health_rationale_keep))
                    IconRow(AppIcons.Close, stringResource(R.string.health_rationale_revoke))
                }
            }
        }
    }
}
