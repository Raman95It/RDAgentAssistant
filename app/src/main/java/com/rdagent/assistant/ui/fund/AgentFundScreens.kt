package com.rdagent.assistant.ui.fund

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.fund.AgentFundAudit
import com.rdagent.assistant.ui.installment.InstallmentDateField
import com.rdagent.assistant.ui.shell.AnimatedErrorText
import com.rdagent.assistant.ui.shell.AppearanceSaveButton
import com.rdagent.assistant.ui.shell.AppearanceTextAction
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.LoadingOrEmpty
import com.rdagent.assistant.ui.shell.LocalAppearanceNestedScroll
import com.rdagent.assistant.ui.shell.ScaffoldBar
import com.rdagent.assistant.ui.shell.foundationTouchTarget
import com.rdagent.assistant.ui.theme.Appearance
import java.time.Instant
import java.time.LocalDate

@Composable
fun OutstandingFundingsScreen(
    onBack: () -> Unit,
    onRecord: () -> Unit,
    onRecover: () -> Unit,
    onSummary: () -> Unit,
    onHistory: () -> Unit,
    viewModel: OutstandingFundingsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_list_title),
        onBack = onBack,
        bar = ScaffoldBar.Large,
        primaryAction = {
            AppearanceTextAction(
                label = stringResource(R.string.agent_fund_record),
                icon = Icons.Rounded.Add,
                onClick = onRecord,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(LocalAppearanceNestedScroll.current),
            verticalArrangement = Arrangement.spacedBy(Appearance.cardGap),
        ) {
            item {
                DestinationCard(
                    title = stringResource(R.string.agent_fund_recover),
                    icon = Icons.Rounded.Refresh,
                    onClick = onRecover,
                )
            }
            item {
                DestinationCard(
                    title = stringResource(R.string.agent_fund_summary),
                    icon = Icons.Rounded.AccountCircle,
                    onClick = onSummary,
                )
            }
            item {
                DestinationCard(
                    title = stringResource(R.string.agent_fund_history),
                    icon = Icons.AutoMirrored.Rounded.List,
                    onClick = onHistory,
                )
            }
            item {
                LoadingOrEmpty(
                    loaded = state.loaded,
                    isEmpty = state.rows.isEmpty(),
                    emptyMessage = stringResource(R.string.agent_fund_empty),
                    emptyIcon = Icons.Rounded.AccountCircle,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(Appearance.cardGap)) {
                        for (row in state.rows) {
                            DestinationCard(
                                title = "${row.accountNumber} · ${row.customerName}",
                                subtitle = "${row.installmentNumber} · ${LocalDate.ofEpochDay(row.dueEpochDay)} · " +
                                    stringResource(R.string.agent_fund_funded) + " " +
                                    RdInstallment.formatPaise(row.fundedPaise) + " · " +
                                    stringResource(R.string.agent_fund_recovered) + " " +
                                    RdInstallment.formatPaise(row.recoveredPaise) + " · " +
                                    stringResource(R.string.agent_fund_recoverable) + " " +
                                    RdInstallment.formatPaise(row.recoverablePaise),
                                icon = Icons.Rounded.AccountCircle,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AgentFundCustomerPickerScreen(
    onBack: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    viewModel: AgentFundCustomerPickerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(title = stringResource(R.string.agent_fund_history), onBack = onBack) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            items(state.customers, key = { it.id }) { customer ->
                DestinationCard(
                    title = customer.name,
                    subtitle = customer.mobileNumber,
                    icon = Icons.Rounded.Person,
                    onClick = { onOpenCustomer(customer.id) },
                )
            }
        }
    }
}

@Composable
fun AgentFundHistoryScreen(
    onBack: () -> Unit,
    onOpenFunding: (Long) -> Unit,
    onOpenRecovery: (Long) -> Unit,
    viewModel: AgentFundHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(title = stringResource(R.string.agent_fund_history), onBack = onBack) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            val empty = state.history.fundings.isEmpty() && state.history.recoveries.isEmpty()
            LoadingOrEmpty(
                loaded = state.loaded,
                isEmpty = empty,
                emptyMessage = stringResource(R.string.agent_fund_history_empty),
                emptyIcon = Icons.Rounded.AccountCircle,
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.history.fundings, key = { "f${it.id}" }) { funding ->
                        val reversedLabel = stringResource(R.string.agent_fund_reversed)
                        val lines = buildString {
                            for (allocation in funding.allocations) {
                                if (isNotEmpty()) append('\n')
                                append(allocation.accountNumber)
                                append(' ')
                                append(allocation.installmentNumber)
                                append(" · ")
                                append(RdInstallment.formatPaise(allocation.amountPaise))
                                if (allocation.reversedOnEpochDay != null || funding.reversedOnEpochDay != null) {
                                    append(" · ")
                                    append(reversedLabel)
                                }
                            }
                        }
                        DestinationCard(
                            title = "${LocalDate.ofEpochDay(funding.fundedOnEpochDay)} · " +
                                stringResource(R.string.agent_fund_detail),
                            subtitle = lines.ifEmpty { null },
                            icon = Icons.Rounded.AccountCircle,
                            onClick = { onOpenFunding(funding.id) },
                            modifier = Modifier.padding(bottom = Appearance.cardGap),
                        )
                    }
                    items(state.history.recoveries, key = { "r${it.id}" }) { recovery ->
                        val reversedLabel = stringResource(R.string.agent_fund_reversed)
                        val lines = buildString {
                            for (allocation in recovery.allocations) {
                                if (isNotEmpty()) append('\n')
                                append(allocation.accountNumber)
                                append(' ')
                                append(allocation.installmentNumber)
                                append(" · ")
                                append(RdInstallment.formatPaise(allocation.amountPaise))
                                if (allocation.reversedOnEpochDay != null || recovery.reversedOnEpochDay != null) {
                                    append(" · ")
                                    append(reversedLabel)
                                }
                            }
                        }
                        DestinationCard(
                            title = "${LocalDate.ofEpochDay(recovery.recoveredOnEpochDay)} · " +
                                stringResource(R.string.agent_fund_recovery_detail),
                            subtitle = lines.ifEmpty { null },
                            icon = Icons.Rounded.Refresh,
                            onClick = { onOpenRecovery(recovery.id) },
                            modifier = Modifier.padding(bottom = Appearance.cardGap),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecordFundingScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecordFundingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_record_title),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item {
                CustomerChoice(state.customers, state.customerId, viewModel::onCustomer)
                InstallmentDateField(stringResource(R.string.agent_fund_date), state.fundedOnEpochDay, viewModel::onDate)
            }
            items(state.lines, key = { it.installmentId }) { line ->
                ListItem(
                    headlineContent = { Text("${line.accountNumber} ${line.installmentNumber}") },
                    supportingContent = {
                        OutlinedTextField(
                            value = line.amountRupees,
                            onValueChange = { viewModel.onAmount(line.installmentId, it) },
                            label = { Text(stringResource(R.string.agent_fund_amount)) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            }
            item { FundErrorText(state.error) }
        }
    }
}

@Composable
fun RecordRecoveryScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecordRecoveryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_recover_title),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item {
                CustomerChoice(state.customers, state.customerId, viewModel::onCustomer)
                InstallmentDateField(stringResource(R.string.agent_fund_date), state.recoveredOnEpochDay, viewModel::onDate)
            }
            items(state.lines, key = { it.fundingAllocationId }) { line ->
                ListItem(
                    headlineContent = { Text("${line.accountNumber} ${line.installmentNumber}") },
                    supportingContent = {
                        Column {
                            Text(stringResource(R.string.agent_fund_recoverable) + " " + RdInstallment.formatPaise(line.recoverablePaise))
                            OutlinedTextField(
                                value = line.amountRupees,
                                onValueChange = { viewModel.onAmount(line.fundingAllocationId, it) },
                                label = { Text(stringResource(R.string.agent_fund_amount)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                )
            }
            item { FundErrorText(state.error) }
        }
    }
}

@Composable
fun AgentFundSummaryScreen(
    onBack: () -> Unit,
    viewModel: AgentFundSummaryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(title = stringResource(R.string.agent_fund_summary), onBack = onBack) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item {
                InstallmentDateField(stringResource(R.string.agent_fund_date), state.epochDay, viewModel::onDate)
                Text(stringResource(R.string.agent_fund_summary_day), modifier = Modifier.padding(16.dp))
            }
            item { SummaryLine(R.string.agent_fund_summary_funded, state.summary.day.fundedPaise) }
            item { SummaryLine(R.string.agent_fund_summary_recovered, state.summary.day.recoveredPaise) }
            item { SummaryLine(R.string.agent_fund_summary_reversed, state.summary.day.reversedPaise) }
            item { Text(stringResource(R.string.agent_fund_summary_month), modifier = Modifier.padding(16.dp)) }
            item { SummaryLine(R.string.agent_fund_summary_funded, state.summary.month.fundedPaise) }
            item { SummaryLine(R.string.agent_fund_summary_recovered, state.summary.month.recoveredPaise) }
            item { SummaryLine(R.string.agent_fund_summary_reversed, state.summary.month.reversedPaise) }
        }
    }
}

@Composable
fun FundingDetailScreen(
    onBack: () -> Unit,
    onCorrect: (Long) -> Unit,
    viewModel: FundingDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shown = state.funding
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_detail),
        onBack = onBack,
        primaryAction = {
            if (shown != null) {
                AppearanceTextAction(
                    label = stringResource(R.string.agent_fund_correct),
                    icon = Icons.Rounded.Edit,
                    onClick = { onCorrect(shown.id) },
                )
            }
        },
    ) { innerPadding ->
        if (shown != null) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                items(shown.allocations, key = { it.id }) { allocation ->
                    ListItem(
                        headlineContent = { Text("${allocation.accountNumber} ${allocation.installmentNumber}") },
                        supportingContent = { Text(RdInstallment.formatPaise(allocation.amountPaise)) },
                        trailingContent = {
                            if (allocation.reversedOnEpochDay == null) {
                                TextButton(
                                    onClick = { viewModel.reverseAllocation(allocation.id) },
                                    shape = Appearance.controlShape,
                                ) {
                                    Text(stringResource(R.string.agent_fund_reverse))
                                }
                            }
                        },
                    )
                }
                item {
                    TextButton(
                        onClick = viewModel::reverseFunding,
                        modifier = Modifier.padding(16.dp),
                        shape = Appearance.controlShape,
                    ) {
                        Text(stringResource(R.string.agent_fund_reverse))
                    }
                    FundErrorText(state.error)
                    Text(stringResource(R.string.agent_fund_audit_title), modifier = Modifier.padding(16.dp))
                }
                if (state.audits.isEmpty()) {
                    item { Text(stringResource(R.string.agent_fund_audit_empty), modifier = Modifier.padding(16.dp)) }
                }
                items(state.audits, key = { it.id }) { audit -> AuditRow(audit) }
            }
        }
    }
}

@Composable
fun RecoveryDetailScreen(
    onBack: () -> Unit,
    onCorrect: (Long) -> Unit,
    viewModel: RecoveryDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val shown = state.recovery
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_recovery_detail),
        onBack = onBack,
        primaryAction = {
            if (shown != null) {
                AppearanceTextAction(
                    label = stringResource(R.string.agent_fund_correct),
                    icon = Icons.Rounded.Edit,
                    onClick = { onCorrect(shown.id) },
                )
            }
        },
    ) { innerPadding ->
        if (shown != null) {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                items(shown.allocations, key = { it.id }) { allocation ->
                    ListItem(
                        headlineContent = { Text("${allocation.accountNumber} ${allocation.installmentNumber}") },
                        supportingContent = { Text(RdInstallment.formatPaise(allocation.amountPaise)) },
                        trailingContent = {
                            if (allocation.reversedOnEpochDay == null) {
                                TextButton(
                                    onClick = { viewModel.reverseAllocation(allocation.id) },
                                    shape = Appearance.controlShape,
                                ) {
                                    Text(stringResource(R.string.agent_fund_reverse))
                                }
                            }
                        },
                    )
                }
                item {
                    TextButton(
                        onClick = viewModel::reverseRecovery,
                        modifier = Modifier.padding(16.dp),
                        shape = Appearance.controlShape,
                    ) {
                        Text(stringResource(R.string.agent_fund_reverse))
                    }
                    Text(stringResource(R.string.agent_fund_audit_title), modifier = Modifier.padding(16.dp))
                }
                items(state.audits, key = { it.id }) { audit -> AuditRow(audit) }
            }
        }
    }
}

