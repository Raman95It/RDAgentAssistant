package com.rdagent.assistant.ui.customer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.foundationTouchTarget

@Composable
fun CustomerEditorScreen(
    onBack: () -> Unit,
    onSaved: (Long) -> Unit,
    viewModel: CustomerEditorViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val picker = rememberLauncherForActivityResult(PickVisualMedia()) { uri: Uri? ->
        val bytes = uri?.let { context.contentResolver.openInputStream(it)?.use { stream -> stream.readBytes() } }
        if (bytes != null) {
            viewModel.onPhotoSelected(bytes)
        }
    }
    LaunchedEffect(state.savedId) {
        state.savedId?.let(onSaved)
    }
    FoundationScaffold(
        title = stringResource(
            if (state.showsReadOnlyId) R.string.customer_edit else R.string.customer_add,
        ),
        onBack = onBack,
        primaryAction = {
            Button(
                onClick = viewModel::save,
                modifier = Modifier.foundationTouchTarget(),
            ) {
                Text(stringResource(R.string.customer_save))
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (state.showsReadOnlyId) {
                Text(
                    text = "${stringResource(R.string.customer_id_label)}: ${state.customerId}",
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
            OutlinedTextField(
                value = state.name,
                onValueChange = viewModel::onNameChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.customer_name_label)) },
            )
            OutlinedTextField(
                value = state.aliasName,
                onValueChange = viewModel::onAliasChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.customer_alias_label)) },
            )
            OutlinedTextField(
                value = state.mobileNumber,
                onValueChange = viewModel::onMobileChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.customer_mobile_label)) },
            )
            OutlinedTextField(
                value = state.address,
                onValueChange = viewModel::onAddressChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(stringResource(R.string.customer_address_label)) },
            )
            TextButton(
                onClick = { picker.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) },
                modifier = Modifier.foundationTouchTarget(),
            ) {
                Text(stringResource(R.string.customer_photo_choose))
            }
            TextButton(
                onClick = viewModel::onPhotoCleared,
                modifier = Modifier.foundationTouchTarget(),
            ) {
                Text(stringResource(R.string.customer_photo_remove))
            }
            val error = state.error
            if (error != null) {
                Text(
                    text = stringResource(
                        when (error) {
                            EditorError.MissingName -> R.string.customer_error_name
                            EditorError.MissingMobile -> R.string.customer_error_mobile
                            EditorError.DuplicateMobile -> R.string.customer_error_duplicate
                        },
                    ),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
