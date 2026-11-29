package com.rdagent.assistant.ui.installment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.shell.AnimatedErrorText
import com.rdagent.assistant.ui.shell.AppearanceSaveButton
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.foundationTouchTarget

@Composable
fun GenerateInstallmentsScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: GenerateInstallmentsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
        }
    }
    FoundationScaffold(
        title = stringResource(R.string.installment_generate_title),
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
            Text(
                text = "${stringResource(R.string.installment_account_label)}: ${state.accountNumber}",
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = "${stringResource(R.string.rd_account_customer_label)}: ${state.customerName}",
                style = MaterialTheme.typography.bodyLarge,
            )
            OutlinedTextField(
                value = state.firstNumber,
                onValueChange = viewModel::onFirstNumberChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.installment_number_label)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = state.count,
                onValueChange = viewModel::onCountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.installment_count_label)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = state.intervalMonths,
                onValueChange = viewModel::onIntervalChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.installment_interval_label)) },
                singleLine = true,
            )
            OutlinedTextField(
                value = state.amountRupees,
                onValueChange = viewModel::onAmountChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.installment_amount_label)) },
                singleLine = true,
            )
            InstallmentDateField(
                label = stringResource(R.string.installment_due_label),
                epochDay = state.firstDueEpochDay,
                onDate = viewModel::onDueDateChange,
                modifier = Modifier.fillMaxWidth(),
            )
            AnimatedErrorText(state.error?.let { stringResource(it.message()) })
        }
    }
}

private fun GenerateError.message(): Int {
    return when (this) {
        GenerateError.MissingAccount -> R.string.installment_error_account
        GenerateError.InvalidSeries -> R.string.installment_error_number
        GenerateError.MissingDueDate -> R.string.installment_error_date
        GenerateError.InvalidAmount -> R.string.installment_error_amount
        GenerateError.DuplicateNumber -> R.string.installment_error_duplicate
    }
}
