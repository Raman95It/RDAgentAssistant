package com.rdagent.assistant.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.DatabaseOpenState
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.shell.FoundationScaffold

@Composable
fun HomeScreen(
    onOpenCustomers: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val databaseState by viewModel.databaseState.collectAsStateWithLifecycle()
    FoundationScaffold(title = stringResource(R.string.home_title)) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            ListItem(
                headlineContent = { Text(stringResource(R.string.home_customers)) },
                modifier = Modifier.clickable(onClick = onOpenCustomers),
            )
            when (databaseState) {
                DatabaseOpenState.Opening -> {
                    CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                }
                DatabaseOpenState.Ready -> {
                    Text(
                        text = stringResource(R.string.home_ready),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DatabaseOpenState.Failed -> {
                    Text(
                        text = stringResource(R.string.home_database_error),
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}
