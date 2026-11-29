package com.rdagent.assistant.ui.installment

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import com.rdagent.assistant.domain.installment.InstallmentListFilter
import com.rdagent.assistant.domain.installment.amountRupees
import com.rdagent.assistant.ui.shell.AppearanceTextAction
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.LoadingOrEmpty
import com.rdagent.assistant.ui.shell.LocalAppearanceNestedScroll
import com.rdagent.assistant.ui.shell.ScaffoldBar
import com.rdagent.assistant.ui.theme.Appearance
import java.time.LocalDate

@Composable
fun InstallmentListScreen(
    onBack: () -> Unit,
    onOpenInstallment: (Long) -> Unit,
    onOpenBulk: () -> Unit,
    viewModel: InstallmentListViewModel = hiltViewModel(),
) {
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val installments by viewModel.installments.collectAsStateWithLifecycle()
    val loaded by viewModel.installmentsLoaded.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.installment_list_title),
        onBack = onBack,
        bar = ScaffoldBar.Large,
        primaryAction = {
            AppearanceTextAction(
                label = stringResource(R.string.bulk_installment_open),
                icon = Icons.AutoMirrored.Rounded.List,
                onClick = onOpenBulk,
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(LocalAppearanceNestedScroll.current),
        ) {
            FilterField(
                filter = filter,
                onFilterChange = viewModel::onFilterChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Appearance.screenInset, vertical = Appearance.relatedGap),
            )
            LoadingOrEmpty(
                loaded = loaded,
                isEmpty = installments.isEmpty(),
                emptyMessage = stringResource(R.string.installment_empty),
                emptyIcon = Icons.Rounded.DateRange,
            ) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(installments, key = { it.id }) { installment ->
                        val statusLabel = stringResource(
                            if (filter == InstallmentListFilter.Overdue) {
                                R.string.installment_filter_overdue
                            } else {
                                installment.status.label()
                            },
                        )
                        DestinationCard(
                            title = "${installment.installmentNumber} · ${installment.accountNumber}",
                            subtitle = "${installment.customerName} · ${installment.amountRupees()} · " +
                                "${LocalDate.ofEpochDay(installment.dueEpochDay)} · $statusLabel",
                            icon = Icons.Rounded.DateRange,
                            onClick = { onOpenInstallment(installment.id) },
                            modifier = Modifier.padding(bottom = Appearance.cardGap),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterField(
    filter: InstallmentListFilter,
    onFilterChange: (InstallmentListFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        OutlinedTextField(
            value = stringResource(filter.label()),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.installment_list_title)) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(
                        Icons.Rounded.ArrowDropDown,
                        contentDescription = stringResource(R.string.installment_list_title),
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = Appearance.controlShape,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            InstallmentListFilter.entries.forEach { option ->
                DropdownMenuItem(
                    text = { Text(stringResource(option.label())) },
                    onClick = {
                        expanded = false
                        onFilterChange(option)
                    },
                )
            }
        }
    }
}
