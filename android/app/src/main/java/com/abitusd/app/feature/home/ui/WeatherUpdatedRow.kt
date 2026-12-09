package com.abitusd.app.feature.home.ui

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppSizes
import com.abitusd.app.core.designsystem.theme.AppTheme
import java.time.LocalTime

/** Last update time of the weather with a refresh button; the button turns into a spinner while reading. */
@Composable
fun WeatherUpdatedRow(
    updatedAt: LocalTime?,
    busy: Boolean,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.colors
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            updatedAt?.let { stringResource(R.string.home_weather_updated, "%02d:%02d".format(it.hour, it.minute)) }.orEmpty(),
            style = AppTheme.typography.caption,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f),
        )
        if (busy) {
            CircularProgressIndicator(
                modifier = Modifier.size(SPIN_SIZE.dp),
                strokeWidth = SPIN_STROKE.dp,
                color = colors.primary,
            )
        } else {
            IconButton(onClick = onRefresh, modifier = Modifier.size(AppSizes.touchTarget)) {
                Icon(
                    painterResource(AppIcons.Sync),
                    contentDescription = stringResource(R.string.home_weather_refresh),
                    tint = colors.primary,
                )
            }
        }
    }
}

private const val SPIN_SIZE = 20
private const val SPIN_STROKE = 2
