package com.rdagent.assistant.ui.installment

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.installment.amountRupees
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.LoadingOrEmpty
import com.rdagent.assistant.ui.theme.Appearance
import java.time.LocalDate

@Composable
fun AccountInstallmentHistoryScreen(
    onBack: () -> Unit,
    onOpenInstallment: (Long) -> Unit,
    viewModel: AccountInstallmentHistoryViewModel = hiltViewModel(),
) {
    val installments by viewModel.installments.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    FoundationScaffold(
        title = stringResource(R.string.installment_history_title),
        onBack = onBack,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            LoadingOrEmpty(
                loaded = loaded,
                isEmpty = installments.isEmpty(),
                emptyMessage = stringResource(R.string.installment_history_empty),
                emptyIcon = Icons.Rounded.DateRange,
            ) {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(installments, key = { it.id }) { installment ->
                        DestinationCard(
                            title = installment.installmentNumber.toString(),
                            subtitle = "${LocalDate.ofEpochDay(installment.dueEpochDay)} · " +
                                "${installment.amountRupees()} · " +
                                stringResource(installment.status.label()),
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
