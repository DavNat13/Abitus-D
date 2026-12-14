package com.abitusd.app.core.update

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.CompactTextButton
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.icon.AppIcons
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UpdateViewModel
    @Inject
    constructor(
        @param:ApplicationContext private val context: Context,
        private val checker: UpdateChecker,
    ) : ViewModel() {
        val update = checker.update
        val crash = MutableStateFlow(CrashLog.read(context))

        fun check() = viewModelScope.launch { checker.check() }

        fun clearCrash() {
            CrashLog.clear(context)
            crash.value = null
        }
    }

/** Row shown when a newer version is published; opens its release page to download the APK. */
@Composable
fun UpdateRow(viewModel: UpdateViewModel = hiltViewModel()) {
    val update by viewModel.update.collectAsStateWithLifecycle()
    val context = LocalContext.current
    LaunchedEffect(Unit) { viewModel.check() }
    val available = update ?: return
    GroupList {
        GroupRow(
            stringResource(R.string.update_title, available.version),
            supporting = stringResource(R.string.update_note),
            icon = AppIcons.Sync,
            onClick = { open(context, downloadPage(available)) },
        )
    }
}

/** Last error report, if any: share it with support by email or delete it. */
@Composable
fun CrashRow(viewModel: UpdateViewModel = hiltViewModel()) {
    val crash by viewModel.crash.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val report = crash ?: return
    val support = stringResource(R.string.about_support_email)
    val subject = stringResource(R.string.crash_subject)
    GroupList {
        GroupRow(
            stringResource(R.string.crash_title),
            supporting = stringResource(R.string.crash_note),
            icon = AppIcons.Error,
            onClick = {
                val mail =
                    Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:$support"))
                        .putExtra(Intent.EXTRA_SUBJECT, subject)
                        .putExtra(Intent.EXTRA_TEXT, report)
                context.startActivity(mail)
            },
        )
        GroupDivider()
        GroupRow(stringResource(R.string.crash_delete), icon = AppIcons.Delete) {
            CompactTextButton(stringResource(R.string.crash_delete_action), viewModel::clearCrash)
        }
    }
}

private fun open(
    context: Context,
    url: String,
) = context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
