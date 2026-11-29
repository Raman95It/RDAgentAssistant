package com.rdagent.assistant.ui.installment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.account.GetRdAccountUseCase
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.installment.GenerateInstallmentsResult
import com.rdagent.assistant.domain.installment.GenerateInstallmentsUseCase
import com.rdagent.assistant.domain.installment.InstallmentSeriesDraft
import com.rdagent.assistant.domain.installment.NextInstallmentNumberUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class GenerateError {
    MissingAccount,
    InvalidSeries,
    MissingDueDate,
    InvalidAmount,
    DuplicateNumber,
}

data class GenerateUiState(
    val accountId: Long,
    val accountNumber: String = "",
    val customerName: String = "",
    val firstNumber: String = "",
    val count: String = "",
    val intervalMonths: String = "1",
    val amountRupees: String = "",
    val firstDueEpochDay: Long? = null,
    val error: GenerateError? = null,
    val saved: Boolean = false,
)

@HiltViewModel
class GenerateInstallmentsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAccount: GetRdAccountUseCase,
    private val nextNumber: NextInstallmentNumberUseCase,
    private val generate: GenerateInstallmentsUseCase,
) : ViewModel() {
    private val accountId: Long = savedStateHandle.get<Long>("accountId")
        ?: error("accountId is required")

    private val _state = MutableStateFlow(GenerateUiState(accountId = accountId))
    val state: StateFlow<GenerateUiState> = _state

    init {
        viewModelScope.launch {
            val account = getAccount(accountId)
            if (account == null) {
                _state.value = _state.value.copy(error = GenerateError.MissingAccount)
                return@launch
            }
            _state.value = _state.value.copy(
                accountNumber = account.accountNumber,
                customerName = account.customerName,
                firstNumber = nextNumber(accountId).toString(),
                intervalMonths = "1",
                amountRupees = RdInstallment.formatPaise(account.installmentPaise),
            )
        }
    }

    fun onFirstNumberChange(value: String) {
        _state.value = _state.value.copy(firstNumber = value, error = null, saved = false)
    }

    fun onCountChange(value: String) {
        _state.value = _state.value.copy(count = value, error = null, saved = false)
    }

    fun onIntervalChange(value: String) {
        _state.value = _state.value.copy(intervalMonths = value, error = null, saved = false)
    }

    fun onAmountChange(value: String) {
        _state.value = _state.value.copy(amountRupees = value, error = null, saved = false)
    }

    fun onDueDateChange(epochDay: Long?) {
        _state.value = _state.value.copy(firstDueEpochDay = epochDay, error = null, saved = false)
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = generate(
                InstallmentSeriesDraft(
                    accountId = current.accountId,
                    firstNumber = current.firstNumber,
                    count = current.count,
                    firstDueEpochDay = current.firstDueEpochDay,
                    intervalMonths = current.intervalMonths,
                    amountRupees = current.amountRupees,
                ),
            )
            _state.value = when (result) {
                is GenerateInstallmentsResult.Saved -> current.copy(error = null, saved = true)
                GenerateInstallmentsResult.MissingAccount -> current.copy(error = GenerateError.MissingAccount, saved = false)
                GenerateInstallmentsResult.InvalidSeries -> current.copy(error = GenerateError.InvalidSeries, saved = false)
                GenerateInstallmentsResult.MissingDueDate -> current.copy(error = GenerateError.MissingDueDate, saved = false)
                GenerateInstallmentsResult.InvalidAmount -> current.copy(error = GenerateError.InvalidAmount, saved = false)
                GenerateInstallmentsResult.DuplicateNumber -> current.copy(error = GenerateError.DuplicateNumber, saved = false)
            }
        }
    }
}
