package com.rdagent.assistant.ui.lock

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.lock.CheckPinUseCase
import com.rdagent.assistant.domain.lock.CreatePinUseCase
import com.rdagent.assistant.domain.lock.PinOutcome
import com.rdagent.assistant.domain.lock.PinRepository
import com.rdagent.assistant.domain.lock.RecordBiometricUnlockUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class LockMode {
    Loading,
    Create,
    Enter,
}

enum class LockError {
    Format,
    Wrong,
}

data class LockUiState(
    val mode: LockMode = LockMode.Loading,
    val error: LockError? = null,
    val unlocked: Boolean = false,
)

@HiltViewModel
class LockViewModel @Inject constructor(
    private val repository: PinRepository,
    private val createPin: CreatePinUseCase,
    private val checkPin: CheckPinUseCase,
    private val recordBiometricUnlock: RecordBiometricUnlockUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(LockUiState())
    val state: StateFlow<LockUiState> = _state

    init {
        viewModelScope.launch {
            val hasPin = repository.hasPin()
            _state.value = LockUiState(mode = if (hasPin) LockMode.Enter else LockMode.Create)
        }
    }

    fun submit(pin: String) {
        viewModelScope.launch {
            val outcome = when (_state.value.mode) {
                LockMode.Create -> createPin(pin)
                LockMode.Enter -> checkPin(pin)
                LockMode.Loading -> return@launch
            }
            apply(outcome)
        }
    }

    fun onBiometricSuccess() {
        viewModelScope.launch {
            apply(recordBiometricUnlock())
        }
    }

    private fun apply(outcome: PinOutcome) {
        _state.value = when (outcome) {
            PinOutcome.Unlocked -> _state.value.copy(error = null, unlocked = true)
            PinOutcome.InvalidFormat -> _state.value.copy(error = LockError.Format, unlocked = false)
            PinOutcome.Wrong -> _state.value.copy(error = LockError.Wrong, unlocked = false)
        }
    }
}
