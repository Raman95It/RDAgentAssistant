package com.rdagent.assistant.ui.lock

import android.content.Context
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import com.rdagent.assistant.ui.shell.AnimatedErrorText
import com.rdagent.assistant.ui.shell.ScaffoldBar
import com.rdagent.assistant.ui.theme.Appearance
import kotlinx.coroutines.delay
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

    var showForm by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(700)
        showForm = true
    }
    FoundationScaffold(
        title = stringResource(
            if (state.mode == LockMode.Enter) {
                R.string.lock_title_enter
            } else {
                R.string.lock_title_create
            },
        ),
        bar = ScaffoldBar.Medium,
    ) { innerPadding ->
        Crossfade(targetState = showForm, label = "lock-splash") { ready ->
            if (!ready) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier
                            .size(108.dp)
                            .testTag("lock-splash-icon"),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            } else {
                LockForm(
                    innerPadding = innerPadding,
                    showPin = showPin,
                    showBiometric = showBiometric,
                    pin = pin,
                    onPinChange = { pin = it },
                    onSubmit = { viewModel.submit(pin) },
                    onBiometric = {
                        cancelled = false
                        showBiometricPrompt(
                            activity = context as FragmentActivity,
                            onSuccess = viewModel::onBiometricSuccess,
                            onCancel = { cancelled = true },
                        )
                    },
                    error = state.error,
                )
            }
        }
    }
}

@Composable
internal fun LockIntro(
    showForm: Boolean,
    form: @Composable () -> Unit,
) {
    Crossfade(targetState = showForm, label = "lock-intro") { ready ->
        if (!ready) {
            Box(modifier = Modifier.fillMaxSize().testTag("lock-splash"), contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = stringResource(R.string.app_name),
                    modifier = Modifier.size(108.dp).testTag("lock-splash-icon"),
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        } else {
            Box(modifier = Modifier.testTag("lock-pin-form")) {
                form()
            }
        }
    }
}

@Composable
private fun LockForm(
    innerPadding: androidx.compose.foundation.layout.PaddingValues,
    showPin: Boolean,
    showBiometric: Boolean,
    pin: String,
    onPinChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onBiometric: () -> Unit,
    error: com.rdagent.assistant.ui.lock.LockError?,
) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(Appearance.screenInset)
                .testTag("lock-pin-form"),
            verticalArrangement = Arrangement.spacedBy(Appearance.screenInset),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            if (showPin) {
                OutlinedTextField(
                    value = pin,
                    onValueChange = onPinChange,
                    label = { Text(stringResource(R.string.lock_pin_label)) },
                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    shape = Appearance.controlShape,
                )
                Button(
                    onClick = onSubmit,
                    modifier = Modifier.foundationTouchTarget(),
                    shape = Appearance.controlShape,
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null)
                    Text(stringResource(R.string.lock_submit))
                }
            }
            if (showBiometric) {
                if (showPin) {
                    TextButton(
                        onClick = onBiometric,
                        modifier = Modifier.foundationTouchTarget(),
                        shape = Appearance.controlShape,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null)
                        Text(stringResource(R.string.lock_biometric))
                    }
                } else {
                    Button(
                        onClick = onBiometric,
                        modifier = Modifier.foundationTouchTarget(),
                        shape = Appearance.controlShape,
                    ) {
                        Icon(Icons.Rounded.Lock, contentDescription = null)
                        Text(stringResource(R.string.lock_biometric))
                    }
                }
            }
            AnimatedErrorText(
                when (error) {
                    null -> null
                    LockError.Wrong -> stringResource(R.string.lock_error_wrong)
                    else -> stringResource(R.string.lock_error_format)
                },
            )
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
