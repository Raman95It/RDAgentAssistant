package com.rdagent.assistant.ui.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import com.rdagent.assistant.domain.account.RdAccountStatusFilter
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.LoadingOrEmpty
import com.rdagent.assistant.ui.shell.LocalAppearanceNestedScroll
import com.rdagent.assistant.ui.shell.PrimaryActionPlacement
import com.rdagent.assistant.ui.shell.ScaffoldBar
import com.rdagent.assistant.ui.theme.Appearance

@Composable
fun RdAccountListScreen(
    onBack: () -> Unit,
    onOpenAccount: (Long) -> Unit,
    onCreate: () -> Unit,
    viewModel: RdAccountListViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val filter by viewModel.filter.collectAsStateWithLifecycle()
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.rd_account_list_title),
        onBack = onBack,
        bar = ScaffoldBar.Large,
        primaryAction = {
            FloatingActionButton(onClick = onCreate, shape = Appearance.controlShape) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.rd_account_add),
                )
            }
        },
        primaryActionPlacement = PrimaryActionPlacement.Floating,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(LocalAppearanceNestedScroll.current),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Appearance.screenInset, vertical = Appearance.relatedGap),
                label = { Text(stringResource(R.string.rd_account_search_label)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                shape = Appearance.controlShape,
                singleLine = true,
            )
            StatusFilter(
                filter = filter,
                onFilterChange = viewModel::onFilterChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Appearance.screenInset, vertical = Appearance.relatedGap),
            )
            LoadingOrEmpty(
                loaded = loaded,
                isEmpty = accounts.isEmpty(),
                emptyMessage = stringResource(R.string.rd_account_empty),
                emptyIcon = Icons.Rounded.AccountCircle,
            ) {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(accounts, key = { it.id }) { account ->
                        DestinationCard(
                            title = account.accountNumber,
                            subtitle = "${account.customerName} · ${RdInstallment.formatPaise(account.installmentPaise)} · " +
                                stringResource(account.status.label()),
                            icon = Icons.Rounded.AccountCircle,
                            onClick = { onOpenAccount(account.id) },
                            modifier = Modifier.padding(bottom = Appearance.cardGap),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusFilter(
    filter: RdAccountStatusFilter,
    onFilterChange: (RdAccountStatusFilter) -> Unit,
    modifier: Modifier = Modifier,
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        OutlinedTextField(
            value = stringResource(filter.label()),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.rd_account_status_label)) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Rounded.ArrowDropDown, contentDescription = stringResource(R.string.rd_account_status_label))
                }
            },
            modifier = Modifier.fillMaxWidth(),
            shape = Appearance.controlShape,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            RdAccountStatusFilter.entries.forEach { option ->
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
