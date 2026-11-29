package com.rdagent.assistant.ui.installment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.ListInstallmentsForAccountUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AccountInstallmentHistoryViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val listForAccount: ListInstallmentsForAccountUseCase,
) : ViewModel() {
    private val accountId: Long = savedStateHandle.get<Long>("accountId")
        ?: error("accountId is required")

    private val _installments = MutableStateFlow<List<Installment>>(emptyList())
    val installments: StateFlow<List<Installment>> = _installments

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded

    init {
        viewModelScope.launch {
            _installments.value = listForAccount(accountId)
            _loaded.value = true
        }
    }
}
