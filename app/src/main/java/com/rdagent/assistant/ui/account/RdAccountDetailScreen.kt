package com.rdagent.assistant.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.account.RdAccount
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.foundationTouchTarget
import com.rdagent.assistant.ui.theme.Appearance
import java.time.LocalDate

@Composable
fun RdAccountDetailScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onOpenHistory: (Long) -> Unit,
    onGenerateInstallments: (Long) -> Unit,
    viewModel: RdAccountDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val account = state.account
    FoundationScaffold(
        title = stringResource(R.string.rd_account_detail_title),
        onBack = onBack,
        primaryAction = account?.let { shown ->
            {
                IconButton(onClick = { onEdit(shown.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.customer_edit),
                    )
                }
            }
        },
    ) { innerPadding ->
        if (account != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            ) {
                AccountRow(stringResource(R.string.rd_account_local_id_label), account.id.toString())
                AccountRow(stringResource(R.string.rd_account_number_label), account.accountNumber)
                AccountRow(stringResource(R.string.rd_account_customer_label), account.customerName)
                AccountRow(
                    stringResource(R.string.rd_account_installment_label),
                    RdInstallment.formatPaise(account.installmentPaise),
                )
                AccountRow(stringResource(R.string.rd_account_opening_label), account.openingEpochDay.asDate())
                AccountRow(stringResource(R.string.rd_account_maturity_label), account.maturityEpochDay.asDate())
                AccountRow(stringResource(R.string.rd_account_rate_label), account.interestRate.orEmpty())
                AccountRow(stringResource(R.string.rd_account_status_label), stringResource(account.status.label()))
                TextButton(
                    onClick = { onOpenHistory(account.id) },
                    modifier = Modifier.foundationTouchTarget(),
                    shape = Appearance.controlShape,
                ) {
                    Text(stringResource(R.string.installment_history_title))
                }
                TextButton(
                    onClick = { onGenerateInstallments(account.id) },
                    modifier = Modifier.foundationTouchTarget(),
                    shape = Appearance.controlShape,
                ) {
                    Text(stringResource(R.string.installment_generate))
                }
            }
        }
    }
}

@Composable
private fun AccountRow(label: String, value: String) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = if (value.isBlank()) null else { { Text(value) } },
    )
}

private fun Long?.asDate(): String {
    return this?.let { LocalDate.ofEpochDay(it).toString() }.orEmpty()
}
