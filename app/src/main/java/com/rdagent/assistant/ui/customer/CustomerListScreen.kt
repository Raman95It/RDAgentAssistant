package com.rdagent.assistant.ui.customer

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.LoadingOrEmpty
import com.rdagent.assistant.ui.shell.LocalAppearanceNestedScroll
import com.rdagent.assistant.ui.shell.PrimaryActionPlacement
import com.rdagent.assistant.ui.shell.ScaffoldBar
import com.rdagent.assistant.ui.theme.Appearance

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
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val emptyMessage = stringResource(R.string.customer_empty)
    val addLabel = stringResource(R.string.customer_add)
    FoundationScaffold(
        title = stringResource(R.string.customer_list_title),
        onBack = onBack,
        bar = ScaffoldBar.Large,
        primaryAction = {
            FloatingActionButton(
                onClick = onCreate,
                shape = Appearance.controlShape,
            ) {
                Icon(imageVector = Icons.Rounded.Add, contentDescription = addLabel)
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
                label = { Text(stringResource(R.string.customer_search_label)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                shape = Appearance.controlShape,
                singleLine = true,
            )
            LoadingOrEmpty(
                loaded = loaded,
                isEmpty = customers.isEmpty(),
                emptyMessage = emptyMessage,
                emptyIcon = Icons.Rounded.Person,
            ) {
                LazyColumn {
                    items(customers, key = { it.id }) { customer ->
                        val inactive = if (customer.active) {
                            null
                        } else {
                            stringResource(R.string.customer_inactive)
                        }
                        DestinationCard(
                            title = customer.name,
                            subtitle = listOfNotNull(customer.mobileNumber, inactive).joinToString(" · "),
                            icon = Icons.Rounded.Person,
                            onClick = { onOpenCustomer(customer.id) },
                            leading = {
                                PersonMark(name = customer.name, photoPath = photoPaths[customer.id])
                            },
                            modifier = Modifier.padding(bottom = Appearance.cardGap),
                        )
                    }
                }
            }
        }
    }
}
