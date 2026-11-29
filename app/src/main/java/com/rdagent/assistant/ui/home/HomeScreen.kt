package com.rdagent.assistant.ui.home

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBox
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.DatabaseOpenState
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.ListSkeleton
import com.rdagent.assistant.ui.shell.LocalAppearanceNestedScroll
import com.rdagent.assistant.ui.shell.ScaffoldBar
import com.rdagent.assistant.ui.theme.Appearance
import androidx.compose.ui.res.stringResource

@Composable
fun HomeScreen(
    onOpenCustomers: () -> Unit,
    onOpenRdAccounts: () -> Unit,
    onOpenInstallments: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenAgentFunds: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val databaseState by viewModel.databaseState.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.home_title),
        bar = ScaffoldBar.Large,
    ) { innerPadding ->
        HomeDestinations(
            databaseState = databaseState,
            onOpenCustomers = onOpenCustomers,
            onOpenRdAccounts = onOpenRdAccounts,
            onOpenInstallments = onOpenInstallments,
            onOpenCollections = onOpenCollections,
            onOpenAgentFunds = onOpenAgentFunds,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .then(LocalAppearanceNestedScroll.current),
        )
    }
}

@Composable
fun HomeDestinations(
    databaseState: DatabaseOpenState,
    onOpenCustomers: () -> Unit,
    onOpenRdAccounts: () -> Unit,
    onOpenInstallments: () -> Unit,
    onOpenCollections: () -> Unit,
    onOpenAgentFunds: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(Appearance.cardGap),
    ) {
        androidx.compose.foundation.layout.Spacer(Modifier.padding(top = Appearance.relatedGap))
        DestinationCard(
            title = stringResource(R.string.home_customers),
            icon = Icons.Rounded.Person,
            onClick = onOpenCustomers,
        )
        DestinationCard(
            title = stringResource(R.string.home_rd_accounts),
            icon = Icons.Rounded.AccountBox,
            onClick = onOpenRdAccounts,
        )
        DestinationCard(
            title = stringResource(R.string.home_installments),
            icon = Icons.Rounded.DateRange,
            onClick = onOpenInstallments,
        )
        DestinationCard(
            title = stringResource(R.string.home_collections),
            icon = Icons.AutoMirrored.Rounded.List,
            onClick = onOpenCollections,
        )
        DestinationCard(
            title = stringResource(R.string.home_agent_funds),
            icon = Icons.Rounded.AccountCircle,
            onClick = onOpenAgentFunds,
        )
        when (databaseState) {
            DatabaseOpenState.Opening -> ListSkeleton()
            DatabaseOpenState.Ready -> {
                Text(
                    text = stringResource(R.string.home_ready),
                    modifier = Modifier.padding(horizontal = Appearance.screenInset, vertical = Appearance.relatedGap),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            DatabaseOpenState.Failed -> {
                Text(
                    text = stringResource(R.string.home_database_error),
                    modifier = Modifier.padding(horizontal = Appearance.screenInset, vertical = Appearance.relatedGap),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