@Composable
fun CorrectFundingScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CorrectFundingViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_correct),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item { InstallmentDateField(stringResource(R.string.agent_fund_date), state.fundedOnEpochDay, viewModel::onDate) }
            items(state.lines, key = { it.installmentId }) { line ->
                OutlinedTextField(
                    value = line.amountRupees,
                    onValueChange = { viewModel.onAmount(line.installmentId, it) },
                    label = { Text("${line.accountNumber} ${line.installmentNumber}") },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
            item { FundErrorText(state.error) }
        }
    }
}

@Composable
fun CorrectRecoveryScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CorrectRecoveryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) onSaved()
    }
    FoundationScaffold(
        title = stringResource(R.string.agent_fund_correct),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item {
                InstallmentDateField(
                    stringResource(R.string.agent_fund_date),
                    state.recoveredOnEpochDay,
                    viewModel::onDate,
                )
            }
            items(state.lines, key = { it.fundingAllocationId }) { line ->
                OutlinedTextField(
                    value = line.amountRupees,
                    onValueChange = { viewModel.onAmount(line.fundingAllocationId, it) },
                    label = { Text("${line.accountNumber} ${line.installmentNumber}") },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
            item { FundErrorText(state.error) }
        }
    }
}

@Composable
private fun CustomerChoice(customers: List<Customer>, selectedId: Long?, onCustomer: (Long) -> Unit) {
    var open by remember { mutableStateOf(false) }
    val selected = customers.firstOrNull { it.id == selectedId }
    Column {
        OutlinedTextField(
            value = selected?.name.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.agent_fund_customer)) },
            trailingIcon = {
                IconButton(onClick = { open = true }) {
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = null)
                }
            },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            for (customer in customers) {
                DropdownMenuItem(
                    text = { Text(customer.name) },
                    onClick = {
                        open = false
                        onCustomer(customer.id)
                    },
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(label: Int, paise: Long) {
    ListItem(
        headlineContent = { Text(stringResource(label)) },
        supportingContent = { Text(RdInstallment.formatPaise(paise)) },
    )
}

@Composable
private fun AuditRow(audit: AgentFundAudit) {
    ListItem(
        headlineContent = {
            Text(
                RdInstallment.formatPaise(audit.previousAmountPaise) + " → " +
                    RdInstallment.formatPaise(audit.newAmountPaise),
            )
        },
        supportingContent = { Text(Instant.ofEpochMilli(audit.changedAtEpochMillis).toString()) },
    )
}

@Composable
private fun FundErrorText(error: AgentFundError?) {
    val message = when (error) {
        null -> null
        AgentFundError.MissingCustomer -> stringResource(R.string.agent_fund_error_customer)
        AgentFundError.NoInstallment -> stringResource(R.string.agent_fund_error_installment)
        AgentFundError.NoAllocation -> stringResource(R.string.agent_fund_error_allocation)
        AgentFundError.InvalidAmount -> stringResource(R.string.agent_fund_error_amount)
        AgentFundError.AboveRecoverable -> stringResource(R.string.agent_fund_error_recoverable)
        AgentFundError.BelowRecovered -> stringResource(R.string.agent_fund_error_below)
        AgentFundError.StillRecovered -> stringResource(R.string.agent_fund_error_recovered)
    }
    AnimatedErrorText(message)
}
