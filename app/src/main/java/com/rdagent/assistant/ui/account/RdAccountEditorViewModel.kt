package com.rdagent.assistant.ui.account

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.account.GetRdAccountUseCase
import com.rdagent.assistant.domain.account.RdAccountDraft
import com.rdagent.assistant.domain.account.RdAccountStatus
import com.rdagent.assistant.domain.account.RdInstallment
import com.rdagent.assistant.domain.account.SaveRdAccountResult
import com.rdagent.assistant.domain.account.SaveRdAccountUseCase
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.SearchCustomersUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class RdEditorError {
    MissingAccountNumber,
    MissingCustomer,
    DuplicateAccountNumber,
    InvalidInstallment,
}

data class CustomerChoice(
    val id: Long,
    val name: String,
)

data class RdEditorUiState(
    val accountId: Long? = null,
    val customerId: Long? = null,
    val customerName: String = "",
    val customerFixed: Boolean = false,
    val customers: List<CustomerChoice> = emptyList(),
    val accountNumber: String = "",
    val installmentRupees: String = "",
    val openingEpochDay: Long? = null,
    val maturityEpochDay: Long? = null,
    val interestRate: String = "",
    val status: RdAccountStatus = RdAccountStatus.Active,
    val error: RdEditorError? = null,
    val savedId: Long? = null,
) {
    val showsReadOnlyId: Boolean = accountId != null
}

@HiltViewModel
class RdAccountEditorViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAccount: GetRdAccountUseCase,
    private val getCustomer: GetCustomerUseCase,
    private val searchCustomers: SearchCustomersUseCase,
    private val saveAccount: SaveRdAccountUseCase,
) : ViewModel() {
    private val editingId: Long? = savedStateHandle.get<Long>("accountId")
    private val fixedCustomerId: Long? = savedStateHandle.get<Long>("customerId")

    private val _state = MutableStateFlow(
        RdEditorUiState(
            accountId = editingId,
            customerId = fixedCustomerId,
            customerFixed = editingId != null || fixedCustomerId != null,
        ),
    )
    val state: StateFlow<RdEditorUiState> = _state

    init {
        viewModelScope.launch {
            val accountId = editingId
            if (accountId != null) {
                val account = getAccount(accountId) ?: return@launch
                _state.value = _state.value.copy(
                    accountId = account.id,
                    customerId = account.customerId,
                    customerName = account.customerName,
                    customerFixed = true,
                    accountNumber = account.accountNumber,
                    installmentRupees = RdInstallment.formatPaise(account.installmentPaise),
                    openingEpochDay = account.openingEpochDay,
                    maturityEpochDay = account.maturityEpochDay,
                    interestRate = account.interestRate.orEmpty(),
                    status = account.status,
                )
                return@launch
            }
            val customerId = fixedCustomerId
            if (customerId != null) {
                val customer = getCustomer(customerId)
                _state.value = _state.value.copy(
                    customerId = customerId,
                    customerName = customer?.name.orEmpty(),
                    customerFixed = true,
                )
                return@launch
            }
            val customers = searchCustomers("").map { CustomerChoice(it.id, it.name) }
            _state.value = _state.value.copy(customers = customers, customerFixed = false)
        }
    }

    fun onAccountNumberChange(value: String) {
        _state.value = _state.value.copy(accountNumber = value, error = null)
    }

    fun onInstallmentChange(value: String) {
        _state.value = _state.value.copy(installmentRupees = value, error = null)
    }

    fun onInterestRateChange(value: String) {
        _state.value = _state.value.copy(interestRate = value, error = null)
    }

    fun onStatusChange(value: RdAccountStatus) {
        _state.value = _state.value.copy(status = value, error = null)
    }

    fun onCustomerChange(customerId: Long) {
        if (_state.value.customerFixed) {
            return
        }
        val name = _state.value.customers.find { it.id == customerId }?.name.orEmpty()
        _state.value = _state.value.copy(customerId = customerId, customerName = name, error = null)
    }

    fun onOpeningDateChange(epochDay: Long?) {
        _state.value = _state.value.copy(openingEpochDay = epochDay, error = null)
    }

    fun onMaturityDateChange(epochDay: Long?) {
        _state.value = _state.value.copy(maturityEpochDay = epochDay, error = null)
    }

    fun save() {
        val current = _state.value
        viewModelScope.launch {
            val result = saveAccount(
                RdAccountDraft(
                    id = current.accountId,
                    customerId = current.customerId,
                    accountNumber = current.accountNumber,
                    installmentRupees = current.installmentRupees,
                    openingEpochDay = current.openingEpochDay,
                    maturityEpochDay = current.maturityEpochDay,
                    interestRate = current.interestRate,
                    status = current.status,
                ),
            )
            _state.value = when (result) {
                is SaveRdAccountResult.Saved -> current.copy(error = null, savedId = result.id)
                SaveRdAccountResult.MissingAccountNumber -> current.copy(error = RdEditorError.MissingAccountNumber, savedId = null)
                SaveRdAccountResult.MissingCustomer -> current.copy(error = RdEditorError.MissingCustomer, savedId = null)
                SaveRdAccountResult.AccountNumberAlreadyUsed -> current.copy(error = RdEditorError.DuplicateAccountNumber, savedId = null)
                SaveRdAccountResult.InvalidInstallment -> current.copy(error = RdEditorError.InvalidInstallment, savedId = null)
            }
        }
    }
}
