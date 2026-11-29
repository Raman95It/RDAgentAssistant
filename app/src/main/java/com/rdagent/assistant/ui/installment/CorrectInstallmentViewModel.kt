package com.rdagent.assistant.ui.installment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.installment.CorrectInstallmentResult
import com.rdagent.assistant.domain.installment.CorrectInstallmentUseCase
import com.rdagent.assistant.domain.installment.GetInstallmentUseCase
import com.rdagent.assistant.domain.installment.InstallmentCorrectionDraft
import com.rdagent.assistant.domain.installment.InstallmentStatus
import com.rdagent.assistant.domain.installment.amountRupees
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class CorrectionError {
    MissingInstallment,
    InvalidSeries,
    MissingDueDate,
    InvalidAmount,
    DuplicateNumber,
    CollectedAmount,
}

data class CorrectionUiState(
    val installmentId: Long,
    val accountId: Long? = null,
    val accountNumber: String = "",
    val installmentNumber: String = "",
    val dueEpochDay: Long? = null,
    val amountRupees: String = "",
    val status: InstallmentStatus = InstallmentStatus.Pending,
    val error: CorrectionError? = null,
    val savedId: Long? = null,
)

@HiltViewModel
class CorrectInstallmentViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getInstallment: GetInstallmentUseCase,
    private val correct: CorrectInstallmentUseCase,
) : ViewModel() {
    private val installmentId: Long = savedStateHandle.get<Long>("installmentId")
        ?: error("installmentId is required")

    private val _state = MutableStateFlow(CorrectionUiState(installmentId = installmentId))
    val state: StateFlow<CorrectionUiState> = _state

    init {
        viewModelScope.launch {
            val installment = getInstallment(installmentId) ?: return@launch
            _state.value = _state.value.copy(
                accountId = installment.accountId,
                accountNumber = installment.accountNumber,
                installmentNumber = installment.installmentNumber.toString(),
                dueEpochDay = installment.dueEpochDay,
                amountRupees = installment.amountRupees(),
                status = installment.status,
            )
        }
    }

    fun onNumberChange(value: String) {
        _state.value = _state.value.copy(installmentNumber = value, error = null, savedId = null)
    }

    fun onAmountChange(value: String) {
        _state.value = _state.value.copy(amountRupees = value, error = null, savedId = null)
    }

    fun onDueDateChange(epochDay: Long?) {
        _state.value = _state.value.copy(dueEpochDay = epochDay, error = null, savedId = null)
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = correct(
                InstallmentCorrectionDraft(
                    installmentId = current.installmentId,
                    installmentNumber = current.installmentNumber,
                    dueEpochDay = current.dueEpochDay,
                    amountRupees = current.amountRupees,
                ),
            )
            _state.value = when (result) {
                is CorrectInstallmentResult.Saved -> current.copy(error = null, savedId = result.id)
                CorrectInstallmentResult.MissingInstallment -> current.copy(error = CorrectionError.MissingInstallment, savedId = null)
                CorrectInstallmentResult.InvalidSeries -> current.copy(error = CorrectionError.InvalidSeries, savedId = null)
                CorrectInstallmentResult.MissingDueDate -> current.copy(error = CorrectionError.MissingDueDate, savedId = null)
                CorrectInstallmentResult.InvalidAmount -> current.copy(error = CorrectionError.InvalidAmount, savedId = null)
                CorrectInstallmentResult.DuplicateNumber -> current.copy(error = CorrectionError.DuplicateNumber, savedId = null)
                CorrectInstallmentResult.CollectedAmount -> current.copy(error = CorrectionError.CollectedAmount, savedId = null)
            }
        }
    }
}
