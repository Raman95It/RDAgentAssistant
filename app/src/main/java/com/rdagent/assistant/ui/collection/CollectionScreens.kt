package com.rdagent.assistant.ui.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.automirrored.rounded.List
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
import com.rdagent.assistant.domain.collection.PaymentMode
import com.rdagent.assistant.domain.customer.Customer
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
fun OutstandingCollectionsScreen(
    onBack: () -> Unit,
    onRecord: () -> Unit,
    onSummary: () -> Unit,
    onAddMode: () -> Unit,
    onHistory: () -> Unit,
    viewModel: OutstandingCollectionsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.collection_list_title),
        onBack = onBack,
        bar = ScaffoldBar.Large,
        primaryAction = {
            AppearanceTextAction(
                label = stringResource(R.string.collection_record),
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
                    title = stringResource(R.string.collection_summary),
                    icon = Icons.AutoMirrored.Rounded.List,
                    onClick = onSummary,
                )
            }
            item {
                DestinationCard(
                    title = stringResource(R.string.collection_mode_add),
                    icon = Icons.Rounded.Add,
                    onClick = onAddMode,
                )
            }
            item {
                DestinationCard(
                    title = stringResource(R.string.collection_history),
                    icon = Icons.AutoMirrored.Rounded.List,
                    onClick = onHistory,
                )
            }
            item {
                LoadingOrEmpty(
                    loaded = state.loaded,
                    isEmpty = state.rows.isEmpty(),
                    emptyMessage = stringResource(R.string.collection_empty),
                    emptyIcon = Icons.AutoMirrored.Rounded.List,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(Appearance.cardGap)) {
                        for (row in state.rows) {
                            DestinationCard(
                                title = "${row.accountNumber} · ${row.customerName}",
                                subtitle = "${row.installmentNumber} · ${LocalDate.ofEpochDay(row.dueEpochDay)} · " +
                                    stringResource(R.string.installment_amount_label) + " " +
                                    RdInstallment.formatPaise(row.amountPaise) + " · " +
                                    stringResource(R.string.collection_collected) + " " +
                                    RdInstallment.formatPaise(row.collectedPaise) + " · " +
                                    stringResource(R.string.collection_outstanding) + " " +
                                    RdInstallment.formatPaise(row.outstandingPaise),
                                icon = Icons.AutoMirrored.Rounded.List,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CollectionCustomerPickerScreen(
    onBack: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    viewModel: CollectionCustomerPickerViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.collection_history),
        onBack = onBack,
    ) { innerPadding ->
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
fun CollectionHistoryScreen(
    onBack: () -> Unit,
    onOpenCollection: (Long) -> Unit,
    viewModel: CollectionHistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.collection_history),
        onBack = onBack,
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            LoadingOrEmpty(
                loaded = state.loaded,
                isEmpty = state.rows.isEmpty(),
                emptyMessage = stringResource(R.string.collection_history_empty),
                emptyIcon = Icons.AutoMirrored.Rounded.List,
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.rows, key = { it.id }) { collection ->
                        val advanceLabel = stringResource(R.string.collection_advance)
                        val reversedLabel = stringResource(R.string.collection_reversed)
                        val referenceLabel = stringResource(R.string.collection_reference)
                        val lines = buildString {
                            append(referenceLabel)
                            append(' ')
                            append(collection.referenceNumber.orEmpty())
                            for (allocation in collection.allocations) {
                                append('\n')
                                append(allocation.accountNumber)
                                append(' ')
                                append(allocation.installmentNumber)
                                append(" · ")
                                append(RdInstallment.formatPaise(allocation.amountPaise))
                                if (allocation.isAdvance(collection.collectedOnEpochDay)) {
                                    append(" · ")
                                    append(advanceLabel)
                                }
                                if (allocation.reversedOnEpochDay != null || collection.reversedOnEpochDay != null) {
                                    append(" · ")
                                    append(reversedLabel)
                                }
                            }
                        }
                        DestinationCard(
                            title = "${LocalDate.ofEpochDay(collection.collectedOnEpochDay)} · ${collection.modeName}",
                            subtitle = lines,
                            icon = Icons.AutoMirrored.Rounded.List,
                            onClick = { onOpenCollection(collection.id) },
                            modifier = Modifier.padding(bottom = Appearance.cardGap),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RecordCollectionScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: RecordCollectionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
        }
    }
    FoundationScaffold(
        title = stringResource(R.string.collection_record_title),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item {
                val customers = mutableListOf<Pair<Long, String>>()
                for (customer in state.customers) {
                    customers += customer.id to customer.name
                }
                ChoiceField(
                    label = stringResource(R.string.collection_customer),
                    value = state.customers.firstOrNull { it.id == state.customerId }?.name.orEmpty(),
                    options = customers,
                    onSelect = viewModel::onCustomer,
                )
            }
            item {
                InstallmentDateField(
                    label = stringResource(R.string.collection_date),
                    epochDay = state.collectedOnEpochDay,
                    onDate = viewModel::onDate,
                )
            }
            item {
                val modes = mutableListOf<Pair<Long, String>>()
                for (mode in state.modes) {
                    modes += mode.id to mode.nameLabel()
                }
                ChoiceField(
                    label = stringResource(R.string.collection_mode),
                    value = state.modes.firstOrNull { it.id == state.modeId }?.nameLabel().orEmpty(),
                    options = modes,
                    onSelect = viewModel::onMode,
                )
            }
            item {
                OutlinedTextField(
                    value = state.reference,
                    onValueChange = viewModel::onReference,
                    label = { Text(stringResource(R.string.collection_reference)) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
            items(state.lines, key = { it.installmentId }) { line ->
                ListItem(
                    headlineContent = { Text("${line.accountNumber} · ${line.installmentNumber}") },
                    supportingContent = {
                        Column {
                            Text(
                                "${LocalDate.ofEpochDay(line.dueEpochDay)} · " +
                                    stringResource(R.string.collection_outstanding) + " " +
                                    RdInstallment.formatPaise(line.outstandingPaise),
                            )
                            OutlinedTextField(
                                value = line.amountRupees,
                                onValueChange = { viewModel.onAmount(line.installmentId, it) },
                                label = { Text(stringResource(R.string.collection_amount)) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                )
            }
            item {
                AnimatedErrorText(state.error?.let { stringResource(it.message()) })
            }
        }
    }
}

@Composable
fun AddPaymentModeScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: AddPaymentModeViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
        }
    }
    FoundationScaffold(
        title = stringResource(R.string.collection_mode_title),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onName,
                label = { Text(stringResource(R.string.collection_mode_name)) },
                modifier = Modifier.fillMaxWidth().padding(16.dp),
            )
            AnimatedErrorText(
                if (state.error == AddModeError.DuplicateName || state.error == AddModeError.InvalidName) {
                    stringResource(R.string.collection_error_mode)
                } else {
                    null
                },
            )
        }
    }
}

@Composable
fun DailyCollectionSummaryScreen(
    onBack: () -> Unit,
    viewModel: DailyCollectionSummaryViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.collection_summary),
        onBack = onBack,
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            InstallmentDateField(
                label = stringResource(R.string.collection_date),
                epochDay = state.epochDay,
                onDate = viewModel::onDate,
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.collection_summary_collected)) },
                supportingContent = { Text(RdInstallment.formatPaise(state.collectedPaise)) },
            )
            ListItem(
                headlineContent = { Text(stringResource(R.string.collection_summary_reversed)) },
                supportingContent = { Text(RdInstallment.formatPaise(state.reversedPaise)) },
            )
        }
    }
}

