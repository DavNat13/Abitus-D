package com.abitusd.app.feature.progress.ui.body

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import com.abitusd.app.R
import com.abitusd.app.core.designsystem.component.GroupDivider
import com.abitusd.app.core.designsystem.component.GroupList
import com.abitusd.app.core.designsystem.component.GroupRow
import com.abitusd.app.core.designsystem.component.InfoPill
import com.abitusd.app.core.designsystem.component.SectionTitle
import com.abitusd.app.core.designsystem.icon.AppIcons
import com.abitusd.app.core.designsystem.theme.AppTheme
import com.abitusd.app.feature.progress.domain.Balance
import com.abitusd.app.feature.progress.domain.BalanceKind

/** Push against pull, upper against lower and two classic pairs, always with both figures. */
@Composable
internal fun BalanceCard(s: BodyState) {
    val locale = LocalConfiguration.current.locales[0]
    val pairs =
        remember(
            s.byKey,
        ) { Balance.pairs(s.byKey.mapKeys { it.key.removePrefix("svg_") }.mapValues { it.value.perWeek }) }
    SectionTitle(stringResource(R.string.balance_title))
    GroupList {
        pairs.forEachIndexed { i, p ->
            if (i > 0) GroupDivider()
            val (title, left, right) = LABELS.getValue(p.kind)
            GroupRow(
                stringResource(title),
                supporting =
                    stringResource(
                        R.string.balance_line,
                        stringResource(left),
                        String.format(locale, "%.1f", p.left),
                        stringResource(right),
                        String.format(locale, "%.1f", p.right),
                    ),
                icon = if (p.alert) AppIcons.Error else AppIcons.Check,
                trailing = { if (p.alert) InfoPill(stringResource(R.string.balance_alert)) },
            )
        }
    }
    Text(
        stringResource(R.string.balance_note, Balance.RATIO.toString().replace('.', ','), Balance.MIN_SETS.toInt()),
        style = AppTheme.typography.caption,
        color = AppTheme.colors.textSecondary,
    )
}

private val LABELS =
    mapOf(
        BalanceKind.PUSH_PULL to Triple(R.string.balance_push_pull, R.string.balance_push, R.string.balance_pull),
        BalanceKind.UPPER_LOWER to Triple(R.string.balance_upper_lower, R.string.balance_upper, R.string.balance_lower),
        BalanceKind.CHEST_BACK to Triple(R.string.balance_chest_back, R.string.balance_chest, R.string.balance_back),
        BalanceKind.QUADS_HAMSTRINGS to
            Triple(R.string.balance_quads_hams, R.string.balance_quads, R.string.balance_hams),
    )
