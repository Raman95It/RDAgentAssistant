package com.rdagent.assistant.ui.customer

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.customer.Customer
import com.rdagent.assistant.domain.customer.GetCustomerUseCase
import com.rdagent.assistant.domain.customer.SetCustomerActiveUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val customer: Customer? = null,
    val photoPath: String? = null,
    val accountsAssociated: Boolean = false,
    val canManageAccounts: Boolean = false,
)

@HiltViewModel
class CustomerProfileViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getCustomer: GetCustomerUseCase,
    private val setCustomerActive: SetCustomerActiveUseCase,
) : ViewModel() {
    private val customerId: Long = savedStateHandle.get<Long>("customerId")
        ?: error("customerId is required")

    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state

    init {
        viewModelScope.launch { refresh() }
    }

    fun setActive(active: Boolean) {
        viewModelScope.launch {
            setCustomerActive(customerId, active)
            refresh()
        }
    }

    private suspend fun refresh() {
        val customer = getCustomer(customerId)
        _state.value = ProfileUiState(
            customer = customer,
            photoPath = customer?.photoFileName?.let { getCustomer.photoPath(it) },
            accountsAssociated = false,
            canManageAccounts = false,
        )
    }
}
