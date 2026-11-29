package com.rdagent.assistant.ui.account

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.account.ListRdAccountsForCustomerUseCase
import com.rdagent.assistant.domain.account.RdAccount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CustomerAccountsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val listAccounts: ListRdAccountsForCustomerUseCase,
) : ViewModel() {
    private val customerId: Long = savedStateHandle.get<Long>("customerId")
        ?: error("customerId is required")

    private val _accounts = MutableStateFlow<List<RdAccount>>(emptyList())
    val accounts: StateFlow<List<RdAccount>> = _accounts

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded

    init {
        viewModelScope.launch {
            _accounts.value = listAccounts(customerId)
            _loaded.value = true
        }
    }
}