@Composable
fun CollectionDetailScreen(
    onBack: () -> Unit,
    onCorrect: (Long) -> Unit,
    viewModel: CollectionDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val collection = state.collection
    FoundationScaffold(
        title = stringResource(R.string.collection_detail),
        onBack = onBack,
        primaryAction = collection?.let { shown ->
            {
                TextButton(
                    onClick = { onCorrect(shown.id) },
                    modifier = Modifier.foundationTouchTarget(),
                    shape = Appearance.controlShape,
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = null)
                    Spacer(Modifier.width(Appearance.relatedGap))
                    Text(stringResource(R.string.collection_correct))
                }
            }
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            if (collection != null) {
                item {
                    ListItem(
                        headlineContent = {
                            Text("${LocalDate.ofEpochDay(collection.collectedOnEpochDay)} · ${collection.modeName}")
                        },
                        supportingContent = { Text(collection.referenceNumber.orEmpty()) },
                    )
                }
                items(collection.allocations, key = { it.id }) { allocation ->
                    val advance = if (allocation.isAdvance(collection.collectedOnEpochDay)) {
                        stringResource(R.string.collection_advance)
                    } else {
                        ""
                    }
                    ListItem(
                        headlineContent = {
                            Text("${allocation.accountNumber} ${allocation.installmentNumber} $advance")
                        },
                        supportingContent = { Text(RdInstallment.formatPaise(allocation.amountPaise)) },
                        trailingContent = {
                            if (allocation.reversedOnEpochDay == null) {
                                TextButton(
                                    onClick = { viewModel.reverseAllocation(allocation.id) },
                                    shape = Appearance.controlShape,
                                ) {
                                    Text(stringResource(R.string.collection_reverse))
                                }
                            }
                        },
                    )
                }
                item {
                    TextButton(
                        onClick = viewModel::reverseCollection,
                        modifier = Modifier.padding(16.dp),
                        shape = Appearance.controlShape,
                    ) {
                        Text(stringResource(R.string.collection_reverse))
                    }
                }
            }
            item { Text(stringResource(R.string.collection_audit_title), modifier = Modifier.padding(16.dp)) }
            if (state.audits.isEmpty()) {
                item { Text(stringResource(R.string.collection_audit_empty), modifier = Modifier.padding(16.dp)) }
            }
            items(state.audits, key = { it.id }) { audit ->
                ListItem(
                    headlineContent = {
                        Text(
                            "${RdInstallment.formatPaise(audit.previousAmountPaise)} → " +
                                RdInstallment.formatPaise(audit.newAmountPaise),
                        )
                    },
                    supportingContent = {
                        Text(Instant.ofEpochMilli(audit.changedAtEpochMillis).toString())
                    },
                )
            }
        }
    }
}

