package com.rdagent.assistant.ui.account

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.account.GetRdAccountUseCase
import com.rdagent.assistant.domain.account.RdAccount
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RdAccountDetailUiState(
    val account: RdAccount? = null,
)

@HiltViewModel
class RdAccountDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getAccount: GetRdAccountUseCase,
) : ViewModel() {
    private val accountId: Long = savedStateHandle.get<Long>("accountId")
        ?: error("accountId is required")

    private val _state = MutableStateFlow(RdAccountDetailUiState())
    val state: StateFlow<RdAccountDetailUiState> = _state

    init {
        viewModelScope.launch {
            _state.value = RdAccountDetailUiState(getAccount(accountId))
        }
    }
}
