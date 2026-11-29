package com.rdagent.assistant.ui.installment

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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.installment.amountRupees
import com.rdagent.assistant.ui.shell.FoundationScaffold
import java.time.Instant
import java.time.LocalDate

@Composable
fun InstallmentDetailScreen(
    onBack: () -> Unit,
    onCorrect: (Long) -> Unit,
    viewModel: InstallmentDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val installment = state.installment
    FoundationScaffold(
        title = stringResource(R.string.installment_detail_title),
        onBack = onBack,
        primaryAction = installment?.let { shown ->
            {
                IconButton(onClick = { onCorrect(shown.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.installment_correct),
                    )
                }
            }
        },
    ) { innerPadding ->
        if (installment != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            ) {
                DetailRow(stringResource(R.string.rd_account_local_id_label), installment.id.toString())
                DetailRow(stringResource(R.string.installment_number_label), installment.installmentNumber.toString())
                DetailRow(stringResource(R.string.installment_account_label), installment.accountNumber)
                DetailRow(stringResource(R.string.rd_account_customer_label), installment.customerName)
                DetailRow(stringResource(R.string.installment_due_label), LocalDate.ofEpochDay(installment.dueEpochDay).toString())
                DetailRow(stringResource(R.string.installment_amount_label), installment.amountRupees())
                DetailRow(stringResource(R.string.rd_account_status_label), stringResource(installment.status.label()))
                Text(
                    text = stringResource(R.string.installment_audit_title),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
                if (state.corrections.isEmpty()) {
                    Text(
                        text = stringResource(R.string.installment_audit_empty),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                    )
                } else {
                    state.corrections.forEach { correction ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    "${RdInstallment.formatPaise(correction.previousAmountPaise)} → " +
                                        RdInstallment.formatPaise(correction.newAmountPaise),
                                )
                            },
                            supportingContent = {
                                Text(Instant.ofEpochMilli(correction.changedAtEpochMillis).toString())
                            },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = { Text(value) },
    )
}
