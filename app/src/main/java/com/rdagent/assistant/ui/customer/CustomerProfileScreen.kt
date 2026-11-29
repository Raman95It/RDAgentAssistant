package com.rdagent.assistant.ui.customer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.ui.account.CustomerAccountsSection
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.foundationTouchTarget
import com.rdagent.assistant.ui.theme.Appearance

@Composable
fun CustomerProfileScreen(
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onAddAccount: (Long) -> Unit,
    onOpenAccount: (Long) -> Unit,
    viewModel: CustomerProfileViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val customer = state.customer
    FoundationScaffold(
        title = stringResource(R.string.customer_profile_title),
        onBack = onBack,
        primaryAction = customer?.let { shown ->
            {
                IconButton(onClick = { onEdit(shown.id) }) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = stringResource(R.string.customer_edit),
                    )
                }
            }
        },
    ) { innerPadding ->
        if (customer != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState()),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PersonMark(
                        name = customer.name,
                        photoPath = state.photoPath,
                        size = 72.dp,
                    )
                    Text(
                        text = customer.name,
                        style = MaterialTheme.typography.headlineSmall,
                    )
                }
                DetailRow(stringResource(R.string.customer_id_label), customer.id.toString())
                DetailRow(stringResource(R.string.customer_alias_label), customer.aliasName.orEmpty())
                DetailRow(stringResource(R.string.customer_mobile_label), customer.mobileNumber)
                DetailRow(stringResource(R.string.customer_address_label), customer.address.orEmpty())
                DetailRow(
                    label = if (customer.active) {
                        stringResource(R.string.customer_active)
                    } else {
                        stringResource(R.string.customer_inactive)
                    },
                    value = "",
                )
                CustomerAccountsSection(
                    onAdd = { onAddAccount(customer.id) },
                    onOpen = onOpenAccount,
                )
                ActivationButton(customer = customer, onSetActive = viewModel::setActive)
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    ListItem(
        headlineContent = { Text(label) },
        supportingContent = if (value.isBlank()) {
            null
        } else {
            { Text(value) }
        },
    )
}

@Composable
private fun ActivationButton(
    customer: Customer,
    onSetActive: (Boolean) -> Unit,
) {
    TextButton(
        onClick = { onSetActive(!customer.active) },
        modifier = Modifier
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .foundationTouchTarget(),
        shape = Appearance.controlShape,
    ) {
        Text(
            stringResource(
                if (customer.active) R.string.customer_deactivate else R.string.customer_activate,
            ),
        )
    }
}
