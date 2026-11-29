package com.rdagent.assistant.ui.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.ui.installment.InstallmentDateField
import com.rdagent.assistant.ui.shell.AnimatedErrorText
import com.rdagent.assistant.ui.shell.AppearanceSaveButton
import com.rdagent.assistant.ui.shell.FoundationScaffold

@Composable
fun RdAccountEditorScreen(
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    viewModel: RdAccountEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.savedId) {
        state.savedId?.let(onSaved)
    }
    FoundationScaffold(
        title = stringResource(
            if (state.showsReadOnlyId) R.string.customer_edit else R.string.rd_account_add,
        ),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.showsReadOnlyId) {
                Text(
                    text = "${stringResource(R.string.rd_account_local_id_label)}: ${state.accountId}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            if (state.customerFixed) {
                Text(
                    text = "${stringResource(R.string.rd_account_customer_label)}: ${state.customerName}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            } else {
                CustomerMenu(
                    customers = state.customers,
                    selectedName = state.customerName,
                    onSelected = viewModel::onCustomerChange,
                )
            }
            OutlinedTextField(
                value = state.accountNumber,
                onValueChange = viewModel::onAccountNumberChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.rd_account_number_label)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = state.installmentRupees,
                onValueChange = viewModel::onInstallmentChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.rd_account_installment_label)) },
                singleLine = true,
            )
            InstallmentDateField(
                label = stringResource(R.string.rd_account_opening_label),
                epochDay = state.openingEpochDay,
                onDate = viewModel::onOpeningDateChange,
                modifier = Modifier.fillMaxWidth(),
            )
            InstallmentDateField(
                label = stringResource(R.string.rd_account_maturity_label),
                epochDay = state.maturityEpochDay,
                onDate = viewModel::onMaturityDateChange,
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = state.interestRate,
                onValueChange = viewModel::onInterestRateChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.rd_account_rate_label)) },
                singleLine = true,
            )
            StatusMenu(status = state.status, onStatus = viewModel::onStatusChange)
            val error = state.error
            AnimatedErrorText(
                when (error) {
                    null -> null
                    RdEditorError.MissingAccountNumber -> stringResource(R.string.rd_account_error_number)
                    RdEditorError.MissingCustomer -> stringResource(R.string.rd_account_error_customer)
                    RdEditorError.DuplicateAccountNumber -> stringResource(R.string.rd_account_error_duplicate)
                    RdEditorError.InvalidInstallment -> stringResource(R.string.rd_account_error_installment)
                },
            )
        }
    }
}

@Composable
private fun CustomerMenu(
    customers: List<CustomerChoice>,
    selectedName: String,
    onSelected: (Long) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedTextField(
            value = selectedName,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.rd_account_choose_customer)) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = stringResource(R.string.rd_account_choose_customer))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            customers.forEach { customer ->
                DropdownMenuItem(
                    text = { Text(customer.name) },
                    onClick = {
                        expanded = false
                        onSelected(customer.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun StatusMenu(
    status: RdAccountStatus,
    onStatus: (RdAccountStatus) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        OutlinedTextField(
            value = stringResource(status.label()),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.rd_account_status_label)) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = stringResource(R.string.rd_account_status_label))
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RdAccountStatus.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label())) },
                    onClick = {
                        expanded = false
                        onStatus(option)
                    },
                )
            }
        }
    }
}
