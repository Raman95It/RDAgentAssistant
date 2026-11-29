package com.rdagent.assistant.ui.installment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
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
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.installment.BulkAccountLine
import com.rdagent.assistant.ui.shell.AppearanceSaveButton
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.foundationTouchTarget
import java.time.LocalDate
import java.time.Month
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun BulkInstallmentScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: BulkInstallmentViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
        }
    }
    FoundationScaffold(
        title = stringResource(R.string.bulk_installment_title),
        onBack = onBack,
        primaryAction = if (state.canConfirm) {
            {
                AppearanceSaveButton(onClick = viewModel::confirm)
            }
        } else {
            null
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = state.year,
                onValueChange = viewModel::onYearChange,
                label = { Text(stringResource(R.string.bulk_installment_year)) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            MonthField(
                month = state.month,
                onMonthChange = viewModel::onMonthChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            )
            val preview = state.preview
            when {
                state.invalid -> Message(R.string.bulk_installment_invalid)
                preview == null -> Unit
                preview.runExists -> Message(R.string.bulk_installment_already)
                preview.accounts.isEmpty() -> Message(R.string.bulk_installment_empty)
                preview.accounts.none { it.included } -> Message(R.string.bulk_installment_nothing)
            }
            if (preview != null && preview.accounts.isNotEmpty()) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(preview.accounts, key = { it.accountId }) { line ->
                        AccountLine(line)
                    }
                }
            }
        }
    }
}

@Composable
private fun AccountLine(line: BulkAccountLine) {
    ListItem(
        headlineContent = { Text("${line.accountNumber} · ${line.customerName}") },
        supportingContent = {
            Text(
                "${line.nextNumber} · ${RdInstallment.formatPaise(line.amountPaise)} · " +
                    LocalDate.ofEpochDay(line.dueEpochDay),
            )
        },
        trailingContent = {
            Text(
                stringResource(
                    if (line.included) {
                        R.string.bulk_installment_included
                    } else {
                        R.string.bulk_installment_skipped
                    },
                ),
            )
        },
    )
}

@Composable
private fun MonthField(
    month: Int,
    onMonthChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        OutlinedTextField(
            value = monthName(month),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.bulk_installment_month)) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(
                        Icons.Rounded.ArrowDropDown,
                        contentDescription = stringResource(R.string.bulk_installment_month),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            (1..12).forEach { option ->
                DropdownMenuItem(
                    text = { Text(monthName(option)) },
                    onClick = {
                        expanded = false
                        onMonthChange(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun Message(text: Int) {
    Text(
        text = stringResource(text),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
    )
}

private fun monthName(month: Int): String {
    return Month.of(month).getDisplayName(TextStyle.FULL_STANDALONE, Locale.getDefault())
}
