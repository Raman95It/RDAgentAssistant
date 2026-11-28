package com.rdagent.assistant.ui.lock

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rdagent.assistant.R
import com.rdagent.assistant.domain.lock.BiometricAvailability
import com.rdagent.assistant.domain.lock.pinEntryRemainsAvailable
import com.rdagent.assistant.domain.lock.shouldOfferBiometric
import com.rdagent.assistant.ui.shell.FoundationScaffold
import com.rdagent.assistant.ui.shell.foundationTouchTarget

@Composable
fun LockScreen(
    onUnlocked: () -> Unit,
    viewModel: LockViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val availability = remember(context) { biometricAvailability(context) }
    var pin by remember { mutableStateOf("") }
    var cancelled by remember { mutableStateOf(false) }
    val shownAvailability = if (cancelled) BiometricAvailability.Cancelled else availability
    val showPin = pinEntryRemainsAvailable(shownAvailability)
    val showBiometric = shouldOfferBiometric(shownAvailability) && state.mode == LockMode.Enter

    LaunchedEffect(state.unlocked) {
        if (state.unlocked) {
            onUnlocked()
        }
    }

    FoundationScaffold(
        title = stringResource(
            if (state.mode == LockMode.Enter) {
                R.string.lock_title_enter
            } else {
                R.string.lock_title_create
            },
        ),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showPin) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = { pin = it },
                    label = { Text(stringResource(R.string.lock_pin_label)) },
                    visualTransformation = PasswordVisualTransformation(),
                )
                Button(
                    onClick = { viewModel.submit(pin) },
                    modifier = Modifier.foundationTouchTarget(),
                ) {
                    Text(stringResource(R.string.lock_submit))
                }
            }
            if (showBiometric) {
                val onBiometric = {
                    cancelled = false
                    showBiometricPrompt(
                        activity = context as FragmentActivity,
                        onSuccess = viewModel::onBiometricSuccess,
                        onCancel = { cancelled = true },
                    )
                }
                if (showPin) {
                    TextButton(
                        onClick = onBiometric,
                        modifier = Modifier.foundationTouchTarget(),
                    ) {
                        Text(stringResource(R.string.lock_biometric))
                    }
                } else {
                    Button(
                        onClick = onBiometric,
                        modifier = Modifier.foundationTouchTarget(),
                    ) {
                        Text(stringResource(R.string.lock_biometric))
                    }
                }
            }
            val error = state.error
            if (error != null) {
                Text(
                    text = stringResource(
                        if (error == LockError.Wrong) {
                            R.string.lock_error_wrong
                        } else {
                            R.string.lock_error_format
                        },
                    ),
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

internal fun biometricAvailability(context: Context): BiometricAvailability {
    val status = BiometricManager.from(context).canAuthenticate(
        BiometricManager.Authenticators.BIOMETRIC_STRONG or
            BiometricManager.Authenticators.BIOMETRIC_WEAK,
    )
    return when (status) {
        BiometricManager.BIOMETRIC_SUCCESS -> BiometricAvailability.Available
        BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> BiometricAvailability.NotEnrolled
        else -> BiometricAvailability.Missing
    }
}

private fun showBiometricPrompt(
    activity: FragmentActivity,
    onSuccess: () -> Unit,
    onCancel: () -> Unit,
) {
    val prompt = BiometricPrompt(
        activity,
        ContextCompat.getMainExecutor(activity),
        object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                onSuccess()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onCancel()
            }
        },
    )
    prompt.authenticate(
        BiometricPrompt.PromptInfo.Builder()
            .setTitle(activity.getString(R.string.lock_biometric_title))
            .setNegativeButtonText(activity.getString(R.string.lock_biometric_cancel))
            .build(),
    )
}
