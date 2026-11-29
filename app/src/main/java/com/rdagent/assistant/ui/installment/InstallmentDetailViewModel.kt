package com.rdagent.assistant.ui.installment

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rdagent.assistant.domain.installment.GetInstallmentUseCase
import com.rdagent.assistant.domain.installment.Installment
import com.rdagent.assistant.domain.installment.InstallmentCorrection
import com.rdagent.assistant.domain.installment.ListInstallmentCorrectionsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InstallmentDetailUiState(
    val installment: Installment? = null,
    val corrections: List<InstallmentCorrection> = emptyList(),
)

@HiltViewModel
class InstallmentDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getInstallment: GetInstallmentUseCase,
    private val listCorrections: ListInstallmentCorrectionsUseCase,
) : ViewModel() {
    private val installmentId: Long = savedStateHandle.get<Long>("installmentId")
        ?: error("installmentId is required")

    private val _state = MutableStateFlow(InstallmentDetailUiState())
    val state: StateFlow<InstallmentDetailUiState> = _state

    init {
        viewModelScope.launch {
            _state.value = InstallmentDetailUiState(
                installment = getInstallment(installmentId),
                corrections = listCorrections(installmentId),
            )
        }
    }
}
