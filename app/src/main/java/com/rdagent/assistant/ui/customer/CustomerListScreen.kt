package com.rdagent.assistant.ui.customer

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.PrimaryActionPlacement

@Composable
fun CustomerListScreen(
    onBack: () -> Unit,
    onOpenCustomer: (Long) -> Unit,
    onCreate: () -> Unit,
    viewModel: CustomerListViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val customers by viewModel.customers.collectAsStateWithLifecycle()
    val photoPaths by viewModel.photoPaths.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.customer_list_title),
        onBack = onBack,
        primaryAction = {
            FloatingActionButton(onClick = onCreate) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = stringResource(R.string.customer_add),
                )
            }
        },
        primaryActionPlacement = PrimaryActionPlacement.Floating,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                label = { Text(stringResource(R.string.customer_search_label)) },
                singleLine = true,
            )
            if (customers.isEmpty()) {
                Text(
                    text = stringResource(R.string.customer_empty),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(customers, key = { it.id }) { customer ->
                        ListItem(
                            headlineContent = { Text(customer.name) },
                            supportingContent = { Text(customer.mobileNumber) },
                            leadingContent = {
                                PersonMark(
                                    name = customer.name,
                                    photoPath = photoPaths[customer.id],
                                )
                            },
                            trailingContent = if (customer.active) {
                                null
                            } else {
                                { Text(stringResource(R.string.customer_inactive)) }
                            },
                            modifier = Modifier.clickable { onOpenCustomer(customer.id) },
                        )
                    }
                }
            }
        }
    }
}
