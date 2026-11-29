package com.rdagent.assistant.ui.account

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBox
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.ui.shell.DestinationCard
import com.rdagent.assistant.ui.shell.LoadingOrEmpty
import com.rdagent.assistant.ui.shell.foundationTouchTarget
import com.rdagent.assistant.ui.theme.Appearance

@Composable
fun CustomerAccountsSection(
    onAdd: () -> Unit,
    onOpen: (Long) -> Unit,
    viewModel: CustomerAccountsViewModel = hiltViewModel(),
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val loaded by viewModel.loaded.collectAsStateWithLifecycle()
    val emptyMessage = stringResource(R.string.customer_no_accounts)
    Column {
        LoadingOrEmpty(
            loaded = loaded,
            isEmpty = accounts.isEmpty(),
            emptyMessage = emptyMessage,
            emptyIcon = Icons.Rounded.AccountBox,
        ) {
            Column {
                for (account in accounts) {
                    DestinationCard(
                        title = account.accountNumber,
                        subtitle = "${RdInstallment.formatPaise(account.installmentPaise)} · " +
                            stringResource(account.status.label()),
                        icon = Icons.Rounded.AccountBox,
                        onClick = { onOpen(account.id) },
                        modifier = Modifier.padding(bottom = Appearance.cardGap),
                    )
                }
            }
        }
        TextButton(
            onClick = onAdd,
            modifier = Modifier
                .padding(horizontal = 12.dp, vertical = 4.dp)
                .foundationTouchTarget(),
            shape = Appearance.controlShape,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(Appearance.relatedGap))
            Text(stringResource(R.string.rd_account_add))
        }
    }
}