@Composable
fun CorrectCollectionScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: CorrectCollectionViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(state.saved) {
        if (state.saved) {
            onSaved()
        }
    }
    FoundationScaffold(
        title = stringResource(R.string.collection_correct),
        onBack = onBack,
        primaryAction = {
            AppearanceSaveButton(onClick = viewModel::save)
        },
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            item {
                InstallmentDateField(
                    label = stringResource(R.string.collection_date),
                    epochDay = state.collectedOnEpochDay,
                    onDate = viewModel::onDate,
                )
            }
            item {
                val modes = mutableListOf<Pair<Long, String>>()
                for (mode in state.modes) {
                    modes += mode.id to mode.nameLabel()
                }
                ChoiceField(
                    label = stringResource(R.string.collection_mode),
                    value = state.modes.firstOrNull { it.id == state.modeId }?.nameLabel().orEmpty(),
                    options = modes,
                    onSelect = viewModel::onMode,
                )
            }
            item {
                OutlinedTextField(
                    value = state.reference,
                    onValueChange = viewModel::onReference,
                    label = { Text(stringResource(R.string.collection_reference)) },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                )
            }
            items(state.amounts.keys.toList()) { allocationId ->
                ListItem(
                    headlineContent = { Text(state.labels[allocationId].orEmpty()) },
                    supportingContent = {
                        OutlinedTextField(
                            value = state.amounts[allocationId].orEmpty(),
                            onValueChange = { viewModel.onAmount(allocationId, it) },
                            label = { Text(stringResource(R.string.collection_amount)) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                )
            }
            item {
                AnimatedErrorText(state.error?.let { stringResource(it.message()) })
            }
        }
    }
}

@Composable
private fun ChoiceField(
    label: String,
    value: String,
    options: List<Pair<Long, String>>,
    onSelect: (Long) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = value,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { open = true }) {
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = label)
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        open = false
                        onSelect(id)
                    },
                )
            }
        }
    }
}

@Composable
private fun PaymentMode.nameLabel(): String {
    return when (name) {
        "Cash" -> stringResource(R.string.collection_mode_cash)
        "UPI" -> stringResource(R.string.collection_mode_upi)
        "Bank Transfer" -> stringResource(R.string.collection_mode_bank)
        else -> name
    }
}

private fun RecordCollectionError.message(): Int {
    return when (this) {
        RecordCollectionError.MissingCustomer -> R.string.collection_error_customer
        RecordCollectionError.MissingMode -> R.string.collection_error_mode
        RecordCollectionError.NoInstallment -> R.string.collection_error_installment
        RecordCollectionError.InvalidAmount -> R.string.collection_error_amount
        RecordCollectionError.AboveOutstanding -> R.string.collection_error_outstanding
        RecordCollectionError.DuplicateReference -> R.string.collection_error_reference
    }
}
